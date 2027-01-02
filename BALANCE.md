# Balance del Nen — Referencia

> Documento de referencia para afinar el balance. Valores extraídos del código (`NenConfig`,
> `NenTier`, `NenAttributes`, `NenProgression`, `Bosses`, registro de Hatsus). Actualizar al cambiar.

## 1. Posturas de aura (`nen/technique/Stances`)
Solo una a la vez. Al soltar Ren, Ken o Ryu se vuelve a Ten.

| Postura | Nivel | Tu golpe | Defensa | Golpe con aura que te entra | Aura |
|---|---|---|---|---|---|
| **Ten** | 5 | ×1,2 | base | ×1,5 | recupera |
| **Ren** | 10 | **×1,6** | como Ten | ×1,5 | −4/s |
| **Zetsu** | 20 | sin aura | ninguna | ×2,5 | **recupera ×2** |
| **Ken** | 25 | sin aura | **la mejor** | ×1,0 | −1/s |
| **Ryu** | 50 | ×1,4 | a medias entre Ten y Ken | ×1,25 | −1,5/s |

Aura encendida sin postura: ×1,8. Sin Nen o con el aura apagada: ×2,5.

**Cuánto pasa de un golpe de 10** a nivel 30 o más, sin armadura (fórmulas del código):

| | Resistencia 0 | Resistencia 100 |
|---|---|---|
| Ten o Ren | 5,1 | 1,0 |
| Ryu | 3,9 | 0,7 |
| Ken | 2,7 | 0,3 |

Si el golpe lleva aura, se multiplica además por la columna de arriba.

**Ren.** Recarga = 1,5 × lo que lo hayas aguantado, entre 10 y 60 s. Antes era fija: usarlo dos segundos costaba lo mismo que
agotarlo.

**Ko** (nivel 30). Coste: 40 / 45 / 50 / 60 % del aura **máxima** según el tramo. Hay 10 s para dar el golpe; si no, devuelve la
mitad. Solo lo gastan los golpes a puño.

**Gyo** (nivel 15). 8 s encendido y 10 s de recarga: un 44 % del tiempo. Antes, 15 y 30: un 33 %. Con Percepción 100, 12 y 10: un 55 %.

**In** (nivel 25, sección `in`). Un 30 % más del aura que cueste el Hatsu y 20 s de recarga. No multiplica el daño. A un jefe le entra como recién terminado un ataque: su aura para el 70 % en vez del 80 %, o sea,
×1,5. Neferpitou y, desde su segunda fase, Meruem lo ven. Lo que le escondan a quien juega avisa siempre con 40 ticks (50 con Percepción 100), y el Gyo encendido en los 20 primeros deja al otro
abierto 30.

**En** (nivel 35). −0,25/s y, mientras está puesto, no recuperas aura.

| Tramo | Nivel | Ko | Defensa Ten | Defensa Ken |
|---|---|---|---|---|
| Principiante | 0–4 | ×6 | 30 % | 50 % |
| Avanzado | 5–14 | ×12 | 55 % | 75 % |
| Experto | 15–29 | ×20 | 75 % | 90 % |
| Élite | 30+ | ×40 | 90 % | 97 % |

La Resistencia decide qué parte de esa defensa usas: del 55 % (Ten) o el 75 % (Ken) al 100 %.

## 2. Recuperar aura (`NenRegeneration`)
Es una parte del total, así que llenarse tarda lo mismo a cualquier nivel.

| | En combate | Fuera de combate |
|---|---|---|
| Ten, o aura encendida | 4 min | 80 s |
| Zetsu | 2 min | 40 s |
| Aura apagada | 8 min | 2 min 40 s |

El Control, el clan, las mejoras de Hatsu y la Manzana de Nen lo aceleran. Con Aura 30, apagada recupera como encendida.

## 3. Aura y progresión (`NenProgression`)
| Dato | Valor |
|---|---|
| Aura máx. base (nv1) | 100 |
| Aura por nivel | +4.3 (≈311 nv50, ≈527 nv100) |
| Nivel desde XP | `floor(√(xp/4))+1` |
| Daño Nen por nivel | +2%/nivel, máx **+200%** (×3) |
| Nivel por rango | ★1 = 12 · ★2 = 23 · ★3 = 39 · ★4 = 62 |

Con esos niveles, los arcos 2 y 3 van abriendo Zetsu, Ken, Ko y En. El juego avisa al llegar, con su tecla.

## 4. Bonos pasivos al desbloquear Nen (`NenAttributes`)
Escala con `0.30 + 0.70 × (aura/auraMáx)` (salvo vida). Tier = 1–4.
| Tier | +Vida | +Daño | +Armadura | +Dureza | +Resist. empuje |
|---|---|---|---|---|---|
| 1 | +2 | +0.5 | +1.5 | +1.0 | +0.05 |
| 2 | +4 | +1.0 | +3.0 | +2.0 | +0.10 |
| 3 | +6 | +1.5 | +4.5 | +3.0 | +0.15 |
| 4 | +8 | +2.0 | +6.0 | +4.0 | +0.20 |

> El poder real del Nen vive en **resistencias Ten/Ken (30–97%) + Ko (×6–40) + multiplicador vs
> sin-aura (×2.5)**, no en los puntos de armadura (modestos a propósito).

## 5. Daño de Hatsu (`HatsuTechnique`)
**Daño = base × `hatsu.damage_multiplier` (1,75) × carga × maestría × mejoras del Árbol × `auraScale`**, y al llegar, como cualquier golpe
con Nen: × postura de quien ataca × lo expuesto que esté el rival (sin Nen, 2,5) × nivel (+2 % por nivel, hasta ×3) − su defensa.

- **Maestría** (`HatsuMastery`, sección `hatsu_mastery`). Se sube con 40, 120, 300, 700 y 1.500 usos; morir no la quita y renacer, sí.

  | Nivel | 1 | 2 | 3 | 4 | 5 |
  |---|---|---|---|---|---|
  | Daño | +3 % | +6 % | +9 % | +12 % | +15 % |
  | Recarga | −6 % | −12 % | −18 % | −24 % | −30 % |
  | Aura | −4 % | −8 % | −12 % | −16 % | −20 % |
  | Además | | | alcance y mejoras propias, +25 % | | gratis una vez por minuto; al canalizar, los 3 primeros segundos |

  Antes pedía 100, 300, 700, 1.500 y 3.000 usos sin morir ni una vez, y daba +30 % de daño, −15 % de recarga y −20 % de aura. El alcance se aplica en `Aim`.
- `auraScale = min(1,6, 0,8 + 0,4 · aura máxima / 300)`: 0,93 con 100 de aura, 1,2 con 300, 1,5 a nivel 100.
- **Cargar** al máximo da ×3 de daño por ×3 de aura (`hatsu_charge`). No sale más barato: sirve para pegar de golpe y gastar una recarga y no tres.
- **Mantener** gasta cada segundo lo que cuesta la técnica (`channel_cost_mult`, 0,05 por tick; antes, el triple). Los Hatsus propios, el doble.
- **Una ráfaga** cuenta entera (`NenProjectile.setVolley`): Minecraft ignora el golpe que llega menos de medio segundo después de otro.
- **Jajanken** usa la Fuerza, no el arma. El único Hatsu que cuenta el arma es Lanzamiento Guiado.
- **Robar vida** tiene tope por golpe: 5 en Lanza de Sangre y 15 cargada; en un Hatsu propio, hasta 10.

**Control** (sección `hatsu`): a un jefe, clavarlo le dura la tercera parte (0,33) y ni se le corta el Nen ni se le domina. Sin Nen, la defensa
se queda en la mitad. A quien se le ha leído el aura le entra un 25 % más.

**Las cifras de las 62, medidas en la CI**, están en `docs/HATSU_MECHANICS.md`. Referencia para una nueva: de 3 a 6 de daño a un solo
enemigo por punto de aura; menos si además controla o alcanza a muchos.

## 6. Jefes de Greed Island (`Bosses`, `boss/fight/`)
Vida = `(100 + rango×80 + nivel×5) × perfil × hpMult`. `nivel` es el del jugador, y no baja del de cada jefe: Illumi 39 · Hisoka 40 · Razor 42 · Pouf 44 ·
Uvogin 46 · Neferpitou 48 · Meruem 50 (`Bosses`). Es un poco menos de lo que se suele llevar al llegar a cada uno, así que a quien va a su hora no le cambia nada.
En la Fila y en los combates con otras reglas el mínimo sigue siendo 20 (`boss_fight.min_level`). `perfil` es el del personaje: Illumi 1,2 · Hisoka 1,5 · Razor 1,6 · Pouf 1,4 · Uvogin 2,7 · Neferpitou 2,3 · Meruem 3,0. El daño es
fijo por jefe y cada ataque lo multiplica.

| Jefe | Rango | hpMult isla / plena potencia | Daño isla / plena potencia | XP | Jenny |
|---|---|---|---|---|---|
| Illumi | Princ. | 1,65 / 3,50 | 6,5 / 8 | 200 / 600 | 300 / 900 |
| Hisoka | Avanz. | 1,20 / 2,10 | 7 / 8,5 | 300 / 900 | 450 / 1350 |
| Razor | Avanz. | 1,40 / 2,70 | 8 / 9 | 400 / 1200 | 600 / 1800 |
| Pouf | Avanz. | 1,35 / 2,10 | 7,5 / 8,5 | 500 / 1500 | 750 / 2250 |
| Uvogin | Maestro | 0,80 / 1,30 | 8,5 / 9,5 | 600 / 1800 | 900 / 2700 |
| Neferpitou | Maestro | 0,95 / 1,35 | 8 / 9 | 800 / 2400 | 1200 / 3600 |
| Meruem | Maestro | 1,10 / 1,45 | 8 / 9,5 | 1200 / 3600 | 2000 / 6000 |

**No se llega a ellos sin progresar.** La carta de Illumi se fabrica con casi nada y vencerle da la llave de la isla, así que con netherita encantada se podía ir
a por él a nivel 5 y saltarse medio mod: unos 53 golpes de espada, sin que se te pidiera nada. Ahora solo contesta a quien es ★3 o ya se ha ganado la isla, y no
baja de su nivel. Las líneas `EQUIPO` de la CI dicen, para cada jefe, los golpes de espada que aguanta y lo que quita el suyo con diamante, con netherita
encantada, y a nivel 5 con netherita encantada.

**Su aura para casi todo.** El 80 % del daño mientras pelea, el 70 % recién terminado un ataque y el 50 % aturdido
(`boss_fight.aura_guard`, `open_guard`, `stagger_guard`). O sea: pegar en la abertura rinde ×1,5 y con el jefe aturdido ×2,5.
Illumi escondido en Zetsu cuenta como aturdido. Hasta 0.85 se quedaba sin nada y cualquier golpe le entraba ×8,3: un Ko o un Hatsu cargado le quitaba más de un tercio de la vida.

**Medido en la CI** (`BossCheck`, versión `b33451a`). Un jugador de prueba juega los catorce combates con espada y Ten, con equipo
de diamante en la isla y de netherita a plena potencia. Tarda 0,35 s en reaccionar, corre lo que corre una persona y no usa Hatsus. «Vidas» es el daño total recibido partido por la vida
máxima; se cura entre golpes, así que mide lo que castiga cada jefe, no cuántas veces mueres.

| Jefe | Isla: duración · vidas · golpe mayor | Plena potencia: duración · vidas · golpe mayor |
|---|---|---|
| Illumi | 63 s · 0,7 · 8 % | 129 s · 3,4 · 11 % |
| Hisoka | 73 s · 1,7 · 8 % | 116 s · 5,4 · 17 % |
| Razor | 77 s · 0,3 · 9 % | 134 s · 1,0 · 11 % |
| Pouf | 92 s · 1,6 · 8 % | 144 s · 5,4 · 10 % |
| Uvogin | 122 s · 1,6 · 18 % | 182 s · 7,0 · 41 % |
| Neferpitou | 115 s · 2,1 · 16 % | 199 s · 8,2 · 21 % |
| Meruem | 174 s · 2,8 · 15 % | 205 s · 7,2 · 23 % |

- **Un golpe fuerte quieto delante** quita entre el 15 y el 20 % de la vida en Ten o Ren, y el 5–6 % en Ken.
- **Entre una pasada y otra** la duración cambia hasta un 20 % y las vidas algo más: son combates con azar. No ajustar nada por una sola.
- **Las cifras anteriores a esta versión no valen** a plena potencia: el jefe empezaba a pelear antes de que el terreno estuviera listo y
  hasta dos de cada tres golpes no le contaban. Ahora el combate espera, y la vida se ha vuelto a ajustar.
- **Illumi está vuelto a medir** en 0.85, tras arreglar lo que le entraba escondido en Zetsu.
- **Razor sale flojo** porque el jugador de prueba devuelve los balones muy bien. A una persona le costará más: es T55.

## 7. Examen de Cazador (`exam` en `NenConfig`, `HunterExam`, `story/ExamKit`)

