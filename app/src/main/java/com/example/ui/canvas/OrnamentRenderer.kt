package com.example.ui.canvas

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.model.BuiltInOrnamentType
import com.example.model.CustomOrnament
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

object OrnamentRenderer {

    fun DrawScope.drawBuiltInOrnament(
        type: BuiltInOrnamentType,
        center: Offset,
        radius: Float
    ) {
        // Drop shadow
        drawCircle(
            color = Color.Black.copy(alpha = 0.28f),
            radius = radius * 0.92f,
            center = center + Offset(radius * 0.08f, radius * 0.14f)
        )

        when (type) {
            BuiltInOrnamentType.BAUBLE_RED -> drawGlossyBauble(
                center = center,
                radius = radius,
                baseColor = Color(0xFFD92B3A),
                highlightColor = Color(0xFFFF7A85),
                darkColor = Color(0xFF7D0F1B),
                accentStripe = Color(0xFFF6CA5B)
            )
            BuiltInOrnamentType.BAUBLE_GOLD -> drawGlossyBauble(
                center = center,
                radius = radius,
                baseColor = Color(0xFFE6AD2E),
                highlightColor = Color(0xFFFFF0A8),
                darkColor = Color(0xFF8C5D0C),
                accentStripe = Color(0xFFFFF8DC)
            )
            BuiltInOrnamentType.BAUBLE_EMERALD -> drawGlossyBauble(
                center = center,
                radius = radius,
                baseColor = Color(0xFF1F9D68),
                highlightColor = Color(0xFF7AF0B8),
                darkColor = Color(0xFF0A4A2E),
                accentStripe = Color(0xFFF4C152)
            )
            BuiltInOrnamentType.BAUBLE_ICE -> drawGlossyBauble(
                center = center,
                radius = radius,
                baseColor = Color(0xFF4EB8E5),
                highlightColor = Color(0xFFD7F6FF),
                darkColor = Color(0xFF175C80),
                accentStripe = Color(0xFFFFFFFF)
            )
            BuiltInOrnamentType.BAUBLE_ROSE -> drawGlossyBauble(
                center = center,
                radius = radius,
                baseColor = Color(0xFFDE6B8E),
                highlightColor = Color(0xFFFFC8DA),
                darkColor = Color(0xFF842947),
                accentStripe = Color(0xFFFFE5B4)
            )
            BuiltInOrnamentType.GINGERBREAD -> drawGingerbread(center, radius)
            BuiltInOrnamentType.CANDY_CANE -> drawCandyCane(center, radius)
            BuiltInOrnamentType.BELL -> drawBell(center, radius)
            BuiltInOrnamentType.SNOWFLAKE -> drawSnowflake(center, radius)
            BuiltInOrnamentType.PINECONE -> drawPinecone(center, radius)
            BuiltInOrnamentType.HEART -> drawHeartOrnament(center, radius)
            BuiltInOrnamentType.BOW -> drawBowOrnament(center, radius)
            BuiltInOrnamentType.ROYAL_CROWN -> drawRoyalCrown(center, radius)
            BuiltInOrnamentType.CRYSTAL_ICICLE -> drawCrystalIcicle(center, radius)
            BuiltInOrnamentType.GOLDEN_REINDEER -> drawGoldenReindeer(center, radius)
            BuiltInOrnamentType.FABERGE_EGG -> drawFabergeEgg(center, radius)
        }
    }

