#!/usr/bin/env python3
"""La maestría y el Coliseo, en cuentas: abrir y parar guardias con la escala de nen/system/Weight (BALANCE.md §46 y §48). Sin abrir el juego y en segundos.

    python3 art_templates/balance/maestria.py                 todas las tablas
    python3 art_templates/balance/maestria.py golpes          cuántos golpes aguanta cada cual, entre personas
    python3 art_templates/balance/maestria.py duelos          quién gana de cada cien, según cuántas pare
    python3 art_templates/balance/maestria.py coliseo         lo que dura y lo que cuesta cada piso, hoy y como estaba
    python3 art_templates/balance/maestria.py instructores    lo mismo con cada instructor: en un duelo y enfadado

Los números salen de NenConfig y ModEntities, y las fórmulas de un golpe son las de curva.py. Lo que aquí es un supuesto está junto, debajo.
Nadie esquiva ni se aparta: son cuentas para comparar, no lo que se tarda jugando. Eso lo dicen las líneas MAESTRIA y COLISEO de la CI.
"""
import functools, math, random, re, sys

import curva
from curva import c, CAST, FISTS, SPARE

# ── Lo que es un supuesto ─────────────────────────────────────────────────────
TIMES = 300         # combates por casilla
AFTER = 6           # ticks que se deja de pegar al parar: lo que se tarda en volver a Ten
LANDS = 0.9         # parte de los golpes de un rival del Coliseo que llegan: en la pista no hay dónde irse
LANDS_LOW = 0.45    # y de los que no saben pelear: la espada los empujaba (líneas COLISEO: 3 de cada 7)
WALK = 40           # ticks hasta el primer golpe
KO_WINDS, SETTLES = 24, 14  # lo que tarda en dar un Ko y en recogerse: foe/Smash

TIERS = ("Principiante", "Avanzado", "Experto", "Elite")


def ken(level): return c("kenResist" + TIERS[curva.tier(level) - 1])
def ko(level): return c("koTier" + TIERS[curva.tier(level) - 1])
def ko_cost(level): return c("koCost" + TIERS[curva.tier(level) - 1])


class Rules:
    """{third}: entre personas la Resistencia cuenta un tercio. {half}: cargar un Hatsu suma la mitad. {guards}: se para, se abre y se parte."""
    def __init__(self, third=False, half=False, guards=False): self.third, self.half, self.guards = third, half, guards


TODAY, NEW = Rules(), Rules(True, True, True)
GUARD = {"TEN": 0.0, "REN": 0.0, "RYU": 0.5, "KEN": 1.0}


def strike(stance): return {"TEN": c("tenOffenseMultiplier"), "REN": c("renStrikeMultiplier"), "RYU": c("ryuStrikeMultiplier"), "KEN": 0}[stance]


# ── Entre personas ────────────────────────────────────────────────────────────

class One(curva.Player):
    """Alguien con su equipo, sus Hatsus y el puño. {trained}: su Resistencia, si no es la de su nivel."""
    def defends(self, stance, rules):
        g, res = GUARD[stance], min(85, self.level) / 100
        if rules.third: res = 0.5 + (res - 0.5) * c("guardPvpResistance")
        floor = c("attrEnduranceFloor") + (c("attrEnduranceFloorKen") - c("attrEnduranceFloor")) * g
        t = curva.ten(self.level)
        return (t + (ken(self.level) - t) * g) * (floor + (1 - floor) * res)

    def worn(self, d):
        d *= 1 - min(20, max(self.armor / 5, self.armor - d / (2 + self.tough / 4))) / 25
        return d * (1 - min(20, self.prot) / 25)


def blow(a, b, kind, rules, mine="TEN", yours="TEN", power=0.0, a_open=False, b_open=False, bare=False, share=1.0):
    """Lo que quita un golpe de {a} a {b}. {kind}: fist, hatsu o ko. {bare}: b lleva el Ko cargado."""
    force = 0 if a_open else strike(mine)
    if b_open and GUARD[yours] > 0: yours = "TEN"
    w = curva.Foe("", 1, 1, b.level)
    w.awake, w.nen = True, "ENHANCER"
    m = curva.mastery(w)
    if kind == "hatsu": d = power
    else:
        fist = a.bare * (1 + ((c("weightFist") if force else c("weightArm")) - 1) * m)
        d = (max(ko(a.level), fist) if kind == "ko" else fist) * a.melee
    if force: d *= force
    if force or kind == "ko":
        t, k = c("combatDamageTen"), c("combatDamageKen")
        d *= (c("combatDamageNoNen") if bare else t + (k - t) * GUARD[yours]) * curva.scale(a.level)
    if not bare: d *= 1 - b.defends(yours, rules)
    if b_open: d *= 1 + c("guardOpenGrade") * c("fusionExposed")
    return b.worn(d * share)


