// Plantilla: un jefe que es una persona, con codos, rodillas, tobillos y dedos. Está hecho al doble y el juego lo dibuja a la mitad: 32 px son un bloque.
// «python nuevo_jefe.py <nombre>» la copia partida en dos (cuerpo y movimiento) y le pone los ataques de su kit. Aquí todo es liso a propósito: la silueta, la ropa y el pelo son de cada uno.
'use strict';
const { Model } = require('../taller');
const m = new Model('jefe_persona', [512, 512]); m.detail = 1; // hecho al doble y dibujado a la mitad: 32 píxeles por bloque
const { cube, limb, sides, skeleton, hand, eyes, tan, ramp } = require('../persona')(m, { top: 'cloth', pants: 'cloth', boots: 'husk' });
m.paint = {
    skin: ramp('c89a78'), hair: ramp('4a4038'), top: ramp('6a7078'), pants: ramp('4a5058'), boots: ramp('3a3430'), // ← un color por material; de ahí salen los seis tonos
    dark: ['050608', '0a0c10', '11141a', '1a1e26', '252b35'], white: ['b4bcb0', 'd4dad0', 'eaeee6', 'f8faf6', 'ffffff'], eye: ramp('5a4030'), glow: ramp('5a4030'),
};

// ── El esqueleto ─────────────────────────────────────────────────────────────
// Solo el lado derecho (+x); el otro sale igual. Las medidas se dicen aquí y en ningún sitio más: el movimiento las lee de aquí
skeleton({
    hip: [3.8, 32, 0], knee: [4.2, 18.5, -0.4], ankle: [4.4, 4, 0.8], chest: 39, neck: [0, 48, 0], jaw: [0, 50.6, 0],
    shoulder: [8, 45.6, 0], elbow: [9.6, 36.6, 0.2], wrist: [10.4, 28, -0.8], index: [10.8, 24.4, -2.2], fingers: [10.8, 24.4, -0.2], thumb: [10, 26.6, -2.6],
});

// ── El cuerpo ────────────────────────────────────────────────────────────────
sides((n, k, at) => {
    const T = n + '_leg', S = n + '_shin', F = n + '_foot', A = n + '_arm', B = n + '_forearm';
    limb(T, 'thigh', at([3.9, 33.4, 0]), at([4.2, 17.8, -0.4]), 6, 7, 'pants'); limb(S, 'shin', at([4.2, 18.8, -0.2]), at([4.4, 6, 0.6]), 5, 6, 'pants', tan(-0.03));
    limb(S, 'boot', at([4.4, 8, 0.4]), at([4.4, 3, 0.8]), 6, 7, 'boots'); cube(F, 'sole', at([4.4, 1.6, -1.6]), [6, 3, 13], 'boots', [0, -k * 5, 0]);
    cube(A, 'shoulder', at([8.4, 45.4, 0]), [6, 5, 7], 'top', [0, 0, -k * 10], tan(0.04)); limb(A, 'upper', at([8.8, 45, 0]), at([9.6, 36, 0.1]), 5, 6, 'top');
    limb(B, 'forearm', at([9.6, 37.2, 0.1]), at([10.4, 28, -0.8]), 5, 5, 'top', tan(-0.03));
    hand(n, { long: 5, wide: 5 });
});
cube('body', 'pelvis', [0, 32.4, 0], [11, 5, 8], 'pants'); cube('body', 'belly', [0, 37, 0], [11, 6, 7], 'top', [0, 0, 0], tan(-0.03));
cube('chest', 'ribs', [0, 42, 0], [13, 7, 8], 'top'); cube('chest', 'yoke', [0, 46, 0], [14, 3, 7], 'top', [0, 0, 0], tan(0.04)); cube('chest', 'neck', [0, 48.2, 0], [5, 3, 5], 'skin', [0, 0, 0], tan(-0.1));
cube('head', 'skull', [0, 54, 0], [9, 9, 9], 'skin'); cube('jaw', 'chin', [0, 49.8, -0.8], [7, 2, 7], 'skin', [0, 0, 0], tan(-0.04)); limb('head', 'nose', [0, 54.2, -4.4], [0, 52.4, -5.2], 1, 1, 'skin', tan(0.06));
cube('head', 'hair_top', [0, 58.4, 0.4], [10, 3, 10], 'hair'); cube('head', 'hair_back', [0, 54.4, 4.2], [10, 9, 2], 'hair', [0, 0, 0], tan(-0.06));
eyes({ at: [2.1, 54.2, -4.3], tilt: 6 });
m.pack([/./]); // la textura: todo junto. Si algo va aparte, su patrón delante

