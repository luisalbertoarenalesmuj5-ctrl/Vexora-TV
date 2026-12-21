package com.example.smartsearch

import com.example.R
import com.example.model.SeriesGenre
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Deduplicated Seekee-style movie index built from the user's cinema guide list
 * (auteur, international classics, cult gems, Hitchcock, Kurosawa, Ozu, modern masterpieces).
 *
 * Strictly indexes metadata only — never fabricates or links unauthorized streams.
 * Playable public-domain editions automatically merge with `AuthorizedCatalogSmartProvider`
 * via `SmartSearchDeduplicator`, while commercial titles open clean web searches inside
 * VEXORA TV's built-in browser (`officialInfoUrl`).
 */
data class IndexedCinemaEntry(
    val title: String,
    val year: Int,
    val genre: SeriesGenre,
    val categoryLabel: String,
    val originalTitle: String? = null,
    val note: String = ""
)

class VexoraCinemaIndexProvider(
    private val entries: List<IndexedCinemaEntry> = VexoraCinemaIndexCatalog.entries
) : SmartContentProvider {

    override val providerName: String = "Índice Cine"

    override suspend fun search(
        query: String,
        mediaType: SmartMediaType,
        page: Int
    ): SmartProviderSearchResult = withContext(Dispatchers.Default) {
        if (mediaType == SmartMediaType.SERIES || mediaType == SmartMediaType.ANIME) {
            return@withContext SmartProviderSearchResult(providerName, emptyList(), hasMorePages = false, succeeded = true)
        }
        val cleanQuery = query.trim()
        val normQuery = SmartSearchDeduplicator.normalizeTitle(cleanQuery)

        val matched = entries.mapNotNull { entry ->
            val score = if (cleanQuery.isEmpty()) {
                12
            } else {
                scoreEntry(entry, cleanQuery, normQuery)
            }
            if (cleanQuery.isNotEmpty() && score <= 0) return@mapNotNull null
            entry.toSmartSearchItem(score)
        }.sortedWith(
            compareByDescending<SmartSearchItem> { it.matchScore }
                .thenByDescending { it.year }
        )

        val pageSize = 24
        val fromIndex = ((page - 1) * pageSize).coerceAtLeast(0)
        val slice = if (fromIndex < matched.size) {
            matched.subList(fromIndex, minOf(fromIndex + pageSize, matched.size))
        } else {
            emptyList()
        }

        SmartProviderSearchResult(
            providerName = providerName,
            items = slice,
            hasMorePages = fromIndex + pageSize < matched.size,
            succeeded = true
        )
    }

    private fun scoreEntry(entry: IndexedCinemaEntry, rawQuery: String, normQuery: String): Int {
        val normTitle = SmartSearchDeduplicator.normalizeTitle(entry.title)
        val normOrig = entry.originalTitle?.let { SmartSearchDeduplicator.normalizeTitle(it) }.orEmpty()
        val yearStr = entry.year.toString()
        return when {
            entry.title.equals(rawQuery, ignoreCase = true) || normTitle == normQuery || normOrig == normQuery -> 118
            entry.title.startsWith(rawQuery, ignoreCase = true) || normTitle.startsWith(normQuery) || (normOrig.isNotEmpty() && normOrig.startsWith(normQuery)) -> 96
            entry.title.contains(rawQuery, ignoreCase = true) || normTitle.contains(normQuery) || (normOrig.isNotEmpty() && normOrig.contains(normQuery)) -> 82
            entry.genre.labelEs.contains(rawQuery, ignoreCase = true) || entry.categoryLabel.contains(rawQuery, ignoreCase = true) -> 56
            entry.note.contains(rawQuery, ignoreCase = true) || yearStr == rawQuery -> 46
            else -> 0
        }
    }

    private fun IndexedCinemaEntry.toSmartSearchItem(matchScore: Int): SmartSearchItem {
        val safeSlug = SmartSearchDeduplicator.normalizeTitle(title)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(40)
        val itemId = "idx_${safeSlug}_$year"
        val searchQuery = if (year > 0) "$title $year" else title
        val webUrl = buildGoogleSearchUrl(searchQuery, SmartMediaType.MOVIE)
        val summary = buildString {
            append(
                if (note.isNotBlank()) note else "Clásico indexado de cine ($categoryLabel)."
            )
            append(" Usa el buscador integrado para localizar dónde verla de forma autorizada.")
        }
        return SmartSearchItem(
            canonicalKey = SmartSearchDeduplicator.buildCanonicalKey(SmartMediaType.MOVIE, title, year),
            id = itemId,
            title = title,
            originalTitle = originalTitle,
            mediaType = SmartMediaType.MOVIE,
            year = year,
            ratingLabel = "Índice",
            genres = listOf(genre.labelEs, categoryLabel).distinct(),
            mappedGenre = genre,
            synopsis = summary,
            posterUrl = null,
            bannerUrl = null,
            fallbackResId = fallbackForGenre(genre),
            seasonsCount = 1,
            sourceStatus = SmartSourceStatus.UNAVAILABLE,
            sourceErrorMessage = "Título indexado en la guía de cine. No hay stream abierto en Vexora TV; ábrelo en el navegador integrado para buscar plataformas oficiales.",
            providerBadges = listOf(providerName),
            officialInfoUrl = webUrl,
            matchScore = matchScore
        )
    }

    private fun fallbackForGenre(genre: SeriesGenre): Int = when (genre) {
        SeriesGenre.SCI_FI, SeriesGenre.DOCUMENTARY -> R.drawable.img_hero_cosmos
        SeriesGenre.ANIMATION -> R.drawable.img_series_cyber
        SeriesGenre.ACTION, SeriesGenre.NATURE -> R.drawable.img_series_nature
        else -> R.drawable.img_series_retro
    }
}

object VexoraCinemaIndexCatalog {

