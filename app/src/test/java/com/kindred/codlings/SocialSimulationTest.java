package com.kindred.codlings;

import org.junit.Test;
import org.json.JSONObject;
import java.util.*;
import static org.junit.Assert.*;

public class SocialSimulationTest {
    private JSONObject resident(String id,String home) throws Exception {
        JSONObject c=new JSONObject();
        c.put("id",id);c.put("home",home);c.put("mood",50);c.put("care",1);
        return c;
    }
    @Test public void sameDayReplayDoesNotDoubleAdvance() throws Exception {
        JSONObject c=resident("abc","Biome");
        List<JSONObject> residents=Collections.singletonList(c);
        long now=100L*86400000L;
        assertEquals(1,SocialSimulation.advance(residents,now));
        int mood=c.getInt("mood");
        assertEquals(0,SocialSimulation.advance(residents,now));
        assertEquals(mood,c.getInt("mood"));
    }
    @Test public void catchesUpAtMostSevenDays() throws Exception {
        JSONObject c=resident("abc","Biome");
        c.put("lastSocialDay",10);
        assertEquals(7,SocialSimulation.advance(Collections.singletonList(c),100L*86400000L));
        assertEquals(100,c.getLong("lastSocialDay"));
    }
    @Test public void nurseryResidentsDoNotAdvance() throws Exception {
        JSONObject c=resident("abc","Nursery");
        assertEquals(0,SocialSimulation.advance(Collections.singletonList(c),100L*86400000L));
        assertEquals(50,c.getInt("mood"));
    }
    @Test public void deterministicForSameIndividualAndDay() throws Exception {
        JSONObject a=resident("abc","Biome"),b=resident("abc","Biome");
        long now=100L*86400000L;
        SocialSimulation.advance(Collections.singletonList(a),now);
        SocialSimulation.advance(Collections.singletonList(b),now);
        assertEquals(a.getInt("mood"),b.getInt("mood"));
    }
}
