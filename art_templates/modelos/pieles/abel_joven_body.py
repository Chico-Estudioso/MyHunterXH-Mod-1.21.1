import ropa
from piel import LIGHT, liso, tono
from ropa import MORENA, cara
from serie import CUERO, pelo
from abel_body import NOCHE


def pinta(s):
    # De todos los dados, los dos del pecho y el primero del brazo grande
    s.como("abel_body", dados=lambda s_, pieza, cara_, sitios, *c: ropa.dados(s_, pieza, cara_, sitios, *c) if pieza == "pecho" or (pieza, cara_) == ("bruto_ante", "north") else None)
    s.paint("mechon_*", pelo(NOCHE, 5, 0.55, liso=0.5))
    piel = ropa.carne(MORENA, 0.6)
    s.paint("head", lambda p: piel(p) if p.face == "north" else None)
    k = {"w": "fbfbff", "g": "2ec040", "G": "0c5c1c", "l": "1c100a", "a": MORENA[2], "t": "ffffff", "m": "7a3424", "r": "e0906c"}
    cara(s, ["..lll......lll..",
             "..wgG......Ggw..",
             "..wgg......ggw..",
             "..wGg......gGw..",
             "................",
             ".rr....aa....rr.",
             "...m........m...",
             "...mttttttttm...",
             "....mmmmmmmm...."], k, 6)
    # El guante: la mano gris entera y un puño vuelto
    s.paint("right_palma right_dedo_* right_pulgar", liso(CUERO, 0.5, 0.15))
    s.paint("right_dedo_* right_palma", lambda p: CUERO[1] if p.face == "north" and p.j == 0 else None)
    s.paint("right_guante", liso(CUERO, 0.62, 0.1))
    s.paint("right_guante", lambda p: CUERO[1] if p.face not in ("up", "down") and p.j in (1, p.h - 1) else None)
    s.paint("right_arm", lambda p: tono(CUERO, 0.4 + LIGHT[p.face]) if p.y < 13 else None)


def carita(s):
    s.draw("head", "north", 0, 3, ["ll....ll", "wg....gw", "wG.aa.Gw", ".m....m.", ".mttttm."], {"w": "fbfbff", "g": "2ec040", "G": "0c5c1c", "l": "16161c", "a": MORENA[2], "t": "ffffff", "m": "7a3424"})
