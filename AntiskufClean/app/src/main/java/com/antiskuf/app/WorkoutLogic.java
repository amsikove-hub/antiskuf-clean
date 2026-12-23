package com.antiskuf.app;
import java.util.Locale;
final class WorkoutLogic {
 static final class Next {final int exercise,set,rest;final boolean finished;Next(int e,int s,int r,boolean f){exercise=e;set=s;rest=r;finished=f;}}
 static Next advance(int exercise,int set,int exercises,int sets,boolean circuit,int rest,int between){
  if(exercises<1||sets<1||exercise<0||exercise>=exercises||set<0||set>=sets)throw new IllegalArgumentException();
  if(circuit){exercise++;if(exercise>=exercises){exercise=0;set++;rest=between;}return new Next(exercise,set,rest,set>=sets);}
  set++;if(set>=sets){set=0;exercise++;}return new Next(exercise,set,rest,exercise>=exercises);
 }
 static double numberOr(String s,double fallback){try{double d=Double.parseDouble(s);return Double.isFinite(d)?d:fallback;}catch(Exception e){return fallback;}}
 static boolean validPoint(double lat,double lon){return Double.isFinite(lat)&&Double.isFinite(lon)&&lat>=-90&&lat<=90&&lon>=-180&&lon<=180;}
 static String pace(double sec){if(!Double.isFinite(sec)||sec<30||sec>3600)return "—";long n=Math.round(sec);return String.format(Locale.ROOT,"%d:%02d",n/60,n%60);}
}
