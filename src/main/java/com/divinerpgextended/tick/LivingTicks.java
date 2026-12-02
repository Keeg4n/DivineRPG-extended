package com.divinerpgextended.tick;

import com.divinerpgextended.boss.Boss;
import net.divinerpg.entities.base.EntityDivineRPGBoss;
import net.divinerpg.entities.base.EntityDivineRPGTameable;
import net.divinerpg.entities.base.EntityDivineRPGVillager;
import net.divinerpg.entities.twilight.EntityMoonWolf;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;

import com.divinerpgextended.arcana.ArcanaMerchants;
import com.divinerpgextended.arcana.PetTraining;
import com.divinerpgextended.block.BlockDreamWater;
import com.divinerpgextended.boss.AyeracoHorde;
import com.divinerpgextended.boss.BossArena;
import com.divinerpgextended.boss.BossMinions;
import com.divinerpgextended.boss.KingRace;
import com.divinerpgextended.boss.LairSummons;
import com.divinerpgextended.boss.MortumArenaBosses;
import com.divinerpgextended.boss.MortumBosses;
import com.divinerpgextended.boss.WatcherHunt;
import com.divinerpgextended.core.Steps;
import com.divinerpgextended.magic.ArcanePhases;
import com.divinerpgextended.perk.AquatoothEffects;
import com.divinerpgextended.perk.ColorGear;
import com.divinerpgextended.perk.FrostBite;
import com.divinerpgextended.perk.HomeArmor;
import com.divinerpgextended.perk.Scythe;
import com.divinerpgextended.perk.SetPerks;
import com.divinerpgextended.vethea.HiveSwarm;
import com.divinerpgextended.vethea.LunaFight;
import com.divinerpgextended.world.twilight.MoonWolfHealth;
import com.divinerpgextended.world.twilight.SkythernWinds;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Every rule of the add-on that runs on a living entity's update (LivingUpdateEvent: every living entity, every tick), in the order they
 * apply. The update fires so often that each step names the entities it is for, and the others pass it with one instanceof. The steps
 * run on the server only, except the ones marked "also on the client"; within one priority they go top to bottom, and once a step
 * cancels the update the rest are skipped (as on the bus, {@link Steps#live}).
 */
public class LivingTicks {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void updateHighest(LivingUpdateEvent e) {
        if (e.entityLiving.worldObj.isRemote) return;
        BossMinions.onTurn(e); // whose turn it is: a mob that appears during a Divine boss's turn is its minion
    }

    @SubscribeEvent
    public void update(LivingUpdateEvent e) {
        EntityLivingBase m = e.entityLiving;
        if (m.worldObj.isRemote) {
            BlockDreamWater.Swim.onUpdate(e); // also on the client
            return;
        }
        boolean living = m instanceof EntityLiving, player = m instanceof EntityPlayer;
        boolean divineBoss = m instanceof EntityDivineRPGBoss;
        if (Steps.live(e)) AquatoothEffects.onUpdate(e);
        if (Steps.live(e) && living) FrostBite.onUpdate(e);
        if (Steps.live(e) && living) Scythe.onUpdate(e);
        if (Steps.live(e)) LairSummons.onUpdate(e);
        if (Steps.live(e) && player) HomeArmor.onUpdate(e);
        if (Steps.live(e) && player) SetPerks.onUpdate(e);
        if (Steps.live(e) && m instanceof EntityMob) SkythernWinds.onUpdate(e);
        if (Steps.live(e) && Boss.isBoss(m)) BossArena.onUpdate(e);
        if (Steps.live(e) && player) ColorGear.onUpdate(e);
        if (Steps.live(e) && m instanceof EntityDivineRPGVillager) ArcanaMerchants.onUpdate(e); // a summoned merchant leaves
        if (Steps.live(e) && m instanceof EntityDivineRPGTameable) PetTraining.onUpdate(e); // trained pets' skills
        if (Steps.live(e) && m instanceof EntityMoonWolf) MoonWolfHealth.onUpdate(e); // a tamed one keeps its wild health
        if (Steps.live(e)) BossMinions.onUpdate(e);
        // the fights the add-on gives Divine bosses: their turns run after the rules above, right before Divine's own onLivingUpdate
        if (Steps.live(e) && divineBoss) MortumArenaBosses.onUpdate(e);
        if (Steps.live(e) && divineBoss) MortumBosses.onUpdate(e);
        if (Steps.live(e) && divineBoss) ArcanePhases.onUpdate(e);
        if (Steps.live(e) && divineBoss) HiveSwarm.onUpdate(e);
        if (Steps.live(e) && divineBoss) LunaFight.onUpdate(e);
        if (Steps.live(e) && divineBoss) KingRace.onUpdate(e);
        if (Steps.live(e) && divineBoss) WatcherHunt.onUpdate(e);
        if (Steps.live(e) && divineBoss) AyeracoHorde.onUpdate(e);
        if (Steps.live(e)) BlockDreamWater.Swim.onUpdate(e); // also on the client
    }
}
