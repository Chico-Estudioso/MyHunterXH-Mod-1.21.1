"""Enseña los Hatsus fuera del juego, con el mismo dibujo, los mismos modelos y los mismos gestos que usa el mod. Todo queda en build/hatsus/.

    python dibujar.py prueba jajanken_rock [lado|cerca|ojos|nadie|sola] [-1.2 0.1 0.3 …]    una hoja rápida; sin tiempos, doce repartidos
    python dibujar.py varias burbuja:lado:0.3,0.6 desgarro:ojos:0.2,0.5 …             varias hojas rápidas a la vez, juntas en varias.png: cuatro fotos por fila, sin tiempos ocho repartidas
    python dibujar.py golpe jajanken_rock [ojos]                                      los fotogramas seguidos alrededor del golpe
    python dibujar.py lamina jajanken_rock                                            la lámina para enseñar
    python dibujar.py video jajanken_rock                                             de lado, por sus ojos, y sin cargar y de noche
    python dibujar.py lote 1                                                          todos los de un lote en láminas y vídeos, para enseñarlos de una vez
    python dibujar.py lote Conjurador                                                 las Maus de un tipo que ya tengan ensayo, juntas: se tiene que ver que son familia
    python dibujar.py maneras Transmutador                                            cada uno con todas sus maneras en una fila: los siete elementos, en el mismo momento
    python dibujar.py plantillas                                                      las siete plantillas en una lámina
    python dibujar.py iguales [guardar]                                               ¿ha cambiado algún Hatsu ya aprobado al tocar una pieza común?

Lo de cada uno está en hatsus.json, en «ensayos», y lo de las Maus, en maus.json. El modelo se prepara antes: python ../modelos/hacer.py jajanken_rock
"""
import hashlib
import json
import shutil
import subprocess
import sys
from concurrent.futures import ProcessPoolExecutor, ThreadPoolExecutor
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

import ficha

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[1]
OUT, SRC = REPO / "build/hatsus", REPO / "src/main/java/com/myhunterxh/client"
BACK, INK, SOFT = (20, 22, 26), (235, 238, 242), (150, 156, 166)
TYPES = (("Potenciador", "FFD700", "gon"), ("Transmutador", "1E90FF", "killua"), ("Emisor", "FF2020", "leorio"), ("Conjurador", "32CD32", "kurapika"), ("Manipulador", "9B30FF", "illumi"), ("Especialista", "FF69B4", "pairo"))
FPS = 24
DATA = json.loads((HERE / "hatsus.json").read_text(encoding="utf-8"))
MAUS = json.loads((HERE / "maus.json").read_text(encoding="utf-8"))
PLAYS = {**DATA["ensayos"], **MAUS["ensayos"]}
for _k, _v in list(PLAYS.items()):  # las otras maneras de un mismo Hatsu: «aura_web/gancho», que solo dice lo que cambia
    PLAYS.update({f"{_k}/{n}": {**_v, **how} for n, how in _v.pop("otras", {}).items()})


def plays(who):
    """Un Hatsu y sus otras maneras, en orden."""
    return [who, *(k for k in PLAYS if k.startswith(who + "/"))]


def named(who):
    return who.replace("/", "_")


def compiled():
    """Compila solo si ha cambiado algo."""
    gson = next(Path.home().glob(".gradle/caches/modules-2/files-2.1/com.google.code.gson/gson/2.1*/*/gson-2.1*[0-9].jar"))
    files = [SRC / "aura/AuraPainter.java", *(SRC / "pose" / f"{n}.java" for n in ("PoseClip", "PoseRig", "Pose", "PoseBone")), *(SRC / "hatsu").glob("*.java"), *HERE.glob("*.java"), *(HERE / "plantillas").glob("*.java")]
    classes, stamp = OUT / "clases", OUT / "clases/hecho"
    classes.mkdir(parents=True, exist_ok=True)
    now = hashlib.md5(b"".join(f.read_bytes() for f in files)).hexdigest()
    if not stamp.exists() or stamp.read_text() != now:
        if subprocess.run(["javac", "-encoding", "UTF-8", "-cp", gson, "-d", classes, *files]).returncode:
            sys.exit("No compila: mira el error de arriba")
        stamp.write_text(now)
    return f"{classes}{';' if sys.platform == 'win32' else ':'}{gson}"


