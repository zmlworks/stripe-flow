package com.zmlworks.stripeflow;

import android.content.Context;
import android.os.Build;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Shader;
import android.view.Choreographer;
import android.view.DisplayCutout;
import android.view.View;
import android.view.WindowInsets;

/**
 * Full-screen stripe field. A 1-D repeating tile is drawn with a BitmapShader
 * whose local matrix encodes the current angle, pivot and flow offset.
 * One shader texel is one device pixel along the normal. When anti-aliasing
 * is on, the tile stores a 1 px prefiltered ramp and is sampled bilinearly.
 * An optional edge fade draws only the edge bands and corners.
 */
public final class StripeView extends View implements Choreographer.FrameCallback {
    private final Paint paint = new Paint(0);
    private final Matrix matrix = new Matrix();
    private final float[] mat = new float[9];
    private final float[] pivot = new float[2];
    private final float[] prevPivot = new float[2];
    private Bitmap tile;
    private BitmapShader shader;
    private int widthA = 1, widthB = 1;
    private float speed = Prefs.SPEED_DEFAULT;
    private int direction = Prefs.DIR_DEFAULT;
    private boolean rotate;
    private float rotDegPerSec = Prefs.ROT_DEFAULT;
    private int rotDir = Prefs.ROT_DIR_DEFAULT;
    private boolean wander;
    private boolean speedWobble;
    private boolean rotWobble;
    private int colorScheme = StripePattern.SCHEME_BW;
    private float autoFlowMax;
    private float autoRotMax;
    private float speedShapeK = Prefs.SHAPE_DEFAULT;
    private float rotShapeK = Prefs.SHAPE_DEFAULT;
    private float axisShapeK = Prefs.SHAPE_DEFAULT;
    private float hueRate = Prefs.HUE_RATE_DEFAULT;
    private float hueWobble = Prefs.HUE_WOBBLE_DEFAULT;
    private boolean colorSpecified;
    private boolean startHueSet;
    private float startHue = Prefs.HUE_START_DEFAULT;
    private float colorAH = Prefs.COLOR_A_H_DEFAULT, colorAS = Prefs.COLOR_SV_DEFAULT, colorAV = Prefs.COLOR_SV_DEFAULT;
    private float colorBH = Prefs.COLOR_B_H_DEFAULT, colorBS = Prefs.COLOR_SV_DEFAULT, colorBV = Prefs.COLOR_SV_DEFAULT;
    private int lastSpecifiedA, lastSpecifiedB;
    private boolean antiAlias;
    private float aaEdgePx = Prefs.AA_EDGE_DEFAULT;
    private boolean aaWhitePriority;
    private int edgeBlurPx;
    private float cornerScale = Prefs.EDGE_CORNER_DEFAULT;
    private boolean forceCorner;
    private int forceRadiusPx;
    private int osTl, osTr, osBr, osBl;
    private boolean blurCutout;
    private int cutoutBlurPx;
    private Rect[] cutouts = new Rect[0];
    private final EdgeFade edgeFade = new EdgeFade();
    private int cornerTl, cornerTr, cornerBr, cornerBl;
    private boolean blackout;
    private int blackoutColor = 0xFF000000;
    private float lastFadeHue = Float.NaN;
    private int lastFadeColor;
    private int[] maskPx, colorPx;
    private final float[] hsv = new float[3];
    private float lastHue = Float.NaN;
    private long wanderSeed = 1L;
    private long startNanos;
    private boolean running;
    private boolean havePivot;
    private float pivotComp;
    private float offset;
    private float angle = StripePattern.BASE_ANGLE_RAD;
    private float autoT;
    private float autoFlowOff;
    private float autoAng = StripePattern.BASE_ANGLE_RAD;
    private boolean autoInited;
    private static final float AUTO_DT = 1f / 60f;

    public StripeView(Context c) {
        super(c);
        paint.setAntiAlias(false);
        paint.setDither(false);
        paint.setFilterBitmap(false);
        applyPrefs(c);
    }

