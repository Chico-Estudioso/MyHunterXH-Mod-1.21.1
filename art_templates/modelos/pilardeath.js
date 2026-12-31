// PilarDeath, un jefe a medias (docs/blockbench/MODELOS-GUARDADOS.md): se empezó para Zobae antes de mirar a la de la serie. Un pilar blanco que se despega: detrás lleva todavía el nicho de piedra blanca en el que estaba, y dentro hay alguien
// muy alto envuelto en vendas que no acaban. No enseña heridas: enseña remiendos, y se los cose ella. Dos brazos larguísimos hacen el trabajo y dos cortos, delante,
// no sueltan nunca la aguja. No tiene piernas: por abajo las vendas se sueltan, rodean el altar y siguen por el suelo.
//
// Por las rendijas de las vendas se le ve la luz. Es lo que dice qué postura pide: repartida en el Ten, desbordada en el Ren, apagada en el Zetsu, en los brazos en el
// Ken y de una mano a otra en el Ryu. Se enciende y se apaga cambiando de tamaño, así que no hace falta otra textura.
//
// Va al doble en el juego. El altar queda dentro del hueco que dejan las vendas (de 16 a 24 de alto).
'use strict';
const { Model } = require('./taller');
const s = require('./serpiente');
const { arm } = require('./brazos');
const m = new Model('pilardeath', [256, 384]);
m.paint = {
    cloth: ['2d261d', '5a4f40', '8c7f69', 'b5a98f', 'd3c9b1', 'eee7d3'],
    dark: ['040609', '0b1016', '141c24', '202b35', '32414d'],
    rock: ['525a5e', '838b8f', 'abb2b5', 'cbd0d1', 'e3e6e6', 'fafbfa'],
    blue: ['141a22', '27323f', '40505f', '5e7181', '8496a2', 'b2c0c6'],
    ochre: ['241707', '4a3211', '775420', 'a07a35', 'c49f58', 'e3cb92'],
    wine: ['1c0709', '3a1115', '5e1f22', '823536', 'a65a54', 'cb9185'],
    thread: ['3a080a', '6d1215', 'a02423', 'c9423a', 'ea7c6b'],
    iron: ['1a2026', '38434c', '66747e', '98a6ae', 'c8d2d7', 'f6fbfd'],
    light: ['2b5a70', '5aa3bd', 'a2dcec', 'dcf6fc', 'ffffff'],
    glow: ['2b5a70', '5aa3bd', 'a2dcec', 'dcf6fc', 'ffffff'],
};
const LIT = shade => ({ glow: true, shade });
const HIP = [0, 44, 0];
m.bone('root', null, [0, 0, 0]);
m.bone('spin', 'root', [0, 0, 0]);
m.bone('body', 'spin', HIP);

// Una vuelta de venda detrás de otra, cada una torcida a su manera. Entre vuelta y vuelta queda la rendija por la que se ve la luz.
const wraps = (bone, name, [x, z], [w, d], list) => list.forEach(([y, h, rz, rx, g = 0], i) =>
    m.box(bone, `${name}_${i + 1}`, [x - w / 2 - g, y, z - d / 2 - g], [w + 2 * g, h, d + 2 * g], 'cloth', { r: [rx, 0, rz], o: [x, y + h / 2, z], i: 0.5 + 0.06 * (i % 3), sheet: 'wrap', opt: { shade: [0, -0.05, 0.04, -0.02][i % 4] } }));
// Un remiendo cosido con hilo rojo: el retal y sus puntadas, por la cara de delante (-z) o la de un lado.
const patch = (bone, name, [x, y, z], [w, h], paint, tilt, seams) => {
    m.plate(bone, name, [x, y, z], [w, h, 1], 'cloth', { r: [0, 0, tilt], o: [x + w / 2, y + h / 2, z], sheet: 'patch', opt: { paint } });
    seams.forEach(([dx, dy, flat], i) => m.box(bone, `${name}_stitch_${i + 1}`, [x + dx - (flat ? 1 : 0), y + dy - (flat ? 0 : 1), z - 0.4], flat ? [3, 1, 1] : [1, 3, 1], 'cloth', { r: [0, 0, tilt + (i % 2 ? 9 : -7)], o: [x + w / 2, y + h / 2, z], i: -0.12, sheet: 'thread', opt: { paint: 'thread', shade: 0.05 * (i % 3) } }));
};

