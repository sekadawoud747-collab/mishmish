package com.beit.roommate;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;
import android.view.WindowManager;

/** Cat, throwable ball, study room and the study counter. */
final class Extras {
    final PetService s;
    final View cat;
    View ball;
    boolean thrown;
    float vx, vy, lx, ly;
    final WindowManager.LayoutParams cl;
    WindowManager.LayoutParams bl;
    final Paint p = new Paint();

    Extras(PetService service) {
        s = service;
        cat = new View(s) {
            @Override protected void onDraw(Canvas c) {
                float u = s.px;
                if (s.prefs().getBoolean("dog", false)) {
                    dog(c, u);
                    return;
                }
                int fur = 0xfff29a3f, light = 0xfffff1dc, dark = 0xffc96f1e;
                p.setAntiAlias(true);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(1.6f * u);
                p.setStrokeCap(Paint.Cap.ROUND);
                p.setColor(dark);
                android.graphics.Path tail = new android.graphics.Path();
                tail.moveTo(3 * u, 8 * u);
                tail.quadTo(0, 6 * u, (1.5f + (float) Math.sin(s.t * 0.3)) * u, 2 * u);
                c.drawPath(tail, p);
                p.setStyle(Paint.Style.FILL);
                p.setColor(fur);
                c.drawOval(2 * u, 5 * u, 11 * u, 10.5f * u, p);
                android.graphics.Path ears = new android.graphics.Path();
                ears.moveTo(6.8f * u, 4 * u); ears.lineTo(7.3f * u, 0); ears.lineTo(9.5f * u, 2 * u);
                ears.moveTo(13.2f * u, 4 * u); ears.lineTo(12.7f * u, 0); ears.lineTo(10.5f * u, 2 * u);
                c.drawPath(ears, p);
                c.drawCircle(10 * u, 4.5f * u, 3.5f * u, p);
                p.setColor(light);
                c.drawOval(8 * u, 5 * u, 12 * u, 7.6f * u, p);
                float stepUp = Math.abs(cl.x - s.lp.x) > s.px * 2 && s.t % 4 < 2 ? .8f : 0;
                c.drawCircle(5 * u, (10 - stepUp) * u, u, p);
                c.drawCircle(9 * u, (10 - (stepUp > 0 ? 0 : s.t % 4 < 2 ? 0 : .8f)) * u, u, p);
                boolean blink = s.t % 40 < 3;
                for (float ex = 8.6f; ex < 12; ex += 2.8f) {
                    p.setColor(0xff2e7d32);
                    c.drawOval((ex - .7f) * u, (blink ? 3.8f : 3f) * u, (ex + .7f) * u, (blink ? 4.1f : 4.9f) * u, p);
                    p.setColor(0xff111111);
                    if (!blink) c.drawOval((ex - .25f) * u, 3.2f * u, (ex + .25f) * u, 4.7f * u, p);
                }
                p.setColor(0xffe57390);
                c.drawCircle(10 * u, 5.5f * u, .5f * u, p);
                p.setColor(0xff7a4a20);
                p.setStrokeWidth(.2f * u);
                for (int d = -1; d <= 1; d += 2) {
                    c.drawLine((10 + d) * u, 6 * u, (10 + d * 3.8f) * u, 5.4f * u, p);
                    c.drawLine((10 + d) * u, 6.4f * u, (10 + d * 3.8f) * u, 6.8f * u, p);
                }
                p.setAntiAlias(false);
            }
        };
        cl = window(14, 11, 24);
        cl.x = s.lp.x;
        cl.y = s.lp.y + s.px * 23;
        s.wm.addView(cat, cl);
    }

    void box(Canvas c, int color, int x, int y, int w, int h) {
        p.setColor(color);
        c.drawRect(x * s.px, y * s.px, (x + w) * s.px, (y + h) * s.px, p);
    }

    WindowManager.LayoutParams window(int w, int h, int flags) {
        WindowManager.LayoutParams l = new WindowManager.LayoutParams(s.px * w, s.px * h, 2038, flags, -3);
        l.gravity = 51;
        return l;
    }

    TextView bubble;
    WindowManager.LayoutParams ul;

    String shown;

