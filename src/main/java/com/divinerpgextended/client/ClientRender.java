package com.divinerpgextended.client;

import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.TextureStitchEvent;

import com.divinerpgextended.trinket.DoubleJump;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.RenderTickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Everything the add-on hooks into drawing, in one place and in the order the steps run: the HUD, players and mobs (before and after
 * their model), armor models, the last pass of the world, fog, the frame and the texture atlas. Forge calls each event by priority;
 * within one priority the steps go top to bottom. A step that turns the GL matrix before a model (the Apalachia Cart rider, someone
 * upside down in Dream Water) turns it back in its pair after the model, which also comes for cancelled ones. The drawing itself lives
 * with its subjects (HUDs, renderers, models). On both buses: the frame tick comes from FML, the rest from Forge.
 */
@SideOnly(Side.CLIENT)
public class ClientRender {

    @SubscribeEvent
    public void overlay(RenderGameOverlayEvent.Post e) {
        DreBossBar.onOverlay(e);
        SocketTooltip.onOverlay(e);
        WeatherHud.onOverlay(e);
        ColdHud.onOverlay(e);
        DoubleJump.Client.onOverlay(e);
    }

    @SubscribeEvent
    public void playerPre(RenderPlayerEvent.Pre e) {
        ModelWandererArmor.Events.onPre(e);
        DoubleJump.Client.onRenderPlayer(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void playerPreLowest(RenderPlayerEvent.Pre e) {
        RenderSkyCart.Rider.onPre(e);
    }

    @SubscribeEvent(receiveCanceled = true)
    public void playerPost(RenderPlayerEvent.Post e) {
        ModelWandererArmor.Events.onPost(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void playerPostLowest(RenderPlayerEvent.Post e) {
        RenderSkyCart.Rider.onPost(e);
    }

    @SubscribeEvent
    public void armorModel(RenderPlayerEvent.SetArmorModel e) {
        EasterClient.Events.onArmor(e);
        ModelWandererArmor.Events.onArmor(e);
    }

    @SubscribeEvent
    public void playerSpecialsPost(RenderPlayerEvent.Specials.Post e) {
        AccessoryWear.onRender(e);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void livingPreHighest(RenderLivingEvent.Pre e) {
        DreBossBar.onRender(e); // first and for cancelled draws too: the bar follows every doRender of the boss
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void livingPreLowest(RenderLivingEvent.Pre e) {
        RenderSkyCart.Rider.onMobPre(e);
        DreamWaterView.onPre(e);
    }

    @SubscribeEvent
    public void livingPost(RenderLivingEvent.Post e) {
        FrostRender.onPost(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void livingPostLowest(RenderLivingEvent.Post e) {
        RenderSkyCart.Rider.onMobPost(e);
        DreamWaterView.onPost(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void nameTagPreLowest(RenderLivingEvent.Specials.Pre e) {
        DreamWaterView.onNamePre(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void nameTagPostLowest(RenderLivingEvent.Specials.Post e) {
        DreamWaterView.onNamePost(e);
    }

    @SubscribeEvent
    public void worldLast(RenderWorldLastEvent e) {
        DoubleJump.Client.onRenderWorld(e);
    }

    @SubscribeEvent
    public void fogDensity(EntityViewRenderEvent.FogDensity e) {
        ColdHud.onFog(e);
    }

    @SubscribeEvent
    public void fogColors(EntityViewRenderEvent.FogColors e) {
        ColdHud.onFogColor(e);
    }

    @SubscribeEvent
    public void frame(RenderTickEvent e) {
        DreamWaterView.onRenderTick(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void frameLowest(RenderTickEvent e) {
        ArcanaText.onRender(e);
    }

    @SubscribeEvent
    public void stitch(TextureStitchEvent.Pre e) {
        EasterClient.Events.onStitch(e);
        EdenWater.onStitch(e);
    }
}
