package com.kindred.codlings;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.*;
import java.util.*;

/**
 * Only explicitly enabled, accessible visible text; no screenshots, gestures or password fields.
 */
public final class ScreenObservationService extends AccessibilityService {
  private long last;

  @Override
  public void onAccessibilityEvent(AccessibilityEvent event) {
    if (event == null
        || !CompanionOverlayService.running
        || !getSharedPreferences("settings", MODE_PRIVATE).getBoolean("screenAwareness", false)) {
      ScreenObservation.current = "";
      return;
    }
    long now = System.currentTimeMillis();
    if (now - last < 2500 || event.isPassword()) return;
    last = now;
    CharSequence packageName = event.getPackageName();
    if (packageName == null || getPackageName().contentEquals(packageName)) return;
    AccessibilityNodeInfo root = getRootInActiveWindow();
    if (root == null) return;
    StringBuilder result = new StringBuilder();
    ArrayDeque<AccessibilityNodeInfo> nodes = new ArrayDeque<>();
    nodes.add(root);
    int count = 0;
    while (!nodes.isEmpty() && count++ < 100 && result.length() < 500) {
      AccessibilityNodeInfo node = nodes.remove();
      if (node.isPassword() || !node.isVisibleToUser()) continue;
      CharSequence text = node.getText();
      if (text == null) text = node.getContentDescription();
      if (text != null && !text.toString().trim().isEmpty()) {
        String value = text.toString().trim();
        result.append(value, 0, Math.min(value.length(), 500 - result.length())).append(' ');
      }
      for (int i = 0; i < Math.min(node.getChildCount(), 20); i++) {
        AccessibilityNodeInfo child = node.getChild(i);
        if (child != null) nodes.add(child);
      }
    }
    ScreenObservation.current = result.toString().trim();
    ScreenObservation.at = now;
  }

  @Override
  public void onInterrupt() {
    ScreenObservation.current = "";
  }

  @Override
  public void onDestroy() {
    ScreenObservation.current = "";
    super.onDestroy();
  }
}
