// La forma de los hombres lobo: un lobo enorme y manso, hecho para llevar a alguien. 2,6 bloques de largo y 1,7 de alto al lomo. Lo contrario del lobo alfa: lleno, de pecho ancho y patas
// gordas, con la cabeza alta y las orejas tiesas; el alfa es flaco, va hueco y lleva la cabeza por debajo de los hombros.
// Rojizo, con el manto oscuro y las patas negras; el ceño bajo y los colmillos fuera, como pidió el autor: manso con quien lleva, con los demás no. El mechón de la frente es lo que le queda de persona.
'use strict';
const { Model } = require('./taller');
const { ramp } = require('./persona');
const m = new Model('form_wolf', [256, 192]);
m.paint = {
    fur: ['2c1713', '46251d', '64372a', '824b39', 'a06852', 'bf9079'], face: ['2f1915', '4b2920', '6a3c2e', '89513f', 'a76f59', 'c69781'],
    hair: ['140d0c', '201412', '301d19', '432a24', '5b3b33', '795449'], muzzle: ['574137', '7a5f51', '9f8270', 'bfa390', 'd9c1ae', 'efdecd'], sock: ['050505', '0b0a0a', '121111', '1a1818', '242121', '302c2b'],
    beak: ['0e0c0c', '1a1716', '2a2523', '3e3734', '5a504b', '7c706a'], skin: ramp('86574e'), bone: ramp('e6dcc6'),
    light: ['7a4210', 'c47a14', 'ffb62a', 'ffd872', 'fff3c8'], glow: ['7a4210', 'c47a14', 'ffb62a', 'ffd872', 'fff3c8'],
};
// De la plantilla valen los huesos; las piezas son suyas
const p = require('./cuerpo4')(m, { legs: 1.12, long: 0.84, wide: 1.3, deep: 1.1, limb: 1.45, feet: 'paw', neck: { long: 0.72, wide: 1.5, angles: [-30, -14, 0] }, tail: { count: 0 }, fill: false });
const [, HY, HZ] = p.at.head, [, TY, TZ] = p.at.tail, BACK = p.at.back[1], pivot = b => m.bones.find(o => o.name === b).pivot;
const dark = (shade = 0, flow = 'z') => ({ flow, shade }), tuft = (shade = 0, flow = 'down') => ({ flow, tip: 1, shade });

// ── El tronco: lleno y ancho, con el manto oscuro por el lomo y la panza clara ─
m.box('chest', 'ribs', [-6, 15, -9], [12, 11, 9], 'fur', { i: 0.1 });
m.box('chest', 'keel', [-4, 13.8, -9.4], [8, 3, 9], 'muzzle', { opt: { shade: -0.06 } });
m.box('body', 'barrel', [-5.5, 16, -1.6], [11, 10, 7], 'fur', { i: 0.05 });
m.box('body', 'belly', [-3.5, 15, -1], [7, 2, 7], 'muzzle', { opt: { shade: -0.14 } });
m.box('hips', 'loin', [-5.5, 17, 3.6], [11, 9, 7], 'fur', { i: 0.15 });
m.box('hips', 'rump', [-4.5, 18, 9], [9, 7, 2], 'fur', { i: 0.1, opt: { shade: -0.04 } });
m.box('chest', 'mantle', [-5, 23.6, -9], [10, 4, 8], 'hair', { r: [4, 0, 0], o: [0, 25, -4], i: 0.1, opt: dark() });
m.box('body', 'saddle', [-4.5, 24, -2], [9, 3, 7], 'hair', { i: 0.05, opt: dark(-0.03) });
m.box('hips', 'croup', [-4, 24, 4], [8, 3, 7], 'hair', { r: [-5, 0, 0], o: [0, 26, 5], i: 0, opt: dark(-0.05) });
// El manto cae por los lados en mechones desiguales
[['chest', -8.8, 4, 4, 4.9, 24], ['chest', -5.2, 4, 4, 4.9, 24], ['body', -1.6, 3, 7, 5.2, 6], ['body', 1, 3, 5, 5.2, 6], ['hips', 3.4, 4, 3, 4.4, 30], ['hips', 7, 4, 3, 4.2, 30]].forEach(([b, z, w, len, x, out], i) =>
    m.plate(b, `right_fringe_${i + 1}`, [x - 0.4, 26.4 - len, z], [1, len, w], 'hair', { r: [0, 0, out], o: [x, 26.4, z], opt: tuft(-0.16 + i % 2 * 0.06) }));
