// Kolumflower, un jefe sin estrenar: tiene cuerpo y animaciones, y le falta todo lo demás (docs/blockbench/MODELOS-GUARDADOS.md). Se hizo para Brion antes de copiar al de la serie. Seis raíces que salen de la
// tierra como patas y se juntan en un nudo, y dentro de esa jaula queda el altar, a la vista. Encima, un tallo retorcido, y al final una flor cerrada en
// espiral que pesa demasiado y se vence hacia delante: hacia ti. No tiene cara y no persigue. Espera, y cuando pide, se abre.
//
// Va al doble en el juego. Pisa tres bloques alrededor del centro; todo lo demás está por encima de tu cabeza y no tapa lo que marca el suelo.
'use strict';
const { Model } = require('./taller');
const s = require('./serpiente');
const m = new Model('kolumflower', [256, 352]);
const RAD = Math.PI / 180, sin = a => Math.sin(a * RAD), cos = a => Math.cos(a * RAD);
m.paint = {
    bark: ['140b0e', '2a1519', '452329', '683a38', '8f5a49', 'b98a66'],
    petal: ['160308', '2e070e', '4e0e17', '741a1f', '9c3029', 'd98249'],
    flesh: ['2e0618', '5c102e', '93294a', 'c25c6c', 'e4a596', 'f8e2c4'],
    leaf: ['0b120a', '172413', '273c1c', '3e5828', '61783a', '9aa45c'],
    bone: ['2a1a14', '573a28', '8f6c44', 'c7a56c', 'efdba6'],
    maw: ['0a0206', '1f0510', '3c0a1c', '64142a', '8e2338'],
    light: ['7a2a08', 'c4560f', 'f59a24', 'ffd266', 'fff4c8'],
    glow: ['7a2a08', 'c4560f', 'f59a24', 'ffd266', 'fff4c8'],
};
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 34, 0]);

// Una tira de tramos que sale de un eje y se aleja de él: segs = [largo, inclinación]. Hacia abajo se cuenta desde colgar recto; hacia arriba, desde subir recto.
const fan = (bone, yaw, [cx, cy, cz], r0, segs, up, draw) => {
    const P = [cx - sin(yaw) * r0, cy, cz - cos(yaw) * r0], k = up ? 1 : -1;
    let r = 0, y = 0;
    segs.forEach(([len, tilt], i) => {
        draw(i, bone, [P[0], P[1] + y, P[2] - r], len, [-k * tilt, 0, 0]);
        r += len * sin(tilt); y += k * len * cos(tilt);
    });
    return { P, r, y };
};

