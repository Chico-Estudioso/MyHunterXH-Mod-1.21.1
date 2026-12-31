"""Cinco pares por raza. El material y la silueta siguen los dibujos de race_pieces/generar.py."""
from collections import defaultdict
from functools import partial
from relieves import ARMS, LEGS, HEAD, BODY, SIDES, box

PIECES = defaultdict(list)


def piece(name):
    return partial(box, target=PIECES[name])


def jewel(add, at, rim, core, tilt=45):
    x, y, z = at
    add(BODY, at, (3,3,1), rim, (0,0,tilt), .12)
    add(BODY, (x,y,z-.48), (2,2,1), core, (0,0,tilt), -.02)


def cuff(add, s, y, mat, tilt=0, grow=0):
    add(ARMS[s], (6*s,y,0), (5,1,5), mat, (0,0,s*tilt), grow)


def pointed(add, bone, x, y, z, tall, mat, tilt):
    add(bone, (x,y,z), (1,tall,1), mat, (0,0,tilt), -.12)


# Vampiro. Pulso junto a las sienes o diadema roja con una gota clara.
pulse, whisper = piece('latido_ajeno'), piece('susurro')
thirst, clot = piece('sed_vieja'), piece('coagulo')
skin, reserve = piece('piel_curtida'), piece('reserva_honda')
wing, mist = piece('alas'), piece('pie_niebla')
cold, thick = piece('sangre_fria'), piece('sangre_espesa')
for s in SIDES:
    pulse(HEAD, (4.38*s,28,-3.04), (1,3,2), 'velvet', (12,0,s*6), .11)
    pulse(HEAD, (4.93*s,28.16,-3.1), (1,2,2), 'ruby', (45,0,0), -.12)
    for i in range(2):
        pointed(pulse, HEAD, (3.86-i*.68)*s, 28.36+i*.55, -4.58-.08*i, 2, 'scarlet', (32-65*i)*s)
    whisper(HEAD, (2.31*s,30.49,-4.55), (4,1,1), 'scarlet', (0,0,-13*s), -.04)
    whisper(HEAD, (4.51*s,30.24,0), (1,1,9), 'velvet', (5,0,0), -.07)
    for i in range(3):
        pointed(thirst, ARMS[s], (6.28-.45*(i%2))*s, 21.64-2*i, -2.44-.08*(i%2), 3, 'scarlet', (23 if i%2 else -23)*s)
    thirst(ARMS[s], (6*s,16.62,-2.61), (2,2,1), 'ruby', (0,0,45), -.07)
    for i in (-1,1):
        thirst(ARMS[s], (6*s+i,12.41,-2.18), (1,2,1), 'vein', (-18,0,i*6), -.14)
    clot(ARMS[s], (6*s,14.4,0), (5,5,5), 'blood', grow=-.07)
    clot(ARMS[s], (8.57*s,16.22,-.1), (2,5,3), 'vein', (16,0,11*s), -.09)
    clot(ARMS[s], (6*s,15.92,-2.72), (3,4,1), 'blood', (4,0,16*s))
    clot(ARMS[s], (6.2*s,16.61,-3.19), (1,2,1), 'ruby', (0,0,24*s))
    for i in range(3):
        skin(BODY, (2.12*s,20.18-2.67*i,-2.48), (4,2,1), 'leather', (7,0,8*s), .02*i)
        skin(BODY, (1.97*s,20.51-2.68*i,2.38), (3,2,1), 'leather', (-9,0,-10*s))
    # Viales a ambos lados del broche, botella de reserva a la espalda.
    reserve(BODY, (3*s,17.92,-2.93), (2,5,2), 'phial', grow=-.12)
    reserve(BODY, (3*s,20.65,-2.93), (2,1,2), 'glass', grow=-.05)
    reserve(BODY, (3*s,21.39,-2.93), (1,1,1), 'hide')
    wing(LEGS[s], (4.28*s,8.12,1.19), (1,6,2), 'scarlet', (15,0,s*15))
    for i in range(3):
        wing(LEGS[s], ((4.99+i*.78)*s,7.88+i*.58,2.02+i*1.52), (1,6-i,3), 'membrane',
             (19,26*s,16*s), -.04*i)
        wing(LEGS[s], ((5.21+i*.78)*s,10.43+i*.09,2.45+i*1.52), (1,1,3), 'scarlet',
             (5,26*s,0), -.1)
    for i in range(3):
        mist(LEGS[s], ((2.34+.1*i)*s,1.22+i*1.39,-.21), (4,1,6-i), 'fog', (-7-i*4,0,s*(6+i*5)), .04-i*.04)
    mist(LEGS[s], (4.34*s,4.59,1.51), (1,4,2), 'fog', (32,0,s*18), -.11)
    cold(BODY, (s*1.62,18.42,-3.38), (1,4,1), 'frost', (0,0,s*32), -.11)
    pointed(thick, BODY, 1.18*s, 17.12+.48*s, -3.49, 4, 'blood', -9*s)
