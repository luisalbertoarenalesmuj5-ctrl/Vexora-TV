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
    const val PUBLIC_SPAIN_M3U_URL = "https://iptv-org.github.io/iptv/countries/es.m3u"
    const val TDT_CHANNELS_SPAIN_M3U8_URL = "https://www.tdtchannels.com/lists/tv.m3u8"
    const val FREE_TV_SPAIN_M3U_URL = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_spain.m3u8"
    const val FREE_TV_UK_M3U_URL = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_uk.m3u8"
    const val FREE_TV_GERMANY_M3U_URL = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_germany.m3u8"
    const val FREE_TV_ITALY_M3U_URL = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_italy.m3u8"
    const val FREE_TV_FRANCE_M3U_URL = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_france.m3u8"
    const val PUBLIC_GUATEMALA_M3U_URL = "https://iptv-org.github.io/iptv/countries/gt.m3u"
    const val PUBLIC_USA_M3U_URL = "https://iptv-org.github.io/iptv/countries/us.m3u"
    const val PUBLIC_EL_SALVADOR_M3U_URL = "https://iptv-org.github.io/iptv/countries/sv.m3u"
    const val PUBLIC_HONDURAS_M3U_URL = "https://iptv-org.github.io/iptv/countries/hn.m3u"
    const val PUBLIC_COSTA_RICA_M3U_URL = "https://iptv-org.github.io/iptv/countries/cr.m3u"
    const val PUBLIC_PANAMA_M3U_URL = "https://iptv-org.github.io/iptv/countries/pa.m3u"
    const val IPTV_ORG_INDEX_M3U_URL = "https://iptv-org.github.io/iptv/index.m3u"
    const val FREE_TV_IPTV_M3U_URL = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlist.m3u8"
    const val FREE_TV_USA_M3U_URL = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_usa.m3u8"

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
            name = "Espacio & Ciencia TV",
            category = ChannelCategory.DOCUMENTARY,
            country = "EE. UU. / Global",
            language = "Inglés / Multilingüe",
            streamUrl = "https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8",
            fallbackStreamUrl = "https://cph-p2p-msl.akamaized.net/hls/live/2000341/test/master.m3u8",
            currentProgram = "Misiones orbitales, astronomía y Tierra en directo"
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
        CatalogMoreSeries.moreSeries
    ).map { ser ->
        ser.copy(countryCode = CatalogCountryExtensions.inferSeriesCountryCode(ser))
    }
}
