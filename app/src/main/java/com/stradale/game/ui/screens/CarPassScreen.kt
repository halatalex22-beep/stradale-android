package com.stradale.game.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stradale.game.R
import com.stradale.game.data.CarCatalog
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.BodyType
import com.stradale.game.model.CarPassReward
import com.stradale.game.model.CarPassTier
import com.stradale.game.model.GameState
import com.stradale.game.model.RealMoneyProduct
import com.stradale.game.ui.components.CarIllustration
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.util.CurrencyFormatter

@Composable
fun LojaCarPassTab(
    gameState: GameState,
    onActivateCarPassPistons: () -> Unit,
    onCompleteRealMoneyPurchase: (RealMoneyProduct, String) -> Unit,
    onClaimPassReward: (tierNumber: Int, isVip: Boolean) -> Unit
) {
    var showVipCheckout by remember { mutableStateOf(false) }

    val xp = StradaleEngine.calculatePassXp(gameState)
    val level = StradaleEngine.calculatePassLevel(xp)
    val tiers = StradaleEngine.carPassTiers
    val nextTier = tiers.firstOrNull { xp < it.requiredXp }
    val prevXp = tiers.lastOrNull { xp >= it.requiredXp }?.requiredXp ?: 0
    val progressFraction = if (nextTier == null) {
        1f
    } else {
        ((xp - prevXp).toFloat() / (nextTier.requiredXp - prevXp).coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Season Pass Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1A1205), Color(0xFF3F2B08), Color(0xFF03261E))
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
                                color = Color(0xFFFACC15)
                            ) {
                                Text(
                                    text = if (gameState.hasCarPass) "STRADALE CAR PASS · VIP ATIVO ✓" else "TEMPORADA 1 · CAR PASS",
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF1C1917)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Nível $level de ${tiers.size}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = if (nextTier != null) {
                                    "${CurrencyFormatter.formatNumber(xp)} / ${CurrencyFormatter.formatNumber(nextTier.requiredXp)} XP para Nível ${nextTier.level}"
                                } else {
                                    "Temporada completa! ${CurrencyFormatter.formatNumber(xp)} XP"
                                },
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFFDE68A)
                            )
                        }
                        Image(
                            painter = painterResource(id = R.drawable.shop_3d_vip_crown),
                            contentDescription = "VIP",
                            modifier = Modifier.size(54.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = Color(0xFFFACC15),
                        trackColor = Color.White.copy(alpha = 0.16f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Ganhe XP: Venda (+100) · Vitória Showrace (+150) · Empresa (+80)",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.72f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Final Tier Spotlight (Ferrari Purosangue)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "RECOMPENSA NÍVEL 50",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFB45309)
                                )
                                Text(
                                    text = "Ferrari Purosangue",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = StradaleColors.TextPrimary
                                )
                                Text(
                                    text = "Grátis Nv 50: Porsche 911 GT3\nVIP Nv 50: Purosangue + 2.500 Pistões",
                                    fontSize = 10.sp,
                                    color = StradaleColors.TextSecondary,
                                    lineHeight = 13.sp
                                )
                            }
                            CarIllustration(
                                modelId = "ferrari_purosangue",
                                bodyType = BodyType.SUV,
                                contentDescription = "Ferrari Purosangue",
                                modifier = Modifier.size(width = 112.dp, height = 74.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (gameState.hasCarPass) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = StradaleColors.LimeNeon.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, StradaleColors.LimeNeon)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 9.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StradaleColors.LimeNeon, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Trilha VIP Desbloqueada! Resgate seus prêmios abaixo.", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = StradaleColors.LimeNeon)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showVipCheckout = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StradaleColors.LimeNeon,
                                    contentColor = StradaleColors.DeepEmerald
                                )
                            ) {
                                Text("Ativar VIP · ${RealMoneyProduct.CAR_PASS_VIP.priceLabel}", fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                            Button(
                                onClick = onActivateCarPassPistons,
                                enabled = gameState.pistons >= StradaleEngine.CAR_PASS_PISTONS_COST,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFACC15),
                                    contentColor = Color(0xFF1C1917),
                                    disabledContainerColor = Color.White.copy(alpha = 0.16f),
                                    disabledContentColor = Color.White.copy(alpha = 0.78f)
                                )
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_stradale_piston),
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("2.500 Pistões", fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Column Headers: GRÁTIS vs CAR PASS VIP
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(44.dp))
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, StradaleColors.Divider)
                ) {
                    Text(
                        text = "TRILHA GRÁTIS",
                        modifier = Modifier.padding(vertical = 6.dp),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        color = StradaleColors.RacingGreen,
                        textAlign = TextAlign.Center
                    )
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF2D1E04),
                    border = BorderStroke(1.dp, Color(0xFFFACC15))
                ) {
                    Text(
                        text = "CAR PASS VIP",
                        modifier = Modifier.padding(vertical = 6.dp),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFFACC15),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 10 Pass Level Rows
        items(tiers, key = { it.level }) { tier ->
            val unlocked = xp >= tier.requiredXp
            val freeClaimed = tier.level in gameState.claimedFreePassTiers
            val vipClaimed = tier.level in gameState.claimedVipPassTiers
            PassTierRow(
                tier = tier,
                unlocked = unlocked,
                hasVipPass = gameState.hasCarPass,
                freeClaimed = freeClaimed,
                vipClaimed = vipClaimed,
                onClaimFree = { onClaimPassReward(tier.level, false) },
                onClaimVip = {
                    if (gameState.hasCarPass) {
                        onClaimPassReward(tier.level, true)
                    } else {
                        showVipCheckout = true
                    }
                }
            )
        }
    }

    if (showVipCheckout) {
        RealMoneyCheckoutDialog(
            product = RealMoneyProduct.CAR_PASS_VIP,
            onDismiss = { showVipCheckout = false },
            onConfirm = { method ->
                showVipCheckout = false
                onCompleteRealMoneyPurchase(RealMoneyProduct.CAR_PASS_VIP, method)
            }
        )
    }
}

