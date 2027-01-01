"""Pinta la textura de la gente sencilla (sencillo.js): la skin de siempre y, al lado, los detalles en volumen. Cada uno dice cómo es la suya en pieles/<id>.py.

    python piel.py modelo.json textura.png        ← lo llama hacer.py

En pieles/<id>.py, una función pinta(s):
    s.base('gon')                                          parte de una skin que ya existe
    s.paint('body', tela(MORADO))                          una pieza entera, por su nombre o con comodines: '*_arm', 'pelo_*'. Solo unas caras: faces='north south'
    s.paint('body jacket', lambda p: ROJO[2] if p.y < 14 else None)      None deja lo que hubiera. p.x, p.y, p.z: el punto en el modelo (derecha +x, delante -z); p.i, p.j: el píxel de esa cara; p.w, p.h: lo que mide
    s.draw('head', 'north', 3, 6, ['.XX.', 'XooX'], {'X': '200818', 'o': luz('ff3040')})      un dibujo a mano, letra a letra. luz(): además, brilla. '': lo borra
"""
import fnmatch
import importlib.util
import json
import sys
from pathlib import Path

import numpy as np
from PIL import Image

import pintar

HERE = Path(__file__).resolve().parent
TEXTURES = HERE.parent.parent / "src/main/resources/assets/myhunterxh/textures/entity"
LIGHT = {"up": 0.16, "north": 0.03, "south": -0.03, "east": -0.02, "west": -0.02, "down": -0.3}


def rgb(c):
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) if isinstance(c, str) else tuple(c)


def tonos(*colores, n=7):
    """Una rampa de n tonos que pasa por esos colores, del más oscuro al más claro."""
    stops = [rgb(c) for c in colores]
    out = []
    for k in range(n):
        at = k / (n - 1) * (len(stops) - 1)
        i = min(len(stops) - 2, int(at))
        out.append(tuple(round(a + (b - a) * (at - i)) for a, b in zip(stops[i], stops[i + 1])))
    return out


class luz(tuple):
    """Un color que, además, brilla en la oscuridad."""
    def __new__(cls, c):
        return super().__new__(cls, rgb(c))


def azar(*key):
    return pintar.noise(*key)


def _h(x, y, z, seed):
    n = (x * 73856093 ^ y * 19349663 ^ z * 83492791 ^ seed * 2654435761) & 0xFFFFFFFF
    n = ((n ^ n >> 13) * 1274126177) & 0xFFFFFFFF
    return ((n ^ n >> 16) & 0xFFFF) / 65535


def suave(x, y, z, seed=1):
    """Manchas suaves en el espacio: siguen de una cara a otra sin costura. De 0 a 1."""
    i, j, k = int(np.floor(x)), int(np.floor(y)), int(np.floor(z))
    f, g, h = (v * v * (3 - 2 * v) for v in (x - i, y - j, z - k))
    mix = lambda a, b, t: a + (b - a) * t
    row = lambda b, c: mix(_h(i, j + b, k + c, seed), _h(i + 1, j + b, k + c, seed), f)
    return mix(mix(row(0, 0), row(1, 0), g), mix(row(0, 1), row(1, 1), g), h)


def tono(rampa, v):
    return rampa[int(round(max(0.0, min(1.0, v)) * (len(rampa) - 1)))]


def borde(p):
    return min(p.i, p.j, p.w - 1 - p.i, p.h - 1 - p.j)


def tela(rampa, seed=1, pliegue=0.5, base=0.52, alto=0.22, canto=0.1, ancho=2.6, largo=6.5):
    """Ropa: más clara arriba, pliegues que siguen alrededor del cuerpo y los cantos algo más oscuros. Pocos tonos y limpios."""
    def f(p):
        v = base + LIGHT[p.face] + alto * ((p.y - p.y0) / (p.y1 - p.y0 or 1) - 0.5)
        v += pliegue * (suave(p.x / ancho + p.y * 0.12, p.y / largo, p.z / ancho, seed) - 0.5)
        return tono(rampa, v - (canto if borde(p) < 1 and p.face not in ("up", "down") else 0))
    return f


def liso(rampa, v=0.55, grano=0.0, seed=1):
    """Cuero, metal o piel: un tono por cara, el canto de arriba con luz y el de abajo en sombra."""
    def f(p):
        k = v + LIGHT[p.face] + grano * (azar(seed, p.name, p.face, p.i, p.j) - 0.5)
        if p.face not in ("up", "down"):
            k += 0.16 if p.j == 0 else -0.16 if p.j == p.h - 1 else 0
        return tono(rampa, k)
    return f


class Punto:
    __slots__ = ("name", "face", "i", "j", "w", "h", "x", "y", "z", "y0", "y1", "left")


