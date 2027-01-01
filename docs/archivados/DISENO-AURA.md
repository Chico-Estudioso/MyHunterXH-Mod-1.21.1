# El aura de Nen

Pedido por el autor el 2026-12-30: es lo más urgente del mod. Sustituye al cono de ahora y a sus partículas.

![El Ren de frente, de lado y desde arriba](../img/aura-ren.jpg)

*Dibujo hecho con el código del mod, fuera del juego. No es una foto del juego.*

| Parte | Cómo está |
|---|---|
| Cómo es cada técnica, el estallido y los seis colores | 🎨 Aprobados por el autor en dibujo (2026-12-30) |
| Dibujarla en el juego: jugadores, enemigos y jefes | 🔀 Hecho, sin ver en el juego |
| Cargar un Hatsu, correr, poca aura y la primera persona | 🔀 Hecho, sin ver en el juego |
| El cono de antes y sus partículas | Borrados |
| El contorno brillante | Se queda como opción, apagada de serie |

## Cómo es

- **La forma:** una sola campana separada del cuerpo, ancha en los pies y cerrada en curva sobre el suelo. Los lados suben en cuatro escalones, cada uno acabado en un pico recto, y la punta de en medio
  llega a casi el doble de la altura de quien la lleva. El borde es claro y casi opaco; por dentro, un velo.
- **La fuerza:** tres tonos que salen de `cap.auraColor()`: uno oscuro por fuera, el color en medio y uno más vivo cerca del cuerpo, con manchas que se mezclan. Trozos que se sueltan hacia arriba y chispas claras.
- **Se mueve a saltos,** doce veces por segundo. Cada punta nace, crece y se suelta por su cuenta, y vuelve a salir en otro sitio y de otro largo: no se repite.
- **Desde arriba** las puntas se abren como una estrella, para que se lea igual.
- **Los jirones, los bordes rotos y las líneas** se guardan para el momento de encender el Ren y para la carga al máximo.

## Cada técnica

![Ten, Ren y Ken, de frente y de lado, de día y de noche](../img/aura-tecnicas.jpg)

| Técnica | Qué la distingue |
|---|---|
| **Ten** | La misma envoltura en pequeño: sigue los hombros y la cabeza, sin escalones. Ondea despacio y le suben hilos de vapor |
| **Ren** | La grande: cuatro escalones, puntas que cambian sin parar, trozos que se sueltan y chispas |
| **Ken** | Más baja que el Ren e igual de ancha. Borde el doble de grueso, por dentro más cargada, y las puntas casi quietas. No suelta nada |

## Cuando se reparte: Ryu y Ko

![Ryu al pegar y en una patada, y el Ko en el puño, de frente y de lado, de día y de noche](../img/aura-reparto.jpg)

| Técnica | Qué la distingue |
|---|---|
| **Ryu** | La envoltura se queda fina y apagada, y se hincha donde está el aura: allí va más viva, con el borde grueso y puntas hacia fuera |
| **Ko** | El cuerpo se queda sin nada. Todo está en el puño, denso y con puntas pequeñas, y unas rayitas se meten en él. Al dar el golpe se gasta |

**A dónde va el aura en el Ryu.** El juego no lo guarda: el Ryu es una sola tecla. Va **al brazo con el que pegas, y a las piernas al correr o saltar**. Parado, se queda casi toda repartida, con un poco más en el brazo bueno.
Solo es lo que se ve; no cambia nada de lo que pega o aguanta.

## Encender el Ren y ponerse en Zetsu

![El estallido del Ren y el Zetsu, paso a paso, de día y de noche](../img/aura-tiempos.jpg)

- **El estallido** dura algo más de un segundo. Coge aire, con el aura apretada contra el cuerpo; revienta a su mayor tamaño, con el borde roto, jirones que se arrancan y líneas a los lados; abre una onda en el suelo y levanta
  piedras. Luego se calma hasta quedarse en el Ren de siempre, con alguna piedra suelta.
- **El Zetsu** dura tres cuartos de segundo. Se le meten las puntas, se pega al cuerpo, se va al pecho y se apaga con un brillo. Después **no se ve nada**, como hoy.

*Dibujos hechos con el código del mod, fuera del juego.*

## Los seis colores

![El Ren en los seis colores, de día y de noche](../img/aura-colores.jpg)

El tono vivo se corre hacia el cian o el magenta, y el oscuro hacia el azul o el rojo: por eso el azul tiene un borde marino y el morado manchas rosas. Dos no siguen la regla, porque de noche se ensuciaban:
el rojo va al rosa vivo y el dorado al ámbar. Vale también para los colores que se eligen en el Espejo.

