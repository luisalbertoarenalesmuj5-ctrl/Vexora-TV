package com.example.model

enum class CountryRegion(
    val code: String,
    val badge: String,
    val labelEs: String,
    val languageLabel: String,
    val iptvOrgUrl: String?,
    val archiveQueryHint: String
) {
    ALL(
        code = "all",
        badge = "GL",
        labelEs = "Todos los países",
        languageLabel = "Global",
        iptvOrgUrl = null,
        archiveQueryHint = ""
    ),
    MEXICO(
        code = "mx",
        badge = "MX",
        labelEs = "México",
        languageLabel = "Español",
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/mx.m3u",
        archiveQueryHint = "(subject:(Mexico) OR title:(Mexico) OR language:(Spanish))"
    ),
    SPAIN(
        code = "es",
        badge = "ES",
        labelEs = "España",
        languageLabel = "Español",
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/es.m3u",
        archiveQueryHint = "(language:(Spanish) OR subject:(Spain) OR title:(Spanish))"
    ),
    ARGENTINA(
        code = "ar",
        badge = "AR",
        labelEs = "Argentina",
        languageLabel = "Español",
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/ar.m3u",
        archiveQueryHint = "(subject:(Argentina) OR title:(Buenos Aires) OR language:(Spanish))"
    ),
    COLOMBIA(
        code = "co",
        badge = "CO",
        labelEs = "Colombia",
        languageLabel = "Español",
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/co.m3u",
        archiveQueryHint = "(subject:(Colombia) OR language:(Spanish))"
    ),
    CHILE(
        code = "cl",
        badge = "CL",
        labelEs = "Chile",
        languageLabel = "Español",
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/cl.m3u",
        archiveQueryHint = "(subject:(Chile) OR language:(Spanish))"
    ),
    PERU(
        code = "pe",
        badge = "PE",
        labelEs = "Perú",
        languageLabel = "Español",
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/pe.m3u",
        archiveQueryHint = "(subject:(Peru) OR language:(Spanish))"
    ),
    USA(
        code = "us",
        badge = "US",
        labelEs = "Estados Unidos",
        languageLabel = "Inglés",
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/us.m3u",
        archiveQueryHint = "(collection:(classic_tv) OR collection:(feature_films))"
    ),
    UK(
        code = "uk",
        badge = "UK",
        labelEs = "Reino Unido",
        languageLabel = "Inglés",
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/uk.m3u",
        archiveQueryHint = "(subject:(Britain) OR subject:(British) OR subject:(London) OR title:(Sherlock))"
    ),
    FRANCE(
        code = "fr",
        badge = "FR",
        labelEs = "Francia",
        languageLabel = "Francés",
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/fr.m3u",
        archiveQueryHint = "(subject:(France) OR language:(French) OR subject:(Paris))"
    ),
    GERMANY(
        code = "de",
        badge = "DE",
        labelEs = "Alemania",
        languageLabel = "Alemán",
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/de.m3u",
        archiveQueryHint = "(subject:(Germany) OR language:(German))"
    ),
    ITALY(
        code = "it",
        badge = "IT",
        labelEs = "Italia",
        languageLabel = "Italiano",
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/it.m3u",
        archiveQueryHint = "(subject:(Italy) OR language:(Italian) OR subject:(Rome))"
    ),
    BRAZIL(
        code = "br",
        badge = "BR",
        labelEs = "Brasil",
        languageLabel = "Portugués",
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/br.m3u",
        archiveQueryHint = "(subject:(Brazil) OR language:(Portuguese) OR subject:(Rio))"
    )
}
