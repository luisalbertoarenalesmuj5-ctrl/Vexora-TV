package com.example.data

import androidx.annotation.DrawableRes
import com.example.R
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries
import java.net.URLEncoder

/**
 * Mega colección curada de películas completas verificadas en Archive.org
 * (Terror, Ciencia Ficción, Acción, Suspenso/Noir, Comedia y Cine Familiar).
 */
object CatalogMegaMovies {

    private fun archiveImg(id: String) = "https://archive.org/services/img/$id"

    private fun encodeFile(raw: String): String =
        raw.split('/').joinToString("/") { seg ->
            URLEncoder.encode(seg, "UTF-8").replace("+", "%20")
        }

    private const val FALLBACK_ACTION_HLS =
        "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
    private const val FALLBACK_HORROR_MP4 =
        "https://archive.org/download/Decay2012-TheLhcZombieFilmfullFilm/Decay_2012_720p.mp4"
    private const val FALLBACK_GENERAL_HLS =
        "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"

    private fun megaMovie(
        id: String,
        title: String,
        genre: SeriesGenre,
        year: Int,
        ratingLabel: String,
        creator: String,
        synopsis: String,
        @DrawableRes artResId: Int,
        archiveId: String,
        fileName: String,
        durationLabel: String,
        durationSeconds: Long,
        fallbackUrl: String = FALLBACK_GENERAL_HLS,
        countryCode: String = "all"
    ): TvSeries {
        val art = archiveImg(archiveId)
        val encoded = encodeFile(fileName)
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
            episodes = listOf(
                Episode(
                    id = "ep_${id}",
                    seriesId = id,
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa HD",
                    description = synopsis,
                    durationLabel = durationLabel,
                    durationSeconds = durationSeconds,
                    streamUrl = "https://archive.org/download/$archiveId/$encoded",
                    fallbackStreamUrl = fallbackUrl
                )
            )
        )
    }

    val extraMovies: List<TvSeries> = listOf(
        // === TERROR Y HORROR GÓTICO ===
        megaMovie(
            id = "mov_mega_grave_vampire_1974",
            title = "La Tumba del Vampiro (1974)",
            genre = SeriesGenre.HORROR,
            year = 1974,
            ratingLabel = "4.8 • Terror",
            creator = "Terror Culto 70s • Completa",
            synopsis = "Un vampiro centenario oculto bajo un cementerio desata una ola de terror nocturno mientras su propio linaje intenta detenerlo.",
            artResId = R.drawable.img_series_retro,
            archiveId = "Grave_of_the_Vampire_movie",
            fileName = "Grave-of-the-Vampire.mp4",
            durationLabel = "1h 29m",
            durationSeconds = 5380L,
            fallbackUrl = FALLBACK_HORROR_MP4
        ),
        megaMovie(
            id = "mov_mega_phantom_opera_1925",
            title = "El Fantasma de la Ópera (1925)",
            genre = SeriesGenre.HORROR,
            year = 1925,
            ratingLabel = "4.9 • Terror Clásico",
            creator = "Lon Chaney • Dominio Público",
            synopsis = "Una figura enmascarada habita las catacumbas bajo la Ópera de París y siembra el pánico por la voz de una joven soprano.",
            artResId = R.drawable.img_series_retro,
            archiveId = "ThePhantomoftheOpera",
            fileName = "Phantom_of_the_Opera_512kb.mp4",
            durationLabel = "1h 46m",
            durationSeconds = 6388L,
            fallbackUrl = FALLBACK_HORROR_MP4,
            countryCode = "fr"
        ),
        megaMovie(
            id = "mov_mega_caligari_1919",
            title = "El Gabinete del Dr. Caligari",
            genre = SeriesGenre.HORROR,
            year = 1919,
            ratingLabel = "4.9 • Expresionismo",
            creator = "Obra Maestra • Dominio Público",
            synopsis = "Un hipnotizador ambulante exhibe a un sonámbulo que predice muertes exactas dentro de una ciudad de pesadilla.",
            artResId = R.drawable.img_series_retro,
            archiveId = "DasKabinettdesDoktorCaligariTheCabinetofDrCaligari",
            fileName = "The_Cabinet_of_Dr._Caligari_512kb.mp4",
            durationLabel = "51 min",
            durationSeconds = 3061L,
            fallbackUrl = FALLBACK_HORROR_MP4,
            countryCode = "de"
        ),
        megaMovie(
            id = "mov_mega_the_ghoul_1933",
            title = "El Espíritu de la Tumba (Boris Karloff)",
            genre = SeriesGenre.HORROR,
            year = 1933,
            ratingLabel = "4.7 • Terror Gótico",
            creator = "Boris Karloff • Reino Unido",
            synopsis = "Un egiptólogo jura regresar de entre los muertos para castigar a quien robe la joya sagrada de su mausoleo.",
            artResId = R.drawable.img_series_retro,
            archiveId = "TheGhoul",
            fileName = "TheGhoul_1933.mp4",
            durationLabel = "1h 08m",
            durationSeconds = 4127L,
            fallbackUrl = FALLBACK_HORROR_MP4,
            countryCode = "uk"
        ),
        megaMovie(
            id = "mov_mega_most_dangerous_game_1932",
            title = "El Juego Más Peligroso (1932)",
            genre = SeriesGenre.HORROR,
            year = 1932,
            ratingLabel = "4.8 • Cacería",
            creator = "RKO • Suspenso & Terror",
            synopsis = "Los sobrevivientes de un naufragio llegan a la isla de un aristócrata que organiza la cacería más letal del planeta.",
            artResId = R.drawable.img_series_retro,
            archiveId = "TheMostDangerousGame",
            fileName = "TheMostDangerousGame.mp4",
            durationLabel = "1h 02m",
            durationSeconds = 3753L,
            fallbackUrl = FALLBACK_HORROR_MP4
        ),

        // === CIENCIA FICCIÓN ===
        megaMovie(
            id = "mov_mega_20000_leagues_1916",
            title = "20,000 Leguas de Viaje Submarino",
            genre = SeriesGenre.SCI_FI,
            year = 1916,
            ratingLabel = "4.8 • Aventura Sci-Fi",
            creator = "Julio Verne • Dominio Público",
            synopsis = "El capitán Nemo comanda el submarino Nautilus explorando abismos oceánicos desconocidos en la primera gran aventura submarina del cine.",
            artResId = R.drawable.img_hero_cosmos,
            archiveId = "20000LeaguesUndertheSea",
            fileName = "20000_Leagues_Under_the_Sea_512kb.mp4",
            durationLabel = "1h 38m",
            durationSeconds = 5922L,
            fallbackUrl = FALLBACK_ACTION_HLS
        ),
        megaMovie(
            id = "mov_mega_lost_world_1925",
            title = "El Mundo Perdido: Dinosaurios (1925)",
            genre = SeriesGenre.SCI_FI,
            year = 1925,
            ratingLabel = "4.8 • Dinosaurios",
            creator = "Arthur Conan Doyle • Sci-Fi",
            synopsis = "Una expedición científica descubre una meseta amazónica aislada donde sobreviven criaturas prehistóricas gigantes.",
            artResId = R.drawable.img_series_nature,
            archiveId = "lost_world",
            fileName = "lost_world.mp4",
            durationLabel = "1h 08m",
            durationSeconds = 4085L,
            fallbackUrl = FALLBACK_ACTION_HLS
        ),
        megaMovie(
            id = "mov_mega_teenagers_outer_space_1959",
            title = "Invasores del Espacio Exterior (1959)",
            genre = SeriesGenre.SCI_FI,
            year = 1959,
            ratingLabel = "4.6 • Invasión Alien",
            creator = "Cine Espacial • Dominio Público",
            synopsis = "Una nave alienígena aterriza en secreto buscando convertir la Tierra en reserva alimentaria mientras uno de sus tripulantes se rebela.",
            artResId = R.drawable.img_series_cyber,
            archiveId = "teenagers_from_outerspace",
            fileName = "Teenagers_from_Outer_Space.mp4",
            durationLabel = "1h 25m",
            durationSeconds = 5128L,
            fallbackUrl = FALLBACK_ACTION_HLS
        ),
        megaMovie(
            id = "mov_mega_destination_moon_1950",
            title = "Destino: La Luna (1950)",
            genre = SeriesGenre.SCI_FI,
            year = 1950,
            ratingLabel = "4.8 • Misión Lunar",
            creator = "George Pal • Óscar Efectos",
            synopsis = "Ingenieros visionarios lanzan el primer cohete tripulado hacia la superficie lunar antes de que una potencia rival lo logre.",
            artResId = R.drawable.img_hero_cosmos,
            archiveId = "DestinationMoon1950",
            fileName = "deflow-destinationmoon-sd.mp4",
            durationLabel = "1h 27m",
            durationSeconds = 5245L,
            fallbackUrl = FALLBACK_ACTION_HLS
        ),
        megaMovie(
            id = "mov_mega_angel_shoulder_1946",
            title = "Un Ángel en Mi Hombro (1946)",
            genre = SeriesGenre.SCI_FI,
            year = 1946,
            ratingLabel = "4.7 • Fantasía",
            creator = "Paul Muni & Claude Rains",
            synopsis = "Un gángster fallecido recibe una segunda oportunidad regresando a la Tierra en el cuerpo de un respetado juez.",
            artResId = R.drawable.img_series_retro,
            archiveId = "angel_on_my_shoulder",
            fileName = "angel_on_my_shoulder.mp4",
            durationLabel = "1h 41m",
            durationSeconds = 6081L
        ),

        // === ACCIÓN Y AVENTURA ===
        megaMovie(
            id = "mov_mega_jungle_book_1942",
            title = "El Libro de la Selva (1942)",
            genre = SeriesGenre.ACTION,
            year = 1942,
            ratingLabel = "4.9 • Aventura Color",
            creator = "Zoltan Korda • Technicolor",
            synopsis = "Mowgli crece entre lobos y panteras en la selva india mientras busca una aldea humana y enfrenta al temible Shere Khan.",
            artResId = R.drawable.img_series_nature,
            archiveId = "JungleBook",
            fileName = "Jungle_Book.mp4",
            durationLabel = "1h 44m",
            durationSeconds = 6294L,
            fallbackUrl = FALLBACK_ACTION_HLS
        ),
        megaMovie(
            id = "mov_mega_tarzans_revenge_1938",
            title = "La Venganza de Tarzán (1938)",
            genre = SeriesGenre.ACTION,
            year = 1938,
            ratingLabel = "4.6 • Aventura",
            creator = "Glenn Morris • Acción Selva",
            synopsis = "Durante una expedición en África, Tarzán rescata a una joven atrapada en la fortaleza de un poderoso cazador.",
            artResId = R.drawable.img_series_nature,
            archiveId = "tarzans_revenge",
            fileName = "tarzans_revenge.mp4",
            durationLabel = "1h 10m",
            durationSeconds = 4201L,
            fallbackUrl = FALLBACK_ACTION_HLS
        ),
        megaMovie(
            id = "mov_mega_tarzan_green_goddess_1938",
            title = "Tarzán y la Diosa Verde (1938)",
            genre = SeriesGenre.ACTION,
            year = 1938,
            ratingLabel = "4.6 • Expedición",
            creator = "Herman Brix • Aventura",
            synopsis = "Tarzán atraviesa ruinas perdidas de Guatemala buscando una reliquia codiciada por mercenarios internacionales.",
            artResId = R.drawable.img_series_nature,
            archiveId = "tarzan_and_the_green_goddess",
            fileName = "tarzan_and_the_green_goddess.mp4",
            durationLabel = "1h 07m",
            durationSeconds = 4045L,
            fallbackUrl = FALLBACK_ACTION_HLS,
            countryCode = "gt"
        ),
        megaMovie(
            id = "mov_mega_iron_mask_1929",
            title = "La Máscara de Hierro (Los Mosqueteros)",
            genre = SeriesGenre.ACTION,
            year = 1929,
            ratingLabel = "4.8 • Espadas",
            creator = "Douglas Fairbanks • Acción",
            synopsis = "D'Artagnan y los Tres Mosqueteros defienden el trono de Francia frente a una conspiración secreta en la corte.",
            artResId = R.drawable.img_series_retro,
            archiveId = "iron_mask",
            fileName = "iron_mask.mp4",
            durationLabel = "1h 12m",
            durationSeconds = 4337L,
            fallbackUrl = FALLBACK_ACTION_HLS,
            countryCode = "fr"
        ),
        megaMovie(
            id = "mov_mega_captain_kidd_1945",
            title = "Capitán Kidd: Piratas del Caribe",
            genre = SeriesGenre.ACTION,
            year = 1945,
            ratingLabel = "4.7 • Piratas",
            creator = "Charles Laughton • Aventura",
            synopsis = "El astuto capitán pirata William Kidd escolta un galeón cargado de tesoros mientras planea un golpe maestro en alta mar.",
            artResId = R.drawable.img_series_nature,
            archiveId = "CaptainKidd1945",
            fileName = "Captain Kidd (1945).mp4",
            durationLabel = "1h 28m",
            durationSeconds = 5321L,
            fallbackUrl = FALLBACK_ACTION_HLS
        ),
        megaMovie(
            id = "mov_mega_santa_fe_trail_1940",
            title = "Camino de Santa Fe (Errol Flynn)",
            genre = SeriesGenre.ACTION,
            year = 1940,
            ratingLabel = "4.8 • Western Acción",
            creator = "Michael Curtiz • Errol Flynn",
            synopsis = "Dos jóvenes oficiales de caballería lideran peligrosas incursiones por la frontera de Kansas en vísperas de la guerra.",
            artResId = R.drawable.img_series_nature,
            archiveId = "Santa_Fe_Trail_movie",
            fileName = "Santa_Fe_Trail.mp4",
            durationLabel = "1h 49m",
            durationSeconds = 6575L,
            fallbackUrl = FALLBACK_ACTION_HLS
        ),
        megaMovie(
            id = "mov_mega_abilene_town_1946",
            title = "Ciudad Sin Ley (Abilene Town)",
            genre = SeriesGenre.ACTION,
            year = 1946,
            ratingLabel = "4.7 • Western",
            creator = "Randolph Scott • Acción",
            synopsis = "Un sheriff inflexible intenta mantener la paz en un pueblo fronterizo dividido entre ganaderos y colonos.",
            artResId = R.drawable.img_series_nature,
            archiveId = "AbileneTown",
            fileName = "AbileneTown.mp4",
            durationLabel = "1h 29m",
            durationSeconds = 5361L,
            fallbackUrl = FALLBACK_ACTION_HLS
        ),
        megaMovie(
            id = "mov_mega_vengeance_valley_1951",
            title = "El Valle de la Venganza (Burt Lancaster)",
            genre = SeriesGenre.ACTION,
            year = 1951,
            ratingLabel = "4.8 • Western Color",
            creator = "Burt Lancaster • Acción",
            synopsis = "Un capataz leal carga con los secretos de su hermano adoptivo hasta que una traición estalla en mitad del rodeo.",
            artResId = R.drawable.img_series_nature,
            archiveId = "VengeanceValley",
            fileName = "VengeanceValley.mp4",
            durationLabel = "1h 22m",
            durationSeconds = 4919L,
            fallbackUrl = FALLBACK_ACTION_HLS
        ),
        megaMovie(
            id = "mov_mega_gun_and_pulpit_1974",
            title = "El Revólver y la Ley (1974)",
            genre = SeriesGenre.ACTION,
            year = 1974,
            ratingLabel = "4.6 • Acción 70s",
            creator = "Marjoe Gortner • Acción",
            synopsis = "Un pistolero fugitivo asume la identidad de un predicador para proteger a un pueblo amenazado por forajidos.",
            artResId = R.drawable.img_series_nature,
            archiveId = "cco_thegunandthepulpit",
            fileName = "ccoPublicDomainThe_Gun_and_the_Pulpit.mp4",
            durationLabel = "1h 13m",
            durationSeconds = 4432L,
            fallbackUrl = FALLBACK_ACTION_HLS
        ),

        // === SUSPENSO, MISTERIO Y CINE NEGRO ===
        megaMovie(
            id = "mov_mega_39_steps_1935",
            title = "Los 39 Escalones (Hitchcock)",
            genre = SeriesGenre.THRILLER,
            year = 1935,
            ratingLabel = "4.9 • Hitchcock",
            creator = "Alfred Hitchcock • Suspenso",
            synopsis = "Un hombre inocente huye por las tierras altas de Escocia perseguido por espías y policía tras descubrir una red de sabotaje.",
            artResId = R.drawable.img_series_retro,
            archiveId = "the-39-steps-1935",
            fileName = "The 39 Steps (1935).mp4",
            durationLabel = "1h 23m",
            durationSeconds = 4987L,
            countryCode = "uk"
        ),
        megaMovie(
            id = "mov_mega_secret_agent_1936",
            title = "Agente Secreto (Alfred Hitchcock)",
            genre = SeriesGenre.THRILLER,
            year = 1936,
            ratingLabel = "4.8 • Espionaje",
            creator = "Alfred Hitchcock • Thriller",
            synopsis = "Un novelista es reclutado por la inteligencia británica en Suiza para desenmascarar a un agente doble enemigo.",
            artResId = R.drawable.img_series_retro,
            archiveId = "Hitchcock_Secret_Agent",
            fileName = "Secret_Agent.mp4",
            durationLabel = "1h 26m",
            durationSeconds = 5155L,
            countryCode = "uk"
        ),
        megaMovie(
            id = "mov_mega_dressed_to_kill_1946",
            title = "Sherlock Holmes: Vestida para Matar",
            genre = SeriesGenre.MYSTERY,
            year = 1946,
            ratingLabel = "4.8 • Detective",
            creator = "Basil Rathbone • Misterio",
            synopsis = "Tres cajas de música idénticas esconden las planchas robadas del Banco de Inglaterra en un duelo mortal contra Sherlock Holmes.",
            artResId = R.drawable.img_series_retro,
            archiveId = "dressed_to_kill",
            fileName = "dressed_to_kill.mp4",
            durationLabel = "1h 11m",
            durationSeconds = 4290L,
            countryCode = "uk"
        ),
        megaMovie(
            id = "mov_mega_secret_weapon_1943",
            title = "Sherlock Holmes y el Arma Secreta",
            genre = SeriesGenre.MYSTERY,
            year = 1943,
            ratingLabel = "4.8 • Intriga",
            creator = "Basil Rathbone • Moriarty",
            synopsis = "El profesor Moriarty secuestra a un inventor clave obligando a Sherlock Holmes a descifrar códigos ocultos contrarreloj.",
            artResId = R.drawable.img_series_retro,
            archiveId = "secret_weapon",
            fileName = "secret_weapon_ipod.mp4",
            durationLabel = "1h 08m",
            durationSeconds = 4113L,
            countryCode = "uk"
        ),
        megaMovie(
            id = "mov_mega_scarlet_street_1945",
            title = "Calle Escarlata (Fritz Lang)",
            genre = SeriesGenre.THRILLER,
            year = 1945,
            ratingLabel = "4.9 • Cine Negro",
            creator = "Fritz Lang • Edward G. Robinson",
            synopsis = "Un pintor aficionado queda atrapado en una red de engaños y traición en el Nueva York nocturno.",
            artResId = R.drawable.img_series_retro,
            archiveId = "ScarletStreet",
            fileName = "Scarlet_Street.mp4",
            durationLabel = "1h 41m",
            durationSeconds = 6086L
        ),
        megaMovie(
            id = "mov_mega_detour_1945",
            title = "Desvío Mortal (Film Noir 1945)",
            genre = SeriesGenre.MYSTERY,
            year = 1945,
            ratingLabel = "4.8 • Suspenso Noir",
            creator = "Edgar G. Ulmer • Dominio Público",
            synopsis = "Un pianista que viaja haciendo dedo hacia Los Ángeles toma una decisión desesperada tras la repentina muerte del conductor.",
            artResId = R.drawable.img_series_retro,
            archiveId = "Detour",
            fileName = "Detour.mp4",
            durationLabel = "1h 07m",
            durationSeconds = 4058L
        ),
        megaMovie(
            id = "mov_mega_hitch_hiker_1953",
            title = "El Autoestopista (Thriller 1953)",
            genre = SeriesGenre.THRILLER,
            year = 1953,
            ratingLabel = "4.8 • Suspenso",
            creator = "Ida Lupino • Thriller Vial",
            synopsis = "Dos amigos de pesca recogen en la carretera de Baja California a un peligroso fugitivo que los mantiene como rehenes.",
            artResId = R.drawable.img_series_retro,
            archiveId = "Hitch_Hiker",
            fileName = "Hitch-Hiker.mp4",
            durationLabel = "1h 10m",
            durationSeconds = 4247L,
            countryCode = "mx"
        ),
        megaMovie(
            id = "mov_mega_impact_1949",
            title = "Impacto en la Carretera (1949)",
            genre = SeriesGenre.THRILLER,
            year = 1949,
            ratingLabel = "4.7 • Cine Negro",
            creator = "Brian Donlevy • Suspenso",
            synopsis = "Un empresario sobrevive a un intento de asesinato planeado en secreto y decide desaparecer para desenmascarar a los culpables.",
            artResId = R.drawable.img_series_retro,
            archiveId = "Impact_1949",
            fileName = "Impact.mp4",
            durationLabel = "1h 50m",
            durationSeconds = 6657L
        ),
        megaMovie(
            id = "mov_mega_concrete_cowboys_1979",
            title = "Detectives en el Camino (1979)",
            genre = SeriesGenre.MYSTERY,
            year = 1979,
            ratingLabel = "4.6 • Policial 70s",
            creator = "Jerry Reed & Tom Selleck",
            synopsis = "Dos amigos viajan a Nashville y terminan envueltos en una investigación de personas desaparecidas y chantaje.",
            artResId = R.drawable.img_series_nature,
            archiveId = "ConcreteCowboys",
            fileName = "ConcreteCowboys.mp4",
            durationLabel = "1h 31m",
            durationSeconds = 5483L
        ),
        megaMovie(
            id = "mov_mega_dick_tracy_1945",
            title = "Dick Tracy: El Detective (1945)",
            genre = SeriesGenre.MYSTERY,
            year = 1945,
            ratingLabel = "4.7 • Policial",
            creator = "Morgan Conway • Crimen",
            synopsis = "El célebre detective Dick Tracy persigue a un criminal enmascarado que ejecuta venganzas metódicas contra un jurado.",
            artResId = R.drawable.img_series_retro,
            archiveId = "dick_tracy_detctive",
            fileName = "dick_tracy_detective.mp4",
            durationLabel = "1h 01m",
            durationSeconds = 3657L
        ),
        megaMovie(
            id = "mov_mega_dick_tracy_gruesome_1947",
            title = "Dick Tracy vs. Gruesome (Karloff)",
            genre = SeriesGenre.MYSTERY,
            year = 1947,
            ratingLabel = "4.7 • Boris Karloff",
            creator = "Boris Karloff • Ralph Byrd",
            synopsis = "Un ladrón utiliza un gas paralizante experimental para asaltar bancos mientras Dick Tracy intenta rastrear el antídoto.",
            artResId = R.drawable.img_series_retro,
            archiveId = "Dick_Tracy_Meets_Gruesome_1947",
            fileName = "Dick_Tracy_Meets_Gruesome.mp4",
            durationLabel = "1h 05m",
            durationSeconds = 3918L
        ),
        megaMovie(
            id = "mov_mega_dick_tracy_cueball_1946",
            title = "Dick Tracy contra Cueball (1946)",
            genre = SeriesGenre.MYSTERY,
            year = 1946,
            ratingLabel = "4.6 • Policial",
            creator = "Dick Tracy • Dominio Público",
            synopsis = "Tras el robo de unos diamantes en un trasatlántico, Dick Tracy sigue el rastro de un despiadado exconvicto.",
            artResId = R.drawable.img_series_retro,
            archiveId = "DickTracyvsCueball",
            fileName = "Dick_Tracy_vs_Cueball.mp4",
            durationLabel = "1h 02m",
            durationSeconds = 3742L
        ),

        // === COMEDIA Y CINE FAMILIAR ===
        megaMovie(
            id = "mov_mega_general_1926",
            title = "El Maquinista de La General",
            genre = SeriesGenre.COMEDY,
            year = 1926,
            ratingLabel = "4.9 • Comedia Acción",
            creator = "Buster Keaton • Obra Maestra",
            synopsis = "Un intrépido maquinista emprende una persecución ferroviaria espectacular para recuperar su locomotora secuestrada.",
            artResId = R.drawable.img_series_retro,
            archiveId = "TheGeneral1926",
            fileName = "The_General_1926_720p_512kb.mp4",
            durationLabel = "1h 18m",
            durationSeconds = 4732L
        ),
        megaMovie(
            id = "mov_mega_my_man_godfrey_1936",
            title = "Al Servicio de las Damas (1936)",
            genre = SeriesGenre.COMEDY,
            year = 1936,
            ratingLabel = "4.9 • Comedia",
            creator = "William Powell • Carole Lombard",
            synopsis = "Una excéntrica familia millonaria contrata como mayordomo a un misterioso hombre de gran ingenio y pasado oculto.",
            artResId = R.drawable.img_series_retro,
            archiveId = "MyManGodfrey1936",
            fileName = "MyManGodfrey1936.mp4",
            durationLabel = "1h 34m",
            durationSeconds = 5687L
        ),
        megaMovie(
            id = "mov_mega_inspector_general_1949",
            title = "El Inspector General (Danny Kaye)",
            genre = SeriesGenre.COMEDY,
            year = 1949,
            ratingLabel = "4.8 • Comedia Musical",
            creator = "Danny Kaye • Technicolor",
            synopsis = "Un vendedor ambulante despistado es confundido con un temido inspector imperial por los alcaldes corruptos de un pueblo.",
            artResId = R.drawable.img_series_retro,
            archiveId = "TheInspectorGeneral1949",
            fileName = "The Inspector General (1949).mp4",
            durationLabel = "1h 41m",
            durationSeconds = 6104L
        ),
        megaMovie(
            id = "mov_mega_little_princess_1939",
            title = "La Princesita (Shirley Temple)",
            genre = SeriesGenre.MOVIES,
            year = 1939,
            ratingLabel = "4.9 • Cine Familiar",
            creator = "Shirley Temple • Technicolor",
            synopsis = "Una joven optimista busca incansablemente a su padre desaparecido mientras transforma la vida de todos en su internado.",
            artResId = R.drawable.img_series_nature,
            archiveId = "TheLittlePrincess1939",
            fileName = "The_Little_Princess.mp4",
            durationLabel = "1h 33m",
            durationSeconds = 5580L,
            countryCode = "uk"
        ),
        megaMovie(
            id = "mov_mega_my_favorite_brunette_1947",
            title = "Mi Morena Favorita (Bob Hope)",
            genre = SeriesGenre.COMEDY,
            year = 1947,
            ratingLabel = "4.7 • Comedia Misterio",
            creator = "Bob Hope & Dorothy Lamour",
            synopsis = "Un fotógrafo infantil que sueña con ser detective privado queda atrapado en una conspiración internacional de espías.",
            artResId = R.drawable.img_series_retro,
            archiveId = "my_favorite_brunette",
            fileName = "my_favorite_brunette.mp4",
            durationLabel = "1h 26m",
            durationSeconds = 5212L
        ),
        megaMovie(
            id = "mov_mega_royal_wedding_1951",
            title = "Bodas Reales (Fred Astaire)",
            genre = SeriesGenre.MOVIES,
            year = 1951,
            ratingLabel = "4.8 • Musical Color",
            creator = "Fred Astaire • Stanley Donen",
            synopsis = "Dos hermanos bailarines viajan a Londres con su espectáculo musical justo durante las celebraciones reales de 1947.",
            artResId = R.drawable.img_series_retro,
            archiveId = "royal_wedding",
            fileName = "royal_wedding.mp4",
            durationLabel = "1h 31m",
            durationSeconds = 5497L,
            countryCode = "uk"
        ),
        megaMovie(
            id = "mov_mega_meet_john_doe_1941",
            title = "Juan Nadie (Frank Capra)",
            genre = SeriesGenre.MOVIES,
            year = 1941,
            ratingLabel = "4.9 • Drama Cine",
            creator = "Gary Cooper • Frank Capra",
            synopsis = "Una periodista inventa una carta ficticia que desata un movimiento ciudadano imparable en todo el país.",
            artResId = R.drawable.img_series_retro,
            archiveId = "meet_john_doe",
            fileName = "meet_john_doe.mp4",
            durationLabel = "2h 02m",
            durationSeconds = 7371L
        ),
        megaMovie(
            id = "mov_mega_flying_deuces_1939",
            title = "Los Ases Voladores (El Gordo y el Flaco)",
            genre = SeriesGenre.COMEDY,
            year = 1939,
            ratingLabel = "4.8 • Comedia",
            creator = "Laurel & Hardy • Completa",
            synopsis = "Stan y Ollie se alistan en la Legión Extranjera en París desencadenando desastres aeronáuticos hilariantes.",
            artResId = R.drawable.img_series_retro,
            archiveId = "TheFlyingDeuces",
            fileName = "The_Flying_Deuces.mp4",
            durationLabel = "1h 08m",
            durationSeconds = 4077L,
            countryCode = "fr"
        ),
        megaMovie(
            id = "mov_mega_chaplin_fest_1938",
            title = "Festival Charlie Chaplin (Especial)",
            genre = SeriesGenre.COMEDY,
            year = 1938,
            ratingLabel = "4.8 • Comedia",
            creator = "Charlie Chaplin • Antología",
            synopsis = "Selección restaurada de las comedias más queridas de Charlot con música orquestal sincronizada.",
            artResId = R.drawable.img_series_retro,
            archiveId = "charlie_chaplin_film_fest",
            fileName = "charlie_chaplin_film_fest.mp4",
            durationLabel = "1h 17m",
            durationSeconds = 4646L
        )
    )
}
