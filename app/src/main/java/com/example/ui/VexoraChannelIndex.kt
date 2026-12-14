package com.example.ui

import com.example.model.ChannelCategory
import com.example.model.FootballLeagueFilter
import com.example.model.TvChannel

data class PrecomputedChannelRails(
    val sourceChannels: List<TvChannel>,
    val spanishLeagueChannels: List<TvChannel>,
    val championsLeagueChannels: List<TvChannel>,
    val guatemalaChannels: List<TvChannel>,
    val usaChannels: List<TvChannel>,
    val espnProChannels: List<TvChannel>,
    val footballLeaguesChannels: List<TvChannel>,
    val horrorAndSeriesLiveChannels: List<TvChannel>,
    val byCategory: Map<ChannelCategory, List<TvChannel>>
)

object VexoraChannelIndex {

    private val EUROPEAN_FOOTBALL_CODES = setOf("es", "uk", "de", "it", "fr")
    private val GT_PLAYLIST_IDS = setOf(
        "pub_gt", "pub_gt_more", "pub_gt_sports_iptv", "iptv_org_gt", "country_gt"
    )
    private val US_PLAYLIST_IDS = setOf(
        "pub_us_iptv",
        "pub_free_tv_usa",
        "pub_us_more",
        "pub_free_tv_usa_more",
        "pub_us_sports_iptv",
        "pub_free_tv_us_sports",
        "iptv_org_us",
        "free_tv_usa",
        "country_us"
    )

    private val SPANISH_LEAGUE_ES_TOKENS = arrayOf(
        "fútbol", "futbol", "laliga", "copa del rey", "deport", "teledeporte",
        "real madrid", "barça", "barca", "betis", "sevilla", "málaga", "malaga",
        "tv3", "etb", "canal sur", "tvg", "gol play", "esport3", "vinx", "la 1"
    )
    private val SPANISH_LEAGUE_GLOBAL_TOKENS = arrayOf(
        "laliga", "fútbol español", "futbol espanol", "real madrid", "top barça",
        "top barca", "fc barcelona", "betis tv", "sevilla fc", "málaga cf", "malaga cf",
        "canal sur", "tv3 hd", "etb 1", "tvg eventos", "morethansports",
        "vinx deportes", "esport3", "teledeporte", "gol play", "fifa+ españa",
        "bein sports xtra en español"
    )
    private val CHAMPIONS_TOKENS = arrayOf(
        "champions", "uefa", "europa league", "golazo", "real madrid",
        "top barça", "top barca", "fc barcelona", "bein sports xtra"
    )
    private val GUATEMALA_TOKENS = arrayOf("guatemala", "azteca guate", "antigua sports", "aurora media")
    private val USA_COUNTRY_TOKENS = arrayOf("estados unidos", "ee. uu.")
    private val GUATEMALA_LEAGUE_TOKENS = arrayOf(
        "guatemala", "liga nacional", "antigua sports", "azteca guate",
        "centroamérica", "centroamerica"
    )
    private val USA_SPORTS_TOKENS = arrayOf(
        "estados unidos", "ee. uu.", "mls", "cbs sports", "golazo", "acc digital",
        "stadium", "the ocho", "espn8", "fox sports", "fox deportes", "fs1", "fs2",
        "roku sports", "yahoo", "floracing", "swerve combat", "bein sports xtra"
    )
    private val LALIGA_TOKENS = arrayOf("laliga", "españa")
    private val PREMIER_TOKENS = arrayOf("premier", "reino unido", "golazo", "bein sports xtra")
    private val BUNDESLIGA_TOKENS = arrayOf("bundesliga", "alemania", "red bull")
    private val SERIE_A_TOKENS = arrayOf("serie a", "calcio", "italia", "golazo")
    private val LIGUE_1_TOKENS = arrayOf("ligue 1", "francia", "bein sports xtra")
    private val LIGA_MX_TOKENS = arrayOf("liga mx", "méxico", "mexico", "claro sports")

    fun hasTokenIn(text: String, vararg tokens: String): Boolean {
        if (text.isEmpty()) return false
        for (token in tokens) {
            if (text.contains(token, ignoreCase = true)) return true
        }
        return false
    }

    fun hasNameOrProgramToken(channel: TvChannel, vararg tokens: String): Boolean {
        for (token in tokens) {
            if (channel.name.contains(token, ignoreCase = true) ||
                channel.currentProgram.contains(token, ignoreCase = true)
            ) {
                return true
            }
        }
        return false
    }

    fun channelHasAnyToken(channel: TvChannel, tokens: Array<String>): Boolean {
        for (token in tokens) {
            if (channel.name.contains(token, ignoreCase = true) ||
                channel.currentProgram.contains(token, ignoreCase = true) ||
                channel.country.contains(token, ignoreCase = true)
            ) {
                return true
            }
        }
        return false
    }

