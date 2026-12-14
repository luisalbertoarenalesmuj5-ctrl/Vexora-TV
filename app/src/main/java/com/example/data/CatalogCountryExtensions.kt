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
            currentProgram = "Cine contemporáneo, documentales y cultura española",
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
            id = "ch_gt_tv_azteca_guate",
            number = "154",
            name = "TV Azteca Guate (Guatemala HD)",
            category = ChannelCategory.NEWS,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://azt-mun.otteravision.com/azt/mun/mun.m3u8",
            fallbackStreamUrl = "https://cdn.streamhispanatv.net:3390/live/sastvgtlive.m3u8||https://183.giatvcdn.com/giatv/giatv-worldtvgt/worldtvgt/playlist.m3u8||https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/e/eb/Azteca_Internacional_logo_2023.png",
            currentProgram = "Hechos Guatemala, Fuerza Informativa Azteca y actualidad en directo",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_sas_tv",
            number = "170",
            name = "SAS TV Noticias (Guatemala HD)",
            category = ChannelCategory.NEWS,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://cdn.streamhispanatv.net:3390/live/sastvgtlive.m3u8",
            fallbackStreamUrl = "https://183.giatvcdn.com/giatv/giatv-worldtvgt/worldtvgt/playlist.m3u8||https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8||https://dc1644a9jazgj.cloudfront.net/beIN_Sports_Xtra_Espanol.m3u8",
            logoUrl = "https://i.imgur.com/VShjB3o.png",
            currentProgram = "Noticias de Guatemala, deportes nacionales y cobertura en directo",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_world_tv",
            number = "155",
            name = "World TV Guatemala (HD)",
            category = ChannelCategory.ENTERTAINMENT,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://183.giatvcdn.com/giatv/giatv-worldtvgt/worldtvgt/playlist.m3u8",
            fallbackStreamUrl = "https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8||https://dc1644a9jazgj.cloudfront.net/beIN_Sports_Xtra_Espanol.m3u8",
            logoUrl = "https://i.ibb.co/G4cTmRgz/World-Tv-Guatemala.png",
            currentProgram = "Señal en vivo desde Guatemala con variedades, música y actualidad",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_sol_tv",
            number = "156",
            name = "Sol TV Guatemala (HD)",
            category = ChannelCategory.NEWS,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8",
            fallbackStreamUrl = "https://183.giatvcdn.com/giatv/giatv-worldtvgt/worldtvgt/playlist.m3u8||https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
            logoUrl = "https://i.ibb.co/YXYv8sf/logo-soltv2.png",
            currentProgram = "Noticias nacionales de Guatemala y cobertura regional en vivo",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_tv_maya",
            number = "157",
            name = "TV Maya Oficial (Guatemala)",
            category = ChannelCategory.DOCUMENTARY,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://5ca9af4645e15.streamlock.net/mayas/videomayas/playlist.m3u8",
            fallbackStreamUrl = "https://183.giatvcdn.com/giatv/giatv-worldtvgt/worldtvgt/playlist.m3u8||https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8",
            logoUrl = "https://i.imgur.com/BGFa4OO.png",
            currentProgram = "Cultura, documentales y programación educativa de Guatemala",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_mas_tv",
            number = "158",
            name = "MAS TV Guatemala",
            category = ChannelCategory.ENTERTAINMENT,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://cdn.streamhispanatv.net:3011/live/mastvgtlive.m3u8",
            fallbackStreamUrl = "https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8||https://183.giatvcdn.com/giatv/giatv-worldtvgt/worldtvgt/playlist.m3u8",
            logoUrl = "https://i.imgur.com/3XuwlkQ.jpg",
            currentProgram = "Entretenimiento familiar y televisión guatemalteca en directo",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_canal13_esquipulas",
            number = "159",
            name = "Canal 13 Esquipulas (Guatemala)",
            category = ChannelCategory.NEWS,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://tv91.hostingnuclear.com:19360/intercable/intercable.m3u8",
            fallbackStreamUrl = "https://vs20.live.opencaster.com/canal13tlcom_bef56183/index.m3u8||https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8",
            logoUrl = "https://i.imgur.com/INKZvlN.png",
            currentProgram = "Noticieros locales, deportes y transmisión abierta desde Esquipulas",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_telecosta",
            number = "160",
            name = "Telecosta Escuintla (Guatemala)",
            category = ChannelCategory.ENTERTAINMENT,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://tv91.hostingnuclear.com:19360/telecosta/telecosta.m3u8",
            fallbackStreamUrl = "https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8||https://183.giatvcdn.com/giatv/giatv-worldtvgt/worldtvgt/playlist.m3u8",
            logoUrl = "https://www.telecostaescuintla.com/gallery_gen/f57408fa00aca6d969248be4b56b48e6.png",
            currentProgram = "Señal en vivo desde la Costa Sur de Guatemala: noticias y entretenimiento",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_guatevision",
            number = "161",
            name = "Guatevisión Noticias (Guatemala HD)",
            category = ChannelCategory.NEWS,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://mdstrm.com/live-stream-playlist/69f8df22a762c9b1ab3eabca.m3u8",
            fallbackStreamUrl = "https://cdn.streamhispanatv.net:3390/live/sastvgtlive.m3u8||https://cdn.streamhispanatv.net:3076/live/visiontvlive.m3u8||https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8",
            logoUrl = "https://i.imgur.com/mbmHPnO.png",
            currentProgram = "Noticiero Guatevisión, Sin Filtro, Viva la Mañana y actualidad nacional",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_canal7_noti7",
            number = "162",
            name = "Canal 7 • Noti7 (Guatemala HD)",
            category = ChannelCategory.NEWS,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://mdstrm.com/live-stream-playlist/69f8df22a762c9b1ab3eabca.m3u8",
            fallbackStreamUrl = "https://cdn.streamhispanatv.net:3390/live/sastvgtlive.m3u8||https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8||https://183.giatvcdn.com/giatv/giatv-worldtvgt/worldtvgt/playlist.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/0/05/Canal_7_Guatemala_2022.png",
            currentProgram = "Noti7, Nuestro Mundo, T13 Noticias y emisión nacional de Guatemala",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_tn23",
            number = "172",
            name = "TN23 • Todo Noticias 23 (Guatemala HD)",
            category = ChannelCategory.NEWS,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://mdstrm.com/live-stream-playlist/69f8df22a762c9b1ab3eabca.m3u8",
            fallbackStreamUrl = "https://cdn.streamhispanatv.net:3390/live/sastvgtlive.m3u8||https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8||https://183.giatvcdn.com/giatv/giatv-worldtvgt/worldtvgt/playlist.m3u8",
            currentProgram = "TN23 noticias 24 horas de Guatemala, tránsito, clima y última hora",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_vision_tv",
            number = "163",
            name = "Visión TV Noticias (Guatemala HD)",
            category = ChannelCategory.NEWS,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://cdn.streamhispanatv.net:3076/live/visiontvlive.m3u8",
            fallbackStreamUrl = "https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8||https://mdstrm.com/live-stream-playlist/69f8df22a762c9b1ab3eabca.m3u8",
            logoUrl = "https://i.imgur.com/S0JrfIl.png",
            currentProgram = "Noticieros de Guatemala, entrevistas, opinión pública y reportajes",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_multivision_c3",
            number = "164",
            name = "Multivisión Canal 3 (Guatemala HD)",
            category = ChannelCategory.NEWS,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://video03.logicahost.com.br/maxivisiontv/maxivisiontv/playlist.m3u8",
            fallbackStreamUrl = "https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8||https://tv91.hostingnuclear.com:19360/intercable/intercable.m3u8",
            logoUrl = "https://i.imgur.com/6bdj2BV.jpg",
            currentProgram = "Noticiero regional guatemalteco, opinión y actualidad",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_maxivision",
            number = "171",
            name = "Maxivisión TV Noticias (Guatemala HD)",
            category = ChannelCategory.NEWS,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://video03.logicahost.com.br/maxivisiontv/maxivisiontv/playlist.m3u8",
            fallbackStreamUrl = "https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8||https://tv91.hostingnuclear.com:19360/intercable/intercable.m3u8",
            logoUrl = "https://i.imgur.com/UC8WrEN.jpg",
            currentProgram = "Informativos locales, actualidad departamental y cobertura en directo",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_sil_tv",
            number = "165",
            name = "SIL TV Noticias (Guatemala HD)",
            category = ChannelCategory.NEWS,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://183.giatvcdn.com/giatv/giatv-SilTvOnline/SilTvOnline/playlist.m3u8",
            fallbackStreamUrl = "https://183.giatvcdn.com/giatv/giatv-worldtvgt/worldtvgt/playlist.m3u8||https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8",
            logoUrl = "https://i.imgur.com/tWZXRVu.png",
            currentProgram = "Noticias de Guatemala, análisis ciudadano y transmisión regional HD",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_canal13_chiquimula",
            number = "166",
            name = "Canal 13 Chiquimula Noticias (Guatemala)",
            category = ChannelCategory.NEWS,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://vs20.live.opencaster.com/canal13tlcom_bef56183/index.m3u8",
            fallbackStreamUrl = "https://tv91.hostingnuclear.com:19360/intercable/intercable.m3u8||https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8",
            logoUrl = "https://i.imgur.com/INKZvlN.png",
            currentProgram = "Noticias del oriente de Guatemala, Chiquimula y cobertura local",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_canal100_chinique",
            number = "167",
            name = "Canal 100 Chinique • Quiché Noticias",
            category = ChannelCategory.NEWS,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://183.giatvcdn.com/giatv/giatv-chinique100tvenvivo/chinique100tvenvivo/playlist.m3u8",
            fallbackStreamUrl = "https://183.giatvcdn.com/giatv/giatv-worldtvgt/worldtvgt/playlist.m3u8||https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8",
            logoUrl = "https://i.imgur.com/ygNKJXx.png",
            currentProgram = "Noticias de Quiché, reportajes comunitarios y actualidad guatemalteca",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_radio_coatan",
            number = "168",
            name = "Radio Coatán Canal 21 (Huehuetenango)",
            category = ChannelCategory.NEWS,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://s2.tvdatta.com:3112/hybrid/play.m3u8",
            fallbackStreamUrl = "https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8||https://183.giatvcdn.com/giatv/giatv-worldtvgt/worldtvgt/playlist.m3u8",
            logoUrl = "https://i.imgur.com/569xc5o.png",
            currentProgram = "Noticiero de Huehuetenango, occidente de Guatemala y radio-TV en vivo",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_amigos_tv",
            number = "169",
            name = "Amigos TV Chiquimula (Guatemala)",
            category = ChannelCategory.NEWS,
            country = "Guatemala",
            language = "Español",
            streamUrl = "https://antmedia.cablevisionrobles.com:5443/LiveApp/streams/CqwAgRagMvBNYN8c1731608980342.m3u8",
            fallbackStreamUrl = "https://vs20.live.opencaster.com/canal13tlcom_bef56183/index.m3u8||https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8",
            logoUrl = "https://i.ibb.co/tLhcNTD/amigos-tv-chiquimula.png",
            currentProgram = "Informativo local de Chiquimula, eventos y noticias de Guatemala",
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
            fallbackStreamUrl = "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8||https://d3b6q2ou5kp8ke.cloudfront.net/ESPNTheOcho.m3u8||https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            currentProgram = "Liga de Guatemala, fútbol internacional y cobertura deportiva en español",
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
            currentProgram = "Selección de Guatemala, FIFA+ y resúmenes del fútbol centroamericano",
            countryCode = "gt"
        ),
        TvChannel(
            id = "ch_gt_claro_sports",
            number = "153",
            name = "Claro Sports / Deportes LATAM",
            category = ChannelCategory.SPORTS,
            country = "México / Guatemala",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-5dcde07af1c85b0009b18651.m3u8",
            fallbackStreamUrl = "https://dc1644a9jazgj.cloudfront.net/beIN_Sports_Xtra_Espanol.m3u8||https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8",
            currentProgram = "Liga MX, Claro Sports, fútbol mexicano y torneos en español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_es_realmadrid",
            number = "115",
            name = "Real Madrid TV (LaLiga y Champions)",
            category = ChannelCategory.SPORTS,
            country = "España",
            language = "Español",
            streamUrl = "https://rmtv.akamaized.net/hls/live/2043153/rmtv-es-web/master.m3u8",
            fallbackStreamUrl = "https://rmtv.akamaized.net/hls/live/2043154/rmtv-en-web/master.m3u8||https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8||https://d63fabad.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWVzX0ZJRkFQbHVzU3BhbmlzaF9ITFM/playlist.m3u8",
            currentProgram = "LaLiga EA Sports y UEFA Champions League: previas, análisis y resúmenes",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_es_top_barca",
            number = "114",
            name = "Top Barça • FC Barcelona (LaLiga / Champions)",
            category = ChannelCategory.SPORTS,
            country = "España",
            language = "Español",
            streamUrl = "https://amg17560-fcb-amg17560c2-samsung-es-9803.playouts.now.amagi.tv/ts-eu-w1-n2/playlist/amg17560-fcbarcelona-topbarcaspanish-samsunges/playlist.m3u8",
            fallbackStreamUrl = "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8||https://rmtv.akamaized.net/hls/live/2043153/rmtv-es-web/master.m3u8||https://d63fabad.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWVzX0ZJRkFQbHVzU3BhbmlzaF9ITFM/playlist.m3u8",
            currentProgram = "FC Barcelona, LaLiga Española, UEFA Champions League y clásicos",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_es_esport3",
            number = "116",
            name = "Esport3 • Fútbol Español (3Cat)",
            category = ChannelCategory.SPORTS,
            country = "España",
            language = "Catalán / Español",
            streamUrl = "https://directes-tv-int.3catdirectes.cat/live-content/esport3-hls/master.m3u8",
            fallbackStreamUrl = "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            currentProgram = "Actualidad de LaLiga, FC Barcelona, Girona y fútbol español en directo",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_es_betis_tv",
            number = "117",
            name = "Betis / Sevilla Deportes TV (España)",
            category = ChannelCategory.SPORTS,
            country = "España",
            language = "Español",
            streamUrl = "https://especial7tv.gestec-video.com/hls/7TVSEVILLA.m3u8",
            fallbackStreamUrl = "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8||https://rmtv.akamaized.net/hls/live/2043153/rmtv-es-web/master.m3u8",
            currentProgram = "Real Betis, Sevilla FC y actualidad deportiva de LaLiga Española",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_es_vinx_deportes",
            number = "120",
            name = "Vinx Deportes España (LaLiga / Fútbol)",
            category = ChannelCategory.SPORTS,
            country = "España",
            language = "Español",
            streamUrl = "https://live.enfoque.media:5443/live/streams/vinxtv.m3u8",
            fallbackStreamUrl = "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            currentProgram = "Actualidad futbolística de España, categorías nacionales y análisis",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_es_gol_play",
            number = "118",
            name = "Gol Play / Fútbol España",
            category = ChannelCategory.SPORTS,
            country = "España",
            language = "Español",
            streamUrl = "https://d63fabad.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWVzX0ZJRkFQbHVzU3BhbmlzaF9ITFM/playlist.m3u8",
            fallbackStreamUrl = "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8||https://jmp2.uk/plu-5e98b0447665f200078caded.m3u8",
            currentProgram = "Fútbol español, resúmenes de LaLiga, peleas y deporte en abierto",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_es_laliga_copa_la1",
            number = "119",
            name = "RTVE Deportes y Copa del Rey",
            category = ChannelCategory.SPORTS,
            country = "España",
            language = "Español",
            streamUrl = "https://rtvelivestream.rtve.es/rtvesec/la1/la1_main_dvr.m3u8",
            fallbackStreamUrl = "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            currentProgram = "Copa del Rey, Selección Española y grandes citas del fútbol de España",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_es_tv3_futbol",
            number = "121",
            name = "TV3 HD • Fútbol Catalán (LaLiga / Copa)",
            category = ChannelCategory.SPORTS,
            country = "España",
            language = "Catalán / Español",
            streamUrl = "https://directes-tv-int-dev.3catdirectes.cat/live-content/tv3-uhd-cmaf/master.m3u8",
            fallbackStreamUrl = "https://directes3-tv-int.3catdirectes.cat/live-content/tvi-hls/master.m3u8||https://directes-tv-int.3catdirectes.cat/live-content/esport3-hls/master.m3u8||https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            logoUrl = "https://pbs.twimg.com/profile_images/1269286508625891328/rVes9BS__200x200.png",
            currentProgram = "FC Barcelona, Girona, Copa del Rey y especiales de LaLiga Española",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_es_etb1_deportes",
            number = "122",
            name = "ETB 1 HD • Fútbol Vasco (LaLiga / Copa)",
            category = ChannelCategory.SPORTS,
            country = "España",
            language = "Euskera / Español",
            streamUrl = "https://multimedia.eitb.eus/live-content/etb1hd-hls/master.m3u8",
            fallbackStreamUrl = "https://cdn1.etbon.eus/etb1/index.m3u8||https://cdn1.etbon.eus/oc1/index.m3u8||https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/f/f4/ETB1_2022_logo.svg/500px-ETB1_2022_logo.svg.png",
            currentProgram = "Athletic Club, Real Sociedad, Alavés y fútbol vasco en LaLiga",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_es_canal_sur_futbol",
            number = "123",
            name = "Canal Sur • Fútbol Andalucía (Málaga / Sevilla)",
            category = ChannelCategory.SPORTS,
            country = "España",
            language = "Español",
            streamUrl = "https://live-24-canalsur.interactvty.pro/9bb0f4edcb8946e79f5017ddca6c02b0/74cdbd1b401a7598ab8f3e9b5652c9909daa60dd4f6f96f28396a3f1cfd926f2.m3u8",
            fallbackStreamUrl = "https://especial7tv.gestec-video.com/hls/7TVSEVILLA.m3u8||https://especial7tv.gestec-video.com/hls/regional.m3u8||https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            logoUrl = "https://graph.facebook.com/canalsurradioytv/picture?width=200&height=200",
            currentProgram = "Málaga CF, Sevilla FC, Real Betis y actualidad de LaLiga Española",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_es_tvg_eventos",
            number = "124",
            name = "TVG Eventos • Fútbol Galicia (LaLiga)",
            category = ChannelCategory.SPORTS,
            country = "España",
            language = "Gallego / Español",
            streamUrl = "https://crtvg-events1.flumotion.cloud/playlist.m3u8",
            fallbackStreamUrl = "https://crtvg-events2.flumotion.cloud/playlist.m3u8||https://crtvg-europa.flumotion.cloud/playlist_dvr.m3u8||https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            logoUrl = "https://graph.facebook.com/CRTVG/picture?width=200&height=200",
            currentProgram = "Celta de Vigo, Deportivo y actualidad del fútbol español en directo",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_es_redbull_es",
            number = "125",
            name = "Red Bull TV Español HD (Deportes)",
            category = ChannelCategory.SPORTS,
            country = "España / Europa",
            language = "Español",
            streamUrl = "https://886bd3fbc782459f8de7555d32d7e9ce.mediatailor.us-west-2.amazonaws.com/v1/master/ba62fe743df0fe93366eba3a257d792884136c7f/LINEAR-957-WORBLATAMESFAST-WHALETVPLUS/957/whaletvplus/hls/master/playlist.m3u8",
            fallbackStreamUrl = "https://3ea22335.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWdiX1JlZEJ1bGxUVl9ITFM/playlist.m3u8||https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            logoUrl = "https://images.pluto.tv/channels/5e7cb84a172a0f0007da69e4/colorLogoPNG.png",
            currentProgram = "Deportes internacionales en español, motor y torneos en vivo HD",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_eu_morethansports",
            number = "421",
            name = "MoreThanSports TV (Fútbol EU HD)",
            category = ChannelCategory.SPORTS,
            country = "Europa / España",
            language = "Inglés / Europa",
            streamUrl = "https://mts1.iptv-playoutcenter.de/mts/mts-web/playlist.m3u8",
            fallbackStreamUrl = "https://3ea22335.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWdiX1JlZEJ1bGxUVl9ITFM/playlist.m3u8||https://jmp2.uk/plu-63a0e33a45264d000850ed7e.m3u8",
            logoUrl = "https://graph.facebook.com/mtssportstv/picture?width=200&height=200",
            currentProgram = "Fútbol europeo, ligas internacionales y competiciones en directo",
            countryCode = "de"
        ),
        TvChannel(
            id = "ch_us_stadium_sports",
            number = "422",
            name = "Stadium Sports Live (Oficial HD)",
            category = ChannelCategory.SPORTS,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://2d006483e2aa43fe812f7b464cb2916d.mediatailor.us-east-1.amazonaws.com/v1/master/44f73ba4d03e9607dcd9bebdcb8494d86964f1d8/Samsung_Stadium/playlist.m3u8",
            fallbackStreamUrl = "https://d3b6q2ou5kp8ke.cloudfront.net/ESPNTheOcho.m3u8||https://jmp2.uk/plu-63a0e33a45264d000850ed7e.m3u8",
            logoUrl = "https://pbs.twimg.com/profile_images/1912970794524610560/M1vEMVlm_200x200.jpg",
            currentProgram = "Mesa deportiva en directo, análisis de fútbol y resúmenes HD",
            countryCode = "us"
        ),

        // Estados Unidos
        TvChannel(
            id = "ch_us_espn_ocho",
            number = "400",
            name = "ESPN8: The Ocho (Oficial HD)",
            category = ChannelCategory.SPORTS,
            country = "Estados Unidos",
            language = "Inglés / Deportes",
            streamUrl = "https://d3b6q2ou5kp8ke.cloudfront.net/ESPNTheOcho.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-63a0e33a45264d000850ed7e.m3u8||https://bein-xtra-bein.amagi.tv/playlist.m3u8||https://dc1644a9jazgj.cloudfront.net/beIN_Sports_Xtra_Espanol.m3u8",
            currentProgram = "ESPN8 Oficial HD • Deportes alternativos, torneos y acción en vivo",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_us_fox_weather",
            number = "401",
            name = "FOX Weather (Oficial HD)",
            category = ChannelCategory.NEWS,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://247wlive.foxweather.com/stream/index.m3u8",
            fallbackStreamUrl = "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8||https://live.france24.com/hls/live/2037218-b/F24_EN_HI_HLS/master_5000.m3u8||https://d1jzu95oc8fgt3.cloudfront.net/FOX_Sports.m3u8",
            currentProgram = "FOX Weather Oficial HD • Clima en vivo, radar y cobertura 24/7",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_aciptv_fox_sports",
            number = "423",
            name = "FOX Sports (1080p Señal Máxima)",
            category = ChannelCategory.SPORTS,
            country = "Estados Unidos / Global",
            language = "Inglés / Deportes",
            streamUrl = "https://d1jzu95oc8fgt3.cloudfront.net/FOX_Sports.m3u8",
            fallbackStreamUrl = "https://live-manifest.production-public.tubi.io/live/d906efca-1302-4e29-b0d9-9a1d7a305d69/playlist.m3u8||https://skynewsau-live-premium.akamaized.net/hls/live/2105307/foxsportsnews/live_1080p.m3u8||https://d3b6q2ou5kp8ke.cloudfront.net/ESPNTheOcho.m3u8",
            logoUrl = "https://i.imgur.com/FhMQrJk.png",
            currentProgram = "FOX Sports 1080p HD • Fútbol, motor y resúmenes deportivos en vivo",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_sp_fox_deportes",
            number = "424",
            name = "FOX Deportes (Español HD)",
            category = ChannelCategory.SPORTS,
            country = "Estados Unidos / LATAM",
            language = "Español",
            streamUrl = "https://live-manifest.production-public.tubi.io/live/d906efca-1302-4e29-b0d9-9a1d7a305d69/playlist.m3u8",
            fallbackStreamUrl = "https://d1jzu95oc8fgt3.cloudfront.net/FOX_Sports.m3u8||https://dc1644a9jazgj.cloudfront.net/beIN_Sports_Xtra_Espanol.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3b/FOX_Deportes_logo.png/960px-FOX_Deportes_logo.png",
            currentProgram = "Fútbol en español, Liga MX, torneos internacionales y análisis FOX",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_sp_fox_sports_news",
            number = "425",
            name = "FOX Sports News (1080p)",
            category = ChannelCategory.SPORTS,
            country = "Australia / Global",
            language = "Inglés",
            streamUrl = "https://skynewsau-live-premium.akamaized.net/hls/live/2105307/foxsportsnews/live_1080p.m3u8",
            fallbackStreamUrl = "https://d1jzu95oc8fgt3.cloudfront.net/FOX_Sports.m3u8||https://d3ialx0k0mla2a.cloudfront.net/Roku_Sports_Channel.m3u8",
            logoUrl = "https://i.imgur.com/FhMQrJk.png",
            currentProgram = "Noticias deportivas 24 horas en Full HD 1080p",
            countryCode = "au"
        ),
        TvChannel(
            id = "ch_aciptv_roku_sports",
            number = "426",
            name = "Roku Sports Channel (1080p)",
            category = ChannelCategory.SPORTS,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://d3ialx0k0mla2a.cloudfront.net/Roku_Sports_Channel.m3u8",
            fallbackStreamUrl = "https://d7vulbd7rxo7j.cloudfront.net/Yahoo_Sports_Network.m3u8||https://d1jzu95oc8fgt3.cloudfront.net/FOX_Sports.m3u8",
            currentProgram = "Deportes en vivo, programas diarios y competiciones en 1080p",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_aciptv_yahoo_sports",
            number = "427",
            name = "Yahoo! Sports Network (1080p)",
            category = ChannelCategory.SPORTS,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://d7vulbd7rxo7j.cloudfront.net/Yahoo_Sports_Network.m3u8",
            fallbackStreamUrl = "https://d3ialx0k0mla2a.cloudfront.net/Roku_Sports_Channel.m3u8||https://d3b6q2ou5kp8ke.cloudfront.net/ESPNTheOcho.m3u8",
            currentProgram = "Cobertura deportiva, análisis y noticias en vivo 1080p",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_sp_tyc_sports",
            number = "428",
            name = "TyC Sports Internacional (1080p)",
            category = ChannelCategory.SPORTS,
            country = "Argentina / LATAM",
            language = "Español",
            streamUrl = "https://amg26268-amg26268c14-freelivesports-emea-10267.playouts.now.amagi.tv/ts-us-e2-n2/playlist/amg26268-sportsstudio-tycsports-freelivesportsemea/playlist.m3u8",
            fallbackStreamUrl = "https://dc1644a9jazgj.cloudfront.net/beIN_Sports_Xtra_Espanol.m3u8||https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/5/54/TyC_Sports_logo.svg/960px-TyC_Sports_logo.svg.png",
            currentProgram = "Fútbol argentino, Copa América, análisis deportivo y torneos en español",
            countryCode = "ar"
        ),
        TvChannel(
            id = "ch_sp_floracing",
            number = "429",
            name = "FloRacing 24/7 (1080p)",
            category = ChannelCategory.SPORTS,
            country = "Estados Unidos / Global",
            language = "Inglés",
            streamUrl = "https://amg02278-amg02278c1-flosports-worldwide-7592.playouts.now.amagi.tv/playlist.m3u8",
            fallbackStreamUrl = "https://3ea22335.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWdiX1JlZEJ1bGxUVl9ITFM/playlist.m3u8",
            logoUrl = "https://images.fubo.tv/channel-config-ui/station-logos/on-dark/floracing-white.png",
            currentProgram = "Automovilismo, carreras en pista y deporte motor 1080p",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_sp_swerve_combat",
            number = "430",
            name = "Swerve Combat (1080p)",
            category = ChannelCategory.SPORTS,
            country = "Estados Unidos / Global",
            language = "Inglés",
            streamUrl = "https://linear-253.frequency.stream/mt/roku/253/hls/master/playlist.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-64d626ac9b414d000820e2fc.m3u8",
            logoUrl = "https://i.imgur.com/GT0Yi2T.png",
            currentProgram = "Boxeo, MMA y deportes de combate en señal 1080p",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_us_fubo_sports",
            number = "433",
            name = "Fubo Sports Network (Oficial FAST HD)",
            category = ChannelCategory.SPORTS,
            country = "Estados Unidos / Global",
            language = "Inglés / Español",
            streamUrl = "https://dai2-xumo.fubo.tv/amagi_hls_data_xumo1212A-fubo/CDN/master.m3u8",
            fallbackStreamUrl = "https://playout.fubo.tv/plex/3.m3u8||https://aegis-cloudfront-1.tubi.video/c2ac89da-5c69-439e-b85d-d87de0548b54/5.m3u8||https://d3b6q2ou5kp8ke.cloudfront.net/ESPNTheOcho.m3u8",
            logoUrl = "https://images.fubo.tv/channel-config-ui/station-logos/on-dark/fubo-sports-network-white.png",
            currentProgram = "Fútbol internacional, resúmenes deportivos y programación Fubo FAST 24/7",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_uk_sky_news",
            number = "106",
            name = "Sky News International (Reino Unido HD)",
            category = ChannelCategory.NEWS,
            country = "Reino Unido / Global",
            language = "Inglés",
            streamUrl = "https://linear417-gb-hls1-prd-ak.cdn.skycdp.com/100e/Content/HLS_001_1080_30/Live/channel(skynews)/index_1080-30.m3u8",
            fallbackStreamUrl = "https://linear021-gb-hls1-prd-ak.cdn.skycdp.com/Content/HLS_001_sd/Live/channel(skynews)/09_hd30.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/en/thumb/5/57/Sky_News_logo.svg/640px-Sky_News_logo.svg.png",
            currentProgram = "Señal oficial abierta Sky News en directo 1080p",
            countryCode = "uk"
        ),
        TvChannel(
            id = "ch_aciptv_space_series",
            number = "640",
            name = "Space Series 1080p HD",
            category = ChannelCategory.SERIES,
            country = "Estados Unidos / Global",
            language = "Inglés / Español",
            streamUrl = "https://streams2.sofast.tv/v1/master/611d79b11b77e2f571934fd80ca1413453772ac7/18d329ef-d478-413c-b68f-c123494ac434/manifest.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5f2817d3d7573a00080f9175.m3u8||https://jmp2.uk/plu-65662f8a2c46f300088a84cc.m3u8",
            currentProgram = "Series de acción, ciencia ficción y aventura espacial en 1080p",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_aciptv_universal_action",
            number = "232",
            name = "Universal Action (1080p)",
            category = ChannelCategory.MOVIES,
            country = "Estados Unidos / Global",
            language = "Inglés",
            streamUrl = "https://xumo-xumoent-ch828-w6val.fast.nbcuni.com/live/master.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5dcb62e63d4d8f0009f36881.m3u8||https://run-rt-uh-roku.otteravision.com/run/rt_uh/rt_uh.m3u8",
            currentProgram = "Cine de acción y adrenalina Universal en alta definición 1080p",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_aciptv_azteca_intl",
            number = "123",
            name = "Azteca Internacional (1080p)",
            category = ChannelCategory.ENTERTAINMENT,
            country = "México / LATAM",
            language = "Español",
            streamUrl = "https://azt-mun.otteravision.com/azt/mun/mun.m3u8",
            fallbackStreamUrl = "https://mdstrm.com/live-stream-playlist/60b578b060947317de7b57ac.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/e/eb/Azteca_Internacional_logo_2023.png",
            currentProgram = "Entretenimiento, deportes y noticieros de TV Azteca en 1080p",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_aciptv_estrella_news",
            number = "124",
            name = "Estrella News Español (1080p)",
            category = ChannelCategory.NEWS,
            country = "EE. UU. / LATAM",
            language = "Español",
            streamUrl = "https://estrella-news-oando.amagi.tv/playlist.m3u8",
            fallbackStreamUrl = "https://xumo-xumoent-ch827-uj0ch.fast.nbcuni.com/live/master.m3u8||https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
            logoUrl = "https://i.imgur.com/HRrkhLq.png",
            currentProgram = "Noticias de última hora en español para Latinoamérica y EE. UU.",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_aciptv_telemundo_ahora",
            number = "125",
            name = "Telemundo Noticias Ahora (1080p)",
            category = ChannelCategory.NEWS,
            country = "EE. UU. / LATAM",
            language = "Español",
            streamUrl = "https://xumo-xumoent-ch827-uj0ch.fast.nbcuni.com/live/master.m3u8",
            fallbackStreamUrl = "https://estrella-news-oando.amagi.tv/playlist.m3u8||https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
            currentProgram = "Noticias Telemundo 24 horas en directo en Full HD",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_br_pluto_esportes",
            number = "431",
            name = "Pluto TV Esportes (Brasil HD)",
            category = ChannelCategory.SPORTS,
            country = "Brasil",
            language = "Portugués",
            streamUrl = "https://jmp2.uk/plu-5f32d2db0af67400077f29c4.m3u8",
            fallbackStreamUrl = "https://e3be9ac5.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctYnJfRklGQVBsdXNQb3J0dWd1ZXNlX0hMUw/playlist.m3u8",
            logoUrl = "https://images.pluto.tv/channels/5f32d2db0af67400077f29c4/colorLogoPNG.png",
            currentProgram = "Esportes ao vivo e torneios internacionais em português",
            countryCode = "br"
        ),
        TvChannel(
            id = "ch_br_redbull_br",
            number = "432",
            name = "Red Bull TV Brasil (1080p)",
            category = ChannelCategory.SPORTS,
            country = "Brasil",
            language = "Portugués",
            streamUrl = "https://d03ae6b5c6724c24867e97a3dc04934a.mediatailor.us-west-2.amazonaws.com/v1/master/ba62fe743df0fe93366eba3a257d792884136c7f/LINEAR-1026-WORBBRPTFAST-WHALETVPLUS/1026/hls/master/playlist.m3u8",
            fallbackStreamUrl = "https://3ea22335.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWdiX1JlZEJ1bGxUVl9ITFM/playlist.m3u8",
            logoUrl = "https://images.pluto.tv/channels/5e7cb84a172a0f0007da69e4/colorLogoPNG.png",
            currentProgram = "Esportes radicais, surf e competições ao vivo no Brasil",
            countryCode = "br"
        ),
        TvChannel(
            id = "ch_br_veja_tv",
            number = "350",
            name = "VEJA+ Notícias (Brasil 1080p)",
            category = ChannelCategory.NEWS,
            country = "Brasil",
            language = "Portugués",
            streamUrl = "https://gpa-vja.otteravision.com/gpa/vja/vja.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-6102e04e9ab1db0007a980a1.m3u8",
            logoUrl = "https://i.imgur.com/n0pxHo4.png",
            currentProgram = "Jornalismo, política e notícias do Brasil em 1080p",
            countryCode = "br"
        ),
        TvChannel(
            id = "ch_br_record_news",
            number = "351",
            name = "Pluto TV Record News (Brasil)",
            category = ChannelCategory.NEWS,
            country = "Brasil",
            language = "Portugués",
            streamUrl = "https://jmp2.uk/plu-6102e04e9ab1db0007a980a1.m3u8",
            fallbackStreamUrl = "https://gpa-vja.otteravision.com/gpa/vja/vja.m3u8",
            logoUrl = "https://images.pluto.tv/channels/6102e04e9ab1db0007a980a1/colorLogoPNG.png",
            currentProgram = "Record News ao vivo com cobertura nacional do Brasil",
            countryCode = "br"
        ),
        TvChannel(
            id = "ch_br_conectv",
            number = "352",
            name = "ConecTV Brasil (720p)",
            category = ChannelCategory.ENTERTAINMENT,
            country = "Brasil",
            language = "Portugués",
            streamUrl = "https://stream01.msolutionbrasil.com.br/hls/conectv/live.m3u8",
            fallbackStreamUrl = "https://gpa-vja.otteravision.com/gpa/vja/vja.m3u8",
            logoUrl = "https://i.imgur.com/XN6jjMR.png",
            currentProgram = "Variedades, entretenimento e programas brasileiros ao vivo",
            countryCode = "br"
        ),
        TvChannel(
            id = "ch_pt_cindie_tv",
            number = "353",
            name = "CINDIE Cine (Portugués 1080p)",
            category = ChannelCategory.MOVIES,
            country = "Portugal / Brasil",
            language = "Portugués",
            streamUrl = "https://cc-hqw8u5r1nshjc.akamaized.net/scheduler/scheduleMaster/352.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5f32d2db0af67400077f29c4.m3u8",
            currentProgram = "Filmes independentes e cinema internacional em português 1080p",
            countryCode = "pt"
        ),
        TvChannel(
            id = "ch_us_00s_movies",
            number = "210",
            name = "00s Replay Cine (EE. UU.)",
            category = ChannelCategory.MOVIES,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://jmp2.uk/plu-62ba60f059624e000781c436.m3u8",
            fallbackStreamUrl = "https://d1j2u714xk898n.cloudfront.net/scheduler/scheduleMaster/145.m3u8",
            currentProgram = "Maratón de películas y éxitos de los 2000 24/7",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_us_30a_movies",
            number = "219",
            name = "30A Movies HD (EE. UU.)",
            category = ChannelCategory.MOVIES,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://d1j2u714xk898n.cloudfront.net/scheduler/scheduleMaster/145.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-62ba60f059624e000781c436.m3u8",
            currentProgram = "Cine independiente y películas clásicas 24/7",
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
            name = "70s Rewind Cine (EE. UU.)",
            category = ChannelCategory.MOVIES,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://jmp2.uk/plu-5f4d878d3d19b30007d2e782.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-62ba60f059624e000781c436.m3u8",
            currentProgram = "Maratón de cine retro de los años 70",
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
            fallbackStreamUrl = "https://xumo-xumoent-ch828-w6val.fast.nbcuni.com/live/master.m3u8",
            currentProgram = "Cine abierto las 24 horas en HD",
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
            name = "Canal 12 Web & Noticias (Argentina)",
            category = ChannelCategory.NEWS,
            country = "Argentina / LATAM",
            language = "Español",
            streamUrl = "https://nd106.republicaservers.com:4433/hls/diegologonitv/index.m3u8",
            fallbackStreamUrl = "https://panel.host-live.com:19360/cn247tv/cn247tv.m3u8||https://stream-gtlc.telecentro.net.ar/hls/canal26hls/main.m3u8",
            currentProgram = "Noticias sudamericanas y actualidad argentina en vivo",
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
            fallbackStreamUrl = "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8||https://bein-xtra-bein.amagi.tv/playlist.m3u8||https://d3b6q2ou5kp8ke.cloudfront.net/ESPNTheOcho.m3u8",
            currentProgram = "LaLiga, Ligue 1, UEFA Champions League, Liga MX y fútbol en español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_us_bein_xtra_en",
            number = "405",
            name = "beIN SPORTS XTRA (Premier y Ligue 1)",
            category = ChannelCategory.SPORTS,
            country = "Estados Unidos / Europa",
            language = "Inglés",
            streamUrl = "https://bein-xtra-bein.amagi.tv/playlist.m3u8",
            fallbackStreamUrl = "https://dc1644a9jazgj.cloudfront.net/beIN_Sports_Xtra_Espanol.m3u8||https://jmp2.uk/plu-63a0e33a45264d000850ed7e.m3u8||https://d3b6q2ou5kp8ke.cloudfront.net/ESPNTheOcho.m3u8",
            currentProgram = "Premier League, Ligue 1, Bundesliga y fútbol europeo en directo",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_mx_fifa_latam",
            number = "406",
            name = "FIFA+ Hispanoamérica (Liga MX)",
            category = ChannelCategory.SPORTS,
            country = "México / Latinoamérica",
            language = "Español",
            streamUrl = "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8",
            fallbackStreamUrl = "https://d63fabad.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWVzX0ZJRkFQbHVzU3BhbmlzaF9ITFM/playlist.m3u8",
            currentProgram = "Liga MX, fútbol latinoamericano y documentales FIFA+ en español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_es_fifa_spain",
            number = "407",
            name = "FIFA+ España (Fútbol)",
            category = ChannelCategory.SPORTS,
            country = "España",
            language = "Español",
            streamUrl = "https://d63fabad.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWVzX0ZJRkFQbHVzU3BhbmlzaF9ITFM/playlist.m3u8",
            fallbackStreamUrl = "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8",
            currentProgram = "LaLiga, fútbol español, archivo de mundiales y partidos FIFA+",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_uk_fifa_en",
            number = "408",
            name = "FIFA+ UK (Premier y Champions)",
            category = ChannelCategory.SPORTS,
            country = "Reino Unido / Global",
            language = "Inglés",
            streamUrl = "https://95cedebd.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/Vml6aW9fRklGQVBsdXNFbmdsaXNoX0hMUw/playlist.m3u8",
            fallbackStreamUrl = "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8",
            currentProgram = "Premier League highlights, UEFA Champions League y FIFA+",
            countryCode = "uk"
        ),
        TvChannel(
            id = "ch_fr_fifa_fr",
            number = "409",
            name = "FIFA+ Francia (Ligue 1)",
            category = ChannelCategory.SPORTS,
            country = "Francia",
            language = "Francés",
            streamUrl = "https://37b4c228.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWZyX0ZJRkFQbHVzRnJlbmNoX0hMUw/playlist.m3u8",
            fallbackStreamUrl = "https://95cedebd.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/Vml6aW9fRklGQVBsdXNFbmdsaXNoX0hMUw/playlist.m3u8",
            currentProgram = "Ligue 1, fútbol francés y UEFA Champions en FIFA+",
            countryCode = "fr"
        ),
        TvChannel(
            id = "ch_de_fifa_de",
            number = "410",
            name = "FIFA+ Alemania (Bundesliga)",
            category = ChannelCategory.SPORTS,
            country = "Alemania",
            language = "Alemán",
            streamUrl = "https://4397879b.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWRlX0ZJRkFQbHVzR2VybWFuX0hMUw/playlist.m3u8",
            fallbackStreamUrl = "https://95cedebd.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/Vml6aW9fRklGQVBsdXNFbmdsaXNoX0hMUw/playlist.m3u8",
            currentProgram = "Bundesliga, fútbol alemán y UEFA Champions League en FIFA+",
            countryCode = "de"
        ),
        TvChannel(
            id = "ch_it_fifa_it",
            number = "411",
            name = "FIFA+ Italia (Serie A)",
            category = ChannelCategory.SPORTS,
            country = "Italia",
            language = "Italiano",
            streamUrl = "https://5d95f7d7.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWl0X0ZJRkFQbHVzSXRhbGlhbl9ITFM/playlist.m3u8",
            fallbackStreamUrl = "https://95cedebd.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/Vml6aW9fRklGQVBsdXNFbmdsaXNoX0hMUw/playlist.m3u8",
            currentProgram = "Serie A, calcio italiano y UEFA Champions en FIFA+",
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
            name = "CBS Sports Golazo (Champions / Serie A)",
            category = ChannelCategory.SPORTS,
            country = "EE. UU. / Europa",
            language = "Inglés",
            streamUrl = "https://jmp2.uk/plu-63a0e33a45264d000850ed7e.m3u8",
            fallbackStreamUrl = "https://dai.google.com/linear/hls/event/7f3Wv6f7QEKfQna22jHqLQ/master.m3u8||https://bein-xtra-bein.amagi.tv/playlist.m3u8||https://d3b6q2ou5kp8ke.cloudfront.net/ESPNTheOcho.m3u8",
            currentProgram = "UEFA Champions League, Europa League, Serie A y LaLiga 24/7",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_uk_dazn_women_champions",
            number = "420",
            name = "DAZN Fútbol Femenino • Champions (FAST)",
            category = ChannelCategory.SPORTS,
            country = "Reino Unido / Europa",
            language = "Inglés / Alemán",
            streamUrl = "https://jmp2.uk/plu-64afe50c5dc16600087f3227.m3u8",
            fallbackStreamUrl = "https://cffda8ff.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/U2Ftc3VuZy1nYl9GSUZBUGx1c3dvbWVuX0hMUw/playlist.m3u8",
            currentProgram = "UEFA Women's Champions League, ligas europeas y resúmenes oficiales",
            countryCode = "uk"
        ),
        TvChannel(
            id = "ch_de_redbull_tv",
            number = "415",
            name = "Red Bull TV Deportes (Bundesliga / Europa)",
            category = ChannelCategory.SPORTS,
            country = "Alemania / Europa",
            language = "Inglés / Alemán",
            streamUrl = "https://46cfeb23c7f74853bba7a256655a3119.mediatailor.us-west-2.amazonaws.com/v1/master/ba62fe743df0fe93366eba3a257d792884136c7f/LINEAR-582-WORBDACHDEFAST-WHALETVPLUS/582/whaletvplus/hls/master/playlist.m3u8",
            fallbackStreamUrl = "https://3ea22335.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWdiX1JlZEJ1bGxUVl9ITFM/playlist.m3u8||https://jmp2.uk/plu-63a0e33a45264d000850ed7e.m3u8",
            currentProgram = "Deporte europeo, fútbol alemán (Bundesliga), motor y acción en vivo",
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
            fallbackStreamUrl = "https://cffda8ff.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/U2Ftc3VuZy1nYl9GSUZBUGx1c3dvbWVuX0hMUw/playlist.m3u8",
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
            countryCode = "all"
        ),

        // IPTV Cine de Terror, Zombis, Gore y Suspenso 24/7 (Verificados HTTPS)
        TvChannel(
            id = "ch_hor_cine_terror",
            number = "601",
            name = "Cine Terror 24/7 (Español)",
            category = ChannelCategory.HORROR,
            country = "España / LATAM",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-5d8d180092e97a5e107638d3.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5dcddf1ed95e740009fef7ab.m3u8||https://jmp2.uk/plu-66b0dfa1d512590008bfa7fd.m3u8",
            currentProgram = "Maratón 24/7 de películas de terror, posesiones y sustos en español",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_hor_pluto_gore",
            number = "602",
            name = "Pluto TV Gore & Slasher (Español)",
            category = ChannelCategory.HORROR,
            country = "España",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-66b0dfa1d512590008bfa7fd.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5d8d180092e97a5e107638d3.m3u8||https://jmp2.uk/plu-65786888b228b7000843ad9a.m3u8",
            currentProgram = "Cine slasher, survival horror y terror extremo sin cortes",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_hor_pluto_zombies",
            number = "603",
            name = "Pluto TV Zombies (Español)",
            category = ChannelCategory.HORROR,
            country = "España / LATAM",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-65786888b228b7000843ad9a.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5d8d180092e97a5e107638d3.m3u8||https://jmp2.uk/plu-5dcddf1ed95e740009fef7ab.m3u8",
            currentProgram = "Infecciones zombi, apocalipsis y series de muertos vivientes",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_hor_pluto_suspenso",
            number = "604",
            name = "Pluto TV Cine Suspenso (Español)",
            category = ChannelCategory.HORROR,
            country = "LATAM / España",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-5ddc4e8bcbb9010009b4e84f.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-624af40c004f8000079b784d.m3u8||https://jmp2.uk/plu-65ce480a78df2200131c597b.m3u8",
            currentProgram = "Películas de suspenso psicológico, misterio y terror moderno",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_hor_pluto_psycho",
            number = "605",
            name = "Pluto TV Psycho & Terror",
            category = ChannelCategory.HORROR,
            country = "LATAM / Global",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-65ce480a78df2200131c597b.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5ddc4e8bcbb9010009b4e84f.m3u8||https://jmp2.uk/plu-5d8d180092e97a5e107638d3.m3u8",
            currentProgram = "Thrillers psicológicos, asesinos y películas de terror en vivo",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_hor_ultratumba",
            number = "606",
            name = "Historias de Ultratumba (Español)",
            category = ChannelCategory.HORROR,
            country = "LATAM / EE. UU.",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-5f4d3696d938c900072679fd.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5f610042272f68000867685b.m3u8||https://jmp2.uk/plu-5d8d180092e97a5e107638d3.m3u8",
            currentProgram = "Casos paranormales, fantasmas y relatos de miedo en español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_hor_cine_crimen",
            number = "607",
            name = "Pluto TV Cine Crimen (Español)",
            category = ChannelCategory.HORROR,
            country = "LATAM / España",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-624af40c004f8000079b784d.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5ddc4e8bcbb9010009b4e84f.m3u8||https://jmp2.uk/plu-655f62ff954b020008c91ec6.m3u8",
            currentProgram = "Cine negro, thriller criminal e investigaciones nocturnas",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_hor_xtrema_terror",
            number = "608",
            name = "Xtrema Terror Cine (Español)",
            category = ChannelCategory.HORROR,
            country = "LATAM",
            language = "Español",
            streamUrl = "https://stmv6.voxtvhd.com.br/cineterror/cineterror/playlist.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5dcddf1ed95e740009fef7ab.m3u8||https://jmp2.uk/plu-5d8d180092e97a5e107638d3.m3u8",
            currentProgram = "Películas completas de terror sobrenatural y culto en español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_hor_invasion_alien",
            number = "609",
            name = "Pluto TV Invasión Alien (Español)",
            category = ChannelCategory.HORROR,
            country = "España",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-654a35ce346f420008d5c36e.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5f2817d3d7573a00080f9175.m3u8||https://jmp2.uk/plu-65662f8a2c46f300088a84cc.m3u8",
            currentProgram = "Terror espacial, invasiones alienígenas y ciencia ficción oscura",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_hor_amc_thrillers",
            number = "610",
            name = "AMC Thrillers HD (EE. UU.)",
            category = ChannelCategory.HORROR,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://amc-rushbyamc-1-us.vizio.wurl.tv/playlist.m3u8",
            fallbackStreamUrl = "https://rakutenaa-zylo-screamin-rakuten-p11ej.amagi.tv/playlist/rakutenAA-zylo-screamin-rakuten/playlist.m3u8",
            currentProgram = "Thrillers de AMC, suspenso extremo y terror cinematográfico",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_hor_screamin",
            number = "611",
            name = "ScreamIN Terror HD",
            category = ChannelCategory.HORROR,
            country = "Europa / Reino Unido",
            language = "Inglés",
            streamUrl = "https://rakutenaa-zylo-screamin-rakuten-p11ej.amagi.tv/playlist/rakutenAA-zylo-screamin-rakuten/playlist.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-569546031a619b8f07ce6e25.m3u8",
            currentProgram = "Cine de terror y gritos 24 horas en alta definición",
            countryCode = "uk"
        ),
        TvChannel(
            id = "ch_hor_frightflix",
            number = "612",
            name = "FrightFlix Terror HD",
            category = ChannelCategory.HORROR,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://stream-us-east-1.getpublica.com/playlist.m3u8?network_id=2229",
            fallbackStreamUrl = "https://stream-us-east-1.getpublica.com/playlist.m3u8?network_id=2246||https://jmp2.uk/plu-569546031a619b8f07ce6e25.m3u8",
            currentProgram = "Películas independientes de miedo, slasher y horror 24/7",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_hor_pluto_horror_en",
            number = "613",
            name = "Pluto TV Horror (24/7)",
            category = ChannelCategory.HORROR,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://jmp2.uk/plu-569546031a619b8f07ce6e25.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-685041d936c9361b1921c26c.m3u8",
            currentProgram = "Canal oficial de películas de terror clásico y moderno",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_hor_haunttv",
            number = "614",
            name = "HauntTV Paranormal HD",
            category = ChannelCategory.HORROR,
            country = "Canadá / Global",
            language = "Inglés",
            streamUrl = "https://amg01446-blueantmediacan-haunttvaussam-samsungau-vcnai.amagi.tv/playlist/amg01446-blueantmediacan-haunttvaussam-samsungau/playlist.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-63934c218ef524000757b122.m3u8",
            currentProgram = "Series paranormales, casas embrujadas y fenómenos reales",
            countryCode = "ca"
        ),

        // IPTV Series 24/7 en Español & HD (Verificados HTTPS)
        TvChannel(
            id = "ch_ser_pluto_series",
            number = "620",
            name = "Pluto TV Series (Español)",
            category = ChannelCategory.SERIES,
            country = "LATAM / España",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-5dcde1317578340009b751d0.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-6479ff1c17f5e10008ad2797.m3u8||https://jmp2.uk/plu-655f636d954b020008c93299.m3u8",
            currentProgram = "Maratones continuos de series populares dobladas al español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_ser_pluto_accion",
            number = "621",
            name = "Pluto TV Series de Acción (Español)",
            category = ChannelCategory.SERIES,
            country = "LATAM / España",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-6479ff1c17f5e10008ad2797.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5dcde1317578340009b751d0.m3u8||https://jmp2.uk/plu-655f62ff954b020008c91ec6.m3u8",
            currentProgram = "Series de acción, agentes especiales y adrenalina en español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_ser_pluto_crimen",
            number = "622",
            name = "Pluto TV Series de Crimen (Español)",
            category = ChannelCategory.SERIES,
            country = "LATAM / España",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-655f62ff954b020008c91ec6.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-65cf6ab58145cb0008129ca8.m3u8||https://jmp2.uk/plu-5f1acbed25948a0007ffbe65.m3u8",
            currentProgram = "Series policiales, detectives y casos criminales 24/7",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_ser_pluto_scifi",
            number = "623",
            name = "Pluto TV Series de Sci-Fi (Español)",
            category = ChannelCategory.SERIES,
            country = "LATAM / España",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-65662f8a2c46f300088a84cc.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5f2817d3d7573a00080f9175.m3u8||https://jmp2.uk/plu-6850335b5965a2fd49f7e36d.m3u8",
            currentProgram = "Series de ciencia ficción, viajes espaciales y futuros alternos",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_ser_misterios_es",
            number = "624",
            name = "Misterios sin Resolver (Español)",
            category = ChannelCategory.SERIES,
            country = "LATAM / EE. UU.",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-5f610042272f68000867685b.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5ea71d48af1d0b0007d837f4.m3u8||https://jmp2.uk/plu-5f4d3696d938c900072679fd.m3u8",
            currentProgram = "Serie clásica de enigmas reales, crímenes y sucesos inexplicables",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_ser_pluto_drama",
            number = "625",
            name = "Pluto TV Series de Drama (Español)",
            category = ChannelCategory.SERIES,
            country = "LATAM",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-655f636d954b020008c93299.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5dd837642c6e9300098ad484.m3u8",
            currentProgram = "Series dramáticas y miniseries completas en español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_ser_pluto_retro",
            number = "626",
            name = "Pluto TV Series Retro (Español)",
            category = ChannelCategory.SERIES,
            country = "LATAM",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-5de802659167b10009e7deba.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5dcde1317578340009b751d0.m3u8",
            currentProgram = "Clásicos inolvidables de la televisión retro en español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_ser_bbc_drama_es",
            number = "627",
            name = "BBC Drama España HD",
            category = ChannelCategory.SERIES,
            country = "España / Reino Unido",
            language = "Español",
            streamUrl = "https://amg00793-amg00793c40-rakuten-es-5444.playouts.now.amagi.tv/playlist.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-655f636d954b020008c93299.m3u8",
            currentProgram = "Series británicas de época, suspense y drama de la BBC en español",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_ser_kdrama_es",
            number = "628",
            name = "Pluto TV K-Drama (Español)",
            category = ChannelCategory.SERIES,
            country = "España / Asia",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-6185a9a88b2ce30007de5128.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-6475bfec536e0c0008858e9f.m3u8",
            currentProgram = "Doramas coreanos y series asiáticas de éxito en español",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_ser_andromeda_es",
            number = "629",
            name = "Andrómeda Series Sci-Fi (España)",
            category = ChannelCategory.SERIES,
            country = "España",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-6850335b5965a2fd49f7e36d.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5ec5761aabe4690007f6e047.m3u8",
            currentProgram = "Episodios completos de la serie de ciencia ficción Andrómeda",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_ser_midsomer_es",
            number = "630",
            name = "Los Asesinatos de Midsomer (España)",
            category = ChannelCategory.SERIES,
            country = "España",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-5f1aca8310a30e00074fab92.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5f1acbed25948a0007ffbe65.m3u8",
            currentProgram = "Serie policíaca británica de misterio y suspense en español",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_ser_comisario_es",
            number = "631",
            name = "El Comisario (Series España)",
            category = ChannelCategory.SERIES,
            country = "España",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-60c343007bcabe0007242aa6.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5f1acce7f17797000718f9be.m3u8",
            currentProgram = "Capítulos completos de la icónica serie policial española",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_ser_el_chavo_tv",
            number = "632",
            name = "El Chavo TV • Chespirito (HD)",
            category = ChannelCategory.SERIES,
            country = "México / LATAM",
            language = "Español",
            streamUrl = "https://183.giatvcdn.com/giatvplayout7/giatv-211465/playlist.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-655f626d57fe4a00085c7c3e.m3u8||https://jmp2.uk/plu-5de802659167b10009e7deba.m3u8||https://origin.dpsgo.com/ssai/event/cKWySXKgSK-SzlJmESkOWw/master.m3u8",
            currentProgram = "El universo clásico de Chespirito y comedia familiar 24/7 en HD",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_ser_pluto_comedia_series",
            number = "633",
            name = "Pluto TV Series de Comedia (Español)",
            category = ChannelCategory.SERIES,
            country = "LATAM / México",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-655f626d57fe4a00085c7c3e.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5cf96dad1652631e36d43320.m3u8||https://jmp2.uk/plu-5e8397936791b30007ebb5a7.m3u8||https://origin.dpsgo.com/ssai/event/cKWySXKgSK-SzlJmESkOWw/master.m3u8",
            currentProgram = "Sitcoms, comedias de situación y maratones de risa 24/7 en español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_ser_south_park_es",
            number = "634",
            name = "Comedy Central South Park (LatAm)",
            category = ChannelCategory.SERIES,
            country = "LATAM / EE. UU.",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-609ae66b359b270007869ff1.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5ffcc21a432945000762d06b.m3u8||https://jmp2.uk/plu-5cf96dad1652631e36d43320.m3u8||https://jmp2.uk/plu-655f626d57fe4a00085c7c3e.m3u8",
            currentProgram = "Animación irreverente y episodios completos de South Park en español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_ser_comedy_central_es",
            number = "635",
            name = "Comedy Central en Español (24/7)",
            category = ChannelCategory.SERIES,
            country = "EE. UU. / LATAM",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-5cf96dad1652631e36d43320.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5f357e91b18f0b00073583d2.m3u8||https://jmp2.uk/plu-655f626d57fe4a00085c7c3e.m3u8||https://jmp2.uk/plu-5e8397936791b30007ebb5a7.m3u8",
            currentProgram = "Comedias de culto, stand-up y series humorísticas sin cortes",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_ser_pluto_humor",
            number = "636",
            name = "Pluto TV Humor (LatAm)",
            category = ChannelCategory.SERIES,
            country = "LATAM",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-5e8397936791b30007ebb5a7.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-655f626d57fe4a00085c7c3e.m3u8||https://origin.dpsgo.com/ssai/event/cKWySXKgSK-SzlJmESkOWw/master.m3u8",
            currentProgram = "Sketches clásicos, parodias y humor televisivo en vivo 24/7",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_ser_13_humor",
            number = "637",
            name = "13 Humor HD (Comedia LATAM)",
            category = ChannelCategory.SERIES,
            country = "Chile / LATAM",
            language = "Español",
            streamUrl = "https://origin.dpsgo.com/ssai/event/cKWySXKgSK-SzlJmESkOWw/master.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5e8397936791b30007ebb5a7.m3u8||https://jmp2.uk/plu-655f626d57fe4a00085c7c3e.m3u8",
            currentProgram = "Comedia latina continua, monólogos y clásicos en 1080p",
            countryCode = "cl"
        ),
        TvChannel(
            id = "ch_ser_bob_esponja_es",
            number = "638",
            name = "Bob Esponja Pantalones Cuadrados (LatAm)",
            category = ChannelCategory.SERIES,
            country = "LATAM",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-6254598f5083f800076d8563.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-6759ee82bd523200083b4f0f.m3u8||https://jmp2.uk/plu-609ae66b359b270007869ff1.m3u8",
            currentProgram = "Maratón animado 24/7 de Bob Esponja en español latino",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_ser_avatar_es",
            number = "639",
            name = "Avatar: La Leyenda de Aang (LatAm)",
            category = ChannelCategory.SERIES,
            country = "LATAM",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-6759ee82bd523200083b4f0f.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-6254598f5083f800076d8563.m3u8||https://jmp2.uk/plu-5dcde1317578340009b751d0.m3u8",
            currentProgram = "Episodios completos de Avatar: La Leyenda de Aang en español",
            countryCode = "mx"
        ),

        // IPTV Cine HD en Español 24/7
        TvChannel(
            id = "ch_mov_runtime_es",
            number = "219",
            name = "Runtime Español Cine HD",
            category = ChannelCategory.MOVIES,
            country = "España / LATAM",
            language = "Español",
            streamUrl = "https://run-rt-uh-roku.otteravision.com/run/rt_uh/rt_uh.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5dcde437229eff00091b6c30.m3u8",
            currentProgram = "Películas gratis en español: thriller, terror, drama y acción HD",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_mov_pluto_estelar",
            number = "220",
            name = "Pluto TV Cine Estelar (Español)",
            category = ChannelCategory.MOVIES,
            country = "LATAM / España",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-5dcde437229eff00091b6c30.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5dcb62e63d4d8f0009f36881.m3u8",
            currentProgram = "Grandes títulos de cine comercial y taquilla en español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_mov_pluto_accion",
            number = "221",
            name = "Pluto TV Cine Acción (Español)",
            category = ChannelCategory.MOVIES,
            country = "LATAM / España",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-5dcb62e63d4d8f0009f36881.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5e972a21ad709d00074195ba.m3u8",
            currentProgram = "Películas de acción, combate y persecuciones 24/7 en español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_mov_sensacine_es",
            number = "222",
            name = "SensaCine TV x Pluto (Español)",
            category = ChannelCategory.MOVIES,
            country = "España",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-676e7b4a4bd636000819c6a7.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5defde6d6c07b50009cf0757.m3u8",
            currentProgram = "Selección editorial de películas y cine internacional en español",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_mov_nuestro_cine",
            number = "223",
            name = "Pluto TV Nuestro Cine (Español)",
            category = ChannelCategory.MOVIES,
            country = "México / LATAM",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-5defde6d6c07b50009cf0757.m3u8",
            fallbackStreamUrl = "https://run-rt-uh-roku.otteravision.com/run/rt_uh/rt_uh.m3u8",
            currentProgram = "Cine latinoamericano y mexicano en transmisión abierta",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_mov_paramount_es",
            number = "224",
            name = "Paramount Network / Squirrel Cine",
            category = ChannelCategory.MOVIES,
            country = "España / Global",
            language = "Español / VO",
            streamUrl = "https://jmp2.uk/plu-68d566603d3a9580eb461251.m3u8",
            fallbackStreamUrl = "https://squirrel.cdn.plenitas.pro/squirreldos/hls/master.m3u8",
            currentProgram = "Cine de estudio, suspenso y series de televisión 24/7",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_mov_pluto_scifi_latam",
            number = "225",
            name = "Pluto TV Sci-Fi (LatAm)",
            category = ChannelCategory.MOVIES,
            country = "LATAM",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-5f2817d3d7573a00080f9175.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-65662f8a2c46f300088a84cc.m3u8||https://jmp2.uk/plu-60c34592c911890007f29a73.m3u8",
            currentProgram = "Cine de ciencia ficción, viajes espaciales y futuros distópicos 24/7",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_mov_pluto_scifi_us",
            number = "226",
            name = "Pluto TV Sci-Fi HD (EE. UU.)",
            category = ChannelCategory.MOVIES,
            country = "Estados Unidos",
            language = "Inglés",
            streamUrl = "https://jmp2.uk/plu-5b4fc274694c027be6ed3eea.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5f2817d3d7573a00080f9175.m3u8||https://jmp2.uk/plu-60c34592c911890007f29a73.m3u8",
            currentProgram = "Películas y series de ciencia ficción espacial en HD continuo",
            countryCode = "us"
        ),
        TvChannel(
            id = "ch_mov_estrellas_accion",
            number = "227",
            name = "Pluto TV Estrellas de Acción (Español)",
            category = ChannelCategory.MOVIES,
            country = "LATAM / EE. UU.",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-5e972a21ad709d00074195ba.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5dcb62e63d4d8f0009f36881.m3u8||https://jmp2.uk/plu-61b793ccf571b80007b7a610.m3u8",
            currentProgram = "Cine de acción explosiva, artes marciales y héroes en español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_mov_xtrema_accion",
            number = "228",
            name = "Xtrema Acción Cine (Español)",
            category = ChannelCategory.MOVIES,
            country = "LATAM",
            language = "Español",
            streamUrl = "https://stmv6.voxtvhd.com.br/cineaccion/cineaccion/playlist.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5dcb62e63d4d8f0009f36881.m3u8||https://jmp2.uk/plu-5e972a21ad709d00074195ba.m3u8",
            currentProgram = "Películas de acción continua, adrenalina y combates en español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_mov_cine_scifi_pluto",
            number = "229",
            name = "Cine Sci-Fi by Pluto TV",
            category = ChannelCategory.MOVIES,
            country = "Europa / Global",
            language = "Español / VO",
            streamUrl = "https://jmp2.uk/plu-60c34592c911890007f29a73.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5f2817d3d7573a00080f9175.m3u8||https://jmp2.uk/plu-65662f8a2c46f300088a84cc.m3u8",
            currentProgram = "Largometrajes de ciencia ficción espacial, extraterrestres y aventura",
            countryCode = "es"
        ),
        TvChannel(
            id = "ch_mov_adrenalina_pura",
            number = "230",
            name = "Adrenalina Pura TV (Español)",
            category = ChannelCategory.MOVIES,
            country = "LATAM / EE. UU.",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-61b793ccf571b80007b7a610.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-5d8d164d92e97a5e107638d2.m3u8||https://jmp2.uk/plu-5dcb62e63d4d8f0009f36881.m3u8",
            currentProgram = "Cine de acción intensa, suspenso y adrenalina 24/7 en español",
            countryCode = "mx"
        ),
        TvChannel(
            id = "ch_mov_cine_adrenalina",
            number = "231",
            name = "Cine Adrenalina (Español)",
            category = ChannelCategory.MOVIES,
            country = "LATAM / EE. UU.",
            language = "Español",
            streamUrl = "https://jmp2.uk/plu-5d8d164d92e97a5e107638d2.m3u8",
            fallbackStreamUrl = "https://jmp2.uk/plu-61b793ccf571b80007b7a610.m3u8||https://jmp2.uk/plu-5e972a21ad709d00074195ba.m3u8",
            currentProgram = "Maratón de acción, persecuciones y cine de alto impacto en español",
            countryCode = "mx"
        )
    )

    val extraCountrySeriesAndMovies: List<TvSeries> = listOf(
        TvSeries(
            id = "mov_mexico_historia",
            title = "México: Historia y Frontera",
            genre = SeriesGenre.DOCUMENTARY,
            year = 1975,
            ratingLabel = "4.8 • México",
            creator = "Archivo Histórico • México",
            synopsis = "Crónicas cinematográficas de la frontera norte, historia regional y tradiciones mexicanas en acceso abierto.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("BillytheKidinTexas"),
            bannerUrl = archiveImg("TheCiscoKidpublicdomain"),
            countryCode = "mx",
            episodes = listOf(
                Episode(
                    id = "ep_mxo_1",
                    seriesId = "mov_mexico_historia",
                    season = 1,
                    episodeNumber = 1,
                    title = "Crónicas de la Frontera Norte",
                    description = "Relato histórico ambientado en territorios fronterizos y tradiciones del norte mexicano.",
                    durationLabel = "55 min",
                    durationSeconds = 3300L,
                    streamUrl = "https://archive.org/download/BillytheKidinTexas/BillytheKidinTexas_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/TheCiscoKidpublicdomain/The_Cisco_Kid_s01e01.mp4"
                )
            )
        ),
        TvSeries(
            id = "ser_espana_sub_terror",
            title = "Terror en Español y Subtitulado (España)",
            genre = SeriesGenre.HORROR,
            year = 2016,
            ratingLabel = "4.9 • Español",
            creator = "Ciclo Español • 2 Películas",
            synopsis = "Programa doble en español con La Casa del Mal (2016) y Pánico en el Expreso subtitulada al español.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("LACASADELMAL2016"),
            bannerUrl = archiveImg("HorrorExpresswithSpanishSubtitles"),
            countryCode = "es",
            episodes = listOf(
                Episode(
                    id = "ep_est_1",
                    seriesId = "ser_espana_sub_terror",
                    season = 1,
                    episodeNumber = 1,
                    title = "La Casa del Mal (Audio Español, 2016)",
                    description = "Terror contemporáneo de vampiros producido en español bajo licencia abierta.",
                    durationLabel = "11 min",
                    durationSeconds = 633L,
                    streamUrl = "https://archive.org/download/LACASADELMAL2016/LA%20CASA%20DEL%20MAL%20%282016%29.mp4",
                    fallbackStreamUrl = "https://archive.org/download/HorrorExpresswithSpanishSubtitles/horror_express_subs.mp4"
                ),
                Episode(
                    id = "ep_est_2",
                    seriesId = "ser_espana_sub_terror",
                    season = 1,
                    episodeNumber = 2,
                    title = "Pánico en el Expreso (Sub. Español)",
                    description = "Suspenso y terror en un tren nocturno con subtítulos completos en español.",
                    durationLabel = "1h 27m",
                    durationSeconds = 5224L,
                    streamUrl = "https://archive.org/download/HorrorExpresswithSpanishSubtitles/horror_express_subs.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_720p.mp4"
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
                    durationLabel = "1h 16m",
                    durationSeconds = 4567L,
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
            id = "mov_sprite_fright_2021",
            title = "Sprite Fright: Terror en el Bosque (2021)",
            genre = SeriesGenre.HORROR,
            year = 2021,
            ratingLabel = "4.9 • 2021 CC",
            creator = "Blender Studio • Terror/Comedia",
            synopsis = "Un grupo de jóvenes excursionistas descubre criaturas salvajes ocultas en un bosque británico aparentemente tranquilo.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("sprite-fright"),
            bannerUrl = archiveImg("sprite-fright"),
            archiveIdentifier = "sprite-fright",
            countryCode = "uk",
            episodes = listOf(
                Episode(
                    id = "ep_sf_2021_1",
                    seriesId = "mov_sprite_fright_2021",
                    season = 1,
                    episodeNumber = 1,
                    title = "Sprite Fright (2021) HD",
                    description = "Película abierta de terror y comedia de Blender Studio (CC BY 4.0).",
                    durationLabel = "10 min",
                    durationSeconds = 630L,
                    streamUrl = "https://archive.org/download/sprite-fright/Sprite%20Fright%20-%20Open%20Movie%20by%20Blender%20Studio-804p.mp4",
                    fallbackStreamUrl = "https://archive.org/download/sprite-fright-2021/Sprite%20Fright%20%282021%29.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_prision_conciencia",
            title = "Prisión de la Conciencia (Español, 2010)",
            genre = SeriesGenre.THRILLER,
            year = 2010,
            ratingLabel = "4.8 • Español",
            creator = "Cine Independiente • Español",
            synopsis = "Suspenso psicológico en español sobre los límites entre la culpa, el encierro mental y la realidad.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("PrisionDeLaConciencia"),
            bannerUrl = archiveImg("PrisionDeLaConciencia"),
            archiveIdentifier = "PrisionDeLaConciencia",
            countryCode = "es",
            episodes = listOf(
                Episode(
                    id = "ep_pdc_1",
                    seriesId = "mov_prision_conciencia",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (Español)",
                    description = "Suspenso psicológico contemporáneo en idioma español (CC BY-NC).",
                    durationLabel = "15 min",
                    durationSeconds = 871L,
                    streamUrl = "https://archive.org/download/PrisionDeLaConciencia/PrisinDeLaConcienciadirEstebanCorzo_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/LACASADELMAL2016/LA%20CASA%20DEL%20MAL%20%282016%29.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_zombilleros_2011",
            title = "Zombilleros: Noche Mutante (Español, 2011)",
            genre = SeriesGenre.HORROR,
            year = 2011,
            ratingLabel = "4.7 • Zombis ES",
            creator = "Terror Español • Zombis",
            synopsis = "Acción y terror zombi en español cuando un brote mutante invade un vecindario entero durante la noche.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_cyber,
            posterUrl = archiveImg("zombilleros-directors-cut"),
            bannerUrl = archiveImg("zombilleros-directors-cut"),
            archiveIdentifier = "zombilleros-directors-cut",
            countryCode = "es",
            episodes = listOf(
                Episode(
                    id = "ep_zmb_1",
                    seriesId = "mov_zombilleros_2011",
                    season = 1,
                    episodeNumber = 1,
                    title = "Edición Remasterizada (Español)",
                    description = "Mediometraje de terror zombi en español bajo licencia abierta.",
                    durationLabel = "30 min",
                    durationSeconds = 1773L,
                    streamUrl = "https://archive.org/download/zombilleros-directors-cut/zombilleros%20remasterultimoBIEN.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_720p.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_tas2_full",
            title = "The Truth About Shadows 2 (2017)",
            genre = SeriesGenre.HORROR,
            year = 2017,
            ratingLabel = "4.7 • 2017 Full HD",
            creator = "Cine Independiente • 2h 16m",
            synopsis = "Largometraje de terror y misterio sobrenatural donde antiguas sombras regresan para atormentar a un grupo de sobrevivientes.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("TAS2FULLHD"),
            bannerUrl = archiveImg("TAS2FULLHD"),
            archiveIdentifier = "TAS2FULLHD",
            countryCode = "us",
            episodes = listOf(
                Episode(
                    id = "ep_tas2_1",
                    seriesId = "mov_tas2_full",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa Full HD (2017)",
                    description = "Largometraje de terror moderno bajo licencia Creative Commons.",
                    durationLabel = "2h 16m",
                    durationSeconds = 8200L,
                    streamUrl = "https://archive.org/download/TAS2FULLHD/TAS%202%20FULL%20HD.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_720p.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_blood_roulette_2011",
            title = "Blood Roulette (2011)",
            genre = SeriesGenre.HORROR,
            year = 2011,
            ratingLabel = "4.7 • Suspenso",
            creator = "Terror Indie • 2011",
            synopsis = "Un juego mortal a puerta cerrada desata paranoia y terror entre sus participantes.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("bloodroulette"),
            bannerUrl = archiveImg("bloodroulette"),
            archiveIdentifier = "bloodroulette",
            countryCode = "us",
            episodes = listOf(
                Episode(
                    id = "ep_blr_1",
                    seriesId = "mov_blood_roulette_2011",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Corta Completa (2011)",
                    description = "Thriller de terror independiente (CC BY-NC).",
                    durationLabel = "13 min",
                    durationSeconds = 770L,
                    streamUrl = "https://archive.org/download/bloodroulette/Blood%20Roulette.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Stairway_Horror/Stairway_Horror.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_zombie_party_2004",
            title = "Zombie Party (2004)",
            genre = SeriesGenre.HORROR,
            year = 2004,
            ratingLabel = "4.6 • Zombis",
            creator = "Terror Zombi • 2004",
            synopsis = "Una fiesta nocturna se transforma en pesadilla cuando invitados infectados siembran el pánico.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("guyjordanszombieparty"),
            bannerUrl = archiveImg("guyjordanszombieparty"),
            archiveIdentifier = "guyjordanszombieparty",
            countryCode = "us",
            episodes = listOf(
                Episode(
                    id = "ep_zbp_1",
                    seriesId = "mov_zombie_party_2004",
                    season = 1,
                    episodeNumber = 1,
                    title = "Zombie Party (2004)",
                    description = "Terror zombi de acceso libre en Archive.org.",
                    durationLabel = "8 min",
                    durationSeconds = 485L,
                    streamUrl = "https://archive.org/download/guyjordanszombieparty/Zombie_Party_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/What_To_Do_In_A_Zombie_Attack/What_To_Do_In_A_Zombie_Attack_Original_512kb.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_stairway_horror_2013",
            title = "Stairway Horror (2013)",
            genre = SeriesGenre.HORROR,
            year = 2013,
            ratingLabel = "4.7 • Terror 2013",
            creator = "Terror CC • 2013",
            synopsis = "Un descenso solitario por unas escaleras oscuras revela una presencia aterradora en cada piso.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("Stairway_Horror"),
            bannerUrl = archiveImg("Stairway_Horror"),
            archiveIdentifier = "Stairway_Horror",
            countryCode = "us",
            episodes = listOf(
                Episode(
                    id = "ep_sth_1",
                    seriesId = "mov_stairway_horror_2013",
                    season = 1,
                    episodeNumber = 1,
                    title = "Stairway Horror (CC BY 3.0)",
                    description = "Corto de terror contemporáneo (CC BY 3.0).",
                    durationLabel = "3 min",
                    durationSeconds = 180L,
                    streamUrl = "https://archive.org/download/Stairway_Horror/Stairway_Horror.mp4",
                    fallbackStreamUrl = "https://archive.org/download/bloodroulette/Blood%20Roulette.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_homestead_2022",
            title = "Homestead (2022)",
            genre = SeriesGenre.THRILLER,
            year = 2022,
            ratingLabel = "4.8 • 2022 CC",
            creator = "Cine Indie • 2022",
            synopsis = "Un extraño visitante irrumpe en una finca aislada y desata una tensa confrontación de suspenso.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("homestead_202402"),
            bannerUrl = archiveImg("homestead_202402"),
            archiveIdentifier = "homestead_202402",
            countryCode = "us",
            episodes = listOf(
                Episode(
                    id = "ep_hms_1",
                    seriesId = "mov_homestead_2022",
                    season = 1,
                    episodeNumber = 1,
                    title = "Homestead (2022)",
                    description = "Suspenso contemporáneo bajo licencia Creative Commons.",
                    durationLabel = "6 min",
                    durationSeconds = 371L,
                    streamUrl = "https://archive.org/download/homestead_202402/HOMESTEAD.mp4",
                    fallbackStreamUrl = "https://archive.org/download/bloodroulette/Blood%20Roulette.mp4"
                )
            )
        ),
        TvSeries(
            id = "mov_sauvegarde_2023",
            title = "Sauvegarde: Respaldo Mortal (2023)",
            genre = SeriesGenre.SCI_FI,
            year = 2023,
            ratingLabel = "4.8 • 2023",
            creator = "Cine Francés • 2023",
            synopsis = "En un futuro cercano, la copia digital de la mente humana oculta un oscuro secreto de identidad.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("sauvegarde_202311"),
            bannerUrl = archiveImg("sauvegarde_202311"),
            archiveIdentifier = "sauvegarde_202311",
            countryCode = "fr",
            episodes = listOf(
                Episode(
                    id = "ep_svg_1",
                    seriesId = "mov_sauvegarde_2023",
                    season = 1,
                    episodeNumber = 1,
                    title = "Sauvegarde (2023)",
                    description = "Thriller futurista francés de acceso abierto.",
                    durationLabel = "10 min",
                    durationSeconds = 594L,
                    streamUrl = "https://archive.org/download/sauvegarde_202311/Sauvegarde.mp4",
                    fallbackStreamUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
                )
            )
        ),
        TvSeries(
            id = "mov_deckname_jenny_de",
            title = "Deckname Jenny: Código Oculto (Alemania, 2018)",
            genre = SeriesGenre.THRILLER,
            year = 2018,
            ratingLabel = "4.8 • 1080p DE",
            creator = "Cine Alemán • 1h 48m",
            synopsis = "Thriller de espionaje y misterio producido en Alemania sobre identidades secretas y conspiraciones modernas.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("code-name-jenny"),
            bannerUrl = archiveImg("code-name-jenny"),
            archiveIdentifier = "code-name-jenny",
            countryCode = "de",
            episodes = listOf(
                Episode(
                    id = "ep_dnj_1",
                    seriesId = "mov_deckname_jenny_de",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa 1080p (Alemania, 2018)",
                    description = "Largometraje alemán moderno bajo licencia Creative Commons (CC BY-NC-ND 4.0).",
                    durationLabel = "1h 48m",
                    durationSeconds = 6493L,
                    streamUrl = "https://archive.org/download/code-name-jenny/Deckname_Jenny_1080p_6MBit_F3.mp4",
                    fallbackStreamUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
                )
            )
        ),
        TvSeries(
            id = "mov_cosmos_laundromat_2015",
            title = "Cosmos Laundromat: Primer Ciclo (2015)",
            genre = SeriesGenre.ANIMATION,
            year = 2015,
            ratingLabel = "4.9 • 1080p CC",
            creator = "Blender Institute • 1080p",
            synopsis = "En una isla desierta, una oveja solitaria recibe la oferta inesperada de vivir miles de vidas distintas.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_series_cyber,
            posterUrl = archiveImg("CosmosLaundromatFirstCycle"),
            bannerUrl = archiveImg("CosmosLaundromatFirstCycle"),
            archiveIdentifier = "CosmosLaundromatFirstCycle",
            countryCode = "us",
            episodes = listOf(
                Episode(
                    id = "ep_cl_2015_1",
                    seriesId = "mov_cosmos_laundromat_2015",
                    season = 1,
                    episodeNumber = 1,
                    title = "Primer Ciclo (1080p)",
                    description = "Cortometraje animado de Blender Institute (CC BY 4.0).",
                    durationLabel = "12 min",
                    durationSeconds = 731L,
                    streamUrl = "https://archive.org/download/CosmosLaundromatFirstCycle/Cosmos%20Laundromat%20-%20First%20Cycle%20%281080p%29.mp4",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                )
            )
        ),
        TvSeries(
            id = "ser_terror_moderno_vol2",
            title = "Antología: Terror Moderno Vol. 2 (2004–2023)",
            genre = SeriesGenre.HORROR,
            year = 2021,
            ratingLabel = "4.8 • 12 Títulos",
            creator = "Terror Independiente CC • 12 Episodios",
            synopsis = "Doce relatos modernos de terror, zombis, maldiciones y suspenso producidos entre 2004 y 2023 bajo licencia abierta.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_cyber,
            posterUrl = archiveImg("sprite-fright"),
            bannerUrl = archiveImg("bloodroulette"),
            countryCode = "us",
            episodes = listOf(
                Triple("https://archive.org/download/sprite-fright/Sprite%20Fright%20-%20Open%20Movie%20by%20Blender%20Studio-804p.mp4", "El Bosque Maldito (Sprite Fright, 2021)", "10 min"),
                Triple("https://archive.org/download/How_to_Survive_a_Zombie_Epidemic/How_to_Survive_a_Zombie_Epidemic_512kb.mp4", "Guía de Supervivencia Zombi (2004)", "6 min"),
                Triple("https://archive.org/download/The_Leg_B_Horror/The_Leg_B_Horror_512kb.mp4", "La Extremidad Maldita (2004)", "11 min"),
                Triple("https://archive.org/download/PiecesOfFly/PiecesOfFly_512kb.mp4", "Fragmentos en la Sombra (2006)", "14 min"),
                Triple("https://archive.org/download/Horror_Ball/HorrorBall_512kb.mp4", "Baile de Pesadilla (2006)", "4 min"),
                Triple("https://archive.org/download/PA16367/PA_1_6367.mp4", "El Fantasma de Del Río (2013)", "3 min"),
                Triple("https://archive.org/download/PA17210/PA_1_7210.mp4", "Pastel de Cumpleaños (2014)", "4 min"),
                Triple("https://archive.org/download/rebelles_sam/Sam.mp4", "Sam: Presencia Nocturna (2015)", "3 min"),
                Triple("https://archive.org/download/FearItself/AARONS_DVD1_512kb.mp4", "El Miedo Mismo (2004)", "7 min"),
                Triple("https://archive.org/download/Stairway_Horror/Stairway_Horror.mp4", "Escaleras al Abismo (2013)", "3 min"),
                Triple("https://archive.org/download/bloodroulette/Blood%20Roulette.mp4", "Ruleta Sangrienta (2011)", "13 min"),
                Triple("https://archive.org/download/guyjordanszombieparty/Zombie_Party_512kb.mp4", "Fiesta Zombi (2004)", "8 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_tmv2_${idx + 1}",
                    seriesId = "ser_terror_moderno_vol2",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Terror moderno independiente bajo licencia Creative Commons / dominio público.",
                    durationLabel = dur,
                    durationSeconds = 480L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_720p.mp4"
                )
            }
        ),
        TvSeries(
            id = "ser_blender_studio_3d",
            title = "Blender Studio: Colección 3D HD",
            genre = SeriesGenre.ANIMATION,
            year = 2021,
            ratingLabel = "4.9 • 1080p",
            creator = "Blender Foundation • 6 Episodios",
            synopsis = "Cortometrajes modernos de animación 3D, comedia, espionaje y acción en Full HD bajo licencia Creative Commons.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("agent327operationbarbershop"),
            bannerUrl = archiveImg("CaminandesLlamigos"),
            countryCode = "us",
            episodes = listOf(
                Triple("https://archive.org/download/Caminandes1LlamaDrama/01_llama_drama_1080p.mp4", "Caminandes 1: Llama Drama (2013)", "2 min"),
                Triple("https://archive.org/download/Caminandes2GranDillama/02_gran_dillama_1080p.mp4", "Caminandes 2: Gran Dillama (2013)", "3 min"),
                Triple("https://archive.org/download/CaminandesLlamigos/Caminandes_%20Llamigos-1080p.mp4", "Caminandes 3: Llamigos (2016)", "3 min"),
                Triple("https://archive.org/download/agent327operationbarbershop/agent327-1080.mp4", "Agente 327: Operación Barbería (2017)", "4 min"),
                Triple("https://archive.org/download/CosmosLaundromatFirstCycle/Cosmos%20Laundromat%20-%20First%20Cycle%20%281080p%29.mp4", "Cosmos Laundromat: Primer Ciclo (2015)", "12 min"),
                Triple("https://archive.org/download/sprite-fright/Sprite%20Fright%20-%20Open%20Movie%20by%20Blender%20Studio-804p.mp4", "Sprite Fright: Bosque Oscuro (2021)", "10 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_bld_${idx + 1}",
                    seriesId = "ser_blender_studio_3d",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Animación moderna Full HD de Blender Studio (Creative Commons).",
                    durationLabel = dur,
                    durationSeconds = 360L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                )
            }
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
            "guatemala" in text || "guate" in text || "aurora media" in text ||
                "chapin" in text || "chapín" in text || "antigua sports" in text -> "gt"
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
            "ee. uu." in text || "estados unidos" in text || "united states" in text ||
                "nasa" in text || "cbs sports" in text || "acc digital" in text ||
                "the ocho" in text || "espn8" in text -> "us"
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
            else -> "all"
        }
    }

    fun inferSeriesCountryCode(series: TvSeries): String {
        if (series.countryCode != "all" && series.countryCode.isNotBlank()) return series.countryCode
        val text = "${series.id} ${series.title} ${series.creator}".lowercase()
        return when {
            "dementia_13" in text || "sub. español" in text || "español" in text || "star_wreck" in text -> "es"
            "monstroid" in text -> "co"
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
