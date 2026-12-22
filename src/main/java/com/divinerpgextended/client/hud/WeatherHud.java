package com.divinerpgextended.client.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.lwjgl.opengl.GL11;

import com.divinerpgextended.realm.Realm;
import com.divinerpgextended.world.twilight.WorldStateMessage;
import com.divinerpgextended.world.twilight.WorldWeather;

import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Weather of the Twilight worlds on screen: Eden overheating (a thermometer above the food bar and a haze along the edges), downpour rain in the Wildwood and the rumble of
 * a rockfall in Apalachia. Rain is turned on on the client itself: the server does not know about it in this world, it has the Overworld weather.
 */
@SideOnly(Side.CLIENT)
public class WeatherHud extends Gui {

    /** Colors of the heat thermometer's fill: below 50, from 50, from 75, at 100. */
    private static final int[] HEAT_FILL = { 0xFFE8C040, 0xFFFF9020, 0xFFFF5020, 0xFFFFFFFF };

    public static void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HOTBAR) return;
        Minecraft mc = Minecraft.getMinecraft();
        float heat = WorldStateMessage.clientHeat;
        if (mc.thePlayer == null || !Realm.EDEN.is(mc.thePlayer.dimension) && heat <= 0) return;
        ScaledResolution res = event.resolution;
        int w = res.getScaledWidth(), h = res.getScaledHeight();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDepthMask(false); // see ColdHud: the HUD drawn later must stay visible
        if (heat > 25) haze(w, h, (heat - 25) / 75F);
        ColdHud.thermometer(mc, w, h, heat, 0xFF302010, 0xFF504030, HEAT_FILL, 2); // marks 50 and 75
        GL11.glDepthMask(true);
        GL11.glColor4f(1, 1, 1, 1);
    }

    /** Haze: warm stripes along the edges, fading out toward the center. The four stripes of a step share a color: one draw call each step. */
    private static void haze(int w, int h, float k) {
        int steps = 8, bandX = w / 6, bandY = h / 6;
        for (int s = 0; s < steps; s++) {
            int c = ((int) (k * 0.45F * (1 - s / (float) steps) * 255) << 24) | 0xFF8020;
            int dx = bandX * s / steps, dx2 = bandX * (s + 1) / steps, dy = bandY * s / steps, dy2 = bandY * (s + 1) / steps;
            ColdHud.beginRects(c);
            ColdHud.rect(dx, 0, dx2, h);
            ColdHud.rect(w - dx2, 0, w - dx, h);
            ColdHud.rect(dx2, dy, w - dx2, dy2);
            ColdHud.rect(dx2, h - dy2, w - dx2, h - dy);
            ColdHud.endRects();
        }
    }

    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null || mc.theWorld == null || mc.isGamePaused()) return;
        int phase = WorldStateMessage.clientPhase;
        if (Realm.WILDWOOD.is(mc.thePlayer.dimension)) {
            mc.theWorld.getWorldInfo().setRaining(phase == WorldWeather.ACTIVE);
        } else if (Realm.APALACHIA.is(mc.thePlayer.dimension) && phase != WorldWeather.CALM && mc.thePlayer.ticksExisted % 40 == 0) {
            mc.theWorld.playSound(mc.thePlayer.posX, mc.thePlayer.posY - 3, mc.thePlayer.posZ, "random.explode", phase == WorldWeather.ACTIVE ? 0.35F : 0.15F, 0.4F, false);
        }
    }
}
