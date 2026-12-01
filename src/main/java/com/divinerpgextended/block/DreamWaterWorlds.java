package com.divinerpgextended.block;

import io.netty.buffer.ByteBuf;

import net.divinerpg.utils.config.ConfigurationHelper;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

import com.divinerpgextended.cold.ColdHandler;

import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;

/**
 * Worlds that may hold Dream Water ({@link BlockDreamWater}): Vethea always, any other world once Dream Water is seen in it - placed or
 * flowing ({@link BlockDreamWater#onBlockAdded}) or found in a loading chunk ({@link com.divinerpgextended.world.ChunkScan}; a chunk with
 * Dream Water is saved without the settled mark, so it is scanned on every load). Elsewhere nobody is in Dream Water, and the swimming and
 * sinking rules skip their block checks. The server tells the clients (they compute movement too): all such worlds on login, a new one
 * at once. The list only grows while the game runs - an extra world costs time, never correctness.
 */
public final class DreamWaterWorlds {

    /** Dimensions besides Vethea; copied on change, read without locks (both sides, shared in single player). */
    private static volatile int[] dims = new int[0];

    private DreamWaterWorlds() {}

    public static boolean mayHold(World w) {
        if (w == null) return false;
        int d = w.provider.dimensionId;
        if (d == ConfigurationHelper.vethea) return true;
        for (int x : dims) if (x == d) return true;
        return false;
    }

    private static synchronized boolean add(int d) {
        int[] cur = dims;
        for (int x : cur) if (x == d) return false;
        int[] next = java.util.Arrays.copyOf(cur, cur.length + 1);
        next[cur.length] = d;
        dims = next;
        return true;
    }

    /** Server: Dream Water is in this world - remember it and tell the players. */
    public static void mark(World w) {
        if (w.isRemote || w.provider.dimensionId == ConfigurationHelper.vethea || !add(w.provider.dimensionId)) return;
        net.minecraft.server.MinecraftServer s = net.minecraft.server.MinecraftServer.getServer();
        if (s != null && s.getConfigurationManager() != null && !s.getConfigurationManager().playerEntityList.isEmpty())
            ColdHandler.NET.sendToAll(new Sync(new int[] { w.provider.dimensionId }));
    }

    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        int[] d = dims;
        if (d.length > 0 && e.player instanceof EntityPlayerMP) ColdHandler.NET.sendTo(new Sync(d), (EntityPlayerMP) e.player);
    }

    public static void register() {
        ColdHandler.NET.registerMessage(Handler.class, Sync.class, 25, Side.CLIENT);
    }

    public static class Sync implements IMessage {

        int[] dims;

        public Sync() {}

        Sync(int[] dims) {
            this.dims = dims;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            dims = new int[buf.readShort()];
            for (int i = 0; i < dims.length; i++) dims[i] = buf.readInt();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeShort(dims.length);
            for (int d : dims) buf.writeInt(d);
        }
    }

    public static class Handler implements IMessageHandler<Sync, IMessage> {

        @Override
        public IMessage onMessage(Sync msg, MessageContext ctx) {
            for (int d : msg.dims) add(d);
            return null;
        }
    }
}
