from piel import liso, tela, tonos
from serie import pelo, ribete, vida

PELO = tonos("050508", "101018", "20202c", "34344a")
NARANJA = tonos("7a3400", "a94b00", "cd5b00", "ee8a30")
AZUL = tonos("10142a", "1e2548", "303c6c", "4a5a94")
VERDE = tonos("062a0c", "0b4c17", "14702a", "2c9444")


def pinta(s):
    s.base("ging")
    paño = tela(NARANJA, 11, 0.7, 0.55)
    s.paint("gorro* cola_*", paño)
    s.paint("gorro gorro_alto cola_*", lambda p: "141008" if (p.i * 3 + p.j * 5) % 13 == 0 and p.face != "down" else None)
    s.paint("gorro_vuelta", ribete(tela(NARANJA, 12, 0.5, 0.4), NARANJA[1]))
    s.paint("*pelo_*", pelo(PELO, 8, 0.5, 0.25, 0.6))
    s.paint("bufanda bufanda_cabo_*", tela(AZUL, 13, 0.8, 0.5))
    s.paint("bufanda_cabo_2", ribete(tela(AZUL, 13, 0.8, 0.5), AZUL[6]))
    capa = tela(VERDE, 14, 0.7, 0.5)
    s.paint("capa_*", ribete(capa, "15151b", 0, 1))
    s.paint("capa_3", ribete(capa, "15151b", 1, 1))
    s.paint("*_bota", liso(tonos("08080c", "16161c", "303038", n=5), 0.55))
