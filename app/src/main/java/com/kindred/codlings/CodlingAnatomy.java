package com.kindred.codlings;

/** Stable, genome-derived anatomy. No Android or GL dependencies; safe to unit test. */
public final class CodlingAnatomy {
    public final float width, height, headScale, waistScale, footScale;
    public final int horns, eyes, limbs, silhouette;
    private CodlingAnatomy(float width,float height,float headScale,float waistScale,float footScale,
                           int horns,int eyes,int limbs,int silhouette) {
        this.width=width;this.height=height;this.headScale=headScale;
        this.waistScale=waistScale;this.footScale=footScale;
        this.horns=horns;this.eyes=eyes;this.limbs=limbs;this.silhouette=silhouette;
    }
    public static CodlingAnatomy fromGenome(String genome) {
        return new CodlingAnatomy(
            0.65f+Genome.trait(genome,3,35)/100f,
            0.8f+Genome.trait(genome,4,45)/100f,
            0.75f+Genome.trait(genome,10,51)/100f,
            0.65f+Genome.trait(genome,11,36)/100f,
            0.7f+Genome.trait(genome,12,51)/100f,
            Genome.trait(genome,5,4),
            1+Genome.trait(genome,7,3),
            2+Genome.trait(genome,8,3),
            Genome.trait(genome,13,4));
    }
    /** Cross-sectional body variation makes head, waist and lower anatomy visibly distinct. */
    public float radialScale(float normalizedY) {
        if(normalizedY>=0.65f) return headScale;
        if(normalizedY<=-0.65f) return footScale;
        if(normalizedY>=0.15f) {
            float t=(normalizedY-0.15f)/0.5f;
            t=t*t*(3f-2f*t);
            return waistScale+(headScale-waistScale)*t;
        }
        if(normalizedY<=-0.15f) {
            float t=(-normalizedY-0.15f)/0.5f;
            t=t*t*(3f-2f*t);
            return waistScale+(footScale-waistScale)*t;
        }
        return waistScale;
    }
}
