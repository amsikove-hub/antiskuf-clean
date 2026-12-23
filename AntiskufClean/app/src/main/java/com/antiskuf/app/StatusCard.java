package com.antiskuf.app;
import android.graphics.*;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import java.util.List;
final class StatusCard {
 private static final int W=1080,H=1920, WHITE=0xfff7f6ff, YELLOW=0xffede44d, BLUE=0xff34b9ff;
 static Bitmap render(Bitmap photo,String title,List<String> metrics,String caption,String author,String date){
  Bitmap out=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(out);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  p.setShader(new LinearGradient(0,0,W,H,new int[]{0xff0b0b16,0xff172049,0xff28183d},null,Shader.TileMode.CLAMP));c.drawRect(0,0,W,H,p);p.setShader(null);
  p.setColor(BLUE);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(4);c.drawRoundRect(26,26,W-26,H-26,32,32,p);p.setStyle(Paint.Style.FILL);
  block(c,"♛ АНТИСКУФ",72,54,936,100,66,YELLOW,true);
  block(c,"ПОСЛЕ 40 ЖИЗНЬ ТОЛЬКО НАЧИНАЕТСЯ",72,150,936,62,28,BLUE,true);
  if(photo!=null&&photo.getWidth()>0&&photo.getHeight()>0){float scale=Math.min(936f/photo.getWidth(),710f/photo.getHeight());float w=photo.getWidth()*scale,h=photo.getHeight()*scale;c.drawBitmap(photo,null,new RectF((W-w)/2,230+(710-h)/2,(W+w)/2,230+(710+h)/2),p);}
  else block(c,"ДВИЖЕНИЕ • ХАРАКТЕР • СИЛА",72,350,936,350,64,BLUE,true);
  p.setColor(YELLOW);c.drawRect(72,960,1008,964,p);
  block(c,title,72,982,936,122,54,WHITE,true);
  if(!metrics.isEmpty()){block(c,String.join("\n",metrics),72,1110,936,320,44,BLUE,true);block(c,caption,72,1440,936,225,46,WHITE,true);}
  else block(c,caption,72,1120,936,520,66,WHITE,true);
  block(c,author,72,1690,936,104,28,YELLOW,false);
  block(c,date+"  •  АНТИСКУФ",72,1810,936,58,29,BLUE,true);return out;
 }
 private static void block(Canvas c,String s,int x,int y,int width,int maxHeight,int size,int color,boolean bold){
  TextPaint p=new TextPaint(Paint.ANTI_ALIAS_FLAG);p.setColor(color);p.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));StaticLayout layout=null;
  for(int n=size;n>=18;n-=2){p.setTextSize(n);layout=StaticLayout.Builder.obtain(s,0,s.length(),p,width).setAlignment(Layout.Alignment.ALIGN_CENTER).setIncludePad(false).build();if(layout.getHeight()<=maxHeight)break;}
  if(layout==null)return;c.save();c.clipRect(x,y,x+width,y+maxHeight);c.translate(x,y+Math.max(0,(maxHeight-layout.getHeight())/2f));layout.draw(c);c.restore();
 }
}
