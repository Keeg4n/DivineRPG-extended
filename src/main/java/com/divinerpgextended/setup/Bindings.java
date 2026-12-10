package com.divinerpgextended.setup;

import com.divinerpgextended.asm.hooks.ArcanaHooks;
import com.divinerpgextended.claims.Protection;
import com.divinerpgextended.claims.TeleportGuard;
import com.divinerpgextended.entity.EntityTomahawk;
import com.divinerpgextended.halite.Halite;
import com.divinerpgextended.item.ItemPetWhistle;
import com.divinerpgextended.weapon.EnderGear;
import com.divinerpgextended.weapon.WeaponLightning;

/**
 * The answers lower packages need from the classes above them, given from here (dependency inversion): claims asks whose a thing is
 * and whether an ender weapon pinned a player; the Storm Sword asks whether the coremod made Divine's arcana spend refusable. Each
 * question has a safe default in its own package; {@link #bind} sets the real answers, first thing in preInit.
 */
public final class Bindings {

    private Bindings() {}

    public static void bind() {
        Protection.shareOwner = Halite::owner;
        Protection.petOwner = ItemPetWhistle::owner;
        Protection.thrownBy = e -> e instanceof EntityTomahawk ? ((EntityTomahawk) e).owner() : null;
        TeleportGuard.enderPinned = EnderGear::pinned;
        WeaponLightning.arcanaSpendRefusable = () -> ArcanaHooks.useBarPatched;
    }
}
