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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fm27.manager.data.LeagueData
import com.fm27.manager.ui.components.ClubBadge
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

    LaunchedEffect(selectedLeagueId) {
        if (filteredClubs.none { it.id == selectedClubId }) {
            selectedClubId = filteredClubs.firstOrNull()?.id ?: ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FMColors.BgDark)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = "FM27 MOBILE",
            color = FMColors.PitchGreen,
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.5.sp
        )
        Text(
            text = "Karir Baru • Musim 2026/27 • 3 Negara (Divisi 1 & 2)",
            color = FMColors.TextSecondary,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = managerName,
                onValueChange = { managerName = it },
                label = { Text("Nama Manajer") },
                singleLine = true,
                modifier = Modifier.weight(1.2f)
            )
            OutlinedTextField(
                value = nationality,
                onValueChange = { nationality = it },
                label = { Text("Negara") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(14.dp))
        Text("Pilih Liga (6 Liga Tersedia)", color = FMColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(Modifier.height(6.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(leagues) { lg ->
                val active = lg.id == selectedLeagueId
                FilterChip(
                    selected = active,
                    onClick = { selectedLeagueId = lg.id },
                    label = { Text("${lg.shortName} • ${lg.country}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Text("Pilih Klub", color = FMColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredClubs) { club ->
                val selected = club.id == selectedClubId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) FMColors.CardElevated else FMColors.CardBg)
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) FMColors.PitchGreen else FMColors.Border,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedClubId = club.id }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClubBadge(club.shortName, club.primaryColorHex, club.secondaryColorHex, 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(club.name, color = FMColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            "${club.stadiumName} • Budget €${"%.1f".format(club.transferBudgetM)}M",
                            color = FMColors.TextSecondary,
                            fontSize = 11.sp
                        )
                        Text(
                            "Target: ${club.boardObjective}",
                            color = FMColors.Gold,
                            fontSize = 11.sp
                        )
                    }
                    RatingBadge(club.prestige)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { onStartCareer(managerName, nationality, selectedClubId) },
            enabled = !isBusy && selectedClubId.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = FMColors.PitchGreen)
        ) {
            if (isBusy) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = FMColors.BgDark, strokeWidth = 2.5.dp)
                Spacer(Modifier.width(8.dp))
                Text("Menyiapkan 6 Liga...", color = FMColors.BgDark, fontWeight = FontWeight.Bold)
            } else {
                Text("MULAI KARIR MANAJER", color = FMColors.BgDark, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        }
    }
}
