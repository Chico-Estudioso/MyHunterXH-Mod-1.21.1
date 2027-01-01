// El Primero: una capucha con la cara vacía, dos ojos encendidos y otro de oro en el pecho. No toca el suelo. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('el_primero_body', { detail: 2, tex: [256, 128], speed: 0.24, scale: 1, lean: 2, flota: 6.4,
    stance: { body: [0, 0, 0], head: [3, 0, 0], right_arm: [14, 0, 44], left_arm: [14, 0, -44] },
    // Nunca tiene prisa. Mira con los dos ojos de la cara y con el del pecho, que va por libre. Lanzar es abrir los brazos; «palma», el golpe suyo (pega en el tic 14); «alzarse», cuando deja de estar sentado
    moves: ({ pose, wave }) => {
        const A = K.m.animations, mira = L => [[0, [0, 0, 0]], [0.18 * L, [0, 0, 0]], [0.22 * L, [0.5, 0, 0], 'easeInOutSine'], [0.46 * L, [0.5, 0.1, 0]], [0.5 * L, [-0.5, 0, 0], 'easeInOutSine'], [0.72 * L, [-0.5, -0.2, 0]], [0.78 * L, [0, 0, 0], 'easeInOutSine'], [L, [0, 0, 0]]].map(([t, ...q]) => [Math.round(t * 1000) / 1000, ...q]);
        const ojo = (list, L) => ({ iris: { scale: list.map(([t, v, e]) => [t, [v, v, 1], e]) }, rayos: { scale: list.map(([t, v, e]) => [t, [1 + (v - 1) * 0.45, 1 + (v - 1) * 0.45, 1], e]), rotation: [[0, [0, 0, 0]], [L, [0, 0, 0]]] } });
        for (const n in A) if (A[n].loop) { A[n].bones.iris = { position: mira(A[n].length) }; A[n].bones.rayos = { scale: wave(A[n].length, [0.05, 0.05, 0], { base: [1, 1, 1], turns: Math.max(1, Math.round(A[n].length / 2)) }) }; }
        const C = pose(1, [[0, {}], [0.28, { body: [6, 0, 0], head: [14, 0, 0], right_arm: [34, 30, 4], left_arm: [34, -30, -4], up: [0, -1.6, 0] }, 'easeOutQuad'], [0.42, { body: [7, 0, 0], head: [16, 0, 0], right_arm: [38, 36, 2], left_arm: [38, -36, -2], up: [0, -1.9, 0] }, 'easeInOutSine'],
            [0.5, { body: [-5, 0, 0], head: [-12, 0, 0], right_arm: [22, 0, 104], left_arm: [22, 0, -104], up: [0, 2.2, 0] }, 'easeInQuad'], [0.62, { body: [-6, 0, 0], head: [-14, 0, 0], right_arm: [20, 0, 112], left_arm: [20, 0, -112], up: [0, 2.8, 0] }, 'easeOutQuad'], [0.78, { body: [-4, 0, 0], head: [-9, 0, 0], right_arm: [20, 0, 98], left_arm: [20, 0, -98], up: [0, 2, 0] }, 'easeInOutSine'], [1, {}, 'easeInOutSine']]);
        Object.assign(C.bones, ojo([[0, 1], [0.42, 0.6, 'easeOutQuad'], [0.5, 1.7, 'easeInQuad'], [0.78, 1.4, 'easeInOutSine'], [1, 1, 'easeInOutSine']], 1));
        const P = pose(1.3, [[0, {}], [0.34, { body: [2, -24, 0], head: [2, 22, 0], right_arm: [30, -10, 62], left_arm: [30, 0, -36], up: [0, 0.6, 1.4] }, 'easeOutQuad'], [0.58, { body: [3, -28, 0], head: [2, 26, 0], right_arm: [26, -14, 66], left_arm: [34, 0, -34], up: [0, 0.9, 1.9] }, 'easeInOutSine'],
            [0.7, { body: [-9, 26, 0], head: [7, -24, 0], right_arm: [94, -8, 4], left_arm: [-6, 0, -50], up: [0, -0.6, -3.4] }, 'easeInQuad'], [0.86, { body: [-10, 29, 0], head: [8, -26, 0], right_arm: [90, -10, 2], left_arm: [-9, 0, -52], up: [0, -0.7, -3.9] }, 'easeOutQuad'], [1.3, {}, 'easeInOutSine']]);
        Object.assign(P.bones, ojo([[0, 1], [0.58, 0.7, 'easeOutQuad'], [0.7, 1.6, 'easeInQuad'], [1.3, 1, 'easeInOutSine']], 1.3));
        const R = pose(2, [[0, { body: [7, 0, 0], head: [20, 0, 0], right_arm: [30, 22, -32], left_arm: [30, -22, 32], up: [0, -5, 0] }], [0.5, { body: [9, 0, 0], head: [24, 0, 0], right_arm: [32, 24, -32], left_arm: [32, -24, 32], up: [0, -5.3, 0] }, 'easeInOutSine'], [1.2, { body: [-4, 0, 0], head: [-10, 0, 0], right_arm: [16, 0, 20], left_arm: [16, 0, -20], up: [0, 2.2, 0] }, 'easeInOutCubic'], [2, {}, 'easeInOutSine']]);
        Object.assign(R.bones, ojo([[0, 0.5], [0.6, 0.5], [1.1, 1.5, 'easeOutQuad'], [2, 1, 'easeInOutSine']], 2));
        return { cast: C, palma: P, alzarse: R };
    } }), { m, pair, save } = K, D = require('./detalles')(K);
