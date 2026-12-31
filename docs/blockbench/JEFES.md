# Los siete jefes

Aquí está lo que hace cada uno en su combate y lo que le pide a su cuerpo. **[Uvogin](#uvogin) está hecho** y espera el visto bueno del autor 🟨: no está enganchado al juego. Los otros seis, sin empezar ⬜.

Los números salen de sus kits, en `boss/fight/`. No se tocan.

## Lo que hay que saber antes

- **Son de la serie: se hacen como allí.** La misma regla que con las Calamidades. Hoy llevan el cuerpo de persona de siempre con una piel.
- **El jefe y el instructor son la misma entidad.** El modelo que se haga sale en los dos sitios: en la arena, enseñando, en el Coliseo y en las pantallas. Tiene que saber estar tranquilo, no solo pelear.
- **Los gestos ya se piden por nombre.** `Move.Pose` lanza uno al avisar (`wind_jab`, `wind_throw`, `wind_slam`, `wind_crouch`, `wind_gather` y `wind_aim`) y otro al caer (`attack`, `hit_throw`, `hit_slam`, `hit_leap`, `hit_release` y `hit_aim`). Un modelo nuevo tiene que traer esos doce, más `neutral` y `stagger`, y los de estar tranquilo: `idle`, `walk`, `cast`, `greet`, `sit`, `kneel` y los tres `talk_…`.
- **Doce gestos para todos es poco.** Con cuerpo propio, cada ataque pide el suyo. Bastaría con que se buscara antes uno con el nombre del ataque y, si no está, tirase del común 🟨.
- **El aviso no dura siempre lo mismo.** Se acorta con las fases y con la dificultad (`BossBrain.ticks`): el gesto se estira o se encoge, nunca se corta.
- **Su modelo se llama `<nombre>_body`**, como `uvogin_body`. Con el nombre a secas, al exportar se pisa la piel que ya tienen en `textures/entity/`.
- **La caja de golpes no cambia.** Lo que sobresalga, como colas o alas, no recibe golpes.

## Uno a uno

Los tics son los del aviso, en la primera fase.

| Jefe | Lo que lo hace suyo en negro | Ataques (aviso) | Lo que pide a su cuerpo |
|---|---|---|---|
| **Illumi** | El pelo larguísimo y liso, y las agujas del pecho | Golpe de mano (13) · Abanico de agujas (18) · Agujas a la sombra (10) · Agujas enterradas (12) · Zetsu (12) · Hombres aguja (22) | Moverse sin un gesto de más. Saca las agujas de la ropa, con las dos manos. Al esconderse, el cuerpo se queda quieto del todo |
| **Hisoka** | El pelo de punta y la cintura estrecha | Zarpazo (12) · Baraja (14) · Bungee Gum (17) · Amago (24) · Goma escondida (12) · Sin prisa (8) | Mucho teatro. **El amago tiene que mentir con el cuerpo**: mira a un lado y pega al otro. El tercer golpe de «Sin prisa» hace esperar |
| **Razor** | Hombros enormes y brazos largos | Empujón (14) · Saque (22) · Doble saque (22) · Remate (18) · Lluvia de balones (14) | Saque de voleibol de verdad: lanza, salta y remata. El balón, en la mano hasta que sale |
| **Pouf** | Las alas de mariposa | Bofetada (13) · Polen (22) · Polen escondido (14) · Escamas (14) · Te está leyendo (18) · Copias (14) | Las alas baten en reposo y se abren enteras con el polen, que lanza desde el aire |
| **Uvogin** | El doble de ancho que nadie, melena y brazos de oso. Va a 1,25 | Puñetazo (15) · Big Bang Impact (32) · Embestida (22) · Pedrada (22) · Rugido (28) · Doble sacudida (24) | Peso. En el Big Bang el brazo sube despacio y baja de golpe. En la pedrada arranca la roca del suelo |
| **Neferpitou** | Orejas, cola y piernas de saltar | Zarpazo (11) · Salto (13) · Zarpazos en cadena (10) · Coletazo (20) · Doctor Blythe (14) | Agacharse mucho antes de saltar. La cola avisa del coletazo. En la última fase lo mueve Terpsícora: tirones, como con hilos |
| **Meruem** | El casco y la cola con aguijón | Golpe del Rey (13) · Barrido de cola (21) · Acometida (13) · Rayo de aura (28) · Devorar aura (30) · Gungi (32) · Toda su aura (42) | Casi quieto: cuanto más fuerte pega, menos se mueve. En el Gungi pone una pieza. Al soltar toda su aura se abre de brazos, y a su lado es donde se está a salvo |

**Aparte, Doctor Blythe y Terpsícora**, que acompañan a Neferpitou. En su combate son solo partículas, pero **sus cuerpos ya existen**: son los de los Hatsus del jugador (`geo/hatsu/doctor_blythe` y `terpsichora`). Se reutilizan.

## Uvogin

![Uvogin desde los cuatro lados, en silueta y con sus ataques y gestos. Dibujo de Blockbench, no del juego](../img/modelo-uvogin-body.png)

Como en la serie: el doble de ancho que nadie, la melena gris de punta, las pieles en la cintura y en las piernas, y la araña del Fantasma en la espalda. 25 huesos, 449 cubos y 37 animaciones. En el juego, a 1,25, mide 3,7 bloques con el pelo.

**Cada ataque tiene su gesto**, que se llama como él: `wind_<ataque>` avisa y `hit_<ataque>` pega. El aviso acaba justo donde empieza el golpe.

| Ataque | Aviso, en tics | El golpe | Qué se ve |
|---|---|---|---|
| `uvogin_strike` | 15 | 18 | Carga el hombro y lo suelta con todo el cuerpo detrás |
| `big_bang` | 32 | 34 | Sube el brazo despacio y lo baja de golpe: acaba con la rodilla y el puño en el suelo |
| `bull_charge` | 22 | 10, en bucle | Se encoge, y corre con el hombro por delante hasta que choca. Al frenar, `hit_leap` |
| `boulder` | 22 | 22 | Mete las manos en el suelo, saca la roca por encima de la cabeza y la tira |
| `roar` | 28 | 24 | Coge aire echándose atrás y ruge con la melena erizada |
| `double_ring` | 24 | 30 | Los dos puños arriba y los dos al suelo |

- **Para que el juego los use** hay que buscar antes el gesto con el nombre del ataque. Mientras no se haga, los doce comunes (`wind_slam`, `hit_slam`…) hacen lo mismo, a la velocidad de siempre: valen tal cual.
- **Tranquilo:** `idle`, `walk`, `greet` (dos puñetazos en el pecho), `cast` (choca los puños), los tres `talk_…`, `sit` y `kneel`.
- **`phase2`**, a mitad de combate: se encoge y revienta en el tic 12. **`stagger`** dura 52. **`death`** dura 48 y acaba donde empieza `kneel`: **se queda de rodillas, respirando**. No muere.
- **De `idle` a un aviso, y del golpe a `idle`, saltan 5,6 píxeles**, sobre todo en las rodillas. No se nota si un gesto se mezcla con el siguiente.

## Cómo se hace otro

1. El cuerpo, en `art_templates/modelos/<nombre>_body.js`, y cómo se mueve, en `<nombre>_body_mueve.js`. En `tipos.json`, `jefe` si va con el cuerpo de una persona y `jefe_grande` si es más grande.
2. Sus ataques, en `art_templates/modelos/jefes/<nombre>_body.json`, con los tics de [la tabla](#uno-a-uno). `python lamina_jefe.py jefes/<nombre>_body.json` hace con eso su ficha de la lámina.
3. `node juntas.js <nombre>_body wind_x:hit_x` dice si el aviso casa con el golpe.

## Por dónde seguiría

Después de Uvogin, Meruem y Neferpitou, que comparten piernas y cola; luego Pouf, y al final Razor, Hisoka e Illumi, que son los que más se parecen a una persona.

[Kolumflower y PilarDeath](RENACER.md) **no valen para estos siete**, que ya tienen su aspecto en la serie. Son quienes te hacen renacer.
