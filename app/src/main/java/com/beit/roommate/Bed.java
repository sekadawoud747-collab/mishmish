package com.beit.roommate;
import android.content.*;
import android.graphics.*;
import android.view.*;

final class Bed {
  final WindowManager wm; final WindowManager.LayoutParams lp; final View view; final int px;

  Bed(Context c, WindowManager manager, int size, Runnable onTap) {
    wm = manager; px = size;
    SharedPreferences prefs = c.getSharedPreferences("pet", Context.MODE_PRIVATE);
    view = new View(c) {
      final Paint p = new Paint();
      void r(Canvas k, int color, int x, int y, int w, int h) { p.setColor(color); k.drawRect(x * px, y * px, (x + w) * px, (y + h) * px, p); }
      @Override protected void onDraw(Canvas k) {
        r(k, 0xff6b4226, 0, 0, 3, 16); r(k, 0xff6b4226, 26, 6, 2, 10);
        r(k, 0xff8a5a36, 3, 11, 23, 3); r(k, 0xff2e86ab, 3, 7, 23, 4); r(k, 0xfff4f4f4, 3, 4, 8, 4);
      }
    };
    lp = new WindowManager.LayoutParams(28 * px, 16 * px, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
    lp.gravity = Gravity.TOP | Gravity.LEFT;
    lp.x = prefs.getInt("bedX", c.getResources().getDisplayMetrics().widthPixels - 28 * px);
    lp.y = prefs.getInt("bedY", 30 * px);
    view.setOnTouchListener(new View.OnTouchListener() {
      float sx, sy; int ox, oy;
      public boolean onTouch(View v, MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) { sx = e.getRawX(); sy = e.getRawY(); ox = lp.x; oy = lp.y; }
        else if (e.getAction() == MotionEvent.ACTION_MOVE) { lp.x = ox + (int) (e.getRawX() - sx); lp.y = oy + (int) (e.getRawY() - sy); wm.updateViewLayout(view, lp); }
        else if (e.getAction() == MotionEvent.ACTION_UP) {
          prefs.edit().putInt("bedX", lp.x).putInt("bedY", lp.y).apply();
          if (Math.hypot(e.getRawX() - sx, e.getRawY() - sy) < 4 * px) onTap.run();
        }
        return true;
      }
    });
    wm.addView(view, lp);
  }

  void bring(WindowManager.LayoutParams pet, View v) { pet.x = lp.x; pet.y = lp.y - 18 * px; wm.updateViewLayout(v, pet); }
  void remove() { wm.removeView(view); }
}
