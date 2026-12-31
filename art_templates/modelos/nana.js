// Nana, la que canta. Una cuna de hueso que se mece sobre el altar y, dentro, algo muy grande envuelto en una colcha de retales, con un gorro de dormir. Bajo la
// capucha no hay cara: hay una boca. Lo que se ve de lejos son las manos, enormes, que llevan el compás, y los juguetes que les cuelgan de los hilos.
// Cuando toca estarse quieto se lleva un dedo a los labios y se para todo, la cuna también. Cuando te toca a ti, se pone la mano detrás de la oreja que no tiene.
//
// Va al doble en el juego. El altar queda a la vista entre los dos balancines; el móvil grande de la guarida cuelga muy por encima.
'use strict';
const { Model } = require('./taller');
const s = require('./serpiente');
const { arm } = require('./brazos');
const m = new Model('nana', [256, 512]);
m.paint = {
    bone: ['1c1510', '40332a', '6b5944', '968064', 'bda98a', 'e4d6b8'],
    slick: ['281214', '50282b', '7a4544', 'a06b66', 'c39389', 'e6c4b6'],
    lip: ['1e0406', '3f080e', '65121a', '8c2529', 'b24a46', 'dc8a7e'],
    maw: ['0a0204', '1c050a', '360b13', '5a1620', '7e2830'],
    cloth: ['0d1016', '181e28', '28323f', '3d4a5a', '5a6a7a', '87959f'],
    rose: ['1b0d13', '311a23', '4c2b36', '6c434d', '906469', 'bd9592'],
    cream: ['1f1a12', '3b3222', '5e5139', '837455', 'a89a78', 'd3c8a8'],
    gold: ['2e1c08', '5c3c10', '916622', 'c0923e', 'e2bf6c', 'fff0be'],
    light: ['5a3a08', 'a87418', 'e6b440', 'ffdc84', 'fff6d4'],
    glow: ['5a3a08', 'a87418', 'e6b440', 'ffdc84', 'fff6d4'],
};
const R0 = 60, QUILT = ['cloth', 'rose', 'cream'];
m.bone('root', null, [0, 0, 0]);
m.bone('rock', 'root', [0, R0, 0]);

// ── La cuna: dos balancines, cuatro patas y una caja de barrotes ─────────────
for (const [k, side] of [[1, 'right'], [-1, 'left']]) {
    const x = k * 15;
    [-30, -20, -10, 0, 10, 20, 30].forEach((a, i) => m.box('rock', `${side}_runner_${i + 1}`, [x - 2, 0, -6], [4, 4, 12], 'bone', { r: [a, 0, 0], o: [x, R0, 0], i: -0.05 * (i % 2), sheet: 'bone', opt: { shade: -0.04 + 0.03 * (i % 2) } }));
    for (const a of [-40, 40]) {
        m.box('rock', `${side}_curl_${a > 0 ? 2 : 1}`, [x - 1.5, 0.6, -5], [3, 3, 11], 'bone', { r: [a, 0, 0], o: [x, R0, 0], sheet: 'bone', opt: { shade: 0.03 } });
        m.box('rock', `${side}_knob_${a > 0 ? 2 : 1}`, [x - 2.5, 0, Math.sign(a) * 6.5 - 2.5], [5, 5, 5], 'bone', { r: [a, 0, 0], o: [x, R0, 0], sheet: 'bone', opt: { shade: 0.08 } });
    }
    for (const z of [-13, 13]) m.box('rock', `${side}_post_${z > 0 ? 2 : 1}`, [x - 1.5, 3, z - 1.5], [3, 27, 3], 'bone', { sheet: 'bone' });
    for (let i = 0; i < 7; i++) m.box('rock', `${side}_bar_${i + 1}`, [x - 1, 30, -15 + i * 5 - 1], [2, 15, 2], 'bone', { r: [0, 0, -12 * k], o: [x, 30, 0], sheet: 'bone', opt: { shade: 0.05 * (i % 2) - 0.03 } });
    m.box('rock', `${side}_rail`, [x - 2, 44, -19], [4, 3, 37], 'bone', { r: [0, 0, -12 * k], o: [x, 30, 0], sheet: 'bone', opt: { shade: 0.05 } });
}
for (const a of [-22, 22]) m.box('rock', `cross_${a > 0 ? 2 : 1}`, [-15, 0.6, -1.5], [30, 3, 3], 'bone', { r: [a, 0, 0], o: [0, R0, 0], sheet: 'bone', opt: { shade: -0.08 } });
m.box('rock', 'floor', [-15, 28, -18], [30, 3, 36], 'bone', { sheet: 'bone', opt: { shade: -0.12 } });
[-10, -5, 0, 5, 10].forEach((x, i) => m.box('rock', `front_bar_${i + 1}`, [x - 1, 30, -18], [2, 11, 2], 'bone', { r: [-12, 0, 0], o: [x, 30, -17], sheet: 'bone' }));
m.box('rock', 'front_rail', [-17, 40, -18.5], [34, 3, 3], 'bone', { r: [-12, 0, 0], o: [0, 30, -17], sheet: 'bone', opt: { shade: 0.06 } });
[[-16, 30, 32, 18], [-12, 47, 24, 6], [-7, 52, 14, 5]].forEach(([x, y, w, h], i) => m.box('rock', `board_${i + 1}`, [x, y, 16], [w, h, 2], 'bone', { r: [-10, 0, 0], o: [0, 30, 17], i: -0.05 * i, sheet: 'bone', opt: { shade: -0.05 } }));

