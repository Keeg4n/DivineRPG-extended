package com.divinerpgextended.asm.hooks;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;

import com.divinerpgextended.ranged.Ammo;

/** Calls from the vanilla bow patched by {@link com.divinerpgextended.asm.AmmoTransformer}: the same rules as DivineRPG's shooters ({@link Ammo}). */
public final class AmmoHooks {

    private AmmoHooks() {}

    /** Instead of inventory.hasItem(ammo). */
    public static boolean has(InventoryPlayer inv, Item ammo) {
        return Ammo.canShoot(inv, ammo);
    }

    /** Instead of inventory.consumeInventoryItem(ammo). */
    public static boolean consume(InventoryPlayer inv, Item ammo) {
        return Ammo.spendShot(inv, ammo);
    }
}
