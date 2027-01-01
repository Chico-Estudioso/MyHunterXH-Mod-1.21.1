from guardianes import MARMOL, NEGRO, ORO, PIEDRA, viste
from piel import borde, liso


def pinta(s):
    g = viste(s, "ffb52e", ("3a1420", "6b2432", "a03a40", "cf6a58"))
    g.mascara(["gggggggggggggggg", "gssssssssssssssg", "gwwwwwwsswwwwwwg", "gkkkkkkwwkkkkkkg", "gkAAaAkwwkAaAAkg", "gkkkkkkwwkkkkkkg", "gsssswkwwkwssssg", "gwwwwmkwwkmwwwwg", "gwwwwmkwwkmwwwwg", "g.wwwmkkkkmwww.g", "g..wwwwwwwwww..g", "go..k.k.k.k...og", ".go.k.k.k.k..og.", "..gggggggggggg.."])

    def placa(p):  # placas de piedra con el canto de oro
        if p.face in ("up", "down"):
            return ORO[4] if borde(p) < 1 else g.piedra(p)
        if p.j == 0 or p.j >= p.h - 1:
            return ORO[4 if p.j == 0 else 2]
        if p.i in (0, p.w - 1):
            return ORO[2]
        return PIEDRA[1] if p.j == p.h - 2 or p.i in (1, p.w - 2) else g.piedra(p)
    s.paint("yelmo nuca peto *_hombrera *_rodillera", placa)
    s.paint("*_punta", liso(ORO, 0.6))
    s.paint("yelmo", lambda p: g.luz if p.j == 5 and p.i % 4 in (1, 2) else None, "north east west south")
    s.paint("cresta", lambda p: g.paño[1 + (p.i // 2) % 2 * 2 + (p.j < 3)] if p.face in ("east", "west") else g.paño[5 if p.face == "up" else 3])
    s.paint("cresta", lambda p: ORO[3] if p.j >= 6 else None, "north south east west")
    # El sol del pecho
    s.draw("peto", "north", 4, 2, ["..A..AA..A..", "...A.AA.A...", "A..gggggg..A", ".Agaaaaaag.A"[:12], "..gaawwaag..", "AAgaawwaagAA", "AAgaawwaagAA", "..gaawwaag..", ".Agaaaaaag.A"[:12], "A..gggggg..A", "...A.AA.A...", "..A..AA..A.."], {"A": ORO[3], "g": ORO[2], "a": g.luz, "w": g.claro})
    s.paint("*_manaza", g.talla)
    s.paint("*_manaza", lambda p: PIEDRA[0] if p.face == "north" and p.i % 3 == 2 and p.j > 2 else ORO[3] if p.j == 0 and p.face not in ("up", "down") else None)
    s.paint("*_manaza", lambda p: g.luz if (p.i // 2 + p.j // 2) % 3 == 0 and borde(p) > 1 else None, "down")

    def escudo(p):  # un círculo con sus anillos; las esquinas, fuera
        dy, dz = (p.y - 15) / 6, p.z / 5
        r = (abs(dy) ** 2.6 + abs(dz) ** 2.6) ** (1 / 2.6)
        if p.face in ("east", "west"):
            if r > 1.02:
                return ""
            if r > 0.86:
                return ORO[3]
            if 0.55 < r < 0.64:
                return g.luz if p.face == "west" else ORO[1]
            return PIEDRA[1] if 0.8 < r else MARMOL[3] if r > 0.64 and p.face == "west" and abs(abs(dy) - abs(dz)) < 0.12 else g.piedra(p)
        return "" if abs(dy) > 0.62 and p.face in ("north", "south") or abs(dz) > 0.62 and p.face in ("up", "down") else ORO[2]
    s.paint("escudo", escudo)
    s.paint("umbo", liso(ORO, 0.6))
    s.paint("umbo", lambda p: g.claro if 2 < p.i < 5 and 2 < p.j < 5 else g.luz if 1 < p.i < 6 and 1 < p.j < 6 else None, "west")
    g.filo("faldon_*")
