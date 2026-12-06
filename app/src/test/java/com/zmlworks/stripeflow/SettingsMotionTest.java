package com.zmlworks.stripeflow;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.SeekBar;
import android.widget.TextView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class SettingsMotionTest {
    private Context c;

    @Before public void setUp() {
        c = RuntimeEnvironment.getApplication();
        Prefs.sp(c).edit().clear().commit();
    }

    @Test public void turningRotationOffAlsoClearsItsRandomWobble() {
        Prefs.setRotate(c, true);
        Prefs.setRotWobble(c, true);
        SettingsActivity a = Robolectric.buildActivity(SettingsActivity.class).setup().get();
        CheckBox rotate = checkBox(a, c.getString(R.string.rotate), 0);
        CheckBox rotWobble = checkBox(a, c.getString(R.string.random_wobble), 1);
        assertTrue(rotate.isChecked());
        assertTrue(rotWobble.isChecked());

        rotate.performClick();

        assertFalse(rotate.isChecked());
        assertFalse(rotWobble.isChecked());
        assertFalse(Prefs.rotate(c));
        assertFalse(Prefs.rotWobble(c));
        // Rotation is off for good: the wobble does not come back by itself.
        rotate.performClick();
        assertTrue(Prefs.rotate(c));
        assertFalse(Prefs.rotWobble(c));
    }

    @Test public void rotationWobbleDoesNotTurnRotationOn() {
        SettingsActivity a = Robolectric.buildActivity(SettingsActivity.class).setup().get();
        CheckBox rotate = checkBox(a, c.getString(R.string.rotate), 0);
        CheckBox rotWobble = checkBox(a, c.getString(R.string.random_wobble), 1);
        assertFalse(rotate.isChecked());
        rotWobble.performClick();
        assertTrue(Prefs.rotWobble(c));
        assertFalse(Prefs.rotate(c));
        assertFalse(rotate.isChecked());
    }

    @Test public void randomStartAngleGreysTheSliderAndKeepsTheValue() {
        Prefs.setStartAngle(c, 30);
        SettingsActivity a = Robolectric.buildActivity(SettingsActivity.class).setup().get();
        CheckBox random = checkBox(a, c.getString(R.string.start_angle_random), 0);
        SeekBar bar = angleBar(a);
        assertFalse(random.isChecked());
        assertTrue(bar.isEnabled());
        assertEquals(30, bar.getProgress());

        random.performClick();

        assertTrue(Prefs.angleRandom(c));
        assertEquals(30, Prefs.startAngle(c));
        assertFalse(bar.isEnabled());
        random.performClick();
        assertFalse(Prefs.angleRandom(c));
        assertEquals(30, Prefs.startAngle(c));
        assertTrue(bar.isEnabled());
        assertEquals(30, bar.getProgress());
    }

    private static SeekBar angleBar(SettingsActivity a) {
        SeekBar[] found = { null };
        findAngleBar(a.getWindow().getDecorView(), new boolean[] { false }, found,
                a.getString(R.string.start_angle));
        if (found[0] == null) throw new AssertionError("no start-angle slider");
        return found[0];
    }

    /** Depth-first: the first SeekBar after the 開始の角度 heading (hue sliders are also 0..360). */
    private static void findAngleBar(View v, boolean[] after, SeekBar[] found, String heading) {
        if (found[0] != null) return;
        if (v instanceof TextView && heading.contentEquals(((TextView) v).getText())) after[0] = true;
        if (after[0] && v instanceof SeekBar) { found[0] = (SeekBar) v; return; }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) findAngleBar(g.getChildAt(i), after, found, heading);
        }
    }

    private static CheckBox checkBox(SettingsActivity a, String label, int nth) {
        List<CheckBox> found = new ArrayList<>();
        collect(a.getWindow().getDecorView(), label, found);
        assertTrue(label + " x" + found.size(), found.size() > nth);
        return found.get(nth);
    }

    private static void collect(View v, String label, List<CheckBox> out) {
        if (v instanceof CheckBox && label.contentEquals(((CheckBox) v).getText())) out.add((CheckBox) v);
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) collect(g.getChildAt(i), label, out);
        }
    }
}
