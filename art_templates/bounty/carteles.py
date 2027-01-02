#!/usr/bin/env python3
"""Los carteles de «Se busca» que pintó el autor, preparados para el juego. Los originales pesan 50 MB y no van en el repositorio: se dan como argumento,
en dos carpetas con quince imágenes de 1024x1536 cada una, por orden (01_…, 02_…, 15_…). Desde la raíz del repositorio:

    python3 -I art_templates/bounty/carteles.py <con el hueco vacío> <con la cifra puesta> [lámina.jpg]

Las dos carpetas pueden ser la misma menos en la cifra: de la primera salen los carteles de la pantalla, donde la cifra la escribe el juego, y de la segunda
solo se recorta la cifra, para los cuadros. Escribe:

  textures/gui/bounty/sheet_es.png y sheet_en.png   el papel sin nadie, en cada idioma (300x450). El inglés se compone aquí, con sus mismas letras.
  textures/gui/bounty/face_<n>.png                  los quince retratos (0 es el 01), para poner encima del papel en PHOTO
  textures/gui/bounty/figures.png                   las cifras, a juego con las del autor: 0123456789, el punto, la coma y la J
  textures/painting/wanted_<n>.png                  los quince cuadros, con la cifra del autor (128x192, dos bloques por tres)

Los sitios (PHOTO, SUM…) se repiten en client/ui/WantedSheet: si cambia uno aquí, cambia allí.
"""
import os, sys
import numpy as np
from PIL import Image

OUT = 'src/main/resources/assets/myhunterxh/textures/'
BIG, SMALL, WALL = (1024, 1536), (300, 450), (128, 192)
MANY = 15
# Dónde está cada cosa en el original. Es igual en los quince: lo comprueba check().
TITLE, UNDER, REWARD, SUM = (70, 90, 960, 306), (236, 316, 794, 404), (136, 1154, 900, 1252), (186, 1266, 838, 1464)
FRAME, HEAD, BODY = (137, 437, 882, 1118), (346, 490, 674, 818), (182, 818, 838, 1118)
PHOTO = (52, 142, 248, 328)        # el retrato, ya en pequeño: lo único que cambia de uno a otro
DARK = 100                         # más oscuro que esto es tinta
SOFT = '{"texture": {"blur": true, "clamp": true}}\n'


def read(folder):
    names = sorted(n for n in os.listdir(folder) if n.lower().endswith('.png') and n[:2].isdigit())
    if len(names) != MANY: sys.exit('En %s hay %d carteles y tienen que ser %d.' % (folder, len(names), MANY))
    out = []
    for n in names:
        im = Image.open(os.path.join(folder, n)).convert('RGB')
        if im.size != BIG: sys.exit('%s mide %dx%d y tiene que medir %dx%d.' % ((n,) + im.size + BIG))
        out.append(np.asarray(im).astype(float))
    return np.stack(out)


def area(a, box): return a[box[1]:box[3], box[0]:box[2]]


def grey(a): return a @ np.array([.299, .587, .114])


def check(new, old):
    """Que los quince sean el mismo papel: si no lo son, los sitios de arriba no valen y hay que volver a medirlos."""
    moved = new.std(0).max(-1)
    for box in (HEAD, BODY): area(moved, box)[:] = 0
    if moved.max() > 2: sys.exit('Los carteles no son el mismo papel con otra cara: cambian en %s.' % (np.argwhere(moved > 2)[0][::-1],))
    for i in range(MANY):
        if (grey(area(old[i], SUM)) < DARK).mean() < .1: sys.exit('Al cartel %02d de la segunda carpeta le falta la cifra.' % (i + 1))
        if (grey(area(new[i], SUM)) < DARK).any(): sys.exit('El cartel %02d de la primera carpeta ya lleva cifra.' % (i + 1))


# ── El papel ──────────────────────────────────────────────────────────────────

def blur(a, r):
    """Media en ventana de 2r+1, a lo ancho y a lo alto."""
    for axis in (0, 1):
        pad = [(0, 0)] * a.ndim; pad[axis] = (r + 1, r)
        c = np.cumsum(np.pad(a, pad, 'edge'), axis)
        n = a.shape[axis]
        a = (np.take(c, np.arange(2 * r + 1, n + 2 * r + 1), axis) - np.take(c, np.arange(n), axis)) / (2 * r + 1)
    return a


