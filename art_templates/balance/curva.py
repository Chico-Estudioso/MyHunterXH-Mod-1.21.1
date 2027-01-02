#!/usr/bin/env python3
"""La curva de dificultad de los enemigos corrientes, en cuentas: sin abrir el juego y en segundos.

    python3 art_templates/balance/curva.py                         las cuatro curvas de docs/PROPUESTA-DIFICULTAD.md
    python3 art_templates/balance/curva.py calibrar <registro>     lo compara con las líneas ENEMIGO, SUELTO y ESCUADRON de la CI
    python3 art_templates/balance/curva.py dibujar                 rehace las gráficas de docs/img/ (pide Pillow)
    python3 art_templates/balance/curva.py enemigo <id>            uno solo, de nivel 1 a 100
    python3 art_templates/balance/curva.py tramos                  las tablas de ese documento
    python3 art_templates/balance/curva.py hatsus                  lo mismo según cuántos Hatsus lleves: la barra entera, dos, uno, solo puños o solo espada
    python3 art_templates/balance/curva.py ranuras                 un autómata con nueve Hatsus contra una persona con ocho, peleando igual (BALANCE.md, 52)
    python3 art_templates/balance/curva.py franja                  de dónde sale la franja de «medio difícil»

Los números salen del código (NenConfig, ModWorldNpcs y las apariciones de data/); las fórmulas están copiadas de CombatNenEvents, FoeGrowth,
NenAttributes, Weight, NenCombatGoal, Reflex, Knack y Band. Si allí cambia una fórmula, aquí también: por eso hay que calibrar antes de fiarse.
Lo que no sale del código es SUPUESTO y está junto, aquí abajo.
"""
import functools, json, math, pathlib, random, re, sys

ROOT = pathlib.Path(__file__).resolve().parents[2]
JAVA = ROOT / "src/main/java/com/myhunterxh"

# ── Lo que es un supuesto ─────────────────────────────────────────────────────
SWING = 14          # ticks entre golpes de espada, como jugaban las pruebas antes de la escala de Weight. Solo para leer un registro de entonces
FISTS, CAST = 10, 11  # ticks entre dos puñetazos y entre dos Hatsus: los de gametest/Hand
SPARE = 6           # aura que no se gasta, también de ahí
BLOW = 20           # ticks entre golpes de uno de cerca (MeleeAttackGoal)
ARROW, WATCH = 30, 40  # ticks entre flechas (RangedAttackGoal), y las de quien mira desde la torre
WALK_NEAR, WALK_FAR = 0, 15  # ticks que se tarda en llegar al siguiente: si viene él, y si dispara de lejos
LANDS = 0.40        # parte de sus golpes que llegan (empujones, flechas que se van). Único número AJUSTADO: con las seis líneas ESCUADRON
PACE = 0.25         # bloques por tick al acercarse: los mismos que en SquadTests
SEARCH = 45         # segundos de un encuentro al siguiente, para la experiencia y el aura
CALM = 10           # de esos, los que aún cuentan como pelea (CustomHatsuCast.isInCombat)
HEAL = 4.0          # segundos por punto de vida, comiendo lo normal (Minecraft: 1 cada 80 ticks)

LEVELS = {"Examen": 1, "★1": 12, "★2": 23, "★3": 39, "Renacer": 58, "★4": 62}
BAND = (0.15, 0.40)  # lo que sería «medio difícil»: parte de la vida que cuesta un encuentro normal


# ── Leer los números ──────────────────────────────────────────────────────────

@functools.cache
def config():
    """Los valores por defecto de NenConfig, por el nombre de su campo."""
    text, out = (JAVA / "common/config/NenConfig.java").read_text(), {}
    for m in re.finditer(r"^\s+(\w+)\s*=\s*b\b(.*?);\s*$", text, re.M | re.S):
        v = re.search(r'defineInRange\(\s*"\w+",\s*(-?[\d._]+)', m[2])
        if v: out[m[1]] = float(v[1].replace("_", ""))
    own = re.search(r"Object\[\]\[\] own = \{(.*?)\};", text, re.S)[1]
    out["foeOwnGrowth"] = {id: float(v) for id, v in re.findall(r'"(\w+)", ([\d.]+)', own)}
    out["spawnStreetFade"] = [float(v) for v in re.findall(r"[\d.]+", re.search(r'doubles\(b, "street_fade",.*?((?:, [\d.]+)+)\);', text)[1])]
    return out


def c(name): return config()[name]


STARS = {None: 0, "HUNTER": 1, "STAR_1": 2, "STAR_2": 3, "STAR_3": 4, "STAR_4": 5}
STAR_XP = [0, 0, 500, 2000, 6000, 15000, 40000]


class Foe:
    """Un enemigo corriente con sus números de partida."""
    def __init__(self, id, health, damage, level, ranged=False, nen=None, rank=None, grows=None, hostile=True):
        self.id, self.health, self.damage, self.level, self.ranged, self.nen, self.rank = id, health, damage, level, ranged, nen, rank
        self.grows, self.hostile = grows, hostile

    @property
    def start(self): return 1 if self.rank is None else level_of(STAR_XP[STARS[self.rank]])


