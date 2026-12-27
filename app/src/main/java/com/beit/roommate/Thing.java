package com.beit.roommate;
import android.content.*;
import android.graphics.*;
import android.view.*;

// المكتب والدولاب: تسحبهم لأي مكان
final class Thing {
  final WindowManager wm; final WindowManager.LayoutParams lp; final View view;

  Thing(Context c, WindowManager manager, String key, int px, int w, int h, int defX, int defY) {
    wm = manager;
    SharedPreferences prefs = c.getSharedPreferences("pet", Context.MODE_PRIVATE);
    view = new View(c) {
      final Paint p = new Paint();
      void r(Canvas k, int color, int x, int y, int rw, int rh) { p.setColor(color); k.drawRect(x * px, y * px, (x + rw) * px, (y + rh) * px, p); }
      @Override protected void onDraw(Canvas k) {
        if (key.equals("desk")) {
          r(k, 0xff333333, 8, 0, 12, 8); r(k, 0xff9fe8ff, 9, 1, 10, 6);
          r(k, 0xff8a5a36, 0, 8, 28, 3); r(k, 0xff6b4226, 2, 11, 2, 7); r(k, 0xff6b4226, 24, 11, 2, 7);
        } else {
          r(k, 0xff8a5a36, 0, 0, 18, 26); r(k, 0xff6b4226, 8, 1, 2, 24);
          r(k, 0xfff3d27a, 6, 12, 1, 3); r(k, 0xfff3d27a, 11, 12, 1, 3);
        }
      }
    };
    lp = new WindowManager.LayoutParams(w * px, h * px, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
    lp.gravity = Gravity.TOP | Gravity.LEFT;
    lp.x = prefs.getInt(key + "X", defX); lp.y = prefs.getInt(key + "Y", defY);
    view.setOnTouchListener(new View.OnTouchListener() {
      float sx, sy; int ox, oy;
      public boolean onTouch(View v, MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) { sx = e.getRawX(); sy = e.getRawY(); ox = lp.x; oy = lp.y; }
        else if (e.getAction() == MotionEvent.ACTION_MOVE) { lp.x = ox + (int) (e.getRawX() - sx); lp.y = oy + (int) (e.getRawY() - sy); wm.updateViewLayout(view, lp); }
        else prefs.edit().putInt(key + "X", lp.x).putInt(key + "Y", lp.y).apply();
        return true;
      }
    });
    wm.addView(view, lp);
  }
  void remove() { wm.removeView(view); }
}