// ── El cuerpo: oscuro, apretado, y vendas ──────────────────────────────────
m.box('body', 'waist', [-5, 42, -4], [10, 30, 8], 'cloth', { sheet: 'dark', opt: { paint: 'dark' } });
m.box('body', 'chest', [-8, 70, -5], [16, 26, 10], 'cloth', { sheet: 'dark', opt: { paint: 'dark', shade: 0.02 } });
m.bone('seam_body', 'body', [0, 68, 0]);
m.box('seam_body', 'seam_waist', [-5, 43, -4], [10, 27, 8], 'light', { i: 0.3, sheet: 'lit', opt: LIT(-0.1) });
m.box('seam_body', 'seam_chest', [-8, 71, -5], [16, 24, 10], 'light', { i: 0.3, sheet: 'lit', opt: LIT(-0.06) });
wraps('body', 'waist_wrap', [0, 0], [10, 8], [[42, 5, 5, 3, 1], [47, 4, -7, -2], [52, 4, 4, 4], [56, 5, -5, -3], [61.5, 4, 8, 2], [66, 4, -4, 3]]);
wraps('body', 'chest_wrap', [0, 0], [16, 10], [[70, 5, -5, 3], [75.4, 4, 7, -3], [80, 5, -9, 2], [85.6, 4, 6, 3], [90, 5, -4, -2]]);
m.box('body', 'sash', [-10, 80, -6], [20, 4, 12], 'cloth', { r: [0, 0, 38], o: [0, 82, 0], i: 0.2, sheet: 'wrap', opt: { shade: 0.06 } }); // la que cruza el pecho
m.box('body', 'collar', [-6, 94, -5], [12, 5, 10], 'cloth', { sheet: 'wrap', opt: { shade: 0.03 } });
patch('body', 'patch_1', [-7, 83, -6.9], [7, 7], 'blue', 7, [[0, 2], [0, 5], [6, 3], [2, 6, 1], [4, 0, 1]]);
patch('body', 'patch_2', [1, 73, -6.9], [6, 8], 'ochre', -6, [[0, 3], [0, 6], [5, 2], [5, 5], [2, 7, 1]]);
patch('body', 'patch_3', [-2, 56, -5.8], [6, 7], 'wine', 4, [[0, 2], [0, 5], [5, 4], [3, 0, 1]]);
patch('body', 'patch_4', [-5, 47, -5.9], [5, 6], 'blue', -9, [[0, 3], [4, 2], [2, 5, 1]]);

