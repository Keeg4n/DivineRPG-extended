package com.divinerpgextended.entity;

import net.divinerpg.entities.iceika.projectile.EntityMusic;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

import com.divinerpgextended.ranged.NetherArsenal;

/**
 * The Sound of Music's note as the add-on fires it ({@link NetherArsenal#onMusicUse}): DivineRPG's note (damage, particles, look) that
 * flies without falling, bounces off walls and lives {@link NetherArsenal#NOTE_LIFE} ticks.
 */
public class EntityMusicNote extends EntityMusic {

    public EntityMusicNote(World w) {
        super(w);
    }

    public EntityMusicNote(World w, EntityLivingBase by) {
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
