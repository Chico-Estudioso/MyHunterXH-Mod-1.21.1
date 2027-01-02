#!/usr/bin/env python3
"""La gente de La Caldera (cuatro skins de 64x64) y el bloque de la Prensa. Desde la raíz del repositorio:

    python3 art_templates/caldera/generar.py             # escribe texturas, modelo y estados
    python3 art_templates/caldera/generar.py lamina.png  # y además un dibujo de todo

Las skins llevan el reparto del modelo nen_npc: los dos brazos comparten dibujo, y las dos piernas también. El frente de la Prensa es el norte.
Se pueden repintar a mano: este script solo hay que pasarlo si se quiere volver a empezar.
"""
import glob, importlib.util, json, os, random, sys
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location('mesas', os.path.join(HERE, '..', 'race_tables', 'generar.py'))
mesas = importlib.util.module_from_spec(spec)
spec.loader.exec_module(mesas)
Tile, box, ramp, uv = mesas.Tile, mesas.box, mesas.ramp, mesas.uv
ASSETS = 'src/main/resources/assets/myhunterxh/'


# ── La gente ──────────────────────────────────────────────────────────────────

def part(x, y, w, h, d):
    """Las seis caras de una caja, con el reparto de siempre: (x, y, ancho, alto)."""
    return dict(r=(x, y + d, d, h), f=(x + d, y + d, w, h), l=(x + d + w, y + d, d, h), b=(x + 2 * d + w, y + d, w, h), t=(x + d, y, w, d), d=(x + d + w, y, w, d))


HEAD, HAT = part(0, 0, 8, 8, 8), part(32, 0, 8, 8, 8)
BODY, COAT = part(16, 16, 8, 12, 4), part(16, 32, 8, 12, 4)
ARM, SLEEVE = part(40, 16, 4, 12, 4), part(40, 32, 4, 12, 4)
LEG, SKIRT = part(0, 16, 4, 12, 4), part(0, 32, 4, 12, 4)
SIDES = 'rflb'
BRASS, COPPER = ramp('5a3d12 7c5518 a37424 c89a3a e6bf5e f8e09a'), ramp('4d2213 6e331d 93482a b8623c d5835a ecab84')
IRON, SOOT = ramp('23262d 343943 4a505c 646c79 838c99 a9b1bc'), ramp('17161a 222126 2f2e34 3f3e45 52515a 6a6973')


class Skin:
    def __init__(self, name):
        self.name, self.im, self.dice = name, Image.new('RGBA', (64, 64), (0, 0, 0, 0)), random.Random(name)

    def dot(self, face, x, y, c):
        fx, fy, w, h = face
        if 0 <= x < w and 0 <= y < h: self.im.putpixel((fx + x, fy + y), tuple(c) + (255,))

    def fill(self, face, pal, x0=0, y0=0, x1=99, y1=99, low=1, high=3):
        """Una tela o una chapa: más clara arriba que abajo, con algo de grano."""
        w, h = face[2:]
        for y in range(y0, min(h, y1)):
            for x in range(x0, min(w, x1)):
                k = high - (high - low) * y / max(1, h - 1) + self.dice.uniform(-.6, .6) - (.5 if x in (0, w - 1) else 0)
                self.dot(face, x, y, pal[max(0, min(len(pal) - 1, round(k)))])

    def wrap(self, box_, pal, y0=0, y1=99, low=1, high=3, caps='td'):
        for s in SIDES: self.fill(box_[s], pal, 0, y0, 99, y1, low, high)
        for s in caps: self.fill(box_[s], pal, low=low, high=high)

    def face(self, skin, eye, brow, mouth, y=4):
        f = HEAD['f']
        for x in (1, 5): self.dot(f, x, y, (238, 236, 230)); self.dot(f, x + 1, y, eye)
        for x in (1, 2, 5, 6): self.dot(f, x, y - 1, brow)
        for x in (3, 4): self.dot(f, x, y + 1, skin[1]); self.dot(f, x, y + 2, mouth)

    def hair(self, pal, front=2, side=5, back=8):
        self.fill(HEAD['t'], pal); self.fill(HEAD['f'], pal, y1=front)
        self.fill(HEAD['b'], pal, y1=back)
        for s in 'rl': self.fill(HEAD[s], pal, y1=front + 1); self.fill(HEAD[s], pal, 0 if s == 'r' else 3, 0, 5 if s == 'r' else 8, side)

    def save(self):
        """Si el autor ha dado la suya, manda esa: está en art_templates/modelos/pieles/skins, o la pone art_templates/personajes/en-el-juego.json, se llame como se llame su archivo."""
        arte, suya = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'), os.path.basename(self.name) + '.png'
        if glob.glob(os.path.join(arte, 'modelos/pieles/skins', suya)) or glob.glob(os.path.join(arte, 'personajes/skins/*', suya)): return
        if self.name in json.load(open(os.path.join(arte, 'personajes/en-el-juego.json'), encoding='utf8')).values(): return
        self.im.save(ASSETS + 'textures/entity/' + self.name + '.png')


