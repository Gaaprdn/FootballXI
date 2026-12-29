package com.fm27.manager.data

import kotlin.math.roundToInt
import kotlin.random.Random

object LeagueData {

    private data class ClubSeed(
        val id: String,
        val name: String,
        val short: String,
        val prestige: Int,
        val primary: String,
        val secondary: String,
        val stadium: String,
        val capacity: Int,
        val budgetM: Double
    )

    private data class StarSeed(
        val clubId: String,
        val name: String,
        val pos: String,
        val group: PositionGroup,
        val ovr: Int,
        val pot: Int,
        val age: Int,
        val nat: String
    )

    fun createLeagues(): List<League> = listOf(
        League("epl", "Premier League", "EPL", "England", 1, 0, 3, "championship", 120.0),
        League("championship", "EFL Championship", "CHA", "England", 2, 3, 0, "epl", 32.0),
        League("laliga", "La Liga EA Sports", "LL1", "Spain", 1, 0, 3, "laliga2", 95.0),
        League("laliga2", "La Liga Hypermotion", "LL2", "Spain", 2, 3, 0, "laliga", 22.0),
        League("seriea", "Serie A Enilive", "SA", "Italy", 1, 0, 3, "serieb", 85.0),
        League("serieb", "Serie BKT", "SB", "Italy", 2, 3, 0, "seriea", 18.0)
    )

    private val eplClubs = listOf(
        ClubSeed("ars", "Arsenal", "ARS", 90, "#EF0107", "#FFFFFF", "Emirates Stadium", 60704, 110.0),
        ClubSeed("mci", "Manchester City", "MCI", 92, "#6CABDD", "#1C2C5B", "Etihad Stadium", 53400, 140.0),
        ClubSeed("liv", "Liverpool", "LIV", 91, "#C8102E", "#FFFFFF", "Anfield", 61276, 105.0),
        ClubSeed("che", "Chelsea", "CHE", 86, "#034694", "#FFFFFF", "Stamford Bridge", 40343, 120.0),
        ClubSeed("mun", "Manchester United", "MUN", 85, "#DA291C", "#FBE122", "Old Trafford", 74310, 115.0),
        ClubSeed("tot", "Tottenham Hotspur", "TOT", 84, "#132257", "#FFFFFF", "Tottenham Stadium", 62850, 90.0),
        ClubSeed("new", "Newcastle United", "NEW", 84, "#241F20", "#FFFFFF", "St James' Park", 52305, 95.0),
        ClubSeed("avl", "Aston Villa", "AVL", 84, "#670E36", "#95BFE5", "Villa Park", 42657, 75.0),
        ClubSeed("bha", "Brighton & Hove", "BHA", 80, "#0057B8", "#FFFFFF", "Amex Stadium", 31876, 60.0),
        ClubSeed("whu", "West Ham United", "WHU", 79, "#7A263A", "#1BB1E7", "London Stadium", 62500, 58.0),
        ClubSeed("bre", "Brentford", "BRE", 77, "#E30613", "#FFFFFF", "Gtech Stadium", 17250, 42.0),
        ClubSeed("ful", "Fulham", "FUL", 78, "#000000", "#FFFFFF", "Craven Cottage", 24500, 45.0),
        ClubSeed("cry", "Crystal Palace", "CRY", 78, "#1B458F", "#C4122E", "Selhurst Park", 25486, 46.0),
        ClubSeed("nfo", "Nottingham Forest", "NFO", 79, "#DD0000", "#FFFFFF", "City Ground", 30445, 50.0),
        ClubSeed("bou", "AFC Bournemouth", "BOU", 78, "#DA291C", "#000000", "Vitality Stadium", 11307, 44.0),
        ClubSeed("eve", "Everton", "EVE", 76, "#003399", "#FFFFFF", "Hill Dickinson Stadium", 52888, 38.0),
        ClubSeed("wol", "Wolves", "WOL", 76, "#FDB913", "#231F20", "Molineux Stadium", 31750, 40.0),
        ClubSeed("lee", "Leeds United", "LEE", 76, "#FFCD00", "#1D428A", "Elland Road", 37608, 42.0),
        ClubSeed("bur", "Burnley", "BUR", 74, "#6C1D45", "#99D6EA", "Turf Moor", 21944, 34.0),
        ClubSeed("sun", "Sunderland", "SUN", 74, "#EB172B", "#FFFFFF", "Stadium of Light", 48707, 36.0)
    )