    void applyPrefs(Context c) {
        int fade = Prefs.edgeBlur(c) ? Prefs.edgeBlurWidth(c) : 0;
        long seed = System.nanoTime();
        configure(Prefs.widthA(c), Prefs.widthB(c), Prefs.speed(c), Prefs.direction(c),
                Prefs.rotate(c), Prefs.rotateSpeed(c), Prefs.rotateDir(c),
                Prefs.axisWobble(c), seed, false,
                Prefs.colorScheme(c), Prefs.hueRate(c),
                Prefs.antiAlias(c), fade, Prefs.aaEdge(c), Prefs.aaWhitePriority(c));
        setMotionWobble(Prefs.speedWobble(c), Prefs.rotWobble(c), Prefs.axisWobble(c),
                Prefs.speedShapeK(c), Prefs.rotShapeK(c), Prefs.axisShapeK(c));
        this.hueWobble = Prefs.hueWobble(c);
        this.cornerScale = Prefs.edgeCornerScale(c);
        this.forceCorner = Prefs.edgeForceCorner(c);
        this.forceRadiusPx = Prefs.edgeForceRadiusPx(c);
        this.blurCutout = Prefs.edgeCutout(c);
        this.cutoutBlurPx = Prefs.edgeCutoutWidth(c);
        this.blackoutColor = Prefs.blackoutColor(c);
        applyEffectiveCorners();
        applyColorStyle(Prefs.colorSpecified(c), Prefs.startHueSet(c), Prefs.startHue(c),
                Prefs.colorAH(c), Prefs.colorAS(c), Prefs.colorAV(c),
                Prefs.colorBH(c), Prefs.colorBS(c), Prefs.colorBV(c));
    }

    void configure(int widthA, int widthB, float speedPxPerSec, int direction,
                   boolean rotate, float rotDegPerSec, int rotDir,
                   boolean wander, long wanderSeed, boolean auto, int colorScheme) {
        configure(widthA, widthB, speedPxPerSec, direction, rotate, rotDegPerSec, rotDir,
                wander, wanderSeed, auto, colorScheme, Prefs.HUE_RATE_DEFAULT, false, 0);
    }

    void configure(int widthA, int widthB, float speedPxPerSec, int direction,
                   boolean rotate, float rotDegPerSec, int rotDir,
                   boolean wander, long wanderSeed, boolean auto, int colorScheme,
                   float hueRate) {
        configure(widthA, widthB, speedPxPerSec, direction, rotate, rotDegPerSec, rotDir,
                wander, wanderSeed, auto, colorScheme, hueRate, false, 0);
    }

    void configure(int widthA, int widthB, float speedPxPerSec, int direction,
                   boolean rotate, float rotDegPerSec, int rotDir,
                   boolean wander, long wanderSeed, boolean auto, int colorScheme,
                   float hueRate, boolean antiAlias, int edgeBlurPx) {
        configure(widthA, widthB, speedPxPerSec, direction, rotate, rotDegPerSec, rotDir,
                wander, wanderSeed, auto, colorScheme, hueRate, antiAlias, edgeBlurPx,
                Prefs.AA_EDGE_DEFAULT, false);
    }

