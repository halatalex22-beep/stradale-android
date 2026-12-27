package com.stradale.game.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.stradale.game.R
import com.stradale.game.data.CarCatalog
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.BodyType
import com.stradale.game.model.BoostType
import com.stradale.game.model.Employee
import com.stradale.game.model.GameState
import com.stradale.game.model.RealMoneyProduct
import com.stradale.game.model.SaleRecord
import com.stradale.game.model.ShowraceEvent
import com.stradale.game.model.TuningUpgrade
import com.stradale.game.ui.components.CarIllustration
import com.stradale.game.ui.components.CustomerAvatar
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.util.CurrencyFormatter

@Composable
fun LojaScreen(
    gameState: GameState,
    onHireEmployee: (String) -> Unit,
    onBuyBoost: (BoostType) -> Unit,
    onCompleteRealMoneyPurchase: (RealMoneyProduct, String) -> Unit,
    onActivateCarPass: (payWithPistons: Boolean) -> Unit,
    onClaimCarPassReward: (tierNumber: Int, isVip: Boolean) -> Unit,
    onClaimDailyMission: (String) -> Unit,
    onCollectHoldingCash: () -> Unit,
    onBuyOrUpgradeBusiness: (String) -> Unit,
    onTuneCar: (ownedCarId: String, upgrade: TuningUpgrade) -> Unit,
    onCompleteShowrace: (event: ShowraceEvent, won: Boolean) -> Unit,
    onUpdateStoreName: (String) -> Unit,
    @Suppress("UNUSED_PARAMETER") onResetProgress: () -> Unit
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var showRenameDialog by remember { mutableStateOf(false) }

    val patrimonio = StradaleEngine.calculatePatrimonio(gameState)
    val level = StradaleEngine.calculatePlayerLevel(gameState.totalSales)
    val salesNext = StradaleEngine.salesNeededForNextLevel(gameState.totalSales)
    val passivePerMin = StradaleEngine.employeePassiveIncomePerMinute(gameState)
    val employeeBonus = StradaleEngine.employeeClosingBonus(gameState)
    val firstHist = gameState.patrimonioHistory.firstOrNull()?.coerceAtLeast(1L) ?: patrimonio
    val growthPct = (((patrimonio - firstHist).toDouble() / firstHist.toDouble()) * 100.0).toInt()
    val ownedBizCount = gameState.ownedBusinesses.count { it.value > 0 }
    val unclaimedPass = StradaleEngine.unclaimedPassRewardsCount(gameState)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StradaleColors.Background)
    ) {
        // Scrollable Segmented Sub-Tab Bar (Painel / Pass / Shop / Empresas / Tuning / Showrace / Equipe)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            val passTabLabel = when {
                unclaimedPass > 0 -> "Pass ($unclaimedPass)"
                gameState.hasCarPass -> "Pass · VIP"
                else -> "Pass"
            }
            val tabs = listOf(
                "Painel",
                passTabLabel,
                "Shop",
                "Empresas ($ownedBizCount/5)",
                "Tuning",
                "Showrace",
                "Equipe (${gameState.hiredEmployeeIds.size}/4)"
            )
            tabs.forEachIndexed { idx, label ->
                val active = selectedSubTab == idx
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { selectedSubTab = idx },
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) StradaleColors.DeepEmerald else Color.White,
                    border = BorderStroke(1.dp, if (active) StradaleColors.LimeNeon else StradaleColors.Divider),
                    shadowElevation = if (active) 3.dp else 1.dp
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (active) StradaleColors.LimeNeon else StradaleColors.TextPrimary,
                        maxLines = 1
                    )
                }
            }
        }

        when (selectedSubTab) {
            0 -> LojaOverviewTab(
                gameState = gameState,
                patrimonio = patrimonio,
                level = level,
                salesNext = salesNext,
                passivePerMin = passivePerMin,
                employeeBonus = employeeBonus,
                growthPct = growthPct,
                onRenameClick = { showRenameDialog = true },
                onClaimDailyMission = onClaimDailyMission,
                onCollectHoldingCash = onCollectHoldingCash
            )
            1 -> LojaCarPassTab(
                gameState = gameState,
                onActivateCarPassPistons = { onActivateCarPass(true) },
                onCompleteRealMoneyPurchase = onCompleteRealMoneyPurchase,
                onClaimPassReward = onClaimCarPassReward
            )
            2 -> LojaOficinaTab(
                gameState = gameState,
                onBuyBoost = onBuyBoost,
                onCompleteRealMoneyPurchase = onCompleteRealMoneyPurchase
            )
            3 -> LojaEmpresasTab(
                gameState = gameState,
                onBuyOrUpgradeBusiness = onBuyOrUpgradeBusiness
            )
            4 -> LojaTuningTab(
                gameState = gameState,
                onTuneCar = onTuneCar
            )
            5 -> LojaShowraceTab(
                gameState = gameState,
                onCompleteShowrace = onCompleteShowrace
            )
            else -> LojaEquipeTab(
                gameState = gameState,
                passivePerMin = passivePerMin,
                employeeBonus = employeeBonus,
                onHireEmployee = onHireEmployee
            )
        }
    }

    if (showRenameDialog) {
        var nameInput by remember { mutableStateOf(gameState.playerStoreName) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Nome da Concessionária", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it.take(28) },
                    singleLine = true,
                    label = { Text("Nome da loja") },
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateStoreName(nameInput)
                        showRenameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StradaleColors.RacingGreen)
                ) {
                    Text("Salvar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun LojaOverviewTab(
    gameState: GameState,
    patrimonio: Long,
    level: Int,
    salesNext: Int?,
    passivePerMin: Long,
    employeeBonus: Int,
    growthPct: Int,
    onRenameClick: () -> Unit,
    onClaimDailyMission: (String) -> Unit,
    onCollectHoldingCash: () -> Unit
) {
    var selectedSaleReceipt by remember { mutableStateOf<SaleRecord?>(null) }
    val dealershipTier = StradaleEngine.dealershipTier(gameState)
    val missions = StradaleEngine.dailyMissions(gameState)
    val showcaseCars = remember(gameState.ownedCars) {
        gameState.ownedCars
            .sortedByDescending { it.currentValuation }
            .distinctBy { it.modelId }
            .take(3)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Holding Revenue Ready to Collect Banner
        if (gameState.pendingHoldingCash > 0L) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onCollectHoldingCash),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(Color(0xFF064E3B), Color(0xFF047857))))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.shop_3d_cash_case),
                            contentDescription = "Faturamento",
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("FATURAMENTO PRONTO · HOLDING", fontSize = 9.5.sp, fontWeight = FontWeight.Black, color = StradaleColors.LimeNeon)
                            Text(
                                text = "+${CurrencyFormatter.formatCompactBrl(gameState.pendingHoldingCash)} acumulados",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = StradaleColors.LimeNeon
                        ) {
                            Text(
                                text = "Coletar",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = StradaleColors.DeepEmerald
                            )
                        }
                    }
                }
            }
        }

        // Evolução Visual da Concessionária & Vitrine em Destaque
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(dealershipTier.gradientTopHex), Color(dealershipTier.gradientBottomHex))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color(dealershipTier.accentHex).copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, Color(dealershipTier.accentHex).copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "SEDE NÍVEL ${dealershipTier.tierNumber}/4 · ${dealershipTier.title.uppercase()}",
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(dealershipTier.accentHex)
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = dealershipTier.subtitle,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        if (dealershipTier.nextTierSales != null) {
                            Text(
                                text = "${gameState.totalSales}/${dealershipTier.nextTierSales} vendas",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(dealershipTier.accentHex)
                            )
                        }
                    }

                    if (showcaseCars.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "VITRINE DA CONCESSIONÁRIA",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            showcaseCars.forEach { car ->
                                val model = CarCatalog.findById(car.modelId)
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White
                                ) {
                                    Column(
                                        modifier = Modifier.padding(6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        CarIllustration(
                                            modelId = car.modelId,
                                            bodyType = model?.bodyType ?: BodyType.ESPORTIVO,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(44.dp)
                                        )
                                        Text(
                                            text = model?.name ?: "Carro",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = StradaleColors.TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = CurrencyFormatter.formatCompactBrl(car.currentValuation),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = StradaleColors.RacingGreen
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Hero Patrimônio & Dealership Growth Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color(0xFF03261E), StradaleColors.RacingGreen)))
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = StradaleColors.LimeNeon.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, StradaleColors.LimeNeon.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "NÍVEL $level" + if (salesNext != null) " · Faltam $salesNext vendas" else " · MÁXIMO",
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StradaleColors.LimeNeon
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = gameState.playerStoreName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.12f)
                        ) {
                            IconButton(onClick = onRenameClick, modifier = Modifier.size(38.dp)) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Renomear", tint = StradaleColors.LimeNeon, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("PATRIMÔNIO TOTAL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.65f))
                            Text(
                                text = CurrencyFormatter.formatCompactBrl(patrimonio),
                                fontWeight = FontWeight.Black,
                                fontSize = 26.sp,
                                color = Color.White
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = StradaleColors.MintAccent.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, StradaleColors.MintAccent.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = StradaleColors.MintAccent, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${if (growthPct >= 0) "+" else ""}$growthPct%",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = StradaleColors.MintAccent
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    PatrimonioSparklineChart(
                        history = gameState.patrimonioHistory,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                    )
                }
            }
        }

        // Rich KPI Tiles Row (strictly equal height)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RichKpiCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    iconRes = R.drawable.ic_stradale_trophy,
                    badgeBg = Color(0xFFFEF3C7),
                    label = "Vendas",
                    value = "${gameState.totalSales}",
                    subValue = "Nível $level",
                    valueColor = StradaleColors.TextPrimary
                )
                RichKpiCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    iconRes = R.drawable.ic_stradale_cash,
                    badgeBg = Color(0xFFDCFCE7),
                    label = "Lucro Total",
                    value = CurrencyFormatter.formatCompactBrl(gameState.totalProfit),
                    subValue = "${gameState.showraceWins} vitórias",
                    valueColor = StradaleColors.AcceptGreen
                )
                RichKpiCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    iconRes = R.drawable.ic_stradale_patrimonio,
                    badgeBg = Color(0xFFE0F2FE),
                    label = "Equipe",
                    value = "+$employeeBonus%",
                    subValue = if (passivePerMin > 0L) "${CurrencyFormatter.formatCompactBrl(passivePerMin)}/m" else "Sem renda/m",
                    valueColor = StradaleColors.RacingGreen
                )
            }
        }

        // Missões Diárias (XP do Pass + Pistões)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFEF3C7),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(19.dp))
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Missões & Metas de XP", style = MaterialTheme.typography.titleLarge, color = StradaleColors.TextPrimary)
                    Text("Complete objetivos para subir o Car Pass e ganhar Pistões", fontSize = 11.5.sp, color = StradaleColors.TextSecondary)
                }
            }
        }

        items(missions, key = { it.id }) { mission ->
            val ready = !mission.isClaimed && mission.currentProgress >= mission.targetProgress
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(
                    width = if (ready) 1.5.dp else 1.dp,
                    color = if (ready) StradaleColors.AcceptGreen else StradaleColors.Divider
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (ready) 3.dp else 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = mission.title,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = StradaleColors.TextPrimary
                            )
                            Text(
                                text = "${mission.currentProgress}/${mission.targetProgress}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = if (ready || mission.isClaimed) StradaleColors.AcceptGreen else StradaleColors.RacingGreen
                            )
                        }
                        Text(
                            text = mission.description,
                            fontSize = 11.sp,
                            color = StradaleColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "+${mission.passXpReward} XP Pass · +${mission.pistonsReward} Pistões",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFB45309)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    when {
                        mission.isClaimed -> {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFDCFCE7)
                            ) {
                                Text(
                                    text = "Feito ✓",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = StradaleColors.AcceptGreen
                                )
                            }
                        }
                        ready -> {
                            Button(
                                onClick = { onClaimDailyMission(mission.id) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StradaleColors.AcceptGreen,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Resgatar", fontWeight = FontWeight.Black, fontSize = 11.5.sp)
                            }
                        }
                        else -> {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFF1F5F9)
                            ) {
                                Text(
                                    text = "${((mission.currentProgress * 100) / mission.targetProgress.coerceAtLeast(1))}%",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StradaleColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Sales Section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StradaleColors.RacingGreen.copy(alpha = 0.12f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = StradaleColors.RacingGreen, modifier = Modifier.size(19.dp))
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Últimas Vendas", style = MaterialTheme.typography.titleLarge, color = StradaleColors.TextPrimary)
                    Text("Toque em qualquer venda para ver o comprovante", fontSize = 11.5.sp, color = StradaleColors.TextSecondary)
                }
            }
        }

        if (gameState.recentSales.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, StradaleColors.Divider)
                ) {
                    Text(
                        text = "Nenhuma venda registrada ainda. Feche negociações na aba Vendas para ver seu histórico aqui!",
                        modifier = Modifier.padding(18.dp),
                        fontSize = 13.sp,
                        color = StradaleColors.TextSecondary
                    )
                }
            }
        } else {
            items(gameState.recentSales, key = { it.id }) { sale ->
                RecentSaleRichCard(
                    sale = sale,
                    onClick = { selectedSaleReceipt = sale }
                )
            }
        }
    }

    selectedSaleReceipt?.let { sale ->
        SaleReceiptDetailDialog(
            sale = sale,
            storeName = gameState.playerStoreName,
            onDismiss = { selectedSaleReceipt = null }
        )
    }
}

