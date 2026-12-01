package com.example.data

import com.example.R
import com.example.model.ChannelCategory
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvChannel
import com.example.model.TvSeries

object CatalogDataSource {

    const val PUBLIC_SPANISH_M3U_URL = "https://iptv-org.github.io/iptv/languages/spa.m3u"

    val curatedChannels: List<TvChannel> = listOf(
        TvChannel(
            id = "ch_dw_es",
            number = "101",
            name = "DW Español",
            category = ChannelCategory.NEWS,
            country = "Alemania / Internacional",
            language = "Español",
            streamUrl = "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
            fallbackStreamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            currentProgram = "Noticias globales, ciencia y reportajes en español"
        ),
        TvChannel(
            id = "ch_france24_es",
            number = "102",
            name = "France 24 Español",
            category = ChannelCategory.NEWS,
            country = "Francia / Internacional",
            language = "Español",
            streamUrl = "https://amg00106-france24-france24-samsunguk-11748.amagi.tv/playlist.m3u8",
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
            fallbackStreamUrl = "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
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
            name = "Vexora Cine Sci-Fi",
            category = ChannelCategory.MOVIES,
            country = "Global",
            language = "Español / VO",
            streamUrl = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8",
            fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            currentProgram = "Maratón de cortometrajes y cine abierto en HD"
        ),
        TvChannel(
            id = "ch_vexora_anim",
            number = "202",
            name = "Vexora Animación 24/7",
            category = ChannelCategory.ENTERTAINMENT,
            country = "Global",
            language = "Español / VO",
            streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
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
            fallbackStreamUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
            currentProgram = "Misiones orbitales, astronomía y Tierra en directo"
        ),
        TvChannel(
            id = "ch_redbull",
            number = "401",
            name = "Red Bull TV",
            category = ChannelCategory.SPORTS,
            country = "Austria / Global",
            language = "Multilingüe",
            streamUrl = "https://rbmn-live.akamaized.net/hls/live/590964/BoRB-At/master.m3u8",
            fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4",
            currentProgram = "Deportes extremos, automovilismo y aventuras"
        ),
        TvChannel(
            id = "ch_deluxe_music",
            number = "501",
            name = "Vexora Música & Clips",
            category = ChannelCategory.MUSIC,
            country = "Global",
            language = "Internacional",
            streamUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
            fallbackStreamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            currentProgram = "Sesiones visuales y transmisiones musicales HD"
        )
    )

    val curatedSeries: List<TvSeries> = listOf(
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
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                    fallbackStreamUrl = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8"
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
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                    fallbackStreamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
                ),
                Episode(
                    id = "ep_ho_3",
                    seriesId = "ser_horizonte_orbital",
                    season = 1,
                    episodeNumber = 3,
                    title = "Frecuencia Cero",
                    description = "La primera prueba de transmisión interestelar abre una ventana inesperada en la atmósfera.",
                    durationLabel = "1 min",
                    durationSeconds = 15L,
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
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
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                    fallbackStreamUrl = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8"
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
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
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
                    fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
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
                    description = "Recorrido por caminos costeros, acantilados y terrenos salvajes en plena naturaleza.",
                    durationLabel = "8 min",
                    durationSeconds = 480L,
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4",
                    fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
                ),
                Episode(
                    id = "ep_ps_2",
                    seriesId = "ser_planeta_salvaje",
                    season = 1,
                    episodeNumber = 2,
                    title = "Horizontes Abiertos",
                    description = "Escapadas hacia paisajes vírgenes y cumbres iluminadas por la aurora.",
                    durationLabel = "1 min",
                    durationSeconds = 60L,
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                    fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4"
                ),
                Episode(
                    id = "ep_ps_3",
                    seriesId = "ser_planeta_salvaje",
                    season = 1,
                    episodeNumber = 3,
                    title = "Travesía Norte",
                    description = "Velocidad y resistencia a través de carreteras de montaña y valles abiertos.",
                    durationLabel = "2 min",
                    durationSeconds = 120L,
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4",
                    fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoy.mp4"
                )
            )
        ),
        TvSeries(
            id = "ser_teatro_medianoche",
            title = "Teatro de Medianoche",
            genre = SeriesGenre.MYSTERY,
            year = 2024,
            ratingLabel = "4.7 • HD",
            creator = "Archivo Noir • Clásicos",
            synopsis = "Relatos de misterio, suspenso y cine clásico bajo las marquesinas iluminadas de un antiguo teatro de medianoche.",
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
                    durationLabel = "1 min",
                    durationSeconds = 60L,
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                    fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoy.mp4"
                ),
                Episode(
                    id = "ep_tm_2",
                    seriesId = "ser_teatro_medianoche",
                    season = 1,
                    episodeNumber = 2,
                    title = "El Último Proyector",
                    description = "Entre bobinas olvidadas aparece una cinta que revela un secreto guardado por décadas.",
                    durationLabel = "1 min",
                    durationSeconds = 60L,
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoy.mp4",
                    fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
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
                    streamUrl = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8",
                    fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"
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
            synopsis = "Carreras de resistencia, expediciones todoterreno y desafíos al límite a través de autopistas desiertas y cordilleras.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            episodes = listOf(
                Episode(
                    id = "ep_ae_1",
                    seriesId = "ser_aventura_extrema",
                    season = 1,
                    episodeNumber = 1,
                    title = "Ruta Bullrun",
                    description = "Arranca la caravana de velocidad por carreteras abiertas bajo el sol del desierto.",
                    durationLabel = "2 min",
                    durationSeconds = 120L,
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4",
                    fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
                ),
                Episode(
                    id = "ep_ae_2",
                    seriesId = "ser_aventura_extrema",
                    season = 1,
                    episodeNumber = 2,
                    title = "Barro y Asfalto",
                    description = "Pruebas extremas de tracción y control en terrenos impredecibles.",
                    durationLabel = "8 min",
                    durationSeconds = 480L,
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4",
                    fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
                ),
                Episode(
                    id = "ep_ae_3",
                    seriesId = "ser_aventura_extrema",
                    season = 1,
                    episodeNumber = 3,
                    title = "Escape al Límite",
                    description = "El último tramo exige reflejos perfectos antes del anochecer.",
                    durationLabel = "1 min",
                    durationSeconds = 60L,
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                    fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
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
            synopsis = "Colección ligera de humor visual, situaciones disparatadas y cortos animados pensados para disfrutar en cualquier momento.",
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
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                    fallbackStreamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
                ),
                Episode(
                    id = "ep_rc_2",
                    seriesId = "ser_risas_cortos",
                    season = 1,
                    episodeNumber = 2,
                    title = "Días de Diversión",
                    description = "Pequeñas escenas cómicas llenas de energía y ritmo.",
                    durationLabel = "1 min",
                    durationSeconds = 60L,
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                    fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoy.mp4"
                ),
                Episode(
                    id = "ep_rc_3",
                    seriesId = "ser_risas_cortos",
                    season = 1,
                    episodeNumber = 3,
                    title = "Alegría Instantánea",
                    description = "Cierre musical y colorido de la temporada.",
                    durationLabel = "1 min",
                    durationSeconds = 60L,
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoy.mp4",
                    fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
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
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                    fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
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
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                    fallbackStreamUrl = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8"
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
                    streamUrl = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8",
                    fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"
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
                    fallbackStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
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
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                    fallbackStreamUrl = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8"
                )
            )
        )
    )
}