    private val championshipClubs = listOf(
        ClubSeed("lei", "Leicester City", "LEI", 74, "#003090", "#FDBE11", "King Power Stadium", 32262, 24.0),
        ClubSeed("ips", "Ipswich Town", "IPS", 73, "#0044A9", "#FFFFFF", "Portman Road", 30014, 20.0),
        ClubSeed("sou", "Southampton", "SOU", 73, "#D71920", "#FFFFFF", "St Mary's Stadium", 32384, 22.0),
        ClubSeed("she", "Sheffield United", "SHU", 72, "#EE2737", "#000000", "Bramall Lane", 32050, 18.0),
        ClubSeed("cov", "Coventry City", "COV", 70, "#59B3E4", "#FFFFFF", "CBS Arena", 32609, 14.0),
        ClubSeed("mid", "Middlesbrough", "MID", 71, "#E21A22", "#FFFFFF", "Riverside Stadium", 34742, 16.0),
        ClubSeed("wba", "West Bromwich", "WBA", 71, "#122F67", "#FFFFFF", "The Hawthorns", 26850, 15.0),
        ClubSeed("nor", "Norwich City", "NOR", 71, "#00A650", "#FFF200", "Carrow Road", 27359, 15.0),
        ClubSeed("wat", "Watford", "WAT", 70, "#FBEE23", "#ED2127", "Vicarage Road", 22200, 14.0),
        ClubSeed("bla", "Blackburn Rovers", "BLB", 69, "#009EE0", "#FFFFFF", "Ewood Park", 31367, 11.0),
        ClubSeed("bri", "Bristol City", "BRI", 69, "#E21836", "#FFFFFF", "Ashton Gate", 27000, 12.0),
        ClubSeed("swa", "Swansea City", "SWA", 69, "#121212", "#FFFFFF", "Swansea Stadium", 21088, 11.0),
        ClubSeed("sto", "Stoke City", "STK", 69, "#E03A3E", "#FFFFFF", "bet365 Stadium", 30089, 12.0),
        ClubSeed("qpr", "Queens Park Rangers", "QPR", 68, "#1D5BA4", "#FFFFFF", "Loftus Road", 18439, 10.0),
        ClubSeed("mil", "Millwall", "MIL", 68, "#001D5E", "#FFFFFF", "The Den", 20146, 9.5),
        ClubSeed("hul", "Hull City", "HUL", 68, "#F5A12D", "#000000", "MKM Stadium", 25586, 10.5),
        ClubSeed("pre", "Preston North End", "PNE", 68, "#1B3F8B", "#FFFFFF", "Deepdale", 23404, 9.0),
        ClubSeed("der", "Derby County", "DER", 68, "#000000", "#FFFFFF", "Pride Park", 32956, 10.0),
        ClubSeed("shw", "Sheffield Wednesday", "SHW", 67, "#0066B3", "#FFFFFF", "Hillsborough", 39732, 9.0),
        ClubSeed("pom", "Portsmouth", "POM", 67, "#001489", "#FFFFFF", "Fratton Park", 20899, 8.5),
        ClubSeed("oxf", "Oxford United", "OXF", 66, "#F7D117", "#003087", "Kassam Stadium", 12500, 7.5),
        ClubSeed("bir", "Birmingham City", "BIR", 69, "#0000FF", "#FFFFFF", "St Andrew's", 29409, 13.0),
        ClubSeed("wre", "Wrexham", "WRE", 68, "#E31B23", "#FFFFFF", "Racecourse Ground", 13341, 14.0),
        ClubSeed("cha", "Charlton Athletic", "CHA", 66, "#D4021D", "#FFFFFF", "The Valley", 27111, 8.0)
    )

    private val laLigaClubs = listOf(
        ClubSeed("rma", "Real Madrid", "RMA", 94, "#FFFFFF", "#FEBE10", "Santiago Bernabéu", 85000, 150.0),
        ClubSeed("fcb", "FC Barcelona", "FCB", 92, "#A50044", "#004D98", "Spotify Camp Nou", 105000, 110.0),
        ClubSeed("atm", "Atlético Madrid", "ATM", 87, "#CB3524", "#272E61", "Riyadh Air Metropolitano", 70460, 85.0),
        ClubSeed("ath", "Athletic Club", "ATH", 83, "#EE2523", "#FFFFFF", "San Mamés", 53289, 55.0),
        ClubSeed("vil", "Villarreal", "VIL", 82, "#FFE667", "#005187", "Estadio de la Cerámica", 23008, 52.0),
        ClubSeed("bet", "Real Betis", "BET", 81, "#00954C", "#FFFFFF", "Benito Villamarín", 60721, 46.0),
        ClubSeed("rso", "Real Sociedad", "RSO", 81, "#0067B1", "#FFFFFF", "Reale Arena", 39500, 48.0),
        ClubSeed("sev", "Sevilla FC", "SEV", 79, "#D4021D", "#FFFFFF", "Ramón Sánchez-Pizjuán", 43883, 38.0),
        ClubSeed("val", "Valencia CF", "VAL", 78, "#FFFFFF", "#FF7F00", "Mestalla", 49430, 34.0),
        ClubSeed("gir", "Girona FC", "GIR", 80, "#CD2534", "#FFFFFF", "Montilivi", 14624, 42.0),
        ClubSeed("cel", "Celta Vigo", "CEL", 77, "#8AC3EE", "#FFFFFF", "Balaídos", 24870, 28.0),
        ClubSeed("osa", "CA Osasuna", "OSA", 77, "#D91A21", "#0A2C56", "El Sadar", 23576, 26.0),
        ClubSeed("mll", "RCD Mallorca", "MLL", 76, "#E20613", "#000000", "Son Moix", 23142, 24.0),
        ClubSeed("ray", "Rayo Vallecano", "RAY", 76, "#E53027", "#FFFFFF", "Vallecas", 14708, 22.0),
        ClubSeed("get", "Getafe CF", "GET", 75, "#004FA3", "#FFFFFF", "Coliseum", 16500, 21.0),
        ClubSeed("esp", "RCD Espanyol", "ESP", 75, "#007FC8", "#FFFFFF", "RCDE Stadium", 40000, 23.0),
        ClubSeed("ala", "Deportivo Alavés", "ALA", 74, "#0055A4", "#FFFFFF", "Mendizorrotza", 19840, 20.0),
        ClubSeed("lev", "Levante UD", "LEV", 74, "#005BA9", "#C21C35", "Ciutat de València", 26354, 18.0),
        ClubSeed("elc", "Elche CF", "ELC", 73, "#008E4D", "#FFFFFF", "Martínez Valero", 31388, 17.0),
        ClubSeed("ovi", "Real Oviedo", "OVI", 73, "#004996", "#FFFFFF", "Carlos Tartiere", 30500, 17.0)
    )