@Composable
private fun LojaEquipeTab(
    gameState: GameState,
    passivePerMin: Long,
    employeeBonus: Int,
    onHireEmployee: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Team Summary Dark Banner
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = StradaleColors.DeepEmerald,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = StradaleColors.LimeNeon.copy(alpha = 0.16f),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Groups, contentDescription = null, tint = StradaleColors.LimeNeon, modifier = Modifier.size(26.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sua Equipe (${gameState.hiredEmployeeIds.size}/${CarCatalog.employees.size})",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Renda passiva: ${CurrencyFormatter.formatCompactBrl(passivePerMin)}/ciclo · +$employeeBonus% fechamento",
                            fontSize = 11.5.sp,
                            color = StradaleColors.MintAccent
                        )
                    }
                }
            }
        }

        items(CarCatalog.employees, key = { it.id }) { emp ->
            EmployeeRichCard(
                employee = emp,
                hired = emp.id in gameState.hiredEmployeeIds,
                canAfford = gameState.cash >= emp.hireCost,
                onHire = { onHireEmployee(emp.id) }
            )
        }
    }
}

@Composable
private fun LojaOficinaTab(
    gameState: GameState,
    onBuyBoost: (BoostType) -> Unit,
    onCompleteRealMoneyPurchase: (RealMoneyProduct, String) -> Unit
) {
    var shopMode by remember { mutableIntStateOf(0) } // 0 = Loja VIP (R$ Real), 1 = Com Pistões
    var checkoutProduct by remember { mutableStateOf<RealMoneyProduct?>(null) }

    val crate = BoostType.MYSTERY_CRATE
    val canAffordCrate = gameState.pistons >= crate.pistonsCost
    val regularPacks = listOf(
        BoostType.IPVA_PACK,
        BoostType.SUPER_LUCRO_PACK,
        BoostType.UNDO_PACK,
        BoostType.CASH_PACK
    )
    val realCrate = RealMoneyProduct.MYSTERY_CRATE_REAL
    val realPacks = listOf(
        RealMoneyProduct.PISTONS_500,
        RealMoneyProduct.PISTONS_2000,
        RealMoneyProduct.CAPITAL_1M,
        RealMoneyProduct.VIP_COMBO,
        RealMoneyProduct.MAGNATA_PACK
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Pistões Balance & Boost Inventory Banner
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = StradaleColors.DeepEmerald,
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.shop_3d_pistons_pack),
                                contentDescription = "Pistões",
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("SEU SALDO NA LOJA", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.65f))
                                Text(
                                    text = "${CurrencyFormatter.formatNumber(gameState.pistons)} Pistões",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 20.sp,
                                    color = StradaleColors.LimeNeon
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, StradaleColors.LimeNeon.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "PIX · Play Store",
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = StradaleColors.LimeNeon
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InventoryMiniPill(Modifier.weight(1f), "IPVA Pago", "${gameState.ipvaCount}×")
                        InventoryMiniPill(Modifier.weight(1f), "Super Lucro", "${gameState.superLucroCount}×")
                        InventoryMiniPill(Modifier.weight(1f), "Voltar", "${gameState.undoCount}×")
                    }
                }
            }
        }

        // Currency Switcher: Loja VIP (R$ Real) vs Com Pistões
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { shopMode = 0 },
                    shape = RoundedCornerShape(14.dp),
                    color = if (shopMode == 0) StradaleColors.DeepEmerald else Color.White,
                    border = BorderStroke(1.5.dp, if (shopMode == 0) StradaleColors.LimeNeon else StradaleColors.Divider),
                    shadowElevation = if (shopMode == 0) 3.dp else 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 11.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_stradale_cash),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Loja VIP (R$)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (shopMode == 0) StradaleColors.LimeNeon else StradaleColors.TextPrimary
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { shopMode = 1 },
                    shape = RoundedCornerShape(14.dp),
                    color = if (shopMode == 1) StradaleColors.DeepEmerald else Color.White,
                    border = BorderStroke(1.5.dp, if (shopMode == 1) StradaleColors.LimeNeon else StradaleColors.Divider),
                    shadowElevation = if (shopMode == 1) 3.dp else 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 11.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_stradale_piston),
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Com Pistões",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (shopMode == 1) StradaleColors.LimeNeon else StradaleColors.TextPrimary
                        )
                    }
                }
            }
        }

        if (shopMode == 0) {
            // Featured Mystery Car Crate (Real Money BRL)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(Color(0xFF064E3B), Color(0xFF0F766E))))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.shop_3d_crate),
                                contentDescription = realCrate.title,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = StradaleColors.LimeNeon
                                ) {
                                    Text(
                                        text = realCrate.tagText,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = StradaleColors.DeepEmerald
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = realCrate.title,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = realCrate.description,
                                    fontSize = 11.5.sp,
                                    color = Color.White.copy(alpha = 0.84f)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { checkoutProduct = realCrate },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StradaleColors.LimeNeon,
                                    contentColor = StradaleColors.DeepEmerald
                                )
                            ) {
                                Text(
                                    text = realCrate.priceLabel,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            // Real Money Packs (R$ 4,90 .. R$ 39,90)
            items(realPacks) { product ->
                val iconRes = when (product) {
                    RealMoneyProduct.PISTONS_500 -> R.drawable.shop_3d_pistons_pack
                    RealMoneyProduct.PISTONS_2000 -> R.drawable.shop_3d_pistons_mega
                    RealMoneyProduct.CAPITAL_1M -> R.drawable.shop_3d_cash_case
                    RealMoneyProduct.VIP_COMBO -> R.drawable.shop_3d_vip_crown
                    RealMoneyProduct.MAGNATA_PACK -> R.drawable.shop_3d_pistons_mega
                    RealMoneyProduct.MYSTERY_CRATE_REAL -> R.drawable.shop_3d_crate
                    RealMoneyProduct.CAR_PASS_VIP -> R.drawable.shop_3d_vip_crown
                }
                RealMoneyProductCard(
                    product = product,
                    iconRes = iconRes,
                    onBuy = { checkoutProduct = product }
                )
            }
        } else {
            // Featured Mystery Car Crate Card (Pay with Pistons)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(Color(0xFF064E3B), Color(0xFF0F766E))))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.shop_3d_crate),
                                contentDescription = crate.title,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = StradaleColors.LimeNeon
                                ) {
                                    Text(
                                        text = "DESTAQUE · SORTEIO",
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = StradaleColors.DeepEmerald
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = crate.title,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = crate.description,
                                    fontSize = 11.5.sp,
                                    color = Color.White.copy(alpha = 0.84f)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onBuyBoost(crate) },
                                enabled = canAffordCrate,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StradaleColors.LimeNeon,
                                    contentColor = StradaleColors.DeepEmerald,
                                    disabledContainerColor = Color.White.copy(alpha = 0.16f),
                                    disabledContentColor = Color.White.copy(alpha = 0.72f)
                                )
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_stradale_piston),
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${crate.pistonsCost}", fontWeight = FontWeight.Black, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // Regular Boost & Cash Pack Cards with Glossy 3D Icons
            items(regularPacks) { boost ->
                val (iconRes, badgeBg, tagText) = when (boost) {
                    BoostType.IPVA_PACK -> Triple(R.drawable.shop_3d_ipva, Color(0xFFDCFCE7), "+15% FECHAMENTO")
                    BoostType.SUPER_LUCRO_PACK -> Triple(R.drawable.shop_3d_super_lucro, Color(0xFFFEF3C7), "LUCRO 1,5×")
                    BoostType.UNDO_PACK -> Triple(R.drawable.shop_3d_undo, Color(0xFFDBEAFE), "10× RECUPERAR")
                    BoostType.CASH_PACK -> Triple(R.drawable.shop_3d_cash_case, Color(0xFFD1FAE5), "+R$ 150 MIL")
                    BoostType.MYSTERY_CRATE -> Triple(R.drawable.shop_3d_crate, Color(0xFFFEF3C7), "CARRO SURPRESA")
                }
                BoostRichCard(
                    boost = boost,
                    iconRes = iconRes,
                    badgeBg = badgeBg,
                    tagText = tagText,
                    canAfford = gameState.pistons >= boost.pistonsCost,
                    onBuy = { onBuyBoost(boost) }
                )
            }
        }
    }

    checkoutProduct?.let { selected ->
        RealMoneyCheckoutDialog(
            product = selected,
            onDismiss = { checkoutProduct = null },
            onConfirm = { method ->
                checkoutProduct = null
                onCompleteRealMoneyPurchase(selected, method)
            }
        )
    }
}

