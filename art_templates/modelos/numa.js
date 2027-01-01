// Numa, la que mira. Vive en el lago de arriba, boca abajo, y cuando baja se trae un trozo: un cerco de prismarina con agua dentro, que no se cae. De ese agua le
// sale la cola, y de ahí cuelga ella, agarrada al borde con dos brazos larguísimos para no caerse a un cielo que no es el suyo. La cabeza es un ojo, uno solo, y va
// guardada en un párpado de ocho hojas con sus pestañas de hueso. En cada hoja hay una cara: las de quienes se asomaron.
//
// Va al doble en el juego. Mide 8 bloques aquí y 16 allí, y todo queda por encima de tu cabeza.
'use strict';
const { Model, wave } = require('./taller');
const { both, keys } = require('./gestos');
const m = new Model('numa', [256, 352]);
const RAD = Math.PI / 180, sin = a => Math.sin(a * RAD), cos = a => Math.cos(a * RAD);
m.paint = {
    rock: ['06181b', '0d2d30', '184a49', '2d6f67', '55988a', '9fcfb4'],
    scale: ['061822', '0b303f', '155163', '2a7d88', '5cadaa', 'b4e2cf'],
    skin: ['16202e', '2f4056', '567087', '88a3b3', 'bdd2d6', 'eaf5f1'],
    lid: ['0f1024', '1c2046', '313a6c', '505e97', '8493bf', 'c6d0de'],
    bone: ['20251f', '4b5346', '808974', 'aeb79d', 'd6dbc2', 'f6f6e4'],
    bisque: ['242a35', '505c68', '88959b', 'bac4c2', 'e3e8df', 'fcfcf4'],
    gold: ['2c190a', '5e3a13', '96661f', 'c4902f', 'e8c266'],
    hair: ['030d0d', '081f1e', '103632', '1d554a', '3c8069'],
    water: ['05202e', '0a3c50', '14647a', '2b98a3', '7ed6cc', 'e2fbf1'],
    glow: ['0b4a63', '1795ad', '4fd8dd', 'b4f7ef', 'ffffff'],
};

const TOP = 113, HAND = [18, 111, 0], SHOULDER = [7.5, 84, 0];
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, TOP + 3, 0]); // todo cuelga del agua

// ── El trozo de lago: un cerco de ocho lados y el agua dentro ────────────────
for (let k = 0; k < 8; k++) {
    const yaw = k * 45, C = [0, 0, 0], big = k % 2 === 0;
    m.box('body', `rim_${k + 1}`, [-8, TOP, -20.5], [16, 5, 5], 'rock', { r: [0, yaw, 0], o: C, i: big ? 0 : -0.12, sheet: 'rim', opt: { shade: big ? 0 : -0.05 } });
    m.box('body', `rim_top_${k + 1}`, [-7, TOP + 4.4, -21.5], [14, 2, 7], 'rock', { r: [0, yaw, 0], o: C, i: big ? 0 : -0.1, sheet: 'rim', opt: { shade: 0.1 } });
    if (big) m.box('body', `rim_seal_${k + 1}`, [-2, TOP - 1, -21.4], [4, 6, 2], 'gold', { r: [0, yaw, 0], o: C, sheet: 'rim' });
    else m.box('body', `rim_pearl_${k + 1}`, [-1.5, TOP - 2, -19.5], [3, 3, 3], 'bisque', { r: [0, yaw, 0], o: C, sheet: 'rim', opt: { shade: 0.05 } });
}
m.plate('body', 'water_1', [-15, TOP + 1.6, -15], [30, 1, 30], 'water', { sheet: 'water', opt: { shade: 0.02 } });
m.plate('body', 'water_2', [-15, TOP + 1.4, -15], [30, 1, 30], 'water', { r: [0, 45, 0], o: [0, 0, 0], sheet: 'water', opt: { shade: -0.03 } });
for (let k = 1; k <= 2; k++) { // cada vez que golpea, el agua hace ondas
    m.bone(`ripple_${k}`, 'body', [0, TOP + 1, 0]);
    m.plate(`ripple_${k}`, `ripple_${k}`, [-13, TOP + 0.9 - k * 0.12, -13], [26, 1, 26], 'sonar', { sheet: 'water', opt: { paint: 'glow', rings: [[0.84, 0.99]] } });
}

