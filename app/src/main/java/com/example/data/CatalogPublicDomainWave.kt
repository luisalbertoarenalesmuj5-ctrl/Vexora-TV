package com.example.data

import androidx.annotation.DrawableRes
import com.example.R
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries

/**
 * Curated wave of verified public-domain classic movies and multi-episode serials
 * hosted on Archive.org. Uses `episodesLoaded = false` so VexoraRepository and
 * ArchiveOrgSmartProvider automatically resolve the highest-quality MP4 files
 * from Archive.org metadata on demand.
 */
object CatalogPublicDomainWave {

    private fun archiveImg(id: String) = "https://archive.org/services/img/$id"

    private const val FALLBACK_GENERAL_HLS =
        "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
    private const val FALLBACK_ACTION_HLS =
        "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"

    private fun pdMovie(
        id: String,
        title: String,
        genre: SeriesGenre,
        year: Int,
        ratingLabel: String,
        creator: String,
        synopsis: String,
        @DrawableRes artResId: Int,
        archiveId: String,
        durationLabel: String,
        durationSeconds: Long,
        fallbackUrl: String = FALLBACK_GENERAL_HLS,
        countryCode: String = "us"
    ): TvSeries {
        val art = archiveImg(archiveId)
        return TvSeries(
            id = id,
            title = title,
            genre = genre,
            year = year,
            ratingLabel = ratingLabel,
            creator = creator,
            synopsis = synopsis,
            posterResId = artResId,
            bannerResId = artResId,
            posterUrl = art,
            bannerUrl = art,
            archiveIdentifier = archiveId,
            episodesLoaded = false,
            countryCode = countryCode,
            episodes = listOf(
                Episode(
                    id = "ep_$id",
                    seriesId = id,
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa",
                    description = synopsis,
                    durationLabel = durationLabel,
                    durationSeconds = durationSeconds,
                    streamUrl = "https://archive.org/download/$archiveId/${archiveId}_512kb.mp4",
                    fallbackStreamUrl = fallbackUrl
                )
            )
        )
    }

    private fun pdSerial(
        id: String,
        title: String,
        genre: SeriesGenre,
        year: Int,
        ratingLabel: String,
        creator: String,
        synopsis: String,
        @DrawableRes artResId: Int,
        archiveId: String,
        episodeLabel: String,
        fallbackUrl: String = FALLBACK_ACTION_HLS,
        countryCode: String = "us"
    ): TvSeries {
        val art = archiveImg(archiveId)
        return TvSeries(
            id = id,
            title = title,
            genre = genre,
            year = year,
            ratingLabel = ratingLabel,
            creator = creator,
            synopsis = synopsis,
            posterResId = artResId,
            bannerResId = artResId,
            posterUrl = art,
            bannerUrl = art,
            archiveIdentifier = archiveId,
            episodesLoaded = false,
            countryCode = countryCode,
            episodes = listOf(
                Episode(
                    id = "ep_${id}_1",
                    seriesId = id,
                    season = 1,
                    episodeNumber = 1,
                    title = episodeLabel,
                    description = synopsis,
                    durationLabel = "Serial",
                    durationSeconds = 1200L,
                    streamUrl = "https://archive.org/download/$archiveId/${archiveId}_512kb.mp4",
                    fallbackStreamUrl = fallbackUrl
                )
            )
        )
    }

