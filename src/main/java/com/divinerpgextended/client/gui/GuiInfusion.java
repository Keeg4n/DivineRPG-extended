package com.divinerpgextended.client.gui;

import java.awt.Color;

import net.divinerpg.blocks.vethea.container.tileentity.TileEntityInfusionTable;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.divinerpgextended.vethea.ContainerInfusion;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The infusion altar window: DivineRPG's own look (its texture, the result's name in blue above the slots) over {@link ContainerInfusion}. */
@SideOnly(Side.CLIENT)
public class GuiInfusion extends GuiContainer {

    private static final ResourceLocation TEX = new ResourceLocation("divinerpg", "textures/gui/infusionTable.png");

    public GuiInfusion(InventoryPlayer inv, TileEntityInfusionTable altar) {
        super(new ContainerInfusion(inv, altar));
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float pt, int mx, int my) {
        GL11.glColor4f(1F, 1F, 1F, 1F);
        mc.getTextureManager().bindTexture(TEX);
        drawTexturedModalRect((width - xSize) / 2, (height - ySize) / 2, 0, 0, xSize, ySize);
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        super.drawScreen(mx, my, pt);
        ItemStack out = inventorySlots.getSlot(2).getStack();
        if (out != null) drawString(fontRendererObj, out.getDisplayName(), width / 2 - 50, height / 2 - 65, Color.blue.getRGB());
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