@Composable
private fun LojaEmpresasTab(
    gameState: GameState,
    onBuyOrUpgradeBusiness: (String) -> Unit
) {
    val grossPerCycle = StradaleEngine.totalBusinessGrossPerCycle(gameState)
    val expensePerCycle = StradaleEngine.totalBusinessExpensesPerCycle(gameState)
    val netPerCycle = StradaleEngine.totalBusinessNetPerCycle(gameState)
    val holdingValue = StradaleEngine.totalBusinessValuation(gameState)
    val marginPct = if (grossPerCycle > 0L) ((netPerCycle.toDouble() / grossPerCycle.toDouble()) * 100.0).toInt() else 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Holding DRE / Faturamento Dashboard Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color(0xFF03261E), StradaleColors.RacingGreen)))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "DRE · HOLDING AUTOMOTIVA",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                color = StradaleColors.LimeNeon
                            )
                            Text(
                                text = "Faturamento & Empresas",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = StradaleColors.LimeNeon.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, StradaleColors.LimeNeon.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "Margem $marginPct%",
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = StradaleColors.LimeNeon
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DreMetricTile(
                            modifier = Modifier.weight(1f),
                            label = "FATURAMENTO",
                            value = "+${CurrencyFormatter.formatCompactBrl(grossPerCycle)}/m",
                            valueColor = Color.White
                        )
                        DreMetricTile(
                            modifier = Modifier.weight(1f),
                            label = "DESPESAS",
                            value = "-${CurrencyFormatter.formatCompactBrl(expensePerCycle)}/m",
                            valueColor = Color(0xFFFCA5A5)
                        )
                        DreMetricTile(
                            modifier = Modifier.weight(1f),
                            label = "LUCRO LÍQUIDO",
                            value = "+${CurrencyFormatter.formatCompactBrl(netPerCycle)}/m",
                            valueColor = StradaleColors.LimeNeon
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Faturamento em vendas: ${CurrencyFormatter.formatCompactBrl(gameState.totalRevenue)}",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.78f),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Ativos: ${CurrencyFormatter.formatCompactBrl(holdingValue)}",
                            fontSize = 11.sp,
                            color = StradaleColors.MintAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // 5 Automotive Companies (clean badge-free icons)
        items(CarCatalog.businesses, key = { it.id }) { biz ->
            val level = gameState.ownedBusinesses[biz.id] ?: 0
            val isMax = level >= biz.maxLevel
            val cost = StradaleEngine.businessUpgradeCost(biz, level)
            val canAfford = gameState.cash >= cost
            val netUnit = biz.grossRevenuePerCycle - biz.operatingExpensePerCycle
            val iconRes = when (biz.id) {
                "biz_detailing" -> R.drawable.ic_biz_detailing
                "biz_despachante" -> R.drawable.ic_biz_despachante
                "biz_oficina" -> R.drawable.ic_biz_oficina
                "biz_locadora" -> R.drawable.ic_biz_locadora
                else -> R.drawable.ic_biz_financeira
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(
                    width = if (level > 0) 1.5.dp else 1.dp,
                    color = if (level > 0) StradaleColors.AcceptGreen else StradaleColors.Divider
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = iconRes),
                            contentDescription = biz.name,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = biz.sector,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = StradaleColors.RacingGreen
                                )
                                if (level > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = StradaleColors.DeepEmerald
                                    ) {
                                        Text(
                                            text = "NV $level/${biz.maxLevel}",
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            color = StradaleColors.LimeNeon
                                        )
                                    }
                                }
                            }
                            Text(
                                text = biz.name,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = StradaleColors.TextPrimary
                            )
                            Text(
                                text = biz.description,
                                fontSize = 11.5.sp,
                                color = StradaleColors.TextSecondary,
                                maxLines = 2
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            val activeMult = if (level > 0) level else 1
                            Text(
                                text = "Lucro: +${CurrencyFormatter.formatCompactBrl(netUnit * activeMult)}/ciclo" +
                                    if (biz.closingBonusPercent > 0) " · +${biz.closingBonusPercent}% venda" else "",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = StradaleColors.AcceptGreen
                            )
                            Text(
                                text = "Bruto: ${CurrencyFormatter.formatCompactBrl(biz.grossRevenuePerCycle * activeMult)} · Desp: -${CurrencyFormatter.formatCompactBrl(biz.operatingExpensePerCycle * activeMult)}",
                                fontSize = 10.sp,
                                color = StradaleColors.TextSecondary
                            )
                        }

                        if (isMax) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFDCFCE7)
                            ) {
                                Text(
                                    text = "Nível Máx ✓",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = StradaleColors.DeepEmerald
                                )
                            }
                        } else {
                            Button(
                                onClick = { onBuyOrUpgradeBusiness(biz.id) },
                                enabled = canAfford,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = StradaleColors.RacingGreen)
                            ) {
                                Text(
                                    text = if (level == 0) "Abrir · ${CurrencyFormatter.formatCompactBrl(cost)}" else "Nv ${level + 1} · ${CurrencyFormatter.formatCompactBrl(cost)}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DreMetricTile(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    valueColor: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)) {
            Text(text = label, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.65f))
            Text(
                text = value,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Black,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RichKpiCard(
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int,
    @Suppress("UNUSED_PARAMETER") badgeBg: Color,
    label: String,
    value: String,
    valueColor: Color,
    subValue: String? = null
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, StradaleColors.Divider),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = label, fontSize = 11.sp, color = StradaleColors.TextSecondary, fontWeight = FontWeight.Medium)
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subValue != null) {
                Text(text = subValue, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StradaleColors.AcceptGreen)
            }
        }
    }
}

