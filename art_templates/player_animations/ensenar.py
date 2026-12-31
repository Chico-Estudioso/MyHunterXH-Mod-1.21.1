"""Dibuja los gestos del jugador fuera del juego, con el código que los mueve en él (PoseRig y PoseClip). Queda en build/gestos/.

    python ensenar.py aire [lamina|prueba]     las piernas en el aire
    python ensenar.py shu [lamina|prueba]      los golpes con Shu
    python ensenar.py ver nen_cast:fist.charge+nen_air:air.rise 0 0.1 0.25 [--arma netherite_sword] [--alto 1]    lo que sea, en tira: de lado, de frente y a tres cuartos

«prueba» deja la tira en build/gestos/; «lamina», además, la imagen de docs/img.
"""
import json, os, subprocess, sys
from pathlib import Path
HERE=Path(__file__).resolve().parent
REPO=HERE.parents[1]
sys.path[:0]=[str(HERE),str(HERE.parent/'hatsus')]
import dibujar
OUT=REPO/'build/gestos'
SIDE,FRONT,CORNER,BACK=(90,6),(0,6),(38,12),(142,14)

def jar():
    """las texturas de Minecraft que deja NeoForge al compilar: de aquí o de la copia de al lado"""
    for up in (REPO,*REPO.parents[:3]):
        for f in (up/'build/moddev/artifacts').glob('*client-extra*resources.jar'): return f
    sys.exit('Falta compilar una vez: ./gradlew compileJava')
def compiled():
    base=dibujar.compiled(); where=OUT/'clases'; src=HERE/'Gestos.java'; done=where/'Gestos.class'
    where.mkdir(parents=True,exist_ok=True)
    if not done.exists() or done.stat().st_mtime<src.stat().st_mtime: subprocess.run(['javac','-encoding','UTF-8','-cp',base,'-d',where,src],check=True)
    return f"{where}{os.pathsep}{base}"
def shoot(sets):
    """cada tanda: (nombre, (ancho, alto), (giro, inclinación), piel, arma, [foto…]); cada foto, (capas, alto). Todas en el mismo arranque de Java"""
    OUT.mkdir(parents=True,exist_ok=True); args=[]
    for name,(w,h),(turn,tilt),skin,item,shots in sets: args+=[name,w,h,turn,tilt,skin,item or '-',';'.join(f'{layers}@{lift}' for layers,lift in shots)]
    subprocess.run(['java','-cp',compiled(),'Gestos',str(REPO),str(jar()),str(OUT),*map(str,args)],check=True)
    return [[OUT/f'{s[0]}_{i:03d}.png' for i in range(len(s[5]))] for s in sets]
def length(layer):
    file,name=layer.split(':'); return json.loads((REPO/f'src/main/resources/assets/myhunterxh/player_animations/{file}.animation.json').read_text(encoding='utf-8'))['animations'][name]['animation_length']
def strip(title,rows,file,size=(230,270),width=1800):
    """rows: (texto, [(capas, alto, pie)…], (giro, inclinación), piel, arma)"""
    photos=shoot([(f'{Path(file).stem}{i}',size,view,skin,item,[(l,up) for l,up,_ in cells]) for i,(_,cells,view,skin,item) in enumerate(rows)])
    dibujar.sheet(title,[(row[0],[(p,c[2]) for p,c in zip(ps,row[1])]) for row,ps in zip(rows,photos)],file,width)

def main(a):
    if a[0]=='aire':
        import aire
        for file,title,names in aire.SHEETS:
            to=(REPO/'docs/img'/file) if 'lamina' in a else OUT/file
            if isinstance(names[0],tuple): strip(title,[(f'{n}   ·   {t}',[(f'{o}+nen_air:{n}:{u}' if o else f'nen_air:{n}:{u}',l,f'{u:.2f} s') for u,l in ws],v,'gon','') for n,o,t,ws,v in names],to); continue
            # las que llegan y se quedan: dos por fila, con su gesto encima
            sets=[]
            for n in names:
                g,_=aire.OWN[n]; full=length(f'nen_cast:{g}.charge')
                shots=lambda ts: [(f'nen_cast:{g}.charge:{min(full,u*2)}+nen_air:{n}:{u}',.7) for u in ts]
                sets+=[(n+'.lado',(200,250),SIDE,'gon','',shots((.08,.16,.3))),(n+'.frente',(200,250),FRONT,'gon','',shots((.3,))),(n+'.tres',(200,250),CORNER,'gon','',shots((.3,)))]
            ps=shoot(sets); rows=[]
            for i,n in enumerate(names): rows.append((f'{n}   ·   {aire.OWN[n][1]}',list(zip(ps[3*i]+ps[3*i+1]+ps[3*i+2],('0.08 s','0.16 s','0.30 s','de frente','a tres cuartos')))))
            dibujar.sheet(title,rows,to,1500)
    elif a[0]=='shu':
        import shu
        for file,title,rows in shu.sheet():
            rows=[r for r in rows if len(a)<3 or a[2] in str(r[1][0][0])]
            if rows: strip(title,rows,(REPO/'docs/img'/file) if 'lamina' in a else OUT/file,(250,220))
    else:
        item=a[a.index('--arma')+1] if '--arma' in a else ''; up=float(a[a.index('--alto')+1]) if '--alto' in a else 0
        stop=min([i for i,x in enumerate(a) if x.startswith('--')] or [len(a)])
        layers=a[1].split('+'); ts=[float(x) for x in a[2:stop]] or [length(layers[-1])*i/7 for i in range(8)]
        cells=[('+'.join(f'{l}:{t}' for l in layers),up,f'{t:.2f} s') for t in ts]
        strip(a[1],[(n,cells,v,'gon',item) for n,v in (('De lado',SIDE),('De frente',FRONT),('A tres cuartos',CORNER))],OUT/'ver.jpg')
if __name__=='__main__': main(sys.argv[1:])
