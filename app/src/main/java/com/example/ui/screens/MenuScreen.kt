package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.*
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel

data class MultiplierOption(
    val factor: Int,
    val minCoins: Int,
    val tag: String? = null,
    val tentNumber: Int? = null,
    val bgGradient: Brush
)

@Composable
fun MenuScreen(
    viewModel: GameViewModel,
    onNavigateToGameplay: (playerCount: Int, difficulty: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val username by viewModel.username.collectAsState()
    val level by viewModel.level.collectAsState()
    val coins by viewModel.coins.collectAsState()
    val gems by viewModel.gems.collectAsState()
    val userAvatar by viewModel.userAvatar.collectAsState()
    val userFrame by viewModel.userFrame.collectAsState()
    val activeBet by viewModel.activeBet.collectAsState()

    // Dialog state variables
    var showPlayConfigDialog by remember { mutableStateOf(false) }
    var selectedModeTitle by remember { mutableStateOf("UNO CLASSIC MODE") }
    var configPlayerCount by remember { mutableStateOf(4) }
    var configDifficulty by remember { mutableStateOf("Medium") }
    var selectedBetAmount by remember { mutableStateOf(500) }

    // Private Room Dialog State
    var showPrivateRoomDialog by remember { mutableStateOf(false) }
    var privateRoomTab by remember { mutableStateOf(0) } // 0 = Host, 1 = Join
    var enteredJoinCode by remember { mutableStateOf("") }

    // Avatar emoji mapper
    val avatarEmoji = when (userAvatar) {
        1 -> "🤠"
        2 -> "🐱"
        3 -> "🦊"
        4 -> "🤖"
        5 -> "🐼"
        6 -> "👽"
        else -> "🤠"
    }

    // Avatar Frame Color
    val frameBorderColor = when (userFrame) {
        "VIP 1" -> Color(0xFFE040FB) // Magenta
        "Bronze" -> Color(0xFF8D6E63) // Bronze Brown
        "Silver" -> Color(0xFFB0BEC5) // Silver Grey
        "Gold" -> Color(0xFFFFD54F) // Gold Yellow
        "Platinum" -> CyberCyan
        "Diamond" -> Color(0xFF80DEEA) // Crystal Blue
        "Legend" -> CyberRed
        else -> CyberCyan
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F1E36), // Deep Space Blue
                        Color(0xFF1B325F)  // Vibrant Oceanside Blue
                    )
                )
            )
    ) {
        // Setup high-fidelity multiplier options based on user images
        val multiplierOptions = remember {
            listOf(
                MultiplierOption(2, 200, bgGradient = Brush.verticalGradient(colors = listOf(Color(0xFF5E35B1), Color(0xFF311B92)))),
                MultiplierOption(4, 500, "Wild Weekend", 1, bgGradient = Brush.verticalGradient(colors = listOf(Color(0xFF8E24AA), Color(0xFF4A148C)))),
                MultiplierOption(8, 1000, "Wild Weekend", 3, bgGradient = Brush.verticalGradient(colors = listOf(Color(0xFFAB47BC), Color(0xFF7B1FA2)))),
                MultiplierOption(20, 2000, "Wild Weekend", 5, bgGradient = Brush.verticalGradient(colors = listOf(Color(0xFFBA68C8), Color(0xFF8E24AA)))),
                MultiplierOption(40, 4000, "Wild Weekend", 8, bgGradient = Brush.verticalGradient(colors = listOf(Color(0xFFEC407A), Color(0xFFC2185B)))),
                MultiplierOption(80, 8000, "Wild Weekend", 13, bgGradient = Brush.verticalGradient(colors = listOf(Color(0xFFD81B60), Color(0xFFAD1457)))),
                MultiplierOption(100, 15000, "Time Balloon", 13, bgGradient = Brush.verticalGradient(colors = listOf(Color(0xFFFF5722), Color(0xFFD84315)))),
                MultiplierOption(200, 30000, "Wild Weekend", 20, bgGradient = Brush.verticalGradient(colors = listOf(Color(0xFFE91E63), Color(0xFF880E4F)))),
                MultiplierOption(500, 75000, "Time Balloon", 40, bgGradient = Brush.verticalGradient(colors = listOf(Color(0xFFFF7043), Color(0xFFE64A19)))),
                MultiplierOption(600, 90000, "Wild Weekend", 40, bgGradient = Brush.verticalGradient(colors = listOf(Color(0xFF9C27B0), Color(0xFF4A148C)))),
                MultiplierOption(1000, 150000, "Time Balloon", 40, bgGradient = Brush.verticalGradient(colors = listOf(Color(0xFFFF3D00), Color(0xFFDD2C00))))
            )
        }
        var selectedOption by remember { mutableStateOf(multiplierOptions[0]) }
        var selectedModeTab by remember { mutableStateOf(1) } // 0 = Solo, 1 = 2v2

        // Main structural Layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            
            // ==========================================
            // TOP BAR (Top Row matching user images 3, 4, 5)
            // ==========================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Title "GO WILD" with arrow back icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(0xFFFFD54F),
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { /* Back or close */ }
                    )
                    Text(
                        text = "GO WILD",
                        color = Color(0xFFFFD54F),
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        fontStyle = FontStyle.Italic
                    )
                }

                // Help and Currency Controls
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Help Green button
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(Color(0xFF4CAF50), CircleShape)
                            .border(1.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "?", color = Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }

                    // Coins Display
                    Row(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .border(1.5.dp, Color(0xFFFFD54F), RoundedCornerShape(16.dp))
                            .padding(start = 6.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(text = "🪙", fontSize = 11.sp)
                        Text(
                            text = if (coins >= 1000) "%.1fK".format(coins / 1000f) else "$coins",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp
                        )
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .background(Color(0xFFFFD54F), CircleShape)
                                .clickable { viewModel.purchaseItem(ShopItem("coins_add", "Coins Add", 0, false, "coins", false)) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "+", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 10.sp)
                        }
                    }

                    // Gems Display
                    Row(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .border(1.5.dp, CyberCyan, RoundedCornerShape(16.dp))
                            .padding(start = 6.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(text = "💎", fontSize = 11.sp)
                        Text(
                            text = "$gems",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp
                        )
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .background(CyberCyan, CircleShape)
                                .clickable { },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "+", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 10.sp)
                        }
                    }

                    // Bank Display
                    Row(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(text = "🎒", fontSize = 11.sp)
                        Text(text = "BANK", color = Color(0xFFFFD54F), fontWeight = FontWeight.Black, fontSize = 10.sp)
                    }

                    // Free Pass Display
                    Row(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = "🎫", fontSize = 11.sp)
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(Color.Red, CircleShape)
                                    .align(Alignment.TopEnd)
                                    .offset(x = 3.dp, y = (-3).dp),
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
                                        .width(36.dp)
                                        .height(5.dp)
                                        .background(Color.Gray.copy(alpha = 0.5f), CircleShape)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(0.3f)
                                            .background(Color(0xFFE040FB), CircleShape)
                                    )
                                }
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(text = "15/50", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // ==========================================
            // SOLO / 2v2 TAB SELECTOR (Top Center matching images)
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Row(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .border(1.5.dp, Color(0x2AFFFFFF), RoundedCornerShape(20.dp))
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Solo button
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selectedModeTab == 0) Color(0xFF0288D1) else Color.Transparent)
                            .clickable { selectedModeTab = 0 }
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Solo Mode",
                            tint = if (selectedModeTab == 0) Color.White else Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // 2v2 button
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selectedModeTab == 1) Color(0xFF0288D1) else Color.Transparent)
                            .clickable { selectedModeTab = 1 }
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.People,
                            contentDescription = "2v2 Mode",
                            tint = if (selectedModeTab == 1) Color.White else Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "2v2",
                            color = if (selectedModeTab == 1) Color.White else Color.Gray,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // ==========================================
            // MULTIPLIER CAROUSEL (Horizontal Cards list)
            // ==========================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    multiplierOptions.forEach { option ->
                        val isSelected = selectedOption.factor == option.factor
                        
                        Box(
                            modifier = Modifier
                                .width(128.dp)
                                .height(178.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(option.bgGradient)
                                .border(
                                    width = if (isSelected) 3.dp else 1.5.dp,
                                    color = if (isSelected) Color(0xFFFFD54F) else Color.Black,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable {
                                    selectedOption = option
                                    selectedModeTitle = "GO WILD x${option.factor}"
                                    showPlayConfigDialog = true
                                }
                        ) {
                            // Tent number if available (Top Right)
                            if (option.tentNumber != null) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .background(Color(0xFFF06292), CircleShape)
                                        .border(1.dp, Color.White, CircleShape)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "${option.tentNumber}",
                                        color = Color(0xFFFFD54F),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 8.sp
                                    )
                                }
                            }

                            // Center content (Large multiplier factor inside circle)
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Mini check icon or checklist
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Eligible",
                                    tint = if (coins >= option.minCoins) Color.White else Color.White.copy(alpha = 0.3f),
                                    modifier = Modifier
                                        .size(14.dp)
                                        .align(Alignment.Start)
                                )

                                // Huge Factor Text
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "x${option.factor}",
                                        color = Color.White,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontStyle = FontStyle.Italic,
                                        style = TextStyle(
                                            shadow = androidx.compose.ui.graphics.Shadow(
                                                color = Color.Black.copy(alpha = 0.8f),
                                                offset = androidx.compose.ui.geometry.Offset(2f, 2f),
                                                blurRadius = 4f
                                            )
                                        )
                                    )
                                    
                                    // Coin Entry Amount
                                    Text(
                                        text = "≥${if (option.minCoins >= 1000) "%,d".format(option.minCoins) else option.minCoins}",
                                        color = Color(0xFFFFD54F),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp
                                    )
                                }

                                // Ribbon Tag / Bottom Banner
                                if (option.tag != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                if (option.tag == "Wild Weekend") Color(0xFFE91E63) else Color(0xFFFF9800),
                                                RoundedCornerShape(4.dp)
                                            )
                                            .padding(vertical = 2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = option.tag,
                                            color = Color.White,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 8.sp
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(14.dp))
                                }
                            }
                        }
                    }
                }

                // Help description
                Text(
                    text = "Higher Multiplier = Bigger Wins",
                    color = Color.White.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }

            // ==========================================
            // QUICK START GOLD BUTTON & SOCIAL BOTTOM NAV
            // ==========================================
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Large Gold Quick Start Button matching images
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFFFEE58), Color(0xFFFBC02D))
                            )
                        )
                        .border(2.5.dp, Color.Black, RoundedCornerShape(24.dp))
                        .clickable {
                            viewModel.setActiveBet(selectedOption.minCoins)
                            viewModel.startNewGame(if (selectedModeTab == 1) 4 else 2, "Hard")
                            onNavigateToGameplay(if (selectedModeTab == 1) 4 else 2, "Hard")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Quick Start Go Wild x${selectedOption.factor} ${if (selectedModeTab == 0) "Solo" else "2v2"}",
                        color = Color.Black,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        letterSpacing = 0.5.sp
                    )
                }

                // Bottom Social Indicators Navigation
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                        .border(1.5.dp, Color(0x13FFFFFF), RoundedCornerShape(18.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomSocialButton(
                        label = "SETTINGS",
                        icon = Icons.Default.Settings,
                        tintColor = Color(0xFFFFD54F),
                        onClick = { viewModel.selectTheme("Settings") }
                    )
                    BottomSocialButton(label = "FRIENDS", icon = Icons.Default.People, badgeCount = 3)
                    BottomSocialButton(label = "RANKS", icon = Icons.Default.EmojiEvents)
                    BottomSocialButton(label = "EVENTS", icon = Icons.Default.Casino, badgeCount = 1)
                    BottomSocialButton(label = "BANK", icon = Icons.Default.Savings)
                    BottomSocialButton(label = "SALE", icon = Icons.Default.CardGiftcard, isAlert = true)
                    BottomSocialButton(label = "STORE", icon = Icons.Default.ShoppingCart)
                }
            }
        }

        // ==========================================
        // CARTOON CONFIGURATION DIALOG
        // ==========================================
        if (showPlayConfigDialog) {
            Dialog(onDismissRequest = { showPlayConfigDialog = false }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .border(4.dp, Color.Black, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = selectedModeTitle,
                            color = Color(0xFFFFD54F),
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Player Count Selector
                        Text(
                            text = "PLAYER COUNT",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(2, 3, 4).forEach { count ->
                                val selected = configPlayerCount == count
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (selected) CyberCyan else Color(0xFF2D2D44), RoundedCornerShape(12.dp))
                                        .border(2.dp, Color.Black, RoundedCornerShape(12.dp))
                                        .clickable { configPlayerCount = count }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$count Players",
                                        color = if (selected) Color.Black else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Bot Difficulty Selector
                        Text(
                            text = "BOT DIFFICULTY",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Easy", "Medium", "Hard").forEach { diff ->
                                val selected = configDifficulty == diff
                                val diffColor = when (diff) {
                                    "Hard" -> CyberRed
                                    "Medium" -> CyberCyan
                                    else -> CyberLime
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (selected) diffColor else Color(0xFF2D2D44), RoundedCornerShape(12.dp))
                                        .border(2.dp, Color.Black, RoundedCornerShape(12.dp))
                                        .clickable { configDifficulty = diff }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = diff,
                                        color = if (selected) Color.Black else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Coin Bet Selector
                        Text(
                            text = "COIN BET VALUE",
                            color = Color(0xFFFFD54F),
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(100, 500, 1000, 5000).forEach { bet ->
                                val selected = selectedBetAmount == bet
                                val isAffordable = coins >= bet
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(
                                            if (selected) Color(0xFFFFD54F) else Color(0xFF2D2D44),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .border(2.dp, Color.Black, RoundedCornerShape(12.dp))
                                        .clickable(enabled = isAffordable) { selectedBetAmount = bet }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$bet 🪙",
                                        color = if (selected) Color.Black else if (isAffordable) Color.White else Color.Gray,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Confirm & Start Game (Cartoon 3D)
                        Cartoon3DButton(
                            text = "START MATCH",
                            onClick = {
                                viewModel.setActiveBet(selectedBetAmount)
                                viewModel.startNewGame(configPlayerCount, configDifficulty)
                                showPlayConfigDialog = false
                                onNavigateToGameplay(configPlayerCount, configDifficulty)
                            },
                            backgroundColor = CyberLime,
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        )
                    }
                }
            }
        }

        // ==========================================
        // PRIVATE ROOM DIALOG (PLAY WITH FRIENDS)
        // ==========================================
        if (showPrivateRoomDialog) {
            Dialog(onDismissRequest = { showPrivateRoomDialog = false }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .border(4.dp, Color.Black, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🏠 PLAY WITH FRIENDS",
                            color = CyberLime,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (privateRoomTab == 0) CyberLime else Color.Transparent, RoundedCornerShape(8.dp))
                                    .clickable { privateRoomTab = 0 }
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "HOST ROOM",
                                    color = if (privateRoomTab == 0) Color.Black else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (privateRoomTab == 1) CyberLime else Color.Transparent, RoundedCornerShape(8.dp))
                                    .clickable { privateRoomTab = 1 }
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "JOIN ROOM",
                                    color = if (privateRoomTab == 1) Color.Black else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (privateRoomTab == 0) {
                            Text(
                                text = "Create a private code to invite friends:",
                                color = Color.White,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                Text(text = "ROOM CODE: MERCY-992", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Cartoon3DButton(
                                text = "START HOST GAME",
                                onClick = {
                                    viewModel.setActiveBet(500)
                                    viewModel.startNewGame(4, "Medium")
                                    showPrivateRoomDialog = false
                                    onNavigateToGameplay(4, "Medium")
                                },
                                backgroundColor = CyberLime,
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            )
                        } else {
                            Text(
                                text = "Enter private Room Code to enter:",
                                color = Color.White,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = enteredJoinCode,
                                onValueChange = { enteredJoinCode = it },
                                textStyle = TextStyle(color = Color.White),
                                placeholder = { Text(text = "e.g. MERCY-123", color = Color.Gray) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Cartoon3DButton(
                                text = "JOIN NOW",
                                onClick = {
                                    viewModel.setActiveBet(500)
                                    viewModel.startNewGame(4, "Medium")
                                    showPrivateRoomDialog = false
                                    onNavigateToGameplay(4, "Medium")
                                },
                                backgroundColor = CyberLime,
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GameModeCard(
    title: String,
    subtitle: String,
    iconEmoji: String,
    badge: String? = null,
    bgGradient: Brush,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(150.dp)
            .height(210.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(bgGradient)
            .border(3.dp, Color.Black, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            // Header badge or subtitle
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .background(CyberRed, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = badge, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
                }
            } else {
                Spacer(modifier = Modifier.height(14.dp))
            }

            // High-contrast central emoji representing a 3D icon
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = iconEmoji, fontSize = 38.sp)
            }

            // Titles
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun BottomSocialButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tintColor: Color = Color.White,
    badgeCount: Int = 0,
    isAlert: Boolean = false,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tintColor,
                    modifier = Modifier.size(22.dp)
                )
                
                if (badgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .offset(x = 6.dp, y = (-6).dp)
                            .background(CyberRed, CircleShape)
                            .size(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$badgeCount",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 8.sp
                        )
                    }
                } else if (isAlert) {
                    Box(
                        modifier = Modifier
                            .offset(x = 4.dp, y = (-4).dp)
                            .background(Color(0xFFFFD54F), CircleShape)
                            .size(8.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = if (tintColor == Color.White) Color.LightGray else tintColor,
                fontWeight = FontWeight.Black,
                fontSize = 8.sp
            )
        }
    }
}
