package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.BottomNavBg
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DarkBg
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: GameViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        var showSplash by remember { mutableStateOf(true) }
        var currentTab by remember { mutableStateOf("home") }
        var inGameplay by remember { mutableStateOf(false) }

        val gameState by viewModel.gameState.collectAsState()
        LaunchedEffect(gameState.gameActive) {
          if (gameState.gameActive) {
            inGameplay = true
          }
        }

        val rank by viewModel.currentRank.collectAsState()
        val shopItems by viewModel.shopItems.collectAsState()
        val isLoggedIn by viewModel.isLoggedIn.collectAsState()

        if (showSplash) {
          SplashScreen(onSplashFinished = { showSplash = false })
        } else if (!isLoggedIn) {
          AuthScreen(viewModel = viewModel, modifier = Modifier.fillMaxSize())
        } else {
          Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
              if (!inGameplay) {
                CustomBottomNavigation(
                  selectedTab = currentTab,
                  onTabSelected = { currentTab = it }
                )
              }
            }
          ) { innerPadding ->
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
                .padding(bottom = if (inGameplay) 0.dp else innerPadding.calculateBottomPadding())
            ) {
              if (inGameplay) {
                GameplayScreen(
                  viewModel = viewModel,
                  onNavigateBack = { inGameplay = false },
                  modifier = Modifier.fillMaxSize()
                )
              } else {
                when (currentTab) {
                  "home" -> {
                    MenuScreen(
                      viewModel = viewModel,
                      onNavigateToGameplay = { playerCount, difficulty ->
                        viewModel.startNewGame(playerCount, difficulty)
                        inGameplay = true
                      },
                      modifier = Modifier.fillMaxSize()
                    )
                  }
                  "vault" -> {
                    VaultScreen(modifier = Modifier.fillMaxSize())
                  }
                  "ranks" -> {
                    LeaderboardScreen(
                      currentRank = rank,
                      modifier = Modifier.fillMaxSize()
                    )
                  }
                  "shop" -> {
                    ShopScreen(
                      items = shopItems,
                      onPurchase = { viewModel.purchaseItem(it) },
                      modifier = Modifier.fillMaxSize()
                    )
                  }
                  "settings" -> {
                    SettingsScreen(modifier = Modifier.fillMaxSize())
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun CustomBottomNavigation(
  selectedTab: String,
  onTabSelected: (String) -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(56.dp)
      .background(BottomNavBg)
      .border(width = 1.dp, color = Color(0x0DFFFFFF))
      .windowInsetsPadding(WindowInsets.navigationBars), // safe bottom gesture area padding
    horizontalArrangement = Arrangement.SpaceAround,
    verticalAlignment = Alignment.CenterVertically
  ) {
    BottomTabItem(
      label = "HOME",
      icon = Icons.Default.Home,
      isSelected = selectedTab == "home",
      onClick = { onTabSelected("home") },
      modifier = Modifier.testTag("tab_home")
    )
    BottomTabItem(
      label = "VAULT",
      icon = Icons.Default.Inventory,
      isSelected = selectedTab == "vault",
      onClick = { onTabSelected("vault") },
      modifier = Modifier.testTag("tab_vault")
    )
    BottomTabItem(
      label = "RANKS",
      icon = Icons.Default.Leaderboard,
      isSelected = selectedTab == "ranks",
      onClick = { onTabSelected("ranks") },
      modifier = Modifier.testTag("tab_ranks")
    )
    BottomTabItem(
      label = "SHOP",
      icon = Icons.Default.ShoppingBag,
      isSelected = selectedTab == "shop",
      onClick = { onTabSelected("shop") },
      modifier = Modifier.testTag("tab_shop")
    )
    BottomTabItem(
      label = "GEAR",
      icon = Icons.Default.Settings,
      isSelected = selectedTab == "settings",
      onClick = { onTabSelected("settings") },
      modifier = Modifier.testTag("tab_settings")
    )
  }
}

@Composable
fun BottomTabItem(
  label: String,
  icon: ImageVector,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .clickable(onClick = onClick)
      .padding(4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = if (isSelected) CyberCyan else Color.Gray,
      modifier = Modifier.size(20.dp)
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = label,
      color = if (isSelected) CyberCyan else Color.Gray,
      fontSize = 9.sp,
      fontWeight = FontWeight.Black,
      letterSpacing = 0.5.sp
    )
  }
}
