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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stradale.game.data.CarCatalog
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.GameState
import com.stradale.game.model.LeaderboardEntry
import com.stradale.game.ui.components.StradaleSegmentedTabs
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
        StradaleSegmentedTabs(
            tabs = listOf("Ranking Geral", "Pista de Prêmios"),
            selectedIndex = selectedSubTab,
            onSelect = { selectedSubTab = it }
        )

        if (selectedSubTab == 0) {
            val top3 = leaderboard.take(3)
            val rest = leaderboard.drop(3)
            val playerEntry = leaderboard.firstOrNull { it.isPlayer }
            val nextAhead = playerEntry?.let { pe -> leaderboard.firstOrNull { it.rank == pe.rank - 1 } }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Top 3 Podium Card
                if (top3.size == 3) {
                    item {
                        Top3PodiumCard(first = top3[0], second = top3[1], third = top3[2])
                    }
                }

                // Pinned Player Rank Summary
                if (playerEntry != null) {
                    item {
                        PlayerPositionCard(player = playerEntry, nextAhead = nextAhead)
                    }
                }

                // Remaining positions (#4+)
                items(rest, key = { "${it.rank}-${it.storeName}" }) { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (entry.isPlayer) StradaleColors.DeepEmerald else Color.White
                        ),
                        border = BorderStroke(
                            width = if (entry.isPlayer) 2.dp else 1.dp,
                            color = if (entry.isPlayer) StradaleColors.MintAccent else Color(0xFFE4EAE7)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (entry.isPlayer) StradaleColors.LimeNeon else Color(0xFFF1F5F3)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#${entry.rank}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    color = if (entry.isPlayer) StradaleColors.DeepEmerald else StradaleColors.TextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.storeName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (entry.isPlayer) Color.White else StradaleColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
private fun Top3PodiumCard(
    first: LeaderboardEntry,
    second: LeaderboardEntry,
    third: LeaderboardEntry
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = StradaleColors.DeepEmerald),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF042D24), StradaleColors.DeepEmerald)
                    )
                )
                .padding(horizontal = 14.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = StradaleColors.LimeNeon,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "TOP 3 CONCESSIONÁRIAS DO BRASIL",
                    style = MaterialTheme.typography.labelSmall,
                    color = StradaleColors.LimeNeon,
                    letterSpacing = 0.8.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                PodiumColumn(
                    modifier = Modifier.weight(1f),
                    entry = second,
                    medalColor = Color(0xFFCBD5E1),
                    pillarHeight = 54.dp
                )
                PodiumColumn(
                    modifier = Modifier.weight(1.1f),
                    entry = first,
                    medalColor = Color(0xFFFACC15),
                    pillarHeight = 72.dp
                )
                PodiumColumn(
                    modifier = Modifier.weight(1f),
                    entry = third,
                    medalColor = Color(0xFFD97706),
                    pillarHeight = 44.dp
                )
            }
        }
    }
}

@Composable
private fun PodiumColumn(
    modifier: Modifier = Modifier,
    entry: LeaderboardEntry,
    medalColor: Color,
    pillarHeight: Dp
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(medalColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "#${entry.rank}",
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                color = Color(0xFF0F172A)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = entry.storeName,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = CurrencyFormatter.formatCompactBrl(entry.patrimonio),
            color = StradaleColors.MintAccent,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(pillarHeight)
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(Color.White.copy(alpha = if (entry.rank == 1) 0.16f else 0.09f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${entry.salesCount} vendas",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun PlayerPositionCard(
    player: LeaderboardEntry,
    nextAhead: LeaderboardEntry?
) {
    val gap = nextAhead?.let { (it.patrimonio - player.patrimonio).coerceAtLeast(0L) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFECFDF5),
        border = BorderStroke(1.5.dp, StradaleColors.MintAccent)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.MilitaryTech,
                contentDescription = null,
                tint = StradaleColors.RacingGreen,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sua posição atual: #${player.rank}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = StradaleColors.DeepEmerald
                )
                Text(
                    text = if (nextAhead != null && gap != null) {
                        "Faltam ${CurrencyFormatter.formatCompactBrl(gap)} para passar ${nextAhead.storeName}"
                    } else {
                        "Você lidera o ranking geral do Stradale!"
                    },
                    fontSize = 11.5.sp,
                    color = StradaleColors.RacingGreen
                )
            }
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
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = StradaleColors.DeepEmerald)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = StradaleColors.LimeNeon,
                        modifier = Modifier.size(36.dp)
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
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(
                    1.dp,
                    when {
                        claimed -> StradaleColors.MintAccent
                        unlocked -> StradaleColors.GoldBadge
                        else -> Color(0xFFE4EAE7)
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
                        Text(stage.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = StradaleColors.TextPrimary)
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
                                imageVector = Icons.Rounded.CheckCircle,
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
                                color = Color(0xFFF1F5F3)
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
