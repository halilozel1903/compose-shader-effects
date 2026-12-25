package io.github.halilozel1903.shadereffects

import android.hardware.SensorManager.GRAVITY_EARTH
import android.view.Surface
import androidx.compose.ui.geometry.Offset
import org.junit.Test
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TiltFilterTest {
    private val filter = TiltFilter(sensitivity = 2f)
    private var nanos = 0L

    /** Holds the phone in one position for a time, in parts of gravity. */
    private fun hold(x: Float, y: Float, seconds: Float, rotation: Int = Surface.ROTATION_0): Offset {
        var tilt = Offset.Zero
        repeat((seconds * 50).toInt().coerceAtLeast(1)) {
            tilt = filter.next(x * GRAVITY_EARTH, y * GRAVITY_EARTH, rotation, nanos)
            nanos += 20_000_000
        }
        return tilt
    }

    @Test
    fun `any position counts as flat at first`() {
        assertEquals(Offset.Zero, hold(0.3f, 0.6f, seconds = 0.02f))
    }

    @Test
    fun `follows a movement and comes back to flat`() {
        hold(0f, 0.5f, seconds = 1f)
        // The right edge goes down.
        val moved = hold(-0.2f, 0.5f, seconds = 0.4f)
        assertTrue(moved.x in 0.25f..0.4f, "$moved")
        assertTrue(abs(moved.y) < 0.01f, "$moved")
        assertTrue(hold(-0.2f, 0.5f, seconds = 20f).getDistance() < 0.01f)
    }

    @Test
    fun `stays between -1 and 1`() {
        hold(0f, 0f, seconds = 0.1f)
        assertEquals(-1f, hold(1f, 0f, seconds = 0.5f).x)
        assertEquals(1f, hold(0f, 1f, seconds = 0.5f).y)
    }

    @Test
    fun `follows the rotation of the screen`() {
        fun right(rotation: Int, x: Float, y: Float): Offset {
            val filter = TiltFilter(1f)
            filter.next(0f, 0f, rotation, 0)
            return filter.next(x * GRAVITY_EARTH, y * GRAVITY_EARTH, rotation, 500_000_000)
        }
        // The right edge of the picture is down in all of these.
        val tilts = listOf(
            right(Surface.ROTATION_0, -0.5f, 0f),
            right(Surface.ROTATION_90, 0f, 0.5f),
            right(Surface.ROTATION_180, 0.5f, 0f),
            right(Surface.ROTATION_270, 0f, -0.5f),
        )
        tilts.forEach { assertTrue(it.x > 0.3f && it.y == 0f, "$it") }
    }
}
