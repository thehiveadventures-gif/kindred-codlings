package com.kindred.codlings;

import static org.junit.Assert.*;

import java.util.*;
import org.json.JSONObject;
import org.junit.Test;

public class CompanionConversationTest {
  private JSONObject companion() throws Exception {
    ArrayList<JSONObject> all = new ArrayList<>();
    return WorldState.genesis(
        all, Collections.singletonList("036000291452"), "Fantasy", "Female", 100 * CodlingLife.DAY);
  }

  @Test
  public void memoryAndSpeechStyleFollowTheIndividual() throws Exception {
    JSONObject c = companion();
    String answer = OfflineConversation.reply(c, "remember I enjoy astronomy", 1000);
    OfflineConversation.saveTurn(c, "remember I enjoy astronomy", answer, "local", 1000);
    JSONObject restored = new JSONObject(c.toString());
    assertTrue(
        OfflineConversation.reply(restored, "what do you remember", 2000).contains("astronomy"));
    assertTrue(
        OfflineConversation.reply(restored, "who are you", 2000).contains(c.optString("name")));
    assertEquals(1, restored.getJSONArray("conversation").length());
  }

  @Test
  public void noScreenContextIsInvented() throws Exception {
    JSONObject c = companion();
    assertTrue(
        OfflineConversation.reply(c, "what do you see on screen", 1000)
            .contains("don't have accessible screen context"));
    assertTrue(
        OfflineConversation.reply(c, "what is on screen", 1000, "A garden photograph")
            .contains("accessible screen text includes"));
  }

  @Test
  public void permitsOnlyUserOwnedLocalNetworkModelAddresses() throws Exception {
    for (String url :
        new String[] {
          "http://127.0.0.1:8080/v1/chat/completions",
          "http://192.168.1.2:1234/v1/chat/completions",
          "https://10.0.0.1/api",
          "http://172.16.4.20:8000/v1/chat/completions"
        }) assertNotNull(LocalModel.validate(url));
    for (String url :
        new String[] {
          "https://api.openai.com/v1/chat/completions",
          "http://example.com",
          "https://127.0.0.1.evil.example",
          "http://user:secret@192.168.1.2/api",
          "file:///tmp/model",
          "http://169.254.169.254/",
          "http://999.1.1.1/"
        })
      try {
        LocalModel.validate(url);
        fail(url);
      } catch (Exception expected) {
      }
  }

  @Test
  public void experiencesCanChangePersonalityWithoutChangingGenome() throws Exception {
    JSONObject c = companion();
    String genome = c.getString("genome");
    int affection = CodlingLife.trait(c, "affection");
    for (int i = 0; i < 3; i++) CodlingLife.care(c, "Attention", 1000 + i);
    assertEquals(affection + 1, CodlingLife.trait(c, "affection"));
    assertEquals(genome, c.getString("genome"));
  }
}
