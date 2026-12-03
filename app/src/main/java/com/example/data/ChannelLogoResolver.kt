package com.example.data

import com.example.model.ChannelCategory
import com.example.model.TvChannel

data class ChannelBrandBadgeSpec(
    val monogram: String,
    val sublabel: String,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val lightPlateBackground: Boolean = true
)

object ChannelLogoResolver {

    private val exactLogoUrlsById: Map<String, String> = mapOf(
        "ch_dw_es" to "https://i.imgur.com/8MRNFb9.png",
        "ch_france24_es" to "https://xstreamcp-assets-msp.streamready.in/assets/LIVETV/LIVECHANNEL/LIVETV_LIVETVCHANNEL_FRANCE_24/images/LOGO_HD/image.png",
        "ch_rtve_24h" to "https://i.ibb.co/21sXZ3GT/24h.png",
        "ch_rtvc_col" to "https://i.imgur.com/Y9x16vl.png",
        "ch_euronews_es" to "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c5/Canal_26_logo_%282022%29.svg/500px-Canal_26_logo_%282022%29.svg.png",
        "ch_nasa_cosmos" to "https://i.imgur.com/9rB4VZy.png",
        "ch_redbull" to "https://i.ibb.co/0jxLdjnY/TDP.png",
        "ch_es_la1" to "https://i.ibb.co/MxJNPHsn/La-1.png",
        "ch_es_la2" to "https://i.ibb.co/rfsr9PSh/La-2.png",
        "ch_es_star" to "https://graph.facebook.com/STARTVEInternacional/picture?width=200&height=200",
        "ch_mx_adn40" to "https://i.imgur.com/Og17U9N.png",
        "ch_mx_8ntv" to "https://i.imgur.com/7ecgGIG.png",
        "ch_mx_amx" to "https://i.imgur.com/snIU1UA.jpg",
        "ch_ar_alterna" to "https://i.imgur.com/KCrSbgv.png",
        "ch_gt_bein_deportes" to "https://i.imgur.com/V562tpO.png",
        "ch_gt_fifa_es" to "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/FIFA%2B_(2025).svg/960px-FIFA%2B_(2025).svg.png",
        "ch_gt_claro_sports" to "https://i.imgur.com/n0kd17r.png",
        "ch_es_realmadrid" to "https://i.imgur.com/5pMo7dL.png",
        "ch_es_esport3" to "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9a/Esport3.svg/960px-Esport3.svg.png",
        "ch_es_betis_tv" to "https://graph.facebook.com/RealBetisBalompie/picture?width=200&height=200",
        "ch_es_laliga_copa_la1" to "https://i.ibb.co/MxJNPHsn/La-1.png",
        "ch_us_00s_movies" to "https://images.pluto.tv/channels/62ba60f059624e000781c436/colorLogoPNG.png",
        "ch_fr_3abn" to "https://i.imgur.com/B5gsM7m.png",
        "ch_uk_f24_en" to "https://xstreamcp-assets-msp.streamready.in/assets/LIVETV/LIVECHANNEL/LIVETV_LIVETVCHANNEL_FRANCE_24/images/LOGO_HD/image.png",
        "ch_de_dw_en" to "https://i.imgur.com/8MRNFb9.png",
        "ch_de_adventure_earth" to "https://d3b6luslimvglo.cloudfront.net/images/79/rlaxximages/channels-rescaled/icon-white/adventureearth_white.png",
        "ch_us_70s_cinema" to "https://i.imgur.com/mgXeEE4.png",
        "ch_us_80s_rewind" to "https://i.imgur.com/nkEeYfI.png",
        "ch_us_90s_throwback" to "https://i.imgur.com/KoGko6M.png",
        "ch_us_acc_sports" to "https://i.imgur.com/V6Kaqha.png",
        "ch_es_7tv_reg" to "https://i.imgur.com/rnzMR9R.png",
        "ch_es_7tv_sevilla" to "https://i.imgur.com/rnzMR9R.png",
        "ch_us_kids_tv" to "https://i.imgur.com/z3npqO1.png",
        "ch_us_music_hits" to "https://i.imgur.com/iBcqT8L.png",
        "ch_uk_dazn_combat" to "https://i.postimg.cc/VsW3Jsrz/logo-DAZN-Combat.png",
        "ch_mx_bein_xtra_es" to "https://i.imgur.com/V562tpO.png",
        "ch_us_bein_xtra_en" to "https://i.ibb.co/HT49GPmB/XTRA-2.png",
        "ch_mx_fifa_latam" to "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/FIFA%2B_(2025).svg/960px-FIFA%2B_(2025).svg.png",
        "ch_es_fifa_spain" to "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/FIFA%2B_(2025).svg/960px-FIFA%2B_(2025).svg.png",
        "ch_uk_fifa_en" to "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/FIFA%2B_(2025).svg/960px-FIFA%2B_(2025).svg.png",
        "ch_fr_fifa_fr" to "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/FIFA%2B_(2025).svg/960px-FIFA%2B_(2025).svg.png",
        "ch_de_fifa_de" to "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/FIFA%2B_(2025).svg/960px-FIFA%2B_(2025).svg.png",
        "ch_it_fifa_it" to "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/FIFA%2B_(2025).svg/960px-FIFA%2B_(2025).svg.png",
        "ch_br_fifa_br" to "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/FIFA%2B_(2025).svg/960px-FIFA%2B_(2025).svg.png",
        "ch_fr_africa24_sport" to "https://i0.wp.com/africa24tv.com/wp-content/uploads/2023/12/LOGO-AFRICASPORT-4-HD-sans-fond.png?fit=512%2C107&ssl=1",
        "ch_us_golazo_network" to "https://images.pluto.tv/channels/63a0e33a45264d000850ed7e/colorLogoPNG_1731835813404.png",
        "ch_de_redbull_tv" to "https://images.pluto.tv/channels/5e7cb84a172a0f0007da69e4/colorLogoPNG.png",
        "ch_de_dazn_darts" to "https://images.pluto.tv/channels/64b67f0424ade50008a3be17/colorLogoPNG.png",
        "ch_uk_fifa_women" to "https://i.imgur.com/xy9ZxVO.png",
        "ch_ca_cbc_sports" to "https://i.imgur.com/3mEdjuq.png",
        "ch_us_fifa_usa" to "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/FIFA%2B_(2025).svg/960px-FIFA%2B_(2025).svg.png",
        "ch_asia_arirang" to "https://i.imgur.com/Asu5pE9.png",
        "ch_asia_cna" to "https://upload.wikimedia.org/wikipedia/commons/thumb/8/83/CNA_new_logo.svg/500px-CNA_new_logo.svg.png"
    )

