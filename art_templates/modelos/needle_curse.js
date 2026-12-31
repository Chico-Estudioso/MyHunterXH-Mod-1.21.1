// La aguja de coser: larga, con la punta hacia -z, un ojo grande detrás y unas vueltas de hilo en el cuello.
'use strict';
const { Model } = require('./taller');
const m = new Model('needle_curse', [64, 64]), slab = require('./losas')(m, [0, 16, 0], 'iron');
m.bone('root', null, [0, 0, 0]);
slab('needle', [0, 0, 0], [0, 0, 0], [[0, 0, -5], [2, 2, 14]], [[0, 0, -15], [1, 1, 8]], [[-2, 0, 6], [1, 2, 9]], [[2, 0, 6], [1, 2, 9]], [[0, 0, 11], [4, 2, 2]], [[0, 0, 2], [4, 2, 2]]);
slab('wrap', [0, 0, -1], [0, 0, 0], [[0, 0, 0], [3, 3, 1], [0, 0, 20], { mat: 'core' }], [[0, 0, -2], [3, 3, 1], [0, 0, 50], { mat: 'core' }], [[0, 0, 2], [3, 3, 1], [0, 0, 75], { mat: 'core' }]);
m.pack([/./]);
m.save(process.argv[2]);
