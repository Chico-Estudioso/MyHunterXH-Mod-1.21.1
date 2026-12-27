#!/usr/bin/env python3
"""Las seis mesas de las razas: sus texturas de 16x16, sus modelos y lo que las coloca mirando a quien las pone. Desde la raíz del repositorio:

    python3 art_templates/race_tables/generar.py             # escribe texturas, modelos y estados
    python3 art_templates/race_tables/generar.py lamina.png  # y además un dibujo de las seis

El frente es el norte (z = 0). Los modelos se pueden seguir en Blockbench: son JSON normales de Minecraft.
"""
import json, math, os, random, sys
import numpy as np
from PIL import Image

ASSETS = 'src/main/resources/assets/myhunterxh/'
N = 16
TILES = {}


def ramp(text): return [tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) for h in text.split()]


OAK, DARK = ramp('3a2613 4f351b 654625 7b5730 8f683b a37b49'), ramp('1f140c 2b1c11 382517 46301e 543b26 68492f')
STEEL, SLATE = ramp('2c2f38 3d414c 525763 6b717e 878e9b a9b0bb'), ramp('17151c 221f29 2e2a37 3b3646 4a4457 5d566d')
TEAL, WATER = ramp('163f4a 1f5661 2b6f78 3a8a8f 55a6a5 7dc4bd'), ramp('173f86 1f55a8 2a72c4 3f92da 6cb8ec b6e4fb')
BLOOD, GOLD = ramp('3a0410 5a0818 7e0c20 a5122a c81f38 f05a6c'), ramp('6b4510 96661a c08a26 e0ad3a f6d063 fff0a8')
CLOTH, BONE = ramp('8f897b aaa492 c2bca9 d6d0be e6e1d2 f4f0e4'), ramp('8a7a5c a89876 c4b592 d8caa8 e8dcc0 f6eedb')
LEATHER, FUR = ramp('3f2413 563219 6e4222 87542e a0683c b98050'), ramp('3a2f28 4b3d34 5f4e42 756152 8c7664 a48d79')


class Tile:
    def __init__(self, name):
        self.px, self.rng = [[(0, 0, 0)] * N for _ in range(N)], random.Random(name)
        TILES[name] = self

    def set(self, x, y, c):
        if 0 <= x < N and 0 <= y < N: self.px[y][x] = c

    def rect(self, x0, y0, x1, y1, c):
        for y in range(y0, y1):
            for x in range(x0, x1): self.set(x, y, c)

    def grain(self, pal, low=1, high=4, tall=1.0, points=26):
        spots = [(self.rng.uniform(0, N), self.rng.uniform(0, N), self.rng.uniform(low - .3, high + .3)) for _ in range(points)]
        for y in range(N):
            for x in range(N):
                def far(s):
                    dx, dy = abs(x + .5 - s[0]), abs(y + .5 - s[1])
                    return min(dx, N - dx) ** 2 + (min(dy, N - dy) / tall) ** 2
                tone = min(spots, key=far)[2] + self.rng.uniform(-.5, .5)
                self.set(x, y, pal[max(low, min(high, round(tone)))])

    def planks(self, pal):
        for n in range(4):
            base = self.rng.choice((2, 3, 2))
            for x in range(N):
                for r in range(4): self.set(x, n * 4 + r, pal[0] if r == 3 else pal[min(5, base + (r == 0) + self.rng.choice((0, 0, 0, -1, 1)) * (r != 0))])
            for r in range(3): self.set((5 + n * 7) % N, n * 4 + r, pal[1])

    def art(self, rows, key, x0=0, y0=0):
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch in key: self.set(x0 + x, y0 + y, key[ch])

    def image(self):
        im = Image.new('RGB', (N, N))
        for y in range(N):
            for x in range(N): im.putpixel((x, y), self.px[y][x])
        return im


