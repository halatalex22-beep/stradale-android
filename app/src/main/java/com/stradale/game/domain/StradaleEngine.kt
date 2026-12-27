package com.stradale.game.domain

import com.stradale.game.data.CarCatalog
import com.stradale.game.model.BoostType
import com.stradale.game.model.CarModel
import com.stradale.game.model.CarRarity
import com.stradale.game.model.CustomerOffer
import com.stradale.game.model.GameState
import com.stradale.game.model.LeaderboardEntry
import com.stradale.game.model.OwnedCar
import com.stradale.game.model.ProposalOutcome
import com.stradale.game.model.SaleRecord
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.random.Random

object StradaleEngine {

    const val CHALLENGE_50_TARGET = 50
    const val CHALLENGE_50_PISTONS_REWARD = 10_000
    const val IPVA_CHANCE_BONUS = 15
    const val SUPER_LUCRO_MULTIPLIER = 1.5

    fun createInitialState(nowMillis: Long = System.currentTimeMillis()): GameState {
        val starterOwned = CarCatalog.starterCarIds.mapIndexedNotNull { idx, modelId ->
            val model = CarCatalog.findById(modelId) ?: return@mapIndexedNotNull null
            OwnedCar(
                instanceId = "starter-$idx-$modelId",
                modelId = model.id,
                purchasePrice = model.basePrice,
                currentValuation = model.basePrice,
                inCollection = false,
                acquiredAtMillis = nowMillis - (6 - idx) * 60_000L
            )
        }
        val initialPatrimonio = 125_000L + starterOwned.sumOf { it.currentValuation }
        return GameState(
            playerStoreName = "Minha Loja Stradale",
            cash = 125_000L,
            pistons = 1_000,
            ipvaCount = 30,
            superLucroCount = 30,
            undoCount = 20,
            ownedCars = starterOwned,
            patrimonioHistory = listOf(initialPatrimonio - 12_000L, initialPatrimonio - 4_000L, initialPatrimonio),
            hasSeenOnboarding = false
        )
    }

    fun calculatePatrimonio(state: GameState): Long =
        state.cash + state.ownedCars.sumOf { it.currentValuation } + totalBusinessValuation(state)

    fun calculatePlayerLevel(totalSales: Int): Int = when {
        totalSales >= 80 -> 8
        totalSales >= 60 -> 7
        totalSales >= 45 -> 6
        totalSales >= 30 -> 5
        totalSales >= 18 -> 4
        totalSales >= 10 -> 3
        totalSales >= 4 -> 2
        else -> 1
    }

    fun salesNeededForNextLevel(totalSales: Int): Int? = when {
        totalSales < 4 -> 4 - totalSales
        totalSales < 10 -> 10 - totalSales
        totalSales < 18 -> 18 - totalSales
        totalSales < 30 -> 30 - totalSales
        totalSales < 45 -> 45 - totalSales
        totalSales < 60 -> 60 - totalSales
        totalSales < 80 -> 80 - totalSales
        else -> null
    }

    fun employeeClosingBonus(state: GameState): Int {
        val empBonus = CarCatalog.employees
            .filter { it.id in state.hiredEmployeeIds }
            .sumOf { it.closingBonusPercent }
        val bizBonus = CarCatalog.businesses
            .filter { (state.ownedBusinesses[it.id] ?: 0) > 0 }
            .sumOf { it.closingBonusPercent }
        return empBonus + bizBonus
    }

    fun employeePassiveIncomePerMinute(state: GameState): Long {
        val empIncome = CarCatalog.employees
            .filter { it.id in state.hiredEmployeeIds }
            .sumOf { it.passiveCashPerMinute }
        return empIncome + totalBusinessNetPerCycle(state)
    }

    fun generateCustomer(state: GameState, random: Random = Random.Default): CustomerOffer {
        val stockCars = state.ownedCars.filter { !it.inCollection }
        val level = calculatePlayerLevel(state.totalSales)
        val unlockedCatalog = CarCatalog.cars.filter { it.minLevel <= level + 1 }

        // 75% chance customer wants a car currently in stock (when stock is non-empty)
        val targetModel: CarModel = if (stockCars.isNotEmpty() && random.nextDouble() < 0.78) {
            val chosen = stockCars[random.nextInt(stockCars.size)]
            CarCatalog.findById(chosen.modelId) ?: CarCatalog.cars.first()
        } else {
            val pool = unlockedCatalog.ifEmpty { CarCatalog.cars }
            pool[random.nextInt(pool.size)]
        }

        val (customerName, avatarColor) = CarCatalog.customerProfiles[random.nextInt(CarCatalog.customerProfiles.size)]
        val initials = customerName.split(" ")
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")

        val isVip = random.nextDouble() < 0.18
        val marketFactor = if (isVip) {
            1.08 + random.nextDouble() * 0.10 // +8% to +18% above market
        } else {
            0.96 + random.nextDouble() * 0.16 // -4% to +12% around market
        }

        val matchingOwned = stockCars.firstOrNull { it.modelId == targetModel.id }
        val referenceValue = matchingOwned?.currentValuation ?: targetModel.basePrice
        val baseOffer = ((referenceValue * marketFactor) / 500.0).roundToLong() * 500L
        val maxWilling = ((baseOffer * (1.28 + random.nextDouble() * 0.14)) / 500.0).roundToLong() * 500L

        val (marginTitle, marginSubtitle) = when {
            marketFactor >= 1.07 -> "Acima FIPE" to "Boa margem"
            marketFactor >= 1.00 -> "Preço justo" to "Equilibrado"
            else -> "Oferta baixa" to "Contra-proposta"
        }

        val riskRoll = random.nextDouble()
        val (trustTitle, riskPercent) = when {
            isVip || riskRoll < 0.70 -> "Confiável" to 0
            riskRoll < 0.90 -> "Moderado" to 4
            else -> "Alto risco" to 10
        }

        val ownedMatch = state.ownedCars.firstOrNull { !it.inCollection && it.modelId == targetModel.id }
        val effectiveBase = ownedMatch?.currentValuation?.coerceAtLeast(targetModel.basePrice) ?: targetModel.basePrice

        // ~35% of customers bring a cheaper car as a Trade-In ("Troca + PIX")
        val tradeCandidates = CarCatalog.cars.filter {
            it.id != targetModel.id && it.basePrice <= (effectiveBase * 0.72).toLong()
        }
        val rollPayment = random.nextInt(100)
        val tradeInCar = if (tradeCandidates.isNotEmpty() && rollPayment < 35) {
            tradeCandidates[random.nextInt(tradeCandidates.size)]
        } else null

        val paymentMethod = when {
            tradeInCar != null -> "Troca + PIX"
            rollPayment < 68 -> "PIX à vista"
            else -> "Financiamento"
        }
        val financingBump = if (paymentMethod == "Financiamento") 1.05 else 1.0
        val scaleRatio = effectiveBase.toDouble() / targetModel.basePrice.coerceAtLeast(1L).toDouble()
        val adjustedBaseOffer = (((baseOffer * scaleRatio * financingBump) / 500.0).roundToLong() * 500L)
        val adjustedMaxWilling = (((adjustedBaseOffer * 1.24) / 500.0).roundToLong() * 500L)
        val tradeAllowance = tradeInCar?.let { ((it.basePrice * 0.84) / 500.0).roundToLong() * 500L } ?: 0L

        return CustomerOffer(
            id = UUID.randomUUID().toString(),
            name = customerName,
            initials = initials,
            avatarColorHex = avatarColor,
            requestedModelId = targetModel.id,
            requestedModelName = targetModel.name,
            isSpecialVip = isVip,
            marketMarginTitle = marginTitle,
            marketMarginSubtitle = marginSubtitle,
            trustTitle = trustTitle,
            defaultRiskPercent = riskPercent,
            baseOfferPrice = max(5_000L, adjustedBaseOffer),
            maxWillingPrice = max(adjustedBaseOffer + 2_000L, adjustedMaxWilling),
            paymentMethod = paymentMethod,
            tradeInModelId = tradeInCar?.id,
            tradeInModelName = tradeInCar?.name,
            tradeInAllowance = tradeAllowance
        )
    }

