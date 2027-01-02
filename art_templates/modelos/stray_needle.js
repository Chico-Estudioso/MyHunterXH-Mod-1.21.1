// La Aguja (Mau del Manipulador): la de una brújula, media clara y media oscura, sobre una pulsera de hilo. Apunta a -z y gira sobre y. Mide un bloque de punta a punta.
'use strict';
const { Model } = require('./taller');
const m = new Model('stray_needle', [64, 64]), slab = require('./losas')(m, [0, 16, 0], 'aura');
m.bone('root', null, [0, 0, 0]);
const half = (z, opt) => [[5, 1.2], [4, 3.2], [3, 5.2], [2, 7.0], [1, 8.6]].map(([w, at]) => [[0, 0, z * at], [w, 1, 2], null, opt]);
slab('rim_north', [0, 1.5, 0], [0, 0, 0], ...half(-1, { mat: 'core', glow: 1 }));
slab('south', [0, 1.5, 0], [0, 0, 0], ...half(1, { mat: 'twine', along: 2, shade: -0.14, glow: 1 }));
slab('pin', [0, 1.5, 0], [0, 0, 0], [[0, 0.6, 0], [3, 2, 3], [0, 45, 0], { mat: 'twine', along: 1, shade: 0.16, glow: 1 }]);
slab('rim_pin', [0, 1.5, 0], [0, 0, 0], [[0, 1.7, 0], [1, 1, 1], null, { mat: 'core', glow: 1 }]);
// La pulsera: ocho tramos de hilo alrededor de la muñeca, que va a lo largo de z
slab('cuff', [0, -3, 0], [0, 0, 0], ...Array.from({ length: 8 }, (_, k) => { const a = k * Math.PI / 4; return [[Math.sin(a) * 3.3, Math.cos(a) * 3.3, 0], [3, 2, 3], [0, 0, -k * 45], { mat: 'twine', along: 0, glow: 1, shade: k % 2 * 0.06 }]; }));
m.pack([/./]);
m.save(process.argv[2]);