// ── La cola, que sale del agua, y el tronco ──────────────────────────────────
m.bone('trunk', 'body', [0, 86, 0]);
m.box('body', 'tail_root', [-3.5, 105, -3.5], [7, 10, 7], 'scale', { r: [0, 10, 0], sheet: 'tail', opt: { shade: -0.14 } }); // la cola entra y sale del agua por aquí
m.box('trunk', 'tail_1', [-3, 102, -3], [6, 9, 6], 'scale', { r: [0, 14, 0], i: -0.1, sheet: 'tail', opt: { shade: -0.08 } });
m.box('trunk', 'tail_2', [-4, 95, -4], [8, 10, 7], 'scale', { r: [0, 6, 0], sheet: 'tail', opt: { shade: -0.02 } });
m.box('trunk', 'hips', [-5, 86, -4.5], [10, 11, 8], 'scale', { sheet: 'tail', opt: { shade: 0.04 } });
m.plate('trunk', 'tail_fin', [-0.5, 92, 3], [1, 20, 7], 'skin', { r: [-8, 0, 0], o: [0, 92, 3], sheet: 'fin', opt: { paint: 'scale', shade: 0.06 } });
m.plate('trunk', 'right_hip_fin', [4, 88, -1], [9, 14, 1], 'petal', { r: [0, 24, -22], o: [4.6, 88, 0], sheet: 'fin', opt: { paint: 'scale', shade: 0.02 } });
m.box('trunk', 'collar', [-6, 85, -5], [12, 3, 10], 'gold', { sheet: 'torso' });
m.box('trunk', 'chest', [-7, 73, -4], [14, 12, 8], 'skin', { sheet: 'torso', opt: { shade: -0.02 } });
m.box('trunk', 'sternum', [-1.5, 72, -5.4], [3, 13, 2], 'bone', { sheet: 'torso' });
[[82.4, 7, 14], [79, 7, 6], [75.6, 6, -4]].forEach(([y, w, r], i) => {
    m.box('trunk', `right_rib_${i + 1}`, [0.6, y - 1, -5], [w, 2, 2], 'bone', { r: [0, -14, r], o: [0.6, y, -4], sheet: 'torso', opt: { shade: -0.04 * i } });
    m.box('trunk', `right_rib_side_${i + 1}`, [6.2, y - 1 + (r > 0 ? 1.4 : -0.4), -3.6], [2, 2, 8], 'bone', { r: [6 + i * 4, 0, 0], o: [7, y, -3], sheet: 'torso', opt: { shade: -0.1 - 0.04 * i } });
});
m.box('trunk', 'spine', [-2, 66, 3], [4, 20, 3], 'bone', { sheet: 'torso', opt: { shade: -0.12 } });
m.box('trunk', 'waist', [-4, 64, -3], [8, 10, 6], 'skin', { sheet: 'torso', opt: { shade: -0.1 } });
m.box('trunk', 'crown', [-6, 63, -6], [12, 4, 12], 'rock', { r: [0, 22.5, 0], sheet: 'torso' });
m.box('trunk', 'crown_ring', [-7, 65.6, -7], [14, 2, 14], 'gold', { r: [0, 22.5, 0], i: -0.3, sheet: 'torso' });
m.box('trunk', 'right_shoulder', [4.4, 80.5, -3.5], [7, 7, 7], 'scale', { r: [0, 0, -24], o: SHOULDER, sheet: 'arm' });
m.plate('trunk', 'right_shoulder_fin', [8, 84, -0.5], [10, 7, 1], 'petal', { r: [0, 18, 30], o: [8.6, 85, 0], sheet: 'fin', opt: { paint: 'scale', up: true } });

