"""Escribe los gestos que aún se ensayan en gestos.json, sin tocar los que ya están en el juego.

    python gestos.py

Se dicen como en player_animations/generar.py: por dónde está cada mano. Cuando uno vale, se apunta en HATSUS, dentro de ese script.
«x.release» es el de lanzarlo; «x.channel», el que se mantiene después, en bucle, mientras el dibujo diga poses().
"""
import json, math, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '../player_animations'))
from comun import P, clip, unwrap

A = {}
N = P(r=(-6.5, 11, 0), l=(6.5, 11, 0))


def loop(length, pose, steps=8):
    """Un bucle: pose(u), con u de 0 a 1, da la postura."""
    return clip([(round(length * i / steps, 2), pose(i / steps % 1), 'easeInOutSine' if i else 'linear') for i in range(steps + 1)], length, True)


# ── La flauta: la saca de la cintura, se hace el silencio, sopla tres notas y levanta la última hacia el cielo ──
wave = lambda u, turns=1, late=0.0: math.sin((u * turns + late) * 2 * math.pi)
low = P(waist=(14, 18, 0), r=(-4.5, 9.5, -6.5), l=(1.5, 10.5, -7.5), rl=(12, 0, 4), ll=(-14, 0, -4), rpos=(0, -1, 0), head=(16, 0, 0))
lips = P(waist=(4, 0, 0), r=(-2.6, 2.2, -10), l=(2.6, 2.8, -10.6), rl=(4, 0, 4), ll=(-6, 0, -4), rpos=(0, -.3, 0), head=(12, 0, 0))
breath = P(waist=(-7, 0, 0), r=(-3.0, .6, -9.6), l=(3.0, 1.2, -10), rl=(4, 0, 4), ll=(-6, 0, -4), rpos=(0, .2, 0), head=(2, 0, 0))
blow = [P(waist=(12, y, 0), r=(-2.6, 3.2, -10.4), l=(2.6, 3.8, -11), rl=(14, 0, 4), ll=(-16, 0, -4), rpos=(0, -1, -.6), head=(12, 0, z)) for y, z in ((14, 5), (0, 0), (-14, -5))]
sky = P(waist=(-16, 0, 0), r=(-3.2, -4.6, -8.8), l=(3.2, -4.0, -9.2), rl=(2, 0, 9), ll=(-4, 0, -9), rpos=(0, -.4, 0), head=(-24, 0, 0))
A['flute.release'] = clip([(0, N, 'linear'), (.12, low, 'easeOutSine'), (.24, lips, 'easeInOutSine'), (.33, breath, 'easeOutSine'), (.38, blow[0], 'easeOutCubic'), (.52, lips, 'easeInOutSine'), (.58, blow[1], 'easeOutCubic'),
                           (.72, lips, 'easeInOutSine'), (.78, blow[2], 'easeOutCubic'), (1.02, lips, 'easeInOutSine'), (1.24, low, 'easeInOutSine'), (1.42, sky, 'easeOutBack'), (2.45, sky, 'linear'), (2.9, lips, 'easeInOutSine')], 2.9)
# Quieto: los pies clavados y el cuerpo que se mece con lo que toca, con los dedos subiendo y bajando
A['flute.channel'] = loop(5.0, lambda u: P(waist=(4 + 3 * wave(u, 2), 7 * wave(u), 3.5 * wave(u, 1, .25)), r=(-2.6, 2.3 + .7 * wave(u, 4), -10), l=(2.6, 2.9 + .7 * wave(u, 4, .5), -10.6),
                                           rl=(4, 0, 5), ll=(-6, 0, -5), rpos=(.5 * wave(u), -.4 + .3 * wave(u, 4), 0), head=(11 + 3 * wave(u, 2, .3), 0, 5 * wave(u, 1, .4))), 16)
# Andando: más derecho, la flauta más baja y los codos sueltos, al paso. Las piernas son las de andar
A['flute_walk.channel'] = loop(1.4, lambda u: P(waist=(2, 9 * wave(u), 3 * wave(u, 1, .25)), r=(-3.4, 4.6 + .6 * wave(u, 2), -9.4), l=(3.4, 5.2 + .6 * wave(u, 2, .25), -9.8), head=(6, -6 * wave(u), 0)), 8)

# ── El corte del Ritual de sangre: la palma izquierda arriba, la otra mano la cruza en seco, y el puño cerrado delante ──
ready = P(waist=(6, 16, 0), r=(1.5, 3.6, -9.6), l=(1.0, 5.6, -9.4), rl=(4, 0, 3), ll=(-4, 0, -3), head=(20, 0, 0))
crossed = P(waist=(2, -20, 0), r=(-10.5, 4.4, -5.2), l=(2.6, 5.4, -9.6), rl=(6, 0, 4), ll=(-8, 0, -4), head=(14, 8, 0))
fist = P(waist=(-4, -10, 0), r=(-9.0, 8.0, -4.0), l=(3.4, 2.6, -10.2), rl=(6, 0, 4), ll=(-8, 0, -4), head=(-4, 4, 0))
A['cut.release'] = clip([(0, N, 'linear'), (.06, ready, 'easeOutSine'), (.11, crossed, 'easeOutCubic'), (.20, fist, 'easeOutBack'), (.46, fist, 'linear'), (.68, N, 'easeInOutSine')], .68)

