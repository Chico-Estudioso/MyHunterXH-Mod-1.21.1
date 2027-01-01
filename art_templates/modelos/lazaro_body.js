// Lázaro: medio niño y medio mantis, partido por la cremallera, con la mano en la barbilla. Ver docs/blockbench/GENTE.md.
'use strict';
const S = require('./sencillo'), K = S('lazaro_body', { detail: 2, tex: [256, 128], build: S.KID, speed: 0.25, scale: 0.94, lean: 2, swing: 10, stride: 25, toe: 5.2, heel: 2.9, hold: ['right_arm', 'left_arm'],
    stance: { body: [0, 4, 0], head: [-2, -8, 5], right_arm: [97, 40, 0], left_arm: [0, 0, 0], right_leg: [-2, 0, 2], left_leg: [2, 0, -2] },
    // La antena tantea, las alas tiemblan y la garra se abre y se cierra sola. Pega con ella: la recoge, la dispara y la deja clavada un momento
    moves: ({ pose, wave }) => {
        const A = K.m.animations;
        for (const n in A) { const L = A[n].length, t = Math.max(1, Math.round(L / 2)); Object.assign(A[n].bones, { antena_1: { rotation: wave(L, [7, 0, 6], { turns: t }) }, antena_2: { rotation: wave(L, [9, 0, 9], { turns: t, phase: 0.18 }) }, antena_3: { rotation: wave(L, [10, 0, 12], { turns: t, phase: 0.36 }) }, ala: { rotation: wave(L, [3, 0, 4], { turns: t, phase: 0.1 }) }, ala_b: { rotation: wave(L, [4, 0, 5], { turns: t, phase: 0.3 }) }, garra: { rotation: wave(L, [0, 0, 3], { turns: t }) }, gancho: { rotation: wave(L, [6, 0, 0], { turns: t, phase: 0.25 }) } }); }
        const a = pose(0.6, [[0, {}], [0.09, { body: [4, 20, 0], head: [0, -14, 0], left_arm: [-24, 0, -6], left_leg: [-8, 0, 0], right_leg: [8, 0, 0] }, 'easeOutQuad'], [0.15, { body: [-12, -24, 0], head: [8, 18, 0], left_arm: [58, 16, 0], left_leg: [18, 0, 0], right_leg: [-16, 0, 0], up: [0, 0, -1.2] }, 'easeInQuad'],
            [0.27, { body: [-13, -26, 0], head: [8, 20, 0], left_arm: [52, 18, 0], left_leg: [20, 0, 0], right_leg: [-18, 0, 0], up: [0, 0, -1.4] }, 'easeOutQuad'], [0.6, {}, 'easeInOutSine']]);
        a.bones.garra = { rotation: [[0, [0, 0, 0]], [0.09, [-14, 0, 0], 'easeOutQuad'], [0.15, [46, 0, 0], 'easeInQuad'], [0.27, [40, 0, 0], 'easeOutQuad'], [0.6, [0, 0, 0], 'easeInOutSine']] };
        a.bones.gancho = { rotation: [[0, [0, 0, 0]], [0.09, [-22, 0, 0], 'easeOutQuad'], [0.15, [78, 0, 0], 'easeInQuad'], [0.27, [70, 0, 0], 'easeOutQuad'], [0.6, [0, 0, 0], 'easeInOutSine']] };
        Object.assign(a.bones, { antena_1: { rotation: [[0, [0, 0, 0]], [0.15, [-20, 0, 8], 'easeOutQuad'], [0.6, [0, 0, 0], 'easeInOutSine']] }, ala: { rotation: [[0, [0, 0, 0]], [0.12, [-16, 0, -18], 'easeOutQuad'], [0.6, [0, 0, 0], 'easeInOutSine']] } });
        return { attack: a };
    } }), { m, save } = K, D = require('./detalles')(K);