// ── Los brazos: nacen de las manos, que no sueltan el borde; el hombro es lo que se mueve ─
const UP = 17.2, FORE = 17.4; // codo a hombro y muñeca a codo
const reach = (dx = 0, dy = 0) => { // dónde queda el codo para que el hombro llegue a su sitio: [giro del antebrazo, giro del brazo] desde colgar recto
    const x = SHOULDER[0] + dx - HAND[0], y = SHOULDER[1] + dy - HAND[1], d = Math.min(UP + FORE - 0.01, Math.hypot(x, y));
    const to = Math.atan2(x, -y) / RAD, a = Math.acos((FORE * FORE + d * d - UP * UP) / (2 * FORE * d)) / RAD, b = Math.acos((FORE * FORE + UP * UP - d * d) / (2 * FORE * UP)) / RAD;
    return [to + a, -(180 - b)];
};
const [F0, U0] = reach();
m.bone('right_hand', 'body', HAND);
m.box('right_hand', 'right_palm', [14.5, 109.4, -3.5], [7, 4, 7], 'skin', { i: 0.1, sheet: 'arm' });
[-2.4, 0, 2.4].forEach((z, i) => { // los dedos dan la vuelta al borde por fuera
    m.box('right_hand', `right_finger_${i + 1}`, [21.2, 111, z - 1], [2, 9, 2], 'bone', { r: [z * 1.6, 0, 0], o: [22, 112, z], i: -0.15, sheet: 'arm', opt: { shade: -0.03 * i } });
    m.box('right_hand', `right_finger_top_${i + 1}`, [16.4, 119, z - 1], [6, 2, 2], 'bone', { r: [0, 0, 7], o: [22, 120, z], i: -0.1, sheet: 'arm', opt: { shade: 0.03 } });
});
m.box('right_hand', 'right_thumb', [13.4, 110, -1], [2, 7, 2], 'bone', { r: [0, 0, -5], o: [14, 111, 0], sheet: 'arm', opt: { shade: -0.06 } });
m.bone('right_forearm', 'right_hand', HAND, [0, 0, F0]);
m.box('right_forearm', 'right_forearm', [16, HAND[1] - FORE, -2], [4, 18, 4], 'skin', { sheet: 'arm' });
m.box('right_forearm', 'right_cuff', [15, HAND[1] - 6, -3], [6, 3, 6], 'gold', { sheet: 'arm', opt: { shade: -0.05 } });
m.plate('right_forearm', 'right_arm_fin', [19.6, HAND[1] - FORE, -0.5], [6, 13, 1], 'petal', { r: [0, 0, -4], o: [19.6, HAND[1] - FORE, 0], sheet: 'fin', opt: { paint: 'scale' } });
m.bone('right_arm', 'right_forearm', [HAND[0], HAND[1] - FORE, 0], [0, 0, U0]);
m.box('right_arm', 'right_elbow', [15.5, HAND[1] - FORE - 2.5, -2.5], [5, 5, 5], 'bone', { sheet: 'arm', opt: { shade: 0.02 } });
m.box('right_arm', 'right_arm', [16, HAND[1] - FORE - UP - 1, -2], [4, 18, 4], 'skin', { i: 0.15, sheet: 'arm', opt: { shade: -0.05 } });

