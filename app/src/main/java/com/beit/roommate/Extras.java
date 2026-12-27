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
                int u = s.px, tail = s.t / 4 % 2;
                box(c, 0xffe8953a, u, 4, 9, 5);
                box(c, 0xffe8953a, 7, 1, 6, 5);
                box(c, 0xffe8953a, 7, 0, 2, 1);
                box(c, 0xffe8953a, 11, 0, 2, 1);
                box(c, 0xff1b1010, 8, 3, 1, 1);
                box(c, 0xff1b1010, 11, 3, 1, 1);
                box(c, 0xffe8953a, 0, 2 + tail, 1, 4);
                box(c, 0xffe8953a, 2 + tail, 9, 1, 2);
                box(c, 0xffe8953a, 8 - tail, 9, 1, 2);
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
