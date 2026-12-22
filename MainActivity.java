package com.antiskuf.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Locale;

/** First installation checkpoint. No sensor data is simulated. */
public class MainActivity extends Activity {
    private static final int BG = Color.rgb(11,11,22), SURFACE = Color.rgb(24,22,44);
    private static final int BLUE = Color.rgb(52,185,255), PURPLE = Color.rgb(184,143,255);
    private static final int YELLOW = Color.rgb(237,228,77), WHITE = Color.rgb(247,246,255);
    private static final int MUTED = Color.rgb(180,177,200);
    private LinearLayout content;
    private TextView clock;
    private long started = 0, accumulated = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        public void run() { updateClock(); handler.postDelayed(this, 250); }
    };
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) {
            accumulated = state.getLong("accumulated",0);
            started = state.getLong("started",0);
        }
        showHome();
    }
    @Override protected void onStart() { super.onStart(); handler.post(tick); }
    @Override protected void onStop() { handler.removeCallbacks(tick); super.onStop(); }
    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out); out.putLong("accumulated",accumulated); out.putLong("started",started);
    }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private GradientDrawable shape(int color, int border) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(18)); d.setStroke(dp(1),border); return d;
    }
    private void begin() {
        clock = null;
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(BG);
        content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(dp(20),dp(20),dp(20),dp(24));
        scroll.addView(content); setContentView(scroll);
    }
    private TextView text(String label, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(label); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(0,dp(6),0,dp(6)); content.addView(t); return t;
    }
    private void button(String label, int color, Runnable action) {
        Button b = new Button(this); b.setAllCaps(false); b.setText(label); b.setTextSize(17); b.setTextColor(color);
        b.setGravity(Gravity.CENTER_VERTICAL | Gravity.CENTER_HORIZONTAL); b.setMinHeight(dp(60)); b.setPadding(dp(12),dp(8),dp(12),dp(8)); b.setBackground(shape(SURFACE,color));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,dp(6),0,dp(6)); content.addView(b,p);
        b.setOnClickListener(v -> action.run());
    }
    private void showHome() {
        begin(); text("♛  АНТИСКУФ",32,BLUE,true); text("После 40 — жизнь только начинается!",23,WHITE,true);
        text("Двигайся. Тренируйся. Молодей!",17,PURPLE,true);
        text("Чистая версия • проверка установки",14,MUTED,false);
        button("Проверить таймер тренировки",YELLOW,this::showTimer);
        text("Разделы проекта",20,WHITE,true);
        button("Силовые • турники • брусья",BLUE,() -> showSection("Силовые тренировки","Каталог упражнений, техника, мышцы, программы 40+"));
        button("Бег • ходьба • лыжи",PURPLE,() -> showSection("Спортивный трекер","GPS, круги, темп, каденс, пульс"));
        button("Велосипед • плавание",BLUE,() -> showSection("Другие виды спорта","Тренировки и профильная статистика"));
        button("Растяжка • восстановление",PURPLE,() -> showSection("Восстановление","Разминка, гибкость, подвижность, заминка"));
        button("Питание • КБЖУ",BLUE,() -> showSection("Питание","Расчёт нормы, четыре приёма пищи, рецепты и дневник"));
        button("Привычки • дисциплина",PURPLE,() -> showSection("Привычки","Календарь, отказ от сигарет и алкоголя, мотивация"));
        text("Датчики и личные фотографии ещё не добавлены. Это первый установочный этап.",14,MUTED,false);
    }
    private void showSection(String name,String description) {
        begin(); text("♛ АНТИСКУФ",22,BLUE,true); text(name,28,WHITE,true); text(description,18,PURPLE,false);
        text("Раздел запланирован. Функции появятся после проверки базовой сборки.",16,MUTED,false);
        button("На главную",YELLOW,this::showHome);
    }
    private void showTimer() {
        begin(); text("♛ АНТИСКУФ",22,BLUE,true); text("Таймер тренировки",26,WHITE,true);
        clock=text("00:00:00",48,YELLOW,true); clock.setGravity(Gravity.CENTER); updateClock();
        button("Старт",BLUE,() -> { if(started==0) started=SystemClock.elapsedRealtime(); updateClock(); });
        button("Пауза",PURPLE,() -> { if(started!=0) { accumulated+=SystemClock.elapsedRealtime()-started; started=0; } updateClock(); });
        button("Сброс",MUTED,() -> { started=0; accumulated=0; updateClock(); });
        button("На главную",YELLOW,this::showHome);
    }
    private void updateClock() {
        if(clock==null) return;
        long seconds=(accumulated+(started==0?0:SystemClock.elapsedRealtime()-started))/1000;
        clock.setText(String.format(Locale.ROOT,"%02d:%02d:%02d",seconds/3600,(seconds/60)%60,seconds%60));
    }
    @Override public void onBackPressed() { showHome(); }
}