def cog(s, face, x, y, on, off):
    """El sello de la fábrica, en pequeño: la rueda dentada. Encima del portón se ve entero, con una mano abierta dentro."""
    for j, row in enumerate(['.#.#.', '#####', '.#o#.', '#####', '.#.#.']):
        for i, ch in enumerate(row):
            if ch != '.': s.dot(face, x + i, y + j, on if ch == '#' else off)


def obrero():
    s = Skin('caldera_obrero')
    skin, shirt, apron = ramp('8a5a3e a06c4b b87f5a cb946c dba882 e8bd9a'), ramp('4a2a22 63392c 7f4a37 995d45 b27658 c99272'), ramp('33251a 4a3524 624731 7c5b3f 957150 ad8a66')
    s.wrap(HEAD, skin, low=2, high=3)
    s.hair(ramp('1d1512 2b1f19 3a2a21 4a372b 5c4637 6f5645'), 1, 4, 7)
    s.face(skin, (62, 88, 74), (43, 31, 25), (122, 66, 52))
    for x in range(1, 7): s.dot(HEAD['f'], x, 7, (74, 55, 43))               # barba de unos días
    s.dot(HEAD['f'], 6, 5, SOOT[4]); s.dot(HEAD['f'], 5, 6, SOOT[4])         # tizne
    # Gorra con visera y las gafas de soldar encima.
    s.wrap(HAT, ramp('26303a 32404d 40515f 506474 627889 768d9e'), 0, 2, 2, 3, 't')
    for s_ in SIDES: s.fill(HAT[s_], BRASS, 0, 2, 99, 3, 2, 3)
    for x in (1, 2, 5, 6): s.dot(HAT['f'], x, 1, BRASS[3]); s.dot(HAT['f'], x, 2, (92, 200, 214))
    s.wrap(BODY, shirt)
    s.fill(BODY['f'], apron, 1, 2, 7, 12); s.dot(BODY['f'], 1, 1, apron[2]); s.dot(BODY['f'], 6, 1, apron[2]); s.dot(BODY['f'], 1, 0, apron[2]); s.dot(BODY['f'], 6, 0, apron[2])
    s.fill(BODY['b'], apron, 0, 7, 8, 8)
    for f in 'rfl': s.fill(BODY[f], apron, 0, 7, 99, 8, 0, 1)
    s.dot(BODY['f'], 3, 7, BRASS[4]); s.dot(BODY['f'], 4, 7, BRASS[3])
    s.fill(BODY['f'], apron, 2, 9, 6, 11, 0, 1)
    s.wrap(ARM, shirt, 0, 6); s.wrap(ARM, skin, 6, 8, 2, 3, ''); s.wrap(ARM, apron, 8, 12, 1, 3, 'd')
    s.wrap(LEG, ramp('20242c 2c323c 3a414d 495160 596274 6b7588'), 0, 8); s.wrap(LEG, SOOT, 8, 12, 1, 3, 'd')
    s.fill(SKIRT['f'], apron, 0, 0, 4, 5, 1, 2)
    s.save(); return s


