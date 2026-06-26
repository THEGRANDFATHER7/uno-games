package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    var nameInput by remember { mutableStateOf("") }
    var selectedAvatar by remember { mutableStateOf(1) }
    var errorMessage by remember { mutableStateOf("") }
    
    // Rotating card background effect
    val infiniteTransition = rememberInfiniteTransition(label = "AuthBg")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(25000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "BgRotate"
    )

    val avatars = listOf(
        Pair(1, "🤠"),
        Pair(2, "🐱"),
        Pair(3, "🦊"),
        Pair(4, "🤖"),
        Pair(5, "🐼"),
        Pair(6, "👽")
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFFFF5252), Color(0xFF7F0000)),
                    radius = 1200f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Spiral backgrounds to mimic the first image
        Box(
            modifier = Modifier
                .size(600.dp)
                .rotate(rotationAngle)
                .background(
                    Brush.sweepGradient(
                        colors = listOf(
                            Color(0x1AFFFF00),
                            Color(0x00FFFF00),
                            Color(0x1AFFFF00),
                            Color(0x00FFFF00)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "VILLAIN_GJ GAMES",
                color = CyberAmber,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // 3D Bouncy Title Logo
            Box(
                modifier = Modifier
                    .rotate(-4f)
                    .padding(bottom = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                // 3D shadow layer
                Text(
                    text = "UNO\nNO MERCY",
                    color = Color.Black,
                    fontWeight = FontWeight.Black,
                    fontSize = 42.sp,
                    lineHeight = 38.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.offset(x = 4.dp, y = 4.dp)
                )
                // Front text layer
                Text(
                    text = "UNO\nNO MERCY",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 42.sp,
                    lineHeight = 38.sp,
                    textAlign = TextAlign.Center,
                    style = LocalTextStyle.current.copy(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFF176), Color(0xFFF57F17))
                        )
                    )
                )
            }

            // Central Card Box (Cartoon Card layout with thick border)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(4.dp, Color.Black, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "CREATE YOUR PROFILE",
                        color = CyberCyan,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        letterSpacing = 1.sp
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))

                    // Username input
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            .border(3.dp, Color.Black, RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (nameInput.isEmpty()) {
                            Text(
                                text = "Enter Username...",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = nameInput,
                            onValueChange = { if (it.length <= 14) nameInput = it },
                            textStyle = TextStyle(
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("username_input_field")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Avatar Selection label
                    Text(
                        text = "CHOOSE AVATAR",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Avatars row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        avatars.forEach { (index, emoji) ->
                            val isSelected = selectedAvatar == index
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) CyberCyan else Color(0xFF2D2D44))
                                    .border(3.dp, Color.Black, CircleShape)
                                    .clickable { selectedAvatar = index }
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 20.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            color = CyberRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // 3D Play Button
                    Cartoon3DButton(
                        text = "LET'S PLAY!",
                        onClick = {
                            if (nameInput.isBlank()) {
                                errorMessage = "Please enter a username!"
                            } else {
                                viewModel.setUsername(nameInput)
                                viewModel.setUserAvatar(selectedAvatar)
                                viewModel.login(nameInput)
                            }
                        },
                        backgroundColor = CyberLime,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Social login divider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Color.Gray.copy(alpha = 0.3f))
                        Text(
                            text = " OR CONNECT WITH ",
                            color = Color.Gray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Color.Gray.copy(alpha = 0.3f))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Social login buttons (cartoon 3D style)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Google button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .background(Color(0xFFEA4335), RoundedCornerShape(12.dp))
                                .border(3.dp, Color.Black, RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.setUsername("GooglePlay_Champ")
                                    viewModel.setUserAvatar(3)
                                    viewModel.login("Google_Gamer", "Google")
                                }
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "G Google",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }

                        // Facebook button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .background(Color(0xFF1877F2), RoundedCornerShape(12.dp))
                                .border(3.dp, Color.Black, RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.setUsername("FB_Challenger")
                                    viewModel.setUserAvatar(5)
                                    viewModel.login("FB_Gamer", "Facebook")
                                }
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "f Facebook",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Cartoon3DButton(
    text: String,
    onClick: () -> Unit,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    contentColor: Color = Color.Black
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val offsetAnimation by animateDpAsState(
        targetValue = if (isPressed) 0.dp else 4.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "BtnPress"
    )

    Box(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Shadow/Bottom layer of 3D button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .background(Color.Black, RoundedCornerShape(16.dp))
        )
        // Main button top layer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .offset(y = -offsetAnimation)
                .background(backgroundColor, RoundedCornerShape(16.dp))
                .border(3.dp, Color.Black, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = contentColor,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                letterSpacing = 1.sp
            )
        }
    }
}
