package com.beit.roommate;
import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {
  LinearLayout box; View preview;
  int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
  SharedPreferences prefs() { return getSharedPreferences("pet", MODE_PRIVATE); }

  LinearLayout row;
  int icons;

  GradientDrawable shape(int color) {
    GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(22)); return g;
  }

  /** A white card, two per row: the emoji on top and the label under it. */
  void button(String text, int color, Runnable r) {
    if (row == null || row.getChildCount() == 2) {
      row = new LinearLayout(this); row.setWeightSum(2);
      box.addView(row, new LinearLayout.LayoutParams(-1, -2));
    }
    int cut = text.indexOf(' ');
    LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
    card.setGravity(Gravity.CENTER_HORIZONTAL); card.setBackground(shape(Color.WHITE));
    card.setElevation(dp(5)); card.setPadding(dp(8), dp(16), dp(8), dp(14)); card.setMinimumHeight(dp(128));
    card.addView(new Icon(this, icons++), new LinearLayout.LayoutParams(dp(58), dp(58)));
    TextView label = new TextView(this); label.setText(text.substring(cut + 1)); label.setTextSize(15); label.setTextColor(0xff3d2415);
    label.setTypeface(Typeface.DEFAULT_BOLD); label.setGravity(Gravity.CENTER); label.setPadding(0, dp(10), 0, 0);
    card.addView(label, new LinearLayout.LayoutParams(-1, -2));
    card.setOnClickListener(v -> r.run());
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1); p.setMargins(dp(8), dp(8), dp(8), dp(8));
    row.addView(card, p);
  }

  void section(String title) {
    TextView t = new TextView(this); t.setText(title); t.setTextSize(20); t.setTextColor(0xff3d2415);
    t.setTypeface(Typeface.DEFAULT_BOLD); t.setPadding(dp(8), dp(18), dp(8), dp(4));
    box.addView(t);
    row = null;
  }

  @Override protected void onCreate(Bundle s) {
    super.onCreate(s);
    box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(12), dp(12), dp(12), dp(32)); box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    ScrollView scroll = new ScrollView(this); scroll.setBackgroundColor(0xfffbf3e6); scroll.setFillViewport(true); scroll.addView(box);
    setContentView(scroll);
    TextView title = new TextView(this); title.setText("صاحبي"); title.setTextSize(32); title.setTextColor(0xfff3e6d3); title.setGravity(Gravity.CENTER);
    LinearLayout header = new LinearLayout(this); header.setOrientation(LinearLayout.VERTICAL);
    header.setBackground(shape(0xff3d2415)); header.setPadding(dp(16), dp(20), dp(16), dp(8));
    box.addView(header);
    header.addView(title);
    preview = new View(this) {
      final Paint p = new Paint();
      @Override protected void onDraw(Canvas c) {
        float cell = getHeight() / 26f;
        Sprite.load(prefs());
        Sprite.draw(c, p, getWidth() / 2f - 8 * cell, 2 * cell, cell, prefs().getInt("fit", 0), 0);
      }
    };
    header.addView(preview, new LinearLayout.LayoutParams(-1, dp(240)));
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
    section("صاحبي");
    button("▶️ شغّل صاحبي", 0xffe4572e, () -> {
      if (!Settings.canDrawOverlays(this)) {
        startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
        Toast.makeText(this, "فعّل الإذن وارجع دوس تاني", Toast.LENGTH_LONG).show();
        return;
      }
      prefs().edit().putBoolean("on", true).apply();
      restart();
    });
    section("الشكل");
    button("👕 غيّر لبسه", 0xff6f4e37, () -> { prefs().edit().putInt("fit", (prefs().getInt("fit", 0) + 1) % Sprite.SHIRTS.length).apply(); preview.invalidate(); });
    button("🔍 غيّر حجمه", 0xff6f4e37, () -> {
      prefs().edit().putInt("size", (prefs().getInt("size", 1) + 1) % 3).apply();
      Toast.makeText(this, new String[]{"صغير", "وسط", "كبير"}[prefs().getInt("size", 1)], Toast.LENGTH_SHORT).show();
      if (prefs().getBoolean("on", false) && Settings.canDrawOverlays(this)) restart();
    });
    section("المذاكرة والعناية");
    button("📚 ذاكر معايا 25 دقيقة", 0xff2e6f57, () -> say("يلا على المكتب", prefs().edit().putLong("studyEnd", System.currentTimeMillis() + 25 * 60000L)));
    button("🤫 وضع هادي (شغّل/اقفل)", 0xff3d4a73, () -> { boolean q = !prefs().getBoolean("quiet", false); say(q ? "الهادي شغال" : "الهادي اتقفل", prefs().edit().putBoolean("quiet", q)); });
    button("🍕 أكّله", 0xff6f4e37, () -> say("بالهنا", prefs().edit().putLong("fed", System.currentTimeMillis())));
    button("💧 تذكير المية (شغّل/اقفل)", 0xff3d4a73, () -> { boolean w = !prefs().getBoolean("water", true); say(w ? "هفكرك تشرب" : "اتقفل", prefs().edit().putBoolean("water", w)); });
    button("👦👧 ولد / بنت", 0xff6f4e37, () -> {
      boolean g = !prefs().getBoolean("girl", false);
      say(g ? "بقت بنت" : "بقى ولد", prefs().edit().putBoolean("girl", g));
      preview.invalidate();
    });
    section("اسمك");
    EditText name = new EditText(this);
    name.setHint("اسمك إيه؟"); name.setText(prefs().getString("name", "")); name.setTextColor(0xff3d2415); name.setHintTextColor(Color.GRAY); box.addView(name);
    row = null;
    button("💾 احفظ اسمي", 0xff2e6f57, () -> say("اتشرفنا", prefs().edit().putString("name", name.getText().toString().trim())));
    button("💇 لون الشعر", 0xff6f4e37, () -> { prefs().edit().putInt("hair", (prefs().getInt("hair", 0) + 1) % Sprite.HAIRS.length).apply(); preview.invalidate(); });
    button("👓 نضارة", 0xff6f4e37, () -> { prefs().edit().putBoolean("glasses", !prefs().getBoolean("glasses", false)).apply(); preview.invalidate(); });
    button("🔊 الصوت (شغّل/اكتم)", 0xff3d4a73, () -> { boolean m = !prefs().getBoolean("mute", false); say(m ? "اتكتم الصوت" : "الصوت اشتغل", prefs().edit().putBoolean("mute", m)); });
    button("🕌 مدينة الصلاة ومواعيدها", 0xff2e6f57, () -> {
      int city = (prefs().getInt("city", 0) + 1) % Prayer.CITIES.length;
      prefs().edit().putInt("city", city).apply();
      Toast.makeText(this, Prayer.list(city), Toast.LENGTH_LONG).show();
    });
    button("⭐ اعمل حاجة", 0xff6f4e37, () -> say("بص عليه", prefs().edit().putBoolean("doit", true)));
    button("📿 سبّح", 0xff2e6f57, () -> {
      int n = prefs().getInt("tasbeeh", 0) + 1;
      String[] z = {"سبحان الله", "الحمد لله", "الله أكبر"};
      prefs().edit().putInt("tasbeeh", n).apply();
      Toast.makeText(this, z[(n - 1) / 33 % 3] + "  " + ((n - 1) % 33 + 1) + " / 33", Toast.LENGTH_SHORT).show();
    });
    button("😂 قول نكتة", 0xff6f4e37, () -> say("اسمع دي", prefs().edit().putBoolean("joke", true)));
    button("⚽ ارمي الكورة", 0xff2e6f57, () -> say("دوس على الكورة وارميها", prefs().edit().putBoolean("ball", true)));
    button("📊 ذاكرت قد إيه؟", 0xff3d4a73, () -> Toast.makeText(this, Extras.report(prefs()), Toast.LENGTH_LONG).show());
    section("فكرني");
    EditText what = new EditText(this), mins = new EditText(this);
    what.setHint("فكرني بإيه؟"); mins.setHint("بعد كام دقيقة؟"); mins.setInputType(2);
    for (EditText e : new EditText[]{what, mins}) { e.setTextColor(0xff3d2415); e.setHintTextColor(Color.GRAY); box.addView(e); }
    button("🔔 فكرني", 0xff2e6f57, () -> {
      String m = mins.getText().toString();
      if (!m.matches("[0-9]{1,4}") || what.length() == 0) { Toast.makeText(this, "اكتب الحاجة وعدد الدقايق", Toast.LENGTH_SHORT).show(); return; }
      say("ماشي", prefs().edit().putString("remind", what.getText().toString()).putLong("remindAt", System.currentTimeMillis() + Integer.parseInt(m) * 60000L));
    });
    button("🎧 إكسسوار", 0, () -> { prefs().edit().putInt("acc", (prefs().getInt("acc", 0) + 1) % 4).apply(); preview.invalidate(); });
    section("جمل من عندك");
    EditText mine = new EditText(this);
    mine.setHint("اكتب جملة يقولها"); mine.setTextColor(0xff3d2415); mine.setHintTextColor(Color.GRAY); box.addView(mine);
    button("✍️ ضيف الجملة", 0, () -> {
      String text = mine.getText().toString().trim();
      if (text.isEmpty()) return;
      String old = prefs().getString("mine", "");
      say("اتضافت", prefs().edit().putString("mine", old.isEmpty() ? text : old + "\n" + text));
      mine.setText("");
    });
    section("ألعاب وإنجازات");
    button("🥤 شربت كوباية", 0, () -> {
      String key = "cups" + Extras.day(0);
      int n = prefs().getInt(key, 0) + 1;
      prefs().edit().putInt(key, n).putInt("cupsAll", prefs().getInt("cupsAll", 0) + 1).putString("news", n == 8 ? "برافو! 8 كوبايات" : "بالهنا، دي رقم " + n).apply();
      Toast.makeText(this, n + " / 8", Toast.LENGTH_SHORT).show();
    });
    button("✂️ حجر ورقة مقص", 0, () -> {
      String[] c = {"حجر", "ورقة", "مقص"};
      new android.app.AlertDialog.Builder(this).setTitle("اختار").setItems(c, (d, me) -> {
        int he = (int) (Math.random() * 3), r = (me - he + 3) % 3;
        String out = r == 0 ? "تعادل، تاني!" : r == 1 ? "كسبتني المرة دي" : "أنا كسبت!";
        prefs().edit().putInt("wins", prefs().getInt("wins", 0) + (r == 1 ? 1 : 0)).putString("news", out).apply();
        Toast.makeText(this, "هو: " + c[he] + " - " + out, Toast.LENGTH_LONG).show();
      }).show();
    });
    button("🏅 الأوسمة", 0, () -> {
      String[] names = {"بطل المذاكرة: 4 جلسات", "المسبّح: 99 تسبيحة", "صديق المية: 30 كوباية", "ملك اللعبة: 10 مكاسب"};
      int[] have = {prefs().getInt("points", 0), prefs().getInt("tasbeeh", 0), prefs().getInt("cupsAll", 0), prefs().getInt("wins", 0)};
      int[] goal = {4, 99, 30, 10};
      StringBuilder b = new StringBuilder();
      for (int k = 0; k < 4; k++) b.append(have[k] >= goal[k] ? "🏅 " : "🔒 ").append(names[k]).append(" (").append(Math.min(have[k], goal[k])).append(")\n");
      new android.app.AlertDialog.Builder(this).setTitle("الأوسمة").setMessage(b).show();
    });
    EditText bday = new EditText(this);
    bday.setHint("عيد ميلادك: يوم/شهر"); bday.setText(prefs().getString("bday", "")); bday.setTextColor(0xff3d2415); bday.setHintTextColor(Color.GRAY); box.addView(bday);
    row = null;
    button("🎂 احفظ ميلادي", 0, () -> {
      String[] d = bday.getText().toString().trim().split("[^\\p{Nd}]+");
      if (d.length != 2 || d[0].isEmpty()) { Toast.makeText(this, "اكتبها كده: 15/3", Toast.LENGTH_SHORT).show(); return; }
      say("اتحفظ", prefs().edit().putString("bday", Integer.parseInt(d[0]) + "/" + Integer.parseInt(d[1])));
    });
    button("⏹️ وقّفه", 0xff4a3a30, () -> { prefs().edit().putBoolean("on", false).apply(); stopService(new Intent(this, PetService.class)); });
  }

  void say(String msg, SharedPreferences.Editor e) { e.apply(); Toast.makeText(this, msg, Toast.LENGTH_SHORT).show(); }

  void restart() {
    stopService(new Intent(this, PetService.class));
    new Handler(Looper.getMainLooper()).postDelayed(() -> startForegroundService(new Intent(this, PetService.class)), 300);
  }
}
