package com.divinerpgextended.accessory;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.divinerpgextended.compat.Thaumcraft;

/**
 * Thaumcraft Goggles of Revealing in a Divine or Wanderer helmet. The helmet is fitted with them at the Wanderer Anvil ({@link Sockets}), and Thaum and
 * other mods of the modpack recognize a helmet with goggles by the item interface: Divine armor ({@link net.divinerpg.items.base.ItemDivineArmor}) and the Wanderer armor implement it,
 * whose methods call {@link #reveal} and {@link #discount}. Without Thaum none of this works or loads.
 */
public final class Goggles {

    /** Discount on vis, like the goggles themselves. */
    public static final int VIS_DISCOUNT = 5;

    private Goggles() {}

    /** Goggles from Thaum (null - it is absent). Lookup only through the registry: there are no Thaum fields of its own here. */
    public static Item item() {
        return Thaumcraft.goggles();
    }

    public static boolean available() {
        return item() != null;
    }

    public static boolean is(ItemStack s) {
        Item g = item();
        return s != null && g != null && s.getItem() == g;
    }

    /** Whether the goggles are built into this armor part: asked every frame, so we read NBT without creating items. */
    public static boolean reveal(ItemStack armor) {
        Item g = item();
        return g != null && Sockets.has(armor, g);
    }

    public static int discount(ItemStack armor) {
        return reveal(armor) ? VIS_DISCOUNT : 0;
    }
}
