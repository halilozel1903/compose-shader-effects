package io.github.halilozel1903.shadereffects.sample

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/** Balloons over the fairy chimneys at sunrise. */
@Composable
fun BalloonsPicture(modifier: Modifier = Modifier) = Canvas(modifier) {
    drawRect(Brush.verticalGradient(0f to Color(0xFF33407F), 0.45f to Color(0xFFE77E84), 0.75f to Color(0xFFFFC98B)))
    val sun = Offset(size.width * 0.3f, size.height * 0.60f)
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF1C9), Color(0x00FFE2A8)), sun, size.minDimension * 0.55f), size.minDimension * 0.55f, sun)
    drawCircle(Color(0xFFFFF6DE), size.minDimension * 0.075f, sun)
    hills(0.68f, 0.05f, 3, Color(0xFFB96F7E))
    hills(0.74f, 0.05f, 9, Color(0xFF96556F))
    val random = Random(4)
    // Far chimneys first, then larger and darker ones.
    repeat(9) { chimney((it + random.nextFloat()) / 9f, 0.86f, 0.10f + random.nextFloat() * 0.07f, Color(0xFFDA9A7C), Color(0xFF8D5563)) }
    hills(0.84f, 0.03f, 5, Color(0xFFC27F6E))
    repeat(4) { chimney((it + 0.2f + random.nextFloat() * 0.6f) / 4f, 1f, 0.22f + random.nextFloat() * 0.08f, Color(0xFF9E5B58), Color(0xFF4E2D45)) }
    hills(0.95f, 0.02f, 12, Color(0xFF6B3A4B))
    balloon(0.66f, 0.30f, 0.155f, Color(0xFFE8453C), Color(0xFFFFD25A))
    balloon(0.22f, 0.20f, 0.085f, Color(0xFF2A9D9A), Color(0xFFF6F0DF))
    balloon(0.40f, 0.42f, 0.060f, Color(0xFFF08A2C), Color(0xFF6B3FA0))
    balloon(0.88f, 0.52f, 0.050f, Color(0xFF3566B8), Color(0xFFFFFFFF))
    balloon(0.86f, 0.13f, 0.045f, Color(0xFFB0367A), Color(0xFFFFC24B))
}

private fun DrawScope.chimney(x: Float, base: Float, height: Float, light: Color, dark: Color) {
    val h = size.height * height
    val w = h * 0.20f
    val foot = size.height * base
    val center = size.width * x
    val body = Path().apply {
        moveTo(center - w * 1.25f, foot)
        cubicTo(center - w * 0.8f, foot - h * 0.4f, center - w * 0.75f, foot - h * 0.6f, center - w * 0.55f, foot - h * 0.76f)
        lineTo(center + w * 0.55f, foot - h * 0.76f)
        cubicTo(center + w * 0.75f, foot - h * 0.6f, center + w * 0.8f, foot - h * 0.4f, center + w * 1.25f, foot)
        close()
    }
    drawPath(body, Brush.horizontalGradient(listOf(light, dark), center - w * 0.6f, center + w * 1.1f))
    val hat = Path().apply {
        moveTo(center - w, foot - h * 0.73f)
        quadraticTo(center, foot - h * 0.66f, center + w, foot - h * 0.73f)
        quadraticTo(center + w * 0.35f, foot - h * 0.92f, center, foot - h)
        quadraticTo(center - w * 0.35f, foot - h * 0.92f, center - w, foot - h * 0.73f)
        close()
    }
    drawPath(hat, Brush.horizontalGradient(listOf(lerp(light, dark, 0.45f), lerp(dark, Color.Black, 0.25f)), center - w, center + w))
}

