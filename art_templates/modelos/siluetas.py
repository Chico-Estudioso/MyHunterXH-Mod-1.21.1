"""Junta en una lámina las siluetas de un grupo, en negro:   python siluetas.py formas

Las fotos las hace Taller.blacks('formas') dentro de Blockbench. Qué modelos, en qué postura y desde dónde, en siluetas.json. Arriba, todos a la misma escala y al lado de una persona;
debajo, cada uno de cerca y desde dos lados. Sale en build/modelos/<grupo>-siluetas.png y dice lo que mide cada uno.
"""
import json
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

HERE = Path(__file__).resolve().parent
OUT = HERE.parent.parent / "build/modelos"
PAPER, INK, SOFT, CELL = (236, 232, 222), (18, 17, 20), (120, 114, 104), (247, 244, 237)


def font(size, bold=False):
    for name in ("segoeuib.ttf" if bold else "segoeui.ttf", "DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf"):
        try:
            return ImageFont.truetype(name, size)
        except OSError:
            pass
    return ImageFont.load_default()


def black(path):
    """La foto, toda de un color, y dónde empieza y acaba."""
    alpha = Image.open(path).convert("RGBA").getchannel("A").point(lambda v: 255 if v > 100 else 0)
    flat = Image.new("RGBA", alpha.size, INK + (255,))
    flat.putalpha(alpha)
    return flat, alpha.getbbox()


def person(unit):
    """Quien juega, de frente: mide 1,8 bloques."""
    p = unit * 0.9375 / 16
    im = Image.new("RGBA", (round(16 * p), round(32 * p)))
    ImageDraw.Draw(im).rectangle([4 * p, 0, 12 * p, 8 * p], fill=(150, 142, 130, 255))
    ImageDraw.Draw(im).rectangle([0, 8 * p, 16 * p, 20 * p], fill=(150, 142, 130, 255))
    ImageDraw.Draw(im).rectangle([4 * p, 20 * p, 12 * p, 32 * p], fill=(150, 142, 130, 255))
    return im


def main(group):
    g = json.loads((HERE / "siluetas.json").read_text("utf-8"))[group]
    src, W, unit = OUT / f"{group}_siluetas", 2200, 106
    shots = []
    for c in g["modelos"]:
        im, box = black(src / f"{c['id']}_escala.png")
        px = im.width / g["ventana"]  # píxeles por bloque en la foto
        print(f"{c['id']}: {(box[2] - box[0]) / px:.2f} × {(box[3] - box[1]) / px:.2f} bloques, así puesto")
        shots.append((c, im.crop(box).resize((round((box[2] - box[0]) * unit / px), round((box[3] - box[1]) * unit / px)), Image.LANCZOS)))
    who, high = person(unit), max(im.height for _, im in shots)
    cols, cell = 3, (W - 80 - 2 * 24) // 3
    cells = []
    for c, _ in shots:
        views = [im.crop(box) for im, box in (black(src / f"{c['id']}_{n}.png") for n in range(2))]
        k = min((cell - 80) / sum(v.width for v in views), cell * 0.56 / max(v.height for v in views))
        cells.append((c, [v.resize((round(v.width * k), round(v.height * k)), Image.LANCZOS) for v in views]))
    rows = [cells[i:i + cols] for i in range(0, len(cells), cols)]
    below = sum(max(v.height for _, views in row for v in views) + 128 for row in rows)
    sheet = Image.new("RGB", (W, 140 + high + 64 + below + 16), PAPER)
    d = ImageDraw.Draw(sheet)
    d.text((40, 26), g["titulo"], font=font(44, True), fill=INK)
    d.text((40, 82), "Arriba, todos a la misma escala. Dibujo de Blockbench, no es el juego", font=font(24), fill=SOFT)
    floor, total = 140 + high, sum(im.width for _, im in shots) + who.width
    gap = (W - 80 - total) / len(shots)
    d.line([40, floor, W - 40, floor], fill=SOFT, width=2)
    sheet.paste(who, (40, floor - who.height), who)
    x = 40 + who.width + gap
    for c, im in shots:
        sheet.paste(im, (round(x), floor - im.height), im)
        d.text((round(x + im.width / 2), floor + 10), c["titulo"], font=font(24), fill=INK, anchor="ma")
        x += im.width + gap
    d.text((40 + who.width // 2, floor + 10), "Tú", font=font(24), fill=SOFT, anchor="ma")
    top = floor + 64
    for start in range(0, len(cells), cols):
        row = cells[start:start + cols]
        tall = max(v.height for _, views in row for v in views)
        for i, (c, views) in enumerate(row):
            x0 = 40 + i * (cell + 24)
            d.rounded_rectangle([x0, top, x0 + cell, top + tall + 104], 14, fill=CELL)
            d.text((x0 + 20, top + 10), c["titulo"], font=font(30, True), fill=INK)
            d.text((x0 + cell - 20, top + 18), c["nota"], font=font(20), fill=SOFT, anchor="ra")
            free = cell - sum(v.width for v in views)
            at = x0 + free / 3
            for v in views:
                sheet.paste(v, (round(at), top + 76 + tall - v.height), v)
                at += v.width + free / 3
        top += tall + 128
    sheet.save(OUT / f"{group}-siluetas.png")
    print(OUT / f"{group}-siluetas.png", sheet.size)


main(sys.argv[1])
