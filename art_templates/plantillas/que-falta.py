"""Qué tiene y qué le falta a algo del mod, con el archivo donde va cada cosa. Solo lee: nunca escribe.

    python3 art_templates/plantillas/que-falta.py hatsu nen_ball          uno a uno, los sitios que toca. También: shu, gesto, carta, sonido, mau
    python3 art_templates/plantillas/que-falta.py todo                    todo lo que hay, y enseña solo lo que falta
    python3 art_templates/plantillas/que-falta.py nuevo hatsu mi_hatsu --tipo EMITTER --rango AVANZADO --como proyectil
                                                                          la plantilla con el nombre puesto y las líneas de cada lista, para copiar

✔ está   ✘ falta   ? parece un olvido: míralo a mano   · no lo lleva, y puede estar bien: decídelo tú
Debajo de cada falta, la prueba de la CI que la vigila. La guía: docs/AMPLIAR-EL-MOD.md.
"""
import argparse
import json
import re
import statistics
import struct
import sys
from functools import lru_cache
from pathlib import Path

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[1]
JAVA, ASSETS, ART = REPO / "src/main/java/com/myhunterxh", REPO / "src/main/resources/assets/myhunterxh", REPO / "art_templates"
OK, NO, ASK, BARE = "✔", "✘", "?", "·"
NOBODY = "ninguna prueba"
RANKS = {"PRINCIPIANTE": "Principiante", "AVANZADO": "Avanzado", "MAESTRO": "Maestro"}
HOW = {"instantaneo": ("HatsuInstantaneo.java", "nen_chain"), "cargado": ("HatsuCargado.java", "jajanken_rock"),
       "proyectil": ("HatsuProyectil.java", "nen_punch_ranged"), "mantenido": ("HatsuMantenido.java", "lightning_palm")}
TEXTS = ("", ".desc", ".use", ".howto")


@lru_cache(None)
def read(path):
    return path.read_text(encoding="utf-8") if path.is_file() else ""


@lru_cache(None)
def data(path):
    return json.loads(read(path) or "{}")


def java(name): return read(JAVA / name)


def lang(code): return data(ASSETS / f"lang/{code}.json")


def untold(*keys):
    """Las claves que faltan, y en qué idioma."""
    return [f"{k} ({code[:2]})" for code in ("es_es", "en_us") for k in keys if k not in lang(code)]


def block(text, start, a="{", b="}"):
    """Desde ahí hasta que se cierra lo primero que se abre."""
    deep = 0
    for m in re.compile(re.escape(a) + "|" + re.escape(b)).finditer(text, text.index(a, start)):
        deep += 1 if m[0] == a else -1
        if not deep:
            return text[start:m.end()]
    return text[start:]


def listed(name, start):
    """Lo que hay entre comillas en una lista, desde donde empieza hasta su punto y coma."""
    text = java(name)
    i = text.find(start)
    return set(re.findall(r'"([\w.]+)"', text[i:text.index(";", i)])) if i >= 0 else set()


def pairs(name, start):
    """id → lo que lleva, en un Map.ofEntries."""
    text = java(name)
    i = text.find(start)
    return dict(re.findall(r'entry\("(\w+)", (?:new )?([\w.]+)', text[i:text.index(";", i)])) if i >= 0 else {}


def calls(name, call):
    """De cada llamada a una función, lo que lleva entre comillas y la llamada entera."""
    text = java(name)
    for m in re.finditer(r"(?<![\w.])" + call + r"\(", text):
        args = block(text, m.start(), "(", ")")
        yield re.findall(r'"(\w+)"', args), args


def watch(guard): return f"no lo vigila {guard}" if guard == NOBODY else f"lo vigila {guard}"


def spot(path, needle):
    text = read(path)
    i = text.find(needle)
    return f"{path.relative_to(REPO).as_posix()}:{text.count(chr(10), 0, i) + 1}" if i >= 0 else path.relative_to(REPO).as_posix()


# ── Lo que hay ───────────────────────────────────────────────────────────────

@lru_cache(None)
def techniques():
    out = {}
    for f in sorted((JAVA / "hatsu/techniques").glob("*.java")):
        for m in re.finditer(r'new HatsuTechnique\("(\w+)", NenType\.(\w+), MentorRank\.(\w+), ([\d.]+)F?, (\d+), ([\d.]+)F?', read(f)):
            code = block(read(f), m.start())
            out[m[1]] = dict(type=m[2], rank=m[3], aura=float(m[4]), rest=int(m[5]) / 20, learn=float(m[6]), file=f, code=code, born=False)
    for f in sorted((JAVA / "race/birth").glob("*.java")):
        if m := re.search(r'super\("(\w+)", Race\.(\w+), NenType\.(\w+)', read(f)):
            out[m[1]] = dict(type=m[3], rank=None, race=m[2], village="extends VillageHatsu" in read(f), file=f, code=read(f), born=True)
    for t in out.values():
        code = t["code"]
        t["how"] = "mantenido" if "return HatsuCastMode.CHANNELED" in code else "conjurado" if "return HatsuCastMode.CAST_TIME" in code else "cargado" if "int maxChargeTicks" in code else "instantáneo"
    return out


SHEETS = "hatsu/HatsuSheets.java"


