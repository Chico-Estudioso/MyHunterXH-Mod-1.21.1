# Repinta cada modelo y mira si la textura sale igual que la guardada
import subprocess,sys,pathlib
from PIL import Image, ImageChops
T=pathlib.Path('../../src/main/resources/assets/myhunterxh/textures/entity'); B=pathlib.Path('../../build/modelos')
for i in sys.argv[1:]:
    r=subprocess.run([sys.executable,'hacer.py',i],capture_output=True,text=True,encoding='utf8')
    if r.returncode: print(i,'FALLA',r.stderr[-200:]); continue
    a=list(T.rglob(i+'.png')); b=[p for p in B.glob(i+'.png')]
    if not a or not b: print(i,'sin archivo',a,b); continue
    x,y=Image.open(a[0]).convert('RGBA'),Image.open(b[0]).convert('RGBA')
    print(i,'igual' if x.size==y.size and ImageChops.difference(x,y).getbbox() is None else 'DISTINTA')
