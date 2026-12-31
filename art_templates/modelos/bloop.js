// El Bloop suelto: una mole callada. La boca le parte medio cuerpo, con la mandíbula por delante del morro y los dientes por fuera, como quien aprieta
// para no hacer ruido. Dos aletas por orejas, que gira para escuchar y con las que se las tapa, y dos remos con los que se arrastra. Dentro, el sonido que
// se ha tragado: tres aros en la garganta. En la cola lleva una campana sin badajo.
'use strict';
const { Model, wave } = require('./taller');
const { both, keys, ramp } = require('./gestos');
const s = require('./serpiente'), ring = require('./tentaculos');
const m = new Model('bloop', [224, 176]);
const HIDE = (shade, o = {}) => ({ shade, ...o }), PIVOT = [0, 3, 17], JOINT = [0, 8, 9]; // el cuerpo se levanta desde atrás; la boca, desde el fondo
const TAPER = 5, edge = z => 10.2 - (8 - z) * 0.087; // la boca se estrecha hacia delante

m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', PIVOT);
m.box('body', 'trunk', [-10, 3, 6], [20, 14, 9], 'whale', { i: 0.1, sheet: 'torso', opt: HIDE(-0.26) });
m.box('body', 'hump', [-7, 15.4, 6.4], [14, 4, 9], 'whale', { r: [-6, 0, 0], o: [0, 17, 11], sheet: 'torso', opt: HIDE(-0.32) });
m.box('body', 'rump', [-8, 3.6, 13], [16, 12, 6], 'whale', { r: [6, 0, 0], o: [0, 9, 13], i: 0.05, sheet: 'torso', opt: HIDE(-0.3) });
m.box('body', 'right_flank', [8.6, 4, 7.4], [3, 9, 7], 'whale', { r: [0, 0, -8], o: [9, 9, 11], sheet: 'torso', opt: HIDE(-0.18) });
m.bone('belly', 'body', [0, 4, 12]);
m.box('belly', 'belly', [-8, 1, 7], [16, 3, 11], 'pleat', { i: 0.1, sheet: 'torso' });

// ── Por dentro: el fondo negro y los tres aros, que salen de la boca cuando suelta lo que guarda ─
m.bone('gullet', 'body', [0, 9, 6]);
m.plate('gullet', 'gullet', [-8, 3.4, 5.6], [16, 12, 1], 'maw', { sheet: 'mouth' });
[[12, 5], [8, 4.4], [4, 3.8]].forEach(([w, z], i) => {
    m.bone(`ring_${i + 1}`, 'gullet', [0, 9.2, z + 0.5]);
    m.plate(`ring_${i + 1}`, `ring_${i + 1}`, [-w / 2, 9.2 - w / 2, z], [w, w, 1], 'sonar', { i: -0.3, sheet: 'mouth', opt: { rings: i === 2 ? [[0, 0.3], [0.62, 0.98]] : [[0.78 - i * 0.06, 0.98]] } });
});

// ── La mandíbula: más ancha y más larga que el morro ─────────────────────────
m.bone('jaw', 'body', JOINT);
m.box('jaw', 'jaw_floor', [-9, 4, -13], [18, 2, 21], 'maw', { opt: { shade: 0.1 } });
m.box('jaw', 'right_gum', [7, 3, -12], [4, 4, 20], 'whale', { r: [0, TAPER, 0], o: [9, 5, 8], i: 0.1, opt: HIDE(-0.06) });
m.box('jaw', 'chin', [-7, 3, -16], [14, 4, 5], 'whale', { i: 0.15, opt: HIDE(-0.02) });
m.box('jaw', 'right_chin', [4.6, 3, -15.4], [5, 4, 5], 'whale', { r: [0, 38, 0], o: [7, 5, -12.8], i: 0.05, opt: HIDE(-0.05) });
m.box('jaw', 'tongue', [-5, 5.4, -9], [10, 1, 14], 'maw', { i: 0.2, sheet: 'mouth', opt: { shade: 0.16 } });
m.bone('throat', 'jaw', [0, 3.6, -2]);
m.box('throat', 'throat', [-9, 1, -12], [18, 3, 18], 'pleat', { i: 0.12, sheet: 'jaw', opt: { shade: 0.04 } });
m.box('throat', 'throat_front', [-7, 1, -15.4], [14, 3, 4], 'pleat', { r: [-8, 0, 0], o: [0, 3, -12], i: 0.05, sheet: 'jaw', opt: { shade: 0.06 } });

