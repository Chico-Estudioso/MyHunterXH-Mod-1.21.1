from piel import azar, liso, tela, tonos
from serie import ORO, pelo

PELO = tonos("6c5b86", "8d7e9e", "aba0b8", "c6bcd2", n=7)
PIEL = tonos("bcaad0", "d6c5eb", "ebe1f7", "f6f0fc", n=6)
VERDE = tonos("2c5a44", "439943", "63b064", "8ed494", n=7)
AZUL = tonos("0c1c3c", "142459", "093969", "1a5488", n=7)


def hoja(p):
    """Hojas en fila: cada dos píxeles, una punta más larga."""
    if p.face in ("up", "down"):
        return VERDE[4]
    if p.j >= p.h - 1 - (p.i % 4 in (0, 3)):
        return ""
    return VERDE[1] if p.j == 1 and p.i % 4 == 1 else VERDE[3 + (p.i + p.j) % 3]


def pinta(s):
    s.base("melody")
    s.paint("*_mechon_*", pelo(PELO, 5, 0.6, liso=0.6))
    s.paint("nariz", liso(PIEL, 0.35))
    s.paint("dientes", lambda p: PIEL[1] if p.face == "north" and p.j == 0 else "ffffff")
    s.draw("head", "north", 1, 1, [".ddd..ddd."[1:9]], {"d": PELO[3]})
    s.paint("cuello", liso(VERDE, 0.7))
    s.paint("hojas *_hojas", hoja)
    s.paint("*_puno", liso(AZUL, 0.45))
    s.paint("*_frente_* *_lado_* detras_*", tela(AZUL, 21, 0.6, 0.5))
    s.paint("*_frente_2 *_lado_2 detras_2", lambda p: AZUL[6] if p.face not in ("up", "down") and p.j == p.h - 1 else None)
    s.paint("*_zapato", liso(tonos("4a3228", "7f594a", "a87c68", n=6), 0.55))
    s.paint("flauta", lambda p: "3c2410" if p.face in ("up", "north") and p.w > 2 and p.i % 2 == 1 and 2 < p.i < 9 and p.face == "up" else tonos("7a4a1c", "b87830", "e0a850", n=5)[{"up": 4, "north": 3, "down": 1}.get(p.face, 2)])
    s.paint("flauta_boca flauta_aro", liso(ORO, 0.6))
