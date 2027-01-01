"""Los retoques de las skins de la serie. Salen de las del autor (originales/), sin cambiarles el dibujo, y quedan en skins/, en el mismo formato de 64 × 64:
valen para los modelos nuevos y, si se copian a textures/entity, para quien juegue sin ellos.

    python retoques.py [gon silva …]      → pieles/skins/<id>.png        y para verlas: python ../skins.py pieles/originales/gon.png gon

La de Silva es nueva entera: la de antes no tenía pintados los lados ni la espalda.
"""
import json
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE.parent)]

import numpy as np
from PIL import Image

from piel import SKIN, SKINS, Piel, aclara, azar, mezcla, mide, rgb, suave, tela, tono, tonos
from serie import BLANCO, CUERPO, NEGRO, pelo, vida

FRENTE = "north south east west"


def es(p, *colores):
    return p.c is not None and p.c[:3] in {rgb(c) for c in colores}


def gon(s):
    # La chaqueta tenía rayas muy marcadas: se acercan a un solo verde y los pliegues los pone la luz
    verdes = {rgb(c) for c in ("36851e", "265f1a", "4d9e2a", "63b143", "86d562", "6bc349")}
    s.paint("body *_arm", lambda p: mezcla(p.c[:3], "3f8f24", 0.5) if p.c and p.c[:3] in verdes else None, FRENTE)
    vida(s, CUERPO, 0.15, 3)
    s.paint("body", lambda p: "e0e6dc" if p.face == "north" and p.i == 3 and p.j in (1, 2) else None)  # la camiseta blanca, por la cremallera
    vida(s, "head hat", 0.06, 4)


def killua(s):
    vida(s, CUERPO, 0.07, 5)
    PELO = tonos("b9bdd0", "d6d9e4", "eceff4", "ffffff")
    s.paint("hat", lambda p: "" if p.face == "north" and (p.j > 3 or p.j == 3 and 1 < p.i < 6) else None)  # el flequillo le tapaba la cara
    s.paint("head hat", lambda p: pelo(PELO, 6, 0.64, liso=0.34)(p) if p.c and min(p.c[:3]) > 212 and abs(p.c[0] - p.c[2]) < 14 and p.c[0] <= p.c[2] else None)
    s.draw("head", "north", 1, 4, ["kk..kk", "wa..aw", "wb..bw"], {"k": "4a4c5c", "w": "ffffff", "a": "7fa6e0", "b": "3f63a6"})  # los ojos azules, más claros de ver


def kurapika(s):
    vida(s, CUERPO, 0.09, 7)
    s.paint("*_arm", lambda p: tela(tonos("c9c6b8", "ece8d0", "fffff0"), 8, 0.5, 0.74)(p) if es(p, "ffffe7", "f2f3f4", "e2e4e6", "d3d6dc") or p.c and min(p.c[:3]) > 205 and p.y > 14 else None, FRENTE)
    vida(s, "head hat", 0.05, 9)


def leorio(s):
    vida(s, CUERPO, 0.08, 11)
    vida(s, "head hat", 0.06, 12)


def netero(s):
    vida(s, "head", 0.05, 13)
    # Las arrugas de la frente y las orejas largas
    s.draw("head", "north", 2, 1, ["....", "aaaa"], {"a": "d2a587"})
    s.paint("head", lambda p: "ecc2a7" if p.face == "up" and p.c and p.c[2] > p.c[0] + 60 else None)  # dos píxeles azules sueltos en la coronilla
    for side in ("east", "west"):
        s.draw("head", side, 3, 3, ["aB", "ba", "ba", "bb"] if side == "east" else ["Ba", "ab", "ab", "bb"], {"a": "d09c7e", "b": "f4cbb0", "B": "fbdcc6"})
    vida(s, CUERPO, 0.05, 14)