    fun isGtSportsOrPriority(ch: TvChannel): Boolean =
        ch.category == ChannelCategory.SPORTS ||
            hasNameOrProgramToken(ch, "liga", "fútbol", "futbol", "azteca", "antigua sports")

    fun isSpanishLeagueChannel(channel: TvChannel): Boolean {
        if (channel.countryCode == "es" && (channel.category == ChannelCategory.SPORTS ||
                channelHasAnyToken(channel, SPANISH_LEAGUE_ES_TOKENS))
        ) {
            return true
        }
        return channelHasAnyToken(channel, SPANISH_LEAGUE_GLOBAL_TOKENS)
    }

    fun isChampionsLeagueChannel(channel: TvChannel): Boolean {
        if (channelHasAnyToken(channel, CHAMPIONS_TOKENS)) {
            return true
        }
        return channel.countryCode in EUROPEAN_FOOTBALL_CODES &&
            channel.category == ChannelCategory.SPORTS
    }

    fun isGuatemalaChannel(channel: TvChannel): Boolean {
        if (channel.countryCode == "gt") return true
        if (channel.playlistId in GT_PLAYLIST_IDS) return true
        if (channel.countryCode != "all" && channel.countryCode.isNotBlank()) return false
        return channelHasAnyToken(channel, GUATEMALA_TOKENS)
    }

    fun isUsaChannel(channel: TvChannel): Boolean {
        if (isGuatemalaChannel(channel)) return false
        if (channel.countryCode == "us") return true
        if (channel.playlistId in US_PLAYLIST_IDS) return true
        if (channel.countryCode != "all" && channel.countryCode.isNotBlank()) return false
        return channelHasAnyToken(channel, USA_COUNTRY_TOKENS)
    }

    fun isGuatemalaLeagueChannel(channel: TvChannel): Boolean {
        if (channel.countryCode == "gt") return true
        return channelHasAnyToken(channel, GUATEMALA_LEAGUE_TOKENS)
    }

    fun isEspnChannel(channel: TvChannel): Boolean =
        channel.id.contains("espn", ignoreCase = true) ||
            channel.id.contains("the ocho", ignoreCase = true) ||
            channel.name.contains("espn", ignoreCase = true) ||
            channel.name.contains("the ocho", ignoreCase = true) ||
            channel.currentProgram.contains("espn", ignoreCase = true) ||
            channel.currentProgram.contains("the ocho", ignoreCase = true)

    fun isUsaSportsChannel(channel: TvChannel): Boolean {
        if (channel.countryCode == "us" && channel.category == ChannelCategory.SPORTS) return true
        return channelHasAnyToken(channel, USA_SPORTS_TOKENS)
    }

    fun matchesFootballLeague(channel: TvChannel, league: FootballLeagueFilter): Boolean {
        return when (league) {
            FootballLeagueFilter.ALL -> true
            FootballLeagueFilter.LALIGA -> isSpanishLeagueChannel(channel) ||
                channelHasAnyToken(channel, LALIGA_TOKENS)
            FootballLeagueFilter.LIGA_GT -> isGuatemalaLeagueChannel(channel)
            FootballLeagueFilter.USA_SPORTS -> isUsaSportsChannel(channel)
            FootballLeagueFilter.CHAMPIONS -> isChampionsLeagueChannel(channel)
            FootballLeagueFilter.PREMIER -> channel.countryCode == "uk" ||
                channelHasAnyToken(channel, PREMIER_TOKENS)
            FootballLeagueFilter.BUNDESLIGA -> channel.countryCode == "de" ||
                channelHasAnyToken(channel, BUNDESLIGA_TOKENS)
            FootballLeagueFilter.SERIE_A -> channel.countryCode == "it" ||
                channelHasAnyToken(channel, SERIE_A_TOKENS)
            FootballLeagueFilter.LIGUE_1 -> channel.countryCode == "fr" ||
                channelHasAnyToken(channel, LIGUE_1_TOKENS)
            FootballLeagueFilter.LIGA_MX -> channel.countryCode == "mx" ||
                channelHasAnyToken(channel, LIGA_MX_TOKENS)
        }
    }

