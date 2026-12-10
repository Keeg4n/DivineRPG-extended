package com.divinerpgextended.client;

import com.divinerpgextended.block.BlockDreamWater;
import com.divinerpgextended.client.hud.ArcanaText;
import com.divinerpgextended.client.hud.ColdHud;
import com.divinerpgextended.client.hud.WeatherHud;
import com.divinerpgextended.client.input.DreamWaterView;
import com.divinerpgextended.client.input.FinsClient;
import com.divinerpgextended.client.input.GhostFlight;
import com.divinerpgextended.client.input.HevHop;
import com.divinerpgextended.client.input.ShadowBowMove;
import com.divinerpgextended.client.render.CameraTilt;
import com.divinerpgextended.client.render.NoteParticles;
import com.divinerpgextended.client.render.TwilightRelight;
import com.divinerpgextended.gear.EnderGear;
import com.divinerpgextended.trinket.DoubleJump;
import com.divinerpgextended.wanderer.Satiety;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;

/**
 * The client's timed rules in one place, in order: the player's tick on the client (after the common ones in Ticks) and the client
 * tick. Both phases come here; each step checks its own phase.
 */
public class ClientTicks {

    /** From Ticks.playerTick through Dre.client (ClientProxy): right after the common steps, as when this was its own listener. */
    public static void playerTick(PlayerTickEvent e) {
        DreamWaterView.onTick(e);
        TwilightRelight.onTick(e);
    }

    @SubscribeEvent
    public void clientTick(ClientTickEvent e) {
        BlockDreamWater.Loose.onClient(e);
        GhostFlight.onTick(e);
        HevHop.onTick(e);
        NoteParticles.onTick(e);
        CameraTilt.Follow.onTick(e);
        FinsClient.onTick(e);
        EnderGear.Client.onTick(e);
        Satiety.Client.onTick(e);
        ShadowBowMove.onTick(e);
        WeatherHud.onClientTick(e);
        ColdHud.onClientTick(e);
        DoubleJump.Client.onTick(e);
        ArcanaText.onTick(e);
    }
}
