// Tizne, el martillo. Sale del altar como el humo de una brasa mal apagada: un mandil de herrero, un yugo por hombros y una careta de hierro, y dentro nadie,
// solo hollín y un ascua. Un brazo es enorme y lleva el martillo; el otro es flaco y hace de yunque. Golpea su propia mano, sin parar y sin acertar con el
// compás: es lo que oyó Osk, que era herrero. Del cinto le cuelgan chapas de latón a medio fundir, de quienes pasaron antes.
//
// Va al doble en el juego. Flota: por debajo queda el altar y por encima, colgado de sus cadenas, el martillo grande de la guarida.
'use strict';
const { Model } = require('./taller');
const s = require('./serpiente');
const { arm } = require('./brazos');
const m = new Model('tizne', [256, 240]);
m.paint = {
    smoke: ['050406', '0e0b10', '1a161d', '2a252f', '403944', '685e66'],
    cloth: ['0f0805', '1f100a', '331c12', '4c2d1c', '6b452b', '9c744a'],
    iron: ['07080a', '111418', '1d2126', '2f353b', '4c555c', '8a9599'],
    bark: ['140d0a', '291a13', '452f20', '684a32', '8d6a49', 'b99a70'],
    gold: ['1e1105', '3f280b', '6b4816', '946b28', 'bd954a', 'ead193'],
    light: ['5c1003', 'ad2c08', 'ee5f18', 'ffa244', 'ffe6ac'],
    glow: ['5c1003', 'ad2c08', 'ee5f18', 'ffa244', 'ffe6ac'],
};
const LIT = shade => ({ glow: true, shade });
const HIP = [0, 46, 2];
m.bone('root', null, [0, 0, 0]);
m.bone('spin', 'root', [0, 0, 0]);
m.bone('body', 'spin', HIP);

// ── El humo: sube del altar, se retuerce y llega hasta los hombros. No hay más cuerpo que este ─
const TAIL = [[-78, 180], [-86, 0], [-64, 40], [-80, -30]], TW = [9, 7, 5, 3], TL = [7, 7, 7, 6];
s.build(m, { name: 'tail', parent: 'body', from: [0, 48, 1], sign: -1, len: i => TL[i], rest: TAIL, draw: (i, b, f, L) => {
    const w = TW[i];
    m.box(b, b, [f[0] - w / 2, f[1] - w / 2, f[2] - L], [w, w, L + 1], 'smoke', { sheet: 'smoke', opt: { shade: -0.02 * i } });
    if (i < 3) m.box(b, `${b}_twist`, [f[0] - w / 2, f[1] - w / 2, f[2] - L + 0.5], [w, w, L], 'smoke', { r: [0, 0, 45], o: f, i: -0.4, sheet: 'smoke', opt: { shade: 0.05 } });
    if (i < 3) m.box(b, `${b}_ember`, [f[0] + (i % 2 ? -1 : 0), f[1] + w / 2 - 0.4, f[2] - L + 1], [1, 1, 4], 'light', { sheet: 'lit', opt: LIT(-0.12) });
} });
[[48, 10, 7, 10], [57, 10, 6, 40], [66, 10, 7, 75]].forEach(([y, h, w, a], i) => {
    m.box('body', `spine_${i + 1}`, [-w / 2, y, 1 - w / 2], [w, h, w], 'smoke', { r: [0, a, 0], o: [0, y, 1], sheet: 'smoke', opt: { shade: 0.02 } });
    m.box('body', `spine_${i + 1}_twist`, [-w / 2, y, 1 - w / 2], [w, h, w], 'smoke', { r: [0, a + 45, 0], o: [0, y, 1], i: -0.5, sheet: 'smoke', opt: { shade: -0.05 } });
});
m.bone('heart', 'body', [0, 63, 1]); // el ascua del pecho: de frente la tapa el mandil; de lado y por detrás se ve que es lo único que hay
m.box('heart', 'heart', [-4, 59, -3], [8, 8, 8], 'light', { sheet: 'lit', opt: LIT(-0.06) });
m.box('heart', 'heart_cross', [-4, 59.5, -3], [8, 7, 8], 'light', { r: [0, 45, 0], o: [0, 63, 1], i: -0.4, sheet: 'lit', opt: LIT(-0.16) });

