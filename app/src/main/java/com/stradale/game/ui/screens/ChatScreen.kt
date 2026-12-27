package com.stradale.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stradale.game.data.CarCatalog
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.BodyType
import com.stradale.game.model.ChatMessage
import com.stradale.game.model.ChatTactic
import com.stradale.game.model.GameState
import com.stradale.game.model.NegotiationChat
import com.stradale.game.ui.components.CarIllustration
import com.stradale.game.ui.components.CustomerAvatar
import com.stradale.game.ui.components.GreenVerifiedBadge
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

@Composable
fun ChatHubDialog(
    gameState: GameState,
    selectedChatId: String?,
    typingChatId: String?,
    onSelectChat: (String?) -> Unit,
    onCloseHub: () -> Unit,
    onSendCounterOffer: (chatId: String, offerPrice: Long, tactic: ChatTactic, useIpva: Boolean, useSuperLucro: Boolean) -> Unit,
    onAcceptCustomerCounter: (chatId: String) -> Unit,
    onNotifyOrderCarArrived: (chatId: String) -> Unit,
    onCheckOrderInterest: (chatId: String) -> Unit,
    onJumpToMarket: (modelName: String) -> Unit,
    onDeleteChat: (chatId: String) -> Unit
) {
    val activeChat = remember(gameState.activeChats, selectedChatId) {
        gameState.activeChats.firstOrNull { it.id == selectedChatId }
    }

    BackHandler {
        if (activeChat != null) {
            onSelectChat(null)
        } else {
            onCloseHub()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = StradaleColors.Background
    ) {
        if (activeChat == null) {
            ChatListView(
                gameState = gameState,
                chats = gameState.activeChats,
                onClose = onCloseHub,
                onOpenChat = { onSelectChat(it) },
                onDeleteChat = onDeleteChat
            )
        } else {
            ChatConversationView(
                chat = activeChat,
                gameState = gameState,
                isTyping = typingChatId == activeChat.id,
                onBack = { onSelectChat(null) },
                onSendCounterOffer = { price, tactic, ipva, superLucro ->
                    onSendCounterOffer(activeChat.id, price, tactic, ipva, superLucro)
                },
                onAcceptCounter = { onAcceptCustomerCounter(activeChat.id) },
                onNotifyOrderCarArrived = { onNotifyOrderCarArrived(activeChat.id) },
                onCheckOrderInterest = { onCheckOrderInterest(activeChat.id) },
                onJumpToMarket = onJumpToMarket
            )
        }
    }
}

@Composable
private fun ChatListView(
    gameState: GameState,
    chats: List<NegotiationChat>,
    onClose: () -> Unit,
    onOpenChat: (String) -> Unit,
    onDeleteChat: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF03261E), StradaleColors.RacingGreen)))
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CHAT DE NEGOCIAÇÃO",
                        style = MaterialTheme.typography.labelSmall,
                        color = StradaleColors.LimeNeon
                    )
                    Text(
                        text = "Clientes pendentes (${chats.size})",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    IconButton(onClick = onClose, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Fechar", tint = Color.White)
                    }
                }
            }
        }

        if (chats.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = StradaleColors.RacingGreen.copy(alpha = 0.1f),
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ChatBubbleOutline,
                                contentDescription = null,
                                tint = StradaleColors.RacingGreen,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Nenhuma negociação aberta",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = StradaleColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Quando um cliente recusar sua proposta inicial na aba Vendas, ele aparecerá aqui para você negociar um acordo!",
                        fontSize = 13.sp,
                        color = StradaleColors.TextSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(chats, key = { it.id }) { chat ->
                    val model = CarCatalog.findById(chat.carModelId)
                    val orderCarInStock = chat.isOrderLead && !chat.isClosed &&
                        gameState.ownedCars.any { !it.inCollection && it.modelId == chat.carModelId }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenChat(chat.id) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (orderCarInStock) Color(0xFFECFDF5) else Color.White
                        ),
                        border = BorderStroke(
                            width = if (orderCarInStock || chat.hasUnread) 1.5.dp else 1.dp,
                            color = when {
                                orderCarInStock -> StradaleColors.AcceptGreen
                                chat.hasUnread -> StradaleColors.MintAccent
                                else -> StradaleColors.Divider
                            }
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                CustomerAvatar(
                                    customerName = chat.customer.name,
                                    accentColorHex = chat.customer.avatarColorHex,
                                    size = 50.dp
                                )
                                if ((chat.hasUnread || orderCarInStock) && !chat.isClosed) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(StradaleColors.AcceptGreen)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = chat.customer.name,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.5.sp,
                                        color = StradaleColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (chat.customer.defaultRiskPercent == 0) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        GreenVerifiedBadge(size = 15.dp)
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    val chipLabel = when {
                                        chat.isClosed && chat.mood == "Comprou fora" -> "Comprou fora"
                                        chat.isClosed -> "Sem acordo"
                                        orderCarInStock -> "Carro chegou!"
                                        chat.isOrderLead -> "Encomenda"
                                        else -> chat.mood
                                    }
                                    MoodChip(mood = chipLabel, compact = true)
                                }
                                Text(
                                    text = "${chat.carName} · Oferta: ${CurrencyFormatter.formatCompactBrl(chat.customerCounterOffer)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StradaleColors.RacingGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (orderCarInStock) {
                                        "Você já tem esse carro no pátio! Toque para avisar."
                                    } else {
                                        chat.messages.lastOrNull()?.text ?: ""
                                    },
                                    fontSize = 11.5.sp,
                                    fontWeight = if (orderCarInStock) FontWeight.Bold else FontWeight.Normal,
                                    color = if (orderCarInStock) Color(0xFF047857) else StradaleColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            CarIllustration(
                                modelId = chat.carModelId,
                                bodyType = model?.bodyType ?: BodyType.SEDA,
                                modifier = Modifier.size(width = 66.dp, height = 38.dp)
                            )
                            IconButton(
                                onClick = { onDeleteChat(chat.id) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Encerrar", tint = StradaleColors.TextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatConversationView(
    chat: NegotiationChat,
    gameState: GameState,
    isTyping: Boolean,
    onBack: () -> Unit,
    onSendCounterOffer: (Long, ChatTactic, Boolean, Boolean) -> Unit,
    onAcceptCounter: () -> Unit,
    onNotifyOrderCarArrived: () -> Unit,
    onCheckOrderInterest: () -> Unit,
    onJumpToMarket: (String) -> Unit
) {
    val ownedCar = remember(gameState.ownedCars, chat.ownedCarId) {
        gameState.ownedCars.firstOrNull { it.instanceId == chat.ownedCarId && !it.inCollection }
    }
    val matchingStockCar = remember(gameState.ownedCars, chat.carModelId) {
        gameState.ownedCars.firstOrNull { !it.inCollection && it.modelId == chat.carModelId }
    }
    val model = CarCatalog.findById(chat.carModelId)

    val minPrice = chat.customerCounterOffer.toFloat()
    val maxPrice = (chat.lastAskingPrice.coerceAtLeast(chat.customerCounterOffer + 2_000L)).toFloat()
    var sliderPrice by remember(chat.id, chat.round, chat.customerCounterOffer) {
        mutableFloatStateOf(((minPrice + maxPrice) / 2f))
    }
    var selectedTactic by remember(chat.id, chat.round) { mutableStateOf(ChatTactic.NONE) }
    var useIpva by remember(chat.id, chat.round) { mutableStateOf(false) }
    var useSuperLucro by remember(chat.id, chat.round) { mutableStateOf(false) }

    val roundedPrice = ((sliderPrice / 500.0).roundToLong() * 500L)
        .coerceIn(chat.customerCounterOffer, maxPrice.toLong())

    val applyIpva = useIpva && gameState.ipvaCount > 0
    val applySuperLucro = useSuperLucro && gameState.superLucroCount > 0

    val baseChance = StradaleEngine.calculateClosingChance(
        offer = chat.customer.copy(baseOfferPrice = chat.customerCounterOffer),
        askingPrice = roundedPrice,
        useIpva = applyIpva,
        employeeBonusPercent = StradaleEngine.employeeClosingBonus(gameState) + 8
    )
    val estimatedChance = if (roundedPrice <= chat.customerCounterOffer) {
        100
    } else {
        (baseChance + selectedTactic.bonusChancePercent).coerceIn(5, 98)
    }

    val chanceColor = when {
        estimatedChance >= 72 -> StradaleColors.AcceptGreen
        estimatedChance >= 45 -> Color(0xFFD97706)
        else -> StradaleColors.RejectRed
    }

    val listState = rememberLazyListState()
    LaunchedEffect(chat.messages.size, isTyping) {
        val targetIndex = (chat.messages.size + if (isTyping) 1 else 0 - 1).coerceAtLeast(0)
        if (chat.messages.isNotEmpty()) {
            listState.animateScrollToItem(targetIndex)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Conversation Top Header + Mood & Patience Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF03261E), StradaleColors.RacingGreen)))
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                }
                CustomerAvatar(
                    customerName = chat.customer.name,
                    accentColorHex = chat.customer.avatarColorHex,
                    size = 42.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = chat.customer.name,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (chat.customer.defaultRiskPercent == 0) {
                            Spacer(modifier = Modifier.width(5.dp))
                            GreenVerifiedBadge(size = 16.dp)
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isTyping) "digitando..." else chat.carName,
                            fontSize = 11.5.sp,
                            color = if (isTyping) StradaleColors.LimeNeon else StradaleColors.MintAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        MoodChip(mood = if (chat.isClosed) "Sem acordo" else chat.mood, compact = true)
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White
                ) {
                    CarIllustration(
                        modelId = chat.carModelId,
                        bodyType = model?.bodyType ?: BodyType.SEDA,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(width = 62.dp, height = 34.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Patience segments + Deal summary strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Paciência",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.72f)
                )
                val remaining = if (chat.isClosed) 0 else (chat.maxRounds - chat.round + 1).coerceIn(0, chat.maxRounds)
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (i in 1..chat.maxRounds) {
                        val filled = i <= remaining
                        val segColor = when {
                            !filled -> Color.White.copy(alpha = 0.16f)
                            remaining == 1 -> Color(0xFFF87171)
                            remaining == 2 -> Color(0xFFFBBF24)
                            else -> StradaleColors.LimeNeon
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(segColor)
                        )
                    }
                }
                Text(
                    text = "Rodada ${chat.round}/${chat.maxRounds}",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        // Compact Deal Numbers Strip (Cost vs Customer Offer vs Live Chance)
        if (ownedCar != null && !chat.isClosed) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFECF3F0),
                border = BorderStroke(1.dp, Color(0xFFDCE6E2))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DealMiniStat("Seu custo", CurrencyFormatter.formatCompactBrl(ownedCar.purchasePrice), StradaleColors.TextSecondary)
                    DealMiniStat("Oferta dele", CurrencyFormatter.formatCompactBrl(chat.customerCounterOffer), StradaleColors.RacingGreen)
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = chanceColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, chanceColor.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "Chance: $estimatedChance%",
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = chanceColor
                        )
                    }
                }
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(chat.messages, key = { it.id }) { msg ->
                ChatBubble(msg = msg)
            }
            if (isTyping) {
                item(key = "typing_indicator") {
                    TypingBubble(customerName = chat.customer.name.substringBefore(" "))
                }
            }
        }

        // Bottom Tactical Negotiation Studio
        Surface(
            color = Color.White,
            shadowElevation = 12.dp,
            border = BorderStroke(1.dp, StradaleColors.Divider)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                if (chat.isClosed) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (chat.mood == "Comprou fora") {
                                "Cliente já comprou em outra loja."
                            } else {
                                "Negociação encerrada sem acordo."
                            },
                            fontWeight = FontWeight.Bold,
                            color = StradaleColors.TextSecondary,
                            fontSize = 13.sp
                        )
                        OutlinedButton(onClick = onBack, shape = RoundedCornerShape(10.dp)) {
                            Text("Voltar", fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (chat.isOrderLead) {
                    if (matchingStockCar != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFECFDF5),
                                border = BorderStroke(1.dp, StradaleColors.AcceptGreen)
                            ) {
                                Text(
                                    text = "Você já tem ${chat.carName} no estoque! Avise ${chat.customer.name.substringBefore(" ")} agora para ver se ainda quer fechar!",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StradaleColors.DeepEmerald
                                )
                            }
                            Button(
                                onClick = onNotifyOrderCarArrived,
                                enabled = !isTyping,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StradaleColors.AcceptGreen,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isTyping) "Aguardando resposta..." else "Avisar que o carro chegou!",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFFFBEB),
                                border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "Encomenda em aberto: assim que você comprar ${chat.carName} no Mercado, volte aqui para avisar o cliente!",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF92400E)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onCheckOrderInterest,
                                    enabled = !isTyping,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Text(
                                        text = if (isTyping) "Consultando..." else "Ainda quer?",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                }
                                Button(
                                    onClick = { onJumpToMarket(chat.carName) },
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .height(44.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = StradaleColors.RacingGreen,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text("Ver no Mercado", fontWeight = FontWeight.Black, fontSize = 12.5.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                } else if (ownedCar == null) {
                    Text(
                        text = "Você não possui mais este carro no estoque para vender.",
                        fontWeight = FontWeight.Bold,
                        color = StradaleColors.RejectRed,
                        fontSize = 13.sp
                    )
                } else {
                    val counterProfit = chat.customerCounterOffer - ownedCar.purchasePrice
                    val rawOfferProfit = (roundedPrice - ownedCar.purchasePrice) - selectedTactic.costBrl
                    val effectiveOfferProfit = if (applySuperLucro && rawOfferProfit > 0L) {
                        (rawOfferProfit * 1.5).toLong()
                    } else {
                        rawOfferProfit
                    }

                    // 1. Sales Tactics Carousel (tap to toggle argument/perk)
                    Text(
                        text = "ARGUMENTO / TÁTICA DE VENDA",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp,
                        color = StradaleColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        TacticChip(
                            tactic = ChatTactic.PROCEDENCIA,
                            icon = Icons.Rounded.Verified,
                            selected = selectedTactic == ChatTactic.PROCEDENCIA,
                            onClick = {
                                selectedTactic = if (selectedTactic == ChatTactic.PROCEDENCIA) ChatTactic.NONE else ChatTactic.PROCEDENCIA
                            }
                        )
                        TacticChip(
                            tactic = ChatTactic.TANQUE_TRANSFERENCIA,
                            icon = Icons.Rounded.LocalGasStation,
                            selected = selectedTactic == ChatTactic.TANQUE_TRANSFERENCIA,
                            onClick = {
                                selectedTactic = if (selectedTactic == ChatTactic.TANQUE_TRANSFERENCIA) ChatTactic.NONE else ChatTactic.TANQUE_TRANSFERENCIA
                            }
                        )
                        TacticChip(
                            tactic = ChatTactic.GARANTIA_1_ANO,
                            icon = Icons.Rounded.Shield,
                            selected = selectedTactic == ChatTactic.GARANTIA_1_ANO,
                            onClick = {
                                selectedTactic = if (selectedTactic == ChatTactic.GARANTIA_1_ANO) ChatTactic.NONE else ChatTactic.GARANTIA_1_ANO
                            }
                        )
                        TacticChip(
                            tactic = ChatTactic.URGENCIA,
                            icon = Icons.Rounded.Whatshot,
                            selected = selectedTactic == ChatTactic.URGENCIA,
                            onClick = {
                                selectedTactic = if (selectedTactic == ChatTactic.URGENCIA) ChatTactic.NONE else ChatTactic.URGENCIA
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 2. Price Header + Profit + Quick Price Presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Sua contraproposta",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StradaleColors.TextSecondary
                            )
                            Text(
                                text = CurrencyFormatter.formatFullBrl(roundedPrice),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = StradaleColors.TextPrimary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (applySuperLucro) "Lucro c/ Super 1,5×" else "Lucro líquido",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StradaleColors.TextSecondary
                            )
                            Text(
                                text = "${if (effectiveOfferProfit >= 0) "+" else ""}${CurrencyFormatter.formatCompactBrl(effectiveOfferProfit)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (effectiveOfferProfit >= 0) StradaleColors.AcceptGreen else StradaleColors.RejectRed
                            )
                        }
                    }

                    Slider(
                        value = sliderPrice,
                        onValueChange = { sliderPrice = it },
                        valueRange = minPrice..maxPrice,
                        modifier = Modifier.height(34.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = chanceColor,
                            activeTrackColor = chanceColor
                        )
                    )

                    // 3. Boost Toggles Row (IPVA Pago + Super Lucro 1.5x)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BoostToggleChip(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Rounded.Verified,
                            label = "IPVA +15%",
                            count = gameState.ipvaCount,
                            checked = applyIpva,
                            onClick = { if (gameState.ipvaCount > 0) useIpva = !useIpva }
                        )
                        BoostToggleChip(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Rounded.AutoAwesome,
                            label = "Lucro 1,5×",
                            count = gameState.superLucroCount,
                            checked = applySuperLucro,
                            onClick = { if (gameState.superLucroCount > 0) useSuperLucro = !useSuperLucro }
                        )
                    }

                    Spacer(modifier = Modifier.height(9.dp))

                    // 4. Action Buttons: Accept Customer Offer vs Send Counter-Offer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onAcceptCounter,
                            enabled = !isTyping,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            border = BorderStroke(1.3.dp, StradaleColors.AcceptGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StradaleColors.AcceptGreen)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Column(horizontalAlignment = Alignment.Start) {
                                Text(
                                    text = "Aceitar ${CurrencyFormatter.formatCompactBrl(chat.customerCounterOffer)}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Lucro ${CurrencyFormatter.formatCompactBrl(counterProfit)}",
                                    fontSize = 9.5.sp,
                                    color = StradaleColors.TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }

                        Button(
                            onClick = { onSendCounterOffer(roundedPrice, selectedTactic, applyIpva, applySuperLucro) },
                            enabled = !isTyping,
                            modifier = Modifier
                                .weight(1.1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StradaleColors.RacingGreen)
                        ) {
                            Text(
                                text = if (isTyping) "Aguardando..." else "Enviar ($estimatedChance%)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                            if (!isTyping) {
                                Spacer(modifier = Modifier.width(5.dp))
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoodChip(mood: String, compact: Boolean = false) {
    val (bg, fg) = when (mood) {
        "Interessado" -> Color(0xFFDCFCE7) to Color(0xFF166534)
        "Pensando" -> Color(0xFFFEF3C7) to Color(0xFF92400E)
        "Firme" -> Color(0xFFE0F2FE) to Color(0xFF075985)
        "Última chance", "Impaciente" -> Color(0xFFFEE2E2) to Color(0xFF991B1B)
        else -> Color(0xFFE5E7EB) to Color(0xFF374151)
    }
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = bg
    ) {
        Text(
            text = mood,
            modifier = Modifier.padding(horizontal = if (compact) 7.dp else 9.dp, vertical = 2.dp),
            fontSize = if (compact) 9.5.sp else 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = fg
        )
    }
}

@Composable
private fun DealMiniStat(label: String, value: String, valueColor: Color) {
    Column {
        Text(text = label, fontSize = 9.5.sp, color = StradaleColors.TextSecondary, fontWeight = FontWeight.Medium)
        Text(text = value, fontSize = 12.sp, color = valueColor, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun TacticChip(
    tactic: ChatTactic,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) StradaleColors.DeepEmerald else Color(0xFFF4F7F6),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) StradaleColors.LimeNeon else StradaleColors.Divider
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) StradaleColors.LimeNeon else StradaleColors.RacingGreen,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = tactic.shortTitle,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) Color.White else StradaleColors.TextPrimary
                )
                Text(
                    text = tactic.badgeText,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) StradaleColors.LimeNeon else StradaleColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun BoostToggleChip(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    count: Int,
    checked: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = count > 0, onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (checked) Color(0xFFECFDF5) else Color(0xFFF8FAFC),
        border = BorderStroke(
            width = if (checked) 1.4.dp else 1.dp,
            color = if (checked) StradaleColors.AcceptGreen else StradaleColors.Divider
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) StradaleColors.AcceptGreen else StradaleColors.TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (checked) StradaleColors.DeepEmerald else StradaleColors.TextPrimary
                )
            }
            Text(
                text = "[$count]",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (checked) StradaleColors.AcceptGreen else StradaleColors.TextSecondary
            )
        }
    }
}

