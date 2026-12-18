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
        )
    )
}
