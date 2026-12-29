package com.fm27.manager.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fm27.manager.data.CareerSave
import com.fm27.manager.data.Club
import com.fm27.manager.data.LiveMatchState
import com.fm27.manager.data.Mentality
import com.fm27.manager.data.Player
import com.fm27.manager.data.PositionGroup
import com.fm27.manager.ui.components.ClubBadge
import com.fm27.manager.ui.components.RatingBadge
import com.fm27.manager.ui.components.parseHexColor
import com.fm27.manager.ui.theme.FMColors
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

private enum class MatchScreenMode {
    PREMATCH,
    LIVE_OVERVIEW,
    ACTION_2D
}

/**
 * Complete 21:9 Compact Prematch -> Live Overview Hub -> 2D Stadium Action flow
 * styled strictly to fit 1 landscape screen without overflow.
 */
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
    var mode by remember { mutableStateOf(MatchScreenMode.PREMATCH) }
    var autoHighlights by remember { mutableStateOf(true) }
    var muted by remember { mutableStateOf(false) }
    var showSubDialog by remember { mutableStateOf(false) }
    var selectedOutId by remember { mutableStateOf<String?>(null) }
    var showMentalityMenu by remember { mutableStateOf(false) }
    var prevBallPos by remember { mutableStateOf(0.5f to 0.5f) }
    var lastAutoEventKey by remember { mutableStateOf("") }
    var showGoalBanner by remember { mutableStateOf(false) }

    val homeClub = save.clubs.find { it.id == match.homeClubId }
    val awayClub = save.clubs.find { it.id == match.awayClubId }
    val leagueName = (save.leagues.find { it.id == homeClub?.leagueId } ?: save.userLeague)?.name?.uppercase() ?: "LIGA"

    val homeColor = parseHexColor(match.homeColorHex, Color(0xFF2B6CB0))
    val awayColor = parseHexColor(match.awayColorHex, Color(0xFFB31212))

    val userLineupIds = if (match.isUserHome) match.homeLineup else match.awayLineup
    val userSquad = save.players.filter { it.clubId == save.userClubId }
    val onPitch = userSquad.filter { it.id in userLineupIds }
    val bench = userSquad.filter { it.id !in userLineupIds }

    val ballHX = (1f - match.ballY).coerceIn(0.05f, 0.95f)
    val ballHY = match.ballX.coerceIn(0.08f, 0.92f)

    LaunchedEffect(match.minute) {
        prevBallPos = ballHX to ballHY
    }

    // Automatically open 2D stadium highlights on key events (if autoHighlights is enabled)
    val latestEvent = match.events.firstOrNull()
    LaunchedEffect(latestEvent?.minute, latestEvent?.type, latestEvent?.text, mode, autoHighlights) {
        if (latestEvent == null || match.minute == 0) return@LaunchedEffect
        val key = "${latestEvent.minute}_${latestEvent.type}_${latestEvent.text.take(12)}"
        if (key != lastAutoEventKey) {
            lastAutoEventKey = key
            if (latestEvent.type == "GOAL") {
                showGoalBanner = true
                if (autoHighlights && mode == MatchScreenMode.LIVE_OVERVIEW) {
                    mode = MatchScreenMode.ACTION_2D
                }
            } else if (autoHighlights && mode == MatchScreenMode.LIVE_OVERVIEW && latestEvent.type in listOf("SAVE", "CHANCE", "RED")) {
                mode = MatchScreenMode.ACTION_2D
            }
        }
    }

    // Auto-hide goal celebration overlay after a few seconds
    LaunchedEffect(showGoalBanner, match.lastGoalMinute) {
        if (showGoalBanner) {
            delay(4500L)
            showGoalBanner = false
        }
    }

    when (mode) {
        MatchScreenMode.PREMATCH -> {
            PrematchBroadcastScreen(
                save = save,
                match = match,
                onStartMatch = {
                    mode = MatchScreenMode.LIVE_OVERVIEW
                    if (speed == 0) onSetSpeed(1)
                }
            )
        }
        MatchScreenMode.ACTION_2D -> {
            Stadium2DActionScreen(
                leagueName = leagueName,
                match = match,
                save = save,
                homeColor = homeColor,
                awayColor = awayColor,
                speed = speed,
                muted = muted,
                ballHX = ballHX,
                ballHY = ballHY,
                prevBallPos = prevBallPos,
                showGoalBanner = showGoalBanner,
                onToggleMute = { muted = !muted },
                onSetSpeed = { onSetSpeed(it) },
                onSkipHighlight = {
                    showGoalBanner = false
                    mode = MatchScreenMode.LIVE_OVERVIEW
                },
                onSkipAll = {
                    autoHighlights = false
                    showGoalBanner = false
                    mode = MatchScreenMode.LIVE_OVERVIEW
                }
            )
        }
        MatchScreenMode.LIVE_OVERVIEW -> {
            LiveMatchOverviewHub(
                leagueName = leagueName,
                match = match,
                save = save,
                homeClub = homeClub,
                awayClub = awayClub,
                homeColor = homeColor,
                awayColor = awayColor,
                speed = speed,
                autoHighlights = autoHighlights,
                ballHX = ballHX,
                ballHY = ballHY,
                showMentalityMenu = showMentalityMenu,
                onOpenPrematch = { mode = MatchScreenMode.PREMATCH },
                onOpen2DAction = { mode = MatchScreenMode.ACTION_2D },
                onToggleAutoHighlights = { autoHighlights = !autoHighlights },
                onSetSpeed = { onSetSpeed(it) },
                onToggleMentalityMenu = { showMentalityMenu = !showMentalityMenu },
                onSelectMentality = {
                    onSetMentality(it)
                    showMentalityMenu = false
                },
                onOpenTactics = { showSubDialog = true },
                onSkipToEnd = { onSkipToEnd() },
                onFinishMatch = { onFinishMatch() }
            )
        }
    }

    if (showSubDialog) {
        TacticsAndSubsDialog(
            match = match,
            onPitch = onPitch,
            bench = bench,
            selectedOutId = selectedOutId,
            onSelectOut = { selectedOutId = it },
            onSubstitute = { outId, inId ->
                onSubstitute(outId, inId)
                selectedOutId = null
                showSubDialog = false
            },
            onShout = {
                onShout(it)
                showSubDialog = false
            },
            onDismiss = {
                showSubDialog = false
                selectedOutId = null
            }
        )
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// LIVE MATCH OVERVIEW HUB (Reference Screenshot 4 — 21:9 Compact)
// ═══════════════════════════════════════════════════════════════════════════
@Composable
private fun LiveMatchOverviewHub(
    leagueName: String,
    match: LiveMatchState,
    save: CareerSave,
    homeClub: Club?,
    awayClub: Club?,
    homeColor: Color,
    awayColor: Color,
    speed: Int,
    autoHighlights: Boolean,
    ballHX: Float,
    ballHY: Float,
    showMentalityMenu: Boolean,
    onOpenPrematch: () -> Unit,
    onOpen2DAction: () -> Unit,
    onToggleAutoHighlights: () -> Unit,
    onSetSpeed: (Int) -> Unit,
    onToggleMentalityMenu: () -> Unit,
    onSelectMentality: (Mentality) -> Unit,
    onOpenTactics: () -> Unit,
    onSkipToEnd: () -> Unit,
    onFinishMatch: () -> Unit
) {
    val latestEvent = match.events.firstOrNull()
    val playerMap = remember(save.players) { save.players.associateBy { it.id } }

    // Compute simple live win probability from score, shots, and momentum
    val (homeWinPct, drawPct, awayWinPct) = remember(match.homeGoals, match.awayGoals, match.homeShots, match.awayShots, match.minute) {
        val goalDiff = (match.homeGoals - match.awayGoals) * 28
        val shotDiff = (match.homeShots - match.awayShots) * 3
        val timeFactor = 0.65f + (match.minute / 90f) * 0.6f
        val rawHome = (42 + (goalDiff + shotDiff) * timeFactor).roundToInt().coerceIn(6, 88)
        val rawDraw = (30 - abs(match.homeGoals - match.awayGoals) * 9 - (match.minute / 15)).coerceIn(6, 36)
        val away = (100 - rawHome - rawDraw).coerceIn(5, 88)
        val home = (100 - away - rawDraw).coerceIn(5, 88)
        Triple(home, rawDraw, away)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1116))
    ) {
        // ─── 1. TOP RED BROADCAST PHASE STRIP ──────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF7B0909), Color(0xFF5D0707), Color(0xFF490606))
                    )
                )
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left LANGSUNG dot
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(modifier = Modifier.size(6.dp).background(Color.White))
                Text(
                    text = if (match.finished) "SELESAI" else "LANGSUNG",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.7.sp
                )
            }

            // Center phase tabs
            val activePhase = when {
                match.finished -> 3
                match.minute <= 45 -> 1
                else -> 2
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                PhasePill(num = "✓", label = "PRATINJAU", isDone = true, isActive = false, onClick = onOpenPrematch)
                PhasePill(num = "2", label = "BABAK PERTAMA", isDone = activePhase > 1, isActive = activePhase == 1, onClick = {})
                PhasePill(num = "3", label = "BABAK KEDUA", isDone = activePhase > 2, isActive = activePhase == 2, onClick = {})
                PhasePill(num = "4", label = "TERAKHIR", isDone = false, isActive = activePhase == 3, onClick = {})
            }

            // Right league label
            Text(
                text = leagueName,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp,
                maxLines = 1
            )
        }

        // ─── 2. SCOREBOARD HEADER ───────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(Color(0xFF171B22))
                .border(0.5.dp, Color(0x28FFFFFF))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home side
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClubBadge(match.homeShort, match.homeColorHex, "#FFFFFF", 30.dp, match.homeClubId)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = match.homeName,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "KANDANG",
                        color = Color(0xFF8C97A6),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                }
            }

            // Center score boxes + clock
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScoreBox(score = match.homeGoals, accent = homeColor)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(56.dp)
                ) {
                    Text(
                        text = if (match.finished) "FT" else "${match.minute}'",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFF2D3542))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((match.minute / 90f).coerceIn(0.03f, 1f))
                                .fillMaxHeight()
                                .background(Color.White)
                        )
                    }
                }
                ScoreBox(score = match.awayGoals, accent = awayColor)
            }

            // Away side
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = match.awayName,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "TANDANG",
                        color = Color(0xFF8C97A6),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                }
                Spacer(Modifier.width(8.dp))
                ClubBadge(match.awayShort, match.awayColorHex, "#FFFFFF", 30.dp, match.awayClubId)
            }
        }

        // ─── 3. MAIN SPLIT: LEFT LIVE RATINGS PITCH | RIGHT ANALYTICS ───────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // LEFT: PERINGKAT LANGSUNG + Possession bar + Dual-team Rating Pitch
            Column(
                modifier = Modifier
                    .weight(1.65f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Header strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "PERINGKAT LANGSUNG",
                        color = Color(0xFF8C97A6),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("${match.homePossessionPct}%", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                        Row(
                            modifier = Modifier
                                .width(110.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0xFF222933))
                        ) {
                            val hp = (match.homePossessionPct / 100f).coerceIn(0.15f, 0.85f)
                            Box(Modifier.weight(hp).fillMaxHeight().background(Color(0xFF8BB8E8)))
                            Box(Modifier.weight(1f - hp).fillMaxHeight().background(Color(0xFFD62828)))
                        }
                        Text("${match.awayPossessionPct}%", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                        Text(
                            text = "PENGUASAAN BOLA",
                            color = Color(0xFF8C97A6),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Dual-team Live Rating Pitch
                LiveRatingsPitch(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .border(1.dp, Color(0xFF2A3B2E), RoundedCornerShape(4.dp)),
                    match = match,
                    homeClub = homeClub,
                    awayClub = awayClub,
                    playerMap = playerMap,
                    ballHX = ballHX,
                    ballHY = ballHY
                )
            }

            // RIGHT: SERANGAN BERBAHAYA + KEMENANGAN + Commentary card
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Dangerous attacks momentum chart
                val momentum = match.momentumHistory
                val lastMom = momentum.lastOrNull() ?: 0
                val momStatus = when {
                    lastMom > 35 -> "${match.homeShort} menekan"
                    lastMom < -35 -> "${match.awayShort} menekan"
                    else -> "Seimbang"
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.05f)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF151921))
                        .border(0.75.dp, Color(0x28FFFFFF), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SERANGAN BERBAHAYA",
                            color = Color(0xFF8C97A6),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = momStatus,
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    MomentumBarChart(
                        history = momentum,
                        homeColor = Color(0xFF8BB8E8),
                        awayColor = Color(0xFFE05252),
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    )
                }

                // Win probability bar card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF151921))
                        .border(0.75.dp, Color(0x28FFFFFF), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("KEMENANGAN", color = Color(0xFF8C97A6), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                            val leadPct = if (match.isUserHome) homeWinPct else awayWinPct
                            Text("$leadPct%", color = Color(0xFF4ADE80), fontSize = 13.sp, fontWeight = FontWeight.Black)
                        }
                        val losePct = if (match.isUserHome) awayWinPct else homeWinPct
                        Text(
                            text = "Seri $drawPct% · Kekal. $losePct%",
                            color = Color(0xFFCBD5E1),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFF222933))
                    ) {
                        Box(Modifier.weight((awayWinPct.toFloat()).coerceAtLeast(1f)).fillMaxHeight().background(Color(0xFFD64545)))
                        Box(Modifier.weight((drawPct.toFloat()).coerceAtLeast(1f)).fillMaxHeight().background(Color(0xFF6B7280)))
                        Box(Modifier.weight((homeWinPct.toFloat()).coerceAtLeast(1f)).fillMaxHeight().background(Color(0xFF8BB8E8)))
                    }
                }

                // Latest commentary box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.95f)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF1E242E))
                        .border(0.75.dp, Color(0x448B9BB4), RoundedCornerShape(4.dp))
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    val ev = latestEvent
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "${ev?.minute ?: match.minute}'",
                            color = if (ev?.type == "GOAL") Color(0xFF4ADE80) else Color(0xFF9AA5B4),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = ev?.text ?: "Pertandingan sedang berlangsung...",
                            color = if (ev?.type == "GOAL") Color.White else Color(0xFFE2E8F0),
                            fontSize = 9.5.sp,
                            lineHeight = 12.5.sp,
                            fontWeight = if (ev?.type == "GOAL") FontWeight.ExtraBold else FontWeight.Medium,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // ─── 4. BOTTOM CONTROLS BAR (Single Line, 21:9 Compact) ─────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(Color(0xFF12161D))
                .border(0.75.dp, Color(0x28FFFFFF))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // MENTALITAS dropdown selector
            Box(modifier = Modifier.weight(1.35f).fillMaxHeight()) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF1E242D))
                        .border(0.75.dp, Color(0x38FFFFFF), RoundedCornerShape(3.dp))
                        .clickable { onToggleMentalityMenu() }
                        .padding(horizontal = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("MENTALITAS", color = Color(0xFF8C97A6), fontSize = 6.5.sp, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = match.userMentality.label.uppercase(),
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ArrowDropUp,
                        contentDescription = null,
                        tint = Color(0xFFCBD5E1),
                        modifier = Modifier.size(16.dp)
                    )
                }
                DropdownMenu(
                    expanded = showMentalityMenu,
                    onDismissRequest = onToggleMentalityMenu,
                    modifier = Modifier.background(Color(0xFF1B222C))
                ) {
                    Mentality.entries.forEach { ment ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = ment.label.uppercase(),
                                    color = if (ment == match.userMentality) FMColors.PitchGreen else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            onClick = { onSelectMentality(ment) }
                        )
                    }
                }
            }

            // AKSI 2D button (opens full stadium 2D view)
            Row(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF1E242D))
                    .border(0.75.dp, Color(0x38FFFFFF), RoundedCornerShape(3.dp))
                    .clickable { onOpen2DAction() }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = null,
                    tint = Color(0xFFE05252),
                    modifier = Modifier.size(14.dp)
                )
                Column {
                    Text("AKSI 2D", color = Color(0xFF8C97A6), fontSize = 6.5.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        text = if (autoHighlights) "PENTING" else "MANUAL",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
            }

            // Speed buttons: ×1 | ×2 | ×3
            Row(
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF1A1F27))
                    .border(0.75.dp, Color(0x38FFFFFF), RoundedCornerShape(3.dp))
            ) {
                listOf(1, 2, 3).forEach { s ->
                    val isSel = speed == s
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .fillMaxHeight()
                            .background(if (isSel) Color(0xFFA81212) else Color.Transparent)
                            .clickable { onSetSpeed(s) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "×$s",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // TAKTIK X/5
            Box(
                modifier = Modifier
                    .weight(0.72f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF191E26))
                    .border(0.75.dp, Color(0x55FFFFFF), RoundedCornerShape(3.dp))
                    .clickable { onOpenTactics() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "TAKTIK ${match.userSubsUsed}/${match.maxSubs}",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }

            // SIM CEPAT
            Box(
                modifier = Modifier
                    .weight(0.68f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF191E26))
                    .border(0.75.dp, Color(0x55FFFFFF), RoundedCornerShape(3.dp))
                    .clickable {
                        if (!match.finished) onSkipToEnd() else onFinishMatch()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SIM CEPAT",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }

            // JEDA / LANJUT / SELESAI
            Box(
                modifier = Modifier
                    .weight(0.72f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (match.finished) Color(0xFF14B87A) else Color(0xFFA81212))
                    .clickable {
                        when {
                            match.finished -> onFinishMatch()
                            speed == 0 -> onSetSpeed(1)
                            else -> onSetSpeed(0)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when {
                        match.finished -> "SELESAI"
                        speed == 0 -> "LANJUT"
                        else -> "JEDA"
                    },
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp
                )
            }
        }
    }
}

@Composable
private fun PhasePill(
    num: String,
    label: String,
    isDone: Boolean,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .height(19.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(if (isActive) Color.White else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    when {
                        isDone -> Color(0xFF16C65B)
                        isActive -> Color(0xFFF3D1D1)
                        else -> Color(0x33FFFFFF)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = num,
                color = if (isActive) Color(0xFF8C1414) else if (isDone) Color(0xFF06210E) else Color.White,
                fontSize = 7.5.sp,
                fontWeight = FontWeight.Black
            )
        }
        Text(
            text = label,
            color = if (isActive) Color(0xFF111827) else Color.White.copy(alpha = 0.72f),
            fontSize = 8.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
    }
}

@Composable
private fun ScoreBox(score: Int, accent: Color) {
    Column(
        modifier = Modifier
            .width(34.dp)
            .height(34.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(2.dp))
        Text(
            text = score.toString(),
            color = Color(0xFF111827),
            fontSize = 18.sp,
            fontWeight = FontWeight.Black
        )
        Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(accent))
    }
}

@Composable
private fun LiveRatingsPitch(
    modifier: Modifier,
    match: LiveMatchState,
    homeClub: Club?,
    awayClub: Club?,
    playerMap: Map<String, Player>,
    ballHX: Float,
    ballHY: Float
) {
    BoxWithConstraints(modifier = modifier) {
        val cw = maxWidth
        val ch = maxHeight

        // Dark green striped horizontal pitch
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val stripes = 12
            val sw = w / stripes
            for (i in 0 until stripes) {
                drawRect(
                    color = if (i % 2 == 0) Color(0xFF1E5629) else Color(0xFF23622F),
                    topLeft = Offset(i * sw, 0f),
                    size = Size(sw + 1f, h)
                )
            }
            val lineCol = Color.White.copy(alpha = 0.22f)
            val stroke = Stroke(1.3f)
            drawRect(lineCol, Offset(4f, 4f), Size(w - 8f, h - 8f), style = stroke)
            drawLine(lineCol, Offset(w / 2f, 4f), Offset(w / 2f, h - 4f), 1.3f)
            drawCircle(lineCol, h * 0.22f, Offset(w / 2f, h / 2f), style = stroke)
            drawRect(lineCol, Offset(4f, h * 0.22f), Size(w * 0.14f, h * 0.56f), style = stroke)
            drawRect(lineCol, Offset(w - 4f - w * 0.14f, h * 0.22f), Size(w * 0.14f, h * 0.56f), style = stroke)
            // Ball marker
            drawCircle(Color.White, 4.5f, Offset(ballHX * w, ballHY * h))
            drawCircle(Color(0xFF111827), 2f, Offset(ballHX * w, ballHY * h))
        }

        val homeCoords = homeClub?.tactic?.formation?.coords ?: emptyList()
        val awayCoords = awayClub?.tactic?.formation?.coords ?: emptyList()
        val maxRating = (match.playerRatings.values.maxOrNull() ?: 6.5f)

        // Home players (left half attacking right)
        match.homeLineup.forEachIndexed { idx, id ->
            val p = playerMap[id] ?: return@forEachIndexed
            val base = homeCoords.getOrElse(idx) { 0.5f to 0.5f }
            val hx = (0.06f + (1f - base.second) * 0.41f).coerceIn(0.06f, 0.45f)
            val hy = base.first.coerceIn(0.11f, 0.89f)
            val rating = match.playerRatings[id] ?: 6.5f
            val yellows = match.playerYellows[id] ?: 0
            val num = if (idx == 0) 1 else (abs(id.hashCode()) % 35) + 2
            LiveRatingBadgeNode(
                x = cw * hx,
                y = ch * hy,
                rating = rating,
                number = num,
                name = p.name.substringAfterLast(" "),
                isTop = rating >= maxRating && rating >= 7.1f,
                hasYellow = yellows > 0
            )
        }

        // Away players (right half attacking left)
        match.awayLineup.forEachIndexed { idx, id ->
            val p = playerMap[id] ?: return@forEachIndexed
            val base = awayCoords.getOrElse(idx) { 0.5f to 0.5f }
            val hx = (0.94f - (1f - base.second) * 0.41f).coerceIn(0.55f, 0.94f)
            val hy = (1f - base.first).coerceIn(0.11f, 0.89f)
            val rating = match.playerRatings[id] ?: 6.5f
            val yellows = match.playerYellows[id] ?: 0
            val num = if (idx == 0) 1 else (abs(id.hashCode()) % 35) + 2
            LiveRatingBadgeNode(
                x = cw * hx,
                y = ch * hy,
                rating = rating,
                number = num,
                name = p.name.substringAfterLast(" "),
                isTop = rating >= maxRating && rating >= 7.1f,
                hasYellow = yellows > 0
            )
        }
    }
}

@Composable
private fun LiveRatingBadgeNode(
    x: androidx.compose.ui.unit.Dp,
    y: androidx.compose.ui.unit.Dp,
    rating: Float,
    number: Int,
    name: String,
    isTop: Boolean,
    hasYellow: Boolean
) {
    val badgeBg = when {
        rating >= 7.2f -> Color(0xFF7ED957)
        rating >= 6.8f -> Color(0xFFA8D456)
        rating >= 6.3f -> Color(0xFFF3A83B)
        else -> Color(0xFFE06D3B)
    }
    Column(
        modifier = Modifier
            .offset(x = x - 26.dp, y = y - 14.dp)
            .width(52.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(2.dp))
                    .background(badgeBg)
                    .then(
                        if (isTop) Modifier.border(1.2.dp, Color(0xFFFFF59D), RoundedCornerShape(2.dp))
                        else Modifier
                    )
                    .padding(horizontal = 4.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = String.format(Locale.US, "%.1f", rating),
                    color = Color(0xFF0E141B),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black
                )
            }
            if (hasYellow) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 5.dp, y = (-3).dp)
                        .size(width = 4.dp, height = 6.dp)
                        .background(Color(0xFFFACC15))
                )
            }
        }
        Text(
            text = name,
            color = Color.White,
            fontSize = 6.5.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MomentumBarChart(
    history: List<Int>,
    homeColor: Color,
    awayColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val midY = h / 2f

        // Grid dashed centerline
        drawLine(
            color = Color.White.copy(alpha = 0.22f),
            start = Offset(0f, midY),
            end = Offset(w, midY),
            strokeWidth = 1f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))
        )
        // Halfway vertical guide
        drawLine(
            color = Color.White.copy(alpha = 0.14f),
            start = Offset(w / 2f, 0f),
            end = Offset(w / 2f, h),
            strokeWidth = 1f
        )

        val slots = 34
        val slotW = w / slots
        val barW = (slotW * 0.66f).coerceAtLeast(2f)
        val display = history.takeLast(slots)
        display.forEachIndexed { i, value ->
            val norm = (abs(value).toFloat() / 100f).coerceIn(0.08f, 0.92f)
            val barH = norm * (midY - 3f)
            val x = i * slotW
            if (value >= 0) {
                drawRect(
                    color = homeColor,
                    topLeft = Offset(x, midY - barH),
                    size = Size(barW, barH)
                )
            } else {
                drawRect(
                    color = awayColor,
                    topLeft = Offset(x, midY),
                    size = Size(barW, barH)
                )
            }
            if (i == display.lastIndex) {
                val dotY = if (value >= 0) midY - barH else midY + barH
                drawCircle(Color.White, 4f, Offset(x + barW / 2f, dotY))
                drawCircle(Color(0xFF111827), 1.8f, Offset(x + barW / 2f, dotY))
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// 2D STADIUM ACTION VIEW (Reference Screenshots 2 & 3 — 21:9 Compact)
// ═══════════════════════════════════════════════════════════════════════════
@Composable
private fun Stadium2DActionScreen(
    leagueName: String,
    match: LiveMatchState,
    save: CareerSave,
    homeColor: Color,
    awayColor: Color,
    speed: Int,
    muted: Boolean,
    ballHX: Float,
    ballHY: Float,
    prevBallPos: Pair<Float, Float>,
    showGoalBanner: Boolean,
    onToggleMute: () -> Unit,
    onSetSpeed: (Int) -> Unit,
    onSkipHighlight: () -> Unit,
    onSkipAll: () -> Unit
) {
    val latestEvent = match.events.firstOrNull()
    val carrier = match.dots.minByOrNull { dot ->
        hypot(((1f - dot.y) - ballHX).toDouble(), (dot.x - ballHY).toDouble())
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF1D242C))) {
        // ─── FULL-SCREEN TOP-DOWN STADIUM BOWL ─────────────────────────────
        StadiumBowlCanvas(modifier = Modifier.fillMaxSize())

        // ─── PITCH GAMEPLAY OVERLAY (matches inner pitch area) ─────────────
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 96.dp, vertical = 48.dp)
        ) {
            val cw = maxWidth
            val ch = maxHeight

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Dashed offside/backline guide near defending side
                if (latestEvent?.type in listOf("CHANCE", "SAVE", "GOAL")) {
                    val lineX = if (ballHX > 0.5f) w * 0.68f else w * 0.32f
                    drawLine(
                        color = Color.White.copy(alpha = 0.45f),
                        start = Offset(lineX, 4f),
                        end = Offset(lineX, h - 4f),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    )
                }

                // Ball trail
                val bStart = Offset(prevBallPos.first * w, prevBallPos.second * h)
                val bEnd = Offset(ballHX * w, ballHY * h)
                drawLine(
                    brush = Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.55f)), bStart, bEnd),
                    start = bStart,
                    end = bEnd,
                    strokeWidth = 4f
                )

                // Draw 22 player circular tokens
                match.dots.forEach { dot ->
                    val hx = (1f - dot.y).coerceIn(0.05f, 0.95f)
                    val hy = dot.x.coerceIn(0.08f, 0.92f)
                    val center = Offset(hx * w, hy * h)
                    val isCarrier = dot.playerId == carrier?.playerId
                    val fillCol = when {
                        dot.isGoalkeeper && dot.isHome -> Color(0xFFE07A22)
                        dot.isGoalkeeper && !dot.isHome -> Color(0xFFD4C239)
                        dot.isHome -> homeColor
                        else -> awayColor
                    }
                    val r = if (isCarrier) 12.5f else 11.5f

                    // Shadow
                    drawCircle(Color.Black.copy(alpha = 0.42f), r + 2f, center + Offset(1f, 2.5f))
                    // Outer dark border + crisp ring
                    drawCircle(Color(0xFF0C1117), r + 1.4f, center)
                    drawCircle(Color.White, r, center)
                    drawCircle(fillCol, r - 2f, center)

                    // Forward directional chevron '>' next to attackers/defenders
                    if (!dot.isGoalkeeper && abs(dot.playerId.hashCode()) % 4 == 0) {
                        val dir = if (dot.isHome) 1f else -1f
                        val cx = center.x + dir * (r + 5f)
                        val cy = center.y
                        val chev = Path().apply {
                            moveTo(cx - dir * 3f, cy - 4f)
                            lineTo(cx + dir * 2.5f, cy)
                            lineTo(cx - dir * 3f, cy + 4f)
                        }
                        drawPath(chev, Color.White.copy(alpha = 0.85f), style = Stroke(2f))
                    }
                }

                // Ball
                drawCircle(Color.Black.copy(alpha = 0.35f), 7f, bEnd + Offset(1f, 2f))
                drawCircle(Color.White, 6.5f, bEnd)
                drawCircle(Color(0xFF111827), 2.8f, bEnd)
            }

            // Shirt numbers + key floating name tags (Donnarumma, López, etc.)
            match.dots.forEach { dot ->
                val hx = (1f - dot.y).coerceIn(0.05f, 0.95f)
                val hy = dot.x.coerceIn(0.08f, 0.92f)
                val shirtNum = if (dot.isGoalkeeper) "1" else ((abs(dot.playerId.hashCode()) % 25) + 2).toString()
                val isKeyTag = dot.playerId == carrier?.playerId || (showGoalBanner && latestEvent?.playerName?.contains(dot.label, ignoreCase = true) == true)

                Box(
                    modifier = Modifier
                        .offset(x = (cw * hx) - 12.dp, y = (ch * hy) - 10.dp)
                        .size(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = shirtNum,
                        color = Color.White,
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                if (isKeyTag) {
                    val fullName = save.players.find { it.id == dot.playerId }?.name?.substringAfterLast(" ") ?: dot.label
                    Row(
                        modifier = Modifier
                            .offset(x = (cw * hx) - 34.dp, y = (ch * hy) + 9.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xE6141920))
                            .border(0.75.dp, if (dot.isHome) homeColor else awayColor, RoundedCornerShape(2.dp))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = fullName,
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // ─── TOP BROADCAST SCOREBOARD OVERLAY ──────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xD80A0E14), Color(0x880A0E14))
                    )
                )
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = leagueName,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                maxLines = 1
            )

            // Center scoreboard + speed + replay pill + clock
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ClubBadge(match.homeShort, match.homeColorHex, "#FFFFFF", 20.dp, match.homeClubId)
                Text(
                    text = match.homeShort.uppercase(),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
                ScoreBoxMini(match.homeGoals, homeColor)
                ScoreBoxMini(match.awayGoals, awayColor)
                Text(
                    text = match.awayShort.uppercase(),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
                ClubBadge(match.awayShort, match.awayColorHex, "#FFFFFF", 20.dp, match.awayClubId)

                Spacer(Modifier.width(4.dp))

                // Speed ×1 ×2 ×3
                Row(
                    modifier = Modifier
                        .height(22.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xCC1E242D))
                ) {
                    listOf(1, 2, 3).forEach { s ->
                        Box(
                            modifier = Modifier
                                .width(26.dp)
                                .fillMaxHeight()
                                .background(if (speed == s) Color(0xFFA81212) else Color.Transparent)
                                .clickable { onSetSpeed(s) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("×$s", color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }

                // Mute toggle
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xCC1E242D))
                        .clickable { onToggleMute() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (muted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }

                // Replay active pill
                Row(
                    modifier = Modifier
                        .height(22.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xAA420B0B))
                        .border(0.75.dp, Color(0x88E5484D), RoundedCornerShape(2.dp))
                        .padding(horizontal = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "TAYANGAN ULANG AKTIF",
                        color = Color.White,
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Right minute badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xEE10141A))
                    .border(0.75.dp, Color(0x55FFFFFF), RoundedCornerShape(2.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${match.minute}'",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        // ─── TOP-RIGHT TACTICAL TOAST (Reference Screenshot 3) ──────────────
        AnimatedVisibility(
            visible = !match.lastTacticToast.isNullOrBlank(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 42.dp, end = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xE88D1010))
                    .border(0.75.dp, Color(0xAAFF7A7A), RoundedCornerShape(2.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "TAKTIK LAWAN",
                    color = Color(0xFFFFD1D1),
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
                Text(
                    text = match.lastTacticToast ?: "",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
            }
        }

        // ─── BOTTOM-RIGHT GOAL CELEBRATION CARD (Reference Screenshot 3) ───
        AnimatedVisibility(
            visible = showGoalBanner && !match.lastGoalScorer.isNullOrBlank(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 42.dp, end = 14.dp)
        ) {
            Column(horizontalAlignment = Alignment.End) {
                // Crimson GOL! ribbon tab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(topStart = 2.dp))
                        .background(Color(0xFFA80E0E))
                        .padding(horizontal = 24.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "GOL!",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
                // Dark player card
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xF0131922))
                        .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(2.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (match.lastGoalIsHome == true) homeColor else awayColor)
                            .border(1.dp, Color.White, RoundedCornerShape(3.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = playerInitials(match.lastGoalScorer ?: "G"),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Column {
                        Text(
                            text = formatShortPlayerName(match.lastGoalScorer ?: "PLAYER").uppercase(),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            ClubBadge(
                                shortName = if (match.lastGoalIsHome == true) match.homeShort else match.awayShort,
                                primaryHex = if (match.lastGoalIsHome == true) match.homeColorHex else match.awayColorHex,
                                size = 12.dp,
                                clubId = match.lastGoalClubId ?: ""
                            )
                            Text(
                                text = (match.lastGoalClubName ?: "").uppercase(),
                                color = Color(0xFFCBD5E1),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color.White)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "${match.lastGoalMinute}'",
                                    color = Color(0xFF111827),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }
        }

        // ─── BOTTOM COMMENTARY & SKIP BAR ───────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .align(Alignment.BottomCenter)
                .background(Color(0xEB10141A))
                .border(0.5.dp, Color(0x33FFFFFF))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tagText = latestEvent?.tag ?: when (latestEvent?.type) {
                "GOAL" -> "GOL!"
                "SAVE" -> "PENYELAMATAN"
                "CHANCE" -> "PELUANG"
                else -> "SERANGAN BALIK"
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFA81212))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = tagText,
                    color = Color.White,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
            }
            Text(
                text = latestEvent?.text ?: "Menunggu aksi berikutnya...",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .height(24.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFA81212))
                    .clickable { onSkipHighlight() }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("LEWATI", color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Black)
            }
            Box(
                modifier = Modifier
                    .height(24.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF1A2029))
                    .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(2.dp))
                    .clickable { onSkipAll() }
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("LEWATI SEMUA", color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun ScoreBoxMini(score: Int, accent: Color) {
    Column(
        modifier = Modifier
            .width(20.dp)
            .height(22.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(1.dp))
        Text(
            text = score.toString(),
            color = Color(0xFF111827),
            fontSize = 12.sp,
            fontWeight = FontWeight.Black
        )
        Box(modifier = Modifier.fillMaxWidth().height(2.5.dp).background(accent))
    }
}

/**
 * Full-screen top-down stadium bowl with tiered spectator seating, concrete apron,
 * pitch stripes, crisp markings, and left/right goal nets matching reference screenshots 2 & 3.
 */
@Composable
private fun StadiumBowlCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Exterior concourse
        drawRect(color = Color(0xFF2B3139))

        // Outer stadium concrete rim
        drawRoundRect(
            color = Color(0xFF474E58),
            topLeft = Offset(w * 0.02f, h * 0.01f),
            size = Size(w * 0.96f, h * 0.98f),
            cornerRadius = CornerRadius(h * 0.22f, h * 0.22f)
        )

        // Tiered spectator stands (blue/red/grey mosaic bands)
        val tierColors = listOf(Color(0xFF2C4257), Color(0xFF3E566B), Color(0xFF223344), Color(0xFF4B2B31), Color(0xFF263B4F))
        for (i in 0..4) {
            val insetX = w * (0.045f + i * 0.012f)
            val insetY = h * (0.035f + i * 0.016f)
            drawRoundRect(
                color = tierColors[i],
                topLeft = Offset(insetX, insetY),
                size = Size(w - insetX * 2f, h - insetY * 2f),
                cornerRadius = CornerRadius(h * 0.16f, h * 0.16f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.07f),
                topLeft = Offset(insetX, insetY),
                size = Size(w - insetX * 2f, h - insetY * 2f),
                cornerRadius = CornerRadius(h * 0.16f, h * 0.16f),
                style = Stroke(width = 1.5f)
            )
        }

        // Pitch surround apron
        val px = w * 0.115f
        val py = h * 0.125f
        val pw = w - px * 2f
        val ph = h - py * 2f
        drawRoundRect(
            color = Color(0xFF3E6342),
            topLeft = Offset(px - 8f, py - 8f),
            size = Size(pw + 16f, ph + 16f),
            cornerRadius = CornerRadius(8f, 8f)
        )

        // Pitch grass stripes
        val stripes = 14
        val sw = pw / stripes
        for (i in 0 until stripes) {
            drawRect(
                color = if (i % 2 == 0) Color(0xFF3B8A3F) else Color(0xFF459A49),
                topLeft = Offset(px + i * sw, py),
                size = Size(sw + 1f, ph)
            )
        }

        // Pitch white markings
        val lc = Color.White.copy(alpha = 0.85f)
        val st = Stroke(width = 2f)
        drawRect(lc, Offset(px, py), Size(pw, ph), style = st)
        drawLine(lc, Offset(w / 2f, py), Offset(w / 2f, py + ph), 2f)
        drawCircle(lc, ph * 0.19f, Offset(w / 2f, h / 2f), style = st)
        drawCircle(lc, 3.5f, Offset(w / 2f, h / 2f))

        // Penalty boxes
        val penW = pw * 0.16f
        val penH = ph * 0.56f
        val penY = py + (ph - penH) / 2f
        drawRect(lc, Offset(px, penY), Size(penW, penH), style = st)
        drawRect(lc, Offset(px + pw - penW, penY), Size(penW, penH), style = st)

        // 6-yard boxes
        val sixW = pw * 0.055f
        val sixH = ph * 0.28f
        val sixY = py + (ph - sixH) / 2f
        drawRect(lc, Offset(px, sixY), Size(sixW, sixH), style = st)
        drawRect(lc, Offset(px + pw - sixW, sixY), Size(sixW, sixH), style = st)

        // Penalty arcs
        val arcR = ph * 0.11f
        drawArc(lc, -52f, 104f, false, Offset(px + pw * 0.11f - arcR, h / 2f - arcR), Size(arcR * 2f, arcR * 2f), style = st)
        drawArc(lc, 128f, 104f, false, Offset(px + pw - pw * 0.11f - arcR, h / 2f - arcR), Size(arcR * 2f, arcR * 2f), style = st)

        // Goals with net tint
        val gw = 16f
        val gh = ph * 0.18f
        val gy = py + (ph - gh) / 2f
        drawRect(Color.White.copy(alpha = 0.22f), Offset(px - gw, gy), Size(gw, gh))
        drawRect(lc, Offset(px - gw, gy), Size(gw, gh), style = Stroke(1.8f))
        drawRect(Color.White.copy(alpha = 0.22f), Offset(px + pw, gy), Size(gw, gh))
        drawRect(lc, Offset(px + pw, gy), Size(gw, gh), style = Stroke(1.8f))
    }
}

@Composable
private fun TacticsAndSubsDialog(
    match: LiveMatchState,
    onPitch: List<Player>,
    bench: List<Player>,
    selectedOutId: String?,
    onSelectOut: (String) -> Unit,
    onSubstitute: (outId: String, inId: String) -> Unit,
    onShout: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF171D26),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selectedOutId == null) "Taktik & Pergantian (${match.userSubsUsed}/${match.maxSubs})" else "Pilih Pemain Pengganti",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Semangat!", "Fokus!").forEach { shout ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFFA81212))
                                .clickable { onShout(shout) }
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(shout.uppercase(), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        },
        text = {
            val list = if (selectedOutId == null) onPitch else bench
            LazyColumn(
                modifier = Modifier.heightIn(max = 190.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(list) { p ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF222A36))
                            .clickable {
                                if (selectedOutId == null) onSelectOut(p.id)
                                else onSubstitute(selectedOutId, p.id)
                            }
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(p.position, color = FMColors.Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(34.dp))
                        Text(p.name, color = Color.White, fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        RatingBadge(p.overall)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = Color(0xFFCBD5E1))
            }
        }
    )
}
