package com.vibe.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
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
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CreateRadialMenu(
    onOptionSelected: (String) -> Unit,
    onClose: () -> Unit
) {
    val options = listOf(
        Triple("Lore Drop", "📝", PurpleToPink),
        Triple("Confession", "🔒", listOf(Color(0xFF28114D), Color(0xFF8B5CF6))),
        Triple("AI Story", "🤖", PurpleToBlue),
        Triple("Voice Drop", "🎤", BlueToLime),
        Triple("Poll", "📊", OrangeToPink),
        Triple("Meme", "🖼️", listOf(NeonLime, NeonBlue))
    )

    // Animate the radial menu in using stable state-based animations.
    var expanded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        expanded = true
    }

    val radius by animateDpAsState(
        targetValue = if (expanded) 120.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "Radius"
    )

    val alpha by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(300),
        label = "Alpha"
    )

    Box(
        modifier = Modifier
            .size(300.dp),
        contentAlignment = Alignment.Center
    ) {
        // Option Nodes positioned radially
        options.forEachIndexed { index, (label, emoji, gradient) ->
            // Distribute 6 options in a semicircle from 190 to 350 degrees (pointing upwards)
            val angleDegrees = 190f + (index * 32f)
            val angleRad = Math.toRadians(angleDegrees.toDouble())
            val offsetX = (radius.value * cos(angleRad)).dp
            val offsetY = (radius.value * sin(angleRad)).dp

            Box(
                modifier = Modifier
                    .offset(x = offsetX, y = offsetY)
                    .size(64.dp)
                    .clip(CircleShape)
                    .neonBorder(CircleShape, 1.5.dp, colors = gradient)
                    .background(CardBg)
                    .bounceClick(enabled = alpha > 0.5f) {
                        onOptionSelected(label)
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(emoji, fontSize = 22.sp)
                    Text(
                        label.split(" ").first(),
                        style = Typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
            }
        }

        // Central Close Node
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(colors = PurpleToPink))
                .bounceClick {
                    onClose()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = TextPrimary,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditorScreen(
    viewModel: VibeViewModel,
    onPublish: () -> Unit,
    onBack: () -> Unit
) {
    val createType by viewModel.createType.collectAsState()
    var editorText by remember { mutableStateOf("") }
    val title = createType ?: "Lore Drop"

    // Customize layout aesthetic depending on type
    val accentColors = when (title) {
        "Confession" -> listOf(Color(0xFF28114D), Color(0xFF8B5CF6))
        "AI Story" -> PurpleToBlue
        "Voice Drop" -> BlueToLime
        "Poll" -> OrangeToPink
        "Meme" -> listOf(NeonLime, NeonBlue)
        else -> PurpleToPink
    }
    val themeAccentColor = accentColors.first()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "NEW $title", style = Typography.titleLarge.copy(fontWeight = FontWeight.Black)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                // Header prompt helper
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.03f))
                        .padding(14.dp)
                ) {
                    Text(
                        text = when (title) {
                            "Confession" -> "🔒 Written anonymously. Stays within the confession trenches."
                            "AI Story" -> "🤖 Vibe AI will remix this into a full brainrot script."
                            "Voice Drop" -> "🎤 Record a short audio snippet. Auto waves generated."
                            "Poll" -> "📊 Get direct feedback. Keep it chaotic."
                            "Meme" -> "🖼️ Describe your meme template. Auto text alignment."
                            else -> "📝 Spill the tea. Write something that makes the server lag."
                        },
                        style = Typography.bodyMedium,
                        color = themeAccentColor
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Custom Input Area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .neonBorder(RoundedCornerShape(24.dp), colors = accentColors)
                        .background(CardBg)
                        .padding(16.dp)
                ) {
                    TextField(
                        value = editorText,
                        onValueChange = { editorText = it },
                        placeholder = {
                            Text(
                                text = when (title) {
                                    "Confession" -> "Enter your deepest dark secret here..."
                                    "AI Story" -> "Type 3 keywords to generate script (e.g. raccoon, homework, coffee)..."
                                    "Voice Drop" -> "What are we talking about today?"
                                    "Poll" -> "Enter your controversial question..."
                                    "Meme" -> "Describe the image context..."
                                    else -> "I accidentally called my university professor..."
                                },
                                color = TextMuted,
                                style = Typography.bodyLarge
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Addons (simulations)
                if (title == "Voice Drop") {
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.05f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔴", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Record Audio (simulate)", style = Typography.labelLarge, color = TextPrimary)
                        }
                    }
                } else if (title == "Poll") {
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = "",
                            onValueChange = {},
                            placeholder = { Text("Option 1", color = TextMuted) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = GlassBorder),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = "",
                            onValueChange = {},
                            placeholder = { Text("Option 2", color = TextMuted) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = GlassBorder),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // Publish Trigger Button
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = themeAccentColor),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .bounceClick {
                        viewModel.publishPost(
                            if (editorText.isBlank()) "Just dropped some new lore 💀" else editorText
                        )
                        onPublish()
                    },
                onClick = {}
            ) {
                Text(
                    text = "DROP LORE",
                    style = Typography.titleLarge.copy(fontWeight = FontWeight.Black, color = TextPrimary)
                )
            }
        }
    }
}
