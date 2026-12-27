package com.beit.roommate;

import android.graphics.Canvas;
import android.graphics.Paint;

/* loaded from: classes2.dex */
final class Sprite {
    static final int[] SHIRTS = {-1812690, -13728085, -12864909, -8696157, -809198, -14865564};
    static final String[] BODY = {"....KKKKKKKK....", "...KHHHHHHHHK...", "..KHHHHHHHHHHK..", "..KHHHSSSSHHHK..", "..KHSSSSSSSSHK..", "..KSSWESSWESSK..", "..KSSEESSEESSK..", "..KSCSSSSSSCSK..", "...KSSSMMSSSK...", "....KKSSSSKK....", "...KTTTWWTTTK...", "..KTTTTTTTTTTK..", ".KTtTTTTTTTTtTK.", ".KSKtTTTTTTtKSK.", ".KSKtTTTTTTtKSK.", "..K.KttttttK.K.."};
    static final String[][] LEGS = {new String[]{"....KPPPPPPK....", "....KPPKKPPK....", "....KPPKKPPK....", "....KPPK.KPPK...", "...KBBBK.KBBBK..", "...KKKKK.KKKKK.."}, new String[]{"....KPPPPPPK....", "....KPPKKPPK....", "...KBBBKKPPK....", "...KKKKKKPPK....", ".........KBBBK..", ".........KKKKK.."}};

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
                        color = -11916259;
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
    }
}
