package io.github.vivekkumar9798.audiowebview.catalog

import android.content.Context
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.waveform.LineVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.waveform.LineBarVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.waveform.DotWaveVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.waveform.FilledWaveVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.waveform.LayeredWaveVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.waveform.LissajousVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.waveform.MirrorWaveVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.waveform.OscilloscopeVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.waveform.SmoothWaveVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.waveform.StepWaveVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.bar.BarVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.bar.BlockBarVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.bar.CenterBarVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.bar.EqualizerVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.bar.GradientBarVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.bar.HorizontalBarVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.bar.MirrorBarVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.bar.PeakBarVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.bar.ReflectionBarVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.bar.RoundedBarVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.bar.ThinLineSpectrumVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.spectrum.DotMatrixVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.spectrum.MountainVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.spectrum.RidgelineVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.spectrum.SpectrogramVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.spectrum.SpectrumAreaVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.spectrum.SpectrumDotsVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.spectrum.SpectrumLineVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.circle.BlobVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.circle.CircleBarVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.circle.CircleDotsVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.circle.CircleWaveVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.circle.PolygonVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.circle.PulseCircleVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.circle.RadialSpectrumVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.circle.RingsVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.circle.RippleVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.circle.SpiralVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.circle.SunburstVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.meter.ArcMeterVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.meter.BandMeterVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.meter.LevelMeterVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.meter.PeakHoldMeterVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.meter.VuMeterVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.particle.BubbleVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.particle.FireworkVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.particle.FountainVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.particle.OrbitVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.particle.StarfieldVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.creative.HeartbeatVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.creative.KaleidoscopeVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.creative.RecorderBarsVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.creative.SineRibbonVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.creative.TimelineWaveVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.creative.TunnelVisualizer

/**
 * Every visualizer in the library, for pickers and galleries.
 * Example: `VisualizerType.CIRCLE_BAR.create(context).setPlayer(sessionId)`.
 *
 * [usesBarCount] tells whether the type reacts to `barCount` / `avw_barCount`.
 */
