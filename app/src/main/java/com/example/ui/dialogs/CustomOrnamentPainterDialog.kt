package com.example.ui.dialogs

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.CustomOrnamentShape
import com.example.ui.canvas.TreeGeometry

private data class PaintStroke(
    val points: List<Offset>, // normalized 0..1 inside square canvas
    val color: Color,
    val widthNorm: Float
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomOrnamentPainterDialog(
    adsRemoved: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (name: String, shape: CustomOrnamentShape, frameColorArgb: Long, bitmap: Bitmap) -> Unit
) {
    BackHandler { onDismiss() }

    val baseColors = remember {
        listOf(
            Color(0xFFC92A38), // Cranberry
            Color(0xFF1D7A53), // Evergreen
            Color(0xFF2869A8), // Winter Blue
            Color(0xFFE0A72E), // Gold
            Color(0xFFC95B87), // Rose
            Color(0xFFF6EFE2), // Cream
            Color(0xFF222834)  // Midnight
        )
    }
    val brushColors = remember {
        listOf(
            Color(0xFFFFFBF2), // Snow white
            Color(0xFFF7C948), // Gold
            Color(0xFFE63946), // Red
            Color(0xFF4AD295), // Mint
            Color(0xFF66D2FF), // Ice
            Color(0xFF1C242B)  // Charcoal
        )
    }
    val frameColors = remember {
        listOf(
            0xFFF4C152L, // Gold
            0xFFE2E8F0L, // Silver
            0xFFD63B49L, // Red
            0xFFD98A4EL  // Copper
        )
    }

    var name by remember { mutableStateOf("Moja bombka") }
    var selectedShape by remember { mutableStateOf(CustomOrnamentShape.CIRCLE) }
    var selectedBaseColor by remember { mutableStateOf(baseColors.first()) }
    var selectedBrushColor by remember { mutableStateOf(brushColors.first()) }
    var selectedFrameArgb by remember { mutableStateOf(frameColors.first()) }
    var brushWidthNorm by remember { mutableFloatStateOf(0.032f) }
    var centerText by remember { mutableStateOf("") }

    val strokes = remember { mutableStateListOf<PaintStroke>() }
    val currentPoints = remember { mutableStateListOf<Offset>() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 520.dp)
                .padding(vertical = 16.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Kreator własnej ozdoby",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_painter_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Zamknij kreator"
                        )
                    }
                }

                // Shape Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CustomOrnamentShape.entries.forEach { shape ->
                        FilterChip(
                            selected = selectedShape == shape,
                            onClick = { selectedShape = shape },
                            label = {
                                Text(
                                    text = shape.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Interactive Drawing Canvas
                Box(
                    modifier = Modifier
                        .size(230.dp)
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF0A1712))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .pointerInput(selectedBrushColor, brushWidthNorm) {
                                detectDragGestures(
                                    onDragStart = { start ->
                                        val w = size.width.toFloat().coerceAtLeast(1f)
                                        val h = size.height.toFloat().coerceAtLeast(1f)
                                        currentPoints.clear()
                                        currentPoints.add(
                                            Offset((start.x / w).coerceIn(0f, 1f), (start.y / h).coerceIn(0f, 1f))
                                        )
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val w = size.width.toFloat().coerceAtLeast(1f)
                                        val h = size.height.toFloat().coerceAtLeast(1f)
                                        currentPoints.add(
                                            Offset(
                                                (change.position.x / w).coerceIn(0f, 1f),
                                                (change.position.y / h).coerceIn(0f, 1f)
                                            )
                                        )
                                    },
                                    onDragEnd = {
                                        if (currentPoints.isNotEmpty()) {
                                            strokes.add(
                                                PaintStroke(
                                                    points = currentPoints.toList(),
                                                    color = selectedBrushColor,
                                                    widthNorm = brushWidthNorm
                                                )
                                            )
                                        }
                                        currentPoints.clear()
                                    },
                                    onDragCancel = {
                                        currentPoints.clear()
                                    }
                                )
                            }
                    ) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.minDimension * 0.48f
                        val shapePath = TreeGeometry.buildShapePath(selectedShape, center, radius)

                        clipPath(shapePath) {
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        selectedBaseColor.copy(alpha = 0.92f),
                                        selectedBaseColor,
                                        Color.Black.copy(alpha = 0.35f)
                                    ),
                                    center = center - Offset(radius * 0.25f, radius * 0.28f),
                                    radius = radius * 1.45f
                                )
                            )
                            val allStrokes = if (currentPoints.isNotEmpty()) {
                                strokes + PaintStroke(currentPoints.toList(), selectedBrushColor, brushWidthNorm)
                            } else strokes

                            allStrokes.forEach { stroke ->
                                if (stroke.points.size == 1) {
                                    val p = stroke.points.first()
                                    drawCircle(
                                        color = stroke.color,
                                        radius = (stroke.widthNorm * size.minDimension) / 2f,
                                        center = Offset(p.x * size.width, p.y * size.height)
                                    )
                                } else if (stroke.points.size >= 2) {
                                    val path = Path().apply {
                                        moveTo(
                                            stroke.points.first().x * size.width,
                                            stroke.points.first().y * size.height
                                        )
                                        for (i in 1 until stroke.points.size) {
                                            lineTo(
                                                stroke.points[i].x * size.width,
                                                stroke.points[i].y * size.height
                                            )
                                        }
                                    }
                                    drawPath(
                                        path = path,
                                        color = stroke.color,
                                        style = Stroke(
                                            width = stroke.widthNorm * size.minDimension,
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round
                                        )
                                    )
                                }
                            }

                            if (centerText.isNotBlank()) {
                                val textPaint = Paint().apply {
                                    color = android.graphics.Color.WHITE
                                    textAlign = Paint.Align.CENTER
                                    textSize = size.minDimension * 0.16f
                                    typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                                    isAntiAlias = true
                                    setShadowLayer(6f, 0f, 2f, android.graphics.Color.BLACK)
                                }
                                drawContext.canvas.nativeCanvas.drawText(
                                    centerText.take(8),
                                    center.x,
                                    center.y + textPaint.textSize * 0.35f,
                                    textPaint
                                )
                            }
                        }

                        drawPath(
                            path = shapePath,
                            color = Color(selectedFrameArgb),
                            style = Stroke(width = 8f, join = StrokeJoin.Round)
                        )
                    }

                    // Undo & Clear floating buttons inside canvas corners
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                    ) {
                        IconButton(
                            onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                            enabled = strokes.isNotEmpty()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Undo,
                                contentDescription = "Cofnij pociągnięcie",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { strokes.clear() },
                            enabled = strokes.isNotEmpty()
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Wyczyść rysunek",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Base & Brush Color Pickers
                Text("Kolor tła ozdoby", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    baseColors.forEach { color ->
                        ColorDot(
                            color = color,
                            selected = selectedBaseColor == color,
                            onClick = { selectedBaseColor = color }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Kolor pędzla", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Cienki" to 0.018f, "Średni" to 0.032f, "Gruby" to 0.055f).forEach { (lbl, w) ->
                            FilterChip(
                                selected = brushWidthNorm == w,
                                onClick = { brushWidthNorm = w },
                                label = { Text(lbl, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    brushColors.forEach { color ->
                        ColorDot(
                            color = color,
                            selected = selectedBrushColor == color,
                            onClick = { selectedBrushColor = color }
                        )
                    }
                }

                Text("Ramka i napis (opcjonalnie)", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    frameColors.forEach { argb ->
                        ColorDot(
                            color = Color(argb),
                            selected = selectedFrameArgb == argb,
                            onClick = { selectedFrameArgb = argb }
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    OutlinedTextField(
                        value = centerText,
                        onValueChange = { if (it.length <= 8) centerText = it },
                        placeholder = { Text("Napis / ★") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nazwa ozdoby") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_ornament_name_input")
                )

                if (!adsRemoved) {
                    com.example.ui.components.RotatingAdBanner(
                        initialOffset = 1,
                        testTag = "painter_ad_banner"
                    )
                }

                Button(
                    onClick = {
                        val bmp = renderPaintedOrnamentBitmap(
                            baseColor = selectedBaseColor,
                            strokes = strokes.toList(),
                            centerText = centerText
                        )
                        onSave(name, selectedShape, selectedFrameArgb, bmp)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_custom_ornament_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Zapisz własną ozdobę", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ColorDot(
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 3.dp else 1.5.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.45f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
    )
}

private fun renderPaintedOrnamentBitmap(
    baseColor: Color,
    strokes: List<PaintStroke>,
    centerText: String
): Bitmap {
    val sizePx = 512
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(baseColor.toArgb())

    val paint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    strokes.forEach { stroke ->
        paint.color = stroke.color.toArgb()
        paint.strokeWidth = stroke.widthNorm * sizePx
        if (stroke.points.size == 1) {
            paint.style = Paint.Style.FILL
            val p = stroke.points.first()
            canvas.drawCircle(p.x * sizePx, p.y * sizePx, (stroke.widthNorm * sizePx) / 2f, paint)
            paint.style = Paint.Style.STROKE
        } else if (stroke.points.size >= 2) {
            val path = android.graphics.Path().apply {
                moveTo(stroke.points.first().x * sizePx, stroke.points.first().y * sizePx)
                for (i in 1 until stroke.points.size) {
                    lineTo(stroke.points[i].x * sizePx, stroke.points[i].y * sizePx)
                }
            }
            canvas.drawPath(path, paint)
        }
    }

    if (centerText.isNotBlank()) {
        val textPaint = Paint().apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = sizePx * 0.17f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
            setShadowLayer(8f, 0f, 3f, android.graphics.Color.BLACK)
        }
        canvas.drawText(
            centerText.take(8),
            sizePx / 2f,
            sizePx / 2f + textPaint.textSize * 0.35f,
            textPaint
        )
    }

    return bitmap
}
