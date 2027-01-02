#!/usr/bin/env python3
"""Los objetos de los primeros meses, dibujados otra vez: la tarjeta, los libros, el Jenny, el Teléfono, el ordenador, los cristales de Nen,
los talismanes, las reliquias, el marco de las cartas y las de los jefes. Y cuatro efectos. Desde la raíz del repositorio:

    python3 art_templates/items/generar.py             # escribe las imágenes
    python3 art_templates/items/generar.py lamina.png  # y además una lámina con todas
"""
import os, sys
from math import cos, sin, pi
sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
sys.path.append(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'letras'))
import letras
from pincel import ICONS, WHITE, Icon, dark, icon, light, make, mix, write

ROOT = 'src/main/resources/assets/myhunterxh/textures'
BLACK, GOLD, STEEL = (34, 30, 42), (240, 180, 50), (168, 180, 200)
CREAM, RED, SKIN = (240, 228, 196), (214, 34, 48), (236, 184, 142)
ORANGE, TEAL, VIOLET, PINK = (255, 122, 32), (40, 196, 190), (150, 84, 236), (255, 84, 168)
TYPES = {'enhancer': ((255, 205, 50), 4), 'transmuter': ((50, 142, 255), 3), 'emitter': ((240, 50, 46), 8),
         'conjurer': ((58, 206, 74), 6), 'manipulator': ((160, 76, 250), 5), 'specialist': ((255, 100, 182), 7)}


def quad(a, b, c, d):
    """Lleva el cuadrado de 0 a 1 a esas cuatro esquinas: arriba a la izquierda, arriba a la derecha, abajo a la derecha y abajo a la izquierda."""
    def f(x, y):
        return tuple((a[i] * (1 - x) + b[i] * x) * (1 - y) + (d[i] * (1 - x) + c[i] * x) * y for i in (0, 1))
    return f


def hexagon(x, y, r, flat=False): return [(x + r * sin(k * pi / 3 + (pi / 6 if flat else 0)), y - r * cos(k * pi / 3 + (pi / 6 if flat else 0))) for k in range(6)]


def crosses(i, x, y, w, ink, red=RED):
    """El emblema de los Cazadores: dos equis y un rombo rojo en medio."""
    h = w * .56
    i.line([(x - w, y - h), (x - w * .22, y + h)], 1.3, ink, bevel=0).line([(x - w * .22, y - h), (x - w, y + h)], .8, ink, bevel=0)
    i.line([(x + w * .22, y - h), (x + w, y + h)], 1.3, ink, bevel=0).line([(x + w, y - h), (x + w * .22, y + h)], .8, ink, bevel=0)
    i.poly([(x, y - h * 1.15), (x + w * .36, y), (x, y + h * 1.15), (x - w * .36, y)], red, bevel=.6)


# ── Lo que lleva encima un Cazador ────────────────────────────────────────────

@icon()
def hunter_card(i):
    i.tilt(-12).rect(6.6, 1.8, 25.4, 30.2, (244, 246, 250), 1.6, bevel=.8)
    i.rect(8.2, 3.4, 23.8, 16.4, BLACK, bevel=0).rect(9.4, 4.6, 22.6, 13.4, (250, 250, 252), bevel=0)
    crosses(i, 16, 9, 5.4, BLACK)
    i.rect(8.2, 16.4, 23.8, 19, (186, 192, 204), bevel=0).poly([(8.2, 19), (12, 16.4), (17, 16.4), (13.2, 19)], (226, 230, 238), bevel=0)
    i.rect(8.2, 19, 23.8, 28.6, (128, 196, 238), bevel=0, down=(206, 236, 252))
    i.line([(10.2, 21.4), (21.6, 21.4)], 1.3, BLACK, bevel=0).line([(10.2, 24.2), (20, 24.2)], .9, (58, 92, 128), bevel=0).line([(10.2, 26.6), (17.4, 26.6)], .9, (58, 92, 128), bevel=0)


@icon()
def exam_sheet(i):
    ink = (150, 112, 66)
    i.tilt(-9).rect(6.4, 2, 25.6, 30, (246, 226, 176), 1.2, bevel=1).poly([(20.4, 2), (25.6, 7.2), (20.4, 7.2)], (208, 172, 110), bevel=.6)
    # Una aguja que señala, donde otros papeles llevan la foto; tres casillas, dos ya tachadas, y el sello.
    i.ell(13, 9.6, 5, (52, 74, 122), bevel=.9).ell(13, 9.6, 3.7, (226, 238, 250), bevel=0)
    i.poly([(16.2, 6.4), (14.2, 10.8), (11.8, 8.4)], RED, bevel=0).poly([(9.8, 12.8), (14.2, 10.8), (11.8, 8.4)], (96, 112, 150), bevel=0)
    for k, y in enumerate((17.4, 21.4, 25.4)):
        i.rect(8.4, y - 1.4, 11.2, y + 1.4, ink, bevel=0).rect(9, y - .8, 10.6, y + .8, (255, 246, 220), bevel=0).line([(13, y), (22.6 if k < 2 else 17.4, y)], 1.1, ink, bevel=0)
        if k < 2: i.line([(8.6, y - .4), (9.8, y + 1), (12.4, y - 2.6)], 1.2, (44, 168, 74), bevel=0)
    i.ell(21.6, 25.6, 3.5, RED, bevel=1.3).poly([(21.6, 23.4), (23, 25.6), (21.6, 27.8), (20.2, 25.6)], (255, 196, 180), bevel=0)


@icon()
def paper_doll(i):
    # El que da Kalluto: una hoja doblada y recortada, con los brazos abiertos y una oreja atenta.
    paper, fold = (246, 244, 236), (206, 200, 214)
    i.tilt(-8).poly([(13, 11), (19, 11), (20, 14), (29, 13), (28.4, 19), (20.6, 19), (24.4, 30), (17.6, 30), (16, 23), (14.4, 30), (7.6, 30), (11.4, 19), (3.6, 19), (3, 13), (12, 14)], paper, bevel=1.1)
    i.ell(16, 7, 5.4, paper, bevel=1.2)
    i.poly([(16, 12), (20, 14), (20.6, 19), (16, 23)], fold, bevel=0).line([(4.4, 16), (27.6, 16)], .7, fold, bevel=0)
    i.line([(13, 7), (14.6, 7)], 1.1, (88, 58, 128), bevel=0).line([(17.4, 7), (19, 7)], 1.1, (88, 58, 128), bevel=0)
    i.line([(13.4, 14.4), (16, 17), (18.6, 14.4)], 1.1, (150, 84, 236), bevel=0)


@icon(halo=(255, 206, 90))
def hunter_license_gold(i):
    i.tilt(-12).rect(7, 2.6, 25, 29.4, (250, 196, 62), 1.6, bevel=1.2)
    i.rect(8.6, 4.2, 23.4, 16, (74, 44, 20), bevel=0).rect(9.8, 5.4, 22.2, 13.4, (255, 232, 150), bevel=0)
    crosses(i, 16, 9.4, 5, (74, 44, 20))
    i.rect(8.6, 16, 23.4, 18.6, (206, 140, 34), bevel=0).poly([(9, 18.6), (12.6, 16), (17, 16), (13.4, 18.6)], (255, 236, 160), bevel=0)
    i.line([(10.6, 21.2), (21.2, 21.2)], 1.3, (122, 74, 20), bevel=0).line([(10.6, 24), (19.6, 24)], .9, (166, 106, 24), bevel=0).line([(10.6, 26.4), (16.6, 26.4)], .9, (166, 106, 24), bevel=0)
    i.spark(21.6, 25.4, 2.4)


@icon()
def hunter_phone(i):
    i.tilt(9).line([(21.8, 1.6), (21.8, 6)], 1.6, STEEL, bevel=.6).ell(21.8, 1.9, 1.3, GOLD, bevel=.6)
    i.rect(7.6, 3.6, 24.4, 30.2, (62, 66, 92), 3.4, bevel=1.8)
    i.line([(13.4, 5.7), (18.6, 5.7)], .9, BLACK, bevel=0)
    i.rect(9.4, 7.2, 22.6, 24.4, (18, 24, 44), .8, bevel=0).rect(10.2, 8, 21.8, 23.6, (96, 226, 244), bevel=0, down=(34, 104, 190))
    # El mapa, con el camino y a dónde vas.
    i.poly([(10.2, 18.4), (14, 16.4), (17.6, 19.4), (21.8, 17), (21.8, 23.6), (10.2, 23.6)], (38, 148, 120), bevel=0)
    for x, y in ((11.8, 21.4), (14.2, 20.2), (16.4, 18)): i.ell(x, y, .75, WHITE, bevel=0)
    i.poly([(16.2, 12.4), (20.2, 12.4), (18.2, 17.2)], RED, bevel=0).ell(18.2, 11.8, 2.5, RED, bevel=0).ell(18.2, 11.8, 1, WHITE, bevel=0)
    i.line([(11.4, 9.4), (14, 9.4)], .9, WHITE, bevel=0)
    i.ell(16, 27.2, 1.7, GOLD, bevel=.8)


@icon()
def hunter_computer(i):
    i.rect(4, 2.2, 28, 20.4, (74, 80, 104), 1.8, bevel=1.4).rect(5.8, 4, 26.2, 18.4, (16, 22, 40), bevel=0).rect(6.4, 4.6, 25.6, 17.8, (34, 62, 120), bevel=0, down=(20, 34, 74))
    # Los contratos, uno por renglón, y el emblema de la Asociación.
    i.rect(7.4, 5.6, 15.8, 11.4, (240, 244, 250), bevel=0); crosses(i, 11.6, 8.5, 3.5, BLACK)
    for y, c in ((6.4, (120, 240, 160)), (9, (120, 240, 160)), (11.6, (255, 206, 90)), (14.2, (120, 220, 250)), (16.4, (120, 220, 250))):
        x = 17.4 if y < 12 else 7.8
        i.ell(x + .4, y, .7, c, bevel=0).line([(x + 2.4, y), (24.4 if y < 14 else 21, y)], .9, light(c, .3), bevel=0)
    i.poly([(4.2, 20.4), (27.8, 20.4), (31, 28.4), (1, 28.4)], (150, 160, 182), bevel=.8).poly([(1, 28.4), (31, 28.4), (30.4, 30), (1.6, 30)], (92, 100, 124), bevel=0)
    for r, y in enumerate((21.9, 23.7, 25.5)):
        w = 10.4 + r * .8
        for k in range(8): i.line([(16 - w + k * w * 2 / 7.6, y), (16 - w + (k + .58) * w * 2 / 7.6, y)], 1.05, (48, 54, 76), bevel=0)
    i.poly([(13, 26.6), (19, 26.6), (19.3, 28), (12.7, 28)], (112, 122, 146), bevel=0)