    private val laLiga2Clubs = listOf(
        ClubSeed("leg", "CD Leganés", "LEG", 72, "#0055A5", "#FFFFFF", "Butarque", 12454, 12.0),
        ClubSeed("lpa", "UD Las Palmas", "LPA", 72, "#FFDF00", "#0054A6", "Gran Canaria", 32400, 13.0),
        ClubSeed("vll", "Real Valladolid", "VLL", 72, "#5E2A84", "#FFFFFF", "José Zorrilla", 27618, 12.0),
        ClubSeed("alm", "UD Almería", "ALM", 72, "#EE1119", "#FFFFFF", "Power Horse Stadium", 18331, 14.0),
        ClubSeed("gra", "Granada CF", "GRA", 71, "#D82026", "#FFFFFF", "Nuevo Los Cármenes", 19336, 11.5),
        ClubSeed("rac", "Racing Santander", "RAC", 71, "#00954C", "#FFFFFF", "El Sardinero", 22222, 10.0),
        ClubSeed("cad", "Cádiz CF", "CAD", 71, "#FFDF00", "#004499", "Nuevo Mirandilla", 20724, 11.0),
        ClubSeed("spo", "Sporting Gijón", "SPO", 70, "#EE202E", "#FFFFFF", "El Molinón", 29371, 9.5),
        ClubSeed("zar", "Real Zaragoza", "ZAR", 70, "#0056A3", "#FFFFFF", "La Romareda", 33608, 10.0),
        ClubSeed("eib", "SD Eibar", "EIB", 70, "#004D98", "#A50044", "Ipurua", 8164, 9.0),
        ClubSeed("mal", "Málaga CF", "MAL", 70, "#0082C8", "#FFFFFF", "La Rosaleda", 30044, 10.0),
        ClubSeed("dep", "Deportivo La Coruña", "DEP", 70, "#005AA7", "#FFFFFF", "Riazor", 32660, 10.5),
        ClubSeed("mir", "CD Mirandés", "MIR", 68, "#D4001A", "#000000", "Anduva", 5759, 6.5),
        ClubSeed("hue", "SD Huesca", "HUE", 68, "#1A3C6E", "#8B1C24", "El Alcoraz", 9100, 7.0),
        ClubSeed("bur2", "Burgos CF", "BRG", 68, "#FFFFFF", "#000000", "El Plantío", 12194, 7.0),
        ClubSeed("alb", "Albacete BP", "ALB", 68, "#FFFFFF", "#C8102E", "Carlos Belmonte", 17524, 7.0),
        ClubSeed("cas", "CD Castellón", "CAS", 67, "#000000", "#FFFFFF", "Castalia", 15500, 6.5),
        ClubSeed("cor", "Córdoba CF", "COR", 67, "#00954C", "#FFFFFF", "El Arcángel", 21822, 6.5),
        ClubSeed("and", "FC Andorra", "AND", 66, "#0052A5", "#FFD200", "Estadi Nacional", 3306, 7.0),
        ClubSeed("rso2", "Real Sociedad B", "RSB", 65, "#0067B1", "#FFFFFF", "Zubieta", 2500, 5.5),
        ClubSeed("cul", "Cultural Leonesa", "CUL", 65, "#FFFFFF", "#D81E05", "Reino de León", 13346, 5.5),
        ClubSeed("ceu", "AD Ceuta", "CEU", 64, "#FFFFFF", "#1D1D1B", "Alfonso Murube", 6500, 5.0)
    )

    private val serieAClubs = listOf(
        ClubSeed("int", "Inter Milan", "INT", 90, "#0068A8", "#000000", "San Siro", 75817, 90.0),
        ClubSeed("nap", "SSC Napoli", "NAP", 88, "#12A0D7", "#FFFFFF", "Stadio Maradona", 54726, 80.0),
        ClubSeed("acm", "AC Milan", "ACM", 87, "#FB090B", "#000000", "San Siro", 75817, 82.0),
        ClubSeed("juv", "Juventus", "JUV", 88, "#000000", "#FFFFFF", "Allianz Stadium", 41507, 92.0),
        ClubSeed("ata", "Atalanta", "ATA", 85, "#1E71B8", "#000000", "Gewiss Stadium", 24950, 62.0),
        ClubSeed("rom", "AS Roma", "ROM", 84, "#8E1F2F", "#F0BC42", "Stadio Olimpico", 70634, 65.0),
        ClubSeed("laz", "SS Lazio", "LAZ", 82, "#87D8F7", "#FFFFFF", "Stadio Olimpico", 70634, 52.0),
        ClubSeed("fio", "ACF Fiorentina", "FIO", 81, "#4B2E83", "#FFFFFF", "Artemio Franchi", 43147, 48.0),
        ClubSeed("bol", "Bologna FC", "BOL", 81, "#1A2F48", "#A21C26", "Renato Dall'Ara", 36462, 46.0),
        ClubSeed("tor", "Torino FC", "TOR", 78, "#8A1E03", "#FFFFFF", "Olimpico Grande Torino", 28177, 34.0),
        ClubSeed("com", "Como 1907", "COM", 78, "#003399", "#FFFFFF", "Giuseppe Sinigaglia", 13602, 55.0),
        ClubSeed("udi", "Udinese", "UDI", 77, "#000000", "#FFFFFF", "Bluenergy Stadium", 25144, 30.0),
        ClubSeed("gen", "Genoa CFC", "GEN", 76, "#9C1C26", "#002B5C", "Luigi Ferraris", 36599, 28.0),
        ClubSeed("cag", "Cagliari", "CAG", 75, "#002350", "#8B1B24", "Unipol Domus", 16416, 24.0),
        ClubSeed("par", "Parma Calcio", "PAR", 76, "#FFDE00", "#00479D", "Ennio Tardini", 22352, 28.0),
        ClubSeed("ver", "Hellas Verona", "VER", 75, "#003DA5", "#FFCD00", "Marcantonio Bentegodi", 39211, 23.0),
        ClubSeed("lec", "US Lecce", "LEC", 74, "#FFE600", "#D61A21", "Via del Mare", 31533, 21.0),
        ClubSeed("sas", "US Sassuolo", "SAS", 76, "#00A752", "#000000", "Mapei Stadium", 21525, 28.0),
        ClubSeed("pis", "Pisa SC", "PIS", 73, "#004996", "#000000", "Arena Garibaldi", 14000, 18.0),
        ClubSeed("cre", "US Cremonese", "CRE", 73, "#C8102E", "#8A8D8F", "Giovanni Zini", 15191, 19.0)
    )

