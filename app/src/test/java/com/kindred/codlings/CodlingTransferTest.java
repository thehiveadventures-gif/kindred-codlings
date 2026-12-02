package com.kindred.codlings;

import java.util.ArrayList;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class CodlingTransferTest {
    private JSONObject codling(String id, String home, int stage) throws Exception {
        return new JSONObject().put("id",id).put("home",home).put("stage",stage).put("care",9);
    }
    @Test public void firstEvolutionIsDetachedAndIdempotent() throws Exception {
        ArrayList<JSONObject> original=new ArrayList<>();
        JSONObject newborn=codling("a","Nursery",0);
        original.add(newborn);
        ArrayList<JSONObject> moved=CodlingTransfer.prepare(original,newborn,"Biome");
        assertEquals("Nursery",newborn.getString("home"));
        assertEquals(0,newborn.getInt("stage"));
        assertEquals("Biome",moved.get(0).getString("home"));
        assertEquals(1,moved.get(0).getInt("stage"));
        assertEquals(9,moved.get(0).getInt("care"));
        ArrayList<JSONObject> replay=CodlingTransfer.prepare(moved,moved.get(0),"Biome");
        assertEquals(1,replay.get(0).getInt("stage"));
        assertEquals("a",replay.get(0).getString("id"));
    }
    @Test public void rejectedMoveLeavesOriginalUntouched() throws Exception {
        ArrayList<JSONObject> residents=new ArrayList<>();
        JSONObject selected=codling("a","Nursery",0);residents.add(selected);
        for(int i=0;i<4;i++)residents.add(codling("b"+i,"Biome",1));
        try {CodlingTransfer.prepare(residents,selected,"Biome");fail("Expected full biome");}
        catch(IllegalArgumentException expected) {}
        assertEquals("Nursery",selected.getString("home"));
        assertEquals(0,selected.getInt("stage"));
        assertEquals(5,residents.size());
    }
    @Test public void unrelatedOrInvalidSelectionCannotTransfer() throws Exception {
        ArrayList<JSONObject> residents=new ArrayList<>();
        residents.add(codling("a","Nursery",0));
        try {CodlingTransfer.prepare(residents,codling("other","Nursery",0),"Biome");fail();}
        catch(IllegalArgumentException expected) {}
        try {CodlingTransfer.prepare(residents,residents.get(0),"Unknown");fail();}
        catch(IllegalArgumentException expected) {}
    }
}
