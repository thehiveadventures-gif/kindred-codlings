package com.kindred.codlings;

/** Volatile, short-lived observation. Never written into the world save. */
public final class ScreenObservation {
  private ScreenObservation() {}

  public static volatile String current = "";
  public static volatile long at;

  public static String recent() {
    if (System.currentTimeMillis() - at > 60_000) {
      current = "";
      return "";
    }
    return current;
  }
}
