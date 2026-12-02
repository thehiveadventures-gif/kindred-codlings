package com.kindred.codlings;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.*;
import android.widget.*;

public final class Ui {
  public static final int BG = Color.rgb(11, 18, 27),
      PANEL = Color.rgb(25, 38, 42),
      INK = Color.rgb(236, 241, 238),
      MUTED = Color.rgb(164, 185, 188),
      ACCENT = Color.rgb(127, 221, 193),
      GOLD = Color.rgb(221, 186, 123);

  private Ui() {}

  public static int dp(Context c, float value) {
    return Math.round(value * c.getResources().getDisplayMetrics().density);
  }

  public static GradientDrawable shape(int color, int radius, Context c) {
    GradientDrawable d = new GradientDrawable();
    d.setColor(color);
    d.setCornerRadius(dp(c, radius));
    return d;
  }

  public static TextView text(Context c, String value, int size, int color) {
    TextView t = new TextView(c);
    t.setText(value);
    t.setTextSize(size);
    t.setTextColor(color);
    t.setPadding(0, dp(c, 5), 0, dp(c, 5));
    return t;
  }

  public static LinearLayout column(Context c) {
    LinearLayout l = new LinearLayout(c);
    l.setOrientation(LinearLayout.VERTICAL);
    return l;
  }

  public static LinearLayout row(Context c) {
    LinearLayout l = new LinearLayout(c);
    l.setOrientation(LinearLayout.HORIZONTAL);
    l.setGravity(Gravity.CENTER_VERTICAL);
    return l;
  }

  public static LinearLayout card(Context c) {
    LinearLayout l = column(c);
    l.setPadding(dp(c, 16), dp(c, 12), dp(c, 16), dp(c, 12));
    l.setBackground(VillageArt.frame(c, PANEL));
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
    p.bottomMargin = dp(c, 14);
    l.setLayoutParams(p);
    return l;
  }

  public static Button button(Context c, String label, Runnable action) {
    Button b = new Button(c);
    b.setText(label);
    b.setAllCaps(false);
    b.setTextSize(15);
    b.setTextColor(INK);
    b.setMinHeight(dp(c, 50));
    b.setPadding(dp(c, 12), dp(c, 8), dp(c, 12), dp(c, 8));
    b.setBackground(new android.graphics.drawable.RippleDrawable(
        android.content.res.ColorStateList.valueOf(0x447fddc1), VillageArt.frame(c, Color.rgb(39, 61, 58)), null));
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
    p.topMargin = dp(c, 5);
    p.bottomMargin = dp(c, 5);
    b.setLayoutParams(p);
    b.setOnClickListener(v -> action.run());
    return b;
  }

  public static EditText field(Context c, String hint) {
    EditText e = new EditText(c);
    e.setTextColor(INK);
    e.setHintTextColor(MUTED);
    e.setTextSize(16);
    e.setHint(hint);
    e.setPadding(dp(c, 12), dp(c, 10), dp(c, 12), dp(c, 10));
    e.setBackground(shape(Color.rgb(30, 47, 58), 10, c));
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
    p.topMargin = dp(c, 6);
    p.bottomMargin = dp(c, 10);
    e.setLayoutParams(p);
    return e;
  }

  public interface KeyboardState {
    void changed(boolean visible);
  }

  public static void insets(Activity activity, View target) {
    insets(activity, target, null);
  }

  public static void insets(Activity activity, View target, KeyboardState keyboard) {
    if (Build.VERSION.SDK_INT >= 30) activity.getWindow().setDecorFitsSystemWindows(false);

    activity.getWindow().setStatusBarColor(BG);
    activity.getWindow().setNavigationBarColor(BG);
    int left = target.getPaddingLeft(),
        top = target.getPaddingTop(),
        right = target.getPaddingRight(),
        bottom = target.getPaddingBottom();
    target.setOnApplyWindowInsetsListener(
        (v, i) -> {
          if (Build.VERSION.SDK_INT >= 30) {
            android.graphics.Insets b =
                i.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            int ime = i.getInsets(WindowInsets.Type.ime()).bottom;
            v.setPadding(
                left + b.left, top + b.top, right + b.right, bottom + Math.max(b.bottom, ime));
            if (keyboard != null) keyboard.changed(i.isVisible(WindowInsets.Type.ime()));
          } else
            v.setPadding(
                left + i.getSystemWindowInsetLeft(),
                top + i.getSystemWindowInsetTop(),
                right + i.getSystemWindowInsetRight(),
                bottom + i.getSystemWindowInsetBottom());
          return i;
        });
    target.requestApplyInsets();
  }

  public static TextView title(Context c, String label) {
    TextView t = text(c, label, 28, INK);
    t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
    return t;
  }
}
