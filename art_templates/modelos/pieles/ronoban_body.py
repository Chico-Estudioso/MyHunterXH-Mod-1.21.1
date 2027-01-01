from piel import LIGHT, azar, liso, luz, tela, tono, tonos
from ropa import bota, cara, carne, cinturon, pano, puntas
from serie import BLANCO, METAL, pelo

CANA = tonos("8b8d9c", "b4b6c6", "d9dae6", "f4f4fa", "ffffff", n=7)
AZUL = tonos("1c3a6e", "2c5698", "4478bc", "6a9cd8", "96c0ee", n=7)
MARINO = tonos("0c1224", "141d38", "20294a", n=5)
NIEVE = tonos("98a4c0", "c4cee2", "e6ecf6", "ffffff", n=6)
PIEL = tonos("b08870", "d8b29a", "f0d2bc", "fbe6d6", n=7)
MASCARA = "0b0b10"



def pinta(s):
    s.paint("head", lambda p: NIEVE[4] if p.face in ("north", "down") else CANA[2])
    s.paint("pelo_* *_pelo_*", pelo(CANA, 4, 0.66, liso=0.4))
    puntas(s, "pelo_flequillo", 0.4, 0.66, 3)
    puntas(s, "*_pelo_lado", 0.55, 0.95, 5)
    puntas(s, "pelo_atras", 0.7, 1, 6)
    # La cara partida: a un lado, la máscara con su sonrisa cosida; al otro, la piel blanca, el ojo rojo y la boca triste
    k = {"n": MASCARA, "N": "1c1c26", "w": "ffffff", "g": "9aa0b0", "G": "4a5060", "r": luz("ff2018"), "R": luz("a80808"), "s": NIEVE[3], "S": NIEVE[2], "d": "c8ccd8"}
    s.paint("head", lambda p: MASCARA if p.face == "north" and p.x > 0 and p.y < 27 or p.face == "east" and p.y < 27 and p.z < -0.5 or p.face == "down" and p.x > 0 and p.z < 0 else None)
    cara(s, [".NNNN....nnnnnn.",
             ".NwwwNN..nnnnnn.",
             ".wwgGw...nnRRnn.",
             ".wwgGw...nnRrnn.",
             "..ssss...nnnnnn.",
             "...........SS...",
             "nnnnnnnn........",
             "nwnnnnnn........",
             "nwwnwnwn..nnnn..",
             "nnwwwwww.nn..nn.",
             "nnnwNwNw.n....n.",
             "nnnnnnnn........"], k, 4)
    azul = pano(AZUL, 31, 0.5, 0.45, 0.06)
    s.paint("body *_arm *_leg", azul)
    s.paint("cuello_alto", lambda p: AZUL[4] if p.face not in ("up", "down") and p.j == 0 else tono(AZUL, 0.5 + LIGHT[p.face]))
    s.draw("cuello_alto", "north", 2, 1, ["ww", "ww"], {"w": METAL[5]})
    s.paint("tirador", lambda p: METAL[5 if (p.j // 2) % 2 == 0 else 2])
    # La cremallera en diagonal y las dos líneas blancas de los costados
    s.paint("body", lambda p: (METAL[5] if p.j % 2 else MARINO[1]) if p.face == "north" and abs(p.x - (1.6 - (24 - p.y) * 0.2)) < 0.3 else MARINO[2] if p.face == "north" and abs(p.x - (1.6 - (24 - p.y) * 0.2)) < 0.8 else None)
    for lado, flip in (("north", False), ("north", True)):
        s.draw("body", lado, 0 if not flip else 12, 7, ["..ww", "...w", "...w", "..ww", ".ww.", ".w..", ".w..", ".w..", ".w..", ".ww.", "..ww", "...w"], {"w": NIEVE[5]}, flip)
    s.paint("body", lambda p: NIEVE[5] if p.face == "south" and abs(abs(p.x) - (1.2 + (24 - p.y) * 0.16)) < 0.3 else None)
    nieve = liso(NIEVE, 0.72, 0.08)
    s.paint("*_hombrera", lambda p: nieve(p) if p.face == "up" or p.j < 4 + 3 * azar(7, p.face, p.i // 2) else azul(p) if p.j < p.h - 1 else AZUL[1])
    s.paint("*_arm", lambda p: MARINO[2] if 18.4 < p.y < 20.6 else carne(PIEL)(p) if p.y < 13.3 else None)
    s.paint("*_venda", lambda p: NIEVE[2 if (p.j + p.i // 6) % 3 == 2 else 4 + (p.i // 4 + p.j // 3) % 2] if p.face not in ("up", "down") else NIEVE[2])
    s.paint("*_puno", lambda p: NIEVE[4] if p.j == 0 else AZUL[2])
    cinturon(s, NIEVE, METAL, False)
    s.paint("*_lado_* detras_* *_vuelta_abrigo", tela(AZUL, 35, 0.55, 0.5, 0.1, 0.0))
    s.paint("*_lado_* detras_*", lambda p: AZUL[1] if p.face == ("east" if p.left else "west") and "lado" in p.name or p.face == "north" and "detras" in p.name else None)
    s.paint("*_lado_* *_vuelta_abrigo", lambda p: NIEVE[5] if p.face in ("east", "west") and (p.i if p.left else p.w - 1 - p.i) < 1 + ("vuelta" in p.name) or p.face == "north" and "vuelta" in p.name and (p.i < 1 if p.left else p.i >= p.w - 1) else None)
    # Los picos de abajo
    s.paint("*_lado_3", lambda p: "" if p.face in ("east", "west") and p.j > 1 + p.i * 0.6 * (1 if p.face == "west" else 0) + (p.w - 1 - p.i) * 0.6 * (1 if p.face == "east" else 0) else None)
    s.paint("detras_3", lambda p: "" if p.face in ("north", "south") and p.j > 1 + abs(p.i - p.w / 2 + 0.5) * 0.8 else NIEVE[5] if p.face in ("north", "south") and p.j > abs(p.i - p.w / 2 + 0.5) * 0.8 - 0.6 else None)
    s.paint("right_correa", liso(NIEVE, 0.7))
    s.paint("bolsa", liso(NIEVE, 0.55))
    s.paint("bolsa_tapa", liso(NIEVE, 0.74))
    s.paint("bolsa_tapa", lambda p: METAL[2] if p.face == "east" and p.w / 2 - 1.5 < p.i < p.w / 2 + 0.5 and p.j > 1 else None)
    s.paint("*_leg", lambda p: MARINO[2] if p.y < 7.2 else AZUL[5] if 7.2 < p.y < 7.8 else None)
    bota(s, NIEVE, NIEVE, cordon=NIEVE[5], vuelta=NIEVE)
    s.paint("*_cana *_empeine", lambda p: AZUL[3] if p.face == "north" and "cana" in p.name and 0.26 < p.i / p.w < 0.74 and p.c[:3] != NIEVE[5] or p.face in ("east", "west") and 1 < p.z < 1.6 else None)


def carita(s):
    s.paint("head", lambda p: MASCARA if p.face == "north" and p.x > 0 and p.y < 28 else NIEVE[4] if p.face == "north" else None)
    s.draw("head", "north", 0, 3, ["wG...nnn", "ss..nrnn", "nnnn....", "nwnn.nn.", "nnwwn..n"], {"n": MASCARA, "w": "ffffff", "G": "4a5060", "r": "ff2018", "s": NIEVE[2]})
