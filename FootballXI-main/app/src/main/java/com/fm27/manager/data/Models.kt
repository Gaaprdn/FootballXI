package com.fm27.manager.data

enum class PositionGroup { GK, DEF, MID, FWD }

enum class Mentality(val label: String, val attackMod: Float, val defenseMod: Float) {
    DEFENSIVE("Bertahan", 0.78f, 1.24f),
    CAUTIOUS("Hati-hati", 0.90f, 1.12f),
    BALANCED("Seimbang", 1.00f, 1.00f),
    POSITIVE("Positif", 1.12f, 0.92f),
    ATTACKING("Menyerang", 1.26f, 0.80f)
}

enum class PressingIntensity(val label: String, val staminaCost: Float, val defenseMod: Float) {
    LOW("Rendah", 0.85f, 0.94f),
    STANDARD("Standar", 1.0f, 1.0f),
    HIGH("Tinggi (Gegenpress)", 1.25f, 1.10f)
}

enum class PassingStyle(val label: String, val possessionMod: Float, val counterMod: Float) {
    SHORT("Pendek (Tiki-Taka)", 1.12f, 0.92f),
    MIXED("Campuran", 1.0f, 1.0f),
    DIRECT("Langsung (Direct)", 0.90f, 1.14f)
}

enum class TrainingFocus(val label: String, val desc: String) {
    BALANCED("Seimbang", "Pengembangan merata untuk semua pemain"),
    ATTACK("Menyerang", "+Finishing & Kreativitas penyerang"),
    DEFENSE("Bertahan", "+Tackling, Positioning & Kiper"),
    TACTICAL("Taktik", "+Passing, Visi & Kekompakan tim"),
    FITNESS("Fisik", "+Stamina, Kecepatan & Pemulihan cedera")
}

enum class Formation(
    val code: String,
    val label: String,
    val slots: List<PositionGroup>,
    /** Normalized pitch coordinates (x: 0..1 left-right, y: 0..1 top-bottom attacking upward) */
    val coords: List<Pair<Float, Float>>
) {
    F433(
        "4-3-3", "4-3-3 Menyerang",
        listOf(
            PositionGroup.GK,
            PositionGroup.DEF, PositionGroup.DEF, PositionGroup.DEF, PositionGroup.DEF,
            PositionGroup.MID, PositionGroup.MID, PositionGroup.MID,
            PositionGroup.FWD, PositionGroup.FWD, PositionGroup.FWD
        ),
        listOf(
            0.50f to 0.91f,
            0.14f to 0.72f, 0.38f to 0.76f, 0.62f to 0.76f, 0.86f to 0.72f,
            0.25f to 0.50f, 0.50f to 0.55f, 0.75f to 0.50f,
            0.18f to 0.25f, 0.50f to 0.18f, 0.82f to 0.25f
        )
    ),
    F4231(
        "4-2-3-1", "4-2-3-1 Modern",
        listOf(
            PositionGroup.GK,
            PositionGroup.DEF, PositionGroup.DEF, PositionGroup.DEF, PositionGroup.DEF,
            PositionGroup.MID, PositionGroup.MID,
            PositionGroup.MID, PositionGroup.MID, PositionGroup.MID,
            PositionGroup.FWD
        ),
        listOf(
            0.50f to 0.91f,
            0.14f to 0.73f, 0.38f to 0.77f, 0.62f to 0.77f, 0.86f to 0.73f,
            0.35f to 0.57f, 0.65f to 0.57f,
            0.18f to 0.37f, 0.50f to 0.34f, 0.82f to 0.37f,
            0.50f to 0.17f
        )
    ),
    F442(
        "4-4-2", "4-4-2 Klasik",
        listOf(
            PositionGroup.GK,
            PositionGroup.DEF, PositionGroup.DEF, PositionGroup.DEF, PositionGroup.DEF,
            PositionGroup.MID, PositionGroup.MID, PositionGroup.MID, PositionGroup.MID,
            PositionGroup.FWD, PositionGroup.FWD
        ),
        listOf(
            0.50f to 0.91f,
            0.14f to 0.73f, 0.38f to 0.76f, 0.62f to 0.76f, 0.86f to 0.73f,
            0.15f to 0.47f, 0.38f to 0.50f, 0.62f to 0.50f, 0.85f to 0.47f,
            0.35f to 0.21f, 0.65f to 0.21f
        )
    ),
    F352(
        "3-5-2", "3-5-2 Penguasaan",
        listOf(
            PositionGroup.GK,
            PositionGroup.DEF, PositionGroup.DEF, PositionGroup.DEF,
            PositionGroup.MID, PositionGroup.MID, PositionGroup.MID, PositionGroup.MID, PositionGroup.MID,
            PositionGroup.FWD, PositionGroup.FWD
        ),
        listOf(
            0.50f to 0.91f,
            0.26f to 0.76f, 0.50f to 0.79f, 0.74f to 0.76f,
            0.11f to 0.49f, 0.33f to 0.53f, 0.50f to 0.44f, 0.67f to 0.53f, 0.89f to 0.49f,
            0.35f to 0.20f, 0.65f to 0.20f
        )
    ),
    F532(
        "5-3-2", "5-3-2 Solid",
        listOf(
            PositionGroup.GK,
            PositionGroup.DEF, PositionGroup.DEF, PositionGroup.DEF, PositionGroup.DEF, PositionGroup.DEF,
            PositionGroup.MID, PositionGroup.MID, PositionGroup.MID,
            PositionGroup.FWD, PositionGroup.FWD
        ),
        listOf(
            0.50f to 0.91f,
            0.11f to 0.69f, 0.30f to 0.76f, 0.50f to 0.79f, 0.70f to 0.76f, 0.89f to 0.69f,
            0.27f to 0.49f, 0.50f to 0.52f, 0.73f to 0.49f,
            0.36f to 0.21f, 0.64f to 0.21f
        )
    )
}

