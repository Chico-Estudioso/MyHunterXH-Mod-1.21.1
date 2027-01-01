// La forma de los hombres lobo: un lobo enorme y manso, hecho para llevar a alguien. 2,6 bloques de largo y 1,7 de alto al lomo. Lo contrario del lobo alfa: lleno, de pecho ancho y patas
// gordas, con la cabeza alta y las orejas tiesas; el alfa es flaco, va hueco y lleva la cabeza por debajo de los hombros.
'use strict';
const { Model } = require('./taller');
const { ramp } = require('./persona');
const m = new Model('form_wolf', [192, 160]);
m.paint = { fur: ramp('6a5e56'), face: ramp('7a6c62'), muzzle: ramp('b0a294'), hair: ramp('574c48'), beak: ramp('242022'), hoof: ramp('3a3434'), light: ramp('f0b83c'), glow: ramp('f0b83c') };
const p = require('./cuerpo4')(m, { legs: 1.12, long: 0.84, wide: 1.3, deep: 1.1, limb: 1.45, feet: 'paw', neck: { long: 0.72, wide: 1.5, angles: [-30, -14, 0] }, tail: { count: 0 } });
const MINE = ['skull', 'bridge', 'jaw', 'right_ear', 'neck_base', 'neck_upper']; // de la plantilla valen los huesos; la cabeza y el cuello son suyos
m.cubes = m.cubes.filter(c => !MINE.includes(c.name));
const [, HY, HZ] = p.at.head, [, TY, TZ] = p.at.tail;
// La cabeza: frente ancha, un escalón y el hocico corto. Con el hocico largo parecía un caballo
m.box('head', 'skull', [-4, HY - 1.6, HZ - 5.6], [8, 7, 7], 'face', { i: 0.1 });
m.box('head', 'brow', [-3, HY + 2.2, HZ - 7.4], [6, 3, 3], 'face', { i: 0.05, opt: { shade: 0.05 } });
m.box('head', 'bridge', [-2, HY - 0.4, HZ - 11], [4, 3, 6], 'face', { i: 0.15, opt: { shade: 0.03 } });
m.box('head', 'nose', [-1, HY + 1.4, HZ - 11.8], [2, 1, 1], 'beak', { i: 0.25 });
m.bones.find(b => b.name === 'jaw').pivot = [0, HY - 1, HZ - 4];
m.box('jaw', 'jaw', [-1.5, HY - 2, HZ - 10.2], [3, 2, 7], 'muzzle', { i: 0.1 });
const EAR = m.bones.find(b => b.name === 'right_ear'); EAR.pivot = [2.6, HY + 4.8, HZ - 1.4]; EAR.rot = [4, -16, -14];
m.box('right_ear', 'right_ear_low', [0.8, HY + 4.2, HZ - 2.8], [4, 3, 3], 'face', { i: 0 });
m.box('right_ear', 'right_ear_mid', [1.2, HY + 6.8, HZ - 2.4], [3, 3, 2], 'face', { i: -0.15 });
m.box('right_ear', 'right_ear_tip', [1.8, HY + 9.2, HZ - 1.9], [2, 2, 1], 'face', { i: 0.1 });
m.plate('head', 'right_cheek', [3.6, HY - 4, HZ - 3], [1, 7, 5], 'hair', { r: [0, 22, -16], o: [4, HY + 2, HZ - 1], opt: { flow: 'y', tip: 1, shade: 0.06 } });
// El collar: un cuello gordo y pelo alrededor, que cae por el pecho
const NZ = m.bones.find(b => b.name === 'neck').pivot[2];
m.box('neck', 'neck_base', [-5, p.at.back[1] - 8, NZ - 4.5], [10, 10, 9], 'hair', { i: 0.1, opt: { shade: -0.02 } });
m.box('neck_top', 'neck_upper', [-4.5, HY - 6, NZ - 4.6], [9, 8, 8], 'hair', { i: 0.05, opt: { shade: 0.02 } });
m.box('chest', 'withers', [-5.5, 20, -10.6], [11, 7, 9], 'fur', { r: [5, 0, 0], o: [0, 24, -6], i: 0.1, opt: { shade: -0.05 } });
m.box('chest', 'breast', [-4.5, 11.4, -12], [9, 11, 6], 'fur', { r: [-4, 0, 0], o: [0, 20, -9], i: 0.1, opt: { shade: 0.06 } });
m.plate('chest', 'bib', [-3.5, 10, -12.8], [7, 11, 1], 'hair', { r: [-6, 0, 0], o: [0, 20, -12], opt: { flow: 'y', tip: 1, shade: 0.1 } });
m.plate('chest', 'right_bib', [3.4, 10.6, -12], [1, 11, 6], 'hair', { r: [0, 18, -4], o: [4, 20, -9], opt: { flow: 'y', tip: 1, shade: 0.04 } });
m.bone('seat', 'body', [0, p.at.back[1], 0]);
// La cola: una brocha gorda y alzada. Con ella en alto se ve que es manso; el alfa la lleva caída
require('./tramos').chain(m, { name: 'tail', parent: 'hips', from: [0, TY + 0.4, TZ - 0.2], toward: [0, 0, 1], count: 4, len: [3, 4, 5, 3], thick: [3, 5, 6, 4], turn: [[-20, 0, 0], [-26, 0, 0], [-14, 0, 0], [0, 0, 0]], mat: 'hair' });
m.mirror();
m.pack([/./]);
m.animations.silueta = { length: 1, loop: true, bones: { tail_1: { rotation: [[0, [4, 0, 0]]] } } };
m.save(process.argv[2]);
