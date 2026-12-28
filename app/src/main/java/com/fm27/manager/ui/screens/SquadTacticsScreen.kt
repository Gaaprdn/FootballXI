package com.fm27.manager.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fm27.manager.data.*
import com.fm27.manager.ui.components.RatingBadge
import com.fm27.manager.ui.components.SectionHeader
import com.fm27.manager.ui.theme.FMColors

@Composable
fun SquadTacticsScreen(
    save: CareerSave,
    onUpdateTactics: (Formation?, Mentality?, PressingIntensity?, PassingStyle?) -> Unit,
    onSwapStarter: (outId: String, inId: String) -> Unit,
    onRenewContract: (String) -> Unit,
    onSellPlayer: (String) -> Unit
) {
    val club = save.userClub ?: return
    val squad = save.players
        .filter { it.clubId == club.id }
        .sortedWith(compareBy<Player> { it.group.ordinal }.thenByDescending { it.overall })

    var tab by remember { mutableIntStateOf(0) } // 0 = Skuad, 1 = Taktik
    var selectedPlayer by remember { mutableStateOf<Player?>(null) }
    var swapOutId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FMColors.BgDark)
    ) {
        TabRow(
            selectedTabIndex = tab,
            containerColor = FMColors.CardBg,
            contentColor = FMColors.PitchGreen
        ) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Skuad (${squad.size})", fontWeight = FontWeight.Bold) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Taktik & Formasi", fontWeight = FontWeight.Bold) })
        }

        if (tab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(squad) { p ->
                    val isStarter = p.id in club.tactic.startingIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isStarter) FMColors.CardElevated else FMColors.CardBg)
                            .border(
                                1.dp,
                                if (isStarter) FMColors.PitchGreen.copy(alpha = 0.45f) else FMColors.Border,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedPlayer = p }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when (p.group) {
                                        PositionGroup.GK -> FMColors.Amber.copy(alpha = 0.2f)
                                        PositionGroup.DEF -> FMColors.Cyan.copy(alpha = 0.2f)
                                        PositionGroup.MID -> FMColors.PitchGreen.copy(alpha = 0.2f)
                                        PositionGroup.FWD -> FMColors.Red.copy(alpha = 0.2f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(p.position, color = FMColors.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(p.name, color = FMColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (isStarter) {
                                    Spacer(Modifier.width(6.dp))
                                    Text("XI", color = FMColors.PitchGreen, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                }
                                if (p.isYouth) {
                                    Spacer(Modifier.width(6.dp))
                                    Text("YTH", color = FMColors.Gold, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                }
                            }
                            Text(
                                "${p.age} th • ${p.nationality} • Gol ${p.seasonGoals} | Ast ${p.seasonAssists} | Fit ${p.fitness}%",
                                color = FMColors.TextSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                "€${"%.1f".format(p.marketValueM)}M • Gaji €${p.wageK}K/mgg • Kontrak ${p.contractYears} th",
                                color = FMColors.TextMuted,
                                fontSize = 10.sp
                            )
                        }
                        RatingBadge(p.overall)
                    }
                }
            }
        } else {
            val tactic = club.tactic
            val playerMap = squad.associateBy { it.id }
            val bench = squad.filter { it.id !in tactic.startingIds }

            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SectionHeader("Formasi Tim", "Ketuk pemain di lapangan untuk mengganti dengan cadangan")
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(Formation.entries) { f ->
                            FilterChip(
                                selected = tactic.formation == f,
                                onClick = { onUpdateTactics(f, null, null, null) },
                                label = { Text(f.code, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }
                }

                // Visual 2D Tactics Pitch
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.5.dp, FMColors.PitchGreen.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    ) {
                        PitchBackgroundCanvas()
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val w = maxWidth
                            val h = maxHeight
                            tactic.formation.coords.forEachIndexed { idx, (nx, ny) ->
                                val pid = tactic.startingIds.getOrNull(idx)
                                val p = pid?.let { playerMap[it] }
                                val leftDp = (w * nx) - 28.dp
                                val topDp = (h * ny) - 20.dp
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .offset(x = leftDp, y = topDp)
                                        .width(56.dp)
                                        .clickable { if (pid != null) swapOutId = pid }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(if (idx == 0) FMColors.Amber else FMColors.Cyan)
                                            .border(1.5.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = p?.overall?.toString() ?: "-",
                                            color = FMColors.BgDark,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                    Text(
                                        text = p?.name?.substringAfterLast(" ")?.take(7) ?: "?",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        modifier = Modifier
                                            .background(Color(0xAA0B0F19), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    SectionHeader("Mentalitas")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(Mentality.entries) { m ->
                            FilterChip(
                                selected = tactic.mentality == m,
                                onClick = { onUpdateTactics(null, m, null, null) },
                                label = { Text(m.label, fontSize = 12.sp) }
                            )
                        }
                    }
                }

                item {
                    SectionHeader("Pressing & Gaya Operan")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PressingIntensity.entries) { pr ->
                            FilterChip(
                                selected = tactic.pressing == pr,
                                onClick = { onUpdateTactics(null, null, pr, null) },
                                label = { Text(pr.label, fontSize = 12.sp) }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PassingStyle.entries) { ps ->
                            FilterChip(
                                selected = tactic.passingStyle == ps,
                                onClick = { onUpdateTactics(null, null, null, ps) },
                                label = { Text(ps.label, fontSize = 12.sp) }
                            )
                        }
                    }
                }

                item {
                    SectionHeader("Pemain Cadangan (${bench.size})")
                }
                items(bench) { b ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(FMColors.CardBg)
                            .border(1.dp, FMColors.Border, RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(b.position, color = FMColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(36.dp))
                        Text(b.name, color = FMColors.TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        RatingBadge(b.overall)
                    }
                }
            }

            if (swapOutId != null) {
                val outPlayer = playerMap[swapOutId]
                AlertDialog(
                    onDismissRequest = { swapOutId = null },
                    containerColor = FMColors.CardBg,
                    title = { Text("Ganti ${outPlayer?.name ?: "Pemain"}", color = FMColors.TextPrimary, fontWeight = FontWeight.Bold) },
                    text = {
                        LazyColumn(modifier = Modifier.heightIn(max = 280.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(bench) { sub ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(FMColors.CardElevated)
                                        .clickable {
                                            onSwapStarter(swapOutId!!, sub.id)
                                            swapOutId = null
                                        }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(sub.position, color = FMColors.Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(38.dp))
                                    Text(sub.name, color = FMColors.TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                    RatingBadge(sub.overall)
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { swapOutId = null }) { Text("Tutup", color = FMColors.TextSecondary) }
                    }
                )
            }
        }
    }

    if (selectedPlayer != null) {
        val p = selectedPlayer!!
        AlertDialog(
            onDismissRequest = { selectedPlayer = null },
            containerColor = FMColors.CardBg,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text(p.name, color = FMColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                        Text("${p.position} • ${p.age} th • ${p.nationality}", color = FMColors.TextSecondary, fontSize = 12.sp)
                    }
                    RatingBadge(p.overall)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Potensi: ${p.potential}  |  Moral: ${p.morale}%  |  Fisik: ${p.fitness}%", color = FMColors.Gold, fontSize = 12.sp)
                    HorizontalDivider(color = FMColors.Border)
                    AttrRow("Menyerang", p.attacking, "Operan", p.passing)
                    AttrRow("Bertahan", p.defending, "Kecepatan", p.pace)
                    AttrRow("Stamina", p.stamina, "Kiper", p.goalkeeping)
                    HorizontalDivider(color = FMColors.Border)
                    Text("Musim Ini: ${p.seasonAppearances} Main • ${p.seasonGoals} Gol • ${p.seasonAssists} Ast • Avg ${"%.2f".format(p.avgRating)}", color = FMColors.TextPrimary, fontSize = 12.sp)
                    Text("Karir Total: ${p.careerAppearances} Main • ${p.careerGoals} Gol • ${p.careerAssists} Ast", color = FMColors.Cyan, fontSize = 12.sp)
                    Text("Nilai Pasar: €${"%.1f".format(p.marketValueM)}M • Gaji: €${p.wageK}K/mgg", color = FMColors.TextSecondary, fontSize = 12.sp)
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { onRenewContract(p.id); selectedPlayer = null }) {
                        Text("Perpanjang", color = FMColors.PitchGreen, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { onSellPlayer(p.id); selectedPlayer = null }) {
                        Text("Jual", color = FMColors.Red, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedPlayer = null }) { Text("Tutup", color = FMColors.TextSecondary) }
            }
        )
    }
}

@Composable
private fun AttrRow(l1: String, v1: Int, l2: String, v2: Int) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("$l1: $v1", color = FMColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Text("$l2: $v2", color = FMColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun PitchBackgroundCanvas(modifier: Modifier = Modifier.fillMaxSize()) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stripes = 10
        val stripeH = h / stripes
        for (i in 0 until stripes) {
            drawRect(
                color = if (i % 2 == 0) FMColors.PitchDark else FMColors.PitchStripe,
                topLeft = Offset(0f, i * stripeH),
                size = Size(w, stripeH)
            )
        }
        val lineColor = Color.White.copy(alpha = 0.55f)
        val stroke = Stroke(width = 2.5f)
        // Outer boundary
        drawRect(lineColor, topLeft = Offset(10f, 10f), size = Size(w - 20f, h - 20f), style = stroke)
        // Halfway line
        drawLine(lineColor, Offset(10f, h / 2f), Offset(w - 10f, h / 2f), strokeWidth = 2.5f)
        // Center circle
        drawCircle(lineColor, radius = w * 0.14f, center = Offset(w / 2f, h / 2f), style = stroke)
        drawCircle(lineColor, radius = 4f, center = Offset(w / 2f, h / 2f))
        // Penalty boxes
        val boxW = w * 0.52f
        val boxH = h * 0.16f
        drawRect(lineColor, Offset((w - boxW) / 2f, 10f), Size(boxW, boxH), style = stroke)
        drawRect(lineColor, Offset((w - boxW) / 2f, h - boxH - 10f), Size(boxW, boxH), style = stroke)
    }
}
