"""Las piernas del jugador en el aire y al caer. Escribe nen_air.animation.json:

    python3 art_templates/player_animations/aire.py

Se ponen debajo de cualquier gesto: mueven solo root, right_leg y left_leg, y root apenas gira, para no torcer adónde apuntan los brazos.
La pierna es una sola pieza, sin rodilla. Una rodilla doblada se dice metiendo la pierna hacia dentro del cuerpo (up) o tumbándola en el suelo.
"""
import math
from comun import at, clip, corners, low, times, write

class L:
    """unas piernas: giro de cada una (rl, ll), cuánto se mueve su cadera (rp, lp: lado, arriba, atrás), y la raíz"""
    def __init__(s,rl=(0,0,0),ll=(0,0,0),rp=(0,0,0),lp=(0,0,0),root=(0,0,0),rpos=(0,0,0)): s.b={'root':(root,rpos),'right_leg':(rl,rp),'left_leg':(ll,lp)}
Z=L()
A={}
def hold(name,pose,length=.3,ease='easeOutBack',first=None):
    """llega y se queda. first: por dónde pasa antes, si no va derecha"""
    keys=[(0,Z,'linear')]+([(length*.45,first,'easeOutSine')] if first else [])+[(length,pose,ease)]
    A[name]=clip(keys,length)
def loop(name,length,at,n=8): A[name]=clip([(length*i/n,at(i%n/n),'easeInOutSine' if i else 'linear') for i in range(n+1)],length,True)
S=lambda u,shift=0: math.sin(2*math.pi*(u-shift))

# ── Comunes ──
hold('air.rise',L(rl=(24,0,3),ll=(-66,0,-3),lp=(0,2.6,-1.6),rpos=(0,.2,0)),.25)
loop('air.fall',.8,lambda u:L(rl=(20+15*S(u),0,7+3*S(u,.2)),ll=(-14+17*S(u,.62),0,-8-3*S(u,.75)),lp=(0,.9+.7*S(u,.4),0),rp=(0,.4+.4*S(u,.9),0),rpos=(0,.25*S(u,.1),0)))
loop('air.fly',1.2,lambda u:L(rl=(47+4*S(u),0,1.5),ll=(47+4*S(u,.5),0,-1.5),rp=(0,.6,.4),lp=(0,.6,.4),root=(4,0,0),rpos=(0,.35*S(u,.25),0)))
A['air.land']=clip([(0,Z,'linear'),(.08,L(rl=(27,0,5),ll=(-32,0,-5),rp=(0,1.5,0),lp=(0,1.5,0),rpos=(0,-2.9,0)),'easeOutQuad'),(.14,L(rl=(27,0,5),ll=(-32,0,-5),rp=(0,1.5,0),lp=(0,1.5,0),rpos=(0,-2.9,0)),'linear'),(.3,Z,'easeInOutSine')],.3)
# La espinilla derecha se tumba entera detrás, con la rodilla debajo del cuerpo; la izquierda se planta delante. Lo que baja la raíz sale de ahí: la pierna mide 4 de grueso
down=L(rl=(90,0,3),ll=(-17,0,-7),rp=(0,-2.1,-2.6),lp=(.6,5.8,-2.7),rpos=(0,-7.9,0))
mid=L(rl=(60,0,3),ll=(-30,0,-4),rp=(0,.2,-1.2),lp=(.3,3.2,-1.4),rpos=(0,-4.4,0))
A['air.kneel']=clip([(0,Z,'linear'),(.05,mid,'easeInQuad'),(.1,down,'easeOutQuad'),(.44,down,'linear'),(.56,mid,'easeInOutSine'),(.7,Z,'easeInOutSine')],.7)