@icon()
def hunter_profile(i):
    i.rect(5, 3.4, 27, 30.6, (146, 92, 50), 1.8, bevel=1.4).rect(7, 6.2, 25, 28.8, CREAM, bevel=.6)
    i.rect(8.4, 9, 15.4, 17.2, (70, 128, 196), bevel=0, down=(120, 184, 232)).ell(11.9, 12, 1.9, (44, 40, 62), bevel=0).poly([(8.8, 17.2), (9.6, 14.8), (14.2, 14.8), (15, 17.2)], (44, 40, 62), bevel=0)
    for y, x in ((10.2, 23.4), (12.8, 22), (15.4, 23.4)): i.line([(17.4, y), (x, y)], 1, (112, 88, 74), bevel=0)
    for y, x in ((20, 23), (22.6, 21), (25.2, 16.6)): i.line([(9, y), (x, y)], 1, (112, 88, 74), bevel=0)
    i.ell(21.4, 25, 2.9, RED, bevel=0).ell(21.4, 25, 1.9, CREAM, bevel=0).star(21.4, 25, 1.9, RED, 4, .5, bevel=0)
    i.rect(11, 2.2, 21, 6.8, STEEL, 1.2, bevel=1).ell(16, 2.6, 2.2, STEEL, bevel=.8).ell(16, 2.8, .9, (74, 60, 60), bevel=0)


@icon()
def nen_book(i):
    cover, spine = (128, 30, 48), (88, 18, 36)
    i.poly([(4.6, 5), (21, 1.8), (27.4, 4.4), (10, 8.2)], CREAM, bevel=0)
    for k in (.3, .62): i.line([(4.6 + 5.4 * k, 5 + 3.2 * k), (21 + 6.4 * k, 1.8 + 2.6 * k)], .5, (190, 170, 134), bevel=0)
    i.poly([(4.6, 5), (10, 8.2), (10.8, 30.6), (6, 26.8)], spine, bevel=.9)
    i.line([(5.6, 10), (9.8, 12.6)], .9, GOLD, bevel=0).line([(6.1, 21.6), (10.2, 24.6)], .9, GOLD, bevel=0)
    f = quad((10, 8.2), (27.4, 4.4), (26.2, 26.8), (10.8, 30.6))
    i.poly([f(0, 0), f(1, 0), f(1, 1), f(0, 1)], cover, bevel=1.2)
    i.skew(f).poly([(.08, .08), (.92, .08), (.92, .4), (.08, .4)], GOLD, bevel=0).poly([(.14, .12), (.86, .12), (.86, .36), (.14, .36)], (250, 242, 214), bevel=0)
    for p in ([(.2, .18), (.44, .17)], [(.32, .14), (.3, .25), (.21, .33)], [(.32, .24), (.43, .33)], [(.55, .17), (.82, .17)], [(.6, .25), (.8, .24)], [(.69, .17), (.68, .33), (.57, .33)], [(.7, .26), (.82, .33)]): i.line(p, .9, BLACK, bevel=0)
    # La mano.
    hand = (240, 58, 54)
    for a, b in (((.36, .72), (.27, .52)), ((.47, .7), (.45, .47)), ((.6, .7), (.64, .48)), ((.71, .74), (.83, .56))): i.line([a, b], 1.55, hand, bevel=0)
    i.line([(.36, .84), (.13, .73)], 1.6, hand, bevel=0).poly([(.31, .7), (.74, .7), (.75, .84), (.65, .95), (.43, .95), (.31, .84)], hand, bevel=0)
    i.line([(.44, .78), (.62, .84)], .8, (150, 26, 40), bevel=0)


@icon()
def card_book(i):
    cover = (74, 54, 142)
    i.poly([(3.4, 22.4), (24.4, 26), (24.8, 30.6), (3.6, 26.8)], (54, 38, 108), bevel=0).poly([(4.4, 23.4), (25, 26.8), (25.2, 29.2), (4.6, 25.8)], CREAM, bevel=0)
    i.line([(4.6, 24.8), (25, 28.2)], .5, (190, 170, 134), bevel=0)
    f = quad((7.6, 1.6), (28.8, 4.8), (24.6, 26.4), (3.4, 22.8))
    i.poly([f(0, 0), f(1, 0), f(1, 1), f(0, 1)], cover, bevel=1.4)
    i.skew(f).poly([(.08, .07), (.92, .07), (.92, .93), (.08, .93)], GOLD, bevel=0).poly([(.12, .11), (.88, .11), (.88, .89), (.12, .89)], dark(cover, .25), bevel=0)
    for x, y in ((0, 0), (1, 0), (1, 1), (0, 1)):
        s, t = (1 if x == 0 else -1), (1 if y == 0 else -1)
        i.poly([(x, y), (x + s * .27, y), (x, y + t * .24)], GOLD, bevel=.7)
    # Una carta en la tapa.
    i.poly([(.3, .2), (.7, .2), (.7, .8), (.3, .8)], (250, 244, 224), bevel=0).poly([(.35, .25), (.65, .25), (.65, .75), (.35, .75)], TEAL, bevel=0, down=(26, 104, 140))
    x, y = f(.5, .5)
    i.tilt(0).star(x, y, 4, (255, 232, 120), 4, .42, bevel=0)
    x, y = f(1, .5)
    i.rect(x - 2.2, y - 2.6, x + 2, y + 2.6, GOLD, 1, bevel=.9).ell(x - .1, y, 1.3, (90, 255, 230), bevel=0)


@icon()
def jenny(i):
    edge = (96, 48, 18)
    i.ell(16, 16, 14.8, GOLD, bevel=2.2, k=1).ell(16, 16, 12, edge, bevel=0).ell(16, 16, 11.4, (246, 190, 74), bevel=0, down=(208, 132, 34))
    for k in range(8): i.ell(16 + 13.4 * sin(k * pi / 4 + pi / 8), 16 - 13.4 * cos(k * pi / 4 + pi / 8), .9, light(GOLD, .75), bevel=0)
    # La granada, con su corona, y la espada delante.
    i.poly([(20, 13.4), (21.4, 9.6), (26, 9.4), (25, 13), (22, 15)], (106, 204, 74), bevel=.8, rim=edge)
    i.ell(16, 18.6, 7.2, (222, 32, 58), 6.7, bevel=2.8, k=1, rim=edge)
    i.poly([(11.4, 13.4), (10.4, 9.8), (12.9, 11.4), (13.4, 9.4), (14.6, 12.8)], (240, 70, 66), bevel=.5, rim=edge).ell(11.6, 17, 1.4, (255, 190, 190), bevel=0)
    for x, y in ((20, 17.4), (20.6, 20.2), (18.8, 22.4)): i.ell(x, y, .85, (255, 120, 120), bevel=0)
    i.poly([(14.6, 9), (17.4, 9), (17.4, 24.6), (16, 28), (14.6, 24.6)], (226, 232, 252), bevel=.8, rim=edge)
    i.line([(16, 4.8), (16, 8.6)], 2, (134, 66, 50), bevel=.6, rim=edge).line([(12.2, 8.8), (19.8, 8.8)], 1.6, (255, 240, 170), bevel=.6, rim=edge).ell(16, 4.8, 1.3, (255, 240, 170), bevel=.5)


@icon()
def silver_cup_leaf(i):
    glass, water = (206, 224, 238), (46, 190, 230)
    i.ell(16, 28.2, 8.4, STEEL, 2.3, bevel=1).line([(16, 21), (16, 27.4)], 2.6, STEEL, bevel=1).ell(16, 23.6, 2.1, STEEL, 1.5, bevel=.8)
    bowl = [(4.6, 7.4), (27.4, 7.4), (26.6, 13.6), (23.6, 18.6), (19, 21.6), (13, 21.6), (8.4, 18.6), (5.4, 13.6)]
    i.poly(bowl, glass, bevel=1.4).poly([(6.2, 9), (25.8, 9), (25, 13.4), (22.4, 17.6), (18.4, 20.2), (13.6, 20.2), (9.6, 17.6), (7, 13.4)], (96, 222, 244), bevel=0, down=(26, 126, 204))
    i.poly([(7.6, 10.6), (9.6, 10.6), (10, 14), (12.4, 17.4), (11, 17), (8.4, 13.8)], (214, 250, 255), bevel=0)
    for x, y in ((20.4, 15.2), (17.4, 17.8), (22.6, 12.6)): i.ell(x, y, .8, (206, 248, 255), bevel=0)
    i.ell(16, 7.4, 11.4, STEEL, 2.9, bevel=.9).ell(16, 7.5, 9.7, water, 1.9, bevel=0)
    # La hoja, flotando.
    i.poly([(9.8, 7.6), (12.4, 3.6), (17.4, 1.8), (23, 3), (21, 6.6), (16, 8.6)], (104, 200, 72), bevel=1).line([(10.6, 7.2), (20.4, 3.8)], .8, (48, 122, 48), bevel=0)


# ── Objetos de Nen ────────────────────────────────────────────────────────────

def shard(i, base, tip, w, color, lean=0.0):
    """Un cristal en bruto: dos caras y la punta."""
    (x0, y0), (x1, y1) = base, tip
    dx, dy = x1 - x0, y1 - y0
    n = (dx * dx + dy * dy) ** .5
    ux, uy, px, py = dx / n, dy / n, -dy / n * w, dx / n * w
    sx, sy = x0 + ux * n * .72, y0 + uy * n * .72
    left, right = ([(x0 - px, y0 - py), (sx - px, sy - py)], [(x0 + px, y0 + py), (sx + px, sy + py)])
    if left[0][0] > right[0][0]: left, right = right, left
    ridge = (x0 + (left[0][0] - x0) * .1 + lean, y0), (sx + (left[1][0] - sx) * .1 + lean, sy)
    i.poly([left[0], left[1], ridge[1], ridge[0]], light(color, .32), bevel=0).poly([ridge[0], ridge[1], right[1], right[0]], dark(color, .28), bevel=0)
    i.poly([left[1], (x1, y1), ridge[1]], light(color, .72), bevel=0).poly([ridge[1], (x1, y1), right[1]], color, bevel=0)


