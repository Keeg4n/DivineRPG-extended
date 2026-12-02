package com.divinerpgextended.magic;

import static org.junit.Assert.assertEquals;

import net.divinerpg.items.arcana.ItemArcaniumSaber;
import net.divinerpg.items.arcana.ItemLaVekor;
import net.divinerpg.items.arcana.ItemStaffStarlight;
import net.divinerpg.items.arcana.ItemStormSword;
import net.divinerpg.items.vethea.ItemStaff;

import org.junit.Test;

/**
 * The owner of a Divine arcana spend is found from the item in hand (the arcana patch gives no caller): the names must be the ones the
 * price table and the fork's owner classes used, also for an item whose class only extends a known one.
 */
public class ArcanaOwnerTest {

    /** An item class the rules do not name, extending one they do. */
    static class LaVekorKind extends ItemLaVekor {}

    @Test
    public void knownItemsAreTheirOwnClass() {
        assertEquals("ItemStaffStarlight", ArcanaRules.ownerOf(ItemStaffStarlight.class));
        assertEquals("ItemArcaniumSaber", ArcanaRules.ownerOf(ItemArcaniumSaber.class));
        assertEquals("ItemLaVekor", ArcanaRules.ownerOf(ItemLaVekor.class));
    }

    @Test
    public void aSubclassSpendsAsTheKnownClassAbove() {
        assertEquals("ItemLaVekor", ArcanaRules.ownerOf(LaVekorKind.class));
    }

    @Test
    public void unknownItemsKeepTheirName() {
        assertEquals("ItemStormSword", ArcanaRules.ownerOf(ItemStormSword.class));
        assertEquals("ItemStaff", ArcanaRules.ownerOf(ItemStaff.class));
    }

    /** Prices by owner, as the fork's ArcanaHelper.useBar(cost, owner) gave them. */
    @Test
    public void pricesFollowTheOwner() {
        assertEquals(15F, ArcanaRules.cost(ArcanaRules.ownerOf(ItemStaffStarlight.class), 25F), 0);
        assertEquals(4F, ArcanaRules.cost(ArcanaRules.ownerOf(ItemStaffStarlight.class), 5F), 0);
        assertEquals(5F, ArcanaRules.cost(ArcanaRules.ownerOf(LaVekorKind.class), 5F), 0);
        assertEquals(20F, ArcanaRules.cost(ArcanaRules.ownerOf(ItemStormSword.class), 20F), 0);
        assertEquals(ArcanaRules.FLIGHT_COST * ArcanaRules.ANGELIC, ArcanaRules.cost(ArcanaRules.FLIGHT_OWNER, ArcanaRules.FLIGHT_COST), 1e-6);
    }
}