whisper(HEAD, (0,30.15,-4.71), (2,2,1), 'ruby', (0,0,45))
whisper(HEAD, (0,30.1,-5.22), (1,1,1), 'pearl', (0,0,45), -.07)
reserve(BODY, (0,17.67,2.99), (4,6,2), 'phial')
reserve(BODY, (0,20.89,3.01), (3,1,2), 'glass', grow=.04)
reserve(BODY, (0,21.7,3.01), (2,1,1), 'hide')
jewel(cold, (0,19.36,-3.74), 'indigo', 'frost')
jewel(thick, (0,19.53,-3.61), 'blood', 'ruby', 12)
pointed(thick, BODY, -.22, 16.35, -3.59, 5, 'vein', 3)

# Autómata. Las piezas mecánicas dejan libre la lente central cuando no se cambia.
visor, radar = piece('visor'), piece('rastreador')
drill, cable = piece('taladro_brazo'), piece('cable_largo')
armor, cargo = piece('blindaje'), piece('bodega_torso')
springs, tracks = piece('muelles'), piece('orugas_pie')
dynamo, coil = piece('dinamo_nucleo'), piece('pararrayos_nucleo')
visor(HEAD, (0,27.43,-4.89), (9,3,1), 'iron')
visor(HEAD, (0,27.43,-5.34), (7,1,1), 'lamp', grow=-.06)
visor(HEAD, (-2.47,27.43,-5.79), (1,1,1), 'pearl', grow=-.18)
radar(HEAD, (4.93,28,.32), (1,5,5), 'steel', grow=.12)
radar(HEAD, (5.51,28,.32), (1,4,4), 'radar', grow=-.08)
radar(HEAD, (4.81,30.55,.65), (1,4,1), 'iron', (9,0,5), -.12)
radar(HEAD, (5,32.73,.98), (1,1,1), 'ruby', grow=.04)
radar(HEAD, (4.63,28.01,-3.5), (1,1,4), 'signal')
cuff(drill, -1, 19.24, 'hazard', grow=.12)
cuff(drill, 1, 15.43, 'iron', grow=-.06)
drill(ARMS[-1], (-6,13.43,0), (5,3,5), 'iron', grow=.12)
cuff(drill, -1, 12.47, 'hazard', grow=.18)
for i in range(4):
    drill(ARMS[-1], (-6,11.44-i*1.14,0), (4-i,1,4-i), 'steel', (0,16+i*26,0), .1)
