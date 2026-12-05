package com.kindred.codlings;

import android.content.Context;
import android.util.AtomicFile;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.json.*;

/** One process-wide owner. AtomicFile fsync/rollback precedes publishing any mutation. */
public final class WorldRepository {
  private static WorldRepository instance;

  public static synchronized WorldRepository get(Context context) {
    if (instance == null) instance = new WorldRepository(context.getApplicationContext());
    return instance;
  }

  private final AtomicFile file;
  private final ArrayList<JSONObject> live = new ArrayList<>();
  private String error = "";
  private boolean healthy = true;
  private String recoverySnapshot = "";

  private WorldRepository(Context context) {
    file = new AtomicFile(new File(context.getFilesDir(), "world-v3.json"));
    try {
      if (file.getBaseFile().exists() || new File(file.getBaseFile() + ".bak").exists()) {
        recoverySnapshot = new String(file.readFully(), StandardCharsets.UTF_8);
        live.addAll(CodlingStore.decode(recoverySnapshot));
      } else {
        android.content.SharedPreferences old =
            context.getSharedPreferences("MainActivity", Context.MODE_PRIVATE);
        String v2 = old.getString("codlings-v2", null);
        recoverySnapshot = v2 == null ? old.getString("codlings-v1", "[]") : v2;
        live.addAll(
            v2 == null
                ? CodlingStore.decodeLegacy(old.getString("codlings-v1", "[]"))
                : CodlingStore.decode(v2));
      }
      // Resolve interrupted portable art imports against the last durable world
      // before normalizing or advancing simulation state.
      PortraitBackup.reconcile(context, live);
      String legacy =
          context
              .getSharedPreferences("MainActivity", Context.MODE_PRIVATE)
              .getString("primary-id", "");
      CodlingTransaction.commit(
          live,
          candidate -> {
            WorldState.normalize(candidate, legacy, System.currentTimeMillis());
            LifeSimulation.advance(candidate, System.currentTimeMillis());
          },
          this::write);
    } catch (Exception e) {
      healthy = false;
      error =
          "Save recovery required. Your existing files were preserved. Do not clear data or"
              + " uninstall.";
    }
  }

  public synchronized boolean healthy() {
    return healthy;
  }

  public synchronized String error() {
    return error;
  }

  public synchronized ArrayList<JSONObject> snapshot() {
    ArrayList<JSONObject> copy = new ArrayList<>();
    if (!healthy)
      return copy; // Failed saves remain intact on disk and can still be exported for recovery.
    try {
      for (JSONObject c : live) copy.add(new JSONObject(c.toString()));
    } catch (JSONException e) {
      throw new IllegalStateException(e);
    }
    return copy;
  }

  public synchronized void mutate(CodlingTransaction.Mutation mutation) throws Exception {
    if (!healthy) throw new IOException(error);
    CodlingTransaction.commit(
        live,
        candidate -> {
          mutation.apply(candidate);
          WorldState.validate(candidate);
        },
        this::write);
  }

  public synchronized void advance(long now) throws Exception {
    mutate(candidate -> LifeSimulation.advance(candidate, now));
  }

  private void write(List<JSONObject> candidate) throws Exception {
    byte[] bytes = CodlingStore.encode(candidate).getBytes(StandardCharsets.UTF_8);
    FileOutputStream out = null;
    try {
      out = file.startWrite();
      out.write(bytes);
      file.finishWrite(out);
    } catch (Exception e) {
      if (out != null) file.failWrite(out);
      throw e;
    }
  }

  public synchronized String export() {
    if (!healthy && !recoverySnapshot.isEmpty()) return recoverySnapshot;
    try {
      return CodlingStore.encode(live);
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  public synchronized void importSnapshot(String source) throws Exception {
    ArrayList<JSONObject> imported = CodlingStore.decode(source);
    // Import merges identities; an existing individual always wins over an older backup.
    mutate(
        candidate -> {
          for (JSONObject c : imported)
            if (FamilyLife.find(candidate, c.optString("id")) == null) {
              JSONObject copy = new JSONObject(c.toString());
              copy.put("primary", false);
              if (("Biome".equals(copy.optString("home"))
                      && HabitatPolicy.count(candidate, "Biome") >= 4)
                  || ("Nursery".equals(copy.optString("home"))
                      && HabitatPolicy.count(candidate, "Nursery") >= 4))
                copy.put("home", "Sanctuary");
              candidate.add(copy);
            }
          WorldState.normalize(candidate, "", System.currentTimeMillis());
        });
  }
}
