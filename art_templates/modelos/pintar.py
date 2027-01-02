"""Pinta en grises la textura de una bestia de Nen a partir de lo que prepara taller.js. El juego la tiñe del color del aura.

    python pintar.py modelo.json textura.png [prueba]

Cada píxel sabe a qué punto del cubo corresponde: así las luces y los mechones siguen de una cara a otra. Con «prueba» pinta
una cuadrícula de colores para ver si alguna cara está estirada o del revés.
"""
import json
import math
import os
import sys
from functools import lru_cache

import numpy as np
from PIL import Image

import mariposa
import pincel

SCALE = 2  # píxeles por unidad: 32 por bloque
RAMP = [46, 62, 80, 98, 116, 132, 147, 161, 174, 186, 197, 207, 217, 226, 234, 241, 247, 252, 255]


def noise(*key):
    """Un número fijo entre 0 y 1 para cada sitio."""
    h = 2166136261
    for k in key:
        for ch in str(k):
            h = ((h ^ ord(ch)) * 16777619) & 0xFFFFFFFF
    h ^= h >> 13
    h = (h * 1274126177) & 0xFFFFFFFF
    return ((h ^ (h >> 16)) & 0xFFFF) / 65535.0


AXIS = {"east": 0, "west": 0, "up": 1, "down": 1, "north": 2, "south": 2}


def faces(cube):
    """Por cada cara: su rectángulo y una función que pasa de (s, t), de 0 a 1 en el sentido de su UV, a un punto del cubo."""
    w, h, d = cube["size"]
    return {
        "north": (cube["faces"]["north"], lambda s, t: ((1 - s) * w, (1 - t) * h, 0), (w, h)),
        "south": (cube["faces"]["south"], lambda s, t: (s * w, (1 - t) * h, d), (w, h)),
        "east": (cube["faces"]["east"], lambda s, t: (w, (1 - t) * h, (1 - s) * d), (d, h)),
        "west": (cube["faces"]["west"], lambda s, t: (0, (1 - t) * h, s * d), (d, h)),
        "up": (cube["faces"]["up"], lambda s, t: (s * w, h, t * d), (w, d)),
        "down": (cube["faces"]["down"], lambda s, t: (s * w, 0, (1 - t) * d), (w, d)),
    }


LIGHT = {"up": 0.06, "north": 0.02, "south": -0.02, "east": 0.0, "west": 0.0, "down": -0.24}


def edge(p, size, axis_out):
    """Lo cerca que está de un canto, en unidades: 0 es el borde."""
    return min((min(p[i], size[i] - p[i]) for i in range(3) if i != axis_out and size[i] > 1), default=9)


@lru_cache(None)
def grain(name, c):
    return tuple(c[k] + noise(name, "junta", k, *c) for k in range(3))


def facets(cube, p, wide):
    """La roca está partida en facetas: a cuál pertenece este punto, cuál es la de al lado y lo lejos que queda la junta. Sigue de una cara a otra."""
    name, best = cube["name"], []
    at = [p[k] / wide for k in range(3)]
    cell = [math.floor(v) for v in at]
    for dx in (-1, 0, 1):
        for dy in (-1, 0, 1):
            for dz in (-1, 0, 1):
                c = (cell[0] + dx, cell[1] + dy, cell[2] + dz)
                best.append((math.dist(at, grain(name, c)), c))
    best.sort()
    return best[0][1], best[1][1], (best[1][0] - best[0][0]) * wide


def flat(p, face):
    """El mismo punto sin contar lo hondo que está la cara: una junta casi paralela a ella la mancharía entera."""
    axis = {"east": 0, "west": 0, "up": 1, "down": 1, "north": 2, "south": 2}[face]
    return [3.5 + 11 * (face in ("east", "up", "north")) if k == axis else p[k] for k in range(3)]


def lit_crack(cube, face, p):
    """Por algunas juntas asoma la luz de dentro: 1 en el hilo y algo menos a los lados."""
    if not cube["opt"].get("vein"):
        return 0.0
    wide = cube["opt"]["vein"]  # con un número, lo grandes que son los trozos; con True, los de siempre
    a, b, gap = facets(cube, flat(p, face), 6.5 if wide is True else wide)
    thin, halo = (0.5, 1.1) if wide is True else (0.3, 0.8)
    return 0.0 if noise(cube["name"], "luz", *sorted((a, b))) < 0.45 else 1.0 if gap < thin else 0.45 if gap < halo else 0.0


def torn_flesh(cube, face, p):
    """Carne de monstruo, hecha de trozos: cuál es este, cuál el de al lado, lo lejos que queda la junta y, si está abierta, cuánto: 1, abierta; 2, además encendida.

    big, lo grandes que son; along, hacia dónde se alargan (0, 1 o 2; si no se dice, a lo largo de la pieza); seam, el color de las juntas abiertas; open, cuántas lo están; lit, cuántas de esas dan luz (0 a 1).
    """
    size, opt = cube["size"], cube["opt"]
    long = opt.get("along", max(range(3), key=lambda a: size[a]))
    q = [v * (0.55 if k == long else 1) for k, v in enumerate(flat(p, face))]
    a, b, gap = facets(cube, q, opt.get("big", 4.4))
    edge_id = sorted((a, b))
    split = opt.get("seam") and gap < 0.62 and noise(cube["name"], "abierta", *edge_id) < opt.get("open", 0.5)
    return a, b, gap, 0 if not split else 2 if noise(cube["name"], "encendida", *edge_id) < opt.get("lit", 0) else 1


def burning(cube, p):
    """Una pluma que se vuelve fuego: lo encendido que está este punto (0 a 1) y si ya no hay pluma. heat: el calor en la raíz y en la punta."""
    size, opt, wide = cube["size"], cube["opt"], cube["size"].index(1)
    flow = {"z": 2, "y": 1, "down": 1}[opt.get("flow", "z")]
    across = 3 - flow - wide
    along = p[flow] / size[flow]
    if opt.get("flow") == "down":
        along = 1 - along
    mid, half = p[across] - size[across] / 2, size[across] / 2
    a, b = opt.get("heat", [0, 1])
    lick = 0.22 * (noise(cube["name"].replace("left", "right"), "lengua", int((mid + 20) * 1.4)) - 0.5)
    hot = max(0.0, min(1.0, (a + (b - a) * along + lick - 0.45) / 0.45))
    gone = False
    if opt.get("tip"):  # la punta, en llama: se afila y va comida a bocados
        k = max(0.0, (along - 0.42) / 0.58)
        gone = abs(mid) > half * (1 - k ** 1.7) + 0.7 * (noise(cube["name"], "bocado", int(p[flow] * 1.1), mid > 0) - 0.42) * (k > 0) + 0.02
    return hot, gone, along, mid, half


def licks(cube, p):
    """Una lengua de aura, de pie: tres puntas que se tuercen. Si este punto es de alguna, y lo dentro que está (0 en el borde, 1 en el medio)."""
    w, h, _ = cube["size"]
    up, side, turn, best = p[1] / h, (p[0] - w / 2) / (w / 2), noise(cube["name"], "vuelta") * 6, 0.0
    for middle, tall, wide in ((-0.5, 0.74, 0.5), (0.04, 1.0, 0.62), (0.52, 0.6, 0.46)):
        reach = wide * (1 - (up / tall) ** 1.4) if up < tall else 0.0
        off = abs(side - middle * (0.7 + 0.5 * up) - 0.14 * up * math.sin(up * 7 + turn + middle * 3))
        if off < reach:
            best = max(best, 1 - off / reach)
    return best


def ragged(cube, face, p):
    """Tela rota o pelo: el bajo («down»), o lo de arriba («up»), acaba en picos. La tela, además, lleva algún agujero; con whole, no."""
    size, axis = cube["size"], {"east": 0, "west": 0, "up": 1, "down": 1, "north": 2, "south": 2}[face]
    end = p[1] if cube["opt"]["torn"] == "down" else size[1] - p[1]
    if axis == 1:
        return end < 0.5
    side, name = p[2] if axis == 0 else p[0], cube["name"]
    tooth = abs((side + 5 * noise(name, face, "corte")) / 2.6 % 1.0 - 0.5) * 2
    deep = min(4.5, size[1] * 0.4) * (0.25 + 0.75 * noise(name, face, "pico", int(side / 1.3))) * tooth
    return end < deep or (size[1] > 6 and not cube["opt"].get("whole") and noise(name, face, "roto", int(p[1] / 1.2), int(side / 1.2)) < 0.03)


def ringed(cube, p):
    """Un aro de sonido: si este punto es de alguno. rings: [desde, hasta], del centro (0) al borde (1). Los cantos de la lámina no se pintan."""
    wide = cube["size"].index(1)
    a, b = [k for k in range(3) if k != wide]
    x, y = (abs(p[k] / cube["size"][k] * 2 - 1) for k in (a, b))
    r = max(x, y, (x + y) * 0.73)  # de ocho lados: redondo, pero de cubos
    return any(i <= r <= j for i, j in cube["opt"].get("rings", [[0.74, 0.98]]))


