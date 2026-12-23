package com.antiskuf.app;
import static java.lang.Math.*;
import static com.antiskuf.app.CoachMesh.*;

/** One closed motion cycle. Targets in metres, angles in radians. */
final class CoachScene extends Athlete {
    final String id;
    double period=3.1,yaw=.72,pitch=.13,focus=.92,focusZ=0,height=2.12,width=1.8;
    private double phase,wave,t;
    private static double ease(double f){return .5-.5*cos(PI*max(0,min(1,f)));}
    private static double bump(double f){return .5-.5*cos(2*PI*f);}
    private boolean is(String name){return id.equals(name);}
    CoachScene(String id){
        this.id=id;
        if(is("negative")||is("dipslow")||is("slowpush"))period=5;
        if(is("dippause")||is("pausepush")||is("archer")||is("shouldertap")||is("lunge"))period=4.8;
        if(is("quickfeet")||is("ankling"))period=.64;
        if(is("run")||is("highknees")||is("buttkicks")||is("skip"))period=.92;
        if(is("walk")||is("bike")||is("swim")||is("box")||is("recovery"))period=1.65;
        if(is("run_arms")||is("run_march")||is("run_side"))period=1.55;
        if(id.startsWith("ski")||is("skate"))period=2.3;
    }
    void pose(double p){
        count=0;overreach=0;
        phase=p-floor(p);wave=sin(2*PI*phase);t=bump(phase);
        if(is("dippause")||is("pausepush"))t=phase<.4?ease(phase/.4):ease((1-phase)/.4);
        part(FLOOR,0,v(0,-.02,0),X.mul(18),Y.mul(.02),Z.mul(18));
        switch(id){
            case "pull":case "wide":case "narrow":case "chin":case "neutral":
            case "scapular":case "assistedpull":case "negative":case "archer":case "weightedpull":case "bars":pull();break;
            case "australian":row();break;
            case "dip":case "dipchest":case "diptri":case "dipband":case "dipweight":case "dipslow":case "dippause":
            case "kneeraise":case "legraise":case "lsit":dip();break;
            case "push":case "inclinepush":case "declinepush":case "kneepush":case "closepush":case "widepush":
            case "slowpush":case "pausepush":case "shouldertap":case "plank":case "pikepush":push();break;
            case "wallpush":wall();break;
            case "lunge":lunge();break;
            case "squat":case "chair":case "gymgoblet":case "gymrdl":case "calfraise":case "gymcalf":case "fitness":squat();break;
            case "bridge":bridge();break;
            case "run":case "highknees":case "buttkicks":case "quickfeet":case "ankling":case "run_arms":
            case "run_march":case "run_side":case "run_balance":case "skip":case "walk":case "recovery":run();break;
            case "ski":case "ski_balance":case "ski_warmup":case "ski_herringbone":case "ski_brake":case "ski_poles":
            case "ski_step":case "ski_one":case "ski_legs":case "ski_diagonal":case "skate":ski();break;
            case "bike":bike();break;
            case "swim":swim();break;
            case "snow":case "box":sport();break;
            case "gympress":case "gymlegpress":case "gymrow":case "gympulldown":case "gymshoulder":case "gymcurl":
            case "gymraise":case "gymtriceps":gym();break;
            default:throw new IllegalArgumentException(id);
        }
        torso();
    }
    private void post(double x,double y,double z){
        box(RUBBER,v(x,.02,z),.07,.02,.28);
        rod(METAL,v(x,.03,z),v(x,y,z),.029);
        rod(ICE,v(x,y-.07,z),v(x,y-.035,z),.032);
    }
    private void bar(double y,double z){
        for(int i:BOTH)post(i*.89,y,z);
        rod(METAL,v(-.92,y,z),v(.92,y,z),.022);
    }
    private void belt(){
        for(int i:BOTH)rod(METAL,at(pelvis,i*.15,.06,.02),pelvis.add(0,-.24,.15),.009);
        weight(pelvis.add(0,-.25,.15),X,.8);
    }
    private void pull(){
        height=2.89;focus=1.30;width=2.38;yaw=.54;
        double grip=is("wide")?.45:is("archer")?.51:is("narrow")?.096:is("chin")?.187:is("neutral")?.206:.298;
        if(is("scapular"))t*=.15;
        if(is("negative"))t=phase<.78?1-ease(phase/.78):ease((phase-.78)/.22);
        double shift=0;
        if(is("archer")){t=wave*wave;shift=.285*t*signum(wave);}
        double y=2.27,low=y-sqrt(.664*.664-pow(grip-.192,2)-(is("neutral")?.003:.0125)),rise=y-.082-low;
        V shoulder=v(shift,low+t*rise,-.112-.088*t);
        double angle=-.045-.085*t;
        body(shoulder.sub(axis(angle).mul(BODY)),angle);
        bar(y,0);
        for(int i:BOTH){
            V hand=v(i*grip,y,0);
            if(is("neutral")){
                rod(METAL,hand.add(0,0,-.20),hand.add(0,0,.10),.02);
                hand=hand.add(0,0,-.06);
            }
            arm(i,hand,v(i*(is("chin")?.20:is("wide")?1.35:.74),-1,-.51));
            V k=hip(i).add(0,-.44,.066);
            V a=k.add(i*.006,-.41,-.145);
            legAt(i,k,a,.41,0);
            if(is("assistedpull")){
                V end=a.add(0,-.10,.07);
                rod(ACCENT,hand.add(-i*.065,0,0),end,.011);
                rod(ACCENT,end,end.add(-i*.1,0,0),.011);
            }
        }
        if(is("weightedpull"))belt();
    }
    private void row(){
        height=1.49;width=2.37;focus=.59;yaw=1.13;
        double y=1.02,sy=.386+.418*t;
        double a=-acos((sy-.10)/1.416),z=.78+1.416*sin(a);
        body(v(0,sy,z).sub(axis(a).mul(BODY)),a);
        bar(y,-.50);
        for(int i:BOTH){
            arm(i,v(i*.255,y,-.50),v(i*.6,-.64,1));
            leg(i,v(i*.108,.10,.78),-.69,0,Y);
        }
    }
    private void dip(){
        boolean raise=is("legraise")||is("kneeraise")||is("lsit");
        height=2.68;focus=1.15;yaw=1.06;width=2.3;
        double y=1.305,q=raise?0:t,a=raise?0:is("diptri")?.05+.06*q:.12+(is("dipchest")?.48:.24)*q;
        double dz=raise?0:.036+.185*q;
        V s=v(0,y+.658-.36*q,dz);
        body(s.sub(axis(a).mul(BODY)),a);
        if(is("lsit"))t=.96+.025*wave;
        for(int i:BOTH){
            double x=i*.292;
            post(x,y,-.37);post(x,y,.37);
            rod(METAL,v(x,y,-.46),v(x,y,.46),.028);
            rod(RUBBER,v(x,y,-.15),v(x,y,.15),.03);
            arm(i,v(x,y,0),v(i*(is("dipchest")?.42:.14),-.35,-1));
            double thigh=raise?1.55*t:.12,calf=raise?(is("kneeraise")?-.24*t:thigh-.048):-.98;
            V k=hip(i).add(0,-THIGH*cos(thigh),THIGH*sin(thigh));
            V f=k.add(0,-CALF*cos(calf),CALF*sin(calf));
            legAt(i,k,f,raise?-.56*calf:.88,0);
            if(is("dipband"))rod(ACCENT,v(x,y,-.13),k.add(-i*.03,-.05,-.03),.015);
        }
        if(is("dipweight"))belt();
    }
    private void push(){
        boolean knee=is("kneepush"),elbow=is("plank"),tap=is("shouldertap"),pike=is("pikepush");
        boolean high=is("inclinepush"),low=is("declinepush");
        yaw=1.22;pitch=.21;focus=high?.735:.49;width=elbow?2.54:2.33;focusZ=elbow?.105:0;height=high?1.69:pike?1.52:1.28;
        double platform=high?.5:0,fy=low?.63:knee?.061:.206,fz=knee?-.41:pike?-.665:-.785;
        double q=tap?0:t,sy=platform+.682-.385*q;
        if(elbow)sy=.359+.004*wave;
        if(pike)sy=.64-.278*t;
        if(low)sy+=.084*t;
        double len=knee?BODY+THIGH:BODY+THIGH+CALF;
        double a=acos((sy-fy)/len),sz=fz+len*sin(a);
        if(pike){
            sz=.518+.093*t;
            V tip=v(0,sy,sz),pivot=hinge(v(0,fy,fz),tip,THIGH+CALF,BODY,Y);
            a=atan2(tip.z-pivot.z,tip.y-pivot.y);
        }
        body(v(0,sy,sz).sub(axis(a).mul(BODY)),a);
        double wz=fz+sqrt(len*len-pow(platform+.682-fy,2))+.038;
        if(pike)wz=.50;
        if(high)bench(0,.5,wz,.50,.206);
        if(low)bench(0,.424,fz,.34,.19);
        for(int i:BOTH){
            double wx=i*(is("widepush")?.346:is("closepush")?.093:.233);
            V hand=v(wx,platform+.038,wz);
            if(tap)hand=hand.to(shoulder(-i).add(0,-.064,0),pow(max(0,i*wave),2));
            if(elbow){
                V e=v(.205*i,.051,sz-.01);
                armAt(i,e,e.add(0,-.013,.35),true);
            }else if(tap)arm(i,hand,v(i*.53,0,-1));
            else palm(i,hand,v(i*(is("closepush")?.11:is("widepush")?1.05:.45),-.20,-1));
            if(knee){
                V k=v(i*.098,fy,fz);
                legAt(i,k,k.add(0,.199,-.386),1.68,0);
            }else{
                V f=v(i*(tap?.162:.098),fy,fz);
                if(pike)legAt(i,hip(i).to(f,THIGH/(THIGH+CALF)),f,1.3,0);
                else legAt(i,hip(i).to(f,THIGH/(THIGH+CALF)),f,1.35,0);
            }
        }
    }
    private void wall(){
        yaw=1.95;height=2.08;
        double a=.10+.26*t;
        body(v(0,.096,-.375).plus(axis(a).mul(.879)),a);
        for(int i:BOTH){
            leg(i,v(.098*i,.096,-.375),0);
            V hand=v(i*.225,1.46,.42);
            arm(i,hand,v(i*.55,-1,-.1));
            post(.48*i,1.82,.495);
        }
        box(RUBBER,v(0,1.12,.51),.52,.68,.045);
        box(ICE,v(0,1.72,.46),.52,.008,.01);
    }
    private void squat(){
        boolean calf=is("calfraise")||is("gymcalf"),rdl=is("gymrdl"),chair=is("chair");
        yaw=1.0;focusZ=-.07;
        double depth=chair?.36:.435;
        double tilt=calf?.03:rdl?.04+1.16*t:.055+.52*t;
        double heel=calf?.46*t:0;
        double heelY=.096*cos(heel)+.183*sin(heel);
        body(v(0,heelY+.862-(calf?0:rdl?.137:depth)*t,-.029-(calf?-.046:rdl?.22:.30)*t),tilt);
        if(chair)bench(0,.47,-.505,.294,.265);
        for(int i:BOTH){
            leg(i,v(i*.166,heelY,0),heel,.14*i,v(i*.20,0,1));
            V h=shoulder(i).add(.035*i,-.643,.055);
            if(rdl){h=shoulder(i).add(.058*i,-.646,.035);weight(h,X,.66);}
            else if(is("gymgoblet")){
                h=at(chest,.061*i,-.075,.23);
                if(i==1)weight(at(chest,0,-.087,.23),up,.75);
            }else if(!calf)h=shoulder(i).plus(forward(.68-.67*t).mul(.64));
            if(is("gymcalf")){
                height=2.26;focus=1.01;
                rod(METAL,v(i*.263,0,-.33),v(i*.263,1.95,-.33),.028);
                box(RUBBER,shoulder(i).add(0,.115,-.074),.084,.039,.18);
                h=shoulder(i).add(i*.069,.133,.16);
            }
            arm(i,h,v(i*.22,-1,-.55));
        }
    }
    private void lunge(){
        yaw=1.14;double q=wave*wave;focusZ=-.205;width=2.15;
        double step=ease(q*1.95),down=ease((q-.19)/.81);
        body(v(0,.946-.352*down-.041*sin(PI*q),-.075-.195*down),.085+.15*down);
        for(int i:BOTH){
            boolean back=i*wave>0;
            V f=back?v(.125*i,.096+.116*step+.094*sin(step*PI),-.78*step):v(.125*i,.096,0);
            leg(i,f,back?1.11*step:0,0,v(i*.08,-.28,1));
            arm(i,at(chest,i*.075,-.095,.256),v(i*.34,-1,-.35));
        }
    }
    private void bridge(){
        yaw=1.27;focus=.38;height=1.12;width=2.02;pitch=.23;
        double a=-1.52-.58*t;
        body(v(0,.135,-.478).sub(axis(a).mul(BODY)),a);
        for(int i:BOTH){
            leg(i,v(.151*i,.096,.586),0,0,Y);
            arm(i,v(.302*i,.054,.16),v(i*.5,-1,0));
        }
    }
    private void run(){
        yaw=1.16;
        boolean walking=is("walk")||is("recovery"),high=is("highknees")||is("skip")||is("run_march");
        boolean balance=is("run_balance"),arms=is("run_arms"),lateral=is("run_side"),tiny=is("quickfeet")||is("ankling");
        double bounce=wave*wave;
        double rise=walking?.019:tiny?.023:is("skip")?.106:.071;
        if(balance||arms||lateral)rise=.008;
        if(tiny)rise=.022;
        double x=lateral?.35*wave:balance?-.097:0;
        if(lateral||balance)yaw=.39;
        double cadence=(balance||arms?.959:lateral?.853:walking?.911:tiny?.933:.889)+rise*bounce;
        if(is("run"))cadence=.911-.047*cos(4*PI*(phase-.172));
        body(v(x,cadence,0),walking?.045:.123);
        for(int i:BOTH){
            double f=(phase+(i==1?.5:0))%1,swing=i*wave;
            double air=f<.5?0:pow(sin(2*PI*f),2);
            double stride=walking?.273:tiny?.092:high?.09:.283;
            double z=stride*cos(2*PI*f),y=.096+air*(walking?.089:tiny?.055:.212);
            if(!walking&&!tiny)y+=.057*(1-bounce);
            if(is("buttkicks")){z=.105*cos(2*PI*f)-.41*air;y=.13+.63*air;}
            if(balance||arms){z=0;y=.096;if(balance&&i>0){z=.375;y+=.41+.012*wave;}}
            if(high){y+=.20*air;z+=.374*air;}
            double tilt=is("ankling")?.515*air:(walking?.28:.65)*air;
            if(is("run")){
                // Contact and recovery use the same path endpoints and a lifted trailing heel.
                double stance=.36,r=(f-stance)/(1-stance);
                if(f<stance){
                    z=.236-.51*(f/stance);y=.096;
                    tilt=.36*ease((f/stance-.68)/.32);
                    y+=.175*sin(tilt);
                }else{
                    z=-.274+.51*ease(r)-.337*sin(PI*2*r)*pow(1-r,1.3);
                    y=.096+.062*(1-ease(r))+.365*pow(sin(PI*r),2);
                    tilt=.36*(1-ease(r))+.55*bump(r);
                }
            }
            double dx=.109*i;
            if(lateral){dx=.173*i-.12*cos(4*PI*f);z=0;y=.096+.105*max(0,swing);}
            if(is("ankling")){y=.096+.082*air;z=.07*cos(2*PI*f);}
            V ankle=v(x+dx,y,z),delta=ankle.sub(hip(i));
            if(delta.len()>.877)ankle=hip(i).plus(delta.unit().mul(.877));
            leg(i,ankle,tilt,0,Z);
            double drive=cos(f*PI*2-.42);
            double angle=balance?.39:walking?.03+.39*drive:.15+.84*drive;
            V e=shoulder(i).plus(v(.14*i,-cos(angle),-sin(angle)).unit().mul(ARM_LEN));
            double fore=angle-(walking?.46:1.55);
            V h=e.plus(v(-.14*i,-cos(fore),-sin(fore)).unit().mul(WRIST));
            armAt(i,e,h,false);
        }
    }
    private void ski(){
        boolean skating=is("skate")||is("ski_legs"),brake=is("ski_brake"),climb=is("ski_herringbone");
        boolean single=is("ski_one"),turn=is("ski_step"),together=is("ski_poles");
        boolean fixed=single||together||brake||is("ski_warmup");
        boolean poles=!(is("ski_one")||is("ski_balance")||is("ski_legs")||turn||brake);
        height=2.19;focus=.887;width=2.81;
        yaw=brake||skating||turn||climb||single?.36:1.015;
        double bend=together?.18+.79*t:is("ski_warmup")?.12+.56*t:.40+.067*t;
        double x=single?-.14:fixed?0:(skating?.21:.086)*wave;
        body(v(x,.904-(fixed?.084*t:.042*wave*wave),-.05),bend);
        for(int i:BOTH){
            double s=i*wave,lift=single?(i>0?.134:0):fixed?0:max(0,s)*.105;
            double angle=brake?-i*(.18+.125*t):climb?.38*i:skating?.286*i:turn?.27*t:0;
            double dz=fixed?0:skating?.205*s:.31*s;
            double dx=brake?.30+.095*t:skating?.184+.173*max(-s,0):climb?.258:.134;
            V foot=v(dx*i,.128+lift,dz),k=hip(i),delta=foot.sub(k);
            if(delta.len()>.877)foot=k.plus(delta.unit().mul(.877));
            leg(i,foot,0,angle,v(sin(angle),0,cos(angle)));
            V track=foot.add(0,-.111,0);
            V dir=side(angle).cross(Y);
            if(!is("ski_legs")){
                part(BOX,i>0?ICE:0x409abe,track,side(angle).mul(.042),Y.mul(.013),dir.mul(.823));
                V tip=track.plus(dir.mul(.823));rod(ACCENT,tip,tip.add(0,.068,.084),.028);
            }
            double a=together?1.04-1.42*t:fixed?.36:.52+.83*s;
            V hand=shoulder(i).plus(v(i*(poles?.24:.57),-cos(a),sin(a)).unit().mul(poles?.569:.598));
            arm(i,hand,v(i*.34,-.67,-1));
            if(poles){
                V end=hand.add(i*.118,-hand.y+.018,-sqrt(max(.025,1.52*1.52-hand.y*hand.y)));
                rod(METAL,hand,end,.012);rod(ACCENT,hand.to(end,.94),hand.to(end,.96),.043);
            }
        }
    }
    private void bike(){
        yaw=1.244;width=2.29;height=1.96;focus=.825;
        V hub=v(0,.355,0),seat=v(0,.892,-.135),handle=v(0,1.066,.51);
        body(seat.add(0,.104,0),.78);
        box(DARK,seat,.102,.03,.132);rod(METAL,seat,hub,.035);
        rod(METAL,seat,handle,.032);rod(METAL,hub,handle,.029);
        rod(DARK,handle.add(-.245,0,0),handle.add(.245,0,0),.019);
        for(int i:BOTH){
            V ax=v(0,.322,.564*i);
            rod(METAL,ax,hub,.023);rod(METAL,ax,i>0?handle:seat,.026);
            V last=ax.add(0,.307,0);
            for(int j=1;j<=32;j++){
                V point=ax.plus(axis(j*PI/16).mul(.307));
                rod(RUBBER,last,point,.018);last=point;
                if(j%4==0)rod(METAL,ax,ax.plus(axis(j*PI/16+phase*2*PI).mul(.306)),.005);
            }
            V pedal=hub.plus(axis(phase*2*PI).mul(i*.162)).add(.127*i,0,0);
            rod(ACCENT,hub,pedal,.018);
            box(METAL,pedal,.071,.012,.05);
            leg(i,pedal.add(0,.102,-.065),0);
            arm(i,handle.add(.225*i,0,0),v(i*.21,-1,-.42));
        }
    }
    private void swim(){
        yaw=1.28;pitch=.365;focus=.91;focusZ=.15;height=1.96;width=2.88;
        body(v(0,.895,0),PI/2-.04);
        for(int i:BOTH){
            double a=phase*2*PI+i*PI*.5;
            V k=hip(i).plus(axis(PI/2+.18*sin(3*a)).mul(-THIGH));
            legAt(i,k,k.plus(axis(PI/2+.32*sin(3*a)-.24).mul(-CALF)),1.9,0);
            V e=shoulder(i).plus(v(i*.26,cos(a),sin(a)).unit().mul(ARM_LEN));
            armAt(i,e,e.plus(v(i*.07,cos(a+.57),sin(a+.57)).unit().mul(WRIST)),false);
            rod(ICE,v(.74*i,.824,-1.7),v(.74*i,.824,1.65),.022);
        }
    }
    private void sport(){
        boolean snow=is("snow");
        body(v(.096*wave,snow?.743+.069*t:.872+.028*t,-.067),.135+.165*t);
        for(int i:BOTH){
            leg(i,v(i*.286,snow?.15:.096,snow?0:i*.182),0,i*.16,v(i*.345,0,1));
            if(snow)arm(i,shoulder(i).add(i*.561,.10*i*wave-.13,.15),v(i*.4,-1,0));
            else{
                double hit=pow(max(0,i*wave),3);
                V hand=at(chest,.127*i,.119,.182+.462*hit);
                arm(i,hand,v(i*.46,-1,0));oval(0xee5345,hand,.078,.084,.093);
            }
        }
        if(snow)oval(ICE,v(0,.026,0),.797,.03,.153);
    }
    private void gym(){
        boolean press=is("gympress"),machine=is("gymlegpress"),down=is("gympulldown"),row=is("gymrow"),seated=row||down||is("gymshoulder")||machine;
        if(press){
            height=1.52;focus=.66;pitch=.34;yaw=.98;width=2.08;
            bench(0,.456,0,.197,.628);
            body(v(0,.581,.213),-PI/2);
        }else if(seated){
            height=2.05;focus=.85;
            bench(0,.472,-.13,.24,.192);
            body(v(0,.574,-.09),machine?-.57:row?.1-.18*t:down?-.137:-.036);
        }else body(v(0,.96,0),.029);
        if(down||is("gymshoulder")){height=2.24;focus=1.01;}
        if(machine||row){yaw=1.21;focusZ=.16;}
        V pulley=v(0,down?1.986:row?.833:1.978,down?.097:row?1.02:.717);
        if(down||row||is("gymtriceps")){
            post(0,pulley.y,pulley.z+(down?.77:0));
            if(down)rod(METAL,pulley.add(0,0,.77),pulley,.025);
            oval(ACCENT,pulley,.041,.045,.045);
        }
        for(int i:BOTH){
            V foot=press?v(.258*i,.096,.676):seated?v(.171*i,.096,.386):v(.16*i,.096,0);
            if(machine)foot=v(i*.16,.816-.16*t,.73-.337*t);
            if(row)foot=v(i*.16,.297,.679);
            leg(i,foot,machine?-.87:0,0,v(i*.117,.84,1));
            V hand=null,pole=v(.28*i,-1,-.5);
            if(press){hand=shoulder(i).add(.225*i*t,.646-.391*t,.127*t);pole=v(i*.94,-1,.46);}
            if(is("gymshoulder")){hand=shoulder(i).add(i*(.205-.174*t),.211+.428*t,.063);pole=v(i*.63,-1,0);}
            if(is("gymraise")){double a=.11+1.377*t;hand=shoulder(i).add(i*.647*sin(a),-.647*cos(a),.068);pole=v(i*.4,-.23,-1);}
            if(down){hand=v(.344*i,1.696-.595*t,.114);pole=v(i*.88,-1,-.26);}
            if(row)hand=v(.156*i,.861,.580-.449*t);
            if(is("gymcurl")||is("gymtriceps")){
                V e=shoulder(i).add(i*.024,-.307,.06);
                double a=is("gymcurl")?.153+2.32*t:1.509-1.34*t;
                hand=e.add(0,-WRIST*cos(a),WRIST*sin(a));
                armAt(i,e,hand,false);
            }else if(machine){
                hand=hip(i).add(.196*i,.004,.098);
                box(RUBBER,foot.add(0,.028,.141),.154,.18,.027);
                rod(METAL,hand.add(0,0,-.156),hand.add(0,0,.1),.019);
            }
            if(hand==null)throw new IllegalStateException(id);
            if(!is("gymcurl")&&!is("gymtriceps"))arm(i,hand,pole);
            if(row||down||is("gymtriceps")){
                rod(METAL,hand,v(0,hand.y,hand.z),.016);
                if(i==1)rod(ACCENT,v(0,hand.y,hand.z),pulley,.007);
            }else if(!machine)weight(hand,is("gymraise")?Z:X,.78);
        }
    }
    // Orthographic camera keeps lengths comparable while scrubbing or orbiting.
    final float[] camera=new float[16],eye=new float[3];
    void project(double aspect,double orbit){
        double angle=yaw+orbit;
        V right=side(angle),look=right.cross(Y).mul(cos(pitch)).plus(Y.mul(sin(pitch)));
        V top=look.cross(right),center=v(0,focus,focusZ);
        double h=max(height,width/aspect);
        V[] rows={right.mul(2/(h*aspect)),top.mul(2/h),look.mul(-.12)};
        for(int i=0;i<3;i++){
            V a=rows[i];camera[i]=(float)a.x;camera[i+4]=(float)a.y;camera[i+8]=(float)a.z;camera[i+12]=(float)-center.dot(a);
        }
        eye[0]=(float)look.x;eye[1]=(float)look.y;eye[2]=(float)look.z;camera[15]=1;
    }
}
