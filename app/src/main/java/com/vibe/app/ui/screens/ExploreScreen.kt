package com.vibe.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.vibe.app.data.MemeCard
import com.vibe.app.data.MockData
import com.vibe.app.data.TrendingItem
import com.vibe.app.ui.theme.*
import com.vibe.app.ui.viewmodel.VibeViewModel

@Composable
fun ExploreScreen(viewModel: VibeViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedChip by viewModel.selectedExploreChip.collectAsState()

    val chips = listOf("Trending", "Memes", "Anime", "Gaming", "Coding", "Fashion", "Music")

    // Filter trending items based on search or chip selection
    val filteredTrending = remember(searchQuery, selectedChip) {
        MockData.mockTrending.filter { item ->
            val matchesSearch = item.title.contains(searchQuery, ignoreCase = true) ||
                    item.category.contains(searchQuery, ignoreCase = true)
            val matchesChip = selectedChip == "Trending" || item.category.equals(selectedChip, ignoreCase = true)
            matchesSearch && matchesChip
        }
    }

    val filteredMemes = remember(searchQuery) {
        MockData.mockMemes.filter { meme ->
            meme.title.contains(searchQuery, ignoreCase = true) ||
                    meme.creator.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Search Header Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 12.dp))
            ) {
                Text(
                    text = "DISCOVER",
                    style = Typography.displayMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    ),
                    color = TextPrimary
                )
                Text(
                    text = "Explore the meme trenches",
                    style = Typography.labelLarge,
                    color = NeonBlue
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Custom neon search textfield
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search aesthetics, memes, creators...", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = TextSecondary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardBg,
                        unfocusedContainerColor = CardBg,
                        focusedBorderColor = NeonBlue,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Horizontal Category Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                chips.forEach { chipName ->
                    val isSelected = selectedChip == chipName
                    val chipColors = if (isSelected) BlueToLime else listOf(Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.05f))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .neonBorder(
                                shape = RoundedCornerShape(12.dp),
                                borderWidth = 1.dp,
                                colors = chipColors
                            )
                            .bounceClick { viewModel.setExploreChip(chipName) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = chipName,
                            style = Typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.Black else TextPrimary
                            )
                        )
                    }
                }
            }
        }

        // Section: Trending Topics
        if (filteredTrending.isNotEmpty()) {
            item {
                Text(
                    text = "Trending Now",
                    style = Typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                    color = TextPrimary,
                    modifier = Modifier.padding(PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 12.dp))
                )
            }

            items(filteredTrending) { item ->
                TrendingRowItem(item)
            }
        }

        // Section: Meme Containment Breach (Meme card grid horizontally)
        if (filteredMemes.isNotEmpty()) {
            item {
                Text(
                    text = "Memes Escaped Containment",
                    style = Typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                    color = NeonPink,
                    modifier = Modifier.padding(PaddingValues(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 12.dp))
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filteredMemes) { meme ->
                        MemeShowcaseCard(meme)
                    }
                }
            }
        }

        // Section: Trending AI Companions
        item {
            Text(
                text = "Trending AI Creators",
                style = Typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                color = NeonLime,
                modifier = Modifier.padding(PaddingValues(start = 20.dp, top = 28.dp, end = 20.dp, bottom = 12.dp))
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val creators = listOf(
                    Pair("Pixel AI", "👾 240k conversations • Sarcastic beast"),
                    Pair("Nova Cosmic", "🌌 190k conversations • Aesthetic oracle"),
                    Pair("Mochi Bloom", "🌸 320k conversations • Chaos hype-machine"),
                    Pair("Ghost Code", "🖤 95k conversations • Solver engine")
                )
                items(creators) { (name, info) ->
                    Box(
                        modifier = Modifier
                            .width(220.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .glassmorphic(RoundedCornerShape(20.dp))
                            .background(CardBg)
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(colors = PurpleToPink)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(name.take(1), style = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(name, style = Typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(info, style = Typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrendingRowItem(item: TrendingItem) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = rememberAsyncImagePainter(item.image),
                    contentDescription = null,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonBlue.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                item.category.uppercase(),
                                style = Typography.labelSmall.copy(color = NeonBlue, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(item.title, style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                }
            }
            Text(item.stat, style = Typography.labelSmall, color = TextMuted)
        }
    }
}

@Composable
fun MemeShowcaseCard(meme: MemeCard) {
    Box(
        modifier = Modifier
            .width(200.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(CardBgSecondary)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(12.dp)
    ) {
        Column {
            Image(
                painter = rememberAsyncImagePainter(meme.imageUrl),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = meme.title,
                style = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "@${meme.creator}",
                    style = Typography.labelSmall,
                    color = NeonPink
                )
                Text(
                    text = "🔥 ${meme.likes}",
                    style = Typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
        }
    }
}