    val extraItems: List<TvSeries> = listOf(
        // --- Películas de Dominio Público (Misterio, Thriller, Noir, Aventura, Comedia y Drama) ---
        pdMovie(
            id = "mov_pd_and_then_there_were_none_1945",
            title = "Diez Negritos (And Then There Were None)",
            genre = SeriesGenre.MYSTERY,
            year = 1945,
            ratingLabel = "4.9 • Clásico",
            creator = "René Clair • Agatha Christie",
            synopsis = "Diez desconocidos invitados a una isla solitaria descubren que una voz acusadora los condena uno por uno en este legendario misterio de Agatha Christie.",
            artResId = R.drawable.img_series_retro,
            archiveId = "and-then-there-were-none-1945_202309",
            durationLabel = "1h 37m",
            durationSeconds = 5820L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_man_who_knew_too_much_1934",
            title = "El Hombre que Sabía Demasiado (1934)",
            genre = SeriesGenre.THRILLER,
            year = 1934,
            ratingLabel = "4.8 • Hitchcock",
            creator = "Alfred Hitchcock • Peter Lorre",
            synopsis = "Una pareja británica de vacaciones en Suiza se ve envuelta en una conspiración internacional cuando secuestran a su hija para silenciarlos.",
            artResId = R.drawable.img_series_retro,
            archiveId = "themanwhoknewtoomuch",
            durationLabel = "1h 15m",
            durationSeconds = 4500L,
            countryCode = "gb"
        ),
        pdMovie(
            id = "mov_pd_cyrano_1950",
            title = "Cyrano de Bergerac (1950)",
            genre = SeriesGenre.ACTION,
            year = 1950,
            ratingLabel = "4.8 • Óscar",
            creator = "Michael Gordon • José Ferrer",
            synopsis = "El brillante espadachín y poeta Cyrano ayuda a un joven soldado a conquistar el corazón de Roxane con sus cartas en verso.",
            artResId = R.drawable.img_series_retro,
            archiveId = "Cyrano_DeBergerac",
            durationLabel = "1h 52m",
            durationSeconds = 6720L,
            fallbackUrl = FALLBACK_ACTION_HLS,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_beat_the_devil_1953",
            title = "La Burla del Diablo (Beat the Devil)",
            genre = SeriesGenre.THRILLER,
            year = 1953,
            ratingLabel = "4.7 • Noir",
            creator = "John Huston • Humphrey Bogart",
            synopsis = "Un grupo de estafadores excéntricos viaja hacia África en busca de uranio, desatando traiciones y giros llenos de humor ácido.",
            artResId = R.drawable.img_series_retro,
            archiveId = "BeatTheDevil1953",
            durationLabel = "1h 29m",
            durationSeconds = 5340L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_too_late_for_tears_1949",
            title = "Demasiado Tarde para Lágrimas (1949)",
            genre = SeriesGenre.THRILLER,
            year = 1949,
            ratingLabel = "4.8 • Noir",
            creator = "Byron Haskin • Lizabeth Scott",
            synopsis = "Cuando una maleta llena de dinero cae accidentalmente dentro de su coche, la ambición convierte a una pareja común en pieza de una red criminal.",
            artResId = R.drawable.img_series_retro,
            archiveId = "TooLateForTears1949",
            durationLabel = "1h 39m",
            durationSeconds = 5940L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_scarlet_pimpernel_1934",
            title = "La Pimpinela Escarlata (1934)",
            genre = SeriesGenre.ACTION,
            year = 1934,
            ratingLabel = "4.7 • Aventura",
            creator = "Harold Young • Leslie Howard",
            synopsis = "Durante la Revolución Francesa, un misterioso héroe enmascarado arriesga su vida para rescatar inocentes ocultando su identidad tras una fachada elegante.",
            artResId = R.drawable.img_series_nature,
            archiveId = "TheScarletPimpernel",
            durationLabel = "1h 37m",
            durationSeconds = 5820L,
            fallbackUrl = FALLBACK_ACTION_HLS,
            countryCode = "gb"
        ),
        pdMovie(
            id = "mov_pd_star_is_born_1937",
            title = "Ha Nacido una Estrella (1937)",
            genre = SeriesGenre.MOVIES,
            year = 1937,
            ratingLabel = "4.8 • Technicolor",
            creator = "William A. Wellman • Janet Gaynor",
            synopsis = "Una joven soñadora llega a Hollywood y asciende al estrellato mientras su esposo, una estrella consagrada, enfrenta su propio declive.",
            artResId = R.drawable.img_series_retro,
            archiveId = "AStarIsBorn1937FullHDMovie",
            durationLabel = "1h 51m",
            durationSeconds = 6660L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_penny_serenade_1941",
            title = "Serenata Nostálgica (Penny Serenade)",
            genre = SeriesGenre.MOVIES,
            year = 1941,
            ratingLabel = "4.7 • Drama",
            creator = "George Stevens • Cary Grant",
            synopsis = "A través de viejos discos de vinilo, una pareja rememora los momentos de amor, alegría y prueba que marcaron su vida juntos.",
            artResId = R.drawable.img_series_retro,
            archiveId = "PennySerenade",
            durationLabel = "1h 59m",
            durationSeconds = 7140L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_farewell_to_arms_1932",
            title = "Adiós a las Armas (1932)",
            genre = SeriesGenre.MOVIES,
            year = 1932,
            ratingLabel = "4.7 • Clásico",
            creator = "Frank Borzage • Gary Cooper",
            synopsis = "Adaptación de la célebre novela de Ernest Hemingway sobre el romance prohibido entre un conductor de ambulancias y una enfermera en tiempos de guerra.",
            artResId = R.drawable.img_series_retro,
            archiveId = "A-Farewell-to-Arms-1932-1080p",
            durationLabel = "1h 20m",
            durationSeconds = 4800L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_fathers_little_dividend_1951",
            title = "El Abuelo está Loco (1951)",
            genre = SeriesGenre.COMEDY,
            year = 1951,
            ratingLabel = "4.6 • Comedia",
            creator = "Vincente Minnelli • Spencer Tracy",
            synopsis = "Un padre sobreprotector apenas se acostumbra a ver casada a su hija cuando recibe la noticia más inesperada: será abuelo por primera vez.",
            artResId = R.drawable.img_series_retro,
            archiveId = "fathers-little-dividend-1951-by-vincente-minnelli",
            durationLabel = "1h 22m",
            durationSeconds = 4920L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_the_bigamist_1953",
            title = "El Bígamo (The Bigamist, 1953)",
            genre = SeriesGenre.MOVIES,
            year = 1953,
            ratingLabel = "4.6 • Drama",
            creator = "Ida Lupino • Edmond O'Brien",
            synopsis = "Durante una investigación de adopción, un agente descubre la doble vida de un hombre atrapado entre dos hogares y dos ciudades.",
            artResId = R.drawable.img_series_retro,
            archiveId = "bigamist_the",
            durationLabel = "1h 20m",
            durationSeconds = 4800L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_of_human_bondage_1934",
            title = "Cautivo del Deseo (1934)",
            genre = SeriesGenre.MOVIES,
            year = 1934,
            ratingLabel = "4.6 • Drama",
            creator = "John Cromwell • Bette Davis",
            synopsis = "Un estudiante de medicina sensible cae en una obsesión destructiva por una camarera indiferente en el Londres de principios de siglo.",
            artResId = R.drawable.img_series_retro,
            archiveId = "humanbondage",
            durationLabel = "1h 23m",
            durationSeconds = 4980L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_rain_1932",
            title = "Lluvia (Rain, 1932)",
            genre = SeriesGenre.MOVIES,
            year = 1932,
            ratingLabel = "4.5 • Drama",
            creator = "Lewis Milestone • Joan Crawford",
            synopsis = "Varados por la lluvia tropical en una isla del Pacífico Sur, varios viajeros enfrentan sus secretos y choques morales.",
            artResId = R.drawable.img_series_nature,
            archiveId = "rain1932",
            durationLabel = "1h 32m",
            durationSeconds = 5520L,
            countryCode = "us"
        ),

        // --- Series y Seriales Clásicos de Dominio Público (Multi-episodio) ---
        pdSerial(
            id = "ser_pd_captain_marvel_1941",
            title = "Aventuras del Capitán Marvel (Serial 1941)",
            genre = SeriesGenre.ACTION,
            year = 1941,
            ratingLabel = "4.8 • 12 Capítulos",
            creator = "Republic Pictures • Dominio Público",
            synopsis = "El joven Billy Batson pronuncia una palabra mágica para transformarse en el Capitán Marvel y detener a un villano en busca de un arma ancestral.",
            artResId = R.drawable.img_hero_cosmos,
            archiveId = "TheAdventuresOfCaptainMarvelSerial194112Chapters",
            episodeLabel = "Capítulo 1 • La Maldición del Escorpión",
            countryCode = "us"
        ),
        pdSerial(
            id = "ser_pd_green_hornet_1940",
            title = "El Avispón Verde (Serial Clásico 1940)",
            genre = SeriesGenre.MYSTERY,
            year = 1940,
            ratingLabel = "4.7 • Serial TV",
            creator = "Universal • Dominio Público",
            synopsis = "Un editor de periódico combate el crimen organizado bajo la identidad secreta del Avispón Verde junto a su inseparable compañero Kato.",
            artResId = R.drawable.img_series_retro,
            archiveId = "TheGreenHornet_201309",
            episodeLabel = "Capítulo 1 • El Túnel del Terror",
            countryCode = "us"
        ),

        // --- Clásicos de Autor en Dominio Público (Lista solicitada por el usuario) ---
        pdMovie(
            id = "mov_pd_battleship_potemkin_1925",
            title = "El acorazado Potemkin (1925)",
            genre = SeriesGenre.ACTION,
            year = 1925,
            ratingLabel = "4.9 • Obra Maestra",
            creator = "Sergei Eisenstein • Dominio Público",
            synopsis = "La célebre obra muda sobre el motín de la tripulación del acorazado Potemkin en 1905 y la histórica secuencia de las escaleras de Odessa.",
            artResId = R.drawable.img_series_retro,
            archiveId = "BattleshipPotemkin",
            durationLabel = "1h 15m",
            durationSeconds = 4500L,
            countryCode = "all"
        ),
        pdMovie(
            id = "mov_pd_passion_joan_of_arc_1928",
            title = "La pasión de Juana de Arco (1928)",
            genre = SeriesGenre.MOVIES,
            year = 1928,
            ratingLabel = "4.9 • Obra Maestra",
            creator = "Carl Theodor Dreyer • Dominio Público",
            synopsis = "El conmovedor juicio e interrogatorio de Juana de Arco narrado a través de legendarios primeros planos del cine mudo.",
            artResId = R.drawable.img_series_retro,
            archiveId = "ThePassionOfJoanOfArc1928",
            durationLabel = "1h 22m",
            durationSeconds = 4920L,
            countryCode = "fr"
        ),
        pdMovie(
            id = "mov_pd_man_with_movie_camera_1929",
            title = "El hombre de la cámara (1929)",
            genre = SeriesGenre.DOCUMENTARY,
            year = 1929,
            ratingLabel = "4.9 • Documental",
            creator = "Dziga Vertov • Dominio Público",
            synopsis = "Un retrato vanguardista y hipnótico de la vida urbana desde el amanecer hasta el anochecer, pionero del montaje cinematográfico.",
            artResId = R.drawable.img_hero_cosmos,
            archiveId = "ChelovekskinoapparatomManWithAMovieCamera",
            durationLabel = "1h 08m",
            durationSeconds = 4080L,
            countryCode = "all"
        ),
        pdMovie(
            id = "mov_pd_our_hospitality_1923",
            title = "Nuestra hospitalidad (1923)",
            genre = SeriesGenre.COMEDY,
            year = 1923,
            ratingLabel = "4.8 • Buster Keaton",
            creator = "Buster Keaton • Dominio Público",
            synopsis = "Willie McKay viaja al sur para reclamar una herencia y se enamora sin saberlo de la hija de la familia rival en una comedia llena de acrobacias.",
            artResId = R.drawable.img_series_retro,
            archiveId = "our-hospitality-keaton-and-blystone-1923-high-quality-1080p-db-1-iz-urnfr-m",
            durationLabel = "1h 14m",
            durationSeconds = 4440L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_the_navigator_1924",
            title = "El navegante (1924)",
            genre = SeriesGenre.COMEDY,
            year = 1924,
            ratingLabel = "4.8 • Buster Keaton",
            creator = "Buster Keaton • Dominio Público",
            synopsis = "Dos jóvenes millonarios quedan completamente solos a la deriva en un enorme transatlántico vacío en esta genial comedia muda.",
            artResId = R.drawable.img_series_nature,
            archiveId = "the-navigator-keaton-1924-high-quality-1080p-fgo-qarunxf-q",
            durationLabel = "59 min",
            durationSeconds = 3540L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_zero_for_conduct_1933",
            title = "Zero en conducta (1933)",
            genre = SeriesGenre.COMEDY,
            year = 1933,
            ratingLabel = "4.7 • Cine Francés",
            creator = "Jean Vigo • Dominio Público",
            synopsis = "Cuatro estudiantes de un estricto internado organizan una rebelión poética y surrealista contra las autoridades escolares.",
            artResId = R.drawable.img_series_retro,
            archiveId = "zerodeconduite_201611",
            durationLabel = "41 min",
            durationSeconds = 2460L,
            countryCode = "fr"
        ),

        // --- Segunda Ola: Misterio, Terror Clásico, Comedia, Serial Sci-Fi y Documentales ---
        pdMovie(
            id = "mov_pd_doa_1950",
            title = "Con los Minutos Contados (D.O.A., 1950)",
            genre = SeriesGenre.THRILLER,
            year = 1950,
            ratingLabel = "4.8 • Cine Noir",
            creator = "Rudolph Maté • Edmond O'Brien",
            synopsis = "Un contador envenenado con una toxina lenta recorre las calles de San Francisco para resolver su propio asesinato antes de quedarse sin tiempo.",
            artResId = R.drawable.img_series_retro,
            archiveId = "D.o.a.VideoQualityUpgrade",
            durationLabel = "1h 23m",
            durationSeconds = 4980L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_little_shop_1960",
            title = "La Tiendita de los Horrores (1960)",
            genre = SeriesGenre.HORROR,
            year = 1960,
            ratingLabel = "4.7 • Terror Culto",
            creator = "Roger Corman • Jack Nicholson",
            synopsis = "Un joven empleado de florería cultiva una extraña planta que crece sin parar con un apetito cada vez más peligroso en esta clásica comedia negra.",
            artResId = R.drawable.img_series_retro,
            archiveId = "TheLittleShopOfHorrors",
            durationLabel = "1h 12m",
            durationSeconds = 4320L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_sherlock_terror_night_1946",
            title = "Sherlock Holmes: Terror en la Noche (1946)",
            genre = SeriesGenre.MYSTERY,
            year = 1946,
            ratingLabel = "4.8 • Sherlock Holmes",
            creator = "Roy William Neill • Basil Rathbone",
            synopsis = "A bordo de un tren expreso hacia Escocia, Sherlock Holmes y el Dr. Watson deben proteger un legendario diamante de un robo mortal.",
            artResId = R.drawable.img_series_retro,
            archiveId = "TerrorByNight1946",
            durationLabel = "1h 00m",
            durationSeconds = 3600L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_sherlock_woman_green_1945",
            title = "Sherlock Holmes: La Mujer de Verde (1945)",
            genre = SeriesGenre.MYSTERY,
            year = 1945,
            ratingLabel = "4.7 • Sherlock Holmes",
            creator = "Roy William Neill • Basil Rathbone",
            synopsis = "Una misteriosa serie de crímenes en Londres lleva a Sherlock Holmes a descubrir una red de chantaje e hipnosis dirigida por una mente brillante.",
            artResId = R.drawable.img_series_retro,
            archiveId = "Sherlock.Holmes.The.Woman.in.Green.1945",
            durationLabel = "1h 08m",
            durationSeconds = 4080L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_sherlock_pearl_death_1944",
            title = "Sherlock Holmes: La Perla de la Muerte (1944)",
            genre = SeriesGenre.MYSTERY,
            year = 1944,
            ratingLabel = "4.7 • Sherlock Holmes",
            creator = "Roy William Neill • Basil Rathbone",
            synopsis = "Cuando la valiosa perla de los Borgia desaparece de un museo londinense, Holmes sigue el rastro de un ladrón implacable.",
            artResId = R.drawable.img_series_retro,
            archiveId = "the.-pearl.-of.-death.-1944",
            durationLabel = "1h 09m",
            durationSeconds = 4140L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_sherlock_faces_death_1943",
            title = "Sherlock Holmes Cara a Cara con la Muerte (1943)",
            genre = SeriesGenre.MYSTERY,
            year = 1943,
            ratingLabel = "4.7 • Sherlock Holmes",
            creator = "Roy William Neill • Basil Rathbone",
            synopsis = "En una mansión gótica aislada por la tormenta, un antiguo ritual familiar desata una cadena de asesinatos que solo Holmes puede descifrar.",
            artResId = R.drawable.img_series_retro,
            archiveId = "sherlock-holmes-faces-death",
            durationLabel = "1h 08m",
            durationSeconds = 4080L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_sherlock_voice_terror_1942",
            title = "Sherlock Holmes y la Voz del Terror (1942)",
            genre = SeriesGenre.MYSTERY,
            year = 1942,
            ratingLabel = "4.7 • Sherlock Holmes",
            creator = "John Rawlins • Basil Rathbone",
            synopsis = "El servicio secreto británico convoca a Sherlock Holmes para rastrear una transmisión clandestina que anuncia sabotajes antes de que ocurran.",
            artResId = R.drawable.img_series_retro,
            archiveId = "sherlock-holmes-and-the-voice-of-terror_202107",
            durationLabel = "1h 05m",
            durationSeconds = 3900L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_sherlock_jr_1924",
            title = "El Chico de Sherlock (Sherlock Jr., 1924)",
            genre = SeriesGenre.COMEDY,
            year = 1924,
            ratingLabel = "4.9 • Buster Keaton",
            creator = "Buster Keaton • Dominio Público",
            synopsis = "Un proyeccionista de cine que sueña con ser detective entra mágicamente dentro de la pantalla en una obra maestra del humor visual.",
            artResId = R.drawable.img_series_retro,
            archiveId = "sherlock-jr.-1924",
            durationLabel = "45 min",
            durationSeconds = 2700L,
            countryCode = "us"
        ),
        pdSerial(
            id = "ser_pd_buck_rogers_1939",
            title = "Buck Rogers: Aventura Espacial (Serial 1939)",
            genre = SeriesGenre.SCI_FI,
            year = 1939,
            ratingLabel = "4.7 • Sci-Fi Clásico",
            creator = "Ford Beebe • Buster Crabbe",
            synopsis = "Tras despertar cinco siglos en el futuro, Buck Rogers lidera la resistencia contra un imperio espacial en este clásico serial en color.",
            artResId = R.drawable.img_hero_cosmos,
            archiveId = "buck-rogers-1939-colorized-serial-feature-buster-crabbe",
            episodeLabel = "Aventura Completa • Siglo XXV",
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_moonwalk_one_1970",
            title = "Apollo 11: Moonwalk One (1970)",
            genre = SeriesGenre.DOCUMENTARY,
            year = 1970,
            ratingLabel = "4.9 • Documental NASA",
            creator = "NASA / National Archives",
            synopsis = "El histórico documental oficial de la NASA sobre la misión Apollo 11, desde el lanzamiento del Saturno V hasta los primeros pasos en la Luna.",
            artResId = R.drawable.img_hero_cosmos,
            archiveId = "MoonwalkOne1970",
            durationLabel = "1h 48m",
            durationSeconds = 6480L,
            countryCode = "us"
        ),
        pdMovie(
            id = "mov_pd_nanook_north_1922",
            title = "Nanuk el Esquimal (1922)",
            genre = SeriesGenre.DOCUMENTARY,
            year = 1922,
            ratingLabel = "4.8 • Documental HD",
            creator = "Robert J. Flaherty • Dominio Público",
            synopsis = "Uno de los primeros grandes documentales de la historia del cine: la vida cotidiana y la supervivencia de una familia inuit en el Ártico.",
            artResId = R.drawable.img_series_nature,
            archiveId = "NanookOfTheNorth-HD",
            durationLabel = "1h 18m",
            durationSeconds = 4680L,
            countryCode = "ca"
        )
    )
}
