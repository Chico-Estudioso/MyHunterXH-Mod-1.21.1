// Los Puños de brasa: el guante de carbón con la lumbre dentro, tres aros de escamas que suben por el antebrazo, la cresta del codo, una gota de lava y los trozos sueltos.
// El cero está en los nudillos y el brazo sube hacia +y: mide cuatro de lado. La lumbre va por dentro, y se ve por las rendijas que dejan las placas.
'use strict';
const { Model } = require('./taller');
const m = new Model('ember_fists', [128, 128]), slab = require('./losas')(m, [0, 0, 0], 'rock'), G = { mat: 'core', glow: 1 };
m.bone('root', null, [0, 0, 0]);
const V = { vein: 3.2 };
slab('guante', [0, 0, 0], [0, 0, 0], [[0, 2.6, 0], [5, 7, 5], null, G],
    // Dos placas por cara, con una rendija entre medias.
    [[-1.7, 2.4, -2.9], [3, 5, 1], [0, 0, 3], { ...V, shade: 0.06 }], [[1.7, 2.8, -2.9], [3, 5, 1], [0, 0, -4], { ...V, shade: 0.0 }], [[-1.7, 2.8, 2.9], [3, 5, 1], [0, 0, -3], { ...V }], [[1.7, 2.3, 2.9], [3, 5, 1], [0, 0, 4], { ...V, shade: 0.05 }],
    [[-2.9, 2.6, -1.6], [1, 5, 3], [4, 0, 0], { ...V }], [[-2.9, 2.3, 1.7], [1, 5, 3], [-3, 0, 0], { ...V, shade: 0.07 }], [[2.9, 2.4, -1.7], [1, 5, 3], [-4, 0, 0], { ...V, shade: 0.04 }], [[2.9, 2.8, 1.6], [1, 5, 3], [3, 0, 0], { ...V }],
    // Los nudillos, que es con lo que pega.
    ...[[-1.8, -1.7], [1.8, -1.6], [-1.7, 1.8], [1.7, 1.7]].map(([x, z], k) => [[x, -1.0 - 0.3 * (k % 2), z], [3, 2, 3], [4 * (k % 2 ? 1 : -1), 8 * k, 0], { shade: 0.10 + 0.03 * k }]),
    // El puño del guante, roto.
    [[-1.9, 5.9, -3.0], [3, 2, 1], [-14, 0, 5], { shade: 0.08 }], [[1.9, 6.3, -3.0], [3, 3, 1], [-16, 0, -6], { shade: 0.02 }], [[0, 6.0, 3.1], [5, 2, 1], [16, 0, 3], { shade: 0.05 }], [[-3.1, 6.2, 0.4], [1, 3, 4], [0, 0, 15], { shade: 0.02 }], [[3.1, 5.9, 0], [1, 2, 5], [0, 0, -15], { shade: 0.08 }]);
[[8.4, 0], [10.6, 1], [12.8, 2]].forEach(([y, n]) => {
    const k = 1 + 0.10 * n, t = 20 + 4 * n;
    slab('aro_' + (n + 1), [0, y, 0], [0, n * 9, 0],
        [[0, 0, -2.9 * k], [4, 3, 1], [-t, 0, 0], { ...V, shade: 0.06 }], [[0, 0, 2.9 * k], [4, 3, 1], [t, 0, 0], { ...V, shade: 0.02 }], [[-2.9 * k, 0, 0], [1, 3, 4], [0, 0, t], { ...V }], [[2.9 * k, 0, 0], [1, 3, 4], [0, 0, -t], { ...V, shade: 0.06 }],
        ...[[-1, -1], [1, -1], [-1, 1], [1, 1]].map(([a, b], i) => [[a * 2.9 * k, 0.9, b * 2.9 * k], [2, 4, 2], [b * (t + 6), 45, -a * (t + 6)], { shade: 0.12 + 0.02 * i }]), [[0, -0.8, 0], [5, 1, 5], null, G]);
});
// La cresta: tres púas que salen por detrás del codo, hacia el hombro y hacia fuera.
slab('cresta', [0, 10, 3], [0, 0, 0], ...[[0, -1.6, 1.4, 7, -38], [0, 1.6, 1.0, 9, -30], [0, 4.6, 0.4, 6, -22]].flatMap(([x, y, z, l, r], i) => [[[x, y, z + 1.6], [2, l, 2], [-r, 0, 0], { ...V, shade: 0.04 * i }], [[x, y + l * 0.46, z + 1.6 + l * 0.34], [1, 4, 1], [-r, 0, 0], G]]));
slab('gota', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [2, 2, 2], null, G], [[0, 1.5, 0], [1, 2, 1], null, G]);
slab('trozo_1', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [3, 2, 3], [0, 20, 8], { ...V, shade: 0.06 }], [[0.6, 1, 0], [2, 2, 2], [10, 40, 0], { shade: 0.12 }]);
slab('trozo_2', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [2, 3, 2], [0, 30, -12], { ...V, shade: 0.04 }], [[0, 0, 0.9], [1, 1, 1], null, G]);
m.pack([/./]);
m.save(process.argv[2]);
