package com.example.data

import com.example.R
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries

object CatalogMoviesAndHorror {

    private fun archiveImg(id: String) = "https://archive.org/services/img/$id"

    val extraItems: List<TvSeries> = listOf(
        // 1. Maratón Terror Clásico (6 películas completas verificadas)
        TvSeries(
            id = "mov_terror_maraton",
            title = "Maratón Terror Clásico",
            genre = SeriesGenre.HORROR,
            year = 1968,
            ratingLabel = "4.9 • Terror",
            creator = "Cine de Culto • 6 Películas",
            synopsis = "Seis obras maestras imprescindibles del cine de terror clásico: zombis, mansiones embrujadas y suspenso sobrenatural.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("Night.Of.The.Living.Dead_1080p"),
            bannerUrl = archiveImg("house_on_haunted_hill_ipod"),
            episodes = listOf(
                Triple("https://archive.org/download/Night.Of.The.Living.Dead_1080p/NightOfTheLivingDead_PS3_512kb.mp4", "La Noche de los Muertos Vivientes (1968)", "1h 36m"),
                Triple("https://archive.org/download/the-last-man-on-earth-1964/The%20last%20man%20on%20earth%20%281964%29.mp4", "El Último Hombre sobre la Tierra (1964)", "1h 26m"),
                Triple("https://archive.org/download/House_On_Haunted_Hill.avi/The_House_on_Haunted_Hill_512kb.mp4", "La Mansión de los Horrores (1959)", "1h 15m"),
                Triple("https://archive.org/download/CarnivalofSouls/CarnivalOfSouls_512kb.mp4", "El Carnaval de las Almas (1962)", "1h 18m"),
                Triple("https://archive.org/download/TheTerror/TheTerror_512kb.mp4", "El Terror (Boris Karloff, 1963)", "1h 21m"),
                Triple("https://archive.org/download/white_zombie/white_zombie_512kb.mp4", "Zombi Blanco (Bela Lugosi, 1932)", "1h 07m")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_tmr_${idx + 1}",
                    seriesId = "mov_terror_maraton",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Película completa de terror clásico en dominio público.",
                    durationLabel = dur,
                    durationSeconds = 5100L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/house_on_haunted_hill_ipod/house_on_haunted_hill.mp4"
                )
            }
        ),