    fun calculateClosingChance(
        offer: CustomerOffer,
        askingPrice: Long,
        useIpva: Boolean,
        employeeBonusPercent: Int = 0
    ): Int {
        val basePrice = max(1L, offer.baseOfferPrice).toDouble()
        val markupRatio = ((askingPrice - offer.baseOfferPrice).toDouble() / basePrice).coerceAtLeast(0.0)
        // 0% markup -> ~88% base chance; +20% markup -> ~56%; +40% markup -> ~24%
        val baseChance = (88.0 - markupRatio * 160.0).roundToInt()
        val ipvaBonus = if (useIpva) IPVA_CHANCE_BONUS else 0
        return (baseChance + ipvaBonus + employeeBonusPercent).coerceIn(8, 98)
    }

    fun calculatePotentialProfit(
        car: OwnedCar,
        askingPrice: Long,
        useSuperLucro: Boolean
    ): Long {
        val rawProfit = askingPrice - car.purchasePrice
        return if (useSuperLucro && rawProfit > 0L) {
            (rawProfit * SUPER_LUCRO_MULTIPLIER).roundToLong()
        } else {
            rawProfit
        }
    }

    fun evaluateProposal(
        state: GameState,
        offer: CustomerOffer,
        car: OwnedCar,
        askingPrice: Long,
        useIpva: Boolean,
        useSuperLucro: Boolean,
        extraChanceBonus: Int = 0,
        reduceDefaultRisk: Boolean = false,
        acceptTradeIn: Boolean = false,
        random: Random = Random.Default,
        nowMillis: Long = System.currentTimeMillis()
    ): ProposalOutcome {
        val applyIpva = useIpva && state.ipvaCount > 0
        val applySuperLucro = useSuperLucro && state.superLucroCount > 0

        val closingChance = (calculateClosingChance(
            offer = offer,
            askingPrice = askingPrice,
            useIpva = applyIpva,
            employeeBonusPercent = employeeClosingBonus(state)
        ) + extraChanceBonus).coerceIn(8, 98)

        val nextIpva = if (applyIpva) state.ipvaCount - 1 else state.ipvaCount
        val nextSuperLucro = if (applySuperLucro) state.superLucroCount - 1 else state.superLucroCount

        // Check calote (default) risk first if customer has risk > 0 (Laudo Cautelar halves risk)
        val effectiveRisk = if (reduceDefaultRisk) offer.defaultRiskPercent / 2 else offer.defaultRiskPercent
        if (effectiveRisk > 0 && random.nextInt(100) < effectiveRisk) {
            val penalty = (car.purchasePrice * 0.08).roundToLong().coerceAtMost(state.cash)
            val updated = state.copy(
                cash = max(0L, state.cash - penalty),
                ipvaCount = nextIpva,
                superLucroCount = nextSuperLucro
            )
            return ProposalOutcome.Defaulted(updatedState = updated, penalty = penalty)
        }

        val accepted = random.nextInt(100) < closingChance
        if (!accepted) {
            val updated = state.copy(
                ipvaCount = nextIpva,
                superLucroCount = nextSuperLucro
            )
            return ProposalOutcome.Rejected(
                updatedState = updated,
                reason = "${offer.name} achou o valor alto demais e foi para o Chat esperando uma contraproposta."
            )
        }

        val rawProfit = askingPrice - car.purchasePrice
        val bonusProfit = if (applySuperLucro && rawProfit > 0L) {
            (rawProfit * (SUPER_LUCRO_MULTIPLIER - 1.0)).roundToLong()
        } else {
            0L
        }
        val finalProfit = rawProfit + bonusProfit
        val totalDealValue = askingPrice + bonusProfit

        val tradeInModel = if (acceptTradeIn && offer.tradeInModelId != null) {
            CarCatalog.findById(offer.tradeInModelId)
        } else null

        val cashReceived = if (tradeInModel != null) {
            (totalDealValue - offer.tradeInAllowance).coerceAtLeast(0L)
        } else {
            totalDealValue
        }

        val tradeInOwnedCar = tradeInModel?.let { tm ->
            OwnedCar(
                instanceId = "tradein-${UUID.randomUUID()}",
                modelId = tm.id,
                purchasePrice = offer.tradeInAllowance.coerceAtLeast(1_000L),
                currentValuation = tm.basePrice,
                inCollection = false,
                acquiredAtMillis = nowMillis
            )
        }

        val remainingCars = state.ownedCars.filterNot { it.instanceId == car.instanceId }
        val updatedGarage = if (tradeInOwnedCar != null) listOf(tradeInOwnedCar) + remainingCars else remainingCars
        val newSales = state.totalSales + 1
        val trophiesEarned = if (offer.isSpecialVip) 3 else 1

        val hitChallenge50 = !state.challenge50Claimed && newSales >= CHALLENGE_50_TARGET
        val extraPistons = if (hitChallenge50) CHALLENGE_50_PISTONS_REWARD else 0

        val record = SaleRecord(
            id = UUID.randomUUID().toString(),
            carName = CarCatalog.findById(car.modelId)?.name ?: offer.requestedModelName,
            customerName = offer.name,
            salePrice = totalDealValue,
            profit = finalProfit,
            usedIpva = applyIpva,
            usedSuperLucro = applySuperLucro,
            timestampMillis = nowMillis
        )

        val interimState = state.copy(
            cash = state.cash + cashReceived,
            pistons = state.pistons + extraPistons,
            ipvaCount = nextIpva,
            superLucroCount = nextSuperLucro,
            totalSales = newSales,
            totalRevenue = state.totalRevenue + totalDealValue,
            totalProfit = state.totalProfit + finalProfit,
            trophies = state.trophies + trophiesEarned,
            challenge50Claimed = state.challenge50Claimed || hitChallenge50,
            ownedCars = updatedGarage,
            recentSales = (listOf(record) + state.recentSales).take(20)
        )

        val newPatrimonio = calculatePatrimonio(interimState)
        val updatedState = interimState.copy(
            patrimonioHistory = (interimState.patrimonioHistory + newPatrimonio).takeLast(24)
        )

        return ProposalOutcome.Accepted(
            updatedState = updatedState,
            profit = finalProfit,
            salePrice = cashReceived,
            trophiesEarned = trophiesEarned,
            unlockedChallenge50 = hitChallenge50
        )
    }

