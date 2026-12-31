// La Barrera: una placa en forma de escama, del tamaño de un bloque, y el remate de la fila de arriba.
'use strict';
const { Model } = require('./taller');
const m = new Model('nen_barrier', [128, 64]), slab = require('./losas')(m, [0, 0, 0], 'aura');
m.bone('root', null, [0, 0, 0]);
slab('plate', [0, 8, 0], [0, 0, 0], [[0, 2, 0], [16, 12, 3]], [[0, -5.2, 0], [12, 4, 3], null, { shade: -0.05 }], [[0, -8, 0], [6, 3, 3], null, { shade: -0.10 }], [[0, 1, -1.8], [10, 8, 1], null, { shade: 0.12 }], [[0, 1, -2.4], [3, 6, 1], [0, 0, 45], { mat: 'core', glow: 1 }], [[0, 7.6, -0.4], [16.4, 1.6, 4], null, { shade: 0.16 }]);
slab('crest', [24, 8, 0], [0, 0, 0], [[0, 0, 0], [10, 6, 3], null, { shade: 0.06 }], [[0, 4.4, 0], [6, 4, 3], null, { shade: 0.12 }], [[0, 7.4, 0], [2.4, 4, 2.4], [0, 45, 0], { mat: 'core', glow: 1 }]);
m.pack([/./]);
m.save(process.argv[2]);
