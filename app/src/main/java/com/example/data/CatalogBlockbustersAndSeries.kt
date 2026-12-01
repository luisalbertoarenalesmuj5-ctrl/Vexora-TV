package com.example.data

import com.example.R
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries

object CatalogBlockbustersAndSeries {

    private fun archiveImg(id: String) = "https://archive.org/services/img/$id"

    val extraItems: List<TvSeries> = listOf(
        // 1. Dementia 13 (Subtítulos Español) - Francis Ford Coppola
        TvSeries(
            id = "mov_dementia_13",
            title = "Dementia 13 (Sub. Español)",
            genre = SeriesGenre.HORROR,
            year = 1963,
            ratingLabel = "4.8 • Terror Sub",
            creator = "Francis Ford Coppola • Sub. Español",
            synopsis = "Una viuda ambiciosa viaja a un castillo irlandés para reclamar una herencia, pero la familia guarda un oscuro secreto nocturno.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("Dementia13withSpanishSubtitles"),
            bannerUrl = archiveImg("Dementia13withSpanishSubtitles"),
            episodes = listOf(
                Episode(
                    id = "ep_dem13_1",
                    seriesId = "mov_dementia_13",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (Subtítulos Español)",
                    description = "Thriller de terror gótico dirigido por Francis Ford Coppola con subtítulos en español.",
                    durationLabel = "1h 15m",
                    durationSeconds = 4500L,
                    streamUrl = "https://archive.org/download/Dementia13withSpanishSubtitles/Dementia13_512kb_sub.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Night.Of.The.Living.Dead_1080p/NightOfTheLivingDead_PS3_512kb.mp4"
                )
            )
        ),

        // 2. El Murciélago (1959) - Vincent Price
        TvSeries(
            id = "mov_the_bat",
            title = "El Murciélago (Vincent Price)",
            genre = SeriesGenre.HORROR,
            year = 1959,
            ratingLabel = "4.8 • Suspenso",
            creator = "Vincent Price • Completa",
            synopsis = "Una escritora de misterio alquila una mansión aislada mientras un ladrón y asesino conocido como El Murciélago acecha en la oscuridad.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("The_Bat_Vincent_Price"),
            bannerUrl = archiveImg("The_Bat_Vincent_Price"),
            episodes = listOf(
                Episode(
                    id = "ep_bat_1",
                    seriesId = "mov_the_bat",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1959)",
                    description = "Clásico de terror y misterio protagonizado por Vincent Price y Agnes Moorehead.",
                    durationLabel = "1h 20m",
                    durationSeconds = 4800L,
                    streamUrl = "https://archive.org/download/The_Bat_Vincent_Price/The_Bat_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/House_On_Haunted_Hill.avi/The_House_on_Haunted_Hill_512kb.mp4"
                )
            )
        ),