@lru_cache(None)
def sheets():
    """La ficha de cada técnica: su línea is("id", GESTO).… en HatsuSheets, con lo que lleva detrás."""
    out = {}
    for m in re.finditer(r'\bis\("(\w+)", (\w+)\)((?:\.\w+\([^()]*\))*)', java(SHEETS)):
        more = dict(re.findall(r"\.(\w+)\(([^()]*)\)", m[3]))
        out[m[1]] = dict(gesture=m[2], line=m[0], **{k: v.split(".", 1)[-1] if k in ("element", "wound") else v for k, v in more.items()})
    return out


@lru_cache(None)
def maus():
    """Cada Mau, con lo que dice su línea del registro."""
    line = r'\b(?:add|aim)\("(\w+)", NenType\.(\w+), MauRole\.(\w+), CastFocus\.(\w+), (\w+)::(\w+)\)'
    return {m[1]: dict(type=m[2], role=m[3], gesture=m[4], kit=m[5], cast=m[6]) for m in re.finditer(line, java("nen/mau/MauRegistry.java"))}


def focuses(): return {i: x["gesture"] for i, x in sheets().items()}


@lru_cache(None)
def teachers():
    """Quién enseña qué, del árbol, y de qué tipo y rango es cada personaje."""
    tree, person = {}, {}
    for m in re.finditer(r'teaches\("(\w+)", "\w+", "[^"]*", NenType\.(\w+), MentorRank\.(\w+)(?:,([^;]*))?\);', java(SHEETS)): # Nobunaga no enseña ningún Hatsu
        tree[m[1]] = m[2], m[3], re.findall(r'\bis\("(\w+)"', m[4] or "")
    for m in re.finditer(r'registerMentor\(\s*"(\w+)", MentorRank\.(\w+), NenType\.(\w+)\);', java("common/registry/ModEntities.java")):
        person[m[1]] = m[3], m[2]
    return tree, person


@lru_cache(None)
def waiting():
    """Los que están hechos y aún no enseña nadie."""
    return {i for m in re.finditer(r"^        waiting\(([^;]*)\);", java(SHEETS), re.M) for i in re.findall(r'\bis\("(\w+)"', m[1])}


def fits():
    """Cuántas técnicas caben en la pantalla de un instructor."""
    m = re.search(r"FOUR = \{(.*?)\};", java("client/screen/UmbrellaTreeScreen.java"))
    return m[1].count("{") if m else 99


def numbers(rank):
    mine = [t for t in techniques().values() if t["rank"] == rank]
    return [t["aura"] for t in mine], [t["rest"] for t in mine], [t["learn"] for t in mine]


# ── Un Hatsu ─────────────────────────────────────────────────────────────────