| | Antes | Ahora (#346) |
|---|---|---|
| Rivales por oleada | 3, 4, 5 y 6 (18) | 2, 3, 4 y 5 (14) |
| Golpe, de la primera a la última | 2,5 → 5,5 | 2,5 → 4,3 |
| Descanso entre oleadas | 3 s | 10 s |
| Vida de cada rival | 14 → 26 | Igual |
| Netero | 120 de vida, 6 de golpe: aguantar 90 s o quitarle la mitad | Igual |

**Por qué.** Ponía «equilibrado para hierro» y nadie lo había medido. `ExamCheck` juega el Examen entero, sin esquivar. Veces que aprueba:

| Con qué va | Antes | Ahora |
|---|---|---|
| Cuero y espada de piedra | 0 de 6 | 0 de 6 |
| Hierro y escudo | 0 de 6 | 0 de 6 |
| Hierro, escudo y una manzana dorada | — | 2 de 6 |
| Hierro, escudo y dos | — | 5 de 6 |
| **Hierro, escudo y tres** | 0 de 3 | **6 de 6** (en otra pasada, 5) |
| Diamante, sin escudo | 1 de 6 | 6 de 6 |
| Diamante y escudo | 5 de 6 | 6 de 6 |
| Autómata con hierro, escudo, tres manzanas y ocho lingotes | — | 1 de 6 |
| Lo mismo con dieciséis lingotes, en cinco pasadas | — | 18 de 30 |
| Lo mismo con cinco manzanas | — | 2 de 6 |

**Qué se aconseja** (`exam.kit_*`): hierro entero, arma de hierro, escudo, ocho de comida y tres manzanas doradas. Con diamante, solo arma y comida. **A un autómata se le aconseja diamante**, y dieciséis lingotes en vez de comida: con hierro aprueba más o menos una de cada dos veces, y llevar más manzanas no lo arregla. Hasta ahora se le decía «vas bien».

`ExamCheck` falla si alguien a quien se le dice «vas bien» suspende más de la mitad, o si aprueba más de la mitad de quien «todavía no». Si se toca algo de la arena, mirar sus líneas `EXAMEN`.

## 8. Bestia Nen (`NenConfig`)
- Vida base 16 (+1.2/nivel) · daño base 4 (+0.15/nivel) · invocar 30 aura · mantenimiento 2/s.

## 9. Corazón Carmesí — arco del Inframundo (intermedio Examen→Greed Island)
Sindicato Nen (`ModWorldNpcs`), banda de poder ★1–★3.
| Enemigo | Nen | Rango | Nivel | Vida | Daño | Vel | Golpes de Ko / de espada para vencerlo |
|---|---|---|---|---|---|---|---|
| Miembro Púrpura | Enhancer | ★1 | 8 | 26 | 5 | 0.28 | 3 / 4 |
| Verdugo Púrpura | Emitter | ★1 | 8 | 24 | 5 | 0.28 | 3 / 4 |
| Forzado | Enhancer | ★1 | 5 | 18 | 7 | 0.33 | 2 / 3 |
| La Vena | Transmuter | ★2 | 20 | 40 | 6 | 0.36 | 4 / 9 |
| Polo el Carmesí | Conjurer | ★2 | 22 | 44 | 6 | 0.28 | 4 / 10 |
| Arteria Carmesí | Manipulator | ★2 | 23 | 48 | 7 | 0.30 | 4 / 11 |
| Corazón Escarlata | Specialist | ★3 | 39 | 68 | 9 | 0.30 | 6 / 31 |

Los golpes salen de las fórmulas del código con la config por defecto, jugador a su rango, con Ten y sin armadura.
**No están medidos en juego.** La del Verdugo es la del Miembro, que tiene casi la misma vida.

> **Historial.** Hasta 0.62 todos los NPC con Nen salían a **nivel 1**: se fijaba el nivel y `recalculate()` lo
> recalculaba con 0 de XP. El nivel se fija siempre a través de la XP (`NenProgression.xpForLevel`).

**Reglas de cada combate** (`story/underworld/`, sección `underworld` de la config). Los golpes de la tabla no las cuentan.

| Combate | Regla |
|---|---|
| Forzado | Pierde 1 de vida cada 1,5 s mientras pelea |
| Caravana (5) | El carretero tiene 100 de vida, recibe el 35 % y recupera el 30 % entre oleadas |
| Polo el Carmesí (7) | Con máquinas en pie recibe el 35 % y cura un 4 % por segundo · 120 s para romperlas |
| Nodos abiertos (9) | Reciben el 8 % hasta que usas el Ojo; con él, el doble. Hasta entonces no puedes morir |
| Corazón Escarlata (10) | Al 45 % vuelve al 75 % y alterna: 10 s abierto (recibe 35 %, pega ×1,3) y 8 s cerrado (recibe 160 %) |

**Ojo de Aura** (`aura_eye`): 20 s con aura máxima ×1,5 y coste ×0,5; 40 s sin regenerar; 300 s de reposo. Sin sellar, ×2 y
60 s. Solo suma el aura nueva: no rellena la que ya habías gastado.

**Premios.** Cada capítulo da 40 XP y 250 Jenny por su número (2.200 XP y 13.750 Jenny entre los diez), más 5.000 al final.

Sus técnicas suben su golpe en proporción (`foe_growth.fury`: el doble Potenciador y Especialista, ×1,8 Transmutador). Antes sumaban un
número fijo, que a un enemigo flojo le triplicaba el daño. `npc_nen_power_max` limita cuánto duran y cuánto frenan.

## 10. Atributos del Cazador (`HunterAttributes`)
Valor = entrenado (máx. 60) + puntos (máx. 40). El efecto es proporcional al valor; la tabla da el de 100.

| Atributo | Efecto a 100 |
|---|---|
| Fuerza | +30 % de daño cuerpo a cuerpo y Ko (no Hatsus) |
| Resistencia | +10 de vida · defensa de aura del 55 % al 100 % |
| Agilidad | +20 % de velocidad · +15 % de velocidad de golpe |
| Aura | +30 % de aura máxima |
| Control | −20 % de coste · +30 % de regeneración |
| Percepción | +50 % de alcance de En y duración de Gyo |

**Entrenar.** El punto n cuesta 4·n de esfuerzo: 60 puntos son 7.320. Con el tope de 240 por día de juego son 31 días como
mínimo por atributo; los primeros 10 puntos (220) caben en uno.

**Daño por golpe con Ten**, jugador a su rango y sin armadura (fórmulas del código, **no medido en juego**):

| Enemigo | Antes | Resistencia 0 | 50 | 100 |
|---|---|---|---|---|
| Miembro Púrpura (★1) | 4,6 | 7,2 | 5,9 | 4,6 |
| Forzado (★1) | — | 9,5 | 7,8 | 6,1 |
| La Vena (★2) | — | 8,8 | 6,2 | 3,7 |
| Polo el Carmesí (★2) | — | 9,0 | 6,4 | 3,8 |
| Arteria Carmesí (★2) | 4,5 | 10,7 | 7,6 | 4,5 |
| Corazón Escarlata (★3) | 2,9 | 14,4 | 8,6 | 2,9 |

La CI comprueba en servidor los extremos a nivel 39: un golpe de 10 se queda en 5,05 con Resistencia 0 y en 1 con 100.

**Veredicto** = tiempo en matarlo ÷ tiempo en que te mata, los dos con Ten, contando arma y armadura. Menos de 0,25 Pan
comido · 0,75 Favorable · 2 Reñido · 6 Peligroso · más, Huye. No cuenta tus Hatsus ni las curas: peca de prudente.

## 11. Isla de Pórpora (`island` en `NenConfig`)
Los enemigos son los mismos en toda la isla; la zona les pone nivel, vida, daño y Jenny.

| Zona | Nivel | Vida | Daño | Jenny | Ko para tumbarlo | Golpe con Ten: Resistencia 0 / 40 / 80 |
|---|---|---|---|---|---|---|
| Pradera | 30 | ×0,6 | ×0,45 | 40 | 3–5 | 9,0 / 6,1 / 3,2 |
| Bosque | 34 | ×0,7 | ×0,5 | 60 | 4–5 | 10,6 / 7,2 / 3,8 |
| Sierra | 38 | ×0,8 | ×0,55 | 85 | 4–5 | 12,2 / 8,3 / 4,4 |
| Costa | 42 | ×0,9 | ×0,62 | 115 | 4–6 | 14,4 / 9,8 / 5,1 |
| Pantano | 46 | ×1 | ×0,7 | 150 | 4–6 | 16,9 / 11,5 / 6,1 |
| Altiplano | 50 | ×1,1 | ×0,8 | 200 | 4–6 | 20,2 / 13,7 / 7,2 |

Calculado con las fórmulas del código (**no medido en juego**) para un jugador de nivel 45 a 84 sin armadura, con 28 de vida
más la de su Resistencia. El golpe es el del Centinela, el que más pega; el Ko, de Espectro a Centinela con Fuerza 30.

**Entrenamientos** (bronce / plata / oro): 50 / 100 / 150 de esfuerzo fuera del tope diario, y 200 / 400 / 700 Jenny, un 25 %
más por cada zona. Las marcas:

| | Bronce | Plata | Oro |
|---|---|---|---|
| Carrera (337 bloques) | 90 s | 72 s | 58 s |
| Ecos (100 s) | 4 | 6 | 8 |
| Rocas (60 s) | 6 | 9 | 12 |
| Balonazos (60 s), aguante que queda | 1 % | 35 % | 65 % |
| Faroles (120 s), aura que queda | 1 % | 25 % | 45 % |
| Viento (40 s), segundos con Ren | 12 | 20 | 27 |

El oro de la carrera pide ir a saltos: corriendo sin saltar son unos 60 s.

**Dinero.** Entra por enemigos (40–200), entrenamientos (hasta 700–1.575 por zona y día) y contratos de la isla (los del
tablón ×1,25: 3.437 Jenny a ★3 por seis enemigos). Sale por cartas (150–2.000), viajes (200) y las tiendas de siempre. Naipe
recompra las cartas a una cuarta parte, así que nunca se gana dinero comprando y vendiendo; la CI lo comprueba.

## 12. Cartas (`cards` en `NenConfig`)
41 cartas, de rareza G a SS. Cuanto más rara, menos sale al azar (pesos de G a SS: 100, 80, 60, 40, 25, 15, 8, 3, 1; las de jefe no salen).

- **Contra un jefe, dos por combate** (`per_boss_fight`), sin contar las de adorno.
- **Vencer a un jefe da dos** (`boss_reward`). Naipe vende las de rareza C o peor; las A y B solo salen de jefes y del Gacha.
- **Las que cambian un combate**: Muro (para un golpe, 60 s), Espejo (devuelve el 40 % durante 10 s), Aliento (toda la vida),
  Fénix (te levanta con media vida, una vez, 5 min) y Guardián Prestado (60 s).
- **Recarga** (`cards.recharge`), por carta y no para todas a la vez. De G a SS: 15 s, 1, 2, 3, 5, 8, 12, 15 y 20 min. El Espejo dura
  10 s y tarda 8 min. Las de jefe no recargan.
- **Una carta no sustituye a un Hatsu**: se gasta, y no hay ninguna que haga daño directo.

## 13. Enemigos corrientes (`FoeGrowth`, `foe_growth` en `NenConfig`)
Suben **un nivel por cada cinco tuyos** desde que empiezan a salir. Su vida crece con `nivel^0,4`: deprisa al principio y luego casi nada,
así que tu fuerza los deja atrás. Se miden al empezar la pelea, y al renacer vuelven a empezar.

**Los que nacen con Nen y salen sueltos van aparte** (`foe_growth.loose`, desde #366): **dos niveles por cada cinco tuyos**, ×1,1 de vida, ×1,2 de
golpe y solo la mitad de su Ten perdonada. Es la curva D de [`PROPUESTA-DIFICULTAD.md`](docs/PROPUESTA-DIFICULTAD.md), la que eligió el autor. Los cinco nuevos llevan
su propio ritmo (`foe_growth.own`): 0,4 niveles por cada uno tuyo Yango Sergon (el que despierta contigo), y 0,5 los demás.

**Los que salen sueltos, en cuentas** (`curva.py`; 🔀 sin medir en la CI): golpes de espada que aguantan · parte de tu vida que quita uno suyo. Tú, en Ten y
con los seis atributos a tu nivel: hierro hasta el 12, diamante hasta el 39 y netherita después, sin encantar.

| Enemigo | Su nivel | Tú 1 | Tú 12 | Tú 23 | Tú 39 | Tú 62 | Tú 100 |
|---|---|---|---|---|---|---|---|
| Delincuente con Nen | 3 → 43 | 4 · 12,1 % | 6 · 12,0 % | 5 · 6,2 % | 6 · 5,5 % | 5 · 5,9 % | 7 · 6,3 % |
| Yango Sergon | 10 → 50 | 2 · 8,7 % | 3 · 18,6 % | 3 · 7,6 % | 3 · 6,2 % | 4 · 6,2 % | 3 · 6,1 % |
| Asesino a Sueldo | 11 → 46 | — | 6 · 11,4 % | 6 · 5,2 % | 5 · 4,7 % | 7 · 4,7 % | 6 · 4,7 % |
| Miembro Púrpura | 8 → 43 | — | 5 · 13,4 % | 4 · 6,1 % | 5 · 5,8 % | 4 · 6,1 % | 5 · 6,2 % |
| Sargento Escarlata | 15 → 59 | — | 8 · 12,3 % | 6 · 5,9 % | 6 · 5,1 % | 7 · 5,3 % | 6 · 5,4 % |
| Cazador Renegado | 21 → 52 | — | — | 8 · 6,5 % | 7 · 5,3 % | 9 · 5,3 % | 8 · 5,0 % |
| Mercenario de Élite | 23 → 54 | — | — | 9 · 7,8 % | 8 · 6,2 % | 10 · 6,2 % | 9 · 5,7 % |
| Krust Goldon, sin el escudo | 23 → 62 | — | — | 8 · 9,3 % | 11 · 8,0 % | 9 · 8,3 % | 8 · 8,3 % |
| Guardia Real | 38 → 62 | — | — | — | 16 · 7,4 % | 12 · 6,7 % | 10 · 5,9 % |
| Denkonito | 36 → 67 | — | — | — | 17 · 6,0 % | 13 · 6,0 % | 11 · 5,8 % |
| Pirs Sitto | 36 → 67 | — | — | — | 13 · 5,3 % | 11 · 5,3 % | 9 · 5,1 % |

- **El escudo** aguanta el 40 % de su vida máxima, cubre 140 grados y gira 3 por tick. Roto, 16 ticks parado y 60 al descubierto (`knacks.shield`).
- **Despertar** son 24 ticks sin defensa (`knacks.wakes`). **El rastro** se sigue hasta 48 bloques, y se pierde con 60 ticks de Zetsu lejos o a cubierto (`knacks.chase`).
- **Dan 1 de experiencia por nivel suyo**; los demás, 0,5.
- **La calle se retira:** de los Matones, Mafiosos y Guardias sueltos deja de salir el 25 % con ★1, el 50 % con ★2 y el 75 % desde ★3 (`spawn.street_fade`).
- **Una pelea entera** la mide `LooseTests` en las líneas `SUELTO`: cuánto dura y qué parte de la vida quita. Todavía no ha pasado por la CI.

**Los de la calle en cualquier sitio, y los demás cuando los pone un campamento, un suceso o una trama. Medido en la CI** (líneas `ENEMIGO` de antes de #366), con lo mismo:

| Enemigo | Su nivel | Tú 1 | Tú 12 | Tú 23 | Tú 39 | Tú 62 | Tú 100 |
|---|---|---|---|---|---|---|---|
| Matón Callejero | 1 → 21 | 2 · 4,6 % | 2 · 3,3 % | 2 · 1,7 % | 2 · 1,4 % | 2 · 2,8 % | 1 · 2,7 % |
| Mafioso Armado | 2 → 22 | 2 · 3,7 % | 2 · 2,6 % | 2 · 1,4 % | 1 · 1,1 % | 1 · 2,2 % | 1 · 2,0 % |
| Guardia de la Mafia | 4 → 24 | 3 · 8,2 % | 2 · 5,5 % | 2 · 2,5 % | 2 · 4,4 % | 2 · 3,9 % | 1 · 3,6 % |
| Jefe Mafioso | 8 → 28 | 8 · 16,8 % | 6 · 10,7 % | 5 · 9,2 % | 4 · 7,3 % | 4 · 6,2 % | 3 · 5,4 % |
| Delincuente con Nen | 3 → 23 | 4 · 10,1 % | 4 · 7,3 % | 3 · 3,4 % | 3 · 2,9 % | 2 · 2,6 % | 2 · 2,4 % |
| Asesino a Sueldo | 11 → 29 | — | 5 · 9,1 % | 4 · 3,8 % | 3 · 2,8 % | 3 · 2,5 % | 2 · 2,2 % |
| Miembro Púrpura | 8 → 26 | — | 4 · 10,6 % | 3 · 4,4 % | 3 · 3,3 % | 2 · 3,1 % | 2 · 2,8 % |
| Cazador Renegado | 21 → 36 | — | — | 7 · 5,4 % | 6 · 3,8 % | 5 · 3,3 % | 4 · 2,5 % |
| Mercenario de Élite | 23 → 38 | — | — | 8 · 6,5 % | 7 · 4,5 % | 5 · 3,8 % | 5 · 2,9 % |
| Guardia Real | 38 → 50 | — | — | — | 15 · 6,1 % | 11 · 4,9 % | 9 · 3,6 % |

- **El Nen** lo despiertan al nivel 12 suyo (`awaken_level`): el Matón, cuando tú llegas al 54.
- **La regla**: los de la calle caen de un golpe a nivel 100, y los sueltos que nacen con Nen aguantan de 5 a 10. `FoeTests` falla si se rompe.
- **En Pórpora manda la zona** (§11): solo crecen para quien le saca más de 20 niveles.
- No crecen los de la historia ni los de un combate de jefe.
- Los números de partida están en `ModWorldNpcs` y son los que tiene a su nivel de salida.
- La tabla mide los golpes que llegan. A quien les saca más de 25 niveles, además, no le llegan todos: los reflejos, en §41.

## 14. Ritmo de la progresión
Llegar a nivel 100 pide 39.204 de experiencia; a ★1, 484.

| De dónde sale | Antes | Ahora |
|---|---|---|
| Daño de Nen, como mucho | 480 por minuto | 120 por minuto |
| Coliseo entero, hasta el piso 251 | ≈323.000 | ≈36.600 |
| Lanzar un Hatsu | siempre | solo en combate |
| Estrella de misiones | 2.000 fijos | 25 % de lo que separa tu rango del siguiente, tope 2.000 |
| Entrega y exploración | sin espera | una cada 10 min |
| Sparring | cada 30 s | cada minuto |
| Vencer a un enemigo del mod | fijo | + medio punto por nivel suyo |

**Pruebas de estrella** (`nen/system/StarTrials`, sección `star_trials`; #319). La experiencia se gana siempre: lo que espera es la estrella.

| | ★2 | ★3 | Segunda vida (solo ★3) |
|---|---|---|---|
| Clan | Fundarlo y que Mauro se quede | 4 de sus trucos | — |
| Caza | 5 especies | 10 especies | 1 presa de nivel 25 o más, con una pieza **B** |
| Instructor | 2 técnicas del mismo, 40 usos en combate | 3 técnicas, 80 usos | 1 técnica, 40 usos |
| Coliseo | Piso 5 | Piso 15 | Piso 20 |

- Una técnica que tarda mucho en recargar pide menos usos, nunca menos de 10. `StarTests` comprueba que ninguna pida más de 25 minutos de recargas.
- **La prueba cede** (`yield`, 0,25): por cada cuarto de experiencia de más se perdona una de las cosas que falten. En ★2, con 2.500, 3.000 y 3.500; en ★3, con 7.500, 9.000, 10.500 y 12.000.
  Fundar el clan no se perdona.
- Desde la tercera vida no hay pruebas. Quien ya tenía la estrella la conserva.
- **La segunda vida** acaba en ★4: de 33.038 de experiencia pasa a 8.038. La primera pide 13.924 hasta el Palacio: de 2,4 veces a 0,6.
- **La estrella de misiones** da el 10 % del tramo de ★1 a ★3, no el 25 %.
- **El ritmo del mundo** (`Pace`): Lento, experiencia ×0,7 y pruebas ×1,5. Rápido, ×1,6 y ×0,5.

**Rivales del Coliseo** (`HeavensArena`, sección `arena`). Son un duelo de entrenamiento con vida ×3,4 y golpe ×0,3, y encima lo que suma el piso: +4 % de vida y +2 % de golpe por cada uno. Desde el piso 20, cada piso cuenta 0,15 (§48).
Aguantan el 70 % de los empujones (`knockback_resist`). Antes no aguantaban ninguno: con la espada salían volando a cada golpe, no llegaban a tocarte y caían en 4 a 7 segundos con tu vida
intacta. Lo que pasa de 1.024 de vida, el tope de Minecraft, se resta de los golpes, como en los jefes. `ColiseumCheck` juega los pisos 1, 5, 10, 15 y 20, y nueve de los de arriba: líneas `COLISEO` de la CI.

| Piso | Nivel de quien pelea | Dura | Su golpe mayor quita | Acabas con | Vida del rival | Jenny |
|---|---|---|---|---|---|---|
| 1 | 12 | 7 s | 5 % | 90 % | 332 | 75 |
| 5 | 18 | 8 s | 4 % | 91 % | 456 | 175 |
| 10 | 23 | 11 s | 4 % | 94 % | 826 | 300 |
| 15 | 30 | 12 s | 3 % | 95 % | 1.056 | 425 |
| 20 | 39 | 13 s | 3 % | 86 % | 1.350 | 550 |

Medido en la CI con un jugador simulado que no esquiva ni usa Hatsus. ⚠️ **Es de antes de [la escala](#46-lo-que-pesa-cada-cosa-en-una-pelea-nensystemweight-sección-weight-de-nenconfig), con vida ×2:** hay que repetirlo. Los pisos cansan, pero no asustan: si jugando saben a poco, sube `dmg_base`.

Son los topes que salen del código. **Cuánto se tarda de verdad está sin medir**: depende de cómo juegue cada uno (T69).

**Partidas que ya existían** (`BalanceUpdate`): al arrancar, cada número que siga en su valor de fábrica anterior pasa al nuevo. Lo que hayas
cambiado a mano se respeta. La primera vez no hay con qué comparar: se ponen todos al día y el archivo viejo queda como `.anterior`.

## 15. La caza (`hunt/`, sección `hunt` en `NenConfig`)
**La letra de una pieza.** El techo lo pone el nivel de la presa: hasta 9, D · 10, C · 25, B · 45, A · 65, S · 85, SS. Luego
`nota = pulso × (1 − 0,6 × parte de la vida quitada con lo que la estropea)`: desde 0,88 sale el techo; desde 0,68, una menos; desde 0,45, dos; desde
0,20, tres. Por debajo, se pierde.

| Presa de techo A, con un pulso perfecto | Piel | Colmillo | Núcleo |
|---|---|---|---|
| A puño | A | D | A si no te vio venir; si no, B |
| A espada | D | A | igual |
| Con un arma de caza de filo | B | A | igual |
| Con Hatsus de aura pura (Bola, Onda…) | A | A | D |

- **Un arma de caza** deja limpio el 60 % de su daño (`weapon_clean`).
- **Que te viera venir** cuenta como un 45 % estropeado para el núcleo y el aura.
- **Los minijuegos**, medidos en la CI con 25 partidas por nivel: quien juega perfecto saca 94 o más; quien no toca nada, 3 como mucho.

**Las seis alfas.** Su nivel es el tuyo menos 10, sin bajar del de su zona. Medido en la CI (`HuntTests`, líneas `ALFA`) como en §13: golpes de espada que
aguantan · parte de tu vida que quita uno suyo. Sus ataques especiales pegan entre ×0,8 y ×1,5 de eso, y todos avisan en el suelo.

| Alfa | Su nivel | Tú 30 | Tú 45 | Tú 60 | Tú 80 | Tú 100 |
|---|---|---|---|---|---|---|
| Cucaracha de Fuego (Pradera) | 30 → 90 | 30 · 10,0 % | 27 · 8,9 % | 28 · 9,3 % | 26 · 8,5 % | 27 · 10,0 % |
| Lobo Hueco (Bosque) | 34 → 90 | 29 · 11,5 % | 25 · 9,4 % | 25 · 9,8 % | 23 · 9,0 % | 24 · 10,5 % |
| Tigre Blanco (Sierra) | 38 → 90 | 34 · 13,7 % | 28 · 11,0 % | 28 · 10,7 % | 26 · 9,8 % | 27 · 11,5 % |
| Tortuga de Guerra (Costa) | 42 → 90 | 47 · 12,2 % | 40 · 9,8 % | 38 · 8,9 % | 35 · 8,1 % | 36 · 9,5 % |
| Acechador (Pantano) | 46 → 90 | 35 · 14,6 % | 30 · 11,7 % | 27 · 9,8 % | 25 · 9,0 % | 25 · 10,5 % |
| Gusano Reptante (Altiplano) | 50 → 90 | 44 · 16,5 % | 37 · 13,2 % | 32 · 10,3 % | 30 · 9,4 % | 30 · 11,0 % |

Cuentan solo la espada: con Ko y Hatsus duran menos, aunque los Hatsus tienen un tope (§46). Quien llega pronto a una zona del fondo encuentra una pelea larga, y es a propósito.

**El equipo.** La letra es la peor de las piezas; de A en adelante gasta además el objeto único de una alfa. En el Mercado Negro cuestan de 2.500 a 4.000
Jenny, y cualquier comerciante los compra por 300.

| Armadura entera | D | C | B | A | S | SS |
|---|---|---|---|---|---|---|
| Defensa (la de netherita es 20) | 10 | 14 | 17 | 20 | 21 | 23 |
| Dureza por pieza (la de netherita, 3) | 0 | 0 | 1 | 2 | 3 | 3,5 |
| Fiera: daño de los golpes | 2,4 % | 4,8 % | 7,2 % | 10,4 % | 13,1 % | 16 % |
| Escama: resistencia al empuje | 0,09 | 0,18 | 0,27 | 0,39 | 0,49 | 0,6 |
| Seda: velocidad | 2,4 % | 4,8 % | 7,2 % | 10,4 % | 13,1 % | 16 % |
| Espectro: aura máxima | 3 % | 6 % | 9 % | 13 % | 16,4 % | 20 % |

| Arma (golpes por segundo) | D | C | B | A | S | SS |
|---|---|---|---|---|---|---|
| Daga de Colmillo (2,0) | 4 | 4,5 | 5,5 | 6,5 | 7,25 | 8 |
| Hoja de Garra (1,6) | 5 | 6 | 7 | 8 | 9 | 10 |
| Lanza de Cuerno (1,2, un bloque más lejos) | 6 | 7 | 8,5 | 9,5 | 10,5 | 12 |

- La espada de netherita pega 8 a 1,6: **la alcanza la letra A** y la pasan la S y la SS.
- **La Fiera no multiplica los Hatsus**: solo el golpe de tu mano, y Lanzamiento Guiado, que pega con tu arma.
- **Tras renacer** pide estrellas: C ★1, B ★2, A ★3, S ★4 y SS ★5. La D, ninguna.

**Lo que da cazar**: experiencia por pieza (2, 4, 8, 16, 30, 50, de D a SS), Jenny de una bolsa (20, 50, 120, 250, 500, 900) y reputación por una insignia
(1, 2, 4, 7, 10, 15). Estudiar da un punto de ficha por alfa o coloso y otro por cada tres especies corrientes: **27 como mucho**.

## 16. Los minerales del renacer (`prestige/`, sección `prestige` en `NenConfig`)
**Volver a renacer** pide los siete jefes vencidos otra vez, ★5 (40.000 de experiencia) y una pieza: A, S, S y SS, siempre de una especie que no se haya
ofrecido. Por el techo de §15, una A sale de presas de nivel 45, una S de 65 y una SS de 85.

**Cuánto hay.** Medio mundo tiene veta (`vein_chance` 0,5 por trozo de 16×16), y cada una da de 3 a 5. **Cuánto se gasta**: 12, 12, 16, 16 y 20 en los dos
objetos de cada mineral, y 2 por grado y pieza en el temple. Un equipo entero (cuatro armaduras y un arma) son 10 más de cada uno. Entre 6 y 8 vetas por mineral.

**El temple** multiplica todos los números de la pieza: ×1,05 por grado, **×1,25 a +5** (medido en la CI, líneas `TEMPLE`).

| Equipo entero de letra SS | +0 | +5 |
|---|---|---|
| Defensa (Minecraft no pasa de 30) | 23 | 28,8 |
| Fiera, daño de los golpes | 16 % | 20 % |
| Espectro, aura máxima | 20 % | 25 % |
| Hoja de Garra, daño | 10 | 12,5 |

Los porcentajes de Fiera multiplican el golpe de la mano, igual que en §15: no tocan los Hatsus.

**Los objetos no dan fuerza, dan comodidad.** Los que podrían pasarse tienen freno:

| Objeto | Freno |
|---|---|
| Faja de viales | Por debajo del 20 % de aura, un vial devuelve el 25 % del máximo cada 45 s. Los viales hay que fabricarlos |
| Baliza de eco | Un viaje cada 5 minutos. Ni en combate, ni entrenando, ni en Greed Island, ni a una zona cerrada |
| Memoria de combate | 5 s entre cambios. Las recargas de los Hatsus siguen contando: no se lanza dos veces el mismo |
| Fragua de bolsillo | Un punto de reparación cada 6 s. Con Toque de seda no funde |
| Mano del origen | No se usa en combate |

## 17. El tercer acto (`expedition/`, sección `expedition` en `NenConfig`)

**Pórpora te recuerda**: vida y daño de enemigos y jefes ×(1 + 0,10 por renacer). En la tercera vuelta, ×1,2. Va encima de `FoeGrowth` (§13) y de los números de §6.

**La semilla**: cada riego cuesta el 15 % del aura máxima y espera 20 s; son cinco, así que un árbol tarda minuto y medio. Un fruto devuelve el 35 % del aura cada
60 s: menos que un vial, y no se fabrica.

**El aire** sin el fruto: se aguanta la mitad que bajo el agua (7,5 s) y luego quita un 10 % de la vida máxima por segundo. Unos 17 s de margen en total.

**Cada distrito aprieta más que el anterior.** Sin su técnica, la presión se llena; llena, quita un 4 % de vida y un 5 % de aura por segundo, y **la postura no la
frena**: si no, Ken serviría para todos. Con la técnica se vacía en 12 s.

| Distrito | Técnica | Se llena en | Cada sello |
|---|---|---|---|
| El Umbral | Ten | 120 s | 10 s |
| Tierra Roja | Ren | 105 s | 12 s |
| Dunas de Hueso | Zetsu | 95 s | 14 s |
| Selva Muda | Gyo | 85 s | 16 s, que se paran mientras se recarga |
| La Grieta | Ken | 75 s | 18 s |
| Blanco Sin Fin | Ryu | 65 s | 20 s |

**Las guaridas** miden reacción, no nivel: el daño es una parte de tu vida máxima, así que ni sobra ni falta por llevar mejor equipo. Un golpe entero es fallar la
técnica que piden; las marcas del suelo quitan la mitad.

| Guarida | Dura | Un golpe entero, antes de tu defensa |
|---|---|---|
| Brion | 70 s | 42 % (antes, 30) |
| Hellbell | 75 s | 48 % (34) |
| Ai | 80 s | 50 % (38) |
| Pap | 85 s | 56 % (42) |
| Zobae | 95 s | 60 % (46) |

Subidos el 2027-01-01 (§44). **Lo medido de aquí abajo y de §22 y §24 es de antes.**

Jugadas en el servidor de pruebas (`ExpeditionCheck`), una vez sin moverse y otra reaccionando a lo que avisa:

| Guarida | Sin moverse | Reaccionando |
|---|---|---|
| Brion | pierde en 44 s, 16 golpes | gana, 0 golpes |
| Hellbell | pierde en 62 s, 14 golpes | gana, 0 golpes |
| Ai | pierde en 42 s, 11 golpes | gana, 0 golpes |
| Pap | pierde en 28 s, 11 golpes | gana, 0 golpes |
| Zobae | pierde en 102 s, 28 golpes: levanta dos veces a quien cae | gana, 0 golpes |

Todo se puede esquivar, y nadie gana quedándose quieto. Una persona fallará algo: ahí está la dificultad, y es lo que falta por ver jugando (T104).

**Premio** por liberar: 2.500 de experiencia y 400 Jenny por el número del distrito. Los seis suman 52.500. Quien llega
con nivel 60 sube a 65, 74, 86, 99 y 100: el quinto distrito ya lo deja en lo más alto.

## 18. Instructores (`mentor/`, secciones `phone` y `bond` en `NenConfig`)

El vínculo va de 0 a 100. Todo es una vez al día con cada instructor, así que se sube volviendo, no repitiendo.

| Qué | Vínculo |
|---|---|
| Lección de bronce, plata u oro | 4, 6 u 8 |
| Duelo ganado o perdido | 5 o 2 |
| Regalo: oro, esmeralda, diamante, netherita | 1, 2, 3, 6 |
| Lo que más le gusta | 5 |
| Pasar su prueba | 11, una sola vez. Con una lección de bronce son 15 justos: lo que pide la segunda técnica |
| Aprender una técnica suya | 5 |

| Técnica de su rama | Usos de la primera | Vínculo |
|---|---|---|
| Segunda, tercera y cuarta | 20, 40 y 60 | 15, 30 y 45 |

La cuarta es la de MO3, y la tienen ocho. Con 18 de vínculo al día como mucho, el 45 son unos tres días de juego con esa persona. Las gemas, los fragmentos y la estrella van por el rango de la técnica, no por el de quien la enseña.

| Trato | Desde | Qué da |
|---|---|---|
| Trato y Enseñanza | 10 y 25 | Te presenta a un colega de su rango |
| Confianza | 50 | Netero te abre el rango siguiente o te presenta a alguien más, y sus técnicas cuestan un 10 % menos de aura |
| Amistad | 80 | Y se recargan un 10 % antes |

**Lo que cobra Illumi** por su prueba: 2.000 Jenny (hasta #361, 5.000). Un encargo sin estrella paga 500 y cinco monedas de 100: son dos encargos cambiando las monedas en la Cámara Acorazada, o cuatro sin cambiarlas.

Haciéndolo todo bien cada día son 18: Amistad en unos cinco días de juego con uno solo, y nadie puede tener a los dieciocho a la vez sin dedicarse a ello.

**Experiencia de una lección**: 3, 5 u 8 % de lo que pide tu nivel, y solo las dos primeras del día. Como mucho, un nivel cada seis o siete días: es un empujón, no la
forma de subir. Matar a un instructor ya no existe: hinca la rodilla y no da nada.

**Las lecciones**, 30 segundos cada una, jugadas en el servidor de pruebas (líneas `LECCION`) por alguien que lo hace bien y por alguien que no se mueve:

| Lección | Bronce, plata y oro | Jugada | Sin moverse |
|---|---|---|---|
| Golpes | 16, 25, 34 | 46 | 0 |
| Aguante | 20, 25, 29 | 29 | 9 |
| Pilla | 6, 10, 15 | 18 a 23 | 0 |
| Posturas | 6, 8, 10 | 10 | 0 |
| Descarga | 9, 14, 20 | 26 | 0 |
| Sombras | 4, 6, 8 | 7 | 0 |
| Lo que no ves | 8, 12, 16 | 18 a 21 | 0 |

**Recién salido del Examen** (nivel 1, sin ninguna postura) las seis primeras lecciones se tienen que poder aprobar. La CI las juega así y falla si alguna no llega a bronce: líneas `LECCION … novato`. En Posturas, a quien sabe pocas se le pide
también encender y apagar el aura, y como ya sabe qué viene, el tiempo se acorta antes: 5 ticks menos cada vez, en vez de 3.

Quedarse quieto no da nada en ninguna. El oro se alcanza en seis; en Sombras, quien prueba se queda en plata. Falta ver cómo le sale a una persona (T110).

## 19. Tu clan (`company/`, sección `own_clan` en `NenConfig`)

Fundarlo pide **★1** y **4.000 Jenny** (hasta #318, 2 renaceres y 250.000). Con todo lo que se gana en la primera vida, unos 60.000, sobra. No da fuerza a quien juega: solo cosas que ya se consiguen jugando, más despacio. Un día del
clan son 20 minutos conectado.

**Lo que paga un encargo**, a repartir con quien va, y lo que tiene que sumar el grupo en sus dos atributos para ir justo:

| Quién lo dirige | Encargo | Suma | Minutos | Jenny |
|---|---|---|---|---|
| Cualquiera | Paquete, cola, gato, mudanza | 14 a 16 | 10 a 12 | 220 a 260 |
| ★0 | Caravana, desaparecido | 26 | 18 | 500 |
| ★1 | Mensajero, escolta | 42 | 24 | 850 |
| ★2 | Guarida, bestia | 58 | 32 | 1.300 |
| ★3 | Subasta, ruinas | 76 | 40 | 1.700 |
| ★4 | Alfa, taller | 94 | 50 | 2.600 |
| ★3 a ★5 | Las seis expediciones al Continente | 84 a 126 | 60 a 120 | 2.800 a 8.000 |

**Sin dinero o sin comida se rinde la mitad**, nunca nada. En cuanto entra dinero se cobra y se vuelve a lo de siempre.

**Reclutar:** si tienes lo que pide, gratis. Lo que falte se compensa con 2.500 Jenny cada cosa. Buscar a otra gente es gratis una vez al día; las
demás, 1.000.

**Sesenta días jugados en el servidor de pruebas.** Un día del clan son 20 minutos conectado: sesenta, unas 20 horas. Primero, alguien que **solo pulsa el
botón de la guía** y no pone dinero, con tres semillas (líneas `CLAN guía`):

| Día | Nivel | Gente | Mejor cazador | Qué hay |
|---|---|---|---|---|
| 10 | 2 a 3 | 4 a 6 | — | Sede, huerto y una o dos casas |
| 30 | 4 a 5 | 6 | — | Mina y mercado; en una, ya el dojo |
| 60 | 7 | 10 | ★1 | Dojo, aserradero, fragua, cuatro casas y, en dos, la enfermería |

En las tres, **cero días** sin comer o sin cobrar.

Después, alguien que decide por su cuenta y regala dinero a la caja los diez primeros días (líneas `CLAN`), con dos semillas. El neto diario ya lleva los
jornales descontados, pero no las obras ni los exámenes:

| Regalo al día | Nivel | Gente | Mejor cazador | Neto al día | Jornales |
|---|---|---|---|---|---|
| Nada | 6 | 4 | ★1 | 510 a 590 | 240 |
| 3.000 | 7 a 8 | 8 a 9 | ★3 | 490 a 1.240 | 470 a 550 |
| 8.000 | 7 a 8 | 11 a 12 | ★3 | 450 a 670 | 650 a 750 |

- **Nunca quiebra**, ni sin regalarle nada. Y seguir la guía sale mejor que ir por libre sin poner dinero.
- **No es un negocio.** Ni en el mejor caso pasa de 1.240 al día, y un solo encargo tuyo a ★5 da unos 7.000. Los 4.000 de fundarlo vuelven en unas horas de juego.
- El dinero regalado compra **tiempo**: con 80.000 en total, a los 20 días ya son 9.
- Ninguna de las nueve partidas llegó a las expediciones de ★4 y ★5 en sesenta días. Es la meta larga.

**Mauro** (`company/Huntmaster`, claves `huntmaster_*`; #319). Compra hasta 20 piezas por día del clan, y cada nivel de su pabellón paga un 15 % más:

| Pieza | D | C | B | A | S | SS |
|---|---|---|---|---|---|---|
| Jenny | 8 | 25 | 70 | 200 | 500 | 1.200 |

Una presa corriente da piezas D y C: vender el tope del día deja entre 160 y 500 Jenny, menos que un encargo.

Falta ver cómo se siente jugando.

## 20. Lo Olvidado (`nameless/`, sección `nameless` en `NenConfig`)

Pide **3 renaceres** y **nivel 100**. Nada de lo que da pega más fuerte.

**Un eco** tiene siempre nivel 100. Su vida es 40 y su golpe 8, por lo que valga su clase (de 0,8 a 1,5), y crecen con la hondura:

| Por hondura | Vida | Golpe |
|---|---|---|
| Eco | +11 %, sin tope | +5 %, hasta la 30 |
| Alfa de una cacería | +10 % | +2 %, hasta la 30 |
| Jefe de un recuerdo | +10 % | +3 %, hasta la 30 |

El golpe parece poco y no lo es. A nivel 100 se multiplica por 5,4 antes de llegar a quien lo recibe, y la armadura cede cuanto más
grande es el impacto: el doble de golpe quita el triple. Con 17, que fue la primera cifra, un eco de la llegada tumbaba de uno. Por eso
también se queda en la mitad la furia con la que los de su tipo pegan el doble.

**La Fila** usa a los siete jefes a máximo poder con el 80 % de su vida. Entre combate y combate se recupera un 34 % de la vida. Sin fin, cada uno tiene un
12 % más de vida y un 6 % más de golpe que el anterior (el golpe, hasta el vigésimo). Oro por debajo de 8:00 y plata por debajo de 12:00.

| Ceniza | Cuánta |
|---|---|
| Un eco | 2 + la mitad de la hondura; un eco mayor, por cuatro |
| La racha | +1 % por eco sin caer, hasta +50 % |
| Cerrar una grieta | 15 + 3 por hondura, y una carta |
| Un jefe de la Fila | 18; en la torcida, 27; sin fin, un sexto más por cada uno |
| Primera vez que se gana una medalla | 40 por medalla |

Cuesta de 45 (una carta) a 900 (el aura sin luz). Todos los títulos y colores que se compran suman 6.350.

**Medido en servidor**, con alguien a nivel 100, netherita y los atributos a 70, que solo usa la espada, no sale de Ten y no esquiva nada:

| Tres ecos a hondura | Tiempo | Golpes por eco | Vidas que quitan | Mayor golpe |
|---|---|---|---|---|
| 1 | 13 s | 8 | 0,7 | 10 % |
| 5 | 19 s | 11 | 1,4 | 12 % |
| 10 | 25 s | 15 | 2,3 | 15 % |
| 20 | 38 s | 23 | 4,7 | 20 % |

| Grieta | Hondura | Tiempo | Vidas que quita |
|---|---|---|---|
| Oleadas | 1 | 63 s | 3,0 |
| Cacería | 1 | 15 s | 1,6 |
| Círculo | 1 | 51 s | 1,5 |
| Recuerdo (Razor) | 3 | 100 s | 0,5 |

La Fila entera, así y sin haber entrenado ningún atributo, sale entre 11 y 15 minutos según los favores: plata o bronce. El oro pide usar lo que
se tiene. Uvogin sigue siendo quien más pega: su golpe grande quita un 70 % a quien no ha entrenado Resistencia.

## 21. Recordar, abrirse y lo que deja cada renacer (`nen/innate/Recall`, `prestige/Keepsake`)
Hasta el 2027-01-01 se ganaba una habilidad nata. Ya no hay: cada renacer da una de estas dos cosas, y ninguna sube el daño.

| Qué se elige | Qué cambia | Hasta dónde |
|---|---|---|
| **Recordar** un Hatsu | Se sabe desde su estrella (al momento, ★2 o ★3), con los usos que tenía | Uno por renacer |
| **Abrirse** a un tipo vecino | Lanzar sus Hatsus cuesta ×1 en vez de ×1,5 | Dos tipos, que son los vecinos que hay |

- **Lo recordado no salta el rango.** Un Hatsu de Maestro no responde hasta ★3, que es cuando se puede aprender. Lo que ahorra es encontrar a quien lo enseña y volver a dominarlo.
- **El tipo abierto no cambia** lo que cuesta aprender, ni a quién se alcanza, ni la distancia en el Creador.
- **El segundo uso de Shu** solo entra en herramientas. En espada, arco, tridente y maza sumaría daño, y por eso no está.
- Todo lo demás que deja un renacer es aspecto.

## 22. Ciencia Quimera (`quimera/`, `expedition/Offering`)
Todo está en la sección `quimera` de la configuración. Son de partida.

| Qué | Cifra |
|---|---|
| Preparado / venda | 5 min / 3 min, y uno a la vez |
| Pan de Aura | +25 % de esfuerzo. El tope diario es el de siempre: llega antes, no más lejos |
| Lente de plata | +50 % de alcance del En |
| Té de jazmín | Meditar ×2, con el mismo tope diario |
| Gominola | 2 usos de Shu por cada uno |
| Venda | Un paso menos en el hexágono: ×2,5 pasa a ×2, ×2 a ×1,5 y ×1,5 a ×1. Nunca por debajo de lo propio. A un tipo abierto no le hace falta |
| Estatuas | 1.000, 3.000 y 8.000 Jenny |
| Seda de regalo | 4 de vínculo. Lo que más le gusta da 5 |
| Calamidad despierta | Hay que aguantar un 40 % más, quita un 35 % más y va todo el rato como al final |
| Premio | 3 de cada mineral que reconoces, 2 fichas y 1 fragmento de estrella, por un Aliento de 6.000 Jenny |

Lo que tarda en la CI quien reacciona a tiempo, a nivel 80:

| Calamidad | Normal | Despierta |
|---|---|---|
| Ai | 87 s | 119 s |
| Brion | 80 s | 108 s |
| Hellbell | 85 s | 115 s |
| Pap | 93 s | 126 s, y cayó hasta el 79 % de vida |
| Zobae | 104 s | 142 s |

Quien juega en la CI no falla casi nunca, así que esto dice cuánto dura y que se puede ganar, no lo difícil que es. Eso queda para T143.

## 23. El Creador de Hatsus, las Calamidades y el voto (`hatsu/custom/`, `expedition/Vow`)

Objetivo del autor: un Hatsu propio puede quedar por encima de la mayoría de las técnicas, nunca de las más fuertes, y solo con muchas Calamidades.

Medido en la CI a nivel 40, cargado del todo, contra un enemigo que se lo come entero (líneas `CREADOR`):

| Técnica | Daño | Aura | Recarga |
|---|---|---|---|
| **Rosa en Miniatura** | 1.064 | 269 | 15 s |
| **Big Bang** | 992 | 254 | 12 s |
| Creador, cinco Calamidades, seis efectos y eco | 970 | 170 | 10 s |
| **Orbe doble** | 925 | 150 | 10 s |
| Creador, cinco Calamidades, Semilla con eco | 768 | 134 | 8 s |
| Creador, cinco Calamidades, canalizado (5 s) | 625 | 255 | 14 s |
| Creador, cinco Calamidades, proyectil con eco | 616 | 107 | 6,4 s |
| **Ciclotrón** | 584 | 120 | 10 s |
| Creador, sin Calamidades, zona larga | 555 | 98 | 5,8 s |
| Creador, sin Calamidades, cinco efectos | 541 | 95 | 5,6 s |
| **Bola de Nen** | 456 | 90 | 5 s |
| Creador, sin Calamidades, proyectil | 367 | 66 | 3,9 s |

- Antes, ese mismo proyectil sin Calamidades quitaba unos 1.350 por 60 de aura cada 3 s: más que ninguna técnica del mod.
- La CI falla si un Hatsu propio sin Calamidades pasa del Ciclotrón, si con las cinco pasa de la técnica más fuerte, o si con las cinco no llega ni al Ciclotrón.
- **El voto** multiplica por 1,3 (`vow_strength`). En ese tramo no hay otra técnica con la que compararse. Se quita con `vow = false`.
- Cada Calamidad da 3 puntos y sube 2 el tope de daño. Cumplir el voto da 4 puntos.

## 24. El cuarto acto (`expedition/`, sección `expedition` en `NenConfig`)

**La presión**, a continuación de la tabla de §17. Sigue quitando un 4 % de vida y un 5 % de aura por segundo cuando se llena:

| Distrito | Se aguanta | Se llena en |
|---|---|---|
| Las Fraguas | Con cualquier postura, un máximo de 14 s seguidos | 60 s |
| Mar Colgante | Con el En, que mientras tanto no deja recuperar aura | 55 s |
| Tierra Viva | Quieto en cada latido, uno cada 5 s. Moverse sube un 34 %; quedarse quieto baja lo mismo | Tres latidos seguidos |

**Las puertas**: series de 3, 4 y 5 técnicas, y 8 s para contestar cada una. Mientras se contesta, el Ren se recarga en 1 s como mucho. Fallar solo enseña otra serie.

**Las guaridas**, con las mismas reglas que las otras cinco:

| Guarida | Dura | Un golpe entero, antes de tu defensa |
|---|---|---|
| Tizne | 85 s | 54 % (antes, 44) |
| Caribdis | 90 s | 56 % (46) |
| Nana | 100 s | 62 % (48) |

Medido en la CI a nivel 80, con alguien que ve cada aviso y tarda un tercio de segundo en moverse:

| Guarida | Quieto | Esquivando | Despierta, esquivando |
|---|---|---|---|
| Tizne | Cae en 23 s, con 9 golpes | Gana en 95 s, 0 golpes | Gana en 154 s, 0 golpes |
| Caribdis | Cae en 22 s, con 7 golpes | Gana en 99 s, 0 golpes | Gana en 134 s, 0 golpes |
| Nana | Cae en 59 s, con 10 golpes | Gana en 111 s, 0 golpes | Gana en 151 s, 0 golpes |

Los tiempos incluyen la escena del principio. Cero golpes no quiere decir fácil: quiere decir que ningún golpe es inevitable. La primera medida de Caribdis daba 5 porque su mirada
no dejaba salir a tiempo desde el borde: ahora es más estrecha (90°, y 110° al final), avisa 2,5 s antes y no cae a la vez que otra tanda. Si quien esquiva recibe más de dos golpes, la CI falla.

La presión, medida igual: aguantándola bien no sube en ninguno de los tres. Sin hacer caso duele a los 64 s en las Fraguas, a los 55 s en el Mar Colgante y a los 12 s en la Tierra Viva,
donde se paga de una vez en cada latido (20 % de vida). La Llamada, fallando una serie, se abre en 8, 11 y 13 s contestando sin dudar.

**Lo que se gana** no pega más fuerte: experiencia y Jenny por número de distrito (del séptimo al noveno), 5.000 Jenny por juntar los siete recuerdos de uno, títulos, colores
y un viaje más cómodo. En el Creador, la Brasa es lo único que suma daño: hasta un 20 %, solo al repetir y nunca en el mismo lanzamiento.

## 25. La forma híbrida (`fusion/`, sección `fusion` en `NenConfig`)

**Las dos reglas.** Un minuto fundido no quita más que un minuto con la espada y las dos mejores técnicas, y contra un jefe, de media, quita más que la espada sola. La CI falla si se rompe
cualquiera de las dos. El margen es estrecho: la espada sola ya hace el 73 % de lo primero.

Se mide en **puntos**. Un punto es un golpe de base 1, que ya lleva el multiplicador de la fusión (`fusion.damage`, 1,35) y crece con el aura, la postura y el nivel igual que un Hatsu.

**Contra un muñeco, un minuto con todo abierto.** Sin fundirse salen 364 puntos: 265 de la espada de diamante y el resto de Doble Orbe y Pozo de Gravedad.

| Fénix | Kukulkán | Kraken | Bloop | Dragón | Grifo | Cerbero | Hidra | Pegaso |
|---|---|---|---|---|---|---|---|---|
| 91 % | 86 % | 97 % | 97 % | 90 % | 87 % | 97 % | 99 % | 94 % |

**Contra los jefes**, cada uno al nivel con el que se llega a él. Es la media de cuatro tandas. Entre paréntesis, lo que quita la
espada sola en ese mismo tiempo; con un `+`, el jefe potenciado:

| Pareja | | | | | | | Frente a la espada |
|---|---|---|---|---|---|---|---|
| Fénix | Illumi: 100 % (85) | Neferpitou: 52 % (57) | Pouf+: 38 % (36) | Hisoka: 70 % (73) | Meruem: 35 % (31) | Uvogin+: 32 % (30) | ×1,05 |
| Kukulkán | Hisoka: 80 % (73) | Meruem: 38 % (30) | Uvogin+: 38 % (29) | Razor: 80 % (73) | Illumi+: 58 % (45) | Neferpitou+: 47 % (43) | ×1,16 |
| Kraken | Razor: 71 % (71) | Illumi+: 50 % (46) | Neferpitou+: 39 % (42) | Pouf: 62 % (50) | Hisoka+: 43 % (45) | Meruem+: 28 % (24) | ×1,06 |
| Bloop | Pouf: 58 % (49) | Hisoka+: 45 % (44) | Meruem+: 30 % (24) | Uvogin: 52 % (43) | Razor+: 44 % (40) | Illumi: 100 % (90) | ×1,13 |
| Dragón | Uvogin: 51 % (45) | Razor+: 40 % (42) | Illumi: 100 % (91) | Neferpitou: 49 % (56) | Pouf+: 42 % (35) | Hisoka: 68 % (71) | ×1,03 |
| Grifo | Neferpitou: 55 % (54) | Pouf+: 40 % (33) | Hisoka: 62 % (69) | Meruem: 35 % (29) | Uvogin+: 33 % (28) | Razor: 67 % (70) | ×1,04 |
| Cerbero | Meruem: 33 % (29) | Uvogin+: 32 % (28) | Razor: 68 % (70) | Illumi+: 50 % (45) | Neferpitou+: 37 % (42) | Pouf: 66 % (49) | ×1,09 |
| Hidra | Illumi+: 51 % (43) | Neferpitou+: 39 % (41) | Pouf: 62 % (49) | Hisoka+: 43 % (44) | Meruem+: 26 % (24) | Uvogin: 49 % (43) | ×1,10 |
| Pegaso | Hisoka+: 49 % (46) | Meruem+: 29 % (25) | Uvogin: 55 % (45) | Razor+: 43 % (42) | Illumi: 100 % (82) | Neferpitou: 56 % (57) | ×1,11 |

De media, ×1,09. Dragón y Grifo son las que menos sacan (×1,03 y ×1,04): lo que dan es sobre todo otra manera de pelear. Un jefe no pelea dos veces igual y la misma pareja baila
un 15 % de una tanda a otra, así que las diferencias pequeñas de la última columna son suerte. La CI pide que la media no baje de 1, y que ninguna se salga de entre 0,8 y 1,5.

Neferpitou se cura a mitad del combate, así que hay que quitarle más de una vida entera (entre 1,3 y 1,9). Se cuenta igual para la espada que para la fusión.
Las de Illumi son de una sola tanda: la única desde que se arregló su Zetsu (sección 6).

Se rinde menos que contra el muñeco porque un jefe se mueve, y fuera de su alcance se pierde más con una ráfaga que con un tajo.

**Los golpes de todas**, en puntos: tres seguidos de 1,5, 1,5 y 2,5 (uno cada 8 ticks como mucho); ráfaga de 1,5 s, 0,42 por golpe y 3,2 al cerrar, cada 5 s; golpe pesado de 1,5 a 6,0
según se cargue, cada 3 s; lanzar a alguien, 3,0. Son dos tercios o más de lo que quita una pareja (en el Bloop, la mitad): los ataques
propios están para lo que hacen, no para pegar más.

**Lo que se abre con la armonía:** a los 40, fundirse y dos ataques; a los 60, el poder; a los 80, el tercer ataque y pasar de 30 a 60 s; a los 100, el remate. Después, cinco minutos de espera.

**Topes que no cambian con el nivel**

| | |
|---|---|
| Contra un jefe | Lo que para, mueve, desarma o deja un estado dura un tercio |
| Tres segundos (Pegaso) | Lo pegado con el tiempo parado quita como mucho un 30 % de la vida, y la carga se puede cortar |
| Un paso atrás (Pegaso) | No devuelve recargas, objetos ni bloques, ni resucita |
| Al descubierto | Todo duele un 15 % más por nivel |
| Si te tumban fundido | Os separáis y sigues con un 25 % de la vida |

## 26. El choque de Hatsus (`hatsu/clash/`, sección `clash` en `NenConfig`)

| | |
|---|---|
| Compases | 5, uno cada 12 ticks. Contra un jefe herido o a máximo poder, o un maestro, cada 10 |
| Lo que acierta un jefe | 3. Meruem en su última fase y los jefes a máximo poder, 4 |
| Lo que acierta un rival | 3. Un principiante, 2 |
| Carga mínima | La mitad. Con la carga entera se empieza con 1 |
| Ganar | Tu Hatsu, con su daño de siempre, y el jefe abierto 45 ticks |
| Perder | La mitad del ataque, y tu postura y tu defensa cuentan como siempre |
| Descanso | 20 s |

**Los Hatsus cargados de los rivales** salen uno de cada tres, tardan 36 ticks y pegan ×1,5. Como se pueden esquivar, quien se aparte recibe menos que antes.

**La paciencia del rival del Coliseo** (`arena.patience_ticks`, 50): si pasa ese tiempo sin acertar, aguanta todos los empujones hasta que acierta.

## 27. Los elementos (`hatsu/element/`, sección `elements` en `NenConfig`)

El daño es el de un Hatsu que pegara esa base: crece con el aura, y cuentan la postura, la armadura y la guardia de un jefe. No depende de lo que pegue el Hatsu que la trae.

| Combinación | Base a quien la lleva | Base a los de cerca | Además |
|---|---|---|---|
| Descarga | 2,5 | 5 | 20 ticks clavado |
| Témpano | 2 | | 50 ticks clavado |
| Vapor | 2 | | 60 ticks de ceguera a todos |
| Llamarada | 3 | 3 | Arden todos |
| Quiebra | 7 | | |
| Estallido | 5 | 5 | |
| Contagio | | | 100 ticks de Veneno II a todos |

Radio de 5 bloques. Lo que alguien lleva encima dura 120 ticks. Cada enemigo combina una vez cada 80. A un jefe le dura un tercio lo que clava, ciega o envenena.

## 28. Jugar con amigos (`party/`, sección `party` en `NenConfig`)

Ir en grupo no da vida, daño ni aura.

| | |
|---|---|
| Experiencia a quien está a menos de 48 bloques | 35 % de lo que da el enemigo, antes de los extras de quien lo vence. Nada por un jefe ni por otra persona |
| Encargo compartido | Lo que pedía × (1 + 0,5 por cada persona que lo recibe), hacia arriba. Cada cual cobra lo suyo, según su estrella |
| Aguante de los enemigos de la historia | El daño que reciben se divide entre 1 + 0,6 por cada persona de compañía que siga en pie |
| Daño de los enemigos de la historia | El mismo |
| Duelo | Círculo de 24 bloques de radio, 3 s de cuenta atrás y tablas a los 5 minutos |

Entre dos tardan un 20 % menos que en solitario, si los dos pegan igual (1,6 de aguante entre 2). Entre cuatro, un 30 % menos (2,8 entre 4).

## 29. Un mundo que se mueve (`happening/`, sección `happenings` en `NenConfig`)

| | |
|---|---|
| Cada cuánto | 40 minutos en la superficie, desde el examen. Dura 15. A entre 120 y 240 bloques |
| Presa enorme | 0,7 de la vida y 0,6 del golpe de una alfa de tu nivel (§22). La embestida, 1,6 veces ese golpe |
| Se busca | Un enemigo de tu tramo, con el doble de vida y 1,15 veces su golpe. Paga encargo y medio de caza |
| Caravana | 3 asaltantes de un tramo menos. Quien vende aguanta 40 golpes. Paga un encargo de caza sin experiencia, y 3 minutos a mitad de precio |
| Roca del cielo | 10 bloques de mena |
| Se habla bien | 0,9 del precio, 3 días de Minecraft. Se suma a la rebaja de reputación (0,6 como mucho): 0,54 |
| Se habla mal | 1,25 del precio, lo mismo |

La mitad de precio de la caravana es de lo que vale el objeto, y no se suma a las otras.

Medido en la CI (`HappeningTests`, líneas `SUCESO`), con el equipo que se lleva a ese nivel y en Ten:

| Nivel | Presa enorme: golpes para vencerla | Quita, de tu vida | «Se busca»: golpes | Quita |
|---|---|---|---|---|
| 1 | 4 | 21,6 % | 7 | 12 % |
| 12 | 6 | 18,1 % | 7 | 8,7 % |
| 23 | 9 | 7,4 % | 6 o 7 | 4,4 a 5 % |
| 62 | 20 | 6,6 % | 22 | 5,7 % |
| 100 | 20 | 6,8 % | 17 | 4,1 % |

## 30. Alguien de tu clan va contigo

Diseño: [`docs/archivados/DISENO-ACOMPANANTE.md`](docs/archivados/DISENO-ACOMPANANTE.md). Los números, en `own_clan` de la configuración (`escort_*`).

| | Sin entrenar | Los seis atributos a 100 |
|---|---|---|
| Pega, de lo que pegas tú | 10 % | 25 % |
| Golpes que aguanta | 8 | 20 |

Un golpe por segundo. Si no has pegado desde el anterior, la misma parte de lo que pegas a mano. No baja a nadie de 1 de vida.

| | |
|---|---|
| Lo suyo | Cada 12 segundos |
| Especialista | Devuelve un 5 % del aura máxima |
| Recuperarse | Un golpe cada 2 segundos sin pelear |
| Descanso si no puede más | Un día del clan, la mitad con enfermería |
| Aprender | Un punto cada 12 enemigos, 3 al día como mucho |

Medido en la CI (`EscortTests`, líneas `ESCOLTA`): entrenada al máximo y a nivel 40, pegas 210 y pega casi 52, un 25 %. Alguien recién llegado aguanta 9 o 10 golpes: ya trae algo entrenado.

## 31. Los campamentos y el aura de un grupo

Diseño: [`docs/archivados/DISENO-ESCUADRONES.md`](docs/archivados/DISENO-ESCUADRONES.md). Los números, en `squads` de la configuración.

| | |
|---|---|
| Atacan a la vez | 3 de cerca y 2 de lejos. Los demás rodean |
| Quien manda una compañía | El doble de vida y un 20 % más de golpe. Los suyos pegan un 15 % más mientras siga en pie |
| Se rinden | Por debajo de media vida, si ha caído quien manda |
| Te ven | A 20 bloques de frente, 6 en Zetsu |
| Dar la voz | 2 segundos |

**El botín va con lo difícil que era para ti:** de 0,4 veces (pan comido) a 1,6 (huye). La base es lo que te pagan por un encargo de caza: la mitad en un destacamento, entera en un escuadrón y el doble en una compañía. A escondidas, la mitad de todo.

**Medido en la CI** (líneas `ESCUADRON`, dos pasadas). Quien pelea va a puño y va a por el más cercano, sin esquivar, sin Hatsus y sin curarse, así que es lo peor que puede pasar:

| | Nivel | Son | Veredicto | Dura | Vida que quitan en total |
|---|---|---|---|---|---|
| Destacamento | 12 | 3 o 4 | Pan comido | 4 o 5 s | 7 a 9 % |
| Destacamento | 30 | 4 | Favorable | 8 o 9 s | 45 a 47 % |
| Escuadrón | 23 | 8 | Entre favorable y reñido | 17 o 18 s | 37 a 70 % |
| Escuadrón | 45 | 6 o 7 | Reñido | 36 s | 183 a 193 % |
| Compañía | 39 | 10 | Reñido | 30 a 36 s | 106 a 146 % |
| Compañía | 80 | 10 a 12 | Peligroso | 49 a 51 s | 214 a 310 % |

El color dice la verdad: en «pan comido» y «favorable» se gana hasta sin esquivar, y desde «reñido» hay que pelear bien, tumbarlos de uno en uno o curarse.

## 32. Los sitios con guardia

Diseño: [`docs/archivados/DISENO-LUGARES.md`](docs/archivados/DISENO-LUGARES.md). Los números, en `grounds`; la pelea y el botín, en `squads`.

| | |
|---|---|
| Eres de los suyos | Desde 50 de reputación con quien manda |
| Van a por ti nada más verte | Desde −20. Con las familias se empieza en −50: van a por ti hasta que el Más Desconocido te avale (arco 2) o te ganes la reputación |
| Peaje | 0,3 veces lo que te pagan por un encargo de caza |
| Dentro sin pagar | 6 segundos para salir |
| Ponerlos en tu contra | −10 con ellos |
| Echarlos | +10 con los de enfrente |
| Descansar con ellos | Medio botín de destacamento, una vez por turno |
| Bestias corrientes del bosque | A 0,6 veces tu nivel, con el 35 % de la vida y del golpe de una presa enorme |
| La alfa | Como una presa enorme de tu nivel |

## 33. Las razas

Diseño: [`docs/DISENO-RAZAS.md`](docs/DISENO-RAZAS.md). Los números, en `race`.

**Ninguna toca el daño, la velocidad de golpe, la vida ni la armadura.** Lo comprueba `RaceTests.noRaceHitsHarder`. Desde el §52, los atributos cambian un punto de vida, y solo con el Nen abierto.

| | Lo mejor | Lo peor |
|---|---|---|
| Humana | Un linaje | — |
| Vampiros | +2 % de vida por golpe lejos del sol, una vez por segundo | Al sol, aura ×0,6 y sin vida que vuelva sola |
| Autómatas | Sin hambre, sin veneno, sin ahogarse | Sin vida que vuelva sola. Hierro 15 %, cobre 8 %, cada 5 s. Pociones ×0,5 |
| Gente del agua | Nadar +80 %. Mojada, aura ×1,35 durante un minuto | Sitios secos: aura ×0,65 y se seca tres veces antes |
| Hombres lobo | Correr +8 %. Olfato a 32 bloques | Lo que no es carne, ×0,5. Luna llena: ni Zetsu ni In |
| Caníbales | Carne el 60 % de las veces: +4, +7 o +10 % de vida | Comida normal ×0,25 y lentitud 5 s |

**Dos linajes sí ayudan a pegar:** Kurta (+1,5 de ataque, y un 35 % más a golpes por debajo de media vida) y Netero (un 25 % más de velocidad de golpe). Estaban de antes. Ahora que el linaje es solo de los humanos, un
humano de esos dos pega más que cualquier otra raza. Lo compensa que no tiene nada más. Si en juego se nota demasiado, se bajan esos dos, no se suben las razas.

## 34. Las piezas del cuerpo

Diseño: [`docs/DISENO-RAZAS.md`](docs/DISENO-RAZAS.md#las-piezas). Los números, en `race.pieces`: cada cosa tiene lo que vale con una D y con una SS, y entre medias sube a pasos iguales.

**Ninguna sube el daño, la velocidad de golpe, la vida ni la armadura.** Dos bajan un poco la velocidad de golpe. Lo comprueba `PieceTests.noPieceHitsHarder`.

| Lo bueno | D | SS | | La pega | D | SS |
|---|---|---|---|---|---|---|
| Saltar más | +15 % | +45 % | | Saltar menos | −8 % | −1 % |
| Nadar más | +15 % | +60 % | | Nadar menos | −35 % | −4 % |
| Explosiones y caídas | −12 % | −40 % | | Correr menos | −10 % | −1 % |
| Lo que dura el fuego | −25 % | −80 % | | El fuego duele más | +40 % | +5 % |
| Lo que dura el veneno | −25 % | −80 % | | Lo bueno de las pociones | −50 % | −5 % |
| Que te noten desde más cerca | −20 % | −60 % | | Que te noten desde más lejos | +60 % | +6 % |
| Alcance del En | +10 % | +50 % | | Alcance del En | −40 % | −5 % |
| Vida que vuelve en su momento, cada 2 s | 0,5 % | 2 % | | El hambre | +60 % | +8 % |
| Picar más deprisa | +15 % | +60 % | | Golpear más despacio | −12 % | −1 % |
| Alcance de las manos | +0,5 | +2,5 bloques | | Las herramientas se gastan | +50 % | +5 % |

| | |
|---|---|
| Lo que cuesta una | 2 de lo suyo de esa nota o mejor. Un autómata, además, 4 lingotes |
| Para tocarse una | 10 segundos sin pelear |
| La vida que vuelve | Solo cuando toca: con menos del 30 % de vida, mojado, quieto, con la barra llena o lejos de una pelea. En un minuto, con la mejor nota, un 60 % |
| El agua cerca del principio | De cada 100 sitios: 35 D, 27 C, 18 B, 12 A, 6 S y 2 SS. Cada 2500 bloques sube una nota, hasta dos; en el Continente, otras dos |
| La sangre y la carne | La nota del nivel de quien venciste, como en la caza |

## 35. Los Hatsus de nacimiento

Diseño: [`docs/DISENO-RAZAS.md`](docs/DISENO-RAZAS.md#los-tres-hatsus). Los números, en `race.birth`. Se despiertan a nivel 20.

| Hatsu | Qué cuesta | Recarga | Qué hace |
|---|---|---|---|
| Rayo vital | 2,5 % de la vida por golpe | 5 s, y 2,5 más por cada segundo aguantado | De 1 a 6 golpes por segundo. Cada segundo, un 20 % más fuertes. Alcance 16 |
| Control de sangre | 16 de aura y un vial (caben 3), o un 4 % de la vida | 12 s | Arranca a 8 bloques y cura un 2 % por herido, hasta tres. Lanza, o látigo a 6 bloques |
| Brazo de cable | 18 de aura | 5 s | Alcance 16. Casi no hace daño |
| Marea | 26 de aura, 13 mojada | 10 s | 9 bloques, empuja y moja |
| Aullido | 28 de aura | 18 s | Quietos 2,5 s a 10 bloques. Los tuyos, Velocidad II 8 s |
| Mollogones | 5 de los 20 puntos de comida | 30 s | 12 s. Un golpe cada 0,8 s a 4,5 bloques, y paran uno cada 4 s |

**Medido en la CI a nivel 40**, contra dos enemigos sin defensa (líneas `HATSU`):

| Hatsu | Quita | Con qué se compara |
|---|---|---|
| Rayo vital, cinco segundos seguidos | 600 a uno | Palma del Rayo, el mismo tiempo: 330, por 69 de aura y 3 s de recarga |
| Control de sangre | 59 al herido y 165 con la lanza | Bola de Nen: 159, por 30 de aura y 5 s |
| Brazo de cable | 35 | Es para moverse |
| Marea | 83 a cada uno | Nova de Escarcha: 92 a cada uno, por 27 de aura y 7,5 s |
| Aullido | Nada | Es para parar |
| Mollogones | 307 en sus doce segundos | Onda de Nen: 291 a cada uno, por 101 de aura y 4,5 s |

**El rayo es el que más quita, y también el más caro:** en esos cinco segundos se deja un 37,5 % de la vida, no se cura hasta tres segundos después y tarda 17,5 en volver. Contando la espera, sale a 27 por segundo; la Palma del Rayo, a 41. Es para rematar, no para usarlo siempre.

**Los mollogones** pegan mientras se hace otra cosa. Contando la espera, salen a unos 10 por segundo: acompañan, no sustituyen.

## 36. La Prensa de La Caldera

| | |
|---|---|
| Lo que pide | 3 iguales de la misma nota. Da una de la siguiente, hasta la S |
| Veces al día | 5, y hasta 2 más con 16 de carbón cada una |
| De qué presa sale | De la más floja de las tres |
| Los viales de la sangre | Devuelve los 2 que sobran |

**Prensar para vender no compensa.** Lo que paga Mauro por las tres y por la que sale:

| | D a C | C a B | B a A | A a S |
|---|---|---|---|---|
| Vendiendo las tres | 24 | 75 | 210 | 600 |
| Vendiendo la prensada | 25 | 70 | 200 | 500 |

Solo tiene una gracia: Mauro compra 20 piezas al día, y así caben mejores. Prensar cinco veces de A a S deja 1.500 Jenny más ese día, a cambio de diez piezas A.

**Cuánto ahorra.** De tres D a una S hacen falta 81 piezas y 40 prensadas: ocho días sin gastar en otra cosa. Vale para aprovechar lo que sobra, no para dejar de cazar. La SS nunca sale de aquí.

**La del clan** cuenta con las mismas cinco veces al día: no suma otras cinco. Lo que ahorra es carbón, 16 en el primer nivel, 12 en el segundo y 8 en el tercero.

### Las otras dos Calderas

| | |
|---|---|
| Quien ocupa la tomada | 20, en cinco zonas. Son de los que salen en una fortaleza a tu nivel |
| Lo que quitan las máquinas | 1,25 % del aura máxima por segundo cada una: 5 % las cuatro. En Zetsu, nada |
| Lo que devuelve romper una | 20 % del aura máxima |
| Carbón para la apagada | 64: 16 por horno |
| Abrir la llave de la Prensa antes de tiempo | Un 25 % de la vida máxima. No mata a quien esté sano |

El cofre de la tomada es de los de fortaleza, y solo se llena una vez. El de la apagada lleva minerales, también una sola vez en todo el mundo.

## 37. Las profesiones y los carteles (`profession/` y `bounty/`, secciones `profession` y `bounty` en `NenConfig`)

**Ninguna profesión pega más fuerte ni aguanta más.** Lo que da cada grado:

| | I | III | V |
|---|---|---|---|
| Cazador: lo que se suma a la nota de cada pieza | 2 % | 6 % | 10 % |
| Cazarrecompensas: lo que cobra de más por encargo | 5 % | 15 % | 25 % |
| Forajido: velocidad, y lo que cobra de más a las mafias | 3 % y 5 % | 9 % y 15 % | 15 % y 25 % |
| Cazador de Tesoros: lo que hay de más en un cofre con guardia | 6 % | 18 % | 30 % |
| Médico: segundos entre un punto de vida y otro, también para su grupo | 9 | 6,5 | 4 |
| Buscador: lo que espera de menos el GPS | 15 % | 45 % | 75 % |

Puntos para cada grado: 0, 5, 15, 35 y 70. Un encargo da 1.

**Los carteles.** Tres al día. Lo que paga entregarlo, en encargos de caza, y lo duro que es respecto a un enemigo corriente de tu nivel:

| Peligro | Paga | Puntos | Vida | Golpe |
|---|---|---|---|---|
| 1 | 1,5 | 2 | ×1,2 | ×0,9 |
| 2 | 2 | 3 | ×1,5 | ×1 |
| 3 | 2,6 | 4 | ×1,9 | ×1,15 |
| 4 | 3,2 | 5 | ×2,5 | ×1,35 |
| 5 | 4 | 6 | ×3,2 | ×1,6 |

Si no se le coge vivo pagan un 40 %, y un punto. Por sorpresa empieza con el 75 % de la vida y cinco segundos sin aura.

Medido en la CI, con el equipo que se lleva a cada nivel:

| Nivel | Peligro 1 | Peligro 3 | Peligro 5 |
|---|---|---|---|
| 8 | 38 de vida, golpe 3,2 · pan comido | 60 y 4,1 · pan comido | 101 y 5,7 · favorable |
| 30 | 44 y 4,7 · pan comido | 70 y 6 · pan comido | 117 y 8,3 · favorable |
| 60 | 50 y 8,8 · favorable | 79 y 11,3 · favorable | 133 y 15,7 · reñido |
| 100 | 54 y 10,3 · pan comido | 85 y 13,2 · favorable | 143 y 18,4 · reñido |

Al escapar va a unos 3 bloques por segundo, y quien esprinta, a 5,6: siempre se le coge.

**La trama de Cazarrecompensas** (`plot`). Entre un capítulo y el siguiente pasan diez minutos como poco, y hace falta el grado: el último pide 70 puntos. No acertar cuál es la mentira cuesta 150 Jenny. Acabarla paga diez encargos de caza si se escribe el cartel, y cuatro si uno se queda la lista. Un cuarto cartel al día es de peligro 4 o 5: 3,2 o 4 encargos y 5 o 6 puntos. Con la lista, tres de cada ocho delitos son de gente que no ha hecho nada, y soltarla se paga como entregarla, y además te debe una. **No valen lo mismo en dinero:** el cuarto cartel deja más, y hay que ganárselo cada día; la lista deja menos y ahorra trabajo.

**Los expedientes del Cazador** (`dossier`). Quien viene tiene 2,6 veces la vida de alguien de un cartel igual de peligroso, pega lo mismo y no usa las técnicas corrientes de su tipo: solo su regla. Los Blue, que son tres, la mitad de vida cada uno. Paga, en encargos de caza, 1,5 y 0,75 más por punto de peligro: 3 el de peligro 2 y 5,25 el de 5; y da de 4 a 7 puntos. Volver a cazar al mismo pide tres días, y entonces es un punto más peligroso, hasta dos.

| Quién | Grado | Peligro | Lo que hace su regla |
|---|---|---|---|
| Dorian Pell | I | 2 | El mismo golpe dos veces seguidas no le hace nada. Lo olvida en 4 s o con otro distinto |
| Mirta Oscos | I | 2 | A oscuras le llega el 40 % de cada golpe. Cada 8 s apaga una antorcha que tenga cerca |
| Corvin Geits | II | 3 | Seis marcas, y sale por otra cada 5 s. Sin ninguna, le entra ×1,6 |
| Los Blue | II | 2 | A más de 6 bloques y medio, el golpe lo sufre otro, y le llega la mitad |
| Iris Bronze | III | 4 | Dentro del círculo le llega el 40 % de cada golpe. Fuera, ×1,6 durante 3,5 s. Solo la saca un golpe a la carrera. Su golpe quita el 22 % de la vida |
| Lucio Merk | III | 4 | Le llega el 60 % de cada golpe. El suyo quita el 12 %, y otro 12 % por cada fallo guardado, hasta cinco. Al cobrar, ×1,6 durante 3,5 s |
| Bi Dueto | V, y la trama | 5 | Tu golpe vuelve en 0,9 s adonde estabas: quita el 14 %, y ella recupera tres cuartos de lo que le quitó ese golpe, sea un puñetazo o un Hatsu. Ningún empujón la mueve |

Medido en la CI, a espada y antes de la escala de §46, que lleva las medidas con puños y Hatsus, con el equipo de cada nivel y alguien que esquiva lo que se avisa. «Vidas» es lo que le quitan en toda la pelea, contando lo que se cura:

| Quién | Nivel | Sin saber la regla | Sabiéndola |
|---|---|---|---|
| Dorian Pell | 25 | 57 s, 2,8 vidas | 20 s, nada |
| Mirta Oscos | 25 | 35 s, nada | 20 s, 0,1 |
| Corvin Geits | 40 | 49 s, 2,7 | 31 s, 0,3 |
| Los Blue | 40 | 60 s, 1,5 | 41 s, 2,4 |
| Iris Bronze | 60 | 98 s, 0,2 | 43 s, nada |
| Lucio Merk | 60 | 61 s, nada | 34 s, 0,2 |
| Bi Dueto | 75 | 128 s, 3,3 | 40 s, 0,3 |

Con la regla se tarda entre la mitad y dos tercios. **Los Blue son la excepción en lo que duele:** juntos se les gana antes, pero pegan los tres a la vez.

**La trama de Cazador** (`fase`). La bestia va cuatro niveles por debajo de ti, y por debajo de nivel 30 lleva más vida, porque ahí el aura de un enemigo para mucho menos: así dura lo mismo contra cualquiera; saber de qué pata cojea le hace un 25 % más. La noche dura cuatro minutos, y aguantarla sin que te encuentre tres veces paga tres encargos. Contra el 201 no cuenta tu fuerza: tres tirones de la chapa, uno por cada golpe suyo que falle, y cada uno que acierta quita el 18 %. Por debajo del 30 % de vida, para y espera a que te repongas. Las dos maneras de acabarla pagan diez encargos y el mismo expediente. **Solo su número en la Tarjeta es para siempre, y no da fuerza.**

**Las llamadas del Buscador** (`lost`). Tres al día, y entre una y otra pasan doce minutos si no se pide. Encontrar a alguien da 2 puntos y paga 0,8 encargos de caza, y 0,15 más por grado: 0,95 con el grado I y 1,55 con el V. Si Estrada triangula, la mitad. Algo se complica una de cada tres veces con el grado I, y siempre con el V. Los lobos son dos, y uno más cada dos grados, con 12 de vida y 3 de mordisco a nivel 0. La batería dura 75 segundos: luego se busca el humo. Medido en la CI, yendo derecho desde 110 bloques: unos 20 s de camino, 0 golpes sin complicación y 4 con lobos. Jugando de verdad hay que dar antes con el sitio, así que esto es solo el suelo.

**La trama de Buscador** (`lost`). No se pelea en ningún capítulo. Acabarla paga diez encargos, igual por los dos lados. Lo que deja es una vez al día: un sitio con guardia que nadie ha pisado, o un cofre escondido. **El mapa señala, y lo que haya allí hay que ganárselo; el cofre se abre y ya está, y por eso lleva lo de un escondrijo corriente.** Medida en la CI sin leer nada: 58 s acompañándola a casa y 77 s contando hasta cien.

**Los golpes del Forajido** (`heist`). Uno al día. Además de lo que haya en el cofre, paga 1,2 encargos de caza y 0,25 más por grado: 1,45 con el grado I y 2,45 con el V. Se multiplica por 1,25 si no ha sonado la alarma y por otro 1,25 si no ha caído nadie: limpio del todo, 2,3 con el grado I y 3,8 con el V. Da 2 puntos, y el cofre otros 2, como siempre que se coge con sus dueños delante. Con Tino el cofre sale entero y no a la mitad: es lo mismo que daría vencerlos a todos antes.

La alarma sube 20 por segundo mientras te ven, y 40 a menos de seis bloques: gritan a los 5 s de lejos y a los 2,5 de cerca. Baja 12 por segundo cuando llevas uno sin que te vean. Magna la baja de la mitad a 15, una vez. Si suena, el punto está a 90 bloques de la puerta y esperan 40 s; con Bravinio, a 50 y 80 s. Medido en la CI: 5 s de lejos, 2,5 de cerca, 3,5 si canta Magna y 1,3 con el nombre. Limpio paga 1,25 veces lo que paga con alarma, y perder no quita nada. **Falta por medir** cuánto tarda una persona en entrar y salir.

**La trama de Forajido** (`heist.plot_*`). No se pelea en ningún capítulo. Acabarla paga diez encargos, igual por los dos lados. Quien se queda el nombre da además un golpe de los imposibles al día: paga vez y media, va solo y la alarma sube el doble, pero se olvidan a los tres segundos de perderlo. Quien lo quema lleva a los tres, que es no tener que elegir. **Uno da un golpe más y el otro los hace más fáciles: cuál compensa está sin medir.** La trama entera, en la CI y sin leer nada: 107 s quedándoselo y 88 quemándolo. Quien viene cada tres días paga 0,25 encargos si se le manda a otro sitio y 1 si se le gana, con los números de un enemigo corriente de los tuyos.

**Las tumbas del Cazador de Tesoros** (`tomb`). Una al día. Paga 0,6 encargos de caza y 0,1 más por grado: 0,7 con el grado I y 1,1 con el V, y 1,25 veces eso si no salta ninguna trampa. Entre las cinco vasijas hay lo de un cofre de campamento, a 0,72 con el grado I y 1,2 con el V. Cada trampa que salta rompe una, pero la última no se rompe nunca, y es la que lleva el Jenny: **cayendo en todas, el Jenny sale igual; se pierde lo demás, y ese cuarto de más en la paga.** Las de cinco galerías, desde el grado III, dan vez y media de todo. Da 2 puntos, como un cofre. No hay pelea ni forma de morir, y por eso paga menos que un golpe. **Medido en la CI** (#359), una de cinco galerías andando sin parar a mirar: con cuidado, 39 segundos, las cinco vasijas y 2625 Jenny; cayendo en todo, 54 segundos, una vasija y 2100.

**La trama de Cazador de Tesoros** (`tomb.plot_pay`). No se pelea en ningún capítulo. Acabarla paga diez encargos, igual por los dos lados. Lo que deja es una nota en la mitad de las tumbas, que dice la verdad de una galería; quien dijo que la caja estaba vacía encuentra además un pan. **Medido en la CI** (#359): de 193 a 230 segundos los cinco capítulos, sin leer nada ni contar los viajes.

**Las consultas del Médico** (`clinic`). Una al día. Cada paciente curado paga 0,2 encargos de caza y 0,05 más por grado, y quien tenía prisa, el doble. Si se cura a todos a la primera, 1,25 veces todo; haberle dado antes otra cosa a alguien deja lo suyo en la mitad. Con el maletín de Leorio, y todo bien: 0,9 con el grado I, que son dos pacientes; 1,75 con el III, que ya son tres; y 2,25 con el V. Con remedios propios, la mitad más, hasta 3,4, pero son tres preparados de la Mesa de Alquimia. Da 2 puntos en total, no por paciente. No hay pelea ni forma de morir: un golpe limpio paga 3,8 con el grado V, y además el cofre. **Son cuentas hechas con los números del código.** Lo que sí está medido: quien lee el libro cura siempre a todos, y con tres pacientes una de cada tres veces no le sobra ni una hora (líneas `CONSULTA` de la CI).

**La trama de Médico** (`clinic.plot_pay`). No se pelea en ningún capítulo. Acabarla paga diez encargos, igual por los dos lados. Lo que deja no es lo mismo: el cuaderno da hecho uno de los dos síntomas que cuestan, y con él sobran de media tres horas de cuatro en vez de una; el Invierno vale para cualquier profesión, quita la mitad de lo que quema arder y las hogueras, no la lava, y a cambio mojarse gasta un punto de hambre cada minuto y veinte. Medido (líneas `TRAMA cuenta` de la CI): se acaba por los dos lados, también con 26 errores y teniendo que pagar Leorio más horas siete veces.

**«¿Qué me falta?»** hace la misma cuenta del veredicto (§10) cambiando una sola cosa cada vez. No cuenta Hatsus ni esquivar, y lo dice. De los gigantes no hay cuenta que valga, porque mandan los reflejos: dice para qué nivel son, 60 y 75 (`giants.level`).

**Enemigos enormes** (`giants`). Kolumflower tiene 1200 de vida y 25 más por nivel; PilarDeath, 1400 y 20 más. Cerrados, un golpe tuyo les quita como mucho un 4 % de la vida; abiertos, un 10 %, y un 16 % si se abren del todo. Quieto se cae en 37 y 55 s, con 13 golpes; jugando bien se ganan en 54 y 70 s. La tabla, en [`DISENO-GIGANTES.md`](docs/DISENO-GIGANTES.md#lo-medido).

**En el Palacio** (`rebirth.first_*`). A la flor del primer renacer no se le baja del 40 %, y cerrada no le entra nada. Se deja pegar 30 s, o 12 golpes si llegan antes y han pasado 10 s. Cada vez que bebe te deja como mucho con la mitad de la vida, y luego con un cuarto, y da 7 s para curarse. Si te pilla en Ren, no te quita nada. PilarDeath pelea con sus números de siempre.

## 38. Los Hatsus de la aldea

Diseño: [`docs/DISENO-RAZAS.md`](docs/DISENO-RAZAS.md#los-seis-de-la-aldea-en-el-juego). Los números, en `race.village`.

| Hatsu | Aura | Recarga | Qué hace |
|---|---|---|---|
| Bandada | 24 | 20 s | 6 s, a 9 bloques. Deja sin ver y marcados a los enemigos; a una persona, 3 s sin ver como mucho |
| Niebla roja | 26 | 22 s | 2 s sin que nada le haga daño |
| Cañón del núcleo | 34, y más al cargar | 14 s | 15 de base a cada uno de la fila. Alcance de 12 a 20. Después, 6 s sin piezas |
| Burbuja | 28 | 24 s | 8 s, 3,5 bloques de radio |
| Desgarro | 28 | 9 s | Tres de 5 de base, a 4,5 bloques, y sangrando a nivel 3 |
| Dentellada | 26 | 10 s | 12 de base, a 4 bloques. Cura de un 2 a un 10 % de la vida |

**Lo que pegan, medido en la CI** (líneas `HATSU`), con quien usa el nivel y el equipo de las demás:

| Hatsu | Aura | Quita | Con qué se compara |
|---|---|---|---|
| Cañón del núcleo | 33 | 178 a cada uno | Bola de Nen: 159, con 5 s de recarga en vez de 14 |
| Cañón, con toda la carga | 99 | 534 | Bola de Nen: 473 |
| Desgarro | 27 | 178 a cada uno, entre los tres, y sangrando a 3 | Nova de Escarcha: 92 a cada uno, con 7,5 s. Ciclotrón, de Maestro: 210, con 10 s |
| Dentellada | 25 | 142, y cura 1,7 | Lanza de Sangre: 105 y cura 5, con 7 s |
| Bandada, Niebla roja y Burbuja | 23 a 27 | Nada | Ciegan, esquivan y dan aire |

**Por qué no sustituyen a los normales:** los tres que pegan quitan parecido a uno de su nivel y tardan más en volver. El Cañón da a toda la fila, y lo paga con casi el triple de espera que la Bola y con las piezas. Los otros tres no hacen daño, y recargan al menos el triple de lo que duran.

## 39. El torneo de la aldea

Medido en la CI (líneas `TORNEO`) con alguien de nivel 90 que solo usa la espada y se aparta a tiempo de lo que ve venir. Cada combate se juega dos veces: sin saber la regla y sabiéndola.

| | Vida | Sin saber | Sabiendo | Espadazos |
|---|---|---|---|---|
| **Bilina**, que se esconde | 395 | 97 s | 45 s | 162 y 74 |
| **Los Grin**, que se curan uno al otro | 395 entre los dos | 76 s | 36 s | 136 y 64 |
| **Kibara**, que no se mueve | 501 | 112 s | 66 s | 177 y 50 |
| **Pablo**, entre cuervos | 459 | 78 s | 51 s | 136 y 90 |

- **Lo que quitan.** Bilina y Kibara avisan de todo en el suelo: a quien se aparta no le dan ni una vez, y quien no se aparta cae. Contra Pablo y los Grin no se puede evitar todo: quitan entre 1,2 y 2,5 vidas enteras a lo largo de la pelea, así que hay que curarse o cubrirse.
- **Dos fallos que salieron al medirlo.** A Bilina, escondida, se le apagaba el aura, y sin aura no hay defensa: a ciegas se le hacía más daño que de frente. Y los Grin se curaban el golpe entero, antes de descontar su defensa: sin saber el truco, no se acababa nunca.

## 40. La forma de cada raza y «¿De dónde vengo?»

Medido en la CI (líneas `FORMA` y `ORIGEN`). Las cuatro formas de viaje no pelean: se mide lo que se mueven. Las dos de pelea se comparan con la misma persona sin transformarse, con sus Hatsus y su espada, contra un solo enemigo y durante 50 segundos, que incluyen los cinco que tarda en transformarse.

| | Medido | Tenía que ser |
|---|---|---|
| **Cuervo** | 12 bloques por segundo, 5 al subir y 1,4 al caer planeando | lo mismo |
| **Murciélago** | 9 bloques por segundo | lo mismo |
| **Lobo** | 13 bloques por segundo y saltos de 3 bloques | lo mismo |
| **Orca** | 16 bloques por segundo en el agua | lo mismo |
| **Armazón**, con el rayo del pecho al final | 77 % de lo que hace sin transformarse | entre 65 y 100 % |
| **Armazón**, abriendo el pecho siempre que puede | 105 % | 110 % como mucho |
| **Rampage** | 75 % | entre 65 y 100 % |

- **El Armazón pegaba de más.** La primera vez, abrir el pecho en cuanto se podía y volver a su cuerpo hacía un 124 %: salía a cuenta transformarse solo para el rayo. Se han bajado sus cinco golpes.
- **Rampage gana contra varios.** Los mollogones del clic, el abanico y agarrar dan a más de uno, y cada enemigo que cae alarga la forma. Contra uno solo, pelea peor que su dueño a propósito.
- **Quien te sigue en la visión** aguanta 31 segundos a nivel 45. Ahí se cuenta una historia: no es un combate para perder.

## 41. Rivales que piensan (`foe/`, secciones `minds`, `reflex` y `head` en `NenConfig`)

Diseño: [`docs/DISENO-RIVALES.md`](docs/DISENO-RIVALES.md). La regla es que **saber más no es pegar más**: lo que hace un rival por una costumbre es en vez de su golpe y en vez de su técnica.

| | |
|---|---|
| Darse cuenta de que cargas | 12 ticks con poco nivel, 7 desde el 60 |
| Contesta | El 65 % de las veces. El mismo, cada 6 s; entre todos, uno cada 1,5 s |
| Espera después su técnica | 3 s |
| Corta | 10 ticks de gesto. Pega ×0,6 |
| Choca, si no chocas tú | 46 ticks, y los 14 últimos con la línea marcada. Pega ×1,5 |
| Quien dispara | Lo que contesta quita la mitad |
| Se le cae lo que junta | Con un golpe del 6 % de su vida |
| Se aparta | Por debajo del 35 % de su vida. Vuelve con el 60 % o a los 8 s |
| Su doble | 8 s |
| Se cansa | A la tercera seguida. La cuarta la esquiva durante 28 ticks |
| A la cabeza | El 16 % de arriba. Pega ×1,25 |

Medido en la CI, de media en cuatro vueltas. El del Cazador de Élite es de una sola, con el último arreglo.

| Quién, y a qué nivel juegas | Quita por segundo antes | Ahora | Cargas que corta |
|---|---|---|---|
| Matón, 62 | 1,5 % | 1,5 % | 1 de 31 |
| Mercenario de Élite, 30 | 6,2 % | 5,9 % | 10 de 31 |
| Cazador de Élite, 30 | 1,7 % | 2,2 % | 9 de 31 |
| Guardia Real, 45 | 7,7 % | 6,7 % | 9 de 31 |
| Asesino a Sueldo, 15 | 8,2 % | 7,0 % | Ninguna |
| La Arteria, 30 | 4,6 % | 4,4 % | 10 de 31 |

Sale de las líneas `COSTUMBRE` con «antes quitaba». Cada uno se pasa 75 s delante de alguien quieto que carga sin parar, primero como eran antes y luego con lo que sabe. `RivalTests` falla si alguno quita un cuarto más que antes.

**El Cazador de Élite es el único que quita algo más.** Dispara, y a esa distancia falla más de la mitad de las flechas; lo que contesta no falla nunca a quien está quieto. Por eso quien dispara contesta con la mitad.

| Lo demás de las líneas `COSTUMBRE` | |
|---|---|
| La carga se corta, de lejos y de cerca | A los 29 ticks, y quita el 3 %. A los 21, y el 6 % |
| Lo que suelta si no chocas, quieto | Del 2 al 5 %. Apartándose, nada |
| Perder un choque contra él | El 6 %. Si lo ganas, pierdes lo mismo y él cae |
| Con cuánta vida vuelve si se le deja | El 63 %, a los 5,5 s. Con el Gyo se le encuentra antes, con el 30 % |
| El golpe escondido, quieto | El 3 %. Andando, nada |
| Cuánto tarda cada uno de los siete en contestar | Meruem, 7 ticks. Illumi, Hisoka, Razor y Neferpitou, 8 o 9. Uvogin, de 8 a 15. Pouf, en esta prueba no llegó a hacerlo |

**Reflejos.** Los golpes que ni te rozan van del 0 % con 25 niveles de ventaja al 85 % con 60. Lo medido, de las líneas `REFLEJOS`, a nivel 90:

| Quién | Por la cuenta | Medido |
|---|---|---|
| Matón | 85 % | Del 82 al 85 % |
| Guardia Real | 41 % | Del 41 al 45 % |
| Un Matón de la historia | 0 % | 0 % |

### Saber pelear (`foe/Tactics`, `minds.tactics`)

Cualquier enemigo corriente, según su nivel: [qué hace y cómo se le gana](docs/DISENO-RIVALES.md#saber-pelear). Las partes son de su golpe de siempre, menos donde se diga otra cosa.

| | |
|---|---|
| Entre un golpe suyo y el siguiente | 20 ticks, los de siempre, haga lo que haga en medio |
| Castigar un fallo | Pega de ×0,4 a ×0,6, según su nivel, cada 7,5 a 5 s. 9 ticks agachado |
| Ken | 2 s como mucho, cada 7 s. Si le pegas, devuelve ×0,8 a los 8 ticks. Cargando tú, se cubre la mitad de las veces |
| Ko | Pega ×1,6, o ×2 los tipos que de otro modo subirían su golpe un rato. Quita el 40 % de tu vida como mucho. 24 ticks de aviso, los 11 últimos con la línea marcada |
| Cuándo da el Ko | En 7 de cada 10 veces que le tocaría su técnica, teniéndote cerca. Nunca además de ella |
| Ren | 3 s, cada 11. Pega como en Ren y lleva un nivel de Al descubierto |
| Turnos | Dos de cerca y dos de lejos. Lo que hay que esquivar, de uno en uno y cada 2,5 s |

| Su aura, de 100 | |
|---|---|
| Recupera | 2 por segundo peleando, 10 sin pelear y 25 en Zetsu |
| Su técnica | 25 |
| Ko | 45, y 15 más si falla |
| Ken | 20 por segundo y 6 por golpe |
| Ren | 10 por segundo |
| Castigar un fallo | 6 |
| A cero | 2,5 s tambaleándose con un 45 % más de daño recibido. Vuelve con 50 |

**Los instructores y el Coliseo** saben lo mismo, pero cada uno lo suyo y no según su nivel: [§48](#48-abrir-y-parar-guardias-los-instructores-y-el-coliseo-nenguard-foeschools-secciones-guard-stance_mastery-y-rivals).

**Medido** en la CI, líneas `TACTICA`, el 2027-01-01. ⚠️ **Son de antes de la escala** ([§46](#46-lo-que-pesa-cada-cosa-en-una-pelea-nensystemweight-sección-weight-de-nenconfig)): quien juega va con espada, y ahora `TacticTests` lo juega a puño. Hay que repetirlos.

Quien solo pega, sin mirar nada, y quien se aparta cuando avisan. Entre «antes» y «ahora» solo cambia `minds.tactics.on`:

| Quién, y a qué nivel juegas | Solo pega: te quitaba → te quita | Mirando: te quitaba → te quita | Dura: antes → ahora |
|---|---|---|---|
| Delincuente con Nen, 13 | 13 → 20 % | 0 → 3 % | 4,2 → 4,2 s |
| Cazador Renegado, 24 | 35 → 17 % | 21 → 3 % | 5,6 → 5,6 s |
| Mercenario de Élite, 24 | 35 → 9 % | 30 → 2 % | 6,0 → 5,8 s |
| Mercenario de Élite, 45 | 32 → 44 % | 32 → 11 % | 8,1 → 8,9 s |
| Guardia Real, 45 | 53 → 47 % | 53 → 26 % | 10,2 → 11,2 s |
| El que te persigue, 45 | 13 → 46 % | 0 → 14 % | 11,0 → 12,2 s |
| Guardia Real, 62 | 40 → 34 % | 39 → 13 % | 7,9 → 9,1 s |
| **De media** | **32 → 31 %** | **25 → 10 %** | |

- **A quien no mira le cuesta lo mismo que antes. A quien mira, menos de la mitad.** Repetido a puño, con la escala puesta, en cuatro pasadas de la CI: a quien solo pega, 31 → 35 %, 25 → 27 %, 30 → 24 % y 28 → 28 %; a quien mira, 16, 12, 10 y 15 %. O sea, lo mismo, y lo que baila es la suerte: cinco peleas por enemigo no dan para más. `TacticTests` pedía que siempre saliera más, que era un cara o cruz. Ahora juega quince contra cada uno de los fuertes (es la cuarta pasada) y falla si a quien solo pega le sale un 30 % más barato.
- **Sube sobre todo quien te persigue,** que antes casi no quitaba nada. De nivel 24 para abajo, menos el Delincuente, baja: saltan atrás y pegan menos veces.
- **Después de esta prueba se arregló el salto.** A veces saltaban justo cuando les tocaba pegar y perdían el turno: por eso la media de quien solo pega no llegaba a la de antes, y `TacticTests` lo daba por malo. Ahora saltan a tiempo (`Tactics.leaves`), así que pegarán algo más que aquí.

Quieto y cargando sin parar, lo que te quita por segundo, en el mismo orden: 19,1 → 20,2 % · 8,2 → 8,3 · 11,2 → 11,2 · 8,7 → 7,4 · 10,4 → 8,3 · 8,8 → 5,5 · 9,2 → 6,8.

| Lo que hace | Medido |
|---|---|
| Quedarse sin aura | 50 ticks tambaleándose. Un golpe le quita 4,12 en vez de 2,84. Vuelve con el 50 % |
| Cubrirse | Un golpe le quita 0,26 en vez de 1,28. Lo devuelve a los 8 ticks y te quita el 5 %. Si se le deja, aguanta 40 ticks y pasa del 100 al 60 % de aura |
| Un Ko contra su guardia | Se la rompe: 40 ticks abierto |
| Su golpe fuerte | Cae a los 24 ticks. Quieto, te quita el 12 %. Apartándote andando, falla y se queda abierto |
| Castigar un fallo | Quieto, el 4 %. Apartándote, o pegándole mientras se agacha, nada |
| Descansar en Zetsu | 48 ticks, y vuelve con el 80 %. Si lo pillas, tarda 11 en ponerse en guardia |
| Apretar en Ren | 61 ticks |
| Cinco sueltos a la vez | Pegan 2 como mucho |

**Si sale demasiado duro,** lo primero que se toca es `minds.tactics`: `levels_later` retrasa todo, y `on` lo apaga. Si alguno tarda de más en caer, se le quita vida, no se le quita lo que sabe.

**Cada cuánto lanza su técnica un enemigo:** cada 160 a 280 ticks, de 8 a 14 s. El código decía de 80 a 140, pero Minecraft solo lo pregunta un tick sí y otro no. **El autor lo deja como está** (SP3, 2027-01-01): es lo que siempre se ha jugado, y ponerlo como decía sería darles el doble de técnicas.
Lo que se ha corregido es el texto y las cuentas: `RivalSheets` y `curva.py` usan ya el intervalo de verdad (`NenCombatGoal.AVERAGE_INTERVAL`).

## 42. Clones (`hatsu/trick/Clones`, `trickClone*` en `NenConfig`)

Lanzar con los tres de humo cuesta 2,5 veces el Hatsu y quita 1,3 veces lo que tú solo, así que rinde la mitad por cada punto de aura. Lo que da es pegar más en un momento y desde cuatro sitios, no salir a cuenta. Después se deshacen y empieza su recarga.

`CloneTests` lo comprueba con la Bola de Nen: falla si los cuatro quitan el doble que uno, o si no cuesta lo que dice. Lo medido sale en la línea `CLONES` de la CI.

## 43. Armas y venenos (`weapon/`, secciones `arms` y `venoms` de `NenConfig`)

La regla es del autor: el puño sigue siendo lo que mejor pelea. Por eso el techo de las armas es una espada de diamante sin encantar, 11,2 de daño por segundo:

| Arma | Golpe | Por segundo | Con lo suyo |
|---|---|---|---|
| Guadaña | 10 | 8,5 | 11,1 con lo que sangra |
| Katana | 6 | 10,8 | El corte que vuela pega 1,5 golpes, uno por cada golpe parado |
| Cadena | 6 | 7,2 | El enganche, 3, cada 4 segundos |
| Abanico | 5 | 8,5 | La ráfaga, 3, cada 2,5 segundos |

Salen de multiplicar, no de una pelea. `ArmTests.noneHitsHarder` falla si una pasa de la espada de diamante, y deja una línea `ARMA` por cada una. El Ko no suma lo que sangra ni mete veneno. Se pueden encantar, como cualquier arma.

Los venenos no hacen daño. El que más puede pesar es el de silencio, 3 segundos sin Nen cada varios golpes: a un jefe no se lo corta. El lento trae los otros cuatro con el doble de tiempo, pero 10 segundos tarde. **Sin medir:** cuánto acorta una pelea cada uno.

## 44. Golpes letales (`boss/fight/Doom`, sección `doom` en `NenConfig`)

Pedido por el autor: que los jefes finales tengan algo que tumbe de un golpe y cuesten de verdad. [Cuáles son y cómo se esquivan](docs/DISENO-GOLPES-LETALES.md).

**Por qué es daño exacto.** Un golpe que quitara ocho vidas *antes* de la defensa no mataría a quien va en Ken con netherita a nivel 100: le entra alrededor del 3 %. Así que va por `fusion/Blow`, sin postura, armadura ni resistencia. Quita dos veces la vida máxima (`doom.share`); un Tótem sigue salvando.

| | Cuántos | Avisa | Hasta ahora, quieto caía en |
|---|---|---|---|
| Calamidades | 2, y 4 despiertas | 3,5 a 6 s | 7 a 27 golpes |
| Kolumflower y PilarDeath | Al rugir, y cada 4 o 5 movimientos | 4,1 s; 3,1 y 2,3 s | 13 golpes |
| Los siete, versión fuerte | Cada 35 s desde la segunda fase | 2,7 a 3,6 s | — |
| Los siete, la primera vez | Ninguno | — | El golpe más fuerte, un 38 % |

**La distancia siempre cabe.** Quien juega en la CI tarda 7 tics en reaccionar y corre a 0,25 bloques por tic; el peor caso, cruzar la arena para pegarse a Meruem desde 14 bloques, pide 48 tics de los 72 que avisa. Contra Pap se corre contra un tirón que se come casi la mitad de la velocidad: 9,9 bloques de los 6 que hacen falta desde el sitio más cercano en el que se puede estar.

**Cómo se comprueba.** `DoomTests`: tumba con Ken, netherita, Resistencia IV y absorción. `ExpeditionCheck` y `GiantTests` los juegan con su fuerza de verdad: si uno le da a quien reacciona a tiempo, la CI falla. `BossCheck` cura a quien juega cada tic, así que ahí quitan un 90 %, se cuentan, y solo se perdona uno de cada cuatro.

**Medido en la CI** (líneas `ALIENTO` y `GIGANTE`, 2027-01-02). Quien reacciona a tiempo no se lleva ni un golpe, letal o no:

| | Quieto cae en | Jugando dura | Despierta dura |
|---|---|---|---|
| Brion | 33 s, 12 golpes | 86 s | 121 s |
| Hellbell | 48 s, 10 golpes | 97 s | 133 s |
| Ai | 37 s, 9 golpes | 99 s | 143 s |
| Pap | 22 s, 9 golpes | 101 s | 142 s |
| Caribdis | 23 s, 6 golpes | 109 s | 153 s |
| Nana | 43 s, 7 golpes | 112 s | 152 s |
| Tizne | 20 s, 7 golpes | 113 s | 192 s |
| Zobae | 79 s, 22 golpes | 114 s | 162 s |
| Kolumflower, nivel 60 | 26 s, 9 golpes | 58 s | — |
| PilarDeath, nivel 75 | 38 s, 9 golpes | 74 s | — |

Quien se queda quieto cae casi siempre antes de que llegue el primer letal: a esos los tumban los golpes de siempre, que ahora quitan un tercio más.

## 45. Los cazadores furtivos (`foe/Poacher`, sección `poachers` de `NenConfig`)

Diseño: [`docs/DISENO-FURTIVOS.md`](docs/DISENO-FURTIVOS.md). Crecen como los demás: los sueltos, con `foe_growth.loose`; los de un campamento o del puente, un nivel por cada cinco tuyos.

**Sueltos, en cuentas** (`curva.py`, igual que la tabla del §13; 🔀 sin medir en la CI): golpes de espada que aguantan · parte de tu vida que quita uno suyo.

| Enemigo | Su nivel | Tú 1 | Tú 12 | Tú 23 | Tú 39 | Tú 62 | Tú 100 |
|---|---|---|---|---|---|---|---|
| Ojeador | 3 → 43 | 4 · 11,2 % | 5 · 11,1 % | 5 · 5,8 % | 5 · 5,2 % | 5 · 5,5 % | 6 · 5,9 % |
| Trampero y rastreador | 12 → 47 | — | 6 · 11,0 % | 6 · 5,0 % | 5 · 4,4 % | 7 · 4,4 % | 6 · 4,4 % |
| Tiradora | 21 → 52 | — | — | 7 · 5,4 % | 6 · 4,4 % | 7 · 4,4 % | 6 · 4,2 % |
| Duelista | 23 → 54 | — | — | 8 · 7,3 % | 7 · 5,8 % | 9 · 5,7 % | 7 · 5,3 % |

Cada uno pega un poco menos que el de siempre de su nivel: Delincuente con Nen, Asesino a Sueldo, Cazador Renegado y Mercenario de Élite.

**Los dos que solo salen con su gente, también en cuentas:**

| Enemigo | Su nivel | Tú 23 | Tú 39 | Tú 62 | Tú 100 |
|---|---|---|---|---|---|
| Médico | 21 → 36 | 7 · 4,1 % | 6 · 2,9 % | 4 · 2,4 % | 4 · 1,9 % |
| Quien manda | 37 → 49 | — | 15 · 5,7 % | 11 · 4,6 % | 9 · 3,4 % |

La jefa tiene 1,25 veces la vida de otro que mande. En una compañía se suma a lo de siempre de quien la manda: el doble de vida y un 20 % más de golpe.

**Lo de cada uno** (de la configuración, sin jugar):

| | Aviso | Qué hace | Descansa |
| Silbido | 1,6 s parado | 10 s señalado. Lo oyen a 24 bloques | 15 s |
| Cepo | 1,2 s en abrirse | 1,5 s clavado y medio golpe. Dos a la vez, 12 s cada uno | |
| Tiro apuntado | 1,8 s, los últimos 0,7 sin seguirte | 1,5 golpes | 7 s |
| Cura | 3 s parado | 35 % de la vida, a quien tenga menos de la mitad | Una por pelea. Si se la cortan, 8 s |
| Guardia | 1,5 s en guardia y 0,7 para devolverla | 1,2 golpes. Si no caes, 2,5 s al descubierto | |
| Red | 1,3 s, 3 bloques de radio | 2,5 s casi sin andar. No hace daño | |

**Qué mirar en la CI:** las líneas `ENEMIGO` y `SUELTO` de los siete; `ESCUADRON … de furtivos` y `con la jefa`, que son las cifras que faltan en el §31; `LUGAR` del puente, y `FURTIVO`, que dice si cada cosa se esquiva reaccionando a tiempo.

## 46. Lo que pesa cada cosa en una pelea (`nen/system/Weight`, sección `weight` de `NenConfig`)

La regla es del autor (2027-01-01): **primero los Hatsus, después los puños con una postura y lo último las armas.** Antes, a nivel 100 y en un minuto, la espada hacía el 73 % del daño (264,7 de 364 puntos, línea `PAREJA ninguna` de la CI).

**Solo cambia contra quien domina el Nen.** Cuánto lo domina sale de su nivel: nada hasta el 12, entero desde el 22, y solo con el aura encendida. Contra un animal, un zombi, un aspirante del Examen o alguien de la calle, un arma quita lo de siempre.

| Con qué | Lo que entra, contra quien lo domina del todo | Aura que devuelve cada golpe entero |
|---|---|---|
| Un Hatsu, una Mau o un Ko | Todo | — |
| A puño, en Ten, Ryu o Ren | El 42 %, pero cada puñetazo lleva **3,75 + 0,025 por nivel** de más | 4. En Ren, 2 |
| Un arma con Shu | El 33 % | 1,3 |
| Un arma sin Shu, o a puño y en Ken | El 28 % | 1,3 |

**Y un tope: de una vez, un arma nunca le quita más que un puñetazo tuyo con aura, y sin Shu, algo menos.** Ni con Filo V, ni la mejor arma de caza, ni cayéndole encima con una maza. Sin él, una espada de netherita con Filo V y Shu empataba con el puño a nivel 100.

**Cómo se sigue por el código.** `WeightEvents` rebaja el golpe lo primero de todo. Después van el Ko, la Fuerza, la postura, el nivel y la defensa del otro, igual que antes, así que nada se cuenta dos veces. El Ko no se rebaja: compara lo suyo
con lo que trae el golpe y se queda con lo mayor. El aura vuelve en `Weight.landed`: como mucho una vez cada medio segundo, y nunca de un animal tranquilo ni de los tuyos.

**Por segundo, en Ten, contra quien domina el Nen.** Medido en la CI el 2027-01-02 (líneas `PESO`, build 3 de la #376), para un Emisor, contra alguien de tu mismo nivel. La columna del 20 se midió cuando la escala se notaba entera desde el 30:

| | Nivel 20 | 40 | 60 | 100 |
|---|---|---|---|---|
| Con todo: 15 s · un minuto | 11,6 · 10,0 | 8,4 · 5,4 | 15,6 · 9,3 | 27,7 · 18,5 |
| **De eso, los Hatsus**, según el tipo: 15 s | 41 a 56 % | 64 a 87 % | 68 a 92 % | 66 a 92 % |
| **De eso, los Hatsus**, según el tipo: un minuto | **28 a 46 %** | 50 a 71 % | 59 a 75 % | 63 a 84 % |
| Solo Hatsus: 15 s · un minuto | 5,4 · 2,1 | 6,4 · 2,0 | 13,4 · 4,1 | 26,2 · 11,4 |
| Solo a puño: Ten · Ren | 6,6 · 8,9 | 2,3 · 3,1 | 3,2 · 4,3 | 5,2 · 7,0 |
| Solo arma con Shu | 5,5 | 1,9 | 2,5 | 4,0 |
| Solo arma: Ten · Ren | 5,5 · 7,0 | 1,6 · 2,1 | 2,1 · 2,8 | 3,4 · 4,5 |

**Lo que se ha cambiado con esas medidas** (🟨, hasta la próxima CI son cuentas):

- **La escala se nota entera desde el nivel 22, no desde el 30** (`full_level`). A nivel 20 y en un minuto, los Hatsus del Conjurador eran el 28 % y los del Transmutador el 31 %: la regla del autor no se cumplía ahí, y `WeightTests` pide un tercio. Los demás tipos iban del 34 al 46 %. El límite no se ha tocado.
  Un golpe sin Hatsu contra uno de nivel 20 entra ahora un 28 % menos. Cuentas con lo medido: del **49 al 64 %** en 15 segundos y del **35 al 54 %** en un minuto, y todo junto quita de un 12 a un 20 % menos. Desde el 30 no cambia nada.
- **El Shu se nota siempre.** El tope de un arma era el mismo con Shu y sin él, y a nivel 20 las dos chocaban con él: 5,3 y 5,3. Ahora, sin Shu, el tope baja en la misma parte en que baja el golpe: un 15 % menos contra quien lo domina del todo.

Dos cosas que no salen como se pedía:

- **A nivel 20, en un minuto, los Hatsus no llegan a la mitad en todos los tipos.** Solo hay dos o tres de Principiante y 180 de aura. En 15 segundos, casi. `WeightTests` pide ahí un tercio, y la mitad desde el 40.
- **Lanzar sin pegar se queda seco.** Solo con Hatsus se gana a los puños en 15 segundos desde el nivel 40, y en un minuto desde el 60. Es lo que se busca: pegas para cargarte y rematas con un Hatsu.

**Contra quien no usa el Nen**, el arma hace lo de siempre y los puños con aura la igualan o la pasan un poco. Medido, por segundo y a niveles 20, 40, 60 y 100: a puño, 59,7 · 93,0 · 128,5 · 207,6; con un arma, 54,6 · 94,3 · 127,3 · 203,8; con todo, 76,6 · 122,6 · 196,8 · 363,2.

**Las alfas: un tope para los Hatsus** (`hunt.alphas.hatsu_per_second`). Su vida se cuenta en golpes (§13), y con la barra entera caían en **2 a 5 segundos** desde el nivel 60 (líneas `ALFA JUGADA`), sin tiempo para pelear. Más vida las haría eternas a puño y con un arma de caza.
Entre todos los Hatsus le quitan ahora, como mucho, **un 10 % de su vida por segundo**. Los puños, el Ko y las armas de caza entran como siempre. Con un 8 %, medido: de 9 a 11 segundos desde el 60, y de 13 a 26 a nivel 30. Con un arma de caza, 9 a 16, así que a nivel 100 el arma empataba con la barra entera o le ganaba por un pelo, que es al revés de la escala. Con el 10 %, también medido: de **7 a 11 segundos** desde el 60, de 12 a 26 a nivel 30, y siempre antes que con el arma. La Tarjeta ya lo cuenta.

**Los expedientes, con puños y Hatsus.** Medido en la CI, a los niveles de §37, y lo que falló:

| Quién | Sin saber la regla | Sabiéndola | |
|---|---|---|---|
| Dorian Pell | 30 s, 175 de vida | 30 s, 221 | **Fallaba una de cada tres veces.** Los Hatsus nunca se repiten, así que con la escala la regla solo tocaba a los puños, y a los dos segundos ya se le había olvidado. Ahora tarda cuatro. Cuentas: unos 40 s sin saberla, y sabiéndola igual que antes |
| Mirta Oscos | 36 s, 151 | 24 s, 191 | Bien |
| Corvin Geits | 58 s, 198 | 33 s, 263 | Bien |
| Los Blue | 91 s, 150 | 32 s, 189 | **Fallaba:** 130 s contra 159. Encerrados en un cuarto de cinco por cinco, de esquina a esquina hay casi seis bloques, y a más de cinco ya contaban como separados: saber la regla servía según dónde cayera cada uno. Ahora son seis y medio. Y con menos vida (de 0,5 a 0,4 de la de quien viene solo), que con la escala se hacía eterno |
| Iris Bronze | 33 s, 271 | 36 s, 350 | **Fallaba.** Con Fuerza 30, cada puñetazo empuja, y la sacaba del círculo a pie. Ya no la mueve nada que no sea un golpe a la carrera. Medido después: 156 s sin saberla y 42 sabiéndola. Es la más larga de todas, y casi no quita vida: a quien va a lo bruto lo cansa. Mirar jugando si se hace pesada |
| Lucio Merk | 78 s, 271 | 100 s, 350 | **Fallaba la prueba:** quien sabía la regla iba tras él, se salía del golpe y ya no le dejaba cobrar nunca. Ahora le espera quieto. Medido después: 73 s sin saberla y 37 sabiéndola |
| Bi Dueto | 44 s, 356 | 37 s, 359 | **Fallaba.** Solo recuperaba lo del último golpe, aunque lo que volvía fuera un Hatsu, y cada puñetazo la apartaba del sitio. Ahora cada eco devuelve lo que quitó el suyo, y nada la empuja. Cuentas: unos 80 s sin saberla y 42 sabiéndola |

**Lo que cuesta un encuentro suelto** en tu vida, quieto y sin curarte (`curva.py hatsus`, 🔀 en cuentas, con la escala entera desde el 22):

| | Nivel 12 | 23 | 30 | 39 | 50 | 62 | 100 |
|---|---|---|---|---|---|---|---|
| Con la barra entera | 6 % | 4 % | 5 % | 6 % | 3 % | 3 % | 1 % |
| Con un solo Hatsu | 11 % | 6 % | 11 % | 13 % | 13 % | 10 % | 3 % |
| Solo a puño | 22 % | 13 % | 20 % | 24 % | 34 % | 30 % | 12 % |
| **Solo con la espada** | 24 % | 15 % | 32 % | 40 % | 60 % | 49 % | 23 % |

Con la barra entera ya costaba lo mismo antes de esto. **Quien siga solo con la espada lo va a notar mucho desde el 30.** La curva D se hizo para quien no usa Hatsus (`PROPUESTA-DIFICULTAD.md`).

**Lo que toca el arma o el puño, repasado:**

| Qué | Cómo queda |
|---|---|
| Talismán del Potenciador, reliquias, linaje Krueger, Fuerza de las cartas y de los Hatsus | Suman lo mismo a los dos y al puño le luce más: a nivel 100, la reliquia de Meruem es un 65 % más a puño |
| Puño certero, Puños de brasa, Jajanken y la marca de las Letras | Mejor que antes: el puño ya pega |
| **Velocidad al golpear:** linaje Netero, reliquias de Illumi y de Neferpitou, talismán del Transmutador y Agilidad | A un arma, más golpes. **A puño, más aura por golpe**, en la misma parte: Minecraft no deja entrar más de dos por segundo y ya los da. Con el linaje Netero, un puñetazo devuelve 5 de aura en vez de 4 (decidido por el autor, PE3) |
| **Taladro en el brazo y Mandíbula ancha** | Su pega es golpear más despacio. A puño se paga igual: cada golpe devuelve esa parte menos de aura |
| **Armas de caza y su temple** | **Enteras contra lo que se caza**, también contra las alfas y las presas gigantes, que llevan aura (decidido por el autor, PE2). Contra personas y jefes, como cualquier arma |
| Filo y la maza | Cortas contra quien domina el Nen. Contra lo demás, enteras |
| Flechas, ballesta, tridente, maza y lo propio de las cuatro armas del mod | Pesan como el arma que las lanza |
| El Ko | Igual |
| Lo que se hace con aura: la hoja de la mano y las espinas | Pesan como el puño |
| El clic de las formas Armazón y Rampage | Como un puñetazo. Sus ataques, enteros. El daño de las formas sube de 1,35 a 1,55 (`FormTests` las compara con su dueño, que ahora pelea con la barra entera) |
| Lo que pegan los enemigos | No se ha tocado, lleven lo que lleven en la mano |

**El Coliseo:** la vida de los rivales pasa de ×2 a ×3,4 (`arenaHpBase`). Con Hatsus, los combates se quedaban en 3 a 10 segundos.

**Medidas de este documento que son de antes**, jugadas con la espada o a puño y sin Hatsus: §6, §13, §14, §20, §25, §31, §37, §39 y §40. Las líneas `JEFE`, `GIGANTE`, `COLISEO`, `TORNEO`, `EXPEDIENTE`, `SUELTO`, `ESCUADRON`, `FUSION`, `PAREJA`, `FORMA` y
`ORIGEN` se juegan ahora con `gametest/Hand`, que lanza los Hatsus que esa persona podría tener y pega entre medias. Las líneas `ENEMIGO`, `ALFA` y `EQUIPO` siguen contando **espadazos enteros**: dicen la vida que tienen, no lo que se tarda.

## 48. Abrir y parar guardias, los instructores y el Coliseo (`nen/guard`, `foe/Schools`, secciones `guard`, `stance_mastery` y `rivals`)

Qué se ve jugando, y quién sabe qué: [`DISENO-MAESTRIA.md`](docs/DISENO-MAESTRIA.md). 🔀 **Todo lo de aquí son cuentas** de [`maestria.py`](art_templates/balance/maestria.py), que lee los números del código. Sin medir: lo dirán las líneas `MAESTRIA`, `COLISEO` y `LECCION` de la CI.

| Las guardias | |
|---|---|
| Parar | Cambiar de postura en los 6 ticks de antes, y hasta 3 más con mala conexión. Entra el 50 % y vuelve un 5 % del aura. Con Ten, entra el 75 % y no abre a nadie |
| Entre una parada y otra | 10 ticks si aciertas, 20 si no. Desde Firme, 15 |
| Quedar abierto | 30 ticks con dos niveles de Al descubierto: un 30 % más. Ken y Ryu valen como Ten, y se pega sin aura. Después, 60 sin poder volver a estarlo |
| Ko que parte un Ken | Entre los ticks 8 y 40 desde que se carga. Devuelve la mitad de lo que costó |
| Ko cargado | Sin defensa de aura, ante una persona, un instructor en serio o un rival del Coliseo |
| Entre personas | La Resistencia que pase o falte de 50 cuenta un 33 %, y cargar un Hatsu suma la mitad. Sin tope de media vida (ME6) |

| Instructores en serio y rivales del Coliseo | |
|---|---|
| Duelo con un instructor | La vida y el golpe de un piso del Coliseo: a nivel 12, el primero, y cada nivel cuenta como 0,7 pisos |
| Enfadado | El 70 % de esa vida. Lo que tiene cada uno de especial cuenta un 40 % |
| Lo que quita de un golpe, como mucho | El 20 % de tu vida máxima. Parado, el 10 % |
| Sus Hatsus | Avisan 24 ticks, y 36 los grandes, que son uno de cada tres. Salen cada 120 ticks, el doble de espaciados que antes |
| Ken | Para el 60 % de lo que les llega |
| Ko | En vez de un Hatsu. Quien no los usa, cada 240 ticks |
| Coliseo | Golpe, +2 % por piso (antes, +3 %). Desde el piso 20, cada piso cuenta 0,15. Se cubren desde el 30 y dan un Ko desde el 100 |

**Por qué se toca el Coliseo.** Como estaba, un rival de los pisos de Nen soltaba cada 3 segundos, sin avisar, un Hatsu en área que quitaba el 105 % de la vida en el piso 200 y el 118 % en el 251. En todo el combate, unas cincuenta vidas enteras. Y sin Nen, el coste pasaba de una vida hacia el piso 60. Ahora, en el 200, quien solo pega pierde de 1,2 a 1,5 vidas; quien hace caso
a siete de cada diez avisos y para la mitad de los golpes, de 0,4 a 0,8.

**Por qué se tocan los instructores.** En un duelo caían en 2 segundos a nivel 60. Enfadados, en 2 a 4, y Uvogin y Meruem te quitaban casi tres vidas en ese rato. Ahora un duelo dura de 12 a 28 segundos, según su rango.

**Nadie pega más que antes por golpe**, con una excepción: a partir de nivel 30 o así, los golpes corrientes de un instructor en un duelo no quitaban casi nada, y ahora quitan lo que los de un rival del Coliseo. Los que quitaban más del 20 % son los que bajan.

**Entre personas.** De 60 contra 60, a quien solo pega, quien para 7 de cada 10 le gana 83 de cada 100 (antes, 69); de 45 contra 60, 69 (antes, 26); de 60 contra 100, 69 (antes, ninguna). De 30 contra 100 no se gana ni parando 9. La propuesta decía 89, pero sus cuentas eran de antes de §46.

**Si sale duro o flojo:** la vida, `arena.hp_base`; cuánto pegan, `arena.dmg_base`; cuánto sube con los pisos, `arena.late`; cada cuánto lanzan, `rivals.hatsu_pace`; y lo más que quitan de un golpe, `rivals.most`. Todo sin tocar lo que sabe cada uno.

## 49. Furnadoom (`caldera/FurnadoomFight`, `watch_*` en la sección `caldera` de `NenConfig`)

Para el **nivel 40**, que es lo que dice la Tarjeta (`watch_level`). Es una elección mía 🟨: nada dice a qué nivel se llega a una Caldera. Crece contigo, así que también se le puede ganar antes y después.

| Qué | Cuánto |
|---|---|
| Lo que aguanta | 600 y 18 más por cada nivel tuyo: 1320 al 40. Un 60 % más por cada persona que acompañe (`story_toughness`) |
| Lo que le entra con el horno cerrado, o por detrás | El 45 % de cada golpe |
| Con el horno abierto y por delante, a 60 grados a cada lado como mucho | El 150 % |
| Lo que pierde como mucho cada vez que lo abre | El 22 % de su vida. Al llegar, lo cierra de golpe |
| Lo que lo tiene abierto | 60 tics, después de cada llamarada |
| El palazo | El 22 % de tu vida entera, antes de tu defensa. Alcanza 3,4 bloques, a 80 grados a cada lado. Avisa 18 tics, y 16 desde la media vida |
| La llamarada | El 34 %. Alcanza 8 bloques, a 25 grados a cada lado. Avisa 26 tics, y 22 desde la media vida |
| Lo que descansa | 14 tics entre golpe y golpe, y 8 desde la media vida |

**El tope de cada vez que abre** está para que una barra entera de Hatsus guardada para ese momento no acabe la pelea en la primera llamarada. Obliga a verla abrirse unas cuatro veces.

**Cuánto dura** 🔀 **son cuentas mías, sin medir.** A nivel 40 y en un minuto, «con todo» son 17,8 por segundo (§46). Por Ten y por el nivel quedan unos 38, y solo entra el 45 %: unos 17. Quitando lo que se pierde apartándose, cerca de **minuto y medio sin saber la regla**. Sabiéndola
manda el tope: cuatro o cinco llamaradas, **de 45 a 60 segundos**. Lo dirán las líneas `FURNADOOM` de la CI, que juegan el mismo combate tres veces: quieto, pegando siempre por detrás y por delante con el horno abierto.

Lo que pide la prueba: que quieto se pierda; que por detrás se gane, tarde lo que tarde hasta cinco minutos; y que por delante se gane en 20 a 150 segundos, con dos golpes como mucho. Y que por detrás cueste al menos 1,25 veces más.

**No lleva golpe letal:** no es un jefe final (§44). **No da nada que pegue más fuerte:** 300 de XP de Cazador, una vez por mundo. Hisoka, que es de ese nivel, da lo mismo.

## 50. Las Maus (`nen/mau`, sección `mau` de `NenConfig`)

Qué hace cada una: [`DISENO-MAU.md`](docs/DISENO-MAU.md). La regla es del autor: **nunca sustituyen a un Hatsu**, y cuanto más fuerte, más recarga.

| Papel | Aura | Recarga, para todas a la vez |
|---|---|---|
| Ofensiva | 6 | 12 s |
| Abre hueco | 5 | 8 s |
| Para explorar | 4 | 6 s |

**Cómo se sigue el daño.** Lo que quita una Mau es `base × hatsu.damage_multiplier × auraScale(aura máxima)` (`MauHits.worth`), lo mismo que un Hatsu sin maestría. Entra como el de un Hatsu (`asHatsu`): cuenta entero (§46), no gasta el Ko, y después pasan la postura, el nivel y la defensa de quien lo recibe.

**El cambio a vida que se quita** sale de un Hatsu ya medido. Las Tijeras (`jajanken_scissors`) tienen una base de 5 y en la CI quitan 68,7 a nivel 40, en Ten: unos 13,7 por cada punto de base. Con eso 🔀 (**cuentas, sin medir**):

| | Base | De una vez | Por segundo |
|---|---|---|---|
| Tu elemento | 3,5, y lo que deje tu elemento | 48 | 4,0 |
| Rayo | 0,45 por toque, ocho toques | 49 | 4,1 |
| Pistola de Nen | 0,75 por bala, cinco balas | 52 | 4,3 |
| Marioneta | 3,5 | 48 | 4,0 |
| Granada y Disparo de corte | 0,5 | 7 | 0,9 |
| Manto, por cada golpe que te den | 0,5 | 7 | Lo que te peguen |
| Terreno | 0,25 cada segundo, seis segundos | 21 | 2,6 |

**Puño certero** no tiene base: multiplica por 1,3 tus puñetazos durante 3 segundos. Con ×1,5 sumaba 8,8 por segundo, y el Hatsu de Principiante más flojo hace 6,7.

**El tope.** El Hatsu de Principiante que menos pega de los que están para hacer daño es el Cristal (`aura_sense`): 7,1 por segundo sin cargar, medido en la CI. `MauTests.noneReplacesAHatsu` lanza el Cristal y todas las Maus que hacen daño en la misma sala, a nivel 40 y en Ten, y falla si alguna lo iguala. Las líneas `MAU` dicen cuánto.
La Cadena (`nen_chain`) se queda en 3,7 y no es la referencia: está para clavar a alguien, no para pegar.

**En un jefe**, lo que para, frena, ciega o ata dura un tercio (`hatsu.boss_control`), y lo que aparta empuja un tercio. Cortarle solo le baja la guardia: 30 ticks, que se quedan en 10.

**Por qué el Puño certero empuja menos de lo que pone.** `fist_push` es 0,6, pero Minecraft parte por la mitad lo que alguien ya se movía cuando le da su propio empujón. Quedan unos 0,3 de más.

**Si una sale floja o fuerte:** su base, en `NenConfig`; y si son todas las de un papel, su recarga. Con 12 segundos, una ofensiva llega al tope con una base de unos 6,2.

## 51. Alguien errante, con el Arma con voluntad (`happening/Wanderer`, `wanderer_*` en la sección `happenings` de `NenConfig`)

Todo es propuesta mía 🟨, menos el nivel 40, que es del autor.

| Qué | Cuánto |
|---|---|
| Con qué números pelea | Los de un enemigo corriente de los que te tocan, como alguien de un cartel de peligro 3, con 2,6 veces su vida. Es lo mismo que aguanta quien sale en un expediente |
| Lo que le entra mientras la espada para | El 40 % de cada golpe |
| Con la espada clavada | El 160 %, durante 70 tics |
| Barre, a menos de 4,5 bloques | El 15 % de tu vida entera. Alcanza 3,4 bloques y avisa 26 tics |
| Se lanza, de 4,5 a 11 bloques | El 22 %. Dos bloques y pico de ancho, y pasa dos y medio de donde estabas. Avisa 22 tics |
| Lo que descansa | 30 tics entre golpe y golpe |
| Lo que paga, además de la espada | Lo de un encargo de caza |

Las partes del 40 % y el 160 % y los 70 tics son las de La Estatua (`dossierStill`, `dossierOpen`, `dossierOpenTicks`), que ya están medidas: en la CI del 2027-01-01, a espada y a nivel 60, 98 segundos sin saber la regla y 43 sabiéndola (líneas `EXPEDIENTE roen`). Eso era antes de la escala de §46.

**Cuánto dura esta, por medir.** `WandererTests` la juega dos veces a nivel 45, con puños y Hatsus: pegando siempre de cerca, y separándose para que se lance. Saldrá en las líneas `SUCESO wanderer`. Lo que pide: que sin saber la regla se gane antes de cinco minutos; que sabiéndola se
gane en 10 a 120 segundos, con dos golpes recibidos como mucho; y que sin saberla cueste al menos 1,3 veces más por punto de vida.

**La espada no pega más que antes:** es la de siempre, con el daño de una de diamante (§46).

## 52. La ventaja de cada raza y sus atributos (`race/gift/`, sección `race` en `NenConfig`)

Diseño: [`docs/DISENO-RAZAS.md`](docs/DISENO-RAZAS.md#la-ventaja-de-cada-raza). Los números son míos 🟨. Las cuentas siguen el código; lo medido en la CI lo dice al lado (líneas `RAZA`, #376).

**Los atributos.** Lo mejor, +10 puntos (`attribute_better`); lo peor, −10 (`attribute_worse`), entre 0 y 100.

| Diez puntos de… | Más | Menos |
|---|---|---|
| Percepción (vampiros, lobos) | Gyo y En, +5 % de lo que valen sin entrenar | — |
| Agilidad (vampiros, lobos, caníbales) | Correr +2 %. **Golpear, igual** | Correr −2 % y golpear un 1,5 % más despacio (autómatas) |
| Resistencia (caníbales, autómatas) | 1 punto de vida, y Ten aprovecha 4,5 puntos más de cada 100 | Lo mismo, al revés (vampiros) |
| Aura (gente del agua) | +3 % de aura máxima. **El daño de un Hatsu, igual** | — |
| Control (gente del agua, autómatas) | Un 2 % más barato y +3 % de aura que vuelve | Lo mismo, al revés (lobos, caníbales) |
| Fuerza | — | Un 3 % menos de daño a puño y de Ko (gente del agua) |

**Por qué nadie pega más fuerte.** El daño se calcula con `HunterAttributes.blow`, que es lo entrenado o, si la raza lo baja, lo que quede. Lo que la raza sube no entra ahí. Vale para los puños, el Ko, la velocidad de golpe y el aura máxima que escala un Hatsu. Y para dos premios de los atributos, que se ganan con lo propio: el crítico tras esquivar (Agilidad 90) y uno de cada cinco Hatsus a mitad de precio (Control 60). Los demás premios sí se adelantan.

**Lo que sí cambia, y hay que vigilar:** con más Aura y Control se lanzan **más** Hatsus. En un minuto de pelea, contando el aura llena y la que vuelve, a la gente del agua le caben un **6 % más** que a una persona igual de entrenada, y a un autómata un 3 %. Con todo a 100, nada. **La CI mide lo mismo**, con 50, 85 y 100 puntos. Con el cuerpo mojado se suma lo que ya daba el agua (§33). La prueba falla si pasa del 10 %. Antes era un **17 %** entre 50 y 59 de Control, porque los diez de la raza les
adelantaban el premio de 60: por eso ahora se gana con lo propio.

**Nueve Hatsus (autómatas).** La novena ranura no sube lo que pega ninguno (`hatsu/Loadout.slots`). La cuenta juega la misma pelea con ocho y con nueve, lanzando siempre lo mejor que esté listo, a niveles de 40 a 100, con los seis tipos y nueve valores de Control: 378 parejas. Se repite con
`python3 art_templates/balance/curva.py ranuras`.

| Cuánto más quita que una persona igual | 15 segundos | Un minuto | Tres minutos |
|---|---|---|---|
| Solo la novena ranura, a puños y Hatsus | De media, igual. Como mucho, 5 % | De media, igual. Como mucho, 1 % | De media, igual. Como mucho, menos de un 1 % |
| La raza entera, a puños y Hatsus | 1 %. Como mucho, 13 % | **1 %. Como mucho, 6 %** | 1 %. Como mucho, 7 % |
| La raza entera, sin dar un puñetazo | 1 %. Como mucho, 13 % | 2 %. Como mucho, 10 % | 3 %. Como mucho, 11 % |

**Lo que se acaba es el aura, no los Hatsus.** Con ocho en la barra ya casi siempre hay uno listo cuando se puede pagar, y el noveno es el peor de los nueve. Solo se nota al empezar, con el aura llena.

**Lo que he bajado** 🟨. Con el premio de 60 adelantado por la raza, un autómata con 50 a 59 de Control quitaba hasta un **17 %** más en un minuto, y un 20 % sin puños. Pasaba del 10 %, y no por la ranura sino por el premio. Ahora se abre con el Control propio. La Tarjeta lo dice al lado: «sin lo que te da tu raza».

**Medido en la CI** (`GiftTests.nineAgainstEight`, una pelea por tipo, a puños y Hatsus). Cuánto más quita un autómata que una persona igual:

| | 15 segundos | Un minuto |
|---|---|---|
| Nivel 55 | De media, 4 %. Entre −1 % y +16 % | **De media, 3 %.** Entre −2 % y +10 % |
| Nivel 100 | De media, 9 %. Entre −5 % y +29 % | **De media, 2 %.** Entre −5 % y +9 % |

Sale algo más que en las cuentas: 2 o 3 % de media en un minuto, no 1 %, y un tipo llega al 10 %, no al 6 %. En 15 segundos el que más se escapa es el conjurador, a nivel 100. Hay azar: es una sola pelea por tipo. La prueba falla si en un minuto pasa de ×1,10 de media, o uno solo de ×1,15.

**Las ventajas:**

| | Cuánto |
|---|---|
| **Deuda de sangre** | 24 000 ticks (un día), 5 deudores, la gota a 48 bloques |
| **De charco en charco** | 160 bloques entre los dos, 20 ticks agachado, 400 de espera, el 10 % del aura máxima |
| **La luna manda** | Llena, golpes ×0,85 · casi llena, correr +8 % sobre su 8 % · media, olfato ×2 (64 bloques) · fina o nueva, lo notan a ×0,7 de distancia |
| **Eres lo que comes** | De 120 s con una D a 300 con una SS. Aura que vuelve ×1,25, correr +10 %, explosiones ×0,5, hambre ×0,5 |

Lo que más aguante da es la luna llena, uno de cada ocho días, y cae justo el que el lobo no puede usar ni Zetsu ni In. Ninguna ventaja toca lo que pegas.

**Qué mirar en la CI:** las líneas `RAZA`. Con cada raza a 50, 85 y 100 puntos dicen lo que quita un golpe, lo que quita la Roca sin cargar, los golpes por segundo, la vida y el aura para un minuto. Y una por ventaja, con lo que se mide al usarla. Las de nueve contra ocho son `RAZA automata a nivel 55` y `a nivel 100`.

## Pendientes de balance (ideas)
- Posible buff visible del desbloqueo (si en juego no "se nota" el salto a tier diamante).
- Afinar vida de Meruem: con su perfil ronda 1160 a nivel 39 (la nota anterior de ~245 no contaba el perfil).
