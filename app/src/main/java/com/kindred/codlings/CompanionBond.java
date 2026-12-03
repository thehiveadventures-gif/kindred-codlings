package com.kindred.codlings;

import org.json.*;

/** An individual's relationship with the player, independent of Codling-to-Codling partnerships. */
public final class CompanionBond {
  private CompanionBond() {}
  public static int trust(JSONObject c) {
    JSONObject bond = c.optJSONObject("playerBond");
    if (bond != null) return CodlingLife.clamp(bond.optInt("trust"));
    JSONArray turns = c.optJSONArray("conversation");
    return Math.min(80, c.optInt("care") * 2 + c.optInt("companionPoints") + (turns == null ? 0 : turns.length()));
  }
  public static String description(JSONObject c) {
    int value = trust(c);
    return value < 15 ? "Getting to know you" : value < 35 ? "Growing familiar" : value < 65 ? "Learning to trust you" : value < 90 ? "A trusted companion" : "A deep companionship";
  }
  public static void share(JSONObject c, String event, long now) throws JSONException {
    JSONObject bond = c.optJSONObject("playerBond");
    if (bond == null) bond = new JSONObject().put("trust",trust(c)).put("moments",0);
    int gain = "Attention".equals(event) || "Offering".equals(event) ? 3 : "Rest".equals(event) ? 1 : 2;
    bond.put("trust",CodlingLife.clamp(bond.optInt("trust") + gain)).put("moments",bond.optInt("moments") + 1)
        .put("lastMoment",event).put("lastAt",now);
    c.put("playerBond",bond);
  }
}