@Composable
private fun EmployeeRichCard(
    employee: Employee,
    hired: Boolean,
    canAfford: Boolean,
    onHire: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            width = if (hired) 1.5.dp else 1.dp,
            color = if (hired) StradaleColors.AcceptGreen else StradaleColors.Divider
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CustomerAvatar(
                customerName = employee.name,
                accentColorHex = if (hired) 0xFF047857 else 0xFF334155,
                size = 54.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = employee.name,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = StradaleColors.TextPrimary
                )
                Text(
                    text = employee.role,
                    fontSize = 12.sp,
                    color = StradaleColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFECFDF5)
                    ) {
                        Text(
                            text = "+${CurrencyFormatter.formatCompactBrl(employee.passiveCashPerMinute)}/ciclo",
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = StradaleColors.RacingGreen
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFEF3C7)
                    ) {
                        Text(
                            text = "+${employee.closingBonusPercent}% venda",
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB45309)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (hired) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFDCFCE7)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StradaleColors.AcceptGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ativo", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = StradaleColors.DeepEmerald)
                    }
                }
            } else {
                Button(
                    onClick = onHire,
                    enabled = canAfford,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StradaleColors.RacingGreen)
                ) {
                    Text(
                        text = CurrencyFormatter.formatCompactBrl(employee.hireCost),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun BoostRichCard(
    boost: BoostType,
    @DrawableRes iconRes: Int,
    @Suppress("UNUSED_PARAMETER") badgeBg: Color,
    tagText: String,
    canAfford: Boolean,
    onBuy: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, StradaleColors.Divider),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = boost.title,
                modifier = Modifier.size(58.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tagText,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp,
                    color = StradaleColors.RacingGreen
                )
                Text(
                    text = boost.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp,
                    color = StradaleColors.TextPrimary
                )
                Text(
                    text = boost.description,
                    fontSize = 11.5.sp,
                    color = StradaleColors.TextSecondary,
                    maxLines = 2
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onBuy,
                enabled = canAfford,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StradaleColors.DeepEmerald,
                    contentColor = StradaleColors.LimeNeon,
                    disabledContainerColor = Color(0xFFE5ECE9),
                    disabledContentColor = Color(0xFF6B7C75)
                )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_stradale_piston),
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text("${boost.pistonsCost}", fontWeight = FontWeight.Black, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun RealMoneyProductCard(
    product: RealMoneyProduct,
    @DrawableRes iconRes: Int,
    onBuy: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, StradaleColors.Divider),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = product.title,
                modifier = Modifier.size(58.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.tagText,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp,
                    color = StradaleColors.RacingGreen
                )
                Text(
                    text = product.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp,
                    color = StradaleColors.TextPrimary
                )
                Text(
                    text = product.description,
                    fontSize = 11.5.sp,
                    color = StradaleColors.TextSecondary,
                    maxLines = 2
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onBuy,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StradaleColors.RacingGreen,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = product.priceLabel,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.5.sp
                )
            }
        }
    }
}