    fun buyCarFromMarket(
        state: GameState,
        model: CarModel,
        nowMillis: Long = System.currentTimeMillis()
    ): GameState? {
        if (state.cash < model.basePrice) return null
        if (calculatePlayerLevel(state.totalSales) < model.minLevel) return null

        val owned = OwnedCar(
            instanceId = UUID.randomUUID().toString(),
            modelId = model.id,
            purchasePrice = model.basePrice,
            currentValuation = model.basePrice,
            inCollection = false,
            acquiredAtMillis = nowMillis
        )
        return state.copy(
            cash = state.cash - model.basePrice,
            ownedCars = listOf(owned) + state.ownedCars
        )
    }

    fun quickSellCar(state: GameState, ownedCarId: String): Pair<GameState, Long>? {
        val car = state.ownedCars.firstOrNull { it.instanceId == ownedCarId } ?: return null
        val payout = (car.currentValuation * 0.80).roundToLong()
        val updated = state.copy(
            cash = state.cash + payout,
            ownedCars = state.ownedCars.filterNot { it.instanceId == ownedCarId }
        )
        val newPatrimonio = calculatePatrimonio(updated)
        return updated.copy(
            patrimonioHistory = (updated.patrimonioHistory + newPatrimonio).takeLast(24)
        ) to payout
    }

    fun toggleCollection(state: GameState, ownedCarId: String): GameState {
        val updatedCars = state.ownedCars.map { car ->
            if (car.instanceId == ownedCarId) car.copy(inCollection = !car.inCollection) else car
        }
        return state.copy(ownedCars = updatedCars)
    }

    fun hireEmployee(state: GameState, employeeId: String): GameState? {
        if (employeeId in state.hiredEmployeeIds) return null
        val employee = CarCatalog.employees.firstOrNull { it.id == employeeId } ?: return null
        if (state.cash < employee.hireCost) return null
        return state.copy(
            cash = state.cash - employee.hireCost,
            hiredEmployeeIds = state.hiredEmployeeIds + employeeId
        )
    }

    fun collectPassiveIncome(state: GameState): Pair<GameState, Long> {
        val perMin = employeePassiveIncomePerMinute(state)
        if (perMin <= 0L) return state to 0L
        val updated = state.copy(cash = state.cash + perMin)
        val newPatrimonio = calculatePatrimonio(updated)
        return updated.copy(
            patrimonioHistory = (updated.patrimonioHistory + newPatrimonio).takeLast(24)
        ) to perMin
    }

    fun buyBoostWithPistons(state: GameState, boostType: BoostType): GameState? {
        if (state.pistons < boostType.pistonsCost) return null
        return when (boostType) {
            BoostType.IPVA_PACK -> state.copy(
                pistons = state.pistons - boostType.pistonsCost,
                ipvaCount = state.ipvaCount + boostType.quantity
            )
            BoostType.SUPER_LUCRO_PACK -> state.copy(
                pistons = state.pistons - boostType.pistonsCost,
                superLucroCount = state.superLucroCount + boostType.quantity
            )
            BoostType.UNDO_PACK -> state.copy(
                pistons = state.pistons - boostType.pistonsCost,
                undoCount = state.undoCount + boostType.quantity
            )
            BoostType.CASH_PACK -> {
                val updated = state.copy(
                    pistons = state.pistons - boostType.pistonsCost,
                    cash = state.cash + boostType.quantity.toLong()
                )
                val newPat = calculatePatrimonio(updated)
                updated.copy(patrimonioHistory = (updated.patrimonioHistory + newPat).takeLast(24))
            }
            BoostType.MYSTERY_CRATE -> {
                val pool = CarCatalog.cars.filter {
                    it.rarity == CarRarity.INCOMUM || it.rarity == CarRarity.RARO || it.rarity == CarRarity.EPICO
                }
                val wonModel = pool.random()
                val wonCar = OwnedCar(
                    instanceId = "crate-${UUID.randomUUID()}",
                    modelId = wonModel.id,
                    purchasePrice = (wonModel.basePrice * 0.75).toLong(),
                    currentValuation = wonModel.basePrice,
                    acquiredAtMillis = System.currentTimeMillis()
                )
                val updated = state.copy(
                    pistons = state.pistons - boostType.pistonsCost,
                    ownedCars = listOf(wonCar) + state.ownedCars
                )
                val newPat = calculatePatrimonio(updated)
                updated.copy(patrimonioHistory = (updated.patrimonioHistory + newPat).takeLast(24))
            }
        }
    }

    fun claimTrophyStage(state: GameState, stageNumber: Int, nowMillis: Long = System.currentTimeMillis()): GameState? {
        if (stageNumber in state.claimedTrophyStages) return null
        val stage = CarCatalog.trophyRoadStages.firstOrNull { it.stage == stageNumber } ?: return null
        if (state.totalSales < stage.requiredSales) return null

        val bonusCar = stage.rewardCarModelId?.let { modelId ->
            CarCatalog.findById(modelId)?.let { model ->
                OwnedCar(
                    instanceId = "reward-stage-$stageNumber-${UUID.randomUUID()}",
                    modelId = model.id,
                    purchasePrice = model.basePrice,
                    currentValuation = model.basePrice,
                    inCollection = false,
                    acquiredAtMillis = nowMillis
                )
            }
        }

        val updated = state.copy(
            cash = state.cash + stage.cashReward,
            pistons = state.pistons + stage.pistonsReward,
            claimedTrophyStages = state.claimedTrophyStages + stageNumber,
            ownedCars = if (bonusCar != null) listOf(bonusCar) + state.ownedCars else state.ownedCars
        )
        val newPatrimonio = calculatePatrimonio(updated)
        return updated.copy(
            patrimonioHistory = (updated.patrimonioHistory + newPatrimonio).takeLast(24)
        )
    }

