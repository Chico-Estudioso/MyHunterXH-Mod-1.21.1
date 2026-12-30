// La Roca del Jajanken: un puño cerrado hecho de losas partidas alrededor de un corazón de aura. Los nudillos miran a -z y el antebrazo entra por +z.
// Cada losa es un hueso con el pivote en su centro: el código las trae de una en una mientras se carga y las suelta al romperse. El centro del puño está en (0, 16, 0).
'use strict';
const { Model } = require('./taller');
const m = new Model('jajanken_rock', [256, 128]), Y = 16;

m.bone('root', null, [0, Y, 0]);
// Una losa: su centro, su giro, y sus piezas con el centro de cada una medido desde el de la losa.
const slab = (name, at, rot, ...parts) => {
    const p = [at[0], at[1] + Y, at[2]];
    m.bone(name, 'root', p, rot);
    parts.forEach(([mid, size, r, opt = {}], i) => m.box(name, name + (i ? '_' + 'abcdef'[i] : ''), mid.map((v, k) => v + p[k] - size[k] / 2), size, opt.mat || 'rock', { r: r || [0, 0, 0], o: mid.map((v, k) => v + p[k]), opt, i: opt.i || 0 }));
};

slab('core', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [21, 14, 17], null, { mat: 'core', glow: 1 }]);

// ── Los cuatro dedos, de índice a meñique: nudillo en cuña, falange por delante, la articulación de abajo y lo que se mete hacia la palma ─
[[-10.6, 6, 0, 0], [-3.6, 6, 1.4, -1.2], [3.3, 6, 0.6, -0.4], [9.7, 5, -1.2, 1.2]].forEach(([x, w, up, back], i) => {
    slab('finger_' + (i + 1), [x, up, -10 + back], [0, [4, 1, -2, -6][i], [2, 0, -1, -4][i]],
        [[0, 7.2, -1.2], [w + 1, 7, 7], [45, 0, 0], { shade: 0.10 }],
        [[0, 0.8, -3.4], [w, 11, 6], [-7, 0, 0], { vein: i % 2 }],
        [[0, -5.8, -3.6], [w, 6, 6], [38, 0, 0], { shade: 0.05 }],
        [[0, -8.2, 2.4], [w - 1, 5, 9], [-4, 0, 0]]);
});
// ── El pulgar: sale del lado de dentro, baja y cruza por delante de los dos primeros ─
slab('thumb', [-11, -6, -9], [0, 0, 0],
    [[-3.2, 0.6, 5], [6, 8, 12], [10, 12, 8], { vein: 1 }],
    [[-0.6, -2.4, -5.2], [8, 7, 8], [6, -34, -10]],
    [[7.4, -4.4, -8.2], [11, 6, 6], [4, -8, 9], { shade: 0.08 }],
    [[11, -3.4, -11], [4, 4, 2], [4, -8, 9], { shade: 0.22 }]);

// ── El dorso: un hueso de piedra detrás de cada nudillo, que se juntan hacia la muñeca ─
[[-9.4, 6, 8.2, 8, 7], [-3.3, 7, 9.6, 3, 1], [3.0, 7, 9.2, -3, -3], [8.8, 6, 7.6, -9, -10]].forEach(([x, w, y, turn, lean], i) => {
    slab('back_' + (i + 1), [x, y, 2.6], [-5, turn, lean], [[0, -0.6, 0], [w, 6, 15], null, { vein: (i + 1) % 2 }], [[0, 2.6, [-2, 1, -1, 2][i]], [w - 2, 3, 8], [[4, -5, 6, -4][i], 3, 0], { shade: 0.06 }]);
});

// ── Los lados y la palma ─
slab('side_right', [12.6, -1.6, 2], [0, 3, -5], [[0, 0, 0], [5, 14, 14], null, { vein: 1 }], [[2.2, 1, 1], [4, 8, 9], [8, 10, 5]]);
slab('side_left', [-13, 1.8, 4], [0, -4, 5], [[0, 0, 0], [5, 11, 13], null, {}], [[-2.2, 1.5, 2], [4, 6, 8], [-10, -8, -6]]);
slab('palm_1', [5.6, -9.4, 2], [-3, 4, 4], [[0, 0, 0], [12, 6, 15], null, { vein: 1 }], [[1, -3, 1], [8, 3, 9], [0, 14, -5]]);
slab('palm_2', [-5.4, -9.6, 5], [4, -6, -5], [[0, 0, 0], [11, 6, 12], null, {}], [[0, -3, 1], [6, 3, 7], [6, 0, 8]]);

// ── La muñeca: un cuello de piedras de punta que se abren hacia atrás, y el antebrazo, con trozos cada vez más pequeños ─
for (let k = 0; k < 8; k++) {
    const turn = 14 + k * 45, a = turn * Math.PI / 180, r = 8.4, long = [10, 7, 11, 8, 9, 7, 10, 8][k], w = [6, 5, 6, 6, 5, 6, 5, 6][k];
    slab('wrist_' + (k + 1), [Math.sin(a) * r * 1.12, Math.cos(a) * r, 13.4], [0, 0, -turn], [[0, 0, 0], [w, 4, long], [-24, 0, 0], { vein: k % 2 }], [[0, 1.2 + long * 0.24, long * 0.62], [w - 2, 3, 5], [-32, 4, 0], { shade: 0.08 }]);
}
for (let k = 0; k < 5; k++) {
    const turn = 50 + k * 72, a = turn * Math.PI / 180, r = 5.2, w = [5, 4, 5, 4, 4][k];
    slab('arm_' + (k + 1), [Math.sin(a) * r, Math.cos(a) * r, 19 + (k * 2) % 3], [0, 0, -turn], [[0, 0, 0], [w, 3, [7, 6, 5, 7, 5][k]], [-8, (k % 3) * 6 - 6, 0], { vein: k % 2 }]);
}

// ── Picos: rompen la silueta por arriba y por fuera, echados hacia atrás ─
[[[-6.5, 13, 8], [52, -10, 10], 5, 9], [[3, 14.4, 6], [46, 6, -4], 5, 12], [[10.5, 10.6, 9], [48, 20, -34], 4, 9], [[-14.8, 6.6, 9], [50, -30, 50], 4, 8], [[15.6, 1, 9], [30, 40, -84], 4, 9]].forEach(([at, rot, w, len], i) => {
    slab('spike_' + (i + 1), at, rot, [[0, 0, 0], [w, len - 2, w]], [[0, len / 2 + 1, 0], [w - 2, 5, w - 2], [0, 18, 6], { shade: 0.12 }]);
});

// ── Piedrecitas que dan vueltas alrededor ─
[[19, 6, -6, 3], [-20, -4, -2, 3], [9, 19, -5, 2], [-10, -18, 0, 2], [18, -12, 10, 2], [-17, 14, 6, 3]].forEach(([x, y, z, w], i) => slab('orbit_' + (i + 1), [x, y, z], [i * 31 % 50, i * 57 % 90, i * 23 % 40], [[0, 0, 0], [w, w, w]]));

m.pack([/./]);
m.save(process.argv[2]);
