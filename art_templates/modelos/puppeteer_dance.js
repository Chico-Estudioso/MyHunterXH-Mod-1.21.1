// La mano del titiritero, con guante. La palma mira hacia abajo y los dedos salen hacia -z; cada falange gira por su base, y con las mismas piezas se hacen las dos manos.
'use strict';
const { Model } = require('./taller');
const m = new Model('puppeteer_dance', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'light');
m.bone('root', null, [0, 0, 0]);
slab('palm', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [16, 5, 14]], [[0, 0.5, -6], [17, 5, 4], null, { shade: 0.04 }], [[0, -0.5, 5], [13, 6, 6], null, { shade: -0.05 }], ...[-4.5, 0, 4.5].map(x => [[x, 2.6, -1], [1, 1, 9], null, { shade: -0.22 }]));
slab('cuff', [0, 0, 9], [0, 0, 0], [[0, 0, 0], [15, 8, 3], null, { mat: 'cloth', shade: 0.10 }], [[0, 0, 3], [17, 10, 3], null, { mat: 'cloth', shade: 0.02 }], [[0, -5.2, 1], [3, 1, 3], null, { mat: 'core' }]);
for (let k = 0; k < 4; k++) slab('rag_' + (k + 1), [(k - 1.5) * 4.4, k % 2 ? 2 : -2, 13], [0, 0, 0], [[0, 0, 4], [4, 1, 9], null, { mat: 'cloth', shade: 0.10 }], [[0, 0, 11], [3, 1, 6], null, { mat: 'cloth', shade: 0.05 }], [[0, 0, 15.5], [2, 1, 4], null, { mat: 'cloth' }]);
[[8, 4], [7, 4], [6, 3]].forEach(([l, w], k) => slab('finger_' + (k + 1), [0, 0, 0], [0, 0, 0], [[0, 0, -l / 2], [w, w, l]], [[0, 0, 0], [w + 1, w + 1, 2], null, { shade: -0.08 }], ...(k === 2 ? [[[0, 0, -l], [2, 2, 2], null, { mat: 'core' }]] : [])));
m.pack([/./]);
m.save(process.argv[2]);
