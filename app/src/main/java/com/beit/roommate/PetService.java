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
  String say = ""; Bed bed; Thing desk, closet; View partner; WindowManager.LayoutParams plp;
  boolean quiet, studying, tired; long fed; int period = -1;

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
          } else if (a == MotionEvent.ACTION_UP && Math.abs(lp.x + 14 * px - closet.lp.x - 9 * px) < 14 * px
              && Math.abs(lp.y + 22 * px - closet.lp.y - 13 * px) < 18 * px) changeFit();
        }
        return true;
      }
    });
    bed = new Bed(this, wm, px, () -> sleep = !sleep);
    desk = new Thing(this, wm, "desk", px, 28, 18, 0, sh - 40 * px);
    closet = new Thing(this, wm, "closet", px, 18, 26, 0, 30 * px);
    wm.addView(pet, lp);
    fed = prefs().getLong("fed", 0);
    h.post(loop);
  }

  SharedPreferences prefs() { return getSharedPreferences("pet", MODE_PRIVATE); }
  void talk(String s) { say = s; sayUntil = t + 20; }
  void measure() { sw = getResources().getDisplayMetrics().widthPixels; sh = getResources().getDisplayMetrics().heightPixels; }

  int unlocked() { return Math.min(6, 3 + prefs().getInt("points", 0) / 2); }
  void changeFit() { prefs().edit().putInt("fit", (prefs().getInt("fit", 0) + 1) % unlocked()).apply(); talk("إيه رأيك في اللبس ده؟"); }

  // المذاكرة والتذكيرات والمزاج
  void life() {
    SharedPreferences q = prefs();
    long now = System.currentTimeMillis(), end = q.getLong("studyEnd", 0);
    boolean was = quiet; quiet = q.getBoolean("quiet", false);
    if (quiet && !was) { danceUntil = 0; shootAt = 0; shootUntil = 0; gx = sw - 20 * px; gy = sh / 3; }
    studying = end > now;
    if (studying) sleep = false;
    if (end > 0 && !studying) {
      q.edit().putLong("studyEnd", 0).putInt("points", q.getInt("points", 0) + 1).apply();
      talk("برافو! خد بريك 5 دقايق");
    }
    if (q.getLong("fed", 0) != fed) { fed = q.getLong("fed", 0); talk("الله! ميرسي على الأكل"); }
    if (q.getBoolean("water", true) && t % 27000 == 26999) talk("اشرب مية بقى");
    long at = q.getLong("remindAt", 0);
    if (at > 0 && now >= at) { q.edit().putLong("remindAt", 0).apply(); talk(q.getString("remind", "فاكر المهمة؟")); sayUntil = t + 100; }
    int hr = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
    int part = hr >= 23 || hr < 5 ? 0 : hr < 12 ? 1 : hr < 18 ? 2 : 3;
    if (part != period) { period = part; if (!quiet) talk(new String[]{"الوقت اتأخر، نام بقى", "صباح الخير!", "مساء النور", "مساء الفل"}[part]); }
    if (t % 600 == 300 && !quiet && !studying && !sleep) {
      if (tired) talk("البطارية خلصانة، هات الشاحن"); else if (now - fed > 4 * 3600000L) talk("أنا جعان…");
    }
  }

  void partnerStep() {
    boolean want = !quiet && !sleep && !studying && !drag && (music || t < danceUntil);
    if (want && partner == null) {
      partner = new View(this) { @Override protected void onDraw(Canvas c) {
        int f = (t / 3) % 2;
        Sprite.draw(c, paint, (2 + f * 2) * px, 2 * px, px, 3, 1 - f);
        r(c, 0xffb0306a, 4 + f * 2, 16, 12, 2); r(c, 0xffffc933, 3 + f * 2, 18, 14, 2); r(c, 0xffb0306a, 2 + f * 2, 20, 16, 2);
      }};
      plp = new WindowManager.LayoutParams(20 * px, 26 * px, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
          WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, PixelFormat.TRANSLUCENT);
      plp.gravity = Gravity.TOP | Gravity.LEFT; plp.alpha = 0.8f;
      wm.addView(partner, plp);
    }
    if (!want && partner != null) { wm.removeView(partner); partner = null; }
    if (partner != null) {
      plp.x = lp.x > sw / 2 ? lp.x - 18 * px : lp.x + 26 * px; plp.y = lp.y + 9 * px;
      wm.updateViewLayout(partner, plp); partner.invalidate();
    }
  }

  void punch() {
    sleep = false;
    if (quiet) return;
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
        tired = b != null && b.getIntExtra("level", 100) <= 20 && b.getIntExtra("plugged", 0) == 0;
      }
      if (shootAt > 0 && t >= shootAt) { shootAt = 0; startShooting(); }
      life();
      if (studying && !drag) { lp.x = desk.lp.x; lp.y = desk.lp.y - 24 * px; gx = lp.x; gy = lp.y; wm.updateViewLayout(pet, lp); }
      boolean busy = sleep || drag || studying || t < koUntil || t < shootUntil || shootAt > 0;
      if (!busy && (quiet || !music && t > danceUntil)) {
        if (!quiet && Math.random() < .002) { danceUntil = t + 50; talk("يلا نرقص"); }
        if (!quiet && Math.random() < .0008) changeFit();
        int dx = gx - lp.x, dy = gy - lp.y, step = tired || quiet ? px : Math.abs(dx) > sw / 2 ? 5 * px : 2 * px; // يتزحلق في المشاوير البعيدة
        if (Math.abs(dx) <= step && Math.abs(dy) <= step) {
          if (!quiet && Math.random() < .03) {
            gx = (int) (Math.random() * Math.max(1, sw - 28 * px));
            gy = (int) (Math.random() * Math.max(1, sh - 50 * px));
            if (Math.random() < .15) gx = Math.random() < .5 ? 0 : sw - 28 * px; // يتشعلق على الحرف
          }
        } else {
          lp.x += Math.max(-step, Math.min(step, dx));
          lp.y += Math.max(-step, Math.min(step, dy));
          wm.updateViewLayout(pet, lp);
        }
      }
      if (sleep && !drag) bed.bring(lp, pet);
      partnerStep();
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
    boolean dance = !sleep && !quiet && !studying && (music || t < danceUntil), shoot = t < shootUntil;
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
    if (prefs().getInt("points", 0) >= 5) { r(c, 0xffffc933, x + 4, y - 2, 8, 2); r(c, 0xffffc933, x + 4, y - 4, 2, 2); r(c, 0xffffc933, x + 7, y - 4, 2, 2); r(c, 0xffffc933, x + 10, y - 4, 2, 2); }
    if (studying && f == 0) { r(c, 0xff7cfc9a, x + 3, y - 3, 1, 2); r(c, 0xff7cfc9a, x + 11, y - 4, 1, 2); }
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
    if (desk != null) desk.remove();
    if (closet != null) closet.remove();
    if (partner != null) wm.removeView(partner);
    if (fx != null) wm.removeView(fx);
    if (pet != null) wm.removeView(pet);
    super.onDestroy();
  }
}
