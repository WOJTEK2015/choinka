package com.example.ui.canvas

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.model.CustomOrnament
import com.example.model.LightDrawMode
import com.example.model.LightPalette
import com.example.model.LightPattern
import com.example.model.LightStrand
import com.example.model.NormalizedPoint
import com.example.model.PlacedOrnament
import com.example.model.SceneBackdrop
import com.example.model.StudioTab
import com.example.model.TreeDesign
import com.example.model.TreeTopper
import com.example.ui.canvas.OrnamentRenderer.drawBuiltInOrnament
import com.example.ui.canvas.OrnamentRenderer.drawCustomOrnament
import com.example.util.OrnamentBitmapHelper
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class SnowflakeParticle(
    val xFrac: Float,
    val yOffset: Float,
    val radiusDp: Float,
    val speed: Float,
    val drift: Float
)

@Composable
fun TreeStage(
    tree: TreeDesign,
    placedOrnaments: List<PlacedOrnament>,
    lightStrands: List<LightStrand>,
    customOrnaments: List<CustomOrnament>,
    activeTab: StudioTab,
    lightDrawMode: LightDrawMode,
    activeLightPalette: LightPalette,
    customLightColorArgb: Long,
    activeBulbSize: Float,
    activeHasTinsel: Boolean,
    selectedPlacedOrnamentId: Long?,
    isShowcaseMode: Boolean,
    onTapTreePlaceOrnament: (Float, Float) -> Unit,
    onSelectPlacedOrnament: (Long?) -> Unit,
    onMovePlacedOrnament: (Long, Float, Float) -> Unit,
    onFinishDrawLightStrand: (List<NormalizedPoint>) -> Unit,
    onTapAddSingleBulb: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "tree_animations")
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lights_phase"
    )
    val snowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snow_phase"
    )

    val snowflakes = remember {
        List(36) { idx ->
            val seed = (idx * 73 + 19) % 100
            SnowflakeParticle(
                xFrac = ((idx * 37 + 11) % 97) / 97f,
                yOffset = seed / 100f,
                radiusDp = 1.6f + (idx % 4) * 0.9f,
                speed = 0.7f + (idx % 3) * 0.35f,
                drift = ((idx % 5) - 2) * 0.015f
            )
        }
    }

    // Cache decoded ImageBitmaps by file path
    val bitmapCache = remember(customOrnaments) {
        customOrnaments.associate { ornament ->
            ornament.id to OrnamentBitmapHelper.loadBitmapFromPath(ornament.imagePath)?.asImageBitmap()
        }
    }

    var stageSize by remember { mutableStateOf(IntSize(1, 1)) }
    val liveLightStroke = remember { mutableStateListOf<NormalizedPoint>() }
    var draggingOrnamentId by remember { mutableStateOf<Long?>(null) }
    var dragPreviewPoint by remember { mutableStateOf<NormalizedPoint?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { stageSize = it }
    ) {
        // Scene Backdrop
        SceneBackgroundLayer(backdrop = tree.backdrop, lightsOn = tree.lightsOn)

        // Interactive Tree & Decorations Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(
                    activeTab,
                    lightDrawMode,
                    isShowcaseMode,
                    placedOrnaments
                ) {
                    if (isShowcaseMode) return@pointerInput
                    detectTapGestures { offset ->
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        val norm = TreeGeometry.toNormalized(offset, Size(w, h))

                        // Check if tapped an existing ornament first
                        val hitRadiusPx = (w * 0.062f).coerceAtLeast(40f)
                        val hitOrnament = placedOrnaments.lastOrNull { item ->
                            val itemPx = Offset(item.normX * w, item.normY * h)
                            hypot(offset.x - itemPx.x, offset.y - itemPx.y) <= hitRadiusPx * item.scale
                        }

                        if (activeTab == StudioTab.Lights) {
                            if (lightDrawMode == LightDrawMode.TAP_BULBS &&
                                TreeGeometry.isInsideTree(norm.x, norm.y, margin = 0.04f)
                            ) {
                                onTapAddSingleBulb(norm.x, norm.y)
                            } else {
                                onSelectPlacedOrnament(null)
                            }
                        } else {
                            if (hitOrnament != null) {
                                onSelectPlacedOrnament(hitOrnament.id)
                            } else if (TreeGeometry.isInsideTree(norm.x, norm.y)) {
                                onTapTreePlaceOrnament(norm.x, norm.y)
                            } else {
                                onSelectPlacedOrnament(null)
                            }
                        }
                    }
                }
                .pointerInput(
                    activeTab,
                    lightDrawMode,
                    isShowcaseMode,
                    placedOrnaments
                ) {
                    if (isShowcaseMode) return@pointerInput
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            val w = size.width.toFloat().coerceAtLeast(1f)
                            val h = size.height.toFloat().coerceAtLeast(1f)
                            val norm = TreeGeometry.toNormalized(startOffset, Size(w, h))

                            if (activeTab == StudioTab.Lights && lightDrawMode == LightDrawMode.DRAG_STRAND) {
                                liveLightStroke.clear()
                                liveLightStroke.add(norm)
                            } else {
                                val hitRadiusPx = (w * 0.07f).coerceAtLeast(44f)
                                val hitOrnament = placedOrnaments.lastOrNull { item ->
                                    val itemPx = Offset(item.normX * w, item.normY * h)
                                    hypot(startOffset.x - itemPx.x, startOffset.y - itemPx.y) <=
                                        hitRadiusPx * item.scale
                                }
                                if (hitOrnament != null) {
                                    draggingOrnamentId = hitOrnament.id
                                    dragPreviewPoint = NormalizedPoint(hitOrnament.normX, hitOrnament.normY)
                                    onSelectPlacedOrnament(hitOrnament.id)
                                }
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val w = size.width.toFloat().coerceAtLeast(1f)
                            val h = size.height.toFloat().coerceAtLeast(1f)
                            if (activeTab == StudioTab.Lights && lightDrawMode == LightDrawMode.DRAG_STRAND) {
                                val norm = TreeGeometry.toNormalized(change.position, Size(w, h))
                                val last = liveLightStroke.lastOrNull()
                                if (last == null || hypot(norm.x - last.x, norm.y - last.y) >= 0.025f) {
                                    liveLightStroke.add(norm)
                                }
                            } else if (draggingOrnamentId != null) {
                                val cur = dragPreviewPoint ?: return@detectDragGestures
                                val nextX = (cur.x + dragAmount.x / w).coerceIn(0.08f, 0.92f)
                                val nextY = (cur.y + dragAmount.y / h).coerceIn(0.14f, 0.84f)
                                dragPreviewPoint = NormalizedPoint(nextX, nextY)
                            }
                        },
                        onDragEnd = {
                            if (activeTab == StudioTab.Lights && lightDrawMode == LightDrawMode.DRAG_STRAND) {
                                if (liveLightStroke.size >= 2) {
                                    onFinishDrawLightStrand(liveLightStroke.toList())
                                }
                                liveLightStroke.clear()
                            } else {
                                val id = draggingOrnamentId
                                val finalPt = dragPreviewPoint
                                if (id != null && finalPt != null) {
                                    val clamped = TreeGeometry.clampToTree(finalPt.x, finalPt.y)
                                    onMovePlacedOrnament(id, clamped.x, clamped.y)
                                }
                                draggingOrnamentId = null
                                dragPreviewPoint = null
                            }
                        },
                        onDragCancel = {
                            liveLightStroke.clear()
                            draggingOrnamentId = null
                            dragPreviewPoint = null
                        }
                    )
                }
        ) {
            drawTreeAndDecorations(
                tree = tree,
                placedOrnaments = placedOrnaments,
                lightStrands = lightStrands,
                customOrnaments = customOrnaments,
                bitmapCache = bitmapCache,
                selectedPlacedOrnamentId = selectedPlacedOrnamentId,
                draggingOrnamentId = draggingOrnamentId,
                dragPreviewPoint = dragPreviewPoint,
                liveLightStroke = liveLightStroke,
                activeLightPalette = activeLightPalette,
                customLightColorArgb = customLightColorArgb,
                activeBulbSize = activeBulbSize,
                activeHasTinsel = activeHasTinsel,
                animPhase = animPhase,
                snowPhase = snowPhase,
                snowflakes = snowflakes
            )
        }
    }
}

