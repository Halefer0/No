package com.femaleform.geometry;

/** Pixel-space profile curves adapted from the original Female Form profile model. */
public final class Profile {
    private final float waist, hips, waistY;
    private Profile(float waist, float hips, float waistY) {
        this.waist=waist; this.hips=hips; this.waistY=waistY;
    }
    public static Profile of(float waist, float hips, float waistY) {
        float w=clamp(waist)*1.25F, h=clampMassify(hips);
        if (w < 0.01F && h < 0.01F) return new Profile(0,0,6);
        return new Profile(w,h,6F+(clamp(waistY)-0.5F)*3F);
    }
    public float halfWidth(float y) { return 4F-waist*waistCurve(y)+hips*hipCurve(y); }
    public float thighExtra(float y) { return hips*(1F-smooth(clamp(y/7F))); }
    private float waistCurve(float y) {
        float radius=Math.max(0.5F,Math.min(3.75F,12F-waistY));
        float t=(y-waistY)/radius;
        return t<=-1F||t>=1F?0F:0.5F*(1F+(float)Math.cos(Math.PI*t));
    }
    private float hipCurve(float y) { return smooth(clamp((y-(waistY+0.25F))/Math.max(0.5F,12F-(waistY+0.25F)))); }
    private static float smooth(float x) { return x*x*(3F-2F*x); }
    private static float clampMassify(float x) { return Math.max(0F, Math.min(2.5F, x)); }\n    private static float clamp(float x) { return Math.max(0F,Math.min(1F,x)); }
}
