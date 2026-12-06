package com.zmlworks.stripeflow;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class StripeViewPowerTest {

    @Test public void stillPictureDoesNotNeedTheFrameLoop() {
        StripeView v = view(0f, false, 0f, StripePattern.SCHEME_BW, 2f, false);
        assertFalse(v.animating());
        v.setRunning(true);
        assertTrue(v.running());
        assertFalse(v.animating());
    }

    @Test public void flowOrRotationOrHueDriftNeedsTheFrameLoop() {
        assertTrue(view(3f, false, 0f, StripePattern.SCHEME_BW, 0f, false).animating());
        assertTrue(view(0f, true, 0.5f, StripePattern.SCHEME_BW, 0f, false).animating());
        assertTrue(view(0f, false, 0f, StripePattern.SCHEME_COLOR, 2f, false).animating());
    }

    @Test public void zeroSpeedsAndFixedOrSpecifiedColourStayStill() {
        assertFalse(view(0f, true, 0f, StripePattern.SCHEME_BW, 0f, false).animating());
        assertFalse(view(0f, false, 0f, StripePattern.SCHEME_COLOR, 0f, false).animating());
        assertFalse(view(0f, false, 0f, StripePattern.SCHEME_COLOR, 2f, true).animating());
    }

    @Test public void aWanderingPivotAloneDoesNotKeepTheLoop() {
        StripeView v = view(0f, false, 0f, StripePattern.SCHEME_BW, 0f, false);
        v.setMotionWobble(false, false, true, Prefs.SHAPE_DEFAULT, Prefs.SHAPE_DEFAULT, Prefs.SHAPE_DEFAULT);
        assertFalse(v.animating());
    }

    @Test public void turningTheColourDriftOffStopsTheLoopNeed() {
        StripeView v = view(0f, false, 0f, StripePattern.SCHEME_COLOR, 2f, false);
        assertTrue(v.animating());
        v.applyColorStyle(true, false, 0f, 120f, 1f, 1f, 300f, 1f, 1f);
        assertFalse(v.animating());
    }

    private static StripeView view(float speed, boolean rotate, float rot,
                                   int scheme, float hueRate, boolean specified) {
        StripeView v = new StripeView(Robolectric.buildActivity(SettingsActivity.class).setup().get());
        v.measure(View.MeasureSpec.makeMeasureSpec(64, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(64, View.MeasureSpec.EXACTLY));
        v.layout(0, 0, 64, 64);
        v.configure(4, 4, speed, StripePattern.BASE_ANGLE_DEG, rotate, rot, Prefs.ROT_CW, false, 1L,
                scheme, hueRate, false, 0);
        if (specified) v.applyColorStyle(true, false, 0f, 120f, 1f, 1f, 300f, 1f, 1f);
        return v;
    }
}