@Composable
private fun SceneBackgroundLayer(
    backdrop: SceneBackdrop,
    lightsOn: Boolean
) {
    val dimAlpha = if (lightsOn) 0.42f else 0.16f
    Box(modifier = Modifier.fillMaxSize()) {
        when (backdrop) {
            SceneBackdrop.WINTER_NIGHT -> {
                Image(
                    painter = painterResource(id = R.drawable.img_scene_night_1797519245827),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            SceneBackdrop.FIRESIDE -> {
                Image(
                    painter = painterResource(id = R.drawable.img_scene_fireside_1797519245995),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            SceneBackdrop.FROSTY_DAWN -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF0E1D2F),
                                    Color(0xFF1A3852),
                                    Color(0xFF284F6B),
                                    Color(0xFF1A2838)
                                )
                            )
                        )
                )
            }
        }
        // Subtle vignette so the illuminated tree pops vividly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = dimAlpha * 0.6f),
                            Color.Black.copy(alpha = dimAlpha * 0.35f),
                            Color.Black.copy(alpha = dimAlpha * 0.85f)
                        )
                    )
                )
        )
    }
}

private fun DrawScope.drawTreeAndDecorations(
    tree: TreeDesign,
    placedOrnaments: List<PlacedOrnament>,
    lightStrands: List<LightStrand>,
    customOrnaments: List<CustomOrnament>,
    bitmapCache: Map<Long, ImageBitmap?>,
    selectedPlacedOrnamentId: Long?,
    draggingOrnamentId: Long?,
    dragPreviewPoint: NormalizedPoint?,
    liveLightStroke: List<NormalizedPoint>,
    activeLightPalette: LightPalette,
    customLightColorArgb: Long,
    activeBulbSize: Float,
    activeHasTinsel: Boolean,
    animPhase: Float,
    snowPhase: Float,
    snowflakes: List<SnowflakeParticle>
) {
    val w = size.width
    val h = size.height

    // 1. Ambient floor glow & tree halo when lights are on
    if (tree.lightsOn && lightStrands.isNotEmpty()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFD875).copy(alpha = 0.16f),
                    Color.Transparent
                ),
                center = Offset(w * 0.5f, h * 0.52f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.5f, h * 0.52f)
        )
    }

    // 2. Floor shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(w * 0.22f, h * 0.88f),
        size = Size(w * 0.56f, h * 0.06f)
    )

    // 3. Trunk & wooden festive pot
    drawTrunkAndPot(w, h)

    // 4. Gifts under the tree
    if (tree.giftsEnabled) {
        drawFestiveGifts(w, h)
    }

    // 5. Five lush evergreen tiers with scalloped branch boughs
    drawEvergreenTiers(w, h, tree)

    // 6. Tree Topper
    drawTreeTopper(w, h, tree.topper, tree.lightsOn, animPhase)

    // 7. Saved light strands + live preview stroke
    lightStrands.forEachIndexed { strandIndex, strand ->
        drawLightStrand(
            strand = strand,
            lightsOn = tree.lightsOn,
            pattern = tree.lightPattern,
            animPhase = animPhase,
            strandSeed = strandIndex
        )
    }
    if (liveLightStroke.size >= 2) {
        drawLightStrand(
            strand = LightStrand(
                treeId = tree.id,
                points = liveLightStroke,
                palette = activeLightPalette,
                customColorArgb = customLightColorArgb,
                bulbSize = activeBulbSize,
                hasTinsel = activeHasTinsel
            ),
            lightsOn = true,
            pattern = LightPattern.STEADY,
            animPhase = animPhase,
            strandSeed = 99
        )
    }

    // 8. Placed ornaments
    val customLookup = customOrnaments.associateBy { it.id }
    val baseRadius = (w * 0.044f).coerceIn(14f, 34f)
    placedOrnaments.forEach { placed ->
        val pos = if (placed.id == draggingOrnamentId && dragPreviewPoint != null) {
            dragPreviewPoint
        } else {
            NormalizedPoint(placed.normX, placed.normY)
        }
        val center = Offset(pos.x * w, pos.y * h)
        val radius = baseRadius * placed.scale

        if (placed.id == selectedPlacedOrnamentId) {
            drawCircle(
                color = Color(0xFFFFE19C).copy(alpha = 0.25f),
                radius = radius * 1.48f,
                center = center
            )
            drawCircle(
                color = Color(0xFFF4C152),
                radius = radius * 1.48f,
                center = center,
                style = Stroke(width = 3.5f)
            )
        }

        rotate(degrees = placed.rotationDeg, pivot = center) {
            if (placed.builtInType != null) {
                drawBuiltInOrnament(placed.builtInType, center, radius)
            } else if (placed.customOrnamentId != null) {
                val custom = customLookup[placed.customOrnamentId]
                if (custom != null) {
                    drawCustomOrnament(
                        ornament = custom,
                        bitmap = bitmapCache[custom.id],
                        center = center,
                        radius = radius * 1.08f
                    )
                }
            }
        }
    }

    // 9. Gentle falling snowflakes
    if (tree.snowEnabled) {
        snowflakes.forEach { flake ->
            val yFrac = (flake.yOffset + snowPhase * flake.speed) % 1f
            val xDrift = sin((yFrac * 2f * PI).toFloat()) * flake.drift
            val x = ((flake.xFrac + xDrift + 1f) % 1f) * w
            val y = yFrac * h
            drawCircle(
                color = Color.White.copy(alpha = 0.65f),
                radius = flake.radiusDp * density,
                center = Offset(x, y)
            )
        }
    }
}

