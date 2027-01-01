from piel import liso, tela, tonos
from serie import METAL, eslabones, pelo, ribete

PELO = tonos("c08a3c", "e0b255", "f1da76", "fbf0a8")
AZUL = tonos("16305e", "1f4480", "2c5ca4", "3d74c0")
ORO = "f4d36d"


def pinta(s):
    s.base("kurapika")
    s.paint("melena *_mechon coronilla *_flequillo* pelo_*", pelo(PELO, 4, 0.56, -0.12))
    s.paint("pendiente", liso(tonos("6a0c14", "c8202c", "ff7868"), 0.6))
    paño = tela(AZUL, 6, 0.5, 0.5)
    s.paint("delante_* detras_*", ribete(paño, paño, 0))
    s.paint("delante_2 detras_2", ribete(paño, ORO, 1))
    s.paint("delante_1 delante_2 detras_1 detras_2", lambda p: ORO if p.w > 2 and p.i in (0, p.w - 1) else None)
    s.draw("delante_1", "north", 2, 1, ["ggog", "g.og", "g.gg", "gg.."], {"g": ORO, "o": "e4af45"})
    eslabones(s, "cadena_*", "cadena_*_punta")
    s.paint("anillos", lambda p: METAL[4 if p.i % 2 else 2])
