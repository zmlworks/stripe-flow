package com.zmlworks.stripeflow;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.WindowManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class PrefsTest {
    private Context c;

    @Before public void setUp() {
        c = RuntimeEnvironment.getApplication();
        Prefs.sp(c).edit().clear().commit();
    }

    @Test public void defaults() {
        assertEquals(3, Prefs.speed(c));
        assertEquals(1, Prefs.widthA(c));
        assertEquals(1, Prefs.widthB(c));
        assertEquals(Prefs.DIR_DOWN_RIGHT, Prefs.direction(c));
        assertFalse(Prefs.setBrightness(c));
        assertEquals(1f, Prefs.brightness(c), 0f);
        assertEquals(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE, Prefs.windowBrightness(c), 0f);
        assertFalse(Prefs.rotate(c));
        assertEquals(0.5f, Prefs.rotateSpeed(c), 0.0001f);
        assertEquals(Prefs.ROT_CW, Prefs.rotateDir(c));
        assertFalse(Prefs.axisWobble(c));
        assertFalse(Prefs.speedWobble(c));
        assertFalse(Prefs.rotWobble(c));
        assertEquals(Prefs.COLOR_BW, Prefs.colorScheme(c));
        assertEquals(2.5f, Prefs.speedShapeK(c), 0f);
        assertEquals(2.5f, Prefs.rotShapeK(c), 0f);
        assertEquals(2.5f, Prefs.axisShapeK(c), 0f);
        assertEquals(30f, Prefs.hueWobble(c), 0f);
        assertFalse(Prefs.ambientBrightness(c));
        assertEquals(1f, Prefs.ambientMult(c), 0f);
        assertEquals(1f, Prefs.edgeCornerScale(c), 0f);
        assertFalse(Prefs.edgeForceCorner(c));
        assertEquals(32, Prefs.edgeForceRadiusDp(c));
        assertFalse(Prefs.edgeCutout(c));
        assertEquals(64, Prefs.edgeCutoutWidth(c));
        assertEquals(0f, Prefs.blackoutH(c), 0f);
        assertEquals(0f, Prefs.blackoutS(c), 0f);
        assertEquals(0f, Prefs.blackoutV(c), 0f);
        assertEquals(0xFF000000, Prefs.blackoutColor(c));
        assertEquals(2f, Prefs.hueRate(c), 0f);
        assertFalse(Prefs.antiAlias(c));
        assertEquals(1f, Prefs.aaEdge(c), 0f);
        assertFalse(Prefs.aaWhitePriority(c));
        assertFalse(Prefs.edgeBlur(c));
        assertEquals(64, Prefs.edgeBlurWidth(c));
        assertFalse(Prefs.solidColor(c));
        assertFalse(Prefs.solidSetBrightness(c));
        assertFalse(Prefs.solidBrightnessOs(c));
        assertEquals(0.5f, Prefs.solidBrightness(c), 0f);
        assertEquals(0.5f, Prefs.solidWindowBrightness(c), 0f);
        assertFalse(Prefs.colorSpecified(c));
        assertFalse(Prefs.startHueSet(c));
        assertEquals(0f, Prefs.startHue(c), 0f);
        assertEquals(120f, Prefs.colorAH(c), 0f);
        assertEquals(1f, Prefs.colorAS(c), 0f);
        assertEquals(1f, Prefs.colorAV(c), 0f);
        assertEquals(300f, Prefs.colorBH(c), 0f);
        assertEquals(1f, Prefs.colorBS(c), 0f);
        assertEquals(1f, Prefs.colorBV(c), 0f);
    }

    @Test public void roundTrip() {
        Prefs.setSpeed(c, 7);
        Prefs.setWidthA(c, 40);
        Prefs.setWidthB(c, 12);
        Prefs.setDirection(c, Prefs.DIR_UP_LEFT);
        Prefs.setSetBrightness(c, true);
        Prefs.setBrightnessValue(c, 0.4f);
        Prefs.setRotate(c, true);
        Prefs.setRotateSpeed(c, 12.5f);
        Prefs.setRotateDir(c, Prefs.ROT_CCW);
        Prefs.setAxisWobble(c, true);
        Prefs.setSpeedWobble(c, true);
        Prefs.setRotWobble(c, true);
        Prefs.setColorScheme(c, Prefs.COLOR_MODE);
        Prefs.setSpeedShapeK(c, 3.5f);
        Prefs.setRotShapeK(c, 3.0f);
        Prefs.setAxisShapeK(c, 4.0f);
        Prefs.setHueWobble(c, 15f);
        Prefs.setAmbientBrightness(c, true);
        Prefs.setAmbientMult(c, 1.5f);
        Prefs.setEdgeCornerScale(c, 1.4f);
        Prefs.setEdgeForceCorner(c, true);
        Prefs.setEdgeForceRadiusDp(c, 48);
        Prefs.setEdgeCutout(c, true);
        Prefs.setEdgeCutoutWidth(c, 40);
        Prefs.setBlackoutH(c, 210f);
        Prefs.setBlackoutS(c, 0.4f);
        Prefs.setBlackoutV(c, 0.6f);
        Prefs.setHueRate(c, 0f);
        Prefs.setAntiAlias(c, true);
        Prefs.setAaEdge(c, 0.3f);
        Prefs.setAaWhitePriority(c, true);
        Prefs.setEdgeBlur(c, true);
        Prefs.setEdgeBlurWidth(c, 48);
        Prefs.setSolidColor(c, true);
        Prefs.setSolidSetBrightness(c, true);
        Prefs.setSolidBrightnessOs(c, true);
        Prefs.setSolidBrightnessValue(c, 0.2f);
        Prefs.setColorSpecified(c, true);
        Prefs.setStartHueSet(c, true);
        Prefs.setStartHue(c, 45f);
        Prefs.setColorAH(c, 30f);
        Prefs.setColorAS(c, 0.4f);
        Prefs.setColorAV(c, 0.6f);
        Prefs.setColorBH(c, 210f);
        Prefs.setColorBS(c, 0.2f);
        Prefs.setColorBV(c, 0.8f);
        assertEquals(7, Prefs.speed(c));
        assertEquals(40, Prefs.widthA(c));
        assertEquals(12, Prefs.widthB(c));
        assertEquals(Prefs.DIR_UP_LEFT, Prefs.direction(c));
        assertTrue(Prefs.setBrightness(c));
        assertEquals(0.4f, Prefs.brightness(c), 0.0001f);
        assertTrue(Prefs.rotate(c));
        assertEquals(12.5f, Prefs.rotateSpeed(c), 0.0001f);
        assertEquals(Prefs.ROT_CCW, Prefs.rotateDir(c));
        assertTrue(Prefs.axisWobble(c));
        assertTrue(Prefs.speedWobble(c));
        assertTrue(Prefs.rotWobble(c));
        assertEquals(Prefs.COLOR_MODE, Prefs.colorScheme(c));
        assertEquals(3.5f, Prefs.speedShapeK(c), 0f);
        assertEquals(3.0f, Prefs.rotShapeK(c), 0f);
        assertEquals(4.0f, Prefs.axisShapeK(c), 0f);
        assertEquals(15f, Prefs.hueWobble(c), 0f);
        assertTrue(Prefs.ambientBrightness(c));
        assertEquals(1.5f, Prefs.ambientMult(c), 0.0001f);
        assertEquals(1.4f, Prefs.edgeCornerScale(c), 0.0001f);
        assertTrue(Prefs.edgeForceCorner(c));
        assertEquals(48, Prefs.edgeForceRadiusDp(c));
        assertTrue(Prefs.edgeCutout(c));
        assertEquals(40, Prefs.edgeCutoutWidth(c));
        assertEquals(210f, Prefs.blackoutH(c), 0f);
        assertEquals(0.4f, Prefs.blackoutS(c), 0.0001f);
        assertEquals(0.6f, Prefs.blackoutV(c), 0.0001f);
        assertEquals(0f, Prefs.hueRate(c), 0f);
        assertTrue(Prefs.antiAlias(c));
        assertEquals(0.3f, Prefs.aaEdge(c), 0.0001f);
        assertTrue(Prefs.aaWhitePriority(c));
        assertTrue(Prefs.edgeBlur(c));
        assertEquals(48, Prefs.edgeBlurWidth(c));
        assertTrue(Prefs.solidColor(c));
        assertTrue(Prefs.solidSetBrightness(c));
        assertTrue(Prefs.solidBrightnessOs(c));
        assertEquals(0.2f, Prefs.solidBrightness(c), 0.0001f);
        assertEquals(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE, Prefs.solidWindowBrightness(c), 0f);
        assertTrue(Prefs.colorSpecified(c));
        assertTrue(Prefs.startHueSet(c));
        assertEquals(45f, Prefs.startHue(c), 0f);
        assertEquals(30f, Prefs.colorAH(c), 0f);
        assertEquals(0.4f, Prefs.colorAS(c), 0.0001f);
        assertEquals(0.6f, Prefs.colorAV(c), 0.0001f);
        assertEquals(210f, Prefs.colorBH(c), 0f);
        assertEquals(0.2f, Prefs.colorBS(c), 0.0001f);
        assertEquals(0.8f, Prefs.colorBV(c), 0.0001f);
    }

    @Test public void clampsInvalidValues() {
        Prefs.setSpeed(c, -1);
        assertEquals(Prefs.SPEED_MIN, Prefs.speed(c));
        Prefs.setSpeed(c, 0);
        assertEquals(0, Prefs.speed(c));
        Prefs.setSpeed(c, 999);
        assertEquals(Prefs.SPEED_MAX, Prefs.speed(c));
        Prefs.setWidthA(c, 0);
        assertEquals(Prefs.WIDTH_MIN, Prefs.widthA(c));
        Prefs.setWidthA(c, 99);
        assertEquals(Prefs.WIDTH_MAX, Prefs.widthA(c));
        Prefs.setWidthB(c, 0);
        assertEquals(Prefs.WIDTH_MIN, Prefs.widthB(c));
        Prefs.setWidthB(c, 99);
        assertEquals(Prefs.WIDTH_MAX, Prefs.widthB(c));
        Prefs.setBrightnessValue(c, -0.5f);
        assertEquals(0f, Prefs.brightness(c), 0f);
        Prefs.setBrightnessValue(c, 1.5f);
        assertEquals(1f, Prefs.brightness(c), 0f);
        Prefs.setRotateSpeed(c, -3f);
        assertEquals(0f, Prefs.rotateSpeed(c), 0f);
        Prefs.setRotateSpeed(c, 180f);
        assertEquals(90f, Prefs.rotateSpeed(c), 0f);
        Prefs.setSpeedShapeK(c, 0.01f);
        assertEquals(Prefs.SHAPE_MIN, Prefs.speedShapeK(c), 0f);
        Prefs.setSpeedShapeK(c, 9f);
        assertEquals(Prefs.SHAPE_MAX, Prefs.speedShapeK(c), 0f);
        Prefs.setEdgeCutoutWidth(c, -4);
        assertEquals(Prefs.EDGE_BLUR_MIN, Prefs.edgeCutoutWidth(c));
        Prefs.setEdgeCutoutWidth(c, 999);
        assertEquals(Prefs.EDGE_BLUR_MAX, Prefs.edgeCutoutWidth(c));
        Prefs.setHueWobble(c, -5f);
        assertEquals(0f, Prefs.hueWobble(c), 0f);
        Prefs.setHueWobble(c, 180f);
        assertEquals(90f, Prefs.hueWobble(c), 0f);
        Prefs.setAmbientMult(c, 0.1f);
        assertEquals(AmbientBrightness.MULT_MIN, Prefs.ambientMult(c), 0f);
        Prefs.setAmbientMult(c, 9f);
        assertEquals(AmbientBrightness.MULT_MAX, Prefs.ambientMult(c), 0f);
        Prefs.setEdgeCornerScale(c, 0.1f);
        assertEquals(Prefs.EDGE_CORNER_MIN, Prefs.edgeCornerScale(c), 0f);
        Prefs.setEdgeCornerScale(c, 5f);
        assertEquals(Prefs.EDGE_CORNER_MAX, Prefs.edgeCornerScale(c), 0f);
        Prefs.setEdgeForceRadiusDp(c, -4);
        assertEquals(Prefs.EDGE_FORCE_DP_MIN, Prefs.edgeForceRadiusDp(c));
        Prefs.setEdgeForceRadiusDp(c, 999);
        assertEquals(Prefs.EDGE_FORCE_DP_MAX, Prefs.edgeForceRadiusDp(c));
        Prefs.setBlackoutS(c, -0.2f);
        assertEquals(0f, Prefs.blackoutS(c), 0f);
        Prefs.setBlackoutV(c, 2f);
        assertEquals(1f, Prefs.blackoutV(c), 0f);
        Prefs.setHueRate(c, -1f);
        assertEquals(0f, Prefs.hueRate(c), 0f);
        Prefs.setHueRate(c, 99f);
        assertEquals(Prefs.HUE_RATE_MAX, Prefs.hueRate(c), 0f);
        Prefs.setEdgeBlurWidth(c, -4);
        assertEquals(Prefs.EDGE_BLUR_MIN, Prefs.edgeBlurWidth(c));
        Prefs.setEdgeBlurWidth(c, 999);
        assertEquals(Prefs.EDGE_BLUR_MAX, Prefs.edgeBlurWidth(c));
        Prefs.setAaEdge(c, 0.01f);
        assertEquals(Prefs.AA_EDGE_MIN, Prefs.aaEdge(c), 0f);
        Prefs.setAaEdge(c, 2f);
        assertEquals(Prefs.AA_EDGE_MAX, Prefs.aaEdge(c), 0f);
        Prefs.setColorAS(c, -0.2f);
        assertEquals(0f, Prefs.colorAS(c), 0f);
        Prefs.setColorAV(c, 1.5f);
        assertEquals(1f, Prefs.colorAV(c), 0f);
        Prefs.setStartHue(c, 400f);
        assertEquals(40f, Prefs.startHue(c), 0f);
        Prefs.setColorAH(c, -30f);
        assertEquals(330f, Prefs.colorAH(c), 0f);
        Prefs.sp(c).edit().putInt(Prefs.SPEED, -3)
                .putInt(Prefs.WIDTH_A, 0).putInt(Prefs.WIDTH_B, 0)
                .putFloat(Prefs.BRIGHT, 9f).commit();
        assertEquals(Prefs.SPEED_MIN, Prefs.speed(c));
        assertEquals(1, Prefs.widthA(c));
        assertEquals(1, Prefs.widthB(c));
        assertEquals(1f, Prefs.brightness(c), 0f);
    }

    @Test public void wobbleFlagsDoNotOverwriteWidth() {
        Prefs.setWidthA(c, 12);
        Prefs.setWidthB(c, 4);
        Prefs.setSpeedWobble(c, true);
        Prefs.setRotWobble(c, true);
        Prefs.setAxisWobble(c, true);
        assertEquals(12, Prefs.widthA(c));
        assertEquals(4, Prefs.widthB(c));
        Prefs.setWidthA(c, 16);
        Prefs.setWidthB(c, 20);
        assertEquals(16, Prefs.widthA(c));
        assertEquals(20, Prefs.widthB(c));
        assertTrue(Prefs.speedWobble(c));
    }

    @Test public void randomDirectionResolvesFromSeed() {
        Prefs.setDirection(c, Prefs.DIR_RANDOM);
        assertEquals(Prefs.DIR_RANDOM, Prefs.direction(c));
        assertEquals(Prefs.DIR_UP_LEFT, Prefs.resolvedDirection(c, 0L));
        assertEquals(Prefs.DIR_DOWN_RIGHT, Prefs.resolvedDirection(c, 1L));
        Prefs.setDirection(c, Prefs.DIR_UP_LEFT);
        assertEquals(Prefs.DIR_UP_LEFT, Prefs.resolvedDirection(c, 1L));
    }

    @Test public void windowBrightnessFollowsSetAndAmbientFlags() {
        assertEquals(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE, Prefs.windowBrightness(c), 0f);
        Prefs.setSetBrightness(c, true);
        Prefs.setBrightnessValue(c, 0.25f);
        assertEquals(0.25f, Prefs.windowBrightness(c), 0f);
        Prefs.setAmbientBrightness(c, true);
        assertEquals(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE, Prefs.windowBrightness(c), 0f);
    }

    @Test public void unknownColorSchemeFallsBackToBlackWhite() {
        Prefs.sp(c).edit().putInt(Prefs.COLOR, 9).commit();
        assertEquals(Prefs.COLOR_BW, Prefs.colorScheme(c));
        assertEquals(2.5f, Prefs.speedShapeK(c), 0f);
        assertEquals(30f, Prefs.hueWobble(c), 0f);
        assertFalse(Prefs.ambientBrightness(c));
        assertEquals(1f, Prefs.ambientMult(c), 0f);
        assertEquals(1f, Prefs.edgeCornerScale(c), 0f);
        assertFalse(Prefs.edgeForceCorner(c));
        assertEquals(32, Prefs.edgeForceRadiusDp(c));
        assertFalse(Prefs.edgeCutout(c));
        assertEquals(0f, Prefs.blackoutH(c), 0f);
        assertEquals(0f, Prefs.blackoutS(c), 0f);
        assertEquals(0f, Prefs.blackoutV(c), 0f);
        assertEquals(0xFF000000, Prefs.blackoutColor(c));
        assertEquals(2f, Prefs.hueRate(c), 0f);
    }
}
