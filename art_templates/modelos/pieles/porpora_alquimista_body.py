from guardianes import MARMOL, NEGRO, ORO, PIEDRA, viste
from piel import borde, liso, luz, tela, tonos


def pinta(s):
    g = viste(s, "3aa6ff", ("101c3a", "1f3a6b", "33629c", "6ba0d0"))
    g.mascara(["gggggggggggggggg", "gwwwwwwwwwwwwwwg", "gwssswwwwwwssswg", "gwwwwwwwwwwwwwwg", "gwwwwwwwwwwwwwwg", "gwwwwwwwwwwwwwwg", "gwwwwwwwwwwwwwwg", "gmwwwwwggwwwwwmg", "gmmwwwgoogwwwmmg", "gmmwwwgoogwwwmmg", "gsmmwwggggwwmmsg", ".gsmmwwwwwwmmsg.", "..gssmmmmmmssg..", "...gggggggggg..."])
    # Las lentes, redondas y encendidas
    s.paint("*_lente", liso(ORO, 0.5))
    s.draw("right_lente", "north", 0, 0, [".gggg.", "gAaaAg", "gawaAg", "gaaAAg", "gAAAAg", ".gggg."], {"g": ORO[2], "A": g.luz, "a": g.claro, "w": luz("ffffff")})
    s.draw("left_lente", "north", 0, 0, [".gggg.", "gAaaAg", "gawaAg", "gaaAAg", "gAAAAg", ".gggg."], {"g": ORO[2], "A": g.luz, "a": g.claro, "w": luz("ffffff")})
    s.paint("boquilla", liso(ORO, 0.5))
    s.paint("boquilla", lambda p: NEGRO[0] if p.i % 2 and 0 < p.j < 3 else None, "north")

    def vidrio(p):  # el alambique: cristal con el líquido a media altura y burbujas
        if p.face in ("up", "down"):
            return ORO[2 if p.face == "up" else 0]
        if p.j in (0, p.h - 1) or p.j in (1, p.h - 2) and p.i in (0, p.w - 1) or p.i in (0, p.w - 1):
            return ORO[3 if p.j == 0 else 1 if p.j else 2]
        if p.j < 5:
            return (150, 190, 214) if p.i in (2, 3) else (84, 112, 146)
        if p.j == 5:
            return g.claro
        return g.claro if (p.i * 7 + p.j * 5) % 23 == 0 or p.i == 2 and p.j < 11 else g.luz if p.j < 12 else luz("1f6fd0")
    s.paint("alambique", vidrio)
    s.paint("tapa chimenea pico", liso(ORO, 0.5))
    s.paint("chimenea", lambda p: g.luz if p.j in (5, 6, 11, 12) and p.i in (1, 2) else None, "north south east west")
    s.paint("gota", lambda p: g.claro if p.j < 2 else g.luz)
    s.paint("*_frasco", lambda p: ORO[2] if p.j < 2 or p.face in ("up", "down") else g.claro if p.j == 3 or p.i == 0 else luz("2a86e8"))
    s.paint("*_manga", g.ropa)
    s.paint("*_manga", lambda p: NEGRO[1] if p.face == "down" and borde(p) > 0 else ORO[3] if p.face not in ("up", "down") and p.j == p.h - 1 else None)
    cuero = tela(tonos("2a1a12", "4a3020", "6e4a30", "94683f", n=6), 5, 0.5)
    g.filo("delantal_*", cuero, lados=True, abajo=False)
    s.paint("delantal_3", lambda p: g.luz if (p.i * 3 + p.j * 5) % 11 == 0 and p.j > 1 else None, "north")  # le ha salpicado
    g.filo("cola_*", abajo=False)
    s.paint("cola_2", lambda p: ORO[2] if p.j == p.h - 1 else None, "north south")
    # La mano derecha, teñida de lo que lleva entre manos
    s.paint("right_arm", lambda p: g.claro if p.j == 23 else g.luz if p.j > 20 and (p.i + p.j) % 3 else None, "north south east west")
    s.paint("right_arm", g.luz, "down")
