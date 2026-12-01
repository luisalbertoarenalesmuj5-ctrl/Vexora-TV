package com.example

import com.example.data.CatalogDataSource
import com.example.data.M3uPlaylistFetcher
import com.example.model.ChannelCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class M3uParserTest {

    @Test
    fun parseM3uContent_extractsChannelsAndCategories() {
        val sampleM3u = """
            #EXTM3U
            #EXTINF:-1 tvg-id="dw.es" tvg-logo="https://example.com/dw.png" group-title="News",DW Español
            https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8
            #EXTINF:-1 group-title="Cine",Cine Abierto HD
            https://example.com/cine.m3u8
        """.trimIndent()

        val fetcher = M3uPlaylistFetcher()
        val channels = fetcher.parseM3uContent("test_pl", sampleM3u)

        assertEquals(2, channels.size)
        assertEquals("DW Español", channels[0].name)
        assertEquals(ChannelCategory.NEWS.name, channels[0].categoryName)
        assertEquals("https://example.com/dw.png", channels[0].logoUrl)
        assertEquals("Cine Abierto HD", channels[1].name)
        assertEquals(ChannelCategory.MOVIES.name, channels[1].categoryName)
    }

    @Test
    fun curatedCatalog_hasValidStreamsAndEpisodes() {
        assertTrue(CatalogDataSource.curatedChannels.size >= 10)
        assertTrue(CatalogDataSource.curatedSeries.size >= 46)
        val totalEpisodes = CatalogDataSource.curatedSeries.sumOf { it.episodes.size }
        assertTrue("Expected at least 220 curated episodes/movies, got $totalEpisodes", totalEpisodes >= 220)
        CatalogDataSource.curatedSeries.forEach { series ->
            assertTrue(series.episodes.isNotEmpty())
            assertTrue(series.creator.isNotBlank())
            series.episodes.forEach { ep ->
                assertTrue(ep.streamUrl.startsWith("https://"))
            }
        }
    }
}
