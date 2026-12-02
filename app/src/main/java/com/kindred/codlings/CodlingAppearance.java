package com.kindred.codlings;

import org.json.JSONObject;

/** Reconstructs the same anatomy from a saved genome, genre and stage. */
public final class CodlingAppearance {
  public final int body, horns, eyes, pattern;
  public final boolean wings, tail, robot;
  public final float height, width, head, limb, scale;
  public final float[] skin, accent, dark;

  public CodlingAppearance(JSONObject c) {
    body = CodlingLife.dna(c, 13, 5);
    horns = CodlingLife.dna(c, 5, 4);
    eyes = 1 + CodlingLife.dna(c, 7, 3);
    pattern = CodlingLife.dna(c, 14, 4);
    String genre = c.optString("genre");
    wings = genre.equals("Angelic") || genre.equals("Demonic") || CodlingLife.dna(c, 15, 5) == 0;
    tail = body == 2 || body == 1 || CodlingLife.dna(c, 9, 2) == 1;
    robot = genre.equals("Robotic") || genre.equals("Sci-Fi") || body == 4;
    height = .95f + CodlingLife.dna(c, 4, 51) / 100f;
    width = .24f + CodlingLife.dna(c, 3, 22) / 100f;
    head = .21f + CodlingLife.dna(c, 10, 14) / 100f;
    limb = .35f + CodlingLife.dna(c, 11, 19) / 100f;
    scale = new float[] {.70f, .93f, 1.08f, 1.23f}[Math.min(3, Math.max(0, c.optInt("stage")))];
    skin =
        hsv(
            CodlingLife.dna(c, 1, 360),
            .28f + CodlingLife.dna(c, 2, 40) / 100f,
            .65f + CodlingLife.dna(c, 6, 22) / 100f);
    accent = hsv((CodlingLife.dna(c, 1, 360) + 55 + CodlingLife.dna(c, 27, 80)) % 360, .55f, .95f);
    dark = new float[] {skin[0] * .42f, skin[1] * .42f, skin[2] * .42f, 1};
  }

  public static float[] hsv(float hue, float saturation, float value) {
    float c = value * saturation, h = hue / 60f, x = c * (1 - Math.abs(h % 2 - 1)), m = value - c;
    float r = 0, g = 0, b = 0;
    if (h < 1) {
      r = c;
      g = x;
    } else if (h < 2) {
      r = x;
      g = c;
    } else if (h < 3) {
      g = c;
      b = x;
    } else if (h < 4) {
      g = x;
      b = c;
    } else if (h < 5) {
      r = x;
      b = c;
    } else {
      r = c;
      b = x;
    }
    return new float[] {r + m, g + m, b + m, 1};
  }
}
