"""Enseña una skin de jugador desde los cuatro lados, sin abrir nada: para ver cómo es antes de tocarla.

    python skins.py gon killua silva      → build/skins.png
"""
import sys
from pathlib import Path

import numpy as np
from PIL import Image

from piel import SKIN, TEXTURES, mide

K = 9
# De cada lado: qué cara de cada parte se ve, y dónde cae en el dibujo
SIDES = {"north": [("head", "north", 4, 0), ("body", "north", 4, 8), ("right_arm", "north", 0, 8), ("left_arm", "north", 12, 8), ("right_leg", "north", 4, 20), ("left_leg", "north", 8, 20)],
         "east": [("head", "east", 2, 0), ("right_leg", "east", 4, 20), ("body", "east", 4, 8), ("right_arm", "east", 4, 8)],
         "south": [("head", "south", 4, 0), ("body", "south", 4, 8), ("right_arm", "south", 12, 8), ("left_arm", "south", 0, 8), ("right_leg", "south", 8, 20), ("left_leg", "south", 4, 20)],
         "west": [("head", "west", 2, 0), ("left_leg", "west", 4, 20), ("body", "west", 4, 8), ("left_arm", "west", 4, 8)]}
OVER = {"head": "hat", "body": "jacket", "right_arm": "right_sleeve", "left_arm": "left_sleeve", "right_leg": "right_pants", "left_leg": "left_pants"}


def cara(im, name, face):
    u, v, w, h, d = mide(im, name)
    a, b, n, k = {"east": (u, v + d, d, h), "north": (u + d, v + d, w, h), "west": (u + d + w, v + d, d, h), "south": (u + 2 * d + w, v + d, w, h)}[face]
    return im.crop((a, b, a + n, b + k))


def dibuja(im):
    out = Image.new("RGBA", (16 * 4 + 6, 33), (70, 74, 84, 255))
    for n, parts in enumerate(SIDES.values()):
        for name, face, x, y in parts:
            for layer in (name, OVER[name]):
                piece = cara(im, layer, face)
                if piece.width == 3 and "arm" in name and x == 0:
                    piece = piece.crop((-1, 0, 3, 12))
                out.alpha_composite(piece, (n * 17 + x + 1, y))
    return out


if __name__ == "__main__":
    rows = [dibuja(Image.open(p if Path(p).exists() else TEXTURES / f"{p}.png").convert("RGBA")) for p in sys.argv[1:]]
    wide = 2 if len(rows) > 2 else 1
    sheet = Image.new("RGBA", (wide * 71, -(-len(rows) // wide) * 34), (40, 42, 48, 255))
    for i, r in enumerate(rows):
        sheet.paste(r, (i % wide * 71, i // wide * 34))
    out = Path(__file__).resolve().parents[2] / "build/skins.png"
    sheet.resize((sheet.width * K, sheet.height * K), Image.Resampling.NEAREST).save(out)
    print(out, *sys.argv[1:])
