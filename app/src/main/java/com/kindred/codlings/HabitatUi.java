package com.kindred.codlings;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

/** Original native game controls; no downloaded artwork or extra rendering surfaces. */
final class HabitatUi {
  private HabitatUi() {}

  static LinearLayout status(Context context, String[] labels, int[] values) {
    LinearLayout row = Ui.row(context);
    row.setPadding(0, Ui.dp(context, 10), 0, Ui.dp(context, 10));
    for (int i = 0; i < labels.length; i++) {
      LinearLayout meter = Ui.column(context);
      meter.setPadding(Ui.dp(context, 10), Ui.dp(context, 8), Ui.dp(context, 10), Ui.dp(context, 8));
      GradientDrawable panel = Ui.shape(Color.rgb(22, 49, 50), 14, context);
      panel.setStroke(Ui.dp(context, 1), Color.rgb(57, 93, 83));
      meter.setBackground(panel);
      TextView label = Ui.text(context, labels[i] + "  " + values[i], 12, Ui.INK);
      meter.addView(label);
      ProgressBar bar = new ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
      bar.setMax(100);
      bar.setProgress(values[i]);
      bar.setProgressTintList(ColorStateList.valueOf(i == 0 ? Ui.GOLD : Ui.ACCENT));
      bar.setProgressBackgroundTintList(ColorStateList.valueOf(Color.rgb(42, 74, 68)));
      bar.setContentDescription(labels[i] + ": " + values[i] + " out of 100");
      meter.addView(bar, new LinearLayout.LayoutParams(-1, Ui.dp(context, 6)));
      LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
      if (i > 0) params.leftMargin = Ui.dp(context, 6);
      row.addView(meter, params);
    }
    return row;
  }

  static Button action(Context context, LinearLayout row, String label, Runnable task) {
    Button button = Ui.button(context, label, task);
    button.setMinHeight(Ui.dp(context, 58));
    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
    if (row.getChildCount() > 0) params.leftMargin = Ui.dp(context, 6);
    row.addView(button, params);
    return button;
  }

  static void navigation(Context context, TextView item, String tab, boolean selected) {
    int color = selected ? Ui.ACCENT : Ui.MUTED;
    item.setCompoundDrawablesWithIntrinsicBounds(null, new Icon(context, tab, color), null, null);
    item.setCompoundDrawablePadding(Ui.dp(context, 3));
    item.setPadding(Ui.dp(context, 2), Ui.dp(context, 7), Ui.dp(context, 2), Ui.dp(context, 5));
    item.setFocusable(true);
    item.setSelected(selected);
    item.setBackground(new RippleDrawable(ColorStateList.valueOf(0x446fbd9e),
        Ui.shape(selected ? Color.rgb(32, 62, 60) : Ui.PANEL, 14, context), null));
  }

  private static final class Icon extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String name;
    private final int size;

    Icon(Context context, String name, int color) {
      this.name = name;
      size = Ui.dp(context, 21);
      paint.setColor(color);
      paint.setStyle(Paint.Style.STROKE);
      paint.setStrokeWidth(1.7f);
      paint.setStrokeCap(Paint.Cap.ROUND);
      paint.setStrokeJoin(Paint.Join.ROUND);
    }

    @Override public int getIntrinsicWidth() { return size; }
    @Override public int getIntrinsicHeight() { return size; }
    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
    @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }

    @Override public void draw(Canvas canvas) {
      canvas.save();
      canvas.translate(getBounds().left, getBounds().top);
      canvas.scale(getBounds().width() / 24f, getBounds().height() / 24f);
      Path path = new Path();
      switch (name) {
        case "Home":
          path.moveTo(3, 11); path.lineTo(12, 3); path.lineTo(21, 11);
          path.moveTo(5, 10); path.lineTo(5, 21); path.lineTo(10, 21);
          path.lineTo(10, 15); path.lineTo(14, 15); path.lineTo(14, 21);
          path.lineTo(19, 21); path.lineTo(19, 10);
          break;
        case "Genesis":
          canvas.drawRoundRect(3, 3, 21, 21, 4, 4, paint);
          for (int i : new int[] {7, 10, 12, 16}) canvas.drawLine(i, 7, i, 17, paint);
          canvas.drawLine(1, 12, 23, 12, paint);
          break;
        case "World":
          path.moveTo(3, 21); path.lineTo(21, 21);
          path.moveTo(7, 20); path.lineTo(7, 11);
          path.moveTo(3, 12); path.lineTo(7, 3); path.lineTo(11, 12); path.close();
          path.moveTo(16, 21); path.lineTo(16, 15);
          canvas.drawCircle(16, 11, 5, paint);
          break;
        case "Collection":
          path.moveTo(12, 5); path.cubicTo(9, 2, 5, 3, 2, 4);
          path.lineTo(2, 20); path.cubicTo(6, 18, 9, 19, 12, 21);
          path.cubicTo(15, 19, 18, 18, 22, 20); path.lineTo(22, 4);
          path.cubicTo(18, 3, 15, 2, 12, 5); path.lineTo(12, 21);
          break;
        default:
          for (int i = 5; i < 22; i += 7) canvas.drawLine(4, i, 20, i, paint);
      }
      canvas.drawPath(path, paint);
      canvas.restore();
    }
  }
}
