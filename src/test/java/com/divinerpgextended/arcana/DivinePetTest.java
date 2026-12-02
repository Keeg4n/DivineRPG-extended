package com.divinerpgextended.arcana;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.divinerpgextended.magic.AnchorSummons;
import com.divinerpgextended.magic.ArcaneMinion;
import com.divinerpgextended.magic.EntityArcaneWraith;
import com.divinerpgextended.magic.EntitySummonCrab;
import com.divinerpgextended.magic.EntitySummonShark;

public class DivinePetTest {

    /** A pet has one kind: the table's classes are unrelated, so "the kind is X" is the same as "instanceof X". */
    @Test
    public void petClassesAreUnrelated() {
        for (DivinePet a : DivinePet.values())
            for (DivinePet b : DivinePet.values())
                if (a != b) assertFalse(a + " / " + b, a.type.isAssignableFrom(b.type));
    }

    /** The ghost from the ghost bone is a Paratiku for Divine, as before the table. */
    @Test
    public void arcaneWraithIsAParatiku() {
        assertTrue(DivinePet.PARATIKU.type.isAssignableFrom(EntityArcaneWraith.class));
    }

    @Test
    public void minionsAreTheSummonsAndTheGhost() {
        assertTrue(ArcaneMinion.class.isAssignableFrom(AnchorSummons.Summon.class));
        assertTrue(ArcaneMinion.class.isAssignableFrom(EntityArcaneWraith.class));
        assertTrue(ArcaneMinion.class.isAssignableFrom(EntitySummonShark.class));
        assertTrue(ArcaneMinion.class.isAssignableFrom(EntitySummonCrab.class));
    }
}
