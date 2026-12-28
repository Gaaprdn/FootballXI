package com.fm27.manager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fm27.manager.data.CareerSave
import com.fm27.manager.engine.SeasonEngine
import com.fm27.manager.ui.components.ClubBadge
import com.fm27.manager.ui.components.FormPill
import com.fm27.manager.ui.components.SectionHeader
import com.fm27.manager.ui.components.StatBox
import com.fm27.manager.ui.theme.FMColors

@Composable
fun HomeScreen(
    save: CareerSave,
    onPlayNextMatch: () -> Unit,
    onSimulateWeek: () -> Unit,
    onStartNextSeason: () -> Unit
) {
    val club = save.userClub ?: return
    val league = save.userLeague
    val standings = league?.let { SeasonEngine.getLeagueStandings(save, it.id) } ?: emptyList()
    val position = standings.indexOfFirst { it.id == club.id }.let { if (it >= 0) it + 1 else 1 }

    val nextFixture = save.fixtures.firstOrNull {
        it.matchday == save.currentWeek && !it.played &&
            (it.homeClubId == club.id || it.awayClubId == club.id)
    }
    val homeClub = nextFixture?.let { fx -> save.clubs.find { it.id == fx.homeClubId } }
    val awayClub = nextFixture?.let { fx -> save.clubs.find { it.id == fx.awayClubId } }

    val topScorer = save.players
        .filter { p -> save.clubs.any { it.id == p.clubId && it.leagueId == club.leagueId } }
        .maxByOrNull { it.seasonGoals }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(FMColors.BgDark),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Club Banner
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(FMColors.CardBg)
                    .border(1.dp, FMColors.Border, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClubBadge(club.shortName, club.primaryColorHex, club.secondaryColorHex, 52.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(club.name, color = FMColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text(
                        "${league?.name ?: "-"} • Musim ${save.seasonLabel}",
                        color = FMColors.Cyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Manajer: ${save.manager.name} • Pekan ${save.currentWeek}/${save.totalWeeks}",
                        color = FMColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Next Match / End of Season Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(FMColors.CardElevated)
                    .border(1.dp, FMColors.PitchGreen.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                if (save.seasonEnded) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = FMColors.Gold, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("MUSIM ${save.seasonLabel} SELESAI!", color = FMColors.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            Text("Posisi akhir: #$position (${club.points} poin)", color = FMColors.TextSecondary, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onStartNextSeason,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FMColors.Gold),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("ARSIP SEJARAH & MULAI MUSIM BARU", color = FMColors.BgDark, fontWeight = FontWeight.ExtraBold)
                    }
                } else {
                    Text(
                        text = "PERTANDINGAN BERIKUTNYA • PEKAN ${save.currentWeek}",
                        color = FMColors.PitchGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    if (homeClub != null && awayClub != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                ClubBadge(homeClub.shortName, homeClub.primaryColorHex, homeClub.secondaryColorHex, 44.dp)
                                Spacer(Modifier.height(4.dp))
                                Text(homeClub.name, color = FMColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                            }
                            Text("VS", color = FMColors.TextMuted, fontWeight = FontWeight.Black, fontSize = 16.sp)
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                ClubBadge(awayClub.shortName, awayClub.primaryColorHex, awayClub.secondaryColorHex, 44.dp)
                                Spacer(Modifier.height(4.dp))
                                Text(awayClub.name, color = FMColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onPlayNextMatch,
                                modifier = Modifier.weight(1.4f).height(46.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = FMColors.PitchGreen),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = FMColors.BgDark)
                                Spacer(Modifier.width(4.dp))
                                Text("MAIN 2D LIVE", color = FMColors.BgDark, fontWeight = FontWeight.ExtraBold)
                            }
                            OutlinedButton(
                                onClick = onSimulateWeek,
                                modifier = Modifier.weight(1f).height(46.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.SkipNext, contentDescription = null, tint = FMColors.TextPrimary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("Simulasi", color = FMColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    } else {
                        Text("Tidak ada jadwal klub minggu ini.", color = FMColors.TextSecondary, fontSize = 13.sp)
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onSimulateWeek,
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FMColors.Cyan),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("LANJUT PEKAN BERIKUTNYA", color = FMColors.BgDark, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // Stats Grid
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatBox("Posisi Liga", "#$position (${club.points} pt)", FMColors.PitchGreen, Modifier.weight(1f))
                StatBox("Budget Transfer", "€${"%.1f".format(club.transferBudgetM)}M", FMColors.Cyan, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatBox("Kepercayaan Board", "${club.boardConfidence}%", if (club.boardConfidence >= 60) FMColors.Gold else FMColors.Red, Modifier.weight(1f))
                StatBox(
                    "Top Skor Liga",
                    if (topScorer != null && topScorer.seasonGoals > 0) "${topScorer.name.substringAfterLast(" ")} (${topScorer.seasonGoals})" else "-",
                    FMColors.TextPrimary,
                    Modifier.weight(1f)
                )
            }
        }

        // Recent form
        if (club.form.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(FMColors.CardBg)
                        .border(1.dp, FMColors.Border, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Performa 5 Laga Terakhir", color = FMColors.TextSecondary, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        club.form.forEach { FormPill(it) }
                    }
                }
            }
        }

        // Inbox / News Feed
        item { SectionHeader("Kotak Masuk & Berita Klub") }
        items(save.news.take(12)) { item ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(FMColors.CardBg)
                    .border(1.dp, FMColors.Border, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = item.category,
                        color = when (item.category) {
                            "TRANSFER" -> FMColors.Cyan
                            "RECORD" -> FMColors.Gold
                            "MATCH" -> FMColors.PitchGreen
                            else -> FMColors.TextMuted
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text("Pekan ${item.week} • ${item.seasonLabel}", color = FMColors.TextMuted, fontSize = 10.sp)
                }
                Spacer(Modifier.height(3.dp))
                Text(item.title, color = FMColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(item.body, color = FMColors.TextSecondary, fontSize = 12.sp)
            }
        }
    }
}
