package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BuiltInOrnamentType
import com.example.model.CustomOrnament
import com.example.model.LightDrawMode
import com.example.model.LightPalette
import com.example.model.LightPattern
import com.example.model.OrnamentSelection
import com.example.model.SceneBackdrop
import com.example.model.StoreCatalog
import com.example.model.StudioTab
import com.example.model.TreeDesign
import com.example.model.TreeSpecies
import com.example.model.TreeTopper
import com.example.ui.ChoinkaUiState
import com.example.ui.canvas.OrnamentRenderer.drawBuiltInOrnament
import com.example.ui.canvas.OrnamentRenderer.drawCustomOrnament
import com.example.ui.dialogs.ColorDot
import com.example.util.OrnamentBitmapHelper

@Composable
fun StudioDock(
    state: ChoinkaUiState,
    onSelectTab: (StudioTab) -> Unit,
    onSelectOrnament: (OrnamentSelection) -> Unit,
    onOpenCustomPainter: () -> Unit,
    onPickPhotoOrnament: () -> Unit,
    onDeleteCustomOrnament: (CustomOrnament) -> Unit,
    onSetLightDrawMode: (LightDrawMode) -> Unit,
    onSelectLightPalette: (LightPalette) -> Unit,
    onSetCustomLightColor: (Long) -> Unit,
    onSetLightPattern: (LightPattern) -> Unit,
    onSetBulbSize: (Float) -> Unit,
    onSetHasTinsel: (Boolean) -> Unit,
    onAddAutoGarland: () -> Unit,
    onUndoLastLightStrand: () -> Unit,
    onClearAllLights: () -> Unit,
    onSetTreeSpecies: (TreeSpecies) -> Unit,
    onSetTreeTopper: (TreeTopper) -> Unit,
    onSetBackdrop: (SceneBackdrop) -> Unit,
    onToggleSnow: () -> Unit,
    onToggleGifts: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        tonalElevation = 8.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Contextual Panel Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 6.dp)
            ) {
                when (state.activeTab) {
                    StudioTab.Ornaments -> BuiltInOrnamentsPanel(
                        selected = state.selectedOrnament,
                        purchasedProductIds = state.purchasedProductIds,
                        onSelect = onSelectOrnament
                    )
                    StudioTab.Custom -> CustomOrnamentsPanel(
                        customOrnaments = state.customOrnaments,
                        selected = state.selectedOrnament,
                        onSelect = onSelectOrnament,
                        onOpenPainter = onOpenCustomPainter,
                        onPickPhoto = onPickPhotoOrnament,
                        onDeleteCustom = onDeleteCustomOrnament
                    )
                    StudioTab.Lights -> LightsStudioPanel(
                        drawMode = state.lightDrawMode,
                        selectedPalette = state.selectedLightPalette,
                        customLightColorArgb = state.customLightColorArgb,
                        selectedPattern = state.activeTree.lightPattern,
                        bulbSize = state.lightBulbSize,
                        hasTinsel = state.lightHasTinsel,
                        hasStrands = state.lightStrands.isNotEmpty(),
                        purchasedProductIds = state.purchasedProductIds,
                        onSetDrawMode = onSetLightDrawMode,
                        onSelectPalette = onSelectLightPalette,
                        onSetCustomColor = onSetCustomLightColor,
                        onSelectPattern = onSetLightPattern,
                        onSetBulbSize = onSetBulbSize,
                        onSetHasTinsel = onSetHasTinsel,
                        onAddAutoGarland = onAddAutoGarland,
                        onUndo = onUndoLastLightStrand,
                        onClearLights = onClearAllLights
                    )
                    StudioTab.TreeStyle -> TreeStylePanel(
                        tree = state.activeTree,
                        purchasedProductIds = state.purchasedProductIds,
                        onSetSpecies = onSetTreeSpecies,
                        onSetTopper = onSetTreeTopper,
                        onSetBackdrop = onSetBackdrop,
                        onToggleSnow = onToggleSnow,
                        onToggleGifts = onToggleGifts
                    )
                }
            }

            // Tasteful 30s rotating ad slot (hidden if ads removed)
            if (!state.adsRemoved) {
                RotatingAdBanner(
                    initialOffset = 0,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    testTag = "studio_ad_banner"
                )
            }

            // Bottom M3 Navigation Bar with proper navigation bar insets
            NavigationBar(
                containerColor = Color.Transparent,
                tonalElevation = 0.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                val items = listOf(
                    Triple(StudioTab.Ornaments, "Ozdoby", Icons.Default.Star),
                    Triple(StudioTab.Custom, "Własne", Icons.Default.Brush),
                    Triple(StudioTab.Lights, "Światełka", Icons.Default.Lightbulb),
                    Triple(StudioTab.TreeStyle, "Choinka", Icons.Default.Park)
                )
                items.forEach { (tab, label, icon) ->
                    NavigationBarItem(
                        selected = state.activeTab == tab,
                        onClick = { onSelectTab(tab) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("tab_${tab::class.simpleName?.lowercase()}")
                    )
                }
            }
        }
    }
}