    private val rawEntries: List<IndexedCinemaEntry> = listOf(
        // Bloque 1: Cine de autor, clásicos internacionales y joyas de culto
        IndexedCinemaEntry("El ladrón de Bagdad", 1940, SeriesGenre.ACTION, "Aventura", "The Thief of Bagdad", "Fantasía épica en Technicolor dirigida por Michael Powell y Ludwig Berger."),
        IndexedCinemaEntry("Ella llevaba una cinta amarilla", 1949, SeriesGenre.ACTION, "Western", "She Wore a Yellow Ribbon", "Clásico del oeste dirigido por John Ford y protagonizado por John Wayne."),
        IndexedCinemaEntry("Grandes esperanzas", 1946, SeriesGenre.MOVIES, "Clásico", "Great Expectations", "Adaptación magistral de Charles Dickens dirigida por David Lean."),
        IndexedCinemaEntry("El beso mortal", 1955, SeriesGenre.THRILLER, "Noir", "Kiss Me Deadly", "Obra cúspide del cine negro estadounidense dirigida por Robert Aldrich."),
        IndexedCinemaEntry("Grey Gardens", 1975, SeriesGenre.DOCUMENTARY, "Documental", "Grey Gardens", "Documental de culto de los hermanos Maysles."),
        IndexedCinemaEntry("El arca rusa", 2002, SeriesGenre.MOVIES, "Autor", "Russian Ark", "Película histórica rodada en un único plano secuencia en el Hermitage."),
        IndexedCinemaEntry("Los inocentes", 1961, SeriesGenre.HORROR, "Terror", "The Innocents", "Terror gótico y psicológico basado en Otra vuelta de tuerca."),
        IndexedCinemaEntry("Hoop Dreams", 1994, SeriesGenre.DOCUMENTARY, "Documental", "Hoop Dreams", "Celebrado documental sobre sueños deportivos y superación."),
        IndexedCinemaEntry("Cuentos de la luna pálida", 1953, SeriesGenre.MOVIES, "Cine Japonés", "Ugetsu", "Obra maestra poética de Kenji Mizoguchi."),
        IndexedCinemaEntry("La pícara puritana", 1937, SeriesGenre.COMEDY, "Comedia", "The Awful Truth", "Screwball comedy esencial con Cary Grant e Irene Dunne."),
        IndexedCinemaEntry("Beau Travail", 2000, SeriesGenre.MOVIES, "Autor", "Beau Travail", "Drama visualmente hipnótico dirigido por Claire Denis."),
        IndexedCinemaEntry("Broadcast News", 1987, SeriesGenre.COMEDY, "Drama", "Broadcast News", "Comedia dramática sobre el periodismo televisivo."),
        IndexedCinemaEntry("Excalibur", 1981, SeriesGenre.ACTION, "Fantasía", "Excalibur", "Épica artúrica dirigida por John Boorman."),
        IndexedCinemaEntry("Koyaanisqatsi", 1982, SeriesGenre.DOCUMENTARY, "Experimental", "Koyaanisqatsi", "Sinfonía visual con música de Philip Glass."),
        IndexedCinemaEntry("Secretos y mentiras", 1996, SeriesGenre.MOVIES, "Drama", "Secrets & Lies", "Drama familiar ganador de la Palma de Oro de Mike Leigh."),
        IndexedCinemaEntry("La profesora de piano", 2001, SeriesGenre.MOVIES, "Autor", "La Pianiste", "Intenso drama psicológico de Michael Haneke."),
        IndexedCinemaEntry("La noche americana", 1973, SeriesGenre.MOVIES, "Cine Francés", "La Nuit américaine", "Carta de amor al cine dirigida por François Truffaut."),
        IndexedCinemaEntry("Amores Perros", 2000, SeriesGenre.THRILLER, "Cine Mexicano", "Amores Perros", "Ópera prima de Alejandro González Iñárritu que marcó el cine latino."),
        IndexedCinemaEntry("Las vacaciones del señor Hulot", 1953, SeriesGenre.COMEDY, "Cine Francés", "Les Vacances de M. Hulot", "Comedia visual entrañable de Jacques Tati."),
        IndexedCinemaEntry("Nuestra hospitalidad", 1923, SeriesGenre.COMEDY, "Cine Mudo", "Our Hospitality", "Clásico mudo de Buster Keaton."),
        IndexedCinemaEntry("Margaritas a los cerdos", 1966, SeriesGenre.COMEDY, "Nueva Ola Checa", "Sedmikrásky", "Irreverente joya experimental de Věra Chytilová."),
        IndexedCinemaEntry("Jeanne Dielman, 23 quai du Commerce, 1080 Bruselas", 1975, SeriesGenre.MOVIES, "Autor", "Jeanne Dielman", "Referente esencial del cine de autor de Chantal Akerman."),
        IndexedCinemaEntry("La cinta blanca", 2009, SeriesGenre.MYSTERY, "Drama", "Das weiße Band", "Misterio en blanco y negro dirigido por Michael Haneke."),
        IndexedCinemaEntry("F for Fake", 1973, SeriesGenre.DOCUMENTARY, "Ensayo", "F for Fake", "Ingenioso ensayo fílmico de Orson Welles sobre el arte y el engaño."),
        IndexedCinemaEntry("El cameraman", 1928, SeriesGenre.COMEDY, "Cine Mudo", "The Cameraman", "Comedia romántica clásica de Buster Keaton."),
        IndexedCinemaEntry("Kwaidan", 1964, SeriesGenre.HORROR, "Cine Japonés", "Kaidan", "Antología visual de relatos japoneses de fantasmas por Masaki Kobayashi."),
        IndexedCinemaEntry("Monsieur Verdoux", 1947, SeriesGenre.COMEDY, "Clásico", "Monsieur Verdoux", "Comedia negra brillante dirigida y protagonizada por Charlie Chaplin."),
        IndexedCinemaEntry("El corredor del shock", 1963, SeriesGenre.THRILLER, "Suspenso", "Shock Corridor", "Thriller psicológico dirigido por Samuel Fuller."),
        IndexedCinemaEntry("La vida y muerte del coronel Blimp", 1943, SeriesGenre.MOVIES, "Clásico", "The Life and Death of Colonel Blimp", "Clásico británico en Technicolor de Powell y Pressburger."),
        IndexedCinemaEntry("Un lugar en el sol", 1951, SeriesGenre.MOVIES, "Drama", "A Place in the Sun", "Drama romántico clásico con Montgomery Clift y Elizabeth Taylor."),
        IndexedCinemaEntry("Las noches de Cabiria", 1957, SeriesGenre.MOVIES, "Cine Italiano", "Le notti di Cabiria", "Emotiva obra maestra de Federico Fellini."),
        IndexedCinemaEntry("Naked", 1993, SeriesGenre.MOVIES, "Independiente", "Naked", "Drama británico intenso dirigido por Mike Leigh."),
        IndexedCinemaEntry("La tormenta de hielo", 1997, SeriesGenre.MOVIES, "Drama", "The Ice Storm", "Retrato familiar de los años 70 dirigido por Ang Lee."),
        IndexedCinemaEntry("The Act of Killing", 2012, SeriesGenre.DOCUMENTARY, "Documental", "The Act of Killing", "Documental impactante dirigido por Joshua Oppenheimer."),
        IndexedCinemaEntry("La edad de oro", 1930, SeriesGenre.MOVIES, "Surrealismo", "L'Âge d'or", "Clásico surrealista de Luis Buñuel."),
        IndexedCinemaEntry("Zero en conducta", 1933, SeriesGenre.COMEDY, "Cine Francés", "Zéro de conduite", "Mediometraje poético y rebelde de Jean Vigo."),
        IndexedCinemaEntry("Amor", 2012, SeriesGenre.MOVIES, "Drama", "Amour", "Conmovedora historia ganadora del Óscar y la Palma de Oro."),
        IndexedCinemaEntry("Escrito sobre el viento", 1956, SeriesGenre.MOVIES, "Melodrama", "Written on the Wind", "Colorido melodrama de Douglas Sirk."),
        IndexedCinemaEntry("Possession", 1981, SeriesGenre.HORROR, "Culto", "Possession", "Horror psicológico de culto de Andrzej Żuławski."),
        IndexedCinemaEntry("Detour", 1945, SeriesGenre.THRILLER, "Noir", "Detour", "Icónico cine negro independiente de Edgar G. Ulmer."),
        IndexedCinemaEntry("La hora del lobo", 1968, SeriesGenre.HORROR, "Autor", "Vargtimmen", "Drama psicológico y terror de Ingmar Bergman."),
        IndexedCinemaEntry("El navegante", 1924, SeriesGenre.COMEDY, "Cine Mudo", "The Navigator", "Comedia muda de aventuras con Buster Keaton."),
        IndexedCinemaEntry("El fantasma del paraíso", 1974, SeriesGenre.HORROR, "Musical Culto", "Phantom of the Paradise", "Ópera rock de culto dirigida por Brian De Palma."),
        IndexedCinemaEntry("McCabe y la señora Miller", 1971, SeriesGenre.MOVIES, "Western", "McCabe & Mrs. Miller", "Anti-western melancólico de Robert Altman."),
        IndexedCinemaEntry("Walkabout", 1971, SeriesGenre.ACTION, "Aventura", "Walkabout", "Supervivencia y lirismo visual en Australia por Nicolas Roeg."),
        IndexedCinemaEntry("El último emperador", 1987, SeriesGenre.MOVIES, "Épica", "The Last Emperor", "Biografía épica ganadora de nueve premios Óscar."),
        IndexedCinemaEntry("La bella y la bestia", 1946, SeriesGenre.MOVIES, "Fantasía", "La Belle et la Bête", "Clásico mágico y poético dirigido por Jean Cocteau."),
        IndexedCinemaEntry("Los mejores años de nuestra vida", 1946, SeriesGenre.MOVIES, "Drama", "The Best Years of Our Lives", "Obra maestra clásica sobre el regreso de la guerra."),
        IndexedCinemaEntry("La strada", 1954, SeriesGenre.MOVIES, "Cine Italiano", "La Strada", "Drama neorrealista inolvidable de Federico Fellini."),
        IndexedCinemaEntry("Todo sobre mi madre", 1999, SeriesGenre.MOVIES, "Cine Español", "Todo sobre mi madre", "Película de Pedro Almodóvar ganadora del Óscar."),
        IndexedCinemaEntry("Rompiendo las olas", 1996, SeriesGenre.MOVIES, "Autor", "Breaking the Waves", "Drama emocional intenso de Lars von Trier."),
        IndexedCinemaEntry("La montaña sagrada", 1973, SeriesGenre.SCI_FI, "Culto", "The Holy Mountain", "Cine surrealista y psicodélico de Alejandro Jodorowsky."),
        IndexedCinemaEntry("Synecdoche, Nueva York", 2008, SeriesGenre.MOVIES, "Autor", "Synecdoche, New York", "Ambiciosa obra de Charlie Kaufman."),
        IndexedCinemaEntry("Elegidos para la gloria", 1983, SeriesGenre.ACTION, "Aventura", "The Right Stuff", "Épica espacial sobre los primeros astronautas."),
        IndexedCinemaEntry("Las amargas lágrimas de Petra von Kant", 1972, SeriesGenre.MOVIES, "Autor", "Die bitteren Tränen der Petra von Kant", "Drama de cámara de Rainer Werner Fassbinder."),
        IndexedCinemaEntry("La última tentación de Cristo", 1988, SeriesGenre.MOVIES, "Drama", "The Last Temptation of Christ", "Reflexivo drama dirigido por Martin Scorsese."),
        IndexedCinemaEntry("Luna de papel", 1973, SeriesGenre.COMEDY, "Road Movie", "Paper Moon", "Encantadora comedia dramática de Peter Bogdanovich."),
        IndexedCinemaEntry("Vidas rebeldes", 1961, SeriesGenre.MOVIES, "Western", "The Misfits", "Clásico con Clark Gable y Marilyn Monroe."),
        IndexedCinemaEntry("La delgada línea roja", 1998, SeriesGenre.ACTION, "Bélico", "The Thin Red Line", "Poética película bélica de Terrence Malick."),
        IndexedCinemaEntry("Harakiri", 1962, SeriesGenre.ACTION, "Cine Japonés", "Seppuku", "Imprescindible drama de samuráis de Masaki Kobayashi."),
        IndexedCinemaEntry("Los viajes de Sullivan", 1941, SeriesGenre.COMEDY, "Clásico", "Sullivan's Travels", "Sátira clásica de Preston Sturges."),
        IndexedCinemaEntry("Local Hero", 1983, SeriesGenre.COMEDY, "Independiente", "Local Hero", "Cálida comedia escocesa de Bill Forsyth."),
        IndexedCinemaEntry("El inquilino", 1976, SeriesGenre.THRILLER, "Suspenso", "Le Locataire", "Thriller psicológico inquietante en París."),
        IndexedCinemaEntry("Pat Garrett y Billy the Kid", 1973, SeriesGenre.ACTION, "Western", "Pat Garrett and Billy the Kid", "Western crepuscular de Sam Peckinpah con música de Bob Dylan."),
        IndexedCinemaEntry("Desde el jardín", 1979, SeriesGenre.COMEDY, "Sátira", "Being There", "Sátira brillante protagonizada por Peter Sellers."),
        IndexedCinemaEntry("Hunger", 2008, SeriesGenre.MOVIES, "Drama", "Hunger", "Impactante debut de Steve McQueen."),
        IndexedCinemaEntry("El último tango en París", 1972, SeriesGenre.MOVIES, "Drama", "Last Tango in Paris", "Drama clásico dirigido por Bernardo Bertolucci."),
        IndexedCinemaEntry("Jules y Jim", 1962, SeriesGenre.MOVIES, "Cine Francés", "Jules et Jim", "Icono de la Nouvelle Vague de François Truffaut."),
        IndexedCinemaEntry("Persépolis", 2007, SeriesGenre.ANIMATION, "Animación", "Persepolis", "Celebrada película animada autobiográfica."),
        IndexedCinemaEntry("Mi querida Clementina", 1946, SeriesGenre.ACTION, "Western", "My Darling Clementine", "Western clásico de John Ford."),
        IndexedCinemaEntry("Nashville", 1975, SeriesGenre.MOVIES, "Drama", "Nashville", "Mosaico coral estadounidense dirigido por Robert Altman."),
        IndexedCinemaEntry("Ha nacido una estrella", 1954, SeriesGenre.MOVIES, "Musical", "A Star Is Born", "Versión musical dirigida por George Cukor con Judy Garland."),
        IndexedCinemaEntry("El año pasado en Marienbad", 1961, SeriesGenre.MYSTERY, "Autor", "L'Année dernière à Marienbad", "Enigma hipnótico de Alain Resnais."),
        IndexedCinemaEntry("El espíritu de la colmena", 1973, SeriesGenre.MOVIES, "Cine Español", "El espíritu de la colmena", "Obra maestra poética de Víctor Erice."),
        IndexedCinemaEntry("El conformista", 1970, SeriesGenre.THRILLER, "Cine Italiano", "Il conformista", "Cima visual de Bernardo Bertolucci."),
        IndexedCinemaEntry("Pather Panchali", 1955, SeriesGenre.MOVIES, "Cine Indio", "Pather Panchali", "Poético inicio de la trilogía de Apu de Satyajit Ray."),
        IndexedCinemaEntry("Amarcord", 1973, SeriesGenre.COMEDY, "Cine Italiano", "Amarcord", "Nostálgica obra maestra de Federico Fellini."),
        IndexedCinemaEntry("Al este del edén", 1955, SeriesGenre.MOVIES, "Drama", "East of Eden", "Drama clásico protagonizado por James Dean."),
        IndexedCinemaEntry("Ser o no ser", 1942, SeriesGenre.COMEDY, "Clásico", "To Be or Not to Be", "Brillante comedia de Ernst Lubitsch."),
        IndexedCinemaEntry("El hombre que sabía demasiado", 1934, SeriesGenre.THRILLER, "Hitchcock", "The Man Who Knew Too Much", "Clásico thriller de Alfred Hitchcock."),
        IndexedCinemaEntry("La regla del juego", 1939, SeriesGenre.COMEDY, "Cine Francés", "La Règle du jeu", "Obra maestra esencial de Jean Renoir."),
        IndexedCinemaEntry("L'Atalante", 1934, SeriesGenre.MOVIES, "Cine Francés", "L'Atalante", "Romance poético de Jean Vigo."),
        IndexedCinemaEntry("La pasión de Juana de Arco", 1928, SeriesGenre.MOVIES, "Cine Mudo", "La Passion de Jeanne d'Arc", "Obra cumbre de Carl Theodor Dreyer."),
        IndexedCinemaEntry("El acorazado Potemkin", 1925, SeriesGenre.ACTION, "Cine Mudo", "Battleship Potemkin", "Obra revolucionaria de Sergei Eisenstein."),
        IndexedCinemaEntry("El hombre de la cámara", 1929, SeriesGenre.DOCUMENTARY, "Cine Mudo", "Man with a Movie Camera", "Clásico experimental de Dziga Vertov."),
        IndexedCinemaEntry("El espejo", 1975, SeriesGenre.MOVIES, "Autor", "Zerkalo", "Poesía cinematográfica y memoria de Andrei Tarkovsky."),
        IndexedCinemaEntry("Andrei Rublev", 1966, SeriesGenre.MOVIES, "Épica", "Andrei Rublev", "Gran fresco medieval de Andrei Tarkovsky."),
        IndexedCinemaEntry("Al azar de Baltasar", 1966, SeriesGenre.MOVIES, "Cine Francés", "Au hasard Balthazar", "Conmovedora parábola de Robert Bresson."),
        IndexedCinemaEntry("Mulholland Drive", 2001, SeriesGenre.MYSTERY, "Culto", "Mulholland Drive", "Enigmático neo-noir de David Lynch."),
        IndexedCinemaEntry("Con faldas y a lo loco", 1959, SeriesGenre.COMEDY, "Comedia", "Some Like It Hot", "Legendaria comedia de Billy Wilder."),
        IndexedCinemaEntry("La palabra", 1955, SeriesGenre.MOVIES, "Autor", "Ordet", "Drama trascendente de Carl Theodor Dreyer."),
        IndexedCinemaEntry("Ocho y medio", 1963, SeriesGenre.MOVIES, "Cine Italiano", "8½", "Cumbre del cine sobre el cine de Federico Fellini."),
        IndexedCinemaEntry("La dolce vita", 1960, SeriesGenre.MOVIES, "Cine Italiano", "La Dolce Vita", "Retrato icónico de Roma dirigido por Federico Fellini."),
        IndexedCinemaEntry("Toro salvaje", 1980, SeriesGenre.MOVIES, "Drama", "Raging Bull", "Feroz biografía de boxeo de Martin Scorsese."),
        IndexedCinemaEntry("La noche del cazador", 1955, SeriesGenre.THRILLER, "Noir", "The Night of the Hunter", "Fábula oscura y gótica dirigida por Charles Laughton."),
        IndexedCinemaEntry("La aventura", 1960, SeriesGenre.MYSTERY, "Cine Italiano", "L'avventura", "Obra fundamental del cine moderno de Michelangelo Antonioni."),
        IndexedCinemaEntry("Casablanca", 1942, SeriesGenre.MOVIES, "Clásico", "Casablanca", "Inolvidable romance y drama en tiempos de guerra."),
        IndexedCinemaEntry("Blade Runner", 1982, SeriesGenre.SCI_FI, "Ciencia Ficción", "Blade Runner", "Obra maestra cyberpunk dirigida por Ridley Scott."),
        IndexedCinemaEntry("La ventana indiscreta", 1954, SeriesGenre.THRILLER, "Hitchcock", "Rear Window", "Suspenso impecable con James Stewart y Grace Kelly."),
        IndexedCinemaEntry("Sed de mal", 1958, SeriesGenre.THRILLER, "Noir", "Touch of Evil", "Clásico negro de Orson Welles con apertura legendaria."),

        // Bloque 2: Obras maestras universales, grandes épicas y ciclo Hitchcock
        IndexedCinemaEntry("Playtime", 1967, SeriesGenre.COMEDY, "Cine Francés", "PlayTime", "Comedia arquitectónica visionaria de Jacques Tati."),
        IndexedCinemaEntry("El crepúsculo de los dioses", 1950, SeriesGenre.THRILLER, "Noir", "Sunset Boulevard", "Obra maestra de Billy Wilder sobre Hollywood."),
        IndexedCinemaEntry("Barry Lyndon", 1975, SeriesGenre.MOVIES, "Épica", "Barry Lyndon", "Suntuoso drama de época de Stanley Kubrick."),
        IndexedCinemaEntry("El desprecio", 1963, SeriesGenre.MOVIES, "Cine Francés", "Le Mépris", "Clásico de la Nouvelle Vague de Jean-Luc Godard."),
        IndexedCinemaEntry("Close-Up", 1990, SeriesGenre.DOCUMENTARY, "Cine Iraní", "Close-Up", "Fusión poética entre documental y ficción de Abbas Kiarostami."),
        IndexedCinemaEntry("Stalker", 1979, SeriesGenre.SCI_FI, "Ciencia Ficción", "Stalker", "Viaje filosófico de Andrei Tarkovsky."),
        IndexedCinemaEntry("El Padrino", 1972, SeriesGenre.THRILLER, "Crimen", "The Godfather", "Clásico épico de Francis Ford Coppola."),
        IndexedCinemaEntry("El Padrino II", 1974, SeriesGenre.THRILLER, "Crimen", "The Godfather Part II", "Continuación legendaria ganadora de seis Óscar."),
        IndexedCinemaEntry("Apocalypse Now", 1979, SeriesGenre.ACTION, "Bélico", "Apocalypse Now", "Viaje al corazón de las tinieblas por Francis Ford Coppola."),
        IndexedCinemaEntry("Taxi Driver", 1976, SeriesGenre.THRILLER, "Drama", "Taxi Driver", "Clásico urbano de Martin Scorsese y Robert De Niro."),
        IndexedCinemaEntry("El club de la lucha", 1999, SeriesGenre.THRILLER, "Culto", "Fight Club", "Thriller satírico dirigido por David Fincher."),
        IndexedCinemaEntry("Pulp Fiction", 1994, SeriesGenre.THRILLER, "Crimen", "Pulp Fiction", "Clásico moderno de Quentin Tarantino."),
        IndexedCinemaEntry("Cantando bajo la lluvia", 1952, SeriesGenre.COMEDY, "Musical", "Singin' in the Rain", "El musical clásico por excelencia."),
        IndexedCinemaEntry("Uno de los nuestros", 1990, SeriesGenre.THRILLER, "Crimen", "Goodfellas", "Retrato vertiginoso de la mafia por Martin Scorsese."),
        IndexedCinemaEntry("El apartamento", 1960, SeriesGenre.COMEDY, "Comedia", "The Apartment", "Comedia dramática de Billy Wilder con Jack Lemmon."),
        IndexedCinemaEntry("Chinatown", 1974, SeriesGenre.MYSTERY, "Neo-Noir", "Chinatown", "Misterio noir esencial en Los Ángeles."),
        IndexedCinemaEntry("Hasta que llegó su hora", 1968, SeriesGenre.ACTION, "Western", "Once Upon a Time in the West", "Western operístico de Sergio Leone."),
        IndexedCinemaEntry("El caballero oscuro", 2008, SeriesGenre.ACTION, "Acción", "The Dark Knight", "Thriller épico dirigido por Christopher Nolan."),
        IndexedCinemaEntry("2001: Una odisea del espacio", 1968, SeriesGenre.SCI_FI, "Ciencia Ficción", "2001: A Space Odyssey", "Obra visionaria de Stanley Kubrick."),
        IndexedCinemaEntry("El imperio contraataca", 1980, SeriesGenre.SCI_FI, "Aventura", "The Empire Strikes Back", "Capítulo épico de la saga Star Wars."),
        IndexedCinemaEntry("Tiburón", 1975, SeriesGenre.THRILLER, "Suspenso", "Jaws", "El clásico thriller marítimo de Steven Spielberg."),
        IndexedCinemaEntry("En busca del arca perdida", 1981, SeriesGenre.ACTION, "Aventura", "Raiders of the Lost Ark", "Aventura icónica de Indiana Jones."),
        IndexedCinemaEntry("Cadena perpetua", 1994, SeriesGenre.MOVIES, "Drama", "The Shawshank Redemption", "Inolvidable historia de amistad y esperanza."),
        IndexedCinemaEntry("Star Wars", 1977, SeriesGenre.SCI_FI, "Aventura", "Star Wars: A New Hope", "La saga espacial que cambió el cine."),
        IndexedCinemaEntry("Psicosis", 1960, SeriesGenre.HORROR, "Hitchcock", "Psycho", "Obra maestra absoluta del suspenso de Alfred Hitchcock."),
        IndexedCinemaEntry("El silencio de los corderos", 1991, SeriesGenre.THRILLER, "Suspenso", "The Silence of the Lambs", "Thriller psicológico icónico ganador de cinco Óscar."),
        IndexedCinemaEntry("Salvar al soldado Ryan", 1998, SeriesGenre.ACTION, "Bélico", "Saving Private Ryan", "Impactante drama bélico de Steven Spielberg."),
        IndexedCinemaEntry("Alien, el octavo pasajero", 1979, SeriesGenre.HORROR, "Ciencia Ficción", "Alien", "Terror espacial clásico dirigido por Ridley Scott."),
        IndexedCinemaEntry("Aliens", 1986, SeriesGenre.ACTION, "Ciencia Ficción", "Aliens", "Secuela de acción y ciencia ficción de James Cameron."),
        IndexedCinemaEntry("El resplandor", 1980, SeriesGenre.HORROR, "Terror", "The Shining", "Terror psicológico icónico de Stanley Kubrick."),
        IndexedCinemaEntry("Origen", 2010, SeriesGenre.SCI_FI, "Ciencia Ficción", "Inception", "Thriller onírico de Christopher Nolan."),
        IndexedCinemaEntry("Interstellar", 2014, SeriesGenre.SCI_FI, "Ciencia Ficción", "Interstellar", "Odisea espacial emocional de Christopher Nolan."),
        IndexedCinemaEntry("El bueno, el feo y el malo", 1966, SeriesGenre.ACTION, "Western", "The Good, the Bad and the Ugly", "Spaghetti western inolvidable de Sergio Leone."),
        IndexedCinemaEntry("Érase una vez en América", 1984, SeriesGenre.THRILLER, "Crimen", "Once Upon a Time in America", "Gran épica nostálgica de Sergio Leone."),
        IndexedCinemaEntry("Cinema Paradiso", 1988, SeriesGenre.MOVIES, "Cine Italiano", "Nuovo Cinema Paradiso", "Emotivo homenaje al séptimo arte."),
        IndexedCinemaEntry("La vida es bella", 1997, SeriesGenre.COMEDY, "Drama", "La vita è bella", "Fábula conmovedora de Roberto Benigni."),
        IndexedCinemaEntry("El pianista", 2002, SeriesGenre.MOVIES, "Drama", "The Pianist", "Sobrecogedora historia de supervivencia."),
        IndexedCinemaEntry("La lista de Schindler", 1993, SeriesGenre.MOVIES, "Drama", "Schindler's List", "Drama histórico monumental de Steven Spielberg."),
        IndexedCinemaEntry("Forrest Gump", 1994, SeriesGenre.COMEDY, "Drama", "Forrest Gump", "Clásico moderno protagonizado por Tom Hanks."),
        IndexedCinemaEntry("El sexto sentido", 1999, SeriesGenre.THRILLER, "Suspenso", "The Sixth Sense", "Thriller sobrenatural célebre por su giro final."),
        IndexedCinemaEntry("El show de Truman", 1998, SeriesGenre.SCI_FI, "Sátira", "The Truman Show", "Visión adelantada a su tiempo protagonizada por Jim Carrey."),
        IndexedCinemaEntry("Braveheart", 1995, SeriesGenre.ACTION, "Épica", "Braveheart", "Épica histórica ganadora de cinco premios Óscar."),
        IndexedCinemaEntry("Gladiator", 2000, SeriesGenre.ACTION, "Épica", "Gladiator", "Aventura romana de Ridley Scott."),
        IndexedCinemaEntry("El señor de los anillos: La comunidad del anillo", 2001, SeriesGenre.ACTION, "Fantasía", "The Fellowship of the Ring", "Primera parte de la trilogía épica de Peter Jackson."),
        IndexedCinemaEntry("El señor de los anillos: Las dos torres", 2002, SeriesGenre.ACTION, "Fantasía", "The Two Towers", "Segunda parte de la travesía en la Tierra Media."),
        IndexedCinemaEntry("El señor de los anillos: El retorno del rey", 2003, SeriesGenre.ACTION, "Fantasía", "The Return of the King", "Desenlace épico ganador de once Óscar."),
        IndexedCinemaEntry("Matrix", 1999, SeriesGenre.SCI_FI, "Ciencia Ficción", "The Matrix", "Revolución visual y filosófica de la ciencia ficción."),
        IndexedCinemaEntry("Terminator 2: El juicio final", 1991, SeriesGenre.ACTION, "Ciencia Ficción", "Terminator 2: Judgment Day", "Referente absoluto del cine de acción."),
        IndexedCinemaEntry("Regreso al futuro", 1985, SeriesGenre.SCI_FI, "Aventura", "Back to the Future", "Aventura clásica de viajes en el tiempo."),
        IndexedCinemaEntry("Indiana Jones y la última cruzada", 1989, SeriesGenre.ACTION, "Aventura", "Indiana Jones and the Last Crusade", "Aventura clásica con Harrison Ford y Sean Connery."),
        IndexedCinemaEntry("Parque Jurásico", 1993, SeriesGenre.SCI_FI, "Aventura", "Jurassic Park", "Hito de la aventura y los efectos visuales."),
        IndexedCinemaEntry("E.T., el extraterrestre", 1982, SeriesGenre.SCI_FI, "Familia", "E.T. the Extra-Terrestrial", "Entrañable clásico familiar de Steven Spielberg."),
        IndexedCinemaEntry("El exorcista", 1973, SeriesGenre.HORROR, "Terror", "The Exorcist", "Clásico indiscutible del cine de terror."),
        IndexedCinemaEntry("La naranja mecánica", 1971, SeriesGenre.SCI_FI, "Culto", "A Clockwork Orange", "Sátira distópica de Stanley Kubrick."),
        IndexedCinemaEntry("La chaqueta metálica", 1987, SeriesGenre.ACTION, "Bélico", "Full Metal Jacket", "Mirada implacable de Stanley Kubrick."),
        IndexedCinemaEntry("Senderos de gloria", 1957, SeriesGenre.ACTION, "Bélico", "Paths of Glory", "Drama antibélico fundamental de Stanley Kubrick."),
        IndexedCinemaEntry("Espartaco", 1960, SeriesGenre.ACTION, "Épica", "Spartacus", "Gran epopeya histórica con Kirk Douglas."),
        IndexedCinemaEntry("Lawrence de Arabia", 1962, SeriesGenre.ACTION, "Épica", "Lawrence of Arabia", "Monumento cinematográfico dirigido por David Lean."),
        IndexedCinemaEntry("El puente sobre el río Kwai", 1957, SeriesGenre.ACTION, "Bélico", "The Bridge on the River Kwai", "Clásico ganador de siete premios Óscar."),
        IndexedCinemaEntry("Ben-Hur", 1959, SeriesGenre.ACTION, "Épica", "Ben-Hur", "Legendaria superproducción histórica."),
        IndexedCinemaEntry("Los diez mandamientos", 1956, SeriesGenre.ACTION, "Épica", "The Ten Commandments", "Clásico monumental de Cecil B. DeMille."),
        IndexedCinemaEntry("Cleopatra", 1963, SeriesGenre.MOVIES, "Épica", "Cleopatra", "Superproducción clásica con Elizabeth Taylor."),
        IndexedCinemaEntry("Lo que el viento se llevó", 1939, SeriesGenre.MOVIES, "Clásico", "Gone with the Wind", "Clásico histórico del cine dorado de Hollywood."),
        IndexedCinemaEntry("El mago de Oz", 1939, SeriesGenre.MOVIES, "Fantasía", "The Wizard of Oz", "Inolvidable musical de fantasía en Technicolor."),
        IndexedCinemaEntry("Ciudadano Kane", 1941, SeriesGenre.MOVIES, "Clásico", "Citizen Kane", "Revolución narrativa dirigida por Orson Welles."),
        IndexedCinemaEntry("Vértigo", 1958, SeriesGenre.MYSTERY, "Hitchcock", "Vertigo", "Cima del misterio obsesivo de Alfred Hitchcock."),
        IndexedCinemaEntry("Con la muerte en los talones", 1959, SeriesGenre.THRILLER, "Hitchcock", "North by Northwest", "Aventura elegante de espionaje con Cary Grant."),
        IndexedCinemaEntry("Encadenados", 1946, SeriesGenre.THRILLER, "Hitchcock", "Notorious", "Clásico de espionaje y romance de Alfred Hitchcock."),
        IndexedCinemaEntry("Rebeca", 1940, SeriesGenre.MYSTERY, "Hitchcock", "Rebecca", "Drama gótico ganador del Óscar a mejor película."),
        IndexedCinemaEntry("Crimen perfecto", 1954, SeriesGenre.THRILLER, "Hitchcock", "Dial M for Murder", "Ingenioso thriller de cámara de Hitchcock."),
        IndexedCinemaEntry("La soga", 1948, SeriesGenre.THRILLER, "Hitchcock", "Rope", "Thriller experimental rodado en falsos planos secuencia."),
        IndexedCinemaEntry("Los pájaros", 1963, SeriesGenre.HORROR, "Hitchcock", "The Birds", "Clásico del suspenso natural de Alfred Hitchcock."),
        IndexedCinemaEntry("Frenesí", 1972, SeriesGenre.THRILLER, "Hitchcock", "Frenzy", "Thriller británico tardío de Alfred Hitchcock."),
        IndexedCinemaEntry("La trama", 1976, SeriesGenre.COMEDY, "Hitchcock", "Family Plot", "Última película dirigida por Alfred Hitchcock."),
        IndexedCinemaEntry("Extraños en un tren", 1951, SeriesGenre.THRILLER, "Hitchcock", "Strangers on a Train", "Duelo psicológico inolvidable de Alfred Hitchcock."),
        IndexedCinemaEntry("La sombra de una duda", 1943, SeriesGenre.THRILLER, "Hitchcock", "Shadow of a Doubt", "Uno de los suspensos favoritos del propio Hitchcock."),
        IndexedCinemaEntry("El proceso Paradine", 1947, SeriesGenre.MYSTERY, "Hitchcock", "The Paradine Case", "Drama judicial protagonizado por Gregory Peck."),
        IndexedCinemaEntry("Atormentada", 1949, SeriesGenre.MYSTERY, "Hitchcock", "Under Capricorn", "Drama romántico de época dirigido por Hitchcock."),
        IndexedCinemaEntry("Yo confieso", 1953, SeriesGenre.THRILLER, "Hitchcock", "I Confess", "Intenso dilema moral protagonizado por Montgomery Clift."),
        IndexedCinemaEntry("El hombre que sabía demasiado", 1956, SeriesGenre.THRILLER, "Hitchcock", "The Man Who Knew Too Much", "Remake en color con James Stewart y Doris Day."),
        IndexedCinemaEntry("Pero... ¿quién mató a Harry?", 1955, SeriesGenre.COMEDY, "Hitchcock", "The Trouble with Harry", "Comedia negra bucólica de Alfred Hitchcock."),
        IndexedCinemaEntry("El hombre equivocado", 1956, SeriesGenre.THRILLER, "Hitchcock", "The Wrong Man", "Drama realista basado en hechos reales."),
        IndexedCinemaEntry("Marnie, la ladrona", 1964, SeriesGenre.THRILLER, "Hitchcock", "Marnie", "Thriller psicológico con Tippi Hedren y Sean Connery."),
        IndexedCinemaEntry("Cortina rasgada", 1966, SeriesGenre.THRILLER, "Hitchcock", "Torn Curtain", "Suspenso en la Guerra Fría con Paul Newman."),
        IndexedCinemaEntry("Topaz", 1969, SeriesGenre.THRILLER, "Hitchcock", "Topaz", "Thriller de espionaje internacional de Alfred Hitchcock."),

        // Bloque 3 y 4 (deduplicados): Grandes maestros del cine japonés
        IndexedCinemaEntry("Rashomon", 1950, SeriesGenre.MYSTERY, "Cine Japonés", "Rashōmon", "Obra fundamental de Akira Kurosawa sobre la verdad relativa."),
        IndexedCinemaEntry("Los siete samuráis", 1954, SeriesGenre.ACTION, "Cine Japonés", "Shichinin no Samurai", "Épica inmortal de samuráis dirigida por Akira Kurosawa."),
        IndexedCinemaEntry("Trono de sangre", 1957, SeriesGenre.ACTION, "Cine Japonés", "Kumonosu-jō", "Adaptación magistral de Macbeth por Akira Kurosawa."),
        IndexedCinemaEntry("La fortaleza escondida", 1958, SeriesGenre.ACTION, "Cine Japonés", "Kakushi toride no san akunin", "Gran aventura de Kurosawa que inspiró Star Wars."),
        IndexedCinemaEntry("Yojimbo", 1961, SeriesGenre.ACTION, "Cine Japonés", "Yōjinbō", "Samurái solitario protagonizado por Toshiro Mifune."),
        IndexedCinemaEntry("Sanjuro", 1962, SeriesGenre.ACTION, "Cine Japonés", "Tsubaki Sanjūrō", "Secuela irónica y brillante de Yojimbo."),
        IndexedCinemaEntry("El infierno del odio", 1963, SeriesGenre.THRILLER, "Cine Japonés", "Tengoku to Jigoku", "Obra maestra policial de Akira Kurosawa."),
        IndexedCinemaEntry("Barbarroja", 1965, SeriesGenre.MOVIES, "Cine Japonés", "Akahige", "Conmovedor drama humanista de Akira Kurosawa."),
        IndexedCinemaEntry("Dersu Uzala", 1975, SeriesGenre.NATURE, "Aventura", "Dersu Uzala", "Poética película ganadora del Óscar de Akira Kurosawa."),
        IndexedCinemaEntry("Kagemusha", 1980, SeriesGenre.ACTION, "Cine Japonés", "Kagemusha", "Majestuosa épica samurái ganadora de la Palma de Oro."),
        IndexedCinemaEntry("Ran", 1985, SeriesGenre.ACTION, "Cine Japonés", "Ran", "Monumental tragedia visual de Akira Kurosawa."),
        IndexedCinemaEntry("Sueños", 1990, SeriesGenre.MOVIES, "Cine Japonés", "Yume", "Ocho viñetas visuales oníricas de Akira Kurosawa."),
        IndexedCinemaEntry("Rapsodia en agosto", 1991, SeriesGenre.MOVIES, "Cine Japonés", "Hachigatsu no kyōshikyoku", "Reflexión sobre la memoria dirigida por Kurosawa."),
        IndexedCinemaEntry("Madadayo", 1993, SeriesGenre.MOVIES, "Cine Japonés", "Madadayo", "Última película de Akira Kurosawa."),
        IndexedCinemaEntry("Cuentos de Tokio", 1953, SeriesGenre.MOVIES, "Cine Japonés", "Tōkyō Monogatari", "Cumbre emotiva de Yasujirō Ozu."),
        IndexedCinemaEntry("Primavera tardía", 1949, SeriesGenre.MOVIES, "Cine Japonés", "Banshun", "Delicado retrato familiar de Yasujirō Ozu."),
        IndexedCinemaEntry("El sabor del sake", 1962, SeriesGenre.MOVIES, "Cine Japonés", "Sanma no Aji", "Última película en color de Yasujirō Ozu."),
        IndexedCinemaEntry("La tumba de las luciérnagas", 1988, SeriesGenre.ANIMATION, "Anime", "Hotaru no Haka", "Conmovedora obra maestra animada de Studio Ghibli."),
        IndexedCinemaEntry("La puerta del infierno", 1953, SeriesGenre.MOVIES, "Cine Japonés", "Jigokumon", "Clásico histórico japonés ganador del Óscar."),
        IndexedCinemaEntry("El imperio de los sentidos", 1976, SeriesGenre.MOVIES, "Cine Japonés", "Ai no Korīda", "Polémico drama dirigido por Nagisa Ōshima."),
        IndexedCinemaEntry("El imperio de la pasión", 1978, SeriesGenre.MYSTERY, "Cine Japonés", "Ai no Bōrei", "Historia de fantasmas y culpa dirigida por Nagisa Ōshima."),
        IndexedCinemaEntry("Feliz Navidad, Mr. Lawrence", 1983, SeriesGenre.MOVIES, "Cine Japonés", "Merry Christmas, Mr. Lawrence", "Drama bélico con David Bowie y Ryuichi Sakamoto."),
        IndexedCinemaEntry("Onibaba", 1964, SeriesGenre.HORROR, "Cine Japonés", "Onibaba", "Atmosférico terror japonés de Kaneto Shindō."),
        IndexedCinemaEntry("Kuroneko", 1968, SeriesGenre.HORROR, "Cine Japonés", "Yabu no naka no kuroneko", "Sobrenatural fábula japonesa en blanco y negro."),
        IndexedCinemaEntry("El rostro de otro", 1966, SeriesGenre.SCI_FI, "Cine Japonés", "Tanin no Kao", "Inquietante parábola de identidad de Hiroshi Teshigahara."),
        IndexedCinemaEntry("La mujer de la arena", 1964, SeriesGenre.MYSTERY, "Cine Japonés", "Suna no Onna", "Obra maestra existencial de Hiroshi Teshigahara."),
        IndexedCinemaEntry("La isla", 1960, SeriesGenre.MOVIES, "Cine Japonés", "Hadaka no Shima", "Poema cinematográfico sin diálogos de Kaneto Shindō."),
        IndexedCinemaEntry("El asesinato", 1964, SeriesGenre.ACTION, "Cine Japonés", "Ansatsu", "Thriller político de samuráis de Masahiro Shinoda.")
    )

    /** Guaranteed duplicate-free list keyed by normalized title + year. */
    val entries: List<IndexedCinemaEntry> = rawEntries.distinctBy { entry ->
        SmartSearchDeduplicator.buildCanonicalKey(SmartMediaType.MOVIE, entry.title, entry.year)
    }
}
