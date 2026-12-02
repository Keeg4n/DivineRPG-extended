package com.divinerpgextended.world.twilight;

import net.divinerpg.entities.base.EntityStats;
import net.divinerpg.entities.twilight.EntityMoonWolf;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;

/**
 * Moon Wolf: a wild one has EntityStats.moonWolfHealth (200), and Divine cuts it to 20 on taming. A tamed one gets the wild health back,
 * healed up: right after taming, and once for those tamed with 20 before.
 */
public final class MoonWolfHealth {

    private MoonWolfHealth() {}

    /** Living update step of a Moon Wolf (LivingTicks, server). */
    public static void onUpdate(LivingUpdateEvent e) {
        EntityMoonWolf w = (EntityMoonWolf) e.entityLiving;
        if (!w.isTamed()) return;
        IAttributeInstance hp = w.getEntityAttribute(SharedMonsterAttributes.maxHealth);
        if (hp.getBaseValue() >= EntityStats.moonWolfHealth) return;
        hp.setBaseValue(EntityStats.moonWolfHealth);
        w.setHealth(w.getMaxHealth());
    }
}
