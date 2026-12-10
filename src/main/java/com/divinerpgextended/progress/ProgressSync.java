package com.divinerpgextended.progress;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

import com.divinerpgextended.DivineRPGExtended;
import com.divinerpgextended.util.DreUtil;
import com.divinerpgextended.boss.Boss;
import com.divinerpgextended.core.Net;
import com.divinerpgextended.vethea.VetheaFloors;

import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

import io.netty.buffer.ByteBuf;

/**
 * To the client - which bosses are killed. Needed by Divine merchants: their window builds the trade list on the client, and for the list by
 * progress to match the server's, the client must know the progress. Sent on login, right after a boss is counted, and when the
 * once-a-second check sees a change since the last send (a new entity after respawn, another world, or every {@link com.divinerpgextended.util.DreUtil#SYNC_KEEP_ALIVE} ticks in
 * case of desync - sent anyway).
 */
public class ProgressSync {

    private static int clientMask, clientDream;
    /** What was last sent to each player entity: {mask, dream, dimension, ticksExisted}. Weak keys by identity (a respawned player is new). */
    private static final java.util.concurrent.ConcurrentMap<EntityPlayer, int[]> SENT = new com.google.common.collect.MapMaker().weakKeys().makeMap();

    /**
     * The player's Dream gifts (Vethea bosses) - on the client from what was sent; for other players the client does not know and treats the dream as
     * conquered (their nightmare does not interfere with anything on this client).
     */
    public static int dream(EntityPlayer p) {
        return p == DivineRPGExtended.proxy.clientPlayer() ? clientDream : -1;
    }

    /** The client player's killed bosses as last sent ({@link BossProgress#mask} on the server). */
    public static int clientMask() {
        return clientMask;
    }

    /** Whether the boss is killed - on the server from the player's data, on the client from the sent mask. */
    public static boolean has(EntityPlayer p, Boss b) {
        if (p.worldObj.isRemote) return (clientMask & b.bit()) != 0;
        return BossProgress.has(p, b);
    }

    public static void send(EntityPlayer p) {
        if (p instanceof EntityPlayerMP) send((EntityPlayerMP) p, BossProgress.mask(p), VetheaFloors.dreamMask(p));
    }

    private static void send(EntityPlayerMP p, int mask, int dream) {
        SENT.put(p, new int[] { mask, dream, p.dimension, p.ticksExisted });
        Net.CH.sendTo(new Mask(mask, dream), p);
    }

    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        send(e.player);
    }

    public static void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.player.worldObj.isRemote || e.player.ticksExisted % 20 != 0 || !(e.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP p = (EntityPlayerMP) e.player;
        int mask = BossProgress.mask(p), dream = VetheaFloors.dreamMask(p);
        int[] last = SENT.get(p);
        if (last != null && last[0] == mask && last[1] == dream && last[2] == p.dimension && p.ticksExisted - last[3] < DreUtil.SYNC_KEEP_ALIVE) return;
        send(p, mask, dream);
    }

    public static class Mask implements IMessage {

        int mask, dream;

        public Mask() {}

        Mask(int mask, int dream) {
            this.mask = mask;
            this.dream = dream;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            mask = buf.readInt();
            dream = buf.isReadable(4) ? buf.readInt() : 0;
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeInt(mask);
            buf.writeInt(dream);
        }
    }

    public static class Handler implements IMessageHandler<Mask, IMessage> {

        @Override
        public IMessage onMessage(Mask msg, MessageContext ctx) {
            clientMask = msg.mask;
            clientDream = msg.dream;
            return null;
        }
    }
}
