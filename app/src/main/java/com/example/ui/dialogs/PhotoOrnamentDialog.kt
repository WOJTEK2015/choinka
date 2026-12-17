package com.example.ui.dialogs

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.CustomOrnamentShape
import com.example.ui.canvas.TreeGeometry
import kotlin.math.roundToInt

@Composable
fun PhotoOrnamentDialog(
    photoBitmap: Bitmap,
    adsRemoved: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (name: String, shape: CustomOrnamentShape, frameColorArgb: Long, bitmap: Bitmap) -> Unit
) {
    BackHandler { onDismiss() }

    val frameColors = remember {
        listOf(0xFFF4C152L, 0xFFE2E8F0L, 0xFFD63B49L, 0xFF39A276L)
    }
    var name by remember { mutableStateOf("Zdjęcie na choinkę") }
    var selectedShape by remember { mutableStateOf(CustomOrnamentShape.CIRCLE) }
    var selectedFrameArgb by remember { mutableStateOf(frameColors.first()) }
    val imageBitmap = remember(photoBitmap) { photoBitmap.asImageBitmap() }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Ozdoba ze zdjęcia",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Zamknij")
                    }
                }

                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF0A1712)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.minDimension * 0.46f
                        val path = TreeGeometry.buildShapePath(selectedShape, center, radius)
                        clipPath(path) {
                            val left = (center.x - radius).roundToInt()
                            val top = (center.y - radius).roundToInt()
                            val side = (radius * 2f).roundToInt().coerceAtLeast(1)
                            drawImage(
                                image = imageBitmap,
                                dstOffset = IntOffset(left, top),
                                dstSize = IntSize(side, side)
                            )
                        }
                        drawPath(
                            path = path,
                            color = Color(selectedFrameArgb),
                            style = Stroke(width = 8f)
                        )
                    }
                }

                Text("Kształt ramki", style = MaterialTheme.typography.labelMedium)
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

                Text("Kolor oprawy", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    frameColors.forEach { argb ->
                        ColorDot(
                            color = Color(argb),
                            selected = selectedFrameArgb == argb,
                            onClick = { selectedFrameArgb = argb }
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nazwa ozdoby") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!adsRemoved) {
                    com.example.ui.components.RotatingAdBanner(
                        initialOffset = 4,
                        testTag = "photo_dialog_ad_banner"
                    )
                }

                Button(
                    onClick = { onSave(name, selectedShape, selectedFrameArgb, photoBitmap) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Zapisz i użyj ozdoby", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
