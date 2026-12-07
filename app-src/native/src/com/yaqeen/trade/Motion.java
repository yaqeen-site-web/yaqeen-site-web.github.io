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

    public static boolean reduced(Context c) {
        try {
            return Settings.Global.getFloat(c.getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f;
        } catch (Throwable t) {
            return false;
        }
    }
}
