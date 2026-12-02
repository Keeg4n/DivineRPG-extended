package com.divinerpgextended.progress;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

import net.divinerpg.entities.vanilla.EntityAyeraco;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import com.divinerpgextended.Config;
import com.divinerpgextended.DreAchievements;
import com.divinerpgextended.boss.Boss;
import com.divinerpgextended.boss.BossDrops;
import com.divinerpgextended.boss.MortumArenaBosses;
import com.divinerpgextended.entity.EntityFrostColossus;
import com.divinerpgextended.trinket.AccessorySources;
import com.divinerpgextended.trinket.Trinket;


/**
 * Counts the boss for all players who dealt damage to it, not just the one who finished it. The same players, if they have reached the
 * boss's stage, get its accessories - also the Frost Colossus pauldron (the Lich King's stage) and the Ayeraco wing (everyone who hit any
 * dragon of the horde, when the last one falls).
 */
public class BossTracker {

    private static final Map<EntityLivingBase, Set<UUID>> attackers = new WeakHashMap<EntityLivingBase, Set<UUID>>();
    /** Ayeraco: who hit the fallen dragons of the horde - passed on to the living ones, the last one gives the wing to all of them. */
    private static final Map<EntityLivingBase, Set<UUID>> horde = new WeakHashMap<EntityLivingBase, Set<UUID>>();

    /** Tracked: the recorded bosses, the Ayeraco dragons and the Frost Colossus. */
    static boolean tracked(Entity e) {
        return Boss.of(e) != null || e instanceof EntityAyeraco || e instanceof EntityFrostColossus;
    }

    public static void onHurt(LivingHurtEvent event) {
        if (event.entityLiving.worldObj.isRemote || !tracked(event.entityLiving)) return;
        Entity source = event.source.getEntity();
        if (source instanceof EntityPlayer) {
            Set<UUID> set = attackers.get(event.entityLiving);
            if (set == null) {
                set = new HashSet<UUID>();
                attackers.put(event.entityLiving, set);
            }
            set.add(((EntityPlayer) source).getUniqueID());
        }
    }

