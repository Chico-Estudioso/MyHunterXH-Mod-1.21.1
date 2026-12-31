// Hellbell, la campana. En su guarida ya hay una de treinta bloques: ella es lo que la hace sonar. Cuelga del yugo agarrada con dos brazos larguísimos;
// donde tendría que haber una cabeza hay una soga, y las costillas se le abren hasta los pies como una falda de campana, tapadas a medias con chapas de
// cobre viejo. La cabeza va dentro, al final de un cuello de vértebras: es el badajo. No tiene ojos. Tiene dos bocinas por orejas, y con ellas te busca.
//
// Va al doble en el juego. Mide 8 bloques aquí y 16 allí: del badajo de la campana grande hasta poco más arriba de tu cabeza.
'use strict';
const { Model, wave } = require('./taller');
const { both, keys, ramp } = require('./gestos');
const m = new Model('hellbell', [256, 224]);
const RAD = Math.PI / 180, sin = a => Math.sin(a * RAD), cos = a => Math.cos(a * RAD);
m.paint = {
    bone: ['1f1a16', '4a3f33', '7c6c56', 'a99877', 'cfc09f', 'efe5cc'],
    copper: ['0a1c1f', '13322f', '1f4f47', '30705f', '4d9079', '7f9a72', 'b5713f'],
    gold: ['2c190a', '5e3a13', '96661f', 'c4902f', 'e8c266'],
    iron: ['121217', '25252d', '3d3e49', '5f6271', '9298a8', 'd0d6e0'],
    skin: ['0f0c14', '1e1826', '342a3c', '514459', '746378'],
    hair: ['24120d', '4a2a1b', '7a4a2e', 'a87549', 'd6a870'],
    cloth: ['1a0b10', '3a151d', '64222b', '8d3a3c', 'b8645a'],
    maw: ['04070a', '0a1a20', '113743', '1d6470', '2f8d95'],
    glow: ['0d5560', '1fa3ad', '4fdde0', 'aef6f2', 'f0fffd'],
};

const TOP = 116, HAND = [12, 112, 0], SHOULDER = [7.5, 84, 0];
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, TOP + 3, 0]); // todo cuelga del yugo

// ── El yugo: el travesaño del que cuelga una campana ─────────────────────────
m.box('body', 'yoke', [-17, TOP, -3], [34, 6, 6], 'iron', { sheet: 'yoke', opt: { shade: -0.1 } });
m.box('body', 'yoke_back', [-10, TOP + 5, -2], [20, 3, 4], 'iron', { sheet: 'yoke', opt: { shade: -0.04 } });
m.box('body', 'right_yoke_cap', [15, TOP - 1, -4], [4, 8, 8], 'gold', { sheet: 'yoke' });
m.box('body', 'right_yoke_pin', [18.6, TOP + 1, -1.5], [3, 3, 3], 'gold', { sheet: 'yoke', opt: { shade: -0.12 } });