// ── La colcha: retales cosidos, cada uno de su color ───────────────────────
const patch = (bone, name, at, size, k, o = {}) => m.plate(bone, name, at, size, 'cloth', { ...o, i: 0.02 * (k % 3), sheet: 'quilt', opt: { paint: QUILT[k % 3], shade: 0.03 * (k % 2) - 0.02 } });
m.bone('sway', 'rock', [0, 40, 4]);
m.box('rock', 'bedding', [-14, 30, -16], [28, 10, 31], 'cloth', { sheet: 'cloth', opt: { paint: 'cream', shade: -0.1 } });
m.bone('drape', 'rock', [0, 42, -20.5], [4, 0, 0]); // lo que se sale por delante
for (let i = 0; i < 3; i++) for (let j = 0; j < 2; j++) patch('drape', `drape_${i}${j}`, [-10.5 + i * 7, 35 - j * 7 - (i === 1 ? 1 : 0), -22], [7, 7, 1], i + j * 2 + 1);
m.box('drape', 'drape_top', [-10, 41.4, -22.2], [20, 2, 6], 'cloth', { sheet: 'cloth', opt: { paint: 'rose' } });
m.box('sway', 'belly', [-12, 38, -9], [24, 18, 21], 'cloth', { sheet: 'cloth', opt: { shade: -0.1 } });
for (let j = 0; j < 2; j++) {
    for (let i = 0; i < 3; i++) { patch('sway', `belly_front_${i}${j}`, [-12 + i * 8, 39 + j * 8, -9.7], [8, 8, 1], i + j); patch('sway', `belly_back_${i}${j}`, [-12 + i * 8, 39 + j * 8, 11.7], [8, 8, 1], i + j + 1); }
    for (let i = 0; i < 2; i++) for (const k of [1, -1]) patch('sway', `${k > 0 ? 'right' : 'left'}_belly_${i}${j}`, [k > 0 ? 11.7 : -12.7, 39 + j * 8, -9 + i * 10], [1, 8, 10], i * 2 + j);
}
m.box('sway', 'shoulders', [-12, 60, -3], [24, 7, 9], 'cloth', { sheet: 'cloth', opt: { paint: 'rose', shade: -0.1 } }); // de aquí cuelgan los brazos
m.bone('chest', 'sway', [0, 55, 4]);
m.box('chest', 'chest', [-10, 54, -6], [20, 14, 17], 'cloth', { sheet: 'cloth', opt: { shade: -0.08 } });
for (let j = 0; j < 2; j++) for (let i = 0; i < 3; i++) { patch('chest', `chest_front_${i}${j}`, [-10.5 + i * 7, 54.6 + j * 7, -6.8], [7, 7, 1], i + j + 2); patch('chest', `chest_back_${i}${j}`, [-10.5 + i * 7, 54.6 + j * 7, 10.8], [7, 7, 1], i + j); }
m.box('chest', 'collar', [-11, 66, -7.5], [22, 5, 19], 'cloth', { sheet: 'cloth', opt: { paint: 'rose', shade: 0.03 } });
for (const k of [1, -1]) m.box('chest', `${k > 0 ? 'right' : 'left'}_shawl`, [k > 0 ? 7 : -17, 56, -6], [10, 13, 15], 'cloth', { r: [0, 0, 16 * k], o: [k * 9, 68, 0], sheet: 'cloth', opt: { paint: 'rose', shade: -0.05 } });

