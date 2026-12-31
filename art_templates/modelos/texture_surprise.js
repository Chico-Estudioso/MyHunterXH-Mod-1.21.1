// Un cuadro del pañuelo y otro del borde. El dibujo pone muchos y los mueve: así cae como una tela.
'use strict';
const { Model } = require('./taller');
const m = new Model('texture_surprise', [32, 32]), slab = require('./losas')(m, [0, 16, 0], 'cloth');
m.bone('root', null, [0, 0, 0]);
slab('tile', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [4, 1, 4]]);
slab('hem', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [4, 2, 4], null, { mat: 'light' }]);
m.pack([/./]);
m.save(process.argv[2]);
