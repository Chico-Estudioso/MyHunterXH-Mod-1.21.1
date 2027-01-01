#!/usr/bin/env python3
"""Genera los dibujos de la forma de cada raza: las casillas de las dos de pelea (32x32), la señal del cuervo y el eco del murciélago.

Uso:  python3 art_templates/form_icons/generar.py [carpeta_salida]
Usa los pinceles de art_templates/hatsu_icons/generar.py. Para usar un dibujo propio, sustituye el PNG y no vuelvas a generarlo.
"""
import importlib.util, os, sys
from math import sin, cos, pi, hypot
from PIL import Image

here = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location('pinceles', os.path.join(here, '..', 'hatsu_icons', 'generar.py'))
h = importlib.util.module_from_spec(spec); spec.loader.exec_module(h)
C, mix, lt, dk, rays = h.C, h.mix, h.lt, h.dk, h.rays
WHITE, DARK, STEEL, GREY = h.WHITE, h.DARK, h.STEEL, h.GREY

# El núcleo de los autómatas y los mollogones de los caníbales llevan los mismos colores que en sus Hatsus de nacimiento.
CORE, FLESH, VEIN, BONE, WALL = (255, 140, 40), (84, 10, 38), (206, 28, 70), (240, 228, 206), (116, 110, 124)
I = {}
def icon(f): I[f.__name__] = f; return f

def metal(c, x, y, z): c.fist(x, y, z, STEEL); c.L([(x - 5 * z, y + 4.6 * z), (x + 4.4 * z, y + 4.6 * z)], 1.2 * z, dk(GREY, .3))
def limb(c, pts, w=5):
    """Un mollogón: una tira oscura con una vena roja que acaba en punta de hueso."""
    c.L(pts, w + 1.6, (18, 12, 18)); c.L(pts, w, FLESH); c.L(pts, w * .36, VEIN)
    (x0, y0), (x, y) = pts[-2], pts[-1]; d = hypot(x - x0, y - y0); ux, uy = (x - x0) / d, (y - y0) / d
    c.P([(x - uy * w * .62, y + ux * w * .62), (x + uy * w * .62, y - ux * w * .62), (x + ux * w * 1.5, y + uy * w * 1.5)], BONE)

# ── Armazón ──
@icon
def puno_suelto(c):
    c.L([(2, 27), (8, 24), (6, 19), (13, 17)], 2, dk(GREY, .3)); c.L([(2, 27), (8, 24), (6, 19), (13, 17)], 1, GREY)
    for y in (6, 11, 27): c.L([(3 + y % 5, y), (10 + y % 4, y)], 1.4, CORE)
    metal(c, 20, 15, 1.45)
@icon
def propulsores(c):
    for x in (10, 22):
        c.flame(x, 23.4, .8, CORE, (255, 228, 120)); c.R(x - 4.6, 4, x + 4.6, 17, dk(GREY, .35), 2); c.R(x - 3.8, 4.6, x + 3, 15.6, STEEL, 1.6)
        c.L([(x - 3.6, 12), (x + 3, 12)], 1.2, dk(GREY, .3)); c.E(x - .4, 8, 1.8, CORE)
@icon
def cerrarse(c):
    c.P([(16, 1.5), (29, 6), (27, 20), (16, 31), (5, 20), (3, 6)], dk(GREY, .4)); c.P([(15.4, 4), (15.4, 27.6), (7, 19), (5.4, 7.4)], STEEL); c.P([(16.8, 4), (26.6, 7.4), (25, 19), (16.8, 27.6)], mix(STEEL, GREY, .5))
    c.E(16, 14, 4.4, dk(CORE, .4)); c.E(16, 14, 3.1, CORE)
    for y in (9, 20): c.L([(9, y), (23, y)], 1.1, dk(GREY, .35))
@icon
def abrir_pecho(c):
    c.P([(1, 3), (10, 6), (10, 26), (1, 29)], dk(GREY, .3)); c.P([(1.6, 5), (8.6, 7.4), (8.6, 24.6), (1.6, 27)], STEEL)
    c.P([(10, 11), (31, 5), (31, 27), (10, 21)], dk(CORE, .2)); c.P([(10, 13), (31, 9.4), (31, 22.6), (10, 19)], CORE); c.P([(10, 14.6), (31, 13), (31, 19), (10, 17.4)], (255, 244, 214))
    c.ball(11, 16, 5.4, CORE)

# ── Rampage ──
@icon
def agarrar(c): limb(c, [(1, 30), (6, 20), (15, 16)], 5.4); limb(c, [(15, 16), (23, 7), (29, 12)], 3.6); limb(c, [(15, 16), (25, 25), (30, 18)], 3.6); c.person(22, 15.6, .74, DARK)
@icon
def engancharse(c):
    c.R(21, 0, 32, 32, dk(WALL, .25)); [c.R(22.4, y, 31, y + 6.4, WALL, .6) for y in (1, 9, 17, 25)]
    limb(c, [(4, 28), (10, 17), (20, 9)], 4.6); c.person(7, 22, .95, DARK)
@icon
def abanico(c):
    for i in range(6):
        a = i * pi / 3 + .3; limb(c, [(16 + cos(a) * 3, 16 + sin(a) * 3), (16 + cos(a + .5) * 8, 16 + sin(a + .5) * 8), (16 + cos(a + .75) * 11.4, 16 + sin(a + .75) * 11.4)], 3.2)
    c.E(16, 16, 3.8, DARK)
@icon
def atracon(c):
    for s in (-1, 1):
        c.P([(3, 16 + s * 3), (4, 16 + s * 11), (12, 16 + s * 15), (25, 16 + s * 12), (30, 16 + s * 3)], (18, 12, 18)); c.P([(5, 16 + s * 4.4), (6, 16 + s * 10), (13, 16 + s * 13.4), (24, 16 + s * 10.6), (28, 16 + s * 4.4)], VEIN)
        for i in range(5): c.P([(4 + i * 5.2, 16 + s * 4.4), (9 + i * 5.2, 16 + s * 4.4), (6.5 + i * 5.2, 16 - s * .6)], BONE)

# ── Las de viaje ──
@icon
def sign(c):
    """La señal del cuervo. En claro, para teñirla del color de su raza."""
    c.P([(16, 31), (8, 20), (24, 20)], WHITE); c.E(16, 12.6, 11.6, WHITE); c.E(16, 12.6, 9.6, (44, 40, 56))
    c.P([(8, 15), (13, 10), (17, 11.4), (20, 7), (24, 9.4), (21.4, 11), (20, 15), (15, 17.6)], WHITE); c.P([(8, 15), (11, 18.6), (15, 16)], WHITE); c.E(20.6, 9.2, .8, (44, 40, 56))

def echo():
    """Un cuerpo de luz con el borde más claro: se estira a lo que mida cada uno."""
    n = 64; im = Image.new('RGBA', (n, n)); px = im.load()
    for y in range(n):
        for x in range(n):
            r = hypot((x - 31.5) / 31, (y - 31.5) / 31)
            rim = max(0, 1 - abs(r - .84) / .15) ** 1.5; fill = max(0, 1 - r / .84) ** .6 * .42 if r < .84 else 0
            px[x, y] = (255, 255, 255, int(255 * min(1, max(rim, fill + .16 * (r < .84)))))
    return im

out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(here, '..', '..', 'src/main/resources/assets/myhunterxh/textures/gui/form')
os.makedirs(out, exist_ok=True)
for name, f in I.items():
    c = C(); f(c); c.done().save(os.path.join(out, name + '.png'))
echo().save(os.path.join(out, 'echo.png'))
print(len(I) + 1, 'dibujos')
