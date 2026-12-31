// Sangre que obedece: un tramo de chorro que se estira de punto a punto, una gota gorda, una espina curva y la punta de una lanza. Todo mira a -z.
'use strict';
const { Model } = require('./taller');
const m = new Model('control_sangre', [128, 64]), slab = require('./losas')(m, [0, 16, 0], 'gum');
m.bone('root', null, [0, 0, 0]);
const core = { mat: 'core', glow: 1 };
slab('cord', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [6, 6, 8], [0, 0, 45], { shade: 0.02 }], [[0, 0, 0], [6, 6, 8], null, { shade: 0.10 }]);
slab('drop', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [5, 5, 7], null, { shade: 0.10 }], [[0, 0, 0], [7, 5, 5], null, { shade: 0.04 }], [[0, 0, 0], [5, 7, 5], null, { shade: 0.16 }], [[0, 0, 5], [3, 3, 4], null, { shade: 0 }], [[-1.6, 2.2, -2.2], [2, 2, 2], null, core]);
// La espina: sale hacia arriba y se curva hacia atrás.
slab('thorn', [0, 0, 0], [0, 0, 0], [[0, 2, 0], [4, 5, 5], [10, 0, 0], { shade: 0 }], [[0, 6, 1.4], [3, 5, 4], [26, 0, 0], { shade: 0.12 }], [[0, 9.6, 4], [2, 5, 2], [48, 0, 0], { shade: 0.26 }]);
slab('point', [0, 0, 0], [0, 0, 0], [[0, 0, 7], [7, 7, 6], [0, 0, 45], { shade: 0 }], [[0, 0, 1], [6, 6, 8], [0, 0, 45], { shade: 0.10 }], [[0, 0, -6], [4, 4, 8], [0, 0, 45], { shade: 0.20 }], [[0, 0, -13], [2, 2, 8], [0, 0, 45], { shade: 0.32 }], [[0, 0, 2], [3, 3, 14], null, core],
    ...[0, 90, 180, 270].map(d => [[Math.sin(d * Math.PI / 180) * 6, Math.cos(d * Math.PI / 180) * 6, 7], [2, 5, 7], [d === 0 ? 24 : d === 180 ? -24 : 0, 0, -d], { shade: 0.16 }]));
m.pack([/./]);
m.save(process.argv[2]);
