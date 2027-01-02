"""Las animaciones del jugador al juntar y soltar aura. Escribe los dos archivos de player_animations/:

    python3 art_templates/player_animations/generar.py [carpeta]

Las posturas se dicen por dónde está cada mano, en píxeles del modelo (x: la derecha del jugador es negativa; y: hacia abajo, el
suelo está en 24; z: delante es negativo), y de ahí salen los giros. Los archivos se abren con Blockbench.
"""
import json, math, os, sys
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
OUT=sys.argv[1] if len(sys.argv)>1 else os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../src/main/resources/assets/myhunterxh/player_animations')
from comun import mat, P, clip, unwrap, spin
A={}
def add(name,charge,release,channel=None):
    A[name+'.charge']=unwrap(charge); A[name+'.release']=unwrap(release)
    if channel: A[name+'.channel']=unwrap(channel)

N=P(r=(-6.5,11,0),l=(6.5,11,0))
# puño: el puño atrás, en la cadera, y la otra mano encima
c0=P(waist=(6,20,0),r=(-7,9,-2),l=(-1,8,-5),rl=(10,0,4),ll=(-12,0,-4),rpos=(0,-0.5,0))
c1=P(waist=(16,46,0),r=(-6.2,10.6,5.2),l=(-7.6,8.8,-.6),rl=(32,0,6),ll=(-30,0,-6),rpos=(0,-1.8,0),head=(4,0,0))
rel=P(waist=(10,-42,0),r=(-1,2.5,-13.5),l=(7.5,9,4.5),rl=(38,0,3),ll=(-38,0,-3),rpos=(0,-2.4,-2.5))
rel2=P(waist=(6,-24,0),r=(-2,4,-11.5),l=(7,9.5,2),rl=(24,0,3),ll=(-24,0,-3),rpos=(0,-1.2,-1.2))
add('fist',clip([(0,N,'linear'),(.16,c0,'easeInOutSine'),(.42,c1,'easeOutBack')],.42),
           clip([(0,c1,'linear'),(.09,rel,'easeOutCubic'),(.3,rel,'linear'),(.55,rel2,'easeInOutSine')],.55))
# dos palmas: la bola se junta al costado y sale con las dos manos
c0=P(waist=(4,14,0),r=(-5,8,-6),l=(-1,6,-8),rl=(8,0,3),ll=(-10,0,-3))
c1=P(waist=(12,40,0),r=(-8.6,11,-.6),l=(-7.2,5,-2.8),rl=(28,0,6),ll=(-26,0,-6),rpos=(0,-1.5,0),head=(3,0,0))
rel=P(waist=(14,-4,0),r=(-2.6,4.6,-13),l=(2.6,4.6,-13),rl=(34,0,4),ll=(-32,0,-4),rpos=(0,-2,-1.5))
rel2=P(waist=(4,0,0),r=(-3,5,-11),l=(3,5,-11),rl=(20,0,3),ll=(-20,0,-3),rpos=(0,-.8,0))
add('palms',clip([(0,N,'linear'),(.16,c0,'easeInOutSine'),(.42,c1,'easeOutBack')],.42),
            clip([(0,c1,'linear'),(.1,rel,'easeOutCubic'),(.34,rel,'linear'),(.6,rel2,'easeInOutSine')],.6),
            clip([(0,c1,'linear'),(.14,rel,'easeOutCubic')],.14))
# palma: brazo estirado y la otra mano sujetando el antebrazo
c1=P(waist=(6,-16,0),r=(-3.4,2.6,-11.5),l=(-2.4,4.6,-6.6),rl=(18,0,3),ll=(-18,0,-3),rpos=(0,-.7,0))
kick=P(waist=(-6,2,0),r=(-4,-2.6,-10),l=(2,3.4,-7),rl=(22,0,3),ll=(-12,0,-3),rpos=(0,-.9,1))
add('palm',clip([(0,N,'linear'),(.3,c1,'easeOutBack')],.3),
           clip([(0,c1,'linear'),(.07,kick,'easeOutCubic'),(.45,c1,'easeInOutSine')],.45),
           clip([(0,c1,'linear')],.05))
# dedos: de perfil, apuntando
c1=P(waist=(0,-58,0),r=(-1.4,2,-14),l=(7,9.4,5),rl=(10,0,6),ll=(-10,0,-6),root=(0,-12,0))
kick=P(waist=(-8,-46,0),r=(-2,-4.4,-12),l=(8,9,5),rl=(14,0,6),ll=(-8,0,-6),root=(0,-12,0))
add('finger',clip([(0,N,'linear'),(.3,c1,'easeOutBack')],.3),
             clip([(0,c1,'linear'),(.06,kick,'easeOutCubic'),(.36,c1,'easeInOutSine')],.36),
             clip([(0,c1,'linear')],.05))
