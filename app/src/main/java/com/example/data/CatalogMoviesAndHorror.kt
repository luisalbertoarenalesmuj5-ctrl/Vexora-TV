package com.example.data

import com.example.R
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries

object CatalogMoviesAndHorror {

    private fun archiveImg(id: String) = "https://archive.org/services/img/$id"

    val extraItems: List<TvSeries> = listOf(
        // 1. Maratón Terror Moderno y Zombis (6 películas completas verificadas post-1973)
        TvSeries(
            id = "mov_terror_maraton",
            title = "Maratón Terror y Zombis",
            genre = SeriesGenre.HORROR,
            year = 2016,
            ratingLabel = "4.9 • Terror",
            creator = "Cine Abierto • 6 Películas",
            synopsis = "Seis películas completas de terror contemporáneo y suspenso: brotes zombis, casas malditas, vampiros y pesadillas nocturnas.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("Decay2012-TheLhcZombieFilmfullFilm"),
            bannerUrl = archiveImg("Dominique_638"),
            episodes = listOf(
                Triple("https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_720p.mp4", "Decay: Infección Zombi (2012)", "1h 16m"),
                Triple("https://archive.org/download/LACASADELMAL2016/LA%20CASA%20DEL%20MAL%20%282016%29.mp4", "La Casa del Mal (Español, 2016)", "11 min"),
                Triple("https://archive.org/download/Dominique_638/DominiqueIsDead1978.mp4", "Dominique: Apariciones (1978)", "1h 35m"),
                Triple("https://archive.org/download/HorrorExpresswithSpanishSubtitles/horror_express_subs.mp4", "Pánico en el Expreso (Sub. ES)", "1h 27m"),
                Triple("https://archive.org/download/EndoftheWorld/EndoftheWorld.mp4", "El Fin del Mundo (Terror Sci-Fi)", "1h 26m"),
                Triple("https://archive.org/download/TrackoftheMoonBeast/Track_of_the_Moon_Beast.mp4", "La Bestia Lunar (1976)", "1h 21m")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_tmr_${idx + 1}",
                    seriesId = "mov_terror_maraton",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Película completa de terror y suspenso en licencia abierta.",
                    durationLabel = dur,
                    durationSeconds = 4800L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_Low.mp4"
                )
            }
        ),

        // 2. La Casa del Mal (2016 - Español)
        TvSeries(
            id = "mov_la_casa_del_mal",
            title = "La Casa del Mal (Español, 2016)",
            genre = SeriesGenre.HORROR,
            year = 2016,
            ratingLabel = "4.9 • Español",
            creator = "Cine Terror Español • CC",
            synopsis = "Una noche de pesadilla dentro de una vivienda aislada donde presencias vampíricas acechan desde la oscuridad. Audio en español.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("LACASADELMAL2016"),
            bannerUrl = archiveImg("LACASADELMAL2016"),
            episodes = listOf(
                Episode(
                    id = "ep_cdm_1",
                    seriesId = "mov_la_casa_del_mal",
                    season = 1,
                    episodeNumber = 1,
                    title = "La Casa del Mal (Audio Español)",
                    description = "Cortometraje de terror y vampiros producido en español bajo licencia Creative Commons.",
                    durationLabel = "11 min",
                    durationSeconds = 633L,
                    streamUrl = "https://archive.org/download/LACASADELMAL2016/LA%20CASA%20DEL%20MAL%20%282016%29.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_720p.mp4"
                )
            )
        ),

