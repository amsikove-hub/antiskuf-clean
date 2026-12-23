package com.antiskuf.app;

import static java.lang.Math.*;


/** Static indexed profiles. The same geometry is reused across all exercises. */
final class CoachMesh {
    static final int BALL=0, ROD=1, BOX=2, SHIRT=3, ARM=4, FOREARM=5,
            SHORTS=6, LEG=7, SHIN=8, FACE=9, HAIR=10, FLOOR=11, STRIP=12;
    static final class Shape {
        final float[] data;
        final short[] indices;
        Shape(float[] data, short[] indices){this.data=data;this.indices=indices;}
    }
    // Rings along the local Y axis. Each tuple is height, width, depth, forward offset.
    private static Shape lathe(int n,double... points){
        int rings=points.length/4;
        float[] data=new float[rings*n*6];
        short[] indices=new short[(rings-1)*n*6];
        for(int i=0;i<rings;i++)for(int j=0;j<n;j++){
            int a=4*i,b=max(0,a-4),c=min(a+4,points.length-4);
            double angle=2*PI*j/n, x=cos(angle), z=sin(angle);
            int k=(i*n+j)*6;
            data[k]=(float)(points[a+1]*x);data[k+1]=(float)points[a];
            data[k+2]=(float)(points[a+2]*z+points[a+3]);
            double nx=x/max(.02,points[a+1]),nz=z/max(.02,points[a+2]);
            double ny=-(nx*x*(points[c+1]-points[b+1])+nz*(z*(points[c+2]-points[b+2])+points[c+3]-points[b+3]))/max(.0001,points[c]-points[b]);
            double inv=1/sqrt(nx*nx+ny*ny+nz*nz);
            data[k+3]=(float)(nx*inv);data[k+4]=(float)(ny*inv);data[k+5]=(float)(nz*inv);
            if(i<rings-1){
                int s=i*n+j,t=i*n+(j+1)%n;
                indices[k]=(short)s;indices[k+1]=(short)(s+n);indices[k+2]=(short)t;
                indices[k+3]=(short)t;indices[k+4]=(short)(s+n);indices[k+5]=(short)(t+n);
            }
        }
        return new Shape(data,indices);
    }
    private static Shape cube(){
        float[] data=new float[144];short[] idx=new short[36];
        for(int f=0;f<6;f++){
            int axis=f/2,sign=f%2==0?1:-1;
            for(int j=0;j<4;j++){
                int k=f*24+j*6;
                data[k+axis]=data[k+3+axis]=sign;
                data[k+(axis+1)%3]=(j==1||j==2)?1:-1;
                data[k+(axis+2)%3]=(j>=2?1:-1)*sign;
            }
            int[] order={0,1,2,2,3,0};
            for(int j=0;j<6;j++)idx[f*6+j]=(short)(4*f+order[j]);
        }
        return new Shape(data,idx);
    }
    static Shape[] build(){
        Shape[] m=new Shape[13];
        double[] sphere=new double[44];
        for(int i=0;i<=10;i++){double a=PI*i/10;sphere[4*i]=-cos(a);sphere[4*i+1]=sphere[4*i+2]=sin(a);}
        m[BALL]=lathe(16,sphere);
        m[ROD]=lathe(16,-1,0,0,0,-1,.94,.94,0,-.96,1,1,0,.96,1,1,0,1,.94,.94,0,1,0,0,0);
        m[BOX]=cube();m[FLOOR]=m[BOX];
        m[SHIRT]=lathe(32,-1,0,0,0,-.98,.77,.83,0,-.72,.75,.84,.025,-.43,.71,.83,.03,-.12,.78,.88,.015,.29,.94,1,.04,.5,1,1,.08,.74,1.04,.92,.05,.86,.96,.8,0,.94,.6,.65,0,1,.3,.44,0,1,0,0,0);
        m[ARM]=lathe(20,-1,.42,.48,0,-.88,.89,.87,0,-.67,1,1,0,-.4,.87,.9,0,-.19,.78,.88,0,.2,.77,.97,.03,.53,.69,.8,0,.85,.58,.61,0,1,.46,.54,0);
        m[FOREARM]=lathe(18,-1,.69,.73,0,-.73,1,1,0,-.38,.99,.96,0,.3,.75,.76,0,.85,.55,.57,0,1,.55,.53,0);
        m[SHORTS]=lathe(24,-1,.83,.95,0,-.65,1,1,0,.25,.93,.91,0,.94,.84,.82,0,1,.84,.82,0,1,0,0,0);
        m[LEG]=lathe(20,-1,.9,.95,0,-.55,1,1,0,0,1,.99,0,.54,.8,.82,0,.94,.64,.65,0,1,.5,.5,0);
        m[SHIN]=lathe(20,-1,.78,.82,0,-.74,.83,.93,0,-.39,1,1,0,-.18,.97,1,0,.23,.69,.72,0,.74,.5,.53,0,1,.54,.59,0);
        m[FACE]=lathe(28,-1,0,0,.4,-.92,.52,.52,.43,-.65,.76,.76,.22,-.28,.92,.94,.08,.05,.94,.96,0,.55,.98,1,0,.86,.79,.78,-.03,1,0,0,0);
        m[HAIR]=lathe(26,-1,.95,.97,0,-.6,1,1,0,.42,1,.98,0,.79,.89,.85,0,1,.42,.48,.02,1,0,0,0);
        m[STRIP]=lathe(10,-1,1,1,0,1,1,1,0);
        return m;
    }
    static final String VERT=
        "attribute vec3 point, normal; uniform mat4 model, camera; varying vec3 n, pos;"+
        "void main(){ vec4 a=model*vec4(point,1.);pos=a.xyz;mat3 M=mat3(model);"+
        "vec3 ss=vec3(dot(M[0],M[0]),dot(M[1],M[1]),dot(M[2],M[2]));"+
        "n=normalize(M*(normal/max(ss,vec3(0.0000001))));gl_Position=camera*a;}";
    static final String FRAG=
        "precision highp float; varying vec3 n,pos; uniform vec3 color,eye; uniform vec4 feet;"+
        "float shade(vec2 v){return exp(-dot(v,v));}"+
        "void main(){vec3 N=normalize(n);vec3 c;"+
        "if(color.r<0.){vec2 p=pos.xz;vec2 g=abs(fract(p*2.+.5)-.5);"+
        "float grid=(1.-smoothstep(.001,.015,min(g.x,g.y)))*.07;"+
        "float r=length(p);float ring=1.-smoothstep(.003,.021,abs(r-1.10));"+
        "float oc=.54*shade((p-feet.xy)*vec2(8.,5.))+.54*shade((p-feet.zw)*vec2(8.,5.))+.42*shade(p*vec2(2.5,1.8));"+
        "c=mix(vec3(.037,.053,.11),vec3(.118,.18,.28)+vec3(.48,.77,1.)*grid,exp(-r*r*.32));"+
        "c+=vec3(.085,.29,.43)*ring;c*=1.-min(.84,oc);"+
        "}else{vec3 light=normalize(vec3(.54,.91,.69));float d=max(0.,dot(N,light));"+
        "float rim=pow(1.-max(0.,dot(N,eye)),3.);float back=max(0.,dot(N,normalize(vec3(-.6,.64,-.6))));"+
        "float spec=pow(max(0.,dot(N,normalize(light+eye))),32.);"+
        "c=color*(vec3(.44,.48,.56)+vec3(.67,.62,.56)*d+.09*N.y)+vec3(.13,.25,.38)*back*back+"+
        "vec3(.21,.32,.45)*rim*(.25+.75*back)+vec3(.15,.16,.17)*spec;"+
        "c*=.78+.22*smoothstep(0.,.20,pos.y);}gl_FragColor=vec4(c,1.);}";
}
