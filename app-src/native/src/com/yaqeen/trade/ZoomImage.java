package com.yaqeen.trade;

import android.content.Context;
import android.graphics.Matrix;
import android.graphics.PointF;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.widget.ImageView;

/** ImageView with pinch-to-zoom, pan and double-tap zoom. */
public class ZoomImage extends ImageView {
    private final Matrix matrix = new Matrix();
    private final ScaleGestureDetector scaleDetector;
    private final GestureDetector gestureDetector;
    private float scale = 1f;
    private static final float MIN = 1f, MAX = 4f;
    private final PointF last = new PointF();
    private int activePointers = 0;

    public ZoomImage(Context c) { this(c, null); }

    public ZoomImage(Context c, AttributeSet a) {
        super(c, a);
        setScaleType(ScaleType.MATRIX);
        scaleDetector = new ScaleGestureDetector(c, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override public boolean onScale(ScaleGestureDetector d) {
                float target = scale * d.getScaleFactor();
                target = Math.max(MIN, Math.min(MAX, target));
                float factor = target / scale;
                scale = target;
                matrix.postScale(factor, factor, d.getFocusX(), d.getFocusY());
                clamp();
                setImageMatrix(matrix);
                return true;
            }
        });
        gestureDetector = new GestureDetector(c, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onDoubleTap(MotionEvent e) {
                float target = scale > 1.2f ? 1f : 2.5f;
                float factor = target / scale;
                scale = target;
                matrix.postScale(factor, factor, e.getX(), e.getY());
                clamp();
                setImageMatrix(matrix);
                return true;
            }
        });
    }

    @Override public void setImageBitmap(android.graphics.Bitmap b) {
        super.setImageBitmap(b);
        reset();
    }

    @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        if (scale <= 1.01f) reset();
    }

    public void reset() {
        scale = 1f;
        matrix.reset();
        post(new Runnable() {
            @Override public void run() {
                android.graphics.drawable.Drawable d = getDrawable();
                if (d == null || getWidth() == 0) return;
                float bw = d.getIntrinsicWidth(), bh = d.getIntrinsicHeight();
                if (bw <= 0 || bh <= 0) return;
                float s = Math.min(getWidth() / bw, getHeight() / bh);
                matrix.setScale(s, s);
                matrix.postTranslate((getWidth() - bw * s) / 2f, (getHeight() - bh * s) / 2f);
                setImageMatrix(matrix);
            }
        });
    }

    private void clamp() {
        android.graphics.drawable.Drawable d = getDrawable();
        if (d == null) return;
        float[] v = new float[9];
        matrix.getValues(v);
        float dx = v[Matrix.MTRANS_X], dy = v[Matrix.MTRANS_Y];
        float cw = d.getIntrinsicWidth() * v[Matrix.MSCALE_X];
        float ch = d.getIntrinsicHeight() * v[Matrix.MSCALE_Y];
        float maxX = Math.max(0, cw - getWidth()), maxY = Math.max(0, ch - getHeight());
        float nx = Math.min(0, Math.max(-maxX, dx));
        float ny = Math.min(0, Math.max(-maxY, dy));
        if (nx != dx || ny != dy) matrix.postTranslate(nx - dx, ny - dy);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        scaleDetector.onTouchEvent(e);
        gestureDetector.onTouchEvent(e);
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                activePointers = 1;
                last.set(e.getX(), e.getY());
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
                activePointers++;
                break;
            case MotionEvent.ACTION_POINTER_UP:
                activePointers = Math.max(1, activePointers - 1);
                break;
            case MotionEvent.ACTION_MOVE:
                if (activePointers == 1 && scale > 1.01f && !scaleDetector.isInProgress()) {
                    float dx = e.getX() - last.x, dy = e.getY() - last.y;
                    last.set(e.getX(), e.getY());
                    matrix.postTranslate(dx, dy);
                    clamp();
                    setImageMatrix(matrix);
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                activePointers = 0;
                break;
        }
        return true;
    }
}
