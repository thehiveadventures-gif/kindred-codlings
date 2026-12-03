package com.kindred.codlings;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import java.io.IOException;

/** One shared decoded painting; no network, no GL context per building or list cell. */
public final class VillageArt {
  private static Bitmap painting;
  private VillageArt() {}

  public static synchronized Bitmap bitmap(Context context) {
    if (painting == null) {
      try (java.io.InputStream input = context.getAssets().open("world/kindred-valley-v1.png")) {
        painting = BitmapFactory.decodeStream(input);
        if (painting == null) throw new IOException("Invalid village image");
      } catch (IOException e) {
        throw new IllegalStateException("The packaged village illustration could not be loaded", e);
      }
    }
    return painting;
  }

  public static GradientDrawable frame(Context c, int color) {
    GradientDrawable background = new GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM, new int[] {color, 0xff111d22});
    background.setCornerRadius(Ui.dp(c, 10));
    background.setStroke(Ui.dp(c, 1), 0xffa88c51);
    return background;
  }

  public static View banner(Context c, String page, String title, String subtitle) {
    FrameLayout frame = new FrameLayout(c);
    VillageMap.Place place = VillageMap.forPage(page);
    // A background must not participate in measuring a wrap-content header.
    // A MATCH_PARENT child View otherwise consumes the full Activity height.
    Drawable artwork = new Drawable() {
      final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
      @Override public void draw(Canvas canvas) {
        Bitmap image = bitmap(c);
        float centerX = (place.left + place.right) * image.getWidth() / 2,
            centerY = (place.top + place.bottom) * image.getHeight() / 2;
        float width = (place.right - place.left) * image.getWidth(),
            height = (place.bottom - place.top) * image.getHeight();
        float ratio = getBounds().width() / (float)Math.max(1, getBounds().height());
        if (width / height > ratio) width = height * ratio;
        else height = width / ratio;
        Rect source = new Rect(Math.round(centerX - width / 2), Math.round(centerY - height / 2),
            Math.round(centerX + width / 2), Math.round(centerY + height / 2));
        canvas.drawBitmap(image, source, getBounds(), paint);
        paint.setShader(new LinearGradient(0, 0, getBounds().width(), 0,
            new int[] {0xf30e1920, 0xce0e1920, 0x70101c22}, null, Shader.TileMode.CLAMP));
        canvas.drawRect(getBounds(), paint);
        paint.setShader(null);
      }
      @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
      @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
      @Override public int getOpacity() { return PixelFormat.OPAQUE; }
    };
    frame.setBackground(artwork);
    LinearLayout words = Ui.column(c);
    words.setPadding(Ui.dp(c, 18), Ui.dp(c, 8), Ui.dp(c, 18), Ui.dp(c, 8));
    TextView brand = Ui.text(c, "KINDRED  /  " + ("Profile".equals(page) ? "COMPANION" : page.toUpperCase(java.util.Locale.ROOT)), 10, Ui.GOLD);
    words.addView(brand);
    TextView heading = Ui.text(c, title, 23, Ui.INK);
    heading.setTypeface(Typeface.create("serif", Typeface.BOLD));
    heading.setMaxLines(2);
    heading.setEllipsize(TextUtils.TruncateAt.END);
    words.addView(heading);
    if (!subtitle.isEmpty()) {
      TextView caption = Ui.text(c, subtitle, 12, Ui.MUTED);
      caption.setMaxLines(2);
      caption.setEllipsize(TextUtils.TruncateAt.END);
      words.addView(caption);
    }
    frame.addView(words, new FrameLayout.LayoutParams(-1, -2));
    return frame;
  }
}
