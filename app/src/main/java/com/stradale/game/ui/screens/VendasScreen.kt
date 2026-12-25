package com.stradale.game.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
    unreadChatCount: Int,
    openChatCount: Int,
    onAcceptCustomer: () -> Unit,
    onRejectCustomer: () -> Unit,
    onUndoCustomer: () -> Unit,
    onOpenTrophyRoad: () -> Unit,
    onOpenChatHub: () -> Unit,
    onOpenChatById: (String) -> Unit,
    onCloseNegotiation: () -> Unit,
    onDismissSaleResult: () -> Unit,
    onJumpToMarket: (String) -> Unit,
    onSubmitProposal: (CustomerOffer, OwnedCar, Long, Boolean, Boolean) -> Unit
) {
    val haptics = LocalHapticFeedback.current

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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                Challenge50Banner(
                    totalSales = gameState.totalSales,
                    onClick = onOpenTrophyRoad
                )
            }
            ChatHubQuickButton(
                unreadCount = unreadChatCount,
                openCount = openChatCount,
                onClick = onOpenChatHub,
                modifier = Modifier.fillMaxHeight()
            )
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
private fun ChatHubQuickButton(
    unreadCount: Int,
    openCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = StradaleColors.DeepEmerald,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (unreadCount > 0) 1.5.dp else 1.dp,
            color = if (unreadCount > 0) StradaleColors.LimeNeon else Color.White.copy(alpha = 0.14f)
        ),
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = "Chat de Negociação",
                        tint = if (unreadCount > 0) StradaleColors.LimeNeon else Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                    if (unreadCount > 0 || openCount > 0) {
                        Surface(
                            modifier = Modifier.offset(x = 7.dp, y = (-5).dp),
                            shape = CircleShape,
                            color = if (unreadCount > 0) StradaleColors.LimeNeon else StradaleColors.MintAccent
                        ) {
                            Text(
                                text = "${if (unreadCount > 0) unreadCount else openCount}",
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = StradaleColors.DeepEmerald
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Chat",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (unreadCount > 0) StradaleColors.LimeNeon else Color.White.copy(alpha = 0.88f)
                )
            }
        }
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
                    detectDragGestures(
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
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo(offsetX.value + dragAmount.x)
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
                    // 1. Customer Header with 3D Portrait + Undo button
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

                        // Undo button ("Voltar")
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = canUndo && gameState.undoCount > 0, onClick = onUndo),
                            shape = RoundedCornerShape(14.dp),
                            color = if (canUndo && gameState.undoCount > 0) Color.White else Color(0xFFE5EAE8),
                            border = BorderStroke(1.dp, StradaleColors.Divider)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Replay,
                                        contentDescription = "Voltar",
                                        tint = StradaleColors.TextPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${gameState.undoCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StradaleColors.TextPrimary
                                    )
                                }
                                Text(
                                    text = "Voltar",
                                    fontSize = 10.sp,
                                    color = StradaleColors.TextSecondary
                                )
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
                                Text(
                                    text = "OBRIGATÓRIO PARA NEGOCIAR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StradaleColors.TextSecondary
                                )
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
    onSubmitProposal: (CustomerOffer, OwnedCar, Long, Boolean, Boolean) -> Unit
) {
    val matchingCars = remember(gameState.ownedCars, customer.requestedModelId) {
        gameState.ownedCars.filter { !it.inCollection && it.modelId == customer.requestedModelId }
    }
    val selectedCar = matchingCars.firstOrNull()
    val model = CarCatalog.findById(customer.requestedModelId)

    var markupPercent by remember(customer.id) { mutableFloatStateOf(12f) }
    var useIpva by remember(customer.id) { mutableStateOf(false) }
    var useSuperLucro by remember(customer.id) { mutableStateOf(false) }

    val askingPrice = remember(customer.baseOfferPrice, markupPercent) {
        ((customer.baseOfferPrice * (1.0 + markupPercent / 100.0)) / 500.0).roundToLong() * 500L
    }
    val employeeBonus = StradaleEngine.employeeClosingBonus(gameState)
    val closingChance = StradaleEngine.calculateClosingChance(
        offer = customer,
        askingPrice = askingPrice,
        useIpva = useIpva && gameState.ipvaCount > 0,
        employeeBonusPercent = employeeBonus
    )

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
                    .padding(20.dp)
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
                                text = "NEGOCIAÇÃO",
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

                Spacer(modifier = Modifier.height(14.dp))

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
                                color = StradaleColors.RejectRed
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Compre este modelo no Mercado ou mova-o da sua Coleção para negociar com ${customer.name}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = StradaleColors.TextSecondary
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { onJumpToMarket(customer.requestedModelName) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = StradaleColors.RacingGreen)
                            ) {
                                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Buscar no Mercado", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, StradaleColors.Divider)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "NO SEU ESTOQUE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StradaleColors.AcceptGreen
                                )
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
                                modifier = Modifier.size(width = 108.dp, height = 60.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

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
                            Column(modifier = Modifier.padding(12.dp)) {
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
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Lucro potencial", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                Text(
                                    text = CurrencyFormatter.formatCompactBrl(potentialProfit),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (potentialProfit >= 0) StradaleColors.LimeNeon else Color(0xFFFCA5A5)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = StradaleColors.Divider)
                    Spacer(modifier = Modifier.height(10.dp))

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
                                Text("IPVA Pago (+15% chance)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Text(
                                text = "Disponível: ${gameState.ipvaCount} usos",
                                fontSize = 12.sp,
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

                    Spacer(modifier = Modifier.height(8.dp))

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
                                Text("Super Lucro (1,5× lucro)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Text(
                                text = "Disponível: ${gameState.superLucroCount} usos",
                                fontSize = 12.sp,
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

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = {
                            onSubmitProposal(customer, selectedCar, askingPrice, useIpva, useSuperLucro)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StradaleColors.RacingGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Fazer proposta", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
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
