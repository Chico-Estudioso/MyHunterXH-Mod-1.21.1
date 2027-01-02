#!/usr/bin/env python3
"""Las pegatinas de la túnica que salen de aquí: 12×12, con contorno negro y colores planos, como las demás.

    python3 art_templates/robe_stickers/generar.py          las pone en la tira, en su sitio (el orden es el de robe/Sticker)
    python3 art_templates/robe_stickers/generar.py ver X    las deja en X, ampliadas, para mirarlas antes

Una nueva es una entrada al final de DIBUJOS. Las que no están aquí no se tocan."""
import pathlib
import re
import sys

from PIL import Image

RAIZ = pathlib.Path(__file__).resolve().parents[2]
TIRA = RAIZ / "src/main/resources/assets/myhunterxh/textures/gui/robe_stickers.png"
LISTA = RAIZ / "src/main/java/com/myhunterxh/robe/Sticker.java"
LADO = 12

COLORES = {
    ".": (0, 0, 0, 0), "#": (24, 20, 28, 255), "o": (255, 206, 60, 255), "O": (196, 138, 24, 255), "w": (250, 246, 234, 255), "g": (176, 176, 190, 255),
    "G": (108, 108, 128, 255), "r": (222, 62, 62, 255), "b": (84, 150, 226, 255), "B": (52, 92, 168, 255), "m": (150, 98, 56, 255), "M": (102, 62, 36, 255),
    "v": (92, 190, 110, 255), "s": (212, 206, 190, 255),
}

DIBUJOS = {
    "HERMANOS": """
..........##
.........#o#
........#oO#
.......#oO#.
......#oO#..
.....#oO#...
....#oO#....
...#oO#.rr..
..#oO#.r..r.
.#o#O#.r..r.
#o#O#...rr..
.###........""",
    "ESPERA": """
............
.##########.
#GggggggggG#
#g########g#
#g#bbbbbb#g#
#g#bvvbbb#g#
#g#bbbbBB#g#
#g########g#
#g#ggggrrgg#
####gggrrgG#
#Gg#ggggggG#
.##########.""",
    "COPIA": """
.########...
.#wwwwww##..
.#wwwwww#s#.
.#wwwwww####
.#wwwwwwwws#
.#wwwwwwwws#
.#wwwwwwwws#
.#wwwwwwwws#
.#wwwwwwwws#
.#wwwwwwwws#
.#ssssssssS#
.###########""".replace("S", "s"),
    "CARTAS": """
............
............
############
#swwwwwwwws#
#wswwwwwwsw#
#wwswwwwsww#
#wwwsrrswww#
#wwswrrwsww#
#wswwwwwwsw#
#swwwwwwwws#
############
............""",
    "PARTIDA": """
.....##.....
....#ww#....
....####....
...#ww#s#...
..#ww#wss#..
..#w#wwss#..
..#wwwwss#..
...#wwss#...
...######...
...#wwss#...
..#wwwwss#..
.##########.""",
    "MAESTRAS": """
#w#......#w#
#sw#....#ws#
.#sw#..#ws#.
..#sw##ws#..
...#srrs#...
...#srrs#...
..#sw##ws#..
.#sw#mm#ws#.
#sw#mmmM#ws#
#w##mmmM##w#
...#mMMM#...
...######...""",
    "VECINOS": """
......gg....
.....gggg...
....ggg.....
...######...
...#rrmr#...
...######...
...#mrrr#...
...#rrmr#...
.####mrr####
#vvv#rmr#vv#
#mmmmmmmmmm#
############""",
    "PADRE": """
.....###....
....#g.g#...
.....#g#....
.....#g#....
.....#g#....
.....#g#....
.#...#g#....
#g#..#g#....
#gg#.#g#....
#g#..#g#....
.#g##gG#....
..####......""",
}


def dibujo(nombre):
    filas = DIBUJOS[nombre].strip("\n").split("\n")
    assert len(filas) == LADO and all(len(f) == LADO for f in filas), (nombre, [len(f) for f in filas])
    img = Image.new("RGBA", (LADO, LADO))
    for y, fila in enumerate(filas):
        for x, c in enumerate(fila):
            img.putpixel((x, y), COLORES[c])
    return img


def orden():
    """Los nombres de Sticker, por orden: cada uno empieza por NOMBRE( dentro del enumerado."""
    dentro = LISTA.read_text(encoding="utf-8").split("enum Sticker {", 1)[1]
    dentro = re.sub(r"/\*.*?\*/|//[^\n]*", "", dentro, flags=re.S).split(";", 1)[0]
    return [n for n in re.findall(r"(?:^|,)\s*([A-Z][A-Z_0-9]*)\s*\(", dentro)]


def main():
    if sys.argv[1:2] == ["ver"]:
        lamina = Image.new("RGBA", (len(DIBUJOS) * 104, 104), (120, 110, 130, 255))
        for i, n in enumerate(DIBUJOS):
            grande = dibujo(n).resize((96, 96), Image.NEAREST)
            lamina.alpha_composite(grande, (i * 104 + 4, 4))
        lamina.save(sys.argv[2])
        return
    nombres, vieja = orden(), Image.open(TIRA).convert("RGBA")
    nueva = Image.new("RGBA", (len(nombres) * LADO, LADO))
    nueva.paste(vieja, (0, 0))
    for n in DIBUJOS:
        nueva.paste(dibujo(n), (nombres.index(n) * LADO, 0))
    nueva.save(TIRA)
    print(len(nombres), "pegatinas,", nueva.size)


main()
