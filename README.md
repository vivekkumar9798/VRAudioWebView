# VRAudioWebView

[![JitPack](https://jitpack.io/v/vivekkumar9798/VRAudioWebView.svg)](https://jitpack.io/#vivekkumar9798/VRAudioWebView)
![API](https://img.shields.io/badge/API-24%2B-34C759)
![Kotlin](https://img.shields.io/badge/Kotlin-100%25-7F52FF)
[![License](https://img.shields.io/badge/License-MIT-007AFF)](LICENSE)

55 audio visualizer views for Android (API 24+, Kotlin), plus a demo gallery app.
Bars, waveforms, spectrums, circles, meters, particles and more, all driven by one
shared audio session, with speed, sensitivity, smoothing and preview controls.

## Demo

<table>
  <tr>
    <td align="center"><img src="docs/demo/gallery.gif" width="200"/><br/><sub><b>One play button per card</b></sub></td>
    <td align="center"><img src="docs/demo/categories.gif" width="200"/><br/><sub><b>Filter by category</b></sub></td>
    <td align="center"><img src="docs/demo/detail.gif" width="200"/><br/><sub><b>Detail and next/previous</b></sub></td>
    <td align="center"><img src="docs/demo/controls.gif" width="200"/><br/><sub><b>Speed, sensitivity, mirror</b></sub></td>
  </tr>
</table>

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/gallery.png" width="180"/><br/><sub><b>Waveform</b></sub></td>
    <td align="center"><img src="docs/screenshots/bars.png" width="180"/><br/><sub><b>Bars</b></sub></td>
    <td align="center"><img src="docs/screenshots/circle.png" width="180"/><br/><sub><b>Circle</b></sub></td>
    <td align="center"><img src="docs/screenshots/meter.png" width="180"/><br/><sub><b>Meter</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/particle.png" width="180"/><br/><sub><b>Particle</b></sub></td>
    <td align="center"><img src="docs/screenshots/creative.png" width="180"/><br/><sub><b>Creative</b></sub></td>
    <td align="center"><img src="docs/screenshots/detail.png" width="180"/><br/><sub><b>Detail screen</b></sub></td>
    <td></td>
  </tr>
</table>

Idle cards show a dimmed preview made from generated audio; the card you play reacts
to the real music and is marked Live.

## Installation

**Step 1.** Add JitPack to your repositories in `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

**Step 2.** Add the dependency:

```kotlin
dependencies {
    implementation("com.github.vivekkumar9798:VRAudioWebView:1.0.0")
}
```

The library declares `RECORD_AUDIO` and `MODIFY_AUDIO_SETTINGS`, which Android's
`Visualizer` needs. Ask for `RECORD_AUDIO` at runtime before calling `setPlayer`.

## Project layout

```
audiowebview/                          library module
  src/main/java/io/github/vivekkumar9798/audiowebview/
    base/        BaseVisualizer        attach, preview, controls, drawing helpers
    core/        AudioFrame            waveform, 64-band spectrum, level, bass/mid/treble, beats
                 SharedVisualizer      one audiofx Visualizer per audio session
                 SyntheticAudio        fake audio for previews
    catalog/     VisualizerType        enum of every visualizer, for pickers and galleries
    util/        VisualizerPermission  RECORD_AUDIO check
    visualizer/
      waveform/  bar/  spectrum/  circle/  meter/  particle/  creative/
  THIRD_PARTY_NOTICES.md

app/                                   demo
  src/main/java/com/vraudiowebview/
    audio/       DemoTonePlayer        generated music, no audio file needed
    ui/gallery/  GalleryActivity       grid, category chips, one play button per card
    ui/detail/   DetailActivity        big preview and every control
    ui/common/   Palettes, PreviewPlayback, Motion, ConstraintFill
```

## Usage

```xml
<io.github.vivekkumar9798.audiowebview.visualizer.circle.CircleBarVisualizer
    android:id="@+id/visualizer"
    android:layout_width="0dp"
    android:layout_height="200dp"
    app:avw_color="#6750A4"
    app:avw_secondaryColor="#FF8A65"
    app:avw_barCount="64"
    app:avw_speed="1.5"
    app:avw_sensitivity="1.2"
    app:layout_constraintStart_toStartOf="parent"
    app:layout_constraintEnd_toEndOf="parent"
    app:layout_constraintTop_toTopOf="parent" />
```

```kotlin
// RECORD_AUDIO must be granted first (VisualizerPermission.isGranted(context)).
binding.visualizer.setPlayer(mediaPlayer.audioSessionId)
// when playback ends
binding.visualizer.release()
```

Or create one from the catalog: `VisualizerType.CIRCLE_BAR.create(context)`.

## Controls

| Kotlin | XML | What it does |
|---|---|---|
| `setPlayer(sessionId)` / `release()` | | Listen to an audio session / stop and clear |
| `startPreview(seconds)` / `stopPreview()` | | Animate on generated audio, no permission needed, then hold the last frame |
| `pause()` / `resume()` / `isPaused` | | Freeze the drawing, audio keeps playing |
| `color`, `secondaryColor`, `setColors(main, accent)` | `avw_color`, `avw_secondaryColor` | Colors |
| `speed` (0.1..5) | `avw_speed` | Animation speed multiplier |
| `sensitivity` (0.1..5) | `avw_sensitivity` | Input gain for quiet audio |
| `smoothing` (0..1) | `avw_smoothing` | 0 snappy, 1 very smooth |
| `barCount` | `avw_barCount` | Bars, dots or points (types with `usesBarCount`) |
| `lineWidth` | `avw_lineWidth` | Stroke width for line types |
| `mirrored`, `flipped` | `avw_mirrored`, `avw_flipped` | Mirror left-right, flip upside down |
| `setOnBeatListener { }` | | Called on every detected beat |
| `setOnLevelChangeListener { v, level -> }` | | Loudness 0..1 every frame |
| `level`, `isListening`, `isPreviewing` | | Read current state |

Several views can watch the same audio session at the same time. A view detaches when it
leaves the window and attaches again when it comes back.

## All visualizers

| # | Class (`...audiowebview.visualizer.`) | Looks like |
|---|---|---|
| 1 | `waveform.LineVisualizer` | Continuous waveform line. |
| 2 | `waveform.LineBarVisualizer` | Vertical bars mirrored around the horizontal center line. |
| 3 | `waveform.DotWaveVisualizer` | Waveform drawn as dots that grow with loudness. |
| 4 | `waveform.FilledWaveVisualizer` | Waveform drawn as a filled area with an outline. |
| 5 | `waveform.LayeredWaveVisualizer` | Three waveform lines layered with different scales and colors. |
| 6 | `waveform.LissajousVisualizer` | X-Y plot of the waveform against a delayed copy of itself. |
| 7 | `waveform.MirrorWaveVisualizer` | Amplitude envelope mirrored above and below the center line. |
| 8 | `waveform.OscilloscopeVisualizer` | Glowing trace over an oscilloscope grid. |
| 9 | `waveform.SmoothWaveVisualizer` | Waveform smoothed into soft curves. |
| 10 | `waveform.StepWaveVisualizer` | Waveform as a stair-step line, like a sample-and-hold signal. |
| 11 | `bar.BarVisualizer` | Classic spectrum bars rising from the bottom. |
| 12 | `bar.BlockBarVisualizer` | LED style spectrum made of stacked blocks. |
| 13 | `bar.CenterBarVisualizer` | Spectrum bars growing up and down from the center line. |
| 14 | `bar.EqualizerVisualizer` | A few wide equalizer bars on rounded tracks. |
| 15 | `bar.GradientBarVisualizer` | Spectrum bars filled with a vertical gradient. |
| 16 | `bar.HorizontalBarVisualizer` | Spectrum as horizontal bars, bass at the top. |
| 17 | `bar.MirrorBarVisualizer` | Spectrum bars mirrored left and right, bass in the middle. |
| 18 | `bar.PeakBarVisualizer` | Spectrum bars with peak caps that fall slowly. |
| 19 | `bar.ReflectionBarVisualizer` | Spectrum bars with a faded reflection underneath. |
| 20 | `bar.RoundedBarVisualizer` | Spectrum bars with fully rounded ends. |
| 21 | `bar.ThinLineSpectrumVisualizer` | Dense spectrum of thin vertical lines. |
| 22 | `spectrum.DotMatrixVisualizer` | Grid of dots that light up with the spectrum. |
| 23 | `spectrum.MountainVisualizer` | Three layered filled spectrum shapes for a sense of depth. |
| 24 | `spectrum.RidgelineVisualizer` | Stacked spectrum lines from the recent past, like a mountain range. |
| 25 | `spectrum.SpectrogramVisualizer` | Scrolling heat map of the spectrum over time. |
| 26 | `spectrum.SpectrumAreaVisualizer` | Spectrum curve filled with a gradient that fades to the bottom. |
| 27 | `spectrum.SpectrumDotsVisualizer` | A floating dot per band with a faint stem. |
| 28 | `spectrum.SpectrumLineVisualizer` | Spectrum drawn as one smooth curve. |
| 29 | `circle.BlobVisualizer` | Soft organic blob that wobbles with the music. |
| 30 | `circle.CircleBarVisualizer` | Spectrum bars pointing outward around a circle. |
| 31 | `circle.CircleDotsVisualizer` | Three rings of dots that grow with their bands. |
| 32 | `circle.CircleWaveVisualizer` | Waveform wrapped around a circle. |
| 33 | `circle.PolygonVisualizer` | Rotating triangle, pentagon and heptagon scaled by bass, mid and treble. |
| 34 | `circle.PulseCircleVisualizer` | Circle that swells with loudness, ringed by the bass. |
| 35 | `circle.RadialSpectrumVisualizer` | Closed polar shape whose radius follows the spectrum. |
| 36 | `circle.RingsVisualizer` | Concentric rings, each driven by its own frequency range. |
| 37 | `circle.RippleVisualizer` | Rings ripple outward on every beat. |
| 38 | `circle.SpiralVisualizer` | Rotating spiral of dots sized by the spectrum. |
| 39 | `circle.SunburstVisualizer` | Pie-slice wedges whose length follows the spectrum. |
| 40 | `meter.ArcMeterVisualizer` | Gauge arc that fills with loudness, with the percentage in the middle. |
| 41 | `meter.BandMeterVisualizer` | Three labeled bars for bass, mid and treble. |
| 42 | `meter.LevelMeterVisualizer` | Horizontal LED level meter: green, then amber, then red. |
| 43 | `meter.PeakHoldMeterVisualizer` | Vertical level bar with a peak marker that holds, then falls. |
| 44 | `meter.VuMeterVisualizer` | Analog VU meter with a swinging needle. |
| 45 | `particle.BubbleVisualizer` | Bubbles rise from the bottom, bigger on bass. |
| 46 | `particle.FireworkVisualizer` | A burst of sparks explodes on every beat. |
| 47 | `particle.FountainVisualizer` | Particles spray up from the bottom, faster and denser when loud. |
| 48 | `particle.OrbitVisualizer` | Planets orbit the center, each sped up by its band. |
| 49 | `particle.StarfieldVisualizer` | Flying through stars, speeding up with the music. |
| 50 | `creative.HeartbeatVisualizer` | Scrolling heart-monitor line that spikes on every beat. |
| 51 | `creative.KaleidoscopeVisualizer` | Waveform mirrored into eight rotating wedges. |
| 52 | `creative.RecorderBarsVisualizer` | Chat-app style recording bars scrolling from the right. |
| 53 | `creative.SineRibbonVisualizer` | Several soft sine ribbons that swell with loudness. |
| 54 | `creative.TimelineWaveVisualizer` | Scrolling loudness history, like a voice memo waveform. |
| 55 | `creative.TunnelVisualizer` | Squares zoom toward you like a tunnel, faster when loud. |

## Credits

`BaseVisualizer`, `LineVisualizer` and `LineBarVisualizer` are based on Gautam Chibde's
Apache-2.0 audio visualizer. See [THIRD_PARTY_NOTICES.md](audiowebview/THIRD_PARTY_NOTICES.md).

## License

MIT, see [LICENSE](LICENSE). Parts noted above are Apache-2.0.
