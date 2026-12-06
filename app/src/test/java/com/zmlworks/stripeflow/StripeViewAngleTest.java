package com.zmlworks.stripeflow;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;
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
public class StripeViewAngleTest {

    /**
     * 0° and 180° are vertical stripes (same orientation) but travel opposite
     * ways: 0° to the right, 180° to the left. 90° and 270° are horizontal,
     * travelling down and up. 45° travels down-right, as the old default did.
     */
    @Test public void zeroAnd180ShareOrientationAndTravelOppositeWays() {
        assertEquals(+1, travelSign(0f, true));
        assertEquals(-1, travelSign(180f, true));
        assertEquals(+1, travelSign(90f, false));
        assertEquals(-1, travelSign(270f, false));
        assertTrue(travelSign(45f, true, 2, 10, 40) > 0 && travelSign(45f, false, 2, 10, 40) > 0);
        assertTrue(travelSign(225f, true, 2, 10, 40) < 0 && travelSign(225f, false, 2, 10, 40) < 0);
    }

    @Test public void rotationAndFlowStartFromTheChosenAngle() {
        StripeView v = view(0f, 30f, true, 10f);
        assertEquals(Math.toRadians(30), v.angle(), 1e-5);
        v.setElapsedNanos(2_000_000_000L);
        // Clockwise on screen is +angle; 2 s at 10 °/s from 30° is 50°.
        assertEquals(Math.toRadians(50), v.angle(), 1e-4);
        // Offset still advances along the (rotating) normal at 8 px/s.
        assertEquals(StripePattern.wrap(-16f, 16), v.offset(), 1e-3f);
    }

    @Test public void applyPrefsUsesTheStoredStartAngle() {
        android.content.Context c = org.robolectric.RuntimeEnvironment.getApplication();
        Prefs.sp(c).edit().clear().commit();
        Prefs.setStartAngle(c, 12);
        Prefs.setAngleRandom(c, false);
        Prefs.setSpeed(c, 0);
        StripeView v = new StripeView(Robolectric.buildActivity(SettingsActivity.class).setup().get());
        v.measure(View.MeasureSpec.makeMeasureSpec(64, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(64, View.MeasureSpec.EXACTLY));
        v.layout(0, 0, 64, 64);
        assertEquals(Math.toRadians(12), v.angle(), 1e-5);
    }

    /** +1 if the pattern moved toward larger x (or y), -1 if toward smaller. */
    private static int travelSign(float startDeg, boolean alongX) {
        return travelSign(startDeg, alongX, 4, 6, 8);
    }

    private static int travelSign(float startDeg, boolean alongX, int min, int max, int maxErr) {
        int w = 160, h = 160;
        float speed = 20f;
        long dt = 250_000_000L; // 0.25 s → 5 px
        StripeView v = view(3, 13, speed, startDeg, false, 0f);
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        int n = alongX ? w : h;
        int[] a = new int[n], b = new int[n];
        fill(v, bmp, 0L);
        readLine(bmp, a, alongX);
        fill(v, bmp, dt);
        readLine(bmp, b, alongX);
        // img1(i) ≈ img0(i - shift): a positive shift moves the picture toward larger coordinates.
        int best = 0, bestErr = Integer.MAX_VALUE;
        for (int sh = -12; sh <= 12; sh++) {
            if (sh == 0) continue;
            int err = 0, mid = 24, lim = n - 24;
            for (int i = mid; i < lim; i++) if (b[i] != a[i - sh]) err++;
            if (err < bestErr || (err == bestErr && Math.abs(sh) < Math.abs(best))) { bestErr = err; best = sh; }
        }
        assertTrue("angle " + startDeg + " shift " + best + " err " + bestErr,
                Math.abs(best) >= min && Math.abs(best) <= max && bestErr <= maxErr);
        return best > 0 ? 1 : -1;
    }

    private static void fill(StripeView v, Bitmap bmp, long nanos) {
        v.setElapsedNanos(nanos);
        bmp.eraseColor(0);
        v.draw(new Canvas(bmp));
    }

    private static void readLine(Bitmap bmp, int[] line, boolean alongX) {
        if (alongX) bmp.getPixels(line, 0, bmp.getWidth(), 0, bmp.getHeight() / 2, bmp.getWidth(), 1);
        else {
            int x = bmp.getWidth() / 2, h = bmp.getHeight();
            for (int y = 0; y < h; y++) line[y] = bmp.getPixel(x, y);
        }
    }

    private static StripeView view(float speed, float startDeg, boolean rotate, float rot) {
        return view(8, 8, speed, startDeg, rotate, rot);
    }

    private static StripeView view(int wa, int wb, float speed, float startDeg, boolean rotate, float rot) {
        StripeView v = new StripeView(Robolectric.buildActivity(SettingsActivity.class).setup().get());
        int w = 160, h = 160;
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        v.layout(0, 0, w, h);
        v.configure(wa, wb, speed, startDeg, rotate, rot, Prefs.ROT_CW, false, 1L,
                StripePattern.SCHEME_BW);
        return v;
    }
}
