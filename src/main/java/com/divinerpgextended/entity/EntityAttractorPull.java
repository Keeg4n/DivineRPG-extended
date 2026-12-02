package com.divinerpgextended.entity;

import net.divinerpg.entities.arcana.projectile.EntityAttractor;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import com.divinerpgextended.world.twilight.SeaWeapons;

/**
 * The Arcanium Attractor's shot as the add-on fires it ({@link SeaWeapons#onAttractorUse}): DivineRPG's attractor (flight, look, life)
 * whose pull goes through {@link SeaWeapons#attract} - players only where PvP is allowed, nothing out of someone else's region.
 */
public class EntityAttractorPull extends EntityAttractor {

    public EntityAttractorPull(World w) {
        super(w);
    }

    public EntityAttractorPull(World w, EntityLivingBase by) {
        super(w, by);
    }

    /** EntityAttractor.onImpact with the add-on's pull. */
    @Override
    protected void onImpact(MovingObjectPosition pos) {
        EntityLivingBase by = getThrower();
        if (pos.entityHit != null && by != null) {
            double x = (by.posX - pos.entityHit.posX) / 5, y = (by.posY - pos.entityHit.posY) / 5, z = (by.posZ - pos.entityHit.posZ) / 5;
            SeaWeapons.attract(pos.entityHit, x, y, z, this);
        }
        setDead();
    }
}
