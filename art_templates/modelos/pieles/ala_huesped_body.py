from piel import LIGHT, azar, liso, luz, mezcla, tela, tono, tonos
from ropa import CLARA, cara, carne, pano
from serie import BLANCO, NEGRO, pelo, zapatilla

CASTANO = tonos("2c1810", "4a2a1c", "6c4230", "946048", n=7)
CANA = tonos("6c6c74", "94949c", "bcbcc4", "e0e0e6", n=7)
MORADO = tonos("280834", "451056", "661a7c", "8a34a4", n=7)
VAQUERO = tonos("14182a", "242a42", "38405c", "545e7e", n=7)
ACERO = tonos("1e1c2a", "3a3848", "5c5a6c", "8a88a0", "b8b6cc", n=7)
LILA = tonos("8c5cd0", "b48cf0", "dcc4ff", n=5)
# El dibujo de la sudadera: un robotillo que saluda
ROBOT = [".....rr.....",
         "..cccccccc..",
         ".ccwkccwkcc.",
         "rcckkcckkccr",
         ".cccccccccc.",
         "..ccmmmmcc..",
         "r..........r",
         ".rrccrrccrr.",
         "...cccccc...",
         "...rr..rr..."]


def pinta(s):
    piel = carne(CLARA, 0.54)
    s.paint("head", lambda p: piel(p) if p.face in ("north", "down") or p.face in ("east", "west") and p.z < 0.5 and p.y < 29 else CASTANO[2])
    s.paint("*_oreja", piel)
    rizo, cana = pelo(CASTANO, 5, 0.55, liso=0.3), pelo(CANA, 6, 0.55, liso=0.3)
    s.paint("pelo_* *_pelo_* rizo_* *_rizo_*", rizo)
    # Una sien ya blanca y la otra, a medias
    s.paint("left_pelo_sien left_rizo_3", lambda p: cana(p) if azar(12, p.name, p.face, p.i, p.j // 3) > 0.5 else None)
    s.paint("right_pelo_sien", lambda p: cana(p) if azar(13, p.face, p.i // 2) > 0.72 else None)
    barba = lambda p: (cana if azar(8, p.face, p.i // 2, p.j) > 0.72 else rizo)(p)
    s.paint("*_barba barba", barba)
    k = {"k": CASTANO[1], "w": "ffffff", "b": "6a3818", "B": "2c140a", "a": CLARA[2], "h": CASTANO[3], "g": CANA[3], "m": "7c2420", "t": "ffffff", "r": "e0706c", "c": "d88c6c"}
    cara(s, ["..kkkk....kkkk..",
             ".kkk........kkk.",
             "..wbBw....wBbw..",
             "..wbBw....wBbw..",
             "..c............c",
             "h......aa......h",
             "hh..hhhhhhhh..hh",
             "hghhhttttttthhgh",
             "hhhh.mrrrrm.hhhh",
             "hghhhhmmmmhhhhgh",
             "hhhghhhhhhhhghhh"], k, 5)
    lana = tela(MORADO, 31, 0.5, 0.55, 0.15, 0.05)
    s.paint("body right_arm sudadera capucha_* right_manga", lana)
    s.paint("elastico right_puno", lambda p: MORADO[2 if p.i % 2 else 4] if p.face not in ("up", "down") else MORADO[3])
    s.paint("bolsillo", lambda p: MORADO[1] if p.face == "north" and (p.j == 0 or min(p.i, p.w - 1 - p.i) == 0 and p.j > 1) else "" if p.face == "north" and p.j < 2 and min(p.i, p.w - 1 - p.i) < 2 - p.j else lana(p))
    s.paint("capucha_cuello", lambda p: MORADO[1] if p.face == "up" or p.face not in ("down",) and p.j == p.h - 1 else None)
    s.draw("sudadera", "north", 2, 6, ROBOT, {"c": "f4ead0", "r": "e0484c", "k": "2a1630", "w": "ffffff", "m": "a83038"})
    s.paint("*_cordon", lambda p: BLANCO[3] if p.j >= p.h - 2 else LILA[3])
    s.paint("right_arm", lambda p: piel(p) if p.y < 14 else None)
    # El cañón: chapa, tornillos y la luz que se escapa por las rendijas
    chapa = lambda p: tono(ACERO, 0.42 + LIGHT[p.face] + 0.14 * (azar(9, p.name, p.face, p.i // 3, p.j // 3) - 0.5) + (0.16 if p.j == 0 else -0.16 if p.j == p.h - 1 else 0) * (p.face not in ("up", "down")))
    s.paint("left_arm canon_*", chapa)
    viva, clara = luz("a838ff"), luz("e8b0ff")
    s.paint("canon_disco", lambda p: (clara if 1 < p.i < 4 and 1 < p.j < 4 else viva if 0 < p.i < 5 and 0 < p.j < 5 else ACERO[1]) if p.face == "north" else ACERO[1])
    s.paint("canon_codo", lambda p: ACERO[1 if p.j % 2 else 3] if p.face not in ("up", "down") else None)
    s.paint("canon_aro", lambda p: clara if azar(4, p.face, p.i) > 0.6 else viva)
    s.paint("canon_tubo_x canon_tubo_z", lambda p: (viva if p.i % 6 in (1, 2) and 2 < p.j < 8 else None) if p.w == 10 and p.face not in ("up", "down") else None)
    boca = lambda p: (lambda d: ACERO[2] if d > 3 else viva if d > 2.3 else "3c0c6c" if d > 1.7 else clara if d > 0.9 else luz("ffffff"))(max(abs(p.x + 6), abs(p.z)))
    s.paint("canon_boca canon_boca_x canon_boca_z", boca, "down")
    vaquero = pano(VAQUERO, 35, 0.5, 0.5, 0.14)
    s.paint("*_leg", vaquero)
    s.paint("*_vuelta", lambda p: mezcla(vaquero(p), "c0c8e0", 0.45))
    zapatilla(s, MORADO, raya="f4f0ff")


def carita(s):
    s.draw("head", "north", 0, 3, ["kk....kk", "wb....bw", "h..aa..h", "hhttttgh", "hhhmmhhh"], {"k": CASTANO[1], "w": "ffffff", "b": "4a2814", "h": CASTANO[3], "g": CANA[3], "a": CLARA[2], "t": "ffffff", "m": "7c2420"})
    # De frente, la puntera blanca, que plana no asoma
    s.paint("*_leg *_pants", lambda p: "f0f0f6" if p.face == "north" and p.j >= p.h - 2 else None)