private fun DrawScope.drawTrunkAndPot(w: Float, h: Float) {
    // Trunk
    drawRect(
        brush = Brush.horizontalGradient(
            listOf(Color(0xFF3E2414), Color(0xFF6B4026), Color(0xFF331B0E))
        ),
        topLeft = Offset(w * 0.455f, h * 0.80f),
        size = Size(w * 0.09f, h * 0.07f)
    )
    // Cozy wooden planter pot
    val potPath = Path().apply {
        moveTo(w * 0.39f, h * 0.855f)
        lineTo(w * 0.61f, h * 0.855f)
        lineTo(w * 0.58f, h * 0.925f)
        lineTo(w * 0.42f, h * 0.925f)
        close()
    }
    drawPath(
        path = potPath,
        brush = Brush.horizontalGradient(
            listOf(Color(0xFF6E2027), Color(0xFFA8323D), Color(0xFF54151B))
        )
    )
    // Gold pot rim
    drawRoundRect(
        color = Color(0xFFD9A744),
        topLeft = Offset(w * 0.382f, h * 0.848f),
        size = Size(w * 0.236f, h * 0.015f),
        cornerRadius = CornerRadius(8f, 8f)
    )
}

private fun DrawScope.drawFestiveGifts(w: Float, h: Float) {
    // Left crimson gift
    drawRoundRect(
        color = Color(0xFFB72837),
        topLeft = Offset(w * 0.24f, h * 0.845f),
        size = Size(w * 0.12f, h * 0.078f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRect(
        color = Color(0xFFF4C152),
        topLeft = Offset(w * 0.292f, h * 0.845f),
        size = Size(w * 0.016f, h * 0.078f)
    )
    drawRect(
        color = Color(0xFFF4C152),
        topLeft = Offset(w * 0.24f, h * 0.875f),
        size = Size(w * 0.12f, h * 0.014f)
    )

    // Right emerald gift
    drawRoundRect(
        color = Color(0xFF1F6E4E),
        topLeft = Offset(w * 0.63f, h * 0.855f),
        size = Size(w * 0.13f, h * 0.068f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRect(
        color = Color(0xFFFFE5B4),
        topLeft = Offset(w * 0.687f, h * 0.855f),
        size = Size(w * 0.016f, h * 0.068f)
    )
    // Small golden box stacked on right
    drawRoundRect(
        color = Color(0xFFD99E30),
        topLeft = Offset(w * 0.66f, h * 0.812f),
        size = Size(w * 0.075f, h * 0.045f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRect(
        color = Color(0xFFD63B49),
        topLeft = Offset(w * 0.691f, h * 0.812f),
        size = Size(w * 0.013f, h * 0.045f)
    )
}

private fun DrawScope.drawEvergreenTiers(w: Float, h: Float, tree: TreeDesign) {
    val species = tree.species
    // Draw from bottom tier up so upper tiers overlap cleanly
    data class TierSpec(val topY: Float, val botY: Float, val topHalfW: Float, val botHalfW: Float, val scallops: Int)
    val tiers = listOf(
        TierSpec(0.56f, 0.835f, 0.14f, 0.43f, 7),
        TierSpec(0.43f, 0.695f, 0.11f, 0.36f, 6),
        TierSpec(0.31f, 0.545f, 0.08f, 0.28f, 5),
        TierSpec(0.21f, 0.410f, 0.04f, 0.20f, 4),
        TierSpec(0.125f, 0.285f, 0.00f, 0.13f, 3)
    )

    tiers.forEach { tier ->
        val path = Path().apply {
            val topY = h * tier.topY
            val botY = h * tier.botY
            val leftTopX = w * (0.5f - tier.topHalfW)
            val rightTopX = w * (0.5f + tier.topHalfW)
            val leftBotX = w * (0.5f - tier.botHalfW)
            val rightBotX = w * (0.5f + tier.botHalfW)

            moveTo(leftTopX, topY)
            if (tier.topHalfW > 0f) {
                lineTo(rightTopX, topY)
            }
            // Right slope with slight organic curve
            quadraticTo(
                w * (0.5f + (tier.topHalfW + tier.botHalfW) * 0.48f),
                (topY + botY) * 0.52f,
                rightBotX,
                botY
            )
            // Scalloped bottom edge from right to left
            val span = rightBotX - leftBotX
            val step = span / tier.scallops
            for (i in 0 until tier.scallops) {
                val x1 = rightBotX - i * step
                val x2 = x1 - step
                val midX = (x1 + x2) * 0.5f
                quadraticTo(midX, botY + h * 0.028f, x2, botY - h * 0.004f)
            }
            // Left slope back to top
            quadraticTo(
                w * (0.5f - (tier.topHalfW + tier.botHalfW) * 0.48f),
                (topY + botY) * 0.52f,
                leftTopX,
                topY
            )
            close()
        }

        // Shadow under tier
        drawPath(
            path = path,
            color = Color.Black.copy(alpha = 0.22f)
        )

        // Rich multi-stop foliage fill
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(
                    species.darkFoliage,
                    species.midFoliage,
                    species.highlightFoliage
                ),
                startY = h * tier.topY,
                endY = h * tier.botY
            )
        )

        // Subtle snow rim on branch tips when snowEnabled
        if (tree.snowEnabled) {
            val leftBotX = w * (0.5f - tier.botHalfW)
            val rightBotX = w * (0.5f + tier.botHalfW)
            val botY = h * tier.botY
            val snowPath = Path().apply {
                moveTo(leftBotX + w * 0.01f, botY - h * 0.002f)
                val span = (rightBotX - leftBotX) - w * 0.02f
                val step = span / tier.scallops
                for (i in 0 until tier.scallops) {
                    val x1 = (leftBotX + w * 0.01f) + i * step
                    val x2 = x1 + step
                    val midX = (x1 + x2) * 0.5f
                    quadraticTo(midX, botY + h * 0.024f, x2, botY - h * 0.002f)
                }
            }
            drawPath(
                path = snowPath,
                color = Color(0xFFF3F9FF).copy(alpha = 0.72f),
                style = Stroke(width = w * 0.012f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

private fun DrawScope.drawTreeTopper(
    w: Float,
    h: Float,
    topper: TreeTopper,
    lightsOn: Boolean,
    animPhase: Float
) {
    if (topper == TreeTopper.NONE) return
    val center = Offset(w * 0.5f, h * 0.095f)
    val radius = (w * 0.068f).coerceIn(22f, 48f)

    if (lightsOn) {
        val pulse = 0.85f + 0.15f * sin(animPhase * 2f * PI).toFloat()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFE28A).copy(alpha = 0.55f * pulse),
                    Color.Transparent
                ),
                center = center,
                radius = radius * 2.5f
            ),
            radius = radius * 2.5f,
            center = center
        )
    }

    when (topper) {
        TreeTopper.GOLD_STAR -> {
            val starPath = TreeGeometry.buildShapePath(
                com.example.model.CustomOrnamentShape.STAR,
                center,
                radius
            )
            drawPath(
                path = starPath,
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF7C2), Color(0xFFF4C152), Color(0xFFC27F12)),
                    center = center,
                    radius = radius
                )
            )
            drawPath(
                path = starPath,
                color = Color(0xFFFFF8DC),
                style = Stroke(width = 2.5f, join = StrokeJoin.Round)
            )
        }
        TreeTopper.CRYSTAL_SNOWFLAKE -> {
            drawBuiltInOrnament(com.example.model.BuiltInOrnamentType.SNOWFLAKE, center, radius * 0.95f)
        }
        TreeTopper.ANGEL -> {
            // Wings
            val leftWing = Path().apply {
                moveTo(center.x, center.y)
                cubicTo(
                    center.x - radius * 1.15f, center.y - radius * 0.65f,
                    center.x - radius * 1.1f, center.y + radius * 0.4f,
                    center.x - radius * 0.1f, center.y + radius * 0.25f
                )
                close()
            }
            val rightWing = Path().apply {
                moveTo(center.x, center.y)
                cubicTo(
                    center.x + radius * 1.15f, center.y - radius * 0.65f,
                    center.x + radius * 1.1f, center.y + radius * 0.4f,
                    center.x + radius * 0.1f, center.y + radius * 0.25f
                )
                close()
            }
            drawPath(leftWing, Color(0xFFFFF5E1))
            drawPath(rightWing, Color(0xFFFFF5E1))
            // Robe
            val robe = Path().apply {
                moveTo(center.x, center.y - radius * 0.25f)
                lineTo(center.x + radius * 0.46f, center.y + radius * 0.85f)
                lineTo(center.x - radius * 0.46f, center.y + radius * 0.85f)
                close()
            }
            drawPath(
                robe,
                Brush.verticalGradient(listOf(Color(0xFFFFF9EC), Color(0xFFE7C88B)))
            )
            // Head & Halo
            drawCircle(Color(0xFFFFDFC4), radius = radius * 0.24f, center = center - Offset(0f, radius * 0.42f))
            drawCircle(
                color = Color(0xFFF4C152),
                radius = radius * 0.28f,
                center = center - Offset(0f, radius * 0.72f),
                style = Stroke(width = radius * 0.08f)
            )
        }
        TreeTopper.RED_BOW -> {
            drawBuiltInOrnament(com.example.model.BuiltInOrnamentType.BOW, center, radius * 1.05f)
        }
        TreeTopper.ROYAL_CROWN -> {
            with(OrnamentRenderer) {
                drawRoyalCrown(center, radius * 1.08f)
            }
        }
        TreeTopper.NONE -> Unit
    }
}

private fun DrawScope.drawLightStrand(
    strand: LightStrand,
    lightsOn: Boolean,
    pattern: LightPattern,
    animPhase: Float,
    strandSeed: Int
) {
    if (strand.points.isEmpty()) return
    val w = size.width
    val h = size.height
    val pts = strand.points.map { Offset(it.x * w, it.y * h) }

    // Draw connecting wire or tinsel if 2+ points
    if (pts.size >= 2) {
        val wirePath = Path().apply {
            moveTo(pts.first().x, pts.first().y)
            for (i in 1 until pts.size) {
                val prev = pts[i - 1]
                val cur = pts[i]
                val mid = Offset((prev.x + cur.x) * 0.5f, (prev.y + cur.y) * 0.5f)
                quadraticTo(prev.x, prev.y, mid.x, mid.y)
            }
            lineTo(pts.last().x, pts.last().y)
        }

        if (strand.hasTinsel) {
            drawPath(
                path = wirePath,
                color = Color(0xFFF7D57E).copy(alpha = 0.72f),
                style = Stroke(
                    width = (w * 0.014f) * strand.bulbSize,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }

        drawPath(
            path = wirePath,
            color = Color(0xFF0A2418).copy(alpha = 0.85f),
            style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }

    val paletteColors = if (strand.palette == LightPalette.CUSTOM) {
        listOf(Color(strand.customColorArgb))
    } else {
        strand.palette.colors
    }

    // Resample points at even visual spacing for bulbs if dragged stroke is dense
    val bulbPositions = if (pts.size == 1) {
        pts
    } else {
        sampleAlongPolyline(pts, spacingPx = (w * 0.048f).coerceAtLeast(24f))
    }

    val baseBulbR = (w * 0.011f).coerceIn(4.5f, 10f) * strand.bulbSize
    val totalBulbs = bulbPositions.size.coerceAtLeast(1)

    bulbPositions.forEachIndexed { idx, pos ->
        val bulbColor = paletteColors[(idx + strandSeed) % paletteColors.size]
        val intensity = if (!lightsOn) {
            0f
        } else {
            computeLightIntensity(
                pattern = pattern,
                phase = animPhase,
                index = idx,
                total = totalBulbs,
                seed = strandSeed
            )
        }

        if (lightsOn && intensity > 0.05f) {
            // Outer glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        bulbColor.copy(alpha = 0.78f * intensity),
                        bulbColor.copy(alpha = 0.28f * intensity),
                        Color.Transparent
                    ),
                    center = pos,
                    radius = baseBulbR * 4.4f
                ),
                radius = baseBulbR * 4.4f,
                center = pos,
                blendMode = BlendMode.Screen
            )
            // Bulb body
            drawCircle(
                color = bulbColor.copy(alpha = (0.35f + 0.65f * intensity).coerceIn(0f, 1f)),
                radius = baseBulbR,
                center = pos
            )
            // Hot filament core
            drawCircle(
                color = Color.White.copy(alpha = (0.85f * intensity).coerceIn(0f, 1f)),
                radius = baseBulbR * 0.45f,
                center = pos
            )
        } else {
            // Unlit glass bulb
            drawCircle(
                color = bulbColor.copy(alpha = 0.32f),
                radius = baseBulbR * 0.85f,
                center = pos
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.25f),
                radius = baseBulbR * 0.28f,
                center = pos - Offset(baseBulbR * 0.2f, baseBulbR * 0.2f)
            )
        }
    }
}

private fun sampleAlongPolyline(points: List<Offset>, spacingPx: Float): List<Offset> {
    if (points.size <= 1) return points
    val result = mutableListOf(points.first())
    var accumulated = 0f
    for (i in 1 until points.size) {
        val a = points[i - 1]
        val b = points[i]
        val segLen = hypot(b.x - a.x, b.y - a.y)
        if (segLen < 0.001f) continue
        var dist = spacingPx - accumulated
        while (dist <= segLen) {
            val t = dist / segLen
            result.add(Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t))
            dist += spacingPx
        }
        accumulated = segLen - (dist - spacingPx)
    }
    return result
}

