package com.divinerpgextended.world.twilight;

import net.divinerpg.entities.twilight.EntityApalachiaCadillion;
import net.divinerpg.entities.twilight.EntityApalachiaGolem;
import net.divinerpg.entities.twilight.EntityApalachiaWarrior;
import net.divinerpg.entities.twilight.EntityEdenCadillion;
import net.divinerpg.entities.twilight.EntityEdenCori;
import net.divinerpg.entities.twilight.EntityGreenfeet;
import net.divinerpg.entities.twilight.EntityMortumCadillion;
import net.divinerpg.entities.twilight.EntityMortumDemon;
import net.divinerpg.entities.twilight.EntitySkythernArcher;
import net.divinerpg.entities.twilight.EntitySkythernCori;
import net.divinerpg.entities.twilight.EntitySkythernFiend;
import net.divinerpg.entities.twilight.EntitySkythernGolem;
import net.divinerpg.entities.twilight.EntitySoulSpider;
import net.divinerpg.entities.twilight.EntityVerek;
import net.divinerpg.entities.twilight.EntityWildwoodCadillion;
import net.divinerpg.entities.twilight.EntityWildwoodGolem;
import net.divinerpg.utils.blocks.TwilightBlocks;
import net.divinerpg.utils.blocks.VanillaBlocks;
import net.divinerpg.utils.items.TwilightItemsOther;
import net.divinerpg.utils.items.TwilightItemsWeapons;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.Item;

import com.divinerpgextended.gear.DivineSet;
import com.divinerpgextended.realm.Realm;
import com.divinerpgextended.registry.ModBlocks;

/**
 * Twilight dimensions for addon structures: world blocks, its souls and stones, mobs for guards and spawners. The order is the chain
 * of the worlds (Eden first).
 */
public enum TwilightWorld {

    EDEN(0), WILDWOOD(1), APALACHIA(2), SKYTHERN(3), MORTUM(4);

    /**
     * The saved number of the world: metadata of world keys, sanctum seals, Cadillion calls, time gears and guardian hearts, the Great
     * Cadillion's variant, the Wanderer's home. It equals the old ordinal; never change it.
     */
    public final int meta;

    /** The worlds with a Great Cadillion grove and a guardian (Mortum has the Demonic Circle instead). */
    public static final TwilightWorld[] GROVES = { EDEN, WILDWOOD, APALACHIA, SKYTHERN };

    TwilightWorld(int meta) {
        this.meta = meta;
    }

    /** The world with this saved number, null - none. */
    public static TwilightWorld byMeta(int meta) {
        for (TwilightWorld w : values()) if (w.meta == meta) return w;
        return null;
    }

    /** A grove world by saved number; out of range - the nearest grove (Skythern above, Eden below). */
    public static TwilightWorld grove(int meta) {
        return GROVES[Math.max(0, Math.min(meta, GROVES.length - 1))];
    }

    public Realm realm() {
        return Realm.valueOf(name());
    }

    public int dimension() {
        return realm().dimension();
    }

    public static TwilightWorld of(int dim) {
        for (TwilightWorld w : values()) if (w.dimension() == dim) return w;
        return null;
    }

    public String key() {
        return name().toLowerCase();
    }

    public Block grass() {
        switch (this) {
            case EDEN: return TwilightBlocks.edenGrass;
            case WILDWOOD: return TwilightBlocks.wildwoodGrass;
            case APALACHIA: return TwilightBlocks.apalachiaGrass;
            case SKYTHERN: return TwilightBlocks.skythernGrass;
            default: return TwilightBlocks.mortumGrass;
        }
    }

    public Block dirt() {
        switch (this) {
            case EDEN: return TwilightBlocks.edenDirt;
            case WILDWOOD: return TwilightBlocks.wildwoodDirt;
            case APALACHIA: return TwilightBlocks.apalachiaDirt;
            case SKYTHERN: return TwilightBlocks.skythernDirt;
            default: return TwilightBlocks.mortumDirt;
        }
    }

    public Block log() {
        switch (this) {
            case EDEN: return TwilightBlocks.edenLogs;
            case WILDWOOD: return TwilightBlocks.wildwoodLogs;
            case APALACHIA: return TwilightBlocks.apalachiaLogs;
            case SKYTHERN: return TwilightBlocks.skythernLogs;
            default: return TwilightBlocks.mortumLogs;
        }
    }

    public Block leaves() {
        switch (this) {
            case EDEN: return TwilightBlocks.edenLeaves;
            case WILDWOOD: return TwilightBlocks.wildwoodLeaves;
            case APALACHIA: return TwilightBlocks.apalachiaLeaves;
            case SKYTHERN: return TwilightBlocks.skythernLeaves;
            default: return TwilightBlocks.mortumLeaves;
        }
    }

    public Block planks() {
        switch (this) {
            case EDEN: return TwilightBlocks.edenPlanks;
            case WILDWOOD: return TwilightBlocks.wildwoodPlanks;
            case APALACHIA: return TwilightBlocks.apalachiaPlanks;
            case SKYTHERN: return TwilightBlocks.skythernPlanks;
            default: return TwilightBlocks.mortumPlanks;
        }
    }

    public Block slab() {
        switch (this) {
            case EDEN: return TwilightBlocks.edenSlab;
            case WILDWOOD: return TwilightBlocks.wildwoodSlab;
            case APALACHIA: return TwilightBlocks.apalachiaSlab;
            case SKYTHERN: return TwilightBlocks.skythernSlab;
            default: return TwilightBlocks.mortumSlab;
        }
    }

