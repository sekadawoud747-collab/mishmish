package com.beit.roommate;

import java.util.Calendar;
import java.util.TimeZone;

/** Offline prayer times using the Egyptian General Authority angles (Fajr 19.5, Isha 17.5). */
final class Prayer {
    static final String[] CITIES = {"المنوفية", "القاهرة", "الإسكندرية", "المنصورة", "طنطا", "بورسعيد", "أسيوط", "أسوان", "إيقاف"};
    static final double[][] POS = {{30.55, 31.01}, {30.04, 31.24}, {31.20, 29.92}, {31.04, 31.38}, {30.79, 31.00}, {31.27, 32.30}, {27.18, 31.18}, {24.09, 32.90}};
    static final String[] NAMES = {"الفجر", "الظهر", "العصر", "المغرب", "العشاء"};

    /** Today's five times as minutes after midnight, in the phone's time zone. */
    static int[] today(int city, long now) {
        double offset = TimeZone.getDefault().getOffset(now);
        double d = Math.floor((now + offset) / 86400000.0) - 10957;
        double g = Math.toRadians(357.529 + 0.98560028 * d);
        double q = 280.459 + 0.98564736 * d;
        double l = Math.toRadians(q + 1.915 * Math.sin(g) + 0.020 * Math.sin(2 * g));
        double e = Math.toRadians(23.439 - 0.00000036 * d);
        double decl = Math.asin(Math.sin(e) * Math.sin(l));
        double ra = Math.toDegrees(Math.atan2(Math.cos(e) * Math.sin(l), Math.cos(l))) / 15;
        double eqt = ((q / 15 - ra) % 24 + 36) % 24 - 12;
        double lat = Math.toRadians(POS[city][0]);
        double noon = 12 + offset / 3600000.0 - POS[city][1] / 15 - eqt;
        double asr = -Math.atan(1 / (1 + Math.tan(Math.abs(lat - decl))));
        double[] h = {noon - arc(19.5, lat, decl), noon, noon + arc(Math.toDegrees(asr), lat, decl),
                noon + arc(0.833, lat, decl), noon + arc(17.5, lat, decl)};
        int[] m = new int[5];
        for (int i = 0; i < 5; i++) m[i] = (int) Math.round(h[i] * 60);
        return m;
    }

    static double arc(double angle, double lat, double decl) {
        double x = (-Math.sin(Math.toRadians(angle)) - Math.sin(lat) * Math.sin(decl)) / (Math.cos(lat) * Math.cos(decl));
        return Math.toDegrees(Math.acos(x)) / 15;
    }

    static int minuteNow() {
        Calendar c = Calendar.getInstance();
        return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
    }

    static String list(int city) {
        if (city >= POS.length) return "تنبيه الصلاة مقفول";
        int[] m = today(city, System.currentTimeMillis());
        StringBuilder s = new StringBuilder(CITIES[city]);
        for (int i = 0; i < 5; i++) s.append(String.format(java.util.Locale.US, "\n%s %d:%02d", NAMES[i], m[i] / 60, m[i] % 60));
        return s.toString();
    }
}
