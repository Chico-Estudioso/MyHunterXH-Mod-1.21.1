"""Desde la raíz, python art_templates/races/taller.py. Genera el ensayo de Blockbench."""
from copy import deepcopy
import json
from pathlib import Path
from PIL import Image, ImageColor
from relieves import PARTS
from piezas import PIECES
from generar import Skin, HEAD, BODY, ARM_L, ARM_R, LEG_L, LEG_R

BUILD = Path('build/razas')
ART = Path('src/main/resources/assets/myhunterxh/textures/entity')
RACES = ['vampiro', 'automata', 'agua', 'lobo', 'canibal']
SETS = [[], *[[name] for name in RACES],
        ['ojo_rapaz', 'garras', 'forro_cuero', 'corvejones', 'corazon_alfa'],
        ['hocico_injertado', 'tendones', 'forro_escamas', 'almohadillas', 'glandula']]
# Mismo orden que Piece.java, primera y segunda alternativa de cada sitio.
OUTFITS = [[race, *list(PIECES)[i*10+j:i*10+10:2]] for i,race in enumerate(RACES) for j in (0,1)]
PLAYER = json.loads(Path('docs/blockbench/jugador.geo.json').read_text())['minecraft:geometry'][0]['bones'][2:]
DYES = dict(ivory='fff4d9', pale='edc7c4', inner='ca716f', ruby='ed183b', velvet='4d0f29', scarlet='cf193e',
            gold='e0a653', steel='a0aec0', iron='48566d', lamp='54dff5', vent='5c748a',
            fin='278ea7', scale='295e86', aqua='88f9e6', fur='735746', darkfur='483634', muzzle='b3997d',
            chin='e5d0ac', nose='29202a', chitin='401227', vein='bb1241', ink='200f1c', hide='965230',
            iris='ffad21', sinew='edbb97', pad='985661', copper='c55a34', bronze='9c4524', amber='ffad21',
            moss='468348', acid='a4e751',
            blood='a30c2f', leather='865751', membrane='71112a', fog='d8d0eb', glass='c5dded',
            phial='dc143c', pearl='fff8fc', frost='a8dbff', indigo='394ea4', hazard='ffbe23',
            wire='cd7736', radar='125140', tread='464556', sun='ffda63', signal='48f9a3',
            abyss='171c51', mint='76f8cb', river='51a5fa', sea='2048aa', jade='137f68',
            foam='e2feff', rain='afccef', ice='c6eeff', swamp='506730', leaf='95bc43',
            petal='ffbfd8', heat='f17a3d', strap='9c5e33', mane='b38353', war='b92d1f',
            suede='75614c', cord='553b30', scar='da766c', moon='d4dcfa', ember='ff2042',
            callus='9f7265', muscle='c73648', bile='717626', sulfur='e0ec53')