    fun computeChannelRails(channels: List<TvChannel>): PrecomputedChannelRails {
        val spanish = ArrayList<TvChannel>()
        val champions = ArrayList<TvChannel>()
        val guatemala = ArrayList<TvChannel>()
        val usa = ArrayList<TvChannel>()
        val espn = ArrayList<TvChannel>()
        val footballLeagues = ArrayList<TvChannel>()
        val horrorSeries = ArrayList<TvChannel>()
        val ligaGt = ArrayList<TvChannel>()
        val byCat = HashMap<ChannelCategory, MutableList<TvChannel>>(ChannelCategory.entries.size)

        for (ch in channels) {
            byCat.getOrPut(ch.category) { ArrayList() }.add(ch)

            val isSp = isSpanishLeagueChannel(ch)
            val isCh = isChampionsLeagueChannel(ch)
            val isGt = isGuatemalaChannel(ch)
            val isGtLeague = isGt || isGuatemalaLeagueChannel(ch)
            val isUs = !isGt && isUsaChannel(ch)

            if (isSp) spanish.add(ch)
            if (isCh) champions.add(ch)
            if (isGt) guatemala.add(ch)
            if (isGtLeague) ligaGt.add(ch)
            if (isUs) usa.add(ch)
            if (isEspnChannel(ch)) espn.add(ch)
            if (ch.category == ChannelCategory.SPORTS || isSp || isGtLeague) {
                footballLeagues.add(ch)
            }
            if (ch.category == ChannelCategory.HORROR ||
                ch.category == ChannelCategory.SERIES ||
                ch.category == ChannelCategory.MOVIES
            ) {
                horrorSeries.add(ch)
            }
        }

        spanish.sortWith(
            compareByDescending<TvChannel> { it.countryCode == "es" }
                .thenByDescending { it.category == ChannelCategory.SPORTS }
        )
        champions.sortWith(
            compareByDescending<TvChannel> { hasNameOrProgramToken(it, "champions", "uefa", "golazo") }
                .thenByDescending { it.countryCode in EUROPEAN_FOOTBALL_CODES }
        )
        guatemala.sortWith(
            compareByDescending<TvChannel> { hasNameOrProgramToken(it, "guatevisión", "guatevision", "noti7") }
                .thenByDescending { it.category == ChannelCategory.NEWS }
                .thenByDescending { isGtSportsOrPriority(it) }
                .thenByDescending { it.countryCode == "gt" }
        )
        usa.sortWith(
            compareByDescending<TvChannel> {
                hasNameOrProgramToken(it, "fox sports", "fox deportes", "fox weather", "espn", "fs1", "fs2")
            }
                .thenByDescending { isUsaSportsChannel(it) }
                .thenByDescending { it.streamUrl.startsWith("https://", ignoreCase = true) }
                .thenByDescending { it.category == ChannelCategory.HORROR || it.category == ChannelCategory.MOVIES }
        )
        espn.sortWith(
            compareByDescending<TvChannel> { it.streamUrl.startsWith("https://", ignoreCase = true) }
                .thenByDescending { ch ->
                    hasTokenIn(ch.name, "deportes", "español", "espanol", "latam") ||
                        hasTokenIn(ch.language, "deportes", "español", "espanol", "latam")
                }
                .thenByDescending { ch ->
                    hasTokenIn(ch.name, "ocho", "espn 2", "espn2", "espn+")
                }
        )
        footballLeagues.sortWith(
            compareByDescending<TvChannel> { isGuatemalaLeagueChannel(it) }
                .thenByDescending { isSpanishLeagueChannel(it) }
                .thenByDescending { isUsaSportsChannel(it) }
        )
        ligaGt.sortWith(
            compareByDescending<TvChannel> { it.countryCode == "gt" }
                .thenByDescending { it.category == ChannelCategory.SPORTS }
        )
        horrorSeries.sortWith(
            compareByDescending<TvChannel> { it.category == ChannelCategory.HORROR }
                .thenByDescending { it.category == ChannelCategory.SERIES }
                .thenByDescending { it.language.contains("español", ignoreCase = true) }
        )
        byCat[ChannelCategory.NEWS]?.sortWith(
            compareByDescending<TvChannel> { it.countryCode == "gt" }
                .thenByDescending { hasNameOrProgramToken(it, "guatevisión", "guatevision", "noti7") }
                .thenByDescending { it.language.contains("español", ignoreCase = true) }
        )

        byCat[ChannelCategory.GUATEMALA_IPTV] = guatemala
        byCat[ChannelCategory.LIGA_GUATEMALA] = ligaGt
        byCat[ChannelCategory.USA_IPTV] = usa
        byCat[ChannelCategory.ESPN_PRO] = espn
        byCat[ChannelCategory.SPANISH_LEAGUE] = spanish
        byCat[ChannelCategory.CHAMPIONS_LEAGUE] = champions
        byCat[ChannelCategory.SPORTS] = footballLeagues

        return PrecomputedChannelRails(
            sourceChannels = channels,
            spanishLeagueChannels = spanish,
            championsLeagueChannels = champions,
            guatemalaChannels = guatemala,
            usaChannels = usa,
            espnProChannels = espn,
            footballLeaguesChannels = footballLeagues,
            horrorAndSeriesLiveChannels = horrorSeries,
            byCategory = byCat
        )
    }
}
