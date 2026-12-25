package com.stradale.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Inventory2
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stradale.game.ui.PurchaseResultOverlay
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.util.CurrencyFormatter
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CarPurchasedDialog(
    purchase: PurchaseResultOverlay,
    onDismiss: () -> Unit,
    onGoToVendas: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val stampScale = remember { Animatable(0.4f) }
    val carScale = remember { Animatable(0.82f) }
    val burstProgress = remember { Animatable(0f) }

    LaunchedEffect(purchase) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        stampScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }
    LaunchedEffect(purchase) {
        carScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }
    LaunchedEffect(purchase) {
        burstProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Dark Emerald Header with animated ADQUIRIDO! stamp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF022119), StradaleColors.RacingGreen)
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PurchaseSparkCanvas(
                        progress = burstProgress.value,
                        modifier = Modifier.matchParentSize()
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .scale(stampScale.value)
                                .rotate(-3f)
                                .border(2.dp, StradaleColors.LimeNeon, RoundedCornerShape(12.dp))
                                .background(StradaleColors.LimeNeon.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 16.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "ADQUIRIDO!",
                                color = StradaleColors.LimeNeon,
                                fontWeight = FontWeight.Black,
                                fontSize = 21.sp,
                                letterSpacing = 2.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "NOVO VEÍCULO NO ESTOQUE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                            letterSpacing = 0.8.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color(purchase.rarity.badgeBgHex)
                            ) {
                                Text(
                                    text = purchase.rarity.label.uppercase(),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    color = Color(purchase.rarity.colorHex),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.5.sp
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color.White.copy(alpha = 0.12f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.Inventory2,
                                        contentDescription = null,
                                        tint = StradaleColors.MintAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${purchase.unitsInStore} na loja",
                                        color = StradaleColors.MintAccent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Body: Studio Car Showcase + Receipt + CTAs
                Column(modifier = Modifier.padding(20.dp)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE4EAE7))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CarIllustration(
                                modelId = purchase.carModelId,
                                bodyType = purchase.bodyType,
                                contentDescription = purchase.carName,
                                modifier = Modifier
                                    .scale(carScale.value)
                                    .fillMaxWidth(0.88f)
                                    .height(120.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = purchase.carName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = StradaleColors.TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${purchase.year} · ${purchase.horsepower} cv · ${purchase.bodyType.label}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = StradaleColors.TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Receipt Summary
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF5F8F6)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PurchaseReceiptRow(
                                label = "Valor pago (FIPE)",
                                value = "-${CurrencyFormatter.formatFullBrl(purchase.purchasePrice)}",
                                valueColor = StradaleColors.TextPrimary
                            )
                            HorizontalDivider(color = StradaleColors.Divider)
                            PurchaseReceiptRow(
                                label = "Novo Caixa",
                                value = CurrencyFormatter.formatCompactBrl(purchase.newCash),
                                valueColor = StradaleColors.AcceptGreen,
                                bold = true
                            )
                            PurchaseReceiptRow(
                                label = "Patrimônio Total",
                                value = CurrencyFormatter.formatCompactBrl(purchase.newPatrimonio),
                                valueColor = StradaleColors.RacingGreen,
                                bold = true
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Primary CTA: Jump straight to Vendas
                    Button(
                        onClick = onGoToVendas,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StradaleColors.RacingGreen)
                    ) {
                        Icon(Icons.Rounded.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ir para Vendas", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(17.dp))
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
                        Text("Continuar no Mercado", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PurchaseReceiptRow(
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
            fontSize = 12.5.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = StradaleColors.TextSecondary
        )
        Text(
            text = value,
            fontSize = if (bold) 14.5.sp else 13.sp,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
private fun PurchaseSparkCanvas(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val colors = remember {
        listOf(Color(0xFFD9F94E), Color(0xFF4ADE80), Color(0xFF38BDF8), Color(0xFFFFFFFF))
    }
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.42f
        val count = 18
        val alpha = (1f - progress * 0.78f).coerceIn(0f, 1f)
        for (i in 0 until count) {
            val angle = (i.toFloat() / count) * (Math.PI * 2.0)
            val dist = (40f + (i % 3) * 32f) * progress
            val x = cx + (cos(angle) * dist * 1.4).toFloat()
            val y = cy + (sin(angle) * dist * 0.8).toFloat()
            val radius = (3f + (i % 3) * 1.5f) * (1f - progress * 0.25f)
            drawCircle(
                color = colors[i % colors.size].copy(alpha = alpha),
                radius = radius,
                center = Offset(x, y)
            )
        }
    }
}
