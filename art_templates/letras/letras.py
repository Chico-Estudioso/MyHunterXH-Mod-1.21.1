#!/usr/bin/env python3
"""Las letras de Nen, leídas de letter/Glyph.java: aquí no se vuelve a escribir ningún trazo. Desde la raíz del repositorio:

    python3 art_templates/letras/letras.py docs/img/letras-de-nen.jpg   # la lámina del documento
    python3 art_templates/letras/letras.py mirar.png slow                # una sola, grande y con sus puntos, para dibujarla

De aquí salen también las letras de los iconos (art_templates/items/generar.py). Cómo se añade una: docs/AMPLIAR-EL-MOD.md."""
import os, re, sys
from math import hypot

HERE = os.path.dirname(os.path.abspath(__file__))
JAVA = os.path.join(HERE, '..', '..', 'src/main/java/com/myhunterxh/letter/Glyph.java')
LANG = os.path.join(HERE, '..', '..', 'src/main/resources/assets/myhunterxh/lang/es_es.json')
FINE = 24


def along(a, b, c, d, t): return .5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t ** 3)


def smooth(text):
    """Lo mismo que Glyph.smooth, sin repartir los puntos."""
    runs, run = [], []
    for pair in text.split(' '):
        p = tuple(int(v) / 100 for v in pair.split(','))
        if run and run[-1] == p:
            runs.append(run)
            run = []
        run.append(p)
    runs.append(run)
    out = []
    for r in runs:
        for i in range(len(r) - 1):
            a, b, c, d = r[max(0, i - 1)], r[i], r[i + 1], r[min(len(r) - 1, i + 2)]
            out += [(along(a[0], b[0], c[0], d[0], k / FINE), along(a[1], b[1], c[1], d[1], k / FINE)) for k in range(FINE)]
        out.append(r[-1])
    return out


def read():
    """{id: (color, 'WEAPON'…, [texto de cada trazo])}, en su orden."""
    java, out = open(JAVA, encoding='utf-8').read(), {}
    for name, color, where, strokes in re.findall(r'\("(\w+)", 0x([0-9A-F]{6}), EnumSet\.of\(([^)]*)\),\s*((?:"[\d, ]+"(?:,\s*)?)+)\)', java):
        out[name] = (tuple(int(color[i:i + 2], 16) for i in (0, 2, 4)), where.replace('Surface.', ''), re.findall(r'"([^"]+)"', strokes))
    return out


LETTERS = read()


def strokes(name): return [smooth(s) for s in LETTERS[name][2]]


def brush(draw, name, x, y, size, color, width):
    """Como con un pincel: entra fino, se carga y sale en punta."""
    for line in strokes(name):
        far = [0]
        for a, b in zip(line, line[1:]): far.append(far[-1] + hypot(b[0] - a[0], b[1] - a[1]))
        many, at = max(2, int(far[-1] * size / max(1, width * .06))), 1
        for i in range(many + 1):
            t = i / many
            while at < len(far) - 1 and far[at] < t * far[-1]: at += 1
            k = (t * far[-1] - far[at - 1]) / max(1e-9, far[at] - far[at - 1])
            px, py = (line[at - 1][j] + (line[at][j] - line[at - 1][j]) * k for j in (0, 1))
            w = width * (.62 + .38 * min(1, t * 5)) * (1 - .55 * max(0, t - .72) / .28)
            cx, cy = x + px * size, y + py * size
            draw.ellipse([cx - w / 2, cy - w / 2, cx + w / 2, cy + w / 2], fill=color)


def one(path, name, size=760):
    from PIL import Image, ImageDraw
    im = Image.new('RGB', (size, size), (236, 222, 190))
    d = ImageDraw.Draw(im)
    brush(d, name, 0, 0, size, (40, 30, 44), size * .085)
    for n, text in enumerate(LETTERS[name][2]):
        for pair in text.split(' '):
            px, py = (int(v) / 100 * size for v in pair.split(','))
            d.ellipse([px - 5, py - 5, px + 5, py + 5], fill=(226, 60, 60))
        px, py = (int(v) / 100 * size for v in text.split(' ')[0].split(','))
        d.text((px + 8, py - 16), str(n + 1), fill=(226, 60, 60))
    im.save(path)


def sheet(path):
    """Las seis, con el nombre que llevan en el juego y dónde se escriben."""
    import json
    from PIL import Image, ImageDraw, ImageFont
    words = json.load(open(LANG, encoding='utf-8'))
    try:
        big, small = ImageFont.truetype('DejaVuSans-Bold.ttf', 26), ImageFont.truetype('DejaVuSans.ttf', 17)
    except OSError:
        big = small = ImageFont.load_default()
    cell, gap, foot, k = 250, 22, 74, 3
    cols = 3
    rows = -(-len(LETTERS) // cols)
    wide, high = cols * (cell + gap) + gap, rows * (cell + foot + gap) + gap
    im = Image.new('RGB', (wide * k, high * k), (24, 20, 34))
    d = ImageDraw.Draw(im)
    spots = []
    for n, (name, (color, where, lines)) in enumerate(LETTERS.items()):
        x, y = gap + n % cols * (cell + gap), gap + n // cols * (cell + foot + gap)
        spots.append((x, y, name, color, where, len(lines)))
        d.rounded_rectangle([x * k, y * k, (x + cell) * k, (y + cell) * k], 10 * k, fill=(236, 222, 190))
        d.rounded_rectangle([x * k, (y + cell - 7) * k, (x + cell) * k, (y + cell) * k], 3 * k, fill=color)
        brush(d, name, (x + 30) * k, (y + 26) * k, (cell - 60) * k, tuple(round(c * .30) for c in color), 18 * k)
    im = im.resize((wide, high), Image.LANCZOS)
    d = ImageDraw.Draw(im)
    for x, y, name, color, where, many in spots:
        key = 'letter.myhunterxh.' + name
        d.text((x + 2, y + cell + 8), words.get(key, name), font=big, fill=color)
        d.text((x + 2, y + cell + 42), ('Arma y suelo' if 'WEAPON' in where else 'Pergamino') + f' · {many} trazos', font=small, fill=(190, 186, 206))
    im.save(path, quality=90)


if __name__ == '__main__':
    if len(sys.argv) < 2: sys.exit(__doc__)
    if len(sys.argv) > 2: one(sys.argv[1], sys.argv[2])
    else: sheet(sys.argv[1])
