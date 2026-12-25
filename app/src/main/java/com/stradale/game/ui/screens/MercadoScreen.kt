package com.stradale.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
            subTabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedSubTab == index,
                    onClick = { selectedSubTab = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedSubTab == index) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
        }

        when (selectedSubTab) {
            0 -> {
                // Catalog
                Column(modifier = Modifier.fillMaxSize()) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        placeholder = { Text("Buscar modelo, marca (ex: Purosangue, BMW)...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Limpar")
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

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedRarity == null,
                            onClick = { selectedRarity = null },
                            label = { Text("Todos") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StradaleColors.RacingGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                        CarRarity.entries.forEach { rarity ->
                            FilterChip(
                                selected = selectedRarity == rarity,
                                onClick = { selectedRarity = if (selectedRarity == rarity) null else rarity },
                                label = { Text(rarity.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(rarity.colorHex),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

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
                        contentPadding = PaddingValues(16.dp),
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
                        contentPadding = PaddingValues(16.dp),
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
                        contentPadding = PaddingValues(16.dp),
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
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, StradaleColors.Divider),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                            shape = RoundedCornerShape(8.dp),
                            color = Color(car.rarity.badgeBgHex)
                        ) {
                            Text(
                                text = car.rarity.label.uppercase(),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                color = Color(car.rarity.colorHex),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        if (car.isCarPass) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = StradaleColors.DeepEmerald
                            ) {
                                Text(
                                    text = "CAR PASS",
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    color = StradaleColors.LimeNeon,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                        if (ownedCount > 0) {
                            Text(
                                text = "• $ownedCount na loja",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StradaleColors.AcceptGreen
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = car.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = StradaleColors.TextPrimary
                    )
                    Text(
                        text = "${car.year} · ${car.bodyType.label} · ${car.horsepower} cv",
                        style = MaterialTheme.typography.labelMedium,
                        color = StradaleColors.TextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CarIllustration(
                    modelId = car.id,
                    bodyType = car.bodyType,
                    contentDescription = car.name,
                    modifier = Modifier.size(width = 124.dp, height = 70.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Preço de mercado", fontSize = 11.sp, color = StradaleColors.TextSecondary)
                    Text(
                        text = CurrencyFormatter.formatCompactBrl(car.basePrice),
                        style = MaterialTheme.typography.titleLarge,
                        color = StradaleColors.RacingGreen
                    )
                }

                Button(
                    onClick = onBuy,
                    enabled = !locked && canAfford,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StradaleColors.RacingGreen,
                        disabledContainerColor = Color(0xFFE2E8F0),
                        disabledContentColor = StradaleColors.TextSecondary
                    )
                ) {
                    if (locked) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Requer Nv ${car.minLevel}", fontWeight = FontWeight.Bold)
                    } else {
                        Text(
                            text = if (canAfford) "Comprar" else "Sem caixa",
                            fontWeight = FontWeight.Bold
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
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            width = if (ownedCar.inCollection) 1.5.dp else 1.dp,
            color = if (ownedCar.inCollection) StradaleColors.GoldBadge else StradaleColors.Divider
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(model.rarity.badgeBgHex)
                        ) {
                            Text(
                                text = model.rarity.label.uppercase(),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                color = Color(model.rarity.colorHex),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        if (ownedCar.inCollection) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = "COLEÇÃO",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    color = Color(0xFFB45309),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(model.name, style = MaterialTheme.typography.titleLarge, color = StradaleColors.TextPrimary)
                    Text(
                        text = "${model.year} · ${model.bodyType.label} · ${model.horsepower} cv",
                        style = MaterialTheme.typography.labelMedium,
                        color = StradaleColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Avaliação: ${CurrencyFormatter.formatCompactBrl(ownedCar.currentValuation)}",
                        fontWeight = FontWeight.Bold,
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
                CarIllustration(
                    modelId = model.id,
                    bodyType = model.bodyType,
                    contentDescription = model.name,
                    modifier = Modifier.size(width = 124.dp, height = 70.dp)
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
                        imageVector = if (ownedCar.inCollection) Icons.Default.DirectionsCar else Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (ownedCar.inCollection) "Voltar ao Estoque" else "Coleção",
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
                    Icon(Icons.Default.Sell, contentDescription = null, modifier = Modifier.size(15.dp))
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
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = StradaleColors.TextSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleLarge, color = StradaleColors.TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = StradaleColors.TextSecondary)
        }
    }
}
