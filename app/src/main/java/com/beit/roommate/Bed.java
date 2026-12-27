package com.beit.roommate;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

/* loaded from: classes2.dex */
final class Bed {
    final WindowManager.LayoutParams lp;
    final int px;
    final View view;
    final WindowManager wm;

    Bed(Context c, WindowManager manager, int size, final Runnable onTap) {
        this.wm = manager;
        this.px = size;
        final SharedPreferences prefs = c.getSharedPreferences("pet", 0);
        this.view = new View(c) { // from class: com.beit.roommate.Bed.1
            final Paint p = new Paint();

            void r(Canvas k, int color, int x, int y, int w, int h) {
                this.p.setColor(color);
                k.drawRect(Bed.this.px * x, Bed.this.px * y, (x + w) * Bed.this.px, (y + h) * Bed.this.px, this.p);
            }

            @Override // android.view.View
            protected void onDraw(Canvas k) {
                r(k, -9747930, 0, 0, 3, 16);
                r(k, -9747930, 26, 6, 2, 10);
                r(k, -7710154, 3, 11, 23, 3);
                r(k, -13728085, 3, 7, 23, 4);
                r(k, -723724, 3, 4, 8, 4);
            }
        };
        this.lp = new WindowManager.LayoutParams(this.px * 28, this.px * 16, 2038, 8, -3);
        this.lp.gravity = 51;
        this.lp.x = prefs.getInt("bedX", c.getResources().getDisplayMetrics().widthPixels - (this.px * 28));
        this.lp.y = prefs.getInt("bedY", this.px * 30);
        this.view.setOnTouchListener(new View.OnTouchListener() { // from class: com.beit.roommate.Bed.2
            int ox;
            int oy;
            float sx;
            float sy;

            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == 0) {
                    this.sx = e.getRawX();
                    this.sy = e.getRawY();
                    this.ox = Bed.this.lp.x;
                    this.oy = Bed.this.lp.y;
                } else if (e.getAction() == 2) {
                    Bed.this.lp.x = this.ox + ((int) (e.getRawX() - this.sx));
                    Bed.this.lp.y = this.oy + ((int) (e.getRawY() - this.sy));
                    Bed.this.wm.updateViewLayout(Bed.this.view, Bed.this.lp);
                } else if (e.getAction() == 1) {
                    prefs.edit().putInt("bedX", Bed.this.lp.x).putInt("bedY", Bed.this.lp.y).apply();
                    if (Math.hypot(e.getRawX() - this.sx, e.getRawY() - this.sy) < Bed.this.px * 4) {
                        onTap.run();
                    }
                }
                return true;
            }
        });
        this.wm.addView(this.view, this.lp);
    }

    void bring(WindowManager.LayoutParams pet, View v) {
        pet.x = this.lp.x;
        pet.y = this.lp.y - (this.px * 18);
        this.wm.updateViewLayout(v, pet);
    }

    void remove() {
        this.wm.removeView(this.view);
    }
}
