package com.stradale.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stradale.game.data.CarCatalog
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.GameState
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.util.CurrencyFormatter

@Composable
fun RankingScreen(
    gameState: GameState,
    initialSubTab: Int = 0,
    onClaimTrophyStage: (Int) -> Unit
) {
    var selectedSubTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab) }
    val leaderboard = remember(gameState) { StradaleEngine.buildLeaderboard(gameState) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = Color.White,
            contentColor = StradaleColors.RacingGreen,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedSubTab]),
                    color = StradaleColors.RacingGreen
                )
            }
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text("Ranking Geral", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text("Pista de Prêmios", fontWeight = FontWeight.Bold) }
            )
        }

        if (selectedSubTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(leaderboard, key = { "${it.rank}-${it.storeName}" }) { entry ->
                    val medalColor = when (entry.rank) {
                        1 -> Color(0xFFF59E0B)
                        2 -> Color(0xFF94A3B8)
                        3 -> Color(0xFFB45309)
                        else -> StradaleColors.CardSurface
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (entry.isPlayer) StradaleColors.DeepEmerald else Color.White
                        ),
                        border = BorderStroke(
                            width = if (entry.isPlayer) 2.dp else 1.dp,
                            color = if (entry.isPlayer) StradaleColors.MintAccent else StradaleColors.Divider
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (entry.isPlayer) StradaleColors.LimeNeon else medalColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#${entry.rank}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    color = if (entry.isPlayer || entry.rank <= 3) Color(0xFF0F172A) else StradaleColors.TextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.storeName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (entry.isPlayer) Color.White else StradaleColors.TextPrimary
                                )
                                Text(
                                    text = "${entry.ownerName} · ${entry.salesCount} vendas",
                                    fontSize = 12.sp,
                                    color = if (entry.isPlayer) Color.White.copy(alpha = 0.72f) else StradaleColors.TextSecondary
                                )
                            }
                            Text(
                                text = CurrencyFormatter.formatCompactBrl(entry.patrimonio),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (entry.isPlayer) StradaleColors.LimeNeon else StradaleColors.RacingGreen
                            )
                        }
                    }
                }
            }
        } else {
            TrophyRoadContent(
                gameState = gameState,
                onClaimTrophyStage = onClaimTrophyStage
            )
        }
    }
}

@Composable
fun TrophyRoadContent(
    gameState: GameState,
    onClaimTrophyStage: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = StradaleColors.DeepEmerald)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = StradaleColors.LimeNeon,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Pistas Interlagos & Le Mans",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "${gameState.totalSales} vendas concluídas · ${gameState.trophies} 🏆 troféus",
                            fontSize = 13.sp,
                            color = StradaleColors.MintAccent
                        )
                    }
                }
            }
        }

        items(CarCatalog.trophyRoadStages, key = { it.stage }) { stage ->
            val claimed = stage.stage in gameState.claimedTrophyStages
            val unlocked = gameState.totalSales >= stage.requiredSales
            val bonusCarName = stage.rewardCarModelId?.let { CarCatalog.findById(it)?.name }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(
                    1.dp,
                    when {
                        claimed -> StradaleColors.MintAccent
                        unlocked -> StradaleColors.GoldBadge
                        else -> StradaleColors.Divider
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ETAPA ${stage.stage} · ${stage.requiredSales} VENDAS",
                            style = MaterialTheme.typography.labelSmall,
                            color = StradaleColors.RacingGreen
                        )
                        Text(stage.title, style = MaterialTheme.typography.titleMedium, color = StradaleColors.TextPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                        val rewards = buildList {
                            if (stage.cashReward > 0) add(CurrencyFormatter.formatCompactBrl(stage.cashReward))
                            if (stage.pistonsReward > 0) add("${CurrencyFormatter.formatNumber(stage.pistonsReward)} Pistões")
                            if (bonusCarName != null) add("🚗 $bonusCarName")
                        }.joinToString(" + ")
                        Text(rewards, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = StradaleColors.TextSecondary)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    when {
                        claimed -> {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Resgatado",
                                tint = StradaleColors.AcceptGreen,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        unlocked -> {
                            Button(
                                onClick = { onClaimTrophyStage(stage.stage) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StradaleColors.LimeNeon,
                                    contentColor = StradaleColors.DeepEmerald
                                )
                            ) {
                                Text("Resgatar", fontWeight = FontWeight.Black)
                            }
                        }
                        else -> {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = StradaleColors.CardSurface
                            ) {
                                Text(
                                    text = "${gameState.totalSales}/${stage.requiredSales}",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = StradaleColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
