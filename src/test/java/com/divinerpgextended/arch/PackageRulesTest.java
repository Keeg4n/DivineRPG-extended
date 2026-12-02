package com.divinerpgextended.arch;

import static org.junit.Assert.fail;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.Test;

import com.divinerpgextended.arch.SourceTree.Source;

/**
 * Which add-on package may use which (docs/ARCHITECTURE.md): core uses no other add-on package; compat and debug use only core (and
 * themselves); only client/ and the two proxies use client/. A use is an import or a fully qualified name of a class in the other
 * package. The uses that break a rule today are listed in {@link #ALLOWED}, one per line; the list only shrinks: a new use fails, and
 * so does a listed one that is gone (remove its line).
 */
public class PackageRulesTest {

    /** "file -> used class" (below com.divinerpgextended) that break a rule today. Never add a line. */
    static final List<String> ALLOWED = Arrays.asList(
        // core: the one list of network messages names every feature's message classes
        "core/Net.java -> ServerBalance",
        "core/Net.java -> accessory.AccessoryMessages",
        "core/Net.java -> arcana.MerchantMessages",
        "core/Net.java -> bestiary.Bestiary",
        "core/Net.java -> block.DreamWaterWorlds",
        "core/Net.java -> gear.EnderGear",
        "core/Net.java -> progress.ProgressSync",
        "core/Net.java -> cold.ColdMessage",
        "core/Net.java -> debug.Debug",
        "core/Net.java -> easter.Easter",
        "core/Net.java -> ranged.AmmoLoad",
        "core/Net.java -> weapon.DreEnchants",
        "core/Net.java -> weapon.FrostBite",
        "core/Net.java -> weapon.MeleeRoles",
        "core/Net.java -> wanderer.PerkEffects",
        "core/Net.java -> ranged.RangedRoles",
        "core/Net.java -> trinket.DoubleJump",
        "core/Net.java -> world.NoteInstruments",
        "core/Net.java -> world.twilight.WorldStateMessage",
        // compat: the mod's logger
        "compat/Bukkit.java -> DivineRPGExtended",
        "compat/HawkEye.java -> DivineRPGExtended",
        // debug: the state snapshots read feature state
        "debug/DebugEvents.java -> accessory.Accessories",
        "debug/DebugEvents.java -> accessory.Sockets",
        "debug/DebugEvents.java -> progress.ProgressSpawns",
        "debug/DebugEvents.java -> cold.ColdHandler",
        "debug/DebugEvents.java -> wanderer.ArmorData",
        "debug/DebugEvents.java -> magic.ArcanaReserve",
        "debug/DebugEvents.java -> ranged.Ammo",
        "debug/DebugEvents.java -> vethea.Nightmare",
        "debug/DebugWatch.java -> accessory.Accessories",
        "debug/DebugWatch.java -> accessory.Sockets",
        "debug/DebugWatch.java -> boss.Boss",
        // client/ from common code: GUIs opened by the GUI handler or a message, client hooks of the coremod, tooltips and models
        "arcana/MerchantMessages.java -> client.gui.GuiMemoryCrystal",
        "asm/hooks/CameraHooks.java -> client.render.CameraTilt",
        "asm/hooks/EasterHooks.java -> client.render.EasterClient",
        "bestiary/Bestiary.java -> client.gui.GuiBestiary",
        "block/BlockLureTorch.java -> client.render.TorchFX",
        "block/BlockWorldTorch.java -> client.render.TorchFX",
        "item/ItemPetWhistle.java -> client.tooltip.TooltipShift",
        "wanderer/ItemWandererArmor.java -> client.render.ModelWandererArmor",
        "magic/ItemArcanePotion.java -> client.tooltip.TooltipShift",
        "station/GuiHandler.java -> client.gui.GuiAccessories",
        "station/GuiHandler.java -> client.gui.GuiArcaneBrewer",
        "station/GuiHandler.java -> client.gui.GuiInfusion");

