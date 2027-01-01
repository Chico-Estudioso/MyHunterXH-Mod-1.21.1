from piel import tela, tonos
from serie import pelo, ribete

PELO = tonos("59636e", "7a878c", "96a0a3", "bac0c2", "dde2e2")
ROPA = tonos("263f4f", "394f66", "45607a", "547891")


def pinta(s):
    s.base("kortopi", {"leg": [3, 4, 5]})
    s.paint("coronilla *pelo_* *flequillo_* *mechon_* melena_* *_lado_*", pelo(PELO, 9, 0.55, -0.1, 0.55))
    s.paint("*_manga", ribete(tela(ROPA, 17, 0.6, 0.5), ROPA[0]))
    s.paint("*_faldon", ribete(tela(ROPA, 18, 0.7, 0.5), "6a8f86"))
