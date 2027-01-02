# Diseño — Los cazadores furtivos

Una facción enemiga más, con las veinte skins que mandó el autor para el «Cártel Ámbar» (2027-01-01). **Está programado**, sin jugar 🔀. Los números viven en `NenConfig`, sección `poachers`.

**La idea en tres frases.** Son cazadores que cazan lo que no deben. Pelean como tales: te señalan, te ponen cepos, te siguen el rastro y te apuntan desde lejos. Cada uno hace una sola cosa suya, se ve venir y tiene su manera de ganarle.

![Las veinte caras de los cazadores furtivos, por rango](img/furtivos-caras.jpg)

*Las skins del autor, de frente, dibujadas fuera del juego. Debajo, cómo se les llama en el juego y su archivo.*

## Quién es quién

| | Desde | Caras | Lo suyo | Cómo se le gana |
|---|---|---|---|---|
| **Ojeador** | La licencia | 5 | Silba y te señala: vienen los que haya cerca, y diez segundos el Zetsu no te esconde de ellos | Pegándole mientras silba, o quitándote de su vista |
| **Trampero** | ★1 | 3 | Pone cepos de aura, dos como mucho. Quien pisa uno no anda un segundo y medio y se lleva medio golpe | Tardan en abrirse: te mueves. Si tienes Gyo, los esconde con In, y avisa la punzada |
| **Rastreador** | ★1 | 2 | Te sigue las pisadas: no le hace falta verte ni notar tu aura | Agachado o parado, te pierde |
| **Tiradora** | ★2 | 1 | Te apunta con una línea de aura | Cuando se pone roja ya no te sigue: un paso a un lado, cubrirse, o pegarle antes |
| **Médico** | ★2 | 1 | Cura a quien peor esté de los suyos, una vez por pelea | Un hilo de aura lleva hasta él: pegándole se corta |
| **Duelista** | ★2 | 2 | Se pone en guardia y te devuelve el golpe | No pegarle: al bajarla queda al descubierto. Un Hatsu o un Ko no los para |
| **Quien manda** | ★3 | 6 | Tira una red que te deja casi sin andar. No hace daño | Salir del círculo antes de que caiga. La jefa tira dos seguidas |

- **Un tipo de enemigo por papel, no uno por skin.** La cara la elige cada uno entre las de su rango, y cambia cómo se le llama: ojeador u ojeadora, capitán, lugarteniente, jefa.
- **Cazan mirando.** A los que andan sueltos se les pierde con Zetsu a más de seis bloques, salvo que te hayan señalado o que el rastreador te oiga andar.
- **No pegan más** que los de hoy de su mismo nivel, y crecen igual que ellos. Cuánto aguanta cada uno, en [`BALANCE.md`](../BALANCE.md) §45.

## Quiénes son

Lo ha decidido el autor (FU1 a FU3, 2027-01-02):

- **Todo el mundo los llama cazadores furtivos.** Al vencer a la jefa descubres que son una sola banda: el **Cártel Ámbar**.
- **Van por su cuenta.** Cazan bestias y Cazadores por dinero, y no le deben nada a nadie. No tienen que ver con los Yevia ni con ninguna familia.
- **Ella es solo «la jefa».** Ni ella ni los suyos tienen nombre propio hasta que el autor quiera.

**En el juego:** cuando cae, quien esté a menos de 64 bloques ve el nombre en grande y lee, una sola vez: «Entre sus cosas hay una lista de encargos, cada uno con su precio: bestias, y también Cazadores. La firma el Cártel Ámbar.» Desde entonces su misión se llama así. Antes, y desde el nivel 70, la misión dice que alguien los manda y dónde buscarla.

## Dónde salen

