package com.antiskuf.app;
final class RunMetrics {
 static int cadence(long steps,long millis){if(steps<=0||millis<2000||millis>30000)return 0;double c=steps*60000.0/millis;return c>=20&&c<=300?(int)Math.round(c):0;}
 static int totalSeconds(int[] times){int sum=0;for(int t:times)if(t>0)sum+=t;return sum;}
 static boolean fresh(long now,long fix,long age){return fix>=0&&now-fix>=-1000&&now-fix<=age;}
 static int skiCadence(int cycles){return cycles>=1&&cycles<=150?cycles*2:0;}
}
