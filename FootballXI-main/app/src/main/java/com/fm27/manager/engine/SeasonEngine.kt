package com.fm27.manager.engine

import com.fm27.manager.data.*
import kotlin.math.roundToInt
import kotlin.random.Random

object SeasonEngine {

    /** Applies match results (user or AI) to clubs, players, fixtures, manager stats, and records */
    fun applyResults(save: CareerSave, summaries: List<MatchResultSummary>): CareerSave {
        val fixtureMap = summaries.associateBy { it.fixture.id }
        val clubMap = save.clubs.associateBy { it.id }.toMutableMap()
        val playerMap = save.players.associateBy { it.id }.toMutableMap()
        var manager = save.manager
        val ledgerAdditions = mutableListOf<FinanceEntry>()

        for (s in summaries) {
            val fx = s.fixture
            val home = clubMap[fx.homeClubId] ?: continue
            val away = clubMap[fx.awayClubId] ?: continue

            val homeWin = fx.homeGoals > fx.awayGoals
            val draw = fx.homeGoals == fx.awayGoals
            val awayWin = fx.awayGoals > fx.homeGoals

            clubMap[home.id] = home.copy(
                played = home.played + 1,
                won = home.won + if (homeWin) 1 else 0,
                drawn = home.drawn + if (draw) 1 else 0,
                lost = home.lost + if (awayWin) 1 else 0,
                goalsFor = home.goalsFor + fx.homeGoals,
                goalsAgainst = home.goalsAgainst + fx.awayGoals,
                form = (home.form + if (homeWin) "W" else if (draw) "D" else "L").takeLast(5),
                balanceM = if (home.id == save.userClubId) home.balanceM + (home.stadiumCapacity * 0.000045) else home.balanceM,
                boardConfidence = if (home.id == save.userClubId) {
                    (home.boardConfidence + if (homeWin) 3 else if (awayWin) -3 else 0).coerceIn(15, 100)
                } else home.boardConfidence
            )
            clubMap[away.id] = away.copy(
                played = away.played + 1,
                won = away.won + if (awayWin) 1 else 0,
                drawn = away.drawn + if (draw) 1 else 0,
                lost = away.lost + if (homeWin) 1 else 0,
                goalsFor = away.goalsFor + fx.awayGoals,
                goalsAgainst = away.goalsAgainst + fx.homeGoals,
                form = (away.form + if (awayWin) "W" else if (draw) "D" else "L").takeLast(5),
                boardConfidence = if (away.id == save.userClubId) {
                    (away.boardConfidence + if (awayWin) 4 else if (homeWin) -2 else 1).coerceIn(15, 100)
                } else away.boardConfidence
            )

            // Manager profile stats
            if (home.id == save.userClubId || away.id == save.userClubId) {
                val isHome = home.id == save.userClubId
                val gf = if (isHome) fx.homeGoals else fx.awayGoals
                val ga = if (isHome) fx.awayGoals else fx.homeGoals
                manager = manager.copy(
                    gamesManaged = manager.gamesManaged + 1,
                    wins = manager.wins + if (gf > ga) 1 else 0,
                    draws = manager.draws + if (gf == ga) 1 else 0,
                    losses = manager.losses + if (gf < ga) 1 else 0,
                    goalsScored = manager.goalsScored + gf,
                    goalsConceded = manager.goalsConceded + ga
                )
                if (isHome) {
                    val ticketM = ((home.stadiumCapacity * 0.000045) * 100).roundToInt() / 100.0
                    ledgerAdditions.add(
                        FinanceEntry(save.currentWeek, save.seasonLabel, "Tiket pertandingan vs ${away.shortName}", ticketM)
                    )
                }
            }

            // Update players in both lineups
            val homeCS = fx.awayGoals == 0
            val awayCS = fx.homeGoals == 0
            for (pid in s.homeLineup) {
                val p = playerMap[pid] ?: continue
                val g = s.playerGoals[pid] ?: 0
                val a = s.playerAssists[pid] ?: 0
                val y = s.playerYellows[pid] ?: 0
                val r = s.playerReds[pid] ?: 0
                val rt = s.playerRatings[pid] ?: 6.5f
                val cs = if (homeCS && p.group == PositionGroup.GK) 1 else 0
                playerMap[pid] = p.copy(
                    seasonAppearances = p.seasonAppearances + 1,
                    seasonGoals = p.seasonGoals + g,
                    seasonAssists = p.seasonAssists + a,
                    seasonCleanSheets = p.seasonCleanSheets + cs,
                    seasonYellowCards = p.seasonYellowCards + y,
                    seasonRedCards = p.seasonRedCards + r,
                    seasonRatingSum = p.seasonRatingSum + rt,
                    careerAppearances = p.careerAppearances + 1,
                    careerGoals = p.careerGoals + g,
                    careerAssists = p.careerAssists + a,
                    careerCleanSheets = p.careerCleanSheets + cs,
                    fitness = (p.fitness - Random.nextInt(4, 9)).coerceIn(60, 100)
                )
            }
            for (pid in s.awayLineup) {
                val p = playerMap[pid] ?: continue
                val g = s.playerGoals[pid] ?: 0
                val a = s.playerAssists[pid] ?: 0
                val y = s.playerYellows[pid] ?: 0
                val r = s.playerReds[pid] ?: 0
                val rt = s.playerRatings[pid] ?: 6.5f
                val cs = if (awayCS && p.group == PositionGroup.GK) 1 else 0
                playerMap[pid] = p.copy(
                    seasonAppearances = p.seasonAppearances + 1,
                    seasonGoals = p.seasonGoals + g,
                    seasonAssists = p.seasonAssists + a,
                    seasonCleanSheets = p.seasonCleanSheets + cs,
                    seasonYellowCards = p.seasonYellowCards + y,
                    seasonRedCards = p.seasonRedCards + r,
                    seasonRatingSum = p.seasonRatingSum + rt,
                    careerAppearances = p.careerAppearances + 1,
                    careerGoals = p.careerGoals + g,
                    careerAssists = p.careerAssists + a,
                    careerCleanSheets = p.careerCleanSheets + cs,
                    fitness = (p.fitness - Random.nextInt(4, 9)).coerceIn(60, 100)
                )
            }
        }

        // Update all-time top scorer record live
        var records = save.allTimeRecords
        val topCareer = playerMap.values.maxByOrNull { it.careerGoals }
        if (topCareer != null && topCareer.careerGoals > records.allTimeTopScorerGoals) {
            val clubShort = clubMap[topCareer.clubId]?.shortName ?: "-"
            records = records.copy(
                allTimeTopScorerGoals = topCareer.careerGoals,
                allTimeTopScorerName = topCareer.name,
                allTimeTopScorerClub = clubShort
            )
        }

        val updatedFixtures = save.fixtures.map { fx -> fixtureMap[fx.id]?.fixture ?: fx }

        return save.copy(
            manager = manager,
            clubs = clubMap.values.toList(),
            players = playerMap.values.toList(),
            fixtures = updatedFixtures,
            allTimeRecords = records,
            financeLedger = (ledgerAdditions + save.financeLedger).take(40)
        )
    }

