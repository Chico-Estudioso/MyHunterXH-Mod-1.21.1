from piel import liso, luz, tela, tonos
from serie import METAL, pelo, ribete

ROSA = tonos("8c1f66", "cc319d", "ff5ec7", "ff9ebb", n=7)
CIAN = tonos("2c7c94", "5eb5c4", "8adbd7", n=5)
MALVA = tonos("6d5d87", "9272ad", "c4b0dc", n=5)
GRANATE = tonos("24021a", "380426", "631d3f", n=5)
BLANCO = tonos("a8a4b6", "d5dbe8", "f7fdff", n=6)
MEDIA = tonos("c060d0", "ec8bf7", "ffb0f8", n=6)


def pinta(s):
    s.base("machi")
    s.paint("hat", lambda p: "" if p.face == "south" else None)  # la coleta pintada, que ahora va en volumen
    s.paint("pelo_alto coleta_* *_coleta_* *_flequillo* *_mechon*", pelo(ROSA, 5, 0.6, liso=0.5))
    # Dos mechas azules, como las que tiene pintadas arriba
    s.paint("coleta_[1-4] coleta_base", lambda p: CIAN[2 + (p.j % 3 == 0)] if p.face in ("north", "south", "up") and p.i in (1, p.w - 2) and p.w > 3 else None)
    s.paint("coleta_4", lambda p: "" if p.face not in ("up", "down") and p.j >= p.h - 2 and p.i % 2 == 0 else None)
    s.paint("coleta_lazo", liso(CIAN, 0.55))
    s.paint("faja faja_lazo *_cinta_*", liso(GRANATE, 0.55))
    s.paint("faja", lambda p: ("fff082" if p.i % 4 == 1 else "ffc73b") if p.face == "north" and p.j == 1 and 1 < p.i < p.w - 2 else "d67233" if p.face not in ("up", "down") and p.j == 1 and p.i % 3 else None)
    s.paint("*_manga", ribete(tela(BLANCO, 21, 0.4, 0.6), MALVA[2]))
    s.paint("*_faldon", ribete(tela(BLANCO, 22, 0.4, 0.55), BLANCO[1]))
    s.paint("*_calentador", lambda p: MEDIA[4 if p.i % 2 else 2] if p.face not in ("up", "down") and p.j else MEDIA[5])
    s.paint("*_suela", liso(BLANCO, 0.3))
    s.paint("*_tabi", liso(BLANCO, 0.75))
    s.paint("left_correa", liso(GRANATE, 0.5))
    s.paint("alfiletero", liso(tonos("8a1038", "d02858", "ff6a8c", n=6), 0.6, 0.2))
    s.paint("aguja_?", lambda p: METAL[5] if p.face in ("up", "down", "north", "south") and p.i else "ffe24a")
    s.paint("aguja_mano", METAL[5])
    s.paint("hilo_*", luz("ffb8ec"))
