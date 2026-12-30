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
    static int style = 2;
    static int body = 1;
    static boolean noArms;
    static final float[] WIDTHS = {0.78f, 1f, 1.3f};
    static final String[] BODIES = {"رفيع", "وسط", "تخين"};
    static final String[] STYLES = {"ناعم", "بكسل", "روش"};
    static final int[] HAIRS = {0xff4a2b1d, 0xff1b1b1b, 0xffd9a441, 0xffa23b12, 0xff6a3fb5};
    static int hair = HAIRS[0];

    static void load(android.content.SharedPreferences s) {
        girl = s.getBoolean("girl", false);
        glasses = s.getBoolean("glasses", false);
        acc = s.getInt("acc", 0);
        style = s.getInt("style", 2);
        body = s.getInt("body", 1);
        Fem.dog = s.getBoolean("dog", false);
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

    static final int[] PANTS = {0xfff1ebdd, 0xff23262f, 0xff5b7fb5, 0xffc8ab82, 0xff6b7a4f};

    static void leg(Canvas c, Paint p, int color, float topL, float topR, float botL, float botR, float bottom) {
        android.graphics.Path path = new android.graphics.Path();
        path.moveTo(topL, 15.6f);
        path.lineTo(topR, 15.6f);
        path.lineTo(botR, bottom);
        path.lineTo(botL, bottom);
        path.close();
        p.setColor(color);
        c.drawPath(path, p);
    }

    /** A soft, rounded character on the same 16 x 22 grid as before. */
    static void smooth(Canvas c, Paint p, float left, float top, float cell, int fit, int step) {
        int skin = 0xffffd0a6, shirt = SHIRTS[fit % SHIRTS.length];
        int shade = 0xff000000 | ((shirt >> 1) & 0x7f7f7f);
        c.save();
        c.translate(left, top);
        c.scale(cell, cell);
        p.setAntiAlias(true);
        // wide-leg trousers and chunky trainers
        float lift = step == 1 ? 1 : 0;
        int pants = PANTS[fit % PANTS.length];
        leg(c, p, pants, 5, 8.1f, 1.9f, 8.1f, 20.8f - lift);
        leg(c, p, pants, 7.9f, 11, 7.9f, 14.1f, 20.8f - (1 - lift) * (step == 0 ? 0 : 1));
        for (int side = 0; side < 2; side++) {
            float x0 = side == 0 ? 1.6f : 8.2f, y0 = 20.2f - (side == 0 ? lift : 0);
            round(c, p, 0xffffffff, x0, y0, x0 + 6.2f, y0 + 2, 1);
            round(c, p, 0xffe4572e, x0, y0 + 1.4f, x0 + 6.2f, y0 + 2, .3f);
        }
        // loose open jacket over a t-shirt
        if (!noArms) {
            round(c, p, shade, .8f, 10.4f, 4.2f, 15.8f, 1.6f);
            round(c, p, shade, 11.8f, 10.4f, 15.2f, 15.8f, 1.6f);
            oval(c, p, skin, 1.2f, 15, 3.6f, 17.2f);
            oval(c, p, skin, 12.4f, 15, 14.8f, 17.2f);
        }
        round(c, p, 0xff222831, 4.4f, 9.8f, 11.6f, 16, 1);
        round(c, p, shirt, 2.8f, 9.6f, 6.6f, 16.8f, 1.6f);
        round(c, p, shirt, 9.4f, 9.6f, 13.2f, 16.8f, 1.6f);
        round(c, p, 0xfffbf3e6, 5.4f, 9.4f, 6.9f, 12, .7f);
        round(c, p, 0xfffbf3e6, 9.1f, 9.4f, 10.6f, 12, .7f);
        oval(c, p, 0xfffacc15, 7.4f, 11.8f, 8.6f, 13);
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

    /** The original square-by-square look. */
    static void pixel(Canvas c, Paint p, float left, float top, float cell, int fit, int step) {
        int shirt = SHIRTS[fit % SHIRTS.length];
        for (int y = 0; y < 22; y++) {
            String line = y < 16 ? BODY[y] : LEGS[step][y - 16];
            for (int x = 0; x < 16; x++) {
                if (noArms && y >= 10 && y < 18 && (x < 4 || x > 11)) continue;
                int color;
                switch (line.charAt(x)) {
                    case 'B': color = -723724; break;
                    case 'C': color = -25206; break;
                    case 'E': case 'K': color = -15003120; break;
                    case 'H': color = hair; break;
                    case 'M': color = -5754294; break;
                    case 'P': color = PANTS[fit % PANTS.length]; break;
                    case 'S': color = -12122; break;
                    case 'T': color = shirt; break;
                    case 'W': color = -1; break;
                    case 't': color = 0xff000000 | ((shirt >> 1) & 0x7f7f7f); break;
                    default: continue;
                }
                box(c, p, color, left, top, cell, x, y, 1, 1);
            }
        }
    }

    /** Spiky quiff, dark shades, a hood and headphones round the neck. */
    static void cool(Canvas c, Paint p, float left, float top, float cell, int fit) {
        int shirt = SHIRTS[fit % SHIRTS.length];
        c.save();
        c.translate(left, top);
        c.scale(cell, cell);
        p.setAntiAlias(true);
        android.graphics.Path quiff = new android.graphics.Path();
        quiff.moveTo(2.4f, 4.6f);
        float[] tips = {1.6f, 1, 4.4f, 1.4f, 5, -2.4f, 7.6f, 0, 10, -3.4f, 11, -.4f, 14.4f, -1.4f, 13.4f, 2, 13.8f, 4.6f, 10, 2.6f};
        for (int i = 0; i < tips.length; i += 2) quiff.lineTo(tips[i], tips[i + 1]);
        quiff.close();
        p.setColor(hair);
        c.drawPath(quiff, p);
        round(c, p, 0xff111111, 3.6f, 4.8f, 7.6f, 7.6f, 1.2f);
        round(c, p, 0xff111111, 8.4f, 4.8f, 12.4f, 7.6f, 1.2f);
        round(c, p, 0xff111111, 2.6f, 5, 13.4f, 5.6f, .3f);
        round(c, p, 0x88ffffff, 4.2f, 5.3f, 5.4f, 5.9f, .3f);
        round(c, p, 0x88ffffff, 9, 5.3f, 10.2f, 5.9f, .3f);
        oval(c, p, shirt, 2.2f, 9.4f, 5.4f, 12);
        oval(c, p, shirt, 10.6f, 9.4f, 13.8f, 12);
        oval(c, p, 0xff00d1d1, 3.8f, 10, 6.2f, 13);
        oval(c, p, 0xff00d1d1, 9.8f, 10, 12.2f, 13);
        for (int i = 0; i < 7; i++) oval(c, p, 0xfffacc15, 5.6f + i * .7f, 11.6f + (3 - Math.abs(i - 3)) * .7f, 6.5f + i * .7f, 12.5f + (3 - Math.abs(i - 3)) * .7f);
        p.setAntiAlias(false);
        c.restore();
    }

    Sprite() {
    }

    static void draw(Canvas c, Paint p, float left, float top, float cell, int fit, int step) {
        c.save();
        c.scale(WIDTHS[body], 1, left + 8 * cell, top);
        if (style == 1) {
            pixel(c, p, left, top, cell, fit, step);
        } else {
            smooth(c, p, left, top, cell, fit, step);
            if (style == 2) cool(c, p, left, top, cell, fit);
        }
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
        c.restore();
    }
}
