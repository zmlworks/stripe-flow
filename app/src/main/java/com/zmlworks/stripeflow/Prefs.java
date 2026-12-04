package com.zmlworks.stripeflow;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.WindowManager;

/** Settings in SharedPreferences "settings". Invalid stored values are clamped. */
final class Prefs {
    private Prefs() {}

    static final String SPEED = "speed_px_s";
    static final String WIDTH_A = "stripe_width_a";
    static final String WIDTH_B = "stripe_width_b";
    static final String DIR = "direction";
    static final String SET_BRIGHT = "set_brightness";
    static final String BRIGHT = "brightness";
    static final String ROTATE = "rotate";
    static final String ROT_SPEED = "rotate_speed_deg_s";
    static final String ROT_DIR = "rotate_dir";
    static final String SPEED_WOBBLE = "speed_wobble";
    static final String ROT_WOBBLE = "rot_wobble";
    static final String AXIS_WOBBLE = "wander_pivot";
    static final String SPEED_SHAPE = "speed_shape_k";
    static final String ROT_SHAPE = "rot_shape_k";
    static final String AXIS_SHAPE = "axis_shape_k";
    static final String COLOR = "color_scheme";
    static final String HUE_WOBBLE = "hue_wobble_deg";
    static final String AMBIENT = "ambient_brightness";
    static final String AMBIENT_MULT = "ambient_brightness_mult";
    static final String HUE_RATE = "hue_rate_deg_s";
    static final String COLOR_SPECIFIED = "color_specified";
    static final String HUE_START_SET = "hue_start_set";
    static final String HUE_START = "hue_start_deg";
    static final String COLOR_A_H = "color_a_h";
    static final String COLOR_A_S = "color_a_s";
    static final String COLOR_A_V = "color_a_v";
    static final String COLOR_B_H = "color_b_h";
    static final String COLOR_B_S = "color_b_s";
    static final String COLOR_B_V = "color_b_v";
    static final String AA = "anti_alias";
    static final String AA_EDGE = "aa_edge_px";
    static final String AA_WHITE_PRIOR = "aa_white_priority";
    static final String EDGE_BLUR = "edge_blur";
    static final String EDGE_BLUR_WIDTH = "edge_blur_width_px";
    static final String EDGE_CORNER_SCALE = "edge_corner_scale";
    static final String EDGE_FORCE = "edge_force_corner";
    static final String EDGE_FORCE_DP = "edge_force_radius_dp";
    static final String EDGE_CUTOUT = "edge_blur_cutout";
    static final String EDGE_CUTOUT_WIDTH = "edge_cutout_width_px";
    static final String SOLID = "solid_color";
    static final String SOLID_SET_BRIGHT = "solid_set_brightness";
    static final String SOLID_BRIGHT_OS = "solid_brightness_os";
    static final String SOLID_BRIGHT = "solid_brightness";
    static final String BLACKOUT_H = "blackout_h";
    static final String BLACKOUT_S = "blackout_s";
    static final String BLACKOUT_V = "blackout_v";
    static final String SETTINGS_TAB = "settings_tab";

