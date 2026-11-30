"""Edge style of the Wanderer armor: what the looks' trim decals (the dark outline around the details) become. install(w) wraps
wconcepts.P before the concept modules are imported and before wdetail.install, so the detail pass runs over the result; MODE is read
each time a paint is built, so it can be switched per look (EDGES in tools/wanderer_armor.py).
  'keep'    - the trims as drawn in the concepts (the game up to 1.1.16);
  'vanilla' - like worn vanilla armor (1.1.17): it has no dark contour, the edge of a plate is only 7-15 % darker in the same hue. An edge
              trim that is a darker shade of the base becomes a 1-texel edge EDGE_DARK of the base; trims in another hue or lighter than
              the base (decorative edging: the sky trim of R5, the red of R6, gold belts) stay. The edge counts as the base for the dye
              mask (shade_of_base), so dyed armor has no light rim. Vanilla also has a white glint in the top left corner of the plates:
              off (GLINT 0), the user asked to remove it;
  'none'    - every edge trim removed, decorative ones too (End, Bedrock and Arcana R8 in the game);
  'dim'     - every edge trim kept but faded 75 % toward the base color (concepts only)."""
import colorsys

import numpy as np

import meshkit as mk

MODE = 'keep'
EDGE_DARK = 0.88
DIM = 0.25
GLINT = 0.0  # strength of the white corner glint on metal, plate and crystal (0.85 in the concepts of 30.11.2026), 0 - none


def _rgb(c):
    if isinstance(c, str):
        h = c.lstrip('#')
        return np.array([int(h[i:i + 2], 16) / 255.0 for i in (0, 2, 4)])
    return np.asarray(c, float)


def _trim(width, col, glow, faces, shade=False):
    col = np.asarray(col, float)

    def d(p, face, box):
        if faces != 'all' and face.name not in faces:
            return col, 0.0, glow
        _, fu, fv = face.texel_points()
        return col, (mk.edge_dist(fu, fv, face) < width).astype(float), glow
    d.__qualname__ = 'trim.<locals>.d'
    d.shade_of_base = shade
    return d


def _glint(strength):
    white = np.array([1.0, 1.0, 1.0])

    def d(p, face, box):
        _, fu, fv = face.texel_points()
        if face.name in ('up', 'down') or face.wu < 2.5 or face.hu < 2.5:
            return white, 0.0, False
        if box.mirrored:
            fu = face.wu - fu
        k = face.pw / max(face.wu, 1e-6)
        iu, iv = np.floor(fu * k), np.floor(fv * k)
        hit = ((iv == 1) & (iu >= 1) & (iu <= 3)) | ((iu == 1) & (iv >= 2) & (iv <= 2))
        return white, hit.astype(float) * strength, False
    return d


def _is_outline(base, col):
    """A darker shade of the base: lower value and a close hue (or a gray base)."""
    hb, sb, vb = colorsys.rgb_to_hsv(*base)
    hc, sc, vc = colorsys.rgb_to_hsv(*col)
    dh = min(abs(hb - hc), 1 - abs(hb - hc)) * 360
    return vc < vb * 0.97 and (dh < 40 or sb < 0.15 or vc < 0.12)


def install(w, kind=None):
    """kind(base, bevel, alpha, decals) -> material (wdetail.kind): the glint goes only on metal, plate and crystal."""
    orig = w.P

    def P(base, *decals, **kw):
        if MODE == 'keep':
            return orig(base, *decals, **kw)
        b = _rgb(base)
        out = []
        for d in decals:
            if not getattr(d, '__qualname__', '').startswith('trim.'):
                out.append(d)
                continue
            fv = dict(zip(d.__code__.co_freevars, (c.cell_contents for c in d.__closure__)))
            width, col, glow, faces = fv.get('w'), np.asarray(fv.get('c'), float), fv.get('glow', False), fv.get('faces', 'all')
            if MODE == 'none':
                continue
            if MODE == 'dim':
                out.append(_trim(width, b + (col - b) * DIM, glow, faces))
            elif MODE == 'vanilla':
                if _is_outline(b, col):
                    out.append(_trim(min(width, 0.5), b * EDGE_DARK, glow, faces, shade=True))
                else:
                    out.append(d)
        if (MODE == 'vanilla' and GLINT > 0 and kind is not None
                and kind(base, kw.get('bevel', 0.2), kw.get('alpha'), decals) in ('metal', 'plate', 'crystal')):
            out.append(_glint(GLINT))
        return orig(base, *out, **kw)
    w.P = P