@icon()
def raw_nen_crystal(i):
    shard(i, (9, 23), (4.4, 10.6), 2.8, (236, 88, 24)); shard(i, (22, 23), (27.6, 9.4), 3, (236, 88, 24)); shard(i, (15.4, 25), (16.4, 1.8), 4.6, ORANGE)
    i.poly([(3, 27), (5.4, 21.8), (10, 23.6), (13.4, 20.8), (17.6, 24), (21.6, 20.6), (25, 23), (28.6, 22.4), (29.6, 27.4), (25, 30.4), (8, 30.4)], (116, 108, 112), bevel=1.6)
    i.poly([(9, 25.4), (12, 24.6), (13, 27), (10, 28)], (158, 150, 152), bevel=0).poly([(20, 27), (24, 25.6), (25, 28), (21.6, 29)], (78, 70, 80), bevel=0)


@icon(halo=(176, 92, 250))
def nen_gem(i):
    c = ORANGE
    a, b, d, e, f, g = (3.6, 11.6), (9.4, 4.4), (22.6, 4.4), (28.4, 11.6), (16, 29), (16, 4.4)
    p, q = (11, 11.6), (21, 11.6)
    i.poly([a, b, p], light(c, .55), bevel=0).poly([b, g, p], light(c, .82), bevel=0).poly([g, q, p], light(c, .4), bevel=0).poly([g, d, q], light(c, .6), bevel=0).poly([d, e, q], light(c, .1), bevel=0)
    i.poly([a, p, f], light(c, .22), bevel=0).poly([p, q, f], c, bevel=0).poly([q, e, f], dark(c, .34), bevel=0)
    i.poly([p, (14.4, 11.6), f], light(c, .3), bevel=0).line([(6.4, 13.4), (13, 23.6)], .8, light(c, .75), bevel=0)
    i.spark(10.4, 8.6, 3)


@icon(halo=(176, 92, 250))
def refined_nen_crystal(i):
    i.gem([(10.4, 2.6), (21.6, 2.6), (27.4, 9), (27.4, 23), (21.6, 29.4), (10.4, 29.4), (4.6, 23), (4.6, 9)], ORANGE, k=.64)
    i.poly([(16, 7.6), (21.4, 16), (16, 24.4), (10.6, 16)], GOLD, bevel=.7).gem([(16, 9.8), (20, 16), (16, 22.2), (12, 16)], (30, 206, 160), k=.45)
    for x, y in ((9, 8), (23, 8), (23, 24), (9, 24)): i.poly([(x, y - 1.9), (x + 1.7, y), (x, y + 1.9), (x - 1.7, y)], (80, 240, 200), bevel=0)
    i.spark(12, 6.6, 2.4)


@icon()
def aura_gem(i):
    i.gem([(16 + 13.6 * sin(k * pi / 4 + pi / 8), 16 - 13.6 * cos(k * pi / 4 + pi / 8)) for k in range(8)], TEAL, k=.56)
    i.star(16, 16, 5.6, (206, 255, 250), 4, .34, bevel=0).spark(8.6, 8.4, 2.2)


@icon(halo=(176, 92, 250))
def aura_core(i):
    i.poly(hexagon(16, 16, 14.6), (112, 98, 164), bevel=2, k=1).poly(hexagon(16, 16, 10.6), (40, 24, 72), bevel=0)
    for x, y in hexagon(16, 16, 12.6): i.ell(x, y, 1.5, GOLD, bevel=.7)
    i.ell(16, 16, 8.4, (150, 60, 200), bevel=0).ell(16, 16, 7.6, ORANGE, bevel=3, k=1.1).ell(16, 16, 4.6, (255, 196, 84), bevel=0).ell(15, 14.8, 2.5, (255, 250, 220), bevel=0)


@icon(halo=(176, 92, 250))
def nen_essence(i):
    i.poly([(16, 1.6), (19.6, 7), (20.4, 10.4), (23.2, 7.4), (26.4, 14), (27, 20), (24, 26.4), (18.6, 29.8), (13, 29.8), (7.6, 26.4), (5, 20.4), (6, 13.6), (9, 9), (10.6, 12.6), (13.4, 8)], VIOLET, bevel=1.8)
    i.poly([(16.6, 8.6), (18.6, 13.6), (21.4, 12.4), (23, 18.4), (21.6, 24), (17.6, 27.4), (13.6, 27.2), (9.8, 23.6), (9.2, 18), (11.4, 15.2), (13.4, 15.4)], (255, 136, 70), bevel=0)
    i.poly([(16.4, 15), (19.4, 19.4), (19.4, 23.4), (16.4, 26), (13.2, 24), (12.6, 20.4)], (255, 226, 120), bevel=0).ell(16.2, 22.6, 1.9, WHITE, bevel=0)


@icon(halo=(90, 214, 246))
def aura_vial(i):
    i.rect(12.6, 2, 19.4, 6.4, (164, 108, 62), 1, bevel=1)
    i.rect(12.8, 6, 19.2, 12, (206, 226, 238), bevel=1).rect(9.4, 10.4, 22.6, 29.8, (206, 226, 238), 4.6, bevel=1.6)
    i.rect(11, 15, 21, 28.2, (84, 226, 250), 3.4, bevel=0, down=(30, 118, 214)).ell(16, 15.2, 5, (186, 250, 255), 1.1, bevel=0)
    i.line([(12, 13.4), (12, 24)], 1.1, WHITE, bevel=0)
    for x, y, r in ((17, 19, .9), (19, 23, .8), (15, 25, .8)): i.ell(x, y, r, (214, 252, 255), bevel=0)
    i.rect(11.6, 8.4, 20.4, 10.4, GOLD, .8, bevel=.6)


@icon()
def chain_jail_link(i):
    i.tilt(-45)
    for x in (4.4, 27.6): i.arc(x, 16, 6, 3, STEEL, ry=4.2, bevel=1.2, k=1)
    i.arc(16, 16, 6.8, 3.2, light(STEEL, .15), ry=4.4, bevel=1.2, k=1)
    i.arc(4.4, 16, 6, 3, STEEL, -75, 0, ry=4.2, bevel=1.2, k=1).arc(27.6, 16, 6, 3, STEEL, 105, 180, ry=4.2, bevel=1.2, k=1)


@icon()
def conjure_blueprint(i):
    paper, ink = (44, 104, 196), (222, 240, 255)
    i.tilt(-8).rect(5, 5, 27, 27, paper, bevel=.8, down=(32, 78, 160))
    for k in range(1, 5): i.line([(5 + k * 4.4, 6), (5 + k * 4.4, 26)], .45, (84, 142, 222), bevel=0).line([(6.6, 5 + k * 4.4), (25.4, 5 + k * 4.4)], .45, (84, 142, 222), bevel=0)
    i.arc(16, 16, 7, .9, (150, 200, 250), bevel=0)
    i.line([(20.8, 9.6), (12.4, 20)], 2.4, ink, bevel=0).line([(20.4, 10.2), (13.2, 19.2)], .8, paper, bevel=0).line([(10.6, 17), (15.4, 21)], 1.3, ink, bevel=0).line([(12.4, 20), (10.2, 22.8)], 1.5, ink, bevel=0)
    for x in (4.6, 27.4): i.rect(x - 2, 3.6, x + 2, 28.4, (92, 156, 234), 1.8, bevel=1.4)


@icon()
def press_blueprint(i):
    paper, ink, copper = (232, 208, 158), (88, 58, 44), (226, 122, 70)
    # Enrollado por los dos lados, con la Prensa dibujada: el marco, el pistón y lo que sale de debajo.
    i.tilt(8).rect(5, 5, 27, 27, paper, bevel=.8, down=(208, 176, 122))
    for x in (9.4, 22.6): i.line([(x, 8), (x, 24.6)], 1.7, ink, bevel=0)
    i.rect(8, 6.8, 24, 9.8, ink, bevel=0).rect(14.4, 9.6, 17.6, 14.2, (142, 104, 78), bevel=0)
    i.rect(11, 13.8, 21, 17.6, copper, bevel=1).rect(7.8, 22, 24.2, 25.2, ink, bevel=0)
    i.poly(hexagon(16, 20, 2.3), (255, 186, 62), bevel=.7)
    for y in (3.9, 28.1): i.rect(3.4, y - 2, 28.6, y + 2, (204, 158, 92), 1.8, bevel=1.4).rect(14.4, y - 2, 17.6, y + 2, (176, 52, 44), bevel=.8)


@icon(halo=(196, 160, 255))
def nen_cuffs(i):
    steel, lit = (150, 158, 178), (178, 120, 255)
    # Dos argollas y la cadena entre ellas, con el sello que no deja salir el aura.
    i.arc(9.6, 11, 6.4, 3.4, steel, bevel=1.5).arc(22.4, 21, 6.4, 3.4, steel, bevel=1.5)
    i.arc(9.6, 11, 6.4, .9, lit, bevel=0).arc(22.4, 21, 6.4, .9, lit, bevel=0)
    for x, y in ((14.2, 14.6), (16, 16), (17.8, 17.4)): i.ell(x, y, 1.9, dark(steel, .15), 1.5, bevel=.6)
    for x, y in ((5.2, 6.2), (26.8, 25.8)): i.rect(x - 2.3, y - 2.3, x + 2.3, y + 2.3, dark(steel, .3), 1, bevel=.9).ell(x, y, .9, lit, 1.1, bevel=0)


@icon(halo=(150, 84, 224))
def willful_blade(i):
    steel, vein, bone = (74, 66, 100), (196, 92, 255), (232, 222, 200)
    # Una hoja oscura con las venas encendidas; en la guarda, un ojo que mira y una boca que ya ha empezado a morder.
    i.tilt(45)
    i.poly([(16, -4.4), (19, 0), (18.8, 16), (13.2, 16), (13, 0)], steel, bevel=1.5)
    i.line([(16, -1.4), (15.2, 2.4), (16.7, 6.4), (15.3, 10.4), (16, 14.4)], 1.4, vein, bevel=0)
    for y, s in ((3, 1), (7.4, -1), (11.4, 1)): i.line([(16, y), (16 + s * 2.4, y - 1.8)], .9, vein, bevel=0)
    for k in range(4): i.poly([(10 + k * 3.2, 16.4), (12.6 + k * 3.2, 16.4), (11.3 + k * 3.2, 12.8)], bone, bevel=.4)
    i.poly([(7.4, 15.6), (24.6, 15.6), (26, 12.8), (24.4, 20.6), (19.4, 22.2), (12.6, 22.2), (7.6, 20.6), (6, 12.8)], dark(steel, .2), bevel=1.4)
    i.ell(16, 18.6, 4.4, bone, 2.7, bevel=.5).ell(16, 18.6, 2.3, vein, 2.4, bevel=0).ell(16, 18.6, .85, (20, 8, 30), 2, bevel=0)
    i.rect(14.5, 22, 17.5, 30.4, (120, 66, 72), 1, bevel=1)
    for y in (24.4, 27, 29.6): i.line([(14.5, y), (17.5, y - 1.2)], .9, (52, 26, 40), bevel=0)
    i.ell(16, 32, 2.3, light(steel, .15), bevel=1)


