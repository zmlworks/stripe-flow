package com.zmlworks.stripeflow;

import android.os.Build;
import android.view.RoundedCorner;
import android.view.WindowInsets;

/** OS-reported display corner radii in device pixels. All zeros if unknown. */
final class DisplayCorners {
    private DisplayCorners() {}

    /** Top-left, top-right, bottom-right, bottom-left. */
    static int[] radii(WindowInsets insets) {
        int[] r = new int[4];
        if (insets == null || Build.VERSION.SDK_INT < 31) return r;
        r[0] = raw(insets, RoundedCorner.POSITION_TOP_LEFT);
        r[1] = raw(insets, RoundedCorner.POSITION_TOP_RIGHT);
        r[2] = raw(insets, RoundedCorner.POSITION_BOTTOM_RIGHT);
        r[3] = raw(insets, RoundedCorner.POSITION_BOTTOM_LEFT);
        return r;
    }

    static boolean any(int[] r) {
        return r != null && r.length >= 4 && (r[0] > 0 || r[1] > 0 || r[2] > 0 || r[3] > 0);
    }

    private static int raw(WindowInsets insets, int position) {
        if (Build.VERSION.SDK_INT < 31) return 0;
        RoundedCorner c = insets.getRoundedCorner(position);
        return c == null ? 0 : Math.max(0, c.getRadius());
    }
}
