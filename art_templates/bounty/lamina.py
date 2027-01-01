#!/usr/bin/env python3
"""Las dos láminas de los carteles para los documentos, con lo que ya hay en el mod: no hacen falta los originales. Desde la raíz del repositorio:

    python3 art_templates/bounty/lamina.py            # escribe docs/img/carteles.jpg y docs/img/carteles-pantalla.jpg

La primera enseña los quince cuadros y, de cuatro de ellos, las personas del fuego. La segunda es un DIBUJO de la pantalla, no una foto: sus medidas son las de
WantedScreen y WantedSheet, pero la letra no es la de Minecraft. Si se cambia la pantalla, se cambia aquí o se quita.
"""
import importlib.util, json, os
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location('generar', os.path.join(HERE, 'generar.py'))
gen = importlib.util.module_from_spec(spec)
spec.loader.exec_module(gen)
T = gen.TEXTURES
TEXTS = json.load(open('src/main/resources/assets/myhunterxh/lang/es_es.json', encoding='utf-8'))
DEJAVU = '/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'


def font(size, bold=False):
    path = DEJAVU % ('-Bold' if bold else '')
    return ImageFont.truetype(path, size) if os.path.exists(path) else ImageFont.load_default(size)


def texture(path): return Image.open(T + path).convert('RGBA')


# ── Los quince, y la gente del fuego ──────────────────────────────────────────

