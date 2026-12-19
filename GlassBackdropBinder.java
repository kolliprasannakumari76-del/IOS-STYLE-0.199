package com.liquidglass.launcher;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import android.view.ViewGroup;

/** Captures only the generated wallpaper and supplies the matching crop to glass panels. */
public final class GlassBackdropBinder {
    private GlassBackdropBinder() {}

    public static void bind(View root, WallpaperView wallpaper) {
        root.post(() -> {
            int width = wallpaper.getWidth();
            int height = wallpaper.getHeight();
            if (width < 2 || height < 2) return;
            Bitmap backdrop = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            wallpaper.draw(new Canvas(backdrop));
            int[] wallpaperLocation = new int[2];
            wallpaper.getLocationInWindow(wallpaperLocation);
            apply(root, backdrop, wallpaperLocation[0], wallpaperLocation[1]);
        });
    }

    private static void apply(View view, Bitmap backdrop, int wallpaperX, int wallpaperY) {
        if (view instanceof GlassPanel) {
            int[] location = new int[2];
            view.getLocationInWindow(location);
            ((GlassPanel) view).setRefractedBackdrop(backdrop,
                    location[0] - wallpaperX, location[1] - wallpaperY);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                apply(group.getChildAt(i), backdrop, wallpaperX, wallpaperY);
            }
        }
    }
}
