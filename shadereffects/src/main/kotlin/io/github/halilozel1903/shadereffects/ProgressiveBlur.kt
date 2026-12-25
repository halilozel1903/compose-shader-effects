package io.github.halilozel1903.shadereffects

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Blurs the content toward the top and the bottom edge, more and more the closer it gets. A list then runs softly out of
 * sight behind a title or a bar, instead of being cut off.
 *
 * Put it on what scrolls, and draw the bar over it.
 *
 * @param top the height of the blurred part at the top
 * @param bottom the height of the blurred part at the bottom
 * @param radius how strong the blur is right at the edge
 */
public fun Modifier.progressiveBlur(top: Dp = 0.dp, bottom: Dp = 0.dp, radius: Dp = 24.dp): Modifier =
    shaderEffect(BlurPasses) {
        set("edges", top.toPx(), bottom.toPx())
        set("radius", radius.toPx())
    }

/** First from side to side, then up and down, which looks the same as all directions at once and is much faster. */
private val BlurPasses = listOf(blurPass("float2(1.0, 0.0)"), blurPass("float2(0.0, 1.0)"))

private fun blurPass(direction: String) = """
uniform shader content;
uniform float2 size;
uniform float2 edges;
uniform float radius;

float strength(float y) {
    float top = edges.x > 0.0 ? 1.0 - y / edges.x : 0.0;
    float bottom = edges.y > 0.0 ? 1.0 - (size.y - y) / edges.y : 0.0;
    float amount = clamp(max(top, bottom), 0.0, 1.0);
    return amount * amount * (3.0 - 2.0 * amount);
}

half4 main(float2 position) {
    float reach = radius * strength(position.y);
    if (reach < 0.5) return content.eval(position);
    half4 sum = half4(0.0);
    float weights = 0.0;
    for (int i = -12; i <= 12; i++) {
        float part = float(i) / 12.0;
        float weight = exp(-4.5 * part * part);
        sum += content.eval(clamp(position + $direction * part * reach, float2(0.5), size - 0.5)) * half(weight);
        weights += weight;
    }
    return sum / half(weights);
}
"""
