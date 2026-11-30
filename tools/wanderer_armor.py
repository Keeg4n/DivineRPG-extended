"""Wanderer armor looks for the game: a tier concept -> mesh, atlas and glow mask. Part icons - tools/wanderer_icons.py.

Tier -> concept (fifth round, wslim5.py, slim proportions): R1 divine with a shield on the back,
R2 petals and halo, R3 wooden plate with a plus-shaped slit and a staff, R4 feather headdress and beads, R5 closed helmet and wings,
R6 deep hood and a bone spine, R7 green crystal plates (r7k from wr7.py: the trim is dark green, not near-black). The look of the first tier depends on the core (wr1.py): r1_shadow,
r1_bedrock, r1_ender, r1_corrupted. Boxes are split by armor part, as in the H.E.V. suit:
helmet - everything on the head, chest - torso and arms, legs - belt and thighs (on the body - below y=9), boots - shins below y=6.5.
Glowing texels (alpha 0.6 in the concept atlas) go into a separate mask r<N>_glow.png: in the game it is drawn in a second
pass at full brightness over the same mesh.
Translucent looks (TRANSLUCENT, currently the Wraith R8): the base in the atlas has partial alpha, in the game it is drawn with blending.
Dyeing (dyes at the crafting table): mask r<N>_dye.png - gray where the texel is the look's main material (colors from DYE), in the game
it is drawn over the same mesh, multiplied by the color. Trim, stones, leather and glow keep their own colors.

Detailed textures (1.1.13, tools/wdetail.py): a pass over the painting of every box - pixel shading, plate seams, rivets, folds, grain.
Edges (1.1.17, tools/woutline.py, EDGES): no dark outline around the details, as on worn vanilla armor.

Run: python3 tools/wanderer_armor.py  (from the repo root). Writes to src/main/resources/assets/divinerpgextended.
python3 tools/wanderer_armor.py --hd <dir>: the same in double resolution (K 4) with its own meshes into <dir>/assets/divinerpgextended -
the optional resource pack, tools/wanderer_hd_pack.sh.
"""
import math
import os
import sys

import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.environ.get('DRE_CONCEPTS', os.path.expanduser('~/mc/dre-concepts')))  # the concept library is kept outside the repository

import meshkit as mk  # noqa: E402
import wconcepts as w  # noqa: E402


def code(c):
    """Color '#rrggbb' or an rgb array 0..1 (including per texel) -> number 0xRRGGBB."""
    if isinstance(c, str):
        return int(c.lstrip('#'), 16)
    q = np.rint(np.asarray(c, float)[..., :3] * 255).astype(np.int64)
    return (q[..., 0] << 16) | (q[..., 1] << 8) | q[..., 2]


def _labeled(P):
    """P of the concepts with a per-texel color label (base or a decal over it) - for the dye mask. Does not change the image."""
    def LP(base, *decals, **kw):
        paint = P(base, *decals, **kw)

        def labels(p, face, box):
            shp = p.shape[:-1]
            lab = np.full(shp, code(base), np.int64)
            for d in decals:
                if getattr(d, 'shade_of_base', False):  # the vanilla-style edge (woutline) is dyed with the base
                    continue
                dc, da, _ = d(p, face, box)
                da = np.broadcast_to(np.asarray(da, float), shp)
                lab = np.where(da > 0.5, np.broadcast_to(code(dc), shp), lab)
            return lab
        paint.labels = labels
        return paint
    return LP


w.P = _labeled(w.P)  # before importing the concepts: they take P from wconcepts at load time
import wdetail  # noqa: E402 (detailed textures: shading, seams, rivets, folds - over the labeled painting, the labels stay)
import woutline  # noqa: E402 (edge style per look, EDGES: the dark outline of the concepts -> vanilla-like edge or none)
woutline.install(w, wdetail.kind)  # between the labels and the detail pass: labels see the new edges, details are drawn over them
wdetail.install(w)
import wslim5  # noqa: E402,F401 (registers the fifth-round concepts and R2 from the fourth)
import wr1  # noqa: E402,F401 (first-tier looks by core)
import wr8  # noqa: E402,F401 (R8 looks by Crown)
import wr7  # noqa: E402,F401 (R7 without the black outline)
import mesh_unfight  # noqa: E402

RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'divinerpgextended')
LOOKS = {'r1': 'r1v', 'r2': 'r2s', 'r3': 'r3v', 'r4': 'r4v', 'r5': 'r5v', 'r6': 'r6v', 'r7': 'r7k',
         'r1_shadow': 'r1t', 'r1_bedrock': 'r1k', 'r1_ender': 'r1o', 'r1_corrupted': 'r1r',
         'r8_flight': 'r8m', 'r8_regen': 'r8b', 'r8_arcana': 'r8c'}
# Edge style (1.1.17, tools/woutline.py): like worn vanilla armor - no dark outline, the edge of a detail is a slightly darker shade of
# its color; End, Bedrock and Arcana R8 have no edge at all.
EDGES = {'r1_bedrock': 'none', 'r1_ender': 'none', 'r8_arcana': 'none'}
EDGE_DEFAULT = 'vanilla'
# Translucent looks: opacity of the base (glow and boxes with the solid attribute are fully opaque). In the game
# ModelWandererArmor draws them with transparency.
TRANSLUCENT = {'r8_flight': 0.6}
# The main material of a look is what the dye recolors. By face area: gold and steel of R1, bedrock stone, corruption purple,
# End blue, Shadow black, gold of R2 (scarlet cloth on the greaves), blue planks of R3, purple of R4, white plate of R5, dark cloth of R6,
# lime of R7.
DYE = {
    'r1': ('#f0c41c', '#a87808', '#6a4a04', '#fff3a0', '#c8c8dc', '#8686a0'),
    'r1_bedrock': ('#525252', '#7c7c7c'),
    'r1_corrupted': ('#2a2150', '#4b3b82', '#594d9a', '#7a6cc4'),
    'r1_ender': ('#0c1426', '#16233e'),
    'r1_shadow': ('#2e2e2e', '#474747'),
    'r2': ('#f0c040', '#ffe27a', '#8a6420', '#9a6a20', '#c89a30'),
    'r3': ('#0e2f78', '#2060c8', '#2464d4', '#2a72e8', '#2f8fe8', '#3080f0', '#5aa0ff'),
    'r4': ('#6e2478', '#8e3a98', '#9a3aa0', '#e030d4', '#f590f0'),
    'r5': ('#eef0f4', '#e4e9f1', '#f6f8fb', '#aeb2ba', '#6a6e78'),
    'r6': ('#2a2a31', '#1c1c21', '#34343c', '#232329', '#222226', '#121214', '#2e2e32', '#5a5a60'),
    'r7': ('#3cd400', '#2a9400', '#4cff10', '#10e060', '#8fc83a'),
    'r8_flight': ('#8ccff4', '#e2f6ff'),
    'r8_regen': ('#3a3f52',),
    'r8_arcana': ('#3a2a6a', '#6a58b0'),
}
DYE_PIECE = {('r2', 'legs'): ('#7a2414', '#4a1408', '#7a1a08', '#f0c040', '#9a6a20')}
K = 2.0  # texels per model unit (1 for vanilla armor)
ATLAS_W = 512
# The second skin layer is inflated by 0.25, and the Botania armor the proportions were taken from by 0.2: the layer would stick out through it.
# So everything on the outside of a limb is pushed out further by PUSH: armor 0.36, undersuit 0.30. The cap is inflated by 0.5,
# the R6 hood lay exactly on it and would flicker: HEAD_PUSH is enough for the head.
PUSH, HEAD_PUSH = 0.16, 0.05
LIMBS = {'head': ((-4, 4), (-8, 0), (-4, 4)), 'body': ((-4, 4), (0, 12), (-2, 2)), 'rightArm': ((-3, 1), (-2, 10), (-2, 2)),
         'leftArm': ((-1, 3), (-2, 10), (-2, 2)), 'rightLeg': ((-2, 2), (0, 12), (-2, 2)), 'leftLeg': ((-2, 2), (0, 12), (-2, 2))}