# cielo: la energía sobre la mano en alto, y cae de golpe
c1=P(waist=(-10,8,0),r=(-4.6,-10.4,-1.5),l=(8.4,8.6,2.4),rl=(8,0,5),ll=(-8,0,-5),head=(-24,0,0))
rel=P(waist=(26,-14,0),r=(-3,8.6,-13),l=(8.4,7,4),rl=(26,0,4),ll=(-26,0,-4),rpos=(0,-1.6,0))
add('sky',clip([(0,N,'linear'),(.34,c1,'easeOutBack')],.34),
          clip([(0,c1,'linear'),(.12,rel,'easeInCubic'),(.36,rel,'linear'),(.6,N,'easeInOutSine')],.6),
          clip([(0,c1,'linear')],.05))
# cuerpo: puños cerrados, piernas abiertas, y revienta hacia fuera
c1=P(waist=(20,0,0),r=(-10.4,9,-2.6),l=(10.4,9,-2.6),rl=(-6,8,15),ll=(-6,-8,-15),rpos=(0,-1.2,0),head=(8,0,0))
rel=P(waist=(-16,0,0),r=(-13,5.4,3),l=(13,5.4,3),rl=(4,8,19),ll=(4,-8,-19),rpos=(0,-1.1,0),head=(-20,0,0))
rel2=P(waist=(-4,0,0),r=(-10,8.6,1),l=(10,8.6,1),rl=(0,4,11),ll=(0,-4,-11),rpos=(0,-.4,0),head=(-6,0,0))
add('body',clip([(0,N,'linear'),(.34,c1,'easeOutBack')],.34),
           clip([(0,c1,'linear'),(.1,rel,'easeOutCubic'),(.42,rel,'linear'),(.7,rel2,'easeInOutSine')],.7),
           clip([(0,c1,'linear')],.05))
# manos juntas: la energía entre las palmas, delante del pecho
c1=P(waist=(6,0,0),r=(-3.1,5.4,-9),l=(3.1,5.4,-9),rl=(2,0,3),ll=(-2,0,-3),head=(12,0,0))
rel=P(waist=(-4,0,0),r=(-9.6,3.6,-8.4),l=(9.6,3.6,-8.4),rl=(6,0,5),ll=(-6,0,-5))
add('clasp',clip([(0,N,'linear'),(.3,c1,'easeOutBack')],.3),
            clip([(0,c1,'linear'),(.12,rel,'easeOutBack'),(.34,rel,'linear'),(.6,N,'easeInOutSine')],.6),
            clip([(0,c1,'linear')],.05))
# mente: dos dedos en la sien
c1=P(waist=(2,-10,0),r=(-6.6,-3.6,-5.4),l=(-2.6,8.2,-5.2),head=(10,0,4))
rel=P(waist=(0,14,0),r=(-10.4,0.4,-9),l=(5,9,-2),head=(-4,0,0))
add('mind',clip([(0,N,'linear'),(.3,c1,'easeOutSine')],.3),
           clip([(0,c1,'linear'),(.16,rel,'easeOutCubic'),(.34,rel,'linear'),(.6,N,'easeInOutSine')],.6),
           clip([(0,c1,'linear')],.05))
# suelo: rodilla en tierra y palma contra el suelo
c1=P(waist=(52,-10,0),r=(-4.6,19.4,-10.4),l=(6.6,14,-6.4),rl=(72,0,5),ll=(-62,0,-6),rpos=(0,-5.4,0),head=(-6,0,0))
rel=P(waist=(-4,8,0),r=(-5,-6,-9),l=(8,7,3),rl=(20,0,5),ll=(-22,0,-5),rpos=(0,-1,0),head=(-10,0,0))
add('ground',clip([(0,N,'linear'),(.14,P(waist=(10,20,0),r=(-6,-8,-3),l=(5,6,-8),rl=(14,0,3),ll=(-14,0,-3)),'easeOutSine'),(.32,c1,'easeInCubic')],.32),
             clip([(0,c1,'linear'),(.18,rel,'easeOutCubic'),(.4,rel,'linear'),(.65,N,'easeInOutSine')],.65),
             clip([(0,c1,'linear')],.05))
# lanzar: como una jabalina
c1=P(waist=(-8,56,0),r=(-6.6,-2.4,9.4),l=(1.6,1.4,-11.6),rl=(24,0,5),ll=(-28,0,-5),rpos=(0,-1.2,1.5),head=(-2,0,0))
rel=P(waist=(22,-34,0),r=(-.6,6.4,-13.4),l=(8,8,4),rl=(36,0,3),ll=(-28,0,-3),rpos=(0,-1.6,-2))
add('throw',clip([(0,N,'linear'),(.34,c1,'easeOutBack')],.34),
            clip([(0,P(waist=(-4,40,0),r=(-7,-4,5),l=(3,3,-10)),'linear'),(.13,rel,'easeInCubic'),(.34,rel,'linear'),(.6,N,'easeInOutSine')],.6))

