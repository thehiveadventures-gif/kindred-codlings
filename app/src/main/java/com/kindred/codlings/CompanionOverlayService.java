package com.kindred.codlings;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;
import org.json.JSONObject;

/**
 * User-started, stoppable visual overlay. Microphone belongs only to the visible conversation
 * activity.
 */
public final class CompanionOverlayService extends Service {
  public static volatile boolean running;
  private WindowManager windows;
  private WindowManager.LayoutParams position;
  private LinearLayout panel;
  private IllustratedSceneView scene;
  private String primaryId = "", lastState = "";
  private long artRevision;
  private boolean visible = true;
  private final Handler clock = new Handler(Looper.getMainLooper());
  private final Runnable refresh =
      new Runnable() {
        public void run() {
          if (!running) return;
          if (!Settings.canDrawOverlays(CompanionOverlayService.this)) {
            stopSelf();
            return;
          }
          JSONObject primary =
              WorldState.primary(WorldRepository.get(CompanionOverlayService.this).snapshot());
          if (primary == null) {
            stopSelf();
            return;
          }
          if (!primaryId.equals(primary.optString("id")) || !lastState.equals(primary.toString()) || artRevision != getSharedPreferences("settings", MODE_PRIVATE).getLong("artRevision",0))
            show(primary);
          if (!getSharedPreferences("settings", MODE_PRIVATE).getBoolean("screenAwareness", false))
            ScreenObservation.current = "";
          clock.postDelayed(this, 20_000);
        }
      };
  private final BroadcastReceiver screenState =
      new BroadcastReceiver() {
        public void onReceive(Context c, Intent i) {
          visible = Intent.ACTION_SCREEN_ON.equals(i.getAction());
          if (panel != null) panel.setVisibility(visible ? View.VISIBLE : View.INVISIBLE);
          if (scene != null) {
            if (visible) scene.onResume();
            else scene.onPause();
          }
          if (!visible) ScreenObservation.current = "";
        }
      };

  @Override
  public void onCreate() {
    super.onCreate();
    windows = (WindowManager) getSystemService(WINDOW_SERVICE);
    IntentFilter filter = new IntentFilter();
    filter.addAction(Intent.ACTION_SCREEN_ON);
    filter.addAction(Intent.ACTION_SCREEN_OFF);
    if (Build.VERSION.SDK_INT >= 33)
      registerReceiver(screenState, filter, Context.RECEIVER_NOT_EXPORTED);
    else registerReceiver(screenState, filter);
  }

