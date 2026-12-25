package com.stradale.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stradale.game.R
import com.stradale.game.data.CarCatalog
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.GameState
import com.stradale.game.model.LeaderboardEntry
import com.stradale.game.ui.components.CustomerAvatar
import com.stradale.game.ui.components.StradaleSegmentedTabs
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.util.CurrencyFormatter

private data class LeagueTier(
    val name: String,
    val badgeBg: Color,
    val badgeText: Color
)

private fun leagueForPatrimonio(patrimonio: Long): LeagueTier = when {
    patrimonio >= 15_000_000L -> LeagueTier("Lendário", Color(0xFFFEF3C7), Color(0xFFB45309))
    patrimonio >= 5_000_000L -> LeagueTier("Diamante", Color(0xFFDBEAFE), Color(0xFF1D4ED8))
    patrimonio >= 1_500_000L -> LeagueTier("Ouro", Color(0xFFFEF9C3), Color(0xFFA16207))
    patrimonio >= 600_000L -> LeagueTier("Prata", Color(0xFFE2E8F0), Color(0xFF475569))
    else -> LeagueTier("Bronze", Color(0xFFFED7AA), Color(0xFF9A3412))
}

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
                // Refined Top 3 Podium Card with 3D Avatars & Gold/Silver/Bronze rings
                if (top3.size == 3) {
                    item {
                        Top3PodiumCard(first = top3[0], second = top3[1], third = top3[2])
                    }
                }

                // Player Rank Progress Card
                if (playerEntry != null) {
                    item {
                        PlayerPositionCard(player = playerEntry, nextAhead = nextAhead)
                    }
                }

                // Section label
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CLASSIFICAÇÃO GERAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = StradaleColors.TextSecondary,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "${leaderboard.size} lojas ativas",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StradaleColors.TextSecondary
                        )
                    }
                }

                // Remaining positions (#4+) with 3D Avatars & League badges
                items(rest, key = { "${it.rank}-${it.storeName}" }) { entry ->
                    val league = leagueForPatrimonio(entry.patrimonio)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (entry.isPlayer) StradaleColors.DeepEmerald else Color.White
                        ),
                        border = BorderStroke(
                            width = if (entry.isPlayer) 2.dp else 1.dp,
                            color = if (entry.isPlayer) StradaleColors.MintAccent else Color(0xFFE4EAE7)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (entry.isPlayer) 4.dp else 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Rank number
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(if (entry.isPlayer) StradaleColors.LimeNeon else Color(0xFFF1F5F3)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#${entry.rank}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.5.sp,
                                    color = if (entry.isPlayer) StradaleColors.DeepEmerald else StradaleColors.TextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))

                            // 3D Owner Avatar (or player's own photo/avatar)
                            if (entry.isPlayer) {
                                com.stradale.game.ui.components.PlayerAvatar(
                                    gender = gameState.playerGender,
                                    customPhotoPath = gameState.customPhotoPath,
                                    isVerified = !gameState.googleEmail.isNullOrBlank(),
                                    size = 38.dp,
                                    borderColor = StradaleColors.LimeNeon
                                )
                            } else {
                                CustomerAvatar(
                                    customerName = entry.ownerName,
                                    accentColorHex = 0xFF053B2E,
                                    size = 38.dp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = entry.storeName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (entry.isPlayer) Color.White else StradaleColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (entry.isPlayer) Color.White.copy(alpha = 0.14f) else league.badgeBg
                                    ) {
                                        Text(
                                            text = league.name,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (entry.isPlayer) StradaleColors.LimeNeon else league.badgeText
                                        )
                                    }
                                    Text(
                                        text = "${entry.salesCount} vendas",
                                        fontSize = 11.sp,
                                        color = if (entry.isPlayer) Color.White.copy(alpha = 0.72f) else StradaleColors.TextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = CurrencyFormatter.formatCompactBrl(entry.patrimonio),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (entry.isPlayer) StradaleColors.LimeNeon else StradaleColors.RacingGreen
                                )
                                Text(
                                    text = "patrimônio",
                                    fontSize = 9.5.sp,
                                    color = if (entry.isPlayer) Color.White.copy(alpha = 0.55f) else StradaleColors.TextSecondary
                                )
                            }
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
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = StradaleColors.DeepEmerald),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF022119), StradaleColors.RacingGreen)
                    )
                )
                .padding(horizontal = 12.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_stradale_trophy),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "PÓDIO DO BRASIL",
                        style = MaterialTheme.typography.labelSmall,
                        color = StradaleColors.LimeNeon,
                        letterSpacing = 1.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Color.White.copy(alpha = 0.10f)
                ) {
                    Text(
                        text = "TEMPORADA ATUAL",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = StradaleColors.MintAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                PodiumSpot(
                    modifier = Modifier.weight(1f),
                    entry = second,
                    medalColor = Color(0xFFCBD5E1),
                    medalHex = 0xFFCBD5E1,
                    avatarSize = 48.dp,
                    pedestalHeight = 42.dp,
                    isFirst = false
                )
                PodiumSpot(
                    modifier = Modifier.weight(1.12f),
                    entry = first,
                    medalColor = Color(0xFFFACC15),
                    medalHex = 0xFFFACC15,
                    avatarSize = 58.dp,
                    pedestalHeight = 56.dp,
                    isFirst = true
                )
                PodiumSpot(
                    modifier = Modifier.weight(1f),
                    entry = third,
                    medalColor = Color(0xFFD97706),
                    medalHex = 0xFFD97706,
                    avatarSize = 46.dp,
                    pedestalHeight = 34.dp,
                    isFirst = false
                )
            }
        }
    }
}

