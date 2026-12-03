package com.kindred.codlings;

import android.graphics.*;
import android.opengl.*;
import android.os.*;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import java.io.*;
import java.nio.*;
import java.util.*;
import org.json.JSONObject;

/** Reuses the real 3D world on a visibility-gated EGL surface, with a last-good visual fallback. */
public final class LivingWallpaperService extends WallpaperService {
  static volatile long framesDrawn;
  static volatile boolean lastVisibility;

  @Override
  public Engine onCreateEngine() {
    return new LivingEngine();
  }

  private final class LivingEngine extends Engine {
    private HandlerThread worker;
    private Handler loop;
    private volatile boolean visible, surface, dead;
    private int width = 1, height = 1;
    private EGLDisplay display = EGL14.EGL_NO_DISPLAY;
    private EGLContext context = EGL14.EGL_NO_CONTEXT;
    private EGLSurface window = EGL14.EGL_NO_SURFACE;
    private SceneRenderer renderer;
    private long refreshed, cached, retryAt;
    private int retries;
    private final File cachedFile = new File(getFilesDir(), "wallpaper-last-good.png");
    private final Runnable draw =
        new Runnable() {
          public void run() {
            if (dead || !visible || !surface) return;
            try {
              if (System.currentTimeMillis() < retryAt) {
                loop.postDelayed(this, 1000);
                return;
              }
              if (display == EGL14.EGL_NO_DISPLAY) createEgl();
              if (renderer == null || System.currentTimeMillis() - refreshed > 30_000) refresh();
              renderer.onDrawFrame(null);
              if (renderer.hasFrame()) framesDrawn++;
              if (!renderer.failure.isEmpty()) throw new IllegalStateException(renderer.failure);
              if (System.currentTimeMillis() - cached > 60_000 && renderer.hasFrame()) {
                try {
                  cacheFrame();
                } catch (IOException | RuntimeException | OutOfMemoryError ignored) {
                }
                cached = System.currentTimeMillis();
              }
              if (!EGL14.eglSwapBuffers(display, window))
                throw new IllegalStateException("Wallpaper surface changed");
              retries = 0;
            } catch (Exception | OutOfMemoryError e) {
              release();
              fallback();
              retries++;
              retryAt = System.currentTimeMillis() + Math.min(60_000, retries * 5_000L);
            }
            if (visible && surface && !dead)
              loop.postDelayed(
                  this,
                  ((PowerManager) getSystemService(POWER_SERVICE)).isPowerSaveMode() ? 250 : 100);
          }
        };

    @Override
    public void onCreate(SurfaceHolder holder) {
      super.onCreate(holder);
      worker = new HandlerThread("kindred-wallpaper");
      worker.start();
      loop = new Handler(worker.getLooper());
      setTouchEventsEnabled(false);
    }

    @Override
    public void onVisibilityChanged(boolean showing) {
      visible = showing;
      lastVisibility = showing;
      loop.removeCallbacks(draw);
      if (showing && surface) loop.post(draw);
      else loop.post(() -> release());
    }

    @Override
    public void onSurfaceCreated(SurfaceHolder holder) {
      surface = true;
      if (visible) loop.post(draw);
    }

    @Override
    public void onSurfaceChanged(SurfaceHolder holder, int format, int w, int h) {
      width = w;
      height = h;
      surface = true;
      loop.removeCallbacks(draw);
      loop.post(
          () -> {
            release();
            if (visible) loop.post(draw);
          });
    }

    @Override
    public void onSurfaceDestroyed(SurfaceHolder holder) {
      surface = false;
      loop.removeCallbacks(draw);
      loop.post(this::release);
      super.onSurfaceDestroyed(holder);
    }

    private void createEgl() {
      display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
      if (display == EGL14.EGL_NO_DISPLAY
          || !EGL14.eglInitialize(display, new int[2], 0, new int[2], 0))
        throw new IllegalStateException("EGL unavailable");
      int[] attrs = {
        EGL14.EGL_RED_SIZE,
        8,
        EGL14.EGL_GREEN_SIZE,
        8,
        EGL14.EGL_BLUE_SIZE,
        8,
        EGL14.EGL_ALPHA_SIZE,
        8,
        EGL14.EGL_DEPTH_SIZE,
        16,
        EGL14.EGL_RENDERABLE_TYPE,
        EGL14.EGL_OPENGL_ES2_BIT,
        EGL14.EGL_SURFACE_TYPE,
        EGL14.EGL_WINDOW_BIT,
        EGL14.EGL_NONE
      };
      EGLConfig[] config = new EGLConfig[1];
      int[] count = new int[1];
      if (!EGL14.eglChooseConfig(display, attrs, 0, config, 0, 1, count, 0) || count[0] == 0)
        throw new IllegalStateException("EGL configuration unavailable");
      context =
          EGL14.eglCreateContext(
              display,
              config[0],
              EGL14.EGL_NO_CONTEXT,
              new int[] {EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE},
              0);
      window =
          EGL14.eglCreateWindowSurface(
              display, config[0], getSurfaceHolder().getSurface(), new int[] {EGL14.EGL_NONE}, 0);
      if (context == EGL14.EGL_NO_CONTEXT
          || window == EGL14.EGL_NO_SURFACE
          || !EGL14.eglMakeCurrent(display, window, window, context))
        throw new IllegalStateException("Wallpaper surface unavailable");
      renderer = null;
    }