    /** Big speech bubble: a new window, with an explicit size, for every sentence. */
    void bubble() {
        String text = s.t < s.sayUntil ? s.say : null;
        if (text == null || !text.equals(shown)) {
            if (bubble != null) s.wm.removeView(bubble);
            bubble = null;
            shown = text;
        }
        if (text == null) return;
        boolean add = bubble == null;
        if (add) {
            bubble = new TextView(s);
            bubble.setText(text);
            bubble.setTextSize(13);
            bubble.setTextColor(0xff3d2415);
            bubble.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            bubble.setGravity(android.view.Gravity.CENTER);
            int pad = s.px * 2;
            bubble.setPadding(pad, pad, pad, pad);
            android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
            g.setColor(0xfffbf3e6);
            g.setCornerRadius(s.px * 4);
            g.setStroke(Math.max(2, s.px / 2), 0xffa9825a);
            bubble.setBackground(g);
            bubble.measure(View.MeasureSpec.makeMeasureSpec(s.sw * 11 / 20, View.MeasureSpec.AT_MOST), 0);
            ul = window(1, 1, 24);
            ul.width = bubble.getMeasuredWidth();
            ul.height = bubble.getMeasuredHeight();
            ul.alpha = 0.8f;
        }
        ul.x = Math.max(0, Math.min(s.sw - ul.width, s.lp.x + s.px * 14 - ul.width / 2));
        ul.y = Math.max(0, s.lp.y + s.px * 9 - ul.height);
        if (add) s.wm.addView(bubble, ul); else s.wm.updateViewLayout(bubble, ul);
    }

    void dog(Canvas c, float u) {
        int fur = 0xffc68a4e, dark = 0xff7a4a24, light = 0xfffff1dc;
        float wag = (float) Math.sin(s.t * 1.2) * 1.2f;
        c.save();
        c.scale(u, u);
        p.setAntiAlias(true);
        p.setColor(dark);
        p.setStrokeWidth(1.4f);
        p.setStrokeCap(Paint.Cap.ROUND);
        c.drawLine(3, 7, 1 + wag * .5f, 3, p);
        Sprite.oval(c, p, fur, 2, 5, 11, 10.4f);
        float run = Math.abs(cl.x - s.lp.x) > s.px * 2 && s.t % 4 < 2 ? .7f : 0;
        Sprite.oval(c, p, light, 3.5f, 9 - run, 6, 11 - run);
        Sprite.oval(c, p, light, 8, 9, 10.5f, 11);
        Sprite.oval(c, p, fur, 6.5f, .8f, 13.5f, 7.8f);
        Sprite.oval(c, p, dark, 5.6f, 1, 7.8f, 6.5f);
        Sprite.oval(c, p, dark, 12.2f, 1, 14, 6.5f);
        Sprite.oval(c, p, light, 8, 4.4f, 12.4f, 7.6f);
        Sprite.oval(c, p, 0xff111111, 8.4f, 2.8f, 9.4f, s.t % 40 < 3 ? 3.2f : 4.2f);
        Sprite.oval(c, p, 0xff111111, 10.9f, 2.8f, 11.9f, s.t % 40 < 3 ? 3.2f : 4.2f);
        Sprite.oval(c, p, 0xff111111, 9.4f, 4.7f, 11, 5.8f);
        if (s.t % 20 < 10) Sprite.oval(c, p, 0xffe57390, 9.7f, 6.4f, 10.8f, 8.2f);
        p.setAntiAlias(false);
        c.restore();
    }

    View fly;
    WindowManager.LayoutParams yl;
    int flyUntil;

    /** Now and then a butterfly crosses the screen and the character runs after it. */
    void butterfly() {
        if (fly == null) {
            if (s.quiet() || s.sleep || s.study != 0 || ball != null || !s.wantFly) return;
            s.wantFly = false;
            fly = new View(s) {
                @Override protected void onDraw(Canvas c) {
                    float u = s.px, w = s.t % 4 < 2 ? 3.6f : 2;
                    p.setAntiAlias(true);
                    Sprite.oval(c, p, 0xffff7ac6, (4 - w) * u, u, 4 * u, 5 * u);
                    Sprite.oval(c, p, 0xff8b5cf6, 4 * u, u, (4 + w) * u, 5 * u);
                    Sprite.oval(c, p, 0xff3d2415, 3.6f * u, u, 4.4f * u, 6 * u);
                    p.setAntiAlias(false);
                }
            };
            yl = window(8, 7, 24);
            yl.alpha = 0.8f;
            flyUntil = s.t + 160;
            s.wm.addView(fly, yl);
            s.say("الله، فراشة!", 30);
        }
        float k = 1 - (flyUntil - s.t) / 160f;
        yl.x = (int) (k * (s.sw - s.px * 8));
        yl.y = (int) (s.sh * 0.45 + Math.sin(k * 18) * s.sh * 0.08);
        s.wm.updateViewLayout(fly, yl);
        fly.invalidate();
        s.gx = Math.max(0, yl.x - s.px * 14);
        s.gy = Math.max(0, yl.y - s.px * 14);
        if (s.t >= flyUntil || s.quiet()) {
            s.wm.removeView(fly);
            fly = null;
        }
    }

