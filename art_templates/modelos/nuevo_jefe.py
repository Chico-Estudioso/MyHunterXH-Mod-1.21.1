"""Empieza el cuerpo de un jefe: copia la plantilla y le pone los ataques que ya tiene en el código, con sus tics y su nombre.

    python nuevo_jefe.py neferpitou

Crea <nombre>_body.js (el cuerpo), <nombre>_body_mueve.js (un hueco por ataque) y jefes/<nombre>_body.json (la ficha de su lámina), y lo apunta en tipos.json. No pisa nada que ya exista.
"""
import json
import re
import sys
from pathlib import Path

from lamina_jefe import HERE, kit

BASE = (HERE / "plantillas/jefe_persona.js").read_text("utf8")
MOVES, START, END = "// ── Cómo se mueve", "// ── Los ataques ──\n", "// ── Fin de los ataques ──\n"


def body(name):
    text = BASE[:BASE.index(MOVES)].replace("'../", "'./").replace("new Model('jefe_persona'", f"new Model('{name}_body'")
    lines = text.split("\n")
    first = next(i for i, l in enumerate(lines) if l == "'use strict';")
    return "\n".join([f"// {name.capitalize()}: ← en una frase, cómo es en la serie y qué lo hace suyo en negro.", *lines[first:]]) + f"require('./{name}_body_mueve')(m);\nm.save(process.argv[2]);\n"


def moves(name, attacks):
    text = BASE[BASE.index(MOVES):].replace("'../", "'./")
    head, rest = text.split("\n", 1)
    imports, rest = rest.split("require('./humano')", 1)
    rest = "require('./humano')" + rest[:rest.index(START)]
    holes = "".join(f"// {title}: {note}\nJ.attack(m, '{i}', {wind}, [[1, {{}}, OUT]], 1, [[1, {{}}, IO]]); // ← FALTA\n" for i, (wind, title, note) in attacks.items())
    common = ("\n// Los nombres comunes, por si el código los pide sin mirar qué ataque es: a cada uno, el suyo que más se parezca\n"
              "// for (const [pose, own] of [['jab', '…'], ['throw', '…'], ['slam', '…'], ['crouch', '…'], ['gather', '…'], ['aim', '…']]) J.copy(m, 'wind_' + pose, 'wind_' + own);\n")
    inside = "\n".join("    " + l if l else l for l in (rest + START + holes + common).rstrip("\n").split("\n"))
    return f"// Cómo se mueve {name.capitalize()}: ← en una frase, su manera de ser. Cómo se escribe una postura, en jefe.js.\n'use strict';\n{imports}module.exports = m => {{\n{inside}\n}};\n"


def card(name, attacks):
    rows = ",\n".join(f'    {{"nombre": "{i}", "golpe": 1}}' for i in attacks)
    show = [("idle", "idle: ←", [0, .5, 1, 1.5, 2, 2.5, 3, 3.5]), ("walk", "walk: ←", [round(k / 8, 2) for k in range(8)])]
    more = [("attack", "attack: el golpe corto", [0, .08, .12, .16, .22, .3, .42, .55]), ("stagger", "stagger: hinca la rodilla, sacude la cabeza y se levanta", [0, .2, .5, 1, 1.6, 2, 2.3, 2.6]),
            ("phase2", "phase2: se encoge y revienta (0,6 s)", [0, .3, .5, .62, .75, .95, 1.2, 1.5]), ("death", "death: no muere; se queda respirando, como en kneel", [0, .3, .6, .9, 1.15, 1.3, 1.7, 2.4]),
            ("cast", "cast: ←", [0, .2, .4, .5, .6, .7, .85, 1]), ("greet", "greet: ←", [0, .2, .4, .6, .8, 1, 1.2, 1.4]), ("sit", "sit: ←", [0, 1.5, 3, 4.5])]
    line = lambda r: "    " + json.dumps({"id": r[0], "texto": r[1], "tiempos": r[2], "giro": 30}, ensure_ascii=False)
    sheet = {"titulo": name.capitalize(), "propio": True, "centro": [0, 34, 0], "alto": 5.4, "alto_animacion": 5.8, "giro": 35, "jugador": [0, 0, 1.875], "al_lado": 48}
    return ('{\n  "ficha": ' + json.dumps(sheet, ensure_ascii=False) + ',\n  "quieto": [\n' + ",\n".join(map(line, show)) + '\n  ],\n  "ataques": [\n' + rows + '\n  ],\n  "gestos": [\n' + ",\n".join(map(line, more)) + "\n  ]\n}\n")


def main(name):
    attacks, odd = kit(name, notes=True)
    new = {HERE / f"{name}_body.js": body(name), HERE / f"{name}_body_mueve.js": moves(name, attacks), HERE / f"jefes/{name}_body.json": card(name, attacks)}
    old = [f.name for f in new if f.exists()]
    if old:
        raise SystemExit(f"Ya existe {', '.join(old)}: no se toca")
    for file, text in new.items():
        file.write_text(text, "utf8", newline="\n")
        print("creado", file.relative_to(HERE).as_posix())
    types = HERE / "tipos.json"
    raw = types.read_bytes().decode("utf8")
    if f'"{name}_body"' not in raw:
        last = re.search(r'"\w+_body": "jefe\w*"', raw)
        raw = raw[:last.start()] + f'"{name}_body": "jefe_grande", ' + raw[last.start():]
        json.loads(raw)
        types.write_bytes(raw.encode("utf8"))
        print("apuntado en tipos.json")
    for i, (wind, title, note) in attacks.items():
        print(f"  {i}: {title}, {wind} tics. {note}")
    for l in odd:
        print("  OJO, este no se ha podido leer y hay que ponerlo a mano:", l)


if __name__ == "__main__":
    main(sys.argv[1])
