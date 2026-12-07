package com.yaqeen.trade;

import android.content.Context;
import android.provider.Settings;

/**
 * One place that decides whether motion is allowed. The system animator scale at 0 means the
 * user (or battery saver) turned animations off, which is what "reduce motion" means on Android.
 * When motion is off every animated surface draws a single still frame and never starts a loop.
 */
public final class Motion {
    private Motion() {}

    /**
     * How much motion to draw: 1 normally, 0.45 when the system animator scale is 0 (battery saver
     * or "remove animations"). It never returns 0: the brand motion stays visible, just calmer,
     * because a still screen is what "nothing works" looks like to the person holding the phone.
     */
    public static float intensity(Context c) {
        return reduced(c) ? 0.45f : 1f;
    }

    public static boolean reduced(Context c) {
        try {
            return Settings.Global.getFloat(c.getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f;
        } catch (Throwable t) {
            return false;
        }
    }
}
