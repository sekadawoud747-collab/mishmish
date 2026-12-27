package com.beit.roommate;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.media.AudioManager;
import android.os.*;
import android.view.*;
import java.util.ArrayList;

public class PetService extends Service {
  final Handler h = new Handler(Looper.getMainLooper());
  final Paint paint = new Paint();
  final ArrayList<float[]> bullets = new ArrayList<>(), holes = new ArrayList<>();
  WindowManager wm; WindowManager.LayoutParams lp; View pet, fx;
  int px, sw, sh, gx, gy, t, hits, lastHit, koUntil, sayUntil, shootAt, shootUntil, cool, danceUntil;
  boolean drag, sleep, music, hot;
  String say = ""; Bed bed;

  @Override public IBinder onBind(Intent i) { return null; }
  @Override public int onStartCommand(Intent i, int f, int id) { return START_STICKY; }

  @Override public void onCreate() {
    super.onCreate();
    NotificationManager nm = getSystemService(NotificationManager.class);
    nm.createNotificationChannel(new NotificationChannel("pet", "صاحبي", NotificationManager.IMPORTANCE_LOW));
    startForeground(1, new Notification.Builder(this, "pet").setSmallIcon(android.R.drawable.star_on).setContentTitle("صاحبك صاحي")
        .setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE)).build());
    wm = getSystemService(WindowManager.class);
    float[] sizes = {1.7f, 2.3f, 3f};
    px = Math.max(3, Math.round(getResources().getDisplayMetrics().density * sizes[prefs().getInt("size", 1)]));
    pet = new View(this) { @Override protected void onDraw(Canvas c) { drawPet(c); } };
    lp = new WindowManager.LayoutParams(28 * px, 34 * px, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
    lp.gravity = Gravity.TOP | Gravity.LEFT;
    measure(); lp.y = gy = sh / 2;
    pet.setOnTouchListener(new View.OnTouchListener() {
      float sx, sy; int ox, oy; long down;
      public boolean onTouch(View v, MotionEvent e) {
        int a = e.getAction();
        if (a == MotionEvent.ACTION_DOWN) { sx = e.getRawX(); sy = e.getRawY(); ox = lp.x; oy = lp.y; down = e.getEventTime(); drag = true; }
        else if (a == MotionEvent.ACTION_MOVE) { lp.x = ox + (int) (e.getRawX() - sx); lp.y = oy + (int) (e.getRawY() - sy); wm.updateViewLayout(pet, lp); }
        else {
          drag = false; gx = lp.x; gy = lp.y;
          if (a == MotionEvent.ACTION_UP && Math.hypot(e.getRawX() - sx, e.getRawY() - sy) < 4 * px) {
            if (e.getEventTime() - down > 600) { sleep = !sleep; talk(sleep ? "تصبح على خير" : "صباح الفل"); }
            else punch();
          }
        }
        return true;
      }
    });
    bed = new Bed(this, wm, px, () -> sleep = !sleep); wm.addView(pet, lp);
    h.post(loop);
  }

  SharedPreferences prefs() { return getSharedPreferences("pet", MODE_PRIVATE); }
  void talk(String s) { say = s; sayUntil = t + 20; }
  void measure() { sw = getResources().getDisplayMetrics().widthPixels; sh = getResources().getDisplayMetrics().heightPixels; }

  void punch() {
    sleep = false;
    hits = t - lastHit < 20 ? hits + 1 : 1; lastHit = t;
    if (hits > 2) { koUntil = t + 30; shootAt = koUntil; talk("آه يا دماغي"); }
    else if (t > cool) { shootAt = t + 8; talk("طب استنى عليا!"); }
  }

  void startShooting() {
    shootUntil = t + 25; cool = shootUntil + 30; talk("خد دي!");
    if (fx != null) return;
    fx = new View(this) { @Override protected void onDraw(Canvas c) { drawShots(c); } };
    WindowManager.LayoutParams p = new WindowManager.LayoutParams(-1, -1, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT);
    p.alpha = 0.8f;
    wm.addView(fx, p);
  }

  final Runnable loop = new Runnable() {
    public void run() {
      t++;
      if (t % 10 == 1) {
        measure();
        music = getSystemService(AudioManager.class).isMusicActive();
        Intent b = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        hot = b != null && b.getIntExtra("temperature", 0) > 390;
      }
      if (shootAt > 0 && t >= shootAt) { shootAt = 0; startShooting(); }
      boolean busy = sleep || drag || t < koUntil || t < shootUntil || shootAt > 0;
      if (!busy && !music && t > danceUntil) {
        if (Math.random() < .002) { danceUntil = t + 50; talk("يلا نرقص"); }
        if (Math.random() < .0008) { prefs().edit().putInt("fit", (prefs().getInt("fit", 0) + 1) % 6).apply(); talk("إيه رأيك في اللبس ده؟"); }
        int dx = gx - lp.x, dy = gy - lp.y, step = 2 * px;
        if (Math.abs(dx) <= step && Math.abs(dy) <= step) {
          if (Math.random() < .03) {
            gx = (int) (Math.random() * Math.max(1, sw - 28 * px));
            gy = (int) (Math.random() * Math.max(1, sh - 50 * px));
          }
        } else {
          lp.x += Math.max(-step, Math.min(step, dx));
          lp.y += Math.max(-step, Math.min(step, dy));
          wm.updateViewLayout(pet, lp);
        }
      }
      if (sleep && !drag) bed.bring(lp, pet);
      if (fx != null) updateShots();
      pet.invalidate();
      h.postDelayed(this, 100);
    }
  };

  void updateShots() {
    if (t < shootUntil && t % 2 == 0) {
      int[] a = new int[2], b = new int[2];
      pet.getLocationOnScreen(a); fx.getLocationOnScreen(b);
      bullets.add(new float[]{a[0] - b[0] + 14 * px, a[1] - b[1] + 23 * px,
          (float) Math.random() * sw, (float) Math.random() * sh, 0});
    }
    for (int i = bullets.size() - 1; i >= 0; i--) {
      float[] s = bullets.get(i); s[4] += .25f;
      if (s[4] >= 1) { holes.add(new float[]{s[2], s[3], t}); bullets.remove(i); }
    }
    for (int i = holes.size() - 1; i >= 0; i--) if (t - holes.get(i)[2] > 30) holes.remove(i);
    fx.invalidate();
    if (t >= shootUntil && bullets.isEmpty() && holes.isEmpty()) { wm.removeView(fx); fx = null; }
  }

  void drawShots(Canvas c) {
    paint.setStrokeWidth(px / 2f);
    for (float[] s : bullets) {
      paint.setColor(0xffffd23f);
      c.drawCircle(s[0] + (s[2] - s[0]) * s[4], s[1] + (s[3] - s[1]) * s[4], px, paint);
    }
    for (float[] o : holes) {
      paint.setColor(0xffdddddd);
      for (int i = 0; i < 8; i++)
        c.drawLine(o[0], o[1], o[0] + (float) Math.cos(i * .8) * 9 * px, o[1] + (float) Math.sin(i * .8) * 9 * px, paint);
      paint.setColor(0xff111111); c.drawCircle(o[0], o[1], 2 * px, paint);
    }
  }

  void r(Canvas c, int color, int x, int y, int w, int hh) { paint.setColor(color); c.drawRect(x * px, y * px, (x + w) * px, (y + hh) * px, paint); }

  void drawPet(Canvas c) {
    int fit = prefs().getInt("fit", 0), f = (t / 3) % 2;
    boolean dance = !sleep && (music || t < danceUntil), shoot = t < shootUntil;
    if (t < sayUntil) {
      paint.setTextAlign(Paint.Align.CENTER); paint.setTextSize(3.5f * px);
      paint.setTextSize(3.5f * px * Math.min(1f, 26 * px / paint.measureText(say)));
      paint.setColor(Color.WHITE); c.drawRoundRect(0, 0, 28 * px, 8 * px, 3 * px, 3 * px, paint);
      paint.setColor(0xff1b1210); c.drawText(say, 14 * px, 5.5f * px, paint);
    }
    if (sleep || t < koUntil) {
      c.save(); c.rotate(-90, 14 * px, 24 * px);
      Sprite.draw(c, paint, 6 * px, 13 * px, px, fit, 0);
      c.restore();
      return;
    }
    if (dance) {
      int[] lights = {0xffff4f86, 0xffffc933, 0xff3bb273, 0xff3a9bff};
      for (int i = 0; i < 4; i++) r(c, lights[(i + t / 3) % 4], 1 + i * 8, 9 + (i + f) % 2 * 2, 2, 2);
    }
    int x = 6 + (dance ? f * 4 - 2 : 0), y = 11 - (dance ? f : 0);
    boolean walk = Math.abs(gx - lp.x) > 2 * px || Math.abs(gy - lp.y) > 2 * px;
    Sprite.draw(c, paint, x * px, y * px, px, fit, walk || drag || dance ? f : 0);
    if (fit == 4) { r(c, 0xff222222, x + 2, y - 1, 12, 1); r(c, 0xffe8344e, x, y + 4, 3, 4); r(c, 0xffe8344e, x + 13, y + 4, 3, 4); }
    if (fit == 5) r(c, 0xff556b2f, x + 2, y - 1, 12, 4);
    if (shoot) {
      int dir = lp.x > sw / 2 ? -1 : 1, start = dir > 0 ? 17 : 1;
      r(c, 0xff222222, start, 24, 10, 2); r(c, 0xff8a5a36, dir > 0 ? 17 : 8, 25, 3, 3); r(c, 0xff222222, start + 4, 26, 2, 4);
      if (t % 2 == 0) r(c, 0xffffd23f, dir > 0 ? 26 : 0, 23, 2, 4);
    }
    if (hot) { r(c, 0xff5ec8ff, x - 2, 13 + t % 5, 1, 2); r(c, 0xff5ec8ff, x + 17, 15 + t % 5, 1, 2); }
  }

  @Override public void onDestroy() {
    h.removeCallbacks(loop);
    if (bed != null) bed.remove();
    if (fx != null) wm.removeView(fx);
    if (pet != null) wm.removeView(pet);
    super.onDestroy();
  }
}
