package com.divinerpgextended.world.twilight;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.divinerpgextended.world.gen.core.ColumnStructure;

public class VoxelsTest {

    private static Voxels voxels() {
        return new Voxels(code -> 0);
    }

    @Test
    public void keyIsUniquePerColumnIncludingNegatives() {
        assertNotEquals(Voxels.key(1, -1), Voxels.key(-1, 1));
        assertNotEquals(Voxels.key(0, -1), Voxels.key(-1, 0));
        assertEquals(Voxels.key(-5, 7), Voxels.key(-5, 7));
    }

    @Test
    public void topBottomAndRadius() {
        Voxels v = voxels();
        v.put(2, 10, -3, 5);
        v.put(2, 14, -3, 6);
        assertTrue(v.has(2, -3));
        assertFalse(v.has(3, -3));
        assertEquals(14, v.top(2, -3));
        assertEquals(10, v.bottom(2, -3));
        assertEquals(3, v.radius());
        assertEquals(Integer.MIN_VALUE, v.top(0, 0));
        assertEquals(Integer.MAX_VALUE, v.bottom(0, 0));
    }

    @Test
    public void carvedAirIsNotTheTop() {
        Voxels v = voxels();
        v.put(0, 10, 0, 5);
        v.put(0, 20, 0, ColumnStructure.AIR);
        assertEquals(10, v.top(0, 0));
        assertEquals(10, v.bottom(0, 0));
    }
}