    private val keywordLogoRules: List<Pair<Regex, String>> = listOf(
        Regex("teledeporte|\\btdp\\b") to "https://i.ibb.co/0jxLdjnY/TDP.png",
        Regex("real\\s*madrid") to "https://i.imgur.com/5pMo7dL.png",
        Regex("esport\\s*3") to "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9a/Esport3.svg/960px-Esport3.svg.png",
        Regex("\\bla\\s*1\\b") to "https://i.ibb.co/MxJNPHsn/La-1.png",
        Regex("\\bla\\s*2\\b") to "https://i.ibb.co/rfsr9PSh/La-2.png",
        Regex("24\\s*horas|rtve\\s*24h") to "https://i.ibb.co/21sXZ3GT/24h.png",
        Regex("bein.*espanol|bein.*español|deportes centroam") to "https://i.imgur.com/V562tpO.png",
        Regex("bein\\s*sports\\s*xtra") to "https://i.ibb.co/HT49GPmB/XTRA-2.png",
        Regex("fifa\\+.*femenino|fifa\\+.*women") to "https://i.imgur.com/xy9ZxVO.png",
        Regex("fifa\\+") to "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/FIFA%2B_(2025).svg/960px-FIFA%2B_(2025).svg.png",
        Regex("claro\\s*sports") to "https://i.imgur.com/n0kd17r.png",
        Regex("dazn\\s*combat") to "https://i.postimg.cc/VsW3Jsrz/logo-DAZN-Combat.png",
        Regex("dazn\\s*darts") to "https://images.pluto.tv/channels/64b67f0424ade50008a3be17/colorLogoPNG.png",
        Regex("red\\s*bull") to "https://images.pluto.tv/channels/5e7cb84a172a0f0007da69e4/colorLogoPNG.png",
        Regex("golazo") to "https://images.pluto.tv/channels/63a0e33a45264d000850ed7e/colorLogoPNG_1731835813404.png",
        Regex("france\\s*24") to "https://xstreamcp-assets-msp.streamready.in/assets/LIVETV/LIVECHANNEL/LIVETV_LIVETVCHANNEL_FRANCE_24/images/LOGO_HD/image.png",
        Regex("\\bdw\\b") to "https://i.imgur.com/8MRNFb9.png",
        Regex("nasa|espacio\\s*&\\s*ciencia") to "https://i.imgur.com/9rB4VZy.png",
        Regex("señal\\s*colombia|senal\\s*colombia") to "https://i.imgur.com/Y9x16vl.png",
        Regex("canal\\s*26") to "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c5/Canal_26_logo_%282022%29.svg/500px-Canal_26_logo_%282022%29.svg.png",
        Regex("adn\\s*40") to "https://i.imgur.com/Og17U9N.png",
        Regex("8ntv") to "https://i.imgur.com/7ecgGIG.png",
        Regex("amx\\s*noticias") to "https://i.imgur.com/snIU1UA.jpg",
        Regex("cbc\\s*sport") to "https://i.imgur.com/3mEdjuq.png",
        Regex("arirang") to "https://i.imgur.com/Asu5pE9.png",
        Regex("\\bcna\\b") to "https://upload.wikimedia.org/wikipedia/commons/thumb/8/83/CNA_new_logo.svg/500px-CNA_new_logo.svg.png",
        Regex("7tv") to "https://i.imgur.com/rnzMR9R.png"
    )

