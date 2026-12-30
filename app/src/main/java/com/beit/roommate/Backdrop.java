package com.beit.roommate;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

/** A lively background in the app's colors: glowing orbs, rising sparks and light streaks. */
final class Backdrop extends Drawable {
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    @Override public void draw(Canvas c) {
        float w = getBounds().width(), h = getBounds().height();
        float t = SystemClock.uptimeMillis() / 1000f;
        c.drawColor(0xfffbf3e6);
        for (int i = 0; i < 5; i++) {
            float x = w * (0.5f + 0.45f * (float) Math.sin(t * (0.5f + i * 0.13f) + i * 2));
            float y = h * (0.5f + 0.45f * (float) Math.cos(t * (0.4f + i * 0.09f) + i));
            float r = w * (0.3f + 0.08f * (float) Math.sin(t * 2 + i));
            int color = i % 2 == 0 ? 0x66d9a05b : 0x55a9825a;
            p.setShader(new RadialGradient(x, y, r, color, color & 0x00ffffff, Shader.TileMode.CLAMP));
            c.drawCircle(x, y, r, p);
        }
        p.setShader(null);
        p.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 4; i++) {
            float k = (t * 0.45f + i * 0.25f) % 1;
            float x = k * (w * 1.6f) - w * 0.3f, y = h * (0.12f + 0.25f * i);
            p.setStrokeWidth(w * 0.008f);
            p.setColor(0x55c98a3f);
            c.drawLine(x, y, x + w * 0.18f, y - w * 0.09f, p);
        }
        for (int i = 0; i < 28; i++) {
            float k = (t * (0.08f + (i % 5) * 0.025f) + i * 0.137f) % 1;
            float x = w * ((i * 0.618f) % 1) + (float) Math.sin(t * 2 + i) * w * 0.02f;
            float size = w * (0.004f + (i % 3) * 0.003f) * (1 + 0.5f * (float) Math.sin(t * 5 + i));
            p.setColor(i % 3 == 0 ? 0xccf3b13c : 0x99b07d45);
            c.drawCircle(x, h * (1 - k), size, p);
        }
        scheduleSelf(this::invalidateSelf, SystemClock.uptimeMillis() + 40);
    }

    @Override public void setAlpha(int alpha) {}
    @Override public void setColorFilter(ColorFilter filter) {}
    @Override public int getOpacity() { return PixelFormat.OPAQUE; }
}