// ── El párpado: ocho hojas que se cierran hacia abajo, con una cara en cada una, y en las juntas ocho pestañas de hueso ─
const Y0 = 65.5, R0 = 4, SEG = [[6, 72], [13, 32], [13, 2], [11, -20]], LASH = [[6, 70], [13, 33], [13, 4], [11, -14], [7, 24], [6, 66]]; // cada tramo: [largo, cuánto se abre desde colgar recto]
const walk = segs => { let r = 0, y = 0; return segs.map(([len, tilt]) => { const at = [r, y]; r += len * sin(tilt); y -= len * cos(tilt); return at; }); };
const petal = (name, yaw, segs, widths, mat, thick, extra) => {
    const P = [-sin(yaw) * R0, Y0, -cos(yaw) * R0], at = walk(segs);
    m.bone(name, 'trunk', P, [0, yaw, 0]);
    m.bone(name + '_low', name, [P[0], P[1] + at[2][1], P[2] - at[2][0]]);
    segs.forEach(([len, tilt], i) => {
        const o = [P[0], P[1] + at[i][1], P[2] - at[i][0]], bone = i < 2 ? name : name + '_low';
        m.box(bone, `${name}_${i + 1}`, [o[0] - widths[i] / 2, o[1] - len, o[2] - thick / 2], [widths[i], len + (i ? 1 : 0), thick], mat, { r: [tilt, 0, 0], o, ...extra(i) });
    });
    return at.map(([r, y]) => [P[0], P[1] + y, P[2] - r]);
};
for (let k = 0; k < 8; k++) {
    const id = `lid_${k + 1}`, at = petal(id, k * 45, SEG, [6, 12, 14, 12], 'skin', 2, i => ({ i: -0.06 * ((i + k) % 2), sheet: 'lid', opt: { paint: 'lid', shade: [-0.1, 0, 0.04, 0.12][i] } }));
    m.box(`${id}_low`, `lid_edge_${k + 1}`, [at[3][0] - 5, at[3][1] - 12, at[3][2] - 1.5], [10, 2, 3], 'gold', { r: [SEG[3][1], 0, 0], o: at[3], i: 0.1, sheet: 'lid' });
    const y = at[2][1] - 11.6 + (k % 3) * 1.3, z = at[2][2] - 1.8, tilt = (k % 2 ? 1 : -1) * (3 + k); // la cara, asomada en la hoja como en el agua: ninguna a la misma altura
    m.box(`${id}_low`, `face_${k + 1}`, [at[2][0] - 3, y + 1, z], [6, 9, 2], 'bisque', { r: [0, 0, tilt], o: [at[2][0], y + 5, z], sheet: 'face', opt: { shade: -0.16 - 0.04 * (k % 3) } });
    m.box(`${id}_low`, `face_wide_${k + 1}`, [at[2][0] - 4, y + 3, z + 0.4], [8, 6, 2], 'bisque', { r: [0, 0, tilt], o: [at[2][0], y + 5, z], sheet: 'face', opt: { shade: -0.22 - 0.04 * (k % 3) } });
}
for (let k = 0; k < 8; k++) petal(`lash_${k + 1}`, 22.5 + k * 45, LASH, [3, 3, 3, 3, 2, 1], 'bone', 3, i => ({ i: i < 4 ? 0.3 : i === 4 ? 0.15 : 0.1, sheet: 'lash', opt: { shade: [-0.12, -0.06, 0, 0.05, 0.08, 0.14][i] } }));

