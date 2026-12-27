package com.stradale.game.model

import kotlinx.serialization.Serializable

@Serializable
enum class CarRarity(
    val label: String,
    val colorHex: Long,
    val badgeBgHex: Long
) {
    COMUM("Comum", 0xFF475569, 0xFFE2E8F0),
    INCOMUM("Incomum", 0xFF047857, 0xFFD1FAE5),
    RARO("Raro", 0xFF1D4ED8, 0xFFDBEAFE),
    EPICO("Épico", 0xFF7E22CE, 0xFFF3E8FF),
    LENDARIO("Lendário", 0xFFB45309, 0xFFFEF3C7)
}

@Serializable
enum class BodyType(val label: String) {
    HATCH("Hatch"),
    SEDA("Sedã"),
    SUV("SUV"),
    MINIVAN("Minivan"),
    COUPE("Cupê"),
    ESPORTIVO("Esportivo"),
    HIPERCARRO("Hipercarro")
}

@Serializable
data class CarModel(
    val id: String,
    val name: String,
    val brand: String,
    val year: Int,
    val bodyType: BodyType,
    val horsepower: Int,
    val rarity: CarRarity,
    val basePrice: Long,
    val minLevel: Int = 1,
    val accentColorHex: Long = 0xFF1E293B,
    val isCarPass: Boolean = false
)

@Serializable
data class OwnedCar(
    val instanceId: String,
    val modelId: String,
    val purchasePrice: Long,
    val currentValuation: Long,
    val inCollection: Boolean = false,
    val acquiredAtMillis: Long = 0L,
    val appliedUpgrades: List<String> = emptyList(),
    val conditionPercent: Int = 100
)

@Serializable
data class CustomerOffer(
    val id: String,
    val name: String,
    val initials: String,
    val avatarColorHex: Long,
    val requestedModelId: String,
    val requestedModelName: String,
    val isSpecialVip: Boolean,
    val marketMarginTitle: String,
    val marketMarginSubtitle: String,
    val trustTitle: String,
    val defaultRiskPercent: Int,
    val baseOfferPrice: Long,
    val maxWillingPrice: Long,
    val paymentMethod: String = "PIX à vista",
    val tradeInModelId: String? = null,
    val tradeInModelName: String? = null,
    val tradeInAllowance: Long = 0L
)

@Serializable
data class Employee(
    val id: String,
    val name: String,
    val role: String,
    val hireCost: Long,
    val passiveCashPerMinute: Long,
    val closingBonusPercent: Int
)

@Serializable
data class TrophyStage(
    val stage: Int,
    val requiredSales: Int,
    val title: String,
    val cashReward: Long = 0L,
    val pistonsReward: Int = 0,
    val rewardCarModelId: String? = null
)

@Serializable
data class LeaderboardEntry(
    val rank: Int,
    val storeName: String,
    val ownerName: String,
    val patrimonio: Long,
    val salesCount: Int,
    val isPlayer: Boolean = false
)

@Serializable
data class SaleRecord(
    val id: String,
    val carName: String,
    val customerName: String,
    val salePrice: Long,
    val profit: Long,
    val usedIpva: Boolean,
    val usedSuperLucro: Boolean,
    val timestampMillis: Long
)

@Serializable
data class GameState(
    val playerStoreName: String = "Minha Loja Stradale",
    val cash: Long = 125_000L,
    val pistons: Int = 1_000,
    val ipvaCount: Int = 30,
    val superLucroCount: Int = 30,
    val undoCount: Int = 20,
    val totalSales: Int = 0,
    val totalRevenue: Long = 0L,
    val totalProfit: Long = 0L,
    val trophies: Int = 0,
    val challenge50Claimed: Boolean = false,
    val claimedTrophyStages: List<Int> = emptyList(),
    val ownedCars: List<OwnedCar> = emptyList(),
    val hiredEmployeeIds: List<String> = emptyList(),
    val patrimonioHistory: List<Long> = listOf(448_000L),
    val recentSales: List<SaleRecord> = emptyList(),
    val hasSeenOnboarding: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val redeemedCodes: List<String> = emptyList(),
    val playerGender: PlayerGender = PlayerGender.MALE,
    val playerName: String = "Você",
    val googleEmail: String? = null,
    val customPhotoPath: String? = null,
    val googleBonusClaimed: Boolean = false,
    val activeChats: List<NegotiationChat> = emptyList(),
    val showraceWins: Int = 0,
    val hasCarPass: Boolean = false,
    val ownedBusinesses: Map<String, Int> = emptyMap(),
    val claimedFreePassTiers: List<Int> = emptyList(),
    val claimedVipPassTiers: List<Int> = emptyList(),
    val soundEnabled: Boolean = true,
    val bonusPassXp: Int = 0,
    val pendingHoldingCash: Long = 0L,
    val financingApprovalsCount: Int = 0,
    val tuningCount: Int = 0,
    val chatSalesCount: Int = 0,
    val auctionWinsCount: Int = 0,
    val claimedDailyMissionIds: List<String> = emptyList(),
    val dailyMissionDayKey: String = ""
)

