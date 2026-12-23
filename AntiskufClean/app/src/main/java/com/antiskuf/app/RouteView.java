package com.antiskuf.app;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;
/** Private local track, optional visible-only OSM street tiles. */
final class RouteView extends View {
 private static final ExecutorService EXEC=Executors.newFixedThreadPool(2);
 private static final android.util.LruCache<String,Bitmap> CACHE=new android.util.LruCache<String,Bitmap>(64);
 private static final Set<String> LOADING=Collections.synchronizedSet(new HashSet<>());
 private final Paint p=new Paint(3);private final boolean streets;private List<OutdoorTracker.Pt> pts=Collections.emptyList();
 RouteView(Context c,boolean streets){super(c);this.streets=streets;setContentDescription("Карта GPS маршрута");}
 void setRoute(List<OutdoorTracker.Pt> list){pts=list;invalidate();}
 private double px(double lon,int z){return (lon+180)/360*Math.pow(2,z)*256;}
 private double py(double lat,int z){double r=Math.toRadians(Math.max(-85,Math.min(85,lat)));return (1-Math.log(Math.tan(r)+1/Math.cos(r))/Math.PI)/2*Math.pow(2,z)*256;}
 @Override protected void onDraw(Canvas c){super.onDraw(c);int w=getWidth(),h=getHeight();c.drawColor(0xff141e33);p.setColor(0xff293a52);p.setStrokeWidth(1);
 for(int i=0;i<w;i+=40)c.drawLine(i,0,i,h,p);for(int i=0;i<h;i+=40)c.drawLine(0,i,w,i,p);
 if(pts.isEmpty()){p.setColor(0xffe4e6f4);p.setTextSize(15*getResources().getDisplayMetrics().scaledDensity);p.setTextAlign(Paint.Align.CENTER);c.drawText("Маршрут появится после сигнала GPS",w/2f,h/2f,p);p.setTextAlign(Paint.Align.LEFT);return;}
 double minLat=90,maxLat=-90,minLon=180,maxLon=-180;for(OutdoorTracker.Pt q:pts){minLat=Math.min(minLat,q.lat);maxLat=Math.max(maxLat,q.lat);minLon=Math.min(minLon,q.lon);maxLon=Math.max(maxLon,q.lon);}
 int z=17;for(;z>3;z--)if(px(maxLon,z)-px(minLon,z)<w*.78&&py(minLat,z)-py(maxLat,z)<h*.78)break;
 double cx=(px(minLon,z)+px(maxLon,z))/2,cy=(py(minLat,z)+py(maxLat,z))/2;double left=cx-w/2.,top=cy-h/2.;
 if(streets){for(int tx=(int)Math.floor(left/256);tx<=Math.floor((left+w)/256);tx++)for(int ty=(int)Math.floor(top/256);ty<=Math.floor((top+h)/256);ty++){if(ty<0||ty>=(1<<z))continue;int x=Math.floorMod(tx,1<<z);String key=z+"_"+x+"_"+ty;Bitmap b=CACHE.get(key);if(b!=null)c.drawBitmap(b,null,new RectF((float)(tx*256-left),(float)(ty*256-top),(float)((tx+1)*256-left),(float)((ty+1)*256-top)),p);else load(key,z,x,ty);}}
 Path path=new Path();for(int i=0;i<pts.size();i++){OutdoorTracker.Pt q=pts.get(i);float x=(float)(px(q.lon,z)-left),y=(float)(py(q.lat,z)-top);if(i==0||q.gap)path.moveTo(x,y);else path.lineTo(x,y);}
 p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(9);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeCap(Paint.Cap.ROUND);p.setColor(0xff101426);c.drawPath(path,p);p.setStrokeWidth(5);p.setColor(0xff21d4ff);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);
 OutdoorTracker.Pt first=pts.get(0),last=pts.get(pts.size()-1);p.setColor(0xff44dd8a);c.drawCircle((float)(px(first.lon,z)-left),(float)(py(first.lat,z)-top),8,p);p.setColor(0xffffd747);c.drawCircle((float)(px(last.lon,z)-left),(float)(py(last.lat,z)-top),8,p);
 p.setColor(0xdd0c1323);c.drawRect(0,h-24,w,h,p);p.setColor(Color.WHITE);p.setTextSize(12*getResources().getDisplayMetrics().scaledDensity);c.drawText(streets?"© OpenStreetMap contributors":"GPS • схема маршрута",8,h-7,p);
 }
 private void load(String key,int z,int x,int y){if(!LOADING.add(key))return;Context ctx=getContext().getApplicationContext();EXEC.execute(()->{try{
 File dir=new File(ctx.getCacheDir(),"osm_tiles");dir.mkdirs();File f=new File(dir,key+".png");Bitmap b=null;long age=System.currentTimeMillis()-f.lastModified();if(f.isFile()&&age<7L*24*3600000)b=BitmapFactory.decodeFile(f.getPath());
 if(b==null){HttpURLConnection conn=(HttpURLConnection)new URL("https://tile.openstreetmap.org/"+z+"/"+x+"/"+y+".png").openConnection();conn.setConnectTimeout(5000);conn.setReadTimeout(5000);conn.setRequestProperty("User-Agent","AntiskufPersonal/0.11 (https://github.com/amsikove-hub/antiskuf-clean)");try{if(conn.getResponseCode()==200){try(InputStream in=conn.getInputStream()){b=BitmapFactory.decodeStream(in);}if(b!=null)try(FileOutputStream out=new FileOutputStream(f)){b.compress(Bitmap.CompressFormat.PNG,100,out);}}}finally{conn.disconnect();}}
 if(b!=null){CACHE.put(key,b);postInvalidate();}else{Bitmap blank=Bitmap.createBitmap(1,1,Bitmap.Config.ARGB_8888);CACHE.put(key,blank);}
 }catch(Exception e){Bitmap blank=Bitmap.createBitmap(1,1,Bitmap.Config.ARGB_8888);CACHE.put(key,blank);}finally{LOADING.remove(key);}});}
}
