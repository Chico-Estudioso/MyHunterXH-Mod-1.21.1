// Deme-chan: la aspiradora viva. Una boca con dientes y lengua que se lleva en la mano, su tubo de anillas y una tripa con patas que va detrás.
'use strict';
const { Model } = require('./taller');
const m = new Model('deme_chan', [128, 128]), slab = require('./losas')(m, [0, 0, 0], 'iron');
const tooth = (x, y, z, k) => [[x, y, z], [1.6, 2.6, 1.6], [0, 45, 0], { mat: 'bisque', shade: 0.16 * k }];
m.bone('root', null, [0, 0, 0]);
slab('neck', [0, 16, 0], [0, 0, 0], [[0, 0, 0], [6, 6, 5]], [[0, 0, -3], [8, 8, 2], null, { shade: 0.12 }], [[0, 4.4, 1], [2, 4, 7], [-12, 0, 0], { shade: -0.10 }]);
slab('jaw_up', [0, 17, -3], [0, 0, 0], [[0, 2.4, -6], [12, 5, 11]], [[0, 5.4, -4.4], [9, 3, 7], null, { shade: 0.10 }], [[0, 0.2, -6], [10, 1, 9], null, { mat: 'gum', shade: -0.24 }], [[3.6, 6.4, -8], [3.4, 3.4, 3], null, { mat: 'bisque', shade: 0.1 }], [[-3.6, 6.4, -8], [3.4, 3.4, 3], null, { mat: 'bisque', shade: 0.1 }],
    [[3.6, 6.2, -9.6], [1.4, 2, 0.6], null, { mat: 'core', glow: 1 }], [[-3.6, 6.2, -9.6], [1.4, 2, 0.6], null, { mat: 'core', glow: 1 }], ...[-4.6, -1.6, 1.6, 4.6].map(x => tooth(x, -1, -10.6, 1)), tooth(5.2, -1, -7.4, 1), tooth(-5.2, -1, -7.4, 1));
slab('jaw_low', [0, 14, -3], [0, 0, 0], [[0, -1.6, -5.6], [11, 4, 10], null, { shade: -0.10 }], [[0, 0.6, -5.6], [9, 1, 8], null, { mat: 'gum', shade: -0.24 }], ...[-3.2, 0, 3.2].map(x => tooth(x, 1.6, -9.6, 0.8)), tooth(4.6, 1.6, -6.4, 0.8), tooth(-4.6, 1.6, -6.4, 0.8));
slab('tongue_1', [0, 15, -5], [0, 0, 0], [[0, 0, -4], [5, 1.6, 8], null, { mat: 'gum' }]);
slab('tongue_2', [0, 15, -13], [0, 0, 0], [[0, 0, -3.4], [4.4, 1.4, 7], null, { mat: 'gum', shade: 0.08 }], [[0, 0, -7.4], [3, 1.2, 2], null, { mat: 'gum', shade: 0.12 }]);
slab('link', [24, 16, 0], [0, 0, 0], [[0, 0, 0], [5, 5, 2]], [[0, 0, 1.8], [3.6, 3.6, 2], null, { shade: -0.22 }]);
slab('belly', [0, 0, 24], [0, 0, 0], [[0, 0, 0], [12, 11, 14]], [[0, 0, 0], [14, 8, 11], null, { shade: 0.05 }], [[0, 0, 0], [9, 13, 10], null, { shade: 0.08 }], [[0, 0, -7.4], [6, 6, 2], null, { shade: -0.12 }], [[0, 7, 0], [3, 2, 8], null, { shade: -0.10 }], [[7.2, 0.6, 0], [1, 4, 6], null, { mat: 'core', glow: 1 }], [[-7.2, 0.6, 0], [1, 4, 6], null, { mat: 'core', glow: 1 }]);
slab('paw', [24, 0, 24], [0, 0, 0], [[0, 0, 0], [3, 3, 3], null, { shade: -0.10 }], [[0, -1.8, -0.8], [4, 2, 5]]);
slab('tail', [0, 4, 36], [0, 0, 0], [[0, 0, 3], [2, 2, 7], [18, 0, 0]], [[0, 2.4, 7.4], [4, 4, 4], [45, 0, 45], { mat: 'core', glow: 1 }]);
m.pack([/./]);
m.save(process.argv[2]);
