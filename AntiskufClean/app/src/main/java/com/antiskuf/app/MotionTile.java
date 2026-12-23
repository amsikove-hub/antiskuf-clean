package com.antiskuf.app;

import android.content.Context;
import android.graphics.ImageDecoder;
import android.graphics.Rect;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.*;
import android.widget.*;

/** Decode only visible loops. Never hold 78 active decoders in the catalogue. */
final class MotionTile extends FrameLayout implements ViewTreeObserver.OnScrollChangedListener {
    private final String id;
    private final Rect rect=new Rect();
    private final Runnable refresh=this::update;
    private Animatable loop;
    private boolean queued;
    MotionTile(Context c,String id) {
        super(c);
        this.id=id;
        setBackgroundColor(0xff090e1b);
    }
    @Override public boolean onInterceptTouchEvent(MotionEvent e){return true;}
    @Override protected void onAttachedToWindow(){
        super.onAttachedToWindow();
        getViewTreeObserver().addOnScrollChangedListener(this);
        onScrollChanged();
    }
    @Override protected void onDetachedFromWindow(){
        getViewTreeObserver().removeOnScrollChangedListener(this);
        removeCallbacks(refresh);queued=false;
        release();
        super.onDetachedFromWindow();
    }
    @Override public void onScrollChanged(){
        if(!queued&&isAttachedToWindow()){queued=true;postOnAnimation(refresh);}
    }
    @Override protected void onWindowVisibilityChanged(int visibility){
        super.onWindowVisibilityChanged(visibility);
        if(visibility==VISIBLE)onScrollChanged();else release();
    }
    @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
        super.onSizeChanged(w,h,oldW,oldH);onScrollChanged();
    }
    private void release(){
        if(loop!=null){loop.stop();loop=null;}
        if(getChildCount()!=0)removeAllViews();
    }
    private void update(){
        queued=false;
        if(!isAttachedToWindow()||getWindowVisibility()!=VISIBLE||!isShown()||!getLocalVisibleRect(rect)){
            release();return;
        }
        if(getChildCount()>0)return;
        if(Build.VERSION.SDK_INT>=28){
            try{
                Drawable drawable=Decoder.load(getContext(),id);
                ImageView image=new ImageView(getContext());
                image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                image.setImageDrawable(drawable);
                addView(image,new LayoutParams(-1,-1));
                loop=(Animatable)drawable;loop.start();return;
            }catch(Exception ignored){}
        }
        // Android 8 lacks AnimatedImageDrawable. Use the same live rig as the player.
        addView(new CoachView(getContext(),id,null,()->{}),new LayoutParams(-1,-1));
    }
    boolean isRunning(){return loop!=null?loop.isRunning():getChildCount()>0&&getChildAt(0) instanceof CoachView;}
    @android.annotation.TargetApi(28)
    private static final class Decoder{
        static Drawable load(Context c,String id)throws java.io.IOException{
            AnimatedImageDrawable clip=(AnimatedImageDrawable)ImageDecoder.decodeDrawable(
                ImageDecoder.createSource(c.getAssets(),"coach/"+id+".webp"));
            clip.setRepeatCount(AnimatedImageDrawable.REPEAT_INFINITE);
            return clip;
        }
    }
}
