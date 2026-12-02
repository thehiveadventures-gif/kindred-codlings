package com.kindred.codlings;

import static org.junit.Assert.*;

import java.io.*;
import java.util.*;
import org.json.JSONObject;
import org.junit.Test;

public class CharacterGeometryTest {
  private CharacterGeometry.Source source() throws Exception {
    return new CharacterGeometry.Source(
        new FileInputStream("src/main/assets/characters/anatomy-v1.knd"));
  }

  private JSONObject codling(String barcode, String genre, String gender, int stage)
      throws Exception {
    return new JSONObject()
        .put("genome", Genome.hash(Arrays.asList(barcode), genre, gender))
        .put("genre", genre)
        .put("gender", gender)
        .put("stage", stage);
  }

  @Test
  public void savedGenomeReconstructsIdenticalDetailedGeometry() throws Exception {
    CharacterGeometry.Source s = source();
    JSONObject c = codling("036000291452", "Demonic", "Female", 1);
    CharacterGeometry a = new CharacterGeometry(s, c),
        b = new CharacterGeometry(s, new JSONObject(c.toString()));
    assertArrayEquals(a.vertices, b.vertices, 0);
    assertArrayEquals(a.indices, b.indices);
    assertEquals(a.signature, b.signature);
    assertTrue(a.indices.length / 3 > 30000);
  }

  @Test
  public void genresGendersAndGenomesProduceDistinctValidMobileMeshes() throws Exception {
    CharacterGeometry.Source s = source();
    Set<String> identities = new HashSet<>();
    Set<Integer> plans = new HashSet<>();
    for (String genre :
        new String[] {
          "Fantasy",
          "Sci-Fi",
          "Post-Apocalyptic",
          "Western",
          "Superhero",
          "Horror",
          "Modern",
          "Steampunk",
          "Tactical",
          "Demonic",
          "Angelic",
          "Robotic"
        })
      for (String gender : new String[] {"Female", "Male"}) {
        CharacterGeometry g = new CharacterGeometry(s, codling("4006381333931", genre, gender, 1));
        assertTrue(identities.add(g.signature));
        plans.add(g.plan);
        assertTrue(g.vertices.length / CharacterGeometry.STRIDE < 65535);
        assertTrue(g.indices.length / 3 < 60000);
        assertTrue(g.height > 1.2f && g.height < 2.5f);
        for (float f : g.vertices) assertTrue(Float.isFinite(f));
        for (short id : g.indices)
          assertTrue((id & 65535) < g.vertices.length / CharacterGeometry.STRIDE);
        for (int i = 0; i < g.vertices.length; i += CharacterGeometry.STRIDE) {
          float sum = 0;
          for (int k = 0; k < 4; k++) {
            assertTrue(
                g.vertices[i + 8 + k] >= 0 && g.vertices[i + 8 + k] < CharacterGeometry.BONES);
            sum += g.vertices[i + 12 + k];
          }
          assertEquals(1, sum, .001f);
        }
      }
    assertEquals(5, plans.size());
  }

  @Test
  public void evolutionChangesMeshWithoutMutatingSavedIdentity() throws Exception {
    CharacterGeometry.Source s = source();
    JSONObject c = codling("036000291452", "Fantasy", "Male", 1);
    String genome = c.getString("genome"), before = c.toString();
    CharacterGeometry a = new CharacterGeometry(s, c);
    assertEquals(before, c.toString());
    c.put("stage", 3);
    CharacterGeometry b = new CharacterGeometry(s, c);
    assertNotEquals(a.signature, b.signature);
    assertEquals(genome, c.getString("genome"));
  }

  @Test
  public void corruptAssetFailsClosed() throws Exception {
    try {
      new CharacterGeometry.Source(new ByteArrayInputStream(new byte[] {1, 2, 3}));
      fail("Corruption accepted");
    } catch (IOException expected) {
    }
  }

  @Test
  public void accessoryWindingAgreesWithItsLightingNormals() throws Exception {
    CharacterGeometry g = new CharacterGeometry(source(), codling("036000291452", "Fantasy", "Female", 2));
    int checked = 0;
    for (int i = 0; i < g.indices.length; i += 3) {
      int a = (g.indices[i] & 65535) * CharacterGeometry.STRIDE;
      int b = (g.indices[i + 1] & 65535) * CharacterGeometry.STRIDE;
      int c = (g.indices[i + 2] & 65535) * CharacterGeometry.STRIDE;
      float material = g.vertices[a + 22];
      if (material < 4 || material > 10) continue;
      float[] u = new float[3], v = new float[3], normal = new float[3];
      for (int k = 0; k < 3; k++) {
        u[k] = g.vertices[b + k] - g.vertices[a + k];
        v[k] = g.vertices[c + k] - g.vertices[a + k];
        normal[k] = g.vertices[a + 3 + k] + g.vertices[b + 3 + k] + g.vertices[c + 3 + k];
      }
      float[] face = CharacterGeometry.cross(u, v);
      double area = Math.sqrt(face[0] * face[0] + face[1] * face[1] + face[2] * face[2]);
      if (area < 1e-10) continue;
      float dot = face[0] * normal[0] + face[1] * normal[1] + face[2] * normal[2];
      assertTrue("Accessory material " + material + " has an inward-facing surface", dot >= -1e-9);
      checked++;
    }
    assertTrue(checked > 5000);
  }
}
