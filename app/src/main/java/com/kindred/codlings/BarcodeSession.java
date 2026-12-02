package com.kindred.codlings;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/** Validated, stable multi-scan session; duplicate scans never change DNA. */
public final class BarcodeSession {
    private BarcodeSession() {}

    public static List<String> parse(String text) {
        LinkedHashSet<String> codes=new LinkedHashSet<>();
        if(text==null || text.trim().isEmpty())return new ArrayList<>();
        for(String raw:text.split("[,;\\n\\r]+")) {
            String value=Genome.normalize(raw);
            if(value.isEmpty())continue;
            if(!Genome.valid(value))throw new IllegalArgumentException("Invalid UPC-A/EAN-13 barcode or checksum: "+value);
            codes.add(value);
        }
        return new ArrayList<>(codes);
    }

    public static String append(String existing,String scanned) {
        String code=Genome.normalize(scanned);
        if(!Genome.valid(code))throw new IllegalArgumentException("Invalid UPC-A/EAN-13 barcode or checksum: "+code);
        List<String> codes=parse(existing);
        if(!codes.contains(code))codes.add(code);
        return String.join("\n",codes);
    }
}
