package com.beit.roommate;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.media.AudioManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes2.dex */
public class PetService extends Service {
    Bed bed;
    int cool;
    int danceUntil;
    boolean drag;
    View fx;
    int gx;
    int gy;
    int hits;
    boolean hot;
    int koUntil;
    int lastHit;
    WindowManager.LayoutParams lp;
    boolean music;
    View pet;
    Friend friend;
    WindowManager.LayoutParams flp;
    long study;
    Extras extras;
    long lastTouch = System.currentTimeMillis();
    long brk;
    int askUntil;
    int act;
    int actUntil;
    int nextAct = 300;
    int nextJoke = 900;
    int nextDance = 600;
    int nextZikr = 150;
    int zikr;
    int nextAsk = 450;
    int nextRiddle = 1200;
    int answerAt;
    String answer;

    boolean quiet() {
        return prefs().getBoolean("quiet", false);
    }

    int next(String key) {
        int n = prefs().getInt(key, 0);
        prefs().edit().putInt(key, n + 1).apply();
        return n;
    }
    static final String[] TASBEEH = {"سبحان الله", "الحمد لله", "لا إله إلا الله", "الله أكبر", "صلي على النبي", "استغفر الله العظيم"};
    int prayUntil;
    int season;
    int plugged = -1;
    long sleptDay;

    /** Sentences in order; every fourth one is from the season, every third from the person's own list. */
    String nextLine() {
        int n = prefs().getInt("line", 0);
        prefs().edit().putInt("line", n + 1).apply();
        String mine = prefs().getString("mine", "");
        if (!mine.isEmpty() && n % 3 == 0) {
            String[] m = mine.split("\n");
            return m[n / 3 % m.length];
        }
        if (season != Season.NONE && n % 4 == 1) return Season.LINES[season][n / 4 % Season.LINES[season].length];
        return CHAT[n % CHAT.length];
    }

    void daily() {
        if (t % 600 == 20) season = Season.now();
        if (quiet()) return;
        if (t % 50 == 0) {
            Intent b = registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED"));
            int now = b != null && b.getIntExtra("plugged", 0) != 0 ? 1 : 0;
            if (plugged == 0 && now == 1) {
                say("يا سلام، شحن!", 40);
                danceUntil = t + 50;
            }
            plugged = now;
        }
        java.util.Calendar c = java.util.Calendar.getInstance();
        long day = c.get(java.util.Calendar.DAY_OF_YEAR);
        if (c.get(java.util.Calendar.HOUR_OF_DAY) < 5 && day != sleptDay && System.currentTimeMillis() - lastTouch > 600000L) {
            sleptDay = day;
            say("تصبح على خير", 40);
            sleep = true;
        }
    }
    static final String[] AZKAR = {"سبحان الله", "الحمد لله", "لا إله إلا الله", "الله أكبر", "استغفر الله", "لا حول ولا قوة إلا بالله",
            "سبحان الله وبحمده، سبحان الله العظيم", "اللهم صل وسلم على سيدنا محمد", "حسبي الله ونعم الوكيل", "رب اشرح لي صدري", "رب زدني علما", "اللهم إنك عفو تحب العفو فاعف عني"};
    static final String[] JOKES = {"بخيل وقع من البلكونة، قفل النور وهو نازل", "مدرس رياضة خلف ولدين، سماهم س و ص",
            "واحد بيسأل صاحبه: الساعة كام؟ قال له: لسه ماشترتهاش", "بخيل عزم صاحبه على شاي، قال له: هات السكر معاك",
            "مرة واحد نام على ودنه، صحي لقاها بتشتكي"};
    static final String[] ACTS = {"هقرا شوية", "وقت الشاي", "تعالى يا قطة", "رايح الجيم", "ناكل لقمة", "هدندن شوية"};

    void startAct(int which) {
        act = which;
        actUntil = t + 150;
        sleep = false;
        say(ACTS[which], 40);
    }
    int angryUntil;
    int heartUntil;
    android.speech.tts.TextToSpeech tts;

