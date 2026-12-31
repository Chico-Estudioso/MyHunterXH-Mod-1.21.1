#!/usr/bin/env python3
"""Lo que cada raza pinta sobre el jugador y los tres trozos de carne. Uso: python3 generar.py  (desde la raíz del repositorio)

Cada raza son dos imágenes de 64x64 con el reparto de una skin de Minecraft: <raza>.png, lo que se pinta sobre el cuerpo (lo transparente deja ver
la skin de cada cual), y <raza>_glow.png, lo que brilla a oscuras. Lo que sobresale (orejas, aletas, hombrera) usa los huecos de la segunda capa:
sus medidas están en client/race/RaceModel. Se pueden repintar a mano: este script solo hay que pasarlo si se quiere volver a empezar.
"""
import os, random
from PIL import Image

OUT = 'src/main/resources/assets/myhunterxh/textures/'
#            derecha        delante        izquierda      detrás         arriba        abajo        (x, y, ancho, alto)
HEAD  = dict(r=(0, 8, 8, 8),   f=(8, 8, 8, 8),   l=(16, 8, 8, 8),  b=(24, 8, 8, 8),  t=(8, 0, 8, 8),   d=(16, 0, 8, 8))
BODY  = dict(r=(16, 20, 4, 12), f=(20, 20, 8, 12), l=(28, 20, 4, 12), b=(32, 20, 8, 12), t=(20, 16, 8, 4), d=(28, 16, 8, 4))
ARM_R = dict(r=(40, 20, 4, 12), f=(44, 20, 4, 12), l=(48, 20, 4, 12), b=(52, 20, 4, 12), t=(44, 16, 4, 4), d=(48, 16, 4, 4))
ARM_L = dict(r=(32, 52, 4, 12), f=(36, 52, 4, 12), l=(40, 52, 4, 12), b=(44, 52, 4, 12), t=(36, 48, 4, 4), d=(40, 48, 4, 4))
LEG_R = dict(r=(0, 20, 4, 12), f=(4, 20, 4, 12), l=(8, 20, 4, 12), b=(12, 20, 4, 12), t=(4, 16, 4, 4), d=(8, 16, 4, 4))
LEG_L = dict(r=(16, 52, 4, 12), f=(20, 52, 4, 12), l=(24, 52, 4, 12), b=(28, 52, 4, 12), t=(20, 48, 4, 4), d=(24, 48, 4, 4))
SIDES = 'rflb'


class Skin:
    def __init__(self, seed):
        self.body = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
        self.glow = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
        self.dice = random.Random(seed)

    def dot(self, face, x, y, rgb, a=255):
        fx, fy, w, h = face
        if 0 <= x < w and 0 <= y < h: self.body.putpixel((fx + x, fy + y), tuple(rgb) + (a,))

    def fill(self, face, x0, y0, x1, y1, rgb, a=255, rough=0):
        for y in range(y0, y1):
            for x in range(x0, x1): self.dot(face, x, y, self.shade(rgb, rough), a)

    def rect(self, x, y, w, h, rgb, a=255, rough=0):
        for j in range(y, y + h):
            for i in range(x, x + w): self.body.putpixel((i, j), self.shade(rgb, rough) + (a,))

    def shade(self, rgb, rough):
        k = self.dice.randint(-rough, rough) if rough else 0
        return tuple(max(0, min(255, c + k)) for c in rgb)

    def light(self, face, x, y, rgb):
        """Un punto que además brilla."""
        self.dot(face, x, y, rgb)
        self.glow.putpixel((face[0] + x, face[1] + y), tuple(rgb) + (255,))

    def lit(self, x, y, rgb):
        self.body.putpixel((x, y), tuple(rgb) + (255,))
        self.glow.putpixel((x, y), tuple(rgb) + (255,))

    def save(self, name):
        self.body.save(OUT + 'entity/race/' + name + '.png')
        self.glow.save(OUT + 'entity/race/' + name + '_glow.png')


def around(part, y0, y1):
    """Todas las caras de los lados entre dos alturas."""
    for s in SIDES: yield part[s], 0, y0, part[s][2], y1


