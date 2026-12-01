package com.divinerpgextended.perk;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;

import com.divinerpgextended.core.Trace;
import com.divinerpgextended.gear.DivineSet;
import com.divinerpgextended.gear.Gear;

import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * In Divine healing is hardcoded as "while health is below 20": Vemos (+0.1 per tick), Wildwood in water (+0.25 per tick), feeding a
 * pet bunny. Above 10 hearts (General statues, pets trained by Zelus) it does not work. Here the same
 * healing continues from 20 up to the real maximum; below 20 Divine heals itself, so there is no double healing.
 */
public class OverHealth {

    public static void onTick(TickEvent.PlayerTickEvent e) {
        EntityPlayer p = e.player;
        if (e.phase != TickEvent.Phase.END || p.worldObj.isRemote) return;
        float hp = p.getHealth(), max = p.getMaxHealth();
        if (hp < 20.0F || hp >= max || hp <= 0) return;
        if (Gear.wears(p, DivineSet.VEMOS)) {
            p.setHealth(Math.min(hp + 0.1F, max));
            if (p.ticksExisted % 20 == 0 && Trace.on(p)) Trace.note(p, "Vemos set: healing above 20 (up to " + max + ")");
        } else if (p.isInsideOfMaterial(Material.water) && Gear.wears(p, DivineSet.WILDWOOD)) {
            p.heal(0.25F);
            if (p.ticksExisted % 20 == 0 && Trace.on(p)) Trace.note(p, "Wildwood set in water: healing above 20 (up to " + max + ")");
        }
    }

}
