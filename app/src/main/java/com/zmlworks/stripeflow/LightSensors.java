package com.zmlworks.stripeflow;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorManager;

/** Presence of a light sensor. Tests may override {@link #availableOverride}. */
final class LightSensors {
    private LightSensors() {}

    /** Non-null in tests to force the settings item on or off. */
    static Boolean availableOverride;

    static boolean available(Context c) {
        if (availableOverride != null) return availableOverride;
        if (c == null) return false;
        SensorManager sm = (SensorManager) c.getSystemService(Context.SENSOR_SERVICE);
        return sm != null && sm.getDefaultSensor(Sensor.TYPE_LIGHT) != null;
    }
}