data class MarketEvent(
    val id: String,
    val badge: String,
    val title: String,
    val description: String,
    val closingBonusPercent: Int = 0,
    val profitBonusPercent: Int = 0,
    val boostedBodyType: BodyType? = null,
    val accentHex: Long = 0xFF047857
)

data class FlashDealOffer(
    val id: String,
    val model: CarModel,
    val dealPrice: Long,
    val discountPercent: Int,
    val conditionPercent: Int, // 100 = impecável, < 100 = repasse/avariado
    val tagLabel: String,
    val expiresAtMillis: Long
)

data class DailyMission(
    val id: String,
    val title: String,
    val description: String,
    val currentProgress: Int,
    val targetProgress: Int,
    val passXpReward: Int,
    val pistonsReward: Int,
    val isClaimed: Boolean
)

data class DealershipTier(
    val tierNumber: Int,
    val title: String,
    val subtitle: String,
    val minSales: Int,
    val nextTierSales: Int?,
    val gradientTopHex: Long,
    val gradientBottomHex: Long,
    val accentHex: Long
)

data class CarPassReward(
    val title: String,
    val subtitle: String,
    val cashReward: Long = 0L,
    val pistonsReward: Int = 0,
    val ipvaReward: Int = 0,
    val superLucroReward: Int = 0,
    val undoReward: Int = 0,
    val carModelId: String? = null,
    val mysteryCrateTier: String? = null // "RARE", "EPIC", "LEGENDARY"
)

data class CarPassTier(
    val level: Int,
    val requiredXp: Int,
    val freeReward: CarPassReward,
    val vipReward: CarPassReward
)

@Serializable
data class BusinessUnit(
    val id: String,
    val name: String,
    val sector: String,
    val description: String,
    val baseCost: Long,
    val grossRevenuePerCycle: Long,
    val operatingExpensePerCycle: Long,
    val closingBonusPercent: Int = 0,
    val maxLevel: Int = 5
)

@Serializable
data class ChatMessage(
    val id: String,
    val fromPlayer: Boolean,
    val text: String,
    val proposedPrice: Long? = null,
    val tacticLabel: String? = null,
    val timestampMillis: Long = 0L
)

@Serializable
data class NegotiationChat(
    val id: String,
    val customer: CustomerOffer,
    val ownedCarId: String,
    val carModelId: String,
    val carName: String,
    val lastAskingPrice: Long,
    val customerCounterOffer: Long,
    val round: Int = 1,
    val maxRounds: Int = 4,
    val mood: String = "Interessado",
    val isClosed: Boolean = false,
    val hasUnread: Boolean = true,
    val isOrderLead: Boolean = false,
    val createdAtMillis: Long = 0L,
    val messages: List<ChatMessage> = emptyList()
)

enum class ChatTactic(
    val shortTitle: String,
    val badgeText: String,
    val bonusChancePercent: Int,
    val costBrl: Long,
    val risksExtraPatience: Boolean = false
) {
    NONE("Proposta normal", "Padrão", 0, 0L, false),
    PROCEDENCIA("Laudo & Revisão", "+6% · Grátis", 6, 0L, false),
    TANQUE_TRANSFERENCIA("Tanque + Transf.", "+14% · -R$ 1,5 mil", 14, 1_500L, false),
    GARANTIA_1_ANO("Garantia 1 ano", "+20% · -R$ 2,5 mil", 20, 2_500L, false),
    URGENCIA("Outro interessado", "+12% · Arriscado", 12, 0L, true)
}

enum class TuningUpgrade(
    val title: String,
    val shortBadge: String,
    val effectSummary: String,
    val hpBonusPercent: Int,
    val valueBonusPercent: Int,
    val showraceBonus: Int,
    val priceFraction: Double
) {
    STAGE_1_REMAP("Stage 1 · Remap ECU", "STAGE 1", "+15% cv · +12% valor", 15, 12, 20, 0.08),
    EXHAUST_DOWNPIPE("Escape & Downpipe Inox", "ESCAPE", "+12% cv · +10% valor", 12, 10, 16, 0.07),
    WHEELS_SUSPENSION("Rodas Forjadas & Coilover", "RODAS", "+6% cv · +14% valor", 6, 14, 24, 0.09),
    CARBON_AERO("Kit Aero Carbono", "AERO", "+8% cv · +16% valor", 8, 16, 30, 0.12),
    TURBO_PRO("Turbina / Supercharger Pro", "TURBO PRO", "+32% cv · +25% valor", 32, 25, 42, 0.18)
}

