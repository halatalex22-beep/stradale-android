package com.stradale.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stradale.game.data.CarCatalog
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.BodyType
import com.stradale.game.model.ChatMessage
import com.stradale.game.model.GameState
import com.stradale.game.model.NegotiationChat
import com.stradale.game.ui.components.CarIllustration
import com.stradale.game.ui.components.CustomerAvatar
import com.stradale.game.ui.components.GreenVerifiedBadge
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.util.CurrencyFormatter
import kotlin.math.roundToLong

@Composable
fun ChatHubDialog(
    gameState: GameState,
    selectedChatId: String?,
    onSelectChat: (String?) -> Unit,
    onCloseHub: () -> Unit,
    onSendCounterOffer: (chatId: String, offerPrice: Long, useIpva: Boolean) -> Unit,
    onAcceptCustomerCounter: (chatId: String) -> Unit,
    onDeleteChat: (chatId: String) -> Unit
) {
    val activeChat = remember(gameState.activeChats, selectedChatId) {
        gameState.activeChats.firstOrNull { it.id == selectedChatId }
    }

    Dialog(
        onDismissRequest = onCloseHub,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = StradaleColors.Background
        ) {
            if (activeChat == null) {
                ChatListView(
                    chats = gameState.activeChats,
                    onClose = onCloseHub,
                    onOpenChat = { onSelectChat(it) },
                    onDeleteChat = onDeleteChat
                )
            } else {
                ChatConversationView(
                    chat = activeChat,
                    gameState = gameState,
                    onBack = { onSelectChat(null) },
                    onSendCounterOffer = { price, ipva -> onSendCounterOffer(activeChat.id, price, ipva) },
                    onAcceptCounter = { onAcceptCustomerCounter(activeChat.id) }
                )
            }
        }
    }
}

