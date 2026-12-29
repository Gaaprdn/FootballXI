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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fm27.manager.data.LeagueData
import com.fm27.manager.ui.components.ClubBadge
import com.fm27.manager.ui.components.FMGlassCard
import com.fm27.manager.ui.components.RatingBadge
import com.fm27.manager.ui.theme.FMColors

@Composable
fun NewCareerScreen(
    isBusy: Boolean,
    onStartCareer: (managerName: String, nationality: String, clubId: String) -> Unit
) {
    val (leagues, clubs, _) = remember { LeagueData.createInitialWorld() }
    var managerName by remember { mutableStateOf("Coach Arya") }
    var nationality by remember { mutableStateOf("Indonesia") }
    var selectedLeagueId by remember { mutableStateOf("epl") }
    var selectedClubId by remember { mutableStateOf("ars") }

    val filteredClubs = remember(selectedLeagueId) {
        clubs.filter { it.leagueId == selectedLeagueId }.sortedByDescending { it.prestige }
    }
    val selectedClub = remember(selectedClubId, clubs) {
        clubs.find { it.id == selectedClubId } ?: filteredClubs.firstOrNull()
    }

    LaunchedEffect(selectedLeagueId) {
        if (filteredClubs.none { it.id == selectedClubId }) {
            selectedClubId = filteredClubs.firstOrNull()?.id ?: ""
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0F2230), Color(0xFF09151F), Color(0xFF071018))
                )
            )
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left column: Title + Manager Profile + Selected Club Preview + Start Button
        Column(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "FM27 MOBILE",
                color = FMColors.PitchGreen,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "Karir Baru • Musim 2026/27 • Update Transfer Terbaru",
                color = FMColors.TextSecondary,
                fontSize = 11.sp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = managerName,
                    onValueChange = { managerName = it },
                    label = { Text("Nama Manajer", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1.2f)
                )
                OutlinedTextField(
                    value = nationality,
                    onValueChange = { nationality = it },
                    label = { Text("Negara", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            if (selectedClub != null) {
                FMGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    borderColor = FMColors.PitchGreen.copy(alpha = 0.5f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ClubBadge(
                            shortName = selectedClub.shortName,
                            primaryHex = selectedClub.primaryColorHex,
                            secondaryHex = selectedClub.secondaryColorHex,
                            size = 58.dp,
                            clubId = selectedClub.id
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                selectedClub.name.uppercase(),
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${selectedClub.stadiumName} • ${selectedClub.country}",
                                color = FMColors.TextSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                "Budget: €${"%.1f".format(selectedClub.transferBudgetM)}M • Prestige ${selectedClub.prestige}",
                                color = FMColors.Cyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Target Board: ${selectedClub.boardObjective}",
                        color = FMColors.Gold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Button(
                onClick = { onStartCareer(managerName, nationality, selectedClubId) },
                enabled = !isBusy && selectedClubId.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FMColors.PitchGreen)
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = FMColors.BgDark, strokeWidth = 2.5.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Menyiapkan 6 Liga...", color = FMColors.BgDark, fontWeight = FontWeight.Bold)
                } else {
                    Text("MULAI KARIR MANAJER", color = Color(0xFF061A0E), fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
            }
        }

        // Right column: League Filter Chips + Club List with real Transfermarkt logos
        Column(
            modifier = Modifier
                .weight(1.15f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(leagues) { lg ->
                    val active = lg.id == selectedLeagueId
                    FilterChip(
                        selected = active,
                        onClick = { selectedLeagueId = lg.id },
                        label = { Text("${lg.shortName} • ${lg.country}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filteredClubs) { club ->
                    val selected = club.id == selectedClubId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) FMColors.CardElevated else FMColors.CardBg)
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) FMColors.PitchGreen else FMColors.Border,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedClubId = club.id }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ClubBadge(club.shortName, club.primaryColorHex, club.secondaryColorHex, 34.dp, club.id)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(club.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                            Text(
                                "Budget €${"%.1f".format(club.transferBudgetM)}M • ${club.boardObjective}",
                                color = FMColors.TextSecondary,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                        RatingBadge(club.prestige)
                    }
                }
            }
        }
    }
}
