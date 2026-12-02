package com.kindred.codlings;

import android.content.Context;
import java.util.Collections;
import org.json.JSONObject;

/** Compatibility adapter; every surface now uses the same world renderer. */
public final class Codling3DView extends SceneView {
  public Codling3DView(Context context, String genome) {
    this(context, genome, false);
  }

  public Codling3DView(Context context, String genome, boolean biome) {
    super(context, Collections.singletonList(resident(genome)), biome, false, null);
  }

  private static JSONObject resident(String genome) {
    JSONObject c = new JSONObject();
    try {
      c.put("id", "preview").put("genome", genome).put("genre", "Fantasy").put("stage", 1);
    } catch (Exception e) {
      throw new IllegalArgumentException(e);
    }
    return c;
  }
}
