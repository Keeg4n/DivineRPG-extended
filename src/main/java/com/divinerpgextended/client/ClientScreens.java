package com.divinerpgextended.client;

import net.minecraftforge.client.event.GuiScreenEvent;

import com.divinerpgextended.client.gui.AccessoryButton;
import com.divinerpgextended.client.gui.MilestoneBadge;
import com.divinerpgextended.core.Steps;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * The screen pipeline: what the add-on puts into screens it does not own - the widgets in the player model frame of the inventory, the
 * old accessory slots button ({@link AccessoryButton}) and the progress badge ({@link MilestoneBadge}).
 */
public class ClientScreens {

    @SubscribeEvent
    public void init(GuiScreenEvent.InitGuiEvent.Post e) {
        AccessoryButton.onInit(e);
        MilestoneBadge.onInit(e);
    }

    @SubscribeEvent
    public void drawPre(GuiScreenEvent.DrawScreenEvent.Pre e) {
        AccessoryButton.onDrawPre(e);
    }

    @SubscribeEvent
    public void action(GuiScreenEvent.ActionPerformedEvent.Pre e) {
        Steps.run(e, AccessoryButton::onAction);
    }

    /** Tooltips of the widgets: after the screen, over everything. */
    @SubscribeEvent
    public void drawPost(GuiScreenEvent.DrawScreenEvent.Post e) {
        AccessoryButton.onDraw(e);
        MilestoneBadge.onDraw(e);
    }
}
