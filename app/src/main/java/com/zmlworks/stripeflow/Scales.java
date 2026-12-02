package com.zmlworks.stripeflow;

/**
 * Non-linear slider maps so the low end of wide ranges stays usable.
 * Flow speed uses a square curve (0..300 px/s). Rotation speed uses a cube
 * (0..90 °/s). Period scale is logarithmic. Hue rate uses a cube (0..36 °/s)
 * so the slow end stays usable and 0 is included.
 */
final class Scales {
    private Scales() {}

    static final int STEPS = 1000;

    static int speedFromProgress(int progress) {
        float t = progress / (float) STEPS;
        if (t < 0f) t = 0f;
        if (t > 1f) t = 1f;
        return Math.round(Prefs.SPEED_MAX * t * t);
    }

    static int progressFromSpeed(int speed) {
        speed = Prefs.clamp(speed, Prefs.SPEED_MIN, Prefs.SPEED_MAX);
        return Math.round(STEPS * (float) Math.sqrt(speed / (float) Prefs.SPEED_MAX));
    }

    static float rotFromProgress(int progress) {
        float t = progress / (float) STEPS;
        if (t < 0f) t = 0f;
        if (t > 1f) t = 1f;
        return Prefs.ROT_MAX * t * t * t;
    }

    static int progressFromRot(float degPerSec) {
        degPerSec = Prefs.clampF(degPerSec, Prefs.ROT_MIN, Prefs.ROT_MAX);
        return Math.round(STEPS * (float) Math.cbrt(degPerSec / Prefs.ROT_MAX));
    }

    static float unit(int progress) {
        float t = progress / (float) STEPS;
        if (t < 0f) t = 0f;
        if (t > 1f) t = 1f;
        return t;
    }

    static float autoFlowFromProgress(int progress) {
        float t = unit(progress);
        return Prefs.AUTO_FLOW_MAX * t * t;
    }

    static int progressFromAutoFlow(float v) {
        v = Prefs.clampF(v, Prefs.AUTO_FLOW_MIN, Prefs.AUTO_FLOW_MAX);
        return Math.round(STEPS * (float) Math.sqrt(v / Prefs.AUTO_FLOW_MAX));
    }

    static float autoRotFromProgress(int progress) {
        float t = unit(progress);
        return Prefs.AUTO_ROT_MAX * t * t * t;
    }

    static int progressFromAutoRot(float v) {
        v = Prefs.clampF(v, Prefs.AUTO_ROT_MIN, Prefs.AUTO_ROT_MAX);
        return Math.round(STEPS * (float) Math.cbrt(v / Prefs.AUTO_ROT_MAX));
    }

    static float periodFromProgress(int progress) {
        float t = unit(progress);
        return Prefs.AUTO_PERIOD_MIN * (float) Math.pow(Prefs.AUTO_PERIOD_MAX / Prefs.AUTO_PERIOD_MIN, t);
    }

    static int progressFromPeriod(float scale) {
        scale = Prefs.clampF(scale, Prefs.AUTO_PERIOD_MIN, Prefs.AUTO_PERIOD_MAX);
        double u = Math.log(scale / Prefs.AUTO_PERIOD_MIN) / Math.log(Prefs.AUTO_PERIOD_MAX / Prefs.AUTO_PERIOD_MIN);
        return Math.round(STEPS * (float) u);
    }

    static float shapeFromProgress(int progress) {
        return Prefs.AUTO_SHAPE_MIN + unit(progress) * (Prefs.AUTO_SHAPE_MAX - Prefs.AUTO_SHAPE_MIN);
    }

    static int progressFromShape(float k) {
        k = Prefs.clampF(k, Prefs.AUTO_SHAPE_MIN, Prefs.AUTO_SHAPE_MAX);
        float t = (k - Prefs.AUTO_SHAPE_MIN) / (Prefs.AUTO_SHAPE_MAX - Prefs.AUTO_SHAPE_MIN);
        return Math.round(STEPS * t);
    }

    static float ambientMultFromProgress(int progress) {
        return AmbientBrightness.MULT_MIN + unit(progress)
                * (AmbientBrightness.MULT_MAX - AmbientBrightness.MULT_MIN);
    }

    static int progressFromAmbientMult(float v) {
        v = Prefs.clampF(v, AmbientBrightness.MULT_MIN, AmbientBrightness.MULT_MAX);
        float t = (v - AmbientBrightness.MULT_MIN)
                / (AmbientBrightness.MULT_MAX - AmbientBrightness.MULT_MIN);
        return Math.round(STEPS * t);
    }

    static float cornerScaleFromProgress(int progress) {
        return Prefs.EDGE_CORNER_MIN + unit(progress)
                * (Prefs.EDGE_CORNER_MAX - Prefs.EDGE_CORNER_MIN);
    }

    static int progressFromCornerScale(float v) {
        v = Prefs.clampF(v, Prefs.EDGE_CORNER_MIN, Prefs.EDGE_CORNER_MAX);
        float t = (v - Prefs.EDGE_CORNER_MIN) / (Prefs.EDGE_CORNER_MAX - Prefs.EDGE_CORNER_MIN);
        return Math.round(STEPS * t);
    }

    static float hueRateFromProgress(int progress) {
        float t = progress / (float) STEPS;
        if (t < 0f) t = 0f;
        if (t > 1f) t = 1f;
        return Prefs.HUE_RATE_MAX * t * t * t;
    }

    static int progressFromHueRate(float degPerSec) {
        degPerSec = Prefs.clampF(degPerSec, Prefs.HUE_RATE_MIN, Prefs.HUE_RATE_MAX);
        return Math.round(STEPS * (float) Math.cbrt(degPerSec / Prefs.HUE_RATE_MAX));
    }

    static float aaEdgeFromProgress(int progress) {
        float t = progress / (float) STEPS;
        if (t < 0f) t = 0f;
        if (t > 1f) t = 1f;
        return Prefs.AA_EDGE_MIN + t * (Prefs.AA_EDGE_MAX - Prefs.AA_EDGE_MIN);
    }

    static int progressFromAaEdge(float edgePx) {
        edgePx = Prefs.clampF(edgePx, Prefs.AA_EDGE_MIN, Prefs.AA_EDGE_MAX);
        float t = (edgePx - Prefs.AA_EDGE_MIN) / (Prefs.AA_EDGE_MAX - Prefs.AA_EDGE_MIN);
        return Math.round(STEPS * t);
    }
}
