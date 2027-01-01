"""Escribe en laminas.json la ficha de un jefe a partir de sus ataques, para no hacerla a mano siete veces.

    python lamina_jefe.py jefes/uvogin_body.json

El archivo del jefe dice sus ataques (nombre y lo que dura el golpe) y los demás gestos con sus momentos. Lo que dura cada aviso y cómo se llama en pantalla salen de su kit y de los textos
del juego, así que no pueden decir otra cosa. Quien no tiene kit los lleva escritos ("aviso", en tics, y "titulo"). Los momentos de los golpes se reparten solos. Un jefe nuevo se empieza con nuevo_jefe.py.
"""
import json
import re
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
MAIN = HERE.parent.parent / "src/main"


def kit(name, notes=False):
    """Los ataques de un jefe, leídos de boss/fight/<Nombre>Kit.java: { id: (tics del aviso, nombre en pantalla, notas) }. Y las líneas que no ha sabido leer."""
    source = MAIN / f"java/com/myhunterxh/boss/fight/{name.capitalize()}Kit.java"
    if not source.exists():  # no es un jefe con ataques propios (Corazón Carmesí, la gente del mundo): aviso y título, a mano en su archivo
        return ({}, []) if notes else {}
    code = source.read_text("utf8")
    words = json.loads((MAIN / "resources/assets/myhunterxh/lang/es_es.json").read_text("utf8"))
    found, odd = {}, []
    for line in code.splitlines():
        hit = re.search(r'\bmove\("(\w+)", (\d+), (\d+), \d+\)(.*)', line)
        if hit:
            i, wind, rest, tail = hit[1], int(hit[2]), hit[3], hit[4]
            pose, reach, phase = re.search(r"Pose\.(\w+)", tail), re.search(r"range\(([\d.]+), ([\d.]+)\)", tail), re.search(r"from\((\d)\)", tail)
            note = f"gesto común, {pose[1].lower() if pose else 'jab'}; se recupera en {rest} tics" + (f"; de {reach[1]} a {reach[2]} bloques" if reach else "") + (f"; desde la fase {phase[1]}" if phase else "")
            found[i] = (wind, words.get(f"boss.myhunterxh.move.{i}", i), note)
        elif re.search(r"\bmove\((?!\w+ )", line) or "Pose.LEAP" in line and "move(" in line:
            odd.append(line.strip()[:160])
    return (found, odd) if notes else {i: v[:2] for i, v in found.items()}


def attack_rows(name, title, wind, hit, loop, note=None):
    warn = [round(wind / 20 * k / 5, 2) for k in range(6)]
    if loop:
        blow, what = [round(hit * k / 8, 2) for k in range(8)], f"se repite {loop if isinstance(loop, str) else 'hasta que choca'}"
    else:  # el golpe pasa enseguida: cuatro momentos seguidos, y después la recuperación
        blow, what = [0, .05, .12, .2] + [round(hit * k, 2) for k in (.4, .6, .8, .98)], "el golpe"
    return [{"id": f"wind_{name}", "texto": f"wind_{name} ({title}): el aviso, {wind} tics", "tiempos": warn, "giro": 40},
            {"id": f"hit_{name}", "texto": f"hit_{name}: {note or what}", "tiempos": blow, "giro": 60}]


def main(path):
    path = HERE / path
    boss, model = json.loads(path.read_text("utf8")), path.stem
    known, rows = kit(model.removesuffix("_body")), list(boss["quieto"])
    for a in boss["ataques"]:
        wind, title = known.get(a["nombre"]) or (a["aviso"], a["titulo"])  # a mano, solo los que el kit monta de otra manera; nota: qué se ve en el golpe, si hace falta decirlo
        rows += attack_rows(a["nombre"], title, wind, a["golpe"], a.get("repite", False), a.get("nota"))
    left = [i for i in known if i not in {a["nombre"] for a in boss["ataques"]}]
    if left:
        raise SystemExit(f"{model}: faltan ataques de su kit: {', '.join(left)}")
    rows += boss["gestos"]
    holes = re.findall(r"J\.attack\(m, '(\w+)'.*← FALTA", (HERE / f"{model}_mueve.js").read_text("utf8"))
    if holes:
        print(f"{model}: sin hacer todavía: {', '.join(holes)}")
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


if __name__ == "__main__":
    for arg in sys.argv[1:]:
        main(arg)
