#!/usr/bin/env python3
"""Los iconos de las Maus, de 32x32 como los de los Hatsus y con sus mismos ayudantes (art_templates/hatsu_icons/generar.py).

    python3 art_templates/maus/iconos.py              los escribe en textures/gui/mau/
    python3 art_templates/maus/iconos.py lamina x.png  además, una lámina para mirarlos juntos, a 16 y a 64

Uno nuevo es una función con @mau y el id. Cada tipo lleva su material (docs/DISENO-MAU.md): oro macizo, elementos, luz roja a trozos, hierro con
filo verde, hilo morado y velo rosa. Con eso se sabe de qué tipo es antes de leer nada.
"""
import os, sys
from math import sin, cos, pi
from PIL import Image, ImageDraw

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(AQUI, '..', 'hatsu_icons'))
from generar import C, DARK, GOLD, GREEN, GREY, PINK, PURP, RED, SKIN, WHITE, dk, lt, mix  # noqa: E402

SALIDA = os.path.join(AQUI, '../../src/main/resources/assets/myhunterxh/textures/gui/mau')
HIERRO, HIERRO2, VERDE = (118, 128, 142), (64, 71, 84), (90, 240, 120)
AGUA, FUEGO, RAYO, TIERRA, HIELO, VENENO, AIRE = (46, 139, 255), (255, 98, 30), (255, 226, 74), (154, 107, 58), (159, 232, 255), (139, 209, 46), (170, 240, 200)
SIETE = (FUEGO, AGUA, HIELO, RAYO, TIERRA, AIRE, VENENO)
TODOS = {}


def mau(f):
    TODOS[f.__name__] = f
    return f


# ── Potenciador: placas de oro con el canto mellado ──

def placa(c, p, k=GOLD):
    """Una placa maciza: sombra, cara y canto con luz."""
    x, y = sum(a for a, _ in p) / len(p), sum(b for _, b in p) / len(p)
    c.P([(x + (a - x) * 1.14, y + (b - y) * 1.14) for a, b in p], dk(k, .5)); c.P(p, k)
    c.P([(x + (a - x) * .62 - .5, y + (b - y) * .62 - .6) for a, b in p], lt(k, .5))


@mau
def sure_fist(c):
    c.fist(16, 19, 1.7)
    for i in range(4): placa(c, [(5.4 + i * 5.6, 5.4), (9.4 + i * 5.6, 4.4), (10 + i * 5.6, 12.6), (5.8 + i * 5.6, 13.4)])


@mau
def seismic_leap(c):
    c.R(2, 24, 30, 30, dk(GOLD, .72), 2)
    for x, y, g in ((5, 20, -.5), (11.4, 14.4, -.25), (20.6, 14.4, .25), (27, 20, .5)):
        placa(c, [(x + a * cos(g) - b * sin(g), y + a * sin(g) + b * cos(g)) for a, b in ((-2.8, -4), (2.8, -4.4), (2.6, 4), (-2.4, 4.4))])
    c.P([(11, 24), (21, 24), (16, 31)], WHITE); c.L([(16, 2), (16, 22)], 2.6, GOLD); c.L([(16, 2), (16, 22)], 1, WHITE)


@mau
def brace(c):
    for s in (1, -1): placa(c, [(16 + s * a, b) for a, b in ((-13, 7), (-8, 3), (13, 24), (8.6, 29))], GOLD if s > 0 else mix(GOLD, (255, 150, 40), .45))
    c.star(16, 16, 6.4, WHITE, 4, .32)


@mau
def great_leap(c):
    for i in range(4): c.O(16, 28 - i * 4.4, 9 - i * .9, 2.2, dk(GOLD, .1 + .12 * (i % 2)), 0, 180); c.O(16, 25.4 - i * 4.4, 9 - i * .9, 1.6, lt(GOLD, .35), 180, 360)
    c.P([(16, 1), (24, 10), (19, 10), (19, 15), (13, 15), (13, 10), (8, 10)], dk(GOLD, .45)); c.P([(16, 2.8), (21.6, 9), (17.8, 9), (17.8, 14), (14.2, 14), (14.2, 9), (10.4, 9)], WHITE)


