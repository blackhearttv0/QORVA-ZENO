package com.qorva.zeno.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.qorva.zeno.ui.theme.ElectricBlue
import com.qorva.zeno.ui.theme.VioletAccent

@Composable
fun ZenOrb(
    modifier: Modifier = Modifier,
    sizeDp: Dp = 220.dp,
    animated: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "orb")
    val pulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val scale = if (animated) pulse else 1f

    Canvas(modifier = modifier.size(sizeDp)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val radius = (this.size.minDimension / 2f) * 0.72f * scale
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ElectricBlue.copy(alpha = 0.95f), VioletAccent.copy(alpha = 0.75f), Color.Transparent),
                center = center,
                radius = radius * 1.35f
            ),
            radius = radius * 1.35f,
            center = center
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.20f),
            radius = radius * 0.55f,
            center = Offset(center.x - radius * 0.2f, center.y - radius * 0.2f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ElectricBlue, VioletAccent),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )
    }
}