    private val serieBClubs = listOf(
        ClubSeed("ven", "Venezia FC", "VEN", 72, "#000000", "#FF6600", "Pier Luigi Penzo", 11150, 14.0),
        ClubSeed("emp", "Empoli FC", "EMP", 72, "#00579C", "#FFFFFF", "Carlo Castellani", 16284, 13.5),
        ClubSeed("mon", "AC Monza", "MON", 72, "#E30613", "#FFFFFF", "U-Power Stadium", 17102, 16.0),
        ClubSeed("pal", "Palermo FC", "PAL", 72, "#F29CB7", "#000000", "Renzo Barbera", 36365, 18.0),
        ClubSeed("spe", "Spezia Calcio", "SPE", 71, "#000000", "#FFFFFF", "Alberto Picco", 12273, 12.0),
        ClubSeed("sam", "UC Sampdoria", "SAM", 71, "#004C97", "#E2001A", "Luigi Ferraris", 36599, 13.0),
        ClubSeed("bar", "SSC Bari", "BAR", 70, "#E2001A", "#FFFFFF", "San Nicola", 58270, 12.0),
        ClubSeed("cat", "US Catanzaro", "CAT", 70, "#D61A21", "#FFDD00", "Nicola Ceravolo", 14650, 10.0),
        ClubSeed("ces", "Cesena FC", "CES", 69, "#000000", "#FFFFFF", "Dino Manuzzi", 23860, 9.5),
        ClubSeed("mod", "Modena FC", "MOD", 69, "#FFDD00", "#003087", "Alberto Braglia", 21092, 9.5),
        ClubSeed("fro", "Frosinone", "FRO", 70, "#FFDE00", "#0054A6", "Benito Stirpe", 16227, 11.0),
        ClubSeed("reg", "AC Reggiana", "REG", 68, "#7D1A2B", "#FFFFFF", "Mapei Stadium", 21525, 8.5),
        ClubSeed("jst", "Juve Stabia", "JST", 68, "#FFDD00", "#003366", "Romeo Menti", 7642, 7.5),
        ClubSeed("man", "Mantova 1911", "MAN", 68, "#DA291C", "#FFFFFF", "Danilo Martelli", 14884, 8.0),
        ClubSeed("sud", "FC Südtirol", "SUD", 68, "#E30613", "#FFFFFF", "Druso", 5539, 7.5),
        ClubSeed("car", "Carrarese", "CAR", 67, "#FFDD00", "#00509E", "Dei Marmi", 4194, 6.5),
        ClubSeed("pad", "Calcio Padova", "PAD", 68, "#D4001A", "#FFFFFF", "Euganeo", 32420, 8.5),
        ClubSeed("avi", "US Avellino", "AVE", 67, "#007A3D", "#FFFFFF", "Partenio", 10215, 7.5),
        ClubSeed("pes", "Delfino Pescara", "PES", 67, "#009EE3", "#FFFFFF", "Adriatico", 20515, 8.0),
        ClubSeed("ent", "Virtus Entella", "ENT", 66, "#66B2FF", "#003366", "Comunale", 5587, 6.5)
    )

