package com.zmlworks.stripeflow;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class EdgeFadeTest {

    @Test public void squareCornersMatchTheStraightEdgeDistance() {
        int w = 200, h = 100, blur = 20;
        assertEquals(1f, EdgeFade.alpha(0f, 50f, w, h, blur, 0, 0, 0, 0), 1e-5f);
        assertEquals(0f, EdgeFade.alpha(100f, 50f, w, h, blur, 0, 0, 0, 0), 1e-5f);
        assertEquals(0f, EdgeFade.alpha(20f, 50f, w, h, blur, 0, 0, 0, 0), 1e-5f);
        float mid = EdgeFade.alpha(10f, 50f, w, h, blur, 0, 0, 0, 0);
        assertTrue("half-blur should be between, got " + mid, mid > 0.4f && mid < 0.6f);
        assertEquals(EdgeFade.distToRoundedEdge(10f, 50f, w, h, 0, 0, 0, 0), 10f, 1e-5f);
    }

    @Test public void roundedCornerFollowsASquircleNotACircle() {
        int w = 200, h = 200, r = 40, blur = 20;
        float outside = EdgeFade.distToRoundedEdge(0.5f, 0.5f, w, h, r, r, r, r);
        assertTrue("outside should be negative, d=" + outside, outside < 0f);
        assertEquals(1f, EdgeFade.alpha(0.5f, 0.5f, w, h, blur, r, r, r, r), 1e-5f);
        // 45° on a power-4 superellipse: (u^4 + u^4)=1 => u = 2^(-1/4).
        float on = r * (1f - (float) Math.pow(0.5, 1.0 / EdgeFade.CORNER_POWER));
        float circleOn = r * (1f - 1f / (float) Math.sqrt(2.0));
        assertTrue("squircle should meet the diagonal closer to the box corner",
                on < circleOn - 1f);
        float dEdge = EdgeFade.distToRoundedEdge(on, on, w, h, r, r, r, r);
        assertEquals(0f, dEdge, 0.05f);
        assertEquals(1f, EdgeFade.alpha(on, on, w, h, blur, r, r, r, r), 1e-4f);
        // A step inward in the same L4 metric by blur / r should reach alpha 0.
        float u = (r - on) / r;
        float uIn = u * (1f - blur / (float) r);
        float inward = r - uIn * r;
        float dIn = EdgeFade.distToRoundedEdge(inward, inward, w, h, r, r, r, r);
        assertEquals(blur, dIn, 0.08f);
        assertEquals(0f, EdgeFade.alpha(inward, inward, w, h, blur, r, r, r, r), 1e-4f);
        assertEquals(8f, EdgeFade.distToRoundedEdge(r + 10f, 8f, w, h, r, r, r, r), 1e-5f);
        // Where the arc meets the straight top edge, distance is still 0.
        assertEquals(0f, EdgeFade.distToRoundedEdge(r, 0f, w, h, r, r, r, r), 0.02f);
    }

    @Test public void cutoutAlphaCoversTheHoleAndFadesOutward() {
        float l = 40f, t = 40f, r = 80f, b = 80f, blur = 16f;
        // Centre of a 40×40 box is a circle of radius 20.
        assertEquals(1f, EdgeFade.cutoutAlpha(60f, 60f, l, t, r, b, blur), 0f);
        assertEquals(1f, EdgeFade.cutoutAlpha(60f, 40f, l, t, r, b, blur), 1e-5f);
        assertEquals(0f, EdgeFade.cutoutAlpha(60f, 40f - blur, l, t, r, b, blur), 1e-4f);
        float mid = EdgeFade.cutoutAlpha(60f, 40f - blur * 0.5f, l, t, r, b, blur);
        assertTrue("half-blur " + mid, mid > 0.4f && mid < 0.6f);
        assertEquals(0f, EdgeFade.cutoutAlpha(200f, 200f, l, t, r, b, blur), 0f);
        assertEquals(0f, EdgeFade.cutoutAlpha(60f, 60f, l, t, r, b, 0f), 0f);
    }

    @Test public void cutoutTileIsDrawnOnlyAroundTheHole() {
        int s = 200, blur = 16;
        int mix = 0xFF336699;
        Bitmap bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        bmp.eraseColor(Color.WHITE);
        EdgeFade fade = new EdgeFade();
        fade.ensure(s, s, blur, 0, 0, 0, 0, new Rect[]{ new Rect(80, 80, 120, 120) });
        fade.setColor(mix);
        fade.draw(new Canvas(bmp));
        // Away from the 16 px edge bands and the hole at 80..120.
        assertEquals(Color.WHITE, bmp.getPixel(30, 50) | 0);
        int hole = bmp.getPixel(100, 100);
        assertTrue(Math.abs(((mix >> 16) & 0xff) - ((hole >> 16) & 0xff)) <= 2);
        int tex = fade.overlayTexels();
        int holeTile = (40 + 2 * blur) * (40 + 2 * blur);
        assertTrue("cutout tile should be counted, tex=" + tex, tex >= holeTile);
        assertTrue("still far below the screen, tex=" + tex, tex < s * s / 4);
    }

    @Test public void blurAndCornerRadiiAreClamped() {
        assertEquals(0, EdgeFade.clampBlur(16, 0, 100));
        assertEquals(50, EdgeFade.clampBlur(80, 200, 100));
        assertEquals(0, EdgeFade.clampCorner(-4, 200, 100));
        assertEquals(50, EdgeFade.clampCorner(80, 200, 100));
        assertEquals(40, EdgeFade.clampCorner(40, 200, 100));
    }

    @Test public void maskCoversTheRoundedCornerAndLeavesTheCentreClear() {
        int s = 160, r = 32, blur = 24;
        int mix = StripePattern.perceivedMix(Color.WHITE, Color.BLACK, 8, 8);
        Bitmap bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        bmp.eraseColor(Color.WHITE);
        EdgeFade fade = new EdgeFade();
        fade.ensure(s, s, blur, r, r, r, r);
        fade.setColor(mix);
        fade.draw(new Canvas(bmp));
        assertEquals(Color.WHITE, bmp.getPixel(s / 2, s / 2) | 0);
        // The very corner is fully the mix colour (no stripe peeking).
        int corner = bmp.getPixel(0, 0);
        assertTrue(Math.abs(((mix >> 16) & 0xff) - ((corner >> 16) & 0xff)) <= 2);
        assertTrue(Math.abs(((mix >> 8) & 0xff) - ((corner >> 8) & 0xff)) <= 2);
        // Mid top edge is also close to the mix (almost opaque at 0.5 px).
        int edge = bmp.getPixel(s / 2, 0);
        assertTrue(Math.abs(((mix >> 16) & 0xff) - ((edge >> 16) & 0xff)) <= 8);
    }

    @Test public void overlayUsesEdgeTilesInsteadOfAFullScreenMask() {
        int w = 800, h = 1200, r = 40, blur = 64;
        EdgeFade fade = new EdgeFade();
        fade.ensure(w, h, blur, r, r, r, r);
        fade.setColor(0xFFBCBCBC);
        int tex = fade.overlayTexels();
        assertTrue("overlay texels " + tex + " should be far below " + (w * h),
                tex > 0 && tex < w * h / 4);
        // Four corners of size (r+blur)^2 plus two 1-wide ramps.
        int corner = (r + blur) * (r + blur) * 4;
        assertTrue("texels " + tex + " vs corners " + corner, tex <= corner + 2 * blur + 8);
    }

    @Test public void centreOfAWhiteFieldStaysWhiteWhenTheVignetteIsDrawn() {
        int s = 200, blur = 40, r = 24;
        Bitmap bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        bmp.eraseColor(Color.BLACK);
        // Paint a white interior, then overlay the fade; the centre must stay black
        // if we start from black, and white if we start from white.
        EdgeFade fade = new EdgeFade();
        fade.ensure(s, s, blur, r, r, r, r);
        fade.setColor(0xFFBCBCBC);
        bmp.eraseColor(Color.WHITE);
        fade.draw(new Canvas(bmp));
        assertEquals(Color.WHITE, bmp.getPixel(s / 2, s / 2));
        assertEquals(Color.WHITE, bmp.getPixel(s / 2, blur + 2));
        assertEquals(Color.WHITE, bmp.getPixel(blur + 2, s / 2));
        bmp.eraseColor(Color.BLACK);
        fade.draw(new Canvas(bmp));
        assertEquals(Color.BLACK, bmp.getPixel(s / 2, s / 2));
        assertEquals(Color.BLACK, bmp.getPixel(s / 2, blur + 2));
    }

    @Test public void unionKeepsTheEdgeBandBesideATopCutout() {
        int w = 200, h = 200, blur = 16;
        float l = 80f, top = 0f, r = 120f, b = 40f;
        float far = EdgeFade.unionAlpha(10f, 4f, w, h, blur, blur, 0, 0, 0, 0, l, top, r, b);
        assertEquals(EdgeFade.alpha(10f, 4f, w, h, blur, 0, 0, 0, 0), far, 1e-5f);
        assertTrue("far top edge should be strong, " + far, far > 0.7f);
        float beside = EdgeFade.unionAlpha(70f, 4f, w, h, blur, blur, 0, 0, 0, 0, l, top, r, b);
        float edge = EdgeFade.alpha(70f, 4f, w, h, blur, 0, 0, 0, 0);
        float cut = EdgeFade.cutoutAlpha(70f, 4f, l, top, r, b, blur);
        assertEquals(Math.max(edge, cut), beside, 1e-5f);
        assertTrue("top band beside the hole must stay, union=" + beside
                + " edge=" + edge + " cut=" + cut, beside >= edge - 1e-6f && beside > 0.7f);
        assertEquals(1f, EdgeFade.unionAlpha(100f, 10f, w, h, blur, blur, 0, 0, 0, 0, l, top, r, b), 0f);
    }

    @Test public void unionAlsoKeepsASideEdgeBesideALeftCutout() {
        int w = 200, h = 200, blur = 16;
        float l = 0f, top = 80f, r = 40f, b = 120f;
        float beside = EdgeFade.unionAlpha(4f, 70f, w, h, blur, blur, 0, 0, 0, 0, l, top, r, b);
        float edge = EdgeFade.alpha(4f, 70f, w, h, blur, 0, 0, 0, 0);
        assertEquals(Math.max(edge, EdgeFade.cutoutAlpha(4f, 70f, l, top, r, b, blur)), beside, 1e-5f);
        assertTrue("left band beside the hole must stay, " + beside, beside >= edge - 1e-6f && beside > 0.7f);
    }

    @Test public void drawnTopEdgeStaysContinuousBesideATouchingCutout() {
        int s = 200, blur = 16;
        int mix = 0xFF336699;
        Bitmap bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        bmp.eraseColor(Color.WHITE);
        EdgeFade fade = new EdgeFade();
        fade.ensure(s, s, blur, 0, 0, 0, 0, new Rect[]{ new Rect(80, 0, 120, 40) });
        fade.setColor(mix);
        fade.draw(new Canvas(bmp));
        assertEquals(Color.WHITE, bmp.getPixel(s / 2, s / 2) | 0);
        int hole = bmp.getPixel(100, 10);
        assertTrue("hole should be the mix, " + Integer.toHexString(hole),
                Math.abs(((mix >> 16) & 0xff) - ((hole >> 16) & 0xff)) <= 2);
        assertNearMix(mix, bmp.getPixel(20, 3), 30);
        assertNearMix(mix, bmp.getPixel(70, 3), 30);
        assertNearMix(mix, bmp.getPixel(130, 3), 30);
    }

    private static void assertNearMix(int mix, int px, int tol) {
        int dr = Math.abs(((mix >> 16) & 0xff) - ((px >> 16) & 0xff));
        int dg = Math.abs(((mix >> 8) & 0xff) - ((px >> 8) & 0xff));
        int db = Math.abs((mix & 0xff) - (px & 0xff));
        assertTrue("pixel " + Integer.toHexString(px) + " far from mix " + Integer.toHexString(mix),
                dr <= tol && dg <= tol && db <= tol);
    }
}