def vampiro():
    s = Skin(1)
    pale, red, deep = (240, 230, 232), (214, 22, 44), (110, 8, 24)
    for k in SIDES + 'td': s.fill(HEAD[k], 0, 0, 8, 8, pale, 78)
    f = HEAD['f']
    for x in (1, 2, 5, 6):
        s.dot(f, x, 3, (70, 14, 30), 150)
        s.light(f, x, 4, (255, 40, 60) if x in (2, 5) else red)
        s.dot(f, x, 5, (150, 60, 80), 90)
    for x in (2, 5):
        s.dot(f, x, 6, (250, 248, 244)); s.dot(f, x, 7, (214, 206, 204))
    s.fill(f, 3, 6, 5, 7, (120, 20, 40), 170)
    for arm in (ARM_R, ARM_L):
        for box in around(arm, 8, 12): s.fill(*box, pale, 78)
        s.fill(arm['d'], 0, 0, 4, 4, pale, 78)
        for k in SIDES: s.dot(arm[k], 1, 11, deep, 200); s.dot(arm[k], 3, 11, deep, 200)  # uñas
        for box in around(arm, 7, 8): s.fill(*box, red)
    # Las solapas de la capa: un ribete rojo que baja por el pecho y rodea el cuello.
    for k in SIDES:
        s.fill(BODY[k], 0, 0, BODY[k][2], 1, red, 255, 8)
        s.fill(BODY[k], 0, 1, BODY[k][2], 2, deep, 255, 6)
    for y in range(1, 9):
        s.dot(BODY['f'], 1, y, red if y % 3 else deep); s.dot(BODY['f'], 6, y, red if y % 3 else deep)
    s.fill(BODY['t'], 0, 0, 8, 4, deep, 255, 6)
    for x, y in ((3, 2), (4, 2), (3, 3), (4, 3)): s.light(BODY['f'], x, y, (230, 30, 56))  # el broche
    s.dot(BODY['f'], 3, 4, deep); s.dot(BODY['f'], 4, 4, deep)
    s.rect(32, 0, 6, 5, (226, 204, 204), 255, 6)
    s.rect(34, 2, 2, 3, (200, 150, 156), 255, 5)
    s.save('vampiro')


