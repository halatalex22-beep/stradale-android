package com.stradale.game.data

import com.stradale.game.model.BodyType
import com.stradale.game.model.CarModel
import com.stradale.game.model.CarRarity
import com.stradale.game.model.Employee
import com.stradale.game.model.LeaderboardEntry
import com.stradale.game.model.TrophyStage

object CarCatalog {

    val starterCarIds = listOf(
        "audi_a3_sportback_16",
        "bmw_320i_2008",
        "mini_cooper_s_2006",
        "volvo_c30_t5",
        "mercedes_b180_2010",
        "vw_golf_gti_sapao"
    )

    val cars: List<CarModel> = listOf(
        // --- 6 Starter Cars (exact match to Stradale onboarding) ---
        CarModel(
            id = "audi_a3_sportback_16",
            name = "Audi A3 Sportback 1.6",
            brand = "Audi",
            year = 2008,
            bodyType = BodyType.HATCH,
            horsepower = 102,
            rarity = CarRarity.COMUM,
            basePrice = 50_000L,
            minLevel = 1,
            accentColorHex = 0xFF334155
        ),
        CarModel(
            id = "bmw_320i_2008",
            name = "BMW 320i",
            brand = "BMW",
            year = 2008,
            bodyType = BodyType.SEDA,
            horsepower = 156,
            rarity = CarRarity.INCOMUM,
            basePrice = 52_000L,
            minLevel = 1,
            accentColorHex = 0xFF1E3A5F
        ),
        CarModel(
            id = "mini_cooper_s_2006",
            name = "Mini Cooper S Supercharged",
            brand = "Mini",
            year = 2006,
            bodyType = BodyType.HATCH,
            horsepower = 170,
            rarity = CarRarity.INCOMUM,
            basePrice = 52_000L,
            minLevel = 1,
            accentColorHex = 0xFFB91C1C
        ),
        CarModel(
            id = "volvo_c30_t5",
            name = "Volvo C30 T5 R-Design",
            brand = "Volvo",
            year = 2012,
            bodyType = BodyType.HATCH,
            horsepower = 230,
            rarity = CarRarity.INCOMUM,
            basePrice = 56_000L,
            minLevel = 1,
            accentColorHex = 0xFF0F766E
        ),
        CarModel(
            id = "mercedes_b180_2010",
            name = "Mercedes-Benz B180",
            brand = "Mercedes-Benz",
            year = 2010,
            bodyType = BodyType.MINIVAN,
            horsepower = 116,
            rarity = CarRarity.COMUM,
            basePrice = 58_000L,
            minLevel = 1,
            accentColorHex = 0xFF475569
        ),
        CarModel(
            id = "vw_golf_gti_sapao",
            name = "VW Golf GTI 1.8T (Sapão)",
            brand = "Volkswagen",
            year = 2006,
            bodyType = BodyType.HATCH,
            horsepower = 180,
            rarity = CarRarity.INCOMUM,
            basePrice = 55_000L,
            minLevel = 1,
            accentColorHex = 0xFF1D4ED8
        ),

        // --- Level 1–2 Daily & Enthusiast Classics ---
        CarModel(
            id = "honda_civic_lxr",
            name = "Honda Civic LXR 2.0",
            brand = "Honda",
            year = 2015,
            bodyType = BodyType.SEDA,
            horsepower = 155,
            rarity = CarRarity.COMUM,
            basePrice = 74_000L,
            minLevel = 1,
            accentColorHex = 0xFF64748B
        ),
        CarModel(
            id = "chevrolet_opala_41",
            name = "Chevrolet Opala Comodoro 4.1",
            brand = "Chevrolet",
            year = 1989,
            bodyType = BodyType.SEDA,
            horsepower = 141,
            rarity = CarRarity.RARO,
            basePrice = 85_000L,
            minLevel = 1,
            accentColorHex = 0xFF7C2D12
        ),
        CarModel(
            id = "vw_passat_cc_v6",
            name = "VW Passat CC 3.6 V6",
            brand = "Volkswagen",
            year = 2013,
            bodyType = BodyType.SEDA,
            horsepower = 300,
            rarity = CarRarity.INCOMUM,
            basePrice = 98_000L,
            minLevel = 2,
            accentColorHex = 0xFF1E293B
        ),
        CarModel(
            id = "bmw_328i_e36",
            name = "BMW 328i E36",
            brand = "BMW",
            year = 1997,
            bodyType = BodyType.COUPE,
            horsepower = 193,
            rarity = CarRarity.RARO,
            basePrice = 115_000L,
            minLevel = 2,
            accentColorHex = 0xFF0369A1
        ),
        CarModel(
            id = "mazda_mx5_na",
            name = "Mazda MX-5 Miata NA",
            brand = "Mazda",
            year = 1994,
            bodyType = BodyType.ESPORTIVO,
            horsepower = 131,
            rarity = CarRarity.RARO,
            basePrice = 135_000L,
            minLevel = 2,
            accentColorHex = 0xFFDC2626
        ),
        CarModel(
            id = "mercedes_cla_200",
            name = "Mercedes-Benz CLA 200",
            brand = "Mercedes-Benz",
            year = 2018,
            bodyType = BodyType.SEDA,
            horsepower = 156,
            rarity = CarRarity.INCOMUM,
            basePrice = 158_000L,
            minLevel = 2,
            accentColorHex = 0xFF334155
        ),

        // --- Level 3–4 Performance & Sports ---
        CarModel(
            id = "vw_golf_gti_mk75",
            name = "VW Golf GTI MK7.5",
            brand = "Volkswagen",
            year = 2019,
            bodyType = BodyType.HATCH,
            horsepower = 230,
            rarity = CarRarity.RARO,
            basePrice = 215_000L,
            minLevel = 3,
            accentColorHex = 0xFFDC2626
        ),
        CarModel(
            id = "audi_rs3_sedan",
            name = "Audi RS3 Sedan",
            brand = "Audi",
            year = 2020,
            bodyType = BodyType.SEDA,
            horsepower = 400,
            rarity = CarRarity.EPICO,
            basePrice = 420_000L,
            minLevel = 3,
            accentColorHex = 0xFF0F766E
        ),
        CarModel(
            id = "bmw_m3_competition",
            name = "BMW M3 Competition",
            brand = "BMW",
            year = 2023,
            bodyType = BodyType.SEDA,
            horsepower = 510,
            rarity = CarRarity.EPICO,
            basePrice = 740_000L,
            minLevel = 4,
            accentColorHex = 0xFF065F46
        ),
        CarModel(
            id = "bmw_m5_f90",
            name = "BMW M5 Competition",
            brand = "BMW",
            year = 2022,
            bodyType = BodyType.SEDA,
            horsepower = 625,
            rarity = CarRarity.EPICO,
            basePrice = 890_000L,
            minLevel = 4,
            accentColorHex = 0xFF1E3A8A
        ),
        CarModel(
            id = "mercedes_amg_gts",
            name = "Mercedes-AMG GT S",
            brand = "Mercedes-Benz",
            year = 2019,
            bodyType = BodyType.ESPORTIVO,
            horsepower = 522,
            rarity = CarRarity.EPICO,
            basePrice = 1_150_000L,
            minLevel = 4,
            accentColorHex = 0xFFCA8A04
        ),
        CarModel(
            id = "mitsubishi_lancer_evo9",
            name = "Mitsubishi Lancer Evo IX MR",
            brand = "Mitsubishi",
            year = 2006,
            bodyType = BodyType.SEDA,
            horsepower = 291,
            rarity = CarRarity.INCOMUM,
            basePrice = 245_000L,
            minLevel = 2,
            accentColorHex = 0xFFEAB308
        ),
        CarModel(
            id = "toyota_supra_mk4",
            name = "Toyota Supra MK4 Turbo",
            brand = "Toyota",
            year = 1998,
            bodyType = BodyType.COUPE,
            horsepower = 320,
            rarity = CarRarity.RARO,
            basePrice = 490_000L,
            minLevel = 3,
            accentColorHex = 0xFFDC2626
        ),
        CarModel(
            id = "nissan_skyline_r34",
            name = "Nissan Skyline GT-R R34",
            brand = "Nissan",
            year = 1999,
            bodyType = BodyType.COUPE,
            horsepower = 280,
            rarity = CarRarity.RARO,
            basePrice = 620_000L,
            minLevel = 3,
            accentColorHex = 0xFF1D4ED8
        ),
        CarModel(
            id = "nissan_gtr_r35",
            name = "Nissan GT-R R35 Nismo",
            brand = "Nissan",
            year = 2021,
            bodyType = BodyType.ESPORTIVO,
            horsepower = 600,
            rarity = CarRarity.EPICO,
            basePrice = 1_380_000L,
            minLevel = 4,
            accentColorHex = 0xFF991B1B
        ),

        // --- Level 5–6 Supercars & Legends ---
        CarModel(
            id = "porsche_911_gt3",
            name = "Porsche 911 GT3 (992)",
            brand = "Porsche",
            year = 2024,
            bodyType = BodyType.ESPORTIVO,
            horsepower = 510,
            rarity = CarRarity.EPICO,
            basePrice = 1_950_000L,
            minLevel = 5,
            accentColorHex = 0xFF0284C7
        ),
        CarModel(
            id = "audi_r8_v10_gt",
            name = "Audi R8 V10 GT",
            brand = "Audi",
            year = 2024,
            bodyType = BodyType.ESPORTIVO,
            horsepower = 620,
            rarity = CarRarity.LENDARIO,
            basePrice = 2_650_000L,
            minLevel = 5,
            accentColorHex = 0xFF334155
        ),
        CarModel(
            id = "lamborghini_huracan_sto",
            name = "Lamborghini Huracán STO",
            brand = "Lamborghini",
            year = 2023,
            bodyType = BodyType.ESPORTIVO,
            horsepower = 640,
            rarity = CarRarity.LENDARIO,
            basePrice = 4_200_000L,
            minLevel = 5,
            accentColorHex = 0xFFEA580C
        ),
        CarModel(
            id = "ferrari_purosangue",
            name = "Ferrari Purosangue",
            brand = "Ferrari",
            year = 2026,
            bodyType = BodyType.SUV,
            horsepower = 725,
            rarity = CarRarity.LENDARIO,
            basePrice = 6_790_000L,
            minLevel = 6,
            accentColorHex = 0xFFB91C1C
        ),
        CarModel(
            id = "lamborghini_aventador_svj",
            name = "Lamborghini Aventador SVJ",
            brand = "Lamborghini",
            year = 2021,
            bodyType = BodyType.HIPERCARRO,
            horsepower = 770,
            rarity = CarRarity.LENDARIO,
            basePrice = 7_900_000L,
            minLevel = 6,
            accentColorHex = 0xFF65A30D
        ),
        CarModel(
            id = "mclaren_senna",
            name = "McLaren Senna",
            brand = "McLaren",
            year = 2020,
            bodyType = BodyType.HIPERCARRO,
            horsepower = 800,
            rarity = CarRarity.LENDARIO,
            basePrice = 11_500_000L,
            minLevel = 6,
            accentColorHex = 0xFFD97706,
            isCarPass = true
        ),
        CarModel(
            id = "pagani_zonda_r",
            name = "Pagani Zonda R",
            brand = "Pagani",
            year = 2011,
            bodyType = BodyType.HIPERCARRO,
            horsepower = 750,
            rarity = CarRarity.LENDARIO,
            basePrice = 16_800_000L,
            minLevel = 7,
            accentColorHex = 0xFF1E293B,
            isCarPass = true
        ),
        CarModel(
            id = "bugatti_chiron_ss",
            name = "Bugatti Chiron Super Sport",
            brand = "Bugatti",
            year = 2023,
            bodyType = BodyType.HIPERCARRO,
            horsepower = 1600,
            rarity = CarRarity.LENDARIO,
            basePrice = 24_500_000L,
            minLevel = 7,
            accentColorHex = 0xFF1D4ED8,
            isCarPass = true
        ),
        CarModel(
            id = "koenigsegg_jesko_attack",
            name = "Koenigsegg Jesko Attack",
            brand = "Koenigsegg",
            year = 2025,
            bodyType = BodyType.HIPERCARRO,
            horsepower = 1600,
            rarity = CarRarity.LENDARIO,
            basePrice = 29_900_000L,
            minLevel = 8,
            accentColorHex = 0xFF053B2E,
            isCarPass = true
        )
    )

