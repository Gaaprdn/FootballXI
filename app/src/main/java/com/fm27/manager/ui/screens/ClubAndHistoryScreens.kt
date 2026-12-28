package com.fm27.manager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fm27.manager.data.CareerSave
import com.fm27.manager.data.TrainingFocus
import com.fm27.manager.ui.components.RatingBadge
import com.fm27.manager.ui.components.SectionHeader
import com.fm27.manager.ui.components.StatBox
import com.fm27.manager.ui.theme.FMColors

@Composable
fun HistoryScreen(save: CareerSave) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Juara & Top Skor, 1=Rekor, 2=Trofi Manajer
    var filterLeagueId by remember { mutableStateOf("ALL") }

    val filteredHistory = remember(save.leagueHistory, filterLeagueId) {
        if (filterLeagueId == "ALL") save.leagueHistory
        else save.leagueHistory.filter { it.leagueId == filterLeagueId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FMColors.BgDark)
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = FMColors.CardBg,
            contentColor = FMColors.Gold
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Riwayat Liga", fontSize = 12.sp, fontWeight = FontWeight.Bold) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Rekor All-Time", fontSize = 12.sp, fontWeight = FontWeight.Bold) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Trofi Saya", fontSize = 12.sp, fontWeight = FontWeight.Bold) })
        }

        when (selectedTab) {
            0 -> {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        FilterChip(
                            selected = filterLeagueId == "ALL",
                            onClick = { filterLeagueId = "ALL" },
                            label = { Text("Semua Liga", fontSize = 11.sp) }
                        )
                    }
                    items(save.leagues) { lg ->
                        FilterChip(
                            selected = filterLeagueId == lg.id,
                            onClick = { filterLeagueId = lg.id },
                            label = { Text(lg.shortName, fontSize = 11.sp) }
                        )
                    }
                }

                if (filteredHistory.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Arsip Sejarah Dimulai dari Musim 1", color = FMColors.Gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Daftar Juara, Top Skor (Golden Boot), Top Assist, Clean Sheet, serta klub Promosi & Degradasi akan tercatat otomatis di sini setiap akhir musim!",
                                color = FMColors.TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(filteredHistory) { h ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(FMColors.CardBg)
                                    .border(1.dp, FMColors.Gold.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(h.leagueName, color = FMColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Musim ${h.seasonLabel}", color = FMColors.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                }
                                HorizontalDivider(color = FMColors.Border, modifier = Modifier.padding(vertical = 2.dp))
                                Text("🏆 Juara: ${h.championClubName} (${h.championPoints} poin)", color = FMColors.Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("🥈 Runner-up: ${h.runnerUpClubName}", color = FMColors.TextSecondary, fontSize = 12.sp)
                                Text("⚽ Top Skor: ${h.topScorerName} (${h.topScorerClub}) — ${h.topScorerGoals} Gol", color = FMColors.PitchGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("🎯 Top Assist: ${h.topAssistName} (${h.topAssistClub}) — ${h.topAssists} Assist", color = FMColors.TextPrimary, fontSize = 12.sp)
                                Text("🧤 Clean Sheet: ${h.goldenGloveName} (${h.goldenGloveClub}) — ${h.cleanSheets} CS", color = FMColors.TextPrimary, fontSize = 12.sp)
                                if (h.promotedClubs.isNotEmpty()) {
                                    Text("⬆ Promosi: ${h.promotedClubs.joinToString(", ")}", color = FMColors.Cyan, fontSize = 11.sp)
                                }
                                if (h.relegatedClubs.isNotEmpty()) {
                                    Text("⬇ Degradasi: ${h.relegatedClubs.joinToString(", ")}", color = FMColors.Red, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                val r = save.allTimeRecords
                LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item { SectionHeader("Rekor Sepanjang Masa", "Dicatat sejak musim pertama liga dimulai (2026/27)") }
                    item {
                        StatBox("Poin Tertinggi Semusim", "${r.mostPointsInSeason} pts • ${r.mostPointsClub} (${r.mostPointsSeason})", FMColors.Gold, Modifier.fillMaxWidth())
                    }
                    item {
                        StatBox("Top Skor Semusim", "${r.mostGoalsInSeasonPlayer} gol • ${r.mostGoalsPlayerName} (${r.mostGoalsPlayerSeason})", FMColors.PitchGreen, Modifier.fillMaxWidth())
                    }
                    item {
                        StatBox("Top Skor Sepanjang Masa (Live)", "${r.allTimeTopScorerGoals} gol • ${r.allTimeTopScorerName} (${r.allTimeTopScorerClub})", FMColors.Cyan, Modifier.fillMaxWidth())
                    }
                    item {
                        StatBox("Transfer Termahal", "€${"%.1f".format(r.biggestTransferM)}M • ${r.biggestTransferPlayer} (${r.biggestTransferSeason})", FMColors.TextPrimary, Modifier.fillMaxWidth())
                    }
                }
            }
            2 -> {
                val m = save.manager
                LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        SectionHeader("Profil & Karir ${m.name}", "Kebangsaan: ${m.nationality} • Reputasi: ${m.reputation}/99")
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatBox("Pertandingan", "${m.gamesManaged}", FMColors.TextPrimary, Modifier.weight(1f))
                            StatBox("Menang / Seri / Kalah", "${m.wins}-${m.draws}-${m.losses}", FMColors.PitchGreen, Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatBox("Gol Dicetak", "${m.goalsScored}", FMColors.Cyan, Modifier.weight(1f))
                            StatBox("Total Trofi", "${m.trophies.size}", FMColors.Gold, Modifier.weight(1f))
                        }
                    }
                    item { SectionHeader("Lemari Trofi") }
                    if (m.trophies.isEmpty()) {
                        item {
                            Text("Belum ada trofi. Juari liga untuk mengisi lemari trofi!", color = FMColors.TextSecondary, fontSize = 12.sp)
                        }
                    } else {
                        items(m.trophies) { t ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(FMColors.CardElevated)
                                    .border(1.dp, FMColors.Gold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🏆", fontSize = 22.sp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(t.title, color = FMColors.Gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("${t.clubName} • Musim ${t.seasonLabel}", color = FMColors.TextSecondary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClubScreen(
    save: CareerSave,
    onSetTrainingFocus: (TrainingFocus) -> Unit,
    onManualSave: () -> Unit,
    onResetCareer: () -> Unit
) {
    val club = save.userClub ?: return
    val youthPlayers = save.players.filter { it.clubId == club.id && (it.isYouth || it.age <= 20) }
    var showResetConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(FMColors.BgDark),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Keuangan & Manajemen ${club.name}", "Target Board: ${club.boardObjective}")
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatBox("Kas Klub", "€${"%.1f".format(club.balanceM)}M", FMColors.PitchGreen, Modifier.weight(1f))
                StatBox("Budget Transfer", "€${"%.1f".format(club.transferBudgetM)}M", FMColors.Cyan, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatBox("Sponsor / Bulan", "€${"%.1f".format(club.sponsorIncomePerMonthM)}M", FMColors.Gold, Modifier.weight(1f))
                StatBox("Kapasitas Stadion", "${club.stadiumCapacity}", FMColors.TextPrimary, Modifier.weight(1f))
            }
        }

        // Training Focus
        item {
            SectionHeader("Fokus Latihan Mingguan", "Aktif: ${club.trainingFocus.label}")
        }
        items(TrainingFocus.entries) { focus ->
            val active = club.trainingFocus == focus
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) FMColors.CardElevated else FMColors.CardBg)
                    .border(1.dp, if (active) FMColors.PitchGreen else FMColors.Border, RoundedCornerShape(10.dp))
                    .clickable { onSetTrainingFocus(focus) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(focus.label, color = if (active) FMColors.PitchGreen else FMColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(focus.desc, color = FMColors.TextSecondary, fontSize = 11.sp)
                }
                if (active) Text("AKTIF", color = FMColors.PitchGreen, fontSize = 10.sp, fontWeight = FontWeight.Black)
            }
        }

        // Youth Academy
        item { SectionHeader("Akademi & Pemain Muda (U-20)", "Setiap musim baru 2 wonderkid lulus ke skuad utama") }
        items(youthPlayers) { y ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(FMColors.CardBg)
                    .border(1.dp, FMColors.Border, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(y.name, color = FMColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("${y.position} • ${y.age} th • Potensi: ${y.potential}", color = FMColors.Gold, fontSize = 11.sp)
                }
                RatingBadge(y.overall)
            }
        }

        // Recent Finance Ledger
        item { SectionHeader("Catatan Keuangan Terbaru") }
        items(save.financeLedger.take(8)) { f ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(FMColors.CardBg)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("P${f.week} • ${f.description}", color = FMColors.TextSecondary, fontSize = 11.sp, modifier = Modifier.weight(1f))
                Text(
                    "${if (f.amountM >= 0) "+" else ""}€${"%.2f".format(f.amountM)}M",
                    color = if (f.amountM >= 0) FMColors.PitchGreen else FMColors.Red,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        // Save / New Career
        item {
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onManualSave,
                    modifier = Modifier.weight(1f).height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FMColors.Cyan),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Simpan Karir", color = FMColors.BgDark, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Karir Baru", color = FMColors.Red, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = FMColors.CardBg,
            title = { Text("Mulai Karir Baru?", color = FMColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Progres karir saat ini akan dihapus dan diganti dengan karir baru.", color = FMColors.TextSecondary) },
            confirmButton = {
                TextButton(onClick = { showResetConfirm = false; onResetCareer() }) {
                    Text("Hapus & Mulai Baru", color = FMColors.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Batal", color = FMColors.TextSecondary) }
            }
        )
    }
}
