"""Saca la skin normal de 64 × 64 (la de quien juega sin modelos 3D) del cuerpo ya pintado: desde cada píxel de la skin mira hacia el modelo y coge lo primero que encuentra.

Lo llama piel.py cuando pieles/<id>.py tiene una función carita(s): calca el cuerpo entero y carita() dibuja encima la cara, que a la mitad de tamaño hay que volver a hacerla a mano.
Lo que sobresale (el pelo, una hombrera, un cinturón) va en la capa de fuera; lo que está lejos del cuerpo (una capa abierta, algo en la mano) no sale.
"""
import numpy as np

import giros

LEJOS = 3.2  # lo que puede sobresalir algo para que aún cuente, en píxeles de modelo
FUERA = {"head": "hat", "body": "jacket", "right_arm": "right_sleeve", "left_arm": "left_sleeve", "right_leg": "right_pants", "left_leg": "left_pants"}
NORMAL = {"north": (0, 0, -1), "south": (0, 0, 1), "east": (1, 0, 0), "west": (-1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}


def punto(face, s, t, w, h, d):
    """De (s, t), de 0 a 1 desde la esquina de arriba a la izquierda según se mira, a un punto de la caja."""
    return {"north": ((1 - s) * w, (1 - t) * h, 0 * s), "south": (s * w, (1 - t) * h, d + 0 * s), "east": (w + 0 * s, (1 - t) * h, (1 - s) * d), "west": (0 * s, (1 - t) * h, s * d),
            "up": (s * w, h + 0 * s, t * d), "down": (s * w, 0 * s, (1 - t) * d)}[face]


def grupo(model, part):
    """Los huesos que se ven en esa parte. Una falda cuelga del cuerpo, pero tapa las piernas."""
    up = {b["name"]: b["parent"] for b in model["bones"]}

    def root(n):
        while n and n not in FUERA:
            n = up[n]
        return n
    return {n for n in up if root(n) == part or "leg" in part and root(n) == "body"}


def mira(cubes, art, scale, o, n):
    """Lo primero que hay desde o hacia -n: lo que queda de camino y el color."""
    best, color = np.full(len(o), 1e9), np.zeros((len(o), 4))
    for c in cubes:
        R, size = np.array(giros.matrix(c["rot"])), np.array(c["size"], float)
        lo, pad = np.array(c["from"], float), c["inflate"]
        org = np.array(c["origin"] or lo + size / 2, float)
        p, v = (o - org) @ R + org - lo + pad, -np.array(n, float) @ R
        full = size + 2 * pad
        with np.errstate(divide="ignore", invalid="ignore"):
            a, b = -p / v, (full - p) / v
        flat = np.abs(v) < 1e-9
        near, far = np.where(flat, np.where((p >= 0) & (p <= full), -1e9, 1e9), np.minimum(a, b)), np.where(flat, 1e9, np.maximum(a, b))
        t = near.max(1)
        axis = near.argmax(1)
        hit = (t > 0) & (t <= far.min(1)) & (t < best)
        for k in np.flatnonzero(hit):
            x, y, z = np.clip((p[k] + v * t[k]) / full, 0, 0.9999)
            face = (("west", "east"), ("down", "up"), ("north", "south"))[axis[k]][int(v[axis[k]] < 0)]
            s, u = {"north": (1 - x, 1 - y), "south": (x, 1 - y), "east": (1 - z, 1 - y), "west": (z, 1 - y), "up": (x, z), "down": (x, 1 - z)}[face]
            x1, y1, x2, y2 = (q * scale for q in c["faces"][face])
            i, j = (int(np.floor(m + (q - m) * np.clip(r, 1e-4, 0.9999))) for m, q, r in ((x1, x2, s), (y1, y2, u)))
            got = art[min(max(j, 0), art.shape[0] - 1), min(max(i, 0), art.shape[1] - 1)]
            if got[3]:
                best[k], color[k] = t[k], got
    return best, color


def media(c):
    """De los cuatro puntos de un píxel, el que más se parece a la media: así no salen colores que nadie ha pintado."""
    c = c[c[:, 3] > 0]
    return None if len(c) == 0 else c[np.abs(c - c.mean(0)).sum(1).argmin()]


def calca(model, art, persona, rect):
    """persona: el lienzo de jugador (lienzo.js). rect: dónde está cada cara en él (Piel.rect)."""
    out = np.zeros((64, 64, 4), np.uint8)
    boxes, scale = {c["name"]: c for c in model["cubes"]}, model["detail"]
    for part, over in FUERA.items():
        bones, M, P = grupo(model, part), boxes[part], next(c for c in persona["cubes"] if c["name"] == part)
        mine = [c for c in model["cubes"] if c["bone"] in bones]
        for face, n in NORMAL.items():
            x0, y0, w, h, rx, ry = rect(part, face)
            gi, gj, q = np.meshgrid(np.arange(w), np.arange(h), np.arange(4), indexing="ij")
            s, t = (gi.ravel() + 0.25 + 0.5 * (q.ravel() % 2)) / w, (gj.ravel() + 0.25 + 0.5 * (q.ravel() // 2)) / h
            o = np.stack(punto(face, s, t, *(float(v) for v in M["size"])), 1) + np.array(M["from"]) + np.array(n) * LEJOS
            far, color = mira(mine, art, scale, o, n)
            _, own = mira([M], art, scale, o, n)
            fx, fy, fw, fh, qx, qy = rect(over, face)
            for k in range(0, len(o), 4):
                i, j = int(gi.ravel()[k]), int(gj.ravel()[k])
                top, under = media(color[k:k + 4]), media(own[k:k + 4])
                a, b = y0 + (h - 1 - j if ry else j), x0 + (w - 1 - i if rx else i)
                if (under if under is not None else top) is not None:
                    out[a, b] = under if under is not None else top
                if top is not None and np.median(far[k:k + 4]) < LEJOS - 0.18:
                    out[fy + (fh - 1 - j if qy else j), fx + (fw - 1 - i if qx else i)] = top
    return out