    private static final Pattern IMPORT = Pattern.compile("^\\s*import\\s+(?:static\\s+)?com\\.divinerpgextended\\.([\\w.]+?)(\\.\\*)?\\s*;",
        Pattern.MULTILINE);
    private static final Pattern FQN = Pattern.compile("\\bcom\\s*\\.\\s*divinerpgextended\\s*\\.\\s*((?:[a-z_]\\w*\\s*\\.\\s*)*[A-Z]\\w*)");

    /** The add-on classes (or "pkg.*") a file names outside its own top-level package. */
    static Set<String> uses(Source s) {
        Set<String> out = new TreeSet<String>();
        Matcher m = IMPORT.matcher(s.code);
        while (m.find()) add(s, out, m.group(1), m.group(2) != null);
        for (String line : s.bare.split("\n")) {
            String t = line.trim();
            if (t.startsWith("import ") || t.startsWith("package ")) continue;
            m = FQN.matcher(line);
            while (m.find()) add(s, out, m.group(1).replaceAll("\\s", ""), false);
        }
        return out;
    }

    private static void add(Source s, Set<String> out, String name, boolean star) {
        List<String> seg = new ArrayList<String>();
        for (String p : name.split("\\.")) {
            seg.add(p);
            if (Character.isUpperCase(p.charAt(0))) break;
        }
        String target = String.join(".", seg) + (star && !Character.isUpperCase(seg.get(seg.size() - 1).charAt(0)) ? ".*" : "");
        if (!top(target).equals(s.pkg())) out.add(target);
    }

    /** The top-level package of a used class ("" for the root package). */
    static String top(String target) {
        int i = target.indexOf('.');
        String first = i < 0 ? target : target.substring(0, i);
        return Character.isUpperCase(first.charAt(0)) ? "" : first;
    }

    /** Every use that breaks a rule, as "file -> class". */
    static Set<String> violations() throws IOException {
        Set<String> out = new TreeSet<String>();
        for (Source s : SourceTree.all()) {
            String from = s.pkg();
            boolean proxy = s.path.equals("ClientProxy.java") || s.path.equals("CommonProxy.java");
            for (String t : uses(s)) {
                String to = top(t);
                boolean bad = from.equals("core") && !to.equals("core")
                    || (from.equals("compat") || from.equals("debug")) && !to.equals("core") && !to.equals(from)
                    || to.equals("client") && !from.equals("client") && !proxy;
                if (bad) out.add(s.path + " -> " + t);
            }
        }
        return out;
    }

    private static void check(String rule, String... fromPackages) throws IOException {
        List<String> fresh = new ArrayList<String>();
        for (String v : violations()) {
            if (ALLOWED.contains(v)) continue;
            for (String p : fromPackages) if (v.startsWith(p + "/")) fresh.add(v);
        }
        if (!fresh.isEmpty()) fail(rule + ". New uses (move the code to the right package, or reach it the other way round):\n  "
            + String.join("\n  ", fresh));
    }

    @Test
    public void coreUsesNoOtherPackage() throws IOException {
        check("core uses no other add-on package", "core");
    }

    @Test
    public void compatAndDebugUseOnlyCore() throws IOException {
        check("compat and debug use only core (and themselves)", "compat", "debug");
    }

    @Test
    public void onlyClientCodeUsesClient() throws IOException {
        List<String> fresh = new ArrayList<String>();
        for (String v : violations()) if (v.contains(" -> client.") && !ALLOWED.contains(v)) fresh.add(v);
        if (!fresh.isEmpty()) fail("only client/ and the proxies use client/ (common code calls the client through the proxy or a "
            + "@SideOnly method). New uses:\n  " + String.join("\n  ", fresh));
    }

    /** A listed use that is gone stays gone: its line goes. */
    @Test
    public void allowListOnlyShrinks() throws IOException {
        Set<String> now = violations();
        List<String> gone = new ArrayList<String>();
        for (String a : ALLOWED) if (!now.contains(a)) gone.add(a);
        if (!gone.isEmpty()) fail("fixed - remove from PackageRulesTest.ALLOWED:\n  " + String.join("\n  ", gone));
    }
}