@Composable
private fun PassTierRow(
    tier: CarPassTier,
    unlocked: Boolean,
    hasVipPass: Boolean,
    freeClaimed: Boolean,
    vipClaimed: Boolean,
    onClaimFree: () -> Unit,
    onClaimVip: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Level Pillar Badge
        Column(
            modifier = Modifier.width(44.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(38.dp),
                shape = CircleShape,
                color = if (unlocked) StradaleColors.DeepEmerald else Color(0xFFE5ECE9),
                border = BorderStroke(
                    width = if (unlocked) 2.dp else 1.dp,
                    color = if (unlocked) StradaleColors.LimeNeon else StradaleColors.Divider
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${tier.level}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = if (unlocked) StradaleColors.LimeNeon else StradaleColors.TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "${tier.requiredXp} XP",
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                color = StradaleColors.TextSecondary,
                maxLines = 1
            )
        }

        // Free Track Tile
        PassRewardTile(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            reward = tier.freeReward,
            isVip = false,
            unlocked = unlocked,
            hasVipPass = true,
            claimed = freeClaimed,
            onClick = onClaimFree
        )

        // VIP Track Tile
        PassRewardTile(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            reward = tier.vipReward,
            isVip = true,
            unlocked = unlocked,
            hasVipPass = hasVipPass,
            claimed = vipClaimed,
            onClick = onClaimVip
        )
    }
}

@Composable
private fun PassRewardTile(
    modifier: Modifier,
    reward: CarPassReward,
    isVip: Boolean,
    unlocked: Boolean,
    hasVipPass: Boolean,
    claimed: Boolean,
    onClick: () -> Unit
) {
    val canClaim = unlocked && !claimed && (!isVip || hasVipPass)
    val needsVipUnlock = isVip && !hasVipPass && !claimed
    val borderColor = when {
        canClaim -> if (isVip) Color(0xFFD97706) else StradaleColors.AcceptGreen
        isVip -> Color(0xFFFDE68A)
        else -> StradaleColors.Divider
    }
    val cardBg = when {
        claimed -> Color(0xFFF3F6F4)
        isVip -> Color(0xFFFFFBEB)
        else -> Color.White
    }

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = canClaim || needsVipUnlock, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(if (canClaim) 2.dp else 1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (canClaim) 3.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Visual (Car render or Glossy 3D Icon)
            if (reward.carModelId != null) {
                val model = CarCatalog.findById(reward.carModelId)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(3.dp)) {
                        CarIllustration(
                            modelId = reward.carModelId,
                            bodyType = model?.bodyType ?: BodyType.ESPORTIVO,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            } else {
                val iconRes = when {
                    reward.mysteryCrateTier != null -> R.drawable.shop_3d_crate
                    reward.pistonsReward >= 1_000 -> R.drawable.shop_3d_pistons_mega
                    reward.pistonsReward > 0 -> R.drawable.shop_3d_pistons_pack
                    reward.cashReward > 0L -> R.drawable.shop_3d_cash_case
                    reward.superLucroReward > 0 && reward.ipvaReward > 0 -> R.drawable.shop_3d_vip_crown
                    reward.superLucroReward > 0 -> R.drawable.shop_3d_super_lucro
                    reward.ipvaReward > 0 -> R.drawable.shop_3d_ipva
                    else -> R.drawable.shop_3d_undo
                }
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = reward.title,
                    modifier = Modifier.size(46.dp)
                )
            }

            Spacer(modifier = Modifier.height(5.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = reward.title,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Black,
                    color = StradaleColors.TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = reward.subtitle,
                    fontSize = 9.5.sp,
                    color = StradaleColors.TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Action Status Pill
            when {
                claimed -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(9.dp),
                        color = Color(0xFFDCFCE7)
                    ) {
                        Text(
                            text = "Resgatado ✓",
                            modifier = Modifier.padding(vertical = 5.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StradaleColors.AcceptGreen,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                canClaim -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(9.dp),
                        color = if (isVip) Color(0xFFFACC15) else StradaleColors.AcceptGreen
                    ) {
                        Text(
                            text = "Resgatar",
                            modifier = Modifier.padding(vertical = 5.dp),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isVip) Color(0xFF1C1917) else Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                needsVipUnlock -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(9.dp),
                        color = Color(0xFF2D1E04)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 5.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFFFACC15), modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("VIP", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color(0xFFFACC15))
                        }
                    }
                }
                else -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(9.dp),
                        color = Color(0xFFE5ECE9)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 5.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = StradaleColors.TextSecondary, modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Bloqueado", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = StradaleColors.TextSecondary)
                        }
                    }
                }
            }
        }
    }
}
