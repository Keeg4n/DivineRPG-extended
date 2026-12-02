package com.divinerpgextended.client.render;

import net.divinerpg.client.render.entity.vanilla.model.ModelDramcryx;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.divinerpgextended.entity.EntityAncientDramcryx;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Ancient Dramcryx: the model and texture of the Jungle Dramcryx from Divine, three times larger and mossy; darkens when stunned. */
@SideOnly(Side.CLIENT)
public class RenderAncientDramcryx extends RenderLiving {

    private static final ResourceLocation TEX = new ResourceLocation("divinerpg", "textures/mobs/jungleDramcryx.png");
    /** A crown between the ears: to tell it from ordinary Jungle Dramcryxes. */
    private final BossCrown crown;

    public RenderAncientDramcryx() {
        super(new ModelDramcryx(), 2.4F);
        crown = new BossCrown(((ModelDramcryx) mainModel).WolfHead, 2F, -3F, 0F, 5F, 0x5AD05A);
    }

    @Override
    protected void renderModel(EntityLivingBase e, float f, float f1, float f2, float f3, float f4, float scale) {
        super.renderModel(e, f, f1, f2, f3, f4, scale);
        if (!e.isInvisible()) crown.render(scale);
    }

    @Override
    protected void preRenderCallback(EntityLivingBase e, float partial) {
        float s = EntityAncientDramcryx.SCALE;
        GL11.glScalef(s, s, s);
        float k = ((EntityAncientDramcryx) e).stunned() ? 0.6F : 1.0F;
        GL11.glColor4f(0.75F * k, 0.95F * k, 0.55F * k, 1.0F); // moss and age
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity e) {
        return TEX;
    }
}
