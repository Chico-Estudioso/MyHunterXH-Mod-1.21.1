# Capturas y pruebas pendientes, para la nube

> **Para quién es:** para el chat que trabaja en la nube. Los modelos se hacen en el ordenador del autor, y allí **no se abre el juego**. Todo lo
> que haya que ver dentro del juego se apunta aquí y se hace en la nube.
>
> **Cómo se usa:** se hacen las fotos, se mira cada una con su columna «Está bien si…» y se cambia el estado. Lo que salga mal se escribe en
> [Lo que ha salido mal](#lo-que-ha-salido-mal), con el nombre de la foto, y lo arregla el chat de Blockbench.

| Estado | Quiere decir |
|---|---|
| ⬜ | Sin mirar en el juego |
| 🔁 | Se vio bien o casi, y después se cambió: hay que volver a mirarla |
| 👁️ | Vista en una foto del juego y correcta. No es un ✅: jugarlo es cosa del autor |

## Cómo se sacan

1. **Solas.** Al abrir o actualizar un PR, la CI hace el trabajo **`cliente (guaridas)`**. Las fotos van dentro de su
   registro, en las líneas `CLIENTE_JPG`.
2. **A mano, en una máquina de la nube**, la parte de las guaridas:

   ```
   LIBGL_ALWAYS_SOFTWARE=1 GALLIUM_DRIVER=llvmpipe xvfb-run -a -s "-screen 0 1280x720x24" ./gradlew runClientCheck -Pfotos=guaridas > registro.txt 2>&1
   ```

3. **Verlas.** Cada línea `CLIENTE_JPG` lleva el nombre de la foto y la foto entera, en base64. Las baja y las junta en hojas `python art_templates/hatsus/nube.py <rama> guaridas [aura]`.

El registro tiene que acabar en `CLIENTE OK`. Si pone `CLIENTE ERROR`, la línea dice qué ha fallado.

## El aura

Rama `claude/blockbench-aura`. Cómo tiene que verse: [`DISENO-AURA.md`](DISENO-AURA.md).

### Fotos que ya salen solas

Las hace `auras(…)` en `client/dev/ClientCheck`, dentro de **`cliente (guaridas)`** y de **`cliente (guaridas, con mods)`**, que lleva Sodium e Iris.

| Foto | Qué se ve | Está bien si… | Estado |
|---|---|---|---|
| `aura-ten`, `-ken`, `-ryu`, `-ren` | Cada postura, de frente | Se distinguen sin leer cuál es, y al jugador se le ve entero por dentro | 👁️ |
| `aura-estallido-1` a `-3` | El Ren al encenderse | Revienta, hay una onda en el suelo y suben piedras del bloque que se pisa | 👁️ |
| `aura-muro` | En Ren, con un muro delante | **No se ve nada de aura por delante del muro**, solo lo que asome por encima | 👁️ |
| `aura-ligera` | El Ren con el detalle en Ligera | Se reconoce, con menos color por dentro | 👁️ |
| `aura-contorno` | El Ren con el contorno brillante puesto | Sale la línea alrededor del cuerpo | 👁️ |
| `aura-ren-noche` | De noche | Brilla igual que de día, sin bordes negros | 👁️ |
| `aura-corriendo` | Corriendo hacia un lado | Las puntas se echan hacia atrás | 👁️ |
| `aura-ryu-golpe` | Un golpe en Ryu | Se hincha **en el brazo que pega**, no al lado | 👁️ |
| `aura-carga-media`, `-llena`, `-aguantada` | Cargando un Hatsu con las dos palmas | Crece, tira hacia las manos y al llenarse salen jirones y líneas; luego se calma | 👁️ |
| `aura-ko` | El Ko preparado | El cuerpo sin nada y todo **en el puño** | 👁️ |
| `aura-poca` | Ken con el 4 % del aura | Más pequeña y apagada | 👁️ |
| `aura-zetsu-recoge` | De Ren a Zetsu, a mitad | Se mete hacia el cuerpo | 👁️ |
| `aura-ojos-ten`, `-ken`, `-ren`, `-estallido`, `-ko`, `-espada` | Desde los ojos | Llamas en los bordes y en la mano, y **la mira libre** | 👁️ |
| `aura-enemigos` | Dos cazadores y un jefe ya en serio | Ten a la derecha de la foto, Ken a la izquierda y el jefe en Ren. **Las tres blancas** | 👁️ |
| `aura-enemigos-gyo` | Los mismos, después de mirarlos con Gyo | Cada una de su color: roja, morada y dorada | 👁️ |
| `aura-veinte` | Veinte en Ren | Se ven todas y ninguna sale en blanco o cuadrada | 👁️ |

Miradas el 2026-12-30 en el commit `ec9df2ed`, en los dos trabajos. **Dos cosas para más adelante:** en las de carga siguen la bola lisa y el círculo del suelo de antes, que se irán con cada Hatsu nuevo; y en `aura-ojos-ko`, la mesa que se lleva en la mano tapa el puño.

En el registro, las líneas `AURA` dicen lo que cuesta con veinte: entera, ligera y apagada. En la nube dibuja el procesador, así que las imágenes por segundo solo sirven para comparar entre ellas.

### Lo que nadie saca todavía

| Qué | Cómo se llega | Está bien si… | Estado |
|---|---|---|---|
| Iris con un paquete de sombras puesto | Cualquier paquete, en Ren y de noche | Se ve de color y con los tonos oscuros, no toda blanca. **Con Iris hay un camino aparte** (`NenRenderTypes.AURA_PACK`) que la CI no prueba | ⬜ |
| Gráficos en «Fabulosos» | Cambiarlo en las opciones | Se ve igual, también en primera persona | ⬜ |
| Nadando, planeando y agachado | En Ren, en cada postura | La envoltura se tumba con el cuerpo y no se queda de pie | ⬜ |
| Bajo el agua, y mirándolo desde fuera | Alguien en Ren dentro del mar | Desde fuera la tapa el agua, como a su cuerpo | ⬜ |
| Dos personas | Trabajo `red`, o dos clientes | Los dos ven lo mismo a la vez, y el Zetsu del otro no se ve | ⬜ |

## Lo que ha salido mal

*(Vacío. Una línea por cosa: nombre de la foto, qué se ve y qué debería verse.)*

## Cada cosa nueva

El chat de Blockbench añade aquí su apartado, con estas mismas tablas, **antes** de abrir el PR.
