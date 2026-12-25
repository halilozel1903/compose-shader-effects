package io.github.halilozel1903.shadereffects.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.shadereffects.progressiveBlur

private class Trail(val name: String, val length: String, val sky: Color, val haze: Color, val land: Color)

private val Trails = listOf(
    Trail("Heron Lake", "4 km, easy", Color(0xFF8FD3E8), Color(0xFFE6F3E6), Color(0xFF1F6F6B)),
    Trail("Copper Ridge", "11 km, steep", Color(0xFFF9A66C), Color(0xFFFFE3B3), Color(0xFF8A2F3C)),
    Trail("Lavender Hills", "7 km, easy", Color(0xFFB9A7F0), Color(0xFFFCE1EE), Color(0xFF5A3E9B)),
    Trail("Pine Hollow", "9 km, moderate", Color(0xFFBFE3A8), Color(0xFFF7F6D2), Color(0xFF2D6A3E)),
    Trail("Glacier Path", "14 km, hard", Color(0xFF6FB2F2), Color(0xFFEAF6FF), Color(0xFF27497F)),
    Trail("Sunset Mesa", "6 km, moderate", Color(0xFFE86A7A), Color(0xFFFFC98F), Color(0xFF5B2458)),
    Trail("Old Mill Loop", "3 km, easy", Color(0xFFF6D77A), Color(0xFFFFF6D8), Color(0xFF8A6A1F)),
    Trail("Night Harbor", "5 km, easy", Color(0xFF2E3C7E), Color(0xFF8E7CC3), Color(0xFF131B3F)),
)

/** A list that runs out of sight behind a title and the tabs. */
@Composable
fun BlurScreen() {
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(Modifier.fillMaxSize().background(Color(0xFFF6F1E7))) {
        LazyVerticalGrid(
            GridCells.Adaptive(320.dp),
            Modifier.fillMaxSize().progressiveBlur(top = top + 120.dp, bottom = bottom + TabsHeight + 60.dp, radius = 22.dp),
            // Starts a little way down, to have something behind the title.
            rememberLazyGridState(initialFirstVisibleItemIndex = 0, initialFirstVisibleItemScrollOffset = 330),
            PaddingValues(20.dp, top + 90.dp, 20.dp, bottom + TabsHeight + 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            items(Trails, key = { it.name }) { TrailCard(it) }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xB3F6F1E7), Color(0x00F6F1E7))))
                .padding(top = top),
        ) {
            Text(
                "Trails",
                Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
                color = Ink,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun TrailCard(trail: Trail) {
    Box(Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(26.dp))) {
        TrailPicture(listOf(trail.sky, trail.haze, trail.land), trail.name.length, Modifier.fillMaxSize())
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xB3000000))))
                .padding(start = 20.dp, end = 20.dp, top = 40.dp, bottom = 16.dp),
        ) {
            Text(trail.name, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(trail.length, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
