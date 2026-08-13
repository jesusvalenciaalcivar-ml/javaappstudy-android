package com.jesus.javaappstudy.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp

// ---------------------------------------------------------------------------
// AVATAR BYTE
// Tamaño base: 72 dp × 88 dp (cabeza + antena).
// Animaciones:
//   • parpadeo: los ojos se cierran ~2 s entre parpadeo y parpadeo.
//   • antena: el LED de la punta escala entre 0.4 y 1.0 con easing.
// ---------------------------------------------------------------------------

@Composable
fun AvatarByte(modifier: Modifier = Modifier) {
    val primary   = Color(0xFF2B2B2B)   // cuerpo: casi negro
    val onPrimary = Color(0xFFF2EDE4)   // ojos/boca: color papel
    val tertiary  = Color(0xFFC46A34)   // LED y cables: terracota

    val infinite = rememberInfiniteTransition(label = "byte")

    val eyeScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue  = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3800
                1f    at 0    using LinearEasing
                1f    at 3200 using FastOutSlowInEasing
                0.08f at 3400 using FastOutSlowInEasing
                1f    at 3600 using FastOutSlowInEasing
                1f    at 3800 using LinearEasing
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "eyeScale"
    )

    val ledScale by infinite.animateFloat(
        initialValue = 0.5f,
        targetValue  = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ledScale"
    )

    Canvas(modifier = modifier.size(width = 72.dp, height = 88.dp)) {
        drawByte(
            primary   = primary,
            onPrimary = onPrimary,
            tertiary  = tertiary,
            eyeScale  = eyeScale,
            ledScale  = ledScale
        )
    }
}

private fun DrawScope.drawByte(
    primary  : Color,
    onPrimary: Color,
    tertiary : Color,
    eyeScale : Float,
    ledScale : Float
) {
    val w = size.width
    val h = size.height

    val bodyTop    = h * 0.22f
    val bodyH      = h * 0.70f
    val bodyW      = w * 0.88f
    val bodyLeft   = (w - bodyW) / 2f
    val corner     = bodyW * 0.18f

    val cableColor   = tertiary
    val cableH       = bodyH * 0.085f
    val cableLen     = w * 0.22f
    val cableCount   = 4
    val cableSpacing = bodyH / (cableCount + 1)

    for (i in 1..cableCount) {
        val cy = bodyTop + cableSpacing * i
        drawRoundRect(
            color        = cableColor,
            topLeft      = Offset(bodyLeft - cableLen, cy - cableH / 2f),
            size         = Size(cableLen, cableH),
            cornerRadius = CornerRadius(cableH / 2f)
        )
        drawRoundRect(
            color        = cableColor,
            topLeft      = Offset(bodyLeft + bodyW, cy - cableH / 2f),
            size         = Size(cableLen, cableH),
            cornerRadius = CornerRadius(cableH / 2f)
        )
    }

    val antennaCx = w / 2f
    val antennaTy = bodyTop * 0.12f
    val antennaBY = bodyTop

    drawLine(
        color       = primary,
        start       = Offset(antennaCx, antennaTy + w * 0.07f * ledScale),
        end         = Offset(antennaCx, antennaBY),
        strokeWidth = w * 0.055f
    )

    val ledR = w * 0.095f * ledScale
    drawCircle(
        color  = tertiary,
        radius = ledR,
        center = Offset(antennaCx, antennaTy + ledR)
    )

    val bodyPath = Path().apply {
        addRoundRect(
            RoundRect(
                rect         = Rect(Offset(bodyLeft, bodyTop), Size(bodyW, bodyH)),
                cornerRadius = CornerRadius(corner)
            )
        )
    }
    drawPath(bodyPath, color = primary)

    val screenPad  = bodyW * 0.10f
    val screenTop  = bodyTop + bodyH * 0.09f
    val screenH    = bodyH * 0.50f
    drawRoundRect(
        color        = onPrimary.copy(alpha = 0.10f),
        topLeft      = Offset(bodyLeft + screenPad, screenTop),
        size         = Size(bodyW - screenPad * 2f, screenH),
        cornerRadius = CornerRadius(corner * 0.5f)
    )

    val eyeR    = bodyW * 0.105f
    val eyeCY   = bodyTop + bodyH * 0.30f
    val eyeSepX = bodyW * 0.22f

    clipPath(bodyPath) {
        for (sign in listOf(-1f, 1f)) {
            val cx = w / 2f + sign * eyeSepX
            drawOval(
                color   = onPrimary,
                topLeft = Offset(cx - eyeR, eyeCY - eyeR * eyeScale),
                size    = Size(eyeR * 2f, eyeR * 2f * eyeScale)
            )
        }
    }

    val mouthW  = bodyW * 0.36f
    val mouthH  = bodyH * 0.065f
    val mouthCY = bodyTop + bodyH * 0.62f
    drawRoundRect(
        color        = onPrimary,
        topLeft      = Offset(w / 2f - mouthW / 2f, mouthCY - mouthH / 2f),
        size         = Size(mouthW, mouthH),
        cornerRadius = CornerRadius(mouthH / 2f)
    )
}

// ---------------------------------------------------------------------------
// Burbuja de chat (ahora publica, para reutilizarse en varias pantallas)
// ---------------------------------------------------------------------------

@Composable
fun BurbujaChat(mensaje: String, modifier: Modifier = Modifier) {
    val colorBurbuja = MaterialTheme.colorScheme.primaryContainer
    val colorTexto   = MaterialTheme.colorScheme.onPrimaryContainer

    Row(
        modifier          = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(modifier = Modifier.size(width = 8.dp, height = 14.dp)) {
            val path = Path().apply {
                moveTo(size.width, 0f)
                lineTo(0f, size.height / 2)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(path = path, color = colorBurbuja)
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(colorBurbuja)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text  = mensaje,
                style = MaterialTheme.typography.bodyMedium,
                color = colorTexto
            )
        }
    }
}