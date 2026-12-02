package com.example.model

enum class ContinentRegion(val labelEs: String) {
    ALL("Todos"),
    AMERICAS("América"),
    EUROPE("Europa"),
    ASIA("Asia"),
    OCEANIA("Oceanía"),
    AFRICA("África")
}

enum class CountryRegion(
    val code: String,
    val badge: String,
    val labelEs: String,
    val languageLabel: String,
    val continent: ContinentRegion,
    val iptvOrgUrl: String?,
    val archiveQueryHint: String
) {
    ALL(
        code = "all",
        badge = "GL",
        labelEs = "Todos los países",
        languageLabel = "Global",
        continent = ContinentRegion.ALL,
        iptvOrgUrl = null,
        archiveQueryHint = ""
    ),
    GUATEMALA(
        code = "gt",
        badge = "GT",
        labelEs = "Guatemala",
        languageLabel = "Español",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/gt.m3u",
        archiveQueryHint = "(subject:(Guatemala) OR language:(Spanish))"
    ),
    MEXICO(
        code = "mx",
        badge = "MX",
        labelEs = "México",
        languageLabel = "Español",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/mx.m3u",
        archiveQueryHint = "(subject:(Mexico) OR title:(Mexico) OR language:(Spanish))"
    ),
    EL_SALVADOR(
        code = "sv",
        badge = "SV",
        labelEs = "El Salvador",
        languageLabel = "Español",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/sv.m3u",
        archiveQueryHint = "(language:(Spanish))"
    ),
    HONDURAS(
        code = "hn",
        badge = "HN",
        labelEs = "Honduras",
        languageLabel = "Español",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/hn.m3u",
        archiveQueryHint = "(language:(Spanish))"
    ),
    COSTA_RICA(
        code = "cr",
        badge = "CR",
        labelEs = "Costa Rica",
        languageLabel = "Español",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/cr.m3u",
        archiveQueryHint = "(language:(Spanish))"
    ),
    PANAMA(
        code = "pa",
        badge = "PA",
        labelEs = "Panamá",
        languageLabel = "Español",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/pa.m3u",
        archiveQueryHint = "(language:(Spanish))"
    ),
    DOMINICAN_REPUBLIC(
        code = "do",
        badge = "DO",
        labelEs = "Rep. Dominicana",
        languageLabel = "Español",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/do.m3u",
        archiveQueryHint = "(language:(Spanish))"
    ),
    COLOMBIA(
        code = "co",
        badge = "CO",
        labelEs = "Colombia",
        languageLabel = "Español",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/co.m3u",
        archiveQueryHint = "(subject:(Colombia) OR language:(Spanish))"
    ),
    ECUADOR(
        code = "ec",
        badge = "EC",
        labelEs = "Ecuador",
        languageLabel = "Español",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/ec.m3u",
        archiveQueryHint = "(language:(Spanish))"
    ),
    PERU(
        code = "pe",
        badge = "PE",
        labelEs = "Perú",
        languageLabel = "Español",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/pe.m3u",
        archiveQueryHint = "(subject:(Peru) OR language:(Spanish))"
    ),
    CHILE(
        code = "cl",
        badge = "CL",
        labelEs = "Chile",
        languageLabel = "Español",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/cl.m3u",
        archiveQueryHint = "(subject:(Chile) OR language:(Spanish))"
    ),
    ARGENTINA(
        code = "ar",
        badge = "AR",
        labelEs = "Argentina",
        languageLabel = "Español",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/ar.m3u",
        archiveQueryHint = "(subject:(Argentina) OR title:(Buenos Aires) OR language:(Spanish))"
    ),
    URUGUAY(
        code = "uy",
        badge = "UY",
        labelEs = "Uruguay",
        languageLabel = "Español",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/uy.m3u",
        archiveQueryHint = "(language:(Spanish))"
    ),
    PARAGUAY(
        code = "py",
        badge = "PY",
        labelEs = "Paraguay",
        languageLabel = "Español",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/py.m3u",
        archiveQueryHint = "(language:(Spanish))"
    ),
    VENEZUELA(
        code = "ve",
        badge = "VE",
        labelEs = "Venezuela",
        languageLabel = "Español",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/ve.m3u",
        archiveQueryHint = "(language:(Spanish))"
    ),
    BRAZIL(
        code = "br",
        badge = "BR",
        labelEs = "Brasil",
        languageLabel = "Portugués",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/br.m3u",
        archiveQueryHint = "(subject:(Brazil) OR language:(Portuguese) OR subject:(Rio))"
    ),
    USA(
        code = "us",
        badge = "US",
        labelEs = "Estados Unidos",
        languageLabel = "Inglés / Español",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/us.m3u",
        archiveQueryHint = "(collection:(classic_tv) OR collection:(feature_films))"
    ),
    CANADA(
        code = "ca",
        badge = "CA",
        labelEs = "Canadá",
        languageLabel = "Inglés / Francés",
        continent = ContinentRegion.AMERICAS,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/ca.m3u",
        archiveQueryHint = "(subject:(Canada) OR language:(English))"
    ),
    SPAIN(
        code = "es",
        badge = "ES",
        labelEs = "España",
        languageLabel = "Español",
        continent = ContinentRegion.EUROPE,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/es.m3u",
        archiveQueryHint = "(language:(Spanish) OR subject:(Spain) OR title:(Spanish))"
    ),
    UK(
        code = "uk",
        badge = "UK",
        labelEs = "Reino Unido",
        languageLabel = "Inglés",
        continent = ContinentRegion.EUROPE,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/uk.m3u",
        archiveQueryHint = "(subject:(Britain) OR subject:(British) OR subject:(London) OR title:(Sherlock))"
    ),
    FRANCE(
        code = "fr",
        badge = "FR",
        labelEs = "Francia",
        languageLabel = "Francés",
        continent = ContinentRegion.EUROPE,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/fr.m3u",
        archiveQueryHint = "(subject:(France) OR language:(French) OR subject:(Paris))"
    ),
    GERMANY(
        code = "de",
        badge = "DE",
        labelEs = "Alemania",
        languageLabel = "Alemán",
        continent = ContinentRegion.EUROPE,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/de.m3u",
        archiveQueryHint = "(subject:(Germany) OR language:(German))"
    ),
    ITALY(
        code = "it",
        badge = "IT",
        labelEs = "Italia",
        languageLabel = "Italiano",
        continent = ContinentRegion.EUROPE,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/it.m3u",
        archiveQueryHint = "(subject:(Italy) OR language:(Italian) OR subject:(Rome))"
    ),
    PORTUGAL(
        code = "pt",
        badge = "PT",
        labelEs = "Portugal",
        languageLabel = "Portugués",
        continent = ContinentRegion.EUROPE,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/pt.m3u",
        archiveQueryHint = "(language:(Portuguese))"
    ),
    JAPAN(
        code = "jp",
        badge = "JP",
        labelEs = "Japón",
        languageLabel = "Japonés",
        continent = ContinentRegion.ASIA,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/jp.m3u",
        archiveQueryHint = "(subject:(Japan) OR language:(Japanese) OR subject:(Tokyo))"
    ),
    SOUTH_KOREA(
        code = "kr",
        badge = "KR",
        labelEs = "Corea del Sur",
        languageLabel = "Coreano",
        continent = ContinentRegion.ASIA,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/kr.m3u",
        archiveQueryHint = "(subject:(Korea) OR language:(Korean) OR subject:(Seoul))"
    ),
    INDIA(
        code = "in",
        badge = "IN",
        labelEs = "India",
        languageLabel = "Inglés / Hindi",
        continent = ContinentRegion.ASIA,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/in.m3u",
        archiveQueryHint = "(subject:(India) OR language:(Hindi) OR subject:(Mumbai))"
    ),
    AUSTRALIA(
        code = "au",
        badge = "AU",
        labelEs = "Australia",
        languageLabel = "Inglés",
        continent = ContinentRegion.OCEANIA,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/au.m3u",
        archiveQueryHint = "(subject:(Australia) OR subject:(Sydney))"
    ),
    SOUTH_AFRICA(
        code = "za",
        badge = "ZA",
        labelEs = "Sudáfrica / África",
        languageLabel = "Inglés / Francés",
        continent = ContinentRegion.AFRICA,
        iptvOrgUrl = "https://iptv-org.github.io/iptv/countries/za.m3u",
        archiveQueryHint = "(subject:(Africa))"
    )
}
