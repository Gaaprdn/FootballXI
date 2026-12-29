package com.fm27.manager.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fm27.manager.data.Club
import com.fm27.manager.data.Player
import com.fm27.manager.data.PositionGroup
import com.fm27.manager.ui.components.*
import com.fm27.manager.ui.theme.FMColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen landscape Player Profile matching the reference design.
 */
@Composable
fun PlayerProfileScreen(
    player: Player,
    club: Club?,
    isUserPlayer: Boolean,
    onBack: () -> Unit,
    onRenewContract: ((String) -> Unit)? = null,
    onSellPlayer: ((String) -> Unit)? = null,
    onBuyPlayer: ((String, Double) -> Unit)? = null,
    onScoutPlayer: ((String) -> Unit)? = null,
    onToggleShortlist: ((String) -> Unit)? = null,
    isShortlisted: Boolean = false
) {
    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("PROFILE", "STATS", "CONTRACT", "TRAINING")

    val clubPrimary = club?.let { parseHexColor(it.primaryColorHex, FMColors.Cyan) } ?: FMColors.Cyan
    val clubSecondary = club?.let { parseHexColor(it.secondaryColorHex, FMColors.BgDark) } ?: Color(0xFF1A3A5C)
    val shirtNum = remember(player.id, player.group) {
        when (player.group) {
            PositionGroup.GK -> listOf(1, 13, 21)[abs(player.id.hashCode()) % 3]
            PositionGroup.DEF -> (abs(player.id.hashCode()) % 6) + 2
            PositionGroup.MID -> (abs(player.id.hashCode()) % 11) + 6
            PositionGroup.FWD -> listOf(7, 9, 10, 11, 19, 20)[abs(player.id.hashCode()) % 6]
        }
    }

    // Derive rich FM-style attributes deterministically from player core stats
    val h = abs(player.name.hashCode())
    fun vary(base: Int, salt: Int, spread: Int = 5): Int {
        val delta = ((h / (salt.coerceAtLeast(1))) % (spread * 2 + 1)) - spread
        return (base + delta).coerceIn(25, 99)
    }

    val isGk = player.group == PositionGroup.GK
    val technical = if (isGk) {
        listOf(
            "Reflexes" to vary(player.goalkeeping, 3, 4),
            "Handling" to vary(player.goalkeeping, 7, 5),
            "Command Area" to vary(player.goalkeeping, 11, 6),
            "Kicking" to vary(player.passing, 13, 6),
            "One on Ones" to vary(player.goalkeeping, 17, 5),
            "Distribution" to vary(player.passing, 19, 4)
        )
    } else {
        listOf(
            "Dribbling" to vary((player.attacking + player.pace) / 2, 3, 4),
            "First Touch" to vary((player.attacking + player.passing) / 2, 7, 4),
            "Technique" to vary((player.passing + player.overall) / 2, 11, 4),
            "Crossing" to vary(player.passing, 13, 6),
            "Passing" to player.passing.coerceIn(30, 99),
            "Finishing" to player.attacking.coerceIn(25, 99)
        )
    }
    val mental = listOf(
        "Flair" to vary((player.attacking + player.overall) / 2, 23, 6),
        "Vision" to vary(player.passing, 29, 4),
        "Decisions" to vary(player.overall, 31, 4),
        "Composure" to vary(player.overall, 37, 5),
        "Off the Ball" to vary((player.attacking + player.pace) / 2, 41, 5),
        "Determination" to vary(player.morale, 43, 6)
    )
    val physical = listOf(
        "Acceleration" to vary(player.pace, 47, 4),
        "Agility" to vary((player.pace + player.stamina) / 2, 53, 5),
        "Pace" to player.pace.coerceIn(35, 99),
        "Balance" to vary((player.overall + player.stamina) / 2, 59, 5),
        "Stamina" to player.stamina.coerceIn(40, 99)
    )

    val valueLow = (player.marketValueM * 0.90).coerceAtLeast(0.4)
    val valueHigh = (player.marketValueM * 1.15).coerceAtLeast(0.6)
    val isWonderkid = player.age <= 21 && player.potential >= 87
    val isStar = player.overall >= 85
    val foot = if (h % 4 == 0) "Left" else if (h % 9 == 0) "Both" else "Right"
    val contractUntil = 2026 + player.contractYears.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF10202C), Color(0xFF0A141E), Color(0xFF071018))
                )
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // ─── TOP BAR ───────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(clubPrimary.copy(alpha = 0.25f), Color(0xE610202C), Color(0xE60C1924))
                    )
                )
                .border(1.dp, FMColors.Border, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x44FFFFFF))
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            if (club != null) {
                ClubBadge(
                    shortName = club.shortName,
                    primaryHex = club.primaryColorHex,
                    secondaryHex = club.secondaryColorHex,
                    size = 30.dp,
                    clubId = club.id
                )
                Spacer(Modifier.width(8.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${player.name.uppercase()} #$shirtNum",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${player.position} • ${player.nationality.uppercase()} • ${player.age} YRS",
                    color = FMColors.TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }

            // Status Badges
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                if (isWonderkid) {
                    StatusPill("WONDERKID", FMColors.Gold)
                }
                if (isStar) {
                    StatusPill("STARRING", FMColors.Purple)
                }
                StatusPill(
                    if (player.injuryWeeks > 0) "INJ (${player.injuryWeeks}w)" else "FIT (${player.fitness}%)",
                    if (player.injuryWeeks > 0) FMColors.Red else FMColors.PitchGreen
                )
            }
            Spacer(Modifier.width(10.dp))

            // Top Right Tabs
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                tabs.forEachIndexed { idx, label ->
                    val selected = activeTab == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (selected) FMColors.PitchGreen.copy(alpha = 0.22f)
                                else Color.Transparent
                            )
                            .border(
                                width = if (selected) 1.dp else 0.dp,
                                color = if (selected) FMColors.PitchGreen else Color.Transparent,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { activeTab = idx }
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (selected) FMColors.PitchGreen else FMColors.TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // ─── MAIN TWO-COLUMN BODY ──────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // LEFT COLUMN: PLAYER INFO CARD
            Column(
                modifier = Modifier
                    .width(235.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xE8101F2A))
                    .border(1.dp, FMColors.Border, RoundedCornerShape(12.dp))
            ) {
                // Header banner with club color diagonal stripe
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(162.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(clubPrimary.copy(alpha = 0.65f), clubSecondary.copy(alpha = 0.45f), Color(0xFF0E1F2B))
                            )
                        )
                ) {
                    Text(
                        text = "PLAYER INFO",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(10.dp)
                    )

                    // Hexagonal Portrait Center
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = 12.dp)
                            .size(116.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        HexPortraitFrame(
                            initials = player.name.split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercase() }.joinToString(""),
                            primaryColor = clubPrimary,
                            secondaryColor = clubSecondary,
                            modifier = Modifier.size(106.dp)
                        )
                        // Small real club crest badge at top-right of portrait
                        if (club != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 4.dp, end = 0.dp)
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xCC0D1B26))
                                    .border(1.dp, FMColors.Gold.copy(alpha = 0.7f), CircleShape)
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                ClubBadge(club.shortName, club.primaryColorHex, club.secondaryColorHex, 24.dp, club.id)
                            }
                        }
                        // OVR Hex badge at bottom center
                        HexOvrBadge(
                            rating = player.overall,
                            size = 44.dp,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .offset(y = 14.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = player.name.uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${player.position} • ${player.age} YEARS OLD",
                        color = FMColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = FMColors.Border.copy(alpha = 0.7f))
                    Spacer(Modifier.height(6.dp))

                    // Value & Wage Row
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1.2f)) {
                            Text("VALUE:", color = FMColors.TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "€${"%.1f".format(valueLow)}M - €${"%.1f".format(valueHigh)}M",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                        Column(modifier = Modifier.weight(0.9f), horizontalAlignment = Alignment.End) {
                            Text("WAGE:", color = FMColors.TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "€${player.wageK}K/wk",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                "until $contractUntil",
                                color = FMColors.TextMuted,
                                fontSize = 8.5.sp
                            )
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    // Bottom chips + mini position pitch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InfoChip("Foot", foot, Modifier.weight(0.85f))
                        InfoChip("Nat", player.nationality.take(6), Modifier.weight(1f))
                        InfoChip("Pot", player.potential.toString(), Modifier.weight(0.7f), FMColors.Gold)
                        // Mini position map
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(42.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, FMColors.Border, RoundedCornerShape(6.dp))
                        ) {
                            HorizontalPitchCanvas(compact = true)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val (px, py) = when (player.group) {
                                    PositionGroup.GK -> 0.14f to 0.50f
                                    PositionGroup.DEF -> 0.30f to 0.50f
                                    PositionGroup.MID -> 0.56f to 0.50f
                                    PositionGroup.FWD -> 0.80f to 0.50f
                                }
                                drawCircle(
                                    color = FMColors.PitchGreen,
                                    radius = 5.5f,
                                    center = Offset(size.width * px, size.height * py)
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 5.5f,
                                    center = Offset(size.width * px, size.height * py),
                                    style = Stroke(1.5f)
                                )
                            }
                        }
                    }
                }
            }

            // RIGHT COLUMN: ATTRIBUTES + ACTIONS
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Main panel changes based on selected tab
                FMGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    when (activeTab) {
                        0 -> {
                            Text(
                                text = "ATTRIBUTES",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AttributeColumn("TECHNICAL", technical, Modifier.weight(1f))
                                AttributeColumn("MENTAL", mental, Modifier.weight(1f))
                                AttributeColumn("PHYSICAL", physical, Modifier.weight(1f))
                            }
                        }
                        1 -> {
                            Text("SEASON & CAREER STATISTICS", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatBox("Season Apps", player.seasonAppearances.toString(), FMColors.Cyan, Modifier.weight(1f))
                                StatBox("Season Goals", player.seasonGoals.toString(), FMColors.PitchGreen, Modifier.weight(1f))
                                StatBox("Season Assists", player.seasonAssists.toString(), FMColors.Gold, Modifier.weight(1f))
                                StatBox("Avg Rating", if (player.seasonAppearances > 0) "%.2f".format(player.avgRating) else "-", Color.White, Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatBox("Career Apps", player.careerAppearances.toString(), FMColors.TextPrimary, Modifier.weight(1f))
                                StatBox("Career Goals", player.careerGoals.toString(), FMColors.PitchGreen, Modifier.weight(1f))
                                StatBox("Career Assists", player.careerAssists.toString(), FMColors.Gold, Modifier.weight(1f))
                                StatBox("Cards (Y/R)", "${player.seasonYellowCards}/${player.seasonRedCards}", FMColors.Amber, Modifier.weight(1f))
                            }
                        }
                        2 -> {
                            Text("CONTRACT & TRANSFER DETAILS", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatBox("Weekly Wage", "€${player.wageK}K/wk", FMColors.Cyan, Modifier.weight(1f))
                                StatBox("Contract Left", "${player.contractYears} Years ($contractUntil)", FMColors.Gold, Modifier.weight(1f))
                                StatBox("Market Value", "€${"%.1f".format(player.marketValueM)}M", FMColors.PitchGreen, Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Morale: ${player.morale}% • Fitness: ${player.fitness}% • Transfer Listed: ${if (player.isTransferListed) "Yes" else "No"}",
                                color = FMColors.TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        else -> {
                            Text("TRAINING & DEVELOPMENT", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatBox("Current OVR", player.overall.toString(), FMColors.PitchGreen, Modifier.weight(1f))
                                StatBox("Potential", player.potential.toString(), FMColors.Gold, Modifier.weight(1f))
                                StatBox("Growth Headroom", "+${(player.potential - player.overall).coerceAtLeast(0)}", FMColors.Cyan, Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Recommended Role: ${if (isGk) "Sweeper Keeper" else if (player.position in listOf("LW", "RW")) "Inside Forward (Attack)" else if (player.group == PositionGroup.FWD) "Advanced Forward" else if (player.group == PositionGroup.MID) "Box-to-Box Midfielder" else "Ball-Playing Defender"}",
                                color = FMColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Bottom Season Stats + Action Buttons Strip
                FMGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Season Stats: ",
                            color = FMColors.TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "${player.seasonAppearances} Apps • ${player.seasonGoals} Goals • ${player.seasonAssists} Assists • ${if (player.seasonAppearances > 0) "%.2f".format(player.avgRating) else "0.00"} Rating",
                            color = FMColors.TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(7.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isUserPlayer) {
                            ProfileActionButton(
                                icon = Icons.Default.Description,
                                label = "CONTRACT",
                                modifier = Modifier.weight(1f),
                                accent = FMColors.PitchGreen
                            ) { onRenewContract?.invoke(player.id) }
                            ProfileActionButton(
                                icon = Icons.Default.SwapHoriz,
                                label = "SELL PLAYER",
                                modifier = Modifier.weight(1f),
                                accent = FMColors.Red
                            ) { onSellPlayer?.invoke(player.id); onBack() }
                            ProfileActionButton(
                                icon = Icons.Default.FitnessCenter,
                                label = "TRAIN ROLE",
                                modifier = Modifier.weight(1f)
                            ) { activeTab = 3 }
                            ProfileActionButton(
                                icon = Icons.Default.BarChart,
                                label = "VIEW STATS",
                                modifier = Modifier.weight(1f)
                            ) { activeTab = 1 }
                        } else {
                            ProfileActionButton(
                                icon = Icons.Default.ShoppingCart,
                                label = "MAKE BID",
                                modifier = Modifier.weight(1.2f),
                                accent = FMColors.PitchGreen
                            ) { onBuyPlayer?.invoke(player.id, player.marketValueM) }
                            ProfileActionButton(
                                icon = Icons.Default.Search,
                                label = "SCOUT REPORT",
                                modifier = Modifier.weight(1f),
                                accent = FMColors.Cyan
                            ) { onScoutPlayer?.invoke(player.id) }
                            ProfileActionButton(
                                icon = if (isShortlisted) Icons.Default.Star else Icons.Default.StarBorder,
                                label = if (isShortlisted) "SHORTLISTED" else "SHORTLIST",
                                modifier = Modifier.weight(1f),
                                accent = FMColors.Gold
                            ) { onToggleShortlist?.invoke(player.id) }
                            ProfileActionButton(
                                icon = Icons.Default.BarChart,
                                label = "VIEW STATS",
                                modifier = Modifier.weight(1f)
                            ) { activeTab = 1 }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttributeColumn(
    title: String,
    items: List<Pair<String, Int>>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0x660B1822))
            .border(0.75.dp, FMColors.Border.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .padding(8.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = title,
            color = FMColors.TextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.6.sp
        )
        items.forEach { (label, value) ->
            AttributeBar(label, value)
        }
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.65f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}

@Composable
private fun InfoChip(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color = Color.White) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF152735))
            .border(0.75.dp, FMColors.Border, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 5.dp)
    ) {
        Text(label, color = FMColors.TextMuted, fontSize = 8.sp, maxLines = 1)
        Text(value, color = valueColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ProfileActionButton(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    accent: Color = FMColors.TextPrimary,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(Color(0xFF1A3142))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(7.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            color = accent,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HexPortraitFrame(
    initials: String,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val cx = size.width / 2f
            val cy = size.height / 2f
            val path = Path()
            for (i in 0..5) {
                val angle = (PI / 3.0 * i - PI / 2.0)
                val x = cx + (r * 0.94f) * cos(angle).toFloat()
                val y = cy + (r * 0.94f) * sin(angle).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    listOf(primaryColor.copy(alpha = 0.9f), secondaryColor.copy(alpha = 0.85f), Color(0xFF0E1D28))
                )
            )
            drawPath(
                path = path,
                brush = Brush.verticalGradient(listOf(Color(0xFFF3D170), Color(0xFF9C7624))),
                style = Stroke(width = 6f)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.82f),
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = initials,
                color = FMColors.Gold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.offset(y = (-6).dp)
            )
        }
    }
}