  @Override
  public int onStartCommand(Intent intent, int flags, int startId) {
    if (intent != null && "STOP".equals(intent.getAction())) {
      stopSelf();
      return START_NOT_STICKY;
    }
    if (!Settings.canDrawOverlays(this)) {
      stopSelf();
      return START_NOT_STICKY;
    }
    NotificationManager manager = getSystemService(NotificationManager.class);
    manager.createNotificationChannel(
        new NotificationChannel(
            "kindred-overlay", "Primary companion overlay", NotificationManager.IMPORTANCE_LOW));
    PendingIntent talk =
        PendingIntent.getActivity(
            this,
            1,
            new Intent(this, ConversationActivity.class),
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    PendingIntent stop =
        PendingIntent.getService(
            this,
            2,
            new Intent(this, CompanionOverlayService.class).setAction("STOP"),
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    Notification notice =
        new Notification.Builder(this, "kindred-overlay")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Kindred Primary companion")
            .setContentText("Overlay active. Tap to talk, or Stop to disable.")
            .setContentIntent(talk)
            .addAction(new Notification.Action.Builder(null, "Stop overlay", stop).build())
            .setOngoing(true)
            .build();
    try {
      if (Build.VERSION.SDK_INT >= 34)
        startForeground(9201, notice, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
      else startForeground(9201, notice);
      JSONObject primary = WorldState.primary(WorldRepository.get(this).snapshot());
      if (primary == null) {
        stopSelf();
        return START_NOT_STICKY;
      }
      running = true;
      show(primary);
      clock.removeCallbacks(refresh);
      clock.postDelayed(refresh, 20_000);
    } catch (Exception e) {
      stopSelf();
    }
    return START_NOT_STICKY;
  }

  private void show(JSONObject primary) {
    if (panel != null) {
      if (scene != null) scene.onPause();
      windows.removeView(panel);
    }
    artRevision = getSharedPreferences("settings", MODE_PRIVATE).getLong("artRevision",0);
    primaryId = primary.optString("id");
    lastState = primary.toString();
    panel = Ui.column(this);
    panel.setBackground(Ui.shape(0x99101921, 20, this));
    TextView handle = Ui.text(this, primary.optString("name") + "  ·  drag", 11, Ui.ACCENT);
    handle.setGravity(Gravity.CENTER);
    panel.addView(handle, new LinearLayout.LayoutParams(-1, Ui.dp(this, 28)));
    scene = new IllustratedSceneView(this, Collections.singletonList(primary), IllustratedPainter.Mode.SINGLE, null,512);
    scene.setFrameDelay(66);
    panel.addView(scene, new LinearLayout.LayoutParams(-1, Ui.dp(this, 176)));
    LinearLayout actions = Ui.row(this);
    Button talk =
        Ui.button(
            this,
            "Talk",
            () ->
                startActivity(
                    new Intent(this, ConversationActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
    Button close = Ui.button(this, "Close", this::stopSelf);
    actions.addView(talk, new LinearLayout.LayoutParams(0, Ui.dp(this, 48), 1));
    actions.addView(close, new LinearLayout.LayoutParams(0, Ui.dp(this, 48), 1));
    panel.addView(actions);
    position =
        new WindowManager.LayoutParams(
            Ui.dp(this, 190),
            Ui.dp(this, 252),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
    position.gravity = Gravity.TOP | Gravity.LEFT;
    position.x = getSharedPreferences("settings", MODE_PRIVATE).getInt("overlayX", 16);
    position.y = getSharedPreferences("settings", MODE_PRIVATE).getInt("overlayY", 160);
    clamp();
    View.OnTouchListener drag =
        new View.OnTouchListener() {
          float x, y;
          int oldX, oldY;
          boolean moved;

          public boolean onTouch(View v, MotionEvent e) {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
              x = e.getRawX();
              y = e.getRawY();
              oldX = position.x;
              oldY = position.y;
              moved = false;
              return true;
            }
            if (e.getActionMasked() == MotionEvent.ACTION_MOVE) {
              position.x = oldX + Math.round(e.getRawX() - x);
              position.y = oldY + Math.round(e.getRawY() - y);
              moved |= Math.hypot(e.getRawX() - x, e.getRawY() - y) > 8;
              clamp();
              try {
                windows.updateViewLayout(panel, position);
              } catch (Exception ignored) {
              }
              return true;
            }
            if (e.getActionMasked() == MotionEvent.ACTION_UP) {
              getSharedPreferences("settings", MODE_PRIVATE)
                  .edit()
                  .putInt("overlayX", position.x)
                  .putInt("overlayY", position.y)
                  .apply();
              if (!moved) v.performClick();
              return true;
            }
            return true;
          }
        };
    handle.setOnTouchListener(drag);
    scene.setOnTouchListener(drag);
    scene.setOnClickListener(
        v ->
            startActivity(
                new Intent(this, ConversationActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
    windows.addView(panel, position);
    if (!visible) {
      panel.setVisibility(View.INVISIBLE);
      scene.onPause();
    }
  }

  private void clamp() {
    android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();
    position.x = Math.max(0, Math.min(metrics.widthPixels - position.width, position.x));
    position.y =
        Math.max(
            Ui.dp(this, 24),
            Math.min(metrics.heightPixels - position.height - Ui.dp(this, 48), position.y));
  }

  @Override
  public void onConfigurationChanged(android.content.res.Configuration configuration) {
    super.onConfigurationChanged(configuration);
    if (panel != null && position != null) {
      clamp();
      try {
        windows.updateViewLayout(panel, position);
      } catch (Exception ignored) {
        stopSelf();
      }
    }
  }

  @Override
  public void onDestroy() {
    running = false;
    clock.removeCallbacksAndMessages(null);
    ScreenObservation.current = "";
    try {
      unregisterReceiver(screenState);
    } catch (Exception ignored) {
    }
    if (scene != null) scene.onPause();
    if (panel != null)
      try {
        windows.removeView(panel);
      } catch (Exception ignored) {
      }
    super.onDestroy();
  }

  @Override
  public IBinder onBind(Intent intent) {
    return null;
  }
}
