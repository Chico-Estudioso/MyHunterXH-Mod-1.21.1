"""Un golpe por tipo de arma cuando lleva Shu, en tercera persona. Escribe nen_shu.animation.json:

    python3 art_templates/player_animations/shu.py

En Minecraft el golpe entra en el mismo clic: no hay carga. Cada uno empieza ya recogido, el arma llega a los 0,1 s como mucho y lo demás es la salida.
El arma va casi a escuadra con el brazo derecho (lo pone Minecraft), así que un brazo se dice con dos cosas: hacia dónde cuelga (a) y hacia dónde mira el arma (b). Lo que pega
es el cuerpo de cintura para arriba: si se le quitan las piernas y la raíz, el gesto se tiene que seguir entendiendo.
"""
from comun import P, WEAPONS, aimed, clip, held, low, plant, times, unit, unwrap, write

REST=(-18,0,0)  # como lleva Minecraft el brazo con algo en la mano
A={}
SHOWN={}
def pose(weapon,a,b,give=0,l=None,grip=False,lgive=0,**k):
    """el brazo derecho hacia a, el arma hacia b, y el hombro que cede give píxeles. grip: la otra mano, en el arma"""
    w=k.get('waist',(0,0,0)); rot=aimed(weapon,a,b,w); u=unit(_in(w,a)); off=tuple(x*give for x in (u[0],-u[1],u[2]))
    if grip: l=held(weapon,rot,off,w,k.get('wpos',(0,0,0)))[2]
    p=P(l=l or (6.5,11,0),**k); p.b['right_arm']=(rot,off); p.weapon=weapon
    return p
def _in(w,v):
    from comun import tmul, mat
    return tmul(mat(*w),v)
def rest(): p=P(l=(6.5,11,0)); p.b['right_arm']=(REST,(0,0,0)); return p
def strike(name,weapon,text,*keys):
    a=unwrap(clip([*keys,],keys[-1][0])); plant(a); A[f'shu_{name}.release']=a; SHOWN[name]=(weapon,text)

# ── Espada: estocada. La punta manda, y detrás va todo: hombro, cintura y el pie de delante ──
W='netherite_sword'
c=pose(W,(-.35,1,.5),(.1,-.05,-1),waist=(2,38,0),l=(2,5,-9),rl=(-8,0,2),ll=(12,0,-3),head=(0,0,0),rpos=(0,-1,1))
h=pose(W,(.62,.8,-.5),(.02,-.16,-1),give=2.6,waist=(26,-56,0),wpos=(0,-.5,-3),l=(8,5.5,9),rl=(-50,0,2),ll=(46,0,-3),rpos=(0,-3.4,-3),head=(-8,0,0))
h2=pose(W,(.6,.8,-.54),(.02,-.2,-1),give=3,waist=(28,-60,0),wpos=(0,-.6,-3.6),l=(8.4,5,9),rl=(-52,0,2),ll=(48,0,-3),rpos=(0,-3.6,-3.4),head=(-9,0,0))
b=pose(W,(-.2,1,-.3),(0,0,-1),waist=(10,-20,0),l=(7.6,9.6,3),rl=(-20,0,2),ll=(16,0,-3),rpos=(0,-1,-1))
strike('sword',W,'Estocada larga: el cuerpo entero detrás de la punta',(0,c,'linear'),(.08,h,'easeOutCubic'),(.24,h2,'easeOutSine'),(.38,b,'easeInOutSine'),(.5,rest(),'easeInOutSine'))

# ── Hacha: de arriba abajo, y se queda clavada un momento ──
W='netherite_axe'
c=pose(W,(-.05,-1,.1),(0,-.3,1),give=1,waist=(-18,16,0),l=(4,-6,-3),rl=(-14,0,4),ll=(20,0,-4),rpos=(0,.2,1),head=(-8,0,0))
h=pose(W,(.28,1,-.75),(.05,.8,-1),give=2,grip=True,waist=(50,-20,0),wpos=(0,-1,-1),rl=(34,0,5),ll=(-46,0,-5),rpos=(0,-3.6,-2),head=(-22,0,0))
h2=pose(W,(.28,1,-.68),(.05,.9,-1),give=2,grip=True,waist=(54,-21,0),wpos=(0,-1.2,-1),rl=(36,0,5),ll=(-48,0,-5),rpos=(0,-4,-2),head=(-24,0,0))
b=pose(W,(.1,1,-.6),(0,.2,-1),waist=(22,-8,0),l=(6,9,-4),rl=(18,0,4),ll=(-22,0,-4),rpos=(0,-1.4,-1),head=(-6,0,0))
strike('axe',W,'Tajo de arriba abajo, que se queda abajo un momento',(0,c,'linear'),(.1,h,'easeInQuad'),(.16,h2,'easeOutQuad'),(.44,h2,'linear'),(.62,b,'easeInOutSine'),(.8,rest(),'easeInOutSine'))

