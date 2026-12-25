package io.github.halilozel1903.shadereffects

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import kotlin.math.exp

/**
 * How the device is tilted, for [holographic].
 *
 * From -1 to 1 to the right and down. The way it is usually held counts as flat: after a few seconds in a new position,
 * the value goes back to zero. It stays [Offset.Zero] on devices without a sensor.
 *
 * @param sensitivity how much the value changes for a small movement
 */
@Composable
public fun rememberDeviceTilt(sensitivity: Float = 2.5f): State<Offset> {
    val context = LocalContext.current
    val view = LocalView.current
    val tilt = remember { mutableStateOf(Offset.Zero) }
    DisposableEffect(context, view, sensitivity) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = manager?.run { getDefaultSensor(Sensor.TYPE_GRAVITY) ?: getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
        val filter = TiltFilter(sensitivity)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val rotation = view.display?.rotation ?: Surface.ROTATION_0
                tilt.value = filter.next(event.values[0], event.values[1], rotation, event.timestamp)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (sensor != null) manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        onDispose { manager?.unregisterListener(listener) }
    }
    return tilt
}

/** Makes a calm value between -1 and 1 out of what the sensor says. */
internal class TiltFilter(private val sensitivity: Float) {
    private var smooth = Offset.Unspecified
    private var rest = Offset.Zero
    private var last = 0L

    /**
     * @param x the part of gravity along the short side of the phone, positive when the left edge is down
     * @param y the part along the long side, positive when the phone is held upright
     * @param nanos the time of the measurement
     */
    fun next(x: Float, y: Float, rotation: Int, nanos: Long): Offset {
        val now = onScreen(x, y, rotation) / SensorManager.GRAVITY_EARTH
        if (smooth == Offset.Unspecified) {
            smooth = now
            rest = now
            last = nanos
            return Offset.Zero
        }
        val seconds = ((nanos - last) / 1e9f).coerceIn(0f, 0.5f)
        last = nanos
        smooth += (now - smooth) * share(seconds, after = 0.08f)
        rest += (smooth - rest) * share(seconds, after = 3f)
        val tilt = (smooth - rest) * sensitivity
        return Offset(tilt.x.coerceIn(-1f, 1f), tilt.y.coerceIn(-1f, 1f))
    }

    /** The part of the way that is done in a time, when most of it takes [after] seconds. */
    private fun share(seconds: Float, after: Float) = 1f - exp(-seconds / after)

    /** Turns what the sensor says, which doesn't know about the rotation of the screen, to the right and down. */
    private fun onScreen(x: Float, y: Float, rotation: Int): Offset = when (rotation) {
        Surface.ROTATION_90 -> Offset(y, x)
        Surface.ROTATION_180 -> Offset(x, -y)
        Surface.ROTATION_270 -> Offset(-y, -x)
        else -> Offset(-x, y)
    }
}
