from piel import liso, tela, tonos
from serie import BLANCO, pelo, ribete

PELO = tonos("b88f10", "ddc11a", "f0e03c", "fff48c")
ROSA = tonos("a03a54", "d46e83", "f4a4b4", n=5)
GRANA = tonos("5e1a32", "8a2d4c", "a83e62", "c85c80")
ZAPATO = tonos("341420", "5b293b", "86485c", n=5)


def pinta(s):
    s.base("biscuit", {"leg": [4, 5, 6]})
    s.paint("*_coleta_* *_flequillo*", pelo(PELO, 7, 0.58, -0.15))
    s.paint("*_lazo lazo *_nudo", liso(ROSA, 0.55))
    s.paint("lazo", lambda p: ROSA[0] if p.i == 2 else None, "north")
    s.paint("*_farol", ribete(tela(GRANA, 8, 0.6, 0.55), BLANCO[3]))
    s.paint("cintura", tela(GRANA, 9, 0.4, 0.45))
    vuelo = tela(GRANA, 10, 0.8, 0.5)
    s.paint("*_faldon", lambda p: BLANCO[4 if p.i % 2 else 2] if p.face not in ("up", "down") and p.j == p.h - 1 else BLANCO[3] if p.face not in ("up", "down") and p.j == p.h - 2 and p.i % 3 == 1 else GRANA[0] if p.face == "down" else vuelo(p))
    s.paint("*_zapato", liso(ZAPATO, 0.55))