    static final int SPEED_MIN = 0, SPEED_MAX = 300, SPEED_DEFAULT = 3;
    static final int WIDTH_MIN = 1, WIDTH_MAX = 64, WIDTH_DEFAULT = 1;
    /** +1 = against the normal, -1 = along the normal (down-right at the starting 45°), 0 = random. */
    static final int DIR_DOWN_RIGHT = -1, DIR_UP_LEFT = 1, DIR_RANDOM = 0, DIR_DEFAULT = DIR_DOWN_RIGHT;
    static final int COLOR_BW = StripePattern.SCHEME_BW, COLOR_MODE = StripePattern.SCHEME_COLOR, COLOR_DEFAULT = COLOR_BW;
    static final float SHAPE_MIN = 0.5f, SHAPE_MAX = 5f, SHAPE_DEFAULT = SmoothDrift.SHAPE_K;
    static final float HUE_WOBBLE_MIN = HueDrift.WOBBLE_MIN, HUE_WOBBLE_MAX = HueDrift.WOBBLE_MAX, HUE_WOBBLE_DEFAULT = HueDrift.WOBBLE_DEG;
    static final float HUE_RATE_MIN = HueDrift.RATE_MIN, HUE_RATE_MAX = HueDrift.RATE_MAX, HUE_RATE_DEFAULT = HueDrift.RATE_DEFAULT;
    static final float HUE_START_DEFAULT = 0f;
    static final float COLOR_A_H_DEFAULT = 120f, COLOR_B_H_DEFAULT = 300f;
    static final float COLOR_SV_DEFAULT = 1f;
    static final float BRIGHT_DEFAULT = 1f, SOLID_BRIGHT_DEFAULT = 0.5f;
    static final float ROT_MIN = 0f, ROT_MAX = 90f, ROT_DEFAULT = 0.5f;
    /** +1 = clockwise on screen (y down), -1 = counterclockwise. */
    static final int ROT_CW = 1, ROT_CCW = -1, ROT_DIR_DEFAULT = ROT_CW;
    static final int EDGE_BLUR_MIN = 0, EDGE_BLUR_MAX = 256, EDGE_BLUR_DEFAULT = 64;
    static final float EDGE_CORNER_MIN = 0.8f, EDGE_CORNER_MAX = 2.0f, EDGE_CORNER_DEFAULT = 1.0f;
    static final int EDGE_FORCE_DP_MIN = 0, EDGE_FORCE_DP_MAX = 200, EDGE_FORCE_DP_DEFAULT = 32;
    static final float BLACKOUT_H_DEFAULT = 0f, BLACKOUT_S_DEFAULT = 0f, BLACKOUT_V_DEFAULT = 0f;
    /** Full width of the AA boundary ramp, in device pixels. Default 1 is the original soft edge. */
    static final float AA_EDGE_MIN = 0.1f, AA_EDGE_MAX = 1.0f, AA_EDGE_DEFAULT = 1.0f;
    static final int TAB_BRIGHTNESS = 0, TAB_COLOR = 1, TAB_MOTION = 2, TAB_EFFECTS = 3, TAB_SOLID = 4, TAB_COUNT = 5;

    static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    static int speed(Context c) {
        return clamp(sp(c).getInt(SPEED, SPEED_DEFAULT), SPEED_MIN, SPEED_MAX);
    }

    static void setSpeed(Context c, int v) {
        sp(c).edit().putInt(SPEED, clamp(v, SPEED_MIN, SPEED_MAX)).apply();
    }

    /** White (colour A) band thickness in physical pixels along the normal: 1..64. */
    static int widthA(Context c) {
        return clamp(sp(c).getInt(WIDTH_A, WIDTH_DEFAULT), WIDTH_MIN, WIDTH_MAX);
    }

    static void setWidthA(Context c, int v) {
        sp(c).edit().putInt(WIDTH_A, clamp(v, WIDTH_MIN, WIDTH_MAX)).apply();
    }

    /** Black (colour B) band thickness in physical pixels along the normal: 1..64. */
    static int widthB(Context c) {
        return clamp(sp(c).getInt(WIDTH_B, WIDTH_DEFAULT), WIDTH_MIN, WIDTH_MAX);
    }

    static void setWidthB(Context c, int v) {
        sp(c).edit().putInt(WIDTH_B, clamp(v, WIDTH_MIN, WIDTH_MAX)).apply();
    }

    static int direction(Context c) {
        int d = sp(c).getInt(DIR, DIR_DEFAULT);
        if (d == DIR_RANDOM) return DIR_RANDOM;
        return d >= 0 ? DIR_UP_LEFT : DIR_DOWN_RIGHT;
    }

    static void setDirection(Context c, int v) {
        int d = v == DIR_RANDOM ? DIR_RANDOM : (v >= 0 ? DIR_UP_LEFT : DIR_DOWN_RIGHT);
        sp(c).edit().putInt(DIR, d).apply();
    }

