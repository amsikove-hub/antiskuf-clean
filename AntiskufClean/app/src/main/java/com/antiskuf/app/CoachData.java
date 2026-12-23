package com.antiskuf.app;
final class CoachData {
 static int recovery(int sleep,int fatigue,int soreness,boolean symptom){if(symptom)return 2;if(sleep<6||fatigue>=2||soreness>=2||fatigue+soreness>=2)return 1;return 0;}
 static String recoveryLabel(int state){return state==2?"Отложи тренировку":state==1?"Лучше снизить нагрузку":"Самочувствие отмечено как хорошее";}
 static int target(int max,int[] recent,boolean easy){int cap=Math.max(1,Math.min(max-2,(int)Math.floor(max*.60)));int a=recent[0],b=recent[1];if(a<=0)return Math.max(1,Math.min(cap,(int)Math.floor(max*.45)));return Math.max(1,Math.min(cap,a+(easy&&b>0&&a>=b?1:0)));}
 static boolean lightWeek(int week){return (week+1)%4==0;}
 static int rank(int days){return days>=60?4:days>=30?3:days>=15?2:days>=5?1:0;}
}
