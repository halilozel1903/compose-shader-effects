package io.github.halilozel1903.shadereffects.sample

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.shadereffects.chromaticAberration
import io.github.halilozel1903.shadereffects.crt
import io.github.halilozel1903.shadereffects.dissolve
import io.github.halilozel1903.shadereffects.duotone
import io.github.halilozel1903.shadereffects.filmGrain
import io.github.halilozel1903.shadereffects.pixelate

/**
 * [apply] gets the place of the slider, from 0 to 1, and a scale that is less than 1 on the small pictures.
 * [preview] is the place of the slider for those.
 */
private enum class Filter(val title: String, val preview: Float, val apply: Modifier.(amount: () -> Float, scale: Float) -> Modifier) {
    Crt("Old TV", 1f, { amount, scale -> crt(curvature = amount(), line = 3.2.dp * scale) }),
    Duotone("Duotone", 1f, { amount, _ -> duotone(Color(0xFF2B1055), Color(0xFFFFC371), amount) }),
    Pixelate("Pixels", 0.5f, { amount, scale -> pixelate { 24.dp * amount() * scale } }),
    Aberration("Prism", 0.8f, { amount, scale -> chromaticAberration { 22.dp * amount() * scale } }),
    Grain("Grain", 0.35f, { amount, _ -> filmGrain({ amount() * 0.7f }) }),
    Dissolve("Dissolve", 0.45f, { amount, scale -> dissolve(amount, scale = 90.dp * scale) }),
}

@Composable
fun FiltersScreen() {
    var filter by rememberSaveable { mutableStateOf(Filter.Crt) }
    val slider = rememberSliderState(0.5f)
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 20.dp).padding(bottom = TabsHeight),
        Arrangement.SpaceEvenly,
        Alignment.CenterHorizontally,
    ) {
        BalloonsPicture(
            with(filter) { Modifier.weight(1f, fill = false).widthIn(max = 460.dp).aspectRatio(0.85f).clip(RoundedCornerShape(26.dp)).apply({ slider.value }, 1f) },
        )
        Row(Modifier.widthIn(max = 460.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(filter.title, Modifier.weight(0.3f), color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Slider(slider, { slider.value = it }, Modifier.weight(0.7f))
        }
        Column(Modifier.widthIn(max = 460.dp), Arrangement.spacedBy(10.dp)) {
            Filter.entries.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { item ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            val shape = RoundedCornerShape(16.dp)
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.35f)
                                    .clip(shape)
                                    .clickable(onClickLabel = item.title) { filter = item }
                                    .border(3.dp, if (item == filter) Accent else Color.Transparent, shape),
                            ) {
                                BalloonsPicture(with(item) { Modifier.fillMaxSize().apply({ item.preview }, 0.4f) })
                            }
                            Text(item.title, Modifier.padding(top = 4.dp), color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}