data class Player(
    val id: String,
    val name: String,
    val age: Int,
    val nationality: String,
    val position: String, // GK, CB, LB, RB, CM, CDM, CAM, LW, RW, ST
    val group: PositionGroup,
    val overall: Int,
    val potential: Int,
    val attacking: Int,
    val passing: Int,
    val defending: Int,
    val pace: Int,
    val stamina: Int,
    val goalkeeping: Int,
    val clubId: String?, // null = free agent
    val marketValueM: Double, // in millions EUR
    val wageK: Int, // weekly wage in thousands EUR
    val contractYears: Int = 3,
    val morale: Int = 80, // 0..100
    val fitness: Int = 95, // 0..100
    val injuryWeeks: Int = 0,
    val isTransferListed: Boolean = false,
    val isScouted: Boolean = false,
    val isYouth: Boolean = false,
    // Season stats
    val seasonAppearances: Int = 0,
    val seasonGoals: Int = 0,
    val seasonAssists: Int = 0,
    val seasonCleanSheets: Int = 0,
    val seasonRatingSum: Float = 0f,
    val seasonYellowCards: Int = 0,
    val seasonRedCards: Int = 0,
    // Career stats (since league started)
    val careerGoals: Int = 0,
    val careerAssists: Int = 0,
    val careerAppearances: Int = 0,
    val careerCleanSheets: Int = 0
) {
    val avgRating: Float
        get() = if (seasonAppearances > 0) seasonRatingSum / seasonAppearances else 0f
}

data class TacticConfig(
    val formation: Formation = Formation.F433,
    val mentality: Mentality = Mentality.BALANCED,
    val pressing: PressingIntensity = PressingIntensity.STANDARD,
    val passingStyle: PassingStyle = PassingStyle.MIXED,
    val startingIds: List<String> = emptyList()
)

data class FinanceEntry(
    val week: Int,
    val seasonLabel: String,
    val description: String,
    val amountM: Double
)

