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

    Sprite() {
    }

    static void draw(Canvas c, Paint p, float left, float top, float cell, int fit, int step) {
        int color;
        int y = 0;
        while (y < 22) {
            String row = y < 16 ? BODY[y] : LEGS[step][y - 16];
            for (int x = 0; x < 16; x++) {
                switch (row.charAt(x)) {
                    case 'B':
                        color = -723724;
                        p.setColor(color);
                        c.drawRect(left + (x * cell), top + (y * cell), left + ((x + 1) * cell), top + ((y + 1) * cell), p);
                        break;
                    case 'C':
                        color = -25206;
                        p.setColor(color);
                        c.drawRect(left + (x * cell), top + (y * cell), left + ((x + 1) * cell), top + ((y + 1) * cell), p);
                        break;
                    case 'E':
                        color = -15003120;
                        p.setColor(color);
                        c.drawRect(left + (x * cell), top + (y * cell), left + ((x + 1) * cell), top + ((y + 1) * cell), p);
                        break;
                    case 'H':
                        color = hair;
                        p.setColor(color);
                        c.drawRect(left + (x * cell), top + (y * cell), left + ((x + 1) * cell), top + ((y + 1) * cell), p);
                        break;
                    case 'K':
                        color = -15003120;
                        p.setColor(color);
                        c.drawRect(left + (x * cell), top + (y * cell), left + ((x + 1) * cell), top + ((y + 1) * cell), p);
                        break;
                    case 'M':
                        color = -5754294;
                        p.setColor(color);
                        c.drawRect(left + (x * cell), top + (y * cell), left + ((x + 1) * cell), top + ((y + 1) * cell), p);
                        break;
                    case 'P':
                        color = -12760461;
                        p.setColor(color);
                        c.drawRect(left + (x * cell), top + (y * cell), left + ((x + 1) * cell), top + ((y + 1) * cell), p);
                        break;
                    case 'S':
                        color = -12122;
                        p.setColor(color);
                        c.drawRect(left + (x * cell), top + (y * cell), left + ((x + 1) * cell), top + ((y + 1) * cell), p);
                        break;
                    case 'T':
                        color = SHIRTS[fit];
                        p.setColor(color);
                        c.drawRect(left + (x * cell), top + (y * cell), left + ((x + 1) * cell), top + ((y + 1) * cell), p);
                        break;
                    case 'W':
                        color = -1;
                        p.setColor(color);
                        c.drawRect(left + (x * cell), top + (y * cell), left + ((x + 1) * cell), top + ((y + 1) * cell), p);
                        break;
                    case 't':
                        color = ((SHIRTS[fit] >> 1) & 8355711) | (-16777216);
                        p.setColor(color);
                        c.drawRect(left + (x * cell), top + (y * cell), left + ((x + 1) * cell), top + ((y + 1) * cell), p);
                        break;
                }
            }
            y++;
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
    }
}
