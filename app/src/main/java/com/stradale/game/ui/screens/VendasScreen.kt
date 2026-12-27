package com.stradale.game.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stradale.game.R
import com.stradale.game.data.CarCatalog
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.BodyType
import com.stradale.game.model.CustomerOffer
import com.stradale.game.model.GameState
import com.stradale.game.model.OwnedCar
import com.stradale.game.ui.SaleResultOverlay
import com.stradale.game.ui.components.CarIllustration
import com.stradale.game.ui.components.CustomerAvatar
import com.stradale.game.ui.components.GreenVerifiedBadge
import com.stradale.game.ui.components.SaleResultDialog
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.util.CurrencyFormatter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@Composable
fun VendasScreen(
    gameState: GameState,
    currentCustomer: CustomerOffer?,
    negotiatingCustomer: CustomerOffer?,
    saleResultOverlay: SaleResultOverlay?,
    canUndo: Boolean,
    onAcceptCustomer: () -> Unit,
    onRejectCustomer: () -> Unit,
    onUndoCustomer: () -> Unit,
    onOpenTrophyRoad: () -> Unit,
    onOpenChatById: (String) -> Unit,
    onCloseNegotiation: () -> Unit,
    onDismissSaleResult: () -> Unit,
    onJumpToMarket: (String) -> Unit,
    onSaveOrderToChat: (CustomerOffer) -> Unit,
    onCollectHoldingCash: () -> Unit,
    onFinancingApproved: () -> Unit,
    onSubmitProposal: (CustomerOffer, OwnedCar, Long, Boolean, Boolean, Int, Boolean, Boolean) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val marketEvent = remember(gameState.totalSales, System.currentTimeMillis() / (5 * 60_000L)) {
        StradaleEngine.activeMarketEvent()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(StradaleColors.Background, Color(0xFFE9EEEC))
                )
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Challenge50Banner(
            totalSales = gameState.totalSales,
            onClick = onOpenTrophyRoad
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Live Market Event Ticker + Holding Revenue Collector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                color = Color(marketEvent.accentHex).copy(alpha = 0.11f),
                border = BorderStroke(1.dp, Color(marketEvent.accentHex).copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(marketEvent.accentHex)
                    ) {
                        Text(
                            text = marketEvent.badge,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = marketEvent.title,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = StradaleColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (gameState.pendingHoldingCash > 0L) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onCollectHoldingCash),
                    shape = RoundedCornerShape(12.dp),
                    color = StradaleColors.DeepEmerald,
                    border = BorderStroke(1.5.dp, StradaleColors.LimeNeon),
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = "Coletar +${CurrencyFormatter.formatCompactBrl(gameState.pendingHoldingCash)}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        color = StradaleColors.LimeNeon,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (currentCustomer != null) {
                key(currentCustomer.id) {
                    SwipeableCustomerCard(
                        customer = currentCustomer,
                        gameState = gameState,
                        canUndo = canUndo,
                        onAccept = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onAcceptCustomer()
                        },
                        onReject = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRejectCustomer()
                        },
                        onUndo = onUndoCustomer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onRejectCustomer()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, StradaleColors.RejectRed.copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = StradaleColors.RejectRed
                )
            ) {
                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(19.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Dispensar", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onAcceptCustomer()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StradaleColors.RacingGreen,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(19.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Negociar", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "← DISPENSAR  ·  ARRASTE O CARD  ·  ACEITAR →",
            style = MaterialTheme.typography.labelSmall,
            color = StradaleColors.TextSecondary.copy(alpha = 0.85f)
        )
        Spacer(modifier = Modifier.height(2.dp))
    }

    if (negotiatingCustomer != null) {
        NegotiationDialog(
            customer = negotiatingCustomer,
            gameState = gameState,
            onDismiss = onCloseNegotiation,
            onJumpToMarket = onJumpToMarket,
            onSaveOrderToChat = onSaveOrderToChat,
            onFinancingApproved = onFinancingApproved,
            onSubmitProposal = onSubmitProposal
        )
    }

    if (saleResultOverlay != null) {
        SaleResultDialog(
            result = saleResultOverlay,
            onDismiss = onDismissSaleResult,
            onOpenChat = onOpenChatById
        )
    }
}

