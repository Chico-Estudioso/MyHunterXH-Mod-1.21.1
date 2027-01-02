"""Los objetos en la mano: los dieciséis que abren una interfaz y los que han venido después. Cada uno, una función con su id: la plantilla y lo que lo hace suyo. Lo que se mueve va en live()."""
import math

import numpy as np

from formas import aro, bola, cuerda, disco, estrella, held, libro, mango, placa, redondo, rollo
from taller import Cosa, rgb, rnd, rows

BLACK, PALE, RED = "12131b", "f4f1f7", "d9252f"


def emblem(o, name, at, size, d, mat="gold", gem=True, glow=False):
    """El signo de la Asociación, en relieve: un aspa y una gema roja en medio."""
    x, y, z = at
    for n, turn in enumerate((45, -45)):
        o.box(f"{name}_{n}", (x, y, z), (size, size * 0.18, d + 0.03 * n), mat, rot=("z", turn), glow=glow)
    if gem:
        o.box(f"{name}_gema", (x, y, z), (size * 0.24, size * 0.62, d + 0.3), "red", tone=0.6, glow=8)


def fill(px, x0, y0, x1, y1, c, alpha=255):
    px[max(0, y0):max(0, y1), max(0, x0):max(0, x1)] = rgb(c, alpha)


def dot(px, x, y, c, alpha=255):
    if 0 <= y < px.shape[0] and 0 <= x < px.shape[1]:
        px[y, x] = rgb(c, alpha)


def light(px, k):
    px[..., :3] = np.clip(px[..., :3] * k, 0, 255).astype(np.uint8)


def pulse(deep):
    """Late: sube y baja de brillo."""
    return lambda px, t: light(px, 1 + deep * math.sin(6.2832 * t))


def sweep(wide=3, strong=1.35, wait=0.45):
    """Un brillo que cruza de esquina a esquina y tarda en volver."""
    def fn(px, t):
        h, w = px.shape[:2]
        if t < wait:
            return
        at = (t - wait) / (1 - wait) * (w + h + 2 * wide) - wide
        for y in range(h):
            for x in range(w):
                if abs(x + y - at) < wide and px[y, x, 3]:
                    px[y, x, :3] = np.clip(px[y, x, :3] * strong + 18, 0, 255)
    return fn


# ── Placas ──────────────────────────────────────────────────────────────────

def hunter_phone():
    o = placa("hunter_phone", 7, 13, 1.8, "slate", round_=0.5, frames=16, ticks=3)
    o.box("marco", (0, 1, 0.92), (6.1, 8.6, 0.3), "ink", hide="north")
    o.box("pantalla", (0, 1, 1.02), (5.5, 8, 0.3), "blue", glow=15, hide="north east west up down")
    o.box("boton", (0, -4.9, 0.95), (1.5, 1.5, 0.5), "gold", rot=("z", 45), hide="north")
    o.box("oido", (0, 5.8, 0.9), (2, 0.5, 0.25), "ink", hide="north")
    o.box("antena", (2.3, 7.7, -0.2), (1.1, 3.2, 1.1), "slate", tone=-0.4)
    o.box("punta", (2.3, 9.7, -0.2), (1.5, 1.3, 1.5), "gold", glow=10, tone=0.4)
    o.box("lado", (3.6, 2.4, 0), (0.4, 2.4, 0.8), "steel", hide="west")
    o.box("lado_b", (-3.6, 3, 0), (0.4, 1.2, 0.8), "red", hide="east")
    o.box("camara", (1.7, 4.2, -1.0), (2.4, 2.4, 0.4), "ink", hide="south")
    o.box("lente", (1.7, 4.2, -1.2), (1.3, 1.3, 0.4), "teal", hide="south", rot=("z", 45))
    emblem(o, "signo", (0, -1.2, -0.95), 4.6, 0.4)

    def screen(px, t):
        h, w = px.shape[:2]
        for y in range(h):
            fill(px, 0, y, w, y + 1, "7fd4f2" if y < 4 else "46b3e6" if y < 7 else "2f8fd0")
        for x in range(w):  # la costa
            top = 10 + round(1.6 * math.sin(x * 0.7 + 1))
            fill(px, x, top, x + 1, h, "2f9e6b" if (x + top) % 3 else "57c786")
        for k in range(5):  # el camino, a puntos
            dot(px, 2 + k, 14 - k if k < 3 else 12, "f4e6b0")
        y = 3 + (1 if (t * 4) % 1 < 0.5 else 0)
        rows(".rr. rrrr rwwr rrrr .rr. .r..", {"r": RED, "w": PALE}, (5, y))(px)
        line = int(t * (h + 6)) - 3  # el barrido
        if 0 <= line < h:
            px[line, :, :3] = np.clip(px[line, :, :3] * 0.5 + 128, 0, 255)
        for x in range(w):
            px[0, x, :3] = px[0, x, :3] * 0.7
        dot(px, w - 2, 1, "57e08a" if (t * 2) % 1 < 0.6 else "1d5a3a")
    return o.live("pantalla", "south", screen)


def hunter_card():
    o = placa("hunter_card", 8.5, 12.5, 0.6, "white", frames=20, ticks=2)
    o.box("negro", (0, 3.0, 0.32), (7.5, 5.5, 0.2), "black", hide="north")
    o.box("azul", (0, -3.2, 0.32), (7.5, 5.0, 0.2), "blue", tone=1.6, hide="north")
    emblem(o, "signo", (0, 3.0, 0.42), 5.6, 0.34, mat="white")
    o.box("chip", (-2.5, -0.6, 0.38), (1.6, 1.2, 0.24), "gold", hide="north")
    o.box("banda", (0, 3.6, -0.32), (8.5, 1.8, 0.16), "black", hide="south")
    emblem(o, "dorso", (0, -1.8, -0.36), 4.4, 0.24)

    def text(px):
        for y, long in ((1, 11), (4, 13), (6, 9), (8, 12)):
            fill(px, 1, y, 1 + long, y + 1, "22506e" if y > 1 else "143247")
    o.draw("azul", "south", text)
    o.live("azul", "south", sweep(3, 1.25))
    return o.live("negro", "south", sweep(3, 2.2))


