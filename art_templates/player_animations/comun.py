"""Lo que comparten los scripts de las animaciones del jugador: la postura (P), el gesto (clip) y lo que se comprueba antes de escribirlo.

    generar.py  las de cargar y soltar un Hatsu   → nen_cast, nen_cast_fp
    aire.py     las piernas en el aire y al caer  → nen_air
    shu.py      un golpe por tipo de arma         → nen_shu
    ensenar.py  las dibuja fuera del juego, con el mismo código que él

Medidas en píxeles del modelo. x: la derecha del jugador es negativa; y: hacia abajo, con el suelo en 24; z: delante es negativo. En los giros,
x positivo lleva hacia atrás una pierna o un brazo que cuelgan, y dobla hacia delante lo que va de pie (la cintura). En las posiciones, y positivo sube.
"""
import json, math, os
HERE=os.path.dirname(os.path.abspath(__file__))
OUT=os.path.join(HERE,'../../src/main/resources/assets/myhunterxh/player_animations')
def mat(x,y,z):
    x,y,z=[math.radians(a) for a in (x,y,z)]
    cx,sx,cy,sy,cz,sz=math.cos(x),math.sin(x),math.cos(y),math.sin(y),math.cos(z),math.sin(z)
    return [[cz*cy,cz*sy*sx-sz*cx,cz*sy*cx+sz*sx],[sz*cy,sz*sy*sx+cz*cx,sz*sy*cx-cz*sx],[-sy,cy*sx,cy*cx]]
def tmul(m,v): return [sum(m[r][c]*v[r] for r in range(3)) for c in range(3)]
R=lambda v:[round(a,1) for a in v]
class P:
    """una postura: objetivos de las manos en el espacio del modelo (y hacia abajo, -z delante, -x derecha)"""
    def __init__(s,waist=(0,0,0),wpos=(0,0,0),root=(0,0,0),rpos=(0,0,0),head=(0,0,0),r=None,l=None,rl=(0,0,0),ll=(0,0,0),rz=0,lz=0):
        s.b={}
        s.b['waist']=(waist,wpos); s.b['root']=(root,rpos); s.b['head']=(head,(0,0,0))
        s.b['right_leg']=(rl,(0,0,0)); s.b['left_leg']=(ll,(0,0,0))
        W=mat(*waist)
        for side,t,tw in (('right_arm',r,rz),('left_arm',l,lz)):
            if t is None: continue
            sh=[-5,2,0] if side[0]=='r' else [5,2,0]
            # objetivo en el espacio del tronco
            q=[t[0]-wpos[0],t[1]-12+wpos[1],t[2]-wpos[2]]
            q=tmul(W,q); q[1]+=12
            d=[q[i]-sh[i] for i in range(3)]; n=math.sqrt(sum(a*a for a in d)); u=[a/n for a in d]
            # la mano está a 9 px del hombro; el hombro cede hasta 3
            give=max(-3,min(3,n-9)); pos=[u[0]*give,-u[1]*give,u[2]*give]
            x=-math.degrees(math.acos(max(-1,min(1,u[1])))); y=math.degrees(math.atan2(-u[0],-u[2]))
            s.b[side]=((x,y,tw),pos)
def clip(keys,length,loop='hold_on_last_frame'):
    """keys: [(t, P, easing)]"""
    bones={}
    for t,p,e in keys:
        for b,(rot,pos) in p.b.items():
            d=bones.setdefault(b,{'rotation':{},'position':{}})
            for k,v in (('rotation',rot),('position',pos)):
                d[k][f'{t:.2f}']={'vector':R(v),'easing':e}
    for b in list(bones):
        for k in ('rotation','position'):
            if all(all(abs(a)<1e-6 for a in v['vector']) for v in bones[b][k].values()): del bones[b][k]
        if not bones[b]: del bones[b]
    return {'loop':loop,'animation_length':length,'bones':bones}
def unwrap(c):
    for b in c['bones'].values():
        r=b.get('rotation')
        if not r: continue
        prev=None
        for k in r:
            v=r[k]['vector']
            if prev:
                for i in range(3):
                    while v[i]-prev[i]>180: v[i]=round(v[i]-360,1)
                    while v[i]-prev[i]<-180: v[i]=round(v[i]+360,1)
            prev=v
    return c