# ── Transmutador: los siete elementos ──

@mau
def own_element(c):
    c.star(16, 16, 15.4, dk(AGUA, .55), 7, .62)
    for i, k in enumerate(SIETE):
        a, b = 2 * pi * i / 7 - pi / 2, 2 * pi * (i + 1) / 7 - pi / 2
        c.P([(16, 16), (16 + 12 * cos(a), 16 + 12 * sin(a)), (16 + 12 * cos(b), 16 + 12 * sin(b))], k)
    c.E(16, 16, 5.4, dk(AGUA, .5)); c.ball(16, 16, 4.4, WHITE)


@mau
def element_mantle(c):
    c.person(16, 15.6, 1.5, dk(AGUA, .62))
    c.P([(11, 9), (21, 9), (27, 24), (22, 22), (19, 28), (16, 23.6), (13, 28), (10, 22), (5, 24)], dk(AGUA, .3))
    c.P([(12, 10.4), (20, 10.4), (24.4, 21), (21, 20), (18.6, 25), (16, 21), (13.4, 25), (11, 20), (7.6, 21)], AGUA)
    c.P([(13, 11), (16, 11), (14, 20), (12, 21)], HIELO); c.E(16, 10, 2, FUEGO); c.E(16, 9.8, 1, RAYO)


@mau
def element_ground(c):
    c.P([(16, 9), (31, 18), (16, 28), (1, 18)], dk(TIERRA, .55)); c.P([(16, 7), (29.6, 15.6), (16, 24.6), (2.4, 15.6)], TIERRA)
    c.P([(16, 10), (25, 15.6), (16, 21.6), (7, 15.6)], dk(FUEGO, .3)); c.P([(16, 11.6), (22.4, 15.6), (16, 20), (9.6, 15.6)], FUEGO)
    for x, y, h in ((9, 13, 5), (16, 16, 11), (22.6, 13.6, 6)): c.P([(x - 2.2, y), (x, y - h), (x + 2.2, y)], RAYO)


@mau
def element_stride(c):
    for x, y, k in ((10, 11, HIELO), (21, 20, FUEGO)):
        c.E(x, y - 3.6, 4.6, dk(k, .5), 5.4); c.E(x, y + 5.4, 3.4, dk(k, .5), 3.8); c.E(x, y - 3.6, 3.4, k, 4.2); c.E(x, y + 5.4, 2.3, k, 2.7); c.E(x - 1, y - 5, 1.2, WHITE, 1.8)
    c.L([(3, 27), (8, 24), (12, 27)], 1.8, AGUA); c.L([(21, 4), (25, 7), (29, 4)], 1.8, RAYO)


# ── Emisor: luz roja con un punto blanco, en guiones y gajos ──

@mau
def aura_ray(c):
    for i, (a, b, w) in enumerate(((2, 6, 3), (8, 13.4, 4), (15.6, 21, 5))):
        c.L([(a, 30 - a), (b, 30 - b)], w + 1.6, dk(RED, .45)); c.L([(a, 30 - a), (b, 30 - b)], w, RED); c.L([(a, 30 - a), (b, 30 - b)], w * .38, WHITE)
    c.star(25, 6.4, 7.4, RED, 8, .5); c.star(25, 6.4, 4.2, WHITE, 8, .5)


@mau
def aura_grenade(c):
    for i in range(6):
        a = i * pi / 3 + .2; u, v = (cos(a), sin(a)), (-sin(a), cos(a))
        for q, k in ((1, dk(RED, .5)), (.72, RED)):
            c.P([(16 + u[0] * r + v[0] * t * q, 16 + u[1] * r + v[1] * t * q) for r, t in ((6.4, -3), (13 + q, -5.4), (15 + q * .4, 0), (13 + q, 5.4), (6.4, 3))], k)
        c.L([(16 + u[0] * 9 - v[0] * 1.2, 16 + u[1] * 9 - v[1] * 1.2), (16 + u[0] * 12 - v[0] * 2, 16 + u[1] * 12 - v[1] * 2)], 1.1, lt(RED, .65))
    c.E(16, 16, 5.6, dk(RED, .3)); c.E(16, 16, 3.8, WHITE)