def paint(im, mat, u, v, w, h, light):
    """Dos píxeles por unidad. Los bordes claros marcan el metal, los mechones y las escamas se solapan."""
    dye = ImageColor.getrgb('#' + DYES[mat])
    for y in range(h):
        for x in range(w):
            rgb = dye
            t = y / max(1, h-1)
            k = 1.08 - .32*t
            edge = min(x, w-1-x, y, h-1-y)
            i = (17*x + 7*y + x*y) % 13
            if mat == 'hazard':
                k = .1 if (x+y)%7 < 3 else 1.15
            elif mat == 'tread':
                k = 1.6 if (x+y//2)%4 == 1 else .54 if (x+y//2)%4 == 2 else .81
            elif mat == 'radar':
                if (x,y) in ((2,2),(4,5),(6,3)): rgb, k = (83,255,162), 1.13
                elif (x,y) == (1,5): rgb, k = (255,50,73), 1
                else: k = .32 if not edge else .78 if (x+y)%2 else 1.25
            elif mat == 'moon':
                corner = min(x,w-1-x)+min(y,h-1-y)
                if min(w,h) >= 6 and corner < 2: continue
                k = .69 if corner == 2 or not edge else 1.1-.18*t
                if (x,y) in ((2,3),(3,3),(4,5),(5,4)): k = .72
            elif mat == 'phial':
                k = .58 if not edge else 1.18-.38*t
                if x == 1 and 1 <= y < h//2: rgb = (255,172,184)
            elif mat in ('strap','cord','leather','callus','suede'):
                k = 1.24 if y == 0 else .58 if y == h-1 else k+.09*(i%3-1)
                if mat == 'strap' and x%4 == 1 and y == 1: rgb = (244,177,93)
            elif mat == 'fog':
                if y == 0 and x%5 in (0,1): continue
                k = .72 if y == 0 else .92 + .16*(i%3)
            elif mat in ('ice','frost','foam','sea','river','rain','mint','glass'):
                k += .19 if (x+y)%5 == 1 or y == 0 else -.13 if not edge else 0
            elif mat == 'membrane':
                if w == 6 and h >= 8 and h-y <= (0,1,2,2,1,0)[x]: continue
                k = 1.69 if x == 0 or y == 0 else 1.22-.61*t
            elif mat in ('steel', 'iron', 'gold', 'bronze', 'vent','wire'):
                k = 1.28 if y == 0 else .58 if not edge else .96-.17*t
                if mat == 'vent' and edge and y%3 == 1: k = .32
                if min(x, w-x-1) == 1 and min(y, h-y-1) == 1 and min(w,h) >= 6: k = .39
            elif mat in ('lamp', 'ruby', 'amber', 'acid', 'iris','sun','ember','sulfur'):
                k = .85 if not edge else 1.55-.6*t
                if (x == 1 and y == 1) or (mat == 'lamp' and edge > 1): k = 1.9
                if mat == 'iris' and x in (2, 3) and 1 <= y < h-1: k = .13
            elif mat in ('fur', 'darkfur', 'muzzle', 'chin','mane'):
                k += ((x*7 + y//3*3) % 5 - 2)*.09 + (.16 if i < 2 else 0)
            elif mat in ('scale', 'copper'):
                k = (.68, .95, 1.26)[(y + ((x + 2*(y//3))//2)%2) % 3]
            elif mat == 'fin':
                k = (1.45 if not edge else 1.13 if (x+y)%5 == 0 else .92) - .24*t
            elif mat in ('vein', 'chitin','blood','muscle'):
                k = .58 if not edge else 1.9 if (x+y//2)%4 == 1 else 1.12
            elif mat == 'hide' and not edge:
                k = 1.75 if (x+y)%3 == 1 else .49
            elif mat == 'sinew':
                k = 1.15 if not y else .73
            else:
                k += .16 if not y else -.16 if not edge else .06 if i == 0 else 0
            c = tuple(min(255, int(n*k*light + max(0, k-1.23)*163)) for n in rgb)
            im.putpixel((u+x, v+y), c)


def pack(pieces=False):
    # Las parejas idénticas comparten UV. Se empaquetan por altura y se comprueba cada huella completa.
    sizes = {(mat, *c['size']) for parts in PARTS.values() for _, mat, c in parts}
    im = Image.new('RGBA', (256, 256))
    uv = {}
    u = v = row = 0
    order = sorted(sizes, key=lambda a: (-(a[2]+a[3]), a))
    if pieces:
        extra = {(m,*c['size']) for parts in PIECES.values() for _,m,c in parts} - sizes
        order += sorted(extra, key=lambda a: (-(a[2]+a[3]), -(a[1]+a[3]), a))
    occupied = [0]*128
    for mat, w, h, d in order:
        width, height = 2*(w+d), h+d
        if (mat,w,h,d) in sizes:
            if u + width > 128:
                v += row
                u = row = 0
        else:
            # Encajar las piezas en los huecos sin desplazar las UV del primer .bbmodel.
            mask = (1 << width)-1
            for v in range(129-height):
                row_mask = 0
                for used in occupied[v:v+height]: row_mask |= used
                u = next((x for x in range(129-width) if not row_mask & (mask << x)), None)
                if u is not None: break
            assert u is not None, (mat,w,h,d)
        assert v+height <= 128, (mat, v+height)
        for y in range(v,v+height):
            mask = ((1 << width)-1) << u
            assert not occupied[y] & mask
            occupied[y] |= mask
        uv[mat,w,h,d] = [u,v]
        faces = [(d,0,w,d,1.08), (d+w,0,w,d,.67), (0,d,d,h,.9),
                 (d,d,w,h,1), (w+d,d,d,h,.9), (w+2*d,d,w,h,.95)]
        for x,y,a,b,k in faces:
            paint(im, mat, 2*(u+x), 2*(v+y), 2*a, 2*b, k)
        row = max(row, h+d)
        u += 2*(w+d)
    for parts in (PARTS | PIECES if pieces else PARTS).values():
        for _, mat, c in parts:
            c['uv'] = uv[mat, *c['size']]
    return im


def offset(point, dx):
    return [round(point[0]+dx, 3), *point[1:]]


def mannequin():
    """Skin de ensayo, con los ojos en la quinta fila."""
    m = Skin(17)
    hair, skin, shirt, boot = (61,42,45), (207,146,108), (61,85,110), (60,44,47)
    for k in HEAD:
        m.fill(HEAD[k], 0, 0, 8, 8, hair, rough=7)
        m.fill(BODY[k], 0, 0, 8, 12, shirt, rough=5)
        for arm, leg in ((ARM_L, LEG_L), (ARM_R, LEG_R)):
            m.fill(arm[k], 0, 0, 4, 12, skin, rough=4)
            if k != 'd': m.fill(arm[k], 0, 0, 4, 4, shirt, rough=6)
            m.fill(leg[k], 0, 0, 4, 12, boot, rough=4)
            if k != 'd': m.fill(leg[k], 0, 0, 4, 9, (45,48,66), rough=5)
        if k not in 'td':
            m.fill(BODY[k], 0, 10, 8, 12, boot)
            m.fill(BODY[k], 0, 9, 8, 10, (40,52,71))
    f = HEAD['f']
    m.fill(f, 0, 2, 8, 8, skin, rough=4)
    m.fill(HEAD['d'], 0, 0, 8, 8, skin)
    m.fill(HEAD['r'], 4, 4, 8, 8, skin)
    m.fill(HEAD['l'], 0, 4, 4, 8, skin)
    for x in (0,1,3,7): m.dot(f,x,2,hair)
    for x in (1,2,5,6):
        m.dot(f,x,4,(238,226,210) if x in (1,6) else (37,52,57))
    m.fill(f, 3, 6, 5, 7, (145,75,63))
    m.fill(BODY['f'], 2, 0, 6, 1, skin)
    m.fill(BODY['f'], 3, 1, 5, 2, skin)
    m.fill(BODY['f'], 3, 10, 5, 11, (204,147,81))
    return m.body


def preview(pieces=False):
    BUILD.mkdir(parents=True, exist_ok=True)
    sheet = Image.new('RGBA', (512, 512))
    atlas = pack(pieces)
    stem = 'piezas' if pieces else 'razas'
    atlas.save(BUILD/('relieves-'+stem+'.png'))
    sheet.paste(atlas)
    bones = []
    for i, ids in enumerate(OUTFITS if pieces else SETS):
        dx = (i-4.5)*32 if pieces else (i-3.5)*25
        u, v = (128+(i-8)*64,0) if i >= 8 else (i%4*64, 128+i//4*64)
        skin = mannequin()
        for name in ids:
            folder = ART/'race' if name in RACES else ART/'race/piece'
            skin.alpha_composite(Image.open(folder/(name+'.png')))
        sheet.paste(skin.resize((128,128), Image.Resampling.NEAREST), (2*u,2*v))
        root = ids[0] + ('_b' if i%2 else '_a') if pieces else ['humana', *RACES, 'injertos_a', 'injertos_b'][i]
        bones.append(dict(name=root, pivot=[dx,0,0]))
        for player in deepcopy(PLAYER):
            part = player['name']
            pivot = offset(player['pivot'], dx)
            base = player['cubes'][0]
            base['origin'] = offset(base['origin'], dx)
            base['uv'] = [base['uv'][0]+u, base['uv'][1]+v]
            key = root+'__'+part
            bones.append(dict(name=key, parent=root, pivot=pivot, cubes=[base]))
            for name in ids:
                cubes = []
                model = PIECES if name in PIECES else PARTS
                for bone, mat, cube in model[name]:
                    if bone == part:
                        cubes.append(dict(cube, origin=offset(cube['origin'], dx), pivot=offset(cube['pivot'], dx)))
                if cubes:
                    group = key+'__base' if pieces and name in RACES else name+'__'+part+'__detalle'
                    bones.append(dict(name=group, parent=key, pivot=pivot, cubes=cubes))
        print(root, sum(len(PIECES[name] if name in PIECES else PARTS[name]) for name in ids))
    sheet.save(BUILD/(stem+'.png'))
    desc = dict(identifier='geometry.'+stem, texture_width=256, texture_height=256)
    scene = {'format_version':'1.12.0', 'minecraft:geometry':[dict(description=desc, bones=bones)]}
    (BUILD/(stem+'.geo.json')).write_text(json.dumps(scene, separators=(',',':')))


def local_groups(path, pieces=False):
    """Del .geo.json de Blockbench al modelo local de cada hueso de jugador."""
    scene = json.loads(path.read_text(encoding='utf-8-sig'))['minecraft:geometry'][0]
    models = PIECES if pieces else PARTS
    lamps = {tuple(c['uv']) for parts in models.values() for _, mat, c in parts if mat in ('lamp','signal','ember')}
    groups = []
    counts = {name: 0 for name in models}
    for group in scene['bones']:
        if not group['name'].endswith('__detalle'):
            continue
        name, bone, _ = group['name'].split('__')
        px, py, pz = group['pivot']
        batches = {}
        for c in group['cubes']:
            w, h, d = c['size']
            u, v = c['uv']
            assert 0 <= u <= 128-2*(w+d) and 0 <= v <= 128-h-d
            assert not c.get('mirror') and not group.get('rotation')
            x, y, z = c['origin']
            a, b, j = c.get('pivot', [x+w/2, y+h/2, z+d/2])
            # El jugador tiene Y hacia abajo. Cada giro es alrededor del centro del cubo.
            assert max(abs(a-x-w/2),abs(b-y-h/2),abs(j-z-d/2)) < .001
            # Dejar espacio al bajar los ojos sin mover las orejas ni la cresta.
            jaw = bone == 'head' and name in ('lobo','hocico_injertado','automata','canibal','hocico','olfato_sangre') and j < -3 and b < 26.3
            cubes = batches.setdefault((jaw, (u,v) in lamps), [])
            cubes.append(dict(uv=[u,v], size=[w,h,d], center=[round(a-px,3),round(py-b,3),round(j-pz,3)],
                              angles=c.get('rotation', [0,0,0]), grow=c.get('inflate',0)))
        for (jaw,lit), cubes in batches.items():
            groups.append(dict(id=name, bone=bone.upper(), jaw=jaw, lit=lit, cubes=cubes))
            counts[name] += len(cubes)
    assert counts == {k: len(v) for k,v in models.items()}
    return groups


def install(path, pieces):
    groups = local_groups(path) + local_groups(pieces, True)
    text = json.dumps(groups, separators=(',', ':')).replace('},{', '},\n{')
    (ART.parent.parent/'race_details.json').write_text(text+'\n', encoding='utf8')
    (ART/'race/relieves.png').write_bytes((BUILD/'relieves-piezas.png').read_bytes())


if __name__ == '__main__':
    import sys
    preview()
    preview(True)
    if len(sys.argv) > 1:
        install(*map(Path,sys.argv[1:]))
