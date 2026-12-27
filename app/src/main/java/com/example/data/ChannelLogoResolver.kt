package com.example.data

import com.example.model.ChannelCategory
import com.example.model.TvChannel
import java.util.concurrent.ConcurrentHashMap

data class ChannelBrandBadgeSpec(
    val monogram: String,
    val sublabel: String,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val lightPlateBackground: Boolean = true
)

object ChannelLogoResolver {

    private const val NO_LOGO_SENTINEL = ""
    private val keywordLookupCache = ConcurrentHashMap<String, String>()
    private val displayNameCache = ConcurrentHashMap<String, String>()
    private val parenCleanupRegex = Regex("\\([^)]*\\)")
    private val badgeWordSplitRegex = Regex("[\\s•:/\\-]+")
    private val streamTagNoiseRegex = Regex("\\[(?:geo[-\\s]?blocked|hd|fhd|uhd|4k|sd|not\\s*24/7)\\]|\\((?:1080p|720p|480p|360p|hd|fhd|4k|geo[-\\s]?blocked|not\\s*24/7)\\)", RegexOption.IGNORE_CASE)
    private val multiSpaceRegex = Regex("\\s{2,}")

    fun cleanDisplayName(rawName: String): String {
        displayNameCache[rawName]?.let { return it }
        if (displayNameCache.size > 4_000) displayNameCache.clear()
        val stripped = rawName
            .replace(streamTagNoiseRegex, " ")
            .replace(multiSpaceRegex, " ")
            .trim()
        val result = stripped.ifBlank { rawName.trim() }
        displayNameCache[rawName] = result
        return result
    }