def hatsu(who):
    t = techniques().get(who)
    if not t:
        return None
    out, code, born = [], t["code"], t["born"]
    add = lambda mark, what, detail, guard=NOBODY: out.append((mark, what, detail, guard))
    has = lambda ok, what, good, bad, guard=NOBODY: add(OK if ok else NO, what, good if ok else bad, guard)
    village = born and t["village"]
    texts = "VillageTests.everyVillageTeachesOne" if village else "BirthTests.everyRaceIsBornWithOne"
    call = ("extends VillageHatsu" if village else "extends BirthHatsu") if born else f'new HatsuTechnique("{who}"'

    if born:
        cls = t["file"].stem
        has(f"new {cls}()" in java("race/birth/Births.java"), "Técnica", spot(t["file"], call), f"falta new {cls}() en race/birth/Births.java, register()")
    else:
        add(OK, "Técnica", spot(t["file"], call))
        aura, rest, _ = numbers(t["rank"])
        inside = min(aura) <= t["aura"] <= max(aura) and min(rest) <= t["rest"] <= max(rest)
        add(OK if inside and len(aura) > 1 else ASK, "Números", f"{t['aura']:g} de aura y {t['rest']:g} s. En su rango, de {min(aura):g} a {max(aura):g} y de {min(rest):g} a {max(rest):g} s", "StarTests.nothingLocksItself, solo la recarga")

    if "◆" in code:
        add(NO, "Huecos", f"quedan {code.count('◆')} ◆ de la plantilla en su código")

    sheet = sheets().get(who, {})
    gesture = sheet.get("gesture")
    has(gesture, "Ficha", sheet.get("line"), f'sin su línea is("{who}", GESTO) en {SHEETS}', "AttributeTests.everyTechniqueHasAPose")

    icon = ASSETS / f"textures/gui/hatsu/{who}.png"
    size = struct.unpack(">II", icon.read_bytes()[16:24]) if icon.is_file() else None
    has(size == (32, 32), "Icono", "32×32", f"{'mide %d×%d' % size if size else 'no está'}: textures/gui/hatsu/{who}.png", "ServerSmokeTests.everyTechniqueHasIcon, solo que esté")
    if size and not re.search(rf"^def {who}\(c\)", read(ART / "hatsu_icons/generar.py"), re.M):
        add(ASK, "Icono", "no sale de art_templates/hatsu_icons/generar.py: bien si es un dibujo a mano")

    fx = pairs("client/hatsu/Looks.java", "ALL =").get(who)
    ready = bool(sheet) and "undrawn" not in sheet
    has(fx and (JAVA / f"client/hatsu/{fx}.java").is_file(), "Aspecto", f"client/hatsu/{fx}.java", "sin su clase Fx y su línea en client/hatsu/Looks.java: no se ve", "ServerSmokeTests.hatsuLooksMatch, solo si está a medias")
    has(ready, "Aspecto, servidor", "lo dice su ficha", "su ficha dice undrawn(): quítalo al ponerlo en Looks", "ServerSmokeTests.hatsuLooksMatch, solo si está a medias")
    # Los que dejan algo en marcha avisan desde su propia clase, la que lleva su ID.
    own = "".join(t for t in (read(f) for f in sorted((JAVA / "hatsu").glob("*/*.java"))) if re.search(rf'\bID = "{who}"', t))
    tells = re.search(r"HatsuLook\.blow\(|\.drawn(As|With|Among)\(", code + own)
    has(tells, "Aviso del golpe", "la técnica avisa a quien la dibuja", "no llama a HatsuLook.blow(p, id())…send() ni a drawnAs: el golpe no se dibuja")
    if t["how"] == "mantenido" and tells and not re.search(r"\.(pulse|touch)\(\)", code):
        add(NO, "Aviso del golpe", "se mantiene y no manda .pulse(): su dibujo se apaga al segundo y medio")

    book = data(ART / "hatsus/hatsus.json")
    mine, trial = book["hatsus"].get(who), book["ensayos"].get(who)
    state = (mine or {}).get("estado")
    has(mine and trial, "Ficha del dibujo", f"plantilla {(mine or {}).get('plantilla')}, estado «{state}»", f"falta en art_templates/hatsus/hatsus.json ({'ensayos' if mine else 'hatsus'})", "ficha.py, a mano")
    has(who in data(ART / "hatsus/aprobados.json"), "Dibujo guardado", "en aprobados.json", "al aprobarlo, desde art_templates/hatsus: python dibujar.py iguales guardar", "dibujar.py iguales, a mano")
    for m in (trial or {}).get("modelos", []):
        need = [ASSETS / f"geo/hatsu/{m}.geo.json", ASSETS / f"textures/hatsu/{m}.png", ASSETS / f"textures/hatsu/{m}_glowmask.png",
                REPO / f"art/blockbench/{m}.bbmodel", ART / f"modelos/{m}.js"]
        lost = [p.relative_to(REPO).as_posix() for p in need if not p.is_file()]
        has(not lost, "Modelo", m, f"{m}: no está {', '.join(lost)}")

    test = "ClashTests.everyChargedOneIsDecided"
    if t["how"] in ("cargado", "conjurado"):
        has(("clash" in sheet) != ("noClash" in sheet), "Choque", f"a {sheet.get('clash')} bloques" if "clash" in sheet else "no choca", "se carga: su ficha lleva .clash(bloques) o .noClash()", test)
    else:
        has("clash" not in sheet, "Choque", "no se carga: no hace falta", "su ficha lleva .clash(…) y no se carga", test)

    element = sheet.get("element") or ("el de quien lo lanza" if "ownElement" in sheet else None)
    clue = next((name for name, hint in (("FUEGO", r"Kind\.FIRE|igniteFor|setRemainingFireTicks"), ("HIELO", r"Kind\.FROST|setTicksFrozen"),
                                       ("VENENO", r"Kind\.POISON|new MobEffectInstance\(MobEffects\.POISON"), ("RAYO", r"NenChain\.lightning")) if re.search(hint, code)), None)
    hurts = re.search(r"\.hurt\(|NenProjectile\.(shoot|spawnAt)\(|NenZone\.spawn\(", code)
    if element:
        add(OK, "Elemento", element, "HatsuTests.everyTechniqueWorks mira que lo deje. El olvido, " + NOBODY)
    else:
        add(ASK if clue else BARE, "Elemento", f"ninguno, y su código parece de {clue}: .element(Element.{clue}) en su ficha" if clue else "ninguno. Si moja, quema, hiela, envenena, sopla, electrocuta o golpea: .element(Element.…) en su ficha")

    wound = sheet.get("wound")
    # FUEGO no cuenta: los del Emisor lo llevan por su tipo, y la Bola de Nen deja herida de aura a propósito (HuntTests).
    why = f"elemento {element}" if element in ("GOLPE", "RAYO") else f"gesto {gesture}" if gesture in ("FIST", "ROCK", "SLAM") else None
    if wound:
        add(OK, "Herida de caza", wound)
    else:
        add(ASK if hurts and why else BARE, "Herida de caza", f"cuenta como aura, y con {why} parece un golpe: .wound(Wound.…) en su ficha" if hurts and why else "aura. Si corta, pincha, golpea o quema: .wound(Wound.…) en su ficha")

    plain = "alone" in sheet
    has(not (plain and hurts and not born), "Toca a alguien", "no: su ficha dice alone()" if plain else "sí. Si no toca a nadie, .alone() en su ficha", "su ficha dice alone() y su código hace daño", "HatsuTests.everyTechniqueWorks, en los dos sentidos")
    after = [block(code, m.start(), "(", ")") for m in re.finditer(r"MauEffects\.add\(|HatsuLook\.later\(", code)]
    if any(".hurt(" in a and "asHatsu(" not in a for a in after):
        add(ASK, "Daño de después", "algo pasa más tarde y no hay asHatsu(id(), …): ese daño no contaría como de esta técnica")

    has(re.search(rf'(trial|TRIALS\.put)\("{who}"', java("gametest/HatsuTests.java")), "Prueba", "en HatsuTests", f'falta trial("{who}", …) en gametest/HatsuTests.java, TRIALS', "HatsuTests.everyTechniqueWorks")

    if born:
        add(OK, "Quién lo enseña", f"su aldea, con Births.teach: es de {t['race']}" if village else f"nadie: es de nacimiento, de {t['race']}", texts)
    else:
        tree = {m: v for m, v in teachers()[0].items() if who in v[2]}
        if who in waiting():
            add(BARE, "Quién lo enseña", "espera a que el autor lo diga: su ficha está en waiting(…)")
        else:
            has(tree, "Quién lo enseña", ", ".join(tree), "nadie: hatsu/umbrella/HatsuUmbrellas.java, build()", "MentorTests.everyHatsuCanBeLearned")
        if tree:
            for m, (kind, rank, all_) in tree.items():
                if kind != t["type"]: # de otro rango sí: la aguja de Illumi, la cadena de Silva
                    add(ASK, "Quién lo enseña", f"{m} es {kind} {rank}, y la técnica, {t['type']} {t['rank']}")
                if all_.index(who) >= fits():
                    add(NO, "Quién lo enseña", f"es la {all_.index(who) + 1}.ª de {m} y su pantalla dibuja {fits()}: client/screen/UmbrellaTreeScreen.java, spots()")

    keys = [f"hatsu.myhunterxh.{who}{k}" for k in TEXTS] + ([f"birth.myhunterxh.{who}.price"] if born else [])
    keys += [f"hatsu.myhunterxh.fail.{m}" for m in re.findall(r'fail\(p, "(\w+)"', code)] + re.findall(r'translatable\("([\w.]+)"[,)]', code)
    lost = untold(*dict.fromkeys(keys))
    has(not lost, "Textos", f"{len(set(keys))} claves, en los dos idiomas", "faltan " + ", ".join(lost), texts if born else NOBODY)
    has(re.search(rf'look\(mc, \w+, home, [^,]+, "{who}"|String id = "{who}"', java("client/dev/ClientCheck.java")), "Fotos", "en ClientCheck", f'sin look(…, "{who}", …) en client/dev/ClientCheck.java')
    if not born:
        has(f"`{who}`" in read(REPO / "docs/HATSU_MECHANICS.md"), "Papeles", "en HATSU_MECHANICS.md", "sin su fila en docs/HATSU_MECHANICS.md. Las cifras, de su línea HATSU en la CI")
    name = lang("es_es").get(f"hatsu.myhunterxh.{who}", who)
    return f"{name} ({who}) · {t['type']} · {RANKS.get(t['rank'], 'de la aldea' if village else 'de nacimiento')} · {t['how']}", out


