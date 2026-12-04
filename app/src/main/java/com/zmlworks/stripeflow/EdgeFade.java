package com.zmlworks.stripeflow;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;

/**
 * A soft fade from the stripe field to the perceived average colour, following
 * the rounded corners of the display (a squircle / superellipse of power 4,
 * not a circle). Only the four edge bands, four corner tiles, and optional
 * cutout tiles are drawn; the centre is left untouched, so a colour filter
 * cannot tint the stripes. The alpha tiles are rebuilt when the size, blur
 * width, corner radii or cutouts change. Recolouring is {@link Paint#setColor}.
 */
final class EdgeFade {
    /** Superellipse power. 2 is a circle; 4 is a squircle that stays closer to the box corner. */
    static final float CORNER_POWER = 4f;

    private int width, height, blur, cutoutBlur, rtl, rtr, rbr, rbl;
    private int color = 0;
    private final Paint paint = new Paint(0);
    private final Rect srcV = new Rect();
    private final Rect srcH = new Rect();
    private final Rect dst = new Rect();
    /** 1 x blur, y = 0 is the outer (opaque) end. */
    private Bitmap vRamp;
    /** blur x 1, x = 0 is the outer (opaque) end. */
    private Bitmap hRamp;
    private Bitmap tl, tr, br, bl;
    private Rect[] cutouts = new Rect[0];
    private Bitmap[] cutoutTiles = new Bitmap[0];
    private int[] cutoutOx = new int[0], cutoutOy = new int[0];

    EdgeFade() {
        paint.setDither(false);
        paint.setFilterBitmap(false);
        paint.setAntiAlias(false);
    }

    /**
     * Signed distance from a top-left corner pocket to a squircle of the given
     * radius: positive inward, zero on the curve, negative in the cut-off.
     */
    static float cornerDist(float x, float y, int radius) {
        if (radius > 0 && x < radius && y < radius) {
            float u = (radius - x) / radius;
            float v = (radius - y) / radius;
            if (u < 0f) u = 0f;
            if (v < 0f) v = 0f;
            double p = Math.pow(
                    Math.pow(u, CORNER_POWER) + Math.pow(v, CORNER_POWER),
                    1.0 / CORNER_POWER);
            return radius * (1f - (float) p);
        }
        return Math.min(x, y);
    }

    /**
     * Signed distance to the rounded-rect edge: positive inward, zero on the
     * physical edge, negative outside (in the cut-off corner).
     */
    static float distToRoundedEdge(float x, float y, int width, int height,
                                   int rtl, int rtr, int rbr, int rbl) {
        if (width <= 0 || height <= 0) return 0f;
        if (x < rtl && y < rtl && rtl > 0) return cornerDist(x, y, rtl);
        if (x > width - rtr && y < rtr && rtr > 0) {
            return cornerDist(width - x, y, rtr);
        }
        if (x > width - rbr && y > height - rbr && rbr > 0) {
            return cornerDist(width - x, height - y, rbr);
        }
        if (x < rbl && y > height - rbl && rbl > 0) {
            return cornerDist(x, height - y, rbl);
        }
        return Math.min(Math.min(x, y), Math.min(width - x, height - y));
    }

    /**
     * Signed distance to a stadium / circular rounded rectangle (radius is
     * half the shorter side). Positive outside, negative or zero inside.
     */
    static float distToRoundRect(float x, float y, float left, float top, float right, float bottom) {
        float w = right - left, h = bottom - top;
        if (w <= 0f || h <= 0f) return Float.POSITIVE_INFINITY;
        float cr = Math.min(w, h) * 0.5f;
        float cx = (left + right) * 0.5f;
        float cy = (top + bottom) * 0.5f;
        float qx = Math.abs(x - cx) - (w * 0.5f - cr);
        float qy = Math.abs(y - cy) - (h * 0.5f - cr);
        float ox = Math.max(qx, 0f), oy = Math.max(qy, 0f);
        return Math.min(Math.max(qx, qy), 0f) + (float) Math.hypot(ox, oy) - cr;
    }

    /** Opacity of the fade around a cutout: 1 inside and on the edge, 0 past {@code blur}. */
    static float cutoutAlpha(float x, float y, float left, float top, float right, float bottom, float blur) {
        if (blur <= 0f) return 0f;
        float d = distToRoundRect(x, y, left, top, right, bottom);
        if (d <= 0f) return 1f;
        return alphaAtDist(d, blur);
    }

