package com.divinerpgextended.progress;

import net.minecraft.entity.player.EntityPlayer;

import com.divinerpgextended.boss.Boss;
import com.divinerpgextended.core.PlayerData;
import com.divinerpgextended.core.Trace;

/**
 * Which bosses the player has killed. Stored in the player's "persisted" data (PlayerPersisted), which Forge
 * carries over after death.
 */
public final class BossProgress {

    /** Killed bosses: a bit mask in the player's persistent data. */
    public static final String KEY = "divinerpgextended_bosses";

    private BossProgress() {}

    public static int mask(EntityPlayer player) {
        return PlayerData.get(player).getInteger(KEY);
    }

    public static boolean has(EntityPlayer player, Boss boss) {
        return (mask(player) & boss.bit()) != 0;
    }

    /** @return true if the boss was counted for the first time */
    public static boolean grant(EntityPlayer player, Boss boss) {
        int m = mask(player);
        if ((m & boss.bit()) != 0) return false;
        PlayerData.get(player).setInteger(KEY, m | boss.bit());
        if (Trace.on(player)) Trace.note(player, "Boss counted: " + boss.name().toLowerCase());
        return true;
    }

    /** Remove the mark (for the /dreboss command). */
    public static void revoke(EntityPlayer player, Boss boss) {
        PlayerData.get(player).setInteger(KEY, mask(player) & ~boss.bit());
        if (Trace.on(player)) Trace.note(player, "Boss removed: " + boss.name().toLowerCase());
    }
}