def tiles():
    for name, pal in (('oak', OAK), ('dark', DARK)): Tile(name).planks(pal)
    Tile('steel').grain(STEEL, 2, 4, points=14); Tile('slate').grain(SLATE, 1, 4); Tile('bone').grain(BONE, 3, 5, 2)
    Tile('leather').grain(LEATHER, 2, 4); Tile('fur').grain(FUR, 1, 5, 3, 60); Tile('gold').grain(GOLD, 2, 4)
    t = Tile('wax')
    t.grain(CLOTH, 4, 5)
    t.rect(0, 0, N, 3, GOLD[5])
    t = Tile('lamp')
    t.grain(ramp('5ed8ee 7fe8f8 a8f4ff d8fcff ffffff ffffff'), 0, 4)
    # Agua y sangre: mansas, con un brillo.
    for name, pal in (('water', WATER), ('blood', BLOOD)):
        t = Tile(name)
        t.grain(pal, 1, 3, .6, 18)
        for x, y, n in ((4, 4, 4), (9, 6, 3), (5, 10, 5), (11, 12, 2)):
            for i in range(n): t.set(x + i, y, pal[4])
            t.set(x + 1, y - 1, pal[5])
    # Ladrillo de prismarina, con su junta.
    t = Tile('reef')
    t.grain(TEAL, 1, 4)
    for y in range(N):
        for x in range(N):
            if y % 5 == 4 or (x + (y // 5) * 4) % 8 == 7: t.set(x, y, TEAL[0])
    for x, y in ((2, 1), (10, 6), (5, 11), (13, 12)): t.set(x, y, TEAL[5])
    # El mantel de operar, con los instrumentos en fila y una correa.
    t = Tile('graft_top')
    t.grain(CLOTH, 3, 5)
    for i in range(N): t.set(i, 0, CLOTH[1]); t.set(i, 15, CLOTH[1]); t.set(0, i, CLOTH[2]); t.set(15, i, CLOTH[2])
    for x, tip, tail in ((3, 'v', 4), (5, 'o', 5), (7, '-', 4), (9, 'v', 6)):
        t.rect(x, 4, x + 1, 4 + tail, STEEL[4]); t.set(x, 3, STEEL[5]); t.rect(x, 4 + tail, x + 1, 6 + tail, OAK[2])
    t.set(5, 2, STEEL[5]); t.set(4, 3, STEEL[4]); t.set(6, 3, STEEL[4])
    t.rect(0, 12, N, 14, LEATHER[3]); t.rect(0, 13, N, 14, LEATHER[1]); t.rect(7, 12, 9, 14, GOLD[4])
    # El tarro donde guarda un ojo de rapaz.
    t = Tile('jar')
    t.grain(ramp('5f9a8c 74ae9f 8bc2b2 a5d4c6 c0e5da def6ef'), 2, 4)
    t.rect(0, 0, N, 5, OAK[3]); t.rect(5, 7, 11, 12, BONE[5]); t.rect(6, 8, 10, 11, GOLD[3]); t.rect(7, 8, 9, 11, SLATE[0])
    # El frente del altar: dos colmillos y una gota.
    t = Tile('altar')
    t.grain(SLATE, 1, 4)
    for i in range(N): t.set(i, 0, SLATE[5]); t.set(i, 15, SLATE[0]); t.set(0, i, SLATE[4]); t.set(15, i, SLATE[0])
    t.art(['##....##', '##....##', '##.oo.##', '.#.oo.#.', '.#oooo#.', '...oo...'], {'#': GOLD[4], 'o': BLOOD[4]}, 4, 5)
    # Los planos y las herramientas del banco de montaje.
    t = Tile('blueprint')
    t.grain(STEEL, 2, 4)
    t.rect(1, 2, 12, 13, (32, 74, 130)); line, pale = (150, 200, 240), (86, 136, 194)
    for i in range(2, 12, 2): t.rect(1, i + 1, 12, i + 2, (38, 84, 144))
    t.art(['..###..', '.#...#.', '#..#..#', '#.###.#', '#..#..#', '.#...#.', '..###..'], {'#': line}, 2, 4)
    t.rect(9, 5, 10, 11, pale); t.rect(9, 5, 12, 6, pale)
    t.rect(13, 3, 14, 9, STEEL[5]); t.rect(13, 9, 14, 13, (196, 60, 44)); t.set(12, 3, STEEL[5]); t.set(14, 3, STEEL[5])
    t = Tile('drawers')
    t.grain(STEEL, 2, 3)
    for y in (0, 5, 10):
        t.rect(1, y + 1, 15, y + 5, STEEL[3]); t.rect(1, y + 1, 15, y + 2, STEEL[5]); t.rect(1, y + 4, 15, y + 5, STEEL[1])
        t.rect(6, y + 2, 10, y + 3, STEEL[0]); t.set(13, y + 2, (90, 240, 255) if y == 0 else STEEL[1])
    t.rect(0, 15, N, N, (236, 186, 40))
    for x in range(0, N, 4): t.rect(x, 15, x + 2, N, (28, 24, 28))
    # La cara tallada del tótem.
    t = Tile('totem')
    t.grain(DARK, 2, 5, 4)
    t.art(['oo........oo', '.oo......oo.', '..oo....oo..', '.##oo..oo##.', '.#YY....YY#.', '..##....##..'], {'o': OAK[5], '#': DARK[0], 'Y': GOLD[4]}, 2, 1)
    t.art(['#..........#', '##w#w##w#w##', '.#w######w#.', '..########..'], {'#': DARK[0], 'w': BONE[5]}, 2, 9)
    t = Tile('carved')
    t.grain(DARK, 2, 5, 4)
    for y in (3, 9, 14): t.rect(0, y, N, y + 1, DARK[0]); t.rect(0, y + 1, N, y + 2, OAK[4])
    for x in range(1, N, 4): t.rect(x, 5, x + 1, 8, (178, 44, 36)); t.set(x + 1, 6, (178, 44, 36)); t.set(x + 1, 11, OAK[5]); t.set(x, 12, OAK[5])
    # El tronco del tajo: corteza y, arriba, los cortes de tanto usarlo.
    t = Tile('bark')
    t.grain(OAK, 1, 3, 5, 34)
    for x, y, n in ((2, 1, 8), (6, 6, 9), (10, 2, 7), (14, 8, 7)): t.rect(x, y, x + 1, y + n, OAK[0])
    t = Tile('stump')
    for y in range(N):
        for x in range(N):
            d = max(abs(x - 7.5), abs(y - 7.5)) * .5 + math.hypot(x - 7.5, y - 7.5) * .55
            t.set(x, y, OAK[1] if max(abs(x - 7.5), abs(y - 7.5)) > 7 else BONE[1] if int(d) % 2 else BONE[2])
    for x, y, n in ((3, 4, 5), (8, 3, 4), (4, 9, 6), (9, 11, 4)):
        for i in range(n): t.set(x + i, y + i // 2, OAK[1]); t.set(x + i, y + i // 2 + 1, BONE[4])


# ── Los modelos ───────────────────────────────────────────────────────────────

FACES = ('north', 'south', 'east', 'west', 'up', 'down')


def box(a, b, tex, turn=None, lit=False, full=(), **faces):
    """Una caja con esa textura en todas las caras, menos en las que se diga otra. {full}: caras donde la textura entra entera."""
    return dict(a=a, b=b, tex={f: faces.get(f, tex) for f in FACES if faces.get(f, tex)}, turn=turn, lit=lit, full=full)


def legs(x0, x1, y, tex, w=2):
    return [box((x, 0, z), (x + w, y, z + w), tex) for x in (x0, x1 - w) for z in (x0, x1 - w)]


def models():
    return {
        'humana': legs(1, 15, 9, 'oak') + [
            box((2, 3, 2), (14, 4, 14), 'oak'), box((3, 4, 4), (8, 7, 10), 'dark'), box((9, 4, 5), (13, 6, 11), 'leather'),
            box((0, 9, 0), (16, 11, 16), 'oak'), box((1, 11, 1), (15, 11.4, 15), 'cloth_side', up='graft_top', down=None),
            box((0, 8, 12), (16, 11.6, 14), 'leather'),
            box((11, 11.4, 8), (14, 15, 11), 'jar', full=('north', 'south', 'east', 'west')), box((2, 11.4, 9), (4, 13, 11), 'bone'), box((5, 11.4, 9), (8, 12.2, 11), 'steel')],
        'vampiro': [
            box((1, 0, 1), (15, 3, 15), 'slate'), box((3, 3, 3), (13, 9, 13), 'altar', full=('north', 'south', 'east', 'west')), box((1, 9, 1), (15, 12, 15), 'slate'),
            box((2, 9.6, .8), (14, 10.4, 15.2), 'gold'), box((.8, 9.6, 2), (15.2, 10.4, 14), 'gold'),
            box((2, 12, 2), (14, 14, 4), 'slate'), box((2, 12, 12), (14, 14, 14), 'slate'), box((2, 12, 4), (4, 14, 12), 'slate'), box((12, 12, 4), (14, 14, 12), 'slate'),
            box((4, 12, 4), (12, 13.2, 12), 'blood', lit=True)] + [
            box((x, 12, z), (x + 1.6, h, z + 1.6), 'wax', full=('north', 'south', 'east', 'west')) for x, z, h in ((1, 1, 15.6), (13.4, 1, 14.8), (1, 13.4, 14.6), (13.4, 13.4, 16))],
        'automata': legs(0, 16, 11, 'steel', 3) + [
            box((2, 1, 2), (14, 11, 14), 'drawers', full=('north', 'south', 'east', 'west')), box((0, 11, 0), (16, 13, 16), 'steel', up='blueprint'),
            box((11, 13, 11), (15, 13.6, 15), 'dark_steel'), box((12.4, 13, 12.4), (13.6, 16, 13.6), 'steel'), box((7, 15, 11.5), (13.6, 16, 14.5), 'dark_steel', down='lamp', lit=True),
            box((1, 13, 1), (4, 13.8, 4), 'dark_steel'), box((1, 13.8, 1), (4, 15, 2), 'steel'), box((1, 13.8, 3), (4, 15, 4), 'steel'), box((2, 14, 0), (3, 14.6, 1), 'gold')],
        'agua': [
            box((2, 0, 2), (14, 2, 14), 'reef'), box((4, 2, 4), (12, 8, 12), 'reef'), box((1, 8, 1), (15, 10, 15), 'reef'),
            box((0, 10, 0), (16, 15, 2), 'reef'), box((0, 10, 14), (16, 15, 16), 'reef'), box((0, 10, 2), (2, 15, 14), 'reef'), box((14, 10, 2), (16, 15, 14), 'reef'),
            box((2, 10, 2), (14, 14, 14), 'water', lit=True)] + [
            box((x, 11.5, -.4), (x + 2, 13.5, 0), 'gold') for x in (3, 7, 11)] + [box((3.4, 3, 3.6), (5, 7, 4), 'gold'), box((11, 3, 3.6), (12.6, 7, 4), 'gold')],
        'lobo': [
            box((1, 0, 1), (15, 2, 15), 'slate'), box((3, 2, 3), (13, 13, 13), 'carved', north='totem', full=('north',)), box((5, 5.4, .6), (11, 8, 3), 'dark'), box((7, 7.2, .3), (9, 8.2, 1.2), 'slate'),
            box((3, 13, 5), (6, 16, 8), 'dark', north='fur'), box((10, 13, 5), (13, 16, 8), 'dark', north='fur'), box((2.6, 2, 9), (13.4, 12.6, 13.6), 'fur', north=None),
            box((2.4, 11, 2.4), (13.6, 12, 13.6), 'leather')] + [box((x, 9.4, 2.3), (x + 1, 11, 3), 'bone') for x in (3.5, 11.5)] + [
            box((5, 5, .8), (5.8, 5.6, 1.8), 'bone'), box((10.2, 5, .8), (11, 5.6, 1.8), 'bone')],
        'canibal': [
            box((1, 0, 1), (15, 11, 15), 'bark', up='stump', down='stump'), box((.7, 2.5, .7), (15.3, 4, 15.3), 'steel', up=None, down=None), box((.7, 8, .7), (15.3, 9, 15.3), 'steel', up=None, down=None),
            box((9.6, 9.6, 3), (10.4, 13, 8.5), 'steel', turn=((10, 11, 6), 'x', -22.5)), box((9.4, 11.6, 8.5), (10.6, 12.8, 13.5), 'dark', turn=((10, 11, 6), 'x', -22.5)),
            box((3, 11, 9), (4.2, 12, 14), 'bone'), box((2.4, 11, 8.4), (4.8, 12.2, 9.4), 'bone'), box((2.4, 11, 13.6), (4.8, 12.2, 14.6), 'bone'),
            box((15, 3, 4), (15.6, 10, 10), 'cloth_side')],
    }


def uv(e, f):
    if f in e['full']: return [0, 0, 16, 16]
    (x0, y0, z0), (x1, y1, z1) = [[min(16, max(0, v)) for v in p] for p in (e['a'], e['b'])]
    return {'up': [x0, z0, x1, z1], 'down': [x0, 16 - z1, x1, 16 - z0], 'north': [16 - x1, 16 - y1, 16 - x0, 16 - y0], 'south': [x0, 16 - y1, x1, 16 - y0],
            'west': [z0, 16 - y1, z1, 16 - y0], 'east': [16 - z1, 16 - y1, 16 - z0, 16 - y0]}[f]


def write(name, elements):
    used = sorted({t for e in elements for t in e['tex'].values()})
    first = elements[0]['tex']['north']
    out = {'parent': 'minecraft:block/block', 'textures': {'particle': 'myhunterxh:block/race_table/' + first, **{t: 'myhunterxh:block/race_table/' + t for t in used}}, 'elements': []}
    for e in elements:
        part = {'from': list(e['a']), 'to': list(e['b'])}
        if e['turn']: part['rotation'] = {'origin': list(e['turn'][0]), 'axis': e['turn'][1], 'angle': e['turn'][2]}
        if e['lit']: part['neoforge_data'] = {'block_light': 15, 'sky_light': 15}
        part['faces'] = {f: {'uv': [round(v, 3) for v in uv(e, f)], 'texture': '#' + t} for f, t in e['tex'].items()}
        out['elements'].append(part)
    rows = ',\n'.join('    ' + json.dumps(e) for e in out.pop('elements'))
    head = json.dumps(out, indent=2)[:-2]
    with open(ASSETS + 'models/block/table_' + name + '.json', 'w') as f: f.write(head + ',\n  "elements": [\n' + rows + '\n  ]\n}\n')
    with open(ASSETS + 'models/item/table_' + name + '.json', 'w') as f: f.write('{\n  "parent": "myhunterxh:block/table_' + name + '"\n}\n')
    states = {'facing=' + d: {'model': 'myhunterxh:block/table_' + name, **({'y': y} if y else {})} for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}
    with open(ASSETS + 'blockstates/table_' + name + '.json', 'w') as f: f.write(json.dumps({'variants': states}, indent=2) + '\n')


# ── La lámina ─────────────────────────────────────────────────────────────────

def draw(elements, size=330, k=12.5):
    """De frente y un poco desde arriba, con su sombra por caras, como en el inventario."""
    im, deep = np.zeros((size, size, 3), np.uint8) + np.array((30, 30, 44), np.uint8), np.full((size, size), -1e9)
    ry, rx = math.radians(215), math.radians(28)
    for e in elements:
        a, b = np.array(e['a'], float), np.array(e['b'], float)
        for f, tex in e['tex'].items():
            if f == 'down': continue
            axis = 'xyz'.index({'north': 'z', 'south': 'z', 'east': 'x', 'west': 'x', 'up': 'y'}[f]); far = f in ('south', 'east', 'up')
            others = [i for i in range(3) if i != axis]
            u, v = [np.linspace(0, 1, max(2, int((b - a)[i] * k * 1.6))) for i in others]
            U, V = np.meshgrid(u, v, indexing='ij')
            p = np.zeros(U.shape + (3,)); p[..., axis] = (b if far else a)[axis]
            p[..., others[0]] = a[others[0]] + U * (b - a)[others[0]]; p[..., others[1]] = a[others[1]] + V * (b - a)[others[1]]
            fx, fy, fz = [(p[..., i] - a[i]) / max(1e-6, (b - a)[i]) for i in range(3)]
            s, t = {'up': (fx, fz), 'north': (1 - fx, 1 - fy), 'south': (fx, 1 - fy), 'west': (fz, 1 - fy), 'east': (1 - fz, 1 - fy)}[f]
            q = uv(e, f)
            tx = np.clip((q[0] + s * (q[2] - q[0])).astype(int), 0, 15); ty = np.clip((q[1] + t * (q[3] - q[1])).astype(int), 0, 15)
            rgb = np.array(TILES[tex].px, float)[ty, tx] * (1 if e['lit'] else {'up': 1, 'north': .82, 'south': .82, 'east': .62, 'west': .62}[f])
            if e['turn']:
                o, ax, deg = e['turn']; r = math.radians(deg); d = p - np.array(o); c, sn = math.cos(r), math.sin(r)
                if ax == 'x': d = np.stack([d[..., 0], d[..., 1] * c - d[..., 2] * sn, d[..., 1] * sn + d[..., 2] * c], -1)
                p = d + np.array(o)
            d = p - 8
            x = d[..., 0] * math.cos(ry) + d[..., 2] * math.sin(ry); z = -d[..., 0] * math.sin(ry) + d[..., 2] * math.cos(ry)
            y = d[..., 1] * math.cos(rx) - z * math.sin(rx); z = d[..., 1] * math.sin(rx) + z * math.cos(rx)
            X, Y = (size / 2 + x * k).astype(int).ravel(), (size / 2 - y * k).astype(int).ravel()
            for i, j, w, c in zip(X, Y, z.ravel(), rgb.reshape(-1, 3)):
                if 0 <= i < size and 0 <= j < size and w > deep[j, i]: deep[j, i] = w; im[j, i] = c
    return Image.fromarray(im)


if __name__ == '__main__':
    tiles()
    Tile('cloth_side').grain(CLOTH, 3, 5); Tile('dark_steel').grain(STEEL, 0, 2)
    os.makedirs(ASSETS + 'textures/block/race_table', exist_ok=True)
    every = models()
    used = {t for m in every.values() for e in m for t in e['tex'].values()}
    assert used == set(TILES), used ^ set(TILES)
    for name, tile in TILES.items(): tile.image().save(ASSETS + 'textures/block/race_table/' + name + '.png')
    for name, elements in every.items(): write(name, elements)
    print(len(TILES), 'texturas,', len(every), 'mesas')
    if len(sys.argv) > 1:
        sheet = Image.new('RGB', (3 * 330, 2 * 330))
        for i, elements in enumerate(every.values()): sheet.paste(draw(elements), (i % 3 * 330, i // 3 * 330))
        sheet.save(sys.argv[1])