def shoot(sets, folder="fotos"):
    """Cada tanda: (id, nombre, (ancho, alto), sitio, color, carga, piel, cámara, tiempos). Todas en el mismo arranque de Java. Devuelve las fotos de cada una."""
    where = OUT / folder
    where.mkdir(parents=True, exist_ok=True)
    args = []
    for who, name, size, place, color, charge, skin, camera, times in sets:
        for old in where.glob(f"{name}_[0-9][0-9][0-9].png"):
            old.unlink()
        args += [who, name, *map(str, size), place, color, str(charge), skin, camera, ",".join(f"{t:.4f}" for t in times)]
    subprocess.run(["java", "-cp", compiled(), "Ensayo", REPO, where, *args], check=True)
    return [[where / f"{s[1]}_{i:03d}.png" for i in range(len(s[8]))] for s in sets]


def begins(who, charge=1):
    p = PLAYS[who]
    if "empieza" in p:  # lo de antes ya se ha visto en otra de sus maneras
        return p["empieza"]
    return -(charge * p.get("carga", 0) + (p.get("espera", 0) if charge >= 1 else 0))


def ends(who):
    p = PLAYS[who]
    return p.get("acaba", max(p.get("golpe", 0), p.get("rompe", 0)) + p.get("dura", 0) + 1.2)


def type_of(who):
    return TYPES[PLAYS[who].get("tipo", 0)]


