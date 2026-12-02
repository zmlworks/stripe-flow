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
    static final String SYS_BRIGHT = "use_system_brightness";
    static final String BRIGHT = "brightness";
    static final String ROTATE = "rotate";
    static final String ROT_SPEED = "rotate_speed_deg_s";
    static final String ROT_DIR = "rotate_dir";
    static final String WANDER = "wander_pivot";
    static final String AUTO = "auto_drift";
    static final String AUTO_WIDTH_A = "auto_stripe_width_a";
    static final String AUTO_WIDTH_B = "auto_stripe_width_b";
    static final String COLOR = "color_scheme";
    static final String AUTO_FLOW = "auto_flow_max";
    static final String AUTO_ROT = "auto_rot_max";
    static final String AUTO_PERIOD = "auto_period_scale";
    static final String AUTO_SHAPE = "auto_shape_k";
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
    static final String TAP_BLACKOUT = "tap_blackout";
    static final String BLACKOUT_H = "blackout_h";
    static final String BLACKOUT_S = "blackout_s";
    static final String BLACKOUT_V = "blackout_v";

    static final int SPEED_MIN = 0, SPEED_MAX = 300, SPEED_DEFAULT = 3;
    static final int WIDTH_MIN = 1, WIDTH_MAX = 64, WIDTH_DEFAULT = 1, AUTO_WIDTH_DEFAULT = 8;
    /** +1 = against the normal, -1 = along the normal (down-right at the starting 45°). */
    static final int DIR_DOWN_RIGHT = -1, DIR_UP_LEFT = 1, DIR_DEFAULT = DIR_DOWN_RIGHT;
    static final int COLOR_BW = StripePattern.SCHEME_BW, COLOR_MODE = StripePattern.SCHEME_COLOR, COLOR_DEFAULT = COLOR_BW;
    static final float AUTO_FLOW_MIN = 0f, AUTO_FLOW_MAX = 100f, AUTO_FLOW_DEFAULT = SmoothDrift.FLOW_MAX;
    static final float AUTO_ROT_MIN = 0f, AUTO_ROT_MAX = 30f, AUTO_ROT_DEFAULT = SmoothDrift.ROT_MAX;
    static final float AUTO_PERIOD_MIN = 0.25f, AUTO_PERIOD_MAX = 4f, AUTO_PERIOD_DEFAULT = 1f;
    static final float AUTO_SHAPE_MIN = 0.5f, AUTO_SHAPE_MAX = 5f, AUTO_SHAPE_DEFAULT = SmoothDrift.SHAPE_K;
    static final float HUE_WOBBLE_MIN = HueDrift.WOBBLE_MIN, HUE_WOBBLE_MAX = HueDrift.WOBBLE_MAX, HUE_WOBBLE_DEFAULT = HueDrift.WOBBLE_DEG;
    static final float HUE_RATE_MIN = HueDrift.RATE_MIN, HUE_RATE_MAX = HueDrift.RATE_MAX, HUE_RATE_DEFAULT = HueDrift.RATE_DEFAULT;
    static final float HUE_START_DEFAULT = 0f;
    static final float COLOR_A_H_DEFAULT = 120f, COLOR_B_H_DEFAULT = 300f;
    static final float COLOR_SV_DEFAULT = 1f;
    static final float BRIGHT_DEFAULT = 1f;
    static final float ROT_MIN = 0f, ROT_MAX = 90f, ROT_DEFAULT = 0.5f;
    /** +1 = clockwise on screen (y down), -1 = counterclockwise. */
    static final int ROT_CW = 1, ROT_CCW = -1, ROT_DIR_DEFAULT = ROT_CW;
    static final int EDGE_BLUR_MIN = 0, EDGE_BLUR_MAX = 256, EDGE_BLUR_DEFAULT = 64;
    static final float EDGE_CORNER_MIN = 0.8f, EDGE_CORNER_MAX = 2.0f, EDGE_CORNER_DEFAULT = 1.0f;
    static final int EDGE_FORCE_DP_MIN = 0, EDGE_FORCE_DP_MAX = 200, EDGE_FORCE_DP_DEFAULT = 32;
    static final float BLACKOUT_H_DEFAULT = 0f, BLACKOUT_S_DEFAULT = 0f, BLACKOUT_V_DEFAULT = 0f;
    /** Full width of the AA boundary ramp, in device pixels. Default 1 is the original soft edge. */
    static final float AA_EDGE_MIN = 0.1f, AA_EDGE_MAX = 1.0f, AA_EDGE_DEFAULT = 1.0f;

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
        return d >= 0 ? DIR_UP_LEFT : DIR_DOWN_RIGHT;
    }

    static void setDirection(Context c, int v) {
        sp(c).edit().putInt(DIR, v >= 0 ? DIR_UP_LEFT : DIR_DOWN_RIGHT).apply();
    }

    static boolean useSystemBrightness(Context c) {
        return sp(c).getBoolean(SYS_BRIGHT, true);
    }

    static void setUseSystemBrightness(Context c, boolean v) {
        sp(c).edit().putBoolean(SYS_BRIGHT, v).apply();
    }

    /** 0..1 when a custom brightness is set. Unused while useSystemBrightness is true. */
    static float brightness(Context c) {
        return clampF(sp(c).getFloat(BRIGHT, BRIGHT_DEFAULT), 0f, 1f);
    }

    static void setBrightness(Context c, float v) {
        sp(c).edit().putFloat(BRIGHT, clampF(v, 0f, 1f)).apply();
    }

    /** Value for WindowManager.LayoutParams.screenBrightness on the stripe screen only. */
    static float windowBrightness(Context c) {
        if (useSystemBrightness(c)) return WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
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

    static boolean wander(Context c) {
        return sp(c).getBoolean(WANDER, false);
    }

    static void setWander(Context c, boolean v) {
        sp(c).edit().putBoolean(WANDER, v).apply();
    }

    static boolean autoDrift(Context c) {
        return sp(c).getBoolean(AUTO, false);
    }

    static void setAutoDrift(Context c, boolean v) {
        sp(c).edit().putBoolean(AUTO, v).apply();
    }

    /** Auto-drift white (colour A) width. Default 8; independent of the manual widths. */
    static int autoWidthA(Context c) {
        return clamp(sp(c).getInt(AUTO_WIDTH_A, AUTO_WIDTH_DEFAULT), WIDTH_MIN, WIDTH_MAX);
    }

    static void setAutoWidthA(Context c, int v) {
        sp(c).edit().putInt(AUTO_WIDTH_A, clamp(v, WIDTH_MIN, WIDTH_MAX)).apply();
    }

    /** Auto-drift black (colour B) width. Default 8; independent of the manual widths. */
    static int autoWidthB(Context c) {
        return clamp(sp(c).getInt(AUTO_WIDTH_B, AUTO_WIDTH_DEFAULT), WIDTH_MIN, WIDTH_MAX);
    }

    static void setAutoWidthB(Context c, int v) {
        sp(c).edit().putInt(AUTO_WIDTH_B, clamp(v, WIDTH_MIN, WIDTH_MAX)).apply();
    }

    static int colorScheme(Context c) {
        int v = sp(c).getInt(COLOR, COLOR_DEFAULT);
        return v == COLOR_MODE ? COLOR_MODE : COLOR_BW;
    }

    static void setColorScheme(Context c, int v) {
        sp(c).edit().putInt(COLOR, v == COLOR_MODE ? COLOR_MODE : COLOR_BW).apply();
    }

    static float autoFlowMax(Context c) {
        return clampF(sp(c).getFloat(AUTO_FLOW, AUTO_FLOW_DEFAULT), AUTO_FLOW_MIN, AUTO_FLOW_MAX);
    }

    static void setAutoFlowMax(Context c, float v) {
        sp(c).edit().putFloat(AUTO_FLOW, clampF(v, AUTO_FLOW_MIN, AUTO_FLOW_MAX)).apply();
    }

    static float autoRotMax(Context c) {
        return clampF(sp(c).getFloat(AUTO_ROT, AUTO_ROT_DEFAULT), AUTO_ROT_MIN, AUTO_ROT_MAX);
    }

    static void setAutoRotMax(Context c, float v) {
        sp(c).edit().putFloat(AUTO_ROT, clampF(v, AUTO_ROT_MIN, AUTO_ROT_MAX)).apply();
    }

    static float autoPeriodScale(Context c) {
        return clampF(sp(c).getFloat(AUTO_PERIOD, AUTO_PERIOD_DEFAULT), AUTO_PERIOD_MIN, AUTO_PERIOD_MAX);
    }

    static void setAutoPeriodScale(Context c, float v) {
        sp(c).edit().putFloat(AUTO_PERIOD, clampF(v, AUTO_PERIOD_MIN, AUTO_PERIOD_MAX)).apply();
    }

    static float autoShapeK(Context c) {
        return clampF(sp(c).getFloat(AUTO_SHAPE, AUTO_SHAPE_DEFAULT), AUTO_SHAPE_MIN, AUTO_SHAPE_MAX);
    }

    static void setAutoShapeK(Context c, float v) {
        sp(c).edit().putFloat(AUTO_SHAPE, clampF(v, AUTO_SHAPE_MIN, AUTO_SHAPE_MAX)).apply();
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

    static boolean tapBlackout(Context c) {
        return sp(c).getBoolean(TAP_BLACKOUT, false);
    }

    static void setTapBlackout(Context c, boolean v) {
        sp(c).edit().putBoolean(TAP_BLACKOUT, v).apply();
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

    static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    static float clampF(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
