#!/usr/bin/env python3
"""El eco de alguien (Lo Olvidado): su misma skin, apagada, con grietas claras y los ojos encendidos. Al cambiar la skin de quien tenga eco, se rehace. Desde la raíz del repositorio:

    python3 art_templates/personajes/eco.py                       dice a quién no se le parece el suyo
    python3 art_templates/personajes/eco.py <tipo>[:fila] …       lo hace de textures/entity/<tipo>.png. La fila es la de los ojos, contando desde arriba de la cara; sin decirla, la 4

Las grietas salen del nombre, así que dos veces seguidas da lo mismo. Ecos solo tienen los tipos que ya están en textures/entity/echo (nameless/Echoes).
"""
import os, random, sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
from revisar import JUEGO, pngs  # noqa: E402
from PIL import Image  # noqa: E402

ECOS = os.path.join(JUEGO, 'echo')
# De un color al suyo: lo que pone cada uno en el rojo, el verde y el azul, y de dónde parte.
APAGA = ((0.166, 0.163, 0.041, 10.6), (0.070, 0.227, 0.034, 8.1), (0.103, 0.208, 0.136, 15.6))
GRIETA, CADA = 46, 0.035
OJOS = ((1, (246, 232, 255, 255)), (2, (205, 130, 255, 255)), (5, (205, 130, 255, 255)), (6, (246, 232, 255, 255)))


def apaga(p): return tuple(round(a * p[0] + b * p[1] + c * p[2] + d) for a, b, c, d in APAGA) + (p[3],)


def eco(tipo, fila=4):
    de = Image.open(os.path.join(JUEGO, tipo + '.png')).convert('RGBA'); out = Image.new('RGBA', de.size); azar = random.Random(tipo)
    for y in range(de.height):
        for x in range(de.width):
            p = de.getpixel((x, y))
            if not p[3]: continue
            q = apaga(p)
            out.putpixel((x, y), tuple(min(255, c + GRIETA) for c in q[:3]) + q[3:] if azar.random() < CADA else q)
    for x, color in OJOS:
        out.putpixel((8 + x, 8 + fila), color)
        if de.getpixel((40 + x, 8 + fila))[3]: out.putpixel((40 + x, 8 + fila), color)  # lo que lleve puesto delante no se los tapa
    return out


def lejos(tipo):
    """Qué parte de su eco no es su skin apagada, sin contar grietas ni ojos."""
    de, a = (Image.open(os.path.join(d, tipo + '.png')).convert('RGBA') for d in (JUEGO, ECOS))
    otros = [max(abs(i - j) for i, j in zip(apaga(p), q)) for p, q in ((de.getpixel((x, y)), a.getpixel((x, y))) for y in range(64) for x in range(64)) if p[3] or q[3]]
    return sum(d > 8 and abs(d - GRIETA) > 8 for d in otros) / len(otros)


if __name__ == '__main__':
    for uno in sys.argv[1:]:
        tipo, _, fila = uno.partition(':')
        eco(tipo, int(fila or 4)).save(os.path.join(ECOS, tipo + '.png'), optimize=True)
        print('hecho:', tipo)
    if not sys.argv[1:]:
        mal = [t for t in (os.path.basename(r)[:-4] for r in pngs(ECOS)) if lejos(t) > 0.1]
        print('No se le parece: ' + ', '.join(mal) if mal else 'Todos se parecen al suyo')
        sys.exit(1 if mal else 0)