data class ShowraceEvent(
    val id: String,
    val title: String,
    val category: String,
    val trackName: String,
    val entryFee: Long,
    val targetPowerScore: Int,
    val cashReward: Long,
    val pistonsReward: Int,
    val trophiesReward: Int,
    val rivalName: String,
    val rivalCarName: String,
    val accentColorHex: Long
)

@Serializable
enum class PlayerGender(val label: String) {
    MALE("Homem"),
    FEMALE("Mulher")
}

enum class BoostType(val title: String, val description: String, val pistonsCost: Int, val quantity: Int) {
    IPVA_PACK("Pacote 5× IPVA Pago", "+15% de chance de fechar cada negociação", 250, 5),
    SUPER_LUCRO_PACK("Pacote 5× Super Lucro", "Multiplica o lucro líquido da venda por 1,5×", 400, 5),
    UNDO_PACK("Pacote 10× Voltar", "Recupere clientes dispensados por engano", 150, 10),
    CASH_PACK("Maleta de Caixa +R$ 150 mil", "Injete capital imediato no caixa da loja", 500, 150_000),
    MYSTERY_CRATE("Caixa Misteriosa de Carro", "Ganhe um carro Incomum, Raro ou Épico no estoque", 800, 1)
}

enum class RealMoneyProduct(
    val skuId: String,
    val title: String,
    val description: String,
    val tagText: String,
    val priceLabel: String,
    val rewardSummary: String
) {
    CAR_PASS_VIP(
        "stradale_car_pass_vip",
        "Pacote Purosangue VIP",
        "Ferrari Purosangue no estoque + 10× IPVA + 10× Super Lucro + 10× Voltar",
        "STRADALE CAR PASS · EXCLUSIVO",
        "R$ 19,90",
        "Ferrari Purosangue + 30 Boosts VIP"
    ),
    MYSTERY_CRATE_REAL(
        "stradale_mystery_crate_epic",
        "Caixa Misteriosa Épica",
        "Sorteie um carro Raro, Épico ou Lendário direto na sua garagem",
        "DESTAQUE · SORTEIO GARANTIDO",
        "R$ 9,90",
        "1× Carro Raro, Épico ou Lendário"
    ),
    PISTONS_500(
        "stradale_pistons_500",
        "Pacote +500 Pistões",
        "Recarga rápida de Pistões para boosts, sorteios e oficina",
        "RECARGA · INICIANTE",
        "R$ 4,90",
        "+500 Pistões na conta"
    ),
    PISTONS_2000(
        "stradale_pistons_2000",
        "Baú +2.000 Pistões",
        "Pacote campeão com +33% de Pistões bônus inclusos",
        "MAIS POPULAR · +33% BÔNUS",
        "R$ 14,90",
        "+2.000 Pistões na conta"
    ),
    CAPITAL_1M(
        "stradale_capital_1m",
        "Maleta de Capital +R$ 1 mi",
        "Injete R$ 1 milhão em dinheiro do jogo direto no caixa da loja",
        "CAPITAL IMEDIATO",
        "R$ 12,90",
        "+R$ 1.000.000 no caixa da loja"
    ),
    VIP_COMBO(
        "stradale_combo_vip",
        "Combo Vendedor VIP",
        "5× IPVA Pago + 5× Super Lucro + 10× Voltar + 500 Pistões",
        "COMBO COMPLETO",
        "R$ 19,90",
        "20 Boosts + 500 Pistões"
    ),
    MAGNATA_PACK(
        "stradale_pack_magnata",
        "Mega Pacote Magnata",
        "+6.500 Pistões + R$ 2 mi no caixa + 10× Super Lucro",
        "MELHOR CUSTO-BENEFÍCIO",
        "R$ 39,90",
        "+6.500 Pistões + R$ 2 mi + 10× Lucro"
    )
}

sealed class ProposalOutcome {
    data class Accepted(
        val updatedState: GameState,
        val profit: Long,
        val salePrice: Long,
        val trophiesEarned: Int,
        val unlockedChallenge50: Boolean
    ) : ProposalOutcome()

    data class Rejected(
        val updatedState: GameState,
        val reason: String
    ) : ProposalOutcome()

    data class Defaulted(
        val updatedState: GameState,
        val penalty: Long
    ) : ProposalOutcome()
}
