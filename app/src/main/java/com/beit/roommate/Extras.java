package com.beit.roommate;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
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

    void tick() {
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
        cat.invalidate();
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
        s.wm.removeView(cat);
    }

    /** What the character holds while doing something on its own. */
    void prop(Canvas c, int act) {
        int beat = s.t / 3 % 3;
        if (act == 0) {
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
        } else if (act == 3 && s.t / 50 % 3 == 1) {
            box(c, 0xff1b1b1b, 3, 32, 22, 2);
            for (int k = 0; k < 6; k++) box(c, 0xff9ca3af, 4 + (k * 4 + 24 - s.t % 4) % 20, 32, 2, 1);
            box(c, 0xff6b7280, 24, 20, 1, 12);
            box(c, 0xff22c55e, 22, 19, 5, 2);
        } else if (act == 3 && s.t / 50 % 3 == 2) {
            int hit = s.t / 3 % 2 * 2;
            box(c, 0xff6b7280, 23 + hit, 6, 1, 12);
            box(c, 0xffb91c1c, 21 + hit, 18, 5, 11);
            box(c, 0xffef4444, 17 + hit, 22, 4, 3);
        } else if (act == 3) {
            int up = s.t / 4 % 2 * 5;
            box(c, 0xff455a64, 2, 24 - up, 24, 1);
            box(c, 0xff1b1b1b, 1, 22 - up, 3, 5);
            box(c, 0xff1b1b1b, 24, 22 - up, 3, 5);
        } else if (act == 4) {
            box(c, 0xffeeeeee, 9, 26, 10, 3);
            box(c, 0xffd9a441, 10, 24, 8, 2);
            box(c, 0xffb71c1c, 13, 23, 2, 1);
        } else {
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