@functools.cache
def foes():
    """Los de ModWorldNpcs que pelean."""
    text, out = re.sub(r"//.*", "", (JAVA / "common/registry/ModWorldNpcs.java").read_text()), {}
    for m in re.finditer(r'register\(\s*"(\w+)",\s*MobCategory\.\w+,([^;]*?)\);', text):
        a = [x.strip() for x in m[2].split(",")]
        flags = [x == "true" for x in a if x in ("true", "false")]
        nums = [float(x) for x in a if re.fullmatch(r"[\d.]+", x)]
        kind = next((x.split(".")[1] for x in a if x.startswith("NenType.")), None)
        rank = next((x.split(".")[1] for x in a if x.startswith("HunterRank.")), None)
        hostile, ranged = flags[0], flags[2] if len(flags) > 2 else flags[1]
        if hostile or len(flags) > 2 and flags[1]:
            out[m[1]] = Foe(m[1], nums[0], nums[1], int(nums[3]) if len(nums) > 3 else 1, ranged, kind, rank, c("foeOwnGrowth").get(m[1]), hostile)
    boss = re.search(r'"jefe_mafioso", new NpcDef\(.*?([\d.]+), ([\d.]+), [\d.]+, (\d+)\)', text, re.S)
    out["jefe_mafioso"] = Foe("jefe_mafioso", float(boss[1]), float(boss[2]), int(boss[3]))
    return out


@functools.cache
def spawns():
    """Quién aparece suelto: (id, peso, mínimo, máximo)."""
    out = []
    for f in sorted((ROOT / "src/main/resources/data/myhunterxh/neoforge/biome_modifier").glob("npc_*.json")):
        s = json.loads(f.read_text())["spawners"]
        id = s["type"].split(":")[1]
        if id in foes() and foes()[id].hostile: out.append((id, s["weight"], s["minCount"], s["maxCount"]))
    return tuple(out)


# ── Las fórmulas del código ───────────────────────────────────────────────────

def level_of(xp): return 1 if xp <= 0 else min(100, int(math.sqrt(xp / 4)) + 1)
def xp_for(level): return 4 * (level - 1) ** 2
def tier(level): return 1 if level < 5 else 2 if level < 15 else 3 if level < 30 else 4
def scale(level): return 1 + min(c("progressionNenDamageMax"), (level - 1) * c("progressionNenDamagePerLevel"))
def ten(level): return c("tenResist" + ("Principiante", "Avanzado", "Experto", "Elite")[tier(level) - 1])
def stars(level): return sum(xp_for(level) >= x for x in STAR_XP[1:])


HEX = ["ENHANCER", "TRANSMUTER", "EMITTER", "SPECIALIST", "MANIPULATOR", "CONJURER"]  # NenType.HEXAGON
APART = [1, 1.5, 2, 2.5]                                                               # NenType.costMultiplier
LEARNS = {"PRINCIPIANTE": "HUNTER", "AVANZADO": "STAR_2", "MAESTRO": "STAR_3"}         # MentorRank


@functools.cache
def techniques():
    """Los Hatsus que lleva la mano de las pruebas (gametest/Hand) sin dejar al otro sin pelear: (id, tipo, rango, aura, recarga, lo que quita por punto de aura)."""
    known = re.findall(r'new Entry\("(\w+)", ([\d.]+), [\d.]+, Use\.(\w+)\)', (JAVA / "gametest/Hand.java").read_text())
    code = "\n".join(f.read_text() for f in sorted((JAVA / "hatsu").rglob("*.java")))
    out = []
    for id, worth, use in known:
        m = re.search(r'"%s",\s*NenType\.(\w+),\s*MentorRank\.(\w+),\s*([\d.]+)F?,\s*(\d+)' % id, code)
        if use != "TIES": out.append((id, m[1], m[2], float(m[3]), int(m[4]), float(worth)))
    return out


def bar(level, kind="ENHANCER", slots=8):
    """Los mejores que puede llevar alguien de ese tipo a ese nivel: (lo que cuesta, lo que quita, cada cuántos ticks), de mejor a peor por lo que cuesta."""
    out = []
    for id, type, rank, cost, wait, worth in techniques():
        far = abs(HEX.index(type) - HEX.index(kind))
        far = min(far, 6 - far)
        if far > 1 or xp_for(level) < STAR_XP[STARS[LEARNS[rank]]]: continue
        out.append((cost * APART[far], cost * worth * aura_scale(level), wait))
    return sorted(out, key=lambda h: -h[1] / h[0])[:slots]


def max_aura(level): return 100 + 4.3 * (level - 1)  # NenProgression
def aura_scale(level): return min(1.6, 0.8 + 0.4 * max_aura(level) / 300)  # HatsuTechnique


def mastery(foe):
    """Cuánto domina el Nen (Weight). A uno de la calle se le despierta, pero no lo domina."""
    return 0 if not foe.awake or foe.nen == "CALLE" else min(1, max(0, (foe.level - c("weightFrom")) / (c("weightFull") - c("weightFrom"))))


def weighs(whole, punch, m, armed):
    """Weight.lands: un arma (aquí, siempre sin Shu) apenas le hace nada a quien domina el Nen, y de una vez nunca más que un puñetazo."""
    fist, arm, shu = (1 + (c(name) - 1) * m for name in ("weightFist", "weightArm", "weightShu"))
    return min(whole * arm, max(punch * fist * min(1, arm / shu), whole * (1 - m))) if armed else whole * fist


GEAR = {"hierro": (15, 0, 6, 0), "diamante": (20, 8, 7, 0), "netherita": (20, 12, 8, 0), "experto": (20, 12, 8 + 3, 16)}  # armadura, dureza, arma, protección


