package com.beit.roommate;

import android.graphics.Canvas;
import android.graphics.Paint;

/* loaded from: classes2.dex */
final class Sprite {
    static final int[] SHIRTS = {-1812690, -13728085, -12864909, -8696157, -809198, -14865564, 0xfff06292, 0xffba68c8, 0xff7e57c2, 0xff29b6f6, 0xff26a69a, 0xff9ccc65, 0xffffee58, 0xffff7043, 0xff8d6e63, 0xffeeeeee, 0xff455a64, 0xffb71c1c};
    static final String[] BODY = {"....KKKKKKKK....", "...KHHHHHHHHK...", "..KHHHHHHHHHHK..", "..KHHHSSSSHHHK..", "..KHSSSSSSSSHK..", "..KSSWESSWESSK..", "..KSSEESSEESSK..", "..KSCSSSSSSCSK..", "...KSSSMMSSSK...", "....KKSSSSKK....", "...KTTTWWTTTK...", "..KTTTTTTTTTTK..", ".KTtTTTTTTTTtTK.", ".KSKtTTTTTTtKSK.", ".KSKtTTTTTTtKSK.", "..K.KttttttK.K.."};
    static final String[][] LEGS = {new String[]{"....KPPPPPPK....", "....KPPKKPPK....", "....KPPKKPPK....", "....KPPK.KPPK...", "...KBBBK.KBBBK..", "...KKKKK.KKKKK.."}, new String[]{"....KPPPPPPK....", "....KPPKKPPK....", "...KBBBKKPPK....", "...KKKKKKPPK....", ".........KBBBK..", ".........KKKKK.."}};

    static boolean girl;
    static boolean glasses;
    static int acc;
    static final int[] HAIRS = {0xff4a2b1d, 0xff1b1b1b, 0xffd9a441, 0xffa23b12, 0xff6a3fb5};
    static int hair = HAIRS[0];

    static void load(android.content.SharedPreferences s) {
        girl = s.getBoolean("girl", false);
        glasses = s.getBoolean("glasses", false);
        acc = s.getInt("acc", 0);
        hair = HAIRS[s.getInt("hair", 0) % HAIRS.length];
    }

    static void box(Canvas c, Paint p, int color, float left, float top, float cell, int x, int y, int w, int h) {
        p.setColor(color);
        c.drawRect(left + x * cell, top + y * cell, left + (x + w) * cell, top + (y + h) * cell, p);
    }

    /** Long hair, a bow and a skirt drawn over the base character. */
    static void girlExtras(Canvas c, Paint p, float left, float top, float cell) {
        box(c, p, hair, left, top, cell, 1, 3, 2, 10);
        box(c, p, hair, left, top, cell, 13, 3, 2, 10);
        box(c, p, 0xffff5c8a, left, top, cell, 10, 0, 2, 2);
        box(c, p, 0xffff5c8a, left, top, cell, 13, 0, 2, 2);
        box(c, p, 0xffd63d6b, left, top, cell, 12, 1, 1, 1);
        box(c, p, 0xffc0399f, left, top, cell, 4, 15, 8, 2);
        box(c, p, 0xffc0399f, left, top, cell, 3, 17, 10, 2);
        box(c, p, 0xffc0399f, left, top, cell, 2, 19, 12, 1);
    }

    static void oval(Canvas c, Paint p, int color, float l, float t, float r, float b) {
        p.setColor(color);
        c.drawOval(l, t, r, b, p);
    }

    static void round(Canvas c, Paint p, int color, float l, float t, float r, float b, float radius) {
        p.setColor(color);
        c.drawRoundRect(l, t, r, b, radius, radius, p);
    }