def automata():
    s = Skin(2)
    steel, dark, edge, cyan, blue = (150, 160, 172), (92, 100, 114), (58, 64, 78), (110, 236, 250), (52, 150, 176)

    def plate(face, x0, y0, x1, y1):
        s.fill(face, x0, y0, x1, y1, steel, 255, 7)
        s.fill(face, x0, y0, x1, y0 + 1, (182, 190, 200), 255, 5)

    plate(HEAD['r'], 0, 0, 8, 8); plate(HEAD['f'], 0, 0, 4, 8); plate(HEAD['t'], 0, 0, 4, 8); plate(HEAD['b'], 4, 0, 8, 8)
    s.fill(HEAD['d'], 0, 0, 4, 8, dark, 255, 5)
    f = HEAD['f']
    for y in range(8): s.dot(f, 3, y, edge if y != 4 else dark)  # la costura
    s.fill(f, 0, 3, 3, 6, edge); s.light(f, 1, 4, cyan); s.light(f, 2, 4, (200, 252, 255))
    s.fill(f, 0, 6, 3, 7, dark); s.dot(f, 1, 7, edge)
    s.fill(HEAD['r'], 0, 6, 8, 7, dark); s.fill(HEAD['b'], 4, 6, 8, 7, dark)
    for x, y in ((1, 1), (6, 1), (1, 5), (6, 5)): s.dot(HEAD['r'], x, y, edge)
    for y in range(8): s.dot(HEAD['t'], 3, y, edge); s.dot(HEAD['b'], 4, y, edge)
    for limb, lamps in ((ARM_R, 5), (LEG_L, 4)):
        for k in SIDES:
            face = limb[k]
            plate(face, 0, 0, 4, 12)
            for y in (3, 7): s.fill(face, 0, y, 4, y + 1, edge)
            s.fill(face, 0, 4, 1, 7, dark, 255, 4); s.fill(face, 3, 8, 4, 11, dark, 255, 4)
            s.fill(face, 0, 11, 4, 12, dark, 255, 5)
        s.fill(limb['t'], 0, 0, 4, 4, dark, 255, 5); s.fill(limb['d'], 0, 0, 4, 4, edge, 255, 5)
        s.light(limb['f'], 1, lamps, cyan); s.light(limb['f'], 2, lamps, cyan)
        s.light(limb['b'], 1, lamps + 4, blue); s.light(limb['b'], 2, lamps + 4, blue)
    # Del núcleo sale un cable hasta el hombro de metal.
    b = BODY['f']
    s.fill(b, 2, 2, 6, 6, edge)
    # Alrededor, el sello de la fábrica de La Caldera: una rueda dentada de latón.
    for x, y in ((2, 1), (3, 1), (4, 1), (5, 1), (6, 2), (6, 3), (6, 4), (6, 5), (5, 6), (3, 6), (2, 6), (1, 5), (1, 4)): s.dot(b, x, y, (214, 160, 74))
    for x, y in ((6, 1), (7, 3), (7, 4), (6, 6), (1, 6), (3, 0), (4, 0)): s.dot(b, x, y, (150, 104, 46))
    for x, y in ((1, 3), (1, 2), (0, 2), (0, 1)): s.dot(b, x, y, dark)
    for x, y in ((4, 6), (4, 7), (5, 8), (5, 9)): s.dot(b, x, y, dark)
    for y in range(1, 11): s.dot(BODY['b'], 3, y, dark if y % 2 else steel); s.dot(BODY['b'], 4, y, steel if y % 2 else dark)
    for y in (2, 5, 8): s.light(BODY['b'], 4, y, blue)
    s.rect(32, 0, 8, 6, steel, 255, 7); s.rect(35, 3, 1, 3, edge); s.lit(33, 4, cyan)  # el perno
    s.rect(40, 0, 8, 4, dark, 255, 5)
    for x, y in ((41, 1), (43, 1), (41, 3), (43, 3)): s.body.putpixel((x, y), steel + (255,))
    for x, y in ((42, 1), (41, 2), (42, 2), (43, 2), (42, 3)): s.lit(x, y, cyan if (x, y) != (42, 2) else (224, 255, 255))
    s.rect(0, 32, 20, 9, steel, 255, 7); s.rect(0, 37, 20, 1, (182, 190, 200)); s.rect(0, 40, 20, 1, edge)
    for x in (1, 4, 6, 9, 11, 14, 16, 19): s.body.putpixel((min(x, 19), 38), edge + (255,))
    s.save('automata')