def rest(anim,step=.02):
    """la raíz baja lo justo: se apunta un fotograma cada dos centésimas y en cada uno se corrige la altura de cada pierna, para que toque el suelo sin hundirse"""
    b=anim['bones']; ts=times(anim,step)
    baked={leg:{k:{f'{t:.2f}':{'vector':[round(a,2) for a in at(anim,leg,k,t)],'easing':'linear'} for t in ts} for k in ('rotation','position')} for leg in ('right_leg','left_leg')}
    b['root']={'position':{f'{t:.2f}':{'vector':[round(a,2) for a in at(anim,'root','position',t)],'easing':'linear'} for t in ts}}; b.update(baked)
    for t in ts:
        for leg,h in low(anim,t).items(): baked[leg]['position'][f'{t:.2f}']['vector'][1]=round(baked[leg]['position'][f'{t:.2f}']['vector'][1]-h,2)+0.
for n in ('air.land','air.kneel'): rest(A[n])

# ── Las de los doce Hatsus de Maestro, al cargarlos en el aire. Cada una se distingue por la silueta ──
OWN={}
def own(id,text,gesture,pose,first=None): hold('air.'+id,pose,.3,'easeOutBack',first); OWN['air.'+id]=(gesture,text)
own('big_bang_impact','Arqueado, con los talones atrás: el cuerpo entero es el mazo','slam',L(rl=(66,0,8),ll=(44,0,-8),rp=(0,1.4,1),lp=(0,.6,.6),root=(-7,0,0)),L(rl=(-20,0,4),ll=(-28,0,-4)))
own('skin_fortification','Patada de vuelo: una pierna estirada atrás y la otra rodilla en el pecho','fist',L(rl=(58,0,4),ll=(-84,0,-4),rp=(0,.4,.6),lp=(0,3.4,-1.8)))
own('double_orb','Abierto de piernas, en equilibrio entre las dos bolas','palms',L(rl=(-10,0,40),ll=(-10,0,-40),rp=(-.6,1.2,0),lp=(.6,1.2,0)))
own('rhythm_echo','Las dos piernas juntas y barridas a un lado, como la cola del dragón','clasp',L(rl=(34,0,30),ll=(26,0,26),rp=(-.4,.8,.4),lp=(-1.4,.9,-.2),root=(0,0,-5)))
own('aura_radiation','Encogido, con las rodillas arriba, antes de reventar hacia fuera','body',L(rl=(-74,15,0),ll=(-74,-15,0),rp=(0,3.6,-1.4),lp=(0,3.6,-1.4)),L(rl=(12,0,10),ll=(12,0,-10)))
own('terpsichora','Un arabesco: una pierna recta en punta y la otra atrás, alta','sky',L(rl=(82,0,-6),ll=(-3,0,2),rp=(.4,1.6,1),lp=(-1.2,0,0),root=(3,0,0)),L(rl=(-24,0,10),ll=(4,0,0)))
own('deep_purple','Sentado en su propio humo, una pierna más caída que la otra','clasp',L(rl=(-58,8,0),ll=(-84,-6,0),rp=(0,.6,-.6),lp=(0,1.8,-.8),root=(-7,0,0)))
own('smoky_jail','Agazapado, como quien se deja caer sobre algo','ground',L(rl=(68,0,16),ll=(-62,0,-16),rp=(-.4,3.2,-1),lp=(.4,3.4,-.8),rpos=(0,-1,0)))
own('nen_absorption','Los dos pies por delante, frenando, como quien tira de una cuerda','clasp',L(rl=(-26,0,8),ll=(-46,0,-8),rp=(0,.6,0),lp=(0,1.4,0),root=(-9,0,0)))
own('doctor_blythe','De rodillas en el aire, quieto, mientras le cosen','clasp',L(rl=(89,3,0),ll=(87,-3,0),rp=(0,-1.6,-2.4),lp=(0,-1.6,-2.4)))
own('nen_copy','De pie, con los tobillos cruzados, como quien lee','mind',L(rl=(-15,0,-13),ll=(9,0,11),rp=(.3,.5,-.8),lp=(-.3,.2,.6)))
own('aura_reading','Las piernas cruzadas, flotando','mind',L(rl=(-84,-42,0),ll=(-80,42,0),rp=(-.4,1.2,-1),lp=(.4,3.4,-2.2)))