def hunter_profile():
    o = placa("hunter_profile", 10, 13, 0.8, "wood")
    o.box("hoja_b", (0.35, -0.75, 0.45), (8.4, 10.8, 0.2), "paper", tone=-0.7, hide="north")
    o.box("hoja", (0, -0.4, 0.60), (8.5, 11, 0.2), "paper", hide="north")
    o.box("foto", (-2.3, 2.6, 0.72), (2.8, 3.2, 0.2), "blue", hide="north")
    o.box("sello", (2.3, -3.9, 0.70), (2.4, 2.4, 0.14), "red", rot=("z", 22.5), hide="north")
    o.box("pinza", (0, 6.0, 0.8), (5.2, 1.7, 1.3), "steel")
    o.box("pinza_b", (0, 7.1, 0.5), (2.6, 1.3, 0.8), "steel", tone=-0.3)
    o.box("agujero", (0, 7.2, 0.86), (0.9, 0.7, 0.2), "ink", hide="north")
    o.box("boli", (5.5, 0.6, 0.3), (0.9, 6.4, 0.9), "slate")
    o.box("boli_punta", (5.5, -3.0, 0.3), (0.6, 1.0, 0.6), "gold")
    o.box("boli_clip", (5.5, 2.4, 0.85), (0.4, 2.2, 0.3), "gold", hide="north")

    def text(px):
        w = px.shape[1]
        for y, x0, x1 in ((3, 9, 15), (5, 9, 14), (7, 9, 15), (11, 2, 15), (13, 2, 13), (15, 2, 15), (17, 2, 8), (19, 2, 7)):
            fill(px, x0, y, min(x1, w - 2), y + 1, "7a5b3c" if y % 4 == 3 else "a48a62")
    o.draw("hoja", "south", text)
    o.draw("foto", "south", rows("...... .kkkk. .kkkk. ..kk.. .kkkk. kkkkkk", {"k": "123552"}))
    o.draw("sello", "south", rows(".www. w.w.w wwwww w.w.w .www.", {"w": "ffc9c4"}))
    return o


# ── Libros ──────────────────────────────────────────────────────────────────

def nen_book():
    o = libro("nen_book", 9.4, 12.4, 4.2, "crimson", bands="gold", frames=16, ticks=3, blend=True)
    o.box("placa", (0.4, 3.7, 2.2), (6.8, 3.4, 0.4), "gold", hide="north")
    o.box("rotulo", (0.4, 3.7, 2.34), (5.5, 2.2, 0.3), "paper", hide="north")
    o.draw("rotulo", "south", rows("kkk.k.kk.k. .k.kkk.k.kk kkk.k..kkk. k.k.kk.k.k.", {"k": BLACK}))
    o.box("palma", (0.4, -3.1, 2.2), (3.0, 2.5, 0.35), "red", glow=9, tone=0.5, hide="north")
    for n, (x, y, long) in enumerate(((-0.75, -0.9, 2.2), (0.05, -0.55, 2.8), (0.85, -0.6, 2.7), (1.6, -1.1, 1.9))):
        o.box(f"dedo_{n}", (x, y, 2.2), (0.6, long, 0.35), "red", glow=9, tone=0.5, hide="north")
        o.live(f"dedo_{n}", "south", pulse(0.28))
    o.box("pulgar", (-1.5, -2.6, 2.2), (0.6, 2.2, 0.33), "red", rot=("z", 45), glow=9, tone=0.5, hide="north")
    o.box("cinta", (2.2, -6.8, 0), (0.9, 2.2, 0.2), "red", tone=0.3)
    emblem(o, "dorso", (0.4, 0, -2.15), 5.2, 0.3)
    return o.live("palma", "south", pulse(0.28)).live("pulgar", "south", pulse(0.28))


def card_book():
    o = libro("card_book", 9.6, 12.4, 3.8, "violet", corners="gold", frames=20, ticks=2)
    o.box("borde", (0.1, 0, 1.95), (5.6, 7.6, 0.3), "gold", hide="north")
    o.box("carta", (0.1, 0, 2.06), (4.5, 6.5, 0.3), "teal", hide="north")
    estrella(o, "estrella", (0.1, 0.1, 2.2), 0.44, 0.34, glow=9, tone=0.8, hide="north")
    o.box("correa", (4.7, 0, 0), (0.9, 2.8, 4.3), "gold", hide="west")
    o.box("cierre", (5.2, 0, 0), (0.6, 1.6, 1.6), "teal", glow=12, tone=1.0, hide="west")
    emblem(o, "dorso", (0.2, 0, -1.95), 5.0, 0.3, gem=False)

    def cards(px):  # el canto de las hojas son cartas de colores
        for x in range(px.shape[1]):
            c = ("e2dde7", "b71f2d", "e2dde7", "2f82c4", "e2dde7", "49a238", "f4c552")[x % 7]
            px[:, x, :3] = (px[:, x, :3] * 0.35 + np.array(rgb(c)[:3]) * 0.65).astype(np.uint8)
    o.draw("hojas", "east", cards)
    o.live("carta", "south", sweep(3, 1.5))
    return o.live("cierre", "east", pulse(0.25))


# ── Discos ──────────────────────────────────────────────────────────────────

def gacha_token():
    o = disco("gacha_token", 6, 1.6, "gold", frames=24, ticks=2)
    redondo(o, "centro", 4.5, 1.9, "violet", tone=0.6)
    estrella(o, "estrella", (0, 0.1, 0), 0.82, 2.7, glow=7, tone=0.7, hide="")

    def sparks(px, t):
        px[..., 3] = 0
        for k, (x, y) in enumerate(((4, 5), (17, 8), (7, 17), (15, 16), (11, 3))):
            on = (t + k / 5) % 1
            if on < 0.16:
                dot(px, x, y, "ffffff")
                if 0.04 < on < 0.12:
                    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                        dot(px, x + dx, y + dy, "fff3bf", 200)
    o.box("destellos", (0, 0, 0), (11, 11, 3.1), "white", glow=15, hide="east west up down")
    return o.live("destellos", "south", sparks).live("destellos", "north", sparks)


def nameless_compass():
    o = held(Cosa("nameless_compass", frames=32, ticks=2), "leer", first=((-20, -20, 4), (-1.4, 4.2, 0.4), 0.52), third=((62, 0, 0), (0, 3.6, 2.2), 0.55), fixed=((0, 180, 0), (0, 0, -1), 0.9))
    y, hinge = -3.6, (0, 1.7, -0.9)
    redondo(o, "disco", 5.1, 1.4, "ink", at=(0, y, 0))
    aro(o, "aro", 5.4, 1.2, 2.2, "steel", at=(0, y, 0))
    redondo(o, "tapa", 5.2, 0.9, "steel", at=(0, 6.9, -0.9), rot=("x", -45), around=hinge, tone=-0.5)
    redondo(o, "tapa_dentro", 4.0, 1.1, "ink", at=(0, 6.9, -0.86), rot=("x", -45), around=hinge)
    o.box("bisagra", (0, 1.9, -0.6), (3.0, 1.0, 1.4), "steel", tone=-0.6)
    o.box("anilla", (0, y - 5.9, 0), (1.8, 1.4, 1.0), "steel", tone=0.2)
    o.box("placa", (0, y, -0.8), (6.0, 2.4, 0.3), "steel", hide="south")
    o.draw("placa", "north", rows("............ .k.kk.k.kkk. rrkrr..k.krr k.k.rrrrkkk. .rrk..k.rrkr rk..k.k.k.rr ............", {"k": "454a5e", "r": "23252f"}, (0, -1)))  # el nombre, rayado

    def swirl(px, t):  # la esfera: un remolino, sin una sola letra
        h, w = px.shape[:2]
        for y in range(h):
            for x in range(w):
                dx, dy = x + 0.5 - w / 2, y + 0.5 - h / 2
                r = math.hypot(dx, dy)
                if r > w / 2:
                    px[y, x, 3] = 0
                    continue
                v = math.sin(2 * math.atan2(dy, dx) + r * 0.9 - 6.2832 * t)
                px[y, x] = rgb("0d0a1a" if v < -0.2 else "24124a" if v < 0.45 else "4a2791" if v < 0.85 else "7a4bd0")

    def needle(px, t):  # busca, se pasa, duda y cambia de idea
        h, w = px.shape[:2]
        px[..., 3] = 0
        a = 6.2832 * t + 1.1 * math.sin(6.2832 * 2 * t) + 0.35 * math.sin(6.2832 * 7 * t)
        for k in range(-14, 19):
            r = k * 0.45
            x, y = int(w / 2 + math.sin(a) * r), int(h / 2 - math.cos(a) * r)
            dot(px, x, y, "ffffff" if k > 12 else "c07bff" if k > 0 else "e2dde7")
    o.box("esfera", (0, y, 0.72), (8.5, 8.5, 0.1), "ink", glow=6, hide="north east west up down")
    o.box("aguja", (0, y, 1.12), (8.5, 8.5, 0.1), "white", glow=13, hide="north east west up down")
    o.box("eje", (0, y, 1.1), (0.9, 0.9, 0.7), "gold", glow=8, tone=0.8, hide="north")
    return o.live("esfera", "south", swirl).live("aguja", "south", needle)


