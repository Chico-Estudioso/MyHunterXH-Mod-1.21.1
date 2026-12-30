"""El pincel de los objetos: formas a ocho veces su tamaño, con la luz de arriba a la izquierda, que acaban en un dibujo de 32 x 32 sin
bordes a medias, con su contorno y, si es algo raro, un halo de un píxel."""
import os
from math import cos, sin, pi, hypot

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

K = 8
INK = (18, 12, 26)
WHITE = (250, 250, 255)


def mix(a, b, t): return tuple(a[i] + (b[i] - a[i]) * t for i in range(3))
def light(c, t=.45): return mix(c, (255, 252, 240), t)
def dark(c, t=.45): return mix(c, (26, 14, 44), t)
def turn(points, degrees, cx=16, cy=16):
    a = degrees * pi / 180
    return [(cx + (x - cx) * cos(a) - (y - cy) * sin(a), cy + (x - cx) * sin(a) + (y - cy) * cos(a)) for x, y in points]


class Icon:
    """Las coordenadas son las del dibujo final. {@code tilt}: gira todo lo que venga después."""

    def __init__(self, size=32):
        self.n = size
        self.s = 32 * K
        self.rgb = np.zeros((self.s, self.s, 3))
        self.a = np.zeros((self.s, self.s))
        self.way = lambda p: p

    def tilt(self, degrees, cx=16, cy=16):
        self.way = (lambda p: turn(p, degrees, cx, cy)) if degrees else (lambda p: p)
        return self

    def skew(self, f):
        """Cualquier otra manera de llevar los puntos a su sitio."""
        self.way = lambda p: [f(x, y) for x, y in p]
        return self

    # ── Formas ──
    def poly(self, points, color, **o): return self._lay(lambda d: d.polygon(self._q(points), fill=255), color, **o)

    def ell(self, x, y, r, color, ry=None, **o):
        ry = r if ry is None else ry
        return self.poly([(x + r * cos(i * pi / 24), y + ry * sin(i * pi / 24)) for i in range(48)], color, **o)

    def rect(self, x0, y0, x1, y1, color, r=0, **o):
        if not r: return self.poly([(x0, y0), (x1, y0), (x1, y1), (x0, y1)], color, **o)
        p = []
        for cx, cy, a in ((x1 - r, y0 + r, -90), (x1 - r, y1 - r, 0), (x0 + r, y1 - r, 90), (x0 + r, y0 + r, 180)):
            p += [(cx + r * cos((a + i * 15) * pi / 180), cy + r * sin((a + i * 15) * pi / 180)) for i in range(7)]
        return self.poly(p, color, **o)

    def line(self, points, w, color, **o):
        q = self._q(points)

        def draw(d):
            d.line(q, fill=255, width=max(1, round(w * K)), joint='curve')
            for x, y in q: d.ellipse([x - w * K / 2, y - w * K / 2, x + w * K / 2, y + w * K / 2], fill=255)
        return self._lay(draw, color, **o)

    def arc(self, x, y, r, w, color, a0=0, a1=360, ry=None, **o):
        ry, n = r if ry is None else ry, max(8, int(abs(a1 - a0) / 6))
        return self.line([(x + r * cos((a0 + (a1 - a0) * i / n) * pi / 180), y + ry * sin((a0 + (a1 - a0) * i / n) * pi / 180)) for i in range(n + 1)], w, color, **o)

    def star(self, x, y, r, color, n=5, k=.45, rot=0, **o):
        return self.poly([(x + (r if i % 2 == 0 else r * k) * sin(rot + pi * i / n), y - (r if i % 2 == 0 else r * k) * cos(rot + pi * i / n)) for i in range(2 * n)], color, **o)

    def spark(self, x, y, r=2.2, color=WHITE): return self.star(x, y, r, color, 4, .28, bevel=0)

    def ball(self, x, y, r, color):
        self.ell(x, y, r, color, bevel=r * .55, k=1.1)
        return self.ell(x - r * .36, y - r * .4, r * .22, WHITE, bevel=0)

    def gem(self, points, color, cx=None, cy=None, k=.5):
        """Una piedra tallada: cada cara, según hacia dónde mire, y la tabla en el centro."""
        cx = sum(p[0] for p in points) / len(points) if cx is None else cx
        cy = sum(p[1] for p in points) / len(points) if cy is None else cy
        table = [(cx + (x - cx) * k, cy + (y - cy) * k) for x, y in points]
        for i in range(len(points)):
            j = (i + 1) % len(points)
            mx, my = (points[i][0] + points[j][0]) / 2 - cx, (points[i][1] + points[j][1]) / 2 - cy
            lit = -(mx * .6 + my * .8) / max(.01, hypot(mx, my))
            self.poly([points[i], points[j], table[j], table[i]], light(color, lit * .5) if lit > 0 else dark(color, -lit * .55), bevel=0)
        self.poly(table, light(color, .2), bevel=0)
        self.poly([table[0], table[len(table) // 3], (cx, cy)] if len(table) > 3 else table, light(color, .55), bevel=0)
        return self

    def cut(self, draw):
        """Quita lo que haya debajo de esa forma: {@code cut(lambda i: i.ell(…))}."""
        hole = Icon()
        hole.way = self.way
        draw(hole)
        self.a *= 1 - hole.a
        return self

    # ── Pintar ──
    def _q(self, points): return [(x * K, y * K) for x, y in self.way(points)]

    def _lay(self, draw, color, bevel=1.4, k=.8, alpha=1.0, down=None, rim=None):
        """{@code bevel}: lo redondo que es el canto, en píxeles. Cero, plano. {@code down}: el color de abajo, si va degradado. {@code rim}: un filo de ese
        color alrededor, para que se distinga de lo que tiene detrás."""
        im = Image.new('L', (self.s, self.s))
        draw(ImageDraw.Draw(im))
        if rim is not None: self._put(np.asarray(im.filter(ImageFilter.MaxFilter(13)), float) / 255, np.broadcast_to(np.array(rim, float), (self.s, self.s, 3)))
        m = np.asarray(im, float) / 255
        c = np.empty((self.s, self.s, 3))
        c[:] = color
        if down is not None and m.any():
            rows = np.where(m.any(1))[0]
            t = np.clip((np.arange(self.s) - rows[0]) / max(1, rows[-1] - rows[0]), 0, 1)
            t = np.round(t * 7) / 7
            c = c + (np.array(down, float) - c) * t[:, None, None]
        if bevel:
            soft = np.asarray(im.filter(ImageFilter.GaussianBlur(bevel * K * .7)), float) / 255
            gy, gx = np.gradient(soft)
            lit = np.clip((gx * .65 + gy * .8) * bevel * K * 2.4 * k, -1, 1)
            lit = np.round(lit * 5) / 5
            up, lo = np.clip(lit, 0, 1)[..., None] * .62, np.clip(-lit, 0, 1)[..., None] * .62
            c = c + (np.array([255, 250, 232.]) - c) * up
            c = c + (np.array([30, 14, 50.]) - c) * lo
        return self._put(m * alpha, c)

    def _put(self, m, c):
        out = m + self.a * (1 - m)
        w = np.where(out > 0, m / np.maximum(out, 1e-6), 0)[..., None]
        self.rgb = self.rgb * (1 - w) + c * w
        self.a = out
        return self

    def done(self, halo=None, edge=.8):
        n = self.n
        pre = Image.fromarray(np.clip(np.dstack([self.rgb * self.a[..., None], self.a * 255]), 0, 255).astype('uint8'), 'RGBA')
        small = np.asarray(pre.split()[3].resize((n, n), Image.BOX), float) / 255
        rgb = np.dstack([np.asarray(pre.split()[i].resize((n, n), Image.BOX), float) for i in range(3)]) / np.maximum(small, 1e-3)[..., None]
        on = small > .46
        out = np.zeros((n, n, 4), 'uint8')
        out[on, :3] = np.clip(np.round(rgb[on] / 6) * 6, 0, 255)
        out[on, 3] = 255
        near = lambda y, x, who: [(y + j, x + i) for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= x + i < n and 0 <= y + j < n and who[y + j, x + i]]
        rim = on.copy()
        for y in range(n):
            for x in range(n):
                if on[y, x]: continue
                by = near(y, x, on)
                if by:
                    out[y, x, :3] = [int(v) for v in mix(np.mean([out[p][:3] for p in by], 0), INK, edge)]
                    out[y, x, 3] = 255
                    rim[y, x] = True
        if halo is not None:
            for y in range(n):
                for x in range(n):
                    if not rim[y, x] and near(y, x, rim): out[y, x] = [int(v) for v in halo] + [150]
        return Image.fromarray(out, 'RGBA')


ICONS = {}


def icon(name=None, folder='item', size=32, halo=None, edge=.8):
    """Apunta un dibujo con el nombre de su archivo."""
    def wrap(f):
        ICONS[(folder, name or f.__name__)] = (f, size, halo, edge)
        return f
    return wrap


def make(key):
    f, size, halo, edge = ICONS[key]
    i = Icon(size)
    f(i)
    return i.done(halo, edge)


def write(root):
    for folder, name in ICONS: make((folder, name)).save(os.path.join(root, folder, name + '.png'))