    void speak(String text) {
        if (prefs().getBoolean("mute", false)) return;
        if (quiet() && !text.startsWith("أذان") && !text.startsWith("افتكر")) return;
        if (tts == null) {
            tts = new android.speech.tts.TextToSpeech(this, status -> {
                if (status != 0) return;
                tts.setLanguage(new java.util.Locale("ar"));
                tts.setPitch(1.4f);
                tts.setAudioAttributes(new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION).build());
                tts.speak(text, 0, null, "pet");
            });
        } else {
            tts.speak(text, 0, null, "pet");
        }
    }
    int sceneUntil;
    int scene;
    int hour = -1;
    boolean sad;
    long lastWater = System.currentTimeMillis();
    static final String[] CHAT = {"عامل إيه النهارده؟", "احكيلي، أنا سامعك", "اشربت مية؟", "وحشتني والله", "قوم فك رجلك شوية", "أنت قدها", "ناكل إيه؟", "تيجي نرقص؟",
        "منور الدنيا", "ضحكتك حلوة على فكرة", "خد نفس عميق", "افرد ضهرك يا بطل", "ريح عينك شوية", "يومك عامل إزاي؟",
        "أنا في ضهرك", "خطوة خطوة وهتوصل", "ما تضغطش على نفسك", "فخور بيك", "كلمت حد بتحبه النهارده؟", "شغل أغنية ونرقص",
        "نفسي في كشري", "القطة دي بتغيظني", "تعالى نرتب يومنا", "سيب الموبايل شوية", "إنت جدع والله", "لو تعبت ارتاح وكمل",
        "عملت إيه حلو النهارده؟", "أنا زهقان، كلمني", "كوباية مية وتبقى فل", "اللي فات مات، ركز في الجاي", "يلا بينا نخلص اللي ورانا", "بحب القعدة معاك",
        "الحمد لله على كل حال", "صلي على النبي", "سبحان الله وبحمده", "استغفر الله العظيم", "لا حول ولا قوة إلا بالله", "ربنا يوفقك", "ربنا يريح بالك", "يومك كله خير", "المنوفية منورة", "أجدع ناس أهل المنوفية", "فين الشاي؟", "كوباية شاي بالنعناع دلوقتي", "نفسي في محشي", "الملوخية لا يعلى عليها", "طعمية سخنة على الصبح", "مين قال فسيخ؟", "أنا جنبك أهو", "مفيش حاجة صعبة على ربنا", "الصبر حلو", "اللي جاي أحلى", "كل تعب وله آخر", "النجاح محتاج نفس طويل", "صفحة ورا صفحة والكتاب يخلص", "ابدأ بالسهل الأول", "راحة صغيرة مش عيب", "النوم بدري نعمة", "المية يا جماعة", "الضحكة دي ليها وحشة", "مين زعلك وأنا أزعله؟", "سرك في بير", "احكي لي حكاية", "أنا بحب الرغي", "تعرف إني شاطر في الرقص؟", "التنورة دي فن", "القطة دي دلوعة", "القطة أكلت الأكل بتاعي", "صاحبي ده مجنون رسمي", "السرير بينادي عليا", "خمسة كمان وأصحى", "الدنيا حر ولا أنا؟", "الشتا عايز بطانية", "ريحة المطر تجنن", "نفسي أشوف البحر", "يلا رحلة يوم الجمعة", "الجمعة دي عيلة وأكل", "كلم ماما وقول لها وحشتيني", "بر الوالدين بركة", "الصاحب الجدع كنز", "ابتسم، الابتسامة صدقة", "كلمة حلوة تفرق", "ما تقارنش نفسك بحد", "إنت مميز بطريقتك", "الغلط بيعلم", "جرب تاني، مش عيب", "كله هيعدي", "قلبي معاك", "أنا مبسوط إني هنا", "شكلك قمر النهارده", "الشاشة دي ملعبي", "ماتقفلنيش، لسه بدري", "أنا مش بتاع مشاكل بس بحب الخناق", "هات حضن", "لو زهقت احدف الكورة", "غير لي لون اللبس", "اللبس الجديد هياكل منك حتة", "عامل دماغ رايقة", "روق وابتسم", "الدنيا أبسط من كده", "أحلى حاجة راحة البال", "متنساش أذكارك", "ركعتين يريحوا القلب", "اقرأ صفحة قرآن", "خليك فاكر إنك قدها", "يا رب يسرها", "بكرة أحلى"};
    int px;
    int sayUntil;
    int sh;
    int shootAt;
    int shootUntil;
    boolean sleep;
    int sw;
    int t;
    WindowManager wm;
    final Handler h = new Handler(Looper.getMainLooper());
    final Paint paint = new Paint();
    final ArrayList<float[]> bullets = new ArrayList<>();
    final ArrayList<float[]> holes = new ArrayList<>();
    String say = "";
    final Runnable loop = new Runnable() { // from class: com.beit.roommate.PetService.4
        @Override // java.lang.Runnable
        public void run() {
            PetService.this.t++;
            if (PetService.this.t % 10 == 1) {
                PetService.this.measure();
                PetService.this.music = ((AudioManager) PetService.this.getSystemService(AudioManager.class)).isMusicActive() && (PetService.this.tts == null || !PetService.this.tts.isSpeaking());
                Intent b = PetService.this.registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED"));
                PetService.this.hot = b != null && b.getIntExtra("temperature", 0) > 390;
            }
            if (PetService.this.shootAt > 0 && PetService.this.t >= PetService.this.shootAt) {
                PetService.this.shootAt = 0;
                PetService.this.startShooting();
            }
            PetService.this.checkStudy();
            PetService.this.care();
            PetService.this.daily();
            boolean busy = PetService.this.quiet() || PetService.this.t < PetService.this.prayUntil || PetService.this.t < PetService.this.actUntil || PetService.this.sad || (PetService.this.t < PetService.this.sceneUntil && PetService.this.scene < 2) || PetService.this.study != 0 || PetService.this.sleep || PetService.this.drag || PetService.this.t < PetService.this.koUntil || PetService.this.t < PetService.this.shootUntil || PetService.this.shootAt > 0;
            if (!busy && PetService.this.t > PetService.this.sayUntil && !PetService.this.prefs().getBoolean("quiet", false) && Math.random() < 0.006d) {
                String who = PetService.this.prefs().getString("name", "");
                PetService.this.talk(PetService.this.nextLine() + (who.isEmpty() || Math.random() < 0.5 ? "" : " يا " + who));
            }
            if (!busy && !PetService.this.music && PetService.this.t > PetService.this.danceUntil) {
                if (Math.random() < 0.002d) {
                    PetService.this.danceUntil = PetService.this.t + 50;
                    PetService.this.talk("يلا نرقص");
                }
                if (Math.random() < 8.0E-4d) {
                    PetService.this.prefs().edit().putInt("fit", (PetService.this.prefs().getInt("fit", 0) + 1) % Sprite.SHIRTS.length).apply();
                    PetService.this.talk("إيه رأيك في اللبس ده؟");
                }
                int dx = PetService.this.gx - PetService.this.lp.x;
                int dy = PetService.this.gy - PetService.this.lp.y;
                int step = PetService.this.px * 2;
                if (Math.abs(dx) > step || Math.abs(dy) > step) {
                    PetService.this.lp.x += Math.max(-step, Math.min(step, dx));
                    PetService.this.lp.y += Math.max(-step, Math.min(step, dy));
                    PetService.this.wm.updateViewLayout(PetService.this.pet, PetService.this.lp);
                } else if (Math.random() < 0.03d) {
                    PetService.this.gx = (int) (Math.random() * Math.max(1, PetService.this.sw - (PetService.this.px * 28)));
                    PetService.this.gy = (int) (Math.random() * Math.max(1, PetService.this.sh - (PetService.this.px * 50)));
                }
            }
            if (PetService.this.sleep && !PetService.this.drag) {
                PetService.this.bed.bring(PetService.this.lp, PetService.this.pet);
            }
            if (PetService.this.fx != null) {
                PetService.this.updateShots();
            }
            PetService.this.pet.invalidate();
            PetService.this.updateFriend();
            PetService.this.extras.tick();
            PetService.this.h.postDelayed(this, 100L);
        }
    };

    @Override // android.app.Service
    public IBinder onBind(Intent i) {
        return null;
    }

    @Override // android.app.Service
    public int onStartCommand(Intent i, int f, int id) {
        return 1;
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        NotificationManager nm = (NotificationManager) getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("pet", "صاحبي", 2));
        startForeground(1, new Notification.Builder(this, "pet").setSmallIcon(android.R.drawable.star_on).setContentTitle("صاحبك صاحي").setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, (Class<?>) MainActivity.class), 67108864)).build());
        this.wm = (WindowManager) getSystemService(WindowManager.class);
        float[] sizes = {1.7f, 2.3f, 3.0f};
        this.px = Math.max(3, Math.round(getResources().getDisplayMetrics().density * sizes[prefs().getInt("size", 1)]));
        this.pet = new View(this) { // from class: com.beit.roommate.PetService.1
            @Override // android.view.View
            protected void onDraw(Canvas c) {
                PetService.this.drawPet(c);
            }
        };
        this.lp = new WindowManager.LayoutParams(this.px * 28, this.px * 34, 2038, 8, -3);
        this.lp.gravity = 51;
        measure();
        WindowManager.LayoutParams layoutParams = this.lp;
        int i = this.sh / 2;
        this.gy = i;
        layoutParams.y = i;
        this.pet.setOnTouchListener(new View.OnTouchListener() { // from class: com.beit.roommate.PetService.2
            long down;
            int ox;
            int oy;
            float sx;
            float sy;
            boolean head;
            float last;
            float stroke;

            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent e) {
                int a = e.getAction();
                if (a == 0) {
                    PetService.this.lastTouch = System.currentTimeMillis();
                    this.sx = e.getRawX();
                    this.sy = e.getRawY();
                    this.ox = PetService.this.lp.x;
                    this.oy = PetService.this.lp.y;
                    this.down = e.getEventTime();
                    PetService.this.drag = true;
                    this.head = e.getY() > PetService.this.px * 10 && e.getY() < PetService.this.px * 19;
                    this.last = e.getRawX();
                    this.stroke = 0;
                } else if (a == 2 && this.head) {
                    this.stroke += Math.abs(e.getRawX() - this.last);
                    this.last = e.getRawX();
                    if (this.stroke > PetService.this.px * 30 && PetService.this.t >= PetService.this.heartUntil) {
                        PetService.this.heartUntil = PetService.this.t + 30;
                        PetService.this.talk(Talk.THANKS[(int) (Math.random() * Talk.THANKS.length)]);
                    }
                } else if (a == 2) {
                    PetService.this.lp.x = this.ox + ((int) (e.getRawX() - this.sx));
                    PetService.this.lp.y = this.oy + ((int) (e.getRawY() - this.sy));
                    PetService.this.wm.updateViewLayout(PetService.this.pet, PetService.this.lp);
                } else {
                    PetService.this.drag = false;
                    if (this.head && this.stroke > PetService.this.px * 8) return true;
                    PetService.this.gx = PetService.this.lp.x;
                    PetService.this.gy = PetService.this.lp.y;
                    if (Math.hypot(e.getRawX() - this.sx, e.getRawY() - this.sy) >= PetService.this.px * 4) {
                        boolean onBed = Math.abs(PetService.this.lp.x - PetService.this.bed.lp.x) < PetService.this.px * 14
                                && Math.abs(PetService.this.lp.y - (PetService.this.bed.lp.y - PetService.this.px * 18)) < PetService.this.px * 14;
                        if (onBed != PetService.this.sleep && PetService.this.study == 0) {
                            PetService.this.sleep = onBed;
                            PetService.this.talk(onBed ? "تصبح على خير" : "صحيت أهو");
                        }
                    }
                    if (a == 1 && Math.hypot(e.getRawX() - this.sx, e.getRawY() - this.sy) < PetService.this.px * 4) {
                        if (PetService.this.t < PetService.this.askUntil) {
                            PetService.this.askUntil = 0;
                            PetService.this.prefs().edit().putLong("studyEnd", System.currentTimeMillis() + 25 * 60000L).apply();
                        } else if (PetService.this.study != 0) {
                            PetService.this.stopStudy();
                        } else if (e.getEventTime() - this.down > 600) {
                            PetService.this.sleep = !PetService.this.sleep;
                            PetService.this.talk(PetService.this.sleep ? "تصبح على خير" : "صباح الفل");
                        } else {
                            PetService.this.punch();
                        }
                    }
                }
                return true;
            }
        });
        this.bed = new Bed(this, this.wm, this.px, new Runnable() { // from class: com.beit.roommate.PetService$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                PetService.this.lambda$onCreate$0();
            }
        });
        this.wm.addView(this.pet, this.lp);
        this.extras = new Extras(this);
        this.h.post(this.loop);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$0() {
        this.sleep = !this.sleep;
    }

    SharedPreferences prefs() {
        return getSharedPreferences("pet", 0);
    }

    void talk(String s) {
        this.say = Fem.of(s);
        speak(this.say);
        this.sayUntil = this.t + 20;
    }

    void checkStudy() {
        long end = prefs().getLong("studyEnd", 0);
        long now = System.currentTimeMillis();
        if (study != 0 && end != study) {
            stopStudy();
        } else if (study == 0 && end > now) {
            study = end;
            brk = 0;
            askUntil = 0;
            sleep = false;
            danceUntil = 0;
            talk("يلا نذاكر، أنا معاك");
        } else if (study != 0 && now >= study) {
            study = 0;
            prefs().edit().putLong("studyEnd", 0).apply();
            Extras.addMinutes(prefs(), 25);
            int points = prefs().getInt("points", 0) + 1;
            prefs().edit().putInt("points", points).apply();
            brk = now + 5 * 60000L;
            danceUntil = t + 3000;
            say(Extras.report(prefs()), 60);
        }
        if (study != 0 && t >= sayUntil) {
            say = "فاضل " + ((study - now) / 60000 + 1) + " دقيقة";
            sayUntil = t + 1;
        }
    }

    void say(String s, int ticks) {
        say = Fem.of(s);
        if (ticks > 1) speak(say);
        sayUntil = t + ticks;
    }

    void care() {
        long now = System.currentTimeMillis();
        int city = prefs().getInt("city", 0);
        if (city < Prayer.POS.length && t % 100 == 5) {
            int[] times = Prayer.today(city, now);
            int minute = Prayer.minuteNow();
            for (int i = 0; i < 5; i++) {
                String key = Extras.day(0) + "_" + i;
                if (minute >= times[i] && minute < times[i] + 5 && !key.equals(prefs().getString("prayed", ""))) {
                    prefs().edit().putString("prayed", key).apply();
                    danceUntil = 0;
                    say("أذان " + Prayer.NAMES[i] + "، قوم صلي", 150);
                    prayUntil = t + 400;
                    sceneUntil = actUntil = 0;
                    sleep = false;
                }
            }
        }
        if (brk != 0 && now >= brk) {
            brk = 0;
            danceUntil = 0;
            askUntil = t + 200;
        }
        if (t < askUntil) say("نكمل؟ دوس عليا", 1);
        if (study != 0 || sleep) {
            sad = false;
            return;
        }
        long fed = prefs().getLong("fed", 0);
        if (fed == 0) {
            prefs().edit().putLong("fed", now).apply();
            fed = now;
        }
        sad = false;
        long remindAt = prefs().getLong("remindAt", 0);
        if (remindAt != 0 && now >= remindAt) {
            prefs().edit().putLong("remindAt", 0).apply();
            say("افتكر: " + prefs().getString("remind", ""), 150);
        }
        if (prefs().getBoolean("doit", false)) {
            prefs().edit().putBoolean("doit", false).apply();
            startAct((act + 1) % ACTS.length);
            return;
        }
        java.util.Calendar date = java.util.Calendar.getInstance();
        String today = date.get(java.util.Calendar.DAY_OF_MONTH) + "/" + (date.get(java.util.Calendar.MONTH) + 1);
        if (today.equals(prefs().getString("bday", "")) && t % 900 == 30) {
            say("كل سنة وأنت طيب، عيد ميلاد سعيد ♥", 60);
            danceUntil = t + 150;
            heartUntil = t + 60;
            return;
        }
        String news = prefs().getString("news", "");
        if (!news.isEmpty()) {
            prefs().edit().putString("news", "").apply();
            say(news, 50);
            danceUntil = t + 50;
            return;
        }
        if (prefs().getBoolean("joke", false)) {
            prefs().edit().putBoolean("joke", false).apply();
            say(Talk.JOKES[next("joke_n") % Talk.JOKES.length], 70);
            return;
        }
        if (quiet()) {
            sceneUntil = actUntil = danceUntil = answerAt = 0;
            return;
        }
        if (answerAt != 0 && t >= answerAt) {
            answerAt = 0;
            say("الإجابة: " + answer, 60);
            return;
        }
        if (answerAt != 0 || t < sayUntil) return;
        if (t >= nextRiddle) {
            nextRiddle = t + 2200;
            String[] r = Talk.RIDDLES[next("riddle_n") % Talk.RIDDLES.length];
            answer = r[1];
            answerAt = t + 150;
            say("فزورة: " + r[0], 140);
            return;
        }
        if (t >= nextAsk) {
            nextAsk = t + 550;
            say(Talk.ASK[next("ask_n") % Talk.ASK.length], 50);
            return;
        }
        if (t % 3000 == 1500) {
            say(AZKAR[(int) (Math.random() * AZKAR.length)], 60);
            return;
        }
        if (t % 12000 == 11900) {
            say("ريح عينك: بص بعيد 20 ثانية", 80);
            return;
        }
        boolean free = t > actUntil && t > sceneUntil && t > danceUntil && t >= prayUntil;
        if (free && t >= nextZikr) {
            nextZikr = t + 900;
            say(TASBEEH[zikr++ % TASBEEH.length], 50);
            return;
        }
        boolean calm = !prefs().getBoolean("quiet", false);
        if (free && calm && t >= nextJoke) {
            nextJoke = t + 1800;
            say(Talk.JOKES[next("joke_n") % Talk.JOKES.length], 70);
            return;
        }
        if (free && calm && t >= nextDance) {
            nextDance = t + 1200;
            danceUntil = t + 240;
            say("يلا نرقص!", 30);
            return;
        }
        if (free && calm && t >= nextAct) {
            nextAct = t + 500;
            // food and gym come round every other time
            int[] order = {4, 3, 0, 4, 3, 2, 1, 5};
            int n = prefs().getInt("turn", 0);
            prefs().edit().putInt("turn", n + 1).apply();
            startAct(order[n % order.length]);
            return;
        }
        int hr = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        if (t % 1200 == 600 && ((hr >= 6 && hr < 10) || (hr >= 16 && hr < 19))) {
            say(hr < 10 ? "متنساش أذكار الصباح" : "متنساش أذكار المسا", 60);
            return;
        }
        if (now - lastTouch > 3 * 3600000L && t % 900 == 450) {
            say("وحشتني.. دوس عليا", 50);
            return;
        }
        if (prefs().getLong(Extras.day(0), 0) >= 25 && t % 900 == 100) {
            say("أنا فرحان بيك النهارده!", 50);
            danceUntil = t + 60;
            return;
        }
        boolean quiet = prefs().getBoolean("quiet", false);
        int h24 = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        if (h24 != hour) {
            hour = h24;
            say(h24 < 5 ? "يلا ننام بقى" : h24 < 12 ? "صباح الخير" : h24 < 18 ? "نهارك سعيد" : "مساء الفل", 40);
        } else if (prefs().getBoolean("water", true) && now - lastWater > 3600000L) {
            lastWater = now;
            say("اشرب مية يا صاحبي", 60);
        } else if (t % 600 == 300) {
            Intent b = registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED"));
            if (b != null && b.getIntExtra("plugged", 0) == 0 && b.getIntExtra("level", 100) * 100 / b.getIntExtra("scale", 100) <= 20) {
                say("اشحني، البطارية خلصانة", 50);
            }
        } else if (sad && t % 300 == 0) {
            say("جعان.. أكلني من التطبيق", 50);
        } else if (!quiet && !sad && t > danceUntil && t > sceneUntil && Math.random() < 0.004d) {
            scene = (int) (Math.random() * 4);
            sceneUntil = t + 200;
            say(new String[]{"تعالى نلعب كورة", "كوبايتين شاي وظبطنا", "صاحبي بيلعب مع القطة", "صاحبي بيقرا، هدوء"}[scene], 40);
        }
    }

    void stopStudy() {
        Extras.addMinutes(prefs(), Math.max(0, 25 - (study - System.currentTimeMillis()) / 60000 - 1));
        study = 0;
        prefs().edit().putLong("studyEnd", 0).apply();
        talk("وقفنا، تعالى نتكلم");
    }

    void updateFriend() {
        boolean dancing = !sleep && !drag && study == 0 && t >= koUntil && (music || t < danceUntil) && !quiet();
        boolean playing = !sleep && !drag && study == 0 && t < sceneUntil;
        if (!dancing && !playing) {
            if (friend != null) {
                wm.removeView(friend);
                friend = null;
            }
            return;
        }
        boolean add = friend == null;
        if (add) {
            friend = new Friend(this, px);
            flp = new WindowManager.LayoutParams(px * 28, px * 34, 2038, 24, -3);
            flp.gravity = 51;
        }
        flp.x = lp.x + px * 48 <= sw ? lp.x + px * 20 : lp.x - px * 20;
        flp.y = lp.y;
        if (!dancing && scene >= 2) {
            flp.x = 0;
            flp.y = sh - px * 55;
        }
        friend.t = t;
        friend.scene = dancing ? -1 : scene;
        friend.styles = prefs().getInt("points", 0) >= 3 ? 4 : 3;
        if (add) wm.addView(friend, flp); else wm.updateViewLayout(friend, flp);
        friend.invalidate();
    }

    void measure() {
        this.sw = getResources().getDisplayMetrics().widthPixels;
        this.sh = getResources().getDisplayMetrics().heightPixels;
    }

    void punch() {
        this.sleep = false;
        this.hits = this.t - this.lastHit < 20 ? 1 + this.hits : 1;
        this.lastHit = this.t;
        if (this.hits > 5) {
            this.hits = 0;
            this.koUntil = this.t + 30;
            talk("آه يا دماغي");
            return;
        }
        int mood = (int) (Math.random() * 4);
        if (mood == 3) {
            String[] love = {"وأنا بحبك برضه ♥", "اضرب براحتك، بحبك", "إيدك خفيفة زي قلبك", "زعلان منك.. بس بحبك", "عايز حضن مش ضرب"};
            heartUntil = t + 30;
            say(love[(int) (Math.random() * love.length)], 30);
            return;
        }
        if (mood == 0 && this.t > this.cool) {
            this.shootAt = this.t + 8;
            talk("طب استنى عليا!");
        } else {
            this.angryUntil = this.t + 30;
            String[] lines = mood == 1
                    ? new String[]{"هزعلك! إيدك دي", "بتضربني ليه يا عم؟!", "آخر مرة، سامع؟!", "إنت بتستقوى عليا؟!"}
                    : new String[]{"إنت عايز خناقة بقى؟", "تعالى لي راجل لراجل", "هو كده؟ ماشي!", "مش هسيبك النهارده"};
            say(lines[(int) (Math.random() * lines.length)], 30);
        }
    }

    void startShooting() {
        this.shootUntil = this.t + 25;
        this.cool = this.shootUntil + 30;
        talk("خد دي!");
        if (this.fx != null) {
            return;
        }
        this.fx = new View(this) { // from class: com.beit.roommate.PetService.3
            @Override // android.view.View
            protected void onDraw(Canvas c) {
                PetService.this.drawShots(c);
            }
        };
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(-1, -1, 2038, 280, -3);
        p.alpha = 0.8f;
        this.wm.addView(this.fx, p);
    }

    void updateShots() {
        if (this.t < this.shootUntil && this.t % 2 == 0) {
            int[] a = new int[2];
            int[] b = new int[2];
            this.pet.getLocationOnScreen(a);
            this.fx.getLocationOnScreen(b);
            this.bullets.add(new float[]{(a[0] - b[0]) + (this.px * 14), (a[1] - b[1]) + (this.px * 23), ((float) Math.random()) * this.sw, ((float) Math.random()) * this.sh, 0.0f});
        }
        for (int i = this.bullets.size() - 1; i >= 0; i--) {
            float[] s = this.bullets.get(i);
            s[4] = s[4] + 0.25f;
            if (s[4] >= 1.0f) {
                this.holes.add(new float[]{s[2], s[3], this.t});
                this.bullets.remove(i);
            }
        }
        for (int i2 = this.holes.size() - 1; i2 >= 0; i2--) {
            if (this.t - this.holes.get(i2)[2] > 30.0f) {
                this.holes.remove(i2);
            }
        }
        this.fx.invalidate();
        if (this.t < this.shootUntil || !this.bullets.isEmpty() || !this.holes.isEmpty()) {
            return;
        }
        this.wm.removeView(this.fx);
        this.fx = null;
    }

    void drawShots(Canvas c) {
        char c2;
        this.paint.setStrokeWidth(this.px / 2.0f);
        Iterator<float[]> it = this.bullets.iterator();
        while (true) {
            c2 = 1;
            if (!it.hasNext()) {
                break;
            }
            float[] s = it.next();
            this.paint.setColor(-11713);
            c.drawCircle(s[0] + ((s[2] - s[0]) * s[4]), s[1] + ((s[3] - s[1]) * s[4]), this.px, this.paint);
        }
        Iterator<float[]> it2 = this.holes.iterator();
        while (it2.hasNext()) {
            float[] o = it2.next();
            this.paint.setColor(-2236963);
            int i = 0;
            while (i < 8) {
                c.drawLine(o[0], o[c2], (((float) Math.cos(i * 0.8d)) * 9.0f * this.px) + o[0], o[c2] + (((float) Math.sin(i * 0.8d)) * 9.0f * this.px), this.paint);
                i++;
                it2 = it2;
                c2 = 1;
            }
            this.paint.setColor(-15658735);
            c.drawCircle(o[0], o[1], this.px * 2, this.paint);
            c2 = 1;
        }
    }

    void r(Canvas c, int color, int x, int y, int w, int hh) {
        this.paint.setColor(color);
        c.drawRect(this.px * x, this.px * y, (x + w) * this.px, (y + hh) * this.px, this.paint);
    }

    void drawPet(Canvas c) {
        int fit;
        Canvas canvas;
        int i;
        int fit2;
        int i2;
        Canvas canvas2 = c;
        int i3 = 0;
        Sprite.load(prefs());
        int fit3 = prefs().getInt("fit", 0);
        int f = (this.t / 3) % 2;
        boolean dance = !this.sleep && !quiet() && this.study == 0 && (this.music || this.t < this.danceUntil);
        boolean shoot = this.t < this.shootUntil;
        int i4 = -1;
        if (this.study != 0) {
            this.extras.room(c, false);
        }
        if (this.t < this.heartUntil) {
            this.paint.setColor(0xffff3b6b);
            this.paint.setTextAlign(Paint.Align.CENTER);
            this.paint.setTextSize(this.px * 4);
            for (int k = 0; k < 3; k++) c.drawText("♥", this.px * (5 + k * 9), this.px * (18 - (this.t + k * 3) % 9), this.paint);
        }
        if (!this.sleep) {
            if (this.t >= this.koUntil) {
                if (!dance) {
                    i = -1;
                    fit2 = fit3;
                    i2 = 0;
                } else {
                    int[] lights = {-45178, -14029, -12864909, -12936193};
                    int i5 = 0;
                    while (i5 < 4) {
                        r(c, lights[((this.t / 3) + i5) % 4], (i5 * 8) + 1, (((i5 + f) % 2) * 2) + 9, 2, 2);
                        i5++;
                        fit3 = fit3;
                        i3 = i3;
                        canvas2 = canvas2;
                        i4 = i4;
                    }
                    i = i4;
                    fit2 = fit3;
                    i2 = i3;
                }
                int x = (dance ? (f * 4) - 2 : i2) + 6;
                int y = 11 - (dance ? f : i2);
                boolean angry = this.t < this.angryUntil;
                c.save();
                float cx = this.px * (x + 8), cy = this.px * (y + 11);
                if (dance) {
                    int move = (this.t / 40) % 13;
                    float wave = (float) Math.sin(this.t * 0.7);
                    if (move == 1) c.scale((float) Math.cos(this.t * 0.6) < 0 ? -1 : 1, 1, cx, cy);
                    else if (move == 2) c.translate(0, -Math.abs(wave) * this.px * 6);
                    else if (move == 3) c.rotate(wave * 25, cx, this.px * (y + 22));
                    else if (move == 4) c.translate(wave * this.px * 6, 0);
                    else if (move == 5) c.rotate((this.t % 12) * 30, cx, cy);
                    else if (move == 6) c.scale(1 - wave * 0.15f, 1 + wave * 0.15f, cx, this.px * (y + 22));
                    else if (move == 7) c.skew(wave * 0.25f, 0);
                    else if (move == 8) { c.translate(wave * this.px * 4, -Math.abs(wave) * this.px * 4); c.rotate(wave * 20, cx, cy); }
                    else if (move == 9) c.scale(0.75f + Math.abs(wave) * 0.35f, 0.75f + Math.abs(wave) * 0.35f, cx, this.px * (y + 22));
                    else if (move == 10) c.translate((this.t / 3 % 4 - 1.5f) * this.px * 3, this.t % 2 * this.px);
                    else if (move == 11) c.scale(1, 0.7f + Math.abs(wave) * 0.3f, cx, this.px * (y + 22));
                    else if (move == 12) c.rotate(wave * 45, cx, cy);
                } else if (this.t < this.actUntil && this.act == 3) {
                    c.translate(0, -Math.abs((float) Math.sin(this.t * 0.6)) * this.px * 4);
                } else if (this.t < this.prayUntil) {
                    // standing, bowing, prostrating, sitting
                    float[] tall = {1f, 0.75f, 0.5f, 0.7f};
                    r(c, 0xff1f6f4a, x - 1, y + 20, 18, 3);
                    c.scale(1, tall[(this.t / 25) % 4], cx, this.px * (y + 21));
                } else if (angry) {
                    c.translate((this.t % 2 == 0 ? -1 : 1) * this.px, 0);
                }
                boolean walking = !dance && !this.drag && this.study == 0 && this.t >= this.prayUntil && this.t >= this.actUntil
                        && (Math.abs(this.gx - this.lp.x) > this.px * 2 || Math.abs(this.gy - this.lp.y) > this.px * 2);
                if (walking) {
                    float swing = (float) Math.sin(this.t * 1.3) * 30;
                    c.translate(0, -Math.abs(swing) / 30 * this.px);
                    c.rotate(this.gx > this.lp.x ? 4 : -4, cx, this.px * (y + 22));
                    for (int side = -1; side <= 1; side += 2) {
                        c.save();
                        float hx = cx + side * this.px * 2, hy = this.px * (y + 16);
                        c.rotate(side * swing, hx, hy);
                        android.graphics.Path leg = new android.graphics.Path();
                        leg.moveTo(hx - this.px * 1.5f, hy);
                        leg.lineTo(hx + this.px * 1.5f, hy);
                        leg.lineTo(hx + this.px * 2.8f, hy + this.px * 5);
                        leg.lineTo(hx - this.px * 2.8f, hy + this.px * 5);
                        leg.close();
                        this.paint.setColor(Sprite.PANTS[fit2 % Sprite.PANTS.length]);
                        c.drawPath(leg, this.paint);
                        this.paint.setColor(0xffffffff);
                        c.drawRect(hx - this.px * 2.6f, hy + this.px * 5, hx + this.px * 3, hy + this.px * 6.5f, this.paint);
                        c.restore();
                    }
                    c.clipRect(0, 0, this.px * 28, this.px * (y + (Sprite.girl ? 20 : 16)));
                }
                Sprite.draw(c, this.paint, this.px * x, this.px * y, this.px, fit2, (((Math.abs(this.gx - this.lp.x) > this.px * 2 || Math.abs(this.gy - this.lp.y) > this.px * 2) ? 1 : i2) != 0 || this.drag || dance) ? f : i2);
                c.restore();
                if (dance) {
                    Dance.draw(c, this.paint, this.px, x, y, this.t);
                }
                if (!dance && this.t < this.actUntil && this.study == 0) {
                    this.extras.prop(c, this.act);
                }
                if (this.season == Season.RAMADAN) {
                    r(c, 0xffc9a227, 2, 19, 1, 3);
                    r(c, 0xffc9a227, 0, 22, 5, 2);
                    r(c, this.t / 5 % 2 == 0 ? 0xffffe066 : 0xffffb703, 1, 24, 3, 6);
                    r(c, 0xffc9a227, 0, 30, 5, 2);
                } else if (this.season == Season.ADHA) {
                    r(c, 0xfff1ece2, 0, 26, 8, 5);
                    r(c, 0xff4a3728, 6, 23, 4, 4);
                    r(c, 0xff4a3728, 1, 31, 1, 3);
                    r(c, 0xff4a3728, 6, 31, 1, 3);
                } else if (this.season == Season.FITR) {
                    r(c, 0xffd9a441, 0, 30, 7, 3);
                    r(c, 0xffffffff, 1, 29, 5, 1);
                } else if (this.season == Season.NATIONAL) {
                    r(c, 0xff8a5a2b, 1, 20, 1, 13);
                    r(c, 0xffce1126, 2, 20, 6, 2);
                    r(c, 0xffffffff, 2, 22, 6, 2);
                    r(c, 0xff111111, 2, 24, 6, 2);
                }
                if (angry) {
                    r(c, -2088896, x + 15, y - 2, 1, 4);
                    r(c, -2088896, x + 17, y - 2, 1, 4);
                    r(c, -2088896, x + 14, y - 1, 5, 1);
                    r(c, -2088896, x + 14, y + 1, 5, 1);
                }
                if (this.study != 0) {
                    this.extras.room(c, true);
                }
                if (fit2 == 4) {
                    r(c, -14540254, x + 2, y - 1, 12, 1);
                    r(c, -1559474, x, y + 4, 3, 4);
                    r(c, -1559474, x + 13, y + 4, 3, 4);
                }
                if (fit2 == 5) {
                    r(c, -11179217, x + 2, y - 1, 12, 4);
                }
                if (shoot) {
                    int dir = this.lp.x > this.sw / 2 ? i : 1;
                    int start = dir > 0 ? 17 : 1;
                    r(c, -14540254, start, 24, 10, 2);
                    r(c, -7710154, dir > 0 ? 17 : 8, 25, 3, 3);
                    r(c, -14540254, start + 4, 26, 2, 4);
                    if (this.t % 2 == 0) {
                        r(c, -11713, dir > 0 ? 26 : i2, 23, 2, 4);
                    }
                }
                if (this.hot) {
                    r(c, -10565377, x - 2, (this.t % 5) + 13, 1, 2);
                    r(c, -10565377, x + 17, (this.t % 5) + 15, 1, 2);
                    return;
                }
                return;
            }
            fit = fit3;
            canvas = canvas2;
        } else {
            fit = fit3;
            canvas = canvas2;
        }
        c.save();
        canvas.rotate(-90.0f, this.px * 14, this.px * 24);
        Sprite.draw(c, this.paint, this.px * 6, this.px * 13, this.px, fit, 0);
        for (int ex = 11; ex <= 15; ex += 4) {
            r(c, -12122, ex, 18, 2, 2);
            r(c, -15003120, ex, 19, 2, 1);
        }
        c.restore();
        if (this.sleep) {
            this.paint.setColor(-1);
            this.paint.setTextAlign(Paint.Align.CENTER);
            for (int z = 0; z < 3; z++) {
                this.paint.setTextSize(this.px * (2.5f + z));
                if ((this.t / 5) % 4 > z) {
                    c.drawText("Z", this.px * (12 + z * 4), this.px * (17 - z * 3), this.paint);
                }
            }
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.h.removeCallbacks(this.loop);
        if (this.bed != null) {
            this.bed.remove();
        }
        if (this.fx != null) {
            this.wm.removeView(this.fx);
        }
        if (this.extras != null) {
            this.extras.remove();
        }
        if (this.tts != null) this.tts.shutdown();
        if (this.friend != null) {
            this.wm.removeView(this.friend);
        }
        if (this.pet != null) {
            this.wm.removeView(this.pet);
        }
        super.onDestroy();
    }
}
