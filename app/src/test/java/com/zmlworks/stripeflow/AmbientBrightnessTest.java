package com.zmlworks.stripeflow;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AmbientBrightnessTest {

    @Test public void logCurveHitsTheDocumentedAnchors() {
        assertEquals(0f, AmbientBrightness.base(0f), 0f);
        assertEquals(0f, AmbientBrightness.base(Float.NaN), 0f);
        assertEquals(0f, AmbientBrightness.base(-3f), 0f);
        // log10(lux+1)/log10(10001)
        double top = Math.log10(10_000.0 + 1.0);
        assertEquals((float) (Math.log10(11.0) / top), AmbientBrightness.base(10f), 1e-5f);
        assertEquals((float) (Math.log10(101.0) / top), AmbientBrightness.base(100f), 1e-5f);
        assertEquals((float) (Math.log10(1001.0) / top), AmbientBrightness.base(1000f), 1e-5f);
        assertEquals(1f, AmbientBrightness.base(10_000f), 1e-5f);
        assertEquals(1f, AmbientBrightness.base(80_000f), 0f);
        assertTrue("100 lx should sit near mid, was " + AmbientBrightness.base(100f),
                AmbientBrightness.base(100f) > 0.45f && AmbientBrightness.base(100f) < 0.55f);
    }

    @Test public void multiplierAndClamp() {
        float mid = AmbientBrightness.base(100f);
        assertEquals(Prefs.clampF(mid * 1f, 0.01f, 1f),
                AmbientBrightness.windowBrightness(100f, 1f), 1e-5f);
        assertEquals(Prefs.clampF(mid * 1.5f, 0.01f, 1f),
                AmbientBrightness.windowBrightness(100f, 1.5f), 1e-5f);
        assertEquals(0.01f, AmbientBrightness.windowBrightness(0f, 1f), 0f);
        assertEquals(1f, AmbientBrightness.windowBrightness(10_000f, 3f), 0f);
        // Out-of-range multipliers are clamped before use.
        assertEquals(AmbientBrightness.windowBrightness(100f, 0.5f),
                AmbientBrightness.windowBrightness(100f, 0.1f), 1e-5f);
    }

    @Test public void curveIsMonotoneInLux() {
        float prev = -1f;
        for (float lux = 0f; lux <= 20_000f; lux = lux == 0f ? 1f : lux * 1.3f) {
            float b = AmbientBrightness.base(lux);
            assertTrue("lux=" + lux + " b=" + b, b >= prev - 1e-6f);
            prev = b;
        }
    }

    @Test public void firstSampleIsUsedThenSmoothed() {
        assertEquals(40f, AmbientBrightness.smooth(Float.NaN, 40f), 0f);
        float s = AmbientBrightness.smooth(40f, 80f);
        assertEquals(40f + 0.5f * 40f, s, 1e-5f);
        assertEquals(0f, AmbientBrightness.smooth(Float.NaN, Float.NaN), 0f);
    }
}