    private val byId: Map<String, CarModel> = cars.associateBy { it.id }

    fun findById(id: String): CarModel? = byId[id]

    val employees: List<Employee> = listOf(
        Employee(
            id = "emp_vendedor_jr",
            name = "Lucas Ferreira",
            role = "Vendedor Júnior",
            hireCost = 45_000L,
            passiveCashPerMinute = 2_500L,
            closingBonusPercent = 2
        ),
        Employee(
            id = "emp_avaliador",
            name = "Camila Rocha",
            role = "Avaliadora FIPE",
            hireCost = 140_000L,
            passiveCashPerMinute = 7_500L,
            closingBonusPercent = 4
        ),
        Employee(
            id = "emp_gerente_vendas",
            name = "Rafael Mendes",
            role = "Gerente de Showroom",
            hireCost = 420_000L,
            passiveCashPerMinute = 22_000L,
            closingBonusPercent = 6
        ),
        Employee(
            id = "emp_consultor_vip",
            name = "Beatriz Alencar",
            role = "Consultora de Superesportivos",
            hireCost = 1_500_000L,
            passiveCashPerMinute = 85_000L,
            closingBonusPercent = 8
        )
    )

    val trophyRoadStages: List<TrophyStage> = listOf(
        TrophyStage(1, 3, "Primeiras Chaves", cashReward = 35_000L, pistonsReward = 150),
        TrophyStage(2, 8, "Showroom Aquecido", cashReward = 75_000L, pistonsReward = 300),
        TrophyStage(3, 15, "Pista Interlagos I", cashReward = 120_000L, pistonsReward = 500, rewardCarModelId = "mazda_mx5_na"),
        TrophyStage(4, 25, "Negociador Nato", cashReward = 250_000L, pistonsReward = 1_000),
        TrophyStage(5, 35, "Pista Interlagos II", cashReward = 450_000L, pistonsReward = 1_500, rewardCarModelId = "audi_rs3_sedan"),
        TrophyStage(6, 50, "Desafio de 50 Vendas", cashReward = 1_000_000L, pistonsReward = 10_000, rewardCarModelId = "bmw_m5_f90"),
        TrophyStage(7, 75, "Lenda de Le Mans", cashReward = 2_500_000L, pistonsReward = 5_000, rewardCarModelId = "mercedes_amg_gts")
    )

