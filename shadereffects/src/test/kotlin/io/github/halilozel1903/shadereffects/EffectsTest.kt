package io.github.halilozel1903.shadereffects

import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** Looks at the pixels that the shaders draw. One dp is one pixel here. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h400dp-mdpi")
class EffectsTest {
    @get:Rule
    val compose = createComposeRule()

    private var modifier by mutableStateOf<Modifier>(Modifier)

    private fun stripes(modifier: Modifier) = run {
        this.modifier = modifier
        compose.waitForIdle()
        compose.pixels()
    }

    @Test
    fun `effects at zero change nothing`() {
        compose.setContent { Stripes(modifier) }
        val plain = stripes(Modifier)
        val effects = mapOf(
            "pixelate" to Modifier.pixelate(0.dp),
            "chromaticAberration" to Modifier.chromaticAberration(0.dp),
            "duotone" to Modifier.duotone(Color.Red, Color.Blue) { 0f },
            "filmGrain" to Modifier.filmGrain({ 0f }),
            "dissolve" to Modifier.dissolve({ 0f }),
            "lens" to Modifier.lens({ Offset.Unspecified }),
            "progressiveBlur" to Modifier.progressiveBlur(),
            "holographic" to Modifier.holographic({ Offset.Zero }, strength = 0f),
            "water" to Modifier.water(WaterState()),
        )
        effects.forEach { (name, effect) -> assertEquals(0, stripes(effect) differencesTo plain, name) }
    }

    @Test
    fun `pixels are squares of one color`() {
        compose.setContent { Stripes(Modifier.pixelate(25.dp)) }
        val pixels = compose.pixels()
        for (y in 0 until 200) for (x in 0 until 200) assertTrue(pixels[x, y].isCloseTo(pixels[x / 25 * 25, y / 25 * 25]), "$x, $y")
        // The middle of the first square is on a white stripe, the one of the third on a black one.
        assertEquals(Color.White, pixels[0, 0])
        assertEquals(Color.Black, pixels[60, 0])
    }

    @Test
    fun `colors part toward the edge and not in the middle`() {
        compose.setContent { Stripes(Modifier.chromaticAberration(4.dp)) }
        val pixels = compose.pixels()
        fun isGray(color: Color) = color.isCloseTo(Color(color.green, color.green, color.green), 0.1f)
        assertTrue((90 until 110).all { isGray(pixels[it, 100]) })
        assertTrue((0 until 40).any { !isGray(pixels[it, 5]) })
    }

    @Test
    fun `duotone paints shadows and highlights`() {
        compose.setContent { Stripes(Modifier.duotone(dark = Color.Red, light = Color.Blue)) }
        val pixels = compose.pixels()
        assertTrue(pixels[5, 50].isCloseTo(Color.Red))
        assertTrue(pixels[15, 50].isCloseTo(Color.Blue))
    }

    @Test
    fun `grain shows in the middle tones and moves`() {
        compose.mainClock.autoAdvance = false
        compose.setContent { Plain(Color.Gray, Modifier.filmGrain({ 0.5f })) }
        compose.mainClock.advanceTimeBy(50)
        val first = compose.pixels()
        assertTrue((0 until 200).map { first[it, 60] }.distinct().size > 20)
        compose.mainClock.advanceTimeBy(200)
        assertTrue(compose.pixels() differencesTo first > 10_000)
    }

    @Test
    fun `an old tube has dark corners and lines`() {
        compose.setContent { Plain(Color.White, Modifier.crt(curvature = 1f, line = 8.dp, isFlickering = false)) }
        val pixels = compose.pixels()
        assertEquals(Color.Black, pixels[0, 0])
        assertEquals(Color.Black, pixels[199, 199])
        val column = (80 until 120).map { pixels[100, it].green }
        assertTrue(column.max() - column.min() > 0.2f, "$column")
    }

    @Test
    fun `dissolving goes from everything to nothing`() {
        var progress by mutableFloatStateOf(0f)
        compose.setContent { Plain(Color.White, Modifier.dissolve({ progress }, scale = 30.dp)) }
        fun left(value: Float): Int {
            progress = value
            compose.waitForIdle()
            val pixels = compose.pixels()
            return (0 until 200).sumOf { y -> (0 until 200).count { x -> !pixels[x, y].isCloseTo(Color.Green) } }
        }
        val steps = listOf(0f, 0.3f, 0.5f, 0.7f, 1f).map(::left)
        assertEquals(steps.sortedDescending(), steps)
        assertEquals(40_000, steps.first())
        assertTrue(steps[2] in 4_000..36_000, "${steps[2]}")
        assertEquals(0, steps.last())
    }

