package io.github.halilozel1903.shadereffects

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Burns the content away in the shape of clouds, with a glowing edge. Below Android 13 the content fades instead.
 *
 * @param progress from 0, where everything is there, to 1, where nothing is left. Read while drawing.
 * @param glow the color of the edge
 * @param scale the size of the clouds
 */
public fun Modifier.dissolve(
    progress: () -> Float,
    glow: Color = Color(0xFFFF8A2B),
    scale: Dp = 72.dp,
): Modifier = if (isShaderEffectSupported) {
    shaderEffect(Dissolve) {
        set("progress", progress().coerceIn(0f, 1f))
        set("glow", glow)
        set("scale", scale.toPx())
    }
} else {
    graphicsLayer { alpha = 1f - progress().coerceIn(0f, 1f) }
}

private const val Dissolve = """
uniform shader content;
uniform float2 size;
uniform float progress;
uniform float scale;
layout(color) uniform half4 glow;

float hash(float2 cell) {
    float3 p = fract(float3(cell.xyx) * 0.1031);
    p += dot(p, p.yzx + 33.33);
    return fract((p.x + p.y) * p.z);
}

float noise(float2 p) {
    float2 cell = floor(p);
    float2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(
        mix(hash(cell), hash(cell + float2(1.0, 0.0)), f.x),
        mix(hash(cell + float2(0.0, 1.0)), hash(cell + float2(1.0, 1.0)), f.x),
        f.y
    );
}

half4 main(float2 position) {
    half4 color = content.eval(position);
    if (progress <= 0.0) return color;
    if (progress >= 1.0) return half4(0.0);
    float2 p = position / scale;
    float cloud = noise(p) * 0.55 + noise(p * 2.1 + 7.0) * 0.28 + noise(p * 4.3 + 19.0) * 0.17;
    // The clouds lie between 0.1 and 0.9. The edge starts outside of that on both sides.
    float left = cloud - mix(0.02, 1.0, progress);
    if (left <= 0.0) return half4(0.0);
    float edge = 1.0 - smoothstep(0.0, 0.085, left);
    half3 burning = mix(glow.rgb, half3(1.0, 0.95, 0.8), half(smoothstep(0.55, 1.0, edge)));
    half3 lit = mix(color.rgb, burning * color.a, half(edge));
    half shown = half(smoothstep(0.0, 0.012, left));
    return half4(lit * shown, color.a * shown);
}
"""
