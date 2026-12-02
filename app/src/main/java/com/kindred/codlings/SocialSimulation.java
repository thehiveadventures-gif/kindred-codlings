package com.kindred.codlings;

import org.json.JSONObject;
import java.util.*;

public final class SocialSimulation {
    private SocialSimulation() {}
    public static int advance(List<JSONObject> residents, long nowMillis) {
        int changes=0;
        // Only residents of the biome participate; interactions are replay-safe per UTC day.
        long day=86400000L;
        for(JSONObject c:residents) {
            if(!"Biome".equals(c.optString("home")))continue;
            long last=c.optLong("lastSocialDay",-1);
            long today=nowMillis/day;
            if(last>today)continue; // Clock rollback must not replay or move the checkpoint backward.
            if(last<0)last=today-1;
            long steps=Math.min(7,Math.max(0,today-last));
            for(long d=today-steps+1;d<=today;d++) {
                int mood=c.optInt("mood",50);
                long seed=((long)c.optString("id").hashCode()*1103515245L)^(d*2654435761L);
                Random rng=new Random(seed);
                mood=Math.max(0,Math.min(100,mood+rng.nextInt(13)-6+(c.optInt("care")>0?1:0)));
                try { c.put("mood",mood); c.put("lastSocialEvent", rng.nextBoolean() ? "Explored the biome" : "Rested in a quiet corner"); } catch(Exception e) { throw new IllegalStateException(e); }
                changes++;
            }
            try {c.put("lastSocialDay",today);}catch(Exception e){throw new IllegalStateException(e);}
        }
        return changes;
    }
}
