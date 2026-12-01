package com.example.data

import com.example.R
import com.example.model.ChannelCategory
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvChannel
import com.example.model.TvSeries

object CatalogCountryExtensions {

    private fun archiveImg(id: String) = "https://archive.org/services/img/$id"

    val extraCountryChannels: List<TvChannel> = listOf(
        // España
        TvChannel(
            id = "ch_es_la1",
            number = "110",
            name = "La 1 RTVE (España)",
            category = ChannelCategory.ENTERTAINMENT,
            country = "España",
            language = "Español",
            streamUrl = "https://rtvelivestream.rtve.es/rtvesec/la1/la1_main_dvr.m3u8",
            fallbackStreamUrl = "https://rtvelivestream.rtve.es/rtvesec/24h/24h_main_dvr.m3u8",
            currentProgram = "Televisión Española generalista en directo",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_es_la2",
            number = "111",
            name = "La 2 RTVE (España)",
            category = ChannelCategory.DOCUMENTARY,
            country = "España",
            language = "Español",
            streamUrl = "https://rtvelivestream.rtve.es/rtvesec/la2/la2_main.m3u8",
            fallbackStreamUrl = "https://rtvelivestream.rtve.es/rtvesec/24h/24h_main_dvr.m3u8",
            currentProgram = "Cine clásico, documentales y cultura española",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_es_star",
            number = "112",
            name = "Star TVE HD (España)",
            category = ChannelCategory.MOVIES,
            country = "España",
            language = "Español",
            streamUrl = "https://rtvelivestream-rtveplayplus.rtve.es/rtvesec/int/star_main_1080.m3u8",
            fallbackStreamUrl = "https://rtvelivestream.rtve.es/rtvesec/la1/la1_main_dvr.m3u8",
            currentProgram = "Series de ficción y entretenimiento de España",
            countryCode = "es"
        ),

        // México
        TvChannel(
            id = "ch_mx_adn40",
            number = "120",
            name = "ADN 40 (México)",
            category = ChannelCategory.NEWS,
            country = "México",
            language = "Español",
            streamUrl = "https://mdstrm.com/live-stream-playlist/60b578b060947317de7b57ac.m3u8",
            fallbackStreamUrl = "https://60417ddeaf0d9.streamlock.net/ntv/videontv/playlist.m3u8",
            currentProgram = "Noticias de México y análisis en directo",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_mx_8ntv",
            number = "121",
            name = "8NTV (México)",
            category = ChannelCategory.ENTERTAINMENT,
            country = "México",
            language = "Español",
            streamUrl = "https://60417ddeaf0d9.streamlock.net/ntv/videontv/playlist.m3u8",
            fallbackStreamUrl = "https://mdstrm.com/live-stream-playlist/60b578b060947317de7b57ac.m3u8",
            currentProgram = "Programación regional y entretenimiento mexicano",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_mx_amx",
            number = "122",
            name = "AMX Noticias (México)",
            category = ChannelCategory.NEWS,
            country = "México",
            language = "Español",
            streamUrl = "https://5e50264bd6766.streamlock.net/mexiquense2/videomexiquense2/playlist.m3u8",
            fallbackStreamUrl = "https://mdstrm.com/live-stream-playlist/60b578b060947317de7b57ac.m3u8",
            currentProgram = "Cobertura informativa del Estado de México",
            countryCode = "mx"
        ),

        // Argentina
        TvChannel(
            id = "ch_ar_247",
            number = "130",
            name = "24/7 Noticias (Argentina)",
            category = ChannelCategory.NEWS,
            country = "Argentina",
            language = "Español",
            streamUrl = "https://panel.host-live.com:19360/cn247tv/cn247tv.m3u8",
            fallbackStreamUrl = "https://stream-gtlc.telecentro.net.ar/hls/canal26hls/main.m3u8",
            currentProgram = "Actualidad argentina y noticias de la Patagonia",
            countryCode = "ar"
        ),
        TvChannel(
            id = "ch_ar_alterna",
            number = "131",
            name = "AlternaTV (Argentina)",
            category = ChannelCategory.MOVIES,
            country = "Argentina",
            language = "Español",
            streamUrl = "https://tv.alterna.ar/web/live.m3u8",
            fallbackStreamUrl = "https://stream-gtlc.telecentro.net.ar/hls/canal26hls/main.m3u8",
            currentProgram = "Cine independiente, cultura y documentales argentinos",
            countryCode = "ar"
        ),

        // Perú
        TvChannel(
            id = "ch_pe_abc",
            number = "140",
            name = "ABC Teleshow (Perú)",
            category = ChannelCategory.ENTERTAINMENT,
            country = "Perú",
            language = "Español",
            streamUrl = "https://live-evg10.tv360.bitel.com.pe/bitel/abctv/playlist.m3u8",
            fallbackStreamUrl = "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
            currentProgram = "Entretenimiento y señal abierta desde Perú",
            countryCode = "pe"
        ),

        // Estados Unidos
        TvChannel(
            id = "ch_us_00s_movies",
            number = "210",
            name = "00s Replay Cine (EE. UU.)",
            category = ChannelCategory.MOVIES,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://jmp2.uk/plu-62ba60f059624e000781c436.m3u8",
            fallbackStreamUrl = "https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8",
            currentProgram = "Maratón de películas y éxitos clásicos 24/7",
            countryCode = "us"
        ),

        // Francia & Reino Unido
        TvChannel(
            id = "ch_fr_3abn",
            number = "310",
            name = "TV Francia Directo",
            category = ChannelCategory.ENTERTAINMENT,
            country = "Francia",
            language = "Francés",
            streamUrl = "https://3abn.bozztv.com/3abn2/Fre_live/smil:Fre_live.smil/playlist.m3u8",
            fallbackStreamUrl = "https://live.france24.com/hls/live/2037218-b/F24_EN_HI_HLS/master_5000.m3u8",
            currentProgram = "Programación cultural y familiar en francés",
            countryCode = "fr"
        ),
        TvChannel(
            id = "ch_uk_f24_en",
            number = "320",
            name = "France 24 English (UK/EU)",
            category = ChannelCategory.NEWS,
            country = "Reino Unido",
            language = "Inglés",
            streamUrl = "https://live.france24.com/hls/live/2037218-b/F24_EN_HI_HLS/master_5000.m3u8",
            fallbackStreamUrl = "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8",
            currentProgram = "International news and European reports in English",
            countryCode = "uk"
        ),

        // Alemania
        TvChannel(
            id = "ch_de_dw_en",
            number = "330",
            name = "DW International (Alemania)",
            category = ChannelCategory.NEWS,
            country = "Alemania",
            language = "Alemán / Inglés",
            streamUrl = "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8",
            fallbackStreamUrl = "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
            currentProgram = "Noticias, ciencia y documentales desde Berlín",
            countryCode = "de"
        ),
        TvChannel(
            id = "ch_de_adventure_earth",
            number = "331",
            name = "Adventure Earth HD (Alemania)",
            category = ChannelCategory.DOCUMENTARY,
            country = "Alemania",
            language = "Inglés / Alemán",
            streamUrl = "https://a57e9c69976649b582a8d7604c00e69a.mediatailor.us-east-1.amazonaws.com/v1/master/44f73ba4d03e9607dcd9bebdcb8494d86964f1d8/RlaxxTV-eu_AdventureEarth/playlist.m3u8",
            fallbackStreamUrl = "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8",
            currentProgram = "Documentales de naturaleza extrema y viajes",
            countryCode = "de"
        ),

        // Más canales verificados de Cine, Deportes, Música, Noticias y Entretenimiento
        TvChannel(
            id = "ch_us_70s_cinema",
            number = "211",
            name = "70s Cinema Clásico (EE. UU.)",
            category = ChannelCategory.MOVIES,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://jmp2.uk/plu-5f4d878d3d19b30007d2e782.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-62ba60f059624e000781c436.m3u8",
            currentProgram = "Maratón de cine clásico de los años 70",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_us_80s_rewind",
            number = "212",
            name = "80s Rewind Cine (EE. UU.)",
            category = ChannelCategory.MOVIES,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://jmp2.uk/plu-5ca525b650be2571e3943c63.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5f4d878d3d19b30007d2e782.m3u8",
            currentProgram = "Películas ochenteras y aventuras retro 24/7",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_us_90s_throwback",
            number = "213",
            name = "90s Throwback Cine (EE. UU.)",
            category = ChannelCategory.MOVIES,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://jmp2.uk/plu-5f4d86f519358a00072b978e.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5ca525b650be2571e3943c63.m3u8",
            currentProgram = "Cine de los 90 sin cortes en directo",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_us_50cent_action",
            number = "214",
            name = "Action Cine 24/7 (EE. UU.)",
            category = ChannelCategory.MOVIES,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://jmp2.uk/plu-68487fb3f212bedacf5a53e3.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5f4d86f519358a00072b978e.m3u8",
            currentProgram = "Cine y series de acción continua en HD",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_us_24h_free_movies",
            number = "215",
            name = "24 Hour Free Movies",
            category = ChannelCategory.MOVIES,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://d1j2u714xk898n.cloudfront.net/scheduler/scheduleMaster/145.m3u8",
            fallbackStreamUrl = "https://30a-tv.com/feeds/pzaz/30atvmovies.m3u8",
            currentProgram = "Cine abierto las 24 horas en HD",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_us_30a_movies",
            number = "216",
            name = "30A Classic Movies",
            category = ChannelCategory.MOVIES,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://30a-tv.com/feeds/pzaz/30atvmovies.m3u8",
            fallbackStreamUrl = "https://d1j2u714xk898n.cloudfront.net/scheduler/scheduleMaster/145.m3u8",
            currentProgram = "Clásicos del cine de culto y suspense",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_us_acc_sports",
            number = "402",
            name = "ACC Digital Deportes",
            category = ChannelCategory.SPORTS,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://raycom-accdn-firetv.amagi.tv/playlist.m3u8",
            fallbackStreamUrl = "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            currentProgram = "Competencias deportivas y resúmenes HD",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_es_7tv_reg",
            number = "113",
            name = "7TV Andalucía (España)",
            category = ChannelCategory.ENTERTAINMENT,
            country = "España",
            language = "Español",
            streamUrl = "https://especial7tv.gestec-video.com/hls/regional.m3u8",
            fallbackStreamUrl = "https://streaming004.gestec-video.com/hls/7TVSEVILLA.m3u8",
            currentProgram = "Actualidad, magazines y cultura andaluza",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_es_7tv_sevilla",
            number = "114",
            name = "7TV Sevilla (España)",
            category = ChannelCategory.ENTERTAINMENT,
            country = "España",
            language = "Español",
            streamUrl = "https://streaming004.gestec-video.com/hls/7TVSEVILLA.m3u8",
            fallbackStreamUrl = "https://especial7tv.gestec-video.com/hls/regional.m3u8",
            currentProgram = "Programación regional de Sevilla en directo",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_ar_4dmas",
            number = "132",
            name = "4D+ Noticias TV (LATAM)",
            category = ChannelCategory.NEWS,
            country = "Argentina / Paraguay",
            language = "Español",
            streamUrl = "https://rds3.desdeparaguay.net/4dmasnoticiastv/4dmasnoticiastv/playlist.m3u8",
            fallbackStreamUrl = "https://panel.host-live.com:19360/cn247tv/cn247tv.m3u8",
            currentProgram = "Noticias sudamericanas y actualidad en vivo",
            countryCode = "ar"
        ),
        TvChannel(
            id = "ch_ar_5tv",
            number = "133",
            name = "5TV En Vivo (Argentina)",
            category = ChannelCategory.ENTERTAINMENT,
            country = "Argentina",
            language = "Español",
            streamUrl = "https://617c5175c970b.streamlock.net:4444/tvcinco/live1/playlist.m3u8",
            fallbackStreamUrl = "https://stream-gtlc.telecentro.net.ar/hls/canal26hls/main.m3u8",
            currentProgram = "Televisión abierta regional argentina",
            countryCode = "ar"
        ),
        TvChannel(
            id = "ch_us_6wise_family",
            number = "217",
            name = "6 Wise TV Familia",
            category = ChannelCategory.ENTERTAINMENT,
            country = "Estados Unidos",
            language = "Español / Inglés",
            streamUrl = "https://edge.enhdtv.com/8150/index.m3u8",
            fallbackStreamUrl = "https://3abn.bozztv.com/3abn2/Kids_live/smil:Kids_live.smil/playlist.m3u8",
            currentProgram = "Contenido familiar y educativo en HD",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_fr_adn_anime",
            number = "311",
            name = "ADN TV+ Anime (Francia)",
            category = ChannelCategory.ENTERTAINMENT,
            country = "Francia",
            language = "Francés / VO",
            streamUrl = "https://d3b73b34o7cvkq.cloudfront.net/v1/master/3722c60a815c199d9c0ef36c5b73da68a62b09d1/cc-gz2sgqzp076kf/adn.m3u8",
            fallbackStreamUrl = "https://3abn.bozztv.com/3abn2/Fre_live/smil:Fre_live.smil/playlist.m3u8",
            currentProgram = "Series de animación y anime 24 horas",
            countryCode = "fr"
        ),
        TvChannel(
            id = "ch_us_kids_tv",
            number = "218",
            name = "Vexora Kids & Familia",
            category = ChannelCategory.ENTERTAINMENT,
            country = "Estados Unidos",
            language = "Inglés / Español",
            streamUrl = "https://3abn.bozztv.com/3abn2/Kids_live/smil:Kids_live.smil/playlist.m3u8",
            fallbackStreamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            currentProgram = "Programación infantil y caricaturas 24/7",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_us_music_hits",
            number = "502",
            name = "Música HD 24/7",
            category = ChannelCategory.MUSIC,
            country = "Estados Unidos",
            language = "Internacional",
            streamUrl = "https://3abn.bozztv.com/3abn1/PraiseHim/smil:PraiseHim.smil/playlist.m3u8",
            fallbackStreamUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
            currentProgram = "Conciertos y canales musicales continuos",
            countryCode = "us"
        )
    )