@Composable
internal fun RealMoneyCheckoutDialog(
    product: RealMoneyProduct,
    onDismiss: () -> Unit,
    onConfirm: (paymentMethod: String) -> Unit
) {
    var selectedMethod by remember { mutableStateOf("PIX") }
    val methods = listOf("PIX", "Google Play", "Cartão")
    val iconRes = when (product) {
        RealMoneyProduct.PISTONS_500 -> R.drawable.shop_3d_pistons_pack
        RealMoneyProduct.PISTONS_2000 -> R.drawable.shop_3d_pistons_mega
        RealMoneyProduct.CAPITAL_1M -> R.drawable.shop_3d_cash_case
        RealMoneyProduct.VIP_COMBO -> R.drawable.shop_3d_vip_crown
        RealMoneyProduct.MAGNATA_PACK -> R.drawable.shop_3d_pistons_mega
        RealMoneyProduct.MYSTERY_CRATE_REAL -> R.drawable.shop_3d_crate
        RealMoneyProduct.CAR_PASS_VIP -> R.drawable.shop_3d_vip_crown
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = product.title,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "STRADALE STORE · CHECKOUT",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp,
                        color = StradaleColors.RacingGreen
                    )
                    Text(
                        text = product.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = StradaleColors.TextPrimary
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF3F8F5),
                    border = BorderStroke(1.dp, StradaleColors.Divider)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "VOCÊ RECEBE IMEDIATAMENTE",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StradaleColors.TextSecondary
                        )
                        Text(
                            text = product.rewardSummary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StradaleColors.DeepEmerald
                        )
                        Text(
                            text = "SKU: ${product.skuId}",
                            fontSize = 10.sp,
                            color = StradaleColors.TextSecondary
                        )
                    }
                }

                Text(
                    text = "Forma de pagamento",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = StradaleColors.TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    methods.forEach { method ->
                        val active = selectedMethod == method
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedMethod = method },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) StradaleColors.DeepEmerald else Color(0xFFF3F6F4),
                            border = BorderStroke(1.dp, if (active) StradaleColors.LimeNeon else StradaleColors.Divider)
                        ) {
                            Text(
                                text = method,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) StradaleColors.LimeNeon else StradaleColors.TextPrimary,
                                maxLines = 1,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFEF3C7)
                ) {
                    Text(
                        text = "Ambiente de teste (APK direto): nenhuma cobrança real será feita no seu cartão ou PIX.",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        fontSize = 10.5.sp,
                        color = Color(0xFF92400E)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedMethod) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StradaleColors.RacingGreen,
                    contentColor = Color.White
                )
            ) {
                Text("Pagar ${product.priceLabel}", fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = StradaleColors.TextSecondary)
            }
        }
    )
}

