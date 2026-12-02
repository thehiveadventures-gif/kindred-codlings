package com.kindred.codlings;

import java.util.*;
import org.json.*;

/** World invariants shared by activity, overlay and wallpaper. */
public final class WorldState {
  private WorldState() {}

  public static void normalize(List<JSONObject> all, String legacyPrimary, long now)
      throws JSONException {
    JSONObject primary = null;
    for (JSONObject c : all) {
      CodlingLife.initialize(c, now);
      if (primary == null && c.optBoolean("primary")) primary = c;
    }
    if (primary == null) primary = FamilyLife.find(all, legacyPrimary);
    if (primary == null && !all.isEmpty()) primary = all.get(0);
    for (JSONObject c : all) c.put("primary", c == primary);
    validate(all);
  }

  public static void validate(List<JSONObject> all) throws JSONException {
    Set<String> ids = new HashSet<>();
    int primaries = 0;
    for (JSONObject c : all) {
      String id = c.optString("id");
      if (id.isEmpty() || !ids.add(id)) throw new JSONException("Missing or duplicate identity");
      if (!c.optString("genome").matches("[0-9a-fA-F]{64}"))
        throw new JSONException("Invalid genome");
      if (!Arrays.asList("Male", "Female").contains(c.optString("gender")))
        throw new JSONException("Invalid gender");
      if (c.optInt("stage") < 0 || c.optInt("stage") > 3 || c.optInt("care") < 0)
        throw new JSONException("Invalid growth data");
      JSONObject relationships = c.optJSONObject("relationships");
      if (relationships != null) {
        Iterator<String> keys = relationships.keys();
        while (keys.hasNext()) {
          String other = keys.next();
          JSONObject r = relationships.optJSONObject(other);
          if (r == null) throw new JSONException("Invalid relationship");
          if (r.has("history") && r.optJSONArray("history") == null)
            throw new JSONException("Invalid relationship history");
        }
      }
      String home = c.optString("home");
      if (!Arrays.asList("Nursery", "Biome", "Sanctuary").contains(home))
        throw new JSONException("Unknown habitat");
      if (c.optBoolean("primary")) primaries++;
    }
    if (!all.isEmpty() && primaries != 1)
      throw new JSONException("Exactly one Primary is required");
    if (HabitatPolicy.count(all, "Nursery") > 4 || HabitatPolicy.count(all, "Biome") > 4)
      throw new JSONException("Habitat capacity exceeded");
  }

  public static JSONObject primary(List<JSONObject> all) {
    for (JSONObject c : all) if (c.optBoolean("primary")) return c;
    return all.isEmpty() ? null : all.get(0);
  }

  public static void selectPrimary(List<JSONObject> all, String id) throws JSONException {
    if (FamilyLife.find(all, id) == null) throw new IllegalArgumentException("Unknown Codling");
    for (JSONObject c : all) c.put("primary", id.equals(c.optString("id")));
  }

  public static JSONObject genesis(
      List<JSONObject> all, List<String> codes, String genre, String gender, long now)
      throws JSONException {
    if (HabitatPolicy.count(all, "Nursery") >= 4)
      throw new IllegalArgumentException("Nursery full. Move a resident to a biome or Sanctuary.");
    if (!Arrays.asList("Female", "Male").contains(gender))
      throw new IllegalArgumentException("Select Female or Male.");
    for (String code : codes)
      if (!Genome.valid(code)) throw new IllegalArgumentException("Invalid barcode checksum.");
    if (codes.isEmpty()) throw new IllegalArgumentException("Add at least one barcode.");
    String genome = Genome.hash(codes, genre, gender);
    String[] names = {
      "Nyx", "Kiro", "Mora", "Vexa", "Astra", "Rook", "Zuri", "Thorn", "Ember", "Nox", "Echo",
      "Vesper"
    };
    JSONObject c =
        new JSONObject()
            .put("id", UUID.randomUUID().toString())
            .put("barcode", String.join(",", new TreeSet<>(codes)))
            .put("genome", genome)
            .put("genre", genre)
            .put("gender", gender)
            .put(
                "name",
                names[Genome.trait(genome, 0, names.length)]
                    + "-"
                    + genome.substring(0, 4).toUpperCase(Locale.ROOT))
            .put("home", "Nursery")
            .put("care", 0)
            .put("stage", 0)
            .put("primary", all.isEmpty());
    CodlingLife.initialize(c, now);
    CodlingLife.record(c, "genesis", "genesis", "Awakened from your barcode DNA.", now);
    all.add(c);
    return c;
  }

  public static void transfer(List<JSONObject> all, String id, String home, long now)
      throws JSONException {
    JSONObject c = FamilyLife.find(all, id);
    if (c == null) throw new IllegalArgumentException("Unknown Codling");
    if (!HabitatPolicy.canMove(all, c, home))
      throw new IllegalArgumentException("That habitat is full or unavailable.");
    String from = c.optString("home");
    if (from.equals(home)) return;
    c.put("home", home);
    if ("Biome".equals(home))
      c.put("lastLifeDay", Math.max(c.optLong("lastLifeDay", 0), now / CodlingLife.DAY));
    CodlingLife.evolve(c, now);
    CodlingLife.record(
        c,
        UUID.randomUUID().toString(),
        "transfer",
        "Moved from " + from + " to " + home + ".",
        now);
    FamilyLife.deliver(all, now / CodlingLife.DAY);
  }
}
