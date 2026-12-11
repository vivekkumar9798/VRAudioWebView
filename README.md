<div align="center">

<img src="docs/banner.svg" alt="VRAudioWebView" width="100%"/>

<br/>

[![JitPack](https://img.shields.io/jitpack/version/com.github.vivekkumar9798/VRAudioWebView?style=for-the-badge&label=JitPack&color=6750A4)](https://jitpack.io/#vivekkumar9798/VRAudioWebView)
![API](https://img.shields.io/badge/API-24%2B-34C759?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-100%25-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
[![License](https://img.shields.io/badge/License-MIT-007AFF?style=for-the-badge)](LICENSE)
[![Stars](https://img.shields.io/github/stars/vivekkumar9798/VRAudioWebView?style=for-the-badge&color=FF9500)](https://github.com/vivekkumar9798/VRAudioWebView/stargazers)

**55 beautiful audio visualizers for Android, in one tiny library.**<br/>
Bars · waveforms · spectrums · circles · meters · particles · live and preview modes · one line to attach

[Showcase](#-showcase) ·
[Installation](#-installation) ·
[Quick start](#-quick-start) ·
[Controls](#-controls) ·
[Recipes](#-recipes) ·
[All 55 styles](#-all-55-styles)

</div>

<br/>

## ✨ Showcase

<table>
  <tr>
    <td align="center"><img src="docs/demo/gallery.gif" width="190"/><br/><sub><b>One play button per card</b></sub></td>
    <td align="center"><img src="docs/demo/categories.gif" width="190"/><br/><sub><b>Filter by category</b></sub></td>
    <td align="center"><img src="docs/demo/detail.gif" width="190"/><br/><sub><b>Detail with slide animation</b></sub></td>
    <td align="center"><img src="docs/demo/controls.gif" width="190"/><br/><sub><b>Speed, sensitivity, mirror</b></sub></td>
  </tr>
</table>

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/gallery.png" width="140"/><br/><sub>🌊 Waveform</sub></td>
    <td align="center"><img src="docs/screenshots/bars.png" width="140"/><br/><sub>📊 Bars</sub></td>
    <td align="center"><img src="docs/screenshots/circle.png" width="140"/><br/><sub>⭕ Circle</sub></td>
    <td align="center"><img src="docs/screenshots/meter.png" width="140"/><br/><sub>🎚️ Meter</sub></td>
    <td align="center"><img src="docs/screenshots/particle.png" width="140"/><br/><sub>✨ Particle</sub></td>
    <td align="center"><img src="docs/screenshots/creative.png" width="140"/><br/><sub>🎨 Creative</sub></td>
  </tr>
</table>

## 🚀 Features

<table>
  <tr>
    <td width="50%" valign="top">

**🎵 55 styles, 7 families**
- Waveforms, spectrum bars, LED blocks, spectrograms
- Circular bars, blobs, ripples, spirals, polygons
- VU, arc, level and peak-hold meters
- Fountains, starfields, fireworks, bubbles, orbits

**👀 Live and preview**
- `setPlayer(sessionId)` to react to real audio
- `startPreview()` shows the look with no audio and no permission
- Beat detection, bass / mid / treble, smoothed level

  </td>
    <td width="50%" valign="top">

**🎛️ Full control**
- Colors and gradients, bar count, line width
- Speed, sensitivity and smoothing
- Mirror, flip, pause and resume
- Beat and level listeners for your own UI

**🛡️ Production ready**
- Many views can share one audio session safely
- Releases itself when it leaves the screen, comes back when it returns
- XML attributes for everything, Kotlin and Java friendly
- Tiny: only depends on AndroidX Core

  </td>
  </tr>
</table>

### Why not just `android.media.audiofx.Visualizer`?

| | Plain `Visualizer` | **VRAudioWebView** |
|---|:---:|:---:|
| Ready-made drawing | ❌ | ✅ 55 styles |
| Several views on one audio session | ❌ the last one wins | ✅ |
| Log-scaled 64-band spectrum, smoothing, peaks | ❌ | ✅ |
| Beat detection | ❌ | ✅ |
| Preview without audio or permission | ❌ | ✅ |
| Auto release when the view leaves the screen | ❌ | ✅ |

## 📦 Installation

**Step 1.** Add JitPack to your repositories:

<details open>
<summary><b>Kotlin DSL</b> (<code>settings.gradle.kts</code>)</summary>

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

</details>

<details>
<summary><b>Groovy</b> (<code>settings.gradle</code>)</summary>

```groovy
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```

</details>

**Step 2.** Add the dependency:

```kotlin
dependencies {
    implementation("com.github.vivekkumar9798:VRAudioWebView:1.0.1")
}
```

> The library declares `RECORD_AUDIO` and `MODIFY_AUDIO_SETTINGS`, which Android's `Visualizer` needs.
> Ask for `RECORD_AUDIO` at runtime before calling `setPlayer`.

## ⚡ Quick start

**1. Add a view**

```xml
<io.github.vivekkumar9798.audiowebview.visualizer.circle.CircleBarVisualizer
    android:id="@+id/visualizer"
    android:layout_width="0dp"
    android:layout_height="220dp"
    app:avw_color="#6750A4"
    app:avw_secondaryColor="#FF8A65"
    app:avw_barCount="64"
    app:layout_constraintStart_toStartOf="parent"
    app:layout_constraintEnd_toEndOf="parent"
    app:layout_constraintTop_toTopOf="parent" />
```

**2. Attach it to your player**

```kotlin
if (VisualizerPermission.isGranted(this)) {
    binding.visualizer.setPlayer(mediaPlayer.audioSessionId)
}

// when playback ends
binding.visualizer.release()
```

`setPlayer` returns `false` when `RECORD_AUDIO` is missing or the device will not share the
audio session. Fall back to `startPreview()` so the view never stays blank.

That's it. 🎉

## 🎧 Controls

| Kotlin | XML | What it does |
|---|---|---|
| `setPlayer(sessionId)` / `release()` | | Listen to an audio session / stop and clear |
| `startPreview(seconds)` / `stopPreview()` | | Animate on generated audio, then hold the last frame |
| `pause()` / `resume()` / `isPaused` | | Freeze the drawing while audio keeps playing |
| `color`, `secondaryColor`, `setColors(main, accent)` | `avw_color`, `avw_secondaryColor` | Colors and gradients |
| `speed` (0.1..5) | `avw_speed` | Animation speed multiplier |
| `sensitivity` (0.1..5) | `avw_sensitivity` | Input gain, so quiet audio still moves |
| `smoothing` (0..1) | `avw_smoothing` | 0 snappy, 1 very smooth |
| `barCount` | `avw_barCount` | Bars, dots or points |
| `lineWidth` | `avw_lineWidth` | Stroke width for line styles |
| `mirrored`, `flipped` | `avw_mirrored`, `avw_flipped` | Mirror left-right, flip upside down |
| `setOnBeatListener { }` | | Called on every detected beat |
| `setOnLevelChangeListener { v, level -> }` | | Loudness 0..1 every frame |
| `level`, `isListening`, `isPreviewing` | | Read the current state |

## 🍳 Recipes

<details open>
<summary><b>🎙️ Voice recorder bars</b></summary>

```kotlin
val bars = RecorderBarsVisualizer(context).apply {
    setColors(Color.parseColor("#25D366"))
    sensitivity = 1.5f
}
bars.setPlayer(mediaPlayer.audioSessionId)
```

</details>

<details>
<summary><b>🔐 Ask for permission, including "Don't allow" twice</b></summary>

```kotlin
private val askAudio = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
    when {
        granted -> startLive()
        shouldShowRequestPermissionRationale(VisualizerPermission.PERMISSION) ->
            toast("Live visualizers need audio access")
        else -> openAppSettings() // blocked: Android will not show the dialog again
    }
}

fun play() {
    if (VisualizerPermission.isGranted(this)) startLive()
    else askAudio.launch(VisualizerPermission.PERMISSION)
}

fun startLive() {
    player.start()
    if (!binding.visualizer.setPlayer(player.audioSessionId)) {
        binding.visualizer.startPreview()
    }
}
```

The sample app's `PreviewPlayback` does all of this, with a short explanation before asking again.

</details>

<details>
<summary><b>🖼️ Show the style before the user grants permission</b></summary>

```kotlin
binding.visualizer.startPreview()          // no audio, no permission needed
// later, once RECORD_AUDIO is granted and music plays:
binding.visualizer.setPlayer(player.audioSessionId)
```

</details>

<details>
<summary><b>💓 Pulse your own UI on the beat</b></summary>

```kotlin
binding.visualizer.setOnBeatListener {
    binding.cover.animate().scaleX(1.06f).scaleY(1.06f).setDuration(90)
        .withEndAction { binding.cover.animate().scaleX(1f).scaleY(1f).setDuration(160) }
}
binding.visualizer.setOnLevelChangeListener { _, level ->
    binding.glow.alpha = 0.3f + level * 0.7f
}
```

</details>

<details>
<summary><b>🧭 Let the user pick a style</b></summary>

```kotlin
val names = VisualizerType.entries.map { it.displayName }
// on pick:
val view = VisualizerType.entries[index].create(context)
container.addView(view)
view.setPlayer(player.audioSessionId)
```

</details>

<details>
<summary><b>🐢 Calm, slow motion look</b></summary>

```xml
app:avw_speed="0.5"
app:avw_smoothing="0.9"
```

</details>

## 📚 All 55 styles

Every class lives in `io.github.vivekkumar9798.audiowebview.visualizer.<family>`. Tap a family to open it.

<details>
<summary><b>🌊 Waveform</b> (10) &nbsp;<code>visualizer.waveform</code></summary>

| # | Name | Class | Looks like |
|---|---|---|---|
| 1 | **Line** | `LineVisualizer` | Continuous waveform line. |
| 2 | **Line Bar** | `LineBarVisualizer` | Vertical bars mirrored around the horizontal center line. |
| 3 | **Dot Wave** | `DotWaveVisualizer` | Waveform drawn as dots that grow with loudness. |
| 4 | **Filled Wave** | `FilledWaveVisualizer` | Waveform drawn as a filled area with an outline. |
| 5 | **Layered Wave** | `LayeredWaveVisualizer` | Three waveform lines layered with different scales and colors. |
| 6 | **Lissajous** | `LissajousVisualizer` | X-Y plot of the waveform against a delayed copy of itself. |
| 7 | **Mirror Wave** | `MirrorWaveVisualizer` | Amplitude envelope mirrored above and below the center line. |
| 8 | **Oscilloscope** | `OscilloscopeVisualizer` | Glowing trace over an oscilloscope grid. |
| 9 | **Smooth Wave** | `SmoothWaveVisualizer` | Waveform smoothed into soft curves. |
| 10 | **Step Wave** | `StepWaveVisualizer` | Waveform as a stair-step line, like a sample-and-hold signal. |

</details>

<details>
<summary><b>📊 Bars</b> (11) &nbsp;<code>visualizer.bar</code></summary>

| # | Name | Class | Looks like |
|---|---|---|---|
| 11 | **Bar** | `BarVisualizer` | Classic spectrum bars rising from the bottom. |
| 12 | **Block Bar** | `BlockBarVisualizer` | LED style spectrum made of stacked blocks. |
| 13 | **Center Bar** | `CenterBarVisualizer` | Spectrum bars growing up and down from the center line. |
| 14 | **Equalizer** | `EqualizerVisualizer` | A few wide equalizer bars on rounded tracks. |
| 15 | **Gradient Bar** | `GradientBarVisualizer` | Spectrum bars filled with a vertical gradient. |
| 16 | **Horizontal Bar** | `HorizontalBarVisualizer` | Spectrum as horizontal bars, bass at the top. |
| 17 | **Mirror Bar** | `MirrorBarVisualizer` | Spectrum bars mirrored left and right, bass in the middle. |
| 18 | **Peak Bar** | `PeakBarVisualizer` | Spectrum bars with peak caps that fall slowly. |
| 19 | **Reflection Bar** | `ReflectionBarVisualizer` | Spectrum bars with a faded reflection underneath. |
| 20 | **Rounded Bar** | `RoundedBarVisualizer` | Spectrum bars with fully rounded ends. |
| 21 | **Thin Line Spectrum** | `ThinLineSpectrumVisualizer` | Dense spectrum of thin vertical lines. |

</details>

<details>
<summary><b>🌈 Spectrum</b> (7) &nbsp;<code>visualizer.spectrum</code></summary>

| # | Name | Class | Looks like |
|---|---|---|---|
| 22 | **Dot Matrix** | `DotMatrixVisualizer` | Grid of dots that light up with the spectrum. |
| 23 | **Mountain** | `MountainVisualizer` | Three layered filled spectrum shapes for a sense of depth. |
| 24 | **Ridgeline** | `RidgelineVisualizer` | Stacked spectrum lines from the recent past, like a mountain range. |
| 25 | **Spectrogram** | `SpectrogramVisualizer` | Scrolling heat map of the spectrum over time. |
| 26 | **Spectrum Area** | `SpectrumAreaVisualizer` | Spectrum curve filled with a gradient that fades to the bottom. |
| 27 | **Spectrum Dots** | `SpectrumDotsVisualizer` | A floating dot per band with a faint stem. |
| 28 | **Spectrum Line** | `SpectrumLineVisualizer` | Spectrum drawn as one smooth curve. |

</details>

<details>
<summary><b>⭕ Circle</b> (11) &nbsp;<code>visualizer.circle</code></summary>

| # | Name | Class | Looks like |
|---|---|---|---|
| 29 | **Blob** | `BlobVisualizer` | Soft organic blob that wobbles with the music. |
| 30 | **Circle Bar** | `CircleBarVisualizer` | Spectrum bars pointing outward around a circle. |
| 31 | **Circle Dots** | `CircleDotsVisualizer` | Three rings of dots that grow with their bands. |
| 32 | **Circle Wave** | `CircleWaveVisualizer` | Waveform wrapped around a circle. |
| 33 | **Polygon** | `PolygonVisualizer` | Rotating triangle, pentagon and heptagon scaled by bass, mid and treble. |
| 34 | **Pulse Circle** | `PulseCircleVisualizer` | Circle that swells with loudness, ringed by the bass. |
| 35 | **Radial Spectrum** | `RadialSpectrumVisualizer` | Closed polar shape whose radius follows the spectrum. |
| 36 | **Rings** | `RingsVisualizer` | Concentric rings, each driven by its own frequency range. |
| 37 | **Ripple** | `RippleVisualizer` | Rings ripple outward on every beat. |
| 38 | **Spiral** | `SpiralVisualizer` | Rotating spiral of dots sized by the spectrum. |
| 39 | **Sunburst** | `SunburstVisualizer` | Pie-slice wedges whose length follows the spectrum. |

</details>

<details>
<summary><b>🎚️ Meter</b> (5) &nbsp;<code>visualizer.meter</code></summary>

| # | Name | Class | Looks like |
|---|---|---|---|
| 40 | **Arc Meter** | `ArcMeterVisualizer` | Gauge arc that fills with loudness, with the percentage in the middle. |
| 41 | **Band Meter** | `BandMeterVisualizer` | Three labeled bars for bass, mid and treble. |
| 42 | **Level Meter** | `LevelMeterVisualizer` | Horizontal LED level meter: green, then amber, then red. |
| 43 | **Peak Hold Meter** | `PeakHoldMeterVisualizer` | Vertical level bar with a peak marker that holds, then falls. |
| 44 | **Vu Meter** | `VuMeterVisualizer` | Analog VU meter with a swinging needle. |

</details>

<details>
<summary><b>✨ Particle</b> (5) &nbsp;<code>visualizer.particle</code></summary>

| # | Name | Class | Looks like |
|---|---|---|---|
| 45 | **Bubble** | `BubbleVisualizer` | Bubbles rise from the bottom, bigger on bass. |
| 46 | **Firework** | `FireworkVisualizer` | A burst of sparks explodes on every beat. |
| 47 | **Fountain** | `FountainVisualizer` | Particles spray up from the bottom, faster and denser when loud. |
| 48 | **Orbit** | `OrbitVisualizer` | Planets orbit the center, each sped up by its band. |
| 49 | **Starfield** | `StarfieldVisualizer` | Flying through stars, speeding up with the music. |

</details>

<details>
<summary><b>🎨 Creative</b> (6) &nbsp;<code>visualizer.creative</code></summary>

| # | Name | Class | Looks like |
|---|---|---|---|
| 50 | **Heartbeat** | `HeartbeatVisualizer` | Scrolling heart-monitor line that spikes on every beat. |
| 51 | **Kaleidoscope** | `KaleidoscopeVisualizer` | Waveform mirrored into eight rotating wedges. |
| 52 | **Recorder Bars** | `RecorderBarsVisualizer` | Chat-app style recording bars scrolling from the right. |
| 53 | **Sine Ribbon** | `SineRibbonVisualizer` | Several soft sine ribbons that swell with loudness. |
| 54 | **Timeline Wave** | `TimelineWaveVisualizer` | Scrolling loudness history, like a voice memo waveform. |
| 55 | **Tunnel** | `TunnelVisualizer` | Squares zoom toward you like a tunnel, faster when loud. |

</details>

## 📱 Sample app

The `app` module is a full gallery: every style as a card with its own play button,
category chips, a now-playing bar, and a detail screen with every control.
It plays generated music, so it needs no audio files.

```bash
./gradlew :app:installDebug
```

<details>
<summary><b>🗂️ Project structure</b></summary>

```
audiowebview/                          library module
  base/        BaseVisualizer          attach, preview, controls, drawing helpers
  core/        AudioFrame              waveform, 64-band spectrum, level, beats
               SharedVisualizer        one audiofx Visualizer per audio session
               SyntheticAudio          generated audio for previews
  catalog/     VisualizerType          enum of every style
  util/        VisualizerPermission    RECORD_AUDIO check
  visualizer/  waveform/ bar/ spectrum/ circle/ meter/ particle/ creative/

app/                                   sample gallery
  audio/       DemoTonePlayer
  ui/gallery/  GalleryActivity, VisualizerAdapter
  ui/detail/   DetailActivity
  ui/common/   Palettes, PreviewPlayback, Motion, ConstraintFill
```

</details>

## 🙏 Credits

`BaseVisualizer`, `LineVisualizer` and `LineBarVisualizer` are based on Gautam Chibde's
Apache-2.0 audio visualizer. See [THIRD_PARTY_NOTICES.md](audiowebview/THIRD_PARTY_NOTICES.md).

## 📄 License

MIT, see [LICENSE](LICENSE). Parts noted above are Apache-2.0.

<div align="center">
<br/>

**If VRAudioWebView made your app look better, please give it a ⭐**

</div>
