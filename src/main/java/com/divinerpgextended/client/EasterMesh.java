package com.divinerpgextended.client;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

/**
 * A detailed Easter egg model from resources ({@code models/easter/*.mesh}, built by ~/mc/tools/easter_build.py together with the atlas):
 * "part + bone" groups of quadrilaterals with normals. Each group is drawn with an OpenGL display list.
 * A resource reload (a resource pack switched on or off) drops the loaded meshes, the next draw reads them again: a pack may bring its own
 * meshes together with its textures (the double resolution Wanderer armor pack does), and the old UV layout would not fit the new atlas.
 */
public final class EasterMesh {

    final ResourceLocation file;
    /** part -> bone -> group: two lookups with the caller's own strings, no key is built per draw (armor asks up to 7 bones x 3 passes per piece). */
    final Map<String, Map<String, Group>> groups = new HashMap<String, Map<String, Group>>();
    boolean loaded;

    /** One "part/bone" group: 23 numbers per quadrilateral and its display lists, one per scale it was drawn with (usually one). */
    static final class Group {

        final float[] quads;
        /** Float.floatToIntBits of each scale: equal exactly when the old "@" + scale keys were equal. */
        int[] scales = new int[1];
        int[] lists = new int[1];
        int count;

        Group(float[] quads) {
            this.quads = quads;
        }

        int find(int bits) {
            for (int i = 0; i < count; i++) if (scales[i] == bits) return i;
            return -1;
        }

        void add(int bits, int list) {
            if (count == scales.length) {
                scales = java.util.Arrays.copyOf(scales, count * 2);
                lists = java.util.Arrays.copyOf(lists, count * 2);
            }
            scales[count] = bits;
            lists[count++] = list;
        }
    }

    private static final List<EasterMesh> LOADED = new ArrayList<EasterMesh>();
    private static boolean listening;

    /** First load: the reload listener is registered before the mesh is added (registration calls it at once). */
    private static void watch(EasterMesh m) {
        if (!listening) {
            listening = true;
            ((IReloadableResourceManager) Minecraft.getMinecraft().getResourceManager()).registerReloadListener(new IResourceManagerReloadListener() {

                @Override
                public void onResourceManagerReload(IResourceManager rm) {
                    for (EasterMesh e : LOADED) e.reset();
                    LOADED.clear();
                }
            });
        }
        LOADED.add(m);
    }

    void reset() {
        for (Map<String, Group> bones : groups.values())
            for (Group g : bones.values())
                for (int i = 0; i < g.count; i++) GLAllocation.deleteDisplayLists(g.lists[i]);
        groups.clear();
        loaded = false;
    }

    public EasterMesh(String name) {
        file = new ResourceLocation("divinerpgextended", "models/easter/" + name + ".mesh");
    }

    /** A model not from the Easter eggs: the full path to the .mesh. */
    public EasterMesh(ResourceLocation file) {
        this.file = file;
    }

    void load() {
        if (loaded) return;
        loaded = true;
        watch(this);
        try {
            InputStream in = Minecraft.getMinecraft().getResourceManager().getResource(file).getInputStream();
            BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"));
            List<Float> cur = null;
            Map<String, Map<String, List<Float>>> tmp = new HashMap<String, Map<String, List<Float>>>();
            for (String line; (line = r.readLine()) != null;) {
                if (line.startsWith("p ")) {
                    String[] t = line.trim().split("\\s+");
                    Map<String, List<Float>> bones = tmp.get(t[1]);
                    if (bones == null) tmp.put(t[1], bones = new HashMap<String, List<Float>>());
                    cur = bones.get(t[2]);
                    if (cur == null) bones.put(t[2], cur = new ArrayList<Float>());
                } else if (line.startsWith("q ") && cur != null) {
                    String[] t = line.trim().split("\\s+");
                    for (int i = 1; i < t.length; i++) cur.add(Float.parseFloat(t[i]));
                }
            }
            r.close();
            for (Map.Entry<String, Map<String, List<Float>>> p : tmp.entrySet()) {
                Map<String, Group> bones = new HashMap<String, Group>();
                for (Map.Entry<String, List<Float>> e : p.getValue().entrySet()) {
                    float[] a = new float[e.getValue().size()];
                    for (int i = 0; i < a.length; i++) a[i] = e.getValue().get(i);
                    bones.put(e.getKey(), new Group(a));
                }
                groups.put(p.getKey(), bones);
            }
        } catch (Exception e) {
            org.apache.logging.log4j.LogManager.getLogger("divinerpgextended").warn("Model " + file + " not loaded: " + e);
        }
    }

    private Group group(String piece, String bone) {
        Map<String, Group> bones = groups.get(piece);
        return bones == null ? null : bones.get(bone);
    }

    public boolean has(String piece, String bone) {
        load();
        return group(piece, bone) != null;
    }

    /** Draw a group; scale - the size of a model unit (0.0625 for armor, 1/16 for an item). */
    public void render(String piece, String bone, float scale) {
        load();
        Group g = group(piece, bone);
        if (g == null) return;
        int bits = Float.floatToIntBits(scale), i = g.find(bits);
        int list;
        if (i >= 0) list = g.lists[i];
        else {
            float[] q = g.quads;
            list = GLAllocation.generateDisplayLists(1);
            GL11.glNewList(list, GL11.GL_COMPILE);
            Tessellator t = Tessellator.instance;
            t.startDrawingQuads();
            for (int k = 0; k + 23 <= q.length; k += 23) {
                t.setNormal(q[k], q[k + 1], q[k + 2]);
                for (int v = 0; v < 4; v++) {
                    int o = k + 3 + v * 5;
                    t.addVertexWithUV(q[o] * scale, q[o + 1] * scale, q[o + 2] * scale, q[o + 3], q[o + 4]);
                }
            }
            t.draw();
            GL11.glEndList();
            g.add(bits, list);
        }
        GL11.glCallList(list);
    }

    /** Number of quadrilaterals in the group (for checking). */
    public int quads(String piece, String bone) {
        load();
        Group g = group(piece, bone);
        return g == null ? 0 : g.quads.length / 23;
    }
}
