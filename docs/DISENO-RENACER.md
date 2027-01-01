# Renacer: recordar o abrirse

**Decidido con el autor el 2027-01-01.** Las habilidades natas no convencían, así que se acaban: renacer da otra cosa.

- **Hecho en #NUEVO**, sin probar todavía. Lo que hubo que decidir al construirlo, [al final](#en-el-juego).
- 🟦 **Decidido**: lo ha elegido el autor.
- 🟨 **Por confirmar**: detalle mío.

> 🟦 *El mundo te olvida, pero tú no. Cada vez que renaces eliges una cosa: un Hatsu que no se te olvida, con lo que lo tenías dominado, o un tipo de Nen vecino que pasa a contar como tuyo. Nada pega más fuerte.*

## Qué eliges

| | Qué es | Cuándo lo tienes |
|---|---|---|
| **Recordar** | Un Hatsu de la vida que dejas. Vuelve **con su maestría** y ya no se te olvida nunca | 🟦 Con su estrella: Principiante, al momento; Avanzado, con ★2; Maestro, con ★3 |
| **Abrirte** | Un tipo **vecino** del tuyo en el hexágono. Sus Hatsus te cuestan como si fueran de tu tipo | Al momento |

- 🟦 **Dos tipos vecinos como mucho.** No hay más: cada tipo tiene dos. El hexágono entero sigue siendo de los Kurta, con [Emperor Time](DISENO-BLOQUE-GRANDE.md#6--emperor-time).
- 🟨 **Los Hatsus de un tipo abierto no pegan más.** Solo dejan de costar más aura.
- 🟨 **En el tercer acto, con el voto,** lo que recuerdas responde en cuanto tienes su estrella. Es tuyo de verdad, no lo que te ha enseñado alguien.
- 🟨 **El Hatsu propio que se quedaba** se sigue quedando, aparte de esto.

**Un ejemplo,** de Potenciador:

| Renacer | Elige | Qué le queda |
|---|---|---|
| 1.º | Recordar el Jajanken | Sale del Palacio sabiéndolo, con su maestría |
| 2.º | Abrirse a Transmutador | La Palma del Rayo le cuesta como una suya |
| 3.º | Recordar la Telaraña | La tendrá al llegar a ★2 |
| 4.º | Abrirse a Conjurador | Ya tiene a sus dos vecinos |
| 5.º | Recordar el Oro de araña | La tendrá al llegar a ★3 |

## Dónde acaba cada nata

🟦 Ninguna se pierde: se reparten.

| Nata | Ahora es |
|---|---|
| **Ojos encendidos** | [Emperor Time](DISENO-BLOQUE-GRANDE.md#6--emperor-time), de los Kurta |
| **Mano ladrona** | [La hoja de la mano](DISENO-BLOQUE-GRANDE.md#7--los-linajes), de los Lucilfer |
| **Sangre de asesino** | [Manos de asesino](DISENO-BLOQUE-GRANDE.md#7--los-linajes), de los Zoldyck |
| **Devorador** | El Hatsu [Cinco corazones](DISENO-BLOQUE-GRANDE.md#2--veinticuatro-hatsus) |
| **Señor del elemento** | Un [Hatsu que se aprende](HATSUS-NUEVOS.md#especialista), hecho. 🟨 Especialista, Avanzado |
| **Pulso perfecto** | Un [Hatsu que se aprende](HATSUS-NUEVOS.md#potenciador), hecho. 🟨 Potenciador, Avanzado |
| **Hilo de vida** | Un [Hatsu que se aprende](HATSUS-NUEVOS.md#emisor), hecho. 🟨 Emisor, Maestro |

🟦 **La tecla J queda libre.** Solo la usará la fusión con una bestia, que aún no se ofrece.

Con las natas se van también sus juramentos, como el Cuerpo frágil o el Aura lenta. El último commit que las tiene enteras es `bd7cd34`: de ahí salen Emperor Time, la hoja de la mano, Manos de asesino y los tres Hatsus.

## Las partidas que ya hay

🟨 **Nadie pierde nada.** Quien ya había renacido tiene pendientes tantas elecciones como veces lo haya hecho, y las hace cuando quiera desde la Tarjeta. Como lo de sus vidas anteriores no quedó guardado, para recordar elige entre lo que sabe ahora.

## Lo que no cambia

El equipo de cada renacer, los títulos, las auras y los minerales: [`archivados/DISENO-RAZAS-Y-PRESTIGIO.md`](archivados/DISENO-RAZAS-Y-PRESTIGIO.md). Y lo que se pierde, tampoco: la tabla de [la historia](GUION-HISTORIA.md#el-renacer-volver-a-empezar-con-ventaja).

## En el juego

- **La pantalla** sale al despertar. A la izquierda, tus Hatsus, los más usados primero, y los dos tipos. A la derecha, qué da cada uno. Como es para siempre, el botón pregunta dos veces.
- **Se puede dejar para luego.** La banda de la Tarjeta la vuelve a abrir, y mientras quede algo por elegir la historia te lo recuerda. Si alguien no tiene nada que elegir, no se le pide.
- **Lo que recuerdas y aún duerme** se ve apagado en tus ranuras y dice qué estrella le falta. Despierta solo al tenerla.
- **La banda de la Tarjeta** enseña lo que recuerdas y los tipos abiertos.
- **No cuenta para más.** Un tipo abierto no acerca a sus instructores, no abarata aprender ni cambia lo que te deja hacer el Creador: solo el aura que cuesta lanzar.
- **No se puede recordar** un Hatsu del Creador, que ya se queda uno, ni el del cuerpo de tu raza, que nunca se pierde.
- **La primera vez que alguien renazca** después de este cambio, los Hatsus de la vida que deja quedan apuntados. Así, aunque lo deje para luego, elige entre los de entonces y no entre los de ahora.

Las reglas viven en `nen/innate/Recall`, y lo que se guarda, en `InnateState`. Lo juegan `RebirthTests` e `IslandCheck`. Para probar: `/hxh recordar`, que olvida lo elegido y abre la pantalla.