# ── Tridente: a dos manos, con el hombro izquierdo por delante ──
W='trident'
c=pose(W,(-.45,1,.3),(.12,0,-1),give=1,grip=True,waist=(6,50,0),rl=(16,0,3),ll=(-10,0,-3),rpos=(0,-1,1.5))
h=pose(W,(-.5,1,-.3),(.1,-.03,-1),give=0,grip=True,waist=(26,46,0),wpos=(0,-1,-3.5),rl=(48,0,4),ll=(-44,0,-4),rpos=(0,-3.4,-3),head=(-12,0,0))
h2=pose(W,(-.5,1,-.36),(.1,-.06,-1),give=0,grip=True,waist=(29,44,0),wpos=(0,-1.2,-4),rl=(50,0,4),ll=(-46,0,-4),rpos=(0,-3.7,-3.4),head=(-14,0,0))
b=pose(W,(-.1,1,-.2),(0,0,-1),grip=True,waist=(12,22,0),rl=(20,0,3),ll=(-20,0,-3),rpos=(0,-1.2,-1),head=(-4,0,0))
strike('trident',W,'Embestida a dos manos, con el hombro por delante',(0,c,'linear'),(.1,h,'easeOutQuad'),(.32,h2,'easeOutSine'),(.52,b,'easeInOutSine'),(.7,rest(),'easeInOutSine'))

# ── Maza: todo el peso al suelo, y rebota ──
W='mace'
c=pose(W,(.1,-1,.05),(0,-.2,1),give=2,grip=True,waist=(-20,0,0),rl=(-16,0,4),ll=(-6,0,-4),rpos=(0,1.2,1),head=(-6,0,0))
h=pose(W,(.42,1,-.72),(0,1,-1),give=2.4,grip=True,waist=(66,-6,0),wpos=(0,.6,-1),rl=(48,0,8),ll=(-52,0,-8),rpos=(0,-5.4,-1),head=(-34,0,0))
u=pose(W,(.4,.8,-1),(0,.1,-1),give=2,grip=True,waist=(48,-3,0),wpos=(0,1,0),rl=(40,0,7),ll=(-44,0,-7),rpos=(0,-3.8,-.4),head=(-24,0,0))
h2=pose(W,(.42,1,-.76),(0,.95,-1),give=2.2,grip=True,waist=(62,-5,0),wpos=(0,.4,-.8),rl=(46,0,8),ll=(-50,0,-8),rpos=(0,-5,-1),head=(-32,0,0))
b=pose(W,(.1,1,-.5),(0,.2,-1),waist=(24,0,0),l=(6.4,10,-3.4),rl=(20,0,4),ll=(-22,0,-4),rpos=(0,-1.6,0),head=(-10,0,0))
strike('mace',W,'Mazazo al suelo con todo el peso, y rebota',(0,c,'linear'),(.1,h,'easeInQuad'),(.14,h,'linear'),(.25,u,'easeOutQuad'),(.36,h2,'easeInQuad'),(.58,h2,'linear'),(.8,b,'easeInOutSine'),(1.0,rest(),'easeInOutSine'))

# ── Arco: la flecha ya ha salido. El brazo del arco aguanta y el de la cuerda se va atrás ──
def bow(yaw,up,l,side=-1.5,back=0,**k):
    p=P(waist=(k.pop('lean',0),yaw,0),r=(side,2.6+up,-13+back),l=l,rz=0,**k); return p