    void configure(int widthA, int widthB, float speedPxPerSec, int direction,
                   boolean rotate, float rotDegPerSec, int rotDir,
                   boolean wander, long wanderSeed, boolean auto, int colorScheme,
                   float hueRate, boolean antiAlias, int edgeBlurPx,
                   float aaEdgePx, boolean aaWhitePriority) {
        this.colorScheme = colorScheme == StripePattern.SCHEME_COLOR
                ? StripePattern.SCHEME_COLOR : StripePattern.SCHEME_BW;
        this.hueRate = Prefs.clampF(hueRate, Prefs.HUE_RATE_MIN, Prefs.HUE_RATE_MAX);
        this.hueWobble = Prefs.HUE_WOBBLE_DEFAULT;
        this.speedShapeK = Prefs.SHAPE_DEFAULT;
        this.rotShapeK = Prefs.SHAPE_DEFAULT;
        this.axisShapeK = Prefs.SHAPE_DEFAULT;
        this.colorSpecified = false;
        this.startHueSet = false;
        this.startHue = Prefs.HUE_START_DEFAULT;
        this.colorAH = Prefs.COLOR_A_H_DEFAULT;
        this.colorAS = Prefs.COLOR_SV_DEFAULT;
        this.colorAV = Prefs.COLOR_SV_DEFAULT;
        this.colorBH = Prefs.COLOR_B_H_DEFAULT;
        this.colorBS = Prefs.COLOR_SV_DEFAULT;
        this.colorBV = Prefs.COLOR_SV_DEFAULT;
        this.lastSpecifiedA = 0;
        this.lastSpecifiedB = 0;
        this.widthA = Prefs.clamp(widthA, Prefs.WIDTH_MIN, Prefs.WIDTH_MAX);
        this.widthB = Prefs.clamp(widthB, Prefs.WIDTH_MIN, Prefs.WIDTH_MAX);
        this.antiAlias = antiAlias;
        this.aaEdgePx = Prefs.clampF(aaEdgePx, Prefs.AA_EDGE_MIN, Prefs.AA_EDGE_MAX);
        this.aaWhitePriority = aaWhitePriority;
        this.edgeBlurPx = Prefs.clamp(edgeBlurPx, Prefs.EDGE_BLUR_MIN, Prefs.EDGE_BLUR_MAX);
        this.speed = speedPxPerSec;
        this.wanderSeed = wanderSeed;
        if (direction == Prefs.DIR_RANDOM) {
            this.direction = (wanderSeed & 1L) == 0L ? 1 : -1;
        } else {
            this.direction = direction >= 0 ? 1 : -1;
        }
        this.rotate = rotate || auto;
        this.rotDegPerSec = Prefs.clampF(rotDegPerSec, Prefs.ROT_MIN, Prefs.ROT_MAX);
        this.rotDir = rotDir < 0 ? Prefs.ROT_CCW : Prefs.ROT_CW;
        this.wander = wander || auto;
        this.speedWobble = auto;
        this.rotWobble = auto;
        this.autoFlowMax = this.speed;
        this.autoRotMax = this.rotDegPerSec;
        if (tile != null) tile.recycle();
        tile = StripePattern.tile(this.widthA, this.widthB, this.antiAlias,
                this.aaEdgePx, this.aaWhitePriority);
        int n = tile.getWidth() * tile.getHeight();
        if (maskPx == null || maskPx.length != n) {
            maskPx = new int[n];
            colorPx = new int[n];
        }
        tile.getPixels(maskPx, 0, tile.getWidth(), 0, 0, tile.getWidth(), tile.getHeight());
        shader = new BitmapShader(tile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        paint.setShader(shader);
        paint.setFilterBitmap(this.antiAlias);
        paint.setAntiAlias(false);
        havePivot = false;
        pivotComp = 0f;
        lastHue = Float.NaN;
        resetAutoMotion();
        lastFadeHue = Float.NaN;
        applyHueAt(0f);
        if (colorScheme != StripePattern.SCHEME_COLOR) syncEdgeFadeColor(0f, true);
        applyPose(this.angle, Float.NaN, Float.NaN, this.offset);
    }

    /**
     * Pose the pattern directly (tests and still frames). Skips time integration
     * and pivot compensation.
     */
    void setState(float angleRad, float px, float py, float offsetPx) {
        this.angle = angleRad;
        this.offset = StripePattern.wrap(offsetPx, StripePattern.period(widthA, widthB));
        this.pivot[0] = px;
        this.pivot[1] = py;
        applyMatrix(angleRad, px, py, this.offset);
        invalidate();
    }

    /**
     * Advance the animation to {@code elapsedNanos} after start. Used by the
     * frame callback and by tests that want the integrated motion.
     */
    void setElapsedNanos(long elapsedNanos) {
        float t = elapsedNanos / 1_000_000_000f;
        if (t < 0f) t = 0f;
        int vw = Math.max(1, getWidth()), vh = Math.max(1, getHeight());
        if (speedWobble || rotWobble) advanceAuto(t);
        float flowOff = speedWobble ? autoFlowOff : (direction >= 0 ? 1f : -1f) * speed * t;
        float ang;
        if (rotWobble) {
            ang = autoAng;
        } else {
            ang = StripePattern.BASE_ANGLE_RAD;
            if (rotate) {
                ang += rotDir * (float) Math.toRadians(rotDegPerSec) * t;
            }
        }
        if (wander) {
            PivotWander.position(t, vw, vh, wanderSeed, pivot, axisShapeK);
        } else {
            pivot[0] = vw / 2f;
            pivot[1] = vh / 2f;
        }
        if (!havePivot) {
            prevPivot[0] = pivot[0];
            prevPivot[1] = pivot[1];
            havePivot = true;
        } else {
            pivotComp += StripePattern.pivotCompDelta(
                    prevPivot[0], prevPivot[1], pivot[0], pivot[1], ang);
            prevPivot[0] = pivot[0];
            prevPivot[1] = pivot[1];
        }
        float off = StripePattern.wrap(flowOff + pivotComp, StripePattern.period(widthA, widthB));
        this.angle = ang;
        this.offset = off;
        applyHueAt(t);
        applyMatrix(ang, pivot[0], pivot[1], off);
        invalidate();
    }

    float offset() { return offset; }
    float angle() { return angle; }
    float pivotX() { return pivot[0]; }
    float pivotY() { return pivot[1]; }
    float hue() { return lastHue; }
    int colorScheme() { return colorScheme; }
    boolean antiAlias() { return antiAlias; }
    float aaEdgePx() { return aaEdgePx; }
    boolean aaWhitePriority() { return aaWhitePriority; }

    void setMotionWobble(boolean speedOn, boolean rotOn, boolean axisOn,
                         float speedK, float rotK, float axisK) {
        this.speedWobble = speedOn;
        this.rotWobble = rotOn;
        this.wander = axisOn;
        this.speedShapeK = Prefs.clampF(speedK, Prefs.SHAPE_MIN, Prefs.SHAPE_MAX);
        this.rotShapeK = Prefs.clampF(rotK, Prefs.SHAPE_MIN, Prefs.SHAPE_MAX);
        this.axisShapeK = Prefs.clampF(axisK, Prefs.SHAPE_MIN, Prefs.SHAPE_MAX);
        this.autoFlowMax = this.speed;
        this.autoRotMax = this.rotDegPerSec;
        if (rotOn) this.rotate = true;
        resetAutoMotion();
    }

    void setHueWobble(float deg) {
        hueWobble = Prefs.clampF(deg, Prefs.HUE_WOBBLE_MIN, Prefs.HUE_WOBBLE_MAX);
    }

    int edgeBlurPx() { return edgeBlurPx; }
    boolean filterBitmap() { return paint.isFilterBitmap(); }
    boolean blackout() { return blackout; }
    boolean running() { return running; }
    int fadeColor() { return edgeFade.color(); }
    int cornerTl() { return cornerTl; }
    int cornerTr() { return cornerTr; }
    int cornerBr() { return cornerBr; }
    int cornerBl() { return cornerBl; }

    /**
     * Colour-mode style: specified A/B (no drift), or auto complementary
     * pair with an optional fixed starting hue.
     */
    void applyColorStyle(boolean specified, boolean startHueSet, float startHue,
                         float aH, float aS, float aV, float bH, float bS, float bV) {
        this.colorSpecified = specified;
        this.startHueSet = startHueSet;
        this.startHue = StripePattern.wrapHue(startHue);
        this.colorAH = StripePattern.wrapHue(aH);
        this.colorAS = Prefs.clampF(aS, 0f, 1f);
        this.colorAV = Prefs.clampF(aV, 0f, 1f);
        this.colorBH = StripePattern.wrapHue(bH);
        this.colorBS = Prefs.clampF(bS, 0f, 1f);
        this.colorBV = Prefs.clampF(bV, 0f, 1f);
        lastHue = Float.NaN;
        lastFadeHue = Float.NaN;
        lastSpecifiedA = 0;
        lastSpecifiedB = 0;
        applyHueAt(0f);
        if (colorScheme != StripePattern.SCHEME_COLOR) syncEdgeFadeColor(0f, true);
        else if (colorSpecified) applySpecifiedColors(true);
        invalidate();
    }

    private void applyHueAt(float t) {
        if (colorScheme != StripePattern.SCHEME_COLOR) return;
        if (colorSpecified) {
            applySpecifiedColors(false);
            return;
        }
        float h0 = startHueSet ? startHue : HueDrift.startHue(wanderSeed);
        applyHue(HueDrift.hueDeg(t, wanderSeed, hueRate, h0, hueWobble));
    }

    private void applySpecifiedColors(boolean force) {
        if (maskPx == null || tile == null) return;
        int c0 = StripePattern.colorAtHsv(colorAH, colorAS, colorAV, hsv);
        int c1 = StripePattern.colorAtHsv(colorBH, colorBS, colorBV, hsv);
        if (!force && lastSpecifiedA == c0 && lastSpecifiedB == c1 && !Float.isNaN(lastHue)) return;
        lastSpecifiedA = c0;
        lastSpecifiedB = c1;
        lastHue = 0f;
        for (int i = 0; i < maskPx.length; i++) {
            colorPx[i] = StripePattern.mixColors(c1, c0, maskPx[i]);
        }
        tile.setPixels(colorPx, 0, tile.getWidth(), 0, 0, tile.getWidth(), tile.getHeight());
        syncEdgeFadeColor(0f, true);
    }

    /** Recolour the existing tile in place. No allocation after the first configure. */
    private void applyHue(float hueDeg) {
        if (colorScheme != StripePattern.SCHEME_COLOR) return;
        if (maskPx == null || tile == null) return;
        if (!Float.isNaN(lastHue) && hueDeg == lastHue) return;
        lastHue = hueDeg;
        int c0 = StripePattern.colorAtHue(hueDeg, hsv);
        int c1 = StripePattern.colorAtHue(hueDeg + 180f, hsv);
        for (int i = 0; i < maskPx.length; i++) {
            colorPx[i] = StripePattern.mixColors(c1, c0, maskPx[i]);
        }
        tile.setPixels(colorPx, 0, tile.getWidth(), 0, 0, tile.getWidth(), tile.getHeight());
        syncEdgeFadeColor(hueDeg, false);
    }


    private void resetAutoMotion() {
        autoT = 0f;
        autoFlowOff = 0f;
        autoAng = StripePattern.BASE_ANGLE_RAD;
        autoInited = true;
    }

    /** Mid-point Euler from the last time up to {@code t}, in 1/60 s steps. */
    private void advanceAuto(float t) {
        if (!autoInited || t < autoT) resetAutoMotion();
        while (t - autoT > AUTO_DT) stepAuto(AUTO_DT);
        float rem = t - autoT;
        if (rem > 0f) stepAuto(rem);
    }

    private void stepAuto(float dt) {
        float mid = autoT + 0.5f * dt;
        if (speedWobble) {
            autoFlowOff += SmoothDrift.flowSpeed(mid, wanderSeed, autoFlowMax, speedShapeK, 1f) * dt;
        }
        if (rotWobble) {
            autoAng += (float) Math.toRadians(
                    SmoothDrift.rotSpeed(mid, wanderSeed, autoRotMax, rotShapeK, 1f)) * dt;
        }
        autoT += dt;
    }

    private void applyPose(float angleRad, float px, float py, float offsetPx) {
        int vw = getWidth(), vh = getHeight();
        if (Float.isNaN(px)) px = (vw > 0 ? vw : 1) / 2f;
        if (Float.isNaN(py)) py = (vh > 0 ? vh : 1) / 2f;
        this.angle = angleRad;
        this.offset = StripePattern.wrap(offsetPx, StripePattern.period(widthA, widthB));
        this.pivot[0] = px;
        this.pivot[1] = py;
        applyMatrix(this.angle, px, py, this.offset);
        invalidate();
    }

    private void applyMatrix(float angleRad, float px, float py, float offsetPx) {
        float c = (float) Math.cos(angleRad), s = (float) Math.sin(angleRad);
        // sx = c*(x-px) + s*(y-py) + offset
        mat[0] = c;  mat[1] = s;  mat[2] = offsetPx - c * px - s * py;
        mat[3] = -s; mat[4] = c;  mat[5] = s * px - c * py;
        mat[6] = 0f; mat[7] = 0f; mat[8] = 1f;
        matrix.setValues(mat);
        if (shader != null) shader.setLocalMatrix(matrix);
    }

    void setBlackout(boolean on) {
        if (on == blackout) {
            invalidate();
            return;
        }
        blackout = on;
        if (on) setRunning(false);
        invalidate();
    }

    void setCornerRadii(int tl, int tr, int br, int bl) {
        tl = Math.max(0, tl);
        tr = Math.max(0, tr);
        br = Math.max(0, br);
        bl = Math.max(0, bl);
        if (tl == cornerTl && tr == cornerTr && br == cornerBr && bl == cornerBl) return;
        cornerTl = tl;
        cornerTr = tr;
        cornerBr = br;
        cornerBl = bl;
        invalidate();
    }

    void applyRoundedCorners(WindowInsets insets) {
        if (insets != null) {
            int[] r = DisplayCorners.radii(insets);
            osTl = r[0];
            osTr = r[1];
            osBr = r[2];
            osBl = r[3];
        }
        applyEffectiveCorners();
    }

    void applyEffectiveCorners() {
        if (forceCorner) {
            int r = Math.max(0, forceRadiusPx);
            setCornerRadii(r, r, r, r);
        } else {
            setCornerRadii(scaled(osTl), scaled(osTr), scaled(osBr), scaled(osBl));
        }
    }

    private int scaled(int osPx) {
        return Math.max(0, Math.round(osPx * cornerScale));
    }

    void setCornerScale(float scale) {
        float s = Prefs.clampF(scale, Prefs.EDGE_CORNER_MIN, Prefs.EDGE_CORNER_MAX);
        if (s == cornerScale) return;
        cornerScale = s;
        applyEffectiveCorners();
    }

    void setForceCorner(boolean on, int radiusPx) {
        int r = Math.max(0, radiusPx);
        if (on == forceCorner && r == forceRadiusPx) return;
        forceCorner = on;
        forceRadiusPx = r;
        applyEffectiveCorners();
    }

    void setBlurCutout(boolean on) {
        if (on == blurCutout) return;
        blurCutout = on;
        if (!on) cutouts = new Rect[0];
        invalidate();
    }

    void setCutoutBlurPx(int px) {
        int v = Prefs.clamp(px, Prefs.EDGE_BLUR_MIN, Prefs.EDGE_BLUR_MAX);
        if (v == cutoutBlurPx) return;
        cutoutBlurPx = v;
        invalidate();
    }

    int cutoutBlurPx() { return cutoutBlurPx; }

    void setCutouts(Rect[] rects) {
        if (rects == null || rects.length == 0) {
            if (cutouts.length == 0) return;
            cutouts = new Rect[0];
            invalidate();
            return;
        }
        Rect[] next = new Rect[rects.length];
        for (int i = 0; i < rects.length; i++) next[i] = new Rect(rects[i]);
        cutouts = next;
        invalidate();
    }

    void setBlackoutColor(int color) {
        int c = 0xFF000000 | color;
        if (c == blackoutColor) return;
        blackoutColor = c;
        if (blackout) invalidate();
    }

    int blackoutColor() { return blackoutColor; }

    private void syncEdgeFadeColor(float hueDeg, boolean force) {
        int colA, colB;
        if (colorScheme == StripePattern.SCHEME_COLOR) {
            if (colorSpecified) {
                colA = StripePattern.colorAtHsv(colorAH, colorAS, colorAV, hsv);
                colB = StripePattern.colorAtHsv(colorBH, colorBS, colorBV, hsv);
            } else {
                if (!force && !Float.isNaN(lastFadeHue)
                        && StripePattern.hueDelta(lastFadeHue, hueDeg) < 1f) {
                    return;
                }
                lastFadeHue = hueDeg;
                colA = StripePattern.colorAtHue(hueDeg, hsv);
                colB = StripePattern.colorAtHue(hueDeg + 180f, hsv);
            }
        } else {
            colA = StripePattern.WHITE;
            colB = StripePattern.BLACK;
        }
        int mix = StripePattern.perceivedMix(colA, colB, widthA, widthB);
        if (!force && mix == lastFadeColor) return;
        lastFadeColor = mix;
        edgeFade.setColor(mix);
    }

    void setRunning(boolean run) {
        if (blackout) run = false;
        if (run == running) return;
        running = run;
        if (run) {
            startNanos = System.nanoTime();
            havePivot = false;
            pivotComp = 0f;
            resetAutoMotion();
            if (liveFrames()) Choreographer.getInstance().postFrameCallback(this);
        } else {
            Choreographer.getInstance().removeFrameCallback(this);
        }
    }

    /**
     * Robolectric drains posted Choreographer callbacks until the queue is empty,
     * so a self-posting frame loop would never return from Activity setup.
     * Tests drive the pattern with {@link #setState} or {@link #setElapsedNanos}.
     */
    private static boolean liveFrames() {
        return !"robolectric".equals(Build.FINGERPRINT);
    }

    @Override public void doFrame(long frameTimeNanos) {
        if (!running) return;
        setElapsedNanos(frameTimeNanos - startNanos);
        if (running && liveFrames()) Choreographer.getInstance().postFrameCallback(this);
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        havePivot = false;
    }

    @Override public WindowInsets onApplyWindowInsets(WindowInsets insets) {
        applyRoundedCorners(insets);
        applyCutouts(insets);
        return super.onApplyWindowInsets(insets);
    }

    void applyCutouts(WindowInsets insets) {
        if (!blurCutout || insets == null || Build.VERSION.SDK_INT < 28) {
            setCutouts(null);
            return;
        }
        DisplayCutout cut = insets.getDisplayCutout();
        if (cut == null) {
            setCutouts(null);
            return;
        }
        java.util.List<Rect> list = cut.getBoundingRects();
        if (list == null || list.isEmpty()) {
            setCutouts(null);
            return;
        }
        setCutouts(list.toArray(new Rect[0]));
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        setRunning(true);
    }

    @Override protected void onDetachedFromWindow() {
        setRunning(false);
        super.onDetachedFromWindow();
    }

    @Override protected void onDraw(Canvas c) {
        if (blackout) {
            c.drawColor(blackoutColor);
            return;
        }
        c.drawPaint(paint);
        int cFade = blurCutout ? cutoutBlurPx : 0;
        if (edgeBlurPx > 0 || cFade > 0) {
            int vw = getWidth(), vh = getHeight();
            edgeFade.ensure(vw, vh, edgeBlurPx, cornerTl, cornerTr, cornerBr, cornerBl,
                    blurCutout ? cutouts : null, cFade);
            if (edgeFade.color() == 0) syncEdgeFadeColor(Float.isNaN(lastHue) ? 0f : lastHue, true);
            edgeFade.draw(c);
        }
    }
}