    /** +1 or -1; if the stored direction is random, pick from {@code seed}. */
    static int resolvedDirection(Context c, long seed) {
        int d = direction(c);
        if (d == DIR_RANDOM) return (seed & 1L) == 0L ? DIR_UP_LEFT : DIR_DOWN_RIGHT;
        return d;
    }

    static boolean setBrightness(Context c) {
        return sp(c).getBoolean(SET_BRIGHT, false);
    }

    static void setSetBrightness(Context c, boolean v) {
        sp(c).edit().putBoolean(SET_BRIGHT, v).apply();
    }

    /** 0..1 when a custom brightness is set. Unused while setBrightness is false. */
    static float brightness(Context c) {
        return clampF(sp(c).getFloat(BRIGHT, BRIGHT_DEFAULT), 0f, 1f);
    }

    static void setBrightnessValue(Context c, float v) {
        sp(c).edit().putFloat(BRIGHT, clampF(v, 0f, 1f)).apply();
    }

    /**
     * Value for WindowManager.LayoutParams.screenBrightness on the stripe
     * screen only. Ambient (lux-based) brightness is applied in StripeActivity.
     */
    static float windowBrightness(Context c) {
        if (!setBrightness(c)) return WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        if (ambientBrightness(c)) return WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        return brightness(c);
    }

    static boolean rotate(Context c) {
        return sp(c).getBoolean(ROTATE, false);
    }

    static void setRotate(Context c, boolean v) {
        sp(c).edit().putBoolean(ROTATE, v).apply();
    }

    static float rotateSpeed(Context c) {
        return clampF(sp(c).getFloat(ROT_SPEED, ROT_DEFAULT), ROT_MIN, ROT_MAX);
    }

    static void setRotateSpeed(Context c, float v) {
        sp(c).edit().putFloat(ROT_SPEED, clampF(v, ROT_MIN, ROT_MAX)).apply();
    }

    static int rotateDir(Context c) {
        int d = sp(c).getInt(ROT_DIR, ROT_DIR_DEFAULT);
        return d < 0 ? ROT_CCW : ROT_CW;
    }

    static void setRotateDir(Context c, int v) {
        sp(c).edit().putInt(ROT_DIR, v < 0 ? ROT_CCW : ROT_CW).apply();
    }

    static boolean speedWobble(Context c) {
        return sp(c).getBoolean(SPEED_WOBBLE, false);
    }

    static void setSpeedWobble(Context c, boolean v) {
        sp(c).edit().putBoolean(SPEED_WOBBLE, v).apply();
    }

    static boolean rotWobble(Context c) {
        return sp(c).getBoolean(ROT_WOBBLE, false);
    }

    static void setRotWobble(Context c, boolean v) {
        sp(c).edit().putBoolean(ROT_WOBBLE, v).apply();
    }

    static boolean axisWobble(Context c) {
        return sp(c).getBoolean(AXIS_WOBBLE, false);
    }

    static void setAxisWobble(Context c, boolean v) {
        sp(c).edit().putBoolean(AXIS_WOBBLE, v).apply();
    }

    static float speedShapeK(Context c) {
        return clampF(sp(c).getFloat(SPEED_SHAPE, SHAPE_DEFAULT), SHAPE_MIN, SHAPE_MAX);
    }

    static void setSpeedShapeK(Context c, float v) {
        sp(c).edit().putFloat(SPEED_SHAPE, clampF(v, SHAPE_MIN, SHAPE_MAX)).apply();
    }

    static float rotShapeK(Context c) {
        return clampF(sp(c).getFloat(ROT_SHAPE, SHAPE_DEFAULT), SHAPE_MIN, SHAPE_MAX);
    }

    static void setRotShapeK(Context c, float v) {
        sp(c).edit().putFloat(ROT_SHAPE, clampF(v, SHAPE_MIN, SHAPE_MAX)).apply();
    }

    static float axisShapeK(Context c) {
        return clampF(sp(c).getFloat(AXIS_SHAPE, SHAPE_DEFAULT), SHAPE_MIN, SHAPE_MAX);
    }

    static void setAxisShapeK(Context c, float v) {
        sp(c).edit().putFloat(AXIS_SHAPE, clampF(v, SHAPE_MIN, SHAPE_MAX)).apply();
    }

