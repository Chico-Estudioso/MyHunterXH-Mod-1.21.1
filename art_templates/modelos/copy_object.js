// Un píxel de un objeto. El dibujo pone los que tenga el que se lleva en la mano, cada uno de su color.
'use strict';
const { Model } = require('./taller');
const m = new Model('copy_object', [16, 16]), slab = require('./losas')(m, [0, 16, 0], 'light');
m.bone('root', null, [0, 0, 0]);
slab('voxel', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [2, 2, 2]]);
m.pack([/./]);
m.save(process.argv[2]);
