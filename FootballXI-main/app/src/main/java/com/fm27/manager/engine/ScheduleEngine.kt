package com.fm27.manager.engine

import com.fm27.manager.data.Club
import com.fm27.manager.data.Fixture
import com.fm27.manager.data.League

object ScheduleEngine {

    /**
     * Generates a balanced double round-robin schedule for all leagues using the circle method.
     */
    fun generateSeasonFixtures(
        leagues: List<League>,
        clubs: List<Club>,
        seasonNumber: Int
    ): Pair<List<Fixture>, Int> {
        val allFixtures = mutableListOf<Fixture>()
        var maxMatchdays = 38

        for (league in leagues) {
            val leagueClubs = clubs.filter { it.leagueId == league.id }.shuffled()
            if (leagueClubs.size < 2) continue

            val teams = leagueClubs.map { it.id }.toMutableList()
            if (teams.size % 2 != 0) teams.add("BYE")
            val n = teams.size
            val rounds = n - 1
            val half = n / 2

            val firstHalf = mutableListOf<Fixture>()
            for (round in 0 until rounds) {
                for (i in 0 until half) {
                    val t1 = teams[i]
                    val t2 = teams[n - 1 - i]
                    if (t1 == "BYE" || t2 == "BYE") continue
                    val home = if (round % 2 == 0) t1 else t2
                    val away = if (round % 2 == 0) t2 else t1
                    firstHalf.add(
                        Fixture(
                            id = "fx_s${seasonNumber}_${league.id}_${round + 1}_${home}_${away}",
                            leagueId = league.id,
                            seasonNumber = seasonNumber,
                            matchday = round + 1,
                            homeClubId = home,
                            awayClubId = away
                        )
                    )
                }
                // Rotate all except index 0
                val last = teams.removeAt(teams.lastIndex)
                teams.add(1, last)
            }

            val secondHalf = firstHalf.map { fx ->
                Fixture(
                    id = "fx_s${seasonNumber}_${league.id}_${fx.matchday + rounds}_${fx.awayClubId}_${fx.homeClubId}",
                    leagueId = league.id,
                    seasonNumber = seasonNumber,
                    matchday = fx.matchday + rounds,
                    homeClubId = fx.awayClubId,
                    awayClubId = fx.homeClubId
                )
            }

            val leagueTotal = rounds * 2
            if (leagueTotal > maxMatchdays) maxMatchdays = leagueTotal

            allFixtures.addAll(firstHalf)
            allFixtures.addAll(secondHalf)
        }

        return allFixtures to maxMatchdays
    }
}
