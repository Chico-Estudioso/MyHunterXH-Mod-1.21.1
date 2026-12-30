// Plantilla: cuatro patas con alas. De aquí salen el grifo y el dragón. Se copia, se cambian las medidas y se viste.
'use strict';
const { Model } = require('../taller');
const m = new Model('cuadrupedo_alas', [128, 128]);
const { at } = require('../cuerpo4')(m, {}); // ← medidas
require('../alas')(m, 'chest', at.wing);     // ← el dragón, con membrana: sus alas aparte, con los mismos huesos
m.mirror();
m.pack([/^(body|chest|hips)$/, /^(neck|neck_top|head|jaw|.*_ear)$/, /^tail/, /_right_/, /_left_/, /^(wing$|right_(wing|quill))/, /^left_(wing|quill)/]);
require('../cuatro_patas')(m, {});           // ← carácter: el ritmo del paso, cuánto mira, cómo lleva las alas
m.save(process.argv[2]);
