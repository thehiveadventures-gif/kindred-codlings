package com.kindred.codlings;

import android.content.Context;
import android.graphics.*;
import android.net.Uri;
import java.io.*;

public final class ImageTools {
  private ImageTools() {}

  public static File offeringFile(Context context, String name) {
    if (name == null || !name.matches("offering-[a-zA-Z0-9-]+\\.jpg")) return null;
    return new File(context.getFilesDir(), "offerings/" + name);
  }

  public static Bitmap read(Context context, Uri uri, int edge) throws IOException {
    BitmapFactory.Options bounds = new BitmapFactory.Options();
    bounds.inJustDecodeBounds = true;
    try (InputStream in = context.getContentResolver().openInputStream(uri)) {
      if (in == null) throw new IOException("Image unavailable");
      BitmapFactory.decodeStream(in, null, bounds);
    }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw new IOException("Invalid image");
    BitmapFactory.Options options = new BitmapFactory.Options();
    int sample = 1;
    while (Math.max(bounds.outWidth, bounds.outHeight) / (long) sample > edge && sample < (1 << 24))
      sample *= 2;
    options.inSampleSize = sample;
    try (InputStream in = context.getContentResolver().openInputStream(uri)) {
      Bitmap result = BitmapFactory.decodeStream(in, null, options);
      if (result == null) throw new IOException("Image could not be opened");
      return result;
    }
  }

  public static File keepOffering(Context context, Uri uri) throws IOException {
    Bitmap image = read(context, uri, 1280);
    File dir = new File(context.getFilesDir(), "offerings");
    if (!dir.exists() && !dir.mkdirs()) throw new IOException("Photo storage unavailable");
    File file = File.createTempFile("offering-", ".jpg", dir);
    try (FileOutputStream out = new FileOutputStream(file)) {
      if (!image.compress(Bitmap.CompressFormat.JPEG, 82, out))
        throw new IOException("Photo could not be saved");
      out.getFD().sync();
    } catch (IOException e) {
      file.delete();
      throw e;
    } finally {
      image.recycle();
    }
    return file;
  }
}
