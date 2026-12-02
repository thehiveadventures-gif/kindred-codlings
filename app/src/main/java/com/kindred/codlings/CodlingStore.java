package com.kindred.codlings;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Versioned, lossless local Codling snapshot; does not depend on Android APIs. */
public final class CodlingStore {
    public static final int VERSION=2;
    private CodlingStore() {}

    public static String encode(List<JSONObject> residents) throws JSONException {
        JSONArray entries=new JSONArray();
        Set<String> ids=new HashSet<>();
        for(JSONObject resident:residents) {
            if(resident==null)throw new JSONException("Null Codling");
            String id=resident.optString("id","");
            if(id.isEmpty()||!ids.add(id))throw new JSONException("Missing or duplicate Codling identity");
            entries.put(new JSONObject(resident.toString()));
        }
        JSONObject root=new JSONObject();
        root.put("version",VERSION);
        root.put("codlings",entries);
        return root.toString();
    }

    /** A corrupt or unsupported snapshot fails closed instead of silently erasing saves. */
    public static ArrayList<JSONObject> decode(String snapshot) throws JSONException {
        JSONObject root=new JSONObject(snapshot);
        if(root.getInt("version")!=VERSION)throw new JSONException("Unsupported save version");
        return decodeArray(root.getJSONArray("codlings"));
    }

    /** Reads original v1 raw JSON arrays without rewriting their identities. */
    public static ArrayList<JSONObject> decodeLegacy(String raw) throws JSONException {
        return decodeArray(new JSONArray(raw));
    }

    private static ArrayList<JSONObject> decodeArray(JSONArray entries) throws JSONException {
        ArrayList<JSONObject> result=new ArrayList<>();
        Set<String> ids=new HashSet<>();
        for(int i=0;i<entries.length();i++) {
            JSONObject c=entries.getJSONObject(i);
            String id=c.optString("id","");
            if(id.isEmpty()||!ids.add(id))throw new JSONException("Missing or duplicate Codling identity");
            if(!c.has("genome")||!c.has("home"))throw new JSONException("Incomplete Codling");
            result.add(c);
        }
        return result;
    }
}
