package com.kindred.codlings;

import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

/** Writes a detached candidate before publishing it to the live collection. */
public final class CodlingTransaction {
    private CodlingTransaction() {}
    public interface Writer { void write(List<JSONObject> candidate) throws Exception; }
    public interface Mutation { void apply(List<JSONObject> candidate) throws Exception; }

    public static boolean commit(List<JSONObject> live, Mutation mutation, Writer writer) throws Exception {
        ArrayList<JSONObject> candidate = new ArrayList<>();
        for (JSONObject resident : live) candidate.add(new JSONObject(resident.toString()));
        mutation.apply(candidate);
        // The writer may fail; the original collection must remain untouched.
        writer.write(candidate);
        live.clear();
        live.addAll(candidate);
        return true;
    }
}
