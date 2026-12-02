package com.kindred.codlings;

import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;

/** Produces a detached transfer snapshot; callers persist before replacing live state. */
public final class CodlingTransfer {
    private CodlingTransfer() {}

    public static ArrayList<JSONObject> prepare(List<JSONObject> residents, JSONObject selected, String destination) throws Exception {
        int index = residents.indexOf(selected);
        if (index < 0) throw new IllegalArgumentException("Codling is not in this collection");
        if (!HabitatPolicy.canMove(residents, selected, destination))
            throw new IllegalArgumentException("Destination is full or invalid");
        ArrayList<JSONObject> copy = new ArrayList<>(residents);
        JSONObject updated = new JSONObject(selected.toString());
        updated.put("home", destination);
        if ("Biome".equals(destination) && updated.optInt("stage") == 0)
            updated.put("stage", 1);
        copy.set(index, updated);
        return copy;
    }
}
