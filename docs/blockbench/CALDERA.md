# Furnadoom, la máquina de la Caldera apagada

🟦 **El nombre es del autor (2027-01-01).**

Es el paso 4 de [La Caldera](../DISENO-LA-CALDERA.md#la-apagada-por-dentro): lo que sigue andando solo por la fábrica vacía. **El modelo está acabado**, y para el autor también. No hay que volver a encargarlo: falta ponerla en el juego.

![La máquina desde los cuatro lados, junto a un jugador, y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-caldera-vigia-body.png)

Una caldera de cobre con patas de hierro. Dentro del horno le queda fuego, y por eso no se ha parado.

- **El sello de la fábrica, en el pecho:** una rueda dentada con una mano abierta dentro.
- **La mano derecha es la del sello:** enorme y abierta. La izquierda es la pala del carbón.
- **Por cabeza, un farol de mina** colgado de un cuello de grúa. La visera es el párpado, y la trampilla de abajo, la boca.
- **El manómetro avisa:** la aguja y el humo suben antes de cada golpe.
- **Del cinturón le cuelgan tres llaves,** tantas como las del vapor.

| Gesto | Qué hace | Cuándo pega |
|---|---|---|
| `idle` | Ronda con el farol sin mover los pies, y resopla | |
| `walk` | Cada paso cae con todo el peso | |
| `stop` | ¡Alto! Enseña la mano. Para cuando te ve | |
| `attack` | Un palazo de lado | Tic 3 |
| `cast` | Abre el horno y suelta la llamarada | Tic 10 |
| `wake` | Se enciende y se levanta. Empieza igual que `sit` | |
| `sit`, `kneel` | Apagada, sentada y a oscuras | |
| `death` | Suelta la presión y se apaga. No se rompe: se puede volver a encender | |

## Para engancharla

- Se dibuja con `caldera_vigia_body`, **a la mitad de tamaño** (`0.5`), como los miembros del Corazón Carmesí.
- El paso está hecho para una velocidad de **0,22**.
- 🟦 Se llama **Furnadoom**. **Al ganarle se vuelve un aliado**: se queda donde está, te da la enhorabuena y te dice que pronto tendrás noticias suyas (autor, 2027-01-01). Para qué servirá, más adelante.
- 🟨 Lo que diría: «Enhorabuena. Pronto tendrás noticias mías.» Lo que aguanta y lo que pega lo pone la sesión del código.
- Sin prisa: el autor quiere antes todo lo demás que hay abierto.
- Fotos que habrá que hacer: apagada en la sala de hornos, levantándose y con el horno abierto.

`art_templates/modelos/caldera_vigia_body.js` es el cuerpo y `caldera_vigia_body_mueve.js`, el movimiento.
