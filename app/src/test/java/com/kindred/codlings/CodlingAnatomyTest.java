package com.kindred.codlings;

import org.junit.Test;
import java.util.Collections;
import static org.junit.Assert.*;

public class CodlingAnatomyTest {
    private String genome(String barcode) {
        return Genome.hash(Collections.singletonList(barcode),"Fantasy","Female");
    }
    @Test public void anatomyIsDeterministic() {
        CodlingAnatomy a=CodlingAnatomy.fromGenome(genome("036000291452"));
        CodlingAnatomy b=CodlingAnatomy.fromGenome(genome("036000291452"));
        assertEquals(a.width,b.width,0f);
        assertEquals(a.height,b.height,0f);
        assertEquals(a.radialScale(0.8f),b.radialScale(0.8f),0f);
        assertEquals(a.horns,b.horns);
    }
    @Test public void geometryWithinSafeRanges() {
        CodlingAnatomy a=CodlingAnatomy.fromGenome(genome("036000291452"));
        assertTrue(a.width>=0.65f && a.width<=0.99f);
        assertTrue(a.height>=0.8f && a.height<=1.24f);
        assertTrue(a.eyes>=1 && a.eyes<=3);
        assertTrue(a.limbs>=2 && a.limbs<=4);
        for(float y=-1f;y<=1f;y+=0.1f) {
            float r=a.radialScale(y);
            assertTrue(Float.isFinite(r) && r>=0.65f && r<=1.25f);
        }
    }
    @Test public void headAndWaistCanHaveDifferentShapes() {
        CodlingAnatomy a=CodlingAnatomy.fromGenome(genome("036000291452"));
        assertEquals(a.headScale,a.radialScale(0.9f),0f);
        assertEquals(a.waistScale,a.radialScale(0f),0f);
        assertEquals(a.footScale,a.radialScale(-0.9f),0f);
    }
}
