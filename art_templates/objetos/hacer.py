"""Los objetos en la mano, de principio a fin. La receta: docs/blockbench/RECETA-OBJETOS.md.

    python hacer.py todos                 prepara los modelos (o: python hacer.py hunter_phone nen_book) y los deja en build/objetos/held/
    python hacer.py ver todos             la hoja rápida, en build/objetos/ver.jpg: suelto por delante y por detrás, en tu mano, en la de otro y en un marco
    python hacer.py lamina                la lámina para enseñar, en build/objetos/lamina.jpg, y el vídeo de lo que se mueve, en vivos.webp
    python hacer.py lamina nen_cuffs      lo mismo, pero solo de ese: es lo que se enseña al añadir uno. Salen lamina_<id>.jpg y lamina_<id>.webp
    python hacer.py poner [id]            después de Blockbench: engancha en el juego lo que ha exportado. Con un id, no toca los demás
    python hacer.py brillo                lo que brilla cada pieza, como lo dice objetos.py, en los que ya están en el juego. No toca nada más
    python hacer.py comprobar             que a cada uno no le falte nada, y que brille lo que dice objetos.py
"""
import hashlib
import json
import shutil
import subprocess
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFont

import objetos
from taller import ANGLES, OUT, REPO, rows

HERE = Path(__file__).resolve().parent
BUILD, HATSUS, SRC = REPO / "build/objetos", HERE.parent / "hatsus", REPO / "src/main/java/com/myhunterxh/client"
ASSETS = REPO / "src/main/resources/assets/myhunterxh"
MODELS, HELD, ART = ASSETS / "models/item", ASSETS / "models/item/held", ASSETS / "textures/item/held"
NAMES = [f.__name__ for f in objetos.ALL]


def compiled():
    gson = next(Path.home().glob(".gradle/caches/modules-2/files-2.1/com.google.code.gson/gson/2.1*/*/gson-2.1*[0-9].jar"))
    files = [HERE / "Mano.java", HATSUS / "Escena.java", SRC / "aura/AuraPainter.java", *(SRC / "pose" / f"{n}.java" for n in ("PoseClip", "PoseRig", "Pose", "PoseBone")), *(SRC / "hatsu").glob("*.java")]
    classes, now = BUILD / "clases", hashlib.md5(b"".join(f.read_bytes() for f in files)).hexdigest()
    classes.mkdir(parents=True, exist_ok=True)
    stamp = classes / "hecho"
    if not stamp.exists() or stamp.read_text() != now:
        subprocess.run(["javac", "-encoding", "UTF-8", "-cp", gson, "-d", classes, *files], check=True)
        stamp.write_text(now)
    return f"{classes}{';' if sys.platform == 'win32' else ':'}{gson}"


def shoot(shots, size=(300, 230), final=False):
    """Cada foto: (id, vista, momento). Todas en el mismo arranque."""
    where = BUILD / "fotos"
    shutil.rmtree(where, ignore_errors=True)
    subprocess.run(["java", "-cp", compiled(), "Mano", REPO, *((HELD, ART) if final else (OUT, OUT)), where, *map(str, size), *(str(v) for s in shots for v in s)], check=True)
    return [Image.open(where / f"{who}_{how}_{i:03d}.png").convert("RGB") for i, (who, how, _) in enumerate(shots)]


def hacer(*who):
    for f in objetos.ALL:
        if not who or "todos" in who or f.__name__ in who:
            print(*f().save().values())
            dibujo(f.__name__)


def dibujo(name):
    """Si aún no existe en el juego, su dibujo del inventario sale de DIBUJOS y se deja su archivo de objeto, plano: así quien lo enganche solo lo registra."""
    if name in objetos.DIBUJOS:
        px = np.zeros((16, 16, 4), np.uint8)
        rows(*objetos.DIBUJOS[name])(px)
        Image.fromarray(px).save(ASSETS / f"textures/item/{name}.png")
        if not (MODELS / f"{name}.json").exists():
            (MODELS / f"{name}.json").write_text(json.dumps({"parent": "minecraft:item/handheld", "textures": {"layer0": f"myhunterxh:item/{name}"}}, indent=2) + "\n", encoding="utf-8", newline="\n")


