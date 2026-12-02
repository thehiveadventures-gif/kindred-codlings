package com.kindred.codlings;

import java.nio.charset.StandardCharsets;
import java.util.*;
import org.json.*;

/** Pair compatibility, bounded ancestry, deterministic inheritance and durable pending births. */
public final class FamilyLife {
  private FamilyLife() {}

  public static JSONObject find(List<JSONObject> all, String id) {
    for (JSONObject c : all) if (id.equals(c.optString("id"))) return c;
    return null;
  }

  private static Set<String> ancestry(List<JSONObject> all, JSONObject c) {
    Set<String> result = new HashSet<>();
    ArrayDeque<String> queue = new ArrayDeque<>();
    queue.add(c.optString("id"));
    while (!queue.isEmpty() && result.size() < 4096) {
      String id = queue.remove();
      if (!result.add(id)) continue;
      JSONObject member = find(all, id);
      JSONArray p = member == null ? null : member.optJSONArray("parents");
      if (p != null)
        for (int i = 0; i < p.length(); i++) {
          String parent = p.optString(i);
          if (!parent.isEmpty()) queue.add(parent);
        }
    }
    return result;
  }

  public static boolean related(List<JSONObject> all, JSONObject a, JSONObject b) {
    Set<String> x = ancestry(all, a), y = ancestry(all, b);
    for (String id : x) if (y.contains(id)) return true;
    return false;
  }

  public static int compatibility(JSONObject a, JSONObject b) {
    int differences = 0;
    for (String name : CodlingLife.TRAITS)
      differences += Math.abs(CodlingLife.trait(a, name) - CodlingLife.trait(b, name));
    return CodlingLife.clamp(100 - differences / 6);
  }

  public static boolean eligible(List<JSONObject> all, JSONObject a, JSONObject b) {
    return a != b
        && !a.optString("id").equals(b.optString("id"))
        && a.optInt("stage") >= 1
        && b.optInt("stage") >= 1
        && "Biome".equals(a.optString("home"))
        && "Biome".equals(b.optString("home"))
        && (("Female".equals(a.optString("gender")) && "Male".equals(b.optString("gender")))
            || ("Male".equals(a.optString("gender")) && "Female".equals(b.optString("gender"))))
        && !related(all, a, b)
        && compatibility(a, b) >= 40;
  }

  public static String inherit(String a, String b, String eventId) {
    Random rng = new Random(CodlingLife.digest(eventId).hashCode());
    StringBuilder result = new StringBuilder();
    for (int i = 0; i < 32; i++) {
      int x = Integer.parseInt(a.substring(i * 2, i * 2 + 2), 16),
          y = Integer.parseInt(b.substring(i * 2, i * 2 + 2), 16);
      int mask = rng.nextInt(256);
      int value = (x & mask) | (y & (~mask & 255));
      if (rng.nextInt(16) == 0) value ^= 1 << rng.nextInt(8);
      result.append(String.format(Locale.ROOT, "%02x", value));
    }
    return result.toString();
  }

  public static void conceive(JSONObject mother, JSONObject father, long day) throws JSONException {
    if (mother.has("pendingBirth")) return;
    String eventId =
        "birth-"
            + CodlingLife.digest(mother.optString("id") + "|" + father.optString("id") + "|" + day)
                .substring(0, 32);
    JSONObject pending =
        new JSONObject()
            .put("id", eventId)
            .put("father", father.getString("id"))
            .put("dueDay", day + 2)
            .put("genome", inherit(mother.getString("genome"), father.getString("genome"), eventId))
            .put("gender", Math.floorMod(eventId.hashCode(), 2) == 0 ? "Female" : "Male")
            .put("genre", mother.optString("genre", "Fantasy"));
    mother.put("pendingBirth", pending);
    CodlingLife.record(
        mother,
        "expect-" + eventId,
        "family",
        "A partnership with " + father.optString("name") + " is expecting a newborn.",
        day * CodlingLife.DAY);
    CodlingLife.record(
        father,
        "expect-" + eventId,
        "family",
        "A partnership with " + mother.optString("name") + " is expecting a newborn.",
        day * CodlingLife.DAY);
  }

  public static int deliver(List<JSONObject> all, long day) throws JSONException {
    int births = 0;
    List<JSONObject> parents = new ArrayList<>(all);
    for (JSONObject mother : parents) {
      JSONObject pending = mother.optJSONObject("pendingBirth");
      if (pending == null || pending.optLong("dueDay") > day) continue;
      String eventId = pending.getString("id"),
          childId = UUID.nameUUIDFromBytes(eventId.getBytes(StandardCharsets.UTF_8)).toString();
      if (find(all, childId) != null) {
        mother.remove("pendingBirth");
        continue;
      }
      if (HabitatPolicy.count(all, "Nursery") >= 4) {
        if (!pending.optBoolean("blocked")) {
          pending.put("blocked", true);
          CodlingLife.record(
              mother,
              "blocked-" + eventId,
              "family",
              "Nursery full. The pending birth is safely waiting for a free place.",
              day * CodlingLife.DAY);
        }
        continue;
      }
      JSONObject father = find(all, pending.optString("father"));
      JSONObject child =
          new JSONObject()
              .put("id", childId)
              .put("genome", pending.getString("genome"))
              .put(
                  "name",
                  "Nova-" + pending.getString("genome").substring(0, 4).toUpperCase(Locale.ROOT))
              .put("genre", pending.getString("genre"))
              .put("gender", pending.getString("gender"))
              .put("home", "Nursery")
              .put("stage", 0)
              .put("care", 0)
              .put(
                  "parents",
                  new JSONArray().put(mother.getString("id")).put(pending.getString("father")))
              .put("birthEvent", eventId);
      CodlingLife.initialize(child, day * CodlingLife.DAY);
      if (father != null) {
        JSONObject traits = child.getJSONObject("personality");
        for (String name : CodlingLife.TRAITS) {
          int variance =
              CodlingLife.dna(child, Arrays.asList(CodlingLife.TRAITS).indexOf(name) + 5, 17) - 8;
          traits.put(
              name,
              CodlingLife.clamp(
                  (CodlingLife.trait(mother, name) + CodlingLife.trait(father, name)) / 2
                      + variance));
        }
      }
      all.add(child);
      births++;
      mother.remove("pendingBirth");
      mother.put("lastBirthDay", day);
      String text = "Welcomed " + child.getString("name") + " to the Nursery.";
      CodlingLife.record(mother, eventId, "birth", text, day * CodlingLife.DAY);
      CodlingLife.remember(mother, "family", text, day * CodlingLife.DAY);
      if (father != null) {
        father.put("lastBirthDay", day);
        CodlingLife.record(father, eventId, "birth", text, day * CodlingLife.DAY);
        CodlingLife.remember(father, "family", text, day * CodlingLife.DAY);
      }
      CodlingLife.record(
          child,
          eventId,
          "birth",
          "Born from "
              + mother.optString("name")
              + " and "
              + (father == null ? "a remembered parent" : father.optString("name"))
              + ".",
          day * CodlingLife.DAY);
    }
    return births;
  }
}
