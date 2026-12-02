package com.kindred.codlings;

import java.util.*;
import org.json.*;

/** Bounded daily life. Every effect and event marker is committed in the same world snapshot. */
public final class LifeSimulation {
  private LifeSimulation() {}

  public static int advance(List<JSONObject> all, long now) throws JSONException {
    long today = Math.max(0, now / CodlingLife.DAY);
    int changes = 0;
    for (JSONObject c : all) CodlingLife.initialize(c, now);
    List<JSONObject> active = new ArrayList<>();
    for (JSONObject c : all) if ("Biome".equals(c.optString("home"))) active.add(c);
    active.sort(Comparator.comparing(c -> c.optString("id")));
    for (long day = Math.max(0, today - 6); day <= today; day++) {
      Set<String> advanced = new HashSet<>();
      for (JSONObject c : active) {
        if (c.optLong("lastLifeDay", today) >= day) continue;
        Random rng = new Random((c.optString("id") + "|life|" + day).hashCode());
        JSONObject n = c.getJSONObject("needs");
        n.put("satiety", CodlingLife.clamp(n.optInt("satiety") - 8));
        n.put("attention", CodlingLife.clamp(n.optInt("attention") - 5));
        String activity;
        if (n.optInt("energy") < 35) {
          n.put("energy", CodlingLife.clamp(n.optInt("energy") + 28));
          activity = "Slept beneath the shelter to regain energy.";
          c.put("activity", "sleep");
        } else if (n.optInt("satiety") < 35) {
          n.put("satiety", CodlingLife.clamp(n.optInt("satiety") + 12));
          activity = "Foraged near the habitat garden because hunger was rising.";
          c.put("activity", "forage");
        } else if (CodlingLife.trait(c, "curiosity") + rng.nextInt(40) > 75) {
          n.put("energy", CodlingLife.clamp(n.optInt("energy") - 12));
          activity = "Explored a new corner of the biome, following a curious impulse.";
          c.put("activity", "explore");
        } else if (CodlingLife.trait(c, "sociability") > 55) {
          n.put("energy", CodlingLife.clamp(n.optInt("energy") - 5));
          activity = "Spent time near the meeting place, hoping for company.";
          c.put("activity", "social");
        } else {
          n.put("energy", CodlingLife.clamp(n.optInt("energy") + 8));
          activity = "Sat in a quiet spot to watch the world.";
          c.put("activity", "rest");
        }
        int mood =
            c.optInt("mood", 60)
                + rng.nextInt(9)
                - 4
                + (n.optInt("attention") >= 50 ? 2 : -2)
                + (c.optInt("care") > 0 ? 1 : 0);
        c.put("mood", CodlingLife.clamp(mood));
        CodlingLife.record(c, "life-" + day, "activity", activity, day * CodlingLife.DAY);
        if (rng.nextInt(4) == 0)
          CodlingLife.remember(c, "experience", activity, day * CodlingLife.DAY);
        if ("explore".equals(c.optString("activity")) && day % 3 == 0)
          c.getJSONObject("personality")
              .put("curiosity", CodlingLife.clamp(CodlingLife.trait(c, "curiosity") + 1));
        c.put("lastLifeDay", day);
        c.put("lastSocialDay", day);
        advanced.add(c.optString("id"));
        changes++;
      }
      for (int i = 0; i < active.size(); i++)
        for (int j = i + 1; j < active.size(); j++) {
          JSONObject a = active.get(i), b = active.get(j);
          if (!advanced.contains(a.optString("id")) || !advanced.contains(b.optString("id")))
            continue;
          meet(a, b, day);
          meet(b, a, day);
        }
      // Each individual chooses its strongest compatible tie; there is no player breeding command.
      for (JSONObject mother : active) {
        if (!advanced.contains(mother.optString("id"))
            || !"Female".equals(mother.optString("gender"))
            || mother.has("pendingBirth")
            || day - mother.optLong("lastBirthDay", -1000) < 14) continue;
        JSONObject best = null;
        int score = 0;
        for (JSONObject other : active) {
          if (!FamilyLife.eligible(all, mother, other)
              || day - other.optLong("lastBirthDay", -1000) < 14) continue;
          JSONObject r = mother.getJSONObject("relationships").optJSONObject(other.optString("id")),
              reciprocal =
                  other.getJSONObject("relationships").optJSONObject(mother.optString("id"));
          if (r == null
              || reciprocal == null
              || r.optInt("friendship") < 55
              || r.optInt("affection") < 40
              || reciprocal.optInt("affection") < 40) continue;
          int s = r.optInt("affection") + r.optInt("friendship") - r.optInt("rivalry");
          if (s > score) {
            best = other;
            score = s;
          }
        }
        if (best != null) {
          Random rng = new Random((mother.optString("id") + "|partnership|" + day).hashCode());
          int chance = Math.min(20, 3 + (mother.optInt("care") + best.optInt("care")) / 4);
          if (rng.nextInt(100) < chance) {
            FamilyLife.conceive(mother, best, day);
            changes++;
          }
        }
      }
      int births = FamilyLife.deliver(all, day);
      changes += births;
    }
    // A blocked birth can complete immediately after a Nursery transfer without replaying a day.
    changes += FamilyLife.deliver(all, today);
    return changes;
  }

  private static void meet(JSONObject a, JSONObject b, long day) throws JSONException {
    JSONObject links = a.getJSONObject("relationships");
    String id = b.getString("id");
    JSONObject r = links.optJSONObject(id);
    if (r == null)
      r =
          new JSONObject()
              .put("friendship", 20)
              .put("affection", 10)
              .put("rivalry", 0)
              .put("history", new JSONArray());
    if (r.optLong("lastDay", -1) >= day) return;
    int compatibility = FamilyLife.compatibility(a, b);
    Random rng = new Random((a.getString("id") + "|" + id + "|" + day).hashCode());
    int friendship =
        CodlingLife.clamp(r.optInt("friendship") + (compatibility >= 60 ? 4 : 1) + rng.nextInt(3));
    int affection =
        CodlingLife.clamp(
            r.optInt("affection") + (CodlingLife.trait(a, "affection") >= 40 ? 3 : 1));
    int rivalry =
        CodlingLife.clamp(
            r.optInt("rivalry") + (compatibility < 60 ? 3 : -1) + (a.optInt("mood") < 30 ? 2 : 0));
    r.put("friendship", friendship)
        .put("affection", affection)
        .put("rivalry", rivalry)
        .put("compatibility", compatibility)
        .put("lastDay", day);
    String event =
        rivalry > 40
            ? "Disagreed with " + b.optString("name") + ", then found some space."
            : "Shared "
                + (CodlingLife.trait(a, "curiosity") > 60 ? "a discovery" : "a peaceful moment")
                + " with "
                + b.optString("name")
                + ".";
    JSONArray history = r.getJSONArray("history"), trim = new JSONArray();
    for (int i = Math.max(0, history.length() - 19); i < history.length(); i++)
      trim.put(history.get(i));
    trim.put(new JSONObject().put("day", day).put("text", event));
    r.put("history", trim);
    links.put(id, r);
    CodlingLife.record(a, "social-" + id + "-" + day, "relationship", event, day * CodlingLife.DAY);
    if (friendship >= 50)
      a.getJSONObject("needs")
          .put("attention", CodlingLife.clamp(a.getJSONObject("needs").optInt("attention") + 5));
  }
}