    /** Advances week by 1: simulates all unplayed fixtures in current week, applies training & fitness recovery */
    fun advanceWeek(save: CareerSave, skipUserMatch: Boolean = false): CareerSave {
        val currentWeekFixtures = save.fixtures.filter { it.matchday == save.currentWeek && !it.played }
        val toSimulate = if (skipUserMatch) {
            currentWeekFixtures
        } else {
            currentWeekFixtures.filter { it.homeClubId != save.userClubId && it.awayClubId != save.userClubId }
        }

        val summaries = toSimulate.mapNotNull { fx ->
            val home = save.clubs.find { it.id == fx.homeClubId } ?: return@mapNotNull null
            val away = save.clubs.find { it.id == fx.awayClubId } ?: return@mapNotNull null
            MatchEngine.simulateQuickFixture(fx, home, away, save.players)
        }

        var updated = applyResults(save, summaries)

        // Apply weekly training focus & fitness recovery for all players
        val userClub = updated.userClub
        val focus = userClub?.trainingFocus ?: TrainingFocus.BALANCED
        val trainedPlayers = updated.players.map { p ->
            val isUser = p.clubId == updated.userClubId
            val recover = if (isUser && focus == TrainingFocus.FITNESS) 14 else 9
            val newFitness = (p.fitness + recover).coerceAtMost(100)
            val newInjury = (p.injuryWeeks - 1).coerceAtLeast(0)
            var newOvr = p.overall
            var newAtt = p.attacking
            var newDef = p.defending
            var newPas = p.passing
            var newSta = p.stamina

            if (p.age <= 24 && p.overall < p.potential && Random.nextFloat() < 0.08f) {
                newOvr = (newOvr + 1).coerceAtMost(p.potential)
                when (if (isUser) focus else TrainingFocus.BALANCED) {
                    TrainingFocus.ATTACK -> newAtt = (newAtt + 1).coerceAtMost(99)
                    TrainingFocus.DEFENSE -> newDef = (newDef + 1).coerceAtMost(99)
                    TrainingFocus.TACTICAL -> newPas = (newPas + 1).coerceAtMost(99)
                    TrainingFocus.FITNESS -> newSta = (newSta + 1).coerceAtMost(99)
                    TrainingFocus.BALANCED -> newAtt = (newAtt + 1).coerceAtMost(99)
                }
            }

            p.copy(
                fitness = newFitness,
                injuryWeeks = newInjury,
                overall = newOvr,
                attacking = newAtt,
                defending = newDef,
                passing = newPas,
                stamina = newSta
            )
        }

        // Monthly sponsor income every 4 weeks
        val nextWeek = updated.currentWeek + 1
        var updatedClubs = updated.clubs
        var ledger = updated.financeLedger
        if (userClub != null && nextWeek % 4 == 0) {
            val sponsorM = (userClub.sponsorIncomePerMonthM * 10).roundToInt() / 10.0
            updatedClubs = updatedClubs.map { c ->
                if (c.id == userClub.id) {
                    c.copy(balanceM = c.balanceM + sponsorM, transferBudgetM = c.transferBudgetM + sponsorM * 0.4)
                } else c
            }
            ledger = (listOf(FinanceEntry(nextWeek, updated.seasonLabel, "Pendapatan Sponsor Bulanan", sponsorM)) + ledger).take(40)
        }

        val seasonEnded = nextWeek > updated.totalWeeks
        updated = updated.copy(
            currentWeek = if (seasonEnded) updated.totalWeeks else nextWeek,
            clubs = updatedClubs,
            players = trainedPlayers,
            financeLedger = ledger,
            seasonEnded = seasonEnded
        )

        return if (seasonEnded) {
            val endNews = NewsItem(
                id = "news_end_${updated.seasonNumber}",
                week = updated.currentWeek,
                seasonLabel = updated.seasonLabel,
                title = "Akhir Musim ${updated.seasonLabel}!",
                body = "Semua pertandingan selesai. Buka tab Sejarah atau tekan 'Mulai Musim Baru' untuk proses promosi, degradasi & arsip juara!",
                category = "SEASON"
            )
            updated.copy(news = (listOf(endNews) + updated.news).take(50))
        } else updated
    }

