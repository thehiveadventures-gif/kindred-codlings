package com.kindred.codlings;

import android.content.Context;
import android.content.Intent;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import org.json.JSONObject;

/** Reviewed original portrait studies, distinct from the deterministic 3D model. */
public final class CharacterArt {
  public static final String NOX_ASSET = "portraits/nox-b171-study-v1.png";
  private static Bitmap nox;
  private CharacterArt() {}

  public static boolean hasStudy(JSONObject c) {
    // The owner supplied Nox's name and screenshot, not the full genome/UUID. This is
    // explicitly a portrait study of that named reference, never a universal genome portrait.
    return c != null && "Nox-B171".equals(c.optString("name"))
        && "Fantasy".equals(c.optString("genre"))
        && c.optString("genome").matches("[a-fA-F0-9]{64}")
        && c.optString("genome").toLowerCase(java.util.Locale.ROOT).startsWith("b171");
  }

  public static synchronized Bitmap bitmap(Context c) {
    if (nox == null) {
      try (java.io.InputStream input = c.getAssets().open(NOX_ASSET)) {
        nox = BitmapFactory.decodeStream(input);
        if (nox == null) throw new java.io.IOException("Invalid portrait");
      } catch (java.io.IOException e) { throw new IllegalStateException("Packaged portrait could not be loaded", e); }
    }
    return nox;
  }

  public static View preview(Context c, int height, Runnable open) {
    ImageView image = new ImageView(c);
    image.setImageBitmap(bitmap(c));
    image.setScaleType(ImageView.ScaleType.CENTER_CROP);
    image.setAdjustViewBounds(true);
    image.setContentDescription("Original illustrated study of Nox-B171: green skin, gold horns, dark braids and violet armor. Open the full artwork.");
    image.setTag("nox-illustration");
    image.setFocusable(true);
    image.setOnClickListener(v -> open.run());
    image.setLayoutParams(new LinearLayout.LayoutParams(-1, Ui.dp(c, height)));
    return image;
  }

  public static void open(Context c) { c.startActivity(new Intent(c, IllustrationActivity.class)); }
}
