package com.beit.roommate;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** A glossy gradient tile with a white line icon and a light sweep across it. */
final class Icon extends View {
    // On a 24x24 grid: p = line through points, c = circle (x y r), separated by ';'
    static final String[] ART = {
        "p 8 5 19 12 8 19 8 5",
        "p 8 4 3 8 6 11 7 10 7 20 17 20 17 10 18 11 21 8 16 4 14 6 10 6 8 4",
        "c 10 10 6;p 15 15 20 20;p 7 10 13 10;p 10 7 10 13",
        "p 12 6 8 4 3 5 3 18 8 17 12 19 16 17 21 18 21 5 16 4 12 6 12 19",
        "p 15 3 10 5 7 9 7 15 11 20 16 20 20 17 15 16 12 13 12 8 15 3",
        "p 12 3 6 12 6 16 9 20 15 20 18 16 18 12 12 3",
        "c 9 8 3;c 17 9 2.5;p 3 20 4 15 9 13 14 15 15 20;p 16 14 20 15 21 19",
        "p 5 4 16 4 20 8 20 20 4 20 4 4 5 4;p 8 4 8 9 15 9 15 4;p 8 20 8 14 16 14 16 20",
        "c 6 6 3;c 6 18 3;p 8 8 20 18;p 8 16 20 6",
        "c 7 13 4;c 17 13 4;p 11 12 13 12;p 3 12 4 7;p 21 12 20 7",
        "p 4 9 8 9 13 5 13 19 8 15 4 15 4 9;p 16 9 18 12 16 15;p 19 6 22 12 19 18",
        "p 4 21 4 11 7 11 8 7 12 3 16 7 17 11 20 11 20 21 4 21;p 10 21 10 16 12 14 14 16 14 21",
        "c 12 12 9;p 12 8 16 11 14 15 10 15 8 11 12 8;p 12 3 12 8;p 16 11 21 9;p 14 15 17 20;p 10 15 7 20;p 8 11 3 9",
        "p 4 20 20 20;p 6 20 6 13;p 12 20 12 5;p 18 20 18 10",
        "p 5 17 7 14 7 9 9 5 12 4 15 5 17 9 17 14 19 17 5 17;p 10 20 14 20",
        "p 5 14 5 10 7 6 12 4 17 6 19 10 19 14;c 5 16 2.5;c 19 16 2.5",
        "p 4 20 5 15 16 4 20 8 9 19 4 20;p 14 6 18 10",
        "p 7 4 17 4 15 21 9 21 7 4;p 8 11 16 11",
        "p 3 12 8 7 14 7 17 12 14 17 8 17 3 12;p 17 12 21 8 21 16 17 12;c 8 11 0.8",
        "c 12 9 6;p 9 14 7 21 12 18 17 21 15 14",
        "p 4 11 20 11 20 20 4 20 4 11;p 12 11 12 7;c 12 5 1.5;p 4 15 8 17 12 15 16 17 20 15",
        "c 12 15 4;c 6 10 2;c 10 6 2;c 14 6 2;c 18 10 2",
        "c 12 8 5;p 4 21 6 16 12 14 18 16 20 21;p 8 7 16 7",
        "c 12 5 3;p 12 8 12 16;p 6 11 18 11;p 12 16 8 22;p 12 16 16 22",
        "p 3 12 12 3 21 3 21 12 12 21 3 12;c 17 7 1.5",
        "p 4 10 20 10 20 20 4 20 4 10;p 12 7 12 20;p 3 7 21 7;p 12 7 8 3 7 6 12 7 17 6 16 3 12 7",
        "p 7 7 17 7 17 17 7 17 7 7"
    };
    static final int[] COLORS = {0xffa9825a, 0xff8b6240, 0xffb8946a, 0xff6f4a30, 0xff9c7248};
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    final int i;

    Icon(Context c, int index) {
        super(c);
        i = index % ART.length;
    }

    @Override protected void onDraw(Canvas c) {
        float s = getWidth(), r = s * 0.3f;
        int color = COLORS[i % COLORS.length];
        RectF box = new RectF(1, 1, s - 1, s - 1);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xfff6e9d4);
        c.drawRoundRect(box, r, r, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(s * 0.03f);
        p.setColor(color & 0x66ffffff);
        c.drawRoundRect(box, r, r, p);
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.8f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        c.save();
        c.translate(s * 0.2f, s * 0.2f);
        c.scale(s * 0.6f / 24, s * 0.6f / 24);
        for (String part : ART[i].split(";")) {
            String[] a = part.split(" ");
            if (a[0].equals("c")) {
                c.drawCircle(f(a[1]), f(a[2]), f(a[3]), p);
            } else {
                Path path = new Path();
                path.moveTo(f(a[1]), f(a[2]));
                for (int k = 3; k + 1 < a.length; k += 2) path.lineTo(f(a[k]), f(a[k + 1]));
                c.drawPath(path, p);
            }
        }
        c.restore();
        // the shine passes every three seconds
        float t = ((System.currentTimeMillis() + i * 180) % 3000) / 1000f;
        if (t < 1) {
            float x = -s + t * 3 * s;
            p.setStyle(Paint.Style.FILL);
            p.setShader(new LinearGradient(x, 0, x + s * 0.5f, s * 0.25f, new int[]{0, 0x44ffffff, 0}, null, Shader.TileMode.CLAMP));
            c.drawRoundRect(box, r, r, p);
            p.setShader(null);
        }
        postInvalidateDelayed(40);
    }

    static float f(String v) {
        return Float.parseFloat(v);
    }
}