def spin(c,*keys):
    """las vueltas del cuerpo entero, cabeza incluida, que también se ven andando: [(t, grados, lo que sube, easing)]. Va después de unwrap: aquí 720 son dos vueltas"""
    c['bones']['spin']={'rotation':{f'{t:.2f}':{'vector':[0,round(a,1),0],'easing':e} for t,a,_,e in keys}}
    if any(up for _,_,up,_ in keys): c['bones']['spin']['position']={f'{t:.2f}':{'vector':[0,round(up,1),0],'easing':e} for t,_,up,e in keys}
    return c

# ── El arma en la mano derecha ──
def mul(m,v): return [sum(m[r][c]*v[c] for c in range(3)) for r in range(3)]
def mm(a,b): return [[sum(a[r][k]*b[k][c] for k in range(3)) for c in range(3)] for r in range(3)]
def unit(v): n=math.sqrt(sum(a*a for a in v)); return [a/n for a in v]
def cross(a,b): return [a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]]
def _held(p,rot,move,k):
    """un punto del dibujo del arma (en bloques, de 0 a 1) en el espacio del brazo, en píxeles: ItemInHandLayer y el «display» de su modelo"""
    q=[k*(a-.5) for a in p]
    for axis in (2,1,0): q=mul(mat(*[rot[i] if i==axis else 0 for i in range(3)]),q)
    q=[q[i]+move[i]/16+(1/16,.125,-.625)[i] for i in range(3)]
    return [16*a for a in mul(mat(-90,0,0),mul(mat(0,180,0),q))]
_px=lambda x,y: ((x+.5)/16,1-(y+.5)/16,.5)
# por arma: la empuñadura, la punta y, en las que se cogen con las dos manos, por dónde va la otra; y después, sus esquinas. Píxeles del dibujo; en el tridente, de su modelo
WEAPONS={}
for _n,_q,_d in (('netherite_sword',((2,13),(15,0),(1,14),(15,0)),((0,-90,55),(0,4,.5),.85)),('netherite_axe',((4,13),(12,3),(8,9),(9,1),(14,3),(13,8)),((0,-90,55),(0,4,.5),.85)),
                         ('mace',((3,12),(12,3),(5,10),(9,3),(12,0),(15,3),(12,6)),((0,-90,55),(0,4,1),1)),('bow',((8,7),(2,2),(8,7),(2,13),(13,2)),((-80,260,-40),(-1,-2,2.5),.9))):
    WEAPONS[_n]=[_held(_px(*q),*_d) for q in _q]
WEAPONS['trident']=[_held((0,-y/16,0),(0,60,0),(11,17,-2),1) for y in (14,-4,4,-4,27)]
def aimed(weapon,a,b,waist=(0,0,0)):
    """los giros del brazo derecho para que cuelgue hacia a y el arma apunte lo más cerca que pueda de b (el arma va casi a escuadra con el brazo). a y b, vistos desde fuera"""
    g,t=WEAPONS[weapon][:2]; w=[t[i]-g[i] for i in range(3)]; w[1]=0; w=unit(w); W=mat(*waist)
    a,b=unit(tmul(W,a)),unit(tmul(W,b)); d=sum(x*y for x,y in zip(a,b)); b=unit([y-d*x for x,y in zip(a,b)])
    F,T=[(0,1,0),w,cross((0,1,0),w)],[a,b,cross(a,b)]
    m=[[sum(T[k][r]*F[k][c] for k in range(3)) for c in range(3)] for r in range(3)]
    return tuple(math.degrees(x) for x in (math.atan2(m[2][1],m[2][2]),math.asin(max(-1,min(1,-m[2][0]))),math.atan2(m[1][0],m[0][0])))
def held(weapon,rot,off,waist,wpos=(0,0,0),root=(0,0,0),rpos=(0,0,0)):
    """dónde quedan la empuñadura, la punta, el sitio de la otra mano y las esquinas, vistos desde fuera"""
    out=[]
    for q in WEAPONS[weapon]:
        q=mul(mat(*rot),q); q=[q[0]-5+off[0],q[1]+2-off[1]-12,q[2]+off[2]]
        q=mul(mat(*waist),q); q=[q[0]+wpos[0],q[1]+12-wpos[1]-24,q[2]+wpos[2]]
        q=mul(mat(*root),q); out.append([q[0]+rpos[0],q[1]+24-rpos[1],q[2]+rpos[2]])
    return out

