package com.divinerpgextended.world.twilight;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraftforge.common.util.FakePlayer;

import com.divinerpgextended.accessory.Accessories;
import com.divinerpgextended.core.Config;
import com.divinerpgextended.core.Net;
import com.divinerpgextended.core.PlayerData;
import com.divinerpgextended.gear.DivineSet;
import com.divinerpgextended.gear.Gear;
import com.divinerpgextended.gear.HomeArmor;
import com.divinerpgextended.realm.Realm;
import com.divinerpgextended.trinket.Trinket;
import com.divinerpgextended.util.DreUtil;
import com.divinerpgextended.wanderer.ArmorData;
import com.divinerpgextended.wanderer.Perk;
import com.divinerpgextended.wanderer.PerkEffects;

import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * The sun of Eden does not set: underground mobs burn in it, and the player also overheats. The 0-100 scale grows under open sky over
 * {@link #FULL_SECONDS} seconds, falls in shade and faster in water. Thresholds: 50 - weakness, 75 - nausea as well, 100 - you burn until you
 * cool down. The Frozen set and Sun Halo do not heat up at all; fire armor, the Eden set, Wanderer armor from Eden and up, and the cold perk - twice as slowly.
 */
public class EdenSun {

    public static final float FULL_SECONDS = 300F, SHADE_COOL = 1F, WATER_COOL = 5F, AWAY_COOL = 5F;
    private static final String KEY = "dreSunHeat";

    public static float heat(EntityPlayer p) {
        return PlayerData.get(p).getFloat(KEY);
    }

    public static void setHeat(EntityPlayer p, float v) {
        PlayerData.get(p).setFloat(KEY, v);
    }

    /** How many times faster than normal this player heats up in the sun. */
    public static float rate(EntityPlayer p) {
        if (Gear.wears(p, DivineSet.FROZEN) || Accessories.wears(p, Trinket.SUN_HALO)) return 0F;
        return PerkEffects.wearsFireArmor(p) || HomeArmor.wears(p, TwilightWorld.EDEN, false) || ArmorData.equippedTier(p) >= 2 || ArmorData.hasEquippedPerk(p, Perk.COLD_AURA) ? 0.5F : 1F;
    }

    /** One second of the player. */
    public static void step(EntityPlayer p) {
        float before = heat(p), h = before;
        boolean eden = Realm.EDEN.is(p.dimension) && Config.edenSun && !p.capabilities.isCreativeMode;
        if (!eden) h -= AWAY_COOL;
        else if (p.isInWater()) h -= WATER_COOL;
        else if (WorldWeather.open(p) && rate(p) > 0) h += 100F / FULL_SECONDS * rate(p);
        else h -= SHADE_COOL;
        h = Math.max(0, Math.min(100, h));
        setHeat(p, h);
        if (!eden) return;
        apply(p, h);
        if (before < 50 && h >= 50) p.addChatMessage(new ChatComponentTranslation("dre.chat.sun_hot"));
        if (before < 100 && h >= 100) p.addChatMessage(new ChatComponentTranslation("dre.chat.sun_burn"));
    }

    private static void apply(EntityPlayer p, float h) {
        if (h >= 50) p.addPotionEffect(new PotionEffect(Potion.weakness.id, 40, 0, true));
        if (h >= 75) p.addPotionEffect(new PotionEffect(Potion.confusion.id, 100, 0, true));
        if (h >= 100) p.setFire(2);
    }

    /** What was last sent to each player entity: {heat bits, phase, dimension, ticksExisted}. Weak keys by identity (a respawned player is new). */
    private static final java.util.concurrent.ConcurrentMap<EntityPlayer, int[]> SENT = new com.google.common.collect.MapMaker().weakKeys().makeMap();

    /** Once a second: the heat step; the heat and the weather phase go to the client when they differ from what it was last sent. */
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        EntityPlayer p = e.player;
        if (e.phase != TickEvent.Phase.END || p.worldObj.isRemote || p.ticksExisted % 20 != 0) return;
        float was = heat(p);
        step(p);
        boolean weather = Realm.WILDWOOD.is(p.dimension) || Realm.APALACHIA.is(p.dimension);
        if (!(p instanceof EntityPlayerMP) || p instanceof FakePlayer || !(weather || Realm.EDEN.is(p.dimension) || was > 0))
            return;
        float heat = heat(p);
        int phase = weather ? WorldWeather.get(p.worldObj).phase : WorldWeather.CALM;
        int[] last = SENT.get(p);
        if (last != null && last[0] == Float.floatToIntBits(heat) && last[1] == phase && last[2] == p.dimension && p.ticksExisted - last[3] < DreUtil.SYNC_KEEP_ALIVE) return;
        SENT.put(p, new int[] { Float.floatToIntBits(heat), phase, p.dimension, p.ticksExisted });
        Net.CH.sendTo(new WorldStateMessage(heat, phase), (EntityPlayerMP) p);
    }
}
