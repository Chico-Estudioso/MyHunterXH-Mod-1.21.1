from kimono import INTERIOR, kimono, kunai, kunais, pecho, sandalia, sobre
from piel import LIGHT, azar, liso, suave, tela, tono, tonos
from serie import pelo

PIEL = tonos("b47850", "d69a70", "efbf94", "fbdab6", "ffe8cc", n=7)
CANAS = tonos("6c5a92", "9684be", "b9a6de", "d6c8f0", "efe8fc")
MALVA = tonos("6b4288", "8c5fac", "aa7ecb", "c49ae0", "dab8f0")
RIBETE = tonos("2a0a3c", "4c1468", "6c2490", n=5)
FAJA = tonos("1e0830", "3a1254", "562078", "743498", n=7)
HOJA = tonos("4a4a18", "7c7428", "b4a44c", n=5)
FLOR = {"l": "e6b8ee", "L": "fbe2f6", "p": "b98af0", "v": "8a4ae0", "V": "6428c0", "o": HOJA[2], "O": HOJA[4], "h": HOJA[3], "r": HOJA[0]}
CLARO = [".lL..", "lLLl.", "LlpLl", ".LLlp", "lpLl.", ".lLp.", ".pl..", "..p.."]
OSCURO = [".pv..", "vpvp.", "pvVpv", ".vpvV", "vVpv.", ".pvV.", ".Vv..", "..V.."]
RAMA = ["......hO...", "....r.oho..", ".hO.rr.o...", "ohorr......", "..rr..hO...", "..r...oh..."]


def carne(p):
    return tono(PIEL, 0.56 + {"up": 0.1, "down": -0.3, "south": -0.05}.get(p.face, 0) + 0.2 * (suave(p.x / 2, p.y / 2.4, p.z / 2, 5) - 0.5))


def skin(s):
    """La de 64 × 64, para quien juegue sin los modelos 3D."""
    canas, ropa = pelo(CANAS, 3, 0.55, liso=0.4), tela(MALVA, 31, 0.55, 0.52, 0.12, 0.05)
    s.paint("head", canas)
    s.paint("head", lambda p: carne(p) if p.face in ("east", "west") and p.z < -1.2 and p.y < 28 or p.face == "down" else None)
    s.draw("head", "north", 0, 0, ["HHhHHhHH", "HhHPPHhH", "HPPPPPPH", "hwwPPwwh", "PkkPPkkP", "PWbppbWP", "paPPPPap", "PPmmmmPP"],
           {"H": CANAS[4], "h": CANAS[2], "P": PIEL[4], "p": PIEL[3], "w": CANAS[6], "k": "2a1810", "W": "f8f4f4", "b": "7a4420", "a": PIEL[2], "m": "a04848"})
    s.paint("hat", lambda p: canas(p) if p.face in ("up", "south") and (p.face == "up" or p.j < 6) or p.face in ("east", "west") and p.j < 4 + (p.z > 0) * 2 else "")
    s.draw("hat", "north", 0, 0, ["HhHHHHhH", "HH....HH", "H......H", "h......h", "h......h"], {"H": CANAS[5], "h": CANAS[3]})
    s.draw("hat", "east", 1, 1, ["hO..", "vLh.", "Lvo.", ".p..", ".v.."], FLOR)
    s.paint("body *_arm *_leg", ropa)
    pecho(s, piel=PIEL[3])
    s.draw("body", "north", 1, 0, ["r....r", ".r..r.", "..rr..", "..r..."], {"r": RIBETE[3]})
    s.paint("body", lambda p: FAJA[(3, 5, 4, 2)[p.j - 4]] if p.face not in ("up", "down") and 4 <= p.j < 8 else MALVA[5] if p.face not in ("up", "down") and p.j == 8 else None)
    s.draw("body", "north", 1, 4, ["a.a.a.", "k.k.k.", "g.g.g.", "g.g.g."], {"a": "cfd4de", "k": FAJA[1], "g": "9aa0ae"})
    s.paint("jacket *_sleeve *_pants", "")
    s.paint("*_arm", lambda p: carne(p) if p.y < 14 else RIBETE[2] if p.y < 15 and p.face not in ("up", "down") else None)
    s.paint("*_sleeve", lambda p: ropa(p) if 14 < p.y < 21 and p.face not in ("up", "down") else RIBETE[3] if 13 < p.y < 14 and p.face not in ("up", "down") else None)
    for arm, face in (("right_sleeve", "north"), ("left_sleeve", "north"), ("right_sleeve", "east"), ("left_sleeve", "west")):
        s.draw(arm, face, 1, 4, ["aa", "kk", "gg", "gg"], {"a": "cfd4de", "k": FAJA[2], "g": "9aa0ae"})
    s.paint("*_leg", lambda p: RIBETE[1] if p.face == "down" else None if p.face == "up" else RIBETE[3] if p.j == 8 else INTERIOR[3] if 8 < p.j < 11 else RIBETE[2] if p.j == 11 else None)
    s.paint("left_leg", lambda p: RIBETE[3] if p.face == "north" and p.i == 0 and p.j < 8 else None)
    for leg, x in (("right_leg", 0), ("left_leg", 1)):
        s.draw(leg, "north", x, 1, ["oh.", "Lv.", "lLp", "pL.", ".v."], FLOR)


