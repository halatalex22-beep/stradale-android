package com.stradale.game.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.stradale.game.data.CarCatalog
import com.stradale.game.data.GameRepository
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.BoostType
import com.stradale.game.model.CarModel
import com.stradale.game.model.CustomerOffer
import com.stradale.game.model.GameState
import com.stradale.game.model.OwnedCar
import com.stradale.game.model.ProposalOutcome
import com.stradale.game.util.CurrencyFormatter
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
    RANKING("Ranking")
}

data class StradaleUiState(
    val isLoading: Boolean = true,
    val selectedTab: AppTab = AppTab.VENDAS,
    val gameState: GameState = StradaleEngine.createInitialState(),
    val currentCustomer: CustomerOffer? = null,
    val dismissedHistory: List<CustomerOffer> = emptyList(),
    val negotiatingCustomer: CustomerOffer? = null,
    val marketSearchQuery: String = "",
    val showTrophyRoadSheet: Boolean = false,
    val feedbackBanner: FeedbackBanner? = null
)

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
            val firstCustomer = StradaleEngine.generateCustomer(loaded)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    gameState = loaded,
                    currentCustomer = firstCustomer
                )
            }
        }

        // Periodic passive income & gentle market fluctuation every 45 seconds
        viewModelScope.launch {
            while (isActive) {
                delay(45_000L)
                val current = _uiState.value.gameState
                if (!_uiState.value.isLoading) {
                    val (withIncome, earned) = StradaleEngine.collectPassiveIncome(current)
                    val fluctuated = StradaleEngine.fluctuateMarketPrices(withIncome)
                    persistAndUpdate(fluctuated)
                    if (earned > 0L) {
                        showFeedback("Sua equipe gerou +${CurrencyFormatter.formatCompactBrl(earned)} em vendas!", true)
                    }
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
            showFeedback("Nenhum cliente dispensado para voltar.", false)
            return
        }
        if (state.gameState.undoCount <= 0) {
            showFeedback("Sem usos de Voltar. Compre mais na aba Loja com Pistões!", false)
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

    fun submitProposal(
        offer: CustomerOffer,
        car: OwnedCar,
        askingPrice: Long,
        useIpva: Boolean,
        useSuperLucro: Boolean
    ) {
        val currentGame = _uiState.value.gameState
        val outcome = StradaleEngine.evaluateProposal(
            state = currentGame,
            offer = offer,
            car = car,
            askingPrice = askingPrice,
            useIpva = useIpva,
            useSuperLucro = useSuperLucro
        )

        when (outcome) {
            is ProposalOutcome.Accepted -> {
                val nextCustomer = StradaleEngine.generateCustomer(outcome.updatedState)
                persistAndUpdate(outcome.updatedState)
                _uiState.update {
                    it.copy(
                        negotiatingCustomer = null,
                        currentCustomer = nextCustomer
                    )
                }
                val bonusNote = if (outcome.unlockedChallenge50) {
                    " 🏆 Desafio 50 vendas concluído (+10.000 Pistões)!"
                } else ""
                val profitText = CurrencyFormatter.formatCompactBrl(outcome.profit)
                showFeedback(
                    "Vendido! Você lucrou $profitText (+${outcome.trophiesEarned} 🏆)$bonusNote",
                    true
                )
            }
            is ProposalOutcome.Rejected -> {
                val nextCustomer = StradaleEngine.generateCustomer(outcome.updatedState)
                persistAndUpdate(outcome.updatedState)
                _uiState.update {
                    it.copy(
                        negotiatingCustomer = null,
                        currentCustomer = nextCustomer
                    )
                }
                showFeedback(outcome.reason, false)
            }
            is ProposalOutcome.Defaulted -> {
                val nextCustomer = StradaleEngine.generateCustomer(outcome.updatedState)
                persistAndUpdate(outcome.updatedState)
                _uiState.update {
                    it.copy(
                        negotiatingCustomer = null,
                        currentCustomer = nextCustomer
                    )
                }
                showFeedback(
                    "Calote! ${offer.name} cancelou o pagamento e gerou prejuízo de ${CurrencyFormatter.formatCompactBrl(outcome.penalty)}.",
                    false
                )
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
        showFeedback("${model.name} adicionado ao seu estoque!", true)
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
        showFeedback("${boostType.title} adquirido!", true)
    }

    fun claimTrophyStage(stageNumber: Int) {
        val current = _uiState.value.gameState
        val updated = StradaleEngine.claimTrophyStage(current, stageNumber) ?: return
        persistAndUpdate(updated)
        showFeedback("Recompensa da etapa $stageNumber resgatada!", true)
    }

    fun updateStoreName(newName: String) {
        val trimmed = newName.trim().take(28)
        if (trimmed.isEmpty()) return
        val updated = _uiState.value.gameState.copy(playerStoreName = trimmed)
        persistAndUpdate(updated)
        showFeedback("Nome da loja atualizado para $trimmed.", true)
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

    private fun persistAndUpdate(newState: GameState) {
        _uiState.update { it.copy(gameState = newState) }
        viewModelScope.launch {
            repository.saveState(newState)
        }
    }

    private fun showFeedback(message: String, isPositive: Boolean) {
        _uiState.update { it.copy(feedbackBanner = FeedbackBanner(message, isPositive)) }
    }
}
