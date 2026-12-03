package com.kindred.codlings;

import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.function.Consumer;
import org.json.JSONObject;

/** Animated paintings plus native touch/keyboard/accessibility controls. The 3D renderer is parked. */
public final class IllustratedSceneView extends FrameLayout {
  public final IllustratedPainter painter;
  public final boolean reducedMotion;
  public volatile long framesDrawn;
  public volatile boolean paused;
  private int delay=90;
  private final View canvasView;
  public IllustratedSceneView(Context context,List<JSONObject> residents,IllustratedPainter.Mode mode,Consumer<String> selected) {
    this(context,residents,mode,selected,1024);
  }
  public IllustratedSceneView(Context context,List<JSONObject> residents,IllustratedPainter.Mode mode,Consumer<String> selected,int edge) {
    super(context);
    reducedMotion=context.getSharedPreferences("settings",Context.MODE_PRIVATE).getBoolean("reducedMotion",false)
        || android.provider.Settings.Global.getFloat(context.getContentResolver(),android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,1)==0;
    painter=new IllustratedPainter(context,residents,mode,edge);
    setTag("illustrated-scene");
    canvasView=new View(context) {
      @Override protected void onDraw(Canvas canvas) {
        painter.draw(canvas,getWidth(),getHeight(),android.os.SystemClock.uptimeMillis(),reducedMotion,getResources().getDisplayMetrics().density);
        framesDrawn++;
        if(!paused&&!reducedMotion&&isAttachedToWindow()&&getWindowVisibility()==VISIBLE) postInvalidateDelayed(delay);
      }
    };
    canvasView.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    addView(canvasView,new FrameLayout.LayoutParams(-1,-1));
    if(selected!=null) for(int slot=0;slot<painter.places();slot++) {
      final int index=slot; JSONObject c=slot<residents.size()?residents.get(slot):null;
      Button button=new Button(context); button.setText(""); button.setBackgroundColor(Color.TRANSPARENT);
      button.setForeground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x55e1c27f), null, new android.graphics.drawable.ColorDrawable(Color.WHITE)));
      button.setTag("illustrated-place-"+slot); button.setFocusable(true);
      button.setContentDescription(c==null?"Empty Nursery place "+(slot+1)+". Awaken a Codling.":c.optString("name")+". Open or interact with this illustrated companion.");
      button.setOnClickListener(v->selected.accept(index<residents.size()?residents.get(index).optString("id"):""));
      button.setOnTouchListener(new OnTouchListener(){
        float downX,downY; boolean moved,multiple;
        public boolean onTouch(View v,MotionEvent event){
          int action=event.getActionMasked();
          if(action==MotionEvent.ACTION_DOWN){downX=event.getX();downY=event.getY();moved=false;multiple=false;v.setPressed(true);return true;}
          if(event.getPointerCount()>1||action==MotionEvent.ACTION_POINTER_DOWN)multiple=true;
          if(action==MotionEvent.ACTION_MOVE&&Math.hypot(event.getX()-downX,event.getY()-downY)>ViewConfiguration.get(context).getScaledTouchSlop()){
            moved=true;v.setPressed(false);getParent().requestDisallowInterceptTouchEvent(false);
          }
          if(action==MotionEvent.ACTION_UP){v.setPressed(false);if(!moved&&!multiple)v.performClick();return true;}
          if(action==MotionEvent.ACTION_CANCEL){moved=true;v.setPressed(false);}
          return true;
        }
      });
      addView(button,new FrameLayout.LayoutParams(1,1));
    }
  }
  @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
    canvasView.layout(0,0,getWidth(),getHeight());
    for(int i=1;i<getChildCount();i++){
      RectF box=painter.place(i-1,getWidth(),getHeight());View button=getChildAt(i);
      button.measure(MeasureSpec.makeMeasureSpec(Math.round(box.width()),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(Math.round(box.height()),MeasureSpec.EXACTLY));
      button.layout(Math.round(box.left),Math.round(box.top),Math.round(box.right),Math.round(box.bottom));
    }
  }
  public void setFrameDelay(int ms){delay=Math.max(66,ms);}
  public void onPause(){paused=true;}
  public void onResume(){paused=false;canvasView.invalidate();}
  @Override protected void onAttachedToWindow(){super.onAttachedToWindow();onResume();}
  @Override protected void onDetachedFromWindow(){onPause();super.onDetachedFromWindow();}
}
