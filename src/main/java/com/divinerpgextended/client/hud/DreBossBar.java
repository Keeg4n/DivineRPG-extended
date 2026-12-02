package com.divinerpgextended.client.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderLivingEvent;

import org.lwjgl.opengl.GL11;

import com.divinerpgextended.entity.EntityAncientDramcryx;
import com.divinerpgextended.entity.EntityAncientGolem;
import com.divinerpgextended.entity.EntityCarcinus;
import com.divinerpgextended.entity.EntityFrostColossus;
import com.divinerpgextended.entity.EntityGreatCadillion;
import com.divinerpgextended.entity.EntityLichKing;
import com.divinerpgextended.entity.EntitySnowGlacon;
import com.divinerpgextended.entity.EntityWarriorKing;
import com.divinerpgextended.entity.EntityWindLord;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The health bar of our bosses like Divine's: a 182x20 texture for each boss, a colored strip on top with patterns
 * and the name written in, the same gray one below. The gray one is drawn in full and the colored one over it by health fraction. Our bosses do not
 * show the vanilla bar.
 */
@SideOnly(Side.CLIENT)
public class DreBossBar {

    private static float health;
    private static long shownAt = -1000;
    private static String theme;
    /** Draws the strips: drawTexturedModalRect is not static. */
    private static final Gui GUI = new Gui();
    /** The strip texture by theme, made once instead of every frame. */
    private static final java.util.Map<String, ResourceLocation> TEX = new java.util.HashMap<String, ResourceLocation>();

    /**
     * Every frame a living entity is drawn (its renderer's doRender, cancelled draws too): one of our bosses shows its bar, so the bar is up while
     * the boss is on screen and for a second after.
     */
    public static void onRender(RenderLivingEvent.Pre e) {
        if (e.entity instanceof EntityLiving) show((EntityLiving) e.entity);
    }

    private static void show(EntityLiving e) {
        String t = themeOf(e);
        if (t == null) return;
        health = e.getHealth() / e.getMaxHealth();
        theme = t;
        shownAt = e.worldObj.getTotalWorldTime();
    }

    private static String themeOf(EntityLiving e) {
        if (e instanceof EntityCarcinus) return "sea";
        if (e instanceof EntitySnowGlacon) return "frost";
        if (e instanceof EntityFrostColossus) return "colossus";
        if (e instanceof EntityLichKing) return "lich";
        if (e instanceof EntityAncientGolem) return "golem";
        if (e instanceof EntityWarriorKing) return "king";
        if (e instanceof EntityWindLord) return "windlord";
        if (e instanceof EntityAncientDramcryx) return "dramcryx";
        if (e instanceof EntityGreatCadillion) {
            String[] v = { "eden", "wildwood", "apalachia", "skythern" };
            return v[Math.max(0, Math.min(3, ((EntityGreatCadillion) e).getVariant()))];
        }
        return null;
    }

    public static void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || theme == null || mc.theWorld.getTotalWorldTime() - shownAt > 20) return;
        int x = event.resolution.getScaledWidth() / 2 - 91, y = 12, len = 183;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT); // the blend stays with the bar
        try {
            GL11.glColor4f(1, 1, 1, 1);
            GL11.glEnable(GL11.GL_BLEND);
            ResourceLocation tex = TEX.get(theme);
            if (tex == null) TEX.put(theme, tex = new ResourceLocation("divinerpgextended", "textures/gui/bossbar_" + theme + ".png"));
            mc.getTextureManager().bindTexture(tex);
            GUI.drawTexturedModalRect(x, y, 0, 10, len, 10); // gray strip (lost health)
            int fill = (int) (Math.max(0, Math.min(1, health)) * len);
            if (fill > 0) GUI.drawTexturedModalRect(x, y, 0, 0, fill, 10); // colored by health, the name is written into the texture
            GL11.glColor4f(1, 1, 1, 1);
        } finally {
            GL11.glPopAttrib();
        }
    }
}