// Los dientes de abajo, por fuera del labio: ninguno mide lo mismo. [z, alto, grueso, hacia fuera]
const FANG = (bone, name, at, tall, thick, r) => {
    m.box(bone, name, [at[0] - thick / 2, at[1] - 1, at[2] - thick / 2], [thick, thick > 1 ? tall - 1 : tall + 1, thick], 'beak', { r, o: at, i: thick > 1 ? -0.1 : 0, sheet: 'teeth', opt: { shade: 0.2 } });
    if (thick > 1) m.box(bone, name + '_tip', [at[0] - 0.5, at[1] + tall - 2.4, at[2] - 0.5], [1, 3, 1], 'beak', { r, o: at, i: 0.05, sheet: 'teeth', opt: { shade: 0.32 } });
};
[[-11.4, 7, 2, -7], [-8, 3, 1, -10], [-5.2, 5, 1, -5], [-2, 7, 2, -9], [1.4, 3, 1, -12]].forEach(([z, tall, thick, out], i) => FANG('jaw', `right_fang_${i + 1}`, [edge(z) + 0.5, 7.6, z], tall, thick, [i % 2 ? 5 : -4, TAPER, out]));
[[1.6, 4, 1, 3], [4.6, 6, 2, -4]].forEach(([x, tall, thick, out], i) => FANG('jaw', `right_tusk_${i + 1}`, [x, 7.4, -15.3], tall, thick, [4, 0, out]));

// ── De los ojos para arriba ──────────────────────────────────────────────────
m.bone('head', 'body', JOINT);
m.box('head', 'skull', [-9, 8, -10], [18, 8, 19], 'whale', { i: 0.15, opt: HIDE(-0.28) });
m.box('head', 'snout', [-7, 8.2, -14], [14, 6, 6], 'whale', { i: 0.05, opt: HIDE(-0.22) });
m.box('head', 'forehead', [-6, 13.4, -13], [12, 4, 9], 'whale', { r: [-20, 0, 0], o: [0, 16, -7], i: 0.05, opt: HIDE(-0.27) });
m.box('head', 'crown', [-7, 15, -7], [14, 4, 14], 'whale', { r: [3, 0, 0], o: [0, 16, 0], opt: HIDE(-0.34) });
m.box('head', 'right_lip', [8, 7.8, -11], [2, 2, 18], 'whale', { r: [0, TAPER, 0], o: [9, 8, 8], i: 0.1, opt: HIDE(0.06) });
m.box('head', 'upper_lip', [-7, 7.8, -14.6], [14, 2, 2], 'whale', { i: 0.05, opt: HIDE(0.08) });
m.box('head', 'right_cheek', [8, 7.9, -3], [4, 8, 12], 'whale', { r: [0, -5, 6], o: [9, 11, 6], i: 0.05, opt: HIDE(-0.24) });
m.plate('head', 'palate', [-8, 7.2, -13], [16, 1, 20], 'maw', { i: 0.05, sheet: 'mouth', opt: { shade: 0.05 } });
[[-12, 3], [-8.6, 2], [-5, 3], [-1.6, 2]].forEach(([z, tall], i) => m.box('head', `right_upper_${i + 1}`, [edge(z) - 3, 7.8 - tall, z], [1, tall, 1], 'beak', { r: [i % 2 ? 6 : -4, 0, 5], o: [edge(z) - 2.5, 7.6, z + 0.5], sheet: 'teeth', opt: { shade: 0.12 } }));
m.box('head', 'right_orbit', [6.4, 10, -11.6], [4, 5, 7], 'whale', { r: [0, 24, 0], o: [8, 13, -8], i: 0.15, opt: HIDE(-0.12) });
m.bone('right_lid', 'head', [9, 15, -8]);
m.box('right_lid', 'right_lid', [6.1, 13.6, -11.9], [5, 2, 7], 'whale', { r: [0, 24, 0], o: [8, 13, -8], i: 0.1, opt: HIDE(-0.36) });
[[0, 18.4, -5.4, 3], [0, 18.9, -0.6, 4], [0, 19, 4.4, 3]].forEach(([, y, z, w], i) => m.box('head', `knuckle_${i + 1}`, [-w / 2, y - 0.6, z - 1.5], [w, 2, 3], 'whale', { r: [4, 0, 0], o: [0, y, z], sheet: 'head', opt: HIDE(-0.1) }));
// El tímpano, como el de una rana, y la oreja que lo tapa
m.box('head', 'right_drum', [11.6, 9, 1.4], [1, 5, 5], 'whale', { r: [0, -5, 6], o: [9, 11, 6], opt: HIDE(-0.1) });
const EAR = [12.6, 15, 4.4];
m.bone('right_ear', 'head', EAR, [0, -30, 34]);
m.box('right_ear', 'right_ear_root', [9.6, 14, 2.4], [6, 2, 4], 'whale', { i: 0.05, sheet: 'fin', opt: HIDE(-0.2) });
m.plate('right_ear', 'right_ear_web', [13.4, 14.5, 0.9], [5, 1, 7], 'skin', { sheet: 'fin', opt: { shade: 0.1 } });
m.bone('right_ear_tip', 'right_ear', [17.4, 15, 4.4]);
[[32, 8, -2.2], [11, 11, -0.8], [-11, 11, 0.8], [-32, 8, 2.2]].forEach(([yaw, len, dz], i) => {
    m.box('right_ear_tip', `right_ray_${i + 1}`, [16.4, 14.5, 3.9 + dz], [len, 1, 1], 'beak', { r: [0, yaw, 0], o: [17.4, 15, 4.4 + dz], i: -0.12, sheet: 'fin', opt: { shade: 0.02 } });
    if (i < 3) m.plate('right_ear_tip', `right_web_${i + 1}`, [16.6, 14.5, 2.2 + dz + 0.7], [[9, 10, 8][i], 1, 4], 'skin', { r: [0, yaw - 11, 0], o: [17.4, 15, 4.4 + dz + 0.7], i: -0.2 + i * 0.03, sheet: 'fin', opt: { shade: 0.14 } });
});

