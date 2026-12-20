package com.lumaglass.keyboard.keyboard.ui

import android.graphics.BitmapFactory
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MicNone
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.lumaglass.keyboard.animation.LumaGlassMotion
import com.lumaglass.keyboard.fonts.FontImportManager
import com.lumaglass.keyboard.keyboard.EditorActionKind
import com.lumaglass.keyboard.keyboard.KeyAction
import com.lumaglass.keyboard.keyboard.KeyboardLayouts
import com.lumaglass.keyboard.keyboard.KeyboardPage
import com.lumaglass.keyboard.keyboard.ShiftState
import com.lumaglass.keyboard.theme.KeyboardBackgroundMode
import com.lumaglass.keyboard.theme.KeyboardSettings
import com.lumaglass.keyboard.theme.KeyboardTheme
import com.lumaglass.keyboard.theme.OneHandedMode
import java.io.File

@Composable
fun GlassKeyboardSurface(
    settings: KeyboardSettings,
    page: KeyboardPage,
    shiftState: ShiftState,
    editorAction: EditorActionKind,
    suggestions: List<String>,
    isPasswordField: Boolean,
    clipboardPreview: String?,
    applyNavBarInsets: Boolean,
    modifier: Modifier = Modifier,
    onPressFeedback: () -> Unit,
    onKeyAction: (KeyAction) -> Unit,
    onAlternativeSelected: (String) -> Unit,
    onSuggestionClick: (String) -> Unit,
    onEmojiSelected: (String) -> Unit,
    onToggleFavoriteEmoji: (String) -> Unit,
    onSkinToneSelected: (String) -> Unit,
    onPasteClipboard: (String) -> Unit,
    onCloseSubPanel: () -> Unit,
    onToggleOneHandedSide: () -> Unit,
    onRestoreFullWidth: () -> Unit,
) {
    val context = LocalContext.current
    val theme: KeyboardTheme = settings.resolveActiveTheme()
    val fontFamily: FontFamily = remember(settings.activeFontId, settings.customFontPath) {
        FontImportManager.resolveFontFamily(settings.activeFontId, settings.customFontPath)
    }

    val systemReducedMotion = remember { LumaGlassMotion.isSystemReducedMotion(context) }
    val animIntensity = LumaGlassMotion.effectiveIntensity(
        intensity = settings.animationIntensity,
        respectReducedMotion = settings.respectReducedMotion,
        systemReducedMotion = systemReducedMotion,
    )

    val outerShape = if (settings.floatingMode) {
        RoundedCornerShape(22.dp)
    } else {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
    }

    val effectiveWidthFraction = when {
        settings.oneHandedMode != OneHandedMode.NONE -> (settings.keyboardWidthPercent / 100f).coerceAtMost(0.84f)
        else -> (settings.keyboardWidthPercent / 100f).coerceIn(0.7f, 1f)
    }

    val outerHorizontalPadding = if (settings.floatingMode) 10.dp else 0.dp
    val outerBottomPadding = if (settings.floatingMode) 8.dp else 0.dp

    val containerAlignment = when (settings.oneHandedMode) {
        OneHandedMode.LEFT -> Alignment.CenterStart
        OneHandedMode.RIGHT -> Alignment.CenterEnd
        OneHandedMode.NONE -> Alignment.Center
    }

    var activePopup by remember { mutableStateOf<KeyPopupPreview?>(null) }
    var surfaceCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val density = LocalDensity.current

    LaunchedEffect(page) {
        activePopup = null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (applyNavBarInsets) {
                    Modifier.windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                } else Modifier
            )
            .padding(horizontal = outerHorizontalPadding, vertical = outerBottomPadding),
        contentAlignment = containerAlignment,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(effectiveWidthFraction)
                .onGloballyPositioned { surfaceCoordinates = it }
                .clip(outerShape)
                .border(
                    width = 0.8.dp,
                    color = theme.border.copy(alpha = 0.55f),
                    shape = outerShape,
                )
                .animateContentSize(),
        ) {
            GlassBackdropLayer(
                theme = theme,
                settings = settings,
                modifier = Modifier.matchParentSize(),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = if (settings.compactMode) 4.dp else 6.dp),
            ) {
                if (settings.showSuggestionStrip) {
                    QuickTypeSuggestionBar(
                        theme = theme,
                        settings = settings,
                        fontFamily = fontFamily,
                        suggestions = suggestions,
                        isPasswordField = isPasswordField,
                        animIntensity = animIntensity,
                        currentPage = page,
                        onSuggestionClick = onSuggestionClick,
                        onToolbarAction = onKeyAction,
                    )
                }

                if (settings.oneHandedMode != OneHandedMode.NONE) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.specialBg)
                                .clickable { onToggleOneHandedSide() }
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (settings.oneHandedMode == OneHandedMode.LEFT) {
                                    Icons.AutoMirrored.Rounded.KeyboardArrowRight
                                } else {
                                    Icons.AutoMirrored.Rounded.KeyboardArrowLeft
                                },
                                contentDescription = "Switch one-handed side",
                                tint = theme.text,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "Flip Side",
                                color = theme.text,
                                fontFamily = fontFamily,
                                fontSize = 11.sp,
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.specialBg)
                                .clickable { onRestoreFullWidth() }
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInFull,
                                contentDescription = "Restore full keyboard",
                                tint = theme.text,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Full Width",
                                color = theme.text,
                                fontFamily = fontFamily,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = page,
                    transitionSpec = {
                        LumaGlassMotion.panelEnter(animIntensity) togetherWith LumaGlassMotion.panelExit(animIntensity)
                    },
                    label = "keyboard_page",
                ) { activePage ->
                    when (activePage) {
                        KeyboardPage.EMOJI -> {
                            GlassEmojiPanel(
                                theme = theme,
                                settings = settings,
                                fontFamily = fontFamily,
                                allowTextSearchInput = !applyNavBarInsets,
                                onEmojiSelected = onEmojiSelected,
                                onToggleFavorite = onToggleFavoriteEmoji,
                                onSkinToneSelected = onSkinToneSelected,
                                onBackspace = { onKeyAction(KeyAction.Backspace) },
                                onCloseToAlpha = onCloseSubPanel,
                            )
                        }

                        KeyboardPage.CLIPBOARD -> {
                            GlassClipboardPanel(
                                theme = theme,
                                fontFamily = fontFamily,
                                heightDp = settings.keyboardHeightDp,
                                isPasswordField = isPasswordField,
                                clipboardPreview = clipboardPreview,
                                onPaste = onPasteClipboard,
                                onClose = onCloseSubPanel,
                            )
                        }

                        KeyboardPage.ALPHA, KeyboardPage.SYMBOLS_1, KeyboardPage.SYMBOLS_2 -> {
                            val rows = remember(
                                activePage,
                                settings.showNumberRow,
                                settings.showEmojiButton,
                                settings.activeLanguage,
                            ) {
                                when (activePage) {
                                    KeyboardPage.ALPHA -> KeyboardLayouts.alphaRows(
                                        showNumberRow = settings.showNumberRow,
                                        showEmojiButton = settings.showEmojiButton,
                                        language = settings.activeLanguage,
                                    )

                                    KeyboardPage.SYMBOLS_1 -> KeyboardLayouts.symbolsPage1Rows()
                                    KeyboardPage.SYMBOLS_2 -> KeyboardLayouts.symbolsPage2Rows()
                                    KeyboardPage.EMOJI, KeyboardPage.CLIPBOARD -> emptyList()
                                }
                            }

                            val baseHeight = if (settings.compactMode) {
                                settings.keyboardHeightDp * 0.85f
                            } else {
                                settings.keyboardHeightDp
                            }
                            val halfGap = (settings.keySpacingDp / 2f).dp
                            val vGap = (settings.keySpacingDp + 3.5f).coerceIn(5f, 12f).dp

                            val asdfRowIndex = if (settings.showNumberRow) 2 else 1
                            val zxcvRowIndex = if (settings.showNumberRow) 3 else 2

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(baseHeight.dp)
                                    .padding(top = 4.dp, bottom = 2.dp),
                                verticalArrangement = Arrangement.spacedBy(vGap),
                            ) {
                                rows.forEachIndexed { rowIndex, rowKeys ->
                                    val isAsdfRow = activePage == KeyboardPage.ALPHA && rowIndex == asdfRowIndex
                                    val isZxcvRow = activePage == KeyboardPage.ALPHA && rowIndex == zxcvRowIndex

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .padding(horizontal = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (isAsdfRow) {
                                            Spacer(Modifier.weight(0.5f))
                                        }

                                        rowKeys.forEachIndexed { keyIdx, keySpec ->
                                            if (isZxcvRow && keyIdx == 1) {
                                                Spacer(Modifier.weight(0.12f))
                                            }

                                            GlassKeycap(
                                                key = keySpec,
                                                theme = theme,
                                                settings = settings,
                                                fontFamily = fontFamily,
                                                shiftState = shiftState,
                                                editorAction = editorAction,
                                                animationIntensity = animIntensity,
                                                modifier = Modifier
                                                    .weight(keySpec.weight)
                                                    .padding(horizontal = halfGap),
                                                onPressFeedback = onPressFeedback,
                                                onKeyAction = onKeyAction,
                                                onAlternativeSelected = onAlternativeSelected,
                                                onKeyPopupChanged = { preview ->
                                                    activePopup = preview
                                                },
                                            )

                                            if (isZxcvRow && keyIdx == rowKeys.lastIndex - 1) {
                                                Spacer(Modifier.weight(0.12f))
                                            }
                                        }

                                        if (isAsdfRow) {
                                            Spacer(Modifier.weight(0.5f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Smooth in-surface key press popup (zero WindowManager flicker or BadTokenException)
            val popup = activePopup
            val parentCoords = surfaceCoordinates
            if (popup != null && parentCoords != null && parentCoords.isAttached && popup.coordinates.isAttached) {
                val relPos = parentCoords.localPositionOf(popup.coordinates, androidx.compose.ui.geometry.Offset.Zero)
                val keyW = popup.coordinates.size.width
                val popupW = with(density) { 48.dp.roundToPx() }
                val liftPx = with(density) { 48.dp.roundToPx() }
                val maxX = (parentCoords.size.width - popupW).coerceAtLeast(0)
                val x = (relPos.x + (keyW - popupW) / 2f).toInt().coerceIn(2, maxX)
                val y = (relPos.y - liftPx).toInt().coerceAtLeast(2)

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (theme.isDark) Color(0xFA4B5163) else Color(0xFCFFFFFF),
                    border = BorderStroke(0.8.dp, theme.border),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .zIndex(30f)
                        .offset { IntOffset(x, y) }
                        .size(width = 48.dp, height = 54.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = popup.label,
                            color = theme.text,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = (settings.fontSizeSp + 9f).sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassBackdropLayer(
    theme: KeyboardTheme,
    settings: KeyboardSettings,
    modifier: Modifier = Modifier,
) {
    val customBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = settings.customBackgroundImagePath,
        key2 = settings.backgroundMode,
    ) {
        value = if (settings.backgroundMode == KeyboardBackgroundMode.CUSTOM_IMAGE && !settings.customBackgroundImagePath.isNullOrBlank()) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching {
                    val f = File(settings.customBackgroundImagePath)
                    if (!f.exists()) return@runCatching null
                    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(f.absolutePath, opts)
                    var sample = 1
                    while (opts.outWidth / sample > 1280 || opts.outHeight / sample > 1280) {
                        sample *= 2
                    }
                    val dec = BitmapFactory.Options().apply { inSampleSize = sample }
                    BitmapFactory.decodeFile(f.absolutePath, dec)?.asImageBitmap()
                }.getOrNull()
            }
        } else {
            null
        }
    }

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && settings.blurIntensity > 0.5f) {
        val radius = settings.blurIntensity.coerceIn(1f, 32f)
        Modifier
            .clipToBounds()
            .graphicsLayer {
                renderEffect = RenderEffect.createBlurEffect(
                    radius,
                    radius,
                    Shader.TileMode.MIRROR,
                ).asComposeRenderEffect()
            }
    } else {
        Modifier
    }

    val resolvedCustomBitmap = customBitmap
    val hasArtBackdrop = resolvedCustomBitmap != null ||
        settings.backgroundMode == KeyboardBackgroundMode.PASTEL_WASH ||
        settings.backgroundMode == KeyboardBackgroundMode.BOTANICAL_DUSK ||
        settings.backgroundMode == KeyboardBackgroundMode.AURORA_ART ||
        settings.backgroundMode == KeyboardBackgroundMode.HERO_ART

    Box(modifier = modifier.clipToBounds()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(theme.bgStart, theme.bgEnd),
                    )
                )
        )

        when {
            resolvedCustomBitmap != null -> {
                Image(
                    bitmap = resolvedCustomBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier),
                )
            }

            settings.backgroundMode == KeyboardBackgroundMode.PASTEL_WASH -> {
                Image(
                    painter = painterResource(id = R.drawable.img_bg_pastel_wash_1797331612584),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier),
                )
            }

            settings.backgroundMode == KeyboardBackgroundMode.BOTANICAL_DUSK -> {
                Image(
                    painter = painterResource(id = R.drawable.img_bg_botanical_dusk_1797331612959),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier),
                )
            }

            settings.backgroundMode == KeyboardBackgroundMode.AURORA_ART -> {
                Image(
                    painter = painterResource(id = R.drawable.img_aurora_backdrop_1797265532049),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier),
                )
            }

            settings.backgroundMode == KeyboardBackgroundMode.HERO_ART -> {
                Image(
                    painter = painterResource(id = R.drawable.img_glass_hero_1797265530799),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier),
                )
            }
        }

        // Adjustable dim/tint veil so keycap legibility stays crisp over any bright or dark custom photo
        if (hasArtBackdrop) {
            val veilColor = if (theme.isDark) Color.Black else Color.White
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(veilColor.copy(alpha = settings.backgroundDimOpacity.coerceIn(0f, 0.85f))),
            )
        }
    }
}

