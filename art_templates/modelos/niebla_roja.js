// Los jirones de la Niebla roja: tiras de tela rota que el dibujo cose una detrás de otra por un camino, y acaban en punta. Cuelgan hacia -y, y la cara ancha mira a -z.
// «hebra» es el hilo que se suelta de un borde y «ojo», una rendija: dentro de la niebla sigue habiendo alguien.
'use strict';
const { Model } = require('./taller');
const m = new Model('niebla_roja', [64, 64]), slab = require('./losas')(m, [0, 16, 0], 'cloth');
m.bone('root', null, [0, 0, 0]);
// Cada tramo, con un borde comido y un hilo que se le escapa: así, cosidos, no se ve la junta.
[[6, 0, -0.04], [5, 1, 0.05], [7, -1, 0.0]].forEach(([w, x, shade], i) => slab('tira_' + (i + 1), [0, 0, 0], [0, 0, 0],
    [[x * 0.5, 0, 0], [w, 6, 1], null, { shade }], [[x * 0.5 + w / 2, -1, 0], [1, 4, 1], [0, 0, 8], { shade: shade - 0.12 }], [[x * 0.5 - w / 2, 1, 0], [1, 3, 1], [0, 0, -10], { shade: shade + 0.08 }]));
[[6, 9, 0], [5, 8, 0.06]].forEach(([w, h, shade], i) => slab('punta_' + (i + 1), [0, 0, 0], [0, 0, 0],
    [[0, 0, 0], [w, h, 1], null, { shade, torn: 'down', whole: 1 }], [[w * 0.28, -h * 0.55, 0], [1, 5, 1], [0, 0, 7], { shade: shade + 0.10 }], [[-w * 0.30, -h * 0.45, 0], [1, 4, 1], [0, 0, -9], { shade }]));
slab('hebra', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [1, 8, 1], null, { shade: 0.14 }]);
slab('ojo', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [3, 1, 1], [0, 0, 14], { mat: 'core', glow: 1 }], [[1.9, 0.6, 0], [2, 1, 1], [0, 0, 30], { mat: 'core', glow: 1 }]);
m.pack([/./]);
m.save(process.argv[2]);