// ── El nicho: el trozo de pilar que se ha traído a la espalda ────────────────
m.bone('slab', 'body', [0, 66, 6]);
const stone = (name, at, size, o = {}) => m.box('slab', name, at, size, 'rock', { ...o, sheet: 'stone', opt: { shade: o.shade || 0 } });
stone('slab_low', [-9, 52, 6], [18, 24, 4], { shade: -0.05 });
stone('slab_back', [-11, 74, 6], [22, 44, 5]);
stone('slab_foot_1', [-9, 45, 6.4], [6, 9, 3], { r: [0, 0, 6], o: [-6, 54, 7], shade: -0.08 }); // por abajo se partió
stone('slab_foot_2', [-2, 48, 6.6], [5, 6, 3], { r: [0, 0, -9], o: [0, 54, 7], shade: -0.1 });
stone('slab_foot_3', [4, 41, 6.4], [5, 13, 3], { r: [0, 0, -4], o: [6, 54, 7], shade: -0.06 });
stone('slab_right_side', [10, 80, 0], [4, 40, 9], { shade: 0.03 });
stone('slab_right_chip', [10.4, 73, 1.5], [3, 9, 6], { r: [8, 0, -7], o: [12, 81, 4], shade: -0.04 });
stone('slab_left_side', [-14, 97, 0], [4, 23, 9], { shade: 0.02 }); // a este lado le falta la mitad
stone('slab_left_chip_1', [-13.6, 90, 2], [3, 9, 7], { r: [-6, 0, 8], o: [-12, 98, 4], shade: -0.05 });
stone('slab_left_chip_2', [-13, 76, 4], [4, 9, 6], { r: [0, 0, -5], o: [-11, 80, 6], shade: -0.03 });
stone('slab_top', [-15, 118, -3], [30, 6, 15], { shade: 0.05 });
stone('slab_cap', [-13, 123, -1], [26, 5, 13], { r: [0, 0, 0], shade: 0.08 });
stone('slab_cap_chip_1', [-12, 127, 1], [11, 5, 9], { r: [0, 0, 5], o: [-6, 128, 5], shade: 0.02 });
stone('slab_cap_chip_2', [2, 127, 2], [8, 8, 8], { r: [0, 12, -8], o: [6, 128, 5], shade: 0.05 });
stone('slab_cap_chip_3', [4, 134, 4], [4, 5, 4], { r: [0, 30, -10], o: [6, 134, 5], shade: 0.08 });
m.bone('seam_slab', 'slab', [0, 100, 6]); // el fondo del nicho: la luz le hace de corona
m.box('seam_slab', 'halo', [-8, 92, 5.2], [16, 24, 1], 'light', { sheet: 'lit', opt: LIT(-0.14) });

// ── La cabeza: vendada del todo. Una costura donde iría la boca ──────────────
m.bone('head', 'body', [0, 98, 0]);
m.box('head', 'neck', [-3, 95, -3], [6, 6, 6], 'cloth', { sheet: 'dark', opt: { paint: 'dark' } });
m.box('head', 'skull', [-5, 99, -6], [10, 14, 10], 'cloth', { sheet: 'dark', opt: { paint: 'dark', shade: 0.02 } });
m.bone('seam_head', 'head', [0, 106, -1]);
m.box('seam_head', 'seam_skull', [-5, 100, -6], [10, 12, 10], 'light', { i: 0.3, sheet: 'lit', opt: LIT(0) });
wraps('head', 'head_wrap', [0, -1], [10, 10], [[99, 4, -8, 3], [103.4, 3, 6, -2], [108, 3, -11, 2], [111, 3, 5, -4]]);
m.box('head', 'head_cross', [-6, 105, -7], [12, 3, 12], 'cloth', { r: [0, 0, 32], o: [0, 106.5, -1], i: 0.12, sheet: 'wrap', opt: { shade: 0.06 } });
patch('head', 'patch_5', [-1, 105, -7.9], [5, 5], 'wine', -8, [[0, 2], [4, 3], [2, 4, 1], [2, 0, 1]]);
for (let i = 0; i < 4; i++) m.box('head', `mouth_${i + 1}`, [-3.4 + i * 2, 100 + (i % 2) * 0.4, -7.4], [1, 3, 1], 'cloth', { r: [0, 0, i % 2 ? 14 : -12], o: [-3 + i * 2, 101.5, -7], i: -0.1, sheet: 'thread', opt: { paint: 'thread' } });
for (const [k, n] of [[1, 'right'], [-1, 'left']]) { // dos cabos sueltos, por detrás
    s.build(m, { name: `${n}_tail`, parent: 'head', from: [k * 3, 107, 3], sign: 1, len: i => [7, 8, 7][i], rest: [[10, 50 * k], [-52, 72 * k], [-74, 60 * k]], draw: (i, b, f, L) =>
        m.plate(b, b, [f[0] - 1.5, f[1] - 0.5, f[2] - 0.5], [3, 1, L + 1], 'cloth', { i: 0.02 * i, sheet: 'ribbon', opt: { shade: 0.03 - 0.04 * i } }) });
}