@icon()
def scented_rag(i):
    cloth = (178, 142, 96)
    # Un jirón de camisa atado por el medio, con las puntas deshilachadas, y el olor subiendo.
    i.poly([(3, 12), (9, 10), (15.4, 15.6), (13, 20.4), (7, 24.6), (2.4, 21.4), (5, 17.6)], cloth, bevel=1.5)
    i.poly([(16.6, 15.6), (23, 11.4), (29.4, 14), (27.4, 18.6), (30, 23), (24, 26), (18.6, 20.4)], dark(cloth, .1), bevel=1.5)
    i.poly([(13, 20), (16, 18.6), (19.4, 20), (21.6, 28), (17.4, 26.6), (14.6, 30.4), (11, 27)], dark(cloth, .22), bevel=1.3)
    for a, b in (((6, 13.4), (11.4, 17.2)), ((6.4, 20.6), (11, 18.6)), ((21, 15.4), (26, 15.6)), ((21.4, 19.6), (25.4, 22.4)), ((16, 22), (15.4, 27))): i.line([a, b], .9, dark(cloth, .4), bevel=0)
    i.ell(16, 17.6, 3.8, light(cloth, .16), 3.4, bevel=1.3).line([(14.2, 15.8), (17.8, 19.4)], .9, dark(cloth, .4), bevel=0)
    for x, h in ((10.4, 2.6), (16.4, .8), (22.4, 3.2)): i.line([(x, h + 7.4), (x + 1.7, h + 5), (x, h + 2.6), (x + 1.7, h)], 1.4, (150, 214, 132), bevel=0)


@icon(halo=(150, 130, 220))
def raven_feather(i):
    black, blue = (52, 46, 74), (92, 104, 176)
    # Una pluma de cuervo, con el cañón claro y el brillo azul de un lado. Un par de barbas sueltas.
    i.tilt(38).poly([(16, .6), (19.6, 5), (21, 11), (20.4, 17.6), (18, 23.2), (16, 25.6)], blue, bevel=1.2, down=black)
    i.poly([(16, .6), (12.8, 5.4), (11.4, 11.6), (12, 18), (14, 23), (16, 25.6)], black, bevel=1.2)
    for y, w in ((8.6, 4.6), (13.4, 4.8), (18, 4)): i.line([(16, y + 2.4), (16 + w * .8, y - .6)], .7, dark(blue, .35), bevel=0).line([(16, y + 2.4), (16 - w * .8, y - .4)], .7, light(black, .22), bevel=0)
    i.cut(lambda h: h.poly([(21.4, 13.4), (17.4, 16), (21.6, 15.4)], WHITE)).cut(lambda h: h.poly([(10.8, 17.2), (14.6, 20), (11.4, 19.6)], WHITE))
    i.line([(16, 3), (16, 31)], 1.1, (222, 216, 236), bevel=0)


@icon(halo=(150, 130, 220))
def raven_medallion(i):
    silver, wing = (196, 204, 222), (40, 34, 58)
    # Plata gastada con un ala negra, y la cadena de la que no se separaba.
    i.arc(16, 9.4, 9.6, 1.9, dark(silver, .3), 190, 350, ry=8.4, bevel=.8)
    for a in range(200, 350, 22): i.ell(16 + 9.6 * cos(a * pi / 180), 9.4 + 8.4 * sin(a * pi / 180), 1.15, silver, bevel=.5)
    i.ell(16, 19.4, 11.2, silver, bevel=1.8).ell(16, 19.4, 8.7, dark(silver, .22), bevel=0, down=dark(silver, .08))
    # La misma ala de la marca (art_templates/marks), en pequeño: las plumas largas y el hueso encima.
    for k in range(5):
        t, a = k / 4, (176 - 72 * k / 4) * pi / 180
        x, y, l = 15.4 + 5.8 * t, 15.8 + 6.4 * t ** 1.5, 7.6 - 2.4 * t
        i.line([(x, y), (x + l * cos(a), y + l * sin(a))], 2.2, wing if k % 2 == 0 else light(wing, .2), bevel=0)
    i.line([(21.8, 23.6), (20.8, 19), (18, 16), (14.6, 15)], 1.9, wing, bevel=0).spark(22.8, 12.8, 1.9)


@icon(halo=(196, 160, 255))
def nen_bandages(i):
    cloth = (238, 230, 214)
    i.poly([(13, 22.4), (21, 24.6), (27, 23), (30, 25.4), (29, 29.4), (23, 29.2), (15, 29.8), (9, 27)], cloth, bevel=1.2)
    for x, y in ((18.4, 27), (22, 26.8), (25.6, 26.2)): i.line([(x, y - .9), (x + .5, y + .9)], .9, VIOLET, bevel=0)
    i.ell(19.4, 12.8, 10, dark(cloth, .22), 10.6, bevel=1.6).poly([(12, 4.4), (19.4, 2.2), (19.4, 23.4), (12, 25.4)], cloth, bevel=0).ell(12, 15, 9.6, cloth, 10.6, bevel=1.4)
    i.arc(12, 15, 6.8, .9, (184, 168, 144), ry=7.6, bevel=0).arc(12, 15, 4.2, .9, (184, 168, 144), ry=4.8, bevel=0).ell(12, 15, 1.9, (92, 70, 90), 2.3, bevel=0)
    i.line([(24.4, 6), (26.6, 11)], 1, VIOLET, bevel=0).line([(27.2, 13), (26.6, 17.4)], 1, VIOLET, bevel=0)


@icon()
def nen_dice(i):
    c, top, l, r = (218, 36, 48), quad((16, 1.8), (29, 8.4), (16, 15), (3, 8.4)), quad((3, 8.4), (16, 15), (16, 30.2), (3, 23.4)), quad((16, 15), (29, 8.4), (29, 23.4), (16, 30.2))
    for f, k in ((top, light(c, .34)), (l, c), (r, dark(c, .32))): i.poly([f(0, 0), f(1, 0), f(1, 1), f(0, 1)], k, bevel=0)
    i.line([l(.03, .02), l(1, .02), r(.97, .02)], .8, light(c, .62), bevel=0).line([l(1, 0), l(1, .97)], .7, light(c, .3), bevel=0)
    for f, spots, k in ((top, [(.5, .5)], 1), (l, [(.26, .24), (.5, .5), (.74, .76)], .8), (r, [(.27, .24), (.73, .24), (.27, .76), (.73, .76), (.5, .5)], .7)):
        for x, y in spots: i.skew(f).ell(x, y, .16 if f is top else .1, mix(c, WHITE, k), bevel=0)
    i.tilt(0)


@icon()
def nen_pistol(i):
    steel, grip, glow = (132, 146, 172), (62, 52, 74), (84, 236, 130)
    i.poly([(17.4, 15.4), (26.4, 15.4), (29.4, 27.6), (28, 29.4), (21.6, 29.4), (20.4, 28)], grip, bevel=1.4)
    for k in range(4): i.line([(21.4 + k * .6, 19 + k * 2.4), (26.4 + k * .5, 19 + k * 2.4)], .8, dark(grip, .5), bevel=0)
    i.arc(15.6, 17.8, 4.2, 1.7, steel, -10, 190, bevel=.7).line([(16.2, 16), (15.6, 19.6)], 1.3, STEEL, bevel=0)
    i.rect(2.4, 10.8, 27.8, 17, dark(steel, .24), 1, bevel=1).rect(1.8, 6.4, 28.4, 13.4, steel, 1.4, bevel=1.4)
    i.rect(1.6, 8.6, 3.2, 11.4, (30, 26, 42), bevel=0).rect(3.6, 4.8, 5.8, 6.8, steel, bevel=.5).rect(25, 4.6, 27.6, 6.8, steel, bevel=.5)
    i.line([(7, 9.9), (17, 9.9)], 1.7, glow, bevel=0).line([(7, 9.6), (17, 9.6)], .6, (226, 255, 232), bevel=0)
    for x in (21, 23, 25): i.line([(x, 8), (x, 12)], .8, dark(steel, .55), bevel=0)


@icon()
def phantom_brooch(i):
    i.ell(16, 16, 14.6, STEEL, bevel=2, k=1).ell(16, 16, 11.8, (36, 28, 52), bevel=0)
    for k in range(4): i.ell(16 + 13.2 * sin(k * pi / 2 + pi / 4), 16 - 13.2 * cos(k * pi / 2 + pi / 4), 1.1, light(STEEL, .7), bevel=0)
    web = (232, 236, 248)
    for s in (-1, 1):
        for p in ([(2, 15), (6, 11.4), (5.4, 7.4)], [(2.4, 16), (8, 14.4), (10.2, 11.4)], [(2.4, 17.6), (8, 18.4), (10.2, 21.4)], [(2, 19), (5.6, 22), (5.2, 25.6)]):
            i.line([(16 + s * x, y) for x, y in p], 1.25, web, bevel=0)
    i.ell(16, 19.4, 3.6, web, 4.5, bevel=1.2).ell(16, 13, 2.4, web, bevel=.9).poly([(16, 16.8), (17.8, 19.4), (16, 22), (14.2, 19.4)], RED, bevel=0)


@icon(halo=(255, 222, 130))
def star_fragment(i):
    c, tips = GOLD, [(16 + (14.6 if k % 2 == 0 else 6.4) * sin(k * pi / 5), 17 - (14.6 if k % 2 == 0 else 6.4) * cos(k * pi / 5)) for k in range(10)]
    for k in range(0, 10, 2):
        i.poly([tips[k], tips[k - 1], (16, 17)], light(c, .5 if k in (0, 8) else .2), bevel=0).poly([tips[k], tips[(k + 1) % 10], (16, 17)], dark(c, .34) if k in (2, 4) else c, bevel=0)
    # Le falta un trozo.
    i.cut(lambda o: o.poly([(17.4, 33), (18.6, 24.6), (21.6, 24), (21.4, 20.6), (25, 19.8), (33, 18), (33, 33)], WHITE))
    i.poly([(23.4, 25), (27.6, 28.8), (24, 29.4)], c, bevel=.6).spark(11.6, 11.6, 2.6)


