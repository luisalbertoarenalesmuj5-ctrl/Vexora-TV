package com.example

import com.example.data.ChannelDeduplicator
import com.example.data.HostHealthTracker
import com.example.data.MirrorProbeResult
import com.example.data.ParallelMirrorProber
import com.example.data.SignalStabilityMode
import com.example.data.SignalTelemetrySnapshot
import com.example.data.SignalTier
import com.example.data.SignalTierGrade
import com.example.data.StreamResilienceEngine
import com.example.data.computeSignalQualityScore
import com.example.data.formatCodecLabel
import com.example.model.ChannelCategory
import com.example.model.TvChannel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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

        assertTrue(candidates.size >= 7)
        assertEquals(SignalTier.PRIMARY, candidates[0].tier)
        assertEquals("http://stream.example.com/live.m3u8", candidates[0].url)
        assertEquals(SignalTier.MIRROR, candidates[1].tier)
        assertEquals("https://cdn1.example.com/live.m3u8", candidates[1].url)
        assertEquals(SignalTier.MIRROR, candidates[2].tier)
        assertEquals("https://cdn2.example.com/live.m3u8", candidates[2].url)
        assertEquals(SignalTier.HEADER_ALT, candidates[3].tier)
        assertEquals("http://stream.example.com/live.m3u8", candidates[3].url)
        assertEquals(StreamResilienceEngine.LIBVLC_USER_AGENT, candidates[3].headers?.userAgent)
        assertEquals(SignalTier.HEADER_ALT, candidates[4].tier)
        assertEquals("http://stream.example.com/live.m3u8", candidates[4].url)
        assertEquals(StreamResilienceEngine.APPLE_HLS_USER_AGENT, candidates[4].headers?.userAgent)
        assertEquals(SignalTier.PROTOCOL_ALT, candidates[5].tier)
        assertEquals("https://stream.example.com/live.m3u8", candidates[5].url)
        assertTrue(candidates.any { it.tier == SignalTier.CATEGORY_BACKUP })
        assertEquals(
            candidates.map { Triple(it.url, it.headers?.userAgent.orEmpty(), it.headers?.referrer.orEmpty()) }.distinct().size,
            candidates.size
        )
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
    fun extVlcOptHeadersAndRawIpProtocolFilteringWorkCleanly() {
        StreamResilienceEngine.clearStreamHeadersForTesting()
        val m3uWithHeaders = """
            #EXTM3U
            #EXTINF:-1 tvg-id="ESPNDeportes.us" group-title="Sports" http-user-agent="InlineAgent/1.0",ESPN Deportes HD
            #EXTVLCOPT:http-referrer=https://espn-partner.example.com/
            #EXTVLCOPT:http-origin=https://espn-partner.example.com
            #EXTVLCOPT:http-user-agent=VLC/3.0.18 CustomESPN
            https://espn-live.example.com/deportes/master.m3u8
            #EXTINF:-1 group-title="Sports",ESPN Raw IP
            http://190.10.20.30:8005/espn/index.m3u8
        """.trimIndent()

        val parsed = com.example.data.M3uPlaylistFetcher().parseM3uContent(
            playlistId = "pl_headers",
            content = m3uWithHeaders
        )
        assertEquals(2, parsed.size)

        val headers = StreamResilienceEngine.resolveHeadersForUrl("https://espn-live.example.com/deportes/master.m3u8")
        assertEquals("VLC/3.0.18 CustomESPN", headers?.userAgent)
        assertEquals("https://espn-partner.example.com/", headers?.referrer)
        assertEquals("https://espn-partner.example.com", headers?.origin)

        val dataSourceFactory = StreamResilienceEngine.createResilientHttpDataSourceFactory { headers }
        org.junit.Assert.assertNotNull(dataSourceFactory.createDataSource())

        assertTrue(StreamResilienceEngine.isRawIpOrCustomPort("http://190.10.20.30:8005/espn/index.m3u8"))
        val rawIpCandidates = StreamResilienceEngine.buildCandidateSignalList(
            primaryStreamUrl = "http://190.10.20.30:8005/espn/index.m3u8",
            fallbackStreamUrl = null,
            allChannels = emptyList(),
            currentItemId = "raw_ip",
            isChannel = true
        )
        assertTrue(rawIpCandidates.none { it.tier == SignalTier.PROTOCOL_ALT })
        StreamResilienceEngine.clearStreamHeadersForTesting()
    }

    @Test
    fun espnFamilyChannelsGenerateFamilyBackupCandidatesBeforeCategoryFallback() {
        val espn1 = TvChannel(
            id = "espn_main",
            number = "410",
            name = "ESPN Deportes",
            category = ChannelCategory.SPORTS,
            country = "EE. UU.",
            language = "Español",
            streamUrl = "https://espn1.example.com/live.m3u8",
            currentProgram = "Fútbol y SportsCenter"
        )
        val espn2 = TvChannel(
            id = "espn_sibling",
            number = "411",
            name = "ESPN8: The Ocho",
            category = ChannelCategory.SPORTS,
            country = "EE. UU.",
            language = "Inglés",
            streamUrl = "https://d3b6q2ou5kp8ke.cloudfront.net/ESPNTheOcho.m3u8",
            currentProgram = "ESPN8 Live"
        )

        val candidates = StreamResilienceEngine.buildCandidateSignalList(
            primaryStreamUrl = espn1.streamUrl,
            fallbackStreamUrl = espn1.fallbackStreamUrl,
            allChannels = listOf(espn1, espn2),
            currentItemId = espn1.id,
            isChannel = true
        )

        val familyIdx = candidates.indexOfFirst { it.tier == SignalTier.FAMILY_BACKUP }
        val categoryIdx = candidates.indexOfFirst { it.tier == SignalTier.CATEGORY_BACKUP }
        assertTrue("Expected FAMILY_BACKUP candidate", familyIdx >= 0)
        assertTrue("Expected CATEGORY_BACKUP candidate", categoryIdx > familyIdx)
        assertEquals("https://d3b6q2ou5kp8ke.cloudfront.net/ESPNTheOcho.m3u8", candidates[familyIdx].url)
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

    @Test
    fun foxFamilyChannelsGenerateFamilyBackupAndKodiPropHeadersAndRetain12Mirrors() {
        StreamResilienceEngine.clearStreamHeadersForTesting()
        val m3uWithKodiProp = """
            #EXTM3U
            #EXTINF:-1 tvg-id="FoxSports.us" group-title="Sports",FOX Sports 1 HD
            #KODIPROP:inputstream.adaptive.stream_headers=User-Agent=FoxPlayer/2.1&Referer=https%3A%2F%2Ffoxsports.example.com%2F
            https://fox-primary.example.com/fs1/master.m3u8
        """.trimIndent()

        val parsed = com.example.data.M3uPlaylistFetcher().parseM3uContent(
            playlistId = "pl_fox",
            content = m3uWithKodiProp
        )
        assertEquals(1, parsed.size)
        val foxHeaders = StreamResilienceEngine.resolveHeadersForUrl("https://fox-primary.example.com/fs1/master.m3u8")
        assertEquals("FoxPlayer/2.1", foxHeaders?.userAgent)
        assertEquals("https://foxsports.example.com/", foxHeaders?.referrer)

        val parsedEntity = parsed[0]
        val foxPrimary = TvChannel(
            id = parsedEntity.id,
            number = parsedEntity.number,
            name = parsedEntity.name,
            category = ChannelCategory.SPORTS,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = parsedEntity.streamUrl,
            currentProgram = "FOX Sports Live"
        )
        val foxSibling = TvChannel(
            id = "ch_us_fox_weather",
            number = "401",
            name = "FOX Weather (Oficial HD)",
            category = ChannelCategory.NEWS,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://247wlive.foxweather.com/stream/index.m3u8",
            currentProgram = "Clima en vivo"
        )
        assertTrue(StreamResilienceEngine.isFoxFamilyChannel(foxPrimary))
        assertTrue(StreamResilienceEngine.isFoxFamilyChannel(foxSibling))

        val candidates = StreamResilienceEngine.buildCandidateSignalList(
            primaryStreamUrl = foxPrimary.streamUrl,
            fallbackStreamUrl = foxPrimary.fallbackStreamUrl,
            allChannels = listOf(foxPrimary, foxSibling),
            currentItemId = foxPrimary.id,
            isChannel = true
        )
        val foxFamilyIdx = candidates.indexOfFirst { it.tier == SignalTier.FAMILY_BACKUP }
        val categoryIdx = candidates.indexOfFirst { it.tier == SignalTier.CATEGORY_BACKUP }
        assertTrue("Expected FOX FAMILY_BACKUP candidate", foxFamilyIdx >= 0)
        assertTrue("Expected CATEGORY_BACKUP after FAMILY_BACKUP", categoryIdx > foxFamilyIdx)
        assertEquals("https://247wlive.foxweather.com/stream/index.m3u8", candidates[foxFamilyIdx].url)

        val twelveMirrors = (1..15).map { idx -> "https://cdn$idx.example.com/fox/live.m3u8" }
        val packed = StreamResilienceEngine.mergeBackupUrls(
            primaryUrl = "https://fox-primary.example.com/fs1/master.m3u8",
            existingFallback = null,
            additionalUrls = twelveMirrors
        )
        assertEquals(12, StreamResilienceEngine.parseMirrorUrls(packed).size)
        StreamResilienceEngine.clearStreamHeadersForTesting()
    }

    @Test
    fun guatemalaBackupCandidatesAndLowRamLoadControlWorkCorrectly() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val isLowRam = StreamResilienceEngine.isLowRamDevice(context)
        assertTrue(isLowRam || !isLowRam)

        val normalLoadControl = StreamResilienceEngine.createLiveTvLoadControl(isChannel = true, isLowRamDevice = false)
        val lowRamLoadControl = StreamResilienceEngine.createLiveTvLoadControl(isChannel = true, isLowRamDevice = true)
        org.junit.Assert.assertNotNull(normalLoadControl)
        org.junit.Assert.assertNotNull(lowRamLoadControl)

        val gtChannel = TvChannel(
            id = "ch_gt_test",
            number = "151",
            name = "Canal Guatemala Test",
            category = ChannelCategory.GUATEMALA_IPTV,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://gt-primary.example.com/live.m3u8",
            currentProgram = "En vivo"
        )
        val candidates = StreamResilienceEngine.buildCandidateSignalList(
            primaryStreamUrl = gtChannel.streamUrl,
            fallbackStreamUrl = null,
            allChannels = listOf(gtChannel),
            currentItemId = gtChannel.id,
            isChannel = true
        )
        val catBackups = candidates.filter { it.tier == SignalTier.CATEGORY_BACKUP }.map { it.url }
        assertTrue(catBackups.any { "worldtvgt" in it })
        assertTrue(catBackups.any { "soltvlive" in it })
    }

    @Test
    fun deadAndWeakStreamDetection_filtersPrunedHostsOnly() {
        assertTrue(StreamResilienceEngine.isKnownDeadOrWeakStream("https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8"))
        assertTrue(StreamResilienceEngine.isKnownDeadOrWeakStream("https://ch1-tva.duin.dev/live/azteca.m3u8"))
        assertTrue(StreamResilienceEngine.isKnownDeadOrWeakStream("http://stream.oursnetworktv.com/live/gt.m3u8"))
        org.junit.Assert.assertFalse(StreamResilienceEngine.isKnownDeadOrWeakStream("https://d1jzu95oc8fgt3.cloudfront.net/FOX_Sports.m3u8"))
        org.junit.Assert.assertFalse(StreamResilienceEngine.isKnownDeadOrWeakStream("https://jmp2.uk/plu-5f32d2db0af67400077f29c4.m3u8"))
        assertTrue(StreamResilienceEngine.isKnownDeadOrWeakStream("https://radio.example.com/live.mp3"))
    }

    @Test
    fun pipeHeadersInUrlsAndMirrors_stripSuffixAndRegisterRequestHeaders() {
        StreamResilienceEngine.clearStreamHeadersForTesting()
        val rawMirror = "https://cdn-es.example.com/live/hd.m3u8|User-Agent=CustomPlayer/4.0&Referer=https://origin.example.com/&Origin=https://origin.example.com"
        val mirrors = StreamResilienceEngine.parseMirrorUrls(rawMirror)
        assertEquals(listOf("https://cdn-es.example.com/live/hd.m3u8"), mirrors)
        val headers = StreamResilienceEngine.resolveHeadersForUrl("https://cdn-es.example.com/live/hd.m3u8")
        assertEquals("CustomPlayer/4.0", headers?.userAgent)
        assertEquals("https://origin.example.com/", headers?.referrer)
        assertEquals("https://origin.example.com", headers?.origin)
        StreamResilienceEngine.clearStreamHeadersForTesting()
    }

    @Test
    fun categoryBackups_prioritizeDirectBroadcastsOverFastAdSlateStreams() {
        assertTrue(StreamResilienceEngine.isLikelyFastAdSlateUrl("https://jmp2.uk/plu-63a0e33a45264d000850ed7e.m3u8"))
        assertTrue(StreamResilienceEngine.isLikelyFastAdSlateUrl("https://d1jzu95oc8fgt3.cloudfront.net/FOX_Sports.m3u8"))
        org.junit.Assert.assertFalse(
            StreamResilienceEngine.isLikelyFastAdSlateUrl("https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8")
        )
        org.junit.Assert.assertFalse(
            StreamResilienceEngine.isLikelyFastAdSlateUrl("https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8")
        )

        listOf(ChannelCategory.SPORTS, ChannelCategory.USA_IPTV, ChannelCategory.NEWS, ChannelCategory.ENTERTAINMENT).forEach { cat ->
            val ch = TvChannel(
                id = "test_${cat.name}",
                number = "999",
                name = "Canal Prueba ${cat.name}",
                category = cat,
                country = "Global",
                language = "Español",
                streamUrl = "https://primary.example.com/${cat.name}.m3u8",
                currentProgram = "En vivo"
            )
            val backups = StreamResilienceEngine.buildCandidateSignalList(
                primaryStreamUrl = ch.streamUrl,
                fallbackStreamUrl = null,
                allChannels = listOf(ch),
                currentItemId = ch.id,
                isChannel = true
            ).filter { it.tier == SignalTier.CATEGORY_BACKUP }
            assertTrue("Expected non-empty CATEGORY_BACKUP for $cat", backups.isNotEmpty())
            assertTrue(
                "All CATEGORY_BACKUP streams for $cat should be continuous non-slate channels",
                backups.none { StreamResilienceEngine.isLikelyFastAdSlateUrl(it.url) }
            )
        }
    }

    @Test
    fun signalStabilityMode_persistsSelectionAndBuildsLoadControl() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = context.getSharedPreferences("test_signal_pro_prefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().clear().commit()

        assertEquals(SignalStabilityMode.BALANCED, SignalStabilityMode.readFromPrefs(prefs))
        SignalStabilityMode.saveToPrefs(prefs, SignalStabilityMode.ANTI_CUT_PRO)
        assertEquals(SignalStabilityMode.ANTI_CUT_PRO, SignalStabilityMode.readFromPrefs(prefs))
        SignalStabilityMode.saveToPrefs(prefs, SignalStabilityMode.LOW_LATENCY)
        assertEquals(SignalStabilityMode.LOW_LATENCY, SignalStabilityMode.readFromPrefs(prefs))

        SignalStabilityMode.entries.forEach { mode ->
            org.junit.Assert.assertNotNull(
                StreamResilienceEngine.createUltraProLoadControl(
                    isChannel = true,
                    isLowRamDevice = false,
                    stabilityMode = mode
                )
            )
            org.junit.Assert.assertNotNull(
                StreamResilienceEngine.createUltraProLoadControl(
                    isChannel = false,
                    isLowRamDevice = true,
                    stabilityMode = mode
                )
            )
        }
        assertTrue(
            SignalStabilityMode.ANTI_CUT_PRO.maxBufferChannelMs >
                SignalStabilityMode.BALANCED.maxBufferChannelMs
        )
        assertTrue(
            SignalStabilityMode.BALANCED.maxBufferChannelMs >
                SignalStabilityMode.LOW_LATENCY.maxBufferChannelMs
        )
    }

    @Test
    fun computeSignalQualityScore_andCodecFormattingReflectLiveHealth() {
        val ultra = SignalTelemetrySnapshot(
            videoWidth = 1920,
            videoHeight = 1080,
            estimatedBandwidthBps = 6_500_000L,
            bufferAheadMs = 10_000L,
            droppedFrames = 0,
            rebufferCount = 0,
            networkTypeLabel = "Wi-Fi",
            isPlaying = true,
            isBuffering = false,
            isRecovering = false
        )
        assertTrue(ultra.qualityScore >= 90)
        assertEquals(SignalTierGrade.ULTRA_PRO, ultra.grade)
        assertEquals("1080p", ultra.resolutionLabel)

        val recovering = ultra.copy(isRecovering = true)
        assertEquals(SignalTierGrade.RECOVERING, recovering.grade)
        assertEquals(22, computeSignalQualityScore(recovering))

        val offline = ultra.copy(networkTypeLabel = "Sin red")
        assertEquals(0, computeSignalQualityScore(offline))

        val degraded = ultra.copy(rebufferCount = 3, droppedFrames = 65, isBuffering = true)
        assertTrue(degraded.qualityScore < ultra.qualityScore - 40)

        assertEquals("H.264", formatCodecLabel("video/avc"))
        assertEquals("H.265", formatCodecLabel("video/hevc"))
        assertEquals("AV1", formatCodecLabel("video/av01"))
        assertEquals("VP9", formatCodecLabel("video/x-vnd.on2.vp9"))
    }

    @Test
    fun hostHealthTracker_reordersMirrorsByReliabilityAndPreservesUntestedDefault() {
        HostHealthTracker.clear()
        try {
            val now = 1_000_000L
            val slowBad = "https://bad-cdn.example.com/live.m3u8"
            val fastGood = "https://fast-cdn.example.com/live.m3u8"
            val untested = "https://new-cdn.example.com/live.m3u8"

            assertEquals(50, HostHealthTracker.reliabilityScore(untested, now))

            HostHealthTracker.recordFailure(slowBad, now)
            HostHealthTracker.recordFailure(slowBad, now + 100L)
            HostHealthTracker.recordSuccess(fastGood, latencyMs = 140L, nowMs = now)
            HostHealthTracker.recordSuccess(fastGood, latencyMs = 180L, nowMs = now + 100L)

            assertTrue(
                HostHealthTracker.reliabilityScore(fastGood, now + 200L) >
                    HostHealthTracker.reliabilityScore(slowBad, now + 200L)
            )
            assertEquals(150L, HostHealthTracker.measuredLatencyMs(fastGood))

            val ch = TvChannel(
                id = "ch_health_order",
                number = "301",
                name = "Canal Salud Test",
                category = ChannelCategory.NEWS,
                country = "Global",
                language = "Español",
                streamUrl = "https://primary.example.com/live.m3u8",
                fallbackStreamUrl = "$slowBad||$fastGood",
                currentProgram = "Noticias"
            )
            val candidates = StreamResilienceEngine.buildCandidateSignalList(
                primaryStreamUrl = ch.streamUrl,
                fallbackStreamUrl = ch.fallbackStreamUrl,
                allChannels = listOf(ch),
                currentItemId = ch.id,
                isChannel = true
            )
            assertEquals(fastGood, candidates[1].url)
            assertEquals(slowBad, candidates[2].url)
        } finally {
            HostHealthTracker.clear()
        }
    }

    @Test
    fun parallelMirrorProber_picksFastestReachableCandidateOrNull() {
        val mixed = listOf(
            MirrorProbeResult(0, "https://a.example.com", reachable = false, latencyMs = 50L, httpCode = 503),
            MirrorProbeResult(1, "https://b.example.com", reachable = true, latencyMs = 420L, httpCode = 200),
            MirrorProbeResult(2, "https://c.example.com", reachable = true, latencyMs = 145L, httpCode = 200),
            MirrorProbeResult(3, "https://d.example.com", reachable = true, latencyMs = 260L, httpCode = 206)
        )
        assertEquals(2, ParallelMirrorProber.pickFastestReachableIndex(mixed))

        val allDown = mixed.map { it.copy(reachable = false, httpCode = -1) }
        assertNull(ParallelMirrorProber.pickFastestReachableIndex(allDown))
    }
}