    // Star real-world players seeded into major clubs (Updated 2026/27 transfers — Transfermarkt reference)
    private val starPlayers = listOf(
        // EPL Stars
        StarSeed("mci", "Erling Haaland", "ST", PositionGroup.FWD, 92, 95, 26, "Norway"),
        StarSeed("mci", "Rodri", "CDM", PositionGroup.MID, 91, 92, 30, "Spain"),
        StarSeed("mci", "Phil Foden", "CAM", PositionGroup.MID, 89, 92, 26, "England"),
        StarSeed("mci", "Enzo Fernández", "CM", PositionGroup.MID, 86, 90, 25, "Argentina"),
        StarSeed("mci", "Elliot Anderson", "CM", PositionGroup.MID, 83, 89, 24, "England"),
        StarSeed("mci", "Ayyoub Bouaddi", "CM", PositionGroup.MID, 79, 92, 19, "France"),
        StarSeed("mci", "Iliman Ndiaye", "LW", PositionGroup.FWD, 82, 85, 26, "Senegal"),
        StarSeed("mci", "Josko Gvardiol", "CB", PositionGroup.DEF, 87, 90, 24, "Croatia"),
        StarSeed("mci", "Ederson", "GK", PositionGroup.GK, 88, 88, 33, "Brazil"),

        StarSeed("ars", "Bukayo Saka", "RW", PositionGroup.FWD, 89, 93, 25, "England"),
        StarSeed("ars", "Martin Ødegaard", "CAM", PositionGroup.MID, 89, 91, 27, "Norway"),
        StarSeed("ars", "Declan Rice", "CDM", PositionGroup.MID, 88, 90, 27, "England"),
        StarSeed("ars", "Bruno Guimarães", "CM", PositionGroup.MID, 87, 89, 28, "Brazil"),
        StarSeed("ars", "Viktor Gyökeres", "ST", PositionGroup.FWD, 87, 89, 28, "Sweden"),
        StarSeed("ars", "William Saliba", "CB", PositionGroup.DEF, 89, 92, 25, "France"),
        StarSeed("ars", "David Raya", "GK", PositionGroup.GK, 86, 87, 31, "Spain"),

        StarSeed("liv", "Alexander Isak", "ST", PositionGroup.FWD, 88, 91, 27, "Sweden"),
        StarSeed("liv", "Florian Wirtz", "CAM", PositionGroup.MID, 89, 95, 23, "Germany"),
        StarSeed("liv", "Bradley Barcola", "LW", PositionGroup.FWD, 86, 92, 24, "France"),
        StarSeed("liv", "Alexis Mac Allister", "CM", PositionGroup.MID, 87, 89, 27, "Argentina"),
        StarSeed("liv", "Jeremie Frimpong", "RB", PositionGroup.DEF, 85, 88, 25, "Netherlands"),
        StarSeed("liv", "Ronald Araújo", "CB", PositionGroup.DEF, 85, 88, 27, "Uruguay"),
        StarSeed("liv", "Virgil van Dijk", "CB", PositionGroup.DEF, 88, 88, 35, "Netherlands"),
        StarSeed("liv", "Alisson Becker", "GK", PositionGroup.GK, 89, 89, 34, "Brazil"),

        StarSeed("che", "Cole Palmer", "CAM", PositionGroup.MID, 89, 93, 24, "England"),
        StarSeed("che", "Morgan Rogers", "CAM", PositionGroup.MID, 85, 91, 24, "England"),
        StarSeed("che", "Moisés Caicedo", "CDM", PositionGroup.MID, 86, 90, 24, "Ecuador"),
        StarSeed("che", "Maxence Lacroix", "CB", PositionGroup.DEF, 83, 87, 26, "France"),
        StarSeed("che", "Estêvão", "RW", PositionGroup.FWD, 81, 93, 19, "Brazil"),
        StarSeed("che", "Liam Delap", "ST", PositionGroup.FWD, 80, 88, 23, "England"),
        StarSeed("che", "Emiliano Martínez", "GK", PositionGroup.GK, 87, 87, 34, "Argentina"),

        StarSeed("mun", "Bruno Fernandes", "CAM", PositionGroup.MID, 87, 87, 32, "Portugal"),
        StarSeed("mun", "Matheus Cunha", "ST", PositionGroup.FWD, 84, 87, 27, "Brazil"),
        StarSeed("mun", "Carlos Baleba", "CDM", PositionGroup.MID, 83, 91, 22, "Cameroon"),
        StarSeed("mun", "Kobbie Mainoo", "CM", PositionGroup.MID, 82, 90, 21, "England"),
        StarSeed("mun", "Lisandro Martínez", "CB", PositionGroup.DEF, 84, 86, 28, "Argentina"),

        StarSeed("tot", "Sandro Tonali", "CM", PositionGroup.MID, 86, 89, 26, "Italy"),
        StarSeed("tot", "Mateus Fernandes", "CM", PositionGroup.MID, 82, 89, 22, "Portugal"),
        StarSeed("tot", "Savinho", "RW", PositionGroup.FWD, 83, 90, 22, "Brazil"),
        StarSeed("tot", "James Maddison", "CAM", PositionGroup.MID, 84, 85, 30, "England"),
        StarSeed("tot", "Andy Robertson", "LB", PositionGroup.DEF, 83, 83, 32, "Scotland"),

        StarSeed("avl", "Ollie Watkins", "ST", PositionGroup.FWD, 85, 86, 30, "England"),
        StarSeed("avl", "Leon Goretzka", "CM", PositionGroup.MID, 83, 83, 31, "Germany"),
        StarSeed("avl", "Alejandro Garnacho", "LW", PositionGroup.FWD, 82, 89, 22, "Argentina"),

        // La Liga Stars
        StarSeed("rma", "Kylian Mbappé", "ST", PositionGroup.FWD, 93, 96, 27, "France"),
        StarSeed("rma", "Vinícius Júnior", "LW", PositionGroup.FWD, 92, 95, 26, "Brazil"),
        StarSeed("rma", "Jude Bellingham", "CAM", PositionGroup.MID, 91, 96, 23, "England"),
        StarSeed("rma", "Federico Valverde", "CM", PositionGroup.MID, 89, 91, 28, "Uruguay"),
        StarSeed("rma", "Bernardo Silva", "CAM", PositionGroup.MID, 87, 87, 32, "Portugal"),
        StarSeed("rma", "Yan Diomande", "RW", PositionGroup.FWD, 83, 93, 20, "Ivory Coast"),
        StarSeed("rma", "Trent Alexander-Arnold", "RB", PositionGroup.DEF, 87, 89, 28, "England"),
        StarSeed("rma", "Ibrahima Konaté", "CB", PositionGroup.DEF, 86, 89, 27, "France"),
        StarSeed("rma", "Dean Huijsen", "CB", PositionGroup.DEF, 82, 91, 21, "Spain"),
        StarSeed("rma", "Thibaut Courtois", "GK", PositionGroup.GK, 90, 90, 34, "Belgium"),

        StarSeed("fcb", "Lamine Yamal", "RW", PositionGroup.FWD, 89, 97, 19, "Spain"),
        StarSeed("fcb", "Pedri", "CM", PositionGroup.MID, 88, 93, 24, "Spain"),
        StarSeed("fcb", "Gavi", "CM", PositionGroup.MID, 84, 91, 22, "Spain"),
        StarSeed("fcb", "Raphinha", "LW", PositionGroup.FWD, 88, 89, 29, "Brazil"),
        StarSeed("fcb", "Anthony Gordon", "LW", PositionGroup.FWD, 84, 88, 25, "England"),
        StarSeed("fcb", "Gabriel Jesus", "ST", PositionGroup.FWD, 83, 84, 29, "Brazil"),

        StarSeed("atm", "Julián Álvarez", "ST", PositionGroup.FWD, 88, 92, 26, "Argentina"),
        StarSeed("atm", "Jonathan David", "ST", PositionGroup.FWD, 83, 86, 26, "Canada"),
        StarSeed("atm", "Antoine Griezmann", "CAM", PositionGroup.MID, 85, 85, 35, "France"),
        StarSeed("atm", "Jan Oblak", "GK", PositionGroup.GK, 88, 88, 33, "Slovenia"),

        StarSeed("ath", "Nico Williams", "LW", PositionGroup.FWD, 86, 91, 24, "Spain"),
        StarSeed("vil", "Álex Baena", "CAM", PositionGroup.MID, 83, 88, 25, "Spain"),
        StarSeed("bet", "Dani Ceballos", "CM", PositionGroup.MID, 80, 81, 30, "Spain"),
        StarSeed("val", "Harvey Elliott", "CAM", PositionGroup.MID, 80, 87, 23, "England"),

        // Serie A Stars
        StarSeed("int", "Lautaro Martínez", "ST", PositionGroup.FWD, 89, 91, 29, "Argentina"),
        StarSeed("int", "Nicolò Barella", "CM", PositionGroup.MID, 88, 90, 29, "Italy"),
        StarSeed("int", "Alessandro Bastoni", "CB", PositionGroup.DEF, 88, 91, 27, "Italy"),
        StarSeed("int", "Hakan Çalhanoğlu", "CDM", PositionGroup.MID, 86, 86, 32, "Turkey"),
        StarSeed("int", "Curtis Jones", "CM", PositionGroup.MID, 82, 86, 25, "England"),
        StarSeed("int", "John Stones", "CB", PositionGroup.DEF, 84, 84, 32, "England"),
        StarSeed("int", "Djed Spence", "RB", PositionGroup.DEF, 80, 84, 26, "England"),

        StarSeed("acm", "Gonçalo Ramos", "ST", PositionGroup.FWD, 84, 88, 25, "Portugal"),
        StarSeed("acm", "Christian Pulisic", "RW", PositionGroup.FWD, 86, 88, 28, "USA"),
        StarSeed("acm", "Diego Moreira", "LW", PositionGroup.FWD, 81, 89, 22, "Portugal"),
        StarSeed("acm", "Omari Hutchinson", "RW", PositionGroup.FWD, 79, 86, 23, "England"),
        StarSeed("acm", "Mike Maignan", "GK", PositionGroup.GK, 87, 88, 31, "France"),

        StarSeed("juv", "Randal Kolo Muani", "ST", PositionGroup.FWD, 84, 87, 28, "France"),
        StarSeed("juv", "Kenan Yıldız", "LW", PositionGroup.FWD, 83, 92, 21, "Turkey"),
        StarSeed("juv", "Gleison Bremer", "CB", PositionGroup.DEF, 86, 88, 29, "Brazil"),
        StarSeed("juv", "Jhon Lucumí", "CB", PositionGroup.DEF, 81, 84, 28, "Colombia"),
        StarSeed("juv", "Kerim Alajbegović", "LW", PositionGroup.FWD, 77, 90, 19, "Bosnia"),

        StarSeed("nap", "Kevin De Bruyne", "CAM", PositionGroup.MID, 87, 87, 35, "Belgium"),
        StarSeed("nap", "Scott McTominay", "CM", PositionGroup.MID, 84, 86, 29, "Scotland"),
        StarSeed("nap", "Romelu Lukaku", "ST", PositionGroup.FWD, 82, 82, 33, "Belgium"),

        StarSeed("ata", "Ademola Lookman", "LW", PositionGroup.FWD, 85, 87, 29, "Nigeria"),
        StarSeed("ata", "Franck Kessié", "CM", PositionGroup.MID, 83, 84, 29, "Ivory Coast"),
        StarSeed("rom", "Paulo Dybala", "CAM", PositionGroup.MID, 85, 85, 33, "Argentina"),
        StarSeed("rom", "Rodrigo Mora", "CAM", PositionGroup.MID, 79, 92, 19, "Portugal"),
        StarSeed("com", "Trevoh Chalobah", "CB", PositionGroup.DEF, 81, 84, 27, "England"),
        StarSeed("udi", "David Alaba", "CB", PositionGroup.DEF, 81, 81, 34, "Austria"),
        StarSeed("fio", "Beto", "ST", PositionGroup.FWD, 79, 82, 28, "Portugal")
    )