class Piel:
    def __init__(self, model):
        self.scale = pintar.SCALE = model["detail"]
        W, H = (v * self.scale for v in model["tex"])
        self.art, self.glow = np.zeros((H, W, 4), np.uint8), np.zeros((H, W, 4), np.uint8)
        self.done = np.zeros((H, W), bool)
        self.cubes = {c["name"]: c for c in model["cubes"]}

    def rect(self, name, face):
        """La cara en píxeles, como se ve desde fuera: esquina, medidas y si va del revés a lo ancho o a lo alto."""
        x1, y1, x2, y2 = (round(v * self.scale) for v in self.cubes[name]["faces"][face])
        return min(x1, x2), min(y1, y2), abs(x2 - x1), abs(y2 - y1), x1 > x2, y1 > y2

    def base(self, skin):
        im = np.array(Image.open(TEXTURES / f"{skin}.png").convert("RGBA").resize((64 * self.scale,) * 2, Image.Resampling.NEAREST))
        self.art[:im.shape[0], :im.shape[1]] = im
        self.done[:im.shape[0], :im.shape[1]] = im[..., 3] > 0

    def pick(self, names):
        for pattern in names.split():
            found = fnmatch.filter(self.cubes, pattern)
            if not found:
                raise SystemExit(f"No hay ninguna pieza {pattern}")
            yield from found

    def put(self, x, y, c):
        self.done[y, x] = True
        if c == "":
            self.art[y, x] = self.glow[y, x] = 0
            return
        shine, c = isinstance(c, luz), rgb(c)
        self.art[y, x] = (*c, 255) if len(c) == 3 else c
        self.glow[y, x] = (*c, 255) if shine else 0

    def paint(self, names, color, faces="north south east west up down"):
        for name in self.pick(names):
            cube = self.cubes[name]
            table = pintar.faces(cube)
            for face in faces.split():
                (x1, y1, x2, y2), at, _ = table[face]
                x0, y0, w, h, rx, ry = self.rect(name, face)
                for j in range(h):
                    for i in range(w):
                        x, y = x0 + i, y0 + j
                        q = at((x + 0.5 - x1 * self.scale) / ((x2 - x1) * self.scale), (y + 0.5 - y1 * self.scale) / ((y2 - y1) * self.scale))
                        p = Punto()
                        p.name, p.face, p.i, p.j, p.w, p.h = name, face, w - 1 - i if rx else i, h - 1 - j if ry else j, w, h
                        p.x, p.y, p.z = (a + b for a, b in zip(cube["from"], q))
                        p.y0, p.y1, p.left = cube["from"][1], cube["from"][1] + cube["size"][1], p.x < 0
                        c = color(p) if callable(color) else color
                        if c is not None:
                            self.put(x, y, c)

    def draw(self, name, face, x, y, rows, ink, flip=False):
        x0, y0, w, h, rx, ry = self.rect(name, face)
        for j, row in enumerate(rows):
            for i, ch in enumerate(row[::-1] if flip else row):
                a, b = x + i, y + j
                if ch != "." and 0 <= a < w and 0 <= b < h:
                    self.put(x0 + (w - 1 - a if rx else a), y0 + (h - 1 - b if ry else b), ink[ch])

    def get(self, name, face, i, j):
        x0, y0, w, h, rx, ry = self.rect(name, face)
        return tuple(int(v) for v in self.art[y0 + (h - 1 - j if ry else j), x0 + (w - 1 - i if rx else i)])

    def holes(self):
        """Las caras del cuerpo, o de un detalle, que se han quedado sin pintar del todo."""
        for name in self.cubes:
            for face in ("north", "south", "east", "west", "up", "down"):
                x, y, w, h, *_ = self.rect(name, face)
                if not self.done[y:y + h, x:x + w].all() and name not in ("hat", "jacket", "right_sleeve", "left_sleeve", "right_pants", "left_pants"):
                    yield f"{name} {face}"


def main(model, out):
    model = json.loads(Path(model).read_text("utf8"))
    sys.path.insert(0, str(HERE / "pieles"))  # para lo que comparten varios, como un uniforme
    spec = importlib.util.spec_from_file_location("piel_de", HERE / "pieles" / f"{model['id']}.py")
    who = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(who)
    s = Piel(model)
    who.pinta(s)
    holes = list(s.holes())
    if holes:
        print(f"{model['id']}: sin pintar: {', '.join(holes)}")
    Image.fromarray(s.art).save(out)
    Image.fromarray(s.glow).save(out.replace(".png", "_glowmask.png"))
    print(f"{model['id']}: {s.art.shape[1]}x{s.art.shape[0]}, piel")


if __name__ == "__main__":
    sys.modules["piel"] = sys.modules["__main__"]
    main(*sys.argv[1:])