def ball(level, rules):
    """Una Bola de Nen a tope."""
    plain = next(h for h in curva.techniques() if h[0] == "nen_ball")
    more = c("hatsuChargeDamageMult") * (c("guardPvpCharge") if rules.half else 1)
    return plain[3] * plain[5] * curva.aura_scale(level) * (1 + more)


def blows():
    print("\n## Golpes para tumbar a alguien, entre personas: en Ten · en Ken. Quien pega va en Ten\n")
    print("| Quién pega a quién | Puño | Ko a puño | Bola de Nen a tope |\n|---|---|---|---|")
    for a, b in ((30, 60), (60, 30), (30, 100), (100, 30), (60, 60), (100, 100)):
        row = []
        for kind in ("fist", "ko", "hatsu"):
            cells = []
            for rules in (TODAY, NEW):
                x, y = One(a), One(b)
                cells.append(" · ".join(str(math.ceil(y.health / blow(x, y, kind, rules, yours=s, power=ball(a, rules)) - 1e-6)) for s in ("TEN", "KEN")))
            row.append(cells[0] + " → " + cells[1])
        print(f"| Nivel {a} a {b} | " + " | ".join(row) + " |")
    x, y = One(60), One(60)
    print("\nDe 60 a 60, lo que quita de la vida un puñetazo en Ren, con las reglas nuevas: " + ", ".join(
        f"{n} {100 * blow(x, y, 'fist', NEW, mine='REN', **k) / y.health:.1f} %" for n, k in (
            ("a uno en Ten", {}), ("en Ken", {"yours": "KEN"}), ("parado", {"yours": "KEN", "share": c("guardShare")}), ("abierto", {"b_open": True}), ("con el Ko cargado", {"bare": True}))))


class Side:
    def __init__(self, level, skill, turtle=False):
        self.who, self.skill, self.turtle = One(level), skill, turtle
        self.hp, self.aura = self.who.health, self.who.aura
        self.stance = "KEN" if turtle else "TEN"
        self.open = self.safe = self.rest = self.koat = -1
        self.ko, self.swing, self.cast, self.when = -1, WALK + random.randrange(10), WALK + random.randrange(20), {}

    def opened(self, t): return t < self.open


def duel(a, b, rules, most=12000):
    """Un tick cada vez, hasta que cae uno. Quien mira para {skill} de cada diez de lo que se ve venir, y le parte el Ken con un Ko a quien se esconde en él."""
    sides = (a, b)
    for t in range(most):
        for i in random.sample((0, 1), 2):
            s, o = sides[i], sides[1 - i]
            w = s.who
            s.aura = min(w.aura, s.aura + (w.aura / (20 * c("regenRefillSeconds")) if s.stance != "KEN" else -c("kenCostPerSecond") / 20))
            if s.turtle and s.aura <= 1: s.stance, s.turtle = "TEN", False
            kind = None
            if s.ko >= 0:
                if t >= s.ko: kind, s.ko = "ko", -1
            elif s.skill and o.stance == "KEN" and not o.opened(t) and t >= s.koat and s.aura >= w.aura * ko_cost(w.level) and t >= s.swing:
                s.aura -= w.aura * ko_cost(w.level)
                s.ko, s.koat = t + int(c("guardKoFrom")) + 2, t + c("koCooldownTicks")
            elif t >= s.cast:
                best = next((h for h in w.bar if s.when.get(h, 0) <= t and s.aura >= h[0] + SPARE), None)
                if best:
                    s.aura, s.cast, s.when[best], kind, power = s.aura - best[0], t + CAST, t + best[2], "hatsu", best[1]
            if kind is None and s.ko < 0 and t >= s.swing and not s.turtle:
                kind, s.swing = "fist", t + FISTS
                s.aura = min(w.aura, s.aura + c("weightAura"))
            if kind is None: continue
            stance, share, parried = o.stance, 1.0, False
            if o.skill and not o.opened(t) and o.ko < 0 and t >= o.rest and o.stance == "TEN":
                if random.random() >= o.skill: o.rest = t + c("guardRest")  # lo ha intentado a destiempo
                elif not rules.guards: stance, o.rest, o.swing = "KEN", t + c("guardAgain"), max(o.swing, t + AFTER)
                else:
                    stance, share, parried = "KEN", c("guardShare"), True
                    o.rest, o.swing = t + c("guardAgain"), max(o.swing, t + AFTER)
                    o.aura = min(o.who.aura, o.aura + o.who.aura * c("guardAura"))
            split = rules.guards and kind == "ko" and stance == "KEN" and not parried
            o.hp -= blow(w, o.who, kind, rules, s.stance, stance, power if kind == "hatsu" else 0, rules.guards and s.opened(t), rules.guards and o.opened(t), rules.guards and o.ko >= 0, share)
            if split and t >= o.safe: o.open, o.safe = t + c("guardOpenTicks"), t + c("guardOpenTicks") + c("guardOpenRest")
            if split: s.aura = min(w.aura, s.aura + w.aura * ko_cost(w.level) * c("guardKoBack"))
            if parried and kind != "hatsu" and t >= s.safe: s.open, s.safe = t + c("guardOpenTicks"), t + c("guardOpenTicks") + c("guardOpenRest")
            if o.hp <= 0: return s is a
    return a.hp / a.who.health > b.hp / b.who.health