// ── Las raíces: seis patas que hacen de jaula. Por delante, el hueco: se ve el altar ─
// No hay dos iguales: cada una con su rodilla a una altura. El último tramo mide lo que falte hasta el suelo.
const KNEE = [[13, 118, 17, 34], [15, 128, 21, 30], [12, 108, 15, 38], [14, 122, 19, 26], [16, 130, 22, 34], [12, 112, 16, 30]], LEGW = [8, 7, 5];
for (let k = 0; k < 6; k++) {
    const yaw = 30 + k * 60 + [0, 5, -6, 4, -5, 0][k], name = `leg_${k + 1}`, P = [-sin(yaw) * 3, 34, -cos(yaw) * 3], [l1, t1, l2, t2] = KNEE[k];
    const down = (34 - l1 * cos(t1) - l2 * cos(t2) - 1.5) / cos(-12), LEG = [[l1, t1], [l2, t2], [down, -12]];
    m.bone(name, 'body', P, [0, yaw, 0]);
    let end = null;
    fan(name, yaw, [0, 34, 0], 3, LEG, false, (i, b, o, len, r) => {
        const w = LEGW[i], L = Math.ceil(len) + (i ? 1 : 0);
        m.box(b, `${name}_${i + 1}`, [o[0] - w / 2, o[1] - len - (i === 1 ? 1 : 0), o[2] - w / 2], [w, L, w], 'bark', { r, o, i: -0.04 * ((i + k) % 3), sheet: 'leg', opt: { shade: [0.06, 0, -0.08][i] } });
        if (i === 1) m.box(b, `${name}_knee`, [o[0] - 4.5, o[1] - 5, o[2] - 4.5], [9, 8, 9], 'bark', { r: [r[0] - 30, 0, 0], o, i: -0.3, sheet: 'leg', opt: { shade: 0.08 } });
        if (i === 1) m.box(b, `${name}_vein`, [o[0] - 0.5, o[1] - len + 1, o[2] - w / 2 - 0.4], [1, 9, 1], 'light', { r, o, sheet: 'sap', opt: { glow: true, shade: -0.06 } });
        if (i === 1 && k !== 3) { // musgo encima de la rodilla, y lo que cuelga de él
            m.box(b, `${name}_moss`, [o[0] - 4, o[1] + 0.8, o[2] - 4], [8, 3, 8], 'fur', { r: [r[0] - 30, 0, 0], o, i: 0.4, sheet: 'leaf', opt: { paint: 'leaf', shade: -0.04 } });
            [[-3.4, 6], [-0.6, 9], [1.8, 5]].slice(k % 2).forEach(([x, h], j) => m.plate(b, `${name}_strand_${j + 1}`, [o[0] + x, o[1] + 2 - h, o[2] - 5], [2, h, 1], 'petal', { r: [r[0] - 30, 0, 0], o, sheet: 'leaf', opt: { paint: 'leaf', shade: -0.06 * j, up: false } }));
        }
        if (i === 2) { // una raíz fina que se separa de la rodilla y baja por su cuenta
            const side = Math.floor((o[1] - 1) / (cos(28) * cos(15)));
            m.box(b, `${name}_side`, [o[0] + (k % 2 ? 0 : -3), o[1] - side, o[2] - 1.5], [3, side, 3], 'bark', { r: [-28, 0, k % 2 ? 15 : -15], o, i: -0.1, sheet: 'leg', opt: { shade: -0.03 } });
            m.box(b, `${name}_ankle`, [o[0] - 3.5, o[1] - len, o[2] - 3.5], [7, 6, 7], 'bark', { r, o, i: -0.2, sheet: 'leg', opt: { shade: -0.12 } });
        }
        end = [o[0], o[1] - len * cos(-12), o[2] - len * sin(-12)];
    });
    [-46, -8, 34].forEach((a, i) => m.box(name, `${name}_toe_${i + 1}`, [end[0] - 1.5, 0.2, end[2] - 10 - (i === 1 ? 2 : 0)], [3, 3, [9, 12, 8][i]], 'bark', { r: [0, a, 0], o: [end[0], 1, end[2]], i: -0.1 * i, sheet: 'leg', opt: { shade: -0.12 } }));
}
// El nudo donde se juntan, y las raicillas que cuelgan sobre el altar: de ahí bebe
m.box('body', 'knot', [-7, 29, -7], [14, 11, 14], 'bark', { sheet: 'stem', opt: { shade: -0.04 } });
m.box('body', 'knot_cross', [-7, 30, -7], [14, 9, 14], 'bark', { r: [0, 45, 0], i: -0.3, sheet: 'stem', opt: { shade: 0 } });
m.box('body', 'knot_top', [-6, 37, -6], [12, 7, 12], 'bark', { r: [0, 22, 0], sheet: 'stem', opt: { shade: 0.03 } });
m.box('body', 'heart', [-4, 27.6, -4], [8, 2, 8], 'light', { r: [0, 45, 0], sheet: 'sap', opt: { glow: true, shade: -0.05 } });
[[0, 0, 4], [3, 2.4, 3], [-3, 2, 3], [0.6, -3.4, 2]].forEach(([x, z, h], i) => {
    m.bone(`feeder_${i + 1}`, 'body', [x, 29, z]);
    m.box(`feeder_${i + 1}`, `feeder_${i + 1}`, [x - 1, 29 - h, z - 1], [2, h + 1, 2], 'bark', { i: -0.2, sheet: 'stem', opt: { shade: 0.06 } });
});

// ── El tallo: tres tramos retorcidos, con la savia encendida subiendo por los surcos ─
const STEM = [[38, 13, 11, [6, 0, 0]], [50, 13, 9, [-16, 0, 0]], [62, 11, 7, [-30, 0, 0]]];
STEM.forEach(([y, h, w, rot], i) => {
    const b = `stem_${i + 1}`, turn = 14 + i * 24;
    m.bone(b, i ? `stem_${i}` : 'body', [0, y, 0], rot);
    m.box(b, b, [-w / 2, y - 1, -w / 2], [w, h, w], 'bark', { r: [0, turn, 0], sheet: 'stem', opt: { shade: 0.02 * i } });
    m.box(b, `${b}_wrap`, [-w / 2, y, -w / 2], [w, h - 2, w], 'bark', { r: [0, turn + 45, 0], i: -0.4, sheet: 'stem', opt: { shade: -0.06 } });
    [0, 120, 240].forEach((a, j) => m.box(b, `${b}_sap_${j + 1}`, [-0.5, y + 1 + j, -w / 2 - 0.5], [1, h - 4, 1], 'light', { r: [0, turn + a, 16], o: [0, y + h / 2, 0], sheet: 'sap', opt: { glow: true, shade: -0.04 } }));
});
[[1, 44, 20], [2, 55, 200], [2, 58, 80], [3, 67, 300], [1, 41, 150]].forEach(([i, y, a], k) => m.plate(`stem_${i}`, `stem_leaf_${k + 1}`, [-3, y, -STEM[i - 1][2] / 2 - 8], [6, 1, 9], 'petal', { r: [k % 2 ? 24 : -18, a, 0], o: [0, y, 0], sheet: 'leaf', opt: { paint: 'leaf', shade: 0.02 * k } }));

