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
import com.fm27.manager.data.CareerSave
import com.fm27.manager.data.Player
import com.fm27.manager.data.PositionGroup
import com.fm27.manager.ui.components.RatingBadge
import com.fm27.manager.ui.theme.FMColors

@Composable
fun TransfersScreen(
    save: CareerSave,
    onBuyPlayer: (playerId: String, bidM: Double) -> Unit,
    onScoutPlayer: (playerId: String) -> Unit,
    onToggleShortlist: (playerId: String) -> Unit
) {
    val club = save.userClub ?: return
    val clubMap = save.clubs.associateBy { it.id }

    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("ALL") } // ALL, FREE, SHORTLIST, GK, DEF, MID, FWD, HISTORY
    var selectedPlayer by remember { mutableStateOf<Player?>(null) }
    var bidText by remember { mutableStateOf("") }

    val marketPlayers = remember(save.players, searchQuery, filterMode, save.shortlistPlayerIds) {
        save.players
            .filter { it.clubId != club.id }
            .filter { p ->
                when (filterMode) {
                    "FREE" -> p.clubId == null
                    "SHORTLIST" -> p.id in save.shortlistPlayerIds
                    "GK" -> p.group == PositionGroup.GK
                    "DEF" -> p.group == PositionGroup.DEF
                    "MID" -> p.group == PositionGroup.MID
                    "FWD" -> p.group == PositionGroup.FWD
                    else -> true
                }
            }
            .filter { p ->
                if (searchQuery.isBlank()) true
                else p.name.contains(searchQuery, ignoreCase = true) ||
                    p.position.contains(searchQuery, ignoreCase = true) ||
                    (clubMap[p.clubId]?.name?.contains(searchQuery, ignoreCase = true) == true)
            }
            .sortedByDescending { it.overall }
            .take(60)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FMColors.BgDark)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Bursa Transfer & Scout", color = FMColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Text("Budget: €${"%.1f".format(club.transferBudgetM)}M", color = FMColors.PitchGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari pemain, posisi, atau klub...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val filters = listOf(
                "ALL" to "Semua",
                "FREE" to "Gratis",
                "SHORTLIST" to "Shortlist (${save.shortlistPlayerIds.size})",
                "FWD" to "FWD", "MID" to "MID", "DEF" to "DEF", "GK" to "GK",
                "HISTORY" to "Riwayat"
            )
            items(filters) { (key, label) ->
                FilterChip(
                    selected = filterMode == key,
                    onClick = { filterMode = key },
                    label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        if (filterMode == "HISTORY") {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (save.transferHistory.isEmpty()) {
                    item {
                        Text("Belum ada transfer yang dilakukan.", color = FMColors.TextSecondary, modifier = Modifier.padding(16.dp))
                    }
                } else {
                    items(save.transferHistory) { tr ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(FMColors.CardBg)
                                .border(1.dp, FMColors.Border, RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        ) {
                            Text(tr.playerName, color = FMColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${tr.fromClub} → ${tr.toClub}", color = FMColors.Cyan, fontSize = 12.sp)
                            Text(
                                "€${"%.1f".format(tr.feeM)}M • Pekan ${tr.week} (${tr.seasonLabel})",
                                color = FMColors.TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(marketPlayers) { p ->
                    val pClub = clubMap[p.clubId]
                    val inShortlist = p.id in save.shortlistPlayerIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(FMColors.CardBg)
                            .border(1.dp, if (inShortlist) FMColors.Gold.copy(alpha = 0.55f) else FMColors.Border, RoundedCornerShape(12.dp))
                            .clickable {
                                selectedPlayer = p
                                bidText = if (p.clubId == null) "0.0" else "%.1f".format(p.marketValueM * 1.05)
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(p.name, color = FMColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (inShortlist) {
                                    Spacer(Modifier.width(6.dp))
                                    Text("★", color = FMColors.Gold, fontSize = 12.sp)
                                }
                            }
                            Text(
                                "${p.position} • ${p.age} th • ${pClub?.name ?: "FREE AGENT"}",
                                color = if (pClub == null) FMColors.PitchGreen else FMColors.TextSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                if (pClub == null) "Gratis (Free Agent)" else "Nilai: €${"%.1f".format(p.marketValueM)}M • Potensi: ${if (p.isScouted) p.potential.toString() else "??"}",
                                color = FMColors.Cyan,
                                fontSize = 11.sp
                            )
                        }
                        RatingBadge(p.overall)
                    }
                }
            }
        }
    }

    if (selectedPlayer != null) {
        val p = selectedPlayer!!
        val isFree = p.clubId == null
        val seller = clubMap[p.clubId]
        AlertDialog(
            onDismissRequest = { selectedPlayer = null },
            containerColor = FMColors.CardBg,
            title = { Text(p.name, color = FMColors.TextPrimary, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${p.position} • ${p.age} th • OVR ${p.overall} • POT ${if (p.isScouted) p.potential else "??"}", color = FMColors.Gold, fontSize = 12.sp)
                    Text("Klub saat ini: ${seller?.name ?: "Free Agent"}", color = FMColors.TextSecondary, fontSize = 12.sp)
                    if (!isFree) {
                        OutlinedTextField(
                            value = bidText,
                            onValueChange = { bidText = it },
                            label = { Text("Tawaran Transfer (€ Juta)") },
                            singleLine = true
                        )
                        Text("Budget tersedia: €${"%.1f".format(club.transferBudgetM)}M", color = FMColors.PitchGreen, fontSize = 11.sp)
                    } else {
                        Text("Pemain berstatus bebas transfer. Bisa direkrut gratis!", color = FMColors.PitchGreen, fontSize = 12.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onScoutPlayer(p.id) }) {
                            Text("Scout", color = FMColors.Cyan, fontSize = 12.sp)
                        }
                        OutlinedButton(onClick = { onToggleShortlist(p.id) }) {
                            Text(if (p.id in save.shortlistPlayerIds) "Hapus ★" else "Shortlist ★", color = FMColors.Gold, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val bid = if (isFree) 0.0 else (bidText.replace(",", ".").toDoubleOrNull() ?: p.marketValueM)
                        onBuyPlayer(p.id, bid)
                        selectedPlayer = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FMColors.PitchGreen)
                ) {
                    Text(if (isFree) "REKRUT GRATIS" else "AJUKAN TAWARAN", color = FMColors.BgDark, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedPlayer = null }) { Text("Batal", color = FMColors.TextSecondary) }
            }
        )
    }
}
