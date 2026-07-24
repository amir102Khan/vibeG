package com.vibe.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.vibe.app.data.Comment
import com.vibe.app.data.Post
import com.vibe.app.data.PostType
import com.vibe.app.ui.theme.*
import com.vibe.app.ui.viewmodel.VibeViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeFeedScreen(viewModel: VibeViewModel) {
    val posts by viewModel.posts.collectAsState()
    val isLoading by viewModel.isFeedLoading.collectAsState()

    var activeCommentPost by remember { mutableStateOf<Post?>(null) }
    var shareNotificationMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // High Vibe Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 12.dp)),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "VIBE FEED",
                        style = Typography.displayMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = "Live internet culture stream",
                        style = Typography.labelLarge,
                        color = NeonPink
                    )
                }

                // Header stats badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "🔥 4,200 Aura",
                        style = Typography.labelLarge.copy(color = NeonLime, fontWeight = FontWeight.Bold)
                    )
                }
            }

            if (isLoading) {
                SkeletonFeedLoader()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(posts, key = { it.id }) { post ->
                        PostCard(
                            post = post,
                            onReact = { emoji -> viewModel.toggleReaction(post.id, emoji) },
                            onCommentClick = { activeCommentPost = post },
                            onSaveClick = { viewModel.toggleSavePost(post.id) },
                            onShareClick = {
                                viewModel.adjustAura(15)
                                scope.launch {
                                    shareNotificationMessage = "Lore link copied. Aura +15"
                                    delay(2000)
                                    shareNotificationMessage = null
                                }
                            }
                        )
                    }
                }
            }
        }

        // Shared Copy Notification Overlay
        AnimatedVisibility(
            visible = shareNotificationMessage != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { 50 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { 50 }),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 100.dp)
        ) {
            shareNotificationMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(NeonPurple)
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(msg, style = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                }
            }
        }

        // Comments Bottom Drawer overlay
        AnimatedVisibility(
            visible = activeCommentPost != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.fillMaxSize()
        ) {
            activeCommentPost?.let { currentPost ->
                // Bind to active item in flow to react immediately to updates
                val livePost = posts.find { it.id == currentPost.id } ?: currentPost

                CommentOverlaySheet(
                    post = livePost,
                    onClose = { activeCommentPost = null },
                    onSendComment = { commentText ->
                        viewModel.addCommentToPost(livePost.id, commentText)
                    }
                )
            }
        }
    }
}

@Composable
fun PostCard(
    post: Post,
    onReact: (String) -> Unit,
    onCommentClick: () -> Unit,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit
) {
    val cardModifier = Modifier.fillMaxWidth()

    when (post.type) {
        PostType.LORE_DROP -> LoreDropCard(post, cardModifier, onReact, onCommentClick, onSaveClick, onShareClick)
        PostType.CONFESSION -> ConfessionCard(post, cardModifier, onReact, onCommentClick, onSaveClick, onShareClick)
        PostType.AI_ROAST -> AiRoastCard(post, cardModifier, onReact, onCommentClick, onSaveClick, onShareClick)
        PostType.DAILY_CHALLENGE -> DailyChallengeCard(post, cardModifier, onReact, onCommentClick, onSaveClick, onShareClick)
        PostType.SQUAD_UPDATE -> SquadUpdateCard(post, cardModifier, onReact, onCommentClick, onSaveClick, onShareClick)
    }
}

@Composable
fun LoreDropCard(
    post: Post,
    modifier: Modifier,
    onReact: (String) -> Unit,
    onCommentClick: () -> Unit,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .neonBorder(RoundedCornerShape(24.dp), colors = PurpleToPink)
            .background(CardBg)
            .padding(18.dp)
    ) {
        Column {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = rememberAsyncImagePainter(post.user.avatarUrl),
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.dp, NeonPurple, CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(post.user.name, style = Typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonPurple.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("LORE DROP", style = Typography.labelSmall.copy(color = NeonPink, fontWeight = FontWeight.Bold))
                        }
                    }
                    Text("@${post.user.username} • ${post.user.currentEra}", style = Typography.labelSmall, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Body content
            Text(
                text = post.contentText,
                style = Typography.bodyLarge.copy(lineHeight = 22.sp),
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            ActionBar(post, onReact, onCommentClick, onSaveClick, onShareClick)
        }
    }
}

@Composable
fun ConfessionCard(
    post: Post,
    modifier: Modifier,
    onReact: (String) -> Unit,
    onCommentClick: () -> Unit,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .glassmorphic(RoundedCornerShape(24.dp), borderWidth = 1.dp)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF28114D).copy(alpha = 0.4f),
                        Color(0xFF0F0826).copy(alpha = 0.6f)
                    )
                )
            )
            .padding(18.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🔒", style = Typography.bodyLarge)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Anonymous Gremlin", style = Typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic), color = TextPrimary)
                        Text("Confession Room • encrypted vibe", style = Typography.labelSmall, color = TextMuted)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = post.contentText,
                style = Typography.bodyLarge.copy(
                    fontStyle = FontStyle.Italic,
                    lineHeight = 22.sp,
                    color = Color(0xFFF3E8FF)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            ActionBar(post, onReact, onCommentClick, onSaveClick, onShareClick)
        }
    }
}