@Composable
private fun PodiumSpot(
    modifier: Modifier = Modifier,
    entry: LeaderboardEntry,
    medalColor: Color,
    medalHex: Long,
    avatarSize: Dp,
    pedestalHeight: Dp,
    isFirst: Boolean
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isFirst) {
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = "Líder",
                tint = Color(0xFFFACC15),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
        }

        // 3D Avatar with metallic ring + rank badge overlapping bottom
        Box(contentAlignment = Alignment.BottomCenter) {
            CustomerAvatar(
                customerName = entry.ownerName,
                accentColorHex = medalHex,
                size = avatarSize
            )
            Box(
                modifier = Modifier
                    .offset(y = 8.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(medalColor)
                    .border(1.5.dp, StradaleColors.DeepEmerald, RoundedCornerShape(99.dp))
                    .padding(horizontal = 7.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "#${entry.rank}",
                    fontWeight = FontWeight.Black,
                    fontSize = 10.sp,
                    color = Color(0xFF0F172A)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Full 2-line store name so "Autódromo Imports" never truncates!
        Text(
            text = entry.storeName,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = if (isFirst) 12.sp else 11.sp,
            lineHeight = 14.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = CurrencyFormatter.formatCompactBrl(entry.patrimonio),
            color = if (isFirst) StradaleColors.LimeNeon else StradaleColors.MintAccent,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (isFirst) 12.5.sp else 11.5.sp
        )

        Spacer(modifier = Modifier.height(7.dp))

        // Sleek pedestal bar with metallic top accent
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(pedestalHeight)
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            medalColor.copy(alpha = if (isFirst) 0.28f else 0.16f),
                            Color.White.copy(alpha = 0.05f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = medalColor.copy(alpha = if (isFirst) 0.45f else 0.22f),
                    shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${entry.salesCount} vendas",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.82f)
            )
        }
    }
}

@Composable
private fun PlayerPositionCard(
    player: LeaderboardEntry,
    nextAhead: LeaderboardEntry?
) {
    val league = leagueForPatrimonio(player.patrimonio)
    val gap = nextAhead?.let { (it.patrimonio - player.patrimonio).coerceAtLeast(0L) }
    val progress = if (nextAhead != null && nextAhead.patrimonio > 0L) {
        (player.patrimonio.toFloat() / nextAhead.patrimonio.toFloat()).coerceIn(0.06f, 0.99f)
    } else 1f

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, StradaleColors.MintAccent),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFECFDF5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MilitaryTech,
                            contentDescription = null,
                            tint = StradaleColors.RacingGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Sua posição: #${player.rank}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            color = StradaleColors.DeepEmerald
                        )
                        Text(
                            text = if (nextAhead != null && gap != null) {
                                "Faltam ${CurrencyFormatter.formatCompactBrl(gap)} p/ passar ${nextAhead.storeName}"
                            } else {
                                "Você lidera o ranking geral do Stradale!"
                            },
                            fontSize = 11.5.sp,
                            color = StradaleColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = league.badgeBg
                ) {
                    Text(
                        text = league.name,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = league.badgeText
                    )
                }
            }

            if (nextAhead != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xFFE6EFEA))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(7.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(StradaleColors.RacingGreen, StradaleColors.MintAccent)
                                )
                            )
                    )
                }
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
