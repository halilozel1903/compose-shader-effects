package io.github.halilozel1903.shadereffects.sample

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        // scripts/screenshots.sh opens a tab directly and waits for the log line.
        val start = Tab.entries.find { it.name.equals(intent.getStringExtra("scene"), ignoreCase = true) } ?: Tab.Foil
        setContent {
            PrismApp(start, onShown = { Log.i("SampleScene", "SCENE_READY ${it.name.lowercase()}") })
        }
    }
}