# ── Un uso de Shu ────────────────────────────────────────────────────────────

@lru_cache(None)
def shu_apps():
    return {m[1].lower(): (m[2], m[3] == "true") for m in re.finditer(r"^\s+([A-Z0-9_]+)\(ShuCategory\.(\w+), (true|false)\)", java("shu/ShuApp.java"), re.M)}


@lru_cache(None)
def shu_code():
    """Los archivos que hacen algo con el Shu, sin sus comentarios."""
    files = [f for d in ("shu", "events", "hunt", "nen/system") for f in sorted((JAVA / d).glob("*.java")) if f.name != "ShuApp.java"]
    return {f: re.sub(r"//[^\n]*|/\*.*?\*/", lambda m: "\n" * m[0].count("\n"), read(f), flags=re.S) for f in files if "ShuApp" in read(f)}


def shu(who):
    if who not in shu_apps():
        return None
    (kind, done), out, NAME = shu_apps()[who], [], who.upper()
    add = lambda mark, what, detail, guard=NOBODY: out.append((mark, what, detail, guard))
    has = lambda ok, what, good, bad, guard=NOBODY: add(OK if ok else NO, what, good if ok else bad, guard)
    has(done, "Entrada", spot(JAVA / "shu/ShuApp.java", NAME + "("), "en ShuApp pone false: no hace nada")
    uses = [(f, text, m) for f, text in shu_code().items() for m in re.finditer(rf"ShuApp\.{NAME}\b|\bcase [A-Z0-9_, ]*\b{NAME}\b", text)]
    has(uses, "Efecto", ", ".join(dict.fromkeys(f"{f.relative_to(REPO).as_posix()}:{text.count(chr(10), 0, m.start()) + 1}" for f, text, m in uses)), "nadie pregunta por él: shu/ShuSword, shu/ShuMace o events/Shu*.java")
    tool = re.search(r"case ([A-Z_, ]+) -> true", java("shu/ShuCategory.java"))[1].split(", ")
    if uses and kind in tool:
        lone = [text[text.rfind("\n", 0, m.start()):m.end()].strip() for f, text, m in uses if "ShuEffects.active(" in text and not re.search(r"ShuEffects\.(has|all)\(", text)]
        has(not lone, "Dos usos a la vez", "pregunta con has o all", "pregunta con ShuEffects.active: si va el segundo de los dos, no hace nada", "RebirthTests, solo con dos usos del pico")
    here = "".join(text for f, text in shu_code().items() if any(f == u[0] for u in uses))
    if kind in ("SWORD", "MACE"):
        good = "cada golpe, en CombatNenEvents"
    elif kind in ("PICKAXE", "AXE", "SHOVEL", "HOE") and re.search(r"BreakEvent|BlockDropsEvent|BreakSpeed", here):
        good = "cada bloque roto, en ShuMining"
    else:
        good = re.search(rf"ShuMastery\.record\(\w+, (?:[\w.]+\.)?{kind}\)", here) and f"ShuMastery.record con {kind}"
    has(good, "Cuenta para el Emblema", good, f"sin ShuMastery.record(player, ShuCategory.{kind}) donde hace efecto")
    if "◆" in "".join(read(u[0]) for u in uses):
        add(NO, "Huecos", "quedan ◆ de la plantilla en su archivo")
    lost = untold(f"shu.myhunterxh.app.{who}", f"shu.myhunterxh.app.{who}.desc", f"shu.myhunterxh.category.{kind.lower()}")
    has(not lost, "Textos", "nombre, .desc y su categoría, en los dos idiomas", "faltan " + ", ".join(lost))
    has(f"case {kind} ->" in java("client/screen/ShuSelectScreen.java"), "Icono de su categoría", f"{kind} en ShuSelectScreen", f"falta {kind} en client/screen/ShuSelectScreen.java, icon()", "no compila")
    tests = [f.stem for f in sorted((JAVA / "gametest").glob("*.java")) if f"ShuApp.{NAME}" in read(f)]
    add(OK if tests else ASK, "Prueba", ", ".join(tests) or "ninguna lo toca. Ejemplo para copiar: AdjustTests, con SEISMIC_WAVE")
    return f"{lang('es_es').get('shu.myhunterxh.app.' + who, who)} ({who}) · {kind}", out


