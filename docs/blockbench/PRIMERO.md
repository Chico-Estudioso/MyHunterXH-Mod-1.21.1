# El Primero

Va después de las Calamidades. **Hay tres bocetos y lo elige el autor** 🟨. Ninguno está animado ni entra en el juego: hoy sigue saliendo con su piel de persona, túnica blanca y ribetes dorados.

![Los tres bocetos, de pie, por detrás, sentado en los escalones y en silueta, junto a un jugador. Dibujo de Blockbench, no del juego](../img/primero-bocetos.png)

| | Cómo es | De dónde sale | A favor | En contra |
|---|---|---|---|---|
| **A. El que se vació** | Túnica blanca, pelo largo partido en dos y, en el pecho, un hueco con forma de ojo por el que se ve el otro lado. Le cuelgan seis hilos de oro cortados | El talismán es lo que soltó al volver | Es el de siempre, y cuenta su historia sin decirla | Es el más tranquilo de los tres |
| **B. El que volvió** | El abrigo de la expedición, tan pequeño que se le abren las costuras y sale luz. A la espalda, 149 chapas, una por cada quien | «Lo prueba, como un abrigo viejo. Me queda pequeño» | Tiene más cosas que mirar | **Cuenta demasiado pronto** que iba en la expedición: eso no se sabe hasta el cuarto acto |
| **C. El que ya no cabe** | Porcelana rota y pegada con oro, los ojos cerrados y las seis puntas del hexágono fuera del cuerpo. No toca el suelo | «No cabe en ninguna ficha» | Es el que más impone | Ya no parece alguien sentado en unos escalones |

**Lo que haría yo:** el **A** desde el principio, y el abrigo del **B** solo después de decirle su nombre, cuando vuelve a ser Iven.

## Lo que necesita, sea cual sea

Sale en tres sitios: el combate del Palacio (`story/palace/PrimeroEncounter`), la ofrenda y la pantalla de Cero. Su combate no cambia: no se gana, su vida no baja y da tres golpes.

- **Mide 2,4 bloques.** Su caja de golpes no cambia.
- **Sentado**, dejándose pegar: respira, te sigue con los ojos y casi no se inmuta.
- **Levantarse** es un momento propio: es cuando dice «Ahora yo».
- **Aparece delante de ti** y pega a los 14 tics. Tres golpes, y en el tercero caes.
- **Hablar** y **esperar**, con quien ya renace por segunda vez o más.

Los bocetos se hacen con `art_templates/modelos/primero_boceto.js` (`primero_a`, `primero_b` y `primero_c`). Cuando se elija uno, se rehace entero con sus huesos: de aquí solo se aprovecha la idea.
