#!/bin/bash
# Decide qué comprueba la CI, según lo que haya cambiado. Compilar y las pruebas del servidor van siempre; esto es lo demás.
#
#   git diff --name-only main... | .github/que-probar.sh          (docs/CI.md)
#
# Entra por la entrada una lista de archivos y salen tres líneas para GitHub: las partes de fotos, si se juega la isla y si se juega en red.
# QUE=todo|nada|main|<parte> se salta la lista. Ante la duda, todo: lo que no esté apuntado aquí lo prueba entero.
set -euo pipefail
cd "$(dirname "$0")/.."

# Las partes son las que diga ClientCheck en PARTS: una nueva entra sola.
todas=$(sed -n 's/.* PARTS = List\.of(\(.*\));.*/\1/p' src/main/java/com/myhunterxh/client/dev/ClientCheck.java | tr -d '" ' | tr ',' '\n' | sort -u)
if [ -z "$todas" ]; then echo "::error::No se encuentra la lista PARTS en ClientCheck" >&2; exit 1; fi
partes=(); mods=no; isla=false; red=false; motivo=()

hay() { grep -qx "$1" <<< "$todas"; }
mas() { for p in "$@"; do if hay "$p"; then partes+=("$p"); fi; done; }
todo() { mas $todas; mods=si; isla=true; red=true; }
apunta() { for m in "${motivo[@]-}"; do if [ "$m" = "$1" ]; then return; fi; done; motivo+=("$1"); }

# Mezclar pantallas, dibujo o reglas requiere también las pruebas de integración.
grupo=""
clasifica() {
  if [ -z "$grupo" ]; then
    grupo=$1
  elif [ "$grupo" != "$1" ] && [ "$grupo" != mixto ]; then
    grupo=mixto
    todo
    apunta "cambios mixtos"
  fi
}

mira() {
  local java=src/main/java/com/myhunterxh res=src/main/resources
  case "$1" in
    # Ni siquiera entra en el .jar.
    *.md | *.bbmodel | docs/* | art/* | art_templates/* | .claude/* | LICENSE* | .gitignore) ;;

    # Las pruebas del servidor ya van siempre. Las que se llaman Check se juegan en la isla.
    $java/gametest/*Tests.java) ;;
    $java/gametest/*) isla=true; apunta "pruebas de la isla" ;;
    $java/client/dev/SiteCheck.java) mas edificios; apunta "fotos de edificios" ;;
    $java/client/dev/ConnectedCheck.java) red=true; apunta "prueba en red" ;;
    $java/client/dev/IconWall.java) clasifica pantallas; mas pantallas; apunta "pantallas" ;;

    # Pantallas, textos y dibujos planos.
    $java/client/screen/* | $java/client/ui/* | $java/client/speech/*) clasifica pantallas; mas pantallas; apunta "pantallas" ;;
    $res/assets/myhunterxh/lang/* | $res/assets/myhunterxh/models/item/*) clasifica pantallas; mas pantallas; apunta "textos e iconos" ;;
    $res/assets/myhunterxh/textures/item/* | $res/assets/myhunterxh/textures/gui/* | $res/assets/myhunterxh/textures/mob_effect/*) clasifica pantallas; mas pantallas; apunta "textos e iconos" ;;
    $res/assets/myhunterxh/textures/block/* | $res/assets/myhunterxh/models/block/* | $res/assets/myhunterxh/blockstates/*) mas pantallas edificios; apunta "bloques" ;;

    $res/assets/myhunterxh/sounds/* | $res/assets/myhunterxh/sounds.json) ;; # los mira SoundTests

    # Lo que se dibuja en el mundo: todas las fotos menos los edificios, y también con los mods más usados.
    $java/client/dev/* | $java/client/aura/* | $java/client/clash/* | $java/client/entity/* | $java/client/fusion/* | $java/client/happening/* | $java/client/hatsu/* | \
    $java/client/hud/* | $java/client/hunt/* | $java/client/particle/* | $java/client/pose/* | $java/client/race/* | $java/client/render/* | $java/client/robe/* | \
    $res/assets/myhunterxh/*) clasifica dibujo; mas $(grep -vx edificios <<< "$todas"); mods=si; apunta "dibujo" ;;

    # Recetas y listas: las pruebas del servidor las leen, y el .jar instalado también.
    $res/data/*/recipe/* | $res/data/*/loot_table/* | $res/data/*/advancement/* | $res/data/*/tags/item/*) red=true; apunta "recetas" ;;

    # El formato de los mensajes y de las partidas afecta a servidor y clientes.
    $java/network/* | $java/nen/capability/* | $java/nen/innate/Rebirth.java | $java/common/registry/*) todo; apunta "red, guardado o registros" ;;

    # Lo que choca con otros mods: lo que se mete en Minecraft, y con qué se compila.
    $java/mixin/* | $java/compat/* | $java/client/* | src/main/resources/*.mixins.json | $res/META-INF/* | *.gradle | gradle* | .github/*) todo; apunta "$1" ;;

    # Las reglas del juego: todo, menos repetir las fotos con otros mods.
    $java/*) clasifica reglas; mas $todas; isla=true; red=true; apunta "reglas del juego" ;;
    *) todo; apunta "$1" ;;
  esac
}

case "${QUE:-}" in
  todo) todo; apunta "pedido a mano" ;;
  nada) apunta "borrador: solo compilar y las pruebas del servidor" ;;
  main) mas cierre; apunta "ya se probó en el PR: que compile, que arranque y que el juego se abra" ;;
  isla) isla=true; apunta "pedido a mano" ;;
  red) red=true; apunta "pedido a mano" ;;
  "")
    while IFS= read -r f || [ -n "$f" ]; do
      f=${f%$'\r'} # También se puede enviar la lista desde Windows.
      if [ -n "$f" ]; then mira "$f"; fi
    done ;;
  *) hay "$QUE" || { echo "::error::No hay ninguna parte que se llame «$QUE»" >&2; exit 1; }; mas "$QUE"; apunta "pedido a mano" ;;
esac

lista=$(printf '%s\n' "${partes[@]-}" | sed '/^$/d' | sort -u)
json=""
for p in $lista; do json+="{\"parte\":\"$p\",\"mods\":\"\"},"; done
if [ $mods = si ]; then for p in $lista; do case $p in edificios | cierre) ;; *) json+="{\"parte\":\"$p\",\"mods\":\"con mods\"}," ;; esac; done; fi
echo "partes=[${json%,}]"
echo "isla=$isla"
echo "red=$red"
echo "Se prueba por: $(printf '%s, ' "${motivo[@]-nada que se juegue}" | sed 's/, $//')" >&2
