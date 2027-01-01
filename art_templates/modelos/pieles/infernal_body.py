from piel import LIGHT, azar, borde, luz, tono, tonos
from ropa import CLARA, cara, carne, lava, llama
from serie import NEGRO, pelo

ROCA = tonos("2c0c08", "4a1610", "6e2418", "8e3824", n=7)
FUEGO = ["a81c04", "d84408", "ff7a10", "ffae20", "ffe050"]
CARBON = tonos("0c0c0e", "18181c", "28282e", "3a3a42", n=7)
PELO = tonos("0c0806", "1c130e", "2e2018", "433026", n=7)


def pinta(s):
    roca, piel = lava(ROCA, FUEGO, 4.6, 61, 0.4), carne(CLARA)
    s.paint("*", roca)
    # Las placas son piedra maciza, partida en bloques: la lava se ve entre una y otra
    placa = lambda p: tono(ROCA, 0.62 + LIGHT[p.face] * 1.4 + 0.4 * (azar(9, p.name, p.face, p.i // 3, (p.j + p.i // 3 % 2) // 3) - 0.5) - (0.2 if borde(p) < 1 else 0))
    s.paint("*_pecho *_costado vientre *_omoplato *_hombro *_antebrazo *_muslo *_rodilla roca_sien *_empeine", placa)
    s.paint("*_hombro *_muslo *_empeine", lambda p: luz(FUEGO[2 + (p.j % 3 == 0)]) if p.face not in ("up", "down") and 0 <= p.i - round(p.w * 0.45) - (p.j // 3 % 2) * 2 < 1 or p.face not in ("up", "down") and p.j == p.h - 2 and p.i < p.w * 0.5 else None)
    s.paint("head", lambda p: (piel(p) if p.face in ("north", "down") or p.y < 28.4 and p.z < 0 else PELO[2]) if p.x > 0 else None)
    s.paint("head", lambda p: luz(FUEGO[3]) if p.face in ("north", "down") and -0.5 < p.x < 0 and p.j % 7 not in (2, 3) else None)
    s.paint("pelo_*", pelo(PELO, 5, 0.52, liso=0.6))
    s.paint("oreja", piel)
    k = {"k": "1c110a", "w": "fbf4ea", "b": "5a3018", "B": "28140a", "a": CLARA[3], "m": "7a3a28", "n": ROCA[0], "y": luz("ffe83a"), "Y": luz("fffbb0"), "f": luz(FUEGO[3]), "F": luz(FUEGO[2])}
    cara(s, [".kk..........nn.",
             "..kkkk....nnnn..",
             "..akkkk.nnnnn...",
             "...wbBw.nnyYyn..",
             "..wwbBw.nyYYyn..",
             "....aaa.nnnnn...",
             "......a.........",
             "................",
             "....mmmmnnnn....",
             "...........nn..."], k, 5)
    llama(s, "fuego_*", FUEGO)
    # Los puños: carbón, con la brasa asomando en alguna junta
    brasa = lava(CARBON, [CARBON[0], CARBON[0], "7a1c08", "d84408"], 3, 77, 0.12)
    s.paint("*_puno *_nudillos *_pulgar", lambda p: CARBON[0] if borde(p) < 1 and "puno" not in p.name else brasa(p))
    s.paint("*_arm", lambda p: CARBON[1] if p.y < 14 else None)


def carita(s):
    s.draw("head", "north", 0, 3, ["kk....nn", ".kk.nnn.", ".wb.nyYn", "....nn..", "........".replace(" ", "."), "..mmnn.."], {"k": "1c110a", "w": "fbf4ea", "b": "28140a", "n": ROCA[0], "y": "ffe83a", "Y": "fffbb0", "m": "7a3a28"})
