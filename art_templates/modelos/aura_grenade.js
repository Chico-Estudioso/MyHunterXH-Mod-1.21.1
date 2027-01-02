// La Granada (Mau del Emisor): seis gajos en piña alrededor de un punto blanco. Cada gajo tiene el pivote en su base, para abrirse como un pétalo, y mira a -z.
'use strict';
const { Model } = require('./taller');
const m = new Model('aura_grenade', [64, 64]), slab = require('./losas')(m, [0, 16, 0], 'gleam');
m.bone('root', null, [0, 0, 0]);
const on = (shade = 0) => ({ glow: 1, shade }), white = { mat: 'core', glow: 1 };
slab('gajo', [0, -4, -1], [0, 0, 0], [[0, 1, -1.5], [3, 2, 3], null, on(-0.1)], [[0, 4, -2], [4, 4, 3], null, on()], [[0, 7, -1], [3, 2, 2], null, on(0.05)], [[0, 3.5, -4], [2, 3, 1], null, on(0.12)], [[0, 6, -3.2], [2, 1, 2], [-20, 0, 0], on(0.16)]);
slab('rim_seed', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [3, 7, 3], null, white], [[0, 4.5, 0], [1, 3, 1], null, white]);
m.pack([/./]);
m.save(process.argv[2]);