def vecina():
    s = Skin('caldera_vecina')
    skin, wool, scarf = ramp('9c6b52 b27f63 c69377 d7a88c e5bca2 f0d0ba'), ramp('1f3b3c 2a4e4f 376364 467a79 589190 70a8a6'), ramp('6e1f16 8d2b1d ad3c27 c95336 de7050 ee967a')
    s.wrap(HEAD, skin, low=2, high=4)
    hair = ramp('4a2512 66341a 834725 9f5c33 b97445 cf8f60')
    s.hair(hair, 2, 7, 8)
    s.dot(HEAD['f'], 0, 2, hair[2]); s.dot(HEAD['f'], 7, 2, hair[2]); s.dot(HEAD['f'], 0, 3, hair[1]); s.dot(HEAD['f'], 7, 3, hair[1]); s.dot(HEAD['f'], 5, 2, hair[3])
    s.face(skin, (74, 58, 36), hair[1], (160, 82, 70))
    # Moño y bufanda.
    s.fill(HAT['b'], hair, 2, 1, 6, 5, 1, 4)
    s.wrap(COAT, scarf, 0, 2, 2, 4, 't'); s.fill(COAT['f'], scarf, 5, 2, 7, 7, 1, 3)
    s.wrap(BODY, wool); s.fill(BODY['f'], ramp('8d8672 a49c86 bab29b cdc6b1 ddd7c5 ebe7da'), 2, 1, 6, 8, 2, 4)
    for y in (3, 5): s.dot(BODY['f'], 3, y, BRASS[3])
    for f in SIDES: s.fill(BODY[f], ramp('33251a 4a3524 624731 7c5b3f'), 0, 8, 99, 9, 1, 2)
    s.dot(BODY['f'], 4, 8, BRASS[4])
    s.wrap(ARM, wool, 0, 10); s.wrap(ARM, skin, 10, 12, 2, 4, 'd'); s.wrap(ARM, scarf, 9, 10, 2, 3, '')
    s.wrap(LEG, ramp('33251a 4a3524 624731 7c5b3f 957150'), 0, 12, 0, 2)
    s.wrap(SKIRT, wool, 0, 7, 0, 2, '')
    for f in SIDES: s.fill(SKIRT[f], ramp('8d8672 a49c86 bab29b'), 0, 6, 99, 7, 1, 2)
    s.save(); return s


def remendada():
    s = Skin('caldera_remendada')
    skin, coat = ramp('5c3b2a 704a35 855b42 9a6d50 ae8162 c29878'), ramp('4b3a52 5f4a67 745c7e 8b7196 a288ad ba a3'.replace(' ba a3', ' baa3c4'))
    s.wrap(HEAD, skin, low=2, high=4)
    hair = ramp('15131a 201d27 2d2936 3b3646 4b4558 5d566c')
    s.hair(hair, 2, 4, 6)
    s.face(skin, (40, 34, 30), hair[1], (120, 66, 56))
    # Una placa en la sien, de cuando le reventaron los nodos.
    s.fill(HEAD['l'], BRASS, 1, 3, 4, 6, 2, 4); s.dot(HEAD['l'], 2, 4, (120, 230, 240)); s.dot(HEAD['f'], 7, 4, BRASS[3])
    s.wrap(BODY, coat); s.fill(BODY['f'], ramp('c0b8a4 d2cbb8 e2dccb eeeade'), 3, 0, 5, 7, 1, 3)
    for y in range(8): s.dot(BODY['f'], 2, y, coat[0]); s.dot(BODY['f'], 5, y, coat[0])
    for f in SIDES: s.fill(BODY[f], IRON, 0, 8, 99, 9, 1, 2)
    s.dot(BODY['f'], 3, 8, BRASS[4]); s.dot(BODY['f'], 4, 8, BRASS[3])
    # Los brazos nuevos: manga corta y, desde el codo, metal.
    s.wrap(ARM, coat, 0, 4); s.wrap(ARM, IRON, 4, 12, 2, 4, 'd'); s.wrap(ARM, BRASS, 4, 5, 3, 4, ''); s.wrap(ARM, BRASS, 8, 9, 3, 4, '')
    for f in SIDES: s.dot(ARM[f], 1, 6, (120, 230, 240)); s.dot(ARM[f], 2, 6, (70, 170, 196)); s.dot(ARM[f], 1, 10, IRON[0]); s.dot(ARM[f], 3, 10, IRON[0])
    s.wrap(LEG, ramp('2a2730 38343f 48434f 595362 6b6475'), 0, 9, 1, 3); s.wrap(LEG, SOOT, 9, 12, 1, 3, 'd')
    s.wrap(SKIRT, coat, 0, 4, 0, 2, '')
    s.save(); return s


