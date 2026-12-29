package com.fm27.manager.ui.screens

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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fm27.manager.data.CareerSave
import com.fm27.manager.data.LiveMatchState
import com.fm27.manager.data.Mentality
import com.fm27.manager.ui.components.*
import com.fm27.manager.ui.theme.FMColors
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Broadcast-style Landscape 2D Match Gameplay screen matching reference photo 3.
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
    var showSubDialog by remember { mutableStateOf(false) }
    var selectedOutId by remember { mutableStateOf<String?>(null) }
    var prevBallPos by remember { mutableStateOf(0.5f to 0.5f) }

    val homeColor = parseHexColor(match.homeColorHex, Color(0xFFB71C1C))
    val awayColor = parseHexColor(match.awayColorHex, Color(0xFFE67E22))
    val leagueName = save.userLeague?.name?.uppercase() ?: "LEAGUE MATCH"

    val userLineupIds = if (match.isUserHome) match.homeLineup else match.awayLineup
    val userSquad = save.players.filter { it.clubId == save.userClubId }
    val onPitch = userSquad.filter { it.id in userLineupIds }
    val bench = userSquad.filter { it.id !in userLineupIds }

    // Map vertical engine coords (y: home 0.91 -> 0.15) to horizontal pitch (home attacks left -> right)
    val ballHX = (1f - match.ballY).coerceIn(0.05f, 0.95f)
    val ballHY = match.ballX.coerceIn(0.07f, 0.93f)

    LaunchedEffect(match.minute) {
        prevBallPos = ballHX to ballHY
    }

    val latestEvent = match.events.firstOrNull()
    val mentalitySliderVal = Mentality.entries.indexOf(match.userMentality).toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0E1D28), Color(0xFF08121B), Color(0xFF060E15))
                )
            )
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // ─── TOP BROADCAST SCOREBOARD ──────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Broadcast scoreboard pill
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(10.dp)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Home team banner
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(homeColor.copy(alpha = 0.95f), homeColor.copy(alpha = 0.72f))
                                )
                            )
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ClubBadge(match.homeShort, match.homeColorHex, "#FFFFFF", 30.dp, match.homeClubId)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = match.homeName.uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = match.homeGoals.toString(),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp
                        )
                    }

                    // Center live clock & score pill
                    Row(
                        modifier = Modifier
                            .width(196.dp)
                            .fillMaxHeight()
                            .background(Color(0xFF132230))
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (match.finished) "[90:00]" else "[${match.minute}:00]",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = if (match.finished) "Full Time" else if (match.minute <= 45) "1st half" else "2nd half",
                                color = FMColors.TextSecondary,
                                fontSize = 8.5.sp
                            )
                        }
                        Text(
                            text = "${match.homeGoals} - ${match.awayGoals}",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 19.sp
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0x28FF3B30))
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (match.finished) FMColors.Gold else FMColors.Red)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = if (match.finished) "FT" else "LIVE",
                                color = if (match.finished) FMColors.Gold else Color.White,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    // Away team banner
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(awayColor.copy(alpha = 0.72f), awayColor.copy(alpha = 0.95f))
                                )
                            )
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = match.awayGoals.toString(),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = match.awayName.uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.End
                        )
                        Spacer(Modifier.width(8.dp))
                        ClubBadge(match.awayShort, match.awayColorHex, "#FFFFFF", 30.dp, match.awayClubId)
                    }
                }

                // League label pill tucked below center clock
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                        .background(Color(0xFF142433))
                        .border(0.75.dp, FMColors.Border, RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                        .padding(horizontal = 12.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = leagueName,
                        color = FMColors.TextSecondary,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            // Right side controls: Pause | Speed | Skip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (speed == 0) FMColors.Gold.copy(alpha = 0.25f) else Color(0xFF193040))
                        .border(1.dp, if (speed == 0) FMColors.Gold else FMColors.Border, RoundedCornerShape(8.dp))
                        .clickable { onSetSpeed(if (speed == 0) 1 else 0) }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (speed == 0) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            if (speed == 0) "PLAY" else "PAUSE",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF193040))
                        .border(1.dp, FMColors.Border, RoundedCornerShape(8.dp))
                        .clickable {
                            val next = when (speed) {
                                1 -> 2
                                2 -> 4
                                else -> 1
                            }
                            onSetSpeed(next)
                        }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        ">> ${if (speed == 0) 1 else speed}x",
                        color = FMColors.PitchGreen,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                if (!match.finished) {
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF193040))
                            .border(1.dp, FMColors.Gold.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                            .clickable { onSkipToEnd() }
                            .padding(horizontal = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("SKIP", color = FMColors.Gold, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // ─── MAIN SPLIT: HORIZONTAL 2D PITCH (LEFT) + STATS & SHOUTS (RIGHT) ─
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // LEFT: Pitch + Live Commentary Bar
            Column(
                modifier = Modifier
                    .weight(2.25f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.5.dp, Color(0xFF3E6846), RoundedCornerShape(12.dp))
                ) {
                    HorizontalPitchCanvas()

                    // Player Circles with shirt numbers & ball trail
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Find closest dot to ball (carrier)
                        val carrier = match.dots.minByOrNull { dot ->
                            val hx = 1f - dot.y
                            val hy = dot.x
                            hypot((hx - ballHX).toDouble(), (hy - ballHY).toDouble())
                        }

                        // Ball motion trail
                        val ballStart = Offset(prevBallPos.first * w, prevBallPos.second * h)
                        val ballEnd = Offset(ballHX * w, ballHY * h)
                        drawLine(
                            brush = Brush.linearGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = 0.55f)),
                                start = ballStart,
                                end = ballEnd
                            ),
                            start = ballStart,
                            end = ballEnd,
                            strokeWidth = 6f
                        )

                        // Dots
                        for (dot in match.dots) {
                            val hx = (1f - dot.y).coerceIn(0.055f, 0.945f)
                            val hy = dot.x.coerceIn(0.08f, 0.92f)
                            val center = Offset(hx * w, hy * h)
                            val isCarrier = dot.playerId == carrier?.playerId

                            val fillCol = when {
                                dot.isGoalkeeper && dot.isHome -> Color(0xFF2E4D3B)
                                dot.isGoalkeeper && !dot.isHome -> Color(0xFF9C8430)
                                dot.isHome -> homeColor
                                else -> awayColor
                            }
                            val radius = if (isCarrier) 15.5f else 13.5f

                            // Shadow
                            drawCircle(Color.Black.copy(alpha = 0.45f), radius = radius + 2f, center = center + Offset(1f, 2.5f))
                            // Active carrier golden ring
                            if (isCarrier) {
                                drawCircle(FMColors.Gold, radius = radius + 4.5f, center = center, style = Stroke(width = 2.5f))
                            }
                            // White outer ring + colored jersey fill
                            drawCircle(Color.White, radius = radius, center = center)
                            drawCircle(fillCol, radius = radius - 2.3f, center = center)
                        }

                        // Ball glow & soccer ball
                        drawCircle(Color.White.copy(alpha = 0.35f), radius = 14f, center = ballEnd)
                        drawCircle(Color.White, radius = 7.5f, center = ballEnd)
                        drawCircle(Color(0xFF111827), radius = 3.2f, center = ballEnd)
                    }

                    // Overlay shirt numbers & active carrier name tags
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val cw = maxWidth
                        val ch = maxHeight
                        val carrierId = match.dots.minByOrNull { dot ->
                            hypot(((1f - dot.y) - ballHX).toDouble(), (dot.x - ballHY).toDouble())
                        }?.playerId

                        match.dots.forEach { dot ->
                            val hx = (1f - dot.y).coerceIn(0.055f, 0.945f)
                            val hy = dot.x.coerceIn(0.08f, 0.92f)
                            val shirtNum = if (dot.isGoalkeeper) "GK" else ((abs(dot.playerId.hashCode()) % 19) + 2).toString()
                            val showLabel = dot.playerId == carrierId || (dot.x in 0.45f..0.85f && !dot.isGoalkeeper && abs(dot.playerId.hashCode()) % 3 == 0)

                            Box(
                                modifier = Modifier
                                    .offset(x = (cw * hx) - 24.dp, y = (ch * hy) - 10.dp)
                                    .width(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = shirtNum,
                                    color = Color.White,
                                    fontSize = if (dot.isGoalkeeper) 6.5.sp else 7.5.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                if (showLabel) {
                                    Text(
                                        text = if (dot.isGoalkeeper) "" else "$shirtNum - ${dot.label.uppercase()}",
                                        color = Color.White,
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        modifier = Modifier
                                            .offset(y = (-14).dp)
                                            .background(Color(0x9908141E), RoundedCornerShape(3.dp))
                                            .padding(horizontal = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Commentary Bar directly underneath pitch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xE8132533))
                        .border(1.dp, FMColors.Border, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val accent = when (latestEvent?.type) {
                        "GOAL" -> FMColors.PitchGreen
                        "YELLOW" -> FMColors.Gold
                        "RED" -> FMColors.Red
                        "SUB" -> FMColors.Cyan
                        else -> Color.White
                    }
                    Text(
                        text = if (latestEvent != null) "${latestEvent.minute}:00 - ${latestEvent.text}" else "Kick-off!",
                        color = accent,
                        fontSize = 10.5.sp,
                        fontWeight = if (latestEvent?.type == "GOAL") FontWeight.ExtraBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // RIGHT: MATCH STATS + QUICK SHOUTS
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // MATCH STATS card
                FMGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Text(
                        "MATCH STATS",
                        color = FMColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(7.dp))
                    DualStatBar(
                        label = "Possession",
                        leftText = "${match.homePossessionPct}%",
                        rightText = "${match.awayPossessionPct}%",
                        leftRatio = match.homePossessionPct / 100f,
                        homeColor = homeColor,
                        awayColor = awayColor
                    )
                    Spacer(Modifier.height(7.dp))
                    val totalShots = (match.homeShots + match.awayShots).coerceAtLeast(1)
                    DualStatBar(
                        label = "Shots",
                        leftText = match.homeShots.toString(),
                        rightText = match.awayShots.toString(),
                        leftRatio = match.homeShots.toFloat() / totalShots,
                        homeColor = homeColor,
                        awayColor = awayColor
                    )
                    Spacer(Modifier.height(7.dp))
                    val totalFouls = (match.homeFouls + match.awayFouls).coerceAtLeast(1)
                    DualStatBar(
                        label = "Fouls",
                        leftText = match.homeFouls.toString(),
                        rightText = match.awayFouls.toString(),
                        leftRatio = match.homeFouls.toFloat() / totalFouls,
                        homeColor = homeColor,
                        awayColor = awayColor
                    )
                }

                // QUICK SHOUTS + MENTALITY SLIDER card
                FMGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Text(
                        "QUICK SHOUTS",
                        color = FMColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        ShoutButton(
                            icon = Icons.Default.RecordVoiceOver,
                            label = "DEMAND MORE",
                            accent = FMColors.Cyan,
                            modifier = Modifier.weight(1f)
                        ) { onShout("Demand More!") }
                        ShoutButton(
                            icon = Icons.Default.ThumbUp,
                            label = "ENCOURAGE",
                            accent = FMColors.PitchGreen,
                            modifier = Modifier.weight(1f)
                        ) { onShout("Encourage!") }
                    }
                    Spacer(Modifier.height(5.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        ShoutButton(
                            icon = Icons.Default.LocalFireDepartment,
                            label = "FIRE UP",
                            accent = FMColors.Orange,
                            modifier = Modifier.weight(1f)
                        ) { onShout("Fire Up!") }
                        ShoutButton(
                            icon = Icons.Default.Shield,
                            label = "FOCUS",
                            accent = FMColors.Gold,
                            modifier = Modifier.weight(1f)
                        ) { onShout("Focus!") }
                    }

                    Spacer(Modifier.weight(1f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "DEFENSIVE / ATTACKING",
                            color = FMColors.TextMuted,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            match.userMentality.label.uppercase(),
                            color = FMColors.PitchGreen,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Slider(
                        value = mentalitySliderVal,
                        onValueChange = { idx ->
                            val target = Mentality.entries.getOrElse(idx.toInt().coerceIn(0, Mentality.entries.lastIndex)) { Mentality.BALANCED }
                            onSetMentality(target)
                        },
                        valueRange = 0f..(Mentality.entries.lastIndex.toFloat()),
                        steps = Mentality.entries.size - 2,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = FMColors.PitchGreen,
                            inactiveTrackColor = Color(0xFF284354)
                        ),
                        modifier = Modifier.height(22.dp)
                    )
                }
            }
        }

        // ─── BOTTOM TIMELINE & VIEW BAR ────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xE810202C))
                .border(1.dp, FMColors.Border, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = { onSetSpeed(if (speed == 0) 1 else 0) },
                modifier = Modifier.size(26.dp)
            ) {
                Icon(
                    if (speed == 0) Icons.Default.PlayArrow else Icons.Default.Pause,
                    contentDescription = "Play/Pause",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Timeline progress bar with event markers
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cy = size.height / 2f
                    // Track
                    drawLine(Color(0xFF2C485B), Offset(0f, cy), Offset(size.width, cy), strokeWidth = 5f)
                    // Progress
                    val progX = ((match.minute / 90f).coerceIn(0f, 1f)) * size.width
                    drawLine(FMColors.Cyan, Offset(0f, cy), Offset(progX, cy), strokeWidth = 5f)
                    // Event markers
                    match.events.forEach { ev ->
                        val ex = ((ev.minute / 90f).coerceIn(0f, 1f)) * size.width
                        when (ev.type) {
                            "GOAL" -> {
                                drawCircle(Color.White, 6f, Offset(ex, cy - 8f))
                                drawCircle(FMColors.PitchGreen, 3.5f, Offset(ex, cy - 8f))
                            }
                            "YELLOW" -> drawCircle(FMColors.Gold, 4.5f, Offset(ex, cy + 7f))
                            "RED" -> drawCircle(FMColors.Red, 4.5f, Offset(ex, cy + 7f))
                            "SUB" -> drawCircle(FMColors.Cyan, 4f, Offset(ex, cy + 7f))
                        }
                    }
                    // Current scrubber handle
                    drawLine(Color.White, Offset(progX, cy - 9f), Offset(progX, cy + 9f), strokeWidth = 2.5f)
                }
            }

            if (match.finished) {
                Button(
                    onClick = onFinishMatch,
                    colors = ButtonDefaults.buttonColors(containerColor = FMColors.PitchGreen),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier.height(28.dp),
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Text("FINISH & CONTINUE", color = Color(0xFF061A0E), fontSize = 10.sp, fontWeight = FontWeight.Black)
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(
                        modifier = Modifier
                            .height(28.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(FMColors.PitchGreen.copy(alpha = 0.22f))
                            .border(1.dp, FMColors.PitchGreen, RoundedCornerShape(7.dp))
                            .padding(horizontal = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("2D CLASSIC", color = FMColors.PitchGreen, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Box(
                        modifier = Modifier
                            .height(28.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color(0xFF1A3142))
                            .border(1.dp, FMColors.Border, RoundedCornerShape(7.dp))
                            .clickable { showSubDialog = true }
                            .padding(horizontal = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "TACTICS & SUBS (${match.userSubsUsed}/${match.maxSubs})",
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .height(28.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(FMColors.Cyan.copy(alpha = 0.20f))
                            .border(1.dp, FMColors.Cyan.copy(alpha = 0.65f), RoundedCornerShape(7.dp))
                            .clickable { onShout("Team Talk: Keep pushing!") }
                            .padding(horizontal = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("TEAM TALK", color = FMColors.Cyan, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold)
                    }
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
                    if (selectedOutId == null) "Pilih Pemain Keluar" else "Pilih Pemain Pengganti",
                    color = FMColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                val list = if (selectedOutId == null) onPitch else bench
                LazyColumn(modifier = Modifier.heightIn(max = 220.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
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
                                .padding(9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(p.position, color = FMColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp))
                            Text(p.name, color = FMColors.TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            RatingBadge(p.overall)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSubDialog = false; selectedOutId = null }) {
                    Text("Tutup", color = FMColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun DualStatBar(
    label: String,
    leftText: String,
    rightText: String,
    leftRatio: Float,
    homeColor: Color,
    awayColor: Color
) {
    val clamped = leftRatio.coerceIn(0.08f, 0.92f)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(leftText, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            Text(label, color = FMColors.TextSecondary, fontSize = 10.sp)
            Text(rightText, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(3.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        ) {
            Box(
                modifier = Modifier
                    .weight(clamped)
                    .fillMaxHeight()
                    .background(homeColor)
            )
            Spacer(Modifier.width(2.dp))
            Box(
                modifier = Modifier
                    .weight(1f - clamped)
                    .fillMaxHeight()
                    .background(awayColor)
            )
        }
    }
}

@Composable
private fun ShoutButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(29.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF193040))
            .border(0.75.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
