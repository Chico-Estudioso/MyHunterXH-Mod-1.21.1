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


# Cuanto más cara y fuerte, más espectacular (regla del autor). Qué pide cada nivel está en la receta.
SHOW = ["", "sencillo", "fuerte", "grande", "enorme"]


def show(code):
    """De 1 a 4, por lo que cuesta; una de Maestro sube uno. Las de nacimiento no cuestan aura: van con las grandes."""
    m = re.search(r'MentorRank\.(\w+), ([\d.]+)F?, (\d+)', code)
    if not m:
        return 3
    cost = float(m[2])
    return min(4, 1 + (cost >= 20) + (cost >= 30) + (cost > 40) + (m[1] == "MAESTRO"))


def ficha(who):
    all_ = techniques()
    if who not in all_:
        raise SystemExit(f"No hay ninguna técnica «{who}». ¿Quizá {', '.join(k for k in all_ if who[:4] in k) or 'ninguna parecida'}?")
    kind, where, code = all_[who]
    mine, t = DATA["hatsus"].get(who, {}), lambda k: TEXTS.get(f"hatsu.myhunterxh.{who}{k}", "—")
    focus = re.search(r'put\((\w+),[^;]*"' + who + '"', read(JAVA / "hatsu/CastFocus.java"))
    own = read(JAVA / "hatsu/element/Elements.java")
    element = re.search(r'entry\("' + who + r'", Element\.(\w+)', own)
    numbers = re.search(r'MentorRank\.\w+, ([\d.]+)F?, (\d+)', code)
    how = "se mantiene" if "CHANNELED" in code else "se conjura y sale solo" if "CAST_TIME" in code else "se carga" if "maxChargeTicks" in code else "sale al momento"
    print(f"{t('')} ({who}) · lote {mine.get('lote', '?')} · plantilla {mine.get('plantilla', '?')}: {DATA['plantillas'].get(mine.get('plantilla'), {}).get('clase', '?')}")
    print(f"Hace:      {t('.desc')}\nSe usa:    {t('.howto')}")
    print(f"Tipo:      {kind} · {how}" + (f" · {numbers[1]} de aura · recarga {int(numbers[2]) / 20:g} s" if numbers else ""))
    print(f"Espectáculo: {show(code)} de 4, {SHOW[show(code)]}. Tiene que ganar a los de menos (docs/blockbench/RECETA-HATSUS.md)")
    print(f"Gesto:     {focus[1].lower() if focus else 'el de su tipo'}\nElemento:  {ELEMENTS.get(element[1]) if element else 'el de quien lo lanza' if re.search(r'OWN = [^;]*' + who, own) else 'ninguno'}")
    print(f"Se ve:     {mine.get('silueta', '—')}\nSe mueve:  {mine.get('movimiento', '—')}\n\n{where}\n{code}")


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
        out.append(f"### Lote {lot}\n\n| Hatsu | Parte de | Nivel | Lo que lo distingue en negro | Cómo se mueve |\n|---|---|---|---|---|")
        for k, v in DATA["hatsus"].items():
            if v["lote"] == lot:
                state = {"dibujado": " · *dibujado*", "aprobado": " · *aprobado*", "juego": " · **en el juego**"}.get(v.get("estado"), "")
                out.append(f"| {TEXTS['hatsu.myhunterxh.' + k]} (`{k}`){state} | `{v['plantilla']}` | {show(codes[k])} | {v['silueta']} | {v['movimiento']} |")
        out.append("")
    text, a, b = read(RECIPE), "<!-- tablas: las escribe ficha.py -->\n", "<!-- fin de las tablas -->"
    RECIPE.write_text(text[:text.index(a) + len(a)] + "\n" + "\n".join(out) + "\n" + text[text.index(b):], encoding="utf-8")
    print(RECIPE)


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    {None: check, "tabla": tabla}.get(sys.argv[1] if len(sys.argv) > 1 else None, lambda: ficha(sys.argv[1]))()
