from piel import liso, tonos
from serie import BLANCO, pelo

CANAS = tonos("a8a8b4", "d0d0d8", "eeeef2", "ffffff")
CARNE = tonos("c08c6c", "e4ba9f", "fad1b6", n=5)


def pinta(s):
    s.base("netero")
    s.paint("mono coleta_* perilla_* *_bigote *_ceja", pelo(CANAS, 6, 0.6, 0.1))
    s.paint("mono_cinta", liso(tonos("7a1a14", "c8452c", "f08a58"), 0.5))
    s.paint("*_oreja", liso(CARNE, 0.5))
    s.paint("*_oreja", lambda p: CARNE[0] if 0 < p.j < 3 and p.i == 1 else None, "east west")
    s.paint("*_zapato", liso(BLANCO, 0.5))
    s.paint("*_zapato", lambda p: "2f429c" if p.face in ("east", "west") and p.j == 0 and p.i % 2 else None)
