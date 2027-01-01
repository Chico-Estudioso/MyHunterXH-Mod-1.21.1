"""Todo lo que hay que saber de un Hatsu antes de dibujarlo, sin buscarlo a mano.

    python ficha.py jajanken_rock      su ficha: qué hace, cuánto cuesta, si se carga o se mantiene, su gesto, su elemento y el código que lo hace, que es el que manda
    python ficha.py                    comprueba que en hatsus.json están todas las técnicas del mod, y ninguna de más
    python ficha.py tabla              vuelve a escribir las tablas de docs/blockbench/RECETA-HATSUS.md
"""
import json
import re
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[1]
JAVA = REPO / "src/main/java/com/myhunterxh"
RECIPE = REPO / "docs/blockbench/RECETA-HATSUS.md"
ELEMENTS = {"FUEGO": "quema", "RAYO": "electrocuta", "HIELO": "hiela", "VIENTO": "sopla", "VENENO": "envenena", "GOLPE": "golpea", "AGUA": "moja"}
read = lambda p: Path(p).read_text(encoding="utf-8")
DATA = json.loads(read(HERE / "hatsus.json"))
TEXTS = json.loads(read(REPO / "src/main/resources/assets/myhunterxh/lang/es_es.json"))


def body(text, start):
    """Desde ahí hasta que se cierra la primera llave."""
    deep, i = 0, text.index("{", start)
    for j in range(i, len(text)):
        deep += {"{": 1, "}": -1}.get(text[j], 0)
        if deep == 0:
            return text[start:j + 1]
    return text[start:]


def techniques():
    """id → (tipo, dónde está, su código)."""
    out = {}
    for f in sorted((JAVA / "hatsu/techniques").glob("*.java")):
        text = read(f)
        for m in re.finditer(r'new HatsuTechnique\("(\w+)", NenType\.(\w+)', text):
            out[m[1]] = m[2], f"{f.relative_to(REPO).as_posix()}:{text.count(chr(10), 0, m.start()) + 1}", body(text, m.start())
    for f in sorted((JAVA / "race/birth").glob("*.java")):
        text = read(f)
        if m := re.search(r'super\("(\w+)", Race\.\w+, NenType\.(\w+)', text):
            out[m[1]] = m[2], f.relative_to(REPO).as_posix(), text[text.index("final class"):]
    return out


# El rango manda en lo espectacular (regla del autor). Qué pide cada uno está en la receta.
RANKS = {"PRINCIPIANTE": "Principiante", "AVANZADO": "Avanzado", "MAESTRO": "Maestro"}


def rank(code):
    """El rango, y lo que cuesta. Las de nacimiento no tienen: van con las de Avanzado."""
    m = re.search(r'MentorRank\.(\w+), ([\d.]+)F?, (\d+)', code)
    return (RANKS[m[1]], float(m[2])) if m else ("Avanzado", 0.0)


def rivals(who):
    """Con las que tiene que compararse: la más vistosa ya dibujada del rango de abajo, a la que gana, y las del de arriba, a las que no."""
    all_, order = techniques(), list(RANKS.values())
    mine, drawn = order.index(rank(all_[who][2])[0]), [k for k, v in DATA["hatsus"].items() if v.get("estado")]
    at = lambda n: sorted((k for k in drawn if k != who and order.index(rank(all_[k][2])[0]) == n), key=lambda k: -rank(all_[k][2])[1])[:3]
    return " · ".join(filter(None, (mine > 0 and at(mine - 1) and "por encima de " + ", ".join(at(mine - 1)), mine < 2 and at(mine + 1) and "por debajo de " + ", ".join(at(mine + 1)))))


