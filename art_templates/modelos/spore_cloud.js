// Las dos setas: una de sombrero ancho y otra picuda. El pie, el sombrero y los lunares van aparte: así el sombrero se aplasta y cada cosa lleva su color. Todo con el pivote abajo.
'use strict';
const { Model } = require('./taller');
const m = new Model('spore_cloud', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'gum');
m.bone('root', null, [0, 0, 0]);
slab('stem', [0, -16, 0], [0, 0, 0], [[0, 2, 0], [6, 4, 6], null, { mat: 'light', shade: -0.08 }], [[0, 7, 0], [4, 8, 4], null, { mat: 'light' }], [[0, 11, 0], [7, 1, 7], null, { mat: 'light', shade: 0.08 }], [[0, 14, 0], [4, 6, 4], null, { mat: 'light', shade: 0.04 }]);
slab('cap', [0, 0, 0], [0, 0, 0], [[0, 1, 0], [20, 3, 20], null, { shade: -0.10 }], [[0, 1, 0], [18, 3, 18], [0, 45, 0], { shade: -0.10 }], [[0, 4, 0], [16, 4, 16]], [[0, 4, 0], [15, 4, 15], [0, 45, 0]], [[0, 7.5, 0], [11, 3, 11], null, { shade: 0.06 }], [[0, 9.5, 0], [6, 2, 6], [0, 45, 0], { shade: 0.10 }]);
slab('gills', [0, 0, 0], [0, 0, 0], [[0, -0.8, 0], [16, 1, 16], null, { mat: 'fibre', along: 0 }]);
slab('spots', [0, 0, 0], [0, 0, 0], ...[[8, 4.5, 2, 4], [-8, 4.5, -3, 3], [1, 4.5, 8, 4], [-3, 4.5, -8, 5], [4, 8, 4, 3], [-4, 8.3, 3, 4], [1, 10.2, -1, 3], [6, 8, -4, 2], [-9, 2, 6, 3], [9, 2, -7, 3]].map(([x, y, z, k]) => [[x, y, z], [k, 2, k], null, { mat: 'core' }]));
slab('cone', [0, 0, 0], [0, 0, 0], [[0, 0.5, 0], [14, 2, 14], null, { shade: -0.12 }], [[0, 3, 0], [11, 4, 11]], [[0, 7, 0], [8, 5, 8], [0, 45, 0], { shade: 0.03 }], [[0, 11, 0], [5, 4, 5], null, { shade: 0.06 }], [[0, 14, 0], [2, 4, 2], [0, 45, 0], { shade: 0.12 }]);
m.pack([/./]);
m.save(process.argv[2]);
