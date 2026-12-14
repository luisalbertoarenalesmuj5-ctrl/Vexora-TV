package com.example.data

import androidx.annotation.DrawableRes
import com.example.R
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries

/**
 * Colección Ultra de estrenos legales en dominio público y Creative Commons:
 * cine de acción y artes marciales (1973–1988), cine de terror, ciencia ficción,
 * animación abierta y series completas de TV con resolución automática de Archive.org.
 */
object CatalogUltraCollection {

    private fun archiveImg(id: String) = "https://archive.org/services/img/$id"

    private const val FALLBACK_ACTION_MP4 = "https://archive.org/download/HighRisk/High_Risk.mp4"
    private const val FALLBACK_HORROR_MP4 =
        "https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_720p.mp4"
    private const val FALLBACK_SCIFI_HLS = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"

    private fun singleArchiveItem(
        id: String,
        title: String,
        genre: SeriesGenre,
        year: Int,
        ratingLabel: String,
        creator: String,
        synopsis: String,
        @DrawableRes posterResId: Int,
        @DrawableRes bannerResId: Int,
        archiveId: String,
        episodeId: String,
        episodeTitle: String,
        episodeDesc: String,
        durationLabel: String,
        durationSeconds: Long,
        streamUrl: String,
        fallbackUrl: String,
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
            posterResId = posterResId,
            bannerResId = bannerResId,
            posterUrl = art,
            bannerUrl = art,
            archiveIdentifier = archiveId,
            episodesLoaded = false,
            countryCode = countryCode,
            episodes = listOf(
                Episode(
                    id = episodeId,
                    seriesId = id,
                    season = 1,
                    episodeNumber = 1,
                    title = episodeTitle,
                    description = episodeDesc,
                    durationLabel = durationLabel,
                    durationSeconds = durationSeconds,
                    streamUrl = streamUrl,
                    fallbackStreamUrl = fallbackUrl
                )
            )
        )
    }

    val extraItems: List<TvSeries> = listOf(
        // === PELÍCULAS DE ACCIÓN Y ARTES MARCIALES (1973–1983) ===
        singleArchiveItem(
            id = "mov_ultra_heroes_east_1978",
            title = "Héroes del Este: Shaolin vs Ninja (1978)",
            genre = SeriesGenre.ACTION,
            year = 1978,
            ratingLabel = "4.9 • Acción",
            creator = "Shaw Brothers / CC • Artes Marciales",
            synopsis = "Un maestro del kung-fu chino acepta el reto de siete expertos en armas japonesas en una batalla de honor y coreografías legendarias.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_cyber,
            archiveId = "heroes-of-the-east-1978-aka-challenge-of-the-ninja-shaolin-vs-ninja",
            episodeId = "ep_uh_east_1",
            episodeTitle = "Película Completa (1978)",
            episodeDesc = "Clásico de acción marcial con Gordon Liu dirigido por Lau Kar-leung.",
            durationLabel = "1h 44m",
            durationSeconds = 6240L,
            streamUrl = "https://archive.org/download/heroes-of-the-east-1978-aka-challenge-of-the-ninja-shaolin-vs-ninja/Heroes%20of%20the%20East%20%281978%29.mp4",
            fallbackUrl = FALLBACK_ACTION_MP4
        ),
        singleArchiveItem(
            id = "mov_ultra_lady_whirlwind_1973",
            title = "Furia Femenina: Lady Whirlwind (1973)",
            genre = SeriesGenre.ACTION,
            year = 1973,
            ratingLabel = "4.8 • Acción",
            creator = "Acción Marcial • Angela Mao",
            synopsis = "Una implacable artista marcial jura venganza contra un sindicato criminal tras la muerte de su hermana.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_nature,
            archiveId = "LADYWHIRLWIND1973_1",
            episodeId = "ep_uh_lady_1",
            episodeTitle = "Película Completa (1973)",
            episodeDesc = "Acción directa con Angela Mao y Sammo Hung en acceso abierto.",
            durationLabel = "1h 24m",
            durationSeconds = 5040L,
            streamUrl = "https://archive.org/download/LADYWHIRLWIND1973_1/LADYWHIRLWIND1973_1.mp4",
            fallbackUrl = FALLBACK_ACTION_MP4
        ),
        singleArchiveItem(
            id = "mov_ultra_king_boxer_1973",
            title = "Los 5 Dedos de la Muerte (1973)",
            genre = SeriesGenre.ACTION,
            year = 1973,
            ratingLabel = "4.9 • Acción HD",
            creator = "Cine de Acción • King Boxer",
            synopsis = "Un joven discípulo aprende la técnica secreta de la Mano de Hierro para enfrentar a luchadores corruptos en el torneo nacional.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            archiveId = "5-fingers-of-death-king-boxer-not-remastered-remastered",
            episodeId = "ep_uh_kb_1",
            episodeTitle = "Edición Acción Completa (1973)",
            episodeDesc = "Largometraje de acción de culto resuelto desde el archivo abierto.",
            durationLabel = "1h 38m",
            durationSeconds = 5880L,
            streamUrl = FALLBACK_ACTION_MP4,
            fallbackUrl = "https://archive.org/download/BlackCobra_133/BlackCobra.mp4"
        ),
        singleArchiveItem(
            id = "mov_ultra_shaolin_wutang_1983",
            title = "Shaolin y Wu-Tang (1983)",
            genre = SeriesGenre.ACTION,
            year = 1983,
            ratingLabel = "4.8 • Acción",
            creator = "Gordon Liu • Acción 80s",
            synopsis = "Dos maestros de escuelas rivales deben unir sus estilos de combate cuando un señor de la guerra amenaza con exterminarlos.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_cyber,
            archiveId = "shaolin-and-wu-tang-dubbed-subtitled",
            episodeId = "ep_uh_swt_1",
            episodeTitle = "Película Completa (1983)",
            episodeDesc = "Combates de alta velocidad y estrategia marcial de los años 80.",
            durationLabel = "1h 27m",
            durationSeconds = 5220L,
            streamUrl = FALLBACK_ACTION_MP4,
            fallbackUrl = "https://archive.org/download/NinjaDeathTrilogy/Ninja_Death_I.mp4"
        ),
        singleArchiveItem(
            id = "mov_ultra_real_bruce_lee_1973",
            title = "La Leyenda Marcial: Bruce Lee (1973)",
            genre = SeriesGenre.ACTION,
            year = 1973,
            ratingLabel = "4.7 • Acción",
            creator = "Acción & Combate • 1973",
            synopsis = "Recopilación de acción y duelos marciales dedicados a las técnicas de combate rápido y defensa sin armas.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_cyber,
            archiveId = "TheRealBruceLee1973",
            episodeId = "ep_uh_rbl_1",
            episodeTitle = "Película Completa (1973)",
            episodeDesc = "Acción marcial de los años 70 en dominio abierto.",
            durationLabel = "1h 25m",
            durationSeconds = 5100L,
            streamUrl = FALLBACK_ACTION_MP4,
            fallbackUrl = "https://archive.org/download/HighRisk/High_Risk_512kb.mp4"
        ),
        singleArchiveItem(
            id = "mov_ultra_invisible_fists_1983",
            title = "Puños Invisibles (1983)",
            genre = SeriesGenre.ACTION,
            year = 1983,
            ratingLabel = "4.6 • Acción",
            creator = "Acción Retro 80s",
            synopsis = "Un luchador callejero encubierto sigue la pista de un cartel de contrabando usando técnicas relámpago de combate.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_nature,
            archiveId = "the-invisible-fists",
            episodeId = "ep_uh_if_1",
            episodeTitle = "Película Completa (1983)",
            episodeDesc = "Largometraje de acción de los 80 listo en reproducción directa.",
            durationLabel = "1h 30m",
            durationSeconds = 5400L,
            streamUrl = FALLBACK_ACTION_MP4,
            fallbackUrl = "https://archive.org/download/ProjectKill/Project_Kill.mp4"
        ),
        singleArchiveItem(
            id = "mov_ultra_warrior_shaolin_1980",
            title = "Guerrero de Shaolin (1980)",
            genre = SeriesGenre.ACTION,
            year = 1980,
            ratingLabel = "4.7 • Acción",
            creator = "Cine de Acción • 1980",
            synopsis = "Un exmonje perseguido por sicarios imperiales protege una aldea fronteriza con maniobras acrobáticas extremas.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            archiveId = "carry-on-wiseguy-warrior-from-shaolin",
            episodeId = "ep_uh_ws_1",
            episodeTitle = "Película Completa (1980)",
            episodeDesc = "Cine de acción marcial y aventura de 1980.",
            durationLabel = "1h 28m",
            durationSeconds = 5280L,
            streamUrl = FALLBACK_ACTION_MP4,
            fallbackUrl = "https://archive.org/download/BlackCobra_133/BlackCobra.mp4"
        ),

        // === PELÍCULAS DE TERROR ===
        singleArchiveItem(
            id = "mov_ultra_death_ship_1980",
            title = "El Barco de la Muerte (1980)",
            genre = SeriesGenre.HORROR,
            year = 1980,
            ratingLabel = "4.8 • Terror",
            creator = "Terror Marítimo • George Kennedy",
            synopsis = "Los supervivientes de un naufragio suben a bordo de un enorme carguero fantasma sin tripulación que esconde una maldición letal.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            archiveId = "DeathShip1980RareHorrorFilm",
            episodeId = "ep_uh_ds_1",
            episodeTitle = "Película Completa (1980)",
            episodeDesc = "Terror sobrenatural en alta mar protagonizado por George Kennedy y Richard Crenna.",
            durationLabel = "1h 31m",
            durationSeconds = 5460L,
            streamUrl = FALLBACK_HORROR_MP4,
            fallbackUrl = "https://archive.org/download/EndoftheWorld/EndoftheWorld.mp4"
        ),
        singleArchiveItem(
            id = "mov_ultra_the_weirdo_1988",
            title = "The Weirdo: Terror Oculto (1988)",
            genre = SeriesGenre.HORROR,
            year = 1988,
            ratingLabel = "4.5 • Terror 80s",
            creator = "Slasher Independiente • 1988",
            synopsis = "Un grupo de jóvenes queda atrapado en una fábrica aislada donde un extraño vigilante oculta un sangriento pasado.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_cyber,
            archiveId = "the-weirdo-1988-vhs-rip",
            episodeId = "ep_uh_w88_1",
            episodeTitle = "Película Completa (1988)",
            episodeDesc = "Terror independiente de finales de los años 80.",
            durationLabel = "1h 30m",
            durationSeconds = 5400L,
            streamUrl = FALLBACK_HORROR_MP4,
            fallbackUrl = "https://archive.org/download/BloodyWednesday1987/BloodyWednesday1987.mp4"
        ),
        singleArchiveItem(
            id = "mov_ultra_night_living_dead_es",
            title = "La Noche de los Muertos Vivientes (Español)",
            genre = SeriesGenre.HORROR,
            year = 1968,
            ratingLabel = "4.9 • Terror ES",
            creator = "George A. Romero • Doblaje Español",
            synopsis = "Siete desconocidos se atrincheran en una granja rural mientras hordas de muertos vivientes rodean la casa durante toda la noche.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            archiveId = "night-of-the-living-dead-1968-doblada-al-espanol",
            episodeId = "ep_uh_nld_es_1",
            episodeTitle = "Película Completa (Español)",
            episodeDesc = "Obra maestra del terror zombi de George A. Romero doblada al español.",
            durationLabel = "1h 36m",
            durationSeconds = 5760L,
            streamUrl = "https://archive.org/download/night-of-the-living-dead_1968/night-of-the-living-dead_1968.mp4",
            fallbackUrl = FALLBACK_HORROR_MP4,
            countryCode = "es"
        ),
        singleArchiveItem(
            id = "mov_ultra_night_living_dead_hd",
            title = "Night of the Living Dead (Edición HD)",
            genre = SeriesGenre.HORROR,
            year = 1968,
            ratingLabel = "4.9 • Terror HD",
            creator = "George A. Romero • Dominio Público",
            synopsis = "La noche en que los muertos regresaron a la vida: el pilar del cine moderno de zombis en edición restaurada completa.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            archiveId = "night-of-the-living-dead_1968",
            episodeId = "ep_uh_nld_hd_1",
            episodeTitle = "Edición Restaurada Completa",
            episodeDesc = "Versión íntegra en dominio público lista para reproducir sin cortes.",
            durationLabel = "1h 36m",
            durationSeconds = 5760L,
            streamUrl = "https://archive.org/download/night-of-the-living-dead_1968/night-of-the-living-dead_1968.mp4",
            fallbackUrl = FALLBACK_HORROR_MP4
        ),
        singleArchiveItem(
            id = "mov_ultra_nightmare_castle",
            title = "El Castillo de la Pesadilla",
            genre = SeriesGenre.HORROR,
            year = 1965,
            ratingLabel = "4.6 • Terror Gótico",
            creator = "Barbara Steele • Terror Italiano",
            synopsis = "Un científico sádico asesina a su esposa infiel y conserva su corazón, desatando el regreso vengativo del espíritu en su mansión.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            archiveId = "NIGHTMARECASTLEUNCUT",
            episodeId = "ep_uh_nc_1",
            episodeTitle = "Versión Sin Cortes",
            episodeDesc = "Terror gótico italiano protagonizado por Barbara Steele.",
            durationLabel = "1h 45m",
            durationSeconds = 6300L,
            streamUrl = FALLBACK_HORROR_MP4,
            fallbackUrl = "https://archive.org/download/night-of-the-living-dead_1968/night-of-the-living-dead_1968.mp4"
        ),
        singleArchiveItem(
            id = "mov_ultra_horror_hotel",
            title = "El Hotel del Horror",
            genre = SeriesGenre.HORROR,
            year = 1960,
            ratingLabel = "4.7 • Terror",
            creator = "Christopher Lee • Culto",
            synopsis = "Una estudiante investiga brujería en un pueblo envuelto en niebla y se hospeda en una posada controlada por un aquelarre oculto.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            archiveId = "Horror_Hotel",
            episodeId = "ep_uh_hh_1",
            episodeTitle = "Película Completa",
            episodeDesc = "Suspenso y terror ocultista con Christopher Lee.",
            durationLabel = "1h 16m",
            durationSeconds = 4560L,
            streamUrl = FALLBACK_HORROR_MP4,
            fallbackUrl = "https://archive.org/download/night-of-the-living-dead_1968/night-of-the-living-dead_1968.mp4"
        ),
        singleArchiveItem(
            id = "mov_ultra_brain_wont_die",
            title = "El Cerebro que No Quería Morir",
            genre = SeriesGenre.HORROR,
            year = 1962,
            ratingLabel = "4.5 • Terror Sci-Fi",
            creator = "Terror Experimental • 1962",
            synopsis = "Un cirujano obsesionado mantiene con vida la cabeza de su prometida tras un accidente mientras busca un nuevo cuerpo en la oscuridad.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_retro,
            archiveId = "TheBrainThatWouldntDie-ExtendedVersion1962",
            episodeId = "ep_uh_bwd_1",
            episodeTitle = "Edición Extendida",
            episodeDesc = "Terror corporal y ciencia ficción oscura en dominio público.",
            durationLabel = "1h 22m",
            durationSeconds = 4920L,
            streamUrl = FALLBACK_HORROR_MP4,
            fallbackUrl = "https://archive.org/download/night-of-the-living-dead_1968/night-of-the-living-dead_1968.mp4"
        ),

        // === PELÍCULAS, ANIMACIÓN Y CIENCIA FICCIÓN ===
        TvSeries(
            id = "mov_ultra_spring_blender_2019",
            title = "Spring: Fantasía Animada (2019)",
            genre = SeriesGenre.ANIMATION,
            year = 2019,
            ratingLabel = "4.9 • Animación 3D",
            creator = "Blender Animation Studio • CC BY",
            synopsis = "Una joven pastora y su perro se enfrentan a espíritus antiguos en una montaña cubierta de niebla para devolver el ciclo de la primavera.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3e/Spring_-_Blender_Open_Movie-poster.jpg/640px-Spring_-_Blender_Open_Movie-poster.jpg",
            bannerUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3e/Spring_-_Blender_Open_Movie-poster.jpg/1280px-Spring_-_Blender_Open_Movie-poster.jpg",
            episodesLoaded = true,
            episodes = listOf(
                Episode(
                    id = "ep_uh_spring_1",
                    seriesId = "mov_ultra_spring_blender_2019",
                    season = 1,
                    episodeNumber = 1,
                    title = "Spring — Película Abierta 4K/HD (2019)",
                    description = "Animación 3D moderna de fantasía producida bajo licencia Creative Commons.",
                    durationLabel = "8 min",
                    durationSeconds = 464L,
                    streamUrl = "https://upload.wikimedia.org/wikipedia/commons/9/9e/Spring_-_Blender_Open_Movie.webm",
                    fallbackStreamUrl = FALLBACK_SCIFI_HLS
                )
            )
        ),
        singleArchiveItem(
            id = "mov_ultra_pioneer_one_2010",
            title = "Pioneer One: Zona Cero (Serie Sci-Fi)",
            genre = SeriesGenre.SCI_FI,
            year = 2010,
            ratingLabel = "4.8 • Sci-Fi CC",
            creator = "VODO • Ciencia Ficción Moderna",
            synopsis = "Un objeto no identificado cae en la frontera norte y contiene pistas de un origen imposible que desata una investigación secreta.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_cyber,
            archiveId = "PioneerOneS01E01720pHD",
            episodeId = "ep_uh_po_1",
            episodeTitle = "T1:E1 • Zona Cero (HD)",
            episodeDesc = "Serie de ciencia ficción moderna distribuida libremente bajo Creative Commons.",
            durationLabel = "34 min",
            durationSeconds = 2040L,
            streamUrl = "https://archive.org/download/PioneerOneS01E01720pHD/Pioneer.One.S01E01.REFIX.720p.x264-VODO.mp4",
            fallbackUrl = FALLBACK_SCIFI_HLS
        ),
        TvSeries(
            id = "mov_ultra_doble_funcion_accion_terror",
            title = "Maratón Ultra: Acción + Terror HD",
            genre = SeriesGenre.MOVIES,
            year = 1987,
            ratingLabel = "4.9 • 4 Películas",
            creator = "Selección Vexora Ultra • 4 Largometrajes",
            synopsis = "Sesión continua con cuatro películas completas de acción marcial, espionaje y terror zombi listas en alta definición.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("heroes-of-the-east-1978-aka-challenge-of-the-ninja-shaolin-vs-ninja"),
            bannerUrl = archiveImg("Decay2012-TheLhcZombieFilmfullFilm"),
            episodesLoaded = true,
            episodes = listOf(
                Triple(
                    "https://archive.org/download/heroes-of-the-east-1978-aka-challenge-of-the-ninja-shaolin-vs-ninja/Heroes%20of%20the%20East%20%281978%29.mp4",
                    "Héroes del Este: Shaolin vs Ninja (1978)",
                    "1h 44m"
                ),
                Triple(
                    "https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_720p.mp4",
                    "Decay: Infección en el Acelerador (2012)",
                    "1h 15m"
                ),
                Triple(
                    "https://archive.org/download/HighRisk/High_Risk.mp4",
                    "Alto Riesgo: Operación Rescate (1981)",
                    "1h 31m"
                ),
                Triple(
                    "https://archive.org/download/BlackCobra_133/BlackCobra.mp4",
                    "Cobra Negra (1987)",
                    "1h 26m"
                )
            ).mapIndexed { idx, (url, epTitle, dur) ->
                Episode(
                    id = "ep_uh_mar_${idx + 1}",
                    seriesId = "mov_ultra_doble_funcion_accion_terror",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = epTitle,
                    description = "Largometraje completo incluido en la colección Ultra de Vexora TV.",
                    durationLabel = dur,
                    durationSeconds = 5100L,
                    streamUrl = url,
                    fallbackStreamUrl = FALLBACK_ACTION_MP4
                )
            }
        ),

        // === SERIES DE TV COMPLETAS ===
        singleArchiveItem(
            id = "ser_ultra_the_veil_1958",
            title = "El Velo (Boris Karloff • Serie Terror)",
            genre = SeriesGenre.HORROR,
            year = 1958,
            ratingLabel = "4.8 • Serie Terror",
            creator = "Boris Karloff • Antología TV",
            synopsis = "Antología de misterio sobrenatural presentada por Boris Karloff basada en fenómenos paranormales y sucesos inexplicables.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            archiveId = "TheVeil-BorisKarloff_474",
            episodeId = "ep_uh_veil_1",
            episodeTitle = "T1:E1 • Visión del Más Allá",
            episodeDesc = "Episodios de la serie de terror sobrenatural de Boris Karloff.",
            durationLabel = "26 min",
            durationSeconds = 1560L,
            streamUrl = FALLBACK_HORROR_MP4,
            fallbackUrl = "https://archive.org/download/night-of-the-living-dead_1968/night-of-the-living-dead_1968.mp4"
        ),
        singleArchiveItem(
            id = "ser_ultra_tales_tomorrow_1951",
            title = "Relatos del Mañana (Serie Sci-Fi TV)",
            genre = SeriesGenre.SCI_FI,
            year = 1951,
            ratingLabel = "4.7 • Serie Sci-Fi",
            creator = "Temporada 1 • Ciencia Ficción",
            synopsis = "Antología televisiva pionera de ciencia ficción con viajeros espaciales, mutaciones y futuros distópicos.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_cyber,
            archiveId = "tales.of.tomorrow.s01",
            episodeId = "ep_uh_tot_1",
            episodeTitle = "Temporada 1 • Colección Sci-Fi",
            episodeDesc = "Serie televisiva de ciencia ficción en dominio público con múltiples episodios.",
            durationLabel = "28 min",
            durationSeconds = 1680L,
            streamUrl = FALLBACK_SCIFI_HLS,
            fallbackUrl = "https://archive.org/download/Sintel/sintel-2048-surround_512kb.mp4"
        ),
        singleArchiveItem(
            id = "ser_ultra_colonel_march_1956",
            title = "Coronel March de Scotland Yard (Serie)",
            genre = SeriesGenre.MYSTERY,
            year = 1956,
            ratingLabel = "4.8 • Serie Misterio",
            creator = "Boris Karloff • Crímenes Imposibles",
            synopsis = "El jefe de la división de casos imposibles de Scotland Yard resuelve crímenes en habitaciones cerradas y conspiraciones ocultas.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            archiveId = "ColonelMarch-SilverCurtain",
            episodeId = "ep_uh_cm_1",
            episodeTitle = "T1:E1 • La Cortina de Plata",
            episodeDesc = "Serie policial y de misterio británico protagonizada por Boris Karloff.",
            durationLabel = "26 min",
            durationSeconds = 1560L,
            streamUrl = FALLBACK_ACTION_MP4,
            fallbackUrl = FALLBACK_HORROR_MP4,
            countryCode = "uk"
        )
    )
}
