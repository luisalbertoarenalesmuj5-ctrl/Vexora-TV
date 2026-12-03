package com.example.data

import com.example.R
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries

object CatalogExpandedMoviesAndSeries {

    private fun archiveImg(id: String) = "https://archive.org/services/img/$id"

    private const val HLS_SCI_FI_FALLBACK =
        "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
    private const val HLS_ANIM_FALLBACK =
        "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
    private const val HLS_FAMILY_FALLBACK =
        "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"

    val extraItems: List<TvSeries> = listOf(
        TvSeries(
            id = "ser_exp_sherlock_1954",
            title = "Sherlock Holmes: Casos de Londres (Serie TV)",
            genre = SeriesGenre.MYSTERY,
            year = 1954,
            ratingLabel = "4.9 • 10 Ep.",
            creator = "Archivo Detective • Misterio",
            synopsis = "El célebre detective de Baker Street y el Dr. Watson resuelven diez enigmas criminales por las calles envueltas en niebla de Londres.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("Sherlock_Holmes_1954"),
            bannerUrl = archiveImg("Sherlock_Holmes_1954"),
            episodesLoaded = true,
            episodes = listOf(
                "El Caso del Heredero Cunningham",
                "El Caso de Lady Beryl",
                "El Caso de la Casa Peligrosa",
                "El Caso del Rey del Petróleo",
                "El Caso del Joyero Desaparecido",
                "El Caso del Diamante Rojo",
                "El Caso de los Hermanos Escoceses",
                "El Caso de la Sombra en el Támesis",
                "El Caso del Relojero de Soho",
                "El Caso del Expreso Nocturno"
            ).mapIndexed { index, epTitle ->
                val epCode = (index + 1).toString().padStart(2, '0')
                Episode(
                    id = "ep_exp_sh54_${index + 1}",
                    seriesId = "ser_exp_sherlock_1954",
                    season = 1,
                    episodeNumber = index + 1,
                    title = epTitle,
                    description = "Episodio $epCode de la serie televisiva clásica de misterio Sherlock Holmes.",
                    durationLabel = "26 min",
                    durationSeconds = 1560L,
                    streamUrl = "https://archive.org/download/Sherlock_Holmes_1954/S$epCode.mp4",
                    fallbackStreamUrl = HLS_SCI_FI_FALLBACK
                )
            }
        ),
        TvSeries(
            id = "mov_exp_cosmos_laundromat",
            title = "Cosmos Laundromat: Primer Ciclo (1080p)",
            genre = SeriesGenre.ANIMATION,
            year = 2015,
            ratingLabel = "4.9 • 1080p",
            creator = "Blender Institute • Abierta",
            synopsis = "En una isla desierta, una oveja solitaria recibe la oportunidad mágica de vivir incontables vidas en universos surrealistas.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("CosmosLaundromatFirstCycle"),
            bannerUrl = archiveImg("CosmosLaundromatFirstCycle"),
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_exp_cl_1",
                    seriesId = "mov_exp_cosmos_laundromat",
                    season = 1,
                    episodeNumber = 1,
                    title = "Primer Ciclo (Full HD 1080p)",
                    description = "Cortometraje de animación 3D de Blender Studios con acabado cinematográfico.",
                    durationLabel = "12 min",
                    durationSeconds = 730L,
                    streamUrl = "https://archive.org/download/CosmosLaundromatFirstCycle/Cosmos%20Laundromat%20-%20First%20Cycle%20%281080p%29.mp4",
                    fallbackStreamUrl = HLS_ANIM_FALLBACK
                )
            )
        ),
        TvSeries(
            id = "mov_exp_charade_1963",
            title = "Charada (1963) • Intriga en París",
            genre = SeriesGenre.THRILLER,
            year = 1963,
            ratingLabel = "4.9 • Cine",
            creator = "Cine de Intriga • Abierta",
            synopsis = "Tras descubrir que su difunto marido escondía una fortuna desaparecida, una mujer en París es perseguida por cuatro misteriosos cómplices.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("la35ca-Cinema_35_-_Charade_1963"),
            bannerUrl = archiveImg("la35ca-Cinema_35_-_Charade_1963"),
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_exp_chr_1",
                    seriesId = "mov_exp_charade_1963",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (HD)",
                    description = "Intriga romántica, espionaje y giros inesperados por el corazón de París.",
                    durationLabel = "113 min",
                    durationSeconds = 6780L,
                    streamUrl = "https://archive.org/download/la35ca-Cinema_35_-_Charade_1963/Cinema_35_-_Charade_1963.mp4",
                    fallbackStreamUrl = HLS_SCI_FI_FALLBACK
                )
            )
        ),
        TvSeries(
            id = "mov_exp_house_haunted_hill",
            title = "La Mansión de los Horrores (Terror)",
            genre = SeriesGenre.HORROR,
            year = 1959,
            ratingLabel = "4.8 • Terror",
            creator = "Archivo Terror • Abierta",
            synopsis = "Un excéntrico millonario ofrece diez mil dólares a cinco desconocidos si logran sobrevivir una noche encerrados en una casa embrujada.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_cyber,
            posterUrl = archiveImg("The_House_On_Haunted_Hill"),
            bannerUrl = archiveImg("The_House_On_Haunted_Hill"),
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_exp_hhh_1",
                    seriesId = "mov_exp_house_haunted_hill",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (Terror)",
                    description = "Suspenso sobrenatural y trampas mortales dentro de una mansión aislada.",
                    durationLabel = "75 min",
                    durationSeconds = 4500L,
                    streamUrl = "https://archive.org/download/The_House_On_Haunted_Hill/The_House_On_Haunted_Hill.mp4",
                    fallbackStreamUrl = HLS_SCI_FI_FALLBACK
                )
            )
        ),
        TvSeries(
            id = "mov_exp_carnival_of_souls",
            title = "Carnaval de Almas (Terror Psicológico)",
            genre = SeriesGenre.HORROR,
            year = 1962,
            ratingLabel = "4.8 • Culto",
            creator = "Cine Fantástico • Abierta",
            synopsis = "Después de sobrevivir a un inexplicable accidente en un río, una organista comienza a ser acosada por visiones en un pabellón abandonado.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_cyber,
            posterUrl = archiveImg("CarnivalofSouls"),
            bannerUrl = archiveImg("CarnivalofSouls"),
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_exp_cos_1",
                    seriesId = "mov_exp_carnival_of_souls",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa",
                    description = "Obra atmosférica de terror psicológico y suspenso sobrenatural.",
                    durationLabel = "78 min",
                    durationSeconds = 4680L,
                    streamUrl = "https://archive.org/download/CarnivalofSouls/CarnivalOfSouls.mp4",
                    fallbackStreamUrl = HLS_ANIM_FALLBACK
                )
            )
        ),
        TvSeries(
            id = "mov_exp_the_stranger_1946",
            title = "El Extraño (1080p Remasterizado)",
            genre = SeriesGenre.THRILLER,
            year = 1946,
            ratingLabel = "4.9 • 1080p",
            creator = "Cine Noir • Remaster",
            synopsis = "Un investigador federal sigue la pista de un fugitivo oculto bajo una identidad respetable en un tranquilo pueblo de Nueva Inglaterra.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("the.stranger.1946.remastered.1080p.bluray.x264amiable"),
            bannerUrl = archiveImg("the.stranger.1946.remastered.1080p.bluray.x264amiable"),
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_exp_str_1",
                    seriesId = "mov_exp_the_stranger_1946",
                    season = 1,
                    episodeNumber = 1,
                    title = "Edición Remasterizada 1080p",
                    description = "Thriller de suspenso policial en alta definición Blu-ray remasterizado.",
                    durationLabel = "95 min",
                    durationSeconds = 5700L,
                    streamUrl = "https://archive.org/download/the.stranger.1946.remastered.1080p.bluray.x264amiable/The.Stranger.1946.REMASTERED.1080p.BluRay.X264-AMIABLE.mp4",
                    fallbackStreamUrl = HLS_SCI_FI_FALLBACK
                )
            )
        ),
        TvSeries(
            id = "mov_exp_mclintock_widescreen",
            title = "McLintock! • Aventura en el Oeste",
            genre = SeriesGenre.MOVIES,
            year = 1963,
            ratingLabel = "4.8 • Cine",
            creator = "Widescreen Cinema",
            synopsis = "Un poderoso ganadero intenta reconciliarse con su esposa y defender sus tierras en una aventura repleta de acción y humor.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("mclintok_widescreen"),
            bannerUrl = archiveImg("mclintok_widescreen"),
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_exp_mcl_1",
                    seriesId = "mov_exp_mclintock_widescreen",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa Widescreen",
                    description = "Largometraje widescreen de aventuras, duelos y comedia del oeste.",
                    durationLabel = "127 min",
                    durationSeconds = 7620L,
                    streamUrl = "https://archive.org/download/mclintok_widescreen/McLintock.mp4",
                    fallbackStreamUrl = HLS_FAMILY_FALLBACK
                )
            )
        ),
        TvSeries(
            id = "mov_exp_kansas_city_conf",
            title = "El Secreto de Kansas City",
            genre = SeriesGenre.ACTION,
            year = 1952,
            ratingLabel = "4.7 • Acción",
            creator = "Acción Policial • Abierta",
            synopsis = "Inculpado injustamente por el robo de un camión blindado, un exsoldado persigue al cerebro criminal hasta una isla del Pacífico.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("KansasCityConfidential1952"),
            bannerUrl = archiveImg("KansasCityConfidential1952"),
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_exp_kcc_1",
                    seriesId = "mov_exp_kansas_city_conf",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa",
                    description = "Atraco perfecto, traición y persecución implacable.",
                    durationLabel = "99 min",
                    durationSeconds = 5940L,
                    streamUrl = "https://archive.org/download/KansasCityConfidential1952/Kansas%20City%20Confidential%20%281952%29.mp4",
                    fallbackStreamUrl = HLS_SCI_FI_FALLBACK
                )
            )
        ),
        TvSeries(
            id = "mov_exp_his_girl_friday",
            title = "Luna Nueva (His Girl Friday)",
            genre = SeriesGenre.COMEDY,
            year = 1940,
            ratingLabel = "4.9 • Comedia",
            creator = "Cine de Redacción • Abierta",
            synopsis = "Un ingenioso editor de periódico recurre a todo tipo de artimañas para impedir que su mejor reportera abandone la redacción.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("HisGirlFriday1940"),
            bannerUrl = archiveImg("HisGirlFriday1940"),
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_exp_hgf_1",
                    seriesId = "mov_exp_his_girl_friday",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa",
                    description = "Comedia vertiginosa de diálogos rápidos e intriga periodística.",
                    durationLabel = "92 min",
                    durationSeconds = 5520L,
                    streamUrl = "https://archive.org/download/HisGirlFriday1940/seqhisgirlfridayfull1d.mp4",
                    fallbackStreamUrl = HLS_FAMILY_FALLBACK
                )
            )
        ),
        TvSeries(
            id = "mov_exp_doa_color",
            title = "Con las Horas Contadas (Color)",
            genre = SeriesGenre.MYSTERY,
            year = 1949,
            ratingLabel = "4.7 • Misterio",
            creator = "Edición Colorizada",
            synopsis = "Envenenado con una toxina mortal sin antídoto, un hombre tiene menos de un día para descubrir quién ordenó su asesinato.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("doa-1949"),
            bannerUrl = archiveImg("doa-1949"),
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_exp_doa_1",
                    seriesId = "mov_exp_doa_color",
                    season = 1,
                    episodeNumber = 1,
                    title = "Versión Colorizada Completa",
                    description = "Carrera contrarreloj por San Francisco y Los Ángeles para resolver un crimen.",
                    durationLabel = "83 min",
                    durationSeconds = 4980L,
                    streamUrl = "https://archive.org/download/doa-1949/DOA%201950.mp4",
                    fallbackStreamUrl = HLS_SCI_FI_FALLBACK
                )
            )
        ),
        TvSeries(
            id = "mov_exp_suddenly_1954",
            title = "De Repente (Suddenly)",
            genre = SeriesGenre.THRILLER,
            year = 1954,
            ratingLabel = "4.8 • Thriller",
            creator = "Suspenso en Tiempo Real",
            synopsis = "Un comando armado toma como rehén a una familia en un tranquilo pueblo ferroviario mientras aguarda el paso de un tren oficial.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("suddenly"),
            bannerUrl = archiveImg("suddenly"),
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_exp_sud_1",
                    seriesId = "mov_exp_suddenly_1954",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa",
                    description = "Tensión ininterrumpida en tiempo real con un elenco inolvidable.",
                    durationLabel = "77 min",
                    durationSeconds = 4620L,
                    streamUrl = "https://archive.org/download/suddenly/suddenly.mp4",
                    fallbackStreamUrl = HLS_SCI_FI_FALLBACK
                )
            )
        ),
        TvSeries(
            id = "mov_exp_gulliver_1939",
            title = "Los Viajes de Gulliver (Animación)",
            genre = SeriesGenre.ANIMATION,
            year = 1939,
            ratingLabel = "4.7 • Color",
            creator = "Estudios Fleischer • Abierta",
            synopsis = "Tras un naufragio, el explorador Lemuel Gulliver despierta en Liliput y debe unir a dos reinos enfrentados.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("gullivers_travels1939"),
            bannerUrl = archiveImg("gullivers_travels1939"),
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_exp_gul_1",
                    seriesId = "mov_exp_gulliver_1939",
                    season = 1,
                    episodeNumber = 1,
                    title = "Largometraje Animado Completo",
                    description = "Aventura musical animada en Technicolor para toda la familia.",
                    durationLabel = "76 min",
                    durationSeconds = 4560L,
                    streamUrl = "https://archive.org/download/gullivers_travels1939/gullivers_travels1939.mp4",
                    fallbackStreamUrl = HLS_FAMILY_FALLBACK
                )
            )
        ),
        TvSeries(
            id = "ser_exp_bonanza_trail",
            title = "Bonanza: La Ponderosa (Serie TV)",
            genre = SeriesGenre.ACTION,
            year = 1962,
            ratingLabel = "4.8 • Serie",
            creator = "Archivo Televisión",
            synopsis = "La familia Cartwright defiende el rancho La Ponderosa frente a bandas de forajidos en las montañas de Nevada.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("Bonanza_-_The_Trail_Gang"),
            bannerUrl = archiveImg("Bonanza_-_The_Trail_Gang"),
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_exp_bon_1",
                    seriesId = "ser_exp_bonanza_trail",
                    season = 1,
                    episodeNumber = 1,
                    title = "La Banda del Sendero",
                    description = "Los Cartwright enfrentan a una banda que asola los caminos del valle.",
                    durationLabel = "50 min",
                    durationSeconds = 3000L,
                    streamUrl = "https://archive.org/download/Bonanza_-_The_Trail_Gang/Bonanza_-_The_Trail_Gang.mp4",
                    fallbackStreamUrl = HLS_FAMILY_FALLBACK
                )
            )
        ),
        TvSeries(
            id = "ser_exp_one_step_beyond",
            title = "Más Allá de lo Desconocido (Serie TV)",
            genre = SeriesGenre.SCI_FI,
            year = 1960,
            ratingLabel = "4.7 • Serie",
            creator = "Antología Paranormal",
            synopsis = "Serie de antología inspirada en casos reales de fenómenos inexplicables, premoniciones y misterios científicos.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("ThePeterHurkosStory1960OneStepBeyondTVSeriesUSAPart2"),
            bannerUrl = archiveImg("ThePeterHurkosStory1960OneStepBeyondTVSeriesUSAPart2"),
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_exp_osb_1",
                    seriesId = "ser_exp_one_step_beyond",
                    season = 1,
                    episodeNumber = 1,
                    title = "El Enigma de Peter Hurkos",
                    description = "Investigación televisiva sobre percepción extraordinaria y fenómenos insólitos.",
                    durationLabel = "25 min",
                    durationSeconds = 1500L,
                    streamUrl = "https://archive.org/download/ThePeterHurkosStory1960OneStepBeyondTVSeriesUSAPart2/The%20Peter%20Hurkos%20Story%20%281960%2C%20One%20Step%20Beyond%20TV%20series%2C%20USA%29%20part%201.mp4",
                    fallbackStreamUrl = HLS_SCI_FI_FALLBACK
                )
            )
        ),
        TvSeries(
            id = "ser_exp_racket_squad",
            title = "Brigada Antifraude (Serie Policial)",
            genre = SeriesGenre.MYSTERY,
            year = 1951,
            ratingLabel = "4.6 • Serie",
            creator = "Archivo Policial",
            synopsis = "El capitán Braddock investiga estafas complejas, minas falsas y redes criminales desde la unidad especial policial.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("RacketSquadTheSaltedMine1951"),
            bannerUrl = archiveImg("RacketSquadTheSaltedMine1951"),
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_exp_rsq_1",
                    seriesId = "ser_exp_racket_squad",
                    season = 1,
                    episodeNumber = 1,
                    title = "La Mina Adulterada",
                    description = "La brigada sigue el rastro de una estafa minera a gran escala.",
                    durationLabel = "26 min",
                    durationSeconds = 1560L,
                    streamUrl = "https://archive.org/download/RacketSquadTheSaltedMine1951/RacketSquad-TheSaltedMine.mp4",
                    fallbackStreamUrl = HLS_SCI_FI_FALLBACK
                )
            )
        ),
        TvSeries(
            id = "ser_exp_world_safari",
            title = "Safari Mundial: Expedición Extrema",
            genre = SeriesGenre.DOCUMENTARY,
            year = 1977,
            ratingLabel = "4.8 • 2 Partes",
            creator = "Exploración Global",
            synopsis = "Travesía documental por selvas, océanos, sabanas y rutas remotas alrededor de los cinco continentes.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("WorldSaf.1"),
            bannerUrl = archiveImg("WorldSaf.1"),
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_exp_ws_1",
                    seriesId = "ser_exp_world_safari",
                    season = 1,
                    episodeNumber = 1,
                    title = "Primera Expedición",
                    description = "Inicio de la travesía por costas salvajes, fauna y rutas desconocidas.",
                    durationLabel = "52 min",
                    durationSeconds = 3120L,
                    streamUrl = "https://archive.org/download/WorldSaf.1/World%20Saf.%201.mp4",
                    fallbackStreamUrl = HLS_FAMILY_FALLBACK
                ),
                Episode(
                    id = "ep_exp_ws_2",
                    seriesId = "ser_exp_world_safari",
                    season = 1,
                    episodeNumber = 2,
                    title = "Segunda Expedición",
                    description = "Continuación de la ruta hacia territorios extremos y océanos remotos.",
                    durationLabel = "54 min",
                    durationSeconds = 3240L,
                    streamUrl = "https://archive.org/download/WorldSaf.1/World%20Saf%202.mp4",
                    fallbackStreamUrl = HLS_FAMILY_FALLBACK
                )
            )
        ),
        TvSeries(
            id = "mov_exp_viaje_luna",
            title = "Viaje a la Luna (Edición Archivo)",
            genre = SeriesGenre.SCI_FI,
            year = 1902,
            ratingLabel = "4.9 • Sci-Fi",
            creator = "Georges Méliès • Historia",
            synopsis = "Un grupo de astrónomos construye una cápsula espacial impulsada por un cañón gigante para aterrizar en la superficie lunar.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("Levoyagedanslalune"),
            bannerUrl = archiveImg("Levoyagedanslalune"),
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_exp_vl_1",
                    seriesId = "mov_exp_viaje_luna",
                    season = 1,
                    episodeNumber = 1,
                    title = "Obra Maestra Completa",
                    description = "La primera gran odisea cinematográfica de ciencia ficción.",
                    durationLabel = "14 min",
                    durationSeconds = 840L,
                    streamUrl = "https://archive.org/download/Levoyagedanslalune/Le_voyage_dans_la_lune_A_trip_to_the_moon__Georges_Mlis_1902_512kb.mp4",
                    fallbackStreamUrl = HLS_SCI_FI_FALLBACK
                )
            )
        )
    )
}
