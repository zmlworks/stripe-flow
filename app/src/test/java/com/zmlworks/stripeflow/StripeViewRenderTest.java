package com.zmlworks.stripeflow;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

/** The pixels actually drawn, not only the numbers the engine computes. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class StripeViewRenderTest {

    /** The drawn picture is the screen-to-tile map u = c*(x-px) + s*(y-py) + offset. */
    @Test public void drawnPixelsFollowTheAngleThePivotAndTheOffset() {
        int w = 200, h = 120;
        float angle = 0.5f, px = 70f, py = 30f, offset = 5.3f;
        StripeView v = view(w, h, 3, 5, 0f);
        v.setState(angle, px, py, offset);
        Bitmap bmp = draw(v);
        double c = Math.cos(angle), s = Math.sin(angle);
        int wrong = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                double u = c * (x + 0.5 - px) + s * (y + 0.5 - py) + offset;
                int want = StripePattern.colorFromPhase((float) u, 3, 5);
                if (bmp.getPixel(x, y) != want) wrong++;
            }
        }
        // Only pixels whose centre sits on a stripe edge may differ.
        assertTrue("wrong pixels=" + wrong, wrong < w * h / 100);
    }

    @Test public void slowFlowMovesTheStripesSmoothlyThroughEveryWrap() {
        int w = 240, h = 60, fps = 60, seconds = 30;
        float speed = 3f;
        for (int[] wd : new int[][] { { 8, 8 }, { 3, 5 } }) {
            StripeView v = view(w, h, wd[0], wd[1], speed);
            int period = wd[0] + wd[1];
            double c = Math.cos(StripePattern.BASE_ANGLE_RAD);
            int row = h / 2;
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            int[] prev = new int[w * h], cur = new int[w * h];
            int[] line = new int[w];
            int edge = -1, edge0 = -1, wraps = 0, maxJump = 0, maxOther = 0;
            float prevOffset = 0f;
            for (int i = 0; i <= fps * seconds; i++) {
                v.setElapsedNanos(i * (1_000_000_000L / fps));
                bmp.eraseColor(0);
                v.draw(new Canvas(bmp));
                bmp.getPixels(cur, 0, w, 0, 0, w, h);
                System.arraycopy(cur, row * w, line, 0, w);
                if (i == 0) {
                    edge = edge0 = nearestEdge(line, 20);
                } else {
                    int next = nearestEdge(line, edge);
                    // The tracked edge only moves forward, by at most one pixel a frame.
                    assertTrue("frame " + i + " edge " + edge + " -> " + next, next >= edge && next - edge <= 1);
                    edge = next;
                    // And it keeps pace with speed / cos(angle) the whole time.
                    double want = edge0 + speed * (i / (double) fps) / c;
                    assertEquals("frame " + i, want, edge, 1.5);
                    int changed = 0;
                    for (int k = 0; k < cur.length; k++) if (cur[k] != prev[k]) changed++;
                    if (v.offset() > prevOffset) {
                        wraps++;
                        maxJump = Math.max(maxJump, changed);
                    } else {
                        maxOther = Math.max(maxOther, changed);
                    }
                }
                prevOffset = v.offset();
                int[] t = prev; prev = cur; cur = t;
            }
            // 30 s at 3 px/s covers 90 px of phase.
            assertEquals(Math.floor(speed * seconds / period), wraps, 1.0);
            assertTrue("changed pixels at a wrap=" + maxJump + " otherwise at most " + maxOther,
                    maxJump <= maxOther + 2);
        }
    }

    private static int nearestEdge(int[] line, int from) {
        int best = -1;
        for (int x = 1; x < line.length; x++) {
            if (line[x] != line[x - 1] && (best < 0 || Math.abs(x - from) < Math.abs(best - from))) best = x;
        }
        assertTrue("no edge", best >= 0);
        return best;
    }

    private static StripeView view(int w, int h, int wa, int wb, float speed) {
        StripeView v = new StripeView(Robolectric.buildActivity(SettingsActivity.class).setup().get());
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        v.layout(0, 0, w, h);
        v.configure(wa, wb, speed, StripePattern.BASE_ANGLE_DEG, false, 0f, Prefs.ROT_CW, false, 1L,
                StripePattern.SCHEME_BW);
        return v;
    }

    private static Bitmap draw(StripeView v) {
        Bitmap bmp = Bitmap.createBitmap(v.getWidth(), v.getHeight(), Bitmap.Config.ARGB_8888);
        v.draw(new Canvas(bmp));
        return bmp;
    }
}