        // 3. Un Balde de Sangre (1959) - Roger Corman
        TvSeries(
            id = "mov_bucket_of_blood",
            title = "Un Balde de Sangre (1959)",
            genre = SeriesGenre.HORROR,
            year = 1959,
            ratingLabel = "4.7 • Culto",
            creator = "Roger Corman • Completa",
            synopsis = "Un tímido camarero sueña con ser un gran artista bohemio y descubre una inquietante forma de crear esculturas hiperrealistas.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("ABucketofBlood"),
            bannerUrl = archiveImg("ABucketofBlood"),
            episodes = listOf(
                Episode(
                    id = "ep_bob_1",
                    seriesId = "mov_bucket_of_blood",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1959)",
                    description = "Sátira de terror clásico dirigida por Roger Corman.",
                    durationLabel = "1h 06m",
                    durationSeconds = 3960L,
                    streamUrl = "https://archive.org/download/ABucketofBlood/Bucket_1959_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/the-little-shop-of-horrors-1960/The%20Little%20Shop%20of%20Horrors%20%281960%29.mp4"
                )
            )
        ),

        // 4. La Mujer Avispa (1959)
        TvSeries(
            id = "mov_wasp_woman",
            title = "La Mujer Avispa (1959)",
            genre = SeriesGenre.HORROR,
            year = 1959,
            ratingLabel = "4.6 • Sci-Fi Terror",
            creator = "Roger Corman • Completa",
            synopsis = "La dueña de una firma de cosméticos prueba un suero experimental de jalea real que promete eterna juventud a un precio aterrador.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("The_Wasp_Women"),
            bannerUrl = archiveImg("The_Wasp_Women"),
            episodes = listOf(
                Episode(
                    id = "ep_ww_1",
                    seriesId = "mov_wasp_woman",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1959)",
                    description = "Clásico de terror y ciencia ficción de los años 50 en dominio público.",
                    durationLabel = "1h 13m",
                    durationSeconds = 4380L,
                    streamUrl = "https://archive.org/download/The_Wasp_Women/The_Wasp_Women_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/CarnivalofSouls/CarnivalOfSouls_512kb.mp4"
                )
            )
        ),

        // 5. El Murciélago Vampiro (1933)
        TvSeries(
            id = "mov_vampire_bat",
            title = "El Murciélago Vampiro (1933)",
            genre = SeriesGenre.HORROR,
            year = 1933,
            ratingLabel = "4.7 • Gótico",
            creator = "Fay Wray & Lionel Atwill",
            synopsis = "Un pequeño pueblo europeo sufre ataques nocturnos inexplicables mientras un científico realiza experimentos ocultos.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("TheVampireBat1933"),
            bannerUrl = archiveImg("TheVampireBat1933"),
            episodes = listOf(
                Episode(
                    id = "ep_vb_1",
                    seriesId = "mov_vampire_bat",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1933)",
                    description = "Clásico gótico de misterio y vampiros con Fay Wray y Melvyn Douglas.",
                    durationLabel = "1h 05m",
                    durationSeconds = 3900L,
                    streamUrl = "https://archive.org/download/TheVampireBat1933/the-vampire-bat-1933_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/white_zombie/white_zombie_512kb.mp4"
                )
            )
        ),

        // 6. Marea Nocturna (1961) - Dennis Hopper
        TvSeries(
            id = "mov_night_tide",
            title = "Marea Nocturna (Dennis Hopper)",
            genre = SeriesGenre.HORROR,
            year = 1961,
            ratingLabel = "4.8 • Misterio",
            creator = "Curtis Harrington • Completa",
            synopsis = "Un joven marinero se enamora de una misteriosa artista de feria que cree descender de criaturas marinas legendarias.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("NightTide1961"),
            bannerUrl = archiveImg("NightTide1961"),
            episodes = listOf(
                Episode(
                    id = "ep_nt_1",
                    seriesId = "mov_night_tide",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1961)",
                    description = "Atmosférico thriller sobrenatural protagonizado por un joven Dennis Hopper.",
                    durationLabel = "1h 24m",
                    durationSeconds = 5040L,
                    streamUrl = "https://archive.org/download/NightTide1961/NightTide1961_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/CarnivalofSouls/CarnivalOfSouls_512kb.mp4"
                )
            )
        ),

        // 7. El Cráneo Aullante (1958)
        TvSeries(
            id = "mov_screaming_skull",
            title = "El Cráneo Aullante (1958)",
            genre = SeriesGenre.HORROR,
            year = 1958,
            ratingLabel = "4.6 • Fantasmas",
            creator = "Terror Gótico • Completa",
            synopsis = "Una mujer recién casada llega a la mansión de su esposo y comienza a escuchar pasos y visiones fantasmales entre las sombras.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("TheScreamingSkull1958"),
            bannerUrl = archiveImg("TheScreamingSkull1958"),
            episodes = listOf(
                Episode(
                    id = "ep_ss_1",
                    seriesId = "mov_screaming_skull",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1958)",
                    description = "Clásico de casas embrujadas y suspenso psicológico de los años 50.",
                    durationLabel = "1h 08m",
                    durationSeconds = 4080L,
                    streamUrl = "https://archive.org/download/TheScreamingSkull1958/The-Screaming-Skull_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/House_On_Haunted_Hill.avi/The_House_on_Haunted_Hill_512kb.mp4"
                )
            )
        ),

        // 8. Criaturas del Pantano (1959)
        TvSeries(
            id = "mov_giant_leeches",
            title = "Criaturas del Pantano (1959)",
            genre = SeriesGenre.HORROR,
            year = 1959,
            ratingLabel = "4.5 • Monstruos",
            creator = "Cine Drive-In • Completa",
            synopsis = "El guarda forestal de los Everglades investiga misteriosas desapariciones en unas cuevas submarinas infestadas por criaturas gigantes.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("AttackOfTheGiantLeeches"),
            bannerUrl = archiveImg("AttackOfTheGiantLeeches"),
            episodes = listOf(
                Episode(
                    id = "ep_gl_1",
                    seriesId = "mov_giant_leeches",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1959)",
                    description = "Película clásica de monstruos de autocinema en dominio público.",
                    durationLabel = "1h 02m",
                    durationSeconds = 3720L,
                    streamUrl = "https://archive.org/download/AttackOfTheGiantLeeches/AttackOfTheGiantLeeches_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/TheGiantGilaMonster/The_Giant_Gila_Monster.mp4"
                )
            )
        ),

        // 9. El Hombre Indestructible (1956) - Lon Chaney Jr.
        TvSeries(
            id = "mov_indestructible_man",
            title = "El Hombre Indestructible (1956)",
            genre = SeriesGenre.HORROR,
            year = 1956,
            ratingLabel = "4.6 • Sci-Fi Terror",
            creator = "Lon Chaney Jr. • Completa",
            synopsis = "Tras un experimento eléctrico fallido, un hombre adquiere una fuerza sobrehumana e invulnerabilidad total para ajustar cuentas.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("indestructible_man"),
            bannerUrl = archiveImg("indestructible_man"),
            episodes = listOf(
                Episode(
                    id = "ep_im_1",
                    seriesId = "mov_indestructible_man",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1956)",
                    description = "Clásico de terror y ciencia ficción protagonizado por Lon Chaney Jr.",
                    durationLabel = "1h 10m",
                    durationSeconds = 4200L,
                    streamUrl = "https://archive.org/download/indestructible_man/indestructible_man_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/the-last-man-on-earth-1964/The%20last%20man%20on%20earth%20%281964%29.mp4"
                )
            )
        ),

        // 10. Atormentado (1960)
        TvSeries(
            id = "mov_tormented",
            title = "Atormentado: Misterio en el Faro",
            genre = SeriesGenre.HORROR,
            year = 1960,
            ratingLabel = "4.7 • Suspenso",
            creator = "Bert I. Gordon • Completa",
            synopsis = "Un pianista de jazz vive perseguido por remordimientos y apariciones junto a un solitario faro costero antes de su boda.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("tormented"),
            bannerUrl = archiveImg("tormented"),
            episodes = listOf(
                Episode(
                    id = "ep_tor_1",
                    seriesId = "mov_tormented",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1960)",
                    description = "Thriller sobrenatural de misterio dirigido por Bert I. Gordon.",
                    durationLabel = "1h 15m",
                    durationSeconds = 4500L,
                    streamUrl = "https://archive.org/download/tormented/tormented_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/CarnivalofSouls/CarnivalOfSouls_512kb.mp4"
                )
            )
        ),

        // 11. Juan Nadie / Meet John Doe (Gary Cooper, 1941)
        TvSeries(
            id = "mov_meet_john_doe",
            title = "Juan Nadie (Gary Cooper, 1941)",
            genre = SeriesGenre.MOVIES,
            year = 1941,
            ratingLabel = "4.9 • Frank Capra",
            creator = "Frank Capra • Completa",
            synopsis = "Una periodista inventa una carta de protesta firmada por un ciudadano común y contrata a un vagabundo que desata un fenómeno nacional.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("meet_john_doe"),
            bannerUrl = archiveImg("meet_john_doe"),
            episodes = listOf(
                Episode(
                    id = "ep_mjd_1",
                    seriesId = "mov_meet_john_doe",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1941)",
                    description = "Obra maestra de Frank Capra protagonizada por Gary Cooper y Barbara Stanwyck.",
                    durationLabel = "2h 02m",
                    durationSeconds = 7320L,
                    streamUrl = "https://archive.org/download/meet_john_doe/meet_john_doe_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/his_girl_friday/his_girl_friday_512kb.mp4"
                )
            )
        ),

        // 12. Bodas Reales / Royal Wedding (Fred Astaire, 1951)
        TvSeries(
            id = "mov_royal_wedding",
            title = "Bodas Reales (Fred Astaire)",
            genre = SeriesGenre.MOVIES,
            year = 1951,
            ratingLabel = "4.8 • Musical",
            creator = "Stanley Donen • Color",
            synopsis = "Dos hermanos bailarines viajan a Londres para actuar durante la boda real mientras ambos encuentran el amor.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("royal_wedding"),
            bannerUrl = archiveImg("royal_wedding"),
            episodes = listOf(
                Episode(
                    id = "ep_rw_1",
                    seriesId = "mov_royal_wedding",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1951)",
                    description = "Musical clásico con Fred Astaire y Jane Powell.",
                    durationLabel = "1h 33m",
                    durationSeconds = 5580L,
                    streamUrl = "https://archive.org/download/royal_wedding/royal_wedding_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/JungleBook/Jungle_Book_512kb.mp4"
                )
            )
        ),

        // 13. África Grita (Abbott & Costello, 1949)
        TvSeries(
            id = "mov_africa_screams",
            title = "África Grita (Abbott & Costello)",
            genre = SeriesGenre.MOVIES,
            year = 1949,
            ratingLabel = "4.7 • Aventura Cómica",
            creator = "Abbott & Costello • Completa",
            synopsis = "Un vendedor de libros se hace pasar por explorador experto y termina guiando un safari caótico en busca de diamantes.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("AfricaScreams"),
            bannerUrl = archiveImg("AfricaScreams"),
            episodes = listOf(
                Episode(
                    id = "ep_as_1",
                    seriesId = "mov_africa_screams",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1949)",
                    description = "Comedia clásica de aventuras con Bud Abbott y Lou Costello.",
                    durationLabel = "1h 19m",
                    durationSeconds = 4740L,
                    streamUrl = "https://archive.org/download/AfricaScreams/Africa_Screams_512kb.mp4",
                    fallbackStreamUrl = "https://archive.org/download/charlie_chaplin_film_fest/charlie_chaplin_film_fest_512kb.mp4"
                )
            )
        ),

        // 14. Billy the Kid: Trilogía del Oeste (3 películas)
        TvSeries(
            id = "mov_billy_the_kid",
            title = "Billy the Kid: Trilogía Oeste",
            genre = SeriesGenre.MOVIES,
            year = 1942,
            ratingLabel = "4.7 • Western",
            creator = "Cine del Oeste • 3 Películas",
            synopsis = "Tres películas clásicas completas llenas de duelos, cabalgatas y justicia en el lejano Oeste.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("BillytheKidReturns"),
            bannerUrl = archiveImg("Billy_the_Kid_-_Trapped"),
            episodes = listOf(
                Triple("https://archive.org/download/BillytheKidReturns/BillytheKidReturns_512kb.mp4", "El Regreso de Billy the Kid (1938)", "58 min"),
                Triple("https://archive.org/download/Billy_the_Kid_-_Trapped/Billy_the_Kid_-_Trapped_512kb.mp4", "Billy the Kid Atrapado (1942)", "59 min"),
                Triple("https://archive.org/download/BillytheKidinTexas/BillytheKidinTexas_512kb.mp4", "Billy the Kid en Texas (1940)", "55 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_btk_${idx + 1}",
                    seriesId = "mov_billy_the_kid",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Película western clásica completa en dominio público.",
                    durationLabel = dur,
                    durationSeconds = 3480L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/meet_john_doe/meet_john_doe_512kb.mp4"
                )
            }
        ),

        // 15. Los Beverly Ricos (The Beverly Hillbillies - 6 episodios)
        TvSeries(
            id = "ser_beverly_hillbillies",
            title = "Los Beverly Ricos (Serie TV)",
            genre = SeriesGenre.COMEDY,
            year = 1962,
            ratingLabel = "4.9 • Comedia TV",
            creator = "Dominio Público • 6 Episodios",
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
                    description = "Episodio completo de la mítica serie Los Beverly Ricos.",
                    durationLabel = dur,
                    durationSeconds = 1500L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/his_girl_friday/his_girl_friday_512kb.mp4"
                )
            }
        ),

        // 16. El Show de Lucy (The Lucy Show - con expansión hasta 50 episodios reales)
        TvSeries(
            id = "ser_lucy_show",
            title = "El Show de Lucy (Serie TV)",
            genre = SeriesGenre.COMEDY,
            year = 1962,
            ratingLabel = "4.9 • Lucille Ball",
            creator = "Archive.org • Serie Clásica",
            synopsis = "Lucille Ball y Vivian Vance protagonizan divertidos enredos cotidianos en una de las comedias más queridas de la televisión.",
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

        // 17. El Show de Andy Griffith
        TvSeries(
            id = "ser_andy_griffith",
            title = "El Show de Andy Griffith",
            genre = SeriesGenre.CLASSICS,
            year = 1961,
            ratingLabel = "4.8 • Clásico TV",
            creator = "Mayberry • Dominio Público",
            synopsis = "El sheriff Andy Taylor y su ayudante Barney mantienen la calma con humor y calidez en el pintoresco pueblo de Mayberry.",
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
                    description = "Episodio completo de El Show de Andy Griffith en dominio público.",
                    durationLabel = dur,
                    durationSeconds = 1500L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/Bonanza_pd/Bonanza%20s01e19.mp4"
                )
            }
        ),

        // 18. Rocky Jones: Guardián Espacial (Sci-Fi TV)
        TvSeries(
            id = "ser_rocky_jones",
            title = "Rocky Jones: Guardián Espacial",
            genre = SeriesGenre.SCI_FI,
            year = 1954,
            ratingLabel = "4.7 • Sci-Fi Retro",
            creator = "Aventuras Espaciales • PD",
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
                    description = "Aventura espacial clásica de Rocky Jones en dominio público.",
                    durationLabel = dur,
                    durationSeconds = 4320L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/FlashGordonS01e07/FlashGordon-s01e01.mp4"
                )
            }
        )
    )
}
