// El Pegaso suelto. Delante es -z y la derecha +x. Se hace el lado derecho y se copia al izquierdo.
'use strict';
const { Model } = require('./taller');
const m = new Model('pegaso', [128, 128]);

// ── Tronco: tres trozos para que el lomo se doble al correr. El vientre se recoge hacia atrás ─
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 20, 0]);
m.box('body', 'barrel', [-4, 15.2, -4], [8, 8, 9], 'fur', { i: 0.15, opt: { under: 0.12 } });
m.box('body', 'belly', [-3, 14.6, -5], [6, 1, 8], 'fur', { r: [-5, 0, 0], o: [0, 14.6, -5], opt: { shade: -0.1 } });

m.bone('chest', 'body', [0, 20, -3]);
m.box('chest', 'ribs', [-4.5, 14.4, -9], [9, 10, 7], 'fur', { opt: { under: 0.12 } });
m.box('chest', 'breast', [-4, 15, -10.2], [8, 8, 3], 'fur', { r: [5, 0, 0], o: [0, 15, -9], i: 0.05 });
m.box('chest', 'withers', [-2.5, 23, -8.4], [5, 2, 8], 'fur', { r: [6, 0, 0], o: [0, 23, -8] });

m.bone('hips', 'body', [0, 20, 4]);
m.box('hips', 'loin', [-4.5, 16, 3], [9, 8, 7], 'fur', { i: 0.05, opt: { dapple: 1 } });
m.box('hips', 'croup', [-3.5, 16.6, 8.4], [7, 7, 3], 'fur', { r: [-10, 0, 0], o: [0, 23, 9], i: 0.05, opt: { dapple: 1 } });

// ── Cuello y cabeza: modelados derechos y luego inclinados por el hueso ──────
const NECK = -34, TOP = -17, HEAD = -30; // lo que lleva girado cada uno, contando a los de abajo
m.bone('neck', 'chest', [0, 21.5, -7.5], [NECK, 0, 0]);
m.box('neck', 'neck_base', [-3, 17.5, -11.5], [6, 10, 7], 'fur', { i: 0.1 });
m.box('neck', 'throat', [-2.5, 18, -12.3], [5, 9, 2], 'fur', { r: [5, 0, 0], o: [0, 18, -12], opt: { shade: -0.05 } });
m.bone('neck_top', 'neck', [0, 26.5, -8], [TOP - NECK, 0, 0]);
m.box('neck_top', 'neck_upper', [-2.5, 25, -10.8], [5, 9, 6], 'fur');
m.bone('head', 'neck_top', [0, 33, -8], [HEAD - TOP, 0, 0]);
m.box('head', 'skull', [-3, 31, -12.6], [6, 6, 6], 'face');
m.box('head', 'bridge', [-2, 32.4, -16.6], [4, 4, 5], 'face', { r: [-6, 0, 0], o: [0, 36.4, -12.4], i: 0.1 });
m.box('head', 'muzzle', [-2, 32, -18.8], [4, 4, 3], 'muzzle', { r: [-6, 0, 0], o: [0, 36.4, -12.4], i: 0.3 });
m.box('head', 'right_cheek', [1.3, 30, -11.6], [2, 3, 5], 'face', { i: -0.05 });
m.box('head', 'diadem', [-3, 36.2, -11.7], [6, 1, 1], 'metal', { i: 0.35 });
m.box('head', 'gem', [-1, 36.9, -12.2], [2, 1, 2], 'gem', { r: [0, 45, 0], o: [0, 37, -11.2], i: 0.15, opt: { glow: 1 } });
m.bone('jaw', 'head', [0, 31.8, -10.6]);
m.box('jaw', 'jaw', [-1.5, 30.2, -17.6], [3, 2, 7], 'muzzle', { r: [-7, 0, 0], o: [0, 31.6, -10.6], opt: { shade: -0.08 } });
m.bone('right_ear', 'head', [2, 36.5, -8.2], [12, -14, -12]);
m.box('right_ear', 'right_ear_low', [1, 36.2, -9.1], [2, 3, 1], 'face', { i: 0.1 });
m.box('right_ear', 'right_ear_tip', [1.5, 39, -9.1], [1, 2, 1], 'face');

