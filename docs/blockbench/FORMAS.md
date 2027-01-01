# Las seis formas de raza

El cuerpo en el que se transforma quien juega, según su raza. Lo que se pidió está en `ENCARGOS.md` y cómo se usa cada una, en `DISENO-FORMAS.md`: los dos llegan con el #364.

**Aquí están solo los cuerpos.** No se ven en el juego hasta que se enganchen en `client/race/form/FormBodies`, y eso es de la otra sesión.

![Las seis, en negro y a su tamaño, junto a un jugador. Dibujo de Blockbench](../img/formas-siluetas.png)

| Forma | Archivos | Se dibuja a | Cómo va |
|---|---|---|---|
| El cuervo | `form_crow` | 0,5 | Hecho 🔀 |
| El Armazón | `form_frame` | 0,5 | Silueta aprobada |
| Rampage | `form_rampage` | 0,5 | Silueta aprobada. De lejos parece una araña, y así se queda: lo que lo hace un monstruo es la textura, muy hostil |
| El lobo | `form_wolf` | 1 | Silueta aprobada |
| La orca | `form_orca` | 1 | Silueta aprobada |
| El murciélago | `form_bat` | 0,5 | Silueta aprobada |

Los de 0,5 están hechos al doble, para que la textura tenga el doble de detalle. El centro de todos, en los pies de quien juega.

## El cuervo

![El cuervo, por los cuatro lados y con sus siete animaciones. Dibujo de Blockbench](../img/modelo-form-crow.png)

Seco y curioso. 0,9 bloques de largo y 1,6 de ala a ala. Las plumas cortas son moradas y las de volar, azules: **el morado lo ha elegido el autor**. Brillan los ojos.

| Animación | Dura | Para qué |
|---|---|---|
| `idle` | en bucle, 5,2 s | Posado: mira a golpes, tuerce la cabeza, se agacha a ver algo del suelo y se sacude |
| `hop` | en bucle, 0,4 s | En el suelo, a saltitos. Avanza **1,73 bloques por vuelta**, o sea, 4,3 por segundo, lo que anda una persona |
| `fly` | en bucle, 0,48 s | Subiendo o aleteando |
| `glide` | en bucle, 4 s | Planeando |
| `flap` | 0,4 s | El aletazo de subir. Sale de `glide` y acaba en `glide`. El ala baja a las 0,21 |
| `caw` | 0,6 s | Graznar. El pico se abre a las 0,13 y el grito va de 0,19 a 0,4 |
| `land` | 0,5 s | Posarse. Toca el suelo a las 0,16 y acaba como empieza `idle` |

**Para engancharlo:**

- **`caw` va en su propio controlador, encima de la otra.** Solo mueve `neck`, `head`, `jaw` y `throat`, así que se puede graznar volando sin cortar el vuelo. Las otras seis comparten el suyo.
- Los dos pares de alas, `_wing` abiertas y `_shut` plegadas, cambian solos: cada animación enseña las suyas. **Entre `glide` y `land`, y entre `land` e `idle`, mejor sin mezcla**, o se verían los dos a medio tamaño.
- `hop` a otro paso: se acelera o se frena con la velocidad, y los pies no patinan.

**Para la Bandada de la aldea** es el mismo pájaro: `require('./cuervo')(m, { plain: true })` lo hace más sencillo, sin barba ni dedos, para dibujar muchos a la vez. `cuervo_mueve.js` le vale igual.
