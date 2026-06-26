package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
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

@Composable
fun LeaderboardScreen(
    currentRank: String,
    modifier: Modifier = Modifier
) {
    val leaderboardUsers = listOf(
        LeaderboardEntry(1, "VORTEX_PRIME", "LEGEND", 25400, true),
        LeaderboardEntry(2, "STORM_CHASER", "MASTER", 21200, false),
        LeaderboardEntry(3, "NO_MERCY_GOD", "MASTER", 19900, false),
        LeaderboardEntry(4, "villain_gj", currentRank, 15400, true), // Current User
        LeaderboardEntry(5, "SLATE_NIGHT", "DIAMOND", 14300, false),
        LeaderboardEntry(6, "CYBER_PULSE", "DIAMOND", 12100, false),
        LeaderboardEntry(7, "ZERO_COOL", "PLATINUM I", 9800, false)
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
                    text = "ROYALE LEAGUE",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp
                )
                Text(
                    text = "Competitive Arena Global Standing",
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = "Leaderboard",
                tint = CyberAmber,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Display current player statistics
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, Color(0x1AFFFFFF))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "YOUR LEAGUE RATING",
                        color = Color.Gray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currentRank,
                        color = CyberCyan,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Box(
                    modifier = Modifier
                        .background(CyberCyan.copy(alpha = 0.15f), RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "TOP 4%",
                        color = CyberCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Standings List
        Text(
            text = "GLOBAL STANDINGS",
            color = Color.Gray,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(leaderboardUsers) { index, entry ->
                val isSelf = entry.username == "villain_gj"
                val bgColor = if (isSelf) SurfaceDark.copy(alpha = 0.9f) else SurfaceDark.copy(alpha = 0.4f)
                val borderColor = if (isSelf) BorderStroke(1.dp, CyberCyan) else BorderStroke(1.dp, Color(0x0AFFFFFF))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bgColor, RoundedCornerShape(14.dp))
                        .border(borderColor, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                        .testTag("leaderboard_item_${index + 1}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Rank Circle
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    when (entry.rankPosition) {
                                        1 -> CyberAmber
                                        2 -> Color.LightGray
                                        3 -> Color(0xFFCD7F32) // Bronze
                                        else -> Color.DarkGray
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${entry.rankPosition}",
                                color = if (entry.rankPosition <= 3) Color.Black else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        Column {
                            Text(
                                text = entry.username,
                                color = if (isSelf) CyberCyan else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = entry.tier,
                                color = Color.Gray,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Text(
                        text = "${entry.points} RP",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

data class LeaderboardEntry(
    val rankPosition: Int,
    val username: String,
    val tier: String,
    val points: Int,
    val online: Boolean
)
