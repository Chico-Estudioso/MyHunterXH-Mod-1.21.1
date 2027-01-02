// Los Espejismos: ocho trozos de espejo roto, ninguno igual, y un corazón partido en dos.
'use strict';
const { Model } = require('./taller');
const m = new Model('mirages', [128, 128]), slab = require('./losas')(m, [0, 0, 0], 'mirror');
m.bone('root', null, [0, 0, 0]);
// Cada trozo es una lámina de 1 de grueso, de cara a -z, hecha a escalones para que tenga punta.
const shard = (name, at, steps) => slab(name, at, [0, 0, 0], ...steps.map(([x, y, w, h], i) => [[x, y, i % 2 * 0.05], [w, h, 1], null, { shade: 0.02 * i }]));
shard('trozo_0', [-30, 20, 0], [[0, -3, 10, 6], [1, 2, 7, 4], [2, 5.5, 4, 3], [2.5, 8, 2, 2], [-2, -7, 5, 2]]);
shard('trozo_1', [-14, 20, 0], [[0, 0, 6, 9], [0, 6, 4, 3], [-0.5, 8.5, 2, 2], [1, -6, 4, 3], [1.5, -8.5, 2, 2]]);
shard('trozo_2', [2, 20, 0], [[0, 0, 11, 4], [-1, 3, 8, 2], [-2, 5, 4, 2], [2, -3, 6, 2], [4, -5, 2, 2]]);
shard('trozo_3', [18, 20, 0], [[0, -1, 8, 8], [2, 4, 4, 2], [-5, -2, 2, 5], [5, -3, 2, 4]]);
shard('trozo_4', [-30, 44, 0], [[0, 0, 5, 14], [0.5, 8, 3, 3], [-0.5, -8, 3, 3], [3, 1, 2, 7]]);
shard('trozo_5', [-14, 44, 0], [[0, 0, 7, 5], [-1.5, 3.5, 4, 2], [2, -3.5, 3, 2], [-4.5, -0.5, 2, 3]]);
shard('trozo_6', [2, 44, 0], [[0, -2, 12, 5], [1, 2, 8, 3], [2, 4.5, 5, 2], [3, 6.5, 2, 2], [-4, -5.5, 4, 2]]);
shard('trozo_7', [18, 44, 0], [[0, 0, 4, 8], [0, 5, 2, 3], [1, -5, 2, 3]]);
// El corazón: cada mitad con el borde de dentro en zigzag.
const heart = { mat: 'gum', glow: 1 };
slab('mitad_0', [-8, 0, 0], [0, 0, 0], [[-1.5, 0, 0], [3, 7, 5], null, { ...heart, shade: 0.03 }], [[-5, 2, 0], [6, 7, 5], null, { ...heart, shade: 0.06 }], [[-4, 5.4, 0], [4, 2, 4], null, { ...heart, shade: 0.16 }], [[-2, -2, 0], [3, 4, 4], null, { ...heart, shade: -0.04 }], [[-3.6, -3.4, 0], [3, 3, 4], null, { ...heart, shade: -0.08 }], [[-1, -5, 0], [2, 4, 3], null, { ...heart, shade: -0.12 }], [[-1.6, 2, 0], [2, 4, 4], null, { ...heart, shade: 0.00 }], [[-6, 4, -2.6], [2, 2, 1], null, { mat: 'core', glow: 1 }]);
slab('mitad_1', [8, 0, 0], [0, 0, 0], [[1.5, 0, 0], [3, 7, 5], null, { ...heart, shade: -0.02 }], [[5, 2, 0], [6, 7, 5], null, { ...heart, shade: 0.02 }], [[4.4, 5.4, 0], [4, 2, 4], null, { ...heart, shade: 0.12 }], [[2, 0, 0], [3, 4, 4], null, { ...heart, shade: -0.06 }], [[3.2, -3.0, 0], [3, 3, 4], null, { ...heart, shade: -0.12 }], [[1.4, -4.4, 0], [1, 3, 3], null, { ...heart, shade: -0.16 }]);
m.pack([/./]);
m.save(process.argv[2]);
