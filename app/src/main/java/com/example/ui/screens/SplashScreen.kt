package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.model.CardColor
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Cinematic Animation Stages (Emulating multi-layer CSS transitions & staggered keyframe delays)
    var currentPhase by remember { mutableStateOf(1) } // 1: Villain_GJ Games Intro, 2: UNO Title Slam
    var startBgGlow by remember { mutableStateOf(false) }
    var startVillainAnim by remember { mutableStateOf(false) }
    var startCardsRise by remember { mutableStateOf(false) }
    var startLogoZoom by remember { mutableStateOf(false) }
    var triggerNoMercySlam by remember { mutableStateOf(false) }
    var triggerScreenShake by remember { mutableStateOf(false) }
    var triggerWhiteFlash by remember { mutableStateOf(false) }
    var showSubtitle by remember { mutableStateOf(false) }

    // Trigger sequential timeline
    LaunchedEffect(Unit) {
        // Phase 1: Deep red background atmospheric pulse & Studio Reveal
        delay(100)
        startBgGlow = true
        delay(150)
        startVillainAnim = true
        
        // Wait for studio logo to display beautifully
        delay(1800)
        
        // Glitch white-flash transition into Phase 2
        triggerWhiteFlash = true
        currentPhase = 2
        delay(100)
        triggerWhiteFlash = false
        
        // Phase 2: UNO No Mercy cards flying up sequentially
        delay(150)
        startCardsRise = true
        
        // The UNO Logo snaps forward dramatically
        delay(600)
        startLogoZoom = true
        
        // "NO MERCY" slams down with theatrical flare & screen shake
        delay(1200)
        triggerNoMercySlam = true
        triggerWhiteFlash = true
        triggerScreenShake = true
        
        delay(150)
        triggerScreenShake = false // Stop screen shake
        triggerWhiteFlash = false
        
        // Final high-contrast cinematic subtitle reveal
        delay(300)
        showSubtitle = true
        
        // Total cinematic sequence duration
        delay(1600)
        onSplashFinished()
    }

    // --- TRANSITION SPECIFICATIONS ---
    
    // Background Radial Scaling transition
    val bgGlowRadius by animateFloatAsState(
        targetValue = if (startBgGlow) 2200f else 800f,
        animationSpec = tween(1500, easing = CubicBezierEasing(0.25f, 1.0f, 0.5f, 1.0f)),
        label = "BgGlowRadius"
    )

    // Studio Logo Transition Specs
    val villainAlpha by animateFloatAsState(
        targetValue = if (startVillainAnim && currentPhase == 1) 1.0f else 0.0f,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "VillainAlpha"
    )
    // Mathematically stable custom overshoot back-out easing curve
    val stableOvershootEasing = Easing { fraction ->
        val t = fraction - 1.0f
        val s = 1.70158f // standard overshoot amount
        t * t * ((s + 1.0f) * t + s) + 1.0f
    }

    val villainScale by animateFloatAsState(
        targetValue = if (startVillainAnim) 1.0f else 0.7f,
        animationSpec = tween(1000, easing = stableOvershootEasing),
        label = "VillainScale"
    )

    // Cinematic particle floating offset
    val infiniteTransition = rememberInfiniteTransition(label = "CinematicEmberFlow")
    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ParticlePhase"
    )

    // Staggered Cards Translate/Scale (Overshoot Bezier)
    val overshootBezier = stableOvershootEasing
    
    val leftCardY by animateFloatAsState(
        targetValue = if (startCardsRise && currentPhase == 2) 0f else 400f,
        animationSpec = tween(800, delayMillis = 0, easing = overshootBezier),
        label = "LeftCardY"
    )
    val leftCardScale by animateFloatAsState(
        targetValue = if (startCardsRise && currentPhase == 2) 1.0f else 0.0f,
        animationSpec = tween(800, delayMillis = 0, easing = overshootBezier),
        label = "LeftCardScale"
    )

    val rightCardY by animateFloatAsState(
        targetValue = if (startCardsRise && currentPhase == 2) 0f else 400f,
        animationSpec = tween(800, delayMillis = 150, easing = overshootBezier),
        label = "RightCardY"
    )
    val rightCardScale by animateFloatAsState(
        targetValue = if (startCardsRise && currentPhase == 2) 1.0f else 0.0f,
        animationSpec = tween(800, delayMillis = 150, easing = overshootBezier),
        label = "RightCardScale"
    )

    val centerCardY by animateFloatAsState(
        targetValue = if (startCardsRise && currentPhase == 2) 0f else 600f,
        animationSpec = tween(900, delayMillis = 300, easing = overshootBezier),
        label = "CenterCardY"
    )
    val centerCardScale by animateFloatAsState(
        targetValue = if (startCardsRise && currentPhase == 2) 1.05f else 0.0f,
        animationSpec = tween(900, delayMillis = 300, easing = overshootBezier),
        label = "CenterCardScale"
    )
    val centerCardRotation by animateFloatAsState(
        targetValue = if (startCardsRise && currentPhase == 2) 720f else 0f,
        animationSpec = tween(1000, delayMillis = 300, easing = CubicBezierEasing(0.19f, 1.0f, 0.22f, 1.0f)),
        label = "CenterCardRotation"
    )

    // Logo Zoom transition with anticipation and snap
    val logoEase = CubicBezierEasing(0.68f, -0.6f, 0.32f, 1.6f)
    val logoScale by animateFloatAsState(
        targetValue = if (startLogoZoom && currentPhase == 2) 1.0f else 0.0f,
        animationSpec = tween(700, easing = logoEase),
        label = "LogoScale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (startLogoZoom && currentPhase == 2) 1.0f else 0.0f,
        animationSpec = tween(500, easing = LinearOutSlowInEasing),
        label = "LogoAlpha"
    )

    // Slam Title transition
    val slamScale by animateFloatAsState(
        targetValue = if (triggerNoMercySlam && currentPhase == 2) 1.0f else 6.0f,
        animationSpec = tween(350, easing = CubicBezierEasing(0.175f, 0.885f, 0.32f, 1.275f)),
        label = "SlamScale"
    )
    val slamAlpha by animateFloatAsState(
        targetValue = if (triggerNoMercySlam && currentPhase == 2) 1.0f else 0.0f,
        animationSpec = tween(200, easing = LinearEasing),
        label = "SlamAlpha"
    )

    // Cinematic screen shake
    val shakeOffset = if (triggerScreenShake) {
        val density = LocalDensity.current
        remember {
            val randomX = Random.nextInt(-16, 16).dp
            val randomY = Random.nextInt(-16, 16).dp
            Offset(randomX.value, randomY.value)
        }
    } else {
        Offset(0f, 0f)
    }

    // Lens flare/white flash overlay
    val whiteFlashAlpha by animateFloatAsState(
        targetValue = if (triggerWhiteFlash) 0.8f else 0.0f,
        animationSpec = if (triggerWhiteFlash) snap() else tween(400, easing = FastOutSlowInEasing),
        label = "WhiteFlashAlpha"
    )

    // Subtitle fade-in and scale-up
    val subtitleAlpha by animateFloatAsState(
        targetValue = if (showSubtitle && currentPhase == 2) 1.0f else 0.0f,
        animationSpec = tween(600, easing = LinearOutSlowInEasing),
        label = "SubtitleAlpha"
    )
    val subtitleScale by animateFloatAsState(
        targetValue = if (showSubtitle && currentPhase == 2) 1.0f else 0.85f,
        animationSpec = tween(600, easing = LinearOutSlowInEasing),
        label = "SubtitleScale"
    )

    // Radial Gradient Background
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF2449),
                        Color(0xFF880217),
                        Color(0xFF2C0006),
                        Color(0xFF0F0002)
                    ),
                    center = Offset.Unspecified,
                    radius = bgGlowRadius
                )
            )
            .graphicsLayer {
                translationX = shakeOffset.x
                translationY = shakeOffset.y
            }
            .testTag("splash_screen_view"),
        contentAlignment = Alignment.Center
    ) {
        // Atmospheric floating hot embers/particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val count = 25
            val progress = particlePhase
            for (i in 0 until count) {
                val seed = i * 423.51f
                val startX = (seed % size.width)
                val startY = ((seed * 1.5f) % size.height)
                
                val xOffset = Math.sin((progress + seed).toDouble()).toFloat() * 30f
                val yOffset = -((progress * 40f + seed) % size.height)
                
                var currentY = startY + yOffset
                if (currentY < 0) currentY += size.height
                
                drawCircle(
                    color = Color(0xFFFF5252).copy(alpha = 0.22f),
                    radius = (seed % 6f) + 2f,
                    center = Offset(startX + xOffset, currentY)
                )
            }
        }

        // Cinematic futuristic screen grid Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridCount = 28
            val gap = size.height / gridCount
            for (i in 0..gridCount) {
                val y = i * gap
                drawLine(
                    color = Color(0x16FF0033),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.5f
                )
            }
        }

        // Phase 1: VILLAIN_GJ GAMES Studio Logo Reveal
        if (currentPhase == 1) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = villainAlpha
                        scaleX = villainScale
                        scaleY = villainScale
                    }
                    .padding(24.dp)
            ) {
                // Outer cyber badge frame
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color(0xFF0A0002))
                        .border(
                            width = 3.dp,
                            brush = Brush.linearGradient(listOf(CyberRed, CyberCyan, CyberPurple)),
                            shape = RoundedCornerShape(32.dp)
                        )
                        .shadow(20.dp, RoundedCornerShape(32.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    // Stylized Geometric "V" Logo Vector Canvas
                    Canvas(modifier = Modifier.fillMaxSize().padding(28.dp)) {
                        val path = androidx.compose.ui.graphics.Path().apply {
                            // Left wing
                            moveTo(size.width * 0.15f, size.height * 0.15f)
                            lineTo(size.width * 0.42f, size.height * 0.85f)
                            lineTo(size.width * 0.58f, size.height * 0.85f)
                            // Right wing
                            lineTo(size.width * 0.85f, size.height * 0.15f)
                            lineTo(size.width * 0.68f, size.height * 0.15f)
                            // Inner V tip
                            lineTo(size.width * 0.5f, size.height * 0.62f)
                            lineTo(size.width * 0.32f, size.height * 0.15f)
                            close()
                        }
                        
                        drawPath(
                            path = path,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFFF1744), Color(0xFFD500F9))
                            )
                        )
                        
                        // Futuristic sharp cross-wire lines
                        drawLine(
                            color = CyberCyan,
                            start = Offset(0f, size.height * 0.5f),
                            end = Offset(size.width, size.height * 0.5f),
                            strokeWidth = 2.5f.dp.toPx()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "VILLAIN_GJ GAMES",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 5.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "STUDIOS PRESENTATION",
                    color = CyberCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Phase 2: Central UNO No Mercy Slam Content
        if (currentPhase == 2) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(24.dp)
            ) {
                // Orbiting Card Container
                val orbitTransition = rememberInfiniteTransition(label = "CardOrbit")
                val orbitAngle by orbitTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(6000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "Orbit"
                )

                Box(
                    modifier = Modifier
                        .height(240.dp)
                        .width(320.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val cardsList = listOf(
                        Triple(CardColor.RED, "+2", -30f),
                        Triple(CardColor.BLUE, "⚡", 30f),
                        Triple(CardColor.YELLOW, "7", 90f),
                        Triple(CardColor.GREEN, "🚫", 150f),
                        Triple(CardColor.WILD, "Mercy", 210f),
                        Triple(CardColor.RED, "+10", 270f)
                    )

                    cardsList.forEachIndexed { idx, (color, label, baseAngle) ->
                        val angleRad = Math.toRadians((orbitAngle + baseAngle).toDouble())
                        val radiusX = 110f
                        val radiusY = 70f
                        val transX = (Math.cos(angleRad) * radiusX).toFloat()
                        val transY = (Math.sin(angleRad) * radiusY).toFloat()

                        Box(
                            modifier = Modifier
                                .size(70.dp, 96.dp)
                                .graphicsLayer {
                                    translationX = transX
                                    translationY = transY
                                    rotationZ = (orbitAngle * 1.5f + idx * 60f) % 360f
                                    scaleX = if (transY > 0) 1.15f else 0.85f
                                    scaleY = if (transY > 0) 1.15f else 0.85f
                                }
                                .shadow(12.dp, RoundedCornerShape(24.dp))
                                .clip(RoundedCornerShape(24.dp))
                                .cartoonCard(color, shapeRadius = 24.dp)
                                .cartoonBorder(borderColor = Color.Black, borderWidth = 2.dp, shapeRadius = 24.dp)
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (color == CardColor.YELLOW) CyberAmber else Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = if (label.length > 3) 11.sp else 22.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Central Game Title Logo (snapping forward)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .graphicsLayer {
                                alpha = logoAlpha
                                scaleX = logoScale
                                scaleY = logoScale
                            }
                            .scale(1.1f)
                    ) {
                        Text(
                            text = "VILLAIN_GJ GAMES PRESENTS",
                            color = CyberCyan,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                        
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "UNO",
                                color = Color.Black,
                                fontSize = 64.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                modifier = Modifier.offset(x = 4.dp, y = 4.dp)
                            )
                            Text(
                                text = "UNO",
                                fontSize = 64.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                style = androidx.compose.ui.text.TextStyle(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0xFFFFF176), Color(0xFFE65100))
                                    )
                                )
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = slamScale
                                    scaleY = slamScale
                                    alpha = slamAlpha
                                }
                                .background(Color.Black, RoundedCornerShape(8.dp))
                                .border(2.dp, CyberRed, RoundedCornerShape(8.dp))
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "NO MERCY",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                letterSpacing = 2.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))

                // Cinematic Subtitle Reveal
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            alpha = subtitleAlpha
                            scaleX = subtitleScale
                            scaleY = subtitleScale
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "16 WILD CARDS. NO RULES. NO ESCAPE.",
                        color = Color(0xFFF3F4F6),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 2.5.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))

                // Scan tracker
                val scanAnim = rememberInfiniteTransition(label = "ScanProgress")
                val scanX by scanAnim.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1200, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "ScanX"
                )

                Box(
                    modifier = Modifier
                        .width(190.dp)
                        .height(3.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(1.5.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(scanX)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(CyberRed, CyberPurple, CyberCyan)
                                ),
                                RoundedCornerShape(1.5.dp)
                            )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "INITIALIZING LOBBY MATRIX...",
                    color = Color.White.copy(alpha = 0.35f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
            }
        }

        // Fullscreen lens flare / white flash overlay
        if (whiteFlashAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(whiteFlashAlpha)
                    .background(Color.White)
            )
        }
    }
}