@mau
def cut_shot(c):
    c.L([(2, 16), (15, 16)], 2, RED); c.L([(5, 11), (13, 11.6)], 1.2, lt(RED, .3)); c.L([(5, 21), (13, 20.4)], 1.2, lt(RED, .3))
    c.P([(20, 2), (26.4, 9), (24, 16), (26.4, 23), (20, 30), (18, 16)], dk(RED, .5)); c.P([(20.6, 5), (24.4, 9.6), (22.4, 16), (24.4, 22.4), (20.6, 27), (19.6, 16)], WHITE)
    c.ball(21, 16, 4.6, RED)


@mau
def beacon(c):
    c.R(26, 2, 30, 30, dk(GREY, .45), 1)
    for y in (7, 16, 25): c.L([(27, y), (19, 16)], 2, dk(RED, .35))
    c.E(14, 16, 9.4, dk(RED, .55)); c.E(14, 16, 7.8, RED); c.E(14, 16, 4.6, lt(RED, .55)); c.E(14, 16, 2.6, WHITE)
    for g in (-.7, 0, .7): c.L([(14 - 10.6 * cos(g), 16 + 10.6 * sin(g)), (14 - 13.6 * cos(g), 16 + 13.6 * sin(g))], 1.6, lt(RED, .3))


# ── Conjurador: hierro con remaches y filo de luz verde (los cuatro del boceto) ──

@mau
def nen_pistol(c):
    c.P([(3, 30), (9, 30), (13.4, 17), (7, 15)], dk(HIERRO2, .2)); c.P([(4.6, 28.6), (8, 28.6), (12, 17.6), (8, 16.6)], mix(TIERRA, HIERRO2, .4))
    c.R(4, 6, 29, 15, HIERRO2, 1.4); c.R(5, 7, 28, 11, HIERRO, 1); c.L([(6, 7.8), (27, 7.8)], 1, lt(HIERRO, .5))
    c.R(11, 5.6, 19, 16.4, dk(HIERRO2, .2), 2); c.R(12.2, 6.8, 17.8, 15.2, HIERRO, 1.4)
    for y in (8.4, 11, 13.6): c.E(15, y, .95, DARK)
    c.O(17.4, 18.4, 3.4, 1.5, HIERRO2); c.L([(17, 16.6), (17.4, 19.4)], 1.3, HIERRO); c.R(27, 6, 29.6, 12, VERDE); c.E(30.4, 9, 1.4, WHITE)


@mau
def bell(c):
    c.O(16, 4, 3, 1.8, HIERRO); c.P([(11, 7), (21, 7), (24, 19), (28, 25), (4, 25), (8, 19)], HIERRO2); c.P([(12, 8.2), (20, 8.2), (22.6, 19), (25.6, 23.8), (6.4, 23.8), (9.4, 19)], HIERRO)
    c.P([(12.8, 9), (15, 9), (13.4, 20), (10.6, 22.6), (9.6, 21)], lt(HIERRO, .5)); c.R(4, 22.4, 28, 25, VERDE, 1); c.E(16, 27.8, 3, HIERRO2); c.E(16, 27.4, 1.8, VERDE)
    for x in (18, 21): c.E(x, 18.4, .9, DARK)


@mau
def snare(c):
    c.O(16, 14, 12.4, 4, HIERRO2); c.O(16, 14, 11.7, 2.2, HIERRO)
    for i in range(8):
        a = i * pi / 4 + pi / 8; n = (-sin(a), cos(a))
        c.P([(16 + 10 * cos(a) + 2 * n[0], 14 + 10 * sin(a) + 2 * n[1]), (16 + 10 * cos(a) - 2 * n[0], 14 + 10 * sin(a) - 2 * n[1]), (16 + 4.4 * cos(a), 14 + 4.4 * sin(a))], VERDE)
    c.link(16, 28, HIERRO, True); c.E(16, 14, 1.5, VERDE)