class Player:
    """Quien juega, a un nivel y con un equipo. Sin equipo dicho, el de FoeTests. Pelea con los Hatsus que puede tener y los puños, como la mano de las
    pruebas. {ci}: como en FoeTests, que cuenta espadazos enteros dados con hurt(): no son golpes de verdad, así que ni cuentan la Fuerza ni lo que pesa un arma.
    {sword}: y además pelea así, a espadazos, como jugaban las pruebas antes de Weight. {hatsus}: cuántos lleva en la barra; -1, ninguno y con la espada en la mano."""
    def __init__(self, level, gear=None, stance=None, ci=False, sword=False, hatsus=8):
        self.level, self.sword, self.armed = level, sword, hatsus < 0
        armor, tough, weapon, self.prot = GEAR[gear or ("netherita" if level >= 62 else "diamante" if level >= 23 else "hierro")]
        self.ten = level >= 5 if stance is None else stance  # antes del 5 todavía no sabe Ten
        t, trained = tier(level), min(85, level) / 100
        self.health = 20 + 2 * t + c("attrEnduranceHealth") * trained
        self.armor, self.tough = armor + 1.5 * t, tough + t
        self.aura, self.bare = max_aura(level), 1 + 0.5 * t + (c("weightFistBase") + c("weightFistLevel") * level if self.ten else 0)
        self.left = self.aura                        # con la que llega a una pelea; al acabar, la que le queda
        self.bar = [] if level < 5 else bar(level)[:max(0, hatsus)]
        self.weapon, self.melee = weapon + 0.5 * t, 1 if ci else 1 + c("attrStrengthDamage") * trained
        self.guard = ten(level) * (c("attrEnduranceFloor") + (1 - c("attrEnduranceFloor")) * trained) if self.ten else 0

    def hits(self, foe, weak=False, awake=None):
        """Lo que le entra a {foe} de un espadazo entero, sin contar lo que pesa un arma."""
        return self.lands(max(0, self.weapon - 4 * weak) * self.melee, foe, awake)

    def punches(self, foe, weak=False, awake=None):
        """Y de un golpe de verdad: un puñetazo con aura, o el arma si aún no sabe Ten o no la suelta."""
        if not self.ten: return self.hits(foe, weak, awake)
        less = 4 * weak
        return self.lands(weighs(max(0, self.weapon - less) if self.armed else max(0, self.bare - less), self.bare - less, 0 if awake is False else mastery(foe), self.armed) * self.melee, foe, awake)

    def lands(self, d, foe, awake=None):
        """Lo que queda de un daño suyo con la postura, el nivel y lo que se cubre el otro."""
        if awake is None: awake = foe.awake
        if self.ten: d *= c("tenOffenseMultiplier") * (c("combatDamageTen") if awake else c("combatDamageNoNen")) * scale(self.level)
        return d * (1 - ten(foe.level) if awake else 1)

    def takes(self, foe, attack, magic=False):
        """Lo que le entra a quien juega de un golpe de {attack}. Una explosión no pasa por la armadura ni lleva aura."""
        d = attack
        if foe.awake and not magic: d *= c("tenOffenseMultiplier") * (c("combatDamageTen") if self.ten else c("combatDamageAuraOnly")) * scale(foe.level)
        d *= 1 - self.guard
        if not magic: d *= 1 - min(20, max(self.armor / 5, self.armor - d / (2 + self.tough / 4))) / 25
        return d * (1 - min(20, self.prot) / 25)

    def dodges(self, foe):
        """Sus reflejos (foe/Reflex)."""
        if "reflexMost" not in config(): return 0
        return c("reflexMost") * min(1, max(0, (self.level - foe.level - c("reflexFrom")) / (c("reflexFull") - c("reflexFrom"))))


class Rules:
    """Lo que cambia de una curva a otra. Sin nada, lo de hoy."""
    def __init__(self, name, health=1.0, damage=1.0, relief=1.0, awaken=None, grows=None, street=True, fade=(), pack=0, camp=0, close=0, five=False, camps=True, xp=None):
        self.name, self.health, self.damage, self.relief, self.awaken, self.grows = name, health, damage, relief, awaken, grows
        self.street = street    # ¿también cambian los de la calle (los que empiezan sin Nen)?
        self.fade = fade        # parte de los de la calle que deja de salir, por estrellas
        self.pack, self.camp, self.close = pack, camp, close
        self.five = five        # ¿salen los cinco que crecen a su ritmo (foe_growth.own)?
        self.xp = xp            # experiencia por nivel suyo al vencerlo (foe_growth.xp_per_level)
        self.camps = camps      # ¿cambian también los de un campamento?


TODAY = Rules("A")

# ── Las cuatro curvas de docs/PROPUESTA-DIFICULTAD.md ─────────────────────────
# La A es como estaba antes, y como siguen los de un campamento o un suceso. La D es la que está puesta: sus números se leen del código.
CURVES = {"A": TODAY,
          "B": Rules("B", health=1.5, damage=1.5, relief=0.5, awaken=8),
          "C": Rules("C", pack=2, camp=3),
          "D": Rules("D", health=c("looseHealth"), damage=c("looseDamage"), relief=c("looseForgives"), grows=c("looseBornPerLevel"), street=False,
                     fade=c("spawnStreetFade"), five=True, camps=False, xp=c("looseXpPerLevel"))}
TITLES = {"A": "Antes", "B": "Los mismos, más duros", "C": "Los mismos, en más cantidad", "D": "Algo más duros y cinco nuevos"}