// ── Cómo se mueve ────────────────────────────────────────────────────────────
const { wave } = require('../taller');
const { more, grip, of } = require('../jefe');
const IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad';
require('../humano').animate(m, { k: 2 }); // los nombres y las duraciones de nen_npc; lo que venga después lo pisa
const REST = { right_arm: [3, 0, 7], left_arm: [3, 0, -7], right_forearm: [14, 0, 0], left_forearm: [14, 0, 0], root: [0, -0.8, 0] };
const J = of(m, { rest: REST, split: { chest: 0.5 } }), go = (...a) => J.go(m, ...a);
require('../gestos_jefe')(J, m); // kneel, stagger, death, phase2, cast, attack, greet, talk_…, sit y hit_leap, a su medida. Los que tenga suyos, debajo

const I = 3.6, W = 1, one = v => [[0, v]];
J.act(m, 'idle', I, true, {
    root: wave(I, [0.3, 0.4, 0], { base: [0, -1.2, 0] }), right: one([0, 0, 1.6]), left: one([0, 0, -1.6]), body: { rotation: wave(I, [1.4, 0.8, 0], { base: [-2, 4, 0], phase: 0.1 }) }, head: { rotation: wave(I, [1, 3, 0], { base: [2, -4, 0], phase: 0.25 }) },
    right_arm: { rotation: wave(I, [2, 0, 1.6], { base: [3, 0, 8], phase: 0.15 }) }, left_arm: { rotation: wave(I, [2, 0, -1.6], { base: [3, 0, -8], phase: 0.22 }) }, right_forearm: { rotation: wave(I, [4, 0, 0], { base: [18, 0, 0], phase: 0.25 }) }, left_forearm: { rotation: wave(I, [4, 0, 0], { base: [18, 0, 0], phase: 0.32 }) },
});
J.act(m, 'walk', W, true, {
    root: wave(W, [0, 0.8, 0], { base: [0, -2, 0], turns: 2, phase: 0.15 }), right: J.step(W, 8.5, 0, { lift: 4 }), left: J.step(W, 8.5, 0.5, { lift: 4 }), body: { rotation: wave(W, [0, 7, 1], { base: [-5, 0, 0], phase: -0.25 }) }, head: { rotation: wave(W, [0.6, -6, 0], { base: [4, 0, 0], phase: -0.22 }) },
    right_arm: { rotation: wave(W, [22, 0, 0], { base: [0, 0, 7], phase: 0.25 }) }, left_arm: { rotation: wave(W, [-22, 0, 0], { base: [0, 0, -7], phase: 0.25 }) }, right_forearm: { rotation: wave(W, [10, 0, 0], { base: [24, 0, 0], phase: 0.3 }) }, left_forearm: { rotation: wave(W, [-10, 0, 0], { base: [24, 0, 0], phase: 0.3 }) },
});

// ── Los ataques ──
// Cada uno: lo que dura el aviso, en tics; las posturas del aviso (de 0 a 1), que acaba aguantando la última; lo que dura el golpe, en segundos; y las del golpe. Este es de muestra
const BACK = { root: [0, -3, 3], right: [0, 0, 7], left: [0, 0, -5], body: [4, -34, 0], head: [-2, 30, 0], right_arm: [-30, 0, 26], right_forearm: [96, 0, 0], left_arm: [40, 0, -10], left_forearm: [60, 0, 0], ...grip('right', 'fist'), ...grip('left', 'fist') };
const BLOW = more(BACK, { root: [0, -6, -5], right: [-14, 1, 4], left: [0, 0, -12], body: [-14, 38, 0], head: [10, -32, 0], right_arm: [84, 8, 0], right_forearm: [8, 0, 0], left_arm: [-20, 0, -18] });
J.attack(m, 'jab', 13, [[0.7, BACK, OUT], [1, more(BACK, { body: [5, -38, 0] })]], 0.6, [[0.08, BLOW, IN], [0.24, more(BLOW, { body: [-15, 42, 0] }), OUT], [0.6, {}, IO]]);
// ── Fin de los ataques ──
m.save(process.argv[2]);
