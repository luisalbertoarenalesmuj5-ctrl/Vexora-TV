package com.example

import com.example.data.CatalogDataSource
import com.example.data.CatalogExpandedMoviesAndSeries
import com.example.data.ChannelLogoResolver
import com.example.model.ChannelCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogAndLogoTest {

    @Test
    fun curatedChannelsHaveUniqueIdsAndAuthenticBrandSpecs() {
        val channels = CatalogDataSource.curatedChannels
        assertTrue(channels.isNotEmpty())
        val uniqueIds = channels.map { it.id }.toSet()
        assertEquals("Curated channel IDs must be unique", channels.size, uniqueIds.size)

        channels.forEach { channel ->
            val spec = ChannelLogoResolver.resolveBrandBadgeSpec(channel)
            assertTrue("Missing monogram for ${channel.id}", spec.monogram.isNotBlank())
            assertTrue("Missing sublabel for ${channel.id}", spec.sublabel.isNotBlank())
        }
    }

    @Test
    fun majorBroadcastersResolveRealLogoUrls() {
        val mustHaveLogos = listOf(
            "ch_dw_es",
            "ch_france24_es",
            "ch_rtve_24h",
            "ch_redbull",
            "ch_es_la1",
            "ch_es_la2",
            "ch_es_realmadrid",
            "ch_es_esport3",
            "ch_es_fifa_spain",
            "ch_gt_claro_sports",
            "ch_mx_bein_xtra_es",
            "ch_uk_dazn_combat",
            "ch_de_redbull_tv",
            "ch_us_golazo_network",
            "ch_us_espn_ocho",
            "ch_us_fox_weather",
            "ch_nasa_cosmos",
            "ch_hor_cine_terror",
            "ch_hor_pluto_gore",
            "ch_ser_pluto_series",
            "ch_ser_bbc_drama_es",
            "ch_mov_runtime_es"
        )
        val byId = CatalogDataSource.curatedChannels.associateBy { it.id }
        mustHaveLogos.forEach { id ->
            val channel = byId[id]
            assertNotNull("Missing channel $id", channel)
            val logo = ChannelLogoResolver.resolveLogoUrl(channel!!)
            assertFalse("Expected real logo URL for $id", logo.isNullOrBlank())
            assertTrue("Logo URL for $id must be HTTPS: $logo", logo!!.startsWith("https://"))
        }

        val foxWeather = byId.getValue("ch_us_fox_weather")
        assertEquals("FOX WX", ChannelLogoResolver.resolveBrandBadgeSpec(foxWeather).monogram)

        val foxSportsSample = foxWeather.copy(id = "fox_sp_sample", name = "FOX Sports 1 HD")
        assertEquals("FOX SP", ChannelLogoResolver.resolveBrandBadgeSpec(foxSportsSample).monogram)

        val foxNewsSample = foxWeather.copy(id = "fox_nw_sample", name = "FOX News Channel")
        assertEquals("FOX NW", ChannelLogoResolver.resolveBrandBadgeSpec(foxNewsSample).monogram)
    }

    @Test
    fun curatedCatalogHasHorrorAndSeriesIptvWithHttpsStreams() {
        val channels = CatalogDataSource.curatedChannels
        val horrorChannels = channels.filter { it.category == ChannelCategory.HORROR }
        val seriesChannels = channels.filter { it.category == ChannelCategory.SERIES }

        assertTrue("Expected at least 10 horror IPTV channels, got ${horrorChannels.size}", horrorChannels.size >= 10)
        assertTrue("Expected at least 10 series IPTV channels, got ${seriesChannels.size}", seriesChannels.size >= 10)

        (horrorChannels + seriesChannels).forEach { ch ->
            assertTrue("Channel ${ch.id} stream must be HTTPS: ${ch.streamUrl}", ch.streamUrl.startsWith("https://"))
        }
    }

    @Test
    fun curatedSeriesIncludingExpandedCatalogHaveUniqueIdsAndValidStreams() {
        val series = CatalogDataSource.curatedSeries
        val uniqueSeriesIds = series.map { it.id }.toSet()
        assertEquals("Curated series IDs must be unique", series.size, uniqueSeriesIds.size)

        val allEpisodeIds = series.flatMap { it.episodes }.map { it.id }
        assertEquals("Episode IDs must be unique", allEpisodeIds.size, allEpisodeIds.toSet().size)

        CatalogExpandedMoviesAndSeries.extraItems.forEach { extra ->
            assertTrue("Expanded item ${extra.id} missing from curatedSeries", extra.id in uniqueSeriesIds)
            assertTrue("Expanded item ${extra.id} must have episodes", extra.episodes.isNotEmpty())
            extra.episodes.forEach { ep ->
                assertTrue(
                    "Episode ${ep.id} stream must be HTTPS: ${ep.streamUrl}",
                    ep.streamUrl.startsWith("https://")
                )
            }
        }
    }
}