def grain(sheet):
    """Las manchitas del papel, sacadas de donde va la cifra, que está limpio."""
    clean = area(sheet, (196, 1270, 828, 1460))
    return clean - blur(clean, 30)


def tiled(g, h, w):
    """Ese grano, repetido en espejo para que no se note la costura."""
    g = np.concatenate([g, g[::-1]], 0); g = np.concatenate([g, g[:, ::-1]], 1)
    return np.tile(g, (h // g.shape[0] + 1, w // g.shape[1] + 1, 1))[:h, :w]


def wipe(sheet, box):
    """Borra lo que haya escrito en ese sitio y deja el papel, con su color de alrededor."""
    part = area(sheet, box)
    ink = blur((grey(part) < 150).astype(float)[..., None], 4)[..., 0] > 0
    keep = (~ink).astype(float)[..., None]
    full, weight = part * keep, keep
    for _ in range(3): full, weight = blur(full, 24), blur(weight, 24)
    flat = full / np.maximum(weight, 1e-6)
    part[ink] = (flat + tiled(grain(sheet), *part.shape[:2]))[ink]


def nobody(sheet):
    """El retrato, sin nadie: el cielo y el horizonte de los lados, seguidos por el medio, a escalones como el resto."""
    step, src = 13, sheet.copy()
    for box, top, left, right in ((HEAD, HEAD[1] - 2, (326, 343), (677, 694)), (BODY, BODY[1], (142, 179), (842, 878))):
        for y0 in range(top, box[3], step):
            rows = slice(y0, min(y0 + step, box[3]))
            a, b = np.median(src[rows, left[0]:left[1]], (0, 1)), np.median(src[rows, right[0]:right[1]], (0, 1))
            x0, x1 = box[0] - 2, box[2] + 2
            t = ((np.arange(x0, x1) - x0) // step * step / (x1 - x0))[:, None]
            sheet[rows, x0:x1] = a + (b - a) * t + tiled(grain(src), rows.stop - y0, x1 - x0) * .6


# ── Las letras que faltan para el inglés ─────────────────────────────────────

def letter(rows, *boxes):
    """Una letra de {rows} filas, a base de cajas (x0, y0, x1, y1) en casillas."""
    m = np.zeros((rows, max(b[2] for b in boxes)), bool)
    for x0, y0, x1, y1 in boxes: m[y0:y1, x0:x1] = True
    return m


def slant(m, x0, y0, x1, y1, wide, step=2):
    """Un palo torcido, a escalones de {step} filas."""
    for y in range(y0, y1, step):
        x = round(x0 + (x1 - x0) * (y - y0) / max(1, y1 - step - y0))
        m[y:min(y + step, y1), x:x + wide] = True
    return m


def big_d(): return letter(32, (0, 0, 15, 6), (0, 26, 15, 32), (2, 0, 8, 32), (13, 2, 17, 30), (13, 4, 19, 28), (11, 6, 13, 8), (11, 24, 13, 26))


def big_t(): return letter(32, (0, 0, 20, 6), (0, 0, 5, 11), (15, 0, 20, 11), (7, 0, 13, 32), (4, 26, 16, 32))


def big_n(): return slant(letter(32, (0, 0, 9, 5), (0, 27, 10, 32), (2, 0, 8, 32), (15, 0, 24, 5), (16, 0, 22, 32)), 3, 2, 15, 32, 7)


def big_w():
    m = letter(32, (0, 0, 10, 5), (22, 0, 32, 5), (12, 6, 20, 10))
    for x0, x1 in ((2, 6), (24, 20)): slant(m, x0, 0, x1, 32, 6)
    for x0, x1 in ((13, 9), (13, 17)): slant(m, x0, 8, x1, 32, 6)
    return m


def small(text): return np.array([[c == '#' for c in row] for row in text.split()])


LITTLE = {
    'D': small('#######.. ########. .##..###. .##...### .##...### .##...### .##...### .##...### .##..###. ########. #######..'),
    'a': small('....... ....... ....... .#####. ##..### ....### .###### ###.### ##..### ####### .###.##'),
    'd': small('...####. ...####. ....###. .######. ###.###. ##..###. ##..###. ##..###. ##..###. ######## .###.###'),
    'l': small('####. ####. .###. .###. .###. .###. .###. .###. .###. ##### #####'),
}
REWARD_D = small('##############.... ################.. ################.. ################.. ..####....######.. ..####......#####. ..####......#####. '
                 '..####......#####. ..####......#####. ..####......#####. ..####......#####. ..####......#####. ..####......#####. ..####....######.. '
                 '################.. ################.. ################.. ##############....')


def blow(m, cx, cy):
    """Las casillas, a su tamaño en el original."""
    h, w = m.shape
    ys, xs = (np.arange(round(h * cy)) / cy).astype(int).clip(0, h - 1), (np.arange(round(w * cx)) / cx).astype(int).clip(0, w - 1)
    return m[ys][:, xs]


def lift(sheet, box): return grey(area(sheet, box)) < DARK


def compose(sheet, ink, pieces, box, gap):
    """Pone las piezas en fila, centradas en su sitio y apoyadas abajo. Un número en la fila es un hueco."""
    wide = sum(p if isinstance(p, (int, float)) else p.shape[1] for p in pieces) + gap * sum(not isinstance(a, (int, float)) and not isinstance(b, (int, float)) for a, b in zip(pieces, pieces[1:]))
    x = (box[0] + box[2]) / 2 - wide / 2
    for i, p in enumerate(pieces):
        if isinstance(p, (int, float)): x += p; continue
        h, w = p.shape; y0, x0 = box[3] - h, round(x)
        spot = sheet[y0:y0 + h, x0:x0 + w]
        spot[p] = tiled(ink, h, w)[p]
        x += w + (gap if i + 1 < len(pieces) and not isinstance(pieces[i + 1], (int, float)) else 0)


def english(es):
    """«WANTED · Dead or alive · REWARD», con las letras que ya tiene el cartel y las que faltan, hechas a su manera."""
    en = es.copy()
    ink = area(es, (376, 110, 400, 290)).copy()                                  # el palo de la B: tinta de la suya
    for box in (TITLE, UNDER, REWARD): wipe(en, box)
    c = lambda m: blow(m, 6, 204 / 32)
    compose(en, ink, [c(big_w()), lift(es, (826, 96, 953, 300)), c(big_n()), c(big_t()), lift(es, (201, 96, 314, 300)), c(big_d())], (78, 96, 952, 300), 10)
    u = lambda x0, x1: lift(es, (x0, 322, x1, 398))
    s = lambda k: blow(LITTLE[k], 6, 76 / 11)
    e, o, r, i, v = u(632, 669), u(390, 427), u(674, 710), u(308, 333), u(337, 385)
    compose(en, ink, [s('D'), e, s('a'), s('d'), 26, o, r, 26, s('a'), s('l'), i, v, e], (241, 322, 787, 398), 6)
    w = lambda x0, x1: lift(es, (x0, 1161, x1, 1245))
    compose(en, ink, [w(144, 223), w(229, 295), w(439, 526)[::-1], w(813, 892), w(144, 223), blow(REWARD_D, 4.75, 84 / 18)], (144, 1161, 891, 1245), 12)
    return en


# ── Las cifras ────────────────────────────────────────────────────────────────

ROUND, FULL, EDGE = '.#####.', '#######', '##...##'
GLYPHS = {
    '0': [ROUND, FULL] + [EDGE] * 8 + [FULL, ROUND],
    '1': ['..##.', '.###.', '####.'] + ['..##.'] * 7 + ['#####'] * 2,
    '2': [ROUND, FULL, EDGE, EDGE, '.....##', '....###', '..####.', '.###...', '###....', EDGE, FULL, FULL],
    '3': [ROUND, FULL, EDGE, '.....##', '....###', '..####.', '..####.', '....###', '.....##', EDGE, FULL, ROUND],
    '4': ['....##.', '...###.', '..####.', '..####.', '.##.##.', '.##.##.', '##..##.', FULL, FULL, '....##.', '...####', '...####'],
    '5': [FULL, FULL, '##.....', '##.....', '######.', FULL, '.....##', '.....##', '.....##', EDGE, FULL, ROUND],
    '6': [ROUND, FULL, EDGE, '##.....', '######.', FULL, EDGE, EDGE, EDGE, EDGE, FULL, ROUND],
    '7': [FULL, FULL, EDGE, '.....##', '....##.', '....##.', '...##..', '...##..', '..##...', '..##...', '..##...', '..##...'],
    '8': [ROUND, FULL, EDGE, EDGE, FULL, ROUND, FULL, EDGE, EDGE, EDGE, FULL, ROUND],
    '9': [ROUND, FULL, EDGE, EDGE, EDGE, EDGE, FULL, '.######', '.....##', EDGE, FULL, ROUND],
    '.': ['..'] * 10 + ['##'] * 2,
    ',': ['..'] * 9 + ['##', '##', '#.'],
    'J': ['...####', '...####'] + ['....##.'] * 6 + ['##..##.'] * 2 + ['######.', '.####..'],
}
CELL, ROOM = 6, 8                                                              # cada casilla, y las que ocupa cada cifra en la tira


def figures(ink):
    tall = len(GLYPHS['0'])
    strip = np.zeros((tall * CELL, len(GLYPHS) * ROOM * CELL, 4), np.uint8)
    strip[..., :3] = ink                                                       # del mismo color lo transparente: al suavizar no sale un borde
    for n, rows in enumerate(GLYPHS.values()):
        for y, row in enumerate(rows):
            for x, c in enumerate(row):
                if c == '#': strip[y * CELL:(y + 1) * CELL, (n * ROOM + x) * CELL:(n * ROOM + x + 1) * CELL, 3] = 255
    return Image.fromarray(strip, 'RGBA')


# ── Guardar ───────────────────────────────────────────────────────────────────

def small_image(a, size): return Image.fromarray(a.clip(0, 255).round().astype(np.uint8), 'RGB').resize(size, Image.LANCZOS)


def save(im, path, colors=0, soft=True):
    os.makedirs(os.path.dirname(OUT + path), exist_ok=True)
    if colors: im = im.quantize(colors, Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)
    im.save(OUT + path, optimize=True)
    if soft: open(OUT + path + '.mcmeta', 'w').write(SOFT)
    return os.path.getsize(OUT + path)


def main(new, old, picture=None):
    new, old = read(new), read(old)
    check(new, old)
    es = new[0].copy(); nobody(es)
    weight = 0
    for name, sheet in (('es', es), ('en', english(es))): weight += save(small_image(sheet, SMALL), 'gui/bounty/sheet_%s.png' % name, 96)
    for i in range(MANY): weight += save(small_image(new[i], SMALL).crop(PHOTO), 'gui/bounty/face_%d.png' % i, 64)
    weight += save(figures(np.median(area(es, (376, 110, 400, 290)), (0, 1)).astype(np.uint8)), 'gui/bounty/figures.png')
    screen = weight
    for i in range(MANY):
        wall = new[i].copy(); area(wall, SUM)[:] = area(old[i], SUM)
        weight += save(small_image(wall, WALL), 'painting/wanted_%d.png' % (i + 1), 64, False)
    print('Carteles: %d KB en la pantalla y %d KB en los cuadros.' % (screen // 1024, (weight - screen) // 1024))
    if picture:
        side = [Image.open(OUT + 'gui/bounty/sheet_%s.png' % n).convert('RGB') for n in ('es', 'en')]
        out = Image.new('RGB', (SMALL[0] * 2 + 30, SMALL[1] + 20 + 96), (40, 36, 34))
        for n, im in enumerate(side): out.paste(im, (10 + n * (SMALL[0] + 10), 10))
        strip = Image.open(OUT + 'gui/bounty/figures.png').convert('RGBA')
        plate = Image.new('RGBA', strip.size, (240, 190, 110, 255)); plate.alpha_composite(strip)
        out.paste(plate.convert('RGB'), (10, SMALL[1] + 24)); out.save(picture, quality=92)


if __name__ == '__main__':
    if len(sys.argv) < 3: sys.exit(__doc__)
    main(*sys.argv[1:4])
