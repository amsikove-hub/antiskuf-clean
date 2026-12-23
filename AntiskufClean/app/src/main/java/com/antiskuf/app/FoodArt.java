package com.antiskuf.app;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.Random;
/** Offline, original vector-style food illustrations, not photographs. */
final class FoodArt extends View {
    private final Paint p=new Paint(3);private final String kind;
    FoodArt(Context c,String kind){super(c);this.kind=kind;setContentDescription("Иллюстрация блюда");}
    private void oval(Canvas c,float x,float y,float w,float h,int color){p.setColor(color);c.drawOval(x,y,x+w,y+h,p);}
    private void round(Canvas c,float x,float y,float w,float h,float r,int color){p.setColor(color);c.drawRoundRect(x,y,x+w,y+h,r,r,p);}
    private void line(Canvas c,float x,float y,float x2,float y2,int color,float width){p.setColor(color);p.setStrokeWidth(width);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x,y,x2,y2,p);}
    private void tomato(Canvas c,float x,float y){oval(c,x,y,30,25,0xffa62942);oval(c,x+2,y+1,26,20,0xffeb625a);oval(c,x+9,y+5,11,13,0xfff7a08a);line(c,x+13,y+2,x+18,y-3,0xff528b6e,3);}
    private void greens(Canvas c,float x,float y){for(int i=0;i<7;i++){float a=i*.91f;oval(c,x+(float)Math.cos(a)*15,y+(float)Math.sin(a)*13,25,22,0xff22594b);oval(c,x+2+(float)Math.cos(a)*15,y+(float)Math.sin(a)*13,19,17,0xff65b891);}}
    private void grains(Canvas c,float x,float y,int col){Random r=new Random(4);for(int i=0;i<70;i++){float a=r.nextFloat()*6.28f,rr=(float)Math.sqrt(r.nextFloat());oval(c,x+(float)Math.cos(a)*45*rr,y+(float)Math.sin(a)*36*rr,9,4,col);}}
    private void egg(Canvas c,float x,float y){oval(c,x,y,69,52,0xffdacdbb);oval(c,x+2,y+1,65,48,0xfffff5df);oval(c,x+22,y+11,29,29,0xfff7c745);oval(c,x+26,y+15,12,9,0xffffe58d);}
    @Override protected void onDraw(Canvas c){super.onDraw(c);float scale=Math.min(getWidth()/320f,getHeight()/180f);p.setShader(new LinearGradient(0,0,getWidth(),getHeight(),0xff252046,0xff101b38,Shader.TileMode.CLAMP));c.drawRect(0,0,getWidth(),getHeight(),p);p.setShader(null);c.save();c.translate((getWidth()-320*scale)/2,(getHeight()-180*scale)/2);c.scale(scale,scale);
        oval(c,29,11,262,166,0xff090e20);oval(c,34,7,252,164,0xff4e6792);oval(c,42,13,236,152,0xffd7e1e4);oval(c,54,23,212,132,0xfff0efdf);
        if(kind.equals("eggs")||kind.equals("sandwich")){round(c,78,44,98,91,14,0xffa96b49);round(c,84,49,86,80,10,0xffe7bc7e);for(int i=0;i<5;i++)oval(c,89+i*11,58+i*4,40,18,0xff8ab29a);if(kind.equals("eggs")){egg(c,128,31);egg(c,116,83);}else{for(int i=0;i<6;i++)round(c,120+i*6,56+i*7,36,9,4,0xffd4a78a);}tomato(c,207,76);tomato(c,191,107);}
        else if(kind.equals("oats")||kind.equals("yogurt")){oval(c,79,33,161,118,0xff52668e);oval(c,87,37,145,108,0xffdcd7bd);grains(c,157,87,kind.equals("oats")?0xffbd9d71:0xfff9efe1);for(int i=0;i<7;i++){oval(c,108+i*13,58+(i%3)*12,17,18,0xff56316d);oval(c,111+i*13,57+(i%3)*12,9,8,0xff9874a5);}for(int i=0;i<5;i++){oval(c,112+i*16,105-i*2,23,20,0xfff3d999);oval(c,119+i*16,112-i*2,7,6,0xffbd985c);}}
        else if(kind.equals("salad")){greens(c,113,64);greens(c,163,83);greens(c,190,55);tomato(c,87,105);tomato(c,194,110);egg(c,126,36);for(int i=0;i<6;i++)round(c,117+i*14,109-(i%3)*13,24,12,4,0xffc29480);}
        else{boolean fish=kind.equals("salmon")||kind.equals("fish");int meat=kind.equals("salmon")?0xffed987d:kind.equals("fish")?0xffe9d9c1:kind.equals("beef")?0xff9e604b:0xffd5a26b;
            if(kind.equals("shrimp")){for(int i=0;i<7;i++){float x=81+i*14,y=64+(i%2)*27;oval(c,x,y,35,26,0xffee8e77);oval(c,x+8,y+5,18,15,0xffeee2cd);}}else{c.save();c.rotate(-13,123,86);round(c,72,43,111,82,22,0xff986349);round(c,75,40,108,78,20,meat);for(int i=0;i<5;i++)line(c,90+i*18,47,100+i*18,108,fish?0xfff7c5a8:0xff87513e,3);c.restore();}
            grains(c,212,66,kind.equals("chicken")?0xffd0ad83:0xffe8d4b0);greens(c,194,112);tomato(c,126,120);}
        c.restore();
    }
}
