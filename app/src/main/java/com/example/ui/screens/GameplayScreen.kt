package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.interaction.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GameplayScreen(
    viewModel: GameViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.gameState.collectAsState()
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var isMatchmaking by remember { mutableStateOf(true) }
    var showWildDialog by remember { mutableStateOf(false) }
    var pendingWildCard by remember { mutableStateOf<Card?>(null) }
    var activeReaction by remember { mutableStateOf<String?>(null) }
    var botReaction by remember { mutableStateOf<String?>(null) }
    var botReactionSender by remember { mutableStateOf<String?>(null) }

    // Cinematic Play Burst states matching responsive CSS keyframe transitions
    var lastCardPlayedId by remember { mutableStateOf<String?>(null) }
    val playBurstScale = remember { Animatable(1.0f) }
    val playBurstGlow = remember { Animatable(0.0f) }

    LaunchedEffect(state.lastPlayedCard) {
        val card = state.lastPlayedCard
        if (card != null && card.id != lastCardPlayedId) {
            lastCardPlayedId = card.id
            playBurstScale.snapTo(0.6f)
            playBurstGlow.snapTo(3.5f)
            
            launch {
                playBurstScale.animateTo(
                    1.0f,
                    animationSpec = spring(
                        dampingRatio = 0.5f, // Cinematic bouncy overshoot
                        stiffness = Spring.StiffnessLow
                    )
                )
            }
            launch {
                playBurstGlow.animateTo(
                    1.0f,
                    animationSpec = tween(800, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    // Automatically scroll to the end/start of cards when hand updates
    LaunchedEffect(state.players.firstOrNull { it.isHuman }?.cards?.size) {
        val cards = state.players.firstOrNull { it.isHuman }?.cards ?: emptyList()
        if (cards.isNotEmpty()) {
            listState.animateScrollToItem(cards.size - 1)
        }
    }

    // Reaction clear timer
    LaunchedEffect(activeReaction) {
        if (activeReaction != null) {
            delay(2000)
            activeReaction = null
        }
    }
    LaunchedEffect(botReaction) {
        if (botReaction != null) {
            delay(2000)
            botReaction = null
            botReactionSender = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        if (isMatchmaking) {
            val username by viewModel.username.collectAsState()
            val coins by viewModel.coins.collectAsState()
            val gems by viewModel.gems.collectAsState()
            MatchmakingScreen(
                username = username,
                coins = coins,
                gems = gems,
                players = state.players,
                onMatchFinished = { isMatchmaking = false },
                onNavigateBack = onNavigateBack
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
            // TOP ACTION BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("back_to_menu")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(if (state.isClockwise) CyberLime else CyberCyan, CircleShape)
                    )
                    Text(
                        text = if (state.isClockwise) "CLOCKWISE PLAY" else "REVERSED PLAY",
                        color = Color.LightGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.5.sp
                    )
                }

                IconButton(
                    onClick = {
                        // Restart game quickly
                        viewModel.startNewGame(state.selectedPlayerCount, state.aiDifficulty)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Restart",
                        tint = Color.White
                    )
                }
            }

            // BOARD AREA WITH PLAYERS ARRANGED around the Green Planet Globe
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.4f)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                // Circular Green Globe Planet (GO) matching sixth image
                Box(
                    modifier = Modifier
                        .size(200.dp) // Perfect compact size to fit in the viewport
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF81C784), Color(0xFF2E7D32)) // Bright green to rich dark green globe gradient
                            )
                        )
                        .border(3.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    // Massive semi-transparent "GO" in the background
                    Text(
                        text = "GO",
                        color = Color.White.copy(alpha = 0.15f),
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic
                    )
                }

                // Draw Players dynamically based on positions
                val human = state.players.firstOrNull { it.isHuman }
                val bots = state.players.filter { !it.isHuman }
                val currentTurnIdx = state.currentTurnIndex
                val activePlayerId = state.players.getOrNull(currentTurnIdx)?.id

                // Arrange other bots in circular points
                bots.forEachIndexed { index, bot ->
                    val angleFactor = index.toFloat() / bots.size
                    // We can position them using alignment layout guides
                    val alignment = when {
                        bots.size == 1 -> Alignment.TopCenter
                        bots.size == 3 -> {
                            when (index) {
                                0 -> Alignment.CenterStart
                                1 -> Alignment.TopCenter
                                else -> Alignment.CenterEnd
                            }
                        }
                        bots.size == 5 -> {
                            when (index) {
                                0 -> Alignment.BottomStart
                                1 -> Alignment.TopStart
                                2 -> Alignment.TopCenter
                                3 -> Alignment.TopEnd
                                else -> Alignment.BottomEnd
                            }
                        }
                        else -> { // 7 bots
                            when (index) {
                                0 -> Alignment.BottomStart
                                1 -> Alignment.CenterStart
                                2 -> Alignment.TopStart
                                3 -> Alignment.TopCenter
                                4 -> Alignment.TopEnd
                                5 -> Alignment.CenterEnd
                                else -> Alignment.BottomEnd
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        contentAlignment = alignment
                    ) {
                        PlayerNode(
                            player = bot,
                            isActive = bot.id == activePlayerId,
                            modifier = Modifier.testTag("player_node_${bot.id}")
                        )
                    }
                }

                // Human node at bottom center
                if (human != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 2.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        PlayerNode(
                            player = human,
                            isActive = human.id == activePlayerId,
                            modifier = Modifier.testTag("player_node_human")
                        )
                    }
                }

                // CENTER PLAY PILE / DECK
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Draw Deck (Clickable to draw card)
                        Box(
                            modifier = Modifier
                                .size(width = 54.dp, height = 76.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .cartoonCard(CardColor.RED, shapeRadius = 8.dp)
                                .cartoonBorder(borderColor = Color.Black, borderWidth = 2.dp, shapeRadius = 8.dp)
                                .clickable {
                                    if (state.players.getOrNull(state.currentTurnIndex)?.isHuman == true) {
                                        viewModel.drawCard()
                                    }
                                }
                                .testTag("draw_deck_pile"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "UNO",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "MERCY",
                                    color = CyberAmber,
                                    fontSize = 7.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Discard Pile Top Card
                        val topCard = state.lastPlayedCard
                        if (topCard != null) {
                            val cardBgColor = when (state.activeColor) {
                                CardColor.RED -> CyberRed
                                CardColor.BLUE -> CyberCyan
                                CardColor.YELLOW -> CyberAmber
                                CardColor.GREEN -> CyberLime
                                else -> Color.DarkGray
                            }

                            Box(
                                modifier = Modifier
                                    .scale(playBurstScale.value)
                                    .size(width = 54.dp, height = 76.dp)
                                    .neonGlowEffect(
                                        color = cardBgColor,
                                        intensity = playBurstGlow.value,
                                        glowRadius = 12.dp,
                                        shapeRadius = 8.dp
                                    )
                                    .clip(RoundedCornerShape(8.dp))
                                    .cartoonCard(topCard.color, shapeRadius = 8.dp)
                                    .cartoonBorder(borderColor = Color.Black, borderWidth = 2.dp, shapeRadius = 8.dp)
                                    .testTag("discard_pile_top_card"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = topCard.type.displayName,
                                        color = if (state.activeColor == CardColor.YELLOW) Color.Black else Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 2.dp)
                                    )
                                    if (topCard.color == CardColor.WILD) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(Color.White, CircleShape)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Pulse active multiplier for stack draw
                    AnimatedVisibility(
                        visible = state.activeDrawStack > 0,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut()
                    ) {
                        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                        val scale by infiniteTransition.animateFloat(
                            initialValue = 0.95f,
                            targetValue = 1.15f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(800, easing = LinearEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "scale"
                        )
                        Box(
                            modifier = Modifier
                                .scale(scale)
                                .background(CyberRed, RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+${state.activeDrawStack} DRAWS",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }

                // Show player reaction triggers above center pile
                if (activeReaction != null) {
                    Box(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(50))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .align(Alignment.BottomCenter)
                            .offset(y = (-60).dp)
                    ) {
                        Text(text = "You: $activeReaction", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                if (botReaction != null && botReactionSender != null) {
                    Box(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(50))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .align(Alignment.TopCenter)
                            .offset(y = 60.dp)
                    ) {
                        Text(text = "$botReactionSender: $botReaction", color = CyberCyan, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // FLOATING GAME LOG INDICATOR (Pill HUD to replace heavy separate logs block)
            val latestLog = state.logs.lastOrNull()
            if (latestLog != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .border(1.dp, CyberCyan.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "📢 $latestLog",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // USER INTERACTIVE PANEL (CARDS & CONTROLS)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BottomNavBg)
                    .padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Controls Row (UNO, Reaction Emotes, Draw)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reaction Emojis Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("😂", "😡", "🔥", "💀", "GG", "Oops").forEach { emoji ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceDark)
                                    .clickable {
                                        activeReaction = emoji
                                        // Random bot reaction
                                        if (Random.nextFloat() > 0.4) {
                                            scope.launch {
                                                delay(800)
                                                botReactionSender = state.players.filter { !it.isHuman && !it.isEliminated }.randomOrNull()?.name ?: "Opponent"
                                                botReaction = listOf("💀", "🔥", "No Mercy!", "Well played", "Oops").random()
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 12.sp)
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Draw Card Button
                        TextButton(
                            onClick = {
                                if (state.players.getOrNull(state.currentTurnIndex)?.isHuman == true) {
                                    viewModel.drawCard()
                                }
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = CyberCyan)
                        ) {
                            Text("DRAW CARD", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        // UNO Call Button
                        AnimatedVisibility(visible = state.showUnoButton) {
                            Button(
                                onClick = { viewModel.callUno() },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberAmber),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("uno_call_btn")
                            ) {
                                Text(
                                    text = "CALL UNO!",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Horizontal scrollable player hand
                val humanPlayer = state.players.firstOrNull { it.isHuman }
                if (humanPlayer != null) {
                    if (humanPlayer.cards.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "No cards left!", color = Color.Gray)
                        }
                    } else {
                        LazyRow(
                            state = listState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy((-16).dp) // Card overlapping layout!
                        ) {
                            items(humanPlayer.cards, key = { it.id }) { card ->
                                val playable = viewModel.isCardPlayable(card)
                                val cardColor = when (card.color) {
                                    CardColor.RED -> CyberRed
                                    CardColor.BLUE -> CyberCyan
                                    CardColor.YELLOW -> CyberAmber
                                    CardColor.GREEN -> CyberLime
                                    else -> Color.DarkGray
                                }

                                val interactionSource = remember { MutableInteractionSource() }
                                val isHovered by interactionSource.collectIsHoveredAsState()
                                val isPressed by interactionSource.collectIsPressedAsState()

                                val hoverScale by animateFloatAsState(
                                    targetValue = when {
                                        isPressed -> 1.0f
                                        isHovered -> 1.18f
                                        playable -> 1.05f
                                        else -> 0.9f
                                    },
                                    animationSpec = spring(
                                        dampingRatio = 0.55f,
                                        stiffness = Spring.StiffnessLow
                                    ),
                                    label = "HoverScale"
                                )

                                val hoverOffsetY by animateDpAsState(
                                    targetValue = when {
                                        isPressed -> (-6).dp
                                        isHovered -> (-24).dp
                                        playable -> (-12).dp
                                        else -> 0.dp
                                    },
                                    animationSpec = spring(
                                        dampingRatio = 0.55f,
                                        stiffness = Spring.StiffnessLow
                                    ),
                                    label = "HoverOffset"
                                )

                                val hoverRotation by animateFloatAsState(
                                    targetValue = when {
                                        isPressed -> -3f
                                        isHovered -> 6f
                                        else -> 0f
                                    },
                                    animationSpec = spring(
                                        dampingRatio = 0.5f,
                                        stiffness = Spring.StiffnessMedium
                                    ),
                                    label = "HoverRotation"
                                )

                                Box(
                                    modifier = Modifier
                                        .offset(y = hoverOffsetY)
                                        .graphicsLayer {
                                            scaleX = hoverScale
                                            scaleY = hoverScale
                                            rotationZ = hoverRotation
                                        }
                                        .size(width = 75.dp, height = 110.dp)
                                        .cinematicCardGlow(
                                            playable = playable,
                                            cardColor = cardColor,
                                            interactionSource = interactionSource
                                        )
                                        .clip(RoundedCornerShape(12.dp))
                                        .cartoonCard(card.color, shapeRadius = 12.dp)
                                        .cartoonBorder(
                                            borderColor = if (playable || isHovered) Color(0xFFFFD600) else Color.Black,
                                            borderWidth = if (playable || isHovered) 3.dp else 2.dp,
                                            shapeRadius = 12.dp
                                        )
                                        .clickable(
                                            interactionSource = interactionSource,
                                            indication = null, // Custom physical responses replace default indicator overlays
                                            enabled = playable
                                        ) {
                                            if (card.color == CardColor.WILD) {
                                                pendingWildCard = card
                                                showWildDialog = true
                                            } else {
                                                viewModel.playCard(card)
                                            }
                                        }
                                        .testTag("hand_card_${card.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = card.type.displayName,
                                            color = if (card.color == CardColor.YELLOW) Color.Black else Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        if (card.color == CardColor.WILD) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .background(Color.White, CircleShape)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // WILD COLOR CHOICE DIALOG
        if (showWildDialog && pendingWildCard != null) {
            AlertDialog(
                onDismissRequest = {
                    showWildDialog = false
                    pendingWildCard = null
                },
                confirmButton = {},
                title = {
                    Text(
                        text = "CHOOSE COLOR",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                },
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            CardColor.RED to CyberRed,
                            CardColor.BLUE to CyberCyan,
                            CardColor.YELLOW to CyberAmber,
                            CardColor.GREEN to CyberLime
                        ).forEach { (color, uiColor) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(uiColor)
                                    .clickable {
                                        val card = pendingWildCard
                                        if (card != null) {
                                            viewModel.playCard(card, color)
                                        }
                                        showWildDialog = false
                                        pendingWildCard = null
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = color.name,
                                    color = if (color == CardColor.YELLOW) Color.Black else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                },
                containerColor = SurfaceDark,
                shape = RoundedCornerShape(24.dp)
            )
        }

        // SWAP HAND CHOICE DIALOG
        if (state.showSwapDialog) {
            AlertDialog(
                onDismissRequest = {}, // Cannot dismiss, must make a choice!
                confirmButton = {},
                title = {
                    Text(
                        text = "SWAP HAND WITH PLAYER",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        state.players.filter { !it.isEliminated && it.id != "human" }.forEach { player ->
                            Button(
                                onClick = {
                                    viewModel.swapHandWithPlayer(player.id)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceDark),
                                border = BorderStroke(1.dp, CyberCyan),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = player.name, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(text = "${player.cards.size} Cards", color = Color.Gray, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                },
                containerColor = SurfaceDark,
                shape = RoundedCornerShape(24.dp)
            )
        }

        // ROULETTE COLOR CHOICE DIALOG
        if (state.showRouletteColorChooser) {
            AlertDialog(
                onDismissRequest = {}, // Cannot dismiss, must make a choice!
                confirmButton = {},
                title = {
                    Text(
                        text = "ROULETTE: CHOOSE TARGET COLOR",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "You must reveal cards one by one until you get a card of the selected color! Wild cards do NOT count.",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(
                                CardColor.RED to CyberRed,
                                CardColor.BLUE to CyberCyan,
                                CardColor.YELLOW to CyberAmber,
                                CardColor.GREEN to CyberLime
                            ).forEach { (color, uiColor) ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(60.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(uiColor)
                                        .clickable {
                                            viewModel.executeRouletteAction(color)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = color.name,
                                        color = if (color == CardColor.YELLOW) Color.Black else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                },
                containerColor = SurfaceDark,
                shape = RoundedCornerShape(24.dp)
            )
        }
    }

        // GAME OVER SPLASH OVERLAY (Try Again Scoreboard matching user image 2)
        if (!state.gameActive && state.winner != null) {
            val playersSorted = remember(state.players) {
                // Winner is always first, then others sorted by card counts (fewer cards = better rank)
                state.players.sortedBy { it.cards.size }
            }
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                // Main Scoreboard Panel
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .fillMaxHeight(0.88f)
                        .border(3.dp, Color(0xFFB0BEC5), RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2C3F))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Header Banner Row
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // "TRY AGAIN!" Ribbon
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                                    .border(2.dp, Color.Black, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 24.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (state.winner?.isHuman == true) "VICTORY!" else "TRY AGAIN!",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    letterSpacing = 1.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "GoWild x2 2v2",
                                color = Color.Gray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Scoreboard Table
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            playersSorted.forEachIndexed { rankIndex, player ->
                                val rankText = when (rankIndex) {
                                    0 -> "1st"
                                    1 -> "2nd"
                                    2 -> "3rd"
                                    else -> "4th"
                                }
                                
                                val isWin = rankIndex < 2 // 2v2 winner and partner win!
                                val coinDelta = if (isWin) "+${state.selectedPlayerCount * 100}" else "-${state.selectedPlayerCount * 50}"
                                val coinDeltaColor = if (isWin) Color(0xFF4CAF50) else Color(0xFFF44336)
                                
                                val rowBg = if (player.isHuman) Color(0x2BFFD54F) else Color(0x13FFFFFF)
                                val rowBorderColor = if (player.isHuman) Color(0xFFFFD54F) else Color(0x13FFFFFF)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(rowBg, RoundedCornerShape(12.dp))
                                        .border(1.5.dp, rowBorderColor, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Rank & Avatar details
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1.5f)
                                    ) {
                                        // Rank display column
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .background(
                                                    if (rankIndex == 0) Color(0xFFFBC02D) else Color(0xFF455A64),
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = rankText,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }

                                        // Avatar and Name
                                        val avatarEmoji = when (player.avatarSeed) {
                                            1, 7 -> "🤠"
                                            2 -> "🐱"
                                            3 -> "🦊"
                                            4 -> "🤖"
                                            5 -> "🐼"
                                            6 -> "👽"
                                            else -> "🤠"
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .background(Color.Black.copy(alpha = 0.2f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = avatarEmoji, fontSize = 16.sp)
                                        }

                                        Column {
                                            Text(
                                                text = player.name,
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (player.isHuman) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = "Lv.42",
                                                        color = Color(0xFFFFD54F),
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Black
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .width(60.dp)
                                                            .height(4.dp)
                                                            .background(Color.Gray.copy(alpha = 0.5f), CircleShape)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxHeight()
                                                                .fillMaxWidth(0.7f)
                                                                .background(Color(0xFF4CAF50), CircleShape)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Coins Earned
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(text = "🪙", fontSize = 12.sp)
                                        Text(
                                            text = coinDelta,
                                            color = coinDeltaColor,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp
                                        )
                                    }

                                    // Actions Buttons (Thumbs up and Plus Friend)
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Thumbs up Green Button
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .background(Color(0xFF4CAF50), RoundedCornerShape(4.dp))
                                                .clickable { /* thumbs up action */ },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = "👍", fontSize = 11.sp)
                                        }

                                        // Plus Friend Green Button
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .background(Color(0xFF4CAF50), RoundedCornerShape(4.dp))
                                                .clickable { /* add friend action */ },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = "➕", fontSize = 11.sp, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }

                        // Bottom Buttons Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // "Play again" green cartoon button
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xFF4CAF50))
                                    .border(2.dp, Color.Black, RoundedCornerShape(20.dp))
                                    .clickable {
                                        viewModel.startNewGame(state.selectedPlayerCount, state.aiDifficulty)
                                        isMatchmaking = true // Restart matchmaking loadings
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Play again",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp
                                )
                            }

                            // "Play again with teammate" orange/yellow button
                            Box(
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xFFFFB300))
                                    .border(2.dp, Color.Black, RoundedCornerShape(20.dp))
                                    .clickable {
                                        viewModel.startNewGame(state.selectedPlayerCount, state.aiDifficulty)
                                        isMatchmaking = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Play again with teammate",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Underneath Text & Lock Icon
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Win or lose coins. Requires higher multiplier.",
                                color = Color.Gray,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Lock",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "Refresh in: 05:49:15",
                                    color = Color.Gray,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerNode(
    player: Player,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val activeBorder = if (isActive) BorderStroke(2.dp, CyberCyan) else BorderStroke(1.dp, Color(0x1AFFFFFF))
    val opacity = if (player.isEliminated) 0.5f else 1f

    Card(
        modifier = modifier
            .width(80.dp)
            .scale(opacity),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) CyberCyan.copy(alpha = 0.08f) else SurfaceDark
        ),
        shape = RoundedCornerShape(16.dp),
        border = activeBorder
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mini representation of Avatar
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        if (player.isHuman) {
                            Brush.linearGradient(colors = listOf(CyberCyan, CyberPurple))
                        } else {
                            Brush.linearGradient(colors = listOf(CyberLime, Color.DarkGray))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = player.name.take(2),
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = player.name,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (player.isEliminated) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dead",
                    tint = CyberRed,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Cards",
                        tint = CyberCyan,
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = "${player.cards.size}",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color.Gray, fontSize = 12.sp)
        Text(text = value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
fun MatchmakingScreen(
    username: String,
    coins: Int,
    gems: Int,
    players: List<Player>,
    onMatchFinished: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var matchedCount by remember { mutableStateOf(1) }
    var matchStatusText by remember { mutableStateOf("SEARCHING FOR PLAYERS..") }
    
    LaunchedEffect(Unit) {
        delay(1200)
        if (players.size > 1) {
            matchedCount = 2
        }
        
        delay(1200)
        if (players.size > 2) {
            matchedCount = 3
        }
        
        delay(1200)
        if (players.size > 3) {
            matchedCount = 4
        }
        
        delay(800)
        matchStatusText = "MATCH FOUND! LOADING BOARD..."
        matchedCount = 5
        
        delay(1200)
        onMatchFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0288D1),
                        Color(0xFF01579B)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable { onNavigateBack() }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(0xFFFFD54F),
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "GO WILD x2",
                        color = Color(0xFFFFD54F),
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        fontStyle = FontStyle.Italic
                    )
                }

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(Color(0xFF4CAF50), CircleShape)
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "?",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        .border(2.dp, Color(0xFFFFD54F), RoundedCornerShape(16.dp))
                        .padding(start = 8.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "🪙", fontSize = 12.sp)
                    Text(
                        text = if (coins >= 1000) "%.1fK".format(coins / 1000f) else "$coins",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(Color(0xFFFFD54F), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "+", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 10.sp)
                    }
                }

                Row(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        .border(2.dp, CyberCyan, RoundedCornerShape(16.dp))
                        .padding(start = 8.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "💎", fontSize = 12.sp)
                    Text(
                        text = "$gems",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(CyberCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "+", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 10.sp)
                    }
                }

                Row(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "🎒", fontSize = 12.sp)
                    Text(
                        text = "BANK",
                        color = Color(0xFFFFD54F),
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = "🎫", fontSize = 12.sp)
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(Color.Red, CircleShape)
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "!", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    Column {
                        Text(text = "Free Pass", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 8.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(6.dp)
                                    .background(Color.Gray.copy(alpha = 0.5f), CircleShape)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(0.5f)
                                        .background(Color(0xFFE040FB), CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(text = "0/50", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val userAvatar = players.firstOrNull { it.isHuman }?.avatarSeed ?: 1
                val userAvatarEmoji = when (userAvatar) {
                    1, 7 -> "🤠"
                    2 -> "🐱"
                    3 -> "🦊"
                    4 -> "🤖"
                    5 -> "🐼"
                    6 -> "👽"
                    else -> "🤠"
                }

                MatchmakingPlayerCard(
                    name = username,
                    avatarEmoji = userAvatarEmoji,
                    isMatched = true,
                    isUser = true
                )

                val bot1 = players.getOrNull(1)
                val bot1Avatar = when (bot1?.avatarSeed ?: 0) {
                    in listOf(1, 7) -> "🤠"
                    2, 5 -> "🐱"
                    3, 8, 11 -> "🦊"
                    4, 14 -> "🤖"
                    else -> "👽"
                }
                MatchmakingPlayerCard(
                    name = bot1?.name ?: "X_RIDER",
                    avatarEmoji = bot1Avatar,
                    isMatched = matchedCount >= 2,
                    isUser = false
                )

                Box(
                    modifier = Modifier
                        .size(54.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VS",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        style = androidx.compose.ui.text.TextStyle(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = Color.Black,
                                offset = androidx.compose.ui.geometry.Offset(2f, 4f),
                                blurRadius = 8f
                            )
                        )
                    )
                }

                val bot2 = players.getOrNull(2)
                val bot2Avatar = when (bot2?.avatarSeed ?: 0) {
                    in listOf(1, 7) -> "🤠"
                    2, 5 -> "🐱"
                    3, 8 -> "🦊"
                    4, 14 -> "🤖"
                    else -> "🐼"
                }
                if (players.size > 2) {
                    MatchmakingPlayerCard(
                        name = bot2?.name ?: "NIGHTMARE",
                        avatarEmoji = bot2Avatar,
                        isMatched = matchedCount >= 3,
                        isUser = false
                    )
                }

                val bot3 = players.getOrNull(3)
                val bot3Avatar = when (bot3?.avatarSeed ?: 0) {
                    in listOf(1, 7) -> "🤠"
                    2, 5 -> "🐱"
                    3, 8 -> "🦊"
                    4 -> "🤖"
                    else -> "👽"
                }
                if (players.size > 3) {
                    MatchmakingPlayerCard(
                        name = bot3?.name ?: "VORTEX",
                        avatarEmoji = bot3Avatar,
                        isMatched = matchedCount >= 4,
                        isUser = false
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = matchStatusText,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .border(1.5.dp, Color(0x3BFFFFFF), RoundedCornerShape(16.dp))
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tips: Skip Cards are worth -20 points when the round ends.",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun MatchmakingPlayerCard(
    name: String,
    avatarEmoji: String,
    isMatched: Boolean,
    isUser: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (isMatched) {
                        if (isUser) {
                            Brush.verticalGradient(colors = listOf(Color(0xFF81D4FA), Color(0xFF0288D1)))
                        } else {
                            Brush.verticalGradient(colors = listOf(Color(0xFFB39DDB), Color(0xFF512DA8)))
                        }
                    } else {
                        Brush.verticalGradient(colors = listOf(Color(0xFF546E7A), Color(0xFF37474F)))
                    }
                )
                .border(
                    width = if (isUser) 3.dp else 2.dp,
                    color = if (isMatched) {
                        if (isUser) Color(0xFFFFD54F) else CyberCyan
                    } else Color.Gray,
                    shape = RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isMatched) {
                Text(text = avatarEmoji, fontSize = 48.sp)
                
                if (isUser) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 4.dp, y = (-4).dp)
                            .background(Color(0xFFFFD54F), RoundedCornerShape(4.dp))
                            .border(1.dp, Color.Black, RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "🏆 V",
                            color = Color.Black,
                            fontWeight = FontWeight.Black,
                            fontSize = 8.sp
                        )
                    }
                }
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Matching Silhouette",
                    tint = Color.White.copy(alpha = 0.25f),
                    modifier = Modifier.size(54.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .width(96.dp)
                .background(
                    if (isMatched) CyberRed else Color(0xFFD32F2F),
                    RoundedCornerShape(12.dp)
                )
                .border(1.5.dp, Color.Black, RoundedCornerShape(12.dp))
                .padding(vertical = 4.dp, horizontal = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isMatched) name else "Matching..",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

