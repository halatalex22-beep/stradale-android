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

    // --- STRADALE CAR PASS (Temporada 1 · 10 Níveis) ---

    val carPassTiers: List<com.stradale.game.model.CarPassTier> = listOf(
        com.stradale.game.model.CarPassTier(
            level = 1,
            requiredXp = 250,
            freeReward = com.stradale.game.model.CarPassReward("+R$ 50 mil", "Capital no caixa", cashReward = 50_000L),
            vipReward = com.stradale.game.model.CarPassReward("+500 Pistões", "Recarga VIP", pistonsReward = 500)
        ),
        com.stradale.game.model.CarPassTier(
            level = 2,
            requiredXp = 500,
            freeReward = com.stradale.game.model.CarPassReward("+250 Pistões", "Oficina & sorteios", pistonsReward = 250),
            vipReward = com.stradale.game.model.CarPassReward("5× Super Lucro", "Lucro 1,5×", superLucroReward = 5)
        ),
        com.stradale.game.model.CarPassTier(
            level = 3,
            requiredXp = 800,
            freeReward = com.stradale.game.model.CarPassReward("3× IPVA Pago", "+15% fechamento", ipvaReward = 3),
            vipReward = com.stradale.game.model.CarPassReward("+R$ 300 mil", "Injeção VIP", cashReward = 300_000L)
        ),
        com.stradale.game.model.CarPassTier(
            level = 4,
            requiredXp = 1_200,
            freeReward = com.stradale.game.model.CarPassReward("+R$ 150 mil", "Capital no caixa", cashReward = 150_000L),
            vipReward = com.stradale.game.model.CarPassReward("Caixa Épica", "Carro Raro ou Épico", mysteryCrateTier = "EPIC")
        ),
        com.stradale.game.model.CarPassTier(
            level = 5,
            requiredXp = 1_600,
            freeReward = com.stradale.game.model.CarPassReward("3× Super Lucro", "Lucro 1,5×", superLucroReward = 3),
            vipReward = com.stradale.game.model.CarPassReward("Skyline GT-R R34", "Carro exclusivo no pátio", carModelId = "nissan_skyline_r34")
        ),
        com.stradale.game.model.CarPassTier(
            level = 6,
            requiredXp = 2_100,
            freeReward = com.stradale.game.model.CarPassReward("+600 Pistões", "Bônus de temporada", pistonsReward = 600),
            vipReward = com.stradale.game.model.CarPassReward("+1.500 Pistões", "Baú VIP", pistonsReward = 1_500)
        ),
        com.stradale.game.model.CarPassTier(
            level = 7,
            requiredXp = 2_700,
            freeReward = com.stradale.game.model.CarPassReward("5× Voltar + 3× IPVA", "Kit Vendedor", undoReward = 5, ipvaReward = 3),
            vipReward = com.stradale.game.model.CarPassReward("10× IPVA + 10× Lucro", "Combo Magnata", ipvaReward = 10, superLucroReward = 10)
        ),
        com.stradale.game.model.CarPassTier(
            level = 8,
            requiredXp = 3_400,
            freeReward = com.stradale.game.model.CarPassReward("Caixa Misteriosa", "Incomum ou Raro", mysteryCrateTier = "RARE"),
            vipReward = com.stradale.game.model.CarPassReward("+R$ 1,5 mi", "Mega bônus caixa", cashReward = 1_500_000L)
        ),
        com.stradale.game.model.CarPassTier(
            level = 9,
            requiredXp = 4_200,
            freeReward = com.stradale.game.model.CarPassReward("+R$ 500 mil", "Capital avançado", cashReward = 500_000L),
            vipReward = com.stradale.game.model.CarPassReward("Caixa Lendária", "Épico ou Lendário", mysteryCrateTier = "LEGENDARY")
        ),
        com.stradale.game.model.CarPassTier(
            level = 10,
            requiredXp = 5_000,
            freeReward = com.stradale.game.model.CarPassReward("Porsche 911 GT3", "Recompensa final grátis!", carModelId = "porsche_911_gt3"),
            vipReward = com.stradale.game.model.CarPassReward("Ferrari Purosangue", "+3.000 Pistões VIP!", carModelId = "ferrari_purosangue", pistonsReward = 3_000)
        )
    )

    fun calculatePassXp(state: GameState): Int {
        val salesXp = state.totalSales * 100
        val raceXp = state.showraceWins * 150
        val bizXp = state.ownedBusinesses.values.sum() * 80
        return salesXp + raceXp + bizXp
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
