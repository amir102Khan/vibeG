package com.vibe.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ModeEdit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.vibe.app.ui.theme.*
import com.vibe.app.ui.viewmodel.VibeViewModel

@Composable
fun ProfileScreen(
    viewModel: VibeViewModel,
    onOpenSettings: () -> Unit
) {
    val user by viewModel.currentUser.collectAsState()
    val posts by viewModel.posts.collectAsState()

    var showMoodDialog by remember { mutableStateOf(false) }
    var moodInput by remember { mutableStateOf("") }

    // Filter user's own posts
    val userPosts = remember(posts, user.username) {
        posts.filter { it.user.username == user.username }
    }

    // Animation for pulsing avatar glow
    val infiniteTransition = rememberInfiniteTransition(label = "profileGlow")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowScale"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Profile Header Section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                // Diagonal Neon gradient banner backing
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.6f)
                        .background(
                            Brush.linearGradient(colors = PurpleToPink)
                        )
                )

                // Settings icon top right
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = TextPrimary)
                }

                // Avatar + Name overlaying banner
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Pulsing Glow behind avatar
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .scale(glowScale)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        NeonPurple.copy(alpha = 0.4f),
                                        Color.Transparent
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(user.avatarUrl),
                            contentDescription = null,
                            modifier = Modifier
                                .size(90.dp)
                                .clip(CircleShape)
                                .border(3.dp, NeonPurple, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = user.name,
                        style = Typography.displayMedium.copy(fontWeight = FontWeight.Black),
                        color = TextPrimary
                    )
                    Text(
                        text = "@${user.username} • Era: ${user.currentEra}",
                        style = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = NeonPink
                    )
                }
            }
        }

        // Aura Display (No followers!)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .neonBorder(RoundedCornerShape(20.dp), colors = BlueToLime)
                    .background(CardBg)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "TOTAL AURA POINTS",
                        style = Typography.labelSmall.copy(letterSpacing = 1.5.sp),
                        color = TextSecondary
                    )
                    Text(
                        text = if (user.auraPoints >= 0) "+${user.auraPoints}" else user.auraPoints.toString(),
                        style = Typography.displayLarge.copy(
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Black,
                            color = NeonLime
                        )
                    )
                }
            }
        }

        // Current Mood Pill
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                        .bounceClick {
                            moodInput = user.currentMood
                            showMoodDialog = true
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(user.currentMood, style = Typography.bodyMedium, color = TextPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.ModeEdit, contentDescription = "Edit Mood", tint = NeonPurple, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        // Gamified Progress Indicators (Delulu, Brainrot, Chaos)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardBg)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Vibe Statistics",
                    style = Typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = TextPrimary
                )

                // Delulu Meter
                VibeStatBar(
                    label = "Delulu Meter",
                    value = user.deluluMeter,
                    color = NeonPink,
                    indicatorEmoji = "🔮"
                )

                // Brainrot Meter
                VibeStatBar(
                    label = "Brainrot Level",
                    value = user.brainrotMeter,
                    color = NeonPurple,
                    indicatorEmoji = "🧠"
                )

                // Chaos Level
                VibeStatBar(
                    label = "Chaos Points",
                    value = user.chaosLevel,
                    color = NeonBlue,
                    indicatorEmoji = "🔥"
                )
            }
        }

        // Badges grid section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Unlocked Badges",
                    style = Typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    user.badges.forEach { badge ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(CardBg)
                                .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = when (badge) {
                                        "Lore Master" -> "👑"
                                        "Certified Brainrot" -> "🤪"
                                        "Chaos Creator" -> "🧨"
                                        else -> "⚡"
                                    },
                                    fontSize = 24.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    badge,
                                    style = Typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // User's own lore drops
        item {
            Text(
                text = "Recent Lore Drops",
                style = Typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                color = TextPrimary,
                modifier = Modifier.padding(PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 12.dp))
            )
        }

        if (userPosts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No lore drops yet. Spill some tea! ☕", style = Typography.bodyMedium, color = TextMuted)
                }
            }
        } else {
            items(userPosts) { post ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardBg)
                        .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(post.contentText, style = Typography.bodyMedium, color = TextPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("💀 ${post.emojiReactions["💀"] ?: 0}", style = Typography.labelSmall, color = TextSecondary)
                            Text("💬 ${post.commentsCount}", style = Typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }

    // Mood status modifier Dialog
    if (showMoodDialog) {
        AlertDialog(
            onDismissRequest = { showMoodDialog = false },
            title = { Text("Update Current Mood", style = Typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
            text = {
                OutlinedTextField(
                    value = moodInput,
                    onValueChange = { moodInput = it },
                    placeholder = { Text("Enter new status...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DarkBg,
                        unfocusedContainerColor = DarkBg,
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.updateUserMood(moodInput)
                        showMoodDialog = false
                    }
                ) {
                    Text("Save", color = NeonPink, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showMoodDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CardBg,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
fun VibeStatBar(
    label: String,
    value: Int,
    color: Color,
    indicatorEmoji: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(indicatorEmoji, fontSize = 14.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(label, style = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
            }
            Text("$value%", style = Typography.bodyMedium.copy(fontWeight = FontWeight.Black), color = color)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.05f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth((value.coerceIn(0, 100)) / 100f)
                    .background(color)
            )
        }
    }
}
