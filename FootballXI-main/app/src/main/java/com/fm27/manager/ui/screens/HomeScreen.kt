package com.fm27.manager.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fm27.manager.data.CareerSave
import com.fm27.manager.engine.SeasonEngine
import com.fm27.manager.ui.components.*
import com.fm27.manager.ui.theme.FMColors

/**
 * Landscape Football Manager dashboard matching the reference Home Menu photo.
 */
@Composable
fun HomeScreen(
    save: CareerSave,
    onPlayNextMatch: () -> Unit,
    onSimulateWeek: () -> Unit,
    onStartNextSeason: () -> Unit,
    onOpenSquad: () -> Unit = {},
    onOpenTactics: () -> Unit = {},
    onOpenTransfers: () -> Unit = {},
    onOpenLeagues: () -> Unit = {},
    onOpenClub: () -> Unit = {}
) {
    val club = save.userClub ?: return
    val league = save.userLeague
    val standings = league?.let { SeasonEngine.getLeagueStandings(save, it.id) } ?: emptyList()
    val position = standings.indexOfFirst { it.id == club.id }.let { if (it >= 0) it + 1 else 1 }

    val squad = save.players.filter { it.clubId == club.id }
    val avgAge = if (squad.isNotEmpty()) squad.map { it.age }.average() else 24.5
    val injuredCount = squad.count { it.injuryWeeks > 0 }
    val avgMorale = if (squad.isNotEmpty()) squad.map { it.morale }.average() else 80.0
    val moraleLabel = when {
        avgMorale >= 82 -> "Superb"
        avgMorale >= 70 -> "Good"
        avgMorale >= 55 -> "Okay"
        else -> "Low"
    }
    val totalWageK = squad.sumOf { it.wageK }

    val nextFixture = save.fixtures.firstOrNull {
        it.matchday == save.currentWeek && !it.played &&
            (it.homeClubId == club.id || it.awayClubId == club.id)
    }
    val isHome = nextFixture?.homeClubId == club.id
    val opponent = nextFixture?.let { fx ->
        val oppId = if (fx.homeClubId == club.id) fx.awayClubId else fx.homeClubId
        save.clubs.find { it.id == oppId }
    }

    val topTarget = save.players
        .filter { it.clubId != club.id && it.clubId != null && it.marketValueM <= club.transferBudgetM }
        .maxByOrNull { it.overall }

    val clubPrimary = parseHexColor(club.primaryColorHex, FMColors.Red)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0F2230), Color(0xFF09151F), Color(0xFF071018))
                )
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // ─── TOP HEADER BAR ────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Club Identity (Left)
            Row(
                modifier = Modifier.weight(0.95f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(clubPrimary.copy(alpha = 0.25f), Color.Transparent)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    ClubBadge(
                        shortName = club.shortName,
                        primaryHex = club.primaryColorHex,
                        secondaryHex = club.secondaryColorHex,
                        size = 58.dp,
                        clubId = club.id
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = club.name.uppercase(),
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Rank: #${position} • ${league?.name ?: "-"}",
                        color = FMColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Season ${save.seasonLabel}",
                            color = FMColors.TextMuted,
                            fontSize = 10.sp
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(Color(0xFF142836))
                                .border(0.75.dp, FMColors.Border, RoundedCornerShape(5.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = FMColors.TextSecondary, modifier = Modifier.size(10.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "PEKAN ${save.currentWeek}/${save.totalWeeks}",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // Right Stacked Info Bars
            Column(
                modifier = Modifier.weight(1.25f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Upper bar: Manager | Board | Transfer Budget | Wage Budget | Inbox
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xE8132635))
                        .border(1.dp, FMColors.Border, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(FMColors.CardElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Column {
                            Text(save.manager.name.uppercase(), color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                            Text(
                                "BOARD: ${club.boardConfidence}%",
                                color = if (club.boardConfidence >= 65) FMColors.PitchGreen else FMColors.Gold,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = FMColors.PitchGreen, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Column {
                            Text("TRANSFER BUDGET", color = FMColors.TextMuted, fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                            Text("€${"%.1f".format(club.transferBudgetM)}M", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Paid, contentDescription = null, tint = FMColors.Cyan, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Column {
                            Text("WAGE BUDGET", color = FMColors.TextMuted, fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                            Text("€${club.wageBudgetK}K/wk", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF1A3142))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Email, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Inbox", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                        if (save.news.isNotEmpty()) {
                            Spacer(Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(FMColors.Red),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(save.news.size.coerceAtMost(9).toString(), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }

                // Lower bar: Next Match
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xE8132635), Color(0xE8183446))
                            )
                        )
                        .border(1.dp, FMColors.Border, RoundedCornerShape(8.dp))
                        .clickable {
                            if (save.seasonEnded) onStartNextSeason() else onPlayNextMatch()
                        }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (save.seasonEnded) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = FMColors.Gold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "MUSIM ${save.seasonLabel} SELESAI • Posisi #$position (${club.points} pts)",
                            color = FMColors.Gold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f)
                        )
                    } else if (opponent != null) {
                        ClubBadge(opponent.shortName, opponent.primaryColorHex, opponent.secondaryColorHex, 22.dp, opponent.id)
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("NEXT MATCH", color = FMColors.TextMuted, fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "vs ${opponent.name} (${if (isHome) "H" else "A"}) • Pekan ${save.currentWeek}",
                                color = Color.White,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Text("Tidak ada jadwal minggu ini", color = FMColors.TextSecondary, fontSize = 10.5.sp, modifier = Modifier.weight(1f))
                    }

                    // Action mini buttons
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(FMColors.PitchGreen.copy(alpha = 0.2f))
                            .border(0.75.dp, FMColors.PitchGreen.copy(alpha = 0.6f), RoundedCornerShape(5.dp))
                            .clickable { onSimulateWeek() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.FastForward, contentDescription = "Sim", tint = FMColors.PitchGreen, modifier = Modifier.size(13.dp))
                    }
                    Spacer(Modifier.width(5.dp))
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(0xFF1A3142))
                            .clickable { onOpenClub() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Club", tint = FMColors.TextSecondary, modifier = Modifier.size(13.dp))
                    }
                }
            }
        }

        // ─── 3x2 GLASSY DASHBOARD GRID ─────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ROW 1: INBOX | CLUB & SQUAD | TRANSFERS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.18f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Card 1: PESAN / INBOX
                FMGlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    DashboardCardHeader(
                        icon = Icons.Default.Email,
                        iconTint = FMColors.TextPrimary,
                        title = "PESAN",
                        subtitle = "INBOX (${save.news.size})"
                    )
                    Spacer(Modifier.height(6.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        save.news.take(3).forEachIndexed { idx, item ->
                            val dotColor = when (idx) {
                                0 -> FMColors.Red
                                1 -> FMColors.PitchGreen
                                else -> FMColors.Cyan
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                Spacer(Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = item.title,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.body,
                                        color = FMColors.TextSecondary,
                                        fontSize = 9.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    DashboardButton("GO TO INBOX (${save.news.size})", Modifier.fillMaxWidth()) {
                        onOpenClub()
                    }
                }

                // Card 2: KLUB & SQUAD
                FMGlassCard(
                    modifier = Modifier
                        .weight(1.12f)
                        .fillMaxHeight()
                ) {
                    DashboardCardHeader(
                        icon = Icons.Default.Checkroom,
                        iconTint = clubPrimary,
                        title = "KLUB & SQUAD",
                        subtitle = "(${club.name.uppercase()})"
                    )
                    Spacer(Modifier.height(5.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            MiniInfoLine("Squad Size:", "${squad.size} Players")
                            MiniInfoLine("Avg Age:", "%.1f".format(avgAge))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Form: ", color = FMColors.TextSecondary, fontSize = 9.5.sp)
                                if (club.form.isEmpty()) {
                                    Text("-", color = FMColors.TextMuted, fontSize = 9.5.sp)
                                } else {
                                    club.form.takeLast(5).forEach { r ->
                                        val c = if (r == "W") FMColors.PitchGreen else if (r == "D") FMColors.Gold else FMColors.Red
                                        Text("$r ", color = c, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                            MiniInfoLine("Injuries:", injuredCount.toString(), if (injuredCount > 0) FMColors.Red else FMColors.PitchGreen)
                            MiniInfoLine("Morale:", moraleLabel, FMColors.PitchGreen)
                        }
                        // Miniature formation pitch graphic
                        Box(
                            modifier = Modifier
                                .width(92.dp)
                                .height(68.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, FMColors.Border, RoundedCornerShape(6.dp))
                                .clickable { onOpenTactics() }
                        ) {
                            HorizontalPitchCanvas(compact = true)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val coords = club.tactic.formation.coords
                                coords.forEachIndexed { idx, (nx, ny) ->
                                    // Map vertical coords to horizontal pitch (attacking right)
                                    val hx = 1f - ny
                                    val hy = nx
                                    val col = if (idx == 0) FMColors.PitchGreen else clubPrimary
                                    drawCircle(Color.White, 4.8f, Offset(size.width * hx, size.height * hy))
                                    drawCircle(col, 3.6f, Offset(size.width * hx, size.height * hy))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        DashboardButton("FIRST TEAM", Modifier.weight(1f)) { onOpenSquad() }
                        DashboardButton("TACTICS", Modifier.weight(1f)) { onOpenTactics() }
                        DashboardButton("DEPTH", Modifier.weight(0.8f)) { onOpenSquad() }
                    }
                }

                // Card 3: BURSA TRANSFER
                FMGlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    DashboardCardHeader(
                        icon = Icons.Default.SwapHoriz,
                        iconTint = FMColors.PitchGreen,
                        title = "BURSA TRANSFER",
                        subtitle = "TRANSFERS"
                    )
                    Spacer(Modifier.height(5.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        MiniInfoLine("Budget:", "€${"%.1f".format(club.transferBudgetM)}M remaining", FMColors.PitchGreen)
                        MiniInfoLine("Shortlist:", "${save.shortlistPlayerIds.size} targets • ${save.transferHistory.size} deals")
                        if (topTarget != null) {
                            MiniInfoLine(
                                "Top Target:",
                                "${topTarget.name.substringAfterLast(" ")} (${topTarget.overall}, €${"%.1f".format(topTarget.marketValueM)}M)",
                                FMColors.Gold
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(FMColors.PitchGreen.copy(alpha = 0.14f))
                                .border(0.75.dp, FMColors.PitchGreen.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = null, tint = FMColors.PitchGreen, modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "Transfer window: OPEN",
                                color = FMColors.PitchGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        DashboardButton("MARKET", Modifier.weight(1f)) { onOpenTransfers() }
                        DashboardButton("SCOUTING", Modifier.weight(1f)) { onOpenTransfers() }
                        DashboardButton("SHORTLIST", Modifier.weight(1f)) { onOpenTransfers() }
                    }
                }
            }

            // ROW 2: TRAINING | FINANCES | SCHEDULE & TABLE
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.86f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Card 4: LATIHAN & PEMAIN MUDA
                FMGlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onOpenClub() }
                ) {
                    DashboardCardHeader(
                        icon = Icons.Default.FitnessCenter,
                        iconTint = FMColors.Amber,
                        title = "LATIHAN & PEMAIN MUDA",
                        subtitle = "Training & Youth Academy"
                    )
                    Spacer(Modifier.height(6.dp))
                    MiniInfoLine("Training Focus:", club.trainingFocus.label, FMColors.Cyan)
                    MiniInfoLine("Youth Players:", "${squad.count { it.isYouth }} prospects in squad")
                    MiniInfoLine("Next Session:", club.trainingFocus.desc, FMColors.TextSecondary)
                }

                // Card 5: KEUANGAN & SPONSOR
                FMGlassCard(
                    modifier = Modifier
                        .weight(1.12f)
                        .fillMaxHeight()
                        .clickable { onOpenClub() }
                ) {
                    DashboardCardHeader(
                        icon = Icons.Default.Paid,
                        iconTint = FMColors.Gold,
                        title = "KEUANGAN & SPONSOR",
                        subtitle = "Finances & Board"
                    )
                    Spacer(Modifier.height(6.dp))
                    MiniInfoLine("Club Balance:", "€${"%.1f".format(club.balanceM)}M", FMColors.PitchGreen)
                    MiniInfoLine("Sponsor Income:", "€${"%.1f".format(club.sponsorIncomePerMonthM)}M / month", FMColors.Cyan)
                    MiniInfoLine("Weekly Payroll:", "€${totalWageK}K / €${club.wageBudgetK}K")
                    MiniInfoLine("Board Target:", club.boardObjective, FMColors.Gold)
                }

                // Card 6: JADWAL & KLASEMEN
                FMGlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onOpenLeagues() }
                ) {
                    DashboardCardHeader(
                        icon = Icons.Default.CalendarMonth,
                        iconTint = FMColors.Cyan,
                        title = "JADWAL & KLASEMEN",
                        subtitle = "Schedule & League Table"
                    )
                    Spacer(Modifier.height(4.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        standings.take(3).forEachIndexed { idx, rowClub ->
                            val isUser = rowClub.id == club.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (isUser) FMColors.PitchGreen.copy(alpha = 0.14f) else Color.Transparent)
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${idx + 1}.",
                                    color = if (idx == 0) FMColors.PitchGreen else FMColors.TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.width(18.dp)
                                )
                                ClubBadge(rowClub.shortName, rowClub.primaryColorHex, rowClub.secondaryColorHex, 16.dp, rowClub.id)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    rowClub.name,
                                    color = if (isUser) Color.White else FMColors.TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = if (isUser) FontWeight.ExtraBold else FontWeight.Medium,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${rowClub.points} pts",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardCardHeader(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(7.dp))
        Column {
            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black, maxLines = 1)
            Text(subtitle, color = FMColors.TextMuted, fontSize = 8.5.sp, maxLines = 1)
        }
    }
}

@Composable
private fun MiniInfoLine(label: String, value: String, valueColor: Color = Color.White) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("$label ", color = FMColors.TextSecondary, fontSize = 9.5.sp, maxLines = 1)
        Text(
            value,
            color = valueColor,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DashboardButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(25.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF1A3344))
            .border(0.75.dp, Color(0xFF33566E), RoundedCornerShape(6.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