// ── Los remos ────────────────────────────────────────────────────────────────
const LEN = [5, 6, 6, 6], SHAPE = [[24, 6], [-24, 0], [-46, -6]], CURL = [[0, -22]], FOOT = [19, 1.5, 2], AT = [8.6, 6.4, 8.6], arms = {};
for (const side of ['right', 'left']) { const k = side === 'right' ? 1 : -1; arms[side] = ring.arm({ name: `${side}_flipper`, yaw: 76, at: [AT[0] * k, AT[1], AT[2]], len: LEN, shape: SHAPE, curl: CURL, foot: [FOOT[0] * k, FOOT[1], FOOT[2]], pivot: PIVOT, hold: 3 }); }
m.bone('right_flipper_root', 'body', AT, [0, -76, 0]);
s.build(m, { name: 'right_flipper', parent: 'right_flipper_root', from: AT, sign: -1, len: i => LEN[i], rest: arms.right.rest, draw: (i, bone, [x, y, z], L) => {
    if (i === 3) { // la pala: tres dedos con su piel
        m.box(bone, bone, [x - 3, y - 0.5, z - 3], [6, 1, 4], 'whale', { i: 0.3, sheet: 'flipper', opt: HIDE(-0.02) });
        [[-2.2, 14, 5], [0, 0, 6], [2.2, -14, 5]].forEach(([dx, yaw, len], j) => m.plate(bone, `${bone}_toe_${j + 1}`, [x + dx - 1, y - 0.5, z - 2 - len], [2, 1, len], 'skin', { r: [0, yaw, 0], o: [x + dx, y, z - 2], i: 0.05 + j * 0.03, sheet: 'flipper', opt: { shade: 0.12 } }));
        return;
    }
    const [w, h] = [[6, 5], [7, 4], [7, 3]][i];
    m.box(bone, bone, [x - w / 2, y - h / 2, z - L - 1], [w, h, L + 2], 'whale', { i: i % 2 ? 0 : 0.1, sheet: 'flipper', opt: HIDE(-0.24 + i * 0.07) });
} });

