// La Baliza (Mau del Emisor): un farol de tres patas. Hacia arriba es hacia fuera de la pared, que está seis píxeles por debajo del centro. La pata mira a -z y se pone tres veces; la pantalla gira dentro de la jaula.
'use strict';
const { Model } = require('./taller');
const m = new Model('beacon', [64, 64]), slab = require('./losas')(m, [0, 16, 0], 'gleam');
m.bone('root', null, [0, 0, 0]);
const on = (shade = 0) => ({ glow: 1, shade }), white = { mat: 'core', glow: 1 };
slab('leg', [0, -1, 0], [0, 0, 0], [[0, 1.2, -4.8], [1, 2, 6], [-24, 0, 0], on()], [[0, -0.8, -8.2], [1, 7, 2], [14, 0, 0], on(-0.05)], [[0, -4.5, -9.4], [3, 1, 4], null, on(0.08)]);
slab('cage', [0, 0, 0], [0, 0, 0], [[0, -1.5, 0], [5, 1, 5], null, on(-0.06)], [[0, -0.5, 0], [7, 1, 7], null, on()], [[0, 7.5, 0], [8, 1, 8], null, on()], [[0, 8.5, 0], [6, 1, 6], null, on(0.06)], [[0, 9.5, 0], [3, 1, 3], null, on(0.1)], [[0, 10.5, 0], [1, 1, 1], null, on(0.16)], ...[[-3, -3], [3, -3], [-3, 3], [3, 3]].map(([x, z]) => [[x, 3.5, z], [1, 7, 1], null, on()]));
slab('rim_core', [0, 3.5, 0], [0, 0, 0], [[0, 0, 0], [3, 5, 3], null, white], [[0, 0, 0], [2, 7, 2], null, white]);
slab('shade', [0, 3.5, 0], [0, 0, 0], [[0, 0, -2.2], [2, 7, 1], null, on(-0.1)], [[0, 0, 2.2], [2, 7, 1], null, on(-0.1)]);
m.pack([/./]);
m.save(process.argv[2]);
