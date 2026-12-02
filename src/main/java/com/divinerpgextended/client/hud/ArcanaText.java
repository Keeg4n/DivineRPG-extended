package com.divinerpgextended.client.hud;

import net.divinerpg.client.ArcanaRenderer;
import net.divinerpg.utils.config.ConfigurationHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;

import org.lwjgl.opengl.GL11;

import com.divinerpgextended.magic.ArcanaReserve;

import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * A number over the Divine arcana bar: "current/maximum". The bar has the same length at any maximum (full = 100 pixels),
 * and without the number the growth of the maximum from Vatticus's research is not visible.
 */
public class ArcanaText {

    /**
     * The Divine client adds +1 ahead on its own every tick, while the server sends the exact value - the number jumps by
     * one. We show the largest over the last ticks (spending is visible with a delay of a couple of ticks), not above the maximum.
     */
    private static final float[] last = new float[4];
    private static int at;
    /** The last drawn "current/maximum" and its numbers. */
    private static String text;
    private static int textValue, textMax;

    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        last[at = (at + 1) % last.length] = Math.min(ArcanaRenderer.value, ArcanaReserve.clientMax());
    }

    private static float shown() {
        float v = Math.min(ArcanaRenderer.value, ArcanaReserve.clientMax());
        // real spending (more than 2) is visible at once; jitter of one is suppressed
        for (float x : last) if (x > v && x - v <= 2) v = x;
        return v;
    }

    public static void onRender(TickEvent.RenderTickEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e.phase != TickEvent.Phase.END || mc.currentScreen != null || mc.thePlayer == null || mc.gameSettings.hideGUI) return;
        ScaledResolution r = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        int x = r.getScaledWidth() - ConfigurationHelper.arcanaX, y = r.getScaledHeight() - ConfigurationHelper.arcanaY;
        int v = (int) shown(), max = (int) ArcanaReserve.clientMax();
        if (text == null || v != textValue || max != textMax) { // the same string, built only when a number changes
            textValue = v;
            textMax = max;
            text = v + "/" + max;
        }
        String t = text;
        FontRenderer f = mc.fontRenderer;
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        f.drawStringWithShadow(t, x + 50 - f.getStringWidth(t) / 2, y + 1, 0xFFFFFF);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
    }
}
