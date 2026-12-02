package com.kindred.codlings;

import org.junit.Test;
import java.util.Collections;
import static org.junit.Assert.*;

public class CodlingMotionTest {
    private final String genome=Genome.hash(Collections.singletonList("036000291452"),"Fantasy","Female");
    @Test public void wanderIsDeterministicAndBounded() {
        for(float t=0;t<1000;t+=0.75f) {
            float x=CodlingMotion.wanderX(genome,t);
            assertTrue(Float.isFinite(x));
            assertTrue(Math.abs(x)<=0.351f);
            assertEquals(x,CodlingMotion.wanderX(genome,t),0f);
        }
    }
    @Test public void stepsAreAlternatingAndBounded() {
        for(float t=0;t<30;t+=0.17f) {
            float left=CodlingMotion.footSwing(t,0),right=CodlingMotion.footSwing(t,1);
            assertEquals(-left,right,0.00001f);
            assertTrue(Math.abs(left)<=0.121f);
        }
    }
    @Test public void invalidTimeCannotGenerateNanGeometry() {
        assertEquals(0f,CodlingMotion.wanderX(genome,Float.NaN),0f);
        assertEquals(0f,CodlingMotion.footSwing(Float.POSITIVE_INFINITY,1),0f);
    }
}
