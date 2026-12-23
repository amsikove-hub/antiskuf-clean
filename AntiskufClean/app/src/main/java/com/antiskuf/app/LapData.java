package com.antiskuf.app;
import java.util.ArrayList;
final class LapData {
 final ArrayList<Long> times=new ArrayList<>();private double previous=0;private long time=0;private int next=1;private boolean enabled=true;
 void reset(){times.clear();previous=0;time=0;next=1;enabled=true;}
 void anchor(double distance,long elapsed){previous=distance;time=Math.max(time,elapsed);}
 void resume(double distance){next=times.size()+1;if(distance>=next*1000.0)enabled=false;previous=distance;}
 void update(double distance,long elapsed){if(!Double.isFinite(distance)||distance<previous||elapsed<time)return;if(enabled&&distance>previous){while(next<=1000&&distance>=next*1000.0){double portion=(next*1000.0-previous)/(distance-previous);long crossing=time+Math.round((elapsed-time)*Math.max(0,Math.min(1,portion)));if(crossing<=0||(!times.isEmpty()&&crossing<=times.get(times.size()-1))){enabled=false;break;}times.add(crossing);next++;}}previous=distance;time=elapsed;}
}