    val customerProfiles: List<Pair<String, Long>> = listOf(
        "Mariana Costa" to 0xFF0F766E,
        "Gabriel Lima" to 0xFF1D4ED8,
        "Fernanda Souza" to 0xFF9333EA,
        "Thiago Oliveira" to 0xFFB45309,
        "Juliana Alves" to 0xFFBE123C,
        "Pedro Henrique" to 0xFF047857,
        "Larissa Martins" to 0xFF4338CA,
        "Bruno Carvalho" to 0xFF334155,
        "Amanda Ribeiro" to 0xFF0369A1,
        "Diego Santana" to 0xFF7C2D12,
        "Carolina Duarte" to 0xFF6D28D9,
        "Matheus Nogueira" to 0xFF065F46
    )

    val simulatedCompetitors: List<LeaderboardEntry> = listOf(
        LeaderboardEntry(0, "Scuderia Paulista", "Enzo Ferrari Jr.", 48_500_000L, 412),
        LeaderboardEntry(0, "Garage 011 Motors", "Felipe Massa", 26_200_000L, 289),
        LeaderboardEntry(0, "Autódromo Imports", "Bruna Tavares", 14_800_000L, 198),
        LeaderboardEntry(0, "Veloce Exclusive", "Gustavo Rezende", 8_950_000L, 145),
        LeaderboardEntry(0, "Purosangue Club BR", "Renata Vasconcelos", 5_400_000L, 102),
        LeaderboardEntry(0, "Interlagos Motors", "Caio Monteiro", 2_650_000L, 68),
        LeaderboardEntry(0, "Apex Seminovos", "Henrique Prado", 1_350_000L, 41),
        LeaderboardEntry(0, "Turbo Sul Garage", "Leticia Bastos", 780_000L, 24),
        LeaderboardEntry(0, "Rota 66 Multimarcas", "André Silveira", 520_000L, 12),
        LeaderboardEntry(0, "Box 19 Automóveis", "Vitor Hugo", 390_000L, 5)
    )