def push_out(box, verts):
    """Shift outward along each axis instead of inflating the boxes: thin details do not get thicker, the layer order does not change."""
    limb = LIMBS.get(box.bone)
    if limb is None:
        return verts
    amount = HEAD_PUSH if box.bone == 'head' else PUSH
    out = np.array(verts, float)
    for axis, (lo, hi) in enumerate(limb):
        center, half = (lo + hi) / 2.0, (hi - lo) / 2.0
        d = out[:, axis] - center
        out[:, axis] = center + np.where(np.abs(d) >= half, d + np.sign(d) * amount, d * (1 + amount / half))
    if box.bone == 'head' and box.size[1] >= 6:  # the helmet shell covers the lower edge of the cap at the neck
        out[:, 1] = np.where((out[:, 1] > -0.7) & (out[:, 1] < 0.56), 0.56, out[:, 1])
    return out


def slot(b):
    if b.bone == 'head':
        return 'helmet'
    if b.bone in ('rightArm', 'leftArm'):
        return 'chest'
    if b.bone == 'body':
        return 'legs' if b.p0[1] >= 9.0 else 'chest'
    return 'boots' if b.p0[1] >= 6.5 else 'legs'


# Skirt (1.1.10): leg-piece details on the body that hang below the waist (tatters of the Wraith R8, the bone tail of R6, the crystal plates
# of R7). In the game they hang from the waist and do not tilt with the body: when sneaking the body leans forward and a skirt tilted with it
# flew back like a tail. In the mesh - their own bone 'skirt' in body coordinates.
LIMBS['skirt'] = LIMBS['body']
mk.BONES.setdefault('skirt', (0, 0, 0))
WAIST = 12.5


def bottom(b):
    """The lowest point of a box (or a set of quads) in bone coordinates (y grows downward)."""
    if hasattr(b, 'size'):
        c = np.array([[x, y, z] for x in (0, b.size[0]) for y in (0, b.size[1]) for z in (0, b.size[2])], float)
        return float(b.to_bone(c)[:, 1].max())
    return float(np.asarray(b.quads, float)[..., 1].max())


def build_model(name, k=K, atlas_w=ATLAS_W):
    wdetail.LOOK = LOOKS[name]  # per-look material fixes of the detail pass
    woutline.MODE = EDGES.get(name, EDGE_DEFAULT)  # read while the concept builds its paints
    boxes = w.CONCEPTS[LOOKS[name]][3]()
    for b in boxes:
        b.piece = slot(b)
        b.k = k
        if b.bone == 'body' and b.piece == 'legs' and bottom(b) > WAIST:
            b.bone = 'skirt'
    m = mk.Model('wanderer_' + name, boxes, atlas_width=atlas_w)
    m.warp = push_out
    return m


def luma(rgb):
    return np.asarray(rgb, float)[..., :3] @ np.array([0.299, 0.587, 0.114])


def dye_gray(lum, ref):
    """Mask brightness: the material's shadows and highlights are kept, but a dark material is also dyed noticeably."""
    return 0.25 + 0.75 * np.clip(lum / ref, 0, 1) ** 0.7


