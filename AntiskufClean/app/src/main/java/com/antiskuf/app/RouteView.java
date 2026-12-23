package com.antiskuf.app;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;
final class RouteView extends View {
 private static final ExecutorService EXEC=Executors.newFixedThreadPool(2);
 private static final android.util.LruCache<String,Bitmap> CACHE=new android.util.LruCache<>(64);
 private static final Set<String> LOADING=Collections.synchronizedSet(new HashSet<>());
 private static final ConcurrentHashMap<String,Long> RETRY=new ConcurrentHashMap<>();
 private final Paint p=new Paint(3);private final Paint tilePaint=new Paint(3);private final boolean streets;private List<OutdoorTracker.Pt> pts=Collections.emptyList();private OutdoorTracker.Pt preview;private int zoomDelta=0;
 RouteView(Context c,boolean streets){super(c);this.streets=streets;setContentDescription("Карта маршрута по данным GPS");}
 void setRoute(List<OutdoorTracker.Pt> list){pts=list;invalidate();}
 void setPreview(OutdoorTracker.Pt q){preview=q;invalidate();}
 void zoom(int delta){zoomDelta=Math.max(-7,Math.min(3,zoomDelta+delta));invalidate();}
 private boolean following;
 void follow(){following=true;zoomDelta=0;invalidate();}
 void fit(){following=false;zoomDelta=0;invalidate();}
 private double px(double lon,int z){return (lon+180)/360*Math.pow(2,z)*256;}
 private double py(double lat,int z){double r=Math.toRadians(Math.max(-85,Math.min(85,lat)));return (1-Math.log(Math.tan(r)+1/Math.cos(r))/Math.PI)/2*Math.pow(2,z)*256;}
 private void label(Canvas c,String s,float y){p.setStyle(Paint.Style.FILL);p.setColor(0xffcbd6ee);p.setTextSize(Math.min(getWidth()/27f,15*getResources().getDisplayMetrics().scaledDensity));p.setTextAlign(Paint.Align.CENTER);c.drawText(s,getWidth()/2f,y,p);p.setTextAlign(Paint.Align.LEFT);}
 @Override protected void onDraw(Canvas c){super.onDraw(c);int w=getWidth(),h=getHeight();if(w<1||h<1)return;c.drawColor(0xff182638);
 if(pts.isEmpty()&&preview==null){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setColor(0xff4c7291);c.drawCircle(w/2f,h*.34f,30,p);c.drawCircle(w/2f,h*.34f,16,p);p.setStyle(Paint.Style.FILL);p.setColor(0xff35caff);c.drawCircle(w/2f,h*.34f,5,p);label(c,"Ожидание координат GPS",h*.55f);label(c,"Проверь геолокацию и дождись сигнала",h*.67f);return;}
 List<OutdoorTracker.Pt> points=pts.isEmpty()?Collections.singletonList(preview):pts;
 double minLat=90,maxLat=-90,minLon=180,maxLon=-180;for(OutdoorTracker.Pt q:points){minLat=Math.min(minLat,q.lat);maxLat=Math.max(maxLat,q.lat);minLon=Math.min(minLon,q.lon);maxLon=Math.max(maxLon,q.lon);}
 int z=points.size()>1?19:16;for(;z>3;z--)if(px(maxLon,z)-px(minLon,z)<w*.78&&py(minLat,z)-py(maxLat,z)<h*.78)break;z=Math.max(3,Math.min(19,z+zoomDelta));
 double cx=(px(minLon,z)+px(maxLon,z))/2,cy=(py(minLat,z)+py(maxLat,z))/2;if(following){
    OutdoorTracker.Pt q=points.get(points.size()-1);
    z=Math.min(19,17+zoomDelta);
    cx=px(q.lon,z);cy=py(q.lat,z);
 }
 double left=cx-w/2.,top=cy-h/2.;
 int shown=0;boolean pending=false;
 if(streets){for(int tx=(int)Math.floor(left/256);tx<=Math.floor((left+w)/256);tx++)for(int ty=(int)Math.floor(top/256);ty<=Math.floor((top+h)/256);ty++){if(ty<0||ty>=(1<<z))continue;int x=Math.floorMod(tx,1<<z);String key=z+"_"+x+"_"+ty;Bitmap b=CACHE.get(key);if(b!=null){c.drawBitmap(b,null,new RectF((float)(tx*256-left),(float)(ty*256-top),(float)((tx+1)*256-left),(float)((ty+1)*256-top)),tilePaint);shown++;}else{Long retry=RETRY.get(key);if(retry==null||retry<System.currentTimeMillis()){pending=true;load(key,z,x,ty);}}}}
 if(shown==0){
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);p.setColor(0xff263c50);
    final int cell=Math.max(40,w/8);
    for(double x=-Math.floorMod((int)left,cell);x<w;x+=cell)c.drawLine((float)x,0,(float)x,h,p);
    for(double y=-Math.floorMod((int)top,cell);y<h;y+=cell)c.drawLine(0,(float)y,w,(float)y,p);
    label(c,streets?(pending?"Загрузка карты улиц…":"Карта недоступна. Проверь подключение к интернету."):"GPS • схема маршрута",h*.11f);}
 Path path=new Path();for(int i=0;i<points.size();i++){OutdoorTracker.Pt q=points.get(i);float x=(float)(px(q.lon,z)-left),y=(float)(py(q.lat,z)-top);if(i==0||q.gap)path.moveTo(x,y);else path.lineTo(x,y);}
 p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(9);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeCap(Paint.Cap.ROUND);p.setColor(0xff101426);c.drawPath(path,p);p.setStrokeWidth(5);p.setColor(0xff21baff);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);
 OutdoorTracker.Pt first=points.get(0),last=points.get(points.size()-1);p.setColor(Color.WHITE);c.drawCircle((float)(px(first.lon,z)-left),(float)(py(first.lat,z)-top),10,p);p.setColor(0xff22bb77);c.drawCircle((float)(px(first.lon,z)-left),(float)(py(first.lat,z)-top),7,p);p.setColor(Color.WHITE);c.drawCircle((float)(px(last.lon,z)-left),(float)(py(last.lat,z)-top),11,p);p.setColor(0xff187cfa);c.drawCircle((float)(px(last.lon,z)-left),(float)(py(last.lat,z)-top),8,p);
 float dp=getResources().getDisplayMetrics().density;
 float footer=Math.max(26,24*dp);
 p.setColor(0xee0c1323);c.drawRect(0,h-footer,w,h,p);p.setColor(Color.WHITE);
 p.setTextSize(Math.min(w/27f,11*dp));p.setTextAlign(Paint.Align.LEFT);
 c.drawText(streets?"© OpenStreetMap contributors":"Старт • зелёный   Финиш • синий",6*dp,h-footer*.33f,p);
 double metersPerPixel=40075016.686*Math.cos(Math.toRadians(Math.min(85,Math.abs((minLat+maxLat)/2))))/(256*(1<<z));
 double target=w*.18*metersPerPixel,base=Math.pow(10,Math.floor(Math.log10(target)));
 double scale=(target>=base*5?5:target>=base*2?2:1)*base;
 float right=w-7*dp,start=right-(float)(scale/metersPerPixel);
 p.setStrokeWidth(2*dp);c.drawLine(start,h-4*dp,right,h-4*dp,p);
 p.setTextAlign(Paint.Align.RIGHT);
 c.drawText(scale>=1000?Math.round(scale/1000)+" км":Math.round(scale)+" м",right,h-8*dp,p);
 p.setTextAlign(Paint.Align.LEFT);
 if(pts.isEmpty())label(c,"Последняя известная позиция",h*.87f);
 }
 private void load(String key,int z,int x,int y){if(LOADING.size()>=24||!LOADING.add(key))return;Context ctx=getContext().getApplicationContext();EXEC.execute(()->{try{
 File dir=new File(ctx.getCacheDir(),"osm_tiles");dir.mkdirs();File f=new File(dir,key+".png");Bitmap b=null;long age=System.currentTimeMillis()-f.lastModified();if(f.isFile()&&age<7L*24*3600000)b=BitmapFactory.decodeFile(f.getPath());
 if(b==null){HttpURLConnection conn=(HttpURLConnection)new URL("https://tile.openstreetmap.org/"+z+"/"+x+"/"+y+".png").openConnection();conn.setConnectTimeout(6000);conn.setReadTimeout(6000);conn.setRequestProperty("User-Agent","AntiskufPersonal/0.31.7 (https://github.com/amsikove-hub/antiskuf-clean)");try{if(conn.getResponseCode()==200){try(InputStream in=conn.getInputStream()){b=BitmapFactory.decodeStream(in);}if(b!=null)try(FileOutputStream out=new FileOutputStream(f)){b.compress(Bitmap.CompressFormat.PNG,100,out);}}}finally{conn.disconnect();}}
 if(b!=null){CACHE.put(key,b);RETRY.remove(key);}else RETRY.put(key,System.currentTimeMillis()+30000);
 }catch(Exception e){RETRY.put(key,System.currentTimeMillis()+30000);}finally{LOADING.remove(key);postInvalidate();}});}
}
