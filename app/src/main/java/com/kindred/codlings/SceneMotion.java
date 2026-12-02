package com.kindred.codlings;

import java.util.*;
import org.json.JSONObject;

/** Deterministic spatial motion, independent of frame rate; no mutable UI state or GL APIs. */
public final class SceneMotion {
  public static final class Pose {
    public float x, z, yaw, speed;
    public String action;
  }

  private SceneMotion() {}

  public static Pose nest(int place, JSONObject resident) {
    if (place < 0 || place >= 4) throw new IllegalArgumentException("Four Nursery places");
    Pose pose = new Pose();
    pose.x = place % 2 == 0 ? -1.25f : 1.25f;
    pose.z = place < 2 ? -.95f : 1.10f;
    pose.yaw = place % 2 == 0 ? 10 : -10;
    JSONObject needs = resident == null ? null : resident.optJSONObject("needs");
    pose.action = needs != null && needs.optInt("energy", 70) < 30 ? "sleep" : "idle";
    return pose;
  }

  private static float[] goal(JSONObject c, long segment) {
    String id = c.optString("id");
    Random r = new Random((id + "|goal|" + segment).hashCode());
    JSONObject needs = c.optJSONObject("needs");
    int mode = Math.floorMod(segment + id.hashCode(), 4);
    if (needs != null && needs.optInt("satiety", 70) < 40)
      return new float[] {-2.1f + (r.nextFloat() - .5f) * .35f, 1.6f + (r.nextFloat() - .5f) * .3f};
    if (mode == 0 && needs != null && needs.optInt("energy", 70) < 55)
      return new float[] {-1.85f + (r.nextFloat() - .5f) * .4f, -1.55f};
    if (mode == 2 && CodlingLife.trait(c, "sociability") > 60)
      return new float[] {(r.nextFloat() - .5f) * 1.4f, (r.nextFloat() - .5f) * 1.2f};
    return new float[] {(r.nextFloat() - .5f) * 5.4f, (r.nextFloat() - .5f) * 4.2f};
  }

  public static Pose sample(JSONObject c, long now) {
    Pose p = new Pose();
    long t = Math.max(0, now), segment = t / 30_000;
    float progress = Math.min(1, (t % 30_000) / 16_000f);
    String id = c.optString("id");
    float[] from = goal(c, segment - 1), to = goal(c, segment);
    JSONObject needs = c.optJSONObject("needs");
    boolean sleep = needs != null && needs.optInt("energy", 70) < 30;
    p.action =
        sleep
            ? "sleep"
            : progress >= 1
                ? (Math.floorMod(segment + id.hashCode(), 3) == 0 ? "sit" : "idle")
                : "walk";
    if (!sleep && progress >= 1 && needs != null && needs.optInt("satiety", 70) < 40)
      p.action = "forage";
    if (sleep) {
      JSONObject saved = c.optJSONObject("position");
      p.x = saved == null ? from[0] : (float) saved.optDouble("x", from[0]);
      p.z = saved == null ? from[1] : (float) saved.optDouble("z", from[1]);
    } else {
      float smooth = progress * progress * (3 - 2 * progress);
      p.x = from[0] + (to[0] - from[0]) * smooth;
      p.z = from[1] + (to[1] - from[1]) * smooth;
    }
    p.yaw = (float) Math.toDegrees(Math.atan2(to[0] - from[0], to[1] - from[1]));
    p.speed = "walk".equals(p.action) ? 1 : 0;
    return p;
  }

  public static List<Pose> shared(List<JSONObject> all, long now) {
    List<Pose> poses = new ArrayList<>();
    for (JSONObject c : all) poses.add(sample(c, now));
    // Comfortable neighbors turn toward one another and exchange a gesture while resting nearby.
    for (int i = 0; i < poses.size(); i++)
      for (int j = i + 1; j < poses.size(); j++) {
        Pose a = poses.get(i), b = poses.get(j);
        JSONObject links = all.get(i).optJSONObject("relationships");
        JSONObject bond = links == null ? null : links.optJSONObject(all.get(j).optString("id"));
        if (bond != null
            && bond.optInt("friendship") >= 35
            && a.speed == 0
            && b.speed == 0
            && Math.hypot(a.x - b.x, a.z - b.z) < 2.6
            && !"sleep".equals(a.action)
            && !"sleep".equals(b.action)) {
          a.yaw = (float) Math.toDegrees(Math.atan2(b.x - a.x, b.z - a.z));
          b.yaw = a.yaw + 180;
          a.action = "social";
          b.action = "social";
        }
      }
    for (int iteration = 0; iteration < 4; iteration++)
      for (int i = 0; i < poses.size(); i++)
        for (int j = i + 1; j < poses.size(); j++) {
          Pose a = poses.get(i), b = poses.get(j);
          float dx = b.x - a.x, dz = b.z - a.z, dist = (float) Math.sqrt(dx * dx + dz * dz);
          if (dist < 1.05f) {
            float push = (1.05f - dist) * .5f + .005f;
            if (dist < .001f) {
              dx = 1;
              dz = 0;
              dist = 1;
            }
            float ux = dx / dist, uz = dz / dist;
            a.x -= ux * push;
            a.z -= uz * push;
            b.x += ux * push;
            b.z += uz * push;
          }
        }
    for (Pose p : poses) {
      p.x = Math.max(-3.1f, Math.min(3.1f, p.x));
      p.z = Math.max(-2.5f, Math.min(2.5f, p.z));
    }
    return poses;
  }
}
