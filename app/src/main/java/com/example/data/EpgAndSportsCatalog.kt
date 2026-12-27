package com.example.data

import com.example.model.AnnouncementItem
import com.example.model.BannerPromoItem
import com.example.model.ChannelCategory
import com.example.model.EpgProgramSlot
import com.example.model.FootballLeagueFilter
import com.example.model.SportsEventItem
import com.example.model.TvChannel
import java.security.MessageDigest
import java.util.Calendar
import java.util.Locale

object AdminBootstrapConfig {
    val OFFICIAL_ADMIN_EMAILS: Set<String> = setOf(
        "mguate764@gmail.com",
        "luisalbertoarenalesmuj5@gmail.com"
    )

    // Exact display casing for UI badges (equal privileges, no primary/secondary)
    val OFFICIAL_ADMIN_DISPLAY_LIST: List<String> = listOf(
        "mguate764@gmail.com",
        "Luisalbertoarenalesmuj5@gmail.com"
    )

    fun isOfficialStudioAdminEmail(email: String?): Boolean {
        val normalized = email?.trim()?.lowercase(Locale.ROOT).orEmpty()
        return normalized.isNotEmpty() && normalized in OFFICIAL_ADMIN_EMAILS
    }
}

object ParentalPinHasher {
    fun sha256(rawPin: String): String {
        val clean = rawPin.trim()
        if (clean.isEmpty()) return ""
        val digest = MessageDigest.getInstance("SHA-256").digest(clean.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}

object EpgAndSportsCatalog {

    fun buildEpgForChannel(channel: TvChannel, nowMillis: Long = System.currentTimeMillis()): List<EpgProgramSlot> {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val currentHour = cal.get(Calendar.HOUR_OF_DAY)
        val currentMin = cal.get(Calendar.MINUTE)
        val progress = (currentMin / 60f).coerceIn(0.08f, 0.94f)

        fun fmtRange(startH: Int): String {
            val h0 = ((startH % 24) + 24) % 24
            val h1 = ((startH + 1) % 24 + 24) % 24
            return String.format(Locale.US, "%02d:00 - %02d:00", h0, h1)
        }

        val (prevTitle, nextTitle, laterTitle) = when (channel.category) {
            ChannelCategory.SPORTS,
            ChannelCategory.ESPN_PRO,
            ChannelCategory.SPANISH_LEAGUE,
            ChannelCategory.CHAMPIONS_LEAGUE,
            ChannelCategory.LIGA_GUATEMALA -> Triple(
                "Previa y análisis táctico",
                "Resumen de jornada y goles",
                "Debate deportivo nocturno"
            )
            ChannelCategory.NEWS -> Triple(
                "Boletín informativo matinal",
                "Actualidad internacional en vivo",
                "Análisis económico y reportajes"
            )
            ChannelCategory.HORROR -> Triple(
                "Clásicos del suspenso",
                "Maratón nocturno de terror",
                "Especial cine de culto oscuro"
            )
            ChannelCategory.MOVIES -> Triple(
                "Cine estelar en emisión",
                "Función doble de cartelera",
                "Cine internacional sin cortes"
            )
            ChannelCategory.SERIES -> Triple(
                "Episodio anterior",
                "Continuación de temporada",
                "Maratón de episodios"
            )
            ChannelCategory.DOCUMENTARY -> Triple(
                "Planeta y ciencia en HD",
                "Crónicas de historia y tecnología",
                "Exploración salvaje"
            )
            ChannelCategory.MUSIC -> Triple(
                "Éxitos del momento",
                "Sesiones y conciertos en vivo",
                "Top musical internacional"
            )
            else -> Triple(
                "Bloque anterior de programación",
                "Siguiente programa en ${channel.name}",
                "Programación estelar continua"
            )
        }

        return listOf(
            EpgProgramSlot(
                id = "${channel.id}_now",
                channelId = channel.id,
                timeRangeLabel = fmtRange(currentHour),
                title = channel.currentProgram.ifBlank { "${channel.name} en vivo" },
                categoryLabel = channel.category.labelEs,
                description = "Emisión en curso • ${channel.country} • ${channel.language}",
                isLiveNow = true,
                progressFraction = progress
            ),
            EpgProgramSlot(
                id = "${channel.id}_next",
                channelId = channel.id,
                timeRangeLabel = fmtRange(currentHour + 1),
                title = nextTitle,
                categoryLabel = channel.category.labelEs,
                description = "A continuación en ${channel.name}"
            ),
            EpgProgramSlot(
                id = "${channel.id}_later",
                channelId = channel.id,
                timeRangeLabel = fmtRange(currentHour + 2),
                title = laterTitle,
                categoryLabel = channel.category.labelEs,
                description = "Bloque siguiente • Señal abierta IPTV"
            ),
            EpgProgramSlot(
                id = "${channel.id}_prev",
                channelId = channel.id,
                timeRangeLabel = fmtRange(currentHour - 1),
                title = prevTitle,
                categoryLabel = channel.category.labelEs,
                description = "Bloque emitido anteriormente"
            )
        )
    }

    fun buildCategoryEpgGrid(
        channels: List<TvChannel>,
        query: String = "",
        limit: Int = 80,
        nowMillis: Long = System.currentTimeMillis()
    ): List<Pair<TvChannel, List<EpgProgramSlot>>> {
        val cleanQuery = query.trim()
        val matching = if (cleanQuery.isEmpty()) {
            channels.asSequence()
        } else {
            channels.asSequence().filter { ch ->
                ch.name.contains(cleanQuery, ignoreCase = true) ||
                    ch.currentProgram.contains(cleanQuery, ignoreCase = true) ||
                    ch.category.labelEs.contains(cleanQuery, ignoreCase = true) ||
                    ch.country.contains(cleanQuery, ignoreCase = true)
            }
        }
        return matching
            .distinctBy { it.id }
            .take(limit)
            .map { channel -> channel to buildEpgForChannel(channel, nowMillis) }
            .toList()
    }

    val curatedSportsEvents: List<SportsEventItem> = listOf(
        SportsEventItem(
            id = "sport_laliga_rmtv",
            title = "Real Madrid TV • Análisis y Cantera",
            competition = "LaLiga España • Señal Oficial",
            leagueFilter = FootballLeagueFilter.LALIGA,
            homeTeam = "Real Madrid",
            awayTeam = "LaLiga Matchday",
            scheduleDateLabel = "Hoy • Programación Diaria",
            timeLabel = "24/7 En Vivo",
            venue = "Ciudad Real Madrid",
            broadcasterLabel = "Real Madrid TV HD (Canal 103)",
            statusLabel = "EN VIVO",
            scoreOrNote = "Previas, ruedas de prensa y fútbol formativo oficial",
            channelCategoryHint = ChannelCategory.SPANISH_LEAGUE,
            isLiveNow = true
        ),
        SportsEventItem(
            id = "sport_copa_rey_zaragoza_fcb",
            title = "Copa del Rey • Cobertura Informativa",
            competition = "Copa del Rey MAPFRE",
            leagueFilter = FootballLeagueFilter.LALIGA,
            homeTeam = "Real Zaragoza",
            awayTeam = "FC Barcelona",
            scheduleDateLabel = "Calendario Oficial RFEF",
            timeLabel = "14:00 Centroamérica",
            venue = "Estadio Ibercaja",
            broadcasterLabel = "Teledeporte / RTVE & Canales España",
            statusLabel = "PRÓXIMO",
            scoreOrNote = "Sigue la previa y programación deportiva abierta en la categoría Liga Española",
            channelCategoryHint = ChannelCategory.SPANISH_LEAGUE,
            isLiveNow = false
        ),
        SportsEventItem(
            id = "sport_champions_golazo",
            title = "UEFA Champions & Fútbol Europeo",
            competition = "UEFA Champions League",
            leagueFilter = FootballLeagueFilter.CHAMPIONS,
            homeTeam = "Europa Elite",
            awayTeam = "Matchweek Focus",
            scheduleDateLabel = "Martes y Miércoles Europeos",
            timeLabel = "13:45 - 16:00 GT",
            venue = "Sedes UEFA",
            broadcasterLabel = "CBS Sports Golazo / Teledeporte / DAZN FAST",
            statusLabel = "EN VIVO",
            scoreOrNote = "Resúmenes, debates tácticos y señales deportivas autorizadas",
            channelCategoryHint = ChannelCategory.CHAMPIONS_LEAGUE,
            isLiveNow = true
        ),
        SportsEventItem(
            id = "sport_liga_gt",
            title = "Liga Nacional de Guatemala • Jornada",
            competition = "Liga Guatemala",
            leagueFilter = FootballLeagueFilter.LIGA_GT,
            homeTeam = "Clubes Liga GT",
            awayTeam = "Selección Guatemala",
            scheduleDateLabel = "Fin de Semana",
            timeLabel = "11:00 - 20:00 GT",
            venue = "Estadios Nacionales GT",
            broadcasterLabel = "TV Azteca Guate / Chapín TV",
            statusLabel = "DESTACADO",
            scoreOrNote = "Cobertura abierta y resúmenes del fútbol chapín",
            channelCategoryHint = ChannelCategory.LIGA_GUATEMALA,
            isLiveNow = false
        ),
        SportsEventItem(
            id = "sport_premier_usa",
            title = "Premier League & MLS Studio",
            competition = "Premier League / MLS",
            leagueFilter = FootballLeagueFilter.PREMIER,
            homeTeam = "Premier Clubs",
            awayTeam = "USA & MLS",
            scheduleDateLabel = "Sábado y Domingo",
            timeLabel = "09:00 - 19:00 GT",
            venue = "Reino Unido / EE. UU.",
            broadcasterLabel = "FIFA+ / Fubo Sports / Red Bull TV",
            statusLabel = "PRÓXIMO",
            scoreOrNote = "Magazines internacionales, partidos históricos y torneos abiertos",
            channelCategoryHint = ChannelCategory.SPORTS,
            isLiveNow = false
        ),
        SportsEventItem(
            id = "sport_espn_pro",
            title = "Centro Deportivo ESPN PRO & Fútbol Mundial",
            competition = "Cobertura Multi-Liga",
            leagueFilter = FootballLeagueFilter.ALL,
            homeTeam = "Bundesliga / Serie A",
            awayTeam = "Ligue 1 / Liga MX",
            scheduleDateLabel = "Diario",
            timeLabel = "Todo el día",
            venue = "Señal Internacional",
            broadcasterLabel = "ESPN PRO / FOX / Claro Sports",
            statusLabel = "EN VIVO",
            scoreOrNote = "Accede directo al centro de canales deportivos con multi-espejo",
            channelCategoryHint = ChannelCategory.ESPN_PRO,
            isLiveNow = true
        )
    )

    val defaultAnnouncements: List<AnnouncementItem> = listOf(
        AnnouncementItem(
            id = "ann_vexora_200",
            title = "Vexora TV Plataforma Next-Gen",
            body = "Nueva interfaz negro, violeta y azul eléctrico con EPG en vivo, control de brillo/volumen por gestos, subtítulos y control parental.",
            category = "NOVEDAD",
            dateLabel = "Hoy",
            pinned = true
        ),
        AnnouncementItem(
            id = "ann_sports_hub",
            title = "Hub de Deportes y Calendario en Vivo",
            body = "Consulta ligas de fútbol, canales deportivos verificados y horarios centroamericanos y sudamericanos en un solo lugar.",
            category = "DEPORTES",
            dateLabel = "Activo",
            pinned = false
        )
    )

    val defaultBanners: List<BannerPromoItem> = listOf(
        BannerPromoItem(
            id = "banner_vip_1",
            title = "VEXORA TV PREMIUM",
            subtitle = "Cine, Series, Deportes y TV en Vivo con recuperación automática de señal y EPG.",
            badgeText = "ULTRA PRO • 4K",
            ctaLabel = "Ver Ahora",
            targetType = "MOVIES"
        )
    )
}