// ── El yugo y las hombreras ────────────────────────────────────────────────
m.box('body', 'yoke', [-17, 73, -3], [34, 5, 6], 'bark', { sheet: 'wood' });
m.box('body', 'yoke_neck', [-6, 76.6, -3.5], [12, 3, 7], 'bark', { sheet: 'wood', opt: { shade: 0.05 } });
for (const x of [-9, 8]) m.box('body', `yoke_band_${x > 0 ? 1 : 2}`, [x - 1, 72.6, -3.5], [3, 6, 7], 'iron', { sheet: 'iron' });
m.box('body', 'right_pad', [12, 74, -7], [14, 8, 14], 'iron', { r: [0, 0, -10], o: [19, 76, 0], sheet: 'iron' });
m.box('body', 'right_pad_top', [14, 81, -5], [10, 4, 10], 'iron', { r: [0, 0, -10], o: [19, 76, 0], sheet: 'iron', opt: { shade: 0.06 } });
m.box('body', 'right_pad_rim', [11, 73, -8], [16, 3, 16], 'iron', { r: [0, 0, -10], o: [19, 76, 0], sheet: 'iron', opt: { shade: -0.08 } });
m.box('body', 'left_pad', [-23, 74, -5], [9, 6, 10], 'iron', { r: [0, 0, 14], o: [-18, 76, 0], sheet: 'iron', opt: { shade: -0.03 } });
m.box('body', 'left_pad_rim', [-24, 73, -5.5], [10, 2, 11], 'iron', { r: [0, 0, 14], o: [-18, 76, 0], sheet: 'iron', opt: { shade: -0.1 } });
[[11, 4], [-12, 3]].forEach(([x, n], k) => { // dos cadenas partidas, por detrás
    for (let i = 0; i < n; i++) {
        const b = `chain_${k + 1}_${i + 1}`, y = 73 - i * 6;
        m.bone(b, i ? `chain_${k + 1}_${i}` : 'body', [x, y, 3]);
        m.box(b, b, [x - (i % 2 ? 0.5 : 1.5), y - 7, 3 - (i % 2 ? 1.5 : 0.5)], i % 2 ? [1, 8, 3] : [3, 8, 1], 'iron', { sheet: 'iron', opt: { shade: 0.05 } });
    }
});

