package com.divinerpgextended.arcana;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import net.divinerpg.entities.arcana.EntityCaptianMerik;
import net.divinerpg.entities.arcana.EntityDatticon;
import net.divinerpg.entities.arcana.EntityVatticus;
import net.divinerpg.entities.arcana.EntityWarGeneral;
import net.divinerpg.entities.arcana.EntityZelus;
import net.divinerpg.entities.iceika.EntityWorkshopTinkerer;
import net.divinerpg.entities.vanilla.EntityJackOMan;
import net.divinerpg.entities.vanilla.EntityLivestockMerchant;

import org.junit.Test;

public class DivineMerchantsTest {

    /** A merchant has one talk: the table's classes are unrelated, so the first match is the only one. */
    @Test
    public void talkClassesAreUnrelated() {
        for (DivineMerchants.Talk a : DivineMerchants.Talk.values())
            for (DivineMerchants.Talk b : DivineMerchants.Talk.values())
                if (a != b) assertFalse(a + " / " + b, a.type.isAssignableFrom(b.type));
    }

    /** The merchants that talked instead of trading on sneak + right click in the DivineRPG fork (their talk() overrides). */
    @Test
    public void theForkTalkersTalk() {
        Set<Class<?>> talkers = new HashSet<Class<?>>();
        for (DivineMerchants.Talk t : DivineMerchants.Talk.values()) talkers.add(t.type);
        assertEquals(new HashSet<Class<?>>(Arrays.<Class<?>>asList(EntityWorkshopTinkerer.class, EntityJackOMan.class,
            EntityLivestockMerchant.class, EntityCaptianMerik.class, EntityDatticon.class, EntityVatticus.class, EntityWarGeneral.class,
            EntityZelus.class)), talkers);
    }
}
