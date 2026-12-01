package com.divinerpgextended.accessory;

import io.netty.buffer.ByteBuf;

import net.minecraft.entity.player.EntityPlayerMP;

import com.divinerpgextended.DivineRPGExtended;
import com.divinerpgextended.station.GuiHandler;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

/** Client asks to open the old slots window (a button in the inventory while something lies there). */
public final class AccessoryMessages {

    private AccessoryMessages() {}

    public static class Open implements IMessage {

        @Override
        public void fromBytes(ByteBuf buf) {}

        @Override
        public void toBytes(ByteBuf buf) {}
    }

    public static class OpenHandler implements IMessageHandler<Open, IMessage> {

        @Override
        public IMessage onMessage(Open msg, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            if (!Accessories.of(p).leftovers()) {
                p.addChatMessage(new net.minecraft.util.ChatComponentTranslation("dre.accessories.gone"));
                return null;
            }
            p.openGui(DivineRPGExtended.instance, GuiHandler.ACCESSORIES, p.worldObj, Accessories.unlocked(p), 0, 0);
            return null;
        }
    }
}