// ── La cabeza: una capucha, un gorro de dormir y una boca. Nada más ──────────
m.bone('head', 'chest', [0, 69, 3]);
m.box('head', 'hood_back', [-9, 69, 6], [18, 22, 3], 'cloth', { sheet: 'cloth' });
for (const k of [1, -1]) {
    const n = k > 0 ? 'right' : 'left';
    m.box('head', `${n}_hood`, [k > 0 ? 7 : -10, 68, -8], [3, 21, 15], 'cloth', { sheet: 'cloth', opt: { shade: 0.02 } });
    m.box('head', `${n}_hem`, [k > 0 ? 6 : -10, 68, -9.4], [4, 22, 2], 'cloth', { i: 0.05, sheet: 'cloth', opt: { paint: 'cream' } });
}
m.box('head', 'hood_top', [-9.5, 88, -8], [19, 4, 16], 'cloth', { sheet: 'cloth', opt: { shade: 0.06 } });
m.box('head', 'hood_brim', [-10, 88, -10], [20, 4, 3], 'cloth', { i: 0.1, sheet: 'cloth', opt: { paint: 'cream', shade: 0.04 } });
m.box('head', 'hood_crown', [-7, 91, -5], [14, 4, 12], 'cloth', { sheet: 'cloth', opt: { shade: 0.08 } });
[[10, 9, [58, 0, 10]], [8, 10, [44, 0, 14]], [5, 10, [34, 0, 0]]].forEach(([w, h, r], i) => { // el gorro, que se dobla hacia atrás y cae
    const b = `cap_${i + 1}`, y = 94 + [0, 8, 17][i];
    m.bone(b, i ? `cap_${i}` : 'head', [0, y, 1], r);
    m.box(b, b, [-w / 2, y - 1, 1 - w / 2], [w, h, w], 'cloth', { r: [0, i * 20, 0], o: [0, y, 1], sheet: 'cloth', opt: { paint: i === 1 ? 'cream' : 'cloth', shade: 0.05 } });
    if (i === 2) { m.box(b, 'pom', [-3.5, y + 8, -2.5], [7, 7, 7], 'cloth', { sheet: 'cloth', opt: { paint: 'cream', shade: 0.06 } }); m.box(b, 'pom_cross', [-3.5, y + 8, -2.5], [7, 7, 7], 'cloth', { r: [0, 45, 0], o: [0, y, 1], i: -0.5, sheet: 'cloth', opt: { paint: 'cream' } }); }
});
m.box('head', 'face', [-7, 78, -6.5], [14, 11, 13], 'slick', { sheet: 'skin' });
m.box('head', 'cheek', [-6.5, 70, -1], [13, 9, 7], 'slick', { sheet: 'skin', opt: { shade: -0.12 } });
m.box('head', 'gullet', [-5.5, 72, -4], [11, 8, 6], 'maw', { sheet: 'mouth', opt: { shade: 0.08 } });
m.box('head', 'lip_top', [-6.5, 77.4, -8], [13, 2, 4], 'slick', { sheet: 'mouth', opt: { paint: 'lip', shade: 0.04 } });
m.box('head', 'lip_bow', [-2.5, 78.6, -8.3], [5, 2, 3], 'slick', { sheet: 'mouth', opt: { paint: 'lip', shade: 0.08 } });
for (let i = 0; i < 6; i++) m.box('head', `tooth_top_${i + 1}`, [-5.4 + i * 1.8, 75.6 - (i % 5 ? 0 : -0.6), -7.4], [2, 3, 1], 'bone', { i: -0.12, sheet: 'mouth', opt: { shade: 0.1 } });
m.bone('jaw', 'head', [0, 76, 4]);
m.box('jaw', 'jaw', [-6, 69, -7], [12, 6, 11], 'slick', { sheet: 'skin', opt: { shade: -0.03 } });
m.box('jaw', 'lip_low', [-6, 74.6, -8], [12, 3, 4], 'slick', { sheet: 'mouth', opt: { paint: 'lip' } });
for (let i = 0; i < 5; i++) m.box('jaw', `tooth_low_${i + 1}`, [-4.5 + i * 1.8, 75, -6.2], [2, 3, 1], 'bone', { i: -0.14, sheet: 'mouth', opt: { shade: 0.05 } });
m.bone('tongue', 'jaw', [0, 74, 1]);
m.box('tongue', 'tongue', [-3, 73.4, -5], [6, 2, 7], 'slick', { sheet: 'mouth', opt: { paint: 'lip', shade: 0.1 } });