// La capucha: redonda, escalonada, más ancha que los hombros de la cara
m.box('head', 'capucha_arriba', [-4.5, 31.4, -5.6], [9, 2, 10], 'piel', { i: 0.05 });
m.box('head', 'capucha_arriba_2', [-3.5, 33.2, -4.8], [7, 2, 9], 'piel');
m.box('head', 'capucha_arriba_3', [-2, 35, -3.8], [4, 1, 7], 'piel', { i: 0.05 });
pair('head', 'right_capucha_lado', [4.3, 23, -5.6], [2, 8, 10], 'piel', { i: 0.04 });
pair('head', 'right_capucha_lado_2', [5.8, 23.6, -4.8], [2, 5, 8], 'piel');
pair('head', 'right_capucha_hombro', [3.6, 30.2, -5.2], [2, 2, 9], 'piel', { i: 0.02 });
pair('head', 'right_capucha_esquina', [2.4, 30.2, -5.5], [2, 2, 2], 'piel');
m.box('head', 'capucha_atras', [-5, 22.6, 3.4], [10, 9, 2], 'piel', { i: 0.08 });
m.box('head', 'capucha_atras_2', [-4, 23.6, 5], [8, 8, 1], 'piel', { i: 0.1 });
// El cuello alto, que le tapa hasta donde iría la boca
m.box('body', 'cuello', [-4, 22, -5], [8, 4, 1], 'piel', { i: 0.1 });
pair('body', 'right_cuello_lado', [3.3, 22.6, -4.6], [1, 3, 7], 'piel', { i: 0.08 });
m.box('body', 'tunica', [-4, 12, -2], [8, 12, 4], 'piel', { i: 0.5 });
m.box('body', 'hombros', [-4.5, 21, -3], [9, 3, 6], 'piel', { i: 0.1 });
// El ojo: los rayos detrás, el párpado de oro y el iris, que se mueve
m.bone('rayos', 'body', [0, 17.5, -2.8]);
m.box('rayos', 'rayos', [-5, 12.5, -3.4], [10, 10, 1], 'piel', { i: -0.3 });
m.box('body', 'ojo', [-4, 15.5, -3.8], [8, 4, 1], 'piel', { i: -0.05 });
m.bone('iris', 'body', [0, 17.5, -3.7]);
m.box('iris', 'iris', [-1.5, 16, -4.2], [3, 3, 1], 'piel', { i: -0.08 });
// Hombreras con sus tres cordones y sus gotas
pair('body', 'right_hombrera', [3.8, 23.4, -3.4], [4, 1, 5], 'piel', { i: 0.12 });
for (const [s, k] of [['right', 1], ['left', -1]]) [[4.6, 4, 4], [5.9, 4, 3], [7.2, 3, 3]].forEach(([x, n, largo], j) => D.cadena(`${s}_cordon_${'abc'[j]}`, 'body', [x * k, 23.6, -3.7 + j * 0.1], n, { largo, punta: [1, 2, 1], gota: 0.22, hit: false }));
// Las mangas, anchas y colgando, y las manos abiertas
pair('right_arm', 'right_sisa', [3.8, 18, -2.5], [5, 6, 5], 'piel', { i: 0.1 });
D.mangas({ y: 13.4, alto: 5, ancho: 9, bolsa: [5, 5, 4], deep: 4, hit: false });
for (const b of ['right_arm', 'left_arm']) D.mano(b, { abierta: 20, largo: 4, palma: [4, 2, 3], y: 12.7 });
// La túnica, en tres capas que acaban a picos, sin pies debajo
D.campana([[10, 6, 7], [13, 5, 9], [15, 4, 11], [15, 3, 11]], { y: 14, enagua: 0, lie: -30 });
D.falda({ y: 14.4, largo: [6, 5, 5], abre: 13, abre_lado: 18, vuelo: 6, cadera: false, pega: 0.3, soft: 0.35, lie: -30 });
save();
