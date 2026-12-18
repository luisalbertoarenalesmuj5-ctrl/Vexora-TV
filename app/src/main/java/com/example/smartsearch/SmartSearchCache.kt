package com.example.smartsearch

/**
 * Thread-safe LRU cache with TTL for VEXORA SMART SEARCH queries,
 * autocomplete suggestions, and resolved media details/sources.
 */
class SmartSearchCache(
    private val maxSearchEntries: Int = 48,
    private val maxSuggestionEntries: Int = 64,
    private val maxDetailEntries: Int = 80,
    private val searchTtlMs: Long = 10 * 60 * 1000L,
    private val suggestionTtlMs: Long = 5 * 60 * 1000L,
    private val detailTtlMs: Long = 15 * 60 * 1000L,
    private val timeProvider: () -> Long = { System.currentTimeMillis() }
) {
    private data class CacheEntry<T>(
        val value: T,
        val createdAtMs: Long
    )

    private val lock = Any()
    private var hits = 0L
    private var misses = 0L

    private val searchCache = object : LinkedHashMap<String, CacheEntry<SmartSearchPageData>>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CacheEntry<SmartSearchPageData>>?): Boolean =
            size > maxSearchEntries
    }

    private val suggestionCache = object : LinkedHashMap<String, CacheEntry<List<SmartSearchSuggestion>>>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CacheEntry<List<SmartSearchSuggestion>>>?): Boolean =
            size > maxSuggestionEntries
    }

    private val detailCache = object : LinkedHashMap<String, CacheEntry<SmartSearchItem>>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CacheEntry<SmartSearchItem>>?): Boolean =
            size > maxDetailEntries
    }

    fun buildSearchKey(query: String, mediaType: SmartMediaType, page: Int): String =
        "${mediaType.name}:${query.trim().lowercase()}:$page"

    fun getSearchPage(query: String, mediaType: SmartMediaType, page: Int): SmartSearchPageData? {
        val key = buildSearchKey(query, mediaType, page)
        synchronized(lock) {
            val entry = searchCache[key]
            if (entry == null) {
                misses++
                return null
            }
            if (timeProvider() - entry.createdAtMs > searchTtlMs) {
                searchCache.remove(key)
                misses++
                return null
            }
            hits++
            return entry.value.copy(fromCache = true)
        }
    }

    fun putSearchPage(query: String, mediaType: SmartMediaType, page: Int, data: SmartSearchPageData) {
        val key = buildSearchKey(query, mediaType, page)
        synchronized(lock) {
            searchCache[key] = CacheEntry(data.copy(fromCache = false), timeProvider())
        }
    }

    fun getSuggestions(query: String, mediaType: SmartMediaType): List<SmartSearchSuggestion>? {
        val key = "${mediaType.name}:${query.trim().lowercase()}"
        synchronized(lock) {
            val entry = suggestionCache[key] ?: return null
            if (timeProvider() - entry.createdAtMs > suggestionTtlMs) {
                suggestionCache.remove(key)
                return null
            }
            return entry.value
        }
    }

    fun putSuggestions(query: String, mediaType: SmartMediaType, suggestions: List<SmartSearchSuggestion>) {
        val key = "${mediaType.name}:${query.trim().lowercase()}"
        synchronized(lock) {
            suggestionCache[key] = CacheEntry(suggestions, timeProvider())
        }
    }

    fun getDetail(canonicalKey: String): SmartSearchItem? {
        synchronized(lock) {
            val entry = detailCache[canonicalKey] ?: return null
            if (timeProvider() - entry.createdAtMs > detailTtlMs) {
                detailCache.remove(canonicalKey)
                return null
            }
            return entry.value
        }
    }

    fun putDetail(item: SmartSearchItem) {
        synchronized(lock) {
            detailCache[item.canonicalKey] = CacheEntry(item, timeProvider())
        }
    }

    fun invalidateDetail(canonicalKey: String) {
        synchronized(lock) {
            detailCache.remove(canonicalKey)
        }
    }

    fun clearAll() {
        synchronized(lock) {
            searchCache.clear()
            suggestionCache.clear()
            detailCache.clear()
            hits = 0L
            misses = 0L
        }
    }

    fun cacheStats(): Pair<Long, Long> = synchronized(lock) { hits to misses }
}
