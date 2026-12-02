package com.zmlworks.stripeflow;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AmbientGainTest {

    @Test public void endsAndPivotBehaveAsDocumented() {
        float dark = 0.5f, bright = 1f, pivot = 100f;
        assertEquals(dark, AmbientGain.gain(0f, dark, bright, pivot), 0f);
        assertEquals(dark, AmbientGain.gain(Float.NaN, dark, bright, pivot), 0f);
        assertEquals(dark, AmbientGain.gain(1f, dark, bright, pivot), 1e-5f);
        assertEquals(dark, AmbientGain.gain(10f, dark, bright, pivot), 1e-5f);
        assertEquals((dark + bright) / 2f, AmbientGain.gain(100f, dark, bright, pivot), 1e-4f);
        assertEquals(bright, AmbientGain.gain(1000f, dark, bright, pivot), 1e-5f);
        assertEquals(bright, AmbientGain.gain(10_000f, dark, bright, pivot), 1e-5f);
    }

    @Test public void interpolationIsMonotoneInLux() {
        float prev = -1f;
        for (float lux = 1f; lux <= 10_000f; lux *= 1.2f) {
            float g = AmbientGain.gain(lux, 0.2f, 0.9f, 80f);
            assertTrue("g=" + g + " lux=" + lux, g >= prev - 1e-6f);
            assertTrue(g >= 0.2f - 1e-5f && g <= 0.9f + 1e-5f);
            prev = g;
        }
    }

    @Test public void invertedEndsStillInterpolate() {
        // A user may want stronger contrast in the dark.
        float gLow = AmbientGain.gain(5f, 1f, 0.3f, 100f);
        float gHigh = AmbientGain.gain(3000f, 1f, 0.3f, 100f);
        assertTrue("darker room should be closer to 1, " + gLow, gLow > 0.85f);
        assertTrue("brighter room should be closer to 0.3, " + gHigh, gHigh < 0.45f);
    }
}
