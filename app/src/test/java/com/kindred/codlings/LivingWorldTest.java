package com.kindred.codlings;

import static org.junit.Assert.*;

import java.util.*;
import org.json.*;
import org.junit.Test;

public class LivingWorldTest {
  @Test
  public void partnershipsProduceOffspringThroughAutonomousDailyLife() throws Exception {
    ArrayList<JSONObject> all = world();
    JSONObject mother = all.get(0), father = all.get(1);
    mother.put("id", "test-mother");
    father.put("id", "test-father");
    for (JSONObject c : all) {
      c.put("home", "Biome").put("stage", 1).put("care", 80);
      JSONObject traits = c.getJSONObject("personality");
      for (String name : CodlingLife.TRAITS) traits.put(name, 65);
    }
    for (int day = 1001; day <= 1080; day++) LifeSimulation.advance(all, day * CodlingLife.DAY);
    assertTrue("Daily life must independently form a family", all.size() > 2);
    for (int i = 2; i < all.size(); i++) {
      assertEquals("test-mother", all.get(i).getJSONArray("parents").getString(0));
      assertEquals("test-father", all.get(i).getJSONArray("parents").getString(1));
    }
    assertTrue(HabitatPolicy.count(all, "Nursery") <= 4);
  }

  @Test
  public void failedBirthWriteRetainsPendingEventAndRetryDoesNotDuplicateChild() throws Exception {
    ArrayList<JSONObject> all = world();
    FamilyLife.conceive(all.get(0), all.get(1), 1000);
    String before = CodlingStore.encode(all);
    try {
      CodlingTransaction.commit(
          all,
          candidate -> FamilyLife.deliver(candidate, 1002),
          candidate -> {
            throw new java.io.IOException("birth write failure");
          });
      fail();
    } catch (java.io.IOException expected) {
    }
    assertEquals(before, CodlingStore.encode(all));
    assertTrue(all.get(0).has("pendingBirth"));
    assertEquals(2, all.size());
    CodlingTransaction.commit(
        all, candidate -> FamilyLife.deliver(candidate, 1002), candidate -> {});
    assertEquals(3, all.size());
    assertFalse(all.get(0).has("pendingBirth"));
    assertEquals(0, FamilyLife.deliver(all, 1002));
  }

  @Test
  public void malformedNestedBackupCannotReplaceLiveIndividuals() throws Exception {
    ArrayList<JSONObject> all = world();
    String before = CodlingStore.encode(all);
    try {
      CodlingTransaction.commit(
          all,
          candidate -> {
            candidate.get(0).put("needs", "broken");
            WorldState.normalize(candidate, "", NOW);
          },
          candidate -> fail("Invalid data must not be written"));
      fail("Must reject malformed backup");
    } catch (org.json.JSONException expected) {
    }
    assertEquals(before, CodlingStore.encode(all));
  }

  private static final long NOW = 1000 * CodlingLife.DAY;

  private ArrayList<JSONObject> world() throws Exception {
    ArrayList<JSONObject> all = new ArrayList<>();
    WorldState.genesis(all, Collections.singletonList("036000291452"), "Fantasy", "Female", NOW);
    WorldState.genesis(all, Collections.singletonList("4006381333931"), "Fantasy", "Male", NOW);
    return all;
  }

  @Test
  public void v2MigrationPreservesUnknownFieldsAndExactlyOnePrimary() throws Exception {
    ArrayList<JSONObject> all = world();
    String id = all.get(1).getString("id");
    all.get(0).remove("primary");
    all.get(1).remove("primary");
    all.get(0).put("futureField", new JSONObject().put("keep", true));
    String old = new JSONObject().put("version", 2).put("codlings", new JSONArray(all)).toString();
    ArrayList<JSONObject> migrated = CodlingStore.decode(old);
    WorldState.normalize(migrated, id, NOW);
    WorldState.validate(migrated);
    assertEquals(id, WorldState.primary(migrated).getString("id"));
    assertTrue(migrated.get(0).getJSONObject("futureField").getBoolean("keep"));
    WorldState.selectPrimary(migrated, migrated.get(0).getString("id"));
    WorldState.validate(migrated);
    assertTrue(migrated.get(0).getBoolean("primary"));
    assertFalse(migrated.get(1).getBoolean("primary"));
  }

  @Test
  public void failedGenesisCareAndPrimaryWritesLeaveEntireWorldUntouched() throws Exception {
    ArrayList<JSONObject> all = world();
    String before = CodlingStore.encode(all);
    List<CodlingTransaction.Mutation> changes =
        Arrays.asList(
            candidate ->
                WorldState.genesis(
                    candidate, Collections.singletonList("036000291452"), "Horror", "Male", NOW),
            candidate -> CodlingLife.care(candidate.get(0), "Feed", NOW),
            candidate -> WorldState.selectPrimary(candidate, candidate.get(1).getString("id")));
    for (CodlingTransaction.Mutation change : changes) {
      try {
        CodlingTransaction.commit(
            all,
            change,
            candidate -> {
              throw new java.io.IOException("injected disk failure");
            });
        fail();
      } catch (java.io.IOException expected) {
      }
      assertEquals(before, CodlingStore.encode(all));
    }
  }

  @Test
  public void evolutionAndTransferAreReplaySafe() throws Exception {
    ArrayList<JSONObject> all = world();
    JSONObject c = all.get(0);
    String id = c.getString("id");
    WorldState.transfer(all, id, "Biome", NOW);
    assertEquals(1, c.getInt("stage"));
    for (int i = 0; i < 8; i++) CodlingLife.care(c, "Attention", NOW + i);
    assertEquals(2, c.getInt("stage"));
    assertEquals(2, c.getJSONArray("evolutions").length());
    WorldState.transfer(all, id, "Sanctuary", NOW);
    WorldState.transfer(all, id, "Biome", NOW);
    assertEquals(2, c.getInt("stage"));
    assertEquals(2, c.getJSONArray("evolutions").length());
  }