    fun fluctuateMarketPrices(state: GameState, random: Random = Random.Default): GameState {
        val updatedCars = state.ownedCars.map { car ->
            val model = CarCatalog.findById(car.modelId)
            val base = model?.basePrice ?: car.purchasePrice
            val delta = 0.97 + random.nextDouble() * 0.065 // -3% to +3.5%
            val nextVal = ((car.currentValuation * delta) / 500.0).roundToLong() * 500L
            val clamped = nextVal.coerceIn((base * 0.80).roundToLong(), (base * 1.45).roundToLong())
            car.copy(currentValuation = clamped)
        }
        return state.copy(ownedCars = updatedCars)
    }

    fun buildLeaderboard(state: GameState): List<LeaderboardEntry> {
        val playerEntry = LeaderboardEntry(
            rank = 0,
            storeName = state.playerStoreName,
            ownerName = "Você",
            patrimonio = calculatePatrimonio(state),
            salesCount = state.totalSales,
            isPlayer = true
        )
        return (CarCatalog.simulatedCompetitors + playerEntry)
            .sortedByDescending { it.patrimonio }
            .mapIndexed { index, entry -> entry.copy(rank = index + 1) }
    }

    fun playerRank(state: GameState): Int =
        buildLeaderboard(state).firstOrNull { it.isPlayer }?.rank ?: 1

    // --- Car Tuning & Showrace Engine ---

    fun effectiveHorsepower(car: OwnedCar, model: CarModel?): Int {
        val baseHp = model?.horsepower ?: 120
        val bonusPct = car.appliedUpgrades
            .mapNotNull { name -> com.stradale.game.model.TuningUpgrade.entries.firstOrNull { it.name == name } }
            .sumOf { it.hpBonusPercent }
        return (baseHp * (1.0 + bonusPct / 100.0)).toInt()
    }

    fun tuningStageLabel(car: OwnedCar): String? = when (car.appliedUpgrades.size) {
        0 -> null
        1 -> "STAGE 1"
        2, 3 -> "STAGE 2"
        4 -> "STAGE 3"
        else -> "FULL TUNED"
    }

    fun upgradeCost(car: OwnedCar, upgrade: com.stradale.game.model.TuningUpgrade): Long {
        val base = CarCatalog.findById(car.modelId)?.basePrice ?: car.purchasePrice
        return (((base * upgrade.priceFraction) / 500.0).roundToLong() * 500L).coerceAtLeast(2_500L)
    }

    fun showracePowerScore(car: OwnedCar, model: CarModel?): Int {
        val hp = effectiveHorsepower(car, model)
        val tuningBonus = car.appliedUpgrades
            .mapNotNull { name -> com.stradale.game.model.TuningUpgrade.entries.firstOrNull { it.name == name } }
            .sumOf { it.showraceBonus }
        val rarityBonus = when (model?.rarity) {
            CarRarity.COMUM -> 0
            CarRarity.INCOMUM -> 25
            CarRarity.RARO -> 60
            CarRarity.EPICO -> 110
            CarRarity.LENDARIO -> 180
            null -> 0
        }
        return hp + tuningBonus + rarityBonus
    }

    fun applyTuningUpgrade(
        state: GameState,
        ownedCarId: String,
        upgrade: com.stradale.game.model.TuningUpgrade
    ): GameState? {
        val car = state.ownedCars.firstOrNull { it.instanceId == ownedCarId } ?: return null
        if (upgrade.name in car.appliedUpgrades) return null
        val cost = upgradeCost(car, upgrade)
        if (state.cash < cost) return null

        val valueBoost = ((car.currentValuation * (upgrade.valueBonusPercent / 100.0)) / 500.0).roundToLong() * 500L
        val updatedCar = car.copy(
            currentValuation = car.currentValuation + valueBoost.coerceAtLeast(1_000L),
            appliedUpgrades = car.appliedUpgrades + upgrade.name
        )
        val updated = state.copy(
            cash = state.cash - cost,
            ownedCars = state.ownedCars.map { if (it.instanceId == ownedCarId) updatedCar else it }
        )
        val newPat = calculatePatrimonio(updated)
        return updated.copy(patrimonioHistory = (updated.patrimonioHistory + newPat).takeLast(24))
    }

    fun completeShowrace(
        state: GameState,
        event: com.stradale.game.model.ShowraceEvent,
        won: Boolean
    ): GameState {
        val afterFee = (state.cash - event.entryFee).coerceAtLeast(0L)
        val updated = if (won) {
            state.copy(
                cash = afterFee + event.cashReward,
                pistons = state.pistons + event.pistonsReward,
                trophies = state.trophies + event.trophiesReward,
                showraceWins = state.showraceWins + 1
            )
        } else {
            state.copy(cash = afterFee)
        }
        val newPat = calculatePatrimonio(updated)
        return updated.copy(patrimonioHistory = (updated.patrimonioHistory + newPat).takeLast(24))
    }

    const val CAR_PASS_PISTONS_COST = 2_500
    const val CAR_PASS_CASH_COST = 5_000_000L

    fun activateCarPass(state: GameState, payWithPistons: Boolean): GameState? {
        if (state.hasCarPass) return null
        val afterPayment = if (payWithPistons) {
            if (state.pistons < CAR_PASS_PISTONS_COST) return null
            state.copy(pistons = state.pistons - CAR_PASS_PISTONS_COST)
        } else {
            if (state.cash < CAR_PASS_CASH_COST) return null
            state.copy(cash = state.cash - CAR_PASS_CASH_COST)
        }
        val bonusCarModel = CarCatalog.findById("ferrari_purosangue")
        val bonusCar = bonusCarModel?.let { m ->
            OwnedCar(
                instanceId = "carpass-${UUID.randomUUID()}",
                modelId = m.id,
                purchasePrice = (m.basePrice * 0.70).toLong(),
                currentValuation = m.basePrice,
                inCollection = false,
                acquiredAtMillis = System.currentTimeMillis()
            )
        }
        val updated = afterPayment.copy(
            hasCarPass = true,
            ipvaCount = afterPayment.ipvaCount + 10,
            superLucroCount = afterPayment.superLucroCount + 10,
            undoCount = afterPayment.undoCount + 10,
            ownedCars = if (bonusCar != null) listOf(bonusCar) + afterPayment.ownedCars else afterPayment.ownedCars
        )
        val newPat = calculatePatrimonio(updated)
        return updated.copy(patrimonioHistory = (updated.patrimonioHistory + newPat).takeLast(24))
    }

