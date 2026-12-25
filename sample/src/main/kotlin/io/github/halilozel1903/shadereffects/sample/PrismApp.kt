package io.github.halilozel1903.shadereffects.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class Tab { Foil, Blur, Water, Lens, Filters }

val Ink = Color(0xFF12101F)
val Accent = Color(0xFFFFC94D)

@Composable
fun PrismApp(start: Tab = Tab.Foil, onShown: (Tab) -> Unit = {}) {
    var tab by rememberSaveable { mutableStateOf(start) }
    MaterialTheme(darkColorScheme(primary = Accent, onPrimary = Ink, background = Ink, surface = Ink)) {
        Box(Modifier.fillMaxSize().background(Ink)) {
            when (tab) {
                Tab.Foil -> FoilScreen()
                Tab.Blur -> BlurScreen()
                Tab.Water -> WaterScreen()
                Tab.Lens -> LensScreen()
                Tab.Filters -> FiltersScreen()
            }
            Tabs(tab, { tab = it }, Modifier.align(Alignment.BottomCenter))
        }
    }
    LaunchedEffect(tab) { onShown(tab) }
}

@Composable
private fun Tabs(selected: Tab, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .widthIn(max = 460.dp)
            .shadow(16.dp, CircleShape)
            .background(Color(0xFF2A2640), CircleShape)
            .padding(5.dp),
        Arrangement.SpaceBetween,
    ) {
        Tab.entries.forEach { tab ->
            val isSelected = tab == selected
            Box(
                Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(if (isSelected) Accent else Color.Transparent)
                    .selectable(isSelected, role = Role.Tab) { onSelect(tab) }
                    .padding(vertical = 13.dp),
                Alignment.Center,
            ) {
                Text(
                    tab.name,
                    color = if (isSelected) Ink else Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}

/** The room that the tabs take up at the bottom. */
val TabsHeight = 80.dp
