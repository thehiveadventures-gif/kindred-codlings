package com.kindred.codlings;

import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterArtTest {
  @Test public void studyDoesNotBecomeAGenericPortraitForOtherBarcodes() throws Exception {
    JSONObject nox = new JSONObject().put("name", "Nox-B171").put("genre", "Fantasy")
        .put("genome", "b171" + "0".repeat(60)).put("id", "fixture-only");
    String original = nox.toString();
    assertTrue(CharacterArt.hasStudy(nox));
    assertEquals(original, nox.toString());
    nox.put("genome", "abcd" + "0".repeat(60));
    assertFalse(CharacterArt.hasStudy(nox));
    nox.put("genome", "b171");
    assertFalse(CharacterArt.hasStudy(nox));
    nox.put("genome", "b171" + "0".repeat(60)).put("genre", "Robotic");
    assertFalse(CharacterArt.hasStudy(nox));
    nox.put("genre", "Fantasy").put("name", "Another Codling");
    assertFalse(CharacterArt.hasStudy(nox));
    assertFalse(CharacterArt.hasStudy(null));
  }
}
