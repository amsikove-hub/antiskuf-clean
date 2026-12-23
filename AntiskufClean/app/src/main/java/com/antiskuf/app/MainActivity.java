package com.antiskuf.app;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.HapticFeedbackConstants;
import android.widget.ImageView;
import android.widget.Toast;
import java.io.InputStream;
import android.os.Bundle;
import android.os.Build;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.os.VibrationEffect;
import android.app.AlertDialog;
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
    private TextView clock, heart, heartStatus;
    private LinearLayout devices;
    private SharedPreferences prefs;
    private HeartMonitor monitor;
    private int page = 0;
    private static final int PICK_HOME = 41, PICK_TRAINING = 42;
    private long started = 0, accumulated = 0;
    private boolean session = false, firstPulse = false, foreground = false;
    private TextView timerState;
    private static final long[] SENSOR = {0,180,120,180}, START = {0,220}, FINISH = {0,700,220,700,220,1000};
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        public void run() { updateClock(); handler.postDelayed(this, 250); }
    };
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) {
            accumulated = state.getLong("accumulated",0);
            started = state.getLong("started",0);
            session = state.getBoolean("session",started!=0 || accumulated!=0);
        }
        prefs = getSharedPreferences("settings", MODE_PRIVATE);
        monitor = new HeartMonitor(this, this::updateHeart);
        showHome();
    }
    @Override protected void onDestroy() { handler.removeCallbacks(tick); if(monitor!=null) monitor.close(); super.onDestroy(); }
    @Override public void onRequestPermissionsResult(int code,String[] permissions,int[] results) {
        super.onRequestPermissionsResult(code,permissions,results);
        if(code==HeartMonitor.REQUEST && monitor!=null) monitor.afterPermission();
    }
    @Override protected void onStart() { super.onStart(); foreground=true; handler.post(tick); }
    @Override protected void onStop() { foreground=false; handler.removeCallbacks(tick); super.onStop(); }
    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out); out.putLong("accumulated",accumulated); out.putLong("started",started); out.putBoolean("session",session);
    }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private GradientDrawable shape(int color, int border) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(18)); d.setStroke(dp(1),border); return d;
    }
    private void begin() {
        clock = null; timerState = null; heart = null; heartStatus = null; devices = null;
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
        b.setSoundEffectsEnabled(prefs.getBoolean("sound",true));
        b.setHapticFeedbackEnabled(prefs.getBoolean("vibration",true));
        b.setOnClickListener(v -> {
            if(prefs.getBoolean("vibration",true)) v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            action.run();
        });
    }
    private void showHome() {
        page=0; begin(); text("♛  АНТИСКУФ",32,BLUE,true); text("После 40 — жизнь только начинается!",23,WHITE,true);
        text("Двигайся. Тренируйся. Молодей!",17,PURPLE,true);
        showPhoto("home");
        text("Версия 0.3 • ПУЛЬС / ТРЕНИРОВКА",14,MUTED,true);
        button("Пульсометр • Bluetooth",YELLOW,this::showHeart);
        button("Настройки • звук, вибрация, фотографии",PURPLE,this::showSettings);
        button(session?"Продолжить тренировку":"Начать тренировку",YELLOW,this::showTimer);
        if(prefs.contains("last_duration")) text("Последняя тренировка: "+formatTime(prefs.getLong("last_duration",0)),16,MUTED,false);
        text("Разделы проекта",20,WHITE,true);
        button("Силовые • турники • брусья",BLUE,() -> showSection("Силовые тренировки","Каталог упражнений, техника, мышцы, программы 40+"));
        button("Бег • ходьба • лыжи",PURPLE,() -> showSection("Спортивный трекер","GPS, круги, темп, каденс, пульс"));
        button("Велосипед • плавание",BLUE,() -> showSection("Другие виды спорта","Тренировки и профильная статистика"));
        button("Растяжка • восстановление",PURPLE,() -> showSection("Восстановление","Разминка, гибкость, подвижность, заминка"));
        button("Питание • КБЖУ",BLUE,() -> showSection("Питание","Расчёт нормы, четыре приёма пищи, рецепты и дневник"));
        button("Привычки • дисциплина",PURPLE,() -> showSection("Привычки","Календарь, отказ от сигарет и алкоголя, мотивация"));
        text("Спортивный каталог и питание пока в разработке.",14,MUTED,false);
    }
    private void showSection(String name,String description) {
        page=3; begin(); text("♛ АНТИСКУФ",22,BLUE,true); text(name,28,WHITE,true); if(name.equals("Силовые тренировки")) showPhoto("training"); text(description,18,PURPLE,false);
        text("Раздел запланирован. Функции появятся после проверки базовой сборки.",16,MUTED,false);
        button("На главную",YELLOW,this::showHome);
    }
    private void showTimer() {
        page=3; begin(); text("♛ АНТИСКУФ",22,BLUE,true); text("ТРЕНИРОВКА",30,WHITE,true);
        timerState=text("",16,PURPLE,true);
        heart=text(monitor.pulseText(),30,BLUE,true); heart.setGravity(Gravity.CENTER);
        heartStatus=text(monitor.status(),15,MUTED,false);
        clock=text("00:00:00",48,YELLOW,true); clock.setGravity(Gravity.CENTER); updateClock();
        button("Старт / продолжить",YELLOW,() -> {if(started==0){session=true; started=SystemClock.elapsedRealtime(); vibrate(START);} updateClock();});
        button("Пауза",PURPLE,() -> {if(started!=0){accumulated+=SystemClock.elapsedRealtime()-started; started=0; vibrate(new long[]{0,90});} updateClock();});
        button("Завершить тренировку",BLUE,this::finishTraining);
        button("Сбросить без сохранения",MUTED,() -> {if(session) new AlertDialog.Builder(this).setMessage("Сбросить текущую тренировку без сохранения?").setNegativeButton("Отмена",null).setPositiveButton("Сбросить",(d,w)->{started=0; accumulated=0; session=false; updateClock();}).show();});
        button("На главную",YELLOW,this::showHome);
    }
    private long elapsed(){return accumulated+(started==0?0:SystemClock.elapsedRealtime()-started);}
    private String formatTime(long millis){
        long seconds=millis/1000; return String.format(Locale.ROOT,"%02d:%02d:%02d",seconds/3600,(seconds/60)%60,seconds%60);
    }
    private void updateClock() {
        if(clock==null) return;
        clock.setText(formatTime(elapsed()));
        if(timerState!=null) timerState.setText(started!=0?"● ТРЕНИРОВКА ИДЁТ":session?"Ⅱ ПАУЗА":"ГОТОВ К СТАРТУ");
    }
    private void finishTraining(){
        if(!session){Toast.makeText(this,"Сначала начни тренировку",Toast.LENGTH_SHORT).show(); return;}
        long duration=elapsed(); started=0; accumulated=0; session=false;
        prefs.edit().putLong("last_duration",duration).apply();
        vibrate(FINISH); begin(); page=3;
        text("♛ АНТИСКУФ",22,BLUE,true);
        text("ТРЕНИРОВКА ЗАВЕРШЕНА!",30,YELLOW,true);
        text("Время в движении",18,PURPLE,true);
        TextView result=text(formatTime(duration),48,WHITE,true); result.setGravity(Gravity.CENTER);
        text("Ещё один шаг к сильной версии себя.",19,BLUE,true);
        button("На главную",YELLOW,this::showHome);
        button("Новая тренировка",PURPLE,this::showTimer);
    }
    private void vibrate(long[] pattern){
        if(!foreground || !prefs.getBoolean("event_vibration",true)) return;
        try {
            Vibrator motor;
            if(Build.VERSION.SDK_INT>=31){VibratorManager manager=getSystemService(VibratorManager.class);motor=manager==null?null:manager.getDefaultVibrator();}
            else motor=(Vibrator)getSystemService(VIBRATOR_SERVICE);
            if(motor!=null && motor.hasVibrator()) motor.vibrate(VibrationEffect.createWaveform(pattern,-1));
        }catch(RuntimeException ignored){}
    }
    private void showSettings() {
        page=1; begin(); text("♛ АНТИСКУФ",22,BLUE,true); text("Настройки",28,WHITE,true);
        button("Звук кнопок: "+(prefs.getBoolean("sound",true)?"ВКЛ":"ВЫКЛ"),BLUE,() -> {prefs.edit().putBoolean("sound",!prefs.getBoolean("sound",true)).apply(); showSettings();});
        button("Вибрация кнопок: "+(prefs.getBoolean("vibration",true)?"ВКЛ":"ВЫКЛ"),PURPLE,() -> {prefs.edit().putBoolean("vibration",!prefs.getBoolean("vibration",true)).apply(); showSettings();});
        button("Вибрация событий: "+(prefs.getBoolean("event_vibration",true)?"ВКЛ":"ВЫКЛ"),PURPLE,() -> {prefs.edit().putBoolean("event_vibration",!prefs.getBoolean("event_vibration",true)).apply(); showSettings();});
        button("Проверить сигнал датчика",BLUE,() -> vibrate(SENSOR));
        button("Проверить длинный сигнал финиша",BLUE,() -> vibrate(FINISH));
        text("Отклик зависит также от системных настроек звука и вибрации Android. Сигналы событий работают на телефоне.",14,MUTED,false);
        button("Выбрать главную обложку",YELLOW,() -> pickPhoto(PICK_HOME));
        button("Выбрать фото для силовых тренировок",BLUE,() -> pickPhoto(PICK_TRAINING));
        button("Убрать главную обложку",MUTED,() -> {prefs.edit().remove("home").apply(); showSettings();});
        button("Убрать тренировочное фото",MUTED,() -> {prefs.edit().remove("training").apply(); showSettings();});
        text("Фотографии выбираются из телефона и не передаются в сеть.",14,MUTED,false);
        button("На главную",YELLOW,this::showHome);
    }
    private void pickPhoto(int code) {
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("image/*"); i.addCategory(Intent.CATEGORY_OPENABLE);
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(i,code);
    }
    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if(result!=RESULT_OK || data==null || data.getData()==null || (request!=PICK_HOME && request!=PICK_TRAINING)) return;
        Uri uri=data.getData();
        try {
            getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
            prefs.edit().putString(request==PICK_HOME?"home":"training",uri.toString()).apply();
            Toast.makeText(this,"Фотография сохранена",Toast.LENGTH_SHORT).show();
        } catch(Exception e) {Toast.makeText(this,"Не удалось сохранить доступ к фото. Выбери другое.",Toast.LENGTH_LONG).show();}
        showSettings();
    }
    private void showPhoto(String key) {
        String value=prefs.getString(key,null); if(value==null) return;
        Uri uri=Uri.parse(value);
        try {
            BitmapFactory.Options opts=new BitmapFactory.Options(); opts.inJustDecodeBounds=true;
            try(InputStream in=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,opts);}
            if(opts.outWidth<=0 || opts.outHeight<=0) return;
            opts.inSampleSize=1; while(Math.max(opts.outWidth,opts.outHeight)/opts.inSampleSize>1600) opts.inSampleSize*=2;
            opts.inJustDecodeBounds=false; Bitmap bitmap;
            try(InputStream in=getContentResolver().openInputStream(uri)){bitmap=BitmapFactory.decodeStream(in,null,opts);}
            if(bitmap==null) return;
            ImageView image=new ImageView(this); image.setImageBitmap(bitmap); image.setAdjustViewBounds(true); image.setMaxHeight(dp(420)); image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setContentDescription(key.equals("home")?"Главная обложка":"Фото тренера"); content.addView(image,new LinearLayout.LayoutParams(-1,-2));
        } catch(Exception e){text("Фото недоступно — выбери его повторно в настройках.",14,MUTED,false);}
    }
    private void showHeart() {
        page=2; begin(); text("♛ АНТИСКУФ",22,BLUE,true); text("Пульсометр",28,WHITE,true);
        heart=text(monitor.pulseText(),42,YELLOW,true); heart.setGravity(Gravity.CENTER);
        heartStatus=text(monitor.status(),16,MUTED,false);
        button("Найти BLE-пульсометр",BLUE,monitor::scan);
        button("Отключить датчик",PURPLE,monitor::disconnect);
        text("Устройства с сервисом Heart Rate",17,WHITE,true);
        devices=new LinearLayout(this); devices.setOrientation(LinearLayout.VERTICAL); content.addView(devices);
        text("Надень и активируй датчик. Часы должны поддерживать передачу пульса по BLE. Показания только от реального датчика. Фоновая запись пока не поддерживается.",14,MUTED,false);
        button("На главную",YELLOW,() -> {monitor.stopScan(); showHome();}); updateHeart();
    }
    private void updateHeart() {
        if(monitor.hasPulse() && !firstPulse){firstPulse=true; vibrate(SENSOR);}
        if(!monitor.hasConnection()) firstPulse=false;
        if(heart!=null) heart.setText(monitor.pulseText());
        if(heartStatus!=null) heartStatus.setText(monitor.status());
        if(devices!=null) {
            devices.removeAllViews();
            for(android.bluetooth.BluetoothDevice device:monitor.devices()) {
                Button b=new Button(this); b.setAllCaps(false); b.setText(monitor.label(device)); b.setTextColor(BLUE); b.setBackground(shape(SURFACE,BLUE));
                b.setSoundEffectsEnabled(prefs.getBoolean("sound",true)); b.setHapticFeedbackEnabled(prefs.getBoolean("vibration",true));
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,dp(4),0,dp(4)); devices.addView(b,p);
                b.setOnClickListener(v -> {if(prefs.getBoolean("vibration",true)) v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); monitor.connect(device);});
            }
        }
    }
    @Override public void onBackPressed() { if(page==2) monitor.stopScan(); showHome(); }
}
