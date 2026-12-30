// Una cadena: el eslabón y la punta, cada uno en su hueso. El código los repite por el camino con Pieces.chain, uno de cada dos girado un cuarto de vuelta. Van hacia -z.
// Para otra cadena se cambian los dos: el eslabón (redondo, en ocho, de púas) y, sobre todo, la punta, que es lo que la distingue.
'use strict';
const { Model } = require('../taller');
const m = new Model('cadena', [64, 32]), slab = require('../losas')(m, [0, 8, 0], 'aura');
m.bone('root', null, [0, 0, 0]);
const link = (name, z) => slab(name, [0, 0, z], [0, 0, 0], [[-2, 0, 0], [2, 2, 6]], [[2, 0, 0], [2, 2, 6]], [[0, 0, -4], [4, 2, 2]], [[0, 0, 4], [4, 2, 2]]);
link('link', 0);
slab('tip', [0, 0, -12], [0, 0, 0], [[0, 0, 3], [2, 2, 4]], [[0, 0, -1], [4, 4, 4], [0, 45, 0]], [[0, 0, -5], [2, 2, 6]]);
m.pack([/./]);
m.save(process.argv[2]);
