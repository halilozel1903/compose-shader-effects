package io.github.halilozel1903.shadereffects

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

/** The surface of [water]. Remember one with [rememberWaterState], and let something fall into it with [drop]. */
@Stable
public class WaterState {
    private class Drop(val position: Offset, val strength: Float) {
        /** The time at which it was drawn first. */
        var start = Float.NaN
    }

    private val drops = ArrayDeque<Drop>()

    /** Tells the effect that there is something new. */
    private var version by mutableIntStateOf(0)

    /**
     * Starts a ring of waves.
     *
     * @param position where, in pixels from the top left of the content
     * @param strength how high the waves are. 1 is a finger.
     */
    public fun drop(position: Offset, strength: Float = 1f) {
        if (drops.size == MaxDrops) drops.removeFirst()
        drops.addLast(Drop(position, strength))
        version++
    }

    /** The place, age and strength of every drop, one after the other. All zero while the water is calm. */
    internal fun values(time: () -> Float): FloatArray {
        val values = FloatArray(MaxDrops * 4)
        // Read in any case, to be called again for the next drop. The time is only read while there are waves.
        if (version == 0 || drops.isEmpty()) return values
        val now = time()
        drops.forEach { if (it.start.isNaN()) it.start = now }
        drops.removeAll { now - it.start > Life }
        drops.forEachIndexed { index, drop ->
            values[index * 4] = drop.position.x
            values[index * 4 + 1] = drop.position.y
            values[index * 4 + 2] = now - drop.start
            values[index * 4 + 3] = drop.strength
        }
        return values
    }

    internal companion object {
        const val MaxDrops = 12

        /** The seconds until a ring is gone. */
        const val Life = 2.6f
    }
}

/** Creates and remembers a [WaterState]. */
@Composable
public fun rememberWaterState(): WaterState = remember { WaterState() }

/**
 * Turns the content into the surface of water. Touches make waves that run outward and bend what is under them.
 *
 * Buttons and lists in the content still work, since the touches are only watched.
 *
 * @param state the water, to make waves without a touch
 * @param reactsToTouch whether touches make waves
 */
public fun Modifier.water(state: WaterState, reactsToTouch: Boolean = true): Modifier {
    if (!isShaderEffectSupported) return this
    val touches = if (reactsToTouch) Modifier.pointerInput(state) { watchTouches(state) } else Modifier
    return this then touches.shaderEffect(Water) {
        set("drops", *state.values { time })
        set("unit", 1.dp.toPx())
    }
}

private suspend fun PointerInputScope.watchTouches(state: WaterState) {
    val gap = 36.dp.toPx()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        state.drop(down.position)
        var last = down.position
        while (true) {
            val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
            if (change.changedToUp() || !change.pressed) break
            // A finger that moves leaves a trail of small waves.
            if ((change.position - last).getDistance() > gap) {
                last = change.position
                state.drop(last, strength = 0.45f)
            }
        }
    }
}

private const val Water = """
uniform shader content;
uniform float2 size;
uniform float unit;
uniform float4 drops[12];

half4 main(float2 position) {
    float2 shift = float2(0.0);
    float light = 0.0;
    for (int i = 0; i < 12; i++) {
        float4 drop = drops[i];
        if (drop.w <= 0.0) continue;
        float2 away = position - drop.xy;
        float far = max(length(away), 0.001);
        float front = drop.z * 190.0 * unit;
        float width = (26.0 + drop.z * 26.0) * unit;
        float behind = (far - front) / width;
        // Waves in a ring that gets wider and weaker.
        float height = exp(-behind * behind * 1.6) * drop.w * smoothstep(2.6, 0.3, drop.z) * smoothstep(0.0, 0.08, drop.z);
        float wave = sin(behind * 5.2);
        float2 direction = away / far;
        shift += direction * wave * height * 9.0 * unit;
        light += dot(direction, float2(-0.55, -0.83)) * cos(behind * 5.2) * height;
    }
    half4 color = content.eval(clamp(position + shift, float2(0.5), size - 0.5));
    half3 lit = color.rgb + half(max(light, 0.0) * 0.30) * color.a;
    lit *= half(1.0 - max(-light, 0.0) * 0.22);
    return half4(min(lit, half3(color.a)), color.a);
}
"""
