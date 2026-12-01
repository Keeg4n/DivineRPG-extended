package com.divinerpgextended.debug;

import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumChatFormatting;

/** /dredebug - debugging for yourself: details in chat and a CSV log in logs/dre-debug. */
public class CommandDreDebug extends CommandBase {

    @Override
    public String getCommandName() {
        return "dredebug";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/dredebug [on|off|status] | /dredebug <chat|file|mobs> <on|off>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    private static boolean flag(String v) {
        if ("on".equalsIgnoreCase(v)) return true;
        if ("off".equalsIgnoreCase(v)) return false;
        throw new WrongUsageException("/dredebug <chat|file|mobs> <on|off>");
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        EntityPlayerMP p = getCommandSenderAsPlayer(sender);
        String op = args.length == 0 ? "status" : args[0].toLowerCase();
        Debug.Flags f = Debug.ON.get(p.getUniqueID());
        if (op.equals("on")) {
            f = Debug.start(p);
            Debug.sendState(p, f.file);
            DebugWatch.tap(p);
            Debug.file(p, "debug", "on", "");
            status(p, f);
            return;
        }
        if (op.equals("off")) {
            if (f != null) Debug.file(p, "debug", "off", "");
            Debug.stop(p);
            Debug.sendState(p, false);
            DebugEvents.cleanup();
            Debug.chat(p, EnumChatFormatting.GRAY, "Debug is off.");
            return;
        }
        if (op.equals("status")) {
            status(p, f);
            return;
        }
        if (args.length < 2) throw new WrongUsageException(getCommandUsage(sender));
        f = Debug.start(p);
        boolean v = flag(args[1]);
        if (op.equals("chat")) f.chat = v;
        else if (op.equals("file")) f.file = v;
        else if (op.equals("mobs")) f.mobs = v;
        else throw new WrongUsageException(getCommandUsage(sender));
        Debug.sendState(p, f.file);
        status(p, f);
    }

    private static void status(EntityPlayerMP p, Debug.Flags f) {
        if (f == null) {
            Debug.chat(p, EnumChatFormatting.GRAY, "Debug is off. /dredebug on - turn on.");
            return;
        }
        Debug.chat(p, EnumChatFormatting.GOLD, "Debug: chat " + (f.chat ? "on" : "off") + ", file " + (f.file ? "on" : "off")
            + ", nearby mob fights " + (f.mobs ? "on" : "off"));
        if (f.file) Debug.chat(p, EnumChatFormatting.GRAY, "File: " + Debug.log().file().getAbsolutePath()
            + " (keys are written alongside, to the -client.csv file)");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length == 1) return getListOfStringsMatchingLastWord(args, "on", "off", "status", "chat", "file", "mobs");
        if (args.length == 2) return getListOfStringsMatchingLastWord(args, "on", "off");
        return null;
    }
}
