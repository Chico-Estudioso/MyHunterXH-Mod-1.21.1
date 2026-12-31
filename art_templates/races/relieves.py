"""Plantillas de las cinco siluetas y los diez injertos. Medidas del maniquí de docs/blockbench."""
from collections import defaultdict

# Centros en el espacio del .geo.json. El suelo es 0, el frente -Z y el brazo derecho del jugador -X.
PARTS = defaultdict(list)
HEAD, BODY = 'head', 'body'
ARMS = {-1: 'right_arm', 1: 'left_arm'}
LEGS = {-1: 'right_leg', 1: 'left_leg'}
SIDES = (-1, 1)


def box(part, center, size, material, rotation=(0, 0, 0), grow=0, *, target=None):
    assert all(n > 0 and isinstance(n, int) and n + 2 * grow > 0 for n in size)
    origin = [round(c - n / 2, 3) for c, n in zip(center, size)]
    cube = dict(origin=origin, size=size, pivot=[round(v,3) for v in center], rotation=rotation, inflate=round(grow,3))
    (PARTS[model] if target is None else target).append((part, material, cube))


def tooth(x, y, z, tilt=0):
    box(HEAD, (x, y, z), (1, 2, 1), 'ivory', (8, 0, tilt), -.19)


def claws(s, y, length):
    for i in (-1, 0, 1):
        box(ARMS[s], (6*s + i*1.27, y + abs(i)*.23, -2.35), (1, length, 1),
            'ivory', (-16, 0, -i*8), -.12)


def muzzle(y):
    box(HEAD, (0, y, -5.23), (4, 2, 2), 'muzzle', (5, 0, 0), .04)
    box(HEAD, (0, y+.55, -6.34), (2, 1, 1), 'nose', (-8, 0, 0), -.04)
    box(HEAD, (0, y-1, -5.15), (3, 1, 2), 'chin', (9, 0, 0), -.06)
    for s in SIDES:
        tooth(s*1.47, y-1, -6, s*9)


model = 'vampiro'
for s in SIDES:
    # Oreja de lanceta, cartílago interior y un pendiente de granate.
    box(HEAD, (s*4.85, 28.1, .2), (1, 3, 2), 'pale', (17, s*18, s*22), .04)
    box(HEAD, (s*5.61, 29.53, .93), (1, 2, 1), 'pale', (23, s*18, s*29), -.13)
    box(HEAD, (s*5.14, 28.22, -.59), (1, 2, 1), 'inner', (16, s*18, s*22), -.22)
    box(HEAD, (s*4.81, 26.53, -.27), (1, 1, 1), 'ruby', (0, 0, 45), -.12)
    tooth(1.63*s, 24.62, -4.74, 6*s)
    # Cuello alto abierto por delante, solapas y bocamangas.
    box(BODY, (3.4*s, 24.4, 3.17), (2, 4, 1), 'velvet', (19, 0, 24*s), .08)
    box(BODY, (4.34*s, 25.08, 2.85), (1, 4, 1), 'scarlet', (21, 0, 25*s), -.09)
    box(BODY, (2.31*s, 22.42, -2.52), (2, 4, 1), 'velvet', (0, 0, 35*s), -.06)
    box(BODY, (2.77*s, 21.93, -2.68), (1, 5, 1), 'scarlet', (0, 0, 35*s), -.19)
    box(ARMS[s], (6*s, 16.97, 0), (5, 2, 5), 'velvet', grow=-.06)
    box(ARMS[s], (6*s, 16.35, 0), (5, 1, 5), 'scarlet', grow=.04)
    box(ARMS[s], (8.54*s, 16.9, 0), (1, 1, 1), 'ruby', (45, 0, 0), -.1)
box(BODY, (0, 24.24, 3.02), (6, 3, 1), 'velvet', (19, 0, 0))
box(BODY, (0, 21.22, -2.83), (2, 2, 1), 'gold', (0, 0, 45), .06)
box(BODY, (0, 21.22, -3.32), (2, 2, 1), 'ruby', (0, 0, 45), -.21)

