package com.divinerpgextended.nei;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class NeiOrderTest {

    @Test
    public void bossAltarsStandTogetherInPathOrder() {
        String[] altars = { "carcinusAltar", "glaconAltar", "throneAltar", "tombAltar", "ayeracoAltar", "nestAltar", "arenaAltar", "jungleAltar" };
        for (int i = 1; i < altars.length; i++) assertEquals(altars[i], NeiOrder.rank(altars[i - 1]) + 1, NeiOrder.rank(altars[i]));
    }

    @Test
    public void wildcardMatchesByPrefix() {
        assertEquals(NeiOrder.rank("gateStone"), NeiOrder.rank("gateStoneEden"));
        assertEquals(NeiOrder.rank("rod_wood"), NeiOrder.rank("rod_arlemite"));
    }

    @Test
    public void armorPiecesShareOnePlace() {
        int helmet = NeiOrder.rank("wandererHelmet");
        assertEquals(helmet, NeiOrder.rank("wandererBoots"));
        assertEquals(helmet, NeiOrder.rank("wandererChestplate"));
    }

    @Test
    public void unlistedGoesLast() {
        assertEquals(NeiOrder.UNLISTED, NeiOrder.rank("somethingNew"));
        assertTrue(NeiOrder.rank("bestiary") < NeiOrder.UNLISTED);
    }

    @Test
    public void everyEntryIsReachable() {
        // an entry shadowed by an earlier wildcard would never get its own place
        for (int i = 0; i < NeiOrder.ORDER.length; i++) {
            for (String alt : NeiOrder.ORDER[i].split("\\|")) {
                String name = alt.endsWith("*") ? alt.substring(0, alt.length() - 1) : alt;
                assertEquals(alt, i, NeiOrder.rank(name));
            }
        }
    }
}