    static int colorScheme(Context c) {
        int v = sp(c).getInt(COLOR, COLOR_DEFAULT);
        return v == COLOR_MODE ? COLOR_MODE : COLOR_BW;
    }

    static void setColorScheme(Context c, int v) {
        sp(c).edit().putInt(COLOR, v == COLOR_MODE ? COLOR_MODE : COLOR_BW).apply();
    }

    static float hueWobble(Context c) {
        return clampF(sp(c).getFloat(HUE_WOBBLE, HUE_WOBBLE_DEFAULT), HUE_WOBBLE_MIN, HUE_WOBBLE_MAX);
    }

    static void setHueWobble(Context c, float v) {
        sp(c).edit().putFloat(HUE_WOBBLE, clampF(v, HUE_WOBBLE_MIN, HUE_WOBBLE_MAX)).apply();
    }

    static boolean ambientBrightness(Context c) {
        return sp(c).getBoolean(AMBIENT, false);
    }

    static void setAmbientBrightness(Context c, boolean v) {
        sp(c).edit().putBoolean(AMBIENT, v).apply();
    }

    static float ambientMult(Context c) {
        return clampF(sp(c).getFloat(AMBIENT_MULT, AmbientBrightness.MULT_DEFAULT),
                AmbientBrightness.MULT_MIN, AmbientBrightness.MULT_MAX);
    }

    static void setAmbientMult(Context c, float v) {
        sp(c).edit().putFloat(AMBIENT_MULT,
                clampF(v, AmbientBrightness.MULT_MIN, AmbientBrightness.MULT_MAX)).apply();
    }

    static float hueRate(Context c) {
        return clampF(sp(c).getFloat(HUE_RATE, HUE_RATE_DEFAULT), HUE_RATE_MIN, HUE_RATE_MAX);
    }

    static void setHueRate(Context c, float v) {
        sp(c).edit().putFloat(HUE_RATE, clampF(v, HUE_RATE_MIN, HUE_RATE_MAX)).apply();
    }

    /** When true, colour mode uses the two specified HSV colours and does not drift. */
    static boolean colorSpecified(Context c) {
        return sp(c).getBoolean(COLOR_SPECIFIED, false);
    }

    static void setColorSpecified(Context c, boolean v) {
        sp(c).edit().putBoolean(COLOR_SPECIFIED, v).apply();
    }

    /** When true, auto colour mode starts from {@link #startHue} instead of a random seed. */
    static boolean startHueSet(Context c) {
        return sp(c).getBoolean(HUE_START_SET, false);
    }

    static void setStartHueSet(Context c, boolean v) {
        sp(c).edit().putBoolean(HUE_START_SET, v).apply();
    }

    static float startHue(Context c) {
        return wrapHue(sp(c).getFloat(HUE_START, HUE_START_DEFAULT));
    }

    static void setStartHue(Context c, float v) {
        sp(c).edit().putFloat(HUE_START, wrapHue(v)).apply();
    }

    static float colorAH(Context c) { return wrapHue(sp(c).getFloat(COLOR_A_H, COLOR_A_H_DEFAULT)); }
    static float colorAS(Context c) { return clampF(sp(c).getFloat(COLOR_A_S, COLOR_SV_DEFAULT), 0f, 1f); }
    static float colorAV(Context c) { return clampF(sp(c).getFloat(COLOR_A_V, COLOR_SV_DEFAULT), 0f, 1f); }
    static float colorBH(Context c) { return wrapHue(sp(c).getFloat(COLOR_B_H, COLOR_B_H_DEFAULT)); }
    static float colorBS(Context c) { return clampF(sp(c).getFloat(COLOR_B_S, COLOR_SV_DEFAULT), 0f, 1f); }
    static float colorBV(Context c) { return clampF(sp(c).getFloat(COLOR_B_V, COLOR_SV_DEFAULT), 0f, 1f); }

