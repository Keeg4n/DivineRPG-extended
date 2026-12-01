package com.divinerpgextended.realm;

import net.divinerpg.utils.config.ConfigurationHelper;
import net.minecraft.world.World;

/**
 * The worlds of the game: the three vanilla ones and the Divine dimensions. The one place that reads the dimension ids: the vanilla ones
 * are fixed, the Divine ones come from Divine's config ({@link ConfigurationHelper}, read on every call - it is loaded in preInit).
 * Divine registers each of its ids as a dimension, so no two realms share an id while the game runs.
 * <p>
 * Not saved anywhere: the order is free (progression order, the same as the bestiary chapters).
 */
public enum Realm {

    OVERWORLD, NETHER, END, ICEIKA, EDEN, WILDWOOD, APALACHIA, SKYTHERN, MORTUM, ARCANA, VETHEA;

    /** The dimension id. */
    public int dimension() {
        switch (this) {
            case OVERWORLD: return 0;
            case NETHER: return -1;
            case END: return 1;
            case ICEIKA: return ConfigurationHelper.iceika;
            case EDEN: return ConfigurationHelper.eden;
            case WILDWOOD: return ConfigurationHelper.wildwood;
            case APALACHIA: return ConfigurationHelper.apalachia;
            case SKYTHERN: return ConfigurationHelper.skythern;
            case MORTUM: return ConfigurationHelper.mortum;
            case ARCANA: return ConfigurationHelper.arcana;
            default: return ConfigurationHelper.vethea;
        }
    }

    /** Whether the dimension id is this realm. */
    public boolean is(int dim) {
        return dim == dimension();
    }

    /** Whether the world is this realm (by its provider's id, as world.provider.dimensionId). */
    public boolean is(World w) {
        return w.provider.dimensionId == dimension();
    }

    /** Eden, Wildwood, Apalachia, Skythern, Mortum. */
    public boolean twilight() {
        return this == EDEN || this == WILDWOOD || this == APALACHIA || this == SKYTHERN || this == MORTUM;
    }

    /** A Divine dimension: Iceika, the twilight worlds, Arcana, Vethea. */
    public boolean divine() {
        return ordinal() >= ICEIKA.ordinal();
    }

    /** The realm of a dimension id, null - a dimension of another mod. */
    public static Realm of(int dim) {
        for (Realm r : values()) if (r.is(dim)) return r;
        return null;
    }

    public static Realm of(World w) {
        return of(w.provider.dimensionId);
    }

    /** Overworld, Nether or End. */
    public static boolean isVanilla(int dim) {
        Realm r = of(dim);
        return r != null && !r.divine();
    }

    public static boolean isTwilight(int dim) {
        Realm r = of(dim);
        return r != null && r.twilight();
    }

    public static boolean isDivine(int dim) {
        Realm r = of(dim);
        return r != null && r.divine();
    }
}
