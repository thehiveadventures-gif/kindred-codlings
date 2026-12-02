package com.kindred.codlings;

import android.content.Context;
import android.graphics.PixelFormat;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.os.Looper;
import android.view.*;
import java.util.*;
import org.json.JSONObject;

/** One surface for the entire biome, with orbit, pinch zoom and touch selection. */
public class SceneView extends GLSurfaceView {
  public interface Selection {
    void select(String id);
  }

  public final SceneRenderer scene;
  private final List<JSONObject> residents;
  private final Selection selection;
  private final Handler clock = new Handler(Looper.getMainLooper());
  private boolean paused, attached;
  private long frameDelay = 33;
  private float startX, startY, lastX, lastY;
  private boolean gestureMoved, multiTouch;
  private final int touchSlop;
  private final ScaleGestureDetector scale;
  private final Runnable frame =
      new Runnable() {
        @Override
        public void run() {
          if (attached && !paused) {
            requestRender();
            clock.postDelayed(this, frameDelay);
          }
        }
      };

  public void setFrameDelay(long millis) {
    frameDelay = Math.max(33, millis);
  }

  public SceneView(
      Context context,
      List<JSONObject> residents,
      boolean shared,
      boolean transparent,
      Selection selection) {
    super(context);
    this.residents = new ArrayList<>(residents);
    this.selection = selection;
    touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    setEGLContextClientVersion(2);
    if (transparent) {
      setZOrderOnTop(true);
      setEGLConfigChooser(8, 8, 8, 8, 16, 0);
      getHolder().setFormat(PixelFormat.TRANSLUCENT);
    }
    setPreserveEGLContextOnPause(true);
    scene = new SceneRenderer(context, residents, shared, transparent);
    if (scene.reducedMotion) frameDelay = 250;
    setRenderer(scene);
    setRenderMode(RENDERMODE_WHEN_DIRTY);
    setContentDescription(
        shared
            ? "Shared 3D biome. Drag to orbit. Pinch to zoom. Tap a resident to open their profile."
            : "Animated 3D Codling. Drag to orbit and pinch to zoom.");
    scale =
        new ScaleGestureDetector(
            context,
            new ScaleGestureDetector.SimpleOnScaleGestureListener() {
              @Override
              public boolean onScale(ScaleGestureDetector d) {
                scene.distance =
                    Math.max(
                        shared ? 5f : 2.2f,
                        Math.min(shared ? 16f : 6f, scene.distance / d.getScaleFactor()));
                requestRender();
                return true;
              }
            });
  }

  @Override
  protected void onAttachedToWindow() {
    super.onAttachedToWindow();
    attached = true;
    clock.removeCallbacks(frame);
    clock.post(frame);
  }

  @Override
  protected void onDetachedFromWindow() {
    attached = false;
    clock.removeCallbacks(frame);
    super.onDetachedFromWindow();
  }

  @Override
  public void onPause() {
    paused = true;
    clock.removeCallbacks(frame);
    super.onPause();
  }

  @Override
  public void onResume() {
    super.onResume();
    paused = false;
    clock.removeCallbacks(frame);
    if (attached) clock.post(frame);
  }

  @Override
  public boolean onTouchEvent(MotionEvent e) {
    if (e.getPointerCount() > 1) multiTouch = true;
    scale.onTouchEvent(e);
    switch (e.getActionMasked()) {
      case MotionEvent.ACTION_DOWN:
        gestureMoved = multiTouch = false;
        startX = lastX = e.getX();
        startY = lastY = e.getY();
        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
        return true;
      case MotionEvent.ACTION_POINTER_DOWN:
        multiTouch = true;
        return true;
      case MotionEvent.ACTION_MOVE:
        if (Math.hypot(e.getX() - startX, e.getY() - startY) > touchSlop) gestureMoved = true;
        if (!scale.isInProgress() && !multiTouch) {
          scene.yaw += (e.getX() - lastX) * .4f;
          scene.pitch = Math.max(-5, Math.min(65, scene.pitch + (e.getY() - lastY) * .18f));
        }
        lastX = e.getX();
        lastY = e.getY();
        requestRender();
        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
        return true;
      case MotionEvent.ACTION_UP:
        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
        if (!gestureMoved && !multiTouch
            && Math.hypot(e.getX() - startX, e.getY() - startY) <= touchSlop) {
          float[][] points = scene.screenPoints;
          int selected = -1;
          double best = 110 * getResources().getDisplayMetrics().density;
          for (int i = 0; i < points.length; i++) {
            double distance = Math.hypot(e.getX() - points[i][0], e.getY() - points[i][1]);
            if (distance < best) {
              best = distance;
              selected = i;
            }
          }
          performClick();
          if (selected >= 0 && selection != null)
            selection.select(residents.get(selected).optString("id"));
        }
        return true;
      case MotionEvent.ACTION_CANCEL:
        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
        return true;
      default:
        return true;
    }
  }

  @Override
  public boolean performClick() {
    super.performClick();
    return true;
  }

  public List<JSONObject> positions() {
    List<JSONObject> result = new ArrayList<>();
    List<SceneMotion.Pose> poses = scene.lastPoses;
    try {
      for (int i = 0; i < Math.min(residents.size(), poses.size()); i++) {
        SceneMotion.Pose p = poses.get(i);
        result.add(
            new JSONObject()
                .put("id", residents.get(i).getString("id"))
                .put("x", p.x)
                .put("z", p.z)
                .put("yaw", p.yaw)
                .put("at", System.currentTimeMillis()));
      }
    } catch (Exception ignored) {
    }
    return result;
  }
}
