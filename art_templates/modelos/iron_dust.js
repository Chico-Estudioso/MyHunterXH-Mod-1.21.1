// El Polvo de hierro: limaduras apretadas que se erizan como alrededor de un imán. Un taco, para los brazos; la palma y los dos tramos de dedo; la placa del escudo; la púa del suelo, y un grano suelto.
'use strict';
const { Model } = require('./taller');
const m = new Model('iron_dust', [128, 128]), slab = require('./losas')(m, [0, 24, 0], 'iron');
m.bone('root', null, [0, 0, 0]);
// Las limaduras: astillas que salen de un punto hacia fuera y se inclinan hacia delante, siempre las mismas.
const fuzz = (many, [w, h, d], long, seed, lean = 26) => Array.from({ length: many }, (_, k) => {
    const a = k * 2.39996 + seed, y = 1 - 2 * (k + 0.5) / many, r = Math.sqrt(1 - y * y), dx = Math.cos(a) * r, dz = Math.sin(a) * r, l = long[k % long.length];
    const yaw = Math.atan2(dx, dz) * 180 / Math.PI, pitch = -Math.asin(y) * 180 / Math.PI;
    return [[dx * (w / 2 + l * 0.3), y * (h / 2 + l * 0.3), dz * (d / 2 + l * 0.3)], [1, 1, l], [pitch, yaw, 0], { shade: 0.10 + 0.07 * (k % 4) }];
});
slab('taco', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [6, 6, 8], [0, 0, 20], { shade: -0.04 }], [[0, 0, 1], [7, 7, 5], [0, 0, 62], { shade: 0.06 }], ...fuzz(16, [6, 6, 8], [4, 6, 5], 0.4));
slab('palma', [-26, 0, 0], [0, 0, 0], [[0, 0, 0], [12, 11, 4], null, { shade: 0.02 }], [[0, -4.4, 0.8], [9, 4, 5], null, { shade: -0.06 }], [[0, 5.0, 0.4], [12, 3, 5], null, { shade: 0.14 }], [[0, 0, -2.4], [7, 6, 1], null, { shade: -0.16 }], ...fuzz(14, [11, 10, 4], [4, 5, 7], 1.1));
// Los dedos salen hacia -z desde el nudillo.
slab('dedo', [26, 6, 0], [0, 0, 0], [[0, 0, -4.4], [4, 4, 9], null, { shade: 0.04 }], [[0, 0.4, 0], [5, 5, 4], null, { shade: 0.16 }], ...[-1, 1].flatMap(x => [[[x * 2.6, 1.0, -2.6], [1, 1, 5], [18, x * 24, 0], { shade: 0.26 }], [[x * 2.4, -1.0, -6.2], [1, 1, 5], [-14, x * 20, 0], { shade: 0.2 }]]), [[0, 2.8, -4.4], [1, 1, 6], [22, 0, 0], { shade: 0.3 }]);
slab('garra', [26, -8, 0], [0, 0, 0], [[0, 0.2, 0], [4, 4, 4], null, { shade: 0.16 }], [[0, 0, -4.0], [3, 3, 6], null, { shade: 0.10 }], [[0, -0.5, -8.6], [2, 2, 5], [-10, 0, 0], { shade: 0.2 }], [[0, -1.5, -12.0], [1, 1, 5], [-20, 0, 0], { shade: 0.34 }]);
slab('placa', [0, 22, 0], [0, 0, 0], [[0, 0, 0], [9, 16, 2], null, { shade: 0.02 }], [[0, 0, 0.1], [13, 9, 2], null, { shade: -0.04 }], [[0, 0, -1.2], [3, 14, 1], null, { shade: 0.18 }], [[0, 0, -1.3], [10, 3, 1], null, { shade: 0.22 }], [[0, 0, -2.2], [3, 3, 2], [0, 0, 45], { mat: 'core', glow: 1 }],
    ...[[-4.6, 7.4, 40], [4.6, 7.4, -40], [-4.6, -7.4, 140], [4.6, -7.4, -140], [-6.8, 0, 90], [6.8, 0, -90], [0, 9, 0], [0, -9, 180]].map(([x, y, a]) => [[x, y, 0], [1, 5, 1], [0, 0, a], { shade: 0.3 }]));
// La púa: crece hacia -z desde su raíz, y cada tramo lleva las limaduras de punta.
slab('pua', [0, -22, 10], [0, 0, 0], ...[[7, 7, 0], [6, 7, -6], [4, 7, -12], [3, 7, -18], [2, 6, -24], [1, 6, -29]].map(([w, l, z], k) => [[0, 0, z - l / 2 + 1], [w, w, l], [0, 0, k * 27], { shade: -0.06 + 0.07 * k }]),
    ...Array.from({ length: 12 }, (_, k) => { const a = k * 137.5, r = 3.6 - 0.24 * k, t = a * Math.PI / 180; return [[Math.cos(t) * r, Math.sin(t) * r, -2 - 1.7 * k], [1, 1, 5], [Math.sin(t) * 26, -Math.cos(t) * 26, 0], { shade: 0.26 }]; }));
slab('grano', [14, -22, 0], [0, 0, 0], [[0, 0, 0], [1, 1, 4], null, { shade: 0.24 }]);
m.pack([/./]);
m.save(process.argv[2]);
