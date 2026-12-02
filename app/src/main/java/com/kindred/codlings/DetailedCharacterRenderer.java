package com.kindred.codlings;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.*;
import java.io.IOException;
import java.nio.*;
import java.util.*;
import org.json.JSONObject;

/** Native mobile skinning, facial shapes, textured materials and studio lighting. */
final class DetailedCharacterRenderer {
  private static CharacterGeometry.Source source;
  private final List<Model> models = new ArrayList<>();
  private final int program, texture;
  private final int[] attributes = new int[8];
  private final float[] palette = new float[CharacterGeometry.BONES * 16];
  private final float[][] global = new float[CharacterGeometry.BONES][16];
  private final float[] local = new float[16];
  private final int vp, world, skin, cloth, accent, eye, bones, blink, smile, camera;
  static final String VERTEX =
      "attribute vec3 aPosition,aNormal,aBlink,aSmile;attribute vec2 aUv;"
          + "attribute vec4 aBones,aWeights;attribute float aMaterial;"
          + "uniform mat4 uVp,uWorld,uBones[20];uniform float uBlink,uSmile;"
          + "varying vec3 vNormal,vWorld;varying vec2 vUv;varying float vMaterial;"
          + "void main(){mat4 s=uBones[int(aBones.x)]*aWeights.x+uBones[int(aBones.y)]*aWeights.y"
          + "+uBones[int(aBones.z)]*aWeights.z+uBones[int(aBones.w)]*aWeights.w;"
          + "vec4 p=uWorld*s*vec4(aPosition+aBlink*uBlink+aSmile*uSmile,1.);"
          + "vWorld=p.xyz;vNormal=normalize(mat3(uWorld)*mat3(s)*aNormal);vUv=aUv;"
          + "vMaterial=aMaterial;gl_Position=uVp*p;}";
  static final String FRAGMENT =
      "precision mediump float;varying vec3 vNormal,vWorld;varying vec2 vUv;varying float"
          + " vMaterial;uniform vec4 uSkin,uCloth,uAccent,uEye;uniform vec3 uCamera;uniform"
          + " sampler2D uDetail;void main(){float m=floor(vMaterial+.5);vec3 base=uSkin.rgb;float"
          + " rough=.63,metal=0.,emit=0.;if(m>.5&&m<1.5){base=uCloth.rgb;rough=.83;}"
          + "if(m>1.5&&m<2.5){base=uCloth.rgb*.37;rough=.48;}"
          + "if(m>2.5&&m<3.5){base=mix(vec3(.30,.34,.38),uAccent.rgb,.22);rough=.27;metal=.85;}"
          + "if(m>3.5&&m<4.5){base=mix(uCloth.rgb*.18,vec3(.038,.024,.020),.7);rough=.53;}"
          + "if(m>4.5&&m<5.5){base=vec3(.86,.86,.79);rough=.24;}"
          + "if(m>5.5&&m<6.5){base=uEye.rgb;rough=.19;}"
          + "if(m>6.5&&m<7.5){base=vec3(.008,.010,.014);rough=.22;}"
          + "if(m>7.5&&m<8.5){base=uAccent.rgb*.73;rough=.46;metal=.3;}"
          + "if(m>8.5&&m<9.5){base=mix(vec3(.53,.43,.28),uSkin.rgb*.35,.35);rough=.45;}"
          + "if(m>9.5&&m<10.5){base=uAccent.rgb;emit=.7;rough=.25;}"
          + "if(m>10.5){base=mix(uSkin.rgb*.55,vec3(.30,.09,.085),.25);rough=.44;}float"
          + " tiling=m<.5?5.:m<3.5?18.:m<4.5?4.:3.;vec3"
          + " detail=texture2D(uDetail,vUv*tiling).rgb;float grain=detail.r-.5;"
          + "if(m<4.5)base*=1.+grain*(m<.5?.12:.23);"
          + "if(m>3.5&&m<4.5)base*=.8+.2*sin(vUv.x*520.);vec3"
          + " n=normalize(vNormal);if(!gl_FrontFacing)n=-n;"
          + "if(m<3.5)n=normalize(n+vec3(detail.g-.5,detail.b-.5,0.)*.09);vec3"
          + " l=normalize(vec3(-.55,.8,.9)),v=normalize(uCamera-vWorld),h=normalize(l+v);float"
          + " nl=max(dot(n,l),0.),nv=max(dot(n,v),0.);vec3"
          + " ambient=mix(vec3(.13,.16,.17),vec3(.30,.34,.40),n.y*.5+.5);float"
          + " fill=max(dot(n,normalize(vec3(.7,.25,-.6))),0.)*.20;vec3"
          + " diffuse=pow(max(base,vec3(.001)),vec3(2.2))*(ambient+vec3(1.10,1.02,.88)*nl+fill);float"
          + " spec=pow(max(dot(n,h),0.),mix(110.,12.,rough))*(.16+.72*metal);vec3"
          + " rim=vec3(.24,.39,.48)*pow(1.-nv,3.)*.25;vec3"
          + " col=diffuse+mix(vec3(1.),base,metal)*spec+rim+base*emit;"
          + "col=col/(col+vec3(.65));gl_FragColor=vec4(pow(max(col,vec3(0.)),vec3(.4545)),1.);}";