- **Sueltos,** en bosques, taigas, sabanas y selvas. El médico y quien manda, solo con su gente.
- **Acampados.** En esos mismos sitios, la mitad de los [campamentos](archivados/DISENO-ESCUADRONES.md) son suyos: telas negras y amarillas, pieles a secar y una jaula. Las reglas de pelear contra muchos son las de siempre.
- **En el puente.** De cada cinco veces que cambia de manos, una les toca a ellos. Con ellos no se habla ni se paga.
- **Quién manda** depende de quién llega: capitanes desde ★3, lugartenientes desde tu nivel 50, y la jefa desde el 70, en una de cada tres compañías. No es un jefe de la historia: es quien manda ese día.

## La jaula

En cada campamento suyo hay un animal enjaulado. **Abres la puerta y se escapa,** los hayas vencido o no: +2 de reputación con la Asociación. Si la dejas cerrada no pasa nada, y se recoge con el campamento. Echarlos da +5, y quitarles el puente, +10, como con los demás que lo ocupan.

En la lista de misiones sale **Cazadores furtivos**, que cuenta las dos cosas hasta cinco. Después sigue ahí, sin pedir nada.

## Cómo pelean

Además de lo suyo, [saben pelear](DISENO-RIVALES.md#saber-pelear) como cualquiera de su nivel, con sus diferencias:

| | Su costumbre | Lo que cambia |
|---|---|---|
| Ojeador | Ninguna | No se aparta de un salto, y no castiga un fallo hasta el nivel 12 |
| Trampero | Engaña | Nada |
| Rastreador | Te corta la carga | Mira con Gyo desde el principio y descansa en Zetsu antes |
| Tiradora | Se aparta a curarse | Descansa en Zetsu desde el nivel 12 |
| Médico | Se aparta a curarse | Ni embiste ni aprieta el puño |
| Duelista | Choca con tu Hatsu | No se cubre con Ken: ya tiene su guardia |
| Quien manda | Manda a los suyos | Nada: a su nivel ya lo sabe todo |

## Lo que he puesto yo 🟨

El autor pidió la facción y dio las skins. Lo demás es mío, y se cambia con un número o una línea:

- Los siete papeles, lo que hace cada uno y su costumbre.
- Los nombres de papel. Los motes de la ficha (La Regente, El Recaudador, La Batida) no salen en el juego.
- Dónde salen y cuánto, desde qué nivel está cada mando, y los 2 y 5 puntos de reputación.
- El negro y amarillo de sus tiendas, por los dibujos.
- Cómo se descubre quiénes son y la frase de la lista de encargos.

## Para probarlo

| | |
|---|---|
| `/summon myhunterxh:furtivo_trampero` | También `furtivo_novato`, `furtivo_rastreador`, `furtivo_tirador`, `furtivo_medico`, `furtivo_duelista` y `furtivo_mando`. Cada uno tiene su huevo |
| `/hxh furtivos destacamento` | Un campamento suyo delante de ti. También `escuadron` y `compania` |
| `/hxh furtivos jefa` | Una compañía mandada por la jefa |
| `/hxh escuadron fuera` | Recoge los que haya |
| `/hxh lugar puente poachers` | El puente más cercano, con ellos dentro |

En la CI: líneas `FURTIVO`, y las suyas en `ENEMIGO`, `SUELTO`, `ESCUADRON` y `LUGAR`. Fotos `gente-furtivos*`, `campamento-furtivos-*` y `furtivo-*`.

## Cómo está hecho

Quiénes son, sus caras y quién sale en cada puesto, en `squad/Poachers`. Lo que tienen en común, en `foe/Poacher`; lo de cada uno, en una clase que hereda de ella (`Whistle`, `Snares`, `Tracks`, `LongShot`, `Mending`, `Riposte`, `CastNet`). La presa enjaulada es `squad/Cage`, y lo que añaden a los planos, `CampPlans.poachers`. Una cara nueva es una palabra en la lista de `Poachers` y su archivo, `cartel_<nombre>.png`, también en `NpcBody.SIDED` si lleva cada lado distinto.
