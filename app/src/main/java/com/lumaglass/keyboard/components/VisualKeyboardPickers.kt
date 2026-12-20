package com.lumaglass.keyboard.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.lumaglass.keyboard.theme.KeyboardBackgroundMode
import com.lumaglass.keyboard.theme.KeyboardSettings
import com.lumaglass.keyboard.theme.KeyboardTheme
import com.lumaglass.keyboard.theme.KeyboardTypePreset
import com.lumaglass.keyboard.theme.KeycapShapeStyle
import java.io.File

@Composable
fun KeyboardTypePictureGrid(
    selectedPreset: KeyboardTypePreset,
    accentColor: Color,
    onSelectPreset: (KeyboardTypePreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        KeyboardTypePreset.entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { preset ->
                    val isSelected = preset == selectedPreset
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) Color(0xFF212633) else Color(0xFF15171C),
                        border = BorderStroke(
                            width = if (isSelected) 1.6.dp else 0.8.dp,
                            color = if (isSelected) accentColor else Color(0xFF2E323D),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectPreset(preset) }
                            .testTag("kb_type_card_${preset.name.lowercase()}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(78.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF0D0E12))
                                    .border(0.6.dp, Color(0xFF282C36), RoundedCornerShape(10.dp))
                                    .padding(6.dp),
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawKeyboardTypeIllustration(
                                        preset = preset,
                                        accent = accentColor,
                                    )
                                }
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(accentColor),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected",
                                            tint = Color(0xFF0A0C10),
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                }
                            }

                            Column {
                                Text(
                                    text = preset.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = preset.subtitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp, lineHeight = 15.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawKeyboardTypeIllustration(
    preset: KeyboardTypePreset,
    accent: Color,
) {
    val deckPadX = when (preset) {
        KeyboardTypePreset.FLOATING_DECK -> size.width * 0.08f
        KeyboardTypePreset.ONE_HANDED_LEFT -> 0f
        KeyboardTypePreset.ONE_HANDED_RIGHT -> size.width * 0.24f
        else -> 0f
    }
    val deckWidth = when (preset) {
        KeyboardTypePreset.FLOATING_DECK -> size.width * 0.84f
        KeyboardTypePreset.ONE_HANDED_LEFT, KeyboardTypePreset.ONE_HANDED_RIGHT -> size.width * 0.76f
        else -> size.width
    }
    val deckTop = when (preset) {
        KeyboardTypePreset.COMPACT_MINI -> size.height * 0.24f
        KeyboardTypePreset.FLOATING_DECK -> size.height * 0.08f
        else -> size.height * 0.04f
    }
    val deckHeight = when (preset) {
        KeyboardTypePreset.COMPACT_MINI -> size.height * 0.72f
        KeyboardTypePreset.FLOATING_DECK -> size.height * 0.82f
        else -> size.height * 0.92f
    }

    drawRoundRect(
        color = Color(0xFF1D2028),
        topLeft = Offset(deckPadX, deckTop),
        size = Size(deckWidth, deckHeight),
        cornerRadius = CornerRadius(8f, 8f),
    )

    if (preset == KeyboardTypePreset.FLOATING_DECK) {
        drawRoundRect(
            color = accent.copy(alpha = 0.45f),
            topLeft = Offset(deckPadX, deckTop),
            size = Size(deckWidth, deckHeight),
            cornerRadius = CornerRadius(8f, 8f),
            style = Stroke(width = 1.6f),
        )
    }

    val rows = if (preset == KeyboardTypePreset.NUMBER_ROW_5_ROW) 5 else 4
    val innerPad = 5f
    val gapY = 3.5f
    val totalInnerH = (deckHeight - innerPad * 2f).coerceAtLeast(10f)
    val rowH = ((totalInnerH - gapY * (rows - 1)) / rows).coerceAtLeast(4f)
    val startX = deckPadX + innerPad
    val innerW = (deckWidth - innerPad * 2f).coerceAtLeast(10f)

    for (r in 0 until rows) {
        val y = deckTop + innerPad + r * (rowH + gapY)
        val isBottomRow = r == rows - 1
        val isNumRow = preset == KeyboardTypePreset.NUMBER_ROW_5_ROW && r == 0

        if (isBottomRow) {
            val sideW = innerW * 0.17f
            val spaceW = innerW * 0.46f
            val gap = (innerW - sideW * 2f - spaceW) / 2f
            drawRoundRect(
                color = Color(0xFF333844),
                topLeft = Offset(startX, y),
                size = Size(sideW, rowH),
                cornerRadius = CornerRadius(3.5f, 3.5f),
            )
            drawRoundRect(
                color = Color(0xFF474E5E),
                topLeft = Offset(startX + sideW + gap, y),
                size = Size(spaceW, rowH),
                cornerRadius = CornerRadius(3.5f, 3.5f),
            )
            drawRoundRect(
                color = accent.copy(alpha = 0.85f),
                topLeft = Offset(startX + sideW + gap * 2f + spaceW, y),
                size = Size(sideW, rowH),
                cornerRadius = CornerRadius(3.5f, 3.5f),
            )
        } else {
            val cols = 9
            val gapX = 2.8f
            val keyW = (innerW - gapX * (cols - 1)) / cols
            for (c in 0 until cols) {
                val kx = startX + c * (keyW + gapX)
                drawRoundRect(
                    color = if (isNumRow) accent.copy(alpha = 0.55f) else Color(0xFF444A59),
                    topLeft = Offset(kx, y),
                    size = Size(keyW, rowH),
                    cornerRadius = CornerRadius(3f, 3f),
                )
            }
        }
    }

    if (preset == KeyboardTypePreset.ONE_HANDED_LEFT) {
        val arrowX = deckWidth + (size.width - deckWidth) * 0.5f
        val midY = size.height * 0.5f
        drawCircle(
            color = accent.copy(alpha = 0.35f),
            radius = 8f,
            center = Offset(arrowX, midY),
        )
    } else if (preset == KeyboardTypePreset.ONE_HANDED_RIGHT) {
        val arrowX = deckPadX * 0.5f
        val midY = size.height * 0.5f
        drawCircle(
            color = accent.copy(alpha = 0.35f),
            radius = 8f,
            center = Offset(arrowX, midY),
        )
    }
}

@Composable
fun KeycapShapePictureGrid(
    selectedShape: KeycapShapeStyle,
    accentColor: Color,
    onSelectShape: (KeycapShapeStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        KeycapShapeStyle.entries.forEach { shapeStyle ->
            val selected = shapeStyle == selectedShape
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (selected) Color(0xFF212633) else Color(0xFF15171C),
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 0.8.dp,
                    color = if (selected) accentColor else Color(0xFF2E323D),
                ),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectShape(shapeStyle) }
                    .testTag("key_shape_${shapeStyle.name.lowercase()}"),
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    val keyShape = RoundedCornerShape(shapeStyle.cornerDp.coerceAtMost(14f).dp)
                    Box(
                        modifier = Modifier
                            .size(width = 44.dp, height = 38.dp)
                            .clip(keyShape)
                            .background(Color(0xFF3E4351))
                            .border(
                                width = 0.8.dp,
                                color = if (selected) accentColor.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.16f),
                                shape = keyShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "A",
                            color = Color.White,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                        )
                    }
                    Text(
                        text = shapeStyle.title,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun BackgroundPictureGallery(
    settings: KeyboardSettings,
    activeTheme: KeyboardTheme,
    onSelectMode: (KeyboardBackgroundMode) -> Unit,
    onAddPhotoClick: () -> Unit,
    onSelectSavedPhoto: (String) -> Unit,
    onDeleteSavedPhoto: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // User Photos Row / Grid
        Text(
            text = "Your Photos",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        val photoSlots = settings.savedCustomBackgrounds
        val allPhotoItems: List<String?> = listOf(null) + photoSlots
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            allPhotoItems.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowItems.forEach { path ->
                        if (path == null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF15171C),
                                border = BorderStroke(1.dp, activeTheme.accent.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(82.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onAddPhotoClick() }
                                    .testTag("btn_pick_bg_image"),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = "Add background photo",
                                        tint = activeTheme.accent,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Add Photo",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        } else {
                            val selected = settings.backgroundMode == KeyboardBackgroundMode.CUSTOM_IMAGE &&
                                settings.customBackgroundImagePath == path
                            val thumb = androidx.compose.runtime.produceState<androidx.compose.ui.graphics.ImageBitmap?>(
                                initialValue = null,
                                key1 = path,
                            ) {
                                value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    runCatching {
                                        val f = File(path)
                                        if (!f.exists()) return@runCatching null
                                        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                                        BitmapFactory.decodeFile(f.absolutePath, opts)
                                        var sample = 1
                                        while (opts.outWidth / sample > 360 || opts.outHeight / sample > 360) {
                                            sample *= 2
                                        }
                                        val dec = BitmapFactory.Options().apply { inSampleSize = sample }
                                        BitmapFactory.decodeFile(f.absolutePath, dec)?.asImageBitmap()
                                    }.getOrNull()
                                }
                            }.value
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(82.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF1A1D24))
                                    .border(
                                        width = if (selected) 2.dp else 0.8.dp,
                                        color = if (selected) activeTheme.accent else Color(0xFF2E323D),
                                        shape = RoundedCornerShape(14.dp),
                                    )
                                    .clickable { onSelectSavedPhoto(path) },
                            ) {
                                if (thumb != null) {
                                    Image(
                                        bitmap = thumb,
                                        contentDescription = "Saved custom background photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xAA111215))
                                        .clickable { onDeleteSavedPhoto(path) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Delete photo",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(5.dp)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(activeTheme.accent),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Active background",
                                            tint = Color(0xFF0A0C10),
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // Built-in Visual Artworks & Clean Matte
        Text(
            text = "Illustrated Backdrops",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        val builtInModes = listOf(
            KeyboardBackgroundMode.GRADIENT,
            KeyboardBackgroundMode.PASTEL_WASH,
            KeyboardBackgroundMode.BOTANICAL_DUSK,
            KeyboardBackgroundMode.AURORA_ART,
            KeyboardBackgroundMode.HERO_ART,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            builtInModes.chunked(2).forEach { rowModes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowModes.forEach { mode ->
                        val selected = settings.backgroundMode == mode
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF15171C),
                            border = BorderStroke(
                                width = if (selected) 1.8.dp else 0.8.dp,
                                color = if (selected) activeTheme.accent else Color(0xFF2E323D),
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectMode(mode) }
                                .testTag("bg_mode_${mode.name.lowercase()}"),
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(66.dp),
                                ) {
                                    when (mode) {
                                        KeyboardBackgroundMode.GRADIENT -> {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Brush.verticalGradient(listOf(activeTheme.bgStart, activeTheme.bgEnd))),
                                            )
                                        }
                                        KeyboardBackgroundMode.PASTEL_WASH -> {
                                            Image(
                                                painter = painterResource(id = R.drawable.img_bg_pastel_wash_1797331612584),
                                                contentDescription = mode.label,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                        KeyboardBackgroundMode.BOTANICAL_DUSK -> {
                                            Image(
                                                painter = painterResource(id = R.drawable.img_bg_botanical_dusk_1797331612959),
                                                contentDescription = mode.label,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                        KeyboardBackgroundMode.AURORA_ART -> {
                                            Image(
                                                painter = painterResource(id = R.drawable.img_aurora_backdrop_1797265532049),
                                                contentDescription = mode.label,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                        KeyboardBackgroundMode.HERO_ART -> {
                                            Image(
                                                painter = painterResource(id = R.drawable.img_glass_hero_1797265530799),
                                                contentDescription = mode.label,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                        KeyboardBackgroundMode.CUSTOM_IMAGE -> {}
                                    }

                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(activeTheme.accent),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Selected",
                                                tint = Color(0xFF0A0C10),
                                                modifier = Modifier.size(13.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                    if (rowModes.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