@mau
def footholds(c):
    for x, y in ((1.6, 22), (11, 14), (20.4, 6)):
        c.P([(x + 1, y + 2), (x + 6, y + 2), (x + 1, y + 8)], HIERRO2); c.P([(x + 1, y + 2), (x + 3, y + 2), (x + 1, y + 6)], HIERRO)
        c.R(x - .6, y - .6, x + 10.6, y + 3.4, HIERRO2, .8); c.R(x, y + .6, x + 10, y + 2.8, HIERRO, .5); c.R(x, y - .8, x + 10, y + .9, VERDE)


# ── Manipulador: hilo morado, siempre tenso ──

def hilo(c, p, w=1.3): c.L(p, w + 1.4, dk(PURP, .5)); c.L(p, w, lt(PURP, .25)); return c


@mau
def marionette(c):
    for p in ([(6, 9), (26, 4)], [(8, 3), (24, 10)]): c.L(p, 3.6, dk(PURP, .55)); c.L(p, 2.2, mix(PURP, (120, 80, 50), .45))
    for a, b in (((6, 9), (11, 19)), ((26, 4), (21.6, 19)), ((8, 3), (13.6, 15)), ((24, 10), (18.6, 15))): hilo(c, [a, b], .8)
    c.person(16, 21.4, .98, WHITE)


@mau
def stray_needle(c):
    c.O(16, 16, 14, 2, dk(PURP, .2))
    for i in range(4): a = i * pi / 2; c.L([(16 + 11 * cos(a), 16 + 11 * sin(a)), (16 + 13 * cos(a), 16 + 13 * sin(a))], 1.6, lt(PURP, .4))
    g = -.9
    for s, k in ((1, (250, 80, 110)), (-1, WHITE)):
        c.P([(16 + s * 11.6 * cos(g), 16 + s * 11.6 * sin(g)), (16 - 3.6 * sin(g), 16 + 3.6 * cos(g)), (16 + 3.6 * sin(g), 16 - 3.6 * cos(g))], k)
    c.E(16, 16, 2.4, dk(PURP, .5)); c.E(16, 16, 1.2, GOLD)


@mau
def catch_strings(c):
    for s in (-1, 1):
        for i in range(4): c.E(16 + s * 13.6, 6 + i * 6.6, 2.3, SKIN)
    for a, b in ((6, 25.8), (12.6, 19.2), (19.2, 12.6), (25.8, 6)): hilo(c, [(3.4, a), (28.6, b)], 1)
    c.L([(16, 16), (9, 10)], 1.8, GREY); c.P([(20.6, 20.6), (14.4, 18.4), (18.4, 14.4)], WHITE)


@mau
def long_hand(c):
    hilo(c, [(2, 29), (6, 24), (4, 19), (10, 16), (14, 18)], 1.8)
    c.E(18.6, 14.6, 5.6, dk(PURP, .5)); c.E(18.6, 14.6, 4.4, PURP)
    for a in (-2.3, -1.65, -1.05, -.45, .35): hilo(c, [(18.6 + 3.6 * cos(a), 14.6 + 3.6 * sin(a)), (18.6 + 11.4 * cos(a), 14.6 + 11.4 * sin(a))], 1.9)
    c.E(17.6, 13.4, 1.6, WHITE)


# ── Especialista: velo rosa ──

@mau
def borrowed_hand(c):
    k = lt(PINK, .2)
    for x, y, h in ((8.6, 12, 7), (13.4, 9, 9), (18.4, 9, 9), (23, 12, 7)): c.L([(x, y - h * .6), (x, y + 6)], 5, dk(PINK, .45)); c.L([(x, y - h * .6), (x, y + 6)], 3.4, k)
    c.L([(27.4, 15), (24, 21)], 5, dk(PINK, .45)); c.L([(27.4, 15), (24, 21)], 3.4, k); c.R(5.6, 13, 25.8, 26, dk(PINK, .45), 4); c.R(6.8, 13.4, 24.6, 25, k, 3.4)
    c.P([(5, 25), (27, 25), (29, 31), (22, 29), (16, 31.4), (10, 29), (3, 31)], PINK)
    c.P([(15.7 + 5.4 * sin(i * pi / 3), 19 - 5.4 * cos(i * pi / 3)) for i in range(6)], dk(PINK, .6))
    for i, t in enumerate((GOLD, AGUA, RED, GREEN, PURP, WHITE)): a = i * pi / 3; c.E(15.7 + 3 * sin(a), 19 - 3 * cos(a), 1.35, t)


