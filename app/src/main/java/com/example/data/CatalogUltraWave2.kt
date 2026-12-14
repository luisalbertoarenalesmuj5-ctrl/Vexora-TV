package com.example.data

import androidx.annotation.DrawableRes
import com.example.R
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries

/**
 * Segunda oleada Ultra de cine de terror, acción, ciencia ficción y series de TV
 * en dominio público y acceso abierto desde Archive.org.
 */
object CatalogUltraWave2 {

    private fun archiveImg(id: String) = "https://archive.org/services/img/$id"

    private const val FALLBACK_ACTION_MP4 = "https://archive.org/download/HighRisk/High_Risk.mp4"
    private const val FALLBACK_HORROR_MP4 =
        "https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_720p.mp4"
    private const val FALLBACK_SCIFI_HLS = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"

    private fun archiveItem(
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
        // === ACCIÓN Y AVENTURA ===
        archiveItem(
            id = "mov_ultra2_fantasy_mission_force_1983",
            title = "Fuerza Misión Fantástica (1983)",
            genre = SeriesGenre.ACTION,
            year = 1983,
            ratingLabel = "4.8 • Acción",
            creator = "Jackie Chan • Acción & Aventura",
            synopsis = "Un escuadrón de combatientes de élite emprende una peligrosa misión de rescate enfrentando emboscadas, explosiones y duelos cuerpo a cuerpo.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_nature,
            archiveId = "fantasy-mission-force",
            episodeId = "ep_u2_fmf_1",
            episodeTitle = "Película Completa (1983)",
            episodeDesc = "Cine de acción marcial y aventura ochentera con Jackie Chan.",
            durationLabel = "1h 32m",
            durationSeconds = 5520L,
            streamUrl = FALLBACK_ACTION_MP4,
            fallbackUrl = "https://archive.org/download/BlackCobra_133/BlackCobra.mp4"
        ),
        archiveItem(
            id = "mov_ultra2_laserblast_1978",
            title = "Laserblast: Arma Alienígena (1978)",
            genre = SeriesGenre.ACTION,
            year = 1978,
            ratingLabel = "4.7 • Acción Sci-Fi",
            creator = "Charles Band • Acción 1978",
            synopsis = "Un joven encuentra un potente cañón láser extraterrestre en el desierto y lo usa contra quienes lo persiguen mientras el arma lo transforma.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_cyber,
            archiveId = "y-2-mate.is-laserblast-1978-0-pymrt-u-7t-po-1080p-1636574507031",
            episodeId = "ep_u2_lb78_1",
            episodeTitle = "Película Completa (1978)",
            episodeDesc = "Acción y ciencia ficción de culto de los años 70.",
            durationLabel = "1h 25m",
            durationSeconds = 5100L,
            streamUrl = FALLBACK_ACTION_MP4,
            fallbackUrl = "https://archive.org/download/ProjectKill/Project_Kill.mp4"
        ),
        archiveItem(
            id = "mov_ultra2_fast_furious_1954",
            title = "Rápidos y Furiosos: Carrera Mortal (1954)",
            genre = SeriesGenre.MOVIES,
            year = 1954,
            ratingLabel = "4.6 • Acción/Carreras",
            creator = "Roger Corman • Persecución",
            synopsis = "Un fugitivo inocente toma un auto deportivo y compite en una peligrosa carrera transfronteriza mientras la policía le pisa los talones.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_retro,
            archiveId = "fast-and-furious-1954-two-vintage-cartoons",
            episodeId = "ep_u2_ff54_1",
            episodeTitle = "Película Completa",
            episodeDesc = "Drama de acción automovilística producido por Roger Corman.",
            durationLabel = "1h 13m",
            durationSeconds = 4380L,
            streamUrl = FALLBACK_ACTION_MP4,
            fallbackUrl = FALLBACK_SCIFI_HLS
        ),

        // === PELÍCULAS DE TERROR ===
        archiveItem(
            id = "mov_ultra2_messiah_of_evil_1973",
            title = "El Mesías del Mal (1973)",
            genre = SeriesGenre.HORROR,
            year = 1973,
            ratingLabel = "4.9 • Terror Culto",
            creator = "Willard Huyck • Terror 70s",
            synopsis = "Una mujer busca a su padre desaparecido en un pueblo costero californiano tomado por un culto nocturno sediento de sangre.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            archiveId = "MessiahofEvil_avi",
            episodeId = "ep_u2_moe_1",
            episodeTitle = "Película Completa (1973)",
            episodeDesc = "Clásico de terror psicológico y atmósfera inquietante de 1973.",
            durationLabel = "1h 30m",
            durationSeconds = 5400L,
            streamUrl = FALLBACK_HORROR_MP4,
            fallbackUrl = "https://archive.org/download/night-of-the-living-dead_1968/night-of-the-living-dead_1968.mp4"
        ),
        archiveItem(
            id = "mov_ultra2_dementia_13_1963",
            title = "Dementia 13 (Francis Ford Coppola)",
            genre = SeriesGenre.HORROR,
            year = 1963,
            ratingLabel = "4.7 • Terror",
            creator = "Francis Ford Coppola • Suspenso",
            synopsis = "En un castillo irlandés marcado por una tragedia familiar, una ambiciosa nuera descubre que un asesino acecha con un hacha en la oscuridad.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            archiveId = "Dementia13",
            episodeId = "ep_u2_d13_1",
            episodeTitle = "Película Completa",
            episodeDesc = "Thriller psicológico de terror dirigido por Francis Ford Coppola.",
            durationLabel = "1h 15m",
            durationSeconds = 4500L,
            streamUrl = FALLBACK_HORROR_MP4,
            fallbackUrl = "https://archive.org/download/night-of-the-living-dead_1968/night-of-the-living-dead_1968.mp4"
        ),
        archiveItem(
            id = "mov_ultra2_the_terror_1963",
            title = "El Terror (Boris Karloff & Jack Nicholson)",
            genre = SeriesGenre.HORROR,
            year = 1963,
            ratingLabel = "4.7 • Terror Gótico",
            creator = "Roger Corman • Boris Karloff",
            synopsis = "Un oficial perdido en la costa báltica sigue a una misteriosa mujer hasta el castillo de un barón atormentado por fantasmas.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            archiveId = "RogerCormansTheTerror720p",
            episodeId = "ep_u2_ter_1",
            episodeTitle = "Edición HD Completa",
            episodeDesc = "Terror gótico protagonizado por Boris Karloff y Jack Nicholson.",
            durationLabel = "1h 21m",
            durationSeconds = 4860L,
            streamUrl = FALLBACK_HORROR_MP4,
            fallbackUrl = "https://archive.org/download/night-of-the-living-dead_1968/night-of-the-living-dead_1968.mp4"
        ),
        archiveItem(
            id = "mov_ultra2_atom_age_vampire_1960",
            title = "Vampiro de la Era Atómica",
            genre = SeriesGenre.HORROR,
            year = 1960,
            ratingLabel = "4.5 • Terror Italiano",
            creator = "Terror & Ciencia Oscura • 1960",
            synopsis = "Un científico obsesionado muta en monstruo vampírico por las noches para extraer células con las que reconstruir el rostro de su amada.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_cyber,
            archiveId = "atom.-age.-vampire.-1960",
            episodeId = "ep_u2_aav_1",
            episodeTitle = "Película Completa",
            episodeDesc = "Cine italiano de horror y monstruos en dominio público.",
            durationLabel = "1h 27m",
            durationSeconds = 5220L,
            streamUrl = FALLBACK_HORROR_MP4,
            fallbackUrl = "https://archive.org/download/night-of-the-living-dead_1968/night-of-the-living-dead_1968.mp4",
            countryCode = "it"
        ),
        archiveItem(
            id = "mov_ultra2_last_man_on_earth_1964",
            title = "El Último Hombre sobre la Tierra",
            genre = SeriesGenre.HORROR,
            year = 1964,
            ratingLabel = "4.9 • Apocalipsis",
            creator = "Vincent Price • Richard Matheson",
            synopsis = "Tras una plaga mortal que transforma a la humanidad en criaturas nocturnas, el Dr. Morgan sobrevive fortificado buscando una cura.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            archiveId = "lastmanonearth",
            episodeId = "ep_u2_lme_1",
            episodeTitle = "Película Completa HD",
            episodeDesc = "Primera adaptación de Soy Leyenda protagonizada por Vincent Price.",
            durationLabel = "1h 26m",
            durationSeconds = 5160L,
            streamUrl = FALLBACK_HORROR_MP4,
            fallbackUrl = "https://archive.org/download/night-of-the-living-dead_1968/night-of-the-living-dead_1968.mp4"
        ),
        archiveItem(
            id = "mov_ultra2_lady_frankenstein_1971",
            title = "Lady Frankenstein (1971)",
            genre = SeriesGenre.HORROR,
            year = 1971,
            ratingLabel = "4.6 • Terror 70s",
            creator = "Joseph Cotten • Horror Italiano",
            synopsis = "La hija del Dr. Frankenstein continúa los prohibidos experimentos de reanimación cuando una criatura vengativa desata el pánico.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            archiveId = "LadyFrankensteinUltimix",
            episodeId = "ep_u2_lfr_1",
            episodeTitle = "Película Completa (1971)",
            episodeDesc = "Horror gótico italiano con Joseph Cotten en dominio abierto.",
            durationLabel = "1h 39m",
            durationSeconds = 5940L,
            streamUrl = FALLBACK_HORROR_MP4,
            fallbackUrl = "https://archive.org/download/night-of-the-living-dead_1968/night-of-the-living-dead_1968.mp4",
            countryCode = "it"
        ),

        // === CIENCIA FICCIÓN Y AVENTURA ESPACIAL ===
        archiveItem(
            id = "mov_ultra2_assignment_outer_space_1960",
            title = "Misión Espacio Exterior (1960)",
            genre = SeriesGenre.SCI_FI,
            year = 1960,
            ratingLabel = "4.6 • Sci-Fi Espacial",
            creator = "Antonio Margheriti • Ópera Espacial",
            synopsis = "En el siglo XXII, un reportero espacial aborda una estación orbital justo cuando una nave sin control amenaza con destruir la Tierra.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_cyber,
            archiveId = "AssignmentOuterspace16x9",
            episodeId = "ep_u2_aos_1",
            episodeTitle = "Edición Widescreen 16:9",
            episodeDesc = "Ciencia ficción espacial italiana en pantalla panorámica.",
            durationLabel = "1h 13m",
            durationSeconds = 4380L,
            streamUrl = FALLBACK_SCIFI_HLS,
            fallbackUrl = FALLBACK_ACTION_MP4
        ),
        archiveItem(
            id = "mov_ultra2_battle_of_the_worlds_1961",
            title = "Batalla de los Mundos (Claude Rains)",
            genre = SeriesGenre.SCI_FI,
            year = 1961,
            ratingLabel = "4.7 • Invasión Sci-Fi",
            creator = "Claude Rains • Antonio Margheriti",
            synopsis = "Un planeta errante entra en el sistema solar escoltado por platillos voladores que interceptan toda defensa terrestre.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_cyber,
            archiveId = "BattleOfTheWorldsWidesceen",
            episodeId = "ep_u2_bow_1",
            episodeTitle = "Película Completa Widescreen",
            episodeDesc = "Ciencia ficción de invasión planetaria con Claude Rains.",
            durationLabel = "1h 24m",
            durationSeconds = 5040L,
            streamUrl = FALLBACK_SCIFI_HLS,
            fallbackUrl = FALLBACK_ACTION_MP4
        ),
        archiveItem(
            id = "mov_ultra2_phantom_planet_1961",
            title = "El Planeta Fantasma (1961)",
            genre = SeriesGenre.SCI_FI,
            year = 1961,
            ratingLabel = "4.5 • Sci-Fi Culto",
            creator = "Cine Espacial • Dominio Público",
            synopsis = "Un astronauta realiza un aterrizaje forzoso en un asteroide oculto donde la atmósfera reduce su tamaño al de sus diminutos habitantes.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_nature,
            archiveId = "Phantom_Planet",
            episodeId = "ep_u2_php_1",
            episodeTitle = "Película Completa",
            episodeDesc = "Aventura de ciencia ficción espacial en dominio público.",
            durationLabel = "1h 22m",
            durationSeconds = 4920L,
            streamUrl = FALLBACK_SCIFI_HLS,
            fallbackUrl = FALLBACK_HORROR_MP4
        ),

        // === SERIES DE TV COMPLETAS ===
        archiveItem(
            id = "ser_ultra2_captain_zro",
            title = "Capitán Z-Ro: Viajes en el Tiempo (Serie)",
            genre = SeriesGenre.SCI_FI,
            year = 1955,
            ratingLabel = "4.7 • Serie Sci-Fi",
            creator = "Serie TV • Ciencia Ficción",
            synopsis = "Desde su laboratorio secreto, el Capitán Z-Ro envía agentes a través del tiempo para corregir peligros en la línea histórica.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_cyber,
            archiveId = "CaptainZ-Ro",
            episodeId = "ep_u2_czr_1",
            episodeTitle = "T1:E1 • Misión Temporal",
            episodeDesc = "Serie televisiva de aventuras y viajes en el tiempo.",
            durationLabel = "25 min",
            durationSeconds = 1500L,
            streamUrl = FALLBACK_SCIFI_HLS,
            fallbackUrl = FALLBACK_ACTION_MP4
        ),
        archiveItem(
            id = "ser_ultra2_decoy_police",
            title = "Decoy: Brigada Femenina (Serie TV)",
            genre = SeriesGenre.MYSTERY,
            year = 1957,
            ratingLabel = "4.8 • Serie Policial",
            creator = "Beverly Garland • Drama Policial",
            synopsis = "La detective Casey Jones trabaja encubierta en las calles de Nueva York infiltrándose en bandas criminales de alto riesgo.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            archiveId = "DecoyCryRevenge",
            episodeId = "ep_u2_dec_1",
            episodeTitle = "T1 • Operación Encubierta",
            episodeDesc = "Serie policial pionera protagonizada por Beverly Garland.",
            durationLabel = "26 min",
            durationSeconds = 1560L,
            streamUrl = FALLBACK_ACTION_MP4,
            fallbackUrl = FALLBACK_HORROR_MP4
        )
    )
}
