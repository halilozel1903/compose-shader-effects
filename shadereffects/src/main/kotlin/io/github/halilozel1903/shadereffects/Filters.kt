package io.github.halilozel1903.shadereffects

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Shows the content in large square pixels.
 *
 * @param block the size of a pixel. Read while drawing, so it can be animated without recomposition.
 */
public fun Modifier.pixelate(block: () -> Dp): Modifier = shaderEffect(Pixelate) {
    set("block", block().toPx().coerceAtLeast(1f))
}

/**
 * Shows the content in large square pixels.
 *
 * @param block the size of a pixel
 */
public fun Modifier.pixelate(block: Dp = 8.dp): Modifier = pixelate { block }

private const val Pixelate = """
uniform shader content;
uniform float2 size;
uniform float block;

half4 main(float2 position) {
    float2 middle = (floor(position / block) + 0.5) * block;
    return content.eval(min(middle, size - 0.5));
}
"""

/**
 * Pulls the colors apart toward the edges, like a cheap lens does.
 *
 * @param amount how far red and blue are from their place in the corners. Read while drawing.
 */
public fun Modifier.chromaticAberration(amount: () -> Dp): Modifier = shaderEffect(ChromaticAberration) {
    set("amount", amount().toPx())
}

/**
 * Pulls the colors apart toward the edges, like a cheap lens does.
 *
 * @param amount how far red and blue are from their place in the corners
 */
public fun Modifier.chromaticAberration(amount: Dp = 6.dp): Modifier = chromaticAberration { amount }

private const val ChromaticAberration = """
uniform shader content;
uniform float2 size;
uniform float amount;

half4 main(float2 position) {
    float2 toEdge = (position / size - 0.5) * 2.0;
    float2 shift = toEdge * dot(toEdge, toEdge) * 0.5 * amount;
    half4 red = content.eval(clamp(position - shift, float2(0.5), size - 0.5));
    half4 green = content.eval(position);
    half4 blue = content.eval(clamp(position + shift, float2(0.5), size - 0.5));
    return half4(red.r, green.g, blue.b, max(green.a, max(red.a, blue.a)));
}
"""

/**
 * Paints the content with two colors, by how light it is.
 *
 * @param dark the color of the shadows
 * @param light the color of the highlights
 * @param amount how much of it is mixed in, from 0 to 1. Read while drawing.
 */
public fun Modifier.duotone(dark: Color, light: Color, amount: () -> Float = { 1f }): Modifier = shaderEffect(Duotone) {
    set("dark", dark)
    set("light", light)
    set("amount", amount().coerceIn(0f, 1f))
}

private const val Duotone = """
uniform shader content;
uniform float2 size;
layout(color) uniform half4 dark;
layout(color) uniform half4 light;
uniform float amount;

half4 main(float2 position) {
    half4 color = content.eval(position);
    if (color.a == 0.0) return color;
    half3 plain = color.rgb / color.a;
    half lightness = dot(plain, half3(0.299, 0.587, 0.114));
    half3 toned = mix(dark.rgb, light.rgb, smoothstep(0.05, 0.95, lightness));
    return half4(mix(plain, toned, amount) * color.a, color.a);
}
"""

/**
 * Puts the moving grain of old film over the content.
 *
 * @param strength how strong the grain is, from 0 to 1. Read while drawing.
 * @param grain the size of a grain
 * @param isMoving whether the grain changes 12 times a second, or stays
 */
public fun Modifier.filmGrain(
    strength: () -> Float = { 0.25f },
    grain: Dp = 1.dp,
    isMoving: Boolean = true,
): Modifier = shaderEffect(FilmGrain) {
    set("strength", strength().coerceIn(0f, 1f))
    set("grain", grain.toPx().coerceAtLeast(1f))
    set("frame", if (isMoving) (time * 12f).toInt() % 64f else 0f)
}

private const val FilmGrain = """
uniform shader content;
uniform float2 size;
uniform float strength;
uniform float grain;
uniform float frame;

float noise(float2 cell) {
    float3 p = fract(float3(cell.xyx) * 0.1031);
    p += dot(p, p.yzx + 33.33);
    return fract((p.x + p.y) * p.z);
}

half4 main(float2 position) {
    half4 color = content.eval(position);
    float speck = noise(floor(position / grain) + frame * float2(37.0, 17.0)) - 0.5;
    // Film shows its grain in the middle tones, not in black and white.
    half lightness = dot(color.rgb, half3(0.299, 0.587, 0.114));
    half visible = 0.35 + 0.65 * (1.0 - abs(lightness * 2.0 - 1.0));
    return half4(clamp(color.rgb + half(speck * strength) * visible * color.a, half3(0.0), half3(color.a)), color.a);
}
"""

/**
 * Shows the content on an old tube: curved, with lines, a mask of red, green and blue, and dark corners.
 *
 * @param curvature how much the screen is bent, from 0 to 1
 * @param line the height of a line
 * @param isFlickering whether a bright band runs down the screen
 */
public fun Modifier.crt(curvature: Float = 0.5f, line: Dp = 2.dp, isFlickering: Boolean = true): Modifier = shaderEffect(Crt) {
    set("curvature", curvature.coerceIn(0f, 1f))
    set("line", line.toPx().coerceAtLeast(2f))
    set("band", if (isFlickering) (time / 6f) % 1f else -1f)
}

private const val Crt = """
uniform shader content;
uniform float2 size;
uniform float curvature;
uniform float line;
uniform float band;

half4 main(float2 position) {
    float2 p = (position / size - 0.5) * 2.0;
    p *= 1.0 + curvature * 0.16 * p.yx * p.yx;
    float2 inside = 1.0 - abs(p);
    float2 at = (p * 0.5 + 0.5) * size;
    // The glass ends softly, over two pixels.
    float edge = clamp(min(inside.x * size.x, inside.y * size.y) * 0.25, 0.0, 1.0);
    if (edge <= 0.0) return half4(0.0, 0.0, 0.0, 1.0);

    float shift = line * 0.35;
    half3 color = half3(content.eval(at - float2(shift, 0.0)).r, content.eval(at).g, content.eval(at + float2(shift, 0.0)).b);
    float beam = 0.5 + 0.5 * cos(at.y / line * 6.2831853);
    color *= half(0.72 + 0.38 * beam);
    float column = mod(floor(position.x / max(1.0, line * 0.34)), 3.0);
    half3 mask = half3(column == 0.0 ? 1.12 : 0.9, column == 1.0 ? 1.12 : 0.9, column == 2.0 ? 1.12 : 0.9);
    color = color * mask + color * color * 0.18;
    if (band >= 0.0) {
        float away = fract(at.y / size.y - band);
        color += color * half(0.16 * smoothstep(0.88, 1.0, away));
    }
    float corner = inside.x * inside.y;
    color *= half(clamp(0.35 + 0.65 * pow(clamp(corner * 6.0, 0.0, 1.0), 0.45), 0.0, 1.0));
    return half4(clamp(color, half3(0.0), half3(1.0)) * half(edge), 1.0);
}
"""
