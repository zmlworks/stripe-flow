package com.zmlworks.stripeflow;

/**
 * Smooth, deterministic wander of the rotation pivot, kept on screen.
 * A sum of slow incommensurate sines; no jumps from frame to frame.
 */
final class PivotWander {
    private PivotWander() {}

    static final float MARGIN = 0.08f;
    private static final float[] PX = {41f, 63f, 89f};
    private static final float[] PY = {47f, 71f, 97f};
    private static final float[] AX = {0.50f, 0.32f, 0.18f};
    private static final float[] AY = {0.50f, 0.32f, 0.18f};

    /** Writes the pivot (x, y) at time {@code t} seconds into {@code out[0], out[1]}. */
    static void position(float t, float width, float height, long seed, float[] out) {
        position(t, width, height, seed, out, 0f);
    }

    /**
     * Like {@link #position(float, float, float, long, float[])}, with
     * {@code shapeK} applied to the unit wander so the pivot spends more time
     * toward the edges when k is larger. k &lt;= 0 leaves the wave unshaped.
     */
    static void position(float t, float width, float height, long seed, float[] out, float shapeK) {
        float nx = SlowNoise.wave(t, seed, PX, AX, 0x51);
        float ny = SlowNoise.wave(t, seed, PY, AY, 0xA3);
        if (shapeK > 0f) {
            nx = SmoothDrift.shape(nx, shapeK);
            ny = SmoothDrift.shape(ny, shapeK);
        }
        float mx = Math.max(8f, width * MARGIN);
        float my = Math.max(8f, height * MARGIN);
        float rw = width - 2f * mx, rh = height - 2f * my;
        if (rw < 0f) rw = 0f;
        if (rh < 0f) rh = 0f;
        out[0] = mx + rw * (0.5f + 0.5f * nx);
        out[1] = my + rh * (0.5f + 0.5f * ny);
    }
}
