package com.beit.roommate;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.media.AudioManager;
import android.os.*;
import android.view.*;

public class PetService extends Service {
  final Handler h = new Handler(Looper.getMainLooper());
  WindowManager wm; WindowManager.LayoutParams lp; View pet;
  int px, screenW, floor, goal, t, hits, koUntil, sayUntil, lastHit;
  boolean drag, sleep, music, hot;
  String say = "";
  final Paint paint = new Paint();

  @Override public IBinder onBind(Intent i) { return null; }
  @Override public int onStartCommand(Intent i, int f, int id) { return START_STICKY; }

  @Override public void onCreate() {
    super.onCreate();
    NotificationManager nm = getSystemService(NotificationManager.class);
    nm.createNotificationChannel(new NotificationChannel("pet", "صاحبي", NotificationManager.IMPORTANCE_LOW));
    startForeground(1, new Notification.Builder(this, "pet").setSmallIcon(android.R.drawable.star_on).setContentTitle("صاحبك صاحي")
        .setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE)).build());
    wm = getSystemService(WindowManager.class);
    px = Math.max(3, Math.round(getResources().getDisplayMetrics().density * new float[]{1.7f, 2.3f, 3f}[getSharedPreferences("pet", MODE_PRIVATE).getInt("size", 1)]));
    pet = new View(this) {
      @Override protected void onDraw(Canvas c) { draw_(c); }
    };
    lp = new WindowManager.LayoutParams(28 * px, 34 * px, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
    lp.gravity = Gravity.TOP | Gravity.LEFT;
    measure(); lp.y = floor; goal = 0;
    pet.setOnTouchListener(new View.OnTouchListener() {
      float sx, sy; int ox, oy; long down;
      public boolean onTouch(View v, MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) { sx = e.getRawX(); sy = e.getRawY(); ox = lp.x; oy = lp.y; down = e.getEventTime(); drag = true; }
        else if (e.getAction() == MotionEvent.ACTION_MOVE) { lp.x = ox + (int) (e.getRawX() - sx); lp.y = oy + (int) (e.getRawY() - sy); wm.updateViewLayout(pet, lp); }
        else if (e.getAction() == MotionEvent.ACTION_UP) {
          drag = false; goal = lp.x;
          if (Math.hypot(e.getRawX() - sx, e.getRawY() - sy) < 4 * px) {
            if (e.getEventTime() - down > 600) { sleep = !sleep; talk(sleep ? "تصبح على خير" : "صباح الفل"); }
            else {
              hits = t - lastHit < 20 ? hits + 1 : 1; lastHit = t;
              if (hits > 2) { koUntil = t + 30; talk("آه يا دماغي"); } else talk("آي! بتضربني ليه؟");
            }
          }
        } else drag = false;
        return true;
      }
    });
    wm.addView(pet, lp);
    h.post(loop);
  }

  void measure() { screenW = getResources().getDisplayMetrics().widthPixels; floor = getResources().getDisplayMetrics().heightPixels - 50 * px; }
  void talk(String s) { say = s; sayUntil = t + 20; }

  final Runnable loop = new Runnable() {
    public void run() {
      t++;
      if (t % 20 == 1) {
        measure();
        music = getSystemService(AudioManager.class).isMusicActive();
        Intent b = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        hot = b != null && b.getIntExtra("temperature", 0) > 390;
      }
      if (!drag) {
        lp.y = Math.min(floor, lp.y + 12 * px);
        if (!sleep && !music && t > koUntil) {
          if (Math.abs(lp.x - goal) <= px) { if (Math.random() < .02) goal = (int) (Math.random() * (screenW - 28 * px)); }
          else lp.x += Integer.signum(goal - lp.x) * px;
        }
        wm.updateViewLayout(pet, lp);
      }
      pet.invalidate();
      h.postDelayed(this, 100);
    }
  };

  void r(Canvas c, int color, int x, int y, int w, int hh) { paint.setColor(color); c.drawRect(x * px, y * px, (x + w) * px, (y + hh) * px, paint); }

  void draw_(Canvas c) {
    int fit = getSharedPreferences("pet", MODE_PRIVATE).getInt("fit", 0), f = (t / 3) % 2;
    if (t < sayUntil) {
      paint.setTextSize(3.5f * px); paint.setTextAlign(Paint.Align.CENTER);
      paint.setTextSize(3.5f * px * Math.min(1f, 26 * px / paint.measureText(say)));
      paint.setColor(Color.WHITE); c.drawRoundRect(0, 0, 28 * px, 8 * px, 3 * px, 3 * px, paint);
      paint.setColor(0xff1b1210); c.drawText(say, 14 * px, 5.5f * px, paint);
    }
    if (sleep || t < koUntil) {
      c.save(); c.rotate(-90, 14 * px, 24 * px);
      Sprite.draw(c, paint, 6 * px, 13 * px, px, fit, 0);
      c.restore();
      if (sleep) { paint.setColor(Color.GRAY); paint.setTextSize(6 * px); c.drawText(f == 0 ? "z" : "Z", 6 * px, 16 * px, paint); }
      return;
    }
    boolean walk = !drag && Math.abs(lp.x - goal) > px;
    int x = 6 + (music ? f * 4 - 2 : 0);
    Sprite.draw(c, paint, x * px, (11 - (music ? f : 0)) * px, px, fit, walk || drag || music ? f : 0);
    if (hot) { r(c, 0xff5ec8ff, x - 2, 13 + t % 5, 1, 2); r(c, 0xff5ec8ff, x + 17, 15 + t % 5, 1, 2); }
  }

  @Override public void onDestroy() { h.removeCallbacks(loop); if (pet != null) wm.removeView(pet); super.onDestroy(); }
}
