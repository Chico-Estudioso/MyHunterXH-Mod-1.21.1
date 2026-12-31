#!/usr/bin/env python3
"""Lo que se le nota al cuerpo con cada una de las sesenta piezas, las diez aguas y el latido. Desde la raíz del repositorio:

    python3 art_templates/race_pieces/generar.py             # escribe las imágenes
    python3 art_templates/race_pieces/generar.py lamina.png  # y además una lámina con las sesenta puestas

Cada pieza es una imagen de 64x64 con el reparto de una skin y solo pinta su parte del cuerpo: lo demás queda transparente.
"""
import math, os, sys
sys.dont_write_bytecode = True
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'races'))
from generar import OUT, HEAD, BODY, ARM_R, ARM_L, LEG_R, LEG_L, SIDES, Skin, eye_rows
from PIL import Image

ARMS, LEGS = (ARM_R, ARM_L), (LEG_R, LEG_L)
BLACK, INK, BONE, BONE_D = (22, 18, 24), (18, 12, 18), (238, 230, 212), (188, 174, 150)
THREAD, FUR, FUR_D, FUR_L = (232, 214, 176), (122, 92, 62), (88, 64, 44), (164, 130, 92)
LEATHER, LEATHER_D, LEATHER_L = (134, 84, 46), (92, 54, 28), (170, 114, 66)
STEEL, STEEL_D, STEEL_L, EDGE = (150, 160, 172), (92, 100, 114), (192, 200, 210), (54, 60, 72)
CYAN, CYAN_D, AMBER, RED, RED_D, DEEP = (110, 236, 250), (46, 142, 170), (255, 186, 52), (220, 30, 56), (138, 12, 36), (76, 8, 24)
WAR = (178, 44, 36)
DONE = {}


def piece(name):
    def wrap(draw):
        s = Skin(name)
        draw(s)
        if s.body.crop((0,0,32,16)).getbbox(): eye_rows(s.body, name)
        DONE[name] = s.body
        return draw
    return wrap


def dots(s, face, points, rgb, a=255):
    for x, y in points: s.dot(face, x, y, rgb, a)


def ring(s, limb, y, rgb, rough=0):
    """Una vuelta entera alrededor de una parte del cuerpo."""
    for k in SIDES: s.fill(limb[k], 0, y, limb[k][2], y + 1, rgb, 255, rough)


