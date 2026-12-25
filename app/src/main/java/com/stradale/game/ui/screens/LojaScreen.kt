package com.stradale.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stradale.game.data.CarCatalog
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.BoostType
import com.stradale.game.model.GameState
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.util.CurrencyFormatter

@Composable
fun LojaScreen(
    gameState: GameState,
    onHireEmployee: (String) -> Unit,
    onBuyBoost: (BoostType) -> Unit,
    onUpdateStoreName: (String) -> Unit,
    onResetProgress: () -> Unit
) {
    var showRenameDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val patrimonio = StradaleEngine.calculatePatrimonio(gameState)
    val level = StradaleEngine.calculatePlayerLevel(gameState.totalSales)
    val salesNext = StradaleEngine.salesNeededForNextLevel(gameState.totalSales)
    val passivePerMin = StradaleEngine.employeePassiveIncomePerMinute(gameState)
    val employeeBonus = StradaleEngine.employeeClosingBonus(gameState)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Store Header & Patrimonio Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = StradaleColors.DeepEmerald)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "NÍVEL $level" + if (salesNext != null) " · Faltam $salesNext vendas" else " · NÍVEL MÁXIMO",
                                style = MaterialTheme.typography.labelSmall,
                                color = StradaleColors.LimeNeon
                            )
                            Text(
                                text = gameState.playerStoreName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                        }
                        IconButton(onClick = { showRenameDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Renomear loja", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Patrimônio Total", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                    Text(
                        text = CurrencyFormatter.formatFullBrl(patrimonio),
                        style = MaterialTheme.typography.headlineLarge,
                        color = StradaleColors.MintAccent
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    PatrimonioChart(
                        history = gameState.patrimonioHistory,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                    )
                }
            }
        }

        // KPI Summary Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(
                    modifier = Modifier.weight(1f),
                    label = "Vendas",
                    value = "${gameState.totalSales}"
                )
                KpiCard(
                    modifier = Modifier.weight(1f),
                    label = "Lucro Total",
                    value = CurrencyFormatter.formatCompactBrl(gameState.totalProfit)
                )
                KpiCard(
                    modifier = Modifier.weight(1f),
                    label = "Bônus Equipe",
                    value = "+$employeeBonus%"
                )
            }
        }

        // Funcionários Section
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Groups, contentDescription = null, tint = StradaleColors.RacingGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Funcionários", style = MaterialTheme.typography.titleLarge, color = StradaleColors.TextPrimary)
                    Text(
                        text = if (passivePerMin > 0L) {
                            "Renda automática: +${CurrencyFormatter.formatCompactBrl(passivePerMin)}/ciclo"
                        } else {
                            "Contrate equipe para gerar renda automática e aumentar a chance de venda"
                        },
                        fontSize = 12.sp,
                        color = StradaleColors.TextSecondary
                    )
                }
            }
        }

        items(CarCatalog.employees, key = { it.id }) { emp ->
            val hired = emp.id in gameState.hiredEmployeeIds
            val canAfford = gameState.cash >= emp.hireCost

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, if (hired) StradaleColors.MintAccent else StradaleColors.Divider)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(emp.name, style = MaterialTheme.typography.titleMedium, color = StradaleColors.TextPrimary)
                        Text(emp.role, fontSize = 12.sp, color = StradaleColors.TextSecondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "+${CurrencyFormatter.formatCompactBrl(emp.passiveCashPerMinute)}/ciclo · +${emp.closingBonusPercent}% fechamento",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StradaleColors.RacingGreen
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (hired) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFD1FAE5)
                        ) {
                            Text(
                                text = "CONTRATADO",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                color = Color(0xFF047857),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    } else {
                        Button(
                            onClick = { onHireEmployee(emp.id) },
                            enabled = canAfford,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StradaleColors.RacingGreen)
                        ) {
                            Text(CurrencyFormatter.formatCompactBrl(emp.hireCost), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Boosts & Pistões Shop
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Build, contentDescription = null, tint = StradaleColors.RacingGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Oficina & Pacotes (Pistões)", style = MaterialTheme.typography.titleLarge, color = StradaleColors.TextPrimary)
                    Text(
                        text = "Saldo atual: ${CurrencyFormatter.formatNumber(gameState.pistons)} Pistões",
                        fontSize = 12.sp,
                        color = StradaleColors.TextSecondary
                    )
                }
            }
        }

        items(BoostType.entries) { boost ->
            val canAfford = gameState.pistons >= boost.pistonsCost
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, StradaleColors.Divider)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(boost.title, style = MaterialTheme.typography.titleMedium, color = StradaleColors.TextPrimary)
                        Text(boost.description, fontSize = 12.sp, color = StradaleColors.TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onBuyBoost(boost) },
                        enabled = canAfford,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StradaleColors.DeepEmerald,
                            contentColor = StradaleColors.LimeNeon
                        )
                    ) {
                        Text("${boost.pistonsCost} ⚙", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Recent Sales
        if (gameState.recentSales.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Últimas Vendas", style = MaterialTheme.typography.titleLarge, color = StradaleColors.TextPrimary)
            }
            items(gameState.recentSales.take(6), key = { it.id }) { sale ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, StradaleColors.Divider)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sale.carName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Cliente: ${sale.customerName}", fontSize = 12.sp, color = StradaleColors.TextSecondary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = CurrencyFormatter.formatCompactBrl(sale.salePrice),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Lucro: ${CurrencyFormatter.formatCompactBrl(sale.profit)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (sale.profit >= 0) StradaleColors.AcceptGreen else StradaleColors.RejectRed
                            )
                        }
                    }
                }
            }
        }

        // Reset Button
        item {
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = { showResetConfirm = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, StradaleColors.RejectRed.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = StradaleColors.RejectRed)
            ) {
                Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reiniciar progresso da loja", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showRenameDialog) {
        var nameInput by remember { mutableStateOf(gameState.playerStoreName) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Nome da sua loja") },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    singleLine = true,
                    label = { Text("Nome exibido no Ranking") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateStoreName(nameInput)
                    showRenameDialog = false
                }) {
                    Text("Salvar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reiniciar jogo?") },
            text = { Text("Seu caixa, carros, funcionários e vendas voltarão ao pacote inicial (R$ 125 mil + 6 carros).") },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    onResetProgress()
                }) {
                    Text("Reiniciar", color = StradaleColors.RejectRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun KpiCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, StradaleColors.Divider)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, fontSize = 11.sp, color = StradaleColors.TextSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = StradaleColors.TextPrimary)
        }
    }
}

@Composable
private fun PatrimonioChart(
    history: List<Long>,
    modifier: Modifier = Modifier
) {
    val points = if (history.size >= 2) history else listOf(448_000L, 454_000L)
    Canvas(modifier = modifier) {
        val minVal = points.min().toDouble()
        val maxVal = points.max().toDouble()
        val range = (maxVal - minVal).coerceAtLeast(10_000.0)
        val stepX = size.width / (points.size - 1).coerceAtLeast(1)

        val linePath = Path()
        val fillPath = Path()

        points.forEachIndexed { idx, value ->
            val x = idx * stepX
            val normalized = ((value - minVal) / range).toFloat()
            val y = size.height - (normalized * (size.height * 0.78f)) - size.height * 0.11f
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, size.height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                listOf(StradaleColors.MintAccent.copy(alpha = 0.35f), Color.Transparent)
            )
        )
        drawPath(
            path = linePath,
            color = StradaleColors.MintAccent,
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )
        val lastNorm = ((points.last() - minVal) / range).toFloat()
        val lastY = size.height - (lastNorm * (size.height * 0.78f)) - size.height * 0.11f
        drawCircle(color = StradaleColors.LimeNeon, radius = 8f, center = Offset(size.width, lastY))
    }
}
