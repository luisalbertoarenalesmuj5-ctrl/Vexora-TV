package com.example.data

import com.example.R
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries

object CatalogMoreSeries {

    private fun archiveImg(id: String) = "https://archive.org/services/img/$id"

    private fun encodePathSegment(raw: String): String =
        java.net.URLEncoder.encode(raw, "UTF-8").replace("+", "%20")

    val moreSeries: List<TvSeries> = listOf(
        // 1. Flash Gordon Serial (12 episodes)
        TvSeries(
            id = "ser_flash_gordon",
            title = "Flash Gordon: Conquista Espacial",
            genre = SeriesGenre.SCI_FI,
            year = 1940,
            ratingLabel = "4.9 • Serial TV",
            creator = "Dominio Público • 12 Episodios",
            synopsis = "Flash Gordon, Dale Arden y el Dr. Zarkov viajan hacia el planeta Mongo para detener la amenaza espacial de Ming el Despiadado.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("FlashGordonS01e07"),
            bannerUrl = archiveImg("FlashGordonS01e07"),
            archiveIdentifier = "FlashGordonS01e07",
            episodes = (1..12).map { num ->
                val padded = num.toString().padStart(2, '0')
                Episode(
                    id = "ep_fg_$num",
                    seriesId = "ser_flash_gordon",
                    season = 1,
                    episodeNumber = num,
                    title = "Capítulo $num: Misión en Mongo",
                    description = "Capítulo completo del serial clásico de aventuras espaciales Flash Gordon.",
                    durationLabel = "20 min",
                    durationSeconds = 1200L,
                    streamUrl = "https://archive.org/download/FlashGordonS01e07/FlashGordon-s01e$padded.mp4",
                    fallbackStreamUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
                )
            }
        ),

        // 2. Superman Clásico 1941 (Fleischer Studios - 5 episodes)
        TvSeries(
            id = "ser_superman_1941",
            title = "Superman Clásico (1941)",
            genre = SeriesGenre.ANIMATION,
            year = 1941,
            ratingLabel = "4.9 • Animación",
            creator = "Fleischer Studios • 5 Episodios",
            synopsis = "La legendaria serie animada original de los años 40 con el Hombre de Acero protegiendo Metrópolis de amenazas científicas.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("superman_1941"),
            bannerUrl = archiveImg("superman_the_mechanical_monsters"),
            episodes = listOf(
                Triple("https://archive.org/download/superman_1941/superman_1941_512kb.mp4", "El Primer Vuelo (1941)", "10 min"),
                Triple("https://archive.org/download/superman_the_mechanical_monsters/superman_the_mechanical_monsters_512kb.mp4", "Los Monstruos Mecánicos", "10 min"),
                Triple("https://archive.org/download/superman_electric_earthquake/superman_electric_earthquake_512kb.mp4", "Terremoto Eléctrico", "9 min"),
                Triple("https://archive.org/download/superman_eleventh_hour/superman_eleventh_hour_512kb.mp4", "La Hora Undécima", "8 min"),
                Triple("https://archive.org/download/superman_the_mad_scientist/Superman-01-The_Mad_Scientist_512kb.mp4", "El Científico Loco", "10 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_sup_${idx + 1}",
                    seriesId = "ser_superman_1941",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Episodio animado clásico de Superman restaurado en dominio público.",
                    durationLabel = dur,
                    durationSeconds = 580L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                )
            }
        ),

        // 3. Dragnet 1951 (15 curated episodes)
        TvSeries(
            id = "ser_dragnet_1951",
            title = "Dragnet: Casos Policiales",
            genre = SeriesGenre.MYSTERY,
            year = 1951,
            ratingLabel = "4.8 • Serie TV",
            creator = "Dominio Público • 15 Episodios",
            synopsis = "El sargento Joe Friday y su compañero investigan casos reales de misterio e investigación policial en Los Ángeles.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("dragnet_202101"),
            bannerUrl = archiveImg("dragnet_202101"),
            archiveIdentifier = "dragnet_202101",
            episodes = listOf(
                "Dragnet S01 E11 The Big September Man.mp4" to "El Caso Septiembre",
                "Dragnet S02 E04 The Big Seventeen.mp4" to "La Pista Diecisiete",
                "Dragnet S02 E11 The Big Show.mp4" to "El Gran Espectáculo",
                "Dragnet S02 E19 The Big Break.mp4" to "La Gran Fuga",
                "Dragnet S02 E28 The Big Hands.mp4" to "Las Huellas Clave",
                "Dragnet S03 E04 The Big Betty.mp4" to "El Caso Betty",
                "Dragnet S03 E17 The Big Little Jesus.mp4" to "Misión de Nochebuena",
                "Dragnet S03 E19 The Big Trunk.mp4" to "El Baúl Sellado",
                "Dragnet S03 E21 The Big Boys.mp4" to "Cuentas Pendientes",
                "Dragnet S03 E28 The Big Shoplift.mp4" to "Robo en Galerías",
                "Dragnet S03 E29 The Big Hit Run Killer.mp4" to "Rastro en la Avenida",
                "Dragnet S03 E31 The Big Girl.mp4" to "Testigo Protegido",
                "Dragnet S03 E34 The Big Frame.mp4" to "La Coartada Perfecta",
                "Dragnet S03 E39 The Big False Make.mp4" to "Identidad Falsa",
                "Dragnet S04 E03The Big Crime.mp4" to "Operación Nocturna"
            ).mapIndexed { idx, (file, titleEs) ->
                Episode(
                    id = "ep_drg_${idx + 1}",
                    seriesId = "ser_dragnet_1951",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Episodio completo de la clásica serie policial Dragnet.",
                    durationLabel = "25 min",
                    durationSeconds = 1500L,
                    streamUrl = "https://archive.org/download/dragnet_202101/${encodePathSegment(file)}",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/elephants-dream/playlist.m3u8"
                )
            }
        ),

        // 4. The Cisco Kid (15 curated episodes)
        TvSeries(
            id = "ser_cisco_kid",
            title = "The Cisco Kid: Aventuras",
            genre = SeriesGenre.ACTION,
            year = 1950,
            ratingLabel = "4.8 • Serie TV",
            creator = "Dominio Público • 15 Episodios",
            synopsis = "Cisco y Pancho recorren el suroeste defendiendo a las comunidades de estafadores y forajidos con ingenio y valentía.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("TheCiscoKidpublicdomain"),
            bannerUrl = archiveImg("TheCiscoKidpublicdomain"),
            archiveIdentifier = "TheCiscoKidpublicdomain",
            episodes = listOf(1, 3, 4, 5, 6, 7, 8, 9, 10, 12, 15, 16, 17, 18, 19).mapIndexed { idx, num ->
                val padded = num.toString().padStart(2, '0')
                Episode(
                    id = "ep_ck_${idx + 1}",
                    seriesId = "ser_cisco_kid",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = "Aventura en la Frontera #$num",
                    description = "Episodio clásico completo de The Cisco Kid en dominio público.",
                    durationLabel = "26 min",
                    durationSeconds = 1560L,
                    streamUrl = "https://archive.org/download/TheCiscoKidpublicdomain/The_Cisco_Kid_s01e$padded.mp4",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                )
            }
        ),

        // 5. El Show de Roy Rogers (15 curated episodes)
        TvSeries(
            id = "ser_roy_rogers",
            title = "El Show de Roy Rogers",
            genre = SeriesGenre.CLASSICS,
            year = 1952,
            ratingLabel = "4.8 • Clásico TV",
            creator = "Dominio Público • 15 Episodios",
            synopsis = "Roy Rogers, Dale Evans y su fiel caballo Trigger protegen Mineral City frente a bandidos y misterios del Oeste.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("theroyrogersshow"),
            bannerUrl = archiveImg("theroyrogersshow"),
            archiveIdentifier = "theroyrogersshow",
            episodes = listOf(
                "The Roy Rogers Show s01e01 Jailbreak.mp4" to "Fuga en Mineral City",
                "The Roy Rogers Show s01e03 The Set-Up.mp4" to "La Emboscada",
                "The Roy Rogers Show s01e04 The Treasure of Howling Dog Canyon.mp4" to "El Tesoro del Cañón",
                "The Roy Rogers Show s01e05 The Train Robbery.mp4" to "Asalto al Tren",
                "The Roy Rogers Show s01e06 Badman's Brother.mp4" to "El Hermano del Forajido",
                "The Roy Rogers Show s01e07 The Outlaws Girl.mp4" to "Alianza Inesperada",
                "The Roy Rogers Show s01e08 Desert Fugitive.mp4" to "Fugitivo del Desierto",
                "The Roy Rogers Show s01e09 Outlaws Town.mp4" to "Pueblo sin Ley",
                "The Roy Rogers Show s01e10 Unwilling Outlaw.mp4" to "Falsa Acusación",
                "The Roy Rogers Show s01e11 Dead Mens Hiills.mp4" to "Las Colinas Silenciosas",
                "The Roy Rogers Show s01e12 The Ministers Son.mp4" to "El Regreso al Rancho",
                "The Roy Rogers Show s01e13 Ghost Gulch.mp4" to "El Barranco Fantasma",
                "The Roy Rogers Show s01e14 Ride in the Death Wagon.mp4" to "La Diligencia Nocturna",
                "The Roy Rogers Show s01e15 Peril from the Past.mp4" to "Peligro del Pasado",
                "The Roy Rogers Show s01e18 The Hermits Secret.mp4" to "El Secreto del Ermitaño"
            ).mapIndexed { idx, (file, titleEs) ->
                Episode(
                    id = "ep_rr_${idx + 1}",
                    seriesId = "ser_roy_rogers",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Episodio completo de la clásica serie de aventuras Roy Rogers.",
                    durationLabel = "25 min",
                    durationSeconds = 1500L,
                    streamUrl = "https://archive.org/download/theroyrogersshow/${encodePathSegment(file)}",
                    fallbackStreamUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
                )
            }
        ),

        // 6. La Pequeña Lulú (15 curated episodes)
        TvSeries(
            id = "ser_little_lulu",
            title = "La Pequeña Lulú Clásica",
            genre = SeriesGenre.ANIMATION,
            year = 1945,
            ratingLabel = "4.8 • Familiar",
            creator = "Famous Studios • 15 Episodios",
            synopsis = "Las travesuras de Lulú y Tobi en episodios animados originales de los años 40 llenos de humor familiar.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("little-lulu-the-complete-collection-1943-48"),
            bannerUrl = archiveImg("little-lulu-the-complete-collection-1943-48"),
            archiveIdentifier = "little-lulu-the-complete-collection-1943-48",
            episodes = listOf(
                "1943-12-14 Eggs Don't Bounce.mp4" to "Los Huevos no Rebotan",
                "1944-02-25 Hullaba-Lulu.mp4" to "El Circo de Lulú",
                "1944-03-31 Lulu Gets The Birdie.mp4" to "Lulú y el Pajarito",
                "1944-05-19 Lulu in Hollywood.mp4" to "Lulú en Hollywood",
                "1944-06-30 - Lucky Lulu.mp4" to "La Suerte de Lulú",
                "1944-08-18 It's Nifty To Be Thrifty.mp4" to "Ahorrar es Divertido",
                "1944-09-08 I'm Just Curious.mp4" to "Pura Curiosidad",
                "1944-09-29 Lulu's Indoor Outing.mp4" to "Campamento en Casa",
                "1944-11-17 Lulu At the Zoo.mp4" to "Un Día en el Zoológico",
                "1944-12-29 Lulu's Birthday Party.mp4" to "Fiesta de Cumpleaños",
                "1945-03-02 Magica-Lulu.mp4" to "Lulú la Maga",
                "1945-04-20 Beau Ties.mp4" to "Lazos y Enredos",
                "1945-05-25 Daffydilly Daddy.mp4" to "Papá en Apuros",
                "1945-06-22 Snap Happy (Little Lulu).mp4" to "Fotógrafa por un Día",
                "1945-11-30 Man's Pest Friend.mp4" to "El Mejor Amigo"
            ).mapIndexed { idx, (file, titleEs) ->
                Episode(
                    id = "ep_ll_${idx + 1}",
                    seriesId = "ser_little_lulu",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Episodio animado clásico de La Pequeña Lulú.",
                    durationLabel = "8 min",
                    durationSeconds = 480L,
                    streamUrl = "https://archive.org/download/little-lulu-the-complete-collection-1943-48/${encodePathSegment(file)}",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/big_buck_bunny/big_buck_bunny.m3u8"
                )
            }
        ),

        // 7. Los Tres Chiflados: Serie Animada (7 episodes)
        TvSeries(
            id = "ser_new_three_stooges",
            title = "Los Tres Chiflados: Serie Animada",
            genre = SeriesGenre.COMEDY,
            year = 1965,
            ratingLabel = "4.7 • Comedia",
            creator = "Dominio Público • 7 Episodios",
            synopsis = "Moe, Larry y Curly Joe protagonizan descabelladas aventuras animadas con su inconfundible humor físico.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("thenew3stoogestv"),
            bannerUrl = archiveImg("thenew3stoogestv"),
            archiveIdentifier = "thenew3stoogestv",
            episodes = listOf(
                "s01e01_The_Little_Old_Bombmaker.mp4" to "El Inventor Travieso",
                "s01e03_Lets_Shoot_The_Player_Piano_Player.mp4" to "El Piano Mecánico",
                "s01e05_Safari_So_Good.mp4" to "Safari Disparatado",
                "s01e09_Hold_That_Line.mp4" to "Gran Partido de Fútbol",
                "s01e11_DizzyDoodlers.mp4" to "Pintores en Apuros",
                "s01e13_Movie_Scars.mp4" to "Estrellas de Cine",
                "s01e153_The_Chicken_Delivery_Boys.mp4" to "Reparto Especial"
            ).mapIndexed { idx, (file, titleEs) ->
                Episode(
                    id = "ep_3sa_${idx + 1}",
                    seriesId = "ser_new_three_stooges",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Episodio animado clásico de Los Tres Chiflados.",
                    durationLabel = "6 min",
                    durationSeconds = 360L,
                    streamUrl = "https://archive.org/download/thenew3stoogestv/$file",
                    fallbackStreamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
                )
            }
        ),

        // 8. Los Tres Chiflados: Cortos Clásicos (4 episodes)
        TvSeries(
            id = "ser_3stooges_cortos",
            title = "Los Tres Chiflados: Clásicos",
            genre = SeriesGenre.COMEDY,
            year = 1938,
            ratingLabel = "4.9 • Comedia",
            creator = "Cine Clásico • 4 Episodios",
            synopsis = "Cuatro comedias clásicas inolvidables en blanco y negro con los enredos más divertidos del trío cómico.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("3stooges"),
            bannerUrl = archiveImg("3stooges"),
            episodes = listOf(
                "3stooges_NewApants2.mp4" to "Caos en la Sastrería",
                "3stooges_NewDisorder2.mp4" to "Desorden en la Corte",
                "3stooges_NewGroom.mp4" to "Un Novio en Apuros",
                "3stooges_NewMalice1.mp4" to "Malicia en Palacio"
            ).mapIndexed { idx, (file, titleEs) ->
                Episode(
                    id = "ep_3sc_${idx + 1}",
                    seriesId = "ser_3stooges_cortos",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Cortometraje cómico clásico de dominio público.",
                    durationLabel = "17 min",
                    durationSeconds = 1020L,
                    streamUrl = "https://archive.org/download/3stooges/$file",
                    fallbackStreamUrl = "https://archive.org/download/Popeye_forPresident/Popeye_forPresident_512kb.mp4"
                )
            }
        ),

        // 9. Betty Boop: Colección Dorada (5 episodes)
        TvSeries(
            id = "ser_betty_boop",
            title = "Betty Boop: Colección Dorada",
            genre = SeriesGenre.ANIMATION,
            year = 1936,
            ratingLabel = "4.8 • Retro",
            creator = "Fleischer Studios • 5 Episodios",
            synopsis = "Música jazz, animación clásica en blanco y negro y el carisma inconfundible de Betty Boop.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("BettyBoopCartoons"),
            bannerUrl = archiveImg("BettyBoopCartoons"),
            episodes = listOf(
                "Betty_Boop_A_Song_a_Day_1936_512kb.mp4" to "Una Canción al Día",
                "Betty_Boop_Is_My_Palm_Read_1932_512kb.mp4" to "Lectura de la Fortuna",
                "Betty_Boop_More_Pep_1936_512kb.mp4" to "Más Energía",
                "Betty_Boops_KerCho_1932_512kb.mp4" to "El Resfriado Musical",
                "The_Candid_Candidate_1937_512kb.mp4" to "El Candidato Sincero"
            ).mapIndexed { idx, (file, titleEs) ->
                Episode(
                    id = "ep_bb_${idx + 1}",
                    seriesId = "ser_betty_boop",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Corto animado clásico de Betty Boop en dominio público.",
                    durationLabel = "7 min",
                    durationSeconds = 420L,
                    streamUrl = "https://archive.org/download/BettyBoopCartoons/$file",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/big_buck_bunny/big_buck_bunny.m3u8"
                )
            }
        ),

        // 10. Las Aventuras de Robin Hood (8 episodes)
        TvSeries(
            id = "ser_robin_hood",
            title = "Las Aventuras de Robin Hood",
            genre = SeriesGenre.ACTION,
            year = 1955,
            ratingLabel = "4.8 • Aventura",
            creator = "Dominio Público • 8 Episodios",
            synopsis = "Desde los bosques de Sherwood, Robin Hood y sus compañeros luchan por la justicia frente al Sheriff de Nottingham.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("Robin_Hood_01_The_Coming_Of_Robin_Hood"),
            bannerUrl = archiveImg("Robin_Hood_44_-_The_Goldmaker"),
            episodes = listOf(
                Triple("https://archive.org/download/Robin_Hood_01_The_Coming_Of_Robin_Hood/Robin_Hood_01_The_Coming_Of_Robin_Hood_512kb.mp4", "La Llegada de Robin Hood", "25 min"),
                Triple("https://archive.org/download/Robin_Hood_44_-_The_Goldmaker/Robin_Hood_44_-_The_Goldmaker_512kb.mp4", "El Alquimista del Oro", "25 min"),
                Triple("https://archive.org/download/Robin_Hood_59_-_Ambush/Robin_Hood_59_-_Ambush_512kb.mp4", "Emboscada en el Bosque", "25 min"),
                Triple("https://archive.org/download/Robin_Hood_41_-_The_Scientist/Robin_Hood_41_-_The_Scientist_512kb.mp4", "El Científico de Sherwood", "25 min"),
                Triple("https://archive.org/download/Robin_Hood_55_-_The_Dream/Robin_Hood_55_-_The_Dream_512kb.mp4", "El Sueño del Rey", "25 min"),
                Triple("https://archive.org/download/Robin_Hood_64_Fair_Play/Robin_Hood_64_-_Fair_Play_512kb.mp4", "Juego Limpio", "25 min"),
                Triple("https://archive.org/download/Robin_Hood_66_-_The_York_Treasure/Robin_Hood_66_-_The_York_Treasure_512kb.mp4", "El Tesoro de York", "25 min"),
                Triple("https://archive.org/download/Robin_Hood_67_The_Borrowed_Baby/Robin_Hood_67_-_The_Borrowed_Baby_512kb.mp4", "El Rescate Real", "25 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_rh_${idx + 1}",
                    seriesId = "ser_robin_hood",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Episodio completo de la clásica serie de aventuras Robin Hood.",
                    durationLabel = dur,
                    durationSeconds = 1500L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                )
            }
        ),

        // 11. Félix el Gato: Clásicos (5 episodes)
        TvSeries(
            id = "ser_felix_cat",
            title = "Félix el Gato: Colección",
            genre = SeriesGenre.ANIMATION,
            year = 1923,
            ratingLabel = "4.7 • Clásico",
            creator = "Animación Pionera • 5 Episodios",
            synopsis = "Cinco aventuras clásicas del gato más ingenioso y mágico de los inicios de la animación.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("Felix_BoldKingCole"),
            bannerUrl = archiveImg("felix_the_cat_the_goos_that_laid_the_golden_egg"),
            episodes = listOf(
                Triple("https://archive.org/download/felix_the_cat_the_goos_that_laid_the_golden_egg/felix_the_cat_the_goos_that_laid_the_golden_egg_512kb.mp4", "La Oca de los Huevos de Oro", "8 min"),
                Triple("https://archive.org/download/Felix_BoldKingCole/Felix_BoldKingCole_512kb.mp4", "El Rey Cole y los Fantasmas", "8 min"),
                Triple("https://archive.org/download/Felix_NeptuneNonsense/Felix_NeptuneNonsense_512kb.mp4", "Aventura en el Reino de Neptuno", "8 min"),
                Triple("https://archive.org/download/FelixTheCat-FelineFollies1919/FelixTheCat-1919-FelineFollies_512kb.mp4", "Locuras Felinas (1919)", "6 min"),
                Triple("https://archive.org/download/FelixTheCat-FelixRevolts1923/FelixTheCat-1923-FelixRevolts_512kb.mp4", "La Rebelión de Félix (1923)", "8 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_flx_${idx + 1}",
                    seriesId = "ser_felix_cat",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Cortometraje animado clásico de Félix el Gato.",
                    durationLabel = dur,
                    durationSeconds = 450L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/Popeye_forPresident/Popeye_forPresident_512kb.mp4"
                )
            }
        ),

        // 12. Buster Keaton: Genio del Cine Mudo (3 classics)
        TvSeries(
            id = "ser_buster_keaton",
            title = "Buster Keaton: Comedia Inmortal",
            genre = SeriesGenre.COMEDY,
            year = 1926,
            ratingLabel = "4.9 • Obra Maestra",
            creator = "Cine Mudo • 3 Clásicos",
            synopsis = "Acrobacias asombrosas, locomotoras a toda máquina y humor visual perfecto con el legendario Buster Keaton.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("TheGeneral_201312"),
            bannerUrl = archiveImg("STEAMBOATBILLJR.1928BusterKeaton"),
            episodes = listOf(
                Triple("https://archive.org/download/TheGeneral_201312/The-General-v2.mp4", "El Maquinista de La General (1926)", "1h 18m"),
                Triple("https://archive.org/download/STEAMBOATBILLJR.1928BusterKeaton/STEAMBOAT%20BILL%2C%20JR.%20%281928%29%20--%20Buster%20Keaton.mp4", "El Héroe del Río (1928)", "1h 10m"),
                Triple("https://archive.org/download/CopsbusterKeaton/cops_512kb.mp4", "La Gran Persecución (1922)", "18 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_bk_${idx + 1}",
                    seriesId = "ser_buster_keaton",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Clásico de comedia física de Buster Keaton en dominio público.",
                    durationLabel = dur,
                    durationSeconds = 4200L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/CC_1916_12_04_TheRink/CC_1916_12_04_TheRink_512kb.mp4"
                )
            }
        ),

        // 13. NASA eClips: Exploración Espacial (9 episodes)
        TvSeries(
            id = "ser_nasa_eclips",
            title = "NASA eClips: Exploración y Ciencia",
            genre = SeriesGenre.DOCUMENTARY,
            year = 2023,
            ratingLabel = "4.9 • NASA PD",
            creator = "NASA Oficial • 9 Episodios",
            synopsis = "Misiones a la Luna, Mercurio, la nave Orión y el Sol explicadas en cápsulas científicas oficiales.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("nasa_eclips_022709"),
            bannerUrl = archiveImg("nasa_eclips_022709"),
            episodes = listOf(
                "NASA_Launchpad_Flight_Test_Articles.mp4" to "Pruebas de Vuelo Espacial",
                "NASA_Launchpad_Mass_Properties_HD.mp4" to "Dinámica de Cohetes en HD",
                "OW_Cool_Clouds_oc.mp4" to "Nubes y Clima Planetario",
                "OW_Orion_oc.mp4" to "Misión Cápsula Orión",
                "OW_THE_SUN_ff_oc.mp4" to "Secretos del Sol",
                "RW_LRO_Mission_oc.mp4" to "Explorador Lunar LRO",
                "RW_LRO_Mission_oc_ff.mp4" to "Cartografía de la Luna",
                "RW_LRO_Resources_oc.mp4" to "Recursos Lunares",
                "RW_MESSENGER_ff_oc.mp4" to "Sonda Messenger en Mercurio"
            ).mapIndexed { idx, (file, titleEs) ->
                Episode(
                    id = "ep_ne_${idx + 1}",
                    seriesId = "ser_nasa_eclips",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Documental científico oficial de la NASA en dominio público.",
                    durationLabel = "6 min",
                    durationSeconds = 360L,
                    streamUrl = "https://archive.org/download/nasa_eclips_022709/$file",
                    fallbackStreamUrl = "https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8"
                )
            }
        ),

        // 14. Dick Tracy: Detective (3 classics)
        TvSeries(
            id = "ser_dick_tracy",
            title = "Dick Tracy: Detective",
            genre = SeriesGenre.MYSTERY,
            year = 1946,
            ratingLabel = "4.7 • Policiaco",
            creator = "Cine Noir • 3 Casos",
            synopsis = "El implacable detective Dick Tracy enfrenta a los villanos más astutos en tres películas clásicas completas.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("DickTracyVsCueball720p1946"),
            bannerUrl = archiveImg("Dick_Tracy_Meets_Gruesome_1947"),
            episodes = listOf(
                Triple("https://archive.org/download/dick_tracy_detctive/dick_tracy_detective_512kb.mp4", "Dick Tracy Detective (1945)", "1h 02m"),
                Triple("https://archive.org/download/DickTracyVsCueball720p1946/DickTracyVsCueball720p.mp4", "Dick Tracy contra Cueball (1946)", "1h 02m"),
                Triple("https://archive.org/download/Dick_Tracy_Meets_Gruesome_1947/Dick_Tracy_Meets_Gruesome_512kb.mp4", "El Caso Gruesome (1947)", "1h 05m")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_dt_${idx + 1}",
                    seriesId = "ser_dick_tracy",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Película policial clásica de Dick Tracy en dominio público.",
                    durationLabel = dur,
                    durationSeconds = 3720L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/the_39_steps_1935/the_39_steps_1935.mp4"
                )
            }
        )
    )
}