  DetailedCharacterRenderer(Context context, List<JSONObject> residents) throws IOException {
    synchronized (DetailedCharacterRenderer.class) {
      if (source == null)
        source =
            new CharacterGeometry.Source(context.getAssets().open("characters/anatomy-v1.knd"));
    }
    program = link(VERTEX, FRAGMENT);
    String[] names = {
      "aPosition", "aNormal", "aUv", "aBones", "aWeights", "aBlink", "aSmile", "aMaterial"
    };
    for (int i = 0; i < 8; i++) attributes[i] = GLES20.glGetAttribLocation(program, names[i]);
    vp = uniform("uVp");
    world = uniform("uWorld");
    skin = uniform("uSkin");
    cloth = uniform("uCloth");
    accent = uniform("uAccent");
    eye = uniform("uEye");
    bones = uniform("uBones[0]");
    blink = uniform("uBlink");
    smile = uniform("uSmile");
    camera = uniform("uCamera");
    int[] id = new int[1];
    GLES20.glGenTextures(1, id, 0);
    texture = id[0];
    GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture);
    try (java.io.InputStream input = context.getAssets().open("characters/surface-detail.png")) {
      Bitmap bitmap = BitmapFactory.decodeStream(input);
      if (bitmap == null) throw new IOException("Character material unavailable");
      GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0);
      bitmap.recycle();
    }
    GLES20.glTexParameteri(
        GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR);
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_REPEAT);
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_REPEAT);
    GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D);
    for (JSONObject c : residents) models.add(new Model(new CharacterGeometry(source, c)));
  }

  private int uniform(String name) {
    return GLES20.glGetUniformLocation(program, name);
  }

  int triangles(int index) {
    return models.get(index).geometry.indices.length / 3;
  }

  String signature(int index) {
    return models.get(index).geometry.signature;
  }

  void draw(
      int index,
      JSONObject c,
      CodlingAppearance appearance,
      SceneMotion.Pose pose,
      float time,
      float[] pv,
      float[] actor,
      float[] eyePosition) {
    Model m = models.get(index);
    CharacterGeometry g = m.geometry;
    float phase = time * (2.2f + CodlingLife.dna(c, 28, 15) / 10f);
    boolean sleeping = "sleep".equals(pose.action),
        sitting = "sit".equals(pose.action) || "rest".equals(pose.action);
    boolean reacting =
        c.optLong("reactionUntil") > System.currentTimeMillis() || "social".equals(pose.action);
    float gait = (float) Math.sin(phase * 3) * pose.speed;
    for (int i = 0; i < CharacterGeometry.BONES; i++) {
      Matrix.setIdentityM(local, 0);
      int parent = CharacterGeometry.PARENTS[i];
      float x = g.joints[i * 3], y = g.joints[i * 3 + 1], z = g.joints[i * 3 + 2];
      if (parent >= 0) {
        x -= g.joints[parent * 3];
        y -= g.joints[parent * 3 + 1];
        z -= g.joints[parent * 3 + 2];
      }
      if (i == 0) {
        y = sitting ? -.26f : Math.abs(gait) * .008f;
        if (sleeping) {
          y = .27f;
          x = .55f;
        }
      }
      Matrix.translateM(local, 0, x, y, z);
      if (i == 0 && sleeping) Matrix.rotateM(local, 0, 88, 0, 0, 1);
      if (i == 2) Matrix.rotateM(local, 0, (float) Math.sin(phase) * .75f, 1, 0, 0);
      if (i == 4) {
        Matrix.rotateM(local, 0, (float) Math.sin(phase * .27f) * 8, 0, 1, 0);
        Matrix.rotateM(local, 0, (float) Math.sin(phase * .41f) * 2, 0, 0, 1);
      }
      if (i == 5 || i == 8) {
        int side = i == 5 ? 1 : -1;
        Matrix.rotateM(local, 0, -side * (reacting ? 25 : 43), 0, 0, 1);
        Matrix.rotateM(
            local,
            0,
            side * gait * 19 + (reacting ? (float) Math.sin(phase * 2) * 14 : 0),
            1,
            0,
            0);
      }
      if (i == 6 || i == 9) Matrix.rotateM(local, 0, reacting ? 32 : 10, 1, 0, 0);
      if (i == 11 || i == 14)
        Matrix.rotateM(local, 0, sitting ? -78 : (i == 11 ? -1 : 1) * gait * 26, 1, 0, 0);
      if (i == 12 || i == 15)
        Matrix.rotateM(
            local, 0, sitting ? 84 : Math.max(0, (i == 12 ? 1 : -1) * gait) * 30, 1, 0, 0);
      if (i == 13 || i == 16)
        Matrix.rotateM(
            local, 0, sitting ? -6 : -(float) Math.max(0, (i == 13 ? 1 : -1) * gait) * 12, 1, 0, 0);
      if (i == 17) Matrix.rotateM(local, 0, (float) Math.sin(phase * .55f) * 12, 0, 1, 0);
      if (i == 18 || i == 19)
        Matrix.rotateM(
            local, 0, (i == 18 ? 1 : -1) * (9 + (float) Math.sin(phase * .65f) * 7), 0, 1, 0);
      if (parent < 0) System.arraycopy(local, 0, global[i], 0, 16);
      else Matrix.multiplyMM(global[i], 0, global[parent], 0, local, 0);
      System.arraycopy(global[i], 0, palette, i * 16, 16);
      Matrix.translateM(
          palette, i * 16, -g.joints[i * 3], -g.joints[i * 3 + 1], -g.joints[i * 3 + 2]);
    }
    GLES20.glUseProgram(program);
    GLES20.glUniformMatrix4fv(vp, 1, false, pv, 0);
    GLES20.glUniformMatrix4fv(world, 1, false, actor, 0);
    GLES20.glUniformMatrix4fv(bones, CharacterGeometry.BONES, false, palette, 0);
    GLES20.glUniform3fv(camera, 1, eyePosition, 0);
    float t = (time + (CodlingLife.dna(c, 2, 37) / 10f)) % 5.3f;
    GLES20.glUniform1f(blink, sleeping ? 1 : t < .16f ? (float) Math.sin(t / .16f * Math.PI) : 0);
    GLES20.glUniform1f(smile, reacting ? .75f : c.optInt("mood", 60) > 65 ? .28f : 0);
    float[] skinColor = {
      appearance.skin[0] * .55f + .12f,
      appearance.skin[1] * .55f + .10f,
      appearance.skin[2] * .55f + .10f,
      1
    };
    String genre = c.optString("genre");
    if (genre.equals("Demonic"))
      skinColor = new float[] {.40f + CodlingLife.dna(c, 1, 16) / 100f, .15f, .18f, 1};
    if (genre.equals("Modern") || genre.equals("Western") || genre.equals("Tactical")) {
      float tan = .46f + CodlingLife.dna(c, 1, 25) / 100f;
      skinColor = new float[] {tan, tan * .72f, tan * .56f, 1};
    }
    GLES20.glUniform4fv(skin, 1, skinColor, 0);
    float[] garment = CodlingAppearance.hsv((CodlingLife.dna(c, 1, 360) + 145) % 360, .48f, .32f);
    if (genre.equals("Angelic")) garment = new float[] {.70f, .72f, .63f, 1};
    if (genre.equals("Demonic")) garment = new float[] {.14f, .09f, .12f, 1};
    if (appearance.robot) garment = new float[] {.19f, .27f, .34f, 1};
    GLES20.glUniform4fv(cloth, 1, garment, 0);
    GLES20.glUniform4fv(accent, 1, appearance.accent, 0);
    GLES20.glUniform4fv(eye, 1, CodlingAppearance.hsv(CodlingLife.dna(c, 26, 360), .7f, .55f), 0);
    GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
    GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture);
    GLES20.glUniform1i(uniform("uDetail"), 0);
    GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, m.buffers[0]);
    int[] sizes = {3, 3, 2, 4, 4, 3, 3, 1};
    int offset = 0;
    for (int i = 0; i < 8; i++) {
      GLES20.glEnableVertexAttribArray(attributes[i]);
      GLES20.glVertexAttribPointer(
          attributes[i],
          sizes[i],
          GLES20.GL_FLOAT,
          false,
          CharacterGeometry.STRIDE * 4,
          offset * 4);
      offset += sizes[i];
    }
    GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, m.buffers[1]);
    GLES20.glDrawElements(GLES20.GL_TRIANGLES, g.indices.length, GLES20.GL_UNSIGNED_SHORT, 0);
    for (int attribute : attributes) GLES20.glDisableVertexAttribArray(attribute);
    GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
    GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0);
  }

  void release() {
    for (Model m : models) GLES20.glDeleteBuffers(2, m.buffers, 0);
    GLES20.glDeleteTextures(1, new int[] {texture}, 0);
    GLES20.glDeleteProgram(program);
  }

  static int link(String v, String f) {
    int vs = shader(GLES20.GL_VERTEX_SHADER, v),
        fs = shader(GLES20.GL_FRAGMENT_SHADER, f),
        p = GLES20.glCreateProgram();
    GLES20.glAttachShader(p, vs);
    GLES20.glAttachShader(p, fs);
    GLES20.glLinkProgram(p);
    int[] ok = new int[1];
    GLES20.glGetProgramiv(p, GLES20.GL_LINK_STATUS, ok, 0);
    if (ok[0] == 0) throw new IllegalStateException(GLES20.glGetProgramInfoLog(p));
    GLES20.glDeleteShader(vs);
    GLES20.glDeleteShader(fs);
    return p;
  }

  static int shader(int type, String code) {
    int s = GLES20.glCreateShader(type);
    GLES20.glShaderSource(s, code);
    GLES20.glCompileShader(s);
    int[] ok = new int[1];
    GLES20.glGetShaderiv(s, GLES20.GL_COMPILE_STATUS, ok, 0);
    if (ok[0] == 0) throw new IllegalStateException(GLES20.glGetShaderInfoLog(s));
    return s;
  }

  private static final class Model {
    final CharacterGeometry geometry;
    final int[] buffers = new int[2];

    Model(CharacterGeometry g) {
      geometry = g;
      GLES20.glGenBuffers(2, buffers, 0);
      FloatBuffer v =
          ByteBuffer.allocateDirect(g.vertices.length * 4)
              .order(ByteOrder.nativeOrder())
              .asFloatBuffer();
      v.put(g.vertices).position(0);
      ShortBuffer i =
          ByteBuffer.allocateDirect(g.indices.length * 2)
              .order(ByteOrder.nativeOrder())
              .asShortBuffer();
      i.put(g.indices).position(0);
      GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffers[0]);
      GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, g.vertices.length * 4, v, GLES20.GL_STATIC_DRAW);
      GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, buffers[1]);
      GLES20.glBufferData(
          GLES20.GL_ELEMENT_ARRAY_BUFFER, g.indices.length * 2, i, GLES20.GL_STATIC_DRAW);
      GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
      GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0);
    }
  }
}
