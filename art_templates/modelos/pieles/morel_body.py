from piel import azar, liso, luz, tela, tonos
from serie import NEGRO, ORO, pelo, ribete

PIEL = tonos("7a4f22", "b17d3e", "d8a662", "f0c88c", n=6)
CANAS = tonos("7e7e88", "a8a8b0", "cfcfd6", "f2f2f6")
ABRIGO = tonos("2c2c30", "47474c", "636369", "86868e")
ROJO = tonos("5a0f14", "8f2020", "c03a34", n=5)
MADERA = tonos("2c160a", "56301a", "84502c", "b87c48", n=7)
BOTA = tonos("1c1208", "3a2812", "5e4420", n=5)


def pinta(s):
    s.base("morel")
    s.paint("*pelo_*", pelo(CANAS, 43, 0.55, 0.15, 0.5))
    s.paint("*_lente *_patilla", liso(NEGRO, 0.25))
    s.paint("*_lente", lambda p: "8fa8d0" if (p.i, p.j) in ((0, 0), (1, 0), (0, 1)) else None, "north")
    s.paint("menton", liso(PIEL, 0.55))
    s.paint("cuello", liso(ABRIGO, 0.72))
    s.paint("cuello", lambda p: ROJO[2] if p.face == "north" and 2 < p.i < 5 else None)
    s.paint("corbata_*", tela(ROJO, 15, 0.3, 0.55))
    s.paint("*_faldilla", ribete(tela(ABRIGO, 42, 0.8, 0.45), ABRIGO[1]))
    s.paint("*_remango", liso(ABRIGO, 0.7))
    s.paint("*_bota", liso(BOTA, 0.6))
    veta = lambda p: MADERA[max(0, min(6, int(3.4 + 2.6 * (azar("veta", p.i, p.j // 5) - 0.5) + (1 if p.face == "north" else -1 if p.face in ("down", "west") else 0))))]
    s.paint("pipa_cana pipa_codo pipa_cazo pipa_borde", veta)
    s.paint("pipa_boquilla", liso(NEGRO, 0.5))
    s.paint("pipa_anillo pipa_anillo_2", liso(ORO, 0.55))
    s.paint("pipa_borde", lambda p: None if p.face != "up" or min(p.i, p.j, p.w - 1 - p.i, p.h - 1 - p.j) < 1 else luz("ffb040") if azar("brasa", p.i, p.j) > 0.6 else luz("e0501c") if azar("brasa", p.i, p.j) > 0.3 else "3a1408")