m.plate('body', 'right_flank', [4.4, 12.6, -0.6], [1, 5, 5], 'fur', { r: [6, 0, -8], o: [4.9, 17, 2], opt: { torn: 'down', whole: true, shade: -0.08 } });
// El pecho: un peto claro de tres pisos
m.box('chest', 'breast', [-4.5, 12.4, -12], [9, 12, 5], 'fur', { r: [-5, 0, 0], o: [0, 20, -9], i: 0.1, opt: { shade: 0.02 } });
[[8, 8, 15.4, -13.2, 0], [7, 8, 11.4, -12.6, -0.04], [5, 6, 8.8, -11.6, -0.1]].forEach(([w, h, y, z, shade], i) =>
    m.box('chest', `bib_${i + 1}`, [-w / 2, y, z], [w, h, 2], 'muzzle', { r: [-7 - i * 3, 0, 0], o: [0, y + h, z + 1], opt: { torn: 'down', whole: true, shade: shade + 0.05 } }));
m.plate('chest', 'right_bib', [4, 11.4, -12.2], [1, 12, 5], 'fur', { r: [0, 20, -5], o: [4, 22, -9], opt: { torn: 'down', whole: true, shade: -0.02 } });
m.bone('seat', 'body', [0, BACK, 0]);

// ── Cuello: gordo, con un collar de pelo por los lados y la garganta clara ───
const NZ = pivot('neck')[2], NY = pivot('neck')[1];
m.box('neck', 'neck_base', [-5, NY - 5, NZ - 4.6], [10, 11, 9], 'fur', { i: 0.1 });
m.box('neck_top', 'neck_upper', [-4.5, HY - 6.4, NZ - 4.6], [9, 9, 8], 'fur', { i: 0.05 });
m.box('neck', 'throat', [-3.5, NY - 4, NZ - 5.6], [7, 9, 2], 'muzzle', { i: 0.05, opt: { torn: 'down', whole: true, shade: -0.02 } });
m.box('neck_top', 'throat_top', [-3.5, HY - 7.6, NZ - 5.6], [7, 7, 2], 'muzzle', { opt: { torn: 'down', whole: true, shade: -0.06 } });
m.box('neck', 'right_ruff', [4, NY - 3.4, NZ - 4], [3, 9, 6], 'fur', { r: [0, 0, 9], o: [4.6, NY + 5, NZ], opt: { torn: 'down', whole: true, shade: 0.02 } });
m.box('neck_top', 'right_ruff_top', [3.6, HY - 8.4, NZ - 4], [3, 9, 6], 'fur', { r: [0, 0, 9], o: [4.2, HY, NZ], opt: { torn: 'down', whole: true, shade: 0.08 } });
m.plate('neck', 'right_ruff_low', [5.4, NY - 6.4, NZ - 2.6], [1, 9, 6], 'hair', { r: [5, 0, 10], o: [5.6, NY + 2, NZ], opt: tuft(-0.04) });
// La crin: tres bloques oscuros, de la nuca a la cruz. El último es a lo que se agarra quien va montado
const mane = (bone, up, [y, z], [w, h], lean, list) => {
    m.bone(bone, up, [0, y, z]);
    m.box(bone, bone, [-w / 2, y - h + 1, z - 1], [w, h, 3], 'hair', { r: [lean, 0, 0], o: [0, y, z], i: 0.1, opt: { ...dark(-0.02, 'down') } });
    list.forEach(([x, len, out, turn], i) => m.plate(bone, `${bone}_${'abcd'[i]}`, [x - 2, y - len + 1, z + 1.6], [4, len, 1], 'hair', { r: [lean - out, turn, 0], o: [x, y + 1, z + 1], opt: tuft(-0.08 + i * 0.05) }));
};
mane('mane_1', 'neck_top', [HY + 2.6, NZ + 2.6], [7, 8], -4, [[0, 10, 14, 0], [2.4, 8, 8, 14], [-2.4, 9, 8, -14]]);
mane('mane_2', 'neck', [NY + 5.4, NZ + 3.4], [8, 8], -6, [[0, 10, 16, 0], [2.8, 8, 10, 16], [-2.8, 7, 10, -16]]);
m.bone('mane_3', 'chest', [0, BACK - 0.4, -8.6]);
[[0, 7, 26, 0], [2.6, 6, 18, 14], [-2.6, 7, 20, -12], [0.6, 5, 38, 4]].forEach(([x, len, lift, turn], i) =>
    m.plate('mane_3', `mane_3_${'abcd'[i]}`, [x - 2, BACK - 0.4 - i * 0.1, -8.8 + i * 0.5], [4, 1, len], 'hair', { r: [-lift, turn, 0], o: [x, BACK, -8.6], opt: tuft(-0.04 + i * 0.04, 'z') }));

