package com.fm27.manager.engine

import com.fm27.manager.data.*
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object MatchEngine {

    fun createLiveMatch(
        fixture: Fixture,
        homeClub: Club,
        awayClub: Club,
        players: List<Player>,
        userClubId: String
    ): LiveMatchState {
        val homeRoster = resolveLineup(homeClub, players)
        val awayRoster = resolveLineup(awayClub, players)
        val isUserHome = homeClub.id == userClubId
        val userMentality = if (isUserHome) homeClub.tactic.mentality else awayClub.tactic.mentality

        val initialRatings = (homeRoster + awayRoster).associateWith { 6.5f }
        val dots = buildDots(homeClub, awayClub, homeRoster, awayRoster, players, 0.5f, 0.5f)

        return LiveMatchState(
            fixtureId = fixture.id,
            homeClubId = homeClub.id,
            awayClubId = awayClub.id,
            homeName = homeClub.name,
            awayName = awayClub.name,
            homeShort = homeClub.shortName,
            awayShort = awayClub.shortName,
            homeColorHex = homeClub.primaryColorHex,
            awayColorHex = awayClub.primaryColorHex,
            isUserHome = isUserHome,
            homeLineup = homeRoster,
            awayLineup = awayRoster,
            userMentality = userMentality,
            dots = dots,
            playerRatings = initialRatings,
            events = listOf(
                MatchEvent(0, "INFO", "Kick-off! ${homeClub.name} vs ${awayClub.name} di ${homeClub.stadiumName}.")
            )
        )
    }

    private fun resolveLineup(club: Club, players: List<Player>): List<String> {
        val squad = players.filter { it.clubId == club.id && it.injuryWeeks == 0 }
        val validSaved = club.tactic.startingIds.filter { id -> squad.any { it.id == id } }.toMutableList()
        if (validSaved.size < 11) {
            val extras = squad.filter { it.id !in validSaved }.sortedByDescending { it.overall }
            for (p in extras) {
                if (validSaved.size >= 11) break
                validSaved.add(p.id)
            }
        }
        return validSaved.take(11)
    }

    fun stepMinute(
        state: LiveMatchState,
        homeClub: Club,
        awayClub: Club,
        players: List<Player>
    ): LiveMatchState {
        if (state.finished) return state

        val nextMin = state.minute + 1
        val playerMap = players.associateBy { it.id }

        val homeXI = state.homeLineup.mapNotNull { playerMap[it] }
        val awayXI = state.awayLineup.mapNotNull { playerMap[it] }

        val homeAttBase = homeXI.filter { it.group != PositionGroup.GK }.map { (it.attacking + it.passing) / 2f }.average().takeIf { !it.isNaN() }?.toFloat() ?: 70f
        val awayAttBase = awayXI.filter { it.group != PositionGroup.GK }.map { (it.attacking + it.passing) / 2f }.average().takeIf { !it.isNaN() }?.toFloat() ?: 70f
        val homeDefBase = homeXI.map { (it.defending + if (it.group == PositionGroup.GK) it.goalkeeping else it.stamina) / 2f }.average().takeIf { !it.isNaN() }?.toFloat() ?: 70f
        val awayDefBase = awayXI.map { (it.defending + if (it.group == PositionGroup.GK) it.goalkeeping else it.stamina) / 2f }.average().takeIf { !it.isNaN() }?.toFloat() ?: 70f

        val homeMent = if (state.isUserHome) state.userMentality else homeClub.tactic.mentality
        val awayMent = if (!state.isUserHome) state.userMentality else awayClub.tactic.mentality

        val shoutBonus = if (state.shoutBoostMinutes > 0) 1.09f else 1.0f
        val homeShout = if (state.isUserHome) shoutBonus else 1.0f
        val awayShout = if (!state.isUserHome) shoutBonus else 1.0f

        // Home advantage + tactical modifiers
        val homeStr = (homeAttBase * 1.04f * homeMent.attackMod * homeClub.tactic.pressing.defenseMod * homeShout)
        val awayStr = (awayAttBase * awayMent.attackMod * awayClub.tactic.pressing.defenseMod * awayShout)
        val homePossChance = (homeStr * homeClub.tactic.passingStyle.possessionMod) /
            ((homeStr * homeClub.tactic.passingStyle.possessionMod) + (awayStr * awayClub.tactic.passingStyle.possessionMod))

        val homeHasBall = Random.nextFloat() < homePossChance
        var homePossTicks = state.homePossessionTicks
        var awayPossTicks = state.awayPossessionTicks
        if (homeHasBall) homePossTicks++ else awayPossTicks++

        var newBallX = (state.ballX + (Random.nextFloat() - 0.5f) * 0.28f).coerceIn(0.08f, 0.92f)
        var newBallY = if (homeHasBall) {
            (state.ballY - Random.nextFloat() * 0.16f + 0.04f).coerceIn(0.08f, 0.85f)
        } else {
            (state.ballY + Random.nextFloat() * 0.16f - 0.04f).coerceIn(0.15f, 0.92f)
        }

        var homeGoals = state.homeGoals
        var awayGoals = state.awayGoals
        var homeShots = state.homeShots
        var awayShots = state.awayShots
        var homeSOT = state.homeShotsOnTarget
        var awaySOT = state.awayShotsOnTarget
        var homeCorners = state.homeCorners
        var awayCorners = state.awayCorners
        var homeFouls = state.homeFouls
        var awayFouls = state.awayFouls

        val events = state.events.toMutableList()
        val scorers = state.scorers.toMutableList()
        val pGoals = state.playerGoals.toMutableMap()
        val pAssists = state.playerAssists.toMutableMap()
        val pYellows = state.playerYellows.toMutableMap()
        val pReds = state.playerReds.toMutableMap()
        val pRatings = state.playerRatings.toMutableMap()

        var lastGoalScorer = state.lastGoalScorer
        var lastGoalClubName = state.lastGoalClubName
        var lastGoalClubId = state.lastGoalClubId
        var lastGoalIsHome = state.lastGoalIsHome
        var lastGoalMinute = state.lastGoalMinute
        var lastGoalNumber = state.lastGoalNumber
        var lastTacticToast = state.lastTacticToast
        var lastTacticToastMinutes = (state.lastTacticToastMinutes - 1).coerceAtLeast(0)
        if (lastTacticToastMinutes == 0) lastTacticToast = null
        var lastAttackHome: Boolean? = homeHasBall

        var minuteMomentum = if (homeHasBall) Random.nextInt(14, 42) else -Random.nextInt(14, 42)

        // Attacking event chance per minute
        val shotChance = if (homeHasBall) 0.16f * homeMent.attackMod else 0.16f * awayMent.attackMod
        if (Random.nextFloat() < shotChance) {
            val attXI = if (homeHasBall) homeXI else awayXI
            val defXI = if (homeHasBall) awayXI else homeXI
            val attTeamName = if (homeHasBall) state.homeShort else state.awayShort
            val attClubFullName = if (homeHasBall) state.homeName else state.awayName
            val attClubId = if (homeHasBall) state.homeClubId else state.awayClubId
            val defKeeper = defXI.firstOrNull { it.group == PositionGroup.GK } ?: defXI.firstOrNull()

            val attForce = if (homeHasBall) homeStr else awayStr
            val defForce = (if (homeHasBall) awayDefBase * awayMent.defenseMod else homeDefBase * homeMent.defenseMod)

            val shooter = pickShooter(attXI)
            val shooterNum = shooter?.let { if (it.group == PositionGroup.GK) 1 else (abs(it.id.hashCode()) % 19) + 2 } ?: 9
            val assister = attXI.filter { it.id != shooter?.id && it.group != PositionGroup.GK }.randomOrNull()
            val attackTag = if (Random.nextFloat() < 0.45f) "SERANGAN BALIK" else "SERANGAN"

            if (homeHasBall) homeShots++ else awayShots++
            newBallX = Random.nextFloat() * 0.42f + 0.29f
            newBallY = if (homeHasBall) 0.10f else 0.90f
            minuteMomentum = if (homeHasBall) Random.nextInt(52, 84) else -Random.nextInt(52, 84)

            val onTargetProb = (0.40f + (attForce - defForce) / 140f).coerceIn(0.24f, 0.68f)
            if (Random.nextFloat() < onTargetProb) {
                if (homeHasBall) homeSOT++ else awaySOT++
                val goalProb = (0.31f + (attForce - defForce) / 130f).coerceIn(0.14f, 0.56f)
                if (Random.nextFloat() < goalProb && shooter != null) {
                    if (homeHasBall) homeGoals++ else awayGoals++
                    pGoals[shooter.id] = (pGoals[shooter.id] ?: 0) + 1
                    pRatings[shooter.id] = min(10.0f, (pRatings[shooter.id] ?: 6.5f) + 0.85f)
                    val goalMsg = if (assister != null && Random.nextFloat() < 0.78f) {
                        pAssists[assister.id] = (pAssists[assister.id] ?: 0) + 1
                        pRatings[assister.id] = min(10.0f, (pRatings[assister.id] ?: 6.5f) + 0.45f)
                        "Gol ${shooter.name}! (Assist: ${assister.name})"
                    } else {
                        "Gol ${shooter.name}! Tembakan keras merobek jala!"
                    }
                    events.add(
                        0,
                        MatchEvent(
                            minute = nextMin,
                            type = "GOAL",
                            text = goalMsg,
                            isHome = homeHasBall,
                            tag = attackTag,
                            playerName = shooter.name,
                            playerNumber = shooterNum
                        )
                    )
                    lastGoalScorer = shooter.name
                    lastGoalClubName = attClubFullName
                    lastGoalClubId = attClubId
                    lastGoalIsHome = homeHasBall
                    lastGoalMinute = nextMin
                    lastGoalNumber = shooterNum
                    minuteMomentum = if (homeHasBall) 100 else -100
                    scorers.add("$nextMin' ${shooter.name} ($attTeamName)")
                    newBallX = 0.5f
                    newBallY = 0.5f
                } else {
                    if (defKeeper != null) {
                        pRatings[defKeeper.id] = min(10.0f, (pRatings[defKeeper.id] ?: 6.5f) + 0.25f)
                    }
                    if (Random.nextFloat() < 0.42f) {
                        if (homeHasBall) homeCorners++ else awayCorners++
                    }
                    events.add(
                        0,
                        MatchEvent(
                            minute = nextMin,
                            type = "SAVE",
                            text = "${defKeeper?.name ?: "Kiper"} bereaksi terhadap tembakan dari ${shooter?.name ?: attTeamName} dan mencegah terjadinya gol.",
                            isHome = homeHasBall,
                            tag = attackTag,
                            playerName = shooter?.name,
                            playerNumber = shooterNum
                        )
                    )
                    minuteMomentum = if (homeHasBall) 78 else -78
                }
            } else if (Random.nextFloat() < 0.48f) {
                val eventText = if (assister != null && shooter != null) {
                    "${assister.name.substringAfterLast(" ")} memberi umpan terobosan ke ${shooter.name}"
                } else {
                    "Sepakan ${shooter?.name ?: attTeamName} melebar tipis dari gawang."
                }
                events.add(
                    0,
                    MatchEvent(
                        minute = nextMin,
                        type = "CHANCE",
                        text = eventText,
                        isHome = homeHasBall,
                        tag = attackTag,
                        playerName = shooter?.name,
                        playerNumber = shooterNum
                    )
                )
            }
        }

        // Occasional opponent tactical toast matching broadcast overlay
        if (lastTacticToast == null && Random.nextFloat() < 0.06f) {
            val tactics = listOf("JEBAKAN OFFSIDE", "PRESSING TINGGI", "SERANGAN BALIK", "GARIS PERTAHANAN TINGGI")
            lastTacticToast = tactics.random()
            lastTacticToastMinutes = 5
        }

        // Fouls & cards
        if (Random.nextFloat() < 0.085f) {
            val isHomeFoul = Random.nextBoolean()
            if (isHomeFoul) homeFouls++ else awayFouls++
            val fouler = (if (isHomeFoul) homeXI else awayXI).filter { it.group != PositionGroup.GK }.randomOrNull()
            val fNum = fouler?.let { (abs(it.id.hashCode()) % 19) + 2 }
            if (fouler != null && Random.nextFloat() < 0.30f) {
                val yellows = (pYellows[fouler.id] ?: 0) + 1
                pYellows[fouler.id] = yellows
                pRatings[fouler.id] = max(4.5f, (pRatings[fouler.id] ?: 6.5f) - 0.3f)
                if (yellows >= 2) {
                    pReds[fouler.id] = 1
                    events.add(0, MatchEvent(nextMin, "RED", "KARTU MERAH! ${fouler.name} diusir keluar setelah kartu kuning kedua!", isHomeFoul, "KARTU MERAH", fouler.name, fNum))
                } else {
                    events.add(0, MatchEvent(nextMin, "YELLOW", "Kartu kuning untuk ${fouler.name} akibat pelanggaran taktis.", isHomeFoul, "PELANGGARAN", fouler.name, fNum))
                }
            }
        }

        // Half-time note
        if (nextMin == 45) {
            events.add(0, MatchEvent(45, "INFO", "Turun minum! Skor sementara ${state.homeShort} $homeGoals - $awayGoals ${state.awayShort}.", tag = "BABAK PERTAMA"))
        }

        val finished = nextMin >= 90
        if (finished) {
            // Slight rating adjustment for result
            for (p in homeXI) {
                val mod = if (homeGoals > awayGoals) 0.3f else if (homeGoals < awayGoals) -0.25f else 0.05f
                pRatings[p.id] = ((pRatings[p.id] ?: 6.5f) + mod).coerceIn(4.8f, 10.0f)
            }
            for (p in awayXI) {
                val mod = if (awayGoals > homeGoals) 0.3f else if (awayGoals < homeGoals) -0.25f else 0.05f
                pRatings[p.id] = ((pRatings[p.id] ?: 6.5f) + mod).coerceIn(4.8f, 10.0f)
            }
            events.add(0, MatchEvent(90, "FULLTIME", "Peluit panjang! Hasil akhir ${state.homeName} $homeGoals - $awayGoals ${state.awayName}.", tag = "TERAKHIR"))
        }

        val newMomentum = (state.momentumHistory + minuteMomentum).takeLast(34)
        val dots = buildDots(homeClub, awayClub, state.homeLineup, state.awayLineup, players, newBallX, newBallY)

        return state.copy(
            minute = nextMin,
            homeGoals = homeGoals,
            awayGoals = awayGoals,
            homeShots = homeShots,
            awayShots = awayShots,
            homeShotsOnTarget = homeSOT,
            awayShotsOnTarget = awaySOT,
            homePossessionTicks = homePossTicks,
            awayPossessionTicks = awayPossTicks,
            homeCorners = homeCorners,
            awayCorners = awayCorners,
            homeFouls = homeFouls,
            awayFouls = awayFouls,
            shoutBoostMinutes = (state.shoutBoostMinutes - 1).coerceAtLeast(0),
            activeShout = if (state.shoutBoostMinutes <= 1) null else state.activeShout,
            ballX = newBallX,
            ballY = newBallY,
            dots = dots,
            events = events.take(60),
            scorers = scorers,
            playerGoals = pGoals,
            playerAssists = pAssists,
            playerYellows = pYellows,
            playerReds = pReds,
            playerRatings = pRatings,
            finished = finished,
            momentumHistory = newMomentum,
            lastGoalScorer = lastGoalScorer,
            lastGoalClubName = lastGoalClubName,
            lastGoalClubId = lastGoalClubId,
            lastGoalIsHome = lastGoalIsHome,
            lastGoalMinute = lastGoalMinute,
            lastGoalNumber = lastGoalNumber,
            lastTacticToast = lastTacticToast,
            lastTacticToastMinutes = lastTacticToastMinutes,
            lastAttackHome = lastAttackHome
        )
    }

    /** Fast headless simulation for AI fixtures across all 6 leagues */
    fun simulateQuickFixture(
        fixture: Fixture,
        homeClub: Club,
        awayClub: Club,
        players: List<Player>
    ): MatchResultSummary {
        val homeXI = resolveLineup(homeClub, players).mapNotNull { id -> players.find { it.id == id } }
        val awayXI = resolveLineup(awayClub, players).mapNotNull { id -> players.find { it.id == id } }

        val homeAvg = homeXI.map { it.overall }.average().takeIf { !it.isNaN() }?.toFloat() ?: 70f
        val awayAvg = awayXI.map { it.overall }.average().takeIf { !it.isNaN() }?.toFloat() ?: 70f
        val diff = (homeAvg + 3.0f - awayAvg) / 10f

        val homeExpected = (1.35f + diff * 0.48f).coerceIn(0.35f, 3.8f)
        val awayExpected = (1.15f - diff * 0.42f).coerceIn(0.25f, 3.4f)

        val homeGoals = samplePoisson(homeExpected)
        val awayGoals = samplePoisson(awayExpected)

        val pGoals = mutableMapOf<String, Int>()
        val pAssists = mutableMapOf<String, Int>()
        val pRatings = mutableMapOf<String, Float>()
        val scorers = mutableListOf<String>()

        repeat(homeGoals) {
            val s = pickShooter(homeXI) ?: return@repeat
            pGoals[s.id] = (pGoals[s.id] ?: 0) + 1
            scorers.add("${Random.nextInt(3, 90)}' ${s.name} (${homeClub.shortName})")
            val a = homeXI.filter { it.id != s.id && it.group != PositionGroup.GK }.randomOrNull()
            if (a != null && Random.nextFloat() < 0.75f) pAssists[a.id] = (pAssists[a.id] ?: 0) + 1
        }
        repeat(awayGoals) {
            val s = pickShooter(awayXI) ?: return@repeat
            pGoals[s.id] = (pGoals[s.id] ?: 0) + 1
            scorers.add("${Random.nextInt(3, 90)}' ${s.name} (${awayClub.shortName})")
            val a = awayXI.filter { it.id != s.id && it.group != PositionGroup.GK }.randomOrNull()
            if (a != null && Random.nextFloat() < 0.75f) pAssists[a.id] = (pAssists[a.id] ?: 0) + 1
        }

        for (p in homeXI) {
            val base = 6.5f + (pGoals[p.id] ?: 0) * 0.75f + (pAssists[p.id] ?: 0) * 0.4f
            val mod = if (homeGoals > awayGoals) 0.35f else if (homeGoals < awayGoals) -0.2f else 0.05f
            pRatings[p.id] = (base + mod + (Random.nextFloat() - 0.5f) * 0.6f).coerceIn(5.0f, 10.0f)
        }
        for (p in awayXI) {
            val base = 6.5f + (pGoals[p.id] ?: 0) * 0.75f + (pAssists[p.id] ?: 0) * 0.4f
            val mod = if (awayGoals > homeGoals) 0.35f else if (awayGoals < homeGoals) -0.2f else 0.05f
            pRatings[p.id] = (base + mod + (Random.nextFloat() - 0.5f) * 0.6f).coerceIn(5.0f, 10.0f)
        }

        val homePoss = (50 + (diff * 6).toInt() + Random.nextInt(-6, 7)).coerceIn(32, 68)
        return MatchResultSummary(
            fixture = fixture.copy(
                played = true,
                homeGoals = homeGoals,
                awayGoals = awayGoals,
                homePossession = homePoss,
                homeShots = (homeGoals + Random.nextInt(4, 13)).coerceAtLeast(homeGoals),
                awayShots = (awayGoals + Random.nextInt(3, 11)).coerceAtLeast(awayGoals),
                scorers = scorers
            ),
            homeLineup = homeXI.map { it.id },
            awayLineup = awayXI.map { it.id },
            playerGoals = pGoals,
            playerAssists = pAssists,
            playerRatings = pRatings,
            playerYellows = emptyMap(),
            playerReds = emptyMap()
        )
    }

    private fun pickShooter(xi: List<Player>): Player? {
        val candidates = xi.filter { it.group != PositionGroup.GK }
        if (candidates.isEmpty()) return xi.firstOrNull()
        val weighted = mutableListOf<Player>()
        for (p in candidates) {
            val w = when (p.group) {
                PositionGroup.FWD -> 7
                PositionGroup.MID -> 3
                PositionGroup.DEF -> 1
                PositionGroup.GK -> 0
            }
            repeat(w) { weighted.add(p) }
        }
        return weighted.randomOrNull() ?: candidates.first()
    }

    private fun samplePoisson(lambda: Float): Int {
        val l = Math.exp(-lambda.toDouble())
        var k = 0
        var p = 1.0
        do {
            k++
            p *= Random.nextDouble()
        } while (p > l && k < 8)
        return (k - 1).coerceIn(0, 7)
    }

    private fun buildDots(
        homeClub: Club,
        awayClub: Club,
        homeIds: List<String>,
        awayIds: List<String>,
        players: List<Player>,
        ballX: Float,
        ballY: Float
    ): List<PitchDot> {
        val playerMap = players.associateBy { it.id }
        val homeCoords = homeClub.tactic.formation.coords
        val awayCoords = awayClub.tactic.formation.coords
        val dots = mutableListOf<PitchDot>()

        // Home attacks UP (y: 0.91 -> 0.15)
        homeIds.forEachIndexed { idx, id ->
            val p = playerMap[id] ?: return@forEachIndexed
            val base = homeCoords.getOrElse(idx) { 0.5f to 0.5f }
            val shiftY = if (idx == 0) 0f else (ballY - 0.5f) * 0.22f
            val shiftX = if (idx == 0) 0f else (ballX - 0.5f) * 0.16f
            val jx = (Random.nextFloat() - 0.5f) * 0.03f
            val jy = (Random.nextFloat() - 0.5f) * 0.03f
            val finalX = (base.first + shiftX + jx).coerceIn(0.06f, 0.94f)
            val finalY = (base.second + shiftY + jy).coerceIn(0.07f, 0.94f)
            dots.add(PitchDot(id, p.name.substringAfterLast(" ").take(6), true, idx == 0, finalX, finalY))
        }

        // Away attacks DOWN (mirror y)
        awayIds.forEachIndexed { idx, id ->
            val p = playerMap[id] ?: return@forEachIndexed
            val base = awayCoords.getOrElse(idx) { 0.5f to 0.5f }
            val mirY = 1f - base.second
            val mirX = 1f - base.first
            val shiftY = if (idx == 0) 0f else (ballY - 0.5f) * 0.22f
            val shiftX = if (idx == 0) 0f else (ballX - 0.5f) * 0.16f
            val jx = (Random.nextFloat() - 0.5f) * 0.03f
            val jy = (Random.nextFloat() - 0.5f) * 0.03f
            val finalX = (mirX + shiftX + jx).coerceIn(0.06f, 0.94f)
            val finalY = (mirY + shiftY + jy).coerceIn(0.06f, 0.93f)
            dots.add(PitchDot(id, p.name.substringAfterLast(" ").take(6), false, idx == 0, finalX, finalY))
        }
        return dots
    }
}

data class MatchResultSummary(
    val fixture: Fixture,
    val homeLineup: List<String>,
    val awayLineup: List<String>,
    val playerGoals: Map<String, Int>,
    val playerAssists: Map<String, Int>,
    val playerRatings: Map<String, Float>,
    val playerYellows: Map<String, Int>,
    val playerReds: Map<String, Int>
)
