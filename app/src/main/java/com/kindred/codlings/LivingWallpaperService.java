package com.kindred.codlings;

import android.graphics.*;
import android.os.*;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import java.util.*;
import org.json.JSONObject;

/** Visibility-gated illustrated wallpaper. The prior EGL implementation is archived in docs. */
public final class LivingWallpaperService extends WallpaperService {
  static volatile long framesDrawn;
  static volatile boolean lastVisibility;
  @Override public Engine onCreateEngine(){return new LivingEngine();}
  private final class LivingEngine extends Engine {
    private HandlerThread worker;private Handler loop;
    private volatile boolean visible,surface,dead;
    private IllustratedPainter painter;
    private long refreshed;
    private boolean reduced;
    private final Runnable draw=new Runnable(){public void run(){
      if(dead||!visible||!surface)return;
      Canvas canvas=null;
      try{
        if(painter==null||System.currentTimeMillis()-refreshed>30_000)refresh();
        canvas=getSurfaceHolder().lockCanvas();
        if(canvas!=null){painter.draw(canvas,canvas.getWidth(),canvas.getHeight(),android.os.SystemClock.uptimeMillis(),reduced,getResources().getDisplayMetrics().density);framesDrawn++;}
      }catch(RuntimeException ignored){}finally{if(canvas!=null)try{getSurfaceHolder().unlockCanvasAndPost(canvas);}catch(RuntimeException ignored){}}
      if(!dead&&visible&&surface)loop.postDelayed(this,reduced?1000:120);
    }};
    private void refresh(){
      List<JSONObject> all=WorldRepository.get(LivingWallpaperService.this).snapshot(),shown=new ArrayList<>();
      boolean biome=getSharedPreferences("settings",MODE_PRIVATE).getBoolean("wallpaperBiome",true);
      if(biome)for(JSONObject c:all)if("Biome".equals(c.optString("home")))shown.add(c);
      if(shown.isEmpty()){JSONObject primary=WorldState.primary(all);if(primary!=null)shown.add(primary);}
      reduced=getSharedPreferences("settings",MODE_PRIVATE).getBoolean("reducedMotion",false)
          ||((PowerManager)getSystemService(POWER_SERVICE)).isPowerSaveMode();
      painter=new IllustratedPainter(LivingWallpaperService.this,shown,shown.size()>1?IllustratedPainter.Mode.BIOME:IllustratedPainter.Mode.SINGLE,1024);
      refreshed=System.currentTimeMillis();
    }
    @Override public void onCreate(SurfaceHolder holder){super.onCreate(holder);worker=new HandlerThread("kindred-painted-wallpaper");worker.start();loop=new Handler(worker.getLooper());setTouchEventsEnabled(false);}
    @Override public void onVisibilityChanged(boolean showing){visible=showing;lastVisibility=showing;loop.removeCallbacks(draw);if(showing&&surface)loop.post(draw);}
    @Override public void onSurfaceCreated(SurfaceHolder holder){surface=true;if(visible)loop.post(draw);}
    @Override public void onSurfaceChanged(SurfaceHolder holder,int format,int width,int height){surface=true;loop.removeCallbacks(draw);if(visible)loop.post(draw);}
    @Override public void onSurfaceDestroyed(SurfaceHolder holder){surface=false;loop.removeCallbacks(draw);super.onSurfaceDestroyed(holder);}
    @Override public void onDestroy(){dead=true;visible=false;lastVisibility=false;loop.removeCallbacksAndMessages(null);worker.quitSafely();super.onDestroy();}
  }
}