    fun resolveLogoUrl(channel: TvChannel): String? {
        val existing = channel.logoUrl?.trim()?.takeIf { it.startsWith("http") }
        if (existing != null) return existing
        exactLogoUrlsById[channel.id]?.let { return it }
        val lower = channel.name.lowercase()
        return keywordLogoRules.firstOrNull { (pattern, _) -> pattern.containsMatchIn(lower) }?.second
    }

    fun enrichChannel(channel: TvChannel): TvChannel {
        val resolvedUrl = resolveLogoUrl(channel)
        return if (resolvedUrl != channel.logoUrl) {
            channel.copy(logoUrl = resolvedUrl)
        } else {
            channel
        }
    }

    fun resolveBrandBadgeSpec(channel: TvChannel): ChannelBrandBadgeSpec {
        val nameLower = channel.name.lowercase()
        val idLower = channel.id.lowercase()
        return when {
            "real madrid" in nameLower || idLower == "ch_es_realmadrid" -> ChannelBrandBadgeSpec(
                monogram = "RM TV",
                sublabel = "LALIGA",
                primaryColorHex = 0xFF00529F,
                secondaryColorHex = 0xFFFEBE10
            )
            "teledeporte" in nameLower || idLower == "ch_redbull" -> ChannelBrandBadgeSpec(
                monogram = "tdp",
                sublabel = "RTVE",
                primaryColorHex = 0xFF1D4ED8,
                secondaryColorHex = 0xFF06B6D4
            )
            "la 1" in nameLower || "copa del rey" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "La 1",
                sublabel = "RTVE",
                primaryColorHex = 0xFF0284C7,
                secondaryColorHex = 0xFF38BDF8
            )
            "la 2" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "La 2",
                sublabel = "RTVE",
                primaryColorHex = 0xFF0EA5E9,
                secondaryColorHex = 0xFF14B8A6
            )
            "24 horas" in nameLower || "24h" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "24h",
                sublabel = "RTVE",
                primaryColorHex = 0xFFDC2626,
                secondaryColorHex = 0xFFF97316
            )
            "star tve" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "STAR",
                sublabel = "TVE HD",
                primaryColorHex = 0xFFEC4899,
                secondaryColorHex = 0xFF8B5CF6
            )
            "betis" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "BETIS",
                sublabel = "TV OFICIAL",
                primaryColorHex = 0xFF0D9448,
                secondaryColorHex = 0xFF10B981
            )
            "esport3" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "E3",
                sublabel = "3CAT",
                primaryColorHex = 0xFF0F766E,
                secondaryColorHex = 0xFF2DD4BF
            )
            "gol play" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "GOL",
                sublabel = "PLAY",
                primaryColorHex = 0xFF1E3A8A,
                secondaryColorHex = 0xFFF59E0B
            )
            "bein" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "beIN",
                sublabel = "XTRA",
                primaryColorHex = 0xFF5C2D91,
                secondaryColorHex = 0xFFA855F7
            )
            "fifa+" in nameLower || "fifa" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "FIFA+",
                sublabel = "FÚTBOL",
                primaryColorHex = 0xFF102A63,
                secondaryColorHex = 0xFF00D4FF
            )
            "dazn" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "DAZN",
                sublabel = "FAST",
                primaryColorHex = 0xFF0F172A,
                secondaryColorHex = 0xFFFACC15,
                lightPlateBackground = false
            )
            "claro sports" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "CLARO",
                sublabel = "SPORTS",
                primaryColorHex = 0xFFDA291C,
                secondaryColorHex = 0xFFFB7185
            )
            "golazo" in nameLower || "cbs" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "CBS",
                sublabel = "GOLAZO",
                primaryColorHex = 0xFF0B2545,
                secondaryColorHex = 0xFF38BDF8
            )
            "red bull" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "RB",
                sublabel = "TV",
                primaryColorHex = 0xFFCC1236,
                secondaryColorHex = 0xFFFACC15
            )
            "dw " in nameLower || nameLower.startsWith("dw") -> ChannelBrandBadgeSpec(
                monogram = "DW",
                sublabel = "NEWS",
                primaryColorHex = 0xFF0077C8,
                secondaryColorHex = 0xFF38BDF8
            )
            "france 24" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "F24",
                sublabel = "DIRECTO",
                primaryColorHex = 0xFF00A7E1,
                secondaryColorHex = 0xFF0284C7
            )
            "nasa" in nameLower || "espacio" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "NASA",
                sublabel = "LIVE TV",
                primaryColorHex = 0xFF0B3D91,
                secondaryColorHex = 0xFFFC3D21
            )
            "adn 40" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "adn40",
                sublabel = "MÉXICO",
                primaryColorHex = 0xFF0EA5E9,
                secondaryColorHex = 0xFF1E3A8A
            )
            "canal 26" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "26",
                sublabel = "CANAL",
                primaryColorHex = 0xFF1D4ED8,
                secondaryColorHex = 0xFFEF4444
            )
            "señal colombia" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "SC",
                sublabel = "RTVC",
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFF2563EB
            )
            "arirang" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "AR",
                sublabel = "ARIRANG",
                primaryColorHex = 0xFF0284C7,
                secondaryColorHex = 0xFFEC4899
            )
            "cna" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "CNA",
                sublabel = "ASIA",
                primaryColorHex = 0xFFB91C1C,
                secondaryColorHex = 0xFFEF4444
            )
            "vexora" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "VX",
                sublabel = when (channel.category) {
                    ChannelCategory.MOVIES -> "CINE"
                    ChannelCategory.MUSIC -> "MUSIC"
                    else -> "LIVE"
                },
                primaryColorHex = 0xFF00D4FF,
                secondaryColorHex = 0xFF8B5CF6,
                lightPlateBackground = false
            )
            else -> {
                val words = channel.name
                    .replace(Regex("\\([^)]*\\)"), " ")
                    .trim()
                    .split(Regex("[\\s•:/\\-]+"))
                    .filter { it.isNotBlank() && it.any(Char::isLetterOrDigit) }
                val monogram = when {
                    words.size >= 2 -> "${words[0].take(2)}${words[1].take(1)}".uppercase()
                    words.size == 1 -> words[0].take(4).uppercase()
                    else -> channel.number.take(3)
                }
                val (c1, c2) = when (channel.category) {
                    ChannelCategory.SPORTS, ChannelCategory.SPANISH_LEAGUE -> 0xFF059669 to 0xFF10B981
                    ChannelCategory.NEWS -> 0xFFDC2626 to 0xFFF97316
                    ChannelCategory.MOVIES -> 0xFF7C3AED to 0xFFC084FC
                    ChannelCategory.DOCUMENTARY -> 0xFF0284C7 to 0xFF22D3EE
                    ChannelCategory.MUSIC -> 0xFFDB2777 to 0xFFF43F5E
                    ChannelCategory.ENTERTAINMENT, ChannelCategory.ALL -> 0xFF2563EB to 0xFF00D4FF
                }
                ChannelBrandBadgeSpec(
                    monogram = monogram,
                    sublabel = channel.category.labelEs.take(6).uppercase(),
                    primaryColorHex = c1,
                    secondaryColorHex = c2
                )
            }
        }
    }
}
