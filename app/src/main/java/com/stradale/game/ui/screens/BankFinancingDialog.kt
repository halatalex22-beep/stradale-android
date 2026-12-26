package com.stradale.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.stradale.game.model.CustomerOffer
import com.stradale.game.model.GameState
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.util.CurrencyFormatter
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class BankFinancingApproval(
    val bankName: String,
    val creditScore: Int,
    val downPaymentPercent: Int,
    val installments: Int,
    val monthlyPayment: Long,
    val closingBonusPercent: Int,
    val bankCommissionBrl: Long
)

private data class PartnerBank(
    val id: String,
    val name: String,
    val subtitle: String,
    val monthlyRate: Double,
    val minScore: Int,
    val approvalBonus: Int,
    val closingBonus: Int,
    val commissionFraction: Double,
    val accentHex: Long
)

@Composable
fun BankFinancingDialog(
    customer: CustomerOffer,
    askingPrice: Long,
    gameState: GameState,
    onDismiss: () -> Unit,
    onApproved: (BankFinancingApproval) -> Unit
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val ownsStradaleBank = (gameState.ownedBusinesses["biz_bank"] ?: 0) > 0

    // Deterministic credit bureau profile for this customer
    val hash = remember(customer.id) { abs(customer.id.hashCode()) }
    val creditScore = remember(customer.id, customer.defaultRiskPercent) {
        val base = when {
            customer.defaultRiskPercent <= 2 -> 730 + (hash % 210) // 730..939
            customer.defaultRiskPercent <= 10 -> 580 + (hash % 210) // 580..789
            else -> 390 + (hash % 220) // 390..609
        }
        base.coerceIn(340, 965)
    }
    val maskedCpf = remember(hash) {
        val mid1 = 100 + (hash % 899)
        val mid2 = 100 + ((hash / 7) % 899)
        "***.$mid1.$mid2-**"
    }
    val monthlyIncome = remember(askingPrice, creditScore) {
        val factor = if (creditScore >= 720) 0.14 else if (creditScore >= 580) 0.10 else 0.075
        (((askingPrice * factor) / 500.0).roundToLong() * 500L).coerceAtLeast(3_500L)
    }

    val banks = remember(ownsStradaleBank) {
        listOf(
            PartnerBank(
                id = "stradale",
                name = if (ownsStradaleBank) "Stradale Bank (Sua Holding)" else "Stradale Bank",
                subtitle = if (ownsStradaleBank) "1,39% a.m. · Retorno VIP +6%" else "1,49% a.m. · Aprovação rápida",
                monthlyRate = if (ownsStradaleBank) 0.0139 else 0.0149,
                minScore = 560,
                approvalBonus = if (ownsStradaleBank) 14 else 6,
                closingBonus = if (ownsStradaleBank) 20 else 15,
                commissionFraction = if (ownsStradaleBank) 0.06 else 0.035,
                accentHex = 0xFF047857
            ),
            PartnerBank(
                id = "autocred",
                name = "Banco AutoCred",
                subtitle = "1,89% a.m. · Aprova score baixo",
                monthlyRate = 0.0189,
                minScore = 400,
                approvalBonus = 22,
                closingBonus = 12,
                commissionFraction = 0.02,
                accentHex = 0xFF1D4ED8
            ),
            PartnerBank(
                id = "prime",
                name = "Prime Motors Bank",
                subtitle = "1,19% a.m. · Exige score alto",
                monthlyRate = 0.0119,
                minScore = 700,
                approvalBonus = -6,
                closingBonus = 24,
                commissionFraction = 0.05,
                accentHex = 0xFFB45309
            )
        )
    }

    var isCheckingBureau by remember(customer.id) { mutableStateOf(true) }
    var selectedBankIdx by remember(customer.id) { mutableIntStateOf(0) }
    var downPaymentPct by remember(customer.id) { mutableIntStateOf(30) }
    var installments by remember(customer.id) { mutableIntStateOf(48) }
    var isSubmittingToBank by remember(customer.id) { mutableStateOf(false) }
    var rejectionReason by remember(customer.id) { mutableStateOf<String?>(null) }
    var approvedResult by remember(customer.id) { mutableStateOf<BankFinancingApproval?>(null) }

    LaunchedEffect(customer.id) {
        delay(750L)
        isCheckingBureau = false
    }

    val bank = banks[selectedBankIdx]
    val downPaymentValue = ((askingPrice * (downPaymentPct / 100.0)) / 500.0).roundToLong() * 500L
    val financedValue = (askingPrice - downPaymentValue).coerceAtLeast(1_000L)
    val monthlyPayment = remember(financedValue, bank.monthlyRate, installments) {
        val r = bank.monthlyRate
        val factor = (r * (1.0 + r).pow(installments)) / ((1.0 + r).pow(installments) - 1.0)
        ((financedValue * factor) / 10.0).roundToLong() * 10L
    }
    val bankCommission = (((financedValue * bank.commissionFraction) / 500.0).roundToLong() * 500L).coerceAtLeast(1_000L)

    val approvalChance = remember(creditScore, bank, downPaymentPct, installments) {
        var chance = 52 + ((creditScore - bank.minScore) / 6)
        chance += bank.approvalBonus
        chance += when (downPaymentPct) {
            50 -> 20
            30 -> 8
            else -> -4
        }
        if (installments >= 48) chance += 4
        chance.coerceIn(12, 97)
    }

    val (scoreLabel, scoreColor, scoreBg) = when {
        creditScore >= 750 -> Triple("EXCELENTE", Color(0xFF047857), Color(0xFFDCFCE7))
        creditScore >= 600 -> Triple("BOM", Color(0xFF1D4ED8), Color(0xFFDBEAFE))
        creditScore >= 480 -> Triple("REGULAR", Color(0xFFB45309), Color(0xFFFEF3C7))
        else -> Triple("RISCO ALTO", Color(0xFFDC2626), Color(0xFFFEE2E2))
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(approvedResult, rejectionReason) {
        if (approvedResult != null || rejectionReason != null) {
            delay(80L)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Sticky Dark Banking Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF03261E), Color(0xFF0B3D32))))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_stradale_patrimonio),
                                contentDescription = "Banco",
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "MESA DE CRÉDITO · FINANCIAMENTO",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.7.sp,
                                    color = StradaleColors.LimeNeon
                                )
                                Text(
                                    text = customer.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                                Text(
                                    text = "CPF $maskedCpf · ${customer.requestedModelName}",
                                    fontSize = 10.5.sp,
                                    color = Color.White.copy(alpha = 0.72f)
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

                // Scrollable Middle Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Bureau / Score Serasa Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF6F9F8),
                        border = BorderStroke(1.dp, StradaleColors.Divider)
                    ) {
                        if (isCheckingBureau) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Consultando CPF e Score no Bureau de Crédito...",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StradaleColors.DeepEmerald
                                )
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(99.dp)),
                                    color = StradaleColors.RacingGreen,
                                    trackColor = Color(0xFFDDE7E2)
                                )
                            }
                        } else {
                            Column(modifier = Modifier.padding(13.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "SCORE DE CRÉDITO",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = StradaleColors.TextSecondary
                                        )
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(
                                                text = "$creditScore",
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.Black,
                                                color = scoreColor
                                            )
                                            Text(
                                                text = " / 1000",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = StradaleColors.TextSecondary,
                                                modifier = Modifier.padding(bottom = 3.dp)
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = scoreBg
                                        ) {
                                            Text(
                                                text = scoreLabel,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Black,
                                                color = scoreColor
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Renda: ${CurrencyFormatter.formatCompactBrl(monthlyIncome)}/mês",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = StradaleColors.TextSecondary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { (creditScore / 1000f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(99.dp)),
                                    color = scoreColor,
                                    trackColor = Color(0xFFE2E8F0)
                                )
                            }
                        }
                    }

                    // 2. Partner Bank Selection
                    Text(
                        text = "1. ESCOLHA O BANCO PARCEIRO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                        color = StradaleColors.TextSecondary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        banks.forEachIndexed { idx, item ->
                            val selected = selectedBankIdx == idx
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = !isSubmittingToBank && approvedResult == null) {
                                        selectedBankIdx = idx
                                        rejectionReason = null
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) Color(0xFFECFDF5) else Color.White,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) Color(item.accentHex) else StradaleColors.Divider
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = StradaleColors.TextPrimary
                                        )
                                        Text(
                                            text = item.subtitle,
                                            fontSize = 10.5.sp,
                                            color = StradaleColors.TextSecondary
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(item.accentHex).copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = "+${item.closingBonus}% venda",
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(item.accentHex)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Down Payment & Installments Simulator
                    Text(
                        text = "2. CONDIÇÕES DO FINANCIAMENTO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                        color = StradaleColors.TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(20, 30, 50).forEach { pct ->
                            val active = downPaymentPct == pct
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = !isSubmittingToBank && approvedResult == null) {
                                        downPaymentPct = pct
                                        rejectionReason = null
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) StradaleColors.DeepEmerald else Color(0xFFF3F6F4),
                                border = BorderStroke(1.dp, if (active) StradaleColors.LimeNeon else StradaleColors.Divider)
                            ) {
                                Text(
                                    text = "Entrada $pct%",
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (active) StradaleColors.LimeNeon else StradaleColors.TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(24, 36, 48, 60).forEach { months ->
                            val active = installments == months
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = !isSubmittingToBank && approvedResult == null) {
                                        installments = months
                                        rejectionReason = null
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) StradaleColors.RacingGreen else Color(0xFFF3F6F4),
                                border = BorderStroke(1.dp, if (active) StradaleColors.RacingGreen else StradaleColors.Divider)
                            ) {
                                Text(
                                    text = "${months}×",
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (active) Color.White else StradaleColors.TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Live Simulation Summary
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = StradaleColors.DeepEmerald
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Entrada (${downPaymentPct}%)", fontSize = 11.sp, color = Color.White.copy(alpha = 0.72f))
                                Text(CurrencyFormatter.formatCompactBrl(downPaymentValue), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Parcela estimada", fontSize = 11.sp, color = Color.White.copy(alpha = 0.72f))
                                Text("${installments}× de ${CurrencyFormatter.formatFullBrl(monthlyPayment)}", fontSize = 13.sp, fontWeight = FontWeight.Black, color = StradaleColors.LimeNeon)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Retorno bancário (bônus p/ loja)", fontSize = 11.sp, color = Color.White.copy(alpha = 0.72f))
                                Text("+${CurrencyFormatter.formatCompactBrl(bankCommission)}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = StradaleColors.MintAccent)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Chance de aprovação no banco", fontSize = 11.sp, color = Color.White.copy(alpha = 0.72f))
                                Text("$approvalChance%", fontSize = 12.5.sp, fontWeight = FontWeight.Black, color = if (approvalChance >= 65) StradaleColors.LimeNeon else Color(0xFFFACC15))
                            }
                        }
                    }

                    if (rejectionReason != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFEF2F2),
                            border = BorderStroke(1.dp, StradaleColors.RejectRed.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = StradaleColors.RejectRed, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = rejectionReason!!,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF991B1B)
                                )
                            }
                        }
                    }

                    if (approvedResult != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFDCFCE7),
                            border = BorderStroke(1.5.dp, StradaleColors.AcceptGreen)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StradaleColors.AcceptGreen, modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "CRÉDITO APROVADO PELO BANCO!",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = StradaleColors.DeepEmerald
                                    )
                                    Text(
                                        text = "Pagamento garantido (0% calote) + ${CurrencyFormatter.formatCompactBrl(approvedResult!!.bankCommissionBrl)} de retorno bancário!",
                                        fontSize = 11.sp,
                                        color = Color(0xFF065F46)
                                    )
                                }
                            }
                        }
                    }
                }

                // Sticky Bottom Action Bar (always visible & never clipped)
                HorizontalDivider(color = StradaleColors.Divider, thickness = 1.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    if (approvedResult != null) {
                        Button(
                            onClick = { onApproved(approvedResult!!) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StradaleColors.AcceptGreen,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Aplicar Financiamento na Venda ✓", fontWeight = FontWeight.Black, fontSize = 13.5.sp)
                        }
                    } else {
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                isSubmittingToBank = true
                                rejectionReason = null
                                scope.launch {
                                    delay(950L)
                                    isSubmittingToBank = false
                                    val roll = Random.nextInt(1, 101)
                                    if (roll <= approvalChance) {
                                        approvedResult = BankFinancingApproval(
                                            bankName = bank.name,
                                            creditScore = creditScore,
                                            downPaymentPercent = downPaymentPct,
                                            installments = installments,
                                            monthlyPayment = monthlyPayment,
                                            closingBonusPercent = bank.closingBonus,
                                            bankCommissionBrl = bankCommission
                                        )
                                    } else {
                                        rejectionReason = "Ficha recusada pelo ${bank.name} (Score $creditScore). Tente aumentar a entrada para 50% ou enviar pelo Banco AutoCred."
                                    }
                                }
                            },
                            enabled = !isCheckingBureau && !isSubmittingToBank,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StradaleColors.RacingGreen,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = if (isSubmittingToBank) "Analisando ficha no banco..." else "Enviar Ficha para Análise",
                                fontWeight = FontWeight.Black,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
