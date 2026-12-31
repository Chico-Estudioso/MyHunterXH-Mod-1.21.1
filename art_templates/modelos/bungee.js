// El chicle, para los dos Bungee. «cord» es un taco que el código estira y afina de punta a punta; «knob», el pegote redondo; «splat», el que se aplasta contra algo (contra -z), y «drip», una gota que cuelga.
'use strict';
const { Model } = require('./taller');
const m = new Model('bungee', [128, 64]), slab = require('./losas')(m, [0, 8, 0], 'gum');
m.bone('root', null, [0, 0, 0]);
slab('cord', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [6, 6, 8]]);
slab('knob', [0, 0, -14], [0, 0, 0], [[0, 0, 0], [8, 8, 8]], [[0, 0, 0], [10, 6, 6]], [[0, 0, 0], [6, 10, 6]], [[0, 0, 0], [6, 6, 10]]);
slab('splat', [30, 0, 0], [0, 0, 0], [[0, 0, 0], [12, 11, 3]], [[0, 0, 1.6], [7, 6, 3], null, { shade: 0.06 }],
    [[7, 3, -0.4], [8, 4, 2], [0, 0, 24]], [[-7.4, 1.6, -0.4], [9, 4, 2], [0, 0, -12]], [[5, -6, -0.4], [4, 8, 2], [0, 0, 30]], [[-4.6, -7, -0.4], [4, 9, 2], [0, 0, -22]], [[1, 7.6, -0.4], [4, 8, 2], [0, 0, -8]], [[-6, 7, -0.6], [3, 5, 1], [0, 0, 40]], [[10.4, 6.4, -0.6], [3, 3, 1]], [[-11, -4, -0.6], [3, 3, 1]]);
slab('drip', [30, 0, -14], [0, 0, 0], [[0, 0, 0], [2, 5, 2]], [[0, -3.4, 0], [3, 3, 3], null, { shade: 0.08 }]);
m.pack([/./]);
m.save(process.argv[2]);
