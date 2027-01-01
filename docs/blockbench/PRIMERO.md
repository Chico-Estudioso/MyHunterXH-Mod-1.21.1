# El Primero

**Tiene cuerpo, hecho de la imagen que mandó el autor** el 2027-01-01, y ya sale con él 🔀: en los escalones del Palacio, en la pantalla de Cero y en la ofrenda. Falta su combate, que es de la fase siguiente: ahí van `alzarse` y `palma`.

![El Primero desde los cuatro lados, junto a un jugador, y con sus gestos. Dibujo de Blockbench, no del juego](../img/modelo-gente-primero.png)

La capucha está vacía: dentro solo hay dos ojos encendidos. En el pecho lleva otro, de oro, con sus rayos. **No toca el suelo.** Los lados y la espalda no salen en la imagen y son inventados.

## Cómo está enganchado

Es `el_primero_body`, con 98 cubos y 25 animaciones. Flota: [cómo se dice](GENTE.md#los-veintinueve-nuevos).

| Animación | Cuándo |
|---|---|
| `sit` | Sentado en los escalones, dejándose pegar |
| `alzarse` | De sentado a flotando, en dos segundos. Para «Ahora yo» |
| `palma` | Aparece delante y pega. **Cae en el tic 14**, como el combate |
| `cast` | Lanza: los rayos del pecho se abren |
| `idle`, `talk_right`, `talk_left`, `talk_both` | Esperar y hablar, con quien ya renace por segunda vez |

## Los bocetos de antes

Ya no hay que elegir ninguno.

![Los tres bocetos, de pie, por detrás, sentado en los escalones y en silueta, junto a un jugador. Dibujo de Blockbench, no del juego](../img/primero-bocetos.png)

| | Cómo es | De dónde sale | A favor | En contra |
|---|---|---|---|---|
| **A. El que se vació** | Túnica blanca, pelo largo partido en dos y, en el pecho, un hueco con forma de ojo por el que se ve el otro lado. Le cuelgan seis hilos de oro cortados | El talismán es lo que soltó al volver | Es el de siempre, y cuenta su historia sin decirla | Es el más tranquilo de los tres |
| **B. El que volvió** | El abrigo de la expedición, tan pequeño que se le abren las costuras y sale luz. A la espalda, 149 chapas, una por cada quien | «Lo prueba, como un abrigo viejo. Me queda pequeño» | Tiene más cosas que mirar | **Cuenta demasiado pronto** que iba en la expedición: eso no se sabe hasta el cuarto acto |
| **C. El que ya no cabe** | Porcelana rota y pegada con oro, los ojos cerrados y las seis puntas del hexágono fuera del cuerpo. No toca el suelo | «No cabe en ninguna ficha» | Es el que más impone | Ya no parece alguien sentado en unos escalones |

## Lo que necesitaba

Sale en tres sitios: el combate del Palacio (`story/palace/PrimeroEncounter`), la ofrenda y la pantalla de Cero. Su combate no cambia: no se gana, su vida no baja y da tres golpes.

- **Mide 2,4 bloques.** Su caja de golpes no cambia.
- **Sentado**, dejándose pegar: respira, te sigue con los ojos y casi no se inmuta.
- **Levantarse** es un momento propio: es cuando dice «Ahora yo».
- **Aparece delante de ti** y pega a los 14 tics. Tres golpes, y en el tercero caes.
- **Hablar** y **esperar**, con quien ya renace por segunda vez o más.

Los bocetos se hacen con `art_templates/modelos/primero_boceto.js` (`primero_a`, `primero_b` y `primero_c`).
