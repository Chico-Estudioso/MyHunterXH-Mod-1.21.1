"""Pinta un ala de mariposa: la silueta recortada, las venas, el borde negro con sus motas y los colores, que cambian al alejarse del cuerpo. La forma está en mariposa.json.

Por detrás es casi negra, con las venas apenas marcadas: plegada, parece una capa.
"""
import json
import math
import os
from functools import lru_cache

SHAPE = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "mariposa.json"), encoding="utf8"))


def smooth(points, closed, n=6):
    """Una curva que pasa por todos los puntos."""
    out, N = [], len(points)
    get = (lambda i: points[i % N]) if closed else (lambda i: points[max(0, min(N - 1, i))])
    for i in range(N if closed else N - 1):
        a, b, c, d = (get(i + j) for j in (-1, 0, 1, 2))
        for k in range(n):
            t = k / n
            out.append(tuple(0.5 * (2 * b[j] + (c[j] - a[j]) * t + (2 * a[j] - 5 * b[j] + 4 * c[j] - d[j]) * t * t + (3 * b[j] - a[j] - 3 * c[j] + d[j]) * t ** 3) for j in (0, 1)))
    return out if closed else out + [tuple(points[-1])]


def far(p, line):
    """Lo lejos que está un punto de una línea quebrada."""
    best = 1e9
    for (ax, ay), (bx, by) in zip(line, line[1:]):
        dx, dy = bx - ax, by - ay
        t = max(0, min(1, ((p[0] - ax) * dx + (p[1] - ay) * dy) / (dx * dx + dy * dy or 1)))
        best = min(best, math.hypot(p[0] - ax - dx * t, p[1] - ay - dy * t))
    return best


def inside(p, ring):
    hit = False
    for (ax, ay), (bx, by) in zip(ring, ring[1:] + ring[:1]):
        if (ay > p[1]) != (by > p[1]) and p[0] < (bx - ax) * (p[1] - ay) / (by - ay) + ax:
            hit = not hit
    return hit


@lru_cache(None)
def lines(name):
    w = SHAPE[name]
    ring = smooth(w["outline"], True)
    a, b = w["edge"]  # del punto a al b va el borde de fuera, el ancho
    rim = ring[a * 6:b * 6 + 1]
    veins = [smooth(v, False) for v in w["veins"]]
    ends = sorted((v[-1] for v in veins[:-1]), key=lambda e: min(range(len(rim)), key=lambda i: math.dist(rim[i], e)))
    spots = []
    for p, q in zip(ends, ends[1:]):  # una mota entre vena y vena, metida en el borde
        i, j = (min(range(len(rim)), key=lambda i: math.dist(rim[i], e)) for e in (p, q))
        m = rim[(i + j) // 2]
        L = math.hypot(*m) or 1
        spots.append((m[0] - m[0] / L * 2.4, m[1] - m[1] / L * 2.4))
    return ring, rim, veins, spots


@lru_cache(None)
def pixel(name, u, v):
    """Aire (None) o (tono, de qué color, si es del borde o de una vena)."""
    w, p = SHAPE[name], (u, v)
    ring, rim, veins, spots = lines(name)
    if not inside(p, ring):
        return None
    away, out = far(p, ring + ring[:1]), far(p, rim)
    if any(max(abs(u - x), abs(v - y)) < 1.1 for x, y in spots) and away > 0.6:
        return 0.86, "wing_spot", False
    if away < 1.05 or out < 4.2:
        return 0.30 + (0.10 if away < 0.8 else 0.0), "wing_ink", True
    near = min(far(p, l) for l in veins)
    if near < 0.62 or near < 0.62 + (5.4 - out) * 0.5:  # las venas se ensanchan al llegar al borde
        return 0.22, "wing_ink", True
    r = math.hypot(u, v) / w["far"] + 0.035 * math.sin(u * 0.5 + v * 0.31)
    hue = [h for at, h in w["hues"] if r >= at][-1]
    turn = min((abs(r - at) for at, _ in w["hues"][1:]))
    if turn < 0.022 and int(u) % 2 == int(v) % 2:  # entre un color y el siguiente, un tablero: así se funden a lo pixel
        hue = w["hues"][min(len(w["hues"]) - 1, max(0, [h for _, h in w["hues"]].index(hue) + (1 if any(0 < at - r < 0.022 for at, _ in w["hues"]) else -1)))][1]
    streak = 0.05 * math.sin(math.atan2(v, u + 4) * 46)
    return 0.62 + 0.30 * min(1.0, (near - 0.6) / 2.6) + streak, hue, False


def wing(cube, face, p):
    """(tono, color, cuánto brilla) de un punto de la lámina, o None si ahí no hay ala."""
    opt = cube["opt"]
    if face not in ("north", "south"):
        return None
    u = opt["u"] + p[0] if opt["side"] > 0 else opt["u"] + cube["size"][0] - p[0]
    seen = pixel(opt["wing"], round(u * 2) / 2, round((opt["v"] + p[1]) * 2) / 2)
    if not seen:
        return None
    tone, hue, ink = seen
    if face == "south":  # por fuera, una capa: oscura, con las venas un poco más claras
        fold = 0.05 * math.sin(math.atan2(opt["v"] + p[1], u + 4) * 22)
        return (0.62, "wing_ink", 0) if ink and tone < 0.25 else (0.34 + fold + (0.10 if ink else 0.0), "wing_ink", 0)
    return tone, hue, 0 if ink else 70