// ── El niño, a su derecha ──
m.box('head', 'pelo_alto', [-0.6, 26.4, -4.5], [5, 2, 9], 'piel');
m.box('head', 'pelo_atras', [-0.4, 19.6, 2.2], [5, 7, 2], 'piel', { i: 0.1 });
m.box('head', 'pelo_sien', [3.7, 22.6, -4.5], [1, 5, 7], 'piel', { i: 0.05 });
D.rizos('rizo', [[1, 28.6, -3.2, [3, 3, 3], 10], [3.4, 28.2, -3.4, [3, 3, 3], -14], [0.9, 28.8, 0.2, [3, 2, 4], -8], [3.6, 28.4, 0.4, [3, 3, 4], 12], [1.6, 28, 3.6, [4, 3, 3], 0], [5, 26, -2.4, [2, 3, 3], 8], [5.2, 25.6, 1, [2, 4, 3], -10], [4.8, 22.4, 2.6, [2, 4, 3], 6], [1.6, 23.6, 4.7, [4, 4, 2], 0], [1.8, 20.4, 4.3, [4, 3, 2], 0], [3.4, 26, -5, [3, 2, 2], 0], [1.1, 26.6, -5.1, [2, 2, 2], 0]]);
m.box('head', 'oreja', [3.9, 21.4, -1.4], [1, 2, 2], 'piel');
m.box('body', 'sudadera', [0, 9, -2], [4, 10, 4], 'piel', { i: 0.42 });
m.box('body', 'elastico', [0, 8.4, -2], [4, 2, 4], 'piel', { i: 0.5 });
m.box('body', 'bolsillo', [1, 9.6, -3], [3, 3, 1], 'piel', { i: 0.05 });
m.box('body', 'capucha_cuello', [0, 17.6, -2.8], [4, 2, 6], 'piel', { i: 0.25 });
m.box('body', 'capucha_caida', [0.2, 15, 2.5], [4, 4, 2], 'piel', { r: [8, 0, 0], o: [2, 18, 2.6], i: 0.1 });
m.box('body', 'cordon', [1.1, 12.8, -3.1], [1, 5, 1], 'piel', { i: -0.24 });
m.box('body', 'cremallera', [-0.5, 8, -3], [1, 10, 1], 'piel', { i: 0.03 });
D.aro('right_arm', 'manga', 11.6, 7, { solo: true, i: 0.42, grueso: 3 });
D.aro('right_arm', 'puno', 10.2, 2, { solo: true, i: 0.25, grueso: 3 });
m.box('right_arm', 'dedo', [4.4, 7.4, -0.4], [1, 2, 1], 'piel', { i: 0.05 });
D.aro('right_leg', 'vuelta', 2.6, 2, { solo: true, i: 0.35 });
D.zapatilla({ ancho: 5, largo: 7, alto: 2, solo: true });
// ── La mantis, a su izquierda ──
m.box('head', 'cresta', [-4.3, 26.4, -4.2], [4, 1, 8], 'piel', { i: 0.1 });
m.box('head', 'cuenca', [-4.9, 20.6, -4.6], [4, 6, 5], 'piel', { i: 0.06 });
m.box('head', 'ojo', [-5.5, 21.4, -5.2], [4, 4, 5], 'piel', { i: 0.05 });
m.box('head', 'mandibula', [-3.4, 18.5, -4.6], [3, 2, 2], 'piel', { r: [0, 0, 8], o: [-2, 19.5, -4] });
// La antena: tres huesos en arco, de rojo a azul
const arco = Array.from({ length: 9 }, (_, i) => { const u = i / 8, a = 2.5 * u; return [-1.9 - 4.6 * (1 - Math.cos(a)) * 1.05, 27 + 7.4 * Math.sin(a * 0.92), -2.8 - 1.2 * Math.sin(u * 3)]; });
[0, 3, 6].forEach((k, n) => m.bone('antena_' + (n + 1), n ? 'antena_' + n : 'head', arco[k].map(v => Math.round(v * 100) / 100)));
arco.slice(0, -1).forEach((p, i) => D.tramo('antena_' + (Math.floor(i / 3) + 1), 'antena_' + 'abcdefgh'[i], p, arco[i + 1], [1, 1], { sobra: 0.35, i: i < 3 ? 0.05 : -0.02 * i }));
// El tórax, con sus costillas, y el vientre a franjas
m.box('body', 'torax', [-3.6, 13, -2.6], [3, 6, 5], 'piel', { i: 0.1 });
m.box('body', 'vientre', [-4, 7.2, -2.2], [4, 6, 4], 'piel', { i: 0.25 });
m.box('body', 'vientre_punta', [-3.6, 4.6, -1.8], [3, 3, 3], 'piel', { i: 0.1 });
m.box('left_arm', 'hombro_mantis', [-6.6, 15.4, -1.8], [3, 4, 4], 'piel', { i: 0.1 });
D.tramo('left_arm', 'coxa', [-5.6, 16.4, -0.6], [-5, 10.6, -3.8], [2, 3], { i: 0.25 });
m.bone('garra', 'left_arm', [-5, 10.6, -3.8]);
D.tramo('garra', 'garra_femur', [-5, 10.6, -3.8], [-7, 17, -5.6], [3, 2], { i: 0.1 });
m.bone('gancho', 'garra', [-7, 17, -5.6]);
m.box('gancho', 'gancho_codo', [-8.2, 16, -6.6], [2, 2, 2], 'piel', { i: 0.2 });
D.tramo('gancho', 'gancho_tibia', [-7.2, 17, -5.6], [-8.6, 11.4, -7], [2, 2], { i: 0 });
D.tramo('gancho', 'gancho_punta', [-8.6, 11.4, -7], [-7.9, 8.4, -7], [1, 1], { i: 0.1 });
[0.22, 0.48, 0.74].forEach((u, n) => { const p = [-7.2 - 1.4 * u, 17 - 5.6 * u, -5.6 - 1.4 * u]; D.tramo('gancho', 'gancho_diente_' + (n + 1), p, [p[0] + 2, p[1] - 1.2, p[2]], [1, 1], { sobra: 0, i: -0.16 }); });
// La pata
D.tramo('left_leg', 'pata_femur', [-1.9, 9, 0], [-3, 5.2, -1.4], [3, 3], { i: -0.05 });
m.box('left_leg', 'pata_rodilla', [-4.1, 4, -2.6], [2, 2, 2], 'piel', { i: 0.28 });
D.tramo('left_leg', 'pata_tibia', [-3, 5, -1.4], [-2.2, 1, 0.6], [2, 2], { i: 0 });
m.box('left_leg', 'pata_pie', [-3.7, 0, -2.4], [3, 1, 4], 'piel', { i: 0.06 });
for (const [n, x, t] of [['a', -4.1, 16], ['b', -2.7, 0], ['c', -1.3, -16]]) m.box('left_leg', 'pata_dedo_' + n, [x, 0, -4.6], [1, 1, 3], 'piel', { r: [0, t, 0], o: [x + 0.5, 0.5, -2], i: 0.05 });
// Las alas, plegadas detrás
m.box('body', 'ala_raiz', [-3.6, 12.8, 1.4], [3, 3, 2], 'piel', { i: 0.05 });
m.bone('ala', 'body', [-2.6, 14, 2.6]);
m.box('ala', 'ala_grande', [-5.1, -0.6, 2.1], [5, 15, 1], 'piel', { r: [-9, 0, -30], o: [-2.6, 14, 2.6], i: -0.2 });
m.bone('ala_b', 'body', [-2, 14, 2.4]);
m.box('ala_b', 'ala_chica', [-4, 1.2, 2.9], [4, 13, 1], 'piel', { r: [-12, 0, -12], o: [-2, 14, 2.4], i: -0.24 });
save();
