// La araña de hilo de la Telaraña: el cuerpo, con la cabeza hacia -z, y las ocho patas, cada una con el pivote en su cadera para que ande. Y el nudo con el que se pega un hilo.
'use strict';
const { Model } = require('./taller');
const m = new Model('aura_web', [64, 64]), slab = require('./losas')(m, [0, 8, 0], 'aura'), G = { mat: 'core', glow: 1 };
m.bone('root', null, [0, 0, 0]);
slab('cuerpo', [0, 0, 0], [0, 0, 0],
    [[0, 1.6, 5.4], [6, 6, 7], [-14, 0, 0], { shade: 0.12 }], [[0, 2.2, 5.8], [8, 4, 5], [-14, 0, 0], { shade: 0.04 }], [[0, 4.6, 5.4], [3, 1, 5], [-14, 0, 0], G], [[0, 1.0, 9.6], [2, 2, 2], [45, 0, 0], { shade: 0.3 }],
    [[0, 0.2, 0], [5, 4, 5], null, { shade: 0.16 }], [[0, 0.6, -3.4], [4, 3, 3], null, { shade: 0.24 }], [[-1.2, 1.2, -5.0], [1, 1, 1], null, G], [[1.2, 1.2, -5.0], [1, 1, 1], null, G], [[-0.8, -1.4, -4.8], [1, 3, 1], [18, 0, 0], { shade: 0.34 }], [[0.8, -1.4, -4.8], [1, 3, 1], [18, 0, 0], { shade: 0.34 }]);
// De delante atrás, a un lado y al otro: el muslo sube y la caña baja hasta el suelo.
[[-1, 1], [1, 5]].forEach(([x, first]) => [-52, -18, 16, 48].forEach((turn, k) => slab('pata_' + (first + k), [x * 2.6, 0.4, -1.6 + 1.3 * k], [0, x * turn, 0],
    [[x * 2.8, 2.2, 0], [7, 1, 1], [0, 0, x * 38], { shade: 0.20 }], [[x * 5.4, 4.4, 0], [2, 2, 2], [0, 0, 45], G], [[x * 7.2, 0.6, 0], [1, 9, 1], [0, 0, x * 22], { shade: 0.28 }])));
slab('nudo', [0, 14, 0], [0, 0, 0], [[0, 0, 0], [4, 4, 4], [45, 0, 45], { shade: 0.2 }], [[0, 0, 0], [8, 1, 2], [0, 30, 0], { shade: 0.3 }], [[0, 0, 0], [8, 1, 2], [0, -42, 0], { shade: 0.3 }], [[0, 0, 0], [2, 6, 2], null, G]);
m.pack([/./]);
m.save(process.argv[2]);
