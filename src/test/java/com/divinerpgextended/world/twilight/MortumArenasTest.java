package com.divinerpgextended.world.twilight;

import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

public class MortumArenasTest {

    @Test
    public void neighborSquaresNeverGetTheSameArena() {
        for (long seed : new long[] { 0L, 1L, -1L, 42L, Long.MIN_VALUE, 0x123456789ABCDEFL })
            for (int rx = -6; rx <= 6; rx++) for (int rz = -6; rz <= 6; rz++)
                for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    assertNotEquals("seed " + seed + " at " + rx + "," + rz + " and +" + dx + ",+" + dz, MortumArenas.type(seed, rx, rz),
                        MortumArenas.type(seed, rx + dx, rz + dz));
                }
    }
}
