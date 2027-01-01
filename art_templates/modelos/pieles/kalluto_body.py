from kimono import abanico, kimono, sandalia
from piel import azar, liso, mezcla, tela, tonos
from serie import pelo

PELO = tonos("100018", "1e0029", "3b2842", "583e61", "6e527a", n=7)
NEGRO = tonos("08080a", "141414", "1c1c1c", "2e2c34", n=7)
CLARO = tonos("c4b0cc", "eedcf5", "f7edfa", "ffffff", n=6)
ROJO = tonos("8a1c30", "d64063", "f06a84", n=5)
FAJA = tonos("a8b898", "d4e0c8", "eaf5e2", "f8fff2", n=6)


def petalos(p):
    """El dibujo del kimono: negro arriba, blanco abajo, con el borde comido y pétalos rojos sueltos."""
    largo = p.y + 1.6 * (azar(3, p.face, p.i // 2, p.name.split("_")[0]) - 0.5)
    if azar(5, p.name, p.face, p.i, p.j) > 0.91:
        return ROJO[2] if largo < 8 else ROJO[1 + p.j % 2]
    if p.y < 3.4:
        return ROJO[2] if (p.i // 2 + p.j) % 2 else "ffffff"
    return CLARO[2 + (p.i + p.j) % 2] if largo < 7.4 else CLARO[3] if 7.4 <= largo < 9 and azar(7, p.i, p.j, p.face) > 0.7 else None


def pinta(s):
    s.base("kalluto", {"leg": [3, 4, 5]})
    s.paint("head hat", lambda p: PELO[2] if p.face == "north" and p.j < 3 and p.c and p.c[:3] == (0, 0, 0) else None)  # dos píxeles negros sueltos en el flequillo
    s.paint("pelo_alto melena_* *_pelo_lado *_mechon", pelo(PELO, 5, 0.5, liso=0.6))
    s.paint("melena_2 *_pelo_lado *_mechon", lambda p: PELO[0] if p.face not in ("up", "down") and p.j == p.h - 1 else None)
    kimono(s, NEGRO, PELO, FAJA, tonos("7a3c8c", "ca7cde", "e8b0f4", n=6))
    s.paint("*_frente_* *_lado_* detras_*", petalos)
    s.paint("*_manga *_bolsa_*", lambda p: ROJO[2] if azar(9, p.name, p.face, p.i, p.j) > 0.88 else CLARO[2 + (p.i + p.j) % 2] if p.y < 11.5 + 2 * azar(11, p.face, p.i) else None)
    s.paint("*_bolsa_3", lambda p: ROJO[2] if p.face == "down" or p.face != "up" and p.j == p.h - 1 else None)
    s.paint("faja", lambda p: "ffeca1" if p.face == "north" and p.j == 1 and p.i % 3 == 1 else "ca7cde" if p.face not in ("up", "down") and p.j == 0 else None)
    s.paint("*_cabo_*", tela(FAJA, 15, 0.4, 0.6))
    s.paint("*_cabo_2", lambda p: "ca7cde" if p.face not in ("up", "down") and p.j == p.h - 1 else None)
    abanico(s, CLARO, ROJO, tonos("200c10", "4a1c24", "7a3440", n=5), lambda p: ROJO[2] if azar(21, p.name, p.i, p.j) > 0.78 else None)
    sandalia(s, tonos("4a2c14", "8a5529", "b07a44", n=5), ROJO)
