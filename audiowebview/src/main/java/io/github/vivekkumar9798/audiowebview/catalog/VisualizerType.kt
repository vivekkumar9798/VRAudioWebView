package io.github.vivekkumar9798.audiowebview.catalog

import android.content.Context
import io.github.vivekkumar9798.audiowebview.base.AudioVisualizerView
import io.github.vivekkumar9798.audiowebview.visualizer.waveform.WaveLineVisualizer
import io.github.vivekkumar9798.audiowebview.visualizer.waveform.WaveBarsVisualizer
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

enum class VisualizerType(
    val displayName: String,
    val description: String,
    val category: Category,
    val usesBarCount: Boolean,
    private val factory: (Context) -> AudioVisualizerView,
) {
    WAVE_LINE(
        "Wave Line",
        VisualizerDescriptions.WAVE_LINE,
        Category.WAVEFORM,
        false,
        { WaveLineVisualizer(it) },
    ),
    WAVE_BARS(
        "Wave Bars",
        VisualizerDescriptions.WAVE_BARS,
        Category.WAVEFORM,
        true,
        { WaveBarsVisualizer(it) },
    ),
    DOT_WAVE(
        "Dot Wave",
        VisualizerDescriptions.DOT_WAVE,
        Category.WAVEFORM,
        true,
        { DotWaveVisualizer(it) },
    ),
    FILLED_WAVE(
        "Filled Wave",
        VisualizerDescriptions.FILLED_WAVE,
        Category.WAVEFORM,
        true,
        { FilledWaveVisualizer(it) },
    ),
    LAYERED_WAVE(
        "Layered Wave",
        VisualizerDescriptions.LAYERED_WAVE,
        Category.WAVEFORM,
        false,
        { LayeredWaveVisualizer(it) },
    ),
    LISSAJOUS(
        "Lissajous",
        VisualizerDescriptions.LISSAJOUS,
        Category.WAVEFORM,
        false,
        { LissajousVisualizer(it) },
    ),
    MIRROR_WAVE(
        "Mirror Wave",
        VisualizerDescriptions.MIRROR_WAVE,
        Category.WAVEFORM,
        true,
        { MirrorWaveVisualizer(it) },
    ),
    OSCILLOSCOPE(
        "Oscilloscope",
        VisualizerDescriptions.OSCILLOSCOPE,
        Category.WAVEFORM,
        false,
        { OscilloscopeVisualizer(it) },
    ),
    SMOOTH_WAVE(
        "Smooth Wave",
        VisualizerDescriptions.SMOOTH_WAVE,
        Category.WAVEFORM,
        true,
        { SmoothWaveVisualizer(it) },
    ),
    STEP_WAVE(
        "Step Wave",
        VisualizerDescriptions.STEP_WAVE,
        Category.WAVEFORM,
        true,
        { StepWaveVisualizer(it) },
    ),
    BAR(
        "Bar",
        VisualizerDescriptions.BAR,
        Category.BAR,
        true,
        { BarVisualizer(it) },
    ),
    BLOCK_BAR(
        "Block Bar",
        VisualizerDescriptions.BLOCK_BAR,
        Category.BAR,
        true,
        { BlockBarVisualizer(it) },
    ),
    CENTER_BAR(
        "Center Bar",
        VisualizerDescriptions.CENTER_BAR,
        Category.BAR,
        true,
        { CenterBarVisualizer(it) },
    ),
    EQUALIZER(
        "Equalizer",
        VisualizerDescriptions.EQUALIZER,
        Category.BAR,
        true,
        { EqualizerVisualizer(it) },
    ),
    GRADIENT_BAR(
        "Gradient Bar",
        VisualizerDescriptions.GRADIENT_BAR,
        Category.BAR,
        true,
        { GradientBarVisualizer(it) },
    ),
    HORIZONTAL_BAR(
        "Horizontal Bar",
        VisualizerDescriptions.HORIZONTAL_BAR,
        Category.BAR,
        true,
        { HorizontalBarVisualizer(it) },
    ),
    MIRROR_BAR(
        "Mirror Bar",
        VisualizerDescriptions.MIRROR_BAR,
        Category.BAR,
        true,
        { MirrorBarVisualizer(it) },
    ),
    PEAK_BAR(
        "Peak Bar",
        VisualizerDescriptions.PEAK_BAR,
        Category.BAR,
        true,
        { PeakBarVisualizer(it) },
    ),
    REFLECTION_BAR(
        "Reflection Bar",
        VisualizerDescriptions.REFLECTION_BAR,
        Category.BAR,
        true,
        { ReflectionBarVisualizer(it) },
    ),
    ROUNDED_BAR(
        "Rounded Bar",
        VisualizerDescriptions.ROUNDED_BAR,
        Category.BAR,
        true,
        { RoundedBarVisualizer(it) },
    ),
    THIN_LINE_SPECTRUM(
        "Thin Line Spectrum",
        VisualizerDescriptions.THIN_LINE_SPECTRUM,
        Category.BAR,
        true,
        { ThinLineSpectrumVisualizer(it) },
    ),
    DOT_MATRIX(
        "Dot Matrix",
        VisualizerDescriptions.DOT_MATRIX,
        Category.SPECTRUM,
        true,
        { DotMatrixVisualizer(it) },
    ),
    MOUNTAIN(
        "Mountain",
        VisualizerDescriptions.MOUNTAIN,
        Category.SPECTRUM,
        false,
        { MountainVisualizer(it) },
    ),
    RIDGELINE(
        "Ridgeline",
        VisualizerDescriptions.RIDGELINE,
        Category.SPECTRUM,
        true,
        { RidgelineVisualizer(it) },
    ),
    SPECTROGRAM(
        "Spectrogram",
        VisualizerDescriptions.SPECTROGRAM,
        Category.SPECTRUM,
        false,
        { SpectrogramVisualizer(it) },
    ),
    SPECTRUM_AREA(
        "Spectrum Area",
        VisualizerDescriptions.SPECTRUM_AREA,
        Category.SPECTRUM,
        true,
        { SpectrumAreaVisualizer(it) },
    ),
    SPECTRUM_DOTS(
        "Spectrum Dots",
        VisualizerDescriptions.SPECTRUM_DOTS,
        Category.SPECTRUM,
        true,
        { SpectrumDotsVisualizer(it) },
    ),
    SPECTRUM_LINE(
        "Spectrum Line",
        VisualizerDescriptions.SPECTRUM_LINE,
        Category.SPECTRUM,
        true,
        { SpectrumLineVisualizer(it) },
    ),
    BLOB(
        "Blob",
        VisualizerDescriptions.BLOB,
        Category.CIRCLE,
        false,
        { BlobVisualizer(it) },
    ),
    CIRCLE_BAR(
        "Circle Bar",
        VisualizerDescriptions.CIRCLE_BAR,
        Category.CIRCLE,
        true,
        { CircleBarVisualizer(it) },
    ),
    CIRCLE_DOTS(
        "Circle Dots",
        VisualizerDescriptions.CIRCLE_DOTS,
        Category.CIRCLE,
        true,
        { CircleDotsVisualizer(it) },
    ),
    CIRCLE_WAVE(
        "Circle Wave",
        VisualizerDescriptions.CIRCLE_WAVE,
        Category.CIRCLE,
        false,
        { CircleWaveVisualizer(it) },
    ),
    POLYGON(
        "Polygon",
        VisualizerDescriptions.POLYGON,
        Category.CIRCLE,
        false,
        { PolygonVisualizer(it) },
    ),
    PULSE_CIRCLE(
        "Pulse Circle",
        VisualizerDescriptions.PULSE_CIRCLE,
        Category.CIRCLE,
        false,
        { PulseCircleVisualizer(it) },
    ),
    RADIAL_SPECTRUM(
        "Radial Spectrum",
        VisualizerDescriptions.RADIAL_SPECTRUM,
        Category.CIRCLE,
        true,
        { RadialSpectrumVisualizer(it) },
    ),
    RINGS(
        "Rings",
        VisualizerDescriptions.RINGS,
        Category.CIRCLE,
        true,
        { RingsVisualizer(it) },
    ),
    RIPPLE(
        "Ripple",
        VisualizerDescriptions.RIPPLE,
        Category.CIRCLE,
        false,
        { RippleVisualizer(it) },
    ),
    SPIRAL(
        "Spiral",
        VisualizerDescriptions.SPIRAL,
        Category.CIRCLE,
        true,
        { SpiralVisualizer(it) },
    ),
    SUNBURST(
        "Sunburst",
        VisualizerDescriptions.SUNBURST,
        Category.CIRCLE,
        true,
        { SunburstVisualizer(it) },
    ),
    ARC_METER(
        "Arc Meter",
        VisualizerDescriptions.ARC_METER,
        Category.METER,
        false,
        { ArcMeterVisualizer(it) },
    ),
    BAND_METER(
        "Band Meter",
        VisualizerDescriptions.BAND_METER,
        Category.METER,
        false,
        { BandMeterVisualizer(it) },
    ),
    LEVEL_METER(
        "Level Meter",
        VisualizerDescriptions.LEVEL_METER,
        Category.METER,
        true,
        { LevelMeterVisualizer(it) },
    ),
    PEAK_HOLD_METER(
        "Peak Hold Meter",
        VisualizerDescriptions.PEAK_HOLD_METER,
        Category.METER,
        false,
        { PeakHoldMeterVisualizer(it) },
    ),
    VU_METER(
        "Vu Meter",
        VisualizerDescriptions.VU_METER,
        Category.METER,
        false,
        { VuMeterVisualizer(it) },
    ),
    BUBBLE(
        "Bubble",
        VisualizerDescriptions.BUBBLE,
        Category.PARTICLE,
        false,
        { BubbleVisualizer(it) },
    ),
    FIREWORK(
        "Firework",
        VisualizerDescriptions.FIREWORK,
        Category.PARTICLE,
        false,
        { FireworkVisualizer(it) },
    ),
    FOUNTAIN(
        "Fountain",
        VisualizerDescriptions.FOUNTAIN,
        Category.PARTICLE,
        false,
        { FountainVisualizer(it) },
    ),
    ORBIT(
        "Orbit",
        VisualizerDescriptions.ORBIT,
        Category.PARTICLE,
        true,
        { OrbitVisualizer(it) },
    ),
    STARFIELD(
        "Starfield",
        VisualizerDescriptions.STARFIELD,
        Category.PARTICLE,
        false,
        { StarfieldVisualizer(it) },
    ),
    HEARTBEAT(
        "Heartbeat",
        VisualizerDescriptions.HEARTBEAT,
        Category.CREATIVE,
        false,
        { HeartbeatVisualizer(it) },
    ),
    KALEIDOSCOPE(
        "Kaleidoscope",
        VisualizerDescriptions.KALEIDOSCOPE,
        Category.CREATIVE,
        false,
        { KaleidoscopeVisualizer(it) },
    ),
    RECORDER_BARS(
        "Recorder Bars",
        VisualizerDescriptions.RECORDER_BARS,
        Category.CREATIVE,
        false,
        { RecorderBarsVisualizer(it) },
    ),
    SINE_RIBBON(
        "Sine Ribbon",
        VisualizerDescriptions.SINE_RIBBON,
        Category.CREATIVE,
        false,
        { SineRibbonVisualizer(it) },
    ),
    TIMELINE_WAVE(
        "Timeline Wave",
        VisualizerDescriptions.TIMELINE_WAVE,
        Category.CREATIVE,
        false,
        { TimelineWaveVisualizer(it) },
    ),
    TUNNEL(
        "Tunnel",
        VisualizerDescriptions.TUNNEL,
        Category.CREATIVE,
        false,
        { TunnelVisualizer(it) },
    ),
    ;

    fun create(context: Context): AudioVisualizerView = factory(context)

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
