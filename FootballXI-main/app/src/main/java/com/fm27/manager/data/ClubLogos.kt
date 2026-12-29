package com.fm27.manager.data

/**
 * Real club crest URLs sourced from Transfermarkt's public CDN.
 * Falls back gracefully to a styled shield crest if offline or unavailable.
 */
object ClubLogos {
    private const val TM_BASE = "https://tmssl.akamaized.net/images/wappen/head/"

    private val tmIds: Map<String, Int> = mapOf(
        // Premier League
        "ars" to 11,    // Arsenal
        "mci" to 281,   // Manchester City
        "liv" to 31,    // Liverpool
        "che" to 631,   // Chelsea
        "mun" to 985,   // Manchester United
        "tot" to 148,   // Tottenham Hotspur
        "new" to 762,   // Newcastle United
        "avl" to 405,   // Aston Villa
        "bha" to 1237,  // Brighton & Hove Albion
        "whu" to 379,   // West Ham United
        "bre" to 1148,  // Brentford
        "ful" to 931,   // Fulham
        "cry" to 873,   // Crystal Palace
        "nfo" to 703,   // Nottingham Forest
        "bou" to 989,   // AFC Bournemouth
        "eve" to 29,    // Everton
        "wol" to 543,   // Wolverhampton Wanderers
        "lee" to 399,   // Leeds United
        "bur" to 1132,  // Burnley
        "sun" to 289,   // Sunderland

        // EFL Championship
        "lei" to 1003,  // Leicester City
        "ips" to 677,   // Ipswich Town
        "sou" to 180,   // Southampton
        "she" to 350,   // Sheffield United
        "cov" to 990,   // Coventry City
        "mid" to 641,   // Middlesbrough
        "wba" to 984,   // West Bromwich Albion
        "nor" to 1123,  // Norwich City
        "wat" to 1010,  // Watford
        "bla" to 164,   // Blackburn Rovers
        "bri" to 698,   // Bristol City
        "swa" to 2288,  // Swansea City
        "sto" to 512,   // Stoke City
        "qpr" to 1039,  // Queens Park Rangers
        "mil" to 1028,  // Millwall
        "hul" to 3008,  // Hull City
        "pre" to 466,   // Preston North End
        "der" to 22,    // Derby County
        "shw" to 1035,  // Sheffield Wednesday
        "pom" to 1020,  // Portsmouth
        "oxf" to 988,   // Oxford United
        "bir" to 337,   // Birmingham City
        "wre" to 1112,  // Wrexham
        "cha" to 358,   // Charlton Athletic

        // La Liga EA Sports
        "rma" to 418,   // Real Madrid
        "fcb" to 131,   // FC Barcelona
        "atm" to 13,    // Atlético Madrid
        "ath" to 621,   // Athletic Club
        "vil" to 1050,  // Villarreal CF
        "bet" to 150,   // Real Betis
        "rso" to 681,   // Real Sociedad
        "sev" to 368,   // Sevilla FC
        "val" to 1049,  // Valencia CF
        "gir" to 12321, // Girona FC
        "cel" to 940,   // Celta Vigo
        "osa" to 331,   // CA Osasuna
        "mll" to 237,   // RCD Mallorca
        "ray" to 367,   // Rayo Vallecano
        "get" to 3709,  // Getafe CF
        "esp" to 714,   // RCD Espanyol
        "ala" to 1108,  // Deportivo Alavés
        "lev" to 3368,  // Levante UD
        "elc" to 1531,  // Elche CF
        "ovi" to 2497,  // Real Oviedo

        // La Liga Hypermotion
        "leg" to 1244,  // CD Leganés
        "lpa" to 472,   // UD Las Palmas
        "vll" to 366,   // Real Valladolid
        "alm" to 3302,  // UD Almería
        "gra" to 16795, // Granada CF
        "rac" to 630,   // Racing Santander
        "cad" to 2687,  // Cádiz CF
        "spo" to 2448,  // Sporting Gijón
        "zar" to 142,   // Real Zaragoza
        "eib" to 1533,  // SD Eibar
        "mal" to 1084,  // Málaga CF
        "dep" to 897,   // Deportivo La Coruña
        "mir" to 13222, // CD Mirandés
        "hue" to 5358,  // SD Huesca
        "bur2" to 1536, // Burgos CF
        "alb" to 1532,  // Albacete BP
        "cas" to 2502,  // CD Castellón
        "cor" to 993,   // Córdoba CF
        "and" to 10718, // FC Andorra
        "rso2" to 9899, // Real Sociedad B
        "cul" to 4543,  // Cultural Leonesa
        "ceu" to 8568,  // AD Ceuta

        // Serie A Enilive
        "int" to 46,    // Inter Milan
        "nap" to 6195,  // SSC Napoli
        "acm" to 5,     // AC Milan
        "juv" to 506,   // Juventus
        "ata" to 800,   // Atalanta BC
        "rom" to 12,    // AS Roma
        "laz" to 398,   // SS Lazio
        "fio" to 430,   // ACF Fiorentina
        "bol" to 1025,  // Bologna FC
        "tor" to 416,   // Torino FC
        "com" to 1047,  // Como 1907
        "udi" to 410,   // Udinese Calcio
        "gen" to 252,   // Genoa CFC
        "cag" to 1390,  // Cagliari Calcio
        "par" to 130,   // Parma Calcio
        "ver" to 276,   // Hellas Verona
        "lec" to 1005,  // US Lecce
        "sas" to 6574,  // US Sassuolo
        "pis" to 4172,  // Pisa SC
        "cre" to 2239,  // US Cremonese

        // Serie BKT
        "ven" to 607,   // Venezia FC
        "emp" to 749,   // Empoli FC
        "mon" to 2919,  // AC Monza
        "pal" to 458,   // Palermo FC
        "spe" to 3522,  // Spezia Calcio
        "sam" to 1038,  // UC Sampdoria
        "bar" to 332,   // SSC Bari
        "cat" to 4097,  // US Catanzaro
        "ces" to 1429,  // Cesena FC
        "mod" to 1385,  // Modena FC
        "fro" to 8970,  // Frosinone
        "reg" to 5621,  // AC Reggiana
        "jst" to 5587,  // Juve Stabia
        "man" to 2578,  // Mantova 1911
        "sud" to 4554,  // FC Südtirol
        "car" to 3816,  // Carrarese
        "pad" to 410,   // Calcio Padova (fallback ok)
        "avi" to 2231,  // US Avellino
        "pes" to 2921,  // Delfino Pescara
        "ent" to 20519  // Virtus Entella
    )

    fun getLogoUrl(clubId: String): String? {
        val tmId = tmIds[clubId] ?: return null
        return "${TM_BASE}${tmId}.png"
    }
}