# ── Papel ───────────────────────────────────────────────────────────────────

def continent_map():
    o = rollo("continent_map", 11, 9.5, "paper", "black", frames=20, ticks=2)
    held(o, "leer", first=((-16, -20, 4), (-1.6, 4.0, 0.4), 0.50))
    o.box("lacre", (4.4, -3.6, 0.3), (1.7, 1.7, 0.4), "red", rot=("z", 45), hide="north")

    def chart(px, t):
        h, w = px.shape[:2]
        cx, cy = w / 2, h / 2 - 0.5
        coast = [(cx + math.cos(a) * r, cy + math.sin(a) * r * 0.86) for k in range(96) for a in [k / 96 * 6.2832] for r in [7.0 + 1.0 * math.sin(3 * a + 1) + 0.6 * math.sin(7 * a)]]
        for x, y in coast:
            dot(px, int(x), int(y), "553a25")
        for k in range(30):  # el camino, y por dónde vas
            a, r = 2.6 + k * 0.105, 7.0 - k * 0.17
            x, y = int(cx + math.cos(a) * r), int(cy + math.sin(a) * r * 0.86)
            if k % 3 != 2:
                dot(px, x, y, "ff6a4a" if abs(k / 30 - t) < 0.08 else "b8432c")
        glow = 0.5 + 0.5 * math.sin(6.2832 * t)
        for y in range(h):  # el centro
            for x in range(w):
                r = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
                if r < 2.1:
                    px[y, x] = rgb("d9b2ff" if r < 0.8 + glow * 0.6 else "7a40c8")
        rows("..k.. ..k.. kkgkk ..k.. ..k..", {"k": "7a5b3c", "g": "d9982a"}, (1, 1))(px)
        for x, y in ((16, 3), (17, 2), (18, 3), (3, 14), (4, 13), (5, 14)):
            dot(px, x, y, "7a5b3c")
    return o.live("hoja", "south", chart)


def hunter_robe():
    o = held(Cosa("hunter_robe"), "palma", fixed=((-62, 180, 0), (0, 0, -3), 0.95))
    for n, (x, y, w, d) in enumerate(((0.2, -1.55, 12.8, 10.8), (-0.35, -0.65, 12.0, 10.2), (0.25, 0.25, 11.4, 9.8))):  # tres dobleces, mal cuadrados
        o.box(f"doblez_{n}", (x, y, 0), (w, 0.85 + 0.02 * n, d), "black", tone=0.3 * n)
    o.box("bajo", (0.2, -1.8, 0.05), (12.9, 0.4, 10.9), "red", hide="up down north")
    o.box("tira", (0.2, 0.72, 0.9), (2.0, 0.3, 8.2), "red", hide="down")
    o.box("tira_frente", (0.2, 0.25, 4.95), (2.0, 0.85, 0.2), "red", hide="north down")
    for n, s in enumerate((-1, 1)):
        o.box(f"manga_{n}", (s * 4.0 + 0.2, 0.95, -0.4), (3.2, 0.9, 7.6), "black", rot=("y", s * 22.5), tone=0.8)
        o.box(f"puño_{n}", (s * 2.6 + 0.2, 0.97, 3.0), (3.6, 1.1, 1.3), "red", rot=("y", s * 22.5), tone=0.2)
        o.box(f"cuello_{n}", (s * 1.35 + 0.2, 1.4, -3.2), (1.3, 1.0, 3.8), "red", rot=("y", s * 22.5), tone=0.4)
        o.box(f"hombro_{n}", (s * 4.4 + 0.2, 0.85, -4.2), (3.2, 0.9, 1.7), "black", tone=0.6)
    o.box("nuca", (0.2, 1.4, -4.8), (5.0, 1.8, 1.1), "red")
    o.box("nuca_dentro", (0.2, 1.0, -3.6), (2.4, 0.6, 1.6), "ink")
    return o


# ── Sueltos ─────────────────────────────────────────────────────────────────