# ── Cinco corazones: lo que llega se coge al vuelo con la palma arriba, se cierra la mano y se echa por encima del hombro ──
wait = P(waist=(4, 14, 0), r=(-5.0, 2.0, -9.6), l=(7.5, 9.5, 1.5), rl=(8, 0, 4), ll=(-12, 0, -4), rpos=(0, -.4, 0), head=(-6, -8, 0))
caught = P(waist=(-3, 4, 0), r=(-5.5, 3.6, -8.0), l=(7.5, 9.5, 2.0), rl=(8, 0, 4), ll=(-12, 0, -4), rpos=(0, -.8, .4), head=(4, -6, 0))
over = P(waist=(-4, -16, 0), r=(-7.5, -7.5, 1.0), l=(7.0, 10, -1.5), rl=(4, 0, 4), ll=(-6, 0, -4), head=(-4, 10, 0))
A['catch.release'] = clip([(0, N, 'linear'), (.62, N, 'linear'), (.86, wait, 'easeOutSine'), (1.06, wait, 'linear'), (1.12, caught, 'easeOutCubic'), (1.42, caught, 'linear'), (1.66, over, 'easeInOutSine'), (1.84, over, 'linear'), (2.15, N, 'easeInOutSine')], 2.15)
# Y cuando te salva: muerto de pie, colgando; entra, y el pecho tira del cuerpo hacia arriba
hung = P(waist=(26, 0, 4), r=(-5.0, 11.2, -4.0), l=(5.0, 11.2, -4.0), rl=(-10, 0, 3), ll=(-4, 0, -3), rpos=(0, -2.2, 0), head=(34, 0, 8))
beat = lambda k: P(waist=(-14 - 4 * k, 0, 0), r=(-10.5, 5.5 - 2.5 * k, 3.0), l=(10.5, 5.5 - 2.5 * k, 3.0), rl=(12 + 3 * k, 0, 5), ll=(20 + 3 * k, 0, -5), rpos=(0, 2.2 + 2.0 * k, 0), head=(-20 - 6 * k, 0, 0))
A['revive.release'] = clip([(0, N, 'linear'), (.10, hung, 'easeOutCubic'), (.76, hung, 'linear'), (.90, beat(0), 'easeOutBack'), (1.33, beat(0), 'linear'), (1.44, beat(1), 'easeOutBack'), (1.83, beat(1), 'linear'), (1.94, beat(2), 'easeOutBack'), (2.5, beat(2), 'easeInOutSine'),
                            (2.9, P(waist=(10, 0, 0), r=(-7.5, 9.5, -2), l=(7.5, 9.5, -2), rl=(-14, 0, 4), ll=(10, 0, -4), rpos=(0, -1.2, 0), head=(8, 0, 0)), 'easeInCubic'), (3.3, N, 'easeInOutSine')], 3.3)

for v in A.values():
    unwrap(v)


def text(name, a):
    """Como el resto del archivo: un hueso por línea."""
    bones = ',\n'.join('      %s: %s' % (json.dumps(b), re.sub(r'(?<=[{}])(?=[{}])|(?<=\{)(?=")|(?<=\})(?=\})', ' ', json.dumps(v)).replace('{ "vector"', '{"vector"').replace('"} }', '"} }')) for b, v in a['bones'].items())
    return '    %s: { "loop": %s, "animation_length": %s, "bones": {\n%s\n    } }' % (json.dumps(name), json.dumps(a['loop']), a['animation_length'], bones)


if __name__ == '__main__':
    path = os.path.join(HERE, 'gestos.json')
    raw = open(path, encoding='utf8', newline='').read()
    nl = '\r\n' if '\r\n' in raw else '\n'
    raw = raw.replace('\r\n', '\n')
    # Cada gesto empieza en una línea con cuatro espacios: los de otros se quedan letra por letra
    parts = re.split(r'(?m)^(?=    "[a-z_0-9]+\.(?:charge|release|channel)")', raw)
    head, rest = parts[0], [p.rstrip().rstrip(',') for p in parts[1:]]
    tail = rest[-1].split('\n    } }')[1] if rest else '\n  }\n}'
    rest = [p.split('\n    } }')[0] + '\n    } }' for p in rest]
    kept = [p for p in rest if json.loads('"' + p.strip().split('"')[1] + '"') not in A]
    out = head + ',\n'.join(kept + [text(k, v) for k, v in A.items()]) + '\n  }\n}\n'
    json.loads(out)
    open(path, 'w', encoding='utf8', newline='').write(out.replace('\n', nl))
    print(len(kept), 'que ya estaban y', ', '.join(A))