def names():
    lang = json.loads((ASSETS / "lang/es_es.json").read_text(encoding="utf-8"))
    return {k: lang.get(f"item.myhunterxh.{k}", k) for k in NAMES}


def ver(*who):
    who = NAMES if not who or "todos" in who else list(who)
    if len(who) == 1:  # uno solo, en grande
        sheet = vistas(who[0], (640, 430), False)
        sheet.save(BUILD / "ver.jpg", quality=90)
        return print(BUILD / "ver.jpg", sheet.size)
    views, size = ["-32", "148", "ojos", "otro", "marco"], (352, 198)
    shots = shoot([(k, v, 0.0 if v != "148" else 0.5) for k in who for v in views], size)
    both, sheet = 2 if len(who) > 4 else 1, None
    per = -(-len(who) // both)
    sheet = Image.new("RGB", (both * (len(views) * 355 + 12), per * 201), "#14151a")
    for i, im in enumerate(shots):
        row, col = divmod(i, len(views))
        sheet.paste(im, (row // per * (len(views) * 355 + 12) + col * 355, row % per * 201))
    sheet.save(BUILD / "ver.jpg", quality=86)
    print(BUILD / "ver.jpg", sheet.size)


def font(size): return ImageFont.truetype("C:/Windows/Fonts/segoeuib.ttf" if sys.platform == "win32" else "DejaVuSans-Bold.ttf", size)


def icon(k, size):
    im = Image.open(ASSETS / "textures" / (flat(k)["textures"]["layer0"].split(":")[-1] + ".png")).convert("RGBA")
    return im.crop((0, 0, im.width, im.width)).resize((size, size), Image.NEAREST)


def vistas(k, size, final, top=0):
    """Por delante, de lado (o de cerca, si es largo), por detrás, en tu mano, en la de otro y en un marco."""
    ys = [y for b in getattr(objetos, k)().boxes for y in (b["at"][1] - b["size"][1] / 2, b["at"][1] + b["size"][1] / 2)]
    side = "-25@1x2.1" if max(ys) - min(ys) > 30 else "20"
    w, h = size
    sheet = Image.new("RGB", (3 * w + 24, top + 2 * (h + 6)), "#14151a")
    for i, im in enumerate(shoot([(k, v, t) for v, t in (("-32", 0.1), (side, 0.4), ("148", 0.7), ("ojos", 0.3), ("otro", 0.3), ("marco", 0.3))], size, final)):
        sheet.paste(im, (6 + i % 3 * (w + 6), top + i // 3 * (h + 6)))
    return sheet


def uno(k, many=48):
    """La lámina de un objeto solo: por delante, por detrás, de lado, en tu mano, en la de otro y en un marco. Y un vídeo dando la vuelta."""
    sheet = vistas(k, (500, 330), True, 62)
    sheet.paste(icon(k, 48), (10, 7), icon(k, 48))
    ImageDraw.Draw(sheet).text((72, 10), names()[k], "#f4e6b0", font(30))
    sheet.save(BUILD / f"lamina_{k}.jpg", quality=90)
    w, h, films = 420, 300, []
    shots = shoot([s for n in range(many) for s in ((k, str(round(-32 + 360 * n / many)), 2 * n / many % 1), (k, "ojos", 2 * n / many % 1))], (w, h), True)
    for n in range(many):
        films.append(Image.new("RGB", (2 * w + 6, h), "#14151a"))
        films[-1].paste(shots[2 * n], (0, 0))
        films[-1].paste(shots[2 * n + 1], (w + 6, 0))
    films[0].save(BUILD / f"lamina_{k}.webp", save_all=True, append_images=films[1:], duration=90, loop=0, quality=84, method=4)
    print(BUILD / f"lamina_{k}.jpg", BUILD / f"lamina_{k}.webp")


def lamina(*who):
    """Todos, tal como los ha exportado Blockbench: su dibujo del inventario, suelto, en tu mano y en la de otro. Con un id, solo ese."""
    if who:
        return [uno(k) for k in who]
    views, (w, h) = ["-32", "ojos", "otro"], (300, 200)
    shots = shoot([(k, v, 0.3) for k in NAMES for v in views], (w, h), True)
    big, tall, rows = 3 * w + 18, h + 34, -(-len(NAMES) // 2)
    sheet = Image.new("RGB", (2 * big + 12, rows * tall + 8), "#14151a")
    pen = ImageDraw.Draw(sheet)
    for i, (k, title) in enumerate(names().items()):
        x, y = 12 + i // rows * big, 8 + i % rows * tall
        sheet.paste(icon(k, 24), (x, y), icon(k, 24))
        pen.text((x + 32, y), title, "#f4e6b0", font(17))
        for n in range(3):
            sheet.paste(shots[i * 3 + n], (x + n * (w + 3), y + 28))
    sheet.save(BUILD / "lamina.jpg", quality=88)
    print(BUILD / "lamina.jpg", sheet.size)
    vivos()


def vivos(many=24):
    """Lo que se mueve, en bucle, en la mano."""
    who = [k for k in NAMES if (ART / f"{k}_vivo.png").exists()]
    w, h, across = 256, 176, 4
    shots = shoot([(k, "ojos" if k != "hunter_computer" else "-20", n / many) for n in range(many) for k in who], (w, h), True)
    films = []
    for n in range(many):
        page = Image.new("RGB", (across * (w + 4), -(-len(who) // across) * (h + 4)), "#14151a")
        for i in range(len(who)):
            page.paste(shots[n * len(who) + i], (i % across * (w + 4), i // across * (h + 4)))
        films.append(page)
    films[0].save(BUILD / "vivos.webp", save_all=True, append_images=films[1:], duration=90, loop=0, quality=82, method=4)
    print(BUILD / "vivos.webp", films[0].size)


def flat(name):
    """El dibujo del inventario: el que ya tiene en el juego, sea cual sea."""
    file = MODELS / f"{name}.json"
    old = json.loads(file.read_text(encoding="utf-8"))
    return old["perspectives"]["gui"] if old.get("loader") else {k: old[k] for k in ("parent", "textures")}


def poner(*who):
    """Lo que exporta Blockbench, listo para 1.21.1: lo que brilla, con el nombre que entiende NeoForge, y el objeto de siempre apuntando a su modelo. El inventario no cambia. Con un id, solo ese."""
    for name in who or NAMES:
        file = HELD / f"{name}.json"
        model = json.loads(file.read_text(encoding="utf-8"))
        for e in model["elements"]:
            glow = e.pop("light_emission", 0)
            if glow:
                e["neoforge_data"] = {"block_light": glow, "sky_light": glow}
        model.pop("groups", None), model.pop("format_version", None)
        lines = ",\n".join("    " + json.dumps(e, ensure_ascii=False) for e in model.pop("elements"))
        head = json.dumps(model, ensure_ascii=False, indent=2)[:-2]
        file.write_text(head + ',\n  "elements": [\n' + lines + "\n  ]\n}\n", encoding="utf-8", newline="\n")
        outer = {"loader": "neoforge:separate_transforms", "gui_light": "front", "base": {"parent": f"myhunterxh:item/held/{name}"}, "perspectives": {"gui": flat(name)}}
        (MODELS / f"{name}.json").write_text(json.dumps(outer, indent=2) + "\n", encoding="utf-8", newline="\n")
    comprobar()


def shines(name):
    """Cuánto brilla cada pieza de ese, según objetos.py."""
    return {b["name"]: 15 if b["glow"] is True else int(b["glow"] or 0) for b in getattr(objetos, name)().boxes}


def brillo():
    """Cambiar cuánto brilla algo no pide volver a pasar por Blockbench: se cambia el glow en objetos.py y esto lo lleva al juego y al .bbmodel."""
    for name in NAMES:
        want, moved = shines(name), {}
        file, source = HELD / f"{name}.json", REPO / f"art/blockbench/objetos/{name}.bbmodel"
        lines = file.read_text(encoding="utf-8").split("\n")
        for i, line in enumerate(lines):
            if not line.startswith('    {"name": '):
                continue
            e = json.loads(line.rstrip(","))
            had, now = e.pop("neoforge_data", {}).get("block_light", 0), want[e["name"]]
            if had == now:
                continue
            if now:
                e["neoforge_data"] = {"block_light": now, "sky_light": now}
            moved[e["name"]] = (had, now)
            lines[i] = "    " + json.dumps(e, ensure_ascii=False) + ("," if line.endswith(",") else "")
        file.write_text("\n".join(lines), encoding="utf-8", newline="\n")
        model = json.loads(source.read_text(encoding="utf-8"))
        for e in model["elements"]:
            e["light_emission"] = want[e["name"]]
        source.write_text(json.dumps(model, ensure_ascii=False, separators=(",", ":")), encoding="utf-8", newline="\n")
        if moved:
            print(name, ", ".join(f"{k} {a} → {b}" for k, (a, b) in moved.items()))
    comprobar()


def comprobar():
    bad = []
    for name in NAMES:
        file = HELD / f"{name}.json"
        need = [file, ART / f"{name}.png", REPO / f"art/blockbench/objetos/{name}.bbmodel"]
        if lost := [str(f.relative_to(REPO)) for f in need if not f.exists()]:
            bad.append(f"{name}: falta {', '.join(lost)}")
            continue
        model, outer = json.loads(file.read_text(encoding="utf-8")), json.loads((MODELS / f"{name}.json").read_text(encoding="utf-8"))
        if outer.get("loader") != "neoforge:separate_transforms" or outer["base"]["parent"] != f"myhunterxh:item/held/{name}":
            bad.append(f"{name}: el objeto no usa su modelo. python hacer.py poner")
        for t in {**model["textures"], **outer["perspectives"]["gui"]["textures"]}.values():
            png = ASSETS / "textures" / (t.split(":")[-1] + ".png")
            if not png.exists():
                bad.append(f"{name}: no existe la textura {t}")
                continue
            w, h = Image.open(png).size
            if "held/" in t and (w not in (16, 32, 64, 128) or h % w or h > w and not Path(f"{png}.mcmeta").exists()):
                bad.append(f"{name}: la textura {t} mide {w}×{h}")
        if any(not t.startswith("myhunterxh:") for t in model["textures"].values()):
            bad.append(f"{name}: una textura sin «myhunterxh:» delante")
        clear, want = False, shines(name)
        for e in model["elements"]:
            if e.get("neoforge_data", {}).get("block_light", 0) != want.get(e["name"], 0):
                bad.append(f"{name}/{e['name']}: no brilla lo que dice objetos.py. python hacer.py brillo")
            if "light_emission" in e:
                bad.append(f"{name}/{e['name']}: «light_emission» no existe en 1.21.1")
            if e.get("rotation", {}).get("angle", 0) not in ANGLES or not all(-16 <= v <= 32 for v in e["from"] + e["to"]):
                bad.append(f"{name}/{e['name']}: giro o sitio que Minecraft no admite")
            glass = e["name"].startswith(("cristal", "aura")) and name in ("silver_cup_leaf", "nen_knife", "willful_blade")
            if clear and not glass:
                bad.append(f"{name}/{e['name']}: va después de lo transparente y no se vería")
            clear |= glass
        for hand in ("thirdperson", "firstperson"):
            if f"{hand}_righthand" not in model["display"]:
                bad.append(f"{name}: no dice cómo se coge ({hand})")
        if any(p in (REPO / f"art/blockbench/objetos/{name}.bbmodel").read_text(encoding="utf-8") for p in (":/", ":\\\\")):
            bad.append(f"{name}: el .bbmodel lleva dentro una ruta de tu ordenador")
    print("\n".join(bad) or f"Bien: los {len(NAMES)} objetos")
    return sys.exit(1) if bad else None


if __name__ == "__main__":
    verb, rest = (sys.argv[1], sys.argv[2:]) if len(sys.argv) > 1 else ("ayuda", [])
    if verb in ("ver", "lamina", "poner", "brillo", "comprobar"):
        globals()[verb](*rest)
    elif verb == "ayuda":
        print(__doc__)
    else:
        hacer(verb, *rest)
