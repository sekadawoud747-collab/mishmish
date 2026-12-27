package com.beit.roommate;
import android.graphics.*;

final class Sprite {
  static final int[] SHIRTS = {0xffe4572e, 0xff2e86ab, 0xff3bb273, 0xff7b4ea3, 0xfff3a712, 0xff1d2b64};
  static final String[] BODY = {
    "....KKKKKKKK....", "...KHHHHHHHHK...", "..KHHHHHHHHHHK..", "..KHHHSSSSHHHK..",
    "..KHSSSSSSSSHK..", "..KSSWESSWESSK..", "..KSSEESSEESSK..", "..KSCSSSSSSCSK..",
    "...KSSSMMSSSK...", "....KKSSSSKK....", "...KTTTWWTTTK...", "..KTTTTTTTTTTK..",
    ".KTtTTTTTTTTtTK.", ".KSKtTTTTTTtKSK.", ".KSKtTTTTTTtKSK.", "..K.KttttttK.K.."};
  static final String[][] LEGS = {
    {"....KPPPPPPK....", "....KPPKKPPK....", "....KPPKKPPK....", "....KPPK.KPPK...", "...KBBBK.KBBBK..", "...KKKKK.KKKKK.."},
    {"....KPPPPPPK....", "....KPPKKPPK....", "...KBBBKKPPK....", "...KKKKKKPPK....", ".........KBBBK..", ".........KKKKK.."}};

  static void draw(Canvas c, Paint p, float left, float top, float cell, int fit, int step) {
    for (int y = 0; y < 22; y++) {
      String row = y < 16 ? BODY[y] : LEGS[step][y - 16];
      for (int x = 0; x < 16; x++) {
        int color;
        switch (row.charAt(x)) {
          case 'K': color = 0xff1b1210; break;
          case 'H': color = 0xff4a2c1d; break;
          case 'S': color = 0xffffd0a6; break;
          case 'C': color = 0xffff9d8a; break;
          case 'E': color = 0xff1b1210; break;
          case 'W': color = 0xffffffff; break;
          case 'M': color = 0xffa8324a; break;
          case 'T': color = SHIRTS[fit]; break;
          case 't': color = 0xff000000 | ((SHIRTS[fit] >> 1) & 0x7f7f7f); break;
          case 'P': color = 0xff3d4a73; break;
          case 'B': color = 0xfff4f4f4; break;
          default: continue;
        }
        p.setColor(color);
        c.drawRect(left + x * cell, top + y * cell, left + (x + 1) * cell, top + (y + 1) * cell, p);
      }
    }
  }
}