def dye_mask(m, name):
    """Gray mask of the main material by the model atlas (None - nothing to dye)."""
    if name not in DYE:
        return None
    out = np.zeros_like(m.img)
    for f in m.faces:
        labels = getattr(f.box.paint, 'labels', None)
        if labels is None:
            continue
        want = DYE_PIECE.get((name, f.box.piece), DYE[name])
        ref = max(luma(mk.rgb(c)) for c in want)
        pts, fu, fv = f.texel_points()
        p = pts.copy()
        fname = f.name
        if f.box.mirrored:  # as in Model: draw as for the original box
            p[..., 0] = f.box.size[0] - p[..., 0]
            f.name = {'east': 'west', 'west': 'east'}.get(fname, fname)
        lab = labels(p, f, f.box)
        f.name = fname
        block = m.img[f.y:f.y + f.ph, f.x:f.x + f.pw]
        sel = np.isin(lab, [code(c) for c in want]) & (block[..., 3] > 200)
        v = (dye_gray(luma(block) / 255.0, ref) * 255 + 0.5).astype(np.uint8)
        blk = np.zeros(block.shape, np.uint8)
        blk[..., 0] = blk[..., 1] = blk[..., 2] = v
        blk[..., 3] = np.where(sel, 255, 0)
        out[f.y:f.y + f.ph, f.x:f.x + f.pw] = blk
        out[f.y - 1, f.x:f.x + f.pw] = blk[0]
        out[f.y + f.ph, f.x:f.x + f.pw] = blk[-1]
        out[f.y - 1:f.y + f.ph + 1, f.x - 1] = out[f.y - 1:f.y + f.ph + 1, f.x]
        out[f.y - 1:f.y + f.ph + 1, f.x + f.pw] = out[f.y - 1:f.y + f.ph + 1, f.x + f.pw - 1]
    return out if out[..., 3].any() else None


def main(res=RES, k=K, atlas_w=ATLAS_W):
    mesh_dir = os.path.join(res, 'models', 'wanderer')
    tex_dir = os.path.join(res, 'textures', 'models', 'wanderer')
    for d in (mesh_dir, tex_dir):
        os.makedirs(d, exist_ok=True)
    for name in sorted(LOOKS):
        m = build_model(name, k, atlas_w)
        a = m.img[..., 3]
        glow = (a > 25) & (a < 200)
        base = m.img.copy()
        base[..., 3] = np.where(a > 25, 255, 0)
        if name in TRANSLUCENT:  # translucent base, except glow and opaque boxes
            base[..., 3] = np.where(a > 25, np.where(glow, 255, int(round(255 * TRANSLUCENT[name]))), 0)
            for f in m.faces:
                if getattr(f.box, 'solid', False):
                    blk = base[f.y - 1:f.y + f.ph + 1, f.x - 1:f.x + f.pw + 1, 3]
                    blk[blk > 0] = 255
        m.save(os.path.join(tex_dir, name + '.png'), os.path.join(mesh_dir, name + '.mesh'))
        mesh_unfight.unfight(os.path.join(mesh_dir, name + '.mesh'))  # coplanar overlapping faces would flicker through each other
        Image.fromarray(base, 'RGBA').save(os.path.join(tex_dir, name + '.png'))
        gpath = os.path.join(tex_dir, name + '_glow.png')
        if glow.any():
            g = m.img.copy()
            g[..., 3] = np.where(glow, 255, 0)
            Image.fromarray(g, 'RGBA').save(gpath)
        elif os.path.exists(gpath):
            os.remove(gpath)
        dye = dye_mask(m, name)
        dpath = os.path.join(tex_dir, name + '_dye.png')
        if dye is not None:
            Image.fromarray(dye, 'RGBA').save(dpath)
        elif os.path.exists(dpath):
            os.remove(dpath)
        share = 0 if dye is None else (dye[..., 3] > 0).sum() / max(1, (base[..., 3] > 0).sum())
        pieces = sorted({b.piece for b in m.boxes})
        print('%s %s: boxes %d, atlas %dx%d, glow %s, dyeable %d%%, parts %s' % (name, LOOKS[name], len(m.boxes), m.W, m.H,
                                                                                 'yes' if glow.any() else 'no', round(share * 100), ','.join(pieces)))


if __name__ == '__main__':
    if len(sys.argv) > 2 and sys.argv[1] == '--hd':
        # optional resource pack (tools/wanderer_hd_pack.sh): double resolution, own meshes for its UV layout
        main(os.path.join(sys.argv[2], 'assets', 'divinerpgextended'), 2 * K, 2 * ATLAS_W)
    else:
        main()