@Composable
private fun RecentSaleRichCard(
    sale: SaleRecord,
    onClick: () -> Unit
) {
    val model = remember(sale.carName) {
        CarCatalog.cars.firstOrNull { it.name == sale.carName }
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, StradaleColors.Divider),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE6ECE9)),
                modifier = Modifier.size(width = 68.dp, height = 44.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(3.dp)) {
                    CarIllustration(
                        modelId = model?.id ?: "audi_a3_sportback_16",
                        bodyType = model?.bodyType ?: BodyType.HATCH,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sale.carName,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    color = StradaleColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Cliente: ${sale.customerName}",
                    fontSize = 11.5.sp,
                    color = StradaleColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (sale.usedIpva || sale.usedSuperLucro) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        if (sale.usedIpva) {
                            Icon(Icons.Rounded.Verified, contentDescription = "IPVA", tint = StradaleColors.AcceptGreen, modifier = Modifier.size(13.dp))
                        }
                        if (sale.usedSuperLucro) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = "1,5x", tint = Color(0xFFD97706), modifier = Modifier.size(13.dp))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = CurrencyFormatter.formatCompactBrl(sale.salePrice),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    color = StradaleColors.TextPrimary
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (sale.profit >= 0) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
                ) {
                    Text(
                        text = "${if (sale.profit >= 0) "+" else ""}${CurrencyFormatter.formatCompactBrl(sale.profit)}",
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (sale.profit >= 0) StradaleColors.AcceptGreen else StradaleColors.RejectRed
                    )
                }
            }
        }
    }
}

