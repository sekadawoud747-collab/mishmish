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

  void button(String text, int color, Runnable r) {
    Button b = new Button(this); b.setText(text); b.setTextSize(18); b.setTextColor(Color.WHITE); b.setAllCaps(false);
    GradientDrawable bg = new GradientDrawable(); bg.setColor(color); bg.setCornerRadius(dp(18)); b.setBackground(bg);
    b.setOnClickListener(v -> r.run());
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(58)); p.topMargin = dp(12); box.addView(b, p);
  }

  @Override protected void onCreate(Bundle s) {
    super.onCreate(s);
    box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(24), dp(48), dp(24), dp(32));
    ScrollView scroll = new ScrollView(this); scroll.setBackgroundColor(0xff1f140d); scroll.setFillViewport(true); scroll.addView(box);
    setContentView(scroll);
    TextView title = new TextView(this); title.setText("صاحبي"); title.setTextSize(32); title.setTextColor(0xfff3e6d3); title.setGravity(Gravity.CENTER);
    box.addView(title);
    preview = new View(this) {
      final Paint p = new Paint();
      @Override protected void onDraw(Canvas c) {
        float cell = getHeight() / 26f;
        Sprite.draw(c, p, getWidth() / 2f - 8 * cell, 2 * cell, cell, prefs().getInt("fit", 0), 0);
      }
    };
    box.addView(preview, new LinearLayout.LayoutParams(-1, dp(240)));
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
    button("▶️ شغّل صاحبي", 0xffe4572e, () -> {
      if (!Settings.canDrawOverlays(this)) {
        startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
        Toast.makeText(this, "فعّل الإذن وارجع دوس تاني", Toast.LENGTH_LONG).show();
        return;
      }
      prefs().edit().putBoolean("on", true).apply();
      restart();
    });
    button("👕 غيّر لبسه", 0xff6f4e37, () -> { prefs().edit().putInt("fit", (prefs().getInt("fit", 0) + 1) % 6).apply(); preview.invalidate(); });
    button("🔍 غيّر حجمه", 0xff6f4e37, () -> {
      prefs().edit().putInt("size", (prefs().getInt("size", 1) + 1) % 3).apply();
      Toast.makeText(this, new String[]{"صغير", "وسط", "كبير"}[prefs().getInt("size", 1)], Toast.LENGTH_SHORT).show();
      if (prefs().getBoolean("on", false) && Settings.canDrawOverlays(this)) restart();
    });
    button("⏹️ وقّفه", 0xff4a3a30, () -> { prefs().edit().putBoolean("on", false).apply(); stopService(new Intent(this, PetService.class)); });
  }

  void restart() {
    stopService(new Intent(this, PetService.class));
    new Handler(Looper.getMainLooper()).postDelayed(() -> startForegroundService(new Intent(this, PetService.class)), 300);
  }
}