// ── La cabeza: frente ancha, mejillas claras, un escalón y el hocico corto ───
m.box('head', 'skull', [-4.5, HY - 1.4, HZ - 5.6], [9, 7, 7], 'face', { i: 0.05 });
m.box('head', 'crown', [-3.5, HY + 4, HZ - 5], [7, 2, 6], 'hair', { i: 0.1, opt: dark(0.02) });
m.box('head', 'brow', [-3.5, HY + 3, HZ - 7], [7, 3, 2], 'hair', { i: 0, opt: dark(0, 'y') });
m.box('head', 'blaze', [-1, HY + 1, HZ - 7.4], [2, 5, 1], 'hair', { i: 0.05, opt: dark(-0.06, 'y') });
// El ceño: dos cejas gordas que caen hacia el hocico y se comen la esquina del ojo, y el morro arrugado. Con esto pone cara de pocos amigos
m.box('head', 'right_frown', [1, HY + 2.5, HZ - 7.6], [4, 2, 2], 'hair', { r: [0, 0, 19], o: [3, HY + 3, HZ - 7], i: 0.05, opt: dark(-0.1, 'y') });
[[-7.9, 1.15], [-9.3, 0.95]].forEach(([z, y], i) => m.box('head', `wrinkle_${i + 1}`, [-2, HY + y, HZ + z], [4, 1, 1], 'face', { r: [18, 0, 0], o: [0, HY + y, HZ + z], i: 0.12 - i * 0.05, opt: { shade: -0.22 } }));
m.box('head', 'right_mask', [1.4, HY - 1.8, HZ - 7], [4, 3, 3], 'muzzle', { i: -0.05, opt: { shade: 0.04 } });
m.box('head', 'bridge', [-2, HY - 0.2, HZ - 10.6], [4, 2, 6], 'face', { i: 0.05, opt: { shade: -0.06 } });
m.box('head', 'snout', [-2.5, HY - 1.8, HZ - 10.2], [5, 2, 6], 'muzzle', { i: 0, opt: { shade: 0.08 } });
m.box('head', 'nose', [-1.5, HY + 0.2, HZ - 11.5], [3, 2, 2], 'beak', { i: -0.15 });
m.box('head', 'right_fang', [1.35, HY - 3.5, HZ - 9.9], [1, 2, 1], 'bone', { i: -0.12, opt: { tip: 1 } });
m.flat('head', 'right_tooth', [1.5, HY - 2.5, HZ - 7.8], [1, 1, 1], 'bone', { i: -0.2 });
// El ojo, y un párpado que espera metido en la ceja
m.flat('head', 'right_rim', [1.5, HY + 0.7, HZ - 6.1], [3, 3, 1], 'beak', { i: -0.1 });
m.box('head', 'right_eye', [2.1, HY + 1, HZ - 6.4], [2, 2, 1], 'light', { i: 0.05, opt: { glow: true, shade: -0.22 } });
m.flat('head', 'right_pupil', [2.3, HY + 1.2, HZ - 6.7], [1, 1, 1], 'beak', { i: 0 });
m.bone('right_lid', 'head', [3, HY + 4, HZ - 6]);
m.box('right_lid', 'right_lid', [1.5, HY + 3.1, HZ - 6.85], [3, 3, 1], 'face', { i: 0.05, opt: { shade: -0.1 } });
// Mejillas de pelo, en dos capas
m.plate('head', 'right_cheek', [4, HY - 4.4, HZ - 4.6], [1, 9, 5], 'fur', { r: [0, 20, -13], o: [4.4, HY + 3, HZ - 2], opt: { torn: 'down', whole: true, shade: -0.02 } });
m.plate('head', 'right_cheek_low', [3.4, HY - 5, HZ - 6], [1, 7, 4], 'muzzle', { r: [0, 30, -12], o: [3.9, HY + 1, HZ - 5], opt: { torn: 'down', whole: true, shade: 0.02 } });
pivot('jaw').splice(0, 3, 0, HY - 1.6, HZ - 4.4);
m.box('jaw', 'jaw', [-2, HY - 3.2, HZ - 9.4], [4, 2, 6], 'muzzle', { i: -0.1, opt: { shade: -0.04 } });
m.box('jaw', 'tongue', [-1, HY - 2, HZ - 8.8], [2, 1, 5], 'skin', { i: -0.1 });
m.plate('jaw', 'chin', [-1.5, HY - 5, HZ - 7.6], [3, 2, 1], 'muzzle', { r: [-14, 0, 0], o: [0, HY - 3, HZ - 8], opt: { torn: 'down', whole: true } });
// Las orejas: anchas, en tres pisos, con el hueco claro delante
Object.assign(m.bones.find(b => b.name === 'right_ear'), { pivot: [2.8, HY + 5, HZ - 1.6], rot: [12, -20, -16] });
m.box('right_ear', 'right_ear_low', [0.6, HY + 4.4, HZ - 3], [5, 4, 3], 'face', { i: 0, opt: { shade: -0.06 } });
m.box('right_ear', 'right_ear_mid', [1.4, HY + 8, HZ - 2.7], [4, 3, 2], 'face', { i: -0.05, opt: { shade: -0.1 } });
m.box('right_ear', 'right_ear_tip', [2.4, HY + 10.4, HZ - 2.5], [2, 2, 2], 'hair', { i: -0.15, opt: dark(0, 'y') });
m.box('right_ear', 'right_ear_in', [1.6, HY + 5, HZ - 3.5], [3, 5, 1], 'skin', { i: -0.1 });
m.plate('right_ear', 'right_ear_fluff', [1, HY + 4.6, HZ - 3.8], [2, 4, 1], 'muzzle', { r: [0, 0, -10], o: [2, HY + 5, HZ - 3], opt: { flow: 'y', tip: 1 } });
// El mechón de la frente
m.bone('forelock', 'head', [0.4, HY + 6, HZ - 5]);
[[-0.4, 4, -20, 10], [1.7, 3, -14, -20], [-2.2, 3, -12, 30]].forEach(([x, len, out, roll], i) =>
    m.plate('forelock', `forelock_${i + 1}`, [x - 1, HY + 6.8 - len, HZ - 7.9 - i * 0.05], [2, len, 1], 'hair', { r: [out * 0.5, 0, roll], o: [x, HY + 6.4, HZ - 6.4], opt: tuft(0.06 + i * 0.05) }));

