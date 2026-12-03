package com.kindred.codlings;

/** Coordinates belong to the versioned original illustration, never to a phone's pixels. */
public final class VillageMap {
  public static final class Place {
    public final String key, label, description;
    public final float left, top, right, bottom;
    private Place(String key, String label, String description, float l, float t, float r, float b) {
      this.key = key; this.label = label; this.description = description;
      left = l; top = t; right = r; bottom = b;
    }
  }

  public static final Place[] PLACES = {
    new Place("Sanctuary", "Sanctuary", "The observatory. Visit residents in the Sanctuary.", .38f, .10f, .64f, .27f),
    new Place("Nursery", "Nursery", "The glasshouse. Visit the four Nursery nests.", .045f, .205f, .365f, .375f),
    new Place("World", "Living Biomes", "The ancient tree portal. Enter the shared 3D Living Biome.", .66f, .19f, .97f, .375f),
    new Place("Collection", "Field Guide", "The archive. Meet your collection and read their stories.", .035f, .39f, .43f, .59f),
    new Place("Talk", "Companion Hearth", "The hearth. Talk with your Primary Codling.", .61f, .39f, .995f, .595f),
    new Place("Genesis", "Barcode Genesis", "The crystal pavilion. Awaken a Codling from a barcode.", .225f, .615f, .795f, .875f)
  };

  private VillageMap() {}

  public static Place forPage(String page) {
    if ("Journal".equals(page) || "Family".equals(page)) page = "Collection";
    if ("Profile".equals(page) || "Companion".equals(page)) page = "Talk";
    for (Place p : PLACES) if (p.key.equals(page)) return p;
    return PLACES[0];
  }
}