def odds(la, sa, lb, sb, rules, turtle=False):
    random.seed(7)
    return round(100 * sum(duel(Side(la, sa), Side(lb, sb, turtle), rules) for _ in range(TIMES)) / TIMES)


def duels():
    print("\n## Quién gana de cada cien peleas entre personas, hoy → con las reglas nuevas. «Acierta» es lo que para de lo que se ve venir\n")
    print("| | Solo pega | Acierta 5 de 10 | Acierta 7 de 10 | Acierta 9 de 10 |\n|---|---|---|---|---|")
    for name, la, lb, sb, turtle in (("30 contra un 60 que solo pega", 30, 60, 0, False), ("45 contra un 60 que solo pega", 45, 60, 0, False), ("60 contra un 60 que solo pega", 60, 60, 0, False), ("60 contra un 60 que acierta 7", 60, 60, .7, False),
                                     ("30 contra un 60 que acierta 7", 30, 60, .7, False), ("30 contra un 100 que solo pega", 30, 100, 0, False), ("60 contra un 100 que solo pega", 60, 100, 0, False),
                                     ("60 contra un 60 que se esconde en Ken", 60, 60, 0, True), ("30 contra un 60 que se esconde en Ken", 30, 60, 0, True)):
        print(f"| {name} | " + " | ".join(f"{odds(la, s, lb, sb, TODAY, turtle)} → {odds(la, s, lb, sb, NEW, turtle)}" for s in (0, .5, .7, .9)) + " |")


# ── El Coliseo y los instructores ─────────────────────────────────────────────

RANKS = {"PRINCIPIANTE": 0, "AVANZADO": 1, "MAESTRO": 2}


@functools.cache
def profiles():
    """Los de ModEntities.PROFILES: vida, golpe y cadencia de sus Hatsus."""
    text = (curva.JAVA / "common/registry/ModEntities.java").read_text()
    return {m[1]: tuple(float(x) for x in m[2].replace("F", "").split(",")) for m in re.finditer(r'"(\w+)",\s*new CombatProfile\(([^)]*)\)', text)}


@functools.cache
def teachers():
    """Los de mentor/Teacher: su rango."""
    text = (curva.JAVA / "common/registry/ModEntities.java").read_text()
    return {m[1]: m[2] for m in re.finditer(r'"(\w+)", MentorRank\.(\w+), NenType', text)}


@functools.cache
def schools(table):
    """Lo que sabe cada instructor ("knows") o cada luchador de los pisos de Nen ("FIGHTERS.put"), de foe/Schools."""
    text = (curva.JAVA / "foe/Schools.java").read_text()
    return {m[1]: tuple(re.findall(r"[A-Z]{2,}", m[2])) for m in re.finditer(re.escape(table) + r'\("(\w+)", (.*?)\);', text)}


def base(rank, level):
    r = RANKS[rank]
    return (c("mentorBaseMaxHealth") + r * c("mentorMaxHealthPerRank") + level * c("mentorHealthPerPlayerLevel"),
            c("mentorBaseAttackDamage") + r * c("mentorAttackPerRank") + level * c("mentorAttackPerPlayerLevel"))


class Rival:
    """Un instructor o un luchador: no lleva el aura encendida, así que sus golpes no llevan postura y no para nada… salvo el rato que se pone en Ken."""
    def __init__(self, health, attack, level, nen=False, pace=60, knows=(), most=None, area=None, lands=LANDS):
        self.health, self.attack, self.level, self.nen, self.pace, self.knows, self.most, self.lands = health, attack, level, nen, pace, knows, most, lands
        self.area = c("mentorHatsuDamageFactor") if area is None else area
        self.awake, self.id, self.ranged = False, "", False


