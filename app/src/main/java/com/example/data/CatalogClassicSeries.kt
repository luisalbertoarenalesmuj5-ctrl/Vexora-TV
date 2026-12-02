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
        // 1. Sherlock Holmes (12 episodes)
        TvSeries(
            id = "ser_sherlock_1954",
            title = "Sherlock Holmes: Casos de Misterio",
            genre = SeriesGenre.MYSTERY,
            year = 1954,
            ratingLabel = "4.9 • Serie TV",
            creator = "Dominio Público • 12 Episodios",
            synopsis = "El legendario detective de Baker Street y el Dr. Watson resuelven enigmas imposibles en Londres.",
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
                    description = "Episodio completo de investigación y misterio con Sherlock Holmes.",
                    durationLabel = "26 min",
                    durationSeconds = 1560L,
                    streamUrl = "https://archive.org/download/SherlockHolmes1954/$encoded",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/elephants-dream/playlist.m3u8"
                )
            }
        ),

        // 2. El Llanero Solitario - 10 episodes
        TvSeries(
            id = "ser_lone_ranger",
            title = "El Llanero Solitario",
            genre = SeriesGenre.ACTION,
            year = 1949,
            ratingLabel = "4.8 • Acción TV",
            creator = "Dominio Público • 10 Episodios",
            synopsis = "Acompaña al enmascarado de la justicia y a su leal compañero defendiendo la frontera del Viejo Oeste.",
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
                    description = "Aventura del Viejo Oeste en episodio completo.",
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
            genre = SeriesGenre.ACTION,
            year = 1960,
            ratingLabel = "4.9 • Acción TV",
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
                    description = "Episodio completo de la serie Bonanza.",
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
            synopsis = "Espinacas, duelos cómicos contra Brutus y travesías marinas junto a Olivia en episodios animados completos.",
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
                    description = "Corto animado de Popeye el Marino listo para reproducir.",
                    durationLabel = dur,
                    durationSeconds = 450L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
                )
            }
        ),

        // 5. NASA: Misiones Orbitales y Tierra 4K (6 episodes)
        TvSeries(
            id = "ser_nasa_orbital",
            title = "NASA: Planeta Tierra y Estación Espacial",
            genre = SeriesGenre.DOCUMENTARY,
            year = 2024,
            ratingLabel = "4.9 • NASA 4K",
            creator = "NASA Oficial • Ciencia",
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
                    description = "Documental científico oficial de la NASA.",
                    durationLabel = dur,
                    durationSeconds = 360L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8"
                )
            }
        ),

        // 6. Apolo y Archivos de Ciencia Espacial (4 episodes)
        TvSeries(
            id = "ser_apolo_ciencia",
            title = "Exploración Espacial y Ciencia",
            genre = SeriesGenre.DOCUMENTARY,
            year = 2023,
            ratingLabel = "4.9 • Ciencia",
            creator = "Archivo NASA • Documental",
            synopsis = "Misiones orbitales, física en microgravedad y tecnología aeroespacial de NASA Sci-Files.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("NasaSciFiles-TheScientificMethod"),
            bannerUrl = archiveImg("NasaSciFiles-BodySystems"),
            episodes = listOf(
                Triple("https://archive.org/download/NasaSciFiles-TheScientificMethod/NASAWF-TheScientificMethod_512kb.mp4", "El Método Científico (NASA)", "15 min"),
                Triple("https://archive.org/download/NasaSciFiles-BodySystems/NASASF-BodySystems_512kb.mp4", "Ciencia en Gravedad Cero", "14 min"),
                Triple("https://archive.org/download/nasa_eclips_022309/Nasa360_episode7_512kb.mp4", "NASA 360: Tecnología Espacial", "28 min"),
                Triple("https://archive.org/download/Apollo1116mmOnboardFilm/apollo11_6_1_512kb.mp4", "Misión Lunar a Bordo", "12 min")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_ac_${idx + 1}",
                    seriesId = "ser_apolo_ciencia",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Documental espacial y científico abierto.",
                    durationLabel = dur,
                    durationSeconds = 900L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8"
                )
            }
        )
    )
}