    // --- STRADALE CAR PASS (Temporada 1 · 50 Níveis Balanceados) ---

    val carPassTiers: List<com.stradale.game.model.CarPassTier> = (1..50).map { lvl ->
        val rawXp = lvl * 200 + ((lvl * (lvl - 1)) / 2) * 26
        val reqXp = ((rawXp + 25) / 50) * 50

        // Free Track: modest, fair progression (no excessive freebies early on)
        val freeReward = when (lvl) {
            10 -> com.stradale.game.model.CarPassReward("Caixa Incomum", "Marco Nível 10", mysteryCrateTier = "RARE")
            20 -> com.stradale.game.model.CarPassReward("Golf GTI Sapão", "Marco Nível 20", carModelId = "vw_golf_gti_sapao")
            30 -> com.stradale.game.model.CarPassReward("Caixa Rara", "Marco Nível 30", mysteryCrateTier = "EPIC")
            40 -> com.stradale.game.model.CarPassReward("BMW M3 Comp.", "Marco Nível 40", carModelId = "bmw_m3_competition")
            50 -> com.stradale.game.model.CarPassReward("Porsche 911 GT3", "Prêmio Final Nv 50!", carModelId = "porsche_911_gt3")
            else -> when (lvl % 5) {
                1 -> {
                    val cash = (15_000L + lvl * 4_500L) / 5_000L * 5_000L
                    com.stradale.game.model.CarPassReward("+${com.stradale.game.util.CurrencyFormatter.formatCompactBrl(cash)}", "Bônus no caixa", cashReward = cash)
                }
                2 -> {
                    val pts = 40 + (lvl * 5)
                    com.stradale.game.model.CarPassReward("+$pts Pistões", "Oficina & loja", pistonsReward = pts)
                }
                3 -> {
                    val qty = if (lvl >= 30) 2 else 1
                    com.stradale.game.model.CarPassReward("${qty}× IPVA Pago", "+15% fechamento", ipvaReward = qty)
                }
                4 -> {
                    val qty = if (lvl >= 25) 3 else 2
                    com.stradale.game.model.CarPassReward("${qty}× Voltar", "Recuperar cliente", undoReward = qty)
                }
                else -> {
                    val qty = if (lvl >= 35) 2 else 1
                    com.stradale.game.model.CarPassReward("${qty}× Super Lucro", "Lucro 1,5×", superLucroReward = qty)
                }
            }
        }

        // VIP Track: exciting premium rewards & exclusive cars at every 10 levels
        val vipReward = when (lvl) {
            10 -> com.stradale.game.model.CarPassReward("Lancer Evo IX", "Exclusivo VIP Nv 10", carModelId = "mitsubishi_lancer_evo9")
            15 -> com.stradale.game.model.CarPassReward("Caixa Rara", "Sorteio VIP Nv 15", mysteryCrateTier = "RARE")
            20 -> com.stradale.game.model.CarPassReward("Supra MK4 Turbo", "Exclusivo VIP Nv 20", carModelId = "toyota_supra_mk4")
            25 -> com.stradale.game.model.CarPassReward("Caixa Épica", "Sorteio VIP Nv 25", mysteryCrateTier = "EPIC")
            30 -> com.stradale.game.model.CarPassReward("Skyline GT-R R34", "Exclusivo VIP Nv 30", carModelId = "nissan_skyline_r34")
            35 -> com.stradale.game.model.CarPassReward("Caixa Épica", "Sorteio VIP Nv 35", mysteryCrateTier = "EPIC")
            40 -> com.stradale.game.model.CarPassReward("Huracán STO", "Exclusivo VIP Nv 40", carModelId = "lamborghini_huracan_sto")
            45 -> com.stradale.game.model.CarPassReward("Caixa Lendária", "Sorteio VIP Nv 45", mysteryCrateTier = "LEGENDARY")
            50 -> com.stradale.game.model.CarPassReward("Ferrari Purosangue", "+2.500 Pistões VIP!", carModelId = "ferrari_purosangue", pistonsReward = 2_500)
            else -> when (lvl % 5) {
                1 -> {
                    val pts = 120 + (lvl * 15)
                    com.stradale.game.model.CarPassReward("+$pts Pistões", "Recarga VIP", pistonsReward = pts)
                }
                2 -> {
                    val qty = if (lvl >= 30) 4 else 2
                    com.stradale.game.model.CarPassReward("${qty}× Super Lucro", "Lucro 1,5× VIP", superLucroReward = qty)
                }
                3 -> {
                    val cash = (60_000L + lvl * 22_000L) / 10_000L * 10_000L
                    com.stradale.game.model.CarPassReward("+${com.stradale.game.util.CurrencyFormatter.formatCompactBrl(cash)}", "Injeção VIP", cashReward = cash)
                }
                4 -> {
                    val qty = if (lvl >= 30) 5 else 3
                    com.stradale.game.model.CarPassReward("${qty}× IPVA Pago", "+15% fechamento", ipvaReward = qty)
                }
                else -> {
                    val qty = if (lvl >= 30) 4 else 3
                    com.stradale.game.model.CarPassReward("${qty}× IPVA + ${qty}× Lucro", "Combo VIP", ipvaReward = qty, superLucroReward = qty)
                }
            }
        }

        com.stradale.game.model.CarPassTier(
            level = lvl,
            requiredXp = reqXp,
            freeReward = freeReward,
            vipReward = vipReward
        )
    }

    fun calculatePassXp(state: GameState): Int {
        val salesXp = state.totalSales * 100
        val raceXp = state.showraceWins * 150
        val bizXp = state.ownedBusinesses.values.sum() * 80
        return salesXp + raceXp + bizXp + state.bonusPassXp
    }

    // --- Eventos Dinâmicos do Mercado (rotacionam a cada 5 min) ---

