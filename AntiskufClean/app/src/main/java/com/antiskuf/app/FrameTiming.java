package com.antiskuf.app;
final class FrameTiming {
 final long duration;final long[] starts;
 FrameTiming(long duration,long[] starts){if(duration<=0||starts==null||starts.length<1||starts[0]!=0||starts[starts.length-1]>=duration)throw new IllegalArgumentException();for(int i=1;i<starts.length;i++)if(starts[i]<=starts[i-1])throw new IllegalArgumentException();this.duration=duration;this.starts=starts.clone();}
 static FrameTiming parse(String duration,String offsets,int count){String[] values=offsets.split(",");if(values.length!=count)throw new IllegalArgumentException();long[] a=new long[count];for(int i=0;i<count;i++)a[i]=Long.parseLong(values[i]);return new FrameTiming(Long.parseLong(duration),a);}
 static FrameTiming uniform(int count,int step){long[] a=new long[count];for(int i=0;i<count;i++)a[i]=(long)i*step;return new FrameTiming((long)count*step,a);}
 long phase(long t){return Math.floorMod(t,duration);}
 int index(long t){long p=phase(t);int i=java.util.Arrays.binarySearch(starts,p);return i>=0?i:-i-2;}
 long delay(long t){long p=phase(t);int i=index(t);return (i+1<starts.length?starts[i+1]:duration)-p;}
 int step(int i,int delta){return Math.floorMod(i+delta,starts.length);}
}