    public static void onDeath(LivingDeathEvent event) {
        if (event.entityLiving.worldObj.isRemote) return;
        Boss boss = Boss.of(event.entityLiving);
        if (!tracked(event.entityLiving)) return;

        Set<UUID> ids = attackers.remove(event.entityLiving);
        if (ids == null) ids = new HashSet<UUID>();
        Entity killer = event.source.getEntity();
        if (killer instanceof EntityPlayer) ids.add(((EntityPlayer) killer).getUniqueID());
        if (boss == Boss.TWINS) { // the brother is still alive - no victory; those who hit this brother are counted together with the last one
            EntityLivingBase brother = MortumArenaBosses.brother(event.entityLiving, 64);
            if (brother != null) {
                Set<UUID> rest = attackers.get(brother);
                if (rest == null) attackers.put(brother, rest = new HashSet<UUID>());
                rest.addAll(ids);
                return;
            }
        }

        // stage: in the Overworld, the Nether and the End, a player who has not reached the boss gets neither a share nor a victory; if nobody reached it - nothing drops
        boolean anyReady = ids.isEmpty();
        for (Object o : MinecraftServer.getServer().getConfigurationManager().playerEntityList) {
            EntityPlayerMP player = (EntityPlayerMP) o;
            if (!ids.contains(player.getUniqueID())) continue;
            if (ProgressSpawns.bossReady(player, event.entityLiving)) anyReady = true;
            else {
                String need = ProgressSpawns.bossNeedKey(event.entityLiving);
                ChatComponentTranslation early = new ChatComponentTranslation("dre.chat.boss_too_early", new ChatComponentTranslation("entity." + EntityList.getEntityString(event.entityLiving) + ".name"),
                    need == null ? "?" : new ChatComponentTranslation(need));
                early.getChatStyle().setColor(EnumChatFormatting.GRAY);
                player.addChatMessage(early);
            }
        }
        if (!anyReady && Config.lowRankNoDrops) ProgressSpawns.markNoDrops(event.entityLiving);
        if (boss == null) { // the Colossus and the Ayeraco horde: the victory is not recorded, the accessory - to the ready ones who fought
            Set<UUID> to = ids;
            Trinket t = Trinket.COLOSSUS_PAULDRON;
            if (event.entityLiving instanceof EntityAyeraco) {
                Set<UUID> all = horde.remove(event.entityLiving);
                to = all == null ? new HashSet<UUID>() : all;
                to.addAll(ids);
                java.util.List<EntityLivingBase> alive = flockAlive(event.entityLiving);
                for (EntityLivingBase a : alive) {
                    Set<UUID> s = horde.get(a);
                    if (s == null) horde.put(a, s = new HashSet<UUID>());
                    s.addAll(to);
                }
                if (!alive.isEmpty()) return; // the wing - when the last of the five falls
                t = Trinket.AYERACO_WING;
            }
            for (Object o : MinecraftServer.getServer().getConfigurationManager().playerEntityList) {
                EntityPlayerMP player = (EntityPlayerMP) o;
                if (to.contains(player.getUniqueID()) && ProgressSpawns.bossReady(player, event.entityLiving))
                    AccessorySources.reward(player, t, event.entityLiving);
            }
            return;
        }

        for (Object o : MinecraftServer.getServer()
            .getConfigurationManager().playerEntityList) {
            EntityPlayerMP player = (EntityPlayerMP) o;
            if (ids.contains(player.getUniqueID()) && !ProgressSpawns.bossReady(player, event.entityLiving)) continue;
            if (ids.contains(player.getUniqueID())) {
                AccessorySources.reward(player, boss.trinket(), event.entityLiving);
                AccessorySources.reward(player, boss.extraTrinket(), event.entityLiving);
                BossDrops.reward(player, boss, event.entityLiving); // Tsunami Bow, summoning anchors
            }
            int rankWas = ProgressSpawns.rank(player);
            if (ids.contains(player.getUniqueID()) && BossProgress.grant(player, boss)) {
                ProgressSync.send(player);
                int rankNow = ProgressSpawns.rank(player);
                if (rankNow > rankWas) {
                    ChatComponentTranslation up = new ChatComponentTranslation("dre.chat.rank_up", rankNow);
                    up.getChatStyle().setColor(EnumChatFormatting.GOLD);
                    player.addChatMessage(up);
                }
                DreAchievements.give(player, DreAchievements.forBoss(boss));
                ChatComponentTranslation msg = new ChatComponentTranslation(
                    "dre.chat.boss_unlocked",
                    new ChatComponentTranslation(boss.langKey()));
                msg.getChatStyle()
                    .setColor(EnumChatFormatting.GOLD);
                player.addChatMessage(msg);
                lore(player, boss);
            }
        }
    }

    /** The living dragons of the same Ayeraco horde (within the arena range). */
    static java.util.List<EntityLivingBase> flockAlive(EntityLivingBase dead) {
        java.util.List<EntityLivingBase> l = new java.util.ArrayList<EntityLivingBase>();
        for (Object o : dead.worldObj.getEntitiesWithinAABB(EntityAyeraco.class, dead.boundingBox.expand(128, 96, 128)))
            if (o != dead && ((EntityLivingBase) o).isEntityAlive()) l.add((EntityLivingBase) o);
        return l;
    }

    /** What changed in the world after the first victory: an atmospheric line and an ominous sound (if the boss has one). */
    private static void lore(EntityPlayerMP player, Boss boss) {
        String key = "dre.lore." + boss.name().toLowerCase();
        if (!StatCollector.canTranslate(key)) return;
        ChatComponentTranslation lore = new ChatComponentTranslation(key);
        lore.getChatStyle().setColor(EnumChatFormatting.DARK_PURPLE).setItalic(true);
        player.addChatMessage(lore);
        player.playerNetServerHandler.sendPacket(new S29PacketSoundEffect(
            boss == Boss.ANCIENT_ENTITY ? "mob.enderdragon.growl" : "ambient.cave.cave", player.posX, player.posY,
            player.posZ, 0.8F, 0.7F));
    }
}