def biscuit(s):
    AMARILLO = tonos("b88f10", "ddc11a", "f0e03c", "fff48c")
    # Las dos coletas van en volumen: se quita la que estaba pintada en la espalda y el lazo de la nuca
    s.paint("jacket", lambda p: "" if p.c and p.c[0] > 200 and p.c[2] < 90 else None)
    s.paint("hat", lambda p: "" if p.face == "south" and es(p, "d46e83", "cf5e75") else None)
    s.paint("head hat", lambda p: pelo(AMARILLO, 15, 0.56, liso=0.45)(p) if p.c and (p.c[2] < 90 and p.c[0] > 200 or es(p, "d46e83", "cf5e75") and p.face == "south") else None)
    vida(s, CUERPO, 0.07, 16)


def silva(s):
    PIEL = tonos("93694f", "c69a7a", "e6c4a4", "f7dfc6", n=6)
    PLATA = tonos("77769a", "a9a8c6", "d6d6e6", "f6f6ff", n=7)
    TUNICA = tonos("0f0f20", "1e1e36", "2f2f54", "474779", n=7)
    PANTALON = tonos("1a1a2a", "2d2d46", "414162", "5a5a80", n=7)
    FAJA = tonos("3a2c08", "6a5014", "a07c24", "d2ac44", n=6)
    BOTA = tonos("08080e", "16161f", "2a2a38", n=5)
    pelos, carne = pelo(PLATA, 21, 0.58, liso=0.55), lambda p: tono(PIEL, 0.62 + {"up": 0.1, "down": -0.25, "south": -0.04}.get(p.face, 0) + 0.3 * (suave(p.x / 2, p.y / 2.4, p.z / 2, 22) - 0.5))
    s.paint("head", pelos)
    s.paint("head", lambda p: carne(p) if p.face in ("east", "west") and p.z < -1 and 25 < p.y < 29 else PIEL[1] if p.face == "down" else None)
    for side, flip in (("east", False), ("west", True)):
        s.draw("head", side, 3 if side == "east" else 3, 3, ["Ba", "ba", "b."], {"a": PIEL[2], "b": PIEL[3], "B": PIEL[5]}, flip)
    s.draw("head", "north", 0, 0, ["HhWWWWhH", "HWhPPhWH", "hPPPPPPh", "HbbPPbbH", "HwaPPawH", "HpPQpPpH", "HpPPPPpH", "hpqkkqph"],
           {"H": PLATA[3], "h": PLATA[2], "W": PLATA[5], "P": PIEL[3], "p": PIEL[2], "q": PIEL[1], "Q": PIEL[5], "b": PLATA[1], "w": "f4f6ff", "a": "2f6fd0", "k": "a06a56"})
    # La segunda capa: el pelo que le sobresale, con las puntas a distinta altura, y dos mechones por delante
    s.paint("hat", lambda p: pelos(p) if p.face == "up" or p.face in ("south", "east", "west") and not (p.face != "south" and p.z < -2.5 and p.j > 2) and p.j < 7 + azar(23, p.face, p.i) * 2 else "")
    s.draw("hat", "north", 0, 0, ["HWHWWHWH", "WH.HH.HW", "H......W", "H......H", "W......H", "H.......", "h......."], {"H": PLATA[4], "W": PLATA[6], "h": PLATA[2]})
    # La túnica sin mangas, cruzada, con el pecho al aire
    ropa = tela(TUNICA, 24, 0.7, 0.5)
    s.paint("body", ropa)
    s.draw("body", "north", 0, 0, ["..tPPPt.", "...tPPt.", "...tPqt.", "....tt..", "....t...", "...t....", "..t.....", ".t......"], {"t": TUNICA[6], "P": PIEL[3], "q": PIEL[2]})
    s.paint("body", lambda p: FAJA[[4, 3, 1][p.j - 8]] if p.face in FRENTE.split() and 8 <= p.j <= 10 else None)
    s.paint("body", lambda p: FAJA[1] if p.face == "north" and p.j in (8, 9) and p.i == 5 else None)
    s.paint("jacket *_sleeve *_pants", "")
    s.paint("*_arm", carne)
    s.paint("*_arm", lambda p: ropa(p) if p.y > 21 or p.face == "up" else TUNICA[6] if p.y > 20 else PIEL[1] if p.face == "north" and p.j == 6 and 0 < p.i < 3 else None)  # el hombro, el ribete y el codo
    venda = tela(tonos("15151f", "2a2a3c", "45455e"), 25, 0.5, 0.5)
    s.paint("*_arm", lambda p: aclara(venda(p), 0.25 if p.j % 2 else -0.1) if 7 <= p.j <= 9 and p.face in FRENTE.split() else PIEL[1] if p.face == "down" else None)
    s.paint("*_leg", tela(PANTALON, 26, 0.8, 0.5))
    s.paint("*_leg", lambda p: BOTA[3 if p.j == 9 else 1 if p.j == 11 else 2] if p.face in FRENTE.split() and p.j >= 9 else BOTA[0] if p.face == "down" else None)
    vida(s, "body *_arm *_leg", 0.05, 27)


