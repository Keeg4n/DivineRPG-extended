package com.divinerpgextended.world;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import com.divinerpgextended.block.BlockLockedChest;
import com.divinerpgextended.world.twilight.MortumArenas;
import com.divinerpgextended.world.twilight.TwilightWorld;
import com.divinerpgextended.world.twilight.WorldWood;

/**
 * Numbers of twilight worlds, woods, locked chests and lairs are written into saves (item and block metadata, entity NBT, lair data):
 * they must keep their values.
 */
public class SavedWorldNumbersTest {

    private static List<String> names(Enum<?>[] v) {
        List<String> l = new ArrayList<String>();
        for (Enum<?> e : v) l.add(e.name());
        return l;
    }

    @Test
    public void twilightWorldsKeepTheirMeta() {
        assertEquals(Arrays.asList("EDEN", "WILDWOOD", "APALACHIA", "SKYTHERN", "MORTUM"), names(TwilightWorld.values()));
        for (TwilightWorld w : TwilightWorld.values()) {
            assertEquals(w.name(), w.ordinal(), w.meta);
            assertSame(w, TwilightWorld.byMeta(w.meta));
        }
        assertNull(TwilightWorld.byMeta(-1));
        assertNull(TwilightWorld.byMeta(5));
    }

    /** The former CadillionWorld: Eden, Wildwood, Apalachia, Skythern with numbers 0-3, out of range - clamped. */
    @Test
    public void grovesAreTheFormerCadillionWorlds() {
        assertEquals(Arrays.asList(TwilightWorld.EDEN, TwilightWorld.WILDWOOD, TwilightWorld.APALACHIA, TwilightWorld.SKYTHERN),
            Arrays.asList(TwilightWorld.GROVES));
        for (int i = 0; i < TwilightWorld.GROVES.length; i++) assertEquals(i, TwilightWorld.GROVES[i].meta);
        assertSame(TwilightWorld.EDEN, TwilightWorld.grove(-3));
        assertSame(TwilightWorld.SKYTHERN, TwilightWorld.grove(4));
        assertSame(TwilightWorld.SKYTHERN, TwilightWorld.grove(200));
    }

    /** World sticks: the meta is the wood's number; the twilight woods follow the twilight worlds. */
    @Test
    public void woodsKeepTheirOrder() {
        assertEquals(Arrays.asList("DIVINE", "FROZEN", "EUCALYPTUS", "EDEN", "WILDWOOD", "APALACHIA", "SKYTHERN", "MORTUM"), names(WorldWood.values()));
        for (TwilightWorld w : TwilightWorld.values()) {
            assertSame(w, WorldWood.of(w).twilight());
            assertEquals(w.name(), WorldWood.of(w).name());
        }
    }

    /** Locked chests: the kind is the block metadata; a reliquary's world is the world key's metadata. */
    @Test
    public void lockedChestsKeepTheirMeta() {
        assertEquals(Arrays.asList("SLUDGE", "ANCIENT", "SOUL", "DEGRADED", "EDEN", "WILDWOOD", "APALACHIA", "SKYTHERN", "MORTUM"),
            names(BlockLockedChest.Kind.values()));
        for (TwilightWorld w : TwilightWorld.values()) {
            BlockLockedChest.Kind k = BlockLockedChest.Kind.of(w);
            assertEquals(w.name(), k.name());
            assertEquals(w.meta, k.world());
        }
    }

    @Test
    public void lairsKeepTheirNumbers() {
        List<String> keys = Arrays.asList("carcinus", "snow", "throne", "tomb", "nest", "circle", "watcher", "scorchers", "ayeraco", "twins", "karot",
            "archer", "fiend", "vamacheron", "jungle");
        assertEquals(keys.size(), Lair.values().length);
        for (int m = 0; m < keys.size(); m++) assertEquals(keys.get(m), Lair.byMeta(m).key);
        assertEquals(0, LairData.CARCINUS);
        assertEquals(1, LairData.SNOW);
        assertEquals(2, LairData.THRONE);
        assertEquals(3, LairData.TOMB);
        assertSame(Lair.CARCINUS, Lair.of(-1));
        assertSame(Lair.JUNGLE, Lair.of(99));
    }

    /** Maps to the arenas had the number 9 + the arena's ordinal - 1 (the Circle - 5); the lair names keep them. */
    @Test
    public void arenaMapsKeepTheirNumbers() {
        for (MortumArenas.Type t : MortumArenas.Type.values()) {
            int old = t == MortumArenas.Type.DEMON ? 5 : 9 + t.ordinal() - 1;
            assertEquals(t.name(), old, Lair.of(t).meta);
            assertSame(t, Lair.of(t).arena());
        }
        for (Lair l : Lair.values()) if (l != Lair.CIRCLE && (l.meta < 9 || l.meta > 13)) assertNull(l.name(), l.arena());
    }
}