    private val marketEventsPool = listOf(
        com.stradale.game.model.MarketEvent(
            id = "evt_suv_boom",
            badge = "MERCADO EM ALTA",
            title = "Febre de SUVs & Premium",
            description = "SUVs valorizam +15% nas vendas agora!",
            closingBonusPercent = 6,
            profitBonusPercent = 15,
            boostedBodyType = com.stradale.game.model.BodyType.SUV,
            accentHex = 0xFF047857
        ),
        com.stradale.game.model.MarketEvent(
            id = "evt_influencer",
            badge = "VIRAL NAS REDES",
            title = "Influenciador visitou sua loja!",
            description = "Fila no pátio: +14% chance de fechar qualquer venda!",
            closingBonusPercent = 14,
            profitBonusPercent = 5,
            accentHex = 0xFFD97706
        ),
        com.stradale.game.model.MarketEvent(
            id = "evt_sports_week",
            badge = "SEMANA DO ESPORTIVO",
            title = "Demanda recorde por Esportivos",
            description = "Esportivos e Superesportivos rendem +18% de lucro extra!",
            closingBonusPercent = 8,
            profitBonusPercent = 18,
            boostedBodyType = com.stradale.game.model.BodyType.ESPORTIVO,
            accentHex = 0xFFDC2626
        ),
        com.stradale.game.model.MarketEvent(
            id = "evt_credit_fair",
            badge = "FEIRÃO DE CRÉDITO",
            title = "Juros em queda nos bancos",
            description = "Mais clientes comprando: +10% fechamento e +8% lucro!",
            closingBonusPercent = 10,
            profitBonusPercent = 8,
            accentHex = 0xFF1D4ED8
        ),
        com.stradale.game.model.MarketEvent(
            id = "evt_used_boom",
            badge = "AQUECIMENTO FIPE",
            title = "Seminovos supervalorizados",
            description = "Tabela FIPE subiu: +10% lucro em todas as vendas!",
            closingBonusPercent = 5,
            profitBonusPercent = 10,
            accentHex = 0xFF7C3AED
        )
    )

    fun activeMarketEvent(nowMillis: Long = System.currentTimeMillis()): com.stradale.game.model.MarketEvent {
        val slot = ((nowMillis / (5 * 60_000L)) % marketEventsPool.size).toInt().coerceAtLeast(0)
        return marketEventsPool[slot]
    }

    // --- Oportunidades Relâmpago & Carros de Repasse (rotacionam a cada 3 min) ---

    fun generateFlashDeals(nowMillis: Long, playerLevel: Int): List<com.stradale.game.model.FlashDealOffer> {
        val windowMs = 3 * 60_000L
        val slot = nowMillis / windowMs
        val expiresAt = (slot + 1) * windowMs
        val eligible = CarCatalog.cars.filter { it.minLevel <= (playerLevel + 1).coerceAtMost(7) }
            .ifEmpty { CarCatalog.cars }
        val rng = Random(slot * 31_337L + playerLevel)
        val picked = eligible.shuffled(rng).take(3)
        return picked.mapIndexed { idx, model ->
            if (idx == 0) {
                // Repasse / Precisa de Estética (grande desconto!)
                val discount = 35 + rng.nextInt(8) // 35..42%
                val price = (((model.basePrice * (100 - discount) / 100.0) / 500.0).roundToLong() * 500L).coerceAtLeast(10_000L)
                com.stradale.game.model.FlashDealOffer(
                    id = "flash-$slot-${model.id}",
                    model = model,
                    dealPrice = price,
                    discountPercent = discount,
                    conditionPercent = 60 + rng.nextInt(14),
                    tagLabel = "REPASSE · -$discount% FIPE",
                    expiresAtMillis = expiresAt
                )
            } else {
                val discount = 18 + rng.nextInt(11) // 18..28%
                val price = (((model.basePrice * (100 - discount) / 100.0) / 500.0).roundToLong() * 500L).coerceAtLeast(12_000L)
                com.stradale.game.model.FlashDealOffer(
                    id = "flash-$slot-${model.id}",
                    model = model,
                    dealPrice = price,
                    discountPercent = discount,
                    conditionPercent = 100,
                    tagLabel = "RELÂMPAGO · -$discount% FIPE",
                    expiresAtMillis = expiresAt
                )
            }
        }
    }

    fun buyFlashDeal(state: GameState, deal: com.stradale.game.model.FlashDealOffer): GameState? {
        if (state.cash < deal.dealPrice) return null
        val valuationFactor = if (deal.conditionPercent < 100) 0.82 else 1.0
        val newCar = OwnedCar(
            instanceId = "flash-${UUID.randomUUID()}",
            modelId = deal.model.id,
            purchasePrice = deal.dealPrice,
            currentValuation = (deal.model.basePrice * valuationFactor).toLong(),
            inCollection = false,
            acquiredAtMillis = System.currentTimeMillis(),
            conditionPercent = deal.conditionPercent
        )
        val updated = state.copy(
            cash = state.cash - deal.dealPrice,
            ownedCars = listOf(newCar) + state.ownedCars
        )
        val newPat = calculatePatrimonio(updated)
        return updated.copy(patrimonioHistory = (updated.patrimonioHistory + newPat).takeLast(24))
    }

    fun buyAuctionCar(state: GameState, model: CarModel, winningBid: Long): GameState? {
        if (state.cash < winningBid) return null
        val newCar = OwnedCar(
            instanceId = "auction-${UUID.randomUUID()}",
            modelId = model.id,
            purchasePrice = winningBid,
            currentValuation = (model.basePrice * 1.05).toLong(),
            inCollection = false,
            acquiredAtMillis = System.currentTimeMillis(),
            conditionPercent = 100
        )
        val updated = state.copy(
            cash = state.cash - winningBid,
            auctionWinsCount = state.auctionWinsCount + 1,
            ownedCars = listOf(newCar) + state.ownedCars
        )
        val newPat = calculatePatrimonio(updated)
        return updated.copy(patrimonioHistory = (updated.patrimonioHistory + newPat).takeLast(24))
    }

    fun restoreCarCost(car: OwnedCar, state: GameState): Long {
        if (car.conditionPercent >= 100) return 0L
        val model = CarCatalog.findById(car.modelId)
        val base = model?.basePrice ?: car.currentValuation
        val missingFraction = (100 - car.conditionPercent) / 100.0
        val hasWorkshop = (state.ownedBusinesses["biz_oficina"] ?: 0) > 0 || (state.ownedBusinesses["biz_detailing"] ?: 0) > 0
        val discount = if (hasWorkshop) 0.60 else 1.0 // 40% mais barato na própria oficina!
        return (((base * missingFraction * 0.28 * discount) / 500.0).roundToLong() * 500L).coerceAtLeast(1_500L)
    }