def ging(s):
    PELO = tonos("050508", "101018", "20202c", "34344a")
    s.paint("head", lambda p: pelo(PELO, 31, 0.5, liso=0.7)(p) if es(p, "000000") else None)
    s.draw("head", "north", 1, 7, ["aabbaa"], {"a": "c98f6c", "b": "d9a07c"})  # sin afeitar
    vida(s, CUERPO, 0.08, 32)
    vida(s, "hat", 0.1, 33)


def morel(s):
    PIEL = tonos("7a4f22", "b17d3e", "d8a662", "f0c88c", n=6)
    CANAS = tonos("7e7e88", "a8a8b0", "cfcfd6", "f2f2f6", n=7)
    ABRIGO = tonos("2c2c30", "47474c", "636369", "86868e", n=7)
    PANTALON = tonos("08080c", "14141a", "24242c", "383844", n=7)
    ROJO = tonos("5a0f14", "8f2020", "c03a34", n=5)
    carne = lambda p: tono(PIEL, 0.55 + {"up": 0.1, "down": -0.25}.get(p.face, 0) + 0.35 * (suave(p.x / 2, p.y / 2.4, p.z / 2, 41) - 0.5))
    abrigo = tela(ABRIGO, 42, 0.8, 0.5)
    s.paint("*", lambda p: pelo(CANAS, 43, 0.55, liso=0.55)(p) if es(p, "bfbfbf") else carne(p) if es(p, "ce9b55", "7f5428") and p.face != "down" else abrigo(p) if es(p, "595959", "534e4e") else tela(PANTALON, 44, 0.9, 0.5)(p) if es(p, "000000") and "leg" in p.name else ROJO[3 if p.i == 3 else 2] if es(p, "8f2020") else None)
    # Gafas con su brillo, la nariz y la boca seria
    s.draw("head", "north", 0, 2, ["........", "kkkkkkkk", ".kgkkgk.", "...NN...", "........", "..mmmm..", "..p..p.."], {"k": "0a0a0e", "g": "5a6a86", "N": PIEL[5], "m": "6a3a1c", "p": PIEL[1]})
    # Solapas, botones y el cinturón
    s.draw("body", "north", 0, 0, ["sS....Ss", ".sS..Ss.", ".sS..Ss.", "..s..s..", "........", ".....b..", "........", ".....b..", "........", ".....b..", "cccCCccc"], {"S": ABRIGO[6], "s": ABRIGO[1], "b": "1c1c20", "c": "241a10", "C": "d2a63c"})
    s.paint("body", lambda p: "241a10" if p.j == 10 and p.face in ("east", "south", "west") else None)
    s.paint("*_arm", lambda p: ABRIGO[1] if p.j == 6 and p.face in FRENTE.split() else None)  # el puño de la manga remangada
    bota = tonos("1c1208", "3a2812", "5e4420", n=5)
    s.paint("*_leg", lambda p: bota[3 if p.j == 10 else 1] if es(p, "32230f") else None)


