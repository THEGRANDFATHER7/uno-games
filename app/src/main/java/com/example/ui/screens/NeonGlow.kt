package com.example.ui.screens

import android.graphics.BlurMaskFilter
import androidx.compose.animation.core.*
import androidx.compose.foundation.interaction.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import com.example.model.CardColor

@Composable
fun Modifier.metallicCard(
    colorType: CardColor,
    shapeRadius: Dp = 12.dp
): Modifier {
    val sheenTransition = rememberInfiniteTransition(label = "MetallicSheen")
    val sheenOffset by sheenTransition.animateFloat(
        initialValue = -1.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SheenOffset"
    )

    // Deluxe Brushed Metal color gradients
    val brush = when (colorType) {
        CardColor.RED -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFFF1E42), // Hot Neon Ruby
                Color(0xFFCC0E2C), // Satin Cherry
                Color(0xFF990518), // Deep Crimson Steel
                Color(0xFFFF4D6D), // Specular Ruby Highlight
                Color(0xFFCC0E2C),
                Color(0xFF5A0009)  // Shadow Iron
            )
        )
        CardColor.BLUE -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF06BDF4), // Radiant Cyan Chrome
                Color(0xFF0284C7), // Cobalt Brushed Steel
                Color(0xFF1E3A8A), // Midnight Blue Anodized
                Color(0xFF38BDF8), // Electric Ice Highlight
                Color(0xFF0369A1),
                Color(0xFF0F172A)  // Deep Titanium
            )
        )
        CardColor.YELLOW -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFFBBF24), // 24K Gold Bright
                Color(0xFFD97706), // Brushed Bronze
                Color(0xFFFDE68A), // Specular Gold Foil Highlight
                Color(0xFFB45309), // Cast Gold Shadow
                Color(0xFFF59E0B),
                Color(0xFF451A03)  // Smoked Brass
            )
        )
        CardColor.GREEN -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF84CC16), // Cyber Lime Chrome
                Color(0xFF4F8A10), // Olive Anodized
                Color(0xFF14532D), // Deep Emerald Metal
                Color(0xFFA3E635), // Mint Sheen Highlight
                Color(0xFF3F6212),
                Color(0xFF022C22)  // Dark Forest Void
            )
        )
        CardColor.WILD -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFFF2449), // Vivid Chrome Red
                Color(0xFF9333EA), // Royal Violet Pearl
                Color(0xFF22D3EE), // Cyan Metallic
                Color(0xFF84CC16), // Lime Green Anodized
                Color(0xFFFBBF24), // Gold Foil
                Color(0xFFFF2449)
            )
        )
    }

    return this.drawBehind {
        val size = this.size
        // 1. Draw base brushed metal gradient
        drawRoundRect(
            brush = brush,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(shapeRadius.toPx())
        )

        // 2. Draw metallic grain / hairline brush lines (Subtle diagonal laser scratches)
        val lineCount = 14
        for (i in 0..lineCount) {
            val offset = (size.width + size.height) * (i.toFloat() / lineCount)
            drawLine(
                color = Color.White.copy(alpha = 0.04f),
                start = Offset(offset, 0f),
                end = Offset(offset - size.height, size.height),
                strokeWidth = 1.dp.toPx()
            )
        }

        // 3. Draw moving holographic/specular gold-foil laser sheen lines (CSS-like)
        val p = sheenOffset
        val sheenColor = when (colorType) {
            CardColor.YELLOW -> Color(0xFFFFFDF5).copy(alpha = 0.5f) // Warm luxury yellow gold flare
            CardColor.WILD -> Color.White.copy(alpha = 0.7f)        // Ultra reflective iridescent prism flare
            else -> Color.White.copy(alpha = 0.4f)                  // Polished silver/chrome flare
        }

        drawRoundRect(
            brush = Brush.linearGradient(
                colorStops = arrayOf(
                    (p - 0.3f).coerceIn(0f, 1f) to Color.Transparent,
                    (p - 0.08f).coerceIn(0f, 1f) to sheenColor.copy(alpha = 0.05f),
                    p.coerceIn(0f, 1f) to sheenColor,
                    (p + 0.08f).coerceIn(0f, 1f) to sheenColor.copy(alpha = 0.05f),
                    (p + 0.3f).coerceIn(0f, 1f) to Color.Transparent
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(shapeRadius.toPx())
        )
    }
}

@Composable
fun Modifier.metallicBorder(
    isGold: Boolean = false,
    shapeRadius: Dp = 12.dp
): Modifier {
    val borderBrush = if (isGold) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFD700), // Pure Gold
                Color(0xFFB8860B), // Dark Goldenrod
                Color(0xFFFFF8DC), // Cornsilk White Highlight
                Color(0xFFDAA520), // Goldenrod
                Color(0xFF8B6508)  // Antique Bronze Shadow
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFE2E8F0), // Platinum
                Color(0xFF94A3B8), // Slate Steel
                Color(0xFFFFFFFF), // Polished Chrome
                Color(0xFF475569), // Gunmetal
                Color(0xFFCBD5E1)  // Silver
            )
        )
    }
    
    return this.drawBehind {
        val size = this.size
        drawRoundRect(
            brush = borderBrush,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(shapeRadius.toPx()),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
        )
    }
}