private fun DrawScope.balloon(x: Float, y: Float, radius: Float, first: Color, second: Color) {
    val r = size.minDimension * radius
    val c = Offset(size.width * x, size.height * y)
    val envelope = Path().apply {
        moveTo(c.x - r * 0.22f, c.y + r * 1.25f)
        cubicTo(c.x - r * 0.45f, c.y + r * 0.8f, c.x - r, c.y + r * 0.55f, c.x - r, c.y - r * 0.05f)
        cubicTo(c.x - r, c.y - r * 0.62f, c.x - r * 0.55f, c.y - r, c.x, c.y - r)
        cubicTo(c.x + r * 0.55f, c.y - r, c.x + r, c.y - r * 0.62f, c.x + r, c.y - r * 0.05f)
        cubicTo(c.x + r, c.y + r * 0.55f, c.x + r * 0.45f, c.y + r * 0.8f, c.x + r * 0.22f, c.y + r * 1.25f)
        close()
    }
    drawPath(envelope, first)
    clipPath(envelope) {
        // Gores: narrower toward the sides, like on a sphere.
        for (i in listOf(1f to 0.66f, 0.33f to 0f)) {
            drawOval(second, Offset(c.x - r * i.first, c.y - r), Size(r * 2 * i.first, r * 2.5f))
            if (i.second > 0f) drawOval(first, Offset(c.x - r * i.second, c.y - r), Size(r * 2 * i.second, r * 2.5f))
        }
        drawRect(
            Brush.horizontalGradient(listOf(Color(0x40FFFFFF), Color.Transparent, Color(0x55200020)), c.x - r, c.x + r),
            Offset(c.x - r, c.y - r),
            Size(r * 2, r * 2.4f),
        )
    }
    val basket = Rect(Offset(c.x, c.y + r * 1.72f), r * 0.17f)
    drawLine(Color(0xFF4A2B2B), Offset(c.x - r * 0.2f, c.y + r * 1.25f), basket.topLeft, r * 0.03f)
    drawLine(Color(0xFF4A2B2B), Offset(c.x + r * 0.2f, c.y + r * 1.25f), basket.topRight, r * 0.03f)
    drawRoundRect(Color(0xFF6B4226), basket.topLeft, basket.size, androidx.compose.ui.geometry.CornerRadius(r * 0.05f))
}

fun DrawScope.hills(line: Float, height: Float, seed: Int, color: Color) {
    val random = Random(seed)
    val waves = List(4) { Triple((it + 1) * (1.4f + random.nextFloat()) * PI.toFloat(), random.nextFloat() * 6.28f, 1f / (it + 1)) }
    val path = Path().apply {
        moveTo(0f, size.height)
        for (step in 0..80) {
            val x = step / 80f
            val y = waves.sumOf { (sin(x * it.first + it.second) * it.third).toDouble() }.toFloat()
            lineTo(x * size.width, size.height * (line - height * y * 0.6f))
        }
        lineTo(size.width, size.height)
        close()
    }
    drawPath(path, color)
}

/** A fox made of facets, in front of the moon. */
@Composable
fun FoxPicture(modifier: Modifier = Modifier) = Canvas(modifier) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF141B45), Color(0xFF3B2A6B), Color(0xFF7A3B73))))
    val random = Random(8)
    repeat(70) {
        drawCircle(Color.White.copy(alpha = 0.25f + random.nextFloat() * 0.6f), size.width * (0.0015f + random.nextFloat() * 0.0035f), Offset(random.nextFloat() * size.width, random.nextFloat() * size.height * 0.7f))
    }
    val moon = Offset(size.width * 0.5f, size.height * 0.43f)
    drawCircle(Brush.radialGradient(listOf(Color(0x66FFE9B8), Color(0x00FFE9B8)), moon, size.width * 0.62f), size.width * 0.62f, moon)
    drawCircle(Color(0xFFFBE6B4), size.width * 0.345f, moon)
    drawCircle(Color(0x18A06A3A), size.width * 0.07f, moon + Offset(-size.width * 0.17f, -size.width * 0.17f))
    drawCircle(Color(0x18A06A3A), size.width * 0.045f, moon + Offset(size.width * 0.2f, -size.width * 0.12f))
    hills(0.80f, 0.04f, 21, Color(0xFF241A4A))
    fox(Offset(size.width * 0.5f, size.height * 0.60f), size.width * 0.0031f)
    hills(0.965f, 0.02f, 30, Color(0xFF130E2E))
    // Grass in front of its chest.
    val grass = Path()
    repeat(46) {
        val x = size.width * (it + random.nextFloat()) / 46f
        val h = size.height * (0.05f + random.nextFloat() * 0.09f)
        val lean = (random.nextFloat() - 0.5f) * h * 0.7f
        grass.moveTo(x - size.width * 0.007f, size.height)
        grass.quadraticTo(x, size.height - h * 0.6f, x + lean, size.height - h)
        grass.quadraticTo(x + size.width * 0.006f, size.height - h * 0.5f, x + size.width * 0.007f, size.height)
    }
    drawPath(grass, Color(0xFF130E2E))
}

