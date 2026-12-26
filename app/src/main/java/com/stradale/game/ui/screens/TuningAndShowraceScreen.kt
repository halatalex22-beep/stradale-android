package com.stradale.game.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stradale.game.R
import com.stradale.game.data.CarCatalog
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.BodyType
import com.stradale.game.model.GameState
import com.stradale.game.model.OwnedCar
import com.stradale.game.model.ShowraceEvent
import com.stradale.game.model.TuningUpgrade
import com.stradale.game.ui.components.CarIllustration
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.util.CurrencyFormatter
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun LojaTuningTab(
    gameState: GameState,
    onTuneCar: (ownedCarId: String, upgrade: TuningUpgrade) -> Unit
) {
    val garageCars = gameState.ownedCars
    var selectedCarId by remember(garageCars) {
        mutableStateOf(garageCars.firstOrNull()?.instanceId)
    }
    val selectedCar = garageCars.firstOrNull { it.instanceId == selectedCarId } ?: garageCars.firstOrNull()

    if (selectedCar == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = StradaleColors.RacingGreen, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(10.dp))
                Text("Garagem vazia", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Compre um carro na aba Mercado para instalar Remap, Escape, Rodas, Kit Carbono e Turbo Pro!",
                    fontSize = 13.sp,
                    color = StradaleColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    val model = CarCatalog.findById(selectedCar.modelId)
    val baseHp = model?.horsepower ?: 120
    val currentHp = StradaleEngine.effectiveHorsepower(selectedCar, model)
    val stageLabel = StradaleEngine.tuningStageLabel(selectedCar)
    val powerScore = StradaleEngine.showracePowerScore(selectedCar, model)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Horizontal Car Selector
        item {
            Text(
                text = "ESCOLHA O CARRO PARA PREPARAR (${garageCars.size})",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp,
                color = StradaleColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                garageCars.forEach { car ->
                    val m = CarCatalog.findById(car.modelId)
                    val isSelected = car.instanceId == selectedCar.instanceId
                    val badge = StradaleEngine.tuningStageLabel(car)
                    Surface(
                        modifier = Modifier
                            .width(136.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedCarId = car.instanceId },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) StradaleColors.DeepEmerald else Color.White,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) StradaleColors.LimeNeon else StradaleColors.Divider
                        ),
                        shadowElevation = if (isSelected) 4.dp else 1.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(3.dp)) {
                                    CarIllustration(
                                        modelId = car.modelId,
                                        bodyType = m?.bodyType ?: BodyType.SEDA,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = m?.name ?: car.modelId,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else StradaleColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = badge ?: "${StradaleEngine.effectiveHorsepower(car, m)} cv · Stock",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) StradaleColors.LimeNeon else StradaleColors.RacingGreen
                            )
                        }
                    }
                }
            }
        }

        // Dyno Showcase Hero Card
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "OFICINA DE PREPARAÇÃO",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = StradaleColors.LimeNeon
                            )
                            Text(
                                text = model?.name ?: selectedCar.modelId,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = if (stageLabel != null) StradaleColors.LimeNeon else Color.White.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = stageLabel ?: "ORIGINAL",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Black,
                                color = if (stageLabel != null) StradaleColors.DeepEmerald else Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                            CarIllustration(
                                modelId = selectedCar.modelId,
                                bodyType = model?.bodyType ?: BodyType.SEDA,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DynoStatPill(
                            modifier = Modifier.weight(1f),
                            label = "POTÊNCIA",
                            value = if (currentHp > baseHp) "$currentHp cv (+${currentHp - baseHp})" else "$baseHp cv",
                            valueColor = StradaleColors.LimeNeon
                        )
                        DynoStatPill(
                            modifier = Modifier.weight(1f),
                            label = "AVALIAÇÃO",
                            value = CurrencyFormatter.formatCompactBrl(selectedCar.currentValuation),
                            valueColor = StradaleColors.MintAccent
                        )
                        DynoStatPill(
                            modifier = Modifier.weight(0.85f),
                            label = "SHOWRACE",
                            value = "$powerScore pts",
                            valueColor = Color.White
                        )
                    }
                }
            }
        }

        // 5 Tuning Upgrade Cards with custom multi-color automotive icons
        items(TuningUpgrade.entries) { upgrade ->
            val installed = upgrade.name in selectedCar.appliedUpgrades
            val cost = StradaleEngine.upgradeCost(selectedCar, upgrade)
            val canAfford = gameState.cash >= cost
            val (iconRes, badgeBg, accentBorder) = when (upgrade) {
                TuningUpgrade.STAGE_1_REMAP -> Triple(R.drawable.ic_tuning_ecu, Color(0xFFECFDF5), Color(0xFFA7F3D0))
                TuningUpgrade.EXHAUST_DOWNPIPE -> Triple(R.drawable.ic_tuning_exhaust, Color(0xFFFFF7ED), Color(0xFFFED7AA))
                TuningUpgrade.WHEELS_SUSPENSION -> Triple(R.drawable.ic_tuning_wheel, Color(0xFFF1F5F9), Color(0xFFCBD5E1))
                TuningUpgrade.CARBON_AERO -> Triple(R.drawable.ic_tuning_aero, Color(0xFFFAF5FF), Color(0xFFE9D5FF))
                TuningUpgrade.TURBO_PRO -> Triple(R.drawable.ic_tuning_turbo, Color(0xFFFEF2F2), Color(0xFFFECACA))
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(
                    width = if (installed) 1.5.dp else 1.dp,
                    color = if (installed) StradaleColors.AcceptGreen else StradaleColors.Divider
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = badgeBg,
                        border = BorderStroke(1.dp, accentBorder),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = iconRes),
                                contentDescription = upgrade.title,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = upgrade.title,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = StradaleColors.TextPrimary
                        )
                        Text(
                            text = "${upgrade.effectSummary} · +${upgrade.showraceBonus} pts",
                            fontSize = 11.5.sp,
                            color = StradaleColors.TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (installed) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFDCFCE7)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StradaleColors.AcceptGreen, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ativo", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = StradaleColors.DeepEmerald)
                            }
                        }
                    } else {
                        Button(
                            onClick = { onTuneCar(selectedCar.instanceId, upgrade) },
                            enabled = canAfford,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StradaleColors.RacingGreen)
                        ) {
                            Text(
                                text = CurrencyFormatter.formatCompactBrl(cost),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LojaShowraceTab(
    gameState: GameState,
    onCompleteShowrace: (event: ShowraceEvent, won: Boolean) -> Unit
) {
    val garageCars = gameState.ownedCars
    var selectedCarId by remember(garageCars) {
        mutableStateOf(
            garageCars.maxByOrNull { StradaleEngine.showracePowerScore(it, CarCatalog.findById(it.modelId)) }?.instanceId
        )
    }
    var activeRaceEvent by remember { mutableStateOf<ShowraceEvent?>(null) }

    val selectedCar = garageCars.firstOrNull { it.instanceId == selectedCarId } ?: garageCars.firstOrNull()

    if (selectedCar == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.Flag, contentDescription = null, tint = StradaleColors.RacingGreen, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(10.dp))
                Text("Sem carros para correr", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Compre um carro na aba Mercado e prepare-o no Tuning para disputar eventos Showrace!",
                    fontSize = 13.sp,
                    color = StradaleColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    val selectedModel = CarCatalog.findById(selectedCar.modelId)
    val myPower = StradaleEngine.showracePowerScore(selectedCar, selectedModel)
    val myHp = StradaleEngine.effectiveHorsepower(selectedCar, selectedModel)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Showrace Arena Header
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
                        .background(Brush.horizontalGradient(listOf(Color(0xFF022119), Color(0xFF064E3B))))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ARENA SHOWRACE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                                color = StradaleColors.LimeNeon
                            )
                            Text(
                                text = "Corridas & Arrancadas",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = "Prepare seu carro no Tuning e vença rivais por prêmios!",
                                fontSize = 11.5.sp,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = StradaleColors.LimeNeon.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, StradaleColors.LimeNeon.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("${gameState.showraceWins}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = StradaleColors.LimeNeon)
                                Text("Vitórias", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Car picker strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        garageCars.forEach { car ->
                            val m = CarCatalog.findById(car.modelId)
                            val score = StradaleEngine.showracePowerScore(car, m)
                            val active = car.instanceId == selectedCar.instanceId
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedCarId = car.instanceId },
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) Color.White else Color.White.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, if (active) StradaleColors.LimeNeon else Color.White.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CarIllustration(
                                        modelId = car.modelId,
                                        bodyType = m?.bodyType ?: BodyType.SEDA,
                                        modifier = Modifier.size(width = 46.dp, height = 26.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = m?.name ?: car.modelId,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (active) StradaleColors.DeepEmerald else Color.White,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "$score pts · ${StradaleEngine.effectiveHorsepower(car, m)} cv",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (active) StradaleColors.RacingGreen else StradaleColors.LimeNeon
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4 Showrace Events
        items(CarCatalog.showraceEvents, key = { it.id }) { event ->
            val canAfford = gameState.cash >= event.entryFee
            val accent = Color(event.accentColorHex)
            val (oddsLabel, oddsColor) = when {
                myPower >= event.targetPowerScore + 40 -> "Favorito" to StradaleColors.AcceptGreen
                myPower >= event.targetPowerScore - 25 -> "Equilibrado" to Color(0xFFD97706)
                else -> "Difícil (Faça Tuning)" to StradaleColors.RejectRed
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, StradaleColors.Divider),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(15.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = event.category,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = oddsColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = oddsLabel,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = oddsColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = event.title, fontSize = 16.sp, fontWeight = FontWeight.Black, color = StradaleColors.TextPrimary)
                    Text(
                        text = "${event.trackName} · Rival: ${event.rivalCarName} (${event.targetPowerScore} pts)",
                        fontSize = 11.5.sp,
                        color = StradaleColors.TextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RewardMiniPill(text = "+${CurrencyFormatter.formatCompactBrl(event.cashReward)}", bg = Color(0xFFDCFCE7), fg = StradaleColors.RacingGreen)
                        RewardMiniPill(text = "+${event.pistonsReward} Pistões", bg = Color(0xFFFEF3C7), fg = Color(0xFFB45309))
                        RewardMiniPill(text = "+${event.trophiesReward} 🏆", bg = Color(0xFFE0F2FE), fg = Color(0xFF0369A1))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Inscrição", fontSize = 10.sp, color = StradaleColors.TextSecondary)
                            Text(
                                text = if (event.entryFee == 0L) "GRÁTIS" else CurrencyFormatter.formatCompactBrl(event.entryFee),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (event.entryFee == 0L) StradaleColors.AcceptGreen else StradaleColors.TextPrimary
                            )
                        }
                        Button(
                            onClick = { activeRaceEvent = event },
                            enabled = canAfford,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StradaleColors.DeepEmerald)
                        ) {
                            Icon(Icons.Rounded.Flag, contentDescription = null, tint = StradaleColors.LimeNeon, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("CORRER AGORA", fontWeight = FontWeight.Black, fontSize = 12.5.sp, color = StradaleColors.LimeNeon)
                        }
                    }
                }
            }
        }
    }

    if (activeRaceEvent != null) {
        ShowraceLiveDialog(
            event = activeRaceEvent!!,
            car = selectedCar,
            carName = selectedModel?.name ?: selectedCar.modelId,
            carBodyType = selectedModel?.bodyType ?: BodyType.ESPORTIVO,
            myPowerScore = myPower,
            myHorsepower = myHp,
            onFinish = { won ->
                val finished = activeRaceEvent!!
                activeRaceEvent = null
                onCompleteShowrace(finished, won)
            }
        )
    }
}

@Composable
private fun ShowraceLiveDialog(
    event: ShowraceEvent,
    car: OwnedCar,
    carName: String,
    carBodyType: BodyType,
    myPowerScore: Int,
    myHorsepower: Int,
    onFinish: (Boolean) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var playerProgress by remember { mutableFloatStateOf(0f) }
    var rivalProgress by remember { mutableFloatStateOf(0f) }
    var speedKmh by remember { mutableIntStateOf(0) }
    var nitroUsed by remember { mutableStateOf(false) }
    var raceFinished by remember { mutableStateOf(false) }
    var playerWon by remember { mutableStateOf(false) }

    LaunchedEffect(event.id) {
        val powerRatio = (myPowerScore.toFloat() / event.targetPowerScore.coerceAtLeast(100).toFloat()).coerceIn(0.65f, 1.45f)
        val totalTicks = 48
        for (tick in 1..totalTicks) {
            delay(65L)
            val nitroFactor = if (nitroUsed) 1.18f else 1.0f
            val playerStep = (0.021f * powerRatio * nitroFactor) * (0.88f + Random.nextFloat() * 0.24f)
            val rivalStep = 0.021f * (0.90f + Random.nextFloat() * 0.20f)
            playerProgress = (playerProgress + playerStep).coerceAtMost(1f)
            rivalProgress = (rivalProgress + rivalStep).coerceAtMost(1f)
            val maxSpeed = (170 + myHorsepower / 3 + if (nitroUsed) 38 else 0).coerceAtMost(385)
            speedKmh = (maxSpeed * playerProgress.coerceAtLeast(0.15f)).toInt()
            if (playerProgress >= 1f || rivalProgress >= 1f) {
                playerWon = playerProgress >= rivalProgress
                raceFinished = true
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                break
            }
        }
        if (!raceFinished) {
            playerWon = playerProgress >= rivalProgress
            raceFinished = true
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val animPlayer by animateFloatAsState(targetValue = playerProgress, label = "playerRace")
    val animRival by animateFloatAsState(targetValue = rivalProgress, label = "rivalRace")

    Dialog(
        onDismissRequest = { if (raceFinished) onFinish(playerWon) },
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = StradaleColors.DeepEmerald),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = event.title.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    color = StradaleColors.LimeNeon
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (!raceFinished) "$speedKmh km/h" else if (playerWon) "🏆 1º LUGAR — VITÓRIA!" else "2º LUGAR — RIVAL VENCEU",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = if (!raceFinished || playerWon) Color.White else Color(0xFFFCA5A5),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Car Preview
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                        CarIllustration(
                            modelId = car.modelId,
                            bodyType = carBodyType,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Player Track Bar
                RaceLaneBar(
                    label = "Você · $carName",
                    progress = animPlayer,
                    barColor = StradaleColors.LimeNeon
                )
                Spacer(modifier = Modifier.height(10.dp))
                // Rival Track Bar
                RaceLaneBar(
                    label = "${event.rivalName} · ${event.rivalCarName}",
                    progress = animRival,
                    barColor = Color(0xFFF87171)
                )

                Spacer(modifier = Modifier.height(18.dp))

                if (!raceFinished) {
                    Button(
                        onClick = {
                            if (!nitroUsed) {
                                nitroUsed = true
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        },
                        enabled = !nitroUsed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (nitroUsed) Color.White.copy(alpha = 0.14f) else Color(0xFFF59E0B),
                            contentColor = if (nitroUsed) Color.White else StradaleColors.DeepEmerald
                        )
                    ) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (nitroUsed) "NITRO ATIVADO!" else "ATIVAR NITRO (+18% VELOCIDADE)",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.5.sp
                        )
                    }
                } else {
                    if (playerWon) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, StradaleColors.LimeNeon.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Text("+${CurrencyFormatter.formatCompactBrl(event.cashReward)}", fontWeight = FontWeight.Black, color = StradaleColors.MintAccent, fontSize = 13.sp)
                                Text("+${event.pistonsReward} Pistões", fontWeight = FontWeight.Black, color = StradaleColors.LimeNeon, fontSize = 13.sp)
                                Text("+${event.trophiesReward} 🏆", fontWeight = FontWeight.Black, color = Color(0xFFFACC15), fontSize = 13.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                    Button(
                        onClick = { onFinish(playerWon) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StradaleColors.LimeNeon,
                            contentColor = StradaleColors.DeepEmerald
                        )
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (playerWon) "Resgatar Prêmio" else "Voltar para a Arena",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RaceLaneBar(label: String, progress: Float, barColor: Color) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text = "${(progress * 100).toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = barColor)
        }
        Spacer(modifier = Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(Color.White.copy(alpha = 0.14f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0.03f, 1f))
                    .height(10.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(barColor)
            )
        }
    }
}

@Composable
private fun DynoStatPill(modifier: Modifier = Modifier, label: String, value: String, valueColor: Color) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)) {
            Text(text = label, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.65f))
            Text(text = value, fontSize = 11.5.sp, fontWeight = FontWeight.Black, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun RewardMiniPill(text: String, bg: Color, fg: Color) {
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = fg
        )
    }
}