    public Block ore() {
        switch (this) {
            case EDEN: return TwilightBlocks.edenOre;
            case WILDWOOD: return TwilightBlocks.wildwoodOre;
            case APALACHIA: return TwilightBlocks.apalachiaOre;
            case SKYTHERN: return TwilightBlocks.skythernOre;
            default: return TwilightBlocks.mortumOre;
        }
    }

    /** A block from world stones (edenBlock etc.). */
    public Block gemBlock() {
        switch (this) {
            case EDEN: return TwilightBlocks.edenBlock;
            case WILDWOOD: return TwilightBlocks.wildwoodBlock;
            case APALACHIA: return TwilightBlocks.apalachiaBlock;
            case SKYTHERN: return TwilightBlocks.skythernBlock;
            default: return TwilightBlocks.mortumBlock;
        }
    }

    public Item soul() {
        switch (this) {
            case EDEN: return TwilightItemsOther.edenSoul;
            case WILDWOOD: return TwilightItemsOther.wildwoodSoul;
            case APALACHIA: return TwilightItemsOther.apalachiaSoul;
            case SKYTHERN: return TwilightItemsOther.skythernSoul;
            default: return TwilightItemsOther.mortumSoul;
        }
    }

    public Item gem() {
        switch (this) {
            case EDEN: return TwilightItemsOther.edenGem;
            case WILDWOOD: return TwilightItemsOther.wildwoodGem;
            case APALACHIA: return TwilightItemsOther.apalachiaGem;
            case SKYTHERN: return TwilightItemsOther.skythernGem;
            default: return TwilightItemsOther.mortumGem;
        }
    }

    public Item fragments() {
        switch (this) {
            case EDEN: return TwilightItemsOther.edenFragments;
            case WILDWOOD: return TwilightItemsOther.wildwoodFragments;
            case APALACHIA: return TwilightItemsOther.apalachiaFragments;
            case SKYTHERN: return TwilightItemsOther.skythernFragments;
            default: return TwilightItemsOther.mortumFragments;
        }
    }

    /** World lamp: for Eden - a Divine lamp (lamp1, meta {@link #lampMeta}), for the others - addon lamps. */
    public Block lamp() {
        return this == EDEN ? VanillaBlocks.lamp1 : ModBlocks.worldLamp[ordinal()];
    }

    public int lampMeta() {
        return this == EDEN ? 7 : 0;
    }

    public boolean isLamp(Block b) {
        return b == lamp();
    }

    /** World dust (from its flowers): fire in world torches. */
    public Item dust() {
        switch (this) {
            case EDEN: return TwilightItemsOther.edenDust;
            case WILDWOOD: return TwilightItemsOther.wildwoodDust;
            case APALACHIA: return TwilightItemsOther.apalachiaDust;
            case SKYTHERN: return TwilightItemsOther.skythernDust;
            default: return TwilightItemsOther.mortumDust;
        }
    }

    public Block sapling() {
        switch (this) {
            case EDEN: return TwilightBlocks.edenSapling;
            case WILDWOOD: return TwilightBlocks.wildwoodSapling;
            case APALACHIA: return TwilightBlocks.apalachiaSapling;
            case SKYTHERN: return TwilightBlocks.skythernSapling;
            default: return TwilightBlocks.mortumSapling;
        }
    }

    /** Divine world arrows (Eden, Wildwood and Mortum have them) or null. */
    public Item arrow() {
        switch (this) {
            case EDEN: return TwilightItemsWeapons.edenArrow;
            case WILDWOOD: return TwilightItemsWeapons.wildwoodArrow;
            case MORTUM: return TwilightItemsWeapons.furyArrow;
            default: return null;
        }
    }

    /** Mobs that burn in the sun: not suitable for guards under open sky and boss minions. */
    public static boolean burnsInSun(Class<?> c) {
        return c == EntityGreenfeet.class || c == EntityApalachiaWarrior.class;
    }

    /** World mobs that are not afraid of the sun. */
    @SuppressWarnings("unchecked")
    public Class<? extends EntityLiving>[] surfaceMobs() {
        java.util.List<Class<? extends EntityLiving>> l = new java.util.ArrayList<Class<? extends EntityLiving>>();
        for (Class<? extends EntityLiving> c : mobs()) if (!burnsInSun(c)) l.add(c);
        return l.toArray(new Class[l.size()]);
    }

    /** The world's flying mob (Cori) or null. */
    public Class<? extends EntityLiving> flyer() {
        switch (this) {
            case EDEN: return EntityEdenCori.class;
            case SKYTHERN: return EntitySkythernCori.class;
            default: return null;
        }
    }

    /** The armor set of this world. */
    public DivineSet armorSet() {
        return DivineSet.valueOf(name());
    }

    /** The full armor set of this world: helmet, chestplate, leggings, boots. */
    public Item[] armor() {
        return armorSet().pieces();
    }

    /** World mobs for ruins guards and dungeon spawners. */
    @SuppressWarnings("unchecked")
    public Class<? extends EntityLiving>[] mobs() {
        switch (this) {
            case EDEN: return new Class[] { EntityEdenCori.class,
                EntityEdenCadillion.class, EntityGreenfeet.class };
            case WILDWOOD: return new Class[] { EntityWildwoodGolem.class,
                EntityWildwoodCadillion.class, EntityVerek.class };
            case APALACHIA: return new Class[] { EntityApalachiaGolem.class,
                EntityApalachiaCadillion.class, EntityApalachiaWarrior.class };
            case SKYTHERN: return new Class[] { EntitySkythernFiend.class,
                EntitySkythernArcher.class, EntitySkythernGolem.class };
            default: return new Class[] { EntityMortumCadillion.class,
                EntityMortumDemon.class, EntitySoulSpider.class };
        }
    }
}