    fun restoreCar(state: GameState, ownedCarId: String): GameState? {
        val car = state.ownedCars.firstOrNull { it.instanceId == ownedCarId } ?: return null
        if (car.conditionPercent >= 100) return null
        val cost = restoreCarCost(car, state)
        if (state.cash < cost) return null
        val model = CarCatalog.findById(car.modelId)
        val restoredVal = ((model?.basePrice ?: car.currentValuation) * 1.04).toLong()
        val updatedCar = car.copy(
            conditionPercent = 100,
            currentValuation = maxOf(car.currentValuation, restoredVal)
        )
        val updated = state.copy(
            cash = state.cash - cost,
            ownedCars = state.ownedCars.map { if (it.instanceId == ownedCarId) updatedCar else it }
        )
        val newPat = calculatePatrimonio(updated)
        return updated.copy(patrimonioHistory = (updated.patrimonioHistory + newPat).takeLast(24))
    }

    // --- Missões Diárias (XP do Pass + Pistões) ---

    fun dailyMissions(state: GameState): List<com.stradale.game.model.DailyMission> {
        return listOf(
            com.stradale.game.model.DailyMission(
                id = "m_sales_3",
                title = "Vendedor do Dia",
                description = "Feche vendas na concessionária",
                currentProgress = state.totalSales.coerceAtMost(3),
                targetProgress = 3,
                passXpReward = 250,
                pistonsReward = 150,
                isClaimed = "m_sales_3" in state.claimedDailyMissionIds
            ),
            com.stradale.game.model.DailyMission(
                id = "m_financing_1",
                title = "Especialista em Crédito",
                description = "Aprove 1 financiamento na Mesa do Banco",
                currentProgress = state.financingApprovalsCount.coerceAtMost(1),
                targetProgress = 1,
                passXpReward = 300,
                pistonsReward = 200,
                isClaimed = "m_financing_1" in state.claimedDailyMissionIds
            ),
            com.stradale.game.model.DailyMission(
                id = "m_showrace_1",
                title = "Piloto de Pista",
                description = "Vença 1 corrida no Showrace",
                currentProgress = state.showraceWins.coerceAtMost(1),
                targetProgress = 1,
                passXpReward = 350,
                pistonsReward = 250,
                isClaimed = "m_showrace_1" in state.claimedDailyMissionIds
            ),
            com.stradale.game.model.DailyMission(
                id = "m_auction_1",
                title = "Caçador de Leilão",
                description = "Arremate 1 carro no Leilão Ao Vivo",
                currentProgress = state.auctionWinsCount.coerceAtMost(1),
                targetProgress = 1,
                passXpReward = 400,
                pistonsReward = 300,
                isClaimed = "m_auction_1" in state.claimedDailyMissionIds
            )
        )
    }

    fun claimDailyMission(state: GameState, missionId: String): GameState? {
        val mission = dailyMissions(state).firstOrNull { it.id == missionId } ?: return null
        if (mission.isClaimed || mission.currentProgress < mission.targetProgress) return null
        return state.copy(
            bonusPassXp = state.bonusPassXp + mission.passXpReward,
            pistons = state.pistons + mission.pistonsReward,
            claimedDailyMissionIds = state.claimedDailyMissionIds + missionId
        )
    }

    // --- Evolução Visual da Concessionária ---

    fun dealershipTier(state: GameState): com.stradale.game.model.DealershipTier {
        val sales = state.totalSales
        return when {
            sales >= 40 -> com.stradale.game.model.DealershipTier(
                tierNumber = 4,
                title = "Império Automotivo de Luxo",
                subtitle = "Mega Concessionária · Nível Máximo",
                minSales = 40,
                nextTierSales = null,
                gradientTopHex = 0xFF1A1205,
                gradientBottomHex = 0xFF03261E,
                accentHex = 0xFFFACC15
            )
            sales >= 20 -> com.stradale.game.model.DealershipTier(
                tierNumber = 3,
                title = "Showroom Premium",
                subtitle = "Pátio Climatizado & Lounge VIP",
                minSales = 20,
                nextTierSales = 40,
                gradientTopHex = 0xFF03261E,
                gradientBottomHex = 0xFF0F766E,
                accentHex = 0xFFB8F724
            )
            sales >= 8 -> com.stradale.game.model.DealershipTier(
                tierNumber = 2,
                title = "Loja Multimarcas",
                subtitle = "Fachada Iluminada & Estoque Amplo",
                minSales = 8,
                nextTierSales = 20,
                gradientTopHex = 0xFF064E3B,
                gradientBottomHex = 0xFF047857,
                accentHex = 0xFF6EE7B7
            )
            else -> com.stradale.game.model.DealershipTier(
                tierNumber = 1,
                title = "Garagem de Bairro",
                subtitle = "Início da sua jornada automotiva",
                minSales = 0,
                nextTierSales = 8,
                gradientTopHex = 0xFF1E293B,
                gradientBottomHex = 0xFF0F172A,
                accentHex = 0xFF94A3B8
            )
        }
    }

    fun calculatePassLevel(xp: Int): Int {
        return carPassTiers.count { xp >= it.requiredXp }
    }

    fun unclaimedPassRewardsCount(state: GameState): Int {
        val xp = calculatePassXp(state)
        var count = 0
        for (tier in carPassTiers) {
            if (xp >= tier.requiredXp) {
                if (tier.level !in state.claimedFreePassTiers) count++
                if (state.hasCarPass && tier.level !in state.claimedVipPassTiers) count++
            }
        }
        return count
    }

    fun claimCarPassReward(
        state: GameState,
        tierNumber: Int,
        isVip: Boolean
    ): Pair<GameState, CarModel?>? {
        val tier = carPassTiers.firstOrNull { it.level == tierNumber } ?: return null
        if (calculatePassXp(state) < tier.requiredXp) return null
        if (isVip && !state.hasCarPass) return null
        if (!isVip && tierNumber in state.claimedFreePassTiers) return null
        if (isVip && tierNumber in state.claimedVipPassTiers) return null

        val reward = if (isVip) tier.vipReward else tier.freeReward
        var wonModel: CarModel? = null
        val newOwnedCars = state.ownedCars.toMutableList()

        if (reward.carModelId != null) {
            val m = CarCatalog.findById(reward.carModelId)
            if (m != null) {
                wonModel = m
                newOwnedCars.add(
                    0,
                    OwnedCar(
                        instanceId = "pass-${tierNumber}-${if (isVip) "vip" else "free"}-${UUID.randomUUID()}",
                        modelId = m.id,
                        purchasePrice = (m.basePrice * 0.70).toLong(),
                        currentValuation = m.basePrice,
                        inCollection = false,
                        acquiredAtMillis = System.currentTimeMillis()
                    )
                )
            }
        } else if (reward.mysteryCrateTier != null) {
            val pool = when (reward.mysteryCrateTier) {
                "LEGENDARY" -> CarCatalog.cars.filter { it.rarity == CarRarity.EPICO || it.rarity == CarRarity.LENDARIO }
                "EPIC" -> CarCatalog.cars.filter { it.rarity == CarRarity.RARO || it.rarity == CarRarity.EPICO }
                else -> CarCatalog.cars.filter { it.rarity == CarRarity.INCOMUM || it.rarity == CarRarity.RARO }
            }
            val m = pool.randomOrNull()
            if (m != null) {
                wonModel = m
                newOwnedCars.add(
                    0,
                    OwnedCar(
                        instanceId = "pass-crate-${tierNumber}-${UUID.randomUUID()}",
                        modelId = m.id,
                        purchasePrice = (m.basePrice * 0.72).toLong(),
                        currentValuation = m.basePrice,
                        inCollection = false,
                        acquiredAtMillis = System.currentTimeMillis()
                    )
                )
            }
        }

        val updated = state.copy(
            cash = state.cash + reward.cashReward,
            pistons = state.pistons + reward.pistonsReward,
            ipvaCount = state.ipvaCount + reward.ipvaReward,
            superLucroCount = state.superLucroCount + reward.superLucroReward,
            undoCount = state.undoCount + reward.undoReward,
            ownedCars = newOwnedCars,
            claimedFreePassTiers = if (!isVip) state.claimedFreePassTiers + tierNumber else state.claimedFreePassTiers,
            claimedVipPassTiers = if (isVip) state.claimedVipPassTiers + tierNumber else state.claimedVipPassTiers
        )
        val newPat = calculatePatrimonio(updated)
        return updated.copy(patrimonioHistory = (updated.patrimonioHistory + newPat).takeLast(24)) to wonModel
    }