@Composable
private fun SaleReceiptDetailDialog(
    sale: SaleRecord,
    storeName: String,
    onDismiss: () -> Unit
) {
    val model = remember(sale.carName) {
        CarCatalog.cars.firstOrNull { it.name == sale.carName }
    }
    val estimatedCost = (sale.salePrice - sale.profit).coerceAtLeast(0L)
    val marginPct = if (estimatedCost > 0L) {
        ((sale.profit.toDouble() / estimatedCost.toDouble()) * 100.0)
    } else 0.0
    val formattedDate = remember(sale.timestampMillis) {
        if (sale.timestampMillis > 0L) {
            java.text.SimpleDateFormat("dd/MM/yyyy · HH:mm", java.util.Locale("pt", "BR"))
                .format(java.util.Date(sale.timestampMillis))
        } else {
            "Venda registrada"
        }
    }
    val nfCode = remember(sale.id) { "NF #STR-${sale.id.take(6).uppercase()}" }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Column {
                // Dark Receipt Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF03261E), StradaleColors.RacingGreen)))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "COMPROVANTE DE VENDA · $nfCode",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp,
                                color = StradaleColors.LimeNeon
                            )
                            Text(
                                text = sale.carName,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$storeName · $formattedDate",
                                fontSize = 10.5.sp,
                                color = Color.White.copy(alpha = 0.74f)
                            )
                        }
                        if (model != null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(model.rarity.badgeBgHex)
                            ) {
                                Text(
                                    text = model.rarity.label.uppercase(),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(model.rarity.colorHex)
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Pure white Car Hero Stage
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, StradaleColors.Divider)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                            CarIllustration(
                                modelId = model?.id ?: "audi_a3_sportback_16",
                                bodyType = model?.bodyType ?: BodyType.HATCH,
                                contentDescription = sale.carName,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Buyer Info Row
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF6F9F8),
                        border = BorderStroke(1.dp, StradaleColors.Divider)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CustomerAvatar(
                                customerName = sale.customerName,
                                accentColorHex = 0xFF047857,
                                size = 38.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("COMPRADOR", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = StradaleColors.TextSecondary)
                                Text(sale.customerName, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = StradaleColors.TextPrimary)
                                if (model != null) {
                                    Text(
                                        text = "${model.year} · ${model.horsepower} cv · ${model.bodyType.label}",
                                        fontSize = 10.5.sp,
                                        color = StradaleColors.TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Financial Breakdown
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, StradaleColors.Divider)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Valor da venda", fontSize = 12.sp, color = StradaleColors.TextSecondary)
                                Text(CurrencyFormatter.formatFullBrl(sale.salePrice), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = StradaleColors.TextPrimary)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Custo de aquisição", fontSize = 12.sp, color = StradaleColors.TextSecondary)
                                Text(CurrencyFormatter.formatFullBrl(estimatedCost), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = StradaleColors.TextSecondary)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Margem sobre custo", fontSize = 12.sp, color = StradaleColors.TextSecondary)
                                Text(
                                    text = "${if (marginPct >= 0) "+" else ""}${String.format(java.util.Locale("pt", "BR"), "%.1f", marginPct)}%",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (marginPct >= 0) StradaleColors.AcceptGreen else StradaleColors.RejectRed
                                )
                            }
                            HorizontalDivider(color = StradaleColors.Divider, thickness = 1.dp)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Lucro líquido", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = StradaleColors.TextPrimary)
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (sale.profit >= 0) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
                                ) {
                                    Text(
                                        text = "${if (sale.profit >= 0) "+" else ""}${CurrencyFormatter.formatFullBrl(sale.profit)}",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (sale.profit >= 0) StradaleColors.AcceptGreen else StradaleColors.RejectRed
                                    )
                                }
                            }
                        }
                    }

                    // Boosts / Extras badges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (sale.usedIpva) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color(0xFFDCFCE7),
                                border = BorderStroke(1.dp, StradaleColors.AcceptGreen.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = StradaleColors.AcceptGreen, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("IPVA Pago ✓", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = StradaleColors.DeepEmerald)
                                }
                            }
                        }
                        if (sale.usedSuperLucro) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color(0xFFFEF3C7),
                                border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Super Lucro 1,5× ✓", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF92400E))
                                }
                            }
                        }
                        if (!sale.usedIpva && !sale.usedSuperLucro) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color(0xFFF1F5F9)
                            ) {
                                Text(
                                    text = "Venda padrão · Sem boosts",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StradaleColors.TextSecondary
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StradaleColors.DeepEmerald,
                            contentColor = StradaleColors.LimeNeon
                        )
                    ) {
                        Text("Fechar Comprovante", fontWeight = FontWeight.Black, fontSize = 13.5.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun InventoryMiniPill(modifier: Modifier = Modifier, label: String, count: String) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, fontSize = 9.5.sp, color = Color.White.copy(alpha = 0.72f))
            Text(text = count, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
    }
}

