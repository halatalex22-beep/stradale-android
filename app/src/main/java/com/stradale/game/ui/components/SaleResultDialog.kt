package com.stradale.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stradale.game.R
import com.stradale.game.data.CarCatalog
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.BodyType
import com.stradale.game.ui.SaleResultOverlay
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.util.CurrencyFormatter
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin

@Composable
fun SaleResultDialog(
    result: SaleResultOverlay,
    onDismiss: () -> Unit,
    onOpenChat: (String) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(result) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        when (result) {
            is SaleResultOverlay.Sold -> SoldCelebrationCard(result = result, onDismiss = onDismiss)
            is SaleResultOverlay.Rejected -> RejectedResultCard(
                result = result,
                onDismiss = onDismiss,
                onOpenChat = { onOpenChat(result.chatId) }
            )
            is SaleResultOverlay.Defaulted -> DefaultedResultCard(result = result, onDismiss = onDismiss)
        }
    }
}

@Composable
private fun SoldCelebrationCard(
    result: SaleResultOverlay.Sold,
    onDismiss: () -> Unit
) {
    val stampScale = remember { Animatable(0.35f) }
    val profitAnim = remember { Animatable(0f) }
    val confettiProgress = remember { Animatable(0f) }

    LaunchedEffect(result) {
        stampScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }
    LaunchedEffect(result) {
        profitAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
        )
    }
    LaunchedEffect(result) {
        confettiProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
        )
    }

    val model = CarCatalog.findById(result.carModelId)
    val animatedProfit = (result.profit * profitAnim.value).roundToLong()
    val cappedSales = result.newTotalSales.coerceAtMost(StradaleEngine.CHALLENGE_50_TARGET)
    val challengeProgress = cappedSales.toFloat() / StradaleEngine.CHALLENGE_50_TARGET.toFloat()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            // Top Dark Racing-Green Celebration Header with Confetti Burst & VENDIDO! Stamp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF022119), StradaleColors.RacingGreen)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                ConfettiBurstCanvas(
                    progress = confettiProgress.value,
                    modifier = Modifier.matchParentSize()
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Animated VENDIDO! stamp
                    Box(
                        modifier = Modifier
                            .scale(stampScale.value)
                            .rotate(-4f)
                            .border(
                                width = 2.5.dp,
                                color = StradaleColors.LimeNeon,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .background(
                                color = StradaleColors.LimeNeon.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 18.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "VENDIDO!",
                            color = StradaleColors.LimeNeon,
                            fontWeight = FontWeight.Black,
                            fontSize = 24.sp,
                            letterSpacing = 2.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (result.profit >= 0) "LUCRO LÍQUIDO DA NEGOCIAÇÃO" else "RESULTADO DA NEGOCIAÇÃO",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f)
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    val profitSign = if (animatedProfit >= 0) "+" else ""
                    Text(
                        text = "$profitSign${CurrencyFormatter.formatFullBrl(animatedProfit)}",
                        fontWeight = FontWeight.Black,
                        fontSize = 32.sp,
                        letterSpacing = (-0.8).sp,
                        color = if (result.profit >= 0) StradaleColors.MintAccent else Color(0xFFFCA5A5)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Badges row: Trophies + Boosts used
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, StradaleColors.GoldBadge.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_stradale_trophy),
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "+${result.trophiesEarned} troféu${if (result.trophiesEarned > 1) "s" else ""}",
                                    color = StradaleColors.GoldBadge,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        if (result.usedSuperLucro) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color(0xFFF59E0B).copy(alpha = 0.22f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = StradaleColors.LimeNeon,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Super Lucro 1,5×",
                                        color = StradaleColors.LimeNeon,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        if (result.usedIpva) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = StradaleColors.MintAccent.copy(alpha = 0.2f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = StradaleColors.MintAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "IPVA Pago",
                                        color = StradaleColors.MintAccent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Body: Sold Car Spotlight + Customer + Receipt Breakdown
            Column(modifier = Modifier.padding(20.dp)) {
                // Car Studio Showcase
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE4EAE7))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CarIllustration(
                            modelId = result.carModelId,
                            bodyType = model?.bodyType ?: BodyType.SEDA,
                            contentDescription = result.carName,
                            modifier = Modifier
                                .fillMaxWidth(0.86f)
                                .height(112.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = result.carName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = StradaleColors.TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CustomerAvatar(
                                customerName = result.customerName,
                                accentColorHex = result.customerAvatarColorHex,
                                size = 26.dp
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = "Vendido para ${result.customerName}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = StradaleColors.TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Financial Receipt Summary
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFF5F8F6)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReceiptRow("Valor de venda", CurrencyFormatter.formatFullBrl(result.salePrice), StradaleColors.TextPrimary)
                        ReceiptRow("Custo de aquisição", CurrencyFormatter.formatFullBrl(result.purchasePrice), StradaleColors.TextSecondary)
                        HorizontalDivider(color = StradaleColors.Divider)
                        ReceiptRow("Novo Caixa", CurrencyFormatter.formatCompactBrl(result.newCash), StradaleColors.AcceptGreen, bold = true)
                        ReceiptRow("Novo Patrimônio", CurrencyFormatter.formatCompactBrl(result.newPatrimonio), StradaleColors.RacingGreen, bold = true)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Desafio de 50 vendas progress strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = StradaleColors.DeepEmerald
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = StradaleColors.LimeNeon,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (result.unlockedChallenge50) {
                                        "Desafio concluído! +10.000 Pistões!"
                                    } else {
                                        "Desafio de 50 vendas"
                                    },
                                    color = if (result.unlockedChallenge50) StradaleColors.LimeNeon else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            Text(
                                text = "$cappedSales/50",
                                color = StradaleColors.MintAccent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(7.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(challengeProgress.coerceAtLeast(0.04f))
                                    .height(6.dp)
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

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StradaleColors.RacingGreen,
                        contentColor = Color.White
                    )
                ) {
                    Text("Próximo cliente", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun RejectedResultCard(
    result: SaleResultOverlay.Rejected,
    onDismiss: () -> Unit,
    onOpenChat: () -> Unit
) {
    val model = CarCatalog.findById(result.carModelId)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFEF2F2))
                    .padding(vertical = 20.dp, horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = null,
                        tint = StradaleColors.RejectRed,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "PROPOSTA RECUSADA",
                        fontWeight = FontWeight.Black,
                        fontSize = 19.sp,
                        letterSpacing = 1.2.sp,
                        color = StradaleColors.RejectRed
                    )
                }
            }

            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CarIllustration(
                    modelId = result.carModelId,
                    bodyType = model?.bodyType ?: BodyType.SEDA,
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(92.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = result.reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StradaleColors.TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${result.customerName} foi para o Chat de Negociação esperando uma contraproposta!",
                    fontSize = 12.sp,
                    color = StradaleColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onOpenChat,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StradaleColors.RacingGreen)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Negociar no Chat", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StradaleColors.Divider),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StradaleColors.TextSecondary)
                ) {
                    Text("Próximo cliente", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun DefaultedResultCard(
    result: SaleResultOverlay.Defaulted,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF450A0A))
                    .padding(vertical = 22.dp, horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = Color(0xFFFACC15),
                        modifier = Modifier.size(46.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ALERTA DE CALOTE!",
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        letterSpacing = 1.4.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "-${CurrencyFormatter.formatFullBrl(result.penalty)}",
                        fontWeight = FontWeight.Black,
                        fontSize = 26.sp,
                        color = Color(0xFFFCA5A5)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${result.customerName} cancelou o pagamento do ${result.carName} e gerou custos operacionais na loja.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StradaleColors.TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Dica: fique de olho no selo de risco de calote antes de negociar!",
                    fontSize = 12.sp,
                    color = StradaleColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StradaleColors.RejectRed)
                ) {
                    Text("Continuar", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
    valueColor: Color,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = StradaleColors.TextSecondary
        )
        Text(
            text = value,
            fontSize = if (bold) 15.sp else 13.sp,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
private fun ConfettiBurstCanvas(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val colors = remember {
        listOf(
            Color(0xFFD9F94E),
            Color(0xFF4ADE80),
            Color(0xFFFACC15),
            Color(0xFF38BDF8),
            Color(0xFFFFFFFF)
        )
    }
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.42f
        val count = 24
        val alpha = (1f - progress * 0.72f).coerceIn(0f, 1f)
        for (i in 0 until count) {
            val angle = (i.toFloat() / count) * (Math.PI * 2.0)
            val dist = (45f + (i % 4) * 34f) * progress
            val x = cx + (cos(angle) * dist * 1.45).toFloat()
            val y = cy + (sin(angle) * dist * 0.85).toFloat()
            val radius = (3.5f + (i % 3) * 2f) * (1f - progress * 0.25f)
            drawCircle(
                color = colors[i % colors.size].copy(alpha = alpha),
                radius = radius,
                center = Offset(x, y)
            )
        }
    }
}
