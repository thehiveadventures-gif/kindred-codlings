package com.kindred.codlings;

import org.json.JSONObject;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public class CodlingTransactionTest {
    private ArrayList<JSONObject> initial() throws Exception {
        JSONObject c=new JSONObject(); c.put("id","original"); c.put("care",0);
        ArrayList<JSONObject> live=new ArrayList<>(); live.add(c); return live;
    }
    @Test public void failedWritePreservesOriginalIdentityAndValues() throws Exception {
        ArrayList<JSONObject> live=initial();
        JSONObject original=live.get(0);
        try {
            CodlingTransaction.commit(live, snapshot->snapshot.get(0).put("care",1),
                snapshot->{throw new IllegalStateException("disk full");});
            fail("Expected write failure");
        } catch (IllegalStateException expected) {
            assertEquals("disk full",expected.getMessage());
        }
        assertSame(original,live.get(0));
        assertEquals(0,live.get(0).getInt("care"));
    }
    @Test public void successfulWritePublishesOnlyAfterWriterReturns() throws Exception {
        ArrayList<JSONObject> live=initial();
        JSONObject original=live.get(0);
        final boolean[] wrote={false};
        CodlingTransaction.commit(live,snapshot->snapshot.get(0).put("care",2),
            snapshot->{assertSame(original,live.get(0));assertEquals(0,live.get(0).getInt("care"));
                assertEquals(2,snapshot.get(0).getInt("care"));wrote[0]=true;});
        assertTrue(wrote[0]);
        assertNotSame(original,live.get(0));
        assertEquals(2,live.get(0).getInt("care"));
    }
    @Test public void mutationFailureNeverCallsWriter() throws Exception {
        ArrayList<JSONObject> live=initial();
        final boolean[] wrote={false};
        try {
            CodlingTransaction.commit(live,snapshot->{snapshot.get(0).put("care",4);throw new IllegalArgumentException("invalid");},
                snapshot->wrote[0]=true);
            fail("Expected mutation failure");
        } catch(IllegalArgumentException expected) { }
        assertFalse(wrote[0]);
        assertEquals(0,live.get(0).getInt("care"));
    }
}
