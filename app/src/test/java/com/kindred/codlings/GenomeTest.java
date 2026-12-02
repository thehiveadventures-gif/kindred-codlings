package com.kindred.codlings;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class GenomeTest {
    @Test public void upcAndEanChecksums() {
        assertTrue(Genome.valid("036000291452"));
        assertTrue(Genome.valid("4006381333931"));
        assertFalse(Genome.valid("036000291453"));
        assertFalse(Genome.valid("4006381333932"));
        assertFalse(Genome.valid("123"));
    }
    @Test public void deterministicOrderAndDuplicates() {
        String a=Genome.hash(Arrays.asList("036000291452","4006381333931"),"Fantasy","Female");
        String b=Genome.hash(Arrays.asList("4006381333931","036000291452","036000291452"),"Fantasy","Female");
        assertEquals(a,b);
        assertEquals(64,a.length());
    }
    @Test public void genreAndGenderChangeGenome() {
        String a=Genome.hash(Collections.singletonList("036000291452"),"Fantasy","Female");
        assertNotEquals(a,Genome.hash(Collections.singletonList("036000291452"),"Horror","Female"));
        assertNotEquals(a,Genome.hash(Collections.singletonList("036000291452"),"Fantasy","Male"));
    }
    @Test public void traitStableAndBounded() {
        String g=Genome.hash(Collections.singletonList("036000291452"),"Fantasy","Female");
        for(int i=0;i<10;i++){int t=Genome.trait(g,i,17);assertTrue(t>=0&&t<17);assertEquals(t,Genome.trait(g,i,17));}
    }
}
