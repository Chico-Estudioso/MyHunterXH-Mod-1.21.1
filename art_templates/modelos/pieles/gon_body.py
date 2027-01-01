from piel import liso, tela, tonos
from serie import BLANCO, CAÑA, METAL, pelo

PELO = tonos("080d08", "141d14", "24332a", "3d5646")
VERDE = tonos("1c4714", "2f781c", "4a9c2a", "72bf4e")
NARANJA = tonos("7c2a0e", "b24118", "d9602c", n=5)


def pinta(s):
    s.base("gon", {"leg": [4, 7, 8]})
    s.paint("*pelo_*", pelo(PELO, 2, 0.5, 0.25))
    s.paint("cuello", liso(NARANJA, 0.55))
    s.paint("*_puno", liso(NARANJA, 0.55))
    s.paint("*_puno", lambda p: VERDE[1] if p.j == 1 and p.face not in ("up", "down") else None)
    s.paint("*_bota", tela(VERDE, 4, 0.5, 0.5))
    s.paint("*_bota", lambda p: "243424" if p.j == p.h - 1 and p.face not in ("up", "down") else "c8f0b0" if p.face == "north" and 0 < p.i < 3 and p.j == 0 else None)
    s.paint("cana_*", liso(CAÑA, 0.5))
    s.paint("cana_mango", lambda p: "3c2412" if p.j % 2 else "6a4020")
    s.paint("cana_correa", liso(tonos("3a200e", "5c3418", "7c4a24"), 0.5))
    s.paint("cana_bola", liso(tonos("5a1210", "b02a20", "e86048"), 0.55))
    s.paint("cana_carrete", liso(METAL, 0.5))
    s.paint("cana_vara", lambda p: "4a2c10" if p.j % 4 == 3 else None)
    s.paint("cana_flotador", lambda p: "d8392c" if p.y > 29 else BLANCO[4])
