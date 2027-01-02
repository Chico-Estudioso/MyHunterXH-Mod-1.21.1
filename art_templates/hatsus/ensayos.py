"""Mete en hatsus.json, o en maus.json si es una Mau, los ensayos de un lote, sin tocar los demás ni cómo está escrito el resto.

    python ensayos.py datos.py      (datos.py llena E: E['mist_field'] = {"dibujo": "MistFieldFx", …})
    python ensayos.py estado dibujado snare footholds      pone cómo van; si son Maus, apunta sus modelos en esperan.json, que las engancha otra sesión

Dentro de datos.py, HAY tiene los que ya están: para cambiar uno, E['x'] = HAY['x'] y se toca lo que haga falta.
Cada uno va en su línea. Los nuevos, al final.
"""
import json, os, re, sys

ESPERAN = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'modelos', 'esperan.json')
POR = 'La otra sesión engancha las Maus (docs/blockbench/ENCARGOS.md, «Las veinticuatro Maus»)'
P, MAUS = [os.path.join(os.path.dirname(os.path.abspath(__file__)), n) for n in ('hatsus.json', 'maus.json')]


def put(new, P=P):
    raw = open(P, encoding='utf8', newline='').read()
    nl = '\r\n' if '\r\n' in raw else '\n'
    lines, left, last = raw.replace('\r\n', '\n').split('\n'), dict(new), None
    for i, l in enumerate(lines):
        if not l.startswith('    "') or '"dibujo"' not in l: continue
        k, last = l.strip().split('"')[1], i
        if k in left: lines[i] = '    %s: %s%s' % (json.dumps(k), json.dumps(left.pop(k), ensure_ascii=False), ',' if l.rstrip().endswith(',') else '')
    if left:
        if not lines[last].endswith(','): lines[last] += ','
        lines[last + 1:last + 1] = [('    %s: %s,' % (json.dumps(k), json.dumps(v, ensure_ascii=False))) for k, v in left.items()]
        end = last + len(left)
        if lines[end + 1].strip().startswith('}'): lines[end] = lines[end].rstrip(',')
    out = '\n'.join(lines)
    json.loads(out)
    open(P, 'w', encoding='utf8', newline='').write(out.replace('\n', nl))
    return list(new)


def state(how, ids):
    """Cambia «estado» en la ficha de cada uno, sin tocar cómo está escrito lo demás."""
    for path in (P, MAUS):
        raw = open(path, encoding='utf8', newline='').read()
        for k in ids:
            def own(m):
                line = re.sub(r', "estado": "[^"]*"', '', m[0])
                return re.sub(r'\}(,?)$', lambda e: ', "estado": "%s"}%s' % (how, e[1]), line)
            raw = re.sub(r'^    "%s": \{"nombre".*?\}(,?)(?=\r?$)' % re.escape(k), own, raw, count=1, flags=re.M)
        json.loads(raw)
        open(path, 'w', encoding='utf8', newline='').write(raw)
    maus, wait = json.load(open(MAUS, encoding='utf8')), json.load(open(ESPERAN, encoding='utf8'))
    models = {m for k in ids if k in maus['maus'] for m in maus['ensayos'][k].get('modelos', []) if os.path.exists(os.path.join(os.path.dirname(ESPERAN), m + '.js'))}
    if models:
        others = {m for v in json.load(open(P, encoding='utf8'))['ensayos'].values() for m in v.get('modelos', [])}
        wait[POR] = sorted({*wait.get(POR, []), *(models - others)})
        open(ESPERAN, 'w', encoding='utf8', newline='\n').write(json.dumps(wait, ensure_ascii=False, indent=1) + '\n')
    print(how + ':', ', '.join(ids))


if __name__ == '__main__':
    if sys.argv[1] == 'estado': raise SystemExit(state(sys.argv[2], sys.argv[3:]))
    E, maus = {}, json.load(open(MAUS, encoding='utf8'))
    HAY = {**json.load(open(P, encoding='utf8'))['ensayos'], **maus['ensayos']}
    exec(open(sys.argv[1], encoding='utf8').read())
    print('puestos:', ', '.join(put({k: v for k, v in E.items() if k not in maus['maus']}) + put({k: v for k, v in E.items() if k in maus['maus']}, MAUS)))
