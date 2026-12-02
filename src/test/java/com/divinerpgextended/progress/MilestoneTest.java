package com.divinerpgextended.progress;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Test;

import com.divinerpgextended.boss.Boss;

/** The progression chain: Lord Vatticus's hints and the inventory badge read it. */
public class MilestoneTest {

    private static int mask(Boss... bosses) {
        int m = 0;
        for (Boss b : bosses) m |= b.bit();
        return m;
    }

    /** The steps Lord Vatticus had before the chain moved here; Vethea and Lady Luna follow them. */
    @Test
    public void chainOrder() {
        List<String> now = new ArrayList<String>();
        for (Milestone m : Milestone.values()) now.add(m.boss == null ? m.name() : m.boss.name());
        assertEquals(Arrays.asList("CARCINUS", "SNOW_GLACON", "LICH_KING", "ANCIENT_ENTITY", "WATCHER", "CADILLION_EDEN", "CADILLION_WILDWOOD",
            "CADILLION_APALACHIA", "CADILLION_SKYTHERN", "TWILIGHT_DEMON", "KAROT", "VETHEA", "LADY_LUNA"), now);
    }

    @Test
    public void lastAndNext() {
        assertNull(Milestone.last(0));
        assertEquals(Milestone.CARCINUS, Milestone.next(0));
        // the Lich King summoned by someone else before the Snow Glacon: the badge shows him, the next step is still the Glacon
        int m = mask(Boss.CARCINUS, Boss.LICH_KING);
        assertEquals(Milestone.LICH_KING, Milestone.last(m));
        assertEquals(Milestone.SNOW_GLACON, Milestone.next(m));
        // a boss off the chain does not count
        assertNull(Milestone.last(mask(Boss.JUNGLE_DRAMCRYX, Boss.LIOPLEURODON)));
        assertNull(Milestone.next(-1));
        assertEquals(Milestone.LADY_LUNA, Milestone.last(-1));
    }

    /** Vethea: the five Spirit of the Universe bosses and as many different Mortum bosses as sparks in the Twilight Spirit. */
    @Test
    public void vethea() {
        int spirit = mask(ProgressSpawns.VETHEA_NEED);
        int mortum = 0;
        for (int i = 0; i < ProgressSpawns.VETHEA_MORTUM - 1; i++) mortum |= ProgressSpawns.MORTUM_SIX[i].bit();
        assertFalse(Milestone.VETHEA.passed(spirit | mortum));
        int all = spirit | mortum | ProgressSpawns.MORTUM_SIX[ProgressSpawns.MORTUM_SIX.length - 1].bit();
        assertTrue(Milestone.VETHEA.passed(all));
        assertFalse(Milestone.VETHEA.passed(all & ~Boss.DRAMIX.bit()));
    }

    /** Every name, "opened" line and tooltip key in both languages, and no "opened" line for a milestone that does not exist. */
    @Test
    public void langKeys() throws IOException {
        Set<String> names = new HashSet<String>();
        for (Milestone m : Milestone.values()) names.add(m.key());
        for (String lang : new String[] { "ru_RU", "en_US" }) {
            Set<String> keys = new HashSet<String>();
            for (String line : Files.readAllLines(new File("src/main/resources/assets/divinerpgextended/lang/" + lang + ".lang").toPath(),
                StandardCharsets.UTF_8)) {
                int eq = line.indexOf('=');
                if (eq > 0) keys.add(line.substring(0, eq));
            }
            for (String k : new String[] { "title", "none", "next", "all", "opened", "vethea" })
                assertTrue(lang + ": dre.milestone." + k, keys.contains("dre.milestone." + k));
            for (Milestone m : Milestone.values())
                if (m.boss != null) assertTrue(lang + ": " + m.boss.langKey(), keys.contains(m.boss.langKey()));
            for (String k : keys)
                if (k.startsWith("dre.milestone.open.")) assertTrue(lang + ": " + k, names.contains(k.substring("dre.milestone.open.".length())));
        }
    }
}