    val showraceEvents: List<com.stradale.game.model.ShowraceEvent> = listOf(
        com.stradale.game.model.ShowraceEvent(
            id = "street_interlagos",
            title = "Track Day Interlagos",
            category = "STREET · INICIANTE",
            trackName = "Autódromo de Interlagos · SP",
            entryFee = 0L,
            targetPowerScore = 155,
            cashReward = 35_000L,
            pistonsReward = 120,
            trophiesReward = 1,
            rivalName = "Caio Monteiro",
            rivalCarName = "VW Golf GTI Stage 1",
            accentColorHex = 0xFF10B981
        ),
        com.stradale.game.model.ShowraceEvent(
            id = "drag_402m",
            title = "Arrancada 402m Turbo",
            category = "DRAG · PREPARADOS",
            trackName = "Velopark · Nova Santa Rita",
            entryFee = 15_000L,
            targetPowerScore = 310,
            cashReward = 95_000L,
            pistonsReward = 280,
            trophiesReward = 2,
            rivalName = "Leticia Bastos",
            rivalCarName = "Mitsubishi Lancer Evo IX",
            accentColorHex = 0xFF3B82F6
        ),
        com.stradale.game.model.ShowraceEvent(
            id = "tuning_meet",
            title = "Encontro Tuning Show",
            category = "SHOW & STAGE",
            trackName = "Sambódromo Anhembi · SP",
            entryFee = 40_000L,
            targetPowerScore = 460,
            cashReward = 220_000L,
            pistonsReward = 550,
            trophiesReward = 3,
            rivalName = "Gustavo Rezende",
            rivalCarName = "Nissan Skyline GT-R R34",
            accentColorHex = 0xFFA855F7
        ),
        com.stradale.game.model.ShowraceEvent(
            id = "copa_stradale_gt",
            title = "Copa Stradale GT",
            category = "ELITE · SUPERESPORTIVOS",
            trackName = "Circuito GP Stradale",
            entryFee = 100_000L,
            targetPowerScore = 680,
            cashReward = 600_000L,
            pistonsReward = 1_200,
            trophiesReward = 5,
            rivalName = "Enzo Ferrari Jr.",
            rivalCarName = "Porsche 911 GT3 (992)",
            accentColorHex = 0xFFF59E0B
        )
    )

