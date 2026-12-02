package com.kindred.codlings;

import java.io.*;
import java.util.*;
import java.util.zip.GZIPInputStream;
import org.json.JSONObject;

/** Detailed, continuous CC0 anatomy. All shaping is a pure function of the saved genome. */
public final class CharacterGeometry {
  public static final int STRIDE = 23, BONES = 20;
  public static final int[] PARENTS = {
    -1, 0, 1, 2, 3, 2, 5, 6, 2, 8, 9, 1, 11, 12, 1, 14, 15, 1, 2, 2
  };
  public final float[] vertices, joints;
  public final short[] indices;
  public final String signature;
  public final int plan;
  public final float height;

  public static final class Source {
    final int count;
    final float[][] positions = new float[2][], joints = new float[2][];
    final float[] bones, weights, blink, smile, uv;
    final int[] triangles;

    public Source(InputStream input) throws IOException {
      try (DataInputStream in = new DataInputStream(new GZIPInputStream(input))) {
        if (in.readInt() != 0x4b4e4434) throw new IOException("Unsupported character asset");
        count = in.readInt();
        int faces = in.readInt(), jointCount = in.readInt();
        if (count != 13380 || faces != 26756 || jointCount != 23)
          throw new IOException("Invalid character counts");
        for (int sex = 0; sex < 2; sex++) {
          positions[sex] = read(in, count * 3);
          joints[sex] = read(in, jointCount * 3);
        }
        bones = new float[count * 4];
        weights = new float[count * 4];
        for (int i = 0; i < count; i++) {
          for (int k = 0; k < 4; k++) bones[i * 4 + k] = in.readFloat();
          float sum = 0;
          for (int k = 0; k < 4; k++) {
            weights[i * 4 + k] = in.readFloat();
            sum += weights[i * 4 + k];
          }
          if (Math.abs(sum - 1) > .001f) throw new IOException("Invalid skin weights");
        }
        blink = read(in, count * 3);
        smile = read(in, count * 3);
        triangles = new int[faces * 3];
        uv = new float[faces * 6];
        for (int i = 0; i < triangles.length; i++) {
          triangles[i] = in.readInt();
          uv[i * 2] = in.readFloat();
          uv[i * 2 + 1] = in.readFloat();
          if (triangles[i] < 0 || triangles[i] >= count)
            throw new IOException("Invalid character index");
        }
        if (in.read() != -1) throw new IOException("Trailing character asset data");
      }
    }

    private static float[] read(DataInputStream in, int n) throws IOException {
      float[] data = new float[n];
      for (int i = 0; i < n; i++) {
        data[i] = in.readFloat();
        if (!Float.isFinite(data[i])) throw new IOException("Nonfinite character data");
      }
      return data;
    }
  }

