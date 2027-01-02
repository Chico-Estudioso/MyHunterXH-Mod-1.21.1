"""Pinta la textura de la gente sencilla (sencillo.js): la skin de siempre y, al lado, los detalles en volumen. Cada uno dice cómo es la suya en pieles/<id>.py.

    python piel.py modelo.json textura.png        ← lo llama hacer.py

En pieles/<id>.py, una función pinta(s):
    s.base('gon')                                          parte de una skin que ya existe
    s.paint('body', tela(MORADO))                          una pieza entera, por su nombre o con comodines: '*_arm', 'pelo_*'. Solo unas caras: faces='north south'
    s.paint('body jacket', lambda p: ROJO[2] if p.y < 14 else None)      None deja lo que hubiera. p.x, p.y, p.z: el punto en el modelo (derecha +x, delante -z); p.i, p.j: el píxel de esa cara; p.w, p.h: lo que mide
    s.paint('body', lambda p: p.c and aclara(p.c, 0.1))    p.c: el color que ya había, o None
    s.draw('head', 'north', 3, 6, ['.XX.', 'XooX'], {'X': '200818', 'o': luz('ff3040')})      un dibujo a mano, letra a letra. luz(): además, brilla. '': lo borra

Y, si la tiene, otra función skin(s), con las mismas herramientas: pinta su skin normal de 64 × 64 (la de quien juega sin modelos 3D) y la deja en pieles/skins/<id sin _body>.png, antes que el cuerpo,
que así puede partir de ella con s.base(). Empieza de la del autor, si está en pieles/originales/, y si no, en blanco. Con brazos de cuatro píxeles, que es lo que pide el juego.

    s.como('vesna_body', ROJO=COBRE)                       la misma persona en otra versión (version.js): pinta lo de la otra, sin lo que esta no lleve y con los colores o las funciones que se cambien. Lo suyo, después

Si el personaje es nuevo de arriba abajo, no hace falta: con una función carita(s), la skin normal se calca sola del cuerpo ya pintado (calcar.py) y ahí solo se vuelve a dibujar la cara, a 8 × 8.
"""
import fnmatch
import importlib.util
import json
import subprocess
import sys
from pathlib import Path

import numpy as np
from PIL import Image

import pintar

HERE = Path(__file__).resolve().parent
TEXTURES = HERE.parent.parent / "src/main/resources/assets/myhunterxh/textures/entity"
SKINS = HERE / "pieles/skins"  # las retocadas (retoques.py), que mandan sobre las del juego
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


def aclara(c, k):
    """El mismo color con más luz (k mayor que 0) o con menos."""
    return tuple(max(0, min(255, round(v * (1 + k)))) for v in c[:3])


def mezcla(a, b, k):
    return tuple(round(x + (y - x) * k) for x, y in zip(rgb(a), rgb(b)))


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


# Dónde está cada parte en una skin de 64 × 64: esquina, ancho, alto y fondo
SKIN = {"head": (0, 0, 8, 8, 8), "hat": (32, 0, 8, 8, 8), "body": (16, 16, 8, 12, 4), "jacket": (16, 32, 8, 12, 4), "right_arm": (40, 16, 4, 12, 4), "right_sleeve": (40, 32, 4, 12, 4),
        "left_arm": (32, 48, 4, 12, 4), "left_sleeve": (48, 48, 4, 12, 4), "right_leg": (0, 16, 4, 12, 4), "right_pants": (0, 32, 4, 12, 4), "left_leg": (16, 48, 4, 12, 4), "left_pants": (0, 48, 4, 12, 4)}


def mide(im, name):
    """El sitio de una parte en esa skin. Las finas llevan el brazo de tres píxeles: se sabe porque les sobra una columna sin pintar."""
    u, v, w, h, d = SKIN[name]
    fina = ("arm" in name or "sleeve" in name) and not np.asarray(im)[20:32, 54:56, 3].any()
    return u, v, 3 if fina else w, h, d