    /** A soft, rounded character on the same 16 x 22 grid as before. */
    static void smooth(Canvas c, Paint p, float left, float top, float cell, int fit, int step) {
        int skin = 0xffffd0a6, shirt = SHIRTS[fit % SHIRTS.length];
        int shade = 0xff000000 | ((shirt >> 1) & 0x7f7f7f);
        c.save();
        c.translate(left, top);
        c.scale(cell, cell);
        p.setAntiAlias(true);
        // legs and shoes
        float lift = step == 1 ? 1 : 0;
        round(c, p, 0xff3d4a73, 4.6f, 15, 7.6f, 21 - lift, 1);
        round(c, p, 0xff4a5890, 8.4f, 15, 11.4f, 20 + lift, 1);
        oval(c, p, 0xff2b1a10, 3.6f, 20 - lift, 7.8f, 22.2f - lift);
        oval(c, p, 0xff2b1a10, 8.2f, 19 + lift, 12.4f, 21.2f + lift);
        // arms, body and collar
        round(c, p, shade, 1.6f, 10.5f, 4.4f, 15.5f, 1.4f);
        round(c, p, shade, 11.6f, 10.5f, 14.4f, 15.5f, 1.4f);
        oval(c, p, skin, 1.8f, 14.4f, 4.2f, 16.8f);
        oval(c, p, skin, 11.8f, 14.4f, 14.2f, 16.8f);
        round(c, p, shirt, 3.6f, 9.6f, 12.4f, 16.6f, 2.4f);
        oval(c, p, 0xffffffff, 6.2f, 9.6f, 9.8f, 11.4f);
        // head, ears, hair
        oval(c, p, hair, 1.8f, -0.4f, 14.2f, 9);
        oval(c, p, skin, 1.7f, 5, 3.7f, 7.6f);
        oval(c, p, skin, 12.3f, 5, 14.3f, 7.6f);
        oval(c, p, skin, 2.7f, 1.6f, 13.3f, 11.2f);
        android.graphics.Path fringe = new android.graphics.Path();
        fringe.moveTo(2.4f, 5.4f);
        fringe.cubicTo(1.6f, -1.6f, 14.4f, -1.6f, 13.6f, 5.4f);
        fringe.cubicTo(11.6f, 4.4f, 10.4f, 3.4f, 9.6f, 2.4f);
        fringe.cubicTo(8, 4, 5.2f, 5, 2.4f, 5.4f);
        p.setColor(hair);
        c.drawPath(fringe, p);
        // eyes that blink, cheeks and smile
        boolean blink = System.currentTimeMillis() % 3200 < 140;
        for (float ex = 6; ex <= 10; ex += 4) {
            oval(c, p, 0xff2b1a10, ex - .85f, blink ? 6 : 5, ex + .85f, blink ? 6.4f : 7.4f);
            if (!blink) oval(c, p, 0xffffffff, ex - .1f, 5.3f, ex + .6f, 6);
        }
        oval(c, p, 0x66ff6b6b, 3.4f, 7.2f, 5.4f, 8.6f);
        oval(c, p, 0x66ff6b6b, 10.6f, 7.2f, 12.6f, 8.6f);
        p.setColor(0xffa83a2a);
        c.drawArc(6.4f, 6.8f, 9.6f, 9.4f, 20, 140, false, p);
        p.setAntiAlias(false);
        c.restore();
    }

    Sprite() {
    }

    static void draw(Canvas c, Paint p, float left, float top, float cell, int fit, int step) {
        smooth(c, p, left, top, cell, fit, step);
        if (girl) girlExtras(c, p, left, top, cell);
        if (acc == 1) {
            box(c, p, 0xff222831, left, top, cell, 3, 0, 10, 1);
            box(c, p, 0xff00adb5, left, top, cell, 1, 4, 2, 5);
            box(c, p, 0xff00adb5, left, top, cell, 13, 4, 2, 5);
        } else if (acc == 2) {
            box(c, p, 0xff2563eb, left, top, cell, 3, 0, 10, 3);
            box(c, p, 0xff1d4ed8, left, top, cell, 9, 2, 7, 1);
        } else if (acc == 3) {
            box(c, p, 0xfffacc15, left, top, cell, 4, 0, 8, 2);
            for (int k = 4; k <= 11; k += 3) box(c, p, 0xfffacc15, left, top, cell, k, -2, 1, 2);
        }
        if (glasses) {
            for (int gx = 4; gx <= 8; gx += 4) {
                box(c, p, 0xff222222, left, top, cell, gx, 4, 4, 1);
                box(c, p, 0xff222222, left, top, cell, gx, 7, 4, 1);
                box(c, p, 0xff222222, left, top, cell, gx, 5, 1, 2);
                box(c, p, 0xff222222, left, top, cell, gx + 3, 5, 1, 2);
            }
        }
    }
}
