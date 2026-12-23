package com.antiskuf.app;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.SurfaceTexture;
import android.opengl.*;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.view.*;
import android.widget.SeekBar;
import java.nio.*;
import static android.opengl.EGL14.*;
import static android.opengl.GLES20.*;

/** Composited with the ScrollView. EGL and all GL objects belong to one worker. */
final class CoachView extends TextureView implements TextureView.SurfaceTextureListener {
    private final String id;
    private final Rect visible=new Rect();
    private Worker worker;
    private boolean playing=true,slow,scheduled,failed;
    private double phase,orbit;
    private long last;
    private float firstX,firstY,prevX;
    private boolean dragged;
    private final double period;
    private final SeekBar bar;
    private final Runnable error;
    private final Runnable next=this::tick;

    CoachView(Context c,String id,SeekBar bar,Runnable error){
        super(c);
        this.id=id;this.bar=bar;this.error=error;
        period=new CoachScene(id).period;
        setContentDescription("Трёхмерная демонстрация. Проведи по горизонтали для поворота");
        setSurfaceTextureListener(this);
    }
    void toggle(){playing=!playing;last=0;schedule();}
    void speed(){slow=!slow;last=0;schedule();}
    void seek(double value){playing=false;phase=value;last=0;schedule();}
    void step(int direction){seek((phase+direction/(30*period)+1)%1);}
    void reset(){orbit=0;schedule();}
    boolean isPlaying(){return playing;}
    boolean isSlow(){return slow;}
    @Override public boolean onTouchEvent(MotionEvent e){
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                firstX=prevX=e.getX();firstY=e.getY();dragged=false;return true;
            case MotionEvent.ACTION_MOVE:
                if(!dragged&&Math.abs(e.getX()-firstX)>ViewConfiguration.get(getContext()).getScaledTouchSlop()
                   &&Math.abs(e.getX()-firstX)>Math.abs(e.getY()-firstY)){
                    dragged=true;getParent().requestDisallowInterceptTouchEvent(true);
                }
                if(dragged){orbit-=(e.getX()-prevX)*Math.PI*1.7/Math.max(1,getWidth());schedule();}
                prevX=e.getX();return true;
            case MotionEvent.ACTION_UP:
                if(!dragged)performClick();
                return true;
            default:return true;
        }
    }
    @Override public boolean performClick(){super.performClick();return true;}
    private void schedule(){
        if(!scheduled&&worker!=null&&!failed&&getWindowVisibility()==VISIBLE&&isShown()){
            scheduled=true;postOnAnimation(next);
        }
    }
    private void tick(){
        scheduled=false;
        if(worker==null||!isShown()||getWindowVisibility()!=VISIBLE||failed){last=0;return;}
        if(!getLocalVisibleRect(visible)){
            last=0;
            if(playing){scheduled=true;postDelayed(next,150);}
            return;
        }
        long now=SystemClock.uptimeMillis();
        if(playing&&last!=0)phase=(phase+Math.min(68,now-last)/(period*(slow?2000:1000)))%1;
        last=now;
        if(bar!=null&&!bar.isPressed())bar.setProgress((int)(phase*bar.getMax()));
        if(!worker.pending){
            worker.pending=true;
            worker.draw(phase,orbit,getWidth(),getHeight());
        }else schedule();
        if(playing)schedule();
    }
    @Override protected void onWindowVisibilityChanged(int state){super.onWindowVisibilityChanged(state);last=0;if(state==VISIBLE)schedule();}
    @Override protected void onVisibilityChanged(View v,int state){super.onVisibilityChanged(v,state);last=0;if(state==VISIBLE)schedule();}
    public void onSurfaceTextureAvailable(SurfaceTexture texture,int w,int h){
        worker=new Worker(texture);last=0;schedule();
    }
    public void onSurfaceTextureSizeChanged(SurfaceTexture texture,int w,int h){schedule();}
    public void onSurfaceTextureUpdated(SurfaceTexture texture){}
    public boolean onSurfaceTextureDestroyed(SurfaceTexture texture){
        removeCallbacks(next);scheduled=false;
        Worker old=worker;worker=null;
        if(old==null)return true;
        old.handler.post(()->{try{old.release();}finally{texture.release();old.thread.quitSafely();}});
        return false;
    }
    private final class Worker {
        final HandlerThread thread=new HandlerThread("CoachGL");
        final Handler handler;
        final CoachScene scene=new CoachScene(id);
        EGLDisplay display=EGL_NO_DISPLAY;
        EGLSurface surface=EGL_NO_SURFACE;
        EGLContext context=EGL_NO_CONTEXT;
        volatile boolean pending;
        boolean broken;
        int program,model,camera,eye,color,feet;
        final int[] offsets=new int[13],lengths=new int[13];
        Worker(SurfaceTexture texture){
            thread.start();handler=new Handler(thread.getLooper());
            handler.post(()->{
                try{init(texture);}catch(RuntimeException ex){fail(ex);}
            });
        }
        void fail(Exception ex){
            broken=true;
            android.util.Log.e("CoachGL","Renderer unavailable",ex);
            CoachView.this.post(()->{if(worker==this){failed=true;error.run();}});
        }
        void check(boolean ok){if(!ok)throw new IllegalStateException("EGL "+eglGetError());}
        int shader(int type,String text){
            int s=glCreateShader(type);glShaderSource(s,text);glCompileShader(s);
            int[] ok={0};glGetShaderiv(s,GL_COMPILE_STATUS,ok,0);
            if(ok[0]!=1)throw new IllegalStateException(glGetShaderInfoLog(s));
            return s;
        }
        void init(SurfaceTexture texture){
            display=eglGetDisplay(EGL_DEFAULT_DISPLAY);
            int[] version=new int[2];check(eglInitialize(display,version,0,version,1));
            EGLConfig[] configs=new EGLConfig[1];int[] total={0};
            for(int samples:new int[]{4,0}){
                int[] attributes={EGL_RENDERABLE_TYPE,EGL_OPENGL_ES2_BIT,EGL_SURFACE_TYPE,EGL_WINDOW_BIT,
                    EGL_RED_SIZE,8,EGL_GREEN_SIZE,8,EGL_BLUE_SIZE,8,EGL_DEPTH_SIZE,16,EGL_SAMPLES,samples,EGL_NONE};
                if(eglChooseConfig(display,attributes,0,configs,0,1,total,0)&&total[0]>0)break;
            }
            check(total[0]>0);
            context=eglCreateContext(display,configs[0],EGL_NO_CONTEXT,new int[]{EGL_CONTEXT_CLIENT_VERSION,2,EGL_NONE},0);
            check(context!=EGL_NO_CONTEXT);
            surface=eglCreateWindowSurface(display,configs[0],texture,new int[]{EGL_NONE},0);
            check(surface!=EGL_NO_SURFACE);check(eglMakeCurrent(display,surface,surface,context));
            program=glCreateProgram();
            glAttachShader(program,shader(GL_VERTEX_SHADER,CoachMesh.VERT));
            glAttachShader(program,shader(GL_FRAGMENT_SHADER,CoachMesh.FRAG));
            glBindAttribLocation(program,0,"point");glBindAttribLocation(program,1,"normal");glLinkProgram(program);
            glGetProgramiv(program,GL_LINK_STATUS,total,0);
            if(total[0]!=1)throw new IllegalStateException(glGetProgramInfoLog(program));
            glUseProgram(program);
            model=glGetUniformLocation(program,"model");camera=glGetUniformLocation(program,"camera");
            eye=glGetUniformLocation(program,"eye");color=glGetUniformLocation(program,"color");feet=glGetUniformLocation(program,"feet");
            CoachMesh.Shape[] meshes=CoachMesh.build();
            int nv=0,ni=0;
            for(CoachMesh.Shape mesh:meshes){nv+=mesh.data.length;ni+=mesh.indices.length;}
            FloatBuffer vertices=ByteBuffer.allocateDirect(nv*4).order(ByteOrder.nativeOrder()).asFloatBuffer();
            ShortBuffer indices=ByteBuffer.allocateDirect(ni*2).order(ByteOrder.nativeOrder()).asShortBuffer();
            for(int m=0;m<meshes.length;m++){
                CoachMesh.Shape shape=meshes[m];int base=vertices.position()/6;
                offsets[m]=indices.position()*2;lengths[m]=shape.indices.length;
                for(short i:shape.indices)indices.put((short)(base+i));
                vertices.put(shape.data);
            }
            vertices.rewind();indices.rewind();
            int[] buffers=new int[2];glGenBuffers(2,buffers,0);
            glBindBuffer(GL_ARRAY_BUFFER,buffers[0]);glBufferData(GL_ARRAY_BUFFER,nv*4,vertices,GL_STATIC_DRAW);
            glBindBuffer(GL_ELEMENT_ARRAY_BUFFER,buffers[1]);glBufferData(GL_ELEMENT_ARRAY_BUFFER,ni*2,indices,GL_STATIC_DRAW);
            for(int i=0;i<2;i++){glEnableVertexAttribArray(i);glVertexAttribPointer(i,3,GL_FLOAT,false,24,i*12);}
            glEnable(GL_DEPTH_TEST);glClearColor(.037f,.053f,.11f,1);
        }
        void draw(double phase,double orbit,int w,int h){
            handler.post(()->{
                try{
                    if(broken||w<=0||h<=0)return;
                    scene.pose(phase);scene.project((double)w/h,orbit);
                    glViewport(0,0,w,h);glClear(GL_COLOR_BUFFER_BIT|GL_DEPTH_BUFFER_BIT);
                    glUniformMatrix4fv(camera,1,false,scene.camera,0);
                    glUniform3fv(eye,1,scene.eye,0);glUniform4fv(feet,1,scene.feet,0);
                    for(int i=0;i<scene.count;i++){
                        int m=scene.parts[i],c=scene.colors[i];
                        glUniformMatrix4fv(model,1,false,scene.matrices,i*16);
                        if(m==CoachMesh.FLOOR)glUniform3f(color,-1,0,0);
                        else glUniform3f(color,((c>>16)&255)/255f,((c>>8)&255)/255f,(c&255)/255f);
                        glDrawElements(GL_TRIANGLES,lengths[m],GL_UNSIGNED_SHORT,offsets[m]);
                    }
                    check(eglSwapBuffers(display,surface));
                }catch(RuntimeException ex){fail(ex);}finally{pending=false;}
            });
        }
        void release(){
            if(display==EGL_NO_DISPLAY)return;
            eglMakeCurrent(display,EGL_NO_SURFACE,EGL_NO_SURFACE,EGL_NO_CONTEXT);
            if(surface!=EGL_NO_SURFACE)eglDestroySurface(display,surface);
            if(context!=EGL_NO_CONTEXT)eglDestroyContext(display,context);
            eglTerminate(display);eglReleaseThread();
        }
    }
}
