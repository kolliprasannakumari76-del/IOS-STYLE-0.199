package com.liquidglass.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.view.View;

public class WallpaperView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean dark;

    public WallpaperView(Context context) {
        super(context);
        dark = Ui.isDark(context);
        setLayerType(View.LAYER_TYPE_HARDWARE, null);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();
        if (dark) {
            paint.setShader(new LinearGradient(0, 0, w, h,
                    new int[]{0xFF080D1E, 0xFF18264B, 0xFF241C48, 0xFF090D1C},
                    null, Shader.TileMode.CLAMP));
        } else {
            paint.setShader(new LinearGradient(0, 0, w * 0.8f, h,
                    new int[]{0xFF9BCBEE, 0xFFB8B8F0, 0xFFE4BFE0, 0xFF8DC6D9},
                    null, Shader.TileMode.CLAMP));
        }
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);

        // Large, soft colour fields create depth behind transparent glass layers.
        if (dark) {
            glow(canvas, w * 0.86f, h * 0.20f, w * 0.72f, 0x664B83FF);
            glow(canvas, w * 0.14f, h * 0.54f, w * 0.70f, 0x554D3BBF);
            glow(canvas, w * 0.82f, h * 0.82f, w * 0.64f, 0x4437C5C9);
        } else {
            glow(canvas, w * 0.84f, h * 0.18f, w * 0.78f, 0x66FFFFFF);
            glow(canvas, w * 0.12f, h * 0.53f, w * 0.76f, 0x6687A8FF);
            glow(canvas, w * 0.80f, h * 0.80f, w * 0.75f, 0x66F28CCB);
        }
    }

    private void glow(Canvas canvas, float x, float y, float radius, int color) {
        paint.setShader(new RadialGradient(x, y, radius,
                new int[]{color, color & 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(x, y, radius, paint);
        paint.setShader(null);
    }
}
