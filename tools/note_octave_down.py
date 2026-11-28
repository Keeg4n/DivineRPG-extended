"""A note block sample one octave lower: the recording is played at half speed (like a tape: the timbre and the attack stay natural for a
bass); the note rings twice as long, as a lower string does. The original is short (a bass pluck of 0.28 s), the low one stays under 0.6 s.

Run from the repo root: python3 tools/note_octave_down.py bass bass_low
(reads and writes src/main/resources/assets/divinerpgextended/sounds/note/<name>.ogg)
"""
import os
import sys

import numpy as np
import soundfile as sf

DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "divinerpgextended", "sounds", "note")
FADE = 0.08  # seconds


def octave_down(src, dst):
    data, rate = sf.read(os.path.join(DIR, src + ".ogg"), always_2d=True)
    n = len(data)
    t = np.arange(2 * n) / 2.0  # every source sample twice as long: half speed, an octave lower
    out = np.stack([np.interp(t, np.arange(n), data[:, c]) for c in range(data.shape[1])], axis=1)
    f = min(len(out), int(FADE * rate))
    out[len(out) - f:] *= np.linspace(1.0, 0.0, f)[:, None]
    peak = np.max(np.abs(out))
    if peak > 0:
        out *= np.max(np.abs(data)) / peak  # the same peak level as the original
    sf.write(os.path.join(DIR, dst + ".ogg"), out, rate, format="OGG", subtype="VORBIS")
    return len(out) / float(rate)


if __name__ == "__main__":
    print("%.2f s" % octave_down(sys.argv[1], sys.argv[2]))
