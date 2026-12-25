package com.stradale.game.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stradale.game.data.CarCatalog
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.CarModel
import com.stradale.game.model.CarRarity
import com.stradale.game.model.GameState
import com.stradale.game.model.OwnedCar
import com.stradale.game.ui.components.CarIllustration
import com.stradale.game.ui.components.StradaleSegmentedTabs
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.util.CurrencyFormatter

@Composable
fun MercadoScreen(
    gameState: GameState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onBuyCar: (CarModel) -> Unit,
    onQuickSellCar: (String) -> Unit,
    onToggleCollection: (String) -> Unit
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var selectedRarity by remember { mutableStateOf<CarRarity?>(null) }

    val playerLevel = StradaleEngine.calculatePlayerLevel(gameState.totalSales)
    val stockCars = remember(gameState.ownedCars) { gameState.ownedCars.filter { !it.inCollection } }
    val collectionCars = remember(gameState.ownedCars) { gameState.ownedCars.filter { it.inCollection } }

    val subTabs = listOf(
        "Catálogo (${CarCatalog.cars.size})",
        "Estoque (${stockCars.size})",
        "Coleção (${collectionCars.size})"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        StradaleSegmentedTabs(
            tabs = subTabs,
            selectedIndex = selectedSubTab,
            onSelect = { selectedSubTab = it }
        )

        when (selectedSubTab) {
            0 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Single-line compact search bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        placeholder = {
                            Text(
                                text = "Buscar carro ou marca...",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 14.sp,
                                color = StradaleColors.TextSecondary
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = null,
                                tint = StradaleColors.TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Limpar", modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = StradaleColors.RacingGreen,
                            unfocusedBorderColor = StradaleColors.Divider
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Custom Rarity Pill Filters
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RarityFilterPill(
                            label = "Todos",
                            dotColor = null,
                            selected = selectedRarity == null,
                            selectedBg = StradaleColors.DeepEmerald,
                            onClick = { selectedRarity = null }
                        )
                        CarRarity.entries.forEach { rarity ->
                            RarityFilterPill(
                                label = rarity.label,
                                dotColor = Color(rarity.colorHex),
                                selected = selectedRarity == rarity,
                                selectedBg = Color(rarity.colorHex),
                                onClick = { selectedRarity = if (selectedRarity == rarity) null else rarity }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val filteredCars = remember(searchQuery, selectedRarity) {
                        CarCatalog.cars.filter { car ->
                            val matchesRarity = selectedRarity == null || car.rarity == selectedRarity
                            val matchesQuery = searchQuery.isBlank() ||
                                car.name.contains(searchQuery, ignoreCase = true) ||
                                car.brand.contains(searchQuery, ignoreCase = true) ||
                                car.bodyType.label.contains(searchQuery, ignoreCase = true)
                            matchesRarity && matchesQuery
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredCars, key = { it.id }) { car ->
                            CatalogCarCard(
                                car = car,
                                playerLevel = playerLevel,
                                playerCash = gameState.cash,
                                ownedCount = gameState.ownedCars.count { it.modelId == car.id },
                                onBuy = { onBuyCar(car) }
                            )
                        }
                    }
                }
            }

            1 -> {
                if (stockCars.isEmpty()) {
                    EmptyGarageMessage(
                        title = "Seu estoque está vazio",
                        subtitle = "Compre carros no Catálogo para negociar com clientes na aba Vendas!"
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(stockCars, key = { it.instanceId }) { owned ->
                            OwnedCarCard(
                                ownedCar = owned,
                                onQuickSell = { onQuickSellCar(owned.instanceId) },
                                onToggleCollection = { onToggleCollection(owned.instanceId) }
                            )
                        }
                    }
                }
            }

            2 -> {
                if (collectionCars.isEmpty()) {
                    EmptyGarageMessage(
                        title = "Sua coleção ainda está vazia",
                        subtitle = "Guarde aqui os carros mais raros do seu Estoque para protegê-los de vendas e exibir na sua garagem."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(collectionCars, key = { it.instanceId }) { owned ->
                            OwnedCarCard(
                                ownedCar = owned,
                                onQuickSell = { onQuickSellCar(owned.instanceId) },
                                onToggleCollection = { onToggleCollection(owned.instanceId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RarityFilterPill(
    label: String,
    dotColor: Color?,
    selected: Boolean,
    selectedBg: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(99.dp),
        color = if (selected) selectedBg else Color.White,
        border = BorderStroke(1.dp, if (selected) selectedBg else StradaleColors.Divider)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (dotColor != null && !selected) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else StradaleColors.TextPrimary
            )
        }
    }
}

@Composable
private fun SpecPill(text: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color(0xFFF1F5F3)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = StradaleColors.TextSecondary
        )
    }
}

@Composable
private fun CatalogCarCard(
    car: CarModel,
    playerLevel: Int,
    playerCash: Long,
    ownedCount: Int,
    onBuy: () -> Unit
) {
    val locked = playerLevel < car.minLevel
    val canAfford = playerCash >= car.basePrice

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE4EAE7)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = Color(car.rarity.badgeBgHex)
                        ) {
                            Text(
                                text = car.rarity.label.uppercase(),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                color = Color(car.rarity.colorHex),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        if (car.isCarPass) {
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = StradaleColors.DeepEmerald
                            ) {
                                Text(
                                    text = "CAR PASS",
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    color = StradaleColors.LimeNeon,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                        if (ownedCount > 0) {
                            Text(
                                text = "• $ownedCount na loja",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = StradaleColors.AcceptGreen
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = car.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = StradaleColors.TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        SpecPill("${car.year}")
                        SpecPill(car.bodyType.label)
                        SpecPill("${car.horsepower} cv")
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                CarIllustration(
                    modelId = car.id,
                    bodyType = car.bodyType,
                    contentDescription = car.name,
                    modifier = Modifier.size(width = 128.dp, height = 74.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Preço FIPE", fontSize = 11.sp, color = StradaleColors.TextSecondary)
                    Text(
                        text = CurrencyFormatter.formatCompactBrl(car.basePrice),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = StradaleColors.RacingGreen
                    )
                }

                Button(
                    onClick = onBuy,
                    enabled = !locked && canAfford,
                    shape = RoundedCornerShape(13.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StradaleColors.RacingGreen,
                        disabledContainerColor = Color(0xFFE5EAE8),
                        disabledContentColor = StradaleColors.TextSecondary
                    )
                ) {
                    if (locked) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Requer Nv ${car.minLevel}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    } else {
                        Text(
                            text = if (canAfford) "Comprar" else "Sem caixa",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnedCarCard(
    ownedCar: OwnedCar,
    onQuickSell: () -> Unit,
    onToggleCollection: () -> Unit
) {
    val model = CarCatalog.findById(ownedCar.modelId) ?: return
    val delta = ownedCar.currentValuation - ownedCar.purchasePrice
    val deltaColor = if (delta >= 0) StradaleColors.AcceptGreen else StradaleColors.RejectRed

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            width = if (ownedCar.inCollection) 1.5.dp else 1.dp,
            color = if (ownedCar.inCollection) StradaleColors.GoldBadge else Color(0xFFE4EAE7)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = Color(model.rarity.badgeBgHex)
                        ) {
                            Text(
                                text = model.rarity.label.uppercase(),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                color = Color(model.rarity.colorHex),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        if (ownedCar.inCollection) {
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = "COLEÇÃO",
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    color = Color(0xFFB45309),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = model.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = StradaleColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        SpecPill("${model.year}")
                        SpecPill("${model.horsepower} cv")
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Avaliação: ${CurrencyFormatter.formatCompactBrl(ownedCar.currentValuation)}",
                        fontWeight = FontWeight.ExtraBold,
                        color = StradaleColors.RacingGreen,
                        fontSize = 14.sp
                    )
                    if (delta != 0L) {
                        val sign = if (delta > 0) "+" else ""
                        Text(
                            text = "Variação: $sign${CurrencyFormatter.formatCompactBrl(delta)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = deltaColor
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                CarIllustration(
                    modelId = model.id,
                    bodyType = model.bodyType,
                    contentDescription = model.name,
                    modifier = Modifier.size(width = 128.dp, height = 74.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleCollection,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, StradaleColors.RacingGreen)
                ) {
                    Icon(
                        imageVector = if (ownedCar.inCollection) Icons.Rounded.DirectionsCar else Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (ownedCar.inCollection) "Ir p/ Estoque" else "Coleção",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onQuickSell,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, StradaleColors.RejectRed.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StradaleColors.RejectRed)
                ) {
                    Icon(Icons.Rounded.Sell, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Vender (-20%)", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun EmptyGarageMessage(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = StradaleColors.TextSecondary.copy(alpha = 0.45f),
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleLarge, color = StradaleColors.TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = StradaleColors.TextSecondary)
        }
    }
}
