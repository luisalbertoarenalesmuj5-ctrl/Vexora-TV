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

        // Guatemala
        TvChannel(
            id = "ch_gt_aurora",
            number = "150",
            name = "Aurora Media Films (Guatemala)",
            category = ChannelCategory.MOVIES,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://cdn.streamhispanatv.net:3417/live/auroramflive.m3u8",
            fallbackStreamUrl = "https://dc1644a9jazgj.cloudfront.net/beIN_Sports_Xtra_Espanol.m3u8",
            currentProgram = "Cine y programación de Guatemala en español",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_bein_deportes",
            number = "151",
            name = "Deportes Centroamérica / Guatemala",
            category = ChannelCategory.SPORTS,
            country = "Guatemala / LATAM",
            language = "Español",
            streamUrl = "https://dc1644a9jazgj.cloudfront.net/beIN_Sports_Xtra_Espanol.m3u8",
            fallbackStreamUrl = "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8",
            currentProgram = "Fútbol y cobertura deportiva en español para Guatemala",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_fifa_es",
            number = "152",
            name = "FIFA+ Guatemala / Centroamérica",
            category = ChannelCategory.SPORTS,
            country = "Guatemala / LATAM",
            language = "Español",
            streamUrl = "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8",
            fallbackStreamUrl = "https://dc1644a9jazgj.cloudfront.net/beIN_Sports_Xtra_Espanol.m3u8",
            currentProgram = "Partidos FIFA y documentales de fútbol en español",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_claro_sports",
            number = "153",
            name = "Claro Sports (Guatemala / LATAM)",
            category = ChannelCategory.SPORTS,
            country = "Guatemala / México",
            language = "Español",
            streamUrl = "https://hls.tvabierta.net/hls/036.m3u8",
            fallbackStreamUrl = "https://dc1644a9jazgj.cloudfront.net/beIN_Sports_Xtra_Espanol.m3u8",
            currentProgram = "Deportes olímpicos, fútbol y competencias abiertas en español",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_es_realmadrid",
            number = "115",
            name = "Real Madrid TV (España)",
            category = ChannelCategory.SPORTS,
            country = "España",
            language = "Español",
            streamUrl = "https://rmtv.akamaized.net/hls/live/2043153/rmtv-es-web/master.m3u8",
            fallbackStreamUrl = "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            currentProgram = "Actualidad deportiva, resúmenes y fútbol desde España",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_es_esport3",
            number = "116",
            name = "Esport3 Internacional (España)",
            category = ChannelCategory.SPORTS,
            country = "España",
            language = "Catalán / Español",
            streamUrl = "https://directes-tv-int.3catdirectes.cat/live-content/esport3-hls/master.m3u8",
            fallbackStreamUrl = "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            currentProgram = "Canal público deportivo de Cataluña (3Cat) en directo",
            countryCode = "es"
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
        ),

        // Deportes Abiertos Oficiales (FAST) de Todos los Continentes
        TvChannel(
            id = "ch_uk_dazn_combat",
            number = "403",
            name = "DAZN Combat (Oficial FAST)",
            category = ChannelCategory.SPORTS,
            country = "Reino Unido / Global",
            language = "Inglés",
            streamUrl = "https://jmp2.uk/plu-64d626ac9b414d000820e2fc.m3u8",
            fallbackStreamUrl = "https://bein-xtra-bein.amagi.tv/playlist.m3u8",
            currentProgram = "Boxeo, MMA y peleas históricas oficiales de DAZN FAST",
            countryCode = "uk"
        ),
        TvChannel(
            id = "ch_mx_bein_xtra_es",
            number = "404",
            name = "beIN SPORTS XTRA en Español",
            category = ChannelCategory.SPORTS,
            country = "EE. UU. / LATAM",
            language = "Español",
            streamUrl = "https://dc1644a9jazgj.cloudfront.net/beIN_Sports_Xtra_Espanol.m3u8",
            fallbackStreamUrl = "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8",
            currentProgram = "Fútbol internacional, resúmenes y deportes en español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_us_bein_xtra_en",
            number = "405",
            name = "beIN SPORTS XTRA",
            category = ChannelCategory.SPORTS,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://bein-xtra-bein.amagi.tv/playlist.m3u8",
            fallbackStreamUrl = "https://dc1644a9jazgj.cloudfront.net/beIN_Sports_Xtra_Espanol.m3u8",
            currentProgram = "Ligas de fútbol, ciclismo y automovilismo en directo",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_mx_fifa_latam",
            number = "406",
            name = "FIFA+ Hispanoamérica",
            category = ChannelCategory.SPORTS,
            country = "Latinoamérica",
            language = "Español",
            streamUrl = "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8",
            fallbackStreamUrl = "https://d63fabad.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWVzX0ZJRkFQbHVzU3BhbmlzaF9ITFM/playlist.m3u8",
            currentProgram = "Fútbol mundial, copas y documentales oficiales FIFA+",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_es_fifa_spain",
            number = "407",
            name = "FIFA+ España",
            category = ChannelCategory.SPORTS,
            country = "España",
            language = "Español",
            streamUrl = "https://d63fabad.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWVzX0ZJRkFQbHVzU3BhbmlzaF9ITFM/playlist.m3u8",
            fallbackStreamUrl = "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8",
            currentProgram = "Partidos FIFA, archivo de mundiales y fútbol en español",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_uk_fifa_en",
            number = "408",
            name = "FIFA+ Global (Inglés)",
            category = ChannelCategory.SPORTS,
            country = "Reino Unido / Global",
            language = "Inglés",
            streamUrl = "https://95cedebd.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/Vml6aW9fRklGQVBsdXNFbmdsaXNoX0hMUw/playlist.m3u8",
            fallbackStreamUrl = "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8",
            currentProgram = "World football highlights and FIFA+ originals",
            countryCode = "uk"
        ),
        TvChannel(
            id = "ch_fr_fifa_fr",
            number = "409",
            name = "FIFA+ Francia",
            category = ChannelCategory.SPORTS,
            country = "Francia",
            language = "Francés",
            streamUrl = "https://37b4c228.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWZyX0ZJRkFQbHVzRnJlbmNoX0hMUw/playlist.m3u8",
            fallbackStreamUrl = "https://95cedebd.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/Vml6aW9fRklGQVBsdXNFbmdsaXNoX0hMUw/playlist.m3u8",
            currentProgram = "Football mondial et matchs en direct sur FIFA+",
            countryCode = "fr"
        ),
        TvChannel(
            id = "ch_de_fifa_de",
            number = "410",
            name = "FIFA+ Alemania",
            category = ChannelCategory.SPORTS,
            country = "Alemania",
            language = "Alemán",
            streamUrl = "https://4397879b.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWRlX0ZJRkFQbHVzR2VybWFuX0hMUw/playlist.m3u8",
            fallbackStreamUrl = "https://95cedebd.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/Vml6aW9fRklGQVBsdXNFbmdsaXNoX0hMUw/playlist.m3u8",
            currentProgram = "Fußball weltweit und WM-Klassiker",
            countryCode = "de"
        ),
        TvChannel(
            id = "ch_it_fifa_it",
            number = "411",
            name = "FIFA+ Italia",
            category = ChannelCategory.SPORTS,
            country = "Italia",
            language = "Italiano",
            streamUrl = "https://5d95f7d7.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWl0X0ZJRkFQbHVzSXRhbGlhbl9ITFM/playlist.m3u8",
            fallbackStreamUrl = "https://95cedebd.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/Vml6aW9fRklGQVBsdXNFbmdsaXNoX0hMUw/playlist.m3u8",
            currentProgram = "Calcio internazionale e tornei FIFA+",
            countryCode = "it"
        ),
        TvChannel(
            id = "ch_br_fifa_br",
            number = "412",
            name = "FIFA+ Brasil",
            category = ChannelCategory.SPORTS,
            country = "Brasil",
            language = "Portugués",
            streamUrl = "https://e3be9ac5.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctYnJfRklGQVBsdXNQb3J0dWd1ZXNlX0hMUw/playlist.m3u8",
            fallbackStreamUrl = "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8",
            currentProgram = "Futebol ao vivo, melhores momentos e histórias FIFA+",
            countryCode = "br"
        ),
        TvChannel(
            id = "ch_fr_africa24_sport",
            number = "413",
            name = "África 24 Sport",
            category = ChannelCategory.SPORTS,
            country = "África / Francia",
            language = "Francés / Inglés",
            streamUrl = "https://africa24.vedge.infomaniak.com/livecast/ik:africa24sport/manifest.m3u8",
            fallbackStreamUrl = "https://37b4c228.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWZyX0ZJRkFQbHVzRnJlbmNoX0hMUw/playlist.m3u8",
            currentProgram = "Actualidad deportiva del continente africano",
            countryCode = "za"
        ),
        TvChannel(
            id = "ch_us_golazo_network",
            number = "414",
            name = "CBS Sports Golazo Network (FAST)",
            category = ChannelCategory.SPORTS,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://jmp2.uk/plu-63a0e33a45264d000850ed7e.m3u8",
            fallbackStreamUrl = "https://bein-xtra-bein.amagi.tv/playlist.m3u8",
            currentProgram = "Fútbol internacional, análisis y resúmenes gratuitos 24/7",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_de_redbull_tv",
            number = "415",
            name = "Red Bull TV Deportes (Oficial)",
            category = ChannelCategory.SPORTS,
            country = "Europa / Global",
            language = "Inglés / Global",
            streamUrl = "https://rbmn-live.akamaized.net/hls/live/590964/BoRB-AT/master.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-63a0e33a45264d000850ed7e.m3u8",
            currentProgram = "Deportes extremos, automovilismo, surf y ciclismo en vivo",
            countryCode = "de"
        ),
        TvChannel(
            id = "ch_de_dazn_darts",
            number = "416",
            name = "DAZN Darts x Pluto TV (Oficial FAST)",
            category = ChannelCategory.SPORTS,
            country = "Alemania",
            language = "Alemán / Inglés",
            streamUrl = "https://jmp2.uk/plu-64b67f0424ade50008a3be17.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-64d626ac9b414d000820e2fc.m3u8",
            currentProgram = "Torneos oficiales de dardos en señal gratuita FAST",
            countryCode = "de"
        ),
        TvChannel(
            id = "ch_uk_fifa_women",
            number = "417",
            name = "FIFA+ Fútbol Femenino (Oficial)",
            category = ChannelCategory.SPORTS,
            country = "Reino Unido / Global",
            language = "Inglés",
            streamUrl = "https://jmp2.uk/plu-68ac5403de4a734954b5ab75.m3u8",
            fallbackStreamUrl = "https://95cedebd.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/Vml6aW9fRklGQVBsdXNFbmdsaXNoX0hMUw/playlist.m3u8",
            currentProgram = "Torneos, partidos y documentales de fútbol femenino FIFA+",
            countryCode = "uk"
        ),
        TvChannel(
            id = "ch_ca_cbc_sports",
            number = "418",
            name = "CBC Sports (Canadá)",
            category = ChannelCategory.SPORTS,
            country = "Canadá",
            language = "Inglés",
            streamUrl = "https://cbcsports-live.lg.mncdn.com/cbcsports_live/cbcsports/playlist.m3u8",
            fallbackStreamUrl = "https://d2w9q46ikgrcwx.cloudfront.net/v1/master/3722c60a815c199d9c0ef36c5b73da68a62b09d1/cc-of5cbk3sav3w5/v1/sysdata_s_p_a_fifa_7/samsungheadend_us/latest/main/hls/playlist.m3u8",
            currentProgram = "Transmisión pública deportiva de Canadá en vivo",
            countryCode = "ca"
        ),
        TvChannel(
            id = "ch_us_fifa_usa",
            number = "419",
            name = "FIFA+ Estados Unidos (Oficial)",
            category = ChannelCategory.SPORTS,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://d2w9q46ikgrcwx.cloudfront.net/v1/master/3722c60a815c199d9c0ef36c5b73da68a62b09d1/cc-of5cbk3sav3w5/v1/sysdata_s_p_a_fifa_7/samsungheadend_us/latest/main/hls/playlist.m3u8",
            fallbackStreamUrl = "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8",
            currentProgram = "Mundiales FIFA, fútbol y resúmenes oficiales",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_asia_arirang",
            number = "340",
            name = "Arirang TV (Corea / Asia)",
            category = ChannelCategory.ENTERTAINMENT,
            country = "Asia / Corea del Sur",
            language = "Inglés / Coreano",
            streamUrl = "https://amdlive-ch01-ctnd-com.akamaized.net/arirang_1ch/smil:arirang_1ch.smil/playlist.m3u8",
            fallbackStreamUrl = "https://d2e1asnsl7br7b.cloudfront.net/7782e205e72f43aeb4a48ec97f66ebbe/index.m3u8",
            currentProgram = "K-Pop, cultura asiática y noticias internacionales",
            countryCode = "kr"
        ),
        TvChannel(
            id = "ch_asia_cna",
            number = "341",
            name = "CNA Asia (Singapur)",
            category = ChannelCategory.NEWS,
            country = "Asia / Singapur",
            language = "Inglés",
            streamUrl = "https://d2e1asnsl7br7b.cloudfront.net/7782e205e72f43aeb4a48ec97f66ebbe/index.m3u8",
            fallbackStreamUrl = "https://amdlive-ch01-ctnd-com.akamaized.net/arirang_1ch/smil:arirang_1ch.smil/playlist.m3u8",
            currentProgram = "Noticias de Asia-Pacífico y reportajes globales",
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
        ),
        TvSeries(
            id = "mov_bucket_of_blood",
            title = "Un Cubo de Sangre (Comedia Terror)",
            genre = SeriesGenre.HORROR,
            year = 1959,
            ratingLabel = "4.8 • Culto",
            creator = "Roger Corman • Completa",
            synopsis = "Sátira de terror y humor negro donde un torpe camarero se vuelve famoso creando esculturas perturbadoras.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("ABucketofBlood"),
            bannerUrl = archiveImg("ABucketofBlood"),
            countryCode = "us",
            episodes = listOf(
                Episode(
                    id = "ep_bob_1",
                    seriesId = "mov_bucket_of_blood",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1959)",
                    description = "Clásico de comedia de terror de Roger Corman.",
                    durationLabel = "1h 06m",
                    durationSeconds = 3960L,
                    streamUrl = "https://archive.org/download/ABucketofBlood/Bucket_1959.mp4",
                    fallbackStreamUrl = "https://archive.org/download/TheLittleShopOfHorrors1960/The-Little-Shop-of-Horrors.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_nightmare_castle",
            title = "El Castillo de las Pesadillas",
            genre = SeriesGenre.HORROR,
            year = 1965,
            ratingLabel = "4.8 • Gótico",
            creator = "Barbara Steele • Completa",
            synopsis = "Terror gótico italiano lleno de pasadizos secretos, experimentos prohibidos y espíritus vengativos.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("nightmare_castle"),
            bannerUrl = archiveImg("nightmare_castle"),
            countryCode = "it",
            episodes = listOf(
                Episode(
                    id = "ep_nc_1",
                    seriesId = "mov_nightmare_castle",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1965)",
                    description = "Cine gótico clásico protagonizado por Barbara Steele.",
                    durationLabel = "1h 30m",
                    durationSeconds = 5400L,
                    streamUrl = "https://archive.org/download/nightmare_castle/M4V10002.mp4",
                    fallbackStreamUrl = "https://archive.org/download/House_On_Haunted_Hill.avi/The_House_on_Haunted_Hill.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_giant_leeches",
            title = "El Ataque de las Sanguijuelas Gigantes",
            genre = SeriesGenre.HORROR,
            year = 1959,
            ratingLabel = "4.6 • Terror",
            creator = "Cine Drive-In • Completa",
            synopsis = "Extrañas criaturas mutantes emergen de un pantano profundo acechando a todo aquel que se acerca por la noche.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("AttackOfTheGiantLeeches"),
            bannerUrl = archiveImg("AttackOfTheGiantLeeches"),
            countryCode = "us",
            episodes = listOf(
                Episode(
                    id = "ep_agl_1",
                    seriesId = "mov_giant_leeches",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1959)",
                    description = "Clásico de monstruos y terror clásico de los años 50.",
                    durationLabel = "1h 02m",
                    durationSeconds = 3720L,
                    streamUrl = "https://archive.org/download/AttackOfTheGiantLeeches/AttackOfTheGiantLeeches.mp4",
                    fallbackStreamUrl = "https://archive.org/download/TheScreamingSkull/TheScreamingSkull.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_screaming_skull",
            title = "El Cráneo que Grita",
            genre = SeriesGenre.HORROR,
            year = 1958,
            ratingLabel = "4.7 • Suspenso",
            creator = "Terror Psicológico • Completa",
            synopsis = "Una recién casada se muda a la mansión de su esposo donde extraños cráneos y alaridos nocturnos amenazan su cordura.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("TheScreamingSkull"),
            bannerUrl = archiveImg("TheScreamingSkull"),
            countryCode = "us",
            episodes = listOf(
                Episode(
                    id = "ep_ssk_1",
                    seriesId = "mov_screaming_skull",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1958)",
                    description = "Clásico de terror psicológico y suspenso en dominio público.",
                    durationLabel = "1h 08m",
                    durationSeconds = 4080L,
                    streamUrl = "https://archive.org/download/TheScreamingSkull/TheScreamingSkull.mp4",
                    fallbackStreamUrl = "https://archive.org/download/House_On_Haunted_Hill.avi/The_House_on_Haunted_Hill.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_decay_2012",
            title = "Decay: Infección Zombi (2012)",
            genre = SeriesGenre.HORROR,
            year = 2012,
            ratingLabel = "4.8 • Moderna CC",
            creator = "Cine Zombi 2012 • Completa",
            synopsis = "Terror moderno de supervivencia zombi cuando un accidente en un acelerador de partículas desata una infección letal.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("Decay2012-TheLhcZombieFilmfullFilm"),
            bannerUrl = archiveImg("Decay2012-TheLhcZombieFilmfullFilm"),
            countryCode = "uk",
            episodes = listOf(
                Episode(
                    id = "ep_decay_1",
                    seriesId = "mov_decay_2012",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa HD (2012)",
                    description = "Terror moderno bajo licencia Creative Commons.",
                    durationLabel = "1h 15m",
                    durationSeconds = 4500L,
                    streamUrl = "https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_720p.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_Low.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_horror_express_sub_es",
            title = "Pánico en el Expreso (Sub. Español)",
            genre = SeriesGenre.HORROR,
            year = 1973,
            ratingLabel = "4.9 • Sub. Español",
            creator = "Subtitulada al Español",
            synopsis = "Una criatura milenaria despierta dentro de un tren nocturno y desata el pánico entre todos los pasajeros.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("HorrorExpresswithSpanishSubtitles"),
            bannerUrl = archiveImg("HorrorExpresswithSpanishSubtitles"),
            countryCode = "es",
            episodes = listOf(
                Episode(
                    id = "ep_he_es_1",
                    seriesId = "mov_horror_express_sub_es",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (Sub. Español)",
                    description = "Christopher Lee y Peter Cushing con subtítulos en español.",
                    durationLabel = "1h 30m",
                    durationSeconds = 5400L,
                    streamUrl = "https://archive.org/download/HorrorExpresswithSpanishSubtitles/horror_express_subs.mp4",
                    fallbackStreamUrl = "https://archive.org/download/HorrorExpresswithSpanishSubtitles/horror_express_subs_512kb.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_the_terror_sub_es",
            title = "El Terror en el Castillo (Sub. Español)",
            genre = SeriesGenre.HORROR,
            year = 1963,
            ratingLabel = "4.7 • Sub. Español",
            creator = "Subtitulada al Español",
            synopsis = "Un oficial atrapado en un castillo junto al mar descubre un secreto sobrenatural con Jack Nicholson y Boris Karloff.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("TheTerrorwithSpanishSubtitles"),
            bannerUrl = archiveImg("TheTerrorwithSpanishSubtitles"),
            countryCode = "es",
            episodes = listOf(
                Episode(
                    id = "ep_tt_es_1",
                    seriesId = "mov_the_terror_sub_es",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (Sub. Español)",
                    description = "Suspenso gótico con subtítulos completos en español.",
                    durationLabel = "1h 21m",
                    durationSeconds = 4860L,
                    streamUrl = "https://archive.org/download/TheTerrorwithSpanishSubtitles/TheTerror_512kb_sub.mp4",
                    fallbackStreamUrl = "https://archive.org/download/HorrorExpresswithSpanishSubtitles/horror_express_subs.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_scared_to_death_sub_es",
            title = "Muertos de Miedo (Sub. Español)",
            genre = SeriesGenre.HORROR,
            year = 1963,
            ratingLabel = "4.6 • Sub. Español",
            creator = "Subtitulada al Español",
            synopsis = "Una mujer narra desde la morgue los extraños sucesos y conspiraciones que acabaron con su vida.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("ScaredToDeathwithSpanishSubtitles"),
            bannerUrl = archiveImg("ScaredToDeathwithSpanishSubtitles"),
            countryCode = "es",
            episodes = listOf(
                Episode(
                    id = "ep_std_es_1",
                    seriesId = "mov_scared_to_death_sub_es",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (Sub. Español)",
                    description = "Terror con Bela Lugosi y subtítulos completos en español.",
                    durationLabel = "1h 05m",
                    durationSeconds = 3900L,
                    streamUrl = "https://archive.org/download/ScaredToDeathwithSpanishSubtitles/Scared_to_Death_512kb_sub.mp4",
                    fallbackStreamUrl = "https://archive.org/download/TheTerrorwithSpanishSubtitles/TheTerror_512kb_sub.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_little_shop_sub_es",
            title = "La Tiendita de los Horrores (Sub. Español)",
            genre = SeriesGenre.HORROR,
            year = 1960,
            ratingLabel = "4.8 • Comedia Terror ES",
            creator = "Subtitulada al Español",
            synopsis = "Comedia de terror donde una planta carnívora parlante exige víctimas humanas para seguir creciendo.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("TheLittleShopOfHorrorswithSpanishSubtitles"),
            bannerUrl = archiveImg("TheLittleShopOfHorrorswithSpanishSubtitles"),
            countryCode = "es",
            episodes = listOf(
                Episode(
                    id = "ep_lsh_es_1",
                    seriesId = "mov_little_shop_sub_es",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (Sub. Español)",
                    description = "Comedia de terror completa con subtítulos en español.",
                    durationLabel = "1h 12m",
                    durationSeconds = 4320L,
                    streamUrl = "https://archive.org/download/TheLittleShopOfHorrorswithSpanishSubtitles/The_Little_Shop_of_Horrors_512kb_sub.mp4",
                    fallbackStreamUrl = "https://archive.org/download/ScaredToDeathwithSpanishSubtitles/Scared_to_Death_512kb_sub.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_man_in_attic_sub_es",
            title = "El Hombre en el Ático (Sub. Español)",
            genre = SeriesGenre.HORROR,
            year = 1953,
            ratingLabel = "4.7 • Suspenso ES",
            creator = "Subtitulada al Español",
            synopsis = "Un misterioso inquilino nocturno desata sospechas mortales cuando comienzan a aparecer crímenes en el barrio.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("ManInTheAtticwithSpanishSubtitles"),
            bannerUrl = archiveImg("ManInTheAtticwithSpanishSubtitles"),
            countryCode = "es",
            episodes = listOf(
                Episode(
                    id = "ep_mia_es_1",
                    seriesId = "mov_man_in_attic_sub_es",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (Sub. Español)",
                    description = "Thriller psicológico con subtítulos en español.",
                    durationLabel = "1h 22m",
                    durationSeconds = 4920L,
                    streamUrl = "https://archive.org/download/ManInTheAtticwithSpanishSubtitles/Man_in_the_Attic_512kb_sub.mp4",
                    fallbackStreamUrl = "https://archive.org/download/TheTerrorwithSpanishSubtitles/TheTerror_512kb_sub.mp4"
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
            "guatemala" in text || "aurora media" in text -> "gt"
            "el salvador" in text -> "sv"
            "honduras" in text -> "hn"
            "costa rica" in text -> "cr"
            "panamá" in text || "panama" in text -> "pa"
            "dominican" in text -> "do"
            "ecuador" in text -> "ec"
            "uruguay" in text -> "uy"
            "paraguay" in text -> "py"
            "venezuela" in text -> "ve"
            "canadá" in text || "canada" in text -> "ca"
            "ee. uu." in text || "estados unidos" in text || "nasa" in text -> "us"
            "reino unido" in text || "uk" in text || "brit" in text -> "uk"
            "francia" in text || "france" in text -> "fr"
            "alemania" in text || "dw " in text || "germany" in text -> "de"
            "italia" in text || "italy" in text -> "it"
            "portugal" in text -> "pt"
            "brasil" in text || "brazil" in text -> "br"
            "japón" in text || "japon" in text || "japan" in text -> "jp"
            "corea" in text || "korea" in text || "arirang" in text -> "kr"
            "india" in text -> "in"
            "australia" in text -> "au"
            "áfrica" in text || "africa" in text || "sudáfrica" in text -> "za"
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
