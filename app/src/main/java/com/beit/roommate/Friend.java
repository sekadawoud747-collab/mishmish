package com.beit.roommate;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/** The friend who joins the dance: tanoura, stick dance, and jumping. */
final class Friend extends View {
    static final int[] COLORS = {0xffe4572e, 0xfff3c623, 0xff2e8b57, 0xff2f6fed, 0xffc0399f, 0xffffffff};
    final Paint p = new Paint();
    final int px;
    int t;
    int scene = -1;
    int styles = 3;

    Friend(Context c, int px) {
        super(c);
        this.px = px;
    }

    @Override protected void onDraw(Canvas c) {
        int style = (t / 70) % styles;
        float cx = px * 14, x = px * 6, y = px * 11;
        if (scene >= 0) {
            if (scene >= 2) {
                c.save();
                c.clipRect(0, 0, px * 28, px * 31);
                Sprite.draw(c, p, x, y + 4 * px, px, scene == 2 ? 9 : 13, 0);
                c.restore();
                p.setColor(0xff3d4a73);
                c.drawRoundRect(px * 6, px * 30, px * 22, px * 34, px * 2, px * 2, p);
                if (scene == 3) {
                    p.setColor(0xffffffff);
                    c.drawRect(px * 9, px * 26, px * 19, px * 31, p);
                    p.setColor(0xffa23b12);
                    c.drawRect(px * 13.5f, px * 26, px * 14.5f, px * 31, p);
                } else {
                    p.setColor(0xffff3b6b);
                    c.drawCircle(px * (23 + (t / 4 % 3)), px * 32, px * 1.5f, p);
                }
                return;
            }
            Sprite.draw(c, p, x, y, px, 2, 0);
            if (scene == 0) {
                float k = (t % 10) / 10f;
                p.setColor(0xffffffff);
                c.drawCircle(px * (3 + (t / 10 % 2 == 0 ? k : 1 - k) * 22), px * (31 - (float) Math.sin(k * Math.PI) * 10), px * 2, p);
            } else {
                p.setColor(0xffa23b12);
                c.drawRect(px * 3, px * 24, px * 7, px * 29, p);
                p.setColor(0xccffffff);
                c.drawCircle(px * (5 + (t / 3 % 2)), px * (22 - t % 3), px * 0.7f, p);
            }
        } else if (style == 3) {
            Sprite.draw(c, p, x, y, px, 5, (t / 2) % 2);
            skirt(c, cx, 11 + (float) Math.sin(t * 0.4) * 2, 30);
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4 + t * 0.2;
                p.setColor(COLORS[i % COLORS.length]);
                c.drawCircle(cx + (float) Math.cos(a) * px * 11, px * 14 + (float) Math.sin(a) * px * 10, px * 0.8f, p);
            }
        } else if (style == 0) {
            float turn = (float) Math.cos(t * 0.6);
            c.save();
            c.scale(turn < 0 ? -1 : 1, 1, cx, 0);
            Sprite.draw(c, p, x, y, px, 1, 0);
            c.restore();
            skirt(c, cx, 13 + Math.abs(turn), 31);
            skirt(c, cx, 8, 27);
        } else if (style == 1) {
            float sway = (float) Math.sin(t * 0.5) * 2 * px;
            Sprite.draw(c, p, x + sway, y, px, 3, (t / 3) % 2);
            c.save();
            c.rotate(t * 25 % 360, cx + sway, px * 9);
            p.setColor(0xffc68642);
            c.drawRect(cx + sway - px * 10, px * 8.5f, cx + sway + px * 10, px * 9.5f, p);
            c.restore();
        } else {
            float jump = (float) Math.abs(Math.sin(t * 0.7)) * 3 * px;
            float hip = (t / 2 % 2 == 0 ? -1 : 1) * px;
            Sprite.draw(c, p, x, y - jump, px, 4, 0);
            skirt(c, cx + hip, 9, 31 - jump / px);
            p.setColor(0xfff3c623);
            for (int i = -4; i <= 4; i++) c.drawCircle(cx + hip + i * 2 * px, px * 31 - jump, px * 0.6f, p);
        }
    }

    /** Striped skirt from the waist (row 24) down to the hem; stripes move to look like spinning. */
    void skirt(Canvas c, float cx, float half, float hem) {
        int n = 8;
        for (int i = 0; i < n; i++) {
            float a = i / (float) n, b = (i + 1) / (float) n;
            Path s = new Path();
            s.moveTo(cx - px * 4 + a * px * 8, px * 24);
            s.lineTo(cx - px * 4 + b * px * 8, px * 24);
            s.lineTo(cx - px * half + b * px * half * 2, px * (hem + (i % 2)));
            s.lineTo(cx - px * half + a * px * half * 2, px * (hem + (i % 2)));
            s.close();
            p.setColor(COLORS[(i + t / 2 + (int) half) % COLORS.length]);
            c.drawPath(s, p);
        }
    }
}