// ── Las vendas de abajo: rodean el altar y se van por el suelo ───────────────
const TL = [15, 14, 13, 9], TURNS = [[-52, 0], [-86, 8], [-70, 30], [-6, 52]], AROUND = [22, 80, 142, 200, 262, 320];
const trail = a => TURNS.map(([rise, off]) => [rise, a + off]);
AROUND.forEach((a, k) => {
    const r = a * Math.PI / 180, wide = k % 2 ? 4 : 6;
    s.build(m, { name: `trail_${k + 1}`, parent: 'body', from: [4 * Math.sin(r), 44, -4 * Math.cos(r)], sign: -1, len: i => TL[i], rest: trail(a), draw: (i, b, f, L) => {
        m.plate(b, b, [f[0] - wide / 2, f[1] - 0.5, f[2] - L - 0.5], [wide, 1, L + 1], 'cloth', { i: 0.03 * (i % 2), sheet: 'ribbon', opt: { shade: [0.02, -0.03, -0.08, -0.12][i] + 0.03 * (k % 3) } });
        if (i === 3) m.plate(b, `${b}_end`, [f[0] - wide / 2 + 1, f[1] - 0.45, f[2] - L - 4], [wide - 2, 1, 4], 'cloth', { sheet: 'ribbon', opt: { shade: -0.16 } });
        if (i === 1 && k % 2 === 0) m.plate(b, `${b}_patch`, [f[0] - 2.5, f[1] + 0.2, f[2] - 9], [5, 1, 6], 'cloth', { r: [0, 8, 0], o: [f[0], f[1], f[2] - 6], sheet: 'patch', opt: { paint: ['ochre', 'blue', 'wine'][k / 2] } });
    } });
});

