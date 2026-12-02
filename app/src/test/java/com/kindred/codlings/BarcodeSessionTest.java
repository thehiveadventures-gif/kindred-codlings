package com.kindred.codlings;

import org.junit.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

public class BarcodeSessionTest {
    private static final String UPC="036000291452";
    private static final String EAN="4006381333931";

    @Test public void repeatedScansAreDeduplicated() {
        String once=BarcodeSession.append("",UPC);
        assertEquals(once,BarcodeSession.append(once,UPC));
        assertEquals(2,BarcodeSession.parse(BarcodeSession.append(once,EAN)).size());
    }

    @Test public void manualMultiScanPreservesOrderAndLeadingZeroes() {
        List<String> codes=BarcodeSession.parse(" "+UPC+"; "+EAN+"\n"+UPC);
        assertEquals(Arrays.asList(UPC,EAN),codes);
    }

    @Test public void invalidScanNeverEntersSession() {
        try { BarcodeSession.append(UPC,"036000291453");fail("Expected checksum failure"); }
        catch(IllegalArgumentException expected) { assertTrue(expected.getMessage().contains("checksum")); }
    }

    @Test public void emptyInputDoesNotCreateAnIndividual() {
        assertTrue(BarcodeSession.parse(" , ;\n ").isEmpty());
    }

    @Test public void orderIndependentGenomeAndDuplicateSafety() {
        String first=Genome.hash(BarcodeSession.parse(UPC+"\n"+EAN+"\n"+UPC),"Fantasy","Female");
        String second=Genome.hash(BarcodeSession.parse(EAN+"\n"+UPC),"Fantasy","Female");
        assertEquals(first,second);
    }
}
