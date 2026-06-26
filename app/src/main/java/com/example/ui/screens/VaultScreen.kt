package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.model.CardColor

@Composable
fun VaultScreen(
    modifier: Modifier = Modifier
) {
    val cardSkins = listOf(
        CardSkin("Classic", "Original vibrant design", true, CyberCyan),
        CardSkin("Gold Cyber", "Prestige yellow neon layout", false, CyberAmber),
        CardSkin("Acid Lime", "Toxic biohazard themed cards", false, CyberLime),
        CardSkin("Matrix Code", "Animated digital rain overlay", false, Color(0xFF10B981)),
        CardSkin("Cosmic Flame", "Pulsating stellar red background", false, CyberRed),
        CardSkin("Royal Eclipse", "Deep violet sovereign back design", false, CyberPurple)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBg)
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "CARD VAULT",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp
                )
                Text(
                    text = "Equip cosmetic card backs & designs.",
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }
            Icon(
                imageVector = Icons.Default.WorkspacePremium,
                contentDescription = "Vault",
                tint = CyberCyan,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(cardSkins) { skin ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .testTag("vault_skin_${skin.name.lowercase().replace(" ", "_")}"),
                    border = BorderStroke(1.dp, Color(0x12FFFFFF))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        val cardColor = when {
                            skin.name.contains("Gold") || skin.name.contains("Classic") -> CardColor.YELLOW
                            skin.name.contains("Flame") -> CardColor.RED
                            skin.name.contains("Lime") || skin.name.contains("Matrix") -> CardColor.GREEN
                            skin.name.contains("Eclipse") -> CardColor.WILD
                            else -> CardColor.BLUE
                        }

                        Box(
                            modifier = Modifier
                                .size(width = 44.dp, height = 60.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .metallicCard(cardColor, shapeRadius = 6.dp)
                                .metallicBorder(isGold = skin.unlocked, shapeRadius = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "9",
                                color = if (cardColor == CardColor.YELLOW) Color.Black else Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = skin.name,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                if (!skin.unlocked) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Locked",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            Text(
                                text = skin.description,
                                color = Color.Gray,
                                fontSize = 9.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

data class CardSkin(
    val name: String,
    val description: String,
    val unlocked: Boolean,
    val color: Color
)