class Met:
    """Un enemigo tal como pelea contra alguien de ese nivel (FoeGrowth)."""
    def __init__(self, foe, player_level, rules=TODAY, health=1.0, damage=1.0):
        self.id, self.ranged, self.nen, self.role = foe.id, foe.ranged, foe.nen, ""
        touched = foe.grows is None and (rules.street or foe.nen is not None)  # los nuevos ya traen sus números
        speed = foe.grows if foe.grows is not None else rules.grows if touched and rules.grows is not None else c("foePerPlayerLevel")
        # Math.round de Java: los medios, hacia arriba
        self.level = min(100, foe.level + math.floor(speed * max(0, player_level - foe.start) + 0.5))
        self.awake = foe.nen is not None or self.level >= (rules.awaken or c("foeAwakenLevel"))
        def relief(level, nen): return c("combatDamageTen") * (1 - ten(level)) / c("combatDamageNoNen") if nen else 1.0
        self.health = foe.health * (self.level / foe.level) ** c("foeHealthGrowth") * health * (rules.health if touched else 1)
        self.health *= (relief(self.level, self.awake) / relief(foe.level, foe.nen is not None)) ** (rules.relief if touched or foe.grows is not None else 1)
        bite = c("foeDamagePerLevel")
        self.attack = foe.damage * (1 + bite * (self.level - 1)) / (1 + bite * (foe.level - 1)) * damage * (rules.damage if touched else 1)
        self.wakes = foe.id == "despierta_contigo" and self.awake     # Awakening: lo enciende al empezar
        self.shield = c("knackGuardShare") * self.health if foe.id == "escudo_nen" else 0  # Bulwark
        if self.awake and not self.nen: self.nen = "CALLE"  # Potenciador, Transmutador o Emisor, a partes iguales


# ── Una pelea ─────────────────────────────────────────────────────────────────

TECH = 220  # NenCombatGoal.AVERAGE_INTERVAL
FURY = {"ENHANCER": "foeFuryEnhancer", "TRANSMUTER": "foeFuryTransmuter", "SPECIALIST": "foeFurySpecialist"}


def blows(player, foe): return math.ceil(foe.health / player.hits(foe) - 1e-6)


