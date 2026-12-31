# Los siete jefes

Van después del Primero. Aquí está lo que hace cada uno en su combate y lo que le pide a su cuerpo. **Ninguno está empezado** ⬜.

Los números salen de sus kits, en `boss/fight/`. No se tocan.

## Lo que hay que saber antes

- **Son de la serie: se hacen como allí.** La misma regla que con las Calamidades. Hoy llevan el cuerpo de persona de siempre con una piel.
- **El jefe y el instructor son la misma entidad.** El modelo que se haga sale en los dos sitios: en la arena, enseñando, en el Coliseo y en las pantallas. Tiene que saber estar tranquilo, no solo pelear.
- **Los gestos ya se piden por nombre.** `Move.Pose` lanza uno al avisar (`wind_jab`, `wind_throw`, `wind_slam`, `wind_crouch`, `wind_gather` y `wind_aim`) y otro al caer (`attack`, `hit_throw`, `hit_slam`, `hit_leap`, `hit_release` y `hit_aim`). Un modelo nuevo tiene que traer esos doce, más `neutral` y `stagger`, y los de estar tranquilo: `idle`, `walk`, `cast`, `greet`, `sit`, `kneel` y los tres `talk_…`.
- **Doce gestos para todos es poco.** Con cuerpo propio, cada ataque pide el suyo. Bastaría con que se buscara antes uno con el nombre del ataque y, si no está, tirase del común 🟨.
- **El aviso no dura siempre lo mismo.** Se acorta con las fases y con la dificultad (`BossBrain.ticks`): el gesto se estira o se encoge, nunca se corta.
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

**Aparte, dos cuerpos más:** Doctor Blythe y Terpsícora, que acompañan a Neferpitou. Hoy son solo partículas.

## Por dónde empezaría

**Uvogin**: es el que más cambia por silueta y el que mejor enseña si el peso funciona. Después Meruem y Neferpitou, que comparten piernas y cola; luego Pouf, y al final Razor, Hisoka e Illumi, que son los que más se parecen a una persona.

Los dos cuerpos guardados, [Kolumflower y PilarDeath](MODELOS-GUARDADOS.md), **no valen para estos siete**, que ya tienen su aspecto en la serie. Son para jefes nuevos.