// ── El mandil: peto, cinto y faldón. Por detrás está abierto y se ve el revés ─
m.box('body', 'bib', [-6, 53, -8], [12, 19, 1], 'cloth', { sheet: 'hide' });
for (const k of [1, -1]) {
    const n = k > 0 ? 'right' : 'left';
    m.box('body', `${n}_bib_side`, [k > 0 ? 6 : -11, 53, -8], [5, 17, 1], 'cloth', { r: [0, -34 * k, 0], o: [6 * k, 60, -7.5], sheet: 'hide', opt: { shade: -0.05 } });
    m.box('body', `${n}_strap`, [k * 4 - 1.5, 70, -7.8], [3, 9, 1], 'cloth', { r: [-34, 0, 0], o: [k * 4, 71, -7.5], sheet: 'hide', opt: { shade: 0.08 } });
    m.box('body', `${n}_buckle`, [k * 4 - 2, 68.6, -8.7], [4, 3, 1], 'gold', { sheet: 'brass' });
    m.box('body', `${n}_belt`, [k > 0 ? 9 : -11, 50, -7], [2, 4, 12], 'cloth', { sheet: 'hide', opt: { shade: -0.12 } });
    m.bone(`${n}_string`, 'body', [k * 3, 52, 5.5], [0, 0, 10 * k]);
    m.plate(`${n}_string`, `${n}_string`, [k * 3 - 1, 38, 5.4], [2, 14, 1], 'cloth', { sheet: 'hide', opt: { shade: 0.02 } });
}
m.box('body', 'belt', [-10, 50, -9], [20, 4, 2], 'cloth', { sheet: 'hide', opt: { shade: -0.12 } });
m.box('body', 'belt_back', [-10, 50, 4], [20, 4, 2], 'cloth', { sheet: 'hide', opt: { shade: -0.14 } });
m.box('body', 'clasp', [-3, 49.5, -9.6], [6, 5, 1], 'iron', { sheet: 'iron', opt: { shade: 0.08 } });
m.box('body', 'pocket', [-5, 55, -8.8], [8, 6, 1], 'cloth', { r: [0, 0, 3], sheet: 'hide', opt: { shade: 0.08 } });
[[-7.6, 4], [-4.6, 5], [5, 4], [8, 5]].forEach(([x, h], i) => {
    m.bone(`tag_${i + 1}`, 'body', [x, 50.4, -9.4], [0, 0, [8, -5, 4, -9][i]]);
    m.box(`tag_${i + 1}`, `tag_${i + 1}`, [x - 1.5, 50.6 - h, -10], [3, h, 1], 'gold', { sheet: 'brass', opt: { shade: [-0.08, 0.02, -0.02, -0.1][i] } });
});
m.bone('skirt', 'body', [0, 51, -7]);
[[0, -6, 12, 0], [1, 5.4, 9, -30], [2, -14.4, 9, 30]].forEach(([k, x, w, yaw]) => { // tres paños, y cada uno acaba en tiras quemadas
    const a = `skirt_${k + 1}`, px = [0, 6, -6][k];
    m.bone(a, 'skirt', [px, 51, -7.5], [0, yaw, 0]);
    m.box(a, a, [x, 38, -8], [w, 13, 1], 'cloth', { i: -0.04 * k, sheet: 'hide', opt: { shade: [-0.02, -0.08, -0.06][k] } });
    m.bone(`${a}_low`, a, [px, 38.5, -7.5]);
    const n = w / 3;
    for (let i = 0; i < n; i++) {
        const h = [[13, 9, 12, 7], [8, 12, 6], [6, 11, 9]][k][i];
        m.box(`${a}_low`, `${a}_strip_${i + 1}`, [x + i * 3, 38.6 - h, -8], [3, h, 1], 'cloth', { r: [0, 0, (i - (n - 1) / 2) * -3], o: [x + i * 3 + 1.5, 38, -7.5], i: -0.05 * (i % 2) - 0.04 * k, sheet: 'hide', opt: { shade: -0.12 + 0.05 * (i % 2) } });
        m.box(`${a}_low`, `${a}_burn_${i + 1}`, [x + i * 3 + 0.5 * (i % 2), 38.3 - h, -8], [i % 2 ? 2 : 3, 1, 1], 'light', { r: [0, 0, (i - (n - 1) / 2) * -3], o: [x + i * 3 + 1.5, 38, -7.5], i: 0.08, sheet: 'lit', opt: LIT(-0.18) });
    }
});

