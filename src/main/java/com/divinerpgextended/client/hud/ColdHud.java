package com.divinerpgextended.client.hud;

import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.lwjgl.opengl.GL11;

import com.divinerpgextended.cold.Blizzard;
import com.divinerpgextended.cold.ColdHandler;
import com.divinerpgextended.cold.ColdMessage;

import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Cold on the screen: frost with snowflakes along the edges (thicker as the cold grows) and a thermometer above the food bar. While
 * "Warmed" is active, the thermometer is outlined in orange. In a blizzard where the wind reaches - a white veil, thick fog, snow
 * in the wind and the howl of the wind; before the blizzard the snow already starts to sweep.
 */
@SideOnly(Side.CLIENT)
public class ColdHud extends Gui {

    private static final int FLAKES = 60;
    private static final float[][] flakes = new float[FLAKES][];

    static {
        Random r = new Random(1234);
        for (int i = 0; i < FLAKES; i++) {
            // dots near the screen edges: x, y as fractions of the screen, size, cold threshold of appearance
            float edge = r.nextFloat() * 0.22F;
            int side = r.nextInt(4);
            float along = r.nextFloat();
            float x = side == 0 ? edge : side == 1 ? 1 - edge : along;
            float y = side == 2 ? edge : side == 3 ? 1 - edge : along;
            flakes[i] = new float[] { x, y, 1 + r.nextInt(3), 20 + r.nextFloat() * 80 };
        }
    }