# ── Un gesto ─────────────────────────────────────────────────────────────────

@lru_cache(None)
def gestures():
    head = java("hatsu/CastFocus.java").split("EDGE_FROM")[0]
    return {m[2]: (m[1], int(m[3] or 0)) for m in re.finditer(r'^\s+([A-Z]+)\("(\w+)"(?:, (\d+))?\)[,;]', head, re.M)}


def gesto(who):
    if who not in gestures():
        return None
    (NAME, peak), out = gestures()[who], []
    add = lambda mark, what, detail, guard=NOBODY: out.append((mark, what, detail, guard))
    has = lambda ok, what, good, bad, guard=NOBODY: add(OK if ok else NO, what, good if ok else bad, guard)
    add(OK, "Entrada", spot(JAVA / "hatsu/CastFocus.java", f'{NAME}("'))
    kept = [t for t, f in focuses().items() if f == NAME and techniques().get(t, {}).get("how") == "mantenido"]
    for file, seen in (("nen_cast", "del cuerpo"), ("nen_cast_fp", "de los brazos, en primera persona")):
        clips = data(ASSETS / f"player_animations/{file}.animation.json").get("animations", {})
        lost = [f"{who}.{p}" for p in (("release",) if peak else ("charge", "release")) if f"{who}.{p}" not in clips]
        has(not lost, f"Animación {seen}", ", ".join(k for k in clips if k.startswith(who + ".")), f"falta {', '.join(lost)} en player_animations/{file}.animation.json", "AttributeTests.everyTechniqueHasAPose")
        if kept and f"{who}.channel" not in clips:
            add(ASK, f"Animación {seen}", f"sin {who}.channel, y lo usa {', '.join(kept)}, que se mantiene")
        if peak and not lost and peak / 20 >= clips[f"{who}.release"]["animation_length"]:
            add(NO, f"Animación {seen}", f"el golpe sale en el tick {peak} y el gesto dura {clips[f'{who}.release']['animation_length']} s")
    gen = read(ART / "player_animations/generar.py")
    own = re.search(r"^HATSUS=\(([^)]*)\)", gen, re.M)
    has(re.search(rf"\b(add|quick)\('{who}'", gen) or own and f"'{who}'" in own[1], "De dónde sale", "art_templates/player_animations/generar.py", "no está en art_templates/player_animations/generar.py: la próxima vez que se ejecute, se pierde")
    users = [t for t, f in focuses().items() if f == NAME] + [m for m, x in maus().items() if x["gesture"] == NAME]
    users += [f.stem for f in sorted(JAVA.rglob("*.java")) if f.stem not in ("CastFocus", "MauRegistry") and "/gametest/" not in f.as_posix() and "/client/" not in f.as_posix() and re.search(rf"CastFocus\.{NAME}\b", read(f))]
    has(users, "Quién lo usa", ", ".join(users), 'nadie: una ficha de hatsu/HatsuSheets.java, una línea de nen/mau/MauRegistry.java, o CastAnim.release(p, CastFocus.' + NAME + ")")
    named = lambda text: re.search(rf"case [A-Z, ]*\b{NAME}\b", text)
    poser = java("client/pose/PlayerPoser.java")
    add(OK, "Sigue la mirada", "no" if named(poser) else "no mientras se carga, sí al soltar" if re.search(rf"CastFocus\.{NAME}\b", poser) else "sí, por defecto (client/pose/PlayerPoser.java, aim)")
    draws = {f: bool(named(java(f"client/{f}.java"))) for f in ("pose/CastEnergyLayer", "pose/FirstPersonCast", "aura/AuraBody", "aura/FirstPersonAura")}
    # Quien tiene su propio dibujo no enseña esta energía: solo importa si lo usa algo más.
    loose = [u for u in users if u not in pairs("client/hatsu/Looks.java", "ALL =")]
    split = draws["pose/CastEnergyLayer"] != draws["pose/FirstPersonCast"] and who not in ("mind", "sky", "finger")
    add(ASK if split and loose else OK, "Dónde está la energía", "con su rama en " + ", ".join(f for f, yes in draws.items() if yes) + ("" if all(draws.values()) else ". En lo demás, la mano principal") if any(draws.values())
        else "en la mano principal, por defecto. Si es en las dos o en otro sitio: client/pose/ CastEnergyLayer y FirstPersonCast, y client/aura/ AuraBody y FirstPersonAura")
    return f"{NAME} ({who}) · {'rápido, golpe en el tick %d' % peak if peak else 'cargado'}", out