// ── El tronco: seco y sin cabeza. De donde iría sale la soga ─────────────────
m.bone('trunk', 'body', [0, 86, 0]);
m.box('trunk', 'cord_low', [-2, 87, -2], [4, 17, 4], 'hair', { r: [0, 12, 0], sheet: 'cord', opt: { shade: -0.05 } });
m.box('trunk', 'cord_high', [-2, 103, -2], [4, 19, 4], 'hair', { r: [0, 34, 0], i: -0.25, sheet: 'cord' });
m.box('trunk', 'cord_knot', [-3, 99, -3], [6, 5, 6], 'hair', { r: [0, 20, 4], i: 0.1, sheet: 'cord', opt: { shade: 0.06 } });
m.box('trunk', 'collar', [-6, 85, -5], [12, 3, 10], 'gold', { sheet: 'torso' });
m.box('trunk', 'chest', [-7, 73, -4], [14, 12, 8], 'skin', { sheet: 'torso', opt: { shade: -0.02 } });
m.box('trunk', 'sternum', [-1.5, 72, -5.4], [3, 13, 2], 'bone', { sheet: 'torso' });
[[82.4, 7, 14], [79, 7, 6], [75.6, 6, -4]].forEach(([y, w, r], i) => {
    m.box('trunk', `right_rib_${i + 1}`, [0.6, y - 1, -5], [w, 2, 2], 'bone', { r: [0, -14, r], o: [0.6, y, -4], sheet: 'torso', opt: { shade: -0.04 * i } });
    m.box('trunk', `right_rib_side_${i + 1}`, [6.2, y - 1 + (r > 0 ? 1.4 : -0.4), -3.6], [2, 2, 8], 'bone', { r: [6 + i * 4, 0, 0], o: [7, y, -3], sheet: 'torso', opt: { shade: -0.1 - 0.04 * i } });
});
m.box('trunk', 'spine', [-2, 66, 3], [4, 20, 3], 'bone', { sheet: 'torso', opt: { shade: -0.12 } });
m.box('trunk', 'waist', [-4, 64, -3], [8, 10, 6], 'skin', { sheet: 'torso', opt: { shade: -0.1 } });
m.box('trunk', 'crown', [-6, 63, -6], [12, 4, 12], 'copper', { r: [0, 22.5, 0], sheet: 'torso' });
m.box('trunk', 'crown_ring', [-7, 65.6, -7], [14, 2, 14], 'gold', { r: [0, 22.5, 0], i: -0.3, sheet: 'torso' });
m.box('trunk', 'right_shoulder', [4.4, 80.5, -3.5], [7, 7, 7], 'copper', { r: [0, 0, -24], o: SHOULDER, sheet: 'arm' });
m.box('trunk', 'right_shoulder_spike', [8.6, 84.6, -1], [6, 2, 2], 'bone', { r: [0, 0, 26], o: [8.6, 85, 0], sheet: 'arm', opt: { shade: 0.05 } });
// Una estola rota que le cruza el pecho: lo único que le queda de cuando alguien la llevaba
m.plate('trunk', 'stole', [-5.4, 66, -6.4], [4, 21, 1], 'cloth', { r: [0, 0, -9], o: [-3, 86, -5.6], sheet: 'cloth', opt: { shade: 0.06 } });
m.plate('trunk', 'stole_back', [1, 68, 5.4], [5, 19, 1], 'cloth', { r: [0, 0, 7], o: [3, 86, 5.8], sheet: 'cloth' });

// ── Los brazos: nacen de las manos, que no sueltan el yugo; el hombro es lo que se mueve ─
const UP = 17.2, FORE = 17.4; // codo a hombro y muñeca a codo
const reach = (dx = 0, dy = 0) => { // dónde queda el codo para que el hombro llegue a su sitio: [giro del antebrazo, giro del brazo] desde colgar recto
    const x = SHOULDER[0] + dx - HAND[0], y = SHOULDER[1] + dy - HAND[1], d = Math.min(UP + FORE - 0.01, Math.hypot(x, y));
    const to = Math.atan2(x, -y) / RAD, a = Math.acos((FORE * FORE + d * d - UP * UP) / (2 * FORE * d)) / RAD, b = Math.acos((FORE * FORE + UP * UP - d * d) / (2 * FORE * UP)) / RAD;
    return [to + a, -(180 - b)];
};
const [F0, U0] = reach();
m.bone('right_hand', 'body', HAND);
m.box('right_hand', 'right_palm', [9, 111, -3.5], [6, 5, 7], 'skin', { i: 0.1, sheet: 'arm' });
[-2.2, 0, 2.2].forEach((x, i) => {
    m.box('right_hand', `right_finger_${i + 1}`, [11.3 + x, 113, -5], [2, 9, 2], 'bone', { r: [0, 0, -x * 1.6], o: [12 + x, 113, -4], i: -0.15, sheet: 'arm', opt: { shade: -0.03 * i } });
    m.box('right_hand', `right_finger_top_${i + 1}`, [11.3 + x, 120.6, -4.6], [2, 2, 6], 'bone', { r: [-6, 0, 0], o: [12 + x, 121, -4], i: -0.1, sheet: 'arm', opt: { shade: 0.03 } });
});
m.box('right_hand', 'right_thumb', [10.6, 113, 3], [3, 7, 2], 'bone', { r: [6, 0, 8], o: [12, 113, 4], sheet: 'arm', opt: { shade: -0.06 } });
m.bone('right_forearm', 'right_hand', HAND, [0, 0, F0]);
m.box('right_forearm', 'right_forearm', [10, HAND[1] - FORE, -2], [4, 18, 4], 'skin', { sheet: 'arm' });
m.box('right_forearm', 'right_cuff', [9, HAND[1] - 5, -3], [6, 3, 6], 'gold', { sheet: 'arm', opt: { shade: -0.05 } });
m.box('right_forearm', 'right_ulna', [13.4, HAND[1] - FORE - 1, -1], [2, 12, 2], 'bone', { sheet: 'arm' });
m.bone('right_arm', 'right_forearm', [HAND[0], HAND[1] - FORE, 0], [0, 0, U0]);
m.box('right_arm', 'right_elbow', [9.5, HAND[1] - FORE - 2.5, -2.5], [5, 5, 5], 'bone', { sheet: 'arm', opt: { shade: 0.02 } });
m.box('right_arm', 'right_arm', [10, HAND[1] - FORE - UP - 1, -2], [4, 18, 4], 'skin', { i: 0.15, sheet: 'arm', opt: { shade: -0.05 } });

