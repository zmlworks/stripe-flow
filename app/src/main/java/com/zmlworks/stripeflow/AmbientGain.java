package com.zmlworks.stripeflow;

/**
 * Maps an illuminance reading to a contrast gain for the stripe field.
 * Gain 1 keeps the two colours as they are. Gain 0 fades the field to the
 * width-weighted average colour. Interpolation is logarithmic in lux,
 * spanning one decade below and above the pivot.
 */
final class AmbientGain {
    private AmbientGain() {}

    static final float GAIN_MIN = 0f, GAIN_MAX = 1f;
    static final float DARK_DEFAULT = 0.50f, BRIGHT_DEFAULT = 1f;
    static final float LUX_MIN = 1f, LUX_MAX = 10_000f, LUX_DEFAULT = 100f;
    /** Listener events slower than this are ignored (the sensor may fire faster). */
    static final int SAMPLE_INTERVAL_US = 500_000;
    static final long SAMPLE_INTERVAL_MS = SAMPLE_INTERVAL_US / 1000L;

    static float gain(float lux, float dark, float bright, float pivotLux) {
        dark = Prefs.clampF(dark, GAIN_MIN, GAIN_MAX);
        bright = Prefs.clampF(bright, GAIN_MIN, GAIN_MAX);
        float pivot = Prefs.clampF(pivotLux, LUX_MIN, LUX_MAX);
        if (Float.isNaN(lux) || lux <= 0f) return dark;
        float lo = pivot / 10f;
        float hi = pivot * 10f;
        if (lo < LUX_MIN) lo = LUX_MIN;
        if (hi > LUX_MAX) hi = LUX_MAX;
        if (hi <= lo) return lux < pivot ? dark : bright;
        float t;
        if (lux <= lo) t = 0f;
        else if (lux >= hi) t = 1f;
        else t = (float) ((Math.log(lux) - Math.log(lo)) / (Math.log(hi) - Math.log(lo)));
        return dark + (bright - dark) * t;
    }
}