def agua():
    s = Skin(3)
    skin, scale, deep, shine = (70, 158, 184), (40, 112, 146), (20, 62, 92), (164, 250, 236)
    for k in SIDES + 'td': s.fill(HEAD[k], 0, 0, 8, 8, skin, 118, 6)
    # Escamas en lo alto y en la nuca, sueltas hacia la cara.
    for x in range(8):
        for y in range(8):
            if (x + y) % 2 == 0:
                s.dot(HEAD['t'], x, y, scale, 215); s.dot(HEAD['b'], x, y, scale, 215 if y < 5 else 150)
            else: s.dot(HEAD['t'], x, y, deep, 190)
    f = HEAD['f']
    for x in range(8): s.dot(f, x, 0, scale if x % 2 else deep, 220)
    for x, y in ((0, 1), (7, 1), (0, 6), (7, 6), (1, 7), (6, 7)): s.dot(f, x, y, scale, 200)
    for x in (1, 2, 5, 6):
        s.dot(f, x, 3, deep, 170); s.light(f, x, 4, shine if x in (2, 5) else (96, 214, 214))
    s.fill(f, 3, 6, 5, 7, deep, 170)
    for face, xs in ((HEAD['r'], (5, 6, 7)), (HEAD['l'], (0, 1, 2))):  # branquias
        for y in (5, 7):
            for x in xs: s.dot(face, x, y, deep, 235)
        for y in (0, 1, 2):
            for x in range(8):
                if (x + y) % 2 == 0: s.dot(face, x, y, scale, 200)
    for arm in (ARM_R, ARM_L):
        for box in around(arm, 5, 12): s.fill(*box, skin, 126, 6)
        s.fill(arm['d'], 0, 0, 4, 4, skin, 126)
        for k in SIDES:
            for y in range(4, 9):
                for x in range(4):
                    if (x + y) % 2 == 0: s.dot(arm[k], x, y, scale, 210 if y < 7 else 150)
            for x in range(4): s.dot(arm[k], x, 11, deep if x % 2 else skin, 190)
    for leg in (LEG_R, LEG_L):
        for k in SIDES:
            for y in range(6, 12):
                for x in range(4):
                    if (x + y) % 2 == 0: s.dot(leg[k], x, y, scale, 90 + 20 * (y - 6))
    for y in range(12): s.dot(BODY['b'], 3, y, deep, 215); s.dot(BODY['b'], 4, y, scale, 215)
    for x, y in ((0, 0), (1, 1), (0, 2), (7, 0), (6, 1), (7, 2), (3, 0), (4, 0)): s.dot(BODY['f'], x, y, scale, 215)
    s.rect(32, 0, 14, 8, scale, 255, 8)
    for x in range(32, 46, 2): s.rect(x, 6, 1, 2, deep)
    s.rect(32, 6, 14, 1, (96, 190, 208), 255, 6)
    s.rect(48, 0, 8, 7, scale, 255, 8)
    for y in (4, 6): s.rect(48, y, 8, 1, (110, 206, 214), 255, 6)
    s.rect(0, 32, 8, 8, scale, 255, 8)
    for y in (36, 38): s.rect(0, y, 8, 1, (110, 206, 214), 255, 6)
    s.save('agua')


def lobo():
    s = Skin(4)
    fur, dark, light, claw, amber = (98, 82, 72), (64, 54, 50), (156, 138, 122), (236, 230, 214), (255, 190, 44)

    def hair(face, x0, y0, x1, y1):
        for y in range(y0, y1):
            for x in range(x0, x1): s.dot(face, x, y, s.shade(fur if s.dice.random() < 0.62 else dark, 7))

    def cuff(limb, top):
        """Pelo hasta abajo, con el borde de arriba deshilachado."""
        for k in SIDES:
            for x in range(4): hair(limb[k], x, top + s.dice.choice((0, 0, 1, 2)), x + 1, 12)

    hair(HEAD['t'], 0, 0, 8, 8); hair(HEAD['b'], 0, 0, 8, 7)
    for face, front in ((HEAD['r'], 7), (HEAD['l'], 0)):
        for x in range(8):
            near = abs(x - front) < 3
            hair(face, x, 0, x + 1, 7 if near else 5)
        s.dot(face, front, 7, fur); s.dot(face, front + (-1 if front else 1), 7, light)
    f = HEAD['f']
    hair(f, 0, 0, 8, 1)
    for x in (0, 1, 3, 4, 6, 7): hair(f, x, 1, x + 1, 2)
    for y in range(2, 8): hair(f, 0, y, 1, y + 1); hair(f, 7, y, 8, y + 1)
    s.dot(f, 1, 7, light); s.dot(f, 6, 7, light)
    for x in (1, 2, 5, 6): s.dot(f, x, 3, dark, 220)
    for x in (1, 6): s.dot(f, x, 4, (40, 30, 28))
    for x in (2, 5): s.light(f, x, 4, amber)
    for arm in (ARM_R, ARM_L):
        cuff(arm, 5)
        for k in SIDES:
            for x in (0, 2, 3) if k == 'f' else (1, 3): s.dot(arm[k], x, 11, claw)
        s.fill(arm['d'], 0, 0, 4, 4, dark, 255, 5)
    for leg in (LEG_R, LEG_L): cuff(leg, 7)
    for x in range(8):
        hair(BODY['f'], x, 0, x + 1, (1, 2, 3, 4, 4, 3, 2, 1)[x]); hair(BODY['b'], x, 0, x + 1, (2, 3, 5, 6, 6, 5, 3, 2)[x])
    for x in range(4): hair(BODY['r'], x, 0, x + 1, 1); hair(BODY['l'], x, 0, x + 1, 1)
    hair(BODY['t'], 0, 0, 8, 4)
    s.dot(BODY['f'], 3, 0, light); s.dot(BODY['f'], 4, 0, light); s.dot(BODY['f'], 3, 1, light)
    s.rect(32, 0, 8, 4, fur, 255, 8); s.rect(34, 2, 1, 2, (196, 140, 130))  # orejas, con lo de dentro rosado
    s.rect(33, 0, 3, 1, dark)
    s.rect(40, 0, 12, 5, light, 255, 8); s.rect(42, 0, 4, 2, fur, 255, 7)  # hocico
    s.rect(43, 2, 2, 1, (28, 24, 26)); s.rect(42, 4, 4, 1, (60, 44, 44)); s.rect(42, 4, 1, 1, claw); s.rect(45, 4, 1, 1, claw)
    s.rect(0, 32, 20, 10, fur, 255, 9); s.rect(7, 39, 3, 3, dark, 255, 6)  # la cola
    s.rect(17, 39, 3, 3, light, 255, 8)
    for y in (39, 40, 41): s.rect(0, y, 1, 1, light); s.rect(9, y, 1, 1, light)
    s.save('lobo')


