// La lanza: larga, con una punta en cada extremo, dos cuchillas a los lados de la de delante y una espina que la recorre en espiral. Delante es -z.
'use strict';
const { Model } = require('./taller');
const m = new Model('blood_lance', [256, 128]), slab = require('./losas')(m, [0, 16, 0], 'aura');
m.bone('root', null, [0, 0, 0]);
slab('shaft', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [2, 2, 36], [0, 0, 45], { shade: -0.10 }], [[0, 0, 0], [1, 1, 38], null, { mat: 'core', glow: 1 }]);
slab('tip', [0, 0, -18], [0, 0, 0], [[0, 0, 1], [5, 5, 4], [0, 0, 45], { shade: -0.04 }], [[0, 0, -4], [6, 2, 8], null, { shade: 0.06 }], [[0, 0, -4], [2, 6, 8], null, { shade: 0.06 }], [[0, 0, -11], [4, 1, 8], null, { shade: 0.18 }], [[0, 0, -11], [1, 4, 8], null, { shade: 0.18 }], [[0, 0, -17], [2, 1, 6], null, { shade: 0.3 }],
    [[0, 0, -8], [1, 1, 18], [0, 0, 45], { mat: 'core', glow: 1 }], ...[-1, 1].flatMap(x => [[[x * 5, 0, 1.6], [6, 1, 3], [0, -x * 34, 0], { shade: 0.04 }], [[x * 8.4, 0, 5.4], [2, 1, 6], [0, x * 12, 0], { shade: 0.24 }]]));
slab('butt', [0, 0, 18], [0, 0, 0], [[0, 0, 0], [4, 4, 3], [0, 0, 45], { shade: -0.04 }], [[0, 0, 4], [3, 1, 6], null, { shade: 0.1 }], [[0, 0, 4], [1, 3, 6], null, { shade: 0.1 }], [[0, 0, 9], [1, 1, 5], null, { shade: 0.3 }]);
for (let i = 0; i < 9; i++) { const a = i * 0.9; slab('barb_' + i, [Math.sin(a) * 2, Math.cos(a) * 2, -14 + i * 3.6], [0, 0, -a * 180 / Math.PI], [[0, 0, 0], [3, 1, 4], [18, 0, 0], { shade: 0.0 }], [[0, 1.4, 1.6], [1, 2, 3], [40, 0, 0], { shade: 0.22 }]); }
m.pack([/./]);
m.save(process.argv[2]);
