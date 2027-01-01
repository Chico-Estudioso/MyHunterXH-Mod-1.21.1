from piel import LIGHT, aclara, azar, liso, tela, tono, tonos
from ropa import MORENA, bota, brazo, cara, carne, cinturon, pano, torso
from serie import METAL, NEGRO, ORO, pelo

ROJO = tonos("3c0410", "6a0a18", "981420", "c42430", n=7)
VINO = tonos("240610", "3a0c18", "541424", "701e30", n=7)
CANA = tonos("3c3c44", "5c5c66", "84848e", "acacb4", n=7)
ALAS = ["...........", ".o...y...o.", "ooo.yyy.ooo", ".ooooyoooo.", "..oo.y.oo..", ".....y....."]
# El fénix de la espalda: la mitad, que la otra es igual
FENIX = [".........f", "........ff", "f.......fF", "ff.....fff", "fff...ffFf", "ffff.fffff", ".FffffffFf", "fFFffffFff", ".ffFfffFff", "..fFFffFFf", "f..ffFfFff", ".ff.fffFFf", "..fff.ffFf", "...f..ffff", ".....ff.Ff", "....ff.ffF", "....f.ff.f", ".....ff.ff", ".....f..f.", "......f.f.", "......f..f", ".......f.."]


def pinta(s):
    piel = carne(MORENA, 0.55)
    cana = pelo(CANA, 5, 0.55, liso=0.5)
    s.paint("head", lambda p: piel(p) if p.face in ("north", "down") or p.face in ("east", "west") and p.y < 30 else cana(p))
    s.paint("*_patilla pelo_nuca barba *_bigote", cana)
    k = {"k": "1a1210", "w": "f6f2ea", "b": "2c1810", "B": "120806", "a": MORENA[2], "g": CANA[3], "G": CANA[2], "h": CANA[4], "m": "5c2c22", "s": MORENA[1]}
    cara(s, ["kk............kk",
             "kkkkk......kkkkk",
             "..kkkkk..kkkkk..",
             "...wwbB..Bbww...",
             "..awwbB..Bbwwa..",
             "...aaa....aaa...",
             "G......aa......G",
             "gG..gggggggg..Gg",
             "ggGgggggggggggGg".replace("gggggggggg", "gggggggggg"),
             "gggGg.mmmm.gGggg",
             "hggggGggggGggggh",
             "hhgggghhhhgggghh"], k, 5)
    boina = tela(ROJO, 21, 0.5, 0.5, 0.15, 0.05)
    s.paint("boina_*", boina)
    s.paint("boina_banda", liso(NEGRO, 0.5))
    s.paint("insignia", "")
    s.draw("insignia", "north", 0, 1, ALAS, {"o": ORO[3], "y": ORO[5]})
    torso(s, MORENA, 1.1)
    s.paint("*_pectoral", lambda p: aclara(piel(p), -0.16 if p.face == "down" or p.face == "north" and p.j == p.h - 1 else 0.05))
    # La cicatriz: vieja y cerrada, en el pecho izquierdo
    s.draw("left_pectoral", "north", 2, 1, ["..l.l", ".l.l.", "l.ss.", ".lsSl", "..ll.", ".l..l"], {"l": MORENA[6], "s": MORENA[1], "S": "4a2818"})
    w = s.rect("body", "south")[2]
    for flip, x in ((False, w // 2 - 10), (True, w // 2)):
        s.draw("body", "south", x, 1, FENIX, {"f": "c02430", "F": "e84a44"}, flip)
    brazo(s, "*_arm", MORENA, 1.2)
    guante = liso(ROJO, 0.55, 0.15)
    s.paint("*_arm", lambda p: ROJO[2] if p.y < 15 else None)
    s.paint("*_guante *_guante_puno", guante)
    s.paint("*_guante", lambda p: ROJO[1] if p.face == "north" and p.j >= p.h - 3 and p.i % 3 == 2 else None)
    cinturon(s, NEGRO, METAL)
    vino = pano(VINO, 35, 0.5, 0.52, 0.14)
    s.paint("*_leg *_bajo *_bolsillo *_bolsillo_tapa", vino)
    s.paint("*_bolsillo_tapa", lambda p: VINO[5] if p.face not in ("up", "down") and p.j == 0 else METAL[3] if p.face in ("east", "west") and p.w / 2 - 1 <= p.i < p.w / 2 + 1 and p.j == p.h - 1 else None)
    s.paint("*_bolsillo", lambda p: VINO[1] if p.face in ("east", "west") and p.i in (1, p.w - 2) else None)
    bota(s, ROJO, NEGRO, cordon=NEGRO[1])
    # El pantalón, metido por dentro de la bota
    s.paint("*_bajo", lambda p: VINO[1] if p.face not in ("up", "down") and p.j == p.h - 1 else None)


def carita(s):
    s.draw("head", "north", 0, 2, ["kkk..kkk", ".kk..kk.", ".wb..bw.", "G..aa..G", "ggggggg".ljust(8, "g"), "hg.mm.gh"], {"k": "1a1210", "w": "f6f2ea", "b": "2c1810", "a": MORENA[2], "g": CANA[3], "G": CANA[2], "h": CANA[4], "m": "5c2c22"})