def automata():
    s = Skin('caldera_automata')
    s.wrap(HEAD, BRASS, low=2, high=4)
    f = HEAD['f']
    for x in range(8): s.dot(f, x, 6, BRASS[1])
    for x in range(1, 7): s.dot(f, x, 7, BRASS[0] if x % 2 else BRASS[3])   # la rejilla de la boca
    s.fill(f, SOOT, 0, 3, 8, 6, 0, 1)
    for x in (1, 5): s.dot(f, x, 4, (255, 206, 110)); s.dot(f, x + 1, 4, (255, 244, 200))
    for face in 'rl':
        for x, y in ((3, 3), (4, 3), (3, 4), (4, 4)): s.dot(HEAD[face], x, y, COPPER[3])
        s.dot(HEAD[face], 3, 3, COPPER[5])
    for x in range(8): s.dot(HEAD['t'], x, 3, COPPER[2]); s.dot(HEAD['t'], x, 4, COPPER[4]); s.dot(HEAD['b'], 3 if x < 4 else 4, x, COPPER[2])
    # El pecho: verdín de años, una costura soldada de cuando lo arreglaron y el sello.
    s.wrap(BODY, COPPER, low=1, high=4)
    for k in range(16): s.dot(BODY[SIDES[k % 4]], s.dice.randrange(8), 6 + s.dice.randrange(6), (84, 150, 128))
    s.fill(BODY['f'], IRON, 1, 1, 7, 8, 1, 3)
    cog(s, BODY['f'], 1, 2, BRASS[4], (255, 150, 60))
    for y in range(9, 12): s.dot(BODY['f'], 6 - (y - 9), y, IRON[5]); s.dot(BODY['f'], 5 - (y - 9), y, IRON[4])
    for face in SIDES: s.fill(BODY[face], BRASS, 0, 8, 99, 9, 2, 4)
    s.fill(BODY['b'], IRON, 2, 2, 6, 7, 0, 2); s.dot(BODY['b'], 3, 3, (255, 150, 60)); s.dot(BODY['b'], 4, 3, (255, 190, 90)); s.dot(BODY['b'], 3, 5, (255, 150, 60)); s.dot(BODY['b'], 4, 5, (255, 190, 90))
    s.wrap(ARM, BRASS, 0, 3, 2, 4); s.wrap(ARM, IRON, 3, 5, 0, 1, ''); s.wrap(ARM, COPPER, 5, 10, 1, 4, ''); s.wrap(ARM, IRON, 10, 12, 1, 3, 'd')
    for face in SIDES: s.dot(ARM[face], 1, 1, BRASS[5]); s.dot(ARM[face], 2, 7, COPPER[5]); s.dot(ARM[face], 1, 11, IRON[0]); s.dot(ARM[face], 3, 11, IRON[0])
    s.wrap(LEG, IRON, 0, 2, 0, 1); s.wrap(LEG, COPPER, 2, 8, 1, 4, ''); s.wrap(LEG, BRASS, 8, 9, 3, 4, ''); s.wrap(LEG, IRON, 9, 12, 1, 3, 'd')
    for face in SIDES: s.dot(LEG[face], 1, 4, COPPER[5]); s.dot(LEG[face], 2, 6, COPPER[1])
    # Un mandil corto: también él trabaja.
    s.fill(COAT['f'], ramp('33251a 4a3524 624731 7c5b3f'), 1, 9, 7, 12, 1, 2); s.fill(SKIRT['f'], ramp('33251a 4a3524 624731 7c5b3f'), 0, 0, 4, 3, 0, 2)
    s.save(); return s


# ── La Prensa ─────────────────────────────────────────────────────────────────

def tiles():
    Tile('iron').grain(IRON, 1, 3, points=16); Tile('dark').grain(SOOT, 1, 3); Tile('brass').grain(BRASS, 2, 4); Tile('copper').grain(COPPER, 2, 4)
    t = Tile('ember')
    t.grain(ramp('b63a10 dd5a16 f5822a ffab48 ffd27a fff0b8'), 1, 4, .7, 22)
    # La bandeja: tres huecos en los que cabe una pieza y, en medio, por donde sale la buena.
    t = Tile('tray')
    t.grain(IRON, 2, 4)
    for i in range(16):
        for a, b in ((i, 0), (i, 15), (0, i), (15, i)): t.set(a, b, IRON[1])
    for x, y in ((3, 10), (11, 10), (7, 3)):
        t.rect(x - 1, y - 1, x + 3, y + 3, BRASS[2]); t.rect(x, y, x + 2, y + 2, SOOT[0]); t.set(x - 1, y - 1, BRASS[4])
    t.rect(6, 7, 10, 10, (245, 130, 42)); t.rect(7, 8, 9, 9, (255, 226, 150))
    for x, y in ((5, 10), (10, 10), (7, 6), (8, 6)): t.set(x, y, (182, 58, 16))
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)): t.set(x, y, BRASS[5])
    # El sello de la fábrica, como encima del portón: una rueda dentada con una mano abierta dentro.
    t = Tile('seal')
    t.grain(SOOT, 0, 1)
    for x in range(16):
        for y in range(16):
            dx, dy = abs(x - 7.5), abs(y - 7.5)
            far = (dx * dx + dy * dy) ** .5
            tooth = min(dx, dy) < 1.6 or abs(dx - dy) < 1.2
            if 5.4 <= far <= 6.7 or 6.7 < far <= 8.1 and tooth: t.set(x, y, BRASS[4 if x + y < 14 else 3 if x + y < 20 else 2])
    for j, row in enumerate(['...o...', '.o.o.o.', '.o.o.o.', '.ooooo.', 'oooooo.', '.ooooo.', '..ooo..', '..ooo..']):
        for i, ch in enumerate(row):
            if ch == 'o': t.set(5 + i, 4 + j, (255, 214, 130) if j < 3 or i < 3 else (245, 150, 52))


