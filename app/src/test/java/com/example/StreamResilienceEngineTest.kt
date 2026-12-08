package com.example

import com.example.data.ChannelDeduplicator
import com.example.data.SignalTier
import com.example.data.StreamResilienceEngine
import com.example.model.ChannelCategory
import com.example.model.TvChannel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StreamResilienceEngineTest {

    @Test
    fun deduplicate_preservesDuplicateChannelStreamsAsFallbackMirrors() {
        val ch1 = TvChannel(
            id = "ch_1",
            number = "101",
            name = "DW Español",
            category = ChannelCategory.NEWS,
            country = "Alemania",
            language = "Español",
            streamUrl = "http://primary.example.com/dw.m3u8",
            currentProgram = "Noticias"
        )
        val ch2 = TvChannel(
            id = "ch_2",
            number = "701",
            name = "DW Español HD",
            category = ChannelCategory.NEWS,
            country = "Alemania",
            language = "Español",
            streamUrl = "https://mirror.example.com/dw_hd.m3u8",
            currentProgram = "Noticias"
        )

        val merged = ChannelDeduplicator.deduplicate(listOf(ch1, ch2))
        assertEquals(1, merged.size)
        // HTTPS variant should be promoted to primary and HTTP kept as mirror
        assertEquals("https://mirror.example.com/dw_hd.m3u8", merged[0].streamUrl)
        val mirrors = StreamResilienceEngine.parseMirrorUrls(merged[0].fallbackStreamUrl)
        assertTrue(mirrors.contains("http://primary.example.com/dw.m3u8"))
    }

    @Test
    fun buildCandidateSignalList_ordersPrimaryProtocolAltMirrorsAndCategoryBackups() {
        val ch = TvChannel(
            id = "ch_test",
            number = "205",
            name = "Teledeporte Prueba",
            category = ChannelCategory.SPORTS,
            country = "España",
            language = "Español",
            streamUrl = "http://stream.example.com/live.m3u8",
            fallbackStreamUrl = "https://cdn1.example.com/live.m3u8||https://cdn2.example.com/live.m3u8",
            currentProgram = "Deportes"
        )

        val candidates = StreamResilienceEngine.buildCandidateSignalList(
            primaryStreamUrl = ch.streamUrl,
            fallbackStreamUrl = ch.fallbackStreamUrl,
            allChannels = listOf(ch),
            currentItemId = ch.id,
            isChannel = true
        )

        assertTrue(candidates.size >= 5)
        assertEquals(SignalTier.PRIMARY, candidates[0].tier)
        assertEquals("http://stream.example.com/live.m3u8", candidates[0].url)
        assertEquals(SignalTier.PROTOCOL_ALT, candidates[1].tier)
        assertEquals("https://stream.example.com/live.m3u8", candidates[1].url)
        assertEquals(SignalTier.MIRROR, candidates[2].tier)
        assertEquals("https://cdn1.example.com/live.m3u8", candidates[2].url)
        assertEquals(SignalTier.MIRROR, candidates[3].tier)
        assertEquals("https://cdn2.example.com/live.m3u8", candidates[3].url)
        assertTrue(candidates.any { it.tier == SignalTier.CATEGORY_BACKUP })
        assertEquals(candidates.map { it.url }.distinct().size, candidates.size)
    }

    @Test
    fun m3uParseWithMirrors_capturesDuplicateChannelStreamsInsideSinglePlaylist() {
        val sampleM3u = """
            #EXTM3U
            #EXTINF:-1 tvg-id="Canal24h.es" group-title="News",Canal 24 Horas
            http://cdn-primary.example.com/24h/live.m3u8
            #EXTINF:-1 tvg-id="Canal24h.es" group-title="News",Canal 24 Horas HD
            https://cdn-backup.example.com/24h/master.m3u8
        """.trimIndent()

        val output = com.example.data.M3uPlaylistFetcher().parseM3uContentWithMirrors(
            playlistId = "pl_test",
            content = sampleM3u
        )

        assertEquals(1, output.channels.size)
        val canonicalKey = ChannelDeduplicator.canonicalNameKey(output.channels[0].name)
        val extraMirrors = output.extraMirrorsByCanonicalName[canonicalKey].orEmpty()
        assertTrue(extraMirrors.contains("https://cdn-backup.example.com/24h/master.m3u8"))
    }

    @Test
    fun hlsDetectionAndResilientMediaItem_assignsHlsMimeTypeAppropriately() {
        assertTrue(StreamResilienceEngine.isLikelyHlsUrl("https://cdn.example.com/live/master.m3u8"))
        assertTrue(StreamResilienceEngine.isLikelyHlsUrl("https://cdn.example.com/hls/stream_1080"))
        assertTrue(StreamResilienceEngine.isLikelyHlsUrl("https://cdn.example.com/chunklist_w123"))

        val explicitMimeItem = StreamResilienceEngine.buildResilientMediaItem(
            url = "https://cdn.example.com/live/stream_token_123",
            isChannel = true,
            forceHlsMime = true
        )
        assertEquals(
            androidx.media3.common.MimeTypes.APPLICATION_M3U8,
            explicitMimeItem.localConfiguration?.mimeType
        )
    }
}
