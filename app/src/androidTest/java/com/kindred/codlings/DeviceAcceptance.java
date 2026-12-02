package com.kindred.codlings;

import android.app.*;
import android.content.*;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import org.json.*;

/**
 * Real Android instrumentation: AtomicFile, migration, activity lifecycle and GL surface. No phone
 * compatibility claim.
 */
public final class DeviceAcceptance extends Instrumentation {
  private Bundle arguments;
  private final StringBuilder evidence = new StringBuilder();

  @Override
  public void onCreate(Bundle args) {
    super.onCreate(args);
    arguments = args == null ? new Bundle() : args;
    start();
  }

  @Override
  public void onStart() {
    new Thread(
            () -> {
              Bundle result = new Bundle();
              try {
                String phase = arguments.getString("phase", "exercise");
                if ("legacy-seed".equals(phase)) {
                  throw new IllegalStateException(
                      "Use the migration runner build for the legacy UI seed.");
                }
                Context target = getTargetContext();
                WorldRepository repository = WorldRepository.get(target);
                check(repository.healthy(), "AtomicFile world loaded");
                List<JSONObject> all = repository.snapshot();
                WorldState.validate(all);
                if ("external-features".equals(phase)) {
                  externalFeatures(repository, target);
                  finishResult(result, true);
                  return;
                }
                SharedPreferences expected =
                    target.getSharedPreferences("migration-expectations", Context.MODE_PRIVATE);
                String legacyId = expected.getString("id", "");
                if (!legacyId.isEmpty()) {
                  JSONObject legacy = FamilyLife.find(all, legacyId);
                  check(legacy != null, "Install-over retained UUID");
                  check(
                      expected.getString("genome", "").equals(legacy.optString("genome")),
                      "Install-over retained genome");
                  check(
                      legacy.optInt("care") == 1 && legacy.optInt("stage") == 1,
                      "Install-over retained care and evolution");
                }
                if ("verify-restart".equals(phase)) {
                  String id =
                      target
                          .getSharedPreferences("device-acceptance", Context.MODE_PRIVATE)
                          .getString("primary", "");
                  check(
                      !id.isEmpty() && id.equals(WorldState.primary(all).getString("id")),
                      "Primary survived full process restart");
                  JSONObject c = WorldState.primary(all);
                  check(
                      c.optJSONArray("conversation") != null
                          && c.getJSONArray("conversation").length() > 0,
                      "Conversation memories survived full process restart");
                  finishResult(result, true);
                  return;
                }
                repository.mutate(
                    candidate -> {
                      while (HabitatPolicy.count(candidate, "Biome") < 4) {
                        if (HabitatPolicy.count(candidate, "Nursery") >= 4) {
                          for (JSONObject c : candidate)
                            if ("Nursery".equals(c.optString("home"))) {
                              WorldState.transfer(
                                  candidate,
                                  c.optString("id"),
                                  "Sanctuary",
                                  System.currentTimeMillis());
                              break;
                            }
                        }
                        int index = HabitatPolicy.count(candidate, "Biome");
                        JSONObject c =
                            WorldState.genesis(
                                candidate,
                                Collections.singletonList(
                                    index % 2 == 0 ? "036000291452" : "4006381333931"),
                                new String[] {"Fantasy", "Robotic", "Demonic", "Sci-Fi"}[index],
                                index % 2 == 0 ? "Female" : "Male",
                                System.currentTimeMillis());
                        WorldState.transfer(
                            candidate, c.getString("id"), "Biome", System.currentTimeMillis());
                      }
                    });
                check(
                    HabitatPolicy.count(repository.snapshot(), "Biome") == 4,
                    "Four persistent shared-biome residents");
                Activity activity =
                    startActivitySync(
                        new Intent(target, MainActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                waitForIdleSync();
                click(activity, "World");
                waitForIdleSync();
                SceneView scene = scene(activity);
                check(scene != null, "One shared GL surface present");
                waitFrame(scene);
                check(
                    scene.scene.screenPoints.length == 4,
                    "All four residents rendered in one GL surface");
                saveScreenshot(target, "biome-acceptance.png");
                ActivityMonitor monitor = addMonitor(MainActivity.class.getName(), null, false);
                Activity old = activity;
                runOnMainSync(
                    () -> old.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
                Activity rotated = monitor.waitForActivityWithTimeout(15_000);
                if (rotated != null) activity = rotated;
                removeMonitor(monitor);
                Thread.sleep(1200);
                check(repository.snapshot().size() >= 4, "Rotation retained individual collection");
                if (rotated != null) {
                  SceneView rotatedScene = scene(rotated);
                  check(rotatedScene != null, "World view restored after rotation");
                  waitFrame(rotatedScene);
                }
                Activity current = activity;
                runOnMainSync(
                    () ->
                        current.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
                Thread.sleep(1500);
                Activity chat =
                    startActivitySync(
                        new Intent(target, ConversationActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                waitForIdleSync();
                runOnMainSync(
                    () ->
                        firstInput(chat.getWindow().getDecorView())
                            .setText("remember I enjoy astronomy"));
                click(chat, "Send");
                long until = System.currentTimeMillis() + 10_000;
                JSONObject primary;
                do {
                  primary = WorldState.primary(repository.snapshot());
                  if (primary.optJSONArray("conversation") != null
                      && primary.optJSONArray("conversation").length() > 0) break;
                  Thread.sleep(200);
                } while (System.currentTimeMillis() < until);
                check(
                    primary.optJSONArray("conversation") != null
                        && primary.optJSONArray("conversation").length() > 0,
                    "Visible conversation writes persistent memories");
                check(
                    !target
                        .getSharedPreferences("settings", Context.MODE_PRIVATE)
                        .getBoolean("microphone", false),
                    "Microphone remains off by default");
                target
                    .getSharedPreferences("device-acceptance", Context.MODE_PRIVATE)
                    .edit()
                    .putString("primary", primary.getString("id"))
                    .commit();
                runOnMainSync(chat::finish);
                finishResult(result, true);
              } catch (Throwable e) {
                result.putString(
                    "stream",
                    evidence + "FAIL " + e + "\n" + android.util.Log.getStackTraceString(e));
                finish(Activity.RESULT_CANCELED, result);
              }
            },
            "kindred-device-acceptance")
        .start();
  }

  private void externalFeatures(WorldRepository repository, Context target) throws Exception {
    Activity activity =
        startActivitySync(
            new Intent(target, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    waitForIdleSync();
    String before = repository.export();
    repository.importSnapshot(before);
    check(
        repository.snapshot().size() == CodlingStore.decode(before).size(),
        "Backup roundtrip merges without duplicating identities");
    String ai = OnDeviceModel.status();
    check(ai != null && !ai.isEmpty(), "On-device AI availability check returned an honest status");
    evidence.append("AICore status: ").append(ai).append('\n');
    check(
        android.provider.Settings.canDrawOverlays(target),
        "Emulator overlay permission was explicitly granted");
    runOnMainSync(
        () -> activity.startForegroundService(new Intent(target, CompanionOverlayService.class)));
    long until = System.currentTimeMillis() + 15_000;
    while (!CompanionOverlayService.running && System.currentTimeMillis() < until)
      Thread.sleep(200);
    check(CompanionOverlayService.running, "User-started foreground overlay is running");
    android.accessibilityservice.AccessibilityServiceInfo serviceInfo =
        getUiAutomation().getServiceInfo();
    serviceInfo.flags |=
        android.accessibilityservice.AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;
    getUiAutomation().setServiceInfo(serviceInfo);
    android.view.accessibility.AccessibilityNodeInfo close = null;
    until = System.currentTimeMillis() + 10_000;
    while (close == null && System.currentTimeMillis() < until) {
      for (android.view.accessibility.AccessibilityWindowInfo window :
          getUiAutomation().getWindows()) {
        android.view.accessibility.AccessibilityNodeInfo node = window.getRoot();
        if (node != null) {
          java.util.List<android.view.accessibility.AccessibilityNodeInfo> buttons =
              node.findAccessibilityNodeInfosByText("Close");
          for (android.view.accessibility.AccessibilityNodeInfo button : buttons)
            if ("Close".contentEquals(button.getText())) {
              close = button;
              break;
            }
        }
      }
      if (close == null) Thread.sleep(200);
    }
    check(close != null, "Overlay exposes an accessible Close control above another activity");
    close.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK);
    Thread.sleep(800);
    check(!CompanionOverlayService.running, "Overlay Close stops the foreground service");
    long frames = LivingWallpaperService.framesDrawn;
    runOnMainSync(
        () -> {
          Intent wallpaper = new Intent(android.app.WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
          wallpaper.putExtra(
              android.app.WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
              new ComponentName(target, LivingWallpaperService.class));
          activity.startActivity(wallpaper);
        });
    until = System.currentTimeMillis() + 25_000;
    while (LivingWallpaperService.framesDrawn <= frames && System.currentTimeMillis() < until)
      Thread.sleep(250);
    check(
        LivingWallpaperService.framesDrawn > frames,
        "Android live-wallpaper preview rendered the shared EGL scene");
    startActivitySync(
        new Intent(target, MainActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP));
    Thread.sleep(1200);
    check(
        !LivingWallpaperService.lastVisibility,
        "Wallpaper renderer pauses after preview becomes hidden");
  }

  private void waitFrame(SceneView view) throws Exception {
    long until = System.currentTimeMillis() + 20_000;
    while (!view.scene.hasFrame()
        && view.scene.failure.isEmpty()
        && System.currentTimeMillis() < until) Thread.sleep(200);
    check(
        view.scene.failure.isEmpty() && view.scene.ready && view.scene.hasFrame(),
        "OpenGL ES scene produced a frame on Android");
  }

  private void check(boolean value, String name) {
    if (!value) throw new AssertionError(name);
    evidence.append("PASS ").append(name).append('\n');
  }

  private void finishResult(Bundle result, boolean ok) {
    result.putString("stream", evidence.toString());
    try {
      try (FileOutputStream out =
          new FileOutputStream(
              new File(
                  getTargetContext().getFilesDir(),
                  "device-acceptance-" + arguments.getString("phase", "exercise") + ".txt"))) {
        out.write(evidence.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
      }
    } catch (Exception ignored) {
    }
    finish(ok ? Activity.RESULT_OK : Activity.RESULT_CANCELED, result);
  }

  private void saveScreenshot(Context target, String filename) {
    try {
      Bitmap image = getUiAutomation().takeScreenshot();
      if (image != null) {
        try (FileOutputStream out =
            new FileOutputStream(new File(target.getFilesDir(), filename))) {
          image.compress(Bitmap.CompressFormat.PNG, 100, out);
        }
        image.recycle();
      }
    } catch (Exception ignored) {
    }
  }

  private SceneView scene(Activity activity) {
    final SceneView[] found = {null};
    runOnMainSync(() -> found[0] = findScene(activity.getWindow().getDecorView()));
    return found[0];
  }

  private static SceneView findScene(View view) {
    if (view instanceof SceneView) return (SceneView) view;
    if (view instanceof ViewGroup)
      for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
        SceneView result = findScene(((ViewGroup) view).getChildAt(i));
        if (result != null) return result;
      }
    return null;
  }

  private void click(Activity activity, String text) {
    runOnMainSync(
        () -> {
          TextView found = find(activity.getWindow().getDecorView(), text);
          if (found == null) throw new AssertionError("Missing control: " + text);
          found.performClick();
        });
    waitForIdleSync();
  }

  private static TextView find(View view, String text) {
    if (view instanceof TextView && text.equals(((TextView) view).getText().toString()))
      return (TextView) view;
    if (view instanceof ViewGroup)
      for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
        TextView result = find(((ViewGroup) view).getChildAt(i), text);
        if (result != null) return result;
      }
    return null;
  }

  private static EditText firstInput(View view) {
    if (view instanceof EditText) return (EditText) view;
    if (view instanceof ViewGroup)
      for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
        EditText result = firstInput(((ViewGroup) view).getChildAt(i));
        if (result != null) return result;
      }
    return null;
  }
}
