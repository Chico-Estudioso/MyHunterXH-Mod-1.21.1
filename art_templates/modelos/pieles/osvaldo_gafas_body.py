import osvaldo_hoy_body
from osvaldo_hoy_body import CANAS
from piel import liso
from ropa import OSCURA, cara, carne
from serie import ORO


def pinta(s):
    s.como("osvaldo_hoy_body")
    piel = carne(OSCURA, 0.6)
    s.paint("head", lambda p: piel(p) if p.face == "north" and 26.4 < p.y < 30 else None)
    # Detrás del cristal se le ven enormes
    k = {"l": CANAS[4], "w": "fffaf0", "y": "f0a418", "Y": "8c4408", "b": "2c1008", "a": OSCURA[2]}
    cara(s, [".lllll....lllll.",
             ".wwwww....wwwww.",
             ".wyYyw....wyYyw.",
             ".wYbYw....wYbYw.",
             ".wyYyw....wyYyw."], k, 4)
    s.paint("*gafa_*", liso(ORO, 0.66))
    s.paint("*_cristal", lambda p: ("e8fbff" if p.i - p.j in (3, 4) and p.face == "north" and p.j < 3 else "") )


def carita(s):
    osvaldo_hoy_body.carita(s)
    s.draw("head", "north", 0, 3, ["gggggggg", "wYggggYw", "ggg..ggg"], {"g": ORO[3], "w": "fffaf0", "Y": "a04c08"})