def canibal():
    s = Skin(5)
    ink, deep, red, bone = (18, 12, 18), (84, 10, 38), (206, 28, 70), (236, 228, 214)
    f, side = HEAD['f'], HEAD['l']
    # Media cara negra, con el borde roto.
    for y, x0 in enumerate((8, 6, 4, 4, 4, 4, 4, 5)):
        for x in range(x0, 8): s.dot(f, x, y, s.shade(ink, 5))
    for x, y in ((5, 1), (3, 3), (3, 6), (4, 7)): s.dot(f, x, y, deep, 230)
    s.light(f, 5, 4, (255, 60, 80)); s.light(f, 6, 4, red)
    s.dot(f, 5, 3, deep); s.dot(f, 6, 3, deep)
    for x in (4, 5, 6, 7): s.dot(f, x, 6, bone if x % 2 else (178, 166, 158))
    for x in (4, 5, 6): s.dot(f, x, 7, (178, 166, 158) if x % 2 else ink)
    for y, x1 in enumerate((0, 1, 3, 4, 5, 4, 5, 3)):
        for x in range(x1): s.dot(side, x, y, s.shade(ink, 5))
    for x, y in ((3, 2), (4, 3), (5, 4), (6, 5), (5, 6)): s.light(side, x, y, (150, 16, 54))
    # Las venas bajan por el cuello, el hombro y el brazo.
    veins = ((6, 0), (6, 1), (5, 2), (5, 3), (4, 4), (6, 3), (7, 4), (7, 5), (4, 5), (3, 6))
    for x, y in veins: s.light(BODY['f'], x, y, (150, 16, 54))
    for x, y in ((0, 0), (1, 1), (1, 2), (2, 3)): s.light(BODY['l'], x, y, (150, 16, 54))
    for x, y in ((1, 0), (1, 1), (2, 2), (2, 3), (1, 4), (3, 4), (3, 5), (1, 5), (0, 6), (2, 7), (2, 8)): s.light(ARM_L['f'], x, y, (150, 16, 54))
    for x, y in ((0, 1), (1, 2), (1, 3), (2, 4), (2, 5), (1, 6)): s.light(ARM_L['l'], x, y, (150, 16, 54))
    for k in SIDES: s.fill(ARM_L[k], 0, 10, 4, 12, ink, 255, 5)
    for k in SIDES: s.dot(ARM_L[k], 1, 9, ink); s.dot(ARM_L[k], 3, 9, ink); s.dot(ARM_L[k], 2, 11, deep)
    s.fill(ARM_L['d'], 0, 0, 4, 4, ink, 255, 5)
    b = BODY['b']
    s.fill(b, 1, 5, 3, 10, deep, 255, 8); s.fill(b, 5, 5, 7, 10, deep, 255, 8)
    for x, y in ((3, 4), (4, 4), (3, 7), (4, 7), (0, 4), (7, 4), (1, 3), (6, 3), (1, 10), (6, 10), (0, 11), (7, 11)): s.light(b, x, y, (150, 16, 54))
    for y in range(7): s.rect(0, 32 + y, 8, 1, red if y % 2 else deep, 255, 9)
    for x in (2, 4): s.lit(x, 38, (255, 70, 90))
    s.rect(8, 32, 4, 4, deep, 255, 8); s.rect(8, 33, 4, 1, red, 255, 8)
    s.save('canibal')


