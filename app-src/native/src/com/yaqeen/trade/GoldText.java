package com.yaqeen.trade;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.widget.TextView;

/**
 * The Arabic lockup lines, in gold rather than pale text.
 *
 * A vertical champagne-to-gold gradient with a thin bright edge on the top of the strokes, the
 * same treatment the wordmark gets, so the Arabic reads as part of the metal lockup. Colours come
 * from Theme, so they can be retuned from the published theme.json.
 */
public final class GoldText extends TextView {

    private final LinearGradient gold;
    private final LinearGradient edge;

    public GoldText(Context c) {
        super(c);
        Theme t = Theme.get(c);
        gold = new LinearGradient(0f, 0f, 0f, 1f, new int[]{t.tagTop, t.tagBottom},
                new float[]{0f, 1f}, Shader.TileMode.CLAMP);
        edge = new LinearGradient(0f, 0f, 0f, 1f,
                new int[]{0x00FFFFFF, t.edgeColor, 0x00FFFFFF},
                new float[]{0f, 0.10f, 0.26f}, Shader.TileMode.CLAMP);
    }

    @Override protected void onSizeChanged(int nw, int nh, int ow, int oh) {
        super.onSizeChanged(nw, nh, ow, oh);
        Matrix m = new Matrix();
        m.setScale(1f, Math.max(1, nh));
        gold.setLocalMatrix(m);
        edge.setLocalMatrix(m);
    }

    @Override protected void onDraw(Canvas cv) {
        Paint p = getPaint();
        p.setShader(gold);
        super.onDraw(cv);
        p.setShader(edge);
        super.onDraw(cv);
        p.setShader(null);
    }
}
