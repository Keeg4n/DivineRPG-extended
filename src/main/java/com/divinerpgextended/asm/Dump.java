package com.divinerpgextended.asm;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.launchwrapper.IClassTransformer;

import org.apache.logging.log4j.LogManager;

/**
 * Dumps of the classes the coremod changed, for debugging: start the game with {@code -Ddre.asm.dump=true} (into
 * {@code asm-dump/} of the game directory) or {@code -Ddre.asm.dump=<directory>}. {@link Before} stands first among the add-on's
 * transformers and remembers the class as it came, {@link After} stands last and, if the add-on's transformers changed it, writes
 * {@code <class>.orig.class} and {@code <class>.class} (open with javap -c or any decompiler). Without the property both return
 * the bytes untouched and keep nothing.
 */
public final class Dump {

    static final String PROP = System.getProperty("dre.asm.dump");
    static final File DIR = PROP == null ? null : new File("true".equalsIgnoreCase(PROP) ? "asm-dump" : PROP);
    private static final Map<String, byte[]> BEFORE = new ConcurrentHashMap<String, byte[]>();

    private Dump() {}

    public static final class Before implements IClassTransformer {
        @Override
        public byte[] transform(String name, String transformedName, byte[] bytes) {
            if (DIR != null && bytes != null && transformedName != null) BEFORE.put(transformedName, bytes);
            return bytes;
        }
    }

    public static final class After implements IClassTransformer {
        @Override
        public byte[] transform(String name, String transformedName, byte[] bytes) {
            if (DIR == null || bytes == null || transformedName == null) return bytes;
            byte[] was = BEFORE.remove(transformedName);
            if (was != null && !Arrays.equals(was, bytes)) {
                write(transformedName + ".orig.class", was);
                write(transformedName + ".class", bytes);
            }
            return bytes;
        }
    }

    private static void write(String file, byte[] bytes) {
        try {
            DIR.mkdirs();
            FileOutputStream out = new FileOutputStream(new File(DIR, file));
            try {
                out.write(bytes);
            } finally {
                out.close();
            }
        } catch (Throwable t) {
            LogManager.getLogger("divinerpgextended-core").warn("asm dump of {} failed: {}", file, t.toString());
        }
    }
}