// ── Crin: un lomo de pelo y mechones echados hacia atrás, como si siempre le diera el viento ─
// at: de dónde nace; slope: cuánto cae hacia atrás, en grados y visto de pie; total: lo que ya lleva girado su hueso.
const lock = (bone, name, at, tall, l1, l2, slope, total, side = 0) => {
    const a = slope - total, r = a * Math.PI / 180, end = [at[0] + side * 0.4, at[1] - Math.sin(r) * (l1 - 0.7), at[2] + Math.cos(r) * (l1 - 0.7)];
    m.plate(bone, name + 'a', [at[0] - 0.5, at[1] - tall / 2, at[2]], [1, tall, l1], 'hair', { r: [a, side * 5, 0], o: at, i: 0.35, opt: { flow: 'z' } });
    m.plate(bone, name + 'b', [end[0] - 0.5, end[1] - (tall - 2) / 2, end[2]], [1, tall - 2, l2], 'hair', { r: [a + 14, side * 9, 0], o: end, i: 0.15, opt: { flow: 'z', tip: 1 } });
};
m.bone('mane_1', 'neck', [0, 20, -4.6]);
m.box('mane_1', 'mane_base_1', [-1, 19, -5.4], [2, 8, 2], 'hair', { i: 0.1, opt: { flow: 'y' } });
lock('mane_1', 'mane_1', [0.3, 21, -4.6], 5, 5, 4, 38, NECK, 1);
lock('mane_1', 'mane_2', [-0.3, 24.6, -4.6], 5, 6, 4, 30, NECK, -1);
m.bone('mane_2', 'neck_top', [0, 27, -5]);
m.box('mane_2', 'mane_base_2', [-1, 26, -5.6], [2, 9, 2], 'hair', { i: 0.15, opt: { flow: 'y' } });
lock('mane_2', 'mane_3', [0.3, 28.6, -4.8], 5, 6, 5, 24, TOP, 1);
lock('mane_2', 'mane_4', [-0.3, 32, -5], 5, 6, 5, 16, TOP, -1);
m.bone('mane_3', 'head', [0, 36.4, -7.5]);
m.box('mane_3', 'mane_base_3', [-1, 35, -8.4], [2, 3, 3], 'hair', { i: 0.2, opt: { flow: 'z' } });
lock('mane_3', 'mane_5', [0.2, 35.8, -6.4], 5, 5, 4, 8, HEAD, 1);
m.bone('forelock', 'head', [0, 37.4, -8.4]);
m.box('forelock', 'forelock_a', [-1, 37, -10.6], [2, 1, 3], 'hair', { r: [-10, 0, 0], o: [0, 37.4, -8.4], i: 0.2, opt: { flow: 'z' } });
m.box('forelock', 'forelock_b', [-2, 36.6, -10.2], [1, 1, 3], 'hair', { r: [-8, 24, 0], o: [-1, 37, -8.4], i: 0.1, opt: { flow: 'z' } });

// ── Patas de delante ─────────────────────────────────────────────────────────
m.bone('front_right_leg', 'chest', [2.8, 18, -6.8]);
m.box('front_right_leg', 'front_right_shoulder', [0.9, 13.4, -8.8], [4, 7, 5], 'fur', { r: [5, 0, 0], o: [2.8, 17, -6.5], i: 0.1 });
m.box('front_right_leg', 'front_right_forearm', [1.3, 8.4, -8.1], [3, 6, 3], 'fur', { i: 0.15 });
m.bone('front_right_shin', 'front_right_leg', [2.8, 8.6, -6.6]);
m.box('front_right_shin', 'front_right_knee', [1.3, 7.2, -8.4], [3, 2, 3], 'fur', { i: 0.05, opt: { shade: 0.06 } });
m.box('front_right_shin', 'front_right_cannon', [1.8, 2.4, -7.6], [2, 5, 2], 'fur', { i: 0.2 });
m.bone('front_right_hoof', 'front_right_shin', [2.8, 2.8, -6.6]);
m.box('front_right_hoof', 'front_right_hoof', [1.3, 0, -8.8], [3, 2, 4], 'hoof', { i: 0.1 });
m.box('front_right_hoof', 'front_right_pastern', [1.8, 1.8, -7.7], [2, 1, 3], 'fur', { i: 0.25, opt: { shade: 0.05 } });
m.plate('front_right_hoof', 'front_right_tuft_a', [3.6, 1.9, -6.8], [1, 2, 5], 'feather', { r: [-46, 16, 0], o: [4.1, 2.6, -6.8], opt: { flow: 'z', tip: 1 } });
m.plate('front_right_hoof', 'front_right_tuft_b', [3.7, 1.2, -6.6], [1, 2, 4], 'feather', { r: [-20, 20, 0], o: [4.1, 2.2, -6.8], opt: { flow: 'z', tip: 1 } });