@Composable
private fun ChatListView(
    chats: List<NegotiationChat>,
    onClose: () -> Unit,
    onOpenChat: (String) -> Unit,
    onDeleteChat: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Dark Emerald Header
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
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = null,
                        tint = StradaleColors.TextSecondary.copy(alpha = 0.45f),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Nenhuma conversa aberta", style = MaterialTheme.typography.titleLarge, color = StradaleColors.TextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Quando um cliente recusar sua proposta inicial em Vendas, ele aparecerá aqui para você tentar fechar um acordo!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StradaleColors.TextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(chats, key = { it.id }) { chat ->
                    val model = CarCatalog.findById(chat.carModelId)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenChat(chat.id) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(
                            width = if (chat.hasUnread) 1.5.dp else 1.dp,
                            color = if (chat.hasUnread) StradaleColors.MintAccent else Color(0xFFE4EAE7)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CustomerAvatar(
                                customerName = chat.customer.name,
                                accentColorHex = chat.customer.avatarColorHex,
                                size = 48.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = chat.customer.name,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        color = StradaleColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (chat.customer.defaultRiskPercent == 0) {
                                        Spacer(modifier = Modifier.width(5.dp))
                                        GreenVerifiedBadge(size = 16.dp)
                                    }
                                    if (chat.hasUnread) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(StradaleColors.AcceptGreen)
                                        )
                                    }
                                }
                                Text(
                                    text = "${chat.carName} · Oferta dele: ${CurrencyFormatter.formatCompactBrl(chat.customerCounterOffer)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StradaleColors.RacingGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = chat.messages.lastOrNull()?.text ?: "",
                                    fontSize = 11.5.sp,
                                    color = StradaleColors.TextSecondary,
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
    onBack: () -> Unit,
    onSendCounterOffer: (Long, Boolean) -> Unit,
    onAcceptCounter: () -> Unit
) {
    val ownedCar = remember(gameState.ownedCars, chat.ownedCarId) {
        gameState.ownedCars.firstOrNull { it.instanceId == chat.ownedCarId && !it.inCollection }
    }
    val model = CarCatalog.findById(chat.carModelId)

    val minPrice = chat.customerCounterOffer.toFloat()
    val maxPrice = (chat.lastAskingPrice.coerceAtLeast(chat.customerCounterOffer + 2_000L)).toFloat()
    var sliderPrice by remember(chat.id, chat.round) {
        mutableFloatStateOf(((minPrice + maxPrice) / 2f))
    }
    var useIpva by remember(chat.id, chat.round) { mutableStateOf(false) }

    val roundedPrice = ((sliderPrice / 500.0).roundToLong() * 500L)
        .coerceIn(chat.customerCounterOffer, maxPrice.toLong())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        // Conversation Top Header
        Box(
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
                    size = 40.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = chat.customer.name,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Color.White,
                            maxLines = 1
                        )
                        if (chat.customer.defaultRiskPercent == 0) {
                            Spacer(modifier = Modifier.width(5.dp))
                            GreenVerifiedBadge(size = 16.dp)
                        }
                    }
                    Text(
                        text = "${chat.carName} · Rodada ${chat.round}/${chat.maxRounds}",
                        fontSize = 11.5.sp,
                        color = StradaleColors.MintAccent
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White
                ) {
                    CarIllustration(
                        modelId = chat.carModelId,
                        bodyType = model?.bodyType ?: BodyType.SEDA,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(width = 64.dp, height = 34.dp)
                    )
                }
            }
        }

        // Messages list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(chat.messages, key = { it.id }) { msg ->
                ChatBubble(msg = msg)
            }
        }

        // Bottom Negotiation Controls
        Surface(
            color = Color.White,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, StradaleColors.Divider)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (chat.isClosed) {
                    Text(
                        text = "Esta negociação foi encerrada.",
                        fontWeight = FontWeight.Bold,
                        color = StradaleColors.TextSecondary,
                        fontSize = 13.sp
                    )
                } else if (ownedCar == null) {
                    Text(
                        text = "Você não possui mais este carro no estoque para vender.",
                        fontWeight = FontWeight.Bold,
                        color = StradaleColors.RejectRed,
                        fontSize = 13.sp
                    )
                } else {
                    val counterProfit = chat.customerCounterOffer - ownedCar.purchasePrice
                    val myOfferProfit = roundedPrice - ownedCar.purchasePrice

                    // Quick 1-tap accept customer's counter-offer
                    OutlinedButton(
                        onClick = onAcceptCounter,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, StradaleColors.AcceptGreen),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StradaleColors.AcceptGreen)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Fechar por ${CurrencyFormatter.formatCompactBrl(chat.customerCounterOffer)} (Lucro: ${CurrencyFormatter.formatCompactBrl(counterProfit)})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = StradaleColors.Divider)
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Sua contra-proposta", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = StradaleColors.TextSecondary)
                        Text(
                            text = "${CurrencyFormatter.formatFullBrl(roundedPrice)} (Lucro: ${CurrencyFormatter.formatCompactBrl(myOfferProfit)})",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StradaleColors.RacingGreen
                        )
                    }

                    Slider(
                        value = sliderPrice,
                        onValueChange = { sliderPrice = it },
                        valueRange = minPrice..maxPrice,
                        colors = SliderDefaults.colors(
                            thumbColor = StradaleColors.RacingGreen,
                            activeTrackColor = StradaleColors.RacingGreen
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = StradaleColors.RacingGreen, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("IPVA Pago (+15%) [${gameState.ipvaCount}]", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = useIpva,
                                enabled = gameState.ipvaCount > 0,
                                onCheckedChange = { useIpva = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = StradaleColors.RacingGreen)
                            )
                        }

                        Button(
                            onClick = { onSendCounterOffer(roundedPrice, useIpva) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StradaleColors.RacingGreen)
                        ) {
                            Text("Enviar", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(5.dp))
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(msg: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.fromPlayer) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.82f),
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
            Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp)) {
                Text(
                    text = msg.text,
                    fontSize = 13.5.sp,
                    color = if (msg.fromPlayer) Color.White else StradaleColors.TextPrimary
                )
                if (msg.proposedPrice != null) {
                    Spacer(modifier = Modifier.height(5.dp))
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
                }
            }
        }
    }
}
