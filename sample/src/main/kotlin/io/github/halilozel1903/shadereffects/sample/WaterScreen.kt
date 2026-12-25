package io.github.halilozel1903.shadereffects.sample

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.shadereffects.rememberWaterState
import io.github.halilozel1903.shadereffects.water
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** A pond to touch. The rain can be turned on. */
@Composable
fun WaterScreen() {
    val water = rememberWaterState()
    var isRaining by rememberSaveable { mutableStateOf(true) }
    var time by remember { mutableFloatStateOf(0f) }
    var size by remember { mutableStateOf(Size.Zero) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { time = (it - start) / 1e9f }
    }
    LaunchedEffect(isRaining) {
        val random = Random(3)
        while (isRaining) {
            if (size != Size.Zero) {
                water.drop(Offset(size.width * (0.1f + 0.8f * random.nextFloat()), size.height * (0.15f + 0.65f * random.nextFloat())), 0.55f + random.nextFloat() * 0.5f)
            }
            delay(random.nextLong(250, 800))
        }
    }
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize().onSizeChanged { size = Size(it.width.toFloat(), it.height.toFloat()) }.water(water)) { pond(time) }
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 24.dp, vertical = 14.dp),
            Arrangement.SpaceBetween,
            Alignment.CenterVertically,
        ) {
            Text("Koi pond", color = Color.White, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Rain", color = Color.White, style = MaterialTheme.typography.titleMedium)
                Switch(isRaining, { isRaining = it })
            }
        }
    }
}

private class Fish(val x: Float, val y: Float, val reachX: Float, val reachY: Float, val speed: Float, val start: Float, val length: Float, val body: Color, val patches: Color)

private val School = listOf(
    Fish(0.48f, 0.32f, 0.30f, 0.11f, 0.24f, 0.4f, 0.40f, Color(0xFFFFF4E6), Color(0xFFF2542D)),
    Fish(0.52f, 0.60f, 0.33f, 0.13f, -0.20f, 2.6f, 0.46f, Color(0xFFF47B20), Color(0xFFFFE9D0)),
    Fish(0.40f, 0.48f, 0.22f, 0.20f, 0.17f, 4.4f, 0.32f, Color(0xFFFFD04A), Color(0xFFF7A21B)),
    Fish(0.62f, 0.74f, 0.24f, 0.07f, 0.22f, 5.6f, 0.30f, Color(0xFFF7F3EE), Color(0xFF2F2B38)),
)

private fun DrawScope.pond(time: Float) {
    drawRect(Brush.radialGradient(listOf(Color(0xFF2F9C95), Color(0xFF145A63), Color(0xFF0B3440)), Offset(size.width * 0.45f, size.height * 0.40f), size.height * 0.75f))
    val random = Random(11)
    repeat(34) {
        val r = size.width * (0.03f + random.nextFloat() * 0.07f)
        drawOval(Color(0xFF0A2E38).copy(alpha = 0.22f + random.nextFloat() * 0.2f), Offset(random.nextFloat() * size.width - r, random.nextFloat() * size.height - r), Size(r * 2.2f, r * 1.6f))
    }
    val unit = size.minDimension
    for (fish in School) {
        val angle = time * fish.speed + fish.start
        fun place(a: Float) = Offset(size.width * (fish.x + fish.reachX * cos(a)), size.height * (fish.y + fish.reachY * sin(a * 2f) * 0.6f + fish.reachY * 0.5f * sin(a)))
        val at = place(angle)
        val ahead = place(angle + 0.02f * if (fish.speed > 0) 1 else -1) - at
        val heading = atan2(ahead.y, ahead.x) * 180f / PI.toFloat()
        val phase = time * 4.2f + fish.start * 3f
        // The shadow on the ground.
        translate(at.x + unit * 0.03f, at.y + unit * 0.05f) { rotate(heading, Offset.Zero) { koi(unit * fish.length, phase, Color(0x3303161C), Color(0x0003161C)) } }
        translate(at.x, at.y) { rotate(heading, Offset.Zero) { koi(unit * fish.length, phase, fish.body, fish.patches) } }
    }
    pad(0.10f, 0.20f, 0.15f, 30f)
    pad(0.93f, 0.40f, 0.17f, 200f)
    pad(0.80f, 0.47f, 0.09f, 120f)
    pad(0.06f, 0.70f, 0.13f, 290f)
    pad(0.22f, 0.79f, 0.10f, 60f)
    lily(0.89f, 0.385f, 0.085f)
    lily(0.09f, 0.685f, 0.065f)
}

private fun DrawScope.pad(x: Float, y: Float, radius: Float, turn: Float) {
    val r = size.minDimension * radius
    val c = Offset(size.width * x, size.height * y)
    drawCircle(Color(0x44031A20), r, c + Offset(r * 0.12f, r * 0.2f))
    rotate(turn, c) {
        drawArc(Brush.radialGradient(listOf(Color(0xFF8CC85A), Color(0xFF3E8E46)), c, r), 14f, 332f, true, c - Offset(r, r), Size(r * 2, r * 2))
        for (i in 0..9) {
            val a = (30f + i * 33f) * PI.toFloat() / 180f
            drawLine(Color(0x55E3F5B8), c, c + Offset(cos(a), sin(a)) * r * 0.86f, r * 0.025f)
        }
    }
}

private fun DrawScope.lily(x: Float, y: Float, radius: Float) {
    val r = size.minDimension * radius
    val c = Offset(size.width * x, size.height * y)
    for ((count, scale, color) in listOf(Triple(9, 1f, Color(0xFFF59AC0)), Triple(8, 0.76f, Color(0xFFFBC3DA)), Triple(6, 0.5f, Color(0xFFFFE6F0)))) {
        for (i in 0 until count) {
            rotate(360f / count * i + scale * 40f, c) {
                drawPath(Path().apply {
                    moveTo(c.x, c.y)
                    quadraticTo(c.x + r * scale * 0.34f, c.y - r * scale * 0.55f, c.x, c.y - r * scale)
                    quadraticTo(c.x - r * scale * 0.34f, c.y - r * scale * 0.55f, c.x, c.y)
                }, color)
            }
        }
    }
    drawCircle(Color(0xFFFFCB45), r * 0.16f, c)
}
