package com.fm27.manager.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fm27.manager.data.CareerSave
import com.fm27.manager.data.Club
import com.fm27.manager.data.LiveMatchState
import com.fm27.manager.data.Player
import com.fm27.manager.data.PositionGroup
import com.fm27.manager.ui.components.ClubBadge
import com.fm27.manager.ui.components.FormPill
import com.fm27.manager.ui.components.parseHexColor
import com.fm27.manager.ui.theme.FMColors
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs

/**
 * 21:9 Compact Pre-Match Broadcast Flow:
 * 1 · KOMPETISI | 2 · HOME | 3 · AWAY | 4 · SALING BERHADAPAN | LEWATI >
 * Designed to fit strictly on 1 landscape screen with zero scrolling or overflow.
 */
@Composable
fun PrematchBroadcastScreen(
    save: CareerSave,
    match: LiveMatchState,
    onStartMatch: () -> Unit
) {
    val homeClub = save.clubs.find { it.id == match.homeClubId }
    val awayClub = save.clubs.find { it.id == match.awayClubId }
    val league = save.leagues.find { it.id == homeClub?.leagueId } ?: save.userLeague
    val leagueTitle = (league?.name ?: "LIGA").uppercase()

    // 0: Kompetisi, 1: Home Lineup, 2: Away Lineup, 3: Head-to-Head
    var step by remember { mutableIntStateOf(0) }
    var stepProgress by remember { mutableFloatStateOf(0f) }

    // Smooth auto-progress bar inside active step
    LaunchedEffect(step) {
        stepProgress = 0f
        val ticks = 45
        val tickMs = 95L // ~4.3s per slide
        repeat(ticks) { i ->
            delay(tickMs)
            stepProgress = (i + 1).toFloat() / ticks.toFloat()
        }
        if (step < 3) {
            step += 1
        }
    }

    val homePlayers = remember(match.homeLineup, save.players) {
        val map = save.players.associateBy { it.id }
        match.homeLineup.mapNotNull { map[it] }
    }
    val awayPlayers = remember(match.awayLineup, save.players) {
        val map = save.players.associateBy { it.id }
        match.awayLineup.mapNotNull { map[it] }
    }
    val homeBench = remember(match.homeClubId, match.homeLineup, save.players) {
        save.players.filter { it.clubId == match.homeClubId && it.id !in match.homeLineup }
            .sortedByDescending { it.overall }
            .take(9)
    }
    val awayBench = remember(match.awayClubId, match.awayLineup, save.players) {
        save.players.filter { it.clubId == match.awayClubId && it.id !in match.awayLineup }
            .sortedByDescending { it.overall }
            .take(9)
    }

    val homeColor = parseHexColor(match.homeColorHex, Color(0xFF4A6B82))
    val awayColor = parseHexColor(match.awayColorHex, Color(0xFF8C2131))

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF13171D))) {
        when (step) {
            0 -> PrematchCompetitionSlide(
                leagueName = leagueTitle,
                matchday = save.currentWeek,
                homeClub = homeClub,
                awayClub = awayClub,
                match = match,
                homeColor = homeColor,
                awayColor = awayColor,
                onSkipToLineup = { step = 1 },
                onStartMatch = onStartMatch
            )
            1 -> PrematchLineupSlide(
                leagueName = leagueTitle,
                isHome = true,
                clubName = match.homeName,
                clubId = match.homeClubId,
                clubShort = match.homeShort,
                clubColorHex = match.homeColorHex,
                oppName = match.awayName,
                oppId = match.awayClubId,
                oppShort = match.awayShort,
                oppColorHex = match.awayColorHex,
                teamColor = homeColor,
                formationCode = homeClub?.tactic?.formation?.code ?: "4-3-3",
                starters = homePlayers,
                bench = homeBench,
                coords = homeClub?.tactic?.formation?.coords ?: emptyList()
            )
            2 -> PrematchLineupSlide(
                leagueName = leagueTitle,
                isHome = false,
                clubName = match.awayName,
                clubId = match.awayClubId,
                clubShort = match.awayShort,
                clubColorHex = match.awayColorHex,
                oppName = match.homeName,
                oppId = match.homeClubId,
                oppShort = match.homeShort,
                oppColorHex = match.homeColorHex,
                teamColor = awayColor,
                formationCode = awayClub?.tactic?.formation?.code ?: "4-3-3",
                starters = awayPlayers,
                bench = awayBench,
                coords = awayClub?.tactic?.formation?.coords ?: emptyList()
            )
            else -> PrematchHeadToHeadSlide(
                save = save,
                leagueName = leagueTitle,
                homeClub = homeClub,
                awayClub = awayClub,
                homeXI = homePlayers,
                awayXI = awayPlayers,
                homeColor = homeColor,
                awayColor = awayColor,
                match = match,
                onStartMatch = onStartMatch
            )
        }

        // ─── TOP COMPACT STEP BAR (overlaying cleanly on top) ─────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .height(26.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs = listOf(
                "1 · KOMPETISI",
                "2 · ${match.homeShort.uppercase()}",
                "3 · ${match.awayShort.uppercase()}",
                "4 · SALING BERHADAPAN"
            )
            tabs.forEachIndexed { idx, label ->
                val isActive = step == idx
                val isDone = idx < step
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (isActive) Color(0xCC28303B) else Color(0x99191E26))
                        .clickable { step = idx }
                ) {
                    Text(
                        text = label,
                        color = if (isActive) Color.White else Color(0xFFB5BDC8),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(horizontal = 8.dp)
                    )
                    // Bottom progress track
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .align(Alignment.BottomStart)
                            .background(Color(0x44FFFFFF))
                    )
                    val fill = when {
                        isDone -> 1f
                        isActive -> stepProgress.coerceIn(0f, 1f)
                        else -> 0f
                    }
                    if (fill > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fill)
                                .height(2.5.dp)
                                .align(Alignment.BottomStart)
                                .background(Color.White)
                        )
                    }
                }
            }

            // LEWATI > button
            Row(
                modifier = Modifier
                    .height(26.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xD9191E26))
                    .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(3.dp))
                    .clickable { onStartMatch() }
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (step == 3) "KICK-OFF" else "LEWATI",
                    color = Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp
                )
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun PrematchCompetitionSlide(
    leagueName: String,
    matchday: Int,
    homeClub: Club?,
    awayClub: Club?,
    match: LiveMatchState,
    homeColor: Color,
    awayColor: Color,
    onSkipToLineup: () -> Unit,
    onStartMatch: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        homeColor.copy(alpha = 0.42f),
                        Color(0xFF14181F),
                        awayColor.copy(alpha = 0.42f)
                    )
                )
            )
    ) {
        // Subtle diagonal sheen
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.40f, 0f)
                    lineTo(w * 0.62f, 0f)
                    lineTo(w * 0.48f, h)
                    lineTo(w * 0.26f, h)
                    close()
                },
                color = Color.White.copy(alpha = 0.03f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 44.dp, bottom = 14.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Competition label
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFB31212))
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "$leagueName · PEKAN $matchday",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = homeClub?.stadiumName ?: "Stadion Utama",
                    color = Color(0xFFB9C4CF),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Center VS banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ClubBadge(match.homeShort, match.homeColorHex, "#FFFFFF", 54.dp, match.homeClubId)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = match.homeName.uppercase(),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "KANDANG · ${homeClub?.tactic?.formation?.code ?: "4-3-3"}",
                        color = Color(0xFFB0BAC4),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        (homeClub?.form?.takeLast(5) ?: emptyList()).forEach { FormPill(it, 14.dp) }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = "VS",
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0x55FFFFFF))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "PRA-PERTANDINGAN",
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ClubBadge(match.awayShort, match.awayColorHex, "#FFFFFF", 54.dp, match.awayClubId)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = match.awayName.uppercase(),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "TANDANG · ${awayClub?.tactic?.formation?.code ?: "4-3-3"}",
                        color = Color(0xFFB0BAC4),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        (awayClub?.form?.takeLast(5) ?: emptyList()).forEach { FormPill(it, 14.dp) }
                    }
                }
            }

            // Bottom quick action strip
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF232A34))
                        .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(4.dp))
                        .clickable { onSkipToLineup() }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("LIHAT LINEUP", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFB31212))
                        .clickable { onStartMatch() }
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("KICK-OFF SEKARANG", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

/**
 * Exact visual match for reference screenshot 1:
 * Diagonal split team-color left panel + dark charcoal right perspective pitch + bottom PEMAIN CADANGAN strip.
 */
@Composable
private fun PrematchLineupSlide(
    leagueName: String,
    isHome: Boolean,
    clubName: String,
    clubId: String,
    clubShort: String,
    clubColorHex: String,
    oppName: String,
    oppId: String,
    oppShort: String,
    oppColorHex: String,
    teamColor: Color,
    formationCode: String,
    starters: List<Player>,
    bench: List<Player>,
    coords: List<Pair<Float, Float>>
) {
    val avgOvr = remember(starters) {
        starters.map { it.overall }.average().takeIf { !it.isNaN() }?.toInt() ?: 75
    }
    val avgAge = remember(starters) {
        val v = starters.map { it.age }.average().takeIf { !it.isNaN() } ?: 25.0
        String.format(Locale.US, "%.1f", v).replace('.', ',')
    }
    val captainId = remember(starters) {
        starters.filter { it.group != PositionGroup.GK }.maxByOrNull { it.overall }?.id
    }

    val panelBg = blendColor(teamColor, Color(0xFF475563), 0.55f)
    val darkBg = Color(0xFF151920)

    Column(modifier = Modifier.fillMaxSize()) {
        // Main split region
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            // Diagonal background canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRect(color = darkBg)

                // Subtle sheen stripes on right dark side
                val stripeW = w * 0.08f
                for (i in 0..4) {
                    val sx = w * (0.38f + i * 0.14f)
                    drawPath(
                        path = Path().apply {
                            moveTo(sx, 0f)
                            lineTo(sx + stripeW, 0f)
                            lineTo(sx - w * 0.06f + stripeW, h)
                            lineTo(sx - w * 0.06f, h)
                            close()
                        },
                        color = Color.White.copy(alpha = 0.028f)
                    )
                }

                // Left slanted team-color panel
                drawPath(
                    path = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w * 0.39f, 0f)
                        lineTo(w * 0.32f, h)
                        lineTo(0f, h)
                        close()
                    },
                    brush = Brush.verticalGradient(
                        listOf(panelBg.copy(alpha = 0.96f), panelBg.copy(alpha = 0.78f))
                    )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 38.dp, bottom = 6.dp, start = 18.dp, end = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT: Club crest, uppercase name, vs opponent, stat chips
                Column(
                    modifier = Modifier
                        .weight(0.35f)
                        .fillMaxHeight()
                        .padding(end = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = leagueName,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = if (isHome) "Tuan Rumah" else "Tim Tamu",
                            color = Color(0xFFD6E0E8),
                            fontSize = 8.5.sp
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        ClubBadge(clubShort, clubColorHex, "#FFFFFF", 46.dp, clubId)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = clubName.uppercase(),
                            color = Color.White,
                            fontSize = 19.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isHome) "Kandang · vs" else "Tandang · vs",
                                color = Color(0xFFE0E6EC),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                            ClubBadge(oppShort, oppColorHex, "#FFFFFF", 14.dp, oppId)
                            Text(
                                text = oppName,
                                color = Color.White,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Stat chips matching reference: FORMASI | OVR | USIA
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            PrematchChip("FORMASI", formationCode)
                            PrematchChip("OVR", avgOvr.toString())
                        }
                        PrematchChip("USIA", avgAge)
                    }
                }

                // RIGHT: Perspective trapezoid pitch + 11 player plates
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(0.65f)
                        .fillMaxHeight()
                ) {
                    val cw = maxWidth
                    val ch = maxHeight

                    // Draw perspective pitch lines
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val topY = h * 0.08f
                        val botY = h * 0.96f
                        val topL = w * 0.14f
                        val topR = w * 0.86f
                        val botL = w * 0.01f
                        val botR = w * 0.99f
                        val lineCol = Color.White.copy(alpha = 0.28f)
                        val stroke = Stroke(width = 1.6f)

                        fun mapX(nx: Float, ny: Float): Float {
                            val left = topL + (botL - topL) * ny
                            val right = topR + (botR - topR) * ny
                            return left + (right - left) * nx
                        }
                        fun mapY(ny: Float): Float = topY + (botY - topY) * ny

                        // Outer trapezoid
                        drawPath(
                            path = Path().apply {
                                moveTo(topL, topY)
                                lineTo(topR, topY)
                                lineTo(botR, botY)
                                lineTo(botL, botY)
                                close()
                            },
                            color = lineCol,
                            style = stroke
                        )
                        // Halfway line
                        val midY = mapY(0.60f)
                        drawLine(lineCol, Offset(mapX(0f, 0.60f), midY), Offset(mapX(1f, 0.60f), midY), 1.5f)
                        // Center ellipse
                        drawOval(
                            color = lineCol,
                            topLeft = Offset(w * 0.5f - w * 0.11f, midY - h * 0.09f),
                            size = Size(w * 0.22f, h * 0.18f),
                            style = stroke
                        )
                        // Top penalty box (GK side)
                        val pY = mapY(0.22f)
                        drawPath(
                            path = Path().apply {
                                moveTo(mapX(0.24f, 0f), mapY(0f))
                                lineTo(mapX(0.76f, 0f), mapY(0f))
                                lineTo(mapX(0.76f, 0.22f), pY)
                                lineTo(mapX(0.24f, 0.22f), pY)
                                close()
                            },
                            color = lineCol,
                            style = stroke
                        )
                        // 6-yard box
                        val sY = mapY(0.10f)
                        drawPath(
                            path = Path().apply {
                                moveTo(mapX(0.38f, 0f), mapY(0f))
                                lineTo(mapX(0.62f, 0f), mapY(0f))
                                lineTo(mapX(0.62f, 0.10f), sY)
                                lineTo(mapX(0.38f, 0.10f), sY)
                                close()
                            },
                            color = lineCol,
                            style = stroke
                        )
                    }

                    // Position 11 players onto the perspective pitch (GK near top, FWD near bottom)
                    starters.forEachIndexed { idx, player ->
                        val raw = coords.getOrElse(idx) { 0.5f to 0.5f }
                        // Formation coords have GK at y=0.91 and FWD at y=0.18 -> flip so GK is at top
                        val ny = (1f - raw.second).coerceIn(0.08f, 0.88f)
                        val nx = raw.first.coerceIn(0.10f, 0.90f)
                        val leftAtY = 0.14f + (0.01f - 0.14f) * ny
                        val rightAtY = 0.86f + (0.99f - 0.86f) * ny
                        val px = (leftAtY + (rightAtY - leftAtY) * nx).coerceIn(0.10f, 0.90f)
                        val py = (0.08f + (0.86f - 0.08f) * ny).coerceIn(0.09f, 0.84f)

                        val num = if (idx == 0 || player.group == PositionGroup.GK) 1 else (abs(player.id.hashCode()) % 35) + 2
                        val isCap = player.id == captainId
                        val shortName = formatShortPlayerName(player.name)

                        Column(
                            modifier = Modifier
                                .offset(x = (cw * px) - 42.dp, y = (ch * py) - 20.dp)
                                .width(84.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Player avatar circle (clean jersey-colored portrait badge)
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (idx == 0) Color(0xFF2B6F4A) else teamColor.copy(alpha = 0.95f)
                                    )
                                    .border(1.5.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = playerInitials(player.name),
                                    color = Color.White,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            // White broadcast nameplate: [num] Name [C]
                            Row(
                                modifier = Modifier
                                    .offset(y = (-2).dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color(0xF2F1F5F9))
                                    .padding(end = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFD5DCE4))
                                        .padding(horizontal = 3.5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = num.toString(),
                                        color = Color(0xFF111827),
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Text(
                                    text = shortName,
                                    color = Color(0xFF111827),
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp, vertical = 1.dp)
                                        .widthIn(max = 52.dp)
                                )
                                if (isCap) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(Color(0xFF3A82F6))
                                            .padding(horizontal = 2.5.dp)
                                    ) {
                                        Text("C", color = Color.White, fontSize = 6.5.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ─── BOTTOM BAR: PEMAIN CADANGAN ────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .background(Color(0xFF1A222D))
                .border(0.75.dp, Color(0x44FFFFFF))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "PEMAIN CADANGAN",
                color = Color(0xFFB5C0CC),
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.7.sp
            )
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                bench.take(8).forEach { sub ->
                    val sNum = if (sub.group == PositionGroup.GK) 13 else (abs(sub.id.hashCode()) % 35) + 12
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(teamColor.copy(alpha = 0.65f))
                                .border(1.dp, Color(0x88FFFFFF), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = playerInitials(sub.name),
                                color = Color.White,
                                fontSize = 6.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "$sNum ${formatShortPlayerName(sub.name)}",
                            color = Color(0xFFE2E8F0),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrematchHeadToHeadSlide(
    save: CareerSave,
    leagueName: String,
    homeClub: Club?,
    awayClub: Club?,
    homeXI: List<Player>,
    awayXI: List<Player>,
    homeColor: Color,
    awayColor: Color,
    match: LiveMatchState,
    onStartMatch: () -> Unit
) {
    val homeOvr = homeXI.map { it.overall }.average().takeIf { !it.isNaN() }?.toInt() ?: 75
    val awayOvr = awayXI.map { it.overall }.average().takeIf { !it.isNaN() }?.toInt() ?: 75
    val homeAtt = homeXI.filter { it.group != PositionGroup.GK }.map { it.attacking }.average().takeIf { !it.isNaN() }?.toInt() ?: 74
    val awayAtt = awayXI.filter { it.group != PositionGroup.GK }.map { it.attacking }.average().takeIf { !it.isNaN() }?.toInt() ?: 74
    val homeMid = homeXI.filter { it.group != PositionGroup.GK }.map { it.passing }.average().takeIf { !it.isNaN() }?.toInt() ?: 74
    val awayMid = awayXI.filter { it.group != PositionGroup.GK }.map { it.passing }.average().takeIf { !it.isNaN() }?.toInt() ?: 74
    val homeDef = homeXI.map { it.defending }.average().takeIf { !it.isNaN() }?.toInt() ?: 72
    val awayDef = awayXI.map { it.defending }.average().takeIf { !it.isNaN() }?.toInt() ?: 72

    val standings = save.clubs
        .filter { it.leagueId == homeClub?.leagueId }
        .sortedWith(compareByDescending<Club> { it.points }.thenByDescending { it.goalDifference }.thenByDescending { it.goalsFor })
    val homeRank = (standings.indexOfFirst { it.id == match.homeClubId } + 1).coerceAtLeast(1)
    val awayRank = (standings.indexOfFirst { it.id == match.awayClubId } + 1).coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    listOf(homeColor.copy(alpha = 0.25f), Color(0xFF13171D), awayColor.copy(alpha = 0.25f))
                )
            )
            .padding(top = 42.dp, bottom = 12.dp, start = 20.dp, end = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Teams Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                ClubBadge(match.homeShort, match.homeColorHex, "#FFFFFF", 38.dp, match.homeClubId)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(match.homeName.uppercase(), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("#$homeRank · ${homeClub?.points ?: 0} Poin · ${homeClub?.won ?: 0}M ${homeClub?.drawn ?: 0}S ${homeClub?.lost ?: 0}K", color = Color(0xFFB8C4D0), fontSize = 9.sp)
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 10.dp)) {
                Text(leagueName, color = Color(0xFFCBD5E1), fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                Text("SALING BERHADAPAN", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.weight(1f)
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(match.awayName.uppercase(), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("#$awayRank · ${awayClub?.points ?: 0} Poin · ${awayClub?.won ?: 0}M ${awayClub?.drawn ?: 0}S ${awayClub?.lost ?: 0}K", color = Color(0xFFB8C4D0), fontSize = 9.sp)
                }
                Spacer(Modifier.width(8.dp))
                ClubBadge(match.awayShort, match.awayColorHex, "#FFFFFF", 38.dp, match.awayClubId)
            }
        }

        // Comparison bars
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xBB19212B))
                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            H2HBarRow("OVERALL TIM", homeOvr, awayOvr, homeColor, awayColor)
            H2HBarRow("SERANGAN", homeAtt, awayAtt, homeColor, awayColor)
            H2HBarRow("KREATIVITAS", homeMid, awayMid, homeColor, awayColor)
            H2HBarRow("PERTAHANAN", homeDef, awayDef, homeColor, awayColor)
        }

        // Bottom CTA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("FORMA", color = FMColors.TextSecondary, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(4.dp))
                (homeClub?.form?.takeLast(5) ?: emptyList()).forEach { FormPill(it, 15.dp) }
            }

            Box(
                modifier = Modifier
                    .height(34.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFB31212))
                    .clickable { onStartMatch() }
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("MULAI PERTANDINGAN  ▶", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                (awayClub?.form?.takeLast(5) ?: emptyList()).forEach { FormPill(it, 15.dp) }
                Spacer(Modifier.width(4.dp))
                Text("FORMA", color = FMColors.TextSecondary, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun H2HBarRow(label: String, left: Int, right: Int, homeColor: Color, awayColor: Color) {
    val total = (left + right).coerceAtLeast(1)
    val leftFrac = (left.toFloat() / total.toFloat()).coerceIn(0.15f, 0.85f)
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(left.toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black, modifier = Modifier.width(30.dp))
            Text(label, color = Color(0xFFB8C4D0), fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp, textAlign = TextAlign.Center)
            Text(right.toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.End, modifier = Modifier.width(30.dp))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color(0xFF0F141A))
        ) {
            Box(Modifier.weight(leftFrac).fillMaxHeight().background(homeColor))
            Spacer(Modifier.width(2.dp))
            Box(Modifier.weight(1f - leftFrac).fillMaxHeight().background(awayColor))
        }
    }
}

@Composable
private fun PrematchChip(label: String, value: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(2.dp))
            .background(Color(0xCC222B35))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, color = Color(0xFFBDC7D2), fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
        Text(value, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
    }
}

internal fun formatShortPlayerName(fullName: String): String {
    val parts = fullName.trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "Player"
        parts.size == 1 -> parts[0]
        else -> "${parts.first().first()}. ${parts.last()}"
    }
}

internal fun playerInitials(fullName: String): String {
    val parts = fullName.trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "P"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
}

internal fun blendColor(a: Color, b: Color, ratio: Float): Color {
    val r = ratio.coerceIn(0f, 1f)
    return Color(
        red = a.red * (1f - r) + b.red * r,
        green = a.green * (1f - r) + b.green * r,
        blue = a.blue * (1f - r) + b.blue * r,
        alpha = 1f
    )
}
