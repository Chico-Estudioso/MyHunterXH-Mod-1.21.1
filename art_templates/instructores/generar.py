#!/usr/bin/env python3
"""Instructores que aún no tienen la imagen del autor: una skin de 64x64, provisional. Desde la raíz del repositorio:

    python3 art_templates/instructores/generar.py             # escribe las texturas
    python3 art_templates/instructores/generar.py lamina.png  # y además un dibujo de todos

Cuando llegue la imagen de uno, se quita de aquí y se hace su cuerpo (docs/blockbench/GENTE.md).
"""
import importlib.util, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location('tramas', os.path.join(HERE, '..', 'plots', 'generar.py'))
t = importlib.util.module_from_spec(spec)
spec.loader.exec_module(t)
ramp, SIDES, WHITE, SHOE = t.ramp, t.SIDES, t.WHITE, t.SHOE
HEAD, HAT, BODY, COAT, ARM, SLEEVE, LEG, SKIRT = t.HEAD, t.HAT, t.BODY, t.COAT, t.ARM, t.SLEEVE, t.LEG, t.SKIRT


def komonrra():
    """Provisional. Túnica verde y negra, los ojos cerrados y una toalla al hombro. Sin capucha y con la cabeza rapada, para que no parezca Porporoncho Sharp."""
    skin = t.BROWN
    s = t.someone('komonrra', skin, ramp('2a211c 3a2e27 4a3c33 5b4b40'), (40, 30, 26), front=0)
    s.name = 'komonrra'
    for face in 'rlb': s.fill(HEAD[face], skin, 0, 4, 8, 8, 2, 4)                          # rapado: el pelo, solo una sombra
    for x in range(8): s.dot(HEAD['f'], x, 0, (92, 66, 52))
    for x in range(1, 7): s.dot(HEAD['f'], x, 4, skin[3])
    for x in (1, 2, 5, 6): s.dot(HEAD['f'], x, 4, (58, 36, 28))                            # los párpados, cerrados
    for x in (1, 2, 5, 6): s.dot(HEAD['f'], x, 3, skin[4])
    for x in (3, 4): s.dot(HEAD['f'], x, 6, (132, 78, 62))
    green, black = ramp('173a22 205030 2a683f 388352 4f9f69 70b987'), ramp('0e0f11 17181b 212327 2d3036 3b3f46')
    s.wrap(BODY, green, low=1, high=4); s.wrap(ARM, green, 0, 10, 1, 4)
    for face in SIDES:                                                                     # mangas anchas con el puño negro
        s.fill(SLEEVE[face], green, 0, 5, 99, 9, 2, 5); s.fill(SLEEVE[face], black, 0, 9, 99, 11, 1, 4)
    for y in range(12):                                                                    # la túnica se cruza: una banda negra de hombro a cadera
        for d in range(2): s.dot(BODY['f'], min(7, 2 + y // 2 + d), y, black[2 + d])
    for y in range(4): s.dot(BODY['f'], 3, y, skin[3]); s.dot(BODY['f'], 2, y, skin[3]) if y < 2 else None
    for face in SIDES: s.fill(BODY[face], black, 0, 8, 99, 10, 1, 4)                       # el fajín
    s.dot(BODY['f'], 3, 8, green[5]); s.dot(BODY['f'], 3, 9, green[4])
    for face in 'fb': s.fill(COAT[face], WHITE, 0, 0, 2 if face == 'f' else 99, 7 if face == 'f' else 1, 2, 4)  # la toalla
    s.fill(COAT['b'], WHITE, 6, 0, 8, 6, 2, 4)
    for y in (2, 5): s.dot(COAT['f'], 0, y, green[4]); s.dot(COAT['f'], 1, y, green[4])
    s.wrap(LEG, black, 0, 10, 1, 3); s.wrap(LEG, SHOE, 10, 12, 2, 5, 'd')
    s.wrap(SKIRT, green, 0, 9, 1, 4, '')
    for face in SIDES:
        for x in range(4): s.dot(SKIRT[face], x, 8, black[3])
    for y in range(9): s.dot(SKIRT['f'], 2, y, black[2])
    return s


CAST = [komonrra]

if __name__ == '__main__':
    people = [t.finish(who()) for who in CAST]
    for s in people: s.save()
    if len(sys.argv) > 1: t.sheet(people).save(sys.argv[1])
