package com.vibe.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vibe.app.ui.theme.*
import com.vibe.app.ui.viewmodel.VibeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    navController: NavController,
    viewModel: VibeViewModel
) {
    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 4 })
    val selectedVibe by viewModel.selectedVibe.collectAsState()
    val selectedAiCompanion by viewModel.selectedAiCompanion.collectAsState()

    // Sync VM page state
    LaunchedEffect(pagerState.currentPage) {
        viewModel.setOnboardingPage(pagerState.currentPage)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // Neon lighting blur shapes
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            NeonPurple.copy(alpha = 0.1f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "VIBE",
                    style = Typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        color = NeonPurple
                    )
                )

                // Page Indicator Dots
                Row {
                    repeat(4) { index ->
                        val color = if (pagerState.currentPage == index) NeonPurple else TextMuted
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                    }
                }
            }

            // Pager Content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> OnboardingWelcome()
                    1 -> OnboardingChooseVibe(
                        selectedVibe = selectedVibe,
                        onVibeSelected = { viewModel.selectVibe(it) }
                    )
                    2 -> OnboardingChooseCompanion(
                        selectedCompanion = selectedAiCompanion,
                        onCompanionSelected = { viewModel.selectAiCompanion(it) }
                    )
                    3 -> OnboardingFinish(
                        selectedVibe = selectedVibe,
                        selectedCompanion = selectedAiCompanion
                    )
                }
            }

            // Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (pagerState.currentPage > 0) {
                    TextButton(
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        }
                    ) {
                        Text(
                            text = "Back",
                            color = TextSecondary,
                            style = Typography.bodyLarge
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(48.dp))
                }

                if (pagerState.currentPage < 3) {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.bounceClick {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        },
                        onClick = {}
                    ) {
                        Text(
                            text = "Next",
                            color = TextPrimary,
                            style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                } else {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPink),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .bounceClick {
                                viewModel.completeOnboarding()
                                navController.navigate("home") {
                                    popUpTo("onboarding") { inclusive = true }
                                }
                            },
                        onClick = {}
                    ) {
                        Text(
                            text = "Enter Vibe",
                            color = TextPrimary,
                            style = Typography.bodyLarge.copy(fontWeight = FontWeight.Black)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingWelcome() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Welcome to\nthe Vibe Matrix",
            style = Typography.displayLarge.copy(
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            ),
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Not another social app.",
                style = Typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = NeonPink
                )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Vibe is a sandbox for Gen Z to generate culture, launch squads, and mock reality with AI companions.",
            style = Typography.bodyLarge.copy(
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            ),
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
fun OnboardingChooseVibe(
    selectedVibe: String,
    onVibeSelected: (String) -> Unit
) {
    val vibes = listOf(
        "Main Character" to "💅 You are the plot. Everyone else is just an NPC.",
        "Goblin Mode" to "💀 Reclining in bed with 17 browser tabs open.",
        "Delulu" to "✨ Manifesting. If it is in your head, it is a fact.",
        "Chaos" to "🔥 Unleashing mischief, memes, and wild hot takes.",
        "Minimalist" to "🧘‍♂️ Quiet vibes, zero-waste, single matcha cup aesthetics."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Choose your vibe",
            style = Typography.displayMedium.copy(fontWeight = FontWeight.Black),
            color = TextPrimary
        )
        Text(
            text = "Sets your startup parameters & default mood.",
            style = Typography.bodyMedium,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            vibes.forEach { (vibeName, description) ->
                val isSelected = selectedVibe == vibeName
                val borderColors = if (isSelected) PurpleToPink else listOf(Color.White.copy(alpha = 0.1f), Color.White.copy(alpha = 0.05f))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .neonBorder(
                            shape = RoundedCornerShape(16.dp),
                            borderWidth = if (isSelected) 2.dp else 1.dp,
                            colors = borderColors
                        )
                        .bounceClick { onVibeSelected(vibeName) }
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = vibeName,
                            style = Typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) NeonPink else TextPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = description,
                            style = Typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingChooseCompanion(
    selectedCompanion: String,
    onCompanionSelected: (String) -> Unit
) {
    val companions = listOf(
        Triple("Pixel", "Sarcastic & Witty", "👾 Sarcasm level 99. The tech therapist you did not ask for."),
        Triple("Nova", "Dreamy & Cosmic", "🌌 Future curator. Soft glass aesthetics, supports your worst ideas."),
        Triple("Mochi", "High-Energy Emoji", "🌸 Pure caffeine. Communicates in meme slang and bubble icons."),
        Triple("Ghost", "Coded Quiet", "🖤 Coder gremlin. Low wordcount, absolute solver, does not text back.")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Pick AI Companion",
            style = Typography.displayMedium.copy(fontWeight = FontWeight.Black),
            color = TextPrimary
        )
        Text(
            text = "Your permanent sidekick on the platform.",
            style = Typography.bodyMedium,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(companions) { (name, tag, desc) ->
                val isSelected = selectedCompanion == name
                val colors = if (isSelected) BlueToLime else listOf(Color.White.copy(alpha = 0.1f), Color.White.copy(alpha = 0.05f))

                Box(
                    modifier = Modifier
                        .height(180.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .neonBorder(
                            shape = RoundedCornerShape(20.dp),
                            borderWidth = if (isSelected) 2.dp else 1.dp,
                            colors = colors
                        )
                        .bounceClick { onCompanionSelected(name) }
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = name,
                                    style = Typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) NeonLime else TextPrimary
                                )
                                if (isSelected) {
                                    Text("✔️", style = Typography.labelLarge)
                                }
                            }
                            Text(
                                text = tag,
                                style = Typography.labelSmall,
                                color = NeonBlue
                            )
                        }
                        Text(
                            text = desc,
                            style = Typography.bodyMedium.copy(fontSize = 12.sp),
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingFinish(
    selectedVibe: String,
    selectedCompanion: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // High aesthetic badge
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .glassmorphic(CircleShape, 2.dp, customBgAlpha = 0.1f)
                .background(Brush.linearGradient(colors = PurpleToBlue)),
            contentAlignment = Alignment.Center
        ) {
            Text("⚡", fontSize = 54.sp)
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Vibe profile generated!",
            style = Typography.displayMedium.copy(fontWeight = FontWeight.Black),
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(CardBg)
                .padding(20.dp)
                .fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Vibe Preset:", style = Typography.bodyLarge, color = TextSecondary)
                    Text(selectedVibe, style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = NeonPink))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("AI Companion:", style = Typography.bodyLarge, color = TextSecondary)
                    Text(selectedCompanion, style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = NeonLime))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Starting Aura:", style = Typography.bodyLarge, color = TextSecondary)
                    Text("+4200 pts", style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = NeonBlue))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "You are ready to enter. Make culture, do not just consume it.",
            style = Typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}