def fight(player, group, band=False, close=None, lands=None, walk=True):
    """Con sus Hatsus y a puño (o a espadazos, si es {sword}), en Ten, sin esquivar y sin curarse. Los Hatsus que dan a varios aquí solo le dan a uno.
    Devuelve (segundos, parte de la vida que cuesta, daño hecho)."""
    lands = LANDS if lands is None else lands
    close, far = close or int(c("squadClose")), int(c("squadRanged"))
    street = ("ENHANCER", "TRANSMUTER", "EMITTER")
    left = [[f, f.health, street[i % 3] if f.nen == "CALLE" else f.nen] for i, f in enumerate(group)]
    lost = last = dealt = 0.0
    when, weak, t, swing, cast, aura, rest = -99, -1, 0, 20, 20, player.left, {}
    ready = {id(x): 20 + 7 * i for i, x in enumerate(left)}        # cuándo pega cada uno
    tech = {id(x): 40 + 17 * i for i, x in enumerate(left)}        # cuándo usa su técnica
    fury, shell, guard, reels, bare = {}, {}, {}, {}, {}
    for x in left:
        if x[0].wakes:                                             # se para a encenderlo sin defenderse: cuenta lo que le falte al llegar hasta él
            bare[id(x)] = max(0, int(c("knackWakeTicks") - (c("knackWakeRange") - 2.5) / PACE))
            ready[id(x)] += bare[id(x)]
    left.sort(key=lambda x: x[0].ranged)
    led, chief = 1.0, next((x for x in left if x[0].role == "lead"), None)
    while left and t < 12000:
        if chief and len(left) * 2 <= len(group) and left[0] is not chief and chief in left:  # quien manda entra cuando cae la mitad
            left.remove(chief)
            left.insert(0, chief)
        ready_ones = [x for x in left if x is not chief or len(left) * 2 <= len(group)] or left
        near, shoot = [x for x in ready_ones if not x[0].ranged], [x for x in ready_ones if x[0].ranged]
        active = near[:close] + shoot[:far] if band else left
        for x in active:
            f, k = x[0], id(x)
            if f.awake and t >= tech[k]:
                tech[k] = t + TECH
                power = min(int(c("npcNenPowerMax")), max(0, f.level // 5 - 1))
                until = t + 60 + 20 * power
                if x[2] in FURY: fury[k] = (until, 1 + c(FURY[x[2]]))
                elif x[2] == "EMITTER": lost += player.takes(f, f.attack * led * c("foeBlast"), magic=True)
                elif x[2] == "MANIPULATOR": weak = until
                elif f.shield: guard[k] = [f.shield, until]
                elif x[2] == "CONJURER":
                    shell[k] = until
                    x[1] += 4 * (1 + power)
            if t >= ready[k] and t >= reels.get(k, 0):
                ready[k] = t + (ARROW if f.ranged else BLOW)
                until, by = fury.get(k, (-1, 1))
                d = player.takes(f, f.attack * led * (by if t < until else 1)) * lands * (1 - player.dodges(f))
                lost += max(0, d - last) if t - when < 10 else d
                if t - when >= 10: when, last = t, d
                else: last = max(last, d)
        aura = min(player.aura, aura + player.aura / (20 * c("regenRefillSeconds")))
        hits = []                                                    # lo que cae en este tick, antes de lo que se cubra el otro
        if t >= swing:
            hits.append(None)
            swing = t + (SWING if player.sword or player.armed or not player.ten else FISTS)
            if player.ten and not player.sword: aura = min(player.aura, aura + c("weightAura") * (c("weightAuraArm") if player.armed else 1))
        if t >= cast and not player.sword:
            best = next((h for h in player.bar if rest.get(h, 0) <= t and aura >= h[0] + SPARE), None)
            if best:
                aura, cast, rest[best] = aura - best[0], t + CAST, t + best[2]
                hits.append(best[1])
        for hatsu in hits:
            if not left: break
            x = next((y for y in active if y in left), left[0])
            open = False if t < bare.get(id(x), 0) else None
            d = player.lands(hatsu, x[0], open) if hatsu is not None else player.hits(x[0], t < weak, open) if player.sword else player.punches(x[0], t < weak, open)
            d *= (1 - 0.2 * (1 + min(1, max(0, x[0].level // 5 - 1))) if t < shell.get(id(x), -1) else 1)
            if t < reels.get(id(x), -99) - c("knackGuardReel") + c("knackGuardOpen"): d *= 1.3  # al descubierto, grado 2 (FusionEvents)
            if t < guard.get(id(x), (0, -1))[1]:                     # de frente: primero el escudo, y pasa lo que sobra
                g = guard[id(x)]
                d, g[0] = max(0, d - g[0]), g[0] - d
                if g[0] <= 0:
                    del guard[id(x)]
                    reels[id(x)] = t + c("knackGuardReel")
            dealt += min(d, x[1])
            x[1] -= d
            # Sin quien los mande, quien va por debajo de media vida suelta las armas (Band.yields).
            gone = [y for y in left if y[1] <= 1e-6 or chief and chief[1] <= 1e-6 and y[1] < c("squadYield") * y[0].health]
            if gone:
                left = [y for y in left if y not in gone]
                if chief in gone: led = 1 / c("squadLedDamage")
                if left and walk: swing += WALK_FAR if (active[1:] or left)[0][0].ranged else WALK_NEAR
        t += 1
    player.left = aura
    return t / 20, lost / player.health, dealt


# ── Los encuentros ────────────────────────────────────────────────────────────

def loose(level, rules=TODAY):
    """Lo que puede salir suelto a ese nivel: (peso, quién, cuántos)."""
    out = []
    for id, weight, least, most in spawns():
        foe = foes()[id]
        if STARS[foe.rank] > stars(level) or foe.grows is not None and not rules.five: continue
        # Los de la calle se van de uno en uno (NenSpawnGate), así que un grupo puede quedarse en menos.
        gone = rules.fade[min(stars(level) - 1, len(rules.fade)) - 1] if rules.fade and foe.rank is None and stars(level) > 1 else 0
        for n in range(least, most + 1):
            for k in range(1, n + 1):
                p = math.comb(n, k) * (1 - gone) ** k * gone ** (n - k)
                if p: out.append((p * weight / (most - least + 1), foe, k + rules.pack))
    return out


def normal(level, rules=TODAY, gear=None, hatsus=8):
    """Un encuentro normal: la media de los sueltos, pesada por lo que sale cada uno. Da un diccionario.
    Cada uno se juega cuatro veces seguidas y cuenta la última: así se llega con el aura que da tiempo a recuperar, y no siempre con toda."""
    p, total, out = Player(level, gear, hatsus=hatsus), 0, dict(time=0, lost=0, dealt=0, xp=0, people=0, blows=0, bite=0, deadly=0)
    for weight, foe, n in loose(level, rules):
        m = Met(foe, level, rules)
        p.left = p.aura
        for _ in range(4):
            time, lost, dealt = fight(p, [Met(foe, level, rules) for _ in range(n)])
            p.left = min(p.aura, p.left + p.aura * (CALM + (SEARCH - CALM) * c("regenOutOfCombat")) / c("regenRefillSeconds"))
        kill = (c("xpKillNen") if p.ten else c("xpKillNoNen")) + math.floor(m.level * (rules.xp or c("foeXpPerLevel")) + 0.5)
        total += weight
        for k, v in dict(time=time, lost=lost, dealt=dealt, xp=n * kill, people=n, blows=blows(p, m), bite=p.takes(m, m.attack) / p.health, deadly=lost >= 0.75).items(): out[k] += weight * v
    out = {k: v / total for k, v in out.items()}
    cycle = out["time"] + SEARCH + out["lost"] * p.health * HEAL * 0.5  # la mitad de la cura cae mientras se busca al siguiente
    points = min(out["dealt"] * c("xpNenDamagePerPoint") if p.ten else 0, c("xpNenDamageCap"), c("xpNenDamageRefillPerSecond") * cycle)
    out["xp_min"] = (out["xp"] + points) * 60 / cycle
    return out


FOES = [["maton_callejero", "mafioso_armado"], ["delincuente_nen"], ["asesino_sueldo", "carmesi_purpura", "carmesi_verdugo"],
        ["mercenario_elite", "cazador_renegado", "soldado_peligroso"], ["guardia_real"]]  # Happenings.FOES
CAMPS = {"destacamento": (0, 3, 4, "fire fire walk walk"), "escuadron": (1, 6, 8, "fire fire post post watch walk walk walk"),
         "compania": (2, 10, 12, "lead fire fire fire post post watch post walk walk walk walk")}  # SquadKind y CampPlans


def camp(kind, level, rules=TODAY, gear=None, people=None, rolls=40, seed=7, sword=False):
    """Un campamento, de media en {rolls} repartos: (segundos, parte de la vida, gente)."""
    need, least, most, roles = CAMPS[kind]
    if not rules.camps: rules = TODAY
    roles, rng, p = roles.split(), random.Random(seed), Player(level, gear, ci=sword, sword=sword)
    top = min(4, max(1, stars(level)))
    time = lost = count = 0
    for _ in range(rolls):
        n = people or rng.randint(least, most)
        group = []
        for role in (roles + ["walk"] * rules.camp)[:n + rules.camp]:
            strong = role == "lead" or kind != "destacamento" and role == "post" and rng.random() < 0.5
            pool = [foes()[i] for i in FOES[top if strong else max(0, top - 1)]]
            lead = kind == "compania"
            group.append(Met(rng.choice(pool), level, rules, c("squadChiefHealth") if role == "lead" else 1,
                             c("squadChiefDamage") if role == "lead" else c("squadLedDamage") if lead else 1))
            group[-1].role = role
        p.left = p.aura
        t, l, _ = fight(p, group, band=True, close=rules.close or None)
        time, lost, count = time + t, lost + l, count + len(group)
    return time / rolls, lost / rolls, count / rolls


# ── Calibrar ──────────────────────────────────────────────────────────────────

def calibrate(path):
    """Lo que dicen las cuentas contra lo que midió la CI jugándolo."""
    log = pathlib.Path(path).read_text(errors="replace")
    print("ENEMIGO   (medido → cuentas): golpes que aguanta · % de vida que quita un golpe suyo")
    # FoeTests y la prueba de los sueltos los ponen como salen por el mundo: con la D. Un registro de antes de ella se compara con la A.
    now = CURVES["D"] if "despierta_contigo" in log else TODAY
    hits = bites = same = near = 0
    worst = []
    for m in re.finditer(r"ENEMIGO entity\.myhunterxh\.(\w+)(.*)|ENEMIGO (\w+)( \|.*)", log):
        id, rest = (m[1] or m[3]).split(".")[-1], m[2] or m[4]
        if id not in foes(): continue
        cells = []
        for level, its, n, q in re.findall(r"con (\d+): nivel (\d+), (\d+) golpes, quita ([\d.]+)", rest):
            p, f = Player(int(level), stance=True, ci=True), Met(foes()[id], int(level), now)
            b, q2 = blows(p, f), 100 * p.takes(f, f.attack) / p.health
            hits, same, bites = hits + 1, same + (b == int(n)), bites + abs(q2 - float(q)) / float(q)
            near += abs(b - int(n)) <= 1
            worst.append((abs(q2 - float(q)) / float(q), id, level))
            cells.append(f"{level}: {n}→{b} · {q}→{q2:.1f}" + ("" if f.level == int(its) else f" (¡nivel {its}→{f.level}!)"))
        print(f"  {id:18}", " | ".join(cells))
    if hits:
        print(f"  Golpes: iguales {same} de {hits}, a uno como mucho {near}. Lo que quita: se desvía un {100 * bites / hits:.1f} % de media, y como mucho {100 * max(worst)[0]:.0f} % ({max(worst)[1]}, {max(worst)[2]}).")
    off, old = [], not re.search(r"SUELTO .* Hatsus", log)  # antes de Weight se jugaban a espadazos
    for id, level, n, t, q in re.findall(r"SUELTO (\w+) nivel (\d+): son (\d+), dura ([\d.]+) s y le quita (\d+) %", log):
        m = [Met(foes()[id], int(level), now) for _ in range(int(n))]
        time, lost, _ = fight(Player(int(level), stance=True, ci=old, sword=old), m)
        off.append((time / float(t), max(1, 100 * lost) / max(1, int(q))))
        print(f"  SUELTO {id:18} {level:>3}: {t} s → {time:.1f} · {q} % → {100 * lost:.0f}")
    if off: print("  Una pelea suelta, cuentas entre medido, de media (geométrica): tiempo ×%.2f, vida ×%.2f" % tuple(math.exp(sum(math.log(o[i]) for o in off) / len(off)) for i in (0, 1)))
    with_reflex = "REFLEJOS" in log
    print(f"ESCUADRON (medido → cuentas; entre corchetes, del reparto más flojo al más duro){'' if with_reflex else '. El registro es de antes de los reflejos: aquí van apagados'}")
    if not with_reflex: config()["reflexMost"] = 0
    off = []
    for kind, level, n, t, q in re.findall(r"ESCUADRON (\w+) nivel (\d+): son (\d+), .*?dura (\d+) s y le quitan (\d+) %", log):
        runs = [camp(kind, int(level), people=int(n), seed=i, rolls=1, sword=old) for i in range(60)]
        time, lost = (sorted(r[i] for r in runs) for i in (0, 1))
        mt, ml = sum(time) / 60, 100 * sum(lost) / 60
        off.append((mt / int(t), ml / int(q)))
        print(f"  {kind:13} {level:>3}: {t} s → {mt:.0f} [{time[0]:.0f}-{time[-1]:.0f}] · {q} % → {ml:.0f} [{100 * lost[0]:.0f}-{100 * lost[-1]:.0f}]")
    if off: print("  Cuentas entre medido, de media (geométrica): tiempo ×%.2f, vida ×%.2f" % tuple(math.exp(sum(math.log(o[i]) for o in off) / len(off)) for i in (0, 1)))
    config.cache_clear()


# ── Enseñarlo ─────────────────────────────────────────────────────────────────

def to_kill(p, m):
    """Lo que calcula la Tarjeta que se tarda en vencerlo (RivalSheets.toKill): a puño o con el arma, y el aura en un Ko o en Hatsus."""
    aura, melee = p.lands(1, m), p.lands(1, m) * p.melee
    def in_time(hit, channel, pace, back):
        blow, ko = hit * melee * pace, max(hit, c("koTier" + ("Principiante", "Avanzado", "Experto", "Elite")[tier(p.level) - 1]) * channel) * melee
        with_ko = (m.health - ko) / (blow + ko / max(1, c("koCooldownTicks") / 20))
        per = aura * c("weightCardHatsu") * aura_scale(p.level) * min(1, len(p.bar) / 4)
        pool, steady = p.aura * per, blow + per * (c("weightAura") * back * pace + p.aura / c("regenRefillSeconds"))
        quick = m.health / (steady + pool / 30)
        return min(with_ko, quick if quick <= 30 else (m.health - pool) / steady)
    return max(0.5, min(in_time(weighs(p.weapon, p.bare, mastery(m), True), 0.25, c("cmpMyHits"), c("weightAuraArm")), in_time(weighs(p.bare, p.bare, mastery(m), False), 1, c("weightCardFists"), 1)))


def strip():
    """De dónde sale la franja: lo que cuesta de verdad una pelea que la Tarjeta llama Favorable (entre cmpEasy y cmpGood)."""
    seen = []
    for id, foe in foes().items():
        if id.startswith("porpora") or id == "el_primero": continue
        for level in range(max(5, foe.start), 101, 3):
            for n in (1, 2, 3):
                p, m = Player(level), Met(foe, level)
                if p.dodges(m): continue
                kill = to_kill(p, m)
                ratio = sum(kill * (i + 1) for i in range(n)) * c("cmpFoeHits") * p.takes(m, m.attack) / p.health
                seen.append((ratio, fight(p, [Met(foe, level) for _ in range(n)])[1]))
    for name in ("cmpEasy", "cmpGood"):
        at = sorted(cost for ratio, cost in seen if 0.8 < ratio / c(name) < 1.2)
        print(f"  {name} {c(name)}: de {len(at)} peleas así, cuesta {100 * at[len(at) // 2]:.0f} % de la vida (la mitad, entre {100 * at[len(at) // 4]:.0f} y {100 * at[3 * len(at) // 4]:.0f})")


def curves():
    levels = [1, 4, 5, 8, 11, 12, 18, 23, 30, 39, 50, 58, 62, 80, 100]
    for gear, what in ((None, "con el equipo normal de ese nivel"), ("experto", "con netherita, Protección IV y Filo V desde el principio")):
        print(f"\nParte de la vida (%) que cuesta un encuentro normal, {what}\n   nivel", " ".join(f"{l:>4}" for l in levels))
        for k, r in CURVES.items(): print(f"       {k}", " ".join(f"{100 * normal(l, r, gear)['lost']:4.0f}" for l in levels))
    for key, what in (("time", "Segundos que dura"), ("people", "Gente"), ("blows", "Golpes que aguanta cada uno"), ("deadly", "De cada 100, los que quitan más de tres cuartos de la vida"), ("xp_min", "Experiencia por minuto, peleando sin parar con sueltos")):
        print(f"\n{what}\n   nivel", " ".join(f"{l:>4}" for l in levels))
        for k, r in CURVES.items(): print(f"       {k}", " ".join(f"{normal(l, r)[key] * (100 if key == 'deadly' else 1):4.{0 if key in ('deadly', 'xp_min') else 1}f}" for l in levels))
    for kind, (need, *_) in CAMPS.items():
        print(f"\n{kind.capitalize()}: parte de la vida (%) que cuesta\n   nivel", " ".join(f"{l:>4}" for l in levels if stars(l) > need))
        for k, r in CURVES.items(): print(f"       {k}", " ".join(f"{100 * camp(kind, l, r)[1]:4.0f}" for l in levels if stars(l) > need))


def by_bar():
    """La curva de ahora según lo que se lleve para pelear."""
    levels = [5, 8, 12, 18, 23, 30, 39, 50, 58, 62, 80, 100]
    for key, what in (("lost", "Parte de la vida (%) que cuesta un encuentro normal"), ("time", "Segundos que dura")):
        print(f"\n{what}\n         nivel", " ".join(f"{l:>4}" for l in levels))
        for name, many in (("barra entera", 8), ("dos Hatsus", 2), ("uno", 1), ("solo puños", 0), ("solo espada", -1)):
            print(f"  {name:>12}", " ".join(f"{normal(l, CURVES['D'], hatsus=many)[key] * (100 if key == 'lost' else 1):4.{0 if key == 'lost' else 1}f}" for l in levels))


def stages():
    """Las tablas del documento, ya en Markdown: cada tramo, en su primer nivel entero."""
    at = {"Examen": 1, "Ten": 5, "★1": 13, "★2": 24, "★3": 40, "Renacer": 58, "★4": 63}
    def table(head, cell, keys="ABCD"):
        print(f"\n| {head} | " + " | ".join(f"{n} (nv {l})" for n, l in at.items()) + " |\n|---" * 1 + "|---" * len(at) + "|")
        for q in keys: print(f"| **{q}** | " + " | ".join(cell(CURVES[q], l) for l in at.values()) + " |")
    table("Vida que cuesta un encuentro", lambda r, l: f"{100 * normal(l, r)['lost']:.0f} %")
    table("Golpes que aguanta cada uno", lambda r, l: f"{normal(l, r)['blows']:.1f}".replace(".", ","))
    table("Lo que te quita un golpe suyo", lambda r, l: f"{100 * normal(l, r)['bite']:.0f} %")
    table("Segundos", lambda r, l: f"{normal(l, r)['time']:.0f}")
    table("Experiencia por minuto", lambda r, l: f"{normal(l, r)['xp_min']:.0f}")
    table("Con netherita encantada", lambda r, l: f"{100 * normal(l, r, 'experto')['lost']:.0f} %")
    for kind, (need, *_) in CAMPS.items(): table(kind.capitalize(), lambda r, l: f"{100 * camp(kind, l, r)[1]:.0f} %" if stars(l) > need else "—", "ABC")
    print("\nNiveles del 5 al 62 que caen dentro de la franja:", ", ".join(f"{q} {sum(BAND[0] <= normal(l, r)['lost'] <= BAND[1] for l in range(5, 63))}" for q, r in CURVES.items()), "de 58")


def spend(level, kind, slots, own, race, secs, fists=True, mastered=False):
    """Lo que quita en {secs} segundos alguien que lanza lo mejor que tenga listo, sin repetir, como gametest/Hand. {own}: su Control; {race}: el que le da la raza."""
    hatsus, full, aura = bar(level, kind, slots), max_aura(level), max_aura(level)
    control = min(100, own + race)
    cost = (1 - c("attrControlCost") * control / 100) * (0.8 if mastered else 1)
    back = (1 + c("attrControlRegen") * control / 100) * full / (20 * c("regenRefillSeconds"))
    p, foe = Player(level), Foe("", 1, 1, level)
    foe.awake, foe.nen = True, "ENHANCER"
    punch, ready, cast, swing, casts, last, total = p.punches(foe), {}, 0, 0, 0, None, 0
    for t in range(secs * 20):
        aura = min(full, aura + back)
        if fists and t >= swing:
            total, swing, aura = total + punch, t + FISTS, min(full, aura + c("weightAura"))
        if t < cast: continue
        half = own >= c("attrTier2") and casts % int(c("attrCheapEvery")) == int(c("attrCheapEvery")) - 1  # el premio de 60 se gana con lo suyo (HunterAttributes.has)
        now = cost * (c("attrCheapFactor") if half else 1)
        can = [h for h in hatsus if ready.get(h, 0) <= t and aura >= h[0] * now + SPARE]
        if not can: continue
        last = next((h for h in can if h != last), can[0])
        aura -= last[0] * now
        ready[last], cast, casts = t + last[2] * (0.7 if mastered else 1), t + CAST, casts + 1
        total += p.lands(last[1], foe)
    return total


def ninth():
    """Lo que cambia la novena ranura: sola, y con los diez de Control de la raza."""
    who = [(l, kind, own) for l in (40, 50, 60, 70, 80, 90, 100) for kind in HEX for own in (30, 45, 50, 55, 59, 60, 70, 85, 100)]
    for what, race in (("solo la ranura", 0), ("la raza entera", int(c("raceBetter")))):
        for how, kw in (("con puños", {}), ("con puños, Hatsus dominados", {"mastered": True}), ("sin puños", {"fists": False})):
            for secs in (15, 60, 180):
                r = sorted((spend(l, kind, 9, own, race, secs, **kw) / spend(l, kind, 8, own, 0, secs, **kw), l, kind, own) for l, kind, own in who)
                print(f"  {what}, {how}, {secs:>3} s: de media x{sum(x[0] for x in r) / len(r):.3f}; como mucho x{r[-1][0]:.3f}, nivel {r[-1][1]}, {r[-1][2]}, {r[-1][3]} de Control; por encima de 1,10, {sum(x[0] > 1.10 for x in r)} de {len(r)}")


def one(id):
    """Uno solo a cada nivel, con las cuentas de cada curva."""
    for k, r in CURVES.items():
        foe = foes()[id]
        if foe.grows is not None and not r.five: continue
        for l in sorted({foe.start, 1, 5, 12, 23, 39, 58, 62, 100}):
            if l < foe.start: continue
            p, m = Player(l), Met(foe, l, r)
            t, lost, _ = fight(p, [m])
            print(f"  {k} a nivel {l:>3}: nivel {m.level:>2}{' con Nen' if m.awake else ''}, {m.health:.0f} de vida, aguanta {blows(p, m)} golpes, quita {100 * p.takes(m, m.attack) / p.health:.1f} % por golpe y {100 * lost:.0f} % en {t:.0f} s; esquivas solo {100 * p.dodges(m):.0f} de cada 100")


if __name__ == "__main__":
    what = sys.argv[1] if len(sys.argv) > 1 else "curvas"
    if what == "calibrar": calibrate(sys.argv[2])
    elif what == "franja": strip()
    elif what == "tramos": stages()
    elif what == "hatsus": by_bar()
    elif what == "ranuras": ninth()
    elif what == "enemigo": one(sys.argv[2])
    elif what == "dibujar":
        import dibujar
        dibujar.main()
    else: curves()
