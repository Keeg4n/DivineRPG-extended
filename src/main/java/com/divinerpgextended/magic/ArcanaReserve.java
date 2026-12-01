package com.divinerpgextended.magic;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

/**
 * The arcana reserve of a player (DivineRPG had it fixed at 200): 200 + 25 for each Lord Vatticus task, +50 with a full Korma set.
 * The server computes it per player and sends it to the client, which fills and draws the bar to it.
 */
public final class ArcanaReserve {

    public static final float BASE = 200.0F, PER_TASK = 25.0F;
    public static final String TASKS = "dre_vatticus_tasks";

    /** Client copy of the maximum (comes from the server). */
    public static float clientMax = BASE;

    private ArcanaReserve() {}

    public static int tasks(EntityPlayer p) {
        if (p == null) return 0;
        NBTTagCompound d = p.getEntityData();
        return d.hasKey(EntityPlayer.PERSISTED_NBT_TAG) ? d.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).getInteger(TASKS) : 0;
    }

    public static float max(EntityPlayer p) {
        // full Korma set - +50 to the reserve
        return BASE + PER_TASK * tasks(p) + (ArcanaRules.korma(p) ? ArcanaRules.KORMA_MAX : 0);
    }

    public static float clientMax() {
        return clientMax;
    }

    /** The Divine bar is drawn with a width of 12.5 * (arcana / 25): we replace 25 with max / 8 so that full = 100 pixels. */
    public static float clientScale() {
        return clientMax / 8.0F;
    }
}
