package com.fm27.manager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fm27.manager.engine.GameViewModel
import com.fm27.manager.ui.screens.*
import com.fm27.manager.ui.theme.FM27Theme
import com.fm27.manager.ui.theme.FMColors

enum class NavTab(val label: String, val icon: ImageVector) {
    HOME("PESAN", Icons.Default.Email),
    SQUAD("SQUAD", Icons.Default.Groups),
    TACTICS("TAKTIK", Icons.Default.Dashboard),
    TRANSFERS("TRANSFER", Icons.Default.SwapHoriz),
    LEAGUES("KLASEMEN", Icons.Default.Leaderboard),
    HISTORY("SEJARAH", Icons.Default.EmojiEvents),
    CLUB("KLUB", Icons.Default.AccountBalance)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Immersive fullscreen landscape gaming experience
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())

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
            val save = career
            if (save != null && liveMatch == null) {
                LandscapeBottomBar(
                    currentTab = currentTab,
                    inboxCount = save.news.size,
                    seasonEnded = save.seasonEnded,
                    onSelectTab = { currentTab = it },
                    onAdvance = {
                        if (save.seasonEnded) vm.startNextSeason() else vm.startNextMatch()
                    }
                )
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
                            onStartNextSeason = { vm.startNextSeason() },
                            onOpenSquad = { currentTab = NavTab.SQUAD },
                            onOpenTactics = { currentTab = NavTab.TACTICS },
                            onOpenTransfers = { currentTab = NavTab.TRANSFERS },
                            onOpenLeagues = { currentTab = NavTab.LEAGUES },
                            onOpenClub = { currentTab = NavTab.CLUB }
                        )
                        NavTab.SQUAD -> SquadTacticsScreen(
                            save = save,
                            initialTab = 0,
                            onUpdateTactics = { f, m, pr, ps -> vm.updateTactics(f, m, pr, ps) },
                            onSwapStarter = { outId, inId -> vm.swapStartingPlayer(outId, inId) },
                            onRenewContract = { vm.renewContract(it) },
                            onSellPlayer = { vm.sellPlayer(it) }
                        )
                        NavTab.TACTICS -> SquadTacticsScreen(
                            save = save,
                            initialTab = 1,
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

@Composable
private fun LandscapeBottomBar(
    currentTab: NavTab,
    inboxCount: Int,
    seasonEnded: Boolean,
    onSelectTab: (NavTab) -> Unit,
    onAdvance: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(Color(0xFF0C1A24))
            .border(0.75.dp, FMColors.Border),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            NavTab.entries.forEach { tab ->
                val selected = currentTab == tab
                val label = if (tab == NavTab.HOME && inboxCount > 0) "${tab.label} ($inboxCount)" else tab.label
                Row(
                    modifier = Modifier
                        .height(32.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) Color(0xFF1A3648) else Color.Transparent)
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            color = if (selected) FMColors.PitchGreen.copy(alpha = 0.6f) else Color.Transparent,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (selected) FMColors.PitchGreen else FMColors.TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = label,
                        color = if (selected) Color.White else FMColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }

        // Right-side neon-green LANJUT / ADVANCE button matching reference photo 1
        Row(
            modifier = Modifier
                .width(196.dp)
                .fillMaxHeight()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF1EE89A), Color(0xFF12B87A))
                    )
                )
                .clickable { onAdvance() }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = if (seasonEnded) "MUSIM BARU" else "LANJUT",
                    color = Color(0xFF052014),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 14.sp
                )
                Text(
                    text = if (seasonEnded) "START NEXT SEASON" else "PLAY NEXT MATCH",
                    color = Color(0xCC06301D),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 9.sp
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Advance",
                tint = Color(0xFF052014),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
