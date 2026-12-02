package com.kindred.codlings;

import java.util.List;
import org.json.JSONObject;

/** Centralized occupancy rules for Nursery, Biome and long-term Sanctuary. */
public final class HabitatPolicy {
    private HabitatPolicy() {}
    public static final int NURSERY_LIMIT=4, BIOME_LIMIT=4;
    public static boolean validHome(String home) {
        return "Nursery".equals(home)||"Biome".equals(home)||"Sanctuary".equals(home);
    }
    public static int count(List<JSONObject> residents, String home) {
        int n=0;
        for(JSONObject c:residents)if(home.equals(c.optString("home")))n++;
        return n;
    }
    public static boolean canMove(List<JSONObject> residents, JSONObject codling, String destination) {
        if(!validHome(destination))return false;
        if(destination.equals(codling.optString("home")))return true;
        int limit="Nursery".equals(destination)?NURSERY_LIMIT:
                  "Biome".equals(destination)?BIOME_LIMIT:Integer.MAX_VALUE;
        return count(residents,destination)<limit;
    }
}
