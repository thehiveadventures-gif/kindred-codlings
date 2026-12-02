package com.kindred.codlings;

import org.json.JSONObject;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class HabitatPolicyTest {
    private JSONObject resident(String home) throws Exception {
        JSONObject c=new JSONObject();c.put("home",home);return c;
    }
    @Test public void sanctuaryHasUnlimitedCapacity() throws Exception {
        List<JSONObject> residents=new ArrayList<>();
        for(int i=0;i<10;i++)residents.add(resident("Sanctuary"));
        assertTrue(HabitatPolicy.canMove(residents,resident("Biome"),"Sanctuary"));
    }
    @Test public void nurseryAndBiomeHaveFourSlots() throws Exception {
        List<JSONObject> residents=new ArrayList<>();
        for(int i=0;i<4;i++){residents.add(resident("Nursery"));residents.add(resident("Biome"));}
        assertFalse(HabitatPolicy.canMove(residents,resident("Sanctuary"),"Nursery"));
        assertFalse(HabitatPolicy.canMove(residents,resident("Sanctuary"),"Biome"));
        assertTrue(HabitatPolicy.canMove(residents,resident("Nursery"),"Nursery"));
    }
    @Test public void sanctuaryCanReturnWhenSlotAvailable() throws Exception {
        List<JSONObject> residents=new ArrayList<>();
        for(int i=0;i<3;i++)residents.add(resident("Biome"));
        assertTrue(HabitatPolicy.canMove(residents,resident("Sanctuary"),"Biome"));
        assertFalse(HabitatPolicy.canMove(residents,resident("Biome"),"Unknown"));
    }
}