def encaja(n, out, drop=None):
    """Qué fila de las n de la skin va en cada una de las que hay."""
    if out >= n:
        return [i * n // out for i in range(out)]
    drop = drop or range((n - (n - out)) // 2, (n - (n - out)) // 2 + n - out)
    return [i for i in range(n) if i not in set(drop)]


class Punto:
    __slots__ = ("name", "face", "i", "j", "w", "h", "x", "y", "z", "y0", "y1", "left", "c")


class Piel:
    def __init__(self, model):
        self.scale = pintar.SCALE = model["detail"]
        W, H = (v * self.scale for v in model["tex"])
        self.art, self.glow = np.zeros((H, W, 4), np.uint8), np.zeros((H, W, 4), np.uint8)
        self.done = np.zeros((H, W), bool)
        self.cubes = {c["name"]: c for c in model["cubes"]}
        self.faltan = False  # si puede pedirse una pieza que no está: solo mientras pinta la otra versión

    def como(self, otra, **cambios):
        """Pinta lo mismo que pieles/<otra>.py. Lo que esta versión no lleva, se lo salta. cambios: lo que allí se llama así, una rampa o una función, aquí es otra cosa."""
        who = importlib.import_module(otra)
        antes = {k: getattr(who, k) for k in cambios}
        faltaban, self.faltan = self.faltan, True
        vars(who).update(cambios)
        who.pinta(self)
        vars(who).update(antes)
        self.faltan = faltaban

    def rect(self, name, face):
        """La cara en píxeles, como se ve desde fuera: esquina, medidas y si va del revés a lo ancho o a lo alto."""
        x1, y1, x2, y2 = (round(v * self.scale) for v in self.cubes[name]["faces"][face])
        return min(x1, x2), min(y1, y2), abs(x2 - x1), abs(y2 - y1), x1 > x2, y1 > y2

    def base(self, skin, quita=None):
        """Una skin que ya existe. Si el cuerpo mide otra cosa, se quitan filas del medio o se repiten; quita={'leg': [4, 5, 6]} dice cuáles."""
        im = np.array(Image.open(next(p for p in (SKINS / f"{skin}.png", TEXTURES / f"{skin}.png") if p.exists())).convert("RGBA"))
        for name in SKIN:
            if name not in self.cubes:
                continue
            u, v, w, h, d = mide(im, name)
            drop = next((q for k, q in (quita or {}).items() if k in name or k == "leg" and "pants" in name or k == "arm" and "sleeve" in name or k == "body" and name == "jacket"), None)
            for face, (a, b, n, k) in {"east": (u, v + d, d, h), "north": (u + d, v + d, w, h), "west": (u + d + w, v + d, d, h), "south": (u + 2 * d + w, v + d, w, h), "up": (u + d, v, w, d), "down": (u + d + w, v, w, d)}.items():
                x0, y0, W, H, *_ = self.rect(name, face)
                S = self.scale
                cols, rows = encaja(n, W // S), encaja(k, H // S, drop if face not in ("up", "down") else None)
                for j in range(H):
                    for i in range(W):
                        c = im[b + rows[j // S], a + cols[i // S]]
                        self.art[y0 + j, x0 + i], self.done[y0 + j, x0 + i] = c, c[3] > 0

    def pick(self, names):
        for pattern in names.split():
            found = fnmatch.filter(self.cubes, pattern)
            if not found and not self.faltan:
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
                        p.c = tuple(int(v) for v in self.art[y, x]) if self.art[y, x, 3] else None
                        c = color(p) if callable(color) else color
                        if c is not None:
                            self.put(x, y, c)

    def draw(self, name, face, x, y, rows, ink, flip=False):
        if self.faltan and name not in self.cubes:
            return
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


def lienzo():
    """El cuerpo de jugador sin nada encima (lienzo.js)."""
    canvas = HERE.parent.parent / "build/modelos/persona_4.json"
    if not canvas.exists():
        subprocess.run(["node", "lienzo.js", str(canvas.parent)], cwd=HERE, check=True)
    return json.loads(canvas.read_text("utf8"))


def skin(who, name):
    """La skin normal, sobre el cuerpo de jugador."""
    scale, s = pintar.SCALE, Piel(lienzo())
    drawn = HERE / "pieles/originales" / f"{name}.png"
    s.art[:] = np.array(Image.open(drawn).convert("RGBA")) if drawn.exists() else 0
    s.done = s.art[..., 3] > 0
    who.skin(s)
    holes = list(s.holes())
    if holes:
        print(f"{name}, la skin: sin pintar: {', '.join(holes)}")
    Image.fromarray(s.art).save(SKINS / f"{name}.png")
    pintar.SCALE = scale


def main(model, out):
    model = json.loads(Path(model).read_text("utf8"))
    sys.path.insert(0, str(HERE / "pieles"))  # para lo que comparten varios, como un uniforme
    spec = importlib.util.spec_from_file_location("piel_de", HERE / "pieles" / f"{model['id']}.py")
    who = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(who)
    if hasattr(who, "skin"):
        skin(who, model["id"].removesuffix("_body"))
    s = Piel(model)
    who.pinta(s)
    holes = list(s.holes())
    if holes:
        print(f"{model['id']}: sin pintar: {', '.join(holes)}")
    if hasattr(who, "carita"):
        import calcar
        persona = lienzo()
        scale, pintar.SCALE = pintar.SCALE, 1
        t = Piel(persona)
        t.art = calcar.calca(model, s.art, persona, t.rect)
        who.carita(t)
        Image.fromarray(t.art).save(SKINS / f"{model['id'].removesuffix('_body')}.png")
        pintar.SCALE = scale
    Image.fromarray(s.art).save(out)
    Image.fromarray(s.glow).save(out.replace(".png", "_glowmask.png"))
    print(f"{model['id']}: {s.art.shape[1]}x{s.art.shape[0]}, piel")


if __name__ == "__main__":
    sys.modules["piel"] = sys.modules["__main__"]
    main(*sys.argv[1:])