def zigzag(cube, face, p):
    """La franja de un pantalón de deporte: opt.band por dentro, un ribete en dientes de sierra de opt.line y, fuera, su propio color."""
    opt, (w, h, d) = cube["opt"], cube["size"]
    if AXIS[face] == 1:
        return opt["paint"]
    off = abs(p[2] - d / 2) if AXIS[face] == 0 else d / 2
    reach = d * 0.27 + abs((p[1] / opt.get("tooth", 3.6)) % 1 - 0.5) * 3.4
    return opt["band"] if off < reach - 1 else opt["line"] if off < reach else opt["paint"]


def striped(cube, face, p):
    """Rayas de tigre sobre el pelo: si este punto cae en una. Nacen en el lomo, bajan torciéndose y se afilan; siguen de un cubo a otro.

    stripes: {"along": "z" en el tronco, "y" en las patas; "step": cada cuánto; "wide": lo ancha; "reach": hasta dónde baja (1, el cubo entero); "ring": si da la vuelta entera}
    """
    o, (w, h, d) = cube["opt"]["stripes"], cube["size"]
    at, axis = [cube["from"][k] + p[k] for k in range(3)], AXIS[face]
    if o.get("along", "z") == "z":
        if axis == 2:
            return False
        along, deep, full = at[2], 0.0 if face == "up" else h - p[1], h
        if face == "down" and not o.get("ring"):
            return False
    else:  # en las patas nacen por detrás y por fuera
        if axis == 1:
            return False
        along, deep, full = at[1], d - p[2] if axis == 0 else 0.0, d
        if face == "north":  # por delante solo asoman las puntas, desde fuera
            deep, full = w - p[0] if at[0] > 0 else p[0], w * 0.7
    step, side = o.get("step", 3.6), "mismo" if o.get("ring") else "dentro" if face in ("west", "east") and (at[0] < 0) == (face == "east") else "fuera"
    along += 0.0 if o.get("ring") else 0.22 * deep + 0.45 * math.sin(deep * 0.9 + along * 0.4)
    for c in (math.floor(along / step) + k for k in (-1, 0, 1)):
        a, b = noise("raya", c, step), noise("largo", c, step)
        long = 99 if o.get("ring") else max(1.0, full * o.get("reach", 0.8) * (0.55 + 0.6 * b) * (0.5 if side == "dentro" else 1))
        half = o.get("wide", 1.5) / 2 * (0.75 + 0.5 * a) * (1 if o.get("ring") else max(0.0, 1 - (deep / long) ** 1.5))
        if face == "up" and not o.get("ring") and abs(at[0]) < 0.5 and a > 0.6:
            continue  # alguna se parte en el lomo
        if abs(along - (c + 0.3 + 0.4 * a) * step) < half:
            return True
    return False


def zone(cube, face, p):
    """Manchas de otro color que siguen de un cubo a otro: la panza blanca de una orca, una silla gris. Devuelve el material que da el color, o None.

    zones, medidas en el modelo y no en el cubo, y manda la última que toque. rough: lo roto del borde, en unidades; sin él, limpio:
        {"paint": "pale", "under": [[z, y], …]}                      por debajo de esa línea, que va de delante atrás
        {"paint": "lining", "lining": true}                          el forro de un ala o de una capa: la cara que mira hacia dentro o hacia abajo
        {"paint": "pale", "oval": [z, y, largo, alto, grados]}       un óvalo en los costados; con grados, sube hacia atrás. above: también por arriba, mirando solo lo que se aleja en z y en x
        {"paint": "violet", "slash": [[z, arriba, abajo, ancho], …], "lean": grados}  franjas que nacen arriba, caen inclinadas hacia atrás y se afilan hasta abajo; cruzan el lomo
    """
    o, a = cube.get("origin") or [0, 0, 0], math.radians((cube.get("rot") or [0, 0, 0])[0])
    x, y, z = (cube["from"][k] + p[k] for k in range(3))
    dy, dz = y - o[1], z - o[2]
    y, z = o[1] + dy * math.cos(a) - dz * math.sin(a), o[2] + dy * math.sin(a) + dz * math.cos(a)
    rough, found = cube["opt"].get("rough", 0) * (noise("borde", int((z + 200) * 0.8), int((y + 200) * 0.8)) - 0.5), None
    for spot in cube["opt"]["zones"]:
        if "lining" in spot:
            mid = [cube["from"][k] + cube["size"][k] / 2 for k in range(3)]
            inside = {"up": False, "down": True, "east": mid[0] < 0, "west": mid[0] > 0, "north": mid[2] > 0, "south": mid[2] < 0}[face]
        elif "under" in spot:
            line = spot["under"]
            k = next((i for i in range(1, len(line)) if z <= line[i][0]), len(line) - 1)
            (z0, y0), (z1, y1) = line[k - 1], line[k]
            inside = face != "up" and y < y0 + (y1 - y0) * max(0.0, min(1.0, (z - z0) / (z1 - z0))) + rough
        elif "slash" in spot:
            lean = math.tan(math.radians(spot.get("lean", 0)))
            inside = face != "down" and any(y > low and abs(z - at - (top - min(y, top)) * lean) < wide / 2 * min(1.0, (y - low) / (top - low) * 1.7) for at, top, low, wide in spot["slash"])
        else:
            cz, cy, rz, ry, turn = spot["oval"]
            b = math.radians(turn)
            u, v = (z - cz) * math.cos(b) + (y - cy) * math.sin(b), (y - cy) * math.cos(b) - (z - cz) * math.sin(b)
            if spot.get("above") and face == "up":
                v = abs(x) * 0.3
            inside = face not in (("down",) if spot.get("above") else ("up", "down")) and math.hypot(u / rz, v / ry) < 1 + rough * 0.3
        found = spot["paint"] if inside else found
    return found