@Composable
private fun TypingBubble(customerName: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 4.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE4EAE7))
        ) {
            Text(
                text = "$customerName está digitando...",
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = StradaleColors.TextSecondary
            )
        }
    }
}

@Composable
private fun ChatBubble(msg: ChatMessage) {
    val timeText = remember(msg.timestampMillis) {
        if (msg.timestampMillis > 0L) {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.timestampMillis))
        } else ""
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.fromPlayer) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.84f),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (msg.fromPlayer) 16.dp else 4.dp,
                bottomEnd = if (msg.fromPlayer) 4.dp else 16.dp
            ),
            color = if (msg.fromPlayer) StradaleColors.DeepEmerald else Color.White,
            border = if (msg.fromPlayer) null else BorderStroke(1.dp, Color(0xFFE4EAE7)),
            shadowElevation = 1.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)) {
                if (!msg.tacticLabel.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = StradaleColors.LimeNeon.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = msg.tacticLabel,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = StradaleColors.LimeNeon
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                }
                Text(
                    text = msg.text,
                    fontSize = 13.5.sp,
                    color = if (msg.fromPlayer) Color.White else StradaleColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (msg.proposedPrice != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (msg.fromPlayer) Color.White.copy(alpha = 0.14f) else Color(0xFFECFDF5)
                        ) {
                            Text(
                                text = "Valor: ${CurrencyFormatter.formatFullBrl(msg.proposedPrice)}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (msg.fromPlayer) StradaleColors.LimeNeon else StradaleColors.RacingGreen
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (timeText.isNotEmpty()) {
                            Text(
                                text = timeText,
                                fontSize = 10.sp,
                                color = if (msg.fromPlayer) Color.White.copy(alpha = 0.6f) else StradaleColors.TextSecondary
                            )
                        }
                        if (msg.fromPlayer) {
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.Rounded.DoneAll,
                                contentDescription = null,
                                tint = StradaleColors.MintAccent,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