def bout(level, foe, parries=0.0, reads=0.0):
    """Alguien de ese nivel, en Ten, con su barra y sus puños. {parries}: la parte de los golpes que para. {reads}: la parte de lo que avisa (un Ko, un Hatsu) ante lo que hace lo que toca:
    del Ko se aparta, y el Hatsu lo para. Devuelve (segundos, parte de la vida que cuesta, el golpe mayor). Parar un Hatsu deja entrar la mitad, pero no abre a nadie."""
    p, rng = curva.Player(level), random.Random(5)
    weight = curva.Foe("", 1, 1, level)
    weight.awake, weight.nen = True, "ENHANCER"
    m = curva.mastery(weight)
    left, aura, lost, worst = foe.health * (1 - c("sparKoHealthFraction")), p.aura, 0.0, 0.0
    swing = cast = WALK
    hit, area, rest, kenned, until, opened, ready, took = WALK + 10, WALK + 40, {}, -999, -1, -1, 0, 0
    lands = None  # cuándo cae lo que ha avisado, y qué es
    strong, learnt = bool(foe.knows), "KO" in foe.knows
    t = 0
    while left > 0 and t < 20 * 900:
        t += 1
        aura = min(p.aura, aura + p.aura / (20 * c("regenRefillSeconds")))
        d = 0
        if t >= swing:
            swing, d = t + FISTS, p.bare * (1 + (c("weightFist") - 1) * m) * p.melee
            aura = min(p.aura, aura + c("weightAura"))
        if t >= cast:
            best = next((h for h in p.bar if rest.get(h, 0) <= t and aura >= h[0] + SPARE), None)
            if best: aura, cast, rest[best], d = aura - best[0], t + CAST, t + best[2], d + best[1]
        if d:
            d *= c("tenOffenseMultiplier") * c("combatDamageNoNen") * curva.scale(level)
            if t < until: d *= 1 - c("rivalKen")
            elif t < opened: d *= 1 + c("guardOpenGrade") * c("fusionExposed")
            elif "KEN" in foe.knows:
                took += 1
                if took > c("tacticKenAfter") and t >= kenned + c("tacticKenRest") + c("tacticKenTicks"): kenned, until, took = t, t + c("tacticKenTicks"), 0
            left -= d
        blows = []
        if lands and t >= lands[0]:
            told, lands, hit = lands, None, t + SETTLES
            seen = rng.random() < reads
            if seen and not told[2]: opened = t + c("tacticKoOpen")  # el Ko falla, y se queda vendido
            else: blows.append((told[1], told[2], seen))
        elif lands is None and t >= opened and t >= area and (foe.nen or learnt):
            # Lo que se ve venir ocupa su sitio: mientras lo prepara no pega. De cada diez, siete son un Ko si lo sabe.
            area = t + (foe.pace if foe.nen else c("rivalKoRest"))
            if learnt and (not foe.nen or rng.random() < c("tacticKoChance")): lands = (t + KO_WINDS, foe.attack * c("tacticKoHit"), False)
            elif strong: lands = (t + c("rivalWindup"), foe.attack * foe.area, True)
            else: blows.append((foe.attack * foe.area, True, False))  # como antes: sin avisar
        if lands is None and t >= hit and t >= opened:
            hit = t + curva.BLOW
            if rng.random() < foe.lands: blows.append((foe.attack * (c("tacticKenHit") if t < until else 1), False, False))
        for a, magic, seen in blows:
            e = p.takes(foe, a, magic)
            if foe.most: e = min(e, foe.most * p.health)
            if seen or t >= ready and rng.random() < parries:
                e, ready = e * c("guardShare"), t + c("guardAgain")
                if not magic and t >= opened + c("guardOpenRest"): opened = t + c("guardOpenTicks")
            lost, worst = lost + e, max(worst, e / p.health)
    return t / 20, lost / p.health, worst


def climb(floor): return min(floor, c("arenaLateFrom")) + max(0, floor - c("arenaLateFrom")) * c("arenaLate")