    private val firstNamesByCountry = mapOf(
        "England" to listOf("Jack", "Harry", "Oliver", "James", "George", "Charlie", "Mason", "Callum", "Declan", "Reece", "Ben", "Kieran", "Luke", "Marcus", "Sam", "Tom", "Aaron", "Dan", "Ethan", "Jude"),
        "Spain" to listOf("Carlos", "Álvaro", "Pablo", "Diego", "Sergio", "Hugo", "Iker", "Dani", "Mikel", "Javier", "Adrián", "Ferran", "Marcos", "Unai", "Gorka", "Óscar", "Raúl", "Pau", "Mateo", "Aleix"),
        "Italy" to listOf("Marco", "Lorenzo", "Matteo", "Luca", "Davide", "Alessandro", "Federico", "Andrea", "Simone", "Niccolò", "Filippo", "Giacomo", "Stefano", "Pietro", "Gabriele", "Samuele", "Edoardo", "Tommaso", "Riccardo", "Mattia")
    )

    private val lastNamesByCountry = mapOf(
        "England" to listOf("Smith", "Johnson", "Taylor", "Walker", "White", "Wright", "Hall", "Wood", "Green", "Clarke", "Ward", "Hughes", "Bennett", "Fletcher", "Barker", "Gibson", "Palmer", "Bowen", "Brooks", "Shaw", "Cook", "Stone", "Morgan", "Carter"),
        "Spain" to listOf("García", "Martínez", "López", "Sánchez", "Gómez", "Fernández", "Moreno", "Ruiz", "Jiménez", "Navarro", "Torres", "Molina", "Ortega", "Rubio", "Serrano", "Ramos", "Gil", "Vega", "Méndez", "Cruz", "Prieto", "Herrera", "Cano", "León"),
        "Italy" to listOf("Rossi", "Russo", "Ferrari", "Esposito", "Bianchi", "Romano", "Colombo", "Ricci", "Marino", "Greco", "Bruno", "Gallo", "Conti", "De Luca", "Costa", "Giordano", "Mancini", "Rizzo", "Lombardi", "Moretti", "Barbieri", "Fontana", "Santoro", "Mariani")
    )