    PetPlay play;

    void tick() {
        if (play == null) play = new PetPlay(s);
        butterfly();
        bubble();
        cat.setVisibility(s.quiet() ? View.GONE : View.VISIBLE);
        int tx = Math.max(0, s.lp.x - s.px * 10), ty = s.lp.y + s.px * 23;
        if (s.friend != null && s.t < s.sceneUntil && s.scene == 2) {
            tx = s.flp.x + s.px * 24;
            ty = s.flp.y + s.px * 23;
        }
        if (s.t < s.actUntil && s.act == 2) {
            tx = s.lp.x + s.px * 18;
        }
        if (s.t < s.actUntil && s.act == 2) {
            // the cat hops around the character while they play
            cl.x = s.lp.x + s.px * (14 + (int) (Math.sin(s.t * 0.15) * 8));
            tx = cl.x;
            cl.y = ty = s.lp.y + s.px * (23 - (int) (Math.abs(Math.sin(s.t * 0.4)) * 9));
            if (s.t % 40 == 20) s.heartUntil = s.t + 15;
        }
        if (ball != null && (Math.abs(vx) > 1 || Math.abs(vy) > 1)) roll();
        cl.x += (tx - cl.x) / 8;
        cl.y += (ty - cl.y) / 8;
        s.wm.updateViewLayout(cat, cl);
        play.tick(cl);
        s.wm.updateViewLayout(cat, cl);
        cat.invalidate();
        if (s.act == 10 && s.t < s.actUntil) {
            // walk to the middle of the screen to knock on the glass
            s.lp.x += (s.sw / 2 - s.px * 14 - s.lp.x) / 5;
            s.lp.y += (s.sh / 3 - s.lp.y) / 5;
            s.gx = s.lp.x;
            s.gy = s.lp.y;
            s.wm.updateViewLayout(s.pet, s.lp);
        }
        if (s.prefs().getBoolean("ball", false) && ball == null && s.study == 0) addBall();
        if (ball != null && thrown && Math.abs(vx) <= 1 && Math.abs(vy) <= 1 && Math.abs(s.gx - s.lp.x) <= s.px * 2 && Math.abs(s.gy - s.lp.y) <= s.px * 2) {
            removeBall();
            s.say("مسكتها!", 30);
        }
    }

