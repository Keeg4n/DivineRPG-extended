package com.divinerpgextended.world.twilight;

import net.divinerpg.utils.config.ConfigurationHelper;
import net.divinerpg.utils.items.VanillaItemsArmor;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentTranslation;

import com.divinerpgextended.Config;
import com.divinerpgextended.cold.ColdHandler;
import com.divinerpgextended.item.ArmorData;
import com.divinerpgextended.perk.HomeArmor;
import com.divinerpgextended.perk.Perk;
import com.divinerpgextended.perk.PerkEffects;

import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * The sun of Eden does not set: underground mobs burn in it, and the player also overheats. The 0-100 scale grows under open sky over
 * {@link #FULL_SECONDS} seconds, falls in shade and faster in water. Thresholds: 50 - weakness, 75 - nausea as well, 100 - you burn until you
 * cool down. The Frozen set and Sun Halo do not heat up at all; fire armor, the Eden set, Wanderer armor from Eden and up, and the cold perk - twice as slowly.
 */
public class EdenSun {

    public static final float FULL_SECONDS = 300F, SHADE_COOL = 1F, WATER_COOL = 5F, AWAY_COOL = 5F;
    private static final String KEY = "dreSunHeat";
    private static final Item[] FROZEN = { VanillaItemsArmor.frozenHelmet, VanillaItemsArmor.frozenBody, VanillaItemsArmor.frozenLegs, VanillaItemsArmor.frozenBoots };

    private static NBTTagCompound data(EntityPlayer p) {
        NBTTagCompound d = p.getEntityData();
        if (!d.hasKey(EntityPlayer.PERSISTED_NBT_TAG)) d.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
        return d.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
    }

    public static float heat(EntityPlayer p) {
        return data(p).getFloat(KEY);
    }

    public static void setHeat(EntityPlayer p, float v) {
        data(p).setFloat(KEY, v);
    }

    /** How many times faster than normal this player heats up in the sun. */
    public static float rate(EntityPlayer p) {
        if (PerkEffects.wears(p, FROZEN) || com.divinerpgextended.accessory.Accessories.wears(p, com.divinerpgextended.trinket.Trinket.SUN_HALO)) return 0F;
        return PerkEffects.wearsFireArmor(p) || HomeArmor.wears(p, TwilightWorld.EDEN, false) || ArmorData.equippedTier(p) >= 2 || ArmorData.hasEquippedPerk(p, Perk.COLD_AURA) ? 0.5F : 1F;
    }

    /** One second of the player. */
    public static void step(EntityPlayer p) {
        float before = heat(p), h = before;
        boolean eden = p.dimension == ConfigurationHelper.eden && Config.edenSun && !p.capabilities.isCreativeMode;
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

    /** Even without a change, the state goes to the client once in this many ticks (while it is sent at all). */
    static final int KEEP_ALIVE = 600;
    /** What was last sent to each player entity: {heat bits, phase, dimension, ticksExisted}. Weak keys by identity (a respawned player is new). */
    private static final java.util.concurrent.ConcurrentMap<EntityPlayer, int[]> SENT = new com.google.common.collect.MapMaker().weakKeys().makeMap();

    /** Once a second: the heat step; the heat and the weather phase go to the client when they differ from what it was last sent. */
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        EntityPlayer p = e.player;
        if (e.phase != TickEvent.Phase.END || p.worldObj.isRemote || p.ticksExisted % 20 != 0) return;
        float was = heat(p);
        step(p);
        boolean weather = p.dimension == ConfigurationHelper.wildwood || p.dimension == ConfigurationHelper.apalachia;
        if (!(p instanceof EntityPlayerMP) || p instanceof net.minecraftforge.common.util.FakePlayer || !(weather || p.dimension == ConfigurationHelper.eden || was > 0))
            return;
        float heat = heat(p);
        int phase = weather ? WorldWeather.get(p.worldObj).phase : WorldWeather.CALM;
        int[] last = SENT.get(p);
        if (last != null && last[0] == Float.floatToIntBits(heat) && last[1] == phase && last[2] == p.dimension && p.ticksExisted - last[3] < KEEP_ALIVE) return;
        SENT.put(p, new int[] { Float.floatToIntBits(heat), phase, p.dimension, p.ticksExisted });
        ColdHandler.NET.sendTo(new WorldStateMessage(heat, phase), (EntityPlayerMP) p);
    }
}