model = 'automata'
# La placa, el perno y la mandíbula dejan al aire la mitad humana.
box(HEAD, (-2.47, 30.61, -4.45), (4, 2, 1), 'steel', grow=-.07)
box(HEAD, (-3.82, 25.65, -4.4), (2, 2, 1), 'iron', (0, 0, -17), -.06)
box(HEAD, (-4.65, 28.22, 0), (1, 4, 4), 'iron', (45, 0, 0))
box(HEAD, (-5.18, 28.22, 0), (1, 3, 3), 'steel')
box(HEAD, (-5.71, 28.22, 0), (1, 2, 2), 'lamp', (45, 0, 0), -.12)
box(HEAD, (-4.54, 27.54, 3.24), (1, 4, 2), 'vent', grow=-.07)
box(BODY, (0, 20, -2.53), (4, 4, 1), 'iron', (0, 0, 45))
box(BODY, (0, 20, -3.03), (3, 3, 1), 'steel', grow=.06)
box(BODY, (0, 20, -3.53), (2, 2, 1), 'lamp', (0, 0, 45), -.09)
for i in range(3):
    box(BODY, (0, 21.9-3*i, 2.49), (3, 2, 1), 'vent', (-14, 0, 0))
    box(BODY, (0, 21.9-3*i, 2.98), (1, 1, 1), 'lamp', grow=-.18)
arm, leg = ARMS[-1], LEGS[1]
box(arm, (-6.14, 22.62, 0), (5, 4, 5), 'steel', grow=.12)
box(arm, (-6.56, 23.88, 0), (5, 2, 6), 'iron', (0, 0, 8), -.05)
box(arm, (-8.78, 22.12, 0), (1, 3, 4), 'steel', (0, 0, 11))
box(arm, (-9.21, 22.32, 0), (1, 2, 2), 'lamp', (45, 0, 0), -.16)
box(arm, (-6.14, 15.18, 0), (5, 4, 5), 'iron', grow=-.08)
box(arm, (-8.62, 15.56, 0), (1, 3, 3), 'vent')
box(arm, (-6, 15.41, -2.52), (3, 3, 1), 'steel', grow=-.07)
box(arm, (-6, 15.47, -3), (2, 1, 1), 'lamp', grow=-.16)
box(leg, (1.9, 6.85, -2.57), (3, 3, 1), 'steel', (0, 0, 45), -.03)
box(leg, (1.9, 6.85, -3.09), (2, 1, 1), 'lamp', grow=-.1)
box(leg, (4.27, 4.12, 0), (1, 6, 3), 'vent')
box(leg, (1.9, 1.12, -2.42), (4, 2, 2), 'iron', (-10, 0, 0), -.14)

model = 'agua'
# Cresta de vela, membranas radiales y dos aletas dorsales.
for i, h in enumerate((2, 3, 4, 3, 2)):
    box(HEAD, (0, 32+h*.45, -2.81+1.62*i), (1, h, 2), 'fin', (20+i*4, 0, 0), .03-i*.024)
for s in SIDES:
    box(HEAD, (4.57*s, 27.77, -.06), (1, 3, 2), 'scale', (0, s*16, s*8))
    for i, tilt in enumerate((28, 4, -23)):
        box(HEAD, ((5.27-.13*i)*s, 29.12-i*1.38, 1.54-i*.36), (1, 2, 5-i), 'fin',
            (tilt, 26*s, 7*s), -.07-i*.03)
        box(HEAD, ((5.62-.13*i)*s, 29.78-i*1.38, 1.36-i*.36), (1, 1, 6-i), 'aqua',
            (tilt, 26*s, 7*s), -.23)
    for i in range(2):
        box(HEAD, (4.54*s, 26.86-i*1.04, -2.64), (1, 1, 3), 'scale', (-13, 0, s*15), -.13)
        box(ARMS[s], (8.44*s, 16.73-i*1.87, 1.75-i*.41), (1, 2, 6-i), 'fin', (37, 16*s, 0), -.05-i*.05)
        box(ARMS[s], (8.7*s, 17.32-i*1.87, 1.65-i*.41), (1, 1, 6-i), 'aqua', (37, 16*s, 0), -.19)
    box(LEGS[s], (4.17*s, 3.39, 2), (1, 2, 4), 'fin', (48, 10*s, 0))
    box(BODY, (s*2.4, 22.83, -2.24), (3, 2, 1), 'scale', (0, 0, 22*s), -.09)
for i in range(2):
    box(BODY, (0, 20.86-i*3.47, 3.56), (1, 3, 5-i), 'fin', (-32, 0, 0), .04-i*.1)