def press():
    return [
        box((0, 0, 0), (16, 2, 16), 'dark'), box((1, 2, 1), (15, 7, 15), 'iron'), box((5, 1.5, 0), (11, 7.5, 1), 'brass', north='seal', full=('north',)),
        box((2, 3, .9), (3.4, 6, 15.1), 'brass', up=None, down=None), box((12.6, 3, .9), (14, 6, 15.1), 'brass', up=None, down=None),
        box((0, 7, 0), (16, 9, 16), 'iron', up='tray'), box((.8, 4, 4), (15.2, 5.4, 12), 'ember', north=None, south=None, up=None, down=None, lit=True),
        box((15, 3, 6), (16, 6.5, 10), 'copper'), box((0, 3, 6), (1, 6.5, 10), 'copper')]


def write_press(elements):
    used = sorted({t for e in elements for t in e['tex'].values()})
    os.makedirs(ASSETS + 'textures/block/caldera_press', exist_ok=True)
    for t in used: mesas.TILES[t].image().save(ASSETS + 'textures/block/caldera_press/' + t + '.png')
    rows = []
    for e in elements:
        p = {'from': list(e['a']), 'to': list(e['b'])}
        if e['lit']: p['neoforge_data'] = {'block_light': 15, 'sky_light': 15}
        p['faces'] = {f: {'uv': [round(v, 3) for v in uv(e, f)], 'texture': '#' + t} for f, t in e['tex'].items()}
        rows.append('    ' + json.dumps(p))
    head = json.dumps({'parent': 'minecraft:block/block', 'textures': {'particle': 'myhunterxh:block/caldera_press/iron', **{t: 'myhunterxh:block/caldera_press/' + t for t in used}}}, indent=2)[:-2]
    with open(ASSETS + 'models/block/caldera_press.json', 'w') as f: f.write(head + ',\n  "elements": [\n' + ',\n'.join(rows) + '\n  ]\n}\n')
    with open(ASSETS + 'models/item/caldera_press.json', 'w') as f: f.write('{\n  "parent": "myhunterxh:block/caldera_press"\n}\n')
    states = {'facing=' + d: {'model': 'myhunterxh:block/caldera_press', **({'y': y} if y else {})} for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}
    with open(ASSETS + 'blockstates/caldera_press.json', 'w') as f: f.write(json.dumps({'variants': states}, indent=2) + '\n')


# ── La lámina ─────────────────────────────────────────────────────────────────

def standing(s, back=False, k=9):
    """De frente (o de espaldas), con su segunda capa."""
    out, f = Image.new('RGBA', (16 * k, 32 * k), (0, 0, 0, 0)), 'b' if back else 'f'
    for low, over, spots in ((HEAD, HAT, [(4, 0)]), (BODY, COAT, [(4, 8)]), (ARM, SLEEVE, [(0, 8), (12, 8)]), (LEG, SKIRT, [(4, 20), (8, 20)])):
        for layer in (low, over):
            x, y, w, h = layer[f]
            piece = s.im.crop((x, y, x + w, y + h)).resize((w * k, h * k), 0)
            for px, py in spots: out.paste(piece, (px * k, py * k), piece)
    return out


if __name__ == '__main__':
    people = [obrero(), vecina(), remendada(), automata()]
    mesas.TILES.clear()
    tiles()
    model = press()
    write_press(model)
    if len(sys.argv) > 1:
        sheet = Image.new('RGB', (4 * 290 + 400, 340), (30, 30, 44))
        for i, s in enumerate(people):
            for j in (0, 1):
                im = standing(s, j == 1, 8)
                sheet.paste(im, (12 + i * 290 + j * 140, 40), im)
        sheet.paste(mesas.draw(model, 330, 13), (4 * 290 + 30, 5))
        sheet.save(sys.argv[1])