    static void setColorAH(Context c, float v) { sp(c).edit().putFloat(COLOR_A_H, wrapHue(v)).apply(); }
    static void setColorAS(Context c, float v) { sp(c).edit().putFloat(COLOR_A_S, clampF(v, 0f, 1f)).apply(); }
    static void setColorAV(Context c, float v) { sp(c).edit().putFloat(COLOR_A_V, clampF(v, 0f, 1f)).apply(); }
    static void setColorBH(Context c, float v) { sp(c).edit().putFloat(COLOR_B_H, wrapHue(v)).apply(); }
    static void setColorBS(Context c, float v) { sp(c).edit().putFloat(COLOR_B_S, clampF(v, 0f, 1f)).apply(); }
    static void setColorBV(Context c, float v) { sp(c).edit().putFloat(COLOR_B_V, clampF(v, 0f, 1f)).apply(); }

    static int colorA(Context c) {
        return StripePattern.colorAtHsv(colorAH(c), colorAS(c), colorAV(c));
    }

    static int colorB(Context c) {
        return StripePattern.colorAtHsv(colorBH(c), colorBS(c), colorBV(c));
    }

    static float wrapHue(float hueDeg) {
        return StripePattern.wrapHue(hueDeg);
    }

    static boolean antiAlias(Context c) {
        return sp(c).getBoolean(AA, false);
    }

    static void setAntiAlias(Context c, boolean v) {
        sp(c).edit().putBoolean(AA, v).apply();
    }

    static float aaEdge(Context c) {
        return clampF(sp(c).getFloat(AA_EDGE, AA_EDGE_DEFAULT), AA_EDGE_MIN, AA_EDGE_MAX);
    }

    static void setAaEdge(Context c, float v) {
        sp(c).edit().putFloat(AA_EDGE, clampF(v, AA_EDGE_MIN, AA_EDGE_MAX)).apply();
    }

    static boolean aaWhitePriority(Context c) {
        return sp(c).getBoolean(AA_WHITE_PRIOR, false);
    }

    static void setAaWhitePriority(Context c, boolean v) {
        sp(c).edit().putBoolean(AA_WHITE_PRIOR, v).apply();
    }

    static boolean solidColor(Context c) {
        return sp(c).getBoolean(SOLID, false);
    }

    static void setSolidColor(Context c, boolean v) {
        sp(c).edit().putBoolean(SOLID, v).apply();
    }

    /** Off: the solid cover keeps the brightness of the stripes. On: its own setting. */
    static boolean solidSetBrightness(Context c) {
        return sp(c).getBoolean(SOLID_SET_BRIGHT, false);
    }

    static void setSolidSetBrightness(Context c, boolean v) {
        sp(c).edit().putBoolean(SOLID_SET_BRIGHT, v).apply();
    }

    static boolean solidBrightnessOs(Context c) {
        return sp(c).getBoolean(SOLID_BRIGHT_OS, false);
    }

    static void setSolidBrightnessOs(Context c, boolean v) {
        sp(c).edit().putBoolean(SOLID_BRIGHT_OS, v).apply();
    }

    static float solidBrightness(Context c) {
        return clampF(sp(c).getFloat(SOLID_BRIGHT, SOLID_BRIGHT_DEFAULT), 0f, 1f);
    }

    static void setSolidBrightnessValue(Context c, float v) {
        sp(c).edit().putFloat(SOLID_BRIGHT, clampF(v, 0f, 1f)).apply();
    }

    /** Window brightness of the solid cover when it has its own setting. */
    static float solidWindowBrightness(Context c) {
        if (solidBrightnessOs(c)) return WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        return solidBrightness(c);
    }

    static float blackoutH(Context c) { return wrapHue(sp(c).getFloat(BLACKOUT_H, BLACKOUT_H_DEFAULT)); }
    static float blackoutS(Context c) { return clampF(sp(c).getFloat(BLACKOUT_S, BLACKOUT_S_DEFAULT), 0f, 1f); }
    static float blackoutV(Context c) { return clampF(sp(c).getFloat(BLACKOUT_V, BLACKOUT_V_DEFAULT), 0f, 1f); }
    static void setBlackoutH(Context c, float v) { sp(c).edit().putFloat(BLACKOUT_H, wrapHue(v)).apply(); }
    static void setBlackoutS(Context c, float v) { sp(c).edit().putFloat(BLACKOUT_S, clampF(v, 0f, 1f)).apply(); }
    static void setBlackoutV(Context c, float v) { sp(c).edit().putFloat(BLACKOUT_V, clampF(v, 0f, 1f)).apply(); }
    static int blackoutColor(Context c) {
        return StripePattern.colorAtHsv(blackoutH(c), blackoutS(c), blackoutV(c));
    }

