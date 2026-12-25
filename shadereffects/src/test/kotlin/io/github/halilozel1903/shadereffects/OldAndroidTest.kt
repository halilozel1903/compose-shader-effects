package io.github.halilozel1903.shadereffects

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** Android 12L has no runtime shaders. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [32], qualifiers = "w400dp-h400dp-mdpi")
class OldAndroidTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `effects do nothing`() {
        assertFalse(isShaderEffectSupported)
        val start = Modifier.testable()
        assertSame(start, start.pixelate())
        assertSame(start, start.chromaticAberration())
        assertSame(start, start.duotone(Color.Red, Color.Blue))
        assertSame(start, start.filmGrain())
        assertSame(start, start.crt())
        assertSame(start, start.lens({ Offset.Zero }))
        assertSame(start, start.progressiveBlur(top = 10.dp))
        assertSame(start, start.holographic({ Offset.Zero }))
        assertSame(start, start.water(WaterState()))
        assertSame(start, start.shaderEffect("not even a shader"))
    }

    @Test
    fun `dissolve fades`() {
        compose.setContent { Plain(Color.White, Modifier.dissolve({ 0.5f })) }
        assertTrue(compose.pixels()[100, 100].isCloseTo(Color(0.5f, 1f, 0.5f)), "${compose.pixels()[100, 100]}")
        assertEquals(1f, compose.pixels()[100, 100].green)
    }

    private fun Modifier.testable(): Modifier = this then object : Modifier.Element {}
}
