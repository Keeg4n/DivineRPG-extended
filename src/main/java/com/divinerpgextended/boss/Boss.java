package com.divinerpgextended.boss;

import net.divinerpg.entities.arcana.EntityDramix;
import net.divinerpg.entities.arcana.EntityParasecta;
import net.divinerpg.entities.base.EntityDivineRPGBoss;
import net.divinerpg.entities.twilight.EntityDensos;
import net.divinerpg.entities.twilight.EntityEternalArcher;
import net.divinerpg.entities.twilight.EntityKarot;
import net.divinerpg.entities.twilight.EntityReyvor;
import net.divinerpg.entities.twilight.EntitySoulFiend;
import net.divinerpg.entities.twilight.EntityTwilightDemon;
import net.divinerpg.entities.twilight.EntityVamacheron;
import net.divinerpg.entities.vanilla.EntityAncientEntity;
import net.divinerpg.entities.vanilla.EntityJungleDramcryx;
import net.divinerpg.entities.vanilla.EntityKingOfScorchers;
import net.divinerpg.entities.vanilla.EntityTheWatcher;
import net.divinerpg.entities.vethea.EntityLadyLuna;
import net.divinerpg.entities.vethea.EntityRaglok;
import net.divinerpg.entities.vethea.EntityWreck;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import com.divinerpgextended.bestiary.Bestiary.Chapter;
import com.divinerpgextended.entity.EntityAncientDramcryx;
import com.divinerpgextended.entity.EntityAncientGolem;
import com.divinerpgextended.entity.EntityCarcinus;
import com.divinerpgextended.entity.EntityGreatCadillion;
import com.divinerpgextended.entity.EntityLichKing;
import com.divinerpgextended.entity.EntityLiopleurodonBoss;
import com.divinerpgextended.entity.EntitySnowGlacon;
import com.divinerpgextended.entity.EntityWarriorKing;
import com.divinerpgextended.entity.EntityWindLord;
import com.divinerpgextended.halite.Halite.Spark;
import com.divinerpgextended.halite.Halite.Trophy;
import com.divinerpgextended.progress.ProgressSpawns;
import com.divinerpgextended.trinket.Trinket;
import com.divinerpgextended.world.twilight.TwilightWorld;

/**
 * Bosses (and biome "masters") whose kill unlocks upgrades. Do not change the order: player progress is stored
 * as bits by number. Add new bosses only at the end.
 * <p>
 * Each boss carries its properties: the world whose stage it belongs to (or the rank for Overworld, Nether and End bosses),
 * the grove of a twilight guardian, the Mortum trophy and the soul spark.
 */
public enum Boss {

    ANCIENT_ENTITY(EntityAncientEntity.class, null, 2, null, Spark.ANCIENT_ENTITY),
    WATCHER(EntityTheWatcher.class, null, 3, null, null),
    KING_OF_SCORCHERS(EntityKingOfScorchers.class, null, 2, null, Spark.SCORCHERS),
    JUNGLE_DRAMCRYX(EntityJungleDramcryx.class, null, 2, null, null),
    CADILLION_EDEN(EntityGreatCadillion.class, 0, TwilightWorld.EDEN),
    CADILLION_WILDWOOD(EntityAncientGolem.class, -1, TwilightWorld.WILDWOOD), // Wildwood grove guardian - Ancient Golem
    CADILLION_APALACHIA(EntityWarriorKing.class, -1, TwilightWorld.APALACHIA), // Apalachia grove guardian - Warrior King
    CADILLION_SKYTHERN(EntityWindLord.class, -1, TwilightWorld.SKYTHERN), // Skythern grove guardian - Wind Lord
    TWILIGHT_DEMON(EntityTwilightDemon.class, Chapter.MORTUM, 0, Trophy.DEMON, Spark.DEMON),
    KAROT(EntityKarot.class, Chapter.MORTUM, 0, Trophy.KAROT, Spark.KAROT),
    CARCINUS(EntityCarcinus.class, null, 0, null, null),
    SNOW_GLACON(EntitySnowGlacon.class, null, 1, null, null),
    LICH_KING(EntityLichKing.class, null, 1, null, null),
    DRAMIX(EntityDramix.class, Chapter.ARCANA, 0, null, Spark.DRAMIX),
    PARASECTA(EntityParasecta.class, Chapter.ARCANA, 0, null, Spark.PARASECTA),
    // Mortum arena bosses (Vethea gate); twins count as one victory: counted when the last of the two has fallen
    ETERNAL_ARCHER(EntityEternalArcher.class, Chapter.MORTUM, 0, Trophy.ARCHER, Spark.ARCHER),
    TWINS(EntityDensos.class, Chapter.MORTUM, 0, Trophy.TWINS, Spark.TWINS),
    SOUL_FIEND(EntitySoulFiend.class, Chapter.MORTUM, 0, Trophy.FIEND, Spark.FIEND),
    VAMACHERON(EntityVamacheron.class, Chapter.MORTUM, 0, Trophy.VAMACHERON, Spark.VAMACHERON),
    /** Boss of the lair under the jungle temple. */
    JUNGLE_KING(EntityAncientDramcryx.class, null, 2, null, Spark.JUNGLE),
    // the last three Vethea bosses (floor 4); the Raglok - Wreck - Luna queue holds the gear
    // ({@link com.divinerpgextended.vethea.VetheaCombat#gate}): Wreck is hurt only by heliosis from Raglok, Luna - by arksiane from Wreck
    WRECK(EntityWreck.class, Chapter.VETHEA, 0, null, null),
    RAGLOK(EntityRaglok.class, Chapter.VETHEA, 0, null, null),
    LADY_LUNA(EntityLadyLuna.class, Chapter.VETHEA, 0, null, null),
    /** Ocean fish boss (optional, between Apalachia and Skythern): its stage is Skythern, after the Apalachia guardian. */
    LIOPLEURODON(EntityLiopleurodonBoss.class, Chapter.SKYTHERN, 0, null, null);

