// Plantilla: cuatro patas sin alas, bajo, largo y con zarpas. De aquí sale el cerbero (y el lobo hueco, el tigre blanco…).
'use strict';
const { Model } = require('../taller');
const m = new Model('cuadrupedo', [128, 128]);
require('../cuerpo4')(m, {
    legs: 0.78, long: 1.15, limb: 1.1, feet: 'paw', head: 1.1, neck: { long: 0.55, angles: [-66, -44, -14] },
    tail: { count: 6, len: 5, thick: [2, 2, 2, 2, 1, 1], turn: [22, 20, -6, -12, -14, -14], mat: 'fur' },
});
m.mirror();
m.pack([/^(body|chest|hips)$/, /^(neck|neck_top|head|jaw|.*_ear)$/, /^tail/, /_right_/, /_left_/]);
require('../cuatro_patas')(m, {
    size: 0.78, rear: 50, tailUp: -1, toe: 5, flick: 20,
    idle: { length: 3.2, breath: 1.6, look: 1.4, tail: 12 }, // un depredador respira más hondo y no deja de mirar
    walk: { length: 0.9, part: 0.6, stride: 12, lift: [2.6, 2.2], bob: 0.3, roll: 1, sway: 2.2, nod: 0.6, tail: 14 },
    run: { length: 0.5, stride: 19, lift: [5, 4.4], bend: 1.7, bob: 1.4, tail: 9 }, // se dobla más: corre con el lomo
});
m.save(process.argv[2]);