# ── Una carta y un sonido ────────────────────────────────────────────────────

@lru_cache(None)
def cards():
    """id → clase. Las de jefe van aparte: salen de su jefe."""
    text, out = java("card/Cards.java"), {}
    for m in re.finditer(r'\butility\("(\w+)"|\bbeast\("(\w+)"|new CardDef\("(\w+)", CardRarity\.\w+, CardCategory\.(\w+)', text):
        out[m[1] or m[2] and "beast_" + m[2] or m[3]] = "utility" if m[1] else "beast" if m[2] else m[4].lower()
    return out


def carta(who):
    if who not in cards():
        return None
    kind, out, test = cards()[who], [], "CardTests.cardsAreComplete"
    has = lambda ok, what, good, bad, guard=test: out.append((OK if ok else NO, what, good if ok else bad, guard))
    has(True, "Entrada", spot(JAVA / "card/Cards.java", f'"{who.removeprefix("beast_") if kind == "beast" and chr(34) + who + chr(34) not in java("card/Cards.java") else who}"'), "", NOBODY)
    has(f'"{who}"' in java("common/registry/ModItems.java"), "Objeto", "en ModItems", f'falta registerUtilityCard("{who}") en common/registry/ModItems.java')
    has((ASSETS / f"textures/item/card_emblem_{who}.png").is_file(), "Emblema", f"card_emblem_{who}.png", f"falta textures/item/card_emblem_{who}.png")
    layers = data(ASSETS / f"models/item/card_{who}.json").get("textures", {})
    has(layers.get("layer1") == f"myhunterxh:item/card_emblem_{who}", "Modelo", f"card_{who}.json, con {layers.get('layer0', '').split('/')[-1]}", f"models/item/card_{who}.json no está o no lleva su emblema", test + ", solo que esté")
    has(layers.get("layer0") == f"myhunterxh:item/card_frame_{kind}", "Marco", f"card_frame_{kind}", f"tendría que ser card_frame_{kind}", NOBODY)
    lost = untold(f"item.myhunterxh.card_{who}", f"card.desc.myhunterxh.{who}")
    has(not lost, "Textos", "nombre y descripción, en los dos idiomas", "faltan " + ", ".join(lost), test + ". El nombre en inglés, " + NOBODY)
    if re.search(rf'(done|timed|buff)\(p, "{who}"', java("card/CardEffects.java") + java("card/Cards.java")) or kind == "beast":
        lost = untold(f"card.effect.myhunterxh.{who}")
        has(not lost, "Texto al usarla", f"card.effect.myhunterxh.{who}", "faltan " + ", ".join(lost), NOBODY)
    sold = f'card("{who}"' in java("shop/ShopCatalog.java")
    out.append((OK, "De dónde sale", "de la tienda y de los sobres" if sold else "de los sobres. Si se vende: shop/ShopCatalog.java", NOBODY))
    return f"{lang('es_es').get('item.myhunterxh.card_' + who, who)} ({who}) · {kind}", out


@lru_cache(None)
def sounds():
    fixed = re.findall(r'register\("([\w.]+)"\)', java("common/registry/ModSounds.java"))
    return fixed + ["hatsu.cast." + t.lower() for t in ("ENHANCER", "TRANSMUTER", "EMITTER", "CONJURER", "MANIPULATOR", "SPECIALIST")]


def sonido(who):
    if who not in sounds():
        return None
    out, test, event = [], "SoundTests.everySoundIsComplete", data(ASSETS / "sounds.json").get(who)
    has = lambda ok, what, good, bad, guard=test: out.append((OK if ok else NO, what, good if ok else bad, guard))
    has(True, "Entrada", spot(JAVA / "common/registry/ModSounds.java", f'"{who}"'), "", NOBODY)
    has(event, "sounds.json", "está", "falta su entrada en sounds.json")
    if event:
        names = [(s if isinstance(s, str) else s["name"]).split(":")[1] for s in event["sounds"]]
        lost = [n for n in names if not (ASSETS / f"sounds/{n}.ogg").is_file()]
        has(not lost, "Archivo", ", ".join(names), f"no está sounds/{', '.join(lost)}.ogg")
        lost = [n for n in names if f'"{n}": (' not in read(ART / "sounds/generar.py")]
        has(not lost, "De dónde sale", "art_templates/sounds/generar.py", f"{', '.join(lost)} no está en SOUNDS, de art_templates/sounds/generar.py", NOBODY)
        lost = untold(event.get("subtitle", f"subtitles.myhunterxh.{who}"))
        has(not lost, "Subtítulo", event.get("subtitle", ""), "faltan " + ", ".join(lost))
    return who, out