for s in SIDES:
    visor(HEAD, (4.61*s,27.43,-3.42), (1,2,3), 'steel', grow=-.08)
    for i in range(3):
        cable(ARMS[s], (6*s,20.45-i*2.85,0), (5,1,5), 'wire', (8,0,s*12), .17+i*.02)
    cuff(cable, s, 13.03, 'iron', grow=.15)
    cable(ARMS[s], (6*s,12.05,0), (2,1,2), 'lamp', grow=-.03)
    armor(BODY, (2.85*s,21.12,-2.74), (3,5,1), 'steel', (7,0,-8*s))
    armor(BODY, (2.45*s,20.44,2.47), (3,6,1), 'steel', (-6,0,-6*s))
    cargo(BODY, (3.43*s,17.97,-2.65), (1,8,1), 'iron')
    cargo(BODY, (2.77*s,17.48,3.58), (1,9,2), 'steel')
    springs(LEGS[s], (2.25*s,9.52,0), (4,2,5), 'iron', grow=.09)
    springs(LEGS[s], (2.24*s,1.54,0), (4,2,5), 'steel', grow=.03)
    for i in range(3):
        springs(LEGS[s], (2.29*s,7.58-i*2.04,0), (4,1,5), 'gold', (9,0,5*s), .08+i*.01)
    tracks(LEGS[s], (2.21*s,1.78,0), (4,3,7), 'tread', grow=.14)
    tracks(LEGS[s], (2.25*s,3.28,0), (4,1,6), 'hazard', grow=.07)
    for i in (-1,1):
        tracks(LEGS[s], (4.4*s,1.59,1.73*i), (1,2,2), 'steel', (45,0,0), -.05)
    dynamo(BODY, (1.84*s,19.38,-3.57), (1,3,1), 'gold', (0,0,s*15))
    coil(BODY, (1.46*s,19.19,-3.49), (1,7,1), 'iron')
for i in range(2):
    armor(BODY, (0,17.16-i*2.59,-2.59), (7-i,3,1), 'steel', (9,0,0), -.03-.04*i)
    armor(BODY, (0,16.36-i*2.34,2.52), (7-i,2,1), 'iron', (-8,0,0))
    cargo(BODY, (0,16.63-i*2.38,4.19), (5,2,1), 'vent')
cargo(BODY, (0,17.69,3.1), (6,9,2), 'iron')
cargo(BODY, (0,20.16,4.16), (4,2,1), 'hazard')
cargo(BODY, (0,15.47,-2.66), (6,4,1), 'steel')
cargo(BODY, (0,15.72,-3.22), (2,2,1), 'gold')
jewel(dynamo, (0,19.4,-3.99), 'bronze', 'sun')
for i in range(4):
    coil(BODY, (0,21.71-1.6*i,-3.91), (4,1,1), 'wire', grow=.06)
    coil(BODY, ((.28 if i%2 else -.28),21.69-1.58*i,-4.36), (1,2,1), 'lamp', (0,0,(-1)**i*28), -.12)

