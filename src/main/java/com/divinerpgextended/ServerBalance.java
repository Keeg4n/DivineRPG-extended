package com.divinerpgextended;

import net.minecraft.entity.player.EntityPlayerMP;

import com.divinerpgextended.cold.ColdHandler;

import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;

import io.netty.buffer.ByteBuf;

/**
 * Balance values the client only shows (tooltips, NEI pages): the server's, sent at every login; until the first one arrives - the
 * client's own config. The game itself keeps reading {@link Config}. The client must not write the server's numbers into Config: in single
 * player the integrated server reads the same fields. In single player the integrated server sends its own (= local) values.
 */
public final class ServerBalance {

    public static double wormChance = Config.wormChance, wormRainChance = Config.wormRainChance, netherSmeltChance = Config.netherSmeltChance,
        jungleDebuffSpeed = Config.jungleDebuffSpeed;
    public static int upgradeTwilightFuelCount = Config.upgradeTwilightFuelCount, upgradeR8Spirits = Config.upgradeR8Spirits;
    public static boolean iceFreeze = Config.iceFreeze;

    private ServerBalance() {}

    public static void registerMessages() {
        ColdHandler.NET.registerMessage(Handler.class, Values.class, 31, Side.CLIENT);
    }

    /** A step of PlayerSessions.login. */
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.player instanceof EntityPlayerMP) ColdHandler.NET.sendTo(new Values(true), (EntityPlayerMP) e.player);
    }

    public static class Values implements IMessage {

        double wormChance, wormRainChance, netherSmeltChance, jungleDebuffSpeed;
        int upgradeTwilightFuelCount, upgradeR8Spirits;
        boolean iceFreeze;

        public Values() {}

        Values(boolean fromConfig) {
            wormChance = Config.wormChance;
            wormRainChance = Config.wormRainChance;
            netherSmeltChance = Config.netherSmeltChance;
            jungleDebuffSpeed = Config.jungleDebuffSpeed;
            upgradeTwilightFuelCount = Config.upgradeTwilightFuelCount;
            upgradeR8Spirits = Config.upgradeR8Spirits;
            iceFreeze = Config.iceFreeze;
        }

        @Override
        public void toBytes(ByteBuf b) {
            b.writeDouble(wormChance);
            b.writeDouble(wormRainChance);
            b.writeDouble(netherSmeltChance);
            b.writeDouble(jungleDebuffSpeed);
            b.writeInt(upgradeTwilightFuelCount);
            b.writeInt(upgradeR8Spirits);
            b.writeBoolean(iceFreeze);
        }

        @Override
        public void fromBytes(ByteBuf b) {
            wormChance = b.readDouble();
            wormRainChance = b.readDouble();
            netherSmeltChance = b.readDouble();
            jungleDebuffSpeed = b.readDouble();
            upgradeTwilightFuelCount = b.readInt();
            upgradeR8Spirits = b.readInt();
            iceFreeze = b.readBoolean();
        }
    }

    public static class Handler implements IMessageHandler<Values, IMessage> {

        @Override
        public IMessage onMessage(Values m, MessageContext ctx) {
            wormChance = m.wormChance;
            wormRainChance = m.wormRainChance;
            netherSmeltChance = m.netherSmeltChance;
            jungleDebuffSpeed = m.jungleDebuffSpeed;
            upgradeTwilightFuelCount = m.upgradeTwilightFuelCount;
            upgradeR8Spirits = m.upgradeR8Spirits;
            iceFreeze = m.iceFreeze;
            return null;
        }
    }
}
