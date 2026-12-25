package io.github.halilozel1903.shadereffects.sample

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.halilozel1903.shadereffects.lens
import kotlin.math.exp

/** A map with small print, and a glass to read it. */
@Composable
fun LensScreen() {
    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFFBFE0E6))) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        var glass by remember { mutableStateOf(Offset(width * 0.45f, height * 0.43f)) }
        val measurer = rememberTextMeasurer()
        val lines = remember(width, height) { contours(width, height) }
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { _, amount ->
                        glass = Offset((glass.x + amount.x).coerceIn(0f, width), (glass.y + amount.y).coerceIn(0f, height))
                    }
                }
                .lens({ glass }, radius = 92.dp, zoom = 2.1f),
        ) {
            Canvas(Modifier.fillMaxSize()) { map(lines, measurer) }
        }
        Text(
            "Drag the glass",
            Modifier.statusBarsPadding().padding(horizontal = 24.dp, vertical = 18.dp),
            color = Color(0xFF1E4A5C),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

private class Peak(val x: Float, val y: Float, val height: Float, val wide: Float, val tall: Float)

/** An island that doesn't exist. */
private val Peaks = listOf(
    Peak(0.42f, 0.40f, 1.00f, 0.20f, 0.10f),
    Peak(0.62f, 0.55f, 0.80f, 0.20f, 0.10f),
    Peak(0.34f, 0.64f, 0.52f, 0.17f, 0.09f),
    Peak(0.70f, 0.33f, 0.42f, 0.14f, 0.07f),
)

private fun heightAt(x: Float, y: Float): Float = Peaks.maxOf { it.height * bump(it, x, y) } * 0.4f + Peaks.sumOf { (it.height * bump(it, x, y)).toDouble() }.toFloat() * 0.6f

private fun bump(peak: Peak, x: Float, y: Float): Float {
    val dx = (x - peak.x) / (peak.wide * 0.84f)
    val dy = (y - peak.y) / peak.tall
    return exp(-(dx * dx + dy * dy) * 0.5f)
}

private class Contour(val level: Float, val lines: Path, val area: Path)

/** Marching squares: for every level its lines, and the cells above it. */
private fun contours(width: Float, height: Float): List<Contour> {
    val columns = 90
    val rows = 150
    val heights = Array(rows + 1) { r -> FloatArray(columns + 1) { c -> heightAt(c / columns.toFloat(), r / rows.toFloat()) } }
    return (0..12).map { step ->
        val level = 0.10f + step * 0.09f
        val lines = Path()
        val area = Path()
        for (r in 0 until rows) for (c in 0 until columns) {
            val corners = listOf(c to r, c + 1 to r, c + 1 to r + 1, c to r + 1)
            val polygon = mutableListOf<Offset>()
            val cuts = mutableListOf<Offset>()
            for (i in 0..3) {
                val (c1, r1) = corners[i]
                val (c2, r2) = corners[(i + 1) % 4]
                val a = heights[r1][c1]
                val b = heights[r2][c2]
                if (a >= level) polygon += Offset(c1 * width / columns, r1 * height / rows)
                if ((a >= level) != (b >= level)) {
                    val t = (level - a) / (b - a)
                    val cut = Offset((c1 + (c2 - c1) * t) * width / columns, (r1 + (r2 - r1) * t) * height / rows)
                    polygon += cut
                    cuts += cut
                }
            }
            for (i in 0 until cuts.size - 1 step 2) {
                lines.moveTo(cuts[i].x, cuts[i].y)
                lines.lineTo(cuts[i + 1].x, cuts[i + 1].y)
            }
            polygon.forEachIndexed { i, p -> if (i == 0) area.moveTo(p.x, p.y) else area.lineTo(p.x, p.y) }
            if (polygon.isNotEmpty()) area.close()
        }
        Contour(level, lines, area)
    }
}

private val Tints = listOf(0xFFF3E7C0, 0xFFDDE5B0, 0xFFC5DC9F, 0xFFAFD094, 0xFFA5C88A, 0xFFBFCB8A, 0xFFD8CC8E, 0xFFE2BF85, 0xFFDDAA78, 0xFFD0946C, 0xFFC38568, 0xFFD9B6A2, 0xFFFFFFFF).map { Color(it) }

private fun DrawScope.map(contours: List<Contour>, measurer: TextMeasurer) {
    // Shallow water around the coast
    drawPath(contours[0].lines, Color(0xFFD5EEF0), style = Stroke(34.dp.toPx(), cap = StrokeCap.Round))
    drawPath(contours[0].lines, Color(0xFFE6F6F4), style = Stroke(16.dp.toPx(), cap = StrokeCap.Round))
    contours.forEachIndexed { index, contour ->
        drawPath(contour.area, Tints[index])
        // Closes the hairlines between the cells.
        drawPath(contour.area, Tints[index], style = Stroke(1f))
    }
    contours.forEachIndexed { index, contour ->
        drawPath(contour.lines, Color(0xFF8A5A34).copy(alpha = if (index == 0) 0.9f else 0.55f), style = Stroke(if (index % 4 == 0) 1.3.dp.toPx() else 0.6.dp.toPx(), cap = StrokeCap.Round))
    }
    fun at(x: Float, y: Float) = Offset(size.width * x, size.height * y)
    val trail = Path().apply {
        moveTo(size.width * 0.20f, size.height * 0.70f)
        cubicTo(size.width * 0.34f, size.height * 0.60f, size.width * 0.30f, size.height * 0.52f, size.width * 0.44f, size.height * 0.49f)
        cubicTo(size.width * 0.56f, size.height * 0.46f, size.width * 0.52f, size.height * 0.40f, size.width * 0.42f, size.height * 0.40f)
    }
    drawPath(trail, Color(0xFFC2352B), style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))))

    fun label(text: String, x: Float, y: Float, size: Float, color: Color = Color(0xFF3B2A1E), isWater: Boolean = false) {
        val style = TextStyle(
            color = color,
            fontSize = size.sp,
            fontFamily = FontFamily.Serif,
            fontStyle = if (isWater) FontStyle.Italic else FontStyle.Normal,
            fontWeight = if (isWater) FontWeight.Normal else FontWeight.SemiBold,
        )
        val layout = measurer.measure(text, style)
        drawText(layout, topLeft = at(x, y) - Offset(layout.size.width / 2f, layout.size.height / 2f))
    }
    fun summit(name: String, height: Int, x: Float, y: Float) {
        val c = at(x, y)
        val r = 3.dp.toPx()
        drawPath(Path().apply { moveTo(c.x, c.y - r); lineTo(c.x + r, c.y + r * 0.8f); lineTo(c.x - r, c.y + r * 0.8f); close() }, Color(0xFF3B2A1E))
        label("$name $height", x, y + 0.013f, 7.5f)
    }
    fun village(name: String, x: Float, y: Float) {
        drawCircle(Color(0xFF3B2A1E), 2.4.dp.toPx(), at(x, y))
        drawCircle(Color.White, 1.2.dp.toPx(), at(x, y))
        label(name, x, y - 0.012f, 7f)
    }
    summit("Mount Orra", 1284, 0.42f, 0.40f)
    summit("Twin Hat", 1021, 0.62f, 0.55f)
    summit("Little Bell", 640, 0.34f, 0.64f)
    summit("Gull Head", 512, 0.71f, 0.33f)
    village("Saltby", 0.20f, 0.70f)
    village("Fernhill", 0.45f, 0.495f)
    village("Three Wells", 0.60f, 0.44f)
    village("Harrow", 0.72f, 0.645f)
    village("Old Pier", 0.24f, 0.31f)
    label("Dog tooth rocks", 0.52f, 0.335f, 6.5f)
    label("Whale Bay", 0.86f, 0.44f, 13f, Color(0xFF2C7F93), isWater = true)
    label("Lantern Strait", 0.30f, 0.835f, 15f, Color(0xFF2C7F93), isWater = true)
    label("Northern Shallows", 0.50f, 0.165f, 13f, Color(0xFF2C7F93), isWater = true)
}
