package com.zmlworks.stripeflow;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;

/**
 * Immersive full-screen stripes. When tap-to-blackout is off, a tap
 * returns to settings. When it is on, a first tap blacks the screen out
 * (animation paused, the phone may time out and lock as usual) and a
 * second tap, or the back gesture or button, returns to settings.
 * Unlocking the phone leaves the blackout in place.
 */
public final class StripeActivity extends Activity {
    private StripeView view;
    private boolean blackout;
    private boolean solidColor;
    private boolean solidOwnBrightness;
    private boolean useAmbient;
    private float ambientMult;
    private float ambientLuxSmoothed = Float.NaN;
    private SensorManager sensors;
    private Sensor light;
    private long lastLightMs;
    private final SensorEventListener lightListener = new SensorEventListener() {
        @Override public void onSensorChanged(SensorEvent e) {
            if ((blackout && solidOwnBrightness) || e == null || e.values == null || e.values.length == 0) return;
            long now = SystemClock.elapsedRealtime();
            if (lastLightMs != 0L && now - lastLightMs < AmbientBrightness.SAMPLE_INTERVAL_MS) return;
            lastLightMs = now;
            ambientLuxSmoothed = AmbientBrightness.smooth(ambientLuxSmoothed, e.values[0]);
            applyStripeWindowFlags();
        }
        @Override public void onAccuracyChanged(Sensor s, int a) {}
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        WindowManager.LayoutParams lp = w.getAttributes();
        lp.screenBrightness = Prefs.windowBrightness(this);
        if (Build.VERSION.SDK_INT >= 28) {
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        w.setAttributes(lp);
        solidColor = Prefs.solidColor(this);
        solidOwnBrightness = Prefs.solidSetBrightness(this);
        useAmbient = Prefs.setBrightness(this) && Prefs.ambientBrightness(this) && LightSensors.available(this);
        ambientMult = Prefs.ambientMult(this);
        view = new StripeView(this);
        setContentView(view);
        view.requestApplyInsets();
        hideSystemBars();
        applyStripeWindowFlags();
    }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemBars();
    }

    @Override protected void onResume() {
        super.onResume();
        hideSystemBars();
        applyStripeWindowFlags();
        if (view != null) view.requestApplyInsets();
        if (view != null && !blackout) view.setRunning(true);
        startLight();
    }

    @Override protected void onPause() {
        stopLight();
        if (view != null) view.setRunning(false);
        restoreSystemBrightness();
        super.onPause();
    }

    @Override public boolean onTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            if (!solidColor || blackout) finish();
            else enterBlackout();
            return true;
        }
        return super.onTouchEvent(ev);
    }

    @Override public void onBackPressed() {
        finish();
    }

    boolean blackout() { return blackout; }

    private void enterBlackout() {
        if (blackout) return;
        blackout = true;
        if (view != null) view.setBlackout(true);
        applyStripeWindowFlags();
        if (!needsLight()) stopLight();
    }

    /**
     * In the solid-color cover, drop FLAG_KEEP_SCREEN_ON so the phone's
     * normal timeout and lock apply. Brightness stays as on the stripes
     * unless the solid tab sets its own (a value, or the OS brightness).
     */
    private void applyStripeWindowFlags() {
        Window w = getWindow();
        if (w == null) return;
        if (blackout) {
            w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            if (view != null) view.setKeepScreenOn(false);
        } else {
            w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            if (view != null) view.setKeepScreenOn(true);
        }
        WindowManager.LayoutParams lp = w.getAttributes();
        lp.screenBrightness = currentWindowBrightness();
        w.setAttributes(lp);
    }

    private float currentWindowBrightness() {
        if (blackout && solidOwnBrightness) return Prefs.solidWindowBrightness(this);
        return stripeBrightness();
    }

    private float stripeBrightness() {
        if (!Prefs.setBrightness(this)) return WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        if (useAmbient) {
            if (Float.isNaN(ambientLuxSmoothed)) return WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
            return AmbientBrightness.windowBrightness(ambientLuxSmoothed, ambientMult);
        }
        return Prefs.brightness(this);
    }

    private boolean needsLight() {
        if (!useAmbient) return false;
        if (blackout && solidOwnBrightness) return false;
        return true;
    }

    private void restoreSystemBrightness() {
        Window w = getWindow();
        if (w == null) return;
        WindowManager.LayoutParams lp = w.getAttributes();
        lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        w.setAttributes(lp);
    }

    private void startLight() {
        if (!needsLight()) return;
        if (sensors == null) sensors = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensors == null) return;
        if (light == null) light = sensors.getDefaultSensor(Sensor.TYPE_LIGHT);
        if (light == null) return;
        sensors.registerListener(lightListener, light, AmbientBrightness.SAMPLE_INTERVAL_US);
    }

    private void stopLight() {
        if (sensors != null) sensors.unregisterListener(lightListener);
    }

    @SuppressWarnings("deprecation")
    private void hideSystemBars() {
        Window w = getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            w.setDecorFitsSystemWindows(false);
            WindowInsetsController c = w.getDecorView() != null ? w.getInsetsController() : null;
            if (c != null) {
                c.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }
}
