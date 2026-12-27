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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stradale.game.data.CarCatalog
import com.stradale.game.model.CarModel
import com.stradale.game.model.GameState
import com.stradale.game.ui.components.CarIllustration
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.util.CurrencyFormatter
import com.stradale.game.util.SoundFxManager
import kotlin.math.roundToLong
import kotlin.random.Random
import kotlinx.coroutines.delay

@Composable
fun AuctionDialog(
    gameState: GameState,
    onDismiss: () -> Unit,
    onWinAuction: (CarModel, Long) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var lotSeed by remember { mutableIntStateOf(0) }

    val lotCar = remember(lotSeed) {
        val affordable = CarCatalog.cars.filter { it.basePrice <= (gameState.cash * 1.4).toLong().coerceAtLeast(180_000L) }
            .ifEmpty { CarCatalog.cars.take(10) }
        affordable.random()
    }
    val stepSmall = remember(lotCar.id) {
        (((lotCar.basePrice * 0.025) / 500.0).roundToLong() * 500L).coerceAtLeast(1_500L)
    }
    val stepBig = remember(lotCar.id) {
        (((lotCar.basePrice * 0.06) / 500.0).roundToLong() * 500L).coerceAtLeast(4_000L)
    }
    val startBid = remember(lotCar.id) {
        (((lotCar.basePrice * 0.56) / 500.0).roundToLong() * 500L).coerceAtLeast(10_000L)
    }
    val rivalCeiling = remember(lotCar.id, lotSeed) {
        val frac = 0.74 + Random.nextDouble() * 0.18 // 74%..92% of FIPE
        ((lotCar.basePrice * frac) / 500.0).roundToLong() * 500L
    }

    var currentBid by remember(lotCar.id, lotSeed) { mutableLongStateOf(startBid) }
    var highestBidder by remember(lotCar.id, lotSeed) { mutableStateOf("Lance Inicial") }
    var secondsLeft by remember(lotCar.id, lotSeed) { mutableIntStateOf(8) }
    var auctionFinished by remember(lotCar.id, lotSeed) { mutableStateOf(false) }
    var logMessage by remember(lotCar.id, lotSeed) {
        mutableStateOf("Lote aberto! Dê seu lance antes do martelo bater.")
    }

    // Countdown & Rival AI Bidding Loop
    LaunchedEffect(lotCar.id, lotSeed, auctionFinished) {
        if (auctionFinished) return@LaunchedEffect
        while (secondsLeft > 0) {
            delay(1_000L)
            secondsLeft -= 1
            // Rival considers counter-bidding if player leads and below rivalCeiling
            if (highestBidder == "Você" && currentBid + stepSmall <= rivalCeiling && secondsLeft in 2..4) {
                if (Random.nextInt(100) < 62) {
                    val rivalName = if (Random.nextBoolean()) "AutoPrime SP" else "Elite Motors"
                    currentBid += stepSmall
                    highestBidder = rivalName
                    secondsLeft = 6
                    logMessage = "$rivalName cobriu seu lance com ${CurrencyFormatter.formatCompactBrl(currentBid)}!"
                    SoundFxManager.playBidTick()
                }
            } else if (highestBidder == "Lance Inicial" && secondsLeft == 5) {
                currentBid += stepSmall
                highestBidder = "AutoPrime SP"
                secondsLeft = 6
                logMessage = "AutoPrime SP abriu disputa com ${CurrencyFormatter.formatCompactBrl(currentBid)}!"
                SoundFxManager.playBidTick()
            }
        }
        auctionFinished = true
        if (highestBidder == "Você") {
            SoundFxManager.playRewardFanfare()
            logMessage = "MARTELO BATIDO! Você arrematou por ${CurrencyFormatter.formatCompactBrl(currentBid)}!"
        } else {
            logMessage = "Vendido para $highestBidder por ${CurrencyFormatter.formatCompactBrl(currentBid)}."
        }
    }

    val savingsPct = (((lotCar.basePrice - currentBid).toDouble() / lotCar.basePrice.toDouble()) * 100.0).toInt()
    val canBidSmall = !auctionFinished && gameState.cash >= (currentBid + stepSmall) && highestBidder != "Você"
    val canBidBig = !auctionFinished && gameState.cash >= (currentBid + stepBig) && highestBidder != "Você"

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
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Column {
                // Dark Auction Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF1C1917), Color(0xFF451A03))))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFFACC15).copy(alpha = 0.2f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Gavel, contentDescription = null, tint = Color(0xFFFACC15), modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "LEILÃO AO VIVO · LOTE #${104 + lotSeed}",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.7.sp,
                                    color = Color(0xFFFACC15)
                                )
                                Text(
                                    text = lotCar.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                                Text(
                                    text = "FIPE: ${CurrencyFormatter.formatCompactBrl(lotCar.basePrice)} · ${lotCar.year} · ${lotCar.horsepower} cv",
                                    fontSize = 10.5.sp,
                                    color = Color.White.copy(alpha = 0.75f)
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onDismiss),
                            color = Color.White.copy(alpha = 0.14f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Close, contentDescription = "Fechar", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Pure white Car Stage
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, StradaleColors.Divider)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                            CarIllustration(
                                modelId = lotCar.id,
                                bodyType = lotCar.bodyType,
                                contentDescription = lotCar.name,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Live Timer + Current Bid Panel
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = StradaleColors.DeepEmerald
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("LANCE ATUAL", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.65f))
                                    Text(
                                        text = CurrencyFormatter.formatFullBrl(currentBid),
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.Black,
                                        color = StradaleColors.LimeNeon
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (highestBidder == "Você") StradaleColors.LimeNeon else Color(0xFFFACC15)
                                    ) {
                                        Text(
                                            text = if (highestBidder == "Você") "VOCÊ LIDERA ✓" else highestBidder.uppercase(),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = StradaleColors.DeepEmerald
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = if (savingsPct >= 0) "$savingsPct% abaixo da FIPE" else "${-savingsPct}% acima da FIPE",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (savingsPct >= 0) StradaleColors.MintAccent else Color(0xFFF87171)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (auctionFinished) "ENCERRADO" else "Martelo em ${secondsLeft}s",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (secondsLeft <= 2 && !auctionFinished) Color(0xFFF87171) else Color.White
                                )
                                Text(
                                    text = "Seu caixa: ${CurrencyFormatter.formatCompactBrl(gameState.cash)}",
                                    fontSize = 10.5.sp,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (secondsLeft / 8f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                color = if (secondsLeft <= 2) Color(0xFFF87171) else StradaleColors.LimeNeon,
                                trackColor = Color.White.copy(alpha = 0.16f)
                            )
                        }
                    }

                    // Live Auctioneer Commentary
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, StradaleColors.Divider)
                    ) {
                        Text(
                            text = logMessage,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StradaleColors.TextPrimary
                        )
                    }

                    // Bid Buttons or Result Action
                    if (auctionFinished) {
                        if (highestBidder == "Você") {
                            Button(
                                onClick = { onWinAuction(lotCar, currentBid) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StradaleColors.AcceptGreen,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Retirar Carro no Pátio (${CurrencyFormatter.formatCompactBrl(currentBid)})", fontWeight = FontWeight.Black, fontSize = 13.sp)
                            }
                        } else {
                            Button(
                                onClick = { lotSeed += 1 },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StradaleColors.RacingGreen,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Próximo Lote do Leilão →", fontWeight = FontWeight.Black, fontSize = 13.5.sp)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    SoundFxManager.playBidTick()
                                    currentBid += stepSmall
                                    highestBidder = "Você"
                                    secondsLeft = 6
                                    logMessage = "Você deu lance de ${CurrencyFormatter.formatCompactBrl(currentBid)}! Dou-lhe uma..."
                                },
                                enabled = canBidSmall,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(13.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StradaleColors.RacingGreen,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("+${CurrencyFormatter.formatCompactBrl(stepSmall)}", fontWeight = FontWeight.Black, fontSize = 13.sp)
                            }
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    SoundFxManager.playBidTick()
                                    currentBid += stepBig
                                    highestBidder = "Você"
                                    secondsLeft = 5
                                    logMessage = "LANCE FORTE! Você subiu para ${CurrencyFormatter.formatCompactBrl(currentBid)}!"
                                },
                                enabled = canBidBig,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(13.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StradaleColors.DeepEmerald,
                                    contentColor = StradaleColors.LimeNeon
                                )
                            ) {
                                Text("+${CurrencyFormatter.formatCompactBrl(stepBig)}", fontWeight = FontWeight.Black, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
