// El Disparo de corte (Mau del Emisor): un perdigón con una hoja atravesada. Va hacia -z; la hoja está en el plano vertical, con el filo blanco por delante.
'use strict';
const { Model } = require('./taller');
const m = new Model('cut_shot', [64, 64]), slab = require('./losas')(m, [0, 16, 0], 'gleam');
m.bone('root', null, [0, 0, 0]);
const on = (shade = 0) => ({ glow: 1, shade }), white = { mat: 'core', glow: 1 };
slab('pellet', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [5, 5, 5], null, on()], [[0, 0, 0], [7, 3, 3], null, on(0.05)], [[0, 0, 0], [3, 3, 7], null, on(0.05)]);
slab('blade', [0, 0, 0], [0, 0, 0], [[0, 0, 0.5], [1, 9, 3], null, on(-0.05)], [[0, 6, 1], [1, 3, 2], null, on()], [[0, -6, 1], [1, 3, 2], null, on()], [[0, 9, 1.5], [1, 3, 1], null, on(0.08)], [[0, -9, 1.5], [1, 3, 1], null, on(0.08)]);
slab('rim_blade', [0, 0, 0], [0, 0, 0], [[0, 0, -1.5], [1, 9, 1], null, white], [[0, 6, -0.5], [1, 3, 1], null, white], [[0, -6, -0.5], [1, 3, 1], null, white], [[0, 9, 0.5], [1, 3, 1], null, white], [[0, -9, 0.5], [1, 3, 1], null, white]);
m.pack([/./]);
m.save(process.argv[2]);