# Gente del agua. Las corrientes se leen por la forma de la espuma, del hielo o de las hojas.
deep, well = piece('agua_abisal'), piece('agua_cenote')
river, ocean = piece('agua_rio'), piece('agua_mar')
rain, thaw = piece('agua_lluvia'), piece('agua_deshielo')
rapids, marsh = piece('agua_rapidos'), piece('agua_pantano')
hot, spring = piece('agua_termal'), piece('agua_manantial')
for s in SIDES:
    deep(HEAD, (2.43*s,28.46,-4.59), (4,1,1), 'abyss', (0,0,9*s), -.04)
    deep(HEAD, (3.91*s,27.26,-4.58), (1,3,1), 'indigo', (0,0,s*7), -.08)
    deep(HEAD, (3.73*s,26.24,-4.88), (1,1,1), 'frost', (0,0,45), -.08)
    deep(HEAD, (4.71*s,28.18,-2.61), (1,2,2), 'abyss', (40,0,0))
    well(HEAD, (2.56*s,30.77,-4.62), (4,1,1), 'jade', (0,0,10*s))
    well(HEAD, (3.59*s,31.29,-4.54), (1,3,1), 'mint', (11,0,s*32), -.08)
    well(HEAD, (4.47*s,30.34,.1), (1,1,9), 'jade', (-6,0,0))
    for i in range(3):
        river(ARMS[s], (6*s,21.21-i*3.1,-2.41), (4,1,1), 'river', (0,0,s*(19-i*18)), .06)
        river(ARMS[s], (6*s,21.47-i*3.1,2.38), (4,1,1), 'river', (0,0,-s*16))
        river(ARMS[s], (8.47*s,21.91-i*3.21,-.47), (1,1,4), 'frost', (21,0,0), -.06)
    ocean(ARMS[s], (6*s,15.92,0), (5,6,5), 'sea', grow=-.12)
    cuff(ocean,s,18.75,'foam',-12)
    ocean(ARMS[s], (7.21*s,19.61,-2.45), (2,1,1), 'foam', (0,0,s*29))
    ocean(ARMS[s], (6.85*s,20.23,-2.39), (1,1,1), 'aqua', (0,0,45))
    for i in range(3):
        x = (3.41 - .59*(i%2))*s
        pointed(rain, BODY, x, 22.09-3.63*i+.46*s, -2.54, 2, 'rain', -13*s)
        rain(BODY, (x,21.44-3.63*i+.46*s,-2.75), (1,1,1), 'frost', (0,0,45), -.14)
        pointed(rain, BODY, x, 21.29-3.63*i-.51*s, 2.45, 2, 'rain', 11*s)
    thaw(BODY, (2.45*s,22.64,-2.48), (4,2,1), 'ice', (0,0,s*12))
    thaw(BODY, (2.42*s,22.48,2.46), (4,3,1), 'ice', (0,0,s*10))
    for i in range(2):
        pointed(thaw, BODY, (3.36-i*1.41)*s, 20.86+.44*i, -2.66, 5-i*2, 'ice', s*(9-i*18))
        pointed(thaw, BODY, (3.33-i*1.34)*s, 20.41+.34*i, 2.64, 4-i, 'frost', s*(8-i*22))
        rapids(LEGS[s], ((4.34+i*.31)*s,5.75-i*2.39,1.42), (1,2,6-i), 'foam', (43,16*s,0), -.07-i*.02)
        rapids(LEGS[s], (2.18*s,7.23-3.25*i,-2.47), (4,1,1), 'frost', (0,0,32*s))
    rapids(LEGS[s], (2.23*s,1.34,-2.2), (4,2,2), 'river', (-19,0,0), -.11)
    marsh(LEGS[s], (2.26*s,2.61,0), (4,4,5), 'swamp', grow=.04)
    for i in (-1,1):
        marsh(LEGS[s], ((2.42+.88*i)*s,4.76,-2.58), (1,3,1), 'leaf', (13,0,33*i*s))
    marsh(LEGS[s], (2.45*s,5.39,-2.88), (1,1,1), 'petal', (0,0,45), .15)
    hot(BODY, (1.63*s,20.31,-3.04), (1,3,1), 'heat', (0,0,s*23), -.12)
    spring(BODY, (2.09*s,18.88,-3.12), (1,1,1), 'mint', (0,0,45))
well(HEAD, (0,30.43,-4.69), (2,2,1), 'mint', (0,0,45))
well(HEAD, (0,30.48,-5.17), (1,1,1), 'pearl', (0,0,45), -.08)
jewel(hot, (0,18.97,-3.04), 'heat', 'sun', 21)
jewel(spring, (0,18.87,-3.09), 'jade', 'mint')
spring(BODY, (0,21.42,-3.15), (1,2,1), 'aqua', grow=-.09)
spring(BODY, (0,16.51,-3.12), (1,1,1), 'pearl', (0,0,45), -.03)

