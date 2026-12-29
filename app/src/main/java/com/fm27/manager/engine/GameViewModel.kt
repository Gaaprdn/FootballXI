package com.fm27.manager.engine

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fm27.manager.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = SaveRepository(application)

    private val _career = MutableStateFlow<CareerSave?>(null)
    val career: StateFlow<CareerSave?> = _career.asStateFlow()

    private val _liveMatch = MutableStateFlow<LiveMatchState?>(null)
    val liveMatch: StateFlow<LiveMatchState?> = _liveMatch.asStateFlow()

    private val _matchSpeed = MutableStateFlow(1) // 0=paused, 1=normal, 2=fast, 4=turbo
    val matchSpeed: StateFlow<Int> = _matchSpeed.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) { repo.loadCareer() }
            if (loaded != null) {
                _career.value = loaded
            }
        }
        // Live match ticker loop
        viewModelScope.launch {
            while (true) {
                val match = _liveMatch.value
                val speed = _matchSpeed.value
                val save = _career.value
                if (match != null && !match.finished && speed > 0 && save != null) {
                    val home = save.clubs.find { it.id == match.homeClubId }
                    val away = save.clubs.find { it.id == match.awayClubId }
                    if (home != null && away != null) {
                        _liveMatch.value = MatchEngine.stepMinute(match, home, away, save.players)
                    }
                    val delayMs = when (speed) {
                        1 -> 550L
                        2 -> 250L
                        3 -> 120L
                        4 -> 75L
                        else -> 550L
                    }
                    delay(delayMs)
                } else {
                    delay(180L)
                }
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    private fun updateAndSave(newSave: CareerSave) {
        _career.value = newSave
        viewModelScope.launch(Dispatchers.IO) { repo.saveCareer(newSave) }
    }

    fun createNewCareer(managerName: String, nationality: String, clubId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val save = withContext(Dispatchers.Default) {
                val (leagues, clubs, players) = LeagueData.createInitialWorld()
                val (fixtures, totalWeeks) = ScheduleEngine.generateSeasonFixtures(leagues, clubs, 1)
                val chosenClub = clubs.find { it.id == clubId } ?: clubs.first()
                val chosenLeague = leagues.find { it.id == chosenClub.leagueId }

                CareerSave(
                    manager = ManagerProfile(name = managerName.ifBlank { "Manajer" }, nationality = nationality.ifBlank { "Indonesia" }),
                    userClubId = chosenClub.id,
                    seasonNumber = 1,
                    currentWeek = 1,
                    totalWeeks = totalWeeks,
                    leagues = leagues,
                    clubs = clubs,
                    players = players,
                    fixtures = fixtures,
                    news = listOf(
                        NewsItem(
                            id = "welcome_1",
                            week = 1,
                            seasonLabel = "2026/27",
                            title = "Selamat Datang di ${chosenClub.name}!",
                            body = "Manajemen menunjukmu sebagai pelatih kepala di ${chosenLeague?.name ?: "Liga"}. Target musim ini: ${chosenClub.boardObjective}. Anggaran transfer: €${"%.1f".format(chosenClub.transferBudgetM)}M.",
                            category = "BOARD"
                        )
                    )
                )
            }
            updateAndSave(save)
            _isBusy.value = false
            _message.value = "Karir baru dimulai bersama ${save.userClub?.name}!"
        }
    }

    fun resetCareer() {
        _liveMatch.value = null
        _career.value = null
        viewModelScope.launch(Dispatchers.IO) { repo.deleteSave() }
    }

    fun startNextMatch() {
        val save = _career.value ?: return
        if (save.seasonEnded) {
            _message.value = "Musim selesai! Mulai musim baru terlebih dahulu."
            return
        }
        val fixture = save.fixtures.firstOrNull {
            it.matchday == save.currentWeek && !it.played &&
                (it.homeClubId == save.userClubId || it.awayClubId == save.userClubId)
        }
        if (fixture == null) {
            advanceWeek()
            return
        }
        val home = save.clubs.find { it.id == fixture.homeClubId } ?: return
        val away = save.clubs.find { it.id == fixture.awayClubId } ?: return
        _matchSpeed.value = 0 // Paused until user finishes or skips Prematch intro
        _liveMatch.value = MatchEngine.createLiveMatch(fixture, home, away, save.players, save.userClubId)
    }

    fun setMatchSpeed(speed: Int) {
        _matchSpeed.value = speed
    }

    fun setLiveMentality(mentality: Mentality) {
        val match = _liveMatch.value ?: return
        _liveMatch.value = match.copy(
            userMentality = mentality,
            lastTacticToast = "MENTALITAS: ${mentality.label.uppercase()}",
            lastTacticToastMinutes = 6,
            events = (listOf(
                MatchEvent(
                    minute = match.minute,
                    type = "INFO",
                    text = "Instruksi taktik: Mentalitas diubah ke ${mentality.label}.",
                    isHome = match.isUserHome,
                    tag = "INSTRUKSI"
                )
            ) + match.events).take(60)
        )
    }

    fun triggerShout(shout: String) {
        val match = _liveMatch.value ?: return
        _liveMatch.value = match.copy(
            activeShout = shout,
            shoutBoostMinutes = 8,
            lastTacticToast = shout.uppercase(),
            lastTacticToastMinutes = 6,
            events = (listOf(
                MatchEvent(
                    minute = match.minute,
                    type = "INFO",
                    text = "Teriakan pinggir lapangan: \"$shout\"! Semangat pemain meningkat.",
                    isHome = match.isUserHome,
                    tag = "TERIAKAN"
                )
            ) + match.events).take(60)
        )
    }

    fun makeSubstitution(outPlayerId: String, inPlayerId: String) {
        val match = _liveMatch.value ?: return
        val save = _career.value ?: return
        if (match.userSubsUsed >= match.maxSubs) {
            _message.value = "Kuota pergantian pemain (${match.maxSubs}) sudah habis!"
            return
        }
        val outP = save.players.find { it.id == outPlayerId } ?: return
        val inP = save.players.find { it.id == inPlayerId } ?: return
        val newLineup = if (match.isUserHome) {
            match.homeLineup.map { if (it == outPlayerId) inPlayerId else it }
        } else {
            match.awayLineup.map { if (it == outPlayerId) inPlayerId else it }
        }
        val updatedRatings = match.playerRatings + (inPlayerId to 6.5f)
        _liveMatch.value = match.copy(
            homeLineup = if (match.isUserHome) newLineup else match.homeLineup,
            awayLineup = if (!match.isUserHome) newLineup else match.awayLineup,
            userSubsUsed = match.userSubsUsed + 1,
            playerRatings = updatedRatings,
            events = (listOf(MatchEvent(match.minute, "SUB", "Ganti Pemain: ${inP.name} masuk menggantikan ${outP.name}.", match.isUserHome)) + match.events).take(60)
        )
    }

    fun skipToFullTime() {
        var match = _liveMatch.value ?: return
        val save = _career.value ?: return
        val home = save.clubs.find { it.id == match.homeClubId } ?: return
        val away = save.clubs.find { it.id == match.awayClubId } ?: return
        while (!match.finished) {
            match = MatchEngine.stepMinute(match, home, away, save.players)
        }
        _liveMatch.value = match
    }

    fun finishLiveMatch() {
        val match = _liveMatch.value ?: return
        val save = _career.value ?: return
        val fx = save.fixtures.find { it.id == match.fixtureId } ?: return
        val summary = MatchResultSummary(
            fixture = fx.copy(
                played = true,
                homeGoals = match.homeGoals,
                awayGoals = match.awayGoals,
                homePossession = match.homePossessionPct,
                homeShots = match.homeShots,
                awayShots = match.awayShots,
                scorers = match.scorers
            ),
            homeLineup = match.homeLineup,
            awayLineup = match.awayLineup,
            playerGoals = match.playerGoals,
            playerAssists = match.playerAssists,
            playerRatings = match.playerRatings,
            playerYellows = match.playerYellows,
            playerReds = match.playerReds
        )

        val newsItem = NewsItem(
            id = "news_match_${fx.id}",
            week = save.currentWeek,
            seasonLabel = save.seasonLabel,
            title = "Hasil: ${match.homeShort} ${match.homeGoals} - ${match.awayGoals} ${match.awayShort}",
            body = if (match.scorers.isNotEmpty()) "Pencetak gol: ${match.scorers.joinToString(", ")}" else "Pertandingan berakhir tanpa gol.",
            category = "MATCH"
        )

        val withUserResult = SeasonEngine.applyResults(save, listOf(summary))
            .copy(news = (listOf(newsItem) + save.news).take(50))
        val advanced = SeasonEngine.advanceWeek(withUserResult, skipUserMatch = false)
        _liveMatch.value = null
        updateAndSave(advanced)
        _message.value = "Skor akhir ${match.homeShort} ${match.homeGoals} - ${match.awayGoals} ${match.awayShort} tersimpan!"
    }

    fun advanceWeek() {
        val save = _career.value ?: return
        if (save.seasonEnded) {
            _message.value = "Musim selesai! Mulai musim baru di tombol Beranda."
            return
        }
        val advanced = SeasonEngine.advanceWeek(save, skipUserMatch = true)
        updateAndSave(advanced)
        _message.value = if (advanced.seasonEnded) {
            "Musim ${save.seasonLabel} telah berakhir! Siap memulai musim baru."
        } else {
            "Lanjut ke Pekan ${advanced.currentWeek}!"
        }
    }

    fun startNextSeason() {
        val save = _career.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val next = withContext(Dispatchers.Default) { SeasonEngine.finishSeasonAndStartNext(save) }
            updateAndSave(next)
            _isBusy.value = false
            _message.value = "Musim ${next.seasonLabel} dimulai! Promosi, degradasi & sejarah musim lalu telah diarsipkan."
        }
    }

    fun updateTactics(
        formation: Formation? = null,
        mentality: Mentality? = null,
        pressing: PressingIntensity? = null,
        passing: PassingStyle? = null
    ) {
        val save = _career.value ?: return
        val club = save.userClub ?: return
        val newForm = formation ?: club.tactic.formation
        val squad = save.players.filter { it.clubId == club.id }
        val newStart = if (formation != null && formation != club.tactic.formation) {
            LeagueData.pickBestStartingXI(squad, newForm)
        } else club.tactic.startingIds

        val updatedClubs = save.clubs.map {
            if (it.id == club.id) {
                it.copy(
                    tactic = it.tactic.copy(
                        formation = newForm,
                        mentality = mentality ?: it.tactic.mentality,
                        pressing = pressing ?: it.tactic.pressing,
                        passingStyle = passing ?: it.tactic.passingStyle,
                        startingIds = newStart
                    )
                )
            } else it
        }
        updateAndSave(save.copy(clubs = updatedClubs))
    }

    fun swapStartingPlayer(outId: String, inId: String) {
        val save = _career.value ?: return
        val club = save.userClub ?: return
        val newStart = club.tactic.startingIds.map { if (it == outId) inId else it }
        val updatedClubs = save.clubs.map {
            if (it.id == club.id) it.copy(tactic = it.tactic.copy(startingIds = newStart)) else it
        }
        updateAndSave(save.copy(clubs = updatedClubs))
    }

    fun setTrainingFocus(focus: TrainingFocus) {
        val save = _career.value ?: return
        val updatedClubs = save.clubs.map {
            if (it.id == save.userClubId) it.copy(trainingFocus = focus) else it
        }
        updateAndSave(save.copy(clubs = updatedClubs))
        _message.value = "Fokus latihan diubah ke: ${focus.label}"
    }

    fun buyPlayer(playerId: String, bidM: Double) {
        val save = _career.value ?: return
        val (newSave, msg) = TransferEngine.attemptBuyPlayer(save, playerId, bidM)
        updateAndSave(newSave)
        _message.value = msg
    }

    fun sellPlayer(playerId: String) {
        val save = _career.value ?: return
        val (newSave, msg) = TransferEngine.sellPlayer(save, playerId)
        updateAndSave(newSave)
        _message.value = msg
    }

    fun renewContract(playerId: String) {
        val save = _career.value ?: return
        val (newSave, msg) = TransferEngine.renewContract(save, playerId)
        updateAndSave(newSave)
        _message.value = msg
    }

    fun scoutPlayer(playerId: String) {
        val save = _career.value ?: return
        val (newSave, msg) = TransferEngine.scoutPlayer(save, playerId)
        updateAndSave(newSave)
        _message.value = msg
    }

    fun toggleShortlist(playerId: String) {
        val save = _career.value ?: return
        val exists = playerId in save.shortlistPlayerIds
        val updated = if (exists) save.shortlistPlayerIds - playerId else save.shortlistPlayerIds + playerId
        updateAndSave(save.copy(shortlistPlayerIds = updated))
        _message.value = if (exists) "Dihapus dari shortlist." else "Ditambahkan ke shortlist scout."
    }

    fun manualSave() {
        val save = _career.value ?: return
        viewModelScope.launch(Dispatchers.IO) { repo.saveCareer(save) }
        _message.value = "Karir berhasil disimpan!"
    }
}
