from piel import LIGHT, liso, tela, tono, tonos
from ropa import CLARA, bota, brazo, capa, cara, carne, llamarada, pano, torso
from serie import NEGRO, ORO, pelo

ROJO = tonos("4c0608", "8c1014", "c41c20", "ec3c38", n=7)
TRIGO = tonos("3c2410", "644020", "8c6034", "b48450", n=7)
CARBON = tonos("0a0a0c", "18181c", "26262c", "383840", n=7)
FUEGO = ["8c1808", "d83410", "f05c10", "ff8c14", "ffb424", "ffdc50"]


def pinta(s):
    piel = carne(CLARA, 0.54)
    s.paint("head", lambda p: piel(p) if p.face in ("north", "down") or p.face in ("east", "west") and p.z < 0.5 and p.y < 29 else TRIGO[2])
    s.paint("*_oreja", piel)
    s.paint("pelo_* *_pelo_*", pelo(TRIGO, 5, 0.42, liso=0.5))

    def trenza(p):
        """La espiga de una trenza: uves que se repiten."""
        u, v = (p.i, p.j) if p.face in ("up", "down", "north", "south") else (p.j, p.i)
        n = (v + abs(2 * u - (p.w if p.face in ("up", "down", "north", "south") else p.h) + 1) // 2) % 4
        return tono(TRIGO, 0.52 + LIGHT[p.face] + (-0.3 if n == 0 else 0.14 if n == 2 else 0))
    s.paint("trenza_* *_trenza_* *_rasta_*", trenza)
    s.paint("goma", liso(TRIGO, 0.3))
    k = {"k": TRIGO[1], "a": CLARA[2], "m": "8a4a34", "M": "a86048"}
    cara(s, [".kkk........kkk.",
             "...kkk....kkk...",
             "................",
             "................",
             "................",
             "................",
             "................",
             ".......aa.......",
             "............m...",
             ".....mmmmmmm....",
             "......MMMM......"], k, 4)
    s.paint("*gafa_*", liso(CARBON, 0.3))
    s.paint("*_gafa_lente", lambda p: ("e8eef8" if (p.i, p.j) in ((2, 1), (3, 1), (2, 2)) else "3c4250" if p.i + p.j in (6, 7) else "15161c") if p.face == "north" and 0 < p.i < p.w - 1 and 0 < p.j < p.h - 1 else None)
    torso(s, CLARA, 0.9)
    brazo(s, "*_arm", CLARA, 1.1)
    capa(s, ROJO, tonos("38040a", "6c0a10", "981418", n=6))
    trapo = tela(ROJO, 43, 0.8, 0.56, 0.2, 0.08, 1.6, 7)
    s.paint("manto manto_cruce *_manto nudo_*", trapo)
    s.paint("manto *_manto", lambda p: ROJO[1] if p.face not in ("up", "down") and p.j >= p.h - 1 else None)
    s.paint("nudo_nudo", liso(ROJO, 0.7))
    s.paint("body", lambda p: ROJO[2] if p.y > 21.4 and p.face != "north" else None)
    negro = pano(CARBON, 35, 0.5, 0.45, 0.12)
    s.paint("*_leg *_bajo cinturilla", negro)
    s.paint("cinturilla", lambda p: CARBON[1] if p.face not in ("up", "down") and p.i % 2 else None)
    llamarada(s, "*_leg", FUEGO, 10.6)
    bota(s, CARBON, ORO, cordon="6a6a74")
    # Tacos de oro: la suela, a dientes; y las franjas
    s.paint("*_suela", lambda p: "" if p.face not in ("up", "down") and p.j >= 1 and p.i % 4 in (2, 3) else CARBON[1] if p.j == 0 and p.face not in ("up", "down") else None)
    s.paint("*_empeine", lambda p: ORO[4] if p.face in ("east", "west") and (p.i + p.j) % 4 == 0 and 3 < p.i < p.w - 2 else ROJO[4] if p.face in ("east", "west") and (p.i + p.j) % 4 == 1 and 3 < p.i < p.w - 2 else None)


def carita(s):
    s.draw("head", "north", 0, 3, ["kk....kk", "gggggggg", "gwg..gwg", "........", "..mmmm.."], {"k": TRIGO[1], "g": "15161c", "w": "3c4250", "m": "8a4a34"})
