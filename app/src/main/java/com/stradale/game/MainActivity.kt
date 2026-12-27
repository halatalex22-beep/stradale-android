package com.stradale.game

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.GameState
import com.stradale.game.ui.AppTab
import com.stradale.game.ui.FeedbackBanner
import com.stradale.game.ui.StradaleViewModel
import com.stradale.game.ui.components.CarPurchasedDialog
import com.stradale.game.ui.components.GreenVerifiedBadge
import com.stradale.game.ui.components.PlayerAvatar
import com.stradale.game.ui.screens.ChatHubDialog
import com.stradale.game.ui.screens.ConfigScreen
import com.stradale.game.ui.screens.LojaScreen
import com.stradale.game.ui.screens.MercadoScreen
import com.stradale.game.ui.screens.RankingScreen
import com.stradale.game.ui.screens.StartScreen
import com.stradale.game.ui.screens.VendasScreen
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.ui.theme.StradaleTheme
import com.stradale.game.util.CurrencyFormatter
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.WHITE, AndroidColor.WHITE)
        )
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

    if (!uiState.gameState.hasSeenOnboarding) {
        Box(modifier = Modifier.fillMaxSize()) {
            StartScreen(
                gameState = uiState.gameState,
                isSigningInWithGoogle = uiState.isSigningInWithGoogle,
                onSelectGender = viewModel::selectPlayerGender,
                onPickPhoto = viewModel::saveCustomPhoto,
                onClearPhoto = viewModel::clearCustomPhoto,
                onGoogleSignIn = viewModel::signInWithGoogleFirebase,
                onCompleteStart = viewModel::completeStartSetup
            )
            AnimatedVisibility(
                visible = uiState.feedbackBanner != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                uiState.feedbackBanner?.let { banner ->
                    FeedbackToast(
                        banner = banner,
                        onDismiss = viewModel::dismissFeedback
                    )
                }
            }
        }
        return
    }

    val unreadChats = uiState.gameState.activeChats.count { it.hasUnread && !it.isClosed }
    val openChats = uiState.gameState.activeChats.count { !it.isClosed }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = StradaleColors.Background,
            topBar = {
                StradaleTopHud(
                    gameState = uiState.gameState,
                    unreadChatCount = unreadChats,
                    openChatCount = openChats,
                    onProfileClick = viewModel::replayOnboarding,
                    onChatClick = { viewModel.openChatHub(null) },
                    onRankClick = {
                        viewModel.openTrophyRoad(false)
                        viewModel.selectTab(AppTab.RANKING)
                    }
                )
            },
            bottomBar = {
                StradaleBottomNavBar(
                    selectedTab = uiState.selectedTab,
                    onSelectTab = {
                        if (it != AppTab.RANKING) viewModel.openTrophyRoad(false)
                        viewModel.selectTab(it)
                    }
                )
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
                        saleResultOverlay = uiState.saleResultOverlay,
                        canUndo = uiState.dismissedHistory.isNotEmpty(),
                        onAcceptCustomer = viewModel::acceptCurrentCustomer,
                        onRejectCustomer = viewModel::rejectCurrentCustomer,
                        onUndoCustomer = viewModel::undoLastDismissedCustomer,
                        onOpenTrophyRoad = {
                            viewModel.openTrophyRoad(true)
                            viewModel.selectTab(AppTab.RANKING)
                        },
                        onOpenChatById = { viewModel.openChatHub(it) },
                        onCloseNegotiation = viewModel::closeNegotiation,
                        onDismissSaleResult = viewModel::dismissSaleResult,
                        onJumpToMarket = viewModel::jumpToMarketForModel,
                        onSaveOrderToChat = viewModel::saveCustomerOrderToChat,
                        onCollectHoldingCash = viewModel::collectHoldingCash,
                        onFinancingApproved = viewModel::recordFinancingApproved,
                        onSubmitProposal = viewModel::submitProposal
                    )

                    AppTab.MERCADO -> MercadoScreen(
                        gameState = uiState.gameState,
                        searchQuery = uiState.marketSearchQuery,
                        onSearchQueryChange = viewModel::updateMarketSearchQuery,
                        onBuyCar = viewModel::buyCar,
                        onBuyFlashDeal = viewModel::buyFlashDeal,
                        onWinAuction = viewModel::winAuctionCar,
                        onRestoreCar = viewModel::restoreCar,
                        onQuickSellCar = viewModel::quickSellCar,
                        onToggleCollection = viewModel::toggleCollection
                    )

                    AppTab.LOJA -> LojaScreen(
                        gameState = uiState.gameState,
                        onHireEmployee = viewModel::hireEmployee,
                        onBuyBoost = viewModel::buyBoost,
                        onCompleteRealMoneyPurchase = viewModel::completeRealMoneyPurchase,
                        onActivateCarPass = viewModel::activateCarPass,
                        onClaimCarPassReward = viewModel::claimCarPassReward,
                        onClaimDailyMission = viewModel::claimDailyMission,
                        onCollectHoldingCash = viewModel::collectHoldingCash,
                        onBuyOrUpgradeBusiness = viewModel::buyOrUpgradeBusiness,
                        onTuneCar = viewModel::tuneCar,
                        onCompleteShowrace = viewModel::recordShowraceResult,
                        onUpdateStoreName = viewModel::updateStoreName,
                        onResetProgress = viewModel::resetProgress
                    )

                    AppTab.RANKING -> RankingScreen(
                        gameState = uiState.gameState,
                        initialSubTab = if (uiState.showTrophyRoadSheet) 1 else 0,
                        onClaimTrophyStage = viewModel::claimTrophyStage
                    )

                    AppTab.CONFIG -> ConfigScreen(
                        gameState = uiState.gameState,
                        isCheckingUpdate = uiState.isCheckingUpdate,
                        updateResult = uiState.updateResult,
                        isDownloadingUpdate = uiState.isDownloadingUpdate,
                        downloadProgress = uiState.downloadProgress,
                        hasDownloadedApk = uiState.downloadedApkPath != null,
                        onUpdateStoreName = viewModel::updateStoreName,
                        onToggleHaptics = viewModel::toggleHaptics,
                        onToggleSound = viewModel::toggleSound,
                        onReplayOnboarding = viewModel::replayOnboarding,
                        onRedeemCode = viewModel::redeemCode,
                        onCheckUpdate = viewModel::checkForAppUpdate,
                        onDownloadAndInstallUpdate = viewModel::downloadAndInstallUpdate,
                        onInstallDownloadedApk = viewModel::installDownloadedApk,
                        onGenerateBackupKey = viewModel::generateBackupKey,
                        onRestoreBackupKey = viewModel::restoreFromBackupKey,
                        onResetProgress = viewModel::resetProgress
                    )
                }

                AnimatedVisibility(
                    visible = uiState.feedbackBanner != null,
                    enter = slideInVertically { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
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

        if (uiState.purchaseResultOverlay != null) {
            CarPurchasedDialog(
                purchase = uiState.purchaseResultOverlay!!,
                onDismiss = viewModel::dismissPurchaseResult,
                onGoToVendas = viewModel::dismissPurchaseAndGoToVendas
            )
        }

        if (uiState.showChatHub) {
            ChatHubDialog(
                gameState = uiState.gameState,
                selectedChatId = uiState.selectedChatId,
                typingChatId = uiState.typingChatId,
                onSelectChat = viewModel::selectChat,
                onCloseHub = viewModel::closeChatHub,
                onSendCounterOffer = viewModel::sendChatCounterOffer,
                onAcceptCustomerCounter = viewModel::acceptCustomerChatCounter,
                onNotifyOrderCarArrived = viewModel::notifyOrderCarArrived,
                onCheckOrderInterest = viewModel::checkOrderLeadInterest,
                onJumpToMarket = viewModel::jumpToMarketFromChat,
                onDeleteChat = viewModel::deleteChat
            )
        }

        val pendingUpdate = uiState.updateResult as? com.stradale.game.util.UpdateCheckResult.UpdateAvailable
        if (uiState.showAutoUpdateDialog && pendingUpdate != null && uiState.gameState.hasSeenOnboarding) {
            AutoUpdateModalDialog(
                update = pendingUpdate,
                isDownloading = uiState.isDownloadingUpdate,
                downloadProgress = uiState.downloadProgress,
                hasDownloadedApk = uiState.downloadedApkPath != null,
                onStartUpdate = { viewModel.downloadAndInstallUpdate(pendingUpdate.downloadUrl) },
                onInstallNow = viewModel::installDownloadedApk,
                onDismiss = viewModel::dismissAutoUpdateDialog
            )
        }
    }
}

