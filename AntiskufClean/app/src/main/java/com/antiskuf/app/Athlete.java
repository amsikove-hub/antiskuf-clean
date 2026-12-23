package com.antiskuf.app;
import static java.lang.Math.*;
import static com.antiskuf.app.CoachMesh.*;

/** Metric right-handed figure. Y is vertical, Z points in the direction of travel.
 * A limb is solved between two contacts, with a preferred plane for the hinge. */
class Athlete {
    static final double THIGH=.445, CALF=.435, ARM_LEN=.315, WRIST=.354, BODY=.54;
    static final int SKIN=0xdb9469, LIGHT=0xffb686, HAIR_C=0x291e27, DARK=0x16233d,
        TOP=0x009eb1, SIDE=0x10556d, SOLE=0xe5f6ff, ACCENT=0xffc526, METAL=0x516a82,
        RUBBER=0x243450, ICE=0x77deed, SOCK=0xb3cede;
    static final class V {
        final double x,y,z;
        V(double x,double y,double z){this.x=x;this.y=y;this.z=z;}
        V plus(V a){return new V(x+a.x,y+a.y,z+a.z);}
        V sub(V a){return new V(x-a.x,y-a.y,z-a.z);}
        V mul(double a){return new V(x*a,y*a,z*a);}
        V add(double a,double b,double c){return new V(x+a,y+b,z+c);}
        double dot(V a){return x*a.x+y*a.y+z*a.z;}
        double len(){return sqrt(dot(this));}
        V unit(){double n=len();return n>1e-8?mul(1/n):Y;}
        V cross(V b){return v(y*b.z-z*b.y,z*b.x-x*b.z,x*b.y-y*b.x);}
        V to(V b,double k){return plus(b.sub(this).mul(k));}
    }
    static V v(double x,double y,double z){return new V(x,y,z);}
    static final V X=v(1,0,0),Y=v(0,1,0),Z=v(0,0,1),O=v(0,0,0);
    static final int[] BOTH={-1,1};
    static V axis(double angle){return v(0,cos(angle),sin(angle));}
    static V forward(double angle){return v(0,-sin(angle),cos(angle));}
    static V side(double angle){return v(cos(angle),0,-sin(angle));}
    static V hinge(V a,V b,double l,double m,V pole){
        V d=b.sub(a);double r=d.len();V e=d.unit();
        double h=(l*l-m*m+r*r)/(2*max(.0001,r));
        V bend=pole.sub(e.mul(e.dot(pole))).unit();
        return a.plus(e.mul(min(l,h))).plus(bend.mul(sqrt(max(0,l*l-h*h))));
    }
    static final int LIMIT=384;
    final int[] parts=new int[LIMIT],colors=new int[LIMIT];
    final float[] matrices=new float[LIMIT*16];
    final float[] feet=new float[4];
    int count;
    V pelvis,chest,up,front;
    double lean;
    double overreach;
    private void write(int i,V a){
        matrices[i]=(float)a.x;matrices[i+1]=(float)a.y;matrices[i+2]=(float)a.z;
    }
    void part(int shape,int color,V p,V x,V y,V z){
        int i=count*16;
        write(i,x);write(i+4,y);write(i+8,z);write(i+12,p);matrices[i+15]=1;
        colors[count]=color;parts[count++]=shape;
    }
    void oval(int color,V p,double w,double h,double d){
        part(BALL,color,p,X.mul(w),Y.mul(h),Z.mul(d));
    }
    void box(int color,V p,double w,double h,double d){
        part(BOX,color,p,X.mul(w),Y.mul(h),Z.mul(d));
    }
    void segment(int type,int color,V a,V b,double w,double depth){
        V dir=b.sub(a),e=dir.unit();
        V x=(abs(e.x)<.94?X:Y);x=x.sub(e.mul(e.dot(x))).unit();
        part(type,color,a.to(b,.5),x.mul(w),dir.mul(.5),x.cross(e).mul(depth));
    }
    void rod(int color,V a,V b,double r){segment(ROD,color,a,b,r,r);}
    void bench(double x,double y,double z,double w,double d){
        box(RUBBER,v(x,y-.042,z),w,.04,d);
        box(ICE,v(x,y-.072,z),w+.002,.005,d+.002);
        for(int i:BOTH){
            V foot=v(x,.028,z+i*d*.76);
            rod(METAL,foot,foot.add(0,y-.08,0),.033);
            box(METAL,foot,w,.025,.048);
        }
    }
    void weight(V center,V dir,double size){
        rod(METAL,center.plus(dir.mul(-.17*size)),center.plus(dir.mul(.17*size)),.018);
        for(int i:BOTH){
            V cap=center.plus(dir.mul(i*.141*size));
            rod(RUBBER,cap.plus(dir.mul(-.042*size)),cap.plus(dir.mul(.042*size)),.107*size);
            rod(ACCENT,cap.plus(dir.mul(-.045*size)),cap.plus(dir.mul(.045*size)),.057*size);
        }
    }
    V at(V base,double x,double y,double z){return base.add(x,0,0).plus(up.mul(y)).plus(front.mul(z));}
    V shoulder(int i){return chest.add(i*.192,0,0);}
    V hip(int i){return pelvis.add(i*.098,0,0);}
    void body(V h,double angle){lean=angle;pelvis=h;up=axis(angle);front=forward(angle);chest=h.plus(up.mul(BODY));}
    void torso(){
        part(BALL,DARK,at(pelvis,0,.009,0),X.mul(.164),up.mul(.128),front.mul(.124));
        V lo=at(pelvis,0,.027,0),hi=at(chest,0,.056,0);
        part(SHIRT,TOP,lo.to(hi,.5),X.mul(.20),up.mul((BODY+.029)/2),front.mul(.116));
        part(ROD,DARK,lo,X.mul(.155),up.mul(.032),front.mul(.107));
        for(int i:BOTH){
            segment(ROD,SIDE,at(pelvis,i*.14,.072,0),at(chest,i*.188,-.04,0),.016,.046);
            V s=shoulder(i);
            part(BALL,SKIN,s,X.mul(.083),up.mul(.078),front.mul(.092));
            part(BALL,TOP,at(s,-i*.046,0,0),X.mul(.069),up.mul(.067),front.mul(.099));
        }
        // Crown on the singlet.
        V logo=at(chest,0,-.089,.125);
        for(int i:BOTH){
            rod(ACCENT,logo,at(logo,.022*i,-.028,.002),.007);
            rod(ACCENT,at(logo,.022*i,-.028,.002),at(logo,.045*i,.005,0),.007);
            rod(ACCENT,at(logo,.038*i,-.035,.001),at(logo,.045*i,.005,0),.007);
        }
        rod(ACCENT,at(logo,-.036,-.036,.001),at(logo,.036,-.036,.001),.007);
        V neck=at(chest,0,.103,.015);
        rod(SKIN,chest,neck,.063);
        part(ROD,SIDE,at(chest,0,.049,0),X.mul(.087),up.mul(.011),front.mul(.075));
        V c=at(chest,0,.194,.034);
        double tilt=lean*.87;
        if(lean< -1.4 && chest.y<.2){c=chest.add(0,-.013,-.199);tilt=-1.46;rod(SKIN,chest,c,.057);}
        V u=axis(tilt),f=forward(tilt);
        part(FACE,SKIN,c,X.mul(.089),u.mul(.121),f.mul(.102));
        part(HAIR,HAIR_C,c.plus(u.mul(.081)).sub(f.mul(.007)),X.mul(.091),u.mul(.057),f.mul(.106));
        part(BALL,HAIR_C,c.sub(f.mul(.06)).plus(u.mul(.025)),X.mul(.088),u.mul(.095),f.mul(.059));
        part(BALL,0x432d2c,c.sub(u.mul(.088)).plus(f.mul(.053)),X.mul(.061),u.mul(.037),f.mul(.052));
        part(BALL,LIGHT,c.sub(u.mul(.025)).plus(f.mul(.101)),X.mul(.015),u.mul(.023),f.mul(.018));
        part(BALL,0x693934,c.sub(u.mul(.064)).plus(f.mul(.103)),X.mul(.022),u.mul(.0035),f.mul(.003));
        for(int i:BOTH){
            V ear=c.add(.084*i,0,0).sub(u.mul(.017));
            oval(SKIN,ear,.015,.025,.016);
            V eye=c.add(.036*i,0,0).plus(f.mul(.094)).sub(u.mul(.003));
            part(BALL,HAIR_C,eye,X.mul(.012),u.mul(.0055),f.mul(.004));
            part(BALL,HAIR_C,eye.plus(u.mul(.014)),X.mul(.019),u.mul(.005),f.mul(.006));
            rod(0x432d2c,ear.sub(u.mul(.009)),c.add(.047*i,0,0).sub(u.mul(.089)).plus(f.mul(.065)),.011);
        }
    }
    void arm(int i,V hand,V pole){armAt(i,hinge(shoulder(i),hand,ARM_LEN,WRIST,pole),hand,false);}
    void palm(int i,V hand,V pole){armAt(i,hinge(shoulder(i),hand,ARM_LEN,WRIST,pole),hand,true);}
    void armAt(int i,V elbow,V hand,boolean flat){
        V s=shoulder(i);
        overreach=max(overreach,max(s.sub(elbow).len()-ARM_LEN,hand.sub(elbow).len()-WRIST));
        segment(ARM,SKIN,s,elbow,.074,.078);
        oval(SKIN,elbow,.047,.049,.048);
        V wrist=elbow.to(hand,.87);
        segment(FOREARM,SKIN,elbow,wrist,.054,.056);
        rod(DARK,elbow.to(hand,.72),elbow.to(hand,.84),.038);
        rod(i==1?ACCENT:ICE,elbow.to(hand,.78),elbow.to(hand,.80),.039);
        rod(SKIN,wrist,hand,.031);
        if(flat){
            oval(SKIN,hand.add(0,-.005,.034),.047,.031,.087);
            for(int j=-1;j<3;j++)oval(SKIN,hand.add(j*.018-.01,-.019,.107),.009,.013,.046);
        }else{
            oval(SKIN,hand,.047,.056,.052);
            oval(LIGHT,hand.add(-i*.034,.012,.02),.019,.036,.023);
        }
    }
    void leg(int i,V foot,double tilt){leg(i,foot,tilt,0,v(i*.12,0,1));}
    void leg(int i,V foot,double tilt,double rotation,V pole){
        legAt(i,hinge(hip(i),foot,THIGH,CALF,pole),foot,tilt,rotation);
    }
    void legAt(int i,V knee,V ankle,double tilt,double rotation){
        V h=hip(i);
        overreach=max(overreach,max(knee.sub(h).len()-THIGH,ankle.sub(knee).len()-CALF));
        segment(LEG,SKIN,h,knee,.091,.092);
        segment(SHORTS,DARK,h.to(knee,-.10),h.to(knee,.61),.106,.108);
        segment(ROD,i<0?ICE:ACCENT,h.to(knee,.53),h.to(knee,.564),.094,.096);
        oval(SKIN,knee,.06,.062,.059);
        segment(SHIN,SKIN,knee,ankle,.064,.067);
        segment(ROD,SOCK,knee.to(ankle,.69),ankle,.041,.045);
        rod(SIDE,knee.to(ankle,.73),knee.to(ankle,.757),.046);
        V x=side(rotation),u=axis(tilt),f=x.cross(u).unit();u=f.cross(x);
        V base=ankle.plus(f.mul(.061));
        part(BALL,SOLE,base.sub(u.mul(.073)),x.mul(.062),u.mul(.023),f.mul(.142));
        part(BALL,0x295174,base.sub(u.mul(.039)),x.mul(.057),u.mul(.047),f.mul(.136));
        part(BALL,DARK,ankle.sub(u.mul(.014)),x.mul(.055),u.mul(.052),f.mul(.072));
        for(int t=0;t<3;t++){
            V lace=base.plus(f.mul(.003+t*.019)).plus(u.mul(.013-.005*t));
            rod(ICE,lace.sub(x.mul(.036)),lace.plus(x.mul(.036)),.005);
        }
        feet[i+1]=(float)base.x;feet[i+2]=(float)base.z;
    }
}
