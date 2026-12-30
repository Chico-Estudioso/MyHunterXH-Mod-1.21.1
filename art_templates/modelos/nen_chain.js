// La Cadena de Nen: eslabones finos y, al final, un grillete abierto que se cierra. Van hacia -z.
'use strict';
const { Model } = require('./taller');
const m = new Model('nen_chain', [64, 64]), slab = require('./losas')(m, [0, 8, 0], 'iron');
m.bone('root', null, [0, 0, 0]);
slab('link', [0, 0, 0], [0, 0, 0], [[-1.5, 0, 0], [1, 1, 7]], [[1.5, 0, 0], [1, 1, 7]], [[0, 0, -3.5], [4, 1, 1]], [[0, 0, 3.5], [4, 1, 1]]);
slab('tip', [0, 0, -10], [0, 0, 0], [[0, 0, 4], [3, 3, 3]], [[-4, 0, 1], [6, 3, 2], [0, -35, 0]], [[4, 0, 1], [6, 3, 2], [0, 35, 0]], [[-6.4, 0, -4], [2, 3, 7], [0, 0, 0]], [[6.4, 0, -4], [2, 3, 7], [0, 0, 0]], [[-5, 0, -8], [4, 3, 2], [0, 40, 0]], [[5, 0, -8], [4, 3, 2], [0, -40, 0]]);
// La argolla del suelo de donde sale cada cadena, tumbada: el agujero mira hacia arriba.
slab('stake', [20, 0, 0], [0, 0, 0], [[0, 0.5, 0], [6, 2, 6], [0, 45, 0], { shade: -0.1 }], [[-3, 2.5, 0], [2, 4, 2]], [[3, 2.5, 0], [2, 4, 2]], [[0, 5, 0], [8, 2, 2], null, { shade: 0.08 }]);
m.pack([/./]);
m.save(process.argv[2]);
