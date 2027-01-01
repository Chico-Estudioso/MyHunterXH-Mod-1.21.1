from piel import LIGHT, azar, liso, mezcla, suave, tela, tono, tonos
from ropa import MORENA, bota, brazo, cara, carne, cinturon, rota
from serie import METAL, pelo

RIZO = tonos("2c170c", "4a2918", "6a3e24", "8c5836", n=7)
CUERO = tonos("3a2212", "5e3a20", "82552f", "a87344", n=7)
VAQUERO = tonos("17253e", "263c60", "385682", "5276a6", n=7)
BARRO = tonos("7a4a20", "a66a30", "c98a48", n=4)
SUELA = tonos("2a180c", "4a2c18", "6a4226", n=5)
HILO = "e0bc84"


def sucio(f, cuanto=0.3, seed=3):
    """Tierra seca pegada en pegotes, sobre lo que ya haya pintado."""
    def g(p):
        v = suave(p.x / 1.5, p.y / 1.5, p.z / 1.5, seed)
        return BARRO[1 + int(azar(seed, p.name, p.face, p.i, p.j) * 3)] if v > 1 - cuanto else f(p) if f else None
    return g


def parche(s, name, face, x, y, w, h, color):
    """Un remiendo cosido con puntadas claras."""
    rows = ["".join("#" for _ in range(w)) for _ in range(h)]
    s.draw(name, face, x, y, rows, {"#": color})
    for i in range(-1, w + 1, 2):
        for j in (-1, h):
            s.draw(name, face, x + i, y + j, ["#"], {"#": HILO})
    for j in range(1, h, 2):
        for i in (-1, w):
            s.draw(name, face, x + i, y + j, ["#"], {"#": HILO})


def pinta(s):
    piel = carne(MORENA)
    s.paint("head", lambda p: piel(p) if p.face in ("north", "down") or p.face in ("east", "west") and p.z < 0 and p.y < 28.6 else RIZO[2])
    s.paint("*rizo_* pelo_* *_pelo_*", pelo(RIZO, 5, 0.52, liso=0.7))
    s.paint("rizo_1 rizo_2 left_rizo_1 right_rizo_3 left_rizo_5 rizo_6", sucio(None, 0.42, 8))
    s.paint("*_oreja", piel)
    k = {"k": "1c0f08", "w": "f4efe6", "b": "3c1f10", "B": "140a06", "a": MORENA[2], "c": MORENA[3], "m": "6a3222", "t": BARRO[1], "T": BARRO[2]}
    cara(s, ["................",
             "................",
             ".kkk........kkk.",
             ".tkkkk....kkkk..",
             "...aakk..kkaa...",
             "..wwbBa..aBbww..",
             "..awbBa..aBbwa..",
             "..tt...cc.......",
             ".ttT...aa..tt...",
             "..T.........Tt..",
             "......mmmm......",
             "...T.........T..",
             ".T.t..a..a..t..."], k)
    camisa = tela(VAQUERO, 31, 0.4, 0.5)
    s.paint("body", camisa)
    s.paint("body", lambda p: piel(p) if p.face == "north" and p.y > 24 - 3.4 + abs(p.x) * 1.1 else None)
    # El chaleco: abierto por delante, a jirones por abajo
    cuero = tela(CUERO, 33, 0.35, 0.55, 0.15, 0.06)
    s.paint("jacket", lambda p: cuero(p) if p.face in ("south", "east", "west", "up") or abs(p.x) > 1.4 + 1.1 * azar(3, p.j // 3, p.left) and p.face == "north" else "")
    s.paint("jacket", lambda p: CUERO[1] if p.c and p.face == "north" and abs(p.x) < 2.1 else None)
    rota(s, "jacket", 4, 5)
    s.paint("jacket", lambda p: "" if p.face == "up" and abs(p.x) < 2.5 else None)
    s.draw("jacket", "north", 2, 4, ["#.#.#", "#####", "#.#.#"], {"#": HILO})
    parche(s, "jacket", "north", 1, 12, 4, 5, VAQUERO[3])
    parche(s, "jacket", "south", 9, 6, 4, 4, CUERO[5])
    s.paint("*_faldon", cuero)
    rota(s, "*_faldon", 4, 6)
    brazo(s, "*_arm", MORENA)
    s.paint("*_arm", lambda p: VAQUERO[2] if p.y > 20 else None)
    s.paint("*_manga", tela(VAQUERO, 35, 0.4, 0.55))
    s.paint("*_manga", lambda p: "" if p.face == "down" else None)
    rota(s, "*_manga", 5, 7)
    s.paint("*_venda", lambda p: CUERO[1 + (p.j + p.i // 3) % 3] if p.face not in ("up", "down") else CUERO[1])
    s.paint("*_tira_*", liso(CUERO, 0.5))
    cinturon(s, CUERO, METAL)
    s.paint("bolsa", liso(CUERO, 0.5, 0.15))
    s.paint("bolsa_tapa", liso(CUERO, 0.68, 0.15))
    s.draw("bolsa_tapa", "north", 2, 2, ["##", "##"], {"#": METAL[3]})
    vaq = tela(VAQUERO, 37, 0.4, 0.52)
    s.paint("*_leg *_bajo", vaq)
    s.paint("*_bajo", lambda p: "" if p.face in ("up", "down") else None)
    rota(s, "*_bajo", 4, 9)
    s.draw("right_leg", "north", 2, 9, [".##.#", "#aaaa", "#aAa#", ".aaaa", "#.a#."], {"#": VAQUERO[6], "a": MORENA[4], "A": MORENA[3]})
    parche(s, "left_leg", "north", 2, 5, 4, 5, CUERO[4])
    s.paint("*_leg *_bajo *_faldon body", lambda p: sucio(None, 0.16, 12)(p) if p.c else None)
    bota(s, CUERO, SUELA, cordon=HILO, vuelta=CUERO)
    s.paint("*_empeine *_cana *_suela", sucio(None, 0.26, 14))
    s.paint("pala_mango pala_asa_*", liso(tonos("5a3216", "8a5226", "b87838", n=5), 0.6, 0.25))
    s.paint("pala_cuello pala_hoja pala_punta", liso(METAL, 0.5, 0.16))
    s.paint("pala_hoja pala_punta", sucio(None, 0.4, 15))
    s.paint("pala_hoja", lambda p: METAL[1] if p.face in ("north", "south") and p.i in (p.w // 2 - 1, p.w // 2) and p.j < 5 else None)
    s.paint("pala_punta", lambda p: "" if p.face in ("north", "south") and min(p.i, p.w - 1 - p.i) < p.j - 1 else None)


def carita(s):
    s.draw("head", "north", 0, 2, ["kk....kk", ".kk..kk.", ".wb..bw.", "tt.aa...", "t.....t.", "...mm...."], {"k": "1c0f08", "w": "f4efe6", "b": "24130a", "a": MORENA[3], "m": "6a3222", "t": BARRO[1]})