  public CharacterGeometry(Source source, JSONObject codling) {
    CodlingAppearance a = new CodlingAppearance(codling);
    plan = a.body;
    String genre = codling.optString("genre");
    int sex = "Male".equalsIgnoreCase(codling.optString("gender")) ? 1 : 0;
    float[] original = source.positions[sex];
    float[] p = original.clone();
    joints = source.joints[sex].clone();
    float broad = .87f + dna(codling, 17, 35) / 100f;
    float tall = .92f + dna(codling, 18, 22) / 100f;
    float face = .86f + dna(codling, 19, 30) / 100f;
    float skull = .94f + dna(codling, 20, 22) / 100f;
    float leg = .90f + dna(codling, 21, 20) / 100f;
    if (plan == 1) {
      broad *= 1.34f;
      tall *= .85f;
      skull *= 1.08f;
    }
    if (plan == 2) {
      broad *= .79f;
      tall *= 1.09f;
      face *= 1.18f;
    }
    if (plan == 3) {
      broad *= .85f;
      tall *= 1.06f;
    }
    if (plan == 4) broad *= 1.12f;
    float headBase = joints[3 * 3 + 1], hip = joints[1 * 3 + 1];
    for (float[] points : new float[][] {p, joints})
      for (int i = 0; i < points.length; i += 3) {
        float x = points[i], y = points[i + 1], z = points[i + 2];
        float upper = Math.max(0, Math.min(1, (y - headBase) / .10f));
        float bodyWidth = broad * (1 - upper) + face * upper;
        x *= bodyWidth;
        if (plan == 1 && y < hip && y > .3f) x *= 1.1f;
        if (plan == 2 && y > headBase) z += (y - headBase) * .16f;
        y = (y < hip ? y * leg : hip * leg + (y - hip)) * tall;
        z *= upper > .5f ? skull : .95f + (broad - 1) * .65f;
        // Juvenile stage retains a compact, clothed silhouette with a slightly larger head.
        if (codling.optInt("stage") == 0 && upper > .5f) {
          x *= 1.12f;
          y += (y - (hip * leg + headBase - hip) * tall) * .08f;
        }
        points[i] = x;
        points[i + 1] = y;
        points[i + 2] = z;
      }
    float[] normals = new float[p.length];
    for (int i = 0; i < source.triangles.length; i += 3) {
      int ia = source.triangles[i] * 3,
          ib = source.triangles[i + 1] * 3,
          ic = source.triangles[i + 2] * 3;
      float[] n = cross(sub(p, ib, ia), sub(p, ic, ia));
      for (int q : new int[] {ia, ib, ic}) for (int k = 0; k < 3; k++) normals[q + k] += n[k];
    }
    for (int i = 0; i < normals.length; i += 3) normalize(normals, i);
    Builder b = new Builder();
    Map<String, Integer> cache = new HashMap<>();
    float waist = joints[4] + .14f, ankle = joints[13 * 3 + 1];
    for (int i = 0; i < source.triangles.length; i += 3) {
      float x = 0, y = 0, z = 0;
      for (int k = 0; k < 3; k++) {
        int id = source.triangles[i + k] * 3;
        x += p[id] / 3;
        y += p[id + 1] / 3;
        z += p[id + 2] / 3;
      }
      // The opaque tunic replaces its covered torso surface; anatomical details
      // must not protrude through clothing when a genome changes the body shape.
      if (y > joints[4] - .16f && y < joints[10] - .035f && Math.abs(x) < broad * .21f)
        continue;
      int material = 0;
      if (y < waist) material = y < ankle + .16f ? 2 : 1;
      else if (y < joints[3 * 3 + 1] - .06f && Math.abs(x) < broad * .205f)
        material = a.robot ? 3 : 1;
      else if (y < joints[5 * 3 + 1] + .02f && y > joints[6 * 3 + 1] + .12f) material = 1;
      else if (y < joints[6 * 3 + 1] - .055f && y > joints[7 * 3 + 1] + .075f)
        material = a.robot ? 3 : 2;
      // Existing modeled lips, rather than a rectangle laid across the face.
      float jaw = joints[22 * 3 + 1];
      if (y > jaw + .013f
          && y < jaw + .032f
          && Math.abs(x) < face * .028f
          && z > joints[22 * 3 + 2] + .001f) material = 11;
      for (int k = 0; k < 3; k++) {
        int corner = i + k, id = source.triangles[corner], v = id * 3;
        float u = source.uv[corner * 2], vv = source.uv[corner * 2 + 1];
        String key =
            id + ":" + material + ":" + Float.floatToIntBits(u) + ":" + Float.floatToIntBits(vv);
        Integer existing = cache.get(key);
        if (existing == null) {
          float lift = material == 1 ? .0075f : material == 2 ? .010f : material == 3 ? .014f : 0;
          float[] pos = {
            p[v] + normals[v] * lift,
            p[v + 1] + normals[v + 1] * lift,
            p[v + 2] + normals[v + 2] * lift
          };
          float[] blink = Arrays.copyOfRange(source.blink, v, v + 3),
              smile = Arrays.copyOfRange(source.smile, v, v + 3);
          blink[0] *= face;
          blink[1] *= tall;
          smile[0] *= face;
          smile[1] *= tall;
          existing =
              b.vertex(
                  pos,
                  Arrays.copyOfRange(normals, v, v + 3),
                  u,
                  vv,
                  Arrays.copyOfRange(source.bones, id * 4, id * 4 + 4),
                  Arrays.copyOfRange(source.weights, id * 4, id * 4 + 4),
                  blink,
                  smile,
                  material);
          cache.put(key, existing);
        }
        b.index(existing);
      }
    }
    // A separate, loose garment bridges the anatomical surface instead of painting it.
    b.tunic(p, joints, broad, a.robot);
    float[] head = joint(4);
    float eyeY = joints[20 * 3 + 1], eyeZ = joints[20 * 3 + 2];
    // Sculpted scalp, opaque layered locks and eyebrows fit the altered skull.
    float hairWidth = .090f * face, hairHeight = .133f * tall, hairDepth = .100f * skull;
    float[] scalp = {head[0], head[1] + .052f * tall, head[2] - .009f};
    b.cap(scalp, hairWidth, hairHeight, hairDepth, 4, 4);
    boolean longHair = dna(codling, 24, 3) == 0 || sex == 0 && dna(codling, 25, 3) != 0;
    for (int i = 0; i < 22; i++) {
      double t = 2 * Math.PI * (i + .17) / 22;
      if (Math.sin(t) > .7) continue;
      float xx = (float) Math.cos(t) * hairWidth, zz = (float) Math.sin(t) * hairDepth;
      float length = (longHair ? .27f : .13f) + dna(codling, (i + 1) % 31, 7) * .006f;
      b.tube(
          new float[][] {
            {xx * .42f, scalp[1] + hairHeight * .82f, scalp[2] + zz * .45f},
            {xx * .95f, scalp[1] + .045f, scalp[2] + zz * .95f},
            {xx * 1.08f, scalp[1] - .05f, scalp[2] + zz},
            {xx * 1.15f, scalp[1] - length * .7f, scalp[2] + zz * .9f},
            {xx * 1.12f, scalp[1] - length, scalp[2] + zz * .82f}
          },
          .013f,
          4,
          4,
          8,
          true);
    }
    for (int i = 0; i < 5; i++) {
      float x = (i - 2) * hairWidth * .22f;
      b.tube(
          new float[][] {
            {x - .025f, scalp[1] + hairHeight * .92f, scalp[2] + .02f},
            {x, scalp[1] + hairHeight * .55f, scalp[2] + hairDepth * .92f},
            {x + .025f, eyeY + .028f, eyeZ + .004f}
          },
          .010f,
          4,
          4,
          8,
          true);
    }
    for (int side : new int[] {-1, 1}) {
      int e = side == 1 ? 20 : 21;
      float[] eye = joint(e);
      b.sphere(
          add(eye, 0, 0, .003f),
          new float[] {.0158f * face, .0125f * tall, .014f * skull},
          5,
          4,
          20,
          12);
      b.sphere(
          add(eye, 0, .0005f, .017f * skull),
          new float[] {.0068f * face, .0068f * tall, .0016f},
          6,
          4,
          20,
          10);
      b.sphere(
          add(eye, 0, .0005f, .0187f * skull), new float[] {.0029f, .0036f, .0008f}, 7, 4, 16, 8);
      b.sphere(
          add(eye, -.002f, .003f, .0195f * skull),
          new float[] {.0014f, .0014f, .0007f},
          5,
          4,
          10,
          6);
      b.tube(
          new float[][] {
            add(eye, side * -.018f, .024f, .013f),
            add(eye, 0, .031f, .015f),
            add(eye, side * .020f, .025f, .009f)
          },
          .0028f,
          4,
          4,
          8,
          false);
    }
    // Raised garment trim, pauldrons, gauntlets and a functional waist belt.
    boolean light = genre.equals("Modern") || genre.equals("Horror");
    float torsoZ = joints[2 * 3 + 2], collar = joints[3 * 3 + 1] - .055f;
    b.ellipse(new float[] {0, collar, torsoZ}, .073f * broad, .063f, 0, .009f, light ? 2 : 8, 2);
    b.ellipse(new float[] {0, waist, torsoZ}, .134f * broad, .092f, 0, .016f, 2, 1);
    b.sphere(new float[] {0, waist, .107f}, new float[] {.026f, .026f, .009f}, 3, 1, 16, 10);
    if (!light)
      for (int side : new int[] {-1, 1}) {
        int shoulder = side == 1 ? 5 : 8;
        b.sphere(
            add(joint(shoulder), side * .008f, -.007f, 0),
            new float[] {.080f * broad, .078f, .09f},
            a.robot ? 3 : 2,
            shoulder,
            24,
            14);
        b.ellipse(
            add(joint(shoulder), side * .012f, -.03f, 0), .085f, .083f, 2, .006f, 8, shoulder);
        int knee = side == 1 ? 12 : 15;
        b.sphere(
            add(joint(knee), 0, .015f, .035f),
            new float[] {.050f, .073f, .030f},
            a.robot ? 3 : 2,
            knee,
            20,
            12);
      }
    // Different genres use actual curved geometry and a separate articulated appendage rig.
    int horns =
        genre.equals("Demonic")
            ? 2 + dna(codling, 5, 2)
            : genre.equals("Fantasy") || plan == 2 ? a.horns : 0;
    for (int i = 0; i < horns; i++) {
      float side = i % 2 == 0 ? 1 : -1, spread = .062f + (i / 2) * .037f;
      b.tube(
          new float[][] {
            {side * spread, scalp[1] + .065f, scalp[2] - .025f},
            {side * (spread + .055f), scalp[1] + .15f, scalp[2] - .06f},
            {side * (spread + .07f), scalp[1] + .23f, scalp[2] - .025f},
            {side * (spread + .045f), scalp[1] + .29f, scalp[2] + .040f}
          },
          .034f,
          9,
          4,
          12,
          true);
    }
    if (a.tail) {
      float[][] points = new float[19][];
      for (int i = 0; i < points.length; i++) {
        float t = i / (float) (points.length - 1);
        points[i] =
            new float[] {
              (float) Math.sin(t * 4) * .12f,
              joints[4] - .08f - t * .32f + (float) Math.sin(t * Math.PI) * .08f,
              -.08f - t * (plan == 2 ? .95f : .68f)
            };
      }
      b.tube(points, plan == 2 ? .080f : .045f, 0, 17, 12, true);
      for (int i = 4; i < 16; i += 3)
        b.sphere(add(points[i], 0, .025f, 0), new float[] {.014f, .038f, .035f}, 9, 17, 12, 8);
    }
    if (a.wings || plan == 3) {
      for (int side : new int[] {-1, 1}) {
        int bone = side == 1 ? 18 : 19;
        float y = joints[2 * 3 + 1] + .04f;
        float[] root = {side * .07f, y, -.09f};
        float[] elbow = {side * .42f, y + .27f, -.20f};
        float[] tip = {side * .83f, y + .34f, -.30f};
        b.tube(new float[][] {root, elbow, tip}, .027f, 9, bone, 10, true);
        for (int rib = 0; rib < 5; rib++) {
          float t = rib / 4f;
          float[] edge = {side * (.15f + t * .65f), y - .37f + t * .65f, -.15f - t * .15f};
          float[] next = {
            side * (.15f + (t + .25f) * .65f),
            y - .37f + (t + .25f) * .65f,
            -.15f - (t + .25f) * .15f
          };
          b.tube(
              new float[][] {elbow, add(edge, side * .015f, .06f, -.015f), edge},
              .009f,
              9,
              bone,
              8,
              true);
          if (genre.equals("Angelic")) {
            for (int f = 0; f < 3; f++)
              b.sphere(
                  add(edge, -side * f * .022f, -f * .015f, .008f),
                  new float[] {.028f, .115f, .015f},
                  5,
                  bone,
                  14,
                  8);
          } else if (rib < 4) b.membrane(root, elbow, edge, next, 8, bone);
        }
      }
    }
    if (genre.equals("Western")) {
      b.sphere(
          new float[] {0, scalp[1] + .10f, scalp[2]}, new float[] {.19f, .015f, .16f}, 2, 4, 32, 8);
      b.sphere(
          new float[] {0, scalp[1] + .145f, scalp[2]},
          new float[] {.10f, .07f, .10f},
          2,
          4,
          24,
          12);
    }
    if (a.robot || genre.equals("Steampunk"))
      for (int side : new int[] {-1, 1}) {
        float[] e = joint(side == 1 ? 20 : 21);
        b.ellipse(add(e, 0, 0, .022f), .022f, .020f, 1, .005f, 3, 4);
        if (a.robot)
          b.sphere(
              add(joint(side == 1 ? 5 : 8), side * .025f, .06f, 0),
              new float[] {.023f, .012f, .023f},
              10,
              side == 1 ? 5 : 8,
              14,
              8);
      }
    if (codling.optInt("stage") >= 2) {
      b.sphere(
          new float[] {0, joints[2 * 3 + 1] + .02f, .127f},
          new float[] {.024f, .041f, .015f},
          10,
          2,
          20,
          12);
      if (codling.optInt("stage") >= 3)
        for (int side : new int[] {-1, 1})
          b.tube(
              new float[][] {
                add(joint(side == 1 ? 5 : 8), 0, .03f, 0),
                add(joint(side == 1 ? 5 : 8), side * .08f, .15f, -.03f)
              },
              .035f,
              9,
              side == 1 ? 5 : 8,
              10,
              true);
    }
    vertices = b.vertices();
    indices = b.indices();
    float max = 0;
    for (int i = 0; i < p.length; i += 3) max = Math.max(max, p[i + 1]);
    height = max;
    signature =
        Integer.toHexString(Arrays.hashCode(vertices))
            + "-"
            + Integer.toHexString(Arrays.hashCode(indices));
  }

