package com.stradale.game.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.stradale.game.BuildConfig
import com.stradale.game.data.CarCatalog
import com.stradale.game.data.GameRepository
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.BoostType
import com.stradale.game.model.CarModel
import com.stradale.game.model.CustomerOffer
import com.stradale.game.model.GameState
import com.stradale.game.model.OwnedCar
import com.stradale.game.model.ProposalOutcome
import com.stradale.game.util.AppUpdateChecker
import com.stradale.game.util.CurrencyFormatter
import com.stradale.game.util.StradaleKeyCodec
import com.stradale.game.util.UpdateCheckResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    VENDAS("Vendas"),
    MERCADO("Mercado"),
    LOJA("Loja"),
    RANKING("Ranking"),
    CONFIG("Config")
}

data class StradaleUiState(
    val isLoading: Boolean = true,
    val selectedTab: AppTab = AppTab.VENDAS,
    val gameState: GameState = StradaleEngine.createInitialState(),
    val currentCustomer: CustomerOffer? = null,
    val dismissedHistory: List<CustomerOffer> = emptyList(),
    val negotiatingCustomer: CustomerOffer? = null,
    val saleResultOverlay: SaleResultOverlay? = null,
    val purchaseResultOverlay: PurchaseResultOverlay? = null,
    val showChatHub: Boolean = false,
    val selectedChatId: String? = null,
    val typingChatId: String? = null,
    val isSigningInWithGoogle: Boolean = false,
    val marketSearchQuery: String = "",
    val showTrophyRoadSheet: Boolean = false,
    val isCheckingUpdate: Boolean = false,
    val updateResult: UpdateCheckResult? = null,
    val isDownloadingUpdate: Boolean = false,
    val downloadProgress: Float = 0f,
    val downloadedApkPath: String? = null,
    val showAutoUpdateDialog: Boolean = false,
    val feedbackBanner: FeedbackBanner? = null
)

data class PurchaseResultOverlay(
    val carModelId: String,
    val carName: String,
    val year: Int,
    val horsepower: Int,
    val bodyType: com.stradale.game.model.BodyType,
    val rarity: com.stradale.game.model.CarRarity,
    val purchasePrice: Long,
    val unitsInStore: Int,
    val newCash: Long,
    val newPatrimonio: Long
)

sealed class SaleResultOverlay {
    data class Sold(
        val carModelId: String,
        val carName: String,
        val customerName: String,
        val customerAvatarColorHex: Long,
        val purchasePrice: Long,
        val salePrice: Long,
        val profit: Long,
        val trophiesEarned: Int,
        val usedIpva: Boolean,
        val usedSuperLucro: Boolean,
        val unlockedChallenge50: Boolean,
        val newTotalSales: Int,
        val newCash: Long,
        val newPatrimonio: Long
    ) : SaleResultOverlay()

    data class Rejected(
        val chatId: String,
        val carModelId: String,
        val carName: String,
        val customerName: String,
        val customerAvatarColorHex: Long,
        val askingPrice: Long,
        val reason: String
    ) : SaleResultOverlay()

    data class Defaulted(
        val carModelId: String,
        val carName: String,
        val customerName: String,
        val customerAvatarColorHex: Long,
        val penalty: Long
    ) : SaleResultOverlay()
}

data class FeedbackBanner(
    val message: String,
    val isPositive: Boolean = true
)

class StradaleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(StradaleUiState())
    val uiState: StateFlow<StradaleUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = repository.gameStateFlow.first()
            com.stradale.game.util.SoundFxManager.enabled = loaded.soundEnabled
            val firstCustomer = StradaleEngine.generateCustomer(loaded)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    gameState = loaded,
                    currentCustomer = firstCustomer
                )
            }
            // Silent auto-update check on app launch (like modern mobile games)
            delay(1_200L)
            val result = AppUpdateChecker.checkForUpdate(BuildConfig.VERSION_NAME)
            if (result is UpdateCheckResult.UpdateAvailable) {
                _uiState.update {
                    it.copy(
                        updateResult = result,
                        showAutoUpdateDialog = true
                    )
                }
            }
        }

        // Periodic passive holding revenue accumulator & gentle market fluctuation every 45 seconds
        viewModelScope.launch {
            while (isActive) {
                delay(45_000L)
                val current = _uiState.value.gameState
                if (!_uiState.value.isLoading) {
                    val empIncome = StradaleEngine.employeePassiveIncomePerMinute(current)
                    val bizIncome = StradaleEngine.totalBusinessNetPerCycle(current)
                    val earned = empIncome + bizIncome
                    val withPending = if (earned > 0L) {
                        current.copy(pendingHoldingCash = current.pendingHoldingCash + earned)
                    } else {
                        current
                    }
                    val fluctuated = StradaleEngine.fluctuateMarketPrices(withPending)
                    persistAndUpdate(fluctuated)
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun dismissOnboarding() {
        val updated = _uiState.value.gameState.copy(hasSeenOnboarding = true)
        persistAndUpdate(updated)
    }

    fun openTrophyRoad(open: Boolean) {
        _uiState.update { it.copy(showTrophyRoadSheet = open) }
    }

    fun dismissFeedback() {
        _uiState.update { it.copy(feedbackBanner = null) }
    }

    fun rejectCurrentCustomer() {
        val state = _uiState.value
        val current = state.currentCustomer ?: return
        val nextCustomer = StradaleEngine.generateCustomer(state.gameState)
        _uiState.update {
            it.copy(
                currentCustomer = nextCustomer,
                dismissedHistory = (listOf(current) + it.dismissedHistory).take(15)
            )
        }
    }

    fun acceptCurrentCustomer() {
        val current = _uiState.value.currentCustomer ?: return
        _uiState.update { it.copy(negotiatingCustomer = current) }
    }

    fun closeNegotiation() {
        _uiState.update { it.copy(negotiatingCustomer = null) }
    }

    fun undoLastDismissedCustomer() {
        val state = _uiState.value
        val previous = state.dismissedHistory.firstOrNull()
        if (previous == null) {
            showFeedback("Nenhum cliente dispensado ainda para voltar.", false)
            return
        }
        if (state.gameState.undoCount <= 0) {
            showFeedback("Sem usos de Voltar. Compre mais na aba Loja → Oficina!", false)
            return
        }
        val updatedGame = state.gameState.copy(undoCount = state.gameState.undoCount - 1)
        persistAndUpdate(updatedGame)
        _uiState.update {
            it.copy(
                currentCustomer = previous,
                dismissedHistory = it.dismissedHistory.drop(1)
            )
        }
        showFeedback("${previous.name} recuperado!", true)
    }

    fun jumpToMarketForModel(modelName: String) {
        _uiState.update {
            it.copy(
                negotiatingCustomer = null,
                selectedTab = AppTab.MERCADO,
                marketSearchQuery = modelName
            )
        }
    }

    fun updateMarketSearchQuery(query: String) {
        _uiState.update { it.copy(marketSearchQuery = query) }
    }

    fun dismissSaleResult() {
        _uiState.update { it.copy(saleResultOverlay = null) }
    }

    fun submitProposal(
        offer: CustomerOffer,
        car: OwnedCar,
        askingPrice: Long,
        useIpva: Boolean,
        useSuperLucro: Boolean,
        extraChanceBonus: Int = 0,
        reduceDefaultRisk: Boolean = false,
        acceptTradeIn: Boolean = false
    ) {
        val currentGame = _uiState.value.gameState
        val applyIpva = useIpva && currentGame.ipvaCount > 0
        val applySuperLucro = useSuperLucro && currentGame.superLucroCount > 0
        val carName = CarCatalog.findById(car.modelId)?.name ?: offer.requestedModelName

        val marketEvent = StradaleEngine.activeMarketEvent()
        val outcome = StradaleEngine.evaluateProposal(
            state = currentGame,
            offer = offer,
            car = car,
            askingPrice = askingPrice,
            useIpva = useIpva,
            useSuperLucro = useSuperLucro,
            extraChanceBonus = extraChanceBonus + marketEvent.closingBonusPercent,
            reduceDefaultRisk = reduceDefaultRisk,
            acceptTradeIn = acceptTradeIn
        )

        when (outcome) {
            is ProposalOutcome.Accepted -> {
                com.stradale.game.util.SoundFxManager.playCashRegister()
                val nextCustomer = StradaleEngine.generateCustomer(outcome.updatedState)
                persistAndUpdate(outcome.updatedState)
                _uiState.update {
                    it.copy(
                        negotiatingCustomer = null,
                        currentCustomer = nextCustomer,
                        saleResultOverlay = SaleResultOverlay.Sold(
                            carModelId = car.modelId,
                            carName = carName,
                            customerName = offer.name,
                            customerAvatarColorHex = offer.avatarColorHex,
                            purchasePrice = car.purchasePrice,
                            salePrice = outcome.salePrice,
                            profit = outcome.profit,
                            trophiesEarned = outcome.trophiesEarned,
                            usedIpva = applyIpva,
                            usedSuperLucro = applySuperLucro,
                            unlockedChallenge50 = outcome.unlockedChallenge50,
                            newTotalSales = outcome.updatedState.totalSales,
                            newCash = outcome.updatedState.cash,
                            newPatrimonio = StradaleEngine.calculatePatrimonio(outcome.updatedState)
                        )
                    )
                }
            }
            is ProposalOutcome.Rejected -> {
                val now = System.currentTimeMillis()
                val chatId = java.util.UUID.randomUUID().toString()
                val customerCounter = (((offer.baseOfferPrice + askingPrice) / 2.0) * 0.94 / 500.0).toLong() * 500L
                val safeCounter = customerCounter.coerceAtLeast(offer.baseOfferPrice)
                val newChat = com.stradale.game.model.NegotiationChat(
                    id = chatId,
                    customer = offer,
                    ownedCarId = car.instanceId,
                    carModelId = car.modelId,
                    carName = carName,
                    lastAskingPrice = askingPrice,
                    customerCounterOffer = safeCounter,
                    round = 1,
                    maxRounds = 4,
                    mood = "Interessado",
                    isClosed = false,
                    hasUnread = true,
                    messages = listOf(
                        com.stradale.game.model.ChatMessage(
                            id = java.util.UUID.randomUUID().toString(),
                            fromPlayer = true,
                            text = "Olá ${offer.name.substringBefore(" ")}! Consigo fazer o $carName por ${CurrencyFormatter.formatFullBrl(askingPrice)}.",
                            proposedPrice = askingPrice,
                            timestampMillis = now - 2_000L
                        ),
                        com.stradale.game.model.ChatMessage(
                            id = java.util.UUID.randomUUID().toString(),
                            fromPlayer = false,
                            text = "Achei um pouco puxado, mas ainda tenho interesse! Se fechar por ${CurrencyFormatter.formatFullBrl(safeCounter)} eu levo hoje. Consegue melhorar?",
                            proposedPrice = safeCounter,
                            timestampMillis = now
                        )
                    )
                )
                val updatedWithChat = outcome.updatedState.copy(
                    activeChats = (listOf(newChat) + outcome.updatedState.activeChats).take(12)
                )
                val nextCustomer = StradaleEngine.generateCustomer(updatedWithChat)
                persistAndUpdate(updatedWithChat)
                _uiState.update {
                    it.copy(
                        negotiatingCustomer = null,
                        currentCustomer = nextCustomer,
                        saleResultOverlay = SaleResultOverlay.Rejected(
                            chatId = chatId,
                            carModelId = car.modelId,
                            carName = carName,
                            customerName = offer.name,
                            customerAvatarColorHex = offer.avatarColorHex,
                            askingPrice = askingPrice,
                            reason = outcome.reason
                        )
                    )
                }
            }
            is ProposalOutcome.Defaulted -> {
                val nextCustomer = StradaleEngine.generateCustomer(outcome.updatedState)
                persistAndUpdate(outcome.updatedState)
                _uiState.update {
                    it.copy(
                        negotiatingCustomer = null,
                        currentCustomer = nextCustomer,
                        saleResultOverlay = SaleResultOverlay.Defaulted(
                            carModelId = car.modelId,
                            carName = carName,
                            customerName = offer.name,
                            customerAvatarColorHex = offer.avatarColorHex,
                            penalty = outcome.penalty
                        )
                    )
                }
            }
        }
    }

    fun buyCar(model: CarModel) {
        val current = _uiState.value.gameState
        val level = StradaleEngine.calculatePlayerLevel(current.totalSales)
        if (level < model.minLevel) {
            showFeedback("Requer Nível ${model.minLevel} para desbloquear ${model.name}.", false)
            return
        }
        val updated = StradaleEngine.buyCarFromMarket(current, model)
        if (updated == null) {
            showFeedback("Caixa insuficiente para comprar ${model.name}.", false)
            return
        }
        persistAndUpdate(updated)
        val units = updated.ownedCars.count { !it.inCollection && it.modelId == model.id }
        _uiState.update {
            it.copy(
                purchaseResultOverlay = PurchaseResultOverlay(
                    carModelId = model.id,
                    carName = model.name,
                    year = model.year,
                    horsepower = model.horsepower,
                    bodyType = model.bodyType,
                    rarity = model.rarity,
                    purchasePrice = model.basePrice,
                    unitsInStore = units,
                    newCash = updated.cash,
                    newPatrimonio = StradaleEngine.calculatePatrimonio(updated)
                )
            )
        }
    }

    fun dismissPurchaseResult() {
        _uiState.update { it.copy(purchaseResultOverlay = null) }
    }

    fun dismissPurchaseAndGoToVendas() {
        _uiState.update {
            it.copy(
                purchaseResultOverlay = null,
                selectedTab = AppTab.VENDAS
            )
        }
    }

    fun quickSellCar(ownedCarId: String) {
        val current = _uiState.value.gameState
        val result = StradaleEngine.quickSellCar(current, ownedCarId) ?: return
        val (updated, payout) = result
        persistAndUpdate(updated)
        showFeedback("Venda rápida concluída por ${CurrencyFormatter.formatCompactBrl(payout)}.", true)
    }

    fun toggleCollection(ownedCarId: String) {
        val current = _uiState.value.gameState
        val car = current.ownedCars.firstOrNull { it.instanceId == ownedCarId } ?: return
        val updated = StradaleEngine.toggleCollection(current, ownedCarId)
        persistAndUpdate(updated)
        val msg = if (!car.inCollection) "Carro movido para a Coleção!" else "Carro devolvido ao Estoque de vendas."
        showFeedback(msg, true)
    }

    fun hireEmployee(employeeId: String) {
        val current = _uiState.value.gameState
        val updated = StradaleEngine.hireEmployee(current, employeeId)
        if (updated == null) {
            showFeedback("Caixa insuficiente ou funcionário já contratado.", false)
            return
        }
        val empName = CarCatalog.employees.firstOrNull { it.id == employeeId }?.name ?: "Funcionário"
        persistAndUpdate(updated)
        showFeedback("$empName contratado para sua loja!", true)
    }

    fun buyBoost(boostType: BoostType) {
        val current = _uiState.value.gameState
        val updated = StradaleEngine.buyBoostWithPistons(current, boostType)
        if (updated == null) {
            showFeedback("Pistões insuficientes para ${boostType.title}.", false)
            return
        }
        persistAndUpdate(updated)
        if (boostType == BoostType.MYSTERY_CRATE) {
            val wonCar = updated.ownedCars.firstOrNull()
            val wonModel = wonCar?.let { CarCatalog.findById(it.modelId) }
            if (wonModel != null) {
                val units = updated.ownedCars.count { !it.inCollection && it.modelId == wonModel.id }
                _uiState.update {
                    it.copy(
                        purchaseResultOverlay = PurchaseResultOverlay(
                            carModelId = wonModel.id,
                            carName = wonModel.name,
                            year = wonModel.year,
                            horsepower = wonModel.horsepower,
                            bodyType = wonModel.bodyType,
                            rarity = wonModel.rarity,
                            purchasePrice = 0L,
                            unitsInStore = units,
                            newCash = updated.cash,
                            newPatrimonio = StradaleEngine.calculatePatrimonio(updated)
                        )
                    )
                }
                return
            }
        }
        showFeedback("${boostType.title} adquirido!", true)
    }

    fun completeRealMoneyPurchase(product: com.stradale.game.model.RealMoneyProduct, paymentMethod: String) {
        val current = _uiState.value.gameState
        if (product == com.stradale.game.model.RealMoneyProduct.CAR_PASS_VIP && current.hasCarPass) {
            showFeedback("Seu STRADALE CAR PASS já está ativo!", true)
            return
        }
        val updated = StradaleEngine.grantRealMoneyProduct(current, product)
        persistAndUpdate(updated)
        if (product == com.stradale.game.model.RealMoneyProduct.MYSTERY_CRATE_REAL ||
            product == com.stradale.game.model.RealMoneyProduct.CAR_PASS_VIP
        ) {
            val wonCar = updated.ownedCars.firstOrNull()
            val wonModel = wonCar?.let { CarCatalog.findById(it.modelId) }
            if (wonModel != null) {
                val units = updated.ownedCars.count { !it.inCollection && it.modelId == wonModel.id }
                _uiState.update {
                    it.copy(
                        purchaseResultOverlay = PurchaseResultOverlay(
                            carModelId = wonModel.id,
                            carName = wonModel.name,
                            year = wonModel.year,
                            horsepower = wonModel.horsepower,
                            bodyType = wonModel.bodyType,
                            rarity = wonModel.rarity,
                            purchasePrice = 0L,
                            unitsInStore = units,
                            newCash = updated.cash,
                            newPatrimonio = StradaleEngine.calculatePatrimonio(updated)
                        )
                    )
                }
                showFeedback("${product.title} liberado via $paymentMethod!", true)
                return
            }
        }
        showFeedback("Compra aprovada ($paymentMethod): ${product.rewardSummary}!", true)
    }

    fun claimTrophyStage(stageNumber: Int) {
        val current = _uiState.value.gameState
        val updated = StradaleEngine.claimTrophyStage(current, stageNumber) ?: return
        persistAndUpdate(updated)
        showFeedback("Recompensa da etapa $stageNumber resgatada!", true)
    }

    fun tuneCar(ownedCarId: String, upgrade: com.stradale.game.model.TuningUpgrade) {
        val current = _uiState.value.gameState
        val car = current.ownedCars.firstOrNull { it.instanceId == ownedCarId } ?: return
        if (upgrade.name in car.appliedUpgrades) {
            showFeedback("${upgrade.title} já está instalado neste carro!", false)
            return
        }
        val cost = StradaleEngine.upgradeCost(car, upgrade)
        if (current.cash < cost) {
            showFeedback("Caixa insuficiente (${CurrencyFormatter.formatCompactBrl(cost)} necessários).", false)
            return
        }
        val updated = StradaleEngine.applyTuningUpgrade(current, ownedCarId, upgrade) ?: return
        persistAndUpdate(updated)
        com.stradale.game.util.SoundFxManager.playEngineRev()
        showFeedback("${upgrade.title} instalado! Carro valorizado e mais potente!", true)
    }

    fun recordShowraceResult(event: com.stradale.game.model.ShowraceEvent, won: Boolean) {
        val current = _uiState.value.gameState
        val updated = StradaleEngine.completeShowrace(current, event, won)
        persistAndUpdate(updated)
        if (won) {
            com.stradale.game.util.SoundFxManager.playRewardFanfare()
            showFeedback(
                "Vitória no ${event.title}! +${CurrencyFormatter.formatCompactBrl(event.cashReward)} e +${event.pistonsReward} Pistões!",
                true
            )
        } else {
            showFeedback("Rival venceu o ${event.title}! Faça Tuning no seu carro e tente de novo!", false)
        }
    }

    fun activateCarPass(payWithPistons: Boolean) {
        val current = _uiState.value.gameState
        if (current.hasCarPass) {
            showFeedback("Seu STRADALE CAR PASS já está ativo!", true)
            return
        }
        val updated = StradaleEngine.activateCarPass(current, payWithPistons)
        if (updated == null) {
            val needed = if (payWithPistons) {
                "${CurrencyFormatter.formatNumber(StradaleEngine.CAR_PASS_PISTONS_COST)} Pistões"
            } else {
                CurrencyFormatter.formatCompactBrl(StradaleEngine.CAR_PASS_CASH_COST)
            }
            showFeedback("Saldo insuficiente para o Car Pass ($needed necessários).", false)
            return
        }
        persistAndUpdate(updated)
        val purosangue = CarCatalog.findById("ferrari_purosangue")
        if (purosangue != null) {
            val units = updated.ownedCars.count { !it.inCollection && it.modelId == purosangue.id }
            _uiState.update {
                it.copy(
                    purchaseResultOverlay = PurchaseResultOverlay(
                        carModelId = purosangue.id,
                        carName = purosangue.name,
                        year = purosangue.year,
                        horsepower = purosangue.horsepower,
                        bodyType = purosangue.bodyType,
                        rarity = purosangue.rarity,
                        purchasePrice = 0L,
                        unitsInStore = units,
                        newCash = updated.cash,
                        newPatrimonio = StradaleEngine.calculatePatrimonio(updated)
                    )
                )
            }
        }
        showFeedback("STRADALE CAR PASS ativado! Ferrari Purosangue + 10× Boosts liberados!", true)
    }

    fun claimCarPassReward(tierNumber: Int, isVip: Boolean) {
        val current = _uiState.value.gameState
        if (isVip && !current.hasCarPass) {
            showFeedback("Ative o STRADALE CAR PASS VIP para resgatar as recompensas douradas!", false)
            return
        }
        val result = StradaleEngine.claimCarPassReward(current, tierNumber, isVip) ?: return
        val (updated, wonModel) = result
        persistAndUpdate(updated)
        if (wonModel != null) {
            val units = updated.ownedCars.count { !it.inCollection && it.modelId == wonModel.id }
            _uiState.update {
                it.copy(
                    purchaseResultOverlay = PurchaseResultOverlay(
                        carModelId = wonModel.id,
                        carName = wonModel.name,
                        year = wonModel.year,
                        horsepower = wonModel.horsepower,
                        bodyType = wonModel.bodyType,
                        rarity = wonModel.rarity,
                        purchasePrice = 0L,
                        unitsInStore = units,
                        newCash = updated.cash,
                        newPatrimonio = StradaleEngine.calculatePatrimonio(updated)
                    )
                )
            }
        }
        val tier = StradaleEngine.carPassTiers.firstOrNull { it.level == tierNumber }
        val rewardTitle = if (isVip) tier?.vipReward?.title else tier?.freeReward?.title
        com.stradale.game.util.SoundFxManager.playRewardFanfare()
        showFeedback("Pass Nível $tierNumber resgatado: ${rewardTitle ?: "Recompensa"}!", true)
    }

    fun toggleSound(enabled: Boolean) {
        com.stradale.game.util.SoundFxManager.enabled = enabled
        val updated = _uiState.value.gameState.copy(soundEnabled = enabled)
        persistAndUpdate(updated)
        if (enabled) com.stradale.game.util.SoundFxManager.playChatPing()
    }

    fun collectHoldingCash() {
        val current = _uiState.value.gameState
        val pending = current.pendingHoldingCash
        if (pending <= 0L) return
        val updated = current.copy(
            cash = current.cash + pending,
            pendingHoldingCash = 0L
        )
        val newPat = StradaleEngine.calculatePatrimonio(updated)
        persistAndUpdate(updated.copy(patrimonioHistory = (updated.patrimonioHistory + newPat).takeLast(24)))
        com.stradale.game.util.SoundFxManager.playCashRegister()
        showFeedback("Faturamento coletado: +${CurrencyFormatter.formatCompactBrl(pending)} no caixa!", true)
    }

    fun buyFlashDeal(deal: com.stradale.game.model.FlashDealOffer) {
        val current = _uiState.value.gameState
        val updated = StradaleEngine.buyFlashDeal(current, deal)
        if (updated == null) {
            showFeedback("Caixa insuficiente (${CurrencyFormatter.formatCompactBrl(deal.dealPrice)} necessários).", false)
            return
        }
        persistAndUpdate(updated)
        com.stradale.game.util.SoundFxManager.playCashRegister()
        val units = updated.ownedCars.count { !it.inCollection && it.modelId == deal.model.id }
        _uiState.update {
            it.copy(
                purchaseResultOverlay = PurchaseResultOverlay(
                    carModelId = deal.model.id,
                    carName = deal.model.name,
                    year = deal.model.year,
                    horsepower = deal.model.horsepower,
                    bodyType = deal.model.bodyType,
                    rarity = deal.model.rarity,
                    purchasePrice = deal.dealPrice,
                    unitsInStore = units,
                    newCash = updated.cash,
                    newPatrimonio = StradaleEngine.calculatePatrimonio(updated)
                )
            )
        }
    }

    fun winAuctionCar(model: CarModel, winningBid: Long) {
        val current = _uiState.value.gameState
        val updated = StradaleEngine.buyAuctionCar(current, model, winningBid)
        if (updated == null) {
            showFeedback("Caixa insuficiente para retirar o carro do leilão.", false)
            return
        }
        persistAndUpdate(updated)
        com.stradale.game.util.SoundFxManager.playRewardFanfare()
        val units = updated.ownedCars.count { !it.inCollection && it.modelId == model.id }
        _uiState.update {
            it.copy(
                purchaseResultOverlay = PurchaseResultOverlay(
                    carModelId = model.id,
                    carName = model.name,
                    year = model.year,
                    horsepower = model.horsepower,
                    bodyType = model.bodyType,
                    rarity = model.rarity,
                    purchasePrice = winningBid,
                    unitsInStore = units,
                    newCash = updated.cash,
                    newPatrimonio = StradaleEngine.calculatePatrimonio(updated)
                )
            )
        }
        showFeedback("Arrematado no Leilão! ${model.name} por ${CurrencyFormatter.formatCompactBrl(winningBid)}!", true)
    }

    fun restoreCar(ownedCarId: String) {
        val current = _uiState.value.gameState
        val updated = StradaleEngine.restoreCar(current, ownedCarId)
        if (updated == null) {
            showFeedback("Caixa insuficiente para restaurar este carro na oficina.", false)
            return
        }
        persistAndUpdate(updated)
        com.stradale.game.util.SoundFxManager.playEngineRev()
        showFeedback("Carro restaurado para 100% na oficina! Valorização aumentada!", true)
    }

    fun claimDailyMission(missionId: String) {
        val current = _uiState.value.gameState
        val mission = StradaleEngine.dailyMissions(current).firstOrNull { it.id == missionId }
        val updated = StradaleEngine.claimDailyMission(current, missionId) ?: return
        persistAndUpdate(updated)
        com.stradale.game.util.SoundFxManager.playRewardFanfare()
        if (mission != null) {
            showFeedback("Missão concluída: +${mission.passXpReward} XP no Pass e +${mission.pistonsReward} Pistões!", true)
        }
    }

    fun recordFinancingApproved() {
        val current = _uiState.value.gameState
        val updated = current.copy(financingApprovalsCount = current.financingApprovalsCount + 1)
        persistAndUpdate(updated)
    }

    fun buyOrUpgradeBusiness(businessId: String) {
        val current = _uiState.value.gameState
        val unit = CarCatalog.businesses.firstOrNull { it.id == businessId } ?: return
        val curLevel = current.ownedBusinesses[businessId] ?: 0
        if (curLevel >= unit.maxLevel) {
            showFeedback("${unit.name} já está no nível máximo!", false)
            return
        }
        val cost = StradaleEngine.businessUpgradeCost(unit, curLevel)
        if (current.cash < cost) {
            showFeedback("Caixa insuficiente (${CurrencyFormatter.formatCompactBrl(cost)} necessários).", false)
            return
        }
        val updated = StradaleEngine.buyOrUpgradeBusiness(current, businessId) ?: return
        persistAndUpdate(updated)
        val nextLevel = curLevel + 1
        val actionMsg = if (curLevel == 0) {
            "${unit.name} adquirida! Faturamento ativo na sua holding!"
        } else {
            "${unit.name} expandida para Nível $nextLevel!"
        }
        showFeedback(actionMsg, true)
    }

    fun updateStoreName(newName: String) {
        val trimmed = newName.trim().take(28)
        if (trimmed.isEmpty()) return
        val updated = _uiState.value.gameState.copy(playerStoreName = trimmed)
        persistAndUpdate(updated)
        showFeedback("Nome da loja atualizado para $trimmed.", true)
    }

    fun selectPlayerGender(gender: com.stradale.game.model.PlayerGender) {
        val updated = _uiState.value.gameState.copy(playerGender = gender)
        persistAndUpdate(updated)
    }

    fun saveCustomPhoto(uri: android.net.Uri) {
        viewModelScope.launch {
            val appCtx = getApplication<Application>().applicationContext
            val savedPath = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching {
                    val input = appCtx.contentResolver.openInputStream(uri) ?: return@runCatching null
                    val original = input.use { android.graphics.BitmapFactory.decodeStream(it) } ?: return@runCatching null
                    val size = minOf(original.width, original.height)
                    val x = (original.width - size) / 2
                    val y = (original.height - size) / 2
                    val square = android.graphics.Bitmap.createBitmap(original, x, y, size, size)
                    val scaled = android.graphics.Bitmap.createScaledBitmap(square, 256, 256, true)
                    val outFile = java.io.File(appCtx.filesDir, "profile_avatar_${System.currentTimeMillis()}.jpg")
                    java.io.FileOutputStream(outFile).use { fos ->
                        scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, fos)
                    }
                    outFile.absolutePath
                }.getOrNull()
            }
            if (savedPath != null) {
                val updated = _uiState.value.gameState.copy(customPhotoPath = savedPath)
                persistAndUpdate(updated)
                showFeedback("Sua foto de perfil foi atualizada!", true)
            } else {
                showFeedback("Não foi possível carregar essa imagem.", false)
            }
        }
    }

    fun clearCustomPhoto() {
        val updated = _uiState.value.gameState.copy(customPhotoPath = null)
        persistAndUpdate(updated)
    }

    fun connectGoogleAccount(name: String, email: String) {
        val current = _uiState.value.gameState
        val bonus = if (!current.googleBonusClaimed) 100_000L else 0L
        val updated = current.copy(
            playerName = name.trim().take(24).ifBlank { "Você" },
            googleEmail = email.trim(),
            cash = current.cash + bonus,
            googleBonusClaimed = true
        )
        val newPatrimonio = StradaleEngine.calculatePatrimonio(updated)
        val withHist = updated.copy(
            patrimonioHistory = (updated.patrimonioHistory + newPatrimonio).takeLast(24)
        )
        persistAndUpdate(withHist)
        val msg = if (bonus > 0L) {
            "Conta Google conectada! Selo Verificado ativado + R$ 100 mil de bônus!"
        } else {
            "Conta Google atualizada com selo Verificado!"
        }
        showFeedback(msg, true)
    }

    fun completeStartSetup(storeName: String) {
        val trimmed = storeName.trim().take(28)
        val current = _uiState.value.gameState
        val updated = current.copy(
            playerStoreName = if (trimmed.isNotEmpty()) trimmed else current.playerStoreName,
            hasSeenOnboarding = true
        )
        persistAndUpdate(updated)
    }

    fun toggleHaptics(enabled: Boolean) {
        val updated = _uiState.value.gameState.copy(hapticsEnabled = enabled)
        persistAndUpdate(updated)
    }

    fun replayOnboarding() {
        val updated = _uiState.value.gameState.copy(hasSeenOnboarding = false)
        persistAndUpdate(updated)
    }

    fun redeemCode(rawCode: String) {
        val code = rawCode.trim().uppercase()
        if (code.isEmpty()) {
            showFeedback("Digite um código promocional.", false)
            return
        }
        val current = _uiState.value.gameState
        if (code in current.redeemedCodes) {
            showFeedback("Código $code já foi resgatado nesta loja.", false)
            return
        }
        val updated = when (code) {
            "STRADALE2026" -> current.copy(
                cash = current.cash + 50_000L,
                pistons = current.pistons + 500,
                redeemedCodes = current.redeemedCodes + code
            )
            "PUROSANGUE" -> current.copy(
                ipvaCount = current.ipvaCount + 5,
                superLucroCount = current.superLucroCount + 5,
                redeemedCodes = current.redeemedCodes + code
            )
            "VIPCLUB" -> current.copy(
                pistons = current.pistons + 1_000,
                undoCount = current.undoCount + 10,
                redeemedCodes = current.redeemedCodes + code
            )
            else -> {
                showFeedback("Código inválido. Tente STRADALE2026, PUROSANGUE ou VIPCLUB.", false)
                return
            }
        }
        val newPatrimonio = StradaleEngine.calculatePatrimonio(updated)
        val withHistory = updated.copy(
            patrimonioHistory = (updated.patrimonioHistory + newPatrimonio).takeLast(24)
        )
        persistAndUpdate(withHistory)
        val rewardMsg = when (code) {
            "STRADALE2026" -> "Código resgatado! +R$ 50 mil e +500 Pistões!"
            "PUROSANGUE" -> "Código resgatado! +5× IPVA Pago e +5× Super Lucro!"
            else -> "Código resgatado! +1.000 Pistões e +10× Voltar!"
        }
        showFeedback(rewardMsg, true)
    }

    fun dismissAutoUpdateDialog() {
        _uiState.update { it.copy(showAutoUpdateDialog = false) }
    }

    fun checkForAppUpdate() {
        if (_uiState.value.isCheckingUpdate) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingUpdate = true, updateResult = null) }
            val result = AppUpdateChecker.checkForUpdate(BuildConfig.VERSION_NAME)
            _uiState.update { it.copy(isCheckingUpdate = false, updateResult = result) }
            when (result) {
                is UpdateCheckResult.UpdateAvailable ->
                    showFeedback("Nova versão v${result.latestVersion} disponível!", true)
                is UpdateCheckResult.UpToDate ->
                    showFeedback("Você já está na versão mais recente (v${result.currentVersion}).", true)
                is UpdateCheckResult.Error ->
                    showFeedback(result.message, false)
            }
        }
    }

    fun downloadAndInstallUpdate(downloadUrl: String) {
        if (_uiState.value.isDownloadingUpdate) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDownloadingUpdate = true,
                    downloadProgress = 0f,
                    downloadedApkPath = null
                )
            }
            val appCtx = getApplication<Application>().applicationContext
            val downloadResult = AppUpdateChecker.downloadApkInApp(
                context = appCtx,
                downloadUrl = downloadUrl,
                onProgress = { pct ->
                    _uiState.update { it.copy(downloadProgress = pct) }
                }
            )
            downloadResult.fold(
                onSuccess = { apkFile ->
                    _uiState.update {
                        it.copy(
                            isDownloadingUpdate = false,
                            downloadProgress = 1f,
                            downloadedApkPath = apkFile.absolutePath
                        )
                    }
                    val launched = AppUpdateChecker.launchApkInstaller(appCtx, apkFile)
                    if (!launched) {
                        showFeedback("Ative 'Permitir desta fonte' e volte para instalar o APK.", true)
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isDownloadingUpdate = false, downloadProgress = 0f) }
                    showFeedback(err.message ?: "Falha ao baixar atualização.", false)
                }
            )
        }
    }

    fun installDownloadedApk() {
        val path = _uiState.value.downloadedApkPath ?: return
        val file = java.io.File(path)
        if (!file.exists()) {
            _uiState.update { it.copy(downloadedApkPath = null) }
            showFeedback("Arquivo expirado. Clique em baixar novamente.", false)
            return
        }
        val appCtx = getApplication<Application>().applicationContext
        val launched = AppUpdateChecker.launchApkInstaller(appCtx, file)
        if (!launched) {
            showFeedback("Ative 'Permitir desta fonte' e toque em Instalar novamente.", true)
        }
    }

    fun generateBackupKey(): String {
        val key = StradaleKeyCodec.encode(_uiState.value.gameState)
        showFeedback("Chave de backup copiada! Guarde em local seguro.", true)
        return key
    }

    fun restoreFromBackupKey(rawKey: String) {
        val decoded = StradaleKeyCodec.decode(rawKey)
        if (decoded == null) {
            showFeedback("Chave inválida ou incompleta. Verifique se copiou tudo.", false)
            return
        }
        persistAndUpdate(decoded)
        _uiState.update {
            it.copy(
                currentCustomer = StradaleEngine.generateCustomer(decoded),
                negotiatingCustomer = null,
                saleResultOverlay = null
            )
        }
        showFeedback("Dados restaurados com sucesso! Bem-vindo de volta à ${decoded.playerStoreName}.", true)
    }

    fun resetProgress() {
        viewModelScope.launch {
            val fresh = repository.resetGame()
            _uiState.update {
                it.copy(
                    gameState = fresh,
                    currentCustomer = StradaleEngine.generateCustomer(fresh),
                    dismissedHistory = emptyList(),
                    negotiatingCustomer = null,
                    feedbackBanner = FeedbackBanner("Progresso reiniciado com pacote inicial!", true)
                )
            }
        }
    }

    fun openChatHub(chatId: String? = null) {
        if (chatId != null) {
            markChatRead(chatId)
        }
        _uiState.update {
            it.copy(
                saleResultOverlay = null,
                showChatHub = true,
                selectedChatId = chatId
            )
        }
    }

    fun closeChatHub() {
        _uiState.update { it.copy(showChatHub = false, selectedChatId = null) }
    }

    fun selectChat(chatId: String?) {
        if (chatId != null) markChatRead(chatId)
        _uiState.update { it.copy(selectedChatId = chatId) }
    }

    private fun markChatRead(chatId: String) {
        val current = _uiState.value.gameState
        val updatedChats = current.activeChats.map { c ->
            if (c.id == chatId) c.copy(hasUnread = false) else c
        }
        if (updatedChats != current.activeChats) {
            persistAndUpdate(current.copy(activeChats = updatedChats))
        }
    }

    fun deleteChat(chatId: String) {
        val current = _uiState.value.gameState
        val updated = current.copy(activeChats = current.activeChats.filterNot { it.id == chatId })
        persistAndUpdate(updated)
        if (_uiState.value.selectedChatId == chatId) {
            _uiState.update { it.copy(selectedChatId = null) }
        }
    }

    fun acceptCustomerChatCounter(chatId: String) {
        val current = _uiState.value.gameState
        val chat = current.activeChats.firstOrNull { it.id == chatId } ?: return
        val car = current.ownedCars.firstOrNull { it.instanceId == chat.ownedCarId && !it.inCollection } ?: return
        val salePrice = chat.customerCounterOffer
        val profit = salePrice - car.purchasePrice
        val trophiesEarned = if (chat.customer.isSpecialVip) 3 else 1
        val newSales = current.totalSales + 1
        val hitChallenge50 = !current.challenge50Claimed && newSales >= StradaleEngine.CHALLENGE_50_TARGET
        val extraPistons = if (hitChallenge50) StradaleEngine.CHALLENGE_50_PISTONS_REWARD else 0

        val record = com.stradale.game.model.SaleRecord(
            id = java.util.UUID.randomUUID().toString(),
            carName = chat.carName,
            customerName = chat.customer.name,
            salePrice = salePrice,
            profit = profit,
            usedIpva = false,
            usedSuperLucro = false,
            timestampMillis = System.currentTimeMillis()
        )
        val interim = current.copy(
            cash = current.cash + salePrice,
            pistons = current.pistons + extraPistons,
            totalSales = newSales,
            totalRevenue = current.totalRevenue + salePrice,
            totalProfit = current.totalProfit + profit,
            trophies = current.trophies + trophiesEarned,
            challenge50Claimed = current.challenge50Claimed || hitChallenge50,
            ownedCars = current.ownedCars.filterNot { it.instanceId == car.instanceId },
            activeChats = current.activeChats.filterNot { it.id == chatId },
            recentSales = (listOf(record) + current.recentSales).take(20)
        )
        val newPat = StradaleEngine.calculatePatrimonio(interim)
        val updated = interim.copy(patrimonioHistory = (interim.patrimonioHistory + newPat).takeLast(24))
        persistAndUpdate(updated)
        _uiState.update {
            it.copy(
                showChatHub = false,
                selectedChatId = null,
                saleResultOverlay = SaleResultOverlay.Sold(
                    carModelId = car.modelId,
                    carName = chat.carName,
                    customerName = chat.customer.name,
                    customerAvatarColorHex = chat.customer.avatarColorHex,
                    purchasePrice = car.purchasePrice,
                    salePrice = salePrice,
                    profit = profit,
                    trophiesEarned = trophiesEarned,
                    usedIpva = false,
                    usedSuperLucro = false,
                    unlockedChallenge50 = hitChallenge50,
                    newTotalSales = newSales,
                    newCash = updated.cash,
                    newPatrimonio = newPat
                )
            )
        }
    }

    fun saveCustomerOrderToChat(customer: CustomerOffer) {
        val current = _uiState.value.gameState
        val now = System.currentTimeMillis()
        val firstName = customer.name.substringBefore(" ")
        val chatId = java.util.UUID.randomUUID().toString()
        val openingMessages = listOf(
            com.stradale.game.model.ChatMessage(
                id = java.util.UUID.randomUUID().toString(),
                fromPlayer = true,
                text = "Oi $firstName! No momento estamos sem ${customer.requestedModelName} no pátio, mas vou correr atrás de uma pra você e te aviso aqui no chat!",
                tacticLabel = "Encomenda",
                timestampMillis = now - 1_500L
            ),
            com.stradale.game.model.ChatMessage(
                id = java.util.UUID.randomUUID().toString(),
                fromPlayer = false,
                text = "Fechado! Vou aguardar um tempo, mas se aparecer em outra loja antes posso acabar fechando lá. Me chama assim que conseguir!",
                proposedPrice = customer.baseOfferPrice,
                timestampMillis = now
            )
        )
        val orderChat = com.stradale.game.model.NegotiationChat(
            id = chatId,
            customer = customer,
            ownedCarId = "",
            carModelId = customer.requestedModelId,
            carName = customer.requestedModelName,
            lastAskingPrice = customer.baseOfferPrice,
            customerCounterOffer = customer.baseOfferPrice,
            round = 1,
            maxRounds = 4,
            mood = "Aguardando carro",
            isClosed = false,
            hasUnread = false,
            isOrderLead = true,
            createdAtMillis = now,
            messages = openingMessages
        )
        val updated = current.copy(activeChats = (listOf(orderChat) + current.activeChats).take(15))
        persistAndUpdate(updated)
        val nextCustomer = StradaleEngine.generateCustomer(updated)
        _uiState.update {
            it.copy(
                negotiatingCustomer = null,
                currentCustomer = nextCustomer
            )
        }
        showFeedback("$firstName salvo no Chat! Avise lá quando conseguir ${customer.requestedModelName}.", true)
    }

    fun jumpToMarketFromChat(modelName: String) {
        _uiState.update {
            it.copy(
                showChatHub = false,
                selectedChatId = null,
                selectedTab = AppTab.MERCADO,
                marketSearchQuery = modelName
            )
        }
    }

    fun notifyOrderCarArrived(chatId: String) {
        if (_uiState.value.typingChatId == chatId) return
        val current = _uiState.value.gameState
        val chat = current.activeChats.firstOrNull { it.id == chatId } ?: return
        if (!chat.isOrderLead || chat.isClosed) return
        val matchingCar = current.ownedCars.firstOrNull { !it.inCollection && it.modelId == chat.carModelId }
        if (matchingCar == null) {
            showFeedback("Compre ${chat.carName} no Mercado primeiro para avisar o cliente!", false)
            return
        }

        val now = System.currentTimeMillis()
        val firstName = chat.customer.name.substringBefore(" ")
        val playerMsg = com.stradale.game.model.ChatMessage(
            id = java.util.UUID.randomUUID().toString(),
            fromPlayer = true,
            text = "Oi $firstName! Boa notícia: ${chat.carName} acabou de chegar no nosso pátio! Você ainda está procurando?",
            tacticLabel = "Carro em estoque",
            timestampMillis = now
        )
        val chatsWithMsg = current.activeChats.map { c ->
            if (c.id == chatId) c.copy(messages = c.messages + playerMsg, hasUnread = false) else c
        }
        persistAndUpdate(current.copy(activeChats = chatsWithMsg))
        _uiState.update { it.copy(typingChatId = chatId) }

        viewModelScope.launch {
            delay(900L)
            val latest = _uiState.value.gameState
            val latestChat = latest.activeChats.firstOrNull { it.id == chatId }
            val latestCar = latest.ownedCars.firstOrNull { !it.inCollection && it.modelId == chat.carModelId }
            if (latestChat == null || latestCar == null) {
                _uiState.update { it.copy(typingChatId = null) }
                return@launch
            }

            val elapsedMinutes = ((System.currentTimeMillis() - latestChat.createdAtMillis) / 60_000L).coerceAtLeast(0L)
            val stillInterestedChance = when {
                elapsedMinutes <= 2L -> 88
                elapsedMinutes <= 9L -> 72
                elapsedMinutes <= 29L -> 55
                else -> 38
            }
            val stillWants = kotlin.random.Random.nextInt(100) < stillInterestedChance

            val updatedChats = latest.activeChats.map { c ->
                if (c.id != chatId) {
                    c
                } else if (stillWants) {
                    val replyText = listOf(
                        "Opa!! Ainda estou procurando sim! Que notícia boa, manda sua proposta que vamos fechar!",
                        "Quase fechei em outra loja hoje, mas prefiro com vocês! Quanto você faz nessa ${c.carName}?",
                        "Show demais! Ainda tô com o dinheiro separado aqui. Manda o valor pra gente fechar negócio!"
                    ).random()
                    val reply = com.stradale.game.model.ChatMessage(
                        id = java.util.UUID.randomUUID().toString(),
                        fromPlayer = false,
                        text = replyText,
                        proposedPrice = c.customer.baseOfferPrice,
                        timestampMillis = System.currentTimeMillis()
                    )
                    c.copy(
                        ownedCarId = latestCar.instanceId,
                        isOrderLead = false,
                        mood = "Empolgado",
                        round = 1,
                        customerCounterOffer = c.customer.baseOfferPrice,
                        lastAskingPrice = (c.customer.baseOfferPrice * 1.08).toLong(),
                        messages = c.messages + reply,
                        hasUnread = false
                    )
                } else {
                    val boughtElsewhereText = listOf(
                        "Poxa, demorou um pouquinho e acabei fechando uma igual em outra concessionária 😅 Fica pra próxima!",
                        "Ah que pena! Acabei comprando outro carro essa semana porque não queria perder a oportunidade. Valeu mesmo assim!",
                        "Já consegui comprar uma em outra loja enquanto aguardava! Obrigado por avisar, na próxima te procuro."
                    ).random()
                    val reply = com.stradale.game.model.ChatMessage(
                        id = java.util.UUID.randomUUID().toString(),
                        fromPlayer = false,
                        text = boughtElsewhereText,
                        timestampMillis = System.currentTimeMillis()
                    )
                    c.copy(
                        isOrderLead = false,
                        isClosed = true,
                        mood = "Comprou fora",
                        messages = c.messages + reply,
                        hasUnread = false
                    )
                }
            }
            persistAndUpdate(latest.copy(activeChats = updatedChats))
            _uiState.update { it.copy(typingChatId = null) }
            if (stillWants) {
                showFeedback("$firstName ainda quer a ${chat.carName}! Negociação liberada no chat!", true)
            } else {
                showFeedback("$firstName já comprou em outra loja enquanto esperava.", false)
            }
        }
    }

    fun checkOrderLeadInterest(chatId: String) {
        if (_uiState.value.typingChatId == chatId) return
        val current = _uiState.value.gameState
        val chat = current.activeChats.firstOrNull { it.id == chatId } ?: return
        if (!chat.isOrderLead || chat.isClosed) return

        val now = System.currentTimeMillis()
        val firstName = chat.customer.name.substringBefore(" ")
        val playerMsg = com.stradale.game.model.ChatMessage(
            id = java.util.UUID.randomUUID().toString(),
            fromPlayer = true,
            text = "Oi $firstName! Ainda estou garimpando a ${chat.carName} pra você. Segue procurando?",
            timestampMillis = now
        )
        val chatsWithMsg = current.activeChats.map { c ->
            if (c.id == chatId) c.copy(messages = c.messages + playerMsg, hasUnread = false) else c
        }
        persistAndUpdate(current.copy(activeChats = chatsWithMsg))
        _uiState.update { it.copy(typingChatId = chatId) }

        viewModelScope.launch {
            delay(850L)
            val latest = _uiState.value.gameState
            val latestChat = latest.activeChats.firstOrNull { it.id == chatId }
            if (latestChat == null) {
                _uiState.update { it.copy(typingChatId = null) }
                return@launch
            }
            val elapsedMinutes = ((System.currentTimeMillis() - latestChat.createdAtMillis) / 60_000L).coerceAtLeast(0L)
            val stillWaitingChance = when {
                elapsedMinutes <= 5L -> 90
                elapsedMinutes <= 15L -> 75
                else -> 52
            }
            val stillWaiting = kotlin.random.Random.nextInt(100) < stillWaitingChance
            val updatedChats = latest.activeChats.map { c ->
                if (c.id != chatId) {
                    c
                } else if (stillWaiting) {
                    val reply = com.stradale.game.model.ChatMessage(
                        id = java.util.UUID.randomUUID().toString(),
                        fromPlayer = false,
                        text = "Sim, continuo no aguardo! Assim que chegar no seu estoque me avisa aqui que a gente fecha!",
                        timestampMillis = System.currentTimeMillis()
                    )
                    c.copy(mood = "Ainda procurando", messages = c.messages + reply, hasUnread = false)
                } else {
                    val reply = com.stradale.game.model.ChatMessage(
                        id = java.util.UUID.randomUUID().toString(),
                        fromPlayer = false,
                        text = "Acabei fechando em outra loja agora há pouco 😅 Obrigado pela atenção, na próxima eu te chamo!",
                        timestampMillis = System.currentTimeMillis()
                    )
                    c.copy(isOrderLead = false, isClosed = true, mood = "Comprou fora", messages = c.messages + reply, hasUnread = false)
                }
            }
            persistAndUpdate(latest.copy(activeChats = updatedChats))
            _uiState.update { it.copy(typingChatId = null) }
        }
    }

    fun sendChatCounterOffer(
        chatId: String,
        offerPrice: Long,
        tactic: com.stradale.game.model.ChatTactic,
        useIpva: Boolean,
        useSuperLucro: Boolean
    ) {
        if (_uiState.value.typingChatId == chatId) return
        val current = _uiState.value.gameState
        val chat = current.activeChats.firstOrNull { it.id == chatId } ?: return
        val car = current.ownedCars.firstOrNull { it.instanceId == chat.ownedCarId && !it.inCollection } ?: return
        if (chat.isClosed) return

        val applyIpva = useIpva && current.ipvaCount > 0
        val applySuperLucro = useSuperLucro && current.superLucroCount > 0
        val now = System.currentTimeMillis()
        val priceFormatted = CurrencyFormatter.formatFullBrl(offerPrice)

        val playerText = when (tactic) {
            com.stradale.game.model.ChatTactic.PROCEDENCIA ->
                "Esse carro tem laudo cautelar 100% aprovado e revisão em dia. Por $priceFormatted vale cada centavo!"
            com.stradale.game.model.ChatTactic.TANQUE_TRANSFERENCIA ->
                "Fechando hoje por $priceFormatted eu ainda te dou o tanque cheio e a transferência por minha conta!"
            com.stradale.game.model.ChatTactic.GARANTIA_1_ANO ->
                "Faço por $priceFormatted e coloco 1 ano de garantia total de motor e câmbio no contrato!"
            com.stradale.game.model.ChatTactic.URGENCIA ->
                "Olha, tem outro interessado vindo ver esse carro ainda hoje. Consigo segurar pra você por $priceFormatted se fechar agora!"
            com.stradale.game.model.ChatTactic.NONE ->
                "Que tal fecharmos por $priceFormatted?"
        } + if (applyIpva) " E já entrego com o IPVA Pago!" else ""

        val tacticTag = buildList {
            if (tactic != com.stradale.game.model.ChatTactic.NONE) add(tactic.shortTitle)
            if (applyIpva) add("IPVA Pago")
            if (applySuperLucro) add("Super Lucro 1,5×")
        }.joinToString(" · ").ifBlank { null }

        val playerMsg = com.stradale.game.model.ChatMessage(
            id = java.util.UUID.randomUUID().toString(),
            fromPlayer = true,
            text = playerText,
            proposedPrice = offerPrice,
            tacticLabel = tacticTag,
            timestampMillis = now
        )

        // Immediately show player's message and start "digitando..." indicator
        val chatsWithPlayerMsg = current.activeChats.map { c ->
            if (c.id == chatId) c.copy(messages = c.messages + playerMsg, hasUnread = false) else c
        }
        val stateAfterSend = current.copy(
            ipvaCount = if (applyIpva) (current.ipvaCount - 1).coerceAtLeast(0) else current.ipvaCount,
            superLucroCount = if (applySuperLucro) (current.superLucroCount - 1).coerceAtLeast(0) else current.superLucroCount,
            activeChats = chatsWithPlayerMsg
        )
        persistAndUpdate(stateAfterSend)
        _uiState.update { it.copy(typingChatId = chatId) }

        viewModelScope.launch {
            delay(750L)

            val latestState = _uiState.value.gameState
            val latestChat = latestState.activeChats.firstOrNull { it.id == chatId }
            val latestCar = latestState.ownedCars.firstOrNull { it.instanceId == chat.ownedCarId && !it.inCollection }
            if (latestChat == null || latestCar == null) {
                _uiState.update { it.copy(typingChatId = null) }
                return@launch
            }

            val baseChance = StradaleEngine.calculateClosingChance(
                offer = latestChat.customer.copy(baseOfferPrice = latestChat.customerCounterOffer),
                askingPrice = offerPrice,
                useIpva = applyIpva,
                employeeBonusPercent = StradaleEngine.employeeClosingBonus(latestState) + 8
            )
            val totalChance = (baseChance + tactic.bonusChancePercent).coerceIn(5, 98)
            val accepted = offerPrice <= latestChat.customerCounterOffer || kotlin.random.Random.nextInt(100) < totalChance

            if (accepted) {
                val rawProfit = (offerPrice - latestCar.purchasePrice) - tactic.costBrl
                val finalProfit = if (applySuperLucro && rawProfit > 0L) (rawProfit * 1.5).toLong() else rawProfit
                val effectiveSalePrice = latestCar.purchasePrice + finalProfit
                val trophiesEarned = if (latestChat.customer.isSpecialVip) 3 else 1
                val newSales = latestState.totalSales + 1
                val hitChallenge50 = !latestState.challenge50Claimed && newSales >= StradaleEngine.CHALLENGE_50_TARGET
                val extraPistons = if (hitChallenge50) StradaleEngine.CHALLENGE_50_PISTONS_REWARD else 0

                val record = com.stradale.game.model.SaleRecord(
                    id = java.util.UUID.randomUUID().toString(),
                    carName = latestChat.carName,
                    customerName = latestChat.customer.name,
                    salePrice = effectiveSalePrice,
                    profit = finalProfit,
                    usedIpva = applyIpva,
                    usedSuperLucro = applySuperLucro,
                    timestampMillis = System.currentTimeMillis()
                )
                val interim = latestState.copy(
                    cash = latestState.cash + effectiveSalePrice,
                    pistons = latestState.pistons + extraPistons,
                    totalSales = newSales,
                    totalRevenue = latestState.totalRevenue + effectiveSalePrice,
                    totalProfit = latestState.totalProfit + finalProfit,
                    trophies = latestState.trophies + trophiesEarned,
                    challenge50Claimed = latestState.challenge50Claimed || hitChallenge50,
                    ownedCars = latestState.ownedCars.filterNot { it.instanceId == latestCar.instanceId },
                    activeChats = latestState.activeChats.filterNot { it.id == chatId },
                    recentSales = (listOf(record) + latestState.recentSales).take(20)
                )
                val newPat = StradaleEngine.calculatePatrimonio(interim)
                val updated = interim.copy(patrimonioHistory = (interim.patrimonioHistory + newPat).takeLast(24))
                persistAndUpdate(updated)
                _uiState.update {
                    it.copy(
                        typingChatId = null,
                        showChatHub = false,
                        selectedChatId = null,
                        saleResultOverlay = SaleResultOverlay.Sold(
                            carModelId = latestCar.modelId,
                            carName = latestChat.carName,
                            customerName = latestChat.customer.name,
                            customerAvatarColorHex = latestChat.customer.avatarColorHex,
                            purchasePrice = latestCar.purchasePrice,
                            salePrice = effectiveSalePrice,
                            profit = finalProfit,
                            trophiesEarned = trophiesEarned,
                            usedIpva = applyIpva,
                            usedSuperLucro = applySuperLucro,
                            unlockedChallenge50 = hitChallenge50,
                            newTotalSales = newSales,
                            newCash = updated.cash,
                            newPatrimonio = newPat
                        )
                    )
                }
                return@launch
            }

            // Rejected round: advance patience, bump customer's counter-offer, and craft contextual reply
            val roundStep = if (tactic.risksExtraPatience && kotlin.random.Random.nextInt(100) < 45) 2 else 1
            val nextRound = latestChat.round + roundStep
            val isNowClosed = nextRound > latestChat.maxRounds

            val bumpFactor = when (tactic) {
                com.stradale.game.model.ChatTactic.GARANTIA_1_ANO -> 0.58
                com.stradale.game.model.ChatTactic.TANQUE_TRANSFERENCIA -> 0.52
                com.stradale.game.model.ChatTactic.PROCEDENCIA -> 0.45
                else -> 0.40
            }
            val rawBump = latestChat.customerCounterOffer + ((offerPrice - latestChat.customerCounterOffer) * bumpFactor).toLong()
            val bumpedCounter = ((rawBump / 500.0).toLong() * 500L)
                .coerceAtLeast(latestChat.customerCounterOffer + 500L)
                .coerceAtMost((offerPrice - 500L).coerceAtLeast(latestChat.customerCounterOffer))

            val nextMood = when {
                isNowClosed -> "Sem acordo"
                roundStep == 2 -> "Impaciente"
                nextRound == latestChat.maxRounds -> "Última chance"
                nextRound == 3 -> "Firme"
                else -> "Pensando"
            }

            val bumpedFmt = CurrencyFormatter.formatFullBrl(bumpedCounter)
            val replyText = if (isNowClosed) {
                if (tactic == com.stradale.game.model.ChatTactic.URGENCIA) {
                    "Não gosto de fechar na pressão. Pode vender pro outro interessado, vou continuar procurando!"
                } else {
                    "Poxa, realmente passa do meu orçamento. Vou continuar pesquisando outras opções, obrigado!"
                }
            } else {
                when (tactic) {
                    com.stradale.game.model.ChatTactic.GARANTIA_1_ANO ->
                        "A garantia de 1 ano ajuda bastante! Consigo esticar até $bumpedFmt. Fecha comigo?"
                    com.stradale.game.model.ChatTactic.TANQUE_TRANSFERENCIA ->
                        "Gostei do tanque cheio + transferência! Subo minha proposta pra $bumpedFmt, o que acha?"
                    com.stradale.game.model.ChatTactic.PROCEDENCIA ->
                        "Bom saber que o laudo tá aprovado. Consigo melhorar pra $bumpedFmt — vamos fechar?"
                    com.stradale.game.model.ChatTactic.URGENCIA ->
                        if (roundStep == 2) {
                            "Calma lá, não vou pagar acima do que posso só por pressa. Meu máximo agora é $bumpedFmt."
                        } else {
                            "Não quero perder esse carro, mas ainda tá salgado... chego em $bumpedFmt agora!"
                        }
                    com.stradale.game.model.ChatTactic.NONE ->
                        "Ainda está um pouco acima pra mim... consigo subir até $bumpedFmt. Fechamos?"
                }
            }

            val replyMsg = com.stradale.game.model.ChatMessage(
                id = java.util.UUID.randomUUID().toString(),
                fromPlayer = false,
                text = replyText,
                proposedPrice = if (isNowClosed) null else bumpedCounter,
                timestampMillis = System.currentTimeMillis()
            )

            val updatedChats = latestState.activeChats.map { c ->
                if (c.id == chatId) {
                    c.copy(
                        lastAskingPrice = offerPrice,
                        customerCounterOffer = if (isNowClosed) c.customerCounterOffer else bumpedCounter,
                        round = nextRound.coerceAtMost(c.maxRounds),
                        mood = nextMood,
                        isClosed = isNowClosed,
                        hasUnread = false,
                        messages = c.messages + replyMsg
                    )
                } else c
            }
            persistAndUpdate(latestState.copy(activeChats = updatedChats))
            _uiState.update { it.copy(typingChatId = null) }
        }
    }

    fun signInWithGoogleFirebase(activity: android.app.Activity) {
        if (_uiState.value.isSigningInWithGoogle) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSigningInWithGoogle = true) }
            val result = com.stradale.game.data.FirebaseSyncManager.signInWithGoogle(activity)
            result.fold(
                onSuccess = { account ->
                    val cloudState = com.stradale.game.data.FirebaseSyncManager.loadStateFromCloud()
                    val current = _uiState.value.gameState
                    val baseState = if (cloudState != null && cloudState.totalSales > current.totalSales) {
                        cloudState
                    } else current

                    val bonus = if (!baseState.googleBonusClaimed) 100_000L else 0L
                    val updated = baseState.copy(
                        playerName = account.displayName.take(24),
                        googleEmail = account.email,
                        customPhotoPath = account.localPhotoPath ?: baseState.customPhotoPath,
                        cash = baseState.cash + bonus,
                        googleBonusClaimed = true
                    )
                    val newPat = StradaleEngine.calculatePatrimonio(updated)
                    val withHist = updated.copy(
                        patrimonioHistory = (updated.patrimonioHistory + newPat).takeLast(24)
                    )
                    persistAndUpdate(withHist)
                    _uiState.update { it.copy(isSigningInWithGoogle = false) }
                    val msg = if (bonus > 0L) {
                        "Conectado ao Google via Firebase! Selo Verificado + R$ 100 mil!"
                    } else {
                        "Conta Google sincronizada com o Firebase!"
                    }
                    showFeedback(msg, true)
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isSigningInWithGoogle = false) }
                    showFeedback("Login Google cancelado ou indisponível: ${err.localizedMessage ?: "tente novamente"}", false)
                }
            )
        }
    }

    private fun persistAndUpdate(newState: GameState) {
        _uiState.update { it.copy(gameState = newState) }
        viewModelScope.launch {
            repository.saveState(newState)
            com.stradale.game.data.FirebaseSyncManager.syncStateToCloud(newState)
        }
    }

    private fun showFeedback(message: String, isPositive: Boolean) {
        _uiState.update { it.copy(feedbackBanner = FeedbackBanner(message, isPositive)) }
    }
}
