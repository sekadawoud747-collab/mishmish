package com.beit.roommate;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.view.WindowManager;

/** Throwing a bone for the dog (or a wool ball for the cat) and getting it back. */
final class PetPlay {
    final PetService s;
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    View toy;
    WindowManager.LayoutParams tl;
    boolean praised;

    PetPlay(PetService service) {
        s = service;
    }

    boolean dog() {
        return s.prefs().getBoolean("dog", false);
    }

    String name() {
        return s.prefs().getString("petName", dog() ? "ركس" : "بسبوسة");
    }

    void start() {
        s.say(dog() ? "يلا يا " + name() + "، امسك العضمة!" : "يا " + name() + "، هاتي الكورة!", 40);
    }

    /** Moves the toy and the pet: throw, run after it, bring it back. */
    void tick(WindowManager.LayoutParams pet) {
        if (s.act != 9 || s.t >= s.actUntil) {
            remove();
            return;
        }
        if (toy == null) {
            toy = new View(s) {
                @Override protected void onDraw(Canvas c) {
                    float u = s.px;
                    if (dog()) {
                        p.setColor(0xfffff7e6);
                        c.drawRect(2 * u, 2 * u, 7 * u, 4 * u, p);
                        for (int i = 0; i < 4; i++) c.drawCircle((i < 2 ? 2 : 7) * u, (i % 2 == 0 ? 1.8f : 4.2f) * u, 1.4f * u, p);
                    } else {
                        p.setColor(0xffe4572e);
                        c.drawCircle(4.5f * u, 3 * u, 2.6f * u, p);
                    }
                }
            };
            tl = new WindowManager.LayoutParams(s.px * 9, s.px * 6, 2038, 24, -3);
            tl.gravity = 51;
            tl.alpha = 0.8f;
            s.wm.addView(toy, tl);
            praised = false;
        }
        int done = 150 - (s.actUntil - s.t);
        int fromX = s.lp.x + s.px * 18, fromY = s.lp.y + s.px * 22, ground = s.lp.y + s.px * 29;
        int farX = s.lp.x > s.sw / 2 ? s.lp.x - s.px * 45 : s.lp.x + s.px * 55;
        farX = Math.max(0, Math.min(s.sw - s.px * 15, farX));
        if (done < 30) {
            float k = done / 30f;
            tl.x = (int) (fromX + (farX - fromX) * k);
            tl.y = (int) (fromY + (ground - fromY) * k - Math.sin(k * Math.PI) * s.px * 25);
        } else if (done < 70) {
            tl.x = farX;
            tl.y = ground;
            pet.x += (farX - s.px * 4 - pet.x) / 5;
        } else {
            int back = s.lp.x + s.px * 20;
            pet.x += (back - pet.x) / 7;
            tl.x = pet.x + s.px * 9;
            tl.y = pet.y + s.px * 3;
            if (!praised && done > 105) {
                praised = true;
                s.say(dog() ? "برافو يا " + name() + "! كلب شاطر" : "شاطرة يا " + name(), 35);
                s.heartUntil = s.t + 30;
            }
        }
        pet.y = ground - s.px * 7;
        s.wm.updateViewLayout(toy, tl);
    }

    void remove() {
        if (toy != null) s.wm.removeView(toy);
        toy = null;
    }
}
