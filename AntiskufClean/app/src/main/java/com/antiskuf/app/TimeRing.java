package com.antiskuf.app;
import android.content.Context;
import android.graphics.*;
import android.view.View;
final class TimeRing extends View {
 private final Paint p=new Paint(3);private final String title;private String time="00:00:00",status="ГОТОВ";private float progress=0;private boolean active;
 TimeRing(Context c,String title){super(c);this.title=title;}
 void setTime(String t,float f,String s,boolean a){time=t;progress=Math.max(0,Math.min(1,f));status=s;active=a;setContentDescription(title+", "+time+", "+status);invalidate();}
 @Override protected void onDraw(Canvas c){super.onDraw(c);float cx=getWidth()/2f,cy=getHeight()/2f,r=Math.min(cx,cy)*.83f;float stroke=Math.max(6,r*.082f);
 p.setColor(0xff14182a);p.setStyle(Paint.Style.FILL);c.drawCircle(cx,cy,r+stroke*.5f,p);
 p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(stroke);p.setStrokeCap(Paint.Cap.ROUND);p.setColor(0xff35405e);c.drawCircle(cx,cy,r,p);
 if(progress>0){p.setShader(new SweepGradient(cx,cy,new int[]{0xff35caff,0xff8167ff,0xffff43df,0xffffdf49,0xff35caff},null));c.drawArc(cx-r,cy-r,cx+r,cy+r,-90,360*progress,false,p);p.setShader(null);}
 p.setStrokeWidth(1.5f);p.setColor(0xff43506a);c.drawCircle(cx,cy,r*.83f,p);p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));p.setTextSize(r*.12f);p.setColor(0xffaeb9d8);c.drawText(title,cx,cy-r*.39f,p);
 p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));p.setColor(0xffffe267);p.setTextSize(r*.39f);c.drawText(time,cx,cy+r*.09f,p);
 p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));p.setTextSize(r*.115f);p.setColor(active?0xff5fe6cf:0xffa9b5cf);c.drawText(status,cx,cy+r*.39f,p);
 }
}