// ── Los brazos largos: le llegan al altar ───────────────────────────────────
const right = arm({ name: 'right_arm', at: [12, 91, -2], pivot: HIP, len: [27, 26, 9], hint: [1, -0.15, 0.55] });
const left = arm({ name: 'left_arm', at: [-12, 91, -2], pivot: HIP, len: [27, 26, 9], hint: [-1, -0.15, 0.55] });
const HOLD = { R: [19, 46, -7], H: [-72, -8], L: [-19, 48, -9], K: [-66, 10] };
for (const [a, k, n, at, hand] of [[right, 1, 'right', HOLD.R, HOLD.H], [left, -1, 'left', HOLD.L, HOLD.K]]) {
    m.box('body', `${n}_shoulder`, [k > 0 ? 7 : -17, 87, -7], [10, 8, 10], 'cloth', { r: [0, 0, -12 * k], o: [12 * k, 91, -2], sheet: 'wrap', opt: { shade: 0.02 } });
    m.box('body', `${n}_pauldron`, [k > 0 ? 10 : -20, 92, -8], [10, 4, 12], 'rock', { r: [0, 0, -16 * k], o: [12 * k, 91, -2], sheet: 'stone', opt: { shade: 0.04 } }); // cáscara del pilar, que se le ha quedado pegada
    m.box('body', `${n}_pauldron_chip`, [k > 0 ? 17 : -21, 86, -6], [4, 7, 8], 'rock', { r: [0, 0, -16 * k], o: [12 * k, 91, -2], sheet: 'stone', opt: { shade: -0.02 } });
    s.build(m, { name: `${n}_arm`, parent: 'body', from: a.at, sign: -1, len: i => a.len[i], rest: a.aim(at, hand), draw: (i, b, f, L) => {
        const w = [6, 5, 0][i];
        if (i < 2) {
            m.box(b, b, [f[0] - w / 2, f[1] - w / 2, f[2] - L - 1], [w, w, L + 2], 'cloth', { sheet: 'dark', opt: { paint: 'dark' } });
            m.bone(`${n}_seam_${i + 1}`, b, [f[0], f[1], f[2] - L / 2]);
            m.box(`${n}_seam_${i + 1}`, `${n}_seam_${i + 1}`, [f[0] - w / 2, f[1] - w / 2, f[2] - L], [w, w, L], 'light', { i: 0.3, sheet: 'lit', opt: LIT(-0.08) });
            const count = i ? 5 : 5, step = L / count;
            for (let j = 0; j < count; j++) m.box(b, `${b}_wrap_${j + 1}`, [f[0] - w / 2, f[1] - w / 2, f[2] - (j + 1) * step + 0.4], [w, w, 4], 'cloth', { r: [(j % 2 ? 9 : -7), (j % 3 - 1) * 8, 0], o: [f[0], f[1], f[2] - (j + 0.5) * step], i: 0.55 + 0.08 * (j % 2), sheet: 'wrap', opt: { shade: [0, -0.05, 0.05, -0.02, 0.03][j] } });
            if (i === 1) patch(b, `${n}_arm_patch`, [f[0] - 2, f[1] - 1, f[2] - 0.5], [4, 4], k > 0 ? 'ochre' : 'blue', 5, []);
            return;
        }
        m.box(b, `${n}_wrist`, [f[0] - 3, f[1] - 2.5, f[2] - 4], [6, 5, 6], 'cloth', { i: 0.2, sheet: 'wrap', opt: { shade: 0.05 } });
        m.box(b, `${n}_palm`, [f[0] - 4, f[1] - 2, f[2] - L - 1], [8, 4, 8], 'cloth', { sheet: 'wrap' });
        m.bone(`${n}_seam_3`, b, [f[0], f[1], f[2] - 6]);
        m.box(`${n}_seam_3`, `${n}_seam_3`, [f[0] - 4, f[1] - 2, f[2] - L], [8, 4, 7], 'light', { i: 0.35, sheet: 'lit', opt: LIT(0.04) });
        for (let j = 0; j < 4; j++) {
            const x = f[0] - 3.3 + j * 2.2, B = `${n}_finger_${j + 1}`, z = f[2] - L - 0.6, l = [7, 8, 8, 6][j];
            m.bone(B, b, [x, f[1], z], [-6, (1.5 - j) * 6, 0]);
            m.box(B, B, [x - 1, f[1] - 1, z - l], [2, 2, l + 1], 'cloth', { i: 0.12, sheet: 'wrap', opt: { shade: 0.02 * (j % 2) } });
            m.bone(`${B}_tip`, B, [x, f[1], z - l + 0.5], [-16, 0, 0]);
            m.box(`${B}_tip`, `${B}_tip`, [x - 1, f[1] - 1, z - 2 * l + 1], [2, 2, l], 'cloth', { i: -0.05, sheet: 'dark', opt: { paint: 'dark', shade: 0.06 } });
            m.box(`${B}_tip`, `${B}_ring`, [x - 1, f[1] - 1, z - l - 2], [2, 2, 2], 'cloth', { i: 0.16, sheet: 'wrap' });
        }
        m.bone(`${n}_thumb`, b, [f[0] - 3.6 * k, f[1], f[2] - 3], [-10, 40 * -k, 0]);
        m.box(`${n}_thumb`, `${n}_thumb`, [f[0] - 3.6 * k - 1, f[1] - 1, f[2] - 11], [2, 2, 9], 'cloth', { i: 0.1, sheet: 'wrap', opt: { shade: -0.03 } });
    } });
}

