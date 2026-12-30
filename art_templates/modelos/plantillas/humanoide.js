// Plantilla: personaje o jefe, con los huesos de nen_npc y todas sus animaciones, más phase2 y death.
'use strict';
const { Model } = require('../taller');
const h = require('../humano');
const m = new Model('humanoide', [64, 64]);
h.bones(m);
h.body(m); // ← la ropa, el pelo y lo que cuelgue, encima
m.pack([/^head$/, /^body$/, /_arm$/, /_leg$/]);
h.animate(m);
m.save(process.argv[2]);