enum class VisualizerType(
    val displayName: String,
    val description: String,
    val category: Category,
    val usesBarCount: Boolean,
    private val factory: (Context) -> BaseVisualizer,
) {
    LINE(
        "Line",
        "Continuous waveform line.",
        Category.WAVEFORM,
        false,
        { LineVisualizer(it) },
    ),
    LINE_BAR(
        "Line Bar",
        "Vertical bars mirrored around the horizontal center line.",
        Category.WAVEFORM,
        false,
        { LineBarVisualizer(it) },
    ),
    DOT_WAVE(
        "Dot Wave",
        "Waveform drawn as dots that grow with loudness.",
        Category.WAVEFORM,
        true,
        { DotWaveVisualizer(it) },
    ),
    FILLED_WAVE(
        "Filled Wave",
        "Waveform drawn as a filled area with an outline.",
        Category.WAVEFORM,
        true,
        { FilledWaveVisualizer(it) },
    ),
    LAYERED_WAVE(
        "Layered Wave",
        "Three waveform lines layered with different scales and colors.",
        Category.WAVEFORM,
        false,
        { LayeredWaveVisualizer(it) },
    ),
    LISSAJOUS(
        "Lissajous",
        "X-Y plot of the waveform against a delayed copy of itself.",
        Category.WAVEFORM,
        false,
        { LissajousVisualizer(it) },
    ),
    MIRROR_WAVE(
        "Mirror Wave",
        "Amplitude envelope mirrored above and below the center line.",
        Category.WAVEFORM,
        true,
        { MirrorWaveVisualizer(it) },
    ),
    OSCILLOSCOPE(
        "Oscilloscope",
        "Glowing trace over an oscilloscope grid.",
        Category.WAVEFORM,
        false,
        { OscilloscopeVisualizer(it) },
    ),
    SMOOTH_WAVE(
        "Smooth Wave",
        "Waveform smoothed into soft curves.",
        Category.WAVEFORM,
        true,
        { SmoothWaveVisualizer(it) },
    ),
    STEP_WAVE(
        "Step Wave",
        "Waveform as a stair-step line, like a sample-and-hold signal.",
        Category.WAVEFORM,
        true,
        { StepWaveVisualizer(it) },
    ),
    BAR(
        "Bar",
        "Classic spectrum bars rising from the bottom.",
        Category.BAR,
        true,
        { BarVisualizer(it) },
    ),
    BLOCK_BAR(
        "Block Bar",
        "LED style spectrum made of stacked blocks.",
        Category.BAR,
        true,
        { BlockBarVisualizer(it) },
    ),
    CENTER_BAR(
        "Center Bar",
        "Spectrum bars growing up and down from the center line.",
        Category.BAR,
        true,
        { CenterBarVisualizer(it) },
    ),
    EQUALIZER(
        "Equalizer",
        "A few wide equalizer bars on rounded tracks.",
        Category.BAR,
        true,
        { EqualizerVisualizer(it) },
    ),
    GRADIENT_BAR(
        "Gradient Bar",
        "Spectrum bars filled with a vertical gradient.",
        Category.BAR,
        true,
        { GradientBarVisualizer(it) },
    ),
    HORIZONTAL_BAR(
        "Horizontal Bar",
        "Spectrum as horizontal bars, bass at the top.",
        Category.BAR,
        true,
        { HorizontalBarVisualizer(it) },
    ),
    MIRROR_BAR(
        "Mirror Bar",
        "Spectrum bars mirrored left and right, bass in the middle.",
        Category.BAR,
        true,
        { MirrorBarVisualizer(it) },
    ),
    PEAK_BAR(
        "Peak Bar",
        "Spectrum bars with peak caps that fall slowly.",
        Category.BAR,
        true,
        { PeakBarVisualizer(it) },
    ),
    REFLECTION_BAR(
        "Reflection Bar",
        "Spectrum bars with a faded reflection underneath.",
        Category.BAR,
        true,
        { ReflectionBarVisualizer(it) },
    ),
    ROUNDED_BAR(
        "Rounded Bar",
        "Spectrum bars with fully rounded ends.",
        Category.BAR,
        true,
        { RoundedBarVisualizer(it) },
    ),
    THIN_LINE_SPECTRUM(
        "Thin Line Spectrum",
        "Dense spectrum of thin vertical lines.",
        Category.BAR,
        true,
        { ThinLineSpectrumVisualizer(it) },
    ),
    DOT_MATRIX(
        "Dot Matrix",
        "Grid of dots that light up with the spectrum.",
        Category.SPECTRUM,
        true,
        { DotMatrixVisualizer(it) },
    ),
    MOUNTAIN(
        "Mountain",
        "Three layered filled spectrum shapes for a sense of depth.",
        Category.SPECTRUM,
        false,
        { MountainVisualizer(it) },
    ),
    RIDGELINE(
        "Ridgeline",
        "Stacked spectrum lines from the recent past, like a mountain range.",
        Category.SPECTRUM,
        true,
        { RidgelineVisualizer(it) },
    ),
    SPECTROGRAM(
        "Spectrogram",
        "Scrolling heat map of the spectrum over time.",
        Category.SPECTRUM,
        false,
        { SpectrogramVisualizer(it) },
    ),
    SPECTRUM_AREA(
        "Spectrum Area",
        "Spectrum curve filled with a gradient that fades to the bottom.",
        Category.SPECTRUM,
        true,
        { SpectrumAreaVisualizer(it) },
    ),
    SPECTRUM_DOTS(
        "Spectrum Dots",
        "A floating dot per band with a faint stem.",
        Category.SPECTRUM,
        true,
        { SpectrumDotsVisualizer(it) },
    ),
    SPECTRUM_LINE(
        "Spectrum Line",
        "Spectrum drawn as one smooth curve.",
        Category.SPECTRUM,
        true,
        { SpectrumLineVisualizer(it) },
    ),
    BLOB(
        "Blob",
        "Soft organic blob that wobbles with the music.",
        Category.CIRCLE,
        false,
        { BlobVisualizer(it) },
    ),
    CIRCLE_BAR(
        "Circle Bar",
        "Spectrum bars pointing outward around a circle.",
        Category.CIRCLE,
        true,
        { CircleBarVisualizer(it) },
    ),
    CIRCLE_DOTS(
        "Circle Dots",
        "Three rings of dots that grow with their bands.",
        Category.CIRCLE,
        true,
        { CircleDotsVisualizer(it) },
    ),
    CIRCLE_WAVE(
        "Circle Wave",
        "Waveform wrapped around a circle.",
        Category.CIRCLE,
        false,
        { CircleWaveVisualizer(it) },
    ),
    POLYGON(
        "Polygon",
        "Rotating triangle, pentagon and heptagon scaled by bass, mid and treble.",
        Category.CIRCLE,
        false,
        { PolygonVisualizer(it) },
    ),
    PULSE_CIRCLE(
        "Pulse Circle",
        "Circle that swells with loudness, ringed by the bass.",
        Category.CIRCLE,
        false,
        { PulseCircleVisualizer(it) },
    ),
    RADIAL_SPECTRUM(
        "Radial Spectrum",
        "Closed polar shape whose radius follows the spectrum.",
        Category.CIRCLE,
        true,
        { RadialSpectrumVisualizer(it) },
    ),
    RINGS(
        "Rings",
        "Concentric rings, each driven by its own frequency range.",
        Category.CIRCLE,
        true,
        { RingsVisualizer(it) },
    ),
    RIPPLE(
        "Ripple",
        "Rings ripple outward on every beat.",
        Category.CIRCLE,
        false,
        { RippleVisualizer(it) },
    ),
    SPIRAL(
        "Spiral",
        "Rotating spiral of dots sized by the spectrum.",
        Category.CIRCLE,
        true,
        { SpiralVisualizer(it) },
    ),
    SUNBURST(
        "Sunburst",
        "Pie-slice wedges whose length follows the spectrum.",
        Category.CIRCLE,
        true,
        { SunburstVisualizer(it) },
    ),
    ARC_METER(
        "Arc Meter",
        "Gauge arc that fills with loudness, with the percentage in the middle.",
        Category.METER,
        false,
        { ArcMeterVisualizer(it) },
    ),
    BAND_METER(
        "Band Meter",
        "Three labeled bars for bass, mid and treble.",
        Category.METER,
        false,
        { BandMeterVisualizer(it) },
    ),
    LEVEL_METER(
        "Level Meter",
        "Horizontal LED level meter: green, then amber, then red.",
        Category.METER,
        true,
        { LevelMeterVisualizer(it) },
    ),
    PEAK_HOLD_METER(
        "Peak Hold Meter",
        "Vertical level bar with a peak marker that holds, then falls.",
        Category.METER,
        false,
        { PeakHoldMeterVisualizer(it) },
    ),
    VU_METER(
        "Vu Meter",
        "Analog VU meter with a swinging needle.",
        Category.METER,
        false,
        { VuMeterVisualizer(it) },
    ),
    BUBBLE(
        "Bubble",
        "Bubbles rise from the bottom, bigger on bass.",
        Category.PARTICLE,
        false,
        { BubbleVisualizer(it) },
    ),
    FIREWORK(
        "Firework",
        "A burst of sparks explodes on every beat.",
        Category.PARTICLE,
        false,
        { FireworkVisualizer(it) },
    ),
    FOUNTAIN(
        "Fountain",
        "Particles spray up from the bottom, faster and denser when loud.",
        Category.PARTICLE,
        false,
        { FountainVisualizer(it) },
    ),
    ORBIT(
        "Orbit",
        "Planets orbit the center, each sped up by its band.",
        Category.PARTICLE,
        true,
        { OrbitVisualizer(it) },
    ),
    STARFIELD(
        "Starfield",
        "Flying through stars, speeding up with the music.",
        Category.PARTICLE,
        false,
        { StarfieldVisualizer(it) },
    ),
    HEARTBEAT(
        "Heartbeat",
        "Scrolling heart-monitor line that spikes on every beat.",
        Category.CREATIVE,
        false,
        { HeartbeatVisualizer(it) },
    ),
    KALEIDOSCOPE(
        "Kaleidoscope",
        "Waveform mirrored into eight rotating wedges.",
        Category.CREATIVE,
        false,
        { KaleidoscopeVisualizer(it) },
    ),
    RECORDER_BARS(
        "Recorder Bars",
        "Chat-app style recording bars scrolling from the right.",
        Category.CREATIVE,
        false,
        { RecorderBarsVisualizer(it) },
    ),
    SINE_RIBBON(
        "Sine Ribbon",
        "Several soft sine ribbons that swell with loudness.",
        Category.CREATIVE,
        false,
        { SineRibbonVisualizer(it) },
    ),
    TIMELINE_WAVE(
        "Timeline Wave",
        "Scrolling loudness history, like a voice memo waveform.",
        Category.CREATIVE,
        false,
        { TimelineWaveVisualizer(it) },
    ),
    TUNNEL(
        "Tunnel",
        "Squares zoom toward you like a tunnel, faster when loud.",
        Category.CREATIVE,
        false,
        { TunnelVisualizer(it) },
    ),
    ;

    fun create(context: Context): BaseVisualizer = factory(context)

    enum class Category(val displayName: String) {
        WAVEFORM("Waveform"),
        BAR("Bars"),
        SPECTRUM("Spectrum"),
        CIRCLE("Circle"),
        METER("Meter"),
        PARTICLE("Particle"),
        CREATIVE("Creative"),
    }
}
