"""El taller de los objetos en la mano: cajas, materiales y dibujo de sus caras. Lo usan formas.py (las plantillas) y objetos.py (cada objeto).

Un objeto mide como mucho un bloque: 16 unidades. El centro es (0, 0, 0). Su cara buena mira a +z (sur), arriba es +y y su derecha, vista de frente, +x.
La textura va a dos píxeles por unidad. Se guarda en build/objetos/ con el mismo formato que usa Minecraft, y de ahí lo abre Blockbench.
"""
import json
import math
from pathlib import Path

import numpy as np
from PIL import Image

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[1]
OUT = REPO / "build/objetos/held"
ANGLES = (-45, -22.5, 0, 22.5, 45)  # los únicos giros que admite un modelo de objeto en 1.21.1, y por un solo eje
AXES = {"x": 0, "y": 1, "z": 2}
FACES = ("south", "north", "east", "west", "up", "down")

# De oscuro a claro. Cinco tonos por material: es lo que hace que se vea de píxeles y no de foto.
TONES = {
    "slate": "1b1d2b 292c3f 3b4058 565d7b 7f88a8", "gold": "74430f ab6b18 d9982a f4c552 ffecA6", "steel": "454a5e 6a7088 959cb4 c4cbdd f0f3fa", "iron": "23252f 343743 4b4f5e 696e80 8f95a8",
    "paper": "a78f60 c8b382 e1d0a3 f0e5c3 fcf7e4", "crimson": "360a15 580f1f 80172b a5263a ca4653", "violet": "190d36 2b185c 402585 5b38b0 835fdc", "wood": "432713 673f1f 8a582d ae7743 d09d66",
    "rope": "5f4121 8b6236 b48850 d5ad73 f0d5a0", "amethyst": "341458 56278f 7a40c8 a56bf0 d9b2ff", "black": "08080d 12131b 1e202b 2d303f 454960", "red": "560c15 87141f b71f2d de3b41 f8736a",
    "white": "9d94a5 c3bccb e2dde7 f4f1f7 ffffff", "leaf": "1b521f 2c782b 49a238 74c94e b0ee7a", "leather": "26170f 3e2618 583724 774f34 9b7250", "ink": "0b0a12 15131f 221f30 322d45 4a4363",
    "blue": "143a66 1f5a96 2f82c4 59b1e8 a6dcfa", "teal": "0d4a55 13707a 1fa0a0 4fd0bd a8f3dd", "bone": "6a5a42 a08d69 cdbd96 ebe1c4 fffbec", "blade": "566074 8590a8 b6c0d2 dde4ee ffffff", "nen": "1b4a78 2f7fb5 5cb7e2 a3e1f6 effcff",
    "night": "08060d 110c18 1b1526 2b223c 4a3c64", "gum": "1c0a1a 34112c 541b40 7d2d58 a94b76",
}
RAMP = {k: [tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) for c in v.split()] for k, v in TONES.items()}
# Cómo se ve cada uno: qué dibuja encima de los tonos.
LOOK = {"slate": "smooth", "gold": "metal", "steel": "metal", "iron": "metal", "paper": "speckle", "crimson": "leather", "violet": "leather", "wood": "grain", "rope": "twist", "amethyst": "gem", "black": "cloth", "red": "cloth",
        "white": "smooth", "leaf": "vein", "leather": "leather", "ink": "smooth", "blue": "smooth", "bone": "marrow", "teal": "gem", "blade": "blade", "nen": "blade", "night": "sinew", "gum": "sinew"}


def rnd(*key):
    h = 2166136261
    for k in key:
        for b in str(k).encode():
            h = (h ^ b) * 16777619 & 0xFFFFFFFF
    h ^= h >> 13
    return (h * 1540483477 & 0xFFFFFFFF) / 4294967296