// ── La careta. Detrás no hay cara: hollín con un ascua dentro ────────────────
m.bone('head', 'body', [0, 80, -1]);
m.box('head', 'neck', [-2.5, 77, -3], [5, 7, 5], 'smoke', { sheet: 'smoke', opt: { shade: -0.04 } });
m.box('head', 'soot', [-5, 83, -6], [10, 11, 10], 'smoke', { sheet: 'smoke' });
m.box('head', 'soot_twist', [-5, 84, -6], [10, 9, 10], 'smoke', { r: [0, 45, 0], o: [0, 88, -1], i: -0.8, sheet: 'smoke', opt: { shade: 0.06 } });
m.bone('ember', 'head', [0, 88.5, -5.6]);
m.box('ember', 'ember', [-2, 86.5, -7], [4, 4, 3], 'light', { sheet: 'lit', opt: LIT(0.1) });
m.box('ember', 'ember_cross', [-2, 86.5, -6.8], [4, 4, 2], 'light', { r: [0, 0, 45], o: [0, 88.5, -6], i: 0.1, sheet: 'lit', opt: LIT(-0.06) });
m.bone('visor', 'head', [0, 91, -1]);
m.box('visor', 'visor_band', [-6.5, 90, -7], [13, 3, 13], 'iron', { i: -0.05, sheet: 'iron', opt: { shade: -0.04 } });
for (const k of [1, -1]) {
    const n = k > 0 ? 'right' : 'left', h = k > 0 ? 9 : 7; // la izquierda está partida por abajo
    m.box('visor', `${n}_plate_top`, [k > 0 ? 0 : -8, 90, -10], [8, 6, 2], 'iron', { r: [0, -26 * k, 0], o: [0, 90, -9.5], sheet: 'iron', opt: { shade: 0.06 } });
    m.box('visor', `${n}_plate`, [k > 0 ? 0 : -8, 88.6 - h, -10], [8, h, 2], 'iron', { r: [0, -26 * k, 0], o: [0, 90, -9.5], sheet: 'iron', opt: { shade: k > 0 ? 0 : -0.05 } });
    m.box('visor', `${n}_slit`, [k > 0 ? 0 : -7, 88, -9.4], [7, 3, 1], 'light', { r: [0, -26 * k, 0], o: [0, 90, -9.5], sheet: 'lit', opt: LIT(0.04) });
    m.box('visor', `${n}_bolt`, [k > 0 ? 6 : -8, 89.5, -2.5], [2, 4, 4], 'iron', { sheet: 'iron', opt: { shade: 0.12 } });
}
m.box('visor', 'visor_ridge', [-1, 79, -11], [2, 17, 2], 'iron', { sheet: 'iron', opt: { shade: 0.1 } });
[[-1, 94, 0, 7, 8, [24, 0, 0]], [0, 101, 2, 5, 8, [22, 0, 8]], [1, 108, 4, 3, 8, [18, 0, -14]]].forEach(([x, y, z, w, h, r], i) => { // lo que le sale por arriba
    const b = `plume_${i + 1}`;
    m.bone(b, i ? `plume_${i}` : 'head', [0, 93 + i * 7, 0], r);
    m.box(b, b, [-w / 2, 92.4 + i * 7, -w / 2], [w, h, w], 'smoke', { r: [0, 20 + i * 30, 0], o: [0, 93 + i * 7, 0], sheet: 'smoke', opt: { shade: 0.03 * i } });
    if (i < 2) m.box(b, `${b}_twist`, [-w / 2, 93 + i * 7, -w / 2], [w, h - 1, w], 'smoke', { r: [0, 65 + i * 30, 0], o: [0, 93 + i * 7, 0], i: -0.4, sheet: 'smoke', opt: { shade: -0.04 } });
});