// ── Las patas: gordas, negras de media caña para abajo y con los dedos sueltos ─────────────
const paw = (bone, name, x, z) => {
    m.box(bone, name + '_paw', [x - 2.5, 0.4, z - 3.2], [5, 3, 6], 'fur', { i: 0, opt: { paint: 'sock', shade: -0.06 } });
    [-1.75, 0, 1.75].forEach((dx, i) => {
        m.box(bone, `${name}_toe_${i + 1}`, [x + dx - 1, 0, z - 4.6 - (i === 1 ? 0.5 : 0)], [2, 2, 3], 'fur', { i: -0.1, opt: { paint: 'sock', shade: 0.06 } });
        m.flat(bone, `${name}_claw_${i + 1}`, [x + dx - 0.5, 0, z - 5.3 - (i === 1 ? 0.5 : 0)], [1, 1, 1], 'beak', { i: -0.1 });
    });
};
const [fx, , fz] = pivot('front_right_hoof'), [bx, , bz] = pivot('back_right_hoof');
m.box('front_right_leg', 'front_right_shoulder', [fx - 2.6, 14, fz - 3.6], [6, 10, 7], 'fur', { i: 0.1, opt: { shade: 0.02 } });
m.box('front_right_leg', 'front_right_forearm', [fx - 2, 7.4, fz - 2.2], [4, 8, 5], 'fur', { i: 0.15 });
m.plate('front_right_leg', 'front_right_elbow', [fx - 1.5, 8.6, fz + 2.6], [3, 7, 1], 'fur', { r: [-9, 0, 0], o: [fx, 15, fz + 3], opt: { torn: 'down', whole: true, shade: -0.1 } });
m.box('front_right_shin', 'front_right_cannon', [fx - 2, 2.4, fz - 2], [4, 8, 4], 'fur', { i: -0.05, opt: { paint: 'sock', shade: -0.04 } });
paw('front_right_hoof', 'front_right', fx, fz);
const HX = pivot('back_right_leg')[0], HK = pivot('back_right_shin'), HF = pivot('back_right_foot');
m.box('back_right_leg', 'back_right_thigh', [HX - 3, 15, 2], [6, 9, 9], 'fur', { r: [7, 0, 0], o: [HX, 20, 6], i: 0.1, opt: { shade: 0.02 } });
m.box('back_right_leg', 'back_right_knee', [HX - 2.5, 11.6, 2], [5, 6, 7], 'fur', { r: [-8, 0, 0], o: [HX, 15, 5], i: 0.05 });
m.plate('back_right_leg', 'back_right_breech', [HX - 2, 11.4, 10.4], [4, 10, 1], 'muzzle', { r: [-10, 0, 0], o: [HX, 21, 11], opt: { torn: 'down', whole: true, shade: -0.12 } });
m.box('back_right_shin', 'back_right_gaskin', [HX - 2, HF[1] - 1, HK[2] - 2.2], [4, 8, 5], 'fur', { r: [-24, 0, 0], o: [HX, HK[1], HK[2]], i: 0.1 });
m.box('back_right_foot', 'back_right_hock', [HX - 2, HF[1] - 1.4, HF[2] - 1.8], [4, 3, 4], 'fur', { i: 0, opt: { paint: 'sock', shade: 0 } });
m.box('back_right_foot', 'back_right_cannon', [HX - 2, 2.2, HF[2] - 1.8], [4, 6, 4], 'fur', { i: -0.1, opt: { paint: 'sock', shade: -0.04 } });
paw('back_right_hoof', 'back_right', bx, bz);

