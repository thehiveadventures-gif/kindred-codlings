package com.kindred.codlings;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import java.util.ArrayList;
import static org.junit.Assert.*;

public class CodlingStoreTest {
    private JSONObject codling(String id) throws Exception {
        return new JSONObject().put("id",id).put("genome","0123456789abcdef")
            .put("home","Biome").put("care",4).put("stage",1)
            .put("mood",77).put("lastSocialDay",123)
            .put("lastSocialEvent","Explored the biome");
    }
    @Test public void versionedRoundTripPreservesIdentityAndSimulation() throws Exception {
        ArrayList<JSONObject> input=new ArrayList<>();
        input.add(codling("persistent-1"));
        ArrayList<JSONObject> restored=CodlingStore.decode(CodlingStore.encode(input));
        assertEquals("persistent-1",restored.get(0).getString("id"));
        assertEquals(123,restored.get(0).getInt("lastSocialDay"));
        assertEquals(77,restored.get(0).getInt("mood"));
        assertEquals("Explored the biome",restored.get(0).getString("lastSocialEvent"));
        assertEquals(4,restored.get(0).getInt("care"));
    }
    @Test public void legacyArrayMigratesWithoutChangingId() throws Exception {
        JSONArray old=new JSONArray().put(codling("legacy-id"));
        assertEquals("legacy-id",CodlingStore.decodeLegacy(old.toString()).get(0).getString("id"));
    }
    @Test public void rejectsDuplicateIdentity() throws Exception {
        ArrayList<JSONObject> duplicate=new ArrayList<>();
        duplicate.add(codling("same"));duplicate.add(codling("same"));
        try { CodlingStore.encode(duplicate);fail("Duplicate should fail"); }
        catch(JSONException expected) {}
    }
    @Test public void rejectsUnsupportedVersion() throws Exception {
        try {CodlingStore.decode("{\"version\":99,\"codlings\":[]}");fail("Unsupported version");}
        catch(JSONException expected) {}
    }
    @Test public void rejectsMalformedLegacyWithoutDiscarding() throws Exception {
        try {CodlingStore.decodeLegacy("[{\"id\":\"incomplete\"}]");fail("Incomplete save");}
        catch(JSONException expected) {}
    }
}