private fun computeLightIntensity(
    pattern: LightPattern,
    phase: Float,
    index: Int,
    total: Int,
    seed: Int
): Float {
    val twoPi = (2.0 * PI).toFloat()
    return when (pattern) {
        LightPattern.STEADY -> 1f
        LightPattern.BREATHE -> 0.35f + 0.65f * ((sin(phase * twoPi) + 1f) * 0.5f)
        LightPattern.TWINKLE -> {
            val offset = ((index * 1.37f + seed * 0.7f) % 6.28f)
            val wave = (sin(phase * twoPi * 2f + offset) + 1f) * 0.5f
            0.22f + 0.78f * (wave * wave)
        }
        LightPattern.WAVE -> {
            val pos = index.toFloat() / total
            val wave = (sin((phase - pos) * twoPi * 2f) + 1f) * 0.5f
            0.2f + 0.8f * wave
        }
        LightPattern.CHASE -> {
            val activeSlot = ((phase * total * 2f).toInt()) % total
            val dist = kotlin.math.abs(index - activeSlot).coerceAtMost(total - kotlin.math.abs(index - activeSlot))
            when (dist) {
                0 -> 1f
                1 -> 0.6f
                else -> 0.15f
            }
        }
        LightPattern.SPARKLE_CASCADE -> {
            val cascade = ((phase * 3f + (index * 0.23f + seed * 0.17f)) % 1f)
            if (cascade < 0.25f) 1f else 0.2f + 0.55f * (1f - cascade)
        }
    }
}