/** Half a fox, drawn twice. The coordinates are in hundredths of the width of the head, from its middle. */
private fun DrawScope.fox(center: Offset, unit: Float) {
    fun facet(color: Long, vararg points: Pair<Int, Int>) {
        for (side in listOf(-1, 1)) {
            val path = Path()
            points.forEachIndexed { index, (x, y) ->
                val at = center + Offset(x * unit * side, y * unit)
                if (index == 0) path.moveTo(at.x, at.y) else path.lineTo(at.x, at.y)
            }
            path.close()
            // The light comes from the left.
            val shaded = if (side == 1) lerp(Color(color), Color(0xFF3A1030), 0.16f) else Color(color)
            drawPath(path, shaded)
            // Closes the hairlines between the facets.
            drawPath(path, shaded, style = Stroke(unit * 0.6f))
        }
    }
    // Neck and chest
    facet(0xFFC9501F, 0 to 40, 52 to 20, 78 to 130, 0 to 130)
    facet(0xFFE8672A, 52 to 20, 66 to 60, 92 to 130, 78 to 130)
    facet(0xFFFFF0E0, 0 to 62, 30 to 52, 46 to 96, 24 to 130, 0 to 130)
    facet(0xFFEBD3C6, 0 to 92, 20 to 84, 24 to 130, 0 to 130)
    // Ears
    facet(0xFFE8672A, 22 to -44, 56 to -104, 76 to -28)
    facet(0xFF4A1F2E, 36 to -46, 57 to -84, 66 to -34)
    facet(0xFFF58A3C, 22 to -44, 56 to -104, 40 to -42)
    // Forehead and cheeks
    facet(0xFFF58A3C, 0 to -48, 22 to -44, 26 to -14, 0 to -4)
    facet(0xFFE8672A, 22 to -44, 76 to -28, 58 to -4, 26 to -14)
    facet(0xFFD9571F, 76 to -28, 84 to 14, 58 to -4)
    facet(0xFFFFF7EC, 84 to 14, 58 to -4, 34 to 8, 40 to 40)
    facet(0xFFF3DCCB, 40 to 40, 34 to 8, 14 to 34, 18 to 56)
    // Muzzle
    facet(0xFFFFA45C, 0 to -4, 26 to -14, 34 to 8, 12 to 22, 0 to 18)
    facet(0xFFFFF7EC, 12 to 22, 34 to 8, 14 to 34)
    facet(0xFFF08038, 0 to 18, 12 to 22, 9 to 50, 0 to 50)
    facet(0xFFF6E3D3, 12 to 22, 14 to 34, 18 to 56, 0 to 72, 0 to 50, 9 to 50)
    // Nose and eyes
    facet(0xFF22122A, 0 to 47, 11 to 48, 6 to 59, 0 to 62)
    facet(0xFF22122A, 20 to -3, 32 to -11, 45 to -3, 33 to 3)
    facet(0xFFFFC94D, 28 to -4, 33 to -8, 38 to -4, 33 to 0)
    facet(0xFFFFFFFF, 34 to -8, 37 to -8, 36 to -5)
}

