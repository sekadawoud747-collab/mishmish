package com.beit.roommate;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

/** What the character holds or wears while dancing; it changes every six seconds. */
final class Dance {
    static final int[] C = {0xffe4572e, 0xfff3c623, 0xff2e8b57, 0xff2f6fed, 0xffc0399f, 0xffffffff};

    static void box(Canvas c, Paint p, int color, float u, float x, float y, float w, float h) {
        p.setColor(color);
        c.drawRect(x * u, y * u, (x + w) * u, (y + h) * u, p);
    }

    /** x, y: the character's top left corner, in cells of size u. */
    static void draw(Canvas c, Paint p, float u, int x, int y, int t) {
        int mode = (t / 60) % 4;
        if (mode == 0) {
            // tanoura: striped spinning skirt in two layers
            for (int layer = 0; layer < 2; layer++) {
                float half = layer == 0 ? 11 + (float) Math.abs(Math.sin(t * 0.5)) * 2 : 8;
                float hem = y + (layer == 0 ? 22 : 19);
                for (int i = 0; i < 8; i++) {
                    Path s = new Path();
                    s.moveTo((x + 4 + i) * u, (y + 14) * u);
                    s.lineTo((x + 5 + i) * u, (y + 14) * u);
                    s.lineTo((x + 8 - half + (i + 1) * half / 4) * u, (hem + i % 2) * u);
                    s.lineTo((x + 8 - half + i * half / 4) * u, (hem + i % 2) * u);
                    s.close();
                    p.setColor(C[(i + t / 2 + layer * 3) % C.length]);
                    c.drawPath(s, p);
                }
            }
        } else if (mode == 1) {
            // cartoon celebration pistol fired at the sky
            box(c, p, 0xffffd0a6, u, x + 14, y + 8, 2, 4);
            box(c, p, 0xff374151, u, x + 14, y + 3, 2, 6);
            box(c, p, 0xff374151, u, x + 13, y + 7, 2, 2);
            if (t % 8 < 4) {
                box(c, p, 0xffffd23f, u, x + 13, y, 4, 2);
                box(c, p, 0xffff7a00, u, x + 14, y - 2, 2, 2);
                p.setColor(0xffe4572e);
                p.setTextSize(u * 4);
                p.setTextAlign(Paint.Align.CENTER);
                c.drawText("طاخ!", (x + 3) * u, (y + 1) * u, p);
            }
        } else if (mode == 2) {
            // a flare in the raised hand, with sparks and smoke
            box(c, p, 0xffb91c1c, u, x + 14, y + 4, 2, 8);
            for (int i = 0; i < 14; i++) {
                double a = i * 1.7 + t * 0.9;
                float far = 1 + (t * 2 + i * 3) % 6;
                box(c, p, i % 2 == 0 ? 0xffff3b30 : 0xffffd23f, u, x + 15 + (float) Math.cos(a) * far, y + 3 + (float) Math.sin(a) * far * 0.8f, 1, 1);
            }
            for (int i = 0; i < 3; i++) box(c, p, 0x55ff8a80, u, x + 16 + i * 2, y - (t + i * 4) % 10, 3, 3);
        } else {
            // stick dance
            c.save();
            c.rotate(t * 28 % 360, (x + 8) * u, (y + 1) * u);
            box(c, p, 0xffc68642, u, x - 3, y, 22, 1.4f);
            c.restore();
        }
    }
}
