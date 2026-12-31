// Una carta de la Galería: negra, con el marco labrado y, en la cara (-z), una cabeza con cuernos y un ojo que brilla. Por detrás, un rombo.
'use strict';
const { Model } = require('./taller');
const m = new Model('devils_gallery', [128, 64]), slab = require('./losas')(m, [0, 16, 0], 'iron');
m.bone('root', null, [0, 0, 0]);
slab('card', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [12, 18, 1], null, { shade: -0.30 }]);
slab('frame', [0, 0, 0], [0, 0, 0], [[0, 9.4, 0], [13, 1, 2], null, { mat: 'aura' }], [[0, -9.4, 0], [13, 1, 2], null, { mat: 'aura' }], [[6.4, 0, 0], [1, 18, 2], null, { mat: 'aura' }], [[-6.4, 0, 0], [1, 18, 2], null, { mat: 'aura' }],
    ...[[-1, -1], [-1, 1], [1, -1], [1, 1]].map(([x, y]) => [[x * 5.2, y * 8.2, 0], [2, 2, 2], [0, 0, 45], { mat: 'core', glow: 1 }]));
slab('mark', [0, 0, -0.8], [0, 0, 0], ...[-1, 1].flatMap(x => [[[x * 2.2, 3.6, 0], [1, 4, 1], [0, 0, x * 32], { mat: 'core', glow: 1 }], [[x * 3.8, 6.2, 0], [1, 3, 1], [0, 0, -x * 14], { mat: 'core', glow: 1 }], [[x * 2.2, -1.6, 0], [1, 5, 1], [0, 0, x * -28], { mat: 'core', glow: 1 }]]),
    [[0, 0.8, 0], [5, 1, 1], null, { mat: 'core', glow: 1 }], [[0, -0.6, 0], [2, 3, 1], [0, 0, 45], { mat: 'core', glow: 1 }], [[0, -5.6, 0], [2, 2, 1], [0, 0, 45], { mat: 'core', glow: 1 }]);
slab('back', [0, 0, 0.8], [0, 0, 0], [[0, 0, 0], [5, 5, 1], [0, 0, 45], { mat: 'core', glow: 1 }], [[0, 0, 0.2], [3, 3, 1], [0, 0, 45], { shade: -0.3 }]);
m.pack([/./]);
m.save(process.argv[2]);
