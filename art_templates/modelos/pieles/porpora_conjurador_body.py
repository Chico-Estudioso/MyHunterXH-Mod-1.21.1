from guardianes import MARMOL, NEGRO, ORO, PIEDRA, viste
from piel import borde, liso, luz


def pinta(s):
    g = viste(s, "3fe07a", ("0c2a22", "174a38", "2a7454", "62ac80"))
    g.mascara(["gggggggggggggggg", "gwwwwwwwwwwwwwwg", "gwwwwwwwwwwwwwwg", "gwwwwwwwwwwwwwwg", "gwkkkkwwwwkkkkwg", "gkAAAAkwwkAAAAkg", "gwkkkkwwwwkkkkwg", "gwwwwwwsswwwwwwg", "gmwwwwwsswwwwwmg", "gmwwwwwwwwwwwwmg", "gsmwwwkkkkwwwmsg", ".gsmwwwwwwwwmsg.", "..gsmmgggg.msg..", "...gggggggggg..."])
    s.paint("diadema", liso(ORO, 0.55))
    s.paint("diadema", lambda p: g.luz if p.i % 5 == 2 and p.j in (1, 2) else None, "north south east west")
    s.paint("tercer_ojo", liso(ORO, 0.5))
    s.draw("tercer_ojo", "north", 0, 0, ["..gg..", ".gAAg.", "gAaaAg", "gakkaA", "gakkaA", "gAaaAg", ".gAAg.", "..gg.."], {"g": ORO[1], "A": g.luz, "a": g.claro, "k": NEGRO[0]})
    s.paint("soporte", liso(ORO, 0.4))
    s.paint("aro_centro", liso(ORO, 0.55))
    s.paint("aro_centro", lambda p: g.claro if borde(p) > 1 else g.luz if borde(p) > 0 else None, "north south")
    s.paint("losa_0", lambda p: g.claro if p.j == 0 else g.luz if p.j == 3 or p.i % 4 == 0 else luz("1f9a55"))  # conjuradas: luz maciza
    s.paint("radio_0", luz("2bbd66"))
    s.paint("llave_0", liso(ORO, 0.6))
    s.paint("llave_0", lambda p: g.claro if 0 < p.i < 3 and 1 < p.j < 4 else None, "north south")
    s.paint("*_manga", g.ropa)
    s.paint("*_manga", lambda p: NEGRO[1] if p.face == "down" and borde(p) > 0 else ORO[3] if p.face not in ("up", "down") and p.j == p.h - 1 else g.luz if p.face not in ("up", "down") and p.j == p.h - 3 and p.i % 3 == 0 else None)
    g.filo("estola_*", liso(MARMOL, 0.6), abajo=False)
    s.paint("estola_*", lambda p: g.luz if p.i in (4, 5) and p.j % 4 in (1, 2) else None, "north")
    s.paint("estola_2", lambda p: ORO[3] if p.j == p.h - 1 else None, "north")
    g.filo("cola_*", abajo=False)
    s.paint("*_arm", lambda p: g.claro if p.j == 23 else g.luz if p.j == 22 and p.i % 2 else None, "north south east west")
