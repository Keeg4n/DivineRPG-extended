package com.divinerpgextended.vethea;

import net.divinerpg.items.vethea.ItemVetheanDisk;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.divinerpgextended.entity.EntityTomahawk;
import com.divinerpgextended.item.ItemTomahawk;

import cpw.mods.fml.common.eventhandler.Event;

/**
 * Vethea disks are thrown like a tomahawk ({@link EntityTomahawk}): not consumed, hit up to three targets in a row and return to
 * the hand themselves; while in flight, a second one cannot be thrown. In Divine the disk left the stack and flew back and forth until caught.
 * The disk's right click into the air ({@link #onUse}): the server denies Divine's throw and throws here ({@link #use}); the client keeps
 * the disk in hand (Divine's client throw takes it off the stack).
 */
public final class DiskThrow {


    private DiskThrow() {}

    /** Disk damage from DivineRPG; not a disk - the damage of the weakest. */
    public static float damage(ItemStack s) {
        return s.getItem() instanceof ItemVetheanDisk ? ((ItemVetheanDisk) s.getItem()).damage : 4F;
    }

    public static void onUse(PlayerInteractEvent e) {
        if (e.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR || e.useItem == Event.Result.DENY) return;
        EntityPlayer p = e.entityPlayer;
        ItemStack s = p.getHeldItem();
        if (s == null || !(s.getItem() instanceof ItemVetheanDisk)) return;
        if (p.worldObj.isRemote) {
            // the client cannot deny (the throw would not reach the server): Divine's client throw takes one off the stack - give it back
            if (!p.capabilities.isCreativeMode) s.stackSize++;
            if (!ItemTomahawk.out(s, p.worldObj.getTotalWorldTime())) p.swingItem();
            return;
        }
        e.useItem = Event.Result.DENY;
        use(s, p.worldObj, p);
    }

    public static ItemStack use(ItemStack s, World w, EntityPlayer p) {
        long now = w.getTotalWorldTime();
        if (ItemTomahawk.out(s, now)) return s;
        if (!w.isRemote) {
            w.spawnEntityInWorld(new EntityTomahawk(w, p, s, damage(s)));
            ItemTomahawk.setOut(s, now + EntityTomahawk.LIFE);
            w.playSoundAtEntity(p, "random.bow", 0.5F, 0.4F / (w.rand.nextFloat() * 0.4F + 0.8F));
        }
        p.swingItem();
        return s;
    }
}