data class Club(
    val id: String,
    val name: String,
    val shortName: String,
    val country: String,
    val leagueId: String,
    val primaryColorHex: String,
    val secondaryColorHex: String,
    val prestige: Int, // 1..100
    val stadiumName: String,
    val stadiumCapacity: Int,
    val balanceM: Double,
    val transferBudgetM: Double,
    val wageBudgetK: Int,
    val sponsorIncomePerMonthM: Double,
    val boardObjective: String,
    val boardConfidence: Int = 75, // 0..100
    val trainingFocus: TrainingFocus = TrainingFocus.BALANCED,
    val tactic: TacticConfig = TacticConfig(),
    // League standing stats for current season
    val played: Int = 0,
    val won: Int = 0,
    val drawn: Int = 0,
    val lost: Int = 0,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0,
    val form: List<String> = emptyList() // last 5: "W", "D", "L"
) {
    val points: Int get() = won * 3 + drawn
    val goalDifference: Int get() = goalsFor - goalsAgainst
}

data class League(
    val id: String,
    val name: String,
    val shortName: String,
    val country: String,
    val tier: Int, // 1 or 2
    val promotionSpots: Int,
    val relegationSpots: Int,
    val pairedLeagueId: String, // Tier 1 <-> Tier 2
    val prizeMoneyM: Double
)

data class Fixture(
    val id: String,
    val leagueId: String,
    val seasonNumber: Int,
    val matchday: Int,
    val homeClubId: String,
    val awayClubId: String,
    val played: Boolean = false,
    val homeGoals: Int = 0,
    val awayGoals: Int = 0,
    val homePossession: Int = 50,
    val homeShots: Int = 0,
    val awayShots: Int = 0,
    val scorers: List<String> = emptyList()
)

data class NewsItem(
    val id: String,
    val week: Int,
    val seasonLabel: String,
    val title: String,
    val body: String,
    val category: String // "MATCH", "TRANSFER", "BOARD", "ACADEMY", "RECORD", "SEASON"
)

data class TransferRecord(
    val id: String,
    val seasonLabel: String,
    val week: Int,
    val playerName: String,
    val fromClub: String,
    val toClub: String,
    val feeM: Double
)

data class SeasonLeagueHistory(
    val seasonNumber: Int,
    val seasonLabel: String,
    val leagueId: String,
    val leagueName: String,
    val championClubId: String,
    val championClubName: String,
    val championPoints: Int,
    val runnerUpClubName: String,
    val topScorerName: String,
    val topScorerClub: String,
    val topScorerGoals: Int,
    val topAssistName: String,
    val topAssistClub: String,
    val topAssists: Int,
    val goldenGloveName: String,
    val goldenGloveClub: String,
    val cleanSheets: Int,
    val promotedClubs: List<String> = emptyList(),
    val relegatedClubs: List<String> = emptyList()
)

data class TrophyRecord(
    val seasonLabel: String,
    val title: String,
    val clubName: String
)

data class AllTimeRecords(
    val mostPointsInSeason: Int = 0,
    val mostPointsClub: String = "-",
    val mostPointsSeason: String = "-",
    val mostGoalsInSeasonPlayer: Int = 0,
    val mostGoalsPlayerName: String = "-",
    val mostGoalsPlayerSeason: String = "-",
    val biggestTransferM: Double = 0.0,
    val biggestTransferPlayer: String = "-",
    val biggestTransferSeason: String = "-",
    val allTimeTopScorerGoals: Int = 0,
    val allTimeTopScorerName: String = "-",
    val allTimeTopScorerClub: String = "-"
)

data class ManagerProfile(
    val name: String = "Manajer",
    val nationality: String = "Indonesia",
    val reputation: Int = 55,
    val gamesManaged: Int = 0,
    val wins: Int = 0,
    val draws: Int = 0,
    val losses: Int = 0,
    val goalsScored: Int = 0,
    val goalsConceded: Int = 0,
    val trophies: List<TrophyRecord> = emptyList()
)