    static boolean edgeBlur(Context c) {
        return sp(c).getBoolean(EDGE_BLUR, false);
    }

    static void setEdgeBlur(Context c, boolean v) {
        sp(c).edit().putBoolean(EDGE_BLUR, v).apply();
    }

    /** Fade width of the screen-edge vignette, in device pixels. 0..256, default 64. */
    static int edgeBlurWidth(Context c) {
        return clamp(sp(c).getInt(EDGE_BLUR_WIDTH, EDGE_BLUR_DEFAULT), EDGE_BLUR_MIN, EDGE_BLUR_MAX);
    }

    static void setEdgeBlurWidth(Context c, int v) {
        sp(c).edit().putInt(EDGE_BLUR_WIDTH, clamp(v, EDGE_BLUR_MIN, EDGE_BLUR_MAX)).apply();
    }

    static float edgeCornerScale(Context c) {
        return clampF(sp(c).getFloat(EDGE_CORNER_SCALE, EDGE_CORNER_DEFAULT),
                EDGE_CORNER_MIN, EDGE_CORNER_MAX);
    }

    static void setEdgeCornerScale(Context c, float v) {
        sp(c).edit().putFloat(EDGE_CORNER_SCALE,
                clampF(v, EDGE_CORNER_MIN, EDGE_CORNER_MAX)).apply();
    }

    static boolean edgeForceCorner(Context c) {
        return sp(c).getBoolean(EDGE_FORCE, false);
    }

    static void setEdgeForceCorner(Context c, boolean v) {
        sp(c).edit().putBoolean(EDGE_FORCE, v).apply();
    }

    static int edgeForceRadiusDp(Context c) {
        return clamp(sp(c).getInt(EDGE_FORCE_DP, EDGE_FORCE_DP_DEFAULT),
                EDGE_FORCE_DP_MIN, EDGE_FORCE_DP_MAX);
    }

    static void setEdgeForceRadiusDp(Context c, int v) {
        sp(c).edit().putInt(EDGE_FORCE_DP, clamp(v, EDGE_FORCE_DP_MIN, EDGE_FORCE_DP_MAX)).apply();
    }

    /** Forced corner radius in device pixels, from the stored dp value. */
    static int edgeForceRadiusPx(Context c) {
        return Math.max(0, Math.round(edgeForceRadiusDp(c) * c.getResources().getDisplayMetrics().density));
    }

    static boolean edgeCutout(Context c) {
        return sp(c).getBoolean(EDGE_CUTOUT, false);
    }

    static void setEdgeCutout(Context c, boolean v) {
        sp(c).edit().putBoolean(EDGE_CUTOUT, v).apply();
    }

    static int edgeCutoutWidth(Context c) {
        return clamp(sp(c).getInt(EDGE_CUTOUT_WIDTH, EDGE_BLUR_DEFAULT), EDGE_BLUR_MIN, EDGE_BLUR_MAX);
    }

    static void setEdgeCutoutWidth(Context c, int v) {
        sp(c).edit().putInt(EDGE_CUTOUT_WIDTH, clamp(v, EDGE_BLUR_MIN, EDGE_BLUR_MAX)).apply();
    }

    static int settingsTab(Context c) {
        return clamp(sp(c).getInt(SETTINGS_TAB, TAB_BRIGHTNESS), TAB_BRIGHTNESS, TAB_COUNT - 1);
    }

    static void setSettingsTab(Context c, int v) {
        sp(c).edit().putInt(SETTINGS_TAB, clamp(v, TAB_BRIGHTNESS, TAB_COUNT - 1)).apply();
    }

    static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    static float clampF(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