// ── Las manos: brazos de nada y manos como mesas ─────────────────────────────
const right = arm({ name: 'right_arm', at: [11, 64, 0], pivot: [0, 40, 4], len: [20, 21, 12], hint: [1, -0.45, 0.35] });
const HOLD = { R: [25, 64, -24], H: [6, -12] }, SPAN = [9, 8];
const rest = right.aim(HOLD.R, HOLD.H);
s.build(m, { name: 'right_arm', parent: 'sway', from: right.at, sign: -1, len: i => right.len[i], rest, draw: (i, b, f, L) => {
    if (i === 0) { m.box(b, b, [f[0] - 4.5, f[1] - 4.5, f[2] - L - 1], [9, 9, L + 4], 'cloth', { sheet: 'cloth', opt: { shade: -0.03 } }); m.box(b, `${b}_cuff`, [f[0] - 5.5, f[1] - 6, f[2] - L - 4], [11, 12, 6], 'cloth', { sheet: 'cloth', opt: { paint: 'cream' } }); return; }
    if (i === 1) { m.box(b, b, [f[0] - 2.5, f[1] - 2.5, f[2] - L - 1], [5, 5, L + 3], 'slick', { sheet: 'skin', opt: { shade: -0.08 } }); m.box(b, `${b}_sleeve`, [f[0] - 4, f[1] - 6, f[2] - 9], [8, 10, 10], 'cloth', { i: -0.1, sheet: 'cloth', opt: { shade: -0.12 } }); return; }
    m.box(b, `${b}_wrist`, [f[0] - 4, f[1] - 2.5, f[2] - 4], [8, 5, 6], 'slick', { sheet: 'skin', opt: { shade: -0.04 } });
    m.box(b, `${b}_palm`, [f[0] - 7, f[1] - 3, f[2] - L - 2], [14, 6, 12], 'slick', { sheet: 'skin' });
    for (let j = 0; j < 4; j++) {
        const x = f[0] - 5.2 + j * 3.5, z = f[2] - L - 1.4, B = `right_finger_${j + 1}`, k = [0.9, 1, 1, 0.8][j];
        m.bone(B, b, [x, f[1], z], [-8, (1.5 - j) * 6, 0]);
        m.box(B, B, [x - 1.5, f[1] - 2, z - SPAN[0]], [3, 4, SPAN[0] + 1], 'slick', { i: 0.1 * k, sheet: 'skin', opt: { shade: 0.02 } });
        m.box(B, `${B}_knuckle`, [x - 1.5, f[1] + 1, z - 2], [3, 2, 4], 'slick', { i: 0.15, sheet: 'skin', opt: { shade: 0.1 } });
        m.bone(`${B}_tip`, B, [x, f[1], z - SPAN[0] + 0.6], [-14, 0, 0]);
        m.box(`${B}_tip`, `${B}_tip`, [x - 1.5, f[1] - 2, z - SPAN[0] - SPAN[1] + 1], [3, 4, SPAN[1]], 'slick', { i: -0.15, sheet: 'skin', opt: { shade: 0.05 } });
        m.box(`${B}_tip`, `${B}_nail`, [x - 1, f[1] + 1.2, z - SPAN[0] - SPAN[1] - 0.6], [2, 1, 4], 'bone', { sheet: 'mouth', opt: { shade: 0.02 } });
    }
    m.bone('right_thumb', b, [f[0] - 6, f[1] - 1, f[2] - 4], [-10, 46, 0]);
    m.box('right_thumb', 'right_thumb', [f[0] - 8, f[1] - 3, f[2] - 14], [4, 4, 11], 'slick', { sheet: 'skin', opt: { shade: 0.03 } });
} });
// Los hilos y lo que cuelga de ellos: siempre a plomo, vaya como vaya la mano
const HAND = [right.at[0], right.at[1], right.at[2] - 41], THREADS = [[-4.5, -10, 11, 'moon'], [0.5, -5, 19, 'ball'], [5, -11, 14, 'star']];
const plumb = s.angles(-1, [...rest, [-90, rest[2][1]]])[3];
THREADS.forEach(([x, z, L, toy], i) => {
    const b = `right_thread_${i + 1}`, f = [HAND[0] + x, HAND[1] - 2.5, HAND[2] + z], e = f[2] - L;
    m.bone(b, 'right_arm_3', f, plumb.map(v => Math.round(v * 1000) / 1000));
    m.box(b, b, [f[0] - 0.5, f[1] - 0.5, e], [1, 1, L + 1], 'cloth', { i: -0.2, sheet: 'toy', opt: { paint: 'cream' } });
    if (toy === 'ball') { m.box(b, `${b}_ball`, [f[0] - 3.5, f[1] - 3.5, e - 6.5], [7, 7, 7], 'cloth', { sheet: 'toy', opt: { paint: 'rose', shade: 0.06 } }); m.box(b, `${b}_band`, [f[0] - 4, f[1] - 4, e - 4], [8, 8, 2], 'gold', { sheet: 'toy' }); }
    if (toy === 'moon') [[0, 0, 0], [-2.2, -2.6, 38], [-2.2, 2.6, -38]].forEach(([dx, dz, a], k) => m.box(b, `${b}_moon_${k + 1}`, [f[0] - 1.5 - dx, f[1] - 1, e - 5.5 + dz], [3, 2, 5], 'gold', { r: [0, a, 0], o: [f[0] - dx, f[1], e - 3 + dz], sheet: 'toy', opt: { shade: 0.03 * k } }));
    if (toy === 'star') { [0, 45].forEach(a => m.box(b, `${b}_star_${a}`, [f[0] - 2.5, f[1] - 1, e - 5], [5, 2, 5], 'light', { r: [0, a, 0], o: [f[0], f[1], e - 2.5], i: a ? 0.15 : 0, sheet: 'toy', opt: { glow: true, shade: a ? -0.08 : 0.02 } })); }
});
m.mirror();

const used = m.pack([/^cloth$/, /^bone$/, /^skin$/, /^quilt$/, /^mouth$/, /^toy$/]);
require('./nana_mueve')(m, { right, HOLD, R0, THREADS });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