// ── La cola: levantada, como la de una ballena, con la campana atada ─────────
const TAIL = [[6, 0], [28, 0], [54, 0], [66, 0]], WIDE = [13, 10, 7, 5], TALL = [10, 8, 6, 4], TLEN = [7, 6, 6, 5];
const tail = s.build(m, { name: 'tail', parent: 'body', from: [0, 9.6, 17], sign: 1, len: i => TLEN[i], rest: TAIL, draw: (i, bone, [, y, z], L) => {
    m.box(bone, bone, [-WIDE[i] / 2, y - TALL[i] / 2, z - 1.4], [WIDE[i], TALL[i], L + 3], 'whale', { i: i % 2 ? 0 : 0.1, sheet: 'tail', opt: HIDE(-0.3 + i * 0.03) });
    if (i < 3) m.box(bone, bone + '_under', [-WIDE[i] / 2 + 2, y - TALL[i] / 2 - 0.4, z - 0.6], [WIDE[i] - 4, 1, L + 1], 'pleat', { i: 0.05, sheet: 'tail', opt: { shade: -0.06 } });
    if (i < 3) m.box(bone, bone + '_knuckle', [-1.5, y + TALL[i] / 2 - 0.6, z + 1.6], [3, 2, 3], 'whale', { i: -0.1 * i, sheet: 'tail', opt: HIDE(-0.1) });
} });
m.bone('right_fluke', 'tail_4', [0.6, 9.6, tail.end[2] + 0.4], [-16, 0, 0]);
let fx = -0.6, fz = tail.end[2] - 0.8; // el borde de delante, tramo a tramo: se va echando atrás y estrechando, como media luna
[[7, 7, 8], [6, 6, 24], [5, 4, 42], [4, 2, 62]].forEach(([w, d, back], i) => {
    m.plate('right_fluke', `right_fluke_${i + 1}`, [fx - 0.6, 9.1, fz], [w + 1, 1, d], 'whale', { r: [0, -back, 0], o: [fx, 9.6, fz], i: i * 0.04, sheet: 'tail', opt: HIDE(-0.18 + i * 0.1) });
    fx += w * Math.cos(back * Math.PI / 180); fz += w * Math.sin(back * Math.PI / 180);
});
m.mirror();
const T3 = m.bones.find(b => b.name === 'tail_3').pivot;
m.box('tail_3', 'rope', [-3.5, T3[1] - 3, T3[2] + 1], [7, 6, 2], 'hair', { i: 0.3, sheet: 'loot', opt: { shade: -0.2 } });
m.bone('bell', 'tail_3', [-4.2, T3[1], T3[2] + 2], [54, 0, 14]);
m.box('bell', 'bell_loop', [-4.7, T3[1] - 2, T3[2] + 1.5], [1, 3, 1], 'hair', { sheet: 'loot', opt: { shade: -0.1 } });
m.box('bell', 'bell', [-5.7, T3[1] - 5, T3[2] + 0.5], [3, 3, 3], 'gold', { sheet: 'loot', opt: { shade: -0.06 } });
m.box('bell', 'bell_rim', [-6.2, T3[1] - 6, T3[2]], [4, 1, 4], 'gold', { i: 0.05, sheet: 'loot', opt: { shade: 0 } });

m.locator('head', 'parte_eye', [9.4, 12.8, -10.6]);
m.locator('body', 'parte_core', [0, 9, 6]);
m.locator('head', 'parte_hide', [0, 19, 0]);
m.locator('jaw', 'parte_fang', [edge(-11.4) + 0.5, 12, -11.4]);

const used = m.pack([/^(head|right_lid|left_lid)$/, /^jaw$/, /^torso$/, /^mouth$/, /^tail$/, /flipper/, /fin/, /^teeth$/, /^loot$/]);
require('./bloop_mueve')(m, { both, keys, ramp, wave }, s, arms, { TAIL, PIVOT, CURL });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