        // 3. Dominique (1978) - Mansión Embrujada y Suspenso
        TvSeries(
            id = "mov_dominique_terror",
            title = "Dominique: Mansión Maldita",
            genre = SeriesGenre.HORROR,
            year = 1978,
            ratingLabel = "4.8 • Sobrenatural",
            creator = "Terror Psicológico • Completa",
            synopsis = "Un hombre atormenta a su esposa hasta llevarla al límite, pero tras su muerte comienza a escuchar su voz y pasos por toda la mansión.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("Dominique_638"),
            bannerUrl = archiveImg("Dominique_638"),
            episodes = listOf(
                Episode(
                    id = "ep_dom_1",
                    seriesId = "mov_dominique_terror",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1978)",
                    description = "Thriller sobrenatural de casas embrujadas y terror psicológico.",
                    durationLabel = "1h 35m",
                    durationSeconds = 5701L,
                    streamUrl = "https://archive.org/download/Dominique_638/DominiqueIsDead1978.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Dominique_638/DominiqueIsDead1978_512kb.mp4"
                )
            )
        ),

        // 4. Asesinato en el Vuelo 502 (1975)
        TvSeries(
            id = "mov_murder_flight_502",
            title = "Pánico en el Vuelo 502",
            genre = SeriesGenre.THRILLER,
            year = 1975,
            ratingLabel = "4.8 • Suspenso",
            creator = "Thriller Aéreo • CC-BY",
            synopsis = "A bordo de un avión rumbo a Londres aparece una nota que anuncia múltiples asesinatos antes del aterrizaje.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("MurderOnFlight502"),
            bannerUrl = archiveImg("MurderOnFlight502"),
            episodes = listOf(
                Episode(
                    id = "ep_mf502_1",
                    seriesId = "mov_murder_flight_502",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (HD)",
                    description = "Película completa de suspenso e intriga aérea con licencia abierta.",
                    durationLabel = "1h 36m",
                    durationSeconds = 5797L,
                    streamUrl = "https://archive.org/download/MurderOnFlight502/MurderOnFlight502.mp4",
                    fallbackStreamUrl = "https://archive.org/download/MurderOnFlight502/MurderOnFlight502_512kb.mp4"
                )
            )
        ),

        // 5. El Fin del Mundo (1977) - Terror Sci-Fi
        TvSeries(
            id = "mov_end_of_the_world",
            title = "El Fin del Mundo: Amenaza Oculta",
            genre = SeriesGenre.HORROR,
            year = 1977,
            ratingLabel = "4.7 • Sci-Fi Terror",
            creator = "Christopher Lee • Completa",
            synopsis = "Un científico intercepta señales extrañas del espacio y descubre un convento aislado que esconde una conspiración mortal.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("EndoftheWorld"),
            bannerUrl = archiveImg("EndoftheWorld"),
            episodes = listOf(
                Episode(
                    id = "ep_eotw_1",
                    seriesId = "mov_end_of_the_world",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa",
                    description = "Terror y ciencia ficción protagonizado por Christopher Lee.",
                    durationLabel = "1h 26m",
                    durationSeconds = 5174L,
                    streamUrl = "https://archive.org/download/EndoftheWorld/EndoftheWorld.mp4",
                    fallbackStreamUrl = "https://archive.org/download/EndoftheWorld/EndoftheWorld_512kb.mp4"
                )
            )
        ),

        // 6. El Síndrome Lázaro (1978) - Thriller Médico
        TvSeries(
            id = "mov_lazarus_syndrome",
            title = "El Síndrome Lázaro",
            genre = SeriesGenre.THRILLER,
            year = 1978,
            ratingLabel = "4.7 • Suspenso",
            creator = "Thriller Médico • Completa",
            synopsis = "Un cardiólogo sufre un atentado y queda hospitalizado en la clínica que dirige, descubriendo una red oculta de crímenes.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("TheLazarusSyndrome"),
            bannerUrl = archiveImg("TheLazarusSyndrome"),
            episodes = listOf(
                Episode(
                    id = "ep_laz_1",
                    seriesId = "mov_lazarus_syndrome",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa",
                    description = "Largometraje de suspenso médico y conspiración en licencia abierta.",
                    durationLabel = "1h 12m",
                    durationSeconds = 4336L,
                    streamUrl = "https://archive.org/download/TheLazarusSyndrome/TheLazarusSyndrome.mp4",
                    fallbackStreamUrl = "https://archive.org/download/TheLazarusSyndrome/TheLazarusSyndrome_512kb.mp4"
                )
            )
        ),

        // 7. Furia Mortal (Death Rage, 1976)
        TvSeries(
            id = "mov_death_rage",
            title = "Furia Mortal (Death Rage)",
            genre = SeriesGenre.THRILLER,
            year = 1976,
            ratingLabel = "4.7 • Acción Thriller",
            creator = "Yul Brynner • Completa",
            synopsis = "Un exagente retirado recibe un encargo arriesgado en Nápoles sin saber que se trata de una trampa mortal.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("DeathRage"),
            bannerUrl = archiveImg("DeathRage"),
            episodes = listOf(
                Episode(
                    id = "ep_death_rage_1",
                    seriesId = "mov_death_rage",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa",
                    description = "Thriller de acción y suspenso en licencia abierta.",
                    durationLabel = "1h 25m",
                    durationSeconds = 5099L,
                    streamUrl = "https://archive.org/download/DeathRage/DeathRage.mp4",
                    fallbackStreamUrl = "https://archive.org/download/DeathRage/DeathRage_512kb.mp4"
                )
            )
        ),

        // 8. La Bestia Lunar (Track of the Moon Beast, 1976)
        TvSeries(
            id = "mov_moon_beast",
            title = "La Bestia Lunar",
            genre = SeriesGenre.HORROR,
            year = 1976,
            ratingLabel = "4.6 • Criaturas",
            creator = "Terror Sci-Fi • Completa",
            synopsis = "Tras una lluvia de meteoritos en el desierto, un investigador se transforma cada luna llena en una criatura reptiliana imparable.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("TrackoftheMoonBeast"),
            bannerUrl = archiveImg("TrackoftheMoonBeast"),
            episodes = listOf(
                Episode(
                    id = "ep_mb_1",
                    seriesId = "mov_moon_beast",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa",
                    description = "Terror de monstruos y mutaciones de acceso abierto.",
                    durationLabel = "1h 21m",
                    durationSeconds = 4853L,
                    streamUrl = "https://archive.org/download/TrackoftheMoonBeast/Track_of_the_Moon_Beast.mp4",
                    fallbackStreamUrl = "https://archive.org/download/TrackoftheMoonBeast/Track_of_the_Moon_Beast_512kb.mp4"
                )
            )
        ),

        // 9. Antología Terror Indie Moderno (5 títulos 1991–2016)
        TvSeries(
            id = "mov_indie_terror_moderno",
            title = "Antología Terror Moderno (CC)",
            genre = SeriesGenre.HORROR,
            year = 2016,
            ratingLabel = "4.8 • Terror Indie",
            creator = "Creative Commons • 5 Historias",
            synopsis = "Cinco historias modernas de terror y humor oscuro: zombis, fantasmas de feria, apariciones nocturnas y rituales inquietantes.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_cyber,
            posterUrl = archiveImg("phantomjuggler50"),
            bannerUrl = archiveImg("What_To_Do_In_A_Zombie_Attack"),
            episodes = listOf(
                Triple("https://archive.org/download/phantomjuggler50/phantomjuggler50.mp4", "El Malabarista Fantasma del Muelle (2016)", "9 min"),
                Triple("https://archive.org/download/What_To_Do_In_A_Zombie_Attack/What_To_Do_In_A_Zombie_Attack_Original_512kb.mp4", "Manual de Supervivencia Zombi (2006)", "15 min"),
                Triple("https://archive.org/download/TheStainRimminenRoche/TheStainNtsc.mp4", "La Mancha Maldita (1991)", "11 min"),
                Triple("https://archive.org/download/TMR/TMR_512kb.mp4", "El Ritual de la Mañana (2001)", "8 min"),
                Triple("https://archive.org/download/Draculas_Prisoner/DraculasPrisoner_512kb.mp4", "El Prisionero de Drácula (2006)", "8 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_itm_${idx + 1}",
                    seriesId = "mov_indie_terror_moderno",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Historia moderna de terror bajo licencia Creative Commons.",
                    durationLabel = dur,
                    durationSeconds = 600L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_720p.mp4"
                )
            }
        ),

        // 10. Dead Man Drinking (2008) - Comedia Negra & Horror
        TvSeries(
            id = "mov_dead_man_drinking",
            title = "Dead Man Drinking (2008)",
            genre = SeriesGenre.MOVIES,
            year = 2008,
            ratingLabel = "4.7 • Cine Indie HD",
            creator = "Cine Independiente • CC",
            synopsis = "Tras una noche de excesos y retos extremos, un grupo de amigos enfrenta consecuencias sobrenaturales en un pueblo apartado.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("DeadManDrinking"),
            bannerUrl = archiveImg("DeadManDrinking"),
            episodes = listOf(
                Episode(
                    id = "ep_dmd_1",
                    seriesId = "mov_dead_man_drinking",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa HD (2008)",
                    description = "Largometraje independiente contemporáneo bajo licencia Creative Commons.",
                    durationLabel = "1h 28m",
                    durationSeconds = 5306L,
                    streamUrl = "https://archive.org/download/DeadManDrinking/DeadManDrinking-720p.mp4",
                    fallbackStreamUrl = "https://archive.org/download/DeadManDrinking/DeadManDrinking.mp4"
                )
            )
        ),

        // 11. Sita Canta el Blues (2008) - Cine Animado Abierto
        TvSeries(
            id = "mov_sita_blues_2008",
            title = "Sita Canta el Blues (2008)",
            genre = SeriesGenre.MOVIES,
            year = 2008,
            ratingLabel = "4.9 • Animación HD",
            creator = "Nina Paley • CC-BY-SA",
            synopsis = "Premiado largometraje animado que entrelaza relatos mitológicos, animación moderna y música jazz en una historia inolvidable.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("Sita_Sings_the_Blues"),
            bannerUrl = archiveImg("Sita_Sings_the_Blues"),
            episodes = listOf(
                Episode(
                    id = "ep_sita_1",
                    seriesId = "mov_sita_blues_2008",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (2008)",
                    description = "Largometraje animado completo bajo licencia abierta Creative Commons.",
                    durationLabel = "1h 22m",
                    durationSeconds = 4920L,
                    streamUrl = "https://archive.org/download/Sita_Sings_the_Blues/Sita_Sings_the_Blues.mp4",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                )
            )
        ),

        // 12. Drácula: Despertar Nocturno (3 cortos 2006)
        TvSeries(
            id = "mov_dracula_trilogia_2006",
            title = "Crónicas de Drácula (2006)",
            genre = SeriesGenre.HORROR,
            year = 2006,
            ratingLabel = "4.7 • Vampiros",
            creator = "Cine Abierto • 3 Capítulos",
            synopsis = "Tres capítulos modernos de horror vampírico basados en los relatos más oscuros alrededor del Castillo de Drácula.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("Draculas_Guest"),
            bannerUrl = archiveImg("Draculas_Prisoner"),
            episodes = listOf(
                Triple("https://archive.org/download/Draculas_Guest/DraculasGuest_512kb.mp4", "El Huésped de Drácula (2006)", "8 min"),
                Triple("https://archive.org/download/Draculas_Prisoner/DraculasPrisoner_512kb.mp4", "El Prisionero de Drácula (2006)", "8 min"),
                Triple("https://archive.org/download/Draculas_Message/DraculasMessage_512kb.mp4", "El Mensaje de Drácula (2006)", "3 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_drc_${idx + 1}",
                    seriesId = "mov_dracula_trilogia_2006",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Producción independiente de horror vampírico bajo licencia abierta.",
                    durationLabel = dur,
                    durationSeconds = 450L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/LACASADELMAL2016/LA%20CASA%20DEL%20MAL%20%282016%29.mp4"
                )
            }
        ),

        // 13. El Mal Eterno (Eternal Evil, 1985)
        TvSeries(
            id = "mov_eternal_evil_1985",
            title = "El Mal Eterno (Eternal Evil, 1985)",
            genre = SeriesGenre.HORROR,
            year = 1985,
            ratingLabel = "4.8 • Sobrenatural",
            creator = "Terror Años 80 • Completa",
            synopsis = "Un director de comerciales descubre el viaje astral, pero una entidad maligna aprovecha sus sueños para cometer crímenes en su nombre.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("EternalEvil"),
            bannerUrl = archiveImg("EternalEvil"),
            episodes = listOf(
                Episode(
                    id = "ep_ee85_1",
                    seriesId = "mov_eternal_evil_1985",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1985)",
                    description = "Terror sobrenatural de los años 80 en acceso abierto.",
                    durationLabel = "1h 25m",
                    durationSeconds = 5087L,
                    streamUrl = "https://archive.org/download/EternalEvil/EternalEvil.mp4",
                    fallbackStreamUrl = "https://archive.org/download/EternalEvil/EternalEvil_512kb.mp4"
                )
            )
        ),

        // 14. Virus: Día de la Resurrección (1980)
        TvSeries(
            id = "mov_virus_1980",
            title = "Virus: Día de la Resurrección (1980)",
            genre = SeriesGenre.HORROR,
            year = 1980,
            ratingLabel = "4.8 • Pandemia",
            creator = "Terror & Suspenso • 1h 43m",
            synopsis = "Un virus letal escapa de un laboratorio militar y solo un equipo científico en la Antártida intenta sobrevivir al colapso mundial.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("cco_virus"),
            bannerUrl = archiveImg("cco_virus"),
            episodes = listOf(
                Episode(
                    id = "ep_vir80_1",
                    seriesId = "mov_virus_1980",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1980)",
                    description = "Thriller de terror biológico y supervivencia global.",
                    durationLabel = "1h 43m",
                    durationSeconds = 6183L,
                    streamUrl = "https://archive.org/download/cco_virus/ccoPublicDomainVirus.mp4",
                    fallbackStreamUrl = "https://archive.org/download/cco_virus/ccoPublicDomainVirus_512kb.mp4"
                )
            )
        ),

        // 15. Hermanas de la Muerte (Sisters of Death, 1977)
        TvSeries(
            id = "mov_sisters_death_1977",
            title = "Hermanas de la Muerte (1977)",
            genre = SeriesGenre.HORROR,
            year = 1977,
            ratingLabel = "4.7 • Slasher",
            creator = "Terror & Misterio • Completa",
            synopsis = "Siete años después de una trágica novatada universitaria, las antiguas compañeras reciben una invitación a una mansión aislada.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("SistersofDeath"),
            bannerUrl = archiveImg("SistersofDeath"),
            episodes = listOf(
                Episode(
                    id = "ep_sd77_1",
                    seriesId = "mov_sisters_death_1977",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1977)",
                    description = "Slasher y misterio de venganza en acceso abierto.",
                    durationLabel = "1h 27m",
                    durationSeconds = 5233L,
                    streamUrl = "https://archive.org/download/SistersofDeath/SistersofDeath.mp4",
                    fallbackStreamUrl = "https://archive.org/download/SistersofDeath/SistersofDeath_512kb.mp4"
                )
            )
        ),

        // 16. El Demonio (The Demon, 1981)
        TvSeries(
            id = "mov_the_demon_1981",
            title = "El Demonio: Acecho Nocturno (1981)",
            genre = SeriesGenre.HORROR,
            year = 1981,
            ratingLabel = "4.7 • Posesión",
            creator = "Cameron Mitchell • Completa",
            synopsis = "Un investigador con dones psíquicos ayuda a la policía a rastrear a una figura demoníaca que acecha tras el secuestro de una joven.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_cyber,
            posterUrl = archiveImg("TheDemon_201609"),
            bannerUrl = archiveImg("TheDemon_201609"),
            episodes = listOf(
                Episode(
                    id = "ep_td81_1",
                    seriesId = "mov_the_demon_1981",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1981)",
                    description = "Terror sobrenatural y suspenso policíaco de los años 80.",
                    durationLabel = "1h 33m",
                    durationSeconds = 5592L,
                    streamUrl = "https://archive.org/download/TheDemon_201609/The%20Demon.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_720p.mp4"
                )
            )
        ),

        // 17. Monstroid: Terror en Colombia (1980)
        TvSeries(
            id = "mov_monstroid_1980",
            title = "Monstroid: Bestia del Lago (1980)",
            genre = SeriesGenre.HORROR,
            year = 1980,
            ratingLabel = "4.6 • Monstruos",
            creator = "Criaturas • Colombia",
            synopsis = "Una gigantesca criatura emerge desde las profundidades de un lago en Colombia sembrando el pánico en toda la región.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("Monstroid"),
            bannerUrl = archiveImg("Monstroid"),
            countryCode = "co",
            episodes = listOf(
                Episode(
                    id = "ep_mns80_1",
                    seriesId = "mov_monstroid_1980",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1980)",
                    description = "Cine de monstruos y terror ambientado en Colombia.",
                    durationLabel = "1h 21m",
                    durationSeconds = 4868L,
                    streamUrl = "https://archive.org/download/Monstroid/Monstroid.mp4",
                    fallbackStreamUrl = "https://archive.org/download/TrackoftheMoonBeast/Track_of_the_Moon_Beast.mp4"
                )
            )
        ),

        // 18. El Reino de los Caídos (Reign of the Fallen, 2006)
        TvSeries(
            id = "mov_reign_of_fallen_2006",
            title = "El Reino de los Caídos (Zombis, 2006)",
            genre = SeriesGenre.HORROR,
            year = 2006,
            ratingLabel = "4.7 • Zombis CC",
            creator = "Cine Zombi 2006 • CC-BY",
            synopsis = "Un pequeño grupo de sobrevivientes busca refugio en una ciudad devastada mientras los muertos vivientes toman las calles.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_cyber,
            posterUrl = archiveImg("Reign_of_the_Fallen"),
            bannerUrl = archiveImg("Reign_of_the_Fallen"),
            episodes = listOf(
                Episode(
                    id = "ep_rof_1",
                    seriesId = "mov_reign_of_fallen_2006",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (2006)",
                    description = "Terror zombi contemporáneo bajo licencia Creative Commons.",
                    durationLabel = "55 min",
                    durationSeconds = 3318L,
                    streamUrl = "https://archive.org/download/Reign_of_the_Fallen/Reign_of_the_Fallen_h264.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Reign_of_the_Fallen/Reign_of_the_Fallen_h264_512kb.mp4"
                )
            )
        ),

        // 19. Mantén Mi Tumba Abierta (1976)
        TvSeries(
            id = "mov_keep_grave_open_1976",
            title = "Mantén Mi Tumba Abierta (1976)",
            genre = SeriesGenre.HORROR,
            year = 1976,
            ratingLabel = "4.6 • Psicológico",
            creator = "Terror Nocturno • Completa",
            synopsis = "Una mujer atormentada recibe en su mansión aislada a visitantes inesperados sin saber el terrible secreto que esconde el bosque.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("KeepMyGraveOpen_1976"),
            bannerUrl = archiveImg("KeepMyGraveOpen_1976"),
            episodes = listOf(
                Episode(
                    id = "ep_kmgo_1",
                    seriesId = "mov_keep_grave_open_1976",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1976)",
                    description = "Terror psicológico independiente disponible gratis.",
                    durationLabel = "1h 18m",
                    durationSeconds = 4713L,
                    streamUrl = "https://archive.org/download/KeepMyGraveOpen_1976/Keep%20My%20Grave%20Open.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Dominique_638/DominiqueIsDead1978.mp4"
                )
            )
        ),

        // 20. Miércoles Sangriento (Bloody Wednesday, 1987)
        TvSeries(
            id = "mov_bloody_wednesday_1987",
            title = "Miércoles Sangriento (1987)",
            genre = SeriesGenre.HORROR,
            year = 1987,
            ratingLabel = "4.7 • Slasher 80s",
            creator = "Terror Años 80 • Completa",
            synopsis = "Aislado como vigilante en un hotel abandonado, un hombre comienza a perder la noción entre alucinaciones y pesadillas reales.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("BloodyWednesday"),
            bannerUrl = archiveImg("BloodyWednesday"),
            episodes = listOf(
                Episode(
                    id = "ep_bw87_1",
                    seriesId = "mov_bloody_wednesday_1987",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1987)",
                    description = "Terror psicológico y slasher de los años 80.",
                    durationLabel = "1h 36m",
                    durationSeconds = 5768L,
                    streamUrl = "https://archive.org/download/BloodyWednesday/BloodyWednesday.mp4",
                    fallbackStreamUrl = "https://archive.org/download/BloodyWednesday/BloodyWednesday_512kb.mp4"
                )
            )
        )
    )
}
