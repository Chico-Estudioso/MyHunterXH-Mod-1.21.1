// El guión de luz de las Maus del Emisor: lo que comparten. Va hacia -z y mide nueve píxeles. Rojo entero, y en medio de cada cara, el punto blanco. Y la astilla, para cuando se rompe.
'use strict';
const { Model } = require('./taller');
const m = new Model('dash', [64, 64]), slab = require('./losas')(m, [0, 16, 0], 'gleam');
m.bone('root', null, [0, 0, 0]);
const on = (shade = 0) => ({ glow: 1, shade }), white = { mat: 'core', glow: 1 };
slab('dash', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [3, 3, 7], null, on()], [[0, 0, -4], [2, 2, 1], null, on(0.1)], [[0, 0, 4], [2, 2, 1], null, on(-0.06)]);
slab('rim_dash', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [1, 4, 2], null, white], [[0, 0, 0], [4, 1, 2], null, white]);
slab('bit', [16, 0, 0], [0, 0, 0], [[0, 0, 0], [2, 2, 3], null, on(0.06)]);
m.pack([/./]);
m.save(process.argv[2]);
