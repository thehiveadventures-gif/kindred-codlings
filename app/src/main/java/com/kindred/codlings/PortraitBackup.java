package com.kindred.codlings;

import android.content.Context;
import android.util.AtomicFile;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;
import org.json.*;

/** Portable, credential-free world + original portrait records. Never overwrites existing artwork. */
public final class PortraitBackup {
  private static final int MAX_WORLD = 8_000_000;
  private static final int MAX_RECORD = 24_000_000;
  private static final int MAX_ART = 300;
  // Bound total retained record bytes as well as each ZIP entry (mobile heap safety).
  private static final long MAX_TOTAL_ART_BYTES = 48_000_000L;
  private PortraitBackup() {}

  public static void exportTo(Context context, WorldRepository repository, OutputStream destination) throws Exception {
    synchronized (repository) {
    String world = repository.export();
    byte[] worldBytes = world.getBytes(StandardCharsets.UTF_8);
    if (worldBytes.length > MAX_WORLD) throw new IOException("World backup is too large");
    ZipOutputStream zip = new ZipOutputStream(destination);
    add(zip, "world.json", worldBytes);
    HashSet<String> seen = new HashSet<>();
    long exportedArtBytes = 0;
    for (JSONObject c : repository.snapshot()) {
      String key = PortraitStore.key(c);
      if (!seen.add(key)) continue;
      if (seen.size() > MAX_ART) throw new IOException("Too many portraits");
      File file = new File(context.getFilesDir(), "portrait-art/" + key + ".record");
      if (!file.isFile()) continue;
      byte[] bytes = new AtomicFile(file).readFully();
      if (bytes.length > MAX_RECORD) throw new IOException("Portrait record too large");
      exportedArtBytes += bytes.length;
      if (exportedArtBytes > MAX_TOTAL_ART_BYTES)
        throw new IOException("Combined portrait export exceeds safe backup budget");
      validate(c, bytes);
      add(zip, "portraits/" + key + ".record", bytes);
    }
    zip.finish();
    }
  }

  private static void add(ZipOutputStream zip, String name, byte[] data) throws IOException {
    zip.putNextEntry(new ZipEntry(name));
    zip.write(data);
    zip.closeEntry();
  }

  private static byte[] readBounded(InputStream in, int limit) throws IOException {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    byte[] buffer = new byte[8192];
    int n;
    while ((n = in.read(buffer)) != -1) {
      if (out.size() > limit - n) throw new IOException("Backup entry exceeds safe size");
      out.write(buffer, 0, n);
    }
    return out.toByteArray();
  }

  private static void validate(JSONObject c, byte[] bytes) throws Exception {
    JSONObject record = new JSONObject(new String(bytes, StandardCharsets.UTF_8));
    if (!c.optString("genome").equals(record.optString("genome")))
      throw new IOException("Portrait genome mismatch");
    String base64 = record.getString("png");
    byte[] pixels = Base64.getDecoder().decode(base64);
    if (pixels.length == 0 || pixels.length > 16 * 1024 * 1024
        || !CodlingLife.digestBytes(pixels).equals(record.optString("sha256")))
      throw new IOException("Portrait checksum mismatch");
    android.graphics.BitmapFactory.Options bounds = new android.graphics.BitmapFactory.Options();
    bounds.inJustDecodeBounds = true;
    android.graphics.BitmapFactory.decodeByteArray(pixels, 0, pixels.length, bounds);
    if (bounds.outWidth < 128 || bounds.outHeight < 128 || bounds.outWidth > 4096
        || bounds.outHeight > 4096 || (long) bounds.outWidth * bounds.outHeight > 16_000_000)
      throw new IOException("Invalid portrait dimensions");
  }

  public static int importFrom(Context context, WorldRepository repository, InputStream source) throws Exception {
    String world = null;
    HashMap<String, byte[]> art = new HashMap<>();
    ZipInputStream zip = new ZipInputStream(source);
    ZipEntry entry;
    int entries = 0;
    long totalArtBytes = 0;
    while ((entry = zip.getNextEntry()) != null) {
      if (++entries > MAX_ART + 1) throw new IOException("Too many backup entries");
      String name = entry.getName();
      if (entry.isDirectory()) continue;
      if ("world.json".equals(name)) {
        if (world != null) throw new IOException("Duplicate world");
        world = new String(readBounded(zip, MAX_WORLD), StandardCharsets.UTF_8);
      } else if (name.matches("portraits/[a-f0-9]{64}\\.record")) {
        String key = name.substring(10, 74);
        if (art.containsKey(key)) throw new IOException("Duplicate portrait");
        byte[] record = readBounded(zip, MAX_RECORD);
        totalArtBytes += record.length;
        if (totalArtBytes > MAX_TOTAL_ART_BYTES)
          throw new IOException("Combined portrait backup exceeds safe memory budget");
        art.put(key, record);
      } else throw new IOException("Unexpected backup entry");
      zip.closeEntry();
    }
    if (world == null) throw new IOException("Missing world");
    ArrayList<JSONObject> incoming = CodlingStore.decode(world);
    HashMap<String, JSONObject> identities = new HashMap<>();
    for (JSONObject c : incoming) identities.put(PortraitStore.key(c), c);
    for (Map.Entry<String, byte[]> e : art.entrySet()) {
      JSONObject c = identities.get(e.getKey());
      if (c == null) throw new IOException("Unmatched portrait");
      validate(c, e.getValue());
    }
    // Write only missing portraits before committing the world. If any write or world
    // merge fails, remove just the files created by this import; existing art wins.
    // The repository lock prevents another world mutation during this operation.
    synchronized (repository) {
      HashSet<String> current = new HashSet<>();
      for (JSONObject c : repository.snapshot()) current.add(PortraitStore.key(c));
      ArrayList<File> created = new ArrayList<>();
      try {
        for (Map.Entry<String, byte[]> e : art.entrySet()) {
          File file = new File(context.getFilesDir(), "portrait-art/" + e.getKey() + ".record");
          if (file.exists()) continue; // Never overwrite a previously saved painting.
          File parent = file.getParentFile();
          if (!parent.exists() && !parent.mkdirs()) throw new IOException("Portrait directory unavailable");
          AtomicFile atomic = new AtomicFile(file);
          FileOutputStream out = null;
          try {
            out = atomic.startWrite();
            out.write(e.getValue());
            atomic.finishWrite(out);
            created.add(file);
          } catch (Exception error) {
            if (out != null) atomic.failWrite(out);
            throw error;
          }
        }
        repository.importSnapshot(world);
      } catch (Exception failure) {
        for (File file : created) {
          new AtomicFile(file).delete();
        }
        throw failure;
      }
      context.getSharedPreferences("settings", Context.MODE_PRIVATE).edit()
          .putLong("artRevision", System.currentTimeMillis()).apply();
      return created.size();
    }
  }
}
