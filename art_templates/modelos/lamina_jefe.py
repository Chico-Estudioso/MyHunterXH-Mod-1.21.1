"""Escribe en laminas.json la ficha de un jefe a partir de sus ataques, para no hacerla a mano siete veces.

    python lamina_jefe.py jefes/uvogin_body.json

El archivo del jefe dice sus ataques (nombre, tics del aviso, lo que dura el golpe) y los demás gestos con sus momentos. Los de los golpes se reparten solos.
"""
import json
import sys
from pathlib import Path

HERE = Path(__file__).parent


def attack_rows(name, title, wind, hit, loop):
    warn = [round(wind / 20 * k / 5, 2) for k in range(6)]
    if loop:
        blow, what = [round(hit * k / 8, 2) for k in range(8)], "se repite hasta que choca"
    else:  # el golpe pasa enseguida: cuatro momentos seguidos, y después la recuperación
        blow, what = [0, .05, .12, .2] + [round(hit * k, 2) for k in (.4, .6, .8, .98)], "el golpe"
    return [{"id": f"wind_{name}", "texto": f"wind_{name} ({title}): el aviso, {wind} tics", "tiempos": warn, "giro": 40},
            {"id": f"hit_{name}", "texto": f"hit_{name}: {what}", "tiempos": blow, "giro": 60}]


def main(path):
    path = HERE / path
    boss, model = json.loads(path.read_text("utf8")), path.stem
    rows = boss["quieto"] + [r for a in boss["ataques"] for r in attack_rows(a["nombre"], a["titulo"], a["aviso"], a["golpe"], a.get("repite", False))] + boss["gestos"]
    file = HERE / "laminas.json"
    raw = file.read_bytes().decode("utf8")
    end = "\r\n" if "\r\n" in raw else "\n"
    text = raw.replace("\r\n", "\n")
    head = json.dumps(boss["ficha"], ensure_ascii=False)[1:-1]
    block = f'  "{model}": {{\n    {head},\n    "animaciones": [\n' + ",\n".join("      " + json.dumps(r, ensure_ascii=False) for r in rows) + "\n    ]\n  }"
    start = text.find(f'  "{model}": {{\n')
    if start >= 0:
        stop = text.index("\n  }", start) + 4
        text = text[:start] + block + text[stop:]
    else:
        stop = text.rstrip().rindex("\n}")
        text = text[:stop] + ",\n" + block + text[stop:]
    json.loads(text)
    file.write_bytes(text.replace("\n", end).encode("utf8"))
    print(f"{model}: {len(rows)} filas")


for arg in sys.argv[1:]:
    main(arg)