    /**
     * Union of the screen-edge fade and the cutout fade: the stronger of the
     * two alphas. Used so a cutout on an edge does not erase that edge band.
     */
    static float unionAlpha(float x, float y, int width, int height,
                            float edgeBlur, float cutoutBlur,
                            int rtl, int rtr, int rbr, int rbl,
                            float left, float top, float right, float bottom) {
        float edge = alpha(x, y, width, height, edgeBlur, rtl, rtr, rbr, rbl);
        float cut = cutoutAlpha(x, y, left, top, right, bottom, cutoutBlur);
        return Math.max(edge, cut);
    }

    /** Opacity of the overlay: 1 on or outside the physical edge, 0 past {@code blur}. */
    static float alpha(float x, float y, int width, int height, float blur,
                       int rtl, int rtr, int rbr, int rbl) {
        if (blur <= 0f) return 0f;
        float d = distToRoundedEdge(x, y, width, height, rtl, rtr, rbr, rbl);
        if (d <= 0f) return 1f;
        return alphaAtDist(d, blur);
    }

    static float alphaAtDist(float dist, float radius) {
        if (radius <= 0f) return 0f;
        if (dist >= radius) return 0f;
        if (dist <= 0f) return 1f;
        float u = dist / radius;
        float s = u * u * (3f - 2f * u);
        return 1f - s;
    }

    /**
     * Alpha in a top-left corner tile of size {@code radius + blur}. The tile
     * covers the rounded pocket and the adjoining straight-edge fade so the
     * side bands can start after {@code radius + blur} without a gap.
     */
    static float cornerAlpha(float x, float y, int radius, float blur) {
        if (blur <= 0f) return 0f;
        float d = cornerDist(x, y, radius);
        if (d <= 0f) return 1f;
        return alphaAtDist(d, blur);
    }

    static int clampBlur(int blur, int width, int height) {
        if (blur <= 0 || width <= 0 || height <= 0) return 0;
        return Math.min(blur, Math.min(width, height) / 2);
    }

    static int clampCorner(int radius, int width, int height) {
        if (radius <= 0 || width <= 0 || height <= 0) return 0;
        return Math.min(radius, Math.min(width, height) / 2);
    }

    void ensure(int width, int height, int blur, int rtl, int rtr, int rbr, int rbl) {
        ensure(width, height, blur, rtl, rtr, rbr, rbl, null, 0);
    }

    void ensure(int width, int height, int blur, int rtl, int rtr, int rbr, int rbl,
                Rect[] cutoutRects) {
        ensure(width, height, blur, rtl, rtr, rbr, rbl, cutoutRects, blur);
    }

    void ensure(int width, int height, int blur, int rtl, int rtr, int rbr, int rbl,
                Rect[] cutoutRects, int cutoutBlur) {
        int b = clampBlur(blur, width, height);
        int cb = clampBlur(cutoutBlur, width, height);
        int ctl = clampCorner(rtl, width, height);
        int ctr = clampCorner(rtr, width, height);
        int cbr = clampCorner(rbr, width, height);
        int cbl = clampCorner(rbl, width, height);
        boolean cutsOk = (cb <= 0) ? this.cutouts.length == 0
                : sameCutouts(this.cutouts, cutoutRects);
        boolean haveEdge = b > 0 && vRamp != null;
        boolean haveCuts = this.cutouts.length == 0 || cutoutTiles.length == this.cutouts.length;
        if (this.width == width && this.height == height && this.blur == b
                && this.cutoutBlur == cb
                && this.rtl == ctl && this.rtr == ctr && this.rbr == cbr && this.rbl == cbl
                && cutsOk
                && (b <= 0 || haveEdge) && haveCuts) {
            return;
        }
        this.width = width;
        this.height = height;
        this.blur = b;
        this.cutoutBlur = cb;
        this.rtl = ctl;
        this.rtr = ctr;
        this.rbr = cbr;
        this.rbl = cbl;
        this.cutouts = (cb > 0) ? copyCutouts(cutoutRects) : new Rect[0];
        recycleTiles();
        if (width <= 0 || height <= 0) return;
        if (b > 0) {
            vRamp = makeVRamp(b);
            hRamp = makeHRamp(b);
            tl = makeCorner(ctl, b);
            tr = makeCorner(ctr, b);
            br = makeCorner(cbr, b);
            bl = makeCorner(cbl, b);
        }
        if (cb > 0) makeCutoutTiles();
    }

