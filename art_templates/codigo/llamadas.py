"""Lo que javac no ve aquí porque faltan las clases de Minecraft: llamadas Clase.metodo(…) a clases del mod con un método que no es público desde otro
paquete, o con un número de argumentos que no existe; records que pisan un componente con un método de otro tipo; y métodos que tapan uno de la clase de
arriba con otro tipo de vuelta, menos visibles o sin ser estáticos los dos. Desde la raíz: python3 art_templates/codigo/llamadas.py"""
import os,re,sys
R='src/main/java/'
def clean(s):
    s=re.sub(r'"""(.*?)"""',lambda m:'""'+'\n'*m.group(0).count('\n'),s,flags=re.S)
    s=re.sub(r'"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])\'','""',s)
    s=re.sub(r'/\*.*?\*/',lambda m:'\n'*m.group(0).count('\n'),s,flags=re.S)
    return re.sub(r'//[^\n]*','',s)
def close(s,i):
    n=0
    for j in range(i,len(s)):
        if s[j] in '([{': n+=1
        elif s[j] in ')]}':
            n-=1
            if n==0: return j
    return -1
def generic(s):
    while True:
        t=re.sub(r'<[\w\s,.?&\[\]]*>','',s)
        if t==s: return s
        s=t
def count(a):
    a=generic(a)
    if not a.strip(): return 0
    n=0; c=1
    for ch in a:
        if ch in '([{': n+=1
        elif ch in ')]}': n-=1
        elif ch==',' and n==0: c+=1
    return c
src={}
for d,_,fs in os.walk(R):
    for f in fs:
        if f.endswith('.java'): src[os.path.join(d,f)]=clean(open(os.path.join(d,f),encoding='utf8').read())
decl=re.compile(r'(?:^|[;{}])\s*((?:@\w+(?:\([^)]*\))?\s+)*)((?:(?:public|protected|private|static|final|abstract|synchronized|default)\s+)*)(?:<[^>]+>\s*)?([\w.]+(?:<[^;(){}]*>)?(?:\[\])*)\s+(\w+)\s*\(')
cls={}; out=[]; full={}; above={}; where={}
for p,s in src.items():
    name=os.path.basename(p)[:-5]; pkg=os.path.dirname(p)[len(R):].replace('/','.')
    m=re.search(r'\b(class|interface|enum|record)\s+'+name+r'\b([^{]*)\{',s)
    if not m: continue
    kind=m.group(1); head=m.group(2); body=s[m.end()-1:close(s,m.end()-1)+1]
    # solo lo de primer nivel
    top=[];n=0
    for ch in body:
        if ch=='{': n+=1; top.append('{' if n<=2 else ' ')
        elif ch=='}': top.append('}' if n<=2 else ' '); n-=1
        else: top.append(ch if n==1 else ('\n' if ch=='\n' else ' '))
    top=''.join(top); ms={}
    for k in decl.finditer(top):
        mods,ret,mn=k.group(2),k.group(3),k.group(4)
        if ret in('return','new','else','throw','case','assert','yield'): continue
        a=top[k.end():close(top,k.end()-1)]
        ms.setdefault(mn,[]).append((count(a),'...' in a,'public' in mods or kind=='interface','static' in mods,ret))
        vis=3 if 'public' in mods or kind=='interface' else 2 if 'protected' in mods else 0 if 'private' in mods else 1
        types=tuple(x.split()[-2].split('.')[-1] for x in re.split(r',(?![^<]*>)',re.sub(r'@\w+(?:\([^)]*\))?|\bfinal\b','',generic(a))) if len(x.split())>1)
        full.setdefault(name,{})[mn,types]=(vis,'static' in mods,ret,s.count('\n',0,m.end()-1)+top.count('\n',0,k.start(4))+1)
    sup=bool(re.search(r'\b(extends|implements)\b',head)) or kind in('enum','record')
    cls[name]=(pkg,ms,sup,kind); up=re.search(r'\bextends\s+(\w+)',generic(head)); above[name]=up.group(1) if up and kind=='class' else None; where[name]=p
    if kind=='record':
        comps={c.split()[-1]:generic(c).split()[-2].split('.')[-1] for c in re.split(r',(?![^<]*>)',head[head.index('(')+1:close(head,head.index('('))]) if len(c.split())>1}
        for c,t in comps.items():
            for a in ms.get(c,[]):
                if a[0]==0 and generic(a[4])!=t: out.append(f'{p}: record: {c}() devuelve {a[4]} y el componente es {t}')
for name,ms in full.items():
    for sig,(vis,static,ret,line) in ms.items():
        over=above.get(name)
        while over:
            if sig in full.get(over,{}):
                v,st,r,_=full[over][sig]; near=cls[over][0]==cls[name][0]
                if v==0 or v==1 and not near: break
                a,b=generic(ret).split('.')[-1],generic(r).split('.')[-1]; t=a # un tipo más concreto vale
                while t and t!=b: t=above.get(t)
                why=[w for bad,w in ((vis<v,'es menos visible'),(static!=st,'uno es estático y el otro no'),(static and a!=b and not t,f'devuelve {a} y no {b}')) if bad]
                if why: out.append(f'{where[name]}:{line}: {sig[0]} tapa el de {over}: '+' y '.join(why))
                break
            over=above.get(over)
call=re.compile(r'(?<![\w.])(?<!new )([A-Z]\w*)\.(\w+)\(')
for p,s in src.items():
    pkg=os.path.dirname(p)[len(R):].replace('/','.')
    inner=set(re.findall(r'\b(?:class|enum|record|interface) (\w+)',s)); own=os.path.basename(p)[:-5]
    imp={i.split('.')[-1]:i for i in re.findall(r'import (?:static )?([\w.]+);',s)}
    for m in call.finditer(s):
        c,mn=m.groups()
        if c not in cls or (c in inner and c!=own): continue
        cp,ms,sup,kind=cls[c]
        if c in imp and not imp[c].startswith(cp+'.'+c): continue
        if c not in imp and cp!=pkg: continue
        if mn not in ms: continue # heredado, o de un enum
        n=count(s[m.end():close(s,m.end()-1)]); line=s.count('\n',0,m.start())+1
        fit=[x for x in ms[mn] if x[0]==n or x[1] and n>=x[0]-1]
        if not fit:
            if not sup or kind in('enum','record'): out.append(f'{p}:{line}: {c}.{mn} con {n} argumentos; hay {sorted({x[0] for x in ms[mn]})}')
        elif cp!=pkg and not any(x[2] for x in fit): out.append(f'{p}:{line}: {c}.{mn} no es público')
print('\n'.join(sorted(set(out))) or 'Bien.')