    fun shouldUseDarkLogoPlate(channel: TvChannel, resolvedLogoUrl: String?, spec: ChannelBrandBadgeSpec): Boolean {
        if (!spec.lightPlateBackground) return true
        val urlLower = resolvedLogoUrl.orEmpty().lowercase()
        return "white" in urlLower ||
            "on-dark" in urlLower ||
            "floracing" in urlLower ||
            "adventureearth" in urlLower ||
            "pluto.tv" in urlLower ||
            "dazn" in urlLower ||
            channel.category == ChannelCategory.HORROR ||
            channel.category == ChannelCategory.SERIES
    }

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
        "ch_gt_world_tv" to "https://i.ibb.co/G4cTmRgz/World-Tv-Guatemala.png",
        "ch_gt_sol_tv" to "https://i.ibb.co/YXYv8sf/logo-soltv2.png",
        "ch_gt_tv_maya" to "https://i.imgur.com/BGFa4OO.png",
        "ch_gt_mas_tv" to "https://i.imgur.com/3XuwlkQ.jpg",
        "ch_gt_canal13_esquipulas" to "https://i.imgur.com/INKZvlN.png",
        "ch_gt_telecosta" to "https://www.telecostaescuintla.com/gallery_gen/f57408fa00aca6d969248be4b56b48e6.png",
        "ch_gt_guatevision" to "https://i.imgur.com/mbmHPnO.png",
        "ch_gt_canal7_noti7" to "https://upload.wikimedia.org/wikipedia/commons/0/05/Canal_7_Guatemala_2022.png",
        "ch_gt_tn23" to "https://i.imgur.com/S0JrfIl.png",
        "ch_gt_vision_tv" to "https://i.imgur.com/S0JrfIl.png",
        "ch_gt_multivision_c3" to "https://i.imgur.com/6bdj2BV.jpg",
        "ch_gt_sas_tv" to "https://i.imgur.com/VShjB3o.png",
        "ch_gt_maxivision" to "https://i.imgur.com/UC8WrEN.jpg",
        "ch_gt_tv_azteca_guate" to "https://upload.wikimedia.org/wikipedia/commons/e/eb/Azteca_Internacional_logo_2023.png",
        "ch_gt_sil_tv" to "https://i.imgur.com/tWZXRVu.png",
        "ch_gt_canal13_chiquimula" to "https://i.imgur.com/INKZvlN.png",
        "ch_gt_canal100_chinique" to "https://i.imgur.com/ygNKJXx.png",
        "ch_gt_radio_coatan" to "https://i.imgur.com/569xc5o.png",
        "ch_gt_amigos_tv" to "https://i.ibb.co/tLhcNTD/amigos-tv-chiquimula.png",
        "ch_es_realmadrid" to "https://i.imgur.com/5pMo7dL.png",
        "ch_es_esport3" to "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9a/Esport3.svg/960px-Esport3.svg.png",
        "ch_es_betis_tv" to "https://graph.facebook.com/RealBetisBalompie/picture?width=200&height=200",
        "ch_es_laliga_copa_la1" to "https://i.ibb.co/MxJNPHsn/La-1.png",
        "ch_es_tv3_futbol" to "https://pbs.twimg.com/profile_images/1269286508625891328/rVes9BS__200x200.png",
        "ch_es_etb1_deportes" to "https://upload.wikimedia.org/wikipedia/commons/thumb/f/f4/ETB1_2022_logo.svg/500px-ETB1_2022_logo.svg.png",
        "ch_es_canal_sur_futbol" to "https://graph.facebook.com/canalsurradioytv/picture?width=200&height=200",
        "ch_es_tvg_eventos" to "https://graph.facebook.com/CRTVG/picture?width=200&height=200",
        "ch_es_redbull_es" to "https://images.pluto.tv/channels/5e7cb84a172a0f0007da69e4/colorLogoPNG.png",
        "ch_eu_morethansports" to "https://graph.facebook.com/mtssportstv/picture?width=200&height=200",
        "ch_us_stadium_sports" to "https://pbs.twimg.com/profile_images/1912970794524610560/M1vEMVlm_200x200.jpg",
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
        "ch_us_espn_ocho" to "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2f/ESPN_wordmark.svg/512px-ESPN_wordmark.svg.png",
        "ch_us_fox_weather" to "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e4/Fox_Weather_logo.svg/512px-Fox_Weather_logo.svg.png",
        "ch_de_redbull_tv" to "https://images.pluto.tv/channels/5e7cb84a172a0f0007da69e4/colorLogoPNG.png",
        "ch_de_dazn_darts" to "https://images.pluto.tv/channels/64b67f0424ade50008a3be17/colorLogoPNG.png",
        "ch_uk_fifa_women" to "https://i.imgur.com/xy9ZxVO.png",
        "ch_ca_cbc_sports" to "https://i.imgur.com/3mEdjuq.png",
        "ch_us_fifa_usa" to "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/FIFA%2B_(2025).svg/960px-FIFA%2B_(2025).svg.png",
        "ch_asia_arirang" to "https://i.imgur.com/Asu5pE9.png",
        "ch_asia_cna" to "https://upload.wikimedia.org/wikipedia/commons/thumb/8/83/CNA_new_logo.svg/500px-CNA_new_logo.svg.png",
        // Nuevos canales de alta señal (aciptv, Sports, Brasil & Portugués)
        "ch_aciptv_fox_sports" to "https://i.imgur.com/FhMQrJk.png",
        "ch_sp_fox_deportes" to "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3b/FOX_Deportes_logo.png/960px-FOX_Deportes_logo.png",
        "ch_sp_fox_sports_news" to "https://i.imgur.com/FhMQrJk.png",
        "ch_sp_tyc_sports" to "https://upload.wikimedia.org/wikipedia/commons/thumb/5/54/TyC_Sports_logo.svg/960px-TyC_Sports_logo.svg.png",
        "ch_sp_floracing" to "https://images.fubo.tv/channel-config-ui/station-logos/on-dark/floracing-white.png",
        "ch_sp_swerve_combat" to "https://i.imgur.com/GT0Yi2T.png",
        "ch_aciptv_azteca_intl" to "https://upload.wikimedia.org/wikipedia/commons/e/eb/Azteca_Internacional_logo_2023.png",
        "ch_aciptv_estrella_news" to "https://i.imgur.com/HRrkhLq.png",
        "ch_br_pluto_esportes" to "https://images.pluto.tv/channels/5f32d2db0af67400077f29c4/colorLogoPNG.png",
        "ch_br_redbull_br" to "https://images.pluto.tv/channels/5e7cb84a172a0f0007da69e4/colorLogoPNG.png",
        "ch_br_veja_tv" to "https://i.imgur.com/n0pxHo4.png",
        "ch_br_record_news" to "https://images.pluto.tv/channels/6102e04e9ab1db0007a980a1/colorLogoPNG.png",
        "ch_br_conectv" to "https://i.imgur.com/XN6jjMR.png",
        // Horror / Terror & Suspenso IPTV
        "ch_hor_cine_terror" to "https://images.pluto.tv/channels/5f12111c9e6c2c00078ef3bb/colorLogoPNG.png",
        "ch_hor_pluto_gore" to "https://images.pluto.tv/channels/66b0dfa1d512590008bfa7fd/colorLogoPNG.png",
        "ch_hor_pluto_zombies" to "https://images.pluto.tv/channels/65786888b228b7000843ad9a/colorLogoPNG.png",
        "ch_hor_pluto_suspenso" to "https://images.pluto.tv/channels/5ddc4e8bcbb9010009b4e84f/colorLogoPNG.png",
        "ch_hor_pluto_psycho" to "https://images.pluto.tv/channels/65ce480a78df2200131c597b/colorLogoPNG.png",
        "ch_hor_ultratumba" to "https://images.pluto.tv/channels/5f4d3696d938c900072679fd/colorLogoPNG.png",
        "ch_hor_cine_crimen" to "https://images.pluto.tv/channels/624af40c004f8000079b784d/colorLogoPNG.png",
        "ch_hor_xtrema_terror" to "https://i.imgur.com/FcaTUym.png",
        "ch_hor_invasion_alien" to "https://images.pluto.tv/channels/654a35ce346f420008d5c36e/colorLogoPNG.png",
        "ch_hor_amc_thrillers" to "https://i.imgur.com/EVD0aIt.png",
        "ch_hor_screamin" to "https://i.imgur.com/tGmKbil.png",
        "ch_hor_frightflix" to "https://i.imgur.com/rgNQYAl.png",
        "ch_hor_pluto_horror_en" to "https://images.pluto.tv/channels/569546031a619b8f07ce6e25/colorLogoPNG.png",
        "ch_hor_haunttv" to "https://images.pluto.tv/channels/63934c218ef524000757b122/colorLogoPNG.png",
        // Series IPTV 24/7
        "ch_ser_pluto_series" to "https://images.pluto.tv/channels/5dcde1317578340009b751d0/colorLogoPNG.png",
        "ch_ser_pluto_accion" to "https://images.pluto.tv/channels/6479ff1c17f5e10008ad2797/colorLogoPNG.png",
        "ch_ser_pluto_crimen" to "https://images.pluto.tv/channels/655f62ff954b020008c91ec6/colorLogoPNG.png",
        "ch_ser_pluto_scifi" to "https://images.pluto.tv/channels/65662f8a2c46f300088a84cc/colorLogoPNG.png",
        "ch_ser_misterios_es" to "https://i.imgur.com/8mnvubb.png",
        "ch_ser_pluto_drama" to "https://images.pluto.tv/channels/655f636d954b020008c93299/colorLogoPNG_1765466171343.png",
        "ch_ser_pluto_retro" to "https://images.pluto.tv/channels/5de802659167b10009e7deba/colorLogoPNG.png",
        "ch_ser_bbc_drama_es" to "https://i.imgur.com/HctHhLL.png",
        "ch_ser_kdrama_es" to "https://images.pluto.tv/channels/6185a9a88b2ce30007de5128/colorLogoPNG_1765467371603.png",
        "ch_ser_andromeda_es" to "https://i.imgur.com/6ot2lmd.png",
        "ch_ser_midsomer_es" to "https://images.pluto.tv/channels/5f1aca8310a30e00074fab92/colorLogoPNG.png",
        "ch_ser_comisario_es" to "https://images.pluto.tv/channels/60c343007bcabe0007242aa6/colorLogoPNG.png",
        "ch_ser_el_chavo_tv" to "https://gia.tv/streams/pptv/211465.png",
        "ch_ser_pluto_comedia_series" to "https://images.pluto.tv/channels/655f626d57fe4a00085c7c3e/colorLogoPNG.png",
        "ch_ser_south_park_es" to "https://images.pluto.tv/channels/609ae66b359b270007869ff1/colorLogoPNG_1733160636316.png",
        "ch_ser_comedy_central_es" to "https://i.imgur.com/6xTD3G8.png",
        "ch_ser_pluto_humor" to "https://images.pluto.tv/channels/5e8397936791b30007ebb5a7/colorLogoPNG.png",
        "ch_ser_13_humor" to "https://i.imgur.com/KvMuTzN.png",
        "ch_ser_bob_esponja_es" to "https://images.pluto.tv/channels/6254598f5083f800076d8563/colorLogoPNG_1781042617821.png",
        "ch_ser_avatar_es" to "https://images.pluto.tv/channels/6759ee82bd523200083b4f0f/colorLogoPNG.png",
        // Cine IPTV 24/7
        "ch_mov_runtime_es" to "https://i.imgur.com/OMQq19N.png",
        "ch_mov_pluto_estelar" to "https://images.pluto.tv/channels/5dcde437229eff00091b6c30/colorLogoPNG_1769014514491.png",
        "ch_mov_pluto_accion" to "https://images.pluto.tv/channels/5dcb62e63d4d8f0009f36881/colorLogoPNG_1760378798093.png",
        "ch_mov_sensacine_es" to "https://images.pluto.tv/channels/676e7b4a4bd636000819c6a7/colorLogoPNG_1748957675934.png",
        "ch_mov_nuestro_cine" to "https://images.pluto.tv/channels/5defde6d6c07b50009cf0757/colorLogoPNG.png",
        "ch_mov_paramount_es" to "https://images.pluto.tv/channels/68d566603d3a9580eb461251/colorLogoPNG.png",
        "ch_mov_pluto_scifi_latam" to "https://images.pluto.tv/channels/66166cb1307fa30008f275e7/colorLogoPNG.png",
        "ch_mov_pluto_scifi_us" to "https://images.pluto.tv/channels/66166cb1307fa30008f275e7/colorLogoPNG.png",
        "ch_mov_estrellas_accion" to "https://i.imgur.com/GVOYX4L.png",
        "ch_mov_xtrema_accion" to "https://i.imgur.com/z5NwizH.png",
        "ch_mov_cine_scifi_pluto" to "https://images.pluto.tv/channels/60c34592c911890007f29a73/colorLogoPNG.png",
        "ch_mov_adrenalina_pura" to "https://i.imgur.com/Pvid2iH.png",
        "ch_mov_cine_adrenalina" to "https://i.imgur.com/njCKaMv.png"
    )

    private val keywordLogoRules: List<Pair<Regex, String>> = listOf(
        Regex("teledeporte|\\btdp\\b") to "https://i.ibb.co/0jxLdjnY/TDP.png",
        Regex("real\\s*madrid") to "https://i.imgur.com/5pMo7dL.png",
        Regex("top\\s*bar[cç]a|fc\\s*barcelona") to "https://upload.wikimedia.org/wikipedia/en/thumb/4/47/FC_Barcelona_%28crest%29.svg/512px-FC_Barcelona_%28crest%29.svg.png",
        Regex("esport\\s*3") to "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9a/Esport3.svg/960px-Esport3.svg.png",
        Regex("\\btv3\\b") to "https://pbs.twimg.com/profile_images/1269286508625891328/rVes9BS__200x200.png",
        Regex("\\betb\\s*1\\b") to "https://upload.wikimedia.org/wikipedia/commons/thumb/f/f4/ETB1_2022_logo.svg/500px-ETB1_2022_logo.svg.png",
        Regex("canal\\s*sur") to "https://graph.facebook.com/canalsurradioytv/picture?width=200&height=200",
        Regex("\\btvg\\b") to "https://graph.facebook.com/CRTVG/picture?width=200&height=200",
        Regex("more\\s*than\\s*sports|morethansports") to "https://graph.facebook.com/mtssportstv/picture?width=200&height=200",
        Regex("\\bstadium\\b") to "https://pbs.twimg.com/profile_images/1912970794524610560/M1vEMVlm_200x200.jpg",
        Regex("\\bla\\s*1\\b") to "https://i.ibb.co/MxJNPHsn/La-1.png",
        Regex("\\bla\\s*2\\b") to "https://i.ibb.co/rfsr9PSh/La-2.png",
        Regex("24\\s*horas|rtve\\s*24h") to "https://i.ibb.co/21sXZ3GT/24h.png",
        Regex("bein.*espanol|bein.*español|deportes centroam") to "https://i.imgur.com/V562tpO.png",
        Regex("bein\\s*sports\\s*xtra") to "https://i.ibb.co/HT49GPmB/XTRA-2.png",
        Regex("fifa\\+.*femenino|fifa\\+.*women") to "https://i.imgur.com/xy9ZxVO.png",
        Regex("fifa\\+") to "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/FIFA%2B_(2025).svg/960px-FIFA%2B_(2025).svg.png",
        Regex("claro\\s*sports") to "https://i.imgur.com/n0kd17r.png",
        Regex("world\\s*tv\\s*guatemala") to "https://i.ibb.co/G4cTmRgz/World-Tv-Guatemala.png",
        Regex("sol\\s*tv") to "https://i.ibb.co/YXYv8sf/logo-soltv2.png",
        Regex("tv\\s*maya") to "https://i.imgur.com/BGFa4OO.png",
        Regex("mas\\s*tv\\s*guatemala") to "https://i.imgur.com/3XuwlkQ.jpg",
        Regex("canal\\s*13\\s*esquipulas") to "https://i.imgur.com/INKZvlN.png",
        Regex("telecosta") to "https://www.telecostaescuintla.com/gallery_gen/f57408fa00aca6d969248be4b56b48e6.png",
        Regex("guatevisi[oó]n") to "https://i.imgur.com/mbmHPnO.png",
        Regex("canal\\s*7|noti7") to "https://upload.wikimedia.org/wikipedia/commons/0/05/Canal_7_Guatemala_2022.png",
        Regex("visi[oó]n\\s*tv") to "https://i.imgur.com/S0JrfIl.png",
        Regex("multivisi[oó]n.*canal\\s*3|multivisi[oó]n") to "https://i.imgur.com/6bdj2BV.jpg",
        Regex("sas\\s*tv") to "https://i.imgur.com/VShjB3o.png",
        Regex("maxivisi[oó]n") to "https://i.imgur.com/UC8WrEN.jpg",
        Regex("\\bsil\\s*tv\\b") to "https://i.imgur.com/tWZXRVu.png",
        Regex("canal\\s*13\\s*chiquimula") to "https://i.imgur.com/INKZvlN.png",
        Regex("canal\\s*100|chinique") to "https://i.imgur.com/ygNKJXx.png",
        Regex("coat[aá]n") to "https://i.imgur.com/569xc5o.png",
        Regex("amigos\\s*tv") to "https://i.ibb.co/tLhcNTD/amigos-tv-chiquimula.png",
        Regex("dazn\\s*combat") to "https://i.postimg.cc/VsW3Jsrz/logo-DAZN-Combat.png",
        Regex("dazn\\s*darts") to "https://images.pluto.tv/channels/64b67f0424ade50008a3be17/colorLogoPNG.png",
        Regex("red\\s*bull") to "https://images.pluto.tv/channels/5e7cb84a172a0f0007da69e4/colorLogoPNG.png",
        Regex("golazo") to "https://images.pluto.tv/channels/63a0e33a45264d000850ed7e/colorLogoPNG_1731835813404.png",
        Regex("tyc\\s*sports") to "https://upload.wikimedia.org/wikipedia/commons/thumb/5/54/TyC_Sports_logo.svg/960px-TyC_Sports_logo.svg.png",
        Regex("floracing") to "https://images.fubo.tv/channel-config-ui/station-logos/on-dark/floracing-white.png",
        Regex("swerve\\s*combat") to "https://i.imgur.com/GT0Yi2T.png",
        Regex("azteca\\s*internacional") to "https://upload.wikimedia.org/wikipedia/commons/e/eb/Azteca_Internacional_logo_2023.png",
        Regex("estrella\\s*news") to "https://i.imgur.com/HRrkhLq.png",
        Regex("pluto.*esportes") to "https://images.pluto.tv/channels/5f32d2db0af67400077f29c4/colorLogoPNG.png",
        Regex("veja\\+?|veja\\s*tv") to "https://i.imgur.com/n0pxHo4.png",
        Regex("record\\s*news") to "https://images.pluto.tv/channels/6102e04e9ab1db0007a980a1/colorLogoPNG.png",
        Regex("conectv") to "https://i.imgur.com/XN6jjMR.png",
        Regex("espn.*deportes") to "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2f/ESPN_wordmark.svg/512px-ESPN_wordmark.svg.png",
        Regex("espn.*8|the\\s*ocho") to "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2f/ESPN_wordmark.svg/512px-ESPN_wordmark.svg.png",
        Regex("espn\\s*2") to "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2f/ESPN_wordmark.svg/512px-ESPN_wordmark.svg.png",
        Regex("espn\\s*3") to "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2f/ESPN_wordmark.svg/512px-ESPN_wordmark.svg.png",
        Regex("espn\\s*4|espnu|\\bespn\\b") to "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2f/ESPN_wordmark.svg/512px-ESPN_wordmark.svg.png",
        Regex("fox\\s*deportes") to "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3b/FOX_Deportes_logo.png/960px-FOX_Deportes_logo.png",
        Regex("fox\\s*sports|\\bfs[12]\\b") to "https://i.imgur.com/FhMQrJk.png",
        Regex("fox\\s*news") to "https://upload.wikimedia.org/wikipedia/commons/thumb/6/67/Fox_News_Channel_logo.svg/512px-Fox_News_Channel_logo.svg.png",
        Regex("fox\\s*weather") to "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e4/Fox_Weather_logo.svg/512px-Fox_Weather_logo.svg.png",
        Regex("livenow.*fox|fox\\s*soul|fox\\s*business|\\bfox\\b") to "https://i.imgur.com/FhMQrJk.png",
        Regex("france\\s*24") to "https://xstreamcp-assets-msp.streamready.in/assets/LIVETV/LIVECHANNEL/LIVETV_LIVETVCHANNEL_FRANCE_24/images/LOGO_HD/image.png",
        Regex("\\bdw\\b") to "https://i.imgur.com/8MRNFb9.png",
        Regex("nasa|espacio\\s*&\\s*ciencia|ciencia\\s*&\\s*espacio") to "https://i.imgur.com/9rB4VZy.png",
        Regex("señal\\s*colombia|senal\\s*colombia") to "https://i.imgur.com/Y9x16vl.png",
        Regex("canal\\s*26") to "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c5/Canal_26_logo_%282022%29.svg/500px-Canal_26_logo_%282022%29.svg.png",
        Regex("adn\\s*40") to "https://i.imgur.com/Og17U9N.png",
        Regex("8ntv") to "https://i.imgur.com/7ecgGIG.png",
        Regex("amx\\s*noticias") to "https://i.imgur.com/snIU1UA.jpg",
        Regex("cbc\\s*sport") to "https://i.imgur.com/3mEdjuq.png",
        Regex("arirang") to "https://i.imgur.com/Asu5pE9.png",
        Regex("\\bcna\\b") to "https://upload.wikimedia.org/wikipedia/commons/thumb/8/83/CNA_new_logo.svg/500px-CNA_new_logo.svg.png",
        Regex("7tv") to "https://i.imgur.com/rnzMR9R.png",
        Regex("cine\\s*terror") to "https://images.pluto.tv/channels/5f12111c9e6c2c00078ef3bb/colorLogoPNG.png",
        Regex("gore\\s*&\\s*slasher") to "https://images.pluto.tv/channels/66b0dfa1d512590008bfa7fd/colorLogoPNG.png",
        Regex("pluto\\s*tv\\s*zombies") to "https://images.pluto.tv/channels/65786888b228b7000843ad9a/colorLogoPNG.png",
        Regex("cine\\s*suspenso") to "https://images.pluto.tv/channels/5ddc4e8bcbb9010009b4e84f/colorLogoPNG.png",
        Regex("amc\\s*thrillers") to "https://i.imgur.com/EVD0aIt.png",
        Regex("screamin") to "https://i.imgur.com/tGmKbil.png",
        Regex("frightflix") to "https://i.imgur.com/rgNQYAl.png",
        Regex("xtrema\\s*terror") to "https://i.imgur.com/FcaTUym.png",
        Regex("runtime") to "https://i.imgur.com/OMQq19N.png",
        Regex("bbc\\s*drama") to "https://i.imgur.com/HctHhLL.png",
        Regex("misterios\\s*sin\\s*resolver") to "https://i.imgur.com/8mnvubb.png",
        Regex("pluto\\s*tv\\s*series") to "https://images.pluto.tv/channels/5dcde1317578340009b751d0/colorLogoPNG.png",
        Regex("chavo|chespirito") to "https://gia.tv/streams/pptv/211465.png",
        Regex("south\\s*park") to "https://images.pluto.tv/channels/609ae66b359b270007869ff1/colorLogoPNG_1733160636316.png",
        Regex("comedy\\s*central") to "https://i.imgur.com/6xTD3G8.png",
        Regex("13\\s*humor") to "https://i.imgur.com/KvMuTzN.png",
        Regex("bob\\s*esponja") to "https://images.pluto.tv/channels/6254598f5083f800076d8563/colorLogoPNG_1781042617821.png",
        Regex("avatar") to "https://images.pluto.tv/channels/6759ee82bd523200083b4f0f/colorLogoPNG.png",
        Regex("estrellas\\s*de\\s*acci[oó]n") to "https://i.imgur.com/GVOYX4L.png",
        Regex("xtrema\\s*acci[oó]n") to "https://i.imgur.com/z5NwizH.png",
        Regex("adrenalina\\s*pura") to "https://i.imgur.com/Pvid2iH.png",
        Regex("cine\\s*adrenalina") to "https://i.imgur.com/njCKaMv.png",
        Regex("sci[-\\s]*fi") to "https://images.pluto.tv/channels/66166cb1307fa30008f275e7/colorLogoPNG.png"
    )

    fun resolveLogoUrl(channel: TvChannel): String? {
        val existing = channel.logoUrl?.trim()?.takeIf { it.startsWith("http") }
        if (existing != null) return existing
        exactLogoUrlsById[channel.id]?.let { return it }
        val lower = channel.name.lowercase()
        keywordLookupCache[lower]?.let { cached ->
            return cached.ifEmpty { null }
        }
        val matched = keywordLogoRules.firstOrNull { (pattern, _) -> pattern.containsMatchIn(lower) }?.second
        if (keywordLookupCache.size < 1_000) {
            keywordLookupCache[lower] = matched ?: NO_LOGO_SENTINEL
        }
        return matched
    }

    fun trimCaches() {
        keywordLookupCache.clear()
        displayNameCache.clear()
    }

    fun enrichChannel(channel: TvChannel): TvChannel {
        val existing = channel.logoUrl
        if (!existing.isNullOrBlank() && existing.startsWith("http")) return channel
        val resolvedUrl = resolveLogoUrl(channel)
        return if (resolvedUrl != existing) {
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
            "tv3" in nameLower || idLower == "ch_es_tv3_futbol" -> ChannelBrandBadgeSpec(
                monogram = "TV3",
                sublabel = "LALIGA",
                primaryColorHex = 0xFFDC2626,
                secondaryColorHex = 0xFFF59E0B
            )
            "etb" in nameLower || idLower == "ch_es_etb1_deportes" -> ChannelBrandBadgeSpec(
                monogram = "ETB 1",
                sublabel = "EITB",
                primaryColorHex = 0xFF0284C7,
                secondaryColorHex = 0xFF10B981
            )
            "canal sur" in nameLower || idLower == "ch_es_canal_sur_futbol" -> ChannelBrandBadgeSpec(
                monogram = "C.SUR",
                sublabel = "MÁLAGA/ES",
                primaryColorHex = 0xFF059669,
                secondaryColorHex = 0xFFFACC15
            )
            "tvg" in nameLower || idLower == "ch_es_tvg_eventos" -> ChannelBrandBadgeSpec(
                monogram = "TVG",
                sublabel = "GALICIA",
                primaryColorHex = 0xFF0369A1,
                secondaryColorHex = 0xFF38BDF8
            )
            "morethansports" in nameLower || idLower == "ch_eu_morethansports" -> ChannelBrandBadgeSpec(
                monogram = "MTS",
                sublabel = "EU SPORT",
                primaryColorHex = 0xFF1E3A8A,
                secondaryColorHex = 0xFF22D3EE
            )
            "stadium" in nameLower || idLower == "ch_us_stadium_sports" -> ChannelBrandBadgeSpec(
                monogram = "STADIUM",
                sublabel = "SPORTS",
                primaryColorHex = 0xFF0F172A,
                secondaryColorHex = 0xFF38BDF8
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
            "azteca guate" in nameLower || idLower == "ch_gt_tv_azteca_guate" -> ChannelBrandBadgeSpec(
                monogram = "AZTECA",
                sublabel = "GUATE",
                primaryColorHex = 0xFF0077B6,
                secondaryColorHex = 0xFF38BDF8
            )
            "sas tv" in nameLower || idLower == "ch_gt_sas_tv" -> ChannelBrandBadgeSpec(
                monogram = "SAS TV",
                sublabel = "GUATE",
                primaryColorHex = 0xFF0077B6,
                secondaryColorHex = 0xFF38BDF8
            )
            "world tv" in nameLower || idLower == "ch_gt_world_tv" -> ChannelBrandBadgeSpec(
                monogram = "WORLD TV",
                sublabel = "GUATE",
                primaryColorHex = 0xFF0284C7,
                secondaryColorHex = 0xFF38BDF8
            )
            "sol tv" in nameLower || idLower == "ch_gt_sol_tv" -> ChannelBrandBadgeSpec(
                monogram = "SOL TV",
                sublabel = "GUATE",
                primaryColorHex = 0xFFD97706,
                secondaryColorHex = 0xFFFACC15
            )
            "tv maya" in nameLower || idLower == "ch_gt_tv_maya" -> ChannelBrandBadgeSpec(
                monogram = "TV MAYA",
                sublabel = "GUATE",
                primaryColorHex = 0xFF0F766E,
                secondaryColorHex = 0xFF2DD4BF
            )
            "mas tv" in nameLower || idLower == "ch_gt_mas_tv" -> ChannelBrandBadgeSpec(
                monogram = "MAS TV",
                sublabel = "GUATE",
                primaryColorHex = 0xFF1D4ED8,
                secondaryColorHex = 0xFF06B6D4
            )
            "esquipulas" in nameLower || idLower == "ch_gt_canal13_esquipulas" -> ChannelBrandBadgeSpec(
                monogram = "C13 GT",
                sublabel = "ESQUIPULAS",
                primaryColorHex = 0xFF0369A1,
                secondaryColorHex = 0xFF38BDF8
            )
            "telecosta" in nameLower || idLower == "ch_gt_telecosta" -> ChannelBrandBadgeSpec(
                monogram = "TELECOSTA",
                sublabel = "ESCUINTLA",
                primaryColorHex = 0xFF0284C7,
                secondaryColorHex = 0xFF10B981
            )
            "guatevisión" in nameLower || "guatevision" in nameLower || idLower == "ch_gt_guatevision" -> ChannelBrandBadgeSpec(
                monogram = "GV",
                sublabel = "NOTICIAS",
                primaryColorHex = 0xFF1D4ED8,
                secondaryColorHex = 0xFFDC2626
            )
            "tn23" in nameLower || "todo noticias 23" in nameLower || idLower == "ch_gt_tn23" -> ChannelBrandBadgeSpec(
                monogram = "TN23",
                sublabel = "NOTICIAS",
                primaryColorHex = 0xFF0077B6,
                secondaryColorHex = 0xFFEF4444
            )
            "noti7" in nameLower || "canal 7" in nameLower || idLower == "ch_gt_canal7_noti7" -> ChannelBrandBadgeSpec(
                monogram = "NOTI 7",
                sublabel = "GUATE",
                primaryColorHex = 0xFF0369A1,
                secondaryColorHex = 0xFFF59E0B
            )
            "visión tv" in nameLower || "vision tv" in nameLower || idLower == "ch_gt_vision_tv" -> ChannelBrandBadgeSpec(
                monogram = "VISIÓN",
                sublabel = "NOTICIAS",
                primaryColorHex = 0xFFDC2626,
                secondaryColorHex = 0xFF0284C7
            )
            "multivisión" in nameLower || "multivision" in nameLower || idLower == "ch_gt_multivision_c3" -> ChannelBrandBadgeSpec(
                monogram = "M3 GT",
                sublabel = "NOTICIAS",
                primaryColorHex = 0xFF0F766E,
                secondaryColorHex = 0xFF38BDF8
            )
            "maxivisión" in nameLower || "maxivision" in nameLower || idLower == "ch_gt_maxivision" -> ChannelBrandBadgeSpec(
                monogram = "MAXI TV",
                sublabel = "NOTICIAS",
                primaryColorHex = 0xFF0F766E,
                secondaryColorHex = 0xFF38BDF8
            )
            "sil tv" in nameLower || idLower == "ch_gt_sil_tv" -> ChannelBrandBadgeSpec(
                monogram = "SIL TV",
                sublabel = "GUATE",
                primaryColorHex = 0xFF1E40AF,
                secondaryColorHex = 0xFF06B6D4
            )
            "chiquimula" in nameLower && "canal 13" in nameLower || idLower == "ch_gt_canal13_chiquimula" -> ChannelBrandBadgeSpec(
                monogram = "C13 GT",
                sublabel = "CHIQUIMULA",
                primaryColorHex = 0xFF0369A1,
                secondaryColorHex = 0xFF22D3EE
            )
            "chinique" in nameLower || "canal 100" in nameLower || idLower == "ch_gt_canal100_chinique" -> ChannelBrandBadgeSpec(
                monogram = "C100",
                sublabel = "QUICHÉ",
                primaryColorHex = 0xFF0284C7,
                secondaryColorHex = 0xFF10B981
            )
            "coatán" in nameLower || "coatan" in nameLower || idLower == "ch_gt_radio_coatan" -> ChannelBrandBadgeSpec(
                monogram = "C21 GT",
                sublabel = "HUEHUE",
                primaryColorHex = 0xFF0E7490,
                secondaryColorHex = 0xFFF97316
            )
            "amigos tv" in nameLower || idLower == "ch_gt_amigos_tv" -> ChannelBrandBadgeSpec(
                monogram = "AMIGOS",
                sublabel = "CHIQUIMULA",
                primaryColorHex = 0xFF0284C7,
                secondaryColorHex = 0xFFF59E0B
            )
            "guatemala" in nameLower || "antigua" in nameLower || channel.countryCode == "gt" -> ChannelBrandBadgeSpec(
                monogram = "GT",
                sublabel = "GUATEMALA",
                primaryColorHex = 0xFF0284C7,
                secondaryColorHex = 0xFF7DD3FC
            )
            "acc" in nameLower || idLower == "ch_us_acc_sports" -> ChannelBrandBadgeSpec(
                monogram = "ACC",
                sublabel = "USA SPORTS",
                primaryColorHex = 0xFF1D4ED8,
                secondaryColorHex = 0xFFEF4444
            )
            "espn" in nameLower || "the ocho" in nameLower -> ChannelBrandBadgeSpec(
                monogram = when {
                    "deportes" in nameLower -> "ESPN DEP"
                    "ocho" in nameLower || "espn8" in nameLower || "espn 8" in nameLower -> "ESPN 8"
                    "espn 2" in nameLower || "espn2" in nameLower -> "ESPN 2"
                    "espn 3" in nameLower || "espn3" in nameLower -> "ESPN 3"
                    "espn 4" in nameLower || "espn4" in nameLower -> "ESPN 4"
                    "sur" in nameLower -> "ESPN SUR"
                    else -> "ESPN"
                },
                sublabel = "PRO HD",
                primaryColorHex = 0xFFD00000,
                secondaryColorHex = 0xFFFF3B30
            )
            "fox sports" in nameLower || "fox deportes" in nameLower || "fs1" in nameLower || "fs2" in nameLower -> ChannelBrandBadgeSpec(
                monogram = when {
                    "deportes" in nameLower -> "FOX DEP"
                    "fs1" in nameLower -> "FS1"
                    "fs2" in nameLower -> "FS2"
                    else -> "FOX SP"
                },
                sublabel = "PRO HD",
                primaryColorHex = 0xFF002B5C,
                secondaryColorHex = 0xFFF59E0B
            )
            "fox news" in nameLower || "fox weather" in nameLower || "livenow" in nameLower || Regex("\\bfox\\b").containsMatchIn(nameLower) -> ChannelBrandBadgeSpec(
                monogram = when {
                    "weather" in nameLower -> "FOX WX"
                    "news" in nameLower -> "FOX NW"
                    "livenow" in nameLower -> "FOX LIVE"
                    else -> "FOX"
                },
                sublabel = "OFICIAL HD",
                primaryColorHex = 0xFF003366,
                secondaryColorHex = 0xFFDC2626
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
            "tyc sports" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "TyC",
                sublabel = "SPORTS",
                primaryColorHex = 0xFF005DAA,
                secondaryColorHex = 0xFF38BDF8
            )
            "floracing" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "FLO",
                sublabel = "RACING",
                primaryColorHex = 0xFF111827,
                secondaryColorHex = 0xFFEF4444
            )
            "swerve combat" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "SWERVE",
                sublabel = "COMBAT",
                primaryColorHex = 0xFF991B1B,
                secondaryColorHex = 0xFFF59E0B
            )
            "roku sports" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "ROKU",
                sublabel = "SPORTS",
                primaryColorHex = 0xFF5B21B6,
                secondaryColorHex = 0xFFA855F7
            )
            "yahoo" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "Y!",
                sublabel = "SPORTS",
                primaryColorHex = 0xFF6001D2,
                secondaryColorHex = 0xFFC084FC
            )
            "space series" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "SPACE",
                sublabel = "SERIES",
                primaryColorHex = 0xFF0F172A,
                secondaryColorHex = 0xFF00D4FF
            )
            "universal action" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "UNI",
                sublabel = "ACTION",
                primaryColorHex = 0xFFB91C1C,
                secondaryColorHex = 0xFFF97316
            )
            "azteca internacional" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "AZT",
                sublabel = "INTL HD",
                primaryColorHex = 0xFF0077B6,
                secondaryColorHex = 0xFF38BDF8
            )
            "estrella news" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "EST",
                sublabel = "NEWS",
                primaryColorHex = 0xFFDC2626,
                secondaryColorHex = 0xFF1D4ED8
            )
            "telemundo" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "TMD",
                sublabel = "AHORA",
                primaryColorHex = 0xFF0284C7,
                secondaryColorHex = 0xFFEF4444
            )
            "veja" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "VEJA+",
                sublabel = "BRASIL",
                primaryColorHex = 0xFFB91C1C,
                secondaryColorHex = 0xFF111827
            )
            "record news" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "REC",
                sublabel = "NEWS BR",
                primaryColorHex = 0xFF1D4ED8,
                secondaryColorHex = 0xFF22C55E
            )
            "conectv" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "CNTV",
                sublabel = "BRASIL",
                primaryColorHex = 0xFF059669,
                secondaryColorHex = 0xFFFACC15
            )
            "cindie" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "CINDIE",
                sublabel = "CINE",
                primaryColorHex = 0xFF7C3AED,
                secondaryColorHex = 0xFFEC4899
            )
            "esportes" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "PLUTO",
                sublabel = "ESPORTES",
                primaryColorHex = 0xFF059669,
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
            "nasa" in nameLower || "espacio" in nameLower || "ciencia & espacio" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "SCI",
                sublabel = "ESPACIO",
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
            "chavo" in nameLower || "chespirito" in nameLower || "chapul" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "CH",
                sublabel = "CHESPIRITO",
                primaryColorHex = 0xFFD97706,
                secondaryColorHex = 0xFFDC2626
            )
            "south park" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "SP",
                sublabel = "COMEDY",
                primaryColorHex = 0xFFDC2626,
                secondaryColorHex = 0xFFF59E0B
            )
            "comedy central" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "CC",
                sublabel = "COMEDIA",
                primaryColorHex = 0xFFFACC15,
                secondaryColorHex = 0xFF1E293B
            )
            "13 humor" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "13H",
                sublabel = "HUMOR",
                primaryColorHex = 0xFFEA580C,
                secondaryColorHex = 0xFFF59E0B
            )
            "sci-fi" in nameLower || "scifi" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "SCI-FI",
                sublabel = "ESPACIAL",
                primaryColorHex = 0xFF1E1B4B,
                secondaryColorHex = 0xFF06B6D4
            )
            "adrenalina" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "ADR",
                sublabel = "ACCIÓN",
                primaryColorHex = 0xFFB91C1C,
                secondaryColorHex = 0xFFF97316
            )
            "xtrema acción" in nameLower || "estrellas de acción" in nameLower -> ChannelBrandBadgeSpec(
                monogram = "ACCIÓN",
                sublabel = "CINE HD",
                primaryColorHex = 0xFF991B1B,
                secondaryColorHex = 0xFFF59E0B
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
                    .replace(parenCleanupRegex, " ")
                    .trim()
                    .split(badgeWordSplitRegex)
                    .filter { it.isNotBlank() && it.any(Char::isLetterOrDigit) }
                val monogram = when {
                    words.size >= 2 -> "${words[0].take(2)}${words[1].take(1)}".uppercase()
                    words.size == 1 -> words[0].take(4).uppercase()
                    else -> channel.number.take(3)
                }
                val (c1, c2) = when (channel.category) {
                    ChannelCategory.GUATEMALA_IPTV, ChannelCategory.LIGA_GUATEMALA -> 0xFF0284C7 to 0xFF7DD3FC
                    ChannelCategory.USA_IPTV -> 0xFF1D4ED8 to 0xFFEF4444
                    ChannelCategory.HORROR -> 0xFF991B1B to 0xFFEF4444
                    ChannelCategory.ESPN_PRO -> 0xFFB91C1C to 0xFFEF4444
                    ChannelCategory.SERIES -> 0xFF6D28D9 to 0xFFEC4899
                    ChannelCategory.SPORTS, ChannelCategory.SPANISH_LEAGUE, ChannelCategory.CHAMPIONS_LEAGUE -> 0xFF059669 to 0xFF10B981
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
