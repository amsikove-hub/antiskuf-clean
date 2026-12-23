package com.antiskuf.app;
import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.PointF;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.*;
import androidx.activity.ComponentActivity;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.pose.*;
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions;
import java.util.concurrent.Executor;
public final class LiveCoachActivity extends ComponentActivity {
 private final String[] demonstrations={"squat","push","pull","dip","gymcurl"};
 private FrameLayout demonstration;
 private PreviewView preview;private TextView count,tip;private Button toggle;private PoseDetector detector;
 private ProcessCameraProvider provider;private ImageAnalysis analysis;private RepCounter counter=new RepCounter(110,155);
 private boolean running=false,closed=false;private int exercise=0,epoch,trackedSide=-1;private long lastFrame;private final int BG=0xff0b0b16,BLUE=0xff34b9ff,YELLOW=0xffede44d;
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(BG);root.setPadding(dp(12),dp(10),dp(12),dp(10));setContentView(root);
  label(root,"♛ ЖИВОЙ ТРЕНЕР",22,YELLOW);Spinner choices=new Spinner(this);String[] modes={"Приседания","Отжимания","Подтягивания","Брусья","Сгибание рук с гантелями"};ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,modes);adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);choices.setAdapter(adapter);choices.setBackgroundTintList(android.content.res.ColorStateList.valueOf(BLUE));root.addView(choices,new LinearLayout.LayoutParams(-1,dp(48)));choices.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(android.widget.AdapterView<?> a,android.view.View v,int pos,long id){if(count!=null&&pos!=exercise)choose(pos);}public void onNothingSelected(android.widget.AdapterView<?> a){}});
  preview=new PreviewView(this);preview.setScaleType(PreviewView.ScaleType.FIT_CENTER);root.addView(preview,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout reading=new LinearLayout(this);
  reading.setGravity(Gravity.CENTER_VERTICAL);root.addView(reading,new LinearLayout.LayoutParams(-1,dp(82)));
  demonstration=new FrameLayout(this);
  reading.addView(demonstration,new LinearLayout.LayoutParams(dp(98),-1));
  count=label(reading,"0",52,YELLOW);
  count.setLayoutParams(new LinearLayout.LayoutParams(0,-1,1));
  tip=label(root,"Поставь телефон сбоку. В кадре должен быть один человек целиком.",16,Color.WHITE);
  LinearLayout controls=new LinearLayout(this);root.addView(controls);toggle=btn(controls,"Начать",()->{if(running)pause();else{running=true;counter.lost();epoch++;toggle.setText("Пауза");tip.setText("Займи исходное положение.");}});btn(controls,"Сброс",()->choose(exercise));btn(controls,"Выход",this::finish);
  label(root,"Пробный режим: оценивается угол сустава, не вся техника. Видео не записывается.",12,0xffb4b1c8);
  choose(0);
  detector=PoseDetection.getClient(new PoseDetectorOptions.Builder().setDetectorMode(PoseDetectorOptions.STREAM_MODE).build());
  if(checkSelfPermission(Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED)startCamera();else requestPermissions(new String[]{Manifest.permission.CAMERA},91);
 }
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private TextView label(LinearLayout root,String value,int size,int color){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);t.setPadding(0,dp(4),0,dp(4));root.addView(t,new LinearLayout.LayoutParams(-1,-2));return t;}
 private Button btn(LinearLayout row,String title,Runnable action){Button b=new Button(this);b.setAllCaps(false);b.setText(title);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff263550));row.addView(b,new LinearLayout.LayoutParams(0,dp(52),1));b.setOnClickListener(v->action.run());return b;}
 private void choose(int mode){
  pause();exercise=mode;
  demonstration.removeAllViews();
  MotionTile movement=new MotionTile(this,demonstrations[mode]);
  movement.setContentDescription("Техника • "+demonstrations[mode]);
  demonstration.addView(movement,new FrameLayout.LayoutParams(-1,-1));
  counter=mode==0?new RepCounter(110,155):new RepCounter(mode==2||mode==4?75:100,155);count.setText("0");String[] instructions={"Приседания: камера сбоку, видны таз, колено и стопа.","Отжимания: камера сбоку, видны плечо, локоть, кисть, таз и стопы.","Подтягивания: видны плечо, локоть и кисть; не раскачивайся.","Брусья: видны плечо, локоть и кисть; не опускайся через боль.","Сгибания рук: камера сбоку; держи локоть рядом с корпусом."};tip.setText(instructions[mode]);}
 private void pause(){running=false;epoch++;trackedSide=-1;counter.lost();if(toggle!=null)toggle.setText("Начать");}
 @Override public void onRequestPermissionsResult(int code,String[] p,int[] r){super.onRequestPermissionsResult(code,p,r);if(code==91){if(r.length>0&&r[0]==PackageManager.PERMISSION_GRANTED)startCamera();else{tip.setText("Для анализа необходимо разрешение камеры.");toggle.setEnabled(false);}}}
 private void startCamera(){Executor main=ContextCompat.getMainExecutor(this);var future=ProcessCameraProvider.getInstance(this);future.addListener(()->{if(closed)return;try{provider=future.get();Preview p=new Preview.Builder().build();p.setSurfaceProvider(preview.getSurfaceProvider());analysis=new ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).setTargetResolution(new android.util.Size(640,480)).build();analysis.setAnalyzer(main,this::analyze);CameraSelector camera=provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)?CameraSelector.DEFAULT_FRONT_CAMERA:CameraSelector.DEFAULT_BACK_CAMERA;provider.bindToLifecycle(this,camera,p,analysis);}catch(Exception e){tip.setText("Камера недоступна на этом устройстве.");toggle.setEnabled(false);}},main);}
 @androidx.camera.core.ExperimentalGetImage
 private void analyze(ImageProxy proxy){long now=SystemClock.elapsedRealtime();if(closed||!running||now-lastFrame<90||proxy.getImage()==null){proxy.close();return;}lastFrame=now;final int request=epoch;
  try{detector.process(InputImage.fromMediaImage(proxy.getImage(),proxy.getImageInfo().getRotationDegrees())).addOnSuccessListener(pose->{if(!closed&&running&&epoch==request)updatePose(pose,now);}).addOnFailureListener(e->{if(!closed&&running&&epoch==request){counter.lost();tip.setText("Не удалось распознать движение.");}}).addOnCompleteListener(t->proxy.close());}catch(Exception e){proxy.close();counter.lost();}
 }
 private PoseLandmark point(Pose p,int id){PoseLandmark a=p.getPoseLandmark(id);return a!=null&&a.getInFrameLikelihood()>=.8f?a:null;}
 private double joint(Pose p,int a,int b,int c){PoseLandmark x=point(p,a),y=point(p,b),z=point(p,c);if(x==null||y==null||z==null)return Double.NaN;PointF u=x.getPosition(),v=y.getPosition(),w=z.getPosition();return RepCounter.angle(u.x,u.y,v.x,v.y,w.x,w.y);}
 private void updatePose(Pose p,long now){double left=exercise==0?joint(p,23,25,27):joint(p,11,13,15);double right=exercise==0?joint(p,24,26,28):joint(p,12,14,16);if(trackedSide<0)trackedSide=Double.isFinite(left)?0:Double.isFinite(right)?1:-1;double angle=trackedSide==0?left:right;
  if(!Double.isFinite(angle)){counter.lost();trackedSide=-1;tip.setText("Потеряны ориентиры. Поправь камеру.");return;}
  if(exercise==1){double body=trackedSide==0?joint(p,11,23,27):joint(p,12,24,28);if(!Double.isFinite(body)||body<145){counter.lost();tip.setText("Выстрой корпус ровнее. Повтор пока не засчитан.");return;}}
  if(exercise==4){double upper=trackedSide==0?joint(p,23,11,13):joint(p,24,12,14);if(!Double.isFinite(upper)||upper>40){counter.lost();tip.setText("Держи плечо ближе к корпусу.");return;}}
  int n=counter.accept(angle,now);String value=Integer.toString(n);if(!value.contentEquals(count.getText()))count.setText(value);String msg=counter.stage()==0?"Займи исходное положение.":counter.stage()==1?(exercise==2||exercise==4?"Плавно согни руки.":"Опускайся подконтрольно, без боли."):"Плавно вернись в исходное положение.";if(!msg.contentEquals(tip.getText()))tip.setText(msg);
 }
 @Override protected void onPause(){pause();super.onPause();}
 @Override protected void onDestroy(){closed=true;pause();if(analysis!=null)analysis.clearAnalyzer();if(provider!=null)provider.unbindAll();if(detector!=null)detector.close();super.onDestroy();}
}
