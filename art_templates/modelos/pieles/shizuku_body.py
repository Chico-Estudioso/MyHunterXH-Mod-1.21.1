from piel import liso, tela, tonos
from serie import ORO, montura, pelo

PELO = tonos("0a1214", "131f22", "20322f", "35524e")


def pinta(s):
    s.base("shizuku")
    s.paint("melena *_mechon coronilla", pelo(PELO, 52, 0.45, -0.1, 0.6))
    montura(s, "5b2436")
    s.paint("*gafa_arriba gafa_puente", "8c3a50")
    s.paint("cuello", tela(tonos("161616", "262626", "3a3a3a"), 16, 0.5, 0.55))
    s.paint("cruz cruz_brazo cordon", liso(ORO, 0.5))
    s.paint("*_zapato", liso(tonos("8c8a88", "cac9c9", "f4f4f2", n=5), 0.5))