        // 2. La Noche de los Muertos Vivientes (1968)
        TvSeries(
            id = "mov_night_living_dead",
            title = "La Noche de los Muertos Vivientes",
            genre = SeriesGenre.HORROR,
            year = 1968,
            ratingLabel = "4.9 • Romero",
            creator = "George A. Romero • Completa",
            synopsis = "Un grupo de desconocidos queda atrapado en una granja de Pensilvania mientras el país entero sufre un brote inexplicable.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("Night.Of.The.Living.Dead_1080p"),
            bannerUrl = archiveImg("Night.Of.The.Living.Dead_1080p"),
            episodes = listOf(
                Episode(
                    id = "ep_nld_1",
                    seriesId = "mov_night_living_dead",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1968)",
                    description = "El clásico fundador del cine moderno de zombis dirigido por George A. Romero.",
                    durationLabel = "1h 36m",
                    durationSeconds = 5760L,
                    streamUrl = "https://archive.org/download/Night.Of.The.Living.Dead_1080p/NightOfTheLivingDead_PS3_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/CarnivalofSouls/CarnivalOfSouls_512kb.mp4"
                )
            )
        ),

        // 3. El Último Hombre sobre la Tierra (1964)
        TvSeries(
            id = "mov_last_man_earth",
            title = "El Último Hombre sobre la Tierra",
            genre = SeriesGenre.HORROR,
            year = 1964,
            ratingLabel = "4.8 • Vincent Price",
            creator = "Clásico Apocalíptico • Completa",
            synopsis = "El Dr. Robert Morgan es el único sobreviviente inmune a una plaga mundial y lucha por resistir cada noche.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("the-last-man-on-earth-1964"),
            bannerUrl = archiveImg("the-last-man-on-earth-1964"),
            episodes = listOf(
                Episode(
                    id = "ep_lme_1",
                    seriesId = "mov_last_man_earth",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1964)",
                    description = "Primera adaptación de la novela Soy Leyenda protagonizada por Vincent Price.",
                    durationLabel = "1h 26m",
                    durationSeconds = 5160L,
                    streamUrl = "https://archive.org/download/the-last-man-on-earth-1964/The%20last%20man%20on%20earth%20%281964%29.mp4",
                    fallbackStreamUrl = "https://archive.org/download/House_On_Haunted_Hill.avi/The_House_on_Haunted_Hill_512kb.mp4"
                )
            )
        ),

        // 4. La Mansión de los Horrores (1959)
        TvSeries(
            id = "mov_haunted_hill",
            title = "La Mansión de los Horrores",
            genre = SeriesGenre.HORROR,
            year = 1959,
            ratingLabel = "4.8 • Terror",
            creator = "William Castle & Vincent Price",
            synopsis = "Un excéntrico millonario ofrece diez mil dólares a quien logre sobrevivir una noche encerrado en una mansión embrujada.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("House_On_Haunted_Hill.avi"),
            bannerUrl = archiveImg("house_on_haunted_hill_ipod"),
            episodes = listOf(
                Episode(
                    id = "ep_hhh_1",
                    seriesId = "mov_haunted_hill",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1959)",
                    description = "Clásico de terror y misterio protagonizado por Vincent Price.",
                    durationLabel = "1h 15m",
                    durationSeconds = 4500L,
                    streamUrl = "https://archive.org/download/House_On_Haunted_Hill.avi/The_House_on_Haunted_Hill_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/house_on_haunted_hill_ipod/house_on_haunted_hill.mp4"
                )
            )
        ),

        // 5. La Tiendita de los Horrores (1960)
        TvSeries(
            id = "mov_little_shop",
            title = "La Tiendita de los Horrores",
            genre = SeriesGenre.HORROR,
            year = 1960,
            ratingLabel = "4.7 • Comedia Terror",
            creator = "Roger Corman • Completa",
            synopsis = "Un torpe florista cultiva una extraña planta exótica que crece sin parar y exige atenciones cada vez más insólitas.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("the-little-shop-of-horrors-1960"),
            bannerUrl = archiveImg("the-little-shop-of-horrors-1960"),
            episodes = listOf(
                Episode(
                    id = "ep_lsh_1",
                    seriesId = "mov_little_shop",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1960)",
                    description = "Comedia de terror de culto dirigida por Roger Corman con Jack Nicholson.",
                    durationLabel = "1h 12m",
                    durationSeconds = 4320L,
                    streamUrl = "https://archive.org/download/the-little-shop-of-horrors-1960/The%20Little%20Shop%20of%20Horrors%20%281960%29.mp4",
                    fallbackStreamUrl = "https://archive.org/download/TheTerror/TheTerror_512kb.mp4"
                )
            )
        ),

        // 6. Terror Sci-Fi Retro de los 50 (3 películas)
        TvSeries(
            id = "mov_terror_scifi_50s",
            title = "Monstruos e Invasiones Retro",
            genre = SeriesGenre.HORROR,
            year = 1959,
            ratingLabel = "4.6 • Culto",
            creator = "Cine Drive-In • 3 Películas",
            synopsis = "Triple función de terror juvenil y monstruos gigantes de la época dorada del autocinema.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("TheGiantGilaMonster"),
            bannerUrl = archiveImg("TeenagersFromOuterSpace"),
            episodes = listOf(
                Triple("https://archive.org/download/TheGiantGilaMonster/The_Giant_Gila_Monster.mp4", "El Monstruo Gigante (1959)", "1h 14m"),
                Triple("https://archive.org/download/TeenagersFromOuterSpace/TeenagersFromOuterSpace_512kb.mp4", "Visitantes del Espacio Exterior (1959)", "1h 25m"),
                Triple("https://archive.org/download/TheTerror/TheTerror_512kb.mp4", "El Castillo del Terror (1963)", "1h 21m")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_tsf_${idx + 1}",
                    seriesId = "mov_terror_scifi_50s",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Película retro de monstruos y terror clásico en dominio público.",
                    durationLabel = dur,
                    durationSeconds = 4600L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/CarnivalofSouls/CarnivalOfSouls_512kb.mp4"
                )
            }
        ),

        // 7. Zombi Blanco (1932) & Gótico
        TvSeries(
            id = "mov_white_zombie",
            title = "Zombi Blanco (Bela Lugosi)",
            genre = SeriesGenre.HORROR,
            year = 1932,
            ratingLabel = "4.7 • Clásico",
            creator = "Bela Lugosi • Completa",
            synopsis = "Considerado el primer largometraje de zombis de la historia, protagonizado por el icónico Bela Lugosi.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("white_zombie"),
            bannerUrl = archiveImg("white_zombie"),
            episodes = listOf(
                Episode(
                    id = "ep_wz_1",
                    seriesId = "mov_white_zombie",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1932)",
                    description = "Clásico del terror gótico de los años 30 con Bela Lugosi.",
                    durationLabel = "1h 07m",
                    durationSeconds = 4020L,
                    streamUrl = "https://archive.org/download/white_zombie/white_zombie_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Nosferatu_most_complete_version_93_mins./Nosferatu_1922_Symphony_of_Horror_512kb.mp4"
                )
            )
        ),

        // 8. Cine Noir: Crimen y Suspenso (4 películas buenas)
        TvSeries(
            id = "mov_cine_noir_collection",
            title = "Cine Noir: Obras Maestras",
            genre = SeriesGenre.MOVIES,
            year = 1946,
            ratingLabel = "4.9 • Cine Oro",
            creator = "Orson Welles & Fritz Lang • 4 Películas",
            synopsis = "Cuatro joyas imperdibles del cine negro clásico con Orson Welles, Frank Sinatra, Edward G. Robinson y Fritz Lang.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("the_stranger_1946"),
            bannerUrl = archiveImg("ScarletStreet"),
            episodes = listOf(
                Triple("https://archive.org/download/the_stranger_1946/the_stranger_1946.mp4", "El Extranjero (Orson Welles, 1946)", "1h 35m"),
                Triple("https://archive.org/download/Suddenly_1954/Suddenly_1954.mp4", "De Repente (Frank Sinatra, 1954)", "1h 15m"),
                Triple("https://archive.org/download/ScarletStreet/Scarlet_Street_512kb.mp4", "Calle Escarlata (Fritz Lang, 1945)", "1h 43m"),
                Triple("https://archive.org/download/Detour/Detour_512kb.mp4", "Desvío / Detour (1945)", "1h 08m")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_noir_${idx + 1}",
                    seriesId = "mov_cine_noir_collection",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Largometraje clásico de suspenso y cine negro en dominio público.",
                    durationLabel = dur,
                    durationSeconds = 5400L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/the_39_steps_1935/the_39_steps_1935.mp4"
                )
            }
        ),

        // 9. El Libro de la Selva (1942)
        TvSeries(
            id = "mov_jungle_book",
            title = "El Libro de la Selva (1942)",
            genre = SeriesGenre.MOVIES,
            year = 1942,
            ratingLabel = "4.8 • Aventura",
            creator = "Zoltan Korda • Technicolor",
            synopsis = "Mowgli crece entre lobos en la selva india y regresa a la aldea humana enfrentando peligros y tesoros ocultos.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("JungleBook"),
            bannerUrl = archiveImg("JungleBook"),
            episodes = listOf(
                Episode(
                    id = "ep_jb_1",
                    seriesId = "mov_jungle_book",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1942)",
                    description = "Adaptación clásica a color de la obra de Rudyard Kipling.",
                    durationLabel = "1h 46m",
                    durationSeconds = 6360L,
                    streamUrl = "https://archive.org/download/JungleBook/Jungle_Book_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/GulliversTravels/gullivers_travels1939.mp4"
                )
            )
        ),

        // 10. Ayuno de Amor / His Girl Friday (1940)
        TvSeries(
            id = "mov_his_girl_friday",
            title = "Ayuno de Amor (Cary Grant)",
            genre = SeriesGenre.MOVIES,
            year = 1940,
            ratingLabel = "4.9 • Comedia",
            creator = "Howard Hawks • Completa",
            synopsis = "Un editor de periódicos intenta impedir que su exesposa y mejor reportera se case de nuevo cubriendo un caso explosivo.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("his_girl_friday"),
            bannerUrl = archiveImg("his_girl_friday"),
            episodes = listOf(
                Episode(
                    id = "ep_hgf_1",
                    seriesId = "mov_his_girl_friday",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1940)",
                    description = "Una de las comedias más rápidas y brillantes de la historia de Hollywood.",
                    durationLabel = "1h 32m",
                    durationSeconds = 5520L,
                    streamUrl = "https://archive.org/download/his_girl_friday/his_girl_friday_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/charlie_chaplin_film_fest/charlie_chaplin_film_fest_512kb.mp4"
                )
            )
        ),

        // 11. Los Viajes de Gulliver (1939) & Sita
        TvSeries(
            id = "mov_gulliver_anim",
            title = "Los Viajes de Gulliver (Animada)",
            genre = SeriesGenre.MOVIES,
            year = 1939,
            ratingLabel = "4.8 • Familiar",
            creator = "Fleischer Studios • 2 Películas",
            synopsis = "Dos largometrajes animados completos: la clásica odisea de Gulliver en Liliput y la premiada joya musical Sita.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("GulliversTravels"),
            bannerUrl = archiveImg("Sita_Sings_the_Blues"),
            episodes = listOf(
                Triple("https://archive.org/download/GulliversTravels/gullivers_travels1939.mp4", "Los Viajes de Gulliver (1939)", "1h 16m"),
                Triple("https://archive.org/download/Sita_Sings_the_Blues/Sita_Sings_the_Blues.mp4", "Sita Canta el Blues (2008)", "1h 22m")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_ga_${idx + 1}",
                    seriesId = "mov_gulliver_anim",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Largometraje animado completo de acceso abierto.",
                    durationLabel = dur,
                    durationSeconds = 4700L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                )
            }
        ),

        // 12. Festival Charlie Chaplin (Largometraje)
        TvSeries(
            id = "mov_chaplin_festival",
            title = "Festival Charlie Chaplin (Película)",
            genre = SeriesGenre.MOVIES,
            year = 1920,
            ratingLabel = "4.9 • Clásico",
            creator = "Charles Chaplin • Completa",
            synopsis = "Largometraje recopilatorio restaurado con los mejores momentos cómicos de Charlot en pantalla grande.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("charlie_chaplin_film_fest"),
            bannerUrl = archiveImg("charlie_chaplin_film_fest"),
            episodes = listOf(
                Episode(
                    id = "ep_ccf_1",
                    seriesId = "mov_chaplin_festival",
                    season = 1,
                    episodeNumber = 1,
                    title = "Festival Completo",
                    description = "Película completa de comedia clásica protagonizada por Charlie Chaplin.",
                    durationLabel = "1h 15m",
                    durationSeconds = 4500L,
                    streamUrl = "https://archive.org/download/charlie_chaplin_film_fest/charlie_chaplin_film_fest_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/TheGeneral_201312/The-General-v2.mp4"
                )
            )
        )
    )
}
