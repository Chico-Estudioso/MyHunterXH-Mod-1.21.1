from piel import liso, tela, tonos
from serie import pelo, ribete

PLATA = tonos("77769a", "a9a8c6", "d6d6e6", "f6f6ff")
TUNICA = tonos("0f0f20", "1e1e36", "2f2f54", "474779")
FAJA = tonos("3a2c08", "6a5014", "a07c24", "d2ac44", n=6)
VENDA = tonos("15151f", "2a2a3c", "45455e", n=5)
BOTA = tonos("08080e", "16161f", "2a2a38", n=5)
UÑA = tonos("8a7a68", "d8ccb8", "fffaf0", n=5)


def pinta(s):
    s.base("silva")
    s.paint("coronilla* *_frente* *pelo_* melena_* *_mechon_*", pelo(PLATA, 21, 0.58, -0.1, 0.5))
    ropa = tela(TUNICA, 24, 0.7, 0.5)
    s.paint("*_hombro", ropa)
    s.paint("delante_* detras_*", ropa)
    s.paint("delante_2 detras_2", ribete(ropa, TUNICA[6]))
    s.paint("faja", lambda p: FAJA[max(0, [4, 3, 1][min(p.j, 2)] - (1 if p.i % 4 == 3 else 0))] if p.face not in ("up", "down") else FAJA[1])
    s.paint("faja_cabo_*", tela(FAJA, 28, 0.5, 0.55))
    s.paint("faja_cabo_2", ribete(tela(FAJA, 28, 0.5, 0.55), FAJA[5]))
    s.paint("*_venda", lambda p: VENDA[3 if (p.j + p.i // 3) % 2 else 1])
    s.paint("*_una_*", lambda p: UÑA[min(4, 1 + p.j)] if p.face not in ("up", "down") else UÑA[2])
    s.paint("*_bota", liso(BOTA, 0.6))
    s.paint("*_bota", lambda p: BOTA[4] if p.j == 1 and p.face not in ("up", "down") else None)
