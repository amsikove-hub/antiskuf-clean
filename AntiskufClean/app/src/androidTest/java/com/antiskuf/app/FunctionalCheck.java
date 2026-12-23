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
            for(int i=0;i<args.length;i++)types[i]=args[i] instanceof Integer?int.class:args[i] instanceof Boolean?boolean.class:args[i].getClass();
            Method method=MainActivity.class.getDeclaredMethod(name,types);
            method.setAccessible(true);
            return method.invoke(activity,args);
        }catch(Exception e){throw new RuntimeException(e);}
    }
    private View find(View v,String label){
        if(label==null&&v instanceof CoachView)return v;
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
        ui(()->{click("Пауза");click("1×");click("›");click("Ракурс");});
        SystemClock.sleep(250);
        if(name.equals("Подтягивания")){
            screenshot("exercise");
            ui(()->click("Фото"));SystemClock.sleep(320);
            ui(()->{check(find(null)==null,"photo mode");click("3D");});
            SystemClock.sleep(600);
            frame().recycle();
        }
    }
    @Override public void onCreate(Bundle args){super.onCreate(args);start();}
    @Override public void onStart(){
        Bundle out=new Bundle();
        try{
            activity=(MainActivity)startActivitySync(new Intent(getTargetContext(),MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            SystemClock.sleep(800);
            for(String name:new String[]{"Подтягивания","Брусья","Отжимания","Приседания","Бег","Коньковый ход","Жим гантелей лёжа"})motion(name);
            String[] sections={"showHome","showHomeExtras","showSports","showGuidePlans","showPlan","showCoach","showRecovery","showHistory","showRecords","showConsistencyChallenges","showExerciseProgress","showExercises","showMuscleMap","showHealthHub","showFitness","showHeart","showNutrition","showNutritionProfile","showPersonalMenu","showShopping","showFoodCatalog","showWaterWeight","showHabits","showMotivation","showAssistant","showBodyCoach","showPhotoDiary","showOutdoorCoach","showCustomCircuit","showBackup","showSettings","showRestPage","showRunningPrograms","showSkiPrograms","showSkiBeginner"};
            for(String n:sections)screen(n);
            screen("showSportLab",false,7);screen("showSportLab",true,30);screen("showWeekMenu",0);
            screen("showSkiTechnique",true);screen("showSkiTechnique",false);
            screen("showGymFitness",true,0);screen("showGymFitness",false,0);screen("showCalendar",0);
            screen("showAssistantQuestion","Как делать отжимания?");
            screen("showExerciseCategory","Анимации");
            screen("showWaterWeight");
            ui(()->{click("+ 250 мл");check(find("Выпито воды: 250 мл")!=null,"water");});
            screen("showCustomCircuit");
            ui(()->{click("СОХРАНИТЬ КОМПЛЕКС");check(activity.getSharedPreferences("settings",0).contains("custom_circuit"),"custom");});
            screen("showTimer");
            ui(()->click("Старт / продолжить"));
            SystemClock.sleep(1100);
            ui(()->{
                click("Пауза");check((long)call("elapsed")>=1000,"timer");
                click("Старт / продолжить");click("Завершить тренировку");
                check(((JSONArray)call("history")).length()==1,"history");
            });
            ui(()->call("startCircuit",3,new int[]{3,4,5},1,30,60));
            for(int i=0;i<3;i++){
                ui(()->{click("Начать подход");click("Подход выполнен");});
                if(i!=2)ui(()->click("Пропустить отдых"));
            }
            ui(()->check(((JSONArray)call("history")).length()==2,"guided workout"));
            screen("showHistory");screenshot("history");
            out.putString("stream","CHECK_PASSED "+screens+" screen openings; 7 changing 3D textures; player controls, photo mode, water, circuit, timer and diary\n");
            finish(Activity.RESULT_OK,out);
        }catch(Throwable failure){
            String detail=current+" "+android.util.Log.getStackTraceString(failure);
            android.util.Log.e("Check0317",detail);out.putString("stream","CHECK_FAILED "+detail);finish(Activity.RESULT_CANCELED,out);
        }
    }
}