def talisman(name, color, points):
    @icon('talisman_' + name)
    def _(i):
        cord = (122, 74, 52)
        i.arc(16, 5.6, 5.4, 1.7, cord, ry=4.4, bevel=.6)
        i.poly(hexagon(16, 19, 12.4), GOLD, bevel=1.8, k=1).poly(hexagon(16, 19, 9.2), dark(color, .6), bevel=0).poly(hexagon(16, 19, 8.4), dark(color, .12), bevel=1.6)
        i.star(16, 19, 7, light(color, .5), points, .46, bevel=0).ell(16, 19, 1.9, WHITE, bevel=0)
        i.rect(13.4, 5.4, 18.6, 9, GOLD, 1.1, bevel=1)


for n, (color, points) in TYPES.items(): talisman(n, color, points)


# ── Cartas ────────────────────────────────────────────────────────────────────

def frame(name, rim, field):
    """El marco, con un color por clase de carta. El dibujo va encima, en otra capa."""
    @icon(name)
    def _(i):
        i.rect(5, 1, 27, 31, rim, 1.8, bevel=1.4, k=1).rect(7.4, 3.4, 24.6, 28.6, dark(rim, .72), bevel=0).rect(8.2, 4.2, 23.8, 27.8, light(field, .16), bevel=0, down=dark(field, .5))
        i.star(16, 16, 9.5, light(field, .3), 4, .5, bevel=0, alpha=.35)
        for x, y in ((7, 3), (25, 3), (25, 29), (7, 29)): i.poly([(x, y - 2), (x + 2, y), (x, y + 2), (x - 2, y)], light(rim, .5), bevel=0).ell(x, y, .8, light(field, .5), bevel=0)
        if name.startswith('boss'):
            for y in (2.4, 29.6): i.poly([(12, y), (16, y - 2.2), (20, y), (16, y + 2.2)], light(rim, .3), bevel=.7).ell(16, y, 1.3, (255, 70, 90), bevel=0)


frame('boss_card_frame', GOLD, (92, 30, 58))
frame('card_frame_utility', (150, 168, 200), (40, 72, 134))
frame('card_frame_beast', (112, 176, 84), (30, 84, 66))
frame('card_frame_cosmetic', (240, 132, 192), (110, 48, 122))


@icon()
def boss_emblem_illumi(i):
    for s in (1, -1):
        i.line([(16 + s * 9, 25.4), (16 - s * 6.6, 8.6)], 2.1, STEEL, bevel=.7).poly([(16 + s * 8.2, 26.4), (16 + s * 9.8, 25), (16 + s * 11.2, 28)], light(STEEL, .5), bevel=0)
        i.ball(16 - s * 7.4, 7.4, 3.7, (246, 206, 70))
    i.star(16, 18.2, 4.6, (96, 244, 232), 4, .4, bevel=0).ell(16, 18.2, 1.3, WHITE, bevel=0)


@icon()
def boss_emblem_hisoka(i):
    hat, bell = (236, 40, 132), (255, 208, 70)
    i.poly([(16, 11), (11.4, 4.4), (6.8, 5), (4.4, 10.6), (7.6, 9.6), (8.8, 14.6), (16, 16)], hat, bevel=1.3).poly([(16, 11), (20.6, 4.4), (25.2, 5), (27.6, 10.6), (24.4, 9.6), (23.2, 14.6), (16, 16)], (116, 60, 196), bevel=1.3)
    i.poly([(8.6, 12.4), (16, 10.4), (23.4, 12.4), (22.8, 20), (19.6, 25), (16, 27.4), (12.4, 25), (9.2, 20)], (252, 236, 226), bevel=1.3)
    for x in (4.8, 27.2): i.ball(x, 11.4, 2, bell)
    i.poly([(10.6, 15.6), (14.4, 17), (11.4, 17.8)], (206, 140, 20), bevel=0).poly([(21.4, 15.6), (17.6, 17), (20.6, 17.8)], (206, 140, 20), bevel=0)
    i.star(12, 20.8, 1.9, hat, 5, .45, bevel=0).poly([(20, 18.8), (21.2, 21.4), (20, 22.4), (18.9, 21.4)], (34, 170, 190), bevel=0)
    i.line([(13, 23), (16, 24.4), (19, 23)], 1, (150, 20, 60), bevel=0)


@icon()
def boss_emblem_razor(i):
    i.poly([(2.6, 29), (6, 20), (8.4, 21), (10, 12), (24, 21), (13.4, 25), (13.6, 27.6)], (240, 62, 40), bevel=1).poly([(6.6, 25.4), (9.4, 20.4), (11.4, 19), (18, 21), (11.6, 24)], (255, 186, 70), bevel=0)
    i.ell(18.8, 13.4, 8.8, (250, 244, 232), bevel=3, k=1, rim=(96, 24, 28))
    seam = (74, 96, 160)
    i.line([(10.6, 10.6), (15, 12.4), (18.8, 13.4)], 1.1, seam, bevel=0).line([(18.8, 13.4), (22, 9.4), (22.4, 5.4)], 1.1, seam, bevel=0).line([(18.8, 13.4), (20.6, 18), (19.4, 22)], 1.1, seam, bevel=0)
    i.line([(14, 6.4), (18, 9.6)], .9, (150, 166, 210), bevel=0).line([(25.4, 11), (23.4, 16.4)], .9, (150, 166, 210), bevel=0).line([(11.6, 17), (15.8, 18.4)], .9, (150, 166, 210), bevel=0)


@icon()
def boss_emblem_pouf(i):
    up, low = (168, 92, 240), (240, 124, 200)
    for s in (-1, 1):
        w = lambda *p: [(16 + s * x, y) for x, y in p]
        i.poly(w((1, 17), (4, 19), (9.6, 19.4), (10, 23.4), (6.6, 28), (3.4, 26), (1, 20)), low, bevel=1.4)
        i.poly(w((1, 16.6), (2.6, 9.6), (7.4, 4.4), (12.6, 4), (12.4, 10), (10.4, 15.6), (6, 18.6)), up, bevel=1.5)
        i.ell(16 + s * 8.4, 9.6, 2.4, GOLD, bevel=0).ell(16 + s * 8.4, 9.6, 1.1, (54, 20, 84), bevel=0).ell(16 + s * 6, 23, 1.3, (255, 226, 244), bevel=0)
        i.line([(16, 10), (16 + s * 1.6, 6.4), (16 + s * 4, 4.4)], .9, (62, 34, 60), bevel=0)
    i.line([(16, 11), (16, 24)], 2.4, (84, 48, 70), bevel=.8).ell(16, 10.6, 1.7, (84, 48, 70), bevel=.7)


def fist(i, x, y, z, skin=SKIN, thumb=1):
    """Un puño de frente: cuatro nudillos y el pulgar cruzado."""
    d = dark(skin, .62)
    i.rect(x - 6.6 * z, y - 2 * z, x + 6.8 * z, y + 7 * z, skin, 2.6 * z, bevel=1.8 * z, rim=d)
    for k, up in enumerate((-4.6, -5.8, -5.6, -4.2)): i.rect(x + (-6.8 + k * 3.5) * z, y + up * z, x + (-3.7 + k * 3.5) * z, y + 2.4 * z, light(skin, .1), 1.5 * z, bevel=1.2 * z, k=1, rim=d)
    i.poly([(x - 6.6 * z, y + 2.4 * z), (x - 3 * z, y + 1.4 * z), (x + 2.4 * z, y + 2 * z), (x + 4 * z, y + 3.8 * z), (x + 2.6 * z, y + 5.4 * z), (x - 6 * z, y + 6 * z)], light(skin, .16), bevel=1.2 * z, k=1, rim=d)


@icon()
def boss_emblem_uvogin(i):
    i.star(16, 16, 12.6, (255, 150, 40), 9, .66, bevel=.8).star(16, 16, 10, (255, 220, 100), 9, .7, bevel=0)
    fist(i, 16, 15.6, 1.05, (206, 142, 100))


@icon()
def boss_emblem_neferpitou(i):
    fur, face, edge = (212, 218, 240), (255, 230, 210), (84, 78, 122)
    for s in (-1, 1):
        i.poly([(16 + s * 2, 10), (16 + s * 8.4, 2.4), (16 + s * 11, 14)], fur, bevel=1.2, k=1).poly([(16 + s * 5.4, 9.4), (16 + s * 8, 5.8), (16 + s * 9.2, 12)], (238, 106, 140), bevel=0)
    i.ell(16, 16.6, 10.8, fur, 9.8, bevel=2, k=1).poly([(8.4, 17), (23.6, 17), (22.4, 23), (19, 26), (16, 27), (13, 26), (9.6, 23)], face, bevel=.9, rim=edge)
    i.poly([(6.4, 18.4), (6.8, 10), (16, 7), (25.2, 10), (25.6, 18.4), (23, 14.6), (21, 18.2), (18.6, 14.4), (15.6, 18), (13.4, 14.4), (10.4, 18.2), (9, 14.8)], fur, bevel=1.3, k=1)
    for s in (-1, 1): i.poly([(16 + s * 2, 20.6), (16 + s * 4, 18.8), (16 + s * 6.4, 19.4), (16 + s * 5.6, 22.2), (16 + s * 3, 22.4)], (220, 20, 40), bevel=0).line([(16 + s * 4.3, 19.4), (16 + s * 4.3, 21.8)], .9, (40, 8, 24), bevel=0)
    i.line([(13.8, 24), (16, 25), (18.2, 24)], .8, (170, 56, 74), bevel=0)