# puñetazo al suelo: el puño en alto, sujetando lo que se forja encima, cada vez con más peso; y cae con todo el cuerpo. Se queda clavado hasta que revienta
c0=P(waist=(-4,16,0),r=(-6.4,-9.6,-1.4),l=(4.6,6.4,-9.4),rl=(14,0,5),ll=(-16,0,-5),rpos=(0,-.6,0),head=(-14,0,0))
c1=P(waist=(-8,22,0),r=(-6.2,-10,-.6),l=(5,4.4,-10),rl=(24,0,8),ll=(-22,0,-8),rpos=(0,-1.8,.6),head=(-20,0,0))
c2=P(waist=(-13,28,2),r=(-6.4,-9.8,.8),l=(5.6,2.4,-10.4),rl=(32,0,10),ll=(-28,0,-10),rpos=(0,-3,1.2),head=(-24,0,0))
low=P(waist=(60,-22,0),r=(-1.4,20,-9.6),l=(9.4,6,5),rl=(76,0,6),ll=(-64,0,-6),rpos=(0,-6.2,-2),head=(-4,0,0))
up=P(waist=(30,-8,0),r=(-4,15,-8),l=(8,9,1),rl=(50,0,5),ll=(-44,0,-5),rpos=(0,-3.4,-1),head=(-14,0,0))
add('slam',clip([(0,N,'linear'),(.3,c0,'easeOutBack'),(1.0,c1,'easeInOutSine'),(2.0,c2,'easeInOutSine')],2.0),
           clip([(0,c2,'linear'),(.12,low,'easeInCubic'),(.95,low,'linear'),(1.3,up,'easeInOutSine'),(1.65,N,'easeInOutSine')],1.65))

# ── Gestos rápidos: solo se sueltan. Empiezan en el impulso, que es lo que se ve mientras el cuerpo entra en la postura ──
def quick(name,*keys): A[name+'.release']=unwrap(clip(keys,keys[-1][0]))
# impulso: los brazos de atrás hacia arriba, con todo el cuerpo
c=P(waist=(26,0,0),r=(-8,8.4,6.6),l=(8,8.4,6.6),rl=(-26,0,4),ll=(14,0,-4),rpos=(0,-2.4,0),head=(-14,0,0))
u=P(waist=(-14,0,0),r=(-6.4,-7,-4.6),l=(6.4,-7,-4.6),rl=(24,0,5),ll=(-34,0,-5),rpos=(0,.4,0),head=(4,0,0))
quick('leap',(0,c,'linear'),(.07,c,'linear'),(.17,u,'easeOutCubic'),(.34,u,'linear'),(.58,N,'easeInOutSine'))
# desenvainar: la mano cruza hasta la otra cadera y sale en arco al frente
c=P(waist=(12,-38,0),r=(4.4,9.6,-4.2),l=(6.6,9.6,-2.6),rl=(14,0,4),ll=(-20,0,-4),rpos=(0,-1.2,0),head=(4,0,0))
u=P(waist=(2,26,0),r=(-8.6,1.4,-11),l=(7.6,10,2.6),rl=(26,0,5),ll=(-26,0,-5),rpos=(0,-1.2,0))
quick('draw',(0,c,'linear'),(.1,c,'linear'),(.2,u,'easeOutCubic'),(.38,u,'linear'),(.6,N,'easeInOutSine'))
# hilos: las dos manos en alto, y un tirón seco hacia arriba
c=P(waist=(14,0,0),r=(-4.8,3.2,-10.6),l=(4.8,3.2,-10.6),rl=(10,0,4),ll=(-12,0,-4),rpos=(0,-.6,0),head=(-4,0,0))
u=P(waist=(-12,8,0),r=(-7.4,-8.6,-5.2),l=(7.4,-4.4,-8.4),rl=(16,0,5),ll=(-16,0,-5),rpos=(0,-.6,0),head=(-6,0,0))
v=P(waist=(-8,-8,0),r=(-7.4,-4.4,-8.4),l=(7.4,-8.6,-5.2),rl=(16,0,5),ll=(-16,0,-5),rpos=(0,-.6,0),head=(-6,0,0))
quick('strings',(0,c,'linear'),(.1,c,'linear'),(.2,u,'easeOutBack'),(.36,v,'easeInOutSine'),(.62,N,'easeInOutSine'))
# alzar: las palmas suben desde el suelo
c=P(waist=(50,0,0),r=(-5,17.6,-9.4),l=(5,17.6,-9.4),rl=(40,0,5),ll=(-46,0,-5),rpos=(0,-3.6,0),head=(-20,0,0))
u=P(waist=(-10,0,0),r=(-6.6,-6.4,-6.6),l=(6.6,-6.4,-6.6),rl=(12,0,6),ll=(-12,0,-6),rpos=(0,-.5,0),head=(-8,0,0))
quick('raise',(0,c,'linear'),(.12,c,'linear'),(.24,u,'easeOutCubic'),(.42,u,'linear'),(.66,N,'easeInOutSine'))
# guardia: los brazos se cruzan delante del pecho y se abren
c=P(waist=(16,0,0),r=(3.6,2.6,-7),l=(-3.6,3.6,-7.6),rl=(18,0,4),ll=(-20,0,-4),rpos=(0,-1.4,0),head=(8,0,0))
u=P(waist=(-8,0,0),r=(-12,6,-4.4),l=(12,6,-4.4),rl=(8,0,9),ll=(-8,0,-9),rpos=(0,-.9,0),head=(-6,0,0))
quick('guard',(0,c,'linear'),(.14,c,'linear'),(.25,u,'easeOutBack'),(.4,u,'linear'),(.62,N,'easeInOutSine'))

