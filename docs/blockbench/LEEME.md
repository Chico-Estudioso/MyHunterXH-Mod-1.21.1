# Retocar las animaciones de carga en Blockbench

Las posturas del jugador al cargar, canalizar y soltar una técnica son animaciones normales de Blockbench. Se pueden
cambiar sin tocar código.

| Archivo | Qué es |
|---|---|
| [`jugador.geo.json`](jugador.geo.json) | Maniquí del jugador, solo para trabajar. No va en el juego |
| `src/main/resources/assets/myhunterxh/player_animations/nen_cast.animation.json` | Lo que ven los demás |
| `…/player_animations/nen_cast_fp.animation.json` | Tus manos en primera persona. Solo usa los dos brazos |
| `…/player_animations/nen_air.animation.json` | Las piernas en el aire. Solo `root` y las dos piernas: van debajo de cualquier gesto |
| `…/player_animations/nen_shu.animation.json` | Un golpe por tipo de arma cuando lleva Shu. Solo tercera persona |

**Los cuatro los escribe un script** de `art_templates/player_animations/`: `generar.py` los dos primeros, `aire.py` las piernas y `shu.py` los golpes. Si retocas uno a mano en Blockbench, el script lo pisaría la próxima vez: mejor cambiar el número en el script.

## Pasos

1. Blockbench → *Open Model* → `jugador.geo.json`. Si quieres, ponle una skin de 64×64.
2. Pestaña **Animate** → *Import Animations* → el archivo que vayas a tocar.
3. Mueve los huesos y guarda **en el mismo archivo**.
4. En el juego, **F3 + T** recarga las animaciones sin reiniciar.

## Nombres

Cada postura tiene `.charge` (se mantiene mientras cargas) y `.release` (al soltar). Las que se canalizan tienen también
`.channel`. No cambies los nombres: si falta uno, la CI falla.

| Nombre | Dónde se junta la energía |
|---|---|
| `fist` | Puño derecho, atrás. También el Ko |
| `palm` / `palms` | Una palma / las dos juntas a la cadera |
| `finger` | La punta del dedo |
| `sky` | Mano en alto |
| `body` | Todo el cuerpo |
| `clasp` | Entre las dos manos |
| `mind` | La sien |
| `ground` | La mano en el suelo |
| `throw` | Mano atrás, para lanzar |
| `slam` | El Big Bang Impact: el puño arriba, por encima de la cabeza, y al soltar baja hasta el suelo con todo el cuerpo |
| `rock` | La Roca: un pie atrás y el brazo cargado con todo el peso. En primera persona el brazo lo pone ella |

Qué técnica usa cada una está en `hatsu/CastFocus.java`. `waist` arrastra cabeza, tronco y brazos. Quien sea zurdo ve la
postura en espejo.

## Las piernas en el aire (`nen_air`)

| Nombre | Dura | Qué es |
|---|---|---|
| `air.rise` | 0,25 s y se queda | Subiendo, con una rodilla arriba |
| `air.fall` | en bucle, 0,8 s | Cayendo, las piernas a destiempo |
| `air.fly` | en bucle, 1,2 s | Volando, las dos juntas hacia atrás |
| `air.land` | 0,3 s | Llegar desde poco alto: flexiona y se levanta |
| `air.kneel` | 0,7 s | Llegar desde alto. La rodilla toca a los 0,1 s y se levanta desde los 0,4 s |
| `air.<id>` | 0,3 s y se queda | Las propias de los doce Hatsus de Maestro |

![Las cinco comunes, dibujadas fuera del juego](../img/gestos-aire-comunes.jpg)

Las doce propias, con el gesto de cada Hatsu encima: [primera mitad](../img/gestos-aire-maestros-1.jpg) y [segunda](../img/gestos-aire-maestros-2.jpg).

## Los golpes con Shu (`nen_shu`)

En Minecraft el golpe entra en el mismo clic, así que no hay carga: cada uno empieza ya recogido.

| Nombre | Dura | El arma llega | Qué es |
|---|---|---|---|
| `shu_sword.release` | 0,5 s | 0,08 s | Estocada larga |
| `shu_axe.release` | 0,8 s | 0,1 s | Tajo de arriba abajo. Se queda abajo hasta los 0,44 s |
| `shu_trident.release` | 0,7 s | 0,1 s | Embestida a dos manos, con el hombro izquierdo por delante |
| `shu_mace.release` | 1,0 s | 0,1 s | Mazazo al suelo. Rebota a los 0,25 s y vuelve a caer a los 0,36 s |
| `shu_bow.release` | 0,5 s | 0,07 s | El retroceso, con la flecha ya fuera |

![Los cinco golpes, dibujados fuera del juego](../img/gestos-shu.jpg)

Se leen también sin las piernas, para cuando vas andando o por el aire: [los mismos, en el aire](../img/gestos-shu-aire.jpg).

## Hacer uno nuevo

1. Se escribe en `aire.py` o en `shu.py`, a partir de los que hay. Lo común está en `comun.py`: `P` lleva cada mano a un sitio; `aimed` pone el brazo para que el **arma** apunte adonde digas (va a escuadra con el brazo: la coloca Minecraft); `plant` deja los pies justo en el suelo.
2. `python3 art_templates/player_animations/shu.py` lo escribe y mira lo que tiene que cumplir: que acabe en reposo, que nada se hunda y que el arma llegue a tiempo.
3. `python3 art_templates/player_animations/ensenar.py shu` lo dibuja sin abrir el juego, con el mismo código que lo mueve en él y el arma en la mano. Con `lamina` detrás, va a `docs/img/`.

## Lo que no hace

- Los codos no se doblan: el brazo del jugador es una sola pieza.
- Con un objeto en la mano, este se oculta mientras dura la postura.
