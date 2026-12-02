package com.divinerpgextended.accessory;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentTranslation;

import com.divinerpgextended.DivineRPGExtended;
import com.divinerpgextended.station.GuiHandler;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

import io.netty.buffer.ByteBuf;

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
                p.addChatMessage(new ChatComponentTranslation("dre.accessories.gone"));
                return null;
            }
            p.openGui(DivineRPGExtended.instance, GuiHandler.ACCESSORIES, p.worldObj, Accessories.unlocked(p), 0, 0);
            return null;
        }
    }
}
