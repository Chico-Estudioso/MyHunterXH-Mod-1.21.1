from piel import LIGHT, azar, liso, tela, tono, tonos
from ropa import CLARA, bota, cara, carne, pano, torso
from serie import BLANCO, NEGRO, ORO, pelo

NOCHE = tonos("08080e", "12121c", "1e1e2c", "30304a", n=7)
PELO = tonos("08080e", "14141c", "242432", "3a3a4e", n=7)
PIEL_ = tonos("9c948c", "ccc4ba", "ece6dc", "ffffff", n=7)
MORADO = tonos("3c1470", "6424ac", "8840d8", n=5)
CRUZ = [".y.", "yyy", ".y.", ".o."]


def pinta(s):
    piel = carne(CLARA, 0.62)
    s.paint("head", lambda p: piel(p) if p.face in ("north", "down") or p.face in ("east", "west") and p.z < -0.5 and p.y < 29 else PELO[2])
    negro = pelo(PELO, 5, 0.5, liso=0.5)
    # Mechas blancas, peinadas hacia atrás: por columnas, que siguen de una pieza a otra
    s.paint("pelo_* *_pelo_* mechon_* *_mechon_*", lambda p: PIEL_[5 if p.j % 4 else 4] if (p.face in ("up", "down", "south") and int(abs(p.x) * 2) % 5 in (2, 3) or p.face in ("east", "west") and p.j % 6 in (2, 3) and "sien" not in p.name and "atras" not in p.name) else negro(p))
    s.paint("*_oreja", piel)
    s.paint("*_pendiente", liso(tonos("0c2c8c", "2050d8", "6ca0ff", n=6), 0.6))
    s.paint("*_pendiente", lambda p: "d8e8ff" if p.face == "north" and p.i == 1 and p.j == 1 else None)
    k = {"k": "14141c", "w": "f8f8fc", "b": "3a3a4a", "B": "101018", "a": CLARA[3], "t": "ffffff", "m": "7a3c34", "n": "14141c", "l": "24242e"}
    cara(s, ["................",
             "......nnnn......",
             ".....n.nn.n.....",
             ".....nnnnnn.....",
             ".....n.nn.n.....",
             "......nnnn......",
             "................",
             ".kkkkk....kkkkk.",
             "..lll......lll..",
             "..wbBw....wBbw..",
             "..wbBw....wBbw..",
             ".......aa.......",
             "....m......m....",
             ".....mttttm.....",
             "......mmmm......"], k, 1)
    torso(s, CLARA, 0.9)
    abrigo = pano(NOCHE, 31, 0.5, 0.5, 0.1)
    s.paint("body", lambda p: None if p.face == "north" and abs(p.x) < 2.6 and p.y > 13.6 else abrigo(p))
    s.paint("*_arm *_abrigo", abrigo)
    s.paint("*_abrigo", lambda p: PIEL_[5] if p.face == "north" and (p.i == 0 if p.left else p.i == p.w - 1) else None)
    for n in ("right_abrigo", "left_abrigo"):
        for y in (2, 11):
            s.draw(n, "north", 1 if n[0] == "l" else 0, y, CRUZ, {"y": ORO[4], "o": ORO[2]})
    largo = tela(NOCHE, 33, 0.6, 0.5, 0.1, 0.0)
    s.paint("*_frente_* *_lado_* detras_*", largo)
    s.paint("*_frente_*", lambda p: PIEL_[5] if p.face == "north" and (p.i == 0 if p.left else p.i == p.w - 1) else None)
    s.paint("*_frente_3 *_lado_3 detras_3", lambda p: PIEL_[5 if p.i % 2 else 4] if p.face not in ("up", "down") and p.j == p.h - 1 else None)
    for n in ("right_frente_1", "left_frente_1", "right_frente_2", "left_frente_2"):
        w = s.rect(n, "north")[2]
        s.draw(n, "north", w - 5 if n[0] == "r" else 2, 2, CRUZ, {"y": ORO[4], "o": ORO[2]})
    s.paint("piel_cuello_* *_piel_*", lambda p: tono(PIEL_, 0.62 + LIGHT[p.face] + 0.5 * (azar(9, p.name, p.face, p.i, p.j // 2) - 0.5)))
    s.paint("*_palma *_dedo_* *_pulgar", piel)
    s.paint("*_arm", lambda p: CLARA[4] if p.y < 13.4 else None)
    # Las yemas: el pulgar, el corazón y el meñique, moradas
    s.paint("*_pulgar *_dedo_2 *_dedo_4", lambda p: MORADO[2 + (p.face == "up")] if p.face == "down" or p.face != "up" and p.j >= p.h - 4 else None)
    s.paint("cinturon", liso(NOCHE, 0.3))
    s.paint("*_leg", pano(NOCHE, 35, 0.5, 0.4, 0.12))
    bota(s, NOCHE, NEGRO, cordon=None, vuelta=NOCHE)
    s.paint("*_cana", lambda p: NOCHE[5] if p.face not in ("up", "down") and p.j % 4 == 0 else None)


def carita(s):
    s.draw("head", "north", 0, 1, ["........", "...nn...", "........", ".kk..kk.", ".wb..bw.", "...aa...", "..mttm.."], {"n": "14141c", "k": "14141c", "w": "f8f8fc", "b": "24242e", "a": CLARA[3], "t": "ffffff", "m": "7a3c34"})
