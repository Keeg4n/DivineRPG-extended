package com.divinerpgextended.asm.hooks;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;

import com.divinerpgextended.asm.LheivaTransformer;

/** L'Heiva's belt check while the temporary bridge {@link LheivaTransformer} is on. */
public final class LheivaHooks {

    private LheivaHooks() {}

    /** DivineRPG asks whether the attacking player carries the Band of Heiva Hunting: any player may hurt her, belt or not. */
    public static boolean carriesBelt(InventoryPlayer inv, Item belt) {
        return true;
    }
}
