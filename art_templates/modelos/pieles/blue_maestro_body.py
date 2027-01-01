from piel import LIGHT, azar, liso, mezcla, suave, tela, tono, tonos
from ropa import VENDA, brazo, cara, carne
from serie import ORO, pelo

PIEL = tonos("b08a74", "d6b098", "eecdb4", "f8e2d0", n=7)
GRIS = tonos("5e5a66", "848090", "aaa6b2", "ccc8d2", n=7)
AZUL = tonos("0c1c5c", "16309a", "2448c8", "3c68e4", n=7)
CIELO = tonos("5e84c8", "88acdf", "b0ccf0", "e0ecfc", n=7)
BEIS = tonos("a89878", "cabc9c", "e6dcc4", n=5)
RAMA = ["...b....", "..b.b...", "b..b..b.", ".b.b.b..", "..bbb...", "b..b..b.", ".b.b.b..", "...b....", "..bb....", ".b..b..."]
FLOR = ["..bb..", ".bccb.", "bcyycb", "bcyycb", ".bccb.", "..bb.."]


def venda(p):
    """Vendas: tiras en diagonal, cada una con su canto en sombra."""
    k = (p.j + p.i // 3) % 4
    return VENDA[1] if k == 3 else VENDA[4 if k == 0 else 3] if p.face not in ("up", "down") else VENDA[2]


def volante(rampa, borde, ancho=3):
    """Tela fruncida: los pliegues, a rayas, y el borde de abajo a ondas."""
    def f(p):
        if p.face in ("up", "down"):
            return rampa[2]
        if p.j == p.h - 1 and p.i % ancho == ancho - 1:
            return ""
        return borde[3] if p.j >= p.h - 2 else rampa[(2, 4, 5)[p.i % 3]]
    return f


def pinta(s):
    piel = carne(PIEL, 0.6)
    s.paint("head", lambda p: piel(p) if p.face in ("north", "down") or p.face in ("east", "west") and p.y < 29 and p.z < 1 else GRIS[2])
    canas = pelo(GRIS, 5, 0.58, liso=0.4)
    # Cada bucle, con su onda
    s.paint("pelo_* *_pelo_* peluca_* *bucle_* *_tirabuzon_*", lambda p: GRIS[1] if p.face not in ("up", "down") and (p.j + (p.i % 6 in (2, 3))) % 5 == 4 and "pelo_frente" not in p.name else canas(p))
    k = {"g": GRIS[2], "l": "3a3440", "w": "f2f4fa", "b": "3c6cc8", "B": "1c3c84", "v": "b07a88", "V": "c89a9c", "a": PIEL[2], "m": "8c4c4a", "r": PIEL[1]}
    cara(s, ["................",
             "......rr.rr.....",
             "...ggg....ggg...",
             "..gg........gg..",
             "................",
             ".lllll....lllll.",
             "..wbBw....wBbw..",
             "..vbBv....vBbv..",
             "..VvvV.aa.VvvV..",
             "...VV..aa..VV...",
             "................",
             "......mmmm......",
             ".....m....m....."], k, 3)
    vestido = tela(AZUL, 21, 0.4, 0.55)

    def bordado(p):
        """Ramas beis, repartidas sin que se noten las filas."""
        c = vestido(p)
        if p.face in ("up", "down"):
            return c
        x, y = p.i + 5 * (p.j // 12 % 2), p.j
        r = RAMA[y % 12][x % 11] if y % 12 < 10 and x % 11 < 8 else "."
        return BEIS[2 + (p.i + p.j) % 2] if r == "b" else c
    s.paint("body *_arm *_hombro", bordado)
    s.paint("body", lambda p: piel(p) if p.y > 22 else None)
    brazo(s, "*_arm", PIEL)
    s.paint("*_arm", lambda p: bordado(p) if p.y > 18 else None)
    s.paint("venda_* *_venda *_tira_*", venda)
    s.paint("encaje", lambda p: BEIS[4 if (p.i + p.j) % 3 else 2] if p.face not in ("up", "down") and p.j < 3 else "" if p.face in ("up", "down") or p.i % 2 else BEIS[3])
    s.paint("*_volante", volante(AZUL, CIELO))
    s.paint("*_volante_bajo", volante(BEIS + BEIS, BEIS))
    s.paint("campana_*", bordado)
    # Los recogidos del vestido: una onda en sombra en cada escalón, y el ribete de abajo
    s.paint("campana_[1-4]", lambda p: AZUL[1] if p.face not in ("up", "down") and p.j >= p.h - 1 - (p.i % 12 in (4, 5, 6, 7)) else AZUL[5] if p.face not in ("up", "down") and p.j == p.h - 3 - (p.i % 12 in (4, 5, 6, 7)) else None)
    s.paint("campana_5", lambda p: BEIS[3 + (p.i % 2)] if p.face not in ("up", "down") and p.j >= p.h - 2 else None)
    s.paint("campana_*", lambda p: BEIS[2 + (p.i // 2 + p.j // 2) % 2] if p.face == "north" and 0 <= abs(p.x) - (3.5 + (int(p.name[-1]) - 1) * 0.5) < 1 else None)
    s.paint("enagua_*", volante(CIELO, CIELO))
    s.paint("enagua_*", lambda p: CIELO[6] if p.face == "north" and p.j in (p.h - 3, p.h - 4) and p.i % 6 in ((2, 3) if p.j == p.h - 3 else (1, 4)) else None)
    lazo = liso(AZUL, 0.72)
    s.paint("lazo_* *_lazo_falda_*", lazo)
    s.paint("lazo_a lazo_b", lambda p: AZUL[2] if p.face == "north" and p.j in (3, 4) and p.i % 3 else None)
    s.paint("flor_*", "")
    for n in ("flor_a", "flor_b"):
        s.draw(n, "north", 0, 0, FLOR, {"b": "5a8ce0", "c": "8cb4f4", "y": ORO[4]})
    s.paint("perlas", "")
    s.draw("perlas", "north", 0, 1, ["p............p", "qp..........pq", ".qp........pq.", "..qpp....ppq..", "...qqpppppq..."], {"p": "fdf8ec", "q": "cfc4ac"})
    s.paint("*_pendiente_1", ORO[3])
    s.paint("*_pendiente_punta", liso(tonos("cfc4ac", "fdf8ec", n=4), 0.7))
    s.paint("*_leg", lambda p: CIELO[3 + p.i % 3] if p.face == "north" and abs(p.x) < 2 else BEIS[3] if p.y < 1 or p.face == "north" and abs(p.x) < 2.6 else bordado(p))  # solo se ve en la skin de siempre


def carita(s):
    s.draw("head", "north", 0, 2, ["gg.aa.gg", "gg....gg", "gll..llg", "gwb..bwg", ".vv..vv.", "...mm..."], {"g": GRIS[4], "l": "3a3440", "w": "f2f4fa", "b": "3c6cc8", "v": "b88a94", "a": PIEL[2], "m": "8c4c4a"})