def pinta(s):
    s.base("kuin_lila")
    canas = pelo(CANAS, 3, 0.56, liso=0.42)
    s.paint("head", lambda p: carne(p) if p.face == "north" or p.face in ("east", "west") and p.z < -0.6 and p.y < 28.4 or p.face == "down" else canas(p))
    s.paint("pelo_* *_onda *_sien", canas)
    s.paint("mono*", pelo(CANAS, 4, 0.62, liso=0.5))
    s.paint("mono_base", lambda p: CANAS[1])
    s.paint("*_mechon_*", lambda p: CANAS[5 if (p.i + p.j // 2) % 2 else 3])
    s.paint("*_oreja", carne)
    # La cara: las cejas blancas, los ojos que ríen, las manchas de la edad y las arrugas de tanto sonreír
    a, b, c = PIEL[2], PIEL[3], PIEL[1]
    s.draw("head", "north", 0, 3, [
        "................",
        "......aaaa......",
        "....WWW..WWW....",
        "..WWW......WWW..",
        "................",
        "a.kkkk....kkkk.a",
        ".awBdw....wdBwa.",
        "a..aaa....aaa..a",
        "..rrr..ee..rrr..",
        "..rrc..aa..crr..",
        "....cm....mc....",
        "...a.MMMMMM.a...",
        "...a..tttt..a..."],
        {"a": a, "b": b, "W": CANAS[6], "k": "4a2a20", "w": "fffaf4", "B": "9a5426", "d": "3a1c10", "e": PIEL[5], "r": "e8a88a", "m": "a85a48", "M": "8c3a3c", "t": "d98a78", "c": c})
    kimono(s, MALVA, RIBETE, FAJA, CANAS)
    s.paint("body", tela(MALVA, 31, 0.55, 0.52, 0.12, 0.05))
    pecho(s, piel=PIEL[3])
    s.paint("*_leg", lambda p: INTERIOR[3 if p.face == "north" else 2] if p.y < 3.4 else RIBETE[1])
    s.paint("*_arm", lambda p: carne(p) if p.y < 14.6 else MALVA[3])
    s.paint("*_sleeve", lambda p: tela(MALVA, 31, 0.55, 0.52, 0.12, 0.05)(p) if p.y > 18 else "")
    # Glicinas: cuelgan de una rama y bajan por los paños
    sobre(s, "left_frente", 2, 0, RAMA, FLOR)
    sobre(s, "left_frente", 2, 4, CLARO, FLOR)
    sobre(s, "left_frente", 3, 12, OSCURO, FLOR)
    sobre(s, "left_frente", 8, 13, CLARO, FLOR)
    sobre(s, "right_frente", 0, 11, RAMA, FLOR, flip=True)
    sobre(s, "right_frente", 1, 14, OSCURO, FLOR)
    sobre(s, "right_frente", 7, 13, CLARO, FLOR)
    sobre(s, "detras", 2, 4, RAMA, FLOR, "south")
    sobre(s, "detras", 4, 9, CLARO, FLOR, "south")
    sobre(s, "detras", 9, 8, OSCURO, FLOR, "south")
    sobre(s, "detras", 14, 12, CLARO, FLOR, "south", True)
    for lado, face in (("right", "east"), ("left", "west")):
        sobre(s, lado + "_lado", 2, 6, RAMA, FLOR, face)
        sobre(s, lado + "_lado", 3, 11, CLARO, FLOR, face)
        sobre(s, lado + "_lado", 8, 10, OSCURO, FLOR, face)
        s.draw(lado + "_sleeve", "north", 1, 0, ["hO...", "oL.p.", ".LlLp", ".plL.", "..lp.", "..p.."], FLOR, lado == "left")
        s.draw(lado + "_manga", "north", 3, 2, OSCURO, FLOR, lado == "left")
        s.draw(lado + "_manga", "south", 3, 2, CLARO, FLOR, lado == "left")
    s.paint("hoja_*", lambda p: "" if p.face in ("east", "west") and p.i in (0, p.w - 1) and p.j in (0, p.h - 1) else HOJA[4 if p.j == 1 else 3 if p.j == 0 else 2 if p.j == 2 else 1])
    # Racimo: pétalos de dos píxeles al tresbolillo, de rosa claro a violeta
    s.paint("glicina_*", lambda p: FLOR[{"1": "Ll", "2": "lp", "3": "vV"}[p.name[-1]][(p.i // 2 + p.j // 2) % 2]] if (p.i + p.j) % 5 else FLOR["p" if p.name[-1] != "3" else "v"])
    kunais(s, "k_faja* *_k_manga* k_falda_*")
    kunai(s, "k_mano")
    sandalia(s, RIBETE, RIBETE)
