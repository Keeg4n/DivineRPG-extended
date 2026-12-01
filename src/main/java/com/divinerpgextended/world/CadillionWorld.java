package com.divinerpgextended.world;

import net.divinerpg.utils.items.TwilightItemsOther;
import net.minecraft.item.Item;

import com.divinerpgextended.realm.Realm;

/** Twilight dimensions where the Great Cadillion lives. The number = the boss variant = the gear and call metadata. */
public enum CadillionWorld {

    EDEN,
    WILDWOOD,
    APALACHIA,
    SKYTHERN;

    public String key() {
        return name().toLowerCase();
    }

    public int dimension() {
        switch (this) {
            case EDEN:
                return Realm.EDEN.dimension();
            case WILDWOOD:
                return Realm.WILDWOOD.dimension();
            case APALACHIA:
                return Realm.APALACHIA.dimension();
            default:
                return Realm.SKYTHERN.dimension();
        }
    }

    public Item soul() {
        switch (this) {
            case EDEN:
                return TwilightItemsOther.edenSoul;
            case WILDWOOD:
                return TwilightItemsOther.wildwoodSoul;
            case APALACHIA:
                return TwilightItemsOther.apalachiaSoul;
            default:
                return TwilightItemsOther.skythernSoul;
        }
    }

    public Item gem() {
        switch (this) {
            case EDEN:
                return TwilightItemsOther.edenGem;
            case WILDWOOD:
                return TwilightItemsOther.wildwoodGem;
            case APALACHIA:
                return TwilightItemsOther.apalachiaGem;
            default:
                return TwilightItemsOther.skythernGem;
        }
    }

    public static CadillionWorld byMeta(int meta) {
        return values()[Math.max(0, Math.min(meta, values().length - 1))];
    }
}
