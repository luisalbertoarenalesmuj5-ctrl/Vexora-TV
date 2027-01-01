package com.example.data

import com.example.R
import com.example.model.ChannelCategory
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvChannel
import com.example.model.TvSeries

object CatalogDataSource {

    const val PUBLIC_SPANISH_M3U_URL = "https://iptv-org.github.io/iptv/languages/spa.m3u"
    const val PUBLIC_MOVIES_M3U_URL = "https://iptv-org.github.io/iptv/categories/movies.m3u"
    const val PUBLIC_SERIES_M3U_URL = "https://iptv-org.github.io/iptv/categories/series.m3u"
    const val PUBLIC_CLASSIC_M3U_URL = "https://iptv-org.github.io/iptv/categories/classic.m3u"
    const val PUBLIC_SPORTS_M3U_URL = "https://iptv-org.github.io/iptv/categories/sports.m3u"
    const val PUBLIC_NEWS_M3U_URL = "https://iptv-org.github.io/iptv/categories/news.m3u"
    const val PUBLIC_ENTERTAINMENT_M3U_URL = "https://iptv-org.github.io/iptv/categories/entertainment.m3u"
    const val PUBLIC_KIDS_M3U_URL = "https://iptv-org.github.io/iptv/categories/kids.m3u"
    const val PUBLIC_ANIMATION_M3U_URL = "https://iptv-org.github.io/iptv/categories/animation.m3u"
    const val PUBLIC_COMEDY_M3U_URL = "https://iptv-org.github.io/iptv/categories/comedy.m3u"
    const val PUBLIC_DOCUMENTARY_M3U_URL = "https://iptv-org.github.io/iptv/categories/documentary.m3u"
    const val PUBLIC_MUSIC_M3U_URL = "https://iptv-org.github.io/iptv/categories/music.m3u"
    const val PUBLIC_SCIENCE_M3U_URL = "https://iptv-org.github.io/iptv/categories/science.m3u"
    const val PUBLIC_FAMILY_M3U_URL = "https://iptv-org.github.io/iptv/categories/family.m3u"
    const val PUBLIC_GENERAL_M3U_URL = "https://iptv-org.github.io/iptv/categories/general.m3u"
    const val PUBLIC_LIFESTYLE_M3U_URL = "https://iptv-org.github.io/iptv/categories/lifestyle.m3u"
    const val PUBLIC_TRAVEL_M3U_URL = "https://iptv-org.github.io/iptv/categories/travel.m3u"
    const val PUBLIC_CULTURE_M3U_URL = "https://iptv-org.github.io/iptv/categories/culture.m3u"
    const val PUBLIC_EDUCATION_M3U_URL = "https://iptv-org.github.io/iptv/categories/education.m3u"
    const val PUBLIC_COOKING_M3U_URL = "https://iptv-org.github.io/iptv/categories/cooking.m3u"
    const val PUBLIC_WEATHER_M3U_URL = "https://iptv-org.github.io/iptv/categories/weather.m3u"
    const val PUBLIC_AUTO_M3U_URL = "https://iptv-org.github.io/iptv/categories/auto.m3u"
    const val PUBLIC_BUSINESS_M3U_URL = "https://iptv-org.github.io/iptv/categories/business.m3u"
    const val PUBLIC_LEGISLATIVE_M3U_URL = "https://iptv-org.github.io/iptv/categories/legislative.m3u"
    const val PUBLIC_OUTDOOR_M3U_URL = "https://iptv-org.github.io/iptv/categories/outdoor.m3u"
    const val PUBLIC_RELAX_M3U_URL = "https://iptv-org.github.io/iptv/categories/relax.m3u"
    const val PUBLIC_RELIGIOUS_M3U_URL = "https://iptv-org.github.io/iptv/categories/religious.m3u"
    const val PUBLIC_SHOP_M3U_URL = "https://iptv-org.github.io/iptv/categories/shop.m3u"

    const val PUBLIC_SPAIN_M3U_URL = "https://iptv-org.github.io/iptv/countries/es.m3u"
    const val TDT_CHANNELS_SPAIN_M3U8_URL = "https://www.tdtchannels.com/lists/tv.m3u8"
    const val FREE_TV_SPAIN_M3U_URL = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_spain.m3u8"
    const val FREE_TV_UK_M3U_URL = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_uk.m3u8"
    const val FREE_TV_GERMANY_M3U_URL = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_germany.m3u8"
    const val FREE_TV_ITALY_M3U_URL = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_italy.m3u8"
    const val FREE_TV_FRANCE_M3U_URL = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_france.m3u8"
    const val FREE_TV_JAPAN_M3U_URL = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_japan.m3u8"
    const val PUBLIC_GUATEMALA_M3U_URL = "https://iptv-org.github.io/iptv/countries/gt.m3u"
    const val PUBLIC_USA_M3U_URL = "https://iptv-org.github.io/iptv/countries/us.m3u"
    const val PUBLIC_EL_SALVADOR_M3U_URL = "https://iptv-org.github.io/iptv/countries/sv.m3u"
    const val PUBLIC_HONDURAS_M3U_URL = "https://iptv-org.github.io/iptv/countries/hn.m3u"
    const val PUBLIC_COSTA_RICA_M3U_URL = "https://iptv-org.github.io/iptv/countries/cr.m3u"
    const val PUBLIC_PANAMA_M3U_URL = "https://iptv-org.github.io/iptv/countries/pa.m3u"
    const val IPTV_ORG_INDEX_M3U_URL = "https://iptv-org.github.io/iptv/index.m3u"
    const val IPTV_ORG_CATEGORY_M3U_URL = "https://iptv-org.github.io/iptv/index.category.m3u"
    const val IPTV_ORG_COUNTRY_M3U_URL = "https://iptv-org.github.io/iptv/index.country.m3u"
    const val IPTV_ORG_LANGUAGE_M3U_URL = "https://iptv-org.github.io/iptv/index.language.m3u"
    const val FREE_TV_IPTV_M3U_URL = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlist.m3u8"
    const val FREE_TV_USA_M3U_URL = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_usa.m3u8"
    const val ACIPTV_TESTCHANNEL_M3U_URL = "https://aciptv.acvid.site/m3ulist/testchannel.m3u"
    const val PUBLIC_BRAZIL_M3U_URL = "https://iptv-org.github.io/iptv/countries/br.m3u"
    const val PUBLIC_PORTUGUESE_M3U_URL = "https://iptv-org.github.io/iptv/languages/por.m3u"

    const val APSATTV_SAMSUNG_M3U_URL = "https://www.apsattv.com/ssungusa.m3u"
    const val APSATTV_ROKU_M3U_URL = "https://www.apsattv.com/rok.m3u"
    const val APSATTV_TUBI_M3U_URL = "https://www.apsattv.com/tubi.m3u"
    const val APSATTV_LG_M3U_URL = "https://www.apsattv.com/lg.m3u"
    const val APSATTV_VIZIO_M3U_URL = "https://www.apsattv.com/vizio.m3u"
    const val APSATTV_RAKUTEN_M3U_URL = "https://www.apsattv.com/rakuten.m3u"
    const val APSATTV_DISTRO_M3U_URL = "https://www.apsattv.com/distro.m3u"
    const val APSATTV_LOCALNOW_M3U_URL = "https://www.apsattv.com/localnow.m3u"
    const val APSATTV_XIAOMI_M3U_URL = "https://www.apsattv.com/xiaomi.m3u"
    const val APSATTV_CINEVERSE_M3U_URL = "https://www.apsattv.com/cineverse.m3u"
    const val APSATTV_FIRETV_M3U_URL = "https://www.apsattv.com/firetv.m3u"
    const val APSATTV_REDBOX_M3U_URL = "https://www.apsattv.com/redbox.m3u"
    const val APSATTV_KLOWD_M3U_URL = "https://www.apsattv.com/klowd.m3u"
    const val APSATTV_PLUTO_M3U_URL = "https://www.apsattv.com/pluto.m3u"
    const val APSATTV_PLEX_M3U_URL = "https://www.apsattv.com/plex.m3u"
    const val APSATTV_XUMO_M3U_URL = "https://www.apsattv.com/xumo.m3u"
    const val APSATTV_STIRR_M3U_URL = "https://www.apsattv.com/stirr.m3u"
    const val APSATTV_TCLPLUS_M3U_URL = "https://www.apsattv.com/tclplus.m3u"
    const val APSATTV_TCL_M3U_URL = "https://www.apsattv.com/tcl.m3u"
    const val APSATTV_TABLO_M3U_URL = "https://www.apsattv.com/tablo.m3u"
    const val APSATTV_SSUNGSG_M3U_URL = "https://www.apsattv.com/ssungsg.m3u"
    const val APSATTV_SSUNGTH_M3U_URL = "https://www.apsattv.com/ssungth.m3u"
    const val APSATTV_SSUNGPH_M3U_URL = "https://www.apsattv.com/ssungph.m3u"
    const val BUDDY_TUBI_ALL_M3U_URL = "https://raw.githubusercontent.com/BuddyChewChew/app-m3u-generator/refs/heads/main/playlists/tubi_all.m3u"
    const val BUDDY_SAMSUNG_US_M3U_URL = "https://raw.githubusercontent.com/BuddyChewChew/app-m3u-generator/main/playlists/samsungtvplus_us.m3u"
    const val BUDDY_PLUTO_US_M3U_URL = "https://raw.githubusercontent.com/BuddyChewChew/app-m3u-generator/main/playlists/plutotv_us.m3u"

