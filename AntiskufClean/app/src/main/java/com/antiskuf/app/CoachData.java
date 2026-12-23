package com.antiskuf.app;
final class CoachData {
 static int recovery(int sleep,int fatigue,int soreness,boolean symptom){if(symptom)return 2;if(sleep<6||fatigue>=2||soreness>=2||fatigue+soreness>=2)return 1;return 0;}
 static String recoveryLabel(int state){return state==2?"Отложи тренировку":state==1?"Лучше снизить нагрузку":"Самочувствие отмечено как хорошее";}
 static int target(int max,int[] recent,boolean easy){int cap=Math.max(1,Math.min(max-2,(int)Math.floor(max*.60)));int a=recent[0],b=recent[1];if(a<=0)return Math.max(1,Math.min(cap,(int)Math.floor(max*.45)));return Math.max(1,Math.min(cap,a+(easy&&b>0&&a>=b?1:0)));}
 static boolean lightWeek(int week){return (week+1)%4==0;}
 static int rank(int days){return days>=60?4:days>=30?3:days>=15?2:days>=5?1:0;}
 static int plan(int equipment,int pull,int dip,int push){if(equipment==0)return 6;if(equipment==1)return pull>=5&&push>=5?7:6;if(equipment==2)return pull>=5&&dip>=5&&push>=5?3:4;return 6;}
 static int estimatedSeconds(int stations,int rounds,int rest){return 480+stations*rounds*45+(stations-1)*rounds*rest+(rounds-1)*180;}
 static int rounds(int time,int recovery,int stations,int rest){if(recovery!=0)return 1;int budget=time<=0?900:time==1?1500:2400;int rounds=1;while(rounds<3&&estimatedSeconds(stations,rounds+1,rest)<=budget)rounds++;return rounds;}
 static int rest(int goal,int recovery){return recovery!=0?120:goal==1?120:goal==2?75:90;}
 // Conservative volume flag, not a medical assessment or an injury prediction.
 static boolean reduceToday(int recovery,int latestEffort,long latestAge,long currentMs,long previousMs,int currentCount,int previousCount){
  if(recovery!=0)return true;
  if(latestEffort==3&&latestAge>=0&&latestAge<48L*3600000)return true;
  return previousCount>=2&&currentCount>=2&&previousMs>=30L*60000&&currentMs>previousMs*1.25;
 }
 static int effortTarget(int target,int effort){return effort==3?Math.max(1,(int)Math.floor(target*.75)):target;}
 static int effortRounds(int rounds,int effort){return effort==3?1:rounds;}
}
