package com.divinerpgextended.accessory;

import net.divinerpg.utils.items.VetheaItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Divine's Miner's Amulet (Haste III while it is there) works when built into the worn armor ({@link Accessories#wearsItem}), not from the
 * inventory. Divine's EventArmorTick (a player tick handler registered before the add-on's, both phases, both sides) gives the haste for an
 * amulet anywhere in the inventory: the add-on gives it for a worn one and takes Divine's off for one that is only carried.
 */
public final class MinersAmulet {

    private MinersAmulet() {}

    /** Divine's haste: Haste III for one tick, refreshed every tick phase. */
    private static final int AMPLIFIER = 2, DURATION = 1;

    /** Player tick step (both phases, after Divine's EventArmorTick). */
    public static void onTick(TickEvent.PlayerTickEvent e) {
        EntityPlayer p = e.player;
        if (!p.worldObj.isRemote && Accessories.wearsItem(p, VetheaItems.minersAmulet)) {
            p.addPotionEffect(new PotionEffect(Potion.digSpeed.id, DURATION, AMPLIFIER, true));
            return;
        }
        if (!p.inventory.hasItem(VetheaItems.minersAmulet)) return;
        // only carried: Divine's haste goes. On the client it is the one Divine added there (ambient); the server's haste of a worn amulet
        // comes to the client as not ambient and stays
        PotionEffect h = p.getActivePotionEffect(Potion.digSpeed);
        if (h != null && h.getAmplifier() == AMPLIFIER && h.getDuration() <= DURATION && (!p.worldObj.isRemote || h.getIsAmbient())) {
            p.removePotionEffect(Potion.digSpeed.id);
        }
    }
}
