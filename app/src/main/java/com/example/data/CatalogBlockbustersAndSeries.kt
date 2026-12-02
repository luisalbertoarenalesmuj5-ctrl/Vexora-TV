package com.example.data

import com.example.R
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries

object CatalogBlockbustersAndSeries {

    private fun archiveImg(id: String) = "https://archive.org/services/img/$id"

    val extraItems: List<TvSeries> = listOf(
        // 1. Pánico en el Expreso (1973 - Subtítulos Español)
        TvSeries(
            id = "mov_panico_expreso",
            title = "Pánico en el Expreso (Sub. Español)",
            genre = SeriesGenre.HORROR,
            year = 1973,
            ratingLabel = "4.9 • Terror Sub",
            creator = "Terror Sci-Fi • Sub. Español",
            synopsis = "Una criatura milenaria despierta dentro de un tren nocturno y desata una cacería mortal entre todos los pasajeros.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("HorrorExpresswithSpanishSubtitles"),
            bannerUrl = archiveImg("HorrorExpresswithSpanishSubtitles"),
            episodes = listOf(
                Episode(
                    id = "ep_pex_1",
                    seriesId = "mov_panico_expreso",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (Subtítulos Español)",
                    description = "Horror y suspenso a bordo de un tren con Christopher Lee y Peter Cushing.",
                    durationLabel = "1h 27m",
                    durationSeconds = 5224L,
                    streamUrl = "https://archive.org/download/HorrorExpresswithSpanishSubtitles/horror_express_subs.mp4",
                    fallbackStreamUrl = "https://archive.org/download/horror_express_ipod/horror_express.mp4"
                )
            )
        ),

        // 2. El Fantasma del Muelle (2016)
        TvSeries(
            id = "mov_phantom_juggler_2016",
            title = "El Fantasma del Muelle (2016)",
            genre = SeriesGenre.HORROR,
            year = 2016,
            ratingLabel = "4.7 • Fantasmas",
            creator = "Cine Independiente • CC",
            synopsis = "Un relato inquietante de apariciones espectrales junto a un muelle nocturno donde nada es lo que parece.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("phantomjuggler50"),
            bannerUrl = archiveImg("phantomjuggler50"),
            episodes = listOf(
                Episode(
                    id = "ep_pj2016_1",
                    seriesId = "mov_phantom_juggler_2016",
                    season = 1,
                    episodeNumber = 1,
                    title = "Historia Completa (2016)",
                    description = "Terror sobrenatural contemporáneo bajo licencia Creative Commons.",
                    durationLabel = "9 min",
                    durationSeconds = 542L,
                    streamUrl = "https://archive.org/download/phantomjuggler50/phantomjuggler50.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_720p.mp4"
                )
            )
        ),

        // 3. Manual de Supervivencia Zombi (2006)
        TvSeries(
            id = "mov_zombie_survival_2006",
            title = "Manual en Ataque Zombi (2006)",
            genre = SeriesGenre.HORROR,
            year = 2006,
            ratingLabel = "4.7 • Zombis",
            creator = "Cine Zombi • CC",
            synopsis = "Guía ficticia de terror y humor negro sobre cómo sobrevivir cuando una horda de muertos vivientes invade la ciudad.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("What_To_Do_In_A_Zombie_Attack"),
            bannerUrl = archiveImg("What_To_Do_In_A_Zombie_Attack"),
            episodes = listOf(
                Episode(
                    id = "ep_zsa_1",
                    seriesId = "mov_zombie_survival_2006",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Corta (2006)",
                    description = "Terror zombi independiente bajo licencia Creative Commons.",
                    durationLabel = "15 min",
                    durationSeconds = 931L,
                    streamUrl = "https://archive.org/download/What_To_Do_In_A_Zombie_Attack/What_To_Do_In_A_Zombie_Attack_Original_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_720p.mp4"
                )
            )
        ),

        // 4. La Mancha (The Stain, 1991)
        TvSeries(
            id = "mov_the_stain_1991",
            title = "La Mancha (1991) - Terror Indie",
            genre = SeriesGenre.HORROR,
            year = 1991,
            ratingLabel = "4.6 • Psicológico",
            creator = "Terror Años 90 • CC",
            synopsis = "Un inquietante fenómeno dentro de una vivienda convierte un detalle cotidiano en una obsesión aterradora.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("TheStainRimminenRoche"),
            bannerUrl = archiveImg("TheStainRimminenRoche"),
            episodes = listOf(
                Episode(
                    id = "ep_ts91_1",
                    seriesId = "mov_the_stain_1991",
                    season = 1,
                    episodeNumber = 1,
                    title = "Corto Completo (1991)",
                    description = "Terror psicológico independiente de los años 90 bajo licencia abierta.",
                    durationLabel = "11 min",
                    durationSeconds = 665L,
                    streamUrl = "https://archive.org/download/TheStainRimminenRoche/TheStainNtsc.mp4",
                    fallbackStreamUrl = "https://archive.org/download/TheStainRimminenRoche/the_stain_512kb.mp4"
                )
            )
        ),

        // 5. Los Beverly Ricos (The Beverly Hillbillies - 6 episodios)
        TvSeries(
            id = "ser_beverly_hillbillies",
            title = "Los Beverly Ricos (Serie TV)",
            genre = SeriesGenre.COMEDY,
            year = 1962,
            ratingLabel = "4.9 • Comedia TV",
            creator = "Serie de Comedia • 6 Episodios",
            synopsis = "Jed Clampett encuentra petróleo en sus tierras y se muda con su excéntrica familia a una mansión de lujo en Beverly Hills.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("Beverly_Hillbillies_Ep01_The_Clampetts_Strike_Oil"),
            bannerUrl = archiveImg("Beverly_Hillbillies_Ep02_Getting_Settled"),
            episodes = listOf(
                Triple("https://archive.org/download/Beverly_Hillbillies_Ep01_The_Clampetts_Strike_Oil/BH01_The_Clampetts_Strike_Oil_512kb.mp4", "Los Clampett Encuentran Petróleo", "26 min"),
                Triple("https://archive.org/download/Beverly_Hillbillies_Ep02_Getting_Settled/BH02_Getting_Settled_512kb.mp4", "Instalándose en Beverly Hills", "25 min"),
                Triple("https://archive.org/download/Beverly_Hillbillies_Ep06_Trick_Or_Treat/BH06_Trick_Or_Treat_512kb.mp4", "Dulce o Travesura", "25 min"),
                Triple("https://archive.org/download/Beverly_Hillbillies_Ep07_The_Servants/BH07_The_Servants_512kb.mp4", "Los Sirvientes de la Mansión", "25 min"),
                Triple("https://archive.org/download/Beverly_Hillbillies_Ep13_Home_For_Christmas/BH13_Home_For_Christmas_512kb.mp4", "Regreso por Navidad", "25 min"),
                Triple("https://archive.org/download/The_Beverly_Hillbillies/GRANNYS_GARDEN_512kb.mp4", "El Jardín de la Abuela", "25 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_bh_${idx + 1}",
                    seriesId = "ser_beverly_hillbillies",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Episodio completo de la serie de comedia Los Beverly Ricos.",
                    durationLabel = dur,
                    durationSeconds = 1500L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/Popeye_forPresident/Popeye_forPresident_512kb.mp4"
                )
            }
        ),

        // 6. El Show de Lucy (The Lucy Show)
        TvSeries(
            id = "ser_lucy_show",
            title = "El Show de Lucy (Serie TV)",
            genre = SeriesGenre.COMEDY,
            year = 1962,
            ratingLabel = "4.9 • Lucille Ball",
            creator = "Archive.org • Comedia TV",
            synopsis = "Lucille Ball y Vivian Vance protagonizan divertidos enredos cotidianos llenos de humor.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("the-lucy-show-lucy-buys-a-boat"),
            bannerUrl = archiveImg("Lucy_Show_Main_Street"),
            archiveIdentifier = "the-lucy-show-lucy-buys-a-boat",
            episodesLoaded = false,
            episodes = listOf(
                Episode(
                    id = "ep_lucy_1",
                    seriesId = "ser_lucy_show",
                    season = 1,
                    episodeNumber = 1,
                    title = "My Fair Lucy",
                    description = "Lucy intenta aprender etiqueta de alta sociedad con resultados desastrosos.",
                    durationLabel = "25 min",
                    durationSeconds = 1500L,
                    streamUrl = "https://archive.org/download/the-lucy-show-lucy-buys-a-boat/The%20Lucy%20Show%20-%20My%20Fair%20Lucy.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Lucy_Show_Main_Street/Lucy_MelTorme_512kb.mp4"
                ),
                Episode(
                    id = "ep_lucy_2",
                    seriesId = "ser_lucy_show",
                    season = 1,
                    episodeNumber = 2,
                    title = "Lucy y Mel Tormé",
                    description = "Enredos musicales en el Show de Lucy.",
                    durationLabel = "25 min",
                    durationSeconds = 1500L,
                    streamUrl = "https://archive.org/download/Lucy_Show_Main_Street/Lucy_MelTorme_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Beverly_Hillbillies_Ep01_The_Clampetts_Strike_Oil/BH01_The_Clampetts_Strike_Oil_512kb.mp4"
                )
            )
        ),

        // 7. El Show de Andy Griffith
        TvSeries(
            id = "ser_andy_griffith",
            title = "El Show de Andy Griffith",
            genre = SeriesGenre.COMEDY,
            year = 1961,
            ratingLabel = "4.8 • Comedia TV",
            creator = "Mayberry • Serie TV",
            synopsis = "El sheriff Andy Taylor y su ayudante Barney mantienen la calma con humor y calidez en Mayberry.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("Andy-Griffith-Show_Andy-Discovers-America"),
            bannerUrl = archiveImg("Andy_Griffith_The_Bighouse"),
            episodes = listOf(
                Triple("https://archive.org/download/Andy-Griffith-Show_Andy-Discovers-America/AndyGriffithShow_AndyDiscoversAmerica_512kb.mp4", "Andy Descubre América", "25 min"),
                Triple("https://archive.org/download/Andy_Griffith_The_Bighouse/Bighouse_512kb.mp4", "Visitantes en la Comisaría", "25 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_ag_${idx + 1}",
                    seriesId = "ser_andy_griffith",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Episodio completo de El Show de Andy Griffith.",
                    durationLabel = dur,
                    durationSeconds = 1500L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/Bonanza_pd/Bonanza%20s01e19.mp4"
                )
            }
        ),

        // 8. Rocky Jones: Guardián Espacial (Sci-Fi TV)
        TvSeries(
            id = "ser_rocky_jones",
            title = "Rocky Jones: Guardián Espacial",
            genre = SeriesGenre.SCI_FI,
            year = 1954,
            ratingLabel = "4.7 • Sci-Fi",
            creator = "Aventuras Espaciales",
            synopsis = "El capitán Rocky Jones patrulla la galaxia a bordo de la nave Orbit Jet defendiendo planetas aliados de amenazas cósmicas.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("CrashoftheMoons"),
            bannerUrl = archiveImg("MenacefromOuterSpace"),
            episodes = listOf(
                Triple("https://archive.org/download/CrashoftheMoons/CrashoftheMoons_512kb.mp4", "Colisión de las Lunas", "1h 12m"),
                Triple("https://archive.org/download/MenacefromOuterSpace/MenacefromOuterSpace_512kb.mp4", "Amenaza del Espacio Exterior", "1h 15m")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_rj_${idx + 1}",
                    seriesId = "ser_rocky_jones",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Aventura espacial de Rocky Jones.",
                    durationLabel = dur,
                    durationSeconds = 4320L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/FlashGordonS01e07/FlashGordon-s01e01.mp4"
                )
            }
        )
    )
}