// ── La campana: ocho chapas de cobre y, en las juntas, ocho costillas que acaban en gancho ─
// Cada tramo: [largo, cuánto se abre desde colgar recto]. De la cintura al labio.
const Y0 = 65.5, R0 = 4, SEG = [[6, 60], [14, 11], [12, 17], [7, 44]], RIB = [[6, 58], [14, 11], [13, 18], [8, 40], [6, -14], [4, -58]];
const walk = segs => { let r = 0, y = 0; return segs.map(([len, tilt]) => { const at = [r, y]; r += len * sin(tilt); y -= len * cos(tilt); return at; }); };
const GONE = { 2: 2, 4: 1, 7: 2 }; // a qué chapas les falta algo, y desde qué tramo queda sano
const petal = (name, yaw, segs, widths, mat, thick, extra, keep = segs.length) => {
    const P = [-sin(yaw) * R0, Y0, -cos(yaw) * R0], at = walk(segs);
    m.bone(name, 'trunk', P, [0, yaw, 0]);
    if (keep > 2) m.bone(name + '_low', name, [P[0], P[1] + at[2][1], P[2] - at[2][0]]);
    segs.slice(0, keep).forEach(([len, tilt], i) => {
        const o = [P[0], P[1] + at[i][1], P[2] - at[i][0]], bone = i < 2 ? name : name + '_low';
        m.box(bone, `${name}_${i + 1}`, [o[0] - widths[i] / 2, o[1] - len, o[2] - thick / 2], [widths[i], len + (i ? 1 : 0), thick], mat, { r: [tilt, 0, 0], o, ...extra(i) });
    });
    return at.map(([r, y]) => [P[0], P[1] + y, P[2] - r]);
};
for (let k = 0; k < 8; k++) {
    const yaw = k * 45, keep = GONE[k] === undefined ? 4 : 1 + GONE[k];
    const at = petal(`plate_${k + 1}`, yaw, SEG, [6, 9, 12, 15], 'copper', 2, i => ({ i: -0.05 * (i % 2), sheet: 'bell', opt: { shade: [-0.04, 0.02, 0, 0.04][i] } }), keep);
    if (keep > 2) m.box(`plate_${k + 1}_low`, `band_${k + 1}`, [at[2][0] - 6, at[2][1] - 4, at[2][2] - 1.5], [12, 2, 3], 'gold', { r: [SEG[2][1], 0, 0], o: at[2], i: 0.12, sheet: 'bell' });
    if (keep === 4) m.box(`plate_${k + 1}_low`, `lip_${k + 1}`, [at[3][0] - 8, at[3][1] - 8, at[3][2] - 1.5], [16, 2, 3], 'copper', { r: [SEG[3][1], 0, 0], o: at[3], i: 0.1, sheet: 'bell', opt: { shade: 0.14 } });
}
for (let k = 0; k < 8; k++) petal(`rib_${k + 1}`, 22.5 + k * 45, RIB, [3, 3, 3, 3, 2, 1], 'bone', 3, i => ({ i: i < 4 ? 0.35 : i === 4 ? 0.2 : 0.1, sheet: 'bell', opt: { shade: [-0.12, -0.06, 0, 0.05, 0.08, 0.14][i] } }));