// ── El cuello, de vértebras, y al final el ojo ───────────────────────────────
const LINK = 6, LINKS = 6, NECK = 62;
for (let i = 0; i < LINKS; i++) {
    const y = NECK - i * LINK, bone = `neck_${i + 1}`;
    m.bone(bone, i ? `neck_${i}` : 'trunk', [0, y, 0]);
    m.box(bone, bone, [-2, y - LINK, -2], [4, LINK + (i ? 1 : 13), 4], 'skin', { i: -0.2, sheet: 'neck', opt: { shade: -0.04 } });
    m.box(bone, `${bone}_bone`, [-2.5, y - 5.4, -1.5], [5, 4, 5], 'bone', { sheet: 'neck', opt: { shade: -0.04 + i * 0.02 } });
    m.box(bone, `${bone}_spur`, [-0.5, y - 5, 3], [1, 2, 3], 'bone', { r: [-24, 0, 0], o: [0, y - 4, 3], sheet: 'neck', opt: { shade: 0.06 } });
}
const H = NECK - LINK * LINKS, E = [0, H - 12, -2]; // donde empieza la cabeza y el centro del ojo
m.bone('head', `neck_${LINKS}`, [0, H, 0]);
m.box('head', 'socket', [-7, H - 4, -6], [14, 5, 13], 'bone', { i: 0.1, sheet: 'head', opt: { shade: -0.04 } });
m.box('head', 'nape', [-8, E[1] - 8, 5], [16, 18, 5], 'bone', { sheet: 'head', opt: { shade: -0.08 } });
m.box('head', 'nape_spine', [-1.5, E[1] - 9, 9], [3, 19, 2], 'bone', { sheet: 'head', opt: { shade: 0.02 } });
m.box('head', 'crest', [-4, H + 0.4, -4], [8, 3, 8], 'gold', { r: [0, 45, 0], sheet: 'head', opt: { shade: -0.06 } });
m.box('head', 'hinge', [-12, E[1] - 3, E[2] - 3], [24, 6, 6], 'bone', { sheet: 'head', opt: { shade: -0.06 } });
m.box('head', 'right_hinge_cap', [11.6, E[1] - 2, E[2] - 2], [2, 4, 4], 'gold', { sheet: 'head' });
m.bone('eye', 'head', E); // cuatro cajas cruzadas: redondo a fuerza de escalones
m.box('eye', 'ball', [-8, E[1] - 8, E[2] - 8], [16, 16, 16], 'bisque', { sheet: 'eye', opt: { shade: -0.02 } });
m.box('eye', 'ball_wide', [-10, E[1] - 6, E[2] - 6], [20, 12, 12], 'bisque', { sheet: 'eye', opt: { shade: -0.06 } });
m.box('eye', 'ball_tall', [-6, E[1] - 10, E[2] - 6], [12, 20, 12], 'bisque', { sheet: 'eye', opt: { shade: -0.06 } });
m.box('eye', 'ball_deep', [-6, E[1] - 6, E[2] - 10], [12, 12, 3], 'bisque', { sheet: 'eye', opt: { shade: 0.04 } });
m.bone('iris', 'eye', [0, E[1], E[2] - 10]);
m.box('iris', 'iris', [-5, E[1] - 5, E[2] - 11], [10, 10, 2], 'light', { sheet: 'eye', opt: { paint: 'glow', glow: true } });
m.bone('pupil', 'iris', [0, E[1], E[2] - 11]);
m.box('pupil', 'pupil', [-1, E[1] - 4, E[2] - 11.4], [2, 8, 1], 'maw', { sheet: 'eye', opt: { paint: 'hair', shade: -0.4 } });
// Los dos párpados de verdad: dan la vuelta al ojo por delante
m.bone('lid_up', 'head', E, [44, 0, 0]);
m.box('lid_up', 'lid_up', [-10.5, E[1] + 0.5, E[2] - 11.5], [21, 7, 12], 'skin', { i: 0.05, sheet: 'head', opt: { paint: 'lid', shade: 0.02 } });
m.box('lid_up', 'lid_up_top', [-8.5, E[1] + 7, E[2] - 8.5], [17, 4, 9], 'skin', { sheet: 'head', opt: { paint: 'lid', shade: 0.08 } });
m.box('lid_up', 'lid_up_rim', [-9, E[1] - 0.6, E[2] - 12.4], [18, 2, 4], 'skin', { sheet: 'head', opt: { paint: 'lid', shade: 0.18 } });
m.bone('lid_low', 'head', E, [-44, 0, 0]);
m.box('lid_low', 'lid_low', [-10.5, E[1] - 7.5, E[2] - 11.5], [21, 7, 12], 'skin', { sheet: 'head', opt: { paint: 'lid', shade: -0.08 } });
m.box('lid_low', 'lid_low_under', [-8.5, E[1] - 11, E[2] - 8.5], [17, 4, 9], 'skin', { sheet: 'head', opt: { paint: 'lid', shade: -0.12 } });
m.box('lid_low', 'lid_low_rim', [-9, E[1] - 1.4, E[2] - 12.4], [18, 2, 4], 'skin', { i: -0.05, sheet: 'head', opt: { paint: 'lid', shade: 0.12 } });
// Aletas a los lados, que son las que dicen si está tranquila, y el pelo mojado que le cae alrededor
m.bone('right_fin', 'head', [8, E[1] + 1, 6]);
[[38, 13], [12, 16], [-16, 13]].forEach(([r, w], i) => m.plate('right_fin', `right_fin_${i + 1}`, [8, E[1] - 2, 5.4 + i * 0.3], [w, 6, 1], 'petal', { r: [0, 24, r], o: [8, E[1] + 1, 6], sheet: 'fin', opt: { paint: 'scale', shade: 0.02 * i } }));
const HAIR = [['right_lock', [8, H - 1, 6.6], 5, 7], ['right_back_lock', [3.4, H - 1, 10.4], 6, -5]];
for (const [name, P, w, r] of HAIR) {
    m.bone(name, 'head', P, [name.includes('back') ? 6 : 0, 0, r]);
    m.plate(name, name, [P[0] - w / 2, P[1] - 14, P[2] - 0.5], [w, 14, 1], 'petal', { sheet: 'fin', opt: { paint: 'hair', shade: 0.04, up: false } });
    m.bone(name + '_low', name, [P[0], P[1] - 13.4, P[2]]);
    m.plate(name + '_low', name + '_low', [P[0] - w / 2 + 0.5, P[1] - 25, P[2] - 0.4], [w - 1, 12, 1], 'petal', { sheet: 'fin', opt: { paint: 'hair', shade: 0.1, up: false } });
}