    void addBall() {
        ball = new View(s) {
            @Override protected void onDraw(Canvas c) {
                p.setColor(0xffffffff);
                c.drawCircle(getWidth() / 2f, getHeight() / 2f, getWidth() / 2f, p);
                p.setColor(0xff1b1010);
                c.drawCircle(getWidth() / 2f, getHeight() / 2f, getWidth() / 6f, p);
            }
        };
        bl = window(10, 10, 8);
        bl.x = s.sw / 2;
        bl.y = s.sh / 4;
        thrown = false;
        ball.setOnTouchListener((v, e) -> {
            float x = e.getRawX(), y = e.getRawY();
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                vx = vy = 0;
                lx = x;
                ly = y;
                thrown = false;
            } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                vx = (x - lx) * 2;
                vy = (y - ly) * 2;
                lx = x;
                ly = y;
                bl.x = (int) x - s.px * 5;
                bl.y = (int) y - s.px * 5;
                s.wm.updateViewLayout(ball, bl);
            } else {
                if (Math.abs(vx) < 10 && Math.abs(vy) < 10) {
                    vx = (float) (Math.random() - 0.5) * s.sw / 4;
                    vy = (float) (Math.random() - 0.5) * s.sh / 6;
                }
                thrown = true;
                s.sleep = false;
            }
            return true;
        });
        s.wm.addView(ball, bl);
        s.say("ارميها وأنا أجيبها", 30);
    }

    /** Ten steps a second: move, bounce off the screen edges and slow down. */
    void roll() {
        int maxX = s.sw - s.px * 10, maxY = s.sh - s.px * 20;
        bl.x += (int) vx;
        bl.y += (int) vy;
        if (bl.x < 0 || bl.x > maxX) vx = -vx;
        if (bl.y < 0 || bl.y > maxY) vy = -vy;
        bl.x = Math.max(0, Math.min(maxX, bl.x));
        bl.y = Math.max(0, Math.min(maxY, bl.y));
        vx *= 0.9f;
        vy *= 0.9f;
        s.wm.updateViewLayout(ball, bl);
        s.gx = Math.max(0, bl.x - s.px * 9);
        s.gy = Math.max(0, bl.y - s.px * 22);
    }

    void removeBall() {
        s.prefs().edit().putBoolean("ball", false).apply();
        if (ball != null) s.wm.removeView(ball);
        ball = null;
    }

    void remove() {
        removeBall();
        if (play != null) play.remove();
        if (fly != null) s.wm.removeView(fly);
        if (bubble != null) s.wm.removeView(bubble);
        s.wm.removeView(cat);
    }

    /** What the character holds while doing something on its own. */
    void prop(Canvas c, int act) {
        int beat = s.t / 3 % 3;
        if (act == 10) {
            float u = s.px;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(u * .6f);
            p.setColor(0xffa9825a);
            for (int k = 0; k < 3; k++) c.drawCircle(22 * u, 22 * u, (1 + (s.t + k * 3) % 9) * u * .7f, p);
            p.setStyle(Paint.Style.FILL);
            int hit = s.t % 4 < 2 ? 1 : 0;
            box(c, 0xffffd0a6, 20 - hit, 20 - hit, 4 + hit * 2, 4 + hit * 2);
        } else if (act == 0) {
            box(c, 0xffa23b12, 8, 23, 12, 7);
            box(c, 0xffffffff, 9, 24, 10, 5);
            box(c, 0xffa23b12, 14, 23, 1, 7);
        } else if (act == 1) {
            box(c, 0xffffffff, 18, 23, 4, 5);
            box(c, 0xffa23b12, 19, 24, 2, 3);
            box(c, 0xccffffff, 19 + beat % 2, 20 - beat, 1, 1);
        } else if (act == 2) {
            int hop = (int) (Math.abs(Math.sin(s.t * 0.5)) * 8);
            box(c, 0xffff3b6b, 20 + (int) (Math.sin(s.t * 0.25) * 4), 30 - hop, 3, 3);
        } else if (act == 3) {
            // dumbbell curls: the elbows stay by the sides, only the forearms move
            float u = s.px, w = Sprite.WIDTHS[Sprite.body];
            float a = 0.2f + (float) Math.abs(Math.sin(s.t * 0.25)) * 2.5f;
            int shirt = Sprite.SHIRTS[s.prefs().getInt("fit", 0) % Sprite.SHIRTS.length];
            p.setAntiAlias(true);
            p.setStrokeCap(Paint.Cap.ROUND);
            for (int side = -1; side <= 1; side += 2) {
                float sx = 14 + side * 4.8f * w, ex = 14 + side * 6.6f * w, ey = 26.5f;
                float hx = ex + side * (float) Math.sin(a) * 1.6f, hy = ey + (float) Math.cos(a) * 3.8f;
                p.setStrokeWidth(2.6f * u);
                p.setColor(shirt);
                c.drawLine(sx * u, 22.5f * u, ex * u, ey * u, p);
                p.setStrokeWidth(1.7f * u);
                p.setColor(0xffffd0a6);
                c.drawLine(ex * u, ey * u, hx * u, hy * u, p);
                c.drawCircle(hx * u, hy * u, 1.1f * u, p);
                Sprite.round(c, p, 0xff1b1b1b, (hx - 2.4f) * u, (hy - 1.3f) * u, (hx - 1.2f) * u, (hy + 1.3f) * u, .4f * u);
                Sprite.round(c, p, 0xff1b1b1b, (hx + 1.2f) * u, (hy - 1.3f) * u, (hx + 2.4f) * u, (hy + 1.3f) * u, .4f * u);
                Sprite.round(c, p, 0xff9ca3af, (hx - 1.3f) * u, (hy - .35f) * u, (hx + 1.3f) * u, (hy + .35f) * u, .2f * u);
            }
            p.setAntiAlias(false);
        } else if (act == 6) {
            // chef hat, stove, flame and a pan that tosses the food
            int toss = (int) (Math.abs(Math.sin(s.t * 0.5)) * 6);
            box(c, 0xffffffff, 10, 8, 8, 4);
            box(c, 0xffffffff, 9, 6, 10, 3);
            box(c, 0xff9ca3af, 18, 27, 10, 7);
            box(c, 0xff374151, 20, 29, 6, 4);
            box(c, s.t % 4 < 2 ? 0xffff7a00 : 0xffffd23f, 21, 25, 4, 2);
            box(c, 0xff111827, 18, 24, 8, 1);
            box(c, 0xff111827, 14, 24, 4, 1);
            box(c, 0xffd9a441, 20, 22 - toss, 2, 2);
            box(c, 0xff2e8b57, 23, 23 - toss, 2, 1);
            box(c, 0x66ffffff, 24, 18 - s.t % 6, 2, 2);
        } else if (act == 7) {
            // a pond, a rod and a fish that jumps out
            float u = s.px;
            Sprite.oval(c, p, 0xff38bdf8, 0, 28 * u, 14 * u, 34 * u);
            p.setColor(0xff8a5a2b);
            p.setStrokeWidth(u);
            c.drawLine(12 * u, 25 * u, 3 * u, 16 * u, p);
            p.setColor(0xfff1f5f9);
            p.setStrokeWidth(u * 0.3f);
            c.drawLine(3 * u, 16 * u, 3 * u, 30 * u, p);
            int left = s.actUntil - s.t;
            if (left < 50) {
                int jump = (int) (Math.abs(Math.sin(left * 0.3)) * 8);
                Sprite.oval(c, p, 0xfffb923c, u, (26 - jump) * u, 6 * u, (29 - jump) * u);
                box(c, 0xfffb923c, 6, 26 - jump, 1, 3);
            } else {
                box(c, 0xffef4444, 2, 30 + s.t / 5 % 2, 2, 2);
            }
        } else if (act == 8) {
            box(c, 0xff2e8b57, 21, 21, 1, 8);
            box(c, 0xffff5c8a, 19, 18, 5, 3);
            box(c, 0xffff5c8a, 20, 17, 3, 5);
            box(c, 0xffffd23f, 21, 19, 1, 1);
        } else if (act == 4) {
            // the plate slides in, then the food gets smaller with every bite
            int gone = 150 - (s.actUntil - s.t);
            int slide = Math.max(0, 20 - gone * 2);
            int left = Math.max(0, 8 - Math.max(0, gone - 20) / 15);
            box(c, 0xff8a5a2b, 6 + slide, 30, 16, 1);
            box(c, 0xffeeeeee, 9 + slide, 28, 10, 2);
            box(c, 0xffd9a441, 10 + slide, 26, left, 2);
            box(c, 0xffb71c1c, 10 + slide, 25, left / 2, 1);
            if (gone > 20 && left > 0 && s.t % 8 < 4) {
                box(c, 0xffd9a441, 13, 20, 2, 2);
                box(c, 0xfff2c7a0, 15, 21, 2, 3);
            }
        } else if (act == 5) {
            box(c, 0xff8d5a2b, 9, 23, 8, 7);
            box(c, 0xff2b1a10, 12, 25, 2, 2);
            box(c, 0xff8d5a2b, 17, 22, 7, 2);
            box(c, 0xff3d4a73, 3 + beat, 14 - beat * 2, 2, 2);
        }
    }

    /** Window (day or night) behind, desk and book in front. */
    void room(Canvas c, boolean front) {
        if (front) {
            box(c, 0xff8a5a2b, 1, 27, 26, 2);
            box(c, 0xff6b421c, 3, 29, 2, 5);
            box(c, 0xff6b421c, 23, 29, 2, 5);
            box(c, 0xffffffff, 9, 25, 10, 2);
            box(c, 0xff2f6fed, 13, 25, 1, 2);
        } else {
            int h = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
            boolean day = h >= 6 && h < 18;
            box(c, 0xff6b421c, 0, 9, 9, 10);
            box(c, day ? 0xff8fd3ff : 0xff16213e, 1, 10, 7, 8);
            box(c, day ? 0xffffd23f : 0xfff4f4f4, 5, 11, 2, 2);
        }
    }

    static String day(int back) {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.add(java.util.Calendar.DAY_OF_YEAR, -back);
        return "m" + c.get(java.util.Calendar.YEAR) + "_" + c.get(java.util.Calendar.DAY_OF_YEAR);
    }

    static void addMinutes(SharedPreferences pr, long m) {
        pr.edit().putLong(day(0), pr.getLong(day(0), 0) + m).apply();
    }

    static String report(SharedPreferences pr) {
        long week = 0;
        for (int i = 0; i < 7; i++) week += pr.getLong(day(i), 0);
        return "النهارده " + pr.getLong(day(0), 0) + " د، الأسبوع " + week + " د";
    }
}
