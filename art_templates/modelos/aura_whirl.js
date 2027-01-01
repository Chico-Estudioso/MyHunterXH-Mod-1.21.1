// El Torbellino: un tramo de sus aspas de viento, ancho y curvo; otro más fino, para el pie y la corona; y la peonza pequeña que le da vueltas encima de la cabeza cuando se marea.
// El aspa corre hacia -z y su panza mira a +x, que es fuera.
'use strict';
const { Model } = require('./taller');
const m = new Model('aura_whirl', [64, 64]), slab = require('./losas')(m, [0, 0, 0], 'aura'), G = { mat: 'core', glow: 1 };
m.bone('root', null, [0, 0, 0]);
slab('aspa', [0, 0, 0], [0, 0, 0], [[0.3, 0, -1], [1, 7, 7], null, { shade: 0.02 }], [[-0.4, 0.3, 5], [1, 6, 6], [0, 12, 0], { shade: -0.10 }], [[-2.0, 0.6, 9.6], [1, 4, 5], [0, 22, 0], { shade: -0.20 }], [[-0.1, -0.4, -6.4], [1, 5, 5], [0, -9, 0], { shade: 0.12 }], [[-0.9, -0.8, -10], [1, 2, 4], [0, -16, 0], { shade: 0.24 }], [[0.7, 3.2, -1], [1, 1, 9], null, G]);
slab('aspa_fina', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [1, 4, 7], null, { shade: 0.06 }], [[-0.6, 0.2, 5], [1, 3, 5], [0, 14, 0], { shade: -0.08 }], [[-0.3, -0.2, -5], [1, 2, 5], [0, -10, 0], { shade: 0.20 }]);
const ring = (r, y, h, w, n = 8, o = {}) => Array.from({ length: n }, (_, k) => { const a = k * 360 / n, q = a * Math.PI / 180; return [[Math.cos(q) * r, y, Math.sin(q) * r], [2, h, w], [0, -a, 0], { shade: k % 2 ? 0.10 : -0.06, ...o }]; });
slab('peonza', [0, 0, 0], [0, 0, 0], [[0, 1.0, 0], [1, 2, 1], null, { shade: 0.2 }], [[0, 2.8, 0], [3, 2, 3], null, { shade: -0.08 }], [[0, 2.8, 0], [3, 2, 3], [0, 45, 0], { shade: -0.02 }], [[0, 4.6, 0], [6, 2, 6], null, { shade: 0.02 }], [[0, 4.6, 0], [6, 2, 6], [0, 45, 0], { shade: 0.06 }], ...ring(4.0, 6.2, 2, 4), ...ring(4.6, 6.2, 1, 4, 8, G), [[0, 6.9, 0], [7, 1, 7], [0, 22, 0], { shade: 0.08 }], [[0, 8.4, 0], [2, 3, 2], null, { shade: 0.16 }], [[0, 10.2, 0], [3, 1, 3], [0, 45, 0], { shade: 0.22 }]);
m.pack([/./]);
m.save(process.argv[2]);