    fun grantRealMoneyProduct(state: GameState, product: com.stradale.game.model.RealMoneyProduct): GameState {
        val updated = when (product) {
            com.stradale.game.model.RealMoneyProduct.CAR_PASS_VIP -> {
                val bonusCarModel = CarCatalog.findById("ferrari_purosangue")
                val bonusCar = bonusCarModel?.let { m ->
                    OwnedCar(
                        instanceId = "carpass-iap-${UUID.randomUUID()}",
                        modelId = m.id,
                        purchasePrice = (m.basePrice * 0.70).toLong(),
                        currentValuation = m.basePrice,
                        inCollection = false,
                        acquiredAtMillis = System.currentTimeMillis()
                    )
                }
                state.copy(
                    hasCarPass = true,
                    ipvaCount = state.ipvaCount + 10,
                    superLucroCount = state.superLucroCount + 10,
                    undoCount = state.undoCount + 10,
                    ownedCars = if (bonusCar != null) listOf(bonusCar) + state.ownedCars else state.ownedCars
                )
            }
            com.stradale.game.model.RealMoneyProduct.PISTONS_500 ->
                state.copy(pistons = state.pistons + 500)
            com.stradale.game.model.RealMoneyProduct.PISTONS_2000 ->
                state.copy(pistons = state.pistons + 2_000)
            com.stradale.game.model.RealMoneyProduct.CAPITAL_1M ->
                state.copy(cash = state.cash + 1_000_000L)
            com.stradale.game.model.RealMoneyProduct.VIP_COMBO ->
                state.copy(
                    ipvaCount = state.ipvaCount + 5,
                    superLucroCount = state.superLucroCount + 5,
                    undoCount = state.undoCount + 10,
                    pistons = state.pistons + 500
                )
            com.stradale.game.model.RealMoneyProduct.MAGNATA_PACK ->
                state.copy(
                    pistons = state.pistons + 6_500,
                    cash = state.cash + 2_000_000L,
                    superLucroCount = state.superLucroCount + 10
                )
            com.stradale.game.model.RealMoneyProduct.MYSTERY_CRATE_REAL -> {
                val pool = CarCatalog.cars.filter {
                    it.rarity == CarRarity.RARO || it.rarity == CarRarity.EPICO || it.rarity == CarRarity.LENDARIO
                }
                val wonModel = pool.random()
                val wonCar = OwnedCar(
                    instanceId = "crate-iap-${UUID.randomUUID()}",
                    modelId = wonModel.id,
                    purchasePrice = (wonModel.basePrice * 0.72).toLong(),
                    currentValuation = wonModel.basePrice,
                    inCollection = false,
                    acquiredAtMillis = System.currentTimeMillis()
                )
                state.copy(ownedCars = listOf(wonCar) + state.ownedCars)
            }
        }
        val newPat = calculatePatrimonio(updated)
        return updated.copy(patrimonioHistory = (updated.patrimonioHistory + newPat).takeLast(24))
    }

    // --- Holding / Empresas & Faturamento ---

    fun businessUpgradeCost(unit: com.stradale.game.model.BusinessUnit, currentLevel: Int): Long {
        if (currentLevel <= 0) return unit.baseCost
        val mult = 1.0 + currentLevel * 0.65
        return (((unit.baseCost * mult) / 1_000.0).roundToLong() * 1_000L)
    }

    fun totalBusinessValuation(state: GameState): Long =
        CarCatalog.businesses.sumOf { unit ->
            val lvl = state.ownedBusinesses[unit.id] ?: 0
            if (lvl <= 0) 0L else (unit.baseCost * lvl * 0.85).roundToLong()
        }

    fun totalBusinessGrossPerCycle(state: GameState): Long =
        CarCatalog.businesses.sumOf { unit ->
            val lvl = state.ownedBusinesses[unit.id] ?: 0
            unit.grossRevenuePerCycle * lvl
        }

    fun totalBusinessExpensesPerCycle(state: GameState): Long =
        CarCatalog.businesses.sumOf { unit ->
            val lvl = state.ownedBusinesses[unit.id] ?: 0
            unit.operatingExpensePerCycle * lvl
        }

    fun totalBusinessNetPerCycle(state: GameState): Long =
        (totalBusinessGrossPerCycle(state) - totalBusinessExpensesPerCycle(state)).coerceAtLeast(0L)

    fun buyOrUpgradeBusiness(state: GameState, businessId: String): GameState? {
        val unit = CarCatalog.businesses.firstOrNull { it.id == businessId } ?: return null
        val curLevel = state.ownedBusinesses[businessId] ?: 0
        if (curLevel >= unit.maxLevel) return null
        val cost = businessUpgradeCost(unit, curLevel)
        if (state.cash < cost) return null
        val nextMap = state.ownedBusinesses.toMutableMap()
        nextMap[businessId] = curLevel + 1
        val updated = state.copy(
            cash = state.cash - cost,
            ownedBusinesses = nextMap
        )
        val newPat = calculatePatrimonio(updated)
        return updated.copy(patrimonioHistory = (updated.patrimonioHistory + newPat).takeLast(24))
    }
}