  float[] joint(int i) {
    return Arrays.copyOfRange(joints, i * 3, i * 3 + 3);
  }

  static int dna(JSONObject c, int i, int n) {
    return CodlingLife.dna(c, i, n);
  }

  static float[] add(float[] v, float x, float y, float z) {
    return new float[] {v[0] + x, v[1] + y, v[2] + z};
  }

  static float[] sub(float[] p, int a, int b) {
    return new float[] {p[a] - p[b], p[a + 1] - p[b + 1], p[a + 2] - p[b + 2]};
  }

  static float[] cross(float[] a, float[] b) {
    return new float[] {
      a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]
    };
  }

  static void normalize(float[] p, int i) {
    float n = (float) Math.sqrt(p[i] * p[i] + p[i + 1] * p[i + 1] + p[i + 2] * p[i + 2]);
    if (n > 1e-9) for (int k = 0; k < 3; k++) p[i + k] /= n;
  }

  private static final class Builder {
    private float[] v = new float[STRIDE * 32768];
    private int size;
    private short[] ix = new short[200000];
    private int count;

    int vertex(
        float[] p,
        float[] n,
        float u,
        float vv,
        float[] bones,
        float[] weights,
        float[] blink,
        float[] smile,
        int mat) {
      if (size / STRIDE >= 65535)
        throw new IllegalStateException("Character exceeds mobile vertex budget");
      if (size + STRIDE > v.length) v = Arrays.copyOf(v, v.length * 2);
      int id = size / STRIDE;
      for (float[] a :
          new float[][] {
            p, n, new float[] {u, vv}, bones, weights, blink, smile, new float[] {mat}
          }) for (float f : a) v[size++] = f;
      return id;
    }

    int point(float[] p, float[] n, float u, float vv, int mat, int bone) {
      return vertex(
          p,
          n,
          u,
          vv,
          new float[] {bone, 0, 0, 0},
          new float[] {1, 0, 0, 0},
          new float[3],
          new float[3],
          mat);
    }

    void index(int i) {
      if (count == ix.length) ix = Arrays.copyOf(ix, ix.length * 2);
      ix[count++] = (short) i;
    }

    void quad(int a, int b, int c, int d) {
      triangle(a, b, c);
      triangle(a, c, d);
    }

    void triangle(int a, int b, int c) {
      int ia = a * STRIDE, ib = b * STRIDE, ic = c * STRIDE;
      float ux = v[ib] - v[ia], uy = v[ib + 1] - v[ia + 1], uz = v[ib + 2] - v[ia + 2];
      float vx = v[ic] - v[ia], vy = v[ic + 1] - v[ia + 1], vz = v[ic + 2] - v[ia + 2];
      float nx = v[ia + 3] + v[ib + 3] + v[ic + 3];
      float ny = v[ia + 4] + v[ib + 4] + v[ic + 4];
      float nz = v[ia + 5] + v[ib + 5] + v[ic + 5];
      boolean inward = (uy * vz - uz * vy) * nx + (uz * vx - ux * vz) * ny + (ux * vy - uy * vx) * nz < 0;
      index(a);
      index(inward ? c : b);
      index(inward ? b : c);
    }

    void tunic(float[] anatomy, float[] joints, float broad, boolean armor) {
      int rings = 24, slices = 48, start = size / STRIDE;
      float hem = joints[4] - .16f, collar = joints[10] - .035f, centerZ = joints[8];
      float chestDepth = .14f;
      for (int i = 0; i < anatomy.length; i += 3)
        if (anatomy[i + 1] > joints[4] + .12f && anatomy[i + 1] < collar - .04f
            && Math.abs(anatomy[i]) < .14f * broad)
          chestDepth = Math.max(chestDepth, Math.abs(anatomy[i + 2] - centerZ));
      float[] widths = new float[rings + 1], depths = new float[rings + 1];
      for (int j = 0; j <= rings; j++) {
        float t = j / (float) rings, curve = (float)Math.sin(Math.PI * t);
        float neck = Math.max(0, Math.min(1, (t - .76f) / .24f));
        neck = neck * neck * (3 - 2 * neck);
        widths[j] = ((.18f + .025f * curve) * (1 - neck) + .078f * neck) * broad;
        depths[j] = (.139f + (chestDepth - .115f) * curve) * (1 - neck) + .076f * neck;
        if (j < 4) widths[j] *= 1.06f;
      }
      float step = (collar - hem) / rings;
      for (int j = 0; j <= rings; j++) {
        float t = j / (float) rings, y = hem + t * (collar - hem);
        int lo = Math.max(0, j - 1), hi = Math.min(rings, j + 1);
        float dx = (widths[hi] - widths[lo]) / ((hi - lo) * step);
        float dz = (depths[hi] - depths[lo]) / ((hi - lo) * step);
        for (int i = 0; i <= slices; i++) {
          double theta = i * Math.PI * 2 / slices;
          float x = (float)Math.cos(theta), z = (float)Math.sin(theta);
          float fold = (float)Math.sin(theta * 12) * .003f * (1 - t);
          float[] n = {x / widths[j], -dx / widths[j] * x * x - dz / depths[j] * z * z, z / depths[j]};
          normalize(n, 0);
          float upper = Math.max(0, Math.min(1, (y - joints[4]) / Math.max(.1f, joints[7] - joints[4])));
          vertex(new float[] {x * (widths[j] + fold), y, centerZ + z * (depths[j] + fold)}, n,
              i / (float)slices, t, new float[] {1, 2, 0, 0}, new float[] {1 - upper, upper, 0, 0},
              new float[3], new float[3], armor ? 3 : 1);
        }
      }
      for (int j = 0; j < rings; j++) for (int i = 0; i < slices; i++) {
        int a = start + j * (slices + 1) + i;
        quad(a, a + slices + 1, a + slices + 2, a + 1);
      }
    }

    void sphere(float[] center, float[] r, int mat, int bone, int slices, int rings) {
      int start = size / STRIDE;
      for (int j = 0; j <= rings; j++)
        for (int i = 0; i <= slices; i++) {
          double phi = Math.PI * j / rings, theta = 2 * Math.PI * i / slices;
          float x = (float) (Math.sin(phi) * Math.cos(theta)),
              y = (float) Math.cos(phi),
              z = (float) (Math.sin(phi) * Math.sin(theta));
          float[] n = {x / r[0], y / r[1], z / r[2]};
          normalize(n, 0);
          point(
              add(center, x * r[0], y * r[1], z * r[2]),
              n,
              i / (float) slices,
              j / (float) rings,
              mat,
              bone);
        }
      for (int j = 0; j < rings; j++)
        for (int i = 0; i < slices; i++) {
          int a = start + j * (slices + 1) + i;
          quad(a, a + slices + 1, a + slices + 2, a + 1);
        }
    }

    void cap(float[] c, float rx, float ry, float rz, int mat, int bone) {
      int slices = 36, rings = 14, start = size / STRIDE;
      for (int j = 0; j <= rings; j++)
        for (int i = 0; i <= slices; i++) {
          double t = 2 * Math.PI * i / slices, front = Math.max(0, Math.sin(t));
          double phi = .02 + (2.18 - .95 * front) * j / rings;
          float x = (float) (Math.sin(phi) * Math.cos(t)),
              y = (float) Math.cos(phi),
              z = (float) (Math.sin(phi) * Math.sin(t));
          float[] n = {x / rx, y / ry, z / rz};
          normalize(n, 0);
          point(
              add(c, x * rx, y * ry, z * rz), n, i / (float) slices, j / (float) rings, mat, bone);
        }
      for (int j = 0; j < rings; j++)
        for (int i = 0; i < slices; i++) {
          int a = start + j * (slices + 1) + i;
          quad(a, a + slices + 1, a + slices + 2, a + 1);
        }
    }

    void ellipse(float[] c, float rx, float rz, int axis, float r, int mat, int bone) {
      float[][] path = new float[33][];
      for (int i = 0; i <= 32; i++) {
        float x = (float) Math.cos(i * Math.PI / 16) * rx,
            z = (float) Math.sin(i * Math.PI / 16) * rz;
        path[i] = axis == 1 ? add(c, x, z, 0) : axis == 2 ? add(c, 0, x, z) : add(c, x, 0, z);
      }
      tube(path, r, mat, bone, 8, false);
    }

    void tube(float[][] path, float radius, int mat, int bone, int sides, boolean taper) {
      int start = size / STRIDE;
      for (int j = 0; j < path.length; j++) {
        int lo = Math.max(0, j - 1), hi = Math.min(path.length - 1, j + 1);
        float[] tangent = {
          path[hi][0] - path[lo][0], path[hi][1] - path[lo][1], path[hi][2] - path[lo][2]
        };
        normalize(tangent, 0);
        float[] u =
            cross(
                tangent,
                Math.abs(tangent[1]) > .9f ? new float[] {1, 0, 0} : new float[] {0, 1, 0});
        normalize(u, 0);
        float[] vv = cross(tangent, u);
        normalize(vv, 0);
        float t = j / (float) (path.length - 1),
            r = radius * (taper ? Math.max(.025f, (1 - t * t)) : 1);
        if (mat == 9) r *= 1 + .06f * (float) Math.sin(t * 70);
        for (int k = 0; k <= sides; k++) {
          float a = (float) Math.cos(k * 2 * Math.PI / sides),
              b = (float) Math.sin(k * 2 * Math.PI / sides);
          float[] n = {u[0] * a + vv[0] * b, u[1] * a + vv[1] * b, u[2] * a + vv[2] * b};
          point(add(path[j], n[0] * r, n[1] * r, n[2] * r), n, k / (float) sides, t, mat, bone);
        }
      }
      for (int j = 0; j < path.length - 1; j++)
        for (int k = 0; k < sides; k++) {
          int a = start + j * (sides + 1) + k;
          quad(a, a + sides + 1, a + sides + 2, a + 1);
        }
    }

    void membrane(float[] root, float[] elbow, float[] edge, float[] next, int mat, int bone) {
      float[] n =
          cross(
              new float[] {elbow[0] - root[0], elbow[1] - root[1], elbow[2] - root[2]},
              new float[] {edge[0] - root[0], edge[1] - root[1], edge[2] - root[2]});
      normalize(n, 0);
      int a = point(root, n, 0, 0, mat, bone),
          b = point(elbow, n, .5f, 1, mat, bone),
          c = point(next, n, 1, 0, mat, bone),
          d = point(edge, n, 0, 1, mat, bone);
      quad(a, b, c, d);
    }

    float[] vertices() {
      return Arrays.copyOf(v, size);
    }

    short[] indices() {
      return Arrays.copyOf(ix, count);
    }
  }
}