# barrido: coge impulso al revés, salta y da una vuelta entera con la pierna estirada; cae agachado
c=P(waist=(18,34,0),r=(3,7,-8),l=(8,8.4,5),rl=(22,0,6),ll=(-26,0,-6),rpos=(0,-2.6,0),head=(6,0,0))
u=P(waist=(10,-10,-24),r=(-9.6,2,6.4),l=(5,3,-10.6),rl=(-10,-10,72),ll=(-34,0,-4),rpos=(0,1.6,0))
v=P(waist=(26,-22,-10),r=(-10,6,5),l=(6,9,-8.6),rl=(-16,0,48),ll=(-30,0,-10),rpos=(0,-3.2,0))
quick('sweep',(0,c,'linear'),(.06,c,'linear'),(.14,u,'easeOutCubic'),(.40,u,'linear'),(.50,v,'easeOutCubic'),(.64,v,'linear'),(.86,N,'easeInOutSine'))
spin(A['sweep.release'],(0,0,0,'linear'),(.06,20,0,'linear'),(.16,-110,1.5,'easeInQuad'),(.34,-330,2.2,'linear'),(.46,-360,0,'easeOutCubic'))
# patada al frente: la rodilla arriba, el pie sale recto y el cuerpo se echa atrás
c=P(waist=(14,-16,0),r=(-5.4,5,-7),l=(3.6,4,-8),rl=(-58,0,2),ll=(12,0,-3),rpos=(0,-.6,0))
u=P(waist=(-26,22,0),r=(-9,7.4,4),l=(6.4,4.4,-7.4),rl=(-102,0,-2),ll=(20,0,-4),rpos=(0,-1,-2),head=(14,0,0))
quick('kick',(0,c,'linear'),(.07,c,'linear'),(.15,u,'easeOutCubic'),(.36,u,'linear'),(.46,c,'easeInOutSine'),(.68,N,'easeInOutSine'))
# remolino: se enrosca, gira dos segundos sobre un pie con los brazos abiertos, se para en seco y se tambalea
c=P(waist=(20,46,0),r=(4,5,-7.6),l=(8.6,8,4.6),rl=(16,0,5),ll=(-18,0,-5),rpos=(0,-2,0),head=(6,0,0))
u=P(waist=(-4,0,0),r=(-13.4,2.4,-1),l=(13.4,2.4,-1),rl=(-34,24,14),ll=(0,0,-1),rpos=(0,.4,0))
s0=P(waist=(10,-18,0),r=(-12.6,5,-4),l=(12.6,5,-4),rl=(-10,0,20),ll=(6,0,-20),rpos=(0,-2,0),head=(-4,0,0))
s1=P(waist=(14,6,15),r=(-12,8,-3),l=(11,4,-5),rl=(12,0,10),ll=(-16,0,-14),root=(0,0,7),rpos=(0,-1.2,0),head=(10,0,14))
s2=P(waist=(-10,-8,-14),r=(-11,4.6,-5),l=(12,8.6,-2),rl=(-18,0,15),ll=(14,0,-9),root=(0,0,-7),rpos=(0,-1,0),head=(-10,0,-14))
s3=P(waist=(12,2,7),r=(-9.6,9.6,-4),l=(9,8,-4),rl=(6,0,7),ll=(-8,0,-8),root=(0,0,3),rpos=(0,-.6,0),head=(12,0,6))
quick('whirl',(0,c,'linear'),(.08,c,'linear'),(.20,u,'easeOutCubic'),(1.98,u,'linear'),(2.05,s0,'easeOutCubic'),(2.24,s0,'linear'),(2.55,s1,'easeInOutSine'),(2.95,s2,'easeInOutSine'),(3.3,s3,'easeInOutSine'),(3.7,N,'easeInOutSine'))
spin(A['whirl.release'],(0,0,0,'linear'),(.08,26,0,'linear'),(.38,-330,0,'easeInQuad'),(2.0,-2880,0,'linear'))

# ráfaga: siete palmas seguidas, una mano detrás de otra, y se queda en guardia baja
a=P(waist=(12,-22,0),r=(-1.6,4,-13.4),l=(6.6,7.4,-1.6),rl=(24,0,5),ll=(-26,0,-5),rpos=(0,-1.8,-1),head=(4,0,0))
b=P(waist=(12,22,0),r=(-6.6,7.4,-1.6),l=(1.6,4,-13.4),rl=(24,0,5),ll=(-26,0,-5),rpos=(0,-1.8,-1),head=(4,0,0))
g=P(waist=(8,14,0),r=(-4,7.6,-6.4),l=(2.4,5.4,-9.4),rl=(20,0,5),ll=(-22,0,-5),rpos=(0,-1.4,0),head=(4,0,0))
quick('flurry',*[(round(.065*i,3),a if i%2==0 else b,'easeInOutSine' if i else 'linear') for i in range(8)],(.56,g,'easeOutCubic'),(.9,g,'linear'),(1.15,N,'easeInOutSine'))