@Composable
fun AiRoastCard(
    post: Post,
    modifier: Modifier,
    onReact: (String) -> Unit,
    onCommentClick: () -> Unit,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .neonBorder(RoundedCornerShape(24.dp), colors = OrangeToPink)
            .background(CardBgSecondary)
            .padding(18.dp)
    ) {
        Column {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(colors = OrangeToPink)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🤖", style = Typography.titleLarge)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Vibe AI Bot", style = Typography.titleLarge.copy(fontWeight = FontWeight.Black), color = TextPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFF97316).copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("AI ROAST", style = Typography.labelSmall.copy(color = NeonOrange, fontWeight = FontWeight.Bold))
                        }
                    }
                    Text("@vibe_ai • Roasting server logs", style = Typography.labelSmall, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.3f))
                    .padding(12.dp)
            ) {
                Text(
                    text = post.contentText,
                    style = Typography.bodyLarge.copy(
                        color = Color(0xFFFFEDD5),
                        fontWeight = FontWeight.Bold,
                        lineHeight = 22.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            ActionBar(post, onReact, onCommentClick, onSaveClick, onShareClick)
        }
    }
}

@Composable
fun DailyChallengeCard(
    post: Post,
    modifier: Modifier,
    onReact: (String) -> Unit,
    onCommentClick: () -> Unit,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .neonBorder(RoundedCornerShape(24.dp), colors = BlueToLime)
            .background(CardBg)
            .padding(18.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(colors = BlueToLime)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("⚡", style = Typography.titleLarge, color = Color.Black)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Vibe System", style = Typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonLime.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("CHALLENGE", style = Typography.labelSmall.copy(color = NeonLime, fontWeight = FontWeight.Bold))
                        }
                    }
                    Text("Daily Arena • active quest", style = Typography.labelSmall, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = post.contentText,
                style = Typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, color = TextPrimary),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Action interactive response button
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = GlassBg),
                border = BorderStroke(1.dp, NeonLime),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .bounceClick(enabled = true, onClick = onCommentClick),
                onClick = {}
            ) {
                Text(
                    text = "Submit Cursed Emojis (+500 Aura)",
                    style = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = NeonLime)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            ActionBar(post, onReact, onCommentClick, onSaveClick, onShareClick)
        }
    }
}

@Composable
fun SquadUpdateCard(
    post: Post,
    modifier: Modifier,
    onReact: (String) -> Unit,
    onCommentClick: () -> Unit,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .neonBorder(RoundedCornerShape(24.dp), colors = PurpleToBlue)
            .background(CardBg)
            .padding(18.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = rememberAsyncImagePainter(post.user.avatarUrl),
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.dp, NeonBlue, CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(post.squadName ?: "Squad", style = Typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonBlue.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("SQUAD WAR", style = Typography.labelSmall.copy(color = NeonBlue, fontWeight = FontWeight.Bold))
                        }
                    }
                    Text("Triggered by @${post.user.username}", style = Typography.labelSmall, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = post.contentText,
                style = Typography.bodyLarge,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            ActionBar(post, onReact, onCommentClick, onSaveClick, onShareClick)
        }
    }
}

@Composable
fun ActionBar(
    post: Post,
    onReact: (String) -> Unit,
    onCommentClick: () -> Unit,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Column {
        // Floating emoji reaction list
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            post.emojiReactions.forEach { (emoji, count) ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (count > 0) NeonPurple.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.03f))
                        .border(1.dp, if (count > 0) NeonPurple.copy(alpha = 0.4f) else Color.Transparent, RoundedCornerShape(12.dp))
                        .bounceClick { onReact(emoji) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(emoji, fontSize = 14.sp)
                        if (count > 0) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                count.toString(),
                                style = Typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NeonPink
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
        Spacer(modifier = Modifier.height(8.dp))

        // Interactivity bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Comments button
            IconButton(
                onClick = onCommentClick,
                modifier = Modifier.size(36.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = "Comment",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    if (post.commentsCount > 0) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            post.commentsCount.toString(),
                            style = Typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Share Button
            IconButton(
                onClick = onShareClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Save button
            IconButton(
                onClick = onSaveClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (post.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Save",
                    tint = if (post.isSaved) NeonPink else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun CommentOverlaySheet(
    post: Post,
    onClose: () -> Unit,
    onSendComment: (String) -> Unit
) {
    val focusManager = LocalFocusManager.current
    var inputText by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .bounceClick(enabled = true, onClick = onClose)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(CardBg)
                .border(1.dp, GlassBorder, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .bounceClick(enabled = true, onClick = {}) // Avoid dismissing when clicking sheet body
                .padding(24.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header of Comments sheet
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lore Comments (${post.commentsCount})",
                        style = Typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Scrollable Comments list
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (post.comments.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No comments yet. Be the first to drop some lore. 🎤",
                                    style = Typography.bodyMedium,
                                    color = TextMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(post.comments) { comment ->
                            CommentRow(comment)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Input bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.3f))
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Add to this lore...", color = TextMuted, style = Typography.bodyMedium) },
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
                                if (inputText.isNotBlank()) {
                                    onSendComment(inputText)
                                    inputText = ""
                                    focusManager.clearFocus()
                                }
                            }
                        )
                    )

                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                onSendComment(inputText)
                                inputText = ""
                                focusManager.clearFocus()
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = NeonPurple
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CommentRow(comment: Comment) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(colors = PurpleToBlue)),
            contentAlignment = Alignment.Center
        ) {
            Text(comment.username.take(1).uppercase(), style = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(comment.username, style = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                Spacer(modifier = Modifier.width(6.dp))
                Text(comment.timeAgo, style = Typography.labelSmall, color = TextMuted)
            }
            Text(comment.text, style = Typography.bodyMedium, color = TextSecondary)
        }
    }
}

@Composable
fun SkeletonFeedLoader() {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.padding(16.dp)
    ) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.03f))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.05f))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Box(
                                modifier = Modifier
                                    .width(80.dp)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White.copy(alpha = 0.05f))
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .width(120.dp)
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White.copy(alpha = 0.03f))
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.04f))
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(3) {
                            Box(
                                modifier = Modifier
                                    .width(50.dp)
                                    .height(24.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.04f))
                            )
                        }
                    }
                }
            }
        }
    }
}