@Composable
private fun StradaleTopHud(
    gameState: GameState,
    unreadChatCount: Int,
    openChatCount: Int,
    onProfileClick: () -> Unit,
    onChatClick: () -> Unit,
    onRankClick: () -> Unit
) {
    val patrimonio = StradaleEngine.calculatePatrimonio(gameState)
    val level = StradaleEngine.calculatePlayerLevel(gameState.totalSales)
    val rank = StradaleEngine.playerRank(gameState)
    val isVerified = !gameState.googleEmail.isNullOrBlank()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF03261E), StradaleColors.RacingGreen)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Player Photo + Brand/Store Name + Chat icon + Ranking pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onProfileClick)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlayerAvatar(
                        gender = gameState.playerGender,
                        customPhotoPath = gameState.customPhotoPath,
                        isVerified = isVerified,
                        size = 38.dp,
                        borderColor = StradaleColors.LimeNeon
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "STRADALE",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                letterSpacing = 1.4.sp,
                                color = Color.White
                            )
                            if (isVerified) {
                                Spacer(modifier = Modifier.width(5.dp))
                                GreenVerifiedBadge(size = 15.dp)
                            }
                        }
                        Text(
                            text = gameState.playerStoreName,
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Sleek 36dp Chat Pill with clean inline counter (never clipped or squished)
                    val chatCount = if (unreadChatCount > 0) unreadChatCount else openChatCount
                    val hasUnread = unreadChatCount > 0
                    Surface(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onChatClick),
                        shape = RoundedCornerShape(12.dp),
                        color = if (hasUnread) StradaleColors.LimeNeon.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.10f),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (hasUnread) StradaleColors.LimeNeon else Color.White.copy(alpha = 0.22f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = if (chatCount > 0) 9.dp else 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forum,
                                contentDescription = "Chat de Negociação",
                                tint = if (hasUnread) StradaleColors.LimeNeon else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            if (chatCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = if (hasUnread) StradaleColors.LimeNeon else StradaleColors.MintAccent
                                ) {
                                    Text(
                                        text = "$chatCount",
                                        modifier = Modifier.padding(horizontal = 5.5.dp, vertical = 1.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = StradaleColors.DeepEmerald,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Matching 36dp Level + Ranking Pill with highlighted #rank badge
                    Surface(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onRankClick),
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, StradaleColors.LimeNeon.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 9.dp, end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_stradale_trophy),
                                contentDescription = "Ranking",
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Nv $level",
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = if (rank == 1) Color(0xFFFACC15) else StradaleColors.LimeNeon
                            ) {
                                Text(
                                    text = "#$rank",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = StradaleColors.DeepEmerald,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Unified compact horizontal HUD bar with subtle vertical dividers
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UnifiedHudItem(
                        modifier = Modifier.weight(1f),
                        iconRes = R.drawable.ic_stradale_cash,
                        label = "CAIXA",
                        value = CurrencyFormatter.formatCompactBrl(gameState.cash),
                        valueColor = StradaleColors.MintAccent
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(26.dp)
                            .background(Color.White.copy(alpha = 0.14f))
                    )
                    UnifiedHudItem(
                        modifier = Modifier.weight(1.08f),
                        iconRes = R.drawable.ic_stradale_patrimonio,
                        label = "PATRIMÔNIO",
                        value = CurrencyFormatter.formatCompactBrl(patrimonio),
                        valueColor = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(26.dp)
                            .background(Color.White.copy(alpha = 0.14f))
                    )
                    UnifiedHudItem(
                        modifier = Modifier.weight(0.86f),
                        iconRes = R.drawable.ic_stradale_piston,
                        label = "PISTÕES",
                        value = CurrencyFormatter.formatNumber(gameState.pistons),
                        valueColor = StradaleColors.LimeNeon
                    )
                }
            }
        }
    }
}