    val businesses: List<com.stradale.game.model.BusinessUnit> = listOf(
        com.stradale.game.model.BusinessUnit(
            id = "biz_detailing",
            name = "Estética & Lava-Rápido",
            sector = "SERVIÇOS AUTOMOTIVOS",
            description = "Polimento, vitrificação e higienização de veículos da região.",
            baseCost = 80_000L,
            grossRevenuePerCycle = 8_500L,
            operatingExpensePerCycle = 1_500L,
            closingBonusPercent = 1
        ),
        com.stradale.game.model.BusinessUnit(
            id = "biz_despachante",
            name = "Despachante & Vistoria",
            sector = "DOCUMENTAÇÃO & LAUDOS",
            description = "Transferências, emplacamento e laudos cautelares express.",
            baseCost = 220_000L,
            grossRevenuePerCycle = 23_000L,
            operatingExpensePerCycle = 4_000L,
            closingBonusPercent = 3
        ),
        com.stradale.game.model.BusinessUnit(
            id = "biz_oficina",
            name = "Oficina & Funilaria Pro",
            sector = "MANUTENÇÃO & REVISÃO",
            description = "Revisões completas, pintura automotiva e mecânica especializada.",
            baseCost = 550_000L,
            grossRevenuePerCycle = 60_000L,
            operatingExpensePerCycle = 12_000L,
            closingBonusPercent = 2
        ),
        com.stradale.game.model.BusinessUnit(
            id = "biz_locadora",
            name = "Locadora de Esportivos",
            sector = "FROTA PREMIUM",
            description = "Diárias de luxo e esportivos para eventos e executivos.",
            baseCost = 1_400_000L,
            grossRevenuePerCycle = 165_000L,
            operatingExpensePerCycle = 35_000L,
            closingBonusPercent = 3
        ),
        com.stradale.game.model.BusinessUnit(
            id = "biz_financeira",
            name = "Financeira Stradale Bank",
            sector = "CRÉDITO & CONSÓRCIO",
            description = "Financiamento próprio de carros e cartas de consórcio.",
            baseCost = 3_800_000L,
            grossRevenuePerCycle = 450_000L,
            operatingExpensePerCycle = 90_000L,
            closingBonusPercent = 5
        )
    )
}
