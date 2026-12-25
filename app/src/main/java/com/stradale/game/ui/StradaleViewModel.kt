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
    val showChatHub: Boolean = false,
    val selectedChatId: String? = null,
    val isSigningInWithGoogle: Boolean = false,
    val marketSearchQuery: String = "",
    val showTrophyRoadSheet: Boolean = false,
    val isCheckingUpdate: Boolean = false,
    val updateResult: UpdateCheckResult? = null,
    val isDownloadingUpdate: Boolean = false,
    val downloadProgress: Float = 0f,
    val downloadedApkPath: String? = null,
    val feedbackBanner: FeedbackBanner? = null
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

    fun dismissSaleResult() {
        _uiState.update { it.copy(saleResultOverlay = null) }
    }

    fun submitProposal(
        offer: CustomerOffer,
        car: OwnedCar,
        askingPrice: Long,
        useIpva: Boolean,
        useSuperLucro: Boolean
    ) {
        val currentGame = _uiState.value.gameState
        val applyIpva = useIpva && currentGame.ipvaCount > 0
        val applySuperLucro = useSuperLucro && currentGame.superLucroCount > 0
        val carName = CarCatalog.findById(car.modelId)?.name ?: offer.requestedModelName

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
                    maxRounds = 3,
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

    fun sendChatCounterOffer(chatId: String, offerPrice: Long, useIpva: Boolean) {
        val current = _uiState.value.gameState
        val chat = current.activeChats.firstOrNull { it.id == chatId } ?: return
        val car = current.ownedCars.firstOrNull { it.instanceId == chat.ownedCarId && !it.inCollection } ?: return

        val applyIpva = useIpva && current.ipvaCount > 0
        val nextIpva = if (applyIpva) current.ipvaCount - 1 else current.ipvaCount
        val now = System.currentTimeMillis()

        val playerMsg = com.stradale.game.model.ChatMessage(
            id = java.util.UUID.randomUUID().toString(),
            fromPlayer = true,
            text = if (applyIpva) {
                "Consigo fechar por ${CurrencyFormatter.formatFullBrl(offerPrice)} já com o IPVA Pago!"
            } else {
                "Que tal fecharmos por ${CurrencyFormatter.formatFullBrl(offerPrice)}?"
            },
            proposedPrice = offerPrice,
            timestampMillis = now
        )

        val chance = StradaleEngine.calculateClosingChance(
            offer = chat.customer.copy(baseOfferPrice = chat.customerCounterOffer),
            askingPrice = offerPrice,
            useIpva = applyIpva,
            employeeBonusPercent = StradaleEngine.employeeClosingBonus(current) + 8
        )

        val accepted = offerPrice <= chat.customerCounterOffer || kotlin.random.Random.nextInt(100) < chance
        if (accepted) {
            val profit = offerPrice - car.purchasePrice
            val trophiesEarned = if (chat.customer.isSpecialVip) 3 else 1
            val newSales = current.totalSales + 1
            val hitChallenge50 = !current.challenge50Claimed && newSales >= StradaleEngine.CHALLENGE_50_TARGET
            val extraPistons = if (hitChallenge50) StradaleEngine.CHALLENGE_50_PISTONS_REWARD else 0
            val record = com.stradale.game.model.SaleRecord(
                id = java.util.UUID.randomUUID().toString(),
                carName = chat.carName,
                customerName = chat.customer.name,
                salePrice = offerPrice,
                profit = profit,
                usedIpva = applyIpva,
                usedSuperLucro = false,
                timestampMillis = now
            )
            val interim = current.copy(
                cash = current.cash + offerPrice,
                pistons = current.pistons + extraPistons,
                ipvaCount = nextIpva,
                totalSales = newSales,
                totalRevenue = current.totalRevenue + offerPrice,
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
                        salePrice = offerPrice,
                        profit = profit,
                        trophiesEarned = trophiesEarned,
                        usedIpva = applyIpva,
                        usedSuperLucro = false,
                        unlockedChallenge50 = hitChallenge50,
                        newTotalSales = newSales,
                        newCash = updated.cash,
                        newPatrimonio = newPat
                    )
                )
            }
            return
        }

        // Not accepted yet: either counter back or close chat if maxRounds reached
        val nextRound = chat.round + 1
        val isNowClosed = nextRound > chat.maxRounds
        val bumpedCounter = (((chat.customerCounterOffer + offerPrice) / 2.0) / 500.0).toLong() * 500L
        val replyMsg = if (isNowClosed) {
            com.stradale.game.model.ChatMessage(
                id = java.util.UUID.randomUUID().toString(),
                fromPlayer = false,
                text = "Poxa, realmente passa do meu limite. Vou continuar procurando, obrigado!",
                timestampMillis = now + 500L
            )
        } else {
            com.stradale.game.model.ChatMessage(
                id = java.util.UUID.randomUUID().toString(),
                fromPlayer = false,
                text = "Ainda está um pouco acima pra mim... consigo subir até ${CurrencyFormatter.formatFullBrl(bumpedCounter)}. Fechamos?",
                proposedPrice = bumpedCounter,
                timestampMillis = now + 500L
            )
        }

        val updatedChats = current.activeChats.map { c ->
            if (c.id == chatId) {
                c.copy(
                    lastAskingPrice = offerPrice,
                    customerCounterOffer = if (isNowClosed) c.customerCounterOffer else bumpedCounter,
                    round = nextRound.coerceAtMost(c.maxRounds),
                    isClosed = isNowClosed,
                    hasUnread = false,
                    messages = c.messages + playerMsg + replyMsg
                )
            } else c
        }
        persistAndUpdate(current.copy(ipvaCount = nextIpva, activeChats = updatedChats))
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
