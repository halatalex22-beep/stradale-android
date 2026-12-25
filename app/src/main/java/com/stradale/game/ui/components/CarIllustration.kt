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

@DrawableRes
fun carDrawableFor(modelId: String?, bodyType: BodyType): Int = when (modelId) {
    "mini_cooper_s_2006" -> R.drawable.car_mini_cooper
    "bmw_320i_2008", "bmw_328i_e36", "bmw_m3_competition", "bmw_m5_f90",
    "honda_civic_lxr", "vw_passat_cc_v6", "mercedes_cla_200", "audi_rs3_sedan",
    "chevrolet_opala_41" -> R.drawable.car_bmw_320i
    "audi_a3_sportback_16" -> R.drawable.car_audi_a3
    "vw_golf_gti_sapao", "vw_golf_gti_mk75" -> R.drawable.car_golf_gti
    "volvo_c30_t5" -> R.drawable.car_volvo_c30
    "mercedes_b180_2010" -> R.drawable.car_mercedes_b180
    "ferrari_purosangue" -> R.drawable.car_purosangue
    "porsche_911_gt3", "mazda_mx5_na", "mercedes_amg_gts", "nissan_gtr_r35",
    "audi_r8_v10_gt", "lamborghini_huracan_sto" -> R.drawable.car_porsche_gt3
    "koenigsegg_jesko_attack", "bugatti_chiron_ss", "pagani_zonda_r",
    "mclaren_senna", "lamborghini_aventador_svj" -> R.drawable.car_hypercar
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
 * Displays a high-resolution studio automotive render matched to the vehicle model.
 */
@Composable
fun CarIllustration(
    modelId: String?,
    bodyType: BodyType,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    Image(
        painter = painterResource(id = carDrawableFor(modelId, bodyType)),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier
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
