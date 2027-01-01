from kimono import katana, kimono, pecho, sandalia
from piel import liso, tonos
from serie import ORO, pelo

PELO = tonos("08080c", "0f0e16", "191826", "2a2a40", n=7)
MORADO = tonos("150c22", "211532", "301e48", "42285e", n=7)
GRIS = tonos("6c6878", "98959d", "b2b0b6", "d0ced6", n=6)


def pinta(s):
    s.base("nobunaga")
    s.paint("hat", lambda p: "" if p.face == "up" else None)  # el moño, que ya va en volumen
    s.paint("mono mono_punta* *_mono_* *_patilla *_mechon_*", pelo(PELO, 5, 0.55, liso=0.7))
    s.paint("mono_cinta", liso(GRIS, 0.6))
    kimono(s, MORADO, GRIS, GRIS)
    s.paint("*_solapa", lambda p: MORADO[1] if p.face in ("east", "west", "down") or p.face == "north" and (p.i == p.w - 1 if p.name[0] == "r" else p.i == 0) else None)
    sandalia(s, tonos("1c120c", "3a281c", "5c4430", n=5), GRIS, tonos("08080a", "15141a", "26242e", n=5))
    katana(s, tonos("18081c", "3c1c50", "c8b8d8", n=5), tonos("0a0610", "1a1028", "3a2858", n=5), ORO)