# ── La carne ──────────────────────────────────────────────────────────────────

CHUNK = """
................
................
.........oooo...
.......oolllmo..
......ollmmmmdo.
.....olmmffmmdo.
....olmmfmmfmdo.
....olmmmffmmdo.
....ommmmmmmddo.
.wooommmmmmddo..
wbbommddddddo...
wbbbooooooooo...
.wbbw...........
.wwbw...........
...w............
................
""".strip('\n').split('\n')


def flesh(name, colors, aura=None):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(CHUNK):
        for x, c in enumerate(row):
            if c != '.': im.putpixel((x, y), colors[c] + (255,))
    if aura:
        solid = im.copy()
        for y in range(16):
            for x in range(16):
                near = [solid.getpixel((i, j))[3] for i in (x - 1, x, x + 1) for j in (y - 1, y, y + 1) if 0 <= i < 16 and 0 <= j < 16]
                if not solid.getpixel((x, y))[3] and max(near) and (x + 2 * y) % 3: im.putpixel((x, y), aura[(x + y) % len(aura)])
    im.save(OUT + 'item/' + name + '.png')


def mollogon():
    """Un brazo enrollado: cuatro columnas a lo ancho, una por cara, y de la espalda (arriba) a la garra (abajo)."""
    ink, deep, red, bone, dice = (18, 12, 18), (84, 10, 38), (206, 28, 70), (240, 228, 206), random.Random(9)
    skin, glow = Image.new('RGBA', (16, 64), ink + (255,)), Image.new('RGBA', (16, 64), (0, 0, 0, 0))
    for y in range(64):
        for x in range(16):
            face, i = x // 4, x % 4
            k = 0.5 + 0.5 * (y % 7) / 6                        # anillos, más claros por abajo
            rgb = tuple(int(a + (b - a) * k * (0.35 if i in (0, 3) else 0.9)) for a, b in zip(ink, deep))
            if y % 7 == 0: rgb = ink
            if y >= 57: rgb = tuple(int(c * (0.72 if i in (0, 3) else 1) * (0.8 + 0.2 * (y - 57) / 6)) for c in bone)
            elif face % 2 == 0 and i == (1 if (y // 3 + face) % 2 else 2) and y % 7 and dice.random() < 0.92:
                rgb = red
                glow.putpixel((x, y), red + (255,))
            rough = dice.randint(-5, 5)
            skin.putpixel((x, y), tuple(max(0, min(255, c + rough)) for c in rgb) + (255,))
    skin.save(OUT + 'entity/race/mollogon.png'); glow.save(OUT + 'entity/race/mollogon_glow.png')


if __name__ == '__main__':
    os.makedirs(OUT + 'entity/race', exist_ok=True)
    vampiro(); automata(); agua(); lobo(); canibal(); mollogon()
    B = dict(w=(196, 188, 170), b=(240, 234, 218))
    flesh('flesh_monster', dict(B, o=(42, 48, 34), l=(156, 172, 108), m=(112, 130, 78), d=(78, 92, 56), f=(178, 190, 140)))
    flesh('flesh_person', dict(B, o=(74, 16, 22), l=(226, 102, 92), m=(190, 58, 58), d=(136, 34, 42), f=(244, 184, 170)))
    flesh('flesh_nen', dict(B, o=(66, 12, 52), l=(238, 104, 150), m=(196, 46, 108), d=(134, 26, 84), f=(255, 206, 232)),
          [(150, 236, 255, 200), (206, 160, 255, 180), (150, 236, 255, 120)])
