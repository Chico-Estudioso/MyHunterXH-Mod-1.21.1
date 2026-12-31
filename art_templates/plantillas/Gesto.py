# PLANTILLA · Un gesto del jugador, cargado o rápido: copia UNO.
# Sale de: art_templates/player_animations/generar.py · palm (cargado) y guard (rápido)
# Va en:   art_templates/player_animations/generar.py: el cuerpo, con los demás add o quick; los brazos, con los demás fadd o fquick
# Guía:    docs/AMPLIAR-EL-MOD.md. Lo marcado con ◆ se cambia. Este archivo no se ejecuta: está para copiarlo.
#
# Antes, su línea en hatsu/CastFocus.java, LA ÚLTIMA (por la red viaja su número de orden):
#     cargado:  MI_GESTO("mi_gesto")        rápido:  MI_GESTO("mi_gesto", 5)     el 5 es el tick en que sale el golpe
#
# P: el cuerpo entero. r y l, dónde está cada mano, en píxeles: x negativa es su derecha, y crece hacia abajo (el suelo, 24), z negativa es delante.
# H: solo los brazos, vistos desde los ojos: (hombro, mano, giro).
# Cada paso es (segundo, postura, cómo llega). N y OFF son el cuerpo y los brazos sin gesto: se empieza y se acaba en ellos.

# ✂ A · CARGADO, el cuerpo
# ◆ qué es, en una frase
c1=P(waist=(6,-16,0),r=(-3.4,2.6,-11.5),l=(-2.4,4.6,-6.6),rl=(18,0,3),ll=(-18,0,-3),rpos=(0,-.7,0))   # ◆ cargando
kick=P(waist=(-6,2,0),r=(-4,-2.6,-10),l=(2,3.4,-7),rl=(22,0,3),ll=(-12,0,-3),rpos=(0,-.9,1))         # ◆ al soltar
add('mi_gesto',clip([(0,N,'linear'),(.3,c1,'easeOutBack')],.3),
           clip([(0,c1,'linear'),(.07,kick,'easeOutCubic'),(.45,c1,'easeInOutSine')],.45),
           clip([(0,c1,'linear')],.05))   # el tercero, solo si lo usa uno de los que se mantienen
# ✂ A · CARGADO, los brazos en primera persona
c=H(r=(S(-9,8,-2),S(-3.4,2.8,-13.5),-10),l=(S(10,11,0),S(-1.6,6,-9.5),20))   # ◆
k=H(r=(S(-9,7,1),S(-4.4,-1.2,-9.5),-10),l=(S(10,12,1),S(2.4,8,-8),20))      # ◆
fadd('mi_gesto',[(0,OFF,'linear'),(.28,c,'easeOutBack')],[(0,c,'linear'),(.06,k,'easeOutCubic'),(.2,c,'easeInOutSine'),(.42,OFF,'easeInCubic')],[(0,c,'linear')])

# ✂ B · RÁPIDO, el cuerpo. La postura del golpe (u) llega en el tick que dice CastFocus: 5 ticks son 0,25 s
c=P(waist=(16,0,0),r=(3.6,2.6,-7),l=(-3.6,3.6,-7.6),rl=(18,0,4),ll=(-20,0,-4),rpos=(0,-1.4,0),head=(8,0,0))   # ◆ el impulso
u=P(waist=(-8,0,0),r=(-12,6,-4.4),l=(12,6,-4.4),rl=(8,0,9),ll=(-8,0,-9),rpos=(0,-.9,0),head=(-6,0,0))         # ◆ el golpe
quick('mi_gesto',(0,c,'linear'),(.14,c,'linear'),(.25,u,'easeOutBack'),(.4,u,'linear'),(.62,N,'easeInOutSine'))
# ✂ B · RÁPIDO, los brazos en primera persona
c=H(r=(S(-11,9,-2),S(3.4,2.6,-10.6),-30),l=(S(11,10,-2),S(-3.4,4,-11.6),30))   # ◆ el impulso
u=H(r=(S(-11,11,0),S(-11,2.6,-11),20),l=(S(11,11,0),S(11,2.6,-11),-20))        # ◆ el golpe
fquick('mi_gesto',(0,c,'linear'),(.14,c,'linear'),(.25,u,'easeOutBack'),(.38,u,'linear'),(.6,OFF,'easeInCubic'))