@icon()
def boss_emblem_meruem(i):
    scale = (62, 164, 98)
    # La cola, con su aguijón, alrededor de la corona.
    i.arc(16, 16, 10.4, 5, scale, 60, 318, bevel=1.7, k=1)
    for a in range(76, 316, 24): i.line([(16 + r * cos(a * pi / 180), 16 + r * sin(a * pi / 180)) for r in (8.4, 12.6)], .9, dark(scale, .5), bevel=0)
    i.poly([(20.6, 5.6), (26, 4.6), (29.4, 13.4), (22.2, 11.4)], (150, 78, 214), bevel=1.1, k=1, rim=dark(scale, .6))
    i.poly([(9.4, 20.6), (8.8, 11.6), (12.8, 14.8), (16, 9.4), (19.2, 14.8), (23.2, 11.6), (22.6, 20.6)], (252, 196, 60), bevel=1.2, k=1, rim=(70, 36, 24)).rect(9.4, 18.6, 22.6, 22, (216, 146, 36), .8, bevel=.8)
    for x, c in ((12.4, (110, 236, 150)), (16, (170, 90, 246)), (19.6, (110, 236, 150))): i.ell(x, 20.3, 1.1, c, bevel=0)


# ── Reliquias de los jefes ────────────────────────────────────────────────────

@icon(halo=(110, 240, 226))
def relic_illumi(i):
    i.line([(6.6, 25.8), (22.6, 9)], 2.7, STEEL, bevel=.9, k=1).poly([(5.4, 24.8), (7.8, 27), (2.6, 30)], light(STEEL, .6), bevel=0)
    i.ball(23.8, 8, 5.4, (246, 206, 70))
    i.line([(17, 12.6), (19.4, 15)], 1.7, GOLD, bevel=.6)


@icon(halo=(255, 130, 200))
def relic_hisoka(i):
    i.tilt(-14).rect(4.6, 3, 19.4, 24.4, (250, 246, 244), 1.6, bevel=1).ell(10.2, 11, 2.3, RED, bevel=0).ell(13.8, 11, 2.3, RED, bevel=0).poly([(8, 11.8), (16, 11.8), (12, 17.2)], RED, bevel=0)
    i.ell(7, 5.6, .9, RED, bevel=0).ell(17, 21.6, .9, RED, bevel=0).tilt(0)
    i.poly([(11, 27), (13, 21), (18, 20.4), (21, 16), (22.4, 9), (26.6, 7), (29.4, 10.4), (27.6, 14.6), (26.6, 20), (28, 26), (23, 29.6), (15, 30)], PINK, bevel=2.2, k=1)
    i.line([(24.4, 11), (23.6, 16.6)], 1.2, (255, 206, 230), bevel=0).ell(17, 24, 1.4, (255, 216, 236), bevel=0)


@icon(halo=(255, 130, 90))
def relic_razor(i):
    c, cuff = (200, 68, 44), (92, 40, 44)
    i.line([(8, 19.4), (5.2, 13.4)], 4.6, c, bevel=1.4)
    for x, y in ((11.2, 6), (15.4, 4), (19.6, 4.8), (23.6, 8)): i.line([(x + (17 - x) * .12, 17), (x, y)], 4, c, bevel=1.3)
    i.rect(8.4, 12.6, 25.4, 24.4, c, 3.4, bevel=1.8)
    for x, y in ((11.4, 13.4), (15.4, 12.6), (19.4, 12.8), (23.2, 14)): i.ell(x, y, 1.5, GOLD, bevel=.7)
    i.poly([(16.9, 16), (20, 19), (16.9, 22), (13.8, 19)], GOLD, bevel=.7).ell(16.9, 19, 1, (255, 246, 210), bevel=0)
    i.rect(8, 23.6, 25.8, 30.2, cuff, 1.4, bevel=1.4).line([(9.4, 25), (24.4, 25)], 1, GOLD, bevel=0)


@icon(halo=(214, 160, 255))
def relic_pouf(i):
    i.poly([(5.4, 27.6), (6.4, 18), (11, 9), (18.4, 3.4), (27.4, 2), (29.6, 6.6), (27, 13), (22, 17.4), (25.4, 20.6), (24, 25.4), (18.4, 28), (11, 27.4)], (152, 84, 236), bevel=1.6)
    i.poly([(9, 25), (10.4, 18), (14, 11.6), (19.6, 7.2), (25.6, 5.4), (26, 8.4), (22.6, 13), (16, 17)], (238, 136, 214), bevel=0).poly([(10.4, 25.6), (16, 20), (22, 20.4), (21.6, 23.6), (17, 25.8)], (255, 196, 106), bevel=0)
    for p in ([(6.4, 27), (12, 15.4), (24.4, 5)], [(6.4, 27), (15, 17.6), (26.4, 11)], [(6.4, 27), (15, 22.4), (24, 21.4)]): i.line(p, .9, (70, 30, 116), bevel=0)
    i.ell(22.4, 9, 2.2, (255, 236, 150), bevel=0).ell(22.4, 9, 1, (70, 30, 116), bevel=0)


@icon(halo=(255, 196, 90))
def relic_uvogin(i):
    fur = (112, 74, 52)
    fist(i, 16, 11.4, 1.5, (206, 142, 100))
    i.poly([(5, 22.4), (7.6, 20), (10, 22), (13, 19.8), (16, 22), (19, 19.8), (22, 22), (24.4, 20), (27, 22.4), (26, 29), (23, 27.8), (20.4, 30.4), (17, 28.2), (14, 30.4), (11, 28), (8.4, 30), (6, 28)], fur, bevel=1.6)
    for x in (9.6, 14.4, 19.2, 23.4): i.line([(x, 23.4), (x - .6, 26.2)], .8, light(fur, .35), bevel=0)


@icon(halo=(255, 120, 150))
def relic_neferpitou(i):
    ivory = (246, 240, 226)
    i.poly([(9, 22), (9.4, 14.4), (13.6, 7.4), (20, 3), (29.4, 1.8), (23.4, 6.6), (20.4, 12), (19.6, 18.4), (17, 23.6)], ivory, bevel=1.9, k=1).poly([(23, 3.4), (29.4, 1.8), (24, 6)], (206, 24, 44), bevel=0)
    i.line([(12.6, 17), (15, 11.4), (19.4, 7.2)], 1, WHITE, bevel=0)
    i.tilt(16, 12, 24).rect(5, 20.6, 20.4, 26.4, GOLD, 1.8, bevel=1.4).ell(12.6, 23.5, 2.1, (206, 24, 44), bevel=.9).tilt(0)
    i.poly([(4, 24.4), (17.6, 28), (14, 30.4), (6, 28.6)], (232, 232, 244), bevel=1)


@icon(halo=(255, 220, 120))
def relic_meruem(i):
    i.poly([(3, 25), (2.6, 9), (9, 15.4), (16, 3.6), (23, 15.4), (29.4, 9), (29, 25)], (248, 190, 56), bevel=1.7, k=1)
    i.poly([(8, 21), (9.6, 18), (16, 9.4), (22.4, 18), (24, 21)], dark(GOLD, .3), bevel=0)
    i.rect(2.8, 22.6, 29.2, 28.6, (60, 150, 96), 1.4, bevel=1.4).line([(4.4, 23.4), (27.6, 23.4)], .9, (255, 236, 160), bevel=0).line([(4.4, 27.8), (27.6, 27.8)], .9, (255, 236, 160), bevel=0)
    for x, y, r, c in ((2.8, 8.4, 1.9, (90, 230, 130)), (16, 3.6, 2.3, (170, 90, 246)), (29.2, 8.4, 1.9, (90, 230, 130))): i.ball(x, y, r, c)
    i.poly([(16, 12.6), (19, 16.8), (16, 21), (13, 16.8)], (170, 90, 246), bevel=.9)
    for x in (8.4, 16, 23.6): i.ell(x, 25.6, 1.5, (255, 90, 110) if x == 16 else (200, 255, 216), bevel=.6)


# ── Efectos ───────────────────────────────────────────────────────────────────

@icon('aura_collapse', 'mob_effect', 18)
def _(i):
    i.poly([(17, .6), (20.6, 8.6), (22.4, 11), (25.4, 7), (28.6, 17), (27, 25), (21, 30.4), (11, 30.4), (5, 25), (3.4, 17), (6.6, 7), (9.6, 11), (12, 8.6)], (234, 48, 70), bevel=1.8)
    i.poly([(16, 12), (22, 19), (21, 26), (16, 28.4), (11, 26), (10, 19)], (255, 176, 110), bevel=0)
    i.line([(17, 3), (13, 11), (19.4, 16), (12.4, 22), (17, 30)], 2.4, (44, 8, 28), bevel=0)


# ── Las armas de Nen y los venenos ────────────────────────────────────────────

@icon(halo=(214, 60, 76))
def war_scythe(i):
    wood, steel, edge = (96, 62, 70), (108, 116, 146), (232, 240, 252)
    # El mango entero de una punta a la otra, con su agarre, y arriba la hoja curva que mira hacia abajo.
    i.line([(4, 29.6), (25.4, 7)], 2.9, wood, bevel=1)
    for k in (.16, .24, .32, .52, .6): i.ell(4 + 21.4 * k, 29.6 - 22.6 * k, 1.7, (196, 58, 70), bevel=.5)
    i.poly([(28.6, 9.4), (28.8, 4), (24, 2), (17, 2), (10.4, 4.4), (4.8, 9), (1.6, 15.6), (6.6, 11.4), (12.6, 8.8), (19, 8.6), (24, 10.8)], steel, bevel=1.5)
    i.line([(2.4, 14.6), (6.6, 10.8), (12.4, 8.2), (19, 8), (23.4, 9.8)], 1.2, edge, bevel=0)
    i.poly([(24, 3.4), (29.8, 3.2), (29.6, 9), (25.4, 11), (22, 7.6)], dark(steel, .35), bevel=1.2).ell(26.2, 6.8, 1.6, (236, 70, 84), bevel=.6)


@icon(halo=(150, 190, 240))
def katana(i):
    steel, line, wrap = (206, 218, 236), (250, 253, 255), (44, 48, 84)
    i.tilt(45)
    # La hoja, fina y un poco curva, con la línea del temple; la guarda redonda y el mango trenzado.
    i.poly([(18.6, -3.2), (18.6, 20), (14.6, 20), (14.2, 8), (15, 2.4)], steel, bevel=1.1)
    i.line([(17.6, 0), (15.9, 3), (16.6, 6), (15.7, 10), (16.5, 14), (15.8, 19)], .9, line, bevel=0)
    i.rect(14.4, 18.4, 18.8, 21, GOLD, .4, bevel=.7).ell(16.6, 22, 5, (58, 54, 74), 1.9, bevel=1).ell(16.6, 21.6, 3.6, GOLD, .8, bevel=0)
    i.rect(14.8, 23.4, 18.4, 34, wrap, 1.2, bevel=1)
    for y in (25.4, 28.2, 31): i.poly([(16.6, y - 1.5), (18, y), (16.6, y + 1.5), (15.2, y)], (226, 222, 206), bevel=0)
    i.rect(14.6, 32.4, 18.6, 34.6, GOLD, .8, bevel=.7)