# ── Lo que tiene que cumplirse ──
COMMON={'air.rise':(.25,'hold_on_last_frame'),'air.fall':(.8,True),'air.fly':(1.2,True),'air.land':(.3,'hold_on_last_frame'),'air.kneel':(.7,'hold_on_last_frame')}
def check():
    bad=[]
    for n,a in A.items():
        if set(a['bones'])-{'root','right_leg','left_leg'}: bad.append(f'{n}: mueve huesos que no debe')
        want=COMMON.get(n,(.3,'hold_on_last_frame'))
        if (a['animation_length'],a['loop'])!=want: bad.append(f'{n}: dura {a["animation_length"]}, {a["loop"]}')
        for b in a['bones'].values():
            for t in b.values():
                v=[k['vector'] for k in t.values()]
                if a['loop'] is True and v[0]!=v[-1]: bad.append(f'{n}: el bucle salta')
                if n in ('air.land','air.kneel') and any(v[-1]): bad.append(f'{n}: no acaba en reposo')
    for n in ('air.land','air.kneel'):
        worst=min(min(low(A[n],t).values()) for t in times(A[n])); lift=max(max(low(A[n],t).values()) for t in times(A[n]))
        print(f'{n}: lo más hundido {worst:+.2f} px, lo más despegado {lift:+.2f} px')
        if worst<-.1: bad.append(f'{n}: se hunde {worst:.2f} px')
    knee=[c for c in corners(A['air.kneel'],.3)['right_leg'] if c[3]]
    print(f'air.kneel: la rodilla queda a {min(c[1] for c in knee):+.2f} px del suelo, y la cadera baja {-A["air.kneel"]["bones"]["root"]["position"]["0.10"]["vector"][1]} px')
    if not -.05<=min(c[1] for c in knee)<.3: bad.append('air.kneel: la rodilla no toca')
    return bad

# ── Cómo se enseñan ──
SIDE,CORNER=(90,6),(38,12)
_up=lambda ts,f: [(t,f(t)) for t in ts]
SHEETS=[('gestos-aire-comunes.jpg','Las piernas en el aire',[
        ('air.rise','nen_cast:fist.charge:0.4','Subiendo, con un puño cargado encima',_up((0,.06,.12,.18,.25),lambda t:.15+t*2),SIDE),
        ('air.fall','','Cayendo, en bucle',_up((0,.16,.32,.48,.64),lambda t:.7-t*.4),SIDE),
        ('air.fly','nen_cast:palm.charge:0.3','Volando, en bucle, con una palma cargada',_up((0,.24,.48,.72,.96),lambda t:.6),SIDE),
        ('air.land','','Llegar al suelo desde poco alto',_up((0,.05,.12,.2,.3),lambda t:0),SIDE),
        ('air.kneel','','Llegar desde alto: la rodilla derecha, al suelo',_up((0,.05,.1,.4,.55),lambda t:0),SIDE),
        ('air.kneel','nen_cast:body.charge:0.34','La misma, con un gesto encima y a tres cuartos',_up((0,.05,.1,.4,.55),lambda t:0),CORNER)])]
PARTS=list(OWN)
for k in (0,1): SHEETS.append((f'gestos-aire-maestros-{k+1}.jpg',f'Las de los Hatsus de Maestro ({k+1} de 2): cómo llegan, y de lado, de frente y a tres cuartos',PARTS[k*6:k*6+6]))

if __name__=='__main__':
    write('nen_air.animation.json',A)
    bad=check()
    print(len(A),'animaciones;',*(bad or ['todo en su sitio']),sep='\n  ' if bad else ' ')
    raise SystemExit(bool(bad))
