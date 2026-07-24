package com.vibe.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vibe.app.ui.theme.*
import com.vibe.app.ui.viewmodel.VibeViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    navController: NavController,
    viewModel: VibeViewModel
) {
    val scale = remember { Animatable(0.2f) }

    LaunchedEffect(key1 = true) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
        delay(2500) // 2.5s display for smooth transition
        navController.navigate("onboarding") {
            popUpTo("splash") { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F0826),
                        DarkBg
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Neon ambient glowing background aura
        Box(
            modifier = Modifier
                .size(300.dp)
                .scale(scale.value)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            NeonPurple.copy(alpha = 0.15f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Pulse Animated Logo Shape
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .scale(scale.value)
                    .clip(CircleShape)
                    .glassmorphic(CircleShape, borderWidth = 2.dp, customBgAlpha = 0.2f)
                    .background(
                        Brush.linearGradient(colors = PurpleToPink)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "V",
                    style = Typography.displayLarge.copy(
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Pulsing App Name
            Text(
                text = "V I B E",
                style = Typography.displayLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 8.sp,
                    color = TextPrimary
                ),
                modifier = Modifier.scale(scale.value)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tagline
            Text(
                text = "Where internet culture starts.",
                style = Typography.bodyLarge.copy(
                    color = TextSecondary,
                    letterSpacing = 0.5.sp,
                    fontWeight = FontWeight.Medium
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 40.dp)
            )
        }
    }
}
