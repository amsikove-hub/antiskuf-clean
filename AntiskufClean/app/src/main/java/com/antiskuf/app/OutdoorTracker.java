package com.antiskuf.app;
import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.*;
import android.location.*;
import android.os.*;
import java.util.*;
import org.json.*;
final class OutdoorTracker implements SensorEventListener,LocationListener {
 static final int REQUEST=92;
 static final class Pt {final double lat,lon;final boolean gap;Pt(double a,double b,boolean g){lat=a;lon=b;gap=g;}}
 private final Context a;private final LocationManager lm;private final SensorManager sm;
 private final Sensor detector,counter;private final ArrayList<Pt> pts=new ArrayList<>();
 private final ArrayDeque<Long> recent=new ArrayDeque<>();private final ArrayDeque<long[]> counterSamples=new ArrayDeque<>();
 private boolean active,gpsOn,stepOn,gap=true,gpsMeasured,stepMeasured,usingCounter;private Location last;
 private double meters=0,speed=0,base=-1;
 private boolean skiing;private long recordFrom;
 void setSkiing(boolean value){skiing=value;}
 private boolean previewRequested,gnssOn;private Location previewFix;private int visibleSat,usedSat;private final int[] constellations=new int[8];
 private final GnssStatus.Callback satelliteCallback=new GnssStatus.Callback(){@Override public void onSatelliteStatusChanged(GnssStatus s){visibleSat=s.getSatelliteCount();usedSat=0;Arrays.fill(constellations,0);for(int i=0;i<visibleSat;i++){if(s.usedInFix(i)){usedSat++;int type=s.getConstellationType(i);if(type>=0&&type<constellations.length)constellations[type]++;}}}@Override public void onStopped(){visibleSat=0;usedSat=0;Arrays.fill(constellations,0);}};
 private final LapData laps=new LapData();private long anchorElapsed=0,anchorClock=0;private long steps=0,lastFix=0;private float accuracy=0;
 OutdoorTracker(Activity a){this.a=a.getApplicationContext();lm=(LocationManager)a.getSystemService(Context.LOCATION_SERVICE);sm=(SensorManager)a.getSystemService(Context.SENSOR_SERVICE);detector=sm==null?null:sm.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR);counter=sm==null?null:sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);}
 boolean permitted(String p){return a.checkSelfPermission(p)==PackageManager.PERMISSION_GRANTED;}
 boolean gpsEnabled(){try{return lm!=null&&lm.isProviderEnabled(LocationManager.GPS_PROVIDER);}catch(RuntimeException e){return false;}}
 boolean fixReady(){return gpsEnabled()&&previewFix!=null&&RunMetrics.fresh(SystemClock.elapsedRealtime(),previewFix.getElapsedRealtimeNanos()/1000000,10000)&&previewFix.hasAccuracy()&&previewFix.getAccuracy()<=25;}
 String accuracyText(){return fixReady()?"≈ "+Math.round(previewFix.getAccuracy())+" м":"—";}
 void requestPermissions(Activity activity){ArrayList<String> p=new ArrayList<>();if(!permitted(Manifest.permission.ACCESS_FINE_LOCATION)){p.add(Manifest.permission.ACCESS_FINE_LOCATION);p.add(Manifest.permission.ACCESS_COARSE_LOCATION);}if(Build.VERSION.SDK_INT>=29&&!permitted(Manifest.permission.ACTIVITY_RECOGNITION))p.add(Manifest.permission.ACTIVITY_RECOGNITION);if(!p.isEmpty())activity.requestPermissions(p.toArray(new String[0]),REQUEST);}
 void setPreview(boolean enabled){previewRequested=enabled;updateLocation();}
 private void updateLocation(){boolean want=(active||previewRequested)&&lm!=null&&permitted(Manifest.permission.ACCESS_FINE_LOCATION);if(want)try{want=lm.isProviderEnabled(LocationManager.GPS_PROVIDER);}catch(RuntimeException e){want=false;}if(want){if(!gpsOn)try{lm.requestLocationUpdates(LocationManager.GPS_PROVIDER,1000,0,this,Looper.getMainLooper());gpsOn=true;}catch(RuntimeException ignored){}if(!gnssOn)try{gnssOn=lm.registerGnssStatusCallback(satelliteCallback,new Handler(Looper.getMainLooper()));}catch(RuntimeException ignored){}}else{if(gpsOn&&lm!=null)try{lm.removeUpdates(this);}catch(RuntimeException ignored){}if(gnssOn&&lm!=null)try{lm.unregisterGnssStatusCallback(satelliteCallback);}catch(RuntimeException ignored){}gpsOn=false;gnssOn=false;visibleSat=usedSat=0;Arrays.fill(constellations,0);}}
 void start(long elapsed){if(!active)recordFrom=SystemClock.elapsedRealtime();anchorElapsed=elapsed;anchorClock=SystemClock.elapsedRealtime();active=true;updateLocation();
 if(!skiing&&!stepOn&&sm!=null&&(Build.VERSION.SDK_INT<29||permitted(Manifest.permission.ACTIVITY_RECOGNITION))){Sensor sensor=detector!=null?detector:counter;if(sensor!=null){usingCounter=detector==null;stepOn=sm.registerListener(this,sensor,SensorManager.SENSOR_DELAY_NORMAL);}}
 }
 void stop(){if(active){gap=true;last=null;base=-1;speed=0;recent.clear();counterSamples.clear();}active=false;updateLocation();if(stepOn&&sm!=null)sm.unregisterListener(this);stepOn=false;}
 void reset(){stop();laps.reset();anchorElapsed=0;anchorClock=0;pts.clear();recent.clear();meters=0;steps=0;gpsMeasured=false;stepMeasured=false;lastFix=0;accuracy=0;}
 @Override public void onLocationChanged(Location l){if((!active&&!previewRequested)||l==null||!l.hasAccuracy()||!Float.isFinite(l.getAccuracy())||l.getAccuracy()<0||l.getAccuracy()>25||!WorkoutLogic.validPoint(l.getLatitude(),l.getLongitude()))return;long now=SystemClock.elapsedRealtime();long fix=l.getElapsedRealtimeNanos()/1000000;if(now-fix>10000||fix>now+1000)return;
 if(previewFix!=null&&l.getElapsedRealtimeNanos()<=previewFix.getElapsedRealtimeNanos())return;
 if(!active||fix<recordFrom){previewFix=new Location(l);return;}
 double dt=last==null?0:(l.getElapsedRealtimeNanos()-last.getElapsedRealtimeNanos())/1e9;
 float d=last==null?0:last.distanceTo(l);
 if(last!=null&&(dt<=0||!Float.isFinite(d)||(dt<=45&&d>=3&&d/dt>35)))return;
 previewFix=new Location(l);accuracy=l.getAccuracy();lastFix=fix;gpsMeasured=true;
 if(last==null||dt>45){last=new Location(l);laps.anchor(meters,activeElapsed());append(l,true);gap=false;speed=0;return;}
 if(d<Math.max(3,Math.max(l.getAccuracy(),last.getAccuracy())*.5)){if(dt>=5||(l.hasSpeed()&&l.getSpeed()<.5))speed=0;return;}
 double v=d/dt;
 meters+=d;laps.update(meters,activeElapsed());double instantaneous=l.hasSpeed()&&l.getSpeed()>=0&&l.getSpeed()<35?l.getSpeed():v;speed=speed==0?instantaneous:.65*speed+.35*instantaneous;last=new Location(l);append(l,gap);gap=false;
 }
 private long activeElapsed(){return anchorElapsed+Math.max(0,SystemClock.elapsedRealtime()-anchorClock);}
 private void append(Location l,boolean g){if(pts.size()>=3000){for(int i=pts.size()-2;i>0;i-=2)if(!pts.get(i).gap&&!pts.get(i+1).gap)pts.remove(i);}pts.add(new Pt(l.getLatitude(),l.getLongitude(),g));}
 @Override public void onProviderDisabled(String provider){if(!LocationManager.GPS_PROVIDER.equals(provider))return;if(lm!=null)try{lm.removeUpdates(this);}catch(RuntimeException ignored){}gpsOn=false;last=null;previewFix=null;speed=0;gap=true;visibleSat=usedSat=0;Arrays.fill(constellations,0);} @Override public void onProviderEnabled(String p){} @Override public void onStatusChanged(String p,int s,Bundle b){}
 @Override public void onSensorChanged(SensorEvent event){if(!active||event==null||event.values.length==0||!Float.isFinite(event.values[0]))return;long now=SystemClock.elapsedRealtime();stepMeasured=true;if(usingCounter){double n=event.values[0];if(base>=0&&n>=base)steps+=(long)(n-base);if(base>=0&&n<base)counterSamples.clear();base=n;counterSamples.addLast(new long[]{now,(long)n});while(counterSamples.size()>1&&now-counterSamples.peekFirst()[0]>30000)counterSamples.removeFirst();}else{steps++;recent.addLast(now);}while(!recent.isEmpty()&&now-recent.peekFirst()>30000)recent.removeFirst();}
 @Override public void onAccuracyChanged(Sensor s,int accuracy){}
 List<Pt> points(){return pts;}
 Pt preview(){if(lm==null||!permitted(Manifest.permission.ACCESS_FINE_LOCATION))return null;if(previewFix!=null&&SystemClock.elapsedRealtime()-previewFix.getElapsedRealtimeNanos()/1000000<60000)return new Pt(previewFix.getLatitude(),previewFix.getLongitude(),true);try{Location l=lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);if(l!=null&&l.hasAccuracy()&&l.getAccuracy()<150&&WorkoutLogic.validPoint(l.getLatitude(),l.getLongitude())&&RunMetrics.fresh(SystemClock.elapsedRealtime(),l.getElapsedRealtimeNanos()/1000000,600000))return new Pt(l.getLatitude(),l.getLongitude(),true);Location net=lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);if(net!=null&&net.hasAccuracy()&&net.getAccuracy()<150&&WorkoutLogic.validPoint(net.getLatitude(),net.getLongitude())&&RunMetrics.fresh(SystemClock.elapsedRealtime(),net.getElapsedRealtimeNanos()/1000000,600000))return new Pt(net.getLatitude(),net.getLongitude(),true);}catch(RuntimeException ignored){}return null;}
 private String pace(double sec){return WorkoutLogic.pace(sec);}
 private double freshSpeed(){return active&&lastFix>0&&SystemClock.elapsedRealtime()-lastFix<10000?speed:Double.NaN;}
 String satelliteText(){if(!gnssOn)return "Спутники: нет данных";if(visibleSat==0)return "Спутники: поиск сигнала…";return "Спутники: "+usedSat+" из "+visibleSat+" в решении • GPS "+constellations[1]+" / ГЛОНАСС "+constellations[3]+" / Galileo "+constellations[6]+" / BeiDou "+constellations[5];}
 String altitudeText(){return fixReady()&&previewFix.hasAltitude()&&Double.isFinite(previewFix.getAltitude())&&previewFix.hasVerticalAccuracy()&&Float.isFinite(previewFix.getVerticalAccuracyMeters())&&previewFix.getVerticalAccuracyMeters()<=25?String.format(new Locale("ru"),"≈ %.0f м",previewFix.getAltitude()):"—";}
 String liveText(long elapsed){long now=SystemClock.elapsedRealtime();while(!recent.isEmpty()&&now-recent.peekFirst()>30000)recent.removeFirst();String cadence="—";if(!usingCounter&&recent.size()>=5){long span=recent.peekLast()-recent.peekFirst();if(span>0&&now-recent.peekLast()<4000)cadence=""+Math.round((recent.size()-1)*60000.0/span);}
 if(usingCounter&&counterSamples.size()>=2){long[] first=counterSamples.peekFirst(),last=counterSamples.peekLast();if(now-last[0]<5000){int c=RunMetrics.cadence(last[1]-first[1],last[0]-first[0]);if(c>0)cadence=""+c;}}
 double sp=freshSpeed();return "Дистанция: "+(gpsMeasured?String.format(new Locale("ru"),"%.2f км",meters/1000):"—")+"\nШаги: "+(stepMeasured?""+steps:"—")+"\nСкорость: "+(gpsMeasured&&Double.isFinite(sp)?String.format(new Locale("ru"),"%.1f км/ч",sp*3.6):"—")+"\nТемп: "+pace(sp>.2?1000/sp:Double.NaN)+" мин/км\nСредний: "+pace(meters>=50?elapsed/(meters):Double.NaN)+" мин/км\nКаденс: "+cadence+" шаг/мин";}
 String status(){String gps=!permitted(Manifest.permission.ACCESS_FINE_LOCATION)?"GPS: разреши доступ к точному местоположению":!gpsEnabled()?"Геолокация выключена":!active?(previewRequested?(fixReady()?"GPS готов • запись выключена":"GPS: поиск спутников • запись выключена"):"Запись GPS приостановлена"):!gpsMeasured||SystemClock.elapsedRealtime()-lastFix>10000?"GPS: ожидание точного сигнала":"GPS: точность около "+Math.round(accuracy)+" м";String step=skiing?"лыжные циклы требуют отдельного датчика":detector==null&&counter==null?"шагомер отсутствует":Build.VERSION.SDK_INT>=29&&!permitted(Manifest.permission.ACTIVITY_RECOGNITION)?"нужно разрешение на доступ к данным физической активности":stepOn?"шагомер активен":"запись шагов приостановлена";return gps+" • "+step;}
 JSONObject snapshot(long duration){JSONObject j=new JSONObject();try{j.put("meters",meters);j.put("steps",steps);j.put("gps",gpsMeasured);j.put("step",!skiing&&stepMeasured);j.put("skiing",skiing);j.put("duration",duration);j.put("route",encode());JSONArray splits=new JSONArray();for(long time:laps.times)splits.put(time);j.put("splits",splits);}catch(Exception ignored){}return j;}
 static String summary(JSONObject j){double m=j.optDouble("meters",0);long d=j.optLong("duration",0);String out=(j.optBoolean("gps")?String.format(new Locale("ru"),"%.2f км",m/1000):"GPS: нет данных")+(j.optBoolean("skiing")?"":" • "+(j.optBoolean("step")?j.optLong("steps")+" шагов":"шаги: нет данных"));if(m>=50){long sec=Math.round(d/m);out+=" • "+String.format(Locale.ROOT,"%d:%02d мин/км",sec/60,sec%60);}return out;}
 JSONArray encode(){JSONArray a=new JSONArray();for(Pt p:pts){JSONArray v=new JSONArray();try{v.put(p.lat);v.put(p.lon);v.put(p.gap);a.put(v);}catch(Exception ignored){}}return a;}
 static ArrayList<Pt> readPoints(JSONArray a){ArrayList<Pt> r=new ArrayList<>();if(a!=null)for(int i=0;i<a.length();i++){JSONArray p=a.optJSONArray(i);if(p!=null&&p.length()>=2&&WorkoutLogic.validPoint(p.optDouble(0),p.optDouble(1)))r.add(new Pt(p.optDouble(0),p.optDouble(1),p.optBoolean(2)));}return r;}
 void save(Bundle b){b.putString("outdoor",snapshot(0).toString());}
 void restore(Bundle b){try{JSONObject j=new JSONObject(b.getString("outdoor","{}"));skiing=j.optBoolean("skiing");meters=j.optDouble("meters",0);steps=j.optLong("steps",0);gpsMeasured=j.optBoolean("gps");stepMeasured=j.optBoolean("step");pts.addAll(readPoints(j.optJSONArray("route")));JSONArray a=j.optJSONArray("splits");if(a!=null){for(int i=0;i<Math.min(a.length(),1000);i++){long v=a.optLong(i,0);if(v<=0||(!laps.times.isEmpty()&&v<=laps.times.get(laps.times.size()-1)))break;laps.times.add(v);}}laps.resume(meters);}catch(Exception ignored){}}
}