# Shu: el arma en alto y la otra palma por la hoja, de la empuñadura a la punta. Aquí el brazo se dice por sus giros, porque lo
# que importa es hacia dónde mira el arma: sale de la mano hacia delante (0, 0.17, -0.98) y su punta está a 15 píxeles.
HILT,TIP=(-1,9,-3.2),(-1,11,-15)
def mul(m,v): return [sum(m[r][c]*v[c] for c in range(3)) for r in range(3)]
def armed(rot,hand,k,waist=(0,0,0),off=(0,0,0)):
    """El brazo derecho con esos giros y la mano en hand, y el punto del arma que queda a k (0 la guarda, 1 la punta)"""
    m=mat(*rot); d=mul(m,(0,9,0)); sh=[hand[i]-d[i] for i in range(3)]
    q=mul(m,[HILT[i]+(TIP[i]-HILT[i])*k for i in range(3)])
    return sh,[sh[i]+q[i]+off[i] for i in range(3)]
def edge(rot,k,waist=(0,0,0),l=None,**rest):
    # la mano, con el hombro en su sitio (en el espacio del tronco)
    m=mat(*rot); d=mul(m,(0,9,0)); hand=[-5+d[0],2+d[1],d[2]]
    if l is None:
        _,q=armed(rot,hand,k,off=(.6,.4,0))
        q[1]-=12; q=mul(mat(*waist),q); q[1]+=12; l=q
    p=P(waist=waist,l=l,**rest); p.b['right_arm']=(rot,(0,0,0)); return p
hold=(-64,-34,46)
quick('edge',(0,edge(hold,.02,(4,8,0),head=(8,0,0)),'linear'),(.12,edge(hold,.05,(4,8,0),head=(8,0,0)),'linear'),
      (.38,edge(hold,1.0,(4,-10,0),head=(6,0,0)),'easeInOutSine'),(.46,edge((-58,-12,20),0,(0,-4,0),l=(9.6,2.6,-9)),'easeOutCubic'),
      (.68,edge((-6,0,2.9),0,l=(6.5,11,0)),'easeInOutSine'))
# ── Los de un Hatsu con el suyo propio: se ensayan en hatsus/gestos.json y, cuando valen, se apuntan aquí ──
HATSUS=('rock','howl','flute','flute_walk','cut','catch','revive')
hechos=json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'../hatsus/gestos.json'),encoding='utf-8'))['animations']
for name in HATSUS:
    for part in ('charge','release','channel'):
        if f'{name}.{part}' in hechos: A[f'{name}.{part}']=hechos[f'{name}.{part}']
json.dump({'format_version':'1.8.0','animations':A},open(OUT+'/nen_cast.animation.json','w'),indent=1,ensure_ascii=False)

# ── primera persona: hombro en píxeles respecto a la cámara (mismo convenio) y hacia dónde apunta la mano ──
F={}
class H:
    """r/l: (hombro, mano, giro) en el espacio del modelo con la cámara en el origen"""
    def __init__(s,r=None,l=None):
        s.b={}
        for side,t in (('right_arm',r),('left_arm',l)):
            if t is None: t=((-9,16,3),(-9,24,1),0) if side[0]=='r' else ((9,16,3),(9,24,1),0)
            sh,ha,tw=t
            d=[ha[i]-sh[i] for i in range(3)]; n=math.sqrt(sum(a*a for a in d)); u=[a/n for a in d]
            pos=[ha[i]-u[i]*9 for i in range(3)]
            x=-math.degrees(math.acos(max(-1,min(1,u[1])))); y=math.degrees(math.atan2(-u[0],-u[2]))
            s.b[side]=((x,y,tw),(pos[0],-pos[1],pos[2]))
def fadd(name,charge,release,channel=None):
    F[name+'.charge']=unwrap(clip(charge,charge[-1][0])); F[name+'.release']=unwrap(clip(release,release[-1][0]))
    if channel: F[name+'.channel']=unwrap(clip(channel,channel[-1][0]))
OFF=H()
S=lambda x,y,z:(x,y,z)
# puño: entra por la derecha, cubierto por la izquierda; sale recto al centro
c=H(r=(S(-13,9,1),S(-5.4,4.2,-11.5),-20),l=(S(11,12,-1),S(-.6,5.2,-13),20))
p=H(r=(S(-8,8,-6),S(-1.2,1.6,-17),-30),l=(S(12,12,2),S(9,13,-7),0))
fadd('fist',[(0,OFF,'linear'),(.34,c,'easeOutBack')],[(0,c,'linear'),(.08,p,'easeOutCubic'),(.26,p,'linear'),(.5,OFF,'easeInCubic')])
c=H(r=(S(-12,11,2),S(-5.4,8.4,-9.6),-35),l=(S(12,4,-1),S(-.4,1.6,-11),40))
p=H(r=(S(-8,9,-5),S(-3.6,2.6,-15.5),-60),l=(S(8,9,-5),S(3.6,2.6,-15.5),60))
fadd('palms',[(0,OFF,'linear'),(.34,c,'easeOutBack')],[(0,c,'linear'),(.1,p,'easeOutCubic'),(.32,p,'linear'),(.56,OFF,'easeInCubic')],
     [(0,c,'linear'),(.14,p,'easeOutCubic')])