@Composable
fun Modifier.cinematicCardGlow(
    playable: Boolean,
    cardColor: Color,
    interactionSource: MutableInteractionSource
): Modifier {
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val pulseVal = if (playable) rememberNeonGlowPulse() else 0f
    
    val targetIntensity = when {
        isPressed -> 2.4f
        isHovered -> 1.9f
        playable -> 0.8f + (pulseVal * 0.4f)
        else -> 0f
    }
    
    val targetGlowRadius = when {
        isPressed -> 18.dp
        isHovered -> 14.dp
        playable -> 9.dp
        else -> 0.dp
    }
    
    val intensity by animateFloatAsState(
        targetValue = targetIntensity,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "GlowIntensity"
    )
    
    val radius by animateDpAsState(
        targetValue = targetGlowRadius,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "GlowRadius"
    )
    
    return if (intensity > 0.05f) {
        this.neonGlowEffect(
            color = cardColor,
            intensity = intensity,
            glowRadius = radius,
            shapeRadius = 12.dp
        )
    } else {
        this
    }
}

@Composable
fun rememberNeonGlowPulse(): Float {
    val transition = rememberInfiniteTransition(label = "NeonPulse")
    return transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 2000
                0.4f at 0 with FastOutSlowInEasing
                0.9f at 400 with LinearEasing
                0.6f at 800 with FastOutLinearInEasing
                1.0f at 1200 with LinearOutSlowInEasing
                0.5f at 1600 with LinearEasing
                0.4f at 2000 with FastOutSlowInEasing
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "PulseFloat"
    ).value
}

@Composable
fun rememberNeonColorCycle(): Color {
    val transition = rememberInfiniteTransition(label = "NeonColor")
    val colorFraction = transition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ColorFraction"
    ).value

    return when {
        colorFraction < 1f -> lerpColor(CyberCyan, CyberPurple, colorFraction)
        colorFraction < 2f -> lerpColor(CyberPurple, CyberRed, colorFraction - 1f)
        colorFraction < 3f -> lerpColor(CyberRed, CyberLime, colorFraction - 2f)
        else -> lerpColor(CyberLime, CyberCyan, colorFraction - 3f)
    }
}

private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
    return Color(
        red = start.red + fraction * (end.red - start.red),
        green = start.green + fraction * (end.green - start.green),
        blue = start.blue + fraction * (end.blue - start.blue),
        alpha = start.alpha + fraction * (end.alpha - start.alpha)
    )
}

fun Modifier.neonGlowEffect(
    color: Color,
    intensity: Float,
    glowRadius: Dp = 10.dp,
    shapeRadius: Dp = 12.dp
): Modifier = this.drawBehind {
    val size = this.size
    val radiusPx = (glowRadius.toPx() * intensity).coerceAtLeast(1f)
    val shapeRadiusPx = shapeRadius.toPx()

    val paint = Paint().apply {
        val argb = color.toArgb()
        this.color = Color(argb)
        asFrameworkPaint().apply {
            maskFilter = BlurMaskFilter(radiusPx, BlurMaskFilter.Blur.OUTER)
        }
    }

    drawIntoCanvas { canvas ->
        canvas.drawRoundRect(
            0f, 0f, size.width, size.height,
            shapeRadiusPx, shapeRadiusPx,
            paint
        )
    }
}

@Composable
fun Modifier.cartoonCard(
    colorType: CardColor,
    shapeRadius: Dp = 12.dp
): Modifier = this.drawBehind {
    val baseColor = when (colorType) {
        CardColor.RED -> Color(0xFFFF3D00)
        CardColor.BLUE -> Color(0xFF2979FF)
        CardColor.YELLOW -> Color(0xFFFFD600)
        CardColor.GREEN -> Color(0xFF00E676)
        CardColor.WILD -> Color(0xFF1E1E1E)
    }

    // Draw flat vibrant cartoon base
    drawRoundRect(
        color = baseColor,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(shapeRadius.toPx())
    )

    if (colorType == CardColor.WILD) {
        val size = this.size
        // Draw a clean 4-quadrant cartoon color wheel/gradient for wild card to look super cartoonish
        drawRoundRect(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color(0xFFFF3D00),
                    Color(0xFF2979FF),
                    Color(0xFF00E676),
                    Color(0xFFFFD600),
                    Color(0xFFFF3D00)
                ),
                center = Offset(size.width / 2f, size.height / 2f)
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(shapeRadius.toPx())
        )
    }
}

@Composable
fun Modifier.cartoonBorder(
    borderColor: Color = Color.Black,
    borderWidth: Dp = 2.5.dp,
    shapeRadius: Dp = 12.dp
): Modifier = this.drawBehind {
    val size = this.size
    drawRoundRect(
        color = borderColor,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(shapeRadius.toPx()),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = borderWidth.toPx())
    )
}