/** A calm landscape in three colors. */
@Composable
fun TrailPicture(colors: List<Color>, seed: Int, modifier: Modifier = Modifier) = Canvas(modifier) {
    drawRect(Brush.verticalGradient(listOf(colors[0], colors[1])))
    val random = Random(seed)
    val sun = Offset(size.width * (0.2f + random.nextFloat() * 0.6f), size.height * 0.36f)
    drawCircle(Brush.radialGradient(listOf(Color(0x88FFFFFF), Color(0x00FFFFFF)), sun, size.height * 0.6f), size.height * 0.6f, sun)
    drawCircle(Color(0xFFFFFBEF), size.height * 0.10f, sun)
    for (layer in 0..3) {
        hills(0.56f + layer * 0.12f, 0.16f - layer * 0.03f, seed * 7 + layer, lerp(colors[1], colors[2], 0.35f + layer * 0.215f))
    }
    val ground = size.height
    repeat(9) {
        val x = size.width * random.nextFloat()
        val h = size.height * (0.16f + random.nextFloat() * 0.14f)
        val tree = Path().apply {
            for (tier in 0..2) {
                val top = ground - h * (1.05f - tier * 0.26f)
                val half = h * (0.13f + tier * 0.05f)
                moveTo(x, top)
                lineTo(x + half, top + h * 0.42f)
                lineTo(x - half, top + h * 0.42f)
                close()
            }
        }
        drawPath(tree, lerp(colors[2], Color.Black, 0.35f))
    }
}

/** A koi seen from above, heading to the right. [phase] bends it. */
fun DrawScope.koi(length: Float, phase: Float, body: Color, patches: Color) {
    fun spine(t: Float) = Offset((0.5f - t) * length, sin(phase - t * 3.4f) * length * 0.07f * (0.25f + t))
    fun width(t: Float): Float {
        // Widest behind the head, with a round nose and a thin end.
        val nose = (t / 0.16f).coerceAtMost(1f)
        return length * 0.115f * sqrt(nose * (2f - nose)) * sin((0.30f + t * 0.66f) * PI.toFloat())
    }
    val outline = Path()
    val left = (0..24).map { it / 24f }.map { t -> spine(t) + Offset(0f, -width(t)) }
    val right = (24 downTo 0).map { it / 24f }.map { t -> spine(t) + Offset(0f, width(t)) }
    (left + right).forEachIndexed { index, point -> if (index == 0) outline.moveTo(point.x, point.y) else outline.lineTo(point.x, point.y) }
    outline.close()
    // Fins and tail are thin, so the water shines through.
    val fin = body.copy(alpha = 0.55f)
    for (side in listOf(-1f, 1f)) {
        val root = spine(0.28f) + Offset(0f, side * width(0.28f) * 0.8f)
        val beat = cos(phase * 0.8f) * length * 0.02f
        drawPath(Path().apply {
            moveTo(root.x + length * 0.04f, root.y)
            quadraticTo(root.x - length * 0.02f, root.y + side * (length * 0.16f + beat), root.x - length * 0.13f, root.y + side * (length * 0.13f + beat))
            quadraticTo(root.x - length * 0.09f, root.y + side * length * 0.03f, root.x - length * 0.06f, root.y)
            close()
        }, fin)
    }
    val end = spine(1f)
    val sway = sin(phase - 4.4f) * length * 0.10f
    drawPath(Path().apply {
        moveTo(end.x + length * 0.05f, end.y)
        quadraticTo(end.x - length * 0.10f, end.y - length * 0.10f + sway * 0.6f, end.x - length * 0.27f, end.y - length * 0.10f + sway)
        quadraticTo(end.x - length * 0.15f, end.y + sway * 0.5f, end.x - length * 0.27f, end.y + length * 0.10f + sway)
        quadraticTo(end.x - length * 0.10f, end.y + length * 0.10f + sway * 0.6f, end.x + length * 0.05f, end.y)
        close()
    }, fin)
    drawPath(outline, body)
    clipPath(outline) {
        for ((t, radius) in listOf(0.10f to 0.085f, 0.36f to 0.12f, 0.66f to 0.09f)) {
            val at = spine(t) + Offset(0f, length * 0.03f * if (t < 0.5f) -1f else 1f)
            drawOval(patches, Offset(at.x - length * radius, at.y - length * radius * 0.7f), Size(length * radius * 2, length * radius * 1.4f))
        }
        drawPath(Path().apply {
            (0..16).map { spine(0.15f + it / 16f * 0.6f) }.forEachIndexed { index, p -> if (index == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
        }, Color(0x22000000), style = Stroke(length * 0.012f))
    }
    for (side in listOf(-1f, 1f)) drawCircle(Color(0xFF1B1B22), length * 0.012f, spine(0.07f) + Offset(0f, side * width(0.07f) * 0.72f))
}
