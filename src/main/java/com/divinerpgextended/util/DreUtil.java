package com.divinerpgextended.util;

import java.util.Iterator;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

import com.divinerpgextended.audit.Audit;
import com.divinerpgextended.core.Dre;

/** Small player helpers the add-on's features share: chat lines, giving and taking items, removing crafting recipes. */
public final class DreUtil {

    /** A value synced to a player's client is sent again after this many ticks even without a change. */
    public static final int SYNC_KEEP_ALIVE = 600;

    private DreUtil() {}

    /** A colored chat line to the player; the audit log records it too if the key is one of its actions ({@link com.divinerpgextended.audit.Audit#say}). */
    public static void say(EntityPlayer p, EnumChatFormatting color, String key, Object... args) {
        Audit.say(p, key, args);
        tell(p, color, key, args);
    }

    /** A colored chat line to the player, past the audit log. */
    public static void tell(EntityPlayer p, EnumChatFormatting color, String key, Object... args) {
        ChatComponentTranslation c = new ChatComponentTranslation(key, args);
        c.setChatStyle(new ChatStyle().setColor(color));
        p.addChatMessage(c);
    }

    /**
     * Into the inventory; when addItemStackToInventory answers no (nothing fit) - onto the ground at the player. Unlike Divine's
     * Util.giveOrDrop it does not resend the inventory window.
     */
    public static void give(EntityPlayer p, ItemStack s) {
        if (!p.inventory.addItemStackToInventory(s)) p.worldObj.spawnEntityInWorld(new EntityItem(p.worldObj, p.posX, p.posY + 0.5, p.posZ, s));
    }

    /** How many of the item the main inventory holds (meta below 0 - any meta). */
    public static int count(EntityPlayer p, Item item, int meta) {
        int n = 0;
        for (ItemStack s : p.inventory.mainInventory) {
            if (s != null && s.getItem() == item && (meta < 0 || s.getItemDamage() == meta)) n += s.stackSize;
        }
        return n;
    }

    /** Takes up to n of the item from the main inventory, first slots first (meta below 0 - any meta); a shortage is not checked. */
    public static void take(EntityPlayer p, Item item, int meta, int n) {
        for (int i = 0; i < p.inventory.mainInventory.length && n > 0; i++) {
            ItemStack s = p.inventory.mainInventory[i];
            if (s == null || s.getItem() != item || meta >= 0 && s.getItemDamage() != meta) continue;
            int t = Math.min(n, s.stackSize);
            s.stackSize -= t;
            n -= t;
            if (s.stackSize <= 0) p.inventory.mainInventory[i] = null;
        }
    }

    /** Entity classes that could not be made by {@link #newEntity}: each is logged once. */
    private static final java.util.Set<Class<?>> UNMADE = java.util.Collections.synchronizedSet(new java.util.HashSet<Class<?>>());

    /**
     * A new entity of this class in the world through its (World) constructor, not placed or spawned yet; null when the class cannot be made
     * that way (logged once per class). Only the creation is guarded: placing, marking and spawning are the caller's.
     */
    public static <T extends Entity> T newEntity(Class<T> kind, World w) {
        try {
            return kind.getConstructor(World.class).newInstance(w);
        } catch (Exception e) {
            if (UNMADE.add(kind)) Dre.LOG.warn("Cannot create " + kind.getName() + " with a (World) constructor: " + (e.getCause() != null ? e.getCause() : e));
            return null;
        }
    }

    /** Removes all crafting table recipes that produce this item. */
    public static void removeRecipes(Item item) {
        if (item == null) return;
        int removed = 0;
        for (Iterator<?> it = CraftingManager.getInstance().getRecipeList().iterator(); it.hasNext();) {
            ItemStack out = ((IRecipe) it.next()).getRecipeOutput();
            if (out != null && out.getItem() == item) {
                it.remove();
                removed++;
            }
        }
        Dre.LOG.info("Recipes removed: " + item.getUnlocalizedName() + ": " + removed);
    }

    /**
     * After an item use the add-on performed itself in place of a denied Divine use: an item worn out or thrown to nothing leaves the
     * hand with the destroy event, as the game's own use does (the add-on spills loaded ammo on it).
     */
    public static void usedUp(EntityPlayer p, ItemStack s) {
        if (s != null && s.stackSize <= 0 && p.getHeldItem() == s) p.destroyCurrentEquippedItem();
    }
}
