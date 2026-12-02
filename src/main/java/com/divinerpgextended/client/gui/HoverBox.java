package com.divinerpgextended.client.gui;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.RenderHelper;

import org.lwjgl.opengl.GL11;

/**
 * A tooltip drawn like the vanilla item one, for widgets a screen does not own (GuiScreen.drawHoveringText is protected): the first
 * line is set apart, the box moves left at the right edge of the screen and up at the bottom.
 */
final class HoverBox extends Gui {

    private static final HoverBox BOX = new HoverBox();
    private static final int BACK = 0xF0100010, EDGE_TOP = 0x505000FF, EDGE_BOTTOM = (EDGE_TOP & 0xFEFEFE) >> 1 | EDGE_TOP & 0xFF000000;

    private HoverBox() {}

    static void draw(List<String> lines, int mouseX, int mouseY, GuiScreen screen) {
        if (lines.isEmpty()) return;
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int w = 0;
        for (String s : lines) w = Math.max(w, font.getStringWidth(s));
        int h = 8 + (lines.size() > 1 ? 2 + (lines.size() - 1) * 10 : 0);
        int x = mouseX + 12, y = mouseY - 12;
        if (x + w > screen.width) x -= 28 + w;
        if (y + h + 6 > screen.height) y = screen.height - h - 6;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT); // a container screen ends its frame with item lighting on: the text would be shaded
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        BOX.drawGradientRect(x - 3, y - 4, x + w + 3, y - 3, BACK, BACK);
        BOX.drawGradientRect(x - 3, y + h + 3, x + w + 3, y + h + 4, BACK, BACK);
        BOX.drawGradientRect(x - 3, y - 3, x + w + 3, y + h + 3, BACK, BACK);
        BOX.drawGradientRect(x - 4, y - 3, x - 3, y + h + 3, BACK, BACK);
        BOX.drawGradientRect(x + w + 3, y - 3, x + w + 4, y + h + 3, BACK, BACK);
        BOX.drawGradientRect(x - 3, y - 2, x - 2, y + h + 2, EDGE_TOP, EDGE_BOTTOM);
        BOX.drawGradientRect(x + w + 2, y - 2, x + w + 3, y + h + 2, EDGE_TOP, EDGE_BOTTOM);
        BOX.drawGradientRect(x - 3, y - 3, x + w + 3, y - 2, EDGE_TOP, EDGE_TOP);
        BOX.drawGradientRect(x - 3, y + h + 2, x + w + 3, y + h + 3, EDGE_BOTTOM, EDGE_BOTTOM);
        for (int i = 0; i < lines.size(); i++) {
            font.drawStringWithShadow(lines.get(i), x, y, 0xFFFFFF);
            y += i == 0 ? 12 : 10;
        }
        GL11.glPopAttrib();
    }
}