    private val aciptvPreferredGroups = setOf("Spanish", "Portuguese", "Undefined", "English")

    val allPublicIptvFeeds: List<VexoraRepository.PublicFeedBatchItem> = listOf(
        // 1. User-requested Sports & Priority live feeds (verified HD signals first)
        VexoraRepository.PublicFeedBatchItem("sports", PUBLIC_SPORTS_M3U_URL, ChannelCategory.SPORTS, "Deportes Mundial • HD", 5_000, prioritizeSports = true, verifySignalStrength = true),
        VexoraRepository.PublicFeedBatchItem("aciptv", ACIPTV_TESTCHANNEL_M3U_URL, ChannelCategory.ENTERTAINMENT, "Español / Portugués / HD", 15_000, prioritizeSports = true, preferredGroups = aciptvPreferredGroups),
        VexoraRepository.PublicFeedBatchItem("br", PUBLIC_BRAZIL_M3U_URL, ChannelCategory.ENTERTAINMENT, "Portugués • Brasil", 5_000, prioritizeSports = true, forcedCountryCode = "br", forcedCountryLabel = "Brasil"),
        VexoraRepository.PublicFeedBatchItem("por", PUBLIC_PORTUGUESE_M3U_URL, ChannelCategory.ENTERTAINMENT, "Portugués", 5_000, prioritizeSports = true),
        VexoraRepository.PublicFeedBatchItem("gt", PUBLIC_GUATEMALA_M3U_URL, ChannelCategory.ENTERTAINMENT, "Español • Guatemala", 2_000, prioritizeSports = true, forcedCountryCode = "gt", forcedCountryLabel = "Guatemala", verifySignalStrength = true),
        VexoraRepository.PublicFeedBatchItem("free_tv_es", FREE_TV_SPAIN_M3U_URL, ChannelCategory.ENTERTAINMENT, "Free-TV España • HD", 2_000, prioritizeSports = true, forcedCountryCode = "es", forcedCountryLabel = "España", verifySignalStrength = true),
        VexoraRepository.PublicFeedBatchItem("tdt_es", TDT_CHANNELS_SPAIN_M3U8_URL, ChannelCategory.ENTERTAINMENT, "TDT España • HD", 2_000, prioritizeSports = true, forcedCountryCode = "es", forcedCountryLabel = "España", verifySignalStrength = true),
        VexoraRepository.PublicFeedBatchItem("es_iptv", PUBLIC_SPAIN_M3U_URL, ChannelCategory.SPORTS, "España • IPTV ORG", 2_000, prioritizeSports = true, forcedCountryCode = "es", forcedCountryLabel = "España", verifySignalStrength = true),

        // 2. Americas, LATAM, USA & Canada + Global verified feeds
        VexoraRepository.PublicFeedBatchItem("us_iptv", PUBLIC_USA_M3U_URL, ChannelCategory.ENTERTAINMENT, "Inglés / Español • EE. UU.", 5_000, prioritizeSports = true, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos", verifySignalStrength = true),
        VexoraRepository.PublicFeedBatchItem("free_tv_usa", FREE_TV_USA_M3U_URL, ChannelCategory.ENTERTAINMENT, "Free-TV EE. UU. • HD", 2_000, prioritizeSports = true, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos", verifySignalStrength = true),
        VexoraRepository.PublicFeedBatchItem("spa", PUBLIC_SPANISH_M3U_URL, ChannelCategory.ENTERTAINMENT, "Español • IPTV ORG", 5_000, prioritizeSports = true, verifySignalStrength = true),
        VexoraRepository.PublicFeedBatchItem("free_tv_iptv", FREE_TV_IPTV_M3U_URL, ChannelCategory.ENTERTAINMENT, "Free-TV IPTV • Global", 5_000, prioritizeSports = true, verifySignalStrength = true),
        VexoraRepository.PublicFeedBatchItem("mx", "https://iptv-org.github.io/iptv/countries/mx.m3u", ChannelCategory.SPORTS, "Español • México", 2_000, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, forcedCountryCode = "mx", forcedCountryLabel = "México"),
        VexoraRepository.PublicFeedBatchItem("ar", "https://iptv-org.github.io/iptv/countries/ar.m3u", ChannelCategory.SPORTS, "Español • Argentina", 2_000, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, forcedCountryCode = "ar", forcedCountryLabel = "Argentina"),
        VexoraRepository.PublicFeedBatchItem("co", "https://iptv-org.github.io/iptv/countries/co.m3u", ChannelCategory.SPORTS, "Español • Colombia", 2_000, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, forcedCountryCode = "co", forcedCountryLabel = "Colombia"),
        VexoraRepository.PublicFeedBatchItem("pe", "https://iptv-org.github.io/iptv/countries/pe.m3u", ChannelCategory.SPORTS, "Español • Perú", 2_000, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, forcedCountryCode = "pe", forcedCountryLabel = "Perú"),
        VexoraRepository.PublicFeedBatchItem("cl", "https://iptv-org.github.io/iptv/countries/cl.m3u", ChannelCategory.SPORTS, "Español • Chile", 2_000, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, forcedCountryCode = "cl", forcedCountryLabel = "Chile"),
        VexoraRepository.PublicFeedBatchItem("ec", "https://iptv-org.github.io/iptv/countries/ec.m3u", ChannelCategory.ENTERTAINMENT, "Español • Ecuador", 1_500, prioritizeSports = true, forcedCountryCode = "ec", forcedCountryLabel = "Ecuador"),
        VexoraRepository.PublicFeedBatchItem("uy", "https://iptv-org.github.io/iptv/countries/uy.m3u", ChannelCategory.ENTERTAINMENT, "Español • Uruguay", 1_500, prioritizeSports = true, forcedCountryCode = "uy", forcedCountryLabel = "Uruguay"),
        VexoraRepository.PublicFeedBatchItem("ve", "https://iptv-org.github.io/iptv/countries/ve.m3u", ChannelCategory.ENTERTAINMENT, "Español • Venezuela", 1_500, prioritizeSports = true, forcedCountryCode = "ve", forcedCountryLabel = "Venezuela"),
        VexoraRepository.PublicFeedBatchItem("bo", "https://iptv-org.github.io/iptv/countries/bo.m3u", ChannelCategory.ENTERTAINMENT, "Español • Bolivia", 1_500, prioritizeSports = true, forcedCountryCode = "bo", forcedCountryLabel = "Bolivia"),
        VexoraRepository.PublicFeedBatchItem("py", "https://iptv-org.github.io/iptv/countries/py.m3u", ChannelCategory.ENTERTAINMENT, "Español • Paraguay", 1_500, prioritizeSports = true, forcedCountryCode = "py", forcedCountryLabel = "Paraguay"),
        VexoraRepository.PublicFeedBatchItem("sv", PUBLIC_EL_SALVADOR_M3U_URL, ChannelCategory.ENTERTAINMENT, "Español • El Salvador", 1_000, prioritizeSports = true, forcedCountryCode = "sv", forcedCountryLabel = "El Salvador"),
        VexoraRepository.PublicFeedBatchItem("hn", PUBLIC_HONDURAS_M3U_URL, ChannelCategory.ENTERTAINMENT, "Español • Honduras", 1_000, prioritizeSports = true, forcedCountryCode = "hn", forcedCountryLabel = "Honduras"),
        VexoraRepository.PublicFeedBatchItem("cr", PUBLIC_COSTA_RICA_M3U_URL, ChannelCategory.ENTERTAINMENT, "Español • Costa Rica", 1_000, prioritizeSports = true, forcedCountryCode = "cr", forcedCountryLabel = "Costa Rica"),
        VexoraRepository.PublicFeedBatchItem("pa", PUBLIC_PANAMA_M3U_URL, ChannelCategory.ENTERTAINMENT, "Español • Panamá", 1_000, prioritizeSports = true, forcedCountryCode = "pa", forcedCountryLabel = "Panamá"),
        VexoraRepository.PublicFeedBatchItem("ni", "https://iptv-org.github.io/iptv/countries/ni.m3u", ChannelCategory.ENTERTAINMENT, "Español • Nicaragua", 1_000, prioritizeSports = true, forcedCountryCode = "ni", forcedCountryLabel = "Nicaragua"),
        VexoraRepository.PublicFeedBatchItem("do", "https://iptv-org.github.io/iptv/countries/do.m3u", ChannelCategory.ENTERTAINMENT, "Español • Rep. Dominicana", 1_000, prioritizeSports = true, forcedCountryCode = "do", forcedCountryLabel = "República Dominicana"),
        VexoraRepository.PublicFeedBatchItem("cu", "https://iptv-org.github.io/iptv/countries/cu.m3u", ChannelCategory.ENTERTAINMENT, "Español • Cuba", 1_000, prioritizeSports = true, forcedCountryCode = "cu", forcedCountryLabel = "Cuba"),
        VexoraRepository.PublicFeedBatchItem("pr", "https://iptv-org.github.io/iptv/countries/pr.m3u", ChannelCategory.ENTERTAINMENT, "Español • Puerto Rico", 1_000, prioritizeSports = true, forcedCountryCode = "pr", forcedCountryLabel = "Puerto Rico"),
        VexoraRepository.PublicFeedBatchItem("ca", "https://iptv-org.github.io/iptv/countries/ca.m3u", ChannelCategory.ENTERTAINMENT, "Canadá", 2_000, prioritizeSports = true, forcedCountryCode = "ca", forcedCountryLabel = "Canadá"),

        // 3. All IPTV-ORG Topic Categories
        VexoraRepository.PublicFeedBatchItem("cat_movies", PUBLIC_MOVIES_M3U_URL, ChannelCategory.MOVIES, "Cine Internacional", 3_000, prioritizeCategory = ChannelCategory.HORROR),
        VexoraRepository.PublicFeedBatchItem("cat_series", PUBLIC_SERIES_M3U_URL, ChannelCategory.SERIES, "Series TV", 3_000, prioritizeCategory = ChannelCategory.SERIES),
        VexoraRepository.PublicFeedBatchItem("cat_classic", PUBLIC_CLASSIC_M3U_URL, ChannelCategory.SERIES, "Clásicos TV", 2_000),
        VexoraRepository.PublicFeedBatchItem("cat_news", PUBLIC_NEWS_M3U_URL, ChannelCategory.NEWS, "Noticias Mundial", 3_000),
        VexoraRepository.PublicFeedBatchItem("cat_entertainment", PUBLIC_ENTERTAINMENT_M3U_URL, ChannelCategory.ENTERTAINMENT, "Entretenimiento", 3_000),
        VexoraRepository.PublicFeedBatchItem("cat_kids", PUBLIC_KIDS_M3U_URL, ChannelCategory.ENTERTAINMENT, "Infantil", 2_000),
        VexoraRepository.PublicFeedBatchItem("cat_animation", PUBLIC_ANIMATION_M3U_URL, ChannelCategory.SERIES, "Animación", 2_000),
        VexoraRepository.PublicFeedBatchItem("cat_comedy", PUBLIC_COMEDY_M3U_URL, ChannelCategory.ENTERTAINMENT, "Comedia", 2_000),
        VexoraRepository.PublicFeedBatchItem("cat_documentary", PUBLIC_DOCUMENTARY_M3U_URL, ChannelCategory.DOCUMENTARY, "Documentales", 3_000),
        VexoraRepository.PublicFeedBatchItem("cat_music", PUBLIC_MUSIC_M3U_URL, ChannelCategory.MUSIC, "Música 24/7", 3_000),
        VexoraRepository.PublicFeedBatchItem("cat_science", PUBLIC_SCIENCE_M3U_URL, ChannelCategory.DOCUMENTARY, "Ciencia y Espacio", 2_000),
        VexoraRepository.PublicFeedBatchItem("cat_family", PUBLIC_FAMILY_M3U_URL, ChannelCategory.ENTERTAINMENT, "Familia", 2_000),
        VexoraRepository.PublicFeedBatchItem("cat_general", PUBLIC_GENERAL_M3U_URL, ChannelCategory.ENTERTAINMENT, "General", 3_000),
        VexoraRepository.PublicFeedBatchItem("cat_lifestyle", PUBLIC_LIFESTYLE_M3U_URL, ChannelCategory.ENTERTAINMENT, "Estilo de vida", 2_000),
        VexoraRepository.PublicFeedBatchItem("cat_travel", PUBLIC_TRAVEL_M3U_URL, ChannelCategory.DOCUMENTARY, "Viajes", 2_000),
        VexoraRepository.PublicFeedBatchItem("cat_culture", PUBLIC_CULTURE_M3U_URL, ChannelCategory.DOCUMENTARY, "Cultura", 2_000),
        VexoraRepository.PublicFeedBatchItem("cat_education", PUBLIC_EDUCATION_M3U_URL, ChannelCategory.DOCUMENTARY, "Educación", 2_000),
        VexoraRepository.PublicFeedBatchItem("cat_cooking", PUBLIC_COOKING_M3U_URL, ChannelCategory.ENTERTAINMENT, "Cocina", 2_000),
        VexoraRepository.PublicFeedBatchItem("cat_weather", PUBLIC_WEATHER_M3U_URL, ChannelCategory.NEWS, "Clima", 1_500),
        VexoraRepository.PublicFeedBatchItem("cat_auto", PUBLIC_AUTO_M3U_URL, ChannelCategory.SPORTS, "Motor y Autos", 1_500),
        VexoraRepository.PublicFeedBatchItem("cat_business", PUBLIC_BUSINESS_M3U_URL, ChannelCategory.NEWS, "Negocios", 2_000),
        VexoraRepository.PublicFeedBatchItem("cat_legislative", PUBLIC_LEGISLATIVE_M3U_URL, ChannelCategory.NEWS, "Legislativo", 1_500),
        VexoraRepository.PublicFeedBatchItem("cat_outdoor", PUBLIC_OUTDOOR_M3U_URL, ChannelCategory.SPORTS, "Aire libre", 1_500),
        VexoraRepository.PublicFeedBatchItem("cat_relax", PUBLIC_RELAX_M3U_URL, ChannelCategory.MUSIC, "Relax", 1_500),
        VexoraRepository.PublicFeedBatchItem("cat_religious", PUBLIC_RELIGIOUS_M3U_URL, ChannelCategory.ENTERTAINMENT, "Religioso / Fe", 2_000),
        VexoraRepository.PublicFeedBatchItem("cat_shop", PUBLIC_SHOP_M3U_URL, ChannelCategory.ENTERTAINMENT, "Compras TV", 1_500),

        // 4. Europe & Asia Countries + Free-TV Country Playlists
        VexoraRepository.PublicFeedBatchItem("free_tv_uk", FREE_TV_UK_M3U_URL, ChannelCategory.ENTERTAINMENT, "Free-TV Reino Unido", 1_500, prioritizeSports = true, forcedCountryCode = "uk", forcedCountryLabel = "Reino Unido"),
        VexoraRepository.PublicFeedBatchItem("uk_iptv", "https://iptv-org.github.io/iptv/countries/uk.m3u", ChannelCategory.SPORTS, "Reino Unido", 2_000, prioritizeSports = true, forcedCountryCode = "uk", forcedCountryLabel = "Reino Unido"),
        VexoraRepository.PublicFeedBatchItem("free_tv_de", FREE_TV_GERMANY_M3U_URL, ChannelCategory.ENTERTAINMENT, "Free-TV Alemania", 1_500, prioritizeSports = true, forcedCountryCode = "de", forcedCountryLabel = "Alemania"),
        VexoraRepository.PublicFeedBatchItem("de_iptv", "https://iptv-org.github.io/iptv/countries/de.m3u", ChannelCategory.SPORTS, "Alemania", 2_000, prioritizeSports = true, forcedCountryCode = "de", forcedCountryLabel = "Alemania"),
        VexoraRepository.PublicFeedBatchItem("free_tv_it", FREE_TV_ITALY_M3U_URL, ChannelCategory.ENTERTAINMENT, "Free-TV Italia", 1_500, prioritizeSports = true, forcedCountryCode = "it", forcedCountryLabel = "Italia"),
        VexoraRepository.PublicFeedBatchItem("it_iptv", "https://iptv-org.github.io/iptv/countries/it.m3u", ChannelCategory.SPORTS, "Italia", 2_000, prioritizeSports = true, forcedCountryCode = "it", forcedCountryLabel = "Italia"),
        VexoraRepository.PublicFeedBatchItem("free_tv_fr", FREE_TV_FRANCE_M3U_URL, ChannelCategory.ENTERTAINMENT, "Free-TV Francia", 1_500, prioritizeSports = true, forcedCountryCode = "fr", forcedCountryLabel = "Francia"),
        VexoraRepository.PublicFeedBatchItem("fr_iptv", "https://iptv-org.github.io/iptv/countries/fr.m3u", ChannelCategory.SPORTS, "Francia", 2_000, prioritizeSports = true, forcedCountryCode = "fr", forcedCountryLabel = "Francia"),
        VexoraRepository.PublicFeedBatchItem("pt_iptv", "https://iptv-org.github.io/iptv/countries/pt.m3u", ChannelCategory.SPORTS, "Portugal", 1_500, prioritizeSports = true, forcedCountryCode = "pt", forcedCountryLabel = "Portugal"),
        VexoraRepository.PublicFeedBatchItem("free_tv_jp", FREE_TV_JAPAN_M3U_URL, ChannelCategory.ENTERTAINMENT, "Free-TV Japón", 1_500, prioritizeSports = true, forcedCountryCode = "jp", forcedCountryLabel = "Japón"),
        VexoraRepository.PublicFeedBatchItem("jp_iptv", "https://iptv-org.github.io/iptv/countries/jp.m3u", ChannelCategory.ENTERTAINMENT, "Japón", 1_500, prioritizeSports = true, forcedCountryCode = "jp", forcedCountryLabel = "Japón"),
        VexoraRepository.PublicFeedBatchItem("kr_iptv", "https://iptv-org.github.io/iptv/countries/kr.m3u", ChannelCategory.ENTERTAINMENT, "Corea del Sur", 1_500, prioritizeSports = true, forcedCountryCode = "kr", forcedCountryLabel = "Corea del Sur"),
        VexoraRepository.PublicFeedBatchItem("au_iptv", "https://iptv-org.github.io/iptv/countries/au.m3u", ChannelCategory.ENTERTAINMENT, "Australia", 1_500, prioritizeSports = true, forcedCountryCode = "au", forcedCountryLabel = "Australia"),
        VexoraRepository.PublicFeedBatchItem("nl_iptv", "https://iptv-org.github.io/iptv/countries/nl.m3u", ChannelCategory.ENTERTAINMENT, "Países Bajos", 1_500, prioritizeSports = true, forcedCountryCode = "nl", forcedCountryLabel = "Países Bajos"),
        VexoraRepository.PublicFeedBatchItem("be_iptv", "https://iptv-org.github.io/iptv/countries/be.m3u", ChannelCategory.ENTERTAINMENT, "Bélgica", 1_000, prioritizeSports = true, forcedCountryCode = "be", forcedCountryLabel = "Bélgica"),
        VexoraRepository.PublicFeedBatchItem("ch_iptv", "https://iptv-org.github.io/iptv/countries/ch.m3u", ChannelCategory.ENTERTAINMENT, "Suiza", 1_000, prioritizeSports = true, forcedCountryCode = "ch", forcedCountryLabel = "Suiza"),
        VexoraRepository.PublicFeedBatchItem("at_iptv", "https://iptv-org.github.io/iptv/countries/at.m3u", ChannelCategory.ENTERTAINMENT, "Austria", 1_000, prioritizeSports = true, forcedCountryCode = "at", forcedCountryLabel = "Austria"),
        VexoraRepository.PublicFeedBatchItem("pl_iptv", "https://iptv-org.github.io/iptv/countries/pl.m3u", ChannelCategory.ENTERTAINMENT, "Polonia", 1_500, prioritizeSports = true, forcedCountryCode = "pl", forcedCountryLabel = "Polonia"),
        VexoraRepository.PublicFeedBatchItem("se_iptv", "https://iptv-org.github.io/iptv/countries/se.m3u", ChannelCategory.ENTERTAINMENT, "Suecia", 1_000, prioritizeSports = true, forcedCountryCode = "se", forcedCountryLabel = "Suecia"),
        VexoraRepository.PublicFeedBatchItem("no_iptv", "https://iptv-org.github.io/iptv/countries/no.m3u", ChannelCategory.ENTERTAINMENT, "Noruega", 1_000, prioritizeSports = true, forcedCountryCode = "no", forcedCountryLabel = "Noruega"),
        VexoraRepository.PublicFeedBatchItem("dk_iptv", "https://iptv-org.github.io/iptv/countries/dk.m3u", ChannelCategory.ENTERTAINMENT, "Dinamarca", 1_000, prioritizeSports = true, forcedCountryCode = "dk", forcedCountryLabel = "Dinamarca"),
        VexoraRepository.PublicFeedBatchItem("fi_iptv", "https://iptv-org.github.io/iptv/countries/fi.m3u", ChannelCategory.ENTERTAINMENT, "Finlandia", 1_000, prioritizeSports = true, forcedCountryCode = "fi", forcedCountryLabel = "Finlandia"),
        VexoraRepository.PublicFeedBatchItem("ie_iptv", "https://iptv-org.github.io/iptv/countries/ie.m3u", ChannelCategory.ENTERTAINMENT, "Irlanda", 1_000, prioritizeSports = true, forcedCountryCode = "ie", forcedCountryLabel = "Irlanda"),
        VexoraRepository.PublicFeedBatchItem("gr_iptv", "https://iptv-org.github.io/iptv/countries/gr.m3u", ChannelCategory.ENTERTAINMENT, "Grecia", 1_000, prioritizeSports = true, forcedCountryCode = "gr", forcedCountryLabel = "Grecia"),
        VexoraRepository.PublicFeedBatchItem("tr_iptv", "https://iptv-org.github.io/iptv/countries/tr.m3u", ChannelCategory.ENTERTAINMENT, "Turquía", 1_500, prioritizeSports = true, forcedCountryCode = "tr", forcedCountryLabel = "Turquía"),
        VexoraRepository.PublicFeedBatchItem("in_iptv", "https://iptv-org.github.io/iptv/countries/in.m3u", ChannelCategory.ENTERTAINMENT, "India", 2_000, prioritizeSports = true, forcedCountryCode = "in", forcedCountryLabel = "India"),
        VexoraRepository.PublicFeedBatchItem("ph_iptv", "https://iptv-org.github.io/iptv/countries/ph.m3u", ChannelCategory.ENTERTAINMENT, "Filipinas", 1_000, forcedCountryCode = "ph", forcedCountryLabel = "Filipinas"),
        VexoraRepository.PublicFeedBatchItem("id_iptv", "https://iptv-org.github.io/iptv/countries/id.m3u", ChannelCategory.ENTERTAINMENT, "Indonesia", 1_500, forcedCountryCode = "id", forcedCountryLabel = "Indonesia"),
        VexoraRepository.PublicFeedBatchItem("th_iptv", "https://iptv-org.github.io/iptv/countries/th.m3u", ChannelCategory.ENTERTAINMENT, "Tailandia", 1_000, forcedCountryCode = "th", forcedCountryLabel = "Tailandia"),
        VexoraRepository.PublicFeedBatchItem("vn_iptv", "https://iptv-org.github.io/iptv/countries/vn.m3u", ChannelCategory.ENTERTAINMENT, "Vietnam", 1_000, forcedCountryCode = "vn", forcedCountryLabel = "Vietnam"),
        VexoraRepository.PublicFeedBatchItem("za_iptv", "https://iptv-org.github.io/iptv/countries/za.m3u", ChannelCategory.ENTERTAINMENT, "Sudáfrica", 1_000, forcedCountryCode = "za", forcedCountryLabel = "Sudáfrica"),
        VexoraRepository.PublicFeedBatchItem("ro_iptv", "https://iptv-org.github.io/iptv/countries/ro.m3u", ChannelCategory.ENTERTAINMENT, "Rumania", 1_000, forcedCountryCode = "ro", forcedCountryLabel = "Rumania"),
        VexoraRepository.PublicFeedBatchItem("ua_iptv", "https://iptv-org.github.io/iptv/countries/ua.m3u", ChannelCategory.ENTERTAINMENT, "Ucrania", 1_000, forcedCountryCode = "ua", forcedCountryLabel = "Ucrania"),

        // 5. Major World Languages
        VexoraRepository.PublicFeedBatchItem("lang_eng", "https://iptv-org.github.io/iptv/languages/eng.m3u", ChannelCategory.ENTERTAINMENT, "Inglés", 5_000, prioritizeSports = true),
        VexoraRepository.PublicFeedBatchItem("lang_fra", "https://iptv-org.github.io/iptv/languages/fra.m3u", ChannelCategory.ENTERTAINMENT, "Francés", 3_000, prioritizeSports = true),
        VexoraRepository.PublicFeedBatchItem("lang_deu", "https://iptv-org.github.io/iptv/languages/deu.m3u", ChannelCategory.ENTERTAINMENT, "Alemán", 3_000, prioritizeSports = true),
        VexoraRepository.PublicFeedBatchItem("lang_ita", "https://iptv-org.github.io/iptv/languages/ita.m3u", ChannelCategory.ENTERTAINMENT, "Italiano", 3_000, prioritizeSports = true),
        VexoraRepository.PublicFeedBatchItem("lang_jpn", "https://iptv-org.github.io/iptv/languages/jpn.m3u", ChannelCategory.ENTERTAINMENT, "Japonés", 2_000),
        VexoraRepository.PublicFeedBatchItem("lang_kor", "https://iptv-org.github.io/iptv/languages/kor.m3u", ChannelCategory.ENTERTAINMENT, "Coreano", 2_000),
        VexoraRepository.PublicFeedBatchItem("lang_zho", "https://iptv-org.github.io/iptv/languages/zho.m3u", ChannelCategory.ENTERTAINMENT, "Chino", 2_000),
        VexoraRepository.PublicFeedBatchItem("lang_ara", "https://iptv-org.github.io/iptv/languages/ara.m3u", ChannelCategory.ENTERTAINMENT, "Árabe", 2_000),
        VexoraRepository.PublicFeedBatchItem("lang_hin", "https://iptv-org.github.io/iptv/languages/hin.m3u", ChannelCategory.ENTERTAINMENT, "Hindi", 2_000),
        VexoraRepository.PublicFeedBatchItem("lang_rus", "https://iptv-org.github.io/iptv/languages/rus.m3u", ChannelCategory.ENTERTAINMENT, "Ruso", 2_000),
        VexoraRepository.PublicFeedBatchItem("lang_nld", "https://iptv-org.github.io/iptv/languages/nld.m3u", ChannelCategory.ENTERTAINMENT, "Neerlandés", 1_500),
        VexoraRepository.PublicFeedBatchItem("lang_pol", "https://iptv-org.github.io/iptv/languages/pol.m3u", ChannelCategory.ENTERTAINMENT, "Polaco", 1_500),
        VexoraRepository.PublicFeedBatchItem("lang_swe", "https://iptv-org.github.io/iptv/languages/swe.m3u", ChannelCategory.ENTERTAINMENT, "Sueco", 1_500),
        VexoraRepository.PublicFeedBatchItem("lang_tur", "https://iptv-org.github.io/iptv/languages/tur.m3u", ChannelCategory.ENTERTAINMENT, "Turco", 1_500),
        VexoraRepository.PublicFeedBatchItem("lang_vie", "https://iptv-org.github.io/iptv/languages/vie.m3u", ChannelCategory.ENTERTAINMENT, "Vietnamita", 1_500),
        VexoraRepository.PublicFeedBatchItem("lang_ind", "https://iptv-org.github.io/iptv/languages/ind.m3u", ChannelCategory.ENTERTAINMENT, "Indonesio", 1_500),
        VexoraRepository.PublicFeedBatchItem("lang_tha", "https://iptv-org.github.io/iptv/languages/tha.m3u", ChannelCategory.ENTERTAINMENT, "Tailandés", 1_500),

        // 6. Legal Public FAST TV Playlists (Samsung, Roku, Tubi, LG, Vizio, Rakuten, Distro, Pluto, Plex, Xumo, TCL, Tablo, etc.)
        VexoraRepository.PublicFeedBatchItem("apsattv_samsung", APSATTV_SAMSUNG_M3U_URL, ChannelCategory.ENTERTAINMENT, "Samsung TV Plus FAST", 4_000, prioritizeSports = true, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
        VexoraRepository.PublicFeedBatchItem("apsattv_roku", APSATTV_ROKU_M3U_URL, ChannelCategory.MOVIES, "Roku Channel FAST", 4_000, prioritizeSports = true, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
        VexoraRepository.PublicFeedBatchItem("apsattv_tubi", APSATTV_TUBI_M3U_URL, ChannelCategory.MOVIES, "Tubi TV FAST", 4_000, prioritizeSports = true, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
        VexoraRepository.PublicFeedBatchItem("apsattv_lg", APSATTV_LG_M3U_URL, ChannelCategory.ENTERTAINMENT, "LG Channels FAST", 4_000, prioritizeSports = true, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
        VexoraRepository.PublicFeedBatchItem("apsattv_vizio", APSATTV_VIZIO_M3U_URL, ChannelCategory.ENTERTAINMENT, "Vizio WatchFree+ FAST", 4_000, prioritizeSports = true, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
        VexoraRepository.PublicFeedBatchItem("apsattv_rakuten", APSATTV_RAKUTEN_M3U_URL, ChannelCategory.MOVIES, "Rakuten TV FAST", 4_000, prioritizeSports = true),
        VexoraRepository.PublicFeedBatchItem("apsattv_distro", APSATTV_DISTRO_M3U_URL, ChannelCategory.ENTERTAINMENT, "DistroTV FAST", 4_000, prioritizeSports = true),
        VexoraRepository.PublicFeedBatchItem("apsattv_localnow", APSATTV_LOCALNOW_M3U_URL, ChannelCategory.NEWS, "Local Now FAST", 4_000, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
        VexoraRepository.PublicFeedBatchItem("apsattv_xiaomi", APSATTV_XIAOMI_M3U_URL, ChannelCategory.ENTERTAINMENT, "Xiaomi TV+ FAST", 4_000, prioritizeSports = true),
        VexoraRepository.PublicFeedBatchItem("apsattv_cineverse", APSATTV_CINEVERSE_M3U_URL, ChannelCategory.MOVIES, "Cineverse FAST", 3_000, prioritizeCategory = ChannelCategory.HORROR),
        VexoraRepository.PublicFeedBatchItem("apsattv_firetv", APSATTV_FIRETV_M3U_URL, ChannelCategory.ENTERTAINMENT, "Fire TV Channels FAST", 3_000, prioritizeSports = true, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
        VexoraRepository.PublicFeedBatchItem("apsattv_redbox", APSATTV_REDBOX_M3U_URL, ChannelCategory.MOVIES, "Redbox Live FAST", 3_000, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
        VexoraRepository.PublicFeedBatchItem("apsattv_klowd", APSATTV_KLOWD_M3U_URL, ChannelCategory.ENTERTAINMENT, "KlowdTV FAST", 3_000, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
        VexoraRepository.PublicFeedBatchItem("apsattv_pluto", APSATTV_PLUTO_M3U_URL, ChannelCategory.ENTERTAINMENT, "Pluto TV FAST", 4_000, prioritizeSports = true),
        VexoraRepository.PublicFeedBatchItem("apsattv_plex", APSATTV_PLEX_M3U_URL, ChannelCategory.MOVIES, "Plex Live FAST", 4_000, prioritizeSports = true),
        VexoraRepository.PublicFeedBatchItem("apsattv_xumo", APSATTV_XUMO_M3U_URL, ChannelCategory.ENTERTAINMENT, "Xumo Play FAST", 4_000, prioritizeSports = true, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
        VexoraRepository.PublicFeedBatchItem("apsattv_stirr", APSATTV_STIRR_M3U_URL, ChannelCategory.ENTERTAINMENT, "Stirr TV FAST", 3_000, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
        VexoraRepository.PublicFeedBatchItem("apsattv_tclplus", APSATTV_TCLPLUS_M3U_URL, ChannelCategory.ENTERTAINMENT, "TCL TV Plus FAST", 4_000, prioritizeSports = true),
        VexoraRepository.PublicFeedBatchItem("apsattv_tcl", APSATTV_TCL_M3U_URL, ChannelCategory.ENTERTAINMENT, "TCL Channels FAST", 3_000),
        VexoraRepository.PublicFeedBatchItem("apsattv_tablo", APSATTV_TABLO_M3U_URL, ChannelCategory.ENTERTAINMENT, "Tablo FAST", 3_000),
        VexoraRepository.PublicFeedBatchItem("apsattv_ssungsg", APSATTV_SSUNGSG_M3U_URL, ChannelCategory.ENTERTAINMENT, "Samsung TV Plus SG FAST", 2_000),
        VexoraRepository.PublicFeedBatchItem("apsattv_ssungth", APSATTV_SSUNGTH_M3U_URL, ChannelCategory.ENTERTAINMENT, "Samsung TV Plus TH FAST", 2_000),
        VexoraRepository.PublicFeedBatchItem("apsattv_ssungph", APSATTV_SSUNGPH_M3U_URL, ChannelCategory.ENTERTAINMENT, "Samsung TV Plus PH FAST", 2_000),
        VexoraRepository.PublicFeedBatchItem("buddy_tubi", BUDDY_TUBI_ALL_M3U_URL, ChannelCategory.MOVIES, "Tubi TV Completo FAST", 4_000, prioritizeSports = true, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
        VexoraRepository.PublicFeedBatchItem("buddy_samsung_us", BUDDY_SAMSUNG_US_M3U_URL, ChannelCategory.SPORTS, "Samsung TV Plus US FAST", 4_000, prioritizeSports = true, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
        VexoraRepository.PublicFeedBatchItem("buddy_pluto_us", BUDDY_PLUTO_US_M3U_URL, ChannelCategory.SPORTS, "Pluto TV US FAST", 4_000, prioritizeSports = true, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),

        // 7. Full Global Master Indexes (signal-verified)
        VexoraRepository.PublicFeedBatchItem("iptv_org_main", IPTV_ORG_INDEX_M3U_URL, ChannelCategory.SPORTS, "IPTV ORG • Índice Global", 25_000, prioritizeSports = true, verifySignalStrength = true),
        VexoraRepository.PublicFeedBatchItem("iptv_org_cat_idx", IPTV_ORG_CATEGORY_M3U_URL, ChannelCategory.ENTERTAINMENT, "IPTV ORG • Por Categoría", 25_000, prioritizeSports = true),
        VexoraRepository.PublicFeedBatchItem("iptv_org_country_idx", IPTV_ORG_COUNTRY_M3U_URL, ChannelCategory.ENTERTAINMENT, "IPTV ORG • Por País", 25_000, prioritizeSports = true),
        VexoraRepository.PublicFeedBatchItem("iptv_org_lang_idx", IPTV_ORG_LANGUAGE_M3U_URL, ChannelCategory.ENTERTAINMENT, "IPTV ORG • Por Idioma", 25_000, prioritizeSports = true)
    )

    val curatedChannels: List<TvChannel> = (listOf(
        TvChannel(
            id = "ch_dw_es",
            number = "101",
            name = "DW Español",
            category = ChannelCategory.NEWS,
            country = "Alemania / Internacional",
            language = "Español",
            streamUrl = "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
            fallbackStreamUrl = "https://live.france24.com/hls/live/2037220-b/F24_ES_HI_HLS/master_5000.m3u8",
            currentProgram = "Noticias globales, ciencia y reportajes en español"
        ),
        TvChannel(
            id = "ch_france24_es",
            number = "102",
            name = "France 24 Español",
            category = ChannelCategory.NEWS,
            country = "Francia / Internacional",
            language = "Español",
            streamUrl = "https://live.france24.com/hls/live/2037220-b/F24_ES_HI_HLS/master_5000.m3u8",
            fallbackStreamUrl = "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
            currentProgram = "Actualidad internacional 24 horas en vivo"
        ),
        TvChannel(
            id = "ch_rtve_24h",
            number = "103",
            name = "24 Horas RTVE",
            category = ChannelCategory.NEWS,
            country = "España",
            language = "Español",
            streamUrl = "https://rtvelivestream.rtve.es/rtvesec/24h/24h_main_dvr.m3u8",
            fallbackStreamUrl = "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
            currentProgram = "Telediario y análisis informativo continuo"
        ),
        TvChannel(
            id = "ch_rtvc_col",
            number = "104",
            name = "Señal Colombia",
            category = ChannelCategory.ENTERTAINMENT,
            country = "Colombia",
            language = "Español",
            streamUrl = "https://streaming.rtvc.gov.co/TV_Senal_Colombia_live/smil:live.smil/playlist.m3u8",
            fallbackStreamUrl = "https://rtvelivestream-rtveplayplus.rtve.es/rtvesec/int/star_main_1080.m3u8",
            currentProgram = "Cultura, documentales y entretenimiento público"
        ),
        TvChannel(
            id = "ch_euronews_es",
            number = "105",
            name = "Canal 26 Vivo",
            category = ChannelCategory.NEWS,
            country = "Argentina / LATAM",
            language = "Español",
            streamUrl = "https://stream-gtlc.telecentro.net.ar/hls/canal26hls/main.m3u8",
            fallbackStreamUrl = "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
            currentProgram = "Información latinoamericana y cobertura en directo"
        ),
        TvChannel(
            id = "ch_vexora_cine",
            number = "201",
            name = "Vexora Cine 24/7 HD",
            category = ChannelCategory.MOVIES,
            country = "Global",
            language = "Español / VO",
            streamUrl = "https://run-rt-uh-roku.otteravision.com/run/rt_uh/rt_uh.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5dcde437229eff00091b6c30.m3u8||https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
            currentProgram = "Cine abierto 24 horas: acción, thriller y ciencia ficción HD"
        ),
        TvChannel(
            id = "ch_vexora_anim",
            number = "202",
            name = "Vexora Animación 24/7",
            category = ChannelCategory.ENTERTAINMENT,
            country = "Global",
            language = "Español / VO",
            streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            fallbackStreamUrl = "https://cdn.theoplayer.com/video/big_buck_bunny/big_buck_bunny.m3u8",
            currentProgram = "Especial Blender Open Movies & Animación"
        ),
        TvChannel(
            id = "ch_nasa_cosmos",
            number = "301",
            name = "NASA / Ciencia & Espacio TV HD",
            category = ChannelCategory.DOCUMENTARY,
            country = "EE. UU. / Global",
            language = "Inglés / Multilingüe",
            streamUrl = "https://jmp2.uk/plu-563a970aa1a1f7fe7c9daad7.m3u8",
            fallbackStreamUrl = "https://lds-wonder-rakuten.amagi.tv/playlist.m3u8||https://jmp2.uk/plu-5f21ea08007a49000762d349.m3u8",
            currentProgram = "Ciencia espacial, cosmos, astronomía y documentales HD 24/7"
        ),
        TvChannel(
            id = "ch_redbull",
            number = "401",
            name = "Teledeporte RTVE (LaLiga y Fútbol)",
            category = ChannelCategory.SPORTS,
            country = "España / Global",
            language = "Español",
            streamUrl = "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            fallbackStreamUrl = "https://rtvelivestream-rtveplayplus.rtve.es/rtvesec/int/star_main_1080.m3u8",
            currentProgram = "Estudio Estadio, resúmenes de LaLiga, Copa del Rey y fútbol español"
        ),
        TvChannel(
            id = "ch_deluxe_music",
            number = "501",
            name = "Vexora Música & Clips",
            category = ChannelCategory.MUSIC,
            country = "Global",
            language = "Internacional",
            streamUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
            fallbackStreamUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_16x9/bipbop_16x9_variant.m3u8",
            currentProgram = "Sesiones visuales y transmisiones musicales HD"
        )
    ) + CatalogCountryExtensions.extraCountryChannels).map { ch ->
        ChannelLogoResolver.enrichChannel(
            ch.copy(countryCode = CatalogCountryExtensions.inferChannelCountryCode(ch))
        )
    }

    val curatedSeries: List<TvSeries> = (listOf(
        TvSeries(
            id = "ser_horizonte_orbital",
            title = "Horizonte Orbital",
            genre = SeriesGenre.SCI_FI,
            year = 2025,
            ratingLabel = "4.9 • HD",
            creator = "Blender Studios • Abierta",
            synopsis = "Una tripulación de ingenieros y exploradores intenta descifrar una señal anómala proveniente de un exoplaneta anillado más allá del sistema exterior.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_hero_cosmos,
            episodes = listOf(
                Episode(
                    id = "ep_ho_1",
                    seriesId = "ser_horizonte_orbital",
                    season = 1,
                    episodeNumber = 1,
                    title = "Lágrimas de Acero",
                    description = "En una Ámsterdam futurista, un equipo científico debe detener a un enjambre autónomo antes de que alcance el observatorio orbital.",
                    durationLabel = "12 min",
                    durationSeconds = 734L,
                    streamUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                ),
                Episode(
                    id = "ep_ho_2",
                    seriesId = "ser_horizonte_orbital",
                    season = 1,
                    episodeNumber = 2,
                    title = "La Máquina de los Sueños",
                    description = "Proog y Emo recorren una estación colosal donde los recuerdos mecánicos cobran vida propia.",
                    durationLabel = "11 min",
                    durationSeconds = 653L,
                    streamUrl = "https://cdn.theoplayer.com/video/elephants-dream/playlist.m3u8",
                    fallbackStreamUrl = "https://archive.org/download/ElephantsDream/ed_1024_512kb.mp4"
                ),
                Episode(
                    id = "ep_ho_3",
                    seriesId = "ser_horizonte_orbital",
                    season = 1,
                    episodeNumber = 3,
                    title = "Frecuencia Cero",
                    description = "La primera prueba de transmisión interestelar abre una ventana inesperada en la atmósfera.",
                    durationLabel = "10 min",
                    durationSeconds = 600L,
                    streamUrl = "https://storage.googleapis.com/shaka-demo-assets/angel-one-hls/hls.m3u8",
                    fallbackStreamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
                )
            )
        ),
        TvSeries(
            id = "ser_neon_nocturno",
            title = "Neón Nocturno",
            genre = SeriesGenre.ANIMATION,
            year = 2025,
            ratingLabel = "4.8 • HD",
            creator = "Vexora Original • Abierta",
            synopsis = "Antología animada de fantasía oscura y futuros cibernéticos: guerreros solitarios, ciudades bajo lluvia eterna y criaturas legendarias.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_cyber,
            episodes = listOf(
                Episode(
                    id = "ep_nn_1",
                    seriesId = "ser_neon_nocturno",
                    season = 1,
                    episodeNumber = 1,
                    title = "El Vuelo de Sintel",
                    description = "Una joven guerrera emprende un viaje por tierras hostiles en busca de su compañero perdido.",
                    durationLabel = "15 min",
                    durationSeconds = 888L,
                    streamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8",
                    fallbackStreamUrl = "https://archive.org/download/Sintel/sintel-2048-surround_512kb.mp4"
                ),
                Episode(
                    id = "ep_nn_2",
                    seriesId = "ser_neon_nocturno",
                    season = 1,
                    episodeNumber = 2,
                    title = "Crónicas del Bosque",
                    description = "Un gigante amable defiende su hogar frente a tres intrusos traviesos en un valle vibrante.",
                    durationLabel = "10 min",
                    durationSeconds = 596L,
                    streamUrl = "https://cdn.theoplayer.com/video/big_buck_bunny/big_buck_bunny.m3u8",
                    fallbackStreamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
                ),
                Episode(
                    id = "ep_nn_3",
                    seriesId = "ser_neon_nocturno",
                    season = 1,
                    episodeNumber = 3,
                    title = "Pulso en la Lluvia",
                    description = "Transmisión en flujo adaptativo de la ciudad nocturna y sus señales de neón.",
                    durationLabel = "10 min",
                    durationSeconds = 596L,
                    streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/big_buck_bunny/big_buck_bunny.m3u8"
                )
            )
        ),
        TvSeries(
            id = "ser_planeta_salvaje",
            title = "Planeta Salvaje 4K",
            genre = SeriesGenre.NATURE,
            year = 2025,
            ratingLabel = "4.9 • HD",
            creator = "Natura Libre • Documental",
            synopsis = "Expediciones documentales por rutas remotas, costas bioluminiscentes y territorios extremos filmados sin filtros.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            episodes = listOf(
                Episode(
                    id = "ep_ps_1",
                    seriesId = "ser_planeta_salvaje",
                    season = 1,
                    episodeNumber = 1,
                    title = "Rutas de Tierra y Costa",
                    description = "Recorrido por valles frondosos, ríos serenos y paisajes en plena naturaleza.",
                    durationLabel = "10 min",
                    durationSeconds = 596L,
                    streamUrl = "https://storage.googleapis.com/shaka-demo-assets/bbb-dark-truths-hls/hls.m3u8",
                    fallbackStreamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
                ),
                Episode(
                    id = "ep_ps_2",
                    seriesId = "ser_planeta_salvaje",
                    season = 1,
                    episodeNumber = 2,
                    title = "Horizontes Abiertos",
                    description = "Escapadas hacia paisajes vírgenes y cumbres iluminadas por la aurora.",
                    durationLabel = "10 min",
                    durationSeconds = 596L,
                    streamUrl = "https://archive.org/download/BigBuckBunny_124/Content/big_buck_bunny_720p_surround.mp4",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/big_buck_bunny/big_buck_bunny.m3u8"
                ),
                Episode(
                    id = "ep_ps_3",
                    seriesId = "ser_planeta_salvaje",
                    season = 1,
                    episodeNumber = 3,
                    title = "Travesía Norte",
                    description = "Travesía por cordilleras heladas y desiertos antiguos en busca del horizonte.",
                    durationLabel = "1 min",
                    durationSeconds = 52L,
                    streamUrl = "https://download.blender.org/durian/trailer/sintel_trailer-720p.mp4",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                )
            )
        ),
        TvSeries(
            id = "ser_teatro_medianoche",
            title = "Teatro de Medianoche",
            genre = SeriesGenre.MYSTERY,
            year = 2024,
            ratingLabel = "4.7 • HD",
            creator = "Archivo Noir • Misterio",
            synopsis = "Relatos de misterio, suspenso e intriga bajo las marquesinas iluminadas de un antiguo teatro de medianoche.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            episodes = listOf(
                Episode(
                    id = "ep_tm_1",
                    seriesId = "ser_teatro_medianoche",
                    season = 1,
                    episodeNumber = 1,
                    title = "Función de Medianoche",
                    description = "Un misterio en el antiguo cine de la avenida central desata una búsqueda contrarreloj.",
                    durationLabel = "11 min",
                    durationSeconds = 653L,
                    streamUrl = "https://cdn.theoplayer.com/video/elephants-dream/playlist.m3u8",
                    fallbackStreamUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
                ),
                Episode(
                    id = "ep_tm_2",
                    seriesId = "ser_teatro_medianoche",
                    season = 1,
                    episodeNumber = 2,
                    title = "El Último Proyector",
                    description = "Entre bobinas olvidadas aparece una cinta que revela un secreto guardado por décadas.",
                    durationLabel = "12 min",
                    durationSeconds = 734L,
                    streamUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                ),
                Episode(
                    id = "ep_tm_3",
                    seriesId = "ser_teatro_medianoche",
                    season = 1,
                    episodeNumber = 3,
                    title = "Sombras del Escenario",
                    description = "La última función revela al verdadero autor detrás de los enigmas del teatro.",
                    durationLabel = "15 min",
                    durationSeconds = 888L,
                    streamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8",
                    fallbackStreamUrl = "https://archive.org/download/Sintel/sintel-2048-surround_512kb.mp4"
                )
            )
        ),
        TvSeries(
            id = "ser_aventura_extrema",
            title = "Aventura Extrema",
            genre = SeriesGenre.ACTION,
            year = 2025,
            ratingLabel = "4.8 • HD",
            creator = "Vexora Deportes",
            synopsis = "Misiones de acción, desafíos de alto impacto y enfrentamientos épicos en escenarios futuristas y territorios hostiles.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            episodes = listOf(
                Episode(
                    id = "ep_ae_1",
                    seriesId = "ser_aventura_extrema",
                    season = 1,
                    episodeNumber = 1,
                    title = "Código Ángel",
                    description = "Una operación táctica a bordo de una nave en alerta máxima pone a prueba a toda la escuadra.",
                    durationLabel = "5 min",
                    durationSeconds = 300L,
                    streamUrl = "https://storage.googleapis.com/shaka-demo-assets/angel-one-hls/hls.m3u8",
                    fallbackStreamUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
                ),
                Episode(
                    id = "ep_ae_2",
                    seriesId = "ser_aventura_extrema",
                    season = 1,
                    episodeNumber = 2,
                    title = "Asalto en la Torre",
                    description = "Maniobras de rescate y defensa tecnológica contra drones autónomos.",
                    durationLabel = "12 min",
                    durationSeconds = 734L,
                    streamUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                ),
                Episode(
                    id = "ep_ae_3",
                    seriesId = "ser_aventura_extrema",
                    season = 1,
                    episodeNumber = 3,
                    title = "Escape al Límite",
                    description = "La última misión exige reflejos perfectos antes del anochecer.",
                    durationLabel = "1 min",
                    durationSeconds = 52L,
                    streamUrl = "https://download.blender.org/durian/trailer/sintel_trailer-720p.mp4",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                )
            )
        ),
        TvSeries(
            id = "ser_risas_cortos",
            title = "Risas y Cortos",
            genre = SeriesGenre.COMEDY,
            year = 2024,
            ratingLabel = "4.6 • HD",
            creator = "Selección Familiar",
            synopsis = "Colección ligera de humor visual, animación de acceso abierto y cortos divertidos pensados para toda la familia.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            episodes = listOf(
                Episode(
                    id = "ep_rc_1",
                    seriesId = "ser_risas_cortos",
                    season = 1,
                    episodeNumber = 1,
                    title = "La Venganza del Conejo",
                    description = "Tres pequeñas ardillas provocan al habitante más pacífico del bosque y desatan el caos.",
                    durationLabel = "10 min",
                    durationSeconds = 596L,
                    streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/big_buck_bunny/big_buck_bunny.m3u8"
                ),
                Episode(
                    id = "ep_rc_2",
                    seriesId = "ser_risas_cortos",
                    season = 1,
                    episodeNumber = 2,
                    title = "Popeye Presidente",
                    description = "Cortometraje animado repleto de gags y humor familiar.",
                    durationLabel = "7 min",
                    durationSeconds = 420L,
                    streamUrl = "https://archive.org/download/Popeye_forPresident/Popeye_forPresident_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/BigBuckBunny_124/Content/big_buck_bunny_720p_surround.mp4"
                ),
                Episode(
                    id = "ep_rc_3",
                    seriesId = "ser_risas_cortos",
                    season = 1,
                    episodeNumber = 3,
                    title = "Alegría Instantánea",
                    description = "Cierre animado y colorido de la temporada en alta definición.",
                    durationLabel = "10 min",
                    durationSeconds = 596L,
                    streamUrl = "https://cdn.theoplayer.com/video/big_buck_bunny/big_buck_bunny.m3u8",
                    fallbackStreamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
                )
            )
        ),
        TvSeries(
            id = "ser_cronicas_futuro",
            title = "Crónicas del Futuro",
            genre = SeriesGenre.SCI_FI,
            year = 2025,
            ratingLabel = "4.9 • HD",
            creator = "Laboratorios Vexora",
            synopsis = "Relatos sobre inteligencia artificial, mundos virtuales y las fronteras entre lo humano y lo sintético.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_hero_cosmos,
            episodes = listOf(
                Episode(
                    id = "ep_cf_1",
                    seriesId = "ser_cronicas_futuro",
                    season = 1,
                    episodeNumber = 1,
                    title = "Arquitectura Mental",
                    description = "Dos exploradores recorren un laberinto mecánico gobernado por pensamientos proyectados.",
                    durationLabel = "11 min",
                    durationSeconds = 653L,
                    streamUrl = "https://cdn.theoplayer.com/video/elephants-dream/playlist.m3u8",
                    fallbackStreamUrl = "https://archive.org/download/ElephantsDream/ed_1024_512kb.mp4"
                ),
                Episode(
                    id = "ep_cf_2",
                    seriesId = "ser_cronicas_futuro",
                    season = 1,
                    episodeNumber = 2,
                    title = "Protocolo Celia",
                    description = "Un equipo de resistencia intenta apagar una IA fuera de control en la torre central.",
                    durationLabel = "12 min",
                    durationSeconds = 734L,
                    streamUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                ),
                Episode(
                    id = "ep_cf_3",
                    seriesId = "ser_cronicas_futuro",
                    season = 1,
                    episodeNumber = 3,
                    title = "Señal Cuántica",
                    description = "Transmisión experimental en múltiples pistas de audio y vídeo adaptativo.",
                    durationLabel = "10 min",
                    durationSeconds = 600L,
                    streamUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
                    fallbackStreamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
                )
            )
        ),
        TvSeries(
            id = "ser_leyendas_dragon",
            title = "Leyendas del Dragón",
            genre = SeriesGenre.ANIMATION,
            year = 2024,
            ratingLabel = "4.9 • HD",
            creator = "Cine Abierto 3D",
            synopsis = "Una saga épica de aventuras, dragones y antiguos reinos en busca de esperanza más allá de las montañas heladas.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_series_cyber,
            episodes = listOf(
                Episode(
                    id = "ep_ld_1",
                    seriesId = "ser_leyendas_dragon",
                    season = 1,
                    episodeNumber = 1,
                    title = "La Búsqueda de Scales",
                    description = "Una guerrera solitaria atraviesa desiertos y picos nevados tras la pista de un pequeño dragón.",
                    durationLabel = "15 min",
                    durationSeconds = 888L,
                    streamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8",
                    fallbackStreamUrl = "https://archive.org/download/Sintel/sintel-2048-surround_512kb.mp4"
                ),
                Episode(
                    id = "ep_ld_2",
                    seriesId = "ser_leyendas_dragon",
                    season = 1,
                    episodeNumber = 2,
                    title = "El Guardián del Valle",
                    description = "Alianzas inesperadas surgen cuando las criaturas del bosque enfrentan una nueva amenaza.",
                    durationLabel = "10 min",
                    durationSeconds = 596L,
                    streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/big_buck_bunny/big_buck_bunny.m3u8"
                ),
                Episode(
                    id = "ep_ld_3",
                    seriesId = "ser_leyendas_dragon",
                    season = 1,
                    episodeNumber = 3,
                    title = "Cenizas y Fuego",
                    description = "La batalla final en el templo antiguo decide el destino del reino.",
                    durationLabel = "15 min",
                    durationSeconds = 888L,
                    streamUrl = "https://archive.org/download/Sintel/sintel-2048-surround_512kb.mp4",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                )
            )
        )
    ) + CatalogMoviesAndHorror.extraItems +
        CatalogActionMovies.extraItems +
        CatalogExpandedMoviesAndSeries.extraItems +
        CatalogCountryExtensions.extraCountrySeriesAndMovies +
        CatalogBlockbustersAndSeries.extraItems +
        CatalogClassicSeries.extraSeries +
        CatalogMoreSeries.moreSeries +
        CatalogUltraCollection.extraItems +
        CatalogUltraWave2.extraItems +
        CatalogMegaMovies.extraMovies +
        CatalogMegaSeries.extraSeries +
        CatalogPublicDomainWave.extraItems
    ).map { ser ->
        ser.copy(countryCode = CatalogCountryExtensions.inferSeriesCountryCode(ser))
    }
}
