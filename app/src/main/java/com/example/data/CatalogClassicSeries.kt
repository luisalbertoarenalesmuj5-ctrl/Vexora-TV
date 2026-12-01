package com.example.data

import com.example.R
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries

object CatalogClassicSeries {

    private fun archiveImg(id: String) = "https://archive.org/services/img/$id"

    private fun encodePathSegment(raw: String): String =
        java.net.URLEncoder.encode(raw, "UTF-8").replace("+", "%20")

    val extraSeries: List<TvSeries> = listOf(
        // 1. Sherlock Holmes (1954) - 12 episodes curated
        TvSeries(
            id = "ser_sherlock_1954",
            title = "Sherlock Holmes: Casos Clásicos",
            genre = SeriesGenre.MYSTERY,
            year = 1954,
            ratingLabel = "4.9 • Clásico TV",
            creator = "Dominio Público • 12 Episodios",
            synopsis = "El legendario detective de Baker Street y el Dr. Watson resuelven enigmas imposibles en la Londres victoriana.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("SherlockHolmes1954"),
            bannerUrl = archiveImg("SherlockHolmes1954"),
            archiveIdentifier = "SherlockHolmes1954",
            episodes = listOf(
                "Sherlock Holmes 01 The Case of the Cunningham Heritage.mp4" to "La Herencia Cunningham",
                "Sherlock Holmes 02 The Case Of Lady Beryl.mp4" to "El Caso de Lady Beryl",
                "Sherlock Holmes 03 The Case of the Pennsylvania Gun.mp4" to "El Arma de Pensilvania",
                "Sherlock Holmes 04 The Case Of The Texas Cowgirl.mp4" to "La Vaquera de Texas",
                "Sherlock Holmes 05 The Case Of The Belligerent Ghost.mp4" to "El Fantasma Beligerante",
                "Sherlock Holmes 06 The Case Of The Shy Ballerina.mp4" to "La Bailarina Tímida",
                "Sherlock Holmes 07 The Case Of The Winthrop Legend.mp4" to "La Leyenda Winthrop",
                "Sherlock Holmes 08 The Case Of The Blind Man's Bluff.mp4" to "El Engaño del Ciego",
                "Sherlock Holmes 09 The Case Of Harry Crocker.mp4" to "El Caso Harry Crocker",
                "Sherlock Holmes 10 Mother Hubbard.mp4" to "El Enigma Mother Hubbard",
                "Sherlock Holmes 11 Red Headed League.mp4" to "La Liga de los Pelirrojos",
                "Sherlock Holmes 12 Shoeless Engineer.mp4" to "El Ingeniero Descalzo"
            ).mapIndexed { idx, (file, titleEs) ->
                val encoded = encodePathSegment(file)
                Episode(
                    id = "ep_sh_${idx + 1}",
                    seriesId = "ser_sherlock_1954",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Episodio clásico completo de investigación y misterio con Sherlock Holmes.",
                    durationLabel = "26 min",
                    durationSeconds = 1560L,
                    streamUrl = "https://archive.org/download/SherlockHolmes1954/$encoded",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/elephants-dream/playlist.m3u8"
                )
            }
        ),

        // 2. El Llanero Solitario (The Lone Ranger 1949) - 10 episodes
        TvSeries(
            id = "ser_lone_ranger",
            title = "El Llanero Solitario",
            genre = SeriesGenre.ACTION,
            year = 1949,
            ratingLabel = "4.8 • Serie TV",
            creator = "Dominio Público • 10 Episodios",
            synopsis = "Acompaña al enmascarado de la justicia y a su leal compañero Tonto defendiendo la frontera del Viejo Oeste.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("theloneranger_201705"),
            bannerUrl = archiveImg("theloneranger_201705"),
            archiveIdentifier = "theloneranger_201705",
            episodes = listOf(
                "s01e01_EntertheLoneRanger.mp4" to "Nace el Llanero Solitario",
                "s01e02_TheLoneRangerFightsOn.mp4" to "La Lucha Continúa",
                "s01e03TheLoneRangersTriumph.mp4" to "El Triunfo del Llanero",
                "s01e04_TheLegionofOldTimers.mp4" to "La Legión de Veteranos",
                "s01e05_RustlersHideout.mp4" to "La Guarida de los Cuatreros",
                "s01e06_Warhorse.mp4" to "Caballo de Guerra",
                "s01e07_PeteandPedro.mp4" to "Pete y Pedro",
                "s01e08_TheRenegades.mp4" to "Los Renegados",
                "s01e09_TheTenderfeet.mp4" to "Los Recién Llegados",
                "s01e10_Highheels.mp4" to "Sendero Peligroso"
            ).mapIndexed { idx, (file, titleEs) ->
                Episode(
                    id = "ep_lr_${idx + 1}",
                    seriesId = "ser_lone_ranger",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Aventura clásica del Viejo Oeste en episodio completo.",
                    durationLabel = "25 min",
                    durationSeconds = 1500L,
                    streamUrl = "https://archive.org/download/theloneranger_201705/$file",
                    fallbackStreamUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
                )
            }
        ),

        // 3. Bonanza (10 episodes)
        TvSeries(
            id = "ser_bonanza_pd",
            title = "Bonanza: Ponderosa",
            genre = SeriesGenre.CLASSICS,
            year = 1960,
            ratingLabel = "4.9 • Clásico TV",
            creator = "Dominio Público • 10 Episodios",
            synopsis = "La familia Cartwright protege su rancho en Nevada frente a intrigas, duelos y desafíos de la frontera.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("Bonanza_pd"),
            bannerUrl = archiveImg("Bonanza_pd"),
            archiveIdentifier = "Bonanza_pd",
            episodes = (19..28).mapIndexed { idx, epNum ->
                val encoded = encodePathSegment("Bonanza s01e$epNum.mp4")
                Episode(
                    id = "ep_bn_${idx + 1}",
                    seriesId = "ser_bonanza_pd",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = "Crónica Ponderosa #$epNum",
                    description = "Episodio completo de la legendaria serie Bonanza en dominio público.",
                    durationLabel = "49 min",
                    durationSeconds = 2940L,
                    streamUrl = "https://archive.org/download/Bonanza_pd/$encoded",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                )
            }
        ),

        // 4. Popeye El Marino (9 episodes)
        TvSeries(
            id = "ser_popeye_marino",
            title = "Popeye el Marino: Colección",
            genre = SeriesGenre.COMEDY,
            year = 1956,
            ratingLabel = "4.8 • Animación",
            creator = "Fleischer & Famous • 9 Episodios",
            synopsis = "Espinacas, duelos cómicos contra Brutus y travesías marinas junto a Olivia en episodios clásicos completos.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_cyber,
            posterUrl = archiveImg("PopeyeAliBaba"),
            bannerUrl = archiveImg("Popeye_meetsSinbadtheSailor"),
            episodes = listOf(
                Triple("https://archive.org/download/Popeye_forPresident/Popeye_forPresident_512kb.mp4", "Popeye Presidente", "7 min"),
                Triple("https://archive.org/download/Popeye_Nearlyweds/Popeye_Nearlyweds_512kb.mp4", "Boda en el Puerto", "7 min"),
                Triple("https://archive.org/download/Popeye_Cooking_With_Gags_1954/Popeye_Cookin_with_Gags_512kb.mp4", "Cocinando con Humor", "7 min"),
                Triple("https://archive.org/download/Popeye_meetsSinbadtheSailor/Popeye_meetsSinbadtheSailor_512kb.mp4", "Popeye contra Simbad", "16 min"),
                Triple("https://archive.org/download/PopeyeAliBaba/PopeyeAliBaba_512kb.mp4", "Alí Babá y los 40 Ladrones", "17 min"),
                Triple("https://archive.org/download/Popeye_Assault_and_Flattery_1956/Popeye_Assault_and_Flattery_512kb.mp4", "Asalto y Halagos", "6 min"),
                Triple("https://archive.org/download/Popeye_Parlez_Vous_Woo_1956/Popeye_Parlez_Vous_Woo_512kb.mp4", "Romance en París", "6 min"),
                Triple("https://archive.org/download/MorePopeyeCartoons/ADateToSkate_512kb.mp4", "Cita sobre Patines", "7 min"),
                Triple("https://archive.org/download/MorePopeyeCartoons/SpookySwabs_512kb.mp4", "Marineros Fantasmales", "7 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_pop_${idx + 1}",
                    seriesId = "ser_popeye_marino",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Corto animado clásico de Popeye el Marino restaurado en dominio público.",
                    durationLabel = dur,
                    durationSeconds = 450L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
                )
            }
        ),

        // 5. Aventuras de Bosko (10 episodes)
        TvSeries(
            id = "ser_bosko_clasico",
            title = "Aventuras Animadas de Bosko",
            genre = SeriesGenre.ANIMATION,
            year = 1931,
            ratingLabel = "4.6 • Retro",
            creator = "Looney Tunes Clásicos • 10 Episodios",
            synopsis = "Diez episodios musicales y cómicos de los primeros años de la animación clásica estadounidense.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("A_Bosko_Cartoon_Collection_1930-1932"),
            bannerUrl = archiveImg("A_Bosko_Cartoon_Collection_1930-1932"),
            archiveIdentifier = "A_Bosko_Cartoon_Collection_1930-1932",
            episodes = listOf(
                "01_Congo_Jazz_1930_512kb.mp4" to "Ritmo en la Selva",
                "02_Aint_Nature_Grand_1930_512kb.mp4" to "Qué Grande es la Naturaleza",
                "03_Boskos_Holiday_1931_512kb.mp4" to "Las Vacaciones de Bosko",
                "04_Bosko_Shipwrecked_1931_512kb.mp4" to "Náufrago en la Isla",
                "05_Boskos_Soda_Fountain_1931_512kb.mp4" to "La Fuente de Sodas",
                "06_Bosko_at_the_Zoo_1932_512kb.mp4" to "Un Día en el Zoológico",
                "07_Big_Hearted_Bosko_1932_512kb.mp4" to "Bosko de Gran Corazón",
                "08_Boskos_Party_1932_512kb.mp4" to "La Gran Fiesta",
                "09_Bosko_and_Bruno_1932_512kb.mp4" to "Bosko y Bruno",
                "10_Bosko_and_Honey_1932_512kb.mp4" to "Bosko y Honey"
            ).mapIndexed { idx, (file, titleEs) ->
                Episode(
                    id = "ep_bsk_${idx + 1}",
                    seriesId = "ser_bosko_clasico",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Episodio animado de dominio público (1930–1932).",
                    durationLabel = "7 min",
                    durationSeconds = 420L,
                    streamUrl = "https://archive.org/download/A_Bosko_Cartoon_Collection_1930-1932/$file",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/big_buck_bunny/big_buck_bunny.m3u8"
                )
            }
        ),

        // 6. NASA: Misiones Orbitales y Tierra 4K (6 episodes)
        TvSeries(
            id = "ser_nasa_orbital",
            title = "NASA: Planeta Tierra y Estación Espacial",
            genre = SeriesGenre.DOCUMENTARY,
            year = 2024,
            ratingLabel = "4.9 • NASA PD",
            creator = "NASA Oficial • Dominio Público",
            synopsis = "Imágenes reales desde la Estación Espacial Internacional, caminatas espaciales, Marte y la historia del telescopio Hubble.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("NASA-Ultra-High-Definition"),
            bannerUrl = archiveImg("NASA-Ultra-High-Definition"),
            episodes = listOf(
                Triple("https://archive.org/download/NASA-Ultra-High-Definition/4K-Crew-Earth-Observations_DEC-2015.mp4", "La Tierra desde la Órbita", "5 min"),
                Triple("https://archive.org/download/NASA-Ultra-High-Definition/4K-Extravehicular-Activity_EVA_DEC-2015.mp4", "Caminata Espacial EVA", "6 min"),
                Triple("https://archive.org/download/NASA-Ultra-High-Definition/Earthview%201%20-%204k%20ISS%20Earth%20View.mp4", "Horizonte Azul ISS", "7 min"),
                Triple("https://archive.org/download/nasa_eclips_022309/OW_Hubble_History_oc_512kb.mp4", "Historia del Telescopio Hubble", "8 min"),
                Triple("https://archive.org/download/nasa_eclips_110209/NASA_Launchpad_Methane_on_Mars_512kb.mp4", "Secretos de Marte", "6 min"),
                Triple("https://archive.org/download/nasa_eclips_110209/LP37_Finding_ET_512kb.mp4", "Búsqueda de Exoplanetas", "6 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_nasa_${idx + 1}",
                    seriesId = "ser_nasa_orbital",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Documental científico oficial de la NASA en dominio público.",
                    durationLabel = dur,
                    durationSeconds = 360L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8"
                )
            }
        ),

        // 7. Charlie Chaplin: Comedia Dorada (4 episodes)
        TvSeries(
            id = "ser_chaplin_oro",
            title = "Charlie Chaplin: Comedia Dorada",
            genre = SeriesGenre.COMEDY,
            year = 1916,
            ratingLabel = "4.9 • Clásico",
            creator = "Cine Mudo • Dominio Público",
            synopsis = "Cuatro obras maestras restauradas de Charles Chaplin repletas de ingenio físico y humor atemporal.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("CC_1916_12_04_TheRink"),
            bannerUrl = archiveImg("CC_1916_10_02_ThePawnshop"),
            episodes = listOf(
                Triple("https://archive.org/download/CC_1916_12_04_TheRink/CC_1916_12_04_TheRink_512kb.mp4", "Charlot en la Pista de Patinaje", "24 min"),
                Triple("https://archive.org/download/CC_1916_10_02_ThePawnshop/CC_1916_10_02_ThePawnshop_512kb.mp4", "La Casa de Empeños", "25 min"),
                Triple("https://archive.org/download/CC_1916_09_04_TheCount/CC_1916_09_04_TheCount_512kb.mp4", "El Conde Charlot", "24 min"),
                Triple("https://archive.org/download/CC_1916_05_15_TheFloorwalker/CC_1916_05_15_TheFloorwalker_512kb.mp4", "El Encargado del Almacén", "25 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_chp_${idx + 1}",
                    seriesId = "ser_chaplin_oro",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Comedia clásica muda completa protagonizada por Charlie Chaplin.",
                    durationLabel = dur,
                    durationSeconds = 1440L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/Popeye_forPresident/Popeye_forPresident_512kb.mp4"
                )
            }
        ),

        // 8. Julio Verne y Mundos Perdidos (3 episodes)
        TvSeries(
            id = "ser_mundos_perdidos",
            title = "Mundos Perdidos y Julio Verne",
            genre = SeriesGenre.SCI_FI,
            year = 1925,
            ratingLabel = "4.8 • Aventura",
            creator = "Cine de Ciencia Ficción",
            synopsis = "Expediciones submarinas con el Capitán Nemo, dinosaurios en mesetas olvidadas y viajes espaciales pioneros.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("20000LeaguesUndertheSea"),
            bannerUrl = archiveImg("lost_world"),
            episodes = listOf(
                Triple("https://archive.org/download/20000LeaguesUndertheSea/20000_Leagues_Under_the_Sea_512kb.mp4", "20,000 Leguas de Viaje Submarino", "1h 45m"),
                Triple("https://archive.org/download/lost_world/lost_world.mp4", "El Mundo Perdido (Dinosaurios)", "1h 04m"),
                Triple("https://archive.org/download/Voyage_to_the_Planet_of_Prehistoric_Women/Voyage_to_the_Planet_of_Prehistoric_Women.mp4", "Viaje al Planeta Venus", "1h 18m")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_mp_${idx + 1}",
                    seriesId = "ser_mundos_perdidos",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Película clásica de aventuras y ciencia ficción de dominio público.",
                    durationLabel = dur,
                    durationSeconds = 3900L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
                )
            }
        ),

