package com.divinerpgextended.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.client.event.RenderPlayerEvent;

import org.lwjgl.opengl.GL11;

import com.divinerpgextended.accessory.Sockets;
import com.divinerpgextended.accessory.WearData;
import com.divinerpgextended.item.ItemWandererArmor;
import com.divinerpgextended.registry.ModItems;
import com.divinerpgextended.trinket.ItemTrinket;

/**
 * Accessories are visible on the body: items from the sockets of worn armor are drawn over the player model (and other
 * players - armor with sockets reaches the client together with its NBT). The fit is {@link WearData}: for each bone the profile of the
 * armor piece that covers it is used (head - helmet, torso and arms - chestplate, legs - boots, otherwise leggings): the Wanderer look, other
 * armor or no armor. The bone faces are compiled into an OpenGL list once.
 */
public class AccessoryWear {

    private static final Map<String, Integer> lists = new HashMap<String, Integer>();
    /** Not looked up yet in {@link Worn#lists}. */
    private static final int UNKNOWN = Integer.MIN_VALUE;
    /**
     * What each drawn player wears, decoded once: the socket items, the fit profiles and their display lists. Every frame only a cheap read of
     * the armor (items, socket ids and damage values in the NBT, the Wanderer look) is compared with it; any change decodes it again.
     */
    private static final Map<EntityPlayer, Worn> WORN = new WeakHashMap<EntityPlayer, Worn>();