c=H(r=(S(-9,8,-2),S(-3.4,2.8,-13.5),-10),l=(S(10,11,0),S(-1.6,6,-9.5),20))
k=H(r=(S(-9,7,1),S(-4.4,-1.2,-9.5),-10),l=(S(10,12,1),S(2.4,8,-8),20))
fadd('palm',[(0,OFF,'linear'),(.28,c,'easeOutBack')],[(0,c,'linear'),(.06,k,'easeOutCubic'),(.2,c,'easeInOutSine'),(.42,OFF,'easeInCubic')],[(0,c,'linear')])
c=H(r=(S(-8,6,-3),S(-3,2.2,-15),0),l=None)
k=H(r=(S(-8,5,0),S(-3.6,-3.4,-10.5),0),l=None)
fadd('finger',[(0,OFF,'linear'),(.26,c,'easeOutBack')],[(0,c,'linear'),(.05,k,'easeOutCubic'),(.2,c,'easeInOutSine'),(.4,OFF,'easeInCubic')],[(0,c,'linear')])
c=H(r=(S(-9,9,-6),S(-4.8,-2.4,-13),0),l=(S(12,13,1),S(8.6,10,-8),0))
p=H(r=(S(-8,5,-6),S(-1.8,6.4,-14),-20),l=(S(12,14,1),S(9,13,-7),0))
fadd('sky',[(0,OFF,'linear'),(.32,c,'easeOutBack')],[(0,c,'linear'),(.12,p,'easeInCubic'),(.3,p,'linear'),(.55,OFF,'easeInCubic')],[(0,c,'linear')])
c=H(r=(S(-12,12,-1),S(-6,4.2,-11.5),25),l=(S(12,12,-1),S(6,4.2,-11.5),-25))
p=H(r=(S(-10,12,1),S(-10.6,1.4,-11.5),35),l=(S(10,12,1),S(10.6,1.4,-11.5),-35))
fadd('body',[(0,OFF,'linear'),(.32,c,'easeOutBack')],[(0,c,'linear'),(.1,p,'easeOutBack'),(.36,p,'linear'),(.62,OFF,'easeInCubic')],[(0,c,'linear')])
c=H(r=(S(-11,11,1),S(-3.8,5.4,-10.6),-45),l=(S(11,11,1),S(3.8,5.4,-10.6),45))
p=H(r=(S(-11,10,0),S(-9.4,3.4,-11),-20),l=(S(11,10,0),S(9.4,3.4,-11),20))
fadd('clasp',[(0,OFF,'linear'),(.3,c,'easeOutBack')],[(0,c,'linear'),(.12,p,'easeOutBack'),(.32,p,'linear'),(.56,OFF,'easeInCubic')],[(0,c,'linear')])
c=H(r=(S(-12,8,-4),S(-6.8,-1.4,-11.5),-15),l=None)
p=H(r=(S(-12,8,-1),S(-9.6,2,-12),20),l=None)
fadd('mind',[(0,OFF,'linear'),(.3,c,'easeOutSine')],[(0,c,'linear'),(.16,p,'easeOutCubic'),(.32,p,'linear'),(.56,OFF,'easeInCubic')],[(0,c,'linear')])
c=H(r=(S(-8,2,-5),S(-3.4,7.6,-14),0),l=(S(10,7,-3),S(5.6,9.4,-12.5),0))
p=H(r=(S(-8,9,-3),S(-4.6,-3.4,-12),0),l=(S(12,14,1),S(9,14,-7),0))
fadd('ground',[(0,OFF,'linear'),(.12,H(r=(S(-9,8,-3),S(-6,-4,-10),0)),'easeOutSine'),(.3,c,'easeInCubic')],[(0,c,'linear'),(.16,p,'easeOutCubic'),(.34,p,'linear'),(.6,OFF,'easeInCubic')],[(0,c,'linear')])
c=H(r=(S(-14,4,0),S(-8,-1.4,-10),20),l=(S(9,9,-2),S(3.4,4,-14),10))
p=H(r=(S(-8,5,-6),S(-.6,3.8,-15.5),-10),l=(S(12,12,2),S(10,13,-7),0))
fadd('throw',[(0,OFF,'linear'),(.32,c,'easeOutBack')],[(0,c,'linear'),(.12,p,'easeInCubic'),(.3,p,'linear'),(.55,OFF,'easeInCubic')])