def arena(floor, level, old=False, who=None):
    """El rival de un piso. {old}: con los números de antes de la maestría."""
    rank = "MAESTRO" if floor >= c("arenaNenFloor") else "AVANZADO" if floor >= c("arenaTier2Floor") else "PRINCIPIANTE"
    hp, hit = base(rank, level)
    nen = floor >= c("arenaNenFloor")
    if old: return Rival(hp * 3.4 * (1 + .04 * floor), hit * .3 * (1 + .03 * floor), level, nen, lands=LANDS if nen else LANDS_LOW)
    knows = schools("FIGHTERS.put").get(who or "puno_sandia") if nen else ("STEPS", "LUNGE") + (("KEN",) if floor >= c("arenaKenFloor") else ()) + (("KO",) if floor >= c("arenaKoFloor") else ())
    return Rival(hp * c("arenaHpBase") * (1 + climb(floor) * c("arenaHpPerFloor")), hit * c("arenaDmgBase") * (1 + climb(floor) * c("arenaDmgPerFloor")), level, nen, c("mentorHatsuIntervalTicks") * c("rivalPace"), knows,
                 c("rivalMost"), lands=LANDS if nen else LANDS_LOW)


FLOORS = ((1, 12), (5, 18), (10, 23), (15, 30), (20, 39), (30, 42), (60, 48), (100, 56), (150, 68), (199, 78), (200, 78), (215, 82), (230, 86), (251, 92))


# Quien solo pega; quien se aparta del Ko y para el Hatsu 7 de cada 10 veces que avisan; y quien además para la mitad de los golpes corrientes.
WAYS = ((0, 0), (0, .7), (.5, .8))


def coliseum():
    print("\n## El Coliseo por pisos, en Ten, sin curarse y sin esquivar nada más: lo que dura · lo que cuesta de tu vida · el golpe mayor\n")
    print("| Piso | Nivel | Quién | Como estaba | Solo pega | Hace caso a lo que avisan, 7 de 10 | Y para la mitad de los demás golpes |\n|---|---|---|---|---|---|---|")
    show = lambda r: f"{r[0]:.0f} s · {100 * r[1]:.0f} % · {100 * r[2]:.0f} %"
    for floor, level in FLOORS:
        for who in schools("FIGHTERS.put") if floor in (200, 251) else (None,):
            print(f"| {floor} | {level} | {who or 'cualquiera'} | {show(bout(level, arena(floor, level, True)))} | " + " | ".join(show(bout(level, arena(floor, level, who=who), *w)) for w in WAYS) + " |")


def teacher(id, level, angry):
    """Ese instructor contra alguien de ese nivel: NenMentor.against."""
    hp, hit = base(teachers()[id], level)
    prof, steps, own = profiles().get(id, (1, 1, 1, 0, 1)), max(0, level - c("rivalFrom")) * c("rivalStep"), c("rivalOwn") if angry else 0
    hp *= c("arenaHpBase") * (1 + steps * c("arenaHpPerFloor")) * (1 + (prof[0] - 1) * own) * (c("rivalAngry") if angry else 1)
    hit *= c("arenaDmgBase") * (1 + steps * c("arenaDmgPerFloor")) * (1 + (prof[1] - 1) * own)
    return Rival(hp, hit, level, angry, c("mentorHatsuIntervalTicks") * prof[4] * c("rivalPace"), schools("knows").get(id, ()), c("rivalMost"))


def instructors():
    print("\n## Los instructores. Lo que dura · lo que cuesta de tu vida, en Ten, sin curarse y sin esquivar nada más. Un golpe quita como mucho {:.0f} de cada cien\n".format(100 * c("rivalMost")))
    print("| Quién | Nivel | Duelo, como estaba | Solo pega | Hace caso | Y para la mitad | Enfadado, como estaba | Solo pega | Hace caso | Y para la mitad |\n|---|---|---|---|---|---|---|---|---|---|")
    show = lambda r: f"{r[0]:.0f} s · {100 * r[1]:.0f} %"
    for level, who in ((15, ("gon", "pairo")), (30, ("gon", "leorio", "hisoka")), (60, sorted(teachers(), key=lambda x: (RANKS[teachers()[x]], x))), (90, ("hisoka", "meruem", "ging", "melody"))):
        for id in who:
            hp, hit = base(teachers()[id], level)
            prof = profiles().get(id, (1, 1, 1, 0, 1))
            was = (Rival(hp, hit, level), Rival(hp * prof[0], hit * prof[1], level, True, c("mentorHatsuIntervalTicks") * prof[4]))
            print(f"| {id} | {level} | " + " | ".join(f"{show(bout(level, was[i]))} | " + " | ".join(show(bout(level, teacher(id, level, i == 1), *w)) for w in WAYS) for i in (0, 1)) + " |")


PARTS = {"golpes": blows, "duelos": duels, "coliseo": coliseum, "instructores": instructors}

if __name__ == "__main__":
    for name in sys.argv[1:] or PARTS: PARTS[name]()