    /** End of Season: Archives Champions, Top Scorers, Assists, Clean Sheets, Promotion/Relegation, Youth Intake, and starts next season! */
    fun finishSeasonAndStartNext(save: CareerSave): CareerSave {
        val historyAdditions = mutableListOf<SeasonLeagueHistory>()
        val newsAdditions = mutableListOf<NewsItem>()
        var manager = save.manager
        var records = save.allTimeRecords
        val clubMap = save.clubs.associateBy { it.id }.toMutableMap()

        // Track promotion/relegation moves
        val leagueMoveMap = mutableMapOf<String, String>() // clubId -> newLeagueId

        for (league in save.leagues) {
            val standings = clubMap.values
                .filter { it.leagueId == league.id }
                .sortedWith(compareByDescending<Club> { it.points }.thenByDescending { it.goalDifference }.thenByDescending { it.goalsFor })
            if (standings.isEmpty()) continue

            val champion = standings.first()
            val runnerUp = standings.getOrNull(1) ?: champion

            val leagueClubIds = standings.map { it.id }.toSet()
            val leaguePlayers = save.players.filter { it.clubId in leagueClubIds }

            val topScorer = leaguePlayers.maxByOrNull { it.seasonGoals }
            val topAssist = leaguePlayers.maxByOrNull { it.seasonAssists }
            val goldenGlove = leaguePlayers.filter { it.group == PositionGroup.GK }.maxByOrNull { it.seasonCleanSheets }

            val promoted = if (league.promotionSpots > 0) {
                standings.take(league.promotionSpots)
            } else emptyList()
            val relegated = if (league.relegationSpots > 0) {
                standings.takeLast(league.relegationSpots)
            } else emptyList()

            for (p in promoted) leagueMoveMap[p.id] = league.pairedLeagueId
            for (r in relegated) leagueMoveMap[r.id] = league.pairedLeagueId

            historyAdditions.add(
                SeasonLeagueHistory(
                    seasonNumber = save.seasonNumber,
                    seasonLabel = save.seasonLabel,
                    leagueId = league.id,
                    leagueName = league.name,
                    championClubId = champion.id,
                    championClubName = champion.name,
                    championPoints = champion.points,
                    runnerUpClubName = runnerUp.name,
                    topScorerName = topScorer?.name ?: "-",
                    topScorerClub = clubMap[topScorer?.clubId]?.shortName ?: "-",
                    topScorerGoals = topScorer?.seasonGoals ?: 0,
                    topAssistName = topAssist?.name ?: "-",
                    topAssistClub = clubMap[topAssist?.clubId]?.shortName ?: "-",
                    topAssists = topAssist?.seasonAssists ?: 0,
                    goldenGloveName = goldenGlove?.name ?: "-",
                    goldenGloveClub = clubMap[goldenGlove?.clubId]?.shortName ?: "-",
                    cleanSheets = goldenGlove?.seasonCleanSheets ?: 0,
                    promotedClubs = promoted.map { it.name },
                    relegatedClubs = relegated.map { it.name }
                )
            )

            // Records check
            if (champion.points > records.mostPointsInSeason) {
                records = records.copy(
                    mostPointsInSeason = champion.points,
                    mostPointsClub = "${champion.name} (${league.shortName})",
                    mostPointsSeason = save.seasonLabel
                )
            }
            if ((topScorer?.seasonGoals ?: 0) > records.mostGoalsInSeasonPlayer) {
                records = records.copy(
                    mostGoalsInSeasonPlayer = topScorer!!.seasonGoals,
                    mostGoalsPlayerName = "${topScorer.name} (${clubMap[topScorer.clubId]?.shortName ?: "-"})",
                    mostGoalsPlayerSeason = save.seasonLabel
                )
            }

            // Manager trophy check
            if (champion.id == save.userClubId) {
                manager = manager.copy(
                    reputation = (manager.reputation + 8).coerceAtMost(99),
                    trophies = listOf(TrophyRecord(save.seasonLabel, "Juara ${league.name}", champion.name)) + manager.trophies
                )
                newsAdditions.add(
                    NewsItem(
                        id = "news_champ_${save.seasonNumber}_${league.id}",
                        week = 1,
                        seasonLabel = save.seasonLabel,
                        title = "JUARA ${league.name.uppercase()}!",
                        body = "Selamat! ${champion.name} resmi mengangkat trofi ${league.name} musim ${save.seasonLabel} dengan ${champion.points} poin!",
                        category = "RECORD"
                    )
                )
            }
        }

        // Apply promotion/relegation, prize money, and reset league tables
        val updatedClubs = clubMap.values.map { c ->
            val newLeagueId = leagueMoveMap[c.id] ?: c.leagueId
            val prize = if (c.id == save.userClubId) (save.leagues.find { it.id == c.leagueId }?.prizeMoneyM ?: 10.0) * 0.45 else 0.0
            c.copy(
                leagueId = newLeagueId,
                played = 0, won = 0, drawn = 0, lost = 0,
                goalsFor = 0, goalsAgainst = 0,
                form = emptyList(),
                transferBudgetM = c.transferBudgetM + prize + (c.prestige * 0.25),
                balanceM = c.balanceM + prize
            )
        }

        // Age players, handle development/decline, reset season stats
        val nextPlayers = save.players.map { p ->
            val newAge = p.age + 1
            val ovrDelta = when {
                newAge <= 23 && p.overall < p.potential -> Random.nextInt(1, 3)
                newAge <= 28 -> Random.nextInt(0, 2)
                newAge >= 32 -> -Random.nextInt(0, 2)
                else -> 0
            }
            val newOvr = (p.overall + ovrDelta).coerceIn(50, 97)
            p.copy(
                age = newAge,
                overall = newOvr,
                contractYears = (p.contractYears - 1).coerceAtLeast(1),
                fitness = 100,
                injuryWeeks = 0,
                seasonAppearances = 0,
                seasonGoals = 0,
                seasonAssists = 0,
                seasonCleanSheets = 0,
                seasonYellowCards = 0,
                seasonRedCards = 0,
                seasonRatingSum = 0f
            )
        }.toMutableList()

        // Youth Academy Intake (2 promising regens for user club!)
        val userClub = updatedClubs.find { it.id == save.userClubId }
        if (userClub != null) {
            val youthNames = listOf("Raka Pratama", "Bima Saputra", "Matteo Conti", "Lucas Silva", "Owen Brooks", "Iker Vega", "Noah Green", "Diego Ruiz")
            repeat(2) { idx ->
                val isFwd = idx == 0
                val ovr = (userClub.prestige - 16 + Random.nextInt(-3, 4)).coerceIn(60, 74)
                val pot = (ovr + Random.nextInt(12, 22)).coerceIn(76, 94)
                nextPlayers.add(
                    Player(
                        id = "youth_s${save.seasonNumber + 1}_${idx}_${System.currentTimeMillis() % 9999}",
                        name = youthNames.random(),
                        age = 17,
                        nationality = userClub.country,
                        position = if (isFwd) "ST" else "CM",
                        group = if (isFwd) PositionGroup.FWD else PositionGroup.MID,
                        overall = ovr,
                        potential = pot,
                        attacking = if (isFwd) ovr + 3 else ovr - 4,
                        passing = if (isFwd) ovr - 3 else ovr + 3,
                        defending = if (isFwd) 42 else ovr - 5,
                        pace = ovr + 6,
                        stamina = ovr + 4,
                        goalkeeping = 20,
                        clubId = userClub.id,
                        marketValueM = 2.5,
                        wageK = 6,
                        contractYears = 4,
                        isYouth = true,
                        isScouted = true
                    )
                )
            }
            newsAdditions.add(
                NewsItem(
                    id = "news_youth_${save.seasonNumber + 1}",
                    week = 1,
                    seasonLabel = "${2025 + save.seasonNumber + 1}/${(2026 + save.seasonNumber + 1).toString().takeLast(2)}",
                    title = "Youth Intake Akademi!",
                    body = "2 wonderkid baru usia 17 tahun lulus dari akademi dan siap promosi ke tim utama ${userClub.name}.",
                    category = "ACADEMY"
                )
            )
        }

        val nextSeasonNum = save.seasonNumber + 1
        val (newFixtures, totalWeeks) = ScheduleEngine.generateSeasonFixtures(save.leagues, updatedClubs, nextSeasonNum)

        return save.copy(
            manager = manager,
            seasonNumber = nextSeasonNum,
            currentWeek = 1,
            totalWeeks = totalWeeks,
            clubs = updatedClubs,
            players = nextPlayers,
            fixtures = newFixtures,
            leagueHistory = historyAdditions + save.leagueHistory,
            allTimeRecords = records,
            news = (newsAdditions + save.news).take(50),
            seasonEnded = false
        )
    }

    fun getLeagueStandings(save: CareerSave, leagueId: String): List<Club> {
        return save.clubs
            .filter { it.leagueId == leagueId }
            .sortedWith(
                compareByDescending<Club> { it.points }
                    .thenByDescending { it.goalDifference }
                    .thenByDescending { it.goalsFor }
                    .thenBy { it.name }
            )
    }
}
