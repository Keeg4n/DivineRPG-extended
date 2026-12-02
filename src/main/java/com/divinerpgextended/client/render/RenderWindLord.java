package com.divinerpgextended.client.render;

import net.divinerpg.client.render.EntityResourceLocation;
import net.divinerpg.client.render.entity.twilight.model.ModelSkythernFiend;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.divinerpgextended.entity.EntityWindLord;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Wind Lord: the Divine Skythern fiend, large, pale blue and translucent, like a cloud. */
@SideOnly(Side.CLIENT)
public class RenderWindLord extends RenderLiving {

    public RenderWindLord() {
        super(new ModelSkythernFiend(), 1.0F);
    }

    /** The blend and the pale tint set in {@link #preRenderCallback} end with the Wind Lord: the next things drawn get the state from before it. */
    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partial) {
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
        try {
            super.doRender(entity, x, y, z, yaw, partial);
        } finally {
            GL11.glPopAttrib();
        }
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partial) {
        GL11.glScalef(EntityWindLord.SCALE * 0.92F, EntityWindLord.SCALE * 0.92F, EntityWindLord.SCALE * 0.92F);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        float pulse = 0.8F + 0.1F * (float) Math.sin((entity.ticksExisted + partial) * 0.1);
        GL11.glColor4f(0.8F, 0.92F, 1.0F, pulse);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return EntityResourceLocation.skythernFiend;
    }
}