# Lobo. Cuero y hueso en los trofeos, pelo más claro que el de la raza.
snout, ears = piece('hocico'), piece('orejas')
paw, fang = piece('zarpas'), piece('colmillo')
pelt, scars = piece('pelaje'), piece('cicatrices')
hocks, stalk = piece('patas'), piece('acecho')
moon, pack = piece('luna_colgante'), piece('manada_colgante')
for s in SIDES:
    snout(HEAD, (4.51*s,30.51,0), (1,1,9), 'strap')
    snout(HEAD, (2.36*s,30.62,-4.61), (4,1,1), 'strap', (0,0,s*4))
    pointed(snout, HEAD, 1.65*s,30.27,-5.05,2,'ivory',s*16)
    snout(HEAD, (1.73*s,25.86,-6.12), (1,1,1), 'war', (0,0,27*s), -.09)
    ears(HEAD, (4.44*s,30.41,.4), (2,4,3), 'mane', (14,0,14*s), -.06)
    ears(HEAD, (5.16*s,31.68,.78), (1,4,2), 'mane', (12,0,27*s), -.08)
    ears(HEAD, (4.91*s,29.61,-1.06), (1,2,1), 'gold', (0,0,7*s))
    ears(HEAD, (4.78*s,28.47,-1.27), (1,1,1), 'amber', (0,0,45), .05)
    paw(ARMS[s], (6*s,14.61,0), (5,3,5), 'strap', grow=.11)
    for i in (-1,1):
        paw(ARMS[s], (6*s+i,12.77,-2.87), (1,4,1), 'ivory', (-19,0,i*7), -.05)
        paw(ARMS[s], (6*s+i,14.77,-2.63), (1,1,1), 'gold', (0,0,45), -.08)
    for i in range(2):
        y = 20.46-4*i
        cuff(fang,s,y,'strap',s*4,.09)
        pointed(fang, ARMS[s], 5.04*s,y-1.09,-2.72,3,'ivory',-13*s)
        pointed(fang, ARMS[s], 7.03*s,y-.7,-2.73,2,'ivory',12*s)
        fang(ARMS[s], (8.75*s,y-.82,0), (1,2,1), 'ivory', (12,0,0), -.08)
    pelt(BODY, (3.12*s,21.8,-2.69), (3,4,2), 'mane', (7,0,21*s), -.06)
    pelt(BODY, (2.46*s,20.49,2.72), (3,7,2), 'mane', (-8,0,13*s), -.04)
    pelt(BODY, (1.03*s,19.52,3.31), (2,8,1), 'fur', (-9,0,9*s), -.05)
    hocks(LEGS[s], (1.9*s,4.28,-2.66), (2,5,1), 'ivory', (-7,0,s*7))
    hocks(LEGS[s], (2.22*s,4.41,0), (4,1,6), 'strap', (0,0,s*6), .06)
    for i in (-1,1):
        hocks(LEGS[s], (1.9*s+.98*i,1.16,-3.06), (1,2,2), 'ivory', (-19,0,i*5), -.12)
    stalk(LEGS[s], (2.21*s,2.16,-.48), (4,4,6), 'suede', grow=.09)
    for i in range(2):
        stalk(LEGS[s], (2.28*s,2.15+i*1.99,-.42), (4,1,6), 'cord', (6,0,(10-i*20)*s), .15)
    for necklace in (moon, pack):
        necklace(BODY, (2.01*s,21.21,-3.49), (1,5,1), 'cord', (0,0,s*33), -.18)
    for i in range(2):
        pointed(pack, BODY, s*(2.49-i*1.46),19.71-i*1.37,-3.91,3,'ivory',-s*13)
snout(HEAD, (0,30.51,-4.81), (2,1,1), 'war')
pelt(BODY, (0,18.09,-3.19), (1,10,1), 'strap', (0,0,-43), -.08)
pelt(BODY, (.18,17.87,-3.61), (2,2,1), 'ivory', (0,0,9), -.12)
for i in range(3):
    scars(BODY, (.55,21.04-2.65*i,-3.05+i*.17), (1,6,1), 'scar', (0,0,46), -.18)
    pointed(scars, BODY, 1.95*i-1.97,22.65,-3.33,2,'ivory',9)
for i in range(2):
    scars(BODY, (0,20.46-i*3.76,2.41), (1,7,1), 'scar', (0,0,48), -.11)
moon(BODY, (0,18,-3.89), (4,4,1), 'moon', grow=-.14)
pack(BODY, (0,18.54,-4.15), (1,2,1), 'amber', grow=.02)