model = 'lobo'
muzzle(25.57)
for s in SIDES:
    box(HEAD, (2.79*s, 33.48, -.82), (3, 3, 2), 'fur', (9, s*12, s*12), -.04)
    box(HEAD, (3.33*s, 35.05, -.47), (2, 2, 1), 'darkfur', (10, s*12, s*17), -.09)
    box(HEAD, (3.62*s, 36, -.31), (1, 1, 1), 'darkfur', (9, s*12, s*12), -.05)
    box(HEAD, (2.83*s, 33.57, -1.68), (1, 2, 1), 'inner', (10, s*12, s*12), -.05)
    for i in range(3):
        box(HEAD, ((4.66-.13*i)*s, 27.1-i*.99, -2.37+i*.67), (2, 2, 4-i),
            'fur' if i != 1 else 'muzzle', (-19, 18*s, -21*s), -.17+i*.055)
    box(BODY, (2.34*s, 22.56, -2.3), (3, 3, 2), 'fur', (12, 0, 30*s), -.11)
    box(BODY, (1.07*s, 21.43, -2.85), (2, 4, 1), 'muzzle', (10, 0, 25*s), -.12)
    box(ARMS[s], (6*s, 16.37, 0), (5, 3, 5), 'fur', grow=-.12)
    box(ARMS[s], (8.36*s, 17.45, .47), (1, 3, 3), 'darkfur', (20, 0, s*17))
    claws(s, 12.17, 2)
    box(LEGS[s], (4.11*s, 4.17, .33), (1, 3, 3), 'fur', (20, 0, s*17))
    box(LEGS[s], (1.9*s, 1.02, -2.26), (4, 2, 2), 'darkfur', (-9, 0, 0), -.14)
box(BODY, (0, 13.77, 3.57), (3, 3, 4), 'darkfur', (13, 0, 0))
box(BODY, (0, 13.22, 6.85), (4, 4, 5), 'fur', (-22, 0, 0), -.12)
box(BODY, (0, 11.39, 9.91), (3, 3, 4), 'muzzle', (-39, 0, 0))
box(BODY, (0, 9.59, 11.42), (2, 2, 3), 'chin', (-56, 0, 0), -.12)

model = 'canibal'
# La media máscara se abre en una mandíbula dentada. Los brotes siguen recogidos.
box(HEAD, (4.48, 28.27, -2.46), (1, 4, 4), 'chitin', (19, 0, 0))
box(HEAD, (4.91, 28.7, -1.96), (1, 1, 5), 'vein', (-31, 0, 0), -.12)
box(HEAD, (4.57, 26.31, -1.39), (1, 2, 4), 'chitin', (23, 0, 0), -.08)
box(HEAD, (2.52, 24.94, -4.55), (4, 2, 1), 'ink', (0, -6, 8))
for i in range(4):
    box(HEAD, (.91+i, 25.24+i*.1, -5.02+i*.1), (1, 1+i%2, 1), 'ivory', (8, -6, 7), -.14)
    box(HEAD, (4.51, 25.24+i*.31, -3.72+i*.95), (1, 1, 1), 'ivory', (32, 0, 0), -.12)
box(ARMS[1], (6.6, 22.95, .15), (4, 3, 5), 'chitin', (0, 0, -16), .09)
for i in range(3):
    box(ARMS[1], (8.27, 22.85-i*1.14, .28), (1, 1, 5-i), 'vein', (16, 0, -17), -.12)
    box(ARMS[1], (4.94+i*1.17, 12.17, -2.12), (1, 2, 1), 'ink', (-14, 0, 0), -.08)
box(ARMS[1], (6, 13.97, 0), (5, 2, 5), 'chitin', grow=-.11)
for s in SIDES:
    box(BODY, (s*2.39, 17.5, 2.71), (3, 7, 2), 'chitin', (8, 0, s*4))
    box(BODY, (s*2.63, 20.86, 3.01), (2, 4, 2), 'vein', (17, 0, s*19), -.13)
    for i in range(4):
        box(BODY, (s*(2.45+.19*i), 19.7-i*1.41, 3.78+.22*i), (2, 2, 2),
            'vein' if i%2 else 'chitin', (-12, 0, -s*9), .19-.07*i)
    box(BODY, (s*2.9, 15.69, 4.85), (1, 2, 1), 'ruby', (25, 0, s*24), -.03)

