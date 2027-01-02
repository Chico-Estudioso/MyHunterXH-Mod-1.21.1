# Golpes que tumban de una vez

Pedido por el autor el 2027-01-01: que los jefes finales tengan **algo que te mate de un golpe**, para que haya que estar atento, y que cuesten de verdad. 🔀 Está hecho y nadie lo ha jugado.

## Las reglas

- **Te tumba aunque tengas toda la vida.** No lo paran el Ken, ni la netherita, ni la Resistencia. Un Tótem de la Inmortalidad, sí.
- **Es el que más avisa.** El suelo se pone **negro con el borde rojo**, suena una campana rota y un latido que se acelera, y arriba sale su nombre y cómo librarse. Cuando cae el primero de tu vida, sale un consejo. El cartel va por encima del chat: a la altura de siempre, lo que se dijera tapaba justo la línea que dice cómo librarse.
- **Siempre hay un sitio donde no llega y tiempo para llegar a él.** La CI los juega todos: si quien reacciona en un tercio de segundo se lleva uno, falla.
- **Perder es lo de siempre:** ni se muere ni se pierde nada. Te echan de la guarida, o te quedas en pie.
- **Los siete de las cartas, la primera vez, no tienen.** Solo en su versión fuerte, la de Pórpora, y desde que cambian de fase.

## Las Calamidades

Dos en cada combate: a mitad de la prueba y cerca del final. **Despiertas, cuatro.** Mientras viene uno no cae nada más, y el tiempo de la prueba se para.

| Quién | Cómo se llama 🟨 | Qué hace | Cómo te libras | Avisa |
|---|---|---|---|---|
| **Brion** | Sed de raíz | Seis raíces enormes que cubren casi todo | Meterse entre dos | 3,5 s |
| **Hellbell** | La última campanada | Primero todo menos el centro; después, el centro | Correr adentro y luego afuera | 3,7 s y 2,7 s |
| **Ai** | Sin aire | Solo queda un hueco con aire, y no se ve | **Gyo** para encontrarlo | 6 s |
| **Pap** | El último abrazo | Tira de ti con fuerza y se cierra | Correr al borde | 4,2 s |
| **Tizne** | Tres martillos | Medio suelo, el otro medio y otro medio cruzado | Cambiar de lado cada vez | 3,7 s, 2,6 s y 3,1 s |
| **Caribdis** | El otro lado | Lo negro es un **reflejo**: cae en la otra mitad, que es donde estás | Meterse en lo negro. Con En se ve la verdad | 4,5 s |
| **Nana** | La última estrofa | La serie de siempre, con una nota más | Repetirla sin un fallo | Lo que dure la canción |
| **Zobae** | Blanco | Todo blanco menos un hueco, y a la vez pide una postura | Ir al hueco y cambiarse | 5 s |

## La flor y el pilar

El primero, **nada más rugir a media vida**. Después, cada cuatro movimientos la flor y cada cinco el pilar.

| Quién | Cómo se llama 🟨 | Qué hace | Cómo te libras | Avisa |
|---|---|---|---|---|
| **Kolumflower** | Boca abierta | Te echa los brazos, abre la boca entera y se cierra | Alejarse contra el tirón. **Mientras la tiene abierta le entra todo**: cuanto más apures, más le quitas | 4,1 s |
| **PilarDeath** | Mortaja | El hilo lo tapa todo menos un anillo, y luego todo menos otro | Correr al libre. Nunca es el que pisas | 3,1 s y 2,3 s |

**Delante del trono**, la flor no lo hace: ya te coge y te traga, y ahí no se le puede ganar. El pilar, sí.

## Los siete, en su versión fuerte

Uno de sus ataques de siempre, más grande y más lento. Cada 35 segundos desde la segunda fase; Meruem, desde la tercera.

| Quién | Cómo se llama 🟨 | Qué ataque es | Cómo te libras | Avisa |
|---|---|---|---|---|
| **Illumi** | Cien agujas | El abanico, el doble de ancho | Salir de él, o ponerse detrás de un pilar | 2,8 s |
| **Hisoka** | El último amago | El amago: media arena, y puede ser la otra media | Esperar a ver por qué lado acaba | 3,3 s; el lado de verdad, 1,7 s antes |
| **Razor** | Remate a muerte | El remate, con el círculo el doble de grande | Salir antes de que salte | 2,7 s |
| **Pouf** | Polen negro | Las tres nubes, más grandes | Salir de las tres | 3,1 s |
| **Uvogin** | Big Bang a plena potencia | El puñetazo al suelo | Alejarse del todo | 3,1 s |
| **Neferpitou** | Latigazo real | El barrido de cola | Alejarse | 2,8 s |
| **Meruem** | Supernova total | La supernova | **Pegarse a él** | 3,6 s |

**Los que se pueden chocar con un Hatsu se siguen pudiendo chocar:** Illumi, Razor, Uvogin y Meruem. Ganar el choque lo corta; perderlo quita lo de un choque, no mata.

## Lo demás que cuesta más

- **Las guaridas** quitan alrededor de un tercio más por golpe: de 30–48 % a 42–62 % de tu vida, antes de tu defensa.
- **La flor y el pilar**, igual: de 65 y 75 % a 85 y 100 %.
- **Razor** era el más flojo de los siete: saca, remata y llueve más a menudo.

## Lo que falta

- **Medirlo en la CI** y verlo en foto: líneas `JEFE … golpes letales`, `ALIENTO … golpes letales` y `GIGANTE … golpes letales`; fotos `jefe-*-letal`, `calamidad-*-letal-*` y `gigante-*-letal*`.
- **Jugarlo.** ¿Da tiempo? ¿Se entiende a la primera qué hay que hacer?

## Para quien programe

`boss/fight/Doom` es de todos: pinta, avisa, suena y tumba. Las Calamidades lo llaman en `BreathEncounter.doom`; los gigantes, en su `move`, con `isDoomDue`; los siete, con `.doom(ticks)` en un `move(...)` de su kit, y lo que ese ataque marca más grande se escribe con `b.wide(normal, letal)`. El daño es el exacto de `fusion/Blow`, que no pasa por ninguna defensa. Los números, en la sección `doom` de `NenConfig`: se pueden apagar. Uno nuevo lleva sus dos textos, `doom.myhunterxh.<id>` y `.how`.
