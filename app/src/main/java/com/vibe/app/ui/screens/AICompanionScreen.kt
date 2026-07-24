package com.vibe.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibe.app.data.SquadChatMsg
import com.vibe.app.ui.theme.*
import com.vibe.app.ui.viewmodel.VibeViewModel
import kotlinx.coroutines.launch

@Composable
fun AICompanionScreen(viewModel: VibeViewModel) {
    val companionName by viewModel.selectedAiCompanion.collectAsState()
    val chatHistory by viewModel.aiCompanionHistory.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    var inputText by remember { mutableStateOf("") }

    val quickActions = listOf("Roast Me", "Generate Meme", "Fix My Caption", "Relationship Advice", "Homework Excuse")

    // Auto scroll to bottom when history or loading state updates
    LaunchedEffect(chatHistory.size, isAiLoading) {
        if (chatHistory.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(chatHistory.size - 1)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // AI Companion Header Info
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardBg)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(colors = listOf(GlassBorder, Color.Transparent)),
                    shape = RoundedCornerShape(0.dp)
                )
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(colors = BlueToLime)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (companionName) {
                                "Pixel" -> "👾"
                                "Nova" -> "🌌"
                                "Mochi" -> "🌸"
                                else -> "🖤"
                            },
                            fontSize = 22.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "$companionName AI",
                            style = Typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = TextPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(NeonLime)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "listening in server_logs_404",
                                style = Typography.labelSmall,
                                color = NeonLime
                            )
                        }
                    }
                }

                // Reset button simulation
                IconButton(
                    onClick = { viewModel.selectAiCompanion(companionName) }
                ) {
                    Text("🔄", fontSize = 16.sp)
                }
            }
        }

        // Chat logs viewport
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(chatHistory) { msg ->
                    CompanionChatBubble(msg = msg, activeCompanion = companionName)
                }

                if (isAiLoading) {
                    item {
                        AiTypingIndicator(companionName = companionName)
                    }
                }
            }
        }

        // Quick Command Pills Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickActions.forEach { action ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .neonBorder(RoundedCornerShape(12.dp), borderWidth = 1.dp, colors = PurpleToBlue)
                        .background(CardBg)
                        .bounceClick(enabled = !isAiLoading) {
                            viewModel.sendAiMessage(action)
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = action,
                        style = Typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
            }
        }

        // Text input bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(CardBg)
                .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Roast me, ask for advice, or type...", color = TextMuted) },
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
                        if (inputText.isNotBlank() && !isAiLoading) {
                            viewModel.sendCustomAiMessage(inputText)
                            inputText = ""
                            focusManager.clearFocus()
                        }
                    }
                ),
                enabled = !isAiLoading
            )

            IconButton(
                onClick = {
                    if (inputText.isNotBlank() && !isAiLoading) {
                        viewModel.sendCustomAiMessage(inputText)
                        inputText = ""
                        focusManager.clearFocus()
                    }
                },
                enabled = !isAiLoading && inputText.isNotBlank()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = if (inputText.isNotBlank()) NeonBlue else TextMuted
                )
            }
        }
    }
}

@Composable
fun CompanionChatBubble(
    msg: SquadChatMsg,
    activeCompanion: String
) {
    val isAi = msg.isAiMascot
    val align = if (isAi) Alignment.Start else Alignment.End
    val containerColor = if (isAi) CardBgSecondary else NeonPurple.copy(alpha = 0.2f)
    val borderColors = if (isAi) BlueToLime else PurpleToPink
    val shape = if (isAi) {
        RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 20.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 4.dp, bottomEnd = 20.dp, bottomStart = 20.dp)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = align
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (isAi) Arrangement.Start else Arrangement.End,
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            if (isAi) {
                Text(
                    text = "$activeCompanion AI",
                    style = Typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = NeonBlue
                )
            } else {
                Text(
                    text = "You",
                    style = Typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = NeonPink
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .clip(shape)
                .neonBorder(shape, borderWidth = 1.dp, colors = borderColors)
                .background(containerColor)
                .padding(14.dp)
        ) {
            Text(
                text = msg.messageText,
                style = Typography.bodyMedium.copy(lineHeight = 20.sp),
                color = TextPrimary
            )
        }
    }
}

@Composable
fun AiTypingIndicator(companionName: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "$companionName AI is typing...",
            style = Typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(80.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CardBgSecondary)
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(NeonBlue)
                    )
                }
            }
        }
    }
}
