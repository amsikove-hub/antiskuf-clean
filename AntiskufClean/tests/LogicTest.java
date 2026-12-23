package com.antiskuf.app;
final class LogicTest {
 static int checks=0;
 static void check(boolean b,String s){checks++;if(!b)throw new AssertionError(s);}
 static void near(double a,double b){check(Math.abs(a-b)<1e-6,"expected "+b+" actual "+a);}
 public static void main(String[] args){
  for(int stations=1;stations<=8;stations++)for(int rounds=1;rounds<=5;rounds++)for(boolean circuit:new boolean[]{false,true}){
   int e=0,s=0;for(int i=0;i<stations*rounds;i++){check(e==(circuit?i%stations:i/rounds),"exercise");check(s==(circuit?i/stations:i%rounds),"round");WorkoutLogic.Next n=WorkoutLogic.advance(e,s,stations,rounds,circuit,75,150);check(n.finished==(i==stations*rounds-1),"finish");if(!n.finished)check(n.rest==(circuit&&(i+1)%stations==0?150:75),"rest");e=n.exercise;s=n.set;}
  }
  check(WorkoutLogic.pace(344).equals("5:44"),"pace");check(WorkoutLogic.pace(Double.NaN).equals("—"),"missing pace");check(WorkoutLogic.pace(0).equals("—"),"zero pace");check(WorkoutLogic.pace(3599.7).equals("60:00"),"rounding");
  check(WorkoutLogic.validPoint(55.7,37.6),"point");check(!WorkoutLogic.validPoint(Double.NaN,1),"nan");check(!WorkoutLogic.validPoint(91,0),"latitude");check(!WorkoutLogic.validPoint(0,181),"longitude");
  near(WorkoutLogic.numberOr("1.25",0),1.25);near(WorkoutLogic.numberOr("NaN",7),7);near(WorkoutLogic.numberOr("bad",7),7);
  for(NutritionData.Food f:NutritionData.FOODS){check(f.n.length==4,"food");for(double v:f.n)check(Double.isFinite(v)&&v>=0,"food value");}
  for(NutritionData.Recipe r:NutritionData.RECIPES){check(r.ids.length==r.grams.length&&r.weight()>0,"recipe");double[] sum=new double[4];for(int i=0;i<r.ids.length;i++){check(r.ids[i]>=0&&r.ids[i]<NutritionData.FOODS.length&&r.grams[i]>0,"ingredient");for(int k=0;k<4;k++)sum[k]+=NutritionData.FOODS[r.ids[i]].n[k]*r.grams[i]/100.;}for(int k=0;k<4;k++){near(r.totals()[k],sum[k]);near(NutritionData.scale(r.totals(),0.5)[k],sum[k]/2);}}
  for(int age=20;age<80;age++)for(int sex=0;sex<2;sex++){double[] a=FitnessData.reference(age,sex);check(a!=null&&a[0]<a[1]&&a[1]<a[2],"reference");}
  check(FitnessData.reference(19,0)==null&&FitnessData.reference(80,0)==null,"age limits");near(FitnessData.rockport(42,0,80,15,130),132.853-0.0769*80*2.20462262-0.3877*42+6.315-3.2649*15-0.1565*130);
  check(CoachData.recovery(8,0,0,false)==0,"recovery good");check(CoachData.recovery(4,0,0,false)==1,"sleep");check(CoachData.recovery(8,0,0,true)==2,"symptoms");
  check(CoachData.target(15,new int[]{0,0},true)==6,"initial target");check(CoachData.target(15,new int[]{8,8},true)==9,"confirmed progression");check(CoachData.target(15,new int[]{8,8},false)==8,"no progression");check(CoachData.target(15,new int[]{12,12},true)==9,"cap");
  for(int i=0;i<12;i++)check(CoachData.lightWeek(i)==(i==3||i==7||i==11),"recovery week");
  check(CoachData.rank(0)==0&&CoachData.rank(5)==1&&CoachData.rank(15)==2&&CoachData.rank(30)==3&&CoachData.rank(60)==4,"ranks");
  LapData laps=new LapData();laps.anchor(0,0);laps.update(800,240000);laps.update(1200,360000);check(laps.times.size()==1&&laps.times.get(0)==300000,"first km");laps.update(2200,660000);check(laps.times.size()==2&&laps.times.get(1)==600000,"second km");laps.anchor(2200,700000);laps.update(3200,1000000);check(laps.times.get(2)==940000,"resumed km");laps.reset();check(laps.times.isEmpty(),"lap reset");
  check(BackupRules.accept("history","[]"),"backup history");check(BackupRules.accept("water_2026-12-23",250),"backup water");check(!BackupRules.accept("water_2026-12-23","250"),"wrong type");check(!BackupRules.accept("default_rest",0),"bad rest");check(!BackupRules.accept("home","content://photo"),"skip photo reference");check(BackupRules.accept("recovery_2026-12-23_symptom",false),"recovery");check(!BackupRules.accept("profile_sex",3),"bad profile");
  check(CoachData.plan(0,20,20,20)==6,"home regardless of strength");check(CoachData.plan(1,10,0,10)==7,"bar only");check(CoachData.plan(1,0,0,10)==6,"bar unknown");check(CoachData.plan(2,10,10,10)==3,"full park");check(CoachData.plan(2,0,0,0)==4,"beginner park");
  check(CoachData.rounds(0,0,4,90)==1&&CoachData.rounds(2,1,4,90)==1&&CoachData.rounds(2,-1,4,90)==1,"duration and recovery");check(CoachData.rounds(1,0,4,75)==2&&CoachData.rounds(2,0,4,90)==3,"time budget");check(CoachData.estimatedSeconds(4,2,90)==1560,"estimate");check(CoachData.rest(1,0)==120&&CoachData.rest(0,0)==90&&CoachData.rest(2,0)==75,"rest");check(BackupRules.accept("coach_equipment",2)&&!BackupRules.accept("coach_equipment",4),"backup coach");
  FrameTiming ft=FrameTiming.parse("1000","0,100,350,800",4);check(ft.index(0)==0&&ft.index(99)==0&&ft.index(100)==1&&ft.index(999)==3&&ft.index(1000)==0,"variable frame durations");check(ft.delay(101)==249&&ft.delay(999)==1,"next frame delay");check(ft.step(0,-1)==3&&ft.step(3,1)==0,"frame stepping");boolean invalid=false;try{FrameTiming.parse("1000","0,100,100,800",4);}catch(IllegalArgumentException ex){invalid=true;}check(invalid,"bad timestamps");
  check(CoachData.effortTarget(12,3)==9&&CoachData.effortTarget(1,3)==1&&CoachData.effortTarget(12,2)==12&&CoachData.effortRounds(3,3)==1,"heavy session adjustment");
  System.out.println("PASS: "+checks+" assertions");
 }
}
