// La aguja del hipnotizador: gruesa y estriada, con la punta hacia -z y un aro detrás en el que cuelga una bola.
'use strict';
const { Model } = require('./taller');
const m = new Model('hypnotic_needle', [64, 64]), slab = require('./losas')(m, [0, 16, 0], 'iron');
m.bone('root', null, [0, 0, 0]);
slab('needle', [0, 0, 0], [0, 0, 0], [[0, 0, -4], [3, 3, 14]], [[0, 0, -4], [2, 4, 12], [0, 0, 45]], [[0, 0, -14], [2, 2, 7]], [[0, 0, -20], [1, 1, 6]], [[0, 0, 4], [5, 5, 2]]);
slab('hoop', [0, 0, 11], [0, 0, 0], ...[0, 1, 2, 3, 4, 5, 6, 7].map(k => { const a = k * Math.PI / 4; return [[0, Math.sin(a) * 5.4, Math.cos(a) * 5.4], [2, 5, 2], [-k * 45, 0, 0], { shade: k % 2 ? 0.05 : -0.05 }]; }));
slab('orb', [0, 0, 11], [0, 0, 0], [[0, 0, 0], [4, 4, 4], [45, 0, 45], { mat: 'core' }]);
m.pack([/./]);
m.save(process.argv[2]);