c=bow(-46,0,(-.5,.6,-3.2),lean=-2,rl=(-12,0,4),ll=(12,0,-4),rpos=(0,-.3,0))
h=bow(-58,-1.6,(8.5,1,10),lean=-8,back=1.4,rl=(-16,0,5),ll=(18,0,-5),rpos=(0,-.6,1),head=(-3,0,0))
h2=bow(-54,-.2,(9,4,9),lean=-4,back=.4,rl=(-14,0,5),ll=(16,0,-5),rpos=(0,-.5,.6))
strike('bow','bow','El retroceso: el brazo del arco aguanta y el otro se va atrás',(0,c,'linear'),(.07,h,'easeOutCubic'),(.24,h2,'easeInOutSine'),(.5,rest(),'easeInOutSine'))

# ── Lo que tiene que cumplirse ──
LONG={'sword':.5,'axe':.8,'trident':.7,'mace':1.0,'bow':.5}
def check():
    from comun import at
    bad=[]
    for n,(weapon,_) in SHOWN.items():
        a=A[f'shu_{n}.release']
        if a['animation_length']!=LONG[n]: bad.append(f'{n}: dura {a["animation_length"]}')
        reach=[]
        for t in times(a,.02):
            q=lambda b,k: at(a,b,k,t)
            reach+=[(t,p) for p in held(weapon,q('right_arm','rotation'),q('right_arm','position'),q('waist','rotation'),q('waist','position'),q('root','rotation'),q('root','position'))[3:]]
            if min(low(a,t).values())<-.1: bad.append(f'{n}: un pie se hunde a los {t:.2f}')
        far=min([r for r in reach if r[0]<=.12],key=lambda r:r[1][2]); deep=max(reach,key=lambda r:r[1][1])
        print(f'{n}: la punta llega a {-far[1][2]/16:.2f} bloques por delante a los {far[0]:.2f} s; lo más bajo, a {24-deep[1][1]:+.1f} px del suelo a los {deep[0]:.2f} s')
        if deep[1][1]>24.6: bad.append(f'{n}: el arma se mete {deep[1][1]-24:.1f} px en el suelo')
        for b,tr in a['bones'].items():
            for k,keys in tr.items():
                end=list(keys.values())[-1]['vector']
                if any(abs(x-y)>.6 for x,y in zip(end,REST if (b,k)==('right_arm','rotation') else (0,0,0))) and b!='left_arm': bad.append(f'{n}: {b} no acaba en reposo: {end}')
    return bad
def sheet():
    """dos láminas: en el suelo, y en el aire con las piernas de aire.py debajo"""
    import ensenar
    rows,air=[],[]
    for n,(weapon,text) in SHOWN.items():
        f=f'nen_shu:shu_{n}.release'; L=LONG[n]; ts=[0,.05,.1,.2,round(L*.55,2),round(L*.8,2),L]
        rows.append((f'shu_{n}   ·   {text}',[(f'{f}:{t}',0,f'{t:.2f} s') for t in ts],ensenar.SIDE,'gon',weapon))
        rows.append(('',[(f'{f}:{t}',0,f'{t:.2f} s') for t in ts],ensenar.CORNER,'gon',weapon))
    # sin sus piernas ni su raíz: en el aire, con las comunes de aire.py debajo
    HIT={'sword':.1,'axe':.12,'trident':.12,'mace':.12,'bow':.08}
    for n,(weapon,_) in SHOWN.items():
        f=f'nen_shu:shu_{n}.release'
        air.append((f'shu_{n}   ·   En el aire: el mismo golpe, con las piernas de caer',[(f'{f}:{t}+nen_air:air.fall:{t}',.5,f'{t:.2f} s') for t in (0,.05,HIT[n],.2,round(LONG[n]*.55,2),round(LONG[n]*.8,2),LONG[n])],ensenar.SIDE,'gon',weapon))
    return [('gestos-shu.jpg','Un golpe por arma, con Shu',rows),('gestos-shu-aire.jpg','Los mismos golpes, en el aire',air)]
if __name__=='__main__':
    write('nen_shu.animation.json',A)
    bad=check(); print(len(A),'animaciones;',*(bad or ['todo en su sitio']),sep='\n  ' if bad else ' ')
    raise SystemExit(bool(bad))
