package com.divinerpgextended.core;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/**
 * A right click on an entity that the add-on answers instead of the entity's own interact. The entity's interact would answer true, and
 * the client would not use the held item then; a cancelled EntityInteractEvent answers false, and the client goes on to fire
 * RIGHT_CLICK_AIR and use the held item (Minecraft.func_147121_ag, in the same call). {@link #answer} cancels the click and, on the
 * client, marks that use to be skipped ({@link #onUse}).
 */
public final class EntityClicks {

    private EntityClicks() {}

    /** Client thread only: the world time of the last answered click, -1 - none waiting. */
    private static long answeredAt = -1;

    /** The add-on answered this click (both sides): no interact of the entity, no use of the held item after it. */
    public static void answer(EntityInteractEvent e) {
        e.setCanceled(true);
        EntityPlayer p = e.entityPlayer;
        if (p.worldObj.isRemote) answeredAt = p.worldObj.getTotalWorldTime();
    }

    /** PlayerInteractEvent step, first of all (client): the right click into the air that follows an answered entity click is not a use. */
    public static void onUse(PlayerInteractEvent e) {
        if (!e.entityPlayer.worldObj.isRemote || answeredAt < 0 || e.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR) return;
        boolean same = answeredAt == e.entityPlayer.worldObj.getTotalWorldTime();
        answeredAt = -1;
        if (same) e.setCanceled(true);
    }
}
