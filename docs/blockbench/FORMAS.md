# Las seis formas de raza

El cuerpo en el que se transforma quien juega, según su raza. Lo que se pidió está en `ENCARGOS.md` y cómo se usa cada una, en `DISENO-FORMAS.md`: los dos llegan con el #364.

**Aquí están solo los cuerpos.** No se ven en el juego hasta que se enganchen en `client/race/form/FormBodies`, y eso es de la otra sesión.

![Las seis, en negro y a su tamaño, junto a un jugador. Dibujo de Blockbench](../img/formas-siluetas.png)

| Forma | Archivos | Se dibuja a | Cómo va |
|---|---|---|---|
| El cuervo | `form_crow` | 0,5 | Aprobado por el autor (2027-01-01) 🔀 |
| El Armazón | `form_frame` | 0,5 | Silueta aprobada |
| Rampage | `form_rampage` | 0,5 | Hecho 🔀, a falta de que lo vea el autor. De lejos parece una araña, y así se queda: lo que lo hace un monstruo es la textura, muy hostil |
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

## Rampage

![Rampage, por los cuatro lados y con sus diez animaciones. Dibujo de Blockbench](../img/modelo-form-rampage.png)

Encorvado, con la cabeza por delante. Carne oscura y agrietada, media cara de hueso con la cuenca vacía y, en la otra media, un ojo encendido. Los mollogones van de oscuro en la raíz a rojo vivo en la garra. Brillan el ojo y algunas grietas. Sin sangre.

| Animación | Dura | Para qué |
|---|---|---|
| `idle` | en bucle, 4 s | Respira con todo el cuerpo, y cada tanto la cabeza se le va de golpe hacia un lado. Los seis mollogones, cada uno a su compás |
| `walk` | en bucle, 0,7 s | Con dos mollogones de muletas. Avanza **1,75 bloques por vuelta** |
| `run` | en bucle, 0,6 s | Le llevan cuatro mollogones, en diagonal. Avanza **3,75 bloques por vuelta** |
| `climb` | en bucle, 0,8 s | Trepando. Sube **3,2 bloques por vuelta**, los 0,2 por tic del código. La pared, a 0,45 bloques de su centro |
| `claws` | 0,62 s | El clic. El primer mollogón cae a los 0,25 y el segundo, a los 0,4 |
| `grab` | 1,8 s | Coge a los 0,3 y se lo trae delante de la cara, donde lo sujeta hasta los 1,5. El código lanza antes |
| `throw` | 0,7 s | Sale de tenerlo cogido y lo suelta a los 0,1 |
| `hook` | 0,4 s | Los dos de arriba salen disparados y enganchan a los 0,2 |
| `fan` | 1 s | Se recoge, salta y da una vuelta entera. Cae a los 0,45 |
| `bite` | 0,9 s | Se echa atrás con la boca abierta y muerde a los 0,4 |

**Para engancharlo:**

- **`grip`**, al final de `limb_1`, es donde va a quien coge. En `grab`, desde los 0,56, queda 1,6 bloques delante y 2,1 de alto, y la uña baja hasta 1,9 y 1,7, que es por donde lo sujeta `clutch`.
- **Las garras llegan a 4 bloques** en `claws`, `grab` y `throw`. El código pega hasta 4,5, contados hasta el borde de quien recibe.
- `walk`, `run` y `climb` a otro paso: se aceleran o se frenan con la velocidad, y ni los pies ni las garras patinan.
- **Con los mollogones abiertos ocupa más de 4 bloques de ancho**, y su caja es de 0,9: en un pasillo se meterán en la pared.
