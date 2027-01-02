# Ampliar el mod: un Hatsu, un uso de Shu, un gesto…

Qué se toca para añadir algo a este mod, en qué orden y quién avisa si te dejas un sitio. Es para quien llega sin conocerlo. Las reglas de [`AGENTS.md`](../AGENTS.md) mandan sobre esto.

| Quiero… | Copio | Punto |
|---|---|---|
| Un Hatsu | [`HatsuInstantaneo`](../art_templates/plantillas/HatsuInstantaneo.java), [`HatsuCargado`](../art_templates/plantillas/HatsuCargado.java), [`HatsuProyectil`](../art_templates/plantillas/HatsuProyectil.java) o [`HatsuMantenido`](../art_templates/plantillas/HatsuMantenido.java) | [1](#1-un-hatsu) |
| Un uso de Shu | [`ShuUso.java`](../art_templates/plantillas/ShuUso.java) | [2](#2-un-uso-de-shu) |
| Un gesto del jugador | [`Gesto.py`](../art_templates/plantillas/Gesto.py) | [3](#3-un-gesto) |
| Una carta | Una línea y un método | [4](#4-una-carta) |
| Un sonido | Una línea y una función | [5](#5-un-sonido) |
| Un arma o un veneno | Una línea y lo que hace | [8](#8-un-arma-o-un-veneno) |
| Un enemigo corriente, o cambiarle los números | Las cuentas de [`curva.py`](../art_templates/balance/curva.py) | [6](#6-la-dificultad-de-los-enemigos) |
| Lo que pide un instructor | [`GonErrand`](../src/main/java/com/myhunterxh/mentor/meet/GonErrand.java) | [7](#7-el-encargo-de-un-instructor) |
| Una letra de Nen | Una entrada de [`Glyph`](../src/main/java/com/myhunterxh/letter/Glyph.java) | [9](#9-una-letra-de-nen) |
| Una Mau, o cambiar una | Una línea de [`MauRegistry`](../src/main/java/com/myhunterxh/nen/mau/MauRegistry.java) y su método | [11](#11-una-mau) |

## Cómo se trabaja

1. **Mira si ya está hecho**, programado o modelado: [`LO-QUE-YA-HAY.md`](blockbench/LO-QUE-YA-HAY.md).
2. **Copia la plantilla** y cambia lo que lleve `◆`. Sale de código que ya funciona: la cabecera dice de cuál.
3. **Pregunta qué falta**, las veces que haga falta. No escribe nada y tarda menos de un segundo:

```
python3 art_templates/plantillas/que-falta.py hatsu <id>        también shu, gesto, carta, sonido y mau
python3 art_templates/plantillas/que-falta.py todo              todo el mod, y enseña solo lo que falta
python3 art_templates/plantillas/que-falta.py nuevo hatsu <id> --tipo EMITTER --rango AVANZADO --como proyectil
```

La última enseña la plantilla con el nombre puesto y la línea de cada lista, para copiarlas. `--como` puede ser `instantaneo`, `cargado`, `proyectil` o `mantenido`.

**Antes de subir,** lo que la CI tardaría diez minutos en decir, en dos segundos:

```
python3 art_templates/codigo/imports.py      clases usadas sin importar, en lo que has cambiado
python3 art_templates/codigo/llamadas.py     llamadas a métodos que no existen o con otros datos
python3 .github/registro_antes.py            lo que tumbaría el juego al arrancar
```

4. **Sube el PR en borrador.** Aquí no se puede compilar: lo hace la CI, que además pasa las pruebas ([`CI.md`](CI.md)).

**Lo que diga `✔` está puesto, no probado.** Que funcione lo dice la CI, y que guste, el autor.

**Los archivos de Java** cuelgan de `src/main/java/com/myhunterxh/`, y los de textos y dibujos, de `src/main/resources/assets/myhunterxh/`.

---

## 1. Un Hatsu

### Antes de escribir

Decide cinco cosas y enséñaselas al autor:

| | |
|---|---|
| **Qué hace que ningún otro haga** | Los que hay, medidos, en [`HATSU_MECHANICS.md`](HATSU_MECHANICS.md) |
| **Tipo y rango** | El tipo es el de quien lo enseña. El rango manda en cuánto cuesta, cuánto pega y lo espectacular que se ve |
| **Quién lo enseña** | [Más abajo](#quién-lo-enseña). Ninguno se queda sin instructor |
| **Cómo se lanza** | La tabla siguiente |
| **Cómo se ve** | Una frase para la silueta y otra para el movimiento, como pide [`RECETA-HATSUS.md`](blockbench/RECETA-HATSUS.md) |

### Cuál copiar

| Si… | Copia | Por qué ese |
|---|---|---|
| Sale al pulsar | `nen_chain`, plantilla `HatsuInstantaneo` | Apunta, clava, daña y avisa, y nada más |
| Se carga y se suelta | `jajanken_rock`, `HatsuCargado` | Daño, alcance y cráter crecen con la carga |
| Vuela | `nen_punch_ranged`, `HatsuProyectil` | El proyectil de casa, sin añadidos |
| Dura mientras aguantas la tecla | `lightning_palm`, `HatsuMantenido` | Un golpe cada medio segundo, con su aviso |
| Va en dos toques | `dowsing_chain` | El estado vive en `hatsu/TwoStep`: `markPrimed` en el primero, `isSecondTap` en el segundo |
| Se conjura y sale solo | `aura_burst` | `castMode()` devuelve `CAST_TIME` y el efecto va en `execute` |
| Deja una zona | `flame_field` | `NenZone.spawn` ya cobra el daño como de esa técnica |
| Hace daño más tarde | `smoky_jail` | Lo aplazado va con `MauEffects.add`, y el daño, dentro de `asHatsu` |
| Cura | `medical_nen` | Busca a los tuyos con `Aim.friend` y se corta cuando no hay a quien curar |
| Es de una raza | `race/birth/CableArm.java` | [Más abajo](#uno-de-nacimiento) |

### Los sitios, en orden

| # | Qué decides | Dónde | Quién avisa si falta |
|---|---|---|---|
| 1 | Qué hace, aura, recarga y aura de aprenderlo | `hatsu/techniques/<Rango>Hatsu.java`, dentro de `register()` | No existe |
| 2 | **Su ficha: todo lo demás que el juego sabe de él** | Una línea en `hatsu/HatsuSheets.java`, [dentro de quien lo enseña](#la-ficha) | `AttributeTests.everyTechniqueHasAPose`, si no está |
| 3 | Cómo se comprueba | `gametest/HatsuTests.java`, `TRIALS` | La misma: «no tiene prueba» |
| 4 | Nombre, qué hace, para qué sirve y cómo se usa | `lang/es_es.json` y `en_us.json`: `hatsu.myhunterxh.<id>`, `.desc`, `.use` y `.howto` | **Nadie** |
| 5 | El icono, 32×32 | `textures/gui/hatsu/<id>.png`, con su función en `art_templates/hatsu_icons/generar.py` | `ServerSmokeTests.everyTechniqueHasIcon` |
| 6 | Cómo se ve | `client/hatsu/<Nombre>Fx.java` y su línea en `client/hatsu/Looks.java`. Al ponerlo se quita `.undrawn()` de su ficha | `ServerSmokeTests.hatsuLooksMatch`, si no dicen lo mismo |
| 7 | La ficha y el ensayo de su dibujo | `art_templates/hatsus/hatsus.json` | `python3 art_templates/hatsus/ficha.py`, a mano |
| 8 | Sus fotos | `client/dev/ClientCheck.java`, una línea `look(…)` | **Nadie** |
| 9 | Los papeles | Una lámina con los iconos, `hatsu_icons/lamina.py`. Su fila en `HATSU_MECHANICS.md`, `CHANGELOG.md` y [`SEGUIMIENTO.md`](SEGUIMIENTO.md) | **Nadie** |

**Sale solo:** equiparlo, la barra, el árbol, su página del Libro, las mejoras de la rama y la voz al lanzarlo (va por el tipo).

### La ficha

Antes eran siete listas en siete archivos. Ahora es una línea, y las listas salen de ella:

```java
is("jajanken_rock", ROCK).wound(Wound.BLUNT).element(Element.GOLPE).clash(6)
```

| Se escribe | Qué dice | Quién avisa |
|---|---|---|
| `is("<id>", GESTO)` | [El gesto al lanzarlo](#el-gesto). Es lo único que llevan todas | `AttributeTests.everyTechniqueHasAPose` |
| `.again(GESTO)` | El del segundo toque, si no es el mismo | **Nadie** |
| `.element(Element.…)` o `.ownElement()` | De qué está hecho, o que es el de quien lo lanza | **Nadie** |
| `.wound(Wound.…)` | Qué herida deja al cazar. Sin esto, de aura | **Nadie** |
| `.clash(bloques)` o `.noClash()` | Si se carga o se conjura, con cuánto choca o que no choca | `ClashTests.everyChargedOneIsDecided` |
| `.alone()` | Solo te toca a ti: esconderlo con In no sirve | `HatsuTests.everyTechniqueWorks`, si sobra y si falta |
| `.undrawn()` | Todavía no tiene su dibujo | `ServerSmokeTests.hatsuLooksMatch` |

**Va dentro del `teaches(…)` de quien lo enseña**, en el orden en que se aprende. Los de nacimiento y los de la aldea no los enseña nadie: van en `birth(…)`.

### Escribirlo

- **Apuntar** es de `hatsu/Aim`: `target`, `point`, `near`, `friend`. Nunca a mano: se colarían tus mascotas o alguien tras una pared.
- **Clavar, empujar y cortar el Nen**, con `NenControl`. **Cegar, confundir y dominar**, con `MobMinds`: esos efectos de Minecraft no le hacen nada a un enemigo.
- **El daño pasa siempre por `scaled` o `scaledCharged`.** Si es un puñetazo, además por `HunterAttributes.meleeMult(cap)`, para que cuente la Fuerza y no el arma.
- **Si no se puede usar, `return fail(p, "motivo")`**: ni gasta ni recarga, y dice por qué. Un motivo nuevo pide su texto, `hatsu.myhunterxh.fail.<motivo>`.
- **Lo que pase después de lanzarlo** va dentro de `asHatsu(id(), …)`. Si no, ese daño no lleva ni su elemento ni su herida.
- **Los números.** `AGENTS.md` los pide en `NenConfig`, y así están los de nacimiento. Los otros 62 llevan el aura y la recarga en su línea y el daño en su código, y la plantilla sale de ellos. Lo que se vaya a retocar jugando, mejor en `NenConfig`.

### Quién lo enseña

Una sola lista: la de su rama, su `teaches(…)` de `HatsuSheets`. De ahí la sacan también el Libro, el Teléfono y quien le roba una técnica. La primera de la lista es la raíz: viene al abrir la rama. Las demás cuelgan de ella: piden usarla y vínculo, y cada una más que la de antes. Todo lo que se pide sale de `mentor/Learning`.

**Caben cuatro, y ocho instructores ya las tienen:** Killua, Leorio, Biscuit, Hisoka, Razor, Silva, Meruem y Ging. La cuarta pide 60 usos de la raíz y vínculo 45, y es la que puede regalar La Vena (`HatsuUmbrellas.isRare`).
Para un Hatsu nuevo hay tres caminos, y elige el autor:

| Camino | Qué cuesta |
|---|---|
| Ser la cuarta de quien tiene tres | Su ficha, la última de esa rama, y cambiar la cuenta en `MentorTests.eightTeachersHaveAFourth` |
| Cambiar una de las que ya enseña | Decidir qué pasa con quien ya sabía la otra |
| Un instructor nuevo | `mentor/Teacher`, `registerMentor` y su perfil de combate en `ModEntities`, su rama, `story/Speaker`, `phone/Bestiary`, su piel, dónde vive y sus textos. Los suyos los mira `MentorTests.teachersHaveTheirWords` |

**Si todavía no se sabe quién,** su ficha va en `waiting(…)`, al final de `HatsuSheets`: funciona y se prueba, pero jugando no sale. Se aprende con `/hxh hatsu learn <id>`.

Una quinta no cabe: ni en `UmbrellaTreeScreen`, que tiene los sitios contados, ni en `TrainingScreen`.

Puede enseñar una de otro rango: Illumi enseña la Aguja Hipnótica, que es avanzada, y Silva, que es maestro, la Cadena de Rayo. Lo que pide sale del rango de la técnica, no del de su instructor.

### Lo que se decide y no avisa nadie

| | Cómo se decide |
|---|---|
| **Elemento** | Si moja, quema, hiela, envenena, sopla, electrocuta o golpea, va en su ficha, `.element(…)`. **Y tiene que dejarlo de verdad.** `HatsuTests` lo comprueba con agua, fuego y hielo; los demás, a ojo. Si no hace daño, llama a `Elements.touch`. Si es el de quien lo lanza, `.ownElement()`. Más en [`DISENO-ELEMENTOS.md`](archivados/DISENO-ELEMENTOS.md) |
| **Herida** | `.wound(…)`: `BLADE` corta, `POINT` pincha, `BLUNT` golpea y `FIRE` quema. Sin decirlo cuenta como `AURA`, y al cazar no estropea lo que debería. La Bola de Nen es de aura a propósito |
| **Choque** | `.clash(bloques)`, si va de frente contra alguien: algo menos de lo que alcanza a media carga. `.noClash()`, si cura, mejora, invoca o deja una zona. Más en [`DISENO-CHOQUE.md`](archivados/DISENO-CHOQUE.md) |

### El gesto

Elige uno de `CastFocus` por dónde se junta la energía: el puño (`FIST`), una palma o las dos (`PALM`, `PALMS`), el dedo (`FINGER`), la mano en alto (`SKY`), el suelo (`GROUND`)… **Uno nuevo solo si ninguno vale**: es [otro trabajo](#3-un-gesto). Si se mantiene, el gesto necesita su `.channel`: eso no lo mira ninguna prueba, y `que-falta.py gesto` sí.

### Cómo se ve

Lo cuenta entero [`RECETA-HATSUS.md`](blockbench/RECETA-HATSUS.md), con sus plantillas. Aquí solo lo que toca al código:

- **El golpe se avisa** con `HatsuLook.blow(p, id())…send()`, o con `drawnAs` si es un proyectil. Uno que se mantiene manda un `.pulse()` por golpe: a los 1,5 segundos sin ninguno, su dibujo se apaga.
- **`HatsuLook.before(…)` es solo para quien tiene lo 3D apagado.** Mientras su ficha diga `.undrawn()`, no se ve nada: ni dibujo, ni esas chispas.
- **Se enseña al autor antes de meterlo.**

### Su prueba

`HatsuTests` lo lanza como lo lanzaría alguien de nivel 40. Hay dos enemigos: uno a cuatro bloques, justo delante, y otro a su lado.

```java
trial("mi_hatsu", s -> s.hits(14));                                      // daña al de delante
trial("mi_hatsu", s -> s.hitsBoth(20) + s.foeHas("bound", "slowness:3"));  // a los dos, y le deja efectos
trial("mi_hatsu", s -> s.p.setHealth(6), s -> s.check(s.healed >= 10, "cura " + s.healed));  // con algo que preparar antes
TRIALS.put("mi_hatsu", new Trial(2, s -> {}, (s, t) -> {}, s -> s.hits(6)));  // dos toques
```

Además mira sola que gaste, que recargue, y que cargado haga por lo menos un 20 % más. Deja una línea `HATSU` en el registro, y otra con `+` si se carga: **de ahí salen las cifras de los documentos**.

### Cuánto pega y cuánto recarga

**La regla del autor: cuanto más fuerte, más recarga. Y uno nuevo no sustituye a los que ya hay**: hace algo distinto, no lo mismo con más daño.

Daño de un toque, a un solo enemigo, medido en la CI:

| Rango | La mayoría | Recarga | Lo que más pega |
|---|---|---|---|
| Principiante | de 55 a 115 | de 2 a 8 s | Palma del Rayo, 330, pero aguantando cinco segundos de cerca |
| Avanzado | de 55 a 205 | de 5 a 12 s | Tormenta de Golpeos, 206, y es la que más recarga de las que pegan |
| Maestro | de 135 a 225 | de 8 a 20 s | Bomba Rosa, 376, con 15 s |

1. Busca en `HATSU_MECHANICS.md` los tres más parecidos, de su rango y de su manera de lanzarse.
2. Si pega más que ellos, recarga más que ellos. Mira también el daño **por aura**: lo normal va de 3 a 6.
3. Si además clava, corta el Nen o cura, eso se paga: menos daño o más recarga.
4. Un apoyo no se puede llevar puesto siempre: recarga más de lo que dura.
5. Con la línea `HATSU` de la CI delante, se corrige. **Antes de eso, las cifras son un cálculo**, y se dice.

`StarTests.nothingLocksItself` pone un tope: que las pruebas de estrella no pidan más de 25 minutos solo de recarga.

### Uno de nacimiento

Es el que trae una raza. Pide lo mismo, con estos cambios:

| | |
|---|---|
| **La técnica** | Su clase en `race/birth/`, que hereda de `BirthHatsu`, y su línea en `Births.register` |
| **Los números** | En `NenConfig`, con los demás `birth…`. La recarga, en `rest()` |
| **Quién lo enseña** | Nadie. Su ficha va en `birth(…)`, al final de `HatsuSheets` |
| **Textos** | Uno más: `birth.myhunterxh.<id>.price`, lo que se paga. Aquí sí avisa `BirthTests.everyRaceIsBornWithOne` |

**El de la aldea** es igual, pero hereda de `VillageHatsu`, va en la segunda lista de `Births.register` y sus números están en `race.village`. No se despierta solo: lo da `Births.teach`. Lo que tiene que hacer y lo que no se prueba en `VillageTests`.

### Verlo

`/hxh hatsu learn <id>` lo aprende sin pedir nada. Las fotos de un borrador se piden solas con `gh workflow run build.yml --ref <rama> -f que=lanzados` (o `cuerpo`, `mente`, `hatsus`, según en qué lista de `ClientCheck` lo pongas). Si tarda más de cinco segundos y medio en acabar, va también en `LONG`: si no, la foto falla.

---

## 2. Un uso de Shu

Lo que hace un arma o una herramienta mientras lleva el aura. Se elige uno por tipo, y hay 33.

| # | Qué decides | Dónde | Quién avisa si falta |
|---|---|---|---|
| 1 | El nombre y para qué arma | `shu/ShuApp.java`, con los de su tipo | No existe |
| 2 | Qué hace | La tabla siguiente | **Nadie**: se podría elegir y no haría nada |
| 3 | Que cuente para el Emblema, a los 200 usos | `ShuMastery.record(player, ShuCategory.X)`, solo cuando ha servido | **Nadie** |
| 4 | Nombre y qué hace | `shu.myhunterxh.app.<id>` y `.desc`, en los dos idiomas | **Nadie** |
| 5 | Su prueba | `gametest/AdjustTests.java`. Copia `theWaveEnds` | **Nadie**: hoy 27 de los 33 no tienen ninguna |

| Arma | Dónde va el efecto | Copia |
|---|---|---|
| Espada | Una rama en `shu/ShuSword.onHit` | `BLEED`. El Emblema ya lo cuenta `CombatNenEvents` |
| Mazo | Una rama en `shu/ShuMace.apply` | `SEISMIC_WAVE`, por su freno |
| Pico, hacha y pala, al romper bloques | Una rama en `events/ShuMining.onBreak` | `VEIN`. El Emblema ya lo cuenta ahí |
| Pala y azada, con clic derecho | `events/ShuShovel`, `events/ShuFarming` | `AUTO_PATH`: pregunta, hace, suena, cuenta |
| Arco, tridente y caña | `events/ShuRanged`, `ShuTrident`, `ShuFishing` | El que más se parezca |

- **Con una herramienta se pregunta `ShuEffects.has`, no `active`:** desde el cuarto renacer caben dos usos, y `active` solo ve el primero.
- **Lo que hiera a otros vuelve a entrar por el mismo sitio.** La onda del mazo se llamaba a sí misma sin fin. Pon un freno como `ringing`, en `ShuMace`.
- **El Shu da maña, no fuerza.** No sube el daño del golpe. La única excepción, el Golpe Perforante, gasta el Shu entero.
- **El Sello de Shu es para siempre.** Si tu uso gasta el Shu, haz como el Golpe Perforante: con el Sello, espera en vez de borrarlo.
- **Un arma que hoy no está** es una entrada en `shu/ShuCategory` (qué objetos son, y si es herramienta), su texto `shu.myhunterxh.category.<clave>` y su icono en `client/screen/ShuSelectScreen.icon`. Sin el icono no compila.

### Su animación

Decidido: **un gesto por tipo de arma**, no uno por uso. **Todavía no está hecho.** Hoy todas comparten el de pasar la palma por el filo (`CastFocus.EDGE`, lo lanza `ShuTouch.coat` al recubrir), y el golpe es el de Minecraft.

Los cinco gestos de golpe están pedidos en [`ENCARGOS.md`](blockbench/ENCARGOS.md), punto 3, con su nombre y su duración. Irán en un archivo nuevo, `player_animations/nen_shu.animation.json`. **Falta también el código que lo lea**: hasta entonces, un uso nuevo va sin gesto propio.

---

## 3. Un gesto

La postura de quien juega al lanzar algo. Hay dos clases: **cargado**, que se aguanta y se suelta, y **rápido**, que solo se suelta y dice en qué tick cae el golpe. **Copia** `palm` para uno cargado y `guard` para uno rápido: usan todo lo que hay y nada raro.

| # | Qué decides | Dónde | Quién avisa si falta |
|---|---|---|---|
| 1 | El nombre, y si es rápido, su tick | `hatsu/CastFocus.java`, **el último** | No existe. Que vaya el último, **nadie** |
| 2 | Cómo se mueve el cuerpo | `art_templates/player_animations/generar.py`: `add` o `quick` | `AttributeTests.everyTechniqueHasAPose` |
| 3 | Cómo se mueven los brazos en primera persona | El mismo archivo: `fadd` o `fquick` | La misma |
| 4 | Quién lo usa | Una ficha de `HatsuSheets`, una línea de `MauRegistry`; o `CastAnim.release` desde donde se lance | **Nadie** |
| 5 | Si sigue la mirada | `client/pose/PlayerPoser.java`. Por defecto, sí | **Nadie** |
| 6 | Dónde se junta la energía | `client/pose/CastEnergyLayer.java` y `FirstPersonCast.java`. Por defecto, en la mano principal | **Nadie** |
| 7 | Dónde se hincha el aura | `client/aura/AuraBody.java`, `held`, y `FirstPersonAura.java`, `size`. Por defecto, igual | **Nadie** |

- **El último de la lista, siempre.** Por la red viaja su número de orden: en medio, movería los de detrás.
- **Los dos `.json` los escribe el script.** Lo que se retoque en ellos a mano se pierde la próxima vez. Para verlo sin tocar el mod: `python3 art_templates/player_animations/generar.py <carpeta>`.
- **Si lo usa un Hatsu que se mantiene, necesita `.channel`.** No lo mira ninguna prueba.
- **El de un solo Hatsu** se ensaya con su dibujo en `art_templates/hatsus/gestos.json`, y al aprobarse se apunta en `HATSUS`, dentro del script. Así se hicieron `rock`, `howl`, `flute`, `cut`, `catch` y `revive`. Uno que se mantiene andando lleva otro `.channel` con `_walk`, como `flute_walk`.
- **Fotos:** los cargados salen solos en `ClientCheck`. Los rápidos, donde llama a `quick(…)`.
- Cómo retocarlo en Blockbench y qué no puede hacer el cuerpo: [`LEEME.md`](blockbench/LEEME.md).

---

## 4. Una carta

Es lo que mejor vigilado está. **Copia `magnet`**, el Imán: hace una cosa, y si no hay nada que atraer no se gasta.

| # | Qué decides | Dónde | Quién avisa si falta |
|---|---|---|---|
| 1 | Rareza y clase | `card/Cards.java`: `utility`, `beast` o `reg` si es de adorno | No existe |
| 2 | Qué hace | Un método en `card/CardEffects.java`. Si no serviría de nada, `return cannot(p, "motivo")` | `CardTests.cardsAreComplete`, que tenga uno |
| 3 | El objeto | `common/registry/ModItems.java`, `registerUtilityCard` | La misma |
| 4 | El emblema | `textures/item/card_emblem_<id>.png` | La misma |
| 5 | El modelo | `models/item/card_<id>.json`, con el marco de su clase: `card_frame_utility`, `_beast` o `_cosmetic` | La misma, que esté. **El marco, nadie** |
| 6 | Nombre y descripción | `item.myhunterxh.card_<id>` y `card.desc.myhunterxh.<id>`, en los dos idiomas | La misma. **El nombre en inglés, nadie** |
| 7 | Lo que dice al usarla | `card.effect.myhunterxh.<id>`, y `card.myhunterxh.cannot.<motivo>` si es nuevo | **Nadie** |
| 8 | Si se vende, a cuánto | `shop/ShopCatalog.java`, `card(…)` | **Nadie**. Sin precio, sale solo al azar |

Que haga lo que dice se prueba en `CardTests.cardsDoWhatTheySay`: añade ahí la tuya.

---

## 5. Un sonido

**Copia `nen.ten.activate`.** Lo mira `SoundTests.everySoundIsComplete`, menos una cosa: que el `.ogg` salga del script.

| # | Qué | Dónde |
|---|---|---|
| 1 | Su línea | `common/registry/ModSounds.java`, `register("nen.mi_sonido")` |
| 2 | Cómo suena | Una función en `art_templates/sounds/generar.py` y su línea en `SOUNDS`. El script escribe el `.ogg` |
| 3 | Su entrada | `sounds.json` |
| 4 | Su subtítulo | `subtitles.myhunterxh.<id>`, en los dos idiomas |

Se toca con `ModSounds.play`. **Hecho desde cero y en mono**: nada de audio de otros. Un Hatsu no suele necesitar uno: suena con los de Minecraft, que se dicen en `cues()` de su dibujo.

---

## 6. La dificultad de los enemigos

Antes de tocar un número de los enemigos corrientes, mira qué le pasa a la curva entera. Son segundos y no hace falta abrir el juego:

```
python3 art_templates/balance/curva.py                         cuánta vida cuesta un encuentro a cada nivel: lo que hay (D) y las otras tres
python3 art_templates/balance/curva.py hatsus                  lo mismo según lo que lleves: la barra entera, dos, uno, solo puños o solo espada
python3 art_templates/balance/curva.py enemigo <id>            uno solo, de nivel 1 a 100
python3 art_templates/balance/curva.py ranuras                 nueve Hatsus en la barra contra ocho: cuánto más quita un autómata
python3 art_templates/balance/curva.py calibrar <registro>     lo compara con lo que midió la CI
python3 art_templates/balance/curva.py dibujar                 rehace las gráficas
```

- **Lee los números del código** (`NenConfig`, `ModWorldNpcs` y las apariciones). Un cambio tuyo ya cuenta.
- **Las fórmulas están copiadas.** Si cambias una de `CombatNenEvents`, `FoeGrowth`, `NenAttributes`, `Weight`, `NenCombatGoal`, `Reflex`, `Knack` o `Band`, cámbiala también ahí.
- **Calibra antes de fiarte.** El registro es el del trabajo `build` de la CI: busca las líneas `ENEMIGO`, `SUELTO` y `ESCUADRON`. Las de los golpes tienen que salir iguales.
- **Para probar una idea**, añade una línea a `CURVES`. Un enemigo nuevo se pone en `ModWorldNpcs` con su `npc_<id>.json`, y las cuentas ya lo ven.
- **Pelea con los Hatsus que podría tener y a puño**, como la mano de las pruebas (`gametest/Hand`, de donde lee lo que quita cada uno). Da por hecho que aciertan y que cada uno le da a una sola persona.
- **Las líneas `ENEMIGO` cuentan espadazos enteros**: la vida que tiene, no lo que se tarda.
- **No sabe de esquivar, de costumbres ni de [saber pelear](DISENO-RIVALES.md#saber-pelear)**, ni de los jefes. Después manda la CI, y luego jugarlo.

**Un enemigo corriente nuevo**, en este orden: su línea en `ModWorldNpcs` y su huevo en `ModItems` · `neoforge/biome_modifier/npc_<id>.json` · su aspecto, una función en
`art_templates/foes/generar.py` · `foe/Habits` · `phone/Bestiary` · `hunt/PreyBook` · `events/NpcDropEvents` · los textos · su fila en `FoeTests`. `LooseTests` juega sola la pelea de todos los que salen sueltos. Si sube a
su ritmo, `foe_growth.own`; si sabe algo que nadie más, una clase que hereda de `foe/Knack` y su línea en `Knack.of`. Cubrirse, dar un Ko y lo demás que sabe cualquiera le sale solo por su nivel; para
cambiárselo, [una línea de datos](DISENO-RIVALES.md#dárselo-a-un-enemigo-nuevo).

Salió de [`PROPUESTA-DIFICULTAD.md`](PROPUESTA-DIFICULTAD.md).

**Un instructor o un rival del Coliseo** no va por esa curva. Lo que sabe es una línea en `foe/Schools` y otra en `foe/Habits`; su vida y su golpe salen del rango y del nivel de quien juega (`NenMentor`, secciones `rivals` y `arena`). `GuardTests.everyTeacherHasAWay` falla si le falta. Antes de tocar un número:

```
python3 -B art_templates/balance/maestria.py                   todo, en menos de un segundo
python3 -B art_templates/balance/maestria.py coliseo           lo que dura y cuesta cada piso, pegando sin más y mirando
python3 -B art_templates/balance/maestria.py instructores      los treinta, en un duelo y enfadados
python3 -B art_templates/balance/maestria.py golpes duelos     entre personas: golpes para tumbar a alguien y quién gana
```

---

## 7. El encargo de un instructor

Qué pide cada uno está en [`GUION-INSTRUCTORES.md`](GUION-INSTRUCTORES.md). Todo lo de conocerlos vive en `mentor/meet/`, y el motor hace solo lo que es igual para todos: la brújula, montarlo al acercarse, recogerlo al irse,
guardar por dónde vas, la misión, abrir su rama y dar el número.

| | Dónde | Qué |
|---|---|---|
| 1 | `mentor/meet/<Quién>Errand` | Una clase que hereda de `Errand`. Es lo único que se escribe de verdad |
| 2 | `mentor/meet/Meetings` | Su línea en `MAKERS`. `Map.of` llega a diez: a partir de ahí, `Map.ofEntries` |
| 3 | `mentor/Teacher` | Su prueba pasa a `Trial.ERRAND`, con `times` a 1. Uno nuevo, además, su entrada entera |
| 4 | `mentor/meet/Places` | El edificio donde vive, en `HOMES`, o su sitio en una Caldera, en `LODGINGS`. Sin nada, sale en un sitio cualquiera que no quede lejos |
| 5 | `mentor/meet/Tells` | De quién habla, y quién habla de él: es la columna del guion |
| 6 | `story/Speaker` | Quien no esté no puede hablar |
| 7 | Los textos, en los dos idiomas | `meet.myhunterxh.<id>.ask.1`…, `.goal.<cuál>` con su `.text`, `.done.1`…, y `mentor.myhunterxh.trial.errand.<id>` |
| 8 | `gametest/MeetTests` | Su caso en `Visit`: se juega entero, fallando una vez aposta. Deja su línea `ENCARGO` en la CI |
| 9 | `client/dev/MeetCheck` | Su línea en `plan`: la foto |

`MeetTests.everyErrandIsFinished` falla si alguien tiene `Trial.ERRAND` y le falta la clase o un texto.

### La clase

```java
final class MorelErrand extends Errand {
    MorelErrand(ServerPlayer p, ServerLevel level, BlockPos at, Teacher teacher) {
        super(p, level, at, teacher);
        // Monta el sitio: bring(dónde, hacia dónde mira) al instructor, blocks.set(…) los bloques y place(…) a los demás.
    }

    @Override protected void ask(ServerPlayer p, MeetState s) {
        say(p, "ask#3");             // ask.1, ask.2 y ask.3
        aim(p, "light", 10);         // lo que dice la misión, y de cuánto es la cuenta
    }

    @Override protected void work(ServerPlayer p, MeetState s) {
        // Un tick, sin nadie hablando. progress(p, lo que lleva); si sale mal, fail(p); al acabar:
        if (s.have() >= s.need()) done(p, "done.1", "done.2");
    }
}
```

- **Cuándo se llama:** `ask`, al hablarle la primera vez; `again`, al hablarle a mitad; `waiting`, antes de que te lo pida; `spoken`, al hablar con otra persona de la escena.
- **Salir mal no cuesta nada.** `s.tries()` dice cuántas van: con cada una, que sea un poco más fácil. Si lo que llevaba hecho tiene que valer, `slip(p)` en vez de `fail(p)`.
- **El sitio sale de `s.seed()`,** no del azar: quien se va y vuelve lo encuentra igual.
- **Lo que se guarda es `MeetState`** (con quién, dónde, por qué paso y la cuenta). Lo que solo sepa la clase se pierde al alejarse, así que tiene que poder rehacerse con eso.
- **Los bloques se ponen con `blocks.set`,** que los recoge solo y devuelve lo que hubiera. Si uno se apoya en otro, `blocks.settle()` al final. Nadie puede romperlos ni llevárselos.

**Cuál copiar.** `GonErrand`, algo a dos y sin soltar · `KilluaErrand`, un momento justo · `LeorioErrand`, preguntar y decidir · `KurapikaErrand`, gente que viene y te pone a prueba · `PairoErrand`, un recorrido · `IllumiErrand`, alguien
que no tiene sitio · `BiscuitErrand`, fijarse en quién manda · `ShizukuErrand`, algo que pide volver otro día · `KortopiErrand`, encontrar una cosa entre muchas · `MorelErrand`, aguantar un rato largo · `GingErrand`, varias paradas lejos unas de otras.

**En su casa.** `Places.house(…)` da el edificio si está ahí, y null si se está probando a unos pasos: hay que saber montarlo de las dos maneras. Un punto del plano es `casa.at(x, y, z)`. Lo que se toca llega por `touched`, y solo si el bloque lo ha puesto el encargo.
`HomeErrandTests` levanta la casa de verdad y lo juega dentro y fuera: uno nuevo hereda ahí de `Task`. Si en su encargo no hay manera de fallar, lo dice con `canFail()`.

**Con casa nueva,** lo más corto es heredar de `HomeErrand`, que pide cada sitio dos veces: en el plano y en campo abierto. Quien vive en una Caldera, de `TownErrand`. La casa es una línea en `worldgen/site/Site` y su plano en `TeacherPlans`, con la persona puesta con `npc("<id>", …)`.

**Quien conserva su prueba de siempre** (lecciones, duelo, jefe) no necesita clase: con el edificio en `Places` y quién habla de él en `Tells` ya se le puede ir a ver. Si solo cambia dónde está, hereda de `Passing`.

**Para verlo:** `/hxh instructor <id>` lo pone a unos pasos. **Una frase que cuente algo de alguien** es historia, y espera al autor.

### Lo que te escribe, y un asunto entre dos

Vive en `mentor/post/`. `PostTests` falla si falta un texto o si sobra uno que no dice nadie.

- **Un instructor nuevo** lleva cuatro mensajes en los dos idiomas: `note.myhunterxh.<id>.own.1` y `.2`, de lo suyo, y `.other.1` y `.2`, de la otra persona.
- **Un asunto nuevo** es una línea en `Affair`: de quién, para quién, en casa de quién acaba, cuántas frases tiene la escena y cuántas cada respuesta. Nadie puede estar en dos.
- **Sus textos,** con `affair.myhunterxh.<asunto>.` delante: `title` · `ask`, el mensaje que lo empieza · `after`, el de la otra vida · `1.goal` a `4.goal`, con su `.text` · `1.answer.1`…, lo que contesta quien lo recibe · `scene.1`…
- **Lo que se ve en la escena** es una rama en `Reunion.act`, por número de frase. Sin rama, solo hablan.
- **Su pegatina** se llama igual que el asunto: una entrada al final de `robe/Sticker` y otra en `art_templates/robe_stickers/generar.py`.
- **Si tiene que esperar a algo,** se dice en `Post.isHeld`, y el texto de la misión mientras tanto es `<paso>.wait`.
- **Probarlo:** su caso en `PostTests`, una línea. Las fotos `asunto-<cuál>` salen solas. En el juego, `/hxh instructor asunto <cuál>`.

## 8. Un arma o un veneno

Las reglas: **ninguna pega más por segundo que una espada de diamante**, lo suyo solo lo hace con el Shu puesto, y **un veneno nunca hace daño**. Si no, `ArmTests` falla.

| | Un arma | Un veneno |
|---|---|---|
| **1** | Una línea en `weapon/Arm`: id, daño, golpes por segundo, alcance, usos, herida y color | Una línea en `weapon/Venom`: id, color, lo que tarda en poder volver a entrar y con qué se destila |
| **2** | Su clase con lo que hace (copia `Fan`, si se mantiene, o `Hook`, si se lanza) y su rama en `ArmItem` | Al final de esa misma línea, lo que hace al entrar |
| **3** | Sus números, en la sección `arms` de `NenConfig` | Los suyos, en `venoms` |
| **4** | Receta en `data/myhunterxh/recipe/`, su id en la etiqueta `myhunterxh:arms` y en `Origins.CRAFTED` | Nada: la receta de la Mesa de Alquimia sale sola |
| **5** | Dibujo en `art_templates/items/generar.py` y su modelo en `models/item/` | Igual |
| **6** | Textos en los dos idiomas: `item.myhunterxh.<id>`, su `.desc` y `arm.myhunterxh.<id>` | `item.myhunterxh.venom_<id>`, `venom.myhunterxh.<id>` y su `.desc` |
| **7** | Su prueba en `ArmTests` y su escena en `client/dev/ArmCheck` | Sale solo en `ArmTests.everyVenomBites`: dile ahí qué se le tiene que notar |

- **Los nuevos van al final de la lista.** Lo que ya ha probado cada cual se guarda por su número.
- **Lo que no sea un golpe de cerca** se hace con `ArmEvents.graze`, que no gasta el Ko, y a quien se le puede hacer algo lo dice `Tricks.mayTouch`.
- **La lámina para un documento:** `python3 art_templates/items/iconos.py docs/img/x.png <ids>`.

---

## 9. Una letra de Nen

Cómo funcionan está en [`DISENO-LETRAS.md`](DISENO-LETRAS.md). Trazarla, la nota, aprenderla, copiarla, la pantalla y la misión salen solas de su entrada.

| # | Qué | Dónde |
|---|---|---|
| 1 | Su entrada: nombre, color, dónde se escribe y sus trazos | `letter/Glyph`. Se guarda por su nombre: una vez publicada, no se cambia. Va **al final**: el puesto es el que usa el icono del talismán |
| 2 | Lo que hace | Su rama en `LetterStrike.land`, si va en un arma o en el suelo. Si solo le sirve contra algunos, también en `LetterStrike.works`: así no se gasta en balde |
| 3 | Sus textos, en los dos idiomas | `letter.myhunterxh.<id>` y uno por sitio: `.weapon`, `.ground` o `.scroll` |
| 4 | El icono de su talismán, si va en un arma | `talisman("<id>")` en `art_templates/items/generar.py`, su modelo y su `override` en `models/item/letter_talisman.json`, con su puesto en la lista, contando desde cero |
| 5 | Sus números | `NenConfig`, sección `letters`, con el prefijo `letter` |
| 6 | Su prueba | `gametest/LetterTests`. Las que miran la nota y los textos ya la recorren |

La pantalla enseña seis a lo alto: con una séptima hay que bajar `ROW` en `LetterScreen`.

**Dibujarla.** Cada trazo es una ristra de puntos de 0 a 100, separados por un espacio, en el orden en que se escribiría. El juego los une con una curva; **un punto repetido es una esquina.** Se mira sin abrir el juego:

```
python3 art_templates/letras/letras.py mirar.png <id>              una, grande y con sus puntos
python3 art_templates/letras/letras.py docs/img/letras-de-nen.jpg  la lámina del documento
```

**Lo que pare a alguien o le corte el Nen** va con `NenControl`, y a un jefe, con `hatsuBossControl`. **Un Hatsu nuevo que pida un segundo toque,** abra una pantalla o deje algo en la mano de quien lo lanza lleva `.unwritten()` en su ficha: si no, se podría escribir en un pergamino. Mira su línea `PERGAMINO` en la CI.


---

## 10. Un cartel de «Se busca», o un cuadro

Los carteles son quince, tres por cada peligro, y las imágenes grandes no están en el repositorio. Para cambiar una cara o rehacerlos:

| # | Qué | Dónde |
|---|---|---|
| 1 | La cara y sus cuatro colores | `art_templates/bounty/caras.py`. Los cuatro, igual de claros: el cartel va en sepia y no puede descartar a nadie |
| 2 | Las skins de la gente del fuego | `python3 art_templates/bounty/generar.py [lámina.png]` |
| 3 | El papel, los retratos, las cifras y los cuadros | `python3 -I art_templates/bounty/carteles.py <sin la cifra> <con la cifra>`: dos carpetas con los quince PNG de 1024×1536. Se para si alguno no lleva el mismo papel que los demás |
| 4 | Las láminas del documento | `python3 art_templates/bounty/lamina.py` |
| 5 | Su prueba | `BountyTests.theFaceSaysNothing` |

**Un cuadro en la pared de un edificio:** su `.json` en `data/myhunterxh/painting_variant/`, su imagen en `textures/painting/`, su título y su autor en los dos idiomas (`painting.myhunterxh.<id>.title` y `.author`) y una línea en el plano, `p.painting(x, y, z, "hacia dónde mira", "<id>")`.
Los de los carteles miden dos por tres: el sitio que se dice es el de la fila de en medio, a la izquierda de quien lo mira. `SiteTests` falla si le falta pared o algo lo tapa; con otra medida hay que enseñárselo.

---

## 11. Una Mau

Cómo funcionan está en [`DISENO-MAU.md`](DISENO-MAU.md). Son veinticuatro, cuatro por tipo, y las decidió el autor: **una nueva no se añade sin que lo diga**. El aura, la recarga, la barra, la pantalla y el gesto salen solos de su línea.

| # | Qué | Dónde |
|---|---|---|
| 1 | Su línea: tipo, papel, gesto y qué hace. Con `aim` si va a por alguien, para que quien aprende se la pueda saber; con `add`, si no | `nen/mau/MauRegistry`. El orden es el de la barra. Se guarda por su nombre: una vez publicada, no se cambia |
| 2 | Lo que hace | Un método en el `kit/` de su tipo. Devuelve `NO` si no ha salido (ni gasta ni deja recarga), `DONE`, o `HALF` si falta otro toque |
| 3 | Lo que dura un rato | `MauEffects.add`. Su `close()` recoge lo que haya puesto. Si dura más que la recarga, la segunda sustituye a la primera |
| 4 | Lo que cambia un golpe (pararlo, desviarlo) | Una marca en `MauMarks` y su rama en `MauEvents` |
| 5 | Sus números | `NenConfig`, sección `mau`, con el prefijo `mau` |
| 6 | Sus textos, en los dos idiomas | `mau.myhunterxh.<id>` y `.desc` |
| 7 | Su icono | Una función en `art_templates/maus/iconos.py`, con `@mau` y el id. Sale en `textures/gui/mau/` |
| 8 | De dónde sale | La ofensiva, con el tipo; la primera de explorar, en la Mesa; las demás, en el Gacha. Lo dice `MauUnlocks.sourceOf`, por su papel |
| 9 | Su prueba | `gametest/MauTests`. Si hace daño, también en la lista de `noneReplacesAHatsu`: mira su línea `MAU` en la CI |
| 10 | Su dibujo | `art_templates/hatsus/maus.json`. Lo hace Blockbench. Mientras, partículas con `MauSparks` y el material de su tipo |

**A quién le da y qué le hace** sale siempre de `MauHits`: `target`, `near`, `hit`, `cut`, `push`, `open`. Ahí está quién no se toca y lo que aguanta un jefe. Los bloques, con `hatsu/matter/Loan`; lo que deja en la mano, con `items/Lent`.

Para probarla, `/hxh mau <tipo>`. Para saber qué falta, `python3 art_templates/plantillas/que-falta.py mau <id>`.

---

## Lo que `que-falta.py` no sabe

- **Lee el código, no lo ejecuta.** Sabe si algo está apuntado, no si funciona.
- **El elemento y la herida los adivina** por pistas: que use escarcha, que el gesto sea un puñetazo. Lo marca con `?`, y se mira a mano.
- **No está en la CI.** Hay que acordarse de pasarlo.
- **Si una lista cambia de sitio o de forma**, hay que enseñárselo. Se nota enseguida: les falta lo mismo a todos.

**Lo siguiente**, ya aprobado, es la ficha única: gesto, choque, elemento, herida y quién lo enseña, juntos donde se registra cada Hatsu. Cuando esté, la mitad de estas tablas sobra. Está en [`PROPUESTA-COMBATE-Y-MODULOS.md`](PROPUESTA-COMBATE-Y-MODULOS.md), punto 3.