def tone(cube, face, p, s, t):
    size, mat, opt = cube["size"], cube["mat"], cube["opt"]
    w, h, d = size
    ix, iy, iz = (int(v * SCALE) for v in p)
    axis = {"east": 0, "west": 0, "up": 1, "down": 1, "north": 2, "south": 2}[face]
    v = LIGHT[face] + opt.get("shade", 0.0)
    name = cube["name"].replace("left", "right")
    n = noise(name, face.replace("west", "east"), ix, iy, iz)
    if mat in ("fur", "face", "muzzle"):
        y = cube["from"][1] + p[1]  # la altura de verdad: la luz no vuelve a empezar en cada cubo
        v += 0.57
        if cube["sheet"] in ("wing", "right_wing", "left_wing"):
            v += 0.16 + (0.16 if face == "down" else 0.0)  # el brazo del ala va emplumado: tan claro como lo demás
        elif mat == "fur" and y < 14:
            v += 0.16 * (1 - y / 14)  # las patas se aclaran hacia el casco
        elif mat == "fur" and axis != 1:
            v += 0.14 * (min(y, 26) - 20) / 8
        elif axis != 1 and h > 2:
            v += 0.08 * (p[1] / h - 0.5)
        # Pinceladas de pelo: rayas cortas que caen hacia atrás, unas más claras y otras más oscuras.
        if axis != 1:
            across, down = (iz if axis == 0 else ix), iy + (iz if axis == 0 else 0) // 2
            stroke = noise(name, axis, across, down // 4)
            v += 0.055 if stroke > 0.86 else -0.055 if stroke < 0.16 else 0.0
        else:
            stroke = noise(name, axis, ix, iz // 5)
            v += 0.04 if stroke > 0.84 else -0.05 if stroke < 0.2 else 0.0
        if opt.get("dapple") and axis != 1:  # rodado: lunares claros en la grupa
            cy, cz = iy // 5, (iz if axis == 0 else ix) // 5
            oy, oz = iy % 5, (iz if axis == 0 else ix) % 5
            if noise(name, "lunar", cy, cz) > 0.45 and 1 <= oy <= 3 and 1 <= oz <= 3:
                v += 0.09 if (oy, oz) not in ((1, 1), (1, 3), (3, 1), (3, 3)) else 0.03
        if opt.get("under"):  # lo que queda debajo del ala o de la crin, en sombra
            v -= opt["under"] * max(0.0, min(1.0, (p[1] / h - 0.45) / 0.55))
        near = edge(p, size, axis)
        if min(size) > 2 and near < 0.5 and axis != 1:
            v += 0.07 if p[1] > h - 0.5 else -0.09 if p[1] < 0.5 else -0.035
        if mat == "muzzle":
            v -= 0.14
        if opt.get("stripes") and striped(cube, face, p):
            v = 0.13 + 0.05 * n + LIGHT[face] * 0.5
    elif mat == "hoof":
        v += (0.27 if opt.get("cleft") else 0.42) + 0.05 * (n - 0.5)
        if opt.get("cleft"):  # el casco del puño y de la bota: pared oscura que aclara hacia abajo, con la hendidura delante
            v += 0.12 * (1 - p[1] / h)
            if face == "north" and abs(p[0] - w / 2) < 0.5:
                v -= 0.16
        elif p[1] > h - 0.6:
            v += 0.26  # la corona del casco
        elif iy % 2 == 0:
            v -= 0.05
    elif mat == "beak":  # pico y uñas: liso, con el lomo muy claro, vetas a lo largo y la punta oscura
        v = LIGHT[face] * 0.7 + 0.60 + opt.get("shade", 0.0) + 0.14 * (p[1] / h - 0.5) - (0.05 if int((p[1] * 2 + p[2] * 0.5)) % 4 == 0 else 0.0)
        if axis != 1 and p[1] > h - 0.5:
            v += 0.16
        if opt.get("tip"):
            v -= 0.10 * (1 - p[1] / h if h > d else 1 - p[2] / d)
    elif mat == "metal":
        v = LIGHT[face] * 0.4 + (0.60 if p[1] > h - 0.5 else 0.46 if p[1] > 0.5 and h > 1 else 0.36)
    elif mat == "hull":  # chapa de robot: cada cara es un panel, con su junta, sus remaches en las esquinas, el canto de arriba pelado y algún arañazo. panel: a cuánto del borde va la junta (0, sin ella)
        a, b = [(p[i], size[i]) for i in range(3) if i != axis]
        near, seam = edge(p, size, axis), opt.get("panel", 2)
        big = min(a[1], b[1]) >= 9 and seam
        v = 0.53 + opt.get("shade", 0.0) + LIGHT[face] * 1.5 + 0.13 * (p[1] / h - 0.5) * (axis != 1) + 0.05 * (noise(name, axis, "cepillado", int(p[1] if axis != 1 else p[2])) - 0.5)
        v += (0.17 if p[1] > h - 1 else -0.15 if p[1] < 1 else 0.04 if near < 1 else 0.0) if axis != 1 and h > 2 else 0.08 if near < 1 else 0.0
        if big:
            v += -0.20 if seam <= near < seam + 1 else 0.07 if seam + 1 <= near < seam + 2 else 0.0
            v += 0.24 if all(seam - 1 <= min(q, s - q) < seam for q, s in (a, b)) else 0.0
        v += 0.20 if near < 2 and noise(name, "mella", int(p[0] / 2), int(p[1] / 2), int(p[2] / 2)) > 0.94 else 0.0
        line = a[0] + b[0] * 0.55 + noise(name, face, "sesgo") * 31
        v += 0.12 if line % 17 < 0.9 and noise(name, face, "arañazo", int(line / 17), int(b[0] / 5)) > 0.62 else 0.0
        v -= 0.07 * (1 - p[1] / h) if axis != 1 and noise(name, axis, "chorreo", int(a[0] if axis == 2 else b[0])) > 0.86 else 0.0
    elif mat == "grille":  # rejilla: ranuras oscuras de lado a lado, dentro de un marco. flow: «y», de arriba abajo
        k = int(p[1] if opt.get("flow") != "y" else p[0] if axis != 0 else p[2])
        v = 0.52 + opt.get("shade", 0.0) + LIGHT[face] + (0.14 if p[1] > h - 1 else 0.0) if edge(p, size, axis) < 1 or axis == 1 else 0.10 if k % 2 else 0.44 + opt.get("shade", 0.0)
    elif mat == "rod":  # vástago de pistón: pulido, con un brillo a lo largo y un anillo cada tanto
        long = opt.get("along", max(range(3), key=lambda i: size[i]))
        k = [i for i in range(3) if i not in (axis, long)][0] if axis != long else (long + 1) % 3
        side = p[k] / size[k]
        v = 0.50 + opt.get("shade", 0.0) + LIGHT[face] + (0.34 if 0.2 < side < 0.45 else -0.16 if side > 0.8 else 0.0) - (0.22 if p[long] % opt.get("ring", 7) < 1 else 0.0)
    elif mat == "hazard":  # franjas de aviso, en diagonal: claras y oscuras, con la pintura saltada
        a, b = [p[i] for i in range(3) if i != axis]
        v = (0.86 if (a + b) % 6 < 3 else 0.10) + opt.get("shade", 0.0) + LIGHT[face]
        v = 0.40 if noise(name, face, "saltada", int(a / 1.5), int(b / 1.5)) > 0.84 else v
    elif mat == "gem":
        c = math.hypot((p[0] - w / 2) / w, (p[1] - h / 2) / h)
        v = 1.0 - 0.45 * c
    elif mat == "hair":
        flow = 2 if opt.get("flow") == "z" else 1
        along = p[flow] / size[flow]  # 0 en la raíz y 1 en la punta
        if opt.get("flow") == "down":
            along = 1 - along
        across = iz if flow == 1 else (ix if axis != 0 else iy)
        # Mechones de ancho desigual, con su sombra a un lado; ondulan un poco a lo largo.
        k = across + int(1.2 * math.sin(along * 3.0 + noise(name) * 6))
        lock = [0.05, 0.0, -0.13, 0.03, 0.06, -0.04, -0.12][k % 7]
        v = LIGHT[face] * 0.8 + 0.86 + 0.12 * (along - 0.5) + lock + opt.get("shade", 0.0)
        if opt.get("tip"):
            v += 0.10 * along * opt["tip"]
    elif mat == "scales":  # un manto de plumas cortas, en filas que se pisan
        row, col = int((h - p[1]) / 2), (p[2] if axis == 0 else p[0])
        u, down = (col + row % 2) % 2 - 1, (h - p[1]) % 2
        k = opt.get("soft", 1.0)  # menos de 1: el dibujo de las plumas, más suave
        v = LIGHT[face] * 0.5 + 0.84 + (opt.get("shade", 0.0) if "soft" in opt else 0.0) + k * (-0.12 * (1 - down / 2) + (0.10 if abs(u) < 0.5 else 0.0))
        if down > 1.5 and abs(u) > 0.5 or abs(u) > 0.75 and down > 1:
            v -= 0.24 * k
        if axis == 1:
            v = 0.80 + 0.05 * (noise(name, ix, iz // 3) - 0.5) + (opt.get("shade", 0.0) if opt.get("dark") else 0.0)  # dark: también por arriba
    elif mat == "plumage":  # plumas pequeñas que se pisan hacia atrás, para lo que va a un píxel por unidad: «scales» ahí se queda liso
        along, across = (p[2], p[1] if axis == 0 else p[0]) if axis != 2 else (h - p[1], p[0])
        row = int(along // 3)
        col = across + 1.5 * (row % 2)
        down, side = along % 3, abs(col % 3 - 1.5)
        v = LIGHT[face] * 0.6 + 0.80 + opt.get("shade", 0.0) + 0.09 * (noise(name, axis, row, int(col // 3)) - 0.5) + 0.05 * (p[1] / h - 0.5)
        v += (0.11 if side < 0.8 else -0.17) if down > 2 else (0.02 if side < 0.8 else -0.04) - (0.09 if down < 1 else 0.0)
    elif mat == "feather":
        flow = {"z": 2, "y": 1, "down": 1}[opt.get("flow", "z")]
        wide = 0 if size[0] > 1 and axis != 0 else 1 if flow == 2 else 2
        along = p[flow] / size[flow]
        if opt.get("flow") == "down":
            along = 1 - along
        mid = p[wide] - size[wide] / 2
        v = LIGHT[face] * 0.4 + opt.get("shade", 0.0) + 0.79 + 0.16 * along
        if axis != wide:
            if size[wide] > 2 and abs(mid) < 0.5:
                v += 0.10 * (1 - 0.6 * along)  # el cañón
            elif abs(mid) > size[wide] / 2 - 0.5:
                v -= 0.14 if mid > 0 else 0.05  # el canto que queda debajo de la siguiente
            elif int((p[flow] - abs(mid) * 0.8) * SCALE) % 5 == 0:
                v -= 0.05  # las barbas, en espiga
        if along < 0.3:
            v -= 0.16 * (1 - along / 0.3)  # la sombra de las de encima
    elif mat == "lick":  # lengua de aura: blanca por dentro y abajo, y de color en los bordes y en las puntas
        up = p[1] / h
        v = 0.98 - 0.42 * up - 0.30 * (1 - licks(cube, p)) + 0.10 * (noise(name, "hebra", int(p[0] * 1.5), int(p[1] / 5)) - 0.5) + opt.get("shade", 0.0)
    elif mat == "flame":  # pluma que arde: con sus barbas en la raíz y lenguas de luz hacia la punta
        hot, _, along, mid, half = burning(cube, p)
        v = LIGHT[face] * 0.5 + opt.get("shade", 0.0) + 0.52 + 0.10 * along
        if half > 0.6 and abs(mid) < 0.5:
            v += 0.12
        elif int((along * 14 - abs(mid) * 0.8) * SCALE) % 5 == 0:
            v -= 0.07
        if along < 0.25 and not opt.get("run"):
            v -= 0.16 * (1 - along / 0.25)
        v = v * (1 - hot) + hot * (0.90 + 0.12 * hot - 0.10 * (abs(mid) > half - 0.5))
    elif mat == "rock":  # facetas grandes de tonos distintos, juntas oscuras, cantos mordidos con la luz arriba y algún picotazo
        cell, _, gap = facets(cube, flat(p, face), 6.5)
        small, _, thin = facets(cube, [v + 40 for v in flat(p, face)], 3.2)
        v = 0.50 + opt.get("shade", 0.0) + LIGHT[face] * 1.5 + 0.20 * (noise(name, "faceta", *cell) - 0.5) + 0.09 * (noise(name, "chica", *small) - 0.5)
        near = edge(p, size, axis)
        if near < 0.5 + 0.5 * noise(name, face, "canto", (ix + iy + iz) // 3):
            v += 0.17 if axis == 1 and face == "up" or axis != 1 and p[1] > h - 1.1 else -0.12 if axis != 1 and p[1] < 1.1 else 0.07
        if gap < 0.55:
            v -= 0.26
        elif gap < 1.05:
            v += 0.08
        elif thin < 0.35 and n > 0.35:
            v -= 0.09
        elif n > 0.965:
            v -= 0.10
        lit = lit_crack(cube, face, p)
        if lit:
            v = 1.0 if lit == 1 else v + 0.12
    elif mat == "core":  # aura apretada: manchas claras con hilos casi blancos
        cell, _, gap = facets(cube, p, 5.0)
        v = 0.40 + 0.20 * noise(name, *cell) + (0.60 if gap < 0.7 else 0.25 if gap < 1.4 else 0)
    elif mat == "aura":  # una cosa hecha de aura: lisa, clara por los cantos y con alguna veta que la recorre
        near, along = edge(p, size, axis), max(range(3), key=lambda k: size[k])
        vein = noise(name, "veta", int(p[along] * 0.7), int((p[(along + 1) % 3] + p[along] * 0.35) * 1.4))
        v = 0.60 + opt.get("shade", 0.0) + LIGHT[face] * 1.1 + (0.30 if near < 0.5 else 0.12 if near < 1.0 and min(size) > 2 else 0.0) + (0.10 if vein > 0.80 else -0.08 if vein < 0.22 else 0.0)
    elif mat == "gum":  # chicle: liso y blando, claro por arriba, con un brillo largo y alguna burbuja
        up = p[1] / h if axis != 1 else (1.0 if face == "up" else 0.0)
        v = 0.56 + opt.get("shade", 0.0) + 0.20 * up + LIGHT[face] * 0.6
        if axis != 1 and 0.62 < up < 0.82 and h > 3 and edge(p, size, axis) > 0.7:
            v += 0.26  # el brillo
        cx, cy = int(p[0] + p[2]) // 3, int(p[1]) // 3
        if noise(name, "burbuja", face, cx, cy) > 0.86 and int((p[0] + p[2]) * SCALE) % 6 in (2, 3) and int(p[1] * SCALE) % 6 in (2, 3):
            v += 0.16
    elif mat == "slick":  # piel de pulpo: lisa y mojada, con manchas redondas que se juntan arriba y alguna verruga clara
        cell, _, gap = facets(cube, flat(p, face), opt.get("spot", 2.6))
        up = p[1] / h if axis != 1 else (1.0 if face == "up" else 0.0)
        blot = noise(name, "mancha", *cell) < 0.20 + 0.40 * up
        v = 0.66 + opt.get("shade", 0.0) + LIGHT[face] * 1.2 - 0.10 * (up - 0.5) - (0.13 if blot and gap > 0.45 else 0.0) + (0.17 if n > 0.965 else 0.0)
        if min(size) > 2 and axis != 1 and p[1] > h - 0.5:
            v += 0.12
    elif mat == "sucker":  # la cara de dentro de un brazo: clara, con ventosas en fila
        side, along = (p[0], p[2]) if axis == 1 else (p[2] if axis == 0 else p[0], p[1])
        wide = {0: d, 1: w, 2: w}[axis]
        rows = max(1, int(wide / 1.5))
        r = math.hypot((side - (wide - rows * 1.5) / 2) % 1.5 - 0.75, along % 1.5 - 0.75)
        v = 0.80 + opt.get("shade", 0.0) + LIGHT[face] * 0.3 + (-0.42 if r < 0.3 else 0.14 if r < 0.6 else -0.10)
    elif mat == "whale":  # piel de ballena vieja: lisa y oscura, con nubes, arañazos finos y claros y el lomo que coge la luz
        cell = facets(cube, flat(p, face), 5.5)[0]
        side, up = (p[2] if axis != 2 else p[0]), (p[1] if axis != 1 else p[0])
        slant = up * 0.9 + side * 0.34 + noise(name, face.replace("west", "east")) * 17
        row, part = int(slant / 2.6), int((side + 40) / 4.5)
        v = 0.56 + opt.get("shade", 0.0) + max(LIGHT[face], -0.06) * 1.6 + 0.06 * (noise(name, "nube", *cell) - 0.5)
        if axis != 1:
            v -= 0.12 * (p[1] / h - 0.5)  # más clara cuanto más abajo
            v += 0.10 if p[1] > h - 0.5 and min(size) > 2 else 0.0
        if noise(name, "arañazo", row, part) > 0.88 and slant % 2.6 < 0.5:
            v += 0.20
    elif mat == "pleat":  # la garganta de una ballena: pliegues a lo largo, claros, con el surco oscuro
        across = (p[0] - w / 2 if axis != 0 else p[1]) + 60
        k = across % 2
        v = 0.80 + opt.get("shade", 0.0) + LIGHT[face] * 0.5 + (-0.34 if k < 0.5 else 0.08 if k > 1.4 else 0.0)
    elif mat == "maw":  # la boca por dentro: negra, con costillas que se hunden hacia la garganta
        deep = (p[2] if axis != 2 else p[1]) + 60
        v = 0.05 + opt.get("shade", 0.0) + (0.13 if deep % 3 < 0.5 else 0.05 if deep % 3 < 1.0 else 0.0) + (0.06 if edge(p, size, axis) < 0.5 else 0.0)
    elif mat == "sonar":  # un aro de sonido en una lámina: lo demás es aire
        v = 0.92 + opt.get("shade", 0.0) + 0.08 * (noise(name, ix // 2, iy // 2) - 0.5)
    elif mat == "scale":  # escamas: filas que se pisan, cada una con su canto claro y su sombra; por debajo, más oscuras
        long, side = p[2] if axis != 2 else p[1], p[1] if axis == 0 else p[0]
        long, side = long / opt.get("big", 1), side / opt.get("big", 1)  # big: escamas más grandes, para bichos grandes
        row = int(long / 2)
        u, down = (side + row % 2) % 2 - 1, long % 2
        v = 0.60 + opt.get("shade", 0.0) + LIGHT[face] * 1.3 + 0.10 * (noise(name, row, int((side + row % 2) / 2)) - 0.5)
        v += 0.10 if down < 0.5 and abs(u) < 0.75 else -0.13 if down > 1.5 and abs(u) > 0.25 else 0.0
        if axis == 0:
            v += 0.10 * (p[1] / h - 0.5)
    elif mat == "skin":  # piel de ala: apagada, con venas que salen del hueso y se abren, y el borde de atrás más claro
        along, side = (1 - p[1] / h, p[2] if axis == 0 else p[0]) if opt.get("hangs") else (p[2] / d, p[0])  # hangs: la piel plegada, que cuelga del hombro
        vein = abs((side + 1.1 * math.sin(p[2] * 0.35 + noise(name) * 6) - (h - p[1] if opt.get("hangs") else p[2]) * 0.16) % 3.2 - 1.6)
        v = 0.50 + opt.get("shade", 0.0) + LIGHT[face] * 0.5 + 0.12 * along + (0.13 if vein < 0.32 else 0.0) - (0.14 * (1 - along / 0.18) if along < 0.18 else 0.0)
        if (p[1] if opt.get("hangs") else d - p[2]) < 0.5:
            v += 0.12
    elif mat == "bone":  # hueso viejo: vetas a lo largo, alguna grieta oscura y las puntas gastadas y claras
        long = max(range(3), key=lambda a: size[a])
        k = [i for i in range(3) if i not in (axis, long)][0] if long != axis else (0 if axis != 0 else 2)
        across, along = int(p[k] * SCALE), int(p[long] * SCALE)
        v += 0.62 + (0.07 if noise(name, axis, across, along // 7) > 0.8 else -0.08 if noise(name, axis, across, along // 5, 'b') < 0.18 else 0.0) + (n - 0.5) * 0.04
        v -= 0.26 if noise(name, axis, 'grieta', across, along // 9) < 0.045 else 0.0
        v += 0.1 * (1 - min(1.0, edge(p, size, axis) / 1.0))
        if opt.get("worn"):  # hueso que ha recibido lo suyo: picado, manchado y con grietas que lo cruzan
            _, _, gap = facets(cube, flat(p, face), 4.2)
            v -= 0.30 if gap < 0.34 else 0.0
            v -= 0.16 if noise(name, face, "picado", int(p[0]), int(p[1]), int(p[2])) > 0.86 else 0.10 * noise(name, face, "mancha", int(p[0] / 2), int(p[1] / 2), int(p[2] / 2))
    elif mat == "copper":  # cobre viejo: chorretones de cardenillo que bajan, remaches y el canto pelado, que es lo más claro
        wide = int((p[0] if axis != 0 else p[2]) * SCALE)
        run = noise(name, axis, wide // 2)
        drop = p[1] / max(1, h)
        v += 0.44 + 0.12 * (run - 0.5) * (1.4 - drop) + (0.09 if noise(name, axis, wide // 3, iy // 4) > 0.8 else -0.09 if noise(name, axis, wide // 2, iy // 6, 'b') < 0.2 else 0.0) + (n - 0.5) * 0.05
        rim = edge(p, size, axis)
        v += 0.36 if rim < 0.5 and noise(name, face, 'canto', (ix + iy + iz) // 4) > 0.66 else -0.05 if rim < 1 else 0.0
    elif mat in ("bark", "petal"):  # las dos van a lo largo. Corteza: fibras retorcidas, surcos y algún nudo. Pétalo: un nervio en medio, venas que se abren y el borde claro
        long = max(range(3), key=lambda a: size[a])
        k = [i for i in range(3) if i not in (axis, long)][0] if long != axis else (0 if axis != 0 else 2)
        a, b = p[k], p[long]
        if mat == "bark":
            twist = int((a + b * 0.22) * SCALE)
            v += 0.46 + 0.16 * (noise(name, axis, twist) - 0.5) + (0.10 if noise(name, axis, twist, int(b * SCALE) // 6) > 0.84 else 0.0) + (n - 0.5) * 0.04
            v -= 0.20 if noise(name, axis, 'surco', twist, int(b * SCALE) // 11) < 0.13 else 0.0
            v += 0.12 if edge(p, size, axis) < 0.5 and noise(name, face, 'canto', int(b * SCALE) // 3) > 0.5 else 0.0
        else:
            mid = abs(a - size[k] / 2)
            vein = (b - mid * 0.8 + noise(name) * 3) % 3.0
            rim = edge(p, size, axis)
            v += 0.40 + 0.16 * (b / size[long] if opt.get("up", True) else 1 - b / size[long]) + (0.17 if mid < 0.5 else 0.10 if vein < 0.45 and rim > 0.6 else 0.0) + (n - 0.5) * 0.03
            v += 0.22 if rim < 0.5 else 0.0
    elif mat == "iron":  # hierro conjurado: claro por arriba, oscuro por debajo y con un reflejo corto
        up = p[1] / h if axis != 1 else (1.0 if face == "up" else 0.0)
        long = max(range(3), key=lambda k: size[k])
        v = 0.42 + opt.get("shade", 0.0) + 0.30 * up + LIGHT[face] * 0.8 + 0.05 * (n - 0.5)
        if up > 0.6 and 0.25 < p[long] / size[long] < 0.55:
            v += 0.16
    elif mat == "forged":  # hierro forjado: oscuro, a martillazos redondos que no siguen ninguna fila (la sombra arriba y la luz abajo, porque se hunden), con el canto gastado y claro. rivets: remaches a lo largo, cada tantos píxeles
        a, b = [(p[i], size[i]) for i in range(3) if i != axis][::-1 if axis == 2 else 1]  # a, a lo alto en las caras de lado
        near, step, best = edge(p, size, axis), 3.2, (9, 0, 0, 0)
        for i in range(int(a[0] / step) - 1, int(a[0] / step) + 2):
            for j in range(int(b[0] / step) - 1, int(b[0] / step) + 2):
                da, db = a[0] - (i + 0.15 + 0.7 * noise(name, face, i, j, "a")) * step, b[0] - (j + 0.15 + 0.7 * noise(name, face, i, j, "b")) * step
                best = min(best, (math.hypot(da, db), da, db, noise(name, face, i, j)))
        far, da, db, one = best
        v = 0.37 + opt.get("shade", 0.0) + LIGHT[face] * 1.1 + 0.07 * (one - 0.5) + ((-0.08 if da + db * 0.5 > 0.55 else 0.10 if da + db * 0.5 < -0.75 else 0.0) if far < 1.7 else 0.03)
        v += 0.24 if near < 0.5 and n > 0.25 else 0.07 if near < 1 and min(a[1], b[1]) > 2 else 0.0
        if axis != 1:
            v += 0.10 * (p[1] / h - 0.5)
        if opt.get("rivets") and axis != 1:
            long, wide = (a, b) if a[1] >= b[1] else (b, a)
            if wide[1] >= 2:
                q, r = (long[0] - long[1] / 2 + opt["rivets"] * 50.5) % opt["rivets"] - opt["rivets"] / 2, wide[0] - wide[1] / 2
                up, side = (q, r) if long is a else (r, q)
                v = (0.92 if up > 0 else 0.70) if max(abs(up), abs(side)) < 0.5 else 0.12 if -1.0 < up < 0 and abs(side) < 0.5 or 0.5 < side < 1.0 and abs(up) < 0.5 else v
    elif mat == "twine":  # hilo trenzado: dos cabos gordos que dan la vuelta y casan de una cara a otra, con el surco oscuro. along: hacia dónde va, si no es lo más largo
        long = opt.get("along", max(range(3), key=lambda k: size[k]))
        a, b = [k for k in range(3) if k != long]
        sa, sb = size[a], size[b]
        if axis == long:  # por la punta se ven los cabos cortados
            turn = math.atan2(p[b] - sb / 2, p[a] - sa / 2) / math.tau * 2 % 1
            v = 0.46 + 0.20 * math.sin(math.pi * turn) + LIGHT[face]
        else:
            plus = face in ("east", "up", "south")
            way = (p[b] if plus else sa + sb + sb - p[b]) if axis == a else (sb + sa - p[a] if plus else 2 * sb + sa + p[a])
            turn = (p[long] / 3 + 2 * way / (2 * (sa + sb))) % 2
            at = turn % 1
            v = 0.34 + 0.34 * math.sin(math.pi * at) + LIGHT[face] * 1.1 + (0.20 if 0.38 < at < 0.62 else 0.0) + (0.05 if turn < 1 else -0.03) - (0.16 if at < 0.17 else 0.0) + 0.04 * (n - 0.5)
        v += opt.get("shade", 0.0)
    elif mat == "edge":  # una hoja de aura: el lomo apagado y el filo, en +x, casi blanco, con vetas a lo largo
        near = p[0] / w if axis != 0 else (1.0 if face == "east" else 0.0)
        v = 0.40 + opt.get("shade", 0.0) + 0.48 * near ** 1.6 + LIGHT[face] * 0.8 + (0.09 if noise(name, "veta", int(p[0] * SCALE), int((p[2] + p[0]) / 5)) > 0.74 else 0.0)
    elif mat == "smoke":  # humo que ha cogido forma: volutas claras sobre oscuro, sin cantos marcados
        a, b = p[0] + p[2] * 0.7, p[1]
        curl = math.sin(a * 0.9 + 2.2 * math.sin(b * 0.55 + noise(name) * 6)) * math.cos(b * 0.8 + 1.3 * math.sin(a * 0.5))
        v = 0.44 + opt.get("shade", 0.0) + LIGHT[face] * 1.2 + (0.17 if curl > 0.45 else 0.07 if curl > 0.1 else -0.10 if curl < -0.6 else 0.0) + 0.07 * (p[1] / h - 0.5) + 0.05 * (n - 0.5)
    elif mat in ("cloth", "zigzag"):  # tela: pliegues que caen, con su sombra, y un pespunte cerca del bajo. zigzag, la misma con una franja: ver zigzag()
        fold = p[2] if axis == 0 else p[0]
        k = [0.06, 0.02, -0.04, -0.13, 0.0, 0.05, -0.02][int(fold * 1.3 + noise(name) * 7) % 7]
        v = 0.62 + opt.get("shade", 0.0) + LIGHT[face] * 1.2 + (k if axis != 1 else 0.0) + 0.10 * (p[1] / h - 0.5)
        if axis != 1 and h >= 5 and 0.9 < p[1] < 1.6 and int(fold * SCALE) % 4 < 2:
            v += 0.16
    elif mat == "stripe":  # tela a rayas de arriba abajo: una oscura cada tres píxeles, contadas desde el centro para que casen por los dos lados
        c = (p[2] - d / 2 if axis == 0 else p[0] - w / 2)
        v = 0.70 + opt.get("shade", 0.0) + LIGHT[face] * 1.2 + (0.10 * (p[1] / h - 0.5) if axis != 1 else 0.0)
        if axis != 1 and math.floor(c + 0.5) % 3 == 0:
            v -= 0.30
    elif mat == "mosaic":  # piel de serpiente rota en trozos: cada uno de un tono, y entre medias venas negras que no siguen ninguna fila
        cell, near, gap = facets(cube, flat(p, face), 5.6 * opt.get("big", 1))
        v = 0.74 + opt.get("shade", 0.0) + LIGHT[face] * 1.0 + 0.16 * (noise(name, "trozo", *cell) - 0.5) + 0.04 * (n - 0.5)
        v -= 0.56 if gap < 0.55 else 0.10 if gap < 1.1 else 0.0
        v -= 0.34 if gap > 1.1 and noise(name, "raya", *cell) > 0.7 and int((p[0] + p[1] * 0.7 + p[2] * 0.5) * SCALE) % 6 == 0 else 0.0
    elif mat == "wrinkle":  # piel que sobra: arrugas que dan la vuelta, unas sobre otras, con el surco oscuro y el lomo claro
        turn = p[2] + 0.8 * math.sin((p[0] + p[1] * 0.6) * 0.7 + noise(name) * 6) + 0.5 * math.sin(p[1] * 0.9)
        k = (turn * 0.62) % 1.0
        v = 0.56 + opt.get("shade", 0.0) + LIGHT[face] * 1.3 + (-0.24 if k < 0.2 else 0.12 if 0.45 < k < 0.8 else 0.0) + 0.05 * (n - 0.5)
    elif mat == "scorch":  # piel ennegrecida: lisa y con volumen, como un músculo, con costras más oscuras de borde desigual y grietas finas que se quedan a medias
        long = max(range(3), key=lambda a: size[a])
        k = [i for i in range(3) if i not in (axis, long)][0] if long != axis else (0 if axis != 0 else 2)
        side = abs(p[k] / size[k] - 0.5) * 2
        cell, near, gap = facets(cube, flat(p, face), 5.2)
        crust = noise(name, "costra", *cell) > 0.62
        v = 0.58 + opt.get("shade", 0.0) * 1.3 + LIGHT[face] * opt.get("sun", 1.5) - 0.20 * side ** 4 + 0.16 * (p[1] / h - 0.5) + 0.05 * (n - 0.5) + (0.05 if noise(name, axis, "hebra", int(p[k] * SCALE), int(p[long] / 5)) > 0.8 else 0.0)
        v -= 0.15 if crust and gap > 0.8 else 0.0
        v += 0.11 if crust and 0.8 >= gap > 0.25 else -0.26 if gap < 0.5 and noise(name, "grieta", *sorted((cell, near))) > 0.66 else 0.0
    elif mat == "gash":  # carne de monstruo: trozos duros que no casan, cada uno de un tono y con el canto de arriba claro, el surco hondo entre medias y tendones a lo largo
        long = opt.get("along", max(range(3), key=lambda a: size[a]))
        k = [i for i in range(3) if i not in (axis, long)][0] if long != axis else (0 if axis != 0 else 2)
        cell, near, gap, split = torn_flesh(cube, face, p)
        v = 0.47 + opt.get("shade", 0.0) + LIGHT[face] * 1.3 + 0.24 * (noise(name, "trozo", *cell) - 0.5) + 0.05 * (n - 0.5)
        v += 0.10 if noise(name, axis, "tendón", int(p[k]), int((p[long] + 5 * noise(name, int(p[k]))) / 6)) > 0.74 else 0.0
        v += -0.30 if gap < 0.75 else 0.13 if gap < 1.5 and (near[1], near[0]) > (cell[1], cell[0]) else 0.0
        v += 0.14 if axis != 1 and p[1] > h - 1 and h > 3 else -0.12 if axis != 1 and p[1] < 1 and h > 3 else 0.0
        v = 0.62 if split == 2 else 0.45 if split else v
    elif mat == "jet":  # negro y pulido: casi sin luz, menos un brillo cuadrado arriba y su reflejo por abajo
        up = p[1] / h if axis != 1 else 1 - p[2] / d if face == "up" else p[2] / d
        side = p[0] / w if axis != 0 else p[2] / d
        spot, big = max(abs(side - 0.3) * 1.5, abs(up - 0.76)), max(w, h, d) > 9
        v = 0.17 + opt.get("shade", 0.0) + LIGHT[face] * 0.7 + 0.14 * up + (0.62 if spot < 0.075 else 0.24 if spot < 0.15 else 0.0) * big + (0.13 if 0.06 < up < 0.16 and 0.35 < side < 0.88 else 0.0)
    elif mat == "burr":  # pelusa de planta: hebras cortas que van a lo largo, cada una con su punta clara; con luz arriba y muy oscura abajo
        long = max(range(3), key=lambda a: size[a])
        k = [i for i in range(3) if i not in (axis, long)][0] if long != axis else (0 if axis != 0 else 2)
        row, along = int(p[k] * SCALE), p[long] + 3.5 * noise(name, axis, "hebra", int(p[k] * SCALE))
        v = 0.42 + opt.get("shade", 0.0) + LIGHT[face] * 0.8 + 0.18 * (noise(name, axis, row, int(along / 3.5)) - 0.5) + (0.18 if along % 3.5 > 2.8 else -0.10 if along % 3.5 < 0.6 else 0.0)
    elif mat == "stalk":  # carne de tallo: lisa y clara, con hebras muy finas a lo largo y la sombra a los lados, como un músculo
        long = opt.get("along", 1)
        k = [i for i in range(3) if i not in (axis, long)][0] if long != axis else (0 if axis != 0 else 2)
        side = abs(p[k] / size[k] - 0.5) * 2
        v = 0.70 + opt.get("shade", 0.0) * 1.3 + LIGHT[face] * 1.5 - 0.26 * side ** 4 + 0.26 * (p[1] / h - 0.5) - (0.20 if axis != 1 and p[1] < 0.55 else 0.10 if axis != 1 and p[1] < 1.05 else 0.0) + (0.05 if noise(name, axis, "hebra", int(p[k] * SCALE), int(p[long] / 5)) > 0.8 else -0.07 if noise(name, axis, "hilo", int(p[k] * SCALE), int(p[long] / 4)) < 0.10 else 0.0)
    elif mat == "bisque":  # porcelana: lisa y clara, con un brillo pequeño y alguna grieta fina
        cell, _, gap = facets(cube, flat(p, face), 7.0)
        v = 0.80 + opt.get("shade", 0.0) + LIGHT[face] * 1.2 + 0.08 * (p[1] / h - 0.5) + (0.10 if axis != 1 and h > 4 and p[1] > h - 2 and 0.6 < (p[0] if axis == 2 else p[2]) < 2 else 0.0)
        if opt.get("whole"):  # piedra pulida, sin una sola grieta: los cantos cogen la luz y tiene aguas muy suaves
            u = p[0] if axis != 0 else p[2]
            v += 0.035 * (noise(name, face, "aguas", int((u + 0.35 * p[1]) / 3), int((p[1] - 0.2 * u) / 9)) - 0.5) - 0.05
            if axis != 1:
                v += 0.09 * (p[1] > h - 1) - 0.09 * (p[1] < 1 and h > 3) + 0.05 * (u < 0.6)
        elif min(w, h) > 2 and gap < 0.28 and noise(name, "grieta", *cell) > 0.72:
            v -= 0.22
    elif mat == "husk":  # caparazón: liso y redondo, más oscuro por los lados y por abajo, con un brillo largo a un lado y el canto de arriba claro
        side, wide = (p[0], w) if axis != 0 else (p[2], d)
        u, up = side / wide, (p[1] / h if axis != 1 else p[2] / d)
        v = 0.55 + opt.get("shade", 0.0) + LIGHT[face] * 1.4 - 0.20 * (2 * abs(u - 0.5)) ** 2
        if axis != 1:
            v += 0.10 * (up - 0.5) + (0.10 if p[1] > h - 0.5 else -0.10 if p[1] < 0.5 and h > 2 else 0.0)
        if wide > 2 and 0.20 < u < 0.42 and (0.22 < up < 0.90 or h <= 3):
            v += 0.20 if 0.26 < u < 0.38 or wide < 5 else 0.10
        lit = lit_crack(cube, face, p)
        if lit:
            v = 0.74 if lit == 1 else v + 0.08  # brasa, no oro: el hilo no llega al tono más claro
    elif mat == "scute":  # placa de caparazón viejo: un anillo por cada año, del borde oscuro al centro claro y gastado, con estrías que salen del centro
        k = [i for i in range(3) if i != axis]
        u, c = p[k[0]] - size[k[0]] / 2, p[k[1]] - size[k[1]] / 2
        rim = min(size[k[0]] / 2 - abs(u), size[k[1]] / 2 - abs(c))
        ray = noise(name, axis, "estría", int((math.atan2(c, u) + math.pi) * 3.5))
        v = 0.42 + opt.get("shade", 0.0) + LIGHT[face] * 1.2 + 0.085 * min(rim, 3.5)
        v += -0.15 if rim < 0.5 else -0.09 if rim % 1.5 < 0.5 else 0.03
        v += 0.10 * (ray - 0.5) + 0.05 * (n - 0.5) - (0.10 if noise(name, axis, "mella", int(p[k[0]]), int(p[k[1]])) > 0.95 else 0.0)
    elif mat == "light":  # aura prieta y lisa: sin marcar los cantos
        v = 0.66 + opt.get("shade", 0.0) + LIGHT[face] * 1.1 + 0.10 * (p[1] / h - 0.5) + (0.07 if noise(name, "veta", int(p[0]), int(p[1] + p[2] * 0.5)) > 0.8 else 0.0)
    elif mat == "cloud":  # nube posada: blanda y a manchas grandes, con la tapa casi blanca y la panza en sombra, sin un solo canto marcado
        a, b = (p[2] if axis == 0 else p[0]), (p[1] if axis != 1 else p[2])
        roll = math.sin(a * 0.42 + noise(name) * 6 + 1.1 * math.sin(b * 0.5)) * math.cos(b * 0.47 + 0.8 * math.sin(a * 0.31 + noise(name, face) * 6))
        v = 0.84 + opt.get("shade", 0.0) + LIGHT[face] * 0.45 + (0.12 * (p[1] / h - 0.5) if axis != 1 else 0.0) + (0.035 if roll > 0.42 else 0.015 if roll > 0.05 else -0.03 if roll < -0.55 else 0.0)
    elif mat == "mirror":  # espejo: cada cara lisa, con dos reflejos en diagonal, uno ancho y otro fino, y el canto como cristal cortado
        u, q = (p[2] if axis == 0 else p[0]), (p[1] if axis != 1 else p[2])
        slant = (u + q * 0.8 + noise(name) * 13) % 13
        near = edge(p, size, axis)
        v = 0.40 + opt.get("shade", 0.0) + LIGHT[face] * 0.5 + 0.16 * (q / max(1, (h if axis != 1 else d)) - 0.5) + (0.44 if slant < 2.6 else 0.30 if 3.8 < slant < 4.6 else 0.0)
        v = 0.97 if near < 0.5 else v
    elif mat == "night":  # la noche: casi negra, con nubes muy apagadas y estrellas sueltas, alguna gorda. Brillan solo las estrellas
        cloud = noise(name, face, "nube", int(p[0] / 2.5), int(p[1] / 2.5), int(p[2] / 2.5))
        star = noise(name, face, "estrella", int(p[0] * SCALE), int(p[1] * SCALE), int(p[2] * SCALE))
        v = 0.06 + 0.16 * cloud + 0.06 * (p[1] / h - 0.5) + opt.get("shade", 0.0)
        v = 0.98 if star > 0.985 else 0.74 if star > 0.95 else min(v, 0.3)
    elif mat == "ice":  # hielo: caras lisas de dos tonos, cantos casi blancos y un brillo en diagonal
        cell, _, gap = facets(cube, flat(p, face), 8.0)
        near = edge(p, size, axis)
        slant = (p[0] + p[2] + p[1] * 0.8 + noise(name) * 9) % 9
        v = 0.62 + opt.get("shade", 0.0) + LIGHT[face] * 0.9 + 0.12 * (noise(name, face, "cara", *cell) - 0.5) + 0.10 * (p[1] / h - 0.5) + (0.24 if near < 0.5 else 0.0) + (0.16 if slant < 1.0 else 0.10 if 1.7 < slant < 2.2 else 0.0) - (0.10 if gap < 0.3 else 0.0)
    elif mat == "fibre":  # músculo hecho de aura: hebras a lo largo, con un surco oscuro entre una y otra
        long = opt.get("along", 1)
        over = p[(long + 1) % 3] + p[(long + 2) % 3] * 0.6 + 0.7 * math.sin(p[long] / size[long] * math.pi)
        strand = (over * 0.9 + noise(name) * 5) % 1.5
        v = 0.60 + opt.get("shade", 0.0) + LIGHT[face] * 1.2 + (-0.17 if strand < 0.42 else 0.13 if 0.85 < strand < 1.25 else 0.0) + 0.08 * math.sin(p[long] / size[long] * math.pi)
    elif mat == "water":  # agua que sube: vetas claras y curvas que siguen la ola, más oscura cuanto más honda
        side, up = (p[2] if axis == 0 else p[0]), p[1] if axis != 1 else p[2]
        flow = (side + 1.4 * math.sin(up * 0.55 + noise(name) * 6)) * 0.62
        v = 0.50 + opt.get("shade", 0.0) + LIGHT[face] * 0.9 + 0.10 * (p[1] / h - 0.5) + (0.26 if flow % 2 < 0.34 else 0.10 if flow % 2 < 0.62 else -0.07 if 1.2 < flow % 2 < 1.6 else 0.0)
    elif mat == "gleam":  # luz maciza, de las Maus del Emisor: el corazón de cada cara casi blanco, el canto hondo, y cortada a guiones a lo largo
        q = sorted(((size[i], i) for i in range(3) if i != axis), reverse=True)
        (long, k), (wide, j) = q
        out = abs(p[j] / size[j] - 0.5) * 2
        v = 0.86 + opt.get("shade", 0.0) + LIGHT[face] * 0.6 - 0.34 * out * out - (0.12 if edge(p, size, axis) < 0.6 and wide > 1.5 else 0.0)
        step = (p[k] + noise(name) * 5) % 5
        v -= 0.20 if step < 0.8 and long > 5 else 0.0
    elif mat == "gauze":  # velo de aura, de las Maus del Especialista: trama fina que se ve de lejos como un solo color, pliegues anchos hacia abajo y el dobladillo claro. fall: hacia dónde caen los pliegues
        fall = opt.get("fall", 1)
        if axis == fall: fall = max([k for k in range(3) if k != axis], key=lambda k: size[k])
        side = next(k for k in range(3) if k not in (axis, fall))
        fold = math.sin((p[side] + noise(name) * 6) * 1.15)
        v = 0.66 + opt.get("shade", 0.0) + LIGHT[face] * 0.9 + 0.09 * fold + (0.05 if (int(p[side]) + int(p[fall])) % 2 else -0.03)
        if size[fall] > 3 and min(p[fall], size[fall] - p[fall]) < 1: v += 0.20
        elif size[fall] > 5 and 1 <= min(p[fall], size[fall] - p[fall]) < 2: v -= 0.13
    elif mat == "gilt":  # placa de aura maciza: lisa, encendida por dentro, con el canto casi blanco y comido a muescas, y un reflejo ancho en diagonal
        q = [(p[i], size[i]) for i in range(3) if i != axis]
        near, along = edge(p, size, axis), q[0][0] + q[1][0]
        slant = (q[0][0] + q[1][0] * 0.8 + noise(name) * 9) % 13
        v = 0.52 + opt.get("shade", 0.0) + LIGHT[face] * 1.2 + (0.13 if slant < 2.4 else 0.06 if 3.4 < slant < 4.2 else 0.0) + 0.05 * (n - 0.5)
        v += 0.10 * (1 - min(1, math.hypot(q[0][0] / q[0][1] - 0.5, q[1][0] / q[1][1] - 0.5) * 2))
        if min(q[0][1], q[1][1]) > 1.5:
            bite = noise(name, face, "muesca", int(along * 0.7))
            v += (0.30 if bite < 0.66 else -0.16) if near < 0.5 else -0.10 if near < 1.5 and bite > 0.84 else 0.0
    elif mat == "gold":  # oro: liso, con el canto de arriba muy claro, una banda oscura por en medio y un brillo en diagonal
        up = p[1] / h if axis != 1 else (1.0 if face == "up" else 0.0)
        slant = (p[0] + p[2] + p[1] * 0.9 + noise(name) * 11) % 11
        v = 0.74 + opt.get("shade", 0.0) * 0.8 + LIGHT[face] * 0.8 + 0.12 * up - (0.13 if 0.30 < up < 0.45 and h > 3 else 0.0) + (0.26 if slant < 1.0 else 0.12 if 1.6 < slant < 2.2 else 0.0) + (0.20 if edge(p, size, axis) < 0.5 and up > 0.5 else 0.0)
    elif mat == "page":  # papel escrito: renglones, una figura en medio y el borde comido; por el canto, las hojas
        v = 0.86 + opt.get("shade", 0.0) + LIGHT[face] * 0.7 + 0.04 * (n - 0.5)
        if axis != 2:
            v -= 0.16 if int((p[2]) * SCALE) % 2 else 0.0
        else:
            x, y, near = p[0], h - p[1], edge(p, size, axis)
            if near < 0.6 and noise(name, "borde", int(x * 2), int(y * 2)) > 0.35:
                v -= 0.14
            r = math.hypot(x - w / 2, y - h * 0.40)
            if near > 2 and (abs(r - 6) < 0.45 or abs(r - 4) < 0.3 or r < 5.6 and min(abs(math.sin(math.atan2(y - h * 0.40, x - w / 2) * 3)), 1) < 0.10):
                v -= 0.50  # la figura
            elif near > 2 and (y > h * 0.40 + 8 or y < h * 0.40 - 7) and int(y * SCALE) % 4 == 1 and noise(name, "letra", int(x * 1.4), int(y)) > 0.28:
                v -= 0.36
    elif mat == "cookie":  # galleta: miga desigual, más tostada por los cantos, y alguna grieta
        cell, _, gap = facets(cube, [v + 7 for v in flat(p, face)], 3.4)
        near = edge(p, size, axis)
        v = 0.70 + opt.get("shade", 0.0) + LIGHT[face] * 1.1 + 0.12 * (n - 0.5) + 0.10 * (noise(name, *cell) - 0.5) - (0.10 if near < 0.6 else 0.0) - (0.20 if gap < 0.28 and noise(name, "raja", *cell) > 0.55 else 0.0)
    else:
        raise SystemExit("Material sin pintar: " + mat)
    if opt.get("inner") and axis == 2 and (w - p[0] if opt.get("mirrored") else p[0]) < 0.5:
        v -= 0.24  # la línea entre las dos piernas: sin ella parecen una sola pieza
    return v


# Lo que brilla solo cada material de aura, de 0 a 255, según lo cerca que está del filo y lo claro que es.
GLOW = {"night": lambda x, k: (k > 190) * 255, "gold": lambda x, k: 60 + (k > 215) * 100, "page": lambda x, k: 60, "ice": lambda x, k: 70 + (k > 200) * 110, "fibre": lambda x, k: 70 + (k > 170) * 90, "gum": lambda x, k: 60, "scale": lambda x, k: 130 + (k > 175) * 100, "iron": lambda x, k: 25 + (k > 200) * 90, "edge": lambda x, k: int(60 + 190 * x ** 2), "light": lambda x, k: 120, "smoke": lambda x, k: 20 + (k > 150) * 45, "cloth": lambda x, k: 26, "bisque": lambda x, k: 40}

# En un ser vivo las escamas solo sueltan un poco de luz por el canto: si no, de noche sería una lámpara. Los Hatsus, que son aura, sí lucen.
ALIVE = {**GLOW, "scale": lambda x, k: (k > 175) * 70}


def quantize(v):
    """A la rampa de tonos: pocos y limpios, como en Minecraft."""
    return RAMP[int(round(max(0.0, min(1.0, v)) * (len(RAMP) - 1)))]


def dye(ramp, k):
    """De un tono de gris al color de su material: la rampa va del más oscuro al más claro."""
    stops = [tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) for c in ramp]
    at = (k - RAMP[0]) / (RAMP[-1] - RAMP[0]) * (len(stops) - 1)
    i = min(len(stops) - 2, max(0, int(at)))
    return tuple(int(round(a + (b - a) * (at - i))) for a, b in zip(stops[i], stops[i + 1]))


def colour(model, art, glow, owner):
    """Un modelo a color se pinta igual que los demás, en grises, y al final cada píxel coge el color de su material."""
    paint = model["paint"]
    for y, x in zip(*np.nonzero(art[..., 3])):
        art[y, x, :3] = dye(paint[owner[y, x]], int(art[y, x, 0]))
        if glow[y, x, 3]:
            glow[y, x, :3] = dye(paint[owner[y, x] if owner[y, x].startswith(("wing_", "glow_")) else "glow"], int(glow[y, x, 0]))  # las alas dan luz de su color, y lo pintado con «glow_algo», del suyo
            art[y, x, :3] = glow[y, x, :3] if glow[y, x, 3] > 200 else art[y, x, :3]


def features(model, art, glow):
    """Lo que se dibuja a mano encima: ojos, ollares y boca. Lo da cada modelo en su archivo, en unidades de UV desde la esquina de la cara."""
    path = os.path.join(os.path.dirname(os.path.abspath(__file__)), model["id"] + ".detalles.json")
    if not os.path.exists(path):
        return
    cubes = {c["name"]: c for c in model["cubes"]}
    for spot in json.load(open(path, encoding="utf8")):
        rect = cubes[spot["cube"]]["faces"][spot["face"]]
        x0, y0 = min(rect[0], rect[2]) * SCALE, min(rect[1], rect[3]) * SCALE
        rows = [r[::-1] for r in spot["rows"]] if spot.get("flip") else spot["rows"]
        for j, row in enumerate(rows):
            for i, ch in enumerate(row):
                if ch == ".":
                    continue
                x, y = x0 + spot["at"][0] + i, y0 + spot["at"][1] + j
                value = spot["ink"][ch]
                art[y, x] = (abs(value), abs(value), abs(value), 255)
                if value < 0:  # en negativo: además, brilla
                    glow[y, x] = art[y, x]


def main():
    global SCALE
    model = json.load(open(sys.argv[1], encoding="utf8"))
    SCALE = model.get("detail", SCALE)
    test = len(sys.argv) > 3 and sys.argv[3] == "prueba"
    W, H = (v * SCALE for v in model["tex"])
    kinds = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "tipos.json"), encoding="utf8"))["modelos"]
    kind = kinds.get(model["id"], "hatsu")
    shine = GLOW if kind.startswith("hatsu") else {} if kind in ("jefe", "jefe_grande") else ALIVE  # en una persona, ni la ropa ni los dientes dan luz: solo lo que lleve glow
    art = np.zeros((H, W, 4), np.uint8)
    glow = np.zeros((H, W, 4), np.uint8)
    taken = np.zeros((H, W), bool)
    owner = np.full((H, W), None, object)
    for cube in model["cubes"]:
        if cube.get("like"):
            continue  # usa lo pintado para otra pieza igual
        for face, (rect, at, _) in faces(cube).items():
            x1, y1, x2, y2 = (round(v * SCALE) for v in rect)
            box = slice(min(y1, y2), max(y1, y2)), slice(min(x1, x2), max(x1, x2))
            if cube["kind"] == "flat" and taken[box].all():
                continue  # un solo color, compartido: ya está pintado
            if taken[box].any():
                raise SystemExit(f"Se pisan las UV en {cube['name']} {face}")
            taken[box] = True
            owner[box] = cube["opt"].get("paint", cube["mat"])
            for y in range(box[0].start, box[0].stop):
                for x in range(box[1].start, box[1].stop):
                    s, t = (x + 0.5 - x1) / (x2 - x1), (y + 0.5 - y1) / (y2 - y1)
                    p = at(s, t)
                    if test:
                        art[y, x] = [int(p[0] * 40) % 256, int(p[1] * 25) % 256, int(p[2] * 14) % 256, 255] if (int(p[0]) + int(p[1]) + int(p[2])) % 2 else [255, 255, 255, 255]
                        continue
                    if cube["mat"] == "butterfly":  # un ala de mariposa: cada píxel dice su color, no solo su tono
                        seen = mariposa.wing(cube, face, p)
                        if seen:
                            k, owner[y, x] = quantize(seen[0]), seen[1]
                            art[y, x] = (k, k, k, 255)
                            glow[y, x] = (k, k, k, seen[2]) if seen[2] else 0
                        continue
                    if cube["mat"] == "zigzag":
                        owner[y, x] = zigzag(cube, face, p)
                    if cube["opt"].get("zones"):
                        owner[y, x] = zone(cube, face, p) or owner[y, x]
                    if cube["mat"] in ("ink", "paper"):  # un brochazo que se seca, o papel recortado y escrito
                        v, gone, *written = getattr(pincel, cube["mat"])(cube, face, p, LIGHT[face], noise)
                        k = quantize(v)
                        art[y, x] = 0 if gone else (k, k, k, 255)
                        if written and written[0] and not gone:
                            owner[y, x] = cube["opt"].get("writing", "writing")
                        if cube["opt"].get("glow") and not gone and (written and written[0] or not cube["opt"].get("text")):  # lo escrito o, si no lleva letra, todo
                            glow[y, x] = (k, k, k, 255)
                        continue
                    split = torn_flesh(cube, face, p)[3] if cube["mat"] == "gash" else 0
                    if split:
                        owner[y, x] = cube["opt"]["seam"]
                    k = quantize(tone(cube, face, p, s, t))
                    art[y, x] = (k, k, k, 255)
                    if cube["mat"] == "smoke" and edge(p, cube["size"], AXIS[face]) < 0.8 and noise(cube["name"], face, "hueco", x, y) < 0.42:
                        art[y, x] = 0  # los bordes del humo, comidos
                        continue
                    if cube["opt"].get("torn") and ragged(cube, face, p):
                        art[y, x] = 0
                        continue
                    if cube["mat"] == "lick" and not licks(cube, p):
                        art[y, x] = 0
                        continue
                    if cube["mat"] == "flame":
                        hot, gone, *_ = burning(cube, p)
                        if gone:
                            art[y, x] = 0
                        elif hot > 0.06:
                            glow[y, x] = (k, k, k, int(40 + 215 * hot))
                        continue
                    if cube["mat"] == "sonar":
                        if AXIS[face] != cube["size"].index(1) or not ringed(cube, p):
                            art[y, x] = 0
                        else:
                            glow[y, x] = (k, k, k, 255)
                        continue
                    if split == 2:
                        glow[y, x] = (k, k, k, 230)
                    elif cube["opt"].get("glow"):
                        glow[y, x] = (k, k, k, max(110, k) if cube["mat"] == "core" else 255)
                    elif cube["mat"] in shine:
                        glow[y, x] = (k, k, k, shine[cube["mat"]](p[0] / cube["size"][0], k))
                    elif cube["mat"] == "aura":  # brilla por los cantos
                        glow[y, x] = (k, k, k, 210 if edge(p, cube["size"], AXIS[face]) < 0.5 else 70)
                    elif cube["mat"] in ("rock", "husk") and lit_crack(cube, face, p):
                        glow[y, x] = (k, k, k, 255 if lit_crack(cube, face, p) == 1 else 110)
    if not test:
        features(model, art, glow)
        if model.get("paint"):
            colour(model, art, glow, owner)
    Image.fromarray(art).save(sys.argv[2])
    if not test:
        Image.fromarray(glow).save(sys.argv[2].replace(".png", "_glowmask.png"))
    print(f"{model['id']}: {W}x{H}, ocupado el {taken.mean() * 100:.0f} %")


if __name__ == "__main__":
    main()
