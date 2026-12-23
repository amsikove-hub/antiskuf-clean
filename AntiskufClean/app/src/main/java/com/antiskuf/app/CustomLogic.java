package com.antiskuf.app;
final class CustomLogic {
 static boolean valid(int rounds,int rest,int between,int[] values){if(rounds<1||rounds>5||rest<30||rest>300||between<60||between>600||values==null||values.length<2||values.length>6)return false;for(int v:values)if(v<1||v>100)return false;return true;}
 static int[] stats(int[] counts){int best=0,total=0;for(int n:counts){if(n<0||n>300)continue;best=Math.max(best,n);total+=n;}return new int[]{best,total};}
}
