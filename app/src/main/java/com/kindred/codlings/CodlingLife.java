package com.kindred.codlings;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import org.json.*;

/** Persistent individual traits and experiences. All changes belong to a detached transaction. */
public final class CodlingLife {
  public static final long DAY = 86_400_000L;
  public static final String[] TRAITS = {
    "curiosity", "sociability", "affection", "independence", "boldness", "sensitivity"
  };
  public static final String[] TOPICS = {
    "music",
    "stories",
    "nature",
    "technology",
    "pizza",
    "fruit",
    "adventure",
    "art",
    "animals",
    "quiet",
    "spicy food",
    "stars"
  };

  private CodlingLife() {}

  public static int dna(JSONObject c, int index, int max) {
    String genome = c.optString("genome");
    if (!genome.matches("[a-fA-F0-9]{64}")) genome = digest(genome + "|legacy-traits");
    return Genome.trait(genome, index % 32, max);
  }

  public static String digest(String input) {
    try {
      byte[] bytes =
          MessageDigest.getInstance("SHA-256").digest(input.getBytes(StandardCharsets.UTF_8));
      StringBuilder out = new StringBuilder();
      for (byte b : bytes) out.append(String.format(Locale.US, "%02x", b & 255));
      return out.toString();
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  public static String digestBytes(byte[] input) {
    try {
      byte[] bytes = MessageDigest.getInstance("SHA-256").digest(input);
      StringBuilder out = new StringBuilder();
      for (byte b : bytes) out.append(String.format(Locale.US, "%02x", b & 255));
      return out.toString();
    } catch (Exception e) { throw new IllegalStateException(e); }
  }

  public static void initialize(JSONObject c, long now) throws JSONException {
    for (String key :
        new String[] {"personality", "needs", "preferences", "relationships", "position"})
      if (c.has(key) && c.optJSONObject(key) == null)
        throw new JSONException("Invalid " + key + " data");
    for (String key :
        new String[] {"parents", "memories", "journal", "evolutions", "interests", "conversation"})
      if (c.has(key) && c.optJSONArray(key) == null)
        throw new JSONException("Invalid " + key + " data");
    if (!c.has("personality")) {
      JSONObject p = new JSONObject();
      for (int i = 0; i < TRAITS.length; i++) p.put(TRAITS[i], 20 + dna(c, 16 + i, 71));
      c.put("personality", p);
    }
    if (!c.has("needs"))
      c.put("needs", new JSONObject().put("energy", 70).put("satiety", 70).put("attention", 60));
    if (!c.has("preferences")) c.put("preferences", new JSONObject());
    if (!c.has("relationships")) c.put("relationships", new JSONObject());
    if (!c.has("parents")) c.put("parents", new JSONArray());
    if (!c.has("memories")) c.put("memories", new JSONArray());
    if (!c.has("journal")) c.put("journal", new JSONArray());
    if (!c.has("evolutions")) c.put("evolutions", new JSONArray());
    if (!c.has("bornDay")) c.put("bornDay", now / DAY);
    if (!c.has("lastLifeDay")) c.put("lastLifeDay", c.optLong("lastSocialDay", now / DAY));
    if (!c.has("mood")) c.put("mood", 60);
    if (!c.has("name"))
      c.put(
          "name",
          "Codling-" + c.optString("id").substring(0, Math.min(4, c.optString("id").length())));
    if (!c.has("interests")) {
      JSONArray interests = new JSONArray();
      int a = dna(c, 22, TOPICS.length),
          b = (a + 1 + dna(c, 23, TOPICS.length - 1)) % TOPICS.length;
      interests.put(TOPICS[a]).put(TOPICS[b]);
      c.put("interests", interests);
    }
    if (!c.has("position"))
      c.put(
          "position",
          new JSONObject()
              .put("x", (dna(c, 24, 101) - 50) / 30.0)
              .put("z", (dna(c, 25, 101) - 50) / 30.0)
              .put("yaw", dna(c, 26, 360))
              .put("at", now));
  }

  public static int trait(JSONObject c, String name) {
    JSONObject p = c.optJSONObject("personality");
    return p == null ? 50 : p.optInt(name, 50);
  }

  public static int clamp(int value) {
    return Math.max(0, Math.min(100, value));
  }

  public static String temperament(JSONObject c) {
    return trait(c, "boldness") > 65
        ? "adventurous"
        : trait(c, "sensitivity") > 65
            ? "sensitive"
            : trait(c, "independence") > 65
                ? "independent"
                : trait(c, "sociability") > 60 ? "outgoing" : "thoughtful";
  }

  public static void record(JSONObject c, String eventId, String type, String text, long now)
      throws JSONException {
    JSONArray journal = c.optJSONArray("journal");
    if (journal == null) journal = new JSONArray();
    for (int i = 0; i < journal.length(); i++)
      if (eventId.equals(journal.getJSONObject(i).optString("id"))) return;
    JSONArray trimmed = new JSONArray();
    for (int i = Math.max(0, journal.length() - 119); i < journal.length(); i++)
      trimmed.put(journal.get(i));
    trimmed.put(
        new JSONObject().put("id", eventId).put("type", type).put("text", text).put("at", now));
    c.put("journal", trimmed);
    c.put("lastSocialEvent", text);
  }

  public static void remember(JSONObject c, String type, String text, long now)
      throws JSONException {
    JSONArray memories = c.optJSONArray("memories");
    if (memories == null) memories = new JSONArray();
    JSONArray trimmed = new JSONArray();
    for (int i = Math.max(0, memories.length() - 79); i < memories.length(); i++)
      trimmed.put(memories.get(i));
    trimmed.put(new JSONObject().put("type", type).put("text", text).put("at", now));
    c.put("memories", trimmed);
  }

  public static String care(JSONObject c, String action, long now) throws JSONException {
    initialize(c, now);
    CompanionBond.share(c, action, now);
    JSONObject needs = c.getJSONObject("needs");
    String text;
    if ("Feed".equals(action)) {
      needs.put("satiety", clamp(needs.optInt("satiety") + 25));
      text = "Enjoyed a meal and felt less hungry.";
    } else if ("Rest".equals(action)) {
      needs.put("energy", clamp(needs.optInt("energy") + 25));
      text = "Settled down for a restorative rest.";
    } else {
      needs.put("attention", clamp(needs.optInt("attention") + 25));
      text =
          trait(c, "affection") > 55
              ? "Leaned into your attention and felt closer to you."
              : "Appreciated your company, then explored independently.";
    }
    c.put("care", c.optInt("care") + 1);
    c.put("mood", clamp(c.optInt("mood", 60) + 6));
    if ("Attention".equals(action) && c.optInt("care") % 3 == 0)
      c.getJSONObject("personality").put("affection", clamp(trait(c, "affection") + 1));
    c.put("reactionUntil", now + 10_000);
    c.put("reaction", "happy");
    record(c, UUID.randomUUID().toString(), "care", text, now);
    remember(c, "care", action + ": " + text, now);
    evolve(c, now);
    return text;
  }

  public static void evolve(JSONObject c, long now) throws JSONException {
    int stage = c.optInt("stage"), care = c.optInt("care");
    int next = stage;
    if (stage == 0 && "Biome".equals(c.optString("home"))) next = 1;
    else if (stage == 1 && care >= 8) next = 2;
    else if (stage == 2
        && care >= 24
        && c.optJSONArray("memories") != null
        && c.optJSONArray("memories").length() >= 8) next = 3;
    if (next != stage) {
      c.put("stage", next);
      JSONArray history = c.optJSONArray("evolutions");
      if (history == null) history = new JSONArray();
      history.put(
          new JSONObject()
              .put("stage", next)
              .put("at", now)
              .put("care", care)
              .put("path", growthPath(c)));
      c.put("evolutions", history);
      record(
          c,
          "evolution-" + next,
          "evolution",
          "Evolved to " + stageName(next) + " through " + growthPath(c) + ".",
          now);
    }
  }

  public static String growthPath(JSONObject c) {
    JSONObject needs = c.optJSONObject("needs");
    return trait(c, "curiosity") >= trait(c, "affection")
        ? "discovery and experience"
        : needs != null && needs.optInt("attention") > 70
            ? "trust and companionship"
            : "patient care";
  }

  public static String stageName(int stage) {
    return new String[] {"Newborn", "Awakened", "Flourishing", "Ascendant"}
        [Math.max(0, Math.min(3, stage))];
  }

  public static int preference(JSONObject c, String topic) {
    String normalized = topic.trim().toLowerCase(Locale.ROOT);
    JSONObject prefs = c.optJSONObject("preferences");
    JSONObject learned = prefs == null ? null : prefs.optJSONObject(normalized);
    if (learned != null) return learned.optInt("score");
    String h = digest(c.optString("genome") + "|preference|" + normalized);
    return Integer.parseInt(h.substring(0, 4), 16) % 101 - 50;
  }

  public static String offer(JSONObject c, String topic, long now) throws JSONException {
    initialize(c, now);
    topic = topic.trim().toLowerCase(Locale.ROOT);
    if (topic.isEmpty() || topic.length() > 80)
      throw new IllegalArgumentException("Describe the offering in 1–80 characters.");
    int score = preference(c, topic);
    JSONObject prefs = c.getJSONObject("preferences");
    JSONObject p = prefs.optJSONObject(topic);
    if (p == null) p = new JSONObject();
    CompanionBond.share(c, "Offering", now);
    int times = p.optInt("times") + 1;
    int updated =
        Math.max(-50, Math.min(50, score + (trait(c, "curiosity") > 65 && score < 15 ? 2 : 0)));
    p.put("score", updated).put("times", times);
    prefs.put(topic, p);
    c.put("care", c.optInt("care") + 1);
    c.put("companionPoints", c.optInt("companionPoints") + (score > 10 ? 3 : 1));
    c.put("mood", clamp(c.optInt("mood", 60) + (score > 10 ? 7 : score < -10 ? -2 : 2)));
    String response =
        score > 10
            ? "I like " + topic + ". I would enjoy seeing it again."
            : score < -10
                ? "I don't enjoy " + topic + " much. I'd like to try something different."
                : "I'm curious about " + topic + ". I'll remember trying it.";
    c.put("reaction", score > 10 ? "happy" : score < -10 ? "unsure" : "curious");
    c.put("reactionUntil", now + 12_000);
    c.put(
        "lastOffering",
        new JSONObject()
            .put("at", now)
            .put("recipient", c.optString("id"))
            .put("description", topic)
            .put("descriptionSource", "user-confirmed")
            .put("recognitionConfidence", JSONObject.NULL)
            .put("reaction", response));
    remember(c, "offering", response, now);
    record(
        c,
        UUID.randomUUID().toString(),
        "offering",
        "Photo offering (you described it as " + topic + "): " + response,
        now);
    evolve(c, now);
    return response;
  }
}