@mau
def dominion(c):
    c.E(16, 6, 14, dk(PINK, .45), 4); c.E(16, 5.4, 12.6, PINK, 3)
    for i, x in enumerate((3.4, 9.6, 16, 22.4, 28.6)):
        y = 29 - 2.4 * (i % 2); c.P([(x - 2.8, 6), (x + 2.8, 6), (x + 2, 17), (x + 3.2, y), (x, y - 2), (x - 3.2, y), (x - 2, 17)], dk(PINK, .15) if i % 2 else lt(PINK, .25))
    for x in (6.5, 12.8, 19.2, 25.5): c.L([(x, 8), (x, 24)], .9, dk(PINK, .5))
    c.E(16, 5, 4, WHITE, 1.2)


@mau
def loose_eye(c):
    for a, b in (((10, 20), (5, 30)), ((16, 21), (16, 31)), ((22, 20), (27, 30))): c.L([a, b], 2.8, dk(PINK, .5)); c.L([a, b], 1.4, PINK)
    c.E(16, 13, 11.4, dk(PINK, .5)); c.E(16, 13, 10, WHITE); c.E(17, 13, 6, PINK); c.E(17, 13, 3, DARK); c.E(14.8, 10.6, 1.7, WHITE)
    c.P([(4.6, 13), (7, 5), (16, 1.4), (25, 5), (27.4, 13), (22, 6.8), (16, 5), (10, 6.8)], dk(PINK, .2))


@mau
def return_mark(c):
    c.L([(18, 22), (26, 25), (28.6, 17), (23, 11), (27, 4)], 3.4, dk(PINK, .5)); c.L([(18, 22), (26, 25), (28.6, 17), (23, 11), (27, 4)], 2, lt(PINK, .3))
    c.E(11.4, 12, 6.2, dk(PINK, .5), 7.4); c.E(12.4, 25, 4.4, dk(PINK, .5), 5); c.E(11.4, 12, 4.8, PINK, 6); c.E(12.4, 25, 3.1, PINK, 3.7)
    for i, x in enumerate((6.4, 9.4, 12.6, 15.8)): c.E(x, 4.4 - (1.2 if i in (1, 2) else 0), 1.5, lt(PINK, .45))
    c.E(10.4, 10, 2, WHITE, 2.8)


def todos():
    out = {}
    for n, f in TODOS.items():
        c = C(); f(c); out[n] = c.done()
    return out


def lamina(ims, ruta):
    im = Image.new('RGB', (6 * 150 + 10, 4 * 92 + 10), (20, 19, 27)); d = ImageDraw.Draw(im)
    for i, (n, ic) in enumerate(ims.items()):
        x, y = 10 + (i // 4) * 150, 10 + (i % 4) * 92
        g, p = ic.resize((64, 64), Image.NEAREST), ic.resize((16, 16), Image.BOX).resize((48, 48), Image.NEAREST)
        im.paste(g, (x, y), g); im.paste(p, (x + 74, y + 8), p); d.text((x, y + 68), n, fill=(230, 228, 222))
    im.save(ruta)


if __name__ == '__main__':
    ims = todos()
    os.makedirs(SALIDA, exist_ok=True)
    for n, ic in ims.items(): ic.save(os.path.join(SALIDA, n + '.png'))
    print(len(ims), 'iconos en', os.path.normpath(SALIDA))
    if sys.argv[1:2] == ['lamina']: lamina(ims, sys.argv[2])
