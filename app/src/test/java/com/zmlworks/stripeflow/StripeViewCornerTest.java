package com.zmlworks.stripeflow;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;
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
public class StripeViewCornerTest {

    @Test public void forcedRadiusAppliesWhenOsRadiusIsZero() {
        StripeView v = newView(24);
        assertEquals(0, v.cornerTl());
        v.setForceCorner(true, 40);
        assertEquals(40, v.cornerTl());
        assertEquals(40, v.cornerTr());
        assertEquals(40, v.cornerBr());
        assertEquals(40, v.cornerBl());
        v.setForceCorner(false, 40);
        // OS radii were never reported, so turning force off returns to 0
        // (scale has nothing to multiply).
        assertEquals(0, v.cornerTl());
    }

    @Test public void forcedCornersAreDrawnEvenWhenOsRadiusIsZero() {
        int s = 160, blur = 24, r = 48;
        StripeView v = newView(blur);
        v.setForceCorner(true, r);
        v.measure(View.MeasureSpec.makeMeasureSpec(s, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(s, View.MeasureSpec.EXACTLY));
        v.layout(0, 0, s, s);
        v.setState(0f, 0f, 0f, 0f);
        Bitmap forced = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        v.draw(new Canvas(forced));
        v.setForceCorner(false, r);
        Bitmap square = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        v.draw(new Canvas(square));
        int mix = StripePattern.perceivedMix(Color.WHITE, Color.BLACK, 8, 8);
        // (26, 26): with r=0 and blur=24 this is past the straight-edge fade,
        // so the stripe shows. With a forced 48 px corner it sits in the pocket.
        int xf = forced.getPixel(26, 26) | 0;
        int xs = square.getPixel(26, 26) | 0;
        assertTrue("square corner should leave (28,28) as a stripe, px="
                + Integer.toHexString(xs), xs == Color.WHITE || xs == Color.BLACK);
        assertTrue("forced corner should fade (28,28), px=" + Integer.toHexString(xf),
                xf != Color.WHITE && xf != Color.BLACK);
        assertEquals(mix, forced.getPixel(0, 0) | 0xff000000);
    }

    private static StripeView newView(int blur) {
        android.content.Context app = org.robolectric.RuntimeEnvironment.getApplication();
        Prefs.sp(app).edit().clear().commit();
        StripeView v = new StripeView(Robolectric.buildActivity(SettingsActivity.class).setup().get());
        v.configure(8, 8, 0f, StripePattern.BASE_ANGLE_DEG, false, 0f, Prefs.ROT_CW, false, 1L,
                StripePattern.SCHEME_BW, 0f, false, blur);
        v.setState(0f, 0f, 0f, 0f);
        return v;
    }
}
