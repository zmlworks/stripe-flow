package com.zmlworks.stripeflow;

/**
 * Maps an illuminance reading to a window {@code screenBrightness} (0.01..1).
 * The base curve is a simple log10 map of {@code lux + 1} onto 0..1 between
 * 0 lx and {@link #LUX_REF} lx:
 * {@code log10(lux + 1) / log10(LUX_REF + 1)}.
 * That value is then multiplied by the user factor and clamped. This is not
 * the OS auto-brightness curve; 1× means this app's own curve.
 */
final class AmbientBrightness {
    private AmbientBrightness() {}

    static final float MULT_MIN = 0.5f, MULT_MAX = 3f, MULT_DEFAULT = 1f;
    static final float BRIGHT_MIN = 0.01f, BRIGHT_MAX = 1f;
    /** Lux at which the base curve reaches 1. */
    static final float LUX_REF = 10_000f;
    static final int SAMPLE_INTERVAL_US = 500_000;
    static final long SAMPLE_INTERVAL_MS = SAMPLE_INTERVAL_US / 1000L;
    /** Exponential smoothing weight on each 0.5 s sample. */
    static final float SMOOTH_ALPHA = 0.5f;

    static float base(float lux) {
        if (Float.isNaN(lux) || lux <= 0f) return 0f;
        double top = Math.log10(LUX_REF + 1.0);
        double t = Math.log10(lux + 1.0) / top;
        if (t < 0.0) t = 0.0;
        if (t > 1.0) t = 1.0;
        return (float) t;
    }

    static float windowBrightness(float lux, float multiplier) {
        float m = Prefs.clampF(multiplier, MULT_MIN, MULT_MAX);
        return Prefs.clampF(base(lux) * m, BRIGHT_MIN, BRIGHT_MAX);
    }

    /** First reading (NaN previous) is used as-is. Later readings are eased. */
    static float smooth(float previous, float lux) {
        if (Float.isNaN(lux) || lux < 0f) lux = 0f;
        if (Float.isNaN(previous)) return lux;
        return previous + SMOOTH_ALPHA * (lux - previous);
    }
}
