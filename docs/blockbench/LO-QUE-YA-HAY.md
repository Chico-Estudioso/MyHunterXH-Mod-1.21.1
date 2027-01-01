# Antes de programar o de modelar: mirar lo que ya hay

**Lo que se necesita ahora, listo para pegar: [`ENCARGOS.md`](ENCARGOS.md).**

**Orden del autor (2026-12-31).** Vale para los dos lados:

- **Vas a programar algo:** mira si ya está modelado. Si tiene animaciones, los ataques salen de ellas, con sus tiempos. No se inventa un ataque sin gesto teniendo uno hecho.
- **Vas a modelar algo:** mira si ya está programado. Si tiene ataques, los gestos se hacen para ellos, uno por cada aviso y con su duración. No se anima un ataque que el combate no hace.
- **Lo que no encaje,** se apunta aquí o se le pregunta al autor. Ni se borra ni se da por perdido.

## Dónde mirar

| Qué es | Lo que hace | Cómo se ve |
|---|---|---|
| Una Calamidad | Su método en `expedition/BreathEncounter` | `geo/entity/<id>.geo.json` y `animations/entity/<id>.animation.json`; cuándo pega cada gesto, en `entity/CalamityForm` |
| Un gigante | Su clase en `giant/` | Lo mismo, con su id; cuándo pega cada gesto, en `giant/GiantKind` |
| Un jefe | Los `move(...)` de su kit, en `boss/fight/` | Lo mismo, con `<id>_body`: `wind_<ataque>` avisa y `hit_<ataque>` pega. Entero, en [`JEFES.md`](JEFES.md#cómo-piden-sus-gestos) |
| Una alfa | Sus golpes, en `hunt/alpha/AlphaMove` | Lo mismo, con su id (`alpha_wolf`); su tamaño y su zancada, en `hunt/alpha/AlphaForm`. Qué gesto es cada golpe, en [`ALFAS.md`](ALFAS.md) |
| Una bestia y su forma híbrida | Su clase en `fusion/kit/` | Lo mismo, y `entity/BeastForm` |
| Un Hatsu | `art_templates/hatsus/ficha.py <id>`, que lo cuenta todo | Su clase en `client/hatsu/` |
| Un gesto de quien juega | `client/pose/CastPoses` y `hatsu/CastFocus` | `player_animations/` |
| Un objeto en la mano | Su clase en `items/` | `art_templates/objetos/objetos.py` |

**Mirar también los PR abiertos:** lo último de Blockbench suele estar en una rama `claude/blockbench-…` que todavía no ha llegado a `main`.

## Lo que está hecho y el juego no usa

Las dos sesiones no se avisan: lo único que comparten es este repositorio. Por eso lo dice un script, y no la memoria de nadie:

```
git fetch origin
python3 art_templates/modelos/sin_enganchar.py ramas
```

- **Saca los modelos y las skins que ningún código pide,** los de aquí y los que traen las ramas `claude/blockbench-…` que aún no han entrado.
- **Un modelo nuevo se engancha o se apunta** en `art_templates/modelos/esperan.json`, con a quién le toca y qué espera. Si no, falla la CI.
- **La sesión del código lo pasa al empezar cada bloque y cada vez que entra un PR de Blockbench**, y engancha lo que le toque. Al enganchar algo, se quita de la lista.

## Los gigantes

| | Lo que hace en su combate | Con qué gesto |
|---|---|---|
| **Kolumflower** | Raíces bajo los pies · radios de espinas · beber, que se contesta con Ren · se atraganta | `attack` · `cast` · `drink` · `phase2` |
| **PilarDeath** | Hilos por el suelo · anillos alternos · las cinco posturas · se le abre el pecho | `attack` · `cast` · `ask_*` · `phase2` |

Los dos duermen con `death`. Entero, en [`DISENO-GIGANTES.md`](../DISENO-GIGANTES.md).

## Las Calamidades

Las ocho **ya tienen su combate programado**, desde el tercer y el cuarto acto, y las ocho tienen cuerpo, con sus gestos enganchados a esos ataques (#347).

| Calamidad | Lo que hace en su combate | Cuerpo |
|---|---|---|
| **Brion** | Raíces bajo los pies · radios de púas · la sed, que hay que aguantar con una técnica | ✅ #347 |
| **Hellbell** | Anillos que salen del centro · un golpe bajo los pies · el tañido, ni aura ni pasos | ✅ #347 |
| **Tizne** | Tres martillazos seguidos · chorros de metal · la postura tiznada, que hay que cambiar | ✅ #347 |
| **Nana** | Juguetes que caen · el tiempo fuerte, sin moverse · una serie que hay que devolver | ✅ #347 |
| **Ai** | Todo es gas menos dos o tres huecos · golpes bajo los pies al final de cada vuelta | ✅ #347 |
| **Pap** | Tira de ti hacia el centro, que quema · golpes bajo los pies · un abrazo que hay que aguantar | ✅ #347 |
| **Caribdis** | Todo se ve al revés: golpes reflejados · la mirada, un abanico desde el centro · mirarla con el En, y esconderse con el Zetsu | ✅ #347 |
| **Zobae** | Un poco de todas, y cada vez pide otra técnica · te levanta cuando caes | ✅ #347 |

## Quienes te hacen renacer

**Tienen cuerpo, gestos y combate** ([`DISENO-GIGANTES.md`](../DISENO-GIGANTES.md)), y les falta la escena de la historia. Cuándo pega cada uno, dónde va la persona cogida y lo que ocupan, en [`RENACER.md`](RENACER.md).

| | Lo que ya sabe hacer |
|---|---|
| **Kolumflower** | Clavar los brazos · estamparlos hacia fuera · beber · cogerte, tragarte y quedarse agotada · una raíz suelta que sale debajo de ti (`kolumflower_root`), ya en su combate |
| **PilarDeath** | Clavar las manos · soltarse en redondo · pedirte una postura (Ten, Ren, Zetsu, Ken o Ryu), dos o tres seguidas · quedarse sin fuerzas si contestas bien |
