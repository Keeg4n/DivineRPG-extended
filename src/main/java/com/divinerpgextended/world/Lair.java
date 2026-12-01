package com.divinerpgextended.world;

import com.divinerpgextended.world.twilight.MortumArenas;

/**
 * Lair kinds. The number is saved: it is the metadata of the Lair Map leading there and, for the first four, the lair type recorded
 * in {@link LairData}. Never renumber; new kinds get new numbers. The key names the map's lang strings (item.dre.lairMap.KEY, dre.chat.map_*_KEY).
 */
public enum Lair {

    CARCINUS(0, "carcinus", 0x4FA3C8),
    SNOW(1, "snow", 0xDDEEFF),
    THRONE(2, "throne", 0x6FC8FF),
    TOMB(3, "tomb", 0xE8C060),
    /** The Great Cadillion nest of a grove world. */
    NEST(4, "nest", 0x7FD15A),
    /** The Demonic Circle (Mortum). */
    CIRCLE(5, "circle", 0xB0302A),
    WATCHER(6, "watcher", 0x7A2E4E),
    SCORCHERS(7, "scorchers", 0xF07A20),
    AYERACO(8, "ayeraco", 0xD0C890),
    // the Mortum arenas besides the Circle: named as their MortumArenas.Type
    TWINS(9, "twins", 0xE0E0E0),
    KAROT(10, "karot", 0x9050C0),
    ARCHER(11, "archer", 0xC09040),
    FIEND(12, "fiend", 0x50A070),
    VAMACHERON(13, "vamacheron", 0xD8D0B8),
    /** The jungle temple with the Ancient Dramcryx lair. */
    JUNGLE(14, "jungle", 0x3E8A2E);

    public final int meta;
    public final String key;
    /** The map's color. */
    public final int color;

    Lair(int meta, String key, int color) {
        this.meta = meta;
        this.key = key;
        this.color = color;
    }

    /** The lair with this number, null - none. */
    public static Lair byMeta(int meta) {
        for (Lair l : values()) if (l.meta == meta) return l;
        return null;
    }

    /** The lair of a map's metadata: out of range - the nearest end (0 below, the last above). */
    public static Lair of(int meta) {
        int max = 0;
        for (Lair l : values()) max = Math.max(max, l.meta);
        return byMeta(Math.max(0, Math.min(max, meta)));
    }

    /** The lair of a Mortum arena: the Demonic Circle or the arena of the same name. */
    public static Lair of(MortumArenas.Type t) {
        return t == MortumArenas.Type.DEMON ? CIRCLE : valueOf(t.name());
    }

    /** The Mortum arena of this lair, null - not an arena. */
    public MortumArenas.Type arena() {
        if (this == CIRCLE) return MortumArenas.Type.DEMON;
        for (MortumArenas.Type t : MortumArenas.Type.values()) if (t.name().equals(name())) return t;
        return null;
    }
}
