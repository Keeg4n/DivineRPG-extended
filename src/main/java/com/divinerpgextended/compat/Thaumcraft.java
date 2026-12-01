package com.divinerpgextended.compat;

import java.lang.reflect.Method;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Thaumcraft, when the modpack has it: found through FML and its registries, never linked (the add-on runs without it). The Wanderer
 * armor's Thaumcraft interfaces are stripped by FML's @Optional with the same mod id when it is absent.
 */
public final class Thaumcraft {

    public static final String MODID = "Thaumcraft";

    private static Boolean loaded;
    private static Item goggles;
    private static boolean repairLooked;
    private static Enchantment repair;
    private static Method doRepair;

    private Thaumcraft() {}

    public static boolean loaded() {
        if (loaded == null) loaded = Loader.isModLoaded(MODID);
        return loaded;
    }

    /** The Goggles of Revealing (null - no Thaumcraft). */
    public static Item goggles() {
        if (!loaded()) return null;
        if (goggles == null) goggles = GameRegistry.findItem(MODID, "ItemGoggles");
        return goggles;
    }

    /** The Repair enchantment (null - no Thaumcraft, or its repair could not be called: see {@link #repair}). */
    public static Enchantment repairEnchantment() {
        if (!repairLooked) {
            repairLooked = true;
            if (loaded()) for (Enchantment en : Enchantment.enchantmentsList)
                if (en != null && en.getClass().getName().equals("thaumcraft.common.lib.enchantment.EnchantmentRepair")) repair = en;
        }
        return repair;
    }

    /**
     * Thaumcraft's own repair of an item with its Repair enchantment (it repairs only its own items by itself; the vis cost is the same).
     * false - this Thaumcraft has no such method: the enchantment is forgotten, nothing is repaired from then on.
     */
    public static boolean repair(ItemStack s, EntityPlayer p) {
        try {
            if (doRepair == null) doRepair = Class.forName("thaumcraft.common.lib.events.EventHandlerEntity").getMethod("doRepair", ItemStack.class, EntityPlayer.class);
            doRepair.invoke(null, s, p);
            return true;
        } catch (Throwable t) {
            repair = null;
            return false;
        }
    }
}
