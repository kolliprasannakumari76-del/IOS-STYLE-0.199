package com.liquidglass.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.widget.FrameLayout;

import java.util.Random;

/**
 * A native Canvas-rendered glass material. It uses actual alpha transmission,
 * layered specular reflections, edge Fresnel-style highlights and fine surface
 * grain. It deliberately does not use CSS or a generic blur filter.
 */
public class GlassPanel extends FrameLayout {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();
    private final RectF bounds = new RectF();
    private float cornerRadius;
    private boolean dark;
    private Bitmap refractedBackdrop;
    private float[] refractionMesh;
    private static final int MESH_COLUMNS = 12;
    private static final int MESH_ROWS = 12;

    public GlassPanel(Context context) { this(context, null); }
    public GlassPanel(Context context, AttributeSet attrs) {
        super(context, attrs);
        setWillNotDraw(false);
        setLayerType(LAYER_TYPE_HARDWARE, null);
        cornerRadius = Ui.dp(context, 26);
        dark = Ui.isDark(context);
        setClipToPadding(false);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;
        bounds.set(0.8f, 0.8f, w - 0.8f, h - 0.8f);
        clipPath.reset();
        clipPath.addRoundRect(bounds, cornerRadius, cornerRadius, Path.Direction.CW);

        int top = dark ? 0x3DFFFFFF : 0x78FFFFFF;
        int mid = dark ? 0x1CDAE5FF : 0x39FFFFFF;
        int bottom = dark ? 0x30242C49 : 0x28D9E8FF;

        int save = canvas.save();
        canvas.clipPath(clipPath);

        // Sample the actual wallpaper pixels beneath this panel and gently warp
        // them with a native Canvas mesh before layering the glass reflections.
        if (refractedBackdrop != null && refractionMesh != null) {
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(null);
            paint.setAlpha(255);
            paint.setFilterBitmap(true);
            canvas.drawBitmapMesh(refractedBackdrop, MESH_COLUMNS, MESH_ROWS,
                    refractionMesh, 0, null, 0, paint);
        }

        // Light transmission through the panel: the wallpaper remains visible.
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(0, 0, w * 0.22f, h,
                new int[]{top, mid, bottom}, null, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(bounds, cornerRadius, cornerRadius, paint);
        paint.setShader(null);

        // Broad cool reflection near the upper edge.
        paint.setShader(new LinearGradient(0, 0, 0, h * 0.62f,
                new int[]{dark ? 0x48FFFFFF : 0x9AFFFFFF, 0x16FFFFFF, 0x00FFFFFF},
                new float[]{0f, 0.23f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(bounds, cornerRadius, cornerRadius, paint);
        paint.setShader(null);

        // Curved specular streaks suggest a polished, slightly curved glass surface.
        Path streak = new Path();
        streak.moveTo(-w * 0.08f, h * 0.18f);
        streak.cubicTo(w * 0.25f, -h * 0.05f, w * 0.56f, h * 0.04f, w * 1.08f, h * 0.26f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(2f, Ui.dp(getContext(), 5)));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setShader(new LinearGradient(0, 0, w, h * 0.30f,
                new int[]{0x00FFFFFF, dark ? 0x26FFFFFF : 0x65FFFFFF, 0x00FFFFFF},
                null, Shader.TileMode.CLAMP));
        canvas.drawPath(streak, paint);
        paint.setShader(null);

        // Fine grain breaks up the perfectly digital surface.
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(dark ? 0x0EFFFFFF : 0x12FFFFFF);
        Random random = new Random(72);
        int dots = Math.max(30, (int) (w * h / 5200f));
        float dotRadius = Ui.dp(getContext(), 0.45f);
        for (int i = 0; i < dots; i++) {
            float x = random.nextFloat() * w;
            float y = random.nextFloat() * h;
            canvas.drawCircle(x, y, dotRadius, paint);
        }
        canvas.restoreToCount(save);

        // Double edge: a bright outer rim and a quieter inner lower edge.
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Ui.dp(getContext(), 1.15f));
        paint.setColor(dark ? 0x76FFFFFF : 0xB8FFFFFF);
        canvas.drawRoundRect(bounds, cornerRadius, cornerRadius, paint);
        RectF inner = new RectF(bounds);
        inner.inset(Ui.dp(getContext(), 1.8f), Ui.dp(getContext(), 1.8f));
        paint.setStrokeWidth(Ui.dp(getContext(), 0.6f));
        paint.setColor(dark ? 0x263B4B79 : 0x328BA9D8);
        canvas.drawRoundRect(inner, cornerRadius - Ui.dp(getContext(), 2), cornerRadius - Ui.dp(getContext(), 2), paint);
        paint.setStyle(Paint.Style.FILL);
    }

    public void setGlassRadiusDp(float radius) {
        cornerRadius = Ui.dp(getContext(), radius);
        invalidate();
    }

    /** Assigns the wallpaper crop directly beneath this panel for refraction. */
    public void setRefractedBackdrop(Bitmap wallpaper, int left, int top) {
        if (wallpaper == null || getWidth() < 2 || getHeight() < 2) return;
        int sourceLeft = Math.max(0, Math.min(left, wallpaper.getWidth() - 1));
        int sourceTop = Math.max(0, Math.min(top, wallpaper.getHeight() - 1));
        int sourceWidth = Math.max(1, Math.min(getWidth(), wallpaper.getWidth() - sourceLeft));
        int sourceHeight = Math.max(1, Math.min(getHeight(), wallpaper.getHeight() - sourceTop));
        Bitmap crop = Bitmap.createBitmap(wallpaper, sourceLeft, sourceTop, sourceWidth, sourceHeight);
        if (crop.getWidth() != getWidth() || crop.getHeight() != getHeight()) {
            refractedBackdrop = Bitmap.createScaledBitmap(crop, getWidth(), getHeight(), true);
            if (crop != wallpaper && !crop.isRecycled()) crop.recycle();
        } else {
            refractedBackdrop = crop;
        }
        buildRefractionMesh();
        invalidate();
    }

    private void buildRefractionMesh() {
        float width = getWidth();
        float height = getHeight();
        refractionMesh = new float[(MESH_COLUMNS + 1) * (MESH_ROWS + 1) * 2];
        int index = 0;
        float amplitude = Ui.dp(getContext(), 1.7f);
        for (int row = 0; row <= MESH_ROWS; row++) {
            float y = height * row / MESH_ROWS;
            float ny = row / (float) MESH_ROWS;
            for (int col = 0; col <= MESH_COLUMNS; col++) {
                float x = width * col / MESH_COLUMNS;
                float nx = col / (float) MESH_COLUMNS;
                float edge = (float) (Math.sin(Math.PI * nx) * Math.sin(Math.PI * ny));
                float dx = amplitude * edge * (float) Math.sin(ny * Math.PI * 5.0);
                float dy = amplitude * edge * (float) Math.sin(nx * Math.PI * 4.0);
                refractionMesh[index++] = x + dx;
                refractionMesh[index++] = y + dy;
            }
        }
    }
}