// ── Lo que cuelga del cerco: dos hilos de perlas, y al final de cada uno un espejo ─
const ROPE = 4, RL = 13;
for (let i = 0; i < ROPE; i++) {
    const y = TOP + 1 - i * RL, bone = `right_string_${i + 1}`;
    m.bone(bone, i ? `right_string_${i}` : 'body', [15, y, 13]);
    m.box(bone, bone, [14.5, y - RL, 12.5], [1, RL + 1, 1], 'gold', { i: -0.05 - i * 0.02, sheet: 'string', opt: { shade: i % 2 ? 0.03 : -0.03 } });
    for (let j = 0; j < 2; j++) m.box(bone, `right_pearl_${i + 1}_${j + 1}`, [13.5, y - 5 - j * 6 - i % 2, 11.5], [3, 3, 3], 'bisque', { i: -0.1 - 0.25 * j, sheet: 'string', opt: { shade: 0.03 * j } });
}
const RY = TOP + 1 - ROPE * RL;
m.box('right_string_4', 'right_mirror_rim', [10, RY - 10, 12], [10, 10, 2], 'gold', { sheet: 'string' });
m.box('right_string_4', 'right_mirror_rim_2', [10, RY - 10, 12], [10, 10, 2], 'gold', { r: [0, 0, 45], o: [15, RY - 5, 13], i: -0.2, sheet: 'string', opt: { shade: -0.05 } });
m.box('right_string_4', 'right_mirror', [11, RY - 9, 11.4], [8, 8, 3], 'water', { sheet: 'string', opt: { shade: 0.1 } });
m.mirror();

const used = m.pack([/^water$/, /^rim$/, /^lid$/, /^torso$/, /arm/, /^head$/, /^eye$/, /^tail$/, /^lash$/, /^face$/, /neck/, /string/, /fin/]);
require('./numa_mueve')(m, { both, keys, wave }, { reach, F0, U0, LINKS, ROPE });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
