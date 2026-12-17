package com.example.ui.canvas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import com.example.model.CustomOrnamentShape
import com.example.model.NormalizedPoint
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object TreeGeometry {

    const val TREE_TOP_Y = 0.13f
    const val TREE_BOTTOM_Y = 0.83f

    /**
     * Approximate horizontal half-width of the tree at normalized vertical coordinate [y].
     */
    fun halfWidthAtY(y: Float): Float {
        if (y < TREE_TOP_Y || y > TREE_BOTTOM_Y + 0.02f) return 0f
        val t = ((y - TREE_TOP_Y) / (TREE_BOTTOM_Y - TREE_TOP_Y)).coerceIn(0f, 1f)
        // Starts narrow at top (0.04) and flares out to 0.42 at bottom with slight tier fullness
        return 0.045f + t * 0.375f
    }

    fun isInsideTree(normX: Float, normY: Float, margin: Float = 0.025f): Boolean {
        if (normY < TREE_TOP_Y - 0.02f || normY > TREE_BOTTOM_Y + 0.02f) return false
        val maxHalfW = halfWidthAtY(normY) + margin
        return kotlin.math.abs(normX - 0.5f) <= maxHalfW
    }

    fun clampToTree(normX: Float, normY: Float): NormalizedPoint {
        val y = normY.coerceIn(TREE_TOP_Y + 0.02f, TREE_BOTTOM_Y - 0.02f)
        val maxHalfW = halfWidthAtY(y)
        val x = normX.coerceIn(0.5f - maxHalfW, 0.5f + maxHalfW)
        return NormalizedPoint(x, y)
    }

    fun toPixel(point: NormalizedPoint, size: Size): Offset {
        return Offset(point.x * size.width, point.y * size.height)
    }

    fun toNormalized(offset: Offset, size: Size): NormalizedPoint {
        val w = size.width.coerceAtLeast(1f)
        val h = size.height.coerceAtLeast(1f)
        return NormalizedPoint(
            x = (offset.x / w).coerceIn(0f, 1f),
            y = (offset.y / h).coerceIn(0f, 1f)
        )
    }

    fun buildShapePath(shape: CustomOrnamentShape, center: Offset, radius: Float): Path {
        val path = Path()
        when (shape) {
            CustomOrnamentShape.CIRCLE -> {
                path.addOval(
                    androidx.compose.ui.geometry.Rect(
                        center.x - radius,
                        center.y - radius,
                        center.x + radius,
                        center.y + radius
                    )
                )
            }
            CustomOrnamentShape.STAR -> {
                val points = 5
                val outerR = radius * 1.05f
                val innerR = radius * 0.48f
                for (i in 0 until points * 2) {
                    val r = if (i % 2 == 0) outerR else innerR
                    val angle = (i * PI / points - PI / 2.0).toFloat()
                    val px = center.x + cos(angle) * r
                    val py = center.y + sin(angle) * r
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
            }
            CustomOrnamentShape.HEART -> {
                val r = radius * 0.95f
                path.moveTo(center.x, center.y + r * 0.88f)
                path.cubicTo(
                    center.x - r * 1.25f, center.y + r * 0.25f,
                    center.x - r * 1.05f, center.y - r * 0.85f,
                    center.x, center.y - r * 0.30f
                )
                path.cubicTo(
                    center.x + r * 1.05f, center.y - r * 0.85f,
                    center.x + r * 1.25f, center.y + r * 0.25f,
                    center.x, center.y + r * 0.88f
                )
                path.close()
            }
            CustomOrnamentShape.BELL -> {
                val w = radius * 0.95f
                val h = radius * 0.98f
                path.moveTo(center.x, center.y - h)
                path.cubicTo(
                    center.x + w * 0.68f, center.y - h * 0.92f,
                    center.x + w * 0.72f, center.y + h * 0.28f,
                    center.x + w, center.y + h * 0.72f
                )
                path.quadraticTo(
                    center.x, center.y + h * 0.95f,
                    center.x - w, center.y + h * 0.72f
                )
                path.cubicTo(
                    center.x - w * 0.72f, center.y + h * 0.28f,
                    center.x - w * 0.68f, center.y - h * 0.92f,
                    center.x, center.y - h
                )
                path.close()
            }
            CustomOrnamentShape.DIAMOND -> {
                path.moveTo(center.x, center.y - radius * 1.05f)
                path.lineTo(center.x + radius * 0.86f, center.y)
                path.lineTo(center.x, center.y + radius * 1.05f)
                path.lineTo(center.x - radius * 0.86f, center.y)
                path.close()
            }
        }
        return path
    }
}
