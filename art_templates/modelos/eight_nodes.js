// Un nodo de los Ocho: la rueda de ocho dientes, una hoja del iris que lo cierra, el núcleo y la cuña que le sale por cada lado al abrirse. Mira a -z y el centro está en (0, 0, 0).
// El mismo sirve sobre el cuerpo, donde mide un palmo, y en la columna, donde mide tres bloques.
'use strict';
const { Model } = require('./taller');
const m = new Model('eight_nodes', [64, 64]), slab = require('./losas')(m, [0, 0, 0], 'gold'), G = { mat: 'core', glow: 1 };
m.bone('root', null, [0, 0, 0]);
const around = (n, r, off = 0) => Array.from({ length: n }, (_, k) => { const a = (k + off) * 360 / n, q = a * Math.PI / 180; return [Math.cos(q) * r, Math.sin(q) * r, a + 90]; });
slab('rueda', [0, 0, 0], [0, 0, 0], ...around(8, 6.2).map(([x, y, a], k) => [[x, y, 0], [6, 2, 2], [0, 0, a], { shade: k % 2 ? 0.06 : -0.04 }]), ...around(8, 8.4, 0.5).map(([x, y, a], k) => [[x, y, 0], [k % 2 ? 1 : 2, k % 2 ? 2 : 4, 1], [0, 0, a], { shade: 0.14 }]),
    ...around(8, 5.0).map(([x, y, a]) => [[x, y, -0.4], [4, 1, 1], [0, 0, a], G]));
// La hoja crece hacia +x desde el aro: seis, giradas, tapan el hueco; al abrirse se echan a un lado.
slab('hoja', [0, 0, 0], [0, 0, 0], [[-2.4, 0.2, 0], [5, 3, 1], [0, 0, 14], { shade: -0.10 }], [[-4.2, -0.6, 0], [3, 2, 1], [0, 0, 32], { shade: 0.0 }]);
slab('nucleo', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [5, 5, 2], null, G], [[0, 0, 0], [5, 5, 2], [0, 0, 45], G], [[0, 0, -1], [3, 3, 2], [0, 0, 22], G]);
m.pack([/./]);
m.save(process.argv[2]);
