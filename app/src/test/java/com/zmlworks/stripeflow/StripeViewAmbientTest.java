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
public class StripeViewAmbientTest {

    @Test public void fullGainKeepsPureBlackAndWhite() {
        Bitmap bmp = render(1f);
        int mid = bmp.getHeight() / 2;
        // Vertical, offset 0, 8+8: x=4 black, x=12 white.
        assertEquals(Color.BLACK, bmp.getPixel(4, mid));
        assertEquals(Color.WHITE, bmp.getPixel(12, mid));
    }

    @Test public void zeroGainFillsTheFieldWithTheMixColour() {
        Bitmap bmp = render(0f);
        int mix = StripePattern.perceivedMix(Color.WHITE, Color.BLACK, 8, 8);
        int mid = bmp.getHeight() / 2;
        assertEquals(mix, bmp.getPixel(4, mid));
        assertEquals(mix, bmp.getPixel(12, mid));
        assertEquals(mix, bmp.getPixel(bmp.getWidth() / 2, mid));
    }

    @Test public void halfGainSitsBetweenTheStripeAndTheMix() {
        Bitmap full = render(1f);
        Bitmap half = render(0.5f);
        int mid = full.getHeight() / 2;
        int white = full.getPixel(12, mid) & 0xff;
        int faded = half.getPixel(12, mid) & 0xff;
        int mix = StripePattern.perceivedMix(Color.WHITE, Color.BLACK, 8, 8) & 0xff;
        assertEquals(255, white);
        assertTrue("half gain " + faded + " should sit between mix " + mix + " and 255",
                faded < 250 && faded > mix + 10);
    }

    private static Bitmap render(float gain) {
        int s = 64;
        StripeView v = new StripeView(Robolectric.buildActivity(SettingsActivity.class).setup().get());
        v.configure(8, 8, 0f, Prefs.DIR_DOWN_RIGHT, false, 0f, Prefs.ROT_CW, false, 1L, false,
                StripePattern.SCHEME_BW);
        v.measure(View.MeasureSpec.makeMeasureSpec(s, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(s, View.MeasureSpec.EXACTLY));
        v.layout(0, 0, s, s);
        v.setState(0f, 0f, 0f, 0f);
        v.setAmbientGain(gain);
        Bitmap bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        v.draw(new Canvas(bmp));
        return bmp;
    }
}
