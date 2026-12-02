package com.example.data

import com.example.R
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries

object CatalogActionMovies {

    private fun archiveImg(id: String) = "https://archive.org/services/img/$id"

    val extraItems: List<TvSeries> = listOf(
        // 1. Maratón de Acción y Artes Marciales (5 películas completas 1976–1987)
        TvSeries(
            id = "mov_accion_maraton",
            title = "Maratón de Acción y Artes Marciales",
            genre = SeriesGenre.ACTION,
            year = 1987,
            ratingLabel = "4.9 • Acción",
            creator = "Cine de Acción • 5 Películas",
            synopsis = "Cinco largometrajes completos de acción, golpes, rescates de alto riesgo y artes marciales sin clásicos en blanco y negro.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_cyber,
            posterUrl = archiveImg("HighRisk"),
            bannerUrl = archiveImg("BlackCobra_133"),
            episodes = listOf(
                Triple("https://archive.org/download/HighRisk/High_Risk.mp4", "Alto Riesgo: Operación Rescate (1981)", "1h 31m"),
                Triple("https://archive.org/download/BlackCobra_133/BlackCobra.mp4", "Cobra Negra (1987)", "1h 26m"),
                Triple("https://archive.org/download/ProjectKill/Project_Kill.mp4", "Proyecto Kill: Agente Letal (1976)", "1h 33m"),
                Triple("https://archive.org/download/FamilyEnforcer/FamilyEnforcer.mp4", "El Ejecutor (1976)", "1h 29m"),
                Triple("https://archive.org/download/NinjaDeathTrilogy/Ninja_Death_I.mp4", "Furia Ninja: Parte I (1987)", "1h 23m")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_acm_${idx + 1}",
                    seriesId = "mov_accion_maraton",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Película completa de acción moderna en acceso abierto.",
                    durationLabel = dur,
                    durationSeconds = 5200L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/HighRisk/High_Risk_512kb.mp4"
                )
            }
        ),

