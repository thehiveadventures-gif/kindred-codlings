package com.kindred.codlings;

import java.util.*;
import org.json.*;

/** Honest local personality dialogue, not a language model. */
public final class OfflineConversation {
  private OfflineConversation() {}

  public static String reply(JSONObject c, String input, long now) throws JSONException {
    return reply(c, input, now, "");
  }

  public static String reply(JSONObject c, String input, long now, String screen)
      throws JSONException {
    String text = input.trim(), lower = text.toLowerCase(Locale.ROOT);
    CodlingLife.initialize(c, now);
    if (text.isEmpty()) throw new IllegalArgumentException("Say or type something first.");
    if (text.length() > 2000)
      throw new IllegalArgumentException("Please keep each message under 2,000 characters.");
    String name = c.optString("name"), answer;
    if (lower.startsWith("remember ")) {
      String memory = text.substring(9).trim();
      CodlingLife.remember(c, "conversation", memory, now);
      answer = "I'll keep this in my memories: " + memory;
    } else if (lower.contains("who are you") || lower.contains("your name"))
      answer =
          "I'm "
              + name
              + ", your "
              + c.optString("genre")
              + " Codling. I'm feeling "
              + (c.optInt("mood", 60) > 65 ? "content" : "thoughtful")
              + " today.";
    else if (lower.contains("memory") || lower.contains("remember")) {
      JSONArray memories = c.getJSONArray("memories");
      String remembered = "";
      for (int i = memories.length() - 1; i >= 0; i--) {
        JSONObject m = memories.getJSONObject(i);
        if (!"conversation-turn".equals(m.optString("type"))) {
          remembered = m.optString("text");
          break;
        }
      }
      answer =
          remembered.isEmpty()
              ? "We're just beginning to make memories. You can say 'remember' followed by"
                    + " something you'd like me to keep."
              : "One memory I keep returning to: " + remembered;
    } else if (lower.contains("hungry")
        || lower.contains("need")
        || lower.contains("how are")
        || lower.contains("feeling")) {
      JSONObject needs = c.getJSONObject("needs");
      answer =
          needs.optInt("satiety") < 45
              ? "I'm getting hungry. Could you offer me a meal from my profile?"
              : needs.optInt("energy") < 40
                  ? "I could use a quiet rest. A little time to recover would feel good."
                  : needs.optInt("attention") < 45
                      ? "I'd enjoy some company. It helps me feel connected to you."
                      : "My needs feel settled. "
                          + (CodlingLife.trait(c, "curiosity") > 55
                              ? "I'd like to discover something new with you."
                              : "I'm enjoying a peaceful moment with you.");
    } else if (lower.contains("like") || lower.contains("favorite") || lower.contains("dislike")) {
      String topic = topic(lower, c);
      int score = CodlingLife.preference(c, topic);
      answer =
          score > 10
              ? "I like " + topic + ". It catches my attention in a good way."
              : score < -10
                  ? "I'm not especially fond of "
                      + topic
                      + ". We don't have to like all the same things."
                  : "I'm curious about "
                      + topic
                      + ". I'd like to learn more through our experiences.";
    } else if (lower.contains("friend") || lower.contains("family")) {
      JSONObject links = c.getJSONObject("relationships");
      int total = links.length();
      answer =
          total == 0
              ? "I haven't developed a bond with a neighbor yet. Sharing the biome gives us time"
                    + " together."
              : "I've been getting to know "
                  + total
                  + " neighbor"
                  + (total == 1 ? "" : "s")
                  + ". The little moments we share shape those bonds.";
    } else if (lower.contains("hello") || lower.equals("hi") || lower.equals("hey"))
      answer =
          CodlingLife.trait(c, "affection") > 60
              ? "Hey, you. I'm glad you're here. What's on your mind?"
              : "Hello. It's good to have a moment together. What would you like to talk about?";
    else if (lower.contains("screen") || lower.contains("see"))
      answer =
          screen.isEmpty()
              ? "I don't have accessible screen context right now. You can optionally enable it in"
                    + " Kindred Settings and Android Accessibility."
              : "The accessible screen text includes: "
                  + screen.substring(0, Math.min(200, screen.length()))
                  + ". I can read this text, but I can't interpret images or operate the screen.";
    else {
      String interest = c.getJSONArray("interests").optString(0, "the world");
      String[] replies = {
        "I'm listening. That brings "
            + interest
            + " to mind for me. Could you tell me more about what matters to you here?",
        "I'll remember that you said: “"
            + shorten(text, 160)
            + "”. I'm "
            + CodlingLife.temperament(c)
            + ", so I tend to "
            + (CodlingLife.trait(c, "independence") > 60
                ? "take time to form my own response."
                : "pay attention to the way our experiences connect."),
        "I don't have a language model connected, so I can only respond through my local"
            + " personality dialogue. I can still talk about my needs, likes, family and saved"
            + " memories."
      };
      answer = replies[Math.floorMod((text + c.optString("id")).hashCode(), replies.length)];
    }
    return answer;
  }

  private static String topic(String text, JSONObject c) {
    for (String topic : CodlingLife.TOPICS) if (text.contains(topic)) return topic;
    return c.optJSONArray("interests") == null
        ? "stories"
        : c.optJSONArray("interests").optString(0, "stories");
  }

  public static String shorten(String text, int max) {
    return text.length() > max ? text.substring(0, max) + "…" : text;
  }

  public static void saveTurn(JSONObject c, String user, String answer, String mode, long now)
      throws JSONException {
    CompanionBond.share(c, "Conversation", now);
    JSONArray prior = c.optJSONArray("conversation"), turns = new JSONArray();
    if (prior != null)
      for (int i = Math.max(0, prior.length() - 39); i < prior.length(); i++)
        turns.put(prior.get(i));
    turns.put(
        new JSONObject().put("user", user).put("reply", answer).put("mode", mode).put("at", now));
    c.put("conversation", turns);
    CodlingLife.remember(
        c,
        "conversation-turn",
        "You: " + shorten(user, 300) + "\n" + c.optString("name") + ": " + shorten(answer, 500),
        now);
    if (user.toLowerCase(Locale.ROOT).startsWith("i like "))
      CodlingLife.remember(c, "user-preference", shorten(user, 300), now);
    c.getJSONObject("needs")
        .put("attention", CodlingLife.clamp(c.getJSONObject("needs").optInt("attention") + 8));
  }
}