// ── La flor ──────────────────────────────────────────────────────────────────
const NECK = 72, C = [0, NECK, 0];
m.bone('bulb', 'stem_3', C, [-58, 0, 0]);
m.box('bulb', 'cup', [-5, NECK - 1, -5], [10, 6, 10], 'bark', { sheet: 'flower', opt: { shade: 0.04 } });
m.box('bulb', 'cup_cross', [-5, NECK - 0.4, -5], [10, 5, 10], 'bark', { r: [0, 45, 0], i: -0.2, sheet: 'flower', opt: { shade: -0.02 } });
m.box('bulb', 'throat', [-4, NECK + 4, -4], [8, 4, 8], 'maw', { sheet: 'flower', opt: { shade: 0.1 } });
m.box('bulb', 'ember', [-3, NECK + 7, -3], [6, 7, 6], 'light', { sheet: 'sap', opt: { glow: true, shade: -0.1 } }); // lo que guarda: con la flor cerrada se le ve por las juntas
m.box('bulb', 'ember_cross', [-3, NECK + 7.5, -3], [6, 6, 6], 'light', { r: [0, 45, 0], sheet: 'sap', opt: { glow: true, shade: 0.02 } });
const SEG = [[10, 56], [14, 8], [12, -30], [7, -58]], WIDE = [10, 15, 13, 7];
for (let k = 0; k < 6; k++) {
    const yaw = k * 60, name = `petal_${k + 1}`, P = [-sin(yaw) * 3, NECK + 3, -cos(yaw) * 3];
    m.bone(name, 'bulb', P, [0, yaw, 0]);
    const o3 = [P[0], P[1] + 10 * cos(56) + 14 * cos(8), P[2] - 10 * sin(56) - 14 * sin(8)];
    m.bone(`${name}_tip`, name, o3);
    fan(name, yaw, [0, NECK + 3, 0], 3, SEG, true, (i, b, o, len, r) => {
        const bone = i < 2 ? b : `${b}_tip`, w = WIDE[i], twist = [r[0], 0, 7]; // un poco vencidos hacia un lado: se cierra en espiral
        m.box(bone, `${name}_${i + 1}`, [o[0] - w / 2, o[1] - (i ? 0.8 : 0), o[2] - 1], [w, len + (i ? 1 : 0), 2], 'petal', { r: twist, o, i: -0.05 * (k % 3), sheet: 'petal', opt: { shade: [-0.1, -0.02, 0.03, 0.08][i] } });
        if (i < 3) m.plate(bone, `${name}_in_${i + 1}`, [o[0] - w / 2 + 1, o[1], o[2] + 0.7], [w - 2, len, 1], 'petal', { r: twist, o, i: -0.02 * (k % 3), sheet: 'petal', opt: { paint: 'flesh', shade: [-0.12, 0, 0.08][i] } });
        if (i === 3) m.box(bone, `${name}_hook`, [o[0] - 1, o[1] + 4, o[2] - 0.5], [2, 7, 1], 'bone', { r: [r[0] + 6, 0, 7], o, sheet: 'thorn', opt: { shade: 0.06 } });
        if (i === 1) m.box(bone, `${name}_spine`, [o[0] - 0.5, o[1] + 6, o[2] - 4], [1, 2, 4], 'bone', { r: twist, o, sheet: 'thorn' });
    });
}
for (let k = 0; k < 6; k++) { // el cáliz: hojas verdes pegadas por fuera, en las juntas
    const yaw = 30 + k * 60, P = [-sin(yaw) * 4, NECK + 1, -cos(yaw) * 4];
    m.bone(`sepal_${k + 1}`, 'bulb', P, [0, yaw, 0]);
    m.plate(`sepal_${k + 1}`, `sepal_${k + 1}`, [P[0] - 3, P[1], P[2] - 1], [6, 15, 1], 'petal', { r: [-48, 0, 0], o: P, sheet: 'leaf', opt: { paint: 'leaf', shade: 0.02 * (k % 2) } });
}
for (let k = 0; k < 8; k++) { // dos coronas de púas alrededor de la garganta: solo se ven cuando se abre
    const yaw = k * 45 + 10, r = 4.4, P = [-sin(yaw) * r, NECK + 6, -cos(yaw) * r];
    m.box('bulb', `fang_${k + 1}`, [P[0] - 0.5, P[1], P[2] - 0.5], [1, k % 2 ? 6 : 8, 1], 'bone', { r: [-20 + (k % 2) * 30, yaw, 0], o: P, i: 0.1, sheet: 'thorn', opt: { shade: 0.08 } });
}
for (let k = 0; k < 3; k++) { // lo que saca para beber
    const yaw = 60 + k * 120, x = -sin(yaw) * 1.6, z = -cos(yaw) * 1.6;
    m.bone(`tongue_${k + 1}`, 'bulb', [x, NECK + 7, z], [-10 * cos(yaw), 0, 10 * sin(yaw)]);
    m.box(`tongue_${k + 1}`, `tongue_${k + 1}`, [x - 0.5, NECK + 6, z - 0.5], [1, 12, 1], 'light', { i: 0.15, sheet: 'sap', opt: { glow: true, shade: -0.08 } });
    m.bone(`tongue_${k + 1}_tip`, `tongue_${k + 1}`, [x, NECK + 17.6, z]);
    m.box(`tongue_${k + 1}_tip`, `tongue_${k + 1}_tip`, [x - 0.5, NECK + 17, z - 0.5], [1, 8, 1], 'light', { sheet: 'sap', opt: { glow: true } });
    m.box(`tongue_${k + 1}_tip`, `tongue_${k + 1}_drop`, [x - 1, NECK + 24.4, z - 1], [2, 3, 2], 'light', { sheet: 'sap', opt: { glow: true, shade: 0.14 } });
}