    val extraCountrySeriesAndMovies: List<TvSeries> = listOf(
        TvSeries(
            id = "mov_mexico_oro",
            title = "México Clásico: Documental e Historia",
            genre = SeriesGenre.DOCUMENTARY,
            year = 1955,
            ratingLabel = "4.8 • México",
            creator = "Archivo Histórico • México",
            synopsis = "Crónicas cinematográficas de la Ciudad de México, paisajes históricos y viajes por el corazón mexicano en dominio público.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("BillytheKidinTexas"),
            bannerUrl = archiveImg("TheCiscoKidpublicdomain"),
            countryCode = "mx",
            episodes = listOf(
                Episode(
                    id = "ep_mxo_1",
                    seriesId = "mov_mexico_oro",
                    season = 1,
                    episodeNumber = 1,
                    title = "Aventuras en la Frontera Norte",
                    description = "Cine clásico ambientado en territorios fronterizos y tradiciones del norte mexicano.",
                    durationLabel = "55 min",
                    durationSeconds = 3300L,
                    streamUrl = "https://archive.org/download/BillytheKidinTexas/BillytheKidinTexas_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/TheCiscoKidpublicdomain/The_Cisco_Kid_s01e01.mp4"
                )
            )
        ),
        TvSeries(
            id = "ser_espana_sub_terror",
            title = "Colección Terror Subtitulado (España)",
            genre = SeriesGenre.HORROR,
            year = 1968,
            ratingLabel = "4.9 • Sub. ES",
            creator = "Ciclo Español • 2 Películas",
            synopsis = "Doble programa especial en español con Dementia 13 subtitulada y clásicos nocturnos de culto.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("Dementia13withSpanishSubtitles"),
            bannerUrl = archiveImg("Night.Of.The.Living.Dead_1080p"),
            countryCode = "es",
            episodes = listOf(
                Episode(
                    id = "ep_est_1",
                    seriesId = "ser_espana_sub_terror",
                    season = 1,
                    episodeNumber = 1,
                    title = "Dementia 13 (Subtitulada al Español)",
                    description = "Terror gótico de Francis Ford Coppola con subtítulos completos en español.",
                    durationLabel = "1h 15m",
                    durationSeconds = 4500L,
                    streamUrl = "https://archive.org/download/Dementia13withSpanishSubtitles/Dementia13_512kb_sub.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Night.Of.The.Living.Dead_1080p/NightOfTheLivingDead_PS3_512kb.mp4"
                ),
                Episode(
                    id = "ep_est_2",
                    seriesId = "ser_espana_sub_terror",
                    season = 1,
                    episodeNumber = 2,
                    title = "La Noche de los Muertos Vivientes",
                    description = "El clásico de George A. Romero en versión completa.",
                    durationLabel = "1h 36m",
                    durationSeconds = 5760L,
                    streamUrl = "https://archive.org/download/Night.Of.The.Living.Dead_1080p/NightOfTheLivingDead_PS3_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/CarnivalofSouls/CarnivalOfSouls_512kb.mp4"
                )
            )
        )
    )