        // 2. Alto Riesgo (High Risk, 1981)
        TvSeries(
            id = "mov_high_risk_1981",
            title = "Alto Riesgo (High Risk, 1981)",
            genre = SeriesGenre.ACTION,
            year = 1981,
            ratingLabel = "4.9 • Acción HD",
            creator = "Acción & Aventura • Completa",
            synopsis = "Cuatro hombres emprenden un audaz golpe en Sudamérica y deben abrirse paso entre mercenarios y persecuciones extremas.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("HighRisk"),
            bannerUrl = archiveImg("HighRisk"),
            episodes = listOf(
                Episode(
                    id = "ep_hr81_1",
                    seriesId = "mov_high_risk_1981",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1981)",
                    description = "Largometraje completo de acción con James Brolin y Anthony Quinn.",
                    durationLabel = "1h 31m",
                    durationSeconds = 5484L,
                    streamUrl = "https://archive.org/download/HighRisk/High_Risk.mp4",
                    fallbackStreamUrl = "https://archive.org/download/HighRisk/High_Risk_512kb.mp4"
                )
            )
        ),

        // 3. Cobra Negra (Black Cobra, 1987)
        TvSeries(
            id = "mov_black_cobra_1987",
            title = "Cobra Negra (Black Cobra, 1987)",
            genre = SeriesGenre.ACTION,
            year = 1987,
            ratingLabel = "4.8 • Policiaca",
            creator = "Acción Años 80 • Completa",
            synopsis = "Un implacable detective de Chicago protege a una testigo clave frente a una peligrosa banda de motociclistas armados.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("BlackCobra_133"),
            bannerUrl = archiveImg("BlackCobra_133"),
            episodes = listOf(
                Episode(
                    id = "ep_bc87_1",
                    seriesId = "mov_black_cobra_1987",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1987)",
                    description = "Cine de acción policiaca de los años 80 protagonizado por Fred Williamson.",
                    durationLabel = "1h 26m",
                    durationSeconds = 5179L,
                    streamUrl = "https://archive.org/download/BlackCobra_133/BlackCobra.mp4",
                    fallbackStreamUrl = "https://archive.org/download/BlackCobra/BlackCobra_512kb.mp4"
                )
            )
        ),

        // 4. Trilogía Ninja Mortal (1987 - 3 películas)
        TvSeries(
            id = "mov_ninja_death_trilogia",
            title = "Trilogía Ninja Mortal (1987)",
            genre = SeriesGenre.ACTION,
            year = 1987,
            ratingLabel = "4.8 • Artes Marciales",
            creator = "Trilogía Ninja • 3 Películas",
            synopsis = "Combates de artes marciales, clanes secretos y duelos de espadas a lo largo de tres películas completas llenas de acción.",
            posterResId = R.drawable.img_series_cyber,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("NinjaDeathTrilogy"),
            bannerUrl = archiveImg("NinjaDeathTrilogy"),
            episodes = listOf(
                Triple("https://archive.org/download/NinjaDeathTrilogy/Ninja_Death_I.mp4", "Ninja Mortal I: El Desafío (1987)", "1h 23m"),
                Triple("https://archive.org/download/NinjaDeathTrilogy/Ninja_Death_II.mp4", "Ninja Mortal II: Venganza (1987)", "1h 27m"),
                Triple("https://archive.org/download/NinjaDeathTrilogy/Ninja_Death_III.mp4", "Ninja Mortal III: Batalla Final (1987)", "1h 24m")
            ).mapIndexed { idx, (url, titleEs, dur) ->
                Episode(
                    id = "ep_ndt_${idx + 1}",
                    seriesId = "mov_ninja_death_trilogia",
                    season = 1,
                    episodeNumber = idx + 1,
                    title = titleEs,
                    description = "Largometraje de acción y artes marciales disponible gratis.",
                    durationLabel = dur,
                    durationSeconds = 5100L,
                    streamUrl = url,
                    fallbackStreamUrl = "https://archive.org/download/NinjaDeathTrilogy/Ninja_Death_I-xvid_512kb.mp4"
                )
            }
        ),

        // 5. Star Wreck: Guerra Galáctica (Sub. Español, 2005)
        TvSeries(
            id = "mov_star_wreck_es_2005",
            title = "Star Wreck: Guerra Galáctica (Sub. Español, 2005)",
            genre = SeriesGenre.ACTION,
            year = 2005,
            ratingLabel = "4.9 • Sub. Español",
            creator = "Acción Sci-Fi • 2005 CC",
            synopsis = "Batallas espaciales masivas, naves estelares y efectos visuales de acción en un largometraje moderno subtitulado al español.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("Star_Wreck_In_the_Pirkinning_VOScastellano"),
            bannerUrl = archiveImg("Star_Wreck_In_the_Pirkinning_VOScastellano"),
            countryCode = "es",
            episodes = listOf(
                Episode(
                    id = "ep_swp_1",
                    seriesId = "mov_star_wreck_es_2005",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (Sub. Español)",
                    description = "Acción y batallas espaciales con subtítulos en castellano (CC BY-NC-SA).",
                    durationLabel = "1h 43m",
                    durationSeconds = 6212L,
                    streamUrl = "https://archive.org/download/Star_Wreck_In_the_Pirkinning_VOScastellano/Star_Wreck_In_the_Pirkinning_VOScastellano.mp4",
                    fallbackStreamUrl = "https://archive.org/download/StarWreckInThePirkining/StarWreck.mp4"
                )
            )
        ),

        // 6. Proyecto Kill (1976)
        TvSeries(
            id = "mov_project_kill_1976",
            title = "Proyecto Kill: Operación Letal (1976)",
            genre = SeriesGenre.ACTION,
            year = 1976,
            ratingLabel = "4.7 • Acción",
            creator = "Leslie Nielsen • Completa",
            synopsis = "Un exagente de fuerzas especiales huye con información secreta mientras un comando enviado por su antiguo jefe intenta cazarlo.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("ProjectKill"),
            bannerUrl = archiveImg("ProjectKill"),
            episodes = listOf(
                Episode(
                    id = "ep_pk76_1",
                    seriesId = "mov_project_kill_1976",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1976)",
                    description = "Thriller de acción y persecución protagonizado por Leslie Nielsen.",
                    durationLabel = "1h 33m",
                    durationSeconds = 5628L,
                    streamUrl = "https://archive.org/download/ProjectKill/Project_Kill.mp4",
                    fallbackStreamUrl = "https://archive.org/download/ProjectKill/Project_Kill_512kb.mp4"
                )
            )
        ),

        // 7. El Ejecutor (Family Enforcer, 1976)
        TvSeries(
            id = "mov_family_enforcer_1976",
            title = "El Ejecutor (Family Enforcer, 1976)",
            genre = SeriesGenre.ACTION,
            year = 1976,
            ratingLabel = "4.7 • Crimen Acción",
            creator = "Cine de Acción • Completa",
            synopsis = "Un hombre marcado por las calles asciende dentro de una organización criminal hasta verse atrapado en una guerra sin salida.",
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("FamilyEnforcer"),
            bannerUrl = archiveImg("FamilyEnforcer"),
            episodes = listOf(
                Episode(
                    id = "ep_fe76_1",
                    seriesId = "mov_family_enforcer_1976",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1976)",
                    description = "Drama criminal y acción urbana disponible gratis.",
                    durationLabel = "1h 29m",
                    durationSeconds = 5368L,
                    streamUrl = "https://archive.org/download/FamilyEnforcer/FamilyEnforcer.mp4",
                    fallbackStreamUrl = "https://archive.org/download/FamilyEnforcer/FamilyEnforcer_512kb.mp4"
                )
            )
        ),

        // 8. Funeral para un Asesino (1977)
        TvSeries(
            id = "mov_funeral_assassin_1977",
            title = "Funeral para un Asesino (1977)",
            genre = SeriesGenre.ACTION,
            year = 1977,
            ratingLabel = "4.7 • Espionaje",
            creator = "Vic Morrow • Completa",
            synopsis = "Un francotirador finge su propia muerte para ejecutar una misión de venganza en medio de una cacería internacional.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_retro,
            posterUrl = archiveImg("FuneralforanAssassin"),
            bannerUrl = archiveImg("FuneralforanAssassin"),
            episodes = listOf(
                Episode(
                    id = "ep_fa77_1",
                    seriesId = "mov_funeral_assassin_1977",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1977)",
                    description = "Largometraje de acción y espionaje con Vic Morrow.",
                    durationLabel = "1h 29m",
                    durationSeconds = 5358L,
                    streamUrl = "https://archive.org/download/FuneralforanAssassin/FuneralforanAssassin.mp4",
                    fallbackStreamUrl = "https://archive.org/download/FuneralforanAssassin/FuneralforanAssassin_512kb.mp4"
                )
            )
        ),

        // 9. Cosmos: Guerra de los Planetas (1977)
        TvSeries(
            id = "mov_cosmos_war_1977",
            title = "Cosmos: Guerra de los Planetas (1977)",
            genre = SeriesGenre.ACTION,
            year = 1977,
            ratingLabel = "4.7 • Acción Sci-Fi",
            creator = "Batallas Espaciales",
            synopsis = "La humanidad enfrenta una invasión extraterrestre liderada por una flota interestelar en una guerra por la supervivencia.",
            posterResId = R.drawable.img_hero_cosmos,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("Cosmos_War_of_the_Planets"),
            bannerUrl = archiveImg("Cosmos_War_of_the_Planets"),
            episodes = listOf(
                Episode(
                    id = "ep_cwp_1",
                    seriesId = "mov_cosmos_war_1977",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1977)",
                    description = "Acción y combates espaciales en acceso abierto.",
                    durationLabel = "1h 29m",
                    durationSeconds = 5343L,
                    streamUrl = "https://archive.org/download/Cosmos_War_of_the_Planets/Cosmos_War_of_the_Planets.mp4",
                    fallbackStreamUrl = "https://archive.org/download/Cosmos_War_of_the_Planets/Cosmos_War_of_the_Planets_512kb.mp4"
                )
            )
        ),

        // 10. Pequeños Dragones del Karate (Karate Kids USA, 1979)
        TvSeries(
            id = "mov_karate_kids_1979",
            title = "Dragones del Karate (1979)",
            genre = SeriesGenre.ACTION,
            year = 1979,
            ratingLabel = "4.7 • Artes Marciales",
            creator = "Acción & Aventura",
            synopsis = "Dos jóvenes expertos en artes marciales se enfrentan a una peligrosa banda de ladrones de joyas usando su disciplina y velocidad.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_series_nature,
            posterUrl = archiveImg("KarateKidsUSA"),
            bannerUrl = archiveImg("KarateKidsUSA"),
            episodes = listOf(
                Episode(
                    id = "ep_kku_1",
                    seriesId = "mov_karate_kids_1979",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa (1979)",
                    description = "Aventura y artes marciales disponible gratis.",
                    durationLabel = "1h 29m",
                    durationSeconds = 5347L,
                    streamUrl = "https://archive.org/download/KarateKidsUSA/Karate_Kids_USA.mp4",
                    fallbackStreamUrl = "https://archive.org/download/KarateKidsUSA/Karate_Kids_USA_512kb.mp4"
                )
            )
        ),

        // 11. Un Chico y su Perro (1975 - Full HD Sci-Fi Acción)
        TvSeries(
            id = "mov_boy_and_dog_1975",
            title = "Un Chico y su Perro (Acción Post-Apocalíptica)",
            genre = SeriesGenre.ACTION,
            year = 1975,
            ratingLabel = "4.8 • Full HD",
            creator = "Don Johnson • Sci-Fi",
            synopsis = "En un mundo devastado en 2024, un joven sobreviviente y su inseparable perro telépata luchan por sobrevivir entre ruinas y ciudades subterráneas.",
            posterResId = R.drawable.img_series_nature,
            bannerResId = R.drawable.img_hero_cosmos,
            posterUrl = archiveImg("ABoyAndHisDog1975FullHD"),
            bannerUrl = archiveImg("ABoyAndHisDog1975FullHD"),
            episodes = listOf(
                Episode(
                    id = "ep_bhd_1",
                    seriesId = "mov_boy_and_dog_1975",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa Full HD",
                    description = "Acción y ciencia ficción postapocalíptica protagonizada por Don Johnson.",
                    durationLabel = "1h 30m",
                    durationSeconds = 5436L,
                    streamUrl = "https://archive.org/download/ABoyAndHisDog1975FullHD/A%20Boy%20And%20His%20Dog%20%281975%29%20Full%20HD.mp4",
                    fallbackStreamUrl = "https://archive.org/download/ABoyAndHisDog1975FullHD/ABoyAndHisDog.mp4"
                )
            )
        )
    )
}
