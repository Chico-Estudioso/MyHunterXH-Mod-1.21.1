// La forma de la raza humana: un cuervo seco y curioso. 0,9 bloques de largo y 1,6 de ala a ala. El pájaro está en cuervo.js y cómo se mueve, en cuervo_mueve.js: valen para la
// Bandada también. Hecho al doble: el juego lo dibuja a la mitad.
'use strict';
const { Model } = require('./taller'), crow = require('./cuervo');
const m = new Model('form_crow', [128, 64]); m.detail = 1;
m.paint = crow.PAINT;
crow(m);
m.mirror();
crow.colours(m);
require('./cuervo_mueve')(m);
const used = m.pack([/torso/, /wing/, /./]);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
