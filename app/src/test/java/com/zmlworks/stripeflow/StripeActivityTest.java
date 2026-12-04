package com.zmlworks.stripeflow;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class StripeActivityTest {

    private static void enableBlackout() {
        android.content.Context app = RuntimeEnvironment.getApplication();
        Prefs.setSolidColor(app, true);
    }

    @Test public void firstTapReturnsToSettingsWhenBlackoutIsOff() {
        android.content.Context app = RuntimeEnvironment.getApplication();
        Prefs.sp(app).edit().clear().commit();
        assertFalse(Prefs.solidColor(app));
        ActivityController<StripeActivity> c = Robolectric.buildActivity(StripeActivity.class).setup();
        StripeActivity a = c.get();
        a.dispatchTouchEvent(down(12f, 20f));
        assertTrue(a.isFinishing());
        assertFalse(a.blackout());
    }

    @Test public void firstTapBlacksOutWithoutFinishingAndClearsKeepScreenOn() {
        enableBlackout();
        ActivityController<StripeActivity> c = Robolectric.buildActivity(StripeActivity.class).setup();
        StripeActivity a = c.get();
        assertFalse(a.isFinishing());
        assertFalse(a.blackout());
        assertTrue(keepScreenOn(a));
        a.dispatchTouchEvent(down(12f, 20f));
        assertFalse(a.isFinishing());
        assertTrue(a.blackout());
        assertFalse(keepScreenOn(a));
        assertEquals(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE,
                a.getWindow().getAttributes().screenBrightness, 0f);
        StripeView sv = contentView(a);
        assertTrue(sv.blackout());
        assertFalse(sv.running());
    }

    @Test public void secondTapFromBlackoutReturnsToSettings() {
        enableBlackout();
        ActivityController<StripeActivity> c = Robolectric.buildActivity(StripeActivity.class).setup();
        StripeActivity a = c.get();
        a.dispatchTouchEvent(down(12f, 20f));
        assertTrue(a.blackout());
        a.dispatchTouchEvent(down(40f, 40f));
        assertTrue(a.isFinishing());
        assertTrue(a.blackout());
        StripeView sv = contentView(a);
        assertTrue(sv.blackout());
        assertFalse(sv.running());
    }

    @Test public void backFromBlackoutReturnsToSettings() {
        enableBlackout();
        ActivityController<StripeActivity> c = Robolectric.buildActivity(StripeActivity.class).setup();
        StripeActivity a = c.get();
        a.dispatchTouchEvent(down(12f, 20f));
        assertTrue(a.blackout());
        a.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK));
        a.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK));
        assertTrue(a.isFinishing());
    }

    @Test public void pauseAndResumeInBlackoutDoNotRestartTheStripesOrKeepTheScreenOn() {
        enableBlackout();
        ActivityController<StripeActivity> c = Robolectric.buildActivity(StripeActivity.class).setup();
        StripeActivity a = c.get();
        a.dispatchTouchEvent(down(12f, 20f));
        c.pause();
        assertTrue(a.blackout());
        assertFalse(contentView(a).running());
        c.resume();
        assertTrue(a.blackout());
        assertFalse(a.isFinishing());
        assertFalse(keepScreenOn(a));
        assertFalse(contentView(a).running());
        assertTrue(contentView(a).blackout());
    }

    @Test public void stripeScreenLocksOrientationAndSettingsDoesNot() {
        StripeActivity stripe = Robolectric.buildActivity(StripeActivity.class).setup().get();
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_LOCKED,
                stripe.getRequestedOrientation());
        SettingsActivity settings = Robolectric.buildActivity(SettingsActivity.class).setup().get();
        org.junit.Assert.assertNotEquals(ActivityInfo.SCREEN_ORIENTATION_LOCKED,
                settings.getRequestedOrientation());
    }

    @Test public void windowUsesCustomBrightnessOnlyWhenSet() {
        android.content.Context app = RuntimeEnvironment.getApplication();
        Prefs.sp(app).edit().clear().commit();
        Prefs.setSetBrightness(app, true);
        Prefs.setBrightnessValue(app, 0.25f);
        ActivityController<StripeActivity> c = Robolectric.buildActivity(StripeActivity.class).setup();
        assertEquals(0.25f, c.get().getWindow().getAttributes().screenBrightness, 0.0001f);
        c.pause().destroy();

        Prefs.setSetBrightness(app, false);
        ActivityController<StripeActivity> c2 = Robolectric.buildActivity(StripeActivity.class).setup();
        assertEquals(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE,
                c2.get().getWindow().getAttributes().screenBrightness, 0.0001f);
    }

    @Test public void blackoutFillsTheChosenColour() {
        android.content.Context app = RuntimeEnvironment.getApplication();
        Prefs.sp(app).edit().clear().commit();
        Prefs.setSolidColor(app, true);
        Prefs.setBlackoutH(app, 210f);
        Prefs.setBlackoutS(app, 1f);
        Prefs.setBlackoutV(app, 1f);
        int want = Prefs.blackoutColor(app);
        ActivityController<StripeActivity> c = Robolectric.buildActivity(StripeActivity.class).setup();
        StripeActivity a = c.get();
        StripeView sv = contentView(a);
        assertEquals(want, sv.blackoutColor());
        a.dispatchTouchEvent(down(8f, 8f));
        assertTrue(sv.blackout());
        int s = 48;
        sv.measure(View.MeasureSpec.makeMeasureSpec(s, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(s, View.MeasureSpec.EXACTLY));
        sv.layout(0, 0, s, s);
        Bitmap bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        sv.draw(new Canvas(bmp));
        assertEquals(want | 0xFF000000, bmp.getPixel(s / 2, s / 2) | 0);
        assertEquals(want | 0xFF000000, bmp.getPixel(2, 2) | 0);
        // Default remains black when HSV is left at 0.
        Prefs.sp(app).edit().clear().commit();
        Prefs.setSolidColor(app, true);
        assertEquals(Color.BLACK, Prefs.blackoutColor(app) | 0);
    }

    @Test public void pauseRestoresSystemBrightness() {
        android.content.Context app = RuntimeEnvironment.getApplication();
        Prefs.sp(app).edit().clear().commit();
        Prefs.setSetBrightness(app, true);
        Prefs.setBrightnessValue(app, 0.4f);
        ActivityController<StripeActivity> c = Robolectric.buildActivity(StripeActivity.class).setup();
        StripeActivity a = c.get();
        assertEquals(0.4f, a.getWindow().getAttributes().screenBrightness, 0.0001f);
        c.pause();
        assertEquals(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE,
                a.getWindow().getAttributes().screenBrightness, 0f);
        c.resume();
        assertEquals(0.4f, a.getWindow().getAttributes().screenBrightness, 0.0001f);
    }

    private static MotionEvent down(float x, float y) {
        return MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, x, y, 0);
    }

    private static boolean keepScreenOn(StripeActivity a) {
        int flags = a.getWindow().getAttributes().flags;
        return (flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0;
    }

    private static StripeView contentView(StripeActivity a) {
        android.view.View inner = a.findViewById(android.R.id.content);
        if (inner instanceof StripeView) return (StripeView) inner;
        if (inner instanceof android.view.ViewGroup) {
            android.view.View child = ((android.view.ViewGroup) inner).getChildAt(0);
            if (child instanceof StripeView) return (StripeView) child;
        }
        throw new AssertionError("StripeView not found in " + inner);
    }
    /** Off: the solid cover keeps the stripe brightness. */
    @Test public void solidCoverKeepsStripeBrightnessByDefault() {
        assertEquals(0.25f, solidBrightnessAfterTap(false, false, 0.7f), 0.0001f);
    }

    /** On: the solid cover uses its own value. */
    @Test public void solidCoverUsesItsOwnBrightness() {
        assertEquals(0.7f, solidBrightnessAfterTap(true, false, 0.7f), 0.0001f);
    }

    /** On with the OS option: the solid cover hands brightness back to the OS. */
    @Test public void solidCoverCanLeaveBrightnessToTheOs() {
        assertEquals(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE,
                solidBrightnessAfterTap(true, true, 0.7f), 0f);
    }

    private static float solidBrightnessAfterTap(boolean own, boolean os, float value) {
        android.content.Context app = RuntimeEnvironment.getApplication();
        Prefs.sp(app).edit().clear().commit();
        Prefs.setSetBrightness(app, true);
        Prefs.setBrightnessValue(app, 0.25f);
        Prefs.setSolidColor(app, true);
        Prefs.setSolidSetBrightness(app, own);
        Prefs.setSolidBrightnessOs(app, os);
        Prefs.setSolidBrightnessValue(app, value);
        ActivityController<StripeActivity> c = Robolectric.buildActivity(StripeActivity.class).setup();
        StripeActivity a = c.get();
        assertEquals(0.25f, a.getWindow().getAttributes().screenBrightness, 0.0001f);
        a.dispatchTouchEvent(down(1f, 1f));
        assertTrue(a.blackout());
        float b = a.getWindow().getAttributes().screenBrightness;
        c.pause().destroy();
        return b;
    }
}