# ── Lo que se mira antes de escribir un archivo ──
EASE={'linear':lambda t:t,'easeInOutSine':lambda t:.5-.5*math.cos(t*math.pi),'easeOutSine':lambda t:math.sin(t*math.pi/2),'easeInSine':lambda t:1-math.cos(t*math.pi/2),'easeOutQuad':lambda t:1-(1-t)**2,
      'easeInQuad':lambda t:t*t,'easeInCubic':lambda t:t**3,'easeOutCubic':lambda t:1-(1-t)**3,'easeOutBack':lambda t:1+2.70158*(t-1)**3+1.70158*(t-1)**2}
def track(t,when):
    """una pista (los fotogramas de un hueso) en un momento, como la lee PoseClip"""
    keys=[(float(k),v['vector'],v['easing']) for k,v in t.items()]
    a=keys[0]
    for b in keys:
        if b[0]>=when: break
        a=b
    f=1 if b[0]<=a[0] else max(0,min(1,(when-a[0])/(b[0]-a[0])))
    f=EASE[b[2]](f)
    return [a[1][i]+(b[1][i]-a[1][i])*f for i in range(3)]
def at(anim,bone,what,when):
    b=anim['bones'].get(bone,{}); return track(b[what],when) if what in b else [0,0,0]
LEGS={'right_leg':-1.9,'left_leg':1.9}
def corners(anim,when):
    """las ocho esquinas de cada pierna, con su altura sobre el suelo: {pierna: [(x, alto, z, si es de arriba)…]}"""
    R=mat(*at(anim,'root','rotation',when)); rp=at(anim,'root','position',when); out={}
    for leg,x0 in LEGS.items():
        L=mat(*at(anim,leg,'rotation',when)); p=at(anim,leg,'position',when); out[leg]=[]
        for x in (-2,2):
            for y in (0,12):
                for z in (-2,2):
                    q=[sum(L[r][c]*(x,y,z)[c] for c in range(3)) for r in range(3)]
                    q=[q[0]+x0+p[0],q[1]+12-p[1]-24,q[2]+p[2]]
                    q=[sum(R[r][c]*q[c] for c in range(3)) for r in range(3)]
                    out[leg].append((q[0]+rp[0],-(q[1]-rp[1]),q[2]+rp[2],y==0))
    return out
def low(anim,when):
    """lo más bajo de cada pierna: negativo, se hunde"""
    return {leg:min(c[1] for c in cs) for leg,cs in corners(anim,when).items()}
def times(anim,step=.02):
    n=max(1,round(anim['animation_length']/step)); return [anim['animation_length']*i/n for i in range(n+1)]
def plant(anim,step=.02):
    """la raíz baja lo justo: se apunta un fotograma cada dos centésimas y en cada uno se corrige la altura de cada pierna, para que toque el suelo sin hundirse"""
    b=anim['bones']; ts=times(anim,step)
    baked={leg:{k:{f'{t:.2f}':{'vector':[round(a,2) for a in at(anim,leg,k,t)],'easing':'linear'} for t in ts} for k in ('rotation','position')} for leg in ('right_leg','left_leg')}
    b['root']={**({'rotation':b['root']['rotation']} if 'rotation' in b['root'] else {}),'position':{f'{t:.2f}':{'vector':[round(a,2) for a in at(anim,'root','position',t)],'easing':'linear'} for t in ts}}; b.update(baked)
    for t in ts:
        for leg,h in low(anim,t).items(): baked[leg]['position'][f'{t:.2f}']['vector'][1]=round(baked[leg]['position'][f'{t:.2f}']['vector'][1]-h,2)+0.
def write(file,anims):
    """una clave por línea: se lee, y se compara bien en un PR"""
    rows=[]
    for name,a in anims.items():
        bones=[]
        for b,tracks in a['bones'].items():
            parts=[]
            for k,keys in tracks.items():
                parts.append(f'     "{k}": {{\n'+',\n'.join(f'      "{t}": {json.dumps(v)}' for t,v in keys.items())+'\n     }')
            bones.append(f'    "{b}": {{\n'+',\n'.join(parts)+'\n    }')
        rows.append(f'  "{name}": {{\n   "loop": {json.dumps(a["loop"])},\n   "animation_length": {a["animation_length"]},\n   "bones": {{\n'+',\n'.join(bones)+'\n   }\n  }')
    text='{\n "format_version": "1.8.0",\n "animations": {\n'+',\n'.join(rows)+'\n }\n}\n'
    json.loads(text)
    with open(os.path.join(OUT,file),'w',encoding='utf-8',newline='\n') as f: f.write(text)
