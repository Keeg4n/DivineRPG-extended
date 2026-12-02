package com.divinerpgextended.wanderer;

import net.divinerpg.utils.items.TwilightItemsOther;
import net.minecraft.item.Item;

import com.divinerpgextended.boss.Boss;
import com.divinerpgextended.gear.DivineSet;

/**
 * Tempering tiers of Wanderer armor R2-R7: each twilight world adds its own tier. The donor is a full armor set of the world,
 * the fuel is the world's stones, the requirement is the world's boss.
 */
public enum ArmorTier {

    R2_EDEN(2, Boss.CADILLION_EDEN, DivineSet.EDEN),
    R3_WILDWOOD(3, Boss.CADILLION_WILDWOOD, DivineSet.WILDWOOD),
    R4_APALACHIA(4, Boss.CADILLION_APALACHIA, DivineSet.APALACHIA),
    R5_SKYTHERN(5, Boss.CADILLION_SKYTHERN, DivineSet.SKYTHERN),
    R6_MORTUM(6, Boss.TWILIGHT_DEMON, DivineSet.MORTUM),
    R7_HALITE(7, Boss.KAROT, DivineSet.HALITE);

    public final int tier;
    public final Boss boss;
    /** The donor: the full armor set of the world. */
    public final DivineSet donor;

    ArmorTier(int tier, Boss boss, DivineSet donor) {
        this.tier = tier;
        this.boss = boss;
        this.donor = donor;
    }

    /** [helmet, chestplate, leggings, boots] */
    public Item[] donorSet() {
        return donor.pieces();
    }

    public Item fuel() {
        switch (this) {
            case R2_EDEN:
                return TwilightItemsOther.edenGem;
            case R3_WILDWOOD:
                return TwilightItemsOther.wildwoodGem;
            case R4_APALACHIA:
                return TwilightItemsOther.apalachiaGem;
            case R5_SKYTHERN:
                return TwilightItemsOther.skythernGem;
            case R6_MORTUM:
                return TwilightItemsOther.mortumGem;
            default:
                return TwilightItemsOther.mortumChunk;
        }
    }

    /** The tier the upgrade from the current one leads to, or null. */
    public static ArmorTier next(int currentTier) {
        for (ArmorTier t : values()) if (t.tier == currentTier + 1) return t;
        return null;
    }
}