// ── Los brazos cortos: la aguja y el hilo ───────────────────────────────────
const sewR = arm({ name: 'right_sew', at: [6, 80, -5], pivot: HIP, len: [11, 11, 4], hint: [1, -0.8, -0.1] });
const sewL = arm({ name: 'left_sew', at: [-6, 80, -5], pivot: HIP, len: [11, 11, 4], hint: [-1, -0.8, -0.1] });
const SEW = { R: [6, 67, -13], H: [-12, -58], L: [-6, 63, -11], K: [10, 66] }, STITCH = [1, 64, -6.4];
for (const [a, k, n, at, hand] of [[sewR, 1, 'right', SEW.R, SEW.H], [sewL, -1, 'left', SEW.L, SEW.K]]) {
    s.build(m, { name: `${n}_sew`, parent: 'body', from: a.at, sign: -1, len: i => a.len[i], rest: a.aim(at, hand), draw: (i, b, f, L) => {
        if (i < 2) {
            m.box(b, b, [f[0] - 1.5, f[1] - 1.5, f[2] - L], [3, 3, L + 1], 'cloth', { sheet: 'dark', opt: { paint: 'dark' } });
            [1, 5, 8].forEach((z, j) => m.box(b, `${b}_wrap_${j + 1}`, [f[0] - 1.5, f[1] - 1.5, f[2] - z - 3], [3, 3, 3], 'cloth', { r: [j % 2 ? 10 : -8, 0, 0], o: [f[0], f[1], f[2] - z - 1.5], i: 0.35, sheet: 'wrap', opt: { shade: 0.03 * j } }));
            return;
        }
        m.box(b, `${b}_hand`, [f[0] - 2, f[1] - 1.5, f[2] - L], [4, 3, 5], 'cloth', { i: 0.1, sheet: 'wrap', opt: { shade: 0.04 } });
        for (let j = 0; j < 3; j++) m.box(b, `${b}_finger_${j + 1}`, [f[0] - 1.9 + j * 1.4, f[1] - 1.3, f[2] - L - 3], [1, 2, 4], 'cloth', { r: [16, 0, 0], o: [f[0], f[1], f[2] - L], sheet: 'wrap', opt: { shade: -0.02 } });
        if (k < 0) return;
        const o = [f[0], f[1], f[2] - L - 1]; // la aguja, larga como un antebrazo y un poco curva, cruzada en la mano
        m.bone('needle', b, o, [8, -20, 0]);
        m.box('needle', 'needle_mid', [o[0] - 5, o[1] - 0.5, o[2] - 0.5], [10, 1, 1], 'iron', { i: 0.12, sheet: 'iron', opt: { shade: 0.06 } });
        m.box('needle', 'needle_tip', [o[0] - 12, o[1] - 0.5, o[2] - 0.5], [8, 1, 1], 'iron', { r: [0, -16, 0], o: [o[0] - 5, o[1], o[2]], i: -0.1, sheet: 'iron', opt: { shade: 0.12 } });
        m.box('needle', 'needle_eye_top', [o[0] + 4.6, o[1] + 0.5, o[2] - 0.5], [4, 1, 1], 'iron', { sheet: 'iron' });
        m.box('needle', 'needle_eye_low', [o[0] + 4.6, o[1] - 1.5, o[2] - 0.5], [4, 1, 1], 'iron', { sheet: 'iron', opt: { shade: -0.06 } });
        m.box('needle', 'needle_eye_end', [o[0] + 8, o[1] - 1.5, o[2] - 0.5], [1, 3, 1], 'iron', { sheet: 'iron', opt: { shade: 0.04 } });
    } });
}
s.build(m, { name: 'thread', parent: 'body', from: STITCH, sign: -1, len: 10, rest: [[0, 0]], draw: (i, b, f, L) => m.box(b, b, [f[0] - 0.5, f[1] - 0.5, f[2] - L], [1, 1, L], 'cloth', { i: -0.2, sheet: 'thread', opt: { paint: 'thread', shade: 0.08 } }) });

const used = m.pack([/^stone$/, /^dark$/, /^wrap$/, /^lit$/, /^ribbon$/, /^patch$/, /^thread$/, /^iron$/]);
require('./pilardeath_mueve')(m, { right, left, HOLD, sewR, sewL, SEW, STITCH, AROUND, TURNS, trail });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