def silver_cup_leaf():
    o = held(Cosa("silver_cup_leaf", frames=16, ticks=3, blend=True), "copa")
    o.box("pie", (0, -5.2, 0), (7.4, 0.8, 7.4), "steel")
    o.box("pie_b", (0, -4.6, 0), (4.8, 0.7, 4.8), "steel", tone=0.3, hide="down")
    o.box("tallo", (0, -2.4, 0), (1.4, 4.2, 1.4), "steel", hide="up down")
    o.box("anillo", (0, -2.2, 0), (2.4, 0.9, 2.4), "steel", tone=0.5)
    o.box("fondo", (0, 0.1, 0), (4.2, 1.0, 4.2), "steel", tone=-0.2)
    o.box("agua_baja", (0, 1.2, 0), (5.6, 1.4, 5.6), "blue", glow=9, hide="up")
    o.box("agua", (0, 3.1, 0), (7.4, 2.6, 7.4), "blue", glow=9, tone=0.8)
    for n, s in enumerate((-1, 1)):
        o.box(f"hoja_{n}", (0.2 + s * 1.5, 4.95, 0.2), (3.3, 0.4, 2.7), "leaf", rot=("z", s * 22.5), around=(0.2, 4.7, 0.2))
    o.box("rabillo", (-3.5, 6.3, 0.2), (1.6, 0.5, 0.5), "leaf", tone=-1.0, rot=("z", -22.5))
    for n, (x, z) in enumerate(((0, 1), (1, 0), (0, -1), (-1, 0))):
        o.box(f"cristal_{n}", (x * 4.0, 3.5, z * 4.0), (8.6 if z else 0.6, 4.6, 0.6 if z else 7.4), "glass", hide="down")
        o.box(f"cristal_b{n}", (x * 3.0, 0.95, z * 3.0), (6.6 if z else 0.6, 0.9, 0.6 if z else 5.4), "glass", tone=0, hide="up")
        o.box(f"borde_{n}", (x * 4.0, 5.95, z * 4.0), (8.8 if z else 0.8, 0.5, 0.8 if z else 7.2), "steel", tone=1.0)

    def ripple(px, t):  # ondas que salen de la hoja
        h, w = px.shape[:2]
        for y in range(h):
            for x in range(w):
                r = math.hypot(x + 0.5 - w / 2, y + 0.5 - h / 2)
                v = math.sin(r * 1.5 - 6.2832 * t)
                px[y, x] = rgb("d6f6ff" if v > 0.86 else "7fdcf5" if v > 0.3 else "45bfe8")

    def depth(px, t):  # burbujas de luz que suben
        h, w = px.shape[:2]
        for y in range(h):
            fill(px, 0, y, w, y + 1, ("8fe4f7", "5accef", "3fb4e4", "2f9ad6", "2783c4")[min(4, y * 5 // h)])
        for k in range(4):
            dot(px, int(2 + rnd("agua", k) * (w - 4)), int(h - (t + rnd("sube", k)) % 1 * h), "e6fbff")
    for f in ("south", "north", "east", "west"):
        o.live("agua", f, depth)
    return o.live("agua", "up", ripple)


def hunter_computer():
    o = held(Cosa("hunter_computer", frames=24, ticks=3), "palma", first=((8, -22, 0), (-1.9, 3.0, 0.2), 0.46), third=((90, 0, 0), (0, 2.6, 2.2), 0.5), fixed=((-12, 180, 0), (0, -1, -6), 0.95))
    hinge = (0, -2.6, -3.6)
    o.box("base", (0, -3.3, 1.2), (14, 1.3, 9.6), "steel", tone=-0.6)
    o.box("fondo_teclas", (0, -2.62, 0), (12.6, 0.2, 5.0), "ink", hide="down")
    for n in range(4):
        o.box(f"teclas_{n}", (0, -2.45, -1.75 + 1.2 * n), (12, 0.35, 0.95), "slate", hide="down", tone=0.3)
        o.draw(f"teclas_{n}", "up", lambda px, n=n: [px.__setitem__((slice(None), x), rgb("0b0a12")) for x in range((n % 2) + 2, 24, 3)] and (fill(px, 7, 0, 17, 2, "565d7b") if n == 3 else None))
    o.box("raton", (0, -2.6, 4.2), (4.2, 0.15, 2.0), "steel", tone=-1.2, hide="down")
    o.box("luz", (-5.8, -3.2, 6.02), (0.9, 0.4, 0.2), "leaf", glow=15, tone=1.5, hide="north")
    o.box("bisagra", (0, -2.7, -3.7), (11, 0.9, 0.9), "iron")
    o.box("tapa", (0, 2.4, -3.9), (14, 9.8, 0.9), "steel", tone=-0.6, rot=("x", -22.5), around=hinge)
    o.box("marco", (0, 2.5, -3.42), (13.2, 8.8, 0.2), "ink", rot=("x", -22.5), around=hinge, hide="north")
    o.box("pantalla", (0, 2.5, -3.34), (12.5, 8, 0.2), "blue", glow=15, rot=("x", -22.5), around=hinge, hide="north east west up down")
    o.box("signo", (0, 2.6, -4.4), (3.0, 3.0, 0.3), "gold", rot=("x", -22.5), around=hinge, hide="south")
    o.draw("signo", "north", rows("k.rr.k .krrk. k.rr.k k.rr.k .krrk. k.rr.k", {"k": "f4c552", "r": RED}))

    def screen(px, t):
        h, w = px.shape[:2]
        fill(px, 0, 0, w, h, "11285a")
        fill(px, 0, 0, w, 1, "2c4f9a")
        rows("wkkkkkkw kwkrrkwk kkwrrwkk kkwrrwkk kwkrrkwk wkkkkkkw", {"w": PALE, "k": BLACK, "r": RED}, (2, 3))(px)
        for k, (c, long) in enumerate((("57e08a", 9), ("2fb6a0", 7), ("f4c552", 8), ("7fd4f2", 5))):
            shown = max(0, min(long, int((t * 1.5 - k * 0.22) * 24)))
            fill(px, 12, 2 + 2 * k, 12 + shown, 3 + 2 * k, c)
        for k in range(2):
            fill(px, 2, 11 + 2 * k, 2 + 17 - 5 * k, 12 + 2 * k, "3f78c4")
        if (t * 6) % 1 < 0.5:
            fill(px, 15, 13, 16, 14, "ffffff")
        light_row = int(t * h * 2) % h
        px[light_row, :, :3] = np.clip(px[light_row, :, :3] + 26, 0, 255)
    return o.live("pantalla", "south", screen)


def knotted_cord():
    o = held(Cosa("knotted_cord"), "colgar")
    s = 1.35
    loop = [(-3.6, 6.8), (0.2, 6.8), (2.9, 4.1), (2.9, 0.9), (0.2, -1.8), (-3.6, -1.8), (-6.3, 0.9), (-6.3, 4.1), (-3.6, 6.8)]
    cuerda(o, "lazo", loop, s)
    cuerda(o, "cabo", [(2.9, 0.4), (2.9, -9.2)], s * 0.95)
    for n, (x, y, big) in enumerate(((-3.6, 6.8, 2.2), (2.9, 4.1, 2.5), (-6.3, 0.9, 2.3), (0.2, -1.8, 2.2), (2.9, 0.3, 2.9), (2.9, -3.2, 2.3), (2.9, -6.4, 2.6))):
        o.box(f"nudo_{n}", (x, y, 0), (big, big * 0.8, big), "rope", tone=0.5)
        o.box(f"nudo_{n}b", (x, y, 0), (big * 0.75, big * 1.1, big * 0.8), "rope", rot=("z", 45), tone=-0.4)
    for n, (x, z) in enumerate(((-0.45, 0.3), (0.45, -0.1), (0, -0.5))):
        o.box(f"fleco_{n}", (2.9 + x * 1.3, -10.2, z), (0.45, 2.0, 0.45), "rope", tone=0.8, rot=("z", (-22.5, 22.5, 0)[n]) if n < 2 else None)
    o.box("cuenta", (2.9, -4.8, 0), (1.9, 0.9, 1.9), "gold", glow=6, tone=0.4)
    o.box("cuenta_b", (-3.6, -1.8, 0), (1.0, 1.9, 1.9), "amethyst", glow=8, tone=0.5)
    return o


def ojo_de_aura():
    o = bola("ojo_de_aura", 4.8, "white", frames=40, ticks=2)
    held(o, "leer", first=((-10, -22, 4), (-1.4, 4.4, 0.4), 0.58), third=((96, 180, 0), (0, 3.4, 1.2), 0.6))  # en la mano de otro, te mira a ti
    for n, s in enumerate((1, -1)):  # los párpados, arqueados sobre la bola
        o.box(f"parpado_{n}", (0, s * 3.75, 2.2), (5.6, 1.4, 5.0), "red", tone=-0.2 - 0.6 * n)
        for k, x in enumerate((-1, 1)):
            o.box(f"parpado_{n}{'ab'[k]}", (x * 3.65, s * 2.55, 2.0), (3.4, 1.4, 4.6), "red", rot=("z", -x * s * 45), tone=-0.5 - 0.5 * n)
    for n, s in enumerate((-1, 1)):
        o.box(f"rabillo_{n}", (s * 5.0, 0, 1.8), (1.5, 1.7, 3.6), "red", tone=-0.4)
    for n, (x, y, turn) in enumerate(((-3.9, 4.6, 45), (-1.6, 5.4, 22.5), (1.6, 5.4, -22.5), (3.9, 4.6, -45))):
        o.box(f"pestaña_{n}", (x, y, 3.6), (0.7, 2.2, 0.7), "red", tone=0.6, rot=("z", turn))
    o.box("nervio", (0, -0.2, -5.2), (2.4, 2.4, 2.0), "red", tone=-0.3)
    o.box("nervio_b", (0, -0.7, -6.6), (1.7, 1.7, 2.6), "red", rot=("x", 22.5))
    o.box("nervio_c", (0, -1.9, -8.0), (1.1, 1.1, 2.6), "red", rot=("x", 45), tone=0.4)

    def look(px, t):  # mira a un lado, al otro, al frente, y parpadea
        h, w = px.shape[:2]
        px[..., 3] = 0
        at = 0 if t < 0.15 else -1 if t < 0.38 else 1 if t < 0.65 else 0
        beat = 0.5 + 0.5 * math.sin(6.2832 * 4 * t)
        cx, cy = w / 2 + 1.0 * at, h / 2
        for y in range(h):
            for x in range(w):
                r = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
                if r < 4.9:
                    ring = math.sin(math.atan2(y + 0.5 - cy, x + 0.5 - cx) * 7)
                    px[y, x] = rgb("0b0612" if r < 1.7 + 0.5 * beat else "ff9a4a" if r < 2.7 and ring > 0.3 else "8a3be0" if r < 3.6 else "b51f3a" if r < 4.3 else "4d0c1e")
        dot(px, int(cx - 2), int(cy - 2), "ffffff")
        dot(px, int(cx - 1), int(cy - 2), "ffffff")
        shut = {0: 0.45, 1: 1.0, 2: 0.45}.get(int((t - 0.86) * 40), 0) if t >= 0.86 else 0
        for y in range(h):
            if shut and (y < h * shut * 0.55 or y >= h - h * shut * 0.5):
                px[y, :] = rgb("6e1220" if y % 3 else "560c15")
    o.box("iris", (0, 0, 4.86), (5.5, 5.5, 0.2), "white", glow=12, hide="north east west up down")
    return o.live("iris", "south", look)


# ── Se empuñan ──────────────────────────────────────────────────────────────

def porpora_key():
    o = held(Cosa("porpora_key", frames=16, ticks=3, blend=True), "empuñar", first=((-14, -30, 14), (-0.6, 4.6, 0.2), 0.58), third=((40, 60, 0), (0, 3.6, 1.0), 0.65))
    aro(o, "ojo", 3.0, 1.1, 1.5, "amethyst", at=(0, -4.6, 0), glow=5)
    o.box("gema", (0, -4.6, 0), (1.7, 1.7, 1.1), "gold", rot=("z", 45), glow=12, tone=1.0)
    o.box("cuello", (0, -1.4, 0), (2.4, 0.9, 2.2), "gold")
    o.box("cuello_b", (0, -0.5, 0), (1.9, 0.9, 1.8), "amethyst", tone=0.5, glow=5)
    o.box("caña", (0, 3.2, 0), (1.3, 7.2, 1.3), "amethyst", glow=5)
    o.box("punta", (0, 7.0, 0), (1.0, 1.0, 1.0), "amethyst", rot=("z", 45), glow=8, tone=1.0)
    for n, (y, long) in enumerate(((5.9, 2.6), (4.2, 1.6), (2.9, 2.2))):
        o.box(f"diente_{n}", (0.5 + long / 2, y, 0), (long, 0.9, 0.9), "amethyst", glow=5, tone=0.4)
    for n, (x, y, turn) in enumerate(((-3.2, -6.4, 22.5), (3.2, -6.4, -22.5), (0, -8.0, 0))):
        o.box(f"cristal_{n}", (x, y, 0), (0.9, 2.2, 0.9), "amethyst", rot=("z", -turn) if turn else None, glow=8, tone=1.0)
    for f in ("south", "north", "east", "west"):
        o.live("caña", f, pulse(0.22))
    return o


def blade(o, mat, long, glow=False):
    o.box("hoja", (0.1, long / 2, 0), (2.2, long, 0.8), mat, glow=glow)
    o.box("filo", (-1.25, long / 2 - 0.2, 0), (0.7, long - 0.8, 0.4), mat, tone=1.2, glow=glow)
    o.box("lomo", (0.9, long * 0.42, 0), (0.7, long * 0.8, 1.0), mat, tone=-1.2, glow=glow)
    o.box("punta", (-0.15, long + 0.1, 0), (1.9, 1.9, 0.7), mat, rot=("z", 45), glow=glow, tone=0.4)


def hunting_knife():
    o = mango("hunting_knife", "leather", "gold")
    o.box("sangre", (0, 3.6, 0), (0.5, 5.0, 0.95), "steel", tone=-1.4)
    blade(o, "blade", 8.4)
    for n in range(3):  # la sierra del lomo
        o.box(f"sierra_{n}", (1.35, 1.6 + 1.5 * n, 0), (0.8, 0.8, 0.7), "blade", rot=("z", 45), tone=-0.8)
    for n in range(3):
        o.box(f"vuelta_{n}", (0, -2.0 - 1.5 * n, 0), (1.75, 0.5, 1.65), "leather", tone=0.9)
    o.box("correa", (0.9, -7.6, 0.6), (0.4, 2.4, 0.4), "leather", tone=0.6, rot=("z", 22.5))
    return o


def nen_knife():
    o = mango("nen_knife", "violet", "gold", frames=12, ticks=2)
    blade(o, "nen", 9.0, glow=12)
    o.box("gema", (0, -0.4, 0), (1.3, 1.3, 2.2), "teal", rot=("z", 45), glow=13, tone=1.0)
    for n in range(3):
        o.box(f"vuelta_{n}", (0, -2.0 - 1.5 * n, 0), (1.75, 0.4, 1.65), "gold", tone=-0.4)

    def flame(px, t):  # el aura que la envuelve: lenguas que suben por los lados
        h, w = px.shape[:2]
        px[..., 3] = 0
        for y in range(h):
            for x in range(w):
                side, up = abs(x + 0.5 - w / 2) / (w / 2), 1 - (y + 0.5) / h
                lick = 0.80 + 0.20 * math.sin(6.2832 * (2 * t - up * 1.7) + (2.4 if x < w / 2 else 0))
                wide = lick * min(1, up * 5 + 0.35) * (1 - up ** 3)
                if side < wide:
                    edge = wide - side < 0.16
                    px[y, x] = rgb("effcff" if edge else "6fd4f5", 175 if edge else 60)
    o.box("aura", (0, 5.4, 0), (6.4, 13, 0.1), "nen", glow=15, hide="east west up down")
    o.box("aura_b", (0, 5.0, 0), (0.1, 11, 4.0), "nen", glow=15, hide="south north up down")
    o.live("aura_b", "east", flame).live("aura_b", "west", flame)
    o.live("hoja", "south", sweep(3, 1.3, 0.2)).live("hoja", "north", sweep(3, 1.3, 0.2))
    return o.live("aura", "south", flame).live("aura", "north", flame)


def nen_cuffs():
    """Dos argollas de metal oscuro, con el aura corriendo por dentro, y dos eslabones. Una va en los dedos; la otra cuelga, girada, a un lado."""
    o = held(Cosa("nen_cuffs", frames=16, ticks=3, blend=True), "colgar", first=((0, -24, 10), (-2.8, 5.7, 0.2), 0.48), third=((90, 0, 0), (0, -1.8, -2.0), 0.62), fixed=((0, 180, 0), (0, 0, 0), 0.9))
    lean, r = 22.5, 3.6
    dx, dy = math.sin(math.radians(lean)), -math.cos(math.radians(lean))  # hacia dónde cae la cadena
    on = lambda at, far, off=0.0: (at[0] + dx * far - dy * off, at[1] + dy * far + dx * off, 0)
    runs = lambda k: lambda px, t: light(px, 0.72 + 0.75 * max(0, math.cos(6.2832 * (t - k))) ** 6)  # una luz que da la vuelta
    for who, far, turn, way in (("alta", -5.45, 0, 1), ("baja", 5.45, lean, -1)):
        at = on((0, 0), far)
        aro(o, who, r, 1.2, 2.0, "iron", at=at, turn=turn, tone=0.8)
        aro(o, f"{who}_luz", r - 1.0, 0.75, 1.8, "amethyst", at=at, turn=turn, glow=7, tone=0.8)
        for n in range(4):
            for b in ("", "b"):
                k = (n * 2 + (1 if b else 0)) / 8
                for f in ("south", "north", "up", "down", "east", "west"):
                    if f in ("south", "north") or f == {0: "down", 1: "west", 2: "up", 3: "east"}[n]:
                        o.live(f"{who}_luz_{n}{b}", f, runs(k * way))
        lock = on((0, 0), far + way * (r - 0.35))
        o.box(f"{who}_cierre", lock, (2.8, 2.0, 2.8), "iron", rot=("z", lean), tone=1.5)
        o.box(f"{who}_sello", lock, (1.0, 1.0, 3.2), "amethyst", rot=("z", lean), glow=9, tone=1.2)
        hinge = on((0, 0), far - way * (r - 0.5))
        o.box(f"{who}_bisagra", hinge, (1.6, 1.7, 2.6), "iron", rot=("z", lean), tone=1.2)
    for n, (far, face) in enumerate(((-0.72, True), (0.72, False))):
        for s in (-1, 1):
            side = on((0, 0), far, s * 0.62) if face else (*on((0, 0), far)[:2], s * 0.62)
            o.box(f"eslabon_{n}{'ab'[s > 0]}", side, (0.5, 2.1, 0.55), "iron", rot=("z", lean), tone=1.2)
            o.box(f"eslabon_{n}{'cd'[s > 0]}", on((0, 0), far + s * 0.95), (1.75, 0.5, 0.55) if face else (0.55, 0.5, 1.75), "iron", rot=("z", lean), tone=0.6)
    return o


def bone_spike():
    """La Púa de hueso de las Espinas: un fémur afilado que aún lleva su vértebra por guarda y las costillas a medio abrir. Se empuña por el cuello del hueso."""
    o = held(Cosa("bone_spike"), "empuñar", first=((-20, -74, 10), (1.0, 3.4, -0.2), 0.62), third=((18, 90, 0), (0, 6.4, 0.6), 0.86), fixed=((0, 180, 45), (0, -1.5, 0), 0.72))
    for n, (x, z) in enumerate(((-0.95, 0.3), (0.95, 0.3), (0, -0.9))):  # los nudos de la punta de un hueso
        o.box(f"nudo_{n}", (x, -7.5, z), (1.7, 1.8 - 0.1 * n, 1.7), "bone", rot=("y", 45), tone=0.2 - 0.2 * n)
    o.box("cuello", (0, -6.3, 0), (1.9, 1.3, 1.7), "bone", tone=-0.3)
    o.box("puño", (0, -3.7, 0), (1.35, 5.4, 1.3), "bone", tone=-0.7)
    for n in range(3):  # las vértebras de la empuñadura
        o.box(f"anillo_{n}", (0, -5.0 + 1.55 * n, 0), (1.9, 0.75, 1.85), "bone", tone=0.3)
    o.box("vertebra", (0, -0.3, 0), (3.0, 1.9, 2.5), "bone", tone=0.1)
    o.box("vertebra_b", (0, -0.1, 0), (2.5, 2.5, 2.0), "bone", rot=("y", 45), tone=-0.5)
    for s, grow in ((1, 1.0), (-1, 0.78)):  # dos costillas, una más corta que la otra: suben y se cierran hacia la hoja
        k = "ab"[s < 0]
        o.box(f"costilla_{k}0", (s * 2.3, 0.3, 0), (2.4, 1.05, 1.1), "bone", rot=("z", 22.5 * s), tone=0.1)
        o.box(f"costilla_{k}1", (s * 3.55, 0.9 + 1.2 * grow, 0.02), (0.95, 2.9 * grow, 0.95), "bone", rot=("z", -22.5 * s), tone=0.4)
        o.box(f"costilla_{k}2", (s * 3.75, 1.3 + 3.3 * grow, 0), (0.7, 2.2 * grow, 0.7), "bone", rot=("z", 22.5 * s), tone=0.8)
    for n, (x, y, w, h, d) in enumerate(((0, 3.2, 2.5, 5.2, 1.5), (0.15, 7.9, 2.0, 4.8, 1.25), (0.45, 12.1, 1.45, 4.2, 1.0), (0.85, 15.4, 0.95, 3.2, 0.75), (1.2, 17.6, 0.5, 1.9, 0.5))):  # la hoja, que se va torciendo
        o.box(f"hoja_{n}", (x, y, 0), (w, h, d), "bone", tone=0.1 + 0.15 * n)
        if n < 4:
            o.box(f"filo_{n}", (x - w / 2 - 0.15, y + 0.1, 0), (0.6, h - 0.5, 0.45), "bone", tone=1.6)
        if n < 3:
            o.box(f"surco_{n}", (x + 0.15, y, 0), (0.45, h - 1.0, d + 0.06), "bone", tone=-1.9, hide="east west up down")
    for n in range(4):  # las espinas del lomo, cada vez más chicas
        x, y, k = (1.55, 1.45, 1.35, 1.35)[n], 3.4 + 3.1 * n, 1 - 0.14 * n
        o.box(f"espina_{n}", (x, y, 0), (0.95 * k, 2.3 * k, 0.8 * k), "bone", rot=("z", -45), tone=0.3)
        o.box(f"espina_{n}b", (x + 1.05 * k, y + 1.25 * k, 0), (0.5 * k, 1.7 * k, 0.45 * k), "bone", rot=("z", -22.5), tone=1.2)
    return o



def willful_blade():
    """El Arma con voluntad: una hoja casi negra que es carne por dentro. El filo es una encía con dientes de tiburón, las venas le laten hacia el ojo de la guarda, y la cola le cuelga del pomo."""
    o = held(Cosa("willful_blade", frames=40, ticks=2, blend=True), "empuñar", first=((-14, -62, 14), (1.4, 4.0, -0.4), 0.56), third=((14, -90, 0), (0, 8.6, 0.8), 0.92), fixed=((0, 180, 45), (-3.6, -3.6, 0), 0.66), ground=((0, 0, 0), (0, 2, 0), 0.5))
    beat = lambda t: max(math.exp(-((t % 0.5 - 0.06) / 0.035) ** 2), 0.75 * math.exp(-((t % 0.5 - 0.16) / 0.04) ** 2))  # dos latidos y un descanso

    def flow(top, tall, low=0.9):  # el aura que se ha comido baja de la punta al ojo
        def fn(px, t):
            h = px.shape[0]
            for y in range(h):
                up = (top - tall * (y + 0.5) / h + 10) / 32
                px[y, :, :3] = np.clip(px[y, :, :3] * (low + 0.8 * beat((t + up * 0.8) % 1)) + 60 * beat((t + up * 0.8) % 1), 0, 255)
        return fn

    def vein(name, x, y, long, turn, wide, d, glow=10, tone=0.9):  # una caja que asoma por los dos lados de la hoja
        o.box(name, (x, y, 0), (wide, long, d), "amethyst", rot=("z", turn) if turn else None, glow=glow, tone=tone, hide="up down")
        for f in ("south", "north", "east", "west"):
            o.live(name, f, flow(y + long / 2, long))

    # ── La hoja: se ensancha hacia arriba y acaba en gancho, del lado del filo
    body = ((0.3, 3.4, 4.4, 5.6, 1.6), (0.45, 8.7, 4.8, 5.4, 1.5), (0.5, 13.9, 5.2, 5.4, 1.4), (0.25, 18.1, 4.6, 3.6, 1.25))
    for n, (x, y, w, h, d) in enumerate(body):
        o.box(f"hoja_{n}", (x, y, 0), (w, h, d), "night", tone=0.1 * n)
        o.box(f"lomo_{n}", (x + w / 2 + 0.1, y - 0.2, 0), (0.9, h - 0.3, d + 0.5), "night", tone=0.7)
    for n, (x, y, size, d) in enumerate(((0.1, 19.75, 3.35, 1.15), (-0.95, 21.15, 2.3, 1.0), (-1.95, 22.2, 1.45, 0.85))):  # el gancho: cada trozo más pequeño y más a un lado
        o.box(f"punta_{n}", (x, y, 0), (size, size, d), "night", rot=("z", 45), tone=0.2 + 0.2 * n)
    o.box("punta_lomo", (1.3, 21.0, 0), (0.95, 3.5, 1.65), "night", rot=("z", 45), tone=0.9)
    o.box("punta_filo", (-2.7, 23.0, 0), (1.0, 1.0, 0.7), "bone", rot=("z", 45), tone=0.8)
    o.box("punta_aguja", (-3.2, 23.5, 0), (0.55, 0.9, 0.5), "bone", rot=("z", 45), tone=1.4)
    for n, (x, y) in enumerate(((3.45, 7.0), (3.75, 12.2), (3.6, 16.6))):  # los nudos del lomo, donde se juntan los tendones
        o.box(f"tendon_{n}", (x, y, 0), (1.1, 1.9, 1.5), "night", rot=("z", -22.5), tone=1.2)

    # ── La boca: una encía a lo largo del filo, y cada diente, tres piezas que se tuercen hacia la guarda
    for n, (x, y, w, h, d) in enumerate(body):
        o.box(f"encia_{n}", (x - w / 2 - 0.15, y, 0), (1.0, h - 0.15, d + 0.35), "gum", tone=0.2)
    for n, (x, y, k) in enumerate(((-2.35, 2.5, 0.85), (-2.45, 4.9, 1.2), (-2.45, 7.2, 0.8), (-2.5, 9.5, 1.3), (-2.6, 12.0, 0.95), (-2.65, 14.5, 1.4), (-2.5, 17.1, 1.05), (-2.35, 19.5, 0.8))):
        for m, (dx, dy, s, d) in enumerate(((-0.1, 0, 1.55, 1.15), (-0.95, -0.35, 1.0, 0.85), (-1.6, -0.85, 0.6, 0.55))):
            o.box(f"diente_{n}{'abc'[m]}", (x + dx * k, y + dy * k, 0), (s * k, s * k, d), "bone", rot=("z", 45), tone=-0.8 + 1.0 * m)

    # ── Las venas: un tronco que da tumbos y una rama hacia casi cada diente
    for n, (x, y, long, turn) in enumerate(((0.3, 2.9, 3.0, 0), (-0.05, 5.5, 2.9, 22.5), (-0.05, 8.1, 2.9, -22.5), (0.5, 10.6, 2.6, 0), (0.1, 13.0, 2.9, 22.5), (-0.1, 15.6, 2.9, -22.5), (0.0, 18.2, 2.9, 22.5))):
        vein(f"vena_{n}", x, y, long, turn, 0.75, 1.9 - 0.07 * n)
    for n, (x, y, long, s) in enumerate(((0.45, 4.2, 2.3, 1), (-0.55, 6.8, 2.5, -1), (0.35, 9.9, 3.2, -1), (0.6, 11.7, 2.4, 1), (-0.55, 14.3, 2.5, -1), (0.45, 16.9, 2.0, 1))):  # salen de un codo del tronco, hacia arriba
        k = 0.3536 * long
        vein(f"rama_{n}", x + s * k, y + k, long, -45 * s, 0.5, 1.8 - 0.07 * n, glow=8, tone=0.5)
        if s > 0:
            vein(f"rama_{n}b", x + 2 * k - 0.1, y + 2 * k + 0.55, 1.3, 0, 0.5, 1.76 - 0.07 * n, glow=7, tone=0.3)

    # ── La guarda: un párpado a cada lado del ojo, una garra que sube y otra que baja hacia la mano
    o.box("cabeza", (0, -0.9, 0), (6.9, 3.2, 2.8), "night", tone=0.3)
    o.box("cabeza_b", (0, -0.9, 0), (5.2, 4.8, 2.5), "night", tone=0.0)
    for n, x in enumerate((-1.85, -0.8, 0.25, 1.3)):  # muerde la raíz de la hoja
        o.box(f"colmillo_{n}", (x, 1.5, 0), (1.2, 1.2, 2.2), "bone", rot=("z", 45), tone=0.3)
    for k, (s, up) in {"a": (-1, 1), "b": (1, -1)}.items():
        o.box(f"garra_{k}0", (s * 4.2, -0.6 + 0.45 * up, 0), (2.9, 1.9, 2.0), "night", rot=("z", 22.5 * s * up), tone=0.6)
        o.box(f"garra_{k}1", (s * 5.8, -0.6 + 1.7 * up, 0), (1.5, 2.9, 1.5), "night", rot=("z", -22.5 * s * up), tone=0.9)
        o.box(f"garra_{k}2", (s * 6.0, -0.6 + 3.5 * up, 0), (0.95, 2.0, 0.95), "bone", rot=("z", 22.5 * s * up), tone=-0.2)
        o.box(f"garra_{k}3", (s * 5.3, -0.6 + 4.7 * up, 0), (0.55, 1.7, 0.55), "bone", rot=("z", 45 * s * up), tone=1.0)
    for n, z in enumerate((1, -1)):
        f, back = ("south", "north") if z > 0 else ("north", "south")
        o.box(f"ojo_{n}", (0, -0.9, z * 1.45), (5.3, 1.7, 0.5), "bone", glow=5, hide=back)
        o.box(f"ojo_{n}b", (0, -0.9, z * 1.44), (3.9, 3.5, 0.5), "bone", glow=5, hide=back)
        o.box(f"iris_{n}", (0, -0.9, z * 1.72), (5.5, 3.5, 0.1), "white", glow=10, hide=f"{back} east west up down")
        for m, s in enumerate((1, -1)):
            o.box(f"parpado_{n}{m}", (0, -0.9 + s * 1.85, z * 1.5), (3.9, 0.85, 1.1), "gum", tone=0.5 - 0.7 * m)
            for c in (-1, 1):
                o.box(f"parpado_{n}{m}{'ab'[c > 0]}", (c * 2.45, -0.9 + s * 1.1, z * 1.45), (2.2, 0.8, 1.05), "gum", rot=("z", -c * s * 45), tone=0.3 - 0.7 * m)

    def stare(flip):
        def fn(px, t):  # mira a la presa, a quien la lleva, y parpadea
            h, w = px.shape[:2]
            px[..., 3] = 0
            cx, cy, wide = (w - 1) / 2 + flip * (0 if t < 0.12 else -2 if t < 0.36 else -1 if t < 0.42 else 2 if t < 0.66 else 1 if t < 0.72 else 0), (h - 1) / 2, 0.35 + 1.0 * beat(t)
            for y in range(h):
                for x in range(w):
                    dx, dy = abs(x - cx), abs(y - cy)
                    r = math.hypot(dx, dy)
                    if r < 3.4:
                        slit = dx <= wide * (1 - dy / 4.5) or dx < 0.1  # la pupila, rajada: con cada latido se abre por el medio
                        px[y, x] = rgb("0a0410" if slit else "3b0f63" if r > 2.9 else "f3d2ff" if dx < 1.6 and 0.4 < dy < 1.6 and y < cy else "b45cff" if (x + y) % 2 or r < 1.6 else "8a35d6")
                    elif rnd("sangre", x, y) > 0.66:
                        px[y, x] = rgb("c77f8c")
            shut = {0: 0.5, 1: 1.0, 2: 1.0, 3: 0.5}.get(int((t - 0.84) * 40), 0) if t >= 0.84 else 0
            for y in range(h):
                if shut and (y < h * shut * 0.5 or y >= h - h * shut * 0.5):
                    px[y, :] = rgb("541b40" if y % 2 else "34112c")
            for y in range(h):
                for x in range(w):
                    if abs(x - (w - 1) / 2) + abs(y - (h - 1) / 2) > 6.5:  # las esquinas quedan fuera de los párpados
                        px[y, x, 3] = 0
        return fn
    o.live("iris_0", "south", stare(1)).live("iris_1", "north", stare(-1))

    # ── El puño, vendado, con la vena que también bebe de quien la lleva; el pomo y la cola
    o.box("puño", (0, -5.9, 0), (1.7, 7.0, 1.6), "leather", tone=-0.3)
    for n in range(4):
        o.box(f"venda_{n}", (0, -3.7 - 1.45 * n, 0), (2.0, 0.7, 1.9), "gum", tone=0.1, rot=("z", 22.5 if n % 2 else -22.5))
    for n, s in enumerate((-1, 1)):
        o.box(f"sangria_{n}", (s * 0.92, -5.9, 0.35 * s), (0.3, 6.6, 0.5), "amethyst", glow=6, hide="up down")
        for f in ("east", "west", "south", "north"):
            o.live(f"sangria_{n}", f, flow(-2.6, 6.6, 0.5))
    o.box("pomo", (0, -9.9, 0), (2.5, 1.9, 2.5), "night", rot=("y", 45), tone=0.7)
    o.box("pomo_b", (0, -9.9, 0), (2.1, 2.5, 2.1), "night", tone=0.2)
    for n, (x, y, w, h, turn) in enumerate(((0.25, -11.8, 1.5, 2.3, 22.5), (1.15, -13.3, 1.1, 2.1, 45), (2.35, -14.0, 0.7, 1.9, 45))):
        o.box(f"cola_{n}", (x, y, 0), (w, h, w), "night", rot=("z", turn), tone=0.4 + 0.3 * n)
    o.box("aguijon", (3.35, -13.9, 0), (0.55, 1.5, 0.55), "bone", rot=("z", -45), tone=0.6)

    def sip(px, t):  # hilos de aura que los dientes se van tragando
        h, w = px.shape[:2]
        px[..., 3] = 0
        for k in range(7):
            y0, at = int((k + 0.5) / 7 * h + 2 * rnd("hilo", k)), (t * (1 + k % 2) + rnd("sale", k)) % 1
            for x in range(w):
                far = at * (w + 6) - 3 - x
                if 0 <= far < 5:
                    y = y0 + round(1.3 * math.sin(x * 0.9 + k))
                    if 0 <= y < h:
                        px[y, x] = rgb("f0c8ff" if far < 1.2 else "b45cff", round(190 * (1 - far / 5)))
    o.box("aura", (-5.3, 10.6, 0), (4.0, 19, 0.1), "amethyst", glow=12, hide="east west up down")
    return o.live("aura", "south", sip).live("aura", "north", lambda px, t: (sip(px, t), px.__setitem__(slice(None), px[:, ::-1].copy())) and None)


ALL = [hunter_phone, hunter_card, silver_cup_leaf, hunter_computer, nen_book, card_book, hunter_profile, nameless_compass, continent_map, knotted_cord, porpora_key, ojo_de_aura, gacha_token, hunter_robe, hunting_knife, nen_knife, nen_cuffs, bone_spike, willful_blade]

# El dibujo del inventario de los que todavía no existen como objeto, a mano y de 16 × 16.
DIBUJOS = {"bone_spike": ("""
..............ow
.............owb
...........oowbo
...........owbdo
.........oowbdo.
......o..owbdoo.
......woowbdowo.
.......owbbdo.o.
....oo.owbdoowo.
....owowbbdo.o..
.....obwbdooo...
......obbowwwo..
.....owdbboooo..
..oowdoobbo.....
.owbdo..oo......
.obdo...........
""", {"o": "4f4230", "d": "a08d69", "b": "d8caa4", "w": "fffbec"})}
