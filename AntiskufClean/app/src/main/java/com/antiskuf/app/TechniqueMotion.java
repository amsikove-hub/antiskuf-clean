package com.antiskuf.app;
import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;

/** Offline vector demonstration. Equipment is drawn independently of the athlete.
 * Illustrative motion, not a medical or individualized assessment. */
final class TechniqueMotion extends View {
 private final String id;
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private boolean playing=true,slow=false;
 private double phase=0;
 private long last=0;
 private static final int SKY=0xff41ccff, SKIN=0xffe6b28d, SHADE=0xffb77d63, CLOTH=0xff4a4b86, ACTIVE=0xfff3c64c, STEEL=0xff768ba9;
 private static final float FLOOR=246;
 TechniqueMotion(Context c,String id){super(c);this.id=id;setContentDescription("Плавная учебная схема упражнения");}
 void toggle(){playing=!playing;last=0;invalidate();}
 void speed(){slow=!slow;last=0;invalidate();}
 void seek(int n){playing=false;phase=Math.max(0,Math.min(100,n))/100.0;last=0;invalidate();}
 void step(int n){playing=false;phase=(phase+n/60.0+1)%1;last=0;invalidate();}
 private static final class V {final float x,y;V(float x,float y){this.x=x;this.y=y;}}
 private V v(float x,float y){return new V(x,y);}
 private V add(V a,float x,float y){return v(a.x+x,a.y+y);}
 private V mix(V a,V b,float t){return v(a.x+(b.x-a.x)*t,a.y+(b.y-a.y)*t);}
 private V polar(V a,float len,float angle){return add(a,(float)Math.cos(angle)*len,(float)Math.sin(angle)*len);}
 private V joint(V a,V b,float upper,float lower,int sign){
  float dx=b.x-a.x,dy=b.y-a.y,d=(float)Math.hypot(dx,dy);
  if(d<.01f)return add(a,0,upper);
  float q=Math.max(Math.abs(upper-lower)+.01f,Math.min(upper+lower-.01f,d));
  float u=(upper*upper-lower*lower+q*q)/(2*q),h=(float)Math.sqrt(Math.max(0,upper*upper-u*u));
  return v(a.x+dx/d*u-sign*dy/d*h,a.y+dy/d*u+sign*dx/d*h);
 }
 private void line(Canvas c,V a,V b,int color,float width){p.setColor(color);p.setStrokeWidth(width);p.setStrokeCap(Paint.Cap.ROUND);p.setStyle(Paint.Style.STROKE);c.drawLine(a.x,a.y,b.x,b.y,p);p.setStyle(Paint.Style.FILL);}
 private void disk(Canvas c,V a,float r,int color){p.setColor(color);c.drawCircle(a.x,a.y,r,p);}
 private void rect(Canvas c,float x,float y,float w,float h,int color){p.setColor(color);c.drawRoundRect(x,y,x+w,y+h,3,3,p);}
 private void limb(Canvas c,V a,V b,V d,boolean back,int upper){int skin=back?SHADE:SKIN;line(c,a,b,back?SHADE:upper,14);line(c,b,d,skin,11);disk(c,b,6,skin);disk(c,d,5,skin);}
 private void leg(Canvas c,V a,V knee,V foot,boolean back){limb(c,a,knee,foot,back,CLOTH);line(c,foot,add(foot,11,0),0xffd8e6fa,8);}
 private void torso(Canvas c,V s,V h,V head){line(c,s,h,CLOTH,28);line(c,s,mix(s,h,.75f),SKIN,26);line(c,s,mix(s,h,.72f),ACTIVE,7);disk(c,s,10,SKIN);disk(c,head,13,SKIN);line(c,add(head,-7,-9),add(head,6,-10),0xff463d4b,5);}
 private void person(Canvas c,V s,V h,V head,V e1,V hand1,V e2,V hand2,V k1,V f1,V k2,V f2){
  leg(c,add(h,3,1),k2,f2,true);limb(c,add(s,3,2),e2,hand2,true,ACTIVE);
  torso(c,s,h,head);leg(c,h,k1,f1,false);limb(c,s,e1,hand1,false,ACTIVE);
 }
 private void equip(Canvas c,float x1,float y1,float x2,float y2){line(c,v(x1,y1),v(x2,y2),STEEL,6);line(c,v(x1,y1-1),v(x2,y2-1),SKY,2);}
 private void bench(Canvas c,float x,float y,float w){rect(c,x,y,w,8,STEEL);equip(c,x+8,y+8,x+8,FLOOR);equip(c,x+w-8,y+8,x+w-8,FLOOR);}
 private void arm(Canvas c,V s,V hand,int sign){limb(c,s,joint(s,hand,40,39,sign),hand,false,ACTIVE);}
 private boolean one(String... ids){for(String x:ids)if(id.equals(x))return true;return false;}
 private void push(Canvas c,float t){
  boolean wall=one("wallpush"),incline=one("inclinepush","australian"),decline=one("declinepush"),knees=one("kneepush"),plank=one("plank","shouldertap"),pike=one("pikepush");
  if(wall){
   equip(c,66,34,66,FLOOR);V foot=v(257,FLOOR-5),hand=v(72,113);
   float ang=(float)Math.toRadians(222-15*t);V s=polar(foot,152,ang),h=mix(s,foot,.47f),head=polar(s,19,ang);
   person(c,s,h,head,joint(s,hand,44,43,-1),hand,joint(add(s,3,2),add(hand,5,6),44,43,-1),add(hand,5,6),mix(h,foot,.53f),foot,mix(h,add(foot,7,-4),.53f),add(foot,7,-4));return;
  }
  float fy=decline?188:FLOOR-5,hy=incline?179:FLOOR-5;float fx=incline?277:302;
  if(incline)bench(c,66,184,75);if(decline)bench(c,277,193,65);
  V foot=v(fx,fy),hand=v(incline?117:101,hy);
  float sy=hy-78+37*t;if(plank)sy=hy-59;if(pike)sy=hy-63+30*t;
  float length=knees?140:195;float dy=sy-fy;
  float sx=fx-(float)Math.sqrt(Math.max(0,length*length-dy*dy));
  if(knees){foot=v(248,FLOOR-8);sx=foot.x-(float)Math.sqrt(Math.max(0,length*length-dy*dy));}
  V s=v(sx,sy),h=mix(s,foot,.47f);
  if(pike)h=add(h,0,-39);V head=add(s,-20,-4);
  V k=mix(h,foot,.53f),f=foot;
  if(knees){k=foot;f=add(foot,34,-8);}
  V farHand=add(hand,6,-4),nearHand=hand;
  if(one("shouldertap"))nearHand=mix(hand,add(s,8,7),t);
  if(plank&&!one("shouldertap")){nearHand=add(hand,-20,0);farHand=add(nearHand,6,-4);}
  person(c,s,h,head,joint(s,nearHand,43,43,1),nearHand,joint(add(s,3,2),farHand,43,43,1),farHand,k,f,add(k,5,-4),add(f,5,-4));
  if(incline&&one("australian")){ /* distinct inverted row is drawn by pull() instead */ }
 }
 private void pull(Canvas c,float t){
  if(one("australian")){
   equip(c,40,110,142,110);equip(c,40,110,40,FLOOR);equip(c,142,110,142,FLOOR);
   V hand=v(109,110),foot=v(305,FLOOR-5),s=v(137-20*t,180-48*t),h=mix(s,foot,.45f);
   person(c,s,h,add(s,-15,-12),joint(s,hand,43,43,1),hand,joint(add(s,4,0),add(hand,6,-3),43,43,1),add(hand,6,-3),mix(h,foot,.5f),foot,add(mix(h,foot,.5f),4,-3),add(foot,4,-3));return;
  }
  equip(c,38,28,322,28);equip(c,38,28,38,FLOOR);equip(c,322,28,322,FLOOR);
  float grip=one("wide","archer")?73:one("narrow","chin")?29:48;
  if(one("scapular"))t*=.18f;if(one("negative"))t=1-t;
  float x=180+(one("archer")?15*t:0),y=(grip>60?90:106)-(grip>60?29:45)*t;
  V s=v(x,y),h=add(s,0,58),head=add(s,0,-21);
  V left=add(s,-15,0),right=add(s,15,0),l=v(180-grip,28),r=v(180+grip,28);
  leg(c,add(h,-8,0),add(h,-10,35),add(h,-10,72),true);leg(c,add(h,8,0),add(h,10,35),add(h,10,72),false);
  torso(c,s,h,head);limb(c,left,joint(left,l,43,43,-1),l,false,ACTIVE);limb(c,right,joint(right,r,43,43,1),r,false,ACTIVE);
  if(one("weightedpull"))rect(c,x-12,h.y+16,24,18,STEEL);
  if(one("assistedpull")){line(c,l,add(h,-8,44),0xffa77fff,3);line(c,r,add(h,8,44),0xffa77fff,3);}
 }
 private void dip(Canvas c,float t){
  equip(c,83,130,138,130);equip(c,222,130,277,130);equip(c,100,130,100,FLOOR);equip(c,260,130,260,FLOOR);
  float y=48+36*t;boolean raise=one("kneeraise","legraise","lsit");if(raise)y=49;if(one("lsit"))t=1;
  V s=v(180,y),h=add(s,0,57);V l=v(116,130),r=v(244,130);
  V k1=raise?add(h,-12+26*t,36-44*t):add(h,-12,37),k2=add(k1,23,0);
  V f1=raise?add(k1,one("kneeraise")?-9:33,one("kneeraise")?32:8):add(k1,0,36),f2=add(f1,23,0);
  leg(c,add(h,-8,0),k1,f1,true);leg(c,add(h,8,0),k2,f2,false);torso(c,s,h,add(s,0,-21));
  V sl=add(s,-16,0),sr=add(s,16,0);
  limb(c,sl,joint(sl,l,49,49,1),l,false,ACTIVE);limb(c,sr,joint(sr,r,49,49,-1),r,false,ACTIVE);
  if(one("dipweight"))rect(c,168,h.y+19,24,17,STEEL);
  if(one("dipband"))line(c,l,r,0xffac8dff,3);
 }
 private void squat(Canvas c,float t){
  if(one("chair"))bench(c,92,190,57);
  V foot=v(208,FLOOR-6),h=v(185-27*t,143+45*t),s=polar(h,57,(float)(-Math.PI/2+.5*t));
  if(one("calfraise","gymcalf")){h=v(205,143-15*t);s=add(h,0,-57);foot=v(208,FLOOR-6-12*t);}
  if(one("gymrdl")){h=v(184-24*t,143+9*t);s=polar(h,57,(float)(-Math.PI/2+1.12*t));}
  V k=joint(h,foot,54,54,-1),hand=add(s,45,8);
  if(one("gymgoblet"))hand=add(s,21,24);
  if(one("gymrdl"))hand=add(s,5,72);
  person(c,s,h,add(s,4,-21),joint(s,hand,34,34,-1),hand,joint(add(s,4,0),add(hand,5,-3),34,34,-1),add(hand,5,-3),k,foot,add(k,-13,0),add(foot,-13,0));
  if(one("gymgoblet","gymrdl"))rect(c,hand.x-9,hand.y-8,20,16,STEEL);
 }
 private void lunge(Canvas c,float t){
  V f=v(235,FLOOR-6),rear=v(148-32*t,FLOOR-6),h=v(195-13*t,141+31*t),s=add(h,0,-58),hand=add(s,15,47);
  person(c,s,h,add(s,0,-21),joint(s,hand,35,35,1),hand,joint(add(s,-4,0),add(hand,-8,0),35,35,1),add(hand,-8,0),joint(h,f,55,55,-1),f,joint(h,rear,55,55,1),rear);
 }
 private void bridge(Canvas c,float t){
  V s=v(93,220),h=v(155,215-44*t),foot=v(247,FLOOR-5),k=joint(h,foot,53,53,-1);
  person(c,s,h,v(68,217),v(117,237),v(146,240),v(112,232),v(140,236),k,foot,add(k,6,-4),add(foot,6,-4));
 }
 private void skiFront(Canvas c,double phase){
  double a=phase*2*Math.PI;float wave=(float)Math.sin(a),q=(float)(.5-.5*Math.cos(a));
  boolean brake=one("ski_brake"),herring=one("ski_herringbone"),single=one("ski_one"),poles=one("ski_poles"),step=one("ski_step");
  float width=brake?42+15*q:poles?25:38+9*q;
  float shift=single?23:brake||poles?0:15*wave;
  V h=v(180+shift,145+10*q),s=add(h,0,-58),head=add(s,0,-21);
  V fl=v(180-width,FLOOR-9),fr=v(180+width,FLOOR-9);
  if(single)fr=add(fr,-12,-30);
  if(step){fl=add(fl,0,-16*Math.max(0,wave));fr=add(fr,0,-16*Math.max(0,-wave));}
  float angle=brake?-.35f-.2f*q:herring?.56f:step?.25f*wave:single?0:.28f;
  for(int side:new int[]{-1,1}){
    V f=side<0?fl:fr;float skew=side*angle;
    V front=polar(f,47,-1.57f+skew),rear=polar(f,36,1.57f+skew);
    line(c,rear,front,side<0?0xff527baf:SKY,7);
    disk(c,front,3,SKY);
  }
  V hl=add(h,-9,0),hr=add(h,9,0),kl=joint(hl,fl,51,51,-1),kr=joint(hr,fr,51,51,1);
  V sl=add(s,-14,0),sr=add(s,14,0);
  V handL=add(sl,-26,22+26*(poles?q:Math.max(0,wave))),handR=add(sr,26,22+26*(poles?q:Math.max(0,-wave)));
  if(!one("ski_legs","ski_one")){
    line(c,handL,polar(handL,104,1.77f+.12f*wave),STEEL,3);
    line(c,handR,polar(handR,104,1.37f+.12f*wave),STEEL,3);
  }
  leg(c,hl,kl,fl,true);leg(c,hr,kr,fr,false);torso(c,s,h,head);
  limb(c,sl,joint(sl,handL,37,35,1),handL,false,ACTIVE);limb(c,sr,joint(sr,handR,37,35,-1),handR,false,ACTIVE);
 }
 private void gait(Canvas c,double phase){
  boolean ski=one("ski","skate","ski_balance","ski_poles","ski_warmup","ski_brake","ski_herringbone","ski_step","ski_one","ski_legs","ski_diagonal");
  boolean cycle=one("bike"),swim=one("swim"),snow=one("snow"),box=one("box"),staticBalance=one("run_balance"),armsOnly=one("run_arms");
  float a=(float)(phase*2*Math.PI),wave=(float)Math.sin(a),opp=(float)Math.sin(a+(float)Math.PI);
  if(one("ski_brake","ski_herringbone","ski_step","ski_one","ski_legs","ski_poles","skate")){skiFront(c,phase);return;}
  if(swim){for(int i=0;i<5;i++)line(c,v(30,170+i*15),v(330,170+i*15),0xff235c8c,2);
   V s=v(113,131),h=v(187,143),head=v(93,127);V e=polar(s,35,a),hand=polar(e,33,a+.35f),e2=polar(s,35,a+(float)Math.PI),hand2=polar(e2,33,a+(float)Math.PI+.35f);
   V k=polar(h,43,wave*.20f),k2=polar(h,43,opp*.20f);person(c,s,h,head,e,hand,e2,hand2,k,polar(k,40,opp*.27f),k2,polar(k2,40,wave*.27f));return;
  }
  if(cycle){disk(c,v(87,211),35,STEEL);disk(c,v(274,211),35,STEEL);disk(c,v(87,211),28,0xff121c34);disk(c,v(274,211),28,0xff121c34);equip(c,87,211,182,211);equip(c,182,211,274,211);equip(c,182,211,163,135);equip(c,163,135,245,145);equip(c,245,145,274,211);
   V h=v(163,128),s=v(215,91),hand=v(245,141),f=polar(v(182,211),25,a),f2=polar(v(182,211),25,a+(float)Math.PI);
   person(c,s,h,add(s,15,-18),joint(s,hand,36,35,1),hand,joint(add(s,4,0),add(hand,5,1),36,35,1),add(hand,5,1),joint(h,f,48,48,-1),f,joint(h,f2,48,48,-1),f2);return;
  }
  float stride=one("walk","recovery","run_march")?.38f:one("quickfeet","ankling")?.23f:.72f;
  if(ski)stride=.48f;if(staticBalance||armsOnly||snow||box)stride=.12f;
  V h=v(180,140-(float)Math.abs(Math.sin(a))*5),s=add(h,ski?15:7,-57),head=add(s,4,-20);
  V k=polar(h,50,(float)Math.PI/2+stride*wave),k2=polar(h,50,(float)Math.PI/2+stride*opp);
  V f=polar(k,49,(float)Math.PI/2+stride*wave+.25f*Math.max(0,wave)),f2=polar(k2,49,(float)Math.PI/2+stride*opp+.25f*Math.max(0,opp));
  if(one("highknees","skip","run_march")){k=polar(h,50,(float)Math.PI/2-1.05f*Math.max(0,wave));k2=polar(h,50,(float)Math.PI/2-1.05f*Math.max(0,opp));f=polar(k,49,(float)Math.PI/2+.35f*Math.max(0,wave));f2=polar(k2,49,(float)Math.PI/2+.35f*Math.max(0,opp));}
  if(one("buttkicks")){f=polar(k,49,(float)Math.PI/2+1.45f*Math.max(0,wave));f2=polar(k2,49,(float)Math.PI/2+1.45f*Math.max(0,opp));}
  if(staticBalance){k=v(188,190);f=v(188,239);k2=polar(h,50,.48f);f2=polar(k2,49,1.9f);}
  if(snow){f=v(139,239);f2=v(222,239);k=joint(h,f,52,52,-1);k2=joint(h,f2,52,52,1);line(c,v(104,246),v(257,246),SKY,8);}
  V e=polar(s,33,(float)Math.PI/2-stride*wave),e2=polar(s,33,(float)Math.PI/2-stride*opp);
  V hand=polar(e,32,-.4f-stride*wave),hand2=polar(e2,32,-.4f-stride*opp);
  if(box){hand=add(s,30+45*Math.max(0,wave),-8);hand2=add(s,30+45*Math.max(0,opp),4);e=joint(s,hand,39,39,1);e2=joint(s,hand2,39,39,1);}
  if(ski){line(c,add(f,-43,6),add(f,57,6),SKY,5);line(c,add(f2,-43,8),add(f2,57,8),0xff527baf,5);
   if(!one("ski_balance","ski_legs","ski_one")){line(c,hand,polar(hand,102,1.57f+.38f*wave),STEEL,3);line(c,hand2,polar(hand2,102,1.57f+.38f*opp),STEEL,3);}}
  person(c,s,h,head,e,hand,e2,hand2,k,f,k2,f2);
 }
 private void gym(Canvas c,float t){
  if(one("gympress")){bench(c,70,183,165);V s=v(113,168),h=v(181,168),foot=v(250,FLOOR-5),k=v(231,184),hand=v(113,92+42*t);person(c,s,h,v(89,166),joint(s,hand,40,40,1),hand,joint(add(s,5,2),add(hand,15,0),40,40,-1),add(hand,15,0),k,foot,add(k,7,-4),add(foot,7,-4));rect(c,hand.x-16,hand.y-6,32,12,STEEL);return;}
  if(one("gymlegpress")){bench(c,60,182,96);equip(c,265,90,265,225);V s=v(92,139),h=v(142,175),f=v(255-39*t,113+25*t),k=joint(h,f,59,59,-1);V hand=add(h,-22,13);person(c,s,h,add(s,-17,-13),add(s,3,30),hand,add(s,-3,27),add(hand,-3,0),k,f,add(k,5,-4),add(f,5,-4));equip(c,f.x+6,f.y-26,f.x+6,f.y+26);return;}
  boolean seated=one("gymrow","gympulldown","gymshoulder");if(seated)bench(c,132,195,70);
  V h=v(174,seated?180:143),s=add(h,0,-58),head=add(s,0,-21),f=v(seated?222:184,FLOOR-5),k=seated?v(219,192):mix(h,f,.5f);
  V hand;
  if(one("gymrow")){equip(c,287,100,287,FLOOR);hand=add(s,76-49*t,20);line(c,hand,v(287,140),STEEL,2);}
  else if(one("gympulldown")){equip(c,272,35,272,FLOOR);equip(c,113,35,272,35);hand=add(s,22,-68+60*t);line(c,v(190,35),hand,STEEL,2);}
  else if(one("gymshoulder"))hand=add(s,23,-74+52*t);
  else if(one("gymraise"))hand=polar(s,71,1.52f-1.43f*t);
  else if(one("gymtriceps")){equip(c,278,35,278,FLOOR);hand=add(s,25,24+47*t);line(c,hand,v(260,35),STEEL,2);}
  else hand=add(s,25+8*t,70-64*t);
  V hand2=add(hand,10,-4);
  person(c,s,h,head,joint(s,hand,40,40,1),hand,joint(add(s,5,0),hand2,40,40,1),hand2,k,f,add(k,-12,0),add(f,-12,0));
  if(one("gymshoulder","gymcurl","gymraise"))rect(c,hand.x-10,hand.y-6,25,12,STEEL);
 }
 @Override protected void onDraw(Canvas c){
  super.onDraw(c);long now=SystemClock.uptimeMillis();double period=one("slowpush","dipslow","negative")?5000:one("run","bike","quickfeet","box")?1500:3000;
  if(playing&&last!=0)phase=(phase+Math.min(80,now-last)/(period*(slow?2:1)))%1;last=now;
  float t=(float)(.5-.5*Math.cos(phase*2*Math.PI));
  if(one("pausepush","dippause"))t=Math.min(1f,t*1.25f);
  c.drawColor(0xff10182d);float scale=Math.min(getWidth()/360f,getHeight()/278f);c.save();c.translate((getWidth()-360*scale)/2,(getHeight()-278*scale)/2);c.scale(scale,scale);
  line(c,v(22,FLOOR),v(338,FLOOR),0xff384c69,2);
  if(one("pull","wide","narrow","chin","neutral","australian","scapular","assistedpull","negative","archer","weightedpull","bars"))pull(c,t);
  else if(one("dip","dipchest","diptri","dipband","dipweight","dipslow","dippause","kneeraise","legraise","lsit"))dip(c,t);
  else if(one("push","wallpush","inclinepush","closepush","kneepush","declinepush","widepush","pausepush","slowpush","pikepush","plank","shouldertap"))push(c,t);
  else if(one("squat","chair","calfraise","gymcalf","gymgoblet","gymrdl","fitness"))squat(c,t);
  else if(one("lunge","run_side"))lunge(c,t);
  else if(one("bridge"))bridge(c,t);
  else if(id.startsWith("gym"))gym(c,t);
  else gait(c,phase);
  rect(c,22,264,316,3,0xff344465);rect(c,22,264,(float)phase*316,3,SKY);c.restore();
  if(playing&&isShown()&&getWindowVisibility()==VISIBLE)postInvalidateOnAnimation();
 }
 @Override protected void onDetachedFromWindow(){last=0;super.onDetachedFromWindow();}
 @Override protected void onWindowVisibilityChanged(int vis){super.onWindowVisibilityChanged(vis);last=0;if(vis==VISIBLE)invalidate();}
}
