package com.vibe.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibe.app.ui.theme.*
import com.vibe.app.ui.viewmodel.VibeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: VibeViewModel,
    onBack: () -> Unit,
    onResetApp: () -> Unit
) {
    val companionName by viewModel.selectedAiCompanion.collectAsState()

    // Mock settings adjustment states
    var sarcasmLevel by remember { mutableStateOf(85f) }
    var hypeCoefficient by remember { mutableStateOf(70f) }
    var notificationSoundStyle by remember { mutableStateOf("Retro Bleep") }
    var isPrivateProfile by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SETTINGS", style = Typography.titleLarge.copy(fontWeight = FontWeight.Black)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBg,
                    titleContentColor = TextPrimary
                )
            )
        },
        containerColor = DarkBg
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Retro Gamer Welcome Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(colors = PurpleToBlue)
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Text(
                            text = "SANDBOX DASHBOARD",
                            style = Typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
                            color = Color.Black
                        )
                        Text(
                            text = "Configure your cultural sandbox parameters.",
                            style = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                }
            }

            // Section: AI Settings
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "$companionName AI Settings",
                            style = Typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = NeonLime
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Sarcasm Slider
                        Text(
                            text = "Sarcasm Coeff: ${sarcasmLevel.toInt()}%",
                            style = Typography.bodyMedium,
                            color = TextPrimary
                        )
                        Slider(
                            value = sarcasmLevel,
                            onValueChange = { sarcasmLevel = it },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = NeonLime,
                                activeTrackColor = NeonLime,
                                inactiveTrackColor = Color.White.copy(alpha = 0.05f)
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Hype Coefficient
                        Text(
                            text = "Hype Coefficient: ${hypeCoefficient.toInt()}%",
                            style = Typography.bodyMedium,
                            color = TextPrimary
                        )
                        Slider(
                            value = hypeCoefficient,
                            onValueChange = { hypeCoefficient = it },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = NeonBlue,
                                activeTrackColor = NeonBlue,
                                inactiveTrackColor = Color.White.copy(alpha = 0.05f)
                            )
                        )
                    }
                }
            }

            // Section: Notification & Audio
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "System Style",
                            style = Typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = NeonPink
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Notification sound style selector simulation
                        Text(
                            text = "Alert sound effect preset:",
                            style = Typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Retro Bleep", "Synth Bass", "Muted Glow").forEach { style ->
                                val isSelected = notificationSoundStyle == style
                                val outlineColors = if (isSelected) PurpleToPink else listOf(Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.05f))

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .neonBorder(RoundedCornerShape(12.dp), 1.dp, outlineColors)
                                        .background(CardBgSecondary)
                                        .bounceClick { notificationSoundStyle = style }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = style,
                                        style = Typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) NeonPink else TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section: Privacy
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Ghost Mode Profile",
                                style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Hide your aura from public leaderboards.",
                                style = Typography.labelSmall,
                                color = TextMuted
                            )
                        }

                        Switch(
                            checked = isPrivateProfile,
                            onCheckedChange = { isPrivateProfile = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NeonBlue,
                                checkedTrackColor = NeonBlue.copy(alpha = 0.3f),
                                uncheckedThumbColor = TextMuted,
                                uncheckedTrackColor = Color.White.copy(alpha = 0.05f)
                            )
                        )
                    }
                }
            }

            // Section: Sandbox Destructive zone
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .neonBorder(RoundedCornerShape(24.dp), 1.5.dp, listOf(Color(0xFFEF4444), Color(0xFF7F1D1D)))
                        .background(CardBgSecondary)
                        .padding(18.dp)
                ) {
                    Column {
                        Text(
                            text = "SANDBOX RECOVERY",
                            style = Typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = Color(0xFFEF4444)
                        )
                        Text(
                            text = "Reset all profile metadata, selected companions, custom posts, and start the app onboarding flow from scratch.",
                            style = Typography.bodyMedium,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .bounceClick {
                                    onResetApp()
                                },
                            onClick = {}
                        ) {
                            Text(
                                text = "Reset Sandbox Environment",
                                style = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                            )
                        }
                    }
                }
            }
        }
    }
}