// ── La cola: una brocha gorda y alzada, con la punta negra, como las patas. El alfa la lleva caída ─
require('./tramos').chain(m, { name: 'tail', parent: 'hips', from: [0, TY + 0.2, TZ + 0.8], toward: [0, 0, 1], count: 4, len: [3, 4, 6, 4], thick: [4, 6, 7, 5], turn: [[-24, 0, 0], [-28, 0, 0], [-16, 0, 0], [0, 0, 0]], mat: 'hair' });
Object.assign(m.cubes.find(c => c.name === 'tail_4'), { mat: 'hair', opt: { flow: 'z', paint: 'sock', shade: 0.04 } });
m.cubes.find(c => c.name === 'tail_2').mat = 'fur';
[['tail_2', 2.6, 5, 12], ['tail_3', 3.1, 7, 10]].forEach(([b, r, len, out]) => { const [, y, z] = pivot(b); [[0, r, 0], [r, 0, 90], [-r, 0, -90], [0, -r, 180]].forEach(([x, dy, roll], i) =>
    m.plate(b, `${b}_lock_${i + 1}`, [-2, y + r - 0.6, z + 1], [4, 1, len], i === 3 ? 'muzzle' : 'hair', { r: [-out, 0, -roll], o: [0, y, z], opt: i === 3 ? { shade: -0.14 } : tuft(-0.06 + i * 0.03, 'z') })); });
m.mirror();
m.pack([/./]);
require('./form_wolf_mueve')(m);
m.save(process.argv[2]);
