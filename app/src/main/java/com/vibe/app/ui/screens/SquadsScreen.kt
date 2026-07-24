package com.vibe.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.vibe.app.data.Squad
import com.vibe.app.data.SquadChatMsg
import com.vibe.app.ui.theme.*
import com.vibe.app.ui.viewmodel.VibeViewModel

@Composable
fun SquadsScreen(
    viewModel: VibeViewModel,
    onOpenSquadHub: () -> Unit
) {
    val squads by viewModel.squads.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Text(
                    text = "SQUADS",
                    style = Typography.displayMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    ),
                    color = TextPrimary
                )
                Text(
                    text = "Compete with other internet cults",
                    style = Typography.labelLarge,
                    color = NeonLime
                )
            }
        }

        // Squad Cards List
        items(squads) { squad ->
            SquadCard(
                squad = squad,
                onClick = {
                    viewModel.selectSquad(squad)
                    onOpenSquadHub()
                }
            )
        }
    }
}

@Composable
fun SquadCard(
    squad: Squad,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .neonBorder(RoundedCornerShape(24.dp), colors = if (squad.rank == 1) PurpleToPink else BlueToLime)
            .background(CardBg)
            .bounceClick(enabled = true, onClick = onClick)
            .padding(18.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = squad.name,
                        style = Typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                        color = TextPrimary
                    )
                    Text(
                        text = "Mascot: ${squad.sharedAiMascot} AI",
                        style = Typography.labelSmall,
                        color = NeonBlue
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "🔥 ${squad.weeklyStreak}w streak",
                        style = Typography.labelSmall.copy(color = NeonPink, fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = squad.description,
                style = Typography.bodyMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Member Avatars list row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    squad.memberAvatars.take(4).forEachIndexed { idx, url ->
                        Image(
                            painter = rememberAsyncImagePainter(url),
                            contentDescription = null,
                            modifier = Modifier
                                .size(28.dp)
                                .offset(x = (-idx * 8).dp)
                                .clip(CircleShape)
                                .border(1.dp, CardBg, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Text(
                        text = "+${squad.memberCount - 4} members",
                        style = Typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.offset(x = (-16).dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Rank #${squad.rank}", style = Typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = NeonLime)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
            Spacer(modifier = Modifier.height(10.dp))

            // Active mission
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🎯", fontSize = 14.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Mission: ${squad.currentMission}",
                    style = Typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SquadHubScreen(
    viewModel: VibeViewModel,
    onBack: () -> Unit
) {
    val squadState by viewModel.selectedSquad.collectAsState()
    val focusManager = LocalFocusManager.current
    var chatText by remember { mutableStateOf("") }

    if (squadState == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val squad = squadState!!

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(squad.name, style = Typography.titleLarge.copy(fontWeight = FontWeight.Black)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(NeonPink.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "Streak ${squad.weeklyStreak} 🔥",
                            style = Typography.labelSmall.copy(color = NeonPink, fontWeight = FontWeight.Bold)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBg, titleContentColor = TextPrimary)
            )
        },
        containerColor = DarkBg
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Voice Room Active Widget
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .neonBorder(RoundedCornerShape(20.dp), colors = BlueToLime)
                        .background(CardBgSecondary)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(NeonLime)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Voice Room Active", style = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Text("${squad.voiceActiveCount} crew members vibing", style = Typography.labelSmall, color = TextMuted)
                            }
                        }

                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = NeonLime),
                            shape = RoundedCornerShape(12.dp),
                            onClick = {},
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Join", style = Typography.labelSmall.copy(fontWeight = FontWeight.Black, color = Color.Black))
                        }
                    }
                }
            }

            // Mission Progression
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(CardBg)
                        .padding(16.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Active Mission", style = Typography.labelSmall, color = TextMuted)
                            Text("${(squad.missionProgress * 100).toInt()}% completed", style = Typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = NeonBlue)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(squad.currentMission, style = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = squad.missionProgress,
                            color = NeonBlue,
                            trackColor = Color.White.copy(alpha = 0.05f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            }

            // Chat Console Box
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(CardBg)
                        .padding(14.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Inner scrollable chat area
                        Box(modifier = Modifier.weight(1f)) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(squad.chatHistory) { msg ->
                                    ChatBubbleRow(msg = msg)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Textfield for mock sending
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextField(
                                value = chatText,
                                onValueChange = { chatText = it },
                                placeholder = { Text("Chat with crew...", color = TextMuted, style = Typography.bodyMedium) },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    disabledContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(
                                    onSend = {
                                        if (chatText.isNotBlank()) {
                                            viewModel.sendSquadChatMessage(squad.id, chatText)
                                            chatText = ""
                                            focusManager.clearFocus()
                                        }
                                    }
                                )
                            )
                            IconButton(
                                onClick = {
                                    if (chatText.isNotBlank()) {
                                        viewModel.sendSquadChatMessage(squad.id, chatText)
                                        chatText = ""
                                        focusManager.clearFocus()
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Send, contentDescription = "Send", tint = NeonPurple)
                            }
                        }
                    }
                }
            }

            // Achievements List
            item {
                Column {
                    Text(
                        "Squad Badges Unlocked",
                        style = Typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                        color = TextPrimary,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        squad.achievements.forEach { badge ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(badge, style = Typography.labelLarge, color = TextPrimary)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun ChatBubbleRow(msg: SquadChatMsg) {
    val senderNameColor = if (msg.isAiMascot) NeonLime else NeonPurple

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(
            text = "[${msg.time}] ",
            style = Typography.labelSmall,
            color = TextMuted
        )
        Text(
            text = "${msg.senderUsername}: ",
            style = Typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = senderNameColor
        )
        Text(
            text = msg.messageText,
            style = Typography.bodyMedium,
            color = TextPrimary
        )
    }
}
