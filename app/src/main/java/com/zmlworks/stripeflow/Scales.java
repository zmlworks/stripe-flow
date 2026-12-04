package com.zmlworks.stripeflow;

/**
 * Slider maps between a 0..STEPS progress and a setting. Speed uses a square
 * curve (0..300 px/s), rotation and hue rate a cube (0..90 °/s, 0..36 °/s), so
 * the slow end stays usable and 0 is included. Shape and ambient multiplier
 * are linear.
 */
final class Scales {
    private Scales() {}

    static final int STEPS = 1000;

    private static float unit(int progress) {
        return Prefs.clampF(progress / (float) STEPS, 0f, 1f);
    }

    private static float linear(int progress, float lo, float hi) {
        return lo + unit(progress) * (hi - lo);
    }

    private static int linearProgress(float v, float lo, float hi) {
        return Math.round(STEPS * (Prefs.clampF(v, lo, hi) - lo) / (hi - lo));
    }

    static int speedFromProgress(int progress) {
        float t = unit(progress);
        return Math.round(Prefs.SPEED_MAX * t * t);
    }

    static int progressFromSpeed(int speed) {
        speed = Prefs.clamp(speed, Prefs.SPEED_MIN, Prefs.SPEED_MAX);
        return Math.round(STEPS * (float) Math.sqrt(speed / (float) Prefs.SPEED_MAX));
    }

    static float rotFromProgress(int progress) {
        float t = unit(progress);
        return Prefs.ROT_MAX * t * t * t;
    }

    static int progressFromRot(float degPerSec) {
        degPerSec = Prefs.clampF(degPerSec, Prefs.ROT_MIN, Prefs.ROT_MAX);
        return Math.round(STEPS * (float) Math.cbrt(degPerSec / Prefs.ROT_MAX));
    }

    static float hueRateFromProgress(int progress) {
        float t = unit(progress);
        return Prefs.HUE_RATE_MAX * t * t * t;
    }

    static int progressFromHueRate(float degPerSec) {
        degPerSec = Prefs.clampF(degPerSec, Prefs.HUE_RATE_MIN, Prefs.HUE_RATE_MAX);
        return Math.round(STEPS * (float) Math.cbrt(degPerSec / Prefs.HUE_RATE_MAX));
    }

    static float shapeFromProgress(int progress) {
        return linear(progress, Prefs.SHAPE_MIN, Prefs.SHAPE_MAX);
    }

    static int progressFromShape(float k) {
        return linearProgress(k, Prefs.SHAPE_MIN, Prefs.SHAPE_MAX);
    }

    static float ambientMultFromProgress(int progress) {
        return linear(progress, AmbientBrightness.MULT_MIN, AmbientBrightness.MULT_MAX);
    }

    static int progressFromAmbientMult(float v) {
        return linearProgress(v, AmbientBrightness.MULT_MIN, AmbientBrightness.MULT_MAX);
    }
}