    @Test
    fun `a lens magnifies and leaves the rest alone`() {
        compose.setContent { Stripes(modifier) }
        val plain = stripes(Modifier)
        val lens = stripes(Modifier.lens({ Offset(100f, 100f) }, radius = 40.dp, zoom = 3f, refraction = 0f))
        // Stripes of 10 pixels become 30 pixels wide: from 100 to 115 it's the first half of one.
        assertEquals(1, (101..113).map { lens[it, 100] }.distinct().size)
        for (y in 0 until 30) for (x in 0 until 200) assertTrue(lens[x, y].isCloseTo(plain[x, y]))
    }

    @Test
    fun `blur gets stronger toward the edge`() {
        compose.setContent { Stripes(modifier) }
        val plain = stripes(Modifier)
        val blurred = stripes(Modifier.progressiveBlur(top = 80.dp, bottom = 40.dp, radius = 16.dp))
        fun contrast(y: Int) = (60 until 140).map { blurred[it, y].green }.let { it.max() - it.min() }
        assertTrue(contrast(2) < 0.5f, "${contrast(2)}")
        assertTrue(contrast(40) in contrast(2)..contrast(75))
        assertTrue(contrast(197) < 0.5f)
        for (x in 0 until 200) assertTrue(blurred[x, 120].isCloseTo(plain[x, 120]))
    }

    @Test
    fun `foil moves with the tilt`() {
        var tilt by mutableStateOf(Offset.Zero)
        var foil by mutableStateOf(Foil.Bands)
        compose.setContent { Plain(Color(0xFF303040), Modifier.holographic({ tilt }, foil)) }
        for (kind in Foil.entries) {
            foil = kind
            tilt = Offset.Zero
            compose.waitForIdle()
            val flat = compose.pixels()
            assertTrue((0 until 200).map { flat[it, it] }.distinct().size > 30, "$kind has colors")
            tilt = Offset(0.5f, -0.3f)
            compose.waitForIdle()
            assertTrue(compose.pixels() differencesTo flat > 20_000, "$kind moves")
        }
    }

    @Test
    fun `foil leaves gaps empty`() {
        compose.setContent { Plain(Color.Transparent, Modifier.holographic({ Offset.Zero }, strength = 1f)) }
        assertEquals(Color.Green, compose.pixels()[100, 100])
    }

    @Test
    fun `a drop makes waves that calm down`() {
        val water = WaterState()
        compose.mainClock.autoAdvance = false
        compose.setContent { Stripes(Modifier.water(water)) }
        compose.mainClock.advanceTimeByFrame()
        val calm = compose.pixels()
        compose.runOnIdle { water.drop(Offset(100f, 100f)) }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(400)
        assertTrue(compose.pixels() differencesTo calm > 1_000)
        compose.mainClock.advanceTimeBy(4_000)
        assertEquals(0, compose.pixels() differencesTo calm)
    }

    @Test
    fun `touches make waves and still reach a button`() {
        val water = WaterState()
        var clicks = 0
        compose.mainClock.autoAdvance = false
        compose.setContent { Stripes(Modifier.water(water).clickable(interactionSource = null, indication = null) { clicks++ }) }
        compose.mainClock.advanceTimeByFrame()
        val calm = compose.pixels()
        compose.onNodeWithTag("picture").performTouchInput { click(center) }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(400)
        assertEquals(1, clicks)
        assertTrue(compose.pixels() differencesTo calm > 1_000)
    }

    @Test
    fun `the last drops count`() {
        val water = WaterState()
        repeat(20) { water.drop(Offset(it.toFloat(), 0f)) }
        val values = water.values { 0f }
        assertEquals(WaterState.MaxDrops * 4, values.size)
        assertEquals(8f, values[0])
        assertEquals(19f, values[44])
    }

    @Test
    fun `an own shader gets its uniforms again when a state changes`() {
        var red by mutableFloatStateOf(1f)
        var compositions = 0
        val source = """
            uniform shader content;
            uniform float2 size;
            uniform float red;

            half4 main(float2 position) {
                return position.x < size.x / 2 ? half4(half(red), 0, 0, 1) : content.eval(position);
            }
        """
        compose.setContent {
            compositions++
            Plain(Color.White, Modifier.shaderEffect(source) { set("red", red) })
        }
        assertEquals(Color.Red, compose.pixels()[50, 50])
        assertEquals(Color.White, compose.pixels()[150, 50])
        val before = compositions
        red = 0f
        compose.waitForIdle()
        assertEquals(Color.Black, compose.pixels()[50, 50])
        assertEquals(before, compositions)
    }

    @Test
    fun `effects can be put on top of each other`() {
        compose.setContent { Stripes(modifier) }
        val one = stripes(Modifier.pixelate(25.dp))
        val two = stripes(Modifier.duotone(Color.Red, Color.Blue).pixelate(25.dp))
        assertNotEquals(0, one differencesTo two)
        assertTrue(two[60, 0].isCloseTo(Color.Red))
    }
}