@Composable
private fun QuickTypeSuggestionBar(
    theme: KeyboardTheme,
    settings: KeyboardSettings,
    fontFamily: FontFamily,
    suggestions: List<String>,
    isPasswordField: Boolean,
    animIntensity: Float,
    currentPage: KeyboardPage,
    onSuggestionClick: (String) -> Unit,
    onToolbarAction: (KeyAction) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(settings.suggestionStripHeightDp.dp)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(theme.suggestionBg)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (settings.showEmojiButton) {
            ToolbarIconChip(
                icon = Icons.Rounded.EmojiEmotions,
                contentDesc = "Emoji",
                active = currentPage == KeyboardPage.EMOJI,
                theme = theme,
                testTag = "toolbar_emoji_btn",
                onClick = { onToolbarAction(KeyAction.ToggleEmoji) },
            )
        }

        if (settings.showClipboardButton) {
            ToolbarIconChip(
                icon = Icons.Rounded.ContentPaste,
                contentDesc = "Clipboard",
                active = currentPage == KeyboardPage.CLIPBOARD,
                theme = theme,
                testTag = "toolbar_clipboard_btn",
                onClick = { onToolbarAction(KeyAction.OpenClipboard) },
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (isPasswordField) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = theme.accent,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Private password mode",
                        color = theme.text.copy(alpha = 0.72f),
                        fontFamily = fontFamily,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                val visibleSuggestions = suggestions.take(3)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    visibleSuggestions.forEachIndexed { idx, word ->
                        if (idx > 0) {
                            Box(
                                modifier = Modifier
                                    .width(0.8.dp)
                                    .height(18.dp)
                                    .background(theme.text.copy(alpha = 0.16f)),
                            )
                        }
                        AnimatedVisibility(
                            visible = true,
                            enter = LumaGlassMotion.chipEnter(animIntensity),
                            exit = LumaGlassMotion.chipExit(animIntensity),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSuggestionClick(word) }
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                                    .testTag("suggestion_chip_$word"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = word,
                                    color = theme.text,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        ToolbarIconChip(
            icon = Icons.Rounded.Language,
            contentDesc = "Switch keyboard or language",
            active = false,
            theme = theme,
            testTag = "toolbar_lang_btn",
            onClick = { onToolbarAction(KeyAction.SwitchLanguage) },
        )

        if (settings.showMicrophoneShortcut) {
            ToolbarIconChip(
                icon = Icons.Rounded.MicNone,
                contentDesc = "Voice shortcut",
                active = false,
                theme = theme,
                testTag = "toolbar_mic_btn",
                onClick = { onToolbarAction(KeyAction.MicShortcut) },
            )
        }

        if (settings.showSettingsShortcut) {
            ToolbarIconChip(
                icon = Icons.Rounded.Tune,
                contentDesc = "Keyboard settings",
                active = false,
                theme = theme,
                testTag = "toolbar_settings_btn",
                onClick = { onToolbarAction(KeyAction.OpenSettings) },
            )
        }
    }
}

@Composable
private fun ToolbarIconChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    active: Boolean,
    theme: KeyboardTheme,
    testTag: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(if (active) theme.accent.copy(alpha = 0.28f) else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = if (active) theme.accent else theme.text.copy(alpha = 0.78f),
            modifier = Modifier.size(17.dp),
        )
    }
}

@Composable
private fun GlassClipboardPanel(
    theme: KeyboardTheme,
    fontFamily: FontFamily,
    heightDp: Float,
    isPasswordField: Boolean,
    clipboardPreview: String?,
    onPaste: (String) -> Unit,
    onClose: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentPaste,
                    contentDescription = null,
                    tint = theme.accent,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Quick Clipboard (On-Demand Only)",
                    color = theme.text,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
            }
            Text(
                text = "LumaGlass never logs clipboard history in the background. It only checks the current system clip when you open this panel.",
                color = theme.text.copy(alpha = 0.7f),
                fontFamily = fontFamily,
                fontSize = 12.sp,
            )

            if (isPasswordField) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(theme.specialBg)
                        .padding(12.dp),
                ) {
                    Text(
                        text = "Clipboard preview is paused in password fields for your security.",
                        color = theme.text,
                        fontFamily = fontFamily,
                        fontSize = 13.sp,
                    )
                }
            } else if (!clipboardPreview.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(theme.keyBg.copy(alpha = 0.75f))
                        .border(1.dp, theme.accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .clickable { onPaste(clipboardPreview) }
                        .padding(14.dp)
                        .testTag("clipboard_paste_card"),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Tap to paste current clip:",
                            color = theme.accent,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                        )
                        Text(
                            text = clipboardPreview,
                            color = theme.text,
                            fontFamily = fontFamily,
                            fontSize = 14.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(theme.keyBg.copy(alpha = 0.45f))
                        .padding(14.dp),
                ) {
                    Text(
                        text = "System clipboard is empty.",
                        color = theme.text.copy(alpha = 0.7f),
                        fontFamily = fontFamily,
                        fontSize = 13.sp,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(theme.specialBg)
                    .border(0.8.dp, theme.border, RoundedCornerShape(10.dp))
                    .clickable { onClose() }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "Back to Keyboard",
                    color = theme.text,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                )
            }
        }
    }
}
