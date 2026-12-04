package com.zmlworks.stripeflow;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;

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