  @Test
  public void birthWaitsForCapacityThenAppearsExactlyOnceAfterReload() throws Exception {
    ArrayList<JSONObject> all = world();
    JSONObject mother = all.get(0), father = all.get(1);
    WorldState.transfer(all, mother.getString("id"), "Biome", NOW);
    WorldState.transfer(all, father.getString("id"), "Biome", NOW);
    for (int i = 0; i < 4; i++)
      WorldState.genesis(all, Collections.singletonList("036000291452"), "Sci-Fi", "Male", NOW);
    FamilyLife.conceive(mother, father, 1000);
    assertEquals(0, FamilyLife.deliver(all, 1002));
    assertTrue(mother.getJSONObject("pendingBirth").getBoolean("blocked"));
    String pending = mother.getJSONObject("pendingBirth").getString("id");
    ArrayList<JSONObject> reload = CodlingStore.decode(CodlingStore.encode(all));
    WorldState.transfer(reload, reload.get(2).getString("id"), "Sanctuary", 1002 * CodlingLife.DAY);
    assertEquals(7, reload.size());
    assertEquals(4, HabitatPolicy.count(reload, "Nursery"));
    JSONObject child = reload.get(6);
    assertEquals(pending, child.getString("birthEvent"));
    assertEquals(2, child.getJSONArray("parents").length());
    assertEquals(0, FamilyLife.deliver(reload, 1002));
    assertEquals(0, FamilyLife.deliver(CodlingStore.decode(CodlingStore.encode(reload)), 1003));
    assertFalse(FamilyLife.find(reload, mother.getString("id")).has("pendingBirth"));
  }

  @Test
  public void kinshipRejectsSiblingsParentsAndCousinsAcrossSanctuary() throws Exception {
    ArrayList<JSONObject> all = world();
    JSONObject mother = all.get(0), father = all.get(1);
    mother.put("stage", 1).put("home", "Biome");
    father.put("stage", 1).put("home", "Biome");
    mother.put("personality", new JSONObject(father.getJSONObject("personality").toString()));
    assertTrue(FamilyLife.eligible(all, mother, father));
    FamilyLife.conceive(mother, father, 1000);
    FamilyLife.deliver(all, 1002);
    JSONObject child = all.get(2);
    child.put("stage", 1).put("home", "Biome").put("gender", "Male");
    assertFalse(FamilyLife.eligible(all, mother, child));
    FamilyLife.conceive(mother, father, 1010);
    FamilyLife.deliver(all, 1012);
    JSONObject sibling = all.get(3);
    sibling.put("stage", 1).put("home", "Biome").put("gender", "Female");
    assertTrue(FamilyLife.related(all, child, sibling));
    assertFalse(FamilyLife.eligible(all, child, sibling));
    JSONObject cousinA =
        new JSONObject(child.toString())
            .put("id", "cousin-a")
            .put("parents", new JSONArray().put(child.getString("id")));
    JSONObject cousinB =
        new JSONObject(sibling.toString())
            .put("id", "cousin-b")
            .put("parents", new JSONArray().put(sibling.getString("id")));
    all.add(cousinA);
    all.add(cousinB);
    assertTrue(FamilyLife.related(all, cousinA, cousinB));
  }

  @Test
  public void inheritanceIsDeterministicAndCombinesBothParents() throws Exception {
    String a = String.join("", Collections.nCopies(64, "0")),
        b = String.join("", Collections.nCopies(64, "f"));
    String child = FamilyLife.inherit(a, b, "birth-test");
    assertEquals(child, FamilyLife.inherit(a, b, "birth-test"));
    assertTrue(child.matches("[0-9a-f]{64}"));
    assertNotEquals(a, child);
    assertNotEquals(b, child);
    assertNotEquals(child, FamilyLife.inherit(a, b, "another-birth"));
  }

  @Test
  public void dailyLifeBoundedReplaySafeAndClockRollbackSafe() throws Exception {
    ArrayList<JSONObject> all = world();
    for (JSONObject c : all) {
      c.put("home", "Biome").put("stage", 1).put("lastLifeDay", 900);
    }
    assertEquals(14, LifeSimulation.advance(all, NOW));
    String snapshot = CodlingStore.encode(all);
    assertEquals(0, LifeSimulation.advance(all, NOW));
    assertEquals(snapshot, CodlingStore.encode(all));
    assertEquals(0, LifeSimulation.advance(all, NOW - 10 * CodlingLife.DAY));
    assertEquals(snapshot, CodlingStore.encode(all));
    JSONObject r =
        all.get(0).getJSONObject("relationships").getJSONObject(all.get(1).getString("id"));
    assertEquals(7, r.getJSONArray("history").length());
  }

  @Test
  public void offeringsRememberLabelWithoutClaimingImageRecognition() throws Exception {
    JSONObject c = world().get(0);
    int initial = CodlingLife.preference(c, "pizza");
    String response = CodlingLife.offer(c, "pizza", NOW);
    assertTrue(response.contains("pizza"));
    assertEquals(1, c.getJSONObject("preferences").getJSONObject("pizza").getInt("times"));
    assertTrue(
        c.getJSONArray("journal")
            .getJSONObject(1)
            .getString("text")
            .contains("you described it as pizza"));
    assertEquals(
        CodlingLife.preference(c, "pizza"),
        CodlingLife.preference(new JSONObject(c.toString()), "pizza"));
    assertEquals(1, c.getInt("care"));
  }
}
