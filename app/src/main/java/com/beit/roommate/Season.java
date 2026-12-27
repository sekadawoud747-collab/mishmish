package com.beit.roommate;

import android.icu.util.IslamicCalendar;
import java.util.Calendar;

/** Ramadan, the two Eids and Egypt's fixed national holidays. */
final class Season {
    static final int NONE = 0, RAMADAN = 1, FITR = 2, ADHA = 3, NATIONAL = 4;
    static final String[][] LINES = {{},
        {"رمضان كريم", "صوم مقبول وإفطار شهي", "متنساش السحور، فيه بركة", "اللهم إنك عفو تحب العفو فاعف عني", "فين القطايف؟", "المغرب قرب، جهز التمر", "ختمت قد إيه من القرآن؟", "وحوي يا وحوي"},
        {"عيد فطر سعيد", "كل سنة وأنت طيب", "فين الكحك؟", "العيدية يا جماعة", "تقبل الله منا ومنكم"},
        {"عيد أضحى مبارك", "كل سنة وأنت طيب", "الخروف ده صاحبي الجديد", "ماء.. ماء.. الخروف بيسلم عليك", "فين الفتة؟"},
        {"كل سنة ومصر بخير", "إجازة سعيدة", "تحيا مصر"}};

    static int now() {
        IslamicCalendar h = new IslamicCalendar();
        h.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
        h.setTimeInMillis(System.currentTimeMillis());
        int m = h.get(IslamicCalendar.MONTH), d = h.get(IslamicCalendar.DAY_OF_MONTH);
        if (m == 8) return RAMADAN;
        if (m == 9 && d <= 3) return FITR;
        if (m == 11 && d >= 10 && d <= 13) return ADHA;
        Calendar c = Calendar.getInstance();
        int key = (c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH);
        for (int k : new int[]{107, 125, 425, 501, 630, 723, 1006}) if (k == key) return NATIONAL;
        return NONE;
    }
}
