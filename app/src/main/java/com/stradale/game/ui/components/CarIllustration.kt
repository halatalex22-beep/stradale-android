package com.stradale.game.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.stradale.game.model.BodyType

/**
 * Renders a clean, studio-lit stylized car silhouette tailored to each [BodyType]
 * and colored with the model's paint accent.
 */
@Composable
fun CarIllustration(
    bodyType: BodyType,
    accentColorHex: Long,
    modifier: Modifier = Modifier,
    width: Dp = 132.dp,
    height: Dp = 68.dp
) {
    val bodyColor = Color(accentColorHex)
    val highlight = Color.White.copy(alpha = 0.25f)
    val glassColor = Color(0xFF0F172A).copy(alpha = 0.78f)
    val wheelColor = Color(0xFF111827)
    val rimColor = Color(0xFFCBD5E1)

    Box(modifier = modifier.size(width = width, height = height)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Ground shadow
            drawOval(
                color = Color.Black.copy(alpha = 0.14f),
                topLeft = Offset(w * 0.08f, h * 0.78f),
                size = Size(w * 0.84f, h * 0.16f)
            )

            // Body profile path by body type
            val bodyPath = Path().apply {
                when (bodyType) {
                    BodyType.SUV -> {
                        moveTo(w * 0.08f, h * 0.68f)
                        lineTo(w * 0.10f, h * 0.42f)
                        lineTo(w * 0.28f, h * 0.40f)
                        lineTo(w * 0.36f, h * 0.18f)
                        lineTo(w * 0.78f, h * 0.18f)
                        lineTo(w * 0.89f, h * 0.40f)
                        lineTo(w * 0.93f, h * 0.68f)
                        close()
                    }
                    BodyType.MINIVAN -> {
                        moveTo(w * 0.07f, h * 0.68f)
                        lineTo(w * 0.11f, h * 0.44f)
                        lineTo(w * 0.27f, h * 0.20f)
                        lineTo(w * 0.82f, h * 0.20f)
                        lineTo(w * 0.91f, h * 0.44f)
                        lineTo(w * 0.93f, h * 0.68f)
                        close()
                    }
                    BodyType.HATCH -> {
                        moveTo(w * 0.08f, h * 0.68f)
                        lineTo(w * 0.11f, h * 0.46f)
                        lineTo(w * 0.30f, h * 0.42f)
                        lineTo(w * 0.42f, h * 0.22f)
                        lineTo(w * 0.76f, h * 0.22f)
                        lineTo(w * 0.88f, h * 0.46f)
                        lineTo(w * 0.92f, h * 0.68f)
                        close()
                    }
                    BodyType.HIPERCARRO, BodyType.ESPORTIVO -> {
                        moveTo(w * 0.05f, h * 0.68f)
                        lineTo(w * 0.08f, h * 0.52f)
                        lineTo(w * 0.30f, h * 0.45f)
                        lineTo(w * 0.48f, h * 0.26f)
                        lineTo(w * 0.72f, h * 0.27f)
                        lineTo(w * 0.92f, h * 0.48f)
                        lineTo(w * 0.95f, h * 0.68f)
                        close()
                    }
                    else -> {
                        // SEDA & COUPE
                        moveTo(w * 0.06f, h * 0.68f)
                        lineTo(w * 0.09f, h * 0.47f)
                        lineTo(w * 0.29f, h * 0.43f)
                        lineTo(w * 0.42f, h * 0.23f)
                        lineTo(w * 0.72f, h * 0.23f)
                        lineTo(w * 0.84f, h * 0.43f)
                        lineTo(w * 0.94f, h * 0.50f)
                        lineTo(w * 0.94f, h * 0.68f)
                        close()
                    }
                }
            }

            drawPath(
                path = bodyPath,
                brush = Brush.verticalGradient(
                    colors = listOf(bodyColor.copy(alpha = 0.92f), bodyColor)
                )
            )

            // Studio highlight stripe
            drawRoundRect(
                color = highlight,
                topLeft = Offset(w * 0.16f, h * 0.50f),
                size = Size(w * 0.68f, h * 0.055f),
                cornerRadius = CornerRadius(8f, 8f)
            )

            // Cabin window
            val windowPath = Path().apply {
                when (bodyType) {
                    BodyType.HIPERCARRO, BodyType.ESPORTIVO -> {
                        moveTo(w * 0.36f, h * 0.44f)
                        lineTo(w * 0.50f, h * 0.30f)
                        lineTo(w * 0.69f, h * 0.31f)
                        lineTo(w * 0.78f, h * 0.44f)
                        close()
                    }
                    else -> {
                        moveTo(w * 0.34f, h * 0.42f)
                        lineTo(w * 0.43f, h * 0.26f)
                        lineTo(w * 0.73f, h * 0.26f)
                        lineTo(w * 0.81f, h * 0.42f)
                        close()
                    }
                }
            }
            drawPath(path = windowPath, color = glassColor)

            // Headlight & taillight
            drawRoundRect(
                color = Color(0xFFFEF08A),
                topLeft = Offset(w * 0.08f, h * 0.50f),
                size = Size(w * 0.06f, h * 0.07f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = Color(0xFFEF4444),
                topLeft = Offset(w * 0.87f, h * 0.50f),
                size = Size(w * 0.06f, h * 0.07f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // Wheels
            val wheelRadius = h * 0.165f
            val wheelY = h * 0.68f
            val leftWheelX = w * 0.25f
            val rightWheelX = w * 0.75f

            listOf(leftWheelX, rightWheelX).forEach { cx ->
                drawCircle(color = wheelColor, radius = wheelRadius, center = Offset(cx, wheelY))
                drawCircle(color = rimColor, radius = wheelRadius * 0.56f, center = Offset(cx, wheelY))
                drawCircle(color = wheelColor, radius = wheelRadius * 0.18f, center = Offset(cx, wheelY))
            }
        }
    }
}
