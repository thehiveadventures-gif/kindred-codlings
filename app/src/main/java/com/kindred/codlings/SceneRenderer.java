package com.kindred.codlings;

import android.opengl.*;
import java.nio.*;
import java.util.*;
import org.json.*;

/** Shared world geometry, also used by the overlay and EGL wallpaper surface. */
public final class SceneRenderer implements GLSurfaceView.Renderer {
  private final android.content.Context context;
  private DetailedCharacterRenderer characters;
  public volatile int detailedTriangles;
  public volatile long framesDrawn, frameNanos;
  private final float[] cameraPosition = new float[3];
  private final List<JSONObject> residents;
  private final List<CodlingAppearance> bodies = new ArrayList<>();
  private final boolean shared, transparent;
  public volatile String failure = "";
  public volatile float yaw = 0, pitch = 26, distance = 8;
  public volatile boolean ready;
  public volatile boolean habitatMode, nurseryMode, reducedMotion;
  private final long stillTime = System.currentTimeMillis();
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

  public SceneRenderer(
      android.content.Context context,
      List<JSONObject> residents,
      boolean shared,
      boolean transparent) {
    this.context = context.getApplicationContext();
    this.residents = new ArrayList<>(residents);
    this.shared = shared;
    this.transparent = transparent;
    reducedMotion = context.getSharedPreferences("settings", android.content.Context.MODE_PRIVATE)
        .getBoolean("reducedMotion", false) || !android.animation.ValueAnimator.areAnimatorsEnabled();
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
      characters = new DetailedCharacterRenderer(context, residents);
      detailedTriangles = residents.isEmpty() ? 0 : characters.triangles(0);
      ready = true;
    } catch (Exception | OutOfMemoryError e) {
      android.util.Log.e("KindredRenderer", "Character initialization failed", e);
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
    long started = System.nanoTime();
    if (transparent) GLES20.glClearColor(0, 0, 0, 0);
    else GLES20.glClearColor(.045f, .075f, .11f, 1);
    GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
    if (!ready) return;
    try {
      long now = reducedMotion ? stillTime : System.currentTimeMillis();
      float seconds = reducedMotion ? 0 : now % 1_000_000 / 1000f;
      float rad = (float) Math.toRadians(yaw), elevation = (float) Math.toRadians(pitch);
      float target = shared ? .5f : .82f;
      cameraPosition[0] = (float) (distance * Math.sin(rad) * Math.cos(elevation));
      cameraPosition[1] = target + (float) (distance * Math.sin(elevation));
      cameraPosition[2] = (float) (distance * Math.cos(rad) * Math.cos(elevation));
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
      if (shared || habitatMode)
        environment(residents.isEmpty() ? "Fantasy" : residents.get(0).optString("genre"), seconds);
      if (nurseryMode) nursery();
      List<SceneMotion.Pose> poses =
          shared && !nurseryMode ? SceneMotion.shared(residents, now) : new ArrayList<>();
      float[][] points = new float[residents.size()][];
      for (int i = 0; i < residents.size(); i++) {
        JSONObject c = residents.get(i);
        SceneMotion.Pose p;
        if (nurseryMode) { p = SceneMotion.nest(i, c); poses.add(p); }
        else if (shared) p = poses.get(i);
        else {
          p = new SceneMotion.Pose();
          p.action = c.optString("activity", "idle");
          if (!Arrays.asList("sleep", "rest").contains(p.action)) p.action = "idle";
          p.yaw = (float) Math.sin(seconds * .3) * 12;
          poses.add(p);
        }
        Matrix.setIdentityM(actor, 0);
        Matrix.translateM(actor, 0, p.x, nurseryMode ? .16f : 0, p.z);
        Matrix.rotateM(actor, 0, p.yaw, 0, 1, 0);
        float scale = bodies.get(i).scale;
        Matrix.scaleM(actor, 0, scale, scale, scale);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        GLES20.glDepthMask(false);
        draw(
            sphere,
            0,
            .012f,
            0,
            .32f,
            .006f,
            .21f,
            new float[] {.008f, .014f, .018f, .35f},
            0,
            0,
            0);
        GLES20.glDepthMask(true);
        GLES20.glDisable(GLES20.GL_BLEND);
        characters.draw(i, c, bodies.get(i), p, seconds, pv, actor, cameraPosition);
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
      int error = GLES20.glGetError();
      if (error != GLES20.GL_NO_ERROR) throw new IllegalStateException("GL error " + error);
      framesDrawn++;
      frameNanos += System.nanoTime() - started;
    } catch (RuntimeException e) {
      android.util.Log.e("KindredRenderer", "Character frame failed", e);
      failure = "The 3D scene paused safely. Reopen this view to retry.";
      ready = false;
    }
  }

  public boolean hasFrame() {
    return framed;
  }

  public void release() {
    if (characters != null) {
      characters.release();
      characters = null;
    }
    if (program != 0) {
      GLES20.glDeleteProgram(program);
      program = 0;
    }
    ready = false;
  }

  private void nursery() {
    for (int slot = 0; slot < 4; slot++) {
      SceneMotion.Pose nest = SceneMotion.nest(slot, null);
      draw(sphere, nest.x, .035f, nest.z, .83f, .12f, .68f,
          new float[] {.35f, .23f, .15f, 1}, 0, 0, 0);
      draw(sphere, nest.x, .14f, nest.z, .66f, .045f, .50f,
          new float[] {.30f, .43f, .30f, 1}, 0, 0, 0);
      for (int twig = 0; twig < 16; twig++) {
        double angle = twig * Math.PI / 8;
        draw(cube, nest.x + (float)Math.cos(angle) * .75f, .16f,
            nest.z + (float)Math.sin(angle) * .60f, .15f, .035f, .045f,
            new float[] {.50f, .36f, .22f, 1}, 0, -twig * 22.5f, 12);
      }
      if (slot >= residents.size())
        draw(sphere, nest.x, .28f, nest.z, .10f, .15f, .10f,
            new float[] {.73f, .65f, .39f, 1}, 0, 0, 0);
    }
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
    GLES20.glUseProgram(program);
    GLES20.glEnableVertexAttribArray(posHandle);
    GLES20.glEnableVertexAttribArray(normalHandle);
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
