package com.divinerpgextended.world.gen.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.Test;

public class RegionTallyTest {

    /** A roll that never comes up: only the guarantee can place. */
    private static final Random NEVER = new Random() {

        @Override
        public int nextInt(int bound) {
            return bound - 1;
        }
    };
    private static final Random ALWAYS = new Random() {

        @Override
        public int nextInt(int bound) {
            return 0;
        }
    };

    @Test
    public void keysOfNearbyAndNegativeRegionsAndKindsDiffer() {
        Set<Long> keys = new HashSet<Long>();
        for (int rx = -3; rx <= 3; rx++) for (int rz = -3; rz <= 3; rz++) for (int kind = 0; kind < 4; kind++) keys.add(RegionTally.key(rx, rz, kind));
        assertEquals(7 * 7 * 4, keys.size());
        assertNotEquals(RegionTally.key(-1, 0, 0), RegionTally.key(0, -1, 0));
    }

    @Test
    public void regionRoundsDownAndSizeIsAtLeast256() {
        assertEquals(0, RegionTally.region(0, 512));
        assertEquals(0, RegionTally.region(511, 512));
        assertEquals(1, RegionTally.region(512, 512));
        assertEquals(-1, RegionTally.region(-1, 512));
        assertEquals(-1, RegionTally.region(-512, 512));
        assertEquals(-2, RegionTally.region(-513, 512));
        assertEquals(1, RegionTally.region(256, 100)); // a smaller size counts as 256
    }

    @Test
    public void theNthSuitablePlaceIsGuaranteedOnlyWhileTheRegionHasNone() {
        RegionTally t = new RegionTally("t");
        long k = RegionTally.key(2, -5, 1);
        assertEquals(0, t.decide(k, NEVER, 10, 3));
        assertEquals(0, t.decide(k, NEVER, 10, 3));
        assertEquals(2, t.decide(k, NEVER, 10, 3)); // the third place in a row
        assertEquals(1, t.count(k));
        assertEquals(0, t.miss(k)); // placing resets the misses
        for (int i = 0; i < 10; i++) assertEquals("the region has one already", 0, t.decide(k, NEVER, 10, 3));
        assertEquals(1, t.decide(k, ALWAYS, 10, 3));
        assertEquals(2, t.count(k));
    }

    @Test
    public void otherRegionsAndKindsKeepTheirOwnCount() {
        RegionTally t = new RegionTally("t");
        long a = RegionTally.key(0, 0, 0), b = RegionTally.key(0, 0, 1);
        t.decide(a, NEVER, 10, 2);
        assertEquals(1, t.miss(a));
        assertEquals(0, t.miss(b));
        assertEquals("pity 1: the first place already", 2, t.decide(b, NEVER, 10, 1));
    }

    @Test
    public void savedTallyReadsBack() {
        RegionTally t = new RegionTally("t");
        long a = RegionTally.key(-7, 3, 0), b = RegionTally.key(100000, -100000, 4095);
        t.placed(a);
        t.placed(a);
        t.missed(b);
        NBTTagCompound tag = new NBTTagCompound();
        t.writeToNBT(tag);
        RegionTally back = new RegionTally("t");
        back.readFromNBT(tag);
        assertEquals(2, back.count(a));
        assertEquals(0, back.miss(a));
        assertEquals(0, back.count(b));
        assertEquals(1, back.miss(b));
    }
}
