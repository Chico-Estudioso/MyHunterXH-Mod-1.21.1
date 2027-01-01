from piel import LIGHT, azar, luz, mezcla, suave, tela, tono, tonos
from ropa import CLARA, brazo, cara, carne
from serie import pelo

NOCHE = tonos("14123c", "231f5c", "3a3484", "5850ac", n=7)
LILA = tonos("6c6aa4", "9a9ace", "c6c8ec", "eceefe", n=7)
CUERNO = tonos("1a0c40", "341a74", "5630b0", "8c60ec", n=7)
LUNA = tonos("c8b48c", "f0dca8", "fff2cc", "fffdf0", n=7)


def pinta(s):
    piel = carne(CLARA, 0.66)
    s.paint("head", lambda p: piel(p) if p.face in ("north", "down") or p.face in ("east", "west") and p.z < -1 and p.y < 29 else NOCHE[2])
    melena = pelo(NOCHE, 5, 0.52, liso=0.5)
    # De la mitad para abajo, el pelo se aclara hasta el lila del vestido
    s.paint("pelo_* *_pelo_* raya_* *_mechon_* melena_* mecha_*", lambda p: mezcla(melena(p), LILA[3 + p.i % 2], max(0, min(0.85, (19 - p.y) / 9))) if p.name.split("_")[0] in ("melena", "mecha") or "mechon" in p.name else melena(p))
    s.paint("mecha_3 melena_4", lambda p: "" if p.face in ("north", "south") and p.h - 1 - p.j < int(4 * azar(3, p.name, p.i // 2)) else None)
    s.paint("cuerno_*", lambda p: tono(CUERNO, 0.5 + LIGHT[p.face] + (-0.28 if (p.j + p.i // 2) % 3 == 0 and p.face not in ("up", "down") else 0.1)))
    s.paint("halo_*", luz("ffe8a0"))
    s.paint("halo_1", luz("fffbe0"))
    k = {"l": "1c1440", "w": "f8f8ff", "v": "8a5cf0", "V": "4a24a8", "c": "c8b0ff", "a": CLARA[3], "r": "f0a890", "m": "b05c60", "b": NOCHE[2]}
    cara(s, ["...bbb....bbb...",
             "................",
             ".lllll....lllll.",
             "l.wcvV....Vvcw.l",
             "..wvvV....Vvvw..",
             "..wvVV....VVvw..",
             "..rr........rr..",
             ".rrr...aa...rrr.",
             "................",
             ".....m....m.....",
             "......mmmm......"], k, 4)
    brazo(s, "*_arm", CLARA)
    s.paint("body", lambda p: piel(p) if p.y > 20.5 else LILA[3])

    def paño(p):
        """Gasa: pliegues largos en diagonal, con estrellitas."""
        u = (p.x + p.z) * 0.9 + p.y * 0.35
        v = 0.5 + 0.42 * (suave(u, p.y / 9, 0, 27) - 0.5) + 0.16 * (1 if int(u * 1.3) % 2 else -1) * 0.5 + LIGHT[p.face] * 0.8
        return LILA[6] if azar(11, p.name, p.face, p.i, p.j) > 0.985 else tono(LILA, v)
    s.paint("vestido escote *_caida *_muslo regazo caida_* *_vuelo_* cola_*", paño)
    s.paint("escote *_caida", lambda p: LILA[6] if p.j == 0 and p.face not in ("up", "down") else LILA[1] if p.face not in ("up", "down") and p.j == p.h - 1 else None)
    for n in ("caida_2", "right_vuelo_3", "left_vuelo_3", "cola_4"):
        s.paint(n, lambda p: "" if p.h - 1 - p.j < (0, 0, 1, 2, 2, 1)[p.i // 2 % 6] and p.face not in ("up", "down") else LILA[6] if p.h - 1 - p.j < (0, 0, 1, 2, 2, 1)[p.i // 2 % 6] + 1 and p.face not in ("up", "down") else None)
    s.paint("broche", "")
    s.draw("broche", "north", 0, 0, [".ww---", "www---", "ww----", "ww---w", "wwwwww", "-wwww-"], {"-": "", "w": luz("fff4c8")})
    # La luna: piezas claras con cráteres, y toda con luz propia
    s.paint("luna_*", lambda p: luz(LUNA[5 if p.face == "up" else 4] if suave(p.x / 1.7, p.y / 1.7, p.z / 1.7, 91) < 0.62 else LUNA[2]) if azar(5, p.name, p.face, p.i // 2, p.j // 2) > 0.3 else luz(LUNA[3]))
    brazo(s, "*_leg", CLARA, 0.8)
    s.paint("*_pie", piel)
    s.paint("*_pie", lambda p: CLARA[2] if p.face == "north" and p.i % 2 == 1 and p.j > 1 else None)


def carita(s):
    s.draw("head", "north", 0, 2, ["hh....hh", "ll....ll", "wv....vw", "wV....Vw", "r..aa..r", "...mm..."], {"h": NOCHE[2], "l": "1c1440", "w": "f8f8ff", "v": "8a5cf0", "V": "4a24a8", "a": CLARA[3], "r": "f0a890", "m": "b05c60"})
    # De pie, el vestido le llega a media pierna por los cuatro lados
    s.paint("*_pants", "")
    s.paint("*_leg", lambda p: (LILA[5] if (p.i + p.j // 3) % 3 == 0 else LILA[3] if (p.i + p.j // 3) % 3 == 1 else LILA[4]) if p.face != "down" and p.j < 8 - (p.i % 2) else None)
