<p align="center">
  <img src="docs/banner.jpg" alt="A trading card with a fox under holographic foil, in front of a koi pond with ripples and balloons on an old TV" width="100%">
</p>

<p align="center">
  <a href="https://github.com/halilozel1903/compose-shader-effects/actions/workflows/ci.yml"><img src="https://github.com/halilozel1903/compose-shader-effects/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="https://jitpack.io/#halilozel1903/compose-shader-effects"><img src="https://jitpack.io/v/halilozel1903/compose-shader-effects.svg" alt="JitPack"></a>
  <img src="https://img.shields.io/badge/Kotlin-2.5-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.5">
  <img src="https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white" alt="minSdk 24">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.12-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="MIT License"></a>
</p>

**compose-shader-effects** puts AGSL shaders into Compose modifiers: holographic foil that shimmers when the phone is tilted, water that ripples under a finger, a drop of glass that magnifies, a blur that grows toward the edge, and six filters. You don't have to write a shader, but it takes one line to use your own.

```kotlin
val tilt by rememberDeviceTilt()

TradingCard(Modifier.clip(shape).holographic({ tilt }))
```

## Screenshots

CI captures these from the sample app on a Pixel 7 emulator. All pictures in it are drawn with Compose.

| Holographic foil | Water | Lens |
| :---: | :---: | :---: |
| <img src="docs/screenshots/phone-foil.png" alt="A trading card with a fox, covered with shimmering facets" width="260"> | <img src="docs/screenshots/phone-water.png" alt="A koi pond with rings of rain drops that bend the fish under them" width="260"> | <img src="docs/screenshots/phone-lens.png" alt="A drop of glass that magnifies the small print on a map" width="260"> |

| Progressive blur | Filters |
| :---: | :---: |
| <img src="docs/screenshots/phone-blur.png" alt="A list that gets blurry behind the title and the tabs" width="260"> | <img src="docs/screenshots/phone-filters.png" alt="Balloons on an old TV, and five other filters to choose from" width="260"> |

## The effects

| Modifier | What it does | Moves with |
| --- | --- | --- |
| `holographic` | Foil with bands, facets or rays that change color | the tilt that you pass |
| `water` | Waves that run outward and bend the content | touches, or `drop()` |
| `lens` | A drop of glass with a bright rim and a shadow | the position that you pass |
| `progressiveBlur` | A blur that gets stronger toward the top and bottom edge | |
| `dissolve` | Burns the content away with a glowing edge | the progress that you pass |
| `crt` | An old tube with lines, a curved screen and dark corners | time |
| `filmGrain` | The grain of old film | time |
| `duotone` | Two colors instead of all of them | the amount that you pass |
| `pixelate` | Large square pixels | the size that you pass |
| `chromaticAberration` | Red and blue drift apart toward the edges | the amount that you pass |

- **No recomposition.** Values that move are lambdas, read while drawing.
- **Quiet when nothing happens.** Water only draws while there are waves. Only `crt` and `filmGrain` run all the time, and both can stand still.
- **Can be combined.** `Modifier.crt().duotone(...)` makes a monochrome monitor.
- **Respects "Remove animations"** in the settings of the device.

## Installation

Add JitPack to `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

Then add the dependency:

```kotlin
dependencies {
    implementation("com.github.halilozel1903.compose-shader-effects:compose-shader-effects:1.0.0")
}
```

It needs `compileSdk` 37.2 or newer, like the Compose version it is built with.

### Android versions

Shaders need Android 13 (API 33). The library works from API 24, and shows the content without the effect on older versions. `dissolve` fades there instead. Check `isShaderEffectSupported` if you want to show something else.

## Usage

**Foil on a card**

```kotlin
val tilt by rememberDeviceTilt()

Card(
    Modifier
        .graphicsLayer {
            rotationY = tilt.x * 12f
            rotationX = -tilt.y * 12f
        }
        .clip(shape)
        .holographic({ tilt }, foil = Foil.Rays, strength = 0.7f)
)
```

**Water**

```kotlin
val water = rememberWaterState()

Image(painter, null, Modifier.water(water))

// Waves without a touch
Button(onClick = { water.drop(Offset(300f, 500f)) }) { Text("Drop") }
```

**A list behind a title**

```kotlin
Box {
    LazyColumn(Modifier.progressiveBlur(top = 120.dp, radius = 24.dp)) { ... }
    Title()
}
```

**A glass under the finger**

```kotlin
var finger by remember { mutableStateOf(Offset.Unspecified) }

Map(
    Modifier
        .pointerInput(Unit) { detectDragGestures(onDragEnd = { finger = Offset.Unspecified }) { change, _ -> finger = change.position } }
        .lens({ finger }, radius = 80.dp, zoom = 2f)
)
```

**Something that disappears**

```kotlin
val progress by animateFloatAsState(if (isDeleted) 1f else 0f, tween(900))

Note(Modifier.dissolve({ progress }))
```

**A shader of your own**

It gets the content and its size. Everything else comes from the block, which runs again when a state in it changes.

```kotlin
private const val Wobble = """
    uniform shader content;
    uniform float2 size;
    uniform float time;
    uniform float height;

    half4 main(float2 position) {
        return content.eval(position + float2(0, sin(position.x / size.x * 12 + time * 4) * height));
    }
"""

Text("Wobbly", Modifier.shaderEffect(Wobble) {
    set("time", time)
    set("height", 4.dp.toPx())
})
```

## Good to know

- The effects work on everything that Compose draws. Maps, videos and cameras in a `SurfaceView` are drawn by the system and stay as they are.
- What a shader draws is cut off at the edge of the content. Clip first and add the effect after it, so that the corners stay round: `Modifier.clip(shape).holographic(...)`.
- Touches still go to where things really are, not to where a lens or a wave shows them.
- `progressiveBlur` reads 50 pixels for each one. It's made for the edge of a screen, not for ten cards in a list.

## Sample app

The `sample` module is **Prism**, a small app with a tab for each kind of effect.

```bash
./gradlew :sample:installDebug
```

## License

MIT, see [LICENSE](LICENSE).