def posters():
    w, h, gap = 192, 288, 14
    out = Image.new('RGB', (8 * (w + gap) + gap, 2 * (h + gap) + gap + 262), (38, 34, 40))
    d = ImageDraw.Draw(out)
    for i in range(15):
        row, col = divmod(i, 8)
        out.paste(texture('painting/wanted_%d.png' % (i + 1)).resize((w, h), Image.LANCZOS).convert('RGB'), (gap + col * (w + gap), gap + row * (h + gap)))
    top, k = 2 * (h + gap) + gap + 8, 4
    d.text((gap + 2, top), 'Junto al fuego: la misma cara, cada cual con su pelo, su piel y sus ojos. Las tres pistas dicen quién es.', (236, 226, 204), font(19, True))
    step = (out.width - gap) // 4
    for n, (face, outfits) in enumerate(((0, (1, 1, 2, 1)), (5, (3, 0, 0, 0)), (8, (4, 4, 4, 5)), (13, (2, 2, 0, 2)))):   # uno viste distinto, como en un caso
        x = gap + n * step
        out.paste(texture('gui/bounty/face_%d.png' % face).convert('RGB').resize((98, 93), Image.LANCZOS), (x, top + 44))
        d.text((x, top + 142), 'Peligro %d' % (face // 3 + 1), (196, 180, 150), font(15))
        for t in range(4):
            im = gen.g.standing(gen.OUTFITS[outfits[t]]((face, t)), False, k)
            out.paste(im, (x + 112 + t * 72, top + 44 + 60), im)
    return out


# ── El dibujo de la pantalla ──────────────────────────────────────────────────

K = 3
GOLD, EDGE, TEXT, DIM, OFF, GOOD, BAD = (255, 210, 60), (184, 134, 11), (228, 228, 238), (154, 154, 172), (98, 98, 110), (143, 230, 160), (255, 122, 112)
GLYPHS = '0123456789.,J'


class Pen:
    """Dibuja en píxeles de la pantalla del juego, a {K} por uno."""

    def __init__(self, w, h):
        self.im = Image.new('RGBA', (w * K, h * K), (16, 14, 22, 255)); self.d = ImageDraw.Draw(self.im)

    def box(self, x, y, w, h, c): self.d.rectangle((round(x * K), round(y * K), round((x + w) * K) - 1, round((y + h) * K) - 1), fill=c)

    def outline(self, x, y, w, h, c):
        for a in ((x, y, w, 1), (x, y + h - 1, w, 1), (x, y, 1, h), (x + w - 1, y, 1, h)): self.box(*a, c)

    def put(self, im, x, y, w, h, tint=None, soft=True):
        im = im.resize((round(w * K), round(h * K)), Image.LANCZOS if soft else Image.NEAREST)
        if tint: im = Image.merge('RGBA', [b.point(lambda v, t=t: v * t // 255) for b, t in zip(im.split(), tint + (255,))])
        self.im.alpha_composite(im, (round(x * K), round(y * K)))

    def wide(self, t): return self.d.textlength(t, font(25)) / K

    def text(self, t, x, y, c): self.d.text((x * K, (y - 1) * K), t, c, font(25))

    def center(self, t, x, y, c): self.text(t, x - self.wide(t) / 2, y, c)

    def lines(self, t, x, y, w, most, c):
        row, rows = '', []
        for word in t.split():
            if self.wide((row + ' ' + word).strip()) > w: rows.append(row); row = word
            else: row = (row + ' ' + word).strip()
        for r in (rows + [row])[:most]: self.text(r, x, y, c); y += 10
        return y

    def button(self, t, x, y, w, h):
        self.box(x, y, w, h, EDGE); self.box(x + 1, y + 1, w - 2, h - 2, (42, 34, 20)); self.center(t, x + w / 2, y + 5, GOLD)

    def sheet(self, x, y, w, face, jenny, tint=None):
        s = w / 300
        self.box(x + 2, y + 2, w, w * 1.5, (4, 4, 6))
        self.put(texture('gui/bounty/sheet_es.png'), x, y, w, w * 1.5, tint)
        if face >= 0: self.put(texture('gui/bounty/face_%d.png' % face), x + 52 * s, y + 142 * s, 196 * s, 186 * s, tint)
        text = '{:,}'.format(jenny).replace(',', '.') + 'J'
        wide = lambda c: 2 if c in '.,' else 5 if c == '1' else 7
        cells = 1 + sum(wide(c) + 1 for c in text)
        each, at, strip = min(5.4, 188 / cells), 0, texture('gui/bounty/figures.png')
        for c in text:
            if c == 'J': at += 2
            u = GLYPHS.index(c) * 48
            self.put(strip.crop((u, 0, u + wide(c) * 6, 72)), x + (56 + (188 - cells * each) / 2 + at * each) * s, y + 374.5 * s, wide(c) * each * s, 52.5 * s, tint)
            at += wide(c) + 1


def tr(key, *args): return TEXTS['bounty.myhunterxh.' + key] % args if args else TEXTS['bounty.myhunterxh.' + key]


def frame(p, t, left, right):
    p.box(19, t - 1, 442, 252, EDGE); p.box(20, t, 440, 250, (12, 10, 18)); p.box(20, t, 440, 19, (24, 16, 32)); p.box(20, t + 19, 440, 1, GOLD)
    p.center(tr('title'), 240, t + 6, GOLD)
    p.text(left, 28, t + 27, DIM); p.text(right, 452 - p.wide(right), t + 27, GOLD)


def stars(p, danger, x, y):
    for i in range(5): p.text('★' if i < danger else '☆', x + i * 9, y, GOLD if i < danger else OFF)


def board(p, t):
    """Cuatro carteles, para un Cazarrecompensas de grado II y dos estrellas: lo que paga cada uno sale de Bounties.worth con la configuración de serie."""
    frame(p, t, tr('yours', 'II'), tr('caught', 7))
    for i, (danger, face, jenny) in enumerate(((1, 2, 3000), (3, 7, 5200), (4, 9, 6400), (5, 12, 8000))):
        x = 28 + i * 108
        p.sheet(x, t + 40, 100, face, jenny, (142, 138, 134) if danger > 4 else None)
        if i == 1: p.outline(x - 2, t + 38, 104, 154, GOLD)
    y = t + 194
    p.box(28, y, 424, 50, (42, 36, 64)); p.box(28, y, 2, 50, GOLD)
    name = tr('name.7')
    p.text(name, 37, y + 5, GOLD); stars(p, 3, 43 + p.wide(name), y + 5)
    p.lines(tr('crime.7'), 37, y + 16, 280, 2, TEXT)
    p.text(tr('reward.more', 5200, 572, 4), 37, y + 38, DIM)
    p.button(tr('take'), 324, y + 16, 124, 18)


def case(p, t):
    """Uno ya cogido, con dos de las tres pistas."""
    frame(p, t, tr('yours', 'II'), tr('caught', 7))
    y = t + 40
    p.sheet(28, y, 132, 7, 5200)
    cx, w, name = 172, 280, tr('name.7')
    p.text(name, cx, y, GOLD); stars(p, 3, cx + w - 45, y)
    ty = p.lines(tr('crime.7'), cx, y + 11, w, 2, DIM) + 4
    cloth, x, k = texture('gui/bounty/outfit_gabardina.png'), cx + 20, 2
    for dx, dy, u, v, pw, ph, ou, ov in ((-4, 8, 20, 20, 8, 12, 20, 36), (-8, 8, 44, 20, 4, 12, 44, 36), (4, 8, 44, 20, 4, 12, 44, 36), (-4, 20, 4, 20, 4, 12, 4, 36), (0, 20, 4, 20, 4, 12, 4, 36)):
        for a, b in ((u, v), (ou, ov)): p.put(cloth.crop((a, b, a + pw, b + ph)), x + dx * k, ty + 2 + dy * k, pw * k, ph * k, None, False)
    p.put(texture('gui/bounty/face_7.png').crop((50, 2, 145, 97)), x - 4 * k, ty + 2, 8 * k, 8 * k)
    p.put(cloth.crop((40, 8, 48, 16)), x - 4 * k, ty + 2, 8 * k, 8 * k, None, False)
    for clue, what in (('outfit', tr('outfit.gabardina')), ('trinket', tr('trinket.reloj')), ('aura', None)):
        p.box(cx + 46, ty, w - 46, 21, (42, 36, 64) if what else (26, 22, 34)); p.box(cx + 46, ty, 2, 21, GOOD if what else OFF)
        p.text(tr('clue.' + clue), cx + 53, ty + 2, GOLD if what else OFF)
        p.text(what or tr('clue.%s.how' % clue), cx + 53, ty + 11, TEXT if what else DIM)
        ty += 23
    ty += 3
    p.text(tr('now'), cx, ty, GOLD)
    ty = p.lines(tr('next.fire'), cx, ty + 11, w, 4, TEXT) + 3
    p.lines(tr('pays', 5200, 572, 2080, 229), cx, ty, w, 2, DIM)
    p.button(tr('point'), cx, t + 222, 137, 18); p.button(tr('drop'), cx + 143, t + 222, 137, 18)


def screen():
    p = Pen(480, 530)
    board(p, 10); case(p, 270)
    return p.im.convert('RGB')


if __name__ == '__main__':
    for name, im in (('carteles', posters()), ('carteles-pantalla', screen())):
        path = 'docs/img/%s.jpg' % name
        im.save(path, quality=86, optimize=True)
        print('%s: %dx%d, %d KB' % ((path,) + im.size + (os.path.getsize(path) // 1024,)))
