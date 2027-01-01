from piel import liso, tela, tonos
from serie import CUERO, ORO, montura, pelo, zapatilla

PELO = tonos("0c0f12", "1e2226", "3a4450", "66707c")
TRAJE = tonos("2c2c4a", "40487a", "5462a0", "7288c0")
CORBATA = tonos("0e4a4c", "1c7a74", "34a898", n=5)
GRANATE = tonos("36120e", "682835", "8c4a48", n=5)


def pinta(s):
    s.base("leorio")
    s.paint("*pelo_*", pelo(PELO, 5, 0.45, 0.25, 0.6))
    montura(s, "20140c", lambda p: "f6c868" if p.i == 0 and p.j == 0 else "a8641c" if p.j else "c8842c")
    s.paint("*_solapa", liso(TRAJE, 0.66))
    s.paint("corbata_*", tela(CORBATA, 7, 0.4, 0.6))
    s.paint("*_zapato", liso(GRANATE, 0.55))
    s.paint("maletin", liso(CUERO, 0.5, 0.1))
    s.paint("maletin", lambda p: CUERO[0] if p.j == 3 and p.face not in ("up", "down") or min(p.i, p.w - 1 - p.i) == 0 and p.face in ("east", "west") else None)
    s.paint("maletin", lambda p: ORO[3] if p.j in (3, 4) and p.i in (2, 7) else None, "east west")
    s.paint("asa", CUERO[1])
