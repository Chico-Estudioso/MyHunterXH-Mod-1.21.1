# La dificultad de los enemigos corrientes: la curva D

**Decidido el 2027-01-01 y construido (#366), sin jugar.** El autor vio cuatro curvas y eligió la **D**, los de siempre algo más duros y gente nueva, con los **cinco** nuevos. 🔀 Faltan la medida de la CI, jugarlo, y **la historia de los cinco**, que la pone el autor.

![Cuánta vida te cuesta un encuentro normal según tu nivel, con las cuatro curvas](img/dificultad-curvas.png)

*Gráfica hecha con cuentas, no jugando. Un encuentro normal es la media de los enemigos que salen sueltos a ese nivel, contando más a los que más salen.*

⚠️ **Todo lo de este documento son cuentas de alguien que pelea solo con la espada, y de antes de [la escala](../BALANCE.md) (§46).** Con sus Hatsus, el mismo encuentro cuesta bastante menos; y solo con la espada, ahora, bastante más desde el nivel 30. Cuánto, con `curva.py hatsus`.

## Qué se nota

- **Antes, del nivel 5 en adelante un encuentro normal te quitaba alrededor de un 5 % de la vida.** A nivel 58, un 3 %. Ahora, entre el 15 y el 25 % casi todo el camino hasta renacer.
- **El principio casi no cambia.** La calle tampoco: el Matón, el Mafioso y el Guardia son los mismos y a nivel 100 caen de un golpe. Solo que cada vez salen menos, y su sitio lo ocupa quien te obliga a pelear.
- **Solo cambian los que salen sueltos por el mundo.** Campamentos, sitios con guardia, sucesos, tramas, historia, Pórpora y jefes siguen igual.

## Los cinco nuevos

![Los cinco, de frente y de espaldas](img/enemigos-sueltos.png)

*Dibujo de sus aspectos, no una foto del juego. De izquierda a derecha, en el orden de la tabla.*

🟦 **Los nombres son del autor** (2027-01-01). Su historia, pendiente. Para cambiar un nombre: `entity.myhunterxh.<id>` y su huevo en `lang/`, y su ficha en `phone/Bestiary`. El aspecto también se puede repintar.

| Quién (`id`) | Cuándo sale | Lo que solo sabe hacer él | Cómo se le gana | Costumbres |
|---|---|---|---|---|
| **Yango Sergon**, el que despierta contigo (`despierta_contigo`) | Con la licencia. Solo o en pareja | Lleva el Nen sin encender. Desde tu nivel 5, al verte se para algo más de un segundo y lo enciende | Pegándole mientras se para: no tiene defensa | Corta |
| **Sargento Escarlata**, el veterano de la mafia (`veterano_mafia`) | ★1. Solo. Si la mafia se fía de ti, ni sale ni te ataca | Nada que no sepan otros | Quítale a la gente de alrededor antes de cargar | Manda, corta |
| **Krust Goldon**, el del escudo (`escudo_nen`) | ★2. Solo | Levanta un escudo que para todo lo que le llega de frente. Son puntos de aura: se van perdiendo y pasan de verde a rojo | Gira despacio: por la espalda. O rompiéndolo a golpes, o de uno con un Ko. Roto, se queda parado y al descubierto | Engaña, choca |
| **Denkonito**, el que te persigue (`perseguidor_nen`) | ★3. Solo | No te suelta por dejar de verte, y de lejos corre más. Se le oyen los pasos y deja polvo | De frente. O con Zetsu, lejos o a cubierto, tres segundos. Hasta tu casa no te sigue | Corta, se cansa |
| **Pirs Sitto**, el tirador (`tirador_nen`) | ★3. Solo o en pareja | Nada que no sepan otros: pelea de lejos | Encima, sin dejarle sitio | Choca, se aparta |

La primera vez que ves lo propio de uno, un consejo te dice cómo se le gana. Las costumbres son las de [`DISENO-RIVALES.md`](DISENO-RIVALES.md).

## Las cuatro que se compararon

| | A. Como estaba | B. Los mismos, más duros | C. Los mismos, en más cantidad | **D. La elegida** |
|---|---|---|---|---|
| **Niveles del 5 al 62 en «medio difícil»** | 0 de 58 | 20 de 58 | 35 de 58 | **50 de 58** |
| **Por qué no** | Desde el nivel 5 no hace falta pensar | Del 1 al 4 te quitan entre el 61 y el 88 % de la vida, y el Matón deja de caer de un golpe | Del 1 al 4, entre el 75 y el 94 %, y se sube de nivel mucho más deprisa | |

**Vida que te cuesta un encuentro normal**

| | Examen (nv 1) | Ten (nv 5) | ★1 (nv 13) | ★2 (nv 24) | ★3 (nv 40) | Renacer (nv 58) | ★4 (nv 63) |
|---|---|---|---|---|---|---|---|
| **A** | 27 % | 7 % | 11 % | 7 % | 5 % | 3 % | 2 % |
| **B** | 61 % | 13 % | 26 % | 15 % | 16 % | 10 % | 8 % |
| **C** | 76 % | 18 % | 33 % | 23 % | 18 % | 12 % | 9 % |
| **D** | 28 % | 18 % | 37 % | 15 % | 23 % | 21 % | 16 % |

**Medio difícil** es que un encuentro normal te cueste entre el 15 y el 40 % de la vida, sin esquivar, sin Hatsus y sin curarte. Es lo que tu Tarjeta llama **Favorable**. Por debajo da igual pelear bien o mal; por encima, dos seguidos te dejan temblando.

**La D queda un poco por debajo de la que se enseñó entre el ★2 y el ★3.** Aquellas cuentas le daban a Krust Goldon la técnica de cualquier Conjurador, que le quita daño a todo. El escudo de verdad se puede rodear y romper, y la pelea sale más corta. Del 30 al 35 un encuentro cuesta un 12 %. Si al jugar se nota flojo, lo primero que subiría es lo que aguanta el escudo (`knacks.shield.holds`).

**A nivel 13 sigue habiendo un pico:** uno de cada seis encuentros te quita más de tres cuartos de la vida, siempre una pareja. Dura dos niveles.

### Alguien experto, con netherita encantada

![Lo mismo con netherita encantada, y la experiencia por minuto](img/dificultad-experto.png)

Un encuentro le cuesta un 5 % como mucho. **Ninguna de las cuatro lo para**, y para hacerlo habría que poner enemigos con los que nadie más podría. Quien lo para es la puerta de los jefes, que está hecha aparte.

### La experiencia

Los sueltos dan el doble por cada nivel suyo, para que curarse más no frene a nadie. Hasta el nivel 53 se sube casi como antes, entre un 15 % menos y un 4 % más. Después se sube más deprisa: la mitad más al renacer y el doble a nivel 100, porque antes a esa altura los sueltos ya no enseñaban nada.

## Lo que cambia por dentro

| Qué | Antes | Ahora | Ajuste en `NenConfig` |
|---|---|---|---|
| Niveles que suben por cada uno tuyo, los que nacen con Nen | 0,2 | **0,4** | `foe_growth.loose` |
| Su vida y su golpe | ×1 y ×1 | **×1,1 y ×1,2** | `foe_growth.loose` |
| Lo que se les perdona de su propio Ten | Todo | **La mitad** | `foe_growth.loose` |
| Experiencia por cada nivel suyo | 0,5 | **1,0** | `foe_growth.loose` |
| Matones, Mafiosos y Guardias que dejan de salir | Ninguno | **25 %** con ★1, **50 %** con ★2, **75 %** desde ★3 | `spawn.street_fade` |
| Lo que suben los cinco | — | 0,4 el que despierta y 0,5 los demás | `foe_growth.own` |
| Lo propio de tres de ellos | — | | `knacks` |

| | Vida | Golpe | Nivel al salir | Peso | Cuántos |
|---|---|---|---|---|---|
| Yango Sergon | 30 | 5,5 | 10, sin Nen | 8 | 1-2 |
| Sargento Escarlata | 28 | 5 | 15 | 6 | 1 |
| Krust Goldon | 44 | 10 | 23 | 10 | 1 |
| Denkonito | 46 | 9 | 36 | 5 | 1 |
| Pirs Sitto | 36 | 8 | 36 | 5 | 1-2 |

- **Quién sale suelto** lo apunta `FoeGrowth.appeared` al aparecer. También cuentan los huevos y `/summon`, para poder probarlos.
- **Lo propio de cada uno** es una clase en `foe/`, que hereda de `Knack`: `Awakening`, `Bulwark` y `Pursuit`.
- **Los aspectos** salen de `art_templates/foes/generar.py`.
- **A nivel 100 los sueltos que nacen con Nen aguantan de 5 a 10 golpes**, como decidió el autor. A Denkonito le salen 11 en la CI, que pega sin contar tu Fuerza; en el juego son 9.

## Lo que falta por medir

Todo lo de arriba son cuentas de [`art_templates/balance/curva.py`](../art_templates/balance/curva.py), que lee los números del código. Se compararon con la CI antes de construir: los golpes que aguanta cada uno salieron iguales en las 51 medidas, lo que quita un golpe se desvió un 1,2 % de media, y lo que dura un campamento, un 22 %.

- **Una pelea suelta entera.** Hasta ahora no había ninguna medida. Las da la CI en las líneas `SUELTO`: lo que dura y lo que quita cada uno, en varios niveles.
- **Cuántos golpes suyos llegan de verdad.** Las cuentas dicen que cuatro de cada diez, y es el único número puesto a mano. Si fueran tres, la D tendría 34 niveles en su sitio; si fueran seis, 56.
- **Las líneas `ENEMIGO`, `ESCUDO`, `PERSIGUE`, `DESPIERTA` y `CALLE`**: que cada uno aguante, pegue y haga lo que dice este documento.
- **El Guardia Real está justo en diez golpes.** Si la CI mide once, hay que bajarle algo la vida.

Después, `curva.py calibrar` con el registro de la CI. Y jugarlo: **que los números cuadren no quiere decir que sea divertido.**

**Las cuentas suponen** el equipo de cada nivel, sin encantar (hierro, diamante desde el 23 y netherita desde el 62), dificultad Normal, y 45 segundos entre un encuentro y otro para la experiencia. De ahí sale el bajón del nivel 23, que es donde cambian el hierro por diamante.