@icon(halo=(140, 156, 190))
def weighted_chain(i):
    link = (150, 160, 184)
    # Recogida en una vuelta: el asidero abajo, el peso arriba.
    for k, (x, y, a) in enumerate(((7.4, 24, 60), (6.2, 18.4, 100), (7.8, 12.8, 130), (12.2, 9.4, 165), (17.4, 10.4, 205), (19.6, 15, 260), (17, 19.4, 320), (20.4, 22.6, 20), (25, 20.8, 320))):
        rx, ry = (3.4, 2.2)
        c, s = cos(a * pi / 180), sin(a * pi / 180)
        ring = [(x + rx * cos(t * pi / 8) * c - ry * sin(t * pi / 8) * s, y + rx * cos(t * pi / 8) * s + ry * sin(t * pi / 8) * c) for t in range(17)]
        i.line(ring, 1.7, light(link, .2) if k % 2 else dark(link, .12), bevel=.8)
    i.poly([(22, 15.4), (21, 9.4), (23.4, 5), (28.6, 4.2), (31, 8.4), (30.4, 14), (27, 17.2)], (88, 94, 118), bevel=2).poly([(23.4, 9.4), (25, 6.6), (28, 6.2), (26.6, 9)], (176, 186, 210), bevel=0)
    i.line([(8.4, 25.4), (4.4, 30.4)], 4.2, (112, 70, 56), bevel=1.3).line([(8.2, 28), (5.8, 26.2)], .9, (214, 170, 110), bevel=0).line([(6.6, 30), (4.2, 28.2)], .9, (214, 170, 110), bevel=0)


@icon(halo=(255, 206, 120))
def war_fan(i):
    paper, rib, red = (246, 236, 212), (84, 88, 112), (210, 48, 58)
    i.tilt(45)
    # Abierto: siete varillas, el papel con el sol y el borde rojo.
    fan = lambda r, a: (16 + r * .84 * sin(a * pi / 180), 29 - r * .84 * cos(a * pi / 180))
    i.poly([fan(26, a) for a in range(-56, 57, 8)] + [fan(10, a) for a in range(56, -57, -8)], paper, bevel=1.4)
    i.line([fan(24.8, a) for a in range(-54, 55, 6)], 2, red, bevel=0).ell(16, 14.6, 3.9, red, bevel=0)
    for a in range(-54, 55, 18): i.line([fan(3, a), fan(25.4, a)], 1.1, rib, bevel=0)
    for a in (-56, 56): i.line([fan(2, a), fan(26.2, a)], 2, dark(rib, .2), bevel=.8)
    i.ell(16, 28.6, 2.6, GOLD, bevel=1).line([(16, 30.6), (16, 34)], 1.6, red, bevel=0)


def venom(i, color, mark):
    """Un frasco panzudo con el veneno por la mitad. {mark} dibuja dentro lo que hace."""
    glass = (196, 214, 226)
    i.rect(13, 1.6, 19, 6.2, (134, 92, 62), 1, bevel=1).rect(13.4, 5.6, 18.6, 11.4, glass, bevel=.8).rect(12, 9.4, 20, 11.6, (70, 62, 84), .8, bevel=.6)
    i.ell(16, 20.6, 10, glass, 9.6, bevel=1.6).ell(16, 21.4, 8.4, color, 7.8, bevel=0).ell(16, 16.4, 7.4, light(color, .45), 1.6, bevel=0)
    mark(i)
    i.arc(16, 20.6, 8.6, 1.3, WHITE, 190, 240, ry=8.2, bevel=0)


@icon()
def venom_thick(i):
    def drops(i):
        for x, y, r in ((12.4, 21, 1.9), (18.8, 23.4, 2.5), (15.2, 25.8, 1.4)): i.ell(x, y, r, (232, 200, 120), bevel=0)
    venom(i, (164, 126, 52), drops)


@icon()
def venom_ink(i): venom(i, (48, 42, 88), lambda i: i.poly([(9.8, 21.8), (16, 18), (22.2, 21.8), (16, 25.6)], (216, 214, 240), bevel=0).ell(16, 21.8, 2, (30, 24, 54), bevel=0).line([(11, 26.6), (21, 17)], 1.5, (240, 96, 130), bevel=0))


@icon(halo=(190, 206, 240))
def venom_hush(i): venom(i, (150, 172, 222), lambda i: i.arc(16, 22, 4.4, 1.5, WHITE, bevel=0).line([(12.9, 25.1), (19.1, 18.9)], 1.6, WHITE, bevel=0))


@icon()
def venom_leech(i): venom(i, (158, 44, 96), lambda i: i.line([(11.4, 24.4), (14, 20.4), (17, 23.6), (20.6, 19.4)], 3.2, (70, 16, 50), bevel=0).ell(20.8, 19.4, 2.1, (255, 158, 190), bevel=0).ell(20.8, 19.4, .9, (70, 16, 50), bevel=0))


@icon(halo=(110, 210, 90))
def venom_slow(i): venom(i, (74, 150, 56), lambda i: i.poly([(12.6, 17.8), (19.4, 17.8), (16, 22), (19.4, 26.4), (12.6, 26.4), (16, 22)], (226, 250, 190), bevel=0).poly([(13.8, 26.4), (18.2, 26.4), (16, 23.6)], (40, 84, 34), bevel=0))


@icon('forced_zetsu', 'mob_effect', 18)
def _(i):
    i.arc(16, 12, 7, 4, (176, 184, 206), 180, 360, ry=9, bevel=1.2).rect(4.6, 12, 27.4, 30, (124, 74, 196), 3, bevel=2)
    i.poly([(16, 14.4), (20.6, 20), (19.6, 25.4), (16, 27.4), (12.4, 25.4), (11.4, 20)], (226, 206, 255), bevel=0)


@icon('mineral_sense', 'mob_effect', 18)
def _(i):
    i.arc(16, 20, 14.4, 2.4, (255, 220, 110), 205, 335, bevel=0).arc(16, 21, 9.6, 2.2, (255, 220, 110), 210, 330, bevel=0)
    i.gem([(16, 14), (24, 20), (21, 30), (11, 30), (8, 20)], ORANGE, k=.45)


@icon('true_invisibility', 'mob_effect', 18)
def _(i):
    i.poly([(1.4, 16), (8, 8.4), (16, 6), (24, 8.4), (30.6, 16), (24, 23.6), (16, 26), (8, 23.6)], (226, 238, 255), bevel=1.2).ell(16, 16, 6.4, (90, 176, 240), bevel=0).ell(16, 16, 2.8, (24, 26, 56), bevel=0)
    i.line([(4.4, 28), (27.6, 4)], 5.6, (28, 20, 44), bevel=0).line([(4.4, 28), (27.6, 4)], 2.6, (255, 90, 170), bevel=0)


@icon('sea_legs', 'mob_effect', 18)
def _(i):
    i.poly([(9, 3), (17.6, 3), (18, 13), (27, 17), (27.4, 21.6), (9, 21.6)], (176, 112, 62), bevel=1.8).rect(8, 2, 18.6, 7, (232, 214, 176), 1.2, bevel=1.2)
    i.line([(2, 26.4), (8, 23.6), (14, 27), (20, 23.8), (26, 27), (30.4, 24.6)], 3.6, (64, 160, 255), bevel=0).line([(4, 30.4), (10, 28.4), (16, 30.8), (22, 28.6), (28, 30.4)], 2.4, (190, 232, 255), bevel=0)


@icon('element_lord', 'mob_effect', 18)
def _(i):
    for k, c in enumerate(((255, 90, 30), (46, 139, 255), (139, 209, 46), (255, 226, 74))):
        x, y = ((16, 7), (25, 16), (16, 25), (7, 16))[k]
        i.ell(x, y, 6.4, c, bevel=1.6)
    i.ell(16, 16, 4.4, (255, 255, 255), bevel=1)


@icon('perfect_pulse', 'mob_effect', 18)
def _(i):
    i.arc(16, 16, 13.4, 3, (255, 210, 60), 0, 360, bevel=1).line([(3, 16), (11, 16), (14, 9), (18, 23), (21, 16), (29, 16)], 2.8, (255, 250, 220), bevel=0)


@icon('life_thread', 'mob_effect', 18)
def _(i):
    i.poly([(16, 29), (3.4, 16), (3.4, 9), (8.6, 4.4), (13.4, 5.4), (16, 9), (18.6, 5.4), (23.4, 4.4), (28.6, 9), (28.6, 16)], (236, 58, 84), bevel=2)
    i.line([(2, 22), (11, 13), (20, 18), (30, 8)], 3, (95, 224, 160), bevel=0)


# Los de Paso elemental, una Mau: la tierra sube un escalón y el veneno trepa.
@icon('stone_step', 'mob_effect', 18)
def _(i):
    for x, y, k in ((3, 22, .0), (11.4, 14, .12), (19.8, 6, .24)):
        i.rect(x, y, 29.4, y + 8.6, tuple(int(v * (.82 + k)) for v in (176, 124, 72)), 1.4, bevel=1.6)
    i.poly([(8, 2), (13.4, 8.6), (10, 8.6), (10, 13), (6, 13), (6, 8.6), (2.6, 8.6)], (255, 226, 150), bevel=0)


@icon('clinging', 'mob_effect', 18)
def _(i):
    i.rect(21, 2, 30, 30, (104, 110, 124), 1, bevel=1.4)
    i.ell(13, 17, 7.6, (139, 209, 46), ry=6.4, bevel=1.8)
    for a, b in ((8, 7), (13.6, 5), (20.4, 5), (26, 7)): i.line([(13, 11 + a * .3), (22.6, a)], 2.4, (96, 160, 24), bevel=0)
    for y in (13, 18.6): i.ell(9.6, y, 1.5, (255, 250, 200), bevel=0)


# ── Lo que presta la carne a un caníbal: un dibujo por efecto, en el color de race/gift/Taste ─────────────────────────────────────────────