def contact(photos, file, columns):
    first = Image.open(photos[0])
    w, h = first.size
    page = Image.new("RGB", (w * columns, h * -(-len(photos) // columns)))
    for i, f in enumerate(photos):
        page.paste(Image.open(f), (i % columns * w, i // columns * h))
    page.save(OUT / file)
    print(OUT / file)


def sheet(title, rows, file, width=1800):
    """rows: (texto, [(foto, pie)…]). Cada fila se reparte el ancho."""
    big, small = ImageFont.truetype("segoeuib.ttf", 26), ImageFont.truetype("segoeui.ttf", 17)
    fitted, y = [], 56 if title else 6
    for text, cells in rows:
        w = (width - 6 * (len(cells) + 1)) // len(cells)
        first = Image.open(cells[0][0])
        h = round(first.height * w / first.width)
        fitted.append((text, cells, w, h, y))
        y += (32 if text else 6) + h + 28
    img = Image.new("RGB", (width, y + 4), BACK)
    draw = ImageDraw.Draw(img)
    draw.text((8, 10), title, font=big, fill=INK)
    for text, cells, w, h, top in fitted:
        draw.text((8, top + 2), text, font=small, fill=INK)
        top += 30 if text else 4
        for i, (photo, foot) in enumerate(cells):
            x = 6 + i * (w + 6)
            img.paste(Image.open(photo).resize((w, h), Image.LANCZOS), (x, top))
            draw.text((x + 3, top + 2 + h), foot, font=small, fill=SOFT)
    Path(file).parent.mkdir(parents=True, exist_ok=True)
    # Una imagen del repositorio va en jpg, para que no pase de un mega.
    img.save(file, **({"quality": 86, "optimize": True} if str(file).endswith(".jpg") else {"optimize": True}))
    print(file, f"{Path(file).stat().st_size / 1e6:.2f} MB")


def encode(job):
    photos, file = job
    frames = [Image.open(f).convert("RGB") for f in photos]
    frames[0].save(file, save_all=True, append_images=frames[1:], duration=round(1000 / FPS), loop=0, quality=80, method=2)
    return f"{file} {file.stat().st_size / 1e6:.1f} MB"


def span(a, b):
    return [a + i / FPS for i in range(round((b - a) * FPS))]


# ── Órdenes ──────────────────────────────────────────────────────────────────

def prueba(who, *rest):
    camera = rest[0] if rest and rest[0].isalpha() else "lado"
    times = [float(t) for t in rest if not t.isalpha()]
    if not times:
        a, b = begins(who) - 0.1, ends(who)
        times = [0, 45, 90, 135, 180, 270, 1000, 1090] if camera == "sola" else [a + (b - a) * i / 11 for i in range(12)]
    _, color, skin = type_of(who)
    [photos] = shoot([(who, f"{named(who)}_p", (560, 340), "DAY", color, 1, skin, camera, times)])
    contact(photos, f"{named(who)}_prueba.png", 4 if len(times) > 6 else 3)


def varias(*asked):
    """Cada petición, en su propio Java y todas a la vez: mirar cinco Hatsus cuesta lo que mirar uno."""
    def one(job):
        n, ask = job
        who, camera, times = (ask.split(":") + ["lado", ""])[:3] if ask.count(":") < 2 else ask.split(":")
        a, b = begins(who) - 0.1, ends(who)
        times = [float(t) for t in times.split(",")] if times else [a + (b - a) * i / 7 for i in range(8)]
        return shoot([(who, f"varias{n}", (560, 340), "DAY", type_of(who)[1], 1, type_of(who)[2], camera, times)])[0]
    compiled()
    with ThreadPoolExecutor(5) as pool:
        rows = list(pool.map(one, enumerate(asked)))
    blank = OUT / "fotos/varias_hueco.png"
    Image.new("RGB", (560, 340), BACK).save(blank)
    contact([f for row in rows for f in row + [blank] * (-len(row) % 4)], "varias.png", 4)


def golpe(who, camera="lado"):
    hit = max(0, PLAYS[who].get("golpe", 0))
    _, color, skin = type_of(who)
    [photos] = shoot([(who, f"{who}_g", (560, 340), "DAY", color, 1, skin, camera, [hit + (i - 5) / FPS for i in range(16)])])
    contact(photos, f"{who}_golpe.png", 4)


def lamina(who):
    p, (_, color, skin) = PLAYS[who], type_of(who)
    say, full = p["lamina"], ends(who)
    one = lambda name, size, camera, times, charge=1, look=(color, skin), place="DAY": (who, f"{who}_{name}", size, place, look[0], charge, look[1], camera, times)
    acts, eyes, grow = say["momentos"], say.get("ojos", []), say.get("carga", [])
    sets = [one("acto", (720, 405), "lado", [t for t, _ in acts])]
    rows = [("De principio a fin", 0, acts)]
    if p.get("modelos"):
        sets.append(one("solo", (450, 400), "sola", [20, 60, 180, 1000]))
        rows.insert(0, (say["modelo"], 1, [(0, "de frente"), (0, "de lado"), (0, "por detrás"), (0, "desde arriba")]))
    if grow:
        rows.insert(-1, ("La carga se nota", len(sets), grow))
        sets.append(one("nivel", (450, 400), "cerca", [t for t, _ in grow]))
    if eyes:
        rows.append(("Por tus ojos", len(sets), eyes))
        sets.append(one("ojos", (720, 405), "ojos", [t for t, _ in eyes]))
    if "noche" in say:
        rows.append(("De noche", len(sets), say["noche"]))
        sets.append(one("noche", (720, 405), "lado", [t for t, _ in say["noche"]], place="NIGHT"))
    base = len(sets)
    sets += [] if "color" not in say else [one(f"color{i}", (450, 400), say.get("color_camara", "cerca"), [say["color"]], 1, c[1:], "DAY" if i < 3 else "NIGHT") for i, c in enumerate(TYPES)]
    photos = shoot(sets)
    page = []
    for text, k, cells in rows:
        cells = [(f, foot) for f, (_, foot) in zip(photos[k], cells)]
        page += [(text if i == 0 else "", cells[i:i + 3]) for i in range(0, len(cells), 3)] if len(cells) > 4 else [(text, cells)]
    if "color" in say:
        page.append(("Coge el color de quien lo lanza", [(photos[base + i][0], c[0] + ("" if i < 3 else ", de noche")) for i, c in enumerate(TYPES)]))
    sheet(say["titulo"], page, OUT / f"{who}.png")


def video(who):
    _, color, skin = type_of(who)
    size, last = (800, 450), ends(who)
    sets = [(who, f"{who}_v1", size, "DAY", color, 1, skin, "lado", span(begins(who) - 0.35, last)), (who, f"{who}_v2", size, "DAY", color, 1, skin, "ojos", span(begins(who) - 0.35, last)),
            (who, f"{who}_v3", size, "DAY", color, 0, skin, "lado", span(-0.4, last - 0.2)), (who, f"{who}_v4", size, "NIGHT", TYPES[1][1], 1, TYPES[1][2], "lado", span(begins(who) - 0.25, last))]
    a, b, c, d = shoot(sets)
    jobs = [(a, OUT / f"{who}.webp"), (b, OUT / f"{who}_ojos.webp"), (c + d, OUT / f"{who}_noche.webp")]
    with ProcessPoolExecutor(3) as pool:
        print(*pool.map(encode, jobs), sep="\n")


def cut(who, t):
    """«corte»: el rato en que no cambia nada y que el vídeo del lote se salta, para no estar ocho segundos mirando lo mismo."""
    a, b = PLAYS[who].get("corte", (0, 0))
    return a < t < b


def lote(number, *only):
    """Los del lote que tengan «momentos»: cinco de lado y uno por tus ojos. Hasta cinco Hatsus por lámina y por vídeo, todo a la vez. Con más números, solo esas láminas: «lote 9 3 4»."""
    names = json.loads((REPO / "src/main/resources/assets/myhunterxh/lang/es_es.json").read_text(encoding="utf-8"))
    kinds = [plays(k) for k, v in DATA["hatsus"].items() if str(v["lote"]) == number and "momentos" in PLAYS.get(k, {})] or [[k] for k, v in MAUS["maus"].items() if v["tipo"] == number and "momentos" in PLAYS.get(k, {})]
    who, most = sum(kinds, []), 5 if max(map(len, kinds)) == 1 else 7
    each, halves = -(-len(who) // -(-len(who) // most)), [[]]  # seis van en dos de tres, no en una de cinco y otra de uno
    for kind in kinds:  # las maneras de un mismo Hatsu, siempre juntas
        if halves[-1] and len(halves[-1]) + len(kind) > max(each, most if most > 5 else 0):
            halves.append([])
        halves[-1] += kind
    compiled()
    with ThreadPoolExecutor(2) as pool:
        for made in pool.map(lambda job: half(number, *job, {k: names[f"{'mau' if k in MAUS['maus'] else 'hatsu'}.myhunterxh.{k.split('/')[0]}"] + (f", {PLAYS[k]['manera']}" if "manera" in PLAYS[k] else "") for k in who}), [h for h in enumerate(halves, 1) if not only or str(h[0]) in only]):
            print(*made, sep="\n")


def maneras(*who):
    """Cada uno en todas sus maneras, en una fila: el mismo momento («mejor», o el tercero) con cada elemento. Con el nombre de un tipo, sus cuatro Maus."""
    who = [k for k, v in MAUS["maus"].items() if v["tipo"] == who[0]] if who[0] not in PLAYS else who
    names = json.loads((REPO / "src/main/resources/assets/myhunterxh/lang/es_es.json").read_text(encoding="utf-8"))
    best, all_ = lambda k: PLAYS[k].get("mejor", PLAYS[k]["momentos"][min(2, len(PLAYS[k]["momentos"]) - 1)][0]), {k: plays(k) for k in who}
    photos = iter(shoot([(w, f"{named(w)}_n", (560, 400), "DAY", type_of(w)[1], 1, type_of(w)[2], "lado", [best(w)]) for k in who for w in all_[k]]))
    sheet("", [(names[f"{'mau' if k in MAUS['maus'] else 'hatsu'}.myhunterxh.{k}"], [(next(photos)[0], PLAYS[w].get("manera", PLAYS[w].get("primera", ""))) for w in all_[k]]) for k in who], OUT / "maneras.jpg", 2040)


def half(number, part, who, names):
    look, known = lambda k: type_of(k)[1:], ficha.techniques()
    codes = {k: f"Mau · {MAUS['maus'][k]['papel']}" if k in MAUS["maus"] else ficha.rank(known[k.split('/')[0]][2])[0] for k in who}
    stills = shoot([(k, f"{named(k)}_m", (640, 360), "DAY", look(k)[0], 1, look(k)[1], "lado", [t for t, _ in PLAYS[k]["momentos"]]) for k in who]
                   + [(k, f"{named(k)}_y", (640, 360), "DAY", look(k)[0], 1, look(k)[1], "ojos", [PLAYS[k]["ojo"]]) for k in who])
    title = lambda k: f"{names[k]} · de nacimiento · {PLAYS[k]['raza']}" if "raza" in PLAYS[k] else f"{names[k]} · {type_of(k)[0]} · {codes[k]}"
    rows = [(title(k), [*zip(p, (foot for _, foot in PLAYS[k]["momentos"])), (y[0], "Por tus ojos")]) for k, p, y in zip(who, stills, stills[len(who):])]
    sheet("", rows, OUT / f"lote{number}_{part}.jpg", 2040)
    with ThreadPoolExecutor(3) as pool:
        films = list(pool.map(lambda k: shoot([(k, f"{named(k)}_v", (640, 360), "DAY", look(k)[0], 1, look(k)[1], "lado", [t for t in span(begins(k) - 0.3, ends(k) + 0.15) if not cut(k, t)])])[0], who))
    font, frames = ImageFont.truetype("segoeuib.ttf", 20), []
    for k, film in zip(who, films):
        for f in film:
            img = Image.open(f).convert("RGB")
            ImageDraw.Draw(img).text((12, 8), names[k], font=font, fill="white", stroke_width=2, stroke_fill="black")
            frames.append(img)
    file = OUT / f"lote{number}_{part}.webp"
    frames[0].save(file, save_all=True, append_images=frames[1:], duration=round(1000 / FPS), loop=0, quality=78, method=1)
    return [file]


def plantillas():
    rows = [(k, v) for k, v in DATA["plantillas"].items() if "momentos" in v]
    photos = shoot([(k, f"{k}_l", (560, 340), "DAY", type_of(k)[1], 1, type_of(k)[2], "lado", [t for t, _ in v["momentos"]]) for k, v in rows])
    sheet("", [(f"{k}: {v['para']}", list(zip(p, (foot for _, foot in v["momentos"])))) for (k, v), p in zip(rows, photos)], REPO / "docs/img/hatsu-plantillas.jpg", 1500)


def game_textures(models):
    """Prepara los modelos que falten y les pone la textura que llevan en el juego: la de prueba se vuelve a pintar cada vez y cambia si mejora el taller, aunque el juego siga igual."""
    made, saved = REPO / "build/modelos", REPO / "src/main/resources/assets/myhunterxh/textures/hatsu"
    missing = [m for m in models if not (made / f"{m}.json").exists()]
    with ThreadPoolExecutor(5) as pool:
        list(pool.map(lambda i: subprocess.run([sys.executable, "hacer.py", *missing[i::5]], cwd=REPO / "art_templates/modelos", check=True, stdout=subprocess.DEVNULL) if missing[i::5] else None, range(5)))
    for m in models:
        for file in (f"{m}.png", f"{m}_glowmask.png"):
            for own in (saved / file, saved.parent / "entity" / file):
                if own.exists():
                    shutil.copyfile(own, made / file)


def iguales(*save):
    """Ocho momentos de cada Hatsu aprobado, en una huella. Si una pieza común cambia, dice cuáles se ven distintos."""
    file = HERE / "aprobados.json"
    known = json.loads(file.read_text(encoding="utf-8")) if file.exists() else {}
    names = [p for k, v in [*DATA["hatsus"].items(), *MAUS["maus"].items()] if v.get("estado") in ("dibujado", "aprobado", "juego") for p in plays(k)]
    if not names:
        raise SystemExit("No hay ninguno que comparar: mira los estados de hatsus.json")
    game_textures(dict.fromkeys(m for k in names for m in PLAYS[k].get("modelos", []) + [b["modelo"] for b in PLAYS[k].get("criaturas", [])]))
    sets = [(k, f"{named(k)}_i", (320, 200), "DAY", type_of(k)[1], 1, type_of(k)[2], "lado", [begins(k) + (ends(k) - begins(k)) * i / 7 for i in range(8)]) for k in names]
    compiled()
    with ThreadPoolExecutor(4) as pool:  # en cuatro Java a la vez: tarda la tercera parte
        parts = list(pool.map(shoot, [sets[n::4] for n in range(4)]))
    shots = {names[n + 4 * i]: p for n, part in enumerate(parts) for i, p in enumerate(part)}
    now = {k: hashlib.md5(b"".join(Image.open(f).tobytes() for f in shots[k])).hexdigest() for k in names}
    if save:
        file.write_text(json.dumps(now, indent=2) + "\n", encoding="utf-8")
        return print("Guardados:", *names)
    changed, fresh = [k for k in names if k in known and known[k] != now[k]], [k for k in names if k not in known]
    print("Se ven distintos:" if changed else "Todos iguales:", *(changed or [k for k in names if k in known]))
    if fresh:
        print("Sin huella todavía (se guarda con el visto bueno):", *fresh)
    raise SystemExit(bool(changed))


if __name__ == "__main__":
    if len(sys.argv) < 2 or sys.argv[1] not in ("prueba", "varias", "golpe", "lamina", "video", "lote", "maneras", "plantillas", "iguales"):
        raise SystemExit(__doc__)
    globals()[sys.argv[1]](*sys.argv[2:])
