from hugo_body import ROJO
from piel import liso, tela, tonos
from ropa import CLARA, cara, carne
from serie import ribete

COBRE = tonos("481a0c", "7e3012", "b05224", "dc8444", n=7)


def pinta(s):
    s.como("hugo_body", TRIGO=COBRE, capa=lambda *o, **k: None)
    piel = carne(CLARA, 0.54)
    s.paint("head", lambda p: piel(p) if p.face == "north" else None)
    # Mira a un lado: ha oído algo
    k = {"k": COBRE[1], "l": "3a1408", "w": "fbfbff", "b": "7a4a24", "B": "3c2010", "a": CLARA[2], "m": "8a4a34", "p": CLARA[2]}
    cara(s, ["..lll......lll..",
             "..wwbB.....wwbB.",
             "..wwbb.....wwbb.",
             "..wwBb.....wwBb.",
             "................",
             ".p.p...aa...p.p.",
             "..p..........p..",
             "................",
             "......mmmmm....."], k, 6)
    s.paint("*_ceja", liso(COBRE, 0.25))
    trapo = tela(ROJO, 43, 0.8, 0.56, 0.2, 0.08, 1.6, 7)
    s.paint("bufanda bufanda_*", trapo)
    s.paint("bufanda bufanda_vuelta", lambda p: ROJO[1] if p.face not in ("up", "down") and p.j >= p.h - 1 else None)
    for n in ("bufanda_cabo_3", "bufanda_cola_2"):
        s.paint(n, ribete(trapo, ROJO[1], abajo=3))
        s.paint(n, lambda p: "" if p.face not in ("up", "down") and p.j >= p.h - 2 and p.i % 2 else None)


def carita(s):
    s.draw("head", "north", 0, 3, ["kk....kk", "wB....wB", "wb.aa.wb", "........", "...mm..."], {"k": COBRE[1], "w": "fbfbff", "b": "7a4a24", "B": "3c2010", "a": CLARA[2], "m": "8a4a34"})
