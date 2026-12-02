package com.kindred.codlings;

import android.opengl.*;
import java.nio.*;
import java.util.*;
import org.json.*;

/** Shared world geometry, also used by the overlay and EGL wallpaper surface. */
public final class SceneRenderer implements GLSurfaceView.Renderer {
  private final List<JSONObject> residents;
  private final List<CodlingAppearance> bodies = new ArrayList<>();
  private final boolean shared, transparent;
  public volatile String failure = "";
  public volatile float yaw = 0, pitch = 26, distance = 8;
  public volatile boolean ready;
  public volatile float[][] screenPoints = new float[0][];
  public volatile List<SceneMotion.Pose> lastPoses = Collections.emptyList();
  private final float[] projection = new float[16],
      view = new float[16],
      pv = new float[16],
      actor = new float[16],
      model = new float[16],
      mvp = new float[16];
  private Mesh sphere, cube, cone, wing;
  private int program, posHandle, normalHandle, mvpHandle, modelHandle, colorHandle;
  private int width = 1, height = 1;
  private boolean framed;
  private static final float[] WHITE = {.92f, .97f, .94f, 1},
      BLACK = {.025f, .035f, .045f, 1},
      GOLD = {.87f, .68f, .33f, 1};

  public SceneRenderer(List<JSONObject> residents, boolean shared, boolean transparent) {
    this.residents = new ArrayList<>(residents);
    this.shared = shared;
    this.transparent = transparent;
    for (JSONObject c : residents) bodies.add(new CodlingAppearance(c));
    distance = shared ? 9.2f : 3.8f;
    pitch = shared ? 38 : 12;
  }

