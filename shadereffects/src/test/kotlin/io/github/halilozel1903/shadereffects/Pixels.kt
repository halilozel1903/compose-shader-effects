package io.github.halilozel1903.shadereffects

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/** Black and white stripes, 10 pixels wide, on a square of 200 pixels. */
@Composable
fun Stripes(modifier: Modifier = Modifier) = Box(Modifier.testTag("picture").background(Color.Green)) {
    Canvas(Modifier.requiredSize(200.dp).then(modifier)) {
        drawRect(Color.White)
        for (x in 0 until 200 step 20) drawRect(Color.Black, Offset(x.toFloat(), 0f), Size(10f, size.height))
    }
}

/** One color on the same square. */
@Composable
fun Plain(color: Color, modifier: Modifier = Modifier) = Box(Modifier.testTag("picture").background(Color.Green)) {
    Box(Modifier.requiredSize(200.dp).then(modifier).background(color))
}

fun ComposeContentTestRule.pixels(): PixelMap = onNodeWithTag("picture").captureToImage().toPixelMap()

/** How many pixels are not the same. */
infix fun PixelMap.differencesTo(other: PixelMap): Int = (0 until height).sumOf { y -> (0 until width).count { x -> !this[x, y].isCloseTo(other[x, y]) } }

fun Color.isCloseTo(other: Color, tolerance: Float = 0.02f): Boolean =
    abs(red - other.red) <= tolerance && abs(green - other.green) <= tolerance && abs(blue - other.blue) <= tolerance
