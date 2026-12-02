package com.divinerpgextended.arch;

import static org.junit.Assert.fail;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.Test;

import com.divinerpgextended.arch.SourceTree.Source;

/**
 * The Bukkit API and RedServer's BukkitEventsLib are named only in compat/BukkitEventsLib, and only compat/Bukkit calls that class, on the
 * library route (docs/ARCHITECTURE.md, compat). Named anywhere else, they could be loaded on the Magic client or plain Forge, where
 * they are absent. The class names of the reflection route are string literals and do not count.
 */
public class BukkitBoundaryTest {

    static final String LIB_CLASS = "compat/BukkitEventsLib.java", CALLER = "compat/Bukkit.java";

    private static final Pattern FOREIGN = Pattern.compile("\\b(?:org\\s*\\.\\s*bukkit|theandrey)\\s*\\.");
    private static final Pattern CALLS_LIB_CLASS = Pattern.compile("\\bBukkitEventsLib\\s*\\.");
    private static final Pattern FOREIGN_IMPORT = Pattern.compile("(?m)^\\s*import\\s+(?:org\\.bukkit|theandrey)\\.[\\w.]*?(\\w+)\\s*;");
    private static final Pattern METHOD = Pattern.compile("(?m)^[ \\t]*(?:(?:public|protected|private|static|final)\\s+)+[\\w.<>\\[\\]]+\\s+\\w+\\s*\\([^)]*\\)");

    @Test
    public void bukkitAndTheLibraryOnlyInTheirClass() throws IOException {
        List<String> bad = new ArrayList<String>();
        for (Source s : SourceTree.all()) {
            if (s.path.equals(LIB_CLASS)) continue;
            Matcher m = FOREIGN.matcher(s.bare);
            while (m.find()) bad.add(s.at(m.start()));
        }
        if (!bad.isEmpty()) fail("The Bukkit API or BukkitEventsLib named outside " + LIB_CLASS + " (call it through compat/Bukkit, or reach "
            + "Bukkit by reflection there):\n  " + String.join("\n  ", bad));
    }

    @Test
    public void onlyTheRouteCallsTheLibraryClass() throws IOException {
        List<String> bad = new ArrayList<String>();
        for (Source s : SourceTree.all()) {
            if (s.path.equals(LIB_CLASS) || s.path.equals(CALLER)) continue;
            Matcher m = CALLS_LIB_CLASS.matcher(s.bare);
            while (m.find()) bad.add(s.at(m.start()));
        }
        if (!bad.isEmpty()) fail(LIB_CLASS + " is called only by " + CALLER + " on the library route:\n  " + String.join("\n  ", bad));
    }

    /** Its methods take and return game types, boolean and Object: the caller never needs a Bukkit or library class. */
    @Test
    public void itsSignaturesHaveNoBukkitTypes() throws IOException {
        Source lib = SourceTree.get(LIB_CLASS);
        if (lib == null) fail(LIB_CLASS + " is gone: update BukkitBoundaryTest");
        Set<String> foreign = new LinkedHashSet<String>();
        Matcher i = FOREIGN_IMPORT.matcher(lib.code);
        while (i.find()) foreign.add(i.group(1));
        List<String> bad = new ArrayList<String>();
        Matcher m = METHOD.matcher(lib.bare);
        while (m.find()) {
            for (String type : foreign) if (Pattern.compile("\\b" + type + "\\b").matcher(m.group()).find()) bad.add(lib.at(m.start()) + " " + type);
        }
        if (!bad.isEmpty()) fail("Bukkit or library types in the signatures of " + LIB_CLASS + ":\n  " + String.join("\n  ", bad));
    }
}
