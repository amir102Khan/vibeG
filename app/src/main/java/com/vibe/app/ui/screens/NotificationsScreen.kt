package com.vibe.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibe.app.data.NotificationItem
import com.vibe.app.ui.theme.*
import com.vibe.app.ui.viewmodel.VibeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    viewModel: VibeViewModel,
    onBack: () -> Unit
) {
    val notifications by viewModel.notifications.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("NOTIFICATIONS", style = Typography.titleLarge.copy(fontWeight = FontWeight.Black)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    if (notifications.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearAllNotifications() }) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Clear All", tint = NeonPink)
                        }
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (notifications.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🏜️", fontSize = 54.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Vibe radio is silent.",
                        style = Typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "No one is cooking your lore right now. Go post some hot takes to trigger the notification matrix.",
                        style = Typography.bodyMedium,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 0.dp))
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(notifications, key = { it.id }) { item ->
                        NotificationRow(
                            item = item,
                            onClick = { viewModel.markNotificationRead(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationRow(
    item: NotificationItem,
    onClick: () -> Unit
) {
    // Select border color based on emoji category
    val borderGradient = when (item.categoryEmoji) {
        "💀" -> listOf(Color(0xFF8B5CF6), Color(0xFF4C1D95))
        "🔥" -> OrangeToPink
        "👀" -> PurpleToBlue
        "😂" -> BlueToLime
        else -> listOf(NeonPink, Color(0xFF500724))
    }

    val backgroundAlpha = if (item.isUnread) 0.1f else 0.03f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .neonBorder(
                shape = RoundedCornerShape(16.dp),
                borderWidth = if (item.isUnread) 1.5.dp else 1.dp,
                colors = borderGradient
            )
            .background(Color.White.copy(alpha = backgroundAlpha))
            .bounceClick(enabled = true, onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Unread indicator dot
            if (item.isUnread) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(NeonPink)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }

            // Category Emoji Bubble
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Text(item.categoryEmoji, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Body text
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.text,
                    style = Typography.bodyMedium.copy(
                        fontWeight = if (item.isUnread) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.timeAgo,
                    style = Typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}
