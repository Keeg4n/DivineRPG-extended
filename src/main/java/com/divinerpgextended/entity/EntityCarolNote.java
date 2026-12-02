package com.divinerpgextended.entity;

import net.divinerpg.entities.iceika.projectile.EntityCarol;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

import com.divinerpgextended.ranged.NetherArsenal;

/**
 * The Sound of Carols' note as the add-on fires it ({@link NetherArsenal#onMusicUse}): DivineRPG's carol (damage, particles, look) that
 * flies without falling, bounces off walls and lives {@link NetherArsenal#NOTE_LIFE} ticks.
 */
public class EntityCarolNote extends EntityCarol {

    public EntityCarolNote(World w) {
        super(w);
    }

    public EntityCarolNote(World w, EntityLivingBase by) {
        super(w, by);
    }

    @Override
    protected float getGravityVelocity() {
        return 0;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        NetherArsenal.noteTick(this);
    }
}