@Composable
private fun BuiltInOrnamentsPanel(
    selected: OrnamentSelection?,
    purchasedProductIds: Set<String>,
    onSelect: (OrnamentSelection) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(BuiltInOrnamentType.entries) { type ->
            val isUnlocked = StoreCatalog.hasEntitlement(purchasedProductIds, type.requiredPackId)
            val isSelected = selected is OrnamentSelection.BuiltIn && selected.type == type
            Box(modifier = Modifier.width(80.dp)) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    border = if (isSelected) {
                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onSelect(OrnamentSelection.BuiltIn(type)) }
                        .testTag("ornament_${type.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Canvas(modifier = Modifier.size(40.dp)) {
                            drawBuiltInOrnament(
                                type = type,
                                center = Offset(size.width / 2f, size.height / 2f + 2f),
                                radius = size.minDimension * 0.40f
                            )
                        }
                        Text(
                            text = type.label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
                if (!isUnlocked) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Pakiet premium",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomOrnamentsPanel(
    customOrnaments: List<CustomOrnament>,
    selected: OrnamentSelection?,
    onSelect: (OrnamentSelection) -> Unit,
    onOpenPainter: () -> Unit,
    onPickPhoto: () -> Unit,
    onDeleteCustom: (CustomOrnament) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilledTonalButton(
                onClick = onOpenPainter,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("open_custom_painter_button"),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Icon(Icons.Default.Brush, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Narysuj ozdobę", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            FilledTonalButton(
                onClick = onPickPhoto,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("pick_photo_ornament_button"),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Ze zdjęcia", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        if (customOrnaments.isEmpty()) {
            Text(
                text = "Stwórz pierwszą własną bombkę lub dodaj zdjęcie bliskich!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(customOrnaments, key = { it.id }) { item ->
                    val isSelected = selected is OrnamentSelection.Custom && selected.ornament.id == item.id
                    val bmp = remember(item.imagePath) {
                        OrnamentBitmapHelper.loadBitmapFromPath(item.imagePath)?.asImageBitmap()
                    }
                    Box(modifier = Modifier.width(88.dp)) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = if (isSelected) {
                                BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { onSelect(OrnamentSelection.Custom(item)) }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Canvas(modifier = Modifier.size(40.dp)) {
                                    drawCustomOrnament(
                                        ornament = item,
                                        bitmap = bmp,
                                        center = Offset(size.width / 2f, size.height / 2f + 2f),
                                        radius = size.minDimension * 0.42f
                                    )
                                }
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = { onDeleteCustom(item) },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Usuń własną ozdobę",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LightsStudioPanel(
    drawMode: LightDrawMode,
    selectedPalette: LightPalette,
    customLightColorArgb: Long,
    selectedPattern: LightPattern,
    bulbSize: Float,
    hasTinsel: Boolean,
    hasStrands: Boolean,
    purchasedProductIds: Set<String>,
    onSetDrawMode: (LightDrawMode) -> Unit,
    onSelectPalette: (LightPalette) -> Unit,
    onSetCustomColor: (Long) -> Unit,
    onSelectPattern: (LightPattern) -> Unit,
    onSetBulbSize: (Float) -> Unit,
    onSetHasTinsel: (Boolean) -> Unit,
    onAddAutoGarland: () -> Unit,
    onUndo: () -> Unit,
    onClearLights: () -> Unit
) {
    val customSwatches = remember {
        listOf(0xFFFF70A6L, 0xFF70D6FFL, 0xFFFF9770L, 0xFFB8F2E6L, 0xFFE9FF70L, 0xFFC77DFFL)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LightDrawMode.entries.forEach { mode ->
                FilterChip(
                    selected = drawMode == mode,
                    onClick = { onSetDrawMode(mode) },
                    label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) }
                )
            }
            FilledTonalButton(
                onClick = onAddAutoGarland,
                modifier = Modifier.height(40.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Girlanda", style = MaterialTheme.typography.labelMedium)
            }
            if (hasStrands) {
                IconButton(onClick = onUndo) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Cofnij ostatni łańcuch")
                }
                IconButton(onClick = onClearLights) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "Usuń wszystkie lampki")
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(LightPalette.entries) { palette ->
                val isSelected = selectedPalette == palette
                val isUnlocked = StoreCatalog.hasEntitlement(purchasedProductIds, palette.requiredPackId)
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectPalette(palette) },
                    leadingIcon = {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            val previewColors = if (palette == LightPalette.CUSTOM) {
                                listOf(Color(customLightColorArgb))
                            } else palette.colors.take(3)
                            previewColors.forEach { c ->
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(c)
                                )
                            }
                        }
                    },
                    trailingIcon = if (!isUnlocked) {
                        {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Premium",
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    } else null,
                    label = { Text(palette.label, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }

        if (selectedPalette == LightPalette.CUSTOM) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Własny odcień:", style = MaterialTheme.typography.labelSmall)
                customSwatches.forEach { argb ->
                    ColorDot(
                        color = Color(argb),
                        selected = customLightColorArgb == argb,
                        onClick = { onSetCustomColor(argb) }
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LightPattern.entries.forEach { pattern ->
                val isUnlocked = StoreCatalog.hasEntitlement(purchasedProductIds, pattern.requiredPackId)
                FilterChip(
                    selected = selectedPattern == pattern,
                    onClick = { onSelectPattern(pattern) },
                    trailingIcon = if (!isUnlocked) {
                        {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Premium",
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    } else null,
                    label = { Text(pattern.label, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Rozmiar", style = MaterialTheme.typography.labelSmall)
            Slider(
                value = bulbSize,
                onValueChange = onSetBulbSize,
                valueRange = 0.7f..1.5f,
                modifier = Modifier.weight(1f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Łańcuch", style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.width(6.dp))
                Switch(checked = hasTinsel, onCheckedChange = onSetHasTinsel)
            }
        }
    }
}

@Composable
private fun TreeStylePanel(
    tree: TreeDesign,
    purchasedProductIds: Set<String>,
    onSetSpecies: (TreeSpecies) -> Unit,
    onSetTopper: (TreeTopper) -> Unit,
    onSetBackdrop: (SceneBackdrop) -> Unit,
    onToggleSnow: () -> Unit,
    onToggleGifts: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Drzewko:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            TreeSpecies.entries.forEach { sp ->
                val isUnlocked = StoreCatalog.hasEntitlement(purchasedProductIds, sp.requiredPackId)
                FilterChip(
                    selected = tree.species == sp,
                    onClick = { onSetSpecies(sp) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(sp.midFoliage)
                                .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                        )
                    },
                    trailingIcon = if (!isUnlocked) {
                        {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Premium",
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    } else null,
                    label = { Text(sp.label, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Czubek:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            TreeTopper.entries.forEach { topper ->
                val isUnlocked = StoreCatalog.hasEntitlement(purchasedProductIds, topper.requiredPackId)
                FilterChip(
                    selected = tree.topper == topper,
                    onClick = { onSetTopper(topper) },
                    trailingIcon = if (!isUnlocked) {
                        {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Premium",
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    } else null,
                    label = { Text(topper.label, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SceneBackdrop.entries.forEach { bg ->
                FilterChip(
                    selected = tree.backdrop == bg,
                    onClick = { onSetBackdrop(bg) },
                    label = { Text(bg.label, style = MaterialTheme.typography.labelSmall) }
                )
            }
            FilterChip(
                selected = tree.snowEnabled,
                onClick = onToggleSnow,
                label = { Text("Śnieg", style = MaterialTheme.typography.labelSmall) }
            )
            FilterChip(
                selected = tree.giftsEnabled,
                onClick = onToggleGifts,
                label = { Text("Prezenty", style = MaterialTheme.typography.labelSmall) }
            )
        }
    }
}
