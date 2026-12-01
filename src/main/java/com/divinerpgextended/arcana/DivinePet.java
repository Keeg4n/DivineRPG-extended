package com.divinerpgextended.arcana;

import net.divinerpg.entities.arcana.EntityFyracryx;
import net.divinerpg.entities.arcana.EntityGolemOfRejuv;
import net.divinerpg.entities.arcana.EntityParatiku;
import net.divinerpg.entities.arcana.EntitySeimer;
import net.divinerpg.entities.vanilla.EntityEhu;
import net.divinerpg.entities.vanilla.EntityGrizzle;
import net.divinerpg.entities.vanilla.EntityHusk;
import net.divinerpg.entities.vanilla.EntitySmelter;
import net.divinerpg.entities.vanilla.EntitySnapper;
import net.divinerpg.entities.vanilla.EntityStoneGolem;
import net.minecraft.entity.Entity;

/**
 * The Divine pets the add-on trains: which pet it is (by class, subclasses included - the Arcane Wraith is a Paratiku) and who trains it.
 * The Divine pet classes are unrelated to each other, so a pet has at most one kind.
 */
public enum DivinePet {

    PARATIKU(EntityParatiku.class, "paratiku", false),
    GOLEM(EntityGolemOfRejuv.class, "golem", false),
    FYRACRYX(EntityFyracryx.class, "fyracryx", false),
    SEIMER(EntitySeimer.class, "seimer", false),
    SMELTER(EntitySmelter.class, "smelter", true),
    STONE_GOLEM(EntityStoneGolem.class, "stonegolem", true),
    GRIZZLE(EntityGrizzle.class, "grizzle", true),
    SNAPPER(EntitySnapper.class, "snapper", true),
    EHU(EntityEhu.class, "ehu", true),
    HUSK(EntityHusk.class, "husk", true);

    public final Class<? extends Entity> type;
    /** The pet's key in the trainer's lang strings. */
    public final String key;
    /** A pet of the Livestock Merchant (overworld pets); the others are Zelus's (Arcana pets). */
    public final boolean livestock;

    DivinePet(Class<? extends Entity> type, String key, boolean livestock) {
        this.type = type;
        this.key = key;
        this.livestock = livestock;
    }

    /** The kind of the pet, null - not one of these. */
    public static DivinePet of(Entity e) {
        for (DivinePet p : values()) if (p.type.isInstance(e)) return p;
        return null;
    }
}
