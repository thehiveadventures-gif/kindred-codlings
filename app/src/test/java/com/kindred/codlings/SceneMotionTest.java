package com.kindred.codlings;

import static org.junit.Assert.*;

import java.util.*;
import org.json.JSONObject;
import org.junit.Test;

public class SceneMotionTest {
  @Test
  public void sharedMovementIsDeterministicBoundedAndSeparatesResidents() throws Exception {
    List<JSONObject> c = new ArrayList<>();
    for (int i = 0; i < 4; i++) c.add(new JSONObject().put("id", "resident-" + i));
    for (long now = 0; now < 300_000; now += 137) {
      List<SceneMotion.Pose> a = SceneMotion.shared(c, now), b = SceneMotion.shared(c, now);
      for (int i = 0; i < 4; i++) {
        assertEquals(a.get(i).x, b.get(i).x, 0);
        assertTrue(Math.abs(a.get(i).x) <= 3.1);
        assertTrue(Math.abs(a.get(i).z) <= 2.5);
        assertTrue(Float.isFinite(a.get(i).yaw));
      }
      for (int i = 0; i < 4; i++)
        for (int j = i + 1; j < 4; j++)
          assertTrue(Math.hypot(a.get(i).x - a.get(j).x, a.get(i).z - a.get(j).z) > .8);
    }
  }

  @Test
  public void walkingDoesNotJumpAcrossTimeSegmentBoundaries() throws Exception {
    JSONObject c = new JSONObject().put("id", "walk-test");
    for (long time = 30_000; time < 600_000; time += 30_000) {
      SceneMotion.Pose a = SceneMotion.sample(c, time - 1), b = SceneMotion.sample(c, time);
      assertEquals(a.x, b.x, .001);
      assertEquals(a.z, b.z, .001);
    }
  }

  @Test
  public void sameGenomeRebuildsVisibleAnatomyAndEvolutionChangesScale() throws Exception {
    JSONObject c =
        new JSONObject()
            .put("genome", CodlingLife.digest("barcode"))
            .put("genre", "Demonic")
            .put("stage", 1);
    CodlingAppearance a = new CodlingAppearance(c),
        b = new CodlingAppearance(new JSONObject(c.toString()));
    assertEquals(a.height, b.height, 0);
    assertEquals(a.body, b.body);
    assertArrayEquals(a.skin, b.skin, 0);
    assertTrue(a.wings);
    c.put("stage", 2);
    assertTrue(new CodlingAppearance(c).scale > a.scale);
    c.put("genome", CodlingLife.digest("another barcode"));
    assertFalse(Arrays.equals(a.skin, new CodlingAppearance(c).skin));
  }
}
