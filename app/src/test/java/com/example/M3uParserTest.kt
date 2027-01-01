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
        assertTrue(CatalogDataSource.curatedSeries.size >= 60)
        val totalEpisodes = CatalogDataSource.curatedSeries.sumOf { it.episodes.size }
        assertTrue("Expected at least 250 curated episodes/movies, got $totalEpisodes", totalEpisodes >= 250)
        CatalogDataSource.curatedSeries.forEach { series ->
            assertTrue(series.episodes.isNotEmpty())
            assertTrue(series.creator.isNotBlank())
            series.episodes.forEach { ep ->
                assertTrue(ep.streamUrl.startsWith("https://"))
            }
        }
    }

    @Test
    fun voiceLanguageSettings_tracksPerLanguagePreset() {
        val settings = com.example.model.VoiceLanguageSettings(
            selectedLanguage = com.example.model.AudioLanguageOption.SPANISH,
            voiceByLanguage = mapOf(
                "es" to com.example.model.VoicePreset.CINEMA_DEEP,
                "en" to com.example.model.VoicePreset.CLEAR_BRIGHT
            )
        )
        assertEquals(
            com.example.model.VoicePreset.CINEMA_DEEP,
            settings.activeVoicePreset(com.example.model.AudioLanguageOption.SPANISH)
        )
        assertEquals(
            com.example.model.VoicePreset.CLEAR_BRIGHT,
            settings.activeVoicePreset(com.example.model.AudioLanguageOption.ENGLISH)
        )
        assertEquals(
            com.example.model.VoicePreset.ORIGINAL,
            settings.activeVoicePreset(com.example.model.AudioLanguageOption.FRENCH)
        )
    }

    @Test
    fun curatedCatalog_mapsCountriesToChannelsAndSeries() {
        val channelCountries = CatalogDataSource.curatedChannels.map { it.countryCode }.toSet()
        assertTrue(channelCountries.contains("es"))
        assertTrue(channelCountries.contains("mx"))
        assertTrue(channelCountries.contains("ar"))
        assertTrue(channelCountries.contains("us"))
        assertTrue(channelCountries.contains("de"))

        val seriesCountries = CatalogDataSource.curatedSeries.map { it.countryCode }.toSet()
        assertTrue(seriesCountries.contains("es"))
        assertTrue(seriesCountries.contains("mx"))
        assertTrue(seriesCountries.contains("uk"))
        assertTrue(seriesCountries.contains("de"))
        assertTrue(seriesCountries.contains("us"))
        assertTrue(
            "Expected at least 35 curated channels, got ${CatalogDataSource.curatedChannels.size}",
            CatalogDataSource.curatedChannels.size >= 35
        )
    }

    @Test
    fun parseM3uContent_skipsGeoBlockedAndInfersCountry() {
        val sampleM3u = """
            #EXTM3U
            #EXTINF:-1 tvg-id="Blocked.es@SD" group-title="General",Canal Bloqueado [Geo-blocked]
            https://example.com/blocked.m3u8
            #EXTINF:-1 tvg-id="Abierto.mx@SD" group-title="Movies",Canal Abierto México [Not 24/7]
            https://example.com/mexico.m3u8
            #EXTINF:-1 tvg-id="AbiertoDup.mx@SD" group-title="Movies",Duplicado
            https://example.com/mexico.m3u8
        """.trimIndent()

        val fetcher = M3uPlaylistFetcher()
        val channels = fetcher.parseM3uContent("pub_test", sampleM3u, skipGeoBlocked = true)

        assertEquals(1, channels.size)
        assertEquals("Canal Abierto México", channels[0].name)
        assertEquals("México", channels[0].country)
    }

    @Test
    fun parseM3uContent_prioritizesSportsChannelsForIptvOrg() {
        val sampleM3u = """
            #EXTM3U
            #EXTINF:-1 group-title="News",Canal Noticias Global
            https://example.com/news.m3u8
            #EXTINF:-1 group-title="Entertainment",Entretenimiento 24h
            https://example.com/ent.m3u8
            #EXTINF:-1 tvg-id="RealMadridTV.es@SD" group-title="Sports",Real Madrid TV LaLiga
            https://example.com/rmtv.m3u8
            #EXTINF:-1 group-title="Football",UEFA Champions Highlights
            https://example.com/ucl.m3u8
        """.trimIndent()

        val fetcher = M3uPlaylistFetcher()
        val parsed = fetcher.parseM3uContent(
            playlistId = "iptv_org_index",
            content = sampleM3u,
            maxChannels = 2,
            prioritizeSports = true
        )

        assertEquals(2, parsed.size)
        assertEquals(ChannelCategory.SPORTS.name, parsed[0].categoryName)
        assertEquals(ChannelCategory.SPORTS.name, parsed[1].categoryName)
        assertTrue(parsed.any { it.name.contains("Real Madrid TV") })
        assertEquals("https://iptv-org.github.io/iptv/index.m3u", CatalogDataSource.IPTV_ORG_INDEX_M3U_URL)
    }

    @Test
    fun curatedCatalog_coversAllRequestedFootballLeagues() {
        val channelCountries = CatalogDataSource.curatedChannels.map { it.countryCode }.toSet()
        listOf("es", "uk", "de", "it", "fr", "mx").forEach { code ->
            assertTrue("Expected curated football/TV channel for $code", channelCountries.contains(code))
        }
        val sportsText = CatalogDataSource.curatedChannels
            .filter { it.category == ChannelCategory.SPORTS || it.category == ChannelCategory.SPANISH_LEAGUE }
            .joinToString(" ") { "${it.name} ${it.currentProgram}".lowercase() }

        listOf("laliga", "champions", "premier", "bundesliga", "serie a", "ligue 1", "liga mx").forEach { league ->
            assertTrue("Expected curated coverage for $league", sportsText.contains(league))
        }
    }

    @Test
    fun freeTvIptvUrl_coexistsWithIptvOrgAndDeduplicatesIdenticalChannels() {
        assertEquals("https://iptv-org.github.io/iptv/index.m3u", CatalogDataSource.IPTV_ORG_INDEX_M3U_URL)
        assertEquals(
            "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlist.m3u8",
            CatalogDataSource.FREE_TV_IPTV_M3U_URL
        )

        val freeTvSample = """
            #EXTM3U
            #EXTINF:-1 tvg-id="DWEspanol.de" group-title="News",DW Español (1080p) Ⓢ
            https://freetv.example.com/dw_1080.m3u8
            #EXTINF:-1 tvg-id="DWEspanol.de" group-title="News",DW Espanol HD
            https://freetv.example.com/dw_720.m3u8
            #EXTINF:-1 tvg-id="ESPN.us" group-title="Sports",ESPN (720p)
            https://freetv.example.com/espn.m3u8
            #EXTINF:-1 tvg-id="ESPN2.us" group-title="Sports",ESPN 2 HD
            https://freetv.example.com/espn2.m3u8
            #EXTINF:-1 tvg-id="France24ES.fr" group-title="News",France 24 Español
            https://freetv.example.com/f24_es.m3u8
            #EXTINF:-1 tvg-id="France24EN.fr" group-title="News",France 24 English
            https://freetv.example.com/f24_en.m3u8
        """.trimIndent()

        val parsed = M3uPlaylistFetcher().parseM3uContent(
            playlistId = "free_tv_iptv",
            content = freeTvSample,
            maxChannels = 50,
            skipGeoBlocked = true
        )

        // Two DW variants inside same M3U collapse to one clean DW Español
        assertEquals(5, parsed.size)
        assertEquals("DW Español", parsed[0].name)

        // Now simulate combining IPTV ORG + Free-TV IPTV channels
        val iptvOrgChannels = listOf(
            com.example.model.TvChannel(
                id = "org_dw",
                number = "101",
                name = "DW Español",
                category = ChannelCategory.NEWS,
                country = "Alemania",
                language = "Español",
                streamUrl = "https://iptvorg.example.com/dw/index.m3u8",
                currentProgram = "Noticias"
            ),
            com.example.model.TvChannel(
                id = "org_la1",
                number = "102",
                name = "La 1",
                category = ChannelCategory.ENTERTAINMENT,
                country = "España",
                language = "Español",
                streamUrl = "https://iptvorg.example.com/la1.m3u8",
                currentProgram = "General"
            )
        )
        val freeTvMapped = parsed.mapIndexed { i, e ->
            com.example.model.TvChannel(
                id = "ftv_$i",
                number = "${200 + i}",
                name = e.name,
                category = ChannelCategory.valueOf(e.categoryName),
                country = e.country,
                language = e.language,
                streamUrl = e.streamUrl,
                currentProgram = "Live"
            )
        } + listOf(
            com.example.model.TvChannel(
                id = "ftv_la1_dup",
                number = "299",
                name = "La 1 FHD",
                category = ChannelCategory.ENTERTAINMENT,
                country = "España",
                language = "Español",
                streamUrl = "http://iptvorg.example.com/la1.m3u8/",
                currentProgram = "Live"
            ),
            com.example.model.TvChannel(
                id = "ftv_la2_unique",
                number = "300",
                name = "La 2",
                category = ChannelCategory.ENTERTAINMENT,
                country = "España",
                language = "Español",
                streamUrl = "https://freetv.example.com/la2.m3u8",
                currentProgram = "Cultura"
            )
        )

        val merged = com.example.data.ChannelDeduplicator.deduplicate(iptvOrgChannels + freeTvMapped)
        val mergedNames = merged.map { it.name }

        // DW Español & La 1 from IPTV ORG kept; duplicate DW Español & La 1 FHD from Free-TV dropped
        assertEquals(1, merged.count { it.name.contains("DW") })
        assertEquals(1, merged.count { it.name.startsWith("La 1") })
        // Distinct channels (La 2, ESPN, ESPN 2, France 24 Español, France 24 English) are all preserved
        assertTrue(mergedNames.contains("La 2"))
        assertTrue(mergedNames.contains("ESPN"))
        assertTrue(mergedNames.contains("ESPN 2 HD"))
        assertTrue(mergedNames.contains("France 24 Español"))
        assertTrue(mergedNames.contains("France 24 English"))
        assertEquals(7, merged.size)
    }

    @Test
    fun parseM3uContent_classifiesAndPrioritizesHorrorAndSeriesIptv() {
        val sampleM3u = """
            #EXTM3U
            #EXTINF:-1 group-title="General",Canal Variedades Alfa
            https://example.com/gen1.m3u8
            #EXTINF:-1 group-title="Kids",Canal Dibujos Beta
            https://example.com/kids.m3u8
            #EXTINF:-1 group-title="Horror",Pluto TV Cine Terror HD
            https://example.com/terror.m3u8
            #EXTINF:-1 group-title="Movies",Scream'In Gore Zombies
            https://example.com/scream.m3u8
            #EXTINF:-1 group-title="Series",BBC Drama Series Español
            https://example.com/bbc_drama.m3u8
        """.trimIndent()

        val fetcher = M3uPlaylistFetcher()
        val parsedHorror = fetcher.parseM3uContent(
            playlistId = "pub_movies",
            content = sampleM3u,
            maxChannels = 2,
            prioritizeCategory = ChannelCategory.HORROR
        )

        assertEquals(2, parsedHorror.size)
        assertTrue(parsedHorror.all { it.categoryName == ChannelCategory.HORROR.name })

        val parsedSeries = fetcher.parseM3uContent(
            playlistId = "pub_series",
            content = sampleM3u,
            maxChannels = 1,
            prioritizeCategory = ChannelCategory.SERIES
        )

        assertEquals(1, parsedSeries.size)
        assertEquals(ChannelCategory.SERIES.name, parsedSeries[0].categoryName)
        assertEquals("BBC Drama Series Español", parsedSeries[0].name)
    }

    @Test
    fun guatemalaAndUsaIptvUrlsAndCountryInferenceWork() {
        assertEquals(
            "https://iptv-org.github.io/iptv/countries/gt.m3u",
            CatalogDataSource.PUBLIC_GUATEMALA_M3U_URL
        )
        assertEquals(
            "https://iptv-org.github.io/iptv/countries/us.m3u",
            CatalogDataSource.PUBLIC_USA_M3U_URL
        )
        assertEquals(
            "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_usa.m3u8",
            CatalogDataSource.FREE_TV_USA_M3U_URL
        )
        assertEquals(
            "https://iptv-org.github.io/iptv/categories/sports.m3u",
            CatalogDataSource.PUBLIC_SPORTS_M3U_URL
        )

        val gtAndUsM3u = """
            #EXTM3U
            #EXTINF:-1 tvg-id="AztecaGuate.gt@SD" group-title="General",TV Azteca Guate
            https://example.com/azteca_gt.m3u8
            #EXTINF:-1 tvg-id="AntiguaSports.gt@HD" group-title="General",Antigua Sports Liga Nacional
            https://example.com/antigua.m3u8
            #EXTINF:-1 tvg-id="Golazo.us@HD" group-title="General",CBS Sports Golazo Network
            https://example.com/golazo.m3u8
        """.trimIndent()

        val parsed = M3uPlaylistFetcher().parseM3uContent(
            playlistId = "pub_gt_us",
            content = gtAndUsM3u,
            maxChannels = 20,
            prioritizeSports = true
        )

        assertEquals(3, parsed.size)
        val gtChannels = parsed.filter { it.country == "Guatemala" }
        assertEquals(2, gtChannels.size)
        assertTrue(parsed.any { it.country == "Estados Unidos" && it.categoryName == ChannelCategory.SPORTS.name })
        assertTrue(parsed.any { it.name.contains("Antigua Sports") && it.categoryName == ChannelCategory.SPORTS.name })

        val uiState = com.example.ui.VexoraUiState(
            selectedCategory = ChannelCategory.SPORTS,
            selectedLeague = com.example.model.FootballLeagueFilter.LIGA_GT
        )
        assertTrue(uiState.filteredChannels.any { it.countryCode == "gt" })
    }

    @Test
    fun guatemalaAndUsaCategoriesAreStrictlySeparated() {
        val mixedChannel = com.example.model.TvChannel(
            id = "global_spanish_generic",
            number = "901",
            name = "Cine Latino Abierto",
            category = ChannelCategory.MOVIES,
            country = "España",
            language = "Español",
            streamUrl = "https://example.com/cinelatino.m3u8",
            currentProgram = "Cine HD",
            countryCode = com.example.data.CatalogCountryExtensions.inferChannelCountryCode(
                com.example.model.TvChannel(
                    id = "tmp",
                    number = "1",
                    name = "Cine Latino Abierto",
                    category = ChannelCategory.MOVIES,
                    country = "Global",
                    language = "Español",
                    streamUrl = "https://example.com/cinelatino.m3u8",
                    currentProgram = "Cine HD"
                )
            )
        )
        assertEquals("all", mixedChannel.countryCode)

        val gtUiState = com.example.ui.VexoraUiState(
            channels = CatalogDataSource.curatedChannels + mixedChannel,
            selectedCategory = ChannelCategory.GUATEMALA_IPTV
        )
        assertTrue(gtUiState.filteredChannels.isNotEmpty())
        assertTrue(gtUiState.filteredChannels.none { it.countryCode in setOf("es", "de", "uk", "fr", "it", "jp", "us") })
        assertTrue(gtUiState.filteredChannels.any { it.countryCode == "gt" })

        val ligaGtState = com.example.ui.VexoraUiState(
            channels = CatalogDataSource.curatedChannels + mixedChannel,
            selectedCategory = ChannelCategory.LIGA_GUATEMALA
        )
        assertTrue(ligaGtState.filteredChannels.any { it.countryCode == "gt" })
        assertTrue(ligaGtState.filteredChannels.none { it.countryCode == "de" || it.id == "global_spanish_generic" })

        val usaState = com.example.ui.VexoraUiState(
            channels = CatalogDataSource.curatedChannels + mixedChannel,
            selectedCategory = ChannelCategory.USA_IPTV
        )
        assertTrue(usaState.filteredChannels.isNotEmpty())
        assertTrue(usaState.filteredChannels.none { it.id == "ch_asia_cna" || it.id == "global_spanish_generic" || it.countryCode == "gt" })
        assertTrue(usaState.filteredChannels.all { it.countryCode == "us" })
    }

    @Test
    fun laLigaAndChampionsIptvUrlsAndCategoriesWork() {
        assertEquals(
            "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_spain.m3u8",
            CatalogDataSource.FREE_TV_SPAIN_M3U_URL
        )
        assertEquals(
            "https://www.tdtchannels.com/lists/tv.m3u8",
            CatalogDataSource.TDT_CHANNELS_SPAIN_M3U8_URL
        )
        assertEquals(
            "https://iptv-org.github.io/iptv/countries/es.m3u",
            CatalogDataSource.PUBLIC_SPAIN_M3U_URL
        )
        assertEquals(
            "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_uk.m3u8",
            CatalogDataSource.FREE_TV_UK_M3U_URL
        )
        assertEquals(
            "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_germany.m3u8",
            CatalogDataSource.FREE_TV_GERMANY_M3U_URL
        )
        assertEquals(
            "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_italy.m3u8",
            CatalogDataSource.FREE_TV_ITALY_M3U_URL
        )
        assertEquals(
            "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_france.m3u8",
            CatalogDataSource.FREE_TV_FRANCE_M3U_URL
        )

        val spainM3u = """
            #EXTM3U
            #EXTINF:-1 group-title="Deportes",Broken Ottera SSAI
            https://stream.ottera.tv/live?did=[DEVICE_ID]&ip=[IP]
            #EXTINF:-1 tvg-id="Teledeporte.es" group-title="Deportes",Teledeporte RTVE
            https://example.com/tdp.m3u8
            #EXTINF:-1 tvg-id="TopBarca.es" group-title="General",Top Barça TV
            https://example.com/topbarca.m3u8
        """.trimIndent()

        val parsed = M3uPlaylistFetcher().parseM3uContent(
            playlistId = "tdt_spain",
            content = spainM3u,
            maxChannels = 10,
            prioritizeSports = true
        )
        assertEquals(2, parsed.size)
        assertTrue(parsed.none { it.streamUrl.contains("[DEVICE_ID]") })
        assertTrue(parsed.any { it.name == "Top Barça TV" && it.categoryName == ChannelCategory.SPORTS.name })

        val spainLeagueState = com.example.ui.VexoraUiState(
            selectedCategory = ChannelCategory.SPANISH_LEAGUE
        )
        val spainIds = spainLeagueState.filteredChannels.map { it.id }.toSet()
        assertTrue(spainIds.contains("ch_es_realmadrid"))
        assertTrue(spainIds.contains("ch_es_top_barca"))
        assertTrue(spainLeagueState.filteredChannels.none { it.countryCode == "gt" })

        val championsState = com.example.ui.VexoraUiState(
            selectedCategory = ChannelCategory.CHAMPIONS_LEAGUE
        )
        val champIds = championsState.filteredChannels.map { it.id }.toSet()
        assertTrue(champIds.contains("ch_es_realmadrid"))
        assertTrue(champIds.contains("ch_es_top_barca"))
        assertTrue(champIds.contains("ch_us_golazo_network"))
        assertTrue(champIds.contains("ch_uk_dazn_women_champions"))
        assertTrue(championsState.filteredChannels.none { it.countryCode == "gt" })
    }

    @Test
    fun espnProCategoryAndSignalsWork() {
        val sampleM3u = """
            #EXTM3U
            #EXTINF:-1 group-title="News",Canal Noticias
            https://example.com/news.m3u8
            #EXTINF:-1 group-title="Sports",ESPN Deportes Latino
            https://example.com/espn_deportes.m3u8
            #EXTINF:-1 group-title="Sports",ESPN 2 Sur
            https://example.com/espn2.m3u8
        """.trimIndent()

        val parsed = M3uPlaylistFetcher().parseM3uContent(
            playlistId = "pub_espn",
            content = sampleM3u,
            maxChannels = 2,
            prioritizeCategory = ChannelCategory.ESPN_PRO
        )
        assertEquals(2, parsed.size)
        assertTrue(parsed.all { "ESPN" in it.name })

        val espnState = com.example.ui.VexoraUiState(
            selectedCategory = ChannelCategory.ESPN_PRO
        )
        assertTrue(espnState.filteredChannels.any { it.id == "ch_us_espn_ocho" })
        assertTrue(espnState.filteredChannels.all {
            "espn" in it.name.lowercase() || "the ocho" in it.name.lowercase()
        })
    }

    @Test
    fun requestedFourFeedsAndWeakSignalFilteringWork() {
        assertEquals(
            "https://aciptv.acvid.site/m3ulist/testchannel.m3u",
            CatalogDataSource.ACIPTV_TESTCHANNEL_M3U_URL
        )
        assertEquals(
            "https://iptv-org.github.io/iptv/categories/sports.m3u",
            CatalogDataSource.PUBLIC_SPORTS_M3U_URL
        )
        assertEquals(
            "https://iptv-org.github.io/iptv/countries/br.m3u",
            CatalogDataSource.PUBLIC_BRAZIL_M3U_URL
        )
        assertEquals(
            "https://iptv-org.github.io/iptv/languages/por.m3u",
            CatalogDataSource.PUBLIC_PORTUGUESE_M3U_URL
        )

        val multiLangM3u = """
            #EXTM3U
            #EXTINF:-1 group-title="Arabic",Weak HTTP Arabic
            http://example.com/arabic.m3u8
            #EXTINF:-1 group-title="Spanish",Canal Lento [Not 24/7]
            https://example.com/not247.m3u8
            #EXTINF:-1 group-title="Spanish",Canal Muerto NASA
            https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8
            #EXTINF:-1 group-title="Portuguese",Pluto TV Esportes
            https://jmp2.uk/plu-5f32d2db0af67400077f29c4.m3u8
            #EXTINF:-1 group-title="Undefined",FOX Sports 1080p
            https://d1jzu95oc8fgt3.cloudfront.net/FOX_Sports.m3u8
        """.trimIndent()

        val allKeptPrioritized = M3uPlaylistFetcher().parseM3uContent(
            playlistId = "pub_aciptv_all",
            content = multiLangM3u,
            maxChannels = 10,
            skipGeoBlocked = true,
            prioritizeSports = true,
            preferredGroups = setOf("Spanish", "Portuguese", "Undefined")
        )

        assertEquals(5, allKeptPrioritized.size)
        assertTrue(allKeptPrioritized.any { it.name.contains("Arabic") && it.streamUrl.startsWith("http://") })
        assertTrue(allKeptPrioritized.any { it.name.contains("FOX Sports") })
        assertTrue(allKeptPrioritized.any { it.name.contains("Pluto TV Esportes") && it.language == "Portugués" })
        // Non-preferred group channel ("Arabic") is kept in secondary AFTER preferred groups
        assertEquals("Weak HTTP Arabic", allKeptPrioritized.last().name)

        val strongOnly = M3uPlaylistFetcher().parseM3uContent(
            playlistId = "pub_aciptv",
            content = multiLangM3u,
            maxChannels = 10,
            skipGeoBlocked = true,
            prioritizeSports = true,
            skipWeakSignals = true,
            requireHttpsSignals = true,
            preferredGroups = setOf("Spanish", "Portuguese", "Undefined")
        )

        assertEquals(2, strongOnly.size)
        assertTrue(strongOnly.none { it.name.contains("Arabic") || it.name.contains("Lento") || it.name.contains("NASA") })
        assertTrue(strongOnly.any { it.name.contains("FOX Sports") })
        assertTrue(strongOnly.any { it.name.contains("Pluto TV Esportes") && it.language == "Portugués" })
    }

    @Test
    fun allPublicIptvFeeds_includesEveryPublicIptvUrlWithoutDuplicates() {
        val feeds = CatalogDataSource.allPublicIptvFeeds
        assertTrue("Expected at least 115 public IPTV feeds, got ${feeds.size}", feeds.size >= 115)

        val keys = feeds.map { it.feedKey }
        val urls = feeds.map { it.url }
        assertEquals("Feed keys must be unique", keys.size, keys.toSet().size)
        assertEquals("Feed URLs must be unique", urls.size, urls.toSet().size)
        assertTrue("All public IPTV URLs must use HTTPS", urls.all { it.startsWith("https://") })

        val urlSet = urls.toSet()
        listOf(
            CatalogDataSource.ACIPTV_TESTCHANNEL_M3U_URL,
            CatalogDataSource.PUBLIC_SPORTS_M3U_URL,
            CatalogDataSource.PUBLIC_BRAZIL_M3U_URL,
            CatalogDataSource.PUBLIC_PORTUGUESE_M3U_URL,
            CatalogDataSource.PUBLIC_GUATEMALA_M3U_URL,
            CatalogDataSource.TDT_CHANNELS_SPAIN_M3U8_URL,
            CatalogDataSource.FREE_TV_IPTV_M3U_URL,
            CatalogDataSource.FREE_TV_SPAIN_M3U_URL,
            CatalogDataSource.FREE_TV_USA_M3U_URL,
            CatalogDataSource.FREE_TV_JAPAN_M3U_URL,
            CatalogDataSource.IPTV_ORG_INDEX_M3U_URL,
            CatalogDataSource.IPTV_ORG_CATEGORY_M3U_URL,
            CatalogDataSource.IPTV_ORG_COUNTRY_M3U_URL,
            CatalogDataSource.IPTV_ORG_LANGUAGE_M3U_URL,
            CatalogDataSource.PUBLIC_NEWS_M3U_URL,
            CatalogDataSource.PUBLIC_MOVIES_M3U_URL,
            CatalogDataSource.PUBLIC_SERIES_M3U_URL,
            CatalogDataSource.PUBLIC_DOCUMENTARY_M3U_URL,
            CatalogDataSource.PUBLIC_MUSIC_M3U_URL,
            CatalogDataSource.PUBLIC_SCIENCE_M3U_URL,
            CatalogDataSource.APSATTV_SAMSUNG_M3U_URL,
            CatalogDataSource.APSATTV_ROKU_M3U_URL,
            CatalogDataSource.APSATTV_TUBI_M3U_URL,
            CatalogDataSource.APSATTV_LG_M3U_URL,
            CatalogDataSource.APSATTV_VIZIO_M3U_URL,
            CatalogDataSource.APSATTV_RAKUTEN_M3U_URL,
            CatalogDataSource.APSATTV_DISTRO_M3U_URL,
            CatalogDataSource.APSATTV_LOCALNOW_M3U_URL,
            CatalogDataSource.APSATTV_XIAOMI_M3U_URL,
            CatalogDataSource.APSATTV_CINEVERSE_M3U_URL,
            CatalogDataSource.APSATTV_FIRETV_M3U_URL,
            CatalogDataSource.APSATTV_REDBOX_M3U_URL,
            CatalogDataSource.APSATTV_KLOWD_M3U_URL,
            CatalogDataSource.APSATTV_PLUTO_M3U_URL,
            CatalogDataSource.APSATTV_PLEX_M3U_URL,
            CatalogDataSource.APSATTV_XUMO_M3U_URL,
            CatalogDataSource.APSATTV_STIRR_M3U_URL,
            CatalogDataSource.APSATTV_TCLPLUS_M3U_URL,
            CatalogDataSource.APSATTV_TCL_M3U_URL,
            CatalogDataSource.APSATTV_TABLO_M3U_URL,
            CatalogDataSource.APSATTV_SSUNGSG_M3U_URL,
            CatalogDataSource.APSATTV_SSUNGTH_M3U_URL,
            CatalogDataSource.APSATTV_SSUNGPH_M3U_URL
        ).forEach { expectedUrl ->
            assertTrue("Missing public IPTV feed URL: $expectedUrl", urlSet.contains(expectedUrl))
        }
    }

    @Test
    fun ultraCollection_containsHorrorActionMoviesAndSeriesWithValidStreams() {
        val items = com.example.data.CatalogUltraCollection.extraItems
        assertTrue("Expected at least 18 items in CatalogUltraCollection", items.size >= 18)

        val ids = items.map { it.id }
        assertEquals("CatalogUltraCollection IDs must be unique", ids.size, ids.toSet().size)

        val actionItems = items.filter { it.genre == com.example.model.SeriesGenre.ACTION }
        val horrorItems = items.filter { it.genre == com.example.model.SeriesGenre.HORROR }
        val movieOrSciFiOrAnim = items.filter {
            it.genre == com.example.model.SeriesGenre.MOVIES ||
                it.genre == com.example.model.SeriesGenre.ANIMATION ||
                it.genre == com.example.model.SeriesGenre.SCI_FI ||
                it.genre == com.example.model.SeriesGenre.MYSTERY
        }

        assertTrue("Expected at least 6 action movies (1973+)", actionItems.size >= 6)
        assertTrue("All action movies must be >= 1973", actionItems.all { it.year >= 1973 })
        assertTrue("Expected at least 6 horror movies/series", horrorItems.size >= 6)
        assertTrue("Expected movies, animation, sci-fi & mystery series", movieOrSciFiOrAnim.size >= 4)

        val allSeriesIds = CatalogDataSource.curatedSeries.map { it.id }
        assertEquals("All curatedSeries IDs must be unique", allSeriesIds.size, allSeriesIds.toSet().size)
        assertTrue(allSeriesIds.toSet().containsAll(ids))

        items.forEach { series ->
            assertTrue("${series.id} must have episodes", series.episodes.isNotEmpty())
            assertTrue("${series.id} must have creator", series.creator.isNotBlank())
            series.episodes.forEach { ep ->
                assertTrue("${ep.id} must use https://", ep.streamUrl.startsWith("https://"))
            }
        }
    }

    @Test
    fun vexoraUiState_filtersAndSearchMatchAccurately() {
        val state = com.example.ui.VexoraUiState(
            searchQuery = "Shaolin"
        )
        assertTrue(state.spanishLeagueChannels.isNotEmpty())
        assertTrue(state.guatemalaChannels.isNotEmpty())
        assertTrue(state.usaChannels.isNotEmpty())
        assertTrue(state.horrorAndSeriesLiveChannels.isNotEmpty())
        assertTrue(
            "Search for Shaolin should find new action movies",
            state.searchMatchingSeries.any { it.id == "mov_ultra_heroes_east_1978" }
        )
        val horrorSearchState = com.example.ui.VexoraUiState(searchQuery = "Mesías")
        assertTrue(
            "Search for Mesías should find new horror movies",
            horrorSearchState.searchMatchingSeries.any { it.id == "mov_ultra2_messiah_of_evil_1973" }
        )
    }

    @Test
    fun ultraWave2_containsVerifiedNewHorrorActionSciFiAndSeries() {
        val wave2 = com.example.data.CatalogUltraWave2.extraItems
        assertTrue("Expected at least 14 items in CatalogUltraWave2", wave2.size >= 14)

        val ids = wave2.map { it.id }
        assertEquals("CatalogUltraWave2 IDs must be unique", ids.size, ids.toSet().size)

        val allIds = CatalogDataSource.curatedSeries.map { it.id }
        assertEquals("All curatedSeries IDs must stay unique", allIds.size, allIds.toSet().size)
        assertTrue(allIds.toSet().containsAll(ids))

        wave2.forEach { series ->
            assertTrue("${series.id} must have episodes", series.episodes.isNotEmpty())
            assertTrue("${series.id} must have archiveIdentifier", !series.archiveIdentifier.isNullOrBlank())
            series.episodes.forEach { ep ->
                assertTrue("${ep.id} must use https://", ep.streamUrl.startsWith("https://"))
            }
        }
    }

    @Test
    fun wifiIpv4FirstDnsOrdering_prioritizesIpv4BeforeIpv6() {
        val v6 = java.net.InetAddress.getByName("2606:4700:4700::1111")
        val v4 = java.net.InetAddress.getByName("1.1.1.1")
        val v6b = java.net.InetAddress.getByName("2606:4700:4700::1001")
        val v4b = java.net.InetAddress.getByName("1.0.0.1")

        val ordered = com.example.data.VexoraNetworkTuning.orderAddressesIpv4First(listOf(v6, v4, v6b, v4b))
        assertEquals(listOf(v4, v4b, v6, v6b), ordered)
    }

    @Test
    fun sportsM3uFeed_isPrioritizedFirstWithVerificationAndAudioOnlyStreamsAreFiltered() {
        val firstFeed = CatalogDataSource.allPublicIptvFeeds.first()
        assertEquals("https://iptv-org.github.io/iptv/categories/sports.m3u", firstFeed.url)
        assertTrue(firstFeed.verifySignalStrength)

        com.example.data.StreamResilienceEngine.clearStreamHeadersForTesting()
        val m3uSample = """
            #EXTM3U
            #EXTINF:-1 group-title="Sports",Sports Radio Audio Only
            https://radio.example.com/stream.mp3
            #EXTINF:-1 tvg-id="FoxSportsHD.us" group-title="Sports",Sports HD Stream
            https://cdn-sports.example.com/live/master.m3u8|User-Agent=VexoraSport/3.0&Referer=https%3A%2F%2Fsports.example.com%2F
        """.trimIndent()

        val parsed = M3uPlaylistFetcher().parseM3uContent(
            playlistId = "pub_sports",
            content = m3uSample,
            maxChannels = 10,
            skipGeoBlocked = true,
            prioritizeSports = true,
            skipWeakSignals = true
        )
        assertEquals(1, parsed.size)
        assertEquals("https://cdn-sports.example.com/live/master.m3u8", parsed[0].streamUrl)
        val headers = com.example.data.StreamResilienceEngine.resolveHeadersForUrl(parsed[0].streamUrl)
        assertEquals("VexoraSport/3.0", headers?.userAgent)
        assertEquals("https://sports.example.com/", headers?.referrer)
        com.example.data.StreamResilienceEngine.clearStreamHeadersForTesting()
    }

    @Test
    fun coreGlobalPublicIptvFeeds_areVerifiedAndPrioritized() {
        val feeds = CatalogDataSource.allPublicIptvFeeds
        val spaFeed = feeds.first { it.url == CatalogDataSource.PUBLIC_SPANISH_M3U_URL }
        val freeTvFeed = feeds.first { it.url == CatalogDataSource.FREE_TV_IPTV_M3U_URL }
        val indexFeed = feeds.first { it.url == CatalogDataSource.IPTV_ORG_INDEX_M3U_URL }

        assertTrue(spaFeed.verifySignalStrength)
        assertTrue(freeTvFeed.verifySignalStrength)
        assertTrue(indexFeed.verifySignalStrength)
        assertTrue("free_tv_iptv should be in top priority tier", feeds.indexOf(freeTvFeed) < 15)
    }

    @Test
    fun evaluateCleanupBatch_prunesDeadAndWeakChannelsAndProtectsOfflineState() {
        val fetcher = M3uPlaylistFetcher()
        val mixed = fetcher.evaluateCleanupBatch(
            samples = listOf(
                com.example.data.ChannelSignalHealthSample("ch_fast", "https://cdn.example.com/a.m3u8", true, 420L),
                com.example.data.ChannelSignalHealthSample("ch_slow", "https://cdn.example.com/b.m3u8", true, 2_900L),
                com.example.data.ChannelSignalHealthSample("ch_dead", "https://cdn.example.com/c.m3u8", false, -1L)
            ),
            knownDeadIds = setOf("ch_known_bad"),
            weakLatencyThresholdMs = 2_200L
        )
        assertTrue(mixed.hadConnectivity)
        assertEquals(1, mixed.aliveCount)
        assertEquals(2, mixed.deadCount)
        assertEquals(1, mixed.weakCount)
        assertEquals(setOf("ch_known_bad", "ch_slow", "ch_dead"), mixed.removedChannelIds)

        val offline = fetcher.evaluateCleanupBatch(
            samples = listOf(
                com.example.data.ChannelSignalHealthSample("ch_1", "https://cdn.example.com/1.m3u8", false, -1L),
                com.example.data.ChannelSignalHealthSample("ch_2", "https://cdn.example.com/2.m3u8", false, -1L)
            ),
            knownDeadIds = setOf("ch_known_bad"),
            weakLatencyThresholdMs = 2_200L
        )
        assertTrue(!offline.hadConnectivity)
        assertEquals(setOf("ch_known_bad"), offline.removedChannelIds)
    }
}
