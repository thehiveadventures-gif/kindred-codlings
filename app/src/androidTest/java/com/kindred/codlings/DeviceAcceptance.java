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
 * Real Android instrumentation: AtomicFile, migration, activity lifecycle and illustrated Canvas presentation. No phone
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
                if ("prepare-upgrade".equals(phase)) {
                  prepareUpgrade(repository, target);
                  finishResult(result, true);
                  return;
                }
                if ("verify-upgrade".equals(phase)) {
                  String expected = target.getSharedPreferences("upgrade-acceptance", Context.MODE_PRIVATE)
                      .getString("world", "");
                  check(!expected.isEmpty() && sameJson(new JSONObject(expected), new JSONObject(repository.export())),
                      "Install-over retains every UUID, genome, memory, conversation, relationship, care value and journal entry");
                  check(target.getSharedPreferences("settings", Context.MODE_PRIVATE).getBoolean("quiet", false),
                      "Install-over retains saved settings");
                  finishResult(result, true);
                  return;
                }
                List<JSONObject> all = repository.snapshot();
                WorldState.validate(all);
                if ("illustrated-portraits".equals(phase)) {
                  illustratedPortraits(repository, target);
                  finishResult(result, true);
                  return;
                }
                if ("game-ui".equals(phase)) {
                  gameUi(repository, target);
                  finishResult(result, true);
                  return;
                }
                if ("keyboard".equals(phase)) {
                  keyboard(repository, target);
                  finishResult(result, true);
                  return;
                }
                if ("media".equals(phase)) {
                  media(repository, target);
                  finishResult(result, true);
                  return;
                }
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
                tapControl(activity, "village-World");
                waitForIdleSync();
                IllustratedSceneView scene = scene(activity);
                check(scene != null, "Illustrated shared biome present");
                check(!hasGl(activity.getWindow().getDecorView()), "No active OpenGL view in gameplay");
                waitFrame(scene);
                check(scene.painter.residents.size() == 4, "All four residents have illustrated places");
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
                  IllustratedSceneView rotatedScene = scene(rotated);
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
                try {
                  saveScreenshot(getTargetContext(), "acceptance-failure.png");
                } catch (Throwable captureError) {
                  evidence.append("Failure screenshot unavailable: ").append(captureError).append('\n');
                }
                result.putString(
                    "stream",
                    evidence + "FAIL " + e + "\n" + android.util.Log.getStackTraceString(e));
                finish(Activity.RESULT_CANCELED, result);
              }
            },
            "kindred-device-acceptance")
        .start();
  }

  private void keyboard(WorldRepository repository, Context target) throws Exception {
    Activity chat =
        startActivitySync(
            new Intent(target, ConversationActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    waitForIdleSync();
    try (android.os.ParcelFileDescriptor.AutoCloseInputStream output =
        new android.os.ParcelFileDescriptor.AutoCloseInputStream(
            getUiAutomation()
                .executeShellCommand("settings put secure show_ime_with_hard_keyboard 1"))) {
      byte[] buffer = new byte[128];
      while (output.read(buffer) != -1) {}
    }
    runOnMainSync(
        () -> {
          EditText field = firstInput(chat.getWindow().getDecorView());
          field.requestFocus();
          field.setText("A keyboard visibility check");
          ((android.view.inputmethod.InputMethodManager)
                  target.getSystemService(Context.INPUT_METHOD_SERVICE))
              .showSoftInput(field, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
        });
    long until = System.currentTimeMillis() + 10_000;
    final boolean[] visible = {false};
    do {
      runOnMainSync(
          () -> {
            android.view.WindowInsets insets =
                chat.getWindow().getDecorView().getRootWindowInsets();
            visible[0] = insets != null && insets.isVisible(android.view.WindowInsets.Type.ime());
          });
      if (visible[0]) break;
      Thread.sleep(200);
    } while (System.currentTimeMillis() < until);
    check(visible[0], "Android soft keyboard opened for conversation");
    Thread.sleep(400);
    saveScreenshot(target, "conversation-keyboard.png");
    final boolean[] usable = {false};
    runOnMainSync(
        () -> {
          TextView send = find(chat.getWindow().getDecorView(), "Send");
          android.graphics.Rect rect = new android.graphics.Rect();
          boolean shown = send.getGlobalVisibleRect(rect);
          android.view.WindowInsets insets = chat.getWindow().getDecorView().getRootWindowInsets();
          int keyboardHeight = insets.getInsets(android.view.WindowInsets.Type.ime()).bottom;
          int screenHeight =
              ((android.view.WindowManager) chat.getSystemService(Context.WINDOW_SERVICE))
                  .getCurrentWindowMetrics()
                  .getBounds()
                  .height();
          int[] position = new int[2];
          send.getLocationOnScreen(position);
          usable[0] =
              shown
                  && rect.height() >= send.getHeight() * .95
                  && position[1] + send.getHeight() <= screenHeight - keyboardHeight + 2;
        });
    check(usable[0], "Conversation Send stays fully visible above the keyboard");
    runOnMainSync(
        () -> {
          chat.getWindow().getInsetsController().hide(android.view.WindowInsets.Type.ime());
          chat.finish();
        });
  }

  private void prepareUpgrade(WorldRepository repository, Context target) throws Exception {
    long now = System.currentTimeMillis();
    repository.mutate(candidate -> {
      JSONObject c = WorldState.genesis(candidate, Collections.singletonList("036000291452"), "Fantasy", "Female", now);
      c.put("name", "Nox-B171"); // Synthetic fixture, never the owner's phone save.
      JSONObject neighbor = WorldState.genesis(candidate, Collections.singletonList("4006381333931"), "Robotic", "Male", now);
      WorldState.selectPrimary(candidate, c.getString("id"));
      CodlingLife.care(c, "Attention", now);
      OfflineConversation.saveTurn(c, "remember this upgrade check", "A saved test memory.", "local", now);
      c.getJSONObject("relationships").put(neighbor.getString("id"), new JSONObject()
          .put("friendship", 42).put("affection", 23).put("rivalry", 0).put("compatibility", 65));
    });
    check(target.getSharedPreferences("upgrade-acceptance", Context.MODE_PRIVATE).edit()
        .putString("world", repository.export()).commit(), "Previous release persisted a populated synthetic Nox world");
    check(target.getSharedPreferences("settings", Context.MODE_PRIVATE).edit()
        .putBoolean("quiet", true).commit(), "Previous release persisted settings");
    evidence.append("BASELINE ").append(target.getPackageManager().getPackageInfo(target.getPackageName(), 0).versionName).append('\n');
  }

  private static boolean sameJson(Object a, Object b) throws JSONException {
    if (a instanceof JSONObject && b instanceof JSONObject) {
      JSONObject left = (JSONObject) a, right = (JSONObject) b;
      if (left.length() != right.length()) return false;
      Iterator<String> keys = left.keys();
      while (keys.hasNext()) {
        String key = keys.next();
        if (!right.has(key) || !sameJson(left.get(key), right.get(key))) return false;
      }
      return true;
    }
    if (a instanceof JSONArray && b instanceof JSONArray) {
      JSONArray left = (JSONArray) a, right = (JSONArray) b;
      if (left.length() != right.length()) return false;
      for (int i = 0; i < left.length(); i++) if (!sameJson(left.get(i), right.get(i))) return false;
      return true;
    }
    if (a instanceof Number && b instanceof Number)
      return Double.compare(((Number) a).doubleValue(), ((Number) b).doubleValue()) == 0;
    return Objects.equals(a, b);
  }

  private void illustratedPortraits(WorldRepository repository, Context target) throws Exception {
    JSONObject c = WorldState.primary(repository.snapshot());
    String before = repository.export();
    byte[] fixture;
    try (InputStream input = target.getAssets().open(CharacterArt.NOX_ASSET);
         ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
      byte[] buffer = new byte[16384]; int n;
      while ((n = input.read(buffer)) != -1) bytes.write(buffer, 0, n);
      fixture = bytes.toByteArray();
    }
    // Explicit HTTP fixture proves interop and persistence, never neural inference or art quality.
    try (java.net.ServerSocket server = new java.net.ServerSocket(0, 1, java.net.InetAddress.getByName("127.0.0.1"))) {
      java.util.concurrent.atomic.AtomicReference<Throwable> error = new java.util.concurrent.atomic.AtomicReference<>();
      Thread artist = new Thread(() -> {
        try (java.net.Socket socket = server.accept()) {
          BufferedInputStream input = new BufferedInputStream(socket.getInputStream());
          String first = httpLine(input); int length = 0; boolean authorized = false;
          String line;
          while (!(line = httpLine(input)).isEmpty()) {
            if (line.toLowerCase(Locale.ROOT).startsWith("content-length:")) length = Integer.parseInt(line.substring(15).trim());
            if (line.equals("Authorization: Bearer acceptance-only")) authorized = true;
          }
          byte[] body = new byte[length]; int position = 0;
          while (position < length) { int n = input.read(body, position, length-position); if(n<0)throw new EOFException();position+=n; }
          JSONObject request = new JSONObject(new String(body, java.nio.charset.StandardCharsets.UTF_8));
          CodlingArtBrief brief = new CodlingArtBrief(c);
          if (!first.startsWith("POST /sdapi/v1/txt2img ") || !authorized
              || !brief.prompt.equals(request.getString("prompt")) || brief.seed != request.getLong("seed"))
            throw new AssertionError("Local API request differs from the saved genome's art brief");
          byte[] response = new JSONObject().put("images", new JSONArray().put(java.util.Base64.getEncoder().encodeToString(fixture)))
              .put("info", "HTTP acceptance fixture; no neural inference performed").toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
          OutputStream out = socket.getOutputStream();
          out.write(("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: " + response.length + "\r\nConnection: close\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.US_ASCII));
          out.write(response); out.flush();
        } catch(Throwable t) { error.set(t); }
      }, "portrait-protocol-fixture");
      server.setSoTimeout(15000); artist.start();
      PortraitGenerator.Result result = new PortraitGenerator().generate("http://127.0.0.1:"+server.getLocalPort(), "acceptance-only", "", new CodlingArtBrief(c));
      artist.join(15000);
      check(!artist.isAlive() && error.get()==null, "Authenticated local portrait protocol matches the saved genome (HTTP fixture only)");
      PortraitStore.save(target,c,result.png,"acceptance-http-fixture",result.info);
    }
    // Portable artwork backup acceptance uses the real Android AtomicFile store and a real PNG.
    ByteArrayOutputStream portableBytes = new ByteArrayOutputStream();
    PortraitBackup.exportTo(target, repository, portableBytes);
    byte[] portable = portableBytes.toByteArray();
    String originalWorld = repository.export();
    String originalArt = PortraitStore.metadata(target,c).getString("sha256");
    check(portable.length > fixture.length, "Portable ZIP includes world and saved portrait pixels");
    int newArt = PortraitBackup.importFrom(target, repository, new ByteArrayInputStream(portable));
    check(newArt == 0, "Import never overwrites existing paintings");
    check(sameJson(new JSONObject(originalWorld), new JSONObject(repository.export())),
        "Portable round-trip retains all gameplay, memories and relationships");
    check(originalArt.equals(PortraitStore.metadata(target,c).getString("sha256")),
        "Portable round-trip retains exact original portrait checksum");
    // Simulate a new-device import where the world exists but the original portrait
    // record is missing. This uses only the disposable Android CI fixture, never owner data.
    File fixtureRecord = new File(target.getFilesDir(), "portrait-art/" + PortraitStore.key(c) + ".record");
    check(fixtureRecord.isFile(), "Original synthetic portrait record exists before restore");
    check(new android.util.AtomicFile(fixtureRecord).readFully().length > fixture.length,
        "Portable test starts with a real AtomicFile portrait record");
    new android.util.AtomicFile(fixtureRecord).delete();
    check(!fixtureRecord.exists(), "Disposable fixture portrait removed to exercise missing-art restore");
    int restoredArt = PortraitBackup.importFrom(target, repository, new ByteArrayInputStream(portable));
    check(restoredArt == 1, "Portable import restores exactly one missing original painting");
    check(originalArt.equals(PortraitStore.metadata(target,c).getString("sha256")),
        "Restored painting has the exact original checksum");
    check(sameJson(new JSONObject(originalWorld), new JSONObject(repository.export())),
        "Restoring missing artwork does not change saved gameplay");
    // Simulate abrupt termination after an orphan portrait write but before world commit.
    // A valid existing Codling's painting must survive the same recovery pass.
    String orphanKey = String.join("", java.util.Collections.nCopies(64, "a"));
    File orphan = new File(target.getFilesDir(), "portrait-art/" + orphanKey + ".record");
    new java.io.FileOutputStream(orphan).write(new byte[]{1,2,3});
    File pending = new File(target.getFilesDir(), "portrait-import-pending.json");
    android.util.AtomicFile pendingAtomic = new android.util.AtomicFile(pending);
    java.io.FileOutputStream pendingOut = pendingAtomic.startWrite();
    pendingOut.write(new JSONArray().put(orphanKey).put(PortraitStore.key(c)).toString()
        .getBytes(java.nio.charset.StandardCharsets.UTF_8));
    pendingAtomic.finishWrite(pendingOut);
    PortraitBackup.reconcile(target, repository.snapshot());
    check(!orphan.exists() && !pending.exists(), "Interrupted import removes orphan art and clears durable journal");
    check(originalArt.equals(PortraitStore.metadata(target,c).getString("sha256")),
        "Interrupted import preserves preexisting Codling artwork");
    check(sameJson(new JSONObject(originalWorld), new JSONObject(repository.export())),
        "Interrupted import reconciliation preserves world and relationships");
    // An invalid archive must not change the existing world or art.
    for (byte[] malformed : new byte[][] {new byte[]{1,2,3}, portableZip("world.json", "not-json".getBytes(java.nio.charset.StandardCharsets.UTF_8)),
        portableZip("../credentials", "private".getBytes(java.nio.charset.StandardCharsets.UTF_8))}) {
      try {
        PortraitBackup.importFrom(target, repository, new ByteArrayInputStream(malformed));
        throw new AssertionError("Malformed portable archive accepted");
      } catch (Exception expected) {
        check(sameJson(new JSONObject(originalWorld), new JSONObject(repository.export())),
            "Malformed ZIP leaves the saved world unchanged");
        check(originalArt.equals(PortraitStore.metadata(target,c).getString("sha256")),
            "Malformed ZIP leaves painted artwork unchanged");
      }
    }
    // A structurally valid archive with a forged portrait digest must fail before
    // any gameplay or existing artwork is changed.
    ByteArrayOutputStream corruptedArchive = new ByteArrayOutputStream();
    try (java.util.zip.ZipInputStream zin = new java.util.zip.ZipInputStream(new ByteArrayInputStream(portable));
         java.util.zip.ZipOutputStream zout = new java.util.zip.ZipOutputStream(corruptedArchive)) {
      java.util.zip.ZipEntry item;
      while ((item = zin.getNextEntry()) != null) {
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192]; int count;
        while ((count = zin.read(buffer)) != -1) data.write(buffer, 0, count);
        byte[] bytes = data.toByteArray();
        if (item.getName().startsWith("portraits/")) {
          JSONObject forged = new JSONObject(new String(bytes, java.nio.charset.StandardCharsets.UTF_8));
          forged.put("sha256", "0000000000000000000000000000000000000000000000000000000000000000");
          bytes = forged.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        }
        zout.putNextEntry(new java.util.zip.ZipEntry(item.getName()));
        zout.write(bytes); zout.closeEntry(); zin.closeEntry();
      }
    }
    try {
      PortraitBackup.importFrom(target, repository, new ByteArrayInputStream(corruptedArchive.toByteArray()));
      throw new AssertionError("Forged portrait digest accepted");
    } catch (IOException | IllegalArgumentException expected) {
      check(sameJson(new JSONObject(originalWorld), new JSONObject(repository.export())),
          "Forged portrait checksum leaves gameplay unchanged");
      check(originalArt.equals(PortraitStore.metadata(target,c).getString("sha256")),
          "Forged portrait checksum leaves original painting unchanged");
    }
    String hash = PortraitStore.metadata(target,c).getString("sha256");
    check(hash.equals(CodlingLife.digestBytes(fixture)), "Portrait pixels and provenance persisted atomically under the full genome");
    try { PortraitStore.save(target,c,new byte[]{1,2,3},"invalid","fixture"); throw new AssertionError("Invalid image accepted"); }
    catch(IOException expected) { }
    check(hash.equals(PortraitStore.metadata(target,c).getString("sha256")), "Failed portrait replacement retains the previous painting");
    PortraitGenerator cancelled = new PortraitGenerator(); cancelled.cancel();
    try { cancelled.generate(PortraitGenerator.DEFAULT_BASE,"fixture","",new CodlingArtBrief(c)); throw new AssertionError("Cancelled request accepted"); }
    catch(java.io.InterruptedIOException expected) { }
    check(sameJson(new JSONObject(before),new JSONObject(repository.export())), "Portrait success, failure and cancellation preserve the entire saved world");
    Activity chat = startActivitySync(new Intent(target, ConversationActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    waitFrame(scene(chat));
    check(!hasGl(chat.getWindow().getDecorView()), "Conversation presents an illustrated companion without OpenGL");
    saveSceneScreenshot(target,scene(chat),"illustrated-chat.png");
    runOnMainSync(chat::finish);
    Activity studio = startActivitySync(new Intent(target, ArtStudioActivity.class).putExtra("id",c.optString("id")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    waitFrame(scene(studio));
    savePortraitScreenshot(target,scene(studio));
    runOnMainSync(studio::finish);
    evidence.append("LIMITATION Actual Nightmare Mobile model inference and Samsung portrait quality require physical-device setup and testing.\n");
  }

  private static byte[] portableZip(String name, byte[] contents) throws Exception {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    try (java.util.zip.ZipOutputStream zip = new java.util.zip.ZipOutputStream(bytes)) {
      zip.putNextEntry(new java.util.zip.ZipEntry(name));
      zip.write(contents);
      zip.closeEntry();
    }
    return bytes.toByteArray();
  }

  private static String httpLine(InputStream input) throws IOException {
    ByteArrayOutputStream line = new ByteArrayOutputStream(); int c;
    while ((c=input.read())!=-1 && c!='\n') { if(c!='\r')line.write(c);if(line.size()>8192)throw new IOException("HTTP header too long"); }
    if(c<0)throw new EOFException();
    return line.toString(java.nio.charset.StandardCharsets.US_ASCII.name());
  }

  private static boolean hasGl(View view) {
    if(view instanceof android.opengl.GLSurfaceView)return true;
    if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)if(hasGl(((ViewGroup)view).getChildAt(i)))return true;
    return false;
  }

  private void tapResident(IllustratedSceneView view, int index) throws Exception {
    android.graphics.RectF box = view.painter.place(index, view.getWidth(), view.getHeight());
    float[] point = {box.centerX(),box.centerY()};
    int[] origin = new int[2];
    runOnMainSync(() -> view.getLocationOnScreen(origin));
    long down = android.os.SystemClock.uptimeMillis();
    for (int action : new int[] {MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP}) {
      MotionEvent event = MotionEvent.obtain(down, android.os.SystemClock.uptimeMillis(), action,
          origin[0] + point[0], origin[1] + point[1], 0);
      event.setSource(InputDevice.SOURCE_TOUCHSCREEN);
      check(getUiAutomation().injectInputEvent(event, true), "Android accepted resident touch " + action);
      event.recycle();
    }
    waitForIdleSync();
  }

  private void dragAndPinch(IllustratedSceneView view) throws Exception {
    int[] origin = new int[2];
    runOnMainSync(() -> view.getLocationOnScreen(origin));
    float x = origin[0] + view.getWidth() * .5f, y = origin[1] + view.getHeight() * .5f;
    long down = android.os.SystemClock.uptimeMillis();
    int[] actions = {MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP};
    float[] offsets = {0, 70, 0, 0};
    for (int i = 0; i < actions.length; i++) {
      MotionEvent event = MotionEvent.obtain(down, android.os.SystemClock.uptimeMillis(), actions[i], x + offsets[i], y, 0);
      event.setSource(InputDevice.SOURCE_TOUCHSCREEN);
      check(getUiAutomation().injectInputEvent(event, true), "Android accepted drag event " + i);
      event.recycle();
      Thread.sleep(30);
    }
    MotionEvent.PointerProperties[] props = {new MotionEvent.PointerProperties(), new MotionEvent.PointerProperties()};
    for (int i = 0; i < 2; i++) { props[i].id = i; props[i].toolType = MotionEvent.TOOL_TYPE_FINGER; }
    int[] pinchActions = {MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT),
        MotionEvent.ACTION_MOVE, MotionEvent.ACTION_MOVE,
        MotionEvent.ACTION_POINTER_UP | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT), MotionEvent.ACTION_UP};
    down = android.os.SystemClock.uptimeMillis();
    for (int i = 0; i < pinchActions.length; i++) {
      int pointers = i == 0 || i == pinchActions.length - 1 ? 1 : 2;
      MotionEvent.PointerCoords[] coords = {new MotionEvent.PointerCoords(), new MotionEvent.PointerCoords()};
      for (int finger = 0; finger < 2; finger++) {
        coords[finger].x = x + (finger == 0 ? -1 : 1) * (i == 2 ? 140 : i == 3 && finger == 1 ? 160 : 80);
        coords[finger].y = y; coords[finger].pressure = 1; coords[finger].size = 1;
      }
      MotionEvent event = MotionEvent.obtain(down, android.os.SystemClock.uptimeMillis(), pinchActions[i], pointers,
          props, coords, 0, 0, 1, 1, 0, 0, InputDevice.SOURCE_TOUCHSCREEN, 0);
      check(getUiAutomation().injectInputEvent(event, true), "Android accepted pinch event " + i);
      event.recycle();
      Thread.sleep(30);
    }
    waitForIdleSync();
  }

  private void gameUi(WorldRepository repository, Context target) throws Exception {
    Activity activity = startActivitySync(new Intent(target, MainActivity.class)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    waitForIdleSync();
    VillageView village = (VillageView) activity.getWindow().getDecorView().findViewWithTag("village-map");
    check(village != null && village.artworkWidth == 1024 && village.artworkHeight == 1536,
        "Original high-resolution village artwork decodes from the installed APK");
    for (VillageMap.Place place : VillageMap.PLACES) {
      View door = activity.getWindow().getDecorView().findViewWithTag("village-" + place.key);
      check(door != null && door.isFocusable() && door.getContentDescription() != null
          && door.getWidth() >= Ui.dp(target, 48) && door.getHeight() >= Ui.dp(target, 48),
          "Village building " + place.key + " has a large native keyboard and accessibility target");
      final android.graphics.Rect label = new android.graphics.Rect(), dock = new android.graphics.Rect(), hud = new android.graphics.Rect();
      runOnMainSync(() -> {
        door.getGlobalVisibleRect(label);
        activity.getWindow().getDecorView().findViewWithTag("village-dock").getGlobalVisibleRect(dock);
        activity.getWindow().getDecorView().findViewWithTag("village-hud").getGlobalVisibleRect(hud);
      });
      check(label.bottom <= dock.top && label.bottom - Ui.dp(target, 30) >= hud.bottom,
          "Village nameplate is unobscured without scrolling: " + place.key);
    }
    saveVillageScreenshot(target, village);
    tapControl(activity, "village-World");
    waitFrame(scene(activity));
    check(scene(activity).painter.residents.size() == 4, "Tree portal opens the persistent illustrated biome");
    click(activity, "Home");
    tapControl(activity, "village-Collection");
    check(find(activity.getWindow().getDecorView(), "Your Codlings") != null,
        "Archive opens the existing collection");
    String artPrimary = WorldState.primary(repository.snapshot()).getString("id");
    ActivityMonitor artMonitor = addMonitor(ArtStudioActivity.class.getName(), null, false);
    click(activity, "Visit the portrait atelier");
    Activity illustrated = artMonitor.waitForActivityWithTimeout(10_000);
    removeMonitor(artMonitor);
    check(illustrated != null, "Field Guide opens the genome-linked portrait atelier");
    waitFrame(scene(illustrated));
    savePortraitScreenshot(target, scene(illustrated));
    check(artPrimary.equals(WorldState.primary(repository.snapshot()).getString("id")),
        "Portrait atelier preserves the Primary identity");
    runOnMainSync(illustrated::finish);
    waitForIdleSync();
    click(activity, "Home");
    tapControl(activity, "village-Sanctuary");
    check(find(activity.getWindow().getDecorView(), "Sanctuary") != null,
        "Observatory opens the existing Sanctuary");
    click(activity, "Home");
    tapControl(activity, "village-Genesis");
    check(firstInput(activity.getWindow().getDecorView()) != null,
        "Crystal pavilion opens working barcode input");
    click(activity, "Home");
    ActivityMonitor conversation = addMonitor(ConversationActivity.class.getName(), null, false);
    tapControl(activity, "village-Talk");
    Activity chat = conversation.waitForActivityWithTimeout(10_000);
    removeMonitor(conversation);
    check(chat != null && firstInput(chat.getWindow().getDecorView()) != null,
        "Companion Hearth opens the working text and voice conversation");
    runOnMainSync(chat::finish);
    waitForIdleSync();
    tapControl(activity, "village-companion");
    IllustratedSceneView home = scene(activity);
    waitFrame(home);
    check(home.painter.mode == IllustratedPainter.Mode.SINGLE && home.painter.residents.size() == 1,
        "Game home focuses the Primary in an illustrated habitat");
    JSONObject original = WorldState.primary(repository.snapshot());
    String id = original.getString("id"), genome = original.getString("genome");
    int care = original.optInt("care");
    saveSceneScreenshot(target, home, "game-home.png");
    tapResident(home, 0);
    check(FamilyLife.find(repository.snapshot(), id).optInt("care") == care + 1,
        "Tapping the home Codling persists attention exactly once");
    dragAndPinch(scene(activity));
    check(FamilyLife.find(repository.snapshot(), id).optInt("care") == care + 1,
        "Drag and pinch gestures never trigger accidental care");
    click(activity, "Care");
    click(activity, "Feed");
    check(FamilyLife.find(repository.snapshot(), id).optInt("care") == care + 2,
        "Quick care tray performs and saves the selected action");
    check(id.equals(WorldState.primary(repository.snapshot()).optString("id"))
        && genome.equals(FamilyLife.find(repository.snapshot(), id).optString("genome")),
        "Game interactions preserve the Primary UUID and genome");
    repository.mutate(candidate -> {
      if (HabitatPolicy.count(candidate, "Nursery") == 4)
        for (int i = candidate.size() - 1; i >= 0; i--)
          if ("Nursery".equals(candidate.get(i).optString("home")) && !candidate.get(i).optBoolean("primary")) {
            WorldState.transfer(candidate, candidate.get(i).optString("id"), "Sanctuary", System.currentTimeMillis());
            break;
          }
    });
    click(activity, "Nursery");
    IllustratedSceneView nursery = scene(activity);
    waitFrame(nursery);
    check(nursery.painter.mode == IllustratedPainter.Mode.NURSERY && nursery.painter.places() == 4, "Nursery renders four recognizable illustrated places");
    int count = HabitatPolicy.count(repository.snapshot(), "Nursery");
    check(count > 0 && count < 4, "Nursery fixture has both occupied and empty places");
    for (int i = 0; i < 4; i++) {
      View nest = activity.getWindow().getDecorView().findViewWithTag("nursery-place-" + i);
      check(nest != null && nest.isFocusable() && nest.getContentDescription() != null,
          "Nursery place " + (i + 1) + " has a keyboard and accessibility control");
    }
    saveSceneScreenshot(target, nursery, "game-nursery.png");
    tapResident(nursery, 0);
    waitFrame(scene(activity));
    check(scene(activity).painter.mode == IllustratedPainter.Mode.SINGLE, "Tapping a Nursery resident opens their profile safely");
    click(activity, "Home");
    click(activity, "Nursery");
    runOnMainSync(() -> activity.getWindow().getDecorView()
        .findViewWithTag("nursery-place-" + count).performClick());
    waitForIdleSync();
    check(firstInput(activity.getWindow().getDecorView()) != null,
        "An empty nest opens working Barcode Genesis");
    click(activity, "More");
    click(activity, "Settings & permissions");
    runOnMainSync(() -> {
      TextView toggle = find(activity.getWindow().getDecorView(), "Reduce motion in portraits and habitats");
      if (!((Switch)toggle).isChecked()) toggle.performClick();
    });
    check(target.getSharedPreferences("settings", Context.MODE_PRIVATE).getBoolean("reducedMotion", false),
        "Reduced-motion preference is saved through its real control");
    click(activity, "Home");
    VillageView still = (VillageView) activity.getWindow().getDecorView().findViewWithTag("village-map");
    check(still != null && still.reducesMotion(), "Illustrated village honors reduced motion");
    Thread.sleep(300);
    long frames = still.drawnFrames;
    Thread.sleep(400);
    check(still.drawnFrames == frames, "Reduced-motion village schedules no ambient redraw loop");
    tapControl(activity, "village-companion");
    waitFrame(scene(activity));
    check(scene(activity).reducedMotion, "New habitats honor reduced motion");
    WorldState.validate(repository.snapshot());
    runOnMainSync(activity::finish);
    villageRotation(target);
  }

  private void villageRotation(Context target) throws Exception {
    Activity original = startActivitySync(new Intent(target, MainActivity.class)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    ActivityMonitor monitor = addMonitor(MainActivity.class.getName(), null, false);
    runOnMainSync(() -> original.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
    Activity rotated = monitor.waitForActivityWithTimeout(15_000);
    removeMonitor(monitor);
    check(rotated != null, "Village activity recreates for landscape");
    waitForIdleSync();
    check(rotated.getWindow().getDecorView().findViewWithTag("village-map") != null,
        "Illustrated home restores after rotation");
    tapControl(rotated, "village-Genesis");
    check(firstInput(rotated.getWindow().getDecorView()) != null,
        "Landscape scrolling keeps the crystal-pavilion entrance reachable");
    runOnMainSync(rotated::finish);
  }

  private void tapControl(Activity activity, String tag) throws Exception {
    View control = activity.getWindow().getDecorView().findViewWithTag(tag);
    check(control != null, "Navigation target exists: " + tag);
    runOnMainSync(() -> control.requestRectangleOnScreen(new android.graphics.Rect(0, 0,
        control.getWidth(), control.getHeight()), true));
    waitForIdleSync();
    android.graphics.Rect visible = new android.graphics.Rect();
    runOnMainSync(() -> control.getGlobalVisibleRect(visible));
    check(visible.width() > 0 && visible.height() > 0, "Navigation target is on screen: " + tag);
    long down = android.os.SystemClock.uptimeMillis();
    for (int action : new int[] {MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP}) {
      MotionEvent event = MotionEvent.obtain(down, android.os.SystemClock.uptimeMillis(), action,
          visible.exactCenterX(), visible.exactCenterY(), 0);
      event.setSource(InputDevice.SOURCE_TOUCHSCREEN);
      check(getUiAutomation().injectInputEvent(event, true), "Android accepted building touch: " + tag);
      event.recycle();
    }
    waitForIdleSync();
  }

  private void saveVillageScreenshot(Context target, VillageView village) throws Exception {
    saveIllustratedScreenshot(target, village, "game-village.png", .5f);
  }

  private void savePortraitScreenshot(Context target, IllustratedSceneView view) throws Exception {
    check(view != null, "Illustrated portrait has a Canvas view");
    Bitmap expected = CharacterArt.bitmap(target);
    long until=System.currentTimeMillis()+10000;
    do {
      final int[] origin=new int[2];
      runOnMainSync(()->view.getLocationOnScreen(origin));
      android.graphics.RectF art=view.painter.place(0,view.getWidth(),view.getHeight());art.inset(2,2);
      float scale=Math.min(art.width()/expected.getWidth(),art.height()/expected.getHeight());
      float left=art.centerX()-expected.getWidth()*scale/2,top=art.centerY()-expected.getHeight()*scale/2;
      Bitmap actual=getUiAutomation().takeScreenshot();int matches=0;
      if(actual!=null){
        for(int y=0;y<13;y++)for(int x=0;x<9;x++){
          int ex=(int)((x+.5f)*expected.getWidth()/9),ey=(int)((y+.5f)*expected.getHeight()/13);
          int sx=Math.round(origin[0]+left+ex*scale),sy=Math.round(origin[1]+top+ey*scale);
          if(sx<0||sy<0||sx>=actual.getWidth()||sy>=actual.getHeight())continue;
          int a=actual.getPixel(sx,sy),e=expected.getPixel(ex,ey);
          int distance=Math.abs(android.graphics.Color.red(a)-android.graphics.Color.red(e))
              +Math.abs(android.graphics.Color.green(a)-android.graphics.Color.green(e))+Math.abs(android.graphics.Color.blue(a)-android.graphics.Color.blue(e));
          if(distance<72)matches++;
        }
        if(matches>=9*13*.8f){
          try(FileOutputStream output=new FileOutputStream(new File(target.getExternalFilesDir(null),"game-portrait.png"))){actual.compress(Bitmap.CompressFormat.PNG,100,output);}
          actual.recycle();evidence.append("MEASURE portrait reference pixels matched=").append(matches).append("/117\n");
          check(true,"Original Nox illustration reaches the Android display in game-portrait.png");return;
        }
        actual.recycle();
      }
      Thread.sleep(100);
    }while(System.currentTimeMillis()<until);
    throw new AssertionError("Displayed portrait does not match the saved painting");
  }

  private void saveIllustratedScreenshot(Context target, View illustration, String name, float visibleFraction) throws Exception {
    check(illustration != null, "Illustration view is present: " + name);
    long until = System.currentTimeMillis() + 10_000;
    android.graphics.Rect viewport = new android.graphics.Rect();
    do {
      runOnMainSync(() -> illustration.getGlobalVisibleRect(viewport));
      Bitmap bitmap = getUiAutomation().takeScreenshot();
      if (bitmap != null) {
        Set<Integer> palette = new HashSet<>();
        int colorful = 0, samples = 0;
        for (int y = Math.max(0, viewport.top); y < Math.min(bitmap.getHeight(), viewport.bottom); y += 7)
          for (int x = Math.max(0, viewport.left); x < Math.min(bitmap.getWidth(), viewport.right); x += 7) {
            int pixel = bitmap.getPixel(x, y);
            int r = android.graphics.Color.red(pixel), g = android.graphics.Color.green(pixel), b = android.graphics.Color.blue(pixel);
            palette.add((r / 16 << 8) | (g / 16 << 4) | (b / 16));
            samples++; if (Math.max(r, Math.max(g, b)) > 100) colorful++;
          }
        if (samples > 0 && colorful > samples * visibleFraction && palette.size() > 80) {
          try (FileOutputStream output = new FileOutputStream(new File(target.getExternalFilesDir(null), name))) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output);
          }
          bitmap.recycle();
          check(true, "game-village.png".equals(name)
              ? "Composited illustrated village and building controls are visible in game-village.png"
              : "Original Nox illustration reaches the Android display in game-portrait.png");
          return;
        }
        bitmap.recycle();
      }
      Thread.sleep(100);
    } while (System.currentTimeMillis() < until);
    throw new AssertionError("Illustration did not reach the Android display: " + name);
  }

  private void saveSceneScreenshot(Context target, IllustratedSceneView view, String name) throws Exception {
    android.graphics.Rect viewport = new android.graphics.Rect();
    int[] origin = new int[2];
    runOnMainSync(() -> {view.getGlobalVisibleRect(viewport);view.getLocationOnScreen(origin);});
    check(viewport.width() > 0 && viewport.height() > 0, "Habitat viewport is visible");
    Bitmap reference=Bitmap.createBitmap(view.getWidth(),view.getHeight(),Bitmap.Config.ARGB_8888);
    runOnMainSync(()->view.painter.draw(new android.graphics.Canvas(reference),view.getWidth(),view.getHeight(),
        android.os.SystemClock.uptimeMillis(),view.reducedMotion,target.getResources().getDisplayMetrics().density));
    long until=System.currentTimeMillis()+10000;
    do {
      Bitmap actual=getUiAutomation().takeScreenshot();
      if(actual!=null){
        int samples=0,matches=0;
        for(int y=viewport.top+8;y<Math.min(actual.getHeight(),viewport.bottom-8);y+=13)
          for(int x=viewport.left+8;x<Math.min(actual.getWidth(),viewport.right-8);x+=13){
            int rx=x-origin[0],ry=y-origin[1];
            if(rx<0||ry<0||rx>=reference.getWidth()||ry>=reference.getHeight())continue;
            int a=actual.getPixel(x,y),e=reference.getPixel(rx,ry);samples++;
            int distance=Math.abs(android.graphics.Color.red(a)-android.graphics.Color.red(e))
                +Math.abs(android.graphics.Color.green(a)-android.graphics.Color.green(e))
                +Math.abs(android.graphics.Color.blue(a)-android.graphics.Color.blue(e));
            if(distance<72)matches++;
          }
        // Nonblank pixels alone can be the preceding village screen. Require this exact
        // companion layout on the real Android compositor before labeling a capture.
        if(samples>100 && matches>=samples*.85f){
          try(FileOutputStream output=new FileOutputStream(new File(target.getExternalFilesDir(null),name))){actual.compress(Bitmap.CompressFormat.PNG,100,output);}
          evidence.append("MEASURE ").append(name).append(" matching current portrait layout=").append(matches).append('/').append(samples).append('\n');
          actual.recycle();reference.recycle();check(true,"Composited habitat pixels are visible in "+name);return;
        }
        actual.recycle();
      }
      Thread.sleep(120);
    }while(System.currentTimeMillis()<until);
    reference.recycle();throw new AssertionError("Compositor did not show the current illustrated layout: "+name);
  }

  private void media(WorldRepository repository, Context target) throws Exception {
    Activity activity =
        startActivitySync(
            new Intent(target, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    waitForIdleSync();
    tapControl(activity, "village-Genesis");
    java.io.File directory = new java.io.File(target.getCacheDir(), "barcode-camera");
    directory.mkdirs();
    java.io.File photo = new java.io.File(directory, "test-selected-gallery.png");
    String barcode = "4006381333931";
    com.google.zxing.common.BitMatrix bars =
        new com.google.zxing.MultiFormatWriter()
            .encode(barcode, com.google.zxing.BarcodeFormat.EAN_13, 560, 180);
    int[] pixels = new int[560 * 180];
    for (int y = 0; y < 180; y++)
      for (int x = 0; x < 560; x++) pixels[y * 560 + x] = bars.get(x, y) ? 0xff000000 : 0xffffffff;
    android.graphics.Bitmap bitmap =
        android.graphics.Bitmap.createBitmap(
            pixels, 560, 180, android.graphics.Bitmap.Config.ARGB_8888);
    try (java.io.FileOutputStream out = new java.io.FileOutputStream(photo)) {
      bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out);
    }
    bitmap.recycle();
    android.net.Uri photoUri =
        androidx.core.content.FileProvider.getUriForFile(
            target, target.getPackageName() + ".barcodefiles", photo);
    runOnMainSync(
        () ->
            ((MainActivity) activity)
                .onActivityResult(4401, Activity.RESULT_OK, new Intent().setData(photoUri)));
    long until = System.currentTimeMillis() + 15_000;
    final String[] scanned = {""};
    do {
      runOnMainSync(
          () -> scanned[0] = firstInput(activity.getWindow().getDecorView()).getText().toString());
      if (scanned[0].contains(barcode)) break;
      Thread.sleep(200);
    } while (System.currentTimeMillis() < until);
    check(
        scanned[0].contains(barcode),
        "Selected-gallery content URI decoded offline and updated Genesis input");
    java.io.File backup = new java.io.File(directory, "test-export.json");
    android.net.Uri backupUri =
        androidx.core.content.FileProvider.getUriForFile(
            target, target.getPackageName() + ".barcodefiles", backup);
    runOnMainSync(
        () ->
            ((MainActivity) activity)
                .onActivityResult(4404, Activity.RESULT_OK, new Intent().setData(backupUri)));
    until = System.currentTimeMillis() + 10_000;
    java.util.ArrayList<JSONObject> exported = null;
    do {
      try {
        exported =
            CodlingStore.decode(
                new String(
                    java.nio.file.Files.readAllBytes(backup.toPath()),
                    java.nio.charset.StandardCharsets.UTF_8));
        break;
      } catch (Exception ignored) {
        Thread.sleep(200);
      }
    } while (System.currentTimeMillis() < until);
    check(
        exported != null && exported.size() == repository.snapshot().size(),
        "Android export writes a complete versioned backup through a content URI");
    String primary = WorldState.primary(repository.snapshot()).getString("id");
    JSONObject imported = new JSONObject(exported.get(0).toString());
    String addedId = "import-test-" + System.currentTimeMillis();
    imported.put("id", addedId).put("primary", false).put("home", "Sanctuary");
    exported.add(imported);
    try (java.io.FileOutputStream out = new java.io.FileOutputStream(backup)) {
      out.write(CodlingStore.encode(exported).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
    runOnMainSync(
        () ->
            ((MainActivity) activity)
                .onActivityResult(4405, Activity.RESULT_OK, new Intent().setData(backupUri)));
    until = System.currentTimeMillis() + 10_000;
    while (FamilyLife.find(repository.snapshot(), addedId) == null
        && System.currentTimeMillis() < until) Thread.sleep(200);
    check(
        FamilyLife.find(repository.snapshot(), addedId) != null,
        "Android backup import merges a new identity without replacing existing individuals");
    check(
        primary.equals(WorldState.primary(repository.snapshot()).getString("id")),
        "Backup import preserves Primary selection");
    repository.mutate(
        candidate -> {
          java.util.Iterator<JSONObject> iterator = candidate.iterator();
          while (iterator.hasNext())
            if (addedId.equals(iterator.next().optString("id"))) iterator.remove();
        });
    photo.delete();
    backup.delete();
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
    int oldX = target.getSharedPreferences("settings", Context.MODE_PRIVATE).getInt("overlayX", 16);
    android.view.accessibility.AccessibilityNodeInfo panel = close;
    java.util.List<android.view.accessibility.AccessibilityNodeInfo> handles =
        java.util.Collections.emptyList();
    while (panel != null && handles.isEmpty()) {
      handles = panel.findAccessibilityNodeInfosByText("drag");
      if (handles.isEmpty()) panel = panel.getParent();
    }
    check(panel != null, "Overlay panel remains accessible");
    check(!handles.isEmpty(), "Overlay provides a drag handle");
    android.graphics.Rect handle = new android.graphics.Rect();
    handles.get(0).getBoundsInScreen(handle);
    long down = android.os.SystemClock.uptimeMillis();
    int[] gesture = {
      android.view.MotionEvent.ACTION_DOWN,
      android.view.MotionEvent.ACTION_MOVE,
      android.view.MotionEvent.ACTION_UP
    };
    for (int i = 0; i < gesture.length; i++) {
      android.view.MotionEvent event =
          android.view.MotionEvent.obtain(
              down,
              android.os.SystemClock.uptimeMillis(),
              gesture[i],
              handle.centerX() + (i == 0 ? 0 : 40),
              handle.centerY() + (i == 0 ? 0 : 50),
              0);
      event.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);
      check(
          getUiAutomation().injectInputEvent(event, true),
          "Android accepted overlay touch event " + i);
      event.recycle();
      Thread.sleep(40);
    }
    Thread.sleep(400);
    check(
        target.getSharedPreferences("settings", Context.MODE_PRIVATE).getInt("overlayX", oldX)
            != oldX,
        "Real Android drag repositions and persists the overlay");
    close.refresh();
    check(close.isVisibleToUser(), "Overlay remains visible after dragging");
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
        "Android live-wallpaper preview rendered the illustrated Canvas scene");
    startActivitySync(
        new Intent(target, MainActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP));
    Thread.sleep(1200);
    check(
        !LivingWallpaperService.lastVisibility,
        "Wallpaper renderer pauses after preview becomes hidden");
  }

  private void waitFrame(IllustratedSceneView view) throws Exception {
    check(view != null, "Illustrated viewport exists");
    long until = System.currentTimeMillis() + 10000;
    while(view.framesDrawn==0 && System.currentTimeMillis()<until)Thread.sleep(100);
    check(view.framesDrawn>0,"Illustrated Canvas produced a frame on Android");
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
      if (image == null) throw new AssertionError("Android screenshot unavailable");
      if (image != null) {
        try (FileOutputStream out =
            new FileOutputStream(new File(target.getExternalFilesDir(null), filename))) {
          image.compress(Bitmap.CompressFormat.PNG, 100, out);
        }
        image.recycle();
      }
    } catch (Exception error) {
      throw new AssertionError("Screenshot evidence could not be saved", error);
    }
  }

  private IllustratedSceneView scene(Activity activity) {
    final IllustratedSceneView[] found = {null};
    runOnMainSync(() -> found[0] = findScene(activity.getWindow().getDecorView()));
    return found[0];
  }

  private static IllustratedSceneView findScene(View view) {
    if (view instanceof IllustratedSceneView) return (IllustratedSceneView) view;
    if (view instanceof ViewGroup)
      for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
        IllustratedSceneView result = findScene(((ViewGroup) view).getChildAt(i));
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
