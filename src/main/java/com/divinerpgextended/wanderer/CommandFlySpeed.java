package com.divinerpgextended.wanderer;

import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;

/**
 * /dreflyspeed [N] [player]: flight speed N times the normal one (0.1-10), without a number - normal. Operators only (level 2), and the
 * owner of a single player world even without cheats - vanilla trusts him with movement as well. Flight is computed by the client, so this
 * used to be a client command open to everyone: with Angelic flight or a flight perk any player flew up to ~100 blocks a second, and the
 * server generated and loaded chunks at that pace. Now the server sets the speed: it reaches the client in the vanilla abilities packet and
 * stays with the player, across relogs too, until it is reset or the player respawns (vanilla does not carry abilities over).
 */
public class CommandFlySpeed extends CommandBase {

    private static final float BASE = 0.05F;

    @Override
    public String getCommandName() {
        return "dreflyspeed";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "dre.command.flyspeed.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        MinecraftServer srv = MinecraftServer.getServer();
        if (srv != null && srv.isSinglePlayer() && sender instanceof EntityPlayerMP && sender.getCommandSenderName().equals(srv.getServerOwner()))
            return true;
        return super.canCommandSenderUseCommand(sender);
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length > 2) throw new WrongUsageException(getCommandUsage(sender));
        double mult = args.length == 0 ? 1.0D : parseDoubleBounded(sender, args[0], 0.1D, 10.0D);
        EntityPlayerMP p = args.length > 1 ? getPlayer(sender, args[1]) : getCommandSenderAsPlayer(sender);
        set(p, (float) (BASE * mult));
        String shown = String.format("%.1f", mult);
        if (p == sender) {
            func_152373_a(sender, this, "dre.command.flyspeed.set", shown);
        } else {
            p.addChatMessage(new ChatComponentTranslation("dre.command.flyspeed.set", shown));
            func_152373_a(sender, this, "dre.command.flyspeed.other", p.getCommandSenderName(), shown);
        }
    }

    /** The server cannot call PlayerCapabilities.setFlySpeed (client only) - the speed goes through the abilities tag, then to the client. */
    static void set(EntityPlayerMP p, float speed) {
        NBTTagCompound t = new NBTTagCompound();
        p.capabilities.writeCapabilitiesToNBT(t);
        t.getCompoundTag("abilities").setFloat("flySpeed", speed);
        p.capabilities.readCapabilitiesFromNBT(t);
        p.sendPlayerAbilities();
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        return args.length == 2 ? getListOfStringsMatchingLastWord(args, MinecraftServer.getServer().getAllUsernames()) : null;
    }

    @Override
    public boolean isUsernameIndex(String[] args, int i) {
        return i == 1;
    }
}
