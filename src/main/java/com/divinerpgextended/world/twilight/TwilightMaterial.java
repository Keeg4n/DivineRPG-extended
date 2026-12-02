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
import net.divinerpg.entities.twilight.EntitySkythernFiend;
import net.divinerpg.entities.twilight.EntitySkythernGolem;
import net.divinerpg.entities.twilight.EntitySoulSpider;
import net.divinerpg.entities.twilight.EntityVerek;
import net.divinerpg.entities.twilight.EntityWildwoodCadillion;
import net.divinerpg.entities.twilight.EntityWildwoodGolem;
import net.minecraft.entity.Entity;

/**
 * Twilight dimension mob materials: each of the three mobs of a world has its own. Number = meta of the twilightMaterial item.
 * They go into the Call of the Cadillion ({@link #call}) and tempering of the world's armor and bow ({@link #ofWorld}).
 */
public enum TwilightMaterial {

    SUN_FEATHER(TwilightWorld.EDEN, EntityEdenCori.class),
    HORN_SHARD(TwilightWorld.EDEN, EntityEdenCadillion.class),
    GREENFEET_ROOT(TwilightWorld.EDEN, EntityGreenfeet.class),
    VEREK_FANG(TwilightWorld.WILDWOOD, EntityVerek.class),
    MOON_HORN(TwilightWorld.WILDWOOD, EntityWildwoodCadillion.class),
    MOSS_CORE(TwilightWorld.WILDWOOD, EntityWildwoodGolem.class),
    GOLEM_HEART(TwilightWorld.APALACHIA, EntityApalachiaGolem.class),
    DUSK_HORN(TwilightWorld.APALACHIA, EntityApalachiaCadillion.class),
    WARRIOR_SIGIL(TwilightWorld.APALACHIA, EntityApalachiaWarrior.class),
    SKY_ESSENCE(TwilightWorld.SKYTHERN, EntitySkythernFiend.class),
    SKY_STRING(TwilightWorld.SKYTHERN, EntitySkythernArcher.class),
    CLOUD_CORE(TwilightWorld.SKYTHERN, EntitySkythernGolem.class),
    DARK_HORN(TwilightWorld.MORTUM, EntityMortumCadillion.class),
    DEMON_HEART(TwilightWorld.MORTUM, EntityMortumDemon.class),
    SOUL_SILK(TwilightWorld.MORTUM, EntitySoulSpider.class);

    public final TwilightWorld world;
    public final Class<? extends Entity> mob;

    TwilightMaterial(TwilightWorld world, Class<? extends Entity> mob) {
        this.world = world;
        this.mob = mob;
    }

    public String key() {
        return name().toLowerCase();
    }

    /** The material that drops from this mob, or null. */
    public static TwilightMaterial of(Entity e) {
        for (TwilightMaterial m : values()) if (m.mob == e.getClass()) return m;
        return null;
    }

    public static TwilightMaterial byMeta(int meta) {
        return values()[Math.max(0, Math.min(meta, values().length - 1))];
    }

    /** The three materials of the world in order. */
    public static TwilightMaterial[] ofWorld(TwilightWorld w) {
        TwilightMaterial[] r = new TwilightMaterial[3];
        int i = 0;
        for (TwilightMaterial m : values()) if (m.world == w) r[i++] = m;
        return r;
    }

    /** The material in this world's Call of the Cadillion (horn or essence). */
    public static TwilightMaterial call(TwilightWorld w) {
        switch (w) {
            case EDEN: return HORN_SHARD;
            case WILDWOOD: return MOON_HORN;
            case APALACHIA: return DUSK_HORN;
            default: return SKY_ESSENCE;
        }
    }
}