def spin(limb):
    """Los puntos de una espiral que baja: cara, columna y vuelta."""
    for i in range(4 * 4): yield 'frbl'[i // 4 % 4], i % 4, i / 16


def stitches(s, face, points):
    """Puntadas: hilo claro y el agujero oscuro al lado, uno sí y uno no."""
    for i, (x, y) in enumerate(points): s.dot(face, x, y, THREAD if i % 2 == 0 else (70, 40, 34))


def hair(s, face, x0, y0, x1, y1, a=FUR, b=FUR_D):
    for y in range(y0, y1):
        for x in range(x0, x1): s.dot(face, x, y, s.shade(a if s.dice.random() < .6 else b, 8))


def metal(s, face, x0, y0, x1, y1):
    s.fill(face, x0, y0, x1, y1, STEEL, 255, 7)
    s.fill(face, x0, y0, x1, y0 + 1, STEEL_L, 255, 5)
    s.fill(face, x0, y1 - 1, x1, y1, STEEL_D, 255, 5)


def scales(s, face, y0, y1, light, dark, a=255):
    for y in range(y0, y1):
        for x in range(face[2]): s.dot(face, x, y, light if (x + (y // 2) % 2 * 2) % 4 < 2 and y % 2 == 0 else dark, a)


def glowing(s, cx, cy, r, core, mid, rim):
    """Algo redondo en mitad del pecho."""
    for y in range(12):
        for x in range(8):
            d = math.hypot(x + .5 - cx, y + .5 - cy)
            if d <= r: s.dot(BODY['f'], x, y, core if d < r * .45 else mid if d < r * .78 else rim)


# ── Humana: injertos de bestia, cosidos ───────────────────────────────────────

@piece('ojo_rapaz')
def _(s):
    f = HEAD['f']
    s.fill(f, 4, 3, 8, 6, (110, 74, 44), 255, 8)
    dots(s, f, ((5, 3), (6, 3), (5, 4), (6, 4), (5, 5), (6, 5)), AMBER); dots(s, f, ((5, 4), (5, 5)), BLACK); s.dot(f, 6, 3, (255, 236, 150))
    s.fill(HEAD['l'], 0, 2, 3, 6, (110, 74, 44), 255, 10)
    stitches(s, f, ((4, 2), (5, 2), (6, 2), (7, 2), (4, 6), (5, 6), (6, 6), (7, 6))); stitches(s, HEAD['l'], ((3, 2), (3, 3), (3, 4), (3, 5)))


@piece('hocico_injertado')
def _(s):
    f = HEAD['f']
    hair(s, f, 2, 5, 6, 8); s.fill(f, 3, 5, 5, 6, BLACK); dots(s, f, ((2, 7), (5, 7)), BONE)
    stitches(s, f, ((1, 5), (1, 6), (1, 7))); stitches(s, f, ((6, 5), (6, 6), (6, 7))); hair(s, HEAD['d'], 2, 0, 6, 3)


@piece('garras')
def _(s):
    for arm in ARMS:
        for k in SIDES:
            hair(s, arm[k], 0, 7, 4, 10); stitches(s, arm[k], [(x, 6) for x in range(4)])
            s.fill(arm[k], 0, 10, 4, 11, FUR_D)
            for x in (0, 2, 3) if k == 'f' else (1, 3): s.dot(arm[k], x, 11, BONE); s.dot(arm[k], x, 10, BONE_D)
        s.fill(arm['d'], 0, 0, 4, 4, FUR_D, 255, 6)


@piece('tendones')
def _(s):
    for arm in ARMS:
        for start in (1, 5):
            for k, x, t in spin(arm):
                y = start + int(t * 6)
                s.dot(arm[k], x, y, (232, 206, 178)); s.dot(arm[k], x, y + 1, (178, 132, 104))
        for k in SIDES: stitches(s, arm[k], [(x, 0) for x in range(4)])


@piece('forro_cuero')
def _(s):
    f, b = BODY['f'], BODY['b']
    s.fill(f, 1, 1, 7, 10, LEATHER, 255, 9); s.fill(b, 1, 2, 7, 10, LEATHER, 255, 9)
    s.fill(f, 2, 7, 6, 8, LEATHER_L); s.fill(f, 1, 9, 7, 10, LEATHER_D)
    for face in (f, b):
        stitches(s, face, [(1, y) for y in range(2, 10)]); stitches(s, face, [(6, y) for y in range(2, 10)])
    stitches(s, f, [(x, 1) for x in range(1, 7)])


@piece('forro_escamas')
def _(s):
    for k in SIDES: scales(s, BODY[k], 0, 10, (206, 96, 58), (140, 48, 36))
    for k in SIDES: stitches(s, BODY[k], [(x, 10) for x in range(BODY[k][2])])
    s.fill(BODY['f'], 3, 0, 5, 10, (226, 150, 92), 255, 8)


@piece('corvejones')
def _(s):
    for leg in LEGS:
        for k in SIDES:
            hair(s, leg[k], 0, 6, 4, 12); stitches(s, leg[k], [(x, 5) for x in range(4)]); s.fill(leg[k], 0, 11, 4, 12, (60, 46, 40))
        dots(s, leg['b'], ((1, 7), (2, 7), (1, 8), (2, 8), (2, 9)), BONE); dots(s, leg['b'], ((1, 9), (2, 10)), BONE_D)


@piece('almohadillas')
def _(s):
    for leg in LEGS:
        for k in SIDES:
            for x in range(4): s.fill(leg[k], x, 8 + x % 2, x + 1, 11, (214, 206, 190) if x % 2 else (176, 162, 142), 255, 6)
            s.fill(leg[k], 0, 11, 4, 12, (92, 62, 66))
        s.fill(leg['d'], 0, 0, 4, 4, (92, 62, 66)); s.fill(leg['d'], 1, 1, 3, 3, (206, 130, 134))


@piece('corazon_alfa')
def _(s):
    glowing(s, 4, 4.5, 2.6, (255, 226, 140), AMBER, (150, 66, 26))
    f = BODY['f']
    stitches(s, f, ((1, 3), (1, 4), (1, 5), (1, 6))); stitches(s, f, ((6, 3), (6, 4), (6, 5), (6, 6)))
    dots(s, f, ((3, 1), (5, 1), (2, 8), (5, 8), (6, 9)), (196, 104, 36))


@piece('glandula')
def _(s):
    f = BODY['f']
    glowing(s, 5, 6, 2.2, (214, 255, 150), (126, 196, 74), (62, 112, 48))
    dots(s, f, ((3, 4), (2, 3), (2, 2), (3, 8), (2, 9)), (92, 156, 62)); stitches(s, f, ((2, 5), (2, 6), (2, 7), (3, 5)))


# ── Vampiros: sangre de otros ─────────────────────────────────────────────────

def veins(s, face, points, core=RED, side=RED_D):
    for x, y in points: s.dot(face, x, y, core); s.dot(face, x + 1, y, side, 130)


@piece('latido_ajeno')
def _(s):
    for face, xs in ((HEAD['r'], range(7, 1, -1)), (HEAD['l'], range(6))):
        for i, x in enumerate(xs): s.dot(face, x, 4 + (-1, 0, 1, 0, -1, 0)[i], RED); s.dot(face, x, 2 + (0, 1, 0, 0, 1, 0)[i], RED_D)
        s.fill(face, 3, 3, 5, 6, (226, 60, 76), 220, 8)
    f = HEAD['f']
    dots(s, f, ((0, 4), (0, 2), (7, 4), (7, 2)), RED); dots(s, f, ((1, 5), (6, 5)), RED_D)


@piece('susurro')
def _(s):
    f = HEAD['f']
    dots(s, f, ((3, 1), (4, 1), (2, 2), (5, 2)), RED); dots(s, f, ((3, 2), (4, 2)), (255, 200, 210)); dots(s, f, ((3, 3), (4, 3), (3, 0), (4, 0)), RED_D)
    for face in (HEAD['r'], HEAD['l'], HEAD['b']):
        for x in range(0, 8): s.dot(face, x, 2 + (x // 2) % 2, RED_D, 210)


@piece('sed_vieja')
def _(s):
    for arm in ARMS:
        for k, path in (('f', (1, 1, 2, 2, 1, 1, 0, 1, 2, 2)), ('l', (2, 1, 1, 2, 3, 2, 2, 1, 1, 2)), ('r', (1, 2, 2, 1, 1, 0, 1, 1, 2, 2)), ('b', (2, 2, 1, 1, 2, 3, 2, 2, 1, 1))):
            for i, x in enumerate(path): s.dot(arm[k], x, i + 1, RED if i % 3 else (255, 80, 100))
            for x in range(4): s.dot(arm[k], x, 11, RED_D if x % 2 else DEEP)


@piece('coagulo')
def _(s):
    for arm in ARMS:
        for k in SIDES:
            s.fill(arm[k], 0, 5, 4, 12, RED_D, 255, 14); dots(s, arm[k], ((0, 4), (2, 4), (1, 3)), RED_D)
            dots(s, arm[k], ((1, 6), (2, 8), (0, 9)), (255, 96, 120)); dots(s, arm[k], ((3, 7), (1, 10), (2, 5)), DEEP)
        s.fill(arm['d'], 0, 0, 4, 4, DEEP, 255, 6)


@piece('piel_curtida')
def _(s):
    for k in SIDES: s.fill(BODY[k], 0, 0, BODY[k][2], 11, (120, 82, 74), 205, 10)
    f = BODY['f']
    for y in (3, 6, 9): s.fill(f, 1, y, 7, y + 1, (86, 54, 52), 220)
    s.fill(f, 3, 1, 5, 10, (146, 104, 92), 215, 6); s.fill(BODY['b'], 3, 1, 5, 11, (86, 54, 52), 220)
    for k in SIDES: s.fill(BODY[k], 0, 10, BODY[k][2], 11, RED_D)


@piece('reserva_honda')
def _(s):
    f, b = BODY['f'], BODY['b']
    for x0 in (1, 5):
        s.fill(f, x0, 2, x0 + 2, 9, (196, 208, 222)); s.fill(f, x0, 4, x0 + 2, 9, RED, 255, 8); s.dot(f, x0, 5, (255, 130, 146)); s.fill(f, x0, 1, x0 + 2, 2, (120, 84, 50))
    dots(s, f, ((3, 5), (4, 5), (3, 7), (4, 7)), RED_D); s.fill(b, 2, 2, 6, 9, (196, 208, 222)); s.fill(b, 2, 4, 6, 9, RED, 255, 10); s.fill(b, 2, 1, 6, 2, (120, 84, 50))


@piece('alas')
def _(s):
    for leg in LEGS:
        for k in SIDES:
            for x in range(4): s.fill(leg[k], x, 0, x + 1, (9, 6, 8, 5)[x], (74, 14, 30), 240, 8)
            for y in range(8): s.dot(leg[k], 0, y, RED_D)
            for y in range(4): s.dot(leg[k], 2, y, RED_D)


@piece('pie_niebla')
def _(s):
    for leg in LEGS:
        for k in SIDES:
            for y in range(5, 12):
                for x in range(4):
                    if s.dice.random() < (y - 3) / 9: s.dot(leg[k], x, y, s.shade((214, 206, 220), 12), 90 + 18 * (y - 5))
        s.fill(leg['d'], 0, 0, 4, 4, (226, 220, 232), 190)


@piece('sangre_fria')
def _(s):
    glowing(s, 4, 4.5, 2.4, (226, 246, 255), (128, 176, 236), (62, 70, 140))
    dots(s, BODY['f'], ((4, 1), (4, 0), (1, 4), (6, 5), (3, 8), (3, 9), (5, 8), (5, 9), (6, 10)), (102, 140, 214))


@piece('sangre_espesa')
def _(s):
    glowing(s, 4, 4, 2.6, (232, 48, 70), (160, 10, 34), DEEP)
    f = BODY['f']
    for x, n in ((2, 4), (3, 6), (4, 3), (5, 5)): s.fill(f, x, 6, x + 1, 6 + n, (140, 8, 30), 255, 8)


# ── Autómatas: componentes ────────────────────────────────────────────────────

@piece('visor')
def _(s):
    f = HEAD['f']
    s.fill(f, 0, 3, 8, 6, EDGE); s.fill(f, 1, 4, 7, 5, CYAN); s.dot(f, 2, 4, (230, 255, 255)); s.dot(f, 6, 4, CYAN_D)
    for face in (HEAD['r'], HEAD['l']): metal(s, face, 0, 3, 8, 6); s.dot(face, 3, 4, EDGE); s.dot(face, 4, 4, CYAN_D)
    metal(s, HEAD['b'], 0, 3, 8, 6)


@piece('rastreador')
def _(s):
    l = HEAD['l']
    metal(s, l, 1, 1, 7, 7); s.fill(l, 2, 2, 6, 5, (16, 46, 40))
    dots(s, l, ((3, 3), (4, 2), (5, 4)), (90, 255, 150)); s.dot(l, 2, 5, RED); s.fill(HEAD['t'], 5, 2, 7, 6, STEEL, 255, 7); s.dot(HEAD['t'], 6, 3, RED); s.fill(HEAD['f'], 7, 3, 8, 5, (90, 255, 150))


@piece('taladro_brazo')
def _(s):
    for k in SIDES:
        metal(s, ARM_R[k], 0, 2, 4, 6)
        for x in range(4): s.dot(ARM_R[k], x, 4, (250, 200, 40) if (x + 'frbl'.index(k) * 4) % 4 < 2 else BLACK)
        for y in range(6, 12):
            for x in range(4): s.dot(ARM_R[k], x, y, STEEL_L if (x + y * 2 + 'frbl'.index(k) * 4) % 5 == 0 else STEEL if (x + y * 2) % 5 < 3 else STEEL_D)
        s.fill(ARM_L[k], 0, 8, 4, 10, STEEL_D, 255, 6)
    s.fill(ARM_R['d'], 0, 0, 4, 4, STEEL_D); s.fill(ARM_R['d'], 1, 1, 3, 3, STEEL_L)


@piece('cable_largo')
def _(s):
    copper, dark = (206, 128, 66), (128, 70, 34)
    for arm in ARMS:
        for start in (0, 3, 6):
            for k, x, t in spin(arm): y = start + int(t * 3); s.dot(arm[k], x, y, copper); s.dot(arm[k], x, y + 1, dark)
        ring(s, arm, 10, STEEL_D); ring(s, arm, 11, EDGE)
        s.fill(arm['d'], 0, 0, 4, 4, EDGE); s.fill(arm['d'], 1, 1, 3, 3, CYAN)


@piece('blindaje')
def _(s):
    f, b = BODY['f'], BODY['b']
    metal(s, f, 0, 0, 8, 5); metal(s, f, 1, 5, 7, 8); metal(s, f, 1, 8, 7, 11); metal(s, b, 0, 0, 8, 6); metal(s, b, 1, 6, 7, 11)
    for face in (f, b): dots(s, face, ((1, 1), (6, 1), (1, 3), (6, 3)), EDGE)
    for y in range(5): s.dot(f, 3, y, STEEL_D); s.dot(f, 4, y, STEEL_L)
    for k in 'rl': metal(s, BODY[k], 0, 1, 4, 6); metal(s, BODY[k], 0, 6, 4, 11)


@piece('bodega_torso')
def _(s):
    f = BODY['f']
    metal(s, f, 0, 1, 8, 11); s.fill(f, 1, 2, 7, 10, STEEL_D, 255, 6); s.fill(f, 2, 3, 6, 9, STEEL, 255, 6)
    s.fill(f, 3, 5, 5, 7, (250, 200, 40)); s.dot(f, 4, 6, BLACK); dots(s, f, ((1, 3), (1, 8)), CYAN_D)
    metal(s, BODY['b'], 1, 1, 7, 11); s.fill(BODY['b'], 2, 5, 6, 6, EDGE); s.fill(BODY['b'], 2, 8, 6, 9, EDGE)


@piece('muelles')
def _(s):
    for leg in LEGS:
        for k in SIDES:
            metal(s, leg[k], 0, 1, 4, 4); metal(s, leg[k], 0, 10, 4, 12)
            for y in range(4, 10): s.fill(leg[k], 0, y, 4, y + 1, (236, 170, 60) if y % 2 else (42, 34, 38), 255, 5)


@piece('orugas_pie')
def _(s):
    for leg in LEGS:
        for k in SIDES:
            s.fill(leg[k], 0, 8, 4, 12, (44, 44, 52), 255, 4)
            for x in range(4): s.dot(leg[k], x, 8, (90, 92, 104) if x % 2 else EDGE); s.dot(leg[k], x, 11, (90, 92, 104) if x % 2 == 0 else EDGE)
            dots(s, leg[k], ((1, 9), (2, 10)), STEEL_L); s.fill(leg[k], 0, 7, 4, 8, (250, 200, 40) if k in 'rl' else STEEL_D)
        for y in range(4): s.fill(leg['d'], 0, y, 4, y + 1, (90, 92, 104) if y % 2 else EDGE)


@piece('dinamo_nucleo')
def _(s):
    glowing(s, 4, 5, 3.0, (255, 250, 200), (250, 200, 60), (176, 112, 30))
    dots(s, BODY['f'], ((4, 1), (0, 5), (7, 5), (4, 8), (1, 2), (6, 2), (1, 7), (6, 7)), (206, 140, 40)); dots(s, BODY['f'], ((3, 4), (4, 5)), (120, 70, 20))


@piece('pararrayos_nucleo')
def _(s):
    f = BODY['f']
    for y in (2, 4, 6, 8): s.fill(f, 2, y, 6, y + 1, (214, 132, 70)); s.fill(f, 2, y + 1, 6, y + 2, (120, 66, 34))
    dots(s, f, ((4, 1), (3, 2), (3, 3), (4, 4), (4, 5), (3, 6), (3, 7), (2, 8)), (180, 230, 255)); dots(s, f, ((4, 0), (3, 4), (4, 6)), (255, 255, 255))
    for y in range(10): s.dot(BODY['b'], 3, y, (214, 132, 70)); s.dot(BODY['b'], 4, y, (120, 66, 34))


# ── Gente del agua: aguas de otros sitios ─────────────────────────────────────

def wave(s, face, y, rgb, a=235, shift=0):
    for x in range(face[2]): s.dot(face, x, y + (0, 1, 1, 0)[(x + shift) % 4], rgb, a)


@piece('agua_abisal')
def _(s):
    f = HEAD['f']
    for face in (f, HEAD['r'], HEAD['l']): s.fill(face, 0, 2, 8, 6, (14, 20, 60), 190, 5)
    for x in (1, 2, 5, 6): s.dot(f, x, 4, (180, 220, 255) if x in (2, 5) else (90, 130, 255))
    dots(s, f, ((1, 1), (3, 0), (4, 0), (6, 1), (0, 6), (7, 6)), (120, 170, 255))
    for face in (HEAD['r'], HEAD['l']): dots(s, face, ((1, 3), (3, 4), (5, 3), (6, 5)), (120, 170, 255))


@piece('agua_cenote')
def _(s):
    for face in (HEAD['f'], HEAD['b'], HEAD['r'], HEAD['l']):
        for x in range(8): s.dot(face, x, 1, (53, 192, 138)); s.dot(face, x, 2, (24, 110, 92), 190)
    dots(s, HEAD['f'], ((3, 0), (4, 0), (2, 1), (5, 1), (3, 2), (4, 2)), (150, 255, 206)); dots(s, HEAD['f'], ((3, 1), (4, 1)), (240, 255, 246))


@piece('agua_rio')
def _(s):
    for arm in ARMS:
        for i, k in enumerate('frbl'):
            for y in (2, 5, 8): wave(s, arm[k], y, (120, 196, 255), 240, i * 4); wave(s, arm[k], y + 1, (52, 126, 200), 200, i * 4)


@piece('agua_mar')
def _(s):
    for arm in ARMS:
        for k in SIDES:
            s.fill(arm[k], 0, 5, 4, 12, (34, 84, 170), 215, 8); wave(s, arm[k], 4, (236, 250, 255)); dots(s, arm[k], ((1, 7), (3, 9), (0, 10)), (150, 206, 255))
        s.fill(arm['d'], 0, 0, 4, 4, (34, 84, 170), 215)


@piece('agua_lluvia')
def _(s):
    for k in SIDES:
        for x in range(BODY[k][2]):
            y = (x * 5 + SIDES.index(k) * 3) % 7
            for j in (y, y + 6): s.dot(BODY[k], x, j, (190, 216, 240), 235); s.dot(BODY[k], x, j + 1, (120, 156, 196), 200)


@piece('agua_deshielo')
def _(s):
    for k in SIDES:
        for x in range(BODY[k][2]):
            n = 3 + (x * 3 + SIDES.index(k)) % 4
            for y in range(n): s.dot(BODY[k], x, y, s.shade((214, 240, 252), 8), 245 if y < n - 1 else 170)
    s.fill(BODY['t'], 0, 0, 8, 4, (236, 250, 255)); dots(s, BODY['f'], ((3, 7), (4, 9), (1, 9), (6, 8)), (214, 244, 255))


@piece('agua_rapidos')
def _(s):
    for leg in LEGS:
        for i, k in enumerate('frbl'):
            for y in range(1, 12):
                for x in range(4):
                    if (x + y * 2 + i * 4) % 6 < 2: s.dot(leg[k], x, y, (236, 250, 255) if y % 3 else (127, 214, 242), 230)


@piece('agua_pantano')
def _(s):
    for leg in LEGS:
        for k in SIDES:
            for y in range(4, 12):
                for x in range(4):
                    if s.dice.random() < y / 13: s.dot(leg[k], x, y, s.shade((86, 116, 44) if s.dice.random() < .7 else (52, 74, 34), 8), 235)
        dots(s, leg['f'], ((1, 6), (2, 6), (2, 7)), (134, 190, 70)); s.dot(leg['f'], 1, 5, (246, 206, 226))


@piece('agua_termal')
def _(s):
    glowing(s, 4, 5, 2.7, (255, 240, 190), (255, 170, 90), (206, 92, 60))
    dots(s, BODY['f'], ((2, 1), (3, 0), (5, 1), (4, 0), (1, 8), (6, 9), (6, 2)), (255, 206, 160), 220)


@piece('agua_manantial')
def _(s):
    f = BODY['f']
    glowing(s, 4, 5, 2.3, (255, 255, 255), (170, 244, 236), (72, 176, 176))
    dots(s, f, ((4, 1), (4, 9), (0, 5), (7, 5)), (210, 255, 250)); dots(s, f, ((1, 2), (6, 2), (1, 8), (6, 8)), (120, 214, 210))


# ── Hombres lobo: trofeos ─────────────────────────────────────────────────────

def cord(s, points):
    for i, (x, y) in enumerate(points): s.dot(BODY['f'], x, y, LEATHER_D if i % 2 else LEATHER)


@piece('hocico')
def _(s):
    f = HEAD['f']
    for x in (1, 6): s.fill(f, x, 2, x + 1, 7, WAR); s.dot(f, x, 4, (250, 206, 90))
    s.fill(f, 3, 1, 5, 2, WAR); dots(s, f, ((2, 1), (5, 1)), BONE); dots(s, f, ((2, 2), (5, 2)), BONE_D)
    for face in (HEAD['r'], HEAD['l'], HEAD['b']): s.fill(face, 0, 1, 8, 2, LEATHER, 255, 7)


@piece('orejas')
def _(s):
    t = HEAD['t']
    hair(s, t, 0, 2, 2, 6, FUR_L, FUR); hair(s, t, 6, 2, 8, 6, FUR_L, FUR)
    for face, x in ((HEAD['r'], 3), (HEAD['l'], 3)): hair(s, face, x, 0, x + 3, 5, FUR_L, FUR); s.dot(face, x + 1, 4, AMBER); s.dot(face, x + 1, 5, (190, 130, 30)); s.dot(face, x + 1, 2, (190, 126, 116))


@piece('zarpas')
def _(s):
    for arm in ARMS:
        for k in SIDES:
            s.fill(arm[k], 0, 7, 4, 10, LEATHER, 255, 9); s.fill(arm[k], 0, 7, 4, 8, LEATHER_L); s.fill(arm[k], 0, 9, 4, 10, LEATHER_D)
            for x in (0, 2) if k in 'fb' else (1, 3): s.dot(arm[k], x, 10, BONE); s.dot(arm[k], x, 11, BONE_D)


@piece('colmillo')
def _(s):
    for arm in ARMS:
        ring(s, arm, 3, LEATHER_D); ring(s, arm, 7, LEATHER_D)
        for k in SIDES:
            for y in (4, 8): s.dot(arm[k], 1, y, BONE); s.dot(arm[k], 3, y, BONE); s.dot(arm[k], 1, y + 1, BONE_D)


@piece('pelaje')
def _(s):
    for k in SIDES:
        for x in range(BODY[k][2]): hair(s, BODY[k], x, 0, x + 1, (9 if k == 'b' else 4) + s.dice.choice((0, 1, 2)), FUR_L, FUR)
    hair(s, BODY['t'], 0, 0, 8, 4, FUR_L, FUR)
    for i in range(8): s.dot(BODY['f'], i, 2 + i, LEATHER_D); s.dot(BODY['f'], i, 3 + i, LEATHER)
    s.fill(BODY['f'], 3, 5, 5, 7, BONE); s.dot(BODY['f'], 4, 6, BLACK)


@piece('cicatrices')
def _(s):
    f, b = BODY['f'], BODY['b']
    for d in (0, 3, 6):
        for i in range(5): s.dot(f, 6 - i, d + i, (214, 130, 122)); s.dot(f, 6 - i, d + i + 1, (120, 50, 50), 200)
    for d in (1, 5):
        for i in range(6): s.dot(b, 1 + i, d + i, (214, 130, 122))
    for x in (1, 3, 5): s.fill(f, x, 0, x + 1, 2, BONE)


@piece('patas')
def _(s):
    for leg in LEGS:
        for k in SIDES: hair(s, leg[k], 0, 5, 4, 12)
        s.fill(leg['f'], 1, 5, 3, 10, BONE, 255, 5); s.fill(leg['f'], 1, 9, 3, 10, BONE_D); ring(s, leg, 7, LEATHER_D)
        for x in (0, 2): s.dot(leg['f'], x, 11, BONE)


@piece('acecho')
def _(s):
    for leg in LEGS:
        for k in SIDES:
            s.fill(leg[k], 0, 6, 4, 12, (108, 90, 66), 255, 9)
            for y in (7, 9, 11): s.fill(leg[k], 0, y, 4, y + 1, (70, 58, 46), 255, 5)
        s.fill(leg['d'], 0, 0, 4, 4, (70, 58, 46), 255, 6)


@piece('luna_colgante')
def _(s):
    cord(s, ((1, 0), (1, 1), (2, 2), (2, 3), (6, 0), (6, 1), (5, 2), (5, 3)))
    f = BODY['f']
    s.fill(f, 2, 4, 6, 8, (226, 232, 250)); dots(s, f, ((2, 4), (5, 4), (2, 7), (5, 7)), (150, 160, 196)); dots(s, f, ((4, 5), (3, 6)), (170, 178, 210)); s.dot(f, 3, 5, (255, 255, 255))


@piece('manada_colgante')
def _(s):
    cord(s, ((0, 1), (1, 2), (2, 3), (3, 4), (4, 4), (5, 3), (6, 2), (7, 1)))
    f = BODY['f']
    for x, y in ((1, 3), (3, 5), (5, 4), (6, 3)): s.dot(f, x, y, BONE); s.dot(f, x, y + 1, BONE); s.dot(f, x, y + 2, BONE_D)
    s.dot(f, 4, 5, AMBER); s.dot(f, 4, 6, (190, 130, 30))


# ── Caníbales: carne ──────────────────────────────────────────────────────────

def crust(s, face, x0, y0, x1, y1, a=255):
    for y in range(y0, y1):
        for x in range(x0, x1): s.dot(face, x, y, s.shade(INK, 5) if s.dice.random() < .86 else RED_D, a)


@piece('ojo_rojo')
def _(s):
    f = HEAD['f']
    s.fill(f, 0, 3, 8, 6, INK)
    for x in (1, 2, 5, 6): s.dot(f, x, 4, (255, 60, 80) if x in (2, 5) else RED)
    dots(s, f, ((0, 2), (3, 2), (4, 2), (7, 2), (1, 6), (6, 6), (1, 7), (6, 7)), RED_D)


@piece('olfato_sangre')
def _(s):
    f = HEAD['f']
    s.fill(f, 0, 5, 8, 7, INK, 255, 4); dots(s, f, ((3, 5), (4, 5)), RED); dots(s, f, ((1, 6), (6, 6)), RED_D)
    for face in (HEAD['r'], HEAD['l']):
        s.fill(face, 0, 5, 8, 6, INK, 255, 4)
        for x in (1, 3, 5): s.dot(face, x, 6, RED); s.dot(face, x, 4, RED_D)


@piece('brazos_largos')
def _(s):
    for arm in ARMS:
        for k in SIDES:
            for y in range(2, 12): s.fill(arm[k], 0, y, 4, y + 1, INK if y % 3 else RED, 255, 6)
            s.dot(arm[k], 1, 1, INK); s.dot(arm[k], 3, 1, INK)
        s.fill(arm['d'], 0, 0, 4, 4, RED_D)


@piece('mandibula_ancha')
def _(s):
    for arm in ARMS:
        for k in SIDES:
            crust(s, arm[k], 0, 4, 4, 12); s.fill(arm[k], 0, 7, 4, 9, RED_D)
            for x in range(4): s.dot(arm[k], x, 7 if x % 2 else 8, BONE)


@piece('costra_negra')
def _(s):
    for k in SIDES: crust(s, BODY[k], 0, 0, BODY[k][2], 11)
    dots(s, BODY['f'], ((2, 2), (3, 3), (3, 4), (4, 5), (5, 5), (6, 6), (2, 7), (3, 8)), (240, 50, 76))
    dots(s, BODY['b'], ((5, 2), (4, 3), (4, 4), (3, 5), (2, 6), (5, 7), (6, 8)), (240, 50, 76))


@piece('callo')
def _(s):
    for k in SIDES:
        for y in range(1, 11):
            for x in range(BODY[k][2]): s.dot(BODY[k], x, y, s.shade((150, 112, 100) if (x // 2 + y // 3) % 2 else (118, 82, 78), 8) if y % 3 else (74, 46, 50))


@piece('tendon')
def _(s):
    for leg in LEGS:
        for k in SIDES:
            for x in (0, 2): s.fill(leg[k], x, 2, x + 1, 11, (206, 60, 74), 255, 14)
            for x in (1, 3): s.fill(leg[k], x, 3, x + 1, 10, (110, 18, 40), 230, 8)
            s.fill(leg[k], 0, 10, 4, 11, (236, 206, 196))


@piece('paso_caza')
def _(s):
    for leg in LEGS:
        for k in SIDES:
            crust(s, leg[k], 0, 7, 4, 12); dots(s, leg[k], ((1, 6), (3, 5), (3, 6)), INK); s.fill(leg[k], 0, 11, 4, 12, RED_D)
        s.fill(leg['d'], 0, 0, 4, 4, RED)


@piece('segundo_estomago')
def _(s):
    f = BODY['f']
    s.fill(f, 1, 6, 7, 11, INK); s.fill(f, 2, 7, 6, 10, RED_D, 255, 6)
    for x in range(1, 7): s.dot(f, x, 7 if x % 2 else 6, BONE); s.dot(f, x, 9 if x % 2 else 10, BONE_D)
    dots(s, f, ((3, 8), (4, 8)), (240, 50, 76))


@piece('hiel')
def _(s):
    glowing(s, 5, 7, 2.2, (238, 246, 120), (176, 186, 50), (92, 92, 26))
    dots(s, BODY['f'], ((3, 5), (2, 4), (3, 9), (2, 10), (6, 4)), (140, 146, 44))


# ── Las aguas ─────────────────────────────────────────────────────────────────

def mixed(a, b, k): return tuple(max(0, min(255, round(p + (q - p) * k))) for p, q in zip(a, b))


WATERS = {  # color, lo que flota dentro: a dónde, de qué color
    'abisal': ((27, 42, 107), [((13, 20), (140, 180, 255)), ((18, 20), (140, 180, 255)), ((16, 23), (90, 130, 230)), ((10, 23), (90, 130, 230))]),
    'cenote': ((53, 192, 138), [((x, y), (206, 255, 226)) for x, y in ((14, 20), (15, 19), (16, 19), (17, 20), (14, 22), (15, 23), (16, 23), (17, 22))]),
    'rio': ((76, 155, 224), [((x, 21 + (0, 1, 1, 0)[x % 4]), (196, 230, 255)) for x in range(10, 21)]),
    'mar': ((40, 100, 200), [((x, 19 + x % 2), (246, 252, 255)) for x in range(9, 22)] + [((12, 23), (180, 214, 255)), ((17, 24), (180, 214, 255))]),
    'lluvia': ((150, 178, 204), [((x, y + j), (232, 242, 252)) for x, y in ((11, 20), (15, 21), (19, 19), (13, 24), (17, 24)) for j in (0, 1)]),
    'deshielo': ((184, 230, 250), [((x, y), (255, 255, 255)) for x, y in ((15, 19), (15, 20), (15, 21), (15, 22), (15, 23), (13, 21), (14, 21), (16, 21), (17, 21), (14, 20), (16, 22), (14, 22), (16, 20))]),
    'rapidos': ((110, 204, 238), [((x, y), (250, 255, 255)) for x in range(9, 22) for y in range(18, 27) if (x + 2 * y) % 7 == 0 or (x + 2 * y) % 7 == 1 and y % 2]),
    'pantano': ((100, 130, 56), [((12, 19), (152, 196, 84)), ((13, 19), (152, 196, 84)), ((14, 20), (152, 196, 84)), ((18, 22), (60, 82, 36)), ((17, 23), (60, 82, 36)), ((11, 23), (60, 82, 36)), ((15, 18), (246, 190, 220))]),
    'termal': ((240, 150, 86), [((x, y), (255, 232, 176)) for x, y in ((12, 22), (15, 20), (18, 23), (14, 24), (17, 19))] + [((13, 12), (255, 244, 230)), ((14, 10), (255, 244, 230)), ((17, 13), (255, 244, 230)), ((16, 11), (255, 244, 230))]),
    'manantial': ((150, 232, 224), [((x, y), (255, 255, 255)) for x, y in ((15, 18), (15, 19), (15, 20), (15, 22), (15, 23), (15, 24), (12, 21), (13, 21), (14, 21), (16, 21), (17, 21), (18, 21), (15, 21))]),
}


def waters():
    """El mismo frasco de los viales de sangre, con el agua de cada sitio dentro."""
    full, empty = (Image.open(OUT + 'item/' + n + '.png').convert('RGBA') for n in ('blood_vial', 'crystal_vial'))
    wet = [(x, y) for y in range(full.height) for x in range(full.width) if full.getpixel((x, y)) != empty.getpixel((x, y)) and full.getpixel((x, y))[3] > 200]
    out = {}
    for name, (color, inside) in WATERS.items():
        im = empty.copy()
        for x, y in wet:
            r = full.getpixel((x, y))[0] / 185
            tone = mixed((0, 0, 0), color, r) if r <= 1 else mixed(color, (255, 255, 255), (r - 1) * 1.6)
            im.putpixel((x, y), mixed(tone, color, .35) + (255,))
        for (x, y), rgb in inside:
            if empty.getpixel((x, y))[3] > 200: im.putpixel((x, y), rgb + (255,))
        out[name] = im
    return out


def heart():
    rows = ['.oo..oo.', 'oRRooRRo', 'oRwRRRRo', 'oRRRRRDo', '.oRRRDo.', '..oRDo..', '...oo...', '........']
    key = {'o': (70, 4, 18, 255), 'R': (236, 34, 62, 255), 'w': (255, 200, 208, 255), 'D': (170, 14, 40, 255), '.': (0, 0, 0, 0)}
    im = Image.new('RGBA', (8, 8))
    for y, row in enumerate(rows):
        for x, c in enumerate(row): im.putpixel((x, y), key[c])
    return im


def worn(im, base, race):
    """De frente y de espaldas, para la lámina."""
    o = Image.new('RGBA', (34, 34), (0, 0, 0, 0))
    for at, k, right, left in ((0, 'f', ARM_R, ARM_L), (17, 'b', ARM_L, ARM_R)):
        legs = (LEG_R, LEG_L) if k == 'f' else (LEG_L, LEG_R)
        for src in (base, race, im):
            if src is None: continue
            for part, x, y in ((HEAD, 5, 1), (BODY, 5, 9), (right, 1, 9), (left, 13, 9), (legs[0], 5, 21), (legs[1], 9, 21)):
                fx, fy, w, h = part[k]
                o.alpha_composite(src.crop((fx, fy, fx + w, fy + h)), (at + x, y))
    return o


if __name__ == '__main__':
    os.makedirs(OUT + 'entity/race/piece', exist_ok=True)
    for name, im in DONE.items(): im.save(OUT + 'entity/race/piece/' + name + '.png')
    vials = waters()
    for name, im in vials.items(): im.save(OUT + 'item/water_' + name + '.png')
    heart().save(OUT + 'gui/nen/heartbeat.png')
    print(len(DONE), 'piezas,', len(vials), 'aguas')
    if len(sys.argv) > 1:
        k, base = 5, Image.open(OUT + 'entity/leorio.png').convert('RGBA')
        sheet = Image.new('RGB', (10 * 34 * k, 6 * 34 * k + 32 * 4), (30, 30, 44))
        races = [None] + [Image.open(OUT + 'entity/race/' + r + '.png').convert('RGBA') for r in ('vampiro', 'automata', 'agua', 'lobo', 'canibal')]
        for i, im in enumerate(DONE.values()):
            big = worn(im, base, races[i // 10]).resize((34 * k, 34 * k), Image.NEAREST)
            sheet.paste(big, (i % 10 * 34 * k, i // 10 * 34 * k), big)
        for i, im in enumerate(vials.values()): sheet.paste(im.resize((128, 128), Image.NEAREST), (i * 34 * k, 6 * 34 * k), im.resize((128, 128), Image.NEAREST))
        sheet.save(sys.argv[1])
