package com.divinerpgextended.wanderer;

import net.minecraft.item.Item;

import com.divinerpgextended.boss.Boss;
import com.divinerpgextended.gear.DivineSet;

/**
 * Minor perks of the minimal version. The donor is a full Divine armor set (helmet, chestplate, leggings, boots),
 * a perk may have several suitable sets.
 */
public enum Perk {

    FIRE_PROTECTION(Boss.KING_OF_SCORCHERS, DivineSet.INFERNO.pieces(), DivineSet.NETHERITE.pieces(), DivineSet.BEDROCK.pieces()),

    /** Black End armor only (not the colors) or bedrock. */
    EXPLOSION_PROTECTION(Boss.WATCHER, DivineSet.ENDER.pieces(), DivineSet.BEDROCK.pieces()),

    WATER_BREATHING(Boss.CARCINUS, DivineSet.KRAKEN.pieces()),

    POISON_RESISTANCE(Boss.JUNGLE_DRAMCRYX, DivineSet.JUNGLE.pieces()),

    WITHER_PROTECTION(null, DivineSet.WITHER_REAPER.pieces()),

    /** Digging underwater without slowdown and underwater vision. */
    AQUA_MINER(Boss.CARCINUS, DivineSet.AQUASTRIVE.pieces()),

    /** Slows hostile mobs around. */
    COLD_AURA(Boss.SNOW_GLACON, DivineSet.FROZEN.pieces()),

    /** Warmth: Iceika cold is harmless (as in the Santa set). */
    WARMTH(Boss.LICH_KING, DivineSet.SANTA.pieces()),

    /** Satiety (donor - the skeleton set): hunger drains twice as slowly, you do not die of hunger, you can run even when hungry ({@link Satiety}). */
    SATIETY(null, DivineSet.SKELEMAN.pieces()),

    /** Night Reaper: +20% damage at night (Jack o'Man set). */
    NIGHT_REAPER(null, DivineSet.JACK_O_MAN.pieces()),

    /** Regeneration (Vemos set): health grows by itself. Since 0.99.114 - only the R8 Crown ({@link com.divinerpgextended.wanderer.ArmorCrown}). */
    REGENERATION(Boss.RAGLOK, DivineSet.VEMOS.pieces()),

    /** Arcana Flow (Korma set): arcana regenerates faster, arcane damage x2. Since 0.99.114 - only the R8 Crown. */
    ARCANA_FLOW(Boss.WRECK, DivineSet.KORMA.pieces()),

    /** Angelic Flight (Angelic set). Does not work in the dream (in Vethea). Since 0.99.114 - only the R8 Crown. */
    ANGEL_FLIGHT(Boss.LADY_LUNA, DivineSet.ANGELIC.pieces()),

    /** Light Step (Shadow set): speed x{@link PerkEffects#SWIFT_SPEED} and a high step of one block up. */
    SWIFTNESS(null, DivineSet.SHADOW.pieces()),

    /** Miner (Terran set): Haste II. */
    MINING_HASTE(null, DivineSet.TERRAN.pieces()),

    /** Marksman (corrupted set): projectiles are stronger. */
    MARKSMAN(null, DivineSet.CORRUPTED.pieces()),

    /** Deflection (arlemite set): projectiles are weaker. */
    ARROW_GUARD(null, DivineSet.ARLEMITE.pieces()),

    /** Firm stance (rupee set of any color, one color per set): mob hits are weaker. */
    BLOW_GUARD(null, DivineSet.RUPEE.variants()),

    /** Soft landing (elite realmite set): no fall damage. Before 0.99.99 it was built into every Wanderer tier. */
    SOFT_LANDING(null, DivineSet.ELITE_REALMITE.pieces());

    /** The boss whose kill unlocks the perk, or null. */
    public final Boss unlock;
    /** Suitable donor sets: [variant][helmet, chestplate, leggings, boots]. */
    private final Item[][] donorSets;

    Perk(Boss unlock, Item[]... donorSets) {
        this.unlock = unlock;
        this.donorSets = donorSets;
    }

    /** A property of the R8 Crown, not a minor perk: it cannot be put in slots, and does not work from old armor. */
    public boolean crown() {
        return this == REGENERATION || this == ARCANA_FLOW || this == ANGEL_FLIGHT;
    }

    public String langKey() {
        return "dre.perk." + name().toLowerCase();
    }

    /** The first suitable donor set [helmet, chestplate, leggings, boots] (for NEI). */
    public Item[] donorSet() {
        return donorSets[0];
    }

    public boolean matchesDonor(Item[] pieces) {
        for (Item[] set : donorSets) {
            boolean ok = true;
            for (int i = 0; i < 4; i++) {
                if (pieces[i] != set[i]) {
                    ok = false;
                    break;
                }
            }
            if (ok) return true;
        }
        return false;
    }

    public static Perk byDonor(Item[] pieces) {
        for (Perk p : values()) {
            if (p.matchesDonor(pieces)) return p;
        }
        return null;
    }

    private static final java.util.Map<String, Perk> BY_NAME = new java.util.HashMap<String, Perk>();

    static {
        for (Perk p : values()) BY_NAME.put(p.name(), p);
    }

    /** The perk by its name or null (a lookup, not valueOf with an exception for unknown names). */
    public static Perk byName(String name) {
        return BY_NAME.get(name);
    }
}
