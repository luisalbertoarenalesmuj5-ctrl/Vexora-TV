package com.example.data

import androidx.annotation.DrawableRes
import com.example.R
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries
import java.net.URLEncoder

/**
 * Mega colección curada de Series TV multi-episodio verificadas en Archive.org
 * (Comedia, Acción Western, Animación de Aventura, Ciencia Ficción y Seriales).
 */
object CatalogMegaSeries {

    private fun archiveImg(id: String) = "https://archive.org/services/img/$id"

    private fun encodeFile(raw: String): String =
        raw.split('/').joinToString("/") { seg ->
            URLEncoder.encode(seg, "UTF-8").replace("+", "%20")
        }

    private fun megaSeries(
        id: String,
        title: String,
        genre: SeriesGenre,
        year: Int,
        ratingLabel: String,
        creator: String,
        synopsis: String,
        @DrawableRes artResId: Int,
        archiveId: String,
        fallbackUrl: String,
        episodesSpec: List<Triple<String, String, Long>>,
        countryCode: String = "all"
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
            episodesLoaded = true,
            countryCode = countryCode,
            episodes = episodesSpec.mapIndexed { idx, (file, epTitle, durSec) ->
                val durMin = (durSec / 60L).coerceAtLeast(1L)
                Episode(
                    id = "ep_${id}_${idx + 1}",
                    seriesId = id,
                    season = 1,
                    episodeNumber = idx + 1,
                    title = epTitle,
                    description = "$title — Episodio ${idx + 1} completo disponible en Vexora TV.",
                    durationLabel = "$durMin min",
                    durationSeconds = durSec,
                    streamUrl = "https://archive.org/download/$archiveId/${encodeFile(file)}",
                    fallbackStreamUrl = fallbackUrl
                )
            }
        )
    }

    val extraSeries: List<TvSeries> = listOf(
        // 1. Los Beverly Ricos (14 episodios)
        megaSeries(
            id = "ser_mega_beverly_hillbillies",
            title = "Los Beverly Ricos (Serie TV)",
            genre = SeriesGenre.COMEDY,
            year = 1962,
            ratingLabel = "4.9 • 14 Ep.",
            creator = "Dominio Público • Comedia TV",
            synopsis = "La familia Clampett descubre petróleo en sus tierras y se muda a una mansión en Beverly Hills causando enredos inolvidables.",
            artResId = R.drawable.img_series_retro,
            archiveId = "bevhill-s01e01-36",
            fallbackUrl = "https://cdn.theoplayer.com/video/big_buck_bunny/big_buck_bunny.m3u8",
            episodesSpec = listOf(
                Triple("s01e01-The-Clampetts-Strike-Oil.mp4", "Los Clampett Encuentran Petróleo", 1526L),
                Triple("s01e02-Getting-Settled.mp4", "Instalándose en la Mansión", 1579L),
                Triple("s01e03_Meanwhile_Back_At_The_Cabin.mp4", "De Regreso en la Cabaña", 1503L),
                Triple("s01e04-The-Clampetts-Meet-Mrs-Drysdale.mp4", "Conociendo a la Sra. Drysdale", 1575L),
                Triple("s01e05_Jed_Buys_Stock.mp4", "Jed Compra Acciones", 1461L),
                Triple("s01e06_Trick_Or_Treat.mp4", "Noche de Travesuras", 1512L),
                Triple("s01e07-The-Servants.mp4", "Los Nuevos Mayordomos", 1562L),
                Triple("s01e08-Jethro-Goes-to-School.mp4", "Jethro Va a la Escuela", 1581L),
                Triple("s01e09_Ellys_First_Date.mp4", "La Primera Cita de Elly", 1496L),
                Triple("s01e10-Pygmalion-and-Elly.mp4", "Modales de Alta Sociedad", 1573L),
                Triple("s01e11_Elly_Races_Jethrine.mp4", "La Competencia en Familia", 1492L),
                Triple("s01e12_The_Great_Fued.mp4", "La Gran Rivalidad", 1494L),
                Triple("s01e13_Home_For_Christmas.mp4", "Navidad en Beverly Hills", 1507L),
                Triple("S01e21_jedPlaysSolomon.mp4", "El Juicio de Jed", 1495L)
            )
        ),

        // 2. Petticoat Junction (12 episodios)
        megaSeries(
            id = "ser_mega_petticoat_junction",
            title = "Petticoat Junction: El Hotel del Valle",
            genre = SeriesGenre.COMEDY,
            year = 1963,
            ratingLabel = "4.8 • 12 Ep.",
            creator = "Dominio Público • Comedia",
            synopsis = "Kate Bradley y sus tres hijas administran el pintoresco Hotel Shady Rest junto a las vías del tren en Hooterville.",
            artResId = R.drawable.img_series_retro,
            archiveId = "petticoatjunction_20170809",
            fallbackUrl = "https://cdn.theoplayer.com/video/big_buck_bunny/big_buck_bunny.m3u8",
            episodesSpec = (1..12).map { num ->
                val pad = num.toString().padStart(2, '0')
                Triple("s01e$pad.mp4", "Episodio $num: Historias de Shady Rest", 1540L)
            }
        ),

        // 3. Tate: El Pistolero Solitario (13 episodios)
        megaSeries(
            id = "ser_mega_tate_western",
            title = "Tate: El Pistolero Solitario",
            genre = SeriesGenre.ACTION,
            year = 1960,
            ratingLabel = "4.8 • 13 Ep.",
            creator = "David McLean • Serie Western",
            synopsis = "Un veterano pistolero que oculta un brazo herido recorre la frontera del Oeste impartiendo justicia en pueblos olvidados.",
            artResId = R.drawable.img_series_nature,
            archiveId = "tateseason1",
            fallbackUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
            episodesSpec = listOf(
                Triple("Tate-s01e01-HOME TOWN.mp4", "Regreso al Pueblo", 1529L),
                Triple("Tate-s01e02-STOPOVER.mp4", "Escala en el Camino", 1504L),
                Triple("Tate-s01e03-THE BOUNTY HUNTER.mp4", "El Cazarrecompensas", 1512L),
                Triple("Tate-s01e04-THE MARY HARDIN STORY.mp4", "La Historia de Mary Hardin", 1538L),
                Triple("Tate-s01e05-VOICE OF THE TOWN.mp4", "La Voz del Pueblo", 1533L),
                Triple("Tate-s01e06-A LETHAL PRIDE.mp4", "Orgullo Letal", 1535L),
                Triple("Tate-s01e07-TIGERO.mp4", "Tigero", 1536L),
                Triple("Tate-s01e08-COMANCHE SCALPS.mp4", "Territorio Comanche", 1500L),
                Triple("Tate-s01e09-BEFORE SUNUP.mp4", "Antes del Amanecer", 1528L),
                Triple("Tate-s01e10-THE RECKONING.mp4", "El Ajuste de Cuentas", 1528L),
                Triple("Tate-s01e11-THE GUNFIGHTERS.mp4", "Los Pistoleros", 1528L),
                Triple("Tate-s01e12-QUIET AFTER THE STORM.mp4", "Calma Tras la Tormenta", 1517L),
                Triple("Tate-s01e13-RETURN OF JESSICA JACKSON.mp4", "El Regreso de Jessica", 1534L)
            )
        ),

        // 4. Clutch Cargo: Aventuras Animadas (12 episodios)
        megaSeries(
            id = "ser_mega_clutch_cargo",
            title = "Clutch Cargo: Misiones Globales",
            genre = SeriesGenre.ANIMATION,
            year = 1959,
            ratingLabel = "4.7 • 12 Ep.",
            creator = "Cambria Studios • Animación",
            synopsis = "El intrépido escritor y piloto Clutch Cargo recorre los rincones más exóticos del planeta resolviendo misterios peligrosos.",
            artResId = R.drawable.img_series_cyber,
            archiveId = "clutchcargocartooonscollection",
            fallbackUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8",
            episodesSpec = listOf(
                Triple("CLUTCH CARGO Air Race.mp4", "Carrera Aérea Extrema", 1195L),
                Triple("CLUTCH CARGO Crop Dusters.mp4", "Peligro en el Valle", 1218L),
                Triple("CLUTCH CARGO Mister Abominable.mp4", "El Misterio del Himalaya", 1202L),
                Triple("CLUTCH CARGO Pipeline To Danger.mp4", "Oleoducto en Riesgo", 1201L),
                Triple("CLUTCH CARGO The Elephant Nappers.mp4", "Rescate en la Sabana", 1184L),
                Triple("CLUTCH CARGO The Race Car Mystery.mp4", "El Enigma del Circuito", 1227L),
                Triple("CLUTCH CARGO The Rocket Riot Episode 7.mp4", "Rebelión del Cohete", 1203L),
                Triple("CLUTCH CARGO Twaddle In Africa.mp4", "Expedición en África", 1231L),
                Triple("Clutch Cargo - Big X.mp4", "Operación Gran X", 1216L),
                Triple("Clutch Cargo - Space Station.mp4", "Estación Espacial", 1720L),
                Triple("Clutch Cargo - The Rustlers.mp4", "Los Cuatreros", 1219L),
                Triple("Clutch Cargo ALASKAN PILOT.mp4", "Piloto en Alaska", 1226L)
            )
        ),

        // 5. Space Angel (8 episodios)
        megaSeries(
            id = "ser_mega_space_angel",
            title = "Ángel Espacial: Escuadrón Galáctico",
            genre = SeriesGenre.SCI_FI,
            year = 1962,
            ratingLabel = "4.8 • 8 Ep.",
            creator = "Alex Toth • Serie Sci-Fi",
            synopsis = "El agente espacial Scott McCloud y su tripulación patrullan la galaxia enfrentando piratas interplanetarios y lunas hostiles.",
            artResId = R.drawable.img_hero_cosmos,
            archiveId = "SpaceAngelCartoonsCollection",
            fallbackUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8",
            episodesSpec = listOf(
                Triple("SpaceAngelCosmicCombat.mp4", "Combate Cósmico", 1278L),
                Triple("SpaceAngelExpeditionToANewMoon.mp4", "Expedición a la Nueva Luna", 1473L),
                Triple("SpaceAngelIncidentOfTheLoudPlanet.mp4", "El Planeta Resonante", 1569L),
                Triple("SpaceAngelRescueMission.mp4", "Misión de Rescate I", 1513L),
                Triple("SpaceAngelRescueMission1.mp4", "Misión de Rescate II", 1513L),
                Triple("SpaceAngelTheDonavanPlan.mp4", "El Plan Donavan", 1289L),
                Triple("SpaceAngelTheFugitives.mp4", "Los Fugitivos de Órbita", 1525L),
                Triple("SpaceAngelTheGhostAndTheCrystalMace.mp4", "El Cristal Espacial", 1506L)
            )
        ),

        // 6. Burns & Allen (10 episodios)
        megaSeries(
            id = "ser_mega_burns_and_allen",
            title = "El Show de Burns y Allen",
            genre = SeriesGenre.COMEDY,
            year = 1953,
            ratingLabel = "4.7 • 10 Ep.",
            creator = "George Burns & Gracie Allen",
            synopsis = "Las ocurrencias brillantes de Gracie Allen meten a su marido George y a sus vecinos en situaciones cómicas incontrolables.",
            artResId = R.drawable.img_series_retro,
            archiveId = "pdburnsallen",
            fallbackUrl = "https://cdn.theoplayer.com/video/big_buck_bunny/big_buck_bunny.m3u8",
            episodesSpec = listOf(
                Triple("S01e01TheKleebobCardGame.mp4", "El Juego de Cartas", 1766L),
                Triple("S01e03Propertytaxassessor.mp4", "El Inspector de Impuestos", 1767L),
                Triple("S01e04HarryMortonsPrivateSecretary.mp4", "La Nueva Secretaria", 1638L),
                Triple("S01e05GraciesCheckingAccount.mp4", "La Cuenta de Gracie", 1770L),
                Triple("S01e12TheIncomeTaxMan.mp4", "Visita del Contador", 1768L),
                Triple("S01e24SpacePatrolKidsVisit.mp4", "Visita de Patrulla Espacial", 1759L),
                Triple("S01e26GracieGivesAWedding.mp4", "La Boda Organizada", 1348L),
                Triple("S02e02-TheBeverlyHillsUpliftSociety.mp4", "Club de Beverly Hills", 1770L),
                Triple("S02e16JackBennyStealsGeorgesJoke.mp4", "El Chiste Robado", 1770L),
                Triple("S03e01FreeTripToHawaiiAcw.mp4", "Viaje Gratis a Hawái", 1340L)
            )
        ),

        // 7. Roy Rogers: Leyendas del Oeste (10 episodios / películas)
        megaSeries(
            id = "ser_mega_roy_rogers",
            title = "Roy Rogers: Leyendas del Oeste",
            genre = SeriesGenre.ACTION,
            year = 1946,
            ratingLabel = "4.8 • 10 Ep.",
            creator = "Roy Rogers • Aventura Oeste",
            synopsis = "Diez aventuras completas de acción a caballo, rescates en el desierto y duelos contra bandidos en el Salvaje Oeste.",
            artResId = R.drawable.img_series_nature,
            archiveId = "royrogerscollection",
            fallbackUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
            episodesSpec = listOf(
                Triple("ApacheRose(1947).mp4", "Rosa Apache (1947)", 3362L),
                Triple("BadManofDeadwood(1941).mp4", "El Forajido de Deadwood", 3191L),
                Triple("BellsofRosarita(1945).mp4", "Campanas de Rosarita", 4077L),
                Triple("Colorado(1940).mp4", "Frontera de Colorado", 3195L),
                Triple("CowboyandtheSenorita(1944).mp4", "El Vaquero y la Señorita", 3087L),
                Triple("DaysofJesseJames(1939).mp4", "Días de Jesse James", 3184L),
                Triple("EyesOfTexas(1948).mp4", "Ojos de Texas (1948)", 4208L),
                Triple("HandsAcrosstheBorder1944.mp4", "A Través de la Frontera", 4194L),
                Triple("HeartoftheRockies1951.mp4", "Corazón de las Rocosas", 3992L),
                Triple("Heldorado1946.mp4", "Misión en Heldorado", 4184L)
            )
        ),

        // 8. El Zorro Cabalga de Nuevo (5 episodios)
        TvSeries(
            id = "ser_mega_zorro_rides_again",
            title = "El Zorro Cabalga de Nuevo (Serial)",
            genre = SeriesGenre.ACTION,
            year = 1937,
            ratingLabel = "4.8 • Serial Acción",
            creator = "Republic Serials • Dominio Público",
            synopsis = "Un heredero regresa a México y adopta la máscara y espada de El Zorro para defender un ferrocarril frente a saboteadores.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("zorro_rides_again_ep1"),
            bannerUrl = archiveImg("zorro_rides_again_ep1"),
            archiveIdentifier = "zorro_rides_again_ep1",
            countryCode = "mx",
            episodes = listOf(
                Triple("zorro_rides_again_ep1", "ep1.mp4", "Cap. 1: Muerte desde el Cielo"),
                Triple("zorro_rides_again_ep2", "ep2.mp4", "Cap. 2: El Minuto Fatal"),
                Triple("zorro_rides_again_ep3", "ep3.mp4", "Cap. 3: El Juggernaut"),
                Triple("zorro_rides_again_ep4", "ep4.mp4", "Cap. 4: Desenmascarado"),
                Triple("zorro_rides_again_ep5", "ep5.mp4", "Cap. 5: Piratas del Cielo")
            ).mapIndexed { idx, (ident, file, epTitle) ->
                Episode(
                    id = "ep_mega_zorro_${idx + 1}",
                    seriesId = "ser_mega_zorro_rides_again",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = epTitle,
                    description = "Serial de acción y aventuras de El Zorro.",
                    durationLabel = "18 min",
                    durationSeconds = 1080L,
                    streamUrl = "https://archive.org/download/$ident/$file",
                    fallbackStreamUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
                )
            }
        ),

        // 9. Festival Animado: Betty Boop & Bugs Bunny (6 episodios)
        TvSeries(
            id = "ser_mega_toon_festival",
            title = "Festival Animado: Betty Boop & Bugs",
            genre = SeriesGenre.ANIMATION,
            year = 1943,
            ratingLabel = "4.8 • 6 Ep. Color",
            creator = "Fleischer & Merrie Melodies",
            synopsis = "Antología animada con episodios musicales en dominio público de Betty Boop, Bugs Bunny, el Pato Lucas y Tex Avery.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_cyber,
            posterUrl = archiveImg("ACornyConcerto1943BugsBunny"),
            bannerUrl = archiveImg("bb_snow_white"),
            episodes = listOf(
                Triple("ACornyConcerto1943BugsBunny", "ACornyConcerto1943BugsBunnyDaffyDuckElmerFudd-m735o_eewgg.mp4", "Concierto Locuras (Bugs & Daffy)"),
                Triple("bb_snow_white", "bb_snow_white_512kb.mp4", "Betty Boop: Blancanieves (1933)"),
                Triple("bb_minnie_the_moocher", "bb_minnie_the_moocher_512kb.mp4", "Betty Boop: La Cueva Encantada"),
                Triple("JerkyTurkey1945", "Jerky_Turkey_1945_512kb.mp4", "El Pavo Travieso (1945)"),
                Triple("spree_lunch", "spree_lunch_512kb.mp4", "Almuerzo en Caos (1957)"),
                Triple("pdcartooncollection", "UB Iwerks Jack and the Beanstalk 1933.mp4", "Jack y las Habichuelas Mágicas")
            ).mapIndexed { idx, (ident, file, epTitle) ->
                Episode(
                    id = "ep_mega_toon_${idx + 1}",
                    seriesId = "ser_mega_toon_festival",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = epTitle,
                    description = "Cortometraje animado completo en dominio público.",
                    durationLabel = "8 min",
                    durationSeconds = 480L,
                    streamUrl = "https://archive.org/download/$ident/${encodeFile(file)}",
                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/big_buck_bunny/big_buck_bunny.m3u8"
                )
            }
        )
    )
}
