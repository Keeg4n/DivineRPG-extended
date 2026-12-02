package com.divinerpgextended.vethea;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The pure rules of the Vethea boss fights: Lady Luna's phases and weapon rule, the Hive Queen's swarm size. */
public class VetheaBossRulesTest {

    @Test
    public void lunaPhasesByThirdsOfHealth() {
        assertEquals(1, LunaFight.phase(1F));
        assertEquals(1, LunaFight.phase(0.67F));
        assertEquals(2, LunaFight.phase(2F / 3));
        assertEquals(2, LunaFight.phase(0.34F));
        assertEquals(3, LunaFight.phase(1F / 3));
        assertEquals(3, LunaFight.phase(0F));
    }

    @Test
    public void lunaIsHurtOnlyByTheWeaponOfHerPhase() {
        for (WeaponKind k : WeaponKind.values()) {
            assertEquals(k.name(), k.group() == 0, LunaFight.hurts(1, k));
            assertEquals(k.name(), k == WeaponKind.BOW || k == WeaponKind.STAFF, LunaFight.hurts(2, k));
            assertEquals(k.name(), k == WeaponKind.CANNON, LunaFight.hurts(3, k));
        }
        assertTrue(LunaFight.hurts(1, WeaponKind.HAMMER));
        assertFalse(LunaFight.hurts(2, WeaponKind.DISK));
        for (int phase = 1; phase <= 3; phase++) assertFalse("foreign weapons and bare hands", LunaFight.hurts(phase, null));
    }

    @Test
    public void swarmGrowsWithThePlayers() {
        assertEquals(20, HiveSwarm.swarmSize(0));
        assertEquals(20, HiveSwarm.swarmSize(1));
        assertEquals(26, HiveSwarm.swarmSize(2));
        assertEquals(38, HiveSwarm.swarmSize(4));
    }
}
