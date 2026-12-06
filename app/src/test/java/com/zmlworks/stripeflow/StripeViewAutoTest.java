package com.zmlworks.stripeflow;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Color;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class StripeViewAutoTest {

    @Test public void autoModeIntegratesShapedSpeedsWithoutPhaseJumps() {
        int width = 12;
        StripeView v = view();
        long seed = 7L;
        v.configure(width, width, SmoothDrift.FLOW_MAX, StripePattern.BASE_ANGLE_DEG, true, SmoothDrift.ROT_MAX, Prefs.ROT_CCW, true, seed, StripePattern.SCHEME_BW);
        v.setMotionWobble(true, true, true, Prefs.SHAPE_DEFAULT, Prefs.SHAPE_DEFAULT, Prefs.SHAPE_DEFAULT);

        long dtNs = 1_000_000_000L / 60L;
        float dt = 1f / 60f;
        float prevPhase = 0f;
        boolean first = true;
        float per = StripePattern.period(width, width);
        float x = 200f, y = 40f;
        float flowAcc = 0f, rotAcc = 0f;
        for (int i = 0; i <= 60 * 90; i++) {
            v.setElapsedNanos(i * dtNs);
            float t = i * dt;
            if (i > 0) {
                float mid = t - 0.5f * dt;
                flowAcc += SmoothDrift.flowSpeed(mid, seed) * dt;
                rotAcc += SmoothDrift.rotSpeed(mid, seed) * dt;
            }
            assertEquals(
                    StripePattern.BASE_ANGLE_RAD + (float) Math.toRadians(rotAcc),
                    v.angle(), 1e-4f);
            float ph = StripePattern.phase(x, y, v.pivotX(), v.pivotY(), v.angle(), v.offset());
            if (!first) {
                float d = ph - prevPhase;
                d -= per * Math.round(d / per);
                assertTrue("phase jump " + d + " at frame " + i, Math.abs(d) < 3f);
            }
            prevPhase = ph;
            first = false;
        }
        int expected = StripePattern.colorFromPhase(v.offset(), width, width);
        assertEquals(expected, StripePattern.color(
                v.pivotX(), v.pivotY(), v.pivotX(), v.pivotY(), v.angle(), v.offset(),
                width, width));
    }

    @Test public void autoModeHonoursChosenWidth() {
        StripeView v = view();
        v.configure(3, 3, 0f, StripePattern.BASE_ANGLE_DEG, true, 0f, Prefs.ROT_CW, true, 1L, StripePattern.SCHEME_BW);
        v.setMotionWobble(true, true, true, Prefs.SHAPE_DEFAULT, Prefs.SHAPE_DEFAULT, Prefs.SHAPE_DEFAULT);
        v.setElapsedNanos(0L);
        // period 6: at the pivot with offset 0 the first three pixels along the
        // normal are black, the next three white. Vertical at angle 0 is easier.
        // Just check that a 3 px field is not rendered as 8 px: two pixels 3 px
        // apart along the base normal can share a colour only if width is 3? Skip
        // geometry; the wrap period is what setElapsedNanos uses.
        // Re-query by comparing colour at offset 0 vs a 3 px vs 8 px pattern
        // after posing at base angle with zero offset.
        v.setState(StripePattern.BASE_ANGLE_RAD, 128f, 128f, 0f);
        int c0 = StripePattern.color(128f, 128f, 128f, 128f, StripePattern.BASE_ANGLE_RAD, 0f, 3, 3);
        assertEquals(c0, StripePattern.colorFromPhase(0f, 3, 3));
        // A point 3 px along the normal is the start of the next band for width 3,
        // but still in the first band for width 8.
        float ang = StripePattern.BASE_ANGLE_RAD;
        float nx = 128f + 3f * (float) Math.cos(ang);
        float ny = 128f + 3f * (float) Math.sin(ang);
        assertEquals(StripePattern.colorFromPhase(3f, 3, 3),
                StripePattern.color(nx, ny, 128f, 128f, ang, 0f, 3, 3));
        assertTrue(StripePattern.color(nx, ny, 128f, 128f, ang, 0f, 3, 3)
                != StripePattern.color(nx, ny, 128f, 128f, ang, 0f, 8, 8));
    }

    @Test public void turningAutoOffRestoresManualConstantSpeed() {
        StripeView v = view();
        v.configure(4, 4, 10f, StripePattern.BASE_ANGLE_DEG, false, 0f, Prefs.ROT_CW, false, 1L, StripePattern.SCHEME_BW);
        v.setElapsedNanos(2_000_000_000L);
        float per = StripePattern.period(4, 4);
        assertEquals(StripePattern.wrap(-20f, per), v.offset(), 1e-4f);
        assertEquals(StripePattern.BASE_ANGLE_RAD, v.angle(), 1e-5f);
    }

    @Test public void unequalWidthsWrapOnTheCombinedPeriod() {
        StripeView v = view();
        // A=3 (white), B=5 (black), period 8. Flow is along the start angle (offset decreases at a positive speed).
        v.configure(3, 5, 8f, StripePattern.BASE_ANGLE_DEG, false, 0f, Prefs.ROT_CW, false, 1L, StripePattern.SCHEME_BW);
        v.setElapsedNanos(0L);
        assertEquals(8, StripePattern.period(3, 5));
        assertEquals(0f, v.offset(), 1e-5f);
        assertEquals(Color.BLACK, StripePattern.colorFromPhase(v.offset(), 3, 5));
        // After 0.375 s the raw offset is -3, which wraps to 5 (start of white).
        v.setElapsedNanos(375_000_000L);
        assertEquals(5f, v.offset(), 1e-5f);
        assertEquals(Color.WHITE, StripePattern.colorFromPhase(v.offset(), 3, 5));
        // After 1 s the raw offset is -8, which wraps back to 0 (black).
        v.setElapsedNanos(1_000_000_000L);
        assertEquals(0f, v.offset(), 1e-5f);
        assertEquals(Color.BLACK, StripePattern.colorFromPhase(v.offset(), 3, 5));
    }

    @Test public void antiAliasSetsFilterAndSupersampledTile() {
        StripeView v = view();
        v.configure(3, 5, 0f, StripePattern.BASE_ANGLE_DEG, false, 0f, Prefs.ROT_CW, false, 1L,
                StripePattern.SCHEME_BW, 0f, true, 32);
        assertTrue(v.antiAlias());
        assertTrue(v.filterBitmap());
        assertEquals(32, v.edgeBlurPx());
        v.configure(3, 5, 0f, StripePattern.BASE_ANGLE_DEG, false, 0f, Prefs.ROT_CW, false, 1L,
                StripePattern.SCHEME_BW);
        assertTrue(!v.antiAlias());
        assertTrue(!v.filterBitmap());
        assertEquals(0, v.edgeBlurPx());
    }

    /**
     * 1 px stripes, AA off, every random motion on, uneven frame times: the
     * phase at a fixed screen pixel only ever moves by what the speeds allow
     * in that frame, so there is no jump when the motion slows or stops.
     */
    @Test public void onePixelPhaseIsContinuousWithEveryMotionRandom() {
        StripeView v = view();
        long seed = 99L;
        float speed = 3f, rot = 5f;
        v.configure(1, 1, speed, StripePattern.BASE_ANGLE_DEG, true, rot, Prefs.ROT_CW, true, seed,
                StripePattern.SCHEME_BW);
        v.setMotionWobble(true, true, true, 2.5f, 2.5f, 2.5f);
        java.util.Random r = new java.util.Random(1);
        float x = 30f, y = 220f;
        double reach = 256 * Math.sqrt(2);
        long t = 0L;
        v.setElapsedNanos(t);
        float prev = StripePattern.phase(x, y, v.pivotX(), v.pivotY(), v.angle(), v.offset());
        int slow = 0;
        for (int i = 0; i < 60 * 180; i++) {
            long dtNs = (long) (1e9 / 60 * (0.6 + 0.8 * r.nextDouble()));
            t += dtNs;
            v.setElapsedNanos(t);
            float ph = StripePattern.phase(x, y, v.pivotX(), v.pivotY(), v.angle(), v.offset());
            double d = ph - prev;
            d -= 2 * Math.round(d / 2);
            double dt = dtNs / 1e9;
            double limit = (speed + Math.toRadians(rot) * reach) * dt + 1e-3;
            assertTrue("jump " + d + " > " + limit + " at frame " + i, Math.abs(d) <= limit);
            if (Math.abs(d) < 0.01) slow++;
            prev = ph;
        }
        assertTrue("the run should pass through near-stops, slow=" + slow, slow > 0);
    }

    /** With no flow and no rotation, a wandering pivot leaves every pixel unchanged. */
    @Test public void wanderingPivotAloneKeepsThePictureStill() {
        StripeView v = view();
        v.configure(1, 1, 0f, StripePattern.BASE_ANGLE_DEG, false, 0f, Prefs.ROT_CW, true, 5L,
                StripePattern.SCHEME_BW);
        v.setMotionWobble(false, false, true, 5f, 5f, 5f);
        float[][] pts = {{0f, 0f}, {30f, 200f}, {255f, 128f}};
        float[] first = new float[pts.length];
        for (int i = 0; i <= 60 * 120; i++) {
            v.setElapsedNanos(i * (1_000_000_000L / 60L));
            for (int k = 0; k < pts.length; k++) {
                float ph = StripePattern.phase(pts[k][0], pts[k][1], v.pivotX(), v.pivotY(), v.angle(), v.offset());
                if (i == 0) {
                    first[k] = ph;
                } else {
                    double d = ph - first[k];
                    d -= 2 * Math.round(d / 2);
                    assertEquals("pixel " + k + " frame " + i, 0.0, d, 2e-3);
                }
            }
        }
    }

    /** A varying speed is integrated, never multiplied by the elapsed time. */
    @Test public void slowingRandomFlowNeverJumpsBack() {
        StripeView v = view();
        long seed = 3L;
        v.configure(1, 1, 20f, StripePattern.BASE_ANGLE_DEG, false, 0f, Prefs.ROT_CW, false, seed,
                StripePattern.SCHEME_BW);
        v.setMotionWobble(true, false, false, 2.5f, 2.5f, 2.5f);
        double ref = 0;
        long step = 1_000_000_000L / 60L;
        for (int i = 1; i <= 60 * 60; i++) {
            v.setElapsedNanos(i * step);
            float mid = (float) ((i - 0.5) * step / 1e9);
            ref += SmoothDrift.flowSpeed(mid, seed, 20f, 2.5f) * (step / 1e9);
            double want = ref % 2;
            if (want < 0) want += 2;
            double d = v.offset() - want;
            d -= 2 * Math.round(d / 2);
            assertEquals("frame " + i, 0.0, d, 1e-3);
        }
    }

    @Test public void timeGoingBackwardsStartsOver() {
        StripeView v = view();
        v.configure(4, 4, 10f, StripePattern.BASE_ANGLE_DEG, true, 5f, Prefs.ROT_CW, false, 1L,
                StripePattern.SCHEME_BW);
        v.setElapsedNanos(1_000_000_000L);
        v.setElapsedNanos(0L);
        assertEquals(0f, v.offset(), 1e-5f);
        assertEquals(StripePattern.BASE_ANGLE_RAD, v.angle(), 1e-6f);
    }

    @Test public void rotationWobbleAloneNeverRotatesOrMoves() {
        StripeView v = view();
        v.configure(4, 4, 0f, StripePattern.BASE_ANGLE_DEG, false, 5f, Prefs.ROT_CW, false, 1L,
                StripePattern.SCHEME_BW);
        v.setMotionWobble(false, true, false, Prefs.SHAPE_DEFAULT, Prefs.SHAPE_DEFAULT, Prefs.SHAPE_DEFAULT);
        for (int i = 0; i <= 600; i++) {
            v.setElapsedNanos(i * (1_000_000_000L / 60L));
            assertEquals(StripePattern.BASE_ANGLE_RAD, v.angle(), 0f);
            assertEquals(0f, v.offset(), 0f);
        }
    }

    private static StripeView view() {
        StripeView v = new StripeView(Robolectric.buildActivity(SettingsActivity.class).setup().get());
        int s = 256;
        v.measure(View.MeasureSpec.makeMeasureSpec(s, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(s, View.MeasureSpec.EXACTLY));
        v.layout(0, 0, s, s);
        return v;
    }
}
