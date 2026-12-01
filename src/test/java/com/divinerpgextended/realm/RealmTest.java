package com.divinerpgextended.realm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import net.divinerpg.utils.config.ConfigurationHelper;

import org.junit.Test;

import com.divinerpgextended.bestiary.Bestiary;
import com.divinerpgextended.world.twilight.TwilightWorld;

public class RealmTest {

    private static void divineDefaults() {
        ConfigurationHelper.eden = 50;
        ConfigurationHelper.wildwood = 51;
        ConfigurationHelper.apalachia = 52;
        ConfigurationHelper.skythern = 53;
        ConfigurationHelper.mortum = 54;
        ConfigurationHelper.vethea = 55;
        ConfigurationHelper.arcana = 56;
        ConfigurationHelper.iceika = 57;
    }

    @Test
    public void idsComeFromTheConfigAtCallTime() {
        divineDefaults();
        assertEquals(0, Realm.OVERWORLD.dimension());
        assertEquals(-1, Realm.NETHER.dimension());
        assertEquals(1, Realm.END.dimension());
        assertEquals(57, Realm.ICEIKA.dimension());
        assertEquals(56, Realm.ARCANA.dimension());
        assertEquals(55, Realm.VETHEA.dimension());
        ConfigurationHelper.vethea = 70;
        assertTrue(Realm.VETHEA.is(70));
        assertEquals(Realm.VETHEA, Realm.of(70));
        divineDefaults();
    }

    @Test
    public void groups() {
        divineDefaults();
        for (int d = 50; d <= 54; d++) assertTrue(Realm.isTwilight(d));
        for (int d : new int[] { -1, 0, 1, 55, 56, 57, 7 }) assertFalse(Realm.isTwilight(d));
        for (int d = 50; d <= 57; d++) assertTrue(Realm.isDivine(d));
        for (int d : new int[] { -1, 0, 1, 7 }) assertFalse(Realm.isDivine(d));
        for (int d : new int[] { -1, 0, 1 }) assertTrue(Realm.isVanilla(d));
        for (int d : new int[] { 7, 50, 57 }) assertFalse(Realm.isVanilla(d));
        assertNull(Realm.of(7));
    }

    /** Chapters and twilight worlds take their dimension from the realm of the same name. */
    @Test
    public void chaptersAndTwilightWorldsAreRealms() {
        divineDefaults();
        for (Bestiary.Chapter c : Bestiary.Chapter.values()) assertEquals(c.name(), Realm.valueOf(c.name()).dimension(), c.dim());
        for (TwilightWorld w : TwilightWorld.values()) {
            assertTrue(w.name(), w.realm().twilight());
            assertEquals(w, TwilightWorld.of(w.realm().dimension()));
        }
    }
}