def shizuku(s):
    vida(s, CUERPO, 0.08, 51, ("a27936",))
    PELO = tonos("0a1214", "131f22", "20322f", "35524e")
    s.paint("head hat", lambda p: pelo(PELO, 52, 0.45, liso=0.6)(p) if p.c and max(p.c[:3]) < 48 and p.face != "north" else None)


def kortopi(s):
    vida(s, CUERPO, 0.08, 61)


def pairo(s):
    vida(s, CUERPO, 0.08, 71)
    s.paint("*_arm", lambda p: tela(tonos("c8aa98", "ecd6c4", "fff2e2"), 72, 0.6, 0.55)(p) if p.y > 14 and p.c and min(p.c[:3]) > 150 and p.face in FRENTE.split() else None)


def machi(s):
    vida(s, CUERPO, 0.06, 81)


def kalluto(s):
    vida(s, CUERPO, 0.05, 82)


def melody(s):
    vida(s, CUERPO, 0.08, 83)
    vida(s, "head hat", 0.04, 84)


def nobunaga(s):
    vida(s, CUERPO, 0.08, 85)


def tirador_nen(s):
    vida(s, CUERPO, 0.08, 86)


def ancha(im):
    """Una skin de brazos finos, pasada a brazos de cuatro píxeles, que es como las usa el juego para los NPC: se repite la columna de en medio."""
    out = im.copy()
    for u, v in ((40, 16), (40, 32), (32, 48), (48, 48)):
        part = im[v:v + 16, u:u + 14].copy()
        out[v:v + 16, u:u + 16] = 0
        cols = lambda x: [x, x + 1, x + 1, x + 2]
        out[v:v + 4, u + 4:u + 8], out[v:v + 4, u + 8:u + 12] = part[:4][:, cols(4)], part[:4][:, cols(7)]
        out[v + 4:v + 16, u:u + 16] = part[4:][:, [0, 1, 2, 3, *cols(4), 7, 8, 9, 10, *cols(11)]]
    return out


def limpia(im):
    """Quita lo que haya pintado fuera de las partes de la skin: firmas, pruebas de color."""
    keep = np.zeros(im.shape[:2], bool)
    for u, v, w, h, d in SKIN.values():
        keep[v:v + d, u + d:u + d + 2 * w] = keep[v + d:v + d + h, u:u + 2 * (w + d)] = True
    im[~keep] = 0
    return im


FINAS = {"machi", "kalluto", "nobunaga", "tirador_nen"}  # las que vienen con brazos de tres píxeles y tienen que quedar de cuatro
TODOS = [gon, killua, kurapika, leorio, netero, biscuit, silva, ging, morel, shizuku, kortopi, pairo, machi, kalluto, melody, nobunaga, tirador_nen]

if __name__ == "__main__":
    out = HERE.parents[2] / "build/modelos"
    out.mkdir(parents=True, exist_ok=True)
    subprocess.run(["node", "lienzo.js", str(out)], cwd=HERE.parent, check=True)
    models = {ancho: json.loads((out / f"persona_{ancho}.json").read_text("utf8")) for ancho in (3, 4)}
    SKINS.mkdir(exist_ok=True)
    for f in TODOS:
        if len(sys.argv) > 1 and f.__name__ not in sys.argv[1:]:
            continue
        im = np.array(Image.open(HERE / "originales" / f"{f.__name__}.png").convert("RGBA"))
        if f.__name__ in FINAS:
            im = limpia(ancha(im))
        s = Piel(models[4 if f is silva else mide(im, "right_arm")[2]])
        s.art[:] = 0 if f is silva else im
        f(s)
        Image.fromarray(s.art).save(SKINS / f"{f.__name__}.png")
    print("retocadas:", *(sys.argv[1:] or [f.__name__ for f in TODOS]))
