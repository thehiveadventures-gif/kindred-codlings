package com.kindred.codlings;

import android.content.Context;
import android.graphics.*;
import android.util.AtomicFile;
import android.util.LruCache;
import java.io.*;
import java.nio.charset.StandardCharsets;
import org.json.*;

/** Artwork lives independently of world state, keyed by the full saved genome and art identity. */
public final class PortraitStore {
  private static final LruCache<String, Bitmap> cache = new LruCache<String, Bitmap>(10 * 1024 * 1024) {
    @Override protected int sizeOf(String key, Bitmap bitmap) { return bitmap.getAllocationByteCount(); }
  };
  private PortraitStore() {}
  public static String key(JSONObject c) { return CodlingLife.digest(c.optString("genome") + "|" + c.optString("genre") + "|" + c.optString("gender")); }
  private static File file(Context context, JSONObject c, String ext) { return new File(context.getFilesDir(), "portrait-art/" + key(c) + ext); }
  private static JSONObject record(Context context, JSONObject c) throws Exception {
    return new JSONObject(new String(new AtomicFile(file(context,c,".record")).readFully(), StandardCharsets.UTF_8));
  }
  public static synchronized JSONObject metadata(Context context, JSONObject c) {
    try { JSONObject r = record(context,c); r.remove("png"); return r; }
    catch (Exception e) { return null; }
  }
  public static synchronized Bitmap bitmap(Context context, JSONObject c, int edge) {
    try {
      JSONObject metadata = record(context,c);
      if (!c.optString("genome").equals(metadata.optString("genome"))) return null;
      String cacheKey = key(c) + "|" + metadata.optString("sha256") + "|" + edge;
      Bitmap result = cache.get(cacheKey);
      if (result != null) return result;
      byte[] bytes = java.util.Base64.getDecoder().decode(metadata.getString("png"));
      if (!CodlingLife.digestBytes(bytes).equals(metadata.optString("sha256"))) return null;
      BitmapFactory.Options bounds = new BitmapFactory.Options(); bounds.inJustDecodeBounds = true;
      BitmapFactory.decodeByteArray(bytes,0,bytes.length,bounds);
      BitmapFactory.Options options = new BitmapFactory.Options(); options.inSampleSize = 1;
      while (Math.max(bounds.outWidth,bounds.outHeight) / options.inSampleSize > edge * 2L) options.inSampleSize *= 2;
      result = BitmapFactory.decodeByteArray(bytes,0,bytes.length,options);
      if (result != null) cache.put(cacheKey,result);
      return result;
    } catch (Exception e) { return CharacterArt.hasStudy(c) ? CharacterArt.bitmap(context) : null; }
  }
  public static synchronized void save(Context context, JSONObject c, byte[] png, String generator, String info) throws Exception {
    BitmapFactory.Options bounds = new BitmapFactory.Options(); bounds.inJustDecodeBounds = true;
    BitmapFactory.decodeByteArray(png,0,png.length,bounds);
    if (bounds.outWidth < 128 || bounds.outHeight < 128 || bounds.outWidth > 4096 || bounds.outHeight > 4096
        || (long)bounds.outWidth * bounds.outHeight > 16_000_000 || png.length > 16 * 1024 * 1024)
      throw new IOException("Portrait dimensions or file size are unsupported");
    File directory = file(context,c,".png").getParentFile();
    if (!directory.exists() && !directory.mkdirs()) throw new IOException("Portrait storage unavailable");
    CodlingArtBrief brief = new CodlingArtBrief(c);
    JSONObject metadata = new JSONObject().put("genome",c.optString("genome")).put("briefVersion",CodlingArtBrief.VERSION)
        .put("briefDigest",brief.digest).put("seed",brief.seed).put("sha256",CodlingLife.digestBytes(png))
        .put("generator",generator).put("info",info.length()>8192?info.substring(0,8192):info)
        .put("created",System.currentTimeMillis()).put("width",bounds.outWidth).put("height",bounds.outHeight);
    // Commit the pixels and metadata as one AtomicFile record: a failed replacement retains the old art.
    File record = file(context,c,".record");
    JSONObject bundle = new JSONObject(metadata.toString()).put("png",java.util.Base64.getEncoder().encodeToString(png));
    write(new AtomicFile(record),bundle.toString().getBytes(StandardCharsets.UTF_8));
    cache.evictAll();
    context.getSharedPreferences("settings",Context.MODE_PRIVATE).edit().putLong("artRevision",System.currentTimeMillis()).commit();
  }
  private static void write(AtomicFile file, byte[] bytes) throws IOException {
    FileOutputStream out = null;
    try { out = file.startWrite(); out.write(bytes); file.finishWrite(out); }
    catch (IOException e) { if (out != null) file.failWrite(out); throw e; }
  }
}
