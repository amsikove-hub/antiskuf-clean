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
    private LinearLayout content;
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
    private static final int PICK_HOME = 41, PICK_TRAINING = 42, PICK_PACK=43;
    private Bitmap avatar;
    private boolean packReady(){return new File(getFilesDir(),"personal/cover.jpg").isFile();}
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
            sport=state.getString("sport",sport); pulseCount=state.getInt("pulseCount"); pulseMax=state.getInt("pulseMax"); pulseSum=state.getLong("pulseSum"); ArrayList<Integer> restored=state.getIntegerArrayList("samples"); if(restored!=null) samples.addAll(restored);
        }
        prefs = getSharedPreferences("settings", MODE_PRIVATE);
        monitor = new HeartMonitor(this, this::updateHeart);
        if(state==null && packReady()) showSplash(); else showHome();
    }
    @Override protected void onDestroy() { handler.removeCallbacksAndMessages(null); if(monitor!=null) monitor.close(); super.onDestroy(); }
    @Override public void onRequestPermissionsResult(int code,String[] permissions,int[] results) {
        super.onRequestPermissionsResult(code,permissions,results);
        if(code==HeartMonitor.REQUEST && monitor!=null) monitor.afterPermission();
    }
    @Override protected void onStart() { super.onStart(); foreground=true; handler.post(tick); }
    @Override protected void onStop() { foreground=false; handler.removeCallbacks(tick); super.onStop(); }
    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out); out.putLong("accumulated",accumulated); out.putLong("started",started); out.putBoolean("session",session); out.putString("sport",sport); out.putInt("pulseCount",pulseCount); out.putInt("pulseMax",pulseMax); out.putLong("pulseSum",pulseSum); out.putIntegerArrayList("samples",samples);
    }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private GradientDrawable shape(int color, int border) {
        GradientDrawable d = new GradientDrawable(); d.setColors(new int[]{color,0xff121024}); d.setOrientation(GradientDrawable.Orientation.TL_BR); d.setCornerRadius(dp(18)); d.setStroke(dp(2),border); return d;
    }
    private void begin() {
        clock = null; graph=null; timerState = null; heart = null; heartStatus = null; devices = null;
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(BG);
        content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(dp(16),dp(16),dp(16),dp(24));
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
        if(color==YELLOW){GradientDrawable actionBg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xfffff477,0xffe6c928});actionBg.setCornerRadius(dp(18)); b.setBackground(actionBg);b.setTextColor(BG);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);}
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,dp(6),0,dp(6)); content.addView(b,p);
        b.setSoundEffectsEnabled(prefs.getBoolean("sound",true));
        b.setHapticFeedbackEnabled(prefs.getBoolean("vibration",true));
        b.setOnClickListener(v -> {
            if(prefs.getBoolean("vibration",true)) v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            action.run();
        });
    }
    private void heading(String title,String subtitle){
        text("♛  АНТИСКУФ",32,BLUE,true); text(title,26,WHITE,true);
        if(!subtitle.isEmpty())text(subtitle,15,MUTED,false);
    }
    private LinearLayout panel(int accent){
        LinearLayout p=new LinearLayout(this);p.setOrientation(LinearLayout.VERTICAL);p.setPadding(dp(14),dp(12),dp(14),dp(12));p.setBackground(shape(SURFACE,accent));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(8),0,dp(8));content.addView(p,lp);return p;
    }
    private void inPanel(int accent,Runnable draw){LinearLayout previous=content;content=panel(accent);draw.run();content=previous;}
    private String today(){return new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(new java.util.Date());}
    private String planKey(int i){return "plan_"+today()+"_"+i;}
    private int done(){int n=0;for(int i=0;i<5;i++)if(prefs.getBoolean(planKey(i),false))n++;return n;}
    private void showHome(){
        page=0;begin();
        inPanel(BLUE,()->{
            TextView brand=text("♛ АНТИСКУФ",36,YELLOW,true);brand.setShadowLayer(dp(9),0,0,MAGENTA);
            text("После 40 — жизнь только начинается!",24,WHITE,true);
            if(prefs.contains("home"))showPhoto("home");else if(packReady())showLocalPhoto("cover.jpg");else button("Загрузить персональный дизайн",PURPLE,this::pickPack);
            text("ДВИГАЙСЯ. ТРЕНИРУЙСЯ. МОЛОДЕЙ!",16,BLUE,true);
        });
        inPanel(PURPLE,()->{
            text("ПЛАН НА СЕГОДНЯ",19,WHITE,true);text(done()*20+"%  •  "+done()+" из 5 действий",27,YELLOW,true);
            ProgressBar p=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);p.setMax(5);p.setProgress(done());p.setProgressTintList(android.content.res.ColorStateList.valueOf(BLUE));content.addView(p,new LinearLayout.LayoutParams(-1,dp(12)));
            button("Открыть план",PURPLE,this::showPlan);
        });
        inPanel(BLUE,()->{
            text("ПУЛЬС В РЕАЛЬНОМ ВРЕМЕНИ",15,BLUE,true);heart=text(monitor.pulseText(),33,WHITE,true);heartStatus=text(monitor.status(),14,MUTED,false);
            button("Пульсометр • Bluetooth",BLUE,this::showHeart);
        });
        button(session?"Продолжить тренировку":"▶  НАЧАТЬ ТРЕНИРОВКУ",YELLOW,()->{if(session)showTimer();else showSports();});
        text("ВЫБЕРИ СВОЙ СПОРТ",20,WHITE,true);
        String[] icons={"▥","↗","➜","◎","❄","≈","◆","★","❄","◌"};
        for(int i=0;i<SPORTS.length;i+=2){
            LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);content.addView(row,new LinearLayout.LayoutParams(-1,-2));
            for(int j=i;j<Math.min(i+2,SPORTS.length);j++){final String name=SPORTS[j];Button tile=new Button(this);tile.setAllCaps(false);tile.setText(icons[j]+"  "+name);tile.setTextColor(WHITE);tile.setTextSize(15);tile.setMinHeight(dp(74));tile.setBackground(shape(SURFACE,j%2==0?BLUE:MAGENTA));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(3),dp(4),dp(3),dp(4));row.addView(tile,lp);tile.setOnClickListener(v->showSport(name));}
        }
        button("Упражнения • техника и мышцы",BLUE,this::showExercises);
        button("Мой прогресс • дневник",PURPLE,this::showHistory);
        button("Питание • дневник КБЖУ",BLUE,this::showNutrition);
        button("Привычки • восстановление",PURPLE,this::showHabits);
        button("Настройки • фото, звук, вибрация",MUTED,this::showSettings);
    }
    private void showSports(){page=3;begin();heading("Выбери тренировку","Запись времени и реального пульса");for(String name:SPORTS)button(name,BLUE,()->showSport(name));button("На главную",YELLOW,this::showHome);}
    private void showSport(String name){
        page=3;begin();heading(name,"Тренируйся в своём темпе");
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
        if(name.equals("Турники и брусья")||name.equals("Фитнес"))button("Техника упражнений",BLUE,this::showExercises);
        button("▶  Начать "+name,YELLOW,()->{if(session&&!sport.equals(name)){new AlertDialog.Builder(this).setMessage("Сначала заверши текущую тренировку: "+sport).setPositiveButton("К тренировке",(d,x)->showTimer()).setNegativeButton("Отмена",null).show();}else{sport=name;showTimer();}});
        button("На главную",MUTED,this::showHome);
    }
    private void showPlan(){
        page=3;begin();heading("План на сегодня",today()+" • "+done()+" из 5");
        String[] steps={"Разминка 5–10 минут","Основная тренировка в комфортном темпе","Заминка и лёгкая растяжка","Вода и восстановление","Отметить результат в дневнике"};
        for(int i=0;i<steps.length;i++){final int index=i;boolean checked=prefs.getBoolean(planKey(i),false);button((checked?"✓  ":"○  ")+steps[i],checked?YELLOW:BLUE,()->{prefs.edit().putBoolean(planKey(index),!checked).apply();showPlan();});}
        button("Выбрать спорт",YELLOW,this::showSports);button("На главную",MUTED,this::showHome);
    }
    private void showExercises(){
        page=3;begin();heading("Техника и мышцы","Силовой каталог • 6 упражнений");
        if(prefs.contains("training"))showPhoto("training");
        String[][] ex={
            {"Подтягивания","Спина • бицепс","Начни с контролируемого виса или опоры. Тяни локти вниз, без рывков.","Не раскачивайся; не форсируй амплитуду при боли.","back"},
            {"Отжимания","Грудь • трицепс • плечи","Корпус ровный. Локти направлены назад и в стороны под комфортным углом. Начни от высокой опоры.","Не проваливай поясницу и не разводи локти чрезмерно.","chest"},
            {"Брусья","Грудь • трицепс","Используй опору или помощь. Опускайся до комфортной глубины с контролем плеч.","Не проваливайся глубоко и не делай рывков.","chest"},
            {"Приседания к стулу","Квадрицепс • ягодицы","Стопы устойчивы, колени следуют за носками. Коснись стула и поднимись.","Не своди колени внутрь и не отрывай пятки.","legs"},
            {"Планка","Пресс • стабилизаторы","Опора на предплечья, ровный корпус, спокойное дыхание. Можно с колен.","Не задерживай дыхание и не прогибай поясницу.","core"},
            {"Ягодичный мост","Ягодицы • задняя поверхность бедра","Ляг на спину, согни колени, поднимай таз без переразгибания поясницы.","Не поднимай таз за счёт чрезмерного прогиба спины.","legs"}
        };
        for(String[] e:ex)inPanel(BLUE,()->{text(e[0],22,WHITE,true);text(e[1],16,YELLOW,true);button("▶  Смотреть движение",PURPLE,()->showMotion(e[0],e[1],e[2],e[3]));text("✓ ТЕХНИКА: "+e[2],16,0xff9bf8c2,false);text("✕ ИЗБЕГАЙ: "+e[3],16,0xffff8290,false);});
        button("На главную",YELLOW,this::showHome);
    }
    private class MuscleMap extends View{
        private final String group;private final Paint p=new Paint(3);
        MuscleMap(String group){super(MainActivity.this);this.group=group;setContentDescription("Схема мышц: "+group);}
        @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.translate(getWidth()/2f,dp(4));float scale=Math.min(getWidth()/120f,(getHeight()-dp(8))/120f);c.scale(scale,scale);p.setColor(0xff5b5980);c.drawCircle(0,10,9,p);p.setStrokeWidth(12);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(-20,25,-30,63,p);c.drawLine(20,25,30,63,p);c.drawLine(-9,69,-14,113,p);c.drawLine(9,69,14,113,p);p.setColor(group.equals("back")?0xff36e386:group.equals("chest")?0xffff515b:0xff5b5980);c.drawRoundRect(-21,22,21,49,10,10,p);p.setColor(group.equals("core")?YELLOW:0xff5b5980);c.drawRoundRect(-14,50,14,69,5,5,p);if(group.equals("legs")){p.setColor(YELLOW);c.drawLine(-9,74,-12,94,p);c.drawLine(9,74,12,94,p);}c.restore();}
    }
    private JSONArray history(){try{return new JSONArray(prefs.getString("history","[]"));}catch(Exception e){return new JSONArray();}}
    private void saveHistory(long duration){
        try{JSONArray previous=history(),next=new JSONArray();JSONObject item=new JSONObject();item.put("sport",sport);item.put("date",System.currentTimeMillis());item.put("duration",duration);item.put("avg",pulseCount==0?0:Math.round((double)pulseSum/pulseCount));item.put("max",pulseMax);next.put(item);for(int i=0;i<Math.min(previous.length(),199);i++)next.put(previous.getJSONObject(i));prefs.edit().putString("history",next.toString()).apply();}catch(Exception ignored){}
    }
    private void showHistory(){
        page=3;begin();heading("Мой прогресс","Реальные сохранённые тренировки на этом телефоне");
        JSONArray list=history();long total=0;for(int i=0;i<list.length();i++){JSONObject item=list.optJSONObject(i);if(item!=null)total+=item.optLong("duration");}
        final long sum=total;inPanel(PURPLE,()->{text(list.length()+" тренировок",30,YELLOW,true);text("Общее время: "+formatTime(sum),19,WHITE,true);});
        if(list.length()==0)text("Пока нет завершённых тренировок. Начни первую!",16,MUTED,false);
        for(int i=0;i<list.length();i++){JSONObject item=list.optJSONObject(i);if(item==null)continue;inPanel(BLUE,()->{text(item.optString("sport"),20,WHITE,true);text(new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm",Locale.getDefault()).format(new java.util.Date(item.optLong("date")))+"  •  "+formatTime(item.optLong("duration")),16,BLUE,false);text(item.optInt("avg")>0?"Пульс: средний "+item.optInt("avg")+" / макс. "+item.optInt("max")+" уд/мин":"Пульс не записан",15,MUTED,false);});}
        button("На главную",YELLOW,this::showHome);
    }
    private class PulseGraph extends View{
        final Paint p=new Paint(3);PulseGraph(){super(MainActivity.this);setContentDescription("График реальных показаний пульса");}
        @Override protected void onDraw(Canvas c){super.onDraw(c);float left=dp(30),right=getWidth()-dp(10),top=dp(12),bottom=getHeight()-dp(15);p.setTextSize(dp(10));p.setStrokeWidth(1);int min=40,max=200;for(Integer n:samples){min=Math.min(min,n);max=Math.max(max,n);}for(int i=0;i<=4;i++){float y=top+(bottom-top)*i/4;p.setColor(0xff444361);c.drawLine(left,y,right,y,p);p.setColor(MUTED);c.drawText(""+(max-(max-min)*i/4),0,y+dp(4),p);}if(samples.size()<2){p.setColor(MUTED);c.drawText("Ожидание данных датчика",left+dp(8),(top+bottom)/2,p);return;}Path path=new Path();for(int i=0;i<samples.size();i++){float x=left+(right-left)*i/(samples.size()-1),y=bottom-(bottom-top)*(samples.get(i)-min)/(max-min);if(i==0)path.moveTo(x,y);else path.lineTo(x,y);}p.setColor(BLUE);p.setStrokeWidth(dp(2));p.setStyle(Paint.Style.STROKE);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);}
    }
    private void showTimer() {
        page=3; begin(); text("♛ АНТИСКУФ",22,BLUE,true); text(sport,30,WHITE,true);
        timerState=text("",16,PURPLE,true);
        heart=text(monitor.pulseText(),30,BLUE,true); heart.setGravity(Gravity.CENTER);
        heartStatus=text(monitor.status(),15,MUTED,false);
        clock=text("00:00:00",48,YELLOW,true); clock.setGravity(Gravity.CENTER); updateClock();
        text("ГРАФИК ПУЛЬСА • последние замеры",15,BLUE,true); graph=new PulseGraph();content.addView(graph,new LinearLayout.LayoutParams(-1,dp(155)));
        button("Старт / продолжить",YELLOW,() -> {if(started==0){if(!session){samples.clear();pulseSum=0;pulseCount=0;pulseMax=0;lastSample=0;}session=true; started=SystemClock.elapsedRealtime(); vibrate(START);if(graph!=null)graph.invalidate();} updateClock();});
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
        long duration=elapsed(); saveHistory(duration); started=0; accumulated=0; session=false;
        prefs.edit().putLong("last_duration",duration).apply();
        vibrate(FINISH); begin(); page=3;
        text("♛ АНТИСКУФ",22,BLUE,true);
        text("ТРЕНИРОВКА ЗАВЕРШЕНА!",30,YELLOW,true);
        text("Время в движении",18,PURPLE,true);
        TextView result=text(formatTime(duration),48,WHITE,true); result.setGravity(Gravity.CENTER);
        text(pulseCount>0?"Пульс: средний "+Math.round((double)pulseSum/pulseCount)+" / макс. "+pulseMax+" уд/мин":"Пульс не записан",17,BLUE,true);
        text("Результат сохранён в дневнике.",19,BLUE,true);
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
    private void showSettings() {
        page=1; begin(); text("♛ АНТИСКУФ",22,BLUE,true); text("Настройки",28,WHITE,true);
        button("Звук кнопок: "+(prefs.getBoolean("sound",true)?"ВКЛ":"ВЫКЛ"),BLUE,() -> {prefs.edit().putBoolean("sound",!prefs.getBoolean("sound",true)).apply(); showSettings();});
        button("Вибрация кнопок: "+(prefs.getBoolean("vibration",true)?"ВКЛ":"ВЫКЛ"),PURPLE,() -> {prefs.edit().putBoolean("vibration",!prefs.getBoolean("vibration",true)).apply(); showSettings();});
        button("Вибрация событий: "+(prefs.getBoolean("event_vibration",true)?"ВКЛ":"ВЫКЛ"),PURPLE,() -> {prefs.edit().putBoolean("event_vibration",!prefs.getBoolean("event_vibration",true)).apply(); showSettings();});
        button("Проверить сигнал датчика",BLUE,() -> vibrate(SENSOR));
        button("Проверить длинный сигнал финиша",BLUE,() -> vibrate(FINISH));
        text("Отклик зависит также от системных настроек звука и вибрации Android. Сигналы событий работают на телефоне.",14,MUTED,false);
        button("Импортировать персональный пакет ZIP",YELLOW,this::pickPack);
        if(packReady())button("Посмотреть анимированную заставку",PURPLE,this::showSplash);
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
        if(result!=RESULT_OK || data==null || data.getData()==null) return;
        if(request==PICK_PACK){importPack(data.getData());return;}
        if(request!=PICK_HOME && request!=PICK_TRAINING)return;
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
    private Bitmap localBitmap(String name){return BitmapFactory.decodeFile(new File(getFilesDir(),"personal/"+name).getPath());}
    private void showLocalPhoto(String name){
        Bitmap b=localBitmap(name);if(b==null)return;ImageView image=new ImageView(this);image.setAdjustViewBounds(true);image.setScaleType(ImageView.ScaleType.FIT_CENTER);image.setImageBitmap(b);image.setContentDescription("Персональная обложка");content.addView(image,new LinearLayout.LayoutParams(-1,-2));
    }
    private void showSplash(){
        page=5;begin();heading("Фитнес 40+","");
        ImageView image=new ImageView(this);image.setAdjustViewBounds(true);image.setScaleType(ImageView.ScaleType.FIT_CENTER);content.addView(image,new LinearLayout.LayoutParams(-1,-2));
        button("Войти в АНТИСКУФ",YELLOW,this::showHome);
        final Bitmap[] frames=new Bitmap[9];for(int i=0;i<9;i++)frames[i]=localBitmap("splash"+i+".jpg");
        if(frames[0]==null){showHome();return;}
        image.setImageBitmap(frames[0]);handler.postDelayed(new Runnable(){int index=1;public void run(){if(page!=5||isFinishing())return;if(index<9){if(frames[index]!=null)image.setImageBitmap(frames[index]);index++;handler.postDelayed(this,240);}else handler.postDelayed(()->{if(page==5&&!isFinishing())showHome();},600);}},240);
    }
    private void showMotion(String name,String muscles,String technique,String mistakes){
        page=3;begin();heading(name,muscles);
        text("Демонстрация движения • схематическая модель",15,MUTED,false);
        if(avatar==null&&packReady())avatar=localBitmap("face.jpg");
        MotionView motion=new MotionView(name);content.addView(motion,new LinearLayout.LayoutParams(-1,dp(280)));
        button("Пауза / воспроизведение",BLUE,()->motion.toggle());
        button("Обычная / замедленная скорость",PURPLE,()->motion.slow=!motion.slow);
        text("✓  "+technique,17,0xff9bf8c2,false);text("✕  "+mistakes,17,0xffff8290,false);
        button("К упражнениям",YELLOW,this::showExercises);button("На главную",MUTED,this::showHome);
    }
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
        String[] habits={"Выпил воду","Прогулялся","Сделал разминку","Отказался от сигарет сегодня","День без алкоголя","Подготовился ко сну"};
        for(int i=0;i<habits.length;i++){final String key=dayData("habit"+i);boolean checked=prefs.getBoolean(key,false);button((checked?"✓ ":"○ ")+habits[i],checked?YELLOW:BLUE,()->{prefs.edit().putBoolean(key,!checked).apply();showHabits();});}
        text("Отметки хранятся на телефоне. При зависимости безопасный отказ от алкоголя может потребовать врача.",14,MUTED,false);button("На главную",YELLOW,this::showHome);
    }
    private void showNutrition(){
        page=3;begin();heading("Питание","Ручной дневник КБЖУ за "+today());
        String[] keys={"kcal","protein","fat","carb"},labels={"Калории, ккал","Белки, г","Жиры, г","Углеводы, г"};for(int i=0;i<4;i++)text(labels[i]+": "+prefs.getInt(dayData(keys[i]),0),22,i==0?YELLOW:WHITE,true);
        button("Добавить приём пищи",BLUE,()->{
            LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(20),dp(8),dp(20),dp(8));EditText[] fields=new EditText[4];for(int i=0;i<4;i++){fields[i]=new EditText(this);fields[i].setHint(labels[i]);fields[i].setInputType(InputType.TYPE_CLASS_NUMBER);form.addView(fields[i]);}
            new AlertDialog.Builder(this).setTitle("Добавить значения с этикетки").setView(form).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",(d,x)->{try{int[] vals=new int[4];for(int i=0;i<4;i++){String val=fields[i].getText().toString();vals[i]=val.isEmpty()?0:Integer.parseInt(val);if(vals[i]>100000)throw new IllegalArgumentException();}SharedPreferences.Editor edit=prefs.edit();for(int i=0;i<4;i++)edit.putInt(dayData(keys[i]),prefs.getInt(dayData(keys[i]),0)+vals[i]);edit.apply();showNutrition();}catch(Exception e){Toast.makeText(this,"Проверь введённые числа",Toast.LENGTH_SHORT).show();}}).show();
        });button("Сбросить дневник за сегодня",MUTED,()->new AlertDialog.Builder(this).setMessage("Удалить сегодняшние значения?").setNegativeButton("Отмена",null).setPositiveButton("Удалить",(d,x)->{SharedPreferences.Editor ed=prefs.edit();for(String key:keys)ed.remove(dayData(key));ed.apply();showNutrition();}).show());
        text("Это учёт введённых значений, не медицинская рекомендация.",14,MUTED,false);button("На главную",YELLOW,this::showHome);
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
        if(session&&started!=0&&foreground&&monitor.hasPulse()&&SystemClock.elapsedRealtime()-lastSample>=1000){int value=monitor.pulseValue();lastSample=SystemClock.elapsedRealtime();pulseSum+=value;pulseCount++;pulseMax=Math.max(pulseMax,value);samples.add(value);if(samples.size()>120)samples.remove(0);if(graph!=null)graph.invalidate();}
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