@Composable
private fun StradaleEmblem(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(22.dp)) {
            val r = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = StradaleColors.LimeNeon,
                radius = r - 2f,
                center = center,
                style = Stroke(width = 3.2f)
            )
            drawLine(
                color = StradaleColors.MintAccent,
                start = Offset(center.x - r + 4f, center.y),
                end = Offset(center.x + r - 4f, center.y),
                strokeWidth = 2.8f
            )
            drawLine(
                color = StradaleColors.MintAccent,
                start = center,
                end = Offset(center.x, center.y + r - 3f),
                strokeWidth = 2.8f
            )
            drawCircle(color = Color.White, radius = 3.2f, center = center)
        }
    }
}

@Composable
private fun UnifiedHudItem(
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int,
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = modifier.padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(
                text = label,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                color = Color.White.copy(alpha = 0.65f),
                maxLines = 1
            )
            Text(
                text = value,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.5.sp,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StradaleBottomNavBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    val tabs = listOf(
        AppTab.VENDAS to Icons.Rounded.LocalOffer,
        AppTab.MERCADO to Icons.Rounded.DirectionsCar,
        AppTab.LOJA to Icons.Rounded.Storefront,
        AppTab.RANKING to Icons.Rounded.EmojiEvents,
        AppTab.CONFIG to Icons.Rounded.Settings
    )

    val topCurve = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    Surface(
        shape = topCurve,
        color = Color.White,
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, StradaleColors.Divider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { (tab, icon) ->
                val selected = selectedTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) StradaleColors.DeepEmerald else Color.Transparent)
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = if (selected) StradaleColors.LimeNeon else StradaleColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (selected) Color.White else StradaleColors.TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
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
            .clip(RoundedCornerShape(99.dp))
            .clickable(onClick = onDismiss),
        shape = RoundedCornerShape(99.dp),
        color = if (banner.isPositive) Color(0xFF042F25) else Color(0xFF991B1B),
        border = BorderStroke(
            1.dp,
            if (banner.isPositive) StradaleColors.LimeNeon.copy(alpha = 0.6f) else Color(0xFFFCA5A5).copy(alpha = 0.6f)
        ),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (banner.isPositive) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = if (banner.isPositive) StradaleColors.LimeNeon else Color(0xFFFCA5A5),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = banner.message,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AutoUpdateModalDialog(
    update: com.stradale.game.util.UpdateCheckResult.UpdateAvailable,
    isDownloading: Boolean,
    downloadProgress: Float,
    hasDownloadedApk: Boolean,
    onStartUpdate: () -> Unit,
    onInstallNow: () -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.ui.window.Dialog(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        androidx.compose.material3.Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(24.dp),
            colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color.White),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Column {
                // Dark Emerald Update Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF03261E), StradaleColors.RacingGreen)))
                        .padding(18.dp)
                ) {
                    Column {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = StradaleColors.LimeNeon
                        ) {
                            Text(
                                text = "NOVA ATUALIZAÇÃO DISPONÍVEL",
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                color = StradaleColors.DeepEmerald
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Stradale v${update.latestVersion}",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "Versão atual: v${BuildConfig.VERSION_NAME} → v${update.latestVersion}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StradaleColors.MintAccent
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Uma nova versão do Stradale já está pronta com melhorias e novidades! Seus carros, caixa, empresas e progresso ficam 100% salvos.",
                        fontSize = 13.sp,
                        color = StradaleColors.TextSecondary,
                        lineHeight = 18.sp
                    )

                    if (isDownloading) {
                        val pct = (downloadProgress * 100).toInt()
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Baixando atualização dentro do app... $pct%",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = StradaleColors.RacingGreen
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(Color(0xFFD1FAE5))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(downloadProgress.coerceAtLeast(0.04f))
                                        .height(9.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(StradaleColors.RacingGreen)
                                )
                            }
                        }
                    } else if (hasDownloadedApk) {
                        androidx.compose.material3.Button(
                            onClick = onInstallNow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = StradaleColors.DeepEmerald,
                                contentColor = StradaleColors.LimeNeon
                            )
                        ) {
                            Text("Instalar v${update.latestVersion} Agora", fontWeight = FontWeight.Black, fontSize = 14.sp)
                        }
                    } else {
                        androidx.compose.material3.Button(
                            onClick = onStartUpdate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = StradaleColors.RacingGreen,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Atualizar para v${update.latestVersion}", fontWeight = FontWeight.Black, fontSize = 14.sp)
                        }
                        androidx.compose.material3.TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Mais tarde", color = StradaleColors.TextSecondary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
