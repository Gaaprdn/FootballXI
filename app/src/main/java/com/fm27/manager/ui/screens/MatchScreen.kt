package com.fm27.manager.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fm27.manager.data.CareerSave
import com.fm27.manager.data.LiveMatchState
import com.fm27.manager.data.Mentality
import com.fm27.manager.ui.components.RatingBadge
import com.fm27.manager.ui.components.parseHexColor
import com.fm27.manager.ui.theme.FMColors

@Composable
fun MatchScreen(
    save: CareerSave,
    match: LiveMatchState,
    speed: Int,
    onSetSpeed: (Int) -> Unit,
    onSetMentality: (Mentality) -> Unit,
    onShout: (String) -> Unit,
    onSubstitute: (outId: String, inId: String) -> Unit,
    onSkipToEnd: () -> Unit,
    onFinishMatch: () -> Unit
) {
    var showSubDialog by remember { mutableStateOf(false) }
    var selectedOutId by remember { mutableStateOf<String?>(null) }

    val homeColor = parseHexColor(match.homeColorHex, FMColors.Cyan)
    val awayColor = parseHexColor(match.awayColorHex, FMColors.Red)

    val userLineupIds = if (match.isUserHome) match.homeLineup else match.awayLineup
    val userSquad = save.players.filter { it.clubId == save.userClubId }
    val onPitch = userSquad.filter { it.id in userLineupIds }
    val bench = userSquad.filter { it.id !in userLineupIds }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FMColors.BgDark)
            .padding(12.dp)
    ) {
        // Scoreboard
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(FMColors.CardBg)
                .border(1.dp, FMColors.Border, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.Start, modifier = Modifier.weight(1f)) {
                Text(match.homeShort, color = homeColor, fontWeight = FontWeight.Black, fontSize = 16.sp)
                Text(match.homeName, color = FMColors.TextSecondary, fontSize = 10.sp, maxLines = 1)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "${match.homeGoals} - ${match.awayGoals}",
                    color = FMColors.TextPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 26.sp
                )
                Text(
                    if (match.finished) "FULL TIME" else "${match.minute}'",
                    color = if (match.finished) FMColors.Gold else FMColors.PitchGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                Text(match.awayShort, color = awayColor, fontWeight = FontWeight.Black, fontSize = 16.sp)
                Text(match.awayName, color = FMColors.TextSecondary, fontSize = 10.sp, maxLines = 1)
            }
        }

        Spacer(Modifier.height(8.dp))

        // 2D Live Pitch Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.5.dp, FMColors.PitchGreen.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
        ) {
            PitchBackgroundCanvas()
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // Player dots
                for (dot in match.dots) {
                    val col = when {
                        dot.isGoalkeeper && dot.isHome -> FMColors.Amber
                        dot.isGoalkeeper && !dot.isHome -> FMColors.Gold
                        dot.isHome -> homeColor
                        else -> awayColor
                    }
                    val center = Offset(dot.x * w, dot.y * h)
                    drawCircle(Color.Black.copy(alpha = 0.45f), radius = 14f, center = center + Offset(1f, 2f))
                    drawCircle(Color.White, radius = 12.5f, center = center)
                    drawCircle(col, radius = 10f, center = center)
                }
                // Ball glow & ball
                val ballPos = Offset(match.ballX * w, match.ballY * h)
                drawCircle(Color.White.copy(alpha = 0.35f), radius = 14f, center = ballPos)
                drawCircle(Color.White, radius = 6.5f, center = ballPos)
                drawCircle(Color(0xFF0B0F19), radius = 2.5f, center = ballPos)
            }
        }

        Spacer(Modifier.height(8.dp))

        // Stats Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(FMColors.CardBg)
                .padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            MiniStat("Penguasaan", "${match.homePossessionPct}% - ${match.awayPossessionPct}%")
            MiniStat("Tembakan", "${match.homeShots} - ${match.awayShots}")
            MiniStat("On Target", "${match.homeShotsOnTarget} - ${match.awayShotsOnTarget}")
            MiniStat("Sudut", "${match.homeCorners} - ${match.awayCorners}")
        }

        Spacer(Modifier.height(8.dp))

        // Speed Controls / Finish Button
        if (match.finished) {
            Button(
                onClick = onFinishMatch,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FMColors.PitchGreen),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("SELESAI & LANJUTKAN KARIR", color = FMColors.BgDark, fontWeight = FontWeight.ExtraBold)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(0 to "⏸", 1 to "1×", 2 to "2×", 4 to "4×").forEach { (spd, lbl) ->
                    val active = speed == spd
                    Button(
                        onClick = { onSetSpeed(spd) },
                        modifier = Modifier.weight(1f).height(40.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (active) FMColors.PitchGreen else FMColors.CardElevated
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(lbl, color = if (active) FMColors.BgDark else FMColors.TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = onSkipToEnd,
                    modifier = Modifier.weight(1.2f).height(40.dp),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Skip", color = FMColors.Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(6.dp))

            // Tactics & Shouts Row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    AssistChip(
                        onClick = { showSubDialog = true },
                        label = { Text("Ganti (${match.userSubsUsed}/${match.maxSubs})", fontSize = 11.sp, color = FMColors.Cyan) }
                    )
                }
                items(listOf("Fokus!", "Menekan!", "Tenang!", "Teriak Dukungan")) { shout ->
                    AssistChip(
                        onClick = { onShout(shout) },
                        label = { Text(shout, fontSize = 11.sp) }
                    )
                }
                items(Mentality.entries) { m ->
                    FilterChip(
                        selected = match.userMentality == m,
                        onClick = { onSetMentality(m) },
                        label = { Text(m.label, fontSize = 11.sp) }
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text("Komentator Live", color = FMColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(FMColors.CardBg)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(match.events) { ev ->
                val accent = when (ev.type) {
                    "GOAL" -> FMColors.PitchGreen
                    "YELLOW" -> FMColors.Gold
                    "RED" -> FMColors.Red
                    "SUB" -> FMColors.Cyan
                    "FULLTIME" -> FMColors.Gold
                    else -> FMColors.TextSecondary
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (ev.type == "GOAL") FMColors.PitchGreen.copy(alpha = 0.14f) else Color.Transparent)
                        .padding(vertical = 4.dp, horizontal = 6.dp)
                ) {
                    Text("${ev.minute}'", color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, modifier = Modifier.width(34.dp))
                    Text(ev.text, color = if (ev.type == "GOAL") FMColors.TextPrimary else accent, fontSize = 12.sp, fontWeight = if (ev.type == "GOAL") FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }

    if (showSubDialog) {
        AlertDialog(
            onDismissRequest = { showSubDialog = false; selectedOutId = null },
            containerColor = FMColors.CardBg,
            title = {
                Text(
                    if (selectedOutId == null) "Pilih Pemain yang Keluar" else "Pilih Pemain Pengganti",
                    color = FMColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                val list = if (selectedOutId == null) onPitch else bench
                LazyColumn(modifier = Modifier.heightIn(max = 260.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(list) { p ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(FMColors.CardElevated)
                                .clickable {
                                    if (selectedOutId == null) {
                                        selectedOutId = p.id
                                    } else {
                                        onSubstitute(selectedOutId!!, p.id)
                                        selectedOutId = null
                                        showSubDialog = false
                                    }
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(p.position, color = FMColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp))
                            Text(p.name, color = FMColors.TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            RatingBadge(p.overall)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSubDialog = false; selectedOutId = null }) {
                    Text("Batal", color = FMColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = FMColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
        Text(label, color = FMColors.TextMuted, fontSize = 10.sp)
    }
}
