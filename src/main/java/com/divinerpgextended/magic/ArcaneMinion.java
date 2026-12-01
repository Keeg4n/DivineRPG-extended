package com.divinerpgextended.magic;

import net.minecraft.entity.player.EntityPlayer;

/**
 * A minion of a player's arcane magic: the anchor summons ({@link AnchorSummons.Summon}) and the ghost from the ghost bone
 * ({@link EntityArcaneWraith}). Only these implement it: it stands for "a summon or the ghost".
 */
public interface ArcaneMinion {

    /** The owner or null. */
    EntityPlayer owner();
}
