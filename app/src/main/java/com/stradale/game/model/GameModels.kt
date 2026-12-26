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
    val appliedUpgrades: List<String> = emptyList()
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
    val ownedBusinesses: Map<String, Int> = emptyMap()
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

enum class CashShopItem(
    val title: String,
    val description: String,
    val tagText: String,
    val cashCost: Long
) {
    PISTONS_SMALL(
        "Pacote +500 Pistões",
        "Converta saldo do caixa em Pistões para a oficina e sorteios",
        "RECARGA · +500 PISTÕES",
        150_000L
    ),
    PISTONS_MEGA(
        "Baú +2.000 Pistões",
        "Super pacote de Pistões com 17% de desconto no valor unitário",
        "MELHOR OFERTA · -17%",
        500_000L
    ),
    MYSTERY_CRATE_CASH(
        "Caixa Misteriosa de Carro",
        "Sorteie um carro Incomum, Raro ou Épico pagando em dinheiro",
        "SORTEIO · COM DINHEIRO",
        260_000L
    ),
    VIP_COMBO_CASH(
        "Combo Vendedor VIP",
        "Receba 5× IPVA Pago + 5× Super Lucro + 10× Voltar de uma vez",
        "COMBO COMPLETO · 20 BOOSTS",
        220_000L
    ),
    IPVA_CASH(
        "Pacote 5× IPVA Pago",
        "+15% de chance de fechar cada negociação no caixa",
        "+15% FECHAMENTO",
        75_000L
    ),
    SUPER_LUCRO_CASH(
        "Pacote 5× Super Lucro",
        "Multiplica o lucro líquido das suas vendas por 1,5×",
        "LUCRO 1,5×",
        120_000L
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