# Caníbal. Media cara y brotes siguen siendo de la raza. La segunda boca va en el vientre.
red, scent = piece('ojo_rojo'), piece('olfato_sangre')
long_arms, jaws = piece('brazos_largos'), piece('mandibula_ancha')
crust, callus = piece('costra_negra'), piece('callo')
sinew, step = piece('tendon'), piece('paso_caza')
belly, gall = piece('segundo_estomago'), piece('hiel')
for s in SIDES:
    red(HEAD, (2.24*s,27.47,-4.73), (4,2,1), 'ink', (0,0,s*13), .04)
    red(HEAD, (2.14*s,27.49,-5.22), (2,1,1), 'ember', (0,0,9*s), -.04)
    pointed(red, HEAD, 3.64*s,26.67,-4.86,2,'vein',12*s)
    scent(HEAD, (2.13*s,25.79,-4.95), (4,1,1), 'ink', (0,0,-12*s))
    scent(HEAD, (.52*s,26.16,-5.48), (1,1,1), 'ruby', (0,0,s*16), -.13)
    for i in range(2):
        scent(HEAD, (4.72*s,26.48,i*1.63-2.41), (1,2,1), 'scarlet', (25,0,0), -.06)
    for i in range(3):
        cuff(long_arms,s,20.05-3.1*i,'vein',-6+i*5,.04)
    long_arms(ARMS[s], (6*s,11.38,.21), (4,3,4), 'ink', (8,0,0), .13)
    long_arms(ARMS[s], (6*s,10.18,.06), (4,1,4), 'scarlet', (10,0,0), .17)
    for i in (-1,1):
        long_arms(ARMS[s], (6*s+i,9.12,-.63), (1,3,2), 'chitin', (-23,0,i*11), -.05)
    jaws(ARMS[s], (6*s,16.04,-.11), (5,4,5), 'ink', grow=.08)
    jaws(ARMS[s], (6*s,16.22,-2.61), (4,2,1), 'blood')
    jaws(ARMS[s], (8.54*s,16.25,-.25), (1,2,4), 'blood')
    for i in range(4):
        pointed(jaws, ARMS[s], 4.44*s+i*s,16.24+(-1)**i*.46,-3.11,2,'ivory',(-1)**i*8)
        jaws(ARMS[s], (8.99*s,16.23-(-1)**i*.41,i-1.82), (1,1,1), 'ivory', (27,0,0), -.11)
    for i in range(3):
        crust(BODY, (2.11*s,21.82-3.07*i+.33*s,-2.56), (4,3,1), 'chitin', (11,0,s*17), -.06*i)
        callus(BODY, (2.05*s,21.32-3.01*i,-2.56), (4,3,1), 'callus', (5,0,-s*4), -.07-i*.02)
        callus(BODY, (2.05*s,21.32-3.01*i,2.46), (4,3,1), 'callus', (-5,0,-s*4), -.07-i*.02)
    for i in (-1,1):
        pointed(sinew, LEGS[s], 1.99*s+i*.89,5.84,-2.46,8-i,'muscle',i*6)
        pointed(sinew, LEGS[s], 1.99*s+i*.91,5.64,2.44,7,'blood',-i*8)
    sinew(LEGS[s], (2.23*s,1.63,0), (4,1,5), 'sinew', grow=.06)
    step(LEGS[s], (2.22*s,2.18,-.34), (4,4,6), 'ink', grow=.05)
    step(LEGS[s], (2.23*s,.49,-.32), (4,1,6), 'scarlet', grow=.08)
    step(LEGS[s], (4.3*s,4.41,1.16), (1,4,2), 'chitin', (23,0,s*14))
    step(LEGS[s], (1.93*s,1.47,-3.13), (3,1,1), 'vein', (0,0,s*12))
    gall(BODY, (1+1.6*s,17.39,-3.29), (1,4,1), 'bile', (0,0,s*23), -.11)
scent(HEAD, (0,26.01,-4.94), (2,1,1), 'chitin', grow=.09)
for i in range(3):
    pointed(crust, BODY, -.82+.77*i,21.43-1.76*i,-3.14+.07*i,3,'ember',-32+17*i)
    pointed(crust, BODY, .8-.76*i,21.48-1.74*i,2.45+.06*i,3,'vein',36-16*i)
belly(BODY, (0,15.92,-3.12), (7,5,1), 'ink', grow=.07)
belly(BODY, (0,15.94,-3.61), (5,3,1), 'blood')
belly(BODY, (0,15.9,-4.03), (2,1,1), 'ember', grow=-.14)
for i in range(6):
    pointed(belly, BODY, i-2.5,17.42+.26*(i%2),-4.1,2,'ivory',(-1)**i*8)
    belly(BODY, (i-2.5,14.61-.23*(i%2),-4.15), (1,1,1), 'ivory', (0,0,(-1)**i*12), -.09)
jewel(gall, (1,16.85,-3.39), 'bile', 'sulfur', 27)
gall(BODY, (-.79,18.75,-3.42), (1,2,1), 'sulfur', (0,0,-37), -.03)