    fun inferChannelCountryCode(channel: TvChannel): String {
        if (channel.countryCode != "all" && channel.countryCode.isNotBlank()) return channel.countryCode
        val text = "${channel.country} ${channel.name}".lowercase()
        return when {
            "méxico" in text || "mexico" in text -> "mx"
            "españa" in text || "spain" in text || "rtve" in text -> "es"
            "argentina" in text || "canal 26" in text -> "ar"
            "colombia" in text -> "co"
            "chile" in text -> "cl"
            "perú" in text || "peru" in text -> "pe"
            "ee. uu." in text || "estados unidos" in text || "nasa" in text -> "us"
            "reino unido" in text || "uk" in text || "brit" in text -> "uk"
            "francia" in text || "france" in text -> "fr"
            "alemania" in text || "dw " in text || "germany" in text -> "de"
            "italia" in text || "italy" in text -> "it"
            "brasil" in text || "brazil" in text -> "br"
            else -> "us"
        }
    }

    fun inferSeriesCountryCode(series: TvSeries): String {
        if (series.countryCode != "all" && series.countryCode.isNotBlank()) return series.countryCode
        val text = "${series.id} ${series.title} ${series.creator}".lowercase()
        return when {
            "dementia_13" in text || "sub. español" in text || "español" in text -> "es"
            "sherlock" in text || "39_steps" in text || "hitchcock" in text ||
                "robin_hood" in text || "chaplin" in text || "jungle_book" in text ||
                "royal_wedding" in text -> "uk"
            "nosferatu" in text || "caligari" in text || "fritz lang" in text ||
                "cine_eterno" in text -> "de"
            "verne" in text || "phantom" in text || "20000" in text -> "fr"
            "last_man_earth" in text || "italy" in text -> "it"
            "cisco" in text || "billy_the_kid" in text -> "mx"
            "sita" in text -> "us"
            else -> "us"
        }
    }
}
