import dalia_body
from piel import LIGHT, aclara, azar, liso, suave, tono
from ropa import CLARA, cara, carne
from dalia_body import LILA, LUNA, NOCHE


def pinta(s):
    s.como("dalia_body")
    piel = carne(CLARA, 0.66)
    s.paint("head", lambda p: piel(p) if p.face == "north" or p.face in ("east", "west") and p.z < 0.5 and p.y < 29 else None)
    s.paint("*_oreja", piel)
    s.paint("*_raya", dalia_body.pelo(NOCHE, 5, 0.52, liso=0.5))

    def gasa(p):
        u = (p.x + p.z) * 0.9 + p.y * 0.35
        v = 0.5 + 0.42 * (suave(u, p.y / 9, 0, 27) - 0.5) + 0.08 * (1 if int(u * 1.3) % 2 else -1) + LIGHT[p.face] * 0.8
        return LILA[6] if azar(11, p.name, p.face, p.i, p.j) > 0.985 else tono(LILA, v)
    s.paint("cadera *_frente_* *_lado_* detras_*", gasa)
    for n in ("*_frente_3", "*_lado_3", "detras_3"):
        s.paint(n, lambda p: "" if p.h - 1 - p.j < (0, 0, 1, 2, 2, 1)[p.i // 2 % 6] and p.face not in ("up", "down") else LILA[6] if p.h - 1 - p.j < (0, 0, 1, 2, 2, 1)[p.i // 2 % 6] + 1 and p.face not in ("up", "down") else None)
    # A punto de reírse: los ojos, medio cerrados por abajo, y la boca, torcida
    k = {"l": "1c1440", "w": "f8f8ff", "v": "8a5cf0", "V": "4a24a8", "c": "c8b0ff", "a": CLARA[3], "r": "f0a088", "m": "b05c60", "t": "ffffff", "b": NOCHE[3]}
    cara(s, [".bbbb......bbbb.",
             "................",
             "..llll....llll..",
             ".lwcvV....Vvcwl.",
             "..wvVV....VVvw..",
             "..rrrr....rrrr..",
             ".rrr...aa...rrr.",
             "............m...",
             "....m......mm...",
             "....mttttttm....",
             ".....mmmmmm....."], k, 4)
    guante = liso(NOCHE, 0.62, 0.15)
    s.paint("left_guante", guante)
    s.paint("left_guante_vuelta", liso(LUNA, 0.6))
    s.paint("left_arm", lambda p: guante(p) if p.y < 16 else None)


def carita(s):
    s.draw("head", "north", 0, 2, ["bb....bb", "ll....ll", "wv....vw", "rr..a.rr", "..m..mm.", "..mttm.."], {"b": NOCHE[3], "l": "1c1440", "w": "f8f8ff", "v": "8a5cf0", "a": CLARA[3], "r": "f0a088", "m": "b05c60", "t": "ffffff"})