// ── El cuello y la cabeza, que es el badajo ──────────────────────────────────
const LINK = 7, LINKS = 6, NECK = 62;
for (let i = 0; i < LINKS; i++) {
    const y = NECK - i * LINK, bone = `neck_${i + 1}`;
    m.bone(bone, i ? `neck_${i}` : 'trunk', [0, y, 0]);
    m.box(bone, bone, [-2, y - LINK, -2], [4, LINK + (i ? 1 : 13), 4], 'skin', { i: -0.2, sheet: 'neck', opt: { shade: -0.04 } });
    m.box(bone, `${bone}_bone`, [-2.5, y - 5.4, -1.5], [5, 4, 5], 'bone', { sheet: 'neck', opt: { shade: -0.04 + i * 0.02 } });
    m.box(bone, `${bone}_spur`, [-0.5, y - 5, 3], [1, 2, 3], 'bone', { r: [-24, 0, 0], o: [0, y - 4, 3], sheet: 'neck', opt: { shade: 0.06 } });
}
const H = NECK - LINK * LINKS; // 20: donde empieza la cabeza
m.bone('head', `neck_${LINKS}`, [0, H, 0]);
m.box('head', 'skull', [-5, H - 11, -5], [10, 11, 11], 'bone', { i: 0.1, sheet: 'head', opt: { shade: -0.06 } });
m.box('head', 'temples', [-6, H - 8, -3], [12, 6, 7], 'bone', { i: 0.05, sheet: 'head', opt: { shade: -0.1 } });
m.box('head', 'mask', [-4, H - 12, -8.4], [8, 11, 4], 'bone', { r: [-7, 0, 0], o: [0, H - 2, -6], sheet: 'head', opt: { shade: 0.08 } });
m.box('head', 'forehead', [-4.5, H - 3.6, -7.6], [9, 4, 6], 'bone', { r: [-20, 0, 0], o: [0, H - 2, -6], sheet: 'head', opt: { shade: 0.04 } });
m.box('head', 'right_cheek', [3, H - 10, -7.4], [2, 8, 4], 'bone', { r: [-7, 14, 4], o: [4, H - 4, -5], sheet: 'head', opt: { shade: -0.02 } });
m.box('head', 'cap', [-3.5, H - 1.4, -3.5], [7, 4, 7], 'iron', { r: [0, 45, 0], sheet: 'head', opt: { shade: -0.04 } });
m.box('head', 'cap_ring', [-4, H - 0.6, -4], [8, 2, 8], 'gold', { r: [0, 45, 0], i: 0.05, sheet: 'head', opt: { shade: -0.12 } });
m.box('head', 'throat', [-4, H - 12.4, -6], [8, 2, 9], 'maw', { sheet: 'head', opt: { glow: true, shade: -0.1 } });
[[-3.4, 3], [-1.6, 2], [0.6, 2], [2.4, 3]].forEach(([x, h], i) => m.box('head', `tooth_${i + 1}`, [x, H - 11.4 - h, -8.2], [1, h + 1, 1], 'bone', { r: [-7, 0, 0], o: [0, H - 2, -6], i: 0.05, sheet: 'head', opt: { shade: 0.16 } }));
// La venda: no le hace falta ver. Es del mismo paño que la estola, con el nudo detrás y dos puntas que van a su aire
m.box('head', 'blindfold', [-4.5, H - 8, -9], [9, 4, 6], 'cloth', { r: [-7, 0, 0], o: [0, H - 2, -6], sheet: 'head', opt: { shade: 0.08 } });
m.box('head', 'blindfold_back', [-6.5, H - 7.6, -4], [13, 3, 11], 'cloth', { sheet: 'head', opt: { shade: -0.02 } });
m.box('head', 'blindfold_knot', [-2, H - 8, 6], [4, 4, 3], 'cloth', { r: [0, 0, 10], sheet: 'head', opt: { shade: 0.04 } });
m.bone('right_tie', 'head', [1, H - 6, 8]);
m.plate('right_tie', 'right_tie', [0, H - 17, 7.6], [3, 12, 1], 'cloth', { r: [16, 0, 9], o: [1, H - 6, 8], sheet: 'cloth', opt: { shade: 0.03 } });
m.bone('jaw', 'head', [0, H - 11, 3]);
m.box('jaw', 'hinge', [-5.5, H - 13, 0.6], [11, 5, 4], 'iron', { sheet: 'head', opt: { shade: -0.08 } });
m.box('jaw', 'jaw', [-4, H - 16, -9], [8, 4, 13], 'iron', { i: 0.1, sheet: 'head', opt: { shade: 0.02 } });
m.box('jaw', 'clapper', [-5.5, H - 20, -7], [11, 6, 11], 'iron', { sheet: 'head', opt: { shade: -0.04 } });
m.box('jaw', 'clapper_side', [-6.5, H - 19, -5.5], [13, 4, 8], 'iron', { sheet: 'head', opt: { shade: 0 } });
m.box('jaw', 'clapper_front', [-4, H - 19, -8.4], [8, 4, 14], 'iron', { sheet: 'head', opt: { shade: 0.03 } });
m.box('jaw', 'clapper_tip', [-3.5, H - 21.6, -5], [7, 3, 7], 'iron', { sheet: 'head', opt: { shade: 0.06 } });
m.box('jaw', 'right_tusk', [3.2, H - 13, -9.6], [1, 5, 1], 'bone', { r: [-6, 0, -8], o: [3.7, H - 13, -9], sheet: 'head', opt: { shade: 0.14 } });
// Las bocinas: se abren en tres pasos, redondas a fuerza de cruzar dos cajas, y al fondo está lo que oye
m.bone('right_ear', 'head', [5, H - 6, 0], [0, 22, 14]);
m.box('right_ear', 'right_horn_1', [4, H - 7.5, -1.5], [5, 3, 3], 'copper', { sheet: 'ear', opt: { shade: -0.08 } });
m.box('right_ear', 'right_horn_2', [8, H - 8.5, -2.5], [3, 5, 5], 'copper', { sheet: 'ear', opt: { shade: -0.03 } });
m.bone('right_ear_tip', 'right_ear', [10.6, H - 6, 0]);
m.box('right_ear_tip', 'right_horn_3', [10.6, H - 10, -2.5], [3, 8, 5], 'copper', { sheet: 'ear' });
m.box('right_ear_tip', 'right_horn_4', [10.6, H - 8.5, -4], [3, 5, 8], 'copper', { i: -0.05, sheet: 'ear' });
m.box('right_ear_tip', 'right_rim_1', [13, H - 11.5, -3], [2, 11, 6], 'gold', { sheet: 'ear' });
m.box('right_ear_tip', 'right_rim_2', [13, H - 9, -5.5], [2, 6, 11], 'gold', { i: -0.05, sheet: 'ear' });
m.box('right_ear_tip', 'right_rim_3', [13, H - 10.4, -4.4], [2, 9, 9], 'gold', { i: -0.15, sheet: 'ear', opt: { shade: -0.04 } });
m.plate('right_ear_tip', 'right_drum', [14.2, H - 10, -4], [1, 8, 8], 'maw', { i: 0.02, sheet: 'ear' });