def paint(mat, w, h, face, name, tone=0.0):
    """Una cara de w×h píxeles, tal como se ve desde fuera."""
    out = np.zeros((h, w, 4), np.uint8)
    if mat == "glass":  # se ve a través: solo el canto y un brillo
        for y in range(h):
            for x in range(w):
                edge = x in (0, w - 1) or y == 0
                shine = (x + y) % 11 in (3, 4) and y < h * 0.7
                out[y, x] = (235, 248, 255, 165) if edge else (225, 244, 255, 120) if shine else (190, 225, 245, 46)
        return out
    ramp, look = RAMP[mat], LOOK[mat]
    for y in range(h):
        for x in range(w):
            u, v, n = (x + 0.5) / w, (y + 0.5) / h, rnd(name, face, x, y)
            k = 2.0 + tone + 0.7 * (0.5 - v) + {"up": 0.5, "down": -0.6}.get(face, 0)
            if w > 3 and h > 3:
                k += (0.9 if y == 0 else 0) + (0.5 if x == 0 else 0) - (0.9 if y == h - 1 else 0) - (0.5 if x == w - 1 else 0)
            if look == "metal":
                k += 1.0 * math.exp(-((u - v * 0.5 - 0.30) / 0.10) ** 2) - 0.5 * (v > 0.75) + 0.08 * (n - 0.5)
            elif look == "smooth":
                k += 0.6 * math.exp(-((u + v - 0.55) / 0.12) ** 2) + 0.08 * (n - 0.5)
            elif look == "leather":
                k += 0.9 * (rnd(name, face, x // 2, y // 2) - 0.5) + 0.7 * (n - 0.5)
            elif look == "speckle":
                k += 0.6 + (-0.8 if n > 0.93 else 0) + 0.35 * (n - 0.5)
            elif look == "grain":
                run = rnd(name, face, x if h >= w else y)
                k += 1.3 * (run - 0.5) + 0.5 * (n - 0.5)
            elif look == "twist":
                k += (0.9, 0.5, -0.4, -1.1)[(x + y) % 4] + 0.3 * (n - 0.5)
            elif look == "cloth":
                k += (0.3, 0.0, -0.4, 0.1, 0.5, 0.0)[(x + int(3 * rnd(name, y // 5))) % 6] + 0.5 * (n - 0.5)
            elif look == "gem":
                k += 1.4 * (rnd(name, face, (x + y) // 3, (x - y) // 4) - 0.45)
            elif look == "marrow":  # hueso: vetas a lo largo, algún poro y el centro más claro
                k += 0.5 + 0.7 * (rnd(name, face, x if h >= w else y) - 0.5) + 0.7 * math.exp(-((u - 0.4) / 0.22) ** 2) - (1.3 if n > 0.95 else 0) + 0.3 * (n - 0.5)
            elif look == "sinew":  # algo vivo: fibras a lo largo, que se cortan y vuelven a empezar
                along, across = (y, x) if h >= w else (x, y)
                k += 0.2 + 1.5 * (rnd(name, face, across, (along + int(5 * rnd(name, across))) // 5) - 0.5) + 0.3 * (n - 0.5)
            elif look == "vein":
                k += (1.0 if abs(y - h / 2) < 0.6 else 0.5 if (x + abs(int(y - h / 2)) * 1) % 4 == 0 else -0.2) + 0.3 * (n - 0.5)
            elif look == "blade":
                k += 0.4 + 1.2 * math.exp(-((u - 0.30 + 0.25 * (v - 0.5)) / 0.12) ** 2) - 0.6 * (u > 0.62)
            out[y, x] = (*ramp[max(0, min(4, round(k)))], 255)
    return out


def rgb(c, alpha=255):
    return (*(RAMP[c][2] if c in RAMP else [int(c[i:i + 2], 16) for i in (0, 2, 4)]), alpha)


def rows(text, colors, at=(0, 0)):
    """Un dibujo a mano: cada letra, un color de «colors»; el punto no pinta."""
    def fn(px):
        for y, line in enumerate(text.split()):
            for x, ch in enumerate(line):
                if ch != "." and 0 <= y + at[1] < px.shape[0] and 0 <= x + at[0] < px.shape[1]:
                    px[y + at[1], x + at[0]] = rgb(colors[ch])
    return fn


class Cosa:
    def __init__(self, name, frames=1, ticks=2, blend=False):
        self.id, self.boxes, self.frames, self.ticks, self.blend, self.display = name, [], frames, ticks, blend, {}

    def box(self, name, at, size, mat, rot=None, glow=False, tone=0.0, hide=(), mats=None, around=None):
        """Una caja: centro, tamaño y material. rot: («z», 22.5), alrededor de su centro o de «around». glow: lo que brilla, de 0 a 15 (True es 15). hide: las caras que no se ven nunca. mats: otro material en alguna cara."""
        assert name not in [b["name"] for b in self.boxes], f"{self.id}: {name} está repetido"
        self.boxes.append({"name": name, "at": at, "size": size, "mat": mat, "rot": rot, "glow": glow, "tone": tone, "hide": hide.split() if isinstance(hide, str) else hide, "mats": mats or {}, "around": around or at, "draw": {}, "live": {}})
        return self

    def draw(self, name, face, fn):
        """Pinta encima de una cara: fn(píxeles) con la cara ya pintada de su material."""
        self.find(name)["draw"].setdefault(face, []).append(fn)
        return self

    def live(self, name, face, fn):
        """Una cara que se mueve: fn(píxeles, t), con t de 0 a 1. Se repite sin parar."""
        self.find(name)["live"][face] = fn
        return self

    def find(self, name):
        return next(b for b in self.boxes if b["name"] == name)

    def save(self):
        OUT.mkdir(parents=True, exist_ok=True)
        still, moving = [], []
        self.boxes.sort(key=lambda b: b["mat"] == "glass" or b["name"].startswith("aura"))  # lo transparente, al final: si no, tapa lo que tiene detrás
        for b in self.boxes:
            w, h, d = b["size"]
            for f in FACES:
                if f in b["hide"]:
                    continue
                size = {"south": (w, h), "north": (w, h), "east": (d, h), "west": (d, h), "up": (w, d), "down": (w, d)}[f]
                px = tuple(max(1, round(2 * v)) for v in size)
                art = paint(b["mats"].get(f, b["mat"]), *px, f, self.id + b["name"], b["tone"])
                for fn in b["draw"].get(f, []):
                    fn(art)
                (moving if f in b["live"] else still).append((b, f, px, art))
        side, where = pack([e[2] for e in still])
        sheet = np.zeros((side, side, 4), np.uint8)
        for (b, f, (w, h), art), (x, y) in zip(still, where):
            sheet[y:y + h, x:x + w] = art
            b.setdefault("uv", {})[f] = ("#0", x, y, w, h, side)
        bleed(sheet)
        Image.fromarray(sheet).save(OUT / f"{self.id}.png")
        textures = {"0": f"myhunterxh:item/held/{self.id}", "particle": f"myhunterxh:item/held/{self.id}"}
        if moving:
            size, where = pack([e[2] for e in moving], 16)
            film = np.zeros((size * self.frames, size, 4), np.uint8)
            for (b, f, (w, h), art), (x, y) in zip(moving, where):
                b.setdefault("uv", {})[f] = ("#1", x, y, w, h, size)
                for k in range(self.frames):
                    frame = art.copy()
                    b["live"][f](frame, k / self.frames)
                    film[k * size + y:k * size + y + h, x:x + w] = frame
            for k in range(self.frames):
                bleed(film[k * size:(k + 1) * size])
            Image.fromarray(film).save(OUT / f"{self.id}_vivo.png")
            (OUT / f"{self.id}_vivo.png.mcmeta").write_text(json.dumps({"animation": {"frametime": self.ticks, "interpolate": self.blend}}) + "\n", encoding="utf-8")
            textures["1"] = f"myhunterxh:item/held/{self.id}_vivo"
        elements = []
        for b in self.boxes:
            lo = [round(8 + c - s / 2, 4) for c, s in zip(b["at"], b["size"])]
            e = {"name": b["name"], "from": lo, "to": [round(v + s, 4) for v, s in zip(lo, b["size"])]}
            if b["rot"]:
                axis, angle = b["rot"]
                assert angle in ANGLES, f"{self.id}/{b['name']}: {angle}° no vale; solo {ANGLES}"
                e["rotation"] = {"angle": angle, "axis": axis, "origin": [round(8 + v, 4) for v in b["around"]]}
            if b["glow"]:
                shine = 15 if b["glow"] is True else b["glow"]
                e["neoforge_data"] = {"block_light": shine, "sky_light": shine}
            e["faces"] = {f: {"uv": [round(v * 16 / side, 4) for v in (x, y, x + w, y + h)], "texture": tex} for f, (tex, x, y, w, h, side) in b.get("uv", {}).items()}
            assert all(-16 <= v <= 32 for v in e["from"] + e["to"]), f"{self.id}/{b['name']} se sale de lo que admite Minecraft"
            elements.append(e)
        model = {"credit": "Hecho en Blockbench", "gui_light": "front", "textures": textures, "elements": elements, "display": self.display}
        (OUT / f"{self.id}.json").write_text(json.dumps(model, indent=1), encoding="utf-8")
        return {"id": self.id, "cajas": len(elements), "caras": len(still) + len(moving), "textura": side}


def pack(sizes, least=32):
    """Dónde va cada cara. El lado es siempre 16, 32, 64 o 128: con otro, Minecraft empeora de lejos todas las texturas del juego."""
    order = sorted(range(len(sizes)), key=lambda i: (-sizes[i][1], -sizes[i][0]))
    for side in (s for s in (16, 32, 64, 128) if s >= least):
        x = y = row = 0
        out = [None] * len(sizes)
        for i in order:
            w, h = sizes[i]
            if x + w > side:
                x, y, row = 0, y + row, 0
            if y + h > side or w > side:
                break
            out[i] = (x, y)
            x, row = x + w, max(row, h)
        else:
            return side, out
    raise SystemExit("No cabe en 128×128: sobran caras. Quita las que no se ven con hide=")


def bleed(sheet):
    """Lo vacío coge el color de al lado, sin verse: así no salen rayas en los bordes."""
    empty = sheet[..., 3] == 0
    if empty.all():
        return
    fill = sheet[..., :3][~empty].mean(0).astype(np.uint8)
    sheet[empty, :3] = fill
