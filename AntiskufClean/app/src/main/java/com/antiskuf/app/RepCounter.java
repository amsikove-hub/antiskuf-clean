package com.antiskuf.app;
/** Counts only a complete high-low-high sequence, not arbitrary movement. */
final class RepCounter {
 private final double low,high;private int stage,candidate,count;private long since,last=-1;private double filtered=Double.NaN;
 RepCounter(double low,double high){this.low=low;this.high=high;}
 int count(){return count;}
 int stage(){return stage;}
 void lost(){stage=0;candidate=0;last=-1;filtered=Double.NaN;}
 void reset(){count=0;lost();}
 int accept(double angle,long now){
  if(!Double.isFinite(angle)||angle<0||angle>180){lost();return count;}
  if(last>=0&&(now-last>700||now<last))lost();
  last=now;filtered=Double.isNaN(filtered)?angle:filtered*.55+angle*.45;
  int target=filtered>=high?1:filtered<=low?2:0;
  if(target!=candidate){candidate=target;since=now;return count;}
  if(target==0||now-since<140)return count;
  if(stage==0&&target==1)stage=1;
  else if(stage==1&&target==2)stage=2;
  else if(stage==2&&target==1){count++;stage=1;}
  return count;
 }
 static double angle(double ax,double ay,double bx,double by,double cx,double cy){
  double ux=ax-bx,uy=ay-by,vx=cx-bx,vy=cy-by,den=Math.hypot(ux,uy)*Math.hypot(vx,vy);
  return den<1?Double.NaN:Math.toDegrees(Math.acos(Math.max(-1,Math.min(1,(ux*vx+uy*vy)/den))));
 }
}
