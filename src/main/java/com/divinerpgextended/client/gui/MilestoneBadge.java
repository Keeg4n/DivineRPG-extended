package com.divinerpgextended.client.gui;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.divinerpg.client.render.EntityResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.GuiScreenEvent;

import org.lwjgl.opengl.GL11;

import com.divinerpgextended.client.render.RenderFrostColossus;
import com.divinerpgextended.progress.Milestone;
import com.divinerpgextended.progress.ProgressSync;

/**
 * The progress badge in the upper left corner of the player model frame of the inventory: the face of the boss of the last passed
 * {@link Milestone}, cut from that boss's own model texture while drawing (DivineRPG's art is not copied into the add-on); before the
 * first milestone - Carcinus darkened. On hover: the stage number, the boss, what it opened and what comes next.
 * <p>
 * A button with no action: buttons are drawn over the player model but under the items and their tooltips. Only in the survival
 * inventory - the frame in the creative inventory tab is too small, the face would cover the model's head.
 */
public class MilestoneBadge extends GuiButton {

    private static final int ID = 2402;
    /** The face: a third of a 16-pixel item icon, in GUI pixels. */
    private static final float SIZE = 16F / 3F;
    /** The hover area in GUI pixels, larger than the face: a small target is hard to point at. */
    private static final int HOVER = 8;

    /** A w x h texel area (u, v) of the texture, put at (dx, dy) texels of the face, mirrored like a mirrored model part. */
    private static final class Piece {

        final int u, v, w, h, dx, dy;
        final boolean mirror;

        Piece(int u, int v, int w, int h, int dx, int dy, boolean mirror) {
            this.u = u;
            this.v = v;
            this.w = w;
            this.h = h;
            this.dx = dx;
            this.dy = dy;
            this.mirror = mirror;
        }
    }

    /** A face of texels x texels, tinted like the boss renderer tints the model. */
    private static final class Face {

        final ResourceLocation tex;
        final int texW, texH, texels;
        final float r, g, b;
        final Piece[] pieces;

        Face(ResourceLocation tex, int texW, int texH, int texels, float r, float g, float b, Piece... pieces) {
            this.tex = tex;
            this.texW = texW;
            this.texH = texH;
            this.texels = texels;
            this.r = r;
            this.g = g;
            this.b = b;
            this.pieces = pieces;
        }
    }

    private static Piece p(int u, int v, int w, int h, int dx, int dy) {
        return new Piece(u, v, w, h, dx, dy, false);
    }

    private static Face face(ResourceLocation tex, int texW, int texH, Piece... pieces) {
        return new Face(tex, texW, texH, 8, 1F, 1F, 1F, pieces);
    }

    /**
     * The front of the head box of each boss model (u + depth, v + depth); where the front is blank, what makes the face: the Snow
     * Glacon's eyes are on the sides of its head, the Watcher's eye is on the side of its box, the Wind Lord and the Twilight Demon
     * show the heads in front of their own.
     */
    private static final Map<Milestone, Face> FACES = new EnumMap<Milestone, Face>(Milestone.class);

    static {
        FACES.put(Milestone.CARCINUS, new Face(EntityResourceLocation.crab, 64, 32, 8, 1F, 0.85F, 0.8F, p(14, 24, 8, 8, 0, 0)));
        FACES.put(Milestone.SNOW_GLACON, new Face(EntityResourceLocation.glacon, 64, 32, 8, 0.8F, 0.9F, 1F,
            p(11, 11, 8, 8, 0, 0), p(8, 12, 2, 1, 1, 1), p(20, 12, 2, 1, 5, 1)));
        FACES.put(Milestone.LICH_KING, face(RenderFrostColossus.LICH, 64, 32, p(8, 8, 8, 8, 0, 0), p(40, 8, 8, 8, 0, 0)));
        FACES.put(Milestone.ANCIENT_ENTITY, face(EntityResourceLocation.ancient, 64, 32, p(6, 6, 8, 8, 0, 0)));
        FACES.put(Milestone.WATCHER, face(EntityResourceLocation.netherWatcher, 64, 32, p(1, 11, 8, 8, 0, 0)));
        FACES.put(Milestone.EDEN, face(EntityResourceLocation.edenCadillion, 64, 32, p(6, 6, 8, 8, 0, 0)));
        FACES.put(Milestone.WILDWOOD, face(EntityResourceLocation.wildwoodGolem, 128, 64, p(7, 53, 8, 8, 0, 0)));
        FACES.put(Milestone.APALACHIA, new Face(EntityResourceLocation.apalachiaWarrior, 64, 32, 8, 0.85F, 0.8F, 1F, p(8, 8, 8, 8, 0, 0)));
        FACES.put(Milestone.SKYTHERN, face(EntityResourceLocation.skythernFiend, 64, 32, p(40, 8, 8, 8, 0, 0)));
        FACES.put(Milestone.TWILIGHT_DEMON, face(EntityResourceLocation.twilightDemon, 64, 32, p(40, 8, 8, 8, 0, 0)));
        FACES.put(Milestone.KAROT, face(EntityResourceLocation.karot, 64, 32, p(17, 15, 2, 2, 1, 0), p(17, 15, 2, 2, 5, 0), p(4, 4, 6, 6, 1, 2)));
        // Vethea is not one boss: the Spirit of the Universe that the bosses' sparks make
        FACES.put(Milestone.VETHEA, new Face(new ResourceLocation("divinerpgextended", "textures/items/worldSpirit_universe.png"), 16, 16, 16,
            1F, 1F, 1F, p(0, 0, 16, 16, 0, 0)));
        // her head is turned on the model: the golden horns and band, the face and the collar put together flat
        FACES.put(Milestone.LADY_LUNA, face(EntityResourceLocation.LADY_LUNA_MELEE, 256, 32, p(60, 7, 2, 3, 0, 0),
            new Piece(60, 7, 2, 3, 6, 0, true), p(64, 18, 6, 1, 1, 2), p(4, 4, 6, 4, 1, 3), p(27, 3, 8, 1, 0, 7)));
    }