    fun DrawScope.drawCustomOrnament(
        ornament: CustomOrnament,
        bitmap: ImageBitmap?,
        center: Offset,
        radius: Float
    ) {
        // Hanging loop & cap
        drawCapAndHook(center, radius, Color(0xFFF4C152))

        val path = TreeGeometry.buildShapePath(ornament.shape, center, radius * 0.94f)
        // Shadow
        drawPath(
            path = TreeGeometry.buildShapePath(
                ornament.shape,
                center + Offset(radius * 0.08f, radius * 0.12f),
                radius * 0.94f
            ),
            color = Color.Black.copy(alpha = 0.28f)
        )

        val frameColor = Color(ornament.frameColorArgb)
        clipPath(path) {
            drawPath(path, color = frameColor.copy(alpha = 0.9f))
            if (bitmap != null) {
                val left = (center.x - radius).roundToInt()
                val top = (center.y - radius).roundToInt()
                val side = (radius * 2f).roundToInt().coerceAtLeast(1)
                drawImage(
                    image = bitmap,
                    dstOffset = IntOffset(left, top),
                    dstSize = IntSize(side, side)
                )
            }
            // Subtle glass sheen
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.35f), Color.Transparent),
                    center = center - Offset(radius * 0.35f, radius * 0.38f),
                    radius = radius * 0.9f
                ),
                radius = radius,
                center = center
            )
        }

        // Metallic frame border
        drawPath(
            path = path,
            color = frameColor,
            style = Stroke(width = radius * 0.13f, join = StrokeJoin.Round)
        )
        drawPath(
            path = path,
            color = Color.White.copy(alpha = 0.45f),
            style = Stroke(width = radius * 0.03f, join = StrokeJoin.Round)
        )
    }

    private fun DrawScope.drawCapAndHook(center: Offset, radius: Float, capColor: Color) {
        // Golden ring
        drawCircle(
            color = capColor,
            radius = radius * 0.14f,
            center = Offset(center.x, center.y - radius * 1.07f),
            style = Stroke(width = radius * 0.06f)
        )
        // Metallic cap
        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(capColor.copy(alpha = 0.7f), Color(0xFFFFF2B2), capColor)
            ),
            topLeft = Offset(center.x - radius * 0.22f, center.y - radius * 1.02f),
            size = Size(radius * 0.44f, radius * 0.22f),
            cornerRadius = CornerRadius(radius * 0.06f)
        )
    }

    private fun DrawScope.drawGlossyBauble(
        center: Offset,
        radius: Float,
        baseColor: Color,
        highlightColor: Color,
        darkColor: Color,
        accentStripe: Color
    ) {
        drawCapAndHook(center, radius, Color(0xFFF4C152))

        val r = radius * 0.9f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(highlightColor, baseColor, darkColor),
                center = center - Offset(r * 0.28f, r * 0.30f),
                radius = r * 1.4f
            ),
            radius = r,
            center = center
        )

        // Festive decorative belt
        val beltPath = Path().apply {
            moveTo(center.x - r * 0.94f, center.y - r * 0.08f)
            quadraticTo(center.x, center.y + r * 0.24f, center.x + r * 0.94f, center.y - r * 0.08f)
        }
        drawPath(
            path = beltPath,
            color = accentStripe.copy(alpha = 0.85f),
            style = Stroke(width = r * 0.13f, cap = StrokeCap.Round)
        )

        // Glossy specular shine
        drawOval(
            color = Color.White.copy(alpha = 0.55f),
            topLeft = Offset(center.x - r * 0.56f, center.y - r * 0.62f),
            size = Size(r * 0.34f, r * 0.22f)
        )
    }

    private fun DrawScope.drawGingerbread(center: Offset, radius: Float) {
        val cookieColor = Color(0xFFB56733)
        val darkCookie = Color(0xFF7D4019)
        val icing = Color(0xFFFFF8EE)
        val r = radius * 0.88f

        // Arms & legs
        drawLine(
            color = cookieColor,
            start = Offset(center.x - r * 0.68f, center.y - r * 0.05f),
            end = Offset(center.x + r * 0.68f, center.y - r * 0.05f),
            strokeWidth = r * 0.34f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = cookieColor,
            start = Offset(center.x - r * 0.18f, center.y + r * 0.15f),
            end = Offset(center.x - r * 0.36f, center.y + r * 0.78f),
            strokeWidth = r * 0.34f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = cookieColor,
            start = Offset(center.x + r * 0.18f, center.y + r * 0.15f),
            end = Offset(center.x + r * 0.36f, center.y + r * 0.78f),
            strokeWidth = r * 0.34f,
            cap = StrokeCap.Round
        )
        // Torso & Head
        drawOval(
            color = cookieColor,
            topLeft = Offset(center.x - r * 0.34f, center.y - r * 0.22f),
            size = Size(r * 0.68f, r * 0.68f)
        )
        drawCircle(
            color = cookieColor,
            radius = r * 0.36f,
            center = Offset(center.x, center.y - r * 0.48f)
        )
        // Head outline warmth
        drawCircle(
            color = darkCookie,
            radius = r * 0.36f,
            center = Offset(center.x, center.y - r * 0.48f),
            style = Stroke(width = r * 0.05f)
        )
        // Eyes & smile
        drawCircle(icing, radius = r * 0.06f, center = Offset(center.x - r * 0.13f, center.y - r * 0.54f))
        drawCircle(icing, radius = r * 0.06f, center = Offset(center.x + r * 0.13f, center.y - r * 0.54f))
        drawArc(
            color = icing,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(center.x - r * 0.15f, center.y - r * 0.50f),
            size = Size(r * 0.30f, r * 0.18f),
            style = Stroke(width = r * 0.06f, cap = StrokeCap.Round)
        )
        // Buttons
        drawCircle(Color(0xFFD92B3A), radius = r * 0.08f, center = Offset(center.x, center.y + r * 0.02f))
        drawCircle(Color(0xFF28A76E), radius = r * 0.08f, center = Offset(center.x, center.y + r * 0.24f))
    }

    private fun DrawScope.drawCandyCane(center: Offset, radius: Float) {
        val r = radius * 0.9f
        val canePath = Path().apply {
            moveTo(center.x + r * 0.15f, center.y + r * 0.85f)
            lineTo(center.x + r * 0.15f, center.y - r * 0.35f)
            cubicTo(
                center.x + r * 0.15f, center.y - r * 0.95f,
                center.x - r * 0.55f, center.y - r * 0.95f,
                center.x - r * 0.55f, center.y - r * 0.35f
            )
        }
        drawPath(
            path = canePath,
            color = Color(0xFFFFFBF4),
            style = Stroke(width = r * 0.36f, cap = StrokeCap.Round)
        )
        drawPath(
            path = canePath,
            color = Color(0xFFD92B3A),
            style = Stroke(
                width = r * 0.36f,
                cap = StrokeCap.Butt,
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                    floatArrayOf(r * 0.28f, r * 0.26f),
                    0f
                )
            )
        )
    }

    private fun DrawScope.drawBell(center: Offset, radius: Float) {
        val r = radius * 0.9f
        // Clapper
        drawCircle(
            color = Color(0xFFB37912),
            radius = r * 0.18f,
            center = Offset(center.x, center.y + r * 0.72f)
        )
        val bellPath = TreeGeometry.buildShapePath(com.example.model.CustomOrnamentShape.BELL, center, r)
        drawPath(
            path = bellPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFF0A8), Color(0xFFF0B429), Color(0xFF9F6B0B)),
                start = center - Offset(r, r),
                end = center + Offset(r, r)
            )
        )
        drawPath(
            path = bellPath,
            color = Color(0xFFFFF8D6).copy(alpha = 0.7f),
            style = Stroke(width = r * 0.05f)
        )
        // Small holly accent
        drawCircle(Color(0xFFD92B3A), radius = r * 0.14f, center = Offset(center.x, center.y - r * 0.75f))
    }

    private fun DrawScope.drawSnowflake(center: Offset, radius: Float) {
        val r = radius * 0.92f
        val crystalColor = Color(0xFFEAF8FF)
        for (i in 0 until 6) {
            val angle = (i * PI / 3.0).toFloat()
            val end = Offset(center.x + cos(angle) * r, center.y + sin(angle) * r)
            drawLine(
                color = crystalColor,
                start = center,
                end = end,
                strokeWidth = r * 0.11f,
                cap = StrokeCap.Round
            )
            // Side branches
            val mid = Offset(center.x + cos(angle) * r * 0.58f, center.y + sin(angle) * r * 0.58f)
            val branchLen = r * 0.30f
            val leftAngle = angle - 0.65f
            val rightAngle = angle + 0.65f
            drawLine(
                color = crystalColor,
                start = mid,
                end = Offset(mid.x + cos(leftAngle) * branchLen, mid.y + sin(leftAngle) * branchLen),
                strokeWidth = r * 0.08f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = crystalColor,
                start = mid,
                end = Offset(mid.x + cos(rightAngle) * branchLen, mid.y + sin(rightAngle) * branchLen),
                strokeWidth = r * 0.08f,
                cap = StrokeCap.Round
            )
        }
        drawCircle(Color(0xFF8BE0FF), radius = r * 0.16f, center = center)
    }

    private fun DrawScope.drawPinecone(center: Offset, radius: Float) {
        val r = radius * 0.88f
        drawCapAndHook(center, radius, Color(0xFFD6A84E))
        val layers = 4
        for (row in 0 until layers) {
            val y = center.y - r * 0.52f + row * (r * 0.34f)
            val w = r * (0.48f + (if (row == 1 || row == 2) 0.22f else 0.04f))
            drawOval(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF8C5328), Color(0xFF4F2B11))
                ),
                topLeft = Offset(center.x - w, y - r * 0.22f),
                size = Size(w * 2f, r * 0.44f)
            )
            drawOval(
                color = Color(0xFFC48B5A).copy(alpha = 0.55f),
                topLeft = Offset(center.x - w, y - r * 0.22f),
                size = Size(w * 2f, r * 0.44f),
                style = Stroke(width = r * 0.04f)
            )
        }
    }

    private fun DrawScope.drawHeartOrnament(center: Offset, radius: Float) {
        drawCapAndHook(center, radius, Color(0xFFF4C152))
        val heartPath = TreeGeometry.buildShapePath(com.example.model.CustomOrnamentShape.HEART, center, radius * 0.92f)
        drawPath(
            path = heartPath,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF8595), Color(0xFFD92B3A), Color(0xFF7D0F1B)),
                center = center - Offset(radius * 0.25f, radius * 0.25f),
                radius = radius * 1.4f
            )
        )
        drawPath(
            path = heartPath,
            color = Color(0xFFFFD89B),
            style = Stroke(width = radius * 0.07f)
        )
    }

    private fun DrawScope.drawBowOrnament(center: Offset, radius: Float) {
        val r = radius * 0.92f
        val bowRed = Color(0xFFD92B3A)
        val bowHighlight = Color(0xFFFF6E7B)
        val bowDark = Color(0xFF8F1220)

        // Tails
        val leftTail = Path().apply {
            moveTo(center.x, center.y)
            lineTo(center.x - r * 0.48f, center.y + r * 0.85f)
            lineTo(center.x - r * 0.14f, center.y + r * 0.65f)
            close()
        }
        val rightTail = Path().apply {
            moveTo(center.x, center.y)
            lineTo(center.x + r * 0.48f, center.y + r * 0.85f)
            lineTo(center.x + r * 0.14f, center.y + r * 0.65f)
            close()
        }
        drawPath(leftTail, bowDark)
        drawPath(rightTail, bowDark)

        // Loops
        val leftLoop = Path().apply {
            moveTo(center.x, center.y)
            cubicTo(
                center.x - r * 1.05f, center.y - r * 0.72f,
                center.x - r * 1.05f, center.y + r * 0.48f,
                center.x, center.y + r * 0.05f
            )
            close()
        }
        val rightLoop = Path().apply {
            moveTo(center.x, center.y)
            cubicTo(
                center.x + r * 1.05f, center.y - r * 0.72f,
                center.x + r * 1.05f, center.y + r * 0.48f,
                center.x, center.y + r * 0.05f
            )
            close()
        }
        drawPath(leftLoop, Brush.linearGradient(listOf(bowHighlight, bowRed)))
        drawPath(rightLoop, Brush.linearGradient(listOf(bowHighlight, bowRed)))

        // Center knot
        drawCircle(
            color = Color(0xFFF4C152),
            radius = r * 0.22f,
            center = center
        )
    }

    fun DrawScope.drawRoyalCrown(center: Offset, radius: Float) {
        val r = radius * 0.92f
        val crownPath = Path().apply {
            moveTo(center.x - r * 0.78f, center.y + r * 0.52f)
            lineTo(center.x - r * 0.92f, center.y - r * 0.42f)
            lineTo(center.x - r * 0.40f, center.y - r * 0.02f)
            lineTo(center.x, center.y - r * 0.68f)
            lineTo(center.x + r * 0.40f, center.y - r * 0.02f)
            lineTo(center.x + r * 0.92f, center.y - r * 0.42f)
            lineTo(center.x + r * 0.78f, center.y + r * 0.52f)
            close()
        }
        drawPath(
            path = crownPath,
            brush = Brush.verticalGradient(
                listOf(Color(0xFFFFF4B8), Color(0xFFF4C152), Color(0xFFA66D0D))
            )
        )
        drawPath(
            path = crownPath,
            color = Color(0xFFFFFAE0),
            style = Stroke(width = r * 0.06f, join = StrokeJoin.Round)
        )
        // Ruby & sapphire jewels
        drawCircle(Color(0xFFD63B49), radius = r * 0.12f, center = Offset(center.x, center.y + r * 0.14f))
        drawCircle(Color(0xFF4EB8E5), radius = r * 0.09f, center = Offset(center.x - r * 0.42f, center.y + r * 0.18f))
        drawCircle(Color(0xFF4EB8E5), radius = r * 0.09f, center = Offset(center.x + r * 0.42f, center.y + r * 0.18f))
        drawCircle(Color(0xFFFFF4B8), radius = r * 0.10f, center = Offset(center.x, center.y - r * 0.72f))
    }

    private fun DrawScope.drawCrystalIcicle(center: Offset, radius: Float) {
        val r = radius * 0.98f
        drawCapAndHook(center, radius * 0.7f, Color(0xFFDCEEF8))
        val iciclePath = Path().apply {
            moveTo(center.x, center.y - r * 0.72f)
            lineTo(center.x + r * 0.34f, center.y - r * 0.28f)
            lineTo(center.x, center.y + r * 1.05f)
            lineTo(center.x - r * 0.34f, center.y - r * 0.28f)
            close()
        }
        drawPath(
            path = iciclePath,
            brush = Brush.linearGradient(
                listOf(Color(0xFFFFFFFF), Color(0xFF9BE3FF), Color(0xFF3E8EB8))
            )
        )
        drawLine(
            color = Color.White.copy(alpha = 0.85f),
            start = Offset(center.x, center.y - r * 0.65f),
            end = Offset(center.x, center.y + r * 0.85f),
            strokeWidth = r * 0.07f,
            cap = StrokeCap.Round
        )
    }

    private fun DrawScope.drawGoldenReindeer(center: Offset, radius: Float) {
        val r = radius * 0.9f
        val goldBrush = Brush.linearGradient(
            listOf(Color(0xFFFFF2B2), Color(0xFFE8AD35), Color(0xFF99620D))
        )
        // Head & snout
        drawOval(
            brush = goldBrush,
            topLeft = Offset(center.x - r * 0.36f, center.y - r * 0.10f),
            size = Size(r * 0.72f, r * 0.78f)
        )
        // Antlers
        val leftAntler = Path().apply {
            moveTo(center.x - r * 0.20f, center.y - r * 0.06f)
            lineTo(center.x - r * 0.56f, center.y - r * 0.74f)
            moveTo(center.x - r * 0.38f, center.y - r * 0.42f)
            lineTo(center.x - r * 0.18f, center.y - r * 0.62f)
        }
        val rightAntler = Path().apply {
            moveTo(center.x + r * 0.20f, center.y - r * 0.06f)
            lineTo(center.x + r * 0.56f, center.y - r * 0.74f)
            moveTo(center.x + r * 0.38f, center.y - r * 0.42f)
            lineTo(center.x + r * 0.18f, center.y - r * 0.62f)
        }
        drawPath(leftAntler, Color(0xFFF4C152), style = Stroke(width = r * 0.12f, cap = StrokeCap.Round))
        drawPath(rightAntler, Color(0xFFF4C152), style = Stroke(width = r * 0.12f, cap = StrokeCap.Round))
        // Red nose
        drawCircle(Color(0xFFE53948), radius = r * 0.14f, center = Offset(center.x, center.y + r * 0.46f))
    }

    private fun DrawScope.drawFabergeEgg(center: Offset, radius: Float) {
        drawCapAndHook(center, radius, Color(0xFFF4C152))
        val r = radius * 0.9f
        val eggRect = Rect(center.x - r * 0.72f, center.y - r * 0.92f, center.x + r * 0.72f, center.y + r * 0.92f)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF8C7AE6), Color(0xFF472C8C), Color(0xFF21114A)),
                center = center - Offset(r * 0.25f, r * 0.28f),
                radius = r * 1.4f
            ),
            topLeft = eggRect.topLeft,
            size = eggRect.size
        )
        // Golden lattice & pearl band
        drawLine(
            color = Color(0xFFF4C152),
            start = Offset(center.x - r * 0.70f, center.y),
            end = Offset(center.x + r * 0.70f, center.y),
            strokeWidth = r * 0.14f,
            cap = StrokeCap.Round
        )
        for (dx in listOf(-0.38f, 0f, 0.38f)) {
            drawCircle(Color(0xFFFFF8E8), radius = r * 0.08f, center = Offset(center.x + r * dx, center.y))
        }
        drawOval(
            color = Color(0xFFF4C152),
            topLeft = eggRect.topLeft,
            size = eggRect.size,
            style = Stroke(width = r * 0.08f)
        )
    }
}
