package com.divinerpgextended.boss;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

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
}
