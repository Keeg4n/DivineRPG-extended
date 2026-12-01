package com.divinerpgextended.boss;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.boss.IBossDisplayData;

import org.junit.Test;

import com.divinerpgextended.halite.Halite;

/**
 * Defeated bosses are saved in the player data as a bit mask by the order of {@link Boss}: a boss moved, removed or inserted in the
 * middle would give every player other bosses. New bosses go only to the end, and the mask has room for 31.
 */
public class BossOrderTest {

    private static final List<String> SAVED_ORDER = Arrays.asList("ANCIENT_ENTITY", "WATCHER", "KING_OF_SCORCHERS", "JUNGLE_DRAMCRYX",
        "CADILLION_EDEN", "CADILLION_WILDWOOD", "CADILLION_APALACHIA", "CADILLION_SKYTHERN", "TWILIGHT_DEMON", "KAROT", "CARCINUS",
        "SNOW_GLACON", "LICH_KING", "DRAMIX", "PARASECTA", "ETERNAL_ARCHER", "TWINS", "SOUL_FIEND", "VAMACHERON", "JUNGLE_KING", "WRECK",
        "RAGLOK", "LADY_LUNA", "LIOPLEURODON");

    @Test
    public void savedBossesKeepTheirBits() {
        List<String> now = new ArrayList<String>();
        for (Boss b : Boss.values()) now.add(b.name());
        assertTrue("bosses go only to the end: " + now, now.size() >= SAVED_ORDER.size());
        assertEquals(SAVED_ORDER, now.subList(0, SAVED_ORDER.size()));
        assertTrue("the mask is an int: at most 31 bosses", now.size() <= 31);
        for (Boss b : Boss.values()) assertEquals(b.name(), 1 << b.ordinal(), b.bit());
    }

    /** The stage and rank tables as they were written in ProgressSpawns before they moved onto the bosses. */
    @Test
    public void stagesAndRanks() {
        Map<String, String> stage = new HashMap<String, String>();
        for (String b : new String[] { "CADILLION_EDEN:EDEN", "CADILLION_WILDWOOD:WILDWOOD", "CADILLION_APALACHIA:APALACHIA",
            "CADILLION_SKYTHERN:SKYTHERN", "TWILIGHT_DEMON:MORTUM", "KAROT:MORTUM", "ETERNAL_ARCHER:MORTUM", "TWINS:MORTUM", "SOUL_FIEND:MORTUM",
            "VAMACHERON:MORTUM", "DRAMIX:ARCANA", "PARASECTA:ARCANA", "WRECK:VETHEA", "RAGLOK:VETHEA", "LADY_LUNA:VETHEA",
            "LIOPLEURODON:SKYTHERN" })
            stage.put(b.split(":")[0], b.split(":")[1]);
        Map<String, Integer> rank = new HashMap<String, Integer>();
        for (String b : new String[] { "SNOW_GLACON", "LICH_KING" }) rank.put(b, 1);
        for (String b : new String[] { "ANCIENT_ENTITY", "KING_OF_SCORCHERS", "JUNGLE_DRAMCRYX", "JUNGLE_KING" }) rank.put(b, 2);
        rank.put("WATCHER", 3);
        for (Boss b : Boss.values()) {
            assertEquals(b.name(), stage.get(b.name()), b.stage == null ? null : b.stage.name());
            assertEquals(b.name(), rank.containsKey(b.name()) ? rank.get(b.name()) : Integer.valueOf(0), Integer.valueOf(b.rank));
        }
    }

    /** Trophies, sparks and guardian groves as they were written in Halite and BossDamage. */
    @Test
    public void trophiesSparksAndGroves() {
        Map<String, String> trophy = new HashMap<String, String>(), spark = new HashMap<String, String>();
        for (String b : new String[] { "TWILIGHT_DEMON:DEMON", "ETERNAL_ARCHER:ARCHER", "TWINS:TWINS", "SOUL_FIEND:FIEND", "VAMACHERON:VAMACHERON",
            "KAROT:KAROT" })
            trophy.put(b.split(":")[0], b.split(":")[1]);
        for (String b : new String[] { "DRAMIX:DRAMIX", "PARASECTA:PARASECTA", "ANCIENT_ENTITY:ANCIENT_ENTITY", "KING_OF_SCORCHERS:SCORCHERS",
            "JUNGLE_KING:JUNGLE" })
            spark.put(b.split(":")[0], b.split(":")[1]);
        for (Boss b : Boss.values()) {
            assertEquals(b.name(), trophy.get(b.name()), b.trophy == null ? null : b.trophy.name());
            // the Mortum spark had the number of the trophy
            String s = b.trophy != null ? Halite.Spark.values()[b.trophy.ordinal()].name() : spark.get(b.name());
            assertEquals(b.name(), s, b.spark == null ? null : b.spark.name());
            boolean guardian = b.name().startsWith("CADILLION_");
            assertEquals(b.name(), guardian ? Integer.valueOf(b.ordinal() - Boss.CADILLION_EDEN.ordinal()) : null,
                b.grove == null ? null : Integer.valueOf(b.grove.ordinal()));
        }
    }

    /** Boss.isBoss replaced "IBossDisplayData or EntityDivineRPGBoss": the same only while the Divine base class implements it. */
    @Test
    public void divineBossesShowTheBar() {
        assertTrue(IBossDisplayData.class.isAssignableFrom(net.divinerpg.entities.base.EntityDivineRPGBoss.class));
    }
}
