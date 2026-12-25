package io.github.halilozel1903.shadereffects

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Lays a drop of glass on the content. It magnifies what is under it, bends the light at its rim and casts a shadow.
 *
 * @param center where the lens is, in pixels. [Offset.Unspecified] takes it away. Read while drawing.
 * @param radius the radius of the lens
 * @param zoom how much larger things are in the middle
 * @param refraction how strongly the rim bends the light, from 0 to 1
 */
public fun Modifier.lens(
    center: () -> Offset,
    radius: Dp = 64.dp,
    zoom: Float = 1.6f,
    refraction: Float = 0.6f,
): Modifier = shaderEffect(Lens) {
    val place = center()
    set("center", if (place.isSpecified) place else Offset.Zero)
    set("radius", if (place.isSpecified) radius.toPx() else 0f)
    set("zoom", zoom.coerceAtLeast(0.1f))
    set("refraction", refraction.coerceIn(0f, 1f))
}

private const val Lens = """
uniform shader content;
uniform float2 size;
uniform float2 center;
uniform float radius;
uniform float zoom;
uniform float refraction;

half4 at(float2 position) {
    return content.eval(clamp(position, float2(0.5), size - 0.5));
}

half4 main(float2 position) {
    float2 away = position - center;
    float far = length(away);
    if (radius <= 0.0 || far > radius * 1.5) return content.eval(position);

    if (far > radius) {
        // The shadow falls down a little.
        half4 color = content.eval(position);
        float2 fall = away - float2(0.0, radius * 0.10);
        float shade = 1.0 - smoothstep(radius * 0.86, radius * 1.32, length(fall));
        return half4(color.rgb * half(1.0 - 0.38 * shade), color.a);
    }

    float d = far / radius;
    float2 direction = far > 0.0 ? away / far : float2(0.0);
    // Flat in the middle, and steeper and steeper toward the rim.
    float slope = pow(d, 5.0);
    float reach = far / zoom + slope * refraction * radius * 0.75;
    float split = slope * refraction * radius * 0.05;
    half4 green = at(center + direction * reach);
    half3 color = half3(at(center + direction * (reach - split)).r, green.g, at(center + direction * (reach + split)).b);

    // Light from the top left: bright on that side of the rim, and a weaker one across.
    float rim = smoothstep(0.86, 0.985, d);
    float facing = dot(direction, normalize(float2(-0.6, -0.8)));
    color += half(rim * (0.55 * pow(max(facing, 0.0), 2.0) + 0.28 * pow(max(-facing, 0.0), 3.0)));
    color *= half(1.0 - 0.10 * smoothstep(0.6, 1.0, d) * (1.0 - rim));
    half4 inside = half4(clamp(color, half3(0.0), half3(1.0)), max(green.a, half(rim * 0.4)));
    return mix(content.eval(position), inside, half(clamp(radius - far, 0.0, 1.0)));
}
"""
