package com.kindred.codlings;

/** Deterministic bounded motion paths; no clock or Android dependencies. */
public final class CodlingMotion {
    private CodlingMotion() {}
    /** Periodic horizontal wander in model-space; stable across render frame rates. */
    public static float wanderX(String genome, float seconds) {
        if (!Float.isFinite(seconds)) return 0f;
        int phase=Genome.trait(genome, 12, 360);
        float speed=0.35f+Genome.trait(genome, 13, 40)/100f;
        return (float)(0.35*Math.sin(seconds*speed+Math.toRadians(phase)));
    }
    /** Smooth, bounded alternating step movement; 0 for idle showcase. */
    public static float footSwing(float seconds, int limbIndex) {
        if (!Float.isFinite(seconds)) return 0f;
        return (float)(0.12*Math.sin(seconds*3.5+(limbIndex%2)*Math.PI));
    }
}
