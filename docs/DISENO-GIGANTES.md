# Kolumflower y PilarDeath: cómo se pelea contra ellos

Pedido por el autor el 2026-12-31: **programarlos con los ataques que ya tenían animados**. Aquí está solo la pelea. En la historia son quienes te hacen renacer las dos primeras veces: [la escena](GUION-HISTORIA.md#arco-4--el-palacio). Se prueban sueltos con `/hxh gigante kolumflower` y `/hxh gigante pilardeath`, y en el Palacio, con `/hxh palacio flor` y `/hxh palacio pilar`.

![Kolumflower y PilarDeath en pleno combate](img/gigantes.jpg)

*Fotos del juego, sacadas por la CI. Cada una es el tick en que cae el golpe.*

## Lo que comparten

- **No andan.** Están clavados en su sitio y miden diez y veinte bloques. Eres tú quien se mueve.
- **Cerrados casi no les entra nada.** Pegarles sin más se puede, pero no se acaba nunca. Lo que cuenta es **hacer que se abran**.
- **Todo avisa en el suelo** antes de caer, y cada golpe cae cuando lo da el modelo.
- **A media vida rugen** y sus ataques se complican. Lo primero que hacen después es [el golpe que tumba](DISENO-GOLPES-LETALES.md#la-flor-y-el-pilar): la flor abre la boca entera y se cierra; el pilar lo cubre todo de hilo menos un anillo.
- **No muere nadie.** Vencidos, se vuelven a dormir y el suelo se los traga. Si pierdes tú, te quedas en pie con el 40 % de la vida.
- **Cuentan como jefes:** ni se les domina, ni se les corta el Nen, y lo que clava dura poco. Con el Gyo sale «???»: nadie ha visto ese Nen.
- Hace falta saber Ren y un claro llano a su alrededor.

## Kolumflower: que beba lo que tú quieras

Siempre en este orden: raíces, espinas, beber.

| Su animación | Lo que hace | Cómo se esquiva | Pasada media vida |
|---|---|---|---|
| **Atacar:** levanta los cuatro brazos y los clava | La raíz sale debajo de ti, y otra vez donde te hayas movido | No pararse | Tres raíces en vez de dos |
| **Lanzar:** golpea hacia fuera | El suelo se parte en cinco radios, y uno va a por ti | Ponerse entre dos | Seis radios, y luego seis más por los huecos |
| **Beber:** se abre y tira de ti | Se bebe tu aura. **Es cuando se le puede pegar** | Alejarse, o dejarle beber | Mientras, una raíz debajo de ti |
| **Rugido de media vida** | Se atraganta: abierta del todo | Es tu momento | — |

**La gracia está en beber.** Si te pilla en **Ren**, le das más de lo que le cabe: se atraganta y se queda abierta dos segundos y pico. En cualquier otra postura se lleva el 35 % de tu aura y se cura un poco.

## PilarDeath: haz lo que hace

Siempre en este orden: puntadas, postura, rosca, postura.

| Su animación | Lo que hace | Cómo se esquiva | Pasada media vida |
|---|---|---|---|
| **Atacar:** clava las dos manos | Dos hilos corren por el suelo, puntada a puntada, hacia ti | Salirse de la línea | Tres hilos |
| **Lanzar:** se enrosca y lo suelta | Anillos alternos: primero unos y luego los otros | Pasar al que ya ha caído | Una tercera tanda |
| **Las cinco posturas:** Ten, Ren, Zetsu, Ken y Ryu | La hace con el cuerpo y espera la tuya | **Poner la misma** | No dice cuál es hasta el último segundo, y pide dos seguidas; por debajo del 25 %, tres |
| **Rugido de media vida** | Se le abre el pecho | Es tu momento | Más abierto si eran varias |

Si aciertas, se le abre el pecho. Si no, te pega y te deja **cosido al suelo** segundo y medio. Solo pide posturas que sepas, y nunca dos veces seguidas la misma.

## Delante del trono

La flor pelea igual, pero **no se le puede ganar** y no lo esconde: cerrada no le entra nada, y de un 40 % no baja. Cambia lo que pasa al beber: te deja a media vida, luego a un cuarto, y a la tercera te coge. PilarDeath pelea como siempre, y hay que vencerle. Los dos duermen hasta que llegas, y ahí se quedan si pierdes.

## Lo medido

**De antes de los golpes letales y de subirles el daño un tercio** (2027-01-01): hay que volver a medirlo. Medido en la CI con el equipo de su nivel. Quien juega ve cada aviso y tarda un tercio de segundo en moverse:

| | Quieto | Jugando | Se le abre |
|---|---|---|---|
| **Kolumflower**, nivel 60 | Cae en 37 s, con 13 golpes | Gana en 54 s, 0 golpes | 6 veces: ahí le quitas el 81 % de su vida |
| **PilarDeath**, nivel 75 | Cae en 55 s, con 13 golpes | Gana en 70 s, 0 golpes | 7 veces: ahí le quitas el 72 % |

Duran algo menos que [una guarida](../BALANCE.md) y perdonan un poco más. Cero golpes quiere decir que todo se puede esquivar, no que sea fácil. **Pegarle cerrado apenas le hace nada:** hay que hacer que se abra.

## Para quien programe

Todo en `giant/`. `GiantKind` dice en qué tick pega cada gesto y lo que dura: `GiantTests` lo compara con la animación, así que **si en Blockbench cambia un tiempo, la CI avisa**. `GiantFight` lleva lo común (cerrado, abierto, la mitad, preguntar una postura) y cada uno su clase con sus golpes. Lo del Palacio hereda de ellas: `FlowerEncounter` y `PillarEncounter`, en `story/palace/`. Los números, en la sección `giants` de `NenConfig`. Los avisos del suelo son de `CueField`, que vale para cualquier combate.

`GiantTests` juega cada combate dos veces, con alguien quieto y con alguien que reacciona. Mirar sus líneas `GIGANTE` y las fotos `gigante-*` antes de tocar un número.

**Lo que falta de Blockbench es para la historia, no para la pelea:** despertar, coger y tragar. Está en [los encargos](blockbench/ENCARGOS.md).