    public static void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HOTBAR) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || !ColdHandler.inIceika(mc.thePlayer) && ColdMessage.clientCold <= 0) return;
        float cold = ColdMessage.clientCold;
        ScaledResolution res = event.resolution;
        int w = res.getScaledWidth(), h = res.getScaledHeight();

        GL11.glEnable(GL11.GL_BLEND);
        // without depth: the rest of the HUD (experience bar, arcana) is drawn deeper than these rectangles and would not pass the depth test
        GL11.glDepthMask(false);
        if (storm(mc)) drawRect(0, 0, w, h, argb(0.28F, 0xF0F6FF)); // white blizzard veil
        if (cold > 15) frost(w, h, (cold - 15) / 85F);
        thermometer(mc, w, h, cold, ColdMessage.clientWarm > 0 ? 0xFFFF9020 : 0xFF202830, 0xFF3A4450, COLD_FILL, 1);
        GL11.glDepthMask(true);
        GL11.glColor4f(1, 1, 1, 1);
    }

    /** A blizzard around and the wind reaches the player. */
    private static boolean storm(Minecraft mc) {
        return mc.thePlayer != null && ColdHandler.inIceika(mc.thePlayer) && ColdMessage.clientPhase == Blizzard.STORM
            && Blizzard.exposed(mc.thePlayer);
    }

    public static void onFog(EntityViewRenderEvent.FogDensity event) {
        if (!storm(Minecraft.getMinecraft())) return;
        GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_EXP);
        event.density = 0.06F;
        event.setCanceled(true);
    }

    public static void onFogColor(EntityViewRenderEvent.FogColors event) {
        if (!storm(Minecraft.getMinecraft())) return;
        event.red = 0.86F;
        event.green = 0.9F;
        event.blue = 0.96F;
    }

    /** Snow in the wind around the player and the howl of the wind. */
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null || mc.isGamePaused()
            || !ColdHandler.inIceika(mc.thePlayer) || ColdMessage.clientPhase == Blizzard.CALM) return;
        boolean full = ColdMessage.clientPhase == Blizzard.STORM;
        float wx = ColdMessage.clientWindX, wz = ColdMessage.clientWindZ;
        Random r = mc.theWorld.rand;
        int n = full ? 30 : 6;
        for (int i = 0; i < n; i++) {
            double x = mc.thePlayer.posX + (r.nextDouble() - 0.5) * 16 - wx * 6;
            double y = mc.thePlayer.posY + (r.nextDouble() - 0.3) * 8;
            double z = mc.thePlayer.posZ + (r.nextDouble() - 0.5) * 16 - wz * 6;
            if (!mc.theWorld.canBlockSeeTheSky((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z))) continue;
            mc.theWorld.spawnParticle("snowshovel", x, y, z, wx * (full ? 0.9 : 0.4), -0.05, wz * (full ? 0.9 : 0.4));
        }
        if (mc.thePlayer.ticksExisted % 50 == 0) {
            float vol = full ? (Blizzard.exposed(mc.thePlayer) ? 0.9F : 0.35F) : 0.25F;
            mc.theWorld.playSound(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, "ambient.weather.rain", vol,
                0.45F, false);
        }
    }

    private static int argb(float a, int rgb) {
        return ((int) (Math.max(0, Math.min(1, a)) * 255) << 24) | rgb;
    }

    /**
     * Frost: light blue stripes along the edges, fading out toward the center, and snowflakes. Up to ~900 rectangles: each run of one
     * color (the four stripes of a step, all the snowflakes) is one draw call with the state Gui.drawRect sets for each of them.
     */
    private static void frost(int w, int h, float k) {
        int steps = 10, bandX = w / 5, bandY = h / 5;
        for (int s = 0; s < steps; s++) {
            float a = k * 0.6F * (1 - s / (float) steps);
            int c = argb(a, 0xDDF2FF);
            int dx = bandX * s / steps, dx2 = bandX * (s + 1) / steps, dy = bandY * s / steps, dy2 = bandY * (s + 1) / steps;
            beginRects(c);
            rect(dx, 0, dx2, h);
            rect(w - dx2, 0, w - dx, h);
            rect(dx2, dy, w - dx2, dy2);
            rect(dx2, h - dy2, w - dx2, h - dy);
            endRects();
        }
        float cold = k * 85 + 15;
        boolean open = false;
        for (float[] f : flakes) {
            if (cold < f[3]) continue;
            int x = (int) (f[0] * w), y = (int) (f[1] * h), s = (int) f[2];
            if (!open) {
                beginRects(argb(0.85F, 0xFFFFFF));
                open = true;
            }
            rect(x - 2 * s, y, x + 2 * s + 1, y + 1); // horizontal
            rect(x, y - 2 * s, x + 1, y + 2 * s + 1); // vertical
            for (int d = 1; d <= s; d++) { // diagonals
                rect(x - d, y - d, x - d + 1, y - d + 1);
                rect(x + d, y - d, x + d + 1, y - d + 1);
                rect(x - d, y + d, x - d + 1, y + d + 1);
                rect(x + d, y + d, x + d + 1, y + d + 1);
            }
        }
        if (open) endRects();
    }

    /** Gui.drawRect split in three: its state and color once for a run of rectangles of one color... */
    static void beginRects(int color) {
        float f3 = (float) (color >> 24 & 255) / 255.0F;
        float f = (float) (color >> 16 & 255) / 255.0F;
        float f1 = (float) (color >> 8 & 255) / 255.0F;
        float f2 = (float) (color & 255) / 255.0F;
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        OpenGlHelper.glBlendFunc(770, 771, 1, 0);
        GL11.glColor4f(f, f1, f2, f3);
        Tessellator.instance.startDrawingQuads();
    }

    /** ...its four vertices for each of them, in its order (the same quads blend the same in one draw call as in many)... */
    static void rect(int left, int top, int right, int bottom) {
        int j1;
        if (left < right) {
            j1 = left;
            left = right;
            right = j1;
        }
        if (top < bottom) {
            j1 = top;
            top = bottom;
            bottom = j1;
        }
        Tessellator t = Tessellator.instance;
        t.addVertex((double) left, (double) bottom, 0.0D);
        t.addVertex((double) right, (double) bottom, 0.0D);
        t.addVertex((double) right, (double) top, 0.0D);
        t.addVertex((double) left, (double) top, 0.0D);
    }

    /** ...and the state it leaves behind. */
    static void endRects() {
        Tessellator.instance.draw();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_BLEND);
    }

    /** Colors of the cold thermometer's fill: below 50, from 50, from 75, at 100. */
    private static final int[] COLD_FILL = { 0xFF3F9AD8, 0xFF7FC8F0, 0xFFBFE8FF, 0xFFFFFFFF };

    /**
     * Thermometer on the right above the food bar (higher than the air bubbles underwater), shared by the cold and the Eden heat: a frame, the
     * empty scale and the fill by value (0..100) in fill[0..3] (below 50, from 50, from 75, at 100); marks at the quarters from firstMark on.
     */
    static void thermometer(Minecraft mc, int w, int h, float value, int frame, int empty, int[] fill, int firstMark) {
        int x = w / 2 + 10, y = h - (mc.thePlayer.isInWater() ? 59 : 49), len = 81;
        drawRect(x - 1, y - 1, x + len + 1, y + 4, frame);
        drawRect(x, y, x + len, y + 3, empty);
        int color = value >= 100 ? fill[3] : value >= 75 ? fill[2] : value >= 50 ? fill[1] : fill[0];
        drawRect(x, y, x + (int) (len * value / 100F), y + 3, color);
        for (int t = firstMark; t < 4; t++) drawRect(x + len * t / 4, y, x + len * t / 4 + 1, y + 3, 0x80000000);
    }
}
