package com.antiskuf.app;
final class RunMetrics {
 static int cadence(long steps,long millis){if(steps<=0||millis<2000||millis>30000)return 0;double c=steps*60000.0/millis;return c>=20&&c<=300?(int)Math.round(c):0;}
 static int totalSeconds(int[] times){int sum=0;for(int t:times)if(t>0)sum+=t;return sum;}
 static boolean fresh(long now,long fix,long age){return fix>=0&&now-fix>=-1000&&now-fix<=age;}
 static int averageCadence(long steps,long millis){if(steps<=0||millis<60000)return 0;double v=steps*60000.0/millis;return v>=20&&v<=300?(int)Math.round(v):0;}
 // Bluetooth SIG Heart Rate Measurement (0x2A37). -2 = explicitly lost contact.
 static int decodePulse(byte[] data){
  if(data==null||data.length<2)return -1;
  int flags=data[0]&255;
  boolean wide=(flags&1)!=0;
  if(wide&&data.length<3)return -1;
  if((flags&6)==4)return -2;
  int value=(data[1]&255)+(wide?((data[2]&255)<<8):0);
  return value>=20&&value<=250?value:-1;
 }
 static int pulseZone(int bpm,int max){if(bpm<20||bpm>250||max<100||max>240)return -1;double ratio=(double)bpm/max;return ratio<.5?0:ratio<.6?1:ratio<.7?2:ratio<.8?3:ratio<.9?4:5;}
 static int skiCadence(int cycles){return cycles>=1&&cycles<=150?cycles*2:0;}
}
