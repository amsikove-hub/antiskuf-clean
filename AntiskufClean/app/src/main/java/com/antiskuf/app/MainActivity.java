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
import java.io.File;
import java.io.FileOutputStream;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipEntry;
import android.graphics.RectF;
import android.graphics.BitmapShader;
import android.widget.EditText;
import android.text.InputType;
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
import java.util.ArrayList;
import java.util.Calendar;
import android.speech.tts.TextToSpeech;
import android.widget.SeekBar;
import org.json.JSONArray;
import org.json.JSONObject;
import android.widget.ProgressBar;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.LinearGradient;
import android.widget.FrameLayout;

/** First installation checkpoint. No sensor data is simulated. */
public class MainActivity extends Activity {
    private static final int BG = Color.rgb(11,11,22), SURFACE = Color.rgb(24,22,44);
    private static final int BLUE = Color.rgb(52,185,255), PURPLE = Color.rgb(184,143,255);
    private static final int YELLOW = Color.rgb(237,228,77), WHITE = Color.rgb(247,246,255);
    private static final int MUTED = Color.rgb(180,177,200);
    private LinearLayout content,shell;
    private ScrollView catalogScroll;
    private Runnable catalogBack;
    private float swipeX,swipeY,swipeMaxY;
    private boolean swipeTracking;
    private long swipeStarted;
    private boolean homeNav;
    private TextView clock, heart, heartStatus;
    private LinearLayout devices;
    private SharedPreferences prefs;
    private HeartMonitor monitor;
    private int page = 0;
    private String sport = "Турники и брусья";
    private int pulseCount=0, pulseMax=0; private long pulseSum=0, lastSample=0;
    private final ArrayList<Integer> samples=new ArrayList<>();
    private PulseGraph graph;
    private static final int MAGENTA=0xffff4ddb;
    private static final String[] SPORTS={"Турники и брусья","Бег","Ходьба","Велосипед","Лыжи","Плавание","Фитнес","Бокс","Сноуборд","Восстановление"};
    private static final int PICK_HOME = 41, PICK_TRAINING = 42, PICK_PACK=43, BACKUP_SAVE=44, BACKUP_LOAD=45, PICK_BODY_PHOTO=46, PICK_DIARY_BEFORE=47, PICK_DIARY_AFTER=48, EXPORT_CARD=49;
    private Bitmap avatar;
    private OutdoorTracker outdoor;
    private TextView outdoorStats,outdoorStatus;
    private RouteView outdoorMap;
    private TimeRing workoutRing, restRing, guideRing, runRing;
    private boolean outdoorPermissionAsked=false;
    private long freeRestUntil=0;
    private int runPlan=-1,runPhase=0;
    private long runPhaseEnd=0,runPaused=0;
    private TextView runClock;
    private final String[] runNames={"Бег с нуля","Лёгкий бег","Интервальный бег","Лыжи • классический ход","Лыжи • коньковый ход","Лыжи • интервальная выносливость"};
    private final int[][] runTimes={{300,60,120,60,120,60,120,60,120,60,120,300},{300,900,300},{300,120,90,120,90,120,90,120,90,300},{300,300,120,300,120,300},{300,240,120,240,120,240,120,300},{600,180,120,180,120,180,120,180,120,300}};
    private boolean skiPlan(){return runPlan>=3;}
    private TextView freeRestLabel;
    private android.media.ToneGenerator restTone;
    private TextToSpeech voice;
    private boolean voiceReady=false;
    private int guidedPlan=-1,guidedStep=0,guidedSet=0,guidedReps=0,guidedSetsDone=0,guidedRepsDone=0,guidedRestSeconds=60;
    private long restUntil=0, stepStarted=0;
    private int circuitRounds=3,circuitRest=150,guideRestActual=60;
    private int[] circuitTargets=null;
    private JSONArray guideLog=new JSONArray();
    private final TextView[] outdoorValues=new TextView[6];
    private TextView runSatellite,runAltitude;
    private boolean runDashboard;private int skiCadence;private boolean skiFree(){return sport.startsWith("Лыжи")&&runPlan<0;}
    private boolean guidedRunning=false, guidedRest=false;
    private TextView guideClock, guideTitle;
    private Button guideAction;
    private final String[][] guidePlans={{"Подтягивания","Отжимания","Приседания к стулу","Планка"},{"Подтягивания","Брусья","Отжимания","Приседания к стулу","Планка"},{"Приседания к стулу","Ягодичный мост","Отжимания","Планка"},{"Подтягивания","Брусья","Австралийские подтягивания","Отжимания","Подъём коленей на брусьях","Приседания"},{"Австралийские подтягивания","Отжимания от опоры","Приседания к стулу","Ягодичный мост"},{"Подтягивания обратным хватом","Брусья с акцентом на трицепс","Австралийские подтягивания","Узкие отжимания","Подъём прямых ног на брусьях","Выпады назад"},{"Отжимания от стены","Приседания","Ягодичный мост","Выпады назад","Подъёмы на носки"},{"Подтягивания","Отжимания","Приседания","Подъёмы на носки"},{"Отжимания от стены","Приседания к стулу"},{"Лопаточные подтягивания","Австралийские подтягивания","Подтягивания с резиной"},{"Брусья с резиной","Отжимания от опоры","Подъём коленей на брусьях"},{"Отжимания от опоры","Отжимания с колен","Узкие отжимания"},{"Приседания к стулу","Выпады назад","Ягодичный мост","Подъёмы на носки"},{"Приседания к стулу","Выпады назад","Подъёмы на носки","Ягодичный мост"},{"Ягодичный мост","Планка с касанием плеч","Приседания к стулу"},{"Отжимания от стены","Приседания к стулу","Подъёмы на носки","Ягодичный мост"},{"Подтягивания нейтральным хватом","Медленные брусья","Австралийские подтягивания","Подъём коленей на брусьях"},{"Жим ногами в тренажёре","Жим гантелей лёжа","Тяга горизонтального блока","Румынская тяга с гантелями"},{"Жим гантелей лёжа","Тяга верхнего блока","Жим гантелей сидя","Сгибание рук с гантелями"},{"Жим ногами в тренажёре","Румынская тяга с гантелями","Приседание с гантелью","Подъём на носки в тренажёре"},{"Жим гантелей лёжа","Разгибание рук на блоке","Жим гантелей сидя"},{"Тяга верхнего блока","Тяга горизонтального блока","Сгибание рук с гантелями"},{"Приседание с гантелью","Румынская тяга с гантелями","Жим ногами в тренажёре"},{"Жим гантелей сидя","Разведение гантелей в стороны","Ягодичный мост","Планка с касанием плеч"},{"Жим ногами в тренажёре","Тяга горизонтального блока","Жим гантелей лёжа"},{"Приседания к стулу","Отжимания от опоры","Ягодичный мост","Подъёмы на носки"},{"Отжимания от стены","Приседания к стулу","Ягодичный мост","Подъёмы на носки"},{"Выпады назад","Ягодичный мост","Планка с касанием плеч"}};
    private final String[] guideNames={"Старт 40+","Турники и брусья","Всё тело","АНТИСКУФ • Сила и выносливость","Круговой старт 40+","Круговая тренировка • продвинутый уровень","Домашний круг без снарядов","Турник и упражнения с собственным весом","Мой комплекс","Турник • подготовка","Брусья • контроль и сила","Грудь и трицепс • дома","Ноги и баланс • 40+","Подготовка к лыжам и бегу","Корпус • устойчивость","Лёгкий круг • возвращение в спорт","Турники и брусья • техника","Зал • Full body","Зал • Upper (верх)","Зал • Lower (низ)","Зал • Грудь и трицепс","Зал • Спина и бицепс","Зал • Ноги и ягодицы","Зал • Плечи и корпус","Зал • Лёгкий старт 40+","Фитнес • Всё тело","Фитнес • Мягкий круг","Фитнес • Баланс и корпус"};
    private final int[][] guideTargets={{3,6,8,15},{5,5,10,12,25},{12,12,8,25},{9,12,12,15,10,20},{6,6,10,10},{6,8,10,10,6,12},{5,6,6,4,8},{3,6,8,8},{5,6},{5,6,3},{4,6,5},{6,5,4},{8,6,8,10},{8,6,10,8},{8,6,8},{5,5,6,6},{3,4,6,5},{8,8,8,8},{8,8,8,8},{8,8,8,10},{8,10,8},{8,8,10},{8,8,8},{8,8,8,6},{6,6,6},{8,6,8,10},{5,5,6,6},{6,8,6}};
    private static final int CUSTOM_PLAN=8;
    private boolean packReady(){return prefs.contains("home")||assetExists("personal/approved_hero.jpg")||assetExists("personal/pointing.jpg")||assetExists("personal/cover.jpg")||new File(getFilesDir(),"personal/cover.jpg").isFile();}
    private boolean assetExists(String name){try(InputStream in=LegacyMedia.open(this,name)){return true;}catch(Exception e){return false;}}
    private long started = 0, accumulated = 0;
    private boolean session = false, firstPulse = false, foreground = false;
    private boolean refreshRunOnResume=false;
    private boolean backgroundRun(){return session&&started!=0&&runPlan<0&&(sport.equals("Бег")||skiFree());}
    private void stopRunService(){RunService.disarm();stopService(new Intent(this,RunService.class));}
    private boolean launchRunService(){try{RunService.arm(outdoor,sport);startForegroundService(new Intent(this,RunService.class));return true;}catch(RuntimeException ex){RunService.disarm();Toast.makeText(this,"Фоновая запись недоступна. Маршрут будет записываться только при открытом приложении.",Toast.LENGTH_LONG).show();return false;}}
    private TextView timerState;
    private static final long[] SENSOR = {0,180,120,180}, START = {0,220}, FINISH = {0,700,220,700,220,1000};
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        public void run() { updateClock(); updateGuide(); updateFreeRest(); updateRun(); syncOutdoor(); handler.postDelayed(this, 250); }
    };
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        mediaStatus=LegacyMedia.connect(this);
        autoTransfer();
        if (state != null) {
            accumulated = state.getLong("accumulated",0);
            started = state.getLong("started",0);
            session = state.getBoolean("session",started!=0 || accumulated!=0);
            sport=state.getString("sport",sport); pulseCount=state.getInt("pulseCount"); pulseMax=state.getInt("pulseMax"); pulseSum=state.getLong("pulseSum"); ArrayList<Integer> restored=state.getIntegerArrayList("samples"); if(restored!=null) samples.addAll(restored);
        }
        prefs = getSharedPreferences("settings", MODE_PRIVATE);
        outdoor=new OutdoorTracker(this);if(state!=null){outdoor.restore(state);skiCadence=state.getInt("skiCadence",0);}
        voice=new TextToSpeech(this,status->{if(status==TextToSpeech.SUCCESS&&voice!=null)prepareOfflineVoice();});
        if(state!=null){guidedPlan=state.getInt("gp",-1);guidedStep=state.getInt("gs");guidedSet=state.getInt("gset");guidedReps=state.getInt("greps");guidedSetsDone=state.getInt("gdone");guidedRepsDone=state.getInt("grdone");guidedRestSeconds=state.getInt("grsec",60);guidedRest=state.getBoolean("grest");guidedRunning=state.getBoolean("grun");restUntil=state.getLong("gruntil");stepStarted=state.getLong("gstart");circuitRounds=state.getInt("circuitRounds",3);circuitRest=state.getInt("circuitRest",150);guideRestActual=state.getInt("guideRestActual",guidedRestSeconds);circuitTargets=state.getIntArray("circuitTargets");try{guideLog=new JSONArray(state.getString("guideLog","[]"));}catch(Exception ignored){}}
        if(guidedPlan==CUSTOM_PLAN){try{String[] names=state.getStringArray("customNames");if(names==null||circuitTargets==null||!CustomLogic.valid(circuitRounds,guidedRestSeconds,circuitRest,circuitTargets)||names.length!=circuitTargets.length||guidedStep<0||guidedStep>=names.length||guidedSet<0||guidedSet>=circuitRounds)throw new IllegalArgumentException();for(String name:names)if(!customAllowed(ExerciseMedia.find(name)))throw new IllegalArgumentException();guidePlans[CUSTOM_PLAN]=names.clone();guideTargets[CUSTOM_PLAN]=circuitTargets.clone();}catch(Exception invalid){guidedPlan=-1;guidedRunning=false;guidedRest=false;session=false;started=0;accumulated=0;Toast.makeText(this,"Не удалось восстановить незавершённый комплекс",Toast.LENGTH_LONG).show();}}
        monitor = new HeartMonitor(this, this::updateHeart);
        if(state!=null){freeRestUntil=state.getLong("freeRestUntil");runPlan=state.getInt("runPlan",-1);runPhase=state.getInt("runPhase");runPhaseEnd=state.getLong("runPhaseEnd");runPaused=state.getLong("runPaused");}
        if(state!=null&&runPlan<0&&isOutdoorSport()&&started!=0){accumulated+=Math.max(0,SystemClock.elapsedRealtime()-started);started=0;}if(runPlan>=0){if(started!=0){long now=SystemClock.elapsedRealtime();accumulated+=Math.max(0,now-started);started=0;runPaused=Math.max(1,runPhaseEnd-now);}showRunActive();}else if(guidedPlan>=0)showGuide();else if(state==null && packReady()) showSplash(); else if(session)showTimer();else showHome();
    }
    @Override protected void onDestroy() { handler.removeCallbacksAndMessages(null); stopListening(); if(onlineTask!=null)onlineTask.cancel(true);onlineExecutor.shutdownNow(); if(monitor!=null) monitor.close(); stopRunService(); if(outdoor!=null){outdoor.setPreview(false);outdoor.stop();} if(voice!=null){voice.stop();voice.shutdown();} if(restTone!=null){restTone.release();restTone=null;} super.onDestroy(); }
    @Override public void onRequestPermissionsResult(int code,String[] permissions,int[] results) {
        super.onRequestPermissionsResult(code,permissions,results);
        if(code==OFFLINE_MIC){if(assistantScreen&&results.length>0&&results[0]==android.content.pm.PackageManager.PERMISSION_GRANTED)askByVoice();else if(listeningStatus!=null)listeningStatus.setText("Разреши микрофон или напиши вопрос.");return;}
        if(code==HeartMonitor.REQUEST && monitor!=null) monitor.afterPermission();
        if(code==OutdoorTracker.REQUEST){outdoorPermissionAsked=true;syncOutdoor();if(runPlan>=0&&page==8)showRunActive();else if(runDashboard)showRunDashboard();}
    }
    @Override protected void onStart() { super.onStart(); foreground=true;if(backgroundRun()&&RunService.endedAt>0){accumulated+=Math.max(0,RunService.endedAt-started);started=0;RunService.endedAt=0;Toast.makeText(this,"Фоновая запись остановлена. Продолжи тренировку вручную.",Toast.LENGTH_LONG).show();} handler.removeCallbacks(tick);if(refreshRunOnResume){refreshRunOnResume=false;if(runPlan>=0&&page==8)showRunActive();}if(runDashboard&&runPlan<0)showRunDashboard();handler.post(tick); }
    @Override protected void onStop() { if(altitude!=null)altitude.dismiss(); foreground=false;stopListening(); handler.removeCallbacks(tick); boolean keep=backgroundRun()&&RunService.armed();if(outdoor!=null){outdoor.setPreview(false);if(!keep)outdoor.stop();}getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if(!keep&&isOutdoorSport()&&session&&started!=0){long now=SystemClock.elapsedRealtime();accumulated+=now-started;started=0;if(runPlan>=0){runPaused=Math.max(1,runPhaseEnd-now);refreshRunOnResume=true;}}
        super.onStop(); }
    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);if(outdoor!=null)outdoor.save(out); out.putLong("accumulated",accumulated); out.putLong("started",started); out.putBoolean("session",session); out.putString("sport",sport); out.putInt("pulseCount",pulseCount); out.putInt("pulseMax",pulseMax); out.putLong("pulseSum",pulseSum); out.putIntegerArrayList("samples",samples);out.putLong("freeRestUntil",freeRestUntil);out.putInt("runPlan",runPlan);out.putInt("runPhase",runPhase);out.putLong("runPhaseEnd",runPhaseEnd);out.putLong("runPaused",runPaused);out.putInt("gp",guidedPlan);out.putInt("gs",guidedStep);out.putInt("gset",guidedSet);out.putInt("greps",guidedReps);out.putInt("gdone",guidedSetsDone);out.putInt("grdone",guidedRepsDone);out.putInt("grsec",guidedRestSeconds);out.putBoolean("grest",guidedRest);out.putBoolean("grun",guidedRunning);out.putLong("gruntil",restUntil);out.putLong("gstart",stepStarted);out.putInt("circuitRounds",circuitRounds);out.putInt("circuitRest",circuitRest);out.putInt("guideRestActual",guideRestActual);out.putIntArray("circuitTargets",circuitTargets);out.putString("guideLog",guideLog.toString());out.putInt("skiCadence",skiCadence);if(backgroundRun()){out.putLong("accumulated",elapsed());out.putLong("started",0);}if(guidedPlan==CUSTOM_PLAN)out.putStringArray("customNames",guidePlans[CUSTOM_PLAN]);
    }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private GradientDrawable shape(int color, int border) {
        GradientDrawable d = new GradientDrawable(); d.setColors(new int[]{color,0xff080f24}); d.setOrientation(GradientDrawable.Orientation.TL_BR); d.setCornerRadius(dp(13)); d.setStroke(dp(2),border); return d;
    }
    private void begin() {
        stopListening();assistantScreen=false;listeningStatus=null;
        onlineGeneration++;if(onlineTask!=null){onlineTask.cancel(true);onlineTask=null;}
        catalogBack=null;swipeTracking=false;runDashboard=false;runSatellite=null;runAltitude=null;if(outdoor!=null)outdoor.setPreview(false);
        if(devices!=null&&monitor!=null)monitor.stopScan();
        clock = null; workoutRing=null;restRing=null;guideRing=null;runRing=null;outdoorStats=null;java.util.Arrays.fill(outdoorValues,null);outdoorStatus=null;outdoorMap=null;runClock=null; freeRestLabel=null; guideClock=null; guideTitle=null; guideAction=null; graph=null; timerState = null; heart = null; heartStatus = null; devices = null;
        shell=new LinearLayout(this);shell.setOrientation(LinearLayout.VERTICAL);shell.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff07132d,0xff060914,0xff250a36}));Bitmap lightning=assetBitmap("personal/lightning.jpg");if(lightning!=null)shell.setBackground(new android.graphics.drawable.BitmapDrawable(getResources(),lightning));homeNav=false;
        ScrollView scroll=new ScrollView(this);catalogScroll=scroll;scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);
        content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(10),dp(8),dp(10),dp(12));scroll.addView(content);shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));setContentView(shell);
        if(page!=0&&page!=5&&android.animation.ValueAnimator.areAnimatorsEnabled()){
            content.setTranslationY(dp(8));
            content.animate().translationY(0).setDuration(180).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
        }
    }
    private TextView text(String label, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(label); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(0,dp(4),0,dp(4)); content.addView(t); return t;
    }
    private void button(String label, int color, Runnable action) {
        Button b = new Button(this); b.setAllCaps(false); b.setText(label); b.setTextSize(16); b.setTextColor(color);
        b.setGravity(Gravity.CENTER_VERTICAL | Gravity.CENTER_HORIZONTAL); b.setMinHeight(dp(48)); b.setPadding(dp(10),dp(6),dp(10),dp(6)); b.setBackground(shape(SURFACE,color));
        if(color==YELLOW){GradientDrawable actionBg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xfffff477,0xffe6c928});actionBg.setCornerRadius(dp(18)); b.setBackground(actionBg);b.setTextColor(BG);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);}
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,dp(4),0,dp(4)); content.addView(b,p);
        b.setSoundEffectsEnabled(prefs.getBoolean("sound",true));
        b.setHapticFeedbackEnabled(prefs.getBoolean("vibration",true));
        b.setOnClickListener(v -> {
            if(prefs.getBoolean("vibration",true)) v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            action.run();
        });
    }
    private void heading(String title,String subtitle){
        TextView brand=text("♛  АНТИСКУФ",19,YELLOW,true);brand.setShadowLayer(dp(4),0,0,MAGENTA);text(title,25,WHITE,true);
        if(!subtitle.isEmpty())text(subtitle,15,MUTED,false);
    }
    private LinearLayout panel(int accent){
        LinearLayout p=new LinearLayout(this);p.setOrientation(LinearLayout.VERTICAL);p.setPadding(dp(10),dp(8),dp(10),dp(8));p.setBackground(shape(SURFACE,accent));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(5),0,dp(5));content.addView(p,lp);return p;
    }
    private void inPanel(int accent,Runnable draw){LinearLayout previous=content;content=panel(accent);try{draw.run();}finally{content=previous;}}
    private String today(){return new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(new java.util.Date());}
    private String planKey(int i){return "plan_"+today()+"_"+i;}
    private int done(){int n=0;for(int i=0;i<5;i++)if(prefs.getBoolean(planKey(i),false))n++;return n;}
    private final android.util.LruCache<String,Bitmap> artworkCache=new android.util.LruCache<String,Bitmap>(12*1024*1024){@Override protected int sizeOf(String k,Bitmap b){return b.getByteCount();}};
    private Bitmap assetBitmap(String path){Bitmap cached=artworkCache.get(path);if(cached!=null)return cached;try(InputStream in=LegacyMedia.open(this,path)){Bitmap b=BitmapFactory.decodeStream(in);if(b!=null)artworkCache.put(path,b);return b;}catch(Exception e){return null;}}
    private void navBar(int active){
        if(homeNav||shell==null)return;homeNav=true;LinearLayout row=new LinearLayout(this);row.setPadding(dp(3),dp(4),dp(3),dp(4));row.setBackground(shape(0xff14182a,PURPLE));
        String[] names={"⌂\nГлавная","▥\nСпорт","▤\nПитание","♜\nМотивация","◉\nПрогресс"};
        Runnable[] actions={this::showHome,this::showSports,this::showNutrition,this::showMotivation,this::showHistory};
        for(int i=0;i<names.length;i++){final int id=i;TextView v=new TextView(this);v.setText(names[i]);v.setTextSize(11);v.setMaxLines(2);v.setIncludeFontPadding(false);v.setAutoSizeTextTypeUniformWithConfiguration(8,11,1,android.util.TypedValue.COMPLEX_UNIT_SP);v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);v.setGravity(Gravity.CENTER);v.setTextColor(active==i?YELLOW:WHITE);v.setBackground(shape(0xff11182a,active==i?YELLOW:0xff344063));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(55),1);lp.setMargins(dp(2),0,dp(2),0);row.addView(v,lp);v.setOnClickListener(x->actions[id].run());}
        shell.addView(row,new LinearLayout.LayoutParams(-1,-2));
    }
    private void compactRow(String[] labels,Runnable[] actions){
        LinearLayout row=new LinearLayout(this);content.addView(row,new LinearLayout.LayoutParams(-1,-2));
        for(int i=0;i<labels.length;i++){final int id=i;TextView v=new TextView(this);v.setText(labels[i]);v.setGravity(Gravity.CENTER);v.setTextSize(13);v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);v.setTextColor(i%2==0?BLUE:0xffe6c6ff);v.setBackground(shape(0xff171c35,i%2==0?BLUE:MAGENTA));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(52),1);lp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(v,lp);v.setOnClickListener(x->actions[id].run());}
    }
    private TextView heroLabel(String label,int size,int color,boolean italic){
        TextView t=new TextView(this);t.setText(label);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);t.setIncludeFontPadding(false);t.setTypeface(Typeface.create("sans-serif-condensed",italic?Typeface.BOLD_ITALIC:Typeface.BOLD));return t;
    }
    private View heroCrown(){
        return new View(this){final Paint p=new Paint(3);@Override protected void onDraw(Canvas c){float w=getWidth(),h=getHeight();c.save();c.translate(w/2f,h/2f);float u=Math.min(w/56f,h/30f);c.scale(u,u);p.setColor(0xffffdf30);p.setStrokeWidth(2.4f);p.setStrokeJoin(Paint.Join.ROUND);p.setStyle(Paint.Style.STROKE);Path path=new Path();path.moveTo(-25,-8);path.lineTo(-12,1);path.lineTo(0,-12);path.lineTo(12,1);path.lineTo(25,-8);path.lineTo(19,10);path.lineTo(-19,10);path.close();c.drawPath(path,p);c.drawLine(-19,14,19,14,p);c.restore();}};
    }
    private void heroPlace(FrameLayout parent,View child,int width,int height,int gravity,int left,int top,int right,int bottom){
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(width,height,gravity);lp.setMargins(left,top,right,bottom);parent.addView(child,lp);
    }
    private void homeTechnique(String title,String id,String category,int accent){
        sportTile(title,"Техника • мышцы • ошибки","motion/"+id+".jpg",accent,()->{ExerciseMedia.Item item=ExerciseMedia.find(title);if(item!=null)showExercise(item);else showExerciseCategory(category);});
    }
    private Bitmap heroImage(){
        Bitmap still=selectedPhoto("home");
        if(still==null)still=assetBitmap("personal/approved_hero.jpg");
        if(still==null)still=assetBitmap("personal/pointing.jpg");
        if(still==null)still=assetBitmap("personal/cover.jpg");
        if(still==null)still=localBitmap("cover.jpg");
        return still;
    }
    private void showHome(){
        page=0;begin();
        FrameLayout header=new FrameLayout(this);content.addView(header,new LinearLayout.LayoutParams(-1,dp(48)));
        TextView menu=heroLabel("☰",24,WHITE,false);heroPlace(header,menu,dp(48),dp(48),Gravity.LEFT,0,0,0,0);menu.setContentDescription("Тренировки");menu.setOnClickListener(v->showSports());
        TextView title=heroLabel("♛ АНТИСКУФ",21,YELLOW,true);heroPlace(header,title,-1,dp(48),Gravity.CENTER,dp(48),0,dp(48),0);
        TextView settings=heroLabel("⚙",24,WHITE,false);heroPlace(header,settings,dp(48),dp(48),Gravity.RIGHT,0,0,0,0);settings.setContentDescription("Настройки");settings.setOnClickListener(v->showSettings());
        Bitmap approved=heroImage();
        if(approved!=null){ImageView artwork=new ImageView(this);artwork.setImageBitmap(approved);artwork.setAdjustViewBounds(true);artwork.setScaleType(ImageView.ScaleType.FIT_CENTER);artwork.setPadding(dp(2),dp(2),dp(2),dp(2));artwork.setContentDescription("АНТИСКУФ. После 40 жизнь только начинается! Двигайся. Тренируйся. Молодей!");artwork.setBackground(shape(0xff080f24,BLUE));artwork.setClipToOutline(true);content.addView(artwork,new LinearLayout.LayoutParams(-1,-2));}
        button(session||guidedPlan>=0?"▶ ПРОДОЛЖИТЬ ТРЕНИРОВКУ":"▶ НАЧАТЬ ТРЕНИРОВКУ",YELLOW,()->{if(session||guidedPlan>=0)showTimer();else showSports();});
        String[] titles={"Тренировки","Мой план","Прогресс","Здоровье","Питание","Активности","Достижения","Техника","ИИ-тренер"};
        String[] subtitles={"Готовые комплексы","Календарь","Дневник","Пульс и сон","КБЖУ и меню","Бег, лыжи, вело","Рекорды и звания","Анимации","Советы и план"};
        String[] icons={"weights","calendar","chart","heart","food","run","trophy","play","coach"};
        int[] accents={PURPLE,MAGENTA,BLUE,0xffff6da9,0xff55d6e8,BLUE,YELLOW,MAGENTA,PURPLE};
        Runnable[] actions={this::showGuidePlans,this::showPlan,this::showHistory,this::showHealthHub,this::showNutrition,this::showSports,this::showRecords,()->showExerciseCategory("Анимации"),this::showAssistant};
        for(int r=0;r<3;r++){LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);content.addView(row,new LinearLayout.LayoutParams(-1,-2));for(int c=0;c<3;c++){int i=r*3+c;homeTile(row,titles[i],subtitles[i],icons[i],accents[i],actions[i]);}}
        compactRow(new String[]{"Сегодня • "+done()+"/5","Ещё разделы"},new Runnable[]{this::showPlan,this::showHomeExtras});
        navBar(0);
    }
    private void showHomeExtras(){page=3;begin();catalogToolbar(this::showHome);heading("ЕЩЁ РАЗДЕЛЫ","Все прежние возможности АНТИСКУФА");inPanel(BLUE,()->{text("СЕГОДНЯ • "+done()+" из 5 действий",16,YELLOW,true);heart=text(monitor.pulseText(),18,BLUE,true);heartStatus=text(monitor.status(),13,MUTED,false);button("Открыть план дня",BLUE,this::showPlan);});compactRow(new String[]{"Таймер отдыха","Привычки","Мотивация"},new Runnable[]{this::showRestPage,this::showHabits,this::showMotivation});button("Фирменная брошюра • АНТИСКУФ",PURPLE,this::showApprovedPoster);navBar(0);}
    private void homeTile(LinearLayout row,String title,String subtitle,String icon,int accent,Runnable action){
        LinearLayout cell=new LinearLayout(this);cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER);cell.setPadding(dp(3),dp(3),dp(3),dp(3));cell.setMinimumHeight(dp(72));
        int tint=Color.rgb(13+Color.red(accent)/12,15+Color.green(accent)/12,32+Color.blue(accent)/10);
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{tint,0xff0b1022});bg.setCornerRadius(dp(13));bg.setStroke(dp(2),accent);cell.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x30ffffff),bg,null));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(86),1);lp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(cell,lp);
        cell.addView(new HomeGlyph(icon,accent),new LinearLayout.LayoutParams(dp(25),dp(25)));
        TextView t=heroLabel(title,14,WHITE,false);t.setSingleLine(true);t.setAutoSizeTextTypeUniformWithConfiguration(10,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);LinearLayout.LayoutParams tl=new LinearLayout.LayoutParams(-1,dp(19));tl.topMargin=dp(1);cell.addView(t,tl);
        TextView sub=new TextView(this);sub.setText(subtitle);sub.setTextColor(0xffddd9ef);sub.setTextSize(11);sub.setGravity(Gravity.CENTER);sub.setMaxLines(2);sub.setIncludeFontPadding(false);sub.setAutoSizeTextTypeUniformWithConfiguration(9,11,1,android.util.TypedValue.COMPLEX_UNIT_SP);cell.addView(sub,new LinearLayout.LayoutParams(-1,dp(29)));
        cell.setContentDescription(title+". "+subtitle);cell.setFocusable(true);cell.setClickable(true);cell.setOnClickListener(v->action.run());
    }
    private class HomeGlyph extends View{
        final String glyph;final Paint p=new Paint(3);
        HomeGlyph(String g,int color){super(MainActivity.this);glyph=g;p.setColor(color);setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);}
        void line(Canvas c,float a,float b,float x,float y){c.drawLine(a,b,x,y,p);}
        @Override protected void onDraw(Canvas c){super.onDraw(c);float scale=Math.min(getWidth(),getHeight())/40f;c.save();c.translate((getWidth()-40*scale)/2,(getHeight()-40*scale)/2);c.scale(scale,scale);p.setStrokeWidth(3);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStyle(Paint.Style.STROKE);Path q=new Path();
            switch(glyph){
            case "weights":line(c,3,20,37,20);for(int x:new int[]{7,12,28,33})c.drawRoundRect(x-2,11,x+2,29,2,2,p);break;
            case "calendar":c.drawRoundRect(5,8,35,34,4,4,p);line(c,5,15,35,15);line(c,12,4,12,10);line(c,28,4,28,10);for(int x:new int[]{12,20,28})for(int y:new int[]{21,28})c.drawPoint(x,y,p);break;
            case "chart":p.setStyle(Paint.Style.FILL);c.drawRoundRect(5,23,12,35,1,1,p);c.drawRoundRect(16,15,23,35,1,1,p);c.drawRoundRect(27,5,34,35,1,1,p);break;
            case "heart":q.moveTo(20,34);q.cubicTo(15,28,4,23,4,14);q.cubicTo(4,4,15,3,20,12);q.cubicTo(25,3,36,4,36,14);q.cubicTo(36,23,25,28,20,34);c.drawPath(q,p);line(c,10,20,16,20);line(c,16,20,19,14);line(c,19,14,23,25);line(c,23,25,26,20);line(c,26,20,30,20);break;
            case "food":q.moveTo(20,12);q.cubicTo(4,3,2,20,10,30);q.cubicTo(15,38,20,32,20,32);q.cubicTo(31,38,37,22,34,15);q.cubicTo(31,8,25,9,20,12);c.drawPath(q,p);q.reset();q.moveTo(20,12);q.quadTo(21,3,30,3);q.quadTo(28,10,20,12);c.drawPath(q,p);break;
            case "run":c.drawCircle(25,7,4,p);line(c,20,14,15,24);line(c,15,24,24,29);line(c,24,29,21,36);line(c,15,24,9,32);line(c,9,32,3,32);line(c,20,14,28,19);line(c,28,19,35,16);line(c,20,14,11,14);line(c,11,14,7,21);break;
            case "trophy":q.moveTo(11,5);q.lineTo(29,5);q.lineTo(29,17);q.quadTo(29,26,20,27);q.quadTo(11,26,11,17);q.close();c.drawPath(q,p);q.reset();q.moveTo(11,8);q.lineTo(4,8);q.quadTo(3,20,11,21);q.moveTo(29,8);q.lineTo(36,8);q.quadTo(37,20,29,21);c.drawPath(q,p);line(c,20,27,20,34);line(c,11,35,29,35);break;
            case "play":c.drawRoundRect(3,7,37,33,5,5,p);q.moveTo(16,13);q.lineTo(27,20);q.lineTo(16,27);q.close();c.drawPath(q,p);break;
            default:c.drawRoundRect(9,9,31,31,3,3,p);for(int i=13;i<=27;i+=7){line(c,i,4,i,9);line(c,i,31,i,36);line(c,4,i,9,i);line(c,31,i,36,i);}p.setStyle(Paint.Style.FILL);p.setTextSize(12);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextAlign(Paint.Align.CENTER);c.drawText("Т",20,24,p);break;
            }c.restore();
        }
    }
    private void showHealthHub(){
        page=3;begin();heading("ЗДОРОВЬЕ И ФОРМА","Измерения и самочувствие");
        button("Самочувствие и восстановление",YELLOW,this::showRecovery);button("Пульсометр и спортивные часы",BLUE,this::showHeart);button("МПК и выносливость",PURPLE,this::showFitness);button("Дневник воды и веса",BLUE,this::showWaterWeight);button("Полезные привычки",PURPLE,this::showHabits);button("Мой профиль",BLUE,this::showNutritionProfile);button("На главную",YELLOW,this::showHome);
    }
    private void showApprovedPoster(){
        page=3;begin();heading("АНТИСКУФ","Фирменная иллюстрация • пример оформления и показателей");
        Bitmap art=assetBitmap("personal/approved_poster.png");if(art!=null){button("Сохранить оригинал плаката",BLUE,()->exportCard(art,false));ImageView v=new ImageView(this);v.setImageBitmap(art);v.setAdjustViewBounds(true);v.setScaleType(ImageView.ScaleType.FIT_CENTER);content.addView(v,new LinearLayout.LayoutParams(-1,-2));}
        button("На главную",YELLOW,this::showHome);
    }
    private void showRestPage(){page=3;begin();heading("ОТДЫХ","Таймер для любой тренировки");addRestControls();button("На главную",YELLOW,this::showHome);}
    private void preview(ExerciseMedia.Item item,int height,Runnable open){
        if(item==null)return;
        MotionTile tile=new MotionTile(this,item.id);
        tile.setContentDescription("Техника движения • "+item.name);
        tile.setOnClickListener(v->open.run());
        content.addView(tile,new LinearLayout.LayoutParams(-1,dp(height)));
    }
    private void sportTile(String title,String sub,String asset,int accent,Runnable action){
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(10),dp(4),dp(4),dp(4));row.setBackground(shape(0xff14192d,accent));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(76));lp.setMargins(0,dp(4),0,dp(4));content.addView(row,lp);
        LinearLayout labels=new LinearLayout(this);labels.setOrientation(LinearLayout.VERTICAL);row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        TextView t=new TextView(this);t.setText(title);t.setTextSize(19);t.setTextColor(WHITE);t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);labels.addView(t);
        TextView st=new TextView(this);st.setText(sub);st.setTextColor(MUTED);st.setTextSize(12);labels.addView(st);
        MotionTile tile=new MotionTile(this,asset.substring(7,asset.length()-4));
        tile.setClipToOutline(true);
        row.addView(tile,new LinearLayout.LayoutParams(dp(84),dp(68)));
        row.setContentDescription(title+", "+sub);row.setOnClickListener(v->action.run());
    }
    private void showSports(){page=3;begin();heading("ТРЕНИРОВКИ","Твой спорт • твой ритм");button("ПЕРСОНАЛЬНЫЙ ТРЕНЕР",YELLOW,this::showCoach);
        sportTile("Турники","Подтягивания и варианты","motion/pull.jpg",MAGENTA,()->showExerciseCategory("Турник",this::showSports,0));
        sportTile("Брусья","Отжимания и пресс","motion/dip.jpg",BLUE,()->showExerciseCategory("Брусья",this::showSports,0));
        sportTile("Бег","Техника, интервалы, GPS","motion/run.jpg",MAGENTA,this::showRunning);
        sportTile("Ходьба","Дистанция и шаги","motion/walk.jpg",BLUE,()->showSport("Ходьба"));
        sportTile("Лыжи","Обучение с нуля, 8 недель","motion/skate.jpg",YELLOW,this::showSki);
        sportTile("Велосипед","Темп, пульс, маршрут","motion/bike.jpg",BLUE,()->showSport("Велосипед"));
        sportTile("Плавание","Техника и выносливость","motion/swim.jpg",MAGENTA,()->showSport("Плавание"));
        sportTile("Бокс","Бой с тенью","motion/box.jpg",BLUE,()->showSport("Бокс"));
        sportTile("Сноуборд","Равновесие","motion/snow.jpg",MAGENTA,()->showSport("Сноуборд"));
        compactRow(new String[]{"ЗАЛ • Full body","ФИТНЕС 40+"},new Runnable[]{()->showGymFitness(false,0),()->showGymFitness(true,0)});
        sportTile("Фитнес","Свободная тренировка","motion/fitness.jpg",BLUE,()->showSport("Фитнес"));
        sportTile("Восстановление","Лёгкое движение","motion/recovery.jpg",PURPLE,()->showSport("Восстановление"));
        button("КРУГОВОЙ ВОРКАУТ • турник + брусья",YELLOW,()->prepareGuide(3));
        compactRow(new String[]{"Свободная тренировка","Готовые планы"},new Runnable[]{()->showSport("Турники и брусья"),this::showGuidePlans});button("Все упражнения",BLUE,this::showExercises);navBar(1);
    }
    private void showSport(String name){
        if(name.equals("Бег")){showRunning();return;}if(name.equals("Лыжи")){showSki();return;}
        page=3;begin();heading(name,"Тренируйся в своём темпе");ExerciseMedia.Item sportItem=ExerciseMedia.find(name);if(sportItem!=null){addMotion(sportItem,250);muscleText(sportItem);text("✓ "+sportItem.good,15,0xff9bf8c2,false);text("✕ "+sportItem.bad,15,0xffff8290,false);}
        String advice;
        switch(name){
            case "Турники и брусья":advice="Разминка плеч и кистей. Подтягивания с опорой или без, отжимания, брусья при достаточной подготовке. Начни с 1–2 подходов без отказа.";break;
            case "Бег":advice="5–10 минут ходьбы, затем чередуй лёгкий бег и шаг. Сохраняй разговорный темп.";break;
            case "Ходьба":advice="Начни с комфортных 10–20 минут. Увеличивай длительность постепенно.";break;
            case "Велосипед":advice="Проверь велосипед и шлем. Начни с лёгкого темпа на безопасном маршруте.";break;
            case "Лыжи":advice="Разминка, лёгкий участок трассы, спокойное возвращение. Учитывай погоду.";break;
            case "Плавание":advice="Плавай в безопасном бассейне, делай паузы. Телефон оставь в сухом месте; BLE под водой может не работать.";break;
            case "Бокс":advice="Разминка, лёгкий бой с тенью и работа ног. Не спеши с контактным спаррингом.";break;
            case "Сноуборд":advice="Шлем, разминка, подходящий склон. Следи за усталостью и условиями.";break;
            case "Восстановление":advice="Лёгкая суставная разминка, спокойная ходьба и мягкая растяжка без боли.";break;
            default:advice="Разминка, приседания к стулу, отжимания от опоры и лёгкая работа корпуса.";
        }
        inPanel(PURPLE,()->{text("ПЛАН ТРЕНИРОВКИ",18,BLUE,true);text(advice,17,WHITE,false);});
        addRestControls();
        if(name.equals("Бег"))button("Беговые упражнения и интервалы",YELLOW,this::showRunning);
        if(name.equals("Лыжи"))button("Лыжные программы и техника",YELLOW,this::showSki);
        if(name.equals("Турники и брусья")||name.equals("Фитнес")){button("Готовая программа • подходы и отдых",YELLOW,this::showGuidePlans);button("Техника упражнений",BLUE,this::showExercises);}
        button("▶  Начать "+name,YELLOW,()->{if(session&&!sport.equals(name)){new AlertDialog.Builder(this).setMessage("Сначала заверши текущую тренировку: "+sport).setPositiveButton("К тренировке",(d,x)->showTimer()).setNegativeButton("Отмена",null).show();}else{sport=name;showTimer();}});
        button("На главную",MUTED,this::showHome);
    }
    private EditText coachField(String label,String key,String hint){
        text(label,15,BLUE,true);EditText f=new EditText(this);f.setTextColor(WHITE);f.setHintTextColor(MUTED);f.setInputType(InputType.TYPE_CLASS_NUMBER);f.setHint(hint);if(prefs.contains(key))f.setText(""+prefs.getInt(key,0));content.addView(f);return f;
    }
    private int optionalInt(EditText v,int min,int max){String s=v.getText().toString().trim();if(s.isEmpty())return 0;int n=Integer.parseInt(s);if(n<min||n>max)throw new IllegalArgumentException();return n;}
    private android.widget.Spinner trainerChoice(String[] labels,int selected){
        android.widget.Spinner s=new android.widget.Spinner(this);android.widget.ArrayAdapter<String> a=new android.widget.ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels);s.setAdapter(a);s.setSelection(Math.max(0,Math.min(labels.length-1,selected)));content.addView(s);return s;
    }
    private int recoveryState(){
        String key="recovery_"+today()+"_";if(!prefs.contains(key+"sleep"))return -1;
        return CoachData.recovery(prefs.getInt(key+"sleep",0),prefs.getInt(key+"fatigue",0),prefs.getInt(key+"sore",0),prefs.getBoolean(key+"symptom",false));
    }
    private void showRecovery(){
        page=3;begin();heading("ВОССТАНОВЛЕНИЕ","Дневник самочувствия • "+today());
        String k="recovery_"+today()+"_";
        int current=recoveryState();
        inPanel(PURPLE,()->{text(current<0?"Самочувствие ещё не отмечено":CoachData.recoveryLabel(current),22,current==2?0xffff8290:YELLOW,true);text("Это ориентир по твоим ответам, а не медицинская оценка готовности.",14,MUTED,false);});
        text("Сколько часов ты спал прошлой ночью?",17,WHITE,true);
        EditText sleep=new EditText(this);sleep.setTextColor(WHITE);sleep.setInputType(InputType.TYPE_CLASS_NUMBER);sleep.setHint("0–24 ч");if(prefs.contains(k+"sleep"))sleep.setText(""+prefs.getInt(k+"sleep",0));content.addView(sleep);
        text("Усталость",17,WHITE,true);android.widget.Spinner fatigue=trainerChoice(new String[]{"Нет / небольшая","Умеренная","Сильная"},prefs.getInt(k+"fatigue",0));
        text("Болезненность мышц",17,WHITE,true);android.widget.Spinner sore=trainerChoice(new String[]{"Нет / небольшая","Умеренная","Сильная"},prefs.getInt(k+"sore",0));
        android.widget.CheckBox symptom=new android.widget.CheckBox(this);symptom.setTextColor(WHITE);symptom.setText("Есть боль в груди, необычная одышка, головокружение или острое недомогание");symptom.setChecked(prefs.getBoolean(k+"symptom",false));content.addView(symptom);
        button("СОХРАНИТЬ САМОЧУВСТВИЕ",YELLOW,()->{try{if(sleep.getText().toString().trim().isEmpty())throw new Exception();int hours=Integer.parseInt(sleep.getText().toString());if(hours<0||hours>24)throw new Exception();prefs.edit().putInt(k+"sleep",hours).putInt(k+"fatigue",fatigue.getSelectedItemPosition()).putInt(k+"sore",sore.getSelectedItemPosition()).putBoolean(k+"symptom",symptom.isChecked()).apply();showRecovery();}catch(Exception e){Toast.makeText(this,"Укажи количество часов сна от 0 до 24",Toast.LENGTH_SHORT).show();}});
        if(current==2)text("Отложи тренировку. При новых или выраженных симптомах обратись за медицинской помощью; при сильной боли в груди, обмороке или выраженной одышке нужна экстренная помощь.",17,0xffff8290,true);
        else if(current==1)text("Сегодня лучше сократить нагрузку или выбрать спокойное восстановление. Не тренируйся через боль.",17,YELLOW,true);
        else if(current==0)text("Если нет других ограничений и самочувствие хорошее, выбирай посильную тренировку без отказа.",17,WHITE,false);
        text("ПУЛЬС В ПОКОЕ • ручная запись",17,BLUE,true);EditText pulse=coachField("Уд/мин (если измерен в покое)",k+"pulse","Необязательно");
        button("Сохранить пульс в покое",BLUE,()->{try{int p=optionalInt(pulse,20,250);if(p==0)prefs.edit().remove(k+"pulse").apply();else prefs.edit().putInt(k+"pulse",p).apply();showRecovery();}catch(Exception e){Toast.makeText(this,"Проверь значение пульса",Toast.LENGTH_SHORT).show();}});
        text("Последние 7 дней",20,BLUE,true);for(int i=0;i<7;i++){String day=java.time.LocalDate.now().minusDays(i).toString(),q="recovery_"+day+"_";if(prefs.contains(q+"sleep"))text(day+" • сон "+prefs.getInt(q+"sleep",0)+" ч • "+CoachData.recoveryLabel(CoachData.recovery(prefs.getInt(q+"sleep",0),prefs.getInt(q+"fatigue",0),prefs.getInt(q+"sore",0),prefs.getBoolean(q+"symptom",false)))+(prefs.contains(q+"pulse")?" • пульс "+prefs.getInt(q+"pulse",0):""),15,WHITE,false);}
        button("К персональному тренеру",YELLOW,this::showCoach);button("На главную",MUTED,this::showHome);
    }
    private int[] recentMinimums(String exercise){
        JSONArray a=history();int[] v={0,0};int found=0;for(int i=0;i<a.length()&&found<2;i++){JSONObject j=a.optJSONObject(i);if(j==null||!guideNames[3].equals(j.optString("sport"))||j.optInt("rounds")<j.optInt("planned_rounds",1))continue;JSONArray log=j.optJSONArray("exercise_log");if(log==null)continue;int min=Integer.MAX_VALUE;for(int n=0;n<log.length();n++){JSONObject set=log.optJSONObject(n);if(set!=null&&exercise.equals(set.optString("exercise"))&&set.optInt("count")>=0)min=Math.min(min,set.optInt("count"));}if(min!=Integer.MAX_VALUE)v[found++]=min;}return v;
    }
    private AlertDialog altitude;
    private void showAltitude(android.hardware.SensorManager manager,android.hardware.Sensor sensor){
        altitude=new AlertDialog.Builder(this).setTitle("Перепад от старта").setMessage("Ожидание показаний…").setPositiveButton("Закрыть",null).create();
        android.hardware.SensorEventListener listener=new android.hardware.SensorEventListener(){
            float base,filtered;
            public void onAccuracyChanged(android.hardware.Sensor s,int accuracy){}
            public void onSensorChanged(android.hardware.SensorEvent event){
                float p=event.values[0];
                if(!(p>0) || altitude==null)return;
                if(base==0)base=filtered=p;
                filtered+=.15f*(p-filtered);
                altitude.setMessage(String.format(Locale.getDefault(),"%+.1f м • %.1f гПа\nПогода и ветер влияют на точность.",android.hardware.SensorManager.getAltitude(base,filtered),filtered));
            }
        };
        altitude.setOnDismissListener(d->{manager.unregisterListener(listener);if(altitude==d)altitude=null;});
        altitude.show();
        if(!manager.registerListener(listener,sensor,android.hardware.SensorManager.SENSOR_DELAY_NORMAL))altitude.setMessage("Датчик недоступен");
    }
    private void importMedia(android.net.Uri uri){
        android.app.ProgressDialog progress=android.app.ProgressDialog.show(this,"Перенос фото и анимаций","Проверяю файлы…",true,false);
        new Thread(()->{
            String result;
            try{result=LegacyMedia.copy(getApplicationContext(),uri);}
            catch(Exception e){result="Перенос не выполнен. Выбери исходный APK 0.30.3 или ZIP с папкой assets. Проверь свободное место.";}
            String message=result;
            runOnUiThread(()->{
                if(isDestroyed()||isFinishing())return;
                progress.dismiss();
                artworkCache.evictAll();
                mediaStatus=LegacyMedia.connect(this);
                new AlertDialog.Builder(this).setMessage(message).setPositiveButton("На главную",(d,w)->showHome()).show();
            });
        }).start();
    }
    private void mediaButtons(){
        button("Перенести фото и анимации из APK или ZIP",BLUE,()->{
            Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
            startActivityForResult(i,3102);
        });
    }
    private String mediaStatus;
    private TextView mediaSummary;
    private static final int SAVE_ORIGINAL=3103;
    private void autoTransfer(){
        android.content.Context app=getApplicationContext();
        if(!LegacyMedia.canCopy(app))return;
        mediaStatus+=" • сохраняю на телефоне…";
        new Thread(()->{
            String result;
            try{
                int count=LegacyMedia.copyFromInstalled(app);
                if(count<0)return;
                result=LegacyMedia.connect(app);
            }catch(Exception e){
                result="Не удалось сохранить копию. Проверь свободное место и повтори перенос в разделе «Резервное копирование».";
            }
            String message=result;
            runOnUiThread(()->{
                if(isDestroyed()||isFinishing())return;
                mediaStatus=message;
                if(mediaSummary!=null && mediaSummary.isAttachedToWindow())mediaSummary.setText(message);
                if(foreground)Toast.makeText(this,message,Toast.LENGTH_LONG).show();
            });
        },"auto-transfer").start();
    }
    private void saveOriginal(Uri destination){
        android.content.Context app=getApplicationContext();
        new Thread(()->{
            String status;
            try{
                InstalledVersion.save(app,destination);
                status="APK 0.30.3 сохранён и проверен.";
            }catch(Exception e){
                status="Копию не удалось проверить. Выбери папку на телефоне и проверь свободное место.";
            }
            String message=status;
            runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())Toast.makeText(this,message,Toast.LENGTH_LONG).show();});
        },"save-original").start();
    }
    private static final int ASK_BY_VOICE=3101;
    private StringBuilder assistantSpeech;
    private String onlineEndpoint="",onlineToken="";
    private boolean onlineEnabled=false;
    private final java.util.concurrent.ExecutorService onlineExecutor=java.util.concurrent.Executors.newSingleThreadExecutor();
    private java.util.concurrent.Future<?> onlineTask;
    private int onlineGeneration;
    private void configureOnlineAssistant(){
        LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(16),dp(8),dp(16),dp(8));
        EditText endpoint=new EditText(this);endpoint.setSingleLine(true);endpoint.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);endpoint.setHint("https://сервер/ask");endpoint.setText(onlineEndpoint);form.addView(endpoint);
        EditText token=new EditText(this);token.setSingleLine(true);token.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);token.setHint("Код доступа к серверу");token.setText(onlineToken);form.addView(token);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Подключить языковую модель").setMessage("При онлайн-ответе текст вопроса отправляется на указанный сервер. Фото, дневник и показания датчиков не передаются автоматически. Код доступа хранится только до закрытия приложения.").setView(form).setPositiveButton("Подключить",null).setNegativeButton("Отмена",null).setNeutralButton("Отключить",(d,w)->{onlineEnabled=false;onlineToken="";showAssistantQuestion("");}).create();
        dialog.show();dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            String url=endpoint.getText().toString().trim(),key=token.getText().toString().trim();
            if(!OnlineAssistant.validEndpoint(url)){endpoint.setError("Нужен корректный HTTPS-адрес");return;}
            if(key.isEmpty()||key.length()>512){token.setError("Введите код доступа");return;}
            onlineEndpoint=url;onlineToken=key;onlineEnabled=true;dialog.dismiss();showAssistantQuestion("");
        });
    }
    private void requestOnlineAnswer(String question,boolean autoVoice){
        text("ТВОЙ ВОПРОС",13,BLUE,true);text(question,16,WHITE,false);
        TextView result=text("Получаю ответ языковой модели…",17,WHITE,false);
        final String[] lastAnswer={null};
        button("🔊 Повторить ответ",BLUE,()->{if(lastAnswer[0]!=null)speakAssistant(lastAnswer[0]);});
        button("Ответить без интернета",PURPLE,()->{onlineEnabled=false;showAssistantQuestion(question);});
        final int request=++onlineGeneration;
        final String endpoint=onlineEndpoint,token=onlineToken;
        onlineTask=onlineExecutor.submit(()->{
            String reply;
            try{reply=OnlineAssistant.ask(endpoint,token,question);}
            catch(Exception e){reply=null;}
            final String answer=reply;
            runOnUiThread(()->{
                if(request!=onlineGeneration||isFinishing()||isDestroyed()||!result.isAttachedToWindow())return;
                onlineTask=null;
                if(answer==null){result.setText("Сервис ИИ недоступен. Проверь подключение или выбери ответ без интернета.");return;}
                lastAnswer[0]=answer;result.setText(answer);
                if(autoVoice&&foreground&&prefs.getBoolean("assistant_auto_voice",true))speakAssistant(answer);
            });
        });
    }
    private int splashGeneration;
    private static final int OFFLINE_MIC=3102;
    private android.speech.SpeechRecognizer localRecognizer;
    private TextView listeningStatus;
    private boolean assistantScreen=false;
    private boolean offlineVoiceReady=false;
    private void stopListening(){
        if(localRecognizer!=null){try{localRecognizer.cancel();localRecognizer.destroy();}catch(RuntimeException ignored){}localRecognizer=null;}
    }
    private void prepareOfflineVoice(){
        if(voice==null)return;
        voiceReady=voice.setLanguage(new Locale("ru","RU"))>=TextToSpeech.LANG_AVAILABLE;
        try{
            java.util.Set<android.speech.tts.Voice> available=voice.getVoices();
            android.speech.tts.Voice best=null;
            if(available!=null)for(android.speech.tts.Voice candidate:available){
                if(!"ru".equals(candidate.getLocale().getLanguage())||candidate.isNetworkConnectionRequired()||
                    candidate.getFeatures().contains("notInstalled"))continue;
                if(best==null||candidate.getQuality()>best.getQuality())best=candidate;
            }
            offlineVoiceReady=best!=null&&voice.setVoice(best)==TextToSpeech.SUCCESS;
            if(offlineVoiceReady)voiceReady=true;
        }catch(RuntimeException ignored){offlineVoiceReady=false;}
    }
    private void askByVoice(){
        if(voice!=null)voice.stop();
        if(localRecognizer!=null){stopListening();if(listeningStatus!=null)listeningStatus.setText("Запись остановлена. Нажми, чтобы начать снова.");return;}
        if(android.os.Build.VERSION.SDK_INT<31||!android.speech.SpeechRecognizer.isOnDeviceRecognitionAvailable(this)){
            if(listeningStatus!=null)listeningStatus.setText("Локальное распознавание недоступно. Установи русский пакет речи в настройках Android или напиши вопрос.");
            return;
        }
        if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},OFFLINE_MIC);return;
        }
        try{
            localRecognizer=android.speech.SpeechRecognizer.createOnDeviceSpeechRecognizer(this);
            localRecognizer.setRecognitionListener(new android.speech.RecognitionListener(){
                public void onReadyForSpeech(Bundle p){if(listeningStatus!=null)listeningStatus.setText("Слушаю…");}
                public void onBeginningOfSpeech(){if(listeningStatus!=null)listeningStatus.setText("Говори, я слушаю…");}
                public void onRmsChanged(float v){}
                public void onBufferReceived(byte[] b){}
                public void onEndOfSpeech(){if(listeningStatus!=null)listeningStatus.setText("Распознаю вопрос…");}
                public void onError(int e){stopListening();if(listeningStatus!=null)listeningStatus.setText("Не удалось распознать речь. Проверь русский офлайн-пакет и попробуй снова.");}
                public void onResults(Bundle b){java.util.ArrayList<String> words=b.getStringArrayList(android.speech.SpeechRecognizer.RESULTS_RECOGNITION);stopListening();if(!assistantScreen)return;if(words!=null&&!words.isEmpty()&&!words.get(0).trim().isEmpty())showAssistantQuestion(words.get(0).trim());else if(listeningStatus!=null)listeningStatus.setText("Повтори вопрос или напиши текст.");}
                public void onPartialResults(Bundle b){}
                public void onEvent(int t,Bundle b){}
            });
            Intent intent=new Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE,"ru-RU");
            intent.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(android.speech.RecognizerIntent.EXTRA_PREFER_OFFLINE,true);
            intent.putExtra(android.speech.RecognizerIntent.EXTRA_MAX_RESULTS,1);
            if(listeningStatus!=null)listeningStatus.setText("Подготовка микрофона…");
            localRecognizer.startListening(intent);
        }catch(RuntimeException e){stopListening();if(listeningStatus!=null)listeningStatus.setText("Микрофон недоступен. Введи вопрос текстом.");}
    }
    private void showAssistant(){showAssistantQuestion("");}
    private void showAssistantQuestion(String question){
        if(voice!=null)voice.stop();
        page=3;begin();assistantScreen=true;catalogToolbar(this::showHome);heading("ИИ-ПОМОЩНИК",onlineEnabled?"Голос и текст • онлайн-модель":"Офлайн • голос и текст");
        text("Привет! Задавай вопросы голосом или текстом.",17,WHITE,true);
        button("🎙 НАЖМИ И ГОВОРИ",YELLOW,this::askByVoice);
        listeningStatus=text("Нажми один раз, произнеси вопрос — ответ появится автоматически.",14,MUTED,false);
        EditText query=new EditText(this);query.setTextColor(WHITE);query.setHintTextColor(MUTED);query.setHint("Например: как делать подтягивания?");query.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES|InputType.TYPE_TEXT_FLAG_MULTI_LINE);query.setMaxLines(3);query.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(2000)});query.setText(question);content.addView(query);
        button("Отправить текст",BLUE,()->{String q=query.getText().toString().trim();if(q.isEmpty()){Toast.makeText(this,"Напиши вопрос или выбери тему",Toast.LENGTH_SHORT).show();return;}showAssistantQuestion(q);});
        final boolean autoVoice=prefs.getBoolean("assistant_auto_voice",true);
        compactRow(new String[]{autoVoice?"Голос: включён":"Голос: выключен","Остановить голос"},new Runnable[]{()->{prefs.edit().putBoolean("assistant_auto_voice",!autoVoice).apply();showAssistantQuestion("");},()->{if(voice!=null)voice.stop();}});
        if(!offlineVoiceReady)text("Для озвучивания без сети нужен установленный русский голос Android. Текстовые ответы работают сразу.",13,MUTED,false);
        if(!question.trim().isEmpty()&&onlineEnabled&&AssistantLogic.intent(question)!=AssistantLogic.URGENT){
            requestOnlineAnswer(question.length()>2000?question.substring(0,2000):question,autoVoice);
        }else if(!question.trim().isEmpty()){
            assistantSpeech=new StringBuilder();
            addAssistantAnswer(question);
            String fullAnswer=assistantSpeech.toString().trim();assistantSpeech=null;
            if(!fullAnswer.isEmpty()){
                button("🔊 Повторить весь ответ",BLUE,()->speakAssistant(fullAnswer));
                if(autoVoice)speakAssistant(fullAnswer);
            }
        }
        text("Спортивные инструменты",17,BLUE,true);
        button(onlineEnabled?"Настройки онлайн-модели":"Дополнительно: онлайн-модель",PURPLE,this::configureOnlineAssistant);
        dailyCoachCard();
        compactRow(new String[]{"Спорт-аналитика","Анализ фото"},new Runnable[]{()->showSportLab(false,7),this::showBodyCoach});
        button("ЖИВОЙ ТРЕНЕР • камера",YELLOW,()->{if(session||guidedPlan>=0){new AlertDialog.Builder(this).setMessage("Сначала заверши активную тренировку. Камера пока работает в отдельном режиме.").setPositiveButton("К тренировке",(d,x)->showTimer()).setNegativeButton("Отмена",null).show();return;}startActivity(new Intent(this,LiveCoachActivity.class));});
        button("Фотодневник • до и после",BLUE,this::showPhotoDiary);
        compactRow(new String[]{"Карта мышц","Бег и лыжи"},new Runnable[]{this::showMuscleMap,this::showOutdoorCoach});
        text("БЫСТРЫЕ ВОПРОСЫ",18,BLUE,true);
        compactRow(new String[]{"Что сегодня?","Как отдыхать?"},new Runnable[]{()->showAssistantQuestion("Что сегодня тренировать?"),()->showAssistantQuestion("Сколько отдыхать?")});
        compactRow(new String[]{"Мой прогресс","Как начать?"},new Runnable[]{()->showAssistantQuestion("Мой прогресс"),()->showAssistantQuestion("Как начать тренировки?")});
        compactRow(new String[]{"Техника","Питание"},new Runnable[]{()->showAssistantQuestion("Техника упражнений"),()->showAssistantQuestion("Питание")});
        button("Персональный план",YELLOW,this::showCoach);button("Мой комплекс",BLUE,this::showCustomCircuit);button("Самочувствие",BLUE,this::showRecovery);button("На главную",MUTED,this::showHome);
    }
    private TextView bodyPhotoStatus;
    private void showPhotoDiary(){
        page=3;begin();catalogToolbar(this::showAssistant);heading("ФОТОДНЕВНИК","Сравнение • только на твоём телефоне");
        text("Выбери два собственных снимка при одинаковом освещении, расстоянии и позе. Даты — даты добавления, не съёмки.",14,MUTED,false);
        for(String key:new String[]{"diary_before","diary_after"}){boolean before=key.equals("diary_before");inPanel(before?BLUE:PURPLE,()->{
            text((before?"ДО":"ПОСЛЕ")+" • "+prefs.getString(key+"_date","нет снимка"),18,YELLOW,true);
            showPhoto(key);button("Выбрать снимок",BLUE,()->pickPhoto(before?PICK_DIARY_BEFORE:PICK_DIARY_AFTER));
            if(prefs.contains(key))button("Убрать из дневника",MUTED,()->{prefs.edit().remove(key).remove(key+"_date").apply();showPhotoDiary();});
        });}
        text("Приложение хранит только ссылки на выбранные снимки. Удаление ссылки не удаляет оригинал из галереи. Фото не включены в обычную резервную копию.",13,MUTED,false);
        button("К анализу фото",YELLOW,this::showBodyCoach);softenNewScreen();
    }
    private void showBodyCoach(){
        page=3;begin();catalogToolbar(this::showAssistant);heading("АНАЛИЗ ФОТО","Положение тела • обработка на телефоне");
        text("Выбери фото взрослого человека в полный рост, стоящего прямо, на ровной поверхности. Лучше один человек в кадре, камера на уровне корпуса.",15,WHITE,false);
        bodyPhotoStatus=text("Снимок ещё не выбран.",16,BLUE,true);
        button("ВЫБРАТЬ И ПРОАНАЛИЗИРОВАТЬ ФОТО",YELLOW,()->new AlertDialog.Builder(this).setTitle("Анализ положения тела").setMessage("Приложение обработает выбранный снимок локально. Оно не загружает его на сервер и не сохраняет копию. Продолжить?").setNegativeButton("Отмена",null).setPositiveButton("Выбрать",(d,x)->pickPhoto(PICK_BODY_PHOTO)).show());
        text("Фото показывает положение суставов, но не определяет процент жира, диагнозы или необходимое снижение веса.",14,MUTED,false);
        text("МОЯ ЦЕЛЬ • подбирается по самочувствию",17,BLUE,true);
        compactRow(new String[]{"Общая форма","Сила","Ноги и баланс"},new Runnable[]{()->bodyGoal(0),()->bodyGoal(1),()->bodyGoal(2)});
        compactRow(new String[]{"Восстановление","Самочувствие"},new Runnable[]{()->bodyGoal(3),this::showRecovery});
        button("К помощнику",PURPLE,this::showAssistant);
    }
    private void bodyGoal(int goal){
        if(session){showTimer();return;}
        int ready=recoveryState();if(ready<0||ready==2){showRecovery();return;}
        if(ready==1||goal==3){prepareCircuit(15,new int[]{4,4,5,5},1,120);return;}
        if(goal==1){showCoach();return;}
        if(goal==2){prepareCircuit(12,new int[]{6,4,6,8},1,90);return;}
        showCoach();
    }
    private static boolean poseVisible(com.google.mlkit.vision.pose.PoseLandmark p){return p!=null&&p.getInFrameLikelihood()>=0.75f;}
    private String bodyPoseResult(com.google.mlkit.vision.pose.Pose pose){
        int[] ids={11,12,23,24,25,26,27,28};int n=0;
        for(int id:ids)if(poseVisible(pose.getPoseLandmark(id)))n++;
        if(n<8)return "Не все основные ориентиры видны. Попробуй фото в полный рост при хорошем освещении.";
        return "Распознаны ориентиры плеч, таза, коленей и голеностопов (8 из 8). Можно использовать фото для сравнения положения тела при одинаковом ракурсе. Это не оценка здоровья, состава тела или осанки.";
    }
    private void analyzeBodyPhoto(Uri uri){
        final TextView output=bodyPhotoStatus;
        if(output==null||!output.isAttachedToWindow())return;
        output.setText("Распознаём положение тела…");
        final com.google.mlkit.vision.pose.PoseDetector detector;
        try{
            com.google.mlkit.vision.common.InputImage image=com.google.mlkit.vision.common.InputImage.fromFilePath(this,uri);
            com.google.mlkit.vision.pose.defaults.PoseDetectorOptions options=new com.google.mlkit.vision.pose.defaults.PoseDetectorOptions.Builder().setDetectorMode(com.google.mlkit.vision.pose.defaults.PoseDetectorOptions.SINGLE_IMAGE_MODE).build();
            detector=com.google.mlkit.vision.pose.PoseDetection.getClient(options);
            detector.process(image).addOnSuccessListener(pose->{if(output.isAttachedToWindow())output.setText(bodyPoseResult(pose));}).addOnFailureListener(error->{if(output.isAttachedToWindow())output.setText("Не удалось распознать позу. Попробуй другой снимок.");}).addOnCompleteListener(task->detector.close());
        }catch(Exception e){if(output.isAttachedToWindow())output.setText("Фото недоступно. Выбери другой снимок.");}
    }
    private void softenNewScreen(){
        if(android.animation.ValueAnimator.areAnimatorsEnabled()){
            content.setAlpha(0.82f);
            content.animate().alpha(1f).setDuration(160).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
        }
    }
    private final String[] muscleGroups={"Грудь","Спина","Плечи","Бицепс","Трицепс","Корпус","Ягодицы","Бёдра","Голень"};
    private final String[][] muscleWords={{"грудн"},{"широч","ромбовид","трапец","спин"},{"дельт","плеч"},{"бицепс"},{"трицепс"},{"живот","корпус","пресс"},{"ягодич"},{"бедр","квадрицеп","приводящ","отводящ"},{"икр","голен","камбаловид"}};
    private boolean muscleMatches(ExerciseMedia.Item item,int group){
        String name=AssistantLogic.normalize(item.main);for(String w:muscleWords[group])if(name.contains(w))return true;return false;
    }
    private void showMuscleMap(){
        page=3;begin();catalogToolbar(this::showExercises);heading("КАРТА МЫШЦ","Выбери основную группу мышц");
        text("Выбор по анатомии упражнения, а не измерение работы мышц.",13,MUTED,false);
        for(int i=0;i<3;i++){String[] labels=new String[3];Runnable[] actions=new Runnable[3];for(int j=0;j<3;j++){final int group=i*3+j;labels[j]=muscleGroups[group];actions[j]=()->showMuscleResults(group,0);}compactRow(labels,actions);}
        button("Каталог всех упражнений",BLUE,this::showExercises);softenNewScreen();
    }
    private void showMuscleResults(int group,int requested){
        page=3;begin();catalogToolbar(this::showMuscleMap);heading(muscleGroups[group],"Упражнения • основные работающие мышцы");
        ArrayList<ExerciseMedia.Item> found=new ArrayList<>();for(ExerciseMedia.Item item:ExerciseMedia.ITEMS)if(muscleMatches(item,group))found.add(item);
        int pages=Math.max(1,(found.size()+3)/4),current=Math.max(0,Math.min(pages-1,requested));
        text(found.size()+" упражнений • "+(current+1)+" / "+pages,15,BLUE,true);
        for(int i=current*4;i<Math.min(found.size(),current*4+4);i++){ExerciseMedia.Item item=found.get(i);inPanel(BLUE,()->{text(item.name,18,WHITE,true);text(item.main,13,MUTED,false);preview(item,132,()->showExercise(item,()->showMuscleResults(group,current)));button("Техника и мышцы",PURPLE,()->showExercise(item,()->showMuscleResults(group,current)));});}
        if(current>0||current+1<pages)compactRow(new String[]{"‹ Назад","Далее ›"},new Runnable[]{()->showMuscleResults(group,current-1),()->showMuscleResults(group,current+1)});
        button("Все группы мышц",BLUE,this::showMuscleMap);softenNewScreen();
    }
    private void showSportLab(boolean ski,int days){
        page=3;begin();catalogToolbar(this::showHistory);heading("СПОРТ • АНАЛИТИКА","Только фактические данные дневника");
        compactRow(new String[]{ski?"Бег":"✓ Бег",ski?"✓ Лыжи":"Лыжи"},new Runnable[]{()->showSportLab(false,days),()->showSportLab(true,days)});
        compactRow(new String[]{days==7?"✓ 7 дней":"7 дней",days==30?"✓ 30 дней":"30 дней"},new Runnable[]{()->showSportLab(ski,7),()->showSportLab(ski,30)});
        long now=System.currentTimeMillis(),period=days*86400000L,total=0,gpsTime=0,previous=0;double distance=0,previousDistance=0;int count=0,gpsCount=0,previousCount=0,maxPulse=0,pulseCount=0;long pulseSum=0;
        JSONObject latest=null;JSONArray all=history();
        for(int i=0;i<all.length();i++){JSONObject item=all.optJSONObject(i);if(item==null||!item.optString("sport").startsWith(ski?"Лыжи":"Бег"))continue;
            long date=item.optLong("date"),age=now-date,dur=item.optLong("duration");if(date<=0||age<0||dur<=0)continue;
            JSONObject o=item.optJSONObject("outdoor");double m=o!=null&&o.optBoolean("gps")?o.optDouble("meters",0):0;if(!Double.isFinite(m)||m<=0)m=0;
            if(age<period){count++;total+=dur;if(m>0){distance+=m;gpsTime+=dur;gpsCount++;}int avg=item.optInt("avg",0),max=item.optInt("max",0);if(avg>0&&avg<=250){pulseSum+=avg;pulseCount++;}if(max>0&&max<=250)maxPulse=Math.max(maxPulse,max);if(latest==null||date>latest.optLong("date"))latest=item;}
            else if(age<period*2){previousCount++;previous+=dur;previousDistance+=m;}
        }
        text(count+" занятий • "+formatTime(total),24,YELLOW,true);
        text("GPS: "+String.format(Locale.ROOT,"%.2f км",distance/1000)+" • "+gpsCount+" записей",17,WHITE,true);
        text(distance>0&&gpsTime>0?"Средний темп GPS-занятий: "+WorkoutLogic.pace(gpsTime/distance)+" мин/км":"Темп: нет GPS-данных",16,WHITE,false);
        text(pulseCount>0?"Среднее из средних пульсов занятий: "+Math.round((double)pulseSum/pulseCount)+" уд/мин":"Пульс: нет записанных данных",15,MUTED,false);
        if(maxPulse>0)text("Максимум датчика: "+maxPulse+" уд/мин",15,MUTED,false);
        if(gpsTime>0&&distance>0)text(String.format(Locale.ROOT,"Средняя скорость GPS: %.1f км/ч",distance*3600/gpsTime),16,WHITE,false);
        int ready=recoveryState();text("Восстановление: "+(ready<0?"ещё не отмечено":CoachData.recoveryLabel(ready)),15,YELLOW,true);
        if(latest!=null){JSONObject o=latest.optJSONObject("outdoor");if(o!=null){int cad=ski?o.optInt("manual_ski_cadence",0):o.optBoolean("step")?RunMetrics.averageCadence(o.optLong("steps"),latest.optLong("duration")):0;
        text(cad>0?"Последний каденс: "+cad+(ski?" циклов/мин • ручной замер":" шаг/мин • среднее по времени занятия"):"Каденс: нет записанных данных",15,WHITE,false);}}
        addPulseZoneSummary(latest,()->showSportLab(ski,days));
        text("ПРЕДЫДУЩИЕ "+days+" ДНЕЙ",17,BLUE,true);
        text(previousCount+" занятий • "+formatTime(previous)+" • "+String.format(Locale.ROOT,"%.2f км GPS",previousDistance/1000),15,WHITE,false);
        if(latest!=null){JSONObject last=latest;button("Последняя тренировка • "+last.optString("sport"),BLUE,()->{if(last.optJSONObject("outdoor")!=null)showSavedRoute(last);else showAchievement(last);});}
        text("Пропуски датчиков не считаются нулевым пульсом или каденсом. Темп относится только к занятиям с GPS-дистанцией.",13,MUTED,false);
        compactRow(new String[]{"Совет тренера","Рекорды"},new Runnable[]{()->showOutdoorCoach(ski),this::showRecords});softenNewScreen();
    }
    private void addPulseZoneSummary(JSONObject latest,Runnable back){
        int max=prefs.getInt("lab_hrmax",0);text("ПУЛЬСОВЫЕ ЗОНЫ • последняя тренировка",17,BLUE,true);
        button(max>=100&&max<=240?"Настроить ЧССмакс: "+max:"Указать известную ЧССмакс",BLUE,()->{EditText input=new EditText(this);input.setInputType(InputType.TYPE_CLASS_NUMBER);if(max>=100&&max<=240)input.setText(""+max);new AlertDialog.Builder(this).setTitle("Известная максимальная ЧСС").setMessage("Введи ранее известное или рекомендованное специалистом значение. Не выполняй максимальный тест специально.").setView(input).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",(d,x)->{try{int n=Integer.parseInt(input.getText().toString());if(n<100||n>240)throw new IllegalArgumentException();prefs.edit().putInt("lab_hrmax",n).apply();back.run();}catch(Exception e){Toast.makeText(this,"Проверь значение ЧССмакс",Toast.LENGTH_SHORT).show();}}).show();});
        if(max<100||max>240){text("Без известной ЧССмакс зоны не рассчитываются.",13,MUTED,false);return;}
        JSONArray data=latest==null?null:latest.optJSONArray("recent_pulse_samples");int[] count=new int[6];int total=0;
        if(data!=null)for(int i=0;i<Math.min(120,data.length());i++){int zone=RunMetrics.pulseZone(data.optInt(i),max);if(zone>=0){count[zone]++;total++;}}
        if(total==0){text("Нет сохранённых измерений для зон. Появятся после новой тренировки с датчиком.",13,MUTED,false);return;}
        String[] labels={"Ниже 50%","Зона 1 • 50–59%","Зона 2 • 60–69%","Зона 3 • 70–79%","Зона 4 • 80–89%","Зона 5 • от 90%"};
        for(int i=0;i<6;i++)if(count[i]>0)text(labels[i]+" • "+count[i]+" из "+total+" измерений",15,WHITE,false);
        text("Распределение последних до 120 записанных измерений, не время в зонах за всю тренировку. Зоны ориентировочные, не назначение интенсивности.",13,MUTED,false);
    }
    private void showOutdoorCoach(){showOutdoorCoach(false);}
    private void showOutdoorCoach(boolean ski){
        page=3;begin();catalogToolbar(this::showAssistant);heading("ТРЕНЕР • "+(ski?"ЛЫЖИ":"БЕГ"),"Анализ реальных записей • без интернета");
        compactRow(new String[]{"Бег","Лыжи"},new Runnable[]{()->showOutdoorCoach(false),()->showOutdoorCoach(true)});
        JSONArray h=history();long now=System.currentTimeMillis(),week=7L*86400000L,ms=0,previousMs=0;double meters=0,previousMeters=0;int count=0,previousCount=0;JSONObject latest=null;
        for(int i=0;i<h.length();i++){JSONObject j=h.optJSONObject(i);if(j==null||!j.optString("sport").startsWith(ski?"Лыжи":"Бег"))continue;long age=now-j.optLong("date",0);if(age<0)continue;if(latest==null)latest=j;JSONObject data=j.optJSONObject("outdoor");double m=data!=null&&data.optBoolean("gps")?Math.max(0,data.optDouble("meters",0)):0;if(!Double.isFinite(m))m=0;long duration=Math.max(0,j.optLong("duration",0));if(age<week){count++;ms+=duration;meters+=m;}else if(age<2*week){previousCount++;previousMs+=duration;previousMeters+=m;}}
        text("ПОСЛЕДНИЕ 7 ДНЕЙ",18,BLUE,true);text(count+" занятий • "+formatTime(ms),22,YELLOW,true);text(String.format(Locale.ROOT,"GPS-дистанция: %.2f км",meters/1000),17,WHITE,false);
        text("Предыдущие 7 дней: "+previousCount+" занятий • "+formatTime(previousMs),15,MUTED,false);text(String.format(Locale.ROOT,"GPS-дистанция: %.2f км",previousMeters/1000),15,MUTED,false);
        if(latest!=null){JSONObject data=latest.optJSONObject("outdoor");int avg=latest.optInt("avg",0),max=latest.optInt("max",0);text("ПОСЛЕДНЯЯ ТРЕНИРОВКА",18,BLUE,true);text(latest.optString("sport")+" • "+formatTime(latest.optLong("duration")),17,WHITE,false);if(data!=null&&data.optBoolean("gps"))text(OutdoorTracker.summary(data),16,WHITE,false);if(avg>0)text("Пульс: средний "+avg+" • макс. "+max+" уд/мин",16,WHITE,false);else text("Пульс: нет данных датчика",14,MUTED,false);if(ski&&data!=null&&data.optInt("manual_ski_cadence")>0)text("Каденс: "+data.optInt("manual_ski_cadence")+" циклов/мин • ручной замер",15,WHITE,false);}
        int recovery=recoveryState();text("СЛЕДУЮЩЕЕ ЗАНЯТИЕ",18,BLUE,true);
        if(recovery==2){text("Отложи тренировку и оцени самочувствие.",17,0xffff8290,true);button("Самочувствие",YELLOW,this::showRecovery);}
        else if(recovery<0){text("Сначала отметь самочувствие. Без этих данных нельзя подобрать нагрузку.",16,WHITE,false);button("Отметить самочувствие",YELLOW,this::showRecovery);}
        else {boolean easy=recovery==1||(latest!=null&&latest.optInt("effort")==3)||(previousMs>0&&ms>previousMs*1.25);text(easy?"Не увеличивай нагрузку. Выбери короткое спокойное занятие или отдых.":count==0?"Начни с лёгкого занятия и оцени самочувствие после него.":"Сохраняй комфортный темп. Не увеличивай длительность и интенсивность одновременно.",16,WHITE,false);button(ski?"Лыжи • свободный ход":"Бег • свободная тренировка",YELLOW,ski?this::showSki:this::showRunning);button("Подготовка ног и корпуса",BLUE,()->prepareGuide(13));}
        button("История тренировок",BLUE,this::showHistory);button("К помощнику",PURPLE,this::showAssistant);
        text("Советы основаны на сохранённых записях, а не на медицинской оценке. Отсутствующие показания не подменяются расчётными.",13,MUTED,false);
    }
    private ExerciseMedia.Item assistantExercise(String q){
        String normalized=AssistantLogic.normalize(q);ExerciseMedia.Item best=null;int length=0;
        for(ExerciseMedia.Item item:ExerciseMedia.ITEMS){String name=AssistantLogic.normalize(item.name);if(normalized.contains(name)&&name.length()>length){best=item;length=name.length();}}
        if(best!=null)return best;
        String alias=AssistantLogic.alias(normalized);return alias.isEmpty()?null:ExerciseMedia.find(alias);
    }
    private void addAssistantAnswer(String question){
        int intent=AssistantLogic.intent(question);ExerciseMedia.Item item=assistantExercise(question);
        inPanel(PURPLE,()->{text("ТВОЙ ВОПРОС",13,BLUE,true);text(question,16,WHITE,false);text("СОВЕТ ПОМОЩНИКА",17,YELLOW,true);
            if(intent==AssistantLogic.URGENT){answerText("Прекрати нагрузку. При сильной боли в груди, обмороке, выраженной одышке или внезапных неврологических симптомах нужна экстренная помощь. Помощник не может оценить причину или безопасность тренировки.",17,0xffff8290,true);button("Самочувствие",BLUE,this::showRecovery);return;}
            if(intent==AssistantLogic.PAIN){answerText("Не выполняй движение через боль или недомогание. При сохраняющейся или необычной боли обратись к врачу; по переписке нельзя определить причину или подобрать лечение.",17,WHITE,false);button("Самочувствие",BLUE,this::showRecovery);return;}
            if(intent==AssistantLogic.MEDICAL){answerText("Этот помощник не интерпретирует анализы, лекарства, давление или диагнозы и не назначает лечение. Обсуди такие вопросы с врачом.",17,WHITE,false);return;}
            if(item!=null&&(intent==AssistantLogic.TECHNIQUE||intent==AssistantLogic.UNKNOWN)){answerText(item.name,22,WHITE,true);preview(item,164,()->showExercise(item));answerText("Техника: "+item.good,17,WHITE,false);answerText("Ошибки: "+item.bad,16,0xffff8290,false);answerText("Основные мышцы: "+item.main,15,BLUE,true);button("Открыть упражнение",YELLOW,()->showExercise(item));return;}
            if(intent==AssistantLogic.PLAN){int state=recoveryState();if(session){answerText("У тебя уже есть активная тренировка. Сначала заверши её или вернись к текущему занятию.",17,WHITE,false);button("Продолжить тренировку",YELLOW,this::showTimer);return;}if(state==2){answerText("Сегодня силовую тренировку лучше отложить. Сначала оцени симптомы и самочувствие.",17,0xffff8290,true);button("Самочувствие",BLUE,this::showRecovery);return;}answerText(state<0?"Начни с отметки самочувствия.":state==1?"Выбери облегчённую нагрузку.":"Подберём посильный комплекс по месту, времени и известным результатам.",17,WHITE,false);button("Подобрать занятие",YELLOW,this::showCoach);button("Календарь",BLUE,()->showCalendar(0));return;}
            if(intent==AssistantLogic.REST){answerText("Ориентир между посильными силовыми подходами — 60–120 секунд, при необходимости дольше. Не спеши начинать следующий подход, если дыхание не восстановилось.",17,WHITE,false);if(guidedPlan>=0&&guidedRest)answerText("Текущий отдых: "+formatTime(Math.max(0,restUntil-SystemClock.elapsedRealtime()))+".",18,YELLOW,true);if(session)button("К текущей тренировке",BLUE,this::showTimer);else button("Таймер отдыха",BLUE,this::showRestPage);return;}
            if(intent==AssistantLogic.PROGRESS){JSONArray h=history();long now=System.currentTimeMillis(),total=0;int count=0;JSONObject latest=null;for(int i=0;i<h.length();i++){JSONObject j=h.optJSONObject(i);if(j==null)continue;if(latest==null)latest=j;long age=now-j.optLong("date",0);if(age>=0&&age<7L*86400000){count++;total+=Math.max(0,j.optLong("duration",0));}}answerText("За последние 7 дней: "+count+" сохранённых занятий • "+formatTime(total),18,YELLOW,true);if(latest!=null){answerText("Последняя тренировка: "+latest.optString("sport")+" • "+formatTime(latest.optLong("duration")),17,WHITE,false);if(latest.optInt("effort")==3)answerText("Последняя нагрузка отмечена как тяжёлая. Не увеличивай её автоматически.",15,MUTED,false);}else answerText("Пока нет сохранённых результатов.",16,WHITE,false);button("Рекорды и звания",YELLOW,this::showRecords);button("Дневник",BLUE,this::showHistory);return;}
            if(intent==AssistantLogic.NUTRITION){answerText("В дневнике можно записать продукты, порции, воду и вес. Расчёт КБЖУ ориентировочный, а меню не является лечебной диетой.",17,WHITE,false);button("Питание и меню",YELLOW,this::showNutrition);return;}
            if(intent==AssistantLogic.TECHNIQUE){answerText("Укажи название конкретного упражнения — например, подтягивания, брусья, отжимания или ягодичный мост. Можно открыть каталог и выбрать нужное движение.",17,WHITE,false);button("Каталог техники",YELLOW,this::showExercises);return;}
            answerText("Я пока не умею надёжно отвечать на этот вопрос. Выбери одну из тем: техника конкретного упражнения, план тренировки, отдых, прогресс или питание.",17,WHITE,false);
        });
    }
    private void answerText(String message,int size,int color,boolean bold){
        text(message,size,color,bold);
        if(assistantSpeech!=null)assistantSpeech.append(message).append("\n");
    }
    private void speakAssistant(String message){
        if(voice==null||!offlineVoiceReady){Toast.makeText(this,"Установи русский офлайн-голос Android. Ответ доступен текстом.",Toast.LENGTH_LONG).show();return;}
        int limit=Math.min(3000,TextToSpeech.getMaxSpeechInputLength());
        for(int start=0;start<message.length();){int end=Math.min(message.length(),start+limit);if(end<message.length()){int space=message.lastIndexOf(' ',end);if(space>start)end=space;}voice.speak(message.substring(start,end),start==0?TextToSpeech.QUEUE_FLUSH:TextToSpeech.QUEUE_ADD,null,"assistant-"+SystemClock.elapsedRealtime()+"-"+start);start=end;}
    }
    private void showTrainingTip(){
        if(guidedPlan<0)return;ExerciseMedia.Item item=ExerciseMedia.find(currentExercise());String advice=guidedRest?"Отдыхай, пока дыхание не восстановится. Не торопись начинать следующий подход.":item==null?"Двигайся спокойно, оставляй 2–3 повторения в запасе.":item.good+"\n\nИзбегай: "+item.bad;
        new AlertDialog.Builder(this).setTitle("Помощник • "+currentExercise()).setMessage(advice+"\n\nПри боли или необычной одышке остановись. Таймер продолжает отсчёт.").setPositiveButton("К тренировке",null).show();
    }
    private long[] weeklyCoachLoad(){
        JSONArray records=history();long now=System.currentTimeMillis(),week=7L*86400000L;
        long[] result={0,0,0,0,0,Long.MAX_VALUE};long latestDate=0;
        for(int i=0;i<records.length();i++){
            JSONObject j=records.optJSONObject(i);if(j==null)continue;
            long date=j.optLong("date",0),duration=j.optLong("duration",0);
            if(date<=0||date>now||duration<=0)continue;
            long age=now-date;duration=Math.min(duration,24L*3600000);
            if(age<week){result[0]+=duration;result[2]++;}else if(age<2*week){result[1]+=duration;result[3]++;}
            if(date>latestDate){latestDate=date;result[4]=j.optInt("effort",0);result[5]=age;}
        }
        return result;
    }
    private void dailyCoachCard(){
        int ready=recoveryState();long[] load=weeklyCoachLoad();
        boolean reduce=CoachData.reduceToday(ready,(int)load[4],load[5],load[0],load[1],(int)load[2],(int)load[3]);
        inPanel(ready==2?MAGENTA:BLUE,()->{
            text("СЕГОДНЯ • совет тренера",17,YELLOW,true);
            text(load[2]+" занятий за 7 дней • "+formatTime(load[0]),15,WHITE,true);
            text("Предыдущие 7 дней: "+load[3]+" • "+formatTime(load[1]),13,MUTED,false);
            if(session){button("Продолжить тренировку",YELLOW,this::showTimer);return;}
            if(ready<0||ready==2){text(ready<0?"Отметь сон и самочувствие перед выбором нагрузки.":"Сегодня отложи нагрузку и оцени самочувствие.",15,WHITE,false);button("Самочувствие",YELLOW,this::showRecovery);return;}
            text(reduce?"Сегодня лучше короткий лёгкий комплекс или отдых.":"Можно выбрать посильное занятие по своей цели.",15,WHITE,false);
            button("Подобрать занятие",YELLOW,this::showCoach);
        });
    }
    private void showCoach(){
        page=3;begin();heading("ПЕРСОНАЛЬНЫЙ ТРЕНЕР","План по твоим возможностям • 40+");button("Помощник • вопросы и советы",BLUE,this::showAssistant);
        int ready=recoveryState();text(ready<0?"Перед занятием отметь самочувствие.":CoachData.recoveryLabel(ready),19,ready==2?0xffff8290:YELLOW,true);
        button("Отметить самочувствие",BLUE,this::showRecovery);
        text("Где будешь тренироваться?",17,WHITE,true);android.widget.Spinner equipment=trainerChoice(new String[]{"Дома • без снарядов","Турник • без брусьев","Площадка • турник и брусья"},prefs.getInt("coach_equipment",2));
        text("Сколько времени есть?",17,WHITE,true);android.widget.Spinner time=trainerChoice(new String[]{"10–15 минут","20–25 минут","30–40 минут"},prefs.getInt("coach_time",1));
        text("Цель занятия",17,WHITE,true);android.widget.Spinner goal=trainerChoice(new String[]{"Общая форма","Сила","Выносливость"},prefs.getInt("coach_goal",0));
        text("Введи уже известные результаты. Не нужно специально выполнять максимальное число повторений. 0 или пустое поле — результат неизвестен.",15,MUTED,false);
        EditText age=coachField("Возраст, лет","coach_age","40"),pull=coachField("Подтягивания • максимум","coach_pull","Например, 15"),dip=coachField("Брусья • максимум","coach_dip","Например, 20"),push=coachField("Отжимания • максимум","coach_push","Например, 25");
        android.widget.CheckBox easy=new android.widget.CheckBox(this);easy.setTextColor(WHITE);easy.setText("Две последние аналогичные тренировки были лёгкими, оставалось не менее 3 повторений в запасе");content.addView(easy);
        button("СОХРАНИТЬ И ПОДОБРАТЬ НАГРУЗКУ",YELLOW,()->{try{
            int a=optionalInt(age,18,99),p=optionalInt(pull,0,100),d=optionalInt(dip,0,150),u=optionalInt(push,0,200);
            prefs.edit().putInt("coach_age",a).putInt("coach_pull",p).putInt("coach_dip",d).putInt("coach_push",u).putInt("coach_equipment",equipment.getSelectedItemPosition()).putInt("coach_time",time.getSelectedItemPosition()).putInt("coach_goal",goal.getSelectedItemPosition()).apply();showCoachResult(easy.isChecked());
        }catch(Exception e){Toast.makeText(this,"Проверь возраст и количество повторений",Toast.LENGTH_LONG).show();}});
        text("Тренер использует правила подбора нагрузки и записанные результаты. Он не ставит диагнозы и не заменяет тренера или врача.",14,MUTED,false);
        button("Календарь на 12 недель",PURPLE,()->showCalendar(0));button("Личные рекорды",BLUE,this::showRecords);button("На главную",MUTED,this::showHome);
    }
    private void showCoachResult(boolean easy){
        page=3;begin();heading("ТВОЯ ТРЕНИРОВКА","Рекомендация • можно изменить перед стартом");
        int state=recoveryState();if(state==2){text("Отложи тренировку и оцени симптомы. Сегодня приложение не предлагает силовую нагрузку.",20,0xffff8290,true);button("К самочувствию",YELLOW,this::showRecovery);button("Назад",BLUE,this::showCoach);return;}
        int p=prefs.getInt("coach_pull",0),d=prefs.getInt("coach_dip",0),u=prefs.getInt("coach_push",0),equipment=prefs.getInt("coach_equipment",2),time=prefs.getInt("coach_time",1),goal=prefs.getInt("coach_goal",0);
        int id=CoachData.plan(equipment,p,d,u);
        int[] targets=id==3?new int[]{CoachData.target(p,recentMinimums("Подтягивания"),easy&&state==0),CoachData.target(d,recentMinimums("Брусья"),easy&&state==0),6,CoachData.target(u,recentMinimums("Отжимания"),easy&&state==0),6,10}:id==7?new int[]{CoachData.target(p,new int[]{0,0},false),CoachData.target(u,new int[]{0,0},false),6,8}:id==6?new int[]{5,6,6,4,8}:new int[]{3,4,6,6};
        long[] load=weeklyCoachLoad();boolean reduce=CoachData.reduceToday(state,(int)load[4],load[5],load[0],load[1],(int)load[2],(int)load[3]);
        if(state<0){text("Сначала отметь самочувствие, чтобы выбрать нагрузку.",17,YELLOW,true);button("Самочувствие",YELLOW,this::showRecovery);button("Назад",BLUE,this::showCoach);return;}
        if(reduce){for(int i=0;i<targets.length;i++)targets[i]=Math.max(1,targets[i]/2);text("По самочувствию или недавним записям выбран облегчённый вариант: меньше повторений, один круг.",15,YELLOW,true);}
        int lastEffort=latestEffort(guideNames[id]);if(lastEffort==3){for(int i=0;i<targets.length;i++)targets[i]=CoachData.effortTarget(targets[i],lastEffort);text("Последняя аналогичная тренировка была тяжёлой. Предлагаю облегчённый вариант.",15,YELLOW,true);}
        int rest=CoachData.rest(goal,reduce?1:state),rounds=reduce?1:CoachData.effortRounds(CoachData.rounds(time,state,targets.length,rest),lastEffort);
        text(guideNames[id],23,YELLOW,true);text("Кругов: "+rounds+" • отдых "+rest+" с • между кругами 180 с",16,BLUE,true);
        int estimate=(CoachData.estimatedSeconds(targets.length,rounds,rest)+59)/60;text("Ориентировочно "+estimate+" мин с разминкой и заминкой. Фактическое время зависит от темпа. Если времени мало, сократи число упражнений, а не разминку или отдых.",14,MUTED,false);
        for(int i=0;i<targets.length;i++){final String name=guidePlans[id][i];final ExerciseMedia.Item item=ExerciseMedia.find(name);final int count=targets[i];inPanel(BLUE,()->{text(name+" — "+count+" повт.",17,WHITE,true);preview(item,140,()->showExercise(item));if(item!=null)button("Техника упражнения",BLUE,()->showExercise(item));});}
        text("Оставляй 2–3 повторения в запасе. При дискомфорте замени или пропусти упражнение. Повышение нагрузки — только после твоего подтверждения.",15,MUTED,false);
        button("ОТКРЫТЬ ГОТОВЫЙ КОМПЛЕКС",YELLOW,()->prepareCircuit(id,targets,rounds,rest));
        button("Изменить данные",BLUE,this::showCoach);button("На главную",MUTED,this::showHome);
    }
    private java.time.LocalDate planStart(){
        try{return java.time.LocalDate.parse(prefs.getString("coach_calendar_start",today()));}catch(Exception e){return java.time.LocalDate.now();}
    }
    private java.util.HashSet<String> trainingDays(){
        java.util.HashSet<String> days=new java.util.HashSet<>();JSONArray list=history();java.text.SimpleDateFormat fmt=new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.ROOT);
        for(int i=0;i<list.length();i++){JSONObject j=list.optJSONObject(i);if(j!=null&&j.optLong("date")>0&&j.optLong("duration")>=60000)days.add(fmt.format(new java.util.Date(j.optLong("date"))));}return days;
    }
    private void showCalendar(int week){
        page=3;begin();heading("КАЛЕНДАРЬ ТРЕНИРОВОК","12 недель • чередование нагрузки и отдыха");
        java.time.LocalDate start=planStart(),now=java.time.LocalDate.now();if(!prefs.contains("coach_calendar_start"))prefs.edit().putString("coach_calendar_start",start.toString()).apply();
        final int index=Math.max(0,Math.min(11,week));int cur=(int)Math.max(0,Math.min(11,java.time.temporal.ChronoUnit.DAYS.between(start,now)/7));java.util.HashSet<String> days=trainingDays();
        text("Неделя "+(index+1)+" из 12 • "+(CoachData.lightWeek(index)?"облегчённая":"основная"),23,YELLOW,true);
        compactRow(new String[]{"‹ Неделя","Текущая","Неделя ›"},new Runnable[]{()->showCalendar(index-1),()->showCalendar(cur),()->showCalendar(index+1)});
        String[] labels={"Силовая тренировка","Восстановление","Лёгкая аэробная тренировка","Отдых","Силовая тренировка","Прогулка","Отдых"};
        for(int i=0;i<7;i++){final int day=i;java.time.LocalDate date=start.plusDays(index*7L+i);boolean logged=days.contains(date.toString());inPanel(date.equals(now)?YELLOW:BLUE,()->{text(date.format(java.time.format.DateTimeFormatter.ofPattern("EEE, dd.MM",new Locale("ru")))+" • "+(logged?"есть запись в дневнике":date.equals(now)?"сегодня":""),15,BLUE,true);text(labels[day],20,WHITE,true);text(day==0||day==4?(CoachData.lightWeek(index)?"1 лёгкий круг, без увеличения нагрузки":"1–2 посильных круга, без отказа"):day==2?(CoachData.lightWeek(index)?"10–15 мин в лёгком темпе":"15–25 мин в разговорном темпе"):day==5?"10–20 мин, если комфортно":"Отдых или лёгкая подвижность",15,MUTED,false);
            if(date.equals(now)&&!logged){if(day==0||day==4)button("Подобрать силовой круг",YELLOW,this::showCoach);else if(day==2)compactRow(new String[]{"Бег","Лыжи","Ходьба"},new Runnable[]{this::showRunning,this::showSki,()->showSport("Ходьба")});else button("Самочувствие",BLUE,this::showRecovery);}
        });}
        text("Расписание рекомендательное. Запись в дневнике означает, что в этот день была сохранена тренировка, а не обязательно выполнен именно этот план. Нагрузку повышай только при хорошем восстановлении.",14,MUTED,false);
        button("Начать новый план с сегодняшнего дня",PURPLE,()->new AlertDialog.Builder(this).setMessage("Начать календарь заново? Дневник и рекорды останутся.").setNegativeButton("Отмена",null).setPositiveButton("Начать",(d,x)->{prefs.edit().putString("coach_calendar_start",today()).apply();showCalendar(0);}).show());
        button("На главную",YELLOW,this::showHome);
    }
    private void showRecords(){
        page=3;begin();heading("ЛИЧНЫЕ РЕКОРДЫ","Только записанные результаты • без выдуманных показателей");
        JSONArray list=history();int days=trainingDays().size(),rank=CoachData.rank(days);String[] titles={"Новобранец","Боец","Атлет","Мастер","Легенда АНТИСКУФА"};int[] levels={0,5,15,30,60};
        inPanel(YELLOW,()->{text("♛ "+titles[rank],28,YELLOW,true);text("Дней с тренировками в доступном дневнике: "+days,17,WHITE,true);if(rank<4){text("До следующего звания: "+Math.max(0,levels[rank+1]-days)+" тренировочных дней",15,BLUE,false);ProgressBar b=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);b.setMax(levels[rank+1]-levels[rank]);b.setProgress(days-levels[rank]);b.setProgressTintList(android.content.res.ColorStateList.valueOf(YELLOW));content.addView(b);}});
        java.util.TreeMap<String,Integer> best=new java.util.TreeMap<>();double longest=0,fast=Double.POSITIVE_INFINITY;long longestTime=0;int maxRounds=0;
        for(int i=0;i<list.length();i++){JSONObject j=list.optJSONObject(i);if(j==null)continue;longestTime=Math.max(longestTime,j.optLong("duration"));maxRounds=Math.max(maxRounds,j.optInt("rounds"));JSONArray log=j.optJSONArray("exercise_log");if(log!=null)for(int n=0;n<log.length();n++){JSONObject s=log.optJSONObject(n);if(s!=null&&!s.optString("exercise").isEmpty()&&s.optInt("count")>0)best.merge(s.optString("exercise")+(s.optString("unit").equals("сек")?" (с)":" (повт.)"),s.optInt("count"),Math::max);}
            JSONObject o=j.optJSONObject("outdoor");if(o!=null&&o.optBoolean("gps")&&j.optString("sport").startsWith("Бег")){double meters=o.optDouble("meters",0);long dur=j.optLong("duration");if(Double.isFinite(meters)&&meters>0){longest=Math.max(longest,meters);if(meters>=1000&&dur>0)fast=Math.min(fast,dur/meters);}}}
        text("СИЛОВЫЕ РЕКОРДЫ • один подход",19,BLUE,true);if(best.isEmpty())text("Пока нет записанных подходов. Выполни комплекс и сохрани фактические повторения.",15,MUTED,false);for(java.util.Map.Entry<String,Integer> v:best.entrySet())text(v.getKey()+" — "+v.getValue(),18,WHITE,true);
        text("Кругов за тренировку: "+maxRounds,18,YELLOW,true);text("Самая длительная тренировка: "+formatTime(longestTime),18,WHITE,true);
        text("БЕГОВЫЕ РЕКОРДЫ",19,BLUE,true);text(longest>0?String.format(new Locale("ru"),"Самый длинный маршрут: %.2f км",longest/1000):"Нет записанных маршрутов бега",18,WHITE,true);
        text(Double.isFinite(fast)?"Лучший средний темп маршрута от 1 км: "+WorkoutLogic.pace(fast)+" мин/км":"Нет подходящих данных о темпе",17,WHITE,false);
        text("Звания зависят от регулярности, а не от величины нагрузки. Рекорды рассчитаны по доступной истории (до 200 тренировок), а силовые результаты вводятся вручную.",14,MUTED,false);
        button("Испытания • регулярность",PURPLE,this::showConsistencyChallenges);
        button("К дневнику",YELLOW,this::showHistory);button("На главную",BLUE,this::showHome);
    }
    private void showConsistencyChallenges(){
        page=3;begin();catalogToolbar(this::showRecords);heading("ИСПЫТАНИЯ","Не на скорость, а на регулярность");
        java.util.HashSet<String> days=trainingDays();java.time.LocalDate now=java.time.LocalDate.now();int week=0,month=0;
        for(int i=0;i<30;i++)if(days.contains(now.minusDays(i).toString())){month++;if(i<7)week++;}
        challengeCard("Первый шаг",days.isEmpty()?0:1,1);
        challengeCard("Ритм недели",week,2);
        challengeCard("Месяц движения",month,8);
        text("Учитываются дни с сохранённой тренировкой от минуты, а не количество подходов. Не тренируйся через боль или усталость ради звания.",14,MUTED,false);
        button("Мои рекорды",BLUE,this::showRecords);softenNewScreen();
    }
    private void challengeCard(String name,int done,int target){
        inPanel(done>=target?YELLOW:BLUE,()->{text((done>=target?"♛ ":"")+name,20,WHITE,true);text(Math.min(done,target)+" / "+target+" тренировочных дней",15,YELLOW,true);
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(target);bar.setProgress(Math.min(done,target));bar.setProgressTintList(android.content.res.ColorStateList.valueOf(YELLOW));content.addView(bar,new LinearLayout.LayoutParams(-1,dp(12)));});
    }
    private void showPlan(){
        page=3;begin();heading("План на сегодня",today()+" • "+done()+" из 5");
        String[] steps={"Разминка 5–10 минут","Основная тренировка в комфортном темпе","Заминка и лёгкая растяжка","Вода и восстановление","Отметить результат в дневнике"};
        for(int i=0;i<steps.length;i++){final int index=i;boolean checked=prefs.getBoolean(planKey(i),false);button((checked?"✓  ":"○  ")+steps[i],checked?YELLOW:BLUE,()->{prefs.edit().putBoolean(planKey(index),!checked).apply();showPlan();});}
        button("ПЕРСОНАЛЬНЫЙ ТРЕНЕР",YELLOW,this::showCoach);button("Календарь тренировок",BLUE,()->showCalendar(0));button("Самочувствие и восстановление",PURPLE,this::showRecovery);button("Выбрать спорт",YELLOW,this::showSports);button("На главную",MUTED,this::showHome);
    }
    private void catalogToolbar(Runnable back){
        catalogBack=back;
        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(8),dp(3),dp(8),dp(3));bar.setBackgroundColor(0xff11162c);
        TextView arrow=heroLabel("‹",32,YELLOW,false);arrow.setContentDescription("Назад");arrow.setBackground(shape(0xff1a2037,BLUE));bar.addView(arrow,new LinearLayout.LayoutParams(dp(54),dp(48)));arrow.setOnClickListener(v->onBackPressed());
        TextView label=heroLabel("Назад",16,WHITE,false);bar.addView(label,new LinearLayout.LayoutParams(0,dp(48),1));label.setGravity(Gravity.CENTER_VERTICAL);label.setPadding(dp(12),0,0,0);label.setOnClickListener(v->onBackPressed());
        TextView home=heroLabel("⌂",24,BLUE,false);home.setContentDescription("На главную");bar.addView(home,new LinearLayout.LayoutParams(dp(50),dp(48)));home.setOnClickListener(v->showHome());
        shell.addView(bar,0,new LinearLayout.LayoutParams(-1,-2));
    }
    private void showExercises(){showExerciseIndex(this::showHome);}
    private void showExerciseIndex(Runnable parent){
        page=3;begin();catalogToolbar(parent);heading("КАТАЛОГ УПРАЖНЕНИЙ","Выбери категорию — сразу откроются упражнения");
        String[] categories={"Турник","Брусья","Отжимания","Ноги","Корпус","Кардио","Беговые","Лыжные","Зал"};
        String[] photos={"pull","dip","push","squat","bridge","walk","run","skate","gympress"};
        for(int i=0;i<categories.length;i++){final String cat=categories[i];final int count=categoryCount(cat);sportTile(cat,count+" • в каталоге","motion/"+photos[i]+".jpg",i%2==0?BLUE:PURPLE,()->showExerciseCategory(cat,()->showExerciseIndex(parent),0));}
        button("КАРТА МЫШЦ",YELLOW,this::showMuscleMap);
        button("Все упражнения",BLUE,()->showExerciseCategory("Все",()->showExerciseIndex(parent),0));
        button("Все 3D-анимации",PURPLE,()->showExerciseCategory("Анимации",()->showExerciseIndex(parent),0));
        navBar(1);
    }
    private boolean hasPhotoMotion(ExerciseMedia.Item item){
        if(item==null)return false;
        if(assetExists("motion/"+item.id+".gif"))return true;
        for(String base:ExerciseMedia.Player.DIRS){
            String path=base+"/"+item.id+"/";
            if(assetExists(path+"0.jpg")&&assetExists(path+"1.jpg"))return true;
        }
        return false;
    }
    private boolean inCategory(ExerciseMedia.Item item,String category){
        return "Все".equals(category)||"Анимации".equals(category)||category.equals(item.category);
    }
    private int categoryCount(String category){int count=0;for(ExerciseMedia.Item item:ExerciseMedia.ITEMS)if(inCategory(item,category))count++;return count;}
    private void showExerciseCategory(String category){showExerciseCategory(category,this::showExercises,0);}
    private void showExerciseCategory(String category,Runnable parent,int scrollY){
        page=3;begin();catalogToolbar(parent);heading(category.equals("Все")?"ВСЕ УПРАЖНЕНИЯ":category.equals("Анимации")?"АНИМАЦИИ":category.toUpperCase(new Locale("ru")),categoryCount(category)+" • упражнения и техника");
        final ScrollView current=catalogScroll;
        if(category.equals("Все")||category.equals("Анимации")){
            compactRow(new String[]{"По разделам","По мышцам"},new Runnable[]{this::showExercises,this::showMuscleMap});
        }
        for(ExerciseMedia.Item item:ExerciseMedia.ITEMS){if(!inCategory(item,category))continue;
            inPanel(BLUE,()->{
                text(item.name,22,WHITE,true);text(item.main,15,0xff9bf8c2,true);
                Runnable open=()->{int position=current.getScrollY();showExercise(item,()->showExerciseCategory(category,parent,position));};
                preview(item,180,open);
                button("▶ 3D • "+item.name,PURPLE,open);
            });
        }
        if(category.equals("Турник")||category.equals("Брусья")||category.equals("Отжимания"))button("КРУГОВАЯ ТРЕНИРОВКА",YELLOW,()->prepareGuide(3));
        if(scrollY>0)current.post(()->{if(catalogScroll==current)current.scrollTo(0,scrollY);});
        button("К категориям",BLUE,this::showExercises);
    }
    private void muscleText(ExerciseMedia.Item item){
        if(item==null)return;inPanel(BLUE,()->{text("РАБОТАЮЩИЕ МЫШЦЫ",18,WHITE,true);text("● Основные: "+item.main,17,0xff36e386,true);text("● Вспомогательные: "+item.extra,16,YELLOW,false);text("Цветом выделены группы мышц, участвующие в упражнении. Это не измерение нагрузки.",13,MUTED,false);});
    }
    private void addMotion(ExerciseMedia.Item item,int height){
        if(item==null)return;
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        content.addView(box,new LinearLayout.LayoutParams(-1,-2));
        boolean photos=hasPhotoMotion(item)||assetExists("motion/"+item.id+".jpg")||assetExists("frames/"+item.id+"/0.jpg");
        showPlayer(box,item,height,false,photos);
    }
    private void showPlayer(LinearLayout box,ExerciseMedia.Item item,int height,boolean photo,boolean available){
        LinearLayout parent=content;
        box.removeAllViews();
        content=box;
        try{
            if(available)compactRow(new String[]{photo?"3D":"✓ 3D",photo?"✓ Фото":"Фото"},new Runnable[]{
                ()->{if(photo)showPlayer(box,item,height,false,true);},
                ()->{if(!photo)showPlayer(box,item,height,true,true);}
            });
            if(photo){photoMotion(item,height);return;}
            android.widget.SeekBar bar=new android.widget.SeekBar(this);
            bar.setContentDescription("Фаза упражнения");
            bar.setMax(1000);
            CoachView model=new CoachView(this,item.id,bar,()->{
                if(!box.isAttachedToWindow())return;
                if(Build.VERSION.SDK_INT>=28){
                    box.removeAllViews();
                    box.addView(new MotionTile(this,item.id),new LinearLayout.LayoutParams(-1,dp(height)));
                    if(available){Button back=new Button(this);back.setText("Фото");back.setOnClickListener(v->showPlayer(box,item,height,true,true));box.addView(back);}
                }else if(available)showPlayer(box,item,height,true,true);
                else{
                    box.removeAllViews();
                    TextView warning=heroLabel("3D недоступно на этом устройстве. Ниже — разбор техники.",16,WHITE,false);
                    box.addView(warning);
                }
            });
            box.addView(model,new LinearLayout.LayoutParams(-1,dp(height)));
            TextView hint=text("3D  •  проведи по спортсмену для поворота",13,MUTED,false);
            hint.setGravity(Gravity.CENTER);
            box.addView(bar,new LinearLayout.LayoutParams(-1,dp(36)));
            LinearLayout row=new LinearLayout(this);
            box.addView(row,new LinearLayout.LayoutParams(-1,-2));
            TextView play=playerButton(row,"Ⅱ 3D",YELLOW,1.44f);
            TextView speed=playerButton(row,"1×",BLUE,.95f);
            TextView back=playerButton(row,"‹",WHITE,.76f);
            TextView next=playerButton(row,"›",WHITE,.76f);
            TextView reset=playerButton(row,"Ракурс",BLUE,1.39f);
            back.setContentDescription("Предыдущая фаза");
            next.setContentDescription("Следующая фаза");
            reset.setContentDescription("Вернуть начальный ракурс");
            Runnable sync=()->play.setText(model.isPlaying()?"Ⅱ 3D":"▶ 3D");
            play.setOnClickListener(v->{model.toggle();sync.run();});
            play.setContentDescription("Пауза или запуск 3D-анимации");
            model.setOnClickListener(v->play.performClick());
            speed.setOnClickListener(v->{model.speed();speed.setText(model.isSlow()?"½×":"1×");});
            reset.setOnClickListener(v->model.reset());
            back.setOnClickListener(v->{model.step(-1);sync.run();});
            next.setOnClickListener(v->{model.step(1);sync.run();});
            bar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener(){
                public void onProgressChanged(android.widget.SeekBar b,int v,boolean user){
                    if(user){model.seek(v/(double)b.getMax());sync.run();}
                }
                public void onStartTrackingTouch(android.widget.SeekBar b){}
                public void onStopTrackingTouch(android.widget.SeekBar b){}
            });
        }finally{content=parent;}
    }
    private TextView playerButton(LinearLayout row,String label,int color,float weight){
        TextView t=heroLabel(label,label.equals("‹")||label.equals("›")?25:14,color,false);
        t.setBackground(shape(0xff171c35,color));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),weight);
        lp.setMargins(dp(2),dp(2),dp(2),dp(4));row.addView(t,lp);
        return t;
    }
    private void photoMotion(ExerciseMedia.Item item,int height){
        if(!hasPhotoMotion(item)){
            if(assetExists("motion/"+item.id+".jpg")||assetExists("frames/"+item.id+"/0.jpg")){
                ImageView image=new ImageView(this);
                try(InputStream in=LegacyMedia.open(this,assetExists("motion/"+item.id+".jpg")?"motion/"+item.id+".jpg":"frames/"+item.id+"/0.jpg")){image.setImageBitmap(BitmapFactory.decodeStream(in));}catch(Exception ignored){}
                image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                content.addView(image,new LinearLayout.LayoutParams(-1,dp(height)));
                text("Оригинальная фотография техники",13,MUTED,false);
            }else text("Фотографическая анимация пока не подготовлена. Техника упражнения — ниже.",14,MUTED,false);
            return;
        }
        ExerciseMedia.Player player=new ExerciseMedia.Player(this,item.id);
        content.addView(player,new LinearLayout.LayoutParams(-1,dp(height)));
        compactRow(new String[]{"Пауза / пуск","Скорость ½ / 1×"},new Runnable[]{player::toggle,player::speed});
        if(height>=180){
            android.widget.SeekBar bar=new android.widget.SeekBar(this);
            bar.setContentDescription("Фаза движения");bar.setMax(100);
            bar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener(){
                public void onProgressChanged(android.widget.SeekBar b,int v,boolean user){if(user)player.seek(v);}
                public void onStartTrackingTouch(android.widget.SeekBar b){}
                public void onStopTrackingTouch(android.widget.SeekBar b){}
            });
            content.addView(bar,new LinearLayout.LayoutParams(-1,dp(38)));
        }
        if(player.hasFrames())compactRow(new String[]{"‹ Кадр","Кадр ›"},new Runnable[]{()->player.step(-1),()->player.step(1)});
        if(player.hasSmooth())button("Плавные / оригинальные кадры",BLUE,player::mode);
        if(player.hasFrames())button("Линии суставов: вкл. / выкл.",BLUE,player::toggleGuides);
    }
    private void showExercise(ExerciseMedia.Item item){if(item==null){showExercises();return;}showExercise(item,()->showExerciseCategory(item.category));}
    private void showExercise(ExerciseMedia.Item item,Runnable parent){
        if(item==null){showExercises();return;}
        page=3;begin();catalogToolbar(parent);heading(item.name,"Техника движения");addMotion(item,310);muscleText(item);
        inPanel(BLUE,()->{text("✓ ПРАВИЛЬНО",20,0xff36e386,true);text(item.good,17,WHITE,false);});
        inPanel(0xffff515b,()->{text("✕ НЕПРАВИЛЬНО",20,0xffff8290,true);text(item.bad,17,WHITE,false);});
        addRestControls();button("Готовые программы",YELLOW,this::showGuidePlans);button("Задать вопрос помощнику",PURPLE,()->showAssistantQuestion("Техника "+item.name));button("К списку упражнений",BLUE,parent);button("Все анимации",PURPLE,()->showExerciseCategory("Анимации"));if(session)button("К текущей тренировке",YELLOW,this::showTimer);button("На главную",MUTED,this::showHome);
    }
    private class MuscleMap extends View{
        private final String group;private final Paint p=new Paint(3);
        MuscleMap(String group){super(MainActivity.this);this.group=group;setContentDescription("Схема мышц: "+group);}
        @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.translate(getWidth()/2f,dp(4));float scale=Math.min(getWidth()/120f,(getHeight()-dp(8))/120f);c.scale(scale,scale);p.setColor(0xff5b5980);c.drawCircle(0,10,9,p);p.setStrokeWidth(12);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(-20,25,-30,63,p);c.drawLine(20,25,30,63,p);c.drawLine(-9,69,-14,113,p);c.drawLine(9,69,14,113,p);p.setColor(group.equals("back")?0xff36e386:group.equals("chest")?0xffff515b:0xff5b5980);c.drawRoundRect(-21,22,21,49,10,10,p);p.setColor(group.equals("core")?YELLOW:0xff5b5980);c.drawRoundRect(-14,50,14,69,5,5,p);if(group.equals("legs")){p.setColor(YELLOW);c.drawLine(-9,74,-12,94,p);c.drawLine(9,74,12,94,p);}c.restore();}
    }
    private JSONArray history(){try{return new JSONArray(prefs.getString("history","[]"));}catch(Exception e){return new JSONArray();}}
    private boolean saveHistory(long duration){
        try{JSONArray previous=history(),next=new JSONArray();JSONObject item=new JSONObject();item.put("sport",sport);item.put("date",System.currentTimeMillis());item.put("duration",duration);item.put("avg",pulseCount==0?0:Math.round((double)pulseSum/pulseCount));item.put("max",pulseMax);if(!samples.isEmpty()){JSONArray recentPulse=new JSONArray();for(int sample:samples)if(sample>=20&&sample<=250)recentPulse.put(sample);item.put("recent_pulse_samples",recentPulse);}if(isOutdoorSport()){JSONObject data=outdoor.snapshot(duration);if(sport.startsWith("Лыжи")&&skiCadence>0)data.put("manual_ski_cadence",skiCadence);item.put("outdoor",data);}if(guidedPlan>=0){item.put("sets",guidedSetsDone);item.put("reps",guidedRepsDone);item.put("exercise_log",guideLog);if(guidedPlan>=3){item.put("rounds",guidedSetsDone/guidePlans[guidedPlan].length);item.put("planned_rounds",circuitRounds);}}int number=prefs.getInt("workout_count",previous.length())+1;item.put("motivation_number",number);next.put(item);for(int i=0;i<Math.min(previous.length(),199);i++){JSONObject old=previous.optJSONObject(i);if(old!=null)next.put(old);}if(prefs.edit().putInt("workout_count",number).putString("history",next.toString()).commit())return true;}catch(Exception ignored){}Toast.makeText(this,"Не удалось сохранить тренировку. Повтори попытку.",Toast.LENGTH_LONG).show();return false;
    }
    private void addLatestAchievement(){
        JSONObject j=history().optJSONObject(0);if(j!=null)addAchievement(j);
    }
    private Bitmap pendingCard;
    private boolean pendingCardShare,exportBusy;
    private Bitmap renderCard(JSONObject result,String caption,String author,boolean personal){
        Bitmap art=null;
        if(personal){
            if(result!=null&&!result.has("outdoor"))art=selectedPhoto("training");
            if(art==null)art=assetBitmap("personal/face.jpg");
            if(art==null)art=localBitmap("face.jpg");
            if(art==null)art=assetBitmap("personal/motivation.jpg");
        }
        String title=result==null?"МОТИВАЦИЯ":result.optString("sport","Тренировка");
        ArrayList<String> metrics=new ArrayList<>();
        if(result!=null){
            metrics.add("Время  "+formatTime(Math.max(0,result.optLong("duration"))));
            JSONObject o=result.optJSONObject("outdoor");if(o!=null){double m=o.optDouble("meters",0);long d=result.optLong("duration");if(o.optBoolean("gps")&&Double.isFinite(m)&&m>0){metrics.add(String.format(Locale.ROOT,"Дистанция  %.2f км",m/1000));if(m>=50&&d>0)metrics.add("Темп  "+WorkoutLogic.pace(d/m)+" мин/км");}}
            if(result.has("sets"))metrics.add("Подходы  "+result.optInt("sets")+"  •  Повторения  "+result.optInt("reps"));
            if(result.optInt("avg")>0)metrics.add("Средний пульс  "+result.optInt("avg")+" уд/мин");
        }
        long date=result==null?System.currentTimeMillis():result.optLong("date",System.currentTimeMillis());
        if(art==null){
            String key=title.toLowerCase(new Locale("ru"));
            String file=key.contains("лыж")?"ski":key.contains("бег")||key.contains("ходьб")?"run":key.contains("отжим")||key.contains("груд")?"push":"pull";
            if(key.contains("ног")||key.contains("присед"))file="squat";
            if(key.contains("зал")||key.contains("жим ")||key.contains("гантел"))file="gym";
            if(result==null)file=caption.startsWith("«")?"ski":"run";
            art=assetBitmap("cards/"+file+".png");
        }
        return StatusCard.render(art,title,metrics,caption,author,new java.text.SimpleDateFormat("dd.MM.yyyy",Locale.ROOT).format(new java.util.Date(date)));
    }
    private void previewCard(JSONObject result,String caption,String author){
        Bitmap card=renderCard(result,caption,author,true);
        ImageView image=new ImageView(this);image.setImageBitmap(card);image.setAdjustViewBounds(true);image.setScaleType(ImageView.ScaleType.FIT_CENTER);image.setMaxHeight(dp(440));image.setContentDescription("Предпросмотр карточки для статуса");
        new AlertDialog.Builder(this).setTitle("Карточка АНТИСКУФ").setView(image).setNegativeButton("Закрыть",null).setPositiveButton("В галерею",(d,w)->exportCard(card,false)).setNeutralButton("Поделиться",(d,w)->exportCard(card,true)).show();
    }
    private void exportCard(Bitmap card,boolean share){
        if(exportBusy){Toast.makeText(this,"Сохраняю предыдущую картинку…",Toast.LENGTH_SHORT).show();return;}
        if(Build.VERSION.SDK_INT<29){pendingCard=card;pendingCardShare=share;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("image/png").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,"ANTISKUF-"+System.currentTimeMillis()+".png");try{startActivityForResult(i,EXPORT_CARD);}catch(Exception e){pendingCard=null;Toast.makeText(this,"Не удалось открыть сохранение",Toast.LENGTH_LONG).show();}return;}
        exportBusy=true;new Thread(()->{
            Uri uri=null;try{
                android.content.ContentValues values=new android.content.ContentValues();values.put(android.provider.MediaStore.Images.Media.DISPLAY_NAME,"ANTISKUF-"+System.currentTimeMillis()+".png");values.put(android.provider.MediaStore.Images.Media.MIME_TYPE,"image/png");values.put(android.provider.MediaStore.Images.Media.RELATIVE_PATH,"Pictures/ANTISKUF");values.put(android.provider.MediaStore.Images.Media.IS_PENDING,1);
                uri=getContentResolver().insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,values);if(uri==null)throw new java.io.IOException();
                writeCard(uri,card);values.clear();values.put(android.provider.MediaStore.Images.Media.IS_PENDING,0);if(getContentResolver().update(uri,values,null,null)<=0)throw new java.io.IOException();
                final Uri saved=uri;runOnUiThread(()->{exportBusy=false;if(!isFinishing()&&!isDestroyed()){Toast.makeText(this,"Сохранено в галерее • Pictures/ANTISKUF",Toast.LENGTH_SHORT).show();if(share)shareCard(saved);}});
            }catch(Exception e){if(uri!=null)try{getContentResolver().delete(uri,null,null);}catch(Exception ignored){}runOnUiThread(()->{exportBusy=false;if(!isFinishing())Toast.makeText(this,"Не удалось сохранить карточку",Toast.LENGTH_LONG).show();});}
        },"antiskuf-card-export").start();
    }
    private void writeCard(Uri uri,Bitmap card)throws java.io.IOException{try(java.io.OutputStream out=getContentResolver().openOutputStream(uri)){if(out==null||!card.compress(Bitmap.CompressFormat.PNG,100,out))throw new java.io.IOException();}}
    private void shareCard(Uri uri){try{Intent i=new Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);i.setClipData(android.content.ClipData.newRawUri("АНТИСКУФ",uri));startActivity(Intent.createChooser(i,"Поделиться карточкой"));}catch(Exception e){Toast.makeText(this,"Карточка сохранена, но не удалось открыть отправку",Toast.LENGTH_LONG).show();}}
    private void quoteCard(MotivationData.Quote q){
        inPanel(MAGENTA,()->{
            text("СЛОВА, КОТОРЫЕ ОСТАЮТСЯ",14,BLUE,true);
            text("«"+q.ru+"»",23,WHITE,true);text(q.author,17,YELLOW,true);
            text(q.origin,13,MUTED,false);text("Перевод на русский язык",12,MUTED,false);
            button("Сохранить цитату в галерею",YELLOW,()->exportCard(renderCard(null,"«"+q.ru+"»",q.author+" • "+q.origin,false),false));
            button("Цитата с фото • поделиться",BLUE,()->previewCard(null,"«"+q.ru+"»",q.author+" • "+q.origin));
            button("Источник цитаты",BLUE,()->{try{startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(q.url)));}catch(Exception e){Toast.makeText(this,"Не удалось открыть источник",Toast.LENGTH_SHORT).show();}});
        });
    }
    private int latestEffort(String name){
        JSONArray a=history();long now=System.currentTimeMillis();for(int i=0;i<a.length();i++){JSONObject j=a.optJSONObject(i);if(j==null||!name.equals(j.optString("sport")))continue;long age=now-j.optLong("date",0);if(age<0||age>14L*86400000)return 0;return j.optInt("effort",0);}return 0;
    }
    private void saveEffort(JSONObject item,int rating){
        try{JSONArray a=history();long date=item.optLong("date",-1);int number=item.optInt("motivation_number",-1);for(int i=0;i<a.length();i++){JSONObject row=a.optJSONObject(i);if(row==null||row.optLong("date",-2)!=date||row.optInt("motivation_number",-2)!=number)continue;row.put("effort",rating);if(!prefs.edit().putString("history",a.toString()).commit())throw new java.io.IOException();Toast.makeText(this,"Оценка сохранена",Toast.LENGTH_SHORT).show();showAchievement(row);return;}throw new java.io.IOException();
        }catch(Exception ex){Toast.makeText(this,"Не удалось сохранить оценку",Toast.LENGTH_SHORT).show();}
    }
    private void addEffortCard(JSONObject j){
        if(j==null)return;
        inPanel(PURPLE,()->{text("КАК ПРОШЛА ТРЕНИРОВКА?",18,BLUE,true);int rating=j.optInt("effort",0);text(rating==1?"Твоя оценка: легко":rating==2?"Твоя оценка: умеренно":rating==3?"Твоя оценка: тяжело":"Отметь субъективную нагрузку",16,WHITE,false);
            compactRow(new String[]{"Легко","Умеренно","Тяжело"},new Runnable[]{()->saveEffort(j,1),()->saveEffort(j,2),()->saveEffort(j,3)});text("Если аналогичная тренировка была тяжёлой, тренер предложит облегчённую нагрузку. При боли, необычной одышке или головокружении остановись и оцени самочувствие.",13,MUTED,false);});
    }
    private void addAchievement(JSONObject j){
        int n=j.optInt("motivation_number",0);long date=j.optLong("date",0);int seed=n>0?n:(int)(date/86400000L);
        button("Сохранить итог в галерею",YELLOW,()->exportCard(renderCard(j,MotivationData.closing(seed),"АНТИСКУФ",false),false));
        button("Предпросмотр с фото и отправка",BLUE,()->previewCard(j,MotivationData.closing(seed),"АНТИСКУФ"));
        addEffortCard(j);
        inPanel(YELLOW,()->{text("♛ ТЫ СДЕЛАЛ ЭТО!",30,YELLOW,true);
            text(n>0?"СОХРАНЁННАЯ ТРЕНИРОВКА № "+n:"СОХРАНЁННАЯ ТРЕНИРОВКА",14,BLUE,true);
            text(j.optString("sport")+" • "+formatTime(j.optLong("duration")),21,WHITE,true);
            if(j.has("sets"))text("Подходы • "+j.optInt("sets")+"     Повторения • "+j.optInt("reps"),18,YELLOW,true);
            JSONObject o=j.optJSONObject("outdoor");if(o!=null)text(OutdoorTracker.summary(o),17,BLUE,true);
            text(MotivationData.title(j.optString("sport")),23,WHITE,true);
            text(MotivationData.article(j.optString("sport"),seed),17,WHITE,false);
            text(MotivationData.closing(seed),18,YELLOW,true);
        });
        quoteCard(MotivationData.quote(seed));
        button("Вся мотивация",PURPLE,this::showMotivation);
    }
    private void showAchievement(JSONObject j){if(j==null){showHistory();return;}page=3;begin();heading("МОЯ ПОБЕДА","Твой результат, твоя история");addAchievement(j);addMotivationPoster();button("К дневнику",YELLOW,this::showHistory);button("На главную",BLUE,this::showHome);}
    private void addMotivationPoster(){
        Bitmap art=assetBitmap("personal/motivation.jpg");
        if(art==null){if(packReady())showLocalPhoto("face.jpg");return;}
        ImageView poster=new ImageView(this);poster.setImageBitmap(art);poster.setAdjustViewBounds(true);poster.setScaleType(ImageView.ScaleType.FIT_CENTER);poster.setBackground(shape(0xff080f24,BLUE));poster.setClipToOutline(true);poster.setContentDescription("АНТИСКУФ. Поставь цель и двигайся к ней! Жизнь только начинается!");content.addView(poster,new LinearLayout.LayoutParams(-1,-2));
        button("Сохранить оригинал плаката",BLUE,()->exportCard(art,false));
    }
    private void showMotivation(){
        page=3;begin();heading("МОТИВАЦИЯ","Дисциплина • характер • движение");navBar(3);
        addMotivationPoster();
        button("Сохранить мотивацию в галерею",YELLOW,()->exportCard(renderCard(null,"Поставь цель и двигайся к ней!","АНТИСКУФ",false),false));
        button("Предпросмотр с фото и отправка",BLUE,()->previewCard(null,"Поставь цель и двигайся к ней!","АНТИСКУФ"));
        JSONArray all=history();int count=prefs.getInt("workout_count",all.length());long week=0,now=System.currentTimeMillis();int recent=0;
        for(int i=0;i<all.length();i++){JSONObject j=all.optJSONObject(i);if(j!=null&&now-j.optLong("date")>=0&&now-j.optLong("date")<7L*86400000){recent++;week+=j.optLong("duration");}}
        final long total=week;final int done=recent;
        inPanel(BLUE,()->{text("ТВОИ ПОБЕДЫ",20,BLUE,true);text("Всего тренировок • "+count,26,YELLOW,true);text("За последние 7 дней: "+done+" • "+formatTime(total),16,WHITE,false);text("Не сравнивай себя с другими. У каждого свой путь.",16,WHITE,false);});
        if(all.length()>0)button("Последняя победа",YELLOW,()->showAchievement(all.optJSONObject(0)));
        int today=(int)(now/86400000L);quoteCard(MotivationData.quote(today));
        text("МОТИВАЦИОННЫЕ СТАТЬИ",20,BLUE,true);
        for(String topic:MotivationData.TOPICS){button(MotivationData.title(topic),PURPLE,()->{page=3;begin();heading(MotivationData.title(topic),"АНТИСКУФ • собственный текст");addMotivationPoster();text(MotivationData.article(topic,today),19,WHITE,false);text(MotivationData.closing(today),18,YELLOW,true);button("Сохранить мотивацию",YELLOW,()->previewCard(null,MotivationData.closing(today),"АНТИСКУФ"));button("К мотивации",YELLOW,this::showMotivation);});}
        button("Цитаты спортсменов и писателей",BLUE,()->{page=3;begin();heading("ЦИТАТЫ","С указанием источника");for(MotivationData.Quote q:MotivationData.QUOTES)quoteCard(q);button("К мотивации",YELLOW,this::showMotivation);});
        button("Мой дневник",BLUE,this::showHistory);button("На главную",YELLOW,this::showHome);
    }
    private void showHistory(){
        page=3;begin();heading("Мой прогресс","Твои тренировки, сохранённые на телефоне");navBar(4);button("СПОРТИВНАЯ ЛАБОРАТОРИЯ",YELLOW,()->showSportLab(false,7));button("Графики по упражнениям",YELLOW,this::showExerciseProgress);button("Личные рекорды и спортивные звания",YELLOW,this::showRecords);button("Самочувствие и восстановление",BLUE,this::showRecovery);button("Календарь тренировок",PURPLE,()->showCalendar(0));
        JSONArray list=history();long total=0;for(int i=0;i<list.length();i++){JSONObject item=list.optJSONObject(i);if(item!=null)total+=item.optLong("duration");}
        final long sum=total;inPanel(PURPLE,()->{text("Тренировок в дневнике • "+list.length(),24,YELLOW,true);text("Общее время: "+formatTime(sum),19,WHITE,true);});
        if(list.length()==0)text("Пока нет завершённых тренировок. Начни первую!",16,MUTED,false);
        for(int i=0;i<list.length();i++){JSONObject item=list.optJSONObject(i);if(item==null)continue;inPanel(BLUE,()->{text(item.optString("sport"),20,WHITE,true);text(new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm",Locale.getDefault()).format(new java.util.Date(item.optLong("date")))+"  •  "+formatTime(item.optLong("duration")),16,BLUE,false);if(item.has("outdoor")){JSONObject data=item.optJSONObject("outdoor");if(data!=null){text(OutdoorTracker.summary(data),16,YELLOW,true);button("Маршрут и показатели",BLUE,()->showSavedRoute(item));}}if(item.has("sets"))text("Подходы: "+item.optInt("sets")+" • Повторения: "+item.optInt("reps"),15,WHITE,false);if(item.has("rounds"))text("Круги: "+item.optInt("rounds")+" / "+item.optInt("planned_rounds"),15,YELLOW,true);if(item.has("exercise_log"))button("Все подходы и повторения",BLUE,()->showSetLog(item));button("Моя победа • статья и цитата",PURPLE,()->showAchievement(item));button("Карточка результата",BLUE,()->previewCard(item,MotivationData.closing(item.optInt("motivation_number",0)),"АНТИСКУФ"));text(item.optInt("avg")>0?"Пульс: средний "+item.optInt("avg")+" / макс. "+item.optInt("max")+" уд/мин":"Пульс не записан",15,MUTED,false);});}
        button("На главную",YELLOW,this::showHome);
    }
    private void showExerciseProgress(){
        page=3;begin();catalogToolbar(this::showHistory);heading("ПРОГРЕСС УПРАЖНЕНИЙ","Лучший подход и объём каждой тренировки");
        java.util.TreeSet<String> names=new java.util.TreeSet<>();JSONArray all=history();
        for(int i=0;i<all.length();i++){JSONObject j=all.optJSONObject(i);JSONArray log=j==null?null:j.optJSONArray("exercise_log");if(log==null)continue;for(int k=0;k<log.length();k++){JSONObject row=log.optJSONObject(k);if(row!=null&&row.optInt("count")>0&&!row.optString("exercise").isEmpty())names.add(row.optString("exercise"));}}
        if(names.isEmpty())text("Пока нет записанных подходов. Заверши тренировку и внеси фактические повторения.",17,MUTED,false);
        else for(String name:names)button(name,BLUE,()->showExerciseChart(name));
        button("К дневнику",YELLOW,this::showHistory);
    }
    private void showExerciseChart(String name){
        page=3;begin();catalogToolbar(this::showExerciseProgress);heading(name,"Динамика записанных результатов");
        JSONArray all=history();ArrayList<Integer> best=new ArrayList<>(),volume=new ArrayList<>();ArrayList<String> dates=new ArrayList<>();
        boolean timed="Планка".equals(name);
        java.text.SimpleDateFormat fmt=new java.text.SimpleDateFormat("dd.MM.yy",Locale.ROOT);
        for(int i=all.length()-1;i>=0;i--){JSONObject j=all.optJSONObject(i);JSONArray log=j==null?null:j.optJSONArray("exercise_log");if(log==null)continue;ArrayList<Integer> counts=new ArrayList<>();for(int k=0;k<log.length();k++){JSONObject row=log.optJSONObject(k);if(row!=null&&name.equals(row.optString("exercise"))&&timed==row.optString("unit").equals("сек")&&row.optInt("count")>0&&row.optInt("count")<=300)counts.add(row.optInt("count"));}if(counts.isEmpty())continue;int[] vals=new int[counts.size()];for(int k=0;k<vals.length;k++)vals[k]=counts.get(k);int[] stats=CustomLogic.stats(vals);best.add(stats[0]);volume.add(stats[1]);dates.add(fmt.format(new java.util.Date(j.optLong("date"))));}
        if(best.isEmpty()){text("Нет подходящих записей.",17,MUTED,false);button("Назад",BLUE,this::showExerciseProgress);return;}
        String unit=timed?"с":"повт.";int top=java.util.Collections.max(best);text("Рекорд: "+top+" "+unit,26,YELLOW,true);text("Последний лучший подход: "+best.get(best.size()-1)+" "+unit,18,WHITE,true);
        int start=Math.max(0,best.size()-20);
        ArrayList<Integer> lastBest=new ArrayList<>(best.subList(start,best.size())),lastVolume=new ArrayList<>(volume.subList(start,volume.size()));ArrayList<String> lastDates=new ArrayList<>(dates.subList(start,dates.size()));
        text("ЛУЧШИЙ ПОДХОД • "+unit,16,BLUE,true);content.addView(new ResultGraph(lastBest,YELLOW),new LinearLayout.LayoutParams(-1,dp(178)));
        text("ОБЩИЙ ОБЪЁМ • "+unit,16,BLUE,true);content.addView(new ResultGraph(lastVolume,BLUE),new LinearLayout.LayoutParams(-1,dp(178)));
        text("Слева — "+lastDates.get(0)+", справа — "+lastDates.get(lastDates.size()-1)+". До 20 последних тренировок с этим упражнением, по порядку записей.",14,MUTED,false);
        for(int i=best.size()-1;i>=start;i--)text(dates.get(i)+" • лучший: "+best.get(i)+" • объём: "+volume.get(i)+" "+unit,16,WHITE,false);
        text("Сравнивай результаты одинаковой техники. Рост общего объёма не обязательно означает рост максимальной силы.",14,MUTED,false);button("Все графики",YELLOW,this::showExerciseProgress);
    }
    private class ResultGraph extends View{
        final ArrayList<Integer> values;final int accent;final Paint p=new Paint(3);
        ResultGraph(ArrayList<Integer> values,int accent){super(MainActivity.this);this.values=values;this.accent=accent;setContentDescription("График сохранённых результатов");}
        @Override protected void onDraw(Canvas c){super.onDraw(c);if(values.isEmpty())return;float l=dp(36),r=getWidth()-dp(12),t=dp(15),b=getHeight()-dp(22);if(r<=l||b<=t)return;int max=Math.max(1,java.util.Collections.max(values));p.setTextSize(dp(11));p.setStrokeWidth(dp(1));p.setColor(MUTED);p.setTextAlign(Paint.Align.RIGHT);for(int i=0;i<=4;i++){float y=b-(b-t)*i/4f;c.drawText(""+Math.round(max*i/4f),l-dp(5),y+dp(4),p);p.setColor(0xff38405c);c.drawLine(l,y,r,y,p);p.setColor(MUTED);}p.setColor(accent);p.setStrokeWidth(dp(2));float prevX=0,prevY=0;for(int i=0;i<values.size();i++){float x=values.size()==1?(l+r)/2:l+(r-l)*i/(values.size()-1),y=b-(b-t)*values.get(i)/max;if(i>0)c.drawLine(prevX,prevY,x,y,p);c.drawCircle(x,y,dp(3),p);prevX=x;prevY=y;}}
    }
    private class PulseGraph extends View{
        final Paint p=new Paint(3);PulseGraph(){super(MainActivity.this);setContentDescription("График реальных показаний пульса");}
        @Override protected void onDraw(Canvas c){super.onDraw(c);float left=dp(30),right=getWidth()-dp(10),top=dp(12),bottom=getHeight()-dp(15);p.setTextSize(dp(10));p.setStrokeWidth(1);int min=40,max=200;for(Integer n:samples){min=Math.min(min,n);max=Math.max(max,n);}for(int i=0;i<=4;i++){float y=top+(bottom-top)*i/4;p.setColor(0xff444361);c.drawLine(left,y,right,y,p);p.setColor(MUTED);c.drawText(""+(max-(max-min)*i/4),0,y+dp(4),p);}if(samples.size()<2){p.setColor(MUTED);c.drawText("Ожидание данных датчика",left+dp(8),(top+bottom)/2,p);return;}Path path=new Path();for(int i=0;i<samples.size();i++){float x=left+(right-left)*i/(samples.size()-1),y=bottom-(bottom-top)*(samples.get(i)-min)/(max-min);if(i==0)path.moveTo(x,y);else path.lineTo(x,y);}p.setColor(BLUE);p.setStrokeWidth(dp(2));p.setStyle(Paint.Style.STROKE);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);}
    }
    private boolean outdoorLarge=false;
    private void showRunDashboard(){
        page=3;begin();runDashboard=true;catalogToolbar(this::showSports);heading(skiFree()?"БЕГОВЫЕ ЛЫЖИ":"БЕГ","Свободная тренировка • GPS");if(skiFree()&&!session)compactRow(new String[]{"Классика","Конёк"},new Runnable[]{()->{sport="Лыжи • классика";skiCadence=0;showRunDashboard();},()->{sport="Лыжи • конёк";skiCadence=0;showRunDashboard();}});if(skiFree())text(sport,14,BLUE,true);
        timerState=text("",16,PURPLE,true);
        clock=text(formatTime(elapsed()),outdoorLarge?48:30,YELLOW,true);clock.setGravity(Gravity.CENTER);
        heart=text(monitor.pulseText(),outdoorLarge?34:22,BLUE,true);heartStatus=text(monitor.status(),12,MUTED,false);
        compactRow(new String[]{started!=0?"● Идёт":session?"▶ Продолжить":"▶ Старт","Ⅱ Пауза","■ Финиш"},new Runnable[]{this::startFreeRun,this::pauseFreeRun,this::confirmRunFinish});
        if(outdoorLarge){addLargeOutdoorStats();button("К карте и всем показателям",BLUE,()->{outdoorLarge=false;showRunDashboard();});updateClock();syncOutdoor();return;}
        button("УЛИЧНЫЙ РЕЖИМ • крупные цифры",YELLOW,()->{outdoorLarge=true;showRunDashboard();});
        addOutdoorPanel();
        ExerciseMedia.Item technique=ExerciseMedia.find(skiFree()?(sport.contains("конёк")?"Коньковый ход":"Лыжи"):"Бег");
        preview(technique,136,()->showExercise(technique,this::showRunDashboard));
        compactRow(new String[]{"Часы и пульсометр","МПК / форма"},new Runnable[]{this::showHeart,this::showFitness});button(skiFree()?"Лыжные программы и техника":"Беговые программы и техника",PURPLE,skiFree()?this::showSkiPrograms:this::showRunningPrograms);text("Свободный бег и лыжи: фоновая запись при выключенном экране через службу Android. Не закрывай приложение принудительно. После уничтожения процесса требуется повторный старт.",12,MUTED,false);
        if(session)button("Сбросить без сохранения",MUTED,()->new AlertDialog.Builder(this).setMessage("Сбросить текущую тренировку?").setNegativeButton("Отмена",null).setPositiveButton("Сбросить",(d,x)->{started=0;accumulated=0;session=false;stopRunService();outdoor.reset();skiCadence=0;showRunDashboard();}).show());
        updateClock();syncOutdoor();
    }
    private void addLargeOutdoorStats(){
        boolean ski=sport.startsWith("Лыжи");String[] names={"ДИСТАНЦИЯ",ski?"ЦИКЛЫ":"ШАГИ","СКОРОСТЬ","ТЕМП","СРЕДНИЙ ТЕМП",ski?"ЦИКЛЫ / МИН":"КАДЕНС"};
        for(int r=0;r<3;r++){LinearLayout row=new LinearLayout(this);content.addView(row,new LinearLayout.LayoutParams(-1,-2));for(int col=0;col<2;col++){int i=r*2+col;LinearLayout cell=new LinearLayout(this);cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER);cell.setPadding(dp(4),dp(6),dp(4),dp(6));cell.setBackground(shape(0xff101b31,BLUE));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),dp(2),dp(2),dp(2));row.addView(cell,lp);TextView label=heroLabel(names[i],12,WHITE,false);cell.addView(label,new LinearLayout.LayoutParams(-1,dp(22)));TextView value=heroLabel("—",30,i==0?YELLOW:WHITE,false);value.setSingleLine(true);value.setAutoSizeTextTypeUniformWithConfiguration(12,30,1,android.util.TypedValue.COMPLEX_UNIT_SP);cell.addView(value,new LinearLayout.LayoutParams(-1,dp(44)));outdoorValues[i]=value;}}
        outdoorStatus=text(outdoor.status(),13,MUTED,false);if(ski)button("Ручной замер каденса",BLUE,this::measureSkiCadence);
    }
    private void openGpsSettings(){try{startActivity(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS));}catch(Exception e){Toast.makeText(this,"Открой настройки геолокации телефона",Toast.LENGTH_SHORT).show();}}
    private boolean canStartGps(){if(!outdoor.permitted(android.Manifest.permission.ACCESS_FINE_LOCATION)){outdoor.requestPermissions(this);Toast.makeText(this,"Разреши точную геолокацию, затем нажми «Старт»",Toast.LENGTH_LONG).show();return false;}if(!outdoor.gpsEnabled()){new AlertDialog.Builder(this).setMessage("Для записи маршрута включи геолокацию.").setNegativeButton("Отмена",null).setPositiveButton("Настройки",(d,x)->openGpsSettings()).show();return false;}return true;}
    private void startFreeRun(){if(started!=0)return;if(!canStartGps())return;if(!outdoor.fixReady()){new AlertDialog.Builder(this).setMessage("Точный сигнал ещё не получен. Лучше дождаться готовности GPS. Начать отсчёт без координат? Дистанция начнёт записываться после получения сигнала.").setNegativeButton("Ждать GPS",null).setPositiveButton("Начать",(d,x)->beginFreeRun()).show();return;}beginFreeRun();}
    private void beginFreeRun(){if(started!=0)return;if(!session){outdoor.reset();samples.clear();pulseSum=0;pulseCount=0;pulseMax=0;lastSample=0;accumulated=0;}session=true;started=SystemClock.elapsedRealtime();launchRunService();vibrate(START);showRunDashboard();}
    private void pauseFreeRun(){if(started==0)return;accumulated+=Math.max(0,SystemClock.elapsedRealtime()-started);started=0;stopRunService();outdoor.stop();vibrate(new long[]{0,90});showRunDashboard();}
    private void confirmRunFinish(){if(!session){Toast.makeText(this,"Тренировка ещё не началась",Toast.LENGTH_SHORT).show();return;}new AlertDialog.Builder(this).setMessage("Завершить тренировку и сохранить результат?").setNegativeButton("Продолжить",null).setPositiveButton("Сохранить",(d,x)->finishTraining()).show();}
    private void showTimer() {
        if(runPlan>=0){showRunActive();return;}if(guidedPlan>=0){showGuide();return;}if(sport.equals("Бег")||skiFree()){showRunDashboard();return;}
        page=3; begin(); text("♛ АНТИСКУФ",22,BLUE,true); text(sport,30,WHITE,true);
        ExerciseMedia.Item activeSport=ExerciseMedia.find(sport);if(activeSport!=null&&isOutdoorSport())preview(activeSport,125,()->showExercise(activeSport,this::showTimer));if(activeSport!=null&&!isOutdoorSport()){addMotion(activeSport,220);muscleText(activeSport);}
        timerState=text("",16,PURPLE,true);
        heart=text(monitor.pulseText(),30,BLUE,true); heart.setGravity(Gravity.CENTER);
        heartStatus=text(monitor.status(),15,MUTED,false);
        workoutRing=addRing("ВРЕМЯ ТРЕНИРОВКИ");clock=text("",1,MUTED,false);clock.setVisibility(View.GONE);updateClock();if(isOutdoorSport())addOutdoorPanel();
        text("ГРАФИК ПУЛЬСА • последние измерения",15,BLUE,true); graph=new PulseGraph();content.addView(graph,new LinearLayout.LayoutParams(-1,dp(155)));
        button("Старт / продолжить",YELLOW,() -> {if(started==0){if(!session){outdoor.reset();outdoorPermissionAsked=false;samples.clear();pulseSum=0;pulseCount=0;pulseMax=0;lastSample=0;}session=true; started=SystemClock.elapsedRealtime();requestOutdoor();syncOutdoor(); vibrate(START);if(graph!=null)graph.invalidate();} updateClock();});
        button("Пауза",PURPLE,() -> {if(started!=0){accumulated+=SystemClock.elapsedRealtime()-started; started=0;syncOutdoor(); vibrate(new long[]{0,90});} updateClock();});
        addRestControls();
        button("Завершить тренировку",BLUE,this::finishTraining);
        button("Сбросить без сохранения",MUTED,() -> {if(session) new AlertDialog.Builder(this).setMessage("Сбросить текущую тренировку без сохранения?").setNegativeButton("Отмена",null).setPositiveButton("Сбросить",(d,w)->{started=0; accumulated=0; session=false;freeRestUntil=0;outdoor.reset();syncOutdoor(); updateClock();updateFreeRest();}).show();});
        button("На главную",YELLOW,this::showHome);
    }
    private long elapsed(){return Math.max(0,accumulated)+(started==0?0:Math.max(0,SystemClock.elapsedRealtime()-started));}
    private String formatTime(long millis){
        long seconds=millis/1000; return String.format(Locale.ROOT,"%02d:%02d:%02d",seconds/3600,(seconds/60)%60,seconds%60);
    }
    private void updateClock() {
        if(clock==null) return;
        clock.setText(formatTime(elapsed()));if(workoutRing!=null)workoutRing.setTime(formatTime(elapsed()),(elapsed()%60000)/60000f,started!=0?"В ДВИЖЕНИИ":"ПАУЗА / СТАРТ",started!=0);
        if(timerState!=null) timerState.setText(started!=0?"● ТРЕНИРОВКА ИДЁТ":session?"Ⅱ ПАУЗА":"ГОТОВ К СТАРТУ");
    }
    private void finishTraining(){
        if(!session){Toast.makeText(this,"Сначала начни тренировку",Toast.LENGTH_SHORT).show(); return;}
        long duration=elapsed();if(started!=0){accumulated=duration;started=0;}stopRunService();outdoor.stop();if(runPlan>=0&&runPaused==0)runPaused=Math.max(1,runPhaseEnd-SystemClock.elapsedRealtime());if(!saveHistory(duration)){syncOutdoor();if(runPlan>=0)showRunActive();else showTimer();return;}runPlan=-1;runPaused=0;runPhaseEnd=0;started=0; accumulated=0; session=false;freeRestUntil=0;syncOutdoor();
        prefs.edit().putLong("last_duration",duration).apply();
        vibrate(FINISH); begin(); page=3;
        text("♛ АНТИСКУФ",22,BLUE,true);
        text("ТРЕНИРОВКА ЗАВЕРШЕНА!",30,YELLOW,true);
        text("Время в движении",18,PURPLE,true);
        TextView result=text(formatTime(duration),48,WHITE,true); result.setGravity(Gravity.CENTER);
        text(pulseCount>0?"Пульс: средний "+Math.round((double)pulseSum/pulseCount)+" / макс. "+pulseMax+" уд/мин":"Пульс не записан",17,BLUE,true);
        if(isOutdoorSport())addOutdoorSummary(outdoor.snapshot(duration));
        text("Результат сохранён в дневнике.",19,BLUE,true);
        addLatestAchievement();
        button("На главную",YELLOW,this::showHome);
        button("Мой прогресс",PURPLE,this::showHistory);button("Новая тренировка",BLUE,this::showSports);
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
    private void restBell(){
        if(!foreground)return;
        if(prefs.getBoolean("rest_bell",true)){
            try{if(restTone==null)restTone=new android.media.ToneGenerator(android.media.AudioManager.STREAM_MUSIC,90);restTone.startTone(android.media.ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD,1000);}catch(RuntimeException ignored){}
        }
        vibrate(new long[]{0,300,150,300,150,600});
    }
    private void updateFreeRest(){
        long left=freeRestUntil-SystemClock.elapsedRealtime();
        if(freeRestUntil>0&&left<=0){freeRestUntil=0;restBell();speak("Отдых завершён.");Toast.makeText(this,"Отдых завершён",Toast.LENGTH_SHORT).show();}
        if(freeRestLabel!=null)freeRestLabel.setText(freeRestUntil>0?formatTime(Math.max(0,left+999)):"ГОТОВ К ОТДЫХУ");if(restRing!=null)restRing.setTime(freeRestUntil>0?formatTime(Math.max(0,left+999)):"00:00",freeRestUntil>0?Math.min(1f,Math.max(0,left)/(prefs.getInt("default_rest",60)*1000f)):0f,freeRestUntil>0?"ОСТАЛОСЬ":"ГОТОВ К ОТДЫХУ",freeRestUntil>0);
    }
    private void beginFreeRest(int sec){
        if(runPlan>=0){showRunActive();return;}if(guidedPlan>=0){showGuide();return;}
        freeRestUntil=SystemClock.elapsedRealtime()+sec*1000L;updateFreeRest();speak("Отдых. "+sec+" секунд.");
    }
    private void chooseRest(boolean start){
        EditText input=new EditText(this);input.setInputType(InputType.TYPE_CLASS_NUMBER);input.setText(""+prefs.getInt("default_rest",60));
        new AlertDialog.Builder(this).setTitle("Интервал отдыха, с (10–900)").setView(input).setNegativeButton("Отмена",null).setPositiveButton(start?"Начать":"Сохранить",(d,x)->{try{int n=Integer.parseInt(input.getText().toString());if(n<10||n>900)throw new Exception();prefs.edit().putInt("default_rest",n).apply();if(start)beginFreeRest(n);else showSettings();}catch(Exception ex){Toast.makeText(this,"Укажи время от 10 до 900 секунд",Toast.LENGTH_SHORT).show();}}).show();
    }
    private void addRestControls(){
        inPanel(PURPLE,()->{
            text("ОТДЫХ • ЗВУКОВОЙ СИГНАЛ",18,BLUE,true);
            if(runPlan>=0){button("К активной интервальной программе",YELLOW,this::showRunActive);return;}if(guidedPlan>=0){button("К таймеру активной программы",YELLOW,this::showGuide);return;}
            restRing=addRing("ОТДЫХ");freeRestLabel=text("",1,MUTED,false);freeRestLabel.setVisibility(View.GONE);
            button("Начать отдых",YELLOW,()->chooseRest(true));
            button("+30 секунд",BLUE,()->{if(freeRestUntil>0)freeRestUntil+=30000;else beginFreeRest(30);updateFreeRest();});
            button("Пропустить / отменить отдых",MUTED,()->{freeRestUntil=0;updateFreeRest();});
            text("По окончании: звонок и вибрация. Голос включается отдельно в настройках.",13,MUTED,false);
            updateFreeRest();
        });
    }
    private void showRunning(){
        if(session){if(sport.startsWith("Бег")){showTimer();return;}new AlertDialog.Builder(this).setMessage("Сначала заверши текущую тренировку: "+sport).setPositiveButton("К тренировке",(d,x)->showTimer()).setNegativeButton("Отмена",null).show();return;}
        sport="Бег";started=0;accumulated=0;outdoor.reset();outdoorPermissionAsked=false;showRunDashboard();requestOutdoor();
    }
    private void showRunningPrograms(){
        page=3;begin();catalogToolbar(this::showRunning);heading("БЕГОВЫЕ ПРОГРАММЫ","Техника и интервалы");
        if(runPlan>=0)button("Продолжить текущую программу",YELLOW,this::showRunActive);
        ExerciseMedia.Item run=ExerciseMedia.find("Бег");addMotion(run,260);muscleText(run);
        text("Постановка стопы: мягкая опора близко под корпусом. Не меняй насильно привычный тип приземления. Руки движутся вперёд и назад, плечи расслаблены.",16,WHITE,false);
        text("Каденс — суммарное число шагов обеих ног в минуту. Универсальной нормы в 180 шагов в минуту нет.",15,BLUE,false);
        button("Посчитать каденс вручную",BLUE,()->{EditText f=new EditText(this);f.setInputType(InputType.TYPE_CLASS_NUMBER);f.setHint("Количество шагов обеими ногами за 30 секунд");new AlertDialog.Builder(this).setTitle("Каденс").setView(f).setNegativeButton("Отмена",null).setPositiveButton("Рассчитать",(d,x)->{try{int n=Integer.parseInt(f.getText().toString());if(n<1||n>150)throw new Exception();prefs.edit().putInt("cadence",n*2).apply();showRunningPrograms();}catch(Exception ex){Toast.makeText(this,"Проверь число шагов",Toast.LENGTH_SHORT).show();}}).show();});
        if(prefs.contains("cadence"))text("Последнее ручное измерение: "+prefs.getInt("cadence",0)+" шаг/мин",19,YELLOW,true);
        button("К карте и свободному бегу",YELLOW,this::showRunning);
        button("Специальные беговые упражнения",YELLOW,()->showExerciseCategory("Беговые",this::showRunningPrograms,0));
        for(int p=0;p<3;p++){final int id=p;inPanel(BLUE,()->{text(runNames[id],23,WHITE,true);text((RunMetrics.totalSeconds(runTimes[id])/60)+" мин • "+(id==0?"5 × (1 мин бега + 2 мин ходьбы)":id==1?"5 мин разминки + 15 мин бега + 5 мин заминки":"4 × (2 мин бега + 90 с ходьбы), разминка и заминка"),15,BLUE,false);button("Начать программу",YELLOW,()->startRun(id));});}
        text("Выполняй все интервалы в комфортном темпе, без спринтерских ускорений. При боли, головокружении или необычной одышке прекрати занятие.",14,MUTED,false);
        addRestControls();button("На главную",MUTED,this::showHome);
    }
    private void showSki(){
        if(session){if(sport.startsWith("Лыжи")){showTimer();return;}new AlertDialog.Builder(this).setMessage("Сначала заверши текущую тренировку: "+sport).setPositiveButton("К тренировке",(d,x)->showTimer()).setNegativeButton("Отмена",null).show();return;}
        sport="Лыжи • классика";started=0;accumulated=0;skiCadence=0;outdoor.reset();outdoorPermissionAsked=false;showRunDashboard();requestOutdoor();
    }
    private void showSkiPrograms(){
        page=3;begin();catalogToolbar(this::showSki);heading("БЕГОВЫЕ ЛЫЖИ","Классика • коньковый ход • выносливость");
        if(session)button("К карте и тренировке",YELLOW,this::showTimer);else button("К карте и свободному ходу",YELLOW,this::showSki);
        ExerciseMedia.Item ski=ExerciseMedia.find("Лыжи");addMotion(ski,270);muscleText(ski);
        text("Подготовка: подходящая зимняя одежда, исправные крепления, палки, знакомая трасса. Начинай с ровного участка и посильного темпа. Учитывай погоду и состояние снега.",16,WHITE,false);
        button("С НУЛЯ • первый выход на лыжню",YELLOW,this::showSkiBeginner);
        button("Классика • постановка лыж и ног",BLUE,()->showSkiTechnique(false));
        button("Конёк • постановка лыж и ног",BLUE,()->showSkiTechnique(true));
        button("Техника и специальные упражнения",BLUE,()->showExerciseCategory("Лыжные"));
        button("Классический ход • движение",BLUE,()->showExercise(ski));
        for(int p=3;p<runNames.length;p++){final int id=p;inPanel(PURPLE,()->{
            text(runNames[id],23,WHITE,true);
            int seconds=0;for(int t:runTimes[id])seconds+=t;
            text((seconds/60)+" мин "+(seconds%60==0?"":(seconds%60)+" сек"),20,YELLOW,true);
            text(id==3?"5 мин разминки • 2 × (5 мин хода + 2 мин восстановления) • 5 мин заминки":id==4?"5 мин разминки • 3 × (4 мин конькового хода + 2 мин лёгкого хода) • 5 мин заминки":"10 мин разминки • 4 × (3 мин в устойчивом темпе + 2 мин лёгкого хода) • 5 мин заминки",16,WHITE,false);
            button("Начать лыжную тренировку",YELLOW,()->startRun(id));
        });}
        text("ПЛАН НА 8 НЕДЕЛЬ",23,YELLOW,true);
        String[][] weeks={{"Недели 1–2","2 выхода по 20–30 мин • ровная трасса, техника и лёгкий ход."},{"Недели 3–4","2–3 выхода по 25–40 мин при хорошем восстановлении • постепенно увеличивай время."},{"Недели 5–6","2–3 занятия: одно с умеренными интервалами, остальные — в лёгком темпе."},{"Недели 7–8","2–3 выхода • один спокойный контрольный маршрут. Сравни самочувствие, время и пульс, учитывая условия."}};
        for(String[] week:weeks)inPanel(BLUE,()->{text(week[0],19,YELLOW,true);text(week[1],16,WHITE,false);});
        text("Это ориентир, а не обязательный объём. Сокращай занятие при усталости, холоде или плохих условиях. Оставляй дни отдыха между тренировками. При боли, необычной одышке, головокружении остановись.",14,MUTED,false);
        text("GPS измеряет дистанцию и скорость. Шагомер телефона не может точно подсчитывать лыжные циклы.",14,MUTED,false);
        addRestControls();button("На главную",YELLOW,this::showHome);
    }
    private void skiLesson(String title,String good,String mistake){
        inPanel(BLUE,()->{text(title,21,YELLOW,true);text("✓ "+good,17,0xff9bf8c2,false);text("✕ "+mistake,15,0xffff8290,false);});
    }
    private void showSkiBeginner(){
        page=3;begin();heading("ПЕРВЫЙ ВЫХОД","Учимся на ровном участке, а не на спуске");
        ExerciseMedia.Item balance=ExerciseMedia.find("Скольжение без палок");
        preview(balance,165,()->showExercise(balance,this::showSkiBeginner));
        skiLesson("1. Подготовка","Проверь ботинки, крепления и палки. Для классики нужна лыжня; для конька — широкая укатанная трасса. Одежда по погоде.","Начинать на крутом или обледенелом участке, использовать неподходящие лыжи.");
        skiLesson("2. Стойка","Стопы устойчивы, колени и голеностопы мягко согнуты. Корпус слегка наклонён вперёд от голеностопов. Смотри по ходу движения.","Прямые жёсткие колени, вес на пятках, взгляд только вниз.");
        skiLesson("3. Баланс без палок","Переноси вес с одной ноги на другую, начни с коротких шагов. Попробуй короткое скольжение на одной лыже рядом с устойчивой опорой.","Гнаться за длиной скольжения и скоростью, пока нет равновесия.");
        ExerciseMedia.Item brake=ExerciseMedia.find("Торможение плугом");
        preview(brake,165,()->showExercise(brake,this::showSkiBeginner));
        skiLesson("4. Остановка","На пологом учебном участке потренируй торможение плугом под контролем инструктора: носки лыж ближе, пятки шире, давление на внутренние рёбра. Не допускай скрещивания носков.","Выходить на спуск, пока не умеешь останавливаться и поворачивать.");
        button("Урок классического хода",YELLOW,()->showSkiTechnique(false));button("Урок конькового хода",BLUE,()->showSkiTechnique(true));addRestControls();button("К лыжным программам",PURPLE,this::showSki);
    }
    private void showSkiTechnique(boolean skate){
        page=3;begin();heading(skate?"КОНЬКОВЫЙ ХОД":"КЛАССИЧЕСКИЙ ХОД","Ноги • перенос веса • палки");
        ExerciseMedia.Item item=ExerciseMedia.find(skate?"Коньковый ход":"Лыжи");addMotion(item,310);muscleText(item);
        if(skate){
            skiLesson("1. Постановка лыж","Лыжи образуют V: носки слегка разведены, колени мягкие, корпус собран. Угол подбирай по скорости и рельефу.","Слишком широко разводить лыжи, держать вес между ними.");
            skiLesson("2. Отталкивание","Перенеси вес на опорную лыжу. Оттолкнись внутренним ребром другой лыжи в сторону, не только назад.","Толкаться носком, не переносить таз над опорной ногой.");
            skiLesson("3. Скольжение","Перенеси таз над новой опорной лыжей и скользи, удерживая баланс. Подведи свободную ногу без широкого маха.","Заваливать колено внутрь, торопиться переставлять ноги.");
            skiLesson("4. Палки","Сначала освой перенос веса без палок. Затем добавь согласованное отталкивание двумя палками в удобном ритме.","Ставить палки далеко в стороны, тянуть только руками.");
        }else{
            skiLesson("1. Постановка лыж","Обе лыжи параллельны в лыжне. Слегка согни колени и сохраняй равновесие над опорной лыжей.","Разворачивать носки наружу, как в коньковом ходе.");
            skiLesson("2. Толчок ногой","Перенеси вес на лыжу, которая сцеплена со снегом, и оттолкнись назад и вниз. Скользи на другой лыже.","Опираться сразу на обе ноги, отталкиваться без переноса веса.");
            skiLesson("3. Перенос веса","Переноси таз над скользящей лыжей. Подтяни свободную ногу вперёд без чрезмерного шага.","Выбрасывать лыжу слишком далеко, садиться назад.");
            skiLesson("4. Работа палками","В попеременном двухшажном ходе противоположная рука и нога работают согласованно, палка помогает продвижению.","Одновременная работа руки и ноги с одной стороны, слишком ранний толчок руками.");
        }
        text("Осваивай движения по одному. Анимация помогает понять фазы, но не заменяет инструктора и безопасный учебный участок.",14,MUTED,false);
        addRestControls();button("Начать программу после освоения техники",YELLOW,()->startRun(skate?4:3));button("К лыжам",BLUE,this::showSki);
    }
    private void startRun(int id){
        if(runPlan>=0){showRunActive();return;}if(session||guidedPlan>=0){Toast.makeText(this,"Сначала заверши активную тренировку",Toast.LENGTH_LONG).show();return;}
        if(!canStartGps())return;outdoor.reset();skiCadence=0;outdoorPermissionAsked=true;runPlan=id;runPhase=0;runPaused=0;freeRestUntil=0;runPhaseEnd=SystemClock.elapsedRealtime()+runTimes[id][0]*1000L;
        sport=id>=3?runNames[id]:"Бег: "+runNames[id];session=true;started=SystemClock.elapsedRealtime();accumulated=0;pulseSum=0;pulseCount=0;pulseMax=0;lastSample=0;samples.clear();vibrate(START);speak("Начинаем разминку.");showRunActive();syncOutdoor();
    }
    private boolean runIsWork(){return runPhase>0&&runPhase<runTimes[runPlan].length-1&&runPhase%2==1;}
    private String runPhaseName(){if(skiPlan())return runPhase==0?"РАЗМИНКА • лёгкий ход":runPhase==runTimes[runPlan].length-1?"ЗАМИНКА • лёгкий ход":runIsWork()?(runPlan==4?"КОНЬКОВЫЙ ХОД":runPlan==3?"КЛАССИЧЕСКИЙ ХОД":"РАБОЧИЙ ОТРЕЗОК"):"ВОССТАНОВЛЕНИЕ • лёгкий ход";return runPhase==0?"РАЗМИНКА • шаг":runPhase==runTimes[runPlan].length-1?"ЗАМИНКА • шаг":runIsWork()?"ЛЁГКИЙ БЕГ":"ВОССТАНОВЛЕНИЕ • шаг";}
    private void showRunActive(){
        if(runPlan<0){showRunning();return;}page=8;begin();runDashboard=true;catalogToolbar(skiPlan()?this::showSkiPrograms:this::showRunningPrograms);heading(runNames[runPlan],"Интервал "+(runPhase+1)+" / "+runTimes[runPlan].length);
        text(runPhaseName(),20,runIsWork()?YELLOW:BLUE,true);runRing=addRing(skiPlan()?"ЛЫЖНЫЙ ИНТЕРВАЛ":"БЕГОВОЙ ИНТЕРВАЛ");runClock=text("",1,MUTED,false);runClock.setVisibility(View.GONE);
        heart=text(monitor.pulseText(),23,BLUE,true);heartStatus=text(monitor.status(),12,MUTED,false);
        button(runPaused>0?"Продолжить":"Пауза",PURPLE,()->{long now=SystemClock.elapsedRealtime();if(runPaused>0){if(!canStartGps())return;runPhaseEnd=now+runPaused;runPaused=0;started=now;requestOutdoor();}else{runPaused=Math.max(1,runPhaseEnd-now);if(started!=0)accumulated+=now-started;started=0;}syncOutdoor();showRunActive();});
        if(!runIsWork())button("Продлить отдых на 30 секунд",BLUE,()->{if(runPaused>0)runPaused+=30000;else runPhaseEnd+=30000;updateRun();});
        button("Следующий интервал",BLUE,this::nextRun);
        button("Завершить и сохранить",YELLOW,this::confirmRunFinish);
        addOutdoorPanel();
        ExerciseMedia.Item item=ExerciseMedia.find(skiPlan()?(runPlan==4?"Коньковый ход":"Лыжи"):(runIsWork()?"Бег":"Ходьба"));preview(item,120,()->showExercise(item,this::showRunActive));if(item!=null)button("Техника движения",BLUE,()->showExercise(item));
        button("На главную",MUTED,this::showHome);renderRun();
    }
    private void renderRun(){if(runClock!=null&&runPlan>=0){long ms=Math.max(0,(runPaused>0?runPaused:runPhaseEnd-SystemClock.elapsedRealtime())+999);runClock.setText(formatTime(ms));if(runRing!=null)runRing.setTime(formatTime(ms),Math.min(1f,ms/(1000f*runTimes[runPlan][runPhase])),runPaused>0?"ПАУЗА":runPhaseName(),runPaused==0);}}
    private void updateRun(){if(runPlan<0)return;if(runPaused==0&&SystemClock.elapsedRealtime()>=runPhaseEnd){nextRun();return;}renderRun();}
    private void nextRun(){
        if(runPlan<0)return;boolean paused=runPaused>0;long now=SystemClock.elapsedRealtime();if(!runIsWork())restBell();else vibrate(new long[]{0,250,120,250});
        if(runPhase+1>=runTimes[runPlan].length){finishRun();return;}runPhase++;runPhaseEnd=now+runTimes[runPlan][runPhase]*1000L;if(paused){runPaused=runTimes[runPlan][runPhase]*1000L;started=0;}else runPaused=0;syncOutdoor();
        speak(runPhaseName());if(page==8)showRunActive();
    }
    private void finishRun(){if(runPlan<0)return;finishTraining();}
    private void showFitness(){
        page=3;begin();if(session)catalogToolbar(this::showTimer);heading("МОЯ ТРЕНИРОВАННОСТЬ","МПК • аэробная форма • личные результаты");
        if(prefs.contains("vo2_value")){
            double value=WorkoutLogic.numberOr(prefs.getString("vo2_value","0"),0);int age=prefs.getInt("vo2_age",40),sex=prefs.getInt("vo2_sex",0);
            inPanel(BLUE,()->{text("МПК (максимальное потребление кислорода)",20,BLUE,true);text(String.format(Locale.ROOT,"%.1f",value)+" мл/кг/мин",35,YELLOW,true);text(prefs.getString("vo2_source","Внесённый результат"),15,WHITE,false);
                double[] refs=FitnessData.reference(age,sex);if(refs!=null){text(FitnessData.band(value,refs),22,WHITE,true);text("Возрастная группа "+(age/10*10)+"–"+(age/10*10+9)+" лет",16,BLUE,false);text("25-й процентиль: "+refs[0]+" • медиана: "+refs[1]+" • 75-й: "+refs[2],15,WHITE,false);text("Исследование FRIEND (США, 2015). Сравнение расчётного МПК с лабораторными нормативами приблизительное.",13,MUTED,false);}else text("Возраст вне таблицы 20–79 лет.",14,MUTED,false);});
        }else text("Пока нет результата МПК. Внеси измерение или рассчитай оценку по ходьбе.",17,WHITE,false);
        button("Внести МПК с часов / лаборатории",YELLOW,()->fitnessInput(false));button("Оценка МПК • тест ходьбы Рокпорта",BLUE,()->fitnessInput(true));
        text("История МПК",20,BLUE,true);try{JSONArray a=new JSONArray(prefs.getString("vo2_history","[]"));for(int k=a.length()-1;k>=Math.max(0,a.length()-12);k--){JSONObject j=a.getJSONObject(k);text(j.getString("date")+" • "+j.getString("value")+" • "+j.getString("source"),15,WHITE,false);}}catch(Exception ignored){}
        text("МПК характеризует аэробную выносливость, а не всю физическую форму. Силу оценивай по собственным результатам подходов и повторений.",15,MUTED,false);
        button("Дневник тренировок",BLUE,this::showHistory);button("На главную",MUTED,this::showHome);
    }
    private EditText fitnessField(String hint){EditText f=new EditText(this);f.setTextColor(WHITE);f.setHintTextColor(MUTED);f.setHint(hint);f.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);content.addView(f);return f;}
    private double fitNumber(EditText f){return Double.parseDouble(f.getText().toString().replace(',','.'));}
    private void fitnessInput(boolean rock){
        page=3;begin();heading(rock?"Тест Рокпорта • 1 миля":"Внести результат","МПК в мл/кг/мин");
        if(rock)text("Только если тебе безопасна быстрая ходьба. После разминки пройди 1,609 км по ровной трассе максимально быстро, не переходя на бег. Измерь время и пульс в конце. При симптомах или сомнениях сначала обсуди тест с врачом.",15,WHITE,false);
        EditText age=fitnessField("Возраст, лет");age.setText(""+prefs.getInt("vo2_age",40));
        android.widget.Spinner sex=new android.widget.Spinner(this);sex.setAdapter(new android.widget.ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Мужской","Женский"}));sex.setSelection(prefs.getInt("vo2_sex",0));content.addView(sex);
        EditText weight=fitnessField(rock?"Масса тела, кг":"МПК, мл/кг/мин");EditText minutes=rock?fitnessField("Время, мин (например, 15,5)"):null;EditText hr=rock?fitnessField("Пульс в конце, уд/мин"):null;
        button("Рассчитать и сохранить",YELLOW,()->{try{
            double ageValue=fitNumber(age);int a=(int)ageValue,s=sex.getSelectedItemPosition();double val=fitNumber(weight);if(!Double.isFinite(ageValue)||ageValue!=a||s<0||s>1)throw new Exception();
            if(a<20||a>99||!Double.isFinite(val))throw new Exception();
            if(rock){double t=fitNumber(minutes),h=fitNumber(hr);if(a<30||a>69||val<35||val>200||!Double.isFinite(t)||!Double.isFinite(h)||t<8||t>40||h<45||h>210)throw new Exception();val=FitnessData.rockport(a,s,val,t,h);}
            if(!Double.isFinite(val)||val<5||val>100)throw new Exception();String v=String.format(Locale.ROOT,"%.1f",val),source=rock?"Оценка по тесту Рокпорта":"Результат введён вручную";
            JSONArray history;try{history=new JSONArray(prefs.getString("vo2_history","[]"));}catch(Exception invalid){history=new JSONArray();}JSONObject j=new JSONObject();j.put("date",new java.text.SimpleDateFormat("dd.MM.yyyy",Locale.getDefault()).format(new java.util.Date()));j.put("value",v);j.put("source",source);if(history.length()>=200)history.remove(0);history.put(j);
            prefs.edit().putString("vo2_value",v).putInt("vo2_age",a).putInt("vo2_sex",s).putString("vo2_source",source).putString("vo2_history",history.toString()).apply();showFitness();
        }catch(Exception ex){Toast.makeText(this,"Проверь данные. Тест Рокпорта рассчитан на людей в возрасте 30–69 лет.",Toast.LENGTH_LONG).show();}});
        button("Назад",BLUE,this::showFitness);
    }
    private boolean streetsEnabled(){return prefs.getBoolean("street_map_v12",false);}
    private TimeRing addRing(String title){TimeRing v=new TimeRing(this,title);content.addView(v,new LinearLayout.LayoutParams(-1,dp(250)));return v;}
    private void mapControls(RouteView v){
        LinearLayout row=new LinearLayout(this);content.addView(row,new LinearLayout.LayoutParams(-1,-2));
        String[] labels={"−","Весь маршрут","+"};for(int i=0;i<3;i++){final int index=i;Button b=new Button(this);b.setText(labels[i]);b.setAllCaps(false);b.setTextColor(WHITE);b.setBackground(shape(SURFACE,BLUE));row.addView(b,new LinearLayout.LayoutParams(0,dp(48),i==1?2:1));b.setOnClickListener(x->{if(index==1)v.fit();else v.zoom(index==0?-1:1);});}
        if(v==outdoorMap){
            compactRow(new String[]{"Следить за движением",streetsEnabled()?"Выключить улицы":"Включить улицы"},
                new Runnable[]{v::follow,()->toggleStreetMap(()->{if(runPlan>=0)showRunActive();else showTimer();})});
        }
    }
    private boolean isOutdoorSport(){return sport.startsWith("Бег")||sport.equals("Ходьба")||sport.equals("Велосипед")||sport.startsWith("Лыжи");}
    private void requestOutdoor(){if(isOutdoorSport()&&!outdoorPermissionAsked){outdoorPermissionAsked=true;outdoor.requestPermissions(this);}}
    private void syncOutdoor(){
        if(outdoor==null)return;boolean active=(foreground||backgroundRun()&&RunService.armed())&&session&&started!=0&&isOutdoorSport();outdoor.setSkiing(sport.startsWith("Лыжи"));outdoor.setPreview(foreground&&runDashboard);if(active)outdoor.start(elapsed());else outdoor.stop();
        if(foreground&&active&&(!(backgroundRun()&&RunService.armed())||(runDashboard&&runPlan<0&&outdoorLarge)))getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);else getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if(outdoorStats!=null)outdoorStats.setText(outdoor.liveText(elapsed()));String[] values=outdoorValues[0]!=null?outdoor.liveText(elapsed()).split("\\n"):new String[0];for(int i=0;i<Math.min(values.length,outdoorValues.length);i++){if(outdoorValues[i]!=null){int colon=values[i].indexOf(": ");outdoorValues[i].setText(colon>=0?values[i].substring(colon+2):values[i]);}}
        if(sport.startsWith("Лыжи")){if(outdoorValues[1]!=null)outdoorValues[1].setText("—");if(outdoorValues[5]!=null)outdoorValues[5].setText(skiCadence>0?skiCadence+" • вручную":"—");}if(outdoorStatus!=null)outdoorStatus.setText(outdoor.status());if(runSatellite!=null)runSatellite.setText(outdoor.satelliteText());if(runAltitude!=null)runAltitude.setText("Высота GPS: "+outdoor.altitudeText()+" • точность: "+outdoor.accuracyText());
        if(outdoorMap!=null){outdoorMap.setRoute(outdoor.points());if(outdoor.points().isEmpty())outdoorMap.setPreview(outdoor.preview());}
    }
    private void addOutdoorPanel(){
        inPanel(BLUE,()->{
            if(runDashboard){text("КАРТА • МОЁ МЕСТОПОЛОЖЕНИЕ",17,WHITE,true);outdoorMap=new RouteView(this,streetsEnabled());outdoorMap.setBackground(shape(0xff101b31,BLUE));outdoorMap.setClipToOutline(true);content.addView(outdoorMap,new LinearLayout.LayoutParams(-1,dp(245)));outdoorMap.setRoute(outdoor.points());outdoorMap.setPreview(outdoor.preview());mapControls(outdoorMap);runSatellite=text(outdoor.satelliteText(),13,BLUE,false);}
            boolean skiing=sport.startsWith("Лыжи");String[] labels={"ДИСТАНЦИЯ",skiing?"ЦИКЛЫ":"ШАГИ","СКОРОСТЬ","ТЕМП","СРЕДНИЙ ТЕМП",skiing?"ЦИКЛЫ/МИН":"КАДЕНС"};
            for(int j=0;j<3;j++){LinearLayout row=new LinearLayout(this);content.addView(row,new LinearLayout.LayoutParams(-1,-2));for(int k=0;k<2;k++){int i=j*2+k;LinearLayout cell=new LinearLayout(this);cell.setOrientation(LinearLayout.VERTICAL);cell.setPadding(dp(9),dp(6),dp(5),dp(6));cell.setBackground(shape(0xff101b31,i%2==0?BLUE:PURPLE));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),dp(2),dp(2),dp(2));row.addView(cell,lp);
                TextView label=new TextView(this);label.setText(labels[i]);label.setTextSize(11);label.setTextColor(MUTED);cell.addView(label);
                TextView value=new TextView(this);value.setText("—");value.setTextSize(19);value.setTextColor(i==0?YELLOW:WHITE);value.setTypeface(Typeface.DEFAULT_BOLD);cell.addView(value);outdoorValues[i]=value;
            }}
            if(!runDashboard){text("МОЙ МАРШРУТ",18,WHITE,true);
            outdoorMap=new RouteView(this,streetsEnabled());outdoorMap.setBackground(shape(0xff101b31,BLUE));outdoorMap.setClipToOutline(true);content.addView(outdoorMap,new LinearLayout.LayoutParams(-1,dp(300)));outdoorMap.setRoute(outdoor.points());outdoorMap.setPreview(outdoor.preview());mapControls(outdoorMap);}
            if(runDashboard){runAltitude=text("Высота GPS: "+outdoor.altitudeText()+" • точность: "+outdoor.accuracyText(),14,WHITE,false);text("SpO₂: нет совместимого источника измерения",14,MUTED,false);text(prefs.contains("vo2_value")?"МПК: "+prefs.getString("vo2_value","—")+" мл/кг/мин • сохранённая оценка":"МПК: нет сохранённой оценки",14,MUTED,false);}
            outdoorStatus=text(outdoor.status(),12,MUTED,false);
            if(skiing){button("Каденс лыж • ручной замер",BLUE,this::measureSkiCadence);text("Посчитай полные циклы одинакового хода за 30 секунд. Шагомер телефона не измеряет лыжные циклы. Ручной замер не является текущим показанием.",13,MUTED,false);}if(session)button("Километры и время",BLUE,this::showLiveSplits);
            if(runDashboard)button("Настройки GPS",BLUE,this::openGpsSettings);
            button("Геолокация и шагомер",BLUE,()->outdoor.requestPermissions(this));
            text("Карта улиц загружается через интернет. Маршрут сохраняется на телефоне. Свободный бег и лыжи могут записываться в фоне при активной службе Android. Интервалы и другие виды спорта при сворачивании приостанавливаются.",12,MUTED,false);
        });
    }
    private void measureSkiCadence(){EditText input=new EditText(this);input.setInputType(InputType.TYPE_CLASS_NUMBER);input.setHint("Циклы за 30 секунд");new AlertDialog.Builder(this).setTitle("Каденс лыжного хода").setView(input).setNegativeButton("Отмена",null).setPositiveButton("Записать",(d,x)->{try{int n=RunMetrics.skiCadence(Integer.parseInt(input.getText().toString().trim()));if(n<=0)throw new IllegalArgumentException();skiCadence=n;syncOutdoor();}catch(Exception e){Toast.makeText(this,"Укажи от 1 до 150 циклов",Toast.LENGTH_SHORT).show();}}).show();}
    private void toggleStreetMap(Runnable refresh){
        if(streetsEnabled()){prefs.edit().putBoolean("street_map_v12",false).apply();refresh.run();return;}
        new AlertDialog.Builder(this).setTitle("Уличная карта OpenStreetMap").setMessage("Для загрузки карты нужен интернет. Сервер OpenStreetMap получает запросы участков карты и IP-адрес. Сам трек и история сохраняются на телефоне. Без интернета остаётся схема маршрута.").setNegativeButton("Отмена",null).setPositiveButton("Включить",(d,x)->{prefs.edit().putBoolean("street_map_v12",true).apply();refresh.run();}).show();
    }
    private void addOutdoorSummary(JSONObject data){
        text(OutdoorTracker.summary(data),19,YELLOW,true);if(data.has("manual_ski_cadence"))text("Каденс лыж: "+data.optInt("manual_ski_cadence")+" циклов/мин • ручной замер",16,WHITE,false);
        JSONArray splits=data.optJSONArray("splits");if(splits!=null&&splits.length()>0){text("ВРЕМЯ ПО КИЛОМЕТРАМ",18,BLUE,true);long previous=0;for(int i=0;i<splits.length();i++){long end=splits.optLong(i,0);if(end<=previous)break;text((i+1)+" км • "+formatTime(end-previous)+" • всего "+formatTime(end),16,WHITE,true);previous=end;}text("Время рассчитано по GPS между точками маршрута, без времени на паузе. Значения приблизительные.",13,MUTED,false);}
        else text("Время по километрам ещё не записано для этой тренировки.",13,MUTED,false);
        RouteView v=new RouteView(this,streetsEnabled());content.addView(v,new LinearLayout.LayoutParams(-1,dp(340)));v.setRoute(OutdoorTracker.readPoints(data.optJSONArray("route")));mapControls(v);
    }
    private void showLiveSplits(){page=3;begin();catalogToolbar(this::showTimer);heading("КИЛОМЕТРЫ И ВРЕМЯ","Текущая тренировка • снимок показателей");JSONObject data=outdoor.snapshot(elapsed());addOutdoorSummary(data);button("Обновить показатели",BLUE,this::showLiveSplits);button("К тренировке",YELLOW,this::showTimer);}
    private void showSavedRoute(JSONObject item){
        page=3;begin();heading(item.optString("sport"),"Сохранённый маршрут");JSONObject data=item.optJSONObject("outdoor");if(data!=null)addOutdoorSummary(data);
        button("Включить или выключить карту улиц",BLUE,()->toggleStreetMap(()->showSavedRoute(item)));button("К дневнику",YELLOW,this::showHistory);
    }
    private void showBackup(){
        page=3;begin();heading("РЕЗЕРВНАЯ КОПИЯ","Перенос дневников и настроек на другой телефон");
        text("Перенос из прежнего АНТИСКУФА: не удаляй старое приложение. Сохрани в нём резервную копию и выбери её здесь. Затем скопируй встроенные фотографии и упражнения. Пользовательские фото, отсутствующие в копии, выбери заново.",16,WHITE,false);
        button("ПЕРЕНЕСТИ ФОТО И АНИМАЦИИ ИЗ СТАРОЙ ВЕРСИИ",BLUE,()->{
            final android.content.Context app=getApplicationContext();
            final TextView status=text("Копирование медиатеки…",15,BLUE,true);
            new Thread(()->{
                String message;
                try{int n=LegacyMedia.copyFromInstalled(app);message=n<0?"Медиатека уже сохранена":"Перенесено и проверено файлов: "+n;}
                catch(Exception e){message="Перенос не завершён. Старое приложение не изменено. Проверь свободное место и наличие прежней версии.";}
                final String result=message;
                runOnUiThread(()->{if(!isFinishing()&&!isDestroyed()&&status.isAttachedToWindow())status.setText(result);});
            },"legacy-media-copy").start();
        });
        text("Старое приложение не удаляется. После переноса убедись, что дневник, настройки и фото доступны в новом.",14,YELLOW,true);
        text("Файл не зашифрован. Храни его в защищённом месте и не передавай посторонним. Сохранение и выбор файла выполняются средствами Android.",15,YELLOW,true);
        button("СОХРАНИТЬ РЕЗЕРВНУЮ КОПИЮ",YELLOW,()->{if(session){Toast.makeText(this,"Сначала заверши тренировку",Toast.LENGTH_SHORT).show();return;}Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("application/json");i.addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_TITLE,"ANTISKUF-"+today()+".json");startActivityForResult(i,BACKUP_SAVE);});
        button("Восстановить из копии",BLUE,()->{if(session){Toast.makeText(this,"Сначала заверши тренировку",Toast.LENGTH_SHORT).show();return;}Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/json");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,BACKUP_LOAD);});
        button("Назад",MUTED,this::showSettings);
    }
    private void writeBackup(Uri uri){
        try{JSONObject doc=new JSONObject(),data=new JSONObject();doc.put("format","ANTISKUF-backup");doc.put("version",1);doc.put("date",today());for(java.util.Map.Entry<String,?> row:prefs.getAll().entrySet()){Object v=row.getValue();if(BackupRules.accept(row.getKey(),v))data.put(row.getKey(),v);}doc.put("data",data);byte[] bytes=doc.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);if(bytes.length>32*1024*1024)throw new java.io.IOException("size");
            try(java.io.OutputStream stream=getContentResolver().openOutputStream(uri,"wt")){if(stream==null)throw new java.io.IOException();stream.write(bytes);}
            Toast.makeText(this,"Резервная копия сохранена",Toast.LENGTH_LONG).show();
        }catch(Exception e){Toast.makeText(this,"Не удалось сохранить резервную копию",Toast.LENGTH_LONG).show();}
    }
    private void readBackup(Uri uri){
        if(session)return;
        try{java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();try(InputStream stream=getContentResolver().openInputStream(uri)){if(stream==null)throw new java.io.IOException();byte[] buffer=new byte[8192];int n;while((n=stream.read(buffer))!=-1){if(bytes.size()+n>32*1024*1024)throw new java.io.IOException("size");bytes.write(buffer,0,n);}}
            JSONObject doc=new JSONObject(bytes.toString("UTF-8"));if(!"ANTISKUF-backup".equals(doc.optString("format"))||doc.optInt("version")!=1)throw new java.io.IOException();JSONObject data=doc.getJSONObject("data");if(data.length()==0||data.length()>30000)throw new java.io.IOException();
            java.util.HashMap<String,Object> validated=new java.util.HashMap<>();java.util.Iterator<String> it=data.keys();while(it.hasNext()){String key=it.next();Object v=data.get(key);if(BackupRules.kind(key)==0)continue;if(!BackupRules.accept(key,v))throw new java.io.IOException("type");if(v instanceof String&&(key.equals("history")||key.equals("vo2_history")||key.startsWith("meals_"))){JSONArray arr=new JSONArray((String)v);if(arr.length()>10000)throw new java.io.IOException("array");for(int j=0;j<arr.length();j++)if(arr.optJSONObject(j)==null)throw new java.io.IOException("entry");}validated.put(key,v);}
            if(validated.isEmpty())throw new java.io.IOException();
            new AlertDialog.Builder(this).setTitle("Восстановить данные?").setMessage("Будут восстановлены дневники и поддерживаемые настройки, присутствующие в копии от "+doc.optString("date","неизвестной даты")+". Лучше сначала сохрани текущую копию.").setNegativeButton("Отмена",null).setPositiveButton("Восстановить",(d,x)->{
                if(session)return;SharedPreferences.Editor ed=prefs.edit();
                for(java.util.Map.Entry<String,Object> row:validated.entrySet()){String key=row.getKey();Object v=row.getValue();switch(BackupRules.kind(key)){case 1:ed.putString(key,(String)v);break;case 2:ed.putInt(key,((Number)v).intValue());break;case 3:ed.putBoolean(key,(Boolean)v);break;case 4:ed.putLong(key,((Number)v).longValue());break;}}
                if(ed.commit()){Toast.makeText(this,"Данные восстановлены: "+validated.size()+" записей. Сверь дневник со старой версией.",Toast.LENGTH_LONG).show();showHome();}else Toast.makeText(this,"Не удалось восстановить данные",Toast.LENGTH_LONG).show();
            }).show();
        }catch(Exception e){Toast.makeText(this,"Копия повреждена или не поддерживается",Toast.LENGTH_LONG).show();}
    }
    private final String[] weekMeals={"Завтрак","Обед","Ужин","Перекус"};
    private NutritionData.Recipe weekRecipe(int day,int meal){ArrayList<NutritionData.Recipe> recipes=new ArrayList<>();for(NutritionData.Recipe r:NutritionData.RECIPES)if(r.category.equals(weekMeals[meal]))recipes.add(r);return recipes.get(Math.floorMod(day+meal+prefs.getInt("menu_variant",0),recipes.size()));}
    private double weekFactor(NutritionData.Recipe r,int meal){int goal=prefs.getInt("profile_kcal",0);if(goal<=0)return 1;return Math.max(.35,Math.min(2.5,goal*new double[]{.27,.33,.28,.12}[meal]/Math.max(1,r.totals()[0])));}
    private void showWeekMenu(int chosen){
        page=3;begin();heading("МЕНЮ НА НЕДЕЛЮ","Рецепты и расчёт размера порций");
        final int day=Math.max(0,Math.min(6,chosen));String[] names={"Пн","Вт","Ср","Чт","Пт","Сб","Вс"};
        compactRow(new String[]{"‹ День",names[day],"День ›"},new Runnable[]{()->showWeekMenu(day-1),()->showWeekMenu(day),()->showWeekMenu(day+1)});
        text("День "+(day+1)+" • "+names[day],24,YELLOW,true);
        if(prefs.getInt("profile_kcal",0)<=0){text("Пока показаны стандартные порции. Для расчёта по твоей цели заполни профиль.",15,MUTED,false);button("Настроить питание",BLUE,this::showNutritionProfile);}
        double[] total=new double[4];
        for(int i=0;i<4;i++){final int meal=i;NutritionData.Recipe r=weekRecipe(day,i);double factor=weekFactor(r,i);double[] vals=NutritionData.scale(r.totals(),factor);for(int k=0;k<4;k++)total[k]+=vals[k];inPanel(PURPLE,()->{text(weekMeals[meal]+" • "+r.name,20,WHITE,true);recipeArt(r.art,140,false);text(Math.round(r.weight()*factor)+" г ингредиентов • "+macroLine(vals),16,YELLOW,true);for(int k=0;k<r.ids.length;k++)text(NutritionData.FOODS[r.ids[k]].name+" — "+Math.round(r.grams[k]*factor)+" г",14,WHITE,false);button("Рецепт",BLUE,()->showRecipe(r));button("Добавить порцию в сегодняшний дневник",YELLOW,()->addMeal(r.name,r.category,r.weight()*factor,vals));});}
        text("Итого за день: "+macroLine(total),20,YELLOW,true);text("Пример меню, не лечебная диета. Значения КБЖУ ориентировочные.",14,MUTED,false);
        button("СПИСОК ПРОДУКТОВ НА 7 ДНЕЙ",YELLOW,this::showShopping);button("Другой вариант недели",PURPLE,()->{prefs.edit().putInt("menu_variant",prefs.getInt("menu_variant",0)+1).apply();showWeekMenu(day);});button("К питанию",BLUE,this::showNutrition);
    }
    private void showShopping(){
        page=3;begin();heading("СПИСОК ПРОДУКТОВ","Ингредиенты на семь дней для выбранного меню");
        double[] grams=new double[NutritionData.FOODS.length];for(int d=0;d<7;d++)for(int meal=0;meal<4;meal++){NutritionData.Recipe r=weekRecipe(d,meal);double factor=weekFactor(r,meal);for(int i=0;i<r.ids.length;i++)grams[r.ids[i]]+=r.grams[i]*factor;}
        StringBuilder share=new StringBuilder("АНТИСКУФ • продукты на 7 дней\n");
        String prefix="shopping_"+today()+"_"+prefs.getInt("menu_variant",0)+"_"+prefs.getInt("profile_kcal",0)+"_";
        for(int i=0;i<grams.length;i++){if(grams[i]<=0)continue;final String key=prefix+i;String line=NutritionData.FOODS[i].name+" — "+Math.round(grams[i])+" г";android.widget.CheckBox cb=new android.widget.CheckBox(this);cb.setText(line);cb.setTextColor(WHITE);cb.setTextSize(16);cb.setChecked(prefs.getBoolean(key,false));content.addView(cb);cb.setOnCheckedChangeListener((v,checked)->prefs.edit().putBoolean(key,checked).apply());share.append(line).append('\n');}
        text("Вес указан по состоянию продукта в рецепте: сухой, сырой или готовый. Для покупки сырого мяса и круп учитывай изменение веса при приготовлении.",14,MUTED,false);
        button("Поделиться списком",BLUE,()->{Intent send=new Intent(Intent.ACTION_SEND);send.setType("text/plain");send.putExtra(Intent.EXTRA_TEXT,share.toString());startActivity(Intent.createChooser(send,"Список продуктов"));});button("К меню",YELLOW,()->showWeekMenu(0));
    }
    private void showWaterWeight(){
        page=3;begin();heading("ВОДА И ВЕС","Ручные записи • "+today());String wk="water_"+today(),kg="weight_"+today();
        text("Выпито воды: "+prefs.getInt(wk,0)+" мл",25,YELLOW,true);
        compactRow(new String[]{"+ 150 мл","+ 250 мл","+ 500 мл"},new Runnable[]{()->changeWater(150),()->changeWater(250),()->changeWater(500)});
        button("Исправить количество воды",BLUE,()->{EditText v=new EditText(this);v.setInputType(InputType.TYPE_CLASS_NUMBER);v.setText(""+prefs.getInt(wk,0));new AlertDialog.Builder(this).setTitle("Вода за сегодня, мл").setView(v).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",(d,x)->{try{int n=Integer.parseInt(v.getText().toString());if(n<0||n>30000)throw new Exception();prefs.edit().putInt(wk,n).apply();showWaterWeight();}catch(Exception e){Toast.makeText(this,"Проверь число",Toast.LENGTH_SHORT).show();}}).show();});
        text("Не нужно пить ради выполнения условной нормы. Учитывай жажду, нагрузку и медицинские ограничения.",14,MUTED,false);
        EditText weight=fitnessField("Вес, кг");weight.setText(prefs.getString(kg,""));button("Записать вес",YELLOW,()->{try{double n=fitNumber(weight);if(!Double.isFinite(n)||n<20||n>400)throw new Exception();prefs.edit().putString(kg,Double.toString(n)).apply();showWaterWeight();}catch(Exception e){Toast.makeText(this,"Проверь значение веса",Toast.LENGTH_SHORT).show();}});
        text("Последние 14 дней",20,BLUE,true);for(int i=0;i<14;i++){String day=java.time.LocalDate.now().minusDays(i).toString();if(prefs.contains("water_"+day)||prefs.contains("weight_"+day))text(day+" • вода: "+(prefs.contains("water_"+day)?prefs.getInt("water_"+day,0)+" мл":"—")+" • вес: "+(prefs.contains("weight_"+day)?prefs.getString("weight_"+day,"").replace('.',',')+" кг":"—"),16,WHITE,false);}
        button("К питанию",YELLOW,this::showNutrition);
    }
    private void changeWater(int amount){String k="water_"+today();prefs.edit().putInt(k,Math.min(30000,prefs.getInt(k,0)+amount)).apply();showWaterWeight();}
    private void showSettings() {
        page=1; begin(); text("♛ АНТИСКУФ",22,BLUE,true); text("Настройки",28,WHITE,true);
        mediaSummary=text(mediaStatus,15,WHITE,false);
        if(InstalledVersion.canSave(this)){
            button("Сохранить APK 0.30.3",YELLOW,()->{
                Intent save=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE);
                save.setType("application/vnd.android.package-archive");
                save.putExtra(Intent.EXTRA_TITLE,"ANTISKUF-0.30.3.apk");
                startActivityForResult(save,SAVE_ORIGINAL);
            });
            text("В APK могут быть личные фотографии. Сохрани его в закрытой папке. История тренировок сохраняется отдельно.",14,MUTED,false);
        }
        mediaButtons();
        button("Проверить медиатеку упражнений",BLUE,()->{
            new Thread(()->{
                java.util.Set<String> ids=new java.util.HashSet<>();
                for(ExerciseMedia.Item item:ExerciseMedia.ITEMS){
                    if(hasPhotoMotion(item))ids.add(item.id);
                }
                runOnUiThread(()->{
                    if(!isFinishing()&&!isDestroyed())new AlertDialog.Builder(this).setTitle("Медиатека").setMessage("Встроено 3D-демонстраций: "+ExerciseMedia.ITEMS.length+". Упражнений с фото или GIF из медиатеки: "+ids.size()+".").setPositiveButton("Закрыть",null).show();
                });
            }).start();
        });
        button("Резервное копирование",YELLOW,this::showBackup);
        button("Звук кнопок: "+(prefs.getBoolean("sound",true)?"ВКЛ":"ВЫКЛ"),BLUE,() -> {prefs.edit().putBoolean("sound",!prefs.getBoolean("sound",true)).apply(); showSettings();});
        button("Вибрация кнопок: "+(prefs.getBoolean("vibration",true)?"ВКЛ":"ВЫКЛ"),PURPLE,() -> {prefs.edit().putBoolean("vibration",!prefs.getBoolean("vibration",true)).apply(); showSettings();});
        button("Вибрация событий: "+(prefs.getBoolean("event_vibration",true)?"ВКЛ":"ВЫКЛ"),PURPLE,() -> {prefs.edit().putBoolean("event_vibration",!prefs.getBoolean("event_vibration",true)).apply(); showSettings();});
        button("Проверить сигнал датчика",BLUE,() -> vibrate(SENSOR));
        button("Проверить сигнал завершения тренировки",BLUE,() -> vibrate(FINISH));
        text("Отклик зависит также от системных настроек звука и вибрации Android. Сигналы событий работают на телефоне.",14,MUTED,false);
        if(!packReady())button("Восстановить персональный пакет ZIP",YELLOW,this::pickPack);
        button("Голосовые подсказки: "+(prefs.getBoolean("guide_voice",true)?"ВКЛ":"ВЫКЛ"),PURPLE,()->{boolean enable=!prefs.getBoolean("guide_voice",true);prefs.edit().putBoolean("guide_voice",enable).apply();if(!enable&&voice!=null)voice.stop();showSettings();});
        button("Сигнал окончания отдыха: "+(prefs.getBoolean("rest_bell",true)?"ВКЛ":"ВЫКЛ"),YELLOW,()->{prefs.edit().putBoolean("rest_bell",!prefs.getBoolean("rest_bell",true)).apply();showSettings();});
        button("Проверить звонок отдыха",BLUE,this::restBell);
        button("Отдых по умолчанию: "+prefs.getInt("default_rest",60)+" сек",PURPLE,()->chooseRest(false));
        if(packReady())button("Посмотреть семейную заставку",PURPLE,this::showSplash);
        showPhoto("home");
        button("Выбрать главную обложку",YELLOW,() -> pickPhoto(PICK_HOME));
        showPhoto("training");
        text("Выбранное тренировочное фото появится в предпросмотре итоговой карточки силовой тренировки.",14,MUTED,false);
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
        if(request==SAVE_ORIGINAL){
            if(result==RESULT_OK&&data!=null&&data.getData()!=null)saveOriginal(data.getData());
            return;
        }
        if(request==3102){
            if(result==RESULT_OK&&data!=null&&data.getData()!=null)importMedia(data.getData());
            return;
        }
        if(request==ASK_BY_VOICE){
            if(result!=RESULT_OK || data==null)return;
            java.util.List<String> results=data.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS);
            if(results!=null&&!results.isEmpty()&&results.get(0)!=null&&!results.get(0).trim().isEmpty())showAssistantQuestion(results.get(0).trim());
            else Toast.makeText(this,"Не удалось распознать вопрос. Попробуй ещё раз.",Toast.LENGTH_SHORT).show();
            return;
        }
        if(request==EXPORT_CARD){Bitmap card=pendingCard;boolean share=pendingCardShare;pendingCard=null;pendingCardShare=false;if(result==RESULT_OK&&data!=null&&data.getData()!=null&&card!=null){try{writeCard(data.getData(),card);Toast.makeText(this,"Карточка сохранена",Toast.LENGTH_SHORT).show();if(share)shareCard(data.getData());}catch(Exception e){Toast.makeText(this,"Не удалось сохранить карточку",Toast.LENGTH_LONG).show();}}return;}
        if(result!=RESULT_OK || data==null || data.getData()==null) return;
        if(request==PICK_BODY_PHOTO){analyzeBodyPhoto(data.getData());return;}
        if(request==PICK_DIARY_BEFORE||request==PICK_DIARY_AFTER){String key=request==PICK_DIARY_BEFORE?"diary_before":"diary_after";try{getContentResolver().takePersistableUriPermission(data.getData(),Intent.FLAG_GRANT_READ_URI_PERMISSION);prefs.edit().putString(key,data.getData().toString()).putString(key+"_date",today()).apply();}catch(Exception e){Toast.makeText(this,"Не удалось получить доступ к фото",Toast.LENGTH_LONG).show();}showPhotoDiary();return;}
        if(request==PICK_PACK){importPack(data.getData());return;}
        if(request==BACKUP_SAVE){writeBackup(data.getData());return;}
        if(request==BACKUP_LOAD){readBackup(data.getData());return;}
        if(request!=PICK_HOME && request!=PICK_TRAINING)return;
        Uri uri=data.getData();
        try {
            getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
            prefs.edit().putString(request==PICK_HOME?"home":"training",uri.toString()).apply();
            Toast.makeText(this,"Фотография сохранена",Toast.LENGTH_SHORT).show();
        } catch(Exception e) {Toast.makeText(this,"Не удалось сохранить доступ к фото. Выбери другое.",Toast.LENGTH_LONG).show();}
        showSettings();
    }
    private Bitmap selectedPhoto(String key){
        String value=prefs.getString(key,null);
        if(value==null)return null;
        Uri uri=Uri.parse(value);
        try{
            if(Build.VERSION.SDK_INT>=28){
                return android.graphics.ImageDecoder.decodeBitmap(
                    android.graphics.ImageDecoder.createSource(getContentResolver(),uri),(decoder,info,source)->{
                        int side=Math.max(info.getSize().getWidth(),info.getSize().getHeight());
                        decoder.setTargetSampleSize(Math.max(1,(side+1599)/1600));
                        decoder.setAllocator(android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE);
                    });
            }
            BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;
            try(InputStream in=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,opts);}
            if(opts.outWidth<=0||opts.outHeight<=0)return null;
            opts.inSampleSize=1;while(Math.max(opts.outWidth,opts.outHeight)/opts.inSampleSize>1600)opts.inSampleSize*=2;
            opts.inJustDecodeBounds=false;
            try(InputStream in=getContentResolver().openInputStream(uri)){return BitmapFactory.decodeStream(in,null,opts);}
        }catch(Exception e){return null;}
    }
    private void showPhoto(String key){
        if(!prefs.contains(key))return;
        Bitmap bitmap=selectedPhoto(key);
        if(bitmap==null){text("Фото недоступно. Выбери его повторно в настройках.",14,MUTED,false);return;}
        ImageView image=new ImageView(this);
        image.setImageBitmap(bitmap);image.setAdjustViewBounds(true);image.setMaxHeight(dp(420));image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setContentDescription(key.equals("home")?"Главная обложка":key.equals("training")?"Тренировочное фото":"Фото из дневника");
        content.addView(image,new LinearLayout.LayoutParams(-1,-2));
    }
    private void pickPack(){
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,PICK_PACK);
    }
    private void importPack(Uri uri){
        File temp=new File(getFilesDir(),"personal_tmp"), dest=new File(getFilesDir(),"personal");
        temp.mkdirs();java.util.HashSet<String> needed=new java.util.HashSet<>();needed.add("cover.jpg");needed.add("face.jpg");for(int i=0;i<9;i++)needed.add("splash"+i+".jpg");
        try{
            for(File old:temp.listFiles())old.delete();
            try(InputStream raw=getContentResolver().openInputStream(uri);ZipInputStream zip=new ZipInputStream(raw)){
                ZipEntry e;int total=0;byte[] buf=new byte[8192];
                while((e=zip.getNextEntry())!=null){
                    String name=e.getName();if(!needed.remove(name))throw new java.io.IOException("unexpected entry");
                    File target=new File(temp,name);try(FileOutputStream out=new FileOutputStream(target)){int n;while((n=zip.read(buf))!=-1){total+=n;if(total>10000000)throw new java.io.IOException("too large");out.write(buf,0,n);}}
                    BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;BitmapFactory.decodeFile(target.getPath(),bounds);if(bounds.outWidth<10||bounds.outHeight<10||bounds.outWidth>2400||bounds.outHeight>2400)throw new java.io.IOException("invalid image");
                    zip.closeEntry();
                }
            }
            if(!needed.isEmpty())throw new java.io.IOException("missing images");
            dest.mkdirs();for(File f:temp.listFiles()){File to=new File(dest,f.getName());if(to.exists())to.delete();if(!f.renameTo(to))throw new java.io.IOException("save failed");}
            avatar=null;prefs.edit().remove("home").apply();Toast.makeText(this,"Персональный дизайн установлен",Toast.LENGTH_SHORT).show();showSplash();
        }catch(Exception e){Toast.makeText(this,"Не удалось импортировать. Выбери ANTISKUF-personal.zip",Toast.LENGTH_LONG).show();showSettings();}
    }
    private Bitmap localBitmap(String name){try(InputStream in=LegacyMedia.open(this,"personal/"+name)){return BitmapFactory.decodeStream(in);}catch(Exception e){return BitmapFactory.decodeFile(new File(getFilesDir(),"personal/"+name).getPath());}}
    private void showLocalPhoto(String name){
        Bitmap b=localBitmap(name);if(b==null)return;ImageView image=new ImageView(this);image.setAdjustViewBounds(true);image.setScaleType(ImageView.ScaleType.FIT_CENTER);image.setImageBitmap(b);image.setContentDescription("Персональная обложка");content.addView(image,new LinearLayout.LayoutParams(-1,-2));
    }
    private void showSplash(){
        page=5;begin();heading("Фитнес 40+","");
        final int request=++splashGeneration;
        Bitmap still=heroImage();
        if(still==null)still=localBitmap("splash0.jpg");
        if(still==null){showHome();return;}
        ImageView image=new ImageView(this);
        image.setAdjustViewBounds(true);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImageBitmap(still);
        image.setContentDescription("Семейная заставка");
        content.addView(image,new LinearLayout.LayoutParams(-1,-2));
        button("Войти в АНТИСКУФ",YELLOW,()->{splashGeneration++;showHome();});
        handler.postDelayed(()->{if(page==5&&request==splashGeneration&&!isFinishing()&&!isDestroyed())showHome();},3200);
    }
    private void speak(String message){if(voice!=null&&voiceReady&&prefs.getBoolean("guide_voice",true))voice.speak(message,TextToSpeech.QUEUE_FLUSH,null,"guide"+SystemClock.elapsedRealtime());}
    private void showGymFitness(boolean fitness,int requested){
        page=3;begin();catalogToolbar(this::showSports);heading(fitness?"ФИТНЕС 40+":"ТРЕНАЖЁРНЫЙ ЗАЛ","Готовые комплексы • 4 на странице");
        compactRow(new String[]{fitness?"Зал":"✓ Зал",fitness?"✓ Фитнес":"Фитнес"},new Runnable[]{()->showGymFitness(false,0),()->showGymFitness(true,0)});
        int start=fitness?25:17,end=fitness?28:25,pages=(end-start+3)/4,current=Math.max(0,Math.min(pages-1,requested));
        for(int i=start+current*4;i<Math.min(end,start+current*4+4);i++){final int id=i;inPanel(BLUE,()->{text(guideNames[id],19,WHITE,true);text("Упражнений • "+guidePlans[id].length+"   •   регулируемый круг",14,MUTED,false);preview(ExerciseMedia.find(guidePlans[id][0]),122,()->showGymOverview(id,fitness,current));button("Состав и старт",YELLOW,()->showGymOverview(id,fitness,current));});}
        if(pages>1)compactRow(new String[]{"‹ Назад",(current+1)+" / "+pages,"Далее ›"},new Runnable[]{()->showGymFitness(fitness,current-1),()->{},()->showGymFitness(fitness,current+1)});
        if(!fitness)button("Техника упражнений в зале",BLUE,()->showExerciseCategory("Зал",()->showGymFitness(false,current),0));
        button("Все тренировки",BLUE,this::showSports);softenNewScreen();
    }
    private void showGymOverview(int id,boolean fitness,int pageIndex){
        page=3;begin();catalogToolbar(()->showGymFitness(fitness,pageIndex));heading(guideNames[id],"Круговая программа • настрой под себя");
        text("Выбери лёгкий рабочий вес, оставляй 2–3 повторения в запасе. Для первых занятий достаточно одного круга. Вес пока выбирается вручную и не записывается.",15,MUTED,false);
        for(int i=0;i<guidePlans[id].length;i++){String name=guidePlans[id][i];ExerciseMedia.Item item=ExerciseMedia.find(name);preview(item,120,()->showExercise(item,()->showGymOverview(id,fitness,pageIndex)));if(item!=null)button(name+" • "+guideTargets[id][i]+" повт.",BLUE,()->showExercise(item,()->showGymOverview(id,fitness,pageIndex)));}
        button("НАСТРОИТЬ И НАЧАТЬ",YELLOW,()->prepareCircuit(id,guideTargets[id].clone(),1,120));softenNewScreen();
    }
    private void showGuidePlans(){showGuidePlans(0);}
    private void showGuidePlans(int requested){
        page=3;begin();catalogToolbar(this::showHome);heading("ГОТОВЫЕ ТРЕНИРОВКИ","Короткие страницы • все программы сохранены");
        if(guidedPlan>=0)button("Продолжить текущую программу",YELLOW,this::showGuide);
        compactRow(new String[]{"ИИ-тренер","Мой комплекс","Календарь"},new Runnable[]{this::showAssistant,this::showCustomCircuit,()->showCalendar(0)});
        final int perPage=4;java.util.ArrayList<Integer> ids=new java.util.ArrayList<>();for(int i=0;i<guideNames.length;i++)if(i!=CUSTOM_PLAN)ids.add(i);
        final int pages=Math.max(1,(ids.size()+perPage-1)/perPage),current=Math.max(0,Math.min(pages-1,requested));
        compactRow(new String[]{"Зал","Фитнес"},new Runnable[]{()->showGymFitness(false,0),()->showGymFitness(true,0)});
        text("ПРОГРАММЫ • "+(current+1)+" / "+pages,17,BLUE,true);
        for(int p=current*perPage;p<Math.min(ids.size(),(current+1)*perPage);p++){final int id=ids.get(p);inPanel(id==1?MAGENTA:BLUE,()->{
            text(guideNames[id],19,WHITE,true);text("Упражнений • "+guidePlans[id].length+"   •   "+(id>=3?"настраиваемый круг":id==1?"3 подхода":"2 подхода"),13,MUTED,false);
            preview(ExerciseMedia.find(guidePlans[id][0]),122,()->showGuideOverview(id,current));
            button("Открыть программу",YELLOW,()->showGuideOverview(id,current));
        });}
        compactRow(new String[]{current==0?"Первая страница":"‹ Назад",(current+1)+"/"+pages,current==pages-1?"Последняя":"Далее ›"},new Runnable[]{()->showGuidePlans(current-1),()->{},()->showGuidePlans(current+1)});
        compactRow(new String[]{"Беговые","Лыжные","Все виды спорта"},new Runnable[]{this::showRunning,this::showSki,this::showSports});
        navBar(1);
    }
    private void showGuideOverview(int id,int listPage){
        page=3;begin();catalogToolbar(()->showGuidePlans(listPage));heading(guideNames[id],"Состав программы");
        for(int j=0;j<guidePlans[id].length;j++){
            String name=guidePlans[id][j];
            ExerciseMedia.Item item=ExerciseMedia.find(name);
            text(name+" • "+guideTargets[id][j]+(name.equals("Планка")?" сек":" повт."),16,WHITE,false);
            preview(item,120,()->showExercise(item,()->showGuideOverview(id,listPage)));
        }
        text("Выбирай посильные повторения и отдыхай при необходимости. При боли, головокружении или необычной одышке прекрати тренировку.",14,MUTED,false);
        button("Настроить и начать",YELLOW,()->prepareGuide(id));button("Все программы",BLUE,()->showGuidePlans(listPage));
    }
    private void prepareGuide(int id){
        if(guidedPlan>=0){showGuide();return;}
        if(session){new AlertDialog.Builder(this).setMessage("Сначала заверши активную свободную тренировку.").setPositiveButton("К тренировке",(d,x)->showTimer()).setNegativeButton("Отмена",null).show();return;}
        if(id==CUSTOM_PLAN){showCustomCircuit();return;}if(id>=3){prepareCircuit(id);return;}
        page=3;begin();heading(guideNames[id],"Подготовка • разминка 5–10 минут");
        text("Количество подходов: "+(id==1?3:2)+" на упражнение",18,WHITE,true);
        text("Целевые повторения можно менять во время занятия. Для подтягиваний и брусьев используй опору или помощь при необходимости.",16,MUTED,false);
        EditText rest=new EditText(this);rest.setInputType(InputType.TYPE_CLASS_NUMBER);rest.setText(""+prefs.getInt("default_rest",60));rest.setHint("Отдых, секунд");content.addView(rest);text("Отдых между подходами, с (30–300)",14,BLUE,false);
        button("Начать после разминки",YELLOW,()->{try{int seconds=Integer.parseInt(rest.getText().toString());if(seconds<30||seconds>300)throw new Exception();guideLog=new JSONArray();circuitTargets=null;guideRestActual=seconds;freeRestUntil=0;guidedPlan=id;guidedStep=0;guidedSet=0;guidedSetsDone=0;guidedRepsDone=0;guidedRestSeconds=seconds;guidedRest=false;guidedRunning=false;guidedReps=guideTargets[id][0];sport=guideNames[id];session=true;started=SystemClock.elapsedRealtime();accumulated=0;pulseSum=0;pulseCount=0;pulseMax=0;lastSample=0;samples.clear();vibrate(START);speak("Начинаем тренировку. "+guidePlans[id][0]);showGuide();}catch(Exception e){Toast.makeText(this,"Укажи отдых от 30 до 300 секунд",Toast.LENGTH_SHORT).show();}});
        button("Назад",BLUE,this::showGuidePlans);
    }
    private EditText circuitField(String label,int value){text(label,15,BLUE,true);EditText v=new EditText(this);v.setTextColor(WHITE);v.setInputType(InputType.TYPE_CLASS_NUMBER);v.setText(""+value);content.addView(v);return v;}
    private int circuitNumber(EditText v,int low,int high){int n=Integer.parseInt(v.getText().toString());if(n<low||n>high)throw new IllegalArgumentException();return n;}
    private void prepareCircuit(int id){prepareCircuit(id,null,0,75);}
    private void prepareCircuit(int id,int[] preset,int roundsPreset,int restPreset){
        if(session){showTimer();return;}
        page=3;begin();heading(guideNames[id],"Разминка 5–10 минут • одна станция за другой");
        text("Подбирай посильные повторения, оставляя 2–3 в запасе. При боли, необычной одышке или головокружении остановись.",15,WHITE,false);
        EditText rounds=circuitField("Количество кругов (1–5)",preset==null?(id==3?3:2):roundsPreset);
        EditText rest=circuitField("Отдых между упражнениями, с (30–300)",restPreset);
        EditText between=circuitField("Отдых между кругами, с (60–600)",preset==null?150:180);
        EditText[] targets=new EditText[guidePlans[id].length];
        if(id==3){
            EditText pull=circuitField("Максимум чистых подтягиваний (например, 15)",prefs.getInt("coach_pull",15));
            EditText dip=circuitField("Максимум отжиманий на брусьях (например, 20)",prefs.getInt("coach_dip",20));
            button("Подобрать рабочие повторения • 60 % от максимума",BLUE,()->{try{int a=circuitNumber(pull,1,100),b=circuitNumber(dip,1,150);targets[0].setText(""+Math.max(1,(int)Math.floor(a*.6)));targets[1].setText(""+Math.max(1,(int)Math.floor(b*.6)));}catch(Exception ex){Toast.makeText(this,"Укажи реальные максимумы",Toast.LENGTH_SHORT).show();}});
        }
        for(int i=0;i<targets.length;i++){
            String name=guidePlans[id][i];
            targets[i]=circuitField((i+1)+". "+name+(name.equals("Выпады назад")?" • повторения на обе ноги":name.equals("Планка")?" • секунды":" • повторения"),preset==null?guideTargets[id][i]:preset[i]);
            ExerciseMedia.Item item=ExerciseMedia.find(name);
            if(item!=null)content.addView(new MotionTile(this,item.id),new LinearLayout.LayoutParams(-1,dp(110)));
        }
        button("НАЧАТЬ ТРЕНИРОВКУ ПОСЛЕ РАЗМИНКИ",YELLOW,()->{try{
            int n=circuitNumber(rounds,1,5),s=circuitNumber(rest,30,300),c=circuitNumber(between,60,600);int[] t=new int[targets.length];for(int i=0;i<t.length;i++)t[i]=circuitNumber(targets[i],1,100);
            if(session||guidedPlan>=0){showTimer();return;}
            startCircuit(id,t,n,s,c);
        }catch(Exception ex){Toast.makeText(this,"Проверь значения: от 1 до 5 кругов, отдых в указанных пределах, от 1 до 100 повторений.",Toast.LENGTH_LONG).show();}});
        button("Назад",BLUE,this::showGuidePlans);
    }
    private void startCircuit(int id,int[] t,int n,int s,int c){
        if(session||guidedPlan>=0){showTimer();return;}
        if(id<3||id>=guidePlans.length||t.length!=guidePlans[id].length||!CustomLogic.valid(n,s,c,t))throw new IllegalArgumentException();
        outdoor.reset();outdoorPermissionAsked=false;
        circuitRounds=n;circuitRest=c;circuitTargets=t;guideLog=new JSONArray();guidedPlan=id;guidedStep=0;guidedSet=0;guidedSetsDone=0;guidedRepsDone=0;guidedRestSeconds=s;guideRestActual=s;guidedRest=false;guidedRunning=false;guidedReps=t[0];freeRestUntil=0;restUntil=0;sport=guideNames[id];session=true;started=SystemClock.elapsedRealtime();accumulated=0;pulseSum=0;pulseCount=0;pulseMax=0;lastSample=0;samples.clear();vibrate(START);speak("Первый круг. "+currentExercise());showGuide();
    }
    private boolean customAllowed(ExerciseMedia.Item item){
        if(item==null)return false;return item.category.equals("Турник")||item.category.equals("Брусья")||item.category.equals("Отжимания")||item.category.equals("Ноги")||item.category.equals("Корпус")||item.category.equals("Зал");
    }
    private void showCustomCircuit(){
        if(session||guidedPlan>=0){showTimer();return;}
        page=3;begin();catalogToolbar(this::showGuidePlans);heading("МОЙ КОМПЛЕКС","Конструктор круговой тренировки");
        text("Выбери от 2 до 6 упражнений в нужной последовательности. Для планки указывай секунды, для выпадов — суммарное число повторений на обе ноги. Не тренируйся до отказа.",15,MUTED,false);
        ArrayList<String> options=new ArrayList<>();options.add("Не использовать");for(ExerciseMedia.Item item:ExerciseMedia.ITEMS)if(customAllowed(item))options.add(item.name);
        JSONObject saved;try{saved=new JSONObject(prefs.getString("custom_circuit","{}"));}catch(Exception e){saved=new JSONObject();}
        JSONArray entries=saved.optJSONArray("entries");
        EditText rounds=circuitField("Кругов (1–5)",saved.optInt("rounds",1)),rest=circuitField("Отдых между упражнениями, с (30–300)",saved.optInt("rest",90)),between=circuitField("Отдых между кругами, с (60–600)",saved.optInt("between",180));
        android.widget.Spinner[] choices=new android.widget.Spinner[6];EditText[] reps=new EditText[6];
        String[] labels=options.toArray(new String[0]);
        for(int i=0;i<6;i++){final int index=i;JSONObject entry=entries==null?null:entries.optJSONObject(i);String def=i==0?"Отжимания от стены":i==1?"Приседания к стулу":"Не использовать";String name=entry!=null?entry.optString("name"):entries==null?def:"Не использовать";
            inPanel(BLUE,()->{text("Упражнение "+(index+1),17,WHITE,true);choices[index]=trainerChoice(labels,Math.max(0,options.indexOf(name)));
                FrameLayout pose=new FrameLayout(this);
                content.addView(pose,new LinearLayout.LayoutParams(-1,-2));
                choices[index].setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
                    public void onNothingSelected(android.widget.AdapterView<?> parent){pose.removeAllViews();}
                    public void onItemSelected(android.widget.AdapterView<?> parent,View view,int pos,long id){
                        pose.removeAllViews();
                        ExerciseMedia.Item item=ExerciseMedia.find(options.get(pos));
                        if(item!=null)pose.addView(new MotionTile(MainActivity.this,item.id),new FrameLayout.LayoutParams(-1,dp(126)));
                    }
                });
                reps[index]=circuitField("Повторения (для планки — секунды)",entry==null?5:entry.optInt("count",5));});
        }
        button("СОХРАНИТЬ КОМПЛЕКС",BLUE,()->saveCustomCircuit(choices,reps,options,rounds,rest,between,false));button("СОХРАНИТЬ И НАЧАТЬ ПОСЛЕ РАЗМИНКИ",YELLOW,()->saveCustomCircuit(choices,reps,options,rounds,rest,between,true));
        text("Начинай с посильного объёма. Комплекс хранится на этом телефоне и включается в резервную копию.",14,MUTED,false);button("К готовым программам",BLUE,this::showGuidePlans);button("На главную",MUTED,this::showHome);
    }
    private void saveCustomCircuit(android.widget.Spinner[] choices,EditText[] reps,ArrayList<String> options,EditText rounds,EditText rest,EditText between,boolean start){
        if(session||guidedPlan>=0){showTimer();return;}
        try{
            int n=circuitNumber(rounds,1,5),s=circuitNumber(rest,30,300),c=circuitNumber(between,60,600);
            ArrayList<String> names=new ArrayList<>();ArrayList<Integer> counts=new ArrayList<>();JSONArray entries=new JSONArray();
            for(int i=0;i<choices.length;i++){int index=choices[i].getSelectedItemPosition();if(index<=0)continue;String name=options.get(index);if(!customAllowed(ExerciseMedia.find(name))||names.contains(name))throw new IllegalArgumentException();int count=circuitNumber(reps[i],1,100);names.add(name);counts.add(count);JSONObject row=new JSONObject();row.put("name",name);row.put("count",count);entries.put(row);}
            int[] targets=new int[counts.size()];for(int i=0;i<targets.length;i++)targets[i]=counts.get(i);if(!CustomLogic.valid(n,s,c,targets))throw new IllegalArgumentException();
            JSONObject plan=new JSONObject();plan.put("rounds",n);plan.put("rest",s);plan.put("between",c);plan.put("entries",entries);
            if(!prefs.edit().putString("custom_circuit",plan.toString()).commit())throw new java.io.IOException();
            if(start){if(recoveryState()==2){Toast.makeText(this,"Сегодня лучше отложить тренировку и оценить самочувствие",Toast.LENGTH_LONG).show();showRecovery();return;}guidePlans[CUSTOM_PLAN]=names.toArray(new String[0]);guideTargets[CUSTOM_PLAN]=targets.clone();startCircuit(CUSTOM_PLAN,targets,n,s,c);}
            else{Toast.makeText(this,"Твой комплекс сохранён",Toast.LENGTH_SHORT).show();showCustomCircuit();}
        }catch(IllegalArgumentException e){Toast.makeText(this,"Выбери 2–6 разных упражнений, 1–100 повторений или секунд и допустимое время отдыха.",Toast.LENGTH_LONG).show();}catch(Exception e){Toast.makeText(this,"Не удалось сохранить комплекс",Toast.LENGTH_LONG).show();}
    }
    private void showSetLog(JSONObject item){page=3;begin();heading("ДНЕВНИК ПОДХОДОВ",item.optString("sport"));JSONArray log=item.optJSONArray("exercise_log");if(log!=null)for(int i=0;i<log.length();i++){JSONObject set=log.optJSONObject(i);if(set!=null)text((item.has("rounds")?"Круг ":"Подход ")+set.optInt("round")+" • "+set.optString("exercise")+" — "+set.optInt("count")+" "+set.optString("unit"),17,WHITE,false);}button("К дневнику",YELLOW,this::showHistory);}
    private int guideSetTarget(){return guidedPlan>=3?circuitRounds:guidedPlan==1?3:2;}
    private int guideTarget(){return guidedPlan>=3&&circuitTargets!=null?circuitTargets[guidedStep]:guideTargets[guidedPlan][guidedStep];}
    private String currentExercise(){return guidePlans[guidedPlan][guidedStep];}
    private void showGuide(){
        if(guidedPlan<0){showGuidePlans();return;}
        page=7;begin();heading(guideNames[guidedPlan],"УПРАЖНЕНИЕ "+(guidedStep+1)+" / "+guidePlans[guidedPlan].length+(guidedPlan>=3?" • КРУГ ":" • ПОДХОД ")+(guidedSet+1)+" / "+guideSetTarget());
        ProgressBar progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(guidePlans[guidedPlan].length*guideSetTarget());progress.setProgress(guidedSetsDone);progress.setProgressTintList(android.content.res.ColorStateList.valueOf(BLUE));content.addView(progress,new LinearLayout.LayoutParams(-1,dp(12)));
        heart=text(monitor.pulseText(),25,BLUE,true);heartStatus=text(monitor.status(),14,MUTED,false);
        guideTitle=text(guidedRest?"ОТДЫХ • дальше "+currentExercise():currentExercise(),26,YELLOW,true);
        if(guidedRest){
            ExerciseMedia.Item next=ExerciseMedia.find(currentExercise());
            preview(next,140,()->showExercise(next,this::showGuide));
        }
        if(!guidedRest){ExerciseMedia.Item item=ExerciseMedia.find(currentExercise());addMotion(item,260);muscleText(item);if(item!=null){text("✓ "+item.good,15,0xff9bf8c2,false);text("✕ "+item.bad,15,0xffff8290,false);}}
        guideRing=addRing("ПОДХОД / ОТДЫХ");guideClock=text("",1,MUTED,false);guideClock.setVisibility(View.GONE);
        if(!guidedRest){boolean plank=currentExercise().equals("Планка");text(plank?"Время удержания, с":currentExercise().equals("Выпады назад")?"Укажи общее число повторений на обе ноги":"Укажи фактическое количество повторений",15,MUTED,false);
            LinearLayout counts=new LinearLayout(this);counts.setGravity(Gravity.CENTER);content.addView(counts);Button minus=new Button(this);minus.setText("−");counts.addView(minus);TextView value=new TextView(this);value.setTextColor(WHITE);value.setTextSize(34);value.setGravity(Gravity.CENTER);value.setText(""+guidedReps);counts.addView(value,new LinearLayout.LayoutParams(0,-2,1));Button plus=new Button(this);plus.setText("+");counts.addView(plus);
            minus.setOnClickListener(v->{guidedReps=Math.max(0,guidedReps-1);value.setText(""+guidedReps);});plus.setOnClickListener(v->{guidedReps=Math.min(300,guidedReps+1);value.setText(""+guidedReps);});
        }
        guideAction=new Button(this);guideAction.setAllCaps(false);guideAction.setTextSize(19);guideAction.setTextColor(BG);guideAction.setBackground(shape(YELLOW,YELLOW));guideAction.setMinHeight(dp(64));content.addView(guideAction,new LinearLayout.LayoutParams(-1,-2));guideAction.setOnClickListener(v->guideNext());
        button("Совет помощника • текущее упражнение",BLUE,this::showTrainingTip);
        if(guidedRest)button("Добавить 30 секунд отдыха",BLUE,()->{restUntil+=30000;guideRestActual+=30;updateGuide();});
        button("Закончить тренировку",PURPLE,()->new AlertDialog.Builder(this).setMessage("Сохранить выполненные подходы и завершить?").setNegativeButton("Продолжить",null).setPositiveButton("Завершить",(d,x)->finishGuide()).show());
        button("На главную (занятие остаётся активным)",MUTED,this::showHome);updateGuide();
    }
    private void guideNext(){
        if(guidedPlan<0)return;
        if(guidedSetsDone>=guidePlans[guidedPlan].length*guideSetTarget()){finishGuide();return;}
        if(guidedRest){guidedRest=false;guidedRunning=false;restUntil=0;speak("Следующий подход. "+currentExercise());showGuide();return;}
        if(!guidedRunning){guidedRunning=true;stepStarted=SystemClock.elapsedRealtime();vibrate(START);speak(currentExercise()+". Начали.");updateGuide();return;}
        try{JSONObject set=new JSONObject();set.put("exercise",currentExercise());set.put("count",guidedReps);set.put("unit",currentExercise().equals("Планка")?"сек":"повт.");set.put("round",guidedSet+1);guideLog.put(set);}catch(Exception ignored){}
        guidedSetsDone++;if(!currentExercise().equals("Планка"))guidedRepsDone+=guidedReps;
        guidedRunning=false;vibrate(new long[]{0,160,100,160});guideRestActual=guidedRestSeconds;
        WorkoutLogic.Next next=WorkoutLogic.advance(guidedStep,guidedSet,guidePlans[guidedPlan].length,guideSetTarget(),guidedPlan>=3,guidedRestSeconds,circuitRest);if(next.finished){finishGuide();return;}guidedStep=next.exercise;guidedSet=next.set;guideRestActual=next.rest;
        guidedReps=guideTarget();guidedRest=true;restUntil=SystemClock.elapsedRealtime()+guideRestActual*1000L;speak("Отдых. "+guideRestActual+" секунд.");showGuide();
    }
    private void updateGuide(){
        if(guidedPlan<0)return;long now=SystemClock.elapsedRealtime();
        if(guidedRest&&now>=restUntil){guidedRest=false;guidedRunning=false;restUntil=0;restBell();speak("Отдых завершён. Следующий подход.");if(page==7)showGuide();return;}
        if(guideClock==null||page!=7)return;
        if(guideRing!=null){long ms=guidedRest?Math.max(0,restUntil-now+999):guidedRunning?now-stepStarted:0;guideRing.setTime(formatTime(ms),guidedRest?Math.min(1f,ms/(guideRestActual*1000f)):guidedRunning?(ms%60000)/60000f:0f,guidedRest?"ОТДЫХ":guidedRunning?"ПОДХОД":"ГОТОВ?",guidedRest||guidedRunning);}
        if(guidedRest){guideClock.setText(formatTime(Math.max(0,restUntil-now+999)));guideAction.setText("Пропустить отдых");}
        else if(guidedRunning){guideClock.setText(formatTime(now-stepStarted));guideAction.setText("Подход выполнен");}
        else{guideClock.setText("ГОТОВ?");guideAction.setText("Начать подход");}
    }
    private void finishGuide(){
        if(guidedPlan<0)return;int sets=guidedSetsDone,reps=guidedRepsDone;long duration=elapsed();if(!saveHistory(duration)){guidedStep=Math.min(guidedStep,guidePlans[guidedPlan].length-1);guidedSet=Math.min(guidedSet,guideSetTarget()-1);guidedRunning=false;guidedRest=false;new AlertDialog.Builder(this).setMessage("Результат не сохранён. Повтори сохранение.").setCancelable(false).setPositiveButton("Повторить",(d,x)->finishGuide()).setNegativeButton("К тренировке",(d,x)->showGuide()).show();return;}prefs.edit().putLong("last_duration",duration).apply();guidedPlan=-1;guidedRunning=false;guidedRest=false;started=0;accumulated=0;session=false;vibrate(FINISH);speak("Тренировка завершена. Отличная работа.");
        page=3;begin();heading("ТРЕНИРОВКА ЗАВЕРШЕНА","Результат сохранён");text("Подходы: "+sets,28,YELLOW,true);text("Повторения: "+reps,24,WHITE,true);text("Время занятия: "+formatTime(duration),21,BLUE,true);addLatestAchievement();button("Разобрать результат с помощником",PURPLE,()->showAssistantQuestion("Мой прогресс"));button("Мой прогресс",YELLOW,this::showHistory);button("На главную",BLUE,this::showHome);
    }
    private void showMotion(String name,String muscles,String technique,String mistakes){ExerciseMedia.Item item=ExerciseMedia.find(name);if(item!=null)showExercise(item);else showExercises();}
    private class MotionView extends View{
        final String name;final Paint p=new Paint(3);boolean playing=true,slow=false;float phase=0;long last=0;
        MotionView(String name){super(MainActivity.this);this.name=name;setContentDescription("Схематическое движение "+name);}
        void toggle(){playing=!playing;last=0;invalidate();}
        void line(Canvas c,float x,float y,float xx,float yy,int color,float width){p.setColor(color);p.setStrokeWidth(width);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x,y,xx,yy,p);}
        void head(Canvas c,float x,float y){
            p.setColor(0xffc99577);c.drawOval(x-13,y-17,x+13,y+17,p);
            if(avatar!=null){c.save();Path clip=new Path();clip.addOval(new RectF(x-13,y-17,x+13,y+17),Path.Direction.CW);c.clipPath(clip);c.drawBitmap(avatar,null,new RectF(x-13,y-17,x+13,y+17),p);c.restore();}
        }
        void body(Canvas c,float sx,float sy,float hx,float hy){line(c,sx,sy,hx,hy,0xffc99577,29);line(c,sx,sy,hx,hy,0xff36e386,12);}
        @Override protected void onDraw(Canvas c){super.onDraw(c);long now=SystemClock.elapsedRealtime();if(playing&&last!=0)phase+=(Math.min(50,now-last)/(slow?6000f:3000f));last=now;float t=(float)(.5-.5*Math.cos(phase*2*Math.PI));
            c.drawColor(0xff101024);c.save();float scale=Math.min(getWidth()/300f,getHeight()/250f);c.translate((getWidth()-300*scale)/2,(getHeight()-250*scale)/2);c.scale(scale,scale);
            int skin=0xffd5a181,active=0xff36e386,shorts=0xff31395c;line(c,18,226,282,226,0xff48517e,2);
            if(name.equals("Подтягивания")){
                line(c,56,30,244,30,BLUE,6);float y=112-54*t;
                body(c,150,y+21,150,y+71);head(c,150,y);
                for(int sign:new int[]{-1,1}){float hand=150+sign*65,elbow=150+sign*(43+12*t);line(c,150+sign*19,y+22,elbow,73+12*t,active,14);line(c,elbow,73+12*t,hand,30,skin,11);line(c,150+sign*9,y+70,150+sign*12,y+108,shorts,16);line(c,150+sign*12,y+108,150+sign*11,y+145,skin,11);}
            }else if(name.equals("Брусья")){
                line(c,83,106,83,226,BLUE,5);line(c,217,106,217,226,BLUE,5);line(c,62,106,104,106,BLUE,6);line(c,196,106,238,106,BLUE,6);float y=41+42*t;body(c,150,y+20,150,y+70);head(c,150,y);
                for(int sign:new int[]{-1,1}){float hand=150+sign*67,elbow=150+sign*(43+14*t);line(c,150+sign*19,y+22,elbow,91+28*t,active,14);line(c,elbow,91+28*t,hand,106,skin,11);line(c,150+sign*9,y+70,150+sign*11,y+111,shorts,16);line(c,150+sign*11,y+111,150+sign*10,y+140,skin,11);}
            }else if(name.startsWith("Приседания")){
                float hipY=121+40*t,hipX=144-22*t,shoulderX=hipX+22*t,shoulderY=hipY-57;
                body(c,shoulderX,shoulderY,hipX,hipY);head(c,shoulderX,shoulderY-19);line(c,shoulderX,shoulderY,shoulderX+44,shoulderY+4,skin,12);line(c,hipX,hipY,158+28*t,174,active,20);line(c,158+28*t,174,150,221,skin,13);line(c,146,223,173,223,shorts,9);
            }else if(name.equals("Ягодичный мост")){
                float y=209-57*t;head(c,65,206);line(c,83,210,150,y,active,24);line(c,150,y,211,162,shorts,21);line(c,211,162,226,222,skin,14);line(c,224,223,249,223,shorts,9);line(c,84,219,144,219,skin,10);
            }else{
                boolean plank=name.equals("Планка");float y=plank?150:100+60*t;float hx=190,hy=plank?177:145+35*t;body(c,112,y,hx,hy);head(c,91,y-6);line(c,hx,hy,227,hy+23,shorts,20);line(c,227,hy+23,265,219,skin,13);line(c,265,219,279,222,shorts,9);
                if(plank){line(c,112,y,111,219,active,14);line(c,111,219,81,219,skin,12);}else{line(c,112,y,134+31*t,166+14*t,active,15);line(c,134+31*t,166+14*t,112,220,skin,12);}
            }
            c.restore();if(playing&&isShown())postInvalidateOnAnimation();
        }
    }
    private String dayData(String key){return key+"_"+today();}
    private void showHabits(){
        page=3;begin();heading("Привычки","Отмечай действия за сегодня");
        String[] habits={"Выпил воды","Прогулялся","Сделал разминку","Отказался от сигарет сегодня","День без алкоголя","Подготовился ко сну"};
        for(int i=0;i<habits.length;i++){final String key=dayData("habit"+i);boolean checked=prefs.getBoolean(key,false);button((checked?"✓ ":"○ ")+habits[i],checked?YELLOW:BLUE,()->{prefs.edit().putBoolean(key,!checked).apply();showHabits();});}
        text("Отметки хранятся на телефоне. При алкогольной зависимости для безопасного отказа от алкоголя может потребоваться помощь врача.",14,MUTED,false);button("На главную",YELLOW,this::showHome);
    }
    private static final String[] NUT_KEYS={"kcal","protein","fat","carb"};
    private static final String[] NUT_LABELS={"Ккал","Белки, г","Жиры, г","Углеводы, г"};
    private double[] nutritionTotals(String day){
        double[] n=new double[4];for(int i=0;i<4;i++){try{n[i]=Double.parseDouble(prefs.getString("nut_"+NUT_KEYS[i]+"_"+day,"0"));}catch(Exception ignored){}n[i]+=prefs.getInt(NUT_KEYS[i]+"_"+day,0);}return n;
    }
    private String nutFmt(double v){return String.format(Locale.ROOT,"%.1f",v).replaceAll("\\.0$","");}
    private String macroLine(double[] v){return Math.round(v[0])+" ккал   •   Б "+nutFmt(v[1])+"   Ж "+nutFmt(v[2])+"   У "+nutFmt(v[3])+" г";}
    private JSONArray meals(String day){try{return new JSONArray(prefs.getString("meals_"+day,"[]"));}catch(Exception e){return new JSONArray();}}
    private void addMeal(String name,String category,double grams,double[] v){
        try{if(name==null||name.trim().isEmpty()||!Double.isFinite(grams)||grams<0||v==null||v.length!=4)throw new IllegalArgumentException();for(double x:v)if(!Double.isFinite(x)||x<0)throw new IllegalArgumentException();String day=today();JSONArray a=meals(day);JSONObject row=new JSONObject();row.put("name",name);row.put("category",category);row.put("grams",grams);JSONArray n=new JSONArray();for(double x:v)n.put(x);row.put("n",n);a.put(row);
            SharedPreferences.Editor e=prefs.edit().putString("meals_"+day,a.toString());for(int i=0;i<4;i++){String k="nut_"+NUT_KEYS[i]+"_"+day;double old=WorkoutLogic.numberOr(prefs.getString(k,"0"),0);e.putString(k,Double.toString(old+v[i]));}if(!e.commit())throw new java.io.IOException("save");
            Toast.makeText(this,"Добавлено в дневник",Toast.LENGTH_SHORT).show();showNutrition();
        }catch(Exception e){Toast.makeText(this,"Не удалось сохранить",Toast.LENGTH_SHORT).show();}
    }
    private void showNutrition(){
        page=3;begin();heading("ПИТАНИЕ • КБЖУ","Топливо для твоей тренировки");navBar(2);
        double[] totals=nutritionTotals(today());int goal=prefs.getInt("nutrition_goal",0);
        inPanel(BLUE,()->{text("СЕГОДНЯ",16,BLUE,true);text(Math.round(totals[0])+" ккал"+(goal>0?" / "+goal:""),35,YELLOW,true);
            if(goal>0){ProgressBar p=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);p.setMax(goal);p.setProgress((int)Math.min(goal,totals[0]));p.setProgressTintList(android.content.res.ColorStateList.valueOf(BLUE));content.addView(p,new LinearLayout.LayoutParams(-1,dp(12)));}
            LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);content.addView(row);for(int i=1;i<4;i++){TextView t=new TextView(this);t.setText(NUT_LABELS[i]+"\n"+nutFmt(totals[i]));t.setTextColor(i==1?BLUE:i==2?PURPLE:YELLOW);t.setTextSize(16);t.setGravity(Gravity.CENTER);row.addView(t,new LinearLayout.LayoutParams(0,dp(66),1));}
            if(prefs.getInt("profile_kcal",0)>0){text("Цель: Б "+prefs.getInt("profile_protein",0)+" г • Ж "+prefs.getInt("profile_fat",0)+" г • У "+prefs.getInt("profile_carb",0)+" г",15,WHITE,true);}
            button(goal>0?"Изменить дневную цель":"Указать дневную норму калорий",MUTED,this::setNutritionGoal);
        });
        button("МОЙ ПРОФИЛЬ • рассчитать КБЖУ",YELLOW,this::showNutritionProfile);
        button("Меню на неделю и список покупок",PURPLE,()->showWeekMenu(0));button("Дневник воды и веса",BLUE,this::showWaterWeight);
        if(prefs.getInt("profile_kcal",0)>0)button("Меню под мою цель",PURPLE,this::showPersonalMenu);
        button("🍳  РЕЦЕПТЫ • ЧТО ПРИГОТОВИТЬ",YELLOW,()->showRecipes("Все"));
        button("＋  Продукты • рассчитать порцию",BLUE,this::showFoodCatalog);
        button("＋  Ввести КБЖУ по данным упаковки",PURPLE,this::manualMeal);
        text("ДНЕВНИК ПИТАНИЯ",20,WHITE,true);
        JSONArray list=meals(today());if(list.length()==0)text("Добавь первый продукт или готовое блюдо.",16,MUTED,false);
        for(int i=list.length()-1;i>=0;i--){JSONObject entry=list.optJSONObject(i);if(entry==null)continue;final int index=i;inPanel(PURPLE,()->{text(entry.optString("category")+" • "+entry.optString("name"),18,WHITE,true);JSONArray n=entry.optJSONArray("n");double[] v=new double[4];if(n!=null)for(int k=0;k<4;k++)v[k]=n.optDouble(k,0);text(macroLine(v),14,BLUE,false);button("Удалить запись",MUTED,()->new AlertDialog.Builder(this).setMessage("Удалить эту запись?").setNegativeButton("Отмена",null).setPositiveButton("Удалить",(d,x)->removeMeal(index)).show());});}
        text("КБЖУ ориентировочные: вес съедобной части, указано сырое или готовое состояние. Сверяй с упаковкой. Цель задаёшь самостоятельно.",14,MUTED,false);
        button("На главную",YELLOW,this::showHome);
    }
    private void removeMeal(int index){
        String day=today();JSONArray old=meals(day);JSONObject item=old.optJSONObject(index);if(item==null)return;JSONArray n=item.optJSONArray("n");JSONArray next=new JSONArray();for(int i=0;i<old.length();i++)if(i!=index)next.put(old.opt(i));SharedPreferences.Editor ed=prefs.edit().putString("meals_"+day,next.toString());
        for(int k=0;k<4;k++){String key="nut_"+NUT_KEYS[k]+"_"+day;double value=WorkoutLogic.numberOr(prefs.getString(key,"0"),0);ed.putString(key,Double.toString(Math.max(0,value-(n==null?0:n.optDouble(k,0)))));}if(ed.commit())showNutrition();else Toast.makeText(this,"Не удалось удалить запись",Toast.LENGTH_SHORT).show();
    }
    private void setNutritionGoal(){
        EditText field=new EditText(this);field.setInputType(InputType.TYPE_CLASS_NUMBER);field.setHint("0 — без цели");field.setText(""+prefs.getInt("nutrition_goal",0));
        new AlertDialog.Builder(this).setTitle("Твоя дневная цель, ккал").setView(field).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",(d,x)->{try{int v=Integer.parseInt(field.getText().toString());if(v<0||v>20000)throw new Exception();prefs.edit().putInt("nutrition_goal",v).remove("profile_kcal").apply();showNutrition();}catch(Exception e){Toast.makeText(this,"Введи корректное значение",Toast.LENGTH_SHORT).show();}}).show();
    }
    private EditText profileNumber(String title,String key,String hint){
        text(title,16,WHITE,true);EditText f=new EditText(this);f.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);f.setTextColor(WHITE);f.setHintTextColor(MUTED);f.setHint(hint);f.setText(prefs.getString("profile_"+key,""));content.addView(f,new LinearLayout.LayoutParams(-1,-2));return f;
    }
    private android.widget.Spinner profileChoice(String label,String key,String[] options){
        text(label,16,WHITE,true);android.widget.Spinner s=new android.widget.Spinner(this);s.setAdapter(new android.widget.ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,options));content.addView(s,new LinearLayout.LayoutParams(-1,dp(52)));s.setSelection(Math.max(0,Math.min(options.length-1,prefs.getInt("profile_"+key,0))));return s;
    }
    private double profileValue(EditText f){return Double.parseDouble(f.getText().toString().trim().replace(',','.'));}
    private void showNutritionProfile(){
        page=3;begin();heading("МОЙ ПРОФИЛЬ","Персональный ориентир питания для взрослых");
        EditText weight=profileNumber("Вес, кг","weight","Например, 86"),height=profileNumber("Рост, см","height","Например, 178"),age=profileNumber("Возраст, лет","age","Например, 42");
        android.widget.Spinner sex=profileChoice("Пол для расчётной формулы","sex",new String[]{"Мужской","Женский"});
        android.widget.Spinner activity=profileChoice("Уровень активности","activity",new String[]{"Низкая • преимущественно сидя","Лёгкая • регулярные прогулки","Средняя • тренировки 3–5 раз в неделю","Высокая • большие нагрузки"});
        android.widget.Spinner goal=profileChoice("Цель","goal",new String[]{"Поддержание веса","Постепенное снижение веса","Набор массы","Выносливость"});
        EditText fat=profileNumber("Процент жира, если известен (необязательно)","bodyfat","Например, 22");EditText lean=profileNumber("Безжировая масса, кг (необязательно)","lean","Если измерена");EditText muscle=profileNumber("Мышечная масса, кг (необязательно)","muscle","Показание весов");
        text("Безжировая масса включает мышцы, кости и органы. Мышечная масса — не то же самое. Если известен только вес мышц, расчёт энергии использует рост, вес и возраст.",14,MUTED,false);
        text("Оценка не предназначена для беременности, грудного вскармливания, несовершеннолетних, заболеваний с особыми требованиями к питанию или расстройств пищевого поведения.",14,MUTED,false);
        button("РАССЧИТАТЬ МОЮ НОРМУ КБЖУ",YELLOW,()->{try{
            double w=profileValue(weight),h=profileValue(height),a=profileValue(age),bf=fat.getText().toString().trim().isEmpty()?0:profileValue(fat),ff=lean.getText().toString().trim().isEmpty()?0:profileValue(lean),mm=muscle.getText().toString().trim().isEmpty()?0:profileValue(muscle);
            int sx=sex.getSelectedItemPosition(),ac=activity.getSelectedItemPosition(),go=goal.getSelectedItemPosition();
            if(!Double.isFinite(w+h+a+bf+ff+mm)||a!=Math.floor(a)||sx<0||sx>1||ac<0||ac>3||go<0||go>3||w<35||w>300||h<125||h>230||a<18||a>90||bf<0||bf>=65||(bf>0&&bf<5)||ff<0||ff>w||(ff>0&&ff<w*.35)||mm<0||mm>w|| (ff>0&&mm>ff))throw new Exception();
            if(bf>0){double fromFat=w*(1-bf/100);if(ff>0&&Math.abs(ff-fromFat)>w*.05)throw new Exception();if(ff==0)ff=fromFat;}
            if(ff>0&&mm>ff)throw new Exception();
            double bmi=w/Math.pow(h/100,2);double rest=ff>0?19.7*ff+413:10*w+6.25*h-5*a+(sx==0?5:-161);
            double maintenance=rest*new double[]{1.3,1.5,1.7,1.95}[ac];
            if(bmi<18.5&&go==1){Toast.makeText(this,"При низком ИМТ не рассчитываем дефицит. Выбери поддержание и обсуди питание с врачом.",Toast.LENGTH_LONG).show();return;}
            double target=maintenance+(go==1?-Math.min(300,maintenance*.10):go==2?Math.min(250,maintenance*.08):0);
            if(target<(sx==0?1500:1200)||target>6500){Toast.makeText(this,"Для таких данных нужна индивидуальная оценка специалиста.",Toast.LENGTH_LONG).show();return;}
            int kcal=(int)Math.round(target/10)*10;double reference=Math.min(w,27.5*Math.pow(h/100,2));if(ff>0)reference=Math.min(w,Math.max(reference,ff));
            int protein=(int)Math.round(Math.min(reference*(ac==0?1.2:go==2||go==1?1.6:1.4),kcal*.30/4)),f=(int)Math.round(kcal*.30/9),c=(int)Math.round((kcal-protein*4-f*9)/4.);
            SharedPreferences.Editor ed=prefs.edit();String[] keys={"weight","height","age","bodyfat","lean","muscle"};EditText[] fields={weight,height,age,fat,lean,muscle};for(int i=0;i<keys.length;i++)ed.putString("profile_"+keys[i],fields[i].getText().toString().trim());ed.putInt("profile_sex",sx).putInt("profile_activity",ac).putInt("profile_goal",go).putInt("profile_kcal",kcal).putInt("profile_protein",protein).putInt("profile_fat",f).putInt("profile_carb",c).putInt("profile_maintenance",(int)Math.round(maintenance)).putInt("profile_rest",(int)Math.round(rest)).putInt("nutrition_goal",kcal).apply();showPersonalMenu();
        }catch(Exception e){Toast.makeText(this,"Проверь рост, вес, возраст и данные состава тела. Необязательные поля можно оставить пустыми.",Toast.LENGTH_LONG).show();}});
        button("К питанию",BLUE,this::showNutrition);
    }
    private void showPersonalMenu(){
        page=3;begin();heading("ПИТАНИЕ ПОД ТВОЮ ЦЕЛЬ","Пример дневного меню с расчётом размера порций");
        int kcal=prefs.getInt("profile_kcal",0);if(kcal<=0){button("Заполнить профиль",YELLOW,this::showNutritionProfile);button("К питанию",BLUE,this::showNutrition);return;}
        inPanel(BLUE,()->{text(kcal+" ккал / день",34,YELLOW,true);text("Белки "+prefs.getInt("profile_protein",0)+" г • Жиры "+prefs.getInt("profile_fat",0)+" г • Углеводы "+prefs.getInt("profile_carb",0)+" г",18,WHITE,true);text("Поддержание: "+prefs.getInt("profile_maintenance",0)+" ккал • покой: "+prefs.getInt("profile_rest",0)+" ккал",14,MUTED,false);});
        text("Это пример меню, а не лечебная диета. Меню приблизительно подбирается под калории; фактическое количество белков, жиров и углеводов может отличаться от заданной нормы.",15,MUTED,false);
        String[] categories={"Завтрак","Обед","Ужин","Перекус"};double[] parts={.27,.33,.28,.12};double[] sum=new double[4];
        int variant=prefs.getInt("menu_variant",0);
        for(int i=0;i<categories.length;i++){final String cat=categories[i];java.util.ArrayList<NutritionData.Recipe> matches=new java.util.ArrayList<>();for(NutritionData.Recipe r:NutritionData.RECIPES)if(r.category.equals(cat))matches.add(r);if(matches.isEmpty())continue;
            NutritionData.Recipe best=matches.get(Math.floorMod(variant,matches.size()));double[] original=best.totals();double scale=Math.max(.35,Math.min(2.5,kcal*parts[i]/Math.max(1,original[0])));double[] vals=NutritionData.scale(original,scale);for(int j=0;j<4;j++)sum[j]+=vals[j];final double grams=best.weight()*scale;
            inPanel(PURPLE,()->{text(cat+" • "+best.name,20,WHITE,true);recipeArt(best.art,155,false);text("Вес ингредиентов: "+Math.round(grams)+" г",16,BLUE,true);text(macroLine(vals),17,YELLOW,true);
                for(int j=0;j<best.ids.length;j++)text(NutritionData.FOODS[best.ids[j]].name+" — "+Math.round(best.grams[j]*scale)+" г",14,WHITE,false);
                button("Рецепт",BLUE,()->showRecipe(best));button("Добавить эту порцию",YELLOW,()->addMeal(best.name,cat,grams,vals));});
        }
        text("ИТОГО ПРИМЕРНО: "+macroLine(sum),20,YELLOW,true);button("Другой вариант меню",PURPLE,()->{prefs.edit().putInt("menu_variant",variant+1).apply();showPersonalMenu();});button("Изменить профиль",BLUE,this::showNutritionProfile);button("К дневнику",YELLOW,this::showNutrition);
    }
    private String mealCategory(int i){return new String[]{"Завтрак","Обед","Ужин","Перекус"}[i];}
    private void manualMeal(){
        LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(18),dp(8),dp(18),dp(8));EditText name=new EditText(this);name.setHint("Название продукта или блюда");form.addView(name);
        android.widget.Spinner type=new android.widget.Spinner(this);type.setAdapter(new android.widget.ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Завтрак","Обед","Ужин","Перекус"}));form.addView(type);
        EditText[] fields=new EditText[4];for(int i=0;i<4;i++){fields[i]=new EditText(this);fields[i].setHint(NUT_LABELS[i]+" за съеденную порцию");fields[i].setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);form.addView(fields[i]);}
        new AlertDialog.Builder(this).setTitle("Ввести вручную").setView(form).setNegativeButton("Отмена",null).setPositiveButton("Добавить",(d,x)->{try{double[] vals=new double[4];for(int i=0;i<4;i++){String s=fields[i].getText().toString().replace(',','.');vals[i]=s.isEmpty()?0:Double.parseDouble(s);if(!Double.isFinite(vals[i])||vals[i]<0||vals[i]>100000)throw new Exception();}String label=name.getText().toString().trim();addMeal(label.isEmpty()?"Продукт":label,mealCategory(type.getSelectedItemPosition()),0,vals);}catch(Exception e){Toast.makeText(this,"Проверь введённые значения",Toast.LENGTH_SHORT).show();}}).show();
    }
    private void portion(String name,String label,double defaultAmount,double unit,double[] reference){
        LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(18),dp(8),dp(18),dp(8));
        EditText amount=new EditText(this);amount.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);amount.setHint(label);amount.setText(nutFmt(defaultAmount));form.addView(amount);
        android.widget.Spinner type=new android.widget.Spinner(this);type.setAdapter(new android.widget.ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Завтрак","Обед","Ужин","Перекус"}));form.addView(type);
        TextView preview=new TextView(this);preview.setTextColor(YELLOW);preview.setTextSize(17);form.addView(preview);
        Runnable calc=()->{try{double a=Double.parseDouble(amount.getText().toString().replace(',','.'));double[] vals=NutritionData.scale(reference,a/unit);preview.setText(a>0&&a<=10000?macroLine(vals):"Укажи количество");}catch(Exception e){preview.setText("Укажи количество");}};
        amount.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int b,int c){calc.run();}public void afterTextChanged(android.text.Editable e){}});calc.run();
        new AlertDialog.Builder(this).setTitle(name+" • "+label).setView(form).setNegativeButton("Отмена",null).setPositiveButton("В дневник",(d,x)->{try{double a=Double.parseDouble(amount.getText().toString().replace(',','.'));if(!Double.isFinite(a)||a<=0||a>10000)throw new Exception();addMeal(name,mealCategory(type.getSelectedItemPosition()),a,NutritionData.scale(reference,a/unit));}catch(Exception e){Toast.makeText(this,"Укажи корректный вес",Toast.LENGTH_SHORT).show();}}).show();
    }
    private void showFoodCatalog(){
        page=3;begin();heading("Каталог продуктов","КБЖУ на 100 г • расчёт по весу");
        EditText search=new EditText(this);search.setSingleLine(true);search.setHint("Поиск: яйца, курица, рыба…");search.setTextColor(WHITE);search.setHintTextColor(MUTED);content.addView(search);
        LinearLayout results=new LinearLayout(this);results.setOrientation(LinearLayout.VERTICAL);content.addView(results);LinearLayout outer=content;
        Runnable render=()->{results.removeAllViews();content=results;String query=search.getText().toString().trim().toLowerCase(new Locale("ru"));for(NutritionData.Food f:NutritionData.FOODS){if(!f.name.toLowerCase(new Locale("ru")).contains(query))continue;inPanel(BLUE,()->{text(f.name,19,WHITE,true);text(macroLine(f.n),14,MUTED,false);button("Рассчитать порцию",BLUE,()->portion(f.name,"граммы",100,100,f.n));});}content=outer;};
        search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int b,int c){render.run();}public void afterTextChanged(android.text.Editable e){}});render.run();button("К дневнику питания",YELLOW,this::showNutrition);
    }
    private void recipeArt(String id,int height,boolean animated){
        if(assetExists("food/"+id+".jpg")){ImageView img=new ImageView(this);try(InputStream in=LegacyMedia.open(this,"food/"+id+".jpg")){img.setImageBitmap(BitmapFactory.decodeStream(in));}catch(Exception ignored){}img.setScaleType(ImageView.ScaleType.CENTER_CROP);content.addView(img,new LinearLayout.LayoutParams(-1,dp(height)));if(animated){img.setScaleX(.95f);img.setScaleY(.95f);img.animate().scaleX(1f).scaleY(1f).setDuration(450).start();}}else content.addView(new FoodArt(this,id),new LinearLayout.LayoutParams(-1,dp(height)));
    }
    private void showRecipes(String filter){
        page=3;begin();heading("РЕЦЕПТЫ","Простые блюда • КБЖУ рассчитаны по ингредиентам");
        for(String cat:new String[]{"Все","Завтрак","Обед","Ужин","Перекус"})button(cat,cat.equals(filter)?YELLOW:BLUE,()->showRecipes(cat));
        for(NutritionData.Recipe r:NutritionData.RECIPES){if(!filter.equals("Все")&&!r.category.equals(filter))continue;inPanel(PURPLE,()->{recipeArt(r.art,155,false);text(r.category+" • "+r.minutes+" мин",14,BLUE,true);text(r.name,22,WHITE,true);text(macroLine(r.totals()),16,YELLOW,true);button("Рецепт и порция",BLUE,()->showRecipe(r));});}
        button("К дневнику питания",YELLOW,this::showNutrition);
    }
    private void showRecipe(NutritionData.Recipe r){
        page=3;begin();heading(r.name,r.category+" • "+r.minutes+" мин • 1 порция");
        recipeArt(r.art,240,true);
        inPanel(BLUE,()->{text(macroLine(r.totals()),19,YELLOW,true);text("Вес ингредиентов: "+Math.round(r.weight())+" г",15,MUTED,false);text("На 100 г ингредиентов: "+macroLine(NutritionData.scale(r.totals(),100/r.weight())),14,BLUE,false);});
        text("ИНГРЕДИЕНТЫ",20,WHITE,true);for(int i=0;i<r.ids.length;i++)text("• "+NutritionData.FOODS[r.ids[i]].name+" — "+r.grams[i]+" г",16,WHITE,false);
        text("КАК ПРИГОТОВИТЬ",20,WHITE,true);for(int i=0;i<r.steps.length;i++)text((i+1)+". "+r.steps[i],17,WHITE,false);
        button("＋  Добавить одну порцию в дневник",YELLOW,()->addMeal(r.name,r.category,r.weight(),r.totals()));
        button("Рассчитать другую порцию",BLUE,()->portion(r.name,"граммы ингредиентов",r.weight(),r.weight(),r.totals()));
        button("К рецептам",PURPLE,()->showRecipes(r.category));button("К дневнику",MUTED,this::showNutrition);
    }
    private void showHeart() {
        page=2; begin();catalogToolbar(session?this::showTimer:this::showHome);text("♛ АНТИСКУФ",22,BLUE,true); text("Часы и пульсометр",28,WHITE,true);
        heart=text(monitor.pulseText(),42,YELLOW,true); heart.setGravity(Gravity.CENTER);
        heartStatus=text(monitor.status(),16,MUTED,false);
        android.hardware.SensorManager sensors=getSystemService(android.hardware.SensorManager.class);
        if(sensors!=null){
            boolean steps=sensors.getDefaultSensor(18)!=null||sensors.getDefaultSensor(19)!=null;
            text("Шагомер • "+(steps?"обнаружен":"отсутствует"),16,WHITE,false);
            android.hardware.Sensor pressure=sensors.getDefaultSensor(android.hardware.Sensor.TYPE_PRESSURE);
            if(pressure!=null)button("Барометр • перепад высоты",BLUE,()->showAltitude(sensors,pressure));
            else text("Барометр • отсутствует",15,MUTED,false);
        }
        button("Найти пульсометр по Bluetooth",BLUE,monitor::scan);
        button("Сопряжённые часы и датчики",BLUE,monitor::paired);
        button("Отключить датчик",PURPLE,monitor::disconnect);
        text("На часах включи трансляцию пульса (Broadcast HR). Если поиск пустой, выбери свои часы из сопряжённых. Поддержка передачи пульса зависит от модели.",14,MUTED,false);
        text("Устройства со стандартной передачей пульса (Heart Rate)",17,WHITE,true);
        devices=new LinearLayout(this); devices.setOrientation(LinearLayout.VERTICAL); content.addView(devices);
        text("Надень и активируй датчик. Часы должны поддерживать передачу пульса по Bluetooth Low Energy (BLE). Показания поступают только от подключённого датчика. При свободном беге и лыжах пульс учитывается в фоне, пока соединение и служба записи активны. На других тренировках фоновая запись не гарантируется.",14,MUTED,false);
        if(session)button("К текущей тренировке",YELLOW,()->{monitor.stopScan();showTimer();});button("На главную",YELLOW,() -> {monitor.stopScan(); showHome();}); updateHeart();
    }
    private void updateHeart() {
        if(session&&started!=0&&(foreground||backgroundRun()&&RunService.armed())&&monitor.hasPulse()&&SystemClock.elapsedRealtime()-lastSample>=1000){int value=monitor.pulseValue();lastSample=SystemClock.elapsedRealtime();pulseSum+=value;pulseCount++;pulseMax=Math.max(pulseMax,value);samples.add(value);if(samples.size()>120)samples.remove(0);if(graph!=null)graph.invalidate();}
        if(monitor.hasPulse() && !firstPulse){firstPulse=true; vibrate(SENSOR);}
        if(!monitor.hasConnection()) firstPulse=false;
        if(heart!=null) heart.setText(monitor.pulseText());
        if(heartStatus!=null) heartStatus.setText(monitor.status());
        if(devices!=null) {
            java.util.List<android.bluetooth.BluetoothDevice> found=monitor.devices();
            java.util.ArrayList<String> labels=new java.util.ArrayList<>();
            for(android.bluetooth.BluetoothDevice device:found)labels.add(monitor.label(device));
            if(labels.equals(devices.getTag()))return;
            devices.setTag(labels);
            devices.removeAllViews();
            for(android.bluetooth.BluetoothDevice device:found) {
                Button b=new Button(this); b.setAllCaps(false); b.setText(monitor.label(device)); b.setTextColor(BLUE); b.setBackground(shape(SURFACE,BLUE));
                b.setSoundEffectsEnabled(prefs.getBoolean("sound",true)); b.setHapticFeedbackEnabled(prefs.getBoolean("vibration",true));
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,dp(4),0,dp(4)); devices.addView(b,p);
                b.setOnClickListener(v -> {if(prefs.getBoolean("vibration",true)) v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); monitor.connect(device);});
            }
        }
    }
    @Override public void onBackPressed() { if(catalogBack!=null){Runnable back=catalogBack;catalogBack=null;back.run();return;}if(page==2) monitor.stopScan(); showHome(); }
    @Override public boolean dispatchTouchEvent(android.view.MotionEvent ev){
        int action=ev.getActionMasked();
        if(action==android.view.MotionEvent.ACTION_DOWN){swipeTracking=catalogBack!=null&&ev.getPointerCount()==1&&ev.getX()<=dp(32);swipeX=ev.getX();swipeY=ev.getY();swipeMaxY=0;swipeStarted=ev.getEventTime();}
        else if(action==android.view.MotionEvent.ACTION_POINTER_DOWN||action==android.view.MotionEvent.ACTION_CANCEL){swipeTracking=false;}
        else if(swipeTracking&&action==android.view.MotionEvent.ACTION_MOVE){swipeMaxY=Math.max(swipeMaxY,Math.abs(ev.getY()-swipeY));}
        else if(swipeTracking&&action==android.view.MotionEvent.ACTION_UP){
            swipeTracking=false;float density=getResources().getDisplayMetrics().density;
            float dx=(ev.getX()-swipeX)/density,dy=Math.max(swipeMaxY,Math.abs(ev.getY()-swipeY))/density;
            if(catalogBack!=null&&CatalogNavigation.isBackSwipe(dx,dy,ev.getEventTime()-swipeStarted)){
                android.view.MotionEvent cancel=android.view.MotionEvent.obtain(ev);cancel.setAction(android.view.MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();onBackPressed();return true;
            }
        }
        return super.dispatchTouchEvent(ev);
    }
}