*Dibujos hechos con el código del mod, fuera del juego.*

## Además

| Cuándo | Qué hace |
|---|---|
| **Aura encendida sin ninguna técnica** | Una envoltura más floja que el Ten, que se deshace por arriba |
| **Cargando un Hatsu** | Crece con la carga y tira hacia donde se junta la energía: el puño, las palmas… Al llenarse suelta toda la fuerza un momento y se calma. Al lanzarlo da un último golpe hacia fuera |
| **Corriendo** | Las puntas se echan hacia atrás, más cuanto más alto |
| **Con menos de una cuarta parte del aura** | Encoge y parpadea |
| **Con más nivel** | Hasta un 14 % más grande, a nivel 100 |
| **Nadando o planeando** | Se tumba con el cuerpo |
| **En primera persona** | Llamas en los dos bordes de la pantalla y alrededor de las manos. El centro queda libre: lo comprueba `AuraTests` |
| **Los enemigos** | Su postura de verdad. A un jefe se le ve en Ken, en Ren desde que se pone serio, y se le apaga cuando está aturdido |

## Quién la ve

- **La de otro jugador,** todos, como el cono de antes. **La de un enemigo,** quien ya tiene el Nen despierto.
- **En Zetsu no se ve nada,** ni a quien es invisible.
- **Lo que se carga con In no se nota:** a los demás no les llega la carga, así que tampoco crece el aura.
- **No se ve a través de las paredes.** La lámina de delante se acerca a la cámara, y se para antes de tocar un bloque.
- **La de un enemigo sale blanca hasta que lo miras con Gyo,** porque el color dice de qué tipo es. Basta con tenerlo delante, a 24 bloques o menos y sin una pared en medio. Entonces coge su color y ya no lo pierde.
  Es cosa de cada uno: lo que tú has mirado no se lo enseña a los demás. Los tuyos, la gente de tu clan y quien te enseña salen siempre de su color.

## Los ajustes

En `config/myhunterxh-common.toml`, apartado `[visuals_3d]`, o en la pantalla de configuración del mod.

| Ajuste | De serie | Qué hace |
|---|---|---|
| `enable_3d_aura` | Sí | El aura entera. Sin ella no se dibuja ninguna |
| `aura_detail` | `COMPLETA` | `LIGERA` cambia la mitad de veces, y de lejos aún menos; va con una sola lámina y sin piedras |
| `aura_outline` | No | El contorno brillante. Deja ver a la gente a través de las paredes, así que en un servidor manda lo que diga el servidor |

## Cómo está hecha

`client/aura/AuraPainter` la pinta píxel a píxel, a 24 por bloque, según desde dónde se mire. No usa clases de Minecraft, así que `art_templates/aura/probar.py` enseña lo mismo que saldrá en el juego.
Son dos láminas que miran a la cámara: una delante del cuerpo, con el borde y el velo, y otra detrás, con las manchas.

La onda (`wave`) va tumbada en el suelo y las piedras (`stone`) son cubos sueltos: las dos cuentan los saltos desde que se encendió, así que todos ven lo mismo sin enviar nada en cada paso.

| Clase | Qué hace |
|---|---|
| `AuraBody` | El aura de alguien: en qué técnica está, cuánto hace que cambió y qué forma le toca |
| `AuraSheet` | La hoja donde se pinta. **La pinta otro hilo**: el juego no espera, y mientras llega la nueva se ve la anterior |
| `AuraRenderer` | Ponerlas en el mundo, la onda y las piedras |
| `FirstPersonAura` | Los bordes y las manos |
| `Limbs` | Dónde tiene cada jugador las manos y los pies, para el Ryu, el Ko y la carga |
| `nen/system/AuraLook` | Lo que el servidor cuenta de cada uno, y quién sabe ya de qué color es un enemigo |

## Lo que cuesta

Medido pintando fuera del juego, en el ordenador del autor:

| | Antes de aligerarla | Ahora |
|---|---|---|
| Ten | 1,35 ms | 0,36 ms |
| Ren | 1,37 ms | 0,85 ms |
| Ryu | 2,33 ms | 0,51 ms |
| El estallido | 2,27 ms | 1,22 ms |

Veinte personas en Ren son unos 240 dibujos por segundo: la quinta parte de un núcleo, en un hilo aparte. El dibujo es el mismo de antes. **Las imágenes por segundo dentro del juego no se han medido en un ordenador normal.**
