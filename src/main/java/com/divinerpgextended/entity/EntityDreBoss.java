package com.divinerpgextended.entity;

import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

/**
 * The add-on's own bosses: they use the new AI and never despawn. What else they have in common lives outside: the health bar
 * ({@link com.divinerpgextended.client.hud.DreBossBar}), the arena ({@link com.divinerpgextended.boss.BossArena}) and the marks of their minions
 * ({@link com.divinerpgextended.boss.BossMinions}).
 */
public abstract class EntityDreBoss extends EntityMob implements IBossDisplayData {

    public EntityDreBoss(World world) {
        super(world);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    /** A hint to the players near the fight (24 blocks around, 12 up and down). */
    protected void tell(String key) {
        for (Object o : worldObj.getEntitiesWithinAABB(EntityPlayer.class, boundingBox.expand(24, 12, 24))) ((EntityPlayer) o).addChatMessage(new ChatComponentTranslation(key));
    }
}
