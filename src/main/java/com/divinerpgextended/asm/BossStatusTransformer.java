package com.divinerpgextended.asm;

import org.objectweb.asm.tree.ClassNode;

/**
 * Temporary bridge ({@link Bridge#BOSS_DATA}, the fix 65ad1955b of redserver-fixes). DivineRPG's bosses are not bosses for other mods:
 * their base class EntityDivineRPGBoss lacks IBossDisplayData, unlike the Wither and the dragon, so mods that spare bosses do not spare
 * them (the Blood Magic sacrificial dagger kills one in a hit). The interface is added; its methods (health, max health, name) exist on
 * every living entity. Not a method change, so the rule is "the class does not implement it yet".
 */
public class BossStatusTransformer extends BridgeTransformer {

    static final String BOSS = "net/minecraft/entity/boss/IBossDisplayData";

    public BossStatusTransformer() {
        super(Bridge.BOSS_DATA, "net.divinerpg.entities.base.EntityDivineRPGBoss");
    }

    @Override
    boolean original(String cls, ClassNode node) {
        return !node.interfaces.contains(BOSS);
    }

    @Override
    boolean patch(String cls, ClassNode node) {
        return node.interfaces.add(BOSS);
    }
}
