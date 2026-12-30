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

  /** A card whose golden rim breathes. */
  GradientDrawable glow(View card) {
    GradientDrawable g = glass();
    android.animation.ValueAnimator a = android.animation.ValueAnimator.ofArgb(0xffead9bd, 0xffffb340);
    a.setDuration(900); a.setRepeatMode(android.animation.ValueAnimator.REVERSE); a.setRepeatCount(-1);
    a.setStartDelay(icons * 120L);
    a.addUpdateListener(v -> { if (card.isShown()) g.setStroke(dp(2), (Integer) v.getAnimatedValue()); });
    a.start();
    if (Build.VERSION.SDK_INT >= 28) { card.setOutlineSpotShadowColor(0xffd98e2b); card.setOutlineAmbientShadowColor(0xffd98e2b); }
    return g;
  }

  GradientDrawable glass() {
    GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xffffffff, 0xfffff9ef});
    g.setCornerRadius(dp(24)); g.setStroke(dp(1), 0xffe6d3b5); return g;
  }

  GradientDrawable accent() {
    GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0xffd9b07a, 0xffa9825a, 0xff6f4a30});
    g.setCornerRadius(dp(18)); return g;
  }

  /** Splits the cards into pages and adds the floating bar at the bottom, like the delivery app. */
  void tabs(ScrollView scroll, View header) {
    String[] names = {"الرئيسية", "الشكل", "المذاكرة", "الألعاب", "الإعدادات"};
    String[] keys = {"شغّل|وقّفه", "لبسه|حجمه|ولد|الشعر|نضارة|إكسسوار|الشخصية|الجسم|قطة",
        "ذاكر|المية|فكرني|ذاكرت|كوباية", "الكورة|يصطاد|الأوسمة|المفاجآت"};
    LinearLayout[] pages = new LinearLayout[5];
    LinearLayout[] open = new LinearLayout[5];
    for (int i = 0; i < 5; i++) { pages[i] = new LinearLayout(this); pages[i].setOrientation(LinearLayout.VERTICAL); }
    java.util.List<View> all = new java.util.ArrayList<>(), inputs = new java.util.ArrayList<>();
    for (int i = 0; i < box.getChildCount(); i++) all.add(box.getChildAt(i));
    box.removeAllViews();
    box.addView(header);
    View credit = null;
    for (View v : all) {
      if (v == header) continue;
      if (v instanceof EditText) { inputs.add(v); continue; }
      if (!"row".equals(v.getTag())) { if (v instanceof TextView && ((TextView) v).getText().toString().startsWith("Developed")) credit = v; continue; }
      LinearLayout old = (LinearLayout) v;
      while (old.getChildCount() > 0) {
        View card = old.getChildAt(0); old.removeViewAt(0);
        int tab = 4;
        for (int k = 3; k >= 0; k--) for (String key : keys[k].split("\\|")) if (String.valueOf(card.getTag()).contains(key)) tab = k;
        if (!inputs.isEmpty()) { for (View e : inputs) pages[tab].addView(e); inputs.clear(); open[tab] = null; }
        if (open[tab] == null || open[tab].getChildCount() == 2) {
          open[tab] = new LinearLayout(this); open[tab].setWeightSum(2); pages[tab].addView(open[tab], new LinearLayout.LayoutParams(-1, -2));
        }
        open[tab].addView(card);
      }
    }
    if (credit != null) pages[4].addView(credit);
    for (LinearLayout page : pages) box.addView(page);

    LinearLayout bar = new LinearLayout(this); bar.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    bar.setBackground(glass()); bar.setPadding(dp(6), dp(8), dp(6), dp(8));
    TextView[] buttons = new TextView[5];
    java.util.function.IntConsumer show = n -> {
      for (int i = 0; i < 5; i++) {
        pages[i].setVisibility(i == n ? View.VISIBLE : View.GONE);
        buttons[i].setBackground(i == n ? accent() : null);
        buttons[i].setTextColor(i == n ? 0xffffffff : 0xff8b6240);
      }
      header.setVisibility(n == 0 || n == 1 ? View.VISIBLE : View.GONE);
      scroll.scrollTo(0, 0);
    };
    for (int i = 0; i < 5; i++) {
      final int n = i;
      buttons[i] = new TextView(this); buttons[i].setText(names[i]); buttons[i].setTextSize(12);
      buttons[i].setTypeface(Typeface.DEFAULT_BOLD); buttons[i].setGravity(Gravity.CENTER);
      buttons[i].setOnClickListener(v -> show.accept(n));
      bar.addView(buttons[i], new LinearLayout.LayoutParams(0, dp(48), 1));
    }
    LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(0xfffbf3e6);
    ((android.view.ViewGroup) scroll.getParent()).removeView(scroll);
    root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
    LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2); bp.setMargins(dp(10), dp(6), dp(10), dp(10));
    root.addView(bar, bp);
    setContentView(root);
    getWindow().setStatusBarColor(0xfffbf3e6);
    getWindow().setNavigationBarColor(0xfffbf3e6);
    getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
    show.accept(0);
  }
  int icons;

  GradientDrawable shape(int color) {
    GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(22)); return g;
  }

  /** A white card, two per row: the emoji on top and the label under it. */
  void button(String text, int color, Runnable r) {
    if (row == null || row.getChildCount() == 2) {
      row = new LinearLayout(this); row.setWeightSum(2); row.setTag("row");
      box.addView(row, new LinearLayout.LayoutParams(-1, -2));
    }
    int cut = text.indexOf(' ');
    LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
    card.setGravity(Gravity.CENTER_HORIZONTAL); card.setBackground(glow(card)); card.setTag(text.substring(cut + 1));
    card.setElevation(dp(9)); card.setPadding(dp(8), dp(16), dp(8), dp(14)); card.setMinimumHeight(dp(128));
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
    ScrollView scroll = new ScrollView(this); scroll.setBackground(new Backdrop()); scroll.setFillViewport(true); scroll.addView(box);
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
    button("🎣 يروح يصطاد", 0, () -> say("يلا على البركة", prefs().edit().putBoolean("fishNow", true)));
    button("🏅 الأوسمة", 0, () -> {
      String[] names = {"بطل المذاكرة: 4 جلسات", "المسبّح: 99 تسبيحة", "صديق المية: 30 كوباية", "صياد ماهر: 10 طلعات صيد"};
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
    button("🐶 قطة / كلب", 0, () -> { boolean d = !prefs().getBoolean("dog", false); say(d ? "صاحبك دلوقتي كلب" : "صاحبتك دلوقتي قطة", prefs().edit().putBoolean("dog", d)); });
    button("🧑 غيّر الشخصية", 0, () -> {
      int n = (prefs().getInt("style", 2) + 1) % Sprite.STYLES.length;
      say("الشخصية: " + Sprite.STYLES[n], prefs().edit().putInt("style", n));
      preview.invalidate();
    });
    button("🧍 شكل الجسم", 0, () -> {
      int n = (prefs().getInt("body", 1) + 1) % 3;
      say("الجسم: " + Sprite.BODIES[n], prefs().edit().putInt("body", n));
      preview.invalidate();
    });
    section("اسم صاحبك الأليف");
    EditText petName = new EditText(this);
    petName.setHint("سمي الكلب أو القطة"); petName.setText(prefs().getString("petName", "")); petName.setTextColor(0xff3d2415); petName.setHintTextColor(Color.GRAY); box.addView(petName);
    button("🏷 احفظ الاسم", 0, () -> {
      String n = petName.getText().toString().trim();
      SharedPreferences.Editor e = prefs().edit();
      say("اتسمى", n.isEmpty() ? e.remove("petName") : e.putString("petName", n));
    });
    button("🎁 صندوق المفاجآت", 0, () -> {
      String[] gifts = {"ابتسامتك النهارده بمليون جنيه", "تحدي اليوم: كلم حد وحشك", "هديتك: ربع ساعة راحة من غير تأنيب ضمير",
          "إنت أشطر مما تتخيل", "تحدي اليوم: اشرب 8 كوبايات مية", "حاجة حلوة جاية في الطريق", "تحدي اليوم: قول لأمك إنك بتحبها",
          "هديتك: حضن كبير من صاحبك", "تحدي اليوم: رتب مكانك في 5 دقايق", "ربنا شايف تعبك وهيجبر بخاطرك"};
      String today = Extras.day(0);
      boolean opened = today.equals(prefs().getString("giftDay", ""));
      int n = prefs().getInt("gift", -1) + (opened ? 0 : 1);
      String gift = gifts[Math.floorMod(n, gifts.length)];
      prefs().edit().putString("giftDay", today).putInt("gift", n).putString("news", gift).apply();
      new android.app.AlertDialog.Builder(this).setTitle(opened ? "🎁 هدية النهارده" : "🎉 مبروك! هديتك")
          .setMessage(gift + (opened ? "\n\nتعالى بكرة لهدية جديدة" : "")).setPositiveButton("تمام ♥", null).show();
    });
    button("⏹️ وقّفه", 0xff4a3a30, () -> { prefs().edit().putBoolean("on", false).apply(); stopService(new Intent(this, PetService.class)); });
    if (!prefs().getBoolean("welcomed", false)) {
      EditText who = new EditText(this);
      who.setHint("اسمك إيه؟");
      android.content.DialogInterface.OnClickListener done = (d, which) -> {
        prefs().edit().putBoolean("welcomed", true).putBoolean("girl", which == android.content.DialogInterface.BUTTON_NEGATIVE)
            .putString("name", who.getText().toString().trim())
            .putString("news", "أهلا بيك! أنا صاحبك الجديد ♥").apply();
        preview.invalidate();
      };
      new android.app.AlertDialog.Builder(this).setTitle("🎁 جالك صاحب جديد!")
          .setMessage("اكتب اسمك واختار، وبعدين دوس «شغّل صاحبي» واسمح له يظهر فوق التطبيقات.")
          .setView(who).setCancelable(false)
          .setPositiveButton("أنا ولد", done).setNegativeButton("أنا بنت", done).show();
    }
    TextView dev = new TextView(this); dev.setText("Developed by Dawoud"); dev.setGravity(Gravity.CENTER); dev.setTextColor(0xffa9825a); dev.setPadding(0, dp(24), 0, dp(8)); box.addView(dev);
    View line = new View(this); line.setBackground(accent());
    header.addView(line, new LinearLayout.LayoutParams(-1, dp(3)));
    tabs(scroll, header);
  }

  void say(String msg, SharedPreferences.Editor e) { e.apply(); Toast.makeText(this, msg, Toast.LENGTH_SHORT).show(); }

  void restart() {
    stopService(new Intent(this, PetService.class));
    new Handler(Looper.getMainLooper()).postDelayed(() -> startForegroundService(new Intent(this, PetService.class)), 300);
  }
}
