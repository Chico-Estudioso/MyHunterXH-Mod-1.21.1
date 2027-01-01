import math

from piel import azar, liso, mezcla, tela, tonos
from ropa import CLARA, bota, brazo, cara, carne, cinturon, pano, torso
from serie import ORO, pelo

FUEGO = tonos("6a2208", "9c3c10", "cc5c1c", "ec8434", n=7)
VERDE = tonos("06301a", "0c4c26", "187036", "2c9a4c", n=7)
OSCURO = tonos("04180e", "0a2a1a", "123c26", "1c5234", n=7)


def trebol(x, y):
    """El trébol del pecho: cuatro hojas verdes y la de arriba negra, con sus nervios, y el rabo."""
    for a, negra in ((-90, True), (-162, False), (-18, False), (126, False), (54, False)):
        r = math.radians(a)
        u, v = x * math.cos(r) + y * math.sin(r), abs(-x * math.sin(r) + y * math.cos(r))
        if 0.6 < u < 7.4 + (1 if 0.9 < v < 2.9 else 0) and v < min(0.52 * u + 0.1, 3.4, (9.4 - u) * 1.5):
            nervio = v < 0.5 and u < 6.4
            return ("4a4a50" if nervio else "141416") if negra else "7cd46c" if nervio else "14702a" if v > min(0.52 * u + 0.1, 3.4) - 0.9 else "28a440"
    return "14702a" if 0 < y < 14 and abs(x - 1.1 * math.sin(y / 3.2)) < 0.6 else None


def nudo(p):
    """El bordado de los lados del pantalón: dos cordones que se cruzan."""
    i = (p.w - 1 - p.i if p.left else p.i) if p.face == "north" else 99
    k = 1.5 * math.sin(p.j * 0.75)
    return ORO[3 + (p.j % 2)] if i < 5 and (abs(i - 2 - k) < 0.6 or abs(i - 2 + k) < 0.6) else None


def pinta(s):
    piel = carne(CLARA, 0.6)
    s.paint("head", lambda p: piel(p) if p.face in ("north", "down") or p.face in ("east", "west") and p.z < 0.5 and p.y < 29 else FUEGO[2])
    s.paint("pelo_* *_pelo_* onda_* *_onda_* *_barba perilla", pelo(FUEGO, 5, 0.58, liso=0.6))

    k = {"k": "7c3010", "w": "ffffff", "g": "28a440", "G": "0c5420", "a": CLARA[3], "p": "c87c50", "m": "8a4428", "f": FUEGO[3], "F": FUEGO[2], "l": "3a1c0c"}
    cara(s, [".kkkk......kkkk.",
             "..kkkkk..kkkkk..",
             "....kkk..kkk....",
             "..lllll..lllll..",
             "..wwgGw..wGgww..",
             "..wwgGw..wGgww..",
             ".p..p.....p..p..",
             "..p.p..aa.p.p...",
             "fF............Ff",
             "ffF..m....m..Fff",
             "fFff..mmmm..ffFf",
             "ffFfffFffFfffFff"], k, 4)
    torso(s, CLARA, 0.7)
    s.paint("body", lambda p: trebol(p.i - 9.5, p.j - 9) if p.face == "north" else "d89468" if p.face not in ("up", "down") and azar(8, p.face, p.i, p.j) > 0.975 else None)
    brazo(s, "*_arm", CLARA, 1.1)
    s.paint("*_arm", lambda p: "d08a5c" if p.y > 19 and azar(9, p.name, p.face, p.i, p.j) > 0.94 else None)
    s.paint("*_arm", lambda p: VERDE[1] if p.y < 15 else None)
    s.paint("*_guante *_guante_puno *_pulgar", liso(VERDE, 0.55, 0.2))
    s.paint("*_guante", lambda p: VERDE[1] if p.face == "north" and p.j > p.h - 4 and p.i % 3 == 2 else None)
    cinturon(s, tonos("04120a", "0a2214", "143420", n=6), ORO)
    s.paint("*_leg", pano(OSCURO, 31, 0.5, 0.5, 0.1))
    s.paint("*_leg", nudo)
    s.paint("*_bajo", liso(VERDE, 0.5))
    bota(s, VERDE, tonos("04180e", "0a2a1a", "143c26", n=6))
    s.paint("*_punta *_punta_alta *_punta_fin", liso(VERDE, 0.6, 0.12))
    s.paint("*_punta_fin", ORO[4])
    s.paint("*_oreja *_oreja_punta", piel)
    s.paint("*_oreja", lambda p: CLARA[1] if p.face == "north" and 0 < p.i < p.w - 1 and p.j == 1 else None)
    s.paint("*_hebilla", liso(ORO, 0.66))
    s.paint("*_hebilla", lambda p: VERDE[1] if p.face == "up" and 1 < p.i < p.w - 2 and 0 < p.j < p.h - 1 else None)


def carita(s):
    s.draw("head", "north", 0, 2, [".f..f...", ".kk..kk.", ".wg..gw.", "p..aa..p", "f.m..m.f", "fffmmfff"], {"f": FUEGO[4], "k": "7c3010", "w": "ffffff", "g": "1c8a34", "a": CLARA[3], "p": "d89468", "m": "8a4428"})
