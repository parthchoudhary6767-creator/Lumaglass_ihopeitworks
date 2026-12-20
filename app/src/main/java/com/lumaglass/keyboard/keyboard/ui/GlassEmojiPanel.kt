package com.lumaglass.keyboard.keyboard.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumaglass.keyboard.emoji.EmojiCatalog
import com.lumaglass.keyboard.emoji.EmojiCategory
import com.lumaglass.keyboard.emoji.SkinTone
import com.lumaglass.keyboard.theme.KeyboardSettings
import com.lumaglass.keyboard.theme.KeyboardTheme

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassEmojiPanel(
    theme: KeyboardTheme,
    settings: KeyboardSettings,
    fontFamily: FontFamily,
    allowTextSearchInput: Boolean = true,
    onEmojiSelected: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSkinToneSelected: (String) -> Unit,
    onBackspace: () -> Unit,
    onCloseToAlpha: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCategory by remember { mutableStateOf(EmojiCategory.SMILEYS) }
    var searchQuery by remember { mutableStateOf("") }
    var showSkinToneBar by remember { mutableStateOf(false) }

    val displayedEmojis = remember(
        selectedCategory,
        searchQuery,
        settings.recentEmojis,
        settings.favoriteEmojis,
        settings.emojiSkinTone,
    ) {
        if (searchQuery.isNotBlank()) {
            EmojiCatalog.search(searchQuery, settings.emojiSkinTone)
        } else {
            EmojiCatalog.forCategory(
                category = selectedCategory,
                recent = settings.recentEmojis,
                favorites = settings.favoriteEmojis,
                skinTone = settings.emojiSkinTone,
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(settings.emojiPanelHeightDp.dp)
            .padding(horizontal = 6.dp, vertical = 4.dp),
    ) {
        // Search / Quick-Filter & Skin-Tone Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (allowTextSearchInput) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(theme.keyBg.copy(alpha = 0.55f))
                        .border(0.8.dp, theme.border, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search emoji",
                        tint = theme.text.copy(alpha = 0.65f),
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search emojis (e.g. smile, fire, heart)",
                                color = theme.text.copy(alpha = 0.5f),
                                fontFamily = fontFamily,
                                fontSize = 12.sp,
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = theme.text,
                                fontFamily = fontFamily,
                                fontSize = 13.sp,
                            ),
                            cursorBrush = SolidColor(theme.accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("emoji_search_field"),
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = theme.text.copy(alpha = 0.7f),
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { searchQuery = "" },
                        )
                    }
                }
            } else {
                // In live IME window, use non-focusing 1-tap mood filters so target app InputConnection stays unbroken
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf(
                        "" to "All",
                        "heart" to "❤️ Love",
                        "fire" to "🔥 Hot",
                        "smile" to "😊 Happy",
                        "star" to "✨ Star",
                        "party" to "🎉 Party",
                    ).forEach { (query, label) ->
                        val active = searchQuery == query && query.isNotEmpty()
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (active) theme.accent.copy(alpha = 0.30f)
                                    else theme.keyBg.copy(alpha = 0.48f)
                                )
                                .border(
                                    width = if (active) 1.dp else 0.6.dp,
                                    color = if (active) theme.accent else theme.border.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(10.dp),
                                )
                                .clickable { searchQuery = if (active) "" else query }
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = label,
                                color = theme.text,
                                fontFamily = fontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            // Skin tone button
            val currentTonePreview = SkinTone.entries
                .firstOrNull { it.modifier == settings.emojiSkinTone }?.preview ?: "👋"
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (showSkinToneBar) theme.accent.copy(alpha = 0.3f)
                        else theme.specialBg.copy(alpha = 0.7f)
                    )
                    .border(0.8.dp, theme.border, CircleShape)
                    .clickable { showSkinToneBar = !showSkinToneBar }
                    .testTag("emoji_skin_tone_toggle"),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = currentTonePreview, fontSize = 16.sp)
            }
        }

        if (showSkinToneBar) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(theme.suggestionBg)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SkinTone.entries.forEach { tone ->
                    val selected = settings.emojiSkinTone == tone.modifier
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (selected) theme.accent.copy(alpha = 0.35f) else theme.keyBg.copy(alpha = 0.3f))
                            .clickable {
                                onSkinToneSelected(tone.modifier)
                                showSkinToneBar = false
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = tone.preview, fontSize = 18.sp)
                    }
                }
            }
        }

        // Category Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EmojiCategory.entries.forEach { category ->
                val isSelected = searchQuery.isEmpty() && selectedCategory == category
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) theme.accent.copy(alpha = 0.3f)
                            else theme.keyBg.copy(alpha = 0.35f)
                        )
                        .border(
                            width = if (isSelected) 1.dp else 0.5.dp,
                            color = if (isSelected) theme.accent else theme.border.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable {
                            searchQuery = ""
                            selectedCategory = category
                        }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("emoji_cat_${category.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(text = category.icon, fontSize = 14.sp)
                    if (isSelected) {
                        Text(
                            text = category.label,
                            color = theme.text,
                            fontFamily = fontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        // Emoji Grid
        Box(modifier = Modifier.weight(1f)) {
            AnimatedContent(
                targetState = Pair(selectedCategory, searchQuery),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "emoji_grid_transition",
            ) { _ ->
                if (displayedEmojis.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank()) "No matching emojis found"
                            else "Long-press any emoji to favorite ⭐",
                            color = theme.text.copy(alpha = 0.65f),
                            fontFamily = fontFamily,
                            fontSize = 13.sp,
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = (settings.emojiSizeSp + 16f).dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(displayedEmojis, key = { it }) { emoji ->
                            val isFav = emoji in settings.favoriteEmojis
                            Box(
                                modifier = Modifier
                                    .height((settings.emojiSizeSp + 16f).dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isFav && selectedCategory != EmojiCategory.FAVORITES) {
                                            theme.accent.copy(alpha = 0.12f)
                                        } else {
                                            theme.keyBg.copy(alpha = 0.16f)
                                        }
                                    )
                                    .combinedClickable(
                                        onClick = { onEmojiSelected(emoji) },
                                        onLongClick = { onToggleFavorite(emoji) },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(text = emoji, fontSize = settings.emojiSizeSp.sp)
                            }
                        }
                    }
                }
            }
        }

        // Bottom quick bar (ABC / Backspace)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(theme.specialBg)
                    .border(0.8.dp, theme.border, RoundedCornerShape(10.dp))
                    .clickable { onCloseToAlpha() }
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .testTag("emoji_back_to_abc"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "ABC",
                    color = theme.text,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                )
            }

            Text(
                text = "Tap to insert • Hold to favorite",
                color = theme.text.copy(alpha = 0.55f),
                fontFamily = fontFamily,
                fontSize = 11.sp,
            )

            IconButton(
                onClick = onBackspace,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("emoji_backspace"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "Backspace",
                    tint = theme.text,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}