    private static Rect[] copyCutouts(Rect[] src) {
        if (src == null || src.length == 0) return new Rect[0];
        int n = 0;
        for (Rect r : src) if (r != null && r.width() > 0 && r.height() > 0) n++;
        Rect[] out = new Rect[n];
        int i = 0;
        for (Rect r : src) {
            if (r != null && r.width() > 0 && r.height() > 0) out[i++] = new Rect(r);
        }
        return out;
    }

    /** {@code have} is the filtered copy we keep; {@code src} is the caller's list. */
    private static boolean sameCutouts(Rect[] have, Rect[] src) {
        int n = 0;
        if (src != null) {
            for (Rect r : src) if (r != null && r.width() > 0 && r.height() > 0) n++;
        }
        if (have.length != n) return false;
        if (src == null) return true;
        int i = 0;
        for (Rect r : src) {
            if (r != null && r.width() > 0 && r.height() > 0) {
                if (!have[i].equals(r)) return false;
                i++;
            }
        }
        return true;
    }

    private void recycleTiles() {
        vRamp = recycle(vRamp);
        hRamp = recycle(hRamp);
        tl = recycle(tl);
        tr = recycle(tr);
        br = recycle(br);
        bl = recycle(bl);
        for (int i = 0; i < cutoutTiles.length; i++) cutoutTiles[i] = recycle(cutoutTiles[i]);
        cutoutTiles = new Bitmap[0];
        cutoutOx = new int[0];
        cutoutOy = new int[0];
    }

    private static Bitmap recycle(Bitmap b) {
        if (b != null) b.recycle();
        return null;
    }

    static Bitmap makeVRamp(int blur) {
        Bitmap bmp = Bitmap.createBitmap(1, blur, Bitmap.Config.ALPHA_8);
        bmp.setDensity(Bitmap.DENSITY_NONE);
        for (int y = 0; y < blur; y++) {
            float a = alphaAtDist(y + 0.5f, blur);
            bmp.setPixel(0, y, Math.round(a * 255f) << 24);
        }
        return bmp;
    }

    static Bitmap makeHRamp(int blur) {
        Bitmap bmp = Bitmap.createBitmap(blur, 1, Bitmap.Config.ALPHA_8);
        bmp.setDensity(Bitmap.DENSITY_NONE);
        for (int x = 0; x < blur; x++) {
            float a = alphaAtDist(x + 0.5f, blur);
            bmp.setPixel(x, 0, Math.round(a * 255f) << 24);
        }
        return bmp;
    }