    public static void onRender(RenderPlayerEvent.Specials.Post e) {
        if (!com.divinerpgextended.Config.accessoriesOnBody) return;
        EntityPlayer p = e.entityPlayer;
        if (p.isInvisible()) return;
        Worn w = wornCached(p);
        if (w.keys.length == 0) return;
        ModelBiped m = e.renderer.modelBipedMain;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_NORMALIZE);
        for (int b = 0; b < 6; b++) {
            boolean moved = false;
            for (int k = 0; k < w.keys.length; k++) {
                int list = w.list(k, b);
                if (list == 0) continue;
                if (!moved) {
                    GL11.glPushMatrix();
                    bone(m, b).postRender(0.0625F);
                    GL11.glScalef(0.0625F, 0.0625F, 0.0625F);
                    moved = true;
                }
                GL11.glCallList(list);
            }
            if (moved) GL11.glPopMatrix();
        }
        GL11.glPopAttrib();
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }

    /** Bones in {@link WearData#BONES} order: head, body, right arm, left arm, right leg, left leg. */
    private static ModelRenderer bone(ModelBiped m, int b) {
        switch (b) {
            case 0: return m.bipedHead;
            case 1: return m.bipedBody;
            case 2: return m.bipedRightArm;
            case 3: return m.bipedLeftArm;
            case 4: return m.bipedRightLeg;
            default: return m.bipedLeftLeg;
        }
    }

    /** The player's decoded wear, decoded again when anything it was built from has changed. */
    private static Worn wornCached(EntityPlayer p) {
        ItemStack[] armor = p.inventory.armorInventory;
        Worn w = WORN.get(p);
        if (w != null && w.matches(armor)) return w;
        w = new Worn(armor);
        WORN.put(p, w);
        return w;
    }

    /**
     * One player's wear. Built from the armor exactly as before (accessory keys from {@link #worn}, profiles from {@link #profile}); the
     * fingerprint holds every input of both: the item of each slot, the item and damage of each socket entry, and the look of a Wanderer part.
     */
    private static final class Worn {

        final String[] keys;
        final String[] prof = new String[6];
        /** [bone][key] - display list, 0 - nothing on this bone, UNKNOWN - not looked up yet. */
        final int[][] lists;
        final Item[] items = new Item[4];
        final Item[][] socketItems = new Item[4][];
        final short[][] socketDamage = new short[4][];
        final int[] looks = new int[4];

        Worn(ItemStack[] armor) {
            for (int i = 0; i < 4; i++) {
                ItemStack a = armor[i];
                items[i] = a == null ? null : a.getItem();
                looks[i] = look(a);
                NBTTagList l = socketList(a);
                int n = l == null ? 0 : l.tagCount();
                socketItems[i] = new Item[n];
                socketDamage[i] = new short[n];
                for (int k = 0; k < n; k++) {
                    NBTTagCompound c = l.getCompoundTagAt(k);
                    socketItems[i][k] = Item.getItemById(c.getShort("id"));
                    socketDamage[i][k] = c.getShort("Damage");
                }
            }
            List<String> k = worn(armor);
            keys = k.toArray(new String[k.size()]);
            prof[0] = profile(armor[3]);
            prof[1] = profile(armor[2]);
            prof[4] = profile(armor[0] != null ? armor[0] : armor[1]);
            prof[2] = prof[3] = prof[1];
            prof[5] = prof[4];
            lists = new int[6][keys.length];
            for (int[] row : lists) java.util.Arrays.fill(row, UNKNOWN);
        }

        boolean matches(ItemStack[] armor) {
            for (int i = 0; i < 4; i++) {
                ItemStack a = armor[i];
                if ((a == null ? null : a.getItem()) != items[i] || look(a) != looks[i]) return false;
                NBTTagList l = socketList(a);
                int n = l == null ? 0 : l.tagCount();
                if (n != socketItems[i].length) return false;
                for (int k = 0; k < n; k++) {
                    NBTTagCompound c = l.getCompoundTagAt(k);
                    if (c.getShort("Damage") != socketDamage[i][k] || Item.getItemById(c.getShort("id")) != socketItems[i][k]) return false;
                }
            }
            return true;
        }

        int list(int key, int bone) {
            int l = lists[bone][key];
            if (l == UNKNOWN) l = lists[bone][key] = AccessoryWear.list(keys[key], prof[bone], bone);
            return l;
        }

        /** The look of a Wanderer part (it picks the profile), 0 for any other stack, -1 for an empty slot. */
        private static int look(ItemStack a) {
            if (a == null) return -1;
            return a.getItem() instanceof ItemWandererArmor ? ItemWandererArmor.look(a) : 0;
        }

        /** The socket list as {@link Sockets#contents} reads it, without creating items (null - none). */
        private static NBTTagList socketList(ItemStack a) {
            if (a == null || !a.hasTagCompound() || !a.getTagCompound().hasKey(Sockets.TAG)) return null;
            return a.getTagCompound().getTagList(Sockets.TAG, 10);
        }
    }

    /** Keys of the accessories in the sockets of worn armor (no repeats). */
    static List<String> worn(ItemStack[] armorInventory) {
        List<String> out = new ArrayList<String>();
        for (ItemStack armor : armorInventory) {
            if (armor == null || !Sockets.socketable(armor)) continue;
            for (ItemStack s : Sockets.contents(armor)) {
                if (s == null || s.getItem() != ModItems.trinket) continue;
                String k = ItemTrinket.of(s).key();
                if (!out.contains(k)) out.add(k);
            }
        }
        return out;
    }

    /** Fit profile for an armor piece: the Wanderer look, other armor (divine) or no armor (bare). */
    static String profile(ItemStack armor) {
        if (armor == null) return "bare";
        if (armor.getItem() instanceof ItemWandererArmor) return ItemWandererArmor.lookName(ItemWandererArmor.look(armor));
        return "divine";
    }

    private static int list(String key, String profile, int bone) {
        String id = key + '/' + profile + '/' + bone;
        Integer l = lists.get(id);
        if (l != null) return l;
        WearData.Mesh mesh = WearData.mesh(key, profile, WearData.BONES[bone]);
        if (mesh == null || mesh.quads.isEmpty()) {
            lists.put(id, 0);
            return 0;
        }
        int n = GLAllocation.generateDisplayLists(1);
        GL11.glNewList(n, GL11.GL_COMPILE);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        for (float[] q : mesh.quads) {
            t.setNormal(q[12], q[13], q[14]);
            t.setColorOpaque_F(q[15], q[16], q[17]);
            for (int i = 0; i < 4; i++) t.addVertex(q[i * 3], q[i * 3 + 1], q[i * 3 + 2]);
        }
        t.draw();
        GL11.glEndList();
        lists.put(id, n);
        return n;
    }
}