    private void refresh() {
      List<JSONObject> all = WorldRepository.get(LivingWallpaperService.this).snapshot(),
          shown = new ArrayList<>();
      boolean biome =
          getSharedPreferences("settings", MODE_PRIVATE).getBoolean("wallpaperBiome", true);
      if (biome) for (JSONObject c : all) if ("Biome".equals(c.optString("home"))) shown.add(c);
      if (shown.isEmpty()) {
        JSONObject primary = WorldState.primary(all);
        if (primary != null) shown.add(primary);
      }
      if (renderer != null) renderer.release();
      renderer = new SceneRenderer(LivingWallpaperService.this, shown, biome, false);
      renderer.onSurfaceCreated(null, null);
      renderer.onSurfaceChanged(null, width, height);
      refreshed = System.currentTimeMillis();
    }

    private void cacheFrame() throws IOException {
      if (width <= 0 || height <= 0) return;
      int w = Math.min(480, width),
          h = Math.min(1040, Math.max(1, Math.round(w * height / (float) width)));
      int[] framebuffer = new int[1], texture = new int[1], depth = new int[1];
      Bitmap image = null, raw = null;
      try {
        GLES20.glGenFramebuffers(1, framebuffer, 0);
        GLES20.glGenTextures(1, texture, 0);
        GLES20.glGenRenderbuffers(1, depth, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture[0]);
        GLES20.glTexParameteri(
            GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(
            GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexImage2D(
            GLES20.GL_TEXTURE_2D,
            0,
            GLES20.GL_RGBA,
            w,
            h,
            0,
            GLES20.GL_RGBA,
            GLES20.GL_UNSIGNED_BYTE,
            null);
        GLES20.glBindRenderbuffer(GLES20.GL_RENDERBUFFER, depth[0]);
        GLES20.glRenderbufferStorage(GLES20.GL_RENDERBUFFER, GLES20.GL_DEPTH_COMPONENT16, w, h);
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, framebuffer[0]);
        GLES20.glFramebufferTexture2D(
            GLES20.GL_FRAMEBUFFER,
            GLES20.GL_COLOR_ATTACHMENT0,
            GLES20.GL_TEXTURE_2D,
            texture[0],
            0);
        GLES20.glFramebufferRenderbuffer(
            GLES20.GL_FRAMEBUFFER, GLES20.GL_DEPTH_ATTACHMENT, GLES20.GL_RENDERBUFFER, depth[0]);
        if (GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER)
            != GLES20.GL_FRAMEBUFFER_COMPLETE)
          throw new IOException("Wallpaper cache surface unavailable");
        renderer.onSurfaceChanged(null, w, h);
        renderer.onDrawFrame(null);
        ByteBuffer buffer = ByteBuffer.allocateDirect(w * h * 4);
        GLES20.glReadPixels(0, 0, w, h, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, buffer);
        raw = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        buffer.rewind();
        raw.copyPixelsFromBuffer(buffer);
        android.graphics.Matrix flip = new android.graphics.Matrix();
        flip.setScale(1, -1);
        image = Bitmap.createBitmap(raw, 0, 0, w, h, flip, true);
        File temp = File.createTempFile("wallpaper-cache-", ".tmp", getFilesDir());
        try (FileOutputStream out = new FileOutputStream(temp)) {
          if (!image.compress(Bitmap.CompressFormat.PNG, 100, out))
            throw new IOException("Cache write failed");
          out.getFD().sync();
        }
        if (!temp.renameTo(cachedFile)) temp.delete();
      } finally {
        if (raw != null) raw.recycle();
        if (image != null && image != raw) image.recycle();
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
        GLES20.glDeleteFramebuffers(1, framebuffer, 0);
        GLES20.glDeleteTextures(1, texture, 0);
        GLES20.glDeleteRenderbuffers(1, depth, 0);
        renderer.onSurfaceChanged(null, width, height);
      }
    }

    private void fallback() {
      try {
        Canvas canvas = getSurfaceHolder().lockCanvas();
        if (canvas != null) {
          try {
            canvas.drawColor(Ui.BG);
            Bitmap last = BitmapFactory.decodeFile(cachedFile.getAbsolutePath());
            if (last != null) {
              canvas.drawBitmap(
                  last,
                  null,
                  new Rect(0, 0, canvas.getWidth(), canvas.getHeight()),
                  new Paint(Paint.FILTER_BITMAP_FLAG));
              last.recycle();
            } else {
              Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
              paint.setColor(Ui.ACCENT);
              paint.setTextSize(24);
              canvas.drawText("Kindred · your world is safe", 24, canvas.getHeight() / 2f, paint);
            }
          } finally {
            getSurfaceHolder().unlockCanvasAndPost(canvas);
          }
        }
      } catch (Exception ignored) {
      }
    }

    private void release() {
      if (display != EGL14.EGL_NO_DISPLAY) {
        if (renderer != null) renderer.release();
        EGL14.eglMakeCurrent(
            display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
        if (window != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display, window);
        if (context != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display, context);
        EGL14.eglTerminate(display);
      }
      display = EGL14.EGL_NO_DISPLAY;
      context = EGL14.EGL_NO_CONTEXT;
      window = EGL14.EGL_NO_SURFACE;
      renderer = null;
    }

    @Override
    public void onDestroy() {
      dead = true;
      visible = false;
      loop.removeCallbacksAndMessages(null);
      loop.post(
          () -> {
            release();
            worker.quitSafely();
          });
      super.onDestroy();
    }
  }
}