// ── El brazo del martillo: hollín apretado, con las grietas encendidas, y un guante de herrero ─
const right = arm({ name: 'right_arm', at: [19, 75, 0], pivot: HIP, len: [16, 18, 32], hint: [1, -0.55, 0.45] });
const left = arm({ name: 'left_arm', at: [-18, 75, 0], pivot: HIP, len: [15, 17, 9], hint: [-1, -0.7, 0.3] });
const HOLD = { R: [14.3, 67.6, -21.9], H: [25, -88], L: [-20, 47, -18], P: [0, 30] };
const round = (b, f, w, z, L, mat, sheet, o = {}) => { // un tramo de ocho lados
    m.box(b, `${b}_${sheet}${z}`, [f[0] - w / 2, f[1] - w / 2, f[2] - z - L], [w, w, L], mat, { sheet, opt: o });
    m.box(b, `${b}_${sheet}${z}_x`, [f[0] - w / 2, f[1] - w / 2, f[2] - z - L + 0.3], [w, w, L - 1], mat, { r: [0, 0, 45], o: f, i: -0.5, sheet, opt: { ...o, shade: (o.shade || 0) - 0.05 } });
};
const cracks = (b, f, w, list) => list.forEach(([a, z, L], i) => m.box(b, `${b}_crack_${i + 1}`, [f[0] - 0.5, f[1] + w / 2 - 0.7, f[2] - z - L], [1, 1, L], 'light', { r: [0, 0, a], o: f, sheet: 'lit', opt: LIT(-0.1 + 0.05 * (i % 3)) }));
s.build(m, { name: 'right_arm', parent: 'body', from: right.at, sign: -1, len: i => right.len[i], rest: right.aim(HOLD.R, HOLD.H), draw: (i, b, f, L) => {
    if (i === 0) { round(b, f, 9, -2, L + 4, 'smoke', 'smoke'); cracks(b, f, 9, [[20, 4, 8], [110, 7, 6], [200, 3, 9], [290, 6, 7]]); return; }
    if (i === 1) {
        round(b, f, 10, -2, 9, 'smoke', 'smoke', { shade: 0.02 }); cracks(b, f, 10, [[-20, 0, 6], [70, 1, 5], [160, 0, 6], [250, 1, 5]]);
        round(b, f, 12, 6, 9, 'cloth', 'hide', { shade: -0.06 }); // el guante
        m.box(b, 'cuff', [f[0] - 7, f[1] - 7, f[2] - 8], [14, 14, 3], 'cloth', { sheet: 'hide', opt: { shade: 0.08 } });
        for (const z of [11, 14]) m.box(b, `cuff_band_${z}`, [f[0] - 6.5, f[1] - 6.5, f[2] - z - 1], [13, 13, 1], 'iron', { sheet: 'iron', opt: { shade: 0.05 } });
        return;
    }
    m.box(b, 'haft', [f[0] - 2, f[1] - 2, f[2] - L - 4], [4, 4, L + 13], 'bark', { sheet: 'wood', opt: { shade: 0.04 } });
    m.box(b, 'pommel', [f[0] - 3, f[1] - 3, f[2] + 8], [6, 6, 3], 'iron', { sheet: 'iron' });
    m.box(b, 'fist', [f[0] - 5, f[1] - 5, f[2] - 5], [10, 10, 10], 'cloth', { sheet: 'hide', opt: { shade: -0.02 } });
    [-3.6, -1.2, 1.2, 3.6].forEach((z, j) => m.box(b, `knuckle_${j + 1}`, [f[0] - 6, f[1] - 4, f[2] - z - 1], [3, 9, 2], 'cloth', { i: 0.12, sheet: 'hide', opt: { shade: 0.07 } }));
    const y = f[1], z = f[2] - L, x = f[0]; // la cabeza: por abajo, la cara plana con la que pega, gastada y al rojo; por arriba, la cuña
    m.box(b, 'maul', [x - 7, y - 10, z - 7], [14, 20, 14], 'iron', { sheet: 'maul' });
    m.box(b, 'maul_face', [x - 8, y - 14, z - 8], [16, 6, 16], 'iron', { sheet: 'maul', opt: { shade: 0.04 } });
    m.box(b, 'maul_heat', [x - 7, y - 14.5, z - 7], [14, 1, 14], 'light', { sheet: 'lit', opt: LIT(0) });
    m.box(b, 'maul_wedge', [x - 7, y + 9.5, z - 5], [14, 4, 10], 'iron', { sheet: 'maul', opt: { shade: 0.03 } });
    m.box(b, 'maul_edge', [x - 7, y + 13, z - 2.5], [14, 4, 5], 'iron', { sheet: 'maul', opt: { shade: 0.1 } });
    m.box(b, 'maul_collar', [x - 4, y - 4, z - 9], [8, 8, 18], 'iron', { sheet: 'maul', opt: { shade: -0.1 } });
    for (const k of [1, -1]) [[-3, -7, 9, 14], [2, -8, 6, -22], [4, 0, 7, 30]].forEach(([dz, dy, h, a], j) => m.box(b, `maul_crack_${k > 0 ? 'a' : 'b'}${j + 1}`, [x + k * 6.8 - 0.5, y + dy, z + dz - 0.5], [1, h, 1], 'light', { r: [a, 0, 0], o: [x, y + dy, z + dz], sheet: 'lit', opt: LIT(-0.08 * j) }));
} });