# ── Gestos rápidos ──
def fquick(name,*keys): F[name+'.release']=unwrap(clip(keys,keys[-1][0]))
c=H(r=(S(-12,16,2),S(-8,11,-8),0),l=(S(12,16,2),S(8,11,-8),0))
u=H(r=(S(-10,11,-2),S(-6.6,-1.6,-12),15),l=(S(10,11,-2),S(6.6,-1.6,-12),-15))
fquick('leap',(0,c,'linear'),(.07,c,'linear'),(.17,u,'easeOutCubic'),(.32,u,'linear'),(.55,OFF,'easeInCubic'))
c=H(r=(S(-8,11,0),S(4.4,8.6,-10.5),20),l=(S(12,12,0),S(7,9.6,-9.6),0))
u=H(r=(S(-10,9,-3),S(-7,2.6,-14),-15),l=(S(12,14,1),S(9.4,13,-7),0))
fquick('draw',(0,c,'linear'),(.1,c,'linear'),(.2,u,'easeOutCubic'),(.36,u,'linear'),(.58,OFF,'easeInCubic'))
c=H(r=(S(-11,13,-1),S(-5,5.6,-12),10),l=(S(11,13,-1),S(5,5.6,-12),-10))
u=H(r=(S(-11,9,-2),S(-7,-3.4,-11.5),15),l=(S(11,11,-2),S(7,.6,-13),-15))
v=H(r=(S(-11,11,-2),S(-7,.6,-13),15),l=(S(11,9,-2),S(7,-3.4,-11.5),-15))
fquick('strings',(0,c,'linear'),(.1,c,'linear'),(.2,u,'easeOutBack'),(.36,v,'easeInOutSine'),(.6,OFF,'easeInCubic'))
c=H(r=(S(-10,9,-2),S(-5,10.4,-12),0),l=(S(10,9,-2),S(5,10.4,-12),0))
u=H(r=(S(-11,10,-2),S(-7.4,-1.6,-11.5),20),l=(S(11,10,-2),S(7.4,-1.6,-11.5),-20))
fquick('raise',(0,c,'linear'),(.12,c,'linear'),(.24,u,'easeOutCubic'),(.4,u,'linear'),(.62,OFF,'easeInCubic'))
c=H(r=(S(-11,9,-2),S(3.4,2.6,-10.6),-30),l=(S(11,10,-2),S(-3.4,4,-11.6),30))
u=H(r=(S(-11,11,0),S(-11,2.6,-11),20),l=(S(11,11,0),S(11,2.6,-11),-20))
fquick('guard',(0,c,'linear'),(.14,c,'linear'),(.25,u,'easeOutBack'),(.38,u,'linear'),(.6,OFF,'easeInCubic'))
# aullido: los brazos se recogen y se abren a los lados, y ahí se quedan mientras aúlla
c=H(r=(S(-11,12,-1),S(-4.6,7.4,-10.6),-20),l=(S(11,12,-1),S(4.6,7.4,-10.6),20))
u=H(r=(S(-11,12,0),S(-12.4,3.4,-10.4),30),l=(S(11,12,0),S(12.4,3.4,-10.4),-30))
fquick('howl',(0,c,'linear'),(.18,c,'linear'),(.3,u,'easeOutBack'),(1.3,u,'linear'),(1.55,OFF,'easeInCubic'))
# barrido: los brazos pasan de un lado al otro, por debajo de la mira
c=H(r=(S(-9,12,-1),S(2.4,9,-10.4),-20),l=(S(11,13,1),S(9,11,-8),0))
u=H(r=(S(-12,11,0),S(-12.4,6.4,-9),20),l=(S(10,12,-2),S(.6,8.4,-11.4),20))
fquick('sweep',(0,c,'linear'),(.06,c,'linear'),(.18,u,'easeOutCubic'),(.42,u,'linear'),(.66,OFF,'easeInCubic'))
# patada: los puños, recogidos a los lados
c=H(r=(S(-11,12,0),S(-6.4,7,-10.4),-25),l=(S(11,12,0),S(6.4,7,-10.4),25))
u=H(r=(S(-12,13,2),S(-9.6,9.4,-8.4),-15),l=(S(11,12,0),S(8,6.4,-10.4),30))
fquick('kick',(0,c,'linear'),(.07,c,'linear'),(.15,u,'easeOutCubic'),(.36,u,'linear'),(.6,OFF,'easeInCubic'))
# remolino: los brazos abiertos a los lados mientras gira, y a la deriva cuando se marea
c=H(r=(S(-10,11,-2),S(3,7.4,-10.6),-30),l=(S(11,12,-1),S(8,10,-9),0))
u=H(r=(S(-11,12,0),S(-12.4,5.4,-10),20),l=(S(11,12,0),S(12.4,5.4,-10),-20))
v=H(r=(S(-11,13,0),S(-9.4,8.6,-10.6),0),l=(S(11,12,0),S(11,5,-10.4),-30))
fquick('whirl',(0,c,'linear'),(.08,c,'linear'),(.2,u,'easeOutCubic'),(2.0,u,'linear'),(2.4,v,'easeInOutSine'),(2.9,u,'easeInOutSine'),(3.3,OFF,'easeInCubic'))
# ráfaga: las dos palmas por debajo de la mira, una detrás de otra
a=H(r=(S(-9,10,-4),S(-3.6,5.4,-15),-50),l=(S(11,13,1),S(7.6,9.6,-8.6),40))
b=H(r=(S(-11,13,1),S(-7.6,9.6,-8.6),-40),l=(S(9,10,-4),S(3.6,5.4,-15),50))
g=H(r=(S(-11,12,0),S(-6.6,8,-10),-40),l=(S(10,11,-2),S(5,7,-12),40))
fquick('flurry',*[(round(.065*i,3),a if i%2==0 else b,'easeInOutSine' if i else 'linear') for i in range(8)],(.56,g,'easeOutCubic'),(.9,g,'linear'),(1.12,OFF,'easeInCubic'))
# flauta: las manos suben a la boca y se quedan ahí; con el dibujo puesto no se ven, las lleva él
c=H(r=(S(-11,12,-1),S(-3,9,-10.4),-30),l=(S(11,12,-1),S(1.6,9.4,-11),30))
u=H(r=(S(-10,11,-2),S(-4.6,5.2,-11.4),-40),l=(S(10,11,-2),S(.4,5.4,-12.4),40))
fquick('flute',(0,OFF,'linear'),(.12,c,'easeOutCubic'),(.24,u,'easeOutCubic'),(1.02,u,'linear'),(1.24,c,'easeInOutSine'),(1.42,u,'easeOutCubic'),(2.6,u,'linear'),(2.9,OFF,'easeInCubic'))
# corte: la izquierda enseña la muñeca y la derecha la cruza de un tirón
w=S(10,11,-2),S(.6,7.6,-11.4),60
c=H(r=(S(-9,10,-4),S(5,6,-12.4),-30),l=w)
u=H(r=(S(-11,12,0),S(-8.6,6.4,-10.6),-10),l=w)
fquick('cut',(0,OFF,'linear'),(.06,c,'easeOutCubic'),(.11,u,'easeOutCubic'),(.46,u,'linear'),(.68,OFF,'easeInCubic'))
# coger: la derecha se abre al frente, se cierra con el tirón de lo que llega y se lo echa por encima del hombro
c=H(r=(S(-10,10,-4),S(-4.6,5.4,-15),-50))
u=H(r=(S(-11,12,0),S(-6.4,7.6,-10),-20))
v=H(r=(S(-12,8,2),S(-11,-3,-7),30))
fquick('catch',(0,OFF,'linear'),(.62,OFF,'linear'),(.86,c,'easeOutBack'),(1.06,c,'linear'),(1.12,u,'easeOutCubic'),(1.42,u,'linear'),(1.66,v,'easeInOutSine'),(1.84,v,'linear'),(2.15,OFF,'easeInCubic'))
# levantarse: las manos caen sin fuerza y se abren a tirones, un latido cada vez
c=H(r=(S(-11,14,0),S(-7,12.6,-9),0),l=(S(11,14,0),S(7,12.6,-9),0))
def up(x,y): return H(r=(S(-11,12,0),S(-x,y,-10.4),30),l=(S(11,12,0),S(x,y,-10.4),-30))
fquick('revive',(0,OFF,'linear'),(.1,c,'easeOutCubic'),(.76,c,'linear'),(.9,up(8.6,9.4),'easeOutBack'),(1.33,up(8.6,9.4),'linear'),(1.44,up(10.4,6.8),'easeOutBack'),(1.83,up(10.4,6.8),'linear'),(1.94,up(12.2,4),'easeOutBack'),(2.5,up(12.2,4),'linear'),(3.3,OFF,'easeInOutSine'))
def fedge(rot,hand,k,l=None):
    sh,q=armed(rot,hand,k,off=(.4,.6,.6)); h=H(l=l or ((12,11,-3),q,0)); h.b['right_arm']=(rot,(sh[0],-sh[1],sh[2])); return h
low=((9,16,3),(9,24,1),0)
hold=(-74,-20,52)
fquick('edge',(0,fedge(hold,(-6.4,7.4,-12),.02),'linear'),(.12,fedge(hold,(-6.4,7,-12),.05),'linear'),
       (.38,fedge(hold,(-6.8,6.6,-12),1.0),'easeInOutSine'),(.46,fedge((-66,-8,14),(-7,7,-12),0,l=((13,11,0),(10.4,5,-11),0)),'easeOutCubic'),
       (.64,fedge((-50,0,0),(-8,14,-9),0,l=low),'easeInCubic'))
# La Roca y el Big Bang llevan dibujado su propio brazo; con lo 3D apagado, el puño de siempre
for name in ('rock','slam'):
    for part in ('charge','release'): F[f'{name}.{part}']=F[f'fist.{part}']
json.dump({'format_version':'1.8.0','animations':F},open(OUT+'/nen_cast_fp.animation.json','w'),indent=1,ensure_ascii=False)
print(len(A),len(F))