    /** The badge of the open inventory screen (null before the first one). */
    private static MilestoneBadge badge;

    private MilestoneBadge() {
        super(ID, 0, 0, HOVER, HOVER, "");
        enabled = false; // clicks pass by
    }

    @SuppressWarnings("unchecked")
    public static void onInit(GuiScreenEvent.InitGuiEvent.Post e) {
        if (!(e.gui instanceof GuiInventory)) return;
        badge = new MilestoneBadge();
        place(badge, e.gui);
        e.buttonList.add(badge);
    }

    /** By the window as it is now: with potion effects the inventory moves right, NEI moves it back (see {@link AccessoryButton}). */
    private static void place(MilestoneBadge b, GuiScreen gui) {
        b.visible = gui instanceof GuiInventory;
        if (!b.visible) return;
        GuiInventory inv = (GuiInventory) gui;
        b.xPosition = inv.guiLeft + 27; // the frame with the model is 26..77 x 8..78; the face is one pixel further in
        b.yPosition = inv.guiTop + 9;
    }

    @Override
    public void drawButton(Minecraft mc, int mx, int my) {
        if (mc.currentScreen != null) place(this, mc.currentScreen);
        if (!visible) return;
        field_146123_n = mx >= xPosition && my >= yPosition && mx < xPosition + width && my < yPosition + height;
        Milestone last = Milestone.last(ProgressSync.clientMask());
        int scale = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaleFactor();
        // whole screen pixels per texel of an 8-texel face, so the pixel art stays sharp at any GUI scale
        int px = 8 * Math.max(1, Math.round(SIZE * scale / 8));
        draw(FACES.get(last != null ? last : Milestone.CARCINUS), last != null ? 1F : 0.3F, scale, px);
    }

    /** The face px x px screen pixels at one GUI pixel in from the corner of the button. */
    private void draw(Face f, float shade, int scale, int px) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(f.tex);
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GL11.glColor4f(f.r * shade, f.g * shade, f.b * shade, 1F);
        GL11.glPushMatrix();
        GL11.glTranslatef(xPosition + 1, yPosition + 1, 0F);
        GL11.glScalef(1F / scale, 1F / scale, 1F);
        double s = (double) px / f.texels;
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        for (Piece p : f.pieces) {
            double u0 = (double) p.u / f.texW, u1 = (double) (p.u + p.w) / f.texW, v0 = (double) p.v / f.texH, v1 = (double) (p.v + p.h) / f.texH;
            if (p.mirror) {
                double k = u0;
                u0 = u1;
                u1 = k;
            }
            double x0 = p.dx * s, y0 = p.dy * s, x1 = x0 + p.w * s, y1 = y0 + p.h * s;
            t.addVertexWithUV(x0, y1, zLevel, u0, v1);
            t.addVertexWithUV(x1, y1, zLevel, u1, v1);
            t.addVertexWithUV(x1, y0, zLevel, u1, v0);
            t.addVertexWithUV(x0, y0, zLevel, u0, v0);
        }
        t.draw();
        GL11.glPopMatrix();
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glDisable(GL11.GL_BLEND);
    }

    /** The tooltip on hover - after the screen, over everything. */
    public static void onDraw(GuiScreenEvent.DrawScreenEvent.Post e) {
        if (badge == null || !badge.visible || !(e.gui instanceof GuiInventory) || !badge.func_146115_a()) return;
        HoverBox.draw(lines(ProgressSync.clientMask()), e.mouseX, e.mouseY, e.gui);
    }

    private static List<String> lines(int mask) {
        Milestone last = Milestone.last(mask), next = Milestone.next(mask);
        List<String> l = new ArrayList<String>();
        l.add(EnumChatFormatting.YELLOW
            + StatCollector.translateToLocalFormatted("dre.milestone.title", last == null ? 0 : last.ordinal() + 1, Milestone.values().length));
        if (last == null) {
            l.add(StatCollector.translateToLocal("dre.milestone.none"));
        } else {
            l.add(name(last));
            String opened = "dre.milestone.open." + last.key();
            if (StatCollector.canTranslate(opened))
                l.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("dre.milestone.opened", StatCollector.translateToLocal(opened)));
        }
        l.add(EnumChatFormatting.GRAY + (next == null ? StatCollector.translateToLocal("dre.milestone.all")
            : StatCollector.translateToLocalFormatted("dre.milestone.next", name(next))));
        return l;
    }

    private static String name(Milestone m) {
        return StatCollector.translateToLocal(m.boss != null ? m.boss.langKey() : "dre.milestone.vethea");
    }
}