@Composable
private fun Challenge50Banner(
    totalSales: Int,
    onClick: () -> Unit
) {
    val capped = totalSales.coerceAtMost(StradaleEngine.CHALLENGE_50_TARGET)
    val progress = capped.toFloat() / StradaleEngine.CHALLENGE_50_TARGET.toFloat()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = StradaleColors.DeepEmerald,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = StradaleColors.LimeNeon,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = "Desafio de 50 vendas",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Color.White.copy(alpha = 0.10f)
                ) {
                    Text(
                        text = "$capped/50 ↗",
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = StradaleColors.MintAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(9.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceAtLeast(0.04f))
                        .height(7.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(StradaleColors.CyanProgress, StradaleColors.MintAccent)
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun SwipeableCustomerCard(
    customer: CustomerOffer,
    gameState: GameState,
    canUndo: Boolean,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onUndo: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val swipeThreshold = 210f

    val requestedModel = CarCatalog.findById(customer.requestedModelId)
    val matchingCount = gameState.ownedCars.count { !it.inCollection && it.modelId == customer.requestedModelId }

    val rotationDeg = (offsetX.value / 28f).coerceIn(-13f, 13f)
    val rejectAlpha = ((-offsetX.value) / swipeThreshold).coerceIn(0f, 1f)
    val acceptAlpha = (offsetX.value / swipeThreshold).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        // Subtle deck card behind for real card-stack feel
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .offset(y = 10.dp),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFDCE3E0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {}

        // Main interactive customer card
        Card(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(offsetX.value.roundToInt(), (abs(offsetX.value) * 0.05f).roundToInt()) }
                .rotate(rotationDeg)
                .pointerInput(customer.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                when {
                                    offsetX.value > swipeThreshold -> {
                                        offsetX.animateTo(950f, spring())
                                        onAccept()
                                        offsetX.snapTo(0f)
                                    }
                                    offsetX.value < -swipeThreshold -> {
                                        offsetX.animateTo(-950f, spring())
                                        onReject()
                                        offsetX.snapTo(0f)
                                    }
                                    else -> {
                                        offsetX.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 460f))
                                    }
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch { offsetX.animateTo(0f, spring()) }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo(offsetX.value + dragAmount)
                            }
                        }
                    )
                },
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(
                width = 2.dp,
                color = when {
                    acceptAlpha > 0.25f -> StradaleColors.AcceptGreen
                    rejectAlpha > 0.25f -> StradaleColors.RejectRed
                    else -> StradaleColors.EmeraldBorder
                }
            ),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F6F4)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // 1. Customer Header with 3D Portrait + Stradale Voltar Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            CustomerAvatar(
                                customerName = customer.name,
                                accentColorHex = customer.avatarColorHex,
                                size = 54.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                if (customer.isSpecialVip) {
                                    Surface(
                                        shape = RoundedCornerShape(99.dp),
                                        color = Color(0xFFFEF3C7)
                                    ) {
                                        Text(
                                            text = "CLIENTE VIP · +3 🏆",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFB45309)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "CLIENTE INTERESSADO",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StradaleColors.TextSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = customer.name,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = StradaleColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (customer.defaultRiskPercent == 0) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        GreenVerifiedBadge(size = 20.dp)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Stradale-styled compact horizontal Voltar pill
                        val undoReady = canUndo && gameState.undoCount > 0
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .clickable(onClick = onUndo),
                            shape = RoundedCornerShape(99.dp),
                            color = if (undoReady) StradaleColors.DeepEmerald else Color.White,
                            border = BorderStroke(
                                width = if (undoReady) 1.5.dp else 1.dp,
                                color = if (undoReady) StradaleColors.LimeNeon else StradaleColors.Divider
                            ),
                            shadowElevation = if (undoReady) 3.dp else 1.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_boost_undo),
                                    contentDescription = "Voltar",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Voltar",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (undoReady) Color.White else StradaleColors.TextPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (undoReady) StradaleColors.LimeNeon else Color(0xFFDBEAFE)
                                ) {
                                    Text(
                                        text = "${gameState.undoCount}",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (undoReady) StradaleColors.DeepEmerald else Color(0xFF1D4ED8),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    // 2. Hero Showroom Car Stage (fills middle space cleanly!)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 12.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE6ECE9)),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val paymentBg = when {
                                    customer.tradeInModelId != null -> Color(0xFFFEF3C7)
                                    customer.paymentMethod == "Financiamento" -> Color(0xFFDBEAFE)
                                    else -> Color(0xFFDCFCE7)
                                }
                                val paymentFg = when {
                                    customer.tradeInModelId != null -> Color(0xFFB45309)
                                    customer.paymentMethod == "Financiamento" -> Color(0xFF1D4ED8)
                                    else -> Color(0xFF047857)
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = paymentBg
                                ) {
                                    Text(
                                        text = if (customer.tradeInModelName != null) {
                                            "TROCA: ${customer.tradeInModelName.take(18)}"
                                        } else {
                                            customer.paymentMethod.uppercase()
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        color = paymentFg,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (requestedModel != null) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(requestedModel.rarity.badgeBgHex)
                                    ) {
                                        Text(
                                            text = requestedModel.rarity.label.uppercase(),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            color = Color(requestedModel.rarity.colorHex),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }

                            // Studio Car Hero Image
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CarIllustration(
                                    modelId = customer.requestedModelId,
                                    bodyType = requestedModel?.bodyType ?: BodyType.SEDA,
                                    contentDescription = customer.requestedModelName,
                                    modifier = Modifier
                                        .fillMaxWidth(0.92f)
                                        .fillMaxHeight()
                                )
                            }

                            // Model Name + Specs + Offer Pill
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = customer.requestedModelName,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = StradaleColors.TextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (requestedModel != null) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${requestedModel.year} · ${requestedModel.horsepower} cv · ${requestedModel.bodyType.label}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = StradaleColors.TextSecondary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFECFDF5),
                                    border = BorderStroke(1.dp, StradaleColors.MintAccent.copy(alpha = 0.6f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text(
                                            text = "OFERTA INICIAL",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = StradaleColors.RacingGreen
                                        )
                                        Text(
                                            text = CurrencyFormatter.formatCompactBrl(customer.baseOfferPrice),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Black,
                                            color = StradaleColors.RacingGreen
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Equal-Height Indicator Row (no truncation, aligned heights)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IndicatorTile(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            title = customer.marketMarginTitle,
                            subtitle = customer.marketMarginSubtitle,
                            tint = StradaleColors.RacingGreen
                        )
                        IndicatorTile(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            icon = Icons.Default.Shield,
                            title = customer.trustTitle,
                            subtitle = "${customer.defaultRiskPercent}% calote",
                            tint = if (customer.defaultRiskPercent == 0) StradaleColors.AcceptGreen else Color(0xFFD97706),
                            useGreenVerifiedBadge = customer.defaultRiskPercent == 0
                        )
                        IndicatorTile(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            icon = Icons.Default.CheckCircle,
                            title = if (matchingCount > 0) "$matchingCount em loja" else "Sem estoque",
                            subtitle = if (matchingCount > 0) "Pronto p/ venda" else "Ver Mercado",
                            tint = if (matchingCount > 0) StradaleColors.AcceptGreen else StradaleColors.RejectRed
                        )
                    }
                }

                // Dynamic REJEITAR stamp
                if (rejectAlpha > 0.05f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 86.dp, start = 22.dp)
                            .rotate(-12f)
                            .border(
                                width = 3.dp,
                                color = StradaleColors.RejectRed.copy(alpha = rejectAlpha),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .background(
                                color = Color.White.copy(alpha = rejectAlpha * 0.94f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "REJEITAR",
                            color = StradaleColors.RejectRed.copy(alpha = rejectAlpha),
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp,
                            letterSpacing = 1.5.sp
                        )
                    }
                }

                // Dynamic ACEITAR stamp
                if (acceptAlpha > 0.05f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 86.dp, end = 22.dp)
                            .rotate(12f)
                            .border(
                                width = 3.dp,
                                color = StradaleColors.AcceptGreen.copy(alpha = acceptAlpha),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .background(
                                color = Color.White.copy(alpha = acceptAlpha * 0.94f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "ACEITAR",
                            color = StradaleColors.AcceptGreen.copy(alpha = acceptAlpha),
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp,
                            letterSpacing = 1.5.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IndicatorTile(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    useGreenVerifiedBadge: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE6ECE9))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (useGreenVerifiedBadge) {
                    GreenVerifiedBadge(size = 15.dp)
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = StradaleColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 10.sp,
                lineHeight = 13.sp,
                color = StradaleColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NegotiationDialog(
    customer: CustomerOffer,
    gameState: GameState,
    onDismiss: () -> Unit,
    onJumpToMarket: (String) -> Unit,
    onSaveOrderToChat: (CustomerOffer) -> Unit,
    onFinancingApproved: () -> Unit,
    onSubmitProposal: (CustomerOffer, OwnedCar, Long, Boolean, Boolean, Int, Boolean, Boolean) -> Unit
) {
    val matchingCars = remember(gameState.ownedCars, customer.requestedModelId) {
        gameState.ownedCars.filter { !it.inCollection && it.modelId == customer.requestedModelId }
    }
    val selectedCar = matchingCars.firstOrNull()
    val model = CarCatalog.findById(customer.requestedModelId)
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    var markupPercent by remember(customer.id) { mutableFloatStateOf(12f) }
    var useIpva by remember(customer.id) { mutableStateOf(false) }
    var useSuperLucro by remember(customer.id) { mutableStateOf(false) }

    // Realistic Dealership Actions
    var isRunningTestDrive by remember(customer.id) { mutableStateOf(false) }
    var testDriveDone by remember(customer.id) { mutableStateOf(false) }
    var testDriveQuote by remember(customer.id) { mutableStateOf<String?>(null) }
    var laudoShown by remember(customer.id) { mutableStateOf(false) }
    var acceptTradeIn by remember(customer.id) { mutableStateOf(customer.tradeInModelId != null) }
    var showBankDesk by remember(customer.id) { mutableStateOf(false) }
    var bankApproval by remember(customer.id) { mutableStateOf<BankFinancingApproval?>(null) }

    val isTuned = (selectedCar?.appliedUpgrades?.size ?: 0) > 0
    val tuningStage = selectedCar?.let { StradaleEngine.tuningStageLabel(it) }
    val testDriveBonus = if (testDriveDone) (if (isTuned) 16 else 12) else 0
    val laudoBonus = if (laudoShown) 8 else 0
    val tradeInBonus = if (acceptTradeIn && customer.tradeInModelId != null) 18 else 0
    val bankBonus = bankApproval?.closingBonusPercent ?: 0
    val totalExtraBonus = testDriveBonus + laudoBonus + tradeInBonus + bankBonus

    val askingPrice = remember(customer.baseOfferPrice, markupPercent) {
        ((customer.baseOfferPrice * (1.0 + markupPercent / 100.0)) / 500.0).roundToLong() * 500L
    }
    val employeeBonus = StradaleEngine.employeeClosingBonus(gameState)
    val closingChance = (StradaleEngine.calculateClosingChance(
        offer = customer,
        askingPrice = askingPrice,
        useIpva = useIpva && gameState.ipvaCount > 0,
        employeeBonusPercent = employeeBonus
    ) + totalExtraBonus).coerceIn(8, 98)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CustomerAvatar(
                            customerName = customer.name,
                            accentColorHex = customer.avatarColorHex,
                            size = 42.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "MESA DE NEGOCIAÇÃO · ${customer.paymentMethod.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = StradaleColors.RacingGreen
                            )
                            Text(
                                text = customer.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = StradaleColors.TextPrimary
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss),
                        color = StradaleColors.CardSurface
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Close, contentDescription = "Fechar", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (selectedCar == null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFEF2F2),
                        border = BorderStroke(1.dp, StradaleColors.RejectRed.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Você não tem ${customer.requestedModelName} no estoque!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = StradaleColors.RejectRed
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Você pode comprar este carro agora no Mercado ou deixar ${customer.name.substringBefore(" ")} no Chat como encomenda para avisar depois (atenção: se demorar muito, ele pode fechar em outra loja!).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = StradaleColors.TextSecondary
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { onSaveOrderToChat(customer) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StradaleColors.DeepEmerald,
                                    contentColor = StradaleColors.LimeNeon
                                )
                            ) {
                                Text("Deixar no Chat (Encomenda)", fontWeight = FontWeight.Black, fontSize = 13.5.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onJumpToMarket(customer.requestedModelName) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = StradaleColors.RacingGreen)
                            ) {
                                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Buscar no Mercado agora", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    // Car in Stock Card (with Tuning Stage if upgraded!)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, StradaleColors.Divider)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "NO SEU ESTOQUE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StradaleColors.AcceptGreen
                                    )
                                    if (tuningStage != null) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = StradaleColors.DeepEmerald
                                        ) {
                                            Text(
                                                text = "$tuningStage · ${StradaleEngine.effectiveHorsepower(selectedCar, model)} cv",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = StradaleColors.LimeNeon
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = model?.name ?: customer.requestedModelName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = StradaleColors.TextPrimary
                                )
                                Text(
                                    text = "Custo: ${CurrencyFormatter.formatCompactBrl(selectedCar.purchasePrice)} · Oferta: ${CurrencyFormatter.formatCompactBrl(customer.baseOfferPrice)}",
                                    fontSize = 11.sp,
                                    color = StradaleColors.TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            CarIllustration(
                                modelId = customer.requestedModelId,
                                bodyType = model?.bodyType ?: BodyType.SEDA,
                                modifier = Modifier.size(width = 98.dp, height = 54.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Interactive Dealership Actions: Test-Drive & Laudo Cautelar
                    Text(
                        text = "ATENDIMENTO NA LOJA (AUMENTA CHANCE DE FECHAR)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                        color = StradaleColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !testDriveDone && !isRunningTestDrive) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    com.stradale.game.util.SoundFxManager.playEngineRev()
                                    isRunningTestDrive = true
                                    scope.launch {
                                        delay(850L)
                                        isRunningTestDrive = false
                                        testDriveDone = true
                                        testDriveQuote = if (isTuned) {
                                            "\"Esse carro $tuningStage anda demais! Ronco absurdo, quero levar!\""
                                        } else {
                                            "\"Dirigi e aprovei! Muito macio e bem cuidado, me convenceu.\""
                                        }
                                    }
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (testDriveDone) Color(0xFFDCFCE7) else Color(0xFFF4F7F6),
                            border = BorderStroke(
                                width = if (testDriveDone) 1.5.dp else 1.dp,
                                color = if (testDriveDone) StradaleColors.AcceptGreen else StradaleColors.Divider
                            )
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text(
                                    text = when {
                                        isRunningTestDrive -> "Testando..."
                                        testDriveDone -> "Test-Drive OK ✓"
                                        else -> "Fazer Test-Drive"
                                    },
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (testDriveDone) StradaleColors.DeepEmerald else StradaleColors.TextPrimary
                                )
                                Text(
                                    text = if (isTuned) "+16% (Tunado!)" else "+12% chance",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StradaleColors.AcceptGreen
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !laudoShown) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    laudoShown = true
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (laudoShown) Color(0xFFDBEAFE) else Color(0xFFF4F7F6),
                            border = BorderStroke(
                                width = if (laudoShown) 1.5.dp else 1.dp,
                                color = if (laudoShown) Color(0xFF2563EB) else StradaleColors.Divider
                            )
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text(
                                    text = if (laudoShown) "Laudo OK ✓" else "Laudo Cautelar",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (laudoShown) Color(0xFF1E3A8A) else StradaleColors.TextPrimary
                                )
                                Text(
                                    text = "+8% · -50% calote",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1D4ED8)
                                )
                            }
                        }
                    }

                    if (testDriveQuote != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFECFDF5),
                            border = BorderStroke(1.dp, StradaleColors.MintAccent)
                        ) {
                            Text(
                                text = "${customer.name.substringBefore(" ")}: $testDriveQuote",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StradaleColors.DeepEmerald
                            )
                        }
                    }

                    // Bank Financing Credit Analysis Desk when customer uses Financiamento
                    if (customer.paymentMethod == "Financiamento") {
                        Spacer(modifier = Modifier.height(10.dp))
                        val approved = bankApproval
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = approved == null) { showBankDesk = true },
                            shape = RoundedCornerShape(14.dp),
                            color = if (approved != null) Color(0xFFDCFCE7) else Color(0xFFEFF6FF),
                            border = BorderStroke(
                                width = 1.5.dp,
                                color = if (approved != null) StradaleColors.AcceptGreen else Color(0xFF2563EB)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_stradale_patrimonio),
                                    contentDescription = "Banco",
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (approved != null) {
                                            "CRÉDITO APROVADO · ${approved.bankName.uppercase()} ✓"
                                        } else {
                                            "FINANCIAMENTO · MESA DE CRÉDITO"
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (approved != null) StradaleColors.DeepEmerald else Color(0xFF1D4ED8)
                                    )
                                    if (approved != null) {
                                        Text(
                                            text = "Score ${approved.creditScore} · ${approved.installments}× de ${CurrencyFormatter.formatFullBrl(approved.monthlyPayment)}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = StradaleColors.TextPrimary
                                        )
                                        Text(
                                            text = "+${approved.closingBonusPercent}% fechamento · +${CurrencyFormatter.formatCompactBrl(approved.bankCommissionBrl)} retorno bancário",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF047857)
                                        )
                                    } else {
                                        Text(
                                            text = "Consultar Score e Aprovar no Banco",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = StradaleColors.TextPrimary
                                        )
                                        Text(
                                            text = "Simule entrada, parcelas e ganhe retorno bancário + bônus!",
                                            fontSize = 10.5.sp,
                                            color = StradaleColors.TextSecondary
                                        )
                                    }
                                }
                                if (approved == null) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(9.dp),
                                        color = Color(0xFF1D4ED8)
                                    ) {
                                        Text(
                                            text = "Analisar →",
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Trade-In Card when customer offers their used car in exchange
                    if (customer.tradeInModelId != null && customer.tradeInModelName != null) {
                        val tradeModel = CarCatalog.findById(customer.tradeInModelId)
                        val pixDifference = (askingPrice - customer.tradeInAllowance).coerceAtLeast(0L)
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = if (acceptTradeIn) Color(0xFFFFFBEB) else Color(0xFFF8FAFC),
                            border = BorderStroke(
                                width = if (acceptTradeIn) 1.5.dp else 1.dp,
                                color = if (acceptTradeIn) Color(0xFFD97706) else StradaleColors.Divider
                            )
                        ) {
                            Column(modifier = Modifier.padding(11.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CarIllustration(
                                        modelId = customer.tradeInModelId,
                                        bodyType = tradeModel?.bodyType ?: BodyType.HATCH,
                                        modifier = Modifier.size(width = 64.dp, height = 38.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "TROCA: ${customer.tradeInModelName}",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF92400E),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Entra por ${CurrencyFormatter.formatCompactBrl(customer.tradeInAllowance)} (FIPE ${CurrencyFormatter.formatCompactBrl(tradeModel?.basePrice ?: customer.tradeInAllowance)})",
                                            fontSize = 10.sp,
                                            color = StradaleColors.TextSecondary
                                        )
                                    }
                                    Switch(
                                        checked = acceptTradeIn,
                                        onCheckedChange = { acceptTradeIn = it },
                                        colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFFD97706))
                                    )
                                }
                                if (acceptTradeIn) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "+18% chance · Você recebe ${CurrencyFormatter.formatCompactBrl(pixDifference)} no PIX + o carro no estoque!",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFB45309)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val potentialProfit = StradaleEngine.calculatePotentialProfit(
                        car = selectedCar,
                        askingPrice = askingPrice,
                        useSuperLucro = useSuperLucro && gameState.superLucroCount > 0
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "Preço da proposta",
                            style = MaterialTheme.typography.titleMedium,
                            color = StradaleColors.TextPrimary
                        )
                        Text(
                            text = "${CurrencyFormatter.formatFullBrl(askingPrice)} (+${markupPercent.roundToInt()}%)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = StradaleColors.RacingGreen
                        )
                    }

                    Slider(
                        value = markupPercent,
                        onValueChange = { markupPercent = it },
                        valueRange = 0f..40f,
                        colors = SliderDefaults.colors(
                            thumbColor = StradaleColors.RacingGreen,
                            activeTrackColor = StradaleColors.RacingGreen,
                            inactiveTrackColor = StradaleColors.Divider
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = StradaleColors.CardSurface
                        ) {
                            Column(modifier = Modifier.padding(11.dp)) {
                                Text("Chance de fechar", fontSize = 11.sp, color = StradaleColors.TextSecondary)
                                Text(
                                    text = "$closingChance%",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = when {
                                        closingChance >= 70 -> StradaleColors.AcceptGreen
                                        closingChance >= 45 -> Color(0xFFD97706)
                                        else -> StradaleColors.RejectRed
                                    }
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = StradaleColors.DeepEmerald
                        ) {
                            Column(modifier = Modifier.padding(11.dp)) {
                                Text("Lucro potencial", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                Text(
                                    text = CurrencyFormatter.formatCompactBrl(potentialProfit),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (potentialProfit >= 0) StradaleColors.LimeNeon else Color(0xFFFCA5A5)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = StradaleColors.Divider)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = StradaleColors.RacingGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("IPVA Pago (+15% chance)", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            }
                            Text(
                                text = "Disponível: ${gameState.ipvaCount} usos",
                                fontSize = 11.5.sp,
                                color = StradaleColors.TextSecondary
                            )
                        }
                        Switch(
                            checked = useIpva,
                            enabled = gameState.ipvaCount > 0,
                            onCheckedChange = { useIpva = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = StradaleColors.RacingGreen)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFB45309),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Super Lucro (1,5× lucro)", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            }
                            Text(
                                text = "Disponível: ${gameState.superLucroCount} usos",
                                fontSize = 11.5.sp,
                                color = StradaleColors.TextSecondary
                            )
                        }
                        Switch(
                            checked = useSuperLucro,
                            enabled = gameState.superLucroCount > 0,
                            onCheckedChange = { useSuperLucro = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFFB45309))
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            onSubmitProposal(
                                customer,
                                selectedCar,
                                askingPrice + (bankApproval?.bankCommissionBrl ?: 0L),
                                useIpva,
                                useSuperLucro,
                                totalExtraBonus,
                                laudoShown || bankApproval != null,
                                acceptTradeIn && customer.tradeInModelId != null
                            )
                        },
                        enabled = !isRunningTestDrive,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StradaleColors.RacingGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = when {
                                bankApproval != null -> "Fechar Financiamento ✓"
                                acceptTradeIn && customer.tradeInModelId != null -> "Fechar Troca + PIX"
                                else -> "Fazer proposta"
                            },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    if (showBankDesk) {
        BankFinancingDialog(
            customer = customer,
            askingPrice = askingPrice,
            gameState = gameState,
            onDismiss = { showBankDesk = false },
            onApproved = { approval ->
                com.stradale.game.util.SoundFxManager.playBankStamp()
                onFinancingApproved()
                bankApproval = approval
                showBankDesk = false
            }
        )
    }
}

@Composable
fun OnboardingDialog(
    onStart: () -> Unit
) {
    Dialog(
        onDismissRequest = onStart,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = StradaleColors.DeepEmerald)
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = StradaleColors.LimeNeon.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "FINANCIAMENTO APROVADO",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        color = StradaleColors.LimeNeon,
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                        CarIllustration(
                            modelId = "koenigsegg_jesko_attack",
                            bodyType = BodyType.HIPERCARRO,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Comande sua loja de carros.",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Compre, revenda e negocie com clientes até chegar ao topo do ranking e montar a coleção mais exclusiva.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.80f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.08f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Seu pacote inicial:", color = StradaleColors.MintAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        OnboardingBullet("R$ 125.000 em caixa + 6 carros prontos no estoque")
                        OnboardingBullet("1.000 Pistões para comprar upgrades e pacotes")
                        OnboardingBullet("30× IPVA Pago (+15% chance) e 30× Super Lucro (1,5×)")
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StradaleColors.LimeNeon,
                        contentColor = StradaleColors.DeepEmerald
                    )
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Abrir minha loja", fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun OnboardingBullet(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = StradaleColors.LimeNeon,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, color = Color.White, fontSize = 13.sp)
    }
}
