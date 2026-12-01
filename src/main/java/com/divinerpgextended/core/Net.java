package com.divinerpgextended.core;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/**
 * The add-on's network channel and the one list of its messages (the message classes stay with their features). The channel name
 * "dre_cold" is historical: the Iceika cold was its first message.
 * <p>
 * The discriminators are on the wire: a client and a server of this version must agree on them, so a number never changes and the
 * number of a removed message is not reused. A new message takes a free number.
 */
public final class Net {

    public static final SimpleNetworkWrapper CH = NetworkRegistry.INSTANCE.newSimpleChannel("dre_cold");

    // server -> client unless marked "to server"
    static final int COLD = 0;
    static final int MERCHANT_OPEN = 1;
    static final int MERCHANT_SUMMON = 2; // to server
    static final int ARCANA_MAX = 3;
    static final int ACCESSORY_OPEN = 4; // to server
    static final int BOSS_PROGRESS = 5;
    static final int JUMP_SYNC = 6;
    static final int JUMP = 7; // to server
    static final int DEBUG_STATE = 8;
    static final int CARPET_STATE = 9;
    static final int QUIVER_SYNC = 10;
    static final int BESTIARY_OPEN = 11;
    // 12 is free
    static final int ENDER_BLINK = 13; // to server
    static final int ENDER_FAIL = 14;
    static final int AMMO_LOAD = 15; // to server
    // 16-19 are free
    static final int EASTER_TOGGLE = 20;
    static final int MELEE_SYNC = 21;
    static final int FROST_FX = 22;
    static final int ENCHANT_SYNC = 23;
    static final int NOTE_FX = 24;
    static final int DREAM_WATER_WORLDS = 25;
    // 26-29 are free
    static final int SHADOW_SPEED = 30;
    static final int SERVER_BALANCE = 31;
    // 32-39 are free
    static final int WORLD_STATE = 40;

    private Net() {}

    /** Once, in preInit. The side is where the message is handled. */
    public static void register() {
        CH.registerMessage(com.divinerpgextended.cold.ColdMessage.Handler.class, com.divinerpgextended.cold.ColdMessage.class, COLD, Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.arcana.MerchantMessages.OpenHandler.class, com.divinerpgextended.arcana.MerchantMessages.Open.class,
            MERCHANT_OPEN, Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.arcana.MerchantMessages.SummonHandler.class, com.divinerpgextended.arcana.MerchantMessages.Summon.class,
            MERCHANT_SUMMON, Side.SERVER);
        CH.registerMessage(com.divinerpgextended.arcana.MerchantMessages.ArcanaMaxHandler.class,
            com.divinerpgextended.arcana.MerchantMessages.ArcanaMax.class, ARCANA_MAX, Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.accessory.AccessoryMessages.OpenHandler.class, com.divinerpgextended.accessory.AccessoryMessages.Open.class,
            ACCESSORY_OPEN, Side.SERVER);
        CH.registerMessage(com.divinerpgextended.boss.ProgressSync.Handler.class, com.divinerpgextended.boss.ProgressSync.Mask.class, BOSS_PROGRESS,
            Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.trinket.DoubleJump.SyncHandler.class, com.divinerpgextended.trinket.DoubleJump.Sync.class, JUMP_SYNC,
            Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.trinket.DoubleJump.JumpHandler.class, com.divinerpgextended.trinket.DoubleJump.Jump.class, JUMP,
            Side.SERVER);
        CH.registerMessage(com.divinerpgextended.debug.Debug.StateHandler.class, com.divinerpgextended.debug.Debug.State.class, DEBUG_STATE, Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.trinket.DoubleJump.CarpetStateHandler.class, com.divinerpgextended.trinket.DoubleJump.CarpetState.class,
            CARPET_STATE, Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.perk.RangedRoles.QuiverSyncHandler.class, com.divinerpgextended.perk.RangedRoles.QuiverSync.class,
            QUIVER_SYNC, Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.bestiary.Bestiary.OpenHandler.class, com.divinerpgextended.bestiary.Bestiary.Open.class, BESTIARY_OPEN,
            Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.boss.EnderGear.BlinkHandler.class, com.divinerpgextended.boss.EnderGear.Blink.class, ENDER_BLINK,
            Side.SERVER);
        CH.registerMessage(com.divinerpgextended.boss.EnderGear.FailHandler.class, com.divinerpgextended.boss.EnderGear.Fail.class, ENDER_FAIL,
            Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.perk.AmmoLoad.Handler.class, com.divinerpgextended.perk.AmmoLoad.Load.class, AMMO_LOAD, Side.SERVER);
        CH.registerMessage(com.divinerpgextended.easter.Easter.ToggleHandler.class, com.divinerpgextended.easter.Easter.Toggle.class, EASTER_TOGGLE,
            Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.perk.MeleeRoles.SyncHandler.class, com.divinerpgextended.perk.MeleeRoles.Sync.class, MELEE_SYNC,
            Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.perk.FrostBite.FxHandler.class, com.divinerpgextended.perk.FrostBite.Fx.class, FROST_FX, Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.perk.DreEnchants.SyncHandler.class, com.divinerpgextended.perk.DreEnchants.Sync.class, ENCHANT_SYNC,
            Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.world.NoteInstruments.FxHandler.class, com.divinerpgextended.world.NoteInstruments.Fx.class, NOTE_FX,
            Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.block.DreamWaterWorlds.Handler.class, com.divinerpgextended.block.DreamWaterWorlds.Sync.class,
            DREAM_WATER_WORLDS, Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.perk.PerkEffects.ShadowSpeedHandler.class, com.divinerpgextended.perk.PerkEffects.ShadowSpeed.class,
            SHADOW_SPEED, Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.ServerBalance.Handler.class, com.divinerpgextended.ServerBalance.Values.class, SERVER_BALANCE,
            Side.CLIENT);
        CH.registerMessage(com.divinerpgextended.world.twilight.WorldStateMessage.Handler.class, com.divinerpgextended.world.twilight.WorldStateMessage.class,
            WORLD_STATE, Side.CLIENT);
    }
}