@icon('taste_fuego', 'mob_effect', 18)
def _(i):
    i.poly([(16, 1.6), (23, 10), (26.6, 18), (23.6, 27), (16, 30.6), (8.4, 27), (5.4, 18), (9.6, 12.4), (11.4, 15.4)], ORANGE, bevel=2)
    i.poly([(16.6, 14), (21, 21), (19, 27), (16, 28.6), (12.6, 27), (11.4, 21.6)], (255, 226, 120), bevel=0)


@icon('taste_agua', 'mob_effect', 18)
def _(i):
    i.ell(12, 20, 9.6, (79, 168, 255), bevel=2).ell(8.8, 16.6, 2.4, WHITE, bevel=0)
    i.ell(24.4, 11, 5.6, (150, 208, 255), bevel=1.4).ell(22.8, 9.4, 1.5, WHITE, bevel=0).ell(15.6, 4.6, 3, (190, 228, 255), bevel=1)


@icon('taste_trepar', 'mob_effect', 18)
def _(i):
    for a in (0, 45, 90, 135): i.line([(16 - 15 * cos(a * pi / 180), 16 - 15 * sin(a * pi / 180)), (16 + 15 * cos(a * pi / 180), 16 + 15 * sin(a * pi / 180))], 1.5, (214, 208, 224), bevel=0)
    for r in (7, 13): i.line([(16 + r * sin(k * pi / 4), 16 - r * cos(k * pi / 4)) for k in range(9)], 1.5, (214, 208, 224), bevel=0)
    i.ell(16, 19, 5.4, (110, 80, 66), bevel=1.6).ell(16, 12.4, 3.4, (138, 106, 90), bevel=1).ell(14.6, 11.6, 1, RED, bevel=0).ell(17.4, 11.6, 1, RED, bevel=0)


@icon('taste_veneno', 'mob_effect', 18)
def _(i):
    i.poly([(16, 1.6), (25.4, 16), (25.4, 22.4), (21, 29), (16, 30.6), (11, 29), (6.6, 22.4), (6.6, 16)], (127, 200, 58), bevel=2)
    i.line([(5, 28), (27, 6)], 5.4, (28, 30, 30), bevel=0).line([(5, 28), (27, 6)], 2.6, (240, 246, 230), bevel=0)


@icon('taste_caida', 'mob_effect', 18)
def _(i):
    i.poly([(1.6, 9), (10, 6), (16, 11), (22, 6), (30.4, 9), (25.6, 15), (24, 21), (18.6, 19), (16, 24), (13.4, 19), (8, 21), (6.4, 15)], (154, 176, 224), bevel=1.8)
    i.line([(9, 29.6), (23, 29.6)], 2.4, (232, 238, 255), bevel=0)


@icon('taste_noche', 'mob_effect', 18)
def _(i):
    i.poly([(1.4, 16), (8, 8.4), (16, 6), (24, 8.4), (30.6, 16), (24, 23.6), (16, 26), (8, 23.6)], (40, 24, 58), bevel=1.2)
    i.ell(16, 16, 7.6, (176, 112, 255), bevel=1.2).poly([(16, 9), (18.4, 16), (16, 23), (13.6, 16)], (24, 10, 40), bevel=0).ell(13, 12.6, 1.6, WHITE, bevel=0)


@icon('taste_explosion', 'mob_effect', 18)
def _(i):
    i.star(16, 16, 15, (255, 176, 60), 8, .62, bevel=1.2)
    i.rect(8.4, 8.4, 23.6, 23.6, (110, 214, 110), 1, bevel=1.6)
    for x in (11.6, 20.4): i.rect(x - 2, 11.4, x + 2, 15, (20, 36, 20), bevel=0)
    i.poly([(14, 15.4), (18, 15.4), (18, 17.4), (20.4, 17.4), (20.4, 22), (18, 22), (18, 20.4), (14, 20.4), (14, 22), (11.6, 22), (11.6, 17.4), (14, 17.4)], (20, 36, 20), bevel=0)


@icon('taste_firmeza', 'mob_effect', 18)
def _(i):
    i.poly([(4, 30), (6.4, 14), (12, 5), (20, 4), (26, 12), (28, 30)], (160, 132, 104), bevel=2.4)
    i.line([(12.4, 11), (15.6, 17), (12.4, 23)], 1.8, (96, 74, 58), bevel=0).line([(20.4, 14), (18.6, 20), (22, 27)], 1.8, (96, 74, 58), bevel=0)


@icon('taste_aura', 'mob_effect', 18)
def _(i):
    i.arc(16, 16, 13, 3.4, (255, 210, 60), -60, 200, bevel=1.2).poly([(19, .6), (27.6, 5), (19.8, 10.4)], (255, 210, 60), bevel=.8)
    i.star(16, 16.4, 8, (255, 244, 196), 4, .42, bevel=1)


@icon('taste_ligero', 'mob_effect', 18)
def _(i):
    i.poly([(13, 4), (20.4, 4), (20.8, 14), (29, 18.4), (29.4, 23.4), (12, 23.4)], (232, 236, 255), bevel=1.8)
    for y, x in ((8, 2), (14, 4), (20, 1)): i.line([(x, y), (10, y)], 2.2, (150, 190, 255), bevel=0)
    i.line([(11.6, 27.4), (29.4, 27.4)], 2.2, (150, 190, 255), bevel=0)


@icon('taste_hambre', 'mob_effect', 18)
def _(i):
    i.line([(20, 20), (27, 27)], 4, (246, 240, 224), bevel=1).ell(27.6, 24.8, 2.4, (246, 240, 224), bevel=.8).ell(24.8, 27.6, 2.4, (246, 240, 224), bevel=.8)
    i.ell(13, 13, 10.4, (176, 138, 90), bevel=2.6).ell(9.6, 9.6, 2.6, (214, 180, 130), bevel=0)


@icon('blood_debt', 'gui/nen', 16)
def _(i):
    # La gota que ve un vampiro sobre quien le debe sangre.
    i.poly([(16, 1), (25.6, 16.4), (26, 22), (22, 28.4), (16, 31), (10, 28.4), (6, 22), (6.4, 16.4)], (214, 24, 52), bevel=2.6).ell(12.4, 21, 2.6, (255, 176, 188), bevel=0)


# ── Las letras de Nen ─────────────────────────────────────────────────────────

def letter(i, name, x, y, size, w, color):
    """Una letra de Nen, leída de letter/Glyph.java, con la esquina en (x, y)."""
    for line in letras.strokes(name): i.line([(x + px * size, y + py * size) for px, py in line[::4] + [line[-1]]], w, color, bevel=0)


@icon(halo=(150, 214, 255))
def nen_brush(i):
    i.tilt(44)
    i.rect(13.9, -3.4, 18.1, 17.6, (196, 74, 52), 1.6, bevel=1.4).rect(13.7, -3.6, 18.3, .2, GOLD, 1, bevel=1).line([(15, 2), (15, 15)], .7, (240, 140, 104), bevel=0)
    i.rect(13.2, 16.4, 18.8, 20.2, GOLD, .6, bevel=1.1)
    i.poly([(13.2, 20), (18.8, 20), (20, 25), (18, 30), (16, 34.6), (14, 30), (12, 25)], (244, 238, 224), bevel=1.4)
    i.poly([(12.4, 26.6), (16, 25.2), (19.6, 26.6), (18, 30), (16, 34.6), (14, 30)], (70, 180, 255), bevel=1).line([(15.2, 28), (15.6, 31)], .8, WHITE, bevel=0)


def talisman(name):
    def draw(i):
        color = letras.LETTERS[name][0]
        i.tilt(7).rect(7.2, 2, 24.8, 30, CREAM, .6, bevel=.9, down=(222, 202, 156))
        i.rect(7.2, 2, 24.8, 5.4, color, .6, bevel=.8).rect(7.2, 26.8, 24.8, 30, color, .6, bevel=.8)
        letter(i, name, 8.2, 8, 15.6, 2.3, mix(color, BLACK, .74))
    return draw


for _name in ('burst', 'slow', 'mark', 'cut'):
    icon('letter_talisman' + ('' if _name == 'burst' else '_' + _name), halo=letras.LETTERS[_name][0])(talisman(_name))


@icon()
def storage_scroll(i):
    green = letras.LETTERS['store'][0]
    i.tilt(-10).rect(3.4, 9.4, 28.6, 22.6, (226, 200, 146), 2, bevel=2.4, down=(196, 160, 100))
    i.line([(5, 13), (27, 13)], .8, (176, 138, 84), bevel=0).line([(5, 19.6), (27, 19.6)], .8, (176, 138, 84), bevel=0)
    for x in (2.6, 29.4): i.rect(x - 1.9, 7.8, x + 1.9, 24.2, (122, 78, 46), 1.4, bevel=1.3)
    i.rect(8.6, 8.8, 11.2, 23.2, green, .5, bevel=1).rect(20.8, 8.8, 23.4, 23.2, green, .5, bevel=1)
    i.ell(16, 16, 5, dark(green, .35), bevel=1.2)
    letter(i, 'store', 12.7, 12.7, 6.6, 1.1, (236, 255, 240))


@icon(halo=(180, 140, 255))
def art_scroll(i):
    violet = letras.LETTERS['art'][0]
    i.tilt(6).rect(7, 4, 25, 28, CREAM, bevel=.8, down=(224, 206, 170)).rect(7, 4, 9, 28, violet, bevel=.5).rect(23, 4, 25, 28, violet, bevel=.5)
    letter(i, 'art', 9.2, 9, 13.6, 2, (64, 34, 110))
    for y in (3.6, 28.4): i.rect(4.2, y - 2, 27.8, y + 2, (104, 62, 168), 1.8, bevel=1.5).rect(2.6, y - 1.3, 4.8, y + 1.3, GOLD, .6, bevel=.8).rect(27.2, y - 1.3, 29.4, y + 1.3, GOLD, .6, bevel=.8)


def sheet(path, cell=128, cols=10):
    from PIL import Image
    keys, rows = list(ICONS), -(-len(ICONS) // cols)
    out = Image.new('RGB', (cols * (cell + 8), rows * (cell + 8)), (60, 60, 60))
    for k, key in enumerate(keys):
        x, y = k % cols * (cell + 8) + 4, k // cols * (cell + 8) + 4
        out.paste((139, 139, 139), (x, y, x + cell, y + cell))
        art = make(key).resize((cell, cell), Image.NEAREST)
        out.paste(art, (x, y), art)
    out.save(path)


if __name__ == '__main__':
    if len(sys.argv) > 1: sheet(sys.argv[1])
    write(ROOT)
    print(len(ICONS), 'dibujos')
