package com.stradale.game.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.stradale.game.R
import com.stradale.game.model.BodyType

private val whiteStudioCarIds = setOf(
    "audi_a3_sportback_16",
    "bmw_320i_2008",
    "mini_cooper_s_2006",
    "volvo_c30_t5",
    "mercedes_b180_2010",
    "vw_golf_gti_sapao",
    "porsche_911_gt3",
    "ferrari_purosangue",
    "koenigsegg_jesko_attack"
)

/**
 * 1-to-1 unique drawable mapping for every single car model in [com.stradale.game.data.CarCatalog].
 * No two cars in the catalog share the same image.
 */
@DrawableRes
fun carDrawableFor(modelId: String?, bodyType: BodyType): Int = when (modelId) {
    // 6 Starter Cars (studio renders)
    "audi_a3_sportback_16" -> R.drawable.car_audi_a3
    "bmw_320i_2008" -> R.drawable.car_bmw_320i
    "mini_cooper_s_2006" -> R.drawable.car_mini_cooper
    "volvo_c30_t5" -> R.drawable.car_volvo_c30
    "mercedes_b180_2010" -> R.drawable.car_mercedes_b180
    "vw_golf_gti_sapao" -> R.drawable.car_golf_gti

    // Level 1-2 Daily & Classics
    "honda_civic_lxr" -> R.drawable.car_honda_civic
    "chevrolet_opala_41" -> R.drawable.car_opala
    "vw_passat_cc_v6" -> R.drawable.car_passat_cc
    "bmw_328i_e36" -> R.drawable.car_bmw_e36
    "mazda_mx5_na" -> R.drawable.car_miata_na
    "mercedes_cla_200" -> R.drawable.car_mercedes_cla

    // Level 3-4 Performance & Sports
    "vw_golf_gti_mk75" -> R.drawable.car_golf_mk75
    "audi_rs3_sedan" -> R.drawable.car_audi_rs3
    "bmw_m3_competition" -> R.drawable.car_bmw_m3
    "bmw_m5_f90" -> R.drawable.car_bmw_m5
    "mercedes_amg_gts" -> R.drawable.car_amg_gts
    "nissan_gtr_r35" -> R.drawable.car_gtr_nismo

    // Level 5-8 Supercars, Legends & Car Pass
    "porsche_911_gt3" -> R.drawable.car_porsche_gt3
    "audi_r8_v10_gt" -> R.drawable.car_audi_r8
    "lamborghini_huracan_sto" -> R.drawable.car_huracan_sto
    "ferrari_purosangue" -> R.drawable.car_purosangue
    "lamborghini_aventador_svj" -> R.drawable.car_aventador_svj
    "mclaren_senna" -> R.drawable.car_mclaren_senna
    "pagani_zonda_r" -> R.drawable.car_pagani_zonda
    "bugatti_chiron_ss" -> R.drawable.car_bugatti_chiron
    "koenigsegg_jesko_attack" -> R.drawable.car_hypercar

    else -> when (bodyType) {
        BodyType.HATCH -> R.drawable.car_audi_a3
        BodyType.SEDA, BodyType.COUPE -> R.drawable.car_bmw_320i
        BodyType.SUV -> R.drawable.car_purosangue
        BodyType.MINIVAN -> R.drawable.car_mercedes_b180
        BodyType.ESPORTIVO -> R.drawable.car_porsche_gt3
        BodyType.HIPERCARRO -> R.drawable.car_hypercar
    }
}

private val femaleFirstNames = setOf(
    "Mariana", "Fernanda", "Juliana", "Larissa", "Amanda", "Carolina", "Camila", "Beatriz"
)

@DrawableRes
fun customerAvatarDrawableFor(customerName: String): Int {
    val firstName = customerName.substringBefore(" ")
    return if (firstName in femaleFirstNames) {
        R.drawable.avatar_female
    } else {
        R.drawable.avatar_male
    }
}

/**
 * Displays a crisp vehicle image tailored to the exact car model.
 * White-background studio renders use [ContentScale.Fit]; full-bleed real photos
 * are cleanly framed with rounded corners and [ContentScale.Crop].
 */
@Composable
fun CarIllustration(
    modelId: String?,
    bodyType: BodyType,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val isStudio = modelId in whiteStudioCarIds
    val shape = RoundedCornerShape(14.dp)
    Image(
        painter = painterResource(id = carDrawableFor(modelId, bodyType)),
        contentDescription = contentDescription,
        contentScale = if (isStudio) ContentScale.Fit else ContentScale.Crop,
        modifier = if (isStudio) modifier else modifier.clip(shape)
    )
}

/**
 * Displays a 3D stylized customer portrait with an accent frame.
 */
@Composable
fun CustomerAvatar(
    customerName: String,
    accentColorHex: Long,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color(accentColorHex).copy(alpha = 0.14f))
            .border(BorderStroke(2.dp, Color(accentColorHex).copy(alpha = 0.45f)), shape)
    ) {
        Image(
            painter = painterResource(id = customerAvatarDrawableFor(customerName)),
            contentDescription = customerName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