def mau(who):
    if who not in maus():
        return None
    it, out, test = maus()[who], [], "MauTests.everyOneHasItsPlace"
    has = lambda ok, what, good, bad, guard=test: out.append((OK if ok else NO, what, good if ok else bad, guard))
    has(True, "Entrada", spot(JAVA / "nen/mau/MauRegistry.java", f'"{who}"'), "", NOBODY)
    kit = JAVA / f"nen/mau/kit/{it['kit']}.java"
    has(f" {it['cast']}(ServerPlayer p, INenCapability cap)" in read(kit), "Lo que hace", spot(kit, f" {it['cast']}(ServerPlayer"), f"no está {it['cast']} en {it['kit']}", "la compilación")
    lost = untold(f"mau.myhunterxh.{who}", f"mau.myhunterxh.{who}.desc")
    has(not lost, "Textos", f"mau.myhunterxh.{who} y .desc", "faltan " + ", ".join(lost))
    has((ASSETS / f"textures/gui/mau/{who}.png").is_file(), "Icono", f"textures/gui/mau/{who}.png", f"no está textures/gui/mau/{who}.png")
    has(re.search(rf"\b{who}\b", read(ART / "maus/iconos.py")), "De dónde sale el icono", "art_templates/maus/iconos.py", "no está en art_templates/maus/iconos.py", NOBODY)
    sheet = data(ART / "hatsus/maus.json")["maus"].get(who)
    has(sheet and sheet["gesto"].upper() == it["gesture"], "Ficha de su dibujo", "art_templates/hatsus/maus.json", "no está en maus.json, o dice otro gesto", NOBODY)
    has(f'"{who}"' in java("gametest/MauTests.java"), "Su prueba", "gametest/MauTests.java", "MauTests no la nombra", NOBODY)
    return f"{lang('es_es').get('mau.myhunterxh.' + who, who)} ({who}) · {it['type']} · {it['role']}", out


# ── Todo junto ───────────────────────────────────────────────────────────────

KINDS = {"hatsu": (hatsu, techniques, "Hatsus"), "shu": (shu, shu_apps, "usos de Shu"), "gesto": (gesto, gestures, "gestos"), "carta": (carta, cards, "cartas"), "sonido": (sonido, sounds, "sonidos"), "mau": (mau, maus, "Maus")}


def lists():
    """Lo que no es de ninguno en concreto: listas que no casan entre sí, restos y plantillas que se han quedado viejas."""
    out, known = [], techniques().keys()
    tree, person = teachers()
    for m in sorted(tree.keys() | person.keys()):
        a, b = tree.get(m), person.get(m)
        if not a or not b or a[:2] != b:
            out.append((NO, f"{m}: HatsuSheets y ModEntities no dicen lo mismo de su tipo o de su rango"))
    for where, ids in {SHEETS: focuses(), "client/hatsu/Looks.java": pairs("client/hatsu/Looks.java", "ALL ="),
                       "gametest/HatsuTests.java": re.findall(r'(?:trial|TRIALS\.put)\("(\w+)"', java("gametest/HatsuTests.java")),
                       "quien lo enseña": [i for v in tree.values() for i in v[2]], "art_templates/hatsus/hatsus.json": data(ART / "hatsus/hatsus.json")["hatsus"]}.items():
        out += [(NO, f"{i} está en {where} y no es ninguna técnica") for i in sorted(set(ids) - known)]
    kinds = {k.lower() for k in re.findall(r"^    ([A-Z_]+)\(", java("shu/ShuCategory.java"), re.M)}
    used = {k.split(".")[-1] for k in lang("es_es") if k.startswith("shu.myhunterxh.category.")}
    out += [(ASK, f"shu.myhunterxh.category.{k}: texto de una categoría que no existe") for k in sorted(used - kinds)]
    for file, source in HOW.values():
        if source not in known or not (HERE / file).is_file():
            out.append((NO, f"la plantilla {file} sale de {source}, que ya no existe"))
        elif techniques()[source]["how"] != {"HatsuInstantaneo.java": "instantáneo", "HatsuMantenido.java": "mantenido"}.get(file, "cargado"):
            out.append((NO, f"la plantilla {file} sale de {source}, que ya no es de esa clase"))
    for f in sorted(HERE.glob("*.java")):
        out += [(NO, f"la plantilla {f.name} usa {i}, que ya no existe") for i in re.findall(r"^import com\.myhunterxh\.([\w.]+);", read(f), re.M) if not (JAVA / (i.replace(".", "/") + ".java")).is_file()]
    return out


def todo():
    print(" · ".join(f"{len(all_())} {name}" for _, all_, name in KINDS.values()))
    found = {NO: [], ASK: []}
    for kind, (look, all_, _) in KINDS.items():
        for who in all_():
            for mark, what, detail, guard in look(who)[1]:
                if mark in found:
                    found[mark].append(f"{kind} {who} · {what}: {detail} · {watch(guard)}")
    for mark, text in lists():
        found[mark].append(text)
    # Lo que se repite (veinte usos de Shu sin prueba) va en una línea.
    for mark, title in ((NO, "Falta"), (ASK, "Por mirar")):
        same = {}
        for line in found[mark]:
            head, _, rest = line.partition(" · ")
            same.setdefault((head.split()[0], rest) if rest else (line, ""), []).append(head)
        print(f"\n{title}: {len(found[mark]) or 'nada'}")
        for (kind, rest), heads in same.items():
            print(f"  {mark} {kind + ' ' + ', '.join(h.split(' ', 1)[1] for h in heads) if rest else heads[0]}" + (f"\n      {rest}" if rest else ""))
    return bool(found[NO])


# ── Uno nuevo ────────────────────────────────────────────────────────────────

