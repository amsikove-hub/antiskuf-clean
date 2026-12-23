package com.antiskuf.app;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.lang.reflect.*;
import org.json.*;

public class FunctionalCheck extends Instrumentation {
    private MainActivity activity;
    private String current;
    private int screens;
    private Throwable problem;
    private void check(boolean value,String label){
        if(!value)throw new AssertionError(current+" / "+label);
    }
    private void ui(Runnable r){
        runOnMainSync(()->{try{r.run();}catch(Throwable t){problem=t;}});
        if(problem!=null)throw new AssertionError(current,problem);
    }
    private Object call(String name,Object... args){
        current=name;
        try{
            Class<?>[] types=new Class<?>[args.length];
            for(int i=0;i<args.length;i++)types[i]=args[i] instanceof Integer?int.class:args[i] instanceof Boolean?boolean.class:args[i] instanceof android.net.Uri?android.net.Uri.class:args[i].getClass();
            Method method=MainActivity.class.getDeclaredMethod(name,types);
            method.setAccessible(true);
            return method.invoke(activity,args);
        }catch(Exception e){throw new RuntimeException(e);}
    }
    private View find(View v,String label){
        if(label==null&&v instanceof CoachView)return v;
        if("spinner".equals(label)&&v instanceof Spinner)return v;
        if("tile".equals(label)&&v instanceof MotionTile&&((MotionTile)v).isRunning())return v;
        if(label!=null&&v instanceof TextView&&label.contentEquals(((TextView)v).getText()))return v;
        if(v instanceof ViewGroup){
            ViewGroup group=(ViewGroup)v;
            for(int i=0;i<group.getChildCount();i++){
                View found=find(group.getChildAt(i),label);
                if(found!=null)return found;
            }
        }
        return null;
    }
    private View find(String label){return find(activity.getWindow().getDecorView(),label);}
    private void click(String label){View v=find(label);check(v!=null&&v.performClick(),label);}
    private void screen(String n,Object... args){
        ui(()->{call(n,args);check(activity.findViewById(android.R.id.content)!=null,"empty");});
        SystemClock.sleep(105);
        screens++;
        android.util.Log.i("Check0317","OPEN "+n);
    }
    private void screenshot(String name)throws Exception {
        Bitmap b=getUiAutomation().takeScreenshot();
        try(FileOutputStream file=activity.openFileOutput(name+".png",0)){
            b.compress(Bitmap.CompressFormat.PNG,95,file);
        }
        b.recycle();
    }
    private Bitmap frame(){
        Bitmap[] result={null};
        ui(()->{
            CoachView v=(CoachView)find(null);
            check(v!=null&&v.isAvailable(),"3D surface");
            result[0]=v.getBitmap(220,180);
        });
        return result[0];
    }
    private void motion(String name)throws Exception{
        screen("showExercise",ExerciseMedia.find(name));
        SystemClock.sleep(1350);
        Bitmap a=frame();
        SystemClock.sleep(645);
        Bitmap b=frame();
        check(a!=null&&b!=null&&!a.sameAs(b),"3D static "+name);
        a.recycle();b.recycle();
        ui(()->{click("Ⅱ 3D");click("1×");click("›");click("Ракурс");});
        SystemClock.sleep(250);
        if(name.equals("Подтягивания")){
            screenshot("exercise");
            ui(()->click("Фото"));SystemClock.sleep(320);
            ui(()->{check(find(null)==null,"photo mode");click("3D");});
            SystemClock.sleep(600);
            frame().recycle();
        }
    }
    private void coachModes()throws Exception{
        current="camera modes";
        getUiAutomation().grantRuntimePermission(activity.getPackageName(),android.Manifest.permission.CAMERA);
        LiveCoachActivity coach=(LiveCoachActivity)startActivitySync(new Intent(getTargetContext(),LiveCoachActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        View root=coach.getWindow().getDecorView();
        String[] moves={"squat","push","pull","dip","gymcurl"};
        for(int i=0;i<5;i++){
            int index=i;
            ui(()->((Spinner)find(root,"spinner")).setSelection(index));
            SystemClock.sleep(650);
            ui(()->{View v=find(root,"tile");check(v!=null&&v.getContentDescription().toString().endsWith(moves[index]),"camera mode "+index);});
        }
        ui(coach::finish);
        SystemClock.sleep(750);
    }
    private void catalogue()throws Exception{
        for(ExerciseMedia.Item item:ExerciseMedia.ITEMS){
            current=item.id;
            android.graphics.drawable.Drawable clip=android.graphics.ImageDecoder.decodeDrawable(
                android.graphics.ImageDecoder.createSource(activity.getAssets(),"coach/"+item.id+".webp"));
            check(clip instanceof android.graphics.drawable.AnimatedImageDrawable,"animated WebP "+item.id);
            ((android.graphics.drawable.AnimatedImageDrawable)clip).stop();
            screen("showExercise",item);
            ui(()->((CoachView)find(null)).seek(0));
            SystemClock.sleep(485);
            Bitmap a=frame();
            if(a==null||a.getPixel(0,0)==0){
                SystemClock.sleep(1100);
                a=frame();
            }
            check(a!=null&&a.getPixel(0,0)!=0,"no rendered frame "+item.id);
            boolean changed=false;
            for(double phase:new double[]{.38,.68,.85}){
                ui(()->((CoachView)find(null)).seek(phase));
                SystemClock.sleep(260);
                Bitmap b=frame();
                changed=b!=null&&!b.sameAs(a);
                if(b!=null)b.recycle();
                if(changed)break;
            }
            a.recycle();
            check(changed,"static pose "+item.id);
        }
    }
    private void checkCover()throws Exception{
        File chosen=new File(activity.getCacheDir(),"fixture.png");
        try(InputStream source=activity.getAssets().open("cards/run.png");FileOutputStream stream=new FileOutputStream(chosen)){
            byte[] buf=new byte[4096];int n;
            while((n=source.read(buf))!=-1)stream.write(buf,0,n);
        }
        SharedPreferences prefs=activity.getSharedPreferences("settings",0);
        prefs.edit().putString("home",android.net.Uri.fromFile(chosen).toString()).apply();
        screen("showSettings");screen("showHome");
        ui(()->check(((Bitmap)call("heroImage")).getWidth()>300,"selected cover"));
        prefs.edit().remove("home").apply();
        screen("showHome");
        ui(()->check(((Bitmap)call("heroImage")).getWidth()==1,"original cover restored"));
    }
    private void location(OutdoorTracker tracker,double lat,float accuracy,long age){
        ui(()->{
            android.location.Location l=new android.location.Location("gps");
            l.setLatitude(lat);l.setLongitude(37.1);
            l.setAccuracy(accuracy);
            l.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos()-age*1000000);
            tracker.onLocationChanged(l);
        });
    }
    private void gps()throws Exception{
        current="gps";
        OutdoorTracker tracker=new OutdoorTracker(activity);
        ui(()->tracker.start(0));
        location(tracker,55,5,0);
        SystemClock.sleep(410);
        location(tracker,55.00005,5,0);
        location(tracker,55.01005,5,0);
        location(tracker,55.00010,55,0);
        location(tracker,55.00010,5,20000);
        location(tracker,55.00010,5,312);
        SystemClock.sleep(410);
        location(tracker,55.00010,5,0);
        ui(tracker::stop);
        location(tracker,55.1,5,0);
        ui(()->tracker.start(1000));
        SystemClock.sleep(30);
        location(tracker,55.00018,5,0);
        ui(tracker::stop);
        JSONObject data=tracker.snapshot(1500);
        java.util.List<OutdoorTracker.Pt> samples=OutdoorTracker.readPoints(data.optJSONArray("route"));
        check(data.optDouble("meters")>10&&data.optDouble("meters")<12&&samples.size()==4&&samples.get(3).gap,"GPS distance, pause and filtering "+data);
        screen("showSavedRoute",new JSONObject().put("outdoor",data).put("sport","Бег"));
        ui(()->{click("+");click("−");click("Весь маршрут");});
        SystemClock.sleep(350);screenshot("route");
        screen("showRunDashboard");
        ui(()->{click("Следить за движением");click("Весь маршрут");});
        ui(()->{
            HeartMonitor monitor=new HeartMonitor(activity,()->{});
            monitor.afterPermission();
            check(!monitor.hasPulse()&&!monitor.hasConnection(),"BLE permission denied");
            monitor.close();
        });
    }
    private void save(String button,int expected)throws Exception{
        ui(()->click(button));
        android.net.Uri uri=android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        for(int i=0;i<60;i++){
            SystemClock.sleep(200);
            try(android.database.Cursor c=activity.getContentResolver().query(uri,new String[]{"_id"},
                    "_display_name LIKE ? AND is_pending=0",new String[]{"ANTISKUF-%.png"},null)){
                if(c==null||c.getCount()<expected)continue;
                while(c.moveToNext()){
                    try(InputStream in=activity.getContentResolver().openInputStream(ContentUris.withAppendedId(uri,c.getLong(0)))){
                        BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
                        BitmapFactory.decodeStream(in,null,o);
                        check(o.outWidth==1080&&o.outHeight==1920,"PNG dimensions");
                    }
                }
                return;
            }
        }
        throw new AssertionError("PNG export "+button);
    }
    @Override public void onCreate(Bundle args){super.onCreate(args);start();}
    @Override public void onStart(){
        Bundle out=new Bundle();
        try{
            activity=(MainActivity)startActivitySync(new Intent(getTargetContext(),MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            SystemClock.sleep(800);
            screen("showSplash");
            ui(()->check(find(null)==null&&find("tile")==null&&find("Войти в АНТИСКУФ")!=null,"static cover"));
            screen("showHome");
            ui(()->check(find(null)==null&&find("tile")==null,"static home"));
            checkCover();
            for(String name:new String[]{"Подтягивания","Подтягивания широким хватом","Подтягивания узким хватом","Брусья","Отжимания","Приседания","Бег","Коньковый ход","Жим гантелей лёжа"})motion(name);
            String[] sections={"showHome","showHomeExtras","showSports","showGuidePlans","showPlan","showCoach","showRecovery","showHistory","showRecords","showConsistencyChallenges","showExerciseProgress","showExercises","showMuscleMap","showHealthHub","showFitness","showHeart","showNutrition","showNutritionProfile","showPersonalMenu","showShopping","showFoodCatalog","showWaterWeight","showHabits","showMotivation","showAssistant","showBodyCoach","showPhotoDiary","showOutdoorCoach","showCustomCircuit","showBackup","showSettings","showRestPage","showRunningPrograms","showSkiPrograms","showSkiBeginner"};
            for(String n:sections)screen(n);
            screen("showSportLab",false,7);screen("showSportLab",true,30);screen("showWeekMenu",0);
            screen("showSkiTechnique",true);screen("showSkiTechnique",false);
            screen("showGymFitness",true,0);screen("showGymFitness",false,0);screen("showCalendar",0);
            screen("showAssistantQuestion","Как делать отжимания?");
            screen("showExerciseCategory","Анимации");
            SystemClock.sleep(950);
            ui(()->check(find("tile")!=null,"no playing preview"));
            screenshot("catalogue");
            for(int i=0;i<28;i++)if(i!=8)screen("showGuideOverview",i,i/4);
            screen("showWaterWeight");
            ui(()->{click("+ 250 мл");check(find("Выпито воды: 250 мл")!=null,"water");});
            screen("showCustomCircuit");
            ui(()->{click("СОХРАНИТЬ КОМПЛЕКС");check(activity.getSharedPreferences("settings",0).contains("custom_circuit"),"custom");});
            screen("showAssistantQuestion","Давит в груди");
            screen("showRecipes","Все");
            for(int i=0;i<9;i++)screen("showMuscleResults",i,0);
            for(int i=0;i<7;i++)screen("showWeekMenu",i);
            for(int i=0;i<12;i++)screen("showCalendar",i);
            screen("showTimer");
            ui(()->click("Старт / продолжить"));
            SystemClock.sleep(1100);
            ui(()->{
                click("Пауза");check((long)call("elapsed")>=1000&&find("Ⅱ ПАУЗА")!=null,"timer");
                click("Старт / продолжить");click("Завершить тренировку");
                check(((JSONArray)call("history")).length()==1,"history");
            });
            ui(()->call("startCircuit",9,new int[]{3,4,5},1,30,60));
            for(int i=0;i<3;i++){
                ui(()->{click("Начать подход");click("Подход выполнен");});
                if(i!=2)ui(()->click("Пропустить отдых"));
            }
            ui(()->check(((JSONArray)call("history")).length()==2,"guided workout"));
            save("Сохранить итог в галерею",1);
            screen("showMotivation");
            save("Сохранить мотивацию в галерею",2);
            save("Сохранить цитату в галерею",3);
            screen("showHistory");screenshot("history");
            File backup=new File(activity.getCacheDir(),"test.json");
            ui(()->call("writeBackup",android.net.Uri.fromFile(backup)));
            JSONObject saved=new JSONObject(new String(java.nio.file.Files.readAllBytes(backup.toPath()),"UTF-8")).getJSONObject("data");
            check(new JSONArray(saved.getString("history")).length()==2&&saved.has("custom_circuit"),"backup");
            gps();
            catalogue();
            coachModes();
            out.putString("stream","CHECK_PASSED "+screens+" screen openings; 78 changing 3D textures and animated WebPs, 9 real-time playback checks; player controls, photo mode, water, circuit, timer, diary, backup, 3 PNG exports, GPS filtering, map, BLE denial, static cover, animated tiles, 5 camera mode selectors\n");
            finish(Activity.RESULT_OK,out);
        }catch(Throwable failure){
            String detail=current+" "+android.util.Log.getStackTraceString(failure);
            android.util.Log.e("Check0317",detail);out.putString("stream","CHECK_FAILED "+detail);finish(Activity.RESULT_CANCELED,out);
        }
    }
}
