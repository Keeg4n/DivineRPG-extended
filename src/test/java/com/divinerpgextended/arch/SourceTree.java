package com.divinerpgextended.arch;

import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The add-on's main source tree as text, for the architecture tests (no game classes are loaded). Gradle runs the tests in the project
 * directory, so the tree is found by a path relative to it, as TransformerTargetsTest finds {@code libs}.
 * <p>
 * Each file comes in three views of the same length (offsets and line numbers agree between them): the text as written, the code
 * with comments blanked (string literals kept) and the bare code, where the contents of string and char literals are blanked too.
 */
final class SourceTree {

    /** The add-on's package directory under the main sources. */
    static final File ROOT = new File("src/main/java/com/divinerpgextended");

    private static List<Source> all;

    private SourceTree() {}

    /** One .java file of the add-on. */
    static final class Source {

        /** Path below com/divinerpgextended with '/', e.g. "core/Net.java" or "ClientProxy.java". */
        final String path;
        final String raw;
        /** Comments blanked, literals kept. */
        final String code;
        /** Comments and the contents of string and char literals blanked. */
        final String bare;

        Source(String path, String raw) {
            this.path = path;
            this.raw = raw;
            String[] views = views(raw);
            this.code = views[0];
            this.bare = views[1];
        }

        /** The top-level package below com.divinerpgextended ("core", "world"; "" for the root package). */
        String pkg() {
            int i = path.indexOf('/');
            return i < 0 ? "" : path.substring(0, i);
        }

        /** The simple name of the file's top-level class. */
        String className() {
            return path.substring(path.lastIndexOf('/') + 1, path.length() - ".java".length());
        }

        private int[] breaks;

        /** The line (from 1) of an offset in any of the views. */
        int line(int offset) {
            if (breaks == null) {
                List<Integer> l = new ArrayList<Integer>();
                for (int i = 0; i < raw.length(); i++) if (raw.charAt(i) == '\n') l.add(i);
                breaks = new int[l.size()];
                for (int i = 0; i < breaks.length; i++) breaks[i] = l.get(i);
            }
            int k = Arrays.binarySearch(breaks, offset);
            return (k >= 0 ? k : -k - 1) + 1;
        }

        /** "path:line" of an offset. */
        String at(int offset) {
            return path + ":" + line(offset);
        }
    }

    /** Every .java file of the add-on, sorted by path. */
    static synchronized List<Source> all() throws IOException {
        if (all != null) return all;
        assertTrue("the add-on sources are not at " + ROOT.getAbsolutePath() + ": run the tests from the project directory (Gradle does)",
            ROOT.isDirectory());
        List<Source> out = new ArrayList<Source>();
        collect(ROOT, "", out);
        all = Collections.unmodifiableList(out);
        return all;
    }

    /** The file at a path below com/divinerpgextended, or null. */
    static Source get(String path) throws IOException {
        for (Source s : all()) if (s.path.equals(path)) return s;
        return null;
    }

    private static void collect(File dir, String prefix, List<Source> out) throws IOException {
        File[] list = dir.listFiles();
        if (list == null) return;
        Arrays.sort(list);
        for (File f : list) {
            if (f.isDirectory()) collect(f, prefix + f.getName() + "/", out);
            else if (f.getName().endsWith(".java")) {
                out.add(new Source(prefix + f.getName(), new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8)));
            }
        }
    }

    /** [code, bare]: comments become spaces (line breaks stay), and in the bare view the insides of literals as well. */
    static String[] views(String s) {
        char[] code = s.toCharArray(), bare = s.toCharArray();
        int n = s.length(), i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                while (i < n && s.charAt(i) != '\n') {
                    code[i] = bare[i] = ' ';
                    i++;
                }
            } else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                int end = s.indexOf("*/", i + 2);
                end = end < 0 ? n : end + 2;
                for (; i < end; i++) if (s.charAt(i) != '\n') code[i] = bare[i] = ' ';
            } else if (c == '"' || c == '\'') {
                i++;
                while (i < n && s.charAt(i) != c && s.charAt(i) != '\n') {
                    if (s.charAt(i) == '\\' && i + 1 < n) {
                        bare[i] = ' ';
                        i++;
                    }
                    bare[i] = ' ';
                    i++;
                }
                i++;
            } else i++;
        }
        return new String[] { new String(code), new String(bare) };
    }

    /** The offset just after the brace that closes the one before {@code start} (bare view), or the end of the text. */
    static int blockEnd(String bare, int start) {
        int depth = 1, i = start;
        while (i < bare.length() && depth > 0) {
            char c = bare.charAt(i++);
            if (c == '{') depth++;
            else if (c == '}') depth--;
        }
        return i;
    }
}
