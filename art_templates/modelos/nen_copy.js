// El libro abierto. Cada tapa y cada hoja giran por el lomo, que es el cero: la tapa sale hacia +x y mira a -z. La guarnición va aparte, de otro color.
'use strict';
const { Model } = require('./taller');
const m = new Model('nen_copy', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'cloth');
m.bone('root', null, [0, 0, 0]);
slab('cover', [0, 0, 0], [0, 0, 0], [[12, 0, 1], [24, 32, 2]], [[12, 0, 2.4], [18, 25, 1], null, { shade: -0.12 }]);
slab('trim', [0, 0, 0], [0, 0, 0], ...[[22, 14.5], [22, -14.5], [3, 14.5], [3, -14.5]].map(([x, y]) => [[x, y, 1], [5, 5, 4], null, { mat: 'iron' }]), [[12, 0, 3], [7, 7, 1], [0, 0, 45], { mat: 'iron' }], [[12, 0, 3.6], [4, 4, 1], [0, 0, 45], { mat: 'core' }], [[24, 0, 1], [2, 8, 4], null, { mat: 'iron', shade: 0.08 }]);
slab('spine', [0, 0, 0], [0, 0, 0], [[0, 0, 2], [5, 33, 3], null, { shade: -0.08 }], ...[-11, 0, 11].map(y => [[0, y, 3.4], [6, 3, 2], null, { mat: 'iron' }]));
slab('paper', [0, 0, 0], [0, 0, 0], [[11, 0, -1.5], [21, 28, 3], null, { mat: 'page' }]);
slab('leaf', [0, 0, 0], [0, 0, 0], [[10.5, 0, 0], [21, 28, 1], null, { mat: 'page' }]);
m.pack([/./]);
m.save(process.argv[2]);
