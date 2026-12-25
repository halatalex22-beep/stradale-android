package com.stradale.game

import com.stradale.game.data.CarCatalog
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.BoostType
import com.stradale.game.model.CustomerOffer
import com.stradale.game.model.ProposalOutcome
import com.stradale.game.util.CurrencyFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class StradaleEngineTest {

    @Test
    fun initialStateMatchesStradaleStarterPackage() {
        val state = StradaleEngine.createInitialState(nowMillis = 1_000_000L)
        assertEquals(125_000L, state.cash)
        assertEquals(6, state.ownedCars.size)
        assertEquals(1_000, state.pistons)
        assertEquals(30, state.ipvaCount)
        assertEquals(30, state.superLucroCount)
        assertEquals(20, state.undoCount)
        assertEquals(448_000L, StradaleEngine.calculatePatrimonio(state))
    }

    @Test
    fun ipvaBoostIncreasesClosingChanceBy15Percent() {
        val offer = CustomerOffer(
            id = "c1",
            name = "Mariana Costa",
            initials = "MC",
            avatarColorHex = 0xFF0F766E,
            requestedModelId = "audi_a3_sportback_16",
            requestedModelName = "Audi A3 Sportback 1.6",
            isSpecialVip = false,
            marketMarginTitle = "Acima do mercado",
            marketMarginSubtitle = "Boa margem potencial",
            trustTitle = "Confiável",
            defaultRiskPercent = 0,
            baseOfferPrice = 55_000L,
            maxWillingPrice = 72_000L
        )
        val withoutIpva = StradaleEngine.calculateClosingChance(offer, askingPrice = 66_000L, useIpva = false)
        val withIpva = StradaleEngine.calculateClosingChance(offer, askingPrice = 66_000L, useIpva = true)
        assertEquals(withoutIpva + StradaleEngine.IPVA_CHANCE_BONUS, withIpva)
    }

    @Test
    fun acceptedSaleWithSuperLucroMultipliesProfitAndUpdatesCash() {
        val state = StradaleEngine.createInitialState()
        val audi = state.ownedCars.first { it.modelId == "audi_a3_sportback_16" }
        val offer = CustomerOffer(
            id = "c2",
            name = "Mariana Costa",
            initials = "MC",
            avatarColorHex = 0xFF0F766E,
            requestedModelId = audi.modelId,
            requestedModelName = "Audi A3 Sportback 1.6",
            isSpecialVip = true,
            marketMarginTitle = "Acima do mercado",
            marketMarginSubtitle = "Boa margem",
            trustTitle = "Confiável",
            defaultRiskPercent = 0,
            baseOfferPrice = 60_000L,
            maxWillingPrice = 75_000L
        )

        // Seeded random that rolls low so proposal is accepted
        val deterministicRandom = object : Random() {
            override fun nextBits(bitCount: Int): Int = 0
            override fun nextInt(until: Int): Int = 1
        }

        val outcome = StradaleEngine.evaluateProposal(
            state = state,
            offer = offer,
            car = audi,
            askingPrice = 60_000L,
            useIpva = true,
            useSuperLucro = true,
            random = deterministicRandom
        )

        assertTrue(outcome is ProposalOutcome.Accepted)
        val accepted = outcome as ProposalOutcome.Accepted
        // Raw profit = 60k - 50k = 10k; with 1.5x Super Lucro -> 15k profit
        assertEquals(15_000L, accepted.profit)
        assertEquals(3, accepted.trophiesEarned)
        assertEquals(29, accepted.updatedState.ipvaCount)
        assertEquals(29, accepted.updatedState.superLucroCount)
        assertEquals(5, accepted.updatedState.ownedCars.size)
        assertEquals(125_000L + 65_000L, accepted.updatedState.cash)
    }

    @Test
    fun ferrariPurosangueRequiresLevel6AndSufficientCash() {
        val purosangue = CarCatalog.findById("ferrari_purosangue")
        assertNotNull(purosangue)
        assertEquals(6, purosangue!!.minLevel)

        val starterState = StradaleEngine.createInitialState().copy(cash = 10_000_000L)
        assertNull(StradaleEngine.buyCarFromMarket(starterState, purosangue))

        val highLevelState = starterState.copy(totalSales = 50)
        val boughtState = StradaleEngine.buyCarFromMarket(highLevelState, purosangue)
        assertNotNull(boughtState)
        assertEquals(10_000_000L - purosangue.basePrice, boughtState!!.cash)
        assertEquals(7, boughtState.ownedCars.size)
    }

    @Test
    fun quickSellReturns80PercentValuationAndBoostsSpendPistons() {
        val state = StradaleEngine.createInitialState()
        val firstCar = state.ownedCars.first()
        val quickSell = StradaleEngine.quickSellCar(state, firstCar.instanceId)
        assertNotNull(quickSell)
        val (afterSell, payout) = quickSell!!
        assertEquals((firstCar.currentValuation * 0.80).toLong(), payout)
        assertEquals(5, afterSell.ownedCars.size)

        val afterBoost = StradaleEngine.buyBoostWithPistons(afterSell, BoostType.IPVA_PACK)
        assertNotNull(afterBoost)
        assertEquals(1_000 - BoostType.IPVA_PACK.pistonsCost, afterBoost!!.pistons)
        assertEquals(35, afterBoost.ipvaCount)
    }

    @Test
    fun currencyFormatterFormatsBrazilianCompactValues() {
        assertEquals("R$ 125 mil", CurrencyFormatter.formatCompactBrl(125_000L))
        assertEquals("R$ 6,79 mi", CurrencyFormatter.formatCompactBrl(6_790_000L))
    }

    @Test
    fun backupKeyCodecRoundTripsFullGameState() {
        val original = StradaleEngine.createInitialState().copy(
            playerStoreName = "Garagem VIP",
            cash = 980_000L,
            pistons = 2_500,
            totalSales = 17,
            redeemedCodes = listOf("STRADALE2026")
        )
        val encoded = com.stradale.game.util.StradaleKeyCodec.encode(original)
        assertTrue(encoded.startsWith("STRADALE-KEY-1:"))
        val decoded = com.stradale.game.util.StradaleKeyCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals(original.playerStoreName, decoded!!.playerStoreName)
        assertEquals(original.cash, decoded.cash)
        assertEquals(original.pistons, decoded.pistons)
        assertEquals(original.ownedCars.size, decoded.ownedCars.size)
        assertEquals(original.redeemedCodes, decoded.redeemedCodes)
        assertNull(com.stradale.game.util.StradaleKeyCodec.decode("INVALID-KEY"))
    }

    @Test
    fun updateCheckerComparesSemanticVersions() {
        assertTrue(com.stradale.game.util.AppUpdateChecker.isNewerVersion("2.1.0", "2.0.0"))
        assertTrue(com.stradale.game.util.AppUpdateChecker.isNewerVersion("2.0.1", "2.0.0"))
        assertEquals(false, com.stradale.game.util.AppUpdateChecker.isNewerVersion("2.0.0", "2.0.0"))
        assertEquals(false, com.stradale.game.util.AppUpdateChecker.isNewerVersion("1.9.0", "2.0.0"))
    }
}