  @Override
  public void onSurfaceCreated(
      javax.microedition.khronos.opengles.GL10 gl,
      javax.microedition.khronos.egl.EGLConfig config) {
    try {
      failure = "";
      ready = false;
      framed = false;
      String vertex =
          "attribute vec3 aPosition;attribute vec3 aNormal;uniform mat4 uMvp;uniform mat4"
              + " uModel;varying float vLight;void main(){gl_Position=uMvp*vec4(aPosition,1.);vec3"
              + " n=normalize(mat3(uModel)*aNormal);vLight=.36+.64*max(dot(n,normalize(vec3(-.45,.85,.65))),0.);}";
      String fragment =
          "precision mediump float;uniform vec4 uColor;varying float vLight;void"
              + " main(){gl_FragColor=vec4(uColor.rgb*vLight,uColor.a);}";
      int vs = shader(GLES20.GL_VERTEX_SHADER, vertex),
          fs = shader(GLES20.GL_FRAGMENT_SHADER, fragment);
      program = GLES20.glCreateProgram();
      GLES20.glAttachShader(program, vs);
      GLES20.glAttachShader(program, fs);
      GLES20.glLinkProgram(program);
      int[] status = new int[1];
      GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, status, 0);
      if (status[0] == 0) throw new IllegalStateException("Renderer could not link its shader.");
      GLES20.glDeleteShader(vs);
      GLES20.glDeleteShader(fs);
      posHandle = GLES20.glGetAttribLocation(program, "aPosition");
      normalHandle = GLES20.glGetAttribLocation(program, "aNormal");
      mvpHandle = GLES20.glGetUniformLocation(program, "uMvp");
      modelHandle = GLES20.glGetUniformLocation(program, "uModel");
      colorHandle = GLES20.glGetUniformLocation(program, "uColor");
      sphere = Mesh.sphere(12, 16);
      cube = Mesh.cube();
      cone = Mesh.cone();
      wing = Mesh.wing();
      GLES20.glEnable(GLES20.GL_DEPTH_TEST);
      GLES20.glDisable(GLES20.GL_CULL_FACE);
      ready = true;
    } catch (RuntimeException e) {
      failure = "3D presentation unavailable. Your Codlings remain saved.";
      ready = false;
    }
  }

  private static int shader(int type, String source) {
    int shader = GLES20.glCreateShader(type);
    GLES20.glShaderSource(shader, source);
    GLES20.glCompileShader(shader);
    int[] ok = new int[1];
    GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, ok, 0);
    if (ok[0] == 0) throw new IllegalStateException("Shader unavailable");
    return shader;
  }

  @Override
  public void onSurfaceChanged(javax.microedition.khronos.opengles.GL10 gl, int w, int h) {
    width = Math.max(1, w);
    height = Math.max(1, h);
    GLES20.glViewport(0, 0, width, height);
    Matrix.perspectiveM(projection, 0, 43, width / (float) height, .1f, 60);
  }

  @Override
  public void onDrawFrame(javax.microedition.khronos.opengles.GL10 gl) {
    if (transparent) GLES20.glClearColor(0, 0, 0, 0);
    else GLES20.glClearColor(.045f, .075f, .11f, 1);
    GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
    if (!ready) return;
    try {
      long now = System.currentTimeMillis();
      float seconds = now % 1_000_000 / 1000f;
      float rad = (float) Math.toRadians(yaw), elevation = (float) Math.toRadians(pitch);
      float target = shared ? .5f : .82f;
      Matrix.setLookAtM(
          view,
          0,
          (float) (distance * Math.sin(rad) * Math.cos(elevation)),
          target + (float) (distance * Math.sin(elevation)),
          (float) (distance * Math.cos(rad) * Math.cos(elevation)),
          0,
          target,
          0,
          0,
          1,
          0);
      Matrix.multiplyMM(pv, 0, projection, 0, view, 0);
      GLES20.glUseProgram(program);
      GLES20.glEnableVertexAttribArray(posHandle);
      GLES20.glEnableVertexAttribArray(normalHandle);
      Matrix.setIdentityM(actor, 0);
      if (shared)
        environment(residents.isEmpty() ? "Fantasy" : residents.get(0).optString("genre"), seconds);
      List<SceneMotion.Pose> poses =
          shared ? SceneMotion.shared(residents, now) : new ArrayList<>();
      float[][] points = new float[residents.size()][];
      for (int i = 0; i < residents.size(); i++) {
        JSONObject c = residents.get(i);
        SceneMotion.Pose p;
        if (shared) p = poses.get(i);
        else {
          p = new SceneMotion.Pose();
          p.action = c.optString("activity", "idle");
          if (!Arrays.asList("sleep", "rest").contains(p.action)) p.action = "idle";
          p.yaw = (float) Math.sin(seconds * .3) * 12;
          poses.add(p);
        }
        Matrix.setIdentityM(actor, 0);
        Matrix.translateM(actor, 0, p.x, 0, p.z);
        Matrix.rotateM(actor, 0, p.yaw, 0, 1, 0);
        float scale = bodies.get(i).scale;
        Matrix.scaleM(actor, 0, scale, scale, scale);
        character(c, bodies.get(i), p, seconds);
        if (shared && c.optBoolean("primary")) {
          draw(sphere, 0, .025f, 0, .55f, .025f, .55f, GOLD, 0, 0, 0);
        }
        float[] world = {p.x, .7f, p.z, 1}, clip = new float[4];
        Matrix.multiplyMV(clip, 0, pv, 0, world, 0);
        points[i] =
            clip[3] > 0
                ? new float[] {
                  (clip[0] / clip[3] * .5f + .5f) * width, (-clip[1] / clip[3] * .5f + .5f) * height
                }
                : new float[] {-1000, -1000};
      }
      lastPoses = poses;
      screenPoints = points;
      GLES20.glDisableVertexAttribArray(posHandle);
      GLES20.glDisableVertexAttribArray(normalHandle);
      framed = true;
    } catch (RuntimeException e) {
      failure = "The 3D scene paused safely. Reopen this view to retry.";
      ready = false;
    }
  }

  public boolean hasFrame() {
    return framed;
  }

  public void release() {
    if (program != 0) {
      GLES20.glDeleteProgram(program);
      program = 0;
    }
    ready = false;
  }

  private void environment(String genre, float seconds) {
    boolean tech = genre.equals("Sci-Fi") || genre.equals("Robotic") || genre.equals("Tactical");
    boolean dark =
        genre.equals("Horror") || genre.equals("Demonic") || genre.equals("Post-Apocalyptic");
    float[] ground =
        tech
            ? new float[] {.16f, .23f, .28f, 1}
            : dark ? new float[] {.22f, .16f, .19f, 1} : new float[] {.18f, .29f, .25f, 1};
    draw(cube, 0, -.14f, 0, 4, .12f, 3.1f, ground, 0, 0, 0);
    draw(cube, 0, -.01f, 0, .64f, .018f, 2.8f, new float[] {.32f, .36f, .32f, 1}, 0, 0, 0);
    draw(cube, 0, -.005f, 0, 3.5f, .02f, .5f, new float[] {.32f, .36f, .32f, 1}, 0, 0, 0);
    for (int i = 0; i < 8; i++) {
      float x = (i % 2 == 0 ? -1 : 1) * (3.25f + (i % 3) * .1f), z = -2.3f + (i / 2) * 1.5f;
      if (tech) {
        draw(cube, x, .42f, z, .24f, .42f, .24f, new float[] {.27f, .35f, .4f, 1}, 0, 15, 0);
        draw(sphere, x, .92f, z, .13f, .13f, .13f, new float[] {.3f, .85f, .86f, 1}, 0, 0, 0);
      } else if (dark) {
        draw(cone, x, .5f, z, .35f, 1f, .35f, new float[] {.45f, .31f, .44f, 1}, 0, i * 24, 0);
      } else {
        draw(cube, x, .52f, z, .09f, .52f, .09f, new float[] {.33f, .24f, .17f, 1}, 0, 0, 0);
        draw(sphere, x, 1.18f, z, .45f, .5f, .45f, new float[] {.2f, .42f, .32f, 1}, 0, 0, 0);
      }
    }
    // Shelter, resting platform, water bowl and forage patch provide reusable interaction targets.
    draw(cube, -2, .18f, -2, .65f, .18f, .5f, new float[] {.42f, .33f, .26f, 1}, 0, 0, 0);
    draw(cone, -2, .95f, -2, .85f, .65f, .7f, new float[] {.4f, .44f, .39f, 1}, 0, 45, 0);
    draw(sphere, 2, .09f, 1.9f, .65f, .08f, .5f, new float[] {.22f, .52f, .66f, 1}, 0, 0, 0);
    for (int i = 0; i < 5; i++)
      draw(
          sphere,
          -2.4f + i * .2f,
          .13f,
          1.8f,
          .1f,
          .15f,
          .1f,
          new float[] {.7f, .46f, .28f, 1},
          0,
          0,
          0);
  }

  private void character(JSONObject c, CodlingAppearance a, SceneMotion.Pose pose, float time) {
    float phase = time * (2.2f + CodlingLife.dna(c, 28, 15) / 10f),
        step = (float) Math.sin(phase * 3) * pose.speed;
    boolean sit = "sit".equals(pose.action) || "rest".equals(pose.action),
        sleep = "sleep".equals(pose.action);
    float base = sit ? .62f : 1;
    if (sleep) {
      Matrix.translateM(actor, 0, .65f, .30f, 0);
      Matrix.rotateM(actor, 0, 85, 0, 0, 1);
    }
    float bob = sleep ? 0 : (float) Math.sin(phase) * .018f;
    float h = a.height;
    float torsoY = (a.body == 1 ? .65f : a.body == 2 ? .75f : .87f) * base + bob;
    Mesh material = a.robot ? cube : sphere;
    float torsoHeight = a.body == 1 ? .28f : a.body == 2 ? .48f : h * .31f;
    draw(
        material,
        0,
        torsoY,
        0,
        a.width,
        torsoHeight,
        a.body == 1 ? .57f : .24f,
        a.skin,
        0,
        0,
        sleep ? 90 : 0);
    float headY = torsoY + (a.body == 1 ? .25f : torsoHeight + .2f),
        headZ = a.body == 1 ? .5f : .03f;
    draw(
        a.robot ? cube : sphere,
        0,
        headY,
        headZ,
        a.head,
        a.head * (a.body == 3 ? .78f : 1),
        a.head * (a.body == 2 ? 1.35f : 1),
        a.skin,
        0,
        (float) Math.sin(phase * .65f) * 9,
        0);
    float eyeY = headY + a.head * .12f, eyeZ = headZ + a.head * .88f;
    boolean blink = time % 4.9f < .14f || sleep;
    for (int eye = 0; eye < a.eyes; eye++) {
      float x = (eye - (a.eyes - 1) / 2f) * a.head * .8f;
      draw(sphere, x, eyeY, eyeZ, .065f, blink ? .008f : .052f, .024f, WHITE, 0, 0, 0);
      if (!blink)
        draw(
            sphere,
            x,
            eyeY,
            eyeZ + .022f,
            .025f,
            .036f,
            .012f,
            a.robot ? a.accent : BLACK,
            0,
            0,
            0);
    }
    float smile = c.optInt("mood", 60) > 65 ? .025f : -.015f;
    draw(cube, 0, headY - a.head * .42f, eyeZ, .07f, .012f, .012f, BLACK, 0, 0, smile * 90);
    for (int i = 0; i < a.horns; i++) {
      float x = (i - (a.horns - 1) / 2f) * a.head * .95f;
      draw(cone, x, headY + a.head + .14f, headZ - .06f, .08f, .35f, .08f, GOLD, 0, 0, x * 35);
    }
    if (a.body == 2) {
      for (int i = 0; i < 7; i++) {
        float f = 1 - i / 9f;
        draw(
            sphere,
            (float) Math.sin(phase + i * .55f) * .12f,
            torsoY - i * .085f,
            -.2f - i * .14f,
            .23f * f,
            .2f * f,
            .25f * f,
            a.skin,
            0,
            0,
            0);
      }
    } else if (a.body == 1) {
      for (int i = 0; i < 4; i++) {
        float x = (i % 2 == 0 ? -1 : 1) * a.width * .8f, z = i < 2 ? .34f : -.34f;
        float angle = step * (i % 2 == 0 ? 1 : -1) * .5f;
        float endY = .62f * base - .52f * (float) Math.cos(angle),
            endZ = z + .52f * (float) Math.sin(angle);
        segment(material, x, .62f * base, z, x, endY, endZ, .085f, a.dark);
        draw(material, x, endY - .02f, endZ + .06f, .12f, .07f, .16f, a.skin, 0, 0, 0);
      }
    } else {
      for (int side = -1; side <= 1; side += 2) {
        float x = side * a.width * .55f,
            hipY = torsoY - torsoHeight * .65f,
            legLength = Math.max(.22f, hipY - .14f);
        float angle = sit ? 1.12f : step * side * .47f;
        float endY = hipY - legLength * (float) Math.cos(angle),
            endZ = legLength * (float) Math.sin(angle);
        segment(material, x, hipY, 0, x, endY, endZ, .10f, a.dark);
        draw(material, x, endY - .05f, endZ + .08f, .13f, .08f, .19f, a.skin, 0, 0, 0);
        float shoulderX = side * (a.width + .02f), shoulderY = torsoY + torsoHeight * .64f;
        boolean reacting =
            c.optLong("reactionUntil") > System.currentTimeMillis() || "social".equals(pose.action);
        float gesture = reacting ? (.55f + (float) Math.sin(phase * 3) * .3f) : .12f;
        float reach = "forage".equals(pose.action) ? .8f : step * side * .4f;
        float handX = shoulderX + side * (float) Math.sin(gesture) * a.limb;
        float handY = shoulderY - (float) Math.cos(gesture) * a.limb;
        float handZ = .03f + (float) Math.sin(reach) * a.limb;
        segment(material, shoulderX, shoulderY, 0, handX, handY, handZ, .085f, a.skin);
        draw(sphere, handX, handY, handZ, .09f, .09f, .08f, a.dark, 0, 0, 0);
        if ("forage".equals(pose.action) && side == 1)
          draw(
              sphere,
              handX,
              handY,
              handZ + .06f,
              .09f,
              .1f,
              .09f,
              new float[] {.85f, .4f, .2f, 1},
              0,
              0,
              0);
      }
    }
    if (a.body == 3) {
      for (int side = -1; side <= 1; side += 2)
        draw(
            cone,
            side * (a.width + .22f),
            torsoY + .12f,
            0,
            .15f,
            .55f,
            .14f,
            a.accent,
            0,
            0,
            side * 80);
    }
    if (a.tail && a.body != 2) {
      for (int i = 0; i < 5; i++)
        draw(
            sphere,
            (float) Math.sin(phase + i * .4f) * i * .045f,
            torsoY - .15f + i * .015f,
            -.2f - i * .15f,
            .12f - i * .016f,
            .12f - i * .016f,
            .18f,
            a.dark,
            0,
            0,
            0);
    }
    if (a.wings) {
      float flap = (float) Math.sin(phase) * 10;
      for (int side = -1; side <= 1; side += 2)
        draw(
            wing,
            side * a.width * .8f,
            torsoY + .12f,
            -.16f,
            side * .75f,
            .7f,
            .6f,
            a.accent,
            0,
            side * (25 + flap),
            0);
    }
    boolean armor =
        a.robot
            || Arrays.asList("Tactical", "Western", "Steampunk", "Superhero", "Fantasy")
                .contains(c.optString("genre"));
    if (armor) {
      draw(
          cube, 0, torsoY + .05f, .22f, a.width * .72f, torsoHeight * .72f, .045f, a.dark, 0, 0, 0);
      draw(sphere, 0, torsoY + .1f, .275f, .075f, .095f, .04f, a.accent, 0, 0, 0);
      draw(cube, 0, torsoY - torsoHeight * .75f, 0, a.width * 1.04f, .045f, .26f, GOLD, 0, 0, 0);
    }
    if (a.pattern != 0) {
      for (int i = 0; i < 4; i++) {
        float x = (i % 2 == 0 ? -1 : 1) * a.width * .5f, y = torsoY + (i / 2 == 0 ? -.11f : .13f);
        draw(
            sphere,
            x,
            y,
            .228f,
            a.pattern == 1 ? .045f : .11f,
            .025f,
            .015f,
            a.accent,
            0,
            0,
            a.pattern == 3 ? 45 : 0);
      }
    }
    String genre = c.optString("genre");
    if ("Western".equals(genre)) {
      draw(sphere, 0, headY + a.head * .95f, headZ, .43f, .035f, .34f, GOLD, 0, 0, 0);
      draw(cube, 0, headY + a.head + .11f, headZ, .23f, .13f, .2f, a.dark, 0, 0, 0);
    }
    if ("Tactical".equals(genre))
      draw(
          sphere,
          0,
          headY + a.head * .5f,
          headZ - .03f,
          a.head * 1.1f,
          a.head * .72f,
          a.head,
          a.dark,
          0,
          0,
          0);
    if ("Steampunk".equals(genre))
      for (int side = -1; side <= 1; side += 2)
        draw(sphere, side * .1f, eyeY, eyeZ + .02f, .09f, .08f, .03f, GOLD, 0, 0, 0);
    if ("Superhero".equals(genre))
      draw(wing, -.25f, torsoY + .15f, -.25f, .65f, .8f, .25f, a.accent, 0, 0, 180);
    if (a.pattern == 2 && !a.robot)
      for (int tuft = 0; tuft < 3; tuft++)
        draw(
            cone,
            (tuft - 1) * .1f,
            headY + a.head + .07f,
            headZ,
            .09f,
            .22f,
            .07f,
            a.dark,
            0,
            0,
            (tuft - 1) * 25);
    if (c.optInt("stage") >= 2) {
      for (int side = -1; side <= 1; side += 2)
        draw(
            cone,
            side * (a.width + .03f),
            torsoY + torsoHeight + .1f,
            0,
            .14f,
            .3f,
            .13f,
            a.accent,
            0,
            0,
            side * 35);
    }
    if (c.optInt("stage") >= 3)
      draw(sphere, 0, headY + a.head + .3f, 0, .13f, .13f, .13f, GOLD, 0, 0, 0);
  }

  private void segment(
      Mesh mesh,
      float ax,
      float ay,
      float az,
      float bx,
      float by,
      float bz,
      float radius,
      float[] color) {
    float dx = bx - ax,
        dy = by - ay,
        dz = bz - az,
        length = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    if (length < .001f) return;
    float rz = -(float) Math.toDegrees(Math.asin(dx / length));
    float rx = (float) Math.toDegrees(Math.atan2(dz, dy));
    draw(
        mesh,
        (ax + bx) * .5f,
        (ay + by) * .5f,
        (az + bz) * .5f,
        radius,
        length * .5f,
        radius,
        color,
        rx,
        0,
        rz);
  }

  private void draw(
      Mesh mesh,
      float x,
      float y,
      float z,
      float sx,
      float sy,
      float sz,
      float[] color,
      float rx,
      float ry,
      float rz) {
    System.arraycopy(actor, 0, model, 0, 16);
    Matrix.translateM(model, 0, x, y, z);
    if (rx != 0) Matrix.rotateM(model, 0, rx, 1, 0, 0);
    if (ry != 0) Matrix.rotateM(model, 0, ry, 0, 1, 0);
    if (rz != 0) Matrix.rotateM(model, 0, rz, 0, 0, 1);
    Matrix.scaleM(model, 0, sx, sy, sz);
    Matrix.multiplyMM(mvp, 0, pv, 0, model, 0);
    GLES20.glUniformMatrix4fv(mvpHandle, 1, false, mvp, 0);
    GLES20.glUniformMatrix4fv(modelHandle, 1, false, model, 0);
    GLES20.glUniform4fv(colorHandle, 1, color, 0);
    mesh.vertices.position(0);
    mesh.normals.position(0);
    mesh.indices.position(0);
    GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, 0, mesh.vertices);
    GLES20.glVertexAttribPointer(normalHandle, 3, GLES20.GL_FLOAT, false, 0, mesh.normals);
    GLES20.glDrawElements(GLES20.GL_TRIANGLES, mesh.count, GLES20.GL_UNSIGNED_SHORT, mesh.indices);
  }

  private static final class Mesh {
    final FloatBuffer vertices, normals;
    final ShortBuffer indices;
    final int count;

    Mesh(float[] v, float[] n, short[] idx) {
      vertices = floats(v);
      normals = floats(n);
      indices =
          ByteBuffer.allocateDirect(idx.length * 2).order(ByteOrder.nativeOrder()).asShortBuffer();
      indices.put(idx).position(0);
      count = idx.length;
    }

    static FloatBuffer floats(float[] array) {
      FloatBuffer b =
          ByteBuffer.allocateDirect(array.length * 4)
              .order(ByteOrder.nativeOrder())
              .asFloatBuffer();
      b.put(array).position(0);
      return b;
    }

    static Mesh sphere(int rings, int slices) {
      float[] v = new float[(rings + 1) * (slices + 1) * 3];
      short[] idx = new short[rings * slices * 6];
      for (int r = 0; r <= rings; r++)
        for (int s = 0; s <= slices; s++) {
          double phi = Math.PI * r / rings, theta = 2 * Math.PI * s / slices;
          int i = (r * (slices + 1) + s) * 3;
          v[i] = (float) (Math.sin(phi) * Math.cos(theta));
          v[i + 1] = (float) Math.cos(phi);
          v[i + 2] = (float) (Math.sin(phi) * Math.sin(theta));
        }
      int i = 0;
      for (int r = 0; r < rings; r++)
        for (int s = 0; s < slices; s++) {
          short a = (short) (r * (slices + 1) + s), b = (short) (a + slices + 1);
          idx[i++] = a;
          idx[i++] = b;
          idx[i++] = (short) (a + 1);
          idx[i++] = (short) (a + 1);
          idx[i++] = b;
          idx[i++] = (short) (b + 1);
        }
      return new Mesh(v, v.clone(), idx);
    }

    static Mesh cube() {
      float[] v = {
        -1, -1, 1, 1, -1, 1, 1, 1, 1, -1, 1, 1, 1, -1, -1, -1, -1, -1, -1, 1, -1, 1, 1, -1, -1, -1,
        -1, -1, -1, 1, -1, 1, 1, -1, 1, -1, 1, -1, 1, 1, -1, -1, 1, 1, -1, 1, 1, 1, -1, 1, 1, 1, 1,
        1, 1, 1, -1, -1, 1, -1, -1, -1, -1, 1, -1, -1, 1, -1, 1, -1, -1, 1
      };
      float[] n = new float[v.length];
      float[][] normals = {{0, 0, 1}, {0, 0, -1}, {-1, 0, 0}, {1, 0, 0}, {0, 1, 0}, {0, -1, 0}};
      short[] idx = new short[36];
      int k = 0;
      for (int face = 0; face < 6; face++) {
        for (int j = 0; j < 4; j++) System.arraycopy(normals[face], 0, n, (face * 4 + j) * 3, 3);
        short a = (short) (face * 4);
        for (int offset : new int[] {0, 1, 2, 0, 2, 3}) idx[k++] = (short) (a + offset);
      }
      return new Mesh(v, n, idx);
    }

    static Mesh cone() {
      int slices = 12;
      float[] v = new float[slices * 9], n = new float[v.length];
      short[] idx = new short[slices * 3];
      for (int i = 0; i < slices; i++) {
        double a = Math.PI * 2 * i / slices, b = Math.PI * 2 * (i + 1) / slices;
        int k = i * 9;
        v[k] = (float) Math.cos(a);
        v[k + 1] = -.5f;
        v[k + 2] = (float) Math.sin(a);
        v[k + 3] = 0;
        v[k + 4] = .5f;
        v[k + 5] = 0;
        v[k + 6] = (float) Math.cos(b);
        v[k + 7] = -.5f;
        v[k + 8] = (float) Math.sin(b);
        for (int j = 0; j < 3; j++) {
          n[k + j * 3] = (float) Math.cos((a + b) / 2);
          n[k + j * 3 + 1] = .6f;
          n[k + j * 3 + 2] = (float) Math.sin((a + b) / 2);
          idx[i * 3 + j] = (short) (i * 3 + j);
        }
      }
      return new Mesh(v, n, idx);
    }

    static Mesh wing() {
      return new Mesh(
          new float[] {0, 0, 0, 1, 1, -.25f, 1, -.5f, .2f, .35f, -.25f, .15f},
          new float[] {0, 0, 1, 0, 0, 1, 0, 0, 1, 0, 0, 1},
          new short[] {0, 1, 2, 0, 2, 3});
    }
  }
}
