package com.divinerpgextended.core;

import java.util.Random;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.WorldEvent;

import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * What common code asks of the client. Common code calls {@link Dre#client} and never a class of client/: on a dedicated server that
 * is these defaults (nothing happens and no client class is loaded), on a client it is ClientProxy, which passes each call on to its
 * class in client/.
 */
public interface ClientSide {

    /** Starts a tooltip line that stays visible without Shift (client/tooltip/TooltipShift): two invisible color resets. */
    String TOOLTIP_KEEP = "§r§r";

    /** The player of this client (null on a dedicated server). */
    default EntityPlayer player() {
        return null;
    }

    /** Client-only steps of the player's tick (rules/Ticks). */
    default void playerTick(TickEvent.PlayerTickEvent e) {}

    /** Client-only steps of a click (rules/PlayerActions). */
    default void interact(PlayerInteractEvent e) {}

    /** Client-only steps when the client's world unloads: disconnect, world change (rules/WorldRules). */
    default void worldUnload(WorldEvent.Unload e) {}

    /** The Memory Crystal screen (arcana/MerchantMessages). */
    default void openMemoryCrystal(int met, int unlocked) {}

    /** The bestiary screen (bestiary/Bestiary). */
    default void openBestiary(NBTTagCompound kills, int claimed) {}

    /** Particles of a world torch with this key at its head (block/BlockWorldTorch). */
    default void torchParticles(World w, String key, double x, double y, double z, Random r) {}

    /** Bubbles of a lit Water Lure Torch (block/BlockLureTorch). */
    default void lureBubbles(World w, double x, double y, double z, Random r) {}

    /** The model of a Wanderer armor piece of a tier with its own look (wanderer/ItemWandererArmor). */
    @SideOnly(Side.CLIENT)
    default ModelBiped wandererArmorModel(int tier, int armorType, int color) {
        return null;
    }
}