// ── El brazo flaco: hace de yunque, y con esa palma tizna ───────────────────
s.build(m, { name: 'left_arm', parent: 'body', from: left.at, sign: -1, len: i => left.len[i], rest: left.aim(HOLD.L, HOLD.P), draw: (i, b, f, L) => {
    if (i === 0) { round(b, f, 6, -2, L + 3, 'smoke', 'smoke'); cracks(b, f, 6, [[40, 4, 6], [170, 6, 6], [280, 3, 5]]); return; }
    if (i === 1) {
        round(b, f, 6, -1, 9, 'smoke', 'smoke', { shade: 0.02 }); cracks(b, f, 6, [[10, 1, 5], [130, 2, 4]]);
        round(b, f, 7, 7, 9, 'cloth', 'hide', { shade: -0.06 });
        m.box(b, 'left_cuff', [f[0] - 4.5, f[1] - 4.5, f[2] - 9], [9, 9, 2], 'cloth', { sheet: 'hide', opt: { shade: 0.08 } });
        return;
    }
    m.box(b, 'left_palm', [f[0] - 5, f[1] - 2, f[2] - L - 1], [10, 4, 11], 'cloth', { sheet: 'hide' });
    m.bone('brand', b, [f[0], f[1] + 2, f[2] - 5]); // la marca de la palma
    for (const k of [1, -1]) {
        m.box('brand', `brand_side_${k > 0 ? 1 : 2}`, [f[0] + k * 3 - 0.5, f[1] + 1.4, f[2] - 8], [1, 1, 6], 'light', { sheet: 'lit', opt: LIT(-0.1) });
        m.box('brand', `brand_end_${k > 0 ? 1 : 2}`, [f[0] - 2.5, f[1] + 1.4, f[2] - 5.5 + k * 2.5], [5, 1, 1], 'light', { sheet: 'lit', opt: LIT(-0.1) });
    }
    m.box('brand', 'brand_core', [f[0] - 1, f[1] + 1.5, f[2] - 6], [2, 1, 2], 'light', { sheet: 'lit', opt: LIT(0.06) });
    for (let j = 0; j < 4; j++) {
        const x = f[0] - 3.9 + j * 2.6, B = `palm_finger_${j + 1}`, P = [x, f[1], f[2] - L - 0.6];
        m.bone(B, b, P, [14, (1.5 - j) * 7, 0]);
        m.box(B, B, [x - 1, f[1] - 1.5, P[2] - 6], [2, 3, 7], 'cloth', { i: 0.1, sheet: 'hide', opt: { shade: 0.05 } });
        m.bone(`${B}_tip`, B, [x, f[1], P[2] - 5.6], [16, 0, 0]);
        m.box(`${B}_tip`, `${B}_tip`, [x - 1, f[1] - 1.5, P[2] - 9.6], [2, 3, 5], 'smoke', { sheet: 'smoke', opt: { shade: 0.08 } });
    }
    m.bone('palm_thumb', b, [f[0] - 4.5, f[1], f[2] - 2], [12, 52, 0]);
    m.box('palm_thumb', 'palm_thumb', [f[0] - 6, f[1] - 1.5, f[2] - 9], [3, 3, 8], 'cloth', { sheet: 'hide', opt: { shade: 0.03 } });
} });

const used = m.pack([/^maul$/, /^smoke$/, /^hide$/, /^wood$/, /^iron$/, /^lit$/, /^brass$/]);
require('./tizne_mueve')(m, { right, left, HOLD, TAIL });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