        // 9. Hitchcock & Suspenso Noir (4 episodes)
        TvSeries(
            id = "ser_hitchcock_noir",
            title = "Hitchcock y Suspenso Eterno",
            genre = SeriesGenre.MYSTERY,
            year = 1935,
            ratingLabel = "4.9 • Suspenso",
            creator = "Cine Clásico • Dominio Público",
            synopsis = "Espionaje, mansiones encantadas y thrillers psicológicos inolvidables dirigidos por grandes maestros del suspenso.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("the_39_steps_1935"),
            bannerUrl = archiveImg("house_on_haunted_hill_ipod"),
            episodes = listOf(
                Triple("https://archive.org/download/the_39_steps_1935/the_39_steps_1935.mp4", "Los 39 Escalones (Hitchcock)", "1h 26m"),
                Triple("https://archive.org/download/house_on_haunted_hill_ipod/house_on_haunted_hill.mp4", "La Mansión de los Horrores", "1h 15m"),
                Triple("https://archive.org/download/CarnivalofSouls/CarnivalOfSouls_512kb.mp4", "El Carnaval de las Almas", "1h 18m"),
                Triple("https://archive.org/download/ThePhantomoftheOpera/Phantom_of_the_Opera_512kb.mp4", "El Fantasma de la Ópera", "1h 33m")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_hn_${idx + 1}",
                    seriesId = "ser_hitchcock_noir",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Obra clásica completa de suspenso y misterio.",
                    durationLabel = dur,
                    durationSeconds = 4800L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                )
            }
        ),

        // 10. Apolo 11 y Ciencia Educativa (4 episodes)
        TvSeries(
            id = "ser_apolo_ciencia",
            title = "Apolo 11 y Archivos de Ciencia",
            genre = SeriesGenre.DOCUMENTARY,
            year = 1969,
            ratingLabel = "4.9 • Histórico",
            creator = "Archivo NASA • Dominio Público",
            synopsis = "Rollos originales de 16mm del alunizaje del Apolo 11 y episodios educativos de NASA Sci-Files.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("Apollo1116mmOnboardFilm"),
            bannerUrl = archiveImg("NasaSciFiles-TheScientificMethod"),
            episodes = listOf(
                Triple("https://archive.org/download/Apollo1116mmOnboardFilm/apollo11_6_1_512kb.mp4", "Apolo 11: Película a Bordo 16mm", "12 min"),
                Triple("https://archive.org/download/NasaSciFiles-TheScientificMethod/NASAWF-TheScientificMethod_512kb.mp4", "El Método Científico (NASA)", "15 min"),
                Triple("https://archive.org/download/NasaSciFiles-BodySystems/NASASF-BodySystems_512kb.mp4", "Ciencia en Gravedad Cero", "14 min"),
                Triple("https://archive.org/download/nasa_eclips_022309/Nasa360_episode7_512kb.mp4", "NASA 360: Tecnología Espacial", "28 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_ac_${idx + 1}",
                    seriesId = "ser_apolo_ciencia",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Archivo documental espacial y científico en dominio público.",
                    durationLabel = dur,
                    durationSeconds = 900L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8"
                )
            }
        ),

        // 11. Expresionismo Alemán: Leyendas del Cine (2 episodes)
        TvSeries(
            id = "ser_cine_eterno",
            title = "Leyendas del Expresionismo",
            genre = SeriesGenre.CLASSICS,
            year = 1922,
            ratingLabel = "4.8 • Patrimonio",
            creator = "Cine Histórico • Dominio Público",
            synopsis = "Dos pilares visuales de la historia del cine mundial preservados en dominio público.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("Nosferatu_most_complete_version_93_mins."),
            bannerUrl = archiveImg("DasKabinettdesDoktorCaligariTheCabinetofDrCaligari"),
            episodes = listOf(
                Triple("https://archive.org/download/Nosferatu_most_complete_version_93_mins./Nosferatu_1922_Symphony_of_Horror_512kb.mp4", "Nosferatu (1922) - Sinfonía del Horror", "1h 33m"),
                Triple("https://archive.org/download/DasKabinettdesDoktorCaligariTheCabinetofDrCaligari/The_Cabinet_of_Dr._Caligari_512kb.mp4", "El Gabinete del Dr. Caligari (1919)", "1h 11m")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_ce_${idx + 1}",
                    seriesId = "ser_cine_eterno",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Clásico restaurado del cine expresionista de dominio público.",
                    durationLabel = dur,
                    durationSeconds = 4800L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/elephants-dream/playlist.m3u8"
                )
            }
        ),

        // 12. Cortos Animados Clásicos Tex Avery & Warner (2 episodes)
        TvSeries(
            id = "ser_cortos_retro",
            title = "Dibujos Clásicos de Oro",
            genre = SeriesGenre.ANIMATION,
            year = 1945,
            ratingLabel = "4.7 • Clásico",
            creator = "Archivo Animado • PD",
            synopsis = "Animación clásica de los años 40 y 50 restaurada y lista para ver gratis en cualquier momento.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("JerkyTurkey1945"),
            bannerUrl = archiveImg("spree_lunch"),
            episodes = listOf(
                Triple("https://archive.org/download/JerkyTurkey1945/Jerky_Turkey_1945_512kb.mp4", "El Pavo Travieso (1945)", "7 min"),
                Triple("https://archive.org/download/spree_lunch/spree_lunch_512kb.mp4", "Almuerzo Espacial (1957)", "6 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_cr_${idx + 1}",
                    seriesId = "ser_cortos_retro",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Cortometraje animado clásico en dominio público.",
                    durationLabel = dur,
                    durationSeconds = 420L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/Popeye_forPresident/Popeye_forPresident_512kb.mp4"
                )
            }
        )
    )
}
