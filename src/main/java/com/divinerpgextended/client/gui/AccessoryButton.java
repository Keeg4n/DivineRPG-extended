package com.divinerpgextended.client.gui;

import java.util.Collections;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.GuiScreenEvent;

import org.lwjgl.opengl.GL11;

import com.divinerpgextended.accessory.Accessories;
import com.divinerpgextended.accessory.AccessoryMessages;
import com.divinerpgextended.client.ClientScreens;
import com.divinerpgextended.core.Net;

/**
 * A small star button for the old accessory slots in the lower right corner of the frame with the player model (the regular inventory
 * and the inventory tab in creative). Visible only while something is left in the old slots
 * ({@link com.divinerpgextended.accessory.Accessories#clientLeftovers}). Steps of {@link ClientScreens}.
 */
public class AccessoryButton {

    private static final int ID = 2401, SIZE = 10;
    private static final ResourceLocation STAR = new ResourceLocation("divinerpgextended", "textures/gui/accessories_star.png");

    /** The button draws only the vanilla button frame and a star on top. */
    private static class StarButton extends GuiButton {

        StarButton(int x, int y) {
            super(ID, x, y, SIZE, SIZE, "");
        }

        @Override
        public void drawButton(Minecraft mc, int mx, int my) {
            // position by the window right now: NEI moves the inventory (potion effects) already during rendering - the button jumped
            if (mc.currentScreen != null) place(this, mc.currentScreen);
            if (!visible) return;
            field_146123_n = mx >= xPosition && my >= yPosition && mx < xPosition + width && my < yPosition + height;
            mc.getTextureManager().bindTexture(buttonTextures);
            GL11.glColor4f(1, 1, 1, 1);
            int v = 46 + getHoverState(field_146123_n) * 20;
            // the vanilla button is 200x20 - take the left and right edges to get a small square one
            drawTexturedModalRect(xPosition, yPosition, 0, v, width / 2, height);
            drawTexturedModalRect(xPosition + width / 2, yPosition, 200 - width / 2, v, width / 2, height);
            drawTexturedModalRect(xPosition, yPosition + height - 2, 0, v + 18, width / 2, 2);
            drawTexturedModalRect(xPosition + width / 2, yPosition + height - 2, 200 - width / 2, v + 18, width / 2, 2);
            mc.getTextureManager().bindTexture(STAR);
            GL11.glEnable(GL11.GL_BLEND);
            Gui.func_146110_a(xPosition + 1, yPosition + 1, 0, 0, SIZE - 2, SIZE - 2, SIZE - 2, SIZE - 2);
            GL11.glDisable(GL11.GL_BLEND);
        }
    }

    private static StarButton button;

    @SuppressWarnings("unchecked")
    public static void onInit(GuiScreenEvent.InitGuiEvent.Post e) {
        if (!(e.gui instanceof GuiInventory || e.gui instanceof GuiContainerCreative)) return;
        button = new StarButton(0, 0);
        place(button, e.gui);
        e.buttonList.add(button);
    }

    /**
     * By the real window coordinates: with potion effects the vanilla inventory shifts to the right, and NEI after
     * initialization puts it back (it moves the effects to its own panel) - so it is recalculated before every draw.
     */
    private static void place(StarButton button, GuiScreen gui) {
        if (!Accessories.clientLeftovers || !(gui instanceof GuiInventory || gui instanceof GuiContainerCreative)) {
            button.visible = false;
            return;
        }
        GuiContainer c = (GuiContainer) gui;
        int left = c.guiLeft, top = c.guiTop;
        // lower right corner of the frame with the model: in the regular inventory the frame is 26..77 x 8..78, in creative 27..61 x 5..50
        if (gui instanceof GuiInventory) {
            button.visible = true;
            button.xPosition = left + 77 - SIZE - 1;
            button.yPosition = top + 78 - SIZE - 1;
        } else {
            button.visible = ((GuiContainerCreative) gui).func_147056_g() == CreativeTabs.tabInventory.getTabIndex();
            button.xPosition = left + 61 - SIZE - 1;
            button.yPosition = top + 50 - SIZE - 1;
        }
    }

    public static void onDrawPre(GuiScreenEvent.DrawScreenEvent.Pre e) {
        if (button != null && (e.gui instanceof GuiInventory || e.gui instanceof GuiContainerCreative)) place(button, e.gui);
    }

    public static void onAction(GuiScreenEvent.ActionPerformedEvent.Pre e) {
        if (e.button.id != ID || !(e.gui instanceof GuiInventory || e.gui instanceof GuiContainerCreative)) return;
        Net.CH.sendToServer(new AccessoryMessages.Open());
        e.setCanceled(true);
    }

    /** The "Accessories" tooltip on hover. */
    public static void onDraw(GuiScreenEvent.DrawScreenEvent.Post e) {
        if (button == null || !button.visible || !(e.gui instanceof GuiInventory || e.gui instanceof GuiContainerCreative)) return;
        if (e.mouseX < button.xPosition || e.mouseY < button.yPosition || e.mouseX >= button.xPosition + SIZE
            || e.mouseY >= button.yPosition + SIZE) return;
        HoverBox.draw(Collections.singletonList(StatCollector.translateToLocal("dre.accessories.title")), e.mouseX, e.mouseY, e.gui);
    }
}