data class CareerSave(
    val version: Int = 1,
    val manager: ManagerProfile,
    val userClubId: String,
    val seasonNumber: Int = 1,
    val currentWeek: Int = 1,
    val totalWeeks: Int = 38,
    val leagues: List<League>,
    val clubs: List<Club>,
    val players: List<Player>,
    val fixtures: List<Fixture>,
    val news: List<NewsItem> = emptyList(),
    val transferHistory: List<TransferRecord> = emptyList(),
    val leagueHistory: List<SeasonLeagueHistory> = emptyList(),
    val allTimeRecords: AllTimeRecords = AllTimeRecords(),
    val financeLedger: List<FinanceEntry> = emptyList(),
    val shortlistPlayerIds: List<String> = emptyList(),
    val seasonEnded: Boolean = false
) {
    val seasonLabel: String
        get() {
            val startYear = 2025 + seasonNumber
            return "$startYear/${(startYear + 1).toString().takeLast(2)}"
        }

    val userClub: Club?
        get() = clubs.find { it.id == userClubId }

    val userLeague: League?
        get() {
            val club = userClub ?: return null
            return leagues.find { it.id == club.leagueId }
        }
}

// Live 2D Match Engine Models
data class PitchDot(
    val playerId: String,
    val label: String,
    val isHome: Boolean,
    val isGoalkeeper: Boolean,
    val x: Float, // 0..1
    val y: Float  // 0..1
)

data class MatchEvent(
    val minute: Int,
    val type: String, // "GOAL", "YELLOW", "RED", "SUB", "CHANCE", "SAVE", "INJURY", "INFO", "FULLTIME"
    val text: String,
    val isHome: Boolean? = null,
    val tag: String? = null,
    val playerName: String? = null,
    val playerNumber: Int? = null
)

data class LiveMatchState(
    val fixtureId: String,
    val homeClubId: String,
    val awayClubId: String,
    val homeName: String,
    val awayName: String,
    val homeShort: String,
    val awayShort: String,
    val homeColorHex: String,
    val awayColorHex: String,
    val isUserHome: Boolean,
    val minute: Int = 0,
    val homeGoals: Int = 0,
    val awayGoals: Int = 0,
    val homeShots: Int = 0,
    val awayShots: Int = 0,
    val homeShotsOnTarget: Int = 0,
    val awayShotsOnTarget: Int = 0,
    val homePossessionTicks: Int = 1,
    val awayPossessionTicks: Int = 1,
    val homeCorners: Int = 0,
    val awayCorners: Int = 0,
    val homeFouls: Int = 0,
    val awayFouls: Int = 0,
    val homeLineup: List<String> = emptyList(),
    val awayLineup: List<String> = emptyList(),
    val userSubsUsed: Int = 0,
    val maxSubs: Int = 5,
    val userMentality: Mentality = Mentality.BALANCED,
    val activeShout: String? = null,
    val shoutBoostMinutes: Int = 0,
    val ballX: Float = 0.5f,
    val ballY: Float = 0.5f,
    val dots: List<PitchDot> = emptyList(),
    val events: List<MatchEvent> = emptyList(),
    val scorers: List<String> = emptyList(),
    val playerGoals: Map<String, Int> = emptyMap(),
    val playerAssists: Map<String, Int> = emptyMap(),
    val playerYellows: Map<String, Int> = emptyMap(),
    val playerReds: Map<String, Int> = emptyMap(),
    val playerRatings: Map<String, Float> = emptyMap(),
    val finished: Boolean = false,
    val momentumHistory: List<Int> = emptyList(),
    val lastGoalScorer: String? = null,
    val lastGoalClubName: String? = null,
    val lastGoalClubId: String? = null,
    val lastGoalIsHome: Boolean? = null,
    val lastGoalMinute: Int = 0,
    val lastGoalNumber: Int = 9,
    val lastTacticToast: String? = null,
    val lastTacticToastMinutes: Int = 0,
    val lastAttackHome: Boolean? = null
) {
    val homePossessionPct: Int
        get() {
            val total = (homePossessionTicks + awayPossessionTicks).coerceAtLeast(1)
            return ((homePossessionTicks * 100f) / total).toInt().coerceIn(25, 75)
        }
    val awayPossessionPct: Int get() = 100 - homePossessionPct
}