    private val extraNationalities = listOf("France", "Brazil", "Argentina", "Portugal", "Germany", "Netherlands", "Croatia", "Nigeria", "Colombia", "Belgium", "Indonesia", "Japan", "South Korea", "Morocco")

    fun createInitialWorld(): Triple<List<League>, List<Club>, List<Player>> {
        val rng = Random(202627)
        val leagues = createLeagues()
        val clubs = mutableListOf<Club>()
        val players = mutableListOf<Player>()

        val mapping = listOf(
            Triple("epl", "England", eplClubs),
            Triple("championship", "England", championshipClubs),
            Triple("laliga", "Spain", laLigaClubs),
            Triple("laliga2", "Spain", laLiga2Clubs),
            Triple("seriea", "Italy", serieAClubs),
            Triple("serieb", "Italy", serieBClubs)
        )

        var playerCounter = 1
        val rosterTemplate = listOf(
            "GK" to PositionGroup.GK, "GK" to PositionGroup.GK,
            "CB" to PositionGroup.DEF, "CB" to PositionGroup.DEF, "CB" to PositionGroup.DEF,
            "LB" to PositionGroup.DEF, "RB" to PositionGroup.DEF, "RB" to PositionGroup.DEF,
            "CDM" to PositionGroup.MID, "CM" to PositionGroup.MID, "CM" to PositionGroup.MID,
            "CAM" to PositionGroup.MID, "CAM" to PositionGroup.MID,
            "LW" to PositionGroup.FWD, "RW" to PositionGroup.FWD,
            "ST" to PositionGroup.FWD, "ST" to PositionGroup.FWD, "ST" to PositionGroup.FWD
        )

        for ((leagueId, country, seeds) in mapping) {
            for (seed in seeds) {
                val stars = starPlayers.filter { it.clubId == seed.id }
                val clubPlayers = mutableListOf<Player>()

                for (star in stars) {
                    clubPlayers.add(
                        buildPlayer(
                            id = "p_${playerCounter++}",
                            name = star.name,
                            age = star.age,
                            nat = star.nat,
                            pos = star.pos,
                            group = star.group,
                            ovr = star.ovr,
                            pot = star.pot,
                            clubId = seed.id,
                            rng = rng
                        )
                    )
                }

                // Fill squad to 18 players
                val usedPositions = clubPlayers.groupingBy { it.group }.eachCount().toMutableMap()
                for ((pos, grp) in rosterTemplate) {
                    if (clubPlayers.size >= 18) break
                    val currentCount = usedPositions[grp] ?: 0
                    val maxNeeded = when (grp) {
                        PositionGroup.GK -> 2
                        PositionGroup.DEF -> 6
                        PositionGroup.MID -> 5
                        PositionGroup.FWD -> 5
                    }
                    if (currentCount >= maxNeeded) continue

                    val age = rng.nextInt(18, 33)
                    val variance = rng.nextInt(-6, 5)
                    val ovr = (seed.prestige - 6 + variance).coerceIn(58, 86)
                    val pot = (ovr + (if (age <= 22) rng.nextInt(5, 13) else rng.nextInt(0, 4))).coerceIn(ovr, 94)
                    val nat = if (rng.nextFloat() < 0.68f) country else extraNationalities.random(rng)
                    val fName = firstNamesByCountry[country]!!.random(rng)
                    val lName = lastNamesByCountry[country]!!.random(rng)

                    clubPlayers.add(
                        buildPlayer(
                            id = "p_${playerCounter++}",
                            name = "$fName $lName",
                            age = age,
                            nat = nat,
                            pos = pos,
                            group = grp,
                            ovr = ovr,
                            pot = pot,
                            clubId = seed.id,
                            rng = rng
                        )
                    )
                    usedPositions[grp] = currentCount + 1
                }

                players.addAll(clubPlayers)

                val formation = listOf(Formation.F433, Formation.F4231, Formation.F442, Formation.F352).random(rng)
                val startingIds = pickBestStartingXI(clubPlayers, formation)
                val objective = when {
                    seed.prestige >= 87 -> "Juara Liga"
                    seed.prestige >= 81 -> "Zona Eropa (Top 4)"
                    seed.prestige >= 76 -> "Papan Atas / Tengah"
                    leagueId in listOf("championship", "laliga2", "serieb") && seed.prestige >= 71 -> "Promosi ke Divisi 1"
                    leagueId in listOf("championship", "laliga2", "serieb") -> "Papan Tengah"
                    else -> "Hindari Degradasi"
                }

                val wageBudgetK = ((clubPlayers.sumOf { it.wageK }) * 1.15).roundToInt().coerceAtLeast(150)

                clubs.add(
                    Club(
                        id = seed.id,
                        name = seed.name,
                        shortName = seed.short,
                        country = country,
                        leagueId = leagueId,
                        primaryColorHex = seed.primary,
                        secondaryColorHex = seed.secondary,
                        prestige = seed.prestige,
                        stadiumName = seed.stadium,
                        stadiumCapacity = seed.capacity,
                        balanceM = seed.budgetM * 2.1,
                        transferBudgetM = seed.budgetM,
                        wageBudgetK = wageBudgetK,
                        sponsorIncomePerMonthM = (seed.prestige * seed.prestige) / 900.0,
                        boardObjective = objective,
                        tactic = TacticConfig(formation = formation, startingIds = startingIds)
                    )
                )
            }
        }

        // Add 25 Free Agents for realistic market opportunities
        val freeAgentTemplates = listOf(
            "GK" to PositionGroup.GK, "CB" to PositionGroup.DEF, "LB" to PositionGroup.DEF,
            "RB" to PositionGroup.DEF, "CDM" to PositionGroup.MID, "CM" to PositionGroup.MID,
            "CAM" to PositionGroup.MID, "LW" to PositionGroup.FWD, "RW" to PositionGroup.FWD, "ST" to PositionGroup.FWD
        )
        repeat(25) {
            val (pos, grp) = freeAgentTemplates.random(rng)
            val country = listOf("England", "Spain", "Italy").random(rng)
            val age = rng.nextInt(20, 34)
            val ovr = rng.nextInt(66, 82)
            val pot = (ovr + rng.nextInt(1, 8)).coerceAtMost(90)
            val name = "${firstNamesByCountry[country]!!.random(rng)} ${lastNamesByCountry[country]!!.random(rng)}"
            players.add(
                buildPlayer(
                    id = "p_${playerCounter++}",
                    name = name,
                    age = age,
                    nat = extraNationalities.random(rng),
                    pos = pos,
                    group = grp,
                    ovr = ovr,
                    pot = pot,
                    clubId = null,
                    rng = rng
                ).copy(contractYears = 0, isTransferListed = true)
            )
        }

        return Triple(leagues, clubs, players)
    }