// ── Los cuatro brazos: raíces que buscan. En cada punta, una mano de tres dedos ─
const REST = [[42, 0], [34, 4], [6, 8], [-34, 6], [-62, 0], [-78, -6], [-84, -8]], THICK = [6, 5, 5, 4, 4, 3, 3], LEN = 9;
for (const [id, yaw, y] of [['a', 52, 45], ['b', 128, 42]]) {
    const name = `right_arm_${id}`, at = [sin(yaw) * 3.4, y, -cos(yaw) * 3.4];
    m.bone(`${name}_root`, 'stem_1', at, [0, -yaw, 0]);
    s.build(m, { name, parent: `${name}_root`, from: at, sign: -1, len: LEN, rest: REST, draw: (i, bone, f, L) => {
        const w = THICK[i];
        m.box(bone, bone, [f[0] - w / 2, f[1] - w / 2, f[2] - L], [w, w, L + 1], 'bark', { i: -0.05 * (i % 2), sheet: 'arm', opt: { shade: 0.02 * (i % 2) - 0.02 } });
        if (i > 0 && i < 6 && i % 2) m.box(bone, `${bone}_barb`, [f[0] - 1, f[1] + w / 2 - 0.6, f[2] - L * 0.6 - 0.5], [2, 1, 2], 'bark', { sheet: 'arm', opt: { shade: 0.1 } });
        if (i > 0 && i < 6) m.box(bone, `${bone}_thorn`, [f[0] - 0.5, f[1] + w / 2 - 1, f[2] - L * 0.6], [1, 3, 1], 'bone', { r: [i % 2 ? 24 : -20, 0, i % 2 ? 14 : -14], o: [f[0], f[1] + w / 2, f[2] - L * 0.5], sheet: 'thorn', opt: { shade: 0.04 } });
        if (i === 1 || i === 3) m.plate(bone, `${bone}_leaf`, [f[0] - 2.5, f[1] + w / 2 - 0.6, f[2] - 7], [5, 1, 8], 'petal', { r: [-14, i === 1 ? 16 : -20, 0], o: [f[0], f[1] + w / 2, f[2]], sheet: 'leaf', opt: { paint: 'leaf' } });
        if (i < 6) return;
        const e = [f[0], f[1], f[2] - L];
        [-32, 0, 32].forEach((a, j) => {
            m.bone(`${name}_finger_${j + 1}`, bone, e, [j === 1 ? -14 : 8, -a, 0]);
            m.box(`${name}_finger_${j + 1}`, `${name}_finger_${j + 1}`, [e[0] - 1, e[1] - 1, e[2] - 6], [2, 2, 7], 'bark', { i: -0.1, sheet: 'arm', opt: { shade: 0.06 } });
            m.box(`${name}_finger_${j + 1}`, `${name}_claw_${j + 1}`, [e[0] - 0.5, e[1] - 0.5, e[2] - 9], [1, 1, 4], 'bone', { r: [-16, 0, 0], o: [e[0], e[1], e[2] - 6], sheet: 'thorn', opt: { shade: 0.1 } });
        });
    } });
}
m.mirror();

const used = m.pack([/^leg$/, /^stem$/, /^flower$/, /^petal$/, /arm/, /^leaf$/, /sap/, /thorn/]);
require('./kolumflower_mueve')(m, { REST });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
