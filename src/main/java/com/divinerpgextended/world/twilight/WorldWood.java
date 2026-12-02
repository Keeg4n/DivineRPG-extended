package com.divinerpgextended.world.twilight;

import net.divinerpg.utils.blocks.ArcanaBlocks;
import net.divinerpg.utils.blocks.IceikaBlocks;
import net.divinerpg.utils.blocks.VanillaBlocks;
import net.minecraft.block.Block;

/**
 * Wood of the Divine worlds: divine (overworld), frozen (Iceika), eucalyptus (Arcana) and five twilight ones (in the order of
 * {@link TwilightWorld#meta}). Number = meta of the world's stick: new ones only at the end. World sticks go into the handles of weapons and tools of their world, into bows, arrows and torches.
 */
public enum WorldWood {

    DIVINE, FROZEN, EUCALYPTUS, EDEN, WILDWOOD, APALACHIA, SKYTHERN, MORTUM;

    public String key() {
        return name().toLowerCase();
    }

    public Block planks() {
        switch (this) {
            case DIVINE: return VanillaBlocks.divinePlanks;
            case FROZEN: return IceikaBlocks.frozenPlanks;
            case EUCALYPTUS: return ArcanaBlocks.eucalyptusPlank;
            default: return twilight().planks();
        }
    }

    /** The twilight dimension of this wood or null. */
    public TwilightWorld twilight() {
        return ordinal() >= EDEN.ordinal() ? TwilightWorld.byMeta(ordinal() - EDEN.ordinal()) : null;
    }

    public static WorldWood of(TwilightWorld w) {
        return values()[EDEN.ordinal() + w.meta];
    }

    public static WorldWood byMeta(int meta) {
        return values()[Math.max(0, Math.min(meta, values().length - 1))];
    }
}
