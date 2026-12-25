package io.github.halilozel1903.shadereffects

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The pattern that is pressed into the foil of [holographic]. */
public enum class Foil {
    /** Wide bands of color, like a hologram on a bank card. */
    Bands,

    /** Bands that are broken up into small facets that light up one by one. */
    Facets,

    /** Fine rays from the middle. */
    Rays,
}

/**
 * Covers the content with a shiny foil, like a rare trading card. The colors and the light move when the card is tilted.
 *
 * Dark parts of the content take on more of the colors than light ones.
 *
 * @param tilt how the card is held: from -1 to 1 to the right and down, and [Offset.Zero] for flat. Read while drawing.
 * [rememberDeviceTilt] follows the phone.
 * @param foil the pattern
 * @param strength how strong the colors are, from 0 to 1
 * @param scale the distance between two bands
 */
public fun Modifier.holographic(
    tilt: () -> Offset,
    foil: Foil = Foil.Facets,
    strength: Float = 0.6f,
    scale: Dp = 180.dp,
): Modifier = shaderEffect(Holographic) {
    set("tilt", tilt())
    set("foil", foil.ordinal.toFloat())
    set("strength", strength.coerceIn(0f, 1f))
    set("scale", scale.toPx())
    set("facet", 14.dp.toPx())
}

private const val Holographic = """
uniform shader content;
uniform float2 size;
uniform float2 tilt;
uniform float foil;
uniform float strength;
uniform float scale;
uniform float facet;

float hash(float2 cell) {
    float3 p = fract(float3(cell.xyx) * 0.1031);
    p += dot(p, p.yzx + 33.33);
    return fract((p.x + p.y) * p.z);
}

half3 rainbow(float t) {
    return half3(0.5 + 0.5 * cos(6.2831853 * (t + float3(0.0, 0.33, 0.67))));
}

half4 main(float2 position) {
    half4 color = content.eval(position);
    if (color.a == 0.0) return color;
    float2 middle = position - size * 0.5;
    float along = dot(position, normalize(float2(0.8, 0.6))) / scale;
    float turn = tilt.x * 0.9 + tilt.y * 0.7;
    float shine = 1.0;
    float t = along + turn;

    if (foil > 1.5) {
        float angle = atan(middle.y, middle.x);
        t = angle * 0.955 + length(middle) / scale * 0.35 + turn;
        float ray = 0.5 + 0.5 * cos(angle * 48.0);
        shine = 0.35 + 0.65 * pow(ray, 2.0) * (0.5 + 0.5 * cos(angle * 3.0 + turn * 9.0));
    } else if (foil > 0.5) {
        // Triangles: squares that are cut in two.
        float2 cell = floor(position / facet);
        float2 inside = fract(position / facet);
        float side = mod(cell.x + cell.y, 2.0) == 0.0 ? step(inside.x, inside.y) : step(1.0, inside.x + inside.y);
        float own = hash(cell + side * 57.0);
        t += (own - 0.5) * 0.45;
        // Each facet faces another way, so each one lights up at another tilt.
        float light = 0.5 + 0.5 * cos((own * 4.0 + along * 0.8 + turn * 2.2) * 6.2831853);
        shine = 0.30 + 0.45 * light + 0.75 * pow(light, 14.0);
    }

    half3 foilColor = rainbow(t) * half(shine);
    // Where the light of the room is reflected.
    float2 lamp = size * (0.5 + float2(-tilt.x, -tilt.y) * 0.55);
    float glare = exp(-pow(length(position - lamp) / (max(size.x, size.y) * 0.42), 2.0));

    half3 plain = color.rgb / color.a;
    half amount = half(strength * (0.45 + 0.75 * glare));
    // Screen, with more on the dark parts.
    half3 screened = 1.0 - (1.0 - plain) * (1.0 - foilColor * amount);
    half3 result = mix(plain, screened, 0.9) + half(glare * 0.16 * strength);
    return half4(clamp(result, half3(0.0), half3(1.0)) * color.a, color.a);
}
"""
