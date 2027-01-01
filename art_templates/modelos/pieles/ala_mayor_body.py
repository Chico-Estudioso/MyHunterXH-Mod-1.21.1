from piel import LIGHT, azar, liso, tela, tono, tonos
from ropa import CLARA, bota, brazo, cara, carne, cinturon, grieta, pano, torso
from serie import pelo

PINO = tonos("08241a", "0e3c2a", "185a3e", "2a7c56", n=7)
LIMA = tonos("4c7c08", "7cb410", "a8dc24", "d8f868", n=7)
ROJO = tonos("58060e", "901018", "c41c24", "ec4444", n=7)
MORADO = tonos("2c0c60", "4c1a94", "6c30c8", "9460ec", n=7)
# En el pecho: dos alas abiertas, y en medio una llave
ALAS = ["m..............m",
        "mm....m..m....mm",
        "mpm..mppppm..mpm",
        "mppmmm.mm.mmmppm",
        ".mpppm.mm.mpppm.",
        ".mmpppmmmmpppmm.",
        "..mmppm..mppmm..",
        "....mmm..mmm....",
        ".......mm.......",
        ".......mmm......"]


def pinta(s):
    piel = carne(CLARA, 0.62)
    s.paint("head", lambda p: piel(p) if p.face in ("north", "down") or p.face in ("east", "west") and p.z < 0 and p.y < 29 else PINO[2])
    s.paint("*_oreja", piel)
    s.paint("pelo_* *_pelo_*", pelo(PINO, 5, 0.52, liso=0.5))

    def mono(p):
        """El moño: mechones en redondo y una cinta lima en aspa."""
        a, b = (p.i + 0.5) / p.w, (p.j + 0.5) / p.h
        return LIMA[4 if p.face != "south" else 3] if p.face != "down" and min(abs(a - b), abs(a + b - 1)) < 0.085 else tono(PINO, 0.5 + LIGHT[p.face] + (-0.2 if (p.i + p.j // 2) % 3 == 0 else 0.06))
    s.paint("*_mono *_mono_b", mono)
    s.paint("flequillo_*", pelo(LIMA, 6, 0.6, 0.12, liso=0.4))
    s.paint("flequillo_[1-4]", lambda p: "" if p.face in ("north", "south") and p.h - 1 - p.j < int(3 * azar(3, p.name, p.i // 2)) else None)
    s.paint("trenza_*", lambda p: tono(LIMA, 0.56 + LIGHT[p.face] + (-0.34 if (p.j + abs(2 * p.i - p.w + 1) // 2) % 3 == 0 else 0.08)))
    s.paint("trenza_4", lambda p: MORADO[3] if p.face not in ("up", "down") and p.j < 2 else "" if p.face in ("north", "south") and p.j == p.h - 1 and p.i % 2 else None)
    k = {"k": "1c2a14", "s": MORADO[4], "w": "ffffff", "g": "48b83c", "G": "145c1c", "l": "240c18", "a": CLARA[3], "r": "d42430", "R": "9c1420"}
    cara(s, [".kkk........kkk.",
             "..kkkk....kkkk..",
             ".sssss....sssss.",
             ".lllll....lllll.",
             "..wgGw....wGgw..",
             "...gGw....wGg...",
             "................",
             ".......aa.......",
             "................",
             "......rrrr......",
             ".......RR......."], k, 4)
    s.paint("*_pendiente", lambda p: "" if p.face in ("east", "west") and p.i in (1, 2) and 1 < p.j < 4 else ROJO[4])
    torso(s, CLARA, 0.5)
    rojo = tela(ROJO, 31, 0.35, 0.58, 0.15, 0.05)
    s.paint("top cuello", rojo)
    s.paint("body", lambda p: ROJO[2] if p.y > 18 else None)
    s.paint("top", lambda p: MORADO[3] if p.face not in ("up", "down") and p.j == p.h - 1 else None)
    s.draw("top", "north", 0, 1, ALAS, {"m": MORADO[4], "p": "f05864"})
    s.draw("top", "south", 0, 1, ALAS, {"m": MORADO[3], "p": ROJO[4]})
    s.paint("cuello", lambda p: MORADO[3] if p.face not in ("up", "down") and (p.j in (0, p.h - 1) or p.i % 3 == 0) else None)
    brazo(s, "*_arm", CLARA)
    s.paint("*_muneca", lambda p: (ROJO[4] if p.i % 3 and p.j in (1, 2) else MORADO[3]) if p.face not in ("up", "down") else MORADO[2])
    cinturon(s, MORADO, tonos("4c1a94", "9460ec", "d0b0ff", n=6), agujeros=False)
    pierna = pano(ROJO, 35, 0.5, 0.56, 0.1)
    s.paint("*_leg *_muslo *_pernera *_vuelo", pierna)
    # Las costuras: líneas moradas que se cruzan, como los nervios de un ala
    s.paint("*_muslo *_pernera *_vuelo", lambda p: MORADO[4] if p.face not in ("up", "down") and grieta(p, 4.6, 77) < 0.28 else None)
    s.paint("*_muslo", lambda p: MORADO[3] if p.face == "north" and p.j < 5 and (p.i if p.left else p.w - 1 - p.i) < 3 - p.j // 2 else None)
    s.paint("*_botonera", lambda p: ROJO[5] if p.face in ("east", "west") and p.j % 3 == 1 and 0 < p.i < p.w - 1 else MORADO[3])
    bota(s, ROJO, MORADO)


def carita(s):
    s.draw("head", "north", 0, 3, ["ss....ss", "ll....ll", "wg.aa.gw", "........", "...rr..."], {"s": MORADO[4], "l": "240c18", "w": "ffffff", "g": "2c9428", "a": CLARA[3], "r": "d42430"})