def ficha(who):
    all_ = techniques()
    if who not in all_:
        raise SystemExit(f"No hay ninguna técnica «{who}». ¿Quizá {', '.join(k for k in all_ if who[:4] in k) or 'ninguna parecida'}?")
    kind, where, code = all_[who]
    mine, t = DATA["hatsus"].get(who, {}), lambda k: TEXTS.get(f"hatsu.myhunterxh.{who}{k}", "—")
    sheet = (re.search(r'\bis\("' + who + r'", \w+\)(\.\w+\([^()]*\))*', read(JAVA / "hatsu/HatsuSheets.java")) or [""])[0]
    focus, element = re.search(r'", (\w+)\)', sheet), re.search(r"\(Element\.(\w+)\)", sheet)
    numbers = re.search(r'MentorRank\.\w+, ([\d.]+)F?, (\d+)', code)
    how = "se mantiene" if "CHANNELED" in code else "se conjura y sale solo" if "CAST_TIME" in code else "se carga" if "maxChargeTicks" in code else "sale al momento"
    print(f"{t('')} ({who}) · lote {mine.get('lote', '?')} · plantilla {mine.get('plantilla', '?')}: {DATA['plantillas'].get(mine.get('plantilla'), {}).get('clase', '?')}")
    print(f"Hace:      {t('.desc')}\nSe usa:    {t('.howto')}")
    print(f"Tipo:      {kind} · {how}" + (f" · {numbers[1]} de aura · recarga {int(numbers[2]) / 20:g} s" if numbers else ""))
    print(f"Rango:     {rank(code)[0]}, que manda en lo espectacular: {rivals(who)} (docs/blockbench/RECETA-HATSUS.md)")
    print(f"Gesto:     {focus[1].lower() if focus else 'el de su tipo'}\nElemento:  {ELEMENTS.get(element[1]) if element else 'el de quien lo lanza' if ".ownElement()" in sheet else 'ninguno'}")
    print(f"Se ve:     {mine.get('silueta', '—')}\nSe mueve:  {mine.get('movimiento', '—')}")
    # Solo los que aún no se han dibujado: lo que mide y lo que el servidor ya avisa (HatsuLook), para no tener que buscarlo.
    print("".join(f"{k}{mine[v]}\n" for k, v in (("Mide:      ", "medidas"), ("Avisa:     ", "avisa")) if v in mine) + f"\n{where}\n{code}")


def check():
    all_, mine = set(techniques()), set(DATA["hatsus"])
    wrong = [f"falta {k}" for k in sorted(all_ - mine)] + [f"sobra {k}" for k in sorted(mine - all_)]
    wrong += [f"{k}: no hay plantilla {v['plantilla']}" for k, v in DATA["hatsus"].items() if v["plantilla"] not in DATA["plantillas"]]
    wrong += [f"{k}: está dibujado y no tiene ensayo" for k, v in DATA["hatsus"].items() if v.get("estado") and k not in DATA["ensayos"]]
    seen = {}
    for k, v in DATA["hatsus"].items():
        if v["silueta"] in seen:
            wrong.append(f"{k} y {seen[v['silueta']]} se ven igual")
        seen[v["silueta"]] = k
    print("\n".join(wrong) or f"Bien: las {len(mine)} técnicas, cada una con su plantilla y su silueta")
    raise SystemExit(bool(wrong))


def tabla():
    out, codes = [], {k: v[2] for k, v in techniques().items()}
    for lot in sorted({v["lote"] for v in DATA["hatsus"].values()}):
        out.append(f"### Lote {lot}\n\n| Hatsu | Parte de | Rango | Lo que lo distingue en negro | Cómo se mueve |\n|---|---|---|---|---|")
        for k, v in DATA["hatsus"].items():
            if v["lote"] == lot:
                state = {"dibujado": " · *dibujado*", "aprobado": " · *aprobado*", "juego": " · **en el juego**"}.get(v.get("estado"), "")
                out.append(f"| {TEXTS['hatsu.myhunterxh.' + k]} (`{k}`){state} | `{v['plantilla']}` | {rank(codes[k])[0]} | {v['silueta']} | {v['movimiento']} |")
        out.append("")
    text, a, b = read(RECIPE), "<!-- tablas: las escribe ficha.py -->\n", "<!-- fin de las tablas -->"
    RECIPE.write_text(text[:text.index(a) + len(a)] + "\n" + "\n".join(out) + "\n" + text[text.index(b):], encoding="utf-8")
    print(RECIPE)


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    {None: check, "tabla": tabla}.get(sys.argv[1] if len(sys.argv) > 1 else None, lambda: ficha(sys.argv[1]))()