@Composable
private fun PatrimonioSparklineChart(
    history: List<Long>,
    modifier: Modifier = Modifier
) {
    val points = if (history.size >= 2) history else listOf(history.firstOrNull() ?: 1L, history.firstOrNull() ?: 1L)
    Canvas(modifier = modifier) {
        val minVal = points.minOrNull()?.toFloat() ?: 0f
        val maxVal = points.maxOrNull()?.toFloat() ?: 1f
        val range = (maxVal - minVal).coerceAtLeast(1f)
        val stepX = size.width / (points.size - 1).coerceAtLeast(1)

        val linePath = Path()
        val fillPath = Path()
        points.forEachIndexed { idx, value ->
            val x = idx * stepX
            val normalized = (value.toFloat() - minVal) / range
            val y = size.height - (normalized * (size.height * 0.78f)) - (size.height * 0.11f)
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
            if (idx == points.lastIndex) {
                fillPath.lineTo(x, size.height)
                fillPath.close()
            }
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(StradaleColors.LimeNeon.copy(alpha = 0.28f), Color.Transparent)
            )
        )
        drawPath(
            path = linePath,
            color = StradaleColors.LimeNeon,
            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
        )

        val lastX = (points.size - 1) * stepX
        val lastNorm = (points.last().toFloat() - minVal) / range
        val lastY = size.height - (lastNorm * (size.height * 0.78f)) - (size.height * 0.11f)
        drawCircle(color = StradaleColors.LimeNeon, radius = 7f, center = Offset(lastX, lastY))
        drawCircle(color = Color.White, radius = 3.5f, center = Offset(lastX, lastY))
    }
}