    static Bitmap makeCorner(int radius, int blur) {
        int s = radius + blur;
        if (s <= 0) return null;
        Bitmap bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ALPHA_8);
        bmp.setDensity(Bitmap.DENSITY_NONE);
        int[] px = new int[s];
        for (int y = 0; y < s; y++) {
            for (int x = 0; x < s; x++) {
                float a = cornerAlpha(x + 0.5f, y + 0.5f, radius, blur);
                px[x] = Math.round(a * 255f) << 24;
            }
            bmp.setPixels(px, 0, s, 0, y, s, 1);
        }
        return bmp;
    }

    private void makeCutoutTiles() {
        int n = cutouts.length;
        cutoutTiles = new Bitmap[n];
        cutoutOx = new int[n];
        cutoutOy = new int[n];
        int b = Math.max(blur, cutoutBlur);
        int cb = cutoutBlur;
        for (int i = 0; i < n; i++) {
            Rect r = cutouts[i];
            int ox = r.left - b;
            int oy = r.top - b;
            int tw = r.width() + 2 * b;
            int th = r.height() + 2 * b;
            if (tw <= 0 || th <= 0) continue;
            Bitmap bmp = Bitmap.createBitmap(tw, th, Bitmap.Config.ALPHA_8);
            bmp.setDensity(Bitmap.DENSITY_NONE);
            int[] px = new int[tw];
            for (int y = 0; y < th; y++) {
                float wy = oy + y + 0.5f;
                for (int x = 0; x < tw; x++) {
                    float a = unionAlpha(ox + x + 0.5f, wy, width, height, blur, cb,
                            rtl, rtr, rbr, rbl, r.left, r.top, r.right, r.bottom);
                    px[x] = Math.round(a * 255f) << 24;
                }
                bmp.setPixels(px, 0, tw, 0, y, tw, 1);
            }
            cutoutTiles[i] = bmp;
            cutoutOx[i] = ox;
            cutoutOy[i] = oy;
        }
    }

    void setColor(int rgb) {
        int c = 0xFF000000 | rgb;
        if (c == color && paint.getColor() == c && paint.getColorFilter() == null) return;
        color = c;
        paint.setColorFilter(null);
        paint.setColor(c);
    }

    int color() { return color; }

    /** Texels in the edge tiles (for tests). Much smaller than a full-screen mask. */
    int overlayTexels() {
        int n = 0;
        if (vRamp != null) n += vRamp.getWidth() * vRamp.getHeight();
        if (hRamp != null) n += hRamp.getWidth() * hRamp.getHeight();
        if (tl != null) n += tl.getWidth() * tl.getHeight();
        if (tr != null) n += tr.getWidth() * tr.getHeight();
        if (br != null) n += br.getWidth() * br.getHeight();
        if (bl != null) n += bl.getWidth() * bl.getHeight();
        for (Bitmap b : cutoutTiles) {
            if (b != null) n += b.getWidth() * b.getHeight();
        }
        return n;
    }

    void draw(Canvas c) {
        if (width <= 0 || height <= 0) return;
        if ((vRamp == null || blur <= 0) && cutoutTiles.length == 0) return;
        if (paint.getColorFilter() != null || color == 0 || paint.getColor() != color) {
            setColor(color == 0 ? 0xFFBCBCBC : color);
        }
        if (vRamp == null || hRamp == null || blur <= 0) {
            drawCutouts(c);
            return;
        }
        int b = blur;
        int midX = width / 2;
        int midY = height / 2;

        c.save();
        clipOutCutouts(c, Math.max(b, cutoutBlur));
        int topL = rtl + b, topR = width - rtr - b;
        if (topR > topL) {
            srcV.set(0, 0, 1, b);
            dst.set(topL, 0, topR, b);
            c.drawBitmap(vRamp, srcV, dst, paint);
        }
        int botL = rbl + b, botR = width - rbr - b;
        if (botR > botL) {
            c.save();
            c.translate(0, height);
            c.scale(1f, -1f);
            srcV.set(0, 0, 1, b);
            dst.set(botL, 0, botR, b);
            c.drawBitmap(vRamp, srcV, dst, paint);
            c.restore();
        }
        int leftT = rtl + b, leftB = height - rbl - b;
        if (leftB > leftT) {
            srcH.set(0, 0, b, 1);
            dst.set(0, leftT, b, leftB);
            c.drawBitmap(hRamp, srcH, dst, paint);
        }
        int rightT = rtr + b, rightB = height - rbr - b;
        if (rightB > rightT) {
            c.save();
            c.translate(width, 0);
            c.scale(-1f, 1f);
            srcH.set(0, 0, b, 1);
            dst.set(0, rightT, b, rightB);
            c.drawBitmap(hRamp, srcH, dst, paint);
            c.restore();
        }
        drawCorner(c, tl, 0, 0, 1, 1, 0, 0, midX, midY);
        drawCorner(c, tr, width, 0, -1, 1, midX, 0, width, midY);
        drawCorner(c, br, width, height, -1, -1, midX, midY, width, height);
        drawCorner(c, bl, 0, height, 1, -1, 0, midY, midX, height);
        c.restore();
        drawCutouts(c);
    }

    private void clipOutCutouts(Canvas c, int b) {
        for (Rect r : cutouts) {
            c.clipOutRect(r.left - b, r.top - b, r.right + b, r.bottom + b);
        }
    }

    private void drawCutouts(Canvas c) {
        for (int i = 0; i < cutoutTiles.length; i++) {
            Bitmap tile = cutoutTiles[i];
            if (tile == null) continue;
            c.drawBitmap(tile, cutoutOx[i], cutoutOy[i], paint);
        }
    }

    private void drawCorner(Canvas c, Bitmap tile, int ox, int oy, int sx, int sy,
                            int clipL, int clipT, int clipR, int clipB) {
        if (tile == null) return;
        c.save();
        c.clipRect(clipL, clipT, clipR, clipB);
        c.translate(ox, oy);
        c.scale(sx, sy);
        c.drawBitmap(tile, 0, 0, paint);
        c.restore();
    }
}