    fun pickBestStartingXI(clubPlayers: List<Player>, formation: Formation): List<String> {
        val available = clubPlayers.sortedByDescending { it.overall }.toMutableList()
        val chosen = mutableListOf<String>()
        for (slotGroup in formation.slots) {
            val match = available.firstOrNull { it.group == slotGroup && it.id !in chosen }
                ?: available.firstOrNull { it.id !in chosen }
            if (match != null) {
                chosen.add(match.id)
            }
        }
        return chosen
    }

    private fun buildPlayer(
        id: String,
        name: String,
        age: Int,
        nat: String,
        pos: String,
        group: PositionGroup,
        ovr: Int,
        pot: Int,
        clubId: String?,
        rng: Random
    ): Player {
        val att = when (group) {
            PositionGroup.FWD -> (ovr + rng.nextInt(1, 6)).coerceIn(45, 97)
            PositionGroup.MID -> (ovr + rng.nextInt(-6, 4)).coerceIn(40, 92)
            PositionGroup.DEF -> (ovr - rng.nextInt(10, 22)).coerceIn(30, 80)
            PositionGroup.GK -> rng.nextInt(20, 40)
        }
        val def = when (group) {
            PositionGroup.DEF -> (ovr + rng.nextInt(1, 6)).coerceIn(45, 96)
            PositionGroup.MID -> (ovr + rng.nextInt(-10, 4)).coerceIn(38, 90)
            PositionGroup.FWD -> (ovr - rng.nextInt(15, 28)).coerceIn(25, 70)
            PositionGroup.GK -> rng.nextInt(30, 50)
        }
        val pas = when (group) {
            PositionGroup.MID -> (ovr + rng.nextInt(2, 6)).coerceIn(50, 97)
            PositionGroup.FWD -> (ovr + rng.nextInt(-5, 3)).coerceIn(45, 92)
            PositionGroup.DEF -> (ovr + rng.nextInt(-8, 2)).coerceIn(40, 88)
            PositionGroup.GK -> (ovr - rng.nextInt(10, 20)).coerceIn(35, 80)
        }
        val pace = (ovr + rng.nextInt(-8, 8) - if (age > 31) (age - 31) * 2 else 0).coerceIn(45, 97)
        val sta = (ovr + rng.nextInt(-6, 8) - if (age > 32) (age - 32) * 2 else 0).coerceIn(50, 96)
        val gk = if (group == PositionGroup.GK) (ovr + rng.nextInt(1, 5)).coerceIn(50, 96) else rng.nextInt(15, 30)

        val ageFactor = when {
            age <= 21 -> 1.45
            age <= 25 -> 1.25
            age <= 29 -> 1.0
            age <= 32 -> 0.72
            else -> 0.40
        }
        val rawValue = Math.pow((ovr - 52).coerceAtLeast(4).toDouble(), 2.15) * 0.055 * ageFactor
        val valueM = (rawValue * 10).roundToInt() / 10.0
        val wageK = ((ovr - 50).coerceAtLeast(5) * (ovr - 45).coerceAtLeast(5) / 8.5).roundToInt().coerceAtLeast(8)

        return Player(
            id = id,
            name = name,
            age = age,
            nationality = nat,
            position = pos,
            group = group,
            overall = ovr,
            potential = pot.coerceAtLeast(ovr),
            attacking = att,
            passing = pas,
            defending = def,
            pace = pace,
            stamina = sta,
            goalkeeping = gk,
            clubId = clubId,
            marketValueM = valueM.coerceAtLeast(0.5),
            wageK = wageK,
            contractYears = rng.nextInt(1, 5),
            morale = rng.nextInt(72, 92),
            fitness = rng.nextInt(88, 100)
        )
    }
}
