package com.kindred.codlings;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

public final class Genome {
    private Genome() {}
    public static String normalize(String value) { return value.replaceAll("\\s+", ""); }
    public static boolean valid(String value) {
        if (!value.matches("[0-9]{12}|[0-9]{13}")) return false;
        int sum=0;
        for(int i=value.length()-2, weight=3;i>=0;i--,weight=4-weight)
            sum+=(value.charAt(i)-'0')*weight;
        return (10-(sum%10))%10 == value.charAt(value.length()-1)-'0';
    }
    public static String hash(List<String> codes,String genre,String gender) {
        try {
            TreeSet<String> sorted=new TreeSet<>();
            for(String code:codes) sorted.add((code.length()==12?"UPC-A:":"EAN-13:")+normalize(code));
            String payload="codlings-genome-v1|"+genre+"|"+gender+"|"+String.join("|",sorted);
            byte[] digest=MessageDigest.getInstance("SHA-256").digest(payload.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb=new StringBuilder();
            for(byte b:digest) sb.append(String.format(Locale.US,"%02x",b&255));
            return sb.toString();
        } catch(Exception e) { throw new IllegalStateException(e); }
    }
    public static int trait(String genome,int index,int max) {
        return Integer.parseInt(genome.substring(index*2,index*2+2),16)%max;
    }
}