// ── Patas de atrás ───────────────────────────────────────────────────────────
m.bone('back_right_leg', 'hips', [3, 19.5, 7]);
m.box('back_right_leg', 'back_right_thigh', [1, 12.4, 4.4], [4, 9, 6], 'fur', { r: [9, 0, 0], o: [3, 19, 7], i: 0.1, opt: { dapple: 1 } });
m.bone('back_right_shin', 'back_right_leg', [3, 12.4, 6]);
m.box('back_right_shin', 'back_right_gaskin', [1.4, 6.6, 4.7], [3, 7, 4], 'fur', { r: [-24, 0, 0], o: [3, 12.4, 6], i: 0.15 });
m.bone('back_right_foot', 'back_right_shin', [3, 7.2, 8.8]);
m.box('back_right_foot', 'back_right_hock', [1.5, 6.2, 7.6], [3, 2, 3], 'fur', { i: 0.05, opt: { shade: 0.06 } });
m.box('back_right_foot', 'back_right_cannon', [2, 2.4, 8], [2, 5, 2], 'fur', { r: [4, 0, 0], o: [3, 7, 9], i: 0.2 });
m.bone('back_right_hoof', 'back_right_foot', [3, 2.8, 8.8]);
m.box('back_right_hoof', 'back_right_hoof', [1.5, 0, 6.6], [3, 2, 4], 'hoof', { i: 0.1 });
m.box('back_right_hoof', 'back_right_pastern', [2, 1.8, 7.6], [2, 1, 3], 'fur', { i: 0.25, opt: { shade: 0.05 } });
m.plate('back_right_hoof', 'back_right_tuft_a', [3.8, 1.9, 8.6], [1, 2, 5], 'feather', { r: [-46, 16, 0], o: [4.3, 2.6, 8.6], opt: { flow: 'z', tip: 1 } });
m.plate('back_right_hoof', 'back_right_tuft_b', [3.9, 1.2, 8.8], [1, 2, 4], 'feather', { r: [-20, 20, 0], o: [4.3, 2.2, 8.6], opt: { flow: 'z', tip: 1 } });

// ── Cola: cinco tramos, gorda en medio y con la punta levantada ──────────────
m.bone('tail_1', 'hips', [0, 22.6, 10.6], [-26, 0, 0]);
m.box('tail_1', 'tail_1', [-1, 21.6, 9.8], [2, 2, 4], 'hair', { i: 0.25, opt: { flow: 'z' } });
m.bone('tail_2', 'tail_1', [0, 22.6, 13.2], [40, 0, 0]);
m.box('tail_2', 'tail_2', [-1.5, 20.8, 12.6], [3, 4, 5], 'hair', { i: 0.15, opt: { flow: 'z' } });
m.bone('tail_3', 'tail_2', [0, 22.6, 17], [32, 0, 0]);
m.box('tail_3', 'tail_3', [-2, 20, 16.2], [4, 5, 6], 'hair', { opt: { flow: 'z' } });
m.bone('tail_4', 'tail_3', [0, 22.6, 21.6], [14, 0, 0]);
m.box('tail_4', 'tail_4', [-1.5, 20.2, 20.8], [3, 5, 6], 'hair', { i: 0.2, opt: { flow: 'z', tip: 0.3 } });
m.box('tail_4', 'tail_wisp', [-1, 24, 21.4], [2, 2, 5], 'hair', { r: [-16, 0, 0], o: [0, 24.6, 21.4], opt: { flow: 'z', tip: 1 } });
m.bone('tail_5', 'tail_4', [0, 22.4, 26.2], [-24, 0, 0]);
m.box('tail_5', 'tail_5', [-1, 20.8, 25.4], [2, 4, 4], 'hair', { i: 0.15, opt: { flow: 'z', tip: 0.6 } });
m.plate('tail_5', 'tail_tip', [-0.5, 21.4, 28.8], [1, 2, 4], 'hair', { r: [-14, 0, 0], o: [0, 22, 28.8], i: 0.2, opt: { flow: 'z', tip: 1 } });

require('./alas')(m, 'chest', [3.6, 23.4, -5]);

m.mirror();

// Los sitios de donde se le sacan las piezas si algún día es presa, y de donde salen los efectos.
m.locator('head', 'parte_eye', [0, 34, -13.5]);
m.locator('chest', 'parte_core', [0, 19, -7]);
m.locator('body', 'parte_hide', [0, 23.5, 0]);
m.locator('front_right_hoof', 'parte_claw', [2.8, 1, -7]);

const used = m.pack([/^(body|chest|hips)$/, /^(neck|neck_top|head|jaw|.*_ear)$/, /^(mane|forelock|tail)/, /_right_(leg|shin|foot|hoof)$/, /_left_(leg|shin|foot|hoof)$/, /^(wing$|right_(wing|quill))/, /^left_(wing|quill)/]);
require('./cuatro_patas')(m);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
