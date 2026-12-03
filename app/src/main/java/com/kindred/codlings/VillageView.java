package com.kindred.codlings;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.util.function.Consumer;

/** An illustrated world with actual native, keyboard- and TalkBack-accessible building controls. */
public final class VillageView extends FrameLayout {
  private final View art;
  private final boolean reducedMotion;
  private long started;
  public volatile long drawnFrames;
  public final int artworkWidth, artworkHeight;

  public VillageView(Context c, boolean reducedMotion, Consumer<String> visit) {
    super(c);
    this.reducedMotion = reducedMotion;
    Bitmap bitmap = VillageArt.bitmap(c);
    artworkWidth = bitmap.getWidth(); artworkHeight = bitmap.getHeight();
    setTag("village-map");
    art = new View(c) {
      final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
      @Override protected void onDraw(Canvas canvas) {
        paint.setAlpha(255);
        canvas.drawBitmap(bitmap, null, new Rect(0, 0, getWidth(), getHeight()), paint);
        // A restrained ambient layer. The painting is explicitly 2D; companions remain real 3D.
        if (!VillageView.this.reducedMotion) {
          float time = (android.os.SystemClock.uptimeMillis() - started) / 1000f;
          paint.setColor(0xffffe5a0);
          for (int i = 0; i < 13; i++) {
            float x = (.10f + (i * .173f) % .82f + .012f * (float)Math.sin(time * .6f + i)) * getWidth();
            float y = (.35f + (i * .117f) % .55f - (time * .008f) % .08f) * getHeight();
            paint.setAlpha(Math.round(95 + 55 * (float)Math.sin(time + i)));
            canvas.drawCircle(x, y, Ui.dp(c, i % 3 == 0 ? 1.6f : 1), paint);
          }
          if (isAttachedToWindow() && getWindowVisibility() == VISIBLE) postInvalidateDelayed(66);
        }
        paint.setAlpha(255);
        drawnFrames++;
      }
    };
    art.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    addView(art, new FrameLayout.LayoutParams(-1, -1));
    for (VillageMap.Place p : VillageMap.PLACES) {
      // Keep platform text rendering/accessibility; paint only the decorative nameplate.
      Button door = new Button(c);
      Drawable plateBackground = new Drawable() {
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        @Override public void draw(Canvas canvas) {
          float inset = Ui.dp(c, 3), bottom = getBounds().bottom - Ui.dp(c, 3);
          float plateHeight = Math.max(Ui.dp(c, 30), door.getTextSize() * 1.8f);
          RectF plate = new RectF(getBounds().left + inset, bottom - plateHeight, getBounds().right - inset, bottom);
          paint.setShader(new LinearGradient(0, plate.top, 0, plate.bottom,
              new int[] {0xef263035, 0xf00e181d}, null, Shader.TileMode.CLAMP));
          paint.setStyle(Paint.Style.FILL);
          canvas.drawRoundRect(plate, Ui.dp(c, 5), Ui.dp(c, 5), paint);
          paint.setShader(null);
          paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(Ui.dp(c, door.isFocused() ? 2 : 1));
          paint.setColor(door.isPressed() || door.isFocused() ? 0xffffe4a1 : 0xffc9a862);
          canvas.drawRoundRect(plate, Ui.dp(c, 5), Ui.dp(c, 5), paint);
        }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
      };
      door.setText(p.label);
      door.setTextSize(12);
      door.setTypeface(Typeface.create("serif", Typeface.BOLD));
      door.setTextColor(0xffffedc1);
      door.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
      door.setMaxLines(1);
      door.setEllipsize(android.text.TextUtils.TruncateAt.END);
      door.setAllCaps(false);
      door.setContentDescription(p.description);
      door.setTag("village-" + p.key);
      door.setMinimumHeight(Ui.dp(c, 48));
      door.setMinimumWidth(Ui.dp(c, 48));
      door.setPadding(Ui.dp(c, 4), 0, Ui.dp(c, 4), Ui.dp(c, 8));
      door.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x50ffe2a0),
          plateBackground, new ColorDrawable(Color.WHITE)));
      door.setOnClickListener(v -> visit.accept(p.key));
      addView(door, new FrameLayout.LayoutParams(1, 1));
    }
  }

  @Override protected void onMeasure(int widthSpec, int heightSpec) {
    int width = MeasureSpec.getSize(widthSpec);
    super.onMeasure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
        MeasureSpec.makeMeasureSpec(Math.round(width * (float)artworkHeight / artworkWidth), MeasureSpec.EXACTLY));
  }

  @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
    art.layout(0, 0, getMeasuredWidth(), getMeasuredHeight());
    for (int i = 0; i < VillageMap.PLACES.length; i++) {
      VillageMap.Place p = VillageMap.PLACES[i];
      View door = getChildAt(i + 1);
      int left = Math.round(p.left * getMeasuredWidth()), top = Math.round(p.top * getMeasuredHeight());
      int right = Math.round(p.right * getMeasuredWidth()), bottom = Math.round(p.bottom * getMeasuredHeight());
      door.measure(MeasureSpec.makeMeasureSpec(right - left, MeasureSpec.EXACTLY),
          MeasureSpec.makeMeasureSpec(bottom - top, MeasureSpec.EXACTLY));
      door.layout(left, top, right, bottom);
    }
  }

  @Override protected void onAttachedToWindow() {
    super.onAttachedToWindow(); started = android.os.SystemClock.uptimeMillis(); art.invalidate();
  }

  public boolean reducesMotion() { return reducedMotion; }
}