// ── Lo que cuelga: las dos sogas de tocar, del yugo, con su borla ────────────
const ROPE = 4, RL = 13;
for (let i = 0; i < ROPE; i++) {
    const y = TOP + 1 - i * RL, bone = `right_rope_${i + 1}`;
    m.bone(bone, i ? `right_rope_${i}` : 'body', [20, y, 0]);
    m.box(bone, bone, [19, y - RL, -1], [2, RL + 1, 2], 'hair', { i: -0.1 - i * 0.02, sheet: 'rope', opt: { shade: i % 2 ? 0.03 : -0.03 } });
}
const RY = TOP + 1 - ROPE * RL;
m.box('right_rope_4', 'right_knot', [18, RY - 2, -2], [4, 3, 4], 'gold', { sheet: 'rope' });
m.box('right_rope_4', 'right_tassel', [18, RY - 9, -2], [4, 8, 4], 'cloth', { i: 0.1, sheet: 'rope' });
m.mirror();

const used = m.pack([/^bell$/, /^torso$/, /^yoke$/, /arm/, /^head$/, /ear/, /neck/, /cord/, /rope/, /cloth/]);
require('./hellbell_mueve')(m, { both, keys, ramp, wave }, { reach, F0, U0, LINKS, ROPE, GONE });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