    private final Class<? extends Entity> entityClass;
    /** For the Great Cadillion - the world number, otherwise -1. */
    private final int variant;
    /** The world to reach before the boss counts ({@link ProgressSpawns#reached}); null - the rank decides. */
    public final Chapter stage;
    /** The rank an Overworld, Nether or End boss needs (the chain Carcinus - Lich King - Ancient Entity - Watcher); 0 - none. */
    public final int rank;
    /** The twilight world whose grove this guardian keeps (the four Great Cadillion victories), otherwise null. */
    public final TwilightWorld grove;
    /** Mortum boss trophy (null - not a Mortum boss). */
    public final Trophy trophy;
    /** Soul spark of this boss (null - none; Ayeraco - separately, for the last of the pack). */
    public final Spark spark;

    Boss(Class<? extends Entity> entityClass, Chapter stage, int rank, Trophy trophy, Spark spark) {
        this(entityClass, -1, null, stage, rank, trophy, spark);
    }

    /** A grove guardian: its stage is its own world. */
    Boss(Class<? extends Entity> entityClass, int variant, TwilightWorld grove) {
        this(entityClass, variant, grove, Chapter.valueOf(grove.name()), 0, null, null);
    }

    Boss(Class<? extends Entity> entityClass, int variant, TwilightWorld grove, Chapter stage, int rank, Trophy trophy, Spark spark) {
        this.entityClass = entityClass;
        this.variant = variant;
        this.grove = grove;
        this.stage = stage;
        this.rank = rank;
        this.trophy = trophy;
        this.spark = spark;
    }

    public String langKey() {
        return "dre.boss." + name().toLowerCase();
    }

    public int bit() {
        return 1 << ordinal();
    }

    /** The accessory of this boss (null - none). A method, not a field: accessories hold items that exist only after preInit. */
    public Trinket trinket() {
        switch (this) {
            case CARCINUS: return Trinket.CARCINUS_SHELL;
            case SNOW_GLACON: return Trinket.ICE_BROOCH;
            case LICH_KING: return Trinket.LICH_CROWN;
            case ANCIENT_ENTITY: return Trinket.ANCIENT_CHARM;
            case WATCHER: return Trinket.WATCHER_EYE;
            case KING_OF_SCORCHERS: return Trinket.BLUE_FLAME;
            case DRAMIX: return Trinket.DRAMIX_SEAL;
            case PARASECTA: return Trinket.PARASECTA_STING;
            case LIOPLEURODON: return Trinket.LIO_FINS;
            default: return null;
        }
    }

    /** The second accessory of this boss (null - none). */
    public Trinket extraTrinket() {
        return this == ANCIENT_ENTITY ? Trinket.MAGIC_CARPET : null;
    }

    public static Boss of(Entity entity) {
        for (Boss b : values()) {
            boolean match = b == TWINS ? entity instanceof EntityDensos || entity instanceof EntityReyvor
                : b.entityClass.isInstance(entity);
            if (!match) continue;
            if (b.variant >= 0 && ((EntityGreatCadillion) entity).getVariant() != b.variant) continue;
            return b;
        }
        return null;
    }

    /** The victory over the guardian of this twilight world's grove (null - Mortum has none). */
    public static Boss guardian(TwilightWorld grove) {
        for (Boss b : values()) if (b.grove == grove) return b;
        return null;
    }

    /**
     * Any boss: the add-on bosses, the Divine ones ({@link net.divinerpg.entities.base.EntityDivineRPGBoss}; in DivineRPG 1.4.1.5 they do not
     * implement IBossDisplayData) and bosses of other mods. Not every recorded victory: the Jungle Dramcryx is an ordinary Divine mob.
     */
    public static boolean isBoss(Entity e) {
        return e instanceof IBossDisplayData || e instanceof EntityDivineRPGBoss;
    }

    /** Bosses in the area ({@link #isBoss}): a Divine boss is not an IBossDisplayData, a search by that class misses it. */
    public static java.util.List<?> within(World w, AxisAlignedBB area) {
        return w.selectEntitiesWithinAABB(EntityLivingBase.class, area, Boss::isBoss);
    }

    /** {@link #isBoss} for a class. */
    public static boolean isBossClass(Class<?> c) {
        return IBossDisplayData.class.isAssignableFrom(c) || EntityDivineRPGBoss.class.isAssignableFrom(c);
    }

    /** A Divine or add-on boss (bosses of other mods are not ours to change). */
    public static boolean isOwnBoss(Entity e) {
        if (!isBoss(e)) return false;
        String cls = e.getClass().getName();
        return cls.startsWith("net.divinerpg.") || cls.startsWith("com.divinerpgextended.");
    }
}
