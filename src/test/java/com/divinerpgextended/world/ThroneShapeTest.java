package com.divinerpgextended.world;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.divinerpgextended.world.twilight.ColumnStructure;

public class ThroneShapeTest {

    /**
     * The Throne is written by ColumnStructure.buildSlice, which goes up to y 255 and lays FOUNDATION codes; the Throne's own copy of that
     * loop stopped below 250 and knew no foundation. Both write the same blocks as long as the blueprint has nothing from 250 up and no
     * foundation code - in every column, the arena, the wall and the spires.
     */
    @Test
    public void blueprintStaysBelow250WithoutFoundation() {
        int[] col = new int[256 * 2];
        int columns = 0;
        for (int dx = -WorldGenThrone.R - 8; dx <= WorldGenThrone.R + 8; dx++) {
            for (int dz = -WorldGenThrone.R - 8; dz <= WorldGenThrone.R + 8; dz++) {
                for (int i = 0; i < col.length; i += 2) col[i] = ColumnStructure.KEEP;
                if (!WorldGenThrone.SHAPE.columnAt(dx, dz, col)) continue;
                columns++;
                for (int y = 0; y < 256; y++) {
                    String at = dx + "," + y + "," + dz;
                    assertNotEquals(at, ColumnStructure.FOUNDATION, col[y * 2]);
                    if (y >= 250) assertEquals(at, ColumnStructure.KEEP, col[y * 2]);
                }
            }
        }
        assertTrue("columns " + columns, columns > 3 * WorldGenThrone.R * WorldGenThrone.R);
    }
}
