package com.divinerpgextended.setup;

import com.divinerpgextended.accessory.AccessoryMessages;
import com.divinerpgextended.arcana.MerchantMessages;
import com.divinerpgextended.bestiary.Bestiary;
import com.divinerpgextended.block.DreamWaterWorlds;
import com.divinerpgextended.cold.ColdMessage;
import com.divinerpgextended.core.Net;
import com.divinerpgextended.core.ServerBalance;
import com.divinerpgextended.debug.Debug;
import com.divinerpgextended.easter.Easter;
import com.divinerpgextended.gear.EnderGear;
import com.divinerpgextended.progress.ProgressSync;
import com.divinerpgextended.ranged.AmmoLoad;
import com.divinerpgextended.ranged.RangedRoles;
import com.divinerpgextended.trinket.DoubleJump;
import com.divinerpgextended.wanderer.PerkEffects;
import com.divinerpgextended.weapon.DreEnchants;
import com.divinerpgextended.weapon.FrostBite;
import com.divinerpgextended.weapon.MeleeRoles;
import com.divinerpgextended.world.NoteInstruments;
import com.divinerpgextended.world.twilight.WorldStateMessage;

import cpw.mods.fml.relauncher.Side;

/**
 * The one list of the add-on's network messages on the channel {@link Net#CH} (the message classes stay with their features).
 * <p>
 * The discriminators are on the wire: a client and a server of this version must agree on them, so a number never changes and the
 * number of a removed message is not reused. A new message takes a free number.
 */
public final class Messages {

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

    private Messages() {}

    /** Once, in preInit. The side is where the message is handled. */
    public static void register() {
        Net.CH.registerMessage(ColdMessage.Handler.class, ColdMessage.class, COLD, Side.CLIENT);
        Net.CH.registerMessage(MerchantMessages.OpenHandler.class, MerchantMessages.Open.class,
            MERCHANT_OPEN, Side.CLIENT);
        Net.CH.registerMessage(MerchantMessages.SummonHandler.class, MerchantMessages.Summon.class,
            MERCHANT_SUMMON, Side.SERVER);
        Net.CH.registerMessage(MerchantMessages.ArcanaMaxHandler.class,
            MerchantMessages.ArcanaMax.class, ARCANA_MAX, Side.CLIENT);
        Net.CH.registerMessage(AccessoryMessages.OpenHandler.class, AccessoryMessages.Open.class,
            ACCESSORY_OPEN, Side.SERVER);
        Net.CH.registerMessage(ProgressSync.Handler.class, ProgressSync.Mask.class, BOSS_PROGRESS,
            Side.CLIENT);
        Net.CH.registerMessage(DoubleJump.SyncHandler.class, DoubleJump.Sync.class, JUMP_SYNC,
            Side.CLIENT);
        Net.CH.registerMessage(DoubleJump.JumpHandler.class, DoubleJump.Jump.class, JUMP,
            Side.SERVER);
        Net.CH.registerMessage(Debug.StateHandler.class, Debug.State.class, DEBUG_STATE, Side.CLIENT);
        Net.CH.registerMessage(DoubleJump.CarpetStateHandler.class, DoubleJump.CarpetState.class,
            CARPET_STATE, Side.CLIENT);
        Net.CH.registerMessage(RangedRoles.QuiverSyncHandler.class, RangedRoles.QuiverSync.class,
            QUIVER_SYNC, Side.CLIENT);
        Net.CH.registerMessage(Bestiary.OpenHandler.class, Bestiary.Open.class, BESTIARY_OPEN,
            Side.CLIENT);
        Net.CH.registerMessage(EnderGear.BlinkHandler.class, EnderGear.Blink.class, ENDER_BLINK,
            Side.SERVER);
        Net.CH.registerMessage(EnderGear.FailHandler.class, EnderGear.Fail.class, ENDER_FAIL,
            Side.CLIENT);
        Net.CH.registerMessage(AmmoLoad.Handler.class, AmmoLoad.Load.class, AMMO_LOAD, Side.SERVER);
        Net.CH.registerMessage(Easter.ToggleHandler.class, Easter.Toggle.class, EASTER_TOGGLE,
            Side.CLIENT);
        Net.CH.registerMessage(MeleeRoles.SyncHandler.class, MeleeRoles.Sync.class, MELEE_SYNC,
            Side.CLIENT);
        Net.CH.registerMessage(FrostBite.FxHandler.class, FrostBite.Fx.class, FROST_FX, Side.CLIENT);
        Net.CH.registerMessage(DreEnchants.SyncHandler.class, DreEnchants.Sync.class, ENCHANT_SYNC,
            Side.CLIENT);
        Net.CH.registerMessage(NoteInstruments.FxHandler.class, NoteInstruments.Fx.class, NOTE_FX,
            Side.CLIENT);
        Net.CH.registerMessage(DreamWaterWorlds.Handler.class, DreamWaterWorlds.Sync.class,
            DREAM_WATER_WORLDS, Side.CLIENT);
        Net.CH.registerMessage(PerkEffects.ShadowSpeedHandler.class, PerkEffects.ShadowSpeed.class,
            SHADOW_SPEED, Side.CLIENT);
        Net.CH.registerMessage(ServerBalance.Handler.class, ServerBalance.Values.class, SERVER_BALANCE,
            Side.CLIENT);
        Net.CH.registerMessage(WorldStateMessage.Handler.class, WorldStateMessage.class,
            WORLD_STATE, Side.CLIENT);
    }
}
