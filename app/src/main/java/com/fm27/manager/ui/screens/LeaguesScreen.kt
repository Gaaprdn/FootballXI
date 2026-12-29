package com.fm27.manager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fm27.manager.data.CareerSave
import com.fm27.manager.data.PositionGroup
import com.fm27.manager.engine.SeasonEngine
import com.fm27.manager.ui.components.ClubBadge
import com.fm27.manager.ui.theme.FMColors

@Composable
fun LeaguesScreen(save: CareerSave) {
    var selectedLeagueId by remember { mutableStateOf(save.userClub?.leagueId ?: "epl") }
    var subTab by remember { mutableIntStateOf(0) } // 0=Klasemen, 1=Top Skor, 2=Assist, 3=Clean Sheet, 4=Jadwal

    val league = save.leagues.find { it.id == selectedLeagueId } ?: save.leagues.first()
    val standings = SeasonEngine.getLeagueStandings(save, league.id)
    val leagueClubIds = standings.map { it.id }.toSet()
    val clubMap = save.clubs.associateBy { it.id }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FMColors.BgDark)
    ) {
        // 6-League Selector
        LazyRow(
            modifier = Modifier.fillMaxWidth().background(FMColors.CardBg).padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(save.leagues) { lg ->
                FilterChip(
                    selected = lg.id == selectedLeagueId,
                    onClick = { selectedLeagueId = lg.id },
                    label = { Text("${lg.shortName} (Div ${lg.tier})", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        // Sub-tabs
        ScrollableTabRow(
            selectedTabIndex = subTab,
            containerColor = FMColors.CardBg,
            contentColor = FMColors.PitchGreen,
            edgePadding = 8.dp
        ) {
            listOf("Klasemen", "Top Skor", "Top Assist", "Clean Sheet", "Jadwal").forEachIndexed { idx, title ->
                Tab(selected = subTab == idx, onClick = { subTab = idx }, text = { Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold) })
            }
        }

        when (subTab) {
            0 -> {
                LazyColumn(contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("#", color = FMColors.TextMuted, fontSize = 11.sp, modifier = Modifier.width(24.dp))
                            Text("Klub", color = FMColors.TextMuted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Text("M", color = FMColors.TextMuted, fontSize = 11.sp, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                            Text("M-S-K", color = FMColors.TextMuted, fontSize = 10.sp, modifier = Modifier.width(46.dp), textAlign = TextAlign.Center)
                            Text("SG", color = FMColors.TextMuted, fontSize = 11.sp, modifier = Modifier.width(30.dp), textAlign = TextAlign.Center)
                            Text("Poin", color = FMColors.TextMuted, fontSize = 11.sp, modifier = Modifier.width(34.dp), textAlign = TextAlign.End)
                        }
                    }
                    itemsIndexed(standings) { idx, c ->
                        val isUser = c.id == save.userClubId
                        val isPromo = league.promotionSpots > 0 && idx < league.promotionSpots
                        val isReleg = league.relegationSpots > 0 && idx >= standings.size - league.relegationSpots
                        val stripeColor = when {
                            isUser -> FMColors.PitchGreen
                            isPromo -> FMColors.Cyan
                            isReleg -> FMColors.Red
                            idx == 0 && league.tier == 1 -> FMColors.Gold
                            else -> FMColors.Border
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isUser) FMColors.CardElevated else FMColors.CardBg)
                                .border(1.dp, if (isUser) FMColors.PitchGreen.copy(alpha = 0.6f) else FMColors.Border.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${idx + 1}", color = stripeColor, fontWeight = FontWeight.Black, fontSize = 12.sp, modifier = Modifier.width(24.dp))
                            ClubBadge(c.shortName, c.primaryColorHex, c.secondaryColorHex, 24.dp, c.id)
                            Spacer(Modifier.width(6.dp))
                            Text(c.name, color = FMColors.TextPrimary, fontSize = 12.sp, fontWeight = if (isUser) FontWeight.Bold else FontWeight.Medium, maxLines = 1, modifier = Modifier.weight(1f))
                            Text("${c.played}", color = FMColors.TextSecondary, fontSize = 11.sp, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                            Text("${c.won}-${c.drawn}-${c.lost}", color = FMColors.TextSecondary, fontSize = 10.sp, modifier = Modifier.width(46.dp), textAlign = TextAlign.Center)
                            Text(if (c.goalDifference > 0) "+${c.goalDifference}" else "${c.goalDifference}", color = FMColors.TextSecondary, fontSize = 11.sp, modifier = Modifier.width(30.dp), textAlign = TextAlign.Center)
                            Text("${c.points}", color = FMColors.PitchGreen, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, modifier = Modifier.width(34.dp), textAlign = TextAlign.End)
                        }
                    }
                }
            }
            1 -> {
                val leaders = save.players
                    .filter { it.clubId in leagueClubIds }
                    .sortedWith(compareByDescending<com.fm27.manager.data.Player> { it.seasonGoals }.thenByDescending { it.seasonAssists })
                    .take(25)
                LeaderboardList(leaders, clubMap, "Gol") { "${it.seasonGoals}" }
            }
            2 -> {
                val leaders = save.players
                    .filter { it.clubId in leagueClubIds }
                    .sortedWith(compareByDescending<com.fm27.manager.data.Player> { it.seasonAssists }.thenByDescending { it.seasonGoals })
                    .take(25)
                LeaderboardList(leaders, clubMap, "Assist") { "${it.seasonAssists}" }
            }
            3 -> {
                val leaders = save.players
                    .filter { it.clubId in leagueClubIds && it.group == PositionGroup.GK }
                    .sortedByDescending { it.seasonCleanSheets }
                    .take(20)
                LeaderboardList(leaders, clubMap, "CS") { "${it.seasonCleanSheets}" }
            }
            4 -> {
                val fixtures = save.fixtures
                    .filter { it.leagueId == league.id && it.matchday == save.currentWeek }
                LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Text("Jadwal Pekan ${save.currentWeek} — ${league.name}", color = FMColors.Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    items(fixtures) { fx ->
                        val home = clubMap[fx.homeClubId]
                        val away = clubMap[fx.awayClubId]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(FMColors.CardBg)
                                .border(1.dp, FMColors.Border, RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(home?.name ?: fx.homeClubId, color = FMColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                            Text(
                                if (fx.played) "${fx.homeGoals} - ${fx.awayGoals}" else "vs",
                                color = if (fx.played) FMColors.PitchGreen else FMColors.TextMuted,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
                            Text(away?.name ?: fx.awayClubId, color = FMColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardList(
    players: List<com.fm27.manager.data.Player>,
    clubMap: Map<String, com.fm27.manager.data.Club>,
    statLabel: String,
    statValue: (com.fm27.manager.data.Player) -> String
) {
    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        itemsIndexed(players) { idx, p ->
            val club = clubMap[p.clubId]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (idx == 0) FMColors.CardElevated else FMColors.CardBg)
                    .border(1.dp, if (idx == 0) FMColors.Gold.copy(alpha = 0.6f) else FMColors.Border, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${idx + 1}", color = if (idx == 0) FMColors.Gold else FMColors.TextMuted, fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.width(26.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(p.name, color = FMColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("${club?.name ?: "-"} • ${p.position} • ${p.seasonAppearances} main", color = FMColors.TextSecondary, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(statValue(p), color = if (idx == 0) FMColors.Gold else FMColors.PitchGreen, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text(statLabel, color = FMColors.TextMuted, fontSize = 9.sp)
                }
            }
        }
    }
}