def nuevo(a):
    who, kind, rank = a.id, a.tipo, a.rango
    if not re.fullmatch(r"[a-z][a-z0-9_]*", who):
        raise SystemExit("El id va en minúsculas, sin tildes y con guiones bajos: mi_hatsu")
    if who in techniques():
        raise SystemExit(f"{who} ya existe: que-falta.py hatsu {who}")
    file, source = HOW[a.como]
    text, (aura, rest, learn) = read(HERE / file), numbers(rank)
    dest = JAVA / f"hatsu/techniques/{RANKS[rank]}Hatsu.java"
    code = text[text.index("// ✂ desde aquí\n") + len("// ✂ desde aquí\n"):text.index("        // ✂ hasta aquí")]
    head = f'new HatsuTechnique("{who}", NenType.{kind}, MentorRank.{rank}, {statistics.median(aura):g}F, {statistics.median_low(rest) * 20:g}, {statistics.median_low(learn):g}F'
    code = re.sub(r'new HatsuTechnique\("mi_hatsu", NenType\.\w+, MentorRank\.\w+, [\d.]+F, \d+, [\d.]+F', head, code)
    lack = [i for i in re.findall(r"^import .*;", text, re.M) if i not in read(dest)]
    mine = lambda path, rule: next((m[0].strip().replace(f'"{source}"', f'"{who}"') for m in re.finditer(rule.replace("ID", source), java(path), re.M)), None)
    free = [f"{m} ({len(v[2])})" for m, v in teachers()[0].items() if v[2] and v[:2] == (kind, rank)]
    camel = "".join(p.capitalize() for p in who.split("_"))
    print(f"Esto no escribe nada: es para copiarlo. Sale de {source}, y los números son los de en medio de su rango. Guía: docs/AMPLIAR-EL-MOD.md\n")
    print(f"1 · La técnica, en {dest.relative_to(REPO).as_posix()}, dentro de register():\n\n{code}")
    if lack:
        print("    Y arriba, los imports que ese archivo no tiene:\n" + "\n".join("        " + i for i in lack) + "\n")
    sheet = re.sub(r"\.(element|wound)\([^()]*\)|\.(ownElement|alone|undrawn)\(\)", "", sheets()[source]["line"]).replace(f'"{source}"', f'"{who}"') + ".undrawn()"
    steps = [(f"Su ficha, en {SHEETS}, dentro del teaches(…) de quien lo enseña: en su pantalla caben {fits()}. De {kind} {rank}: {', '.join(free) or 'nadie todavía'}.\n      Lleva el gesto y, "
              "si se carga, .clash(bloques), algo menos de lo que alcanza a media carga, o .noClash(). Además: .element(Element.…) si moja, quema, hiela, envenena, sopla, electrocuta o golpea;\n      "
              ".wound(Wound.…) si corta, pincha, golpea o quema; .alone() si no toca a nadie; y .undrawn() hasta que tenga su dibujo", sheet),
             ("El icono, 32×32", f"textures/gui/hatsu/{who}.png, con su def {who}(c) en art_templates/hatsu_icons/generar.py"),
              ("Su prueba, en gametest/HatsuTests.java", mine("gametest/HatsuTests.java", r'^ *trial\("ID".*;$')),
              ("Los textos, en lang/es_es.json y lang/en_us.json", "\n      ".join(f'"hatsu.myhunterxh.{who}{k}": "…",' for k in TEXTS)),
              ("El aspecto, por docs/blockbench/RECETA-HATSUS.md, que se enseña antes. Al aprobarse, en client/hatsu/Looks.java, y se quita .undrawn() de su ficha", f'Map.entry("{who}", new {camel}Fx())'),
              ("Sus fotos, en client/dev/ClientCheck.java", mine("client/dev/ClientCheck.java", r'look\(mc, mend, home, how, "ID".*;$')),
              ("Los papeles", "docs/HATSU_MECHANICS.md, CHANGELOG.md y docs/SEGUIMIENTO.md")]
    for k, (what, line) in enumerate(steps, 2):
        print(f"{k} · {what}:\n      {line}")
    print(f"\nY para saber qué queda: python3 art_templates/plantillas/que-falta.py hatsu {who}")


def main():
    sys.stdout.reconfigure(encoding="utf-8")
    top = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    subs = top.add_subparsers(dest="what", required=True)
    for kind in KINDS:
        subs.add_parser(kind).add_argument("id")
    subs.add_parser("todo")
    new = subs.add_parser("nuevo")
    new.add_argument("clase", choices=["hatsu"])
    new.add_argument("id")
    new.add_argument("--tipo", required=True, type=str.upper, choices=["ENHANCER", "TRANSMUTER", "EMITTER", "CONJURER", "MANIPULATOR", "SPECIALIST"])
    new.add_argument("--rango", default="PRINCIPIANTE", type=str.upper, choices=list(RANKS))
    new.add_argument("--como", default="instantaneo", choices=list(HOW))
    a = top.parse_args()
    if a.what == "todo":
        raise SystemExit(todo())
    if a.what == "nuevo":
        return nuevo(a)
    look, all_, name = KINDS[a.what]
    found = look(a.id)
    if not found:
        near = [k for k in all_() if a.id[:4] in k]
        raise SystemExit(f"No hay ninguno «{a.id}» entre los {len(all_())} {name}. ¿Quizá {', '.join(near) or 'todavía no has puesto su línea'}?")
    title, rows = found
    print(title)
    for mark, what, detail, guard in rows:
        print(f"  {mark} {what}: {detail}" + (f"\n      {watch(guard)}" if mark in (NO, ASK) else ""))
    raise SystemExit(any(r[0] == NO for r in rows))


if __name__ == "__main__":
    main()