# Los pares se pueden combinar en cualquier orden. El corazón siempre por delante del forro.
model = 'ojo_rapaz'
box(HEAD, (2.51, 27.47, -4.59), (4, 4, 1), 'hide', (0, 0, 9), -.08)
box(HEAD, (2.24, 27.43, -5.04), (3, 3, 1), 'iris', grow=-.14)
box(HEAD, (2.27, 29, -5.04), (4, 1, 1), 'fur', (0, 0, 12), -.11)
for i in range(3):
    box(HEAD, (4.65, 28.85-i*1.15, -2.55+i*.35), (1, 1, 5-i), 'gold', (15, 9, 0), -.12)

model = 'hocico_injertado'
muzzle(25.47)
for s in SIDES:
    box(HEAD, (s*2.33, 25.41, -4.74), (1, 2, 1), 'hide', (0, 0, 21*s), -.05)

for s in SIDES:
    model = 'garras'
    box(ARMS[s], (6*s, 14.15, 0), (5, 4, 5), 'fur', grow=-.07)
    box(ARMS[s], (6*s, 16.53, 0), (5, 1, 5), 'hide', grow=.04)
    claws(s, 11.81, 3)
    box(ARMS[s], (8.46*s, 13.44, -.72), (1, 2, 1), 'ivory', (-28, 0, 12*s), -.06)

    model = 'tendones'
    for i in range(3):
        box(ARMS[s], (6*s, 21.61-i*3.48, -2.38), (5, 1, 1), 'sinew', (0, 0, 26*s), .08)
        box(ARMS[s], (8.38*s, 21.69-i*3.48, 0), (1, 1, 5), 'sinew', (-26, 0, 0), .04)
        box(ARMS[s], (6*s, 21.64-i*3.48, 2.38), (5, 1, 1), 'sinew', (0, 0, -26*s), .06)
    box(ARMS[s], (8.54*s, 14.26, -.8), (1, 3, 2), 'hide', (-23, 0, 0))

    model = 'corvejones'
    box(LEGS[s], (1.9*s, 5.42, 2.59), (3, 5, 2), 'fur', (-24, 0, 0))
    box(LEGS[s], (1.9*s, 3.17, 2.74), (3, 4, 2), 'darkfur', (27, 0, 0), -.12)
    box(LEGS[s], (4.18*s, 5.26, 1.31), (1, 2, 5), 'ivory', (24, 0, 0))
    box(LEGS[s], (1.9*s, 4.58, -2.31), (3, 4, 1), 'fur', (-8, 0, 0))
    box(LEGS[s], (1.9*s, 1.32, -2.43), (4, 2, 2), 'darkfur', (-16, 0, 0), -.09)

    model = 'almohadillas'
    box(LEGS[s], (2.19*s, 1.72, .12), (4, 3, 5), 'chin', grow=.12)
    box(LEGS[s], (2.2*s, .38, .11), (4, 1, 5), 'pad', grow=.09)
    for i in (-1, 0, 1):
        box(LEGS[s], (2.11*s+i*1.29, .98, -2.73+abs(i)*.27), (1, 2, 2), 'pad', (-7, 0, 0), .06)

    model = 'forro_cuero'
    for i in range(3):
        box(BODY, (s*2.11, 21.76-i*2.67, -2.42), (4, 3, 1), 'hide', (8, 0, 10*s), -.07-i*.02)
    box(BODY, (s*2, 18.06, 2.45), (3, 8, 1), 'hide', (0, 0, s*3))

    model = 'forro_escamas'
    for i in range(4):
        box(BODY, (s*2.14, 22.38-i*2.34, -2.41), (4, 3, 1), 'copper', (13, 0, s*13), -.09-i*.014)
        box(BODY, (s*1.99, 22.37-i*2.33, 2.4), (4, 3, 1), 'copper', (-15, 0, s*12), -.1-i*.016)

model = 'corazon_alfa'
box(BODY, (0, 19.58, -2.94), (4, 4, 1), 'bronze', (0, 0, 45))
box(BODY, (0, 19.77, -3.51), (3, 3, 1), 'amber', (0, 0, 45))
for s in SIDES:
    box(BODY, (s*1.39, 20.82, -3.32), (2, 2, 1), 'amber', (0, 0, s*12), -.1)

model = 'glandula'
box(BODY, (1, 18, -2.96), (4, 4, 1), 'moss', (0, 0, 24))
box(BODY, (1.21, 18.24, -3.47), (3, 3, 1), 'acid', (0, 0, 16), -.1)
for i in range(3):
    box(BODY, (-.41-i*.72, 19.57+i*.89, -3.09), (1, 2, 1), 'moss', (0, 0, -39), -.14+i*.03)
