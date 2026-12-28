package com.fm27.manager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fm27.manager.engine.GameViewModel
import com.fm27.manager.ui.screens.*
import com.fm27.manager.ui.theme.FM27Theme
import com.fm27.manager.ui.theme.FMColors

enum class NavTab(val label: String, val icon: ImageVector) {
    HOME("Beranda", Icons.Default.Home),
    SQUAD("Skuad", Icons.Default.Groups),
    LEAGUES("Liga", Icons.Default.Leaderboard),
    TRANSFERS("Transfer", Icons.Default.SwapHoriz),
    HISTORY("Sejarah", Icons.Default.EmojiEvents),
    CLUB("Klub", Icons.Default.AccountBalance)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FM27Theme {
                val vm: GameViewModel = viewModel()
                FM27App(vm)
            }
        }
    }
}

@Composable
private fun FM27App(vm: GameViewModel) {
    val career by vm.career.collectAsState()
    val liveMatch by vm.liveMatch.collectAsState()
    val matchSpeed by vm.matchSpeed.collectAsState()
    val message by vm.message.collectAsState()
    val isBusy by vm.isBusy.collectAsState()

    var currentTab by remember { mutableStateOf(NavTab.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message!!, duration = SnackbarDuration.Short)
            vm.clearMessage()
        }
    }

    Scaffold(
        containerColor = FMColors.BgDark,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (career != null && liveMatch == null) {
                NavigationBar(containerColor = FMColors.CardBg) {
                    NavTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = FMColors.BgDark,
                                selectedTextColor = FMColors.PitchGreen,
                                indicatorColor = FMColors.PitchGreen,
                                unselectedIconColor = FMColors.TextSecondary,
                                unselectedTextColor = FMColors.TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FMColors.BgDark)
                .padding(padding)
        ) {
            val save = career
            val match = liveMatch
            when {
                save == null -> {
                    NewCareerScreen(
                        isBusy = isBusy,
                        onStartCareer = { name, nat, clubId -> vm.createNewCareer(name, nat, clubId) }
                    )
                }
                match != null -> {
                    MatchScreen(
                        save = save,
                        match = match,
                        speed = matchSpeed,
                        onSetSpeed = { vm.setMatchSpeed(it) },
                        onSetMentality = { vm.setLiveMentality(it) },
                        onShout = { vm.triggerShout(it) },
                        onSubstitute = { outId, inId -> vm.makeSubstitution(outId, inId) },
                        onSkipToEnd = { vm.skipToFullTime() },
                        onFinishMatch = { vm.finishLiveMatch() }
                    )
                }
                else -> {
                    when (currentTab) {
                        NavTab.HOME -> HomeScreen(
                            save = save,
                            onPlayNextMatch = { vm.startNextMatch() },
                            onSimulateWeek = { vm.advanceWeek() },
                            onStartNextSeason = { vm.startNextSeason() }
                        )
                        NavTab.SQUAD -> SquadTacticsScreen(
                            save = save,
                            onUpdateTactics = { f, m, pr, ps -> vm.updateTactics(f, m, pr, ps) },
                            onSwapStarter = { outId, inId -> vm.swapStartingPlayer(outId, inId) },
                            onRenewContract = { vm.renewContract(it) },
                            onSellPlayer = { vm.sellPlayer(it) }
                        )
                        NavTab.LEAGUES -> LeaguesScreen(save = save)
                        NavTab.TRANSFERS -> TransfersScreen(
                            save = save,
                            onBuyPlayer = { id, bid -> vm.buyPlayer(id, bid) },
                            onScoutPlayer = { vm.scoutPlayer(it) },
                            onToggleShortlist = { vm.toggleShortlist(it) }
                        )
                        NavTab.HISTORY -> HistoryScreen(save = save)
                        NavTab.CLUB -> ClubScreen(
                            save = save,
                            onSetTrainingFocus = { vm.setTrainingFocus(it) },
                            onManualSave = { vm.manualSave() },
                            onResetCareer = { vm.resetCareer() }
                        )
                    }
                }
            }
        }
    }
}
