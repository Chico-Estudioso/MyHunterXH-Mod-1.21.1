from piel import liso, tela, tonos
from serie import BLANCO, pelo, zapatilla

PELO = tonos("a9aec6", "d3d6e2", "eef0f5", "ffffff")
MORADO = tonos("2c2b42", "44435f", "5f5e84", "8684b0")
AZUL = tonos("343a58", "4a506d", "5d6690", n=5)


def pinta(s):
    s.base("killua", {"leg": [3, 4, 5]})
    s.paint("*pelo_*", pelo(PELO, 3, 0.62, 0.2, 0.35))
    s.paint("cuello", tela(AZUL, 5, 0.5, 0.55))
    zapatilla(s, MORADO, puntera=MORADO, raya="f0c838")
