package io.github.halilozel1903.shadereffects.sample

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.halilozel1903.shadereffects.Foil
import io.github.halilozel1903.shadereffects.holographic
import io.github.halilozel1903.shadereffects.isShaderEffectSupported
import io.github.halilozel1903.shadereffects.rememberDeviceTilt
import kotlinx.coroutines.launch

/** A card that can be tilted with a finger or by moving the phone. */
@Composable
fun FoilScreen() {
    var foil by rememberSaveable { mutableStateOf(Foil.Facets) }
    val device by rememberDeviceTilt()
    val finger = remember { Animatable(Rest, Offset.VectorConverter) }
    val scope = rememberCoroutineScope()
    val tilt = {
        val sum = finger.value + device
        Offset(sum.x.coerceIn(-1f, 1f), sum.y.coerceIn(-1f, 1f))
    }
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp).padding(bottom = TabsHeight),
        Arrangement.SpaceEvenly,
        Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .weight(1f, fill = false)
                .widthIn(max = 380.dp)
                .aspectRatio(0.70f)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = { scope.launch { finger.animateTo(Rest, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) } },
                        onDragCancel = { scope.launch { finger.animateTo(Rest) } },
                    ) { change, _ ->
                        val place = Offset(change.position.x / size.width * 2f - 1f, change.position.y / size.height * 2f - 1f)
                        scope.launch { finger.animateTo(Offset(place.x.coerceIn(-1f, 1f), place.y.coerceIn(-1f, 1f)), spring(stiffness = Spring.StiffnessMedium)) }
                    }
                }
                .graphicsLayer {
                    val value = tilt()
                    rotationY = value.x * 16f
                    rotationX = -value.y * 16f
                    cameraDistance = 14f
                    shadowElevation = 28.dp.toPx()
                    shape = CardShape
                },
        ) {
            FoxCard(Modifier.clip(CardShape).holographic(tilt, foil))
        }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Foil.entries.forEach { FilterChip(it == foil, { foil = it }, { Text(it.name) }) }
        }
        Text(
            if (isShaderEffectSupported) "Drag the card, or tilt the phone" else "The foil needs Android 13",
            Modifier.padding(top = 6.dp),
            color = Color.White.copy(alpha = 0.6f),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** Held a little to the side, so that the foil shows. */
private val Rest = Offset(0.28f, -0.22f)
private val CardShape = RoundedCornerShape(22.dp)

@Composable
private fun FoxCard(modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF3A3166), Color(0xFF1C1838))))
            .padding(14.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text("Moonlit Fox", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            Text("No. 07", color = Accent, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
        FoxPicture(
            Modifier
                .padding(vertical = 12.dp)
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .border(2.dp, Accent.copy(alpha = 0.8f), RoundedCornerShape(12.dp)),
        )
        Text(
            "It hunts by ear, and hears a mouse under half a meter of snow.",
            Modifier.fillMaxWidth().padding(horizontal = 6.dp),
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center,
        )
    }
}
