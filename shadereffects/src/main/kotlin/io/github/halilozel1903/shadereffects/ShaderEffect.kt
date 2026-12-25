package io.github.halilozel1903.shadereffects

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidatePlacement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Whether the device can run shader effects, which takes Android 13 (API 33).
 *
 * On older versions the effects do nothing, unless their documentation says otherwise.
 */
public val isShaderEffectSupported: Boolean
    @ChecksSdkIntAtLeast(api = Build.VERSION_CODES.TIRAMISU)
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/** Hands values to the uniforms of an AGSL shader. Lengths in dp have to be converted with the functions of [Density]. */
public interface ShaderUniforms : Density {
    /** The size of the content in pixels. */
    public val size: Size

    /**
     * The seconds since it was read first. Reading it draws the effect again in every frame, unless animations are turned
     * off on the device. Then it stays at 0.
     */
    public val time: Float

    /** Sets a `uniform float`, `float2`, `float3` or `float4`, or an array of them. */
    public fun set(name: String, vararg values: Float)

    /** Sets a `uniform float2`. */
    public fun set(name: String, value: Offset)

    /** Sets a `layout(color) uniform half4`. */
    public fun set(name: String, value: Color)
}

/**
 * Draws the content through a shader of your own, written in AGSL.
 *
 * The shader gets the content as `uniform shader content`, and its size in pixels as `uniform float2 size`. It has to
 * declare both.
 *
 * ```
 * val Mirror = """
 *     uniform shader content;
 *     uniform float2 size;
 *
 *     half4 main(float2 position) {
 *         return content.eval(float2(size.x - position.x, position.y));
 *     }
 * """
 *
 * Image(painter, null, Modifier.shaderEffect(Mirror))
 * ```
 *
 * [uniforms] runs again when a state that it reads changes, without recomposition. Below Android 13 the content is
 * drawn as it is.
 *
 * @param source the shader
 * @param uniforms sets the other uniforms
 */
public fun Modifier.shaderEffect(source: String, uniforms: ShaderUniforms.() -> Unit = {}): Modifier =
    shaderEffect(listOf(source), uniforms)

/** Runs several shaders, each on the result of the one before. All of them get the same uniforms. */
internal fun Modifier.shaderEffect(sources: List<String>, uniforms: ShaderUniforms.() -> Unit): Modifier =
    if (isShaderEffectSupported) this then ShaderEffectElement(sources, uniforms) else this

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private data class ShaderEffectElement(
    private val sources: List<String>,
    private val uniforms: ShaderUniforms.() -> Unit,
) : ModifierNodeElement<ShaderEffectNode>() {
    override fun create() = ShaderEffectNode(sources, uniforms)

    override fun update(node: ShaderEffectNode) = node.update(sources, uniforms)

    override fun InspectorInfo.inspectableProperties() {
        name = "shaderEffect"
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal class ShaderEffectNode(
    private var sources: List<String>,
    private var uniforms: ShaderUniforms.() -> Unit,
) : Modifier.Node(), LayoutModifierNode {
    private var shaders = sources.map(::RuntimeShader)
    private var time by mutableFloatStateOf(0f)
    private var ticker: Job? = null
    private var readsTime = false

    override val shouldAutoInvalidate: Boolean get() = false

    private val layer: GraphicsLayerScope.() -> Unit = {
        readsTime = false
        renderEffect = if (size.minDimension > 0f) createEffect().asComposeRenderEffect() else null
        if (readsTime) startTime() else stopTime()
    }

    fun update(sources: List<String>, uniforms: ShaderUniforms.() -> Unit) {
        if (this.sources != sources) shaders = sources.map(::RuntimeShader)
        this.sources = sources
        this.uniforms = uniforms
        invalidatePlacement()
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0, layerBlock = layer)
        }
    }

    override fun onDetach() {
        ticker = null
        time = 0f
    }

    // The effect keeps a copy of the uniforms, so a new one is needed for every change.
    private fun GraphicsLayerScope.createEffect(): RenderEffect = shaders
        .map { shader ->
            shader.setFloatUniform("size", size.width, size.height)
            Uniforms(shader, size, this).uniforms()
            RenderEffect.createRuntimeShaderEffect(shader, "content")
        }
        .reduce { inner, outer -> RenderEffect.createChainEffect(outer, inner) }

    /** Counts the frames, for as long as somebody wants to know. */
    private fun startTime() {
        if (ticker != null || !isAttached) return
        ticker = coroutineScope.launch {
            // Animations are turned off in the settings of the device, so the time stands still.
            if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) return@launch
            var last = withFrameNanos { it }
            while (isActive) {
                withFrameNanos { now ->
                    time += (now - last) / 1_000_000_000f
                    last = now
                }
            }
        }
    }

    private fun stopTime() {
        ticker?.cancel()
        ticker = null
    }

    private inner class Uniforms(
        private val shader: RuntimeShader,
        override val size: Size,
        density: Density,
    ) : ShaderUniforms, Density by density {
        override val time: Float
            get() {
                readsTime = true
                return this@ShaderEffectNode.time
            }

        override fun set(name: String, vararg values: Float) = shader.setFloatUniform(name, values)

        override fun set(name: String, value: Offset) = shader.setFloatUniform(name, value.x, value.y)

        override fun set(name: String, value: Color) = shader.setColorUniform(name, value.toArgb())
    }
}
