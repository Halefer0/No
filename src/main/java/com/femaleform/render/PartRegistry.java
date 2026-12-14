package com.femaleform.render;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.model.ModelPart;

/** Per-model-part routing; weak keys avoid retaining discarded player models. */
public final class PartRegistry {
    public enum Kind { BODY, JACKET, RIGHT_LEG, LEFT_LEG, RIGHT_PANTS, LEFT_PANTS }
    private static final Map<ModelPart, Kind> PARTS = new WeakHashMap<>();
    private PartRegistry() {}
    public static synchronized void register(ModelPart part, Kind kind) {
        if (part != null) PARTS.put(part, kind);
    }
    public static synchronized Kind kindOf(ModelPart part) { return PARTS.get(part); }
    public static synchronized void unregister(ModelPart part) { PARTS.remove(part); }
}
