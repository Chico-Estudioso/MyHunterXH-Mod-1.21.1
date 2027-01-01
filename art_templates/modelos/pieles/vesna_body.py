import math

from piel import LIGHT, azar, liso, luz, tela, tono, tonos
from ropa import CLARA, bota, brazo, cara, carne
from serie import NEGRO, pelo

ROJO = tonos("5c060a", "9c0e12", "d41c1c", "f44438", n=7)
AVISPA = tonos("9c6400", "d89400", "f8c010", "ffe060", n=7)
LATEX = tonos("08080c", "141418", "222228", "3a3a44", n=7)
SOMBRA = tonos("060608", "0c0c10", "16161a", "24242a", n=7)


def avispa(p):
    """Las franjas en uve, que siguen del pecho a los pies."""
    f = (p.y - 0.75 * math.floor(abs(p.x) * 2) / 2 + 1.3) % 5.2
    oro = f < 2.3
    brillo = 0.18 if azar(6, p.face, p.i // 2, p.j // 3) > 0.9 else 0
    return tono(AVISPA if oro else LATEX, 0.64 + LIGHT[p.face] + brillo + 0.1 * (azar(7, p.face, p.i // 2, p.j // 2) - 0.5) - (0.14 if f % 2.3 < 0.5 and oro else 0))


def pinta(s):
    piel, negra = carne(CLARA, 0.6), carne(SOMBRA, 0.55)
    dos = lambda p: piel(p) if p.x > 0 else negra(p)
    s.paint("head *_oreja", dos)
    # Rapado al uno: solo se nota por los lados y por la nuca
    corto = pelo(tonos("2c1c14", "46301f", "5c4230", n=7), 5, 0.5, liso=0.8)
    s.paint("pelo_nuca *_pelo_lado", lambda p: corto(p) if p.x > 0 else negra(p))
    s.paint("*_ceja", lambda p: "1c120c" if p.x > 0 else "2e2e36")
    rojo, claro = luz("ff2018"), luz("ff8a70")
    k = {"w": "fbfbff", "b": "5a3018", "B": "2c160a", "r": rojo, "R": claro, "a": CLARA[3], "n": SOMBRA[5], "t": "ffffff", "T": "d4d8e0", "m": "5a1c1c", "l": "2a1810", "N": "26262c"}
    cara(s, [".lllll....NNNNN.",
             "..lwbb....rrRl..",
             "..wwbB....rRRr..",
             "...wbb....rrr...",
             ".......an.......",
             "..m....an....m..",
             "..mmmmmmmmmmmm..",
             "..mtTttTTttTtm..",
             "...mtttttttTm...",
             "....mmmmmmmm...."], k, 5)
    s.paint("dientes", lambda p: ("d4d8e0" if p.i % 2 and p.j else "ffffff") if p.face == "north" else "c8ccd4")
    s.paint("body pecho espalda cuello *_leg *_muslo *_gemelo", avispa)
    s.paint("cuello", lambda p: LATEX[3] if abs(p.x) > 0.6 or p.face != "north" else AVISPA[4])
    s.paint("cuello", lambda p: AVISPA[4] if p.j == 0 and p.face not in ("up", "down") else None)
    brazo(s, "*_arm *_hombro *_antebrazo *_nudillos", ROJO, 1.4)
    s.paint("*_hombro *_antebrazo", lambda p: ROJO[2] if p.face in ("north", "south") and p.i == p.w // 2 and p.j > 2 else ROJO[5] if p.face in ("north", "south") and p.i == p.w // 2 - 2 and 1 < p.j < 6 else None)
    s.paint("*_nudillos", lambda p: ROJO[1] if p.face == "north" and p.i % 3 == 2 or p.face == "north" and p.j == p.h - 1 else None)
    bota(s, LATEX, NEGRO, vuelta=AVISPA)
    s.paint("*_empeine", lambda p: AVISPA[4 if p.face == "up" else 3] if (p.face == "up" and 0.3 < p.i / p.w < 0.7) or p.face == "north" and 0.3 < p.i / p.w < 0.7 and p.j == 0 else None)
    s.paint("*_suela", lambda p: AVISPA[3] if p.face not in ("up", "down") and p.j == 0 else None)


def carita(s):
    s.draw("head", "north", 0, 3, ["ll....NN", "wb....rR", "wb.an.rr", "m......m", "mtttttTm"], {"w": "fbfbff", "b": "4a2814", "r": "ff2018", "R": "ff8a70", "a": CLARA[3], "n": SOMBRA[5], "t": "ffffff", "T": "d4d8e0", "m": "5a1c1c", "l": "2a1810", "N": "2e2e36"})
