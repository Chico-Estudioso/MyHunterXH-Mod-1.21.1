from piel import LIGHT, liso, luz, tonos
from ropa import CLARA, cara, carne
from serie import CUERO, NEGRO, ORO, pelo
from vesna_body import SOMBRA

ROJIZO = tonos("5a1608", "9c340e", "d65c1e", "f8924a", n=7)
CUERVO = tonos("08080c", "16161c", "26262e", "3c3c46", n=7)


def pinta(s):
    s.como("vesna_body")
    # La mitad del pelo, roja; la otra, negra, como su cara
    claro, oscuro = pelo(ROJIZO, 5, 0.56, liso=0.5), pelo(CUERVO, 5, 0.5, liso=0.5)
    s.paint("head", lambda p: (ROJIZO[2] if p.x > 0 else CUERVO[2]) if p.face in ("up", "south") or p.y > 29 and p.face != "down" or p.face in ("east", "west") and p.z > 0.5 else None)
    piel, negra = carne(CLARA, 0.6), carne(SOMBRA, 0.55)
    s.paint("head", lambda p: (piel if p.x > 0 else negra)(p) if p.face == "north" else None)
    s.paint("pelo_* *_pelo_* onda_*", lambda p: claro(p) if p.x > 0 else oscuro(p))
    s.paint("trenza_*", lambda p: ROJIZO[max(0, min(6, round(3.4 + 8 * LIGHT[p.face] + (-2.4 if (p.j + abs(2 * p.i - p.w + 1) // 2) % 4 == 0 else 0.7))))])
    s.paint("trenza_4", lambda p: CUERO[1 + p.j] if p.face not in ("up", "down") and p.j < 2 else "" if p.face in ("north", "south") and p.j == p.h - 1 and p.i % 2 else None)
    s.paint("*_ceja", lambda p: ROJIZO[1] if p.x > 0 else "34343c")
    k = {"w": "fbfbff", "b": "5a3018", "B": "2c160a", "r": luz("ff2018"), "R": luz("ff8a70"), "a": CLARA[3], "n": SOMBRA[5], "t": "ffffff", "m": "7c3428", "M": "40404a", "l": "2a1810", "N": "26262c", "p": CLARA[2]}
    cara(s, ["..lll......NNN..",
             "..wbw......rRr..",
             "..wBb......rrR..",
             "..wbb......rrr..",
             ".p..............",
             "..p....an.......",
             ".p.p...an.......",
             "...........M....",
             "....mmmmMMMM....",
             ".....ttt........"], k, 6)
    s.paint("cinturon", liso(CUERO, 0.5))
    s.paint("moneda", liso(ORO, 0.66))
    s.draw("moneda", "north", 0, 0, ["-yyyy-", "yoooOy", "yoYyOy", "yoyyOy", "yOOOOy", "-yyyy-"], {"-": "", "y": ORO[4], "Y": ORO[5], "o": ORO[2], "O": ORO[3]})


def carita(s):
    s.draw("head", "north", 0, 3, ["ll....NN", "wb....rR", "wb.an.rr", "........", "..mttM.."], {"w": "fbfbff", "b": "4a2814", "r": "ff2018", "R": "ff8a70", "a": CLARA[3], "n": SOMBRA[5], "t": "ffffff", "m": "7c3428", "M": "40404a", "l": ROJIZO[1], "N": "2e2e36"})
