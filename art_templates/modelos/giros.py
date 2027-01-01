"""¿Algún hueso da una vuelta que nadie ha pedido?   python giros.py [id …]

Un giro se puede escribir de varias maneras (355 y -5 son el mismo). Si de un momento al siguiente cambia la manera, el hueso da la vuelta entera en dos
fotogramas, y en una lámina no se ve. Aquí se mide cuánto separa cada postura de la siguiente y cuánto recorre el hueso de verdad. Las vueltas que sí se
quieren van en QUERIDAS. Quien evita las otras es serpiente.js.
"""
import json
import math
import sys
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
ASSETS = [REPO / "src/main/resources/assets/myhunterxh", REPO / "build/modelos/plantillas"]  # lo que no va al juego se queda en build/
QUERIDAS = {("kukulkan", "cast", "body"), ("kukulkan", "rush", "body"), ("kukulkan", "rush_wind", "body"), ("nen_orb", "spin", "orb"), ("tizne", "cast", "spin"), ("alpha_worm", "charge", "drill")}
SUELTOS = {("razor_body", "ball"), ("razor_body", "ball_2")}  # lo que rueda porque es un balón: en cualquier gesto
STEPS = 24


def matrix(r):
    x, y, z = map(math.radians, r)
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    return ((cy * cz, cz * sx * sy - cx * sz, cx * cz * sy + sx * sz), (cy * sz, cx * cz + sx * sy * sz, cx * sy * sz - cz * sx), (-sy, cy * sx, cx * cy))


def apart(a, b):
    t = sum(a[i][j] * b[i][j] for i in range(3) for j in range(3))
    return math.degrees(math.acos(max(-1, min(1, (t - 1) / 2))))


def moments(track):
    """[(tiempo, giro)…]; un momento con dos valores son dos, separados una milésima, como los lee GeckoLib."""
    value = lambda v: v["vector"] if isinstance(v, dict) and "vector" in v else v
    out = []
    for t in sorted(track, key=float):
        v = track[t]
        if isinstance(v, dict) and "pre" in v and "post" in v:
            out += [(float(t) - 0.001, value(v["pre"])), (float(t), value(v["post"]))]
        else:
            out.append((float(t), value(v.get("post", v)) if isinstance(v, dict) else v))
    return out if all(isinstance(p, list) and all(isinstance(n, (int, float)) for n in p) for _, p in out) else []


def main(only):
    geos = {p.name.split(".")[0]: p for a in reversed(ASSETS) for p in (a / "geo").rglob("*.json")}
    bad = looked = 0
    seen = set()
    for file in [f for a in ASSETS for f in sorted((a / "animations").rglob("*.json"))]:
        name = file.name.split(".")[0]
        if only and name not in only or name in seen:
            continue
        seen.add(name)
        rest = {b["name"]: b.get("rotation", [0, 0, 0]) for b in json.loads(geos[name].read_text("utf-8"))["minecraft:geometry"][0]["bones"]} if name in geos else {}
        for anim, a in json.loads(file.read_text("utf-8")).get("animations", {}).items():
            for bone, channels in a.get("bones", {}).items():
                track = channels.get("rotation")
                if not isinstance(track, dict) or "vector" in track:
                    continue
                looked += 1
                r, keys = rest.get(bone, [0, 0, 0]), moments(track)
                for (t0, p), (t1, q) in zip(keys, keys[1:]):
                    if t1 - t0 < 0.002 or (name, anim, bone) in QUERIDAS or (name, bone) in SUELTOS:
                        continue
                    way = [matrix([r[i] + p[i] + (q[i] - p[i]) * k / STEPS for i in range(3)]) for k in range(STEPS + 1)]
                    far, road = apart(way[0], way[-1]), sum(apart(x, y) for x, y in zip(way, way[1:]))
                    if road > far + 60:
                        bad += 1
                        print(f"MAL  {name}, {anim}, {bone}: entre {t0:g} y {t1:g} s se separa {far:.0f}° y recorre {road:.0f}°")
    lost = set(only) - seen
    if lost:
        print("MAL  no hay animaciones de", ", ".join(sorted(lost)))
    print(f"{'MAL' if bad or lost else 'BIEN'}: {looked} pistas miradas, {bad} giros de más")
    return bool(bad or lost)


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
