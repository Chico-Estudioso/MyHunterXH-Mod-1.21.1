from piel import liso, tela, tonos
from serie import BLANCO, CUERO, ORO, pelo, ribete

PELO = tonos("432c32", "593d43", "6e4d5a", "8c6a6c")
GRANA = tonos("5a2030", "7c2e42", "a13a59", "be5876")
HILO = "f7cd79"


def pinta(s):
    s.base("pairo", {"leg": [3, 4, 8]})
    s.paint("melena *_mechon *_flequillo* pelo_*", pelo(PELO, 10, 0.5, 0.1, 0.5))
    paño = tela(GRANA, 19, 0.5, 0.5)
    s.paint("delante_* detras_*", paño)
    s.paint("delante_2 detras_2", ribete(paño, HILO))
    s.draw("delante_1", "north", 2, 0, ["y..y", "y..y", "y..y"], {"y": HILO})
    s.draw("delante_2", "north", 2, 0, ["yyy."], {"y": HILO})
    s.paint("*_manga", ribete(tela(tonos("c8aa98", "ecd6c4", "fff2e2"), 72, 0.6, 0.6), HILO))
    s.paint("libro", liso(tonos("123a2c", "1e5c44", "348a66", n=5), 0.5))
    s.paint("libro", lambda p: BLANCO[2 if p.j % 2 else 4] if p.face in ("up", "down", "west") and 0 < p.i < p.w - 1 or p.face == "west" and p.w < 3 else None)
    s.draw("libro", "south", 1, 1, ["gggg", "gooG", "goOg", "gggg"], {"g": ORO[3], "G": ORO[4], "o": "1e5c44", "O": "c8452c"})
    s.paint("libro_cinta", liso(CUERO, 0.55))
