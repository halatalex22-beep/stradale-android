package com.stradale.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.GameState
import com.stradale.game.ui.AppTab
import com.stradale.game.ui.FeedbackBanner
import com.stradale.game.ui.StradaleViewModel
import com.stradale.game.ui.screens.LojaScreen
import com.stradale.game.ui.screens.MercadoScreen
import com.stradale.game.ui.screens.OnboardingDialog
import com.stradale.game.ui.screens.RankingScreen
import com.stradale.game.ui.screens.VendasScreen
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.ui.theme.StradaleTheme
import com.stradale.game.util.CurrencyFormatter
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StradaleTheme {
                StradaleApp()
            }
        }
    }
}

@Composable
fun StradaleApp(viewModel: StradaleViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.feedbackBanner) {
        if (uiState.feedbackBanner != null) {
            delay(3200L)
            viewModel.dismissFeedback()
        }
    }

    if (uiState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(StradaleColors.Background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = StradaleColors.RacingGreen)
        }
        return
    }

    Scaffold(
        containerColor = StradaleColors.Background,
        topBar = {
            StradaleTopHud(gameState = uiState.gameState)
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 6.dp
            ) {
                val tabs = listOf(
                    AppTab.VENDAS to Icons.Default.LocalOffer,
                    AppTab.MERCADO to Icons.Default.DirectionsCar,
                    AppTab.LOJA to Icons.Default.Storefront,
                    AppTab.RANKING to Icons.Default.EmojiEvents
                )
                tabs.forEach { (tab, icon) ->
                    NavigationBarItem(
                        selected = uiState.selectedTab == tab,
                        onClick = { viewModel.selectTab(tab) },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label, fontWeight = FontWeight.SemiBold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = StradaleColors.RacingGreen,
                            selectedTextColor = StradaleColors.RacingGreen,
                            indicatorColor = StradaleColors.MintAccent.copy(alpha = 0.25f),
                            unselectedIconColor = StradaleColors.TextSecondary,
                            unselectedTextColor = StradaleColors.TextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.selectedTab) {
                AppTab.VENDAS -> VendasScreen(
                    gameState = uiState.gameState,
                    currentCustomer = uiState.currentCustomer,
                    negotiatingCustomer = uiState.negotiatingCustomer,
                    canUndo = uiState.dismissedHistory.isNotEmpty(),
                    onAcceptCustomer = viewModel::acceptCurrentCustomer,
                    onRejectCustomer = viewModel::rejectCurrentCustomer,
                    onUndoCustomer = viewModel::undoLastDismissedCustomer,
                    onOpenTrophyRoad = {
                        viewModel.openTrophyRoad(true)
                        viewModel.selectTab(AppTab.RANKING)
                    },
                    onCloseNegotiation = viewModel::closeNegotiation,
                    onJumpToMarket = viewModel::jumpToMarketForModel,
                    onSubmitProposal = viewModel::submitProposal
                )

                AppTab.MERCADO -> MercadoScreen(
                    gameState = uiState.gameState,
                    searchQuery = uiState.marketSearchQuery,
                    onSearchQueryChange = viewModel::updateMarketSearchQuery,
                    onBuyCar = viewModel::buyCar,
                    onQuickSellCar = viewModel::quickSellCar,
                    onToggleCollection = viewModel::toggleCollection
                )

                AppTab.LOJA -> LojaScreen(
                    gameState = uiState.gameState,
                    onHireEmployee = viewModel::hireEmployee,
                    onBuyBoost = viewModel::buyBoost,
                    onUpdateStoreName = viewModel::updateStoreName,
                    onResetProgress = viewModel::resetProgress
                )

                AppTab.RANKING -> RankingScreen(
                    gameState = uiState.gameState,
                    initialSubTab = if (uiState.showTrophyRoadSheet) 1 else 0,
                    onClaimTrophyStage = viewModel::claimTrophyStage
                )
            }

            // Floating feedback toast banner
            AnimatedVisibility(
                visible = uiState.feedbackBanner != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                uiState.feedbackBanner?.let { banner ->
                    FeedbackToast(
                        banner = banner,
                        onDismiss = viewModel::dismissFeedback
                    )
                }
            }
        }
    }

    if (!uiState.gameState.hasSeenOnboarding) {
        OnboardingDialog(onStart = viewModel::dismissOnboarding)
    }
}

@Composable
private fun StradaleTopHud(gameState: GameState) {
    val patrimonio = StradaleEngine.calculatePatrimonio(gameState)
    val rank = StradaleEngine.playerRank(gameState)

    Surface(
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(StradaleColors.RacingGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("S", color = StradaleColors.LimeNeon, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "STRADALE",
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        letterSpacing = 1.sp,
                        color = StradaleColors.TextPrimary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = StradaleColors.DeepEmerald
                ) {
                    Text(
                        text = "Nv ${StradaleEngine.calculatePlayerLevel(gameState.totalSales)} · #$rank",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = StradaleColors.LimeNeon,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HudStatPill(
                    modifier = Modifier.weight(1f),
                    label = "CAIXA",
                    value = CurrencyFormatter.formatCompactBrl(gameState.cash),
                    valueColor = StradaleColors.AcceptGreen,
                    emoji = "💵"
                )
                HudStatPill(
                    modifier = Modifier.weight(1f),
                    label = "PATRIMÔNIO",
                    value = CurrencyFormatter.formatCompactBrl(patrimonio),
                    valueColor = StradaleColors.TextPrimary,
                    emoji = "📈"
                )
                HudStatPill(
                    modifier = Modifier.weight(0.85f),
                    label = "PISTÕES",
                    value = CurrencyFormatter.formatNumber(gameState.pistons),
                    valueColor = Color(0xFFB45309),
                    emoji = "⚙️"
                )
            }
        }
    }
}

@Composable
private fun HudStatPill(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    valueColor: Color,
    emoji: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF6F8F7),
        border = androidx.compose.foundation.BorderStroke(1.dp, StradaleColors.Divider)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
            Text(
                text = "$emoji $label",
                style = MaterialTheme.typography.labelSmall,
                color = StradaleColors.TextSecondary,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = value,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = valueColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FeedbackToast(
    banner: FeedbackBanner,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onDismiss),
        shape = RoundedCornerShape(14.dp),
        color = if (banner.isPositive) StradaleColors.DeepEmerald else StradaleColors.RejectRed,
        shadowElevation = 6.dp
    ) {
        Text(
            text = banner.message,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
    }
}